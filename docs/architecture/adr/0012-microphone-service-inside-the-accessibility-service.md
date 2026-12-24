# 0012. Run the microphone service inside the accessibility service

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §7.1 (JT-CAP-01), §13
- **Read this if you are…** building capture from the Bead, or the manifest

## Context

A Bead press happens while no Just Talk screen is visible. From Android 14 an ordinary app may not start a microphone foreground service then **[vendor]** (research 08 §4.1). An enabled accessibility service is bound with flags that lead to that access: undocumented, but the same in the code of Android 14, 16 and a 17-based tree **[source]** ([Android integration](../android-integration.md) §6; research 08 §4.2). One shipping open-source app works this way **[source]** (research 06 §B.3).

## Decision

1. At the press, the accessibility service promotes itself to a foreground service of type `microphone`. It stays one until the outcome, pauses included. The recorder is open only while listening.
2. A separate, short service captures for the Just Talk keyboard and for dictation inside the app.
3. Neither is in the foreground between dictations.
4. If a phone refuses the start, the Bead opens a small capture screen straight away, the first time too, and Health names the phone. Where S3 clears one, a transparent start replaces it.

Start paths: [Android integration](../android-integration.md) §6.

## Consequences

- The capture screen takes focus, so that dictation may end in "Insert here?".
- Each session shows a notification, silent and minimal. No standing notification starts a dictation.
- Google Play wants a declaration and a video for the microphone type **[vendor]** (research 08 §6.3).

## Revisit when

- **S3:** promotion fails, gives silence or misses T6 on a main maker's phone or on Android 17.
- **S1:** Google Play refuses the combination.

## Alternatives considered

- **The accessibility binding alone.** It helps only while the phone is awake, gives no notification, and leaves Android 17 to mute our cues (research 08 §4.3).
- **A second service for the Bead too.** One more start for Android to refuse, and no extra access.
- **A permanent foreground service.** Its notification never goes away (JT-REL-03).
- **A screen for every dictation.** Takes focus from the text box each time.

## Open questions for the brief

None at revision 4.
