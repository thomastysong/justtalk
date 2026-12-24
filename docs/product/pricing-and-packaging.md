# Pricing and packaging

**Status:** draft for review; follows brief revision 4.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md): §2 ("no surprises"), §15 (packaging), §16 (milestones) and §17 (D2, D4, D9, D11, D12, D18). If this document and the brief disagree, the brief wins.
**Read this if you are…** building the entitlement and billing module; designing any screen that shows a Pro label, a price or a lock; writing the store listing; setting the price; or deciding what the business must be (D18).

**Standing of the facts used here**

- Nothing was tested on a device or in the Play Console.
- Other products' prices come from research 07 and 03 with those reports' confidence labels. Most were read as search excerpts.
- **The research establishes nothing about how Google Play billing behaves** (research 08 §6.3 puts it out of scope). Statements about it are requirements on the design, marked *to prove* and listed in §6.8.
- Every number in §8 is an assumption for the owner to edit. None is a forecast.
- This document owns `JT-PKG-…`. Assumptions are `H…`, owner decisions `PD…`, billing checks `B…`, acceptance criteria `AC-PKG-…`. In the ID, *Brief* and *Created by* columns, § means the brief.

---

## 1. The model on one page

| | What the user pays | What it is |
|---|---|---|
| **Free** | Nothing. No account. No word, minute, session or day allowance. | Everything that starts and lands a dictation, on every surface, on the phone or with the user's own key. Everything a reported complaint depends on. Every assistive feature. |
| **Pro** | One purchase through Google Play. Hypothesis: US$14.99–24.99, regional prices, covers every 1.x release (D2). | Authoring tools and automation depth: fifteen named items (§3.7), the first of them in M3. Nothing in Pro is needed to dictate. |
| **"I rely on voice input"** | Nothing. One switch, no proof asked, no record kept (D12). | Unlocks everything in Pro. |
| **Hosted relay credit** | Prepaid, no account. Exists only if D4 says build. | Text-only Rewrite on a server Just Talk pays for. The only metered thing. |

## 2. Packaging rules

Each rule is a requirement, enforced without accounts.

| ID | Rule | Brief | Enforced by |
|---|---|---|---|
| JT-PKG-01 | **Shipped free stays free.** A feature that has appeared without a Pro label in any build given to anyone outside the team is free for everyone, permanently. | §2 | Check C1 |
| JT-PKG-02 | **Pro is labelled from the first build** it appears in, test builds included, even where it is unlocked for testing. | §15 | Check C3 |
| JT-PKG-03 | **The on-device version of a feature is never priced above its cloud version.** (a) A Pro gate never depends on the engine tier. (b) Nothing in Free or Pro counts words, minutes, sessions or days of use. (c) The hosted relay is the only priced compute; Rewrite on the phone is free where the phone can run it. | §2, §7.2 | Check C5 |
| JT-PKG-04 | **Nothing a complaint depends on is Pro** or sits in Advanced. | §5.1 | Check C4; §3.7 |
| JT-PKG-05 | **Assistive features are free for everyone** (list in §4.1). | §15 | Check C4; §4.1 |
| JT-PKG-06 | **"I rely on voice input"** unlocks the rest of Pro with one switch, no proof asked, no record kept. | §15, D12 | §4.2 |
| JT-PKG-07 | **Nothing that was free in Wispr Flow on Android on 2026-12-23 is Pro here.** | §15, §18 | Check C4 |
| JT-PKG-08 | **Every real limit is a published number, and published limits only go up.** On-device dictation is free and unmetered. | §2, §11.1 | Check C2 |
| JT-PKG-09 | **No Just Talk account** for Free, Pro or credit. A purchase is recognised through Google Play alone. | JT-PRIV-01, §10.5 | §6 |
| JT-PKG-10 | **No upgrade prompt during dictation.** A Pro price or Buy button appears only on a closed list of surfaces. | §10.4 | §5 |
| JT-PKG-11 | **Losing Pro never deletes or breaks anything the user made.** | §2 | §6.6 |
| JT-PKG-12 | **One-time stays one-time.** A buyer keeps everything they bought. A later major version may sell new tools, never the old ones again. A feature sold inside the one-time purchase never moves to a recurring charge or to credit. | §15 | Check C1 |
| JT-PKG-14 | **Thirty days' notice.** A change to a price or a published limit is shown in the app, on the Pro page (`pro.notice`), and in the changelog at least 30 days before it takes effect. | §2 | Check C2 for limits; AC-PKG-23 |

**Reading rule.** A feature is Pro only if brief §15 names it in the Pro column. Hosted relay credit (D4) sits outside the rule. The 15-minute limit on a shared audio file and the 20,000-word limit on a text shared to *Learn words from this* each bound one input; neither is an allowance that runs down.

### 2.1 The tier map and its checks (JT-PKG-13)

One machine-readable file, the **tier map**, is the single source for what is Free and what is Pro. The tables in §3, the settings registry's `tier` field (`product/modes-and-customization.md` §9.1), the Pro page and the store listing are generated from it or compared with it in CI.

| Field | Meaning |
|---|---|
| `key` | Settings-registry id (JT-STU-11), or a capability name |
| `jt_id` | The brief's feature ID |
| `tier` | `free` · `pro` · `credit` · `team`. No entry uses `team` (§8.7) |
| `free_limit` | Number and unit, or none |
| `first_build` | First distributed version that held the entry |
| `class` | `made` · `running` (decides what happens when Pro is lost, §6.6) |
| `complaint_check` | Complaint-ledger rows checked, with the result |
| `parity_check` | Parity-matrix row, or n/a |
| `beta_unlock_until` | Version, or none (§7) |

The **tier ledger** is its append-only history: one snapshot for every distributed build. An entry's tier is set before its first distributed build.

| # | Check, run on every build that can leave the team | Fails the build when |
|---|---|---|
| C1 | Tier direction | An entry moves from `free` to another tier, or from `pro` to `credit` or `team`, compared with any ledger snapshot |
| C2 | Limit direction | A `free_limit` decreases; a limit is added to an entry that shipped without one; or a limit changes with no notice, in a released build and in the changelog, at least 30 days old |
| C3 | Labels | With entitlement Free, an entry point of a `pro` entry renders without the Pro label; or a gated feature has no tier-map entry |
| C4 | Protected features | A `pro` entry is the answer to a complaint in `product/complaint-resolution.md`, is matched in `product/parity-matrix.md` to a feature free in Wispr Flow on Android, or is listed as assistive in §4.1 |
| C5 | Gate inputs | A gate reads the engine tier, a running count of use, or the date. `credit` gates read the relay balance and nothing else |
| C6 | One truth | The §3 tables, the registry's `tier` field or the Pro page list differ from the tier map |

## 3. Free and Pro, feature by feature

"—" under *Pro adds* means nothing is added, and any limit in the Free cell applies equally to Pro. `product/modes-and-customization.md` §15 owns the full list of limits. **LM** marks a feature that needs a language model: on the phone where it can run one, or through the user's own key. Relay credit, if built, covers Rewrite only at first (§8.6). **M** is the milestone in brief §16.

### 3.1 Surfaces

