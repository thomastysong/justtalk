# 0015. Write Just Talk from scratch; do not fork an open-source keyboard

- **Status:** Proposed (draft for review); the owner decides D10
- **Owner document:** [design brief](../../00-design-brief.md) §14, §17 (D10, D17)
- **Read this if you are…** tempted to copy a file, or asking why there is no typing keyboard

## Context

Open-source dictation for Android exists. The closest project (Apache-2.0) is a full typing keyboard with on-device engines and a floating button, and its code records about a dozen insertion bugs (research 06 §0, §B.3). A fork looks like the quicker start. But this design begins elsewhere: a journal, proof of landing, and the user's own keyboard kept.

## Decision

1. The Bead, the Just Talk keyboard, the pipeline and the screens are our own code.
2. MIT and Apache projects are read to learn. Copying a file first needs a signed row in the [licence register](../licence-register.md) and a check of its own header.
3. GPL, AGPL and LGPL projects give ideas only, until D1 is decided. No MPL file is copied into our code either; a library may contain unmodified ones.
4. Prompts are never copied (brief §14).

Libraries are a separate matter ([0013](0013-sherpa-onnx-speech-only-runtime.md)).

## Consequences

- The journal, three outcomes, two processes and settings registry are built in from the start.
- We inherit no other project's structure, look or duties, and D1 stays open.
- Known bugs must be met in tests, not in the field. They feed the [insertion engine](../insertion-engine.md) §13 and S2.
- There is no typing keyboard. The voice keyboard answers most requests for a keyboard surface (D17).

## Revisit when

- **D17**, at the end of M1a: S9 finds that the common keyboards need more than two taps to reach ours. A typing keyboard then moves up, and a fork is weighed again for that part alone.

## Alternatives considered

- **Fork the closest project.** Brings a typing keyboard at once, and its upkeep. Single files may carry other terms (research 06 §C.7).
- **Fork a GPL keyboard.** Decides D1 by accident.
- **Fork only the accessibility service.** Its order of fallbacks is not ours (research 06 §B.4; [0003](0003-insert-through-the-accessibility-input-connection.md)).

## Open questions for the brief

None at revision 4.
