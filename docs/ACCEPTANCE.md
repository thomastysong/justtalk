# Android acceptance plan

These are release criteria. A passing build covers the automated subset only.

## Verified on 23 December 2026

[Android workflow 51475428258](https://github.com/thomastysong/justtalk/actions/runs/51475428258) passed on commit [d87eeba](https://github.com/thomastysong/justtalk/commit/d87eeba45af33178636513b0cb92223ab5ec85b3). This is an Android 15 x86_64 emulator using a Pixel 6 profile. The external provider returned a fixed string. Audio was never recorded.

| Check | Result |
| --- | --- |
| Formatting, spacing, guard and permission policy | 40 JVM assertions passed |
| APK | Debug APK verified with APK Signature Scheme v2 |
| Navigation and persistence | Activity opened, five screens rendered, vocabulary and history round trips passed, clearing and history-off checks passed |
| Separate Android editor | The bubble appeared, the original/cleaned switch was exercised twice and no text was inserted before approval |
| Approved delivery | The target received “Meet at 3 pm.” exactly once. Removing app consent hid the bubble. |

The SHA-256 of the extracted APK is `1cf41d95f8c28eb0dcde942b1d79cfff243e9efaeb71a0cda2f2a60487328ea6`. The download ZIP has its own digest. Other runs generate different debug keys and hashes.

## Automated checks

- Run `bash checks/run.sh` on JDK 17. The JVM suite covers literal and overlapping replacements, whole-phrase snippets, case and punctuation, English-only rules, sensitive fields, opt-in, lock state, selection generations, single consumption, missing connections and cancel.
- Run `gradle :app:assembleDebug :app:assembleDebugAndroidTest :fixture:assembleDebug` with Gradle 8.11.1. The application has no dependency on the fixture. The test APK is separate.
- On a fresh GitHub-hosted Android 15 emulator the workflow launches the activity, renders five views, exercises a sample, tests dictionary and Android Keystore round trips, checks that example phrases are absent from persisted ciphertext, clears history and checks retention opt-out.
- The optional fixture scenario enables only test components on the disposable emulator. It drives a native button click through an Accessibility IME overlay in a separate editor, supplies deterministic recognition callbacks without audio and checks zero writes before approval, one correctly formatted delivery after approval, and disappearance after removing that app. The fixture is never part of the distributed app. Do not run the fixture setup on your phone.

## Real-device scenarios to run before distribution

Test with a Pixel, a recent Samsung phone, a foldable on both displays and a low-memory phone. Include Android 13, 14, 15, 16 and 17 where devices are available. Exercise Gboard, Samsung Keyboard and a physical keyboard. Try Messages, a notes editor, a mail body, a work messenger, a browser text area and a custom editor. Do not use real credentials, payments or personal messages. Use a disposable account and never press Send during validation.

| Test | Steps | Expected or required result |
| --- | --- | --- |
| First use | Decline both optional permissions, inspect the sample, then allow only the mic. | Sample works without saving. Talk works with a compatible recognizer. No floating control until setup. |
| App scope | Choose Notes alone. Start a session. Switch between Notes and a second editor. Remove Notes. | Only the approved editor shows the bubble. Removing approval suppresses it. |
| Clipboard | Copy a harmless marker. Insert a dictation directly, then move focus during another. | Marker survives. The second result never appears in a different field. Recovery offers only text the engine actually returned. |
| Stale result | Change editors, move the caret, rotate or fold during recognition. Tap confirm twice. | At most one request in the original editor. A stale result cannot be committed elsewhere. |
| Privacy | Try password, PIN, numeric, phone, no-personalization and locked states in a test editor. | No bubble or insertion. Also verify overlaid system prompts. App allowlisting remains essential because editor metadata is imperfect. |
| Gesture collisions | Tap, hold then release, cancel, drag across screen, drop at bottom, resume. | Each gesture has a single outcome. Shrinking retains a minimum 48 dp target. Placement survives snooze. |
| Delays | Interrupt network, deny mic, make recognizer busy, switch locale, disable service. | Clear provider or permission feedback. No unrequested network fallback or automatic resend. Verify partial text survives when available. |
| User control | Use “um, meet at four pm, actually three pm”, then try Verbatim and a snippet. | Review makes substitutions visible. No silent sending. Original text remains accessible. |
| Lifecycle | Test battery saver, provider death, phone call, lock/unlock, force stop and restart. | Mic stops on cancel. Reopen to explicitly start standby after a stop. Recovery behavior documented by OEM. |
| Fold and resize | Change display while recording, then in split screen and landscape. Test font scaling at 200%. | No commit to a different pane. Controls remain reachable. Verify unseen hinge and IME interactions physically. |
| Accessibility | Use TalkBack, Switch Access, reduced motion and a Bluetooth keyboard. | Controls have actionable labels. No hold-only path. Check focus order, state announcements and keyboard gating. |

## What would demonstrate improvement?

For each supported editor run 100 insertions covering empty input, mid-sentence, selection, repeated taps and app switching. Measure the actual editor contents in a controlled test app. Calling Android’s void commit method does not prove delivery.

| Proposed target | Measurement |
| --- | --- |
| Zero wrong-field writes, duplicate requests, unsolicited sends or unsolicited clipboard writes | Gate every candidate on adversarial focus and cancellation cases. A single failure blocks release. |
| At least 99.5% exact successful insertions in supported ordinary fields | Aggregate at least 1,000 attempts and report per-editor failures. Inspect leading spaces, selection and composing spans separately. |
| p95 under 500 ms to listening and under 1.5 s from stop to draft on a warm local model | Instrument touch, ready, end, first final and review. Break out cold starts and model downloads. |
| At least 25% fewer manual edits per 100 words versus the current baseline | Paired trials with matched microphones, quiet/noisy rooms and randomized order. Include names, numbers, negatives, accents and technical vocabulary. Report uncertainty and raw provider errors separately from cleanup errors. |
| No loss of finalized text during the tested interruptions | Count only finalized results. Report unrecoverable partial speech separately. |
| Standby overhead under one percentage point of battery in an eight-hour A/B run | Compare the same device, network and screen conditions across repeated runs. Verify the device mic indicator stays off in standby. |

Do not report these as observed improvements until independently reproduced. Store only aggregate timing, error codes and test-case IDs for this evaluation. Production telemetry is absent.