| ID | Surface | Free | Pro adds | M |
|---|---|---|---|---|
| JT-SRF-01 | Bead | Unlimited dictations. No word, minute, daily or session limit (JT-CAP-04). | — | M1b |
| JT-SRF-02 | Just Talk keyboard | Unlimited, with true Live text. | — | M1a |
| JT-SRF-03 | Quick Settings tile | Start, finish and status. A panel with Bank mode, Pause, Hide, Bring back and Reset the Bead. | — | M1b |
| JT-SRF-04 | Home-screen widget, app shortcuts | All. | — | Three shortcuts M1b; rest M3 |
| JT-SRF-05 | Notification actions | All five: insert last, copy last, stop, cancel, bring back. No standing notification starts a dictation. | — | M1b |
| JT-SRF-06 | Hardware triggers | All, including the experimental ones (JT-PKG-05). | — | Up to three keys or switches M1b; rest M3 |
| JT-SRF-07 | Share target | *Learn words from this*: any number of times, each up to **20,000 words** (starting value). *Clean up text*: unlimited. *Transcribe audio*: any number of files, each up to **15 minutes**. | Longer audio files. Subtitles export. | Text M2; audio M3 |
| JT-SRF-08 | Text-selection action "Edit with Just Talk" | Yes (LM). | — | M2 |
| JT-SRF-09 | System speech recogniser | Yes. | — | M3 |
| JT-SRF-10 | Live update (Android 16+) | Yes. | — | M3 |
| JT-SRF-12 | Automation: intents and Tasker plugin | Control grant (§3.6). | Read text and Change settings grants. | M3 |

### 3.2 From voice to text

| ID | Feature | Free | Pro adds |
|---|---|---|---|
| JT-CAP-01 to -10 | Capture | All, with no fixed session length. | — |
| JT-ENG-01 to -05 | Engine tier **On this phone** | Unmetered. Every catalogue model; model manager, tests, rollback. | — |
| §7.2, JT-ENG-06, -07 | Engine tier **Your keys** | Any number of providers and compatible addresses, at the provider's price with no markup. | — |
| §7.2 | Engine tier **Phone's recogniser** | Yes, if its spike passes. | — |
| §7.2, D4 | Engine tier **Hosted** | Not part of Free or Pro. Prepaid credit (§8.6), only if D4 says build. | — |
| JT-ENG-08 | Engine chain per Mode | Up to **3** engines, the last always on the phone. An engine per language. Trim-silence and speed-up. | — |
| JT-ENG-09 | Bring a model file | Yes. Labelled unverified, must pass the self-test, never chosen automatically. | — |
| §7.3 stages 1–4 | Spoken commands and own phrases, dictionary, formatter, snippets | All. | — |
| §7.3 stage 5 | **Exact** and **Tidy** | Both, with the full Tidy recipe per Mode. | — |
| §7.3 stage 5 | **Rewrite** (LM) | Yes: on phones that pass the self-test (opt-in beta, English), or with the user's key. Rule chips Shorter, Clearer, Keep my tone, and up to **10** of the user's own. | — |
| §7.3 stage 5 | **Custom** (LM) | The user's own instructions in plain language, up to 8,000 characters. | Template editor: placeholders, model settings, test bench. |
| §7.3 stage 6 | Guard | *Faithful*, *Transform* and *Off* (Off is Advanced, a red switch, marked on the Receipt). | — |
| JT-TXT-01 to -04 | Level per Mode; original kept; diff; dictation never answers | All. | — |
| JT-INS-01 to -10 | Insertion ladder, three outcomes, never twice, Undo, "Never touch my clipboard", live typing, warn first, held line breaks | All. | — |
| JT-FIX-01 to -03 | Fix it once | All. | — |

### 3.3 Modes, rules and editing

| ID | Feature | Free | Pro adds |
|---|---|---|---|
| JT-MODE-01 | User Modes | Unlimited. The Mode chip shows up to 5 pinned. | — |
| §8 | Built-in Modes | All nine. | — |
| §8 | App Rules | Unlimited, with every match kind, including the opt-in website match. | — |
| JT-MODE-02, -03 | Switching by hand; Try another Mode | Unlimited re-runs, now or from History. | — |
| JT-MODE-04 | Export and import of Modes, rules, words, skins and bindings | Item by item. | Authoring packs (§3.6). |
| JT-MODE-05 to -08 | Defaults, Field Rules, how settings resolve, learned rules | All. | — |
| JT-EDIT-01 to -06 | Edit by voice, Ask, Apply a Mode to the selection, Make it stick | All (LM). | — |

### 3.4 Words, languages, History, Notes, Stats, backup

| ID | Feature | Free | Pro adds |
|---|---|---|---|
| JT-DICT-01 to -05 | Dictionary | No ceiling on entries. All kinds, layers and scopes, proposals from corrections, import, export. Teach from text, up to 20,000 words at a time. | — |
| JT-SNIP | Snippets | No limit on count. Up to 20,000 characters each. | — |
| JT-LANG-01 to -06 | Languages | "My languages" of any length; up to 3 active for detection; variants, scripts, mixed-language pairs; every interface language. Translate Mode (LM) needs the user's key unless on-device translation passes its M3 spike. | — |
| JT-CTX | What may be read | Every control. | — |
| JT-HIST | History | Everything, with audio, original, result and Receipt, bulk delete and the optional lock. Retention is the user's. | — |
| JT-NOTE-01 to -04 | Notes | All, including long capture (M3, D16). | — |
| JT-STAT | Stats | Words, speed, time saved, by app and by Mode, Undo and Original per engine, streak calendar, share card. | Trends over time. CSV export of Stats. |
| JT-SYNC-01 | Android backup and phone-to-phone transfer | Yes. | — |
| JT-SYNC-02 | One-file export and import, on demand | Yes, any number of times, History and audio included if chosen. | — |
| JT-SYNC-04 | Scheduled backup: the same file on a schedule, to a folder the user picks | — | Yes. |
| JT-SYNC-03 | Live sync through the user's own storage (later; until then backup and files do this job, D7) | Words, snippets, Modes and App Rules. | Everything else: History, Notes and settings. |

### 3.5 First run, trust, support and teams

| ID | Feature | Free | Pro adds |
|---|---|---|---|
| JT-ONB-01 to -07 | First run | All. It does not mention Pro. | — |
| JT-PRIV-01 to -12 | Privacy | All. The offline edition is free (§6.7). | — |
| JT-REL-01 to -11 | Health and reliability | All, including Bank mode and the idle budget. | — |
| JT-ACC, JT-QUIET | Accessibility; quiet by default | All. | — |
| JT-SUP | Support | The same for everyone, with one published reply target. Pro does not buy faster support. | — |
| JT-TEAM | Work and teams | Work-profile support. Subscribing to a team pack. Obeying managed configuration; under "Notes off", existing notes can still be exported, and a Mode that sends to Notes ends *Kept*. | Publishing a team pack, as part of authoring packs (§8.7). |

### 3.6 Customisation and automation (brief §11)

| ID | Area | Free | Pro adds |
|---|---|---|---|
| §11 | Presets | All seven. | — |
| §11 | Bead › Look, Feel, Behaviour, Gestures; per-surface settings | Everything, across the full published ranges: size 28–96 dp, idle opacity 20–100%, hide 1 minute–24 hours or until turned back on, hold threshold 150–1,000 ms, auto-finish 1–10 s. | — |
| JT-STU-11, -10 | Settings search, reset, "changed from default"; restore points | Yes, with "Undo last change" and the last 10 states. | — |
| JT-STU-04 | Bindings | The whole table: every trigger, every action, global or per App Rule. | — |
| JT-STU-01 | Skins | Beacon, Tally Light, Blend. Importing a skin file (the validator applies). | Skin editor. |
| JT-STU-09 | Sharing | Importing any item or pack through the review sheet. Exporting single items as a file, a link or a QR code. | Authoring packs: bundling items with a manifest, and signing them for a team. |
| JT-AUTO | Grants | **Control**: start, stop, cancel, toggle, pause, resume, show, hide, set Mode or language. Events without text. | **Read text** (try last in another Mode or language, clean this text, transcribe this file, return the result to the caller), only for dictations that app started. **Change settings** (the "set" action). |
| JT-AUTO | Transform hook | — | Yes. |
| JT-AUTO | Multi-step actions | — | Up to 3 automation steps in one Mode (`architecture/automation-api.md` §8.1). |
| JT-AUTO | Where the result goes | Text box, clipboard, Notes or the share sheet, per Mode. | Output targets per Mode that send by themselves to a named app, file or address: intent, append to file, webhook. |
| JT-AUTO | Config folder | — | Yes. |

