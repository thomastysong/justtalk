# 0003. Insert through the accessibility input connection

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §7.4 (JT-INS)
- **Read this if you are…** building the inserter or choosing a rung for an app

## Context

From Android 13 an accessibility service can hold an input connection beside the user's keyboard. `commitText` writes at the caret, needs no clipboard and first finishes the word the keyboard was composing. It returns nothing and can be dropped silently **[source]** (research 08 §2.1; research 14 §2).

Evidence from real apps is thin, and other projects' **[spike S2]**: 12 of 12 native insertions on one Samsung phone, 5 of 5 in Chrome on an emulator, 4 of 5 verified in Gmail (research 14 §3). Google Docs, games and Flutter are unproven.

## Decision

One ladder; the Bead starts at rung 2. Detail: [insertion engine](../insertion-engine.md) §3.

| Rung | Method | Condition |
|---|---|---|
| 1 | Just Talk keyboard's own connection | That keyboard is in use; no other rung follows |
| 2 | Commit through the accessibility connection | The Bead's default |
| 3 | Paste, with a sensitive clip that clears itself | Clipboard rung allowed; always announced |
| 4 | Set-text | Text box proven empty |
| 5 | *Kept* | Nothing above worked |

- Fetch the connection again for every write and test it for null, so a stale one is never used. That alone does not cure "works for the first message only": there the connection is live, but the app has replaced its text box. After three such misses in a row †, the next dictation in that app starts at paste, or shows the *will be kept* badge.
- Read off the main thread; a read can block for 2 seconds **[source]** (research 14 §2.2).
- Where an App Rule, shipped or the user's, hides the Bead, the accessibility service writes to no box, marked or not: the dictation ends *Kept* (brief §6.4). A box marked accessibility-sensitive gets no write in banking, payment and password-manager apps, even where the user has brought the Bead back; elsewhere one, ending *Check it* (JT-INS-01). The Just Talk keyboard cannot see the mark, and works as in any app.
- Moving down a rung follows [0004](0004-three-insertion-outcomes.md).

## Consequences

- The connection has no composing text **[source]**. On the Bead path, Live text is our own overlay and live typing is emulated.
- From Android 14, sensitive boxes hide their nodes and events from us, yet the connection still reaches them **[source]** (research 14 §2.3).

## Revisit when

- **S2:** rung 2 delivers in the main text box of fewer than 45 of 50 apps (proposed) on a reference phone.
- **S2:** on Android 17, apps that restart input twice drop our commits, as reported for one keyboard (research 14 §3.1).
- **S1:** Google Play objects to typing this way.

## Alternatives considered

- **Splice with set-text.** Rewrites the whole box; can destroy a draft.
- **Paste first.** Always loses what the user copied.
- **Key events.** No project read shows them working where a commit fails. Compatibility pack only.
- **Keyboard only.** Often a switch before every dictation.

## Open questions for the brief

None at revision 4.
