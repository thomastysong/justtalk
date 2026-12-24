# Implementation notes

## Narrow editing surface

Just Talk runs as a native Android application. It uses standard Java 17 and Android UI classes, a small set of vector paths, and a custom canvas for the waveform. No WebView, remote JavaScript, vendor API credentials, bundled analytics or third-party runtime framework is involved.

```mermaid
flowchart TD
    A["Talk screen"] --> V["User starts recognition"]
    B["Active editor"] --> C{"App allowed and field eligible?"}
    C -->|No| D["Hide bubble"]
    C -->|Yes, session enabled| E["Floating button"]
    E -->|Tap or hold| V
    V --> F["Provider text"]
    F --> G["Local rules"]
    G --> H{"Destination"}
    H -->|Talk| I["Editable note"]
    H -->|Bubble| J["Review or quick insert"]
    J --> K{"Same editor and selection?"}
    K -->|Yes| L["One commit request"]
    K -->|No| M["Recover draft"]
```

1. The Talk activity can use the microphone independently. Floating dictation needs microphone permission, an enabled Accessibility service, at least one opted-in app and a user-started foreground session. The persistent notification offers a stop action if notifications are visible. The service is non-sticky. It never starts on boot.
2. Android 13 added [the accessibility input method surface](https://developer.android.com/reference/android/accessibilityservice/InputMethod). The service declares [FLAG_INPUT_METHOD_EDITOR](https://developer.android.com/reference/android/accessibilityservice/AccessibilityServiceInfo#FLAG_INPUT_METHOD_EDITOR). It uses a non-focusable accessibility overlay. There is no general draw-over-apps permission, keyboard replacement, gesture capability, key capture, accessibility window tree retrieval or background clipboard monitoring.
3. Editor metadata is checked locally. The package must be user-approved. A separate per-app Smart spacing switch is off by default. If enabled for a collapsed selection, the app requests one adjacent character on each side solely to decide word boundaries and discards that context. No surrounding text is passed to the provider. The code also rejects known sensitive package patterns, metadata hints, unsupported input types, no-personalized-learning fields and lock states. App metadata is not proof of sensitivity. Users should never enable it in sensitive apps. Unsupported custom views remain unsupported.
4. A focus generation and one-use ticket guard the destination. Selection changes invalidate the ticket. The service calls [commitText](https://developer.android.com/reference/android/accessibilityservice/InputMethod.AccessibilityInputConnection) at most once per accepted result and never triggers the editor action. The method returns no delivery receipt. History labels the attempt internally as Requested. A noncompliant editor can silently ignore it.
5. The [microphone service](https://developer.android.com/develop/background-work/services/fgs/service-types#microphone) is started from the visible app with microphone permission. This avoids relying on [background start exceptions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start). A service in standby does not start listening until a tap or a completed hold threshold.
6. [SpeechRecognizer](https://developer.android.com/reference/android/speech/SpeechRecognizer) is constructed per gesture on the main thread. Local-only mode never falls back to the default recognizer. Model support, audio routing, silence endpointing, partial text and maximum duration are device-dependent. The default provider may process speech remotely under its own terms. The preview is a rule-based formatter over the selected engine. It is not a trained replacement for Wispr’s models.

## Data lifecycle

| Data | Persistence | Boundary |
| --- | --- | --- |
| Audio | No application recording files | Handled by the selected speech recognizer. Its own policy applies. |
| Original and formatted results | Encrypted local history, seven days by default, maximum 100 | Expiry evaluated on read or write. A private app or history-off mode suppresses new disk history. |
| Last unsaved result | Temporary process memory | Dismiss, replace or end the process. No automatic clipboard fallback. |
| Dictionary and snippets | Android Keystore-backed AES-GCM | Matched locally. Up to 40 dictionary values can be supplied as hints to the on-device recognizer. |
| Preferences and approved package IDs | App-private preferences, Android backup disabled | Stored separately from encrypted text. No account, cloud sync or crash upload. |
| Clipboard and sharing | Explicit user action | Once copied or shared, text leaves the app’s retention controls. |

## Maintainer map

| File in `app/src/main/java/dev/justtalk/` | Responsibility |
| --- | --- |
| `MainActivity.java`, `Kit.java`, `Options.java`, `Art.java` | Insets, layout, graphics, Speech UI, history and preferences |
| `Session.java`, `BubbleService.java`, `Guard.java` | Foreground lifecycle, typed editor access, gestures, activation and single-use delivery |
| `Voice.java`, `Format.java` | Provider selection, error handling and transformations |
| `Store.java` | Keystore encryption, bounded history, per-app preferences and explicit copy |

The separate `fixture` module is a deterministic editor and fake recognizer for disposable Android emulators. It never opens the microphone. Shipping only the `:app` APK keeps it out of the product.

## Release constraints

Before store submission, review [Google Play Accessibility API rules](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) and the current foreground service requirements. The user must see a prominent disclosure and make an affirmative choice. This app does not declare itself an accessibility tool. Android may restrict sensitive permissions for sideloaded builds. Respect device policy. The in-app dictation path remains usable without the cross-app service.

For production, move costly encryption and persistence off the UI thread with ordered writes, add background expiry and explicit delivery diagnostics, test all supported OEMs, protect recent-task previews, localize interface strings and evaluate service battery impact. The CI key is ephemeral. Configure separately protected release signing for upgrade continuity.
