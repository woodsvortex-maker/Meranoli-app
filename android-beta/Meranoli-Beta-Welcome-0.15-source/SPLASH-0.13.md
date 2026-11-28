# Meranoli Beta 0.13 — provisional splash

This is the separate `com.meranoli.beta` Android preview based on 0.12, version code 13, Android 7+. This is not the original app. The existing auth, questionnaire and social preview behavior are unchanged.

## Splash
The approved-for-now optical-signature direction appears on the app's initial launch: Coconut White Meranoli mark with a soft glow, the temporary Inter wordmark and the rounded beta badge. The type opens into its spacing as the mark moves, followed by a fade before the existing 0.12 destination. The design is provisional; the user plans to revisit the font and motion. The original Threads screenshot was used only to estimate the screen-width proportion; neither its logo nor its branding appears in the app.

The centered lockup occupies at most ~44.7% of the available screen width; it is also height-capped. This is a proportional approximation, not a guarantee of pixel-perfect similarity to any phone. The app requests a full-screen splash, with system navigation left enabled, and restores the status bar when it leaves the splash. Device/system behavior varies. The existing Back action can skip the splash. Android 12+ uses an Obsidian window starting surface before this activity renders; this may behave differently depending on OS and device. The glow is a compact raster sprite sheet; the typography and positioning are animated on Android Canvas using frame callbacks. Smoothness is not guaranteed on all devices.

When the Android animator-duration scale is disabled, the splash shows a static lockup for about 550ms instead. Otherwise its target duration is 3.5 seconds. It then uses the existing questionnaire/welcome routing and does not add the still-only cinematic intro or reviews concept.

## Testing and build
Built and APK signature verified using the existing Beta debug signer. `tests/run-splash-tests.sh` checks layout math, scale bounds, timing, and reduced-motion routing; `tests/run-tests.sh` checks existing questionnaire tap mapping. These are plain-Java logic tests, **not Android UI tests**. No physical phone or emulator test has been performed, so launch rendering, responsive spacing, touch/navigation, accessibility and Google/email sign-in require device testing. The debug keystore is intentionally not included; a build using a different key will not update the existing signed Beta installation.

Build with JDK 17, Android SDK platform 35 and build-tools 35.0.0: `./gradlew :app:assembleDebug`. Dependencies are fetched from Google/Maven repositories. For asset regeneration only, `python3 design/regenerate_splash_assets.py` uses Pillow and NumPy with the included approved base and Inter font. Inter's license is included in `design/Inter-LICENSE.txt`.

Read `QUESTIONNAIRE-0.12.md` for the previous milestone and `README.md` for the older preview and security limitations. This is still a private adult-testing prototype; social features, moderation, recovery and other previously noted safeguards remain incomplete.
