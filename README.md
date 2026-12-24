# Just Talk

An Android-only dictation app for people who want to keep their keyboard, control what gets rewritten and choose where the microphone appears. Built for **Android 13 and later**.

<p align="center">
  <img src="docs/talk.jpg" alt="Native Talk screen with waveform and microphone" width="30%" />
  <img src="docs/overlay.svg" alt="Illustrated review panel above an example chat keyboard" width="30%" />
  <img src="docs/bubble.jpg" alt="Native floating bubble settings" width="30%" />
</p>

The outside panels are Android emulator renders. The center is an illustrative preview of the review step over a sample chat. No message is sent.

**[Builds and APKs](https://github.com/thomastysong/justtalk/actions/workflows/android.yml)** · **[Product design and user complaints](docs/PRODUCT.md)** · **[Architecture and privacy](docs/ARCHITECTURE.md)** · **[Test plan](docs/ACCEPTANCE.md)**

## Tested preview

**[Download the signed Android app](https://github.com/thomastysong/justtalk/releases/latest)** · [Download the Android test build](https://github.com/thomastysong/justtalk/actions/runs/51475428258/artifacts/17722507357) · [Full-size screen renders](https://github.com/thomastysong/justtalk/actions/runs/51475428258/artifacts/17720984816) · [Passing build and test run](https://github.com/thomastysong/justtalk/actions/runs/51475428258)

This build passed 40 JVM checks and an Android 15 emulator run with a separate editor and synthetic recognition service. It exercised the real Android input connection, required approval, inserted the expected cleaned sentence exactly once and removed the bubble after the editor was disallowed. Live microphone accuracy, vendor firmware behavior and long-session performance remain unverified.

The links above refer to the 23 December 2026 build. GitHub artifacts require sign-in and have a retention period. Use a newer successful run or build from source if an artifact expires.

## Try the Android preview

1. Sign in to GitHub, open a successful Android workflow run, and download **JustTalk-Android** under Artifacts. Extract the ZIP and install `JustTalk-preview.apk` on a test phone. Use only builds you trust and respect managed-device restrictions.
2. Open **Talk → Try a sample**. This shows the original and cleaned text without using the mic. A good example is “um let’s meet at 4 pm actually 3 pm comma by the front desk.”
3. Tap the microphone to permit access, then tap again to dictate. On-device recognition is the default. If the phone lacks a compatible provider or model, use an available language model or explicitly choose **Settings → Speech engine → Android default**. That provider may send speech online.
4. Open **Bubble → Allowed apps**. Select a notes app first. Tap the name to set a style, language, smart spacing, review policy and history preference for that app.
5. Return to **Bubble → Set up**. Review the disclosure and enable **Just Talk bubble** in Android Accessibility if you want cross-app dictation. Return to Just Talk and choose **Turn on**. If you prefer to leave Accessibility disabled, the Talk screen works independently.
6. Focus an ordinary text field in your chosen app. Tap the bubble to start, or hold and release. The recognizer can also stop on a pause. Review your draft and tap **Insert**. Sending remains your decision.

This is a **test build**, signed with a disposable debug key. Different CI runs may use different keys. Protect local notes before removing an earlier build. An uninstall can erase history, vocabulary and the associated key. The project is independent of Wispr and is not a Play Store release.

## Everyday controls

| Goal | Action |
| --- | --- |
| Make a long note | Use the microphone in bubble review to add another segment without inserting yet. |
| Prevent an unwanted rewrite | Tap the circular arrow to switch between the speech engine output and cleaned wording. Use Verbatim to skip all rules. |
| Get a hidden button back | Open Bubble and inspect the connection check, app list, snooze and keyboard-only setting. Reset the position if necessary. |
| Move it away from controls | Drag before the hold threshold. Release to dock or drop at the bottom edge for a ten-minute pause. |
| Keep a transcript without inserting | Tap the review text. Look in History or the temporary draft on Talk when saved history is disabled. |
| Fix technical terms | Tools → Dictionary can turn “post grass” into “PostgreSQL”. |
| Expand a shortcut | Add a snippet such as “my sign-off”. Say the entire phrase on its own. |
| Limit storage | Set the retention period or turn it off. Per-app Private session skips disk history. |

## Boundaries

Just Talk does not require an account, impose a weekly word limit, request internet access or collect analytics. The selected Android speech provider is separate. Voice recognition, supported languages, silence detection and readiness vary by device. Keep financial and sensitive apps off the allowlist. Detection cannot cover every custom control.

The formatting layer uses explicit rules. The Android provider supplies transcription. This build does not yet include a proprietary-level semantic rewriting model, guaranteed 100+ language coverage, retry from saved audio or cloud sync. The [coverage table](docs/PRODUCT.md#functional-coverage) distinguishes working controls from the roadmap.

## Build from source

Use JDK 17, Gradle 8.11.1, Android SDK platform 35 and Build Tools 35.0.0. Open the root in Android Studio with a compatible Gradle installation or run these commands with `ANDROID_HOME` set.

```sh
git clone https://github.com/thomastysong/justtalk.git
cd justtalk
bash checks/run.sh
gradle :app:assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

The deliverable is the **app** module. The **fixture** module is a separate CI-only text editor and fixed-result speech provider. It is never bundled in the product. The emulator workflow renders the UI, tests encrypted persistence and exercises cross-app insertion with synthetic text. It does not assess actual audio, accent coverage, battery life or OEM background reliability.

## Releases

Pushing a tag such as `v0.2.0` runs `.github/workflows/release.yml`. It runs the checks, builds a signed release APK and publishes it as a GitHub release.

The signing key stays outside the repository. The workflow reads it from two repository secrets: `JUSTTALK_KEYSTORE_B64` (the keystore, base64 encoded) and `JUSTTALK_KEYSTORE_PASSWORD`. Keep the same key for every release, or Android will refuse to update an installed copy.

To build one locally:

```sh
JUSTTALK_KEYSTORE=/path/to/release.jks JUSTTALK_KEYSTORE_PASSWORD=... gradle :app:assembleRelease
```

To film a test run with the app's windows visible, run `PACE=2200 bash checks/emulator.sh` on a disposable emulator. Only a debug build can lift the screenshot block.
