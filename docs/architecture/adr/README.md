# Architecture decision records

- **Status:** proposed; follows design brief revision 4
- **Owner document:** [design brief](../../00-design-brief.md), revision 4. Where a record and the brief disagree, the brief wins.
- **Read this if you are…** about to build on, question or reverse one of the fifteen decisions below; or writing up a spike whose result could change one

Each record holds one decision: why it was made, what it costs, and what result would reopen it. Detail lives in the specification each record links to.

## The records

All fifteen are **Proposed**. "First needed" is the milestone that builds on the decision.

| # | Decision | Brief | Reopened by | First needed |
|---|---|---|---|---|
| [0001](0001-accessibility-overlay-not-system-alert-window.md) | Draw the Bead as an accessibility overlay; never ask for "Display over other apps" | §5 | S1, S2, S8 | M1b |
| [0002](0002-bead-requires-android-13.md) | The Bead needs Android 13; the app needs Android 10 | §13, D6 | S2, S11 | M1a |
| [0003](0003-insert-through-the-accessibility-input-connection.md) | Insert by committing through the accessibility input connection | §7.4 | S1, S2 | M1b |
| [0004](0004-three-insertion-outcomes.md) | Three outcomes, and at most one unconfirmed write | §7.4 | S2, S9, T3 | M1a |
| [0005](0005-record-first-journal.md) | Write the recording to a journal before anything else | §7.1 | S5, T2, T6 | M1a |
| [0006](0006-engines-in-a-separate-process.md) | Run engines in a separate process | §7.2, §13 | S5 on S4's phones | M1a |
| [0007](0007-on-device-by-default-with-user-keys.md) | On this phone by default; the user's own keys as the upgrade | §7.2, §10, D4, D9 | S5, S6 | M1a; keys M2 |
| [0008](0008-tidy-is-rules-and-cannot-add-words.md) | Tidy is rules, and cannot write a word you did not say | §7.3, D19 | S6 | M1a |
| [0009](0009-settings-registry-as-single-source.md) | Declare every setting once, in one registry | §11.1 | No spike: M2 scope review, T13 | M1a |
| [0010](0010-one-hue-means-microphone-open.md) | One hue, and it means the microphone is open | §6.1, §11.3, D5 | S3, S8, T9 | M1a |
| [0011](0011-bank-mode-owns-the-accessibility-shortcut.md) | Android's accessibility shortcut turns Just Talk on and off, and never starts a dictation | §6.4, D20, D21 | S4, S8, S10 | M1b |
| [0012](0012-microphone-service-inside-the-accessibility-service.md) | Run the microphone foreground service inside the accessibility service | §7.1, §13 | S1, S3 | M1b |
| [0013](0013-sherpa-onnx-speech-only-runtime.md) | Use sherpa-onnx, built speech-only, as the on-device runtime | §7.2, §13, §14 | S5, S7, S13 | M1a |
| [0014](0014-two-editions-one-network-module.md) | Two store editions, one network module | §10.1, D9 | S1, L4 | M1a; offline edition M3 |
| [0015](0015-written-from-scratch-not-forked.md) | Write Just Talk from scratch; do not fork an open-source keyboard | §14, D10, D17 | S9 | M1a |

S1–S16 and L1–L9 are the spikes in the [roadmap](../../product/roadmap.md) §4. T1–T13 are the release tests in brief §2.1. D numbers are the owner's decisions in brief §17.

**If one falls, check the others.** 0002 rests on 0003, and so does 0004 on the Bead. 0006 needs 0005 to replay audio. 0007 depends on 0008 for clean-up without a network and on 0013 for speech, and 0014's offline edition depends on 0007. 0001, 0003, 0011 and 0012 share one accessibility service: if Google Play refuses it (S1), all four fall and the Just Talk keyboard becomes the main surface.

Technology choices that have no record yet are marked "To write" in the [overview](../overview.md) §12.

## How sure we are

Nothing here was tested on a device. Claims carry the same marks as the other architecture documents:

| Mark | Meaning |
|---|---|
| **[source]** | Verified at source: the research read the platform code. Phone makers' builds may differ |
| **[vendor]** | Vendor documentation, mostly seen as search extracts |
| **[spike]** | To prove in a spike, named where there is one. Includes other projects' measurements and reports |
| not established | The research has no answer |

"Research 08 §3.1" is section 3.1 of report 08 in [`../../research/`](../../research/). Numbers marked "proposed" or "starting value" are ours, to be tuned.

## Status values and changes

| Status | Meaning |
|---|---|
| Proposed | Follows the brief; awaiting review or a spike |
| Accepted | Reviewed, and every spike that could reopen it before its milestone has reported |
| Superseded by *n* | Replaced. The file stays, with a link to its successor |

1. A spike report names each record it touches and says *holds*, *amend* or *supersede*.
2. An amendment changes numbers or conditions. A changed decision needs a new record with the next free number, and a change to the brief first if the brief states the old decision.
3. Numbers are never reused.
4. A new record uses these headings, in under 450 words: Status, Context, Decision, Consequences, Revisit when, Alternatives considered, Open questions for the brief. "Revisit when" names a spike, test or date.

## Open questions for the brief

None at revision 4.
