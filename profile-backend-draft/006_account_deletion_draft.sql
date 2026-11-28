-- Applied to Beta as beta_account_deletion_tombstone_v1 after rollback-only tests.
-- Do not reapply. Beta project only. App user confirms deletion; server verifies Firebase identity and recent auth.
-- Retains a SHA-256 UID tombstone to block old/in-flight requests; this pseudonymous value
-- still has a retention/privacy impact. It is not a complete cross-service deletion solution.
BEGIN;
CREATE TABLE meranoli_private.beta_account_deletion_tombstones (
 uid_hash bytea PRIMARY KEY CHECK (octet_length(uid_hash)=32),
 created_at timestamptz NOT NULL DEFAULT now()
);
ALTER TABLE meranoli_private.beta_account_deletion_tombstones ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON meranoli_private.beta_account_deletion_tombstones FROM PUBLIC, anon, authenticated;

CREATE FUNCTION meranoli_private.beta_reject_deleted_user_write() RETURNS trigger
LANGUAGE plpgsql SECURITY DEFINER SET search_path=pg_catalog,meranoli_private AS $$
BEGIN
 PERFORM pg_advisory_xact_lock(hashtextextended('meranoli-beta-delete:'||NEW.firebase_uid,0));
 IF EXISTS (SELECT 1 FROM meranoli_private.beta_account_deletion_tombstones WHERE uid_hash=sha256(convert_to(NEW.firebase_uid,'UTF8'))) THEN
  RAISE EXCEPTION 'account pending deletion' USING ERRCODE='P0001';
 END IF;
 RETURN NEW;
END; $$;
REVOKE ALL ON FUNCTION meranoli_private.beta_reject_deleted_user_write() FROM PUBLIC,anon,authenticated;
CREATE TRIGGER beta_deleted_user_profile_guard BEFORE INSERT OR UPDATE ON meranoli_private.beta_profiles FOR EACH ROW EXECUTE FUNCTION meranoli_private.beta_reject_deleted_user_write();
CREATE TRIGGER beta_deleted_user_username_guard BEFORE INSERT OR UPDATE ON meranoli_private.beta_username_rate_limits FOR EACH ROW EXECUTE FUNCTION meranoli_private.beta_reject_deleted_user_write();
CREATE TRIGGER beta_deleted_user_avatar_guard BEFORE INSERT OR UPDATE ON meranoli_private.beta_avatar_budget FOR EACH ROW EXECUTE FUNCTION meranoli_private.beta_reject_deleted_user_write();

-- Serialize existing budget/claim RPCs with the deletion procedure. Refuse to alter
-- unexpected database code. The marker must occur exactly once in each live definition.
DO $migration$
DECLARE fn regprocedure; src text; marker text; repl text;
BEGIN
 FOREACH fn IN ARRAY ARRAY['public.beta_username_action(text,text,text)'::regprocedure,'public.beta_avatar_consume_budget(text)'::regprocedure] LOOP
  SELECT pg_get_functiondef(fn) INTO src;
  marker := ' insert into meranoli_private.' || CASE WHEN fn::text LIKE 'beta_username_action%' OR fn::text LIKE 'public.beta_username_action%' THEN 'beta_username_rate_limits' ELSE 'beta_avatar_budget' END;
  IF (length(src)-length(replace(src,marker,'')))/length(marker) <> 1 THEN RAISE EXCEPTION 'Unexpected RPC definition for %',fn; END IF;
  repl := E' PERFORM pg_advisory_xact_lock(hashtextextended(''meranoli-beta-delete:''||p_uid,0));\n' || marker;
  EXECUTE replace(src,marker,repl);
 END LOOP;
END $migration$;

CREATE FUNCTION public.beta_begin_account_deletion(p_uid text) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path=pg_catalog,meranoli_private AS $$
BEGIN
 IF p_uid IS NULL OR char_length(p_uid) NOT BETWEEN 1 AND 128 THEN RETURN jsonb_build_object('status','invalid_request'); END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended('meranoli-beta-delete:'||p_uid,0));
 INSERT INTO meranoli_private.beta_account_deletion_tombstones(uid_hash) VALUES (sha256(convert_to(p_uid,'UTF8'))) ON CONFLICT DO NOTHING;
 DELETE FROM meranoli_private.beta_profiles WHERE firebase_uid=p_uid;
 DELETE FROM meranoli_private.beta_username_rate_limits WHERE firebase_uid=p_uid;
 DELETE FROM meranoli_private.beta_avatar_budget WHERE firebase_uid=p_uid;
 RETURN jsonb_build_object('status','deletion_started');
END; $$;
REVOKE ALL ON FUNCTION public.beta_begin_account_deletion(text) FROM PUBLIC,anon,authenticated;
GRANT EXECUTE ON FUNCTION public.beta_begin_account_deletion(text) TO service_role;
COMMIT;
