# Status

Updated 24 December 2026. This page says where the design work stands, so that it can be picked up from any device.

## Done

- Research: Wispr Flow's features (268 rows), its reported problems (22 groups), competitors, the Android platform and speech engines.
- Design brief, revision 4. It is the source of truth: if another document disagrees, the brief wins.
- Product, UX and architecture specifications, each checked once by a second reader.
- 63 screens, with their sources, and an interactive model of the Bead.

## In progress

- Carrying the last decisions from the brief into every other document. Until this is finished, some documents may differ from the brief in small points.
- The fixes on the screens and the prototype listed below. Ten screens (More, Hide, Move, Review, the two Modes screens, Disclosure, Privacy, Health and the interactive Bead) were reviewed and are finished.

## Next

1. A full review of the package: parity, complaints, Android feasibility, consistency, visual design, accessibility, privacy, and fitness for the public.
2. Fix what the review finds.
3. Owner's decisions, brief [section 17](00-design-brief.md#17-decisions-for-the-owner). The name comes first (D0).

## Known fixes still to make

| Where | What |
|---|---|
| App Rules screen | Name password apps beside banks and payments |
| Bead look screen | The setting "When idle": Stay, Shrink or Tab |
| First-run screens | A Back control on every step after the first, and "Not now" where a step can wait |
| Model size on two screens | About 670 MB, not 640 MB |
| Tally Light and Blend screens | Bring the drawn shapes and colours into line with the [design language](design/design-language.md), sections 13 and 15.3 |
| History screens | A border on the search box, a way to Recently deleted, trash icons on delete buttons |
| Prototype | Recording starts about 100 ms into the press; ignore a second press within 500 ms; "Original" on the strip after a rewrite; Move and Ask under More; a title without the word "Lab" |

## How to continue

- The work is on the branch `claude/keen-cori-v1odsf`. The app itself has not been changed there.
- Screens are drawn from `docs/design/canvas/` with the [drawing tools](../tools/design/README.md).
- What to build first in the app: [From the preview to the design](product/preview-to-design.md).
