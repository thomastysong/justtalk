# 0010. One hue, and it means the microphone is open

- **Status:** Proposed (draft for review); the owner decides D5
- **Owner document:** [design brief](../../00-design-brief.md) §6.1, §11.3 (JT-STU-01), §12
- **Read this if you are…** drawing the Bead, theming the app, writing a skin or its validator

## Context

People must see at a glance whether they are being recorded. Android 12 and later show a microphone indicator **[vendor]** (research 08 §4), but it is small and the same for every app. If colour also marks buttons, success and errors, it stops answering that question.

## Decision

1. The Bead has one hue: in the default skin, Beacon `#FF5A1F`.
2. An open microphone is shown three ways: the hue, a clear step up in size (hands-free, the pill is that step), and a running timer.
3. Hue and size change when the microphone opens and go back when it closes. The timer, the open cue and the word "Listening" wait for the first audio; until then the label is "Starting…". In a hold the timer joins when the hold is confirmed.
4. The hue appears nowhere else: not on buttons, links, marketing or the app icon at rest. A truthful picture of a listening Bead may show it.
5. Every skin has exactly one microphone-open colour, the same in light and dark, used for nothing else in that skin. The validator refuses any other fill closer than ΔE 25 (a starting value) and any skin that loses the listening cue with reduced motion.

Rules and numbers: [design language](../../design/design-language.md) and [Modes and customisation](../../product/modes-and-customization.md) §13.

## Consequences

- Hue on a live screen means the microphone is open, which a frame-capture test can check against the recorder.
- Done and problems need their own outlines on the Bead, and *Check it* its own glyph, since colour cannot tell them apart. Mint and Raspberry stay inside the app.
- Beacon has only 2.9:1 contrast on Porcelain `#F7F7F5`, below the 3:1 required, so the Bead always wears a two-tone edge.
- Skins that follow the wallpaper may not take the microphone colour from it.

## Revisit when

- **S3:** the hue cannot follow the real recorder state on a main maker's phone.
- **S8** or **T9:** people, including those who do not see the hue, cannot tell open from closed.
- Checks on real displays show ΔE 25 is too small.

## Alternatives considered

- **A colour for each state, or for errors.** Relies on telling colours apart, and weakens the signal that matters.
- **Beacon as a general accent.** Better-looking buttons, no meaning.
- **Hue from the first audio.** With a slow headset the microphone would be open without it.
- **Android's indicator only.** Easy to miss, and does not say which app is listening.

## Open questions for the brief

None at revision 4.
