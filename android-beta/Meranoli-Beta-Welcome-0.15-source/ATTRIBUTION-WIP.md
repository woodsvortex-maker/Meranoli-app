# Attribution screen — work in progress

This branch adds an **interactive attribution design preview only** to the Beta previews menu. It is not connected to Firebase sign-in, does not save or upload a selection, and does not implement the remaining onboarding sequence. Next and Skip exit the preview; Next asks for a selection. Do not market this as completed onboarding.

The question and 13 choices follow the selected design; this is a native-layout approximation and has not yet been reviewed against the design on a phone. It has not been tested for rendering, scrolling, TalkBack, rotation, touch, font scaling, Android system navigation, or auth routing. Do not ship it as a release without those checks. Original 0.15 source remains preserved on the main branch and in its ZIP; the 0.15 `SHA256SUMS` file is a historical snapshot and will not validate the modified WIP tree.

Local build check: assembled successfully with JDK 17 and Android SDK 35; choice-list unit check passed. The APK was not released, installed or tested on a phone/emulator.