### 3.7 Everything in Pro, checked against the complaints

This is the complete list. If an item is not here, it is Free. The last column is the hand check for JT-PKG-04 against the 22 complaints in the ledger (`research/00-complaint-ledger.md`). No requirement in the ledger needs a Pro item.

| # | Pro item | ID | Class (§6.6) | M | Nearest complaint → free answer |
|---|---|---|---|---|---|
| 1 | Skin editor | JT-STU-01 | made | M3 | C-13, little can be adjusted → presets, every Bead setting, three skins, skin import |
| 2 | Template editor: placeholders, model settings, test bench | §7.3 Custom | made | M3 | C-16, it rewrites what was said, and C-13 → four levels, Tidy recipe, rule chips, plain instructions, unlimited Modes, Original, diff, Guard |
| 3 | Authoring packs | JT-STU-09 | made | M3 | None; item export and all import are free |
| 4 | Scheduled backup | JT-SYNC-04 | running | M3 | None; Android backup, transfer and one-file export are free |
| 5 | Stats trends | JT-STAT | running | M3 | None; basic Stats are free |
| 6 | Stats CSV export | JT-STAT | running | M3 | None |
| 7 | Read text grant | JT-AUTO | running | M3 | C-13 → Control grant, every trigger, the whole bindings table |
| 8 | Change settings grant | JT-AUTO | running | M3 | As 7 |
| 9 | Transform hook | JT-AUTO | running | M3 | As 7 |
| 10 | Multi-step actions | JT-AUTO | running | M3 | As 7 |
| 11 | Output targets per Mode: a named app, file or address | JT-AUTO | running | M3 | As 7 |
| 12 | Config folder | JT-AUTO | running | M3 | As 7 |
| 13 | Audio files longer than 15 minutes | JT-SRF-07 | running | M3 | None; the session-cap complaint is about live dictation, which is unlimited |
| 14 | Subtitles export | JT-SRF-07 | running | M3 | None |
| 15 | Live sync of everything except words, snippets, Modes and App Rules | JT-SYNC-03 | running | Later | None; Android backup, transfer and one-file export are free |

Two things for the owner.

1. **Nothing is on sale until M3, as planned** (brief §16, D18), so the public launch at M2 earns nothing. If it must earn, the template editor and scheduled backup are the two tools to bring into M2 (PD16).
2. **Free users can run what Pro users make.** Skins, templates and Modes are files, and importing is free. That fits promise P6 and weakens the purchase case (§8.4).

### 3.8 Tier not yet set in the brief

| Item | Milestone | Position |
|---|---|---|
| Voice start (D15) | Later | A hands-free start: Free (JT-PKG-05). |
| Assistant role | Later | A way to start a dictation: Free (brief §15, first row). |
| Typing keyboard (D17) | Not before M3 unless D17 moves it up | It starts and lands dictation: Free. |
| Only my voice (JT-CAP-07, D14) | Later | Part of capture: Free. |
| Pack library (D8) | Later | Reading and importing: Free. |
| Wear OS | Later | Not set. |
| Meeting-length sessions with speaker labels | Later | Not set. Live dictation stays unlimited in Free. |

## 4. Assistive features and the "I rely on voice input" switch

### 4.1 Free for everyone, without the switch (JT-PKG-05)

| Brief wording (§15) | Features | ID |
|---|---|---|
| Hands-free start and stop | Start: the Bead through TalkBack, Switch Access or Voice Access ("tap Just Talk"), or one key or switch on an external keyboard. Finish: "stop listening" where an engine on the phone gives live text for the language, auto-finish after a pause, or the same key. Voice start when it ships | JT-ACC, JT-SRF-06, §7.3 stage 1, JT-CAP-05, D15 |
| Hardware and switch triggers | Up to three external-keyboard keys or switches: start and finish, Cancel, Undo (M1b); wired headset button, volume-key hold, Bluetooth headset button, mouse and stylus buttons (M3); every accessibility action on the Bead | JT-SRF-06, JT-ACC |
| The automation that assistive technology needs | The Control grant; the whole bindings table | JT-AUTO, JT-STU-04 |
| Also free, and relevant | The Accessible set-up (M1b); High-visibility and Left-handed presets (M2); no session cap; Edit by voice; the reset that needs no Bead | §10.3, §11, JT-CAP-04, JT-EDIT |

Android's accessibility shortcut turns Just Talk on and off and is not a way to dictate (D20); it is free too. If someone's assistive software needs more than Control, the switch below covers it.

### 4.2 The switch (JT-PKG-06)

| Aspect | Specification |
|---|---|
| Where | On the Pro page, in the first screenful, with the same visual weight as Buy. On every Pro sheet (§5), as a text button under Buy. Settings search finds it for "accessibility", "disability", "voice input", "rely" and "free". |
| Control | One tap on, one tap off. No dialog asks for a reason, a document or a contact. After switching on, one line confirms: "Pro is unlocked on this phone." |
| Strings | `pro.rely.switch` and `pro.rely.detail` in [`../ux/copy.md`](../ux/copy.md) §4.22. |
| Effect | Every Pro entry unlocks at once, with no network. |
| Does not unlock | Hosted relay credit. |
| "No record kept" | The flag lives only in app-private storage and changing it makes no network request. It is left out of Android backup and transfer, the one-file export, packs, the config folder, the diagnostics bundle with its quality counts (D13), and automation's settings reads. No preset, import, managed configuration or automation can set it. On a new phone the user switches it on again. |
| Switching off | Pro locks as in §6.6. Nothing is deleted. |
| With a purchase | Independent; someone who has it on can still buy. |
| Measurement | None, not even in a problem report the user sends. The cost is assumed (H7), which D12 accepts. |

## 5. How Pro is offered (JT-PKG-10)

A Pro price, a Buy button or an invitation to get Pro may appear on these surfaces and no others. `ux/copy.md` §4.22 owns the words.

| ID | Surface | Behaviour |
|---|---|---|
| JT-PKG-20 | **Pro label** | `pro.tag` beside each Pro item (TalkBack: "Pro feature"). Pro items are never hidden. When Pro is unlocked the label stays, in a neutral style. |
| JT-PKG-21 | **Pro sheet** | Opens only when the user tries to keep something made in a sample (JT-PKG-24): `pro.locked`, one sentence on what it does, price, Buy, "I rely on voice input", Not now, a link to the Pro page. No reminder after Not now. |
| JT-PKG-22 | **Pro page** | The top of Settings › **Pro and about**, two taps from Home (brief §5.1). In order: what stays free, with a link to the full table; the Pro list for the installed build, from the tier map; "One purchase. No subscription." with price and Buy; the "I rely on voice input" switch; Restore purchase; refund terms; purchase state; any notice under JT-PKG-14. How long a purchase covers updates is not printed until D2 is decided. Licences follow below, then the official links, package id and signing fingerprint (brief §10.5). |
| — | Store listing | What is free, what Pro adds, the price. Each claim needs a passing test behind it and states its limit in the same sentence (brief §14). |

