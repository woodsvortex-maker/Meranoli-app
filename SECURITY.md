# Security

This repository is public. Treat anything committed here as visible to everyone.

## Reporting a vulnerability
Do not open a public issue for security problems. Contact the maintainer privately through the contact listed on the repository owner's GitHub profile, and include steps to reproduce.

## What must never be committed
- Server secrets: Firebase Admin service-account JSON, Supabase service-role or server keys, Cloudflare R2 keys, signing keystores (`*.jks`, `*.keystore`, `*.p12`), `.env` files with real values.
- Real `google-services.json` or `GoogleService-Info.plist`. Use the `.example` templates. These files are git-ignored.

## How configuration is provided
- Android app: the profile API origin comes from the `MERANOLI_PROFILE_API_BASE` environment variable at build time (HTTPS only). The Firebase client file is provided locally as `app/google-services.json`.
- Server (Vercel/Supabase draft): all project identifiers and secrets come from environment variables. Missing or invalid configuration fails closed with HTTP 503. See `profile-backend-draft/vercel-profile-draft/.env.example`.

## Firebase Android API key
The Firebase Android API key is a public client identifier, not a secret. It still must be restricted in Google Cloud Console to the Android package `com.meranoli.beta` and the signing certificate SHA-1 values, and API-restricted to the APIs the app uses. Enable App Check before relying on it for abuse protection.
This key appears in the git history of this repository. Restricting it is required; rotating it is only needed if misuse is confirmed.

## Automated checks
- A gitleaks 8.24.2 workflow (checksum-verified, new commits only) is kept outside this branch until it can be added with a token that has the `workflow` scope.
- `sha256sum -c SHA256SUMS` verifies the Android source tree.
- Run `npm audit --omit=dev` in each backend folder before deploying.

## Known open items
- Historical commits contain a personal email address in commit metadata and the Firebase client file. Removing them requires a history rewrite, which is a deliberate maintainer decision.
- Vercel managed firewall rulesets (OWASP) need a plan upgrade; Bot Management can run in log mode.
- No device or live-service testing has been performed on the hardened branch.
