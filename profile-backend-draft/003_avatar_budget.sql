-- Beta only, for a trusted service after identity verification. No public client execution.
create table meranoli_private.beta_avatar_budget (
 firebase_uid text primary key check (char_length(firebase_uid) between 1 and 128),
 hour_start timestamptz not null, hour_count integer not null check (hour_count>=0),
 day_start timestamptz not null, day_count integer not null check (day_count>=0)
);
alter table meranoli_private.beta_avatar_budget enable row level security;
revoke all on meranoli_private.beta_avatar_budget from public, anon, authenticated;
create function public.beta_avatar_consume_budget(p_uid text) returns jsonb language plpgsql security definer set search_path=pg_catalog,meranoli_private as $$
declare t timestamptz:=clock_timestamp(); r meranoli_private.beta_avatar_budget%rowtype; retry integer;
begin
 if p_uid is null or char_length(p_uid) not between 1 and 128 then return jsonb_build_object('status','invalid_request'); end if;
 insert into meranoli_private.beta_avatar_budget values(p_uid,t,0,t,0) on conflict(firebase_uid) do nothing;
 select * into r from meranoli_private.beta_avatar_budget where firebase_uid=p_uid for update;
 if r.hour_start<=t-interval '1 hour' then r.hour_start:=t; r.hour_count:=0; end if;
 if r.day_start<=t-interval '1 day' then r.day_start:=t; r.day_count:=0; end if;
 if r.hour_count>=8 or r.day_count>=30 then
  retry:=greatest(1,ceil(extract(epoch from (case when r.day_count>=30 then r.day_start+interval '1 day' else r.hour_start+interval '1 hour' end)-t))::integer);
  update meranoli_private.beta_avatar_budget set hour_start=r.hour_start,hour_count=r.hour_count,day_start=r.day_start,day_count=r.day_count where firebase_uid=p_uid;
  return jsonb_build_object('status','rate_limited','retry_after_seconds',retry);
 end if;
 update meranoli_private.beta_avatar_budget set hour_start=r.hour_start,hour_count=r.hour_count+1,day_start=r.day_start,day_count=r.day_count+1 where firebase_uid=p_uid;
 return jsonb_build_object('status','allowed');
end; $$;
revoke all on function public.beta_avatar_consume_budget(text) from public,anon,authenticated;
grant execute on function public.beta_avatar_consume_budget(text) to service_role;
