-- Applied to Beta as beta_transactional_private_avatars_v1 after a rollback-only test; do not reapply.
-- Beta only. Small private self-only avatars stored transactionally in Postgres.
-- No public photo access; a moderation workflow is still required before any sharing.
BEGIN;
CREATE TABLE meranoli_private.beta_private_avatars (
 firebase_uid text PRIMARY KEY CHECK (char_length(firebase_uid) BETWEEN 1 AND 128),
 jpeg bytea NOT NULL CHECK (octet_length(jpeg) BETWEEN 4 AND 262144),
 updated_at timestamptz NOT NULL DEFAULT now()
);
ALTER TABLE meranoli_private.beta_private_avatars ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON meranoli_private.beta_private_avatars FROM PUBLIC,anon,authenticated;
CREATE TRIGGER beta_deleted_user_avatar_row_guard BEFORE INSERT OR UPDATE ON meranoli_private.beta_private_avatars FOR EACH ROW EXECUTE FUNCTION meranoli_private.beta_reject_deleted_user_write();

CREATE FUNCTION public.beta_avatar_write(p_uid text,p_jpeg_base64 text) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path=pg_catalog,meranoli_private AS $$
DECLARE img bytea;
BEGIN
 IF p_uid IS NULL OR char_length(p_uid) NOT BETWEEN 1 AND 128 OR p_jpeg_base64 IS NULL OR length(p_jpeg_base64)>349528 THEN RETURN jsonb_build_object('status','invalid_request'); END IF;
 BEGIN img:=decode(p_jpeg_base64,'base64'); EXCEPTION WHEN OTHERS THEN RETURN jsonb_build_object('status','invalid_image'); END;
 IF octet_length(img) NOT BETWEEN 4 AND 262144 OR get_byte(img,0)<>255 OR get_byte(img,1)<>216 THEN RETURN jsonb_build_object('status','invalid_image'); END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended('meranoli-beta-delete:'||p_uid,0));
 IF EXISTS(SELECT 1 FROM meranoli_private.beta_account_deletion_tombstones WHERE uid_hash=sha256(convert_to(p_uid,'UTF8'))) THEN RETURN jsonb_build_object('status','account_deleting'); END IF;
 IF NOT EXISTS(SELECT 1 FROM meranoli_private.beta_profiles WHERE firebase_uid=p_uid) THEN RETURN jsonb_build_object('status','username_required'); END IF;
 INSERT INTO meranoli_private.beta_private_avatars(firebase_uid,jpeg) VALUES(p_uid,img) ON CONFLICT(firebase_uid) DO UPDATE SET jpeg=excluded.jpeg,updated_at=now();
 RETURN jsonb_build_object('status','uploaded');
END; $$;
CREATE FUNCTION public.beta_avatar_read(p_uid text) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path=pg_catalog,meranoli_private AS $$
DECLARE img bytea;
BEGIN
 IF p_uid IS NULL OR char_length(p_uid) NOT BETWEEN 1 AND 128 THEN RETURN jsonb_build_object('status','invalid_request'); END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended('meranoli-beta-delete:'||p_uid,0));
 IF EXISTS(SELECT 1 FROM meranoli_private.beta_account_deletion_tombstones WHERE uid_hash=sha256(convert_to(p_uid,'UTF8'))) THEN RETURN jsonb_build_object('status','account_deleting'); END IF;
 SELECT jpeg INTO img FROM meranoli_private.beta_private_avatars WHERE firebase_uid=p_uid;
 IF img IS NULL THEN RETURN jsonb_build_object('status','not_found'); END IF;
 RETURN jsonb_build_object('status','ok','jpeg_base64',encode(img,'base64'));
END; $$;
CREATE FUNCTION public.beta_avatar_delete(p_uid text) RETURNS jsonb
LANGUAGE plpgsql SECURITY DEFINER SET search_path=pg_catalog,meranoli_private AS $$
BEGIN
 IF p_uid IS NULL OR char_length(p_uid) NOT BETWEEN 1 AND 128 THEN RETURN jsonb_build_object('status','invalid_request'); END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended('meranoli-beta-delete:'||p_uid,0));
 DELETE FROM meranoli_private.beta_private_avatars WHERE firebase_uid=p_uid;
 RETURN jsonb_build_object('status','deleted');
END; $$;
DO $migration$
DECLARE src text; marker text:=' DELETE FROM meranoli_private.beta_profiles WHERE firebase_uid=p_uid;';
BEGIN
 SELECT pg_get_functiondef('public.beta_begin_account_deletion(text)'::regprocedure) INTO src;
 IF (length(src)-length(replace(src,marker,'')))/length(marker) <> 1 THEN RAISE EXCEPTION 'Unexpected deletion RPC definition'; END IF;
 EXECUTE replace(src,marker,E' DELETE FROM meranoli_private.beta_private_avatars WHERE firebase_uid=p_uid;\n'||marker);
END $migration$;
REVOKE ALL ON FUNCTION public.beta_avatar_write(text,text),public.beta_avatar_read(text),public.beta_avatar_delete(text) FROM PUBLIC,anon,authenticated;
GRANT EXECUTE ON FUNCTION public.beta_avatar_write(text,text),public.beta_avatar_read(text),public.beta_avatar_delete(text) TO service_role;
COMMIT;
