# 0002. The Bead requires Android 13; the app requires Android 10

- **Status:** Proposed (draft for review); the owner decides D6
- **Owner document:** [design brief](../../00-design-brief.md) §5, §13, §17 (D6)
- **Read this if you are…** setting version checks, writing first run, or answering "why is there no Bead on my phone?"

## Context

The input connection that lets an accessibility service type as a keyboard does arrived in Android 13 (API 33) **[source]** (research 08 §2.1). Before that a service has two ways to write, and both cause damage:

- **Set-text** replaces the whole box. On Android 11 another project saw the placeholder "Message" typed in front of the user's words in WhatsApp and Telegram (research 14 §3.1, #314) **[spike]**.
- **Paste** replaces what the user had copied, and the Bead cannot restore it **[source]** ([insertion engine](../insertion-engine.md) §11).

Android 11 and 12 are about 10.5% and 9.6% of devices, from press coverage of Google's figures (research 04 §2.13). The share on Android 10 is not established.

## Decision

| Android | Offered |
|---|---|
| 13 and later | Everything |
| 10–12 | Just Talk keyboard, Notes, tile, share target, selection action |
| Below 10 | Not installable |

On 10–12, first run never offers the Bead, and the Bead destination explains why and leads to the keyboard's settings. Code asks for the capability, never the version number, so a spike result changes one file.

## Consequences

- The keyboard must be a complete product by itself, which is why it ships first (M1a).
- One insertion design serves the Bead, not one per Android generation.
- At least a fifth of devices never see the main surface. The store listing must say so in the same sentence as any claim about the Bead (brief §14).
- The service should not be listed in Android's settings on 10–12. Whether a version-qualified resource can hide it is not established **[spike S1]**.
- Android 17's input connection is assumed, not read or tested **[spike S2]**.

## Revisit when

- **S11** passes: a Bead on Android 11–12 that only calls up the Just Talk keyboard, with at least 99% (proposed) of trials ending *Inserted*. That needs a change to the brief, and M2 at the earliest.
- **S2** shows the connection failing on Android 13 or 17 on a main phone maker.

## Alternatives considered

- **Bead from Android 10, using paste and set-text.** Ships the mechanisms behind the largest complaint to people who cannot know why it fails.
- **Bead from Android 11, calling the keyboard.** Unproven; needs a third set-up step. This is S11.
- **Android 13 for the whole app.** Shuts out people the keyboard serves well.

## Open questions for the brief

None at revision 4.
