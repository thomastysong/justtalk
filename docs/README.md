# Just Talk design package

**Speak, and the right words land in whatever app you are using.** Just Talk is a design for an Android-only voice-dictation app. A small floating control, the **Bead**, sits beside your own keyboard: tap it or hold it, talk, and clean text appears in the text box. It works on the phone, with no account, and almost everything about it can be changed.

This folder describes the **full product**: research, product and interface specifications, architecture, screens and an interactive prototype. The repository also holds a **working Android preview** (see the [project README](../README.md)), which covers part of it. "Just Talk" is a working name.

**Two sets of documents, two jobs.** [PRODUCT.md](PRODUCT.md), [ARCHITECTURE.md](ARCHITECTURE.md) and [ACCEPTANCE.md](ACCEPTANCE.md) describe the preview as it is built today. Everything else here describes where the design is going. [From the preview to the design](product/preview-to-design.md) lists what is built, what differs, and the order to build the rest.

<p>
  <img src="design/screens/Main.png" width="200" alt="Holding the Bead to talk in a messaging app">
  <img src="design/screens/BeadDone.png" width="200" alt="Text inserted, with a one-tap Undo">
  <img src="design/screens/Modes.png" width="200" alt="Modes that switch by app">
  <img src="design/screens/Health.png" width="200" alt="Health, which says whether Just Talk is working">
</p>

## For the owner: two minutes

- **What was designed:** a floating control and a voice keyboard for Android, the app around them, and how to build both. [See the screens](ux/screens.md), or download [the Bead model](../prototype/bead-lab/index.html) and open it in a browser.
- **Why it should be better:** of 268 Wispr Flow features, the design aims to better 116, match 70, replace or partly match 54 and leave out 28. Of 22 groups of complaints, 3 are designed out and 19 reduced. These are design judgements; nothing has been tested on a phone.
- **Decide now:** the name and application id (D0), who publishes it (D11) and the first markets (D23). [All decisions](00-design-brief.md#17-decisions-for-the-owner).
- **Do next:** change the application id, then start the five jobs in [the build path](product/preview-to-design.md#6-build-path).

## Six promises

| | Promise | In practice |
|---|---|---|
| 1 | It hears you right | Doubtful words are marked. Tap one, fix it, and it stays fixed. |
| 2 | It lands, and you can see that it did | Speech is saved before anything else happens. Every insertion ends as *Inserted*, *Check it* or *Kept*. |
| 3 | It only changes what you allow | Default clean-up can delete, punctuate and format. It cannot write a word you did not say. The original is always kept. |
| 4 | It is yours, and you can check | On the phone by default. Every dictation has a Receipt that says what ran and where it went. |
| 5 | It is there, or it tells you why | When the phone switches it off, you are told the next time you open Just Talk, with the steps to fix it. |
| 6 | It bends | Modes (saved ways of writing), rules per app, gestures, looks, speech engines and automation, all exportable as files. |

## Start here

| If you want to… | Read |
|---|---|
| Understand the product in about ten minutes | [Design brief](00-design-brief.md), sections 1, 2 and 17. The rest is reference. |
| Try the Bead | Download [`prototype/bead-lab/index.html`](../prototype/bead-lab/index.html) and open it in a browser |
| See every screen | [`design/screens/`](design/screens/), explained in [Screens](ux/screens.md) |
| Check what it keeps from Wispr Flow, and what it leaves out | [Parity matrix](product/parity-matrix.md), 268 rows compared |
| Check how it answers each complaint, and where only in part | [Complaint resolution](product/complaint-resolution.md) |
| Build it | [From the preview to the design](product/preview-to-design.md), then the [architecture overview](architecture/overview.md) and the [roadmap](product/roadmap.md) |
| See the evidence | [Research index](research/README.md) |
| See what is done and what comes next | [Status](STATUS.md) |

## What is in this folder

| Folder | Contents |
|---|---|
| `00-design-brief.md` | The source of truth. If another document disagrees with it, the brief wins. |
| `product/` | [Requirements](product/prd.md), [Modes and customisation](product/modes-and-customization.md), [pricing](product/pricing-and-packaging.md), [roadmap](product/roadmap.md), [parity](product/parity-matrix.md), [complaints](product/complaint-resolution.md), [preview compared with the design](product/preview-to-design.md) |
| `ux/` | [The Bead](ux/bead-spec.md), [flows](ux/flows.md), [copy](ux/copy.md), [accessibility](ux/accessibility.md), [screens](ux/screens.md) |
| `design/` | [Design language](design/design-language.md), [tokens](design/tokens.json), [screen images](design/screens/) and their [sources](design/canvas/) |
| `architecture/` | How it fits into Android: [overview](architecture/overview.md), [integration](architecture/android-integration.md), [insertion](architecture/insertion-engine.md), [speech](architecture/speech-pipeline.md), [text](architecture/text-pipeline.md), [data and privacy](architecture/data-privacy-security.md), [reliability](architecture/reliability-health.md), [automation](architecture/automation-api.md), [tests](architecture/test-strategy.md), [licences](architecture/licence-register.md), [decisions](architecture/adr/README.md) |
| `research/` | [Index and method](research/README.md), [feature inventory](research/00-wispr-flow-feature-inventory.md), [complaint ledger](research/00-complaint-ledger.md), [opportunity map](research/00-opportunity-map.md) and the reports behind them |
| `reviews/` | [What the first review of the brief changed](reviews/brief-red-team.md) |
| `../prototype/bead-lab/` | Interactive model of the Bead, in one file. It loads its fonts from Google Fonts. |

## How far to trust it

- **Nothing in this design has been tested on a phone.** The preview has been exercised on a virtual Android 15 device only. Platform behaviour comes from documentation, source code and public reports. The risky parts are tried first, in short experiments on real phones (the [roadmap](product/roadmap.md) calls them spikes).
- **Most facts about other products were read as search extracts**, not on the original page. The research labels its confidence claim by claim.
- **Prices and performance numbers for Just Talk are targets**, not measurements.

## Independence

Just Talk is an independent design with its own name, look, wording and architecture. It is not affiliated with or endorsed by Wispr or any other company named in the research. Product names belong to their owners. The research used public information and open-source projects under their licences; no proprietary code, prompts or assets were used.
