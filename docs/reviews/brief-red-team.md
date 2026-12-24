# Red-team review of the design brief

An early version of the brief was reviewed from seven angles. This table lists what changed as a result in revision 2. Later revisions changed some of these points again: see [§19 of the brief](../00-design-brief.md#19-what-changed). The brief is what counts.

## What changed in revision 2

| Finding | Change |
|---|---|
| Zero-setup clean-up was weaker than Wispr Flow's | Tidy now resolves self-corrections, lists and paragraphs with a small on-device tagging model that can only delete and punctuate; Rewrite on the phone is free where the phone can run it; guided key setup moved earlier; hosted clean-up reopened as decision D4 |
| The Bead's mechanisms need Android 13 | Bead is Android 13+; the keyboard, Notes, tile and share target cover Android 10–12; first run adapts |
| A switched-off service cannot announce itself | "Needs you" is limited to what a live service can see; "Bead is off" is reported by the tile, notification, keyboard, widgets and the app |
| The guard would reject translation and custom Modes | Guard profiles per Mode: Faithful, Transform, Off |
| Nine default gestures on one small control | Three: tap, hold, drag. Labelled targets that act on release. Everything else is opt-in |
| Microphone opened at touch-down, before the gesture was known | The recorder starts when a touch is classified as a press; drags never open the microphone |
| Thirteen Bead states | Five looks, one hue, neutral Done and Needs you |
| Two outcomes for insertion, where Android often cannot confirm | Three outcomes: Inserted, Check it, Kept. Never a second attempt after text was sent |
| Cancel was destructive | Cancel is reversible for 24 hours |
| No accuracy promise | "It hears you right": a published quality bar, fix-it-once on doubtful words, teach from text |
| "Much better" was a claim, not a test | Nine head-to-head tests with published results |
| First run led with the hardest permission and a 640 MB download | First dictation inside the app within a minute on a bundled starter model; grants in stages |
| Customisation had no contracts | Settings registry, red switches, restore points, one bindings table, a skin contract with a validator, a sharing contract with a review sheet, a closed automation interface with three grants |
| Packaging contradicted the brief's own rule | A feature-by-feature table; assistive features free; the on-device version of a feature is never priced above the cloud version |
| The name had not been cleared | Working name only; decision D0 |
| No answer for banking apps, backup, languages, support, teams | Bank mode, backup and export, a per-language table, support commitments, team packs and managed configuration |
| Absolutes the product cannot guarantee | Reworded throughout: "survives ordinary kills", "avoids by default", "best effort, tested per phone maker" |
