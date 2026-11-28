-- Beta only: private service-managed bucket; no client storage policies.
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('meranoli-beta-avatars-private', 'meranoli-beta-avatars-private', false, 524288, array['image/jpeg']);
