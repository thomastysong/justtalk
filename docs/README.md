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

## Six promises

| | Promise | In practice |
|---|---|---|
| 1 | It hears you right | Doubtful words are marked. Tap one, fix it, and it stays fixed. |
| 2 | It lands, and you can see that it did | Speech is saved before anything else happens. Every dictation ends as *Inserted*, *Check it* or *Kept*. |
| 3 | It only changes what you allow | Default clean-up can delete, punctuate and format. It cannot write a word. The original is always kept. |
| 4 | It is yours, and you can check | On the phone by default. Every dictation has a Receipt that says what ran and where it went. |
| 5 | It is there, or it tells you why | When Android switches it off, you are told, with the steps to fix it. |
| 6 | It bends | Modes, per-app rules, gestures, skins, engines and automation, all exportable as files. |

## Start here

| If you want to… | Read |
|---|---|
| Understand the product in one sitting | [Design brief](00-design-brief.md) |
| Try the Bead | Open [`prototype/bead-lab/index.html`](../prototype/bead-lab/index.html) in a browser |
| See every screen | [`design/screens/`](design/screens/), explained in [Screens](ux/screens.md) |
| Check what it keeps from Wispr Flow | [Parity matrix](product/parity-matrix.md) |
| Check which complaints it answers | [Complaint resolution](product/complaint-resolution.md) |
| Build it | [From the preview to the design](product/preview-to-design.md), then the [architecture overview](architecture/overview.md) and the [roadmap](product/roadmap.md) |
| See the evidence | [Research index](research/README.md) |

## What is in this folder

| Folder | Contents |
|---|---|
| `00-design-brief.md` | The source of truth. If another document disagrees with it, the brief wins. |
| `product/` | [Requirements](product/prd.md), [Modes and customisation](product/modes-and-customization.md), [pricing](product/pricing-and-packaging.md), [roadmap](product/roadmap.md), parity, complaints |
| `ux/` | [The Bead](ux/bead-spec.md), [flows](ux/flows.md), [copy](ux/copy.md), [accessibility](ux/accessibility.md), screens |
| `design/` | [Design language](design/design-language.md), [tokens](design/tokens.json), screen images and their sources |
| `architecture/` | How it fits into Android: [integration](architecture/android-integration.md), [insertion](architecture/insertion-engine.md), [speech](architecture/speech-pipeline.md), [text](architecture/text-pipeline.md), [data and privacy](architecture/data-privacy-security.md), [reliability](architecture/reliability-health.md), [automation](architecture/automation-api.md), [tests](architecture/test-strategy.md), [licences](architecture/licence-register.md), [decisions](architecture/adr/README.md) |
| `research/` | Feature inventory, complaint ledger, opportunity map and the reports behind them |
| `../prototype/bead-lab/` | One-file interactive prototype of the Bead |

## How far to trust it

- **Nothing in this design has been tested on a phone.** The preview has been exercised on a virtual Android 15 device only. Platform behaviour comes from documentation, source code and public reports. The risky parts are listed as spikes in the [roadmap](product/roadmap.md) and come first.
- **Most facts about other products were read as search extracts**, not on the original page. The research labels its confidence claim by claim.
- **Prices and performance numbers for Just Talk are targets**, not measurements.

## Independence

Just Talk is an independent design with its own name, look, wording and architecture. It is not affiliated with or endorsed by Wispr or any other company named in the research. Product names belong to their owners. The research used public information and open-source projects under their licences; no proprietary code, prompts or assets were used.
