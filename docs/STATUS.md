# Status

Updated 24 December 2026. This page says where the design work stands, so that it can be picked up from any device.

## Done

- Research: Wispr Flow's features (268 rows), its reported problems (22 groups), competitors, the Android platform and speech engines.
- Design brief, revision 4. It is the source of truth: if another document disagrees, the brief wins.
- Product, UX and architecture specifications, each checked once by a second reader.
- 63 screens, with their sources, and an interactive model of the Bead.

- The last decisions carried from the brief into every other document.

## In progress

- A full review of the package by eight independent readers: parity with Wispr Flow, complaints, Android feasibility, consistency, visual design, accessibility, privacy, and fitness for the public. Every finding is checked by a second reader before anything is changed.
- Finishing the interactive model of the Bead.

## Next

1. Fix what the review finds.
2. Owner's decisions, brief [section 17](00-design-brief.md#17-decisions-for-the-owner). The name comes first (D0).

## Known fixes still to make

| Where | What |
|---|---|
| Prototype | Recording starts about 100 ms into the press; ignore a second press within 500 ms; "Original" on the strip after a rewrite; Move and Ask under More |
| Disclosure, Access log and dictation screens | The lines on what is read must say as much as the [wording document](ux/copy.md) does |
| Look screen | Small pictures of the finished Tally Light and Blend skins |
| Languages screen | Japanese should follow the planned engine |

## How to continue

- The work is on the branch `claude/keen-cori-v1odsf`. The app itself has not been changed there.
- Screens are drawn from `docs/design/canvas/` with the [drawing tools](../tools/design/README.md).
- What to build first in the app: [From the preview to the design](product/preview-to-design.md).
