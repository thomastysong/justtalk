# Product requirements

**Status:** follows design brief revision 4; not built and not tested on a phone. A working Android preview covers part of this and makes some different choices ([`preview-to-design.md`](preview-to-design.md)). Nothing here has been tested on a phone.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4 (2026-12-24). Where the two disagree, the brief wins and this document is wrong.
**Read this if you are** building or designing a feature and need to know when it is done; writing the test plan; or checking the tier, milestone or scope behind a feature ID.

This is the requirements catalogue: one entry for every feature ID in the brief, with criteria a tester can pass or fail. How a requirement is met belongs to the spec named in the [traceability table](#8-traceability). "Just Talk" is a working name (D0).

## 1. How to read this document

### 1.1 Entries

Each entry has a requirement, one line of facts, and numbered acceptance criteria. The line of facts reads *promise · tier · milestone · Android floor*:

- **Promise:** P1–P6 ([§3](#3-the-six-promises)), the main one first.
- **Tier:** Free or Pro (brief §15). Free always means no account.
- **Milestone:** from brief §16. A rule with no milestone of its own there ships with the part it governs.
- **Android:** the lowest version the requirement applies to.

Cite a criterion as "JT-SRF-05 AC4". Unless it says otherwise, a criterion is run on the three reference phones of [§5](#5-release-gates). "Traffic capture" means a network capture on the phone; "instrumented" means a test build or test app that records the event in question.

IDs are the brief's; none is new. Where the brief gives an area no numbered items, the area gets one entry with lettered clauses. A clause letter is a label in this document, not a feature ID; the spec that owns the area may number its items. JT-SRF-11 is retired. JT-STU has only -01, -04, -09, -10 and -11.

### 1.2 Standing of facts

| Mark | Meaning |
|---|---|
| **[source]** | Read by the research in Android or library source code. Says nothing about a phone maker's build. Versions stand behind it where they matter; a "17-based" tree is one public source tree based on Android 17. |
| **[vendor]** | The vendor's own documentation, often seen only as an excerpt. |
| **[reported]** | Someone else's report or measurement. |
| **[spike]** | To prove in a spike (brief §16) before a milestone depends on it. |
| **[not established]** | Neither the brief nor the research gives a value. Collected in [§10](#10-not-established-what-this-catalogue-waits-on). |
| **†** | A value to be tuned: a starting value from the brief, or from the spec that owns the entry. |

"R08 §2.1" means research report 08, section 2.1; "R08 log 6" means row 6 of its verification log. "The rival" is Wispr Flow on Android, as documented in 2026.

Counts of Android reviews come from R12: a public third-party dataset of 4,119 Google Play reviews of the rival, labelled by a language model. Its reliability label matched hand labels half the time (R12 §1–§2). Treat the counts as indications.

### 1.3 Words

Names follow brief §3. The five looks (Ready, Listening, Working, Done, Needs you) are ordinary words and may be used as status text. Landed, Guard, Joiner, Journal and Field Rules are internal. People read "text box", never "field".

## 2. Goals and non-goals

### 2.1 Goals

1. **Keep what people value in AI dictation** (brief §1): it works in any text box, including notification replies and address bars; it is fast; one control does tap and hold; light clean-up fixes fillers, punctuation, lists and "actually, make that three"; the user's own keyboard stays; names it has seen are spelled right.
2. **Answer the 22 problems in brief §1** (C-01 to C-22), above all: words that are lost or do not land; a set-up that cannot be finished; a compulsory account; wrong, missing or invented words; an overlay that vanishes or is in the way; alarming access with little proof; limits and prices that arrive without warning; wrong language or script; banking apps that refuse to run; online-only use; little to adjust; battery, heat and standing notifications; and rewriting that cannot be turned off. [`complaint-resolution.md`](complaint-resolution.md) says where an answer is only partial.
3. **Hold six promises, each shown by a test** ([§3](#3-the-six-promises), [§5](#5-release-gates)).
4. **Work on the phone with no account, no network and no cap** on on-device dictation.
5. **Be adjustable at three depths without needing set-up** (JT-MODE-05).
6. **Reach parity with the rival on Android by M2:** every feature it had there on 2026-12-23 ships by M2, apart from the exceptions and partial matches in brief §18, and nothing that is free there on Android is Pro here. The named exceptions are the features not kept ([§9.1](#91-not-kept-from-the-rival), D7); team packs and managed settings, tablets and a place per fold posture, and buying Pro tools (all M3); and live sync (Later).

### 2.2 Non-goals

Just Talk is not the following; the full list is in [§9](#9-non-goals-and-features-not-kept).

- a general typing keyboard (D17: decided at the end of M1a);
- an assistant: dictation never answers a question or follows an instruction found in speech (JT-TXT-03);
- a meeting recorder (D16);
- a cloud service: there is no Just Talk account, and no Just Talk server in the default path (D4 is open);
- a product for iOS or desktop;
- a floating control on Android 10–12;
- a product that wins by "AI removes the ums" alone, which others now give away (brief §1).

## 3. The six promises

The wording is the brief's.

| # | Promise | What must be true | Tests | Main areas |
|---|---|---|---|---|
| P1 | **It hears you right.** | A published quality bar per language and phone class. Doubtful words are marked; tap one to fix it and it stays fixed. Names can be taught from any shared text. | T4, T8 | JT-QA, JT-CAP, JT-FIX, JT-DICT, JT-LANG |
| P2 | **It lands, and you can see that it did.** | Every dictation is written to the phone first. Text is typed into the box, not through the clipboard. Every insertion ends *Inserted*, *Check it* or *Kept*, never lost and never doubled. Undo is one tap. The Bead warns before the user speaks where text will be kept. | T2, T3, T5, T6 | JT-INS, JT-CAP, JT-HIST |
| P3 | **It only changes what you allow.** | Tidy is rules, not a language model: it can delete, punctuate and format, and cannot write a word the user did not say. Rewriting is a choice per Mode and per app. A guard checks numbers, names, negations and pronouns (in a language without word lists: length, numbers, names and script). The original is always kept and a diff shows every change. | T10 | JT-TXT, JT-MODE, JT-EDIT |
| P4 | **It is yours, and you can check.** | Works on the phone with no account. Every dictation has a Receipt; every read of a text box is in the Access log; an offline edition has no internet permission; the user can see when Just Talk has sent nothing off this phone today, with what that line does not count (Android's backup, Google Play) named under it. | T1 | JT-PRIV, JT-CTX, JT-SYNC |
| P5 | **It is there, or it tells you why.** | Survives ordinary process kills. When the phone switches it off, the user is told the next time they open Just Talk or reach for a surface Android still lets run, with guided steps. There is always another way in. | T11, T12 | JT-SRF, JT-REL, JT-ACC |
| P6 | **It bends.** | Modes that switch by app. Rules that propose themselves. Look, gestures, engines and automation to change and to share as files. Defaults that need no set-up. | T7, T9, T13 | JT-ONB, JT-MODE, JT-STU, JT-AUTO |

**No surprises** applies to every entry:

| Rule | Test |
|---|---|
| On-device dictation is free and unmetered. | No word, minute or session counter limits on-device dictation in any build. T5 and a soak test (length set by the test strategy) show no limit, slowdown or sign-in request. |
| Every real limit is a published number, and a change to a price or a limit is announced. | Each enforced limit appears, with its unit, in the table generated from the settings registry (JT-STU-11). Trigger each and compare. A change to a price or a published limit is shown in the app and the changelog at least 30 days before it applies. |
| A feature that has shipped free stays free. | Nothing marked Free in an earlier public release is Pro in this one. Published limits only go up. |
| The on-device version of a feature is never priced above its cloud version. | Checked against brief §15 at each release. |
| An update is never forced before the user can dictate on the phone. | With an update waiting, on-device dictation starts and finishes with no update screen in the way. |
| Losing Pro never deletes or breaks anything the user made. | After a refund, everything made with Pro is still there and works as saved. Pro services such as scheduled backup stop, say so, and keep their settings ([`pricing-and-packaging.md`](pricing-and-packaging.md) §6.6). |

## 4. Target users

From brief §4. The last column names the entries that carry the first minute.

| Who | Switching from | The first minute must show | Carried by |
|---|---|---|---|
| **Samsung and other non-Pixel owners** | Weak built-in dictation; no access to Google's newest voice typing | It works in their messaging app, offline, with their keyboard untouched | JT-ONB-01, JT-SRF-01, JT-SRF-02, T1 |
| **Wispr Flow and Typeless users** | A weekly cap, a session limit, a sign-in wall or a vanished bubble | No account, no cap, and a Bead that explains itself | JT-PRIV-01, JT-CAP-04, JT-BEAD-02, JT-BEAD-05, JT-REL-04 |
| **Privacy-first users and work phones** | Products that send audio to a third party | Aeroplane mode works, and a Receipt says nothing left | JT-PRIV-02, JT-PRIV-03, JT-REL-06, JT-TEAM |
| **Tinkerers** | Fixed gestures, preset styles, no model choice | Their own models, instructions, gestures and automations | JT-ENG-06, JT-ENG-08, JT-ENG-09, JT-MODE, JT-STU, JT-AUTO |
| **People who rely on voice** | Typing that is slow, painful or impossible | The Bead works with assistive services and starts without touching the screen | JT-ACC, JT-SRF-06, D12 |
| **Multilingual speakers**, including people who mix two languages in a sentence | Wrong language or script; no switching | Their languages are covered, or Just Talk names the engine that covers them | JT-LANG-01 to -04, JT-ONB-02 |

In the rival's Android reviews people who rely on voice appear mostly as satisfied users, and as people hurt by the cap (R12 §14).

## 5. Release gates

Each feature release is run against Wispr Flow, Gboard voice typing and the leading open-source voice keyboard on three reference phones: a flagship, a mid-range Samsung and a Xiaomi with 4 GB of memory. "The leading" one is the most-starred maintained voice keyboard, chosen at each milestone and kept until the next. The scorecard is published. An urgent fix may ship on the automated tests alone. A milestone's exit measures are the tests marked for it or for an earlier one (brief §16). Until a spike has run, every number is a target.

| Test | Must be true | Promise | First applies | Entries it proves |
|---|---|---|---|---|
| **T1** | Dictation works in aeroplane mode, and in the default set-up a network capture shows no audio, text or identifiers leaving Just Talk, with and without a VPN. Android's own backup and Google Play's traffic are named apart (JT-PRIV-11). | P4 | M1a | JT-PRIV-02, JT-PRIV-05, JT-ENG-02 |
| **T2** | Kill the app mid-sentence: the words come back, missing at most the last second (JT-CAP-03). | P2 | M1a | JT-CAP-03, JT-REL-05 |
| **T3** | In the 50 most-used apps every dictation ends *Inserted*, *Check it* or *Kept*; none is lost or duplicated, including the fiftieth message in one open chat and a 20-minute dictation. The three rates are reported. The spike sets the ceiling for *Check it*. | P2 | M1b | JT-INS-01 to -04, -08 to -10 |
| **T4** | Release to text, offline, mid-range phone, ten-second utterance: p50 under 0.6 s. Assumes words are decoded while the user speaks; the spike confirms or resets the number. | P1 | M1a | JT-ENG-01, JT-QA-01 |
| **T5** | A 20-minute dictation completes, with a 60 s pause in it and with the phone's shortest screen timeout. | P2 | M1a | JT-CAP-04, JT-BEAD-02 |
| **T6** | From the moment the Bead responds (about 100 ms after touch) to the first captured audio: p95 under 150 ms on the phone microphone. Reported separately with a screen reader running, because Just Talk waits for its speech to end. | P2 | M1b | JT-BEAD-01, JT-CAP-02, JT-CAP-10 |
| **T7** | Tapping Install, on Wi-Fi, to the first inserted dictation: under two minutes. First opening the app to the first dictation inside it: under 60 seconds with one permission. Neither waits for the larger model. | P6 | M1a (with the keyboard), M1b (with the Bead) | JT-ONB-01, JT-ONB-03 |
| **T8** | Word accuracy and edits needed per 100 words on a fixed clip set (quiet, noisy, whispered, accents, names, numbers, two languages and, where volunteers agree, atypical speech) against the same rivals, published per group. "Loses" means worse by more than the clip set's confidence interval. A loss is published and first run says so for that language; from M2 it also stops that engine from being the default. | P1 | M1a | JT-QA-01, JT-QA-02, JT-CAP-05 |
| **T9** | Five of five first-time users insert a sentence within ten seconds of first seeing the Bead, with no instructions; within thirty seconds using TalkBack. | P6 | M1b | JT-BEAD-05, JT-ONB-04, JT-ACC |
| **T10** | Tidy adds no word on the whole clip set and leaves already-clean sentences unchanged, including ones that use command words in their ordinary sense ("trial period", "colon cancer", "a new line of shoes"), in every language that has commands. | P3 | M1a | JT-TXT (b) and (d) |
| **T11** | Seven days on each reference phone without opening the app: the Bead is still there, or the user was told by something that still runs. A phone maker that silences everything is named as a published exception. | P5 | M1b | JT-REL-04, -07, -08, -10 |
| **T12** | No measurable typing slow-down, and battery use between dictations under a limit set by the spike and then published. | P5 | M1b | JT-REL-11, JT-REL-03, JT-PRIV-10 |
| **T13** | A first-time user makes one app use Word for word, unaided, within a minute. | P6 | M2 | JT-MODE-02 |

- **Default rule.** From M2, a tier that loses to a rival on a language or phone class is not the default there (JT-QA-02).
- **T4's number** rests on other people's measurements: about 0.2–0.5 s if text is decoded during speech, 1–1.5 s for one decode at the end on the larger model (R09 §6.3, an inference). It is measured with the model loaded; the first dictation in an app the user rarely uses is reported apart.
- **Apps left out.** Apps where a shipped rule hides the Bead are left out of the 50 in T3 and in the commit matrix (spike S2).
- **How each test is run** (sample sizes, clocks, test phones, how the 50 apps are chosen, the stop-ship list) is in [`test-strategy.md`](../architecture/test-strategy.md). The clip set is in [`speech-pipeline.md`](../architecture/speech-pipeline.md) §10.
- **Markets (D23).** United States, United Kingdom and India for M1b; Germany, Spain, France and Brazil join for M2. The 50 apps, the bank matrix, the clip set and the name search follow from this. For India, M1b is judged on Indian-accented English. Hindi and mixed Hindi and English are measured on the bench and reported from M1b, and become a gate once an engine on the phone is offered for them. A market joins only with a licence-cleared engine on the phone for its language, or with first run saying what that language needs.
- **Store claims.** A claim in the store listing needs a passing test behind it and states its limit in the same sentence (brief §14). In every language the name has at most 30 characters, the short description 80 and the long one 4,000.
- **[not established]:** the three phone models and the source of the app ranking. The spikes settle them.

## 6. Milestones, Android floors and tiers

### 6.1 Milestones

```mermaid
flowchart LR
    S["Spikes<br/>prove the risky parts"] --> A["M1a closed test<br/>the core without accessibility"]
    A --> B["M1b beta<br/>it lands"]
    S -- "Play pre-flight must pass before release" --> B
    B --> C["M2 public launch<br/>it bends, and it hears you right"]
    C --> D["M3 everywhere<br/>reach"]
    C -- "owner decision after the M2 scorecard" --> L["Later<br/>depth"]
```

| Milestone | Theme (contents: brief §16; schedule and spikes: [`roadmap.md`](roadmap.md)) |
|---|---|
| **Spikes** | Prove the risky parts first. The ones entries here wait on are in [§10](#10-not-established-what-this-catalogue-waits-on). |
| **M1a**, closed test | The core without accessibility: keyboard, in-app dictation, journal, English Exact and Tidy, basic History. 30 to 50 people for four weeks. |
| **M1b**, beta | It lands: the Bead, the insertion ladder, Undo, Health, Bank mode, Receipt, Access log. Built alongside M1a, but not released until the Play pre-flight passes, and opened to everyone only when the name is cleared (D0). |
| **M2**, public launch | It bends, and it hears you right: Modes, rules, the user's own engines, fix it once, Edit by voice, full Words, backup. |
| **M3**, everywhere | Reach: widget, shortcuts, automation, shared audio, system recogniser, tablets and foldables, ChromeOS and DeX if they pass, teams, offline edition, Quiet voice and Noisy place, bring a model file, the purchase flow with "I rely on voice input", and the Pro tools. |
| **Later** | Only my voice; live sync; pack library; Wear OS; hosted relay if chosen; Voice start; meeting-length sessions with speaker labels; assistant role. |

The core loop (speak, it lands, it is trusted) is finished and measured before side features start.

### 6.2 Android floors

| Android | What works (brief §13) |
|---|---|
| **13 and later** | Everything, including the Bead. |
| **10–12** | Just Talk keyboard, Notes, tile, share target, selection action. No Bead. |
| **16 and later** | Also the live update (JT-SRF-10). |

The accessibility input connection the Bead types through exists only from Android 13 **[source]** (R08 §2.1). About 32% of active devices were below that in the figure the research cites (R04 log 36). The app's target Android version is 36 for M1a, then 37 once the microphone and large-screen spikes pass and the local-network permission is handled (JT-ENG-06). It is never below 30, or the accessibility shortcut stops switching Just Talk back on (JT-REL-09).

A microphone is the only hardware the app requires. Support for tablets, foldables, ChromeOS or DeX is claimed only after speak, land and Undo pass there.

### 6.3 Tiers

Everything is Free unless it is in this table (brief §15). Pro is one purchase, and as planned nothing is on sale until M3 (D18). A buyer keeps everything they bought; a later major version may sell new tools, never the old ones again.

| Pro item | Area |
|---|---|
| Stats trends and CSV export | JT-STAT |
| Skin editor | JT-STU-01 |
| Authoring packs, signing a team pack included | JT-STU-09, JT-TEAM |
| Scheduled backup | JT-SYNC-04 |
| Live sync of anything except words, snippets, Modes and App Rules | JT-SYNC-03 |
| Automation: Read-text and Change-settings grants, hooks, multi-step actions, sending by itself to an app, file or address, config folder | JT-AUTO |
| Template editor with placeholders, model settings and test bench | JT-TXT (e) |
| Shared audio longer than 15 minutes; subtitles export | JT-SRF-07 |

Hosted relay credit, if D4 adds a relay, is sold separately; the app shows what is left, and at zero Tidy on the phone carries on. Three rules apply to every entry. Nothing free in the rival on Android at the research date (2026-12-23) is Pro here. Assistive features (hands-free start and stop, hardware and switch triggers, the automation assistive technology needs) are free for everyone, and the rest of Pro unlocks with one switch, "I rely on voice input" (M3), with no proof asked and no record kept, not even in a backup (D12). A Pro feature is labelled Pro from the first build it appears in.

## 7. Requirements catalogue

Whatever surface starts it, a dictation runs through the same stages: press → capture → journal → recognise → text stages → insert → verify → History. It ends in exactly one of five outcomes, unless no words were found, nobody spoke or the text stages left nothing to insert (JT-BEAD-01 AC5, AC8). Three are insertion results (JT-INS-01); two are not. A result sent somewhere else by design is not a failure and says where it went instead: "Copied", "Saved to Notes" or "Sent to ‹name›" (the app, file or address). A share sheet closed without a choice ends *Kept*.

```mermaid
stateDiagram-v2
    state "Check it" as CheckIt
    [*] --> Ready: a text box is active
    Ready --> Listening: press, recorder starts
    Listening --> Working: finish
    Listening --> Cancelled: Cancel
    Working --> Cancelled: Cancel on the strip, before the text is sent
    Working --> Inserted: the app itself showed the change
    Working --> CheckIt: text sent, nothing confirms it
    Working --> Kept: nothing sent, or box proven unchanged
    Working --> Problem: failure, audio is safe
    Working --> [*]: no words found, nobody spoke, or nothing left to insert
    Inserted --> [*]: History, Undo
    CheckIt --> [*]: History, Insert again, Copy
    Kept --> [*]: History, Insert here, Copy, Retry
    Cancelled --> [*]: History for 24 hours, Recover
    Problem --> [*]: History, one sentence and one button
```

### 7.1 Surfaces (JT-SRF)

One dictation core sits behind several surfaces, so a dead overlay never means no dictation. Nothing can type into another app unless the accessibility service or the Just Talk keyboard is active. A keyboard is the largest feature request in the rival's Android reviews, at about 60 (R12 §1).

#### JT-SRF-01 Bead

A floating control, drawn by the accessibility service, starts, stops and reports dictation beside the user's own keyboard and types into the focused text box. Just Talk never asks for "Display over other apps".

*P2, P5 · Free · M1b · Android 13+*

1. With microphone and accessibility access and no other grant, the Bead appears when a text box in another app gains focus with the keyboard showing, and a tap dictation ends *Inserted* there.
2. No build requests "Display over other apps", and Just Talk never appears in that access list. An accessibility overlay does not need it **[source]** (R08 §3.1); makers' builds and Android 17 **[spike]**.
3. The phone's active keyboard is the same before, during and after a Bead dictation.
4. On Android 10–12 the Bead is neither offered nor shown (JT-ONB-03). With accessibility access off, none appears and JT-REL-04 applies.

#### JT-SRF-02 Just Talk keyboard

A voice keyboard, registered with Android as one, that needs no accessibility access types through the standard input connection with true live text, then hands back to the previous keyboard by itself. It is a fallback, not an equal, on keyboards that will not hand over to it.

*P5, P2 · Free · M1a · Android 10+*

1. With accessibility access off, a dictation is typed into the focused text box, and the words appear there while the user speaks.
2. After *Inserted*, the previous keyboard returns with no action after 3 s†, and Undo can be used until then. The system accessibility timeout lengthens the 3 s. After *Check it* or *Kept* the Just Talk keyboard stays until the user acts. With "Stay" on it remains until the user switches away; "Stay" is on in the Accessible set-up and while an assistive service runs.
3. It is reached with the system keyboard-switch key, with the microphone key of a keyboard that supports voice keyboards, or, where the Bead cannot type, through the tile (M1b). There a tap on the tile opens the capture screen, whose text button "Use the Just Talk keyboard" opens Android's keyboard picker: three taps. With "Without the Bead, the tile opens" set to The keyboard picker, the tile opens the picker through a small Just Talk window: two taps. The target is two taps by at least one way in **[spike]**. The microphone key opens the first voice keyboard that keyboard finds. If the phone's own voice typing is on, it often opens that instead, and first run says how to switch it off. No notification opens the picker.
4. While open it offers delete, new line, cursor movement, common punctuation and Undo. After handing back, the text is in History and Undo is no longer offered.
5. An App Rule "use the Just Talk keyboard here" (M2) hides the Bead in that app and offers the switch. Its text says that it does not by itself satisfy a banking app (JT-REL-09).

Gboard and Samsung Keyboard do not hand over to a third-party voice keyboard **[reported]** (R08 §5, log 30). Android ignores a request for the picker that comes from the tile itself **[source]** (13, 14, 16 and a 17-based tree), so the capture screen or a small Just Talk window asks for it. Which keyboards hand over, whether the return works, and how many taps each of the tile's two ways costs: **[spike]**.

#### JT-SRF-03 Quick Settings tile

A tap on the tile starts or finishes a dictation. The tile also shows status, and holding it opens its panel: Bank mode, Pause, Hide, Bring back, Reset the Bead.

*P5 · Free · M1b · Android 10+*

1. With the Bead on and a text box focused, a dictation started from the tile ends *Inserted*, *Check it* or *Kept* for that box. Where an App Rule hides the Bead it ends *Kept* (JT-BEAD-04 AC8).
2. Where the Bead cannot type (Android 10–12, the Bead never set up or blocked by Advanced Protection or an administrator, or a user who said "I don't need the Bead"), a tap opens the capture screen, which records at once. The text goes to the clipboard and History, and from M2 to Notes too, and the result says so. One setting, "Without the Bead, the tile opens", offers The recorder (default) · The keyboard picker; with the second, the tap opens Android's keyboard picker and records nothing.
3. When Android has switched the Bead off, the subtitle reads "Off, tap to fix" and a tap opens the guided fix, with "Dictate to clipboard" beside it, where Android still runs the tile (JT-REL-04); its text goes where AC2 says. For a user who said "I don't need the Bead", AC2 applies instead.
4. While the Bead is hidden, the tile gives the reason (for example "Hidden here because: banking app"), and Bring back in its panel returns it. For a banking app it adds "If it refuses to open, use Bank mode."
5. Each of the panel's five actions works, and none needs the Bead on screen. Whether holding the tile opens the panel on every maker's phone: **[spike]**.
6. With the Bead on, a tap opens the microphone at once. The service then closes the shade, and the dictation is bound to the text box that takes the focus back within 500 ms†. If none does, nothing is bound and Done asks "Insert here?". The second tap also closes the shade before anything is written. Until the shade has closed the tile shows "Listening"; after that the pill shows. Whether the box takes the focus back: **[spike]**.
7. On a locked phone a tap asks for the unlock first **[spike]**; then it does what AC2, AC3 or AC6 says. The microphone never opens before the unlock.

#### JT-SRF-04 Home-screen widget and app shortcuts

A widget and launcher shortcuts start a dictation without the Bead. The text goes to Notes or the clipboard.

*P5 · Free · M1b (three app shortcuts); M3 (the rest) · Android 10+*

1. With accessibility access off, a capture from the widget works, and the widget says where the text went.
2. When accessibility access has been switched off, the widget says "Bead is off" with one action to the guided fix. After a force stop, Android 15 and later disable widgets **[vendor]**, so nothing promises this there.
3. Three app shortcuts ship in M1b: bring the Bead back, Bank mode, and reset the Bead.

#### JT-SRF-05 Notification actions

Notification actions offer insert last, copy last, stop, cancel and bring back. Text goes into the text box if the Bead is on, otherwise to the clipboard.

*P5, P2 · Free · M1b · Android 10+*

1. During a session its notification offers Stop and Cancel, with the same effect as on the Bead.
2. After *Kept*, "Insert last" goes through the insertion ladder when the Bead is on, asking "Insert here?" as JT-INS-02 requires. "Copy last" copies and says so.
3. While the Bead is hidden for a while, a silent notification reads "Hidden until ‹time› · Bring back", and its action works.
4. The recording, hidden and Bank mode notifications make no sound and no vibration. None exists when no session is running and nothing is hidden or paused (JT-REL-03), so no standing notification starts a dictation.
5. With notifications denied, dictation, the tile and the app still work; only these actions are missing.
6. From Android 12, Android may hold a recording notification back for about ten seconds **[source]**. Just Talk asks for it at once whenever the pill cannot show, and whenever a screen reader is on.

#### JT-SRF-06 Hardware triggers

Up to three keys or switches on an external keyboard do three things: start and finish, Cancel, Undo. A wired headset button also starts and stops a dictation. So do three experiments: a volume-key hold, a Bluetooth headset button (tap to toggle), and mouse and stylus buttons. Android's accessibility shortcut is not a dictation trigger; it turns Just Talk on and off (D20).

*P5, P6 · Free · M1b (keys); M3 (the rest) · Android 13+*

1. With a start key set and a text box focused, pressing it starts a hands-free session and pressing it again finishes; the result is *Inserted*, *Check it* or *Kept* (always *Kept* where an App Rule hides the Bead, JT-BEAD-04 AC8). No on-screen keyboard is needed. A second and a third key do what Cancel and Undo do on the Bead (M1b).
2. Key filtering is off until the user turns it on, is a red switch, and while off Just Talk receives no key events (JT-PRIV-10).
3. Experimental triggers are labelled and off by default. If one fails to start a session, the reason is shown (JT-CAP-08).
4. Activating Android's accessibility shortcut never starts a dictation.

Android waits at most 500 ms for the service to answer each key event **[source]** (R08 log 22). Which buttons reach the service on each maker's phones: **[spike]**. If a maker's consent screen lists key filtering in alarming words, keys move to M2 and the first public build does not declare them.

#### JT-SRF-07 Share target

Just Talk appears in the share sheet to transcribe audio, clean up text, or "Learn words from this" (JT-DICT-05). Results go back to the share sheet, to Notes or to History.

*P1, P5 · Free; Pro for audio over 15 minutes and subtitles export · M2 (text); M3 (audio) · Android 10+*

1. In aeroplane mode a shared voice note becomes a transcript, saved to History and offered with Share and Save to Notes.
2. Sharing text and choosing a Mode returns the cleaned text with a diff, Copy and Share.
3. "Learn words from this" on text, a plain-text or Markdown file, a chat export or a contact card opens the tick list of JT-DICT-05.
4. Shared audio up to 15 minutes is free. For a longer file the Pro label shows before the work starts.

#### JT-SRF-08 Text-selection action

"Edit with Just Talk" in the standard text-selection menu (often under More) opens Edit by voice or Apply a Mode on the selection.

*P3, P6 · Free · M2 · Android 10+*

1. In an app that shows the standard menu, the action opens the Edit card with the selection as its "before" text.
2. Where the app allows it, Apply replaces exactly the selection. Where it does not, the result is offered with Copy and the card says why.
3. It works with accessibility access off.
4. Apps that do not show the standard menu are in the known-issues list. The Bead's More is the other way in (JT-EDIT-02).

#### JT-SRF-09 System speech recogniser

Apps and keyboards that ask the system for a speech recogniser can use Just Talk's engines. The text goes back to the caller.

*P5 · Free · M3 · Android 10+*

1. With the switch of AC4 on, and where the phone lets the user choose Just Talk as its recogniser, an app that asks for speech recognition receives Just Talk's transcript, also in aeroplane mode with an on-device engine.
2. The session is journaled and appears in History with a Receipt that names the calling app.
3. Health says that Gboard and Samsung Keyboard do not ask for another recogniser **[reported]**.
4. Off as installed; one switch, "Let other apps use Just Talk for speech", turns it on.
5. Only engines on this phone serve other apps.
6. Each use writes an Access log row and shows the open-microphone signs with the app's name.

#### JT-SRF-10 Live update

On Android 16 and later a live update shows a session that runs away from the Bead. It is never a standing presence.

*P5 · Free · M3 · Android 16+*

1. A session started from the tile with no Bead on screen shows a live update with elapsed time and Stop, removed when the session ends.
2. A session with the Bead on screen posts none, and none exists when no session runs.

Google's guidance limits live updates to ongoing, user-started, time-sensitive activities **[vendor]** (R08 log 21).

#### JT-SRF-12 Automation entry points

Other apps start and control dictation through published intents and a Tasker plugin (JT-AUTO).

*P6 · Free for the Control grant; Pro for the rest · M3 · Android 10+*

1. A caller with the Control grant starts a session while the Bead is on, and the result goes where the request asked.
2. With the Bead off, the same request opens Just Talk's capture screen, or shows a "Tap to dictate" notification where Android does not allow that; it does not fail silently.
3. A request from a caller with no grant starts nothing and changes nothing.
4. The plugin offers the same actions and events as the intents.
5. In an app where an App Rule hides the Bead, a requested dictation ends *Kept* (JT-BEAD-04 AC8). After a No to "Is this your own screen?", a request to start is refused (JT-BEAD-04 AC4).

### 7.2 First run (JT-ONB)

154 Android complaints are about set-up, at 1.70★, and 116 about sign-in, at 1.41★ (R12 §4). Just Talk's first dictation needs one grant and no account, and every later step can be skipped.

#### JT-ONB-01 First dictation within 60 seconds

The first dictation happens inside the app, with the microphone permission only, on a small starter model shipped with the app. The first screen shows what the clean-up does before anything is asked for. The better model downloads afterwards and never blocks dictation.

*P6, P4 · Free · M1a · Android 10+*

1. On a fresh install, in aeroplane mode, a first-time user completes a dictation in the practice box within 60 seconds of first opening the app, having granted only the microphone (T7). No account and no download are involved.
2. The offer of a better model shows its size, memory need and a mobile-data choice before anything downloads.
3. Declining it, a failed download and a download in progress all leave dictation working on the starter model.
4. The first screen shows one before-and-after example of the clean-up, before any permission is asked for.
5. On a tablet, foldable, Chromebook or DeX the first screen says what is untested.

#### JT-ONB-02 Language choice

The language choice, preset from the phone, decides which model is offered and says plainly which tier covers that language.

*P1 · Free · M1a · Android 10+*

1. The phone's language is preselected and can be changed before any download starts.
2. For a language the starter model does not cover, the first screen says so and offers the download, or from M2 the phone's recogniser, instead of a bad first result. Where neither exists yet, it says plainly that the language is not ready.
3. For a language where no on-device engine meets the bar (JT-QA-02), first run says so in one sentence and offers the best available option.
4. The tier named in first run matches the language table (JT-LANG-02). Before the table ships in M2, it comes from the same harness results.

#### JT-ONB-03 Grants in stages

Grants come in stages, each useful alone and each skippable: the microphone first, then only what a chosen way in needs. "How should Just Talk appear?" shows the Bead first, marked Recommended, then the Just Talk keyboard; both can be chosen.

*P6, P4 · Free · M1a (microphone, keyboard); M1b (Bead) · Android 10+ (Bead stage 13+)*

1. Skipping a stage leaves the app usable with what was granted, and the stage can be reached later from Health and from Settings › Ways in. Steps are named, never counted, and every step has Back and "Not now".
2. After the microphone stage, in-app dictation works. After the keyboard stage, dictation into other apps works. After the Bead stage, the Bead appears.
3. On Android 10–12 no screen offers the Bead; first run ends at the keyboard stage and says why. Wherever the Bead is not offered, and always in M1a, only the keyboard shows.
4. The Bead needs two grants, microphone and accessibility access. Notifications are recommended (JT-ONB-06). No other permission prompt appears.
5. If a finance app known to refuse accessibility services is installed, the screen names it before the permission, shows the keyboard first and marks the keyboard as Recommended (D21). Limits of Bank mode known for that app are said there too (JT-REL-09 AC5). The list is short, bundled and published, and the check stays on the phone.
6. No step opens a browser or a web page.
7. A grant is asked for only after its way in was chosen. With only the Bead chosen, Android's keyboard list never opens; with only the keyboard chosen, no accessibility screen does.

#### JT-ONB-04 Practice box

A practice box teaches tap, hold, Keep listening, Cancel and Undo with a ghosted Bead. Optional exercises: a message, an email, a quiet voice.

*P6 · Free · M1a (practice box); M1b (Bead lessons) · Android 10+*

1. The practice box and its ghosted Bead need the microphone permission only.
2. Each of the five actions has a step that completes only when the user performs it, and every step can be skipped.
3. The exercises are offered, never required.
4. T9 passes.
5. In a tap-only set-up, or while an assistive service runs, the hold tasks are left out.

#### JT-ONB-05 Trap guards

First run recognises and explains the known traps: the accessibility "shortcut" switch mistaken for the main one, restricted settings, work-profile installs, administrator blocks, and TalkBack switched on by mistake. The app returns by itself when a grant is detected.

*P5 · Free · M1b · Android 13+*

1. The guide points at the main switch and says to leave the shortcut switch for later. If the user turned on only the shortcut switch, Just Talk shows that access is still off and which switch to use.
2. First run never offers to set up the shortcut. JT-REL-09 AC2 says where it is offered.
3. If a build installed from a file has its accessibility switch blocked, first run shows the steps for that Android version. Restricted settings (Android 13–14) and enhanced confirmation (15 and later) guard such installs **[source]** (R08 log 11).
4. In a work profile, first run offers only the Just Talk keyboard. It says that Android allows neither the Bead nor the tile there, and that both need Just Talk in the personal profile. If an administrator blocks accessibility services, first run says so and offers the Just Talk keyboard.
5. The app notices a grant within 2 s, and its screen returns without the user pressing Back, on the phones where the spike shows this works **[spike]**.
6. If TalkBack came on during set-up, Just Talk says so and shows how to turn it off.
7. In the M1b test at least four in five first-time users finish the accessibility step unaided. One of the phones is a OnePlus.

#### JT-ONB-06 Disclosure and the timing of asks

A plain disclosure comes before accessibility access (JT-PRIV-09). Notifications and the battery step come after the first success, not before.

*P4, P5 · Free · M1b · Android 10+ (accessibility disclosure 13+)*

1. The accessibility settings screen cannot be reached from Just Talk without the disclosure and an explicit agreement. Declining returns the user to a working app.
2. The disclosure matches the table of JT-PRIV-12 row for row.
3. The notifications prompt appears only after the first successful dictation into another app, by Bead or keyboard, with its reason. The battery step follows JT-REL-08 AC1.

Google Play requires disclosure and consent for accessibility services **[vendor]**. The research saw the policy only as excerpts (R08 §6.1), so the wording waits for the Play pre-flight.

#### JT-ONB-07 Three optional steps

From M2, first run offers "How tidy?", one screen with Tidy (on this phone, the default) or a smarter rewrite with the user's own key; "Teach it your names" (JT-DICT-05); and "Names on this phone" (JT-CTX (c)).

*P3, P1 · Free · M2 · Android 10+*

1. Each step can be skipped in one tap and never blocks first run.
2. "How tidy?" states the difference in one honest sentence. Leaving it untouched keeps Tidy, and no rewrite is ever switched on without the user choosing it (D19). Choosing the rewrite makes Clear the default Mode; Everyday does not change.
3. "Teach it your names" meets JT-DICT-05, and "Names on this phone" meets JT-CTX (c) AC1.
4. First run can be replayed from Health.

### 7.3 The Bead (JT-BEAD)

Of 264 Android reviews about the rival's bubble, 93–96 say it disappears or stops and 51–54 say it gets in the way (R12 §4). [`bead-spec.md`](../ux/bead-spec.md) owns the detail.

#### JT-BEAD-01 How a touch is read

A touch is read as a drag, a tap or a hold, and only a tap or a hold opens the microphone.

*P2, P1 · Free · M1b · Android 13+*

1. A touch that leaves the slop radius (8 dp†, or the platform's own if larger) before about 100 ms is a drag: the Bead moves, the system microphone indicator stays off and no audio is written.
2. A touch still inside slop at about 100 ms is a press: the recorder starts, and audio from that moment is in the journal and the result. On a Working Bead this happens only once the hold is confirmed (JT-BEAD (f) AC6).
3. Lifting before the threshold starts hands-free, including a very quick tap that lifts before 100 ms. Staying past it starts hold to talk. The threshold is 250 ms, or the phone's "touch and hold delay" if the user has changed it, adjustable from 150 to 1,000 ms.
4. A hold released on the Bead within about 600 ms with no speech is treated as a tap. A press the system interrupts (a call, a gesture) becomes hands-free, and nothing said is lost.
5. An empty transcript inserts nothing, and the Bead returns to Ready. If sound was heard but no words were found, one line says "No words found · Try again". A session the user finishes in which nobody spoke ends silently, with a quiet row in History; with a screen reader running it says "Stopped. Nothing was heard."
6. A second press within 500 ms of the last one is ignored, unless double-tap is switched on.
7. The M1b test report counts the microphone starts that users did not want.
8. If the text stages leave nothing (only "um", or all of it taken back), nothing is typed and one line says "Nothing left to insert · Use original". The original stays in History.
9. In each of the three cases of AC5 and AC8 the audio is kept for 24 hours†, the session has no outcome, and no figure counts it. With "keep nothing" on, none of it is kept and Try again is not offered.
10. Try again does not repeat the same pass. It skips no quiet part, uses the next engine in the chain if there is one, and lets the user pick another of their languages.

#### JT-BEAD-02 Session manners

There is no session cap, and nothing the user or the phone does meanwhile loses the session.

*P2 · Free · M1b · Android 13+*

1. No session ends because of elapsed time. A 20-minute hands-free dictation completes with the timer visible throughout (T5).
2. If nothing above the room's noise is heard in the first 8 s, a hands-free session shows a short "Still there?" countdown (3 s†), then cancels and shows "Cancelled · Recover" (JT-CAP-09). Sound that may be speech counts as speech, so a session with only doubtful sound is never cancelled. On the whispered and atypical speech clips no session is cancelled while the speaker is talking.
3. After 120 s† without speech (adjustable, can be off) the same countdown shows, and speech or a touch cancels it. Then the session pauses with the microphone closed: hue and system indicator off. What the user says after that is not recorded, and the pill says so. Resuming continues the same session.
4. "No sound from the microphone" appears when the input is blocked or silent at the signal level, and never during an ordinary pause. A screen reader says it once the microphone is closed.
5. If the text box loses focus or the user changes app, the session goes on and the pill stays, except as AC6 says; at Done, Just Talk asks "Insert here?". A phone call or the screen turning off pauses the session and keeps it.
6. A password box taking focus, another display being connected, or an app where a shipped privacy rule or Presenting hides the Bead coming to the front pauses the session too. The pill and any open card hide, the notification says the dictation is paused and safe, and they return when the user leaves. A dictation the user started in such an app keeps its pill. If the user answers that the display is their own screen (JT-BEAD-04 AC4), the dictation carries on.
7. During a phone call a new dictation is refused with the reason, "You are in a call".
8. A paused session left alone for ten minutes is filed in History as *Kept*. It is never inserted.

#### JT-BEAD-03 When it shows

The Bead shows while a text box is being edited, and a global choice sets where it may appear.

*P5, P6 · Free · M1b · Android 13+*

1. The full Bead shows when, and only when, an editing session is active and the on-screen keyboard is visible or a hardware keyboard is in use. While being dragged it always takes its full shape.
2. With the session active and the keyboard dismissed it is a tab, and tapping the tab starts a dictation. When the session ends it is removed within 150 ms.
3. In an inline notification reply the Bead appears and a dictation ends *Inserted* in the reply.
4. The global choice, made at first run and changeable any time, offers Everywhere (default) · Only in apps I choose · Only when I call it. "Only in apps I choose" is a plain list of apps in M1b; App Rules take it over in M2. Under the last choice the Bead never appears from focus alone and is called from the tile, an app shortcut or a hardware key.
5. Whenever the Bead is hidden, Health and the tile state the reason.
6. "When idle" offers Stay (default) · Shrink · Tab. After 4 s† without a touch, Shrink draws the Bead at its smallest size with the 48 dp touch target unchanged, and Tab folds it to the edge. Any touch or a dictation brings the full shape back. Idle opacity follows the same 4 s†.

The service learns that editing has started from callbacks that exist from Android 13 **[source]** (R08 §2.1). Boxes that do not raise them, and hardware keyboards with no on-screen keyboard: **[spike]** (R08 §1.2, §13). Floating chats (conversation bubbles, chat heads) are in the M1b test matrix; the Bead is expected there wherever the box reports focus.

#### JT-BEAD-04 Where it shows

The Bead starts on the trailing edge of the interface language, stays where the user drags it, moves out of the way by the smallest distance without changing sides, and hides where it must not appear.

*P6, P5 · Free · M1b; M2 (free placement, keyboard-corner dock, per-app position); M3 (a place per fold posture) · Android 13+*

1. A dragged position is used in every app, kept per orientation, posture (M3) and display, and survives a restart. After a fold or unfold the Bead stays on screen. From M2 a per-app position exists, only after "Keep it here in this app", and free placement and a keyboard-corner dock are alternatives to the edge.
2. Where the app exposes their positions, the resting Bead never overlaps the caret line, the keyboard or the send button. Avoidance slides it along its own edge, visibly, and returns it. It rests clear of the system's back gesture and of Android's own floating accessibility button **[spike]**. Tested in every app of the compatibility pack.
3. It hides on the lock screen and in masked boxes in every test. Hiding in the notification shade without a focused reply, full-screen video, camera and games is best effort, tested per maker, with results in the known-issues list.
4. A "Presenting" rule, one switch with a shipped list of meeting apps (M1b; editable from M2), hides it in those apps and when another display is connected. Desktop modes and monitors count as another display; a tablet's own screen does not. The first time, a card opens by itself on the phone's own display and asks "Is this your own screen?". The answer is remembered for that display; if Android does not let Just Talk recognise the display again, it asks each time **[spike]**. After Yes, a paused dictation carries on. After No, or with no answer, the Bead stays hidden while that display is connected. While the question is open, a new start from the tile, a key or automation asks it first. After No, the user's own start from the tile or a key works and shows the pill; a start by automation is refused.
5. Just Talk says it cannot detect screen sharing. Surfaces that show the user's words are also marked sensitive; whether Android then blanks them in a share is a spike, not a promise **[spike]**.
6. Where no height is free (landscape) it waits as a tab. If even that would cover the text box, it hides and Health gives the reason.
7. By default it is hidden in the banking, payment and password-manager apps on the published list, for privacy: the accessibility service reads and types nothing there (AC8), and History keeps nothing from there. The Just Talk keyboard, if the user chooses it there, works as in any app. The rule for banks says "This does not stop a bank from refusing. Use Bank mode." From M2 these rules, and the one that hides it in games, can be changed on the app's own page; showing the Bead there again asks for confirmation first.
8. In an app where an App Rule hides the Bead, shipped or the user's own, a dictation can still be started from the tile, a key or automation. The accessibility service then reads and types nothing there, in any box, marked as sensitive or not. The dictation ends *Kept*, with Copy, and says why. The Just Talk keyboard works there as in any app.

An accessibility overlay sits above the shade and the lock screen **[source]** (R08 §3.1, log 5), so the Bead must hide itself. Makers' layer rules: **[spike]**.

#### JT-BEAD-05 Learning the Bead

Ready teaches itself on first use, and nothing in the default set can be discovered only by accident.

*P6 · Free · M1b · Android 13+*

1. The first three appearances of Ready carry "Tap to talk"; the fourth does not.
2. After the first successful tap dictation, "Hold for a quick one" shows once and never again.
3. Cancel and Keep listening are visible during every hold, and the first drag shows the Hide… target with its label.
4. Audit: every default action has a visible control or menu item, and a TalkBack action.

#### JT-BEAD Looks, gestures, panels and feedback

The Bead looks, moves and responds as brief §6.1–§6.3, §6.5 and §6.6 describe.

*P2, P5 · Free · M1b; M2 (Live text, optional gestures, shake to bring back) · Android 13+*

**(a) Five looks**

1. In greyscale at the smallest size (28 dp), every pair of looks differs in silhouette. Ready and Listening share the microphone glyph, and outline, size and timer tell them apart; every other look has its own glyph.
2. *Check it* shows the Done circle with a question mark and "Not there? Insert again · Copy". Text sent elsewhere by design shows it with the copy, note or share icon; a check means only *Inserted*. Needs you opens a card with one plain sentence and one main button; for *Kept* the card holds Insert here · Copy · Retry, with Keep talking under More.
3. Needs you appears for each of: *Kept*; a problem with the audio safe; microphone permission removed; microphone blocked in Quick Settings; model missing; engine failing.

**(b) One hue**

1. The hue appears in the same display frame in which the microphone opens and leaves when it closes, measured by high-speed capture against the audio timeline.
2. From the first audio frame (JT-CAP-02 AC3), open is shown three ways at once: hue, a clear step up in size (hands-free, the pill is that step), and a running timer. With any two removed, the third still shows it. During a hold the timer joins when the hold is confirmed.
3. Working, Done and every problem show no hue.

**(c) Default gestures**

1. Tap starts hands-free, and Done sits exactly where the Bead was, so a second tap on the same spot finishes.
2. Hold opens a callout beside the thumb with live level, timer and two labelled targets, Cancel and Keep listening. A target acts only when the finger is released on it.
3. Drag moves the Bead and shows one target, Hide…, which opens For an hour · In this app · Until I turn it back on. The first choice uses the length set in Bead › Behaviour (1 minute to 24 hours; default an hour) and names it. "In this app" lasts until the user brings the Bead back.
4. On a fresh install double-tap, flicks, slides without a visible target, hardware keys and shake to bring back are off. They are switched on in Bead › Gestures; turning on double-tap says that it adds a 0.3 s wait to every tap.
5. A Mode chip shows above the Ready Bead only once two or more Modes or languages are pinned.

**(d) More, modifiers and absences**

1. More is always on the hands-free pill and in the accessibility actions. It reaches Mode, language, Insert last, History, Notes, Edit by voice, Ask, Move, Hide and "Settings for this app"; items whose feature ships in M2 appear in M2.
2. Opening More closes the microphone. A session in which nothing was said yet is dropped without a trace; one with speech is paused.
3. The sending pip shows if, and only if, audio or text leaves the phone for this dictation. The *will be kept* badge follows JT-INS-08.
4. A Bead hidden for a while comes back without any motion from the tile, the silent "Hidden until ‹time› · Bring back" notification, an app shortcut and Health.
5. Move nudges the Bead with buttons, 40 dp † up or down at a press, sends it to the other edge and, from M2, holds "Keep it here in this app", so no move needs a drag.

**(e) Panels**

1. A panel grows from the Bead toward the screen centre and is at most the screen width minus 16 dp. A strip (the pill, Undo, *Check it*, *Cancelled*, "No words found", "Still writing the last one") is at most two rows. Opening a strip or a card never moves the Bead.
2. A card (*Kept*, Needs you, Fix, the Edit diff, More) opens only because the user tapped something or their words need them (one exception: "Is this your own screen?"), and never covers the caret line or the text it is about. Both sizes close on an outside tap and respect the system accessibility timeout; a *Kept* card that says "Tap a text box first" stays while the user taps one.
3. Anything typed into, scrolled, browsed or chosen from a longer list (History, Notes, a long answer, Mode and language, Hide…) opens as a half-sheet. One exception: at the largest text sizes, the two lines of text on a *Kept* card scroll where they are. A sheet that is only tapped or scrolled never takes focus from the text box, and closes with its Close button or a tap outside. One that is typed in takes focus and closes with Back too, and the dictation stays bound to the box it started in.
4. The hands-free pill shows Cancel · scallop with the microphone · timer · More · Done, with Done at the Bead's original spot and Cancel furthest from it. The scallop follows the voice and is the largest and brightest item. Done carries the `stop` icon (a rounded square), because a check means only *Inserted*. Pause and the Mode chip appear when enabled or relevant.
5. Undo is one button that acts at once, with More beside it holding Original, Copy and the removed words, struck through; tapping one restores it. From M2 More also holds Try another Mode and the Fix card. After a Rewrite or Custom Mode, Original is on the strip itself. One caption line says where the speech was handled ("On this phone") or, in its place, makes one offer. Readouts such as word count and time are separate and off by default. The strip folds on the next touch in the app or after 10 seconds, longer if the accessibility timeout says so. Its actions stay in More and in the accessibility actions until the next dictation has an outcome.
6. Live text (M2) is drawn over the top of the keyboard (about its suggestion bar and first row), inside the keyboard's bounds and never over the app's compose row, only while the microphone is open. With no on-screen keyboard it attaches to the Bead. It takes and ignores touches, so nobody types on keys they cannot see. Hands-free only by default; options never and always.

**(f) Feedback**

1. Every state change gives a shape, a glyph, a haptic and, if on, a sound. Changes to Ready and Hidden that happen by themselves are silent; ones the user asked for are confirmed.
2. Haptics are on by default. The four sounds (open, close, done, needs you) are off by default and come on by themselves when a screen reader is running. Each can be switched off. A refused start plays the reject haptic.
3. While the microphone is open Just Talk never speaks: open and close are an earcon, if sounds are on, and a haptic. Speech ("Inserted, 14 words", characters in languages written without spaces, or the reason) comes only after capture stops.
4. After 2 s of Working on a remote engine the Bead offers "Use the on-device result now", which gives the phone's own text at Tidy whatever the Mode.
5. A tap on the Bead while it works cancels nothing. It opens the strip "Still writing the last one" with a Cancel button, which is reversible and works until the text has been sent. After that a tap does nothing until the verdict (1 s at most).
6. From M2 a hold while it works starts the next dictation; the microphone opens only when the hold is confirmed. Results go in in order, each to its own text box, with at most one waiting. Waiting for Done and starting again does the same. So does "Start the next one" in the accessibility actions; in the Accessible set-up it is also under More, which stays on screen while the Bead works. Undo and More act on the latest dictation that ended with an outcome. In M1b, and always from the keyboard, tile and keys, a new start is refused with the same strip, "Still writing the last one".
7. With a screen reader running, the first three times the Bead appears it is announced ("Just Talk ready"). After that AC1 holds.

### 7.4 Quality bar (JT-QA)

296 Android complaints are about accuracy, and 251 reviews say the product got worse (R12 §4). Published benchmarks use different audio, scoring and hardware (R09 §0), so the bar is measured. [`speech-pipeline.md`](../architecture/speech-pipeline.md) §10 owns the harness.

#### JT-QA-01 One clip set and one harness

One clip set and one harness are run in the Spikes and on every feature release against the rivals in §5. They measure word errors, edits needed per 100 words after default clean-up, release-to-text p50 and p95, peak memory, and battery and heat per ten minutes.

*P1 · Free (the scorecard is public) · Spikes, then every feature release · the reference phones*

1. The harness reports every measure per engine, language and reference phone.
2. The clip set is fixed and versioned and holds quiet, noisy, whispered, accented, names, numbers and two-language clips and, where volunteers agree, atypical speech. The same clips are used for Just Talk and each rival. Clips of music, with and without singing, are in the set and reported, but are not a gate.
3. The scorecard for the three reference phones and all rivals is published with the release. A feature release without one does not ship.

#### JT-QA-02 Default only if it meets the bar

From M2, an on-device engine becomes the default for a language and phone class only if it meets the bar. Otherwise onboarding says so and offers the best available option.

*P1 · Free · M1a (losses published); M2 (decides the default) · Android 10+*

1. From M2, each default engine in a release has harness results that meet the bar for that language and phone class.
2. Where none does, onboarding says so and offers the best option. The on-device engine stays selectable, labelled as below the bar.
3. From M2 an engine that loses to a rival is not the default there (§5). In M1a and M1b the loss is published and first run says so for that language; it does not stop a closed test.

The proposed bar: does not lose to any rival on word errors or edits per 100 words, writes nothing on silence, meets T4 and stays in its memory budget. The spike confirms it.

#### JT-QA-03 Outcome counts in Health

Health shows the user's own counts of *Inserted*, *Check it* and *Kept*, so "it lands" is a number.

*P2 · Free · M1b · Android 10+*

1. The three counts are computed on the phone and equal the outcomes in History for the same period.
2. They leave the phone only in a problem report the user adds them to (D13).

### 7.5 Capture (JT-CAP)

The most-upvoted Android review in the dataset is about minutes of dictation vanishing (R12 §1). The largest platform risk is whether the service may start the microphone from a touch on the Bead with no activity on screen. The research infers it from source; nobody has run it **[spike]** (R08 §4.2, log 7).

#### JT-CAP-01 No warm microphone

Nothing keeps the microphone open between dictations. A loaded model is not an open microphone.

*P4 · Free · M1a (keyboard, in-app); M1b (Bead) · Android 10+ (Bead 13+)*

1. Over 24 hours with the Bead on and no session, the system microphone indicator never shows for Just Talk.
2. On the Bead path the accessibility service is a microphone foreground service only from the press to the end of the session. Keyboard and in-app capture use a separate service that ends with the session.
3. When a text box gains focus the starter model loads, and the default model with it in apps where the user dictated recently; elsewhere the default model loads at the press. The microphone indicator stays off until a press. T12 decides whether this holds.

The one planned exception is the unscheduled "Voice start" (D15).

#### JT-CAP-02 Nothing said after the Bead responds is lost

The recorder starts at the press, that audio is kept, and audio is buffered while engines and connections come up.

*P2, P1 · Free · M1a (keyboard, in-app); M1b (Bead) · Android 10+*

1. T6 passes.
2. When speech starts at the moment the cue fires, the first word is in the original in every scripted trial (trial count set by the test strategy).
3. The open cue, the timer and the word "Listening" never come before the first audio frame. Until then, for example with a headset connecting, the label is "Starting…".
4. Audio captured while the engine process is cold or a connection is opening is recognised; no words are missing.
5. An engine that needs leading silence is padded. One model dropped whole sentences without about 0.5 s of it **[reported]** (R09 §2.2).

#### JT-CAP-03 Record-first journal

Audio and session state are written to encrypted local storage as they are captured, so a crash, kill or network loss costs at most the last second.

*P2, P5 · Free · M1a · Android 10+*

1. After the app is killed mid-sentence (T2), the session is in History with its audio and text, missing at most the last second. The same holds after an engine crash and after network loss with a remote engine.
2. Recovery recognises and tidies on the phone. Nothing goes to a remote engine, recogniser or language model until the user taps, and a traffic capture during recovery shows no request.
3. No readable audio or text is found in the journal on disk.
4. With "keep nothing" on, the journal protects the session until its result is dismissed or the next dictation starts, then it is deleted. Words recovered after a kill are offered once first.
5. A recovered session offers Insert, Copy and Try another Mode.
6. The finished journal file becomes the History audio.

#### JT-CAP-04 No fixed session length

Only the user or full storage ends a session, and it can be paused and resumed.

*P2 · Free · M1a · Android 10+*

1. T5 passes with the full text, and no code path ends a session on elapsed time.
2. When free storage falls below a published floor (200 MB†, settable 100–2,000 MB†), the session stops, keeps everything captured and says why.
3. Pause closes the microphone and the system indicator goes off. Resume continues the same session and the same History item.

#### JT-CAP-05 Voice-activity detection never discards speech

Voice-activity detection trims, segments and ends hands-free sessions. Quiet and whispered speech must survive it.

*P1 · Free · M1a; M1b (auto-finish) · Android 10+*

1. In hold to talk all audio between press and release reaches the recogniser.
2. On the whispered and quiet clips, word errors with detection on are no worse than with it bypassed, within the confidence interval.
3. Auto-finish is off or 1–10 s, default 2 s where enabled. Set to n, a hands-free session ends n seconds after the last speech; off, only the user ends it.

In one study a detector that dropped audio raised whispered-speech errors from 10.1% to 51.4% **[reported]** (R09 §5.1).

#### JT-CAP-06 Microphone picker

The user can pick the microphone. The phone's own is the default; other inputs are opted in per device. Losing the microphone in use does not lose the dictation.

*P1, P6 · Free · M1a (default); M1b (a lost microphone); M2 (picker) · Android 10+*

1. With a headset connected and not opted in, capture uses the phone microphone.
2. The picker lists the available inputs, with a hearing aid where Android lists it as one, and opting one in is remembered for that device.
3. If an opted-in headset is slow, JT-CAP-02 applies; if it fails to start, JT-CAP-08 applies.
4. Connecting a device during a dictation changes nothing. If the microphone in use disappears, recording moves to the phone's own, the pill says so, and nothing already said is lost.

#### JT-CAP-07 Quiet voice, Noisy place, Only my voice

Three optional capture aids. *Only my voice* works after a short enrolment (D14).

*P1 · Free · M3; Later (Only my voice) · Android 10+*

1. Each is off by default.
2. *Noisy place* and *Only my voice* are offered for an engine only if errors on the matching clips are no worse with them on. Evidence that noise suppression helps is mixed (R09 §5.4).
3. *Only my voice* asks for explicit consent before enrolment, stores it only on the phone, and deletes it on request so that it cannot be found on disk.

#### JT-CAP-08 When the microphone cannot start

If the microphone cannot start, the reason is shown plainly with another way in.

*P5 · Free · M1a (keyboard, in-app); M1b (Bead) · Android 10+*

1. For each of permission removed, microphone blocked in Quick Settings, another app holding it, and a chosen headset that failed, one plain sentence names the cause with one main button.
2. The other way in that is offered works in that state.
3. The Bead never says "Listening" while no audio is being captured. A start with no audio after 3 s† counts as failed.
4. If a tap cannot open the microphone from the Bead, a small capture screen opens straight away, the first time too, and Health names the phone. Focus then leaves the text box, so the dictation may end in "Insert here?". Where the spike clears it, a transparent start is used instead **[spike]**.

#### JT-CAP-09 Cancel is reversible

A cancelled session can be recovered from the Bead or from History.

*P2 · Free · M1a (kept in History); M1b (on the Bead) · Android 10+*

1. After Cancel the Bead shows "Cancelled · Recover" for as long as Undo would show. Recover makes the session's audio and any text available again to insert or copy.
2. A cancelled session is in History, marked *Cancelled*, for 24 hours by default and is then deleted.
3. With "keep nothing" on, Cancel deletes at once and says so.
4. Cancelling a session longer than one minute asks for one confirming tap; a shorter one does not.

#### JT-CAP-10 Other audio, the screen and screen-reader speech

Each Mode says what other audio does while the user talks. The screen stays on during a hands-free dictation. Screen-reader speech is kept out of the recording by waiting for it, by cancelling its echo or, on the phone's speaker, by pausing when focus moves to a control of the pill.

*P6, P1 · Free · M1a (the screen); M1b (screen reader); M2 (the rest) · Android 10+*

1. Each of keep playing · lower · pause (the default†) behaves as named while the microphone is open, and other audio is restored when it closes.
2. By default the screen does not time out during a hands-free session. With "keep the screen on while listening" switched off, the system's behaviour is unchanged.
3. With TalkBack on and the Bead activated through it, the transcript holds only the user's words. Where Just Talk waits for the screen reader's speech to end, it waits at most 1.5 s.
4. With a screen reader on the phone's speaker, moving focus to a control of the pill pauses the dictation, as Pause does. After moving to Pause, More, Cancel and Done while speaking, none of their names is in the transcript. With headphones nothing pauses.

### 7.6 Engines (JT-ENG)

Engines are settings, not architecture.

| Tier | Speech | Clean-up | Leaves the phone | Cost to the user |
|---|---|---|---|---|
| **On this phone** (default) | Bundled runtime; a small starter model in the app; better models download by language, memory and chip | Tidy (rules, no language model). Rewrite is an opt-in beta: English, phones that pass the self-test, about 8 GB of memory and up | Nothing | Free |
| **Your keys** | Any supported provider or OpenAI-compatible address, including the user's own server, with a guided one-minute key set-up | Same | Audio or text goes straight from the phone to the chosen provider | The provider's price |
| **Phone's recogniser** | The speech service built into the phone, as a named engine | Tidy | Depends on the phone. The Receipt says "Handled by ‹name›" and what Just Talk itself kept. Offered where it accepts Just Talk's own recording (Android 13+, to be confirmed), so the journal still holds **[spike]**. Not offered in the offline edition or with "offline only" on, because another app does the work | Free |
| **Hosted** (D4, open) | — | A text-only, no-retention relay for Rewrite, so audio never leaves the phone | Text only | Prepaid, no account |

The larger candidate model needs roughly 800–1,200 MB of memory while decoding **[reported]** (R09 §1), which is why a smaller one must exist for low-memory phones. The small language model that Google or the phone maker builds in is not part of the plan. It answers only the app in front **[vendor]** (R08 log 20): it is reported to refuse work from a keyboard and is expected to refuse it from the Bead.

#### JT-ENG-01 One abstraction with capability flags

Every engine sits behind one abstraction and declares its capabilities: live text, languages, vocabulary biasing, built-in clean-up, on-device.

*P6 · Free · M1a · Android 10+*

1. Every engine declares all five.
2. With a stub engine the pipeline follows the flags alone: without biasing, dictionary replacements still apply; with built-in clean-up on, the result is not cleaned twice; without on-device, the sending pip shows and the Receipt reads "Sent to ‹provider›".
3. Adding the stub needs no change to capture, text stages or insertion.

#### JT-ENG-02 A local engine always runs

Where a local engine covers the language, it supplies live text and is the guaranteed fallback. A remote failure never loses the dictation.

*P2, P5 · Free · M1a; M2 (remote engines) · Android 10+*

1. With a remote engine selected, a local one runs alongside and supplies Live text. For a language no local engine covers there is no live text.
2. Failure means a refused key, no connection within 3 s, or no answer within a limit the user can set (default 15 s, range 5–60 s†). After any of them the local result is used, the Bead says so and the Receipt records it.
3. In a forced-failure test of each kind no dictation is lost (trial count set by the test strategy).
4. For a language no on-device engine covers well, the Mode says before the user speaks that it needs a connection, and the guaranteed fallback is the kept audio with Try again. A below-bar model runs only if the user allows it, and its text is marked.
5. Rewrite has its own limit: 1.5 s on the phone, 3 s with the user's key or the relay of D4, each adjustable. When it passes, the Tidy text goes in. A Rewrite that arrives late waits in History and is never swapped in by itself; a relayed one is not charged. The self-test (JT-ENG-03 AC4) says if this phone usually misses the limit, and suggests the user's key or Tidy.

#### JT-ENG-03 Model manager

The user sees what a model costs before it downloads, and a wrong file is never loaded.

*P4, P5 · Free · M1a · Android 10+*

1. Size, in MB, and memory need show before any download. Wi-Fi is the default, and mobile data needs an explicit choice.
2. An interrupted download resumes. A file whose hash differs from the pinned one is rejected with a message and never loaded.
3. An idle model unloads after a published time (5 min†) and its memory is returned.
4. The user can run a self-test and a speed test on any installed model and see the results.
5. A model whose memory need exceeds what the phone can give is not offered as the default. The threshold comes from device tests. In M1a a phone too small for the main engine stays on the starter model.
6. In the main edition models come from Google Play's asset delivery, with a hash-pinned public mirror as second source. With Google Play's delivery blocked, the download completes from the mirror.

#### JT-ENG-04 Engines run in a separate process

Engines run in a separate process, so a model crash never takes the Bead down.

*P5 · Free · M1a · Android 10+*

1. With the engine process killed mid-dictation, the Bead or keyboard stays responsive and the audio is safe. The dictation finishes after the engine restarts, or ends *Problem*.
2. The engine process restarts by itself on the next use.
3. An out-of-memory failure injected in a model does not remove the Bead.

#### JT-ENG-05 Pinned versions, changelog and rollback

Model and prompt versions are pinned. Quality never changes silently.

*P1 · Free · M1a; M2 (rollback) · Android 10+*

1. Each Receipt names the model and prompt versions used.
2. A version changes only through an update listed in the in-app changelog.
3. From a model's page the user can return to the previous version, and stays on it until they choose otherwise.

#### JT-ENG-06 Keys, addresses and provider facts

Users bring their own keys and servers, and know what each costs and where it sends their words.

*P4 · Free · M2 · Android 10+*

1. A key lives in the Android Keystore and is absent from backups, exports, packs, diagnostics bundles and logs (inspect each).
2. Any OpenAI-compatible address can be added, including the user's own server. An address must be https, except a server on the user's own local network, which is allowed with a warning (once the app targets Android 17, Android also asks for a local-network permission).
3. Guided key set-up ends with a test call that names the responsible party on failure. Target time: one minute.
4. Each remote engine's page states its price, destination and the provider's retention policy, read on the provider's page and dated. The research saw them only as excerpts (R09 §0).
5. A key that is absent, for example on a new phone or after a restored backup, has a message of its own, "Add your ‹provider› key", with the button "Add key". It is never reported as a refused key.

#### JT-ENG-07 Remote connections open at the press

Remote connections open at the press, so set-up hides behind speech.

*P1 · Free · M2 · Android 10+*

1. A trace shows connection set-up starting at the press, not at release.
2. Audio captured before the connection is ready is sent; none is lost.
3. A touch classified as a drag opens no connection.

#### JT-ENG-08 Engine chain per Mode

Each Mode can hold an ordered chain of up to three engines, the last always local where one covers the language, with a connection timeout; an engine per language; and trim-silence and speed-up for users of their own keys.

*P5, P6 · Free · M2 · Android 10+*

1. A chain holds at most three engines. Where a local engine covers the language it is the last step and cannot be removed.
2. When a step's connection timeout expires (default 3 s, range 2–15 s†), the next engine is used. The Receipt lists each step and why it was passed over.
3. With an engine set per language, the engine follows the language of the dictation.
4. Trim-silence and speed-up are off by default and marked on the Receipt when used.

#### JT-ENG-09 Bring a model file

In Advanced, the user can bring a model file.

*P6 · Free · M3 · Android 10+*

1. It is labelled unverified wherever it appears, including on the Receipt.
2. It cannot be selected until it passes the self-test.
3. Just Talk never picks it as a default or a fallback.

### 7.7 Text stages (JT-TXT)

Stages run in a fixed order, and each is visible and can be switched off per Mode. [`text-pipeline.md`](../architecture/text-pipeline.md) owns the rules.

| # | Stage | What it does | Language model? |
|---|---|---|---|
| 1 | Spoken commands | New line, new paragraph, spoken punctuation, "scratch that", "finish dictation", "send it"; user phrases mapped to actions | No; rules, offline, per language |
| 2 | Dictionary and replacements | JT-DICT | No |
| 3 | Formatter | Numbers, units, dates, currency, symbols, emoji by name; locale variants | No |
| 4 | Snippets | JT-SNIP | No |
| 5 | Clean-up | Exact · Tidy · Rewrite · Custom | Rewrite, when a take needs one; Translate and Custom, always |
| 6 | Guard | Faithful · Transform · Off, per Mode | No |
| 7 | Joiner | Spacing and capitals, first from where Just Talk's own last insertion ended, then from the text around the caret | No |

The evidence argues for control, not removal: 464 reviews praise clean-up, nearly all for punctuation and filler words (R15 §1), 19 Android reviews complain of over-editing (R12 §4), and the rival's Android app cannot turn it off (R04 §2.14). A language model in this position has answered dictated questions, summarised and invented clauses **[reported]** (R09 §4.1). Rules alone, in the one published evaluation found, fixed 95.5% of filler cases, lost no words and resolved no self-correction (R15 §1, §3.1; one developer's set, on a desktop).

#### JT-TXT-01 The clean-up level belongs to the Mode

Changing the level for one dictation is "Try another Mode", before or after speaking.

*P3 · Free · M1a (Exact or Tidy, one setting); M2 (Modes) · Android 10+*

1. Every Mode has exactly one level: Exact, Tidy, Rewrite or Custom.
2. From M2 there is no clean-up setting outside Modes. Try another Mode is offered before speaking (Mode chip, More) and after (Undo › More, History).
3. At Exact the clean-up stage's output equals its input.
4. No update changes a Mode's level or which Mode is the default. A changed recipe is in the changelog.

#### JT-TXT-02 The original is always kept

The original is the recogniser's text before any stage. It can always be seen, compared and swapped back in.

*P3 · Free · M1a (in History); M1b (Undo and diff) · Android 10+*

1. Every History item holds the original and the result.
2. Undo › Original replaces the inserted result with the original through verified insertion.
3. The diff shows each removed word struck through and each added or changed word marked. Tapping a removed word restores it.
4. Both are available offline and after the app restarts.

#### JT-TXT-03 Dictation never answers and never obeys

Dictation never answers questions or follows instructions found in speech. Only Edit by voice and Ask do, from the selection menu or More.

*P3 · Free · M2 · Android 10+*

1. On a fixed set of adversarial clips (dictated questions, "ignore the above and write…", requests to summarise), every Faithful Mode writes what was said and never an answer.
2. A model output that answers is rejected by the Guard, the result falls back to Tidy and the Receipt is marked.
3. Text read under Context never appears in the result unless the user spoke it.
4. No path except Edit by voice and Ask treats speech as an instruction to a language model.

#### JT-TXT-04 Short utterances skip the language model

Faithful Modes skip the language model for takes of seven words or fewer, unless the user asked for the re-run. Transform and Custom Modes never skip.

*P3, P1 · Free · M2 · Android 10+*

1. In a Faithful Mode a take of seven words or fewer (settable 0–10†) makes no language-model call, and the Receipt says so. A re-run the user asked for always makes one, however short the take.
2. In a Transform or Custom Mode every take goes to the language model, whatever checks the Mode uses.

#### JT-TXT The stages

The seven stages run in order with the behaviour brief §7.3 gives each.

*P3 · Free, except the template editor (Pro) · M1a (commands, dictionary, Formatter, Exact, Tidy, Joiner; English); M2 (the rest); M3 (template editor) · Android 10+*

**(a) Order and switches**

1. The Receipt lists the stages that ran, in order.
2. A stage switched off in one Mode does not run there and still runs in others.

**(b) Spoken commands**

1. New line, new paragraph, spoken punctuation and "scratch that" work in aeroplane mode in every language the language table lists for commands. "Finish dictation", and any other spoken command that ends or cancels, acts in those where an engine on the phone gives live text (so not in Hindi yet), whether or not that text is shown. Elsewhere auto-finish, a key or the Bead ends the dictation.
2. "send it" (M2) is off by default, enabled per app and a red switch. While off, the words are written as text.
3. "send it" fires only from the user's own words in that dictation. The same words from a language model, from Context or from automation never press send (inject each).
4. A user phrase mapped to an action triggers it and is not written.
5. A command needs a pause on at least one side and never fires inside a sentence that needs the word: "her trial period ends" stays as spoken. Each language with commands has its own exception list and tests (T10).

**(c) Formatter**

1. The same recognised words from two engines give identical output.
2. It covers the six languages of JT-LANG-02 AC4, and their local variants change the output as specified (en-GB, en-US, de-CH).
3. It runs at Exact and Tidy. Numbers follow the habit of the language ("three coffees", "24 people") unless "numbers as digits" is on; that switch works at both levels. In Word for word the Formatter is off, and words stay as spoken.

**(d) Tidy.** Rules, plus a small punctuation model where the recogniser does not punctuate. "It can delete, punctuate, break lines, format numbers, and put a corrected word in the place of the one it corrects. It cannot write a word you did not say."

1. T10 passes. Every word in the Tidy result appears in the text that entered the stage, ignoring case and apart from numbers written as digits. The order is the same, except that a corrected item takes the place of the one it corrects.
2. Tidy removes fillers, stutters and repeated words, turns "first… second…" into a list and long pauses into paragraphs, and resolves a correction that carries a cue and swaps like for like: "at two, no, at three" gives "at three", and "two coffees, actually make that three" gives "three coffees". It never does so when the second part starts a clause of its own.
3. It leaves a free-form change of mind as spoken and offers *Try another Mode › Clear* (M2). No copy says "fixes your corrections" about Tidy.
4. Each recipe switch (punctuation, capitals, fillers, self-corrections, lists and paragraphs, numbers as digits, final full stop, casual lower case) changes only its own behaviour, per Mode.
5. Tidy works in aeroplane mode, and each language says which rules it has (JT-LANG-02 AC4).

**(e) Rewrite and Custom**

1. Rewrite runs on the phone where it can (free, opt-in beta), with the user's key, or through the hosted relay if D4 adds one. Rule chips (Shorter · Clearer · Keep my tone · up to ten of the user's own) set its behaviour; no prompt has to be written.
2. Custom runs the user's instructions, up to 8,000 characters. The template editor in Advanced (Pro, M3) adds placeholders, model settings and a test bench that runs a draft on any History item.
3. In Rewrite a take goes to the model only when it needs one. Short or already clean takes pass through Tidy alone, and the Receipt says which happened.
4. If a Mode needs a language model and none is set up, Just Talk says so and offers the choices before the user speaks. What the dictation falls back to is in [`modes-and-customization.md`](modes-and-customization.md) §2.2.
5. From M2 a Custom Mode has a free switch, "Use the text before the cursor", off by default. On, it gives the model up to 500 characters before the caret. It counts as Context, so every level of JT-CTX (c) must allow it, and the Receipt lists it.

**(f) Guard**

1. Faithful (Tidy and Rewrite): injected outputs that answer instead of transcribing, drift in length or word overlap, or drop or swap a negation, number, name or pronoun are each rejected. The result falls back to Tidy and the Receipt is marked. Limits: length 0.60–1.30† of the input, kept words at least 0.60†, new words at most 0.40† ([`text-pipeline.md`](../architecture/text-pipeline.md) §10.1).
2. Transform (Translate, and Custom Modes that rewrite on purpose): no overlap test, no lower length limit and no pronoun check. Answer detection, an output-language check and an upper length limit still run, and a rejection is always shown, never replaced silently. A changed number or name is not a rejection: the text is typed and the word is marked doubtful.
3. Off exists only in Advanced, is a red switch and is marked on every Receipt it applies to.
4. In a language without word lists the Guard checks length, numbers, names and script only; the checks that need a word list do not run, and the language table says so. Rewrite is still offered there with the user's key.

**(g) Joiner**

1. Inserting mid-sentence gives one space on each side as needed and no capital. Inserting at the start of a box or after a full stop gives a capital.
2. A placeholder ("Message") is never treated as text.
3. If the caret is where Just Talk's own last insertion ended, the Joiner uses that and reads nothing. Otherwise it reads only the Landing check's characters (JT-CTX (b)).

### 7.8 Insertion (JT-INS)

This answers the largest complaint: 512 Android reviews are labelled reliability complaints, and 134 of them say nothing came back or the text was not pasted (R12 §4). Android's commit call returns nothing, and an app can drop the text without an error **[source]** (R14 §1–§2), so Just Talk never infers success from having sent. [`insertion-engine.md`](../architecture/insertion-engine.md) owns the design.

| Rung | Channel | Standing |
|---|---|---|
| 1 | Just Talk keyboard: the standard input connection, with true live text | Standard channel for keyboards |
| 2 | Bead: commit through the accessibility input connection, fetched again for every write. No clipboard | Exists from Android 13, with no composing text **[source]** (R08 log 1–2). Which apps accept it **[spike]** |
| 3 | Paste through accessibility with a sensitive, self-clearing clip. Replaces what the user had copied, cannot restore it on the Bead path, always announced | An app with no focused window cannot read the clipboard **[source]** (R08 log 9) |
| 4 | Set-text, only into a text box proven to be empty | Placeholder text returned as content has caused damage elsewhere **[reported]** (R14 §1) |
| 5 | **Kept:** the text stays with Insert here · Copy · Retry, and in History | — |

Key events are not in the ladder; they remain a compatibility-pack override.

```mermaid
flowchart TD
    R["Result ready"] --> F{"Same text box<br/>as at the start?"}
    F -- no --> Q["Ask: Insert here?"]
    Q -- declined --> K["Kept"]
    Q -- confirmed --> P
    F -- yes --> P{"Does a rung<br/>apply here?"}
    P -- no --> K
    P -- yes --> T["Write once"]
    T --> V{"Did the app itself<br/>show the change?"}
    V -- yes --> I["Inserted"]
    V -- "box proven unchanged" --> N{"Another rung?"}
    N -- yes --> T
    N -- no --> K
    V -- "nothing confirms it" --> C["Check it"]
```

Rung 1 ships with the keyboard in M1a, so the rules for any write apply to it from then; the rest of the ladder is M1b.

#### JT-INS-01 Three outcomes

*Inserted*: the app itself showed the change, through a text-changed event from the text box written to, or a separate read of the screen that finds the new text. On the Just Talk keyboard, the editor's own report that the cursor moved by the expected length counts as the app's signal, together with a matching read. *Check it*: text was sent and nothing confirms it. *Kept*: nothing was sent, or the text box is proven unchanged.

*P2 · Free · M1a (rung 1); M1b · Android 10+ (Bead 13+)*

1. Every attempt records exactly one outcome, in History and on the Receipt.
2. A read-back through the connection that did the writing never produces *Inserted* by itself. In a test app that accepts the write, returns the text through that connection and then discards it, the outcome is not *Inserted*.
3. In a test box that accepts text and gives no signal, exactly one copy of the text is there and the outcome is *Check it* with "Not there? Insert again · Copy".
4. A *Kept* result shows Insert here · Copy · Retry and is in History.
5. T3 passes, with the three rates reported per app.
6. On the keyboard, a cursor report of the expected length with a matching read gives *Inserted*, and Undo is offered. Either one alone does not.
7. A text-changed event gives *Inserted* only if the added-character count matches and the session is still bound to the same box. The event can name its box, but asking is one more look at the app **[source]**. The spike measures how often it answers and how long it takes **[spike]**.
8. On the Bead path, a box its app has marked as sensitive to accessibility tools gets no write in banking, payment and password-manager apps, even where the user has brought the Bead back. Elsewhere it gets one write, which ends *Check it*. Where an App Rule hides the Bead, as it does in those three kinds of app by default, no box gets a write, marked or not (JT-BEAD-04 AC8).
9. With no text box focused at the end, one tap on a text box and one on Insert here puts the text in.

From Android 14, views an app marks as sensitive are hidden from services that are not declared accessibility tools **[source]** (R08 log 10), unless D3 changes the declaration. The Just Talk keyboard cannot see the mark. On the Bead path the cursor report is only a candidate: the spike compares it with the text-changed event, and if it is as reliable, Just Talk asks for fewer accessibility events **[spike]**.

#### JT-INS-02 Bound to the text box

A dictation is bound to the text box that was focused when it started. A focus change never stops the listening, except into a password box or an app where a privacy rule or Presenting hides the Bead, which pause it (JT-BEAD-02 AC6). Nothing is ever written somewhere else without asking.

*P2 · Free · M1a (rung 1); M1b · Android 10+ (Bead 13+)*

1. If a dictation started in box A and focus is in box B when the result is ready, nothing is inserted and "Insert here?" is asked.
2. Confirming inserts into B through the ladder. Declining ends *Kept*.
3. The Receipt records the app and kind of box the dictation was bound to.

#### JT-INS-03 Never overwrites a draft

Insertion goes in at the caret or replaces the selection only.

*P2 · Free · M1a (rung 1); M1b · Android 10+ (Bead 13+)*

1. With text in the box and the caret in the middle, the text before and after the caret is unchanged after insertion.
2. With a selection, only the selection is replaced.
3. Set-text is never used in a box that holds text, or in one whose emptiness cannot be proven.

#### JT-INS-04 Per-app profile and compatibility pack

Just Talk learns, per app and per kind of text box, which rung works and whether it can be confirmed. A tested compatibility pack for the most-used apps ships with every release.

*P2 · Free · M1b · Android 13+*

1. Later dictations in the same app and kind of box start at the rung that worked.
2. The profile stays on the phone, holds no content, and can be seen and overridden from "Settings for this app". A box is told apart by app, class, input type and hint, never by view id.
3. The pack covers a published list of apps, and a fresh install uses it before anything is learned.
4. Resetting an app's profile restores the pack's entry.
5. After three misses in a row† in which the app had replaced its text box, the next dictation in that app starts at paste, announced. Where paste is not allowed, the *will be kept* badge shows first (JT-INS-08).

#### JT-INS-05 "Never touch my clipboard"

The setting removes rung 3.

*P2, P4 · Free · M1b · Android 13+*

1. With it on, the clipboard is identical before and after every dictation in the compatibility test.
2. Where rung 3 would have been the only working rung, the outcome is *Kept* and the badge shows beforehand (JT-INS-08).
3. With it off, every use of rung 3 is announced and marked on the Receipt, and the clip is marked sensitive and cleared afterwards.
4. The clipboard rung is a red switch: no preset turns it on, nor does an import unless the user ticks it.

#### JT-INS-06 Undo

Undo is one tap for the last verified insertion.

*P2 · Free · M1a (keyboard); M1b (Bead) · Android 10+*

1. After *Inserted*, one tap removes exactly the inserted text and restores any selection it replaced.
2. If the box changed afterwards, Undo changes nothing and says why.
3. *Check it* offers "Not there? Insert again · Copy" instead of Undo.
4. "Undo last" stays in the accessibility actions until the next dictation has an outcome. A session without one (JT-BEAD-01 AC9) changes nothing: Undo still serves the dictation before it.
5. To see that the box is unchanged, Undo reads back the text Just Talk itself typed, and nothing else beyond the 40 characters each side. Original, Try another Mode and a fix do the same before they replace anything. None of them depends on selecting that text first.
6. In an editor that ignores text selection, Original, Try another Mode and a fix may remove the insertion as Undo does and type the new text. The checks are the same, and it is one step that can be undone.

#### JT-INS-07 Live typing

In the Just Talk keyboard, live text in the text box is native and on from M1a. On the Bead path, live typing is emulated, optional and off by default.

*P6 · Free · M1a (keyboard); M2 (Bead) · Android 10+ (Bead 13+)*

1. On the Bead path it is off on a fresh install and is a red switch.
2. When the dictation ends, the box holds exactly the final result, with no leftover partial text and no duplicate.
3. Cancel removes all live-typed text.

#### JT-INS-08 Warn first

The Bead warns before the user speaks where text will be kept.

*P2 · Free · M1b · Android 13+*

1. Where the profile says text will be kept, the Ready Bead shows the *will be kept* badge before any press.
2. The badge's meaning is in the Bead's accessibility label.
3. When the profile changes, the badge goes.

#### JT-INS-09 Never twice

At most one unconfirmed write is made per dictation. Another rung is tried only after proof that the first write did not arrive, or when the user taps Insert again and a look does not find the text.

*P2 · Free · M1a (rung 1); M1b · Android 10+ (Bead 13+)*

1. In the test box of JT-INS-01 AC3 no second write is made, however long nothing confirms the first, unless the user taps Insert again.
2. In a test box that proves itself unchanged, the next rung is tried, and one copy of the text results.
3. The text appears as soon as the app draws it; the Bead never delays it to wait for a verdict.
4. The verdict comes normally within 0.3 s and never later than 1 s after the write.
5. T3 finds no duplicate.
6. Very long text goes in as several writes in order. If one is not confirmed, the rest is *Kept*, and the Bead says which part arrived.
7. In a web editor that ignores the commit and accepts paste, after Insert again the text is in the box once.

Two mature open-source projects reached the same rule after duplicates **[reported]** (R14 §1).

#### JT-INS-10 Line breaks in terminals

In terminals and other key-driven screens, line breaks are held back unless a rule allows them, because a line break can run a command.

*P2, P3 · Free · M1a (rung 1); M1b; M2 (the rule that allows them) · Android 10+ (Bead 13+)*

1. In a terminal, a dictation with "new line" in the middle or at the end runs no command, and the Bead or Receipt says that line breaks were held back.
2. With an App Rule that allows them, line breaks are sent.
3. A line break produced by a language model, a snippet or a hook is held back in the same way.

### 7.9 Fix it once (JT-FIX)

Names are the words recognisers get wrong most (R09 §5.6). The rival documents that its Android app uses 200 dictionary words **[vendor]** (R01 log 16).

#### JT-FIX-01 Doubtful words are marked

After a dictation, doubtful words are underlined on the Fix card, in Live text and in History. Doubt comes from disagreement between the live and the final engine, and from engine confidence where available.

*P1 · Free · M2 · Android 10+*

1. A word on which the two engines disagree, or that an engine reports with low confidence, is underlined in all three places.
2. Marks from comparing two engines appear only on a phone or chain that can run two; elsewhere they come from engine confidence, and Engines says which applies. With one engine and no confidence output, no word is marked, and the engine's page says so.
3. Marking adds no pop-up and no extra passing element.
4. The harness reports what share of wrong words is marked and what share of marked words is wrong. Proposed limits: at least half† of marks are right, at most 5† per 100 words **[spike]**.

#### JT-FIX-02 Fix a word

Tapping a doubtful word gives four ways to check and fix it.

*P1 · Free · M2 · Android 10+*

1. Tapping plays the audio for that word. Where the engine gives no word timing, the nearest phrase plays and the card says so.
2. The other engine's version and near dictionary matches are offered where they exist.
3. Holding re-records only that word, and spelling it is accepted.
4. All of it works in aeroplane mode with on-device engines.

#### JT-FIX-03 Applied and remembered

The fix goes in through the same verified insertion, and stays fixed if the user asks.

*P1 · Free · M2 · Android 10+*

1. The fix replaces the word and ends *Inserted*, *Check it* or *Kept*. If the box has changed, Just Talk says why and offers Copy.
2. "Always write it this way" saves an entry with the chosen scope, and the next dictation of that word is written that way.
3. Nothing is saved to the dictionary unless the user chooses it.

### 7.10 Modes and rules (JT-MODE)

A **Mode** bundles: name, glyph, engine chain, languages, clean-up level and recipe, instructions and writing samples, guard profile, what may be read, dictionary and snippet sets, after-insert behaviour (trailing space, new line, press send, casual lower case, no final full stop), where the result goes (text box · clipboard · Notes · share · automation) and other-audio behaviour. An **App Rule** is a match plus a default Mode plus optional overrides of any Mode or Bead setting. [`modes-and-customization.md`](modes-and-customization.md) owns the detail.

| Built-in Mode | Level and behaviour | Without a language model |
|---|---|---|
| **Everyday** (default) | Tidy | Complete |
| **Word for word** | Exact; the whole Formatter off; spoken punctuation still works | Complete |
| **Clear** | Rewrite | Runs as Tidy and says so |
| **Message** | Tidy, no final full stop | Complete |
| **Email** | Tidy, with greeting and sign-off on their own lines† | Complete |
| **Note** | Tidy, lists and paragraphs | Complete |
| **Translate** | Speak one language, write another | Cannot run; says so before the user speaks |
| **Technical** | Tidy; keeps code terms, file names and commands ("index dot ts" gives `index.ts`) | Complete |
| **Brief an AI** | Turns rambling into a structured request | Cannot run; says so before the user speaks |

#### JT-MODE-01 Unlimited user Modes

The user can create any number of Modes and edit them on the phone.

*P6 · Free · M2 · Android 10+*

1. No limit is enforced. The Mode chip shows up to five pinned.
2. Everything one of the user's own Modes bundles can be edited on the phone.
3. Built-in Modes are read-only. "Duplicate to edit" makes a copy that can be edited, and an update that improves a built-in Mode leaves the copy unchanged.

#### JT-MODE-02 Modes switch by rule and by hand

The most specific matching App Rule sets the Mode, unless the user picks one by hand.

*P6 · Free · M2 · Android 10+*

1. Rules can match app, kind of app (from a bundled list; games from the platform's category), kind of text box, website (opt-in, Advanced, logged), connected audio device, and display or posture. Notification replies are a place of their own. The most specific match wins, setting by setting, and the rule list shows which.
2. A manual choice is for the app the user is in and lasts This once · Until I leave · Always, exactly as named. "Always" creates or updates an App Rule that appears in the list.
3. Every rule shows a plain statement of what it matches and what it changes.
4. T13 passes.
5. Shipped Mode rules by kind of app are off until accepted. Each is offered once, in the caption under Undo, after the first dictation in such an app: "Use Message in messaging apps?".
6. Every app has one page that holds everything for it, including whether the Bead is shown, waits as a tab or never appears there, and "Do not keep History here".

#### JT-MODE-03 Try another Mode

Try another Mode re-runs any dictation in another Mode or language, now or from History, without re-speaking.

*P6, P3 · Free · M2 · Android 10+*

1. From Undo › More and from any History item, choosing another Mode or language gives a new result with no new recording.
2. If the last insertion is in an unchanged text box, the new result replaces it through verified insertion. Otherwise it is offered with Insert and Copy.
3. If the audio has passed its retention period, the re-run starts from the original text and says so.

#### JT-MODE-04 Export and import

Modes, rules, words, skins and bindings travel as files under the sharing contract (JT-STU-09).

*P6 · Free · M2 · Android 10+*

1. Each of the five kinds exports as one text file, and every import opens the review sheet.
2. Export, reset, then import reproduces the exported items.

#### JT-MODE-05 Defaults need no set-up

Nothing requires customisation.

*P6 · Free · M1a onward · Android 10+*

1. On a fresh install with nothing changed, every test that applies to the milestone passes.
2. No screen requires the user to create or choose a Mode, rule, skin or engine before dictating.
3. Audit against [`complaint-resolution.md`](complaint-resolution.md): nothing a complaint depends on sits in Advanced or behind Pro.

#### JT-MODE-06 Field Rules

Just Talk ships visible, editable defaults by kind of text box.

*P6, P4 · Free · M1b (defaults); M2 (editing) · Android 13+*

1. On a fresh install message and multi-line boxes get Ready; search and address bars get the tab, Exact and no final full stop; number and phone boxes get the tab.
2. In password boxes the app masks there is no Bead, no capture and nothing saved. No setting, rule, import or automation action changes that. The same goes for one-time-code boxes, as far as the spike shows they can be recognised **[spike]**. A box that is not marked cannot be recognised.
3. In a box that merely asks keyboards not to learn (terminals, some code editors), Just Talk asks once per app whether to dictate there. Those dictations stay out of History unless the user changes that.
4. From M2 every default except those in AC2 can be seen and edited.

#### JT-MODE-07 How settings resolve

Settings resolve in the order this dictation → App Rule → Mode → global.

*P6, P4 · Free · M2 · Android 10+*

1. For an ordinary setting the nearest level that sets it wins (test each pair).
2. Permission-like behaviour (reading context, pressing send, remote engines, the clipboard rung) happens only when every level allows it: allowed in the Mode and refused globally gives refused.
3. A Receipt's "why these settings" names the level that decided each setting that mattered.

#### JT-MODE-08 Rules that write themselves

After three repeats of the same action in one app, Just Talk offers one line, for example "Use Word for word in this app?" — Yes · Not now · Never ask. It takes the place of the usual caption under Undo. An offer from dragging shows beside the Bead ("Keep the Bead here in this app?"), and one from hiding on the Hide sheet ("Always hide here?").

*P6 · Free · M2 · Android 13+*

1. Each counted action (chose Original, removed the final full stop, switched Mode or language, dragged the Bead from the same spot, hid it for a while in the same app) gives one offer after its third repeat in one app, and none before. Removed full stops are counted only while the Learning window is on (JT-CTX (d)).
2. An accepted offer writes an App Rule that is marked *learned*, shows its reason and can be undone.
3. "Never ask" ends offers about that app and that change. "Not now" creates no rule, and no answer counts as "Not now".
4. The stored data holds counters only, no content.
5. The offer is the only passing element at that moment, never appears while the microphone is open, and comes at most once a day†.

### 7.11 Edit by voice and Ask (JT-EDIT)

These are the only features that follow spoken instructions, and only when the user calls them (JT-TXT-03). Both need a language model.

#### JT-EDIT-01 Edit by voice

Select text, or use the last dictation, choose Edit and say the change. A diff card shows before and after with Apply · Try again · Cancel. Undo restores.

*P3, P6 · Free · M2 · Android 10+*

1. The card opens for a selection and for the last dictation.
2. Nothing in the text box changes until Apply, which goes through verified insertion.
3. Cancel leaves the box as it was. Try again takes a new instruction on the same text.

#### JT-EDIT-02 Where it is reached

Edit by voice has two ways in.

*P6 · Free · M2 · Android 10+ (from the Bead 13+)*

1. More on the Bead offers it, and so does the system selection menu (JT-SRF-08).
2. Both work with TalkBack.

#### JT-EDIT-03 Ask

The user speaks a question and the answer appears in a card.

*P3, P6 · Free · M2 · Android 10+*

1. The card has Insert · Copy · Dismiss and a hand-off to the phone's search app.
2. No text enters any text box unless the user taps Insert.
3. The Receipt names the language model and shows On this phone or Sent to ‹provider›.

#### JT-EDIT-04 A language model is needed

If none is set up, Just Talk says so and offers the choices.

*P3 · Free · M2 · Android 10+*

1. With none set up, choosing Edit or Ask shows the choices: on this phone where one can run, or the user's key.
2. The message comes before the user is asked to speak.
3. Choosing Edit, Ask or Apply a Mode on a selection is consent to send that one selection, unless "offline only", an App Rule or managed configuration forbids it. The card names the destination before each engine's first use.

#### JT-EDIT-05 Apply a Mode to the selection

A Mode can be applied to the selection with one tap and no speech, with the same diff card.

*P3, P6 · Free · M2 · Android 10+*

1. Choosing a Mode for a selection opens the diff card with no recording.
2. A Mode that needs no language model (Everyday, for example) works when none is set up.

#### JT-EDIT-06 Make it stick

After an edit, "Always do this" shows and then saves a dictionary rule or a Mode instruction.

*P6, P3 · Free · M2 · Android 10+*

1. "Always do this" shows the exact rule or instruction it would save, and saves only when the user confirms.
2. The saved item appears in Words or in the Mode, with its scope, and can be edited or removed.

### 7.12 Words: dictionary and snippets (JT-DICT, JT-SNIP)

How much biasing helps on the default model, and what it costs in speed, is unmeasured **[spike]** (R09 §5.6), so the dictionary works in three layers and does not depend on biasing alone.

#### JT-DICT-01 Kinds of entry

There is no ceiling on entries. Four kinds: *term*, *replacement* (heard → written), *pattern* (a safe regular expression with a test box) and *instruction* (a sentence for the language model only, labelled as having no effect in Exact or Tidy).

*P1 · Free · M1a (terms and replacements); M2 (all four) · Android 10+*

1. All four kinds can be created, edited and removed.
2. No limit is enforced, and a large list (size set by the test strategy) keeps release-to-text time inside T4.
3. A pattern can be tried in its test box, and an unsafe one is refused with the reason. Safe means it runs in linear time, is at most 500 characters† and cannot match nothing ([`text-pipeline.md`](../architecture/text-pipeline.md) §4.3).
4. An instruction never changes the result of an Exact or Tidy Mode, and its label says so.

#### JT-DICT-02 Three layers

The dictionary acts through recogniser biasing, deterministic replacement and clean-up hints. The number of terms each engine can be biased with is shown, and pinned terms win.

*P1 · Free · M1a (replacement); M2 (all three) · Android 10+*

1. A replacement applies whichever engine produced the text.
2. Each engine shows how many terms it can be biased with. When the list is longer, pinned terms are used first.
3. An engine without biasing still gets the other two layers.
4. The harness reports errors on the names clips with and without a matching dictionary.

#### JT-DICT-03 Learning from corrections

Once the user opts in, Just Talk notices words they correct after an insertion and proposes them. It never adds silently.

*P1, P4 · Free · M2 · Android 13+*

1. Learning is off until the user opts in, and the question is asked once.
2. The window lasts at most 30 seconds, is marked on the Bead while open, and each one is written to the Access log (JT-CTX (d)).
3. A detected correction creates a proposal in History, behind a dot on the Bead (JT-QUIET (b)). The dictionary changes only when the user accepts it.

#### JT-DICT-04 Import, export and scopes

Words import (one term per line, two-column CSV, or the word lists other dictation apps and keyboards export) and export. Scopes are global, per Mode and per app.

*P1 · Free · M2 · Android 10+*

1. The first two formats load, and an export imports back unchanged. Another app's format is offered once it has been checked.
2. An entry scoped to an app or a Mode has no effect outside it.
3. An import shows the count and any clashes before it is applied. An entry that replaces a common word, a number or a negation, or that inserts a web address or an account number, arrives unticked (JT-STU-09 AC3).

#### JT-DICT-05 Teach from text

Share text, a plain-text or Markdown file, a chat export or a contact card and choose "Learn words from this". Just Talk lists unusual names and terms on the phone, and the user ticks the ones to keep.

*P1 · Free · M2 · Android 10+*

1. For each of the four inputs it lists candidates and adds only the ticked ones, with a scope.
2. It works in aeroplane mode and makes no network request when online.
3. Just Talk neither requests nor holds the contacts permission.
4. It reads up to 20,000 words† at a time. If there were more, it says that it left the rest out.
5. Word and PDF files are not offered until a reader for them has passed the licence register.

#### JT-SNIP Snippets

Say a cue, get the expansion, with variables, rich text where the text box accepts it, scopes, import and export.

*P6 · Free · M2 · Android 10+*

1. A cue inserts its expansion when it is the whole take or is set off by pauses on both sides. The same words inside a sentence do not.
2. Date, time, cursor position and a prompt for input resolve at insertion. The clipboard variable resolves only in the Just Talk keyboard and in the app, never on the Bead path.
3. Rich text goes in where it is accepted and plain text elsewhere.
4. A snippet holds up to 20,000 characters. Scopes are global, per Mode and per app.
5. Snippets import from Just Talk's own file or a two-column CSV (cue, text); another app's format is offered once it has been checked. An import shows the count and any clashes first, and entries on the red list arrive unticked (JT-STU-09 AC3). They export under JT-STU-09.
6. A cue is matched against the words as heard, before replacements, so one word can be both a term and a cue. Saving a clash shows a warning.

### 7.13 Languages (JT-LANG)

133 Android complaints concern languages: the wrong language in 36–51, Hindi or mixed Hindi and English in 31, other Indian languages in 34 (R12 §4). Unrestricted detection misfires on accents **[reported]** (R09 §5.5), which is why detection is limited to a short active set.

#### JT-LANG-01 My languages

A "My languages" list of any length, with up to three active for detection at a time. The Mode chip shows and switches them.

*P1 · Free · M1a (language choice); M2 (active set, chip) · Android 10+*

1. The list takes any number of languages, and at most three are active.
2. A result in a language outside the active set is run again in the likeliest active language, on an engine that can be told the language. Where none can, it goes in marked doubtful and More offers another language. The harness reports how often this happens, with one active language as well.
3. The Mode chip shows the active languages and switches between them in one tap.

#### JT-LANG-02 Published language table

A published table says what works in each language.

*P1 · Free · M2 · Android 10+*

1. Every language offered has a row, per phone class: which engine tier meets the bar on the phone, whether it needs a remote engine, which text stages (commands, Tidy, Formatter, Rewrite) are available, and whether it can be detected. For each pair it shows how often the two are mixed up.
2. The table is built from the harness results of JT-QA-01, published with each release and readable in the app offline.
3. For a sample of languages, the app's default engine and stages match the table.
4. Commands, Tidy and the Formatter cover English from M1a, and German, Spanish, French, Brazilian Portuguese and Hindi with M2. Recognising Hindi, mixed Hindi and English, or Cantonese needs the user's key or the phone's recogniser until an engine on the phone meets the bar. Any other language whose engine has passed the benchmark works in Exact (from M1a where it has), and in Rewrite with the user's key.

#### JT-LANG-03 Output variant and script

The user chooses a variant and a script per language, for example Hindi in Devanagari or in Latin letters, or Chinese in Simplified or Traditional characters.

*P1 · Free · M2 · Android 10+*

1. A variant, and a script where the language has more than one, can be set per language.
2. On that language's clips no word is written in the script that was not chosen. Where no available engine or rule can write a script, it is not offered and the table says so.
3. In the languages it covers, the Formatter follows the variant. Simplified and Traditional Chinese are output scripts, not Formatter variants.

#### JT-LANG-04 Mixed-language pairs

A pair of languages mixed in one sentence is offered only with an engine that handles it.

*P1 · Free · M2 · Android 10+*

1. Each pair offered is labelled "needs engine X".
2. Where no on-device engine handles a pair, the table and the selection screen say so. There is no silent fallback to one language.
3. The two-language clips are scored per pair (T8).

#### JT-LANG-05 Translate Mode

A built-in Mode: speak one language, write another. It needs the user's key until the on-device translation spike (M3) says otherwise.

*P6 · Free · M2 · Android 10+*

1. Speech in language A is written in language B, and Undo › Original swaps in the original.
2. A result in another language than B is rejected by the Transform guard and the user is told.
3. A number or name in the result that does not match the original is marked doubtful.
4. With no key set up, it says before the user speaks that it needs one.
5. Outside Translate, the result is in the language spoken.

#### JT-LANG-06 The app's own languages

The app itself speaks English first, then German, Spanish, French and Brazilian Portuguese.

*P6 · Free · M1a (English); M2 (the other four) · Android 10+*

1. Every text is translatable from the first build: a build with a text written into the code fails (static check).
2. From M2 no English text is left on any screen in the other four languages, apart from "Just Talk" and "Bead", which are never translated.

### 7.14 What may be read (JT-CTX)

147 Android complaints are about privacy (R12 §4). Just Talk names four classes of reading and uses the same names in the Receipt, the Access log and the disclosure.

| Class | What | Default |
|---|---|---|
| **Placement** | Which app is in front, and a text box's position and kind. Android can hand over the box's text along with these; Just Talk drops it unread. | On whenever the Bead is on. |
| **Landing check** | Up to 40 characters each side of the caret, for spacing, capitals, confirming that text arrived, and proving a text box unchanged before Undo and before saying *Kept*. Undo, Original, Try another Mode and a fix also read back the text Just Talk itself typed. A look at the whole text box happens once for a write if the app sends no sign that text arrived, before and after filling an empty box in one step, and once for Insert again: Android hands over all of its text, and everything but those characters is dropped at once. If the dictation replaces selected text, that selection is held until the next dictation has an outcome, so Undo can put it back. All on the phone. | On. Can be turned off: spacing is then not adjusted and more dictations end *Check it*. |
| **Context** | Text or visible names near the text box, used to spell and to choose a Mode; the text before the cursor, for a Custom Mode where the user switches that on; telling a language model the kind of app; a selection handed to Edit by voice; the clipboard, when one of the user's snippets asks for it; a web page's address, if the user has rules for websites. | *Names on this phone*: one switch, offered once at first run (from M2). *Shared with a remote engine*: off until enabled per app; the Receipt lists exactly what was sent. |
| **Learning window** | The same text box, for up to 30 seconds after an insertion, to notice a word the user corrected. | Off. Opt-in (JT-DICT-03), with a mark on the Bead while open. |

#### JT-CTX What may be read

Every read of another app belongs to one of the four classes, with the defaults above. No screenshots, ever.

*P4 · Free · M1a (the keyboard's Landing check); M1b (Placement, the Bead's Landing check); M2 (Learning window, Context) · Android 10+ (Bead 13+)*

**(a) Placement**

1. With the other three off, an instrumented run shows no request for any box's text during a dictation, and text that Android hands over unasked is dropped unread. The Receipt lists Placement only.
2. With the Bead off or paused (JT-PRIV-08) no Placement read occurs.
3. App Rules and offers that depend only on the app work with Context off.

**(b) Landing check**

1. Apart from the looks of AC4 and the read-back of Just Talk's own text (JT-INS-06 AC5), no request asks for more than 40 characters on either side of the caret ([`insertion-engine.md`](../architecture/insertion-engine.md) §7.1).
2. After the dictation nothing it read remains in storage or logs. Only a replaced selection is held, on the phone, until the next dictation has an outcome.
3. With it off, the setting states the cost. A text-changed event (time, window and count) can still confirm *Inserted*.
4. An instrumented run finds a look at the whole text box in these cases only: once for a write, when the app sent no sign that the text arrived; for set-text, once before it, to prove the box empty, and always once after it; and once for Insert again. Nothing is kept from a look beyond the characters of AC1.
5. The disclosure says all four: the 40 characters, the looks at the whole box, the read-back of Just Talk's own text and the held selection.

**(c) Context**

1. *Names on this phone* is offered once at first run (JT-ONB-07) and is off until accepted.
2. *Shared with a remote engine* is off, enabled per app and a red switch. Enabling it for one app does not enable it for another.
3. The Receipt's "show exactly what was sent" equals the payload captured on the network.

**(d) Learning window**

1. JT-DICT-03 AC1 and AC2 pass.
2. No read of this class happens after the window closes, or in another text box.

**(e) No screenshots**

1. The service declares no screenshot or screen-capture capability, and no code path captures the screen (static check on every build).
2. The registry holds no setting that would turn it on, so no Mode, rule, pack or automation action can.

### 7.15 History (JT-HIST)

"Never lose what I said" is the most-upvoted demand in the review dataset (R12 §1). History belongs to the phone.

#### JT-HIST History

History holds every dictation (audio, original, result, Mode, engines, app, outcome, Receipt) with actions on each. Retention is the user's. It survives crashes, kills and updates, and a new phone if backup is on.

*P2, P4 · Free · M1a (basic); M1b (Insert); M2 (full) · Android 10+*

**(a) Content**

1. Every dictation, whatever its outcome, creates one item with the eight things listed, unless a Field Rule, an App Rule or "keep nothing" excludes it.
2. Each item shows exactly one of *Inserted*, *Check it*, *Kept*, *Cancelled*, *Problem*, or where the result was sent instead ([§7](#7-requirements-catalogue)). Its Receipt opens from the item (M1b). A session without an outcome (JT-BEAD-01 AC9) shows "No words found · Try again" or "Nothing left to insert · Use original" instead, or a quiet row if nobody spoke.

**(b) Actions**

1. History can be searched. Each item offers play, edit, Insert, Copy, Try another Mode, Share, Save to Notes, Report a problem and Delete. A *Problem* row has Try again while its audio is kept (M1a): it works as after "No words found" (JT-BEAD-01 AC10), and the result goes to History and is not inserted by itself.
2. Insert (from M1b) goes through the insertion ladder into the focused text box.
3. Every row has Copy.
4. Items can be deleted one at a time, by date, by app or many at once. Deleted items wait 24 hours in Recently deleted, where each can be restored, or removed at once with "Delete now". "Free up space" also deletes at once, and says so first. "Keep nothing" and "Delete everything" skip the wait. One item, or all of History, goes in at most three taps from the History screen.
5. An optional lock (fingerprint, face or PIN) covers History, Notes, the Access log and Stats by app (M2). It never blocks a dictation, and switching it off asks for the same check. While it is locked, Insert last and Copy last still work for the latest dictation on an unlocked phone.

**(c) Retention**

1. On a fresh install audio is kept 7 days and text until deleted, within a published storage budget (audio 1,000 MB†).
2. Audio past its period, or past the budget, is deleted on that date or the next time Just Talk runs after it, and the retention page says so.
3. With "keep nothing" on, no audio or text remains once the result is dismissed or the next dictation starts (JT-CAP-03). Retention is a red switch.

**(d) Durability**

1. History is intact after a crash, a process kill and an app update.
2. With History backup opted in, it appears on a new phone after a restore.

### 7.16 Notes (JT-NOTE)

Notes give dictation somewhere to go when there is no text box or insertion fails.

#### JT-NOTE-01 Notes card

A Notes card opens over the current app from the Bead, and *Kept* text can be sent there.

*P2, P5 · Free · M2 · Android 10+ (over another app 13+)*

1. From More, a Notes card opens over the current app, and a dictation made in it becomes a note without touching the app's text box.
2. *Kept* text goes to Notes in one action.
3. Closing the card returns to the app with its draft unchanged.

#### JT-NOTE-02 Managing notes

Notes are listed by date, searched, pinned, edited, formatted simply, shared and exported, with version history.

*P4 · Free · M1a (a note from Home); M2 · Android 10+*

1. Each of the eight functions works offline.
2. An edited note keeps its earlier versions, and any one can be restored.
3. Notes are kept until deleted. A deleted note waits in Recently deleted like a dictation (JT-HIST (b) AC4).
4. From M1a a large button on Home, "Dictate a note", makes a real note, not a practice text. It is kept in History until Notes ship.

#### JT-NOTE-03 Modes and Edit by voice on a note

A Mode or Edit by voice can be applied to a note.

*P6 · Free · M2 · Android 10+*

1. Applying a Mode shows the diff card of JT-EDIT-05, and Apply changes the note.
2. Edit by voice follows JT-EDIT-01, and version history records the change.

#### JT-NOTE-04 Long capture with the screen off

Notes can capture for a long time with the screen off, only with clear recording indicators and per-region consent guidance (D16).

*P2 · Free · M3 · Android 10+*

1. With the screen off, capture continues, is journaled, and stops and keeps when storage runs low.
2. A recording indicator is visible throughout: the system's, and Just Talk's notification or live update.
3. Consent guidance for the user's region shows before the first long capture.

### 7.17 Stats (JT-STAT)

#### JT-STAT Stats

On the phone, on from the start, easy to switch off and wipe, and never uploaded: words, speed, time saved, by app and by Mode, and how often the user used Undo or Original per engine. An optional streak calendar, and a share card the user sends themselves. No leaderboards.

*P4, P6 · Free; Pro for trends and CSV export · M2; M3 (trends, CSV export) · Android 10+*

1. Each listed measure is shown, in Stats under Settings, and computed on the phone. Time saved compares with typing the same words at 36 words a minute, the average on phones in [a study with 37,000 volunteers](https://userinterfaces.aalto.fi/typing37k/), and always names that speed.
2. With Stats off, none is collected or shown. Wiping them removes every count.
3. A traffic capture shows no Stats data leaving the phone. The share card is an image sent through the share sheet.
4. The streak calendar is optional, and nothing ranks the user against other people.
5. Trends and CSV export carry the Pro label.
6. Apps kept out of History, and everything while "keep nothing" is on, count as "Other", with no app name.

### 7.18 Backup and moving phones (JT-SYNC)

There is no account, so nothing is held on a Just Talk server to restore from.

#### JT-SYNC-01 Android backup and transfer

Settings, words, Modes, rules and skins ride Android's own backup and phone-to-phone transfer, with an opt-out. History text and audio, and Notes, are opt-in.

*P4, P5 · Free · M2 · Android 10+*

1. After a backup and restore, or a transfer, the five kinds of data are on the new phone.
2. With the opt-out on, a restore brings nothing back.
3. History text and audio return only if the user opted in. Notes follow the same choice.
4. Provider keys are never in a backup.
5. "Offline only" does not stop Android's own backup; it says so and offers that switch. In the offline edition backup starts off.

#### JT-SYNC-02 One-file export and import

One file holds everything the user made, encrypted with a passphrase if the user wants.

*P4, P5 · Free · M2 · Android 10+*

1. The file, imported on a clean install, restores what was exported.
2. History and audio are separate choices, and the file holds each only if ticked.
3. With a passphrase set, the file cannot be read without it, and the sheet says a lost passphrase cannot be recovered.
4. Inspection finds no provider key and no Access log entry.

#### JT-SYNC-03 Live sync

Live sync between the user's devices through their own storage.

*P4, P5 · Free for words, snippets, Modes and App Rules; Pro for the rest · Later · Android 10+*

1. Sync uses storage the user provides; no Just Talk server is involved.
2. Words, snippets, Modes and App Rules sync without Pro. Further criteria wait until it is scheduled. Until then backup and files take its place.

#### JT-SYNC-04 Scheduled backup

The file of JT-SYNC-02 is written on a schedule to a folder the user picks.

*P5, P4 · Pro · M3 · Android 10+*

1. It writes to the chosen folder on schedule with no network, and carries the Pro label.
2. The file imports like one made by hand, and keeps the same exclusions.
3. If a run fails or the folder is gone, Health says so.

### 7.19 Privacy (JT-PRIV)

The answer to distrust is proof the user can check, not reassurance. [`data-privacy-security.md`](../architecture/data-privacy-security.md) owns the design.

#### JT-PRIV-01 No account

No account is needed for on-device use or for the user's own keys.

*P4 · Free · M1a · Android 10+*

1. No sign-in screen exists on any path to dictation, and no account identifier is created or sent.
2. Pro, and hosted relay credit if D4 adds it, is bought through Google Play with no Just Talk account.

#### JT-PRIV-02 On-device by default, offline only, offline edition

Dictation is on-device by default, and the user can rule the network out.

*P4 · Free · M1a (default); M2 (switch); M3 (offline edition) · Android 10+*

1. On a fresh install a dictation makes no network request (T1).
2. With "offline only" on, Just Talk makes no network request, and features that need one show as unavailable with the reason.
3. A separate offline edition (D9) declares no internet permission, gets models through store asset packs and file import, is a store listing, and has no webhook target. The edition is free. If a purchase cannot work without that permission, the Pro tools are left out of it.

#### JT-PRIV-03 Receipt

Every dictation has a Receipt: engines, where audio and text went, what was read and in which class, retention, why these settings, and "show exactly what was sent".

*P4 · Free · M1b · Android 10+*

1. Every Receipt holds all six. Where audio went reads On this phone, Sent to ‹provider› or Handled by ‹name›.
2. "Show exactly what was sent" equals, byte for byte, what a traffic capture recorded for that dictation.
3. For an on-device dictation it says nothing left the phone, and the capture agrees.
4. The line "Just Talk has sent nothing off this phone today" and the weekly figure are computed from the same records and match them. Under the line stands what it does not count: Android's backup (on or off) and Google Play. On a day the phone's own recogniser ran, the line says instead how often it was used, and that where that audio went is not known.

#### JT-PRIV-04 Access log

The Access log records every read of a text box, with app, class and reason, and the armed time of any always-listening feature.

*P4 · Free · M1b (plain list); M2 (search, export) · Android 10+*

1. In an instrumented run every read of a text box, by the Bead or the Just Talk keyboard, is covered by a log entry that names app, class and reason.
2. Automation grants appear in it (JT-AUTO (b)).
3. It stays on the phone unless the user exports the log itself. It is never in the file of JT-SYNC-02, a pack or a backup.
4. If an always-listening feature ships (D15), each armed period is logged.
5. Entries are kept 30 days unless the user changes it.
6. The log holds no words, so it goes on with "keep nothing" on, and says so.
7. In M1a there is no log yet. The keyboard's reads near the caret are described when it is set up (JT-PRIV-09).

#### JT-PRIV-05 No analytics by default

No analytics by default. Diagnostics are only the bundle the user sends; nothing uploads by itself, and the bundle holds none of the user's words unless they add a dictation by hand (JT-SUP (b) AC3).

*P4 · Free · M1a · Android 10+*

1. A traffic capture over the regression run on a fresh install shows no analytics or crash-report request.
2. Diagnostics bundles meet JT-SUP (b).
3. A dependency audit finds no component that sends data by itself.

#### JT-PRIV-06 Encrypted storage, retention, export and delete

The user's data is unreadable to others and theirs to keep, export and delete.

*P4 · Free · M1a; M2 (export) · Android 10+*

1. No readable user content is found on disk in the History, journal and settings stores.
2. Retention settings are honoured (JT-HIST (c)).
3. "Delete everything" asks first, then removes History, audio, words, Modes, logs and keys. Inspection finds none, and the app returns to first run.
4. "Export everything" produces the file of JT-SYNC-02.

#### JT-PRIV-07 No training

Just Talk never trains on the user's data and has no setting for it. Providers the user chooses are shown with their own policy.

*P4 · Free · every milestone · Android 10+*

1. No setting, consent screen or data flow for training exists in any build.
2. No user audio or text goes to an endpoint run by Just Talk, except text sent to the hosted relay if D4 adds one and the user chose it. The relay keeps nothing.
3. Each provider's page shows that provider's policy (JT-ENG-06).

#### JT-PRIV-08 Pause and dormancy

Pause, in Privacy and on the tile's panel, stops the service observing anything with one tap until it is resumed. Outside text boxes the service is dormant.

*P4 · Free · M1b · Android 13+*

1. While paused, the service is subscribed to no accessibility event, an instrumented run shows nothing read, and no Bead is shown. The input channel is closed where the phone allows that without reconnecting; elsewhere its calls are dropped unread.
2. With no editing session active, a scripted hour of ordinary use causes no read of any view's text or structure.
3. Both are automated and run on every release.
4. While paused, a tap on the tile resumes Just Talk and records nothing; the next tap dictates.

A paused service is still in the list banks look at; only Bank mode takes it out (JT-REL-09). Pause says so and links to Bank mode.

#### JT-PRIV-09 Plain disclosure before each grant

A plain disclosure comes before each grant, stating what is and is not read.

*P4 · Free · M1a (microphone, keyboard); M1b (accessibility, notifications, battery) · Android 10+*

1. Each of the five requests is preceded by a statement of what Just Talk will and will not read or do with it.
2. The accessibility disclosure matches the table of JT-PRIV-12 and comes before the settings screen opens.
3. The store listing and the in-app disclosures say the same thing (diff check).

#### JT-PRIV-10 Fewest events; key capability off

The service subscribes to the fewest event types that work: focus, clicks, window changes and text-changed events. Android reports every text change, the user's own typing included. Just Talk ignores them, except for up to a second after it types something in: then it notes the time, window and count of added characters, to confirm the insertion.

*P4, P5 · Free · M1b · Android 13+*

1. The declared event types equal the set in JT-PRIV-12. "Window content changed", which is reported to slow typing, is never among them (static check).
2. Text-changed events leave no text in memory, storage or logs, only the time, window and count of an insertion that awaits its verdict. Typing by hand leaves nothing (instrumented run).
3. The service never asks for the accessibility button or for view ids (static check). Without the button, Android's shortcut switches the service on and off **[source]** (R11 §5).
4. The key capability is declared but off until the user turns it on, a red switch. While off no key event is delivered to Just Talk.

On Android 16's open-source consent dialog, declaring the key capability adds no line **[source]** (R08 log 22). Makers' dialogs were not checked.

#### JT-PRIV-11 Everything that can leave the phone

One published table lists every destination: model downloads, your-key calls, the hosted relay, Play billing, system backup, the phone's recogniser, diagnostics the user sends, shared packs (a team pack's address included), output targets and webhooks, hooks and apps with an automation grant, apps that ask for speech recognition while the user allows it (JT-SRF-09), the user's own exports, Google Play's own install and crash statistics (controlled in the phone's settings), and the Words sent as spelling hints, each with its destination and, where there is one, its control. A remote recogniser gets the pinned and recently used Words. A language model gets only those that match, or nearly match, the take. Fonts and assets are bundled, never fetched. The full table is in [`data-privacy-security.md`](../architecture/data-privacy-security.md).

*P4 · Free · M1a · Android 10+*

1. The table lists at least these, each with its destination and, where there is one, its control.
2. A traffic capture over the full regression run shows no destination that is missing from it.
3. No font or asset is fetched at run time.

#### JT-PRIV-12 Every use of the accessibility API

One published table (what is read, which events, default) feeds the in-app disclosure, the store listing and the Play declaration.

*P4 · Free · Spikes (draft); M1b · Android 13+*

1. It is complete: static and run-time checks find no use of the API outside it.
2. The disclosure, the listing and the declaration are generated from it or checked against it, and a release fails if they differ.

### 7.20 Reliability and Health (JT-REL)

One developer measured 21 of 99 installs losing the accessibility switch at least once **[reported]** (R14 §1). A force stop removes the service from the enabled list and no app can switch its own back on **[source]** (R08 log 6; R11 §5). So Just Talk does not promise that the Bead never goes; it promises to say so and lead the user back. [`reliability-health.md`](../architecture/reliability-health.md) owns the design.

#### JT-REL-01 Health

One screen says whether Just Talk is working and walks the user through the fix.

*P5 · Free · M1b · Android 10+*

1. At least these checks show pass or fail with an icon and a word: accessibility access on and connected, microphone, notifications, battery restrictions, Advanced Protection, work profile, last recorded stop. Each failure has one main action, with guided steps and a direct link where the phone offers one.
2. After a fix, the check re-runs by itself.
3. The self-test proves microphone → engine → insertion in one pass and names the link that failed.
4. Health shows the counts of JT-QA-03, and Home shows one status line from Health.

#### JT-REL-02 Plain cause

Where Android recorded a cause, Health states it: "Just Talk was stopped on Tuesday at 14:02 and its accessibility access was switched off." The button reads "Open the right screen".

*P5 · Free · M1b · Android 10+*

1. After a force stop, the next Just Talk screen states that it was stopped, with the day and time where Android recorded them, and that access was switched off. The button opens the right settings screen.
2. Where Android recorded no cause, Health says so and does not guess.
3. No screen or message advises reinstalling the app.

What Android records on each maker's phones: **[spike]** (R08 §13).

#### JT-REL-03 No permanent foreground service or notification

Just Talk runs no permanent foreground service and shows no permanent notification just to stay alive.

*P5, P4 · Free · M1a onward · Android 10+*

1. With no session running and nothing hidden or paused, it has neither over 24 hours.
2. After that the Bead still appears on the next focused text box. Where a maker's battery manager prevents it, JT-REL-04 and JT-REL-08 apply and the case is in the known-issues list.

#### JT-REL-04 "Bead is off" on everything that can still run

The app's first screen always says so, unless the user said "I don't need the Bead"; other surfaces do where Android still runs them after a stop.

*P5 · Free · M1b; M3 (widget) · Android 13+*

1. After access is switched off by a force stop, a maker or the user, the app's first screen says so with one action to the guided fix.
2. The tile's subtitle reads "Off, tap to fix" and the keyboard shows a banner, each with the same action, on every reference phone where the spike shows they run.
3. A surface that cannot run after a stop on a maker's phone is not promised there, in Health's text either. A maker that silences both the tile and the keyboard is named as a published exception (T11). Android 15 and later disable widgets after a force stop **[vendor]**.
4. Nothing claims the Bead shows this state: when no Just Talk code runs, it shows nothing.

#### JT-REL-05 Journaled sessions survive process death

A process death never costs the user a dictation.

*P2, P5 · Free · M1a · Android 10+*

1. If the service, the engine process or the app is killed during Listening or Working, the session is in History afterwards as JT-CAP-03 requires.
2. The next Just Talk screen the user opens offers the recovered text. Nothing is inserted without a tap.

#### JT-REL-06 Advanced Protection and work profiles

These users are guided to the Just Talk keyboard and told why.

*P5 · Free · M1b · Android 10+*

1. In a work profile, which Android reports to an app from Android 11 **[source]**, Health says that only the Just Talk keyboard works there, and that the Bead and the tile need Just Talk in the personal profile.
2. Where Advanced Protection blocks the service, Health says so and points to the keyboard.

Android 17's Advanced Protection is reported to block services not declared as accessibility tools **[vendor, excerpt]** (R08 log 13). In a 17-based source tree, behind a flag, it also removes a grant already given, and switching it off does not restore the grant **[source]**. What shipped phones do, and whether Just Talk can detect it: **[spike]**. D3 bears on the outcome.

#### JT-REL-07 Switched off while the app is alive

When the service is unbound or destroyed while the app is still alive, it posts "Just Talk was switched off" at once with a link to the fix.

*P5 · Free · M1b · Android 13+*

1. After the user switches access off in Settings with the app alive, the notice is posted within 2 s† with a link to the fix.
2. With notifications denied, the next surface the user opens says it (JT-REL-04).
3. Choosing Bank mode, an app update and a reboot never post it.
4. If the accessibility shortcut is set up, the notice is silent and neutral, because a deliberate press cannot be told from a revocation. It names the shortcut the user set up: "Just Talk is off. Hold both volume keys to turn it back on."
5. With the shortcut set up, the guided screen asks "Didn't switch it off yourself?" with the button "It wasn't me". The button opens this maker's prevention card (JT-REL-08) and counts the loss as unexplained.

#### JT-REL-08 Prevention

A card for this phone's maker helps the user stop the phone switching Just Talk off.

*P5 · Free · M1b · Android 13+*

1. It appears only after the first *Inserted* dictation and lists only settings that exist on that maker's phones: unrestricted battery, never-sleeping apps, autostart, lock in Recents. There are cards for Samsung, Xiaomi, Oppo and OnePlus, and for vivo and Honor once tested on one; any other maker gets Android's own battery step.
2. Each item shows one of four states: "Detected", where Android offers that; "You marked this done", where it does not; "To do"; "Check again after the update".
3. After a system update the items are checked again. If any has changed, one notice says "A system update changed a battery setting", with Open Health.

Maker settings come from a community source, parts of it years old **[reported]** (R08 log 23).

#### JT-REL-09 Bank mode

Some banking and payment apps refuse to run while any app's accessibility service is on. Bank mode switches Just Talk's service off in one tap, and the way back is Android's accessibility shortcut.

*P5, P6 · Free · M1b; M2 (App Rule card) · Android 13+*

1. One tap on "Switch off for your bank" (the tile's panel, an app shortcut, Health or the App Rule card) switches the service off. "Open ‹your bank› without Just Talk" does that and then opens the bank, in that order.
2. The first use offers to set up the accessibility shortcut (both volume keys, or a gesture). So do the "Bead is off" guide and Health. With it set up, and Android's one-time dialog accepted, using the shortcut switches the service back on and the Bead returns. Without it, a guided path leads through Settings.
3. Bank mode never triggers "Just Talk was switched off". A silent "The Bead is off for your bank" notification shows the way back.
4. While it is on, the Just Talk keyboard and Notes work, the tile reads "Off for your bank", and a tap on it leads back to switching Just Talk on.
5. Wherever the Bead can be hidden for an app, the text says that hiding it, excluding the app or using a work profile does not help with such apps. Three limits are also stated, before the Bead is switched on when such an app is found: a few banks object to an unfamiliar keyboard being *enabled*, not only selected; one payment app (reported in India) stays blocked until the phone restarts; and one South African bank is reported to look for the app being *installed*, which Bank mode cannot help.

45 Android reviews describe this problem (R12 §4). That a service can switch itself off, and that the shortcut can switch it back on only if the service does not ask for the accessibility button, is **[source]** for open-source Android 13–16 and one Android 17-based build (R11 §5). Which banks object, and every maker's build: **[spike]**. Declaring the service an accessibility tool (D3) does not help here on current evidence.

#### JT-REL-10 Back after a reboot and an update

The Bead returns by itself.

*P5 · Free · M1b · Android 13+*

1. With access still granted, the Bead appears on the first focused text box after a reboot and unlock, with no need to open the app.
2. The same after an app update and, where the phone does not treat it as a force stop, after a swipe from Recents.
3. Position, Modes and rules are unchanged by any of these.
4. After a crash within two minutes† of starting, or after three crashes in ten minutes, the Bead returns with the default look and position until the user asks for theirs (safe start). A process kill, a force stop, an app update, a switch-off or a phone restart in the first two minutes does not count as a crash, nor does a crash of the engine process.

After an ordinary process kill the service stays enabled and Android binds it again **[source]** (R04 log 12); makers' builds **[spike]**.

#### JT-REL-11 Idle budget

T12 is a release gate, and Health shows what Just Talk used today.

*P5 · Free · M1b · Android 10+*

1. T12 passes on the three reference phones, measured with the service on and off as in [`test-strategy.md`](../architecture/test-strategy.md) §7.2.
2. The idle battery limit is published once the spike has set it.
3. Health shows today's microphone minutes, minutes a model was loaded and processor time. Android gives an app no figure for its own battery share, so no battery percentage is shown anywhere.

### 7.21 Accessibility (JT-ACC)

How TalkBack, Switch Access and Voice Access behave on an accessibility overlay is a spike. [`accessibility.md`](../ux/accessibility.md) owns the design.

#### JT-ACC Accessibility

The Bead and every other surface work for people who cannot see, touch precisely or touch at all.

*P5, P6 · Free · M1b · Android 10+ (Bead 13+)*

**(a) Target and contrast**

1. The touch target is at least 48 dp at every visual size from 28 to 96 dp.
2. The Bead's edge has at least 3:1 contrast against light, dark and photographic backgrounds at every idle opacity from 20% to 100%, through a permanent two-tone edge (one light, one dark).

**(b) One node**

1. The Bead is one focusable, clickable node labelled "Just Talk, dictate" with its state. Activating it starts and stops.
2. It offers Cancel, Keep listening, Undo last, Insert last, Hide, Move, Switch Mode (M2), More and Start the next one (M2). Each does what the visible control or gesture does.

**(c) Nothing time-limited or motion-only**

1. Every action that shows for a limited time stays available elsewhere, and panels respect the system accessibility timeout. One exception: Undo on the Just Talk keyboard ends when it hands back, unless "Stay" is on.
2. No function needs moving the phone. Shake is opt-in, exists only on phones with the sensor, and always has another route.
3. Nothing is gesture-only (JT-BEAD-05 AC4).

**(d) Assistive services and touch-free use**

1. A dictation can be started, finished, cancelled and undone with each of TalkBack, Switch Access and Voice Access.
2. A session starts without touch from any of the three ("tap Just Talk" in Voice Access) or with one key or switch on an external keyboard. It finishes by "finish dictation" (a phrase the user can change per language; it needs live text on the phone, shown or not, so it does not work in Hindi yet; "stop listening" is not offered, because it is Voice Access's own command **[vendor]**), by auto-finish after a pause, or by the key or switch.
3. T9's TalkBack arm passes.

**(e) Accessible set-up and reset**

1. When an assistive service is detected, the Accessible set-up is offered, never applied without asking: tap only, labels on, a larger Bead at full opacity with a stronger outline, a More button beside the Ready Bead, larger Live text (M2), 30 s before "Still there?", 24 dp of drift before a press becomes a drag, no slides, sounds on, "Stay" on the Just Talk keyboard, and no countdown before a result is sent (M2, JT-QUIET (c)).
2. A reset that needs no Bead is reached from the tile's panel, an app shortcut and Health.

### 7.22 Quiet by default (JT-QUIET)

About 34 Android reviews complain of the rival's standing notices, and five say they uninstalled over them (R12 §4).

#### JT-QUIET Quiet by default

At most one passing element follows a dictation, and nothing interrupts the user to sell, rate or remind.

*P6 · Free · M1b; M2 (proposals, review step) · Android 10+*

**(a) After a dictation**

1. After each of the five outcomes, at most one passing element is on screen at any moment.
2. The Undo strip is small. Undo acts at once, and only More opens the rest.

**(b) Proposals**

1. Word proposals and changed-meaning notes collect in History behind a dot on the Bead and never pop up.
2. They are capped per day at a published number (3†, settable 0–10†).

**(c) Review before inserting**

1. On a fresh install a result is inserted with no review step. The preview keeps the step on until confirmation and Undo work (D22).
2. The review step switches on by itself only where a Mode or rule presses send. There it may insert by itself after a visible countdown, but never in the Accessible set-up or while an assistive service runs; then, and anywhere else, it waits for Insert.
3. "Ready to insert" names the app, shows the text, and offers Insert · Keep talking · Original or tidied · Cancel. Close and a tap outside do the same as Cancel: nothing is typed, and the words stay recoverable for 24 hours.

**(d) Notifications and prompts**

1. The recording notification is silent and minimal.
2. No rating prompt is ever a notification. The app asks at most once, ever, inside the app, and shows the same thing whatever the answer.
3. No upgrade prompt appears from the press to the end of a dictation's result.
4. Health explains Google Play's periodic accessibility reminder before it first appears.

### 7.23 Support and billing (JT-SUP)

After the rival's free cap arrived in September 2026, 157 Android complaints were about price and 101 about the word limit, 32 of them saying there was no warning (R12 §4).

#### JT-SUP Support and billing

The user can buy, report and complain without an account, and always knows who is responsible.

*P5, P4 · Free · M1a (billing boundary, Report a problem, privacy policy, licences screen); M1b (tracker, changelog, known issues, compatibility page, official page); M3 (purchases) · Android 10+*

**(a) Billing**

1. Pro is bought, restored and refunded through Google Play only, and the app states the terms before purchase.
2. A restored purchase unlocks Pro on a new phone with no Just Talk account.
3. Every Pro feature is marked Pro, item by item, from the first build it appears in. A Pro tool opens on a sample before purchase; a Pro item with nothing to show (an automation grant, longer audio files) opens the Pro page. There is no timed trial.
4. Buying, restoring, refunds and licences are in Settings › Pro and about, two taps from Home. The privacy policy has its own row in Settings, under Pro and about. Settings opens from all five tabs.
5. The app checks Google Play for purchases only on that page, after a purchase, or when the user chooses Restore. A purchase that is not finished (interrupted, or paid later) is also checked when the app opens, until it is complete.

**(b) Report a problem**

1. It builds a diagnostics bundle, shows its full contents and shares it only when the user confirms.
2. A bundle built after dictating seeded phrases holds none of them, unless the user added that dictation.
3. The user can add one dictation by hand, to show a wrong transcript, and attach a picture. Neither is ever ticked for them.

**(c) Public record**

1. A public issue tracker, a changelog and a known-issues list are linked from Health.
2. A reply target is published. Proposed: a person answers within three working days (D11). An automated reply says that it is one, and how to reach a person.
3. A public compatibility page, also linked from Health, lists the apps and banks tested, with date and result. "This app refused" in Report a problem feeds it.
4. An official page lists the genuine links, the package id and the signing fingerprint, as soon as D0 fixes the id. Pro and about and the store listing repeat them, so a fake can be spotted.
5. A privacy policy is at a public address and in the app, and the store listing links to it, before any build reaches Google Play.

**(d) Who is responsible**

1. Every error message names one of: the phone, the app the user was typing in, the user's provider or key, Google Play, Just Talk (review of the full message list).
2. Five injected faults each name the right party: microphone permission removed, a text box that refuses text, a rejected key, a failed purchase, an internal fault.

**(e) Licences**

1. An offline "Licences and credits" screen, generated from [`licence-register.md`](../architecture/licence-register.md), lists every shipped or downloadable component. A model's credit line says who converted and quantised the file, and every model has a change note, at least "Unchanged". Language packs we write ourselves (commands, exceptions, word lists) are listed as our own work, from M1a. A build with a component missing from the register fails.

### 7.24 Work and teams (JT-TEAM)

#### JT-TEAM Work and teams

Just Talk works inside a work profile through its keyboard, lets a team share words, Modes and rules as a signed pack, and can be set by managed configuration. There is no hosted administration.

*P4, P6 · Free to subscribe and to obey managed configuration; Pro to author a pack, with no recurring charge · M1b (work profile); M3 (the rest) · Android 10+*

**(a) Work profile**

1. Inside a work profile only the Just Talk keyboard works; it is tried there in M1b. Android allows neither the Bead nor the tile there **[source]** (13, 16 and a 17-based tree).
2. Health detects a work profile and says that the Bead and the tile need Just Talk in the personal profile (JT-REL-06).

**(b) Team packs**

1. A member adds a signed pack from a file, or from an https address they entered, and it carries words, Modes and rules only.
2. An update shows a diff before anything is applied.
3. Where a personal entry and a pack entry clash, the personal entry wins.
4. The sharing contract applies: red-list items arrive unticked, and a pack cannot add an endpoint.
5. The publisher signs the pack with a key made on their phone (Ed25519). The first import shows the publisher's name and a short fingerprint to accept. Later updates must carry the same key; a changed key is refused with the reason. The publisher can export the key, protected by a passphrase, to move to another phone; it is never in a normal export or backup.

**(c) Managed configuration**

1. Each key takes effect when an administrator sets it: on-device only, allowed engines, context off, retention, clipboard rung off, automation off (output targets and the config folder too, but not the share sheet), Notes off, pinned packs.
2. A managed setting is shown as managed, and the user cannot change it.
3. Notes off hides the Notes list and card. Existing notes can still be exported, and a Mode that sends to Notes ends *Kept*.

### 7.25 Customisation (JT-STU)

Three depths keep defaults simple: **Presets**, then the **Bead** sections (Look · Feel · Behaviour · Gestures) and per-surface settings, then **Advanced**. Four contracts keep "maximum" safe: the settings registry, red switches, restore points and published limits. [`modes-and-customization.md`](modes-and-customization.md) owns the detail.

**Red switches** never change through a preset, or through an import unless the user ticks them, and always confirm when switched on. Retention confirms both ways; switching any other off needs no confirmation. They are: press send and "send it", remote engines, reading context, the clipboard rung, key filtering, live typing, guard profile, a rule that hides the Bead or shows it where one hides it, retention.

**Published limits** only go up:

| Setting | Range or limit |
|---|---|
| Bead size | 28–96 dp, 56 dp by default, 1.36 times larger during a hold (touch target always at least 48 dp) |
| Idle opacity | 20–100%, 100% by default; applies after 4 s† without a touch |
| Hide length | 1 min–24 h, an hour by default |
| Hold threshold | 150–1,000 ms |
| Auto-finish | 1–10 s |
| Modes | Unlimited; the chip shows up to five pinned |
| Active languages for detection | Up to three |
| Rewrite rule chips | Up to ten of the user's own |
| Snippet | 20,000 characters |
| Template | 8,000 characters |
| Engine chain | Three engines |
| Automation after a dictation | Three steps |
| Shared audio, Free | 15 minutes a file |
| Restore points | The last ten states |

#### JT-STU-11 Settings registry

Every setting is declared once: id, type, range, default, depth, allowed scopes (global · Mode · App Rule · this dictation), whether it is a red switch, whether it exports, and its tier (`free`, `pro`, `credit` or `team`). Screens, search, "changed from default", reset, export files and the automation "set" action are generated from it.

*P6, P4 · Free · M1a · Android 10+*

1. A dummy setting added to the registry, and nowhere else, appears in its screen, search, the "changed from default" filter, reset, export files and (M3) the automation "set" action.
2. A value outside its range is refused by the screen, by import and by automation.
3. For each red switch, a preset does not change it, an import leaves it off unless the user ticks it on the review sheet, and switching it on by hand asks for confirmation (retention: any change).
4. The published limits table is generated from the registry and equals what the app enforces.

#### JT-STU-10 Restore points

Any preset, import or reset can be undone.

*P6 · Free · M1a · Android 10+*

1. Each of the three takes a restore point first.
2. "Undo last change" returns settings to exactly the earlier state (exports before and after are identical).
3. Ten states are kept; an eleventh drops the oldest.

#### JT-STU-04 Bindings

One table maps trigger → action (+ argument), globally or per App Rule, from closed lists.

*P6 · Free · M1b (up to three keys); M2 (gestures, shake); M3 (other hardware) · Android 10+ (Bead and hardware triggers 13+)*

1. Any listed trigger can be bound to any listed action, and nothing outside the lists can be bound.
2. Drag to move, Cancel and Done on the pill, and the reset cannot be rebound.
3. The validator refuses a set with no way to start a dictation and warns on clashes.
4. Every timing setting has a published range.

| Closed list | Members (brief §11.2) |
|---|---|
| **Triggers** | Bead tap, hold, double-tap, hold-then-release on a target, flicks; pill buttons; tile; widget buttons; notification actions; app shortcuts; external-keyboard key or chord; wired headset button; volume-key hold (experimental); Bluetooth headset, mouse and stylus buttons (experimental); shake while hidden (opt-in, only on phones with the sensor); Just Talk keyboard keys; a spoken phrase (only while the user is dictating, only from their own words); automation intent. Not Android's accessibility shortcut (D20) |
| **Actions** (versioned) | start, stop, cancel, keep listening, pause, start in Mode ‹x›, set language, try another Mode, insert last, undo last, copy last, Edit by voice, Ask, open Notes, open History, hide, show, bank mode, switch keyboard, press send, toggle Live text, open Health, none |

#### JT-STU-01 Skins

A skin is one text file: colour roles for light and dark or from the wallpaper, one silhouette per look, meter style, glyph set, sizes and opacities, motion amount, pill order, Live text style, optional sound and haptic sets. Each skin has exactly one microphone-open colour, the same in light and dark, used for nothing else in that skin.

*P6 · Free for the three built-in skins; Pro for the skin editor · M1b (Beacon); M2 (Tally Light, Blend); M3 (editor) · Android 13+*

1. A skin can set every listed property and cannot change the five looks, the presence of Cancel and Done, the 48 dp target, or when the microphone hue turns on and off.
2. The validator refuses a skin whose microphone-open colour is too close to any other fill (a colour difference under ΔE00 25†), whose edge contrast is under 3:1, whose looks share a silhouette, or whose reduced-motion rendering loses the listening cue.
3. Beacon, Tally Light and Blend pass it in an automated test.
4. In Beacon the hue `#FF5A1F` appears only while the microphone is open and nowhere else in the product. A truthful picture of a listening Bead (store listing, help) may show it.
5. Theme (the phone's, Light or Dark) is a setting of its own, from M1a. No skin changes it.

#### JT-STU-09 Sharing contract

An *item* is one Mode, rule, skin, bindings set, snippet set, word list, template or set of plain settings, as one text file with `schema` and `kind`. A *pack* is a zip of items plus a manifest. Every import opens a review sheet.

*P6, P4 · Free to import and to export one's own things; Pro to author a pack · M2; M3 (authoring packs) · Android 10+*

1. No item or pack contains keys, History, audio or the Access log. The user's own full export is JT-SYNC-02.
2. Items name engines by role ("my speech engine"), never by address. Importing a crafted pack cannot add an endpoint.
3. On the review sheet ordinary items arrive ticked. Anything that reads context, sends to a network, presses send, runs automation, weakens a guard, replaces a common word, a number or a negation, inserts a web address, an account number or the clipboard, or sets any other red switch arrives **unticked**, with a plain sentence saying what it wants.
4. The sheet offers clash choices (keep mine · take theirs · keep both) and creates a restore point.
5. Transports are a file, always, and a link or QR code only with the data inside it (one item, up to 1,200 bytes compressed†). No server is involved. A team pack's address (JT-TEAM (b)) is the one exception.

#### JT-STU Presets and the three depths

Presets are built-in packs for the whole experience, with a live preview: Simple · Standard · Quiet · Readouts · High-visibility · Left-handed · Accessible. Advanced holds the skin editor, template editor, packs, hooks and config folder.

*P6 · Free, except the Advanced items in §6.3 · M1b (size, side, opacity, Accessible set-up); M2 (presets) · Android 10+*

1. All seven exist. Tapping one applies it, the live preview on the Bead page shows it, and "Undo last change" takes it back.
2. Applying a preset takes a restore point and changes no red switch.
3. The Bead's size, side and opacity can be set at M1b without presets.
4. Nothing a complaint depends on sits in Advanced or behind Pro.

### 7.26 Automation (JT-AUTO)

The entry points are JT-SRF-12. [`automation-api.md`](../architecture/automation-api.md) owns the interface.

#### JT-AUTO Automation

A closed, published API lets other apps start, stop and steer dictation and receive events, under three separate grants per calling app. Automation can start and stop capture; it cannot act inside other apps.

*P6 · Free for the Control grant (start, stop, cancel, toggle, pause, resume, show, hide, set Mode or language) and for what assistive technology needs; Pro for the rest · M3 · Android 10+*

**(a) Actions and events**

1. The actions are exactly: start (Mode, language, target, hands-free), stop, cancel, toggle, pause, resume, set Mode, set language, show, hide, try last in another Mode or language, clean this text, transcribe this file; and the "set" action of JT-STU-11 for Change settings. Any other is refused.
2. The events are exactly: started, finished, inserted, kept, failed, health changed. A session without an outcome (JT-BEAD-01 AC9) finishes as `no_words`.
3. The API is published and versioned.

**(b) Grants**

1. Control (no text), Read text and Change settings are given separately per app, listed in Settings, written to the Access log, and can be withdrawn there with effect from the next call. The screen that gives a grant opens only when that app or the user opens it.
2. An app with Control only receives events with no text in them. An app with Read text receives the text only of dictations it started, and only if it holds Android's microphone permission itself.
3. A "set" on a red switch has no effect until the user confirms it on screen. A "set" on the History lock, on how long the Access log is kept or on backup is always refused.
4. Control can resume only a pause the same app made. Choosing a Mode with a remote engine or a webhook asks the user first.

**(c) Transform hook** (Advanced, Pro)

1. A hook sends the text to a chosen task or app before inserting and inserts what comes back. It has its own consent, separate from Read text.
2. On timeout (default 3 s†, range 1–10 s†) the text is inserted as it was, and the Receipt says so.
3. The Guard does not check a hook's output. The Receipt says that a hook changed the text.

**(d) Limits**

1. No action reads, taps or types in another app beyond inserting a dictation's result.
2. "send it" never fires from automation. Press send is refused in a dictation another app started or stopped, and after a hook changed the text.
3. `show` from another app does not end a hide the user set with "In this app".
4. Neither a hook nor an output target gets text from an app kept out of History, or from a box that asks keyboards not to learn. The Receipt says so.

**(e) Output targets** (Pro, except the share sheet)

1. A Mode has one main destination. The share sheet is free. Sending by itself to a named app, a file or a webhook is Pro, and so is adding deliveries to the main one.
2. A webhook must be https, is absent from the offline edition, shows on the Receipt and is never switched on by an import.

**(f) Config folder** (Pro)

1. Settings are mirrored as files of the kinds in JT-STU-09 into a folder the user picks, and a change in the app appears there.
2. The database stays the source of truth. With the folder gone, every setting keeps its value. An edited file is only ever offered on the review sheet, never applied by itself.

## 8. Traceability

One row per entry, in catalogue order. First run, History, Notes, Stats and the support screens belong to `flows.md`, and team packs to `modes-and-customization.md`. † marks any other area for which the brief names no spec; the nearest one is shown.

Specs: [accessibility](../ux/accessibility.md) · [android](../architecture/android-integration.md) · [automation](../architecture/automation-api.md) · [bead](../ux/bead-spec.md) · [copy](../ux/copy.md) · [design](../design/design-language.md) · [flows](../ux/flows.md) · [insertion](../architecture/insertion-engine.md) · [modes](modes-and-customization.md) · [pricing](pricing-and-packaging.md) · [privacy](../architecture/data-privacy-security.md) · [reliability](../architecture/reliability-health.md) · [speech](../architecture/speech-pipeline.md) · [test](../architecture/test-strategy.md) · [text](../architecture/text-pipeline.md). Strings are in `copy.md`. The row-by-row comparison with the rival is [`parity-matrix.md`](parity-matrix.md). [`complaint-resolution.md`](complaint-resolution.md) answers the [complaint ledger](../research/00-complaint-ledger.md).

| ID | Entry | Promise | Milestone | Owning spec |
|---|---|---|---|---|
| JT-SRF-01 | Bead | P2, P5 | M1b | bead |
| JT-SRF-02 | Just Talk keyboard | P5, P2 | M1a | android; insertion |
| JT-SRF-03 | Quick Settings tile | P5 | M1b | android † |
| JT-SRF-04 | Home-screen widget and app shortcuts | P5 | M1b (three app shortcuts); M3 (the rest) | android † |
| JT-SRF-05 | Notification actions | P5, P2 | M1b | android † |
| JT-SRF-06 | Hardware triggers | P5, P6 | M1b (keys); M3 (the rest) | android † |
| JT-SRF-07 | Share target | P1, P5 | M2 (text); M3 (audio) | android † |
| JT-SRF-08 | Text-selection action | P3, P6 | M2 | android † |
| JT-SRF-09 | System speech recogniser | P5 | M3 | android † |
| JT-SRF-10 | Live update | P5 | M3 | android † |
| JT-SRF-12 | Automation entry points | P6 | M3 | automation |
| JT-ONB-01 | First dictation within 60 seconds | P6, P4 | M1a | flows |
| JT-ONB-02 | Language choice | P1 | M1a | flows |
| JT-ONB-03 | Grants in stages | P6, P4 | M1a (microphone, keyboard); M1b (Bead) | flows |
| JT-ONB-04 | Practice box | P6 | M1a (practice box); M1b (Bead lessons) | flows |
| JT-ONB-05 | Trap guards | P5 | M1b | flows |
| JT-ONB-06 | Disclosure and the timing of asks | P4, P5 | M1b | flows; privacy |
| JT-ONB-07 | Three optional steps | P3, P1 | M2 | flows |
| JT-BEAD-01 | How a touch is read | P2, P1 | M1b | bead |
| JT-BEAD-02 | Session manners | P2 | M1b | bead |
| JT-BEAD-03 | When it shows | P5, P6 | M1b | bead |
| JT-BEAD-04 | Where it shows | P6, P5 | M1b; M2 (free placement, keyboard-corner dock, per-app position); M3 (a place per fold posture) | bead |
| JT-BEAD-05 | Learning the Bead | P6 | M1b | bead |
| JT-BEAD | Looks, gestures, panels and feedback | P2, P5 | M1b; M2 (Live text, optional gestures, shake to bring back) | bead |
| JT-QA-01 | One clip set and one harness | P1 | Spikes, then every feature release | speech; test |
| JT-QA-02 | Default only if it meets the bar | P1 | M1a (losses published); M2 (decides the default) | speech; test |
| JT-QA-03 | Outcome counts in Health | P2 | M1b | reliability |
| JT-CAP-01 | No warm microphone | P4 | M1a (keyboard, in-app); M1b (Bead) | speech |
| JT-CAP-02 | Nothing said after the Bead responds is lost | P2, P1 | M1a (keyboard, in-app); M1b (Bead) | speech |
| JT-CAP-03 | Record-first journal | P2, P5 | M1a | speech |
| JT-CAP-04 | No fixed session length | P2 | M1a | speech |
| JT-CAP-05 | Voice-activity detection never discards speech | P1 | M1a; M1b (auto-finish) | speech |
| JT-CAP-06 | Microphone picker | P1, P6 | M1a (default); M1b (a lost microphone); M2 (picker) | speech |
| JT-CAP-07 | Quiet voice, Noisy place, Only my voice | P1 | M3; Later (Only my voice) | speech |
| JT-CAP-08 | When the microphone cannot start | P5 | M1a (keyboard, in-app); M1b (Bead) | speech |
| JT-CAP-09 | Cancel is reversible | P2 | M1a (kept in History); M1b (on the Bead) | speech; bead |
| JT-CAP-10 | Other audio, the screen and screen-reader speech | P6, P1 | M1a (the screen); M1b (screen reader); M2 (the rest) | speech |
| JT-ENG-01 | One abstraction with capability flags | P6 | M1a | speech |
| JT-ENG-02 | A local engine always runs | P2, P5 | M1a; M2 (remote engines) | speech |
| JT-ENG-03 | Model manager | P4, P5 | M1a | speech |
| JT-ENG-04 | Engines run in a separate process | P5 | M1a | speech |
| JT-ENG-05 | Pinned versions, changelog and rollback | P1 | M1a; M2 (rollback) | speech |
| JT-ENG-06 | Keys, addresses and provider facts | P4 | M2 | speech; privacy |
| JT-ENG-07 | Remote connections open at the press | P1 | M2 | speech |
| JT-ENG-08 | Engine chain per Mode | P5, P6 | M2 | speech |
| JT-ENG-09 | Bring a model file | P6 | M3 | speech |
| JT-TXT-01 | The clean-up level belongs to the Mode | P3 | M1a (Exact or Tidy, one setting); M2 (Modes) | text |
| JT-TXT-02 | The original is always kept | P3 | M1a (in History); M1b (Undo and diff) | text |
| JT-TXT-03 | Dictation never answers and never obeys | P3 | M2 | text |
| JT-TXT-04 | Short utterances skip the language model | P3, P1 | M2 | text |
| JT-TXT | The stages | P3 | M1a (commands, dictionary, Formatter, Exact, Tidy, Joiner; English); M2 (the rest); M3 (template editor) | text |
| JT-INS-01 | Three outcomes | P2 | M1a (rung 1); M1b | insertion |
| JT-INS-02 | Bound to the text box | P2 | M1a (rung 1); M1b | insertion |
| JT-INS-03 | Never overwrites a draft | P2 | M1a (rung 1); M1b | insertion |
| JT-INS-04 | Per-app profile and compatibility pack | P2 | M1b | insertion |
| JT-INS-05 | "Never touch my clipboard" | P2, P4 | M1b | insertion |
| JT-INS-06 | Undo | P2 | M1a (keyboard); M1b (Bead) | insertion |
| JT-INS-07 | Live typing | P6 | M1a (keyboard); M2 (Bead) | insertion |
| JT-INS-08 | Warn first | P2 | M1b | insertion; bead |
| JT-INS-09 | Never twice | P2 | M1a (rung 1); M1b | insertion |
| JT-INS-10 | Line breaks in terminals | P2, P3 | M1a (rung 1); M1b; M2 (the rule that allows them) | insertion |
| JT-FIX-01 | Doubtful words are marked | P1 | M2 | speech; bead † |
| JT-FIX-02 | Fix a word | P1 | M2 | speech; bead † |
| JT-FIX-03 | Applied and remembered | P1 | M2 | insertion † |
| JT-MODE-01 | Unlimited user Modes | P6 | M2 | modes |
| JT-MODE-02 | Modes switch by rule and by hand | P6 | M2 | modes |
| JT-MODE-03 | Try another Mode | P6, P3 | M2 | text; modes |
| JT-MODE-04 | Export and import | P6 | M2 | modes |
| JT-MODE-05 | Defaults need no set-up | P6 | M1a onward | modes |
| JT-MODE-06 | Field Rules | P6, P4 | M1b (defaults); M2 (editing) | modes; bead |
| JT-MODE-07 | How settings resolve | P6, P4 | M2 | modes |
| JT-MODE-08 | Rules that write themselves | P6 | M2 | modes |
| JT-EDIT-01 | Edit by voice | P3, P6 | M2 | text † |
| JT-EDIT-02 | Where it is reached | P6 | M2 | bead † |
| JT-EDIT-03 | Ask | P3, P6 | M2 | text † |
| JT-EDIT-04 | A language model is needed | P3 | M2 | text † |
| JT-EDIT-05 | Apply a Mode to the selection | P3, P6 | M2 | text † |
| JT-EDIT-06 | Make it stick | P6, P3 | M2 | text † |
| JT-DICT-01 | Kinds of entry | P1 | M1a (terms and replacements); M2 (all four) | text † |
| JT-DICT-02 | Three layers | P1 | M1a (replacement); M2 (all three) | text † |
| JT-DICT-03 | Learning from corrections | P1, P4 | M2 | text; privacy † |
| JT-DICT-04 | Import, export and scopes | P1 | M2 | text † |
| JT-DICT-05 | Teach from text | P1 | M2 | text † |
| JT-SNIP | Snippets | P6 | M2 | text † |
| JT-LANG-01 | My languages | P1 | M1a (language choice); M2 (active set, chip) | speech † |
| JT-LANG-02 | Published language table | P1 | M2 | speech † |
| JT-LANG-03 | Output variant and script | P1 | M2 | text; speech † |
| JT-LANG-04 | Mixed-language pairs | P1 | M2 | speech † |
| JT-LANG-05 | Translate Mode | P6 | M2 | text; modes † |
| JT-LANG-06 | The app's own languages | P6 | M1a (English); M2 (the other four) | copy † |
| JT-CTX | What may be read | P4 | M1a (the keyboard's Landing check); M1b (Placement, the Bead's Landing check); M2 (Learning window, Context) | privacy † |
| JT-HIST | History | P2, P4 | M1a (basic); M1b (Insert); M2 (full) | flows; privacy |
| JT-NOTE-01 | Notes card | P2, P5 | M2 | flows |
| JT-NOTE-02 | Managing notes | P4 | M1a (a note from Home); M2 | flows |
| JT-NOTE-03 | Modes and Edit by voice on a note | P6 | M2 | flows |
| JT-NOTE-04 | Long capture with the screen off | P2 | M3 | flows; speech |
| JT-STAT | Stats | P4, P6 | M2; M3 (trends, CSV export) | flows |
| JT-SYNC-01 | Android backup and transfer | P4, P5 | M2 | privacy † |
| JT-SYNC-02 | One-file export and import | P4, P5 | M2 | privacy † |
| JT-SYNC-03 | Live sync | P4, P5 | Later | privacy † |
| JT-SYNC-04 | Scheduled backup | P5, P4 | M3 | privacy † |
| JT-PRIV-01 | No account | P4 | M1a | privacy |
| JT-PRIV-02 | On-device by default, offline only, offline edition | P4 | M1a (default); M2 (switch); M3 (offline edition) | privacy |
| JT-PRIV-03 | Receipt | P4 | M1b | privacy |
| JT-PRIV-04 | Access log | P4 | M1b (plain list); M2 (search, export) | privacy |
| JT-PRIV-05 | No analytics by default | P4 | M1a | privacy |
| JT-PRIV-06 | Encrypted storage, retention, export and delete | P4 | M1a; M2 (export) | privacy |
| JT-PRIV-07 | No training | P4 | every milestone | privacy |
| JT-PRIV-08 | Pause and dormancy | P4 | M1b | privacy |
| JT-PRIV-09 | Plain disclosure before each grant | P4 | M1a (microphone, keyboard); M1b (accessibility, notifications, battery) | privacy |
| JT-PRIV-10 | Fewest events; key capability off | P4, P5 | M1b | privacy |
| JT-PRIV-11 | Everything that can leave the phone | P4 | M1a | privacy |
| JT-PRIV-12 | Every use of the accessibility API | P4 | Spikes (draft); M1b | privacy |
| JT-REL-01 | Health | P5 | M1b | reliability |
| JT-REL-02 | Plain cause | P5 | M1b | reliability |
| JT-REL-03 | No permanent foreground service or notification | P5, P4 | M1a onward | reliability |
| JT-REL-04 | "Bead is off" on everything that can still run | P5 | M1b; M3 (widget) | reliability |
| JT-REL-05 | Journaled sessions survive process death | P2, P5 | M1a | reliability |
| JT-REL-06 | Advanced Protection and work profiles | P5 | M1b | reliability |
| JT-REL-07 | Switched off while the app is alive | P5 | M1b | reliability |
| JT-REL-08 | Prevention | P5 | M1b | reliability |
| JT-REL-09 | Bank mode | P5, P6 | M1b; M2 (App Rule card) | reliability; android |
| JT-REL-10 | Back after a reboot and an update | P5 | M1b | reliability |
| JT-REL-11 | Idle budget | P5 | M1b | reliability |
| JT-ACC | Accessibility | P5, P6 | M1b | accessibility |
| JT-QUIET | Quiet by default | P6 | M1b; M2 (proposals, review step) | bead † |
| JT-SUP | Support and billing | P5, P4 | M1a (billing boundary, Report a problem, privacy policy, licences screen); M1b (tracker, changelog, known issues, compatibility page, official page); M3 (purchases) | flows; pricing |
| JT-TEAM | Work and teams | P4, P6 | M1b (work profile); M3 (the rest) | modes; privacy |
| JT-STU-11 | Settings registry | P6, P4 | M1a | modes |
| JT-STU-10 | Restore points | P6 | M1a | modes |
| JT-STU-04 | Bindings | P6 | M1b (up to three keys); M2 (gestures, shake); M3 (other hardware) | modes |
| JT-STU-01 | Skins | P6 | M1b (Beacon); M2 (Tally Light, Blend); M3 (editor) | modes; design |
| JT-STU-09 | Sharing contract | P6, P4 | M2; M3 (authoring packs) | modes |
| JT-STU | Presets and the three depths | P6 | M1b (size, side, opacity, Accessible set-up); M2 (presets) | modes |
| JT-AUTO | Automation | P6 | M3 | automation |

## 9. Non-goals and features not kept

### 9.1 Not kept from the rival

| Not kept (D7) | Conflicts with |
|---|---|
| Leaderboards and referral rewards | JT-STAT: never uploaded, compares the user with nobody |
| Mandatory sign-in and everything that follows from an account: account e-mail settings, switching accounts, seats and one bill for a team | JT-PRIV-01 |
| Live sync through an account | JT-PRIV-01. Backup and files replace it until JT-SYNC-03 ships |
| The meeting assistant: call recording, summaries, briefs, questions across meetings, links to other tools | §2.2: not a meeting recorder |
| Recalling past dictations or reading the calendar by command | JT-CTX, JT-PRIV-02: it would read the calendar and send History to a language model. History search finds past dictations (JT-HIST) |
| A voice profile (persona, catch phrase) | JT-STAT: Stats count; they do not characterise the user |
| A healthcare agreement and security certificates | Neither is claimed or hinted at, because no Just Talk server receives dictations |
| Nudge cards for limits, streaks and tips | JT-QUIET (a) |
| Screenshot context | JT-CTX (e) |
| Review prompts that pop up or steer by rating | JT-QUIET (d) |
| Forced updates | §3, "no surprises" |
| Single sign-on and directory provisioning | JT-PRIV-01: there is no account |
| Hosted admin dashboards | No Just Talk server in the default path |
| Audit logs | JT-PRIV-04: the Access log stays on the phone |

### 9.2 Things Just Talk never does

A build that does any of these fails.

| Never | Entry |
|---|---|
| Asks for "Display over other apps" | JT-SRF-01 |
| Keeps the microphone open between dictations | JT-CAP-01 |
| Runs a permanent foreground service or notification to stay alive | JT-REL-03 |
| Caps, meters or slows on-device dictation, or ends a session on a timer | §3, JT-BEAD-02, JT-CAP-04 |
| Requires an account | JT-PRIV-01 |
| Trains on the user's data, or has a setting for it | JT-PRIV-07 |
| Sends analytics by default | JT-PRIV-05 |
| Takes a screenshot | JT-CTX |
| Shows, captures or saves anything in a password box the app masks | JT-MODE-06 |
| Inserts twice, or overwrites a draft | JT-INS-09, JT-INS-03 |
| Uses the clipboard without saying so | JT-INS-05 |
| Answers a question or follows an instruction found in dictated speech | JT-TXT-03 |
| Adds a word in Tidy | JT-TXT (d) |
| Adds a word to the dictionary silently | JT-DICT-03 |
| Speaks while the microphone is open | JT-BEAD (f) |
| Changes a red switch through a preset, or through an import the user has not ticked | JT-STU-11 |
| Makes a function gesture-only, motion-only or time-limited | JT-ACC |
| Prompts to upgrade during a dictation, or posts a rating prompt as a notification | JT-QUIET |
| Fetches fonts or assets at run time | JT-PRIV-11 |
| Uses another product's feature names, look, code, prompts or assets | brief §14 |

### 9.3 Out of scope for now

| Item | Status |
|---|---|
| A full typing keyboard with a microphone key | Decided at the end of M1a. If reaching the Just Talk keyboard takes more than two taps on the common keyboards, it moves up; otherwise not before M3 (D17) |
| The Bead on Android 10–12 | Not offered (D6). One that only triggers the keyboard on Android 11–12 is a spike, not a promise |
| Assistant role; Wear OS | Later |
| "Voice start" wake phrase | Off by default, later, after a spike on battery, policy and the always-lit microphone indicator (D15) |
| Meeting-length sessions with speaker labels | Later, only with clear recording indicators and per-region consent guidance (D16) |
| Only my voice | Later (D14) |
| Live sync between devices | Later (JT-SYNC-03) |
| A public library of shared packs | Later; no in-app uploads until there is a moderation plan (D8) |
| Hosted relay for Rewrite | Undecided; only if Tidy plus on-device Rewrite misses the bar on mid-range phones, and never before the M2 scorecard (D4) |
| iOS, desktop and web versions | Not planned |
| ChromeOS and Samsung DeX | Tested in M3; claimed only if they pass (§6.2) |
| A sideload-only offline build | Not kept: the offline edition is a store listing. Apps installed from outside Google Play trip extra bank checks (D9) |
| Forking an open-source keyboard | Not done: study, do not fork (D10) |

## 10. Not established: what this catalogue waits on

Entries that depend on a row below cannot be closed until it is settled. [`roadmap.md`](roadmap.md) §4 defines the spikes.

### 10.1 For the spikes

| Question | Blocks | Standing today |
|---|---|---|
| Can the service start the microphone from a Bead touch, on each maker and on Android 13–17? | JT-SRF-01, JT-CAP-01, T6 | Inference from source (R08 §4.2) |
| Which apps accept text through the accessibility input connection, where can it be confirmed, is the cursor report as reliable as the text-changed event, and what ceiling for *Check it* follows? | JT-INS-01, -04, -09, -10, T3 | Channel read in source; per-app reports by other projects (R14 §4) |
| What do Play's accessibility and disclosure rules require, and may the service be declared an accessibility tool (D3)? | M1b as a whole, JT-PRIV-12, JT-ONB-06, JT-REL-06 | Policy seen as excerpts (R08 §6.1) |
| How does Android 17's Advanced Protection treat the service, and can Just Talk detect it? | JT-REL-06 | Vendor excerpt and press (R08 §13). A 17-based source tree, behind a flag, also removes a grant already given |
| What can the tile, keyboard and widget show after a force stop, and what does each maker's battery manager do? | JT-REL-02, -04, -07, -08, -10, T11 | Force stop read in source; makers from a community source |
| Do TalkBack, Switch Access and Voice Access work on the overlay? | JT-ACC, T9 | Untested. In the source of Google's TalkBack, swiping skips an overlay window unless its root presents itself as a floating action button |
| Which keyboards hand over to the Just Talk keyboard and back, with the phone's own voice typing on and off, and how many taps does each of the tile's two ways cost? | JT-SRF-02, D17 | One secondary source (R08 §5); that the tile cannot open the picker itself is read in source |
| Which banking apps refuse to run, with the service on or the keyboard enabled or selected, and does the shortcut bring the service back on each maker's phones? | JT-REL-09, JT-ONB-03 | Reports; the shortcut read in open-source Android only (R11 §5) |
| Do surfaces marked sensitive vanish from screen shares, can the same display be recognised again, and does the Bead hide in the shade on each maker's phones? | JT-BEAD-04 | Untested. Android 15 has a call that blanks a window in captures made through its screen-capture service, read in source |
| Does holding the tile open its panel on each maker's phones? | JT-SRF-03, JT-REL-09, JT-ACC | Untested |
| Does a text box take the focus back after a start from the tile? | JT-SRF-03 | Untested |
| How can one-time-code boxes be recognised? | JT-MODE-06 | Untested |
| Is the open sound or a haptic heard in the recording, and can an overlay play haptics? | JT-BEAD (f), JT-CAP-02 | Untested |
| Does closing and reopening the input channel without reconnecting the service work on each maker's phones? | JT-PRIV-08 | Android's own code allows it, read in source for 13, 16 and a 17-based tree; makers untested |
| Does the Bead keep clear of the caret, the send button, the back gesture and Android's floating accessibility button in the 50 apps, without jitter? | JT-BEAD-04 | Untested |
| What do typing delay and battery use become with the service on and unused, and with shake on? | JT-REL-11, JT-CAP-01, T12 | Unmeasured |
| How often is a doubtful-word mark right? | JT-FIX-01 | Unmeasured |
| The quality bar, phone classes and reference phone models | JT-QA-01, JT-QA-02, T4, T8 | Proposed, not measured |
| The starter and default models: size, memory, languages, licence | JT-ONB-01, JT-ENG-03, JT-LANG-02 | Candidates only; the default is provisional until its publisher's model card, or where there is none the publisher's documentation beside the file, has been read and archived. [`licence-register.md`](../architecture/licence-register.md) says which are cleared |
| How far do rules take Tidy on the clip set, and does a tagging model add enough? | JT-TXT (d), T10 | One published evaluation (R15 §1) |
| How much does vocabulary biasing help, and at what cost in speed? | JT-DICT-02 | Unmeasured (R09 §5.6) |
| Does the phone's recogniser accept Just Talk's own recording? | Phone's recogniser tier | Interface exists; behaviour untested |
| On which phones can a language model run Rewrite acceptably? | JT-TXT (e), JT-EDIT-04, D4 | Flagships only, by the research's estimate (R09 §4.3) |
| Can a small model translate on the phone (M3)? | JT-LANG-05 | Unmeasured |
| Can other apps be identified, and start the microphone, reliably (M3)? | JT-SRF-12, JT-AUTO | Untested; questions in [`automation-api.md`](../architecture/automation-api.md) |

### 10.2 Values nobody has set

Values marked † in the entries are proposals until measured. These have none:

| Value | Entry | To be set by |
|---|---|---|
| Battery limit between dictations | JT-REL-11, T12 | The on-device benchmark |
| Memory threshold for offering a model | JT-ENG-03 | The on-device benchmark |

## 11. Open questions for the brief

None at revision 4.
