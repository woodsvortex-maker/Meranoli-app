# Meranoli Beta 0.12: questionnaire preview

This source builds the separate `com.meranoli.beta` Android application (versionCode 12, Android 7+). It is not the original Meranoli application. The v0.11 README remains for historical background, but its questionnaire description is superseded by this document.

## What's new
Four optional, scrollable questions: discovery source, interests, content types, and who to discover. The fifth proposed language question is not included. The first question selects one answer; the others can select multiple. “I'm open to everyone” is exclusive on question four. Choices can be changed by returning to earlier screens. Skip clears the current question; the close button and Android Back retain choices already made and leave the questionnaire. Long-press the Welcome logo and select “Replay onboarding preview” to revisit it, including on existing Beta installs that have already completed onboarding. For new installs it opens after the splash.

Answers are stored on this device in Android SharedPreferences, in the separate Beta app, and restored when revisiting. They are not uploaded, tied to a signed-in account, or used to personalize the sample feed. Android application backup is disabled. No system notification, contacts or location permissions are requested by the questionnaire. Skip, Back, Next and Done are native controls. The radio/checkbox visuals are custom circles with standard accessible native controls and at least 48dp row height. Long lists scroll within the card. Actual touchscreen behavior, accessibility, large font scale, visual matching, Android system navigation and app behavior have not been tested on a physical device or emulator.

The design is a native, responsive interpretation of the selected concept, not a pixel-exact image reproduction. Icons next to source names are monochrome. App names are rendered as ordinary text, not exact official wordmark artwork. The source graphics are from Simple Icons (CC0; `design/simple-icons/LICENSE.md`) and the OpenAI icon from Lobe Icons (MIT; `design/lobehub-icons/LICENSE`), and may be subject to separate trademark rules. No affiliation or endorsement is implied. The unmodified app still has separate Beta Firebase authentication and the offline social preview; no real recommendation or social service is implemented by this change. Private adult testing only; the older README's auth and safety limitations still apply.

## Build, signing and tests
Requires JDK 17, Android SDK platform 35 and build-tools 35.0.0. Set `JAVA_HOME` and `ANDROID_HOME` and run `./gradlew :app:assembleDebug`. The debug signing key is deliberately not included. An update to an installed build requires the same signing certificate. Source dependencies are downloaded from Google/Maven Central through the Gradle wrapper.

To run the pure Java selection tests, from this directory:

```
mkdir -p /tmp/meranoli-question-test
javac -encoding UTF-8 -d /tmp/meranoli-question-test app/src/main/java/com/meranoli/beta/QuestionnaireAnswers.java tests/QuestionnaireAnswersTest.java
java -cp /tmp/meranoli-question-test QuestionnaireAnswersTest
```

These checks exercise selection rules only; they do not test Android rendering or touch. The old geometry tests in `tests/run-tests.sh` apply to the retired image-based questionnaire, not this new interface.
