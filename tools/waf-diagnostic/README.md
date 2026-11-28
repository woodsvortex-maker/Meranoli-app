# Temporary WAF diagnostic

This returns a fixed public response for testing Vercel firewall rules. It never reads user data, calls Supabase, receives credentials, or implements the profile API. It is not the Meranoli backend. Once its purpose is served, replace the deployment with a reviewed, protected application; do not treat a single IP-rate test as proof against distributed abuse.

`/api/username` and `/api/avatar` are fixed-response diagnostics solely for checking firewall coverage on the prospective API paths; they are not a username or avatar service. Do not send real tokens or user data to them.
