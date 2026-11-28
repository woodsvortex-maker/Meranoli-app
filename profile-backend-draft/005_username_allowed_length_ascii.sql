-- Applied to Beta as beta_username_allowed_length_ascii_v2.
-- Prerequisite: deployed beta_private_usernames_v1, not the older local-only draft.
-- One through sixteen ASCII letters, digits and underscores; casefold uniqueness unchanged.
BEGIN;
ALTER TABLE meranoli_private.beta_profiles DROP CONSTRAINT beta_profiles_username_check;
ALTER TABLE meranoli_private.beta_profiles ADD CONSTRAINT beta_profiles_username_check CHECK ((username COLLATE "C") ~ '^[A-Za-z0-9_]{1,16}$');
DO $migration$
DECLARE source text; needle text := 'p_username !~ ''^[A-Za-z0-9_]{3,16}$'''; replacement text := '(p_username COLLATE "C") !~ ''^[A-Za-z0-9_]{1,16}$''';
BEGIN
 SELECT pg_get_functiondef('public.beta_username_action(text,text,text)'::regprocedure) INTO source;
 IF source IS NULL OR position(needle IN source)=0 THEN RAISE EXCEPTION 'Unexpected username function definition; migration aborted'; END IF;
 EXECUTE replace(source,needle,replacement);
END
$migration$;
COMMIT;
