# Meranoli-app

## Meranoli Beta

Private source backup for Meranoli **Beta**, separate from the original Meranoli app.

## Contents

- `android-beta/Meranoli-Beta-Welcome-0.15-source/`: the verified Beta Welcome 0.15 source snapshot, including its own README, assets and tests. SHA-256 of its original source ZIP: `3254327e51eae1923b5c8e9195265b5f306ef2f14c7b749c92213a4f78692af6`. This version has not been tested on a physical device.
- `design-references/`: approved onboarding stills and the selected profile reference. These are not implemented screens; the ratings image is a visual reference, not real Meranoli reviews.
- `profile-backend-draft/`: SQL migration copies, prototype Firebase/profile/image code and tests. **Not a deployed profile service**; see `SECURITY-STATUS-2026.md` for actual status and limitations. The Firebase ID-token and password-change revocation path has been live-tested separately. WAF, end-to-end integration, account-isolation testing, moderation and Android integration remain.

## Security

Never commit private credentials, service-account keys, server-side API keys, access tokens, or signing keystores. The Android `google-services.json` is client configuration, not a service-account private key; its API key is visible in the app and must not be treated as a secret or relied on for authorization. `.gitignore` is a safety net, not a replacement for reviewing and scanning changes before committing.

The latest complete source for the **original** app is not available here. Do not mistake this Beta snapshot for the original app or a finished production release. A Git repository is not the only backup: retain separate copies and match source versions to APK releases.
