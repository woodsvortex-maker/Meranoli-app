-- Meranoli Beta only. Intentionally inaccessible from anon/authenticated roles.
-- The sole API RPC is service-role-only; a future server must first validate Firebase identity.
create schema if not exists meranoli_private;
revoke all on schema meranoli_private from public, anon, authenticated;

create table meranoli_private.beta_profiles (
  firebase_uid text primary key check (char_length(firebase_uid) between 1 and 128),
  username text not null check (username ~ '^[A-Za-z0-9_]{3,16}$'),
  created_at timestamptz not null default now()
);
create unique index beta_profiles_username_casefold on meranoli_private.beta_profiles (lower(username collate "C"));
alter table meranoli_private.beta_profiles enable row level security;
revoke all on meranoli_private.beta_profiles from public, anon, authenticated;

create table meranoli_private.beta_username_rate_limits (
  firebase_uid text primary key check (char_length(firebase_uid) between 1 and 128),
  window_min timestamptz not null,
  min_count integer not null check (min_count >= 0),
  window_hour timestamptz not null,
  hour_count integer not null check (hour_count >= 0)
);
alter table meranoli_private.beta_username_rate_limits enable row level security;
revoke all on meranoli_private.beta_username_rate_limits from public, anon, authenticated;

create function public.beta_username_action(p_uid text, p_action text, p_username text default null)
returns jsonb language plpgsql security definer set search_path = pg_catalog, meranoli_private as $$
declare
  now_at timestamptz := clock_timestamp();
  rl meranoli_private.beta_username_rate_limits%rowtype;
  current_name text;
  written text;
  retry integer;
begin
  -- Caller must be a trusted service that has verified the Firebase token.
  if p_uid is null or char_length(p_uid) not between 1 and 128 or p_action is null or p_action not in ('availability','claim','own') then
    return jsonb_build_object('status','invalid_request');
  end if;
  insert into meranoli_private.beta_username_rate_limits(firebase_uid,window_min,min_count,window_hour,hour_count)
    values (p_uid,now_at,0,now_at,0) on conflict (firebase_uid) do nothing;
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
  if p_username is null or p_username !~ '^[A-Za-z0-9_]{3,16}$' then return jsonb_build_object('status','invalid_username'); end if;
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
$$;
revoke all on function public.beta_username_action(text,text,text) from public, anon, authenticated;
grant execute on function public.beta_username_action(text,text,text) to service_role;
