-- Applied to Beta as beta_username_max30_periods_v1 after rollback-only boundary/collision tests. Do not reapply.
BEGIN;
ALTER TABLE meranoli_private.beta_profiles DROP CONSTRAINT beta_profiles_username_check;
ALTER TABLE meranoli_private.beta_profiles ADD CONSTRAINT beta_profiles_username_check CHECK ((username COLLATE "C") ~ '^[A-Za-z0-9_.]{1,30}$');
DO $migration$
DECLARE source text; needle text := '(p_username COLLATE "C") !~ ''^[A-Za-z0-9_]{1,16}$'''; replacement text := '(p_username COLLATE "C") !~ ''^[A-Za-z0-9_.]{1,30}$''';
BEGIN
 SELECT pg_get_functiondef('public.beta_username_action(text,text,text)'::regprocedure) INTO source;
 IF (length(source)-length(replace(source,needle,'')))/length(needle)<>1 THEN RAISE EXCEPTION 'Unexpected username validation'; END IF;
 EXECUTE replace(source,needle,replacement);
END $migration$;
COMMIT;