The Pro list is collapsed and expands on tap, so that Buy and the switch fit in the first screenful.

JT-PKG-23, never: on the Bead, a strip or card, the Just Talk keyboard, the tile, a widget, a notification or a Live update; on Home; while a dictation is in progress or its Undo is showing; in first run; as a full-screen interruption; as a countdown, a "sale ends" timer or a badge count. The Pro page lists only features in the installed build; planned ones belong in the public changelog.

JT-PKG-24, a sample before buying: until Pro is unlocked, a Pro tool opens on a sample, with `pro.sample` at the top. Everything in it can be tried; nothing can be saved, exported or run on the user's own data. An item with nothing to show, such as an automation grant or a longer audio file, opens the Pro page. There is no timed trial.

## 6. Billing, restore and refunds through Google Play

Brief §10.5 and D11: Google Play only, with the terms stated in the app.

### 6.1 Products (JT-PKG-30)

| Product | Kind | On sale |
|---|---|---|
| Pro | Bought once per Google account; never used up | From M3, with the first Pro tool (PD16). The billing boundary itself ships in M1a. |
| Relay credit pack | Can be bought again once redeemed (§8.6) | Only if D4 says build |

Product identifiers, like the application id, do not contain the product name until D0 is closed.

### 6.2 Entitlement (JT-PKG-31 to -33)

A Pro item is unlocked when any of these is true: Google Play reports a Pro purchase (`purchased`); the switch in §4.2 is on (`declared`); the item has a beta unlock in this build (§7). The diagram shows the purchase state only.

```mermaid
stateDiagram-v2
    [*] --> Unknown: first launch
    Unknown --> Free: Play reports no purchase or cannot answer
    Unknown --> Purchased: Play reports a purchase
    Free --> Pending: purchase started and payment not complete
    Pending --> Purchased: Play confirms
    Pending --> Free: cancelled or failed
    Free --> Purchased: purchase or restore succeeds
    Purchased --> Free: Play reports a refund or revocation
```

- **JT-PKG-31, decided on the phone.** The app checks Google Play's answer locally. No Just Talk server takes part. *To prove: B2, B4.*
- **JT-PKG-32, Pro works offline, indefinitely.** The last known state is kept in app-private storage, does not expire, and is used whenever Play cannot answer: phone offline, "offline only" on, or Play services missing. *To prove: B3.*
- **JT-PKG-33, Free never waits for billing.** `Unknown` and `Pending` behave as Free, and no billing call delays or blocks anything in Free.
- **The app checks Google Play for purchases only** when the Pro page opens, after buying, when the user chooses Restore purchase and, while a purchase is unfinished (interrupted, or paid later), each time the app opens until it is complete. An unfinished purchase is noted on the phone. While "offline only" is on, no billing call is made and Buy explains why.
- A local check can be bypassed on a modified phone or build. That leak is accepted; nothing that could lock out a paying user is added to reduce it.

### 6.3 Buying (JT-PKG-34)

1. The user taps Buy. The price shown is the string Google Play returns for that user. The app never contains a hard-coded price.
2. Google Play's purchase sheet takes the payment. Just Talk sees no payment details.
3. On success the state becomes `Purchased` from the purchase result. Pro items unlock without a restart, within 1 second of the result, with no further network call.
4. Any completion step Google Play requires is done on the phone (*to prove: B4*). If the app is killed between payment and completion, it finishes the purchase when it next opens (§6.2).
5. A payment that Google Play reports as pending shows "Payment pending with Google Play" on the Pro page. Pro stays locked until Play confirms. *To prove: B5.*

The failure to avoid: Wispr Flow's help pages say an upgrade can take several minutes to register (research 01 §13.3, excerpts), and 84 reviews across platforms fall under "Paid, and still asked to pay" (research 03 §2.7).

### 6.4 Restoring (JT-PKG-35)

On a new phone or after a reinstall, opening the Pro page asks Google Play what the signed-in Google account owns and unlocks Pro with no further action. *To prove: B2.* Until then Pro tools open on their samples, and the Pro sheet links to the Pro page. **Restore purchase** asks again and answers with one of three messages (words in `ux/copy.md` §4.22):

- `pro.restore.found`: the purchase was found and Pro is unlocked.
- `pro.restore.none`: Google Play found no Pro purchase for the account it is signed in to, and how to try another account.
- `pro.restore.offline`: Google Play did not answer, and Pro features already unlocked keep working.

### 6.5 Refunds (JT-PKG-36)

- The Pro page states Google Play's refund terms, taken from Play's policy as read for that release. They are **not established** in the research (*B6*).
- Just Talk's own promise (H13, PD11): a refund on request within 30 days, no reason asked, issued through Google Play. It is made only if the publisher can refund a named order after Play's own window (*B6*).
- After a refund, Pro locks at the next successful check, which may be the next time the Pro page opens (§6.2). Nothing is deleted (§6.6).
- JT-PKG-37: a billing error names the responsible party and offers one next step: "Google Play could not complete the purchase" or "Just Talk could not confirm your purchase".

JT-PKG-38, what billing sends where, for the full table in `architecture/data-privacy-security.md` §8 (JT-PRIV-11): purchase requests and ownership queries go to Google Play and carry no dictated words, audio or History. What the Play Console shows the publisher about a buyer is not established (*B11*) and goes into that table once known.

### 6.6 Losing Pro (JT-PKG-11)

Pro can be lost by a refund, by switching "I rely on voice input" off, or when a feature's beta unlock ends (§7).

| Class | Items (§3.7) | When Pro is lost |
|---|---|---|
| **Made things** | Skins, templates and packs already authored (1–3) | Keep working exactly as saved, and can be exported or deleted. Changing them needs Pro: the editor opens on its sample (JT-PKG-24). |
| **Running things** | Items 4–15 | Stop at the next use. Settings and grants are kept and resume if Pro returns. Each stop says why where it will be seen: the Receipt ("hook skipped: Pro is not active"), the `pro_required` answer to an automation caller, Settings › Backup. |

Dictation is never lost. A skipped hook uses the text as it was. If a Mode's only destination was an output target, the result ends *Kept*, with Insert here and Copy. One-file export still works when scheduled backup stops, and files already written stay.

Imports follow the same classes. An imported made thing runs in Free. An imported running thing arrives inactive, marked "needs Pro" on the review sheet (JT-STU-09).

### 6.7 Special installs (JT-PKG-39)

| Case | Position | Standing |
|---|---|---|
| Second phone, same Google account | Pro follows the account. | To prove (B2) |
| Play Store signed in to a different Google account | Not recognised. Restore purchase says so. | To prove (B2) |
| Work profile | A separate install. Whether a personal purchase applies there is not known, and its Pro page says so. Health detects the profile (JT-REL-01). | Not established (B8) |
| Offline edition (D9) | A second listing is a second app. The edition is free. If a purchase cannot work without the internet permission, the Pro tools are left out of it. | To prove (B7) |
| Builds from source, if D1 opens the client | No Play billing. Pro is enforced only in store builds. | Brief D1 |
| Family sharing through Google Play | Not promised. | Not established (B16) |

### 6.8 To prove: the billing pre-flight

These are the questions for the billing pre-flight in the Spikes. The M1a billing boundary is not done until B2–B6 are answered.

