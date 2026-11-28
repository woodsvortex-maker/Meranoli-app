# Meranoli Beta 0.14 — social signup and provisional splash

This is the separate `com.meranoli.beta` prototype, version code 14, Android 7+, based on 0.13. This is not the original Meranoli app. The selected social-image signup preview and larger Inter Bold Italic splash wordmark are included. The illustrated people in the signup artwork are AI-generated design imagery, not genuine user testimonials or claims about real users.

## Account-entry screen
The approved 720x1560 signup artwork is bundled unchanged as `welcome_cinematic_social.png`. The app fits it proportionally inside the system insets; different screen shapes may have dark margins. Android's real status and navigation bars are not drawn into the artwork. No gear icon has been added. The image's Google, email sign-up and sign-in labels each have a transparent, separately labeled native hit target mapped to the corresponding existing `AuthActivity` mode. Hit targets expand toward 48dp where the available screen area permits, and are prevented from overlapping. The underlying sign-in implementation and Firebase configuration are unchanged from 0.13. Image-based labels do not follow system font scaling and their appearance is not equivalent to fully native accessible typography.

Because the approved design does not include the former Explore Beta button or a gear, **tap or hold the Meranoli logo** on the entry screen to access a menu containing Settings, the social design preview, and replay onboarding. This preserves access to those prior preview features but changes how they are reached. The settings page and social preview are unchanged; features marked preview-only remain disconnected.

## Splash
The existing glow and optical spacing animation is retained. The logo-plus-name proportion is approximately 46.8% of the design width, excluding the badge (55.4% including it), and is height-capped. The name uses Inter Bold Italic as a reference-inspired provisional font, not Threads' proprietary logo. It is adapted to screen insets and may look different across device aspect ratios. Reduced-motion mode uses a static lockup for 550ms. Android system starting-window and navigation behavior varies by OS and device. The user intends to revisit the font later.

## Build and verification
Requires JDK 17, Android SDK platform and build-tools 35.0.0. `./gradlew :app:assembleDebug` builds the APK. `bash tests/run-welcome-tests.sh` checks target placement/size and disjointness across six sample viewport sizes; `bash tests/run-splash-tests.sh` checks sizing, timing and reduced-motion logic; `bash tests/run-tests.sh` checks prior questionnaire geometry. These tests do **not** test Android rendering, actual touch, TalkBack, system navigation, network, or authentication.

No physical device or emulator test was performed for this build. Google/email behavior, touch-target alignment, cropping, font scaling and actual splash appearance require device testing. The build was signed with the same Beta debug key as 0.13, but the private signing key is intentionally absent from this archive; rebuilding with a different key will not update an existing installation.

The final bundled assets and the editable inputs/generation scripts are in `app/src/main/assets` and `design/`. Optional asset regeneration uses Pillow and NumPy; `design/Inter-LICENSE.txt` covers the Inter font. Google G artwork is from Google's identity assets and remains subject to Google's brand guidelines.

This remains a private adult-testing prototype; the original app is not changed. Social features, moderation, account recovery, age protections and independent security testing remain incomplete. See `QUESTIONNAIRE-0.12.md`, `SPLASH-0.13.md` and the historical README for earlier milestones; this file supersedes 0.13 where behavior differs.
