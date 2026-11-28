-- Server-only global private-beta work budget; not network-edge DDoS protection.
create table meranoli_private.beta_profile_global_budget (singleton boolean primary key default true check(singleton), window_start timestamptz not null, count integer not null check(count>=0));
alter table meranoli_private.beta_profile_global_budget enable row level security;
revoke all on meranoli_private.beta_profile_global_budget from public,anon,authenticated;
create function public.beta_profile_consume_global_budget() returns jsonb language plpgsql security definer set search_path=pg_catalog,meranoli_private as $$
declare t timestamptz:=clock_timestamp(); r meranoli_private.beta_profile_global_budget%rowtype; retry integer;
begin
 insert into meranoli_private.beta_profile_global_budget(singleton,window_start,count) values(true,t,0) on conflict(singleton) do nothing;
 select * into r from meranoli_private.beta_profile_global_budget where singleton=true for update;
 if r.window_start<=t-interval '1 minute' then r.window_start:=t; r.count:=0; end if;
 if r.count>=180 then
  retry:=greatest(1,ceil(extract(epoch from (r.window_start+interval '1 minute')-t))::integer);
  update meranoli_private.beta_profile_global_budget set window_start=r.window_start,count=r.count where singleton=true;
  return jsonb_build_object('status','rate_limited','retry_after_seconds',retry);
 end if;
 update meranoli_private.beta_profile_global_budget set window_start=r.window_start,count=r.count+1 where singleton=true;
 return jsonb_build_object('status','allowed');
end; $$;
revoke all on function public.beta_profile_consume_global_budget() from public,anon,authenticated;
grant execute on function public.beta_profile_consume_global_budget() to service_role;
