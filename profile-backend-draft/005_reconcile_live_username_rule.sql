-- RECONCILIATION ONLY. NOT APPLIED. Do not run without a reviewed, tested plan.
-- Exported read-only on 2026-11 from live project locbdzzjirwssokdebce (Meranoli Beta).
-- It supersedes the username rule in 001_private_username.sql (3-16 characters, no periods).
-- Live rule: 1-30 characters; letters, numbers, periods and underscores (decision: 1-30).
-- Live migrations already applied: beta_username_max30_periods_v1, beta_profile_global_budget_v1, and others.
-- Live functions beta_avatar_read/write/delete and beta_begin_account_deletion are NOT in this repo yet. Export them the same way before any change.

alter table meranoli_private.beta_profiles drop constraint if exists beta_profiles_username_check;
alter table meranoli_private.beta_profiles add constraint beta_profiles_username_check
  check ((username collate "C") ~ '^[A-Za-z0-9_.]{1,30}$');

-- Function body as currently live (read-only export). Review before applying.
create or replace function public.beta_username_action(p_uid text, p_action text, p_username text default null)
returns jsonb language plpgsql security definer set search_path = 'pg_catalog', 'meranoli_private' as $function$
declare
  now_at timestamptz := clock_timestamp(); rl meranoli_private.beta_username_rate_limits%rowtype; current_name text; written text; retry integer;
begin
  if p_uid is null or char_length(p_uid) not between 1 and 128 or p_action is null or p_action not in ('availability','claim','own') then return jsonb_build_object('status','invalid_request'); end if;
  PERFORM pg_advisory_xact_lock(hashtextextended('meranoli-beta-delete:'||p_uid,0));
  insert into meranoli_private.beta_username_rate_limits(firebase_uid,window_min,min_count,window_hour,hour_count) values (p_uid,now_at,0,now_at,0) on conflict (firebase_uid) do nothing;
  select * into rl from meranoli_private.beta_username_rate_limits where firebase_uid=p_uid for update;
  if rl.window_min <= now_at - interval '1 minute' then rl.window_min:=now_at; rl.min_count:=0; end if;
  if rl.window_hour <= now_at - interval '1 hour' then rl.window_hour:=now_at; rl.hour_count:=0; end if;
  if rl.min_count >= 12 or rl.hour_count >= 120 then
    retry := greatest(1,ceil(extract(epoch from (case when rl.hour_count >= 120 then rl.window_hour + interval '1 hour' else rl.window_min + interval '1 minute' end)-now_at))::integer);
    update meranoli_private.beta_username_rate_limits set window_min=rl.window_min,min_count=rl.min_count,window_hour=rl.window_hour,hour_count=rl.hour_count where firebase_uid=p_uid;
    return jsonb_build_object('status','rate_limited','retry_after_seconds',retry);
  end if;
  update meranoli_private.beta_username_rate_limits set window_min=rl.window_min,min_count=rl.min_count+1,window_hour=rl.window_hour,hour_count=rl.hour_count+1 where firebase_uid=p_uid;
  select username into current_name from meranoli_private.beta_profiles where firebase_uid=p_uid;
  if p_action='own' then return jsonb_build_object('status','ok','username',current_name); end if;
  if p_username is null or (p_username COLLATE "C") !~ '^[A-Za-z0-9_.]{1,30}$' then return jsonb_build_object('status','invalid_username'); end if;
  if p_action='availability' then
    if current_name is not null and lower(current_name collate "C") = lower(p_username collate "C") then return jsonb_build_object('status','owned'); end if;
    if exists(select 1 from meranoli_private.beta_profiles where lower(username collate "C") = lower(p_username collate "C")) then return jsonb_build_object('status','unavailable'); end if;
    return jsonb_build_object('status','available');
  end if;
  if current_name is not null then return jsonb_build_object('status','already_set','username',current_name); end if;
  insert into meranoli_private.beta_profiles(firebase_uid,username) values(p_uid,p_username) on conflict do nothing returning username into written;
  if written is not null then return jsonb_build_object('status','claimed','username',written); end if;
  select username into current_name from meranoli_private.beta_profiles where firebase_uid=p_uid;
  if current_name is not null then return jsonb_build_object('status','already_set','username',current_name); end if;
  return jsonb_build_object('status','unavailable');
end;
$function$;
