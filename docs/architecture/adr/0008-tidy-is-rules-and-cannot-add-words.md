# 0008. Tidy is rules, and cannot write a word you did not say

- **Status:** Proposed (draft for review); the owner decides D19
- **Owner document:** [design brief](../../00-design-brief.md) §7.3 (JT-TXT), T10
- **Read this if you are…** building clean-up, its tests, or the words that describe it

## Context

Default clean-up runs on every dictation, so it must be fast and keep the meaning. One developer's English desktop test compared two approaches (research 15 §3.1) **[spike S6]**:

| | Delete-only rules | Rules, small language model and checks |
|---|---|---|
| Fillers fixed | 95.5% | 95.5–100% |
| Self-corrections fixed | 0% | 96–100% |
| Clean sentences changed | 0% | Up to 8% |
| Spoken words lost | None | 0–4 per test set |

Those rules had none for corrections; what Tidy's adds is unmeasured. On phones, such models take 0.45 s (flagship) to 8 s (budget) (research 15 §1) **[spike S6]**. T4 allows 0.6 s for everything.

## Decision

1. Tidy, the default level, is rules, plus a small punctuation model where the recogniser gives no punctuation.
2. It can delete, punctuate, break lines, format numbers, and put a corrected word in the place of the one it corrects ("two coffees, actually make that three" becomes "three coffees"). That is its only move. Its [rules](../text-pipeline.md) return operations, never text, and none can hold a word.
3. A correction needs a cue and a like-for-like swap, never one whose second part starts its own clause.
4. A run-time check: every word leaving Tidy also entered it, in the same order except for a recorded swap. If not, the text from before Tidy is used.
5. Language models run only where the user chose them, never in Tidy.

## Consequences

- "Tidy cannot write a word you did not say" becomes testable (T10).
- Free-form changes of mind stay as spoken; *Try another Mode › Clear* is offered from M2. Copy never says Tidy "fixes your corrections".
- Each language needs its own rules: English from M1a, five more with M2 (brief §9).

## Revisit when

**S6** shows either:

- a keep-or-drop tagging model that beats rules on edits per 100 words, loses no more words and adds at most 50 ms (proposed) at p95 on the 4 GB phone. It only deletes, so this decision holds;
- a rule that changes clean sentences. That rule is removed.

## Alternatives considered

- **Small language model by default.** Slow, and damages clean text.
- **Provider clean-up by default.** Breaks [0007](0007-on-device-by-default-with-user-keys.md).
- **Tagging model now.** None ready and licensed (research 15 §9).
- **No clean-up.** Filler removal is much of what people praise (research 15 §1).

## Open questions for the brief

None at revision 4.