| # | Question | Needed for |
|---|---|---|
| B1 | The Play service fee that applies to this publisher account, by product type | H3 |
| B2 | Is a one-time purchase returned on every phone signed in to the buyer's Google account, including after reinstall, and how quickly? Can it be checked on the phone with no server? | §6.2, §6.4 |
| B3 | What does a purchase query return with no network? | JT-PKG-32 |
| B4 | What must the app do after a purchase for Play to treat it as complete, by when, and what happens if the app is killed first? | §6.3 |
| B5 | Which payment methods leave a purchase pending, and for how long? | §6.3 |
| B6 | Google's refund windows; whether and until when the publisher can refund on request; how the app learns of a refund without a server | §6.5 |
| B7 | Does Play billing work in an app that does not declare the internet permission? | §6.7 |
| B8 | Purchases inside a work profile and through managed Google Play | §6.7 |
| B9 | Can a credit pack be bought again only after the app marks it used? Are unredeemed purchases returned to the app after a crash? | §8.6 |
| B10 | Can used credit purchases be listed again on a new phone? | §8.6 |
| B11 | What the Play Console, and a server-side token check, tell the publisher about a buyer | JT-PRIV-11, §8.6 |
| B12 | Regional prices: can each country's price be set by hand; tax-inclusive display; minimum and maximum prices | H2, H5 |
| B13 | Promo-code quota per period and product type (the red-team review says 500 per quarter; no source in the research). Test purchases for named testers | §7 |
| B14 | Payments policy: a self-declared free unlock (JT-PKG-06); prepaid balances | D12, §8.6 |
| B15 | Can a recurring product sit beside a one-time product in one app with no account? | PD14 |
| B16 | Family sharing of one-time purchases | §6.7 |

## 7. Beta policy (JT-PKG-40 to -46)

Wispr Flow launched on Android uncapped and added a weekly cap about seven months later. In the next three weeks 21% of its Android reviews (170 of 792) were about the price or the limit, against 1.9% before; their mean rating was 3.82, against 4.43 in the three weeks before; and 32 Android reviews say the limit came without warning (research 12 §3.5, §5.6). These rules exist to prevent a repeat.

| ID | Rule |
|---|---|
| JT-PKG-40 | **Test builds count.** JT-PKG-01 and -02 apply to closed test, beta and production. A feature that reaches testers without a Pro label is free for good. |
| JT-PKG-41 | **As planned, nothing in M1a, M1b or M2 is Pro** (PD16 could change M2). Until a build contains an item from §3.7, the Pro page shows no price, no Buy and no switch. In their place it says: "There is nothing to buy yet. Everything in this build is free and stays free." |
| JT-PKG-42 | **The M1a billing boundary** is: the tier map and its checks; the states of §6.2; the Pro label, sheet, page and switch as components; and purchase, restore and refund exercised with test purchases. Pro is not on sale. |
| JT-PKG-43 | **Default: locked in test builds exactly as in production.** Testers who need a Pro feature get a test purchase, or a Play promo code within the quota (B13). |
| JT-PKG-44 | **Exception: a labelled beta unlock**, only with the owner's sign-off per feature. Its screen says: "Pro feature. Unlocked in this test build. Needs Pro from version ‹x›." The end is a version, never a date. It exists only in pre-release tracks and is recorded as `beta_unlock_until`. Things made during it follow §6.6. |
| JT-PKG-45 | **A purchase made during a beta is a real purchase** and is permanent. |
| JT-PKG-46 | **Numbers published in a beta are published.** A free limit shown to testers can only go up (JT-PKG-08). |

The risk is highest in M2, which ships skins, Custom, backup and basic Stats. Each gains a Pro part in M3, and an editor preview, a schedule or a trend that slips into an M2 build unlabelled is free for good.

## 8. Economics: assumptions, not forecasts

Replace any input and the conclusions move.

### 8.1 Inputs

| ID | Assumption | Value used here | Basis |
|---|---|---|---|
| H1 | Pro list price, US | $14.99 · $19.99 · $24.99 | Brief D2 ("mid-teens to mid-twenties"). Outside evidence is weak: of 58 Android reviews of Wispr Flow that name an amount, 10 call about $5 a month fair and 5 call $7.50–10 fair; 16 reviews ask for or cite a one-time purchase, one naming $50 (research 12 §10). |
| H2 | Regional price bands, as a share of the US price | A 1.00 · B 0.60 · C 0.35 | Placeholders with no basis in the research. |
| H3 | Play service fee (`fee`) | 15% and 30%, both shown | **Not established** (B1). Illustrative, not Google's terms. |
| H4 | Average revenue per sale ÷ US price (`mix`) | 1.00 and 0.75 | Placeholder. Follows from H2 and where buyers are. |
| H5 | Taxes and currency loss (`tax`) | 0 | Not modelled (B12), so every example overstates net revenue. |
| H6 | Refund rate (`refund`) | 0 and 5% | Placeholder. |
| H7 | Share of would-be buyers who use the switch instead (`leak`) | 0 · 25% · 50% | Cannot be measured (§4.2). Placeholder. |
| H8 | Share of new installs that would buy Pro if the switch did not exist (`conv`) | 1% · 3% · 5% | Placeholders with no basis in the research. Expect the low end (§8.4). |
| H9 | Yearly cost to cover (`C`) | $50,000 · $150,000 · $400,000 | Scale markers, not estimates (§8.5). |
| H10 | Model download per new install | 220–670 MB for the first better model | Research 09 §6.5 candidates: 224–416 MB (English, 4–6 GB phones) or about 670 MB (multilingual, 6 GB or more). A 78 MB starter ships in the app. An on-device Rewrite model would add about 330–2,590 MB (research 15 §3.3); none is chosen. |
| H11 | Cost of delivering 1 GB (`egress`) | 0 for what Google Play delivers; not established for the public mirror | JT-ENG-03; §8.5. |
| H12 | Relay model cost per 1,000 words | $0.0016–0.008 | Research 09 §6.4: inference from December 2026 list prices, seen as excerpts. |
| H13 | Just Talk's own refund window | 30 days | Proposal (PD11). |

### 8.2 Price hypothesis and regional pricing

- **Where to start (PD2).** Recommended: $14.99 when Pro first goes on sale, because it starts thin, with one pre-announced step for new buyers, to at most $24.99, when every M3 item in §3.7 has shipped. The step gets the 30 days' notice of JT-PKG-14, and the listing says so too.
- **No timed discounts.** If a starting price is lower, the listing says which version ends it.
- **Regional prices (PD3).** Each country's price is set by hand, if Play allows it (B12), starting with the seven launch markets (brief D23). One published external measure of purchasing power assigns countries to bands, and the band table is published with the limits. India alone was 14% of Wispr Flow's installs from October 2025 to April 2026 (Sensor Tower data via TechCrunch; research 07 log #43, confirmed), and Wispr sets prices in 24 currencies (research 01 §13.1, excerpts).

### 8.3 The arithmetic

```
net_sale        = P_us × mix × (1 − fee) × (1 − refund) × (1 − tax)
buyers_per_year = C ÷ net_sale
installs_needed = buyers_per_year ÷ (conv × (1 − leak))
delivery_cost   = new_installs × MB_per_install ÷ 1,000 × egress      (zero for what Google Play delivers)
```

Net revenue per Pro sale, US dollars:

| US price | `mix` 1.00, no refunds, fee 15% | same, fee 30% | `mix` 0.75, refunds 5%, fee 15% | same, fee 30% |
|---|---|---|---|---|
| $14.99 | 12.74 | 10.49 | 9.08 | 7.48 |
| $19.99 | 16.99 | 13.99 | 12.11 | 9.97 |
| $24.99 | 21.24 | 17.49 | 15.13 | 12.46 |

Buyers needed each year to cover a yearly cost:

| Yearly cost `C` | at $8 net | at $12 net | at $16 net | at $20 net |
|---|---|---|---|---|
| $50,000 | 6,250 | 4,167 | 3,125 | 2,500 |
| $150,000 | 18,750 | 12,500 | 9,375 | 7,500 |
| $400,000 | 50,000 | 33,334 | 25,000 | 20,000 |

Worked example, all placeholders: `C` = $150,000 and $12 net needs 12,500 buyers a year. At `conv` 3% and `leak` 25% that is about 556,000 new installs, every year; at `conv` 1%, about 1.7 million.

### 8.4 What a one-time purchase can and cannot fund

| It can fund | It cannot fund |
|---|---|
| Costs that occur once per install, such as delivering model files | Costs that recur per user per month. Hosted compute is the main one, which is why the relay is prepaid credit |
| Paying back development, if enough new buyers arrive | Costs that continue after new sales flatten: Android releases, per-maker regressions, support |
| Maintenance in proportion to new sales | A team that grows with the installed base. Existing buyers pay nothing more unless a later major version sells new tools they want |

Four structural facts.

1. **Revenue follows new installs; the brief's promises cost money every month:** the scorecard (brief §2.1), the compatibility pack (JT-INS-04), prevention cards (JT-REL-08), the reply target (JT-SUP).
2. **Marginal cost per active user is close to zero, which is what makes one-time pricing possible.** An on-device engine costs Just Talk nothing per minute (research 09 §6.4).
3. **The users most willing to pay are served free by design.** With their own key a heavy user pays a provider about $1 a month on a low-cost pairing (research 09 §6.4, inference). What a Pro user authors, a Free user can import. The switch and builds from source are open doors. Assume `conv` is low until measured.
4. **There is no income before M3** (§3.7).

Repeat income that breaks no rule in §2: a paid 2.0 that sells only new tools (JT-PKG-12), a voluntary supporter contribution (PD14). Relay credit is not one (§8.6).

### 8.5 Cost lines

No line has been costed.

| Line | Driver | Created by | Known from research |
|---|---|---|---|
| **Model hosting and delivery** | New installs × download size, plus model updates | JT-ENG-03, JT-ONB-01 | Sizes: H10. Free users cost the same as buyers. In the main edition, model files come from Google Play's asset delivery, with a hash-pinned public mirror as second source. The pre-flight checks Play's size limits; one open-source app ships a 486 MB model as a Play asset pack (research 06 §B.4, read at source). |
| **Support** | Active users; the reply target (proposed: a person within three working days, D11) sets a staffing floor | JT-SUP | Unanswered support and billing disputes dominate Wispr's Trustpilot reviews (research 03 §2.7; small, self-selected sample). |
| **Maintenance per release** | Releases per year × (compatibility pack, changelogs, published tables); feature releases per year × scorecard | §2.1, JT-INS-04, JT-ENG-05, JT-LANG-02, §14 | — |
| **Maintenance per Android version and phone maker** | Yearly platform release; maker updates | JT-REL-08, §16 Spikes | Maker background-killing: research 08 §7.2. |
| **Store and policy** | Accessibility and microphone-service declarations, developer verification | D3, D11 | Research 08 §6.1–§6.3 (excerpts). Verification: four countries from September 2026, globally in 2027. Fees not established. |
| **Test devices** | Three reference phones, the maker matrix, yearly refresh | §2.1 | — |
| **Legal** | Name clearance, licence sign-off, privacy policy, credit terms | D0, §14 | Not established. |
| **Second listing** | Duplicate declarations and testing for the offline edition | D9 | — |
| **Hosted relay**, only if built | Model fees, hosting, on-call, abuse handling, Play fee | D4 | §8.6 |

Model delivery, illustrated: 10,000 new installs at 220–670 MB is about 2,200–6,700 GB, times `egress`. Only the part the mirror serves costs anything.

### 8.6 Hosted relay and prepaid credit without an account

**Scope (brief §7.2, D4).** A text-only, no-retention relay for Rewrite, built only if the Tidy spike shows that Tidy plus on-device Rewrite misses the bar on mid-range phones, and never before the M2 scorecard. It serves Rewrite only at first: not Custom, Translate, Edit by voice or Ask. Reported times per dictation for small clean-up models are about 0.45–0.93 s on a Snapdragon 8 Gen 3, 2–3 s on two mid-range chips and 4.5–8 s on a budget phone, with some damage to clean text (research 15 §1; other developers' figures; to prove in the spike). All but the first are over the default 1.5 s limit for Rewrite on the phone (JT-ENG-02), after which the Tidy text goes in.

**What it costs Just Talk per word** (research 09 §6.4; assumptions there: 150 words per minute of speech, four clean-up calls per minute, about 600 input and 50 output tokens per call):

| Clean-up model | Per speech-minute | Per 1,000 words | Heavy user: 135,000 words a month |
|---|---|---|---|
| Groq `openai/gpt-oss-20b` | $0.00024–0.00048 (two published prices; reasoning tokens, reported to about triple the output, excluded) | $0.0016–0.0032 | $0.22–0.43 |
| Claude Haiku 5.5 or GPT-6 Luna | ≈$0.00034 (≈$0.00044 allowing for Haiku 5.5's tokenizer) | $0.0023–0.0029 | $0.31–0.40 |
| Gemini 3.5 Flash-Lite | ≈$0.0012 | $0.008 | $1.08 |
| Claude Sonnet 5.6, for comparison | ≈$0.0068 | $0.045 | $6.12 |

**The relay cannot be an income line.** Fixed costs (hosting, on-call, abuse, legal) are likely to outweigh model fees this small. Decide it on quality and price it to cover itself.

**Credit rules (JT-PKG-50 to -61).**

| ID | Rule |
|---|---|
| JT-PKG-50 | Credit is a Google Play pack that can be bought again. No Just Talk account, email or phone number. |
| JT-PKG-51 | **Unit: words sent to the relay.** A pack is a published number of words, which never goes down for a pack already bought. The Hosted engine page shows price per 1,000 words, destination and retention. |
| JT-PKG-52 | **Credit key.** The phone generates a random secret at the first purchase and stores it encrypted with a Keystore-held key. The relay knows a balance only by the secret's hash, and only the secret can spend it. |
| JT-PKG-53 | **Redeeming.** The phone sends the purchase token and credit key to the relay, which checks the token with Google Play, credits it once, and answers with the balance. Only then does the phone mark the purchase used, so a crash in between loses nothing. *To prove: B9.* |
| JT-PKG-54 | **Charging.** Words are charged only when the result reaches the phone within the user's limit for Rewrite: 3 s unless they change it, the same limit as with their own key (JT-ENG-02). A Rewrite that arrives after that limit, an error or a refusal is not charged. Takes that skip the language model (brief §7.3) are never sent or charged. |
| JT-PKG-55 | **The meter is always visible:** words left on the Hosted engine page; words charged and words left on every relayed Receipt. |
| JT-PKG-56 | **Empty credit never blocks.** At zero, Tidy on the phone carries on. The Receipt says why, and one line waits in History behind the dot. No pop-up, no prompt. |
| JT-PKG-57 | **Moving phones.** The credit key travels in Android backup only if that backup is shown to be end-to-end encrypted, and in the one-file export only with a passphrase (`architecture/data-privacy-security.md` §10). The Hosted engine page also offers "Move credit" by QR code. If the key is lost, so is the balance, unless B10 shows that Play can list past purchases again. The purchase screen says so: "Credit lives on this phone. With no account, we cannot look it up for you." |
| JT-PKG-58 | **Packs stay small** so that a lost key or a closed relay costs little. A balance cap may be set and published. |
| JT-PKG-59 | **What the relay's ledger holds:** the credit key's hash, words left, and per purchase the token's hash, the pack, the day and a refund flag. No text, no audio, no device identifier. Google knows the buyer and sees no text; the relay sees text in transit and should not learn the buyer. *To prove: B11.* |
| JT-PKG-60 | **Expiry and withdrawal.** Credit does not expire while the relay runs. Withdrawal needs notice in the app and the changelog, a published number of months ahead, and unspent packs are refunded through Google Play where Play allows it. *Not established: B6, B14.* D4 accepts this standing obligation. |
| JT-PKG-61 | **Boundaries.** The relay is absent from the offline edition, off while "offline only" is on, and a red switch, so no preset can turn it on, and no import unless the user ticks it. "I rely on voice input" does not grant credit. |

```mermaid
sequenceDiagram
    participant U as User
    participant A as Just Talk on the phone
    participant P as Google Play
    participant R as Hosted relay
    U->>A: Buy a credit pack
    A->>P: Start purchase
    P-->>A: Purchase token
    A->>R: Redeem with purchase token and credit key
    R->>P: Check purchase token
    P-->>R: Valid and not refunded
    R-->>A: Balance in words
    A->>P: Mark the purchase used
    Note over A,R: Later, for a dictation in a Mode that uses the relay
    A->>R: Text and credit key
    R-->>A: Rewritten text, words charged, words left
```

**Pack price, illustrated.** 100,000 words at US$2.99, about three weeks for the heavy user, nets $2.54 at a 15% fee or $2.09 at 30% (H3). Model cost is $0.16–0.80 (H12). That leaves $1.29–2.38 towards fixed costs, so $500 a month of them (placeholder) needs about 210–390 packs. Leave room for provider price rises: one is reported to have doubled this workload's cost on 1 December 2026 (research 09 §6.4; a tracker, partly confirmed).

**Precedent.** Dictate Keyboard lists prepaid cloud credit bought through Google Play (research 06 §B.3, README read at source; not tested).

### 8.7 Team packs

Subscribing to a team pack, obeying managed configuration and work-profile support are free. Signing and publishing a team pack is part of authoring packs (§3.7, item 3), so only the publisher needs Pro. `product/modes-and-customization.md` §14.7 says how signing works.

- JT-PKG-70: if a publisher loses Pro, packs already published keep working and updates stop. No individual's dictation, Modes or words are affected.
- JT-PKG-71: team packs carry no recurring charge, for the publisher or the members. There are no seats to count and no bill for a team (D7). JT-PKG-12 makes this permanent.
- JT-PKG-72 is retired and will not be reused.

### 8.8 What each answer to D18 implies

| | Public good | Break-even | Self-funding |
|---|---|---|---|
| Meaning | The owner or contributors carry the cost | Running costs are covered; development is not repaid | The product pays the people who maintain it |
| Pro price | Low end, or none | $14.99–19.99 | Upper range, with the step in §8.2 |
| Other lines | Supporter contribution | Supporter contribution; relay at cost if D4 says build | Paid 2.0 for new tools |
| Scope after M2 | As volunteer time allows | M3 items in order of support load removed | M3 items in order of what sells: automation, files, pack authoring |
| What must be measured first | Running cost per month | `conv`, refund rate, support minutes per user | The same |

Sales and refunds can be measured only once Pro is on sale in M3. None of this needs in-app analytics.

## 9. Price position against the Android alternatives

Figures and confidence: research 07 §2–§5.4 and its verification log. "Excerpt" means the vendor's page was seen only through search results. None of these apps was installed.

| Product on Android | Free allowance | Paid price | Confidence in research 07 |
|---|---|---|---|
| Wispr Flow | 1,000 words a week, stopping at 1,500 (help centre) | $15 a month, or $12 a month billed yearly ($144) | Confirmed (log #8, #10); price from third parties, not Wispr's own page |
| Typeless | "Limited words each week"; about 2,000 reported | $30 a month, or $12 a month billed yearly ($144) | Partly confirmed (log #16); the 2,000 is not |
| Willow Voice | Conflicting: reported unlimited on a lighter model; older pages say 2,000 a week | $15 a month, or $12 a month billed yearly ($144) | Excerpt. Free tier unresolved (log #24) |
| Aqua Voice | 1,000 or 2,000 words in total, one time | About $10 a month billed yearly or $12 monthly; a higher tier at $19–24 (some pages say up to $30) | Approximate (log #22) |
| Superwhisper | "Limited" on Android (one unverified review excerpt) | $8.49 a month, $84.99 a year, or $249.99 once | Confirmed, excerpt (log #18) |
| Spokenly | On-device models and own keys free, no account (vendor's claim) | A one-time add-on reported at about $29 (three pages; one says $39); a subscription for hosted models at $9.99–15 a month | Not checked at the vendor (log #26, #27) |
| Granola Voice Typing | Unlimited | Free on every plan | Confirmed (log #25). Android version is a beta |
| Gboard | Voice typing free. Rambler free with an unpublished usage limit, Pixel 10 and 11 series only | Free | Confirmed (log #35) |
| SwiftKey "AI voice" | Free; a beta | Free | Confirmed (log #36) |
| Nothing Essential Voice | Free on Nothing phones | — | Secondary sources |
| FUTO Voice Input and Keyboard | Free to use | Keyboard licence $6.99 or $11.99 once, by channel | Excerpt (log #39) |
| Dictate Keyboard | Free from source | A small one-time fee on Play (one tracker lists $3.49); optional prepaid cloud credit | One tracker; README claims (log #29) |
| Dictaboard | 3-day trial | From $4.99 | One press source |
| Lexo | 30-day trial | About $10 once | One secondary source |
| Dornio | 15-day trial, limited free tier | $79 once | Excerpt |
| LumeVoice | 3,000 words | $14.99 a month, $79.99 a year, or $249 once | Excerpt |
| Voicy | — | $8.49 a month, $82 a year, $260 once (some pages show about $220) | A competitor's page |
| Hex, Murmur, Private Dictation, parakeet-dictation | Free or open source | — | Repositories read at source; one excerpt |

Where Just Talk sits, if D2 holds. **Free** competes with products another business pays for (Gboard, SwiftKey, Granola, Nothing). **Pro**, at $14.99–24.99 once, falls in an empty band: above Dictate Keyboard, FUTO Keyboard, Dictaboard and Lexo (about $3–12), below Spokenly's add-on (about $29) and well below Dornio, LumeVoice, Superwhisper and Voicy ($79–260 once). Subscriptions run about $80–144 a year, or $8.49–30 a month.

- **Against the subscription cluster.** Three Android products land on $144 a year (research 07 §5.4), or $432 over three years, against one payment of $14.99–24.99. In year one the cluster costs roughly six to ten times Pro. Free has no weekly cap, which reviewers of those products resent.
- **Against the free floor.** The floor is zero (research 07 §5.4), so Free has to beat Gboard and Granola on quality, not price.
- **Against the two closest products.** Spokenly (vendor's claims) gives on-device and own-key dictation free; Dictate Keyboard (README claims) costs a few dollars once. Free is no cheaper than Spokenly for the core. Its case is what the research did not find described together for either: three outcomes shown to the user, a Receipt for every dictation, an Access log, Health, and Fix it once. (Dictate Keyboard already checks that its text arrived: research 14 §3.1.) Those stay free. Pro has to be worth its price on §3.7 alone.

Re-read every figure here on the vendor's live page before it appears in a public comparison (brief §14).

## 10. Decisions the owner must make

| # | Decision | Brief | Options | Recommendation | Needed by |
|---|---|---|---|---|---|
| PD1 | What the business must be | D18 | Public good · break-even · self-funding | Decide first (§8.8). | Before M2 scope is frozen (PD16) |
| PD2 | Pro price, and whether it steps up | D2 | $14.99 · $19.99 · $24.99; flat, or one pre-announced step | As §8.2: $14.99, then one published step | Before the public listing (roadmap) |
| PD3 | Regional bands | D2 | Automatic conversion · hand-set bands | Hand-set, published, by one external measure | Before Pro goes on sale |
| PD4 | Trial | §15 | — | **Closed.** Pro tools open on a sample; there is no timed trial (JT-PKG-24). | — |
| PD5 | Hosted relay | D4 | Stay server-free · build the relay | Decide on quality; price it to cover itself (§8.6) | After the Tidy spike; built no earlier than the M2 scorecard |
| PD6 | Charge for team packs | §10.6, §15 | — | **Closed.** Publishing is part of pack authoring in Pro, with no recurring charge (§8.7). | — |
| PD7 | Free length for a shared audio file | §15 | — | **Closed.** The brief sets 15 minutes. It can only go up. | — |
| PD8 | Pro in the offline edition | D9 | — | **Closed.** The edition is free. B7 decides only whether the Pro tools can be sold in it (§6.7). | — |
| PD9 | "I rely on voice input" as specified in §4.2 | D12 | Confirm · drop the switch and keep §4.1 free | Confirm, pending B14 | Before the first M3 test build |
| PD10 | Beta | — | Locked as in production · labelled unlock | Locked (JT-PKG-43) | Before the first M3 test build |
| PD11 | Just Talk's own refund promise | §10.5 | Play's terms only · 30 days on request | 30 days, if B6 allows | Before Pro goes on sale |
| PD12 | Who hosts model files, and who pays | JT-ENG-03, JT-PRIV-11 | — | **Closed.** Google Play, with a public mirror as second source (§8.5). | — |
| PD13 | What a 2.0 means | §15 | — | **Closed.** JT-PKG-12 is the rule. | — |
| PD14 | Supporter contribution: voluntary, through Google Play, unlocks nothing | — | None · one-off or recurring | Yes under public good or break-even | After M2 |
| PD15 | Pro in builds from source | D1 | — | Accept that self-built copies have Pro unlocked | With D1 |
| PD16 | Whether the public launch must earn | D18, §16 | As planned: on sale in M3, with the first Pro tool · bring the template editor and scheduled backup into M2 | As planned, unless D18 needs income at launch. One tool sold as "Pro" invites refunds, so the first price must fit what is there (§8.2). | Before M2 scope is frozen |

## 11. Acceptance criteria

| ID | Criterion | Checks |
|---|---|---|
| AC-PKG-01 | On a fresh install kept in aeroplane mode, every Free row of §3 that needs no network works, and no screen asks the user to sign in or pay. | JT-PKG-08, -09 |
| AC-PKG-02 | Check C1 fails a seeded tier map that breaks it, for each direction it covers. | C1 |
| AC-PKG-03 | Check C2 fails a seeded lower limit, a seeded new limit and a seeded change with no notice. | C2, JT-PKG-14 |
| AC-PKG-04 | In every build type, with entitlement Free, every entry point of every `pro` entry shows the Pro label, and TalkBack reads "Pro feature". | C3, JT-PKG-20 |
| AC-PKG-05 | Check C4 passes on the shipped tier map, and fails a seeded `pro` entry taken from each of its three lists. | C4 |
| AC-PKG-06 | Check C5 passes. Each Pro gate returns the same answer for On this phone, Your keys and Hosted. | C5, JT-PKG-03 |
| AC-PKG-07 | From press until Undo is no longer offered, in every look, no view with a price, a Buy action or the Pro sheet is on screen. An automated walk of every surface in JT-PKG-23 finds none. | JT-PKG-10, -23 |
| AC-PKG-08 | After a successful test purchase, Pro items unlock without a restart within 1 second of the purchase result, and stay unlocked after the process is killed. A purchase that was interrupted, or paid later, unlocks them the next time the app opens once Google Play confirms it. | JT-PKG-34, §6.2 |
| AC-PKG-09 | After reinstalling on a phone signed in to the buying account, Pro is unlocked when the Pro page first opens, with no further action, when Play can answer. Restore purchase gives one of the three messages in §6.4. | JT-PKG-35 |
| AC-PKG-10 | With Pro purchased and the phone offline for 30 days, every Pro item that needs no network still works. Opening the app makes a billing call only while a purchase is unfinished. With "offline only" on, none is made. | JT-PKG-32, §6.2 |
| AC-PKG-11 | With entitlement `Unknown` or `Pending`, or with Play services removed, every Free feature works with no added delay. | JT-PKG-33 |
| AC-PKG-12 | After a refunded test purchase, Pro locks at the next successful check. Nothing the user made is deleted. Made things still work. Each running thing stops and says why. No dictation is lost. | JT-PKG-11, §6.6 |
| AC-PKG-13 | "I rely on voice input" unlocks every Pro item with the network disabled, and a network capture shows no request caused by it. Its state is absent from every place §4.2 lists. | JT-PKG-06 |
| AC-PKG-14 | The switch works with TalkBack and with Switch Access, and is in the first screenful of the Pro page at the largest font size. No step asks for a reason or a document. | JT-PKG-06, JT-ACC |
| AC-PKG-15 | A Mode imported from a pack that contains a template runs in Free. An imported hook or output target arrives inactive, marked "needs Pro" on the review sheet, and the Mode writes to the text box until the user chooses otherwise. | §6.6 |
| AC-PKG-16 | In a build of M1a, M1b or M2, the tier map has no `pro` entry and the Pro page shows the "nothing to buy yet" text. | JT-PKG-41 |
| AC-PKG-17 | A feature with a beta unlock shows the Pro label and the unlock sentence with a version. A production build with any `beta_unlock_until` set fails CI. | JT-PKG-44 |
| AC-PKG-18 | Every price on screen is the string Google Play returned. A search of the code and resources finds no hard-coded price. | JT-PKG-34 |
| AC-PKG-19 | Relay, zero balance: a dictation in a relay Mode ends Inserted, Check it or Kept, never Problem; the Receipt names the fallback; no prompt appears. | JT-PKG-56 |
| AC-PKG-20 | Relay: killing the app after payment and before redeeming leaves the balance correct once the app next opens, and redeeming one purchase twice credits once. | JT-PKG-53 |
| AC-PKG-21 | Relay: every relayed Receipt shows words charged and words left, and a call that fails or arrives after the user's limit shows zero charged. | JT-PKG-54, -55 |
| AC-PKG-22 | With entitlement Free, every Pro tool in the build opens on a sample, and every Pro item with nothing to show opens the Pro page. Nothing in a sample can be saved, exported or run on the user's own data, and moving the phone's clock forward changes nothing. | JT-PKG-24 |
| AC-PKG-23 | For every change to a price or a published limit, `pro.notice` was on the Pro page of a released build, and the same notice in the changelog, at least 30 days before the change. It names what changes, the new value and the date. | JT-PKG-14 |

## 12. Open questions for the brief

None at revision 4.
