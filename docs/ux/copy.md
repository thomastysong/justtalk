# Voice, tone and interface copy

**Status:** follows design brief revision 4; not built and not tested on a phone.
**Owner document:** the design brief, [`../00-design-brief.md`](../00-design-brief.md). Where this file and the brief disagree, the brief wins.
**Read this if you are…** adding or changing a string; placing words on a screen; translating; writing copy checks; or writing the store listing and the Play declaration.

It holds the voice rules, glossary, English source strings with their keys, what a screen reader hears, notifications, number and time formats, and a draft store listing.

- **Nothing was tested on a device.** Strings that depend on what Android or a phone maker does carry a standing label (§1.3).
- **The name is not cleared** (brief D0). Every string with "Just Talk" may change. Keys do not contain the name.
- **This document owns** the copy rules `JT-COPY-01` to `-12` and the string keys. String keys are not feature IDs.

---

## 1. How to read this document

### 1.1 Keys and placeholders

A key is lower case, dot-separated, and reads surface → component → purpose: `kept.reason.no_box`. It never changes once shipped; its text can.

Placeholders are in braces. The build fills them; a translator moves them but never translates or deletes them.

| Placeholder | Filled with | Rule |
|---|---|---|
| `{app}` | The other app's label, as the phone shows it | Never translated or shortened. Every string with `{app}` has a twin for when no label is available: "this app", or "this page" in a browser. |
| `{provider}` | A provider's name from the engine list, or "your own server" | Never a host name or address. |
| `{host}`, `{place}` | An address or folder the person set up | Automation (§4.24) and team packs (§4.20). On the Move card, `{place}` is the Bead's position. |
| `{engine}` | A model or engine name | From the model manifest. |
| `{mode}`, `{language}`, `{lang}` | Mode; language in the interface language; two-letter code | Built-in Mode names are translated. A person's own are not. |
| `{count}`, `{chars}` | Whole numbers | Need plural forms (§7.1). |
| `{total}`, `{n}` | Whole numbers | `{n}` is a bare countdown digit. |
| `{duration}`, `{seconds}` | A length of time (§7.3) | |
| `{time}`, `{day}`, `{date}` | §7.4 | |
| `{size}`, `{memory}`, `{percent}`, `{price}` | From the manifest, the download or Google Play | Never typed by hand (JT-COPY-11). |
| `{maker}`, `{mic}` | The phone brand; the microphone in use | Twins: "this phone"; "the microphone". |
| `{list}` | Language names | Joined in the interface language's own way. |
| `{word}` | The person's own word | In the "your words" typeface, inside the locale's quotation marks. |
| `{name}`, `{value}`, `{result}` | A pack, setting, version, key or outcome | The note on the string says which. |
| `{reason}`, `{retention}`, `{done}` | A reason from the list named on the string; the retention setting spelled out; the amount downloaded | |
| `{credit}`, `{licence}`, `{changes}` | A model's credit, its licence, and what was done to its file | From the licence register. |

Example values in the tables ("Groq", "Messages", "15:20") are not fixed text.

### 1.2 Who owns a string's wording

**B** in the notes column means that the brief uses these words: change the brief first. Every other string is owned here, and the artboards follow it. §11 records any artboard text that still differs. A caption that explains a drawing, such as "One tile, in four of its states", is not a string.

### 1.3 Standing of platform claims

| Label | Meaning |
|---|---|
| **verified at source** | The research read the platform source code that decides this. |
| **vendor documentation** | The research read an official page, often only as a search excerpt. |
| **to prove in a spike** | An inference, a community report or a press report. The string is provisional. |
| **not established** | The research has no fact. The string must not ship until someone supplies one (§10). |

"Research 08 §4.2" means section 4.2 of the file in `../research/` whose name starts with 08.

### 1.4 Copy rules (JT-COPY)

| ID | Rule | Sub-item of |
|---|---|---|
| JT-COPY-01 | Every string uses the glossary in §3. A word from §3.5 fails the build. | Brief §3, §14 |
| JT-COPY-02 | "Listening" is shown or spoken only while the recorder is delivering audio. Before that the word is "Starting…". | Brief §6.1, JT-CAP-02 |
| JT-COPY-03 | Every finished dictation is reported with exactly one outcome: Inserted, Check it, Kept, Cancelled or Problem. If its text was sent elsewhere by design, it says where instead: Copied, Saved to Notes or Sent to ‹name›. A dictation with no words, or with none left after clean-up, has no outcome (§4.3). | Brief §3, §6.3, JT-INS-01 |
| JT-COPY-04 | Where audio went is said in the brief's three forms and no other: "On this phone", "Sent to ‹provider›", "Handled by ‹name›" (the phone's own recogniser). | Brief §3, JT-PRIV-03 |
| JT-COPY-05 | Every error names who is responsible: the phone, the app you were typing in, your provider or key, Google Play, or Just Talk. | JT-SUP |
| JT-COPY-06 | A card opened by the Bead has a title that says what is wrong, at most one line of detail, and one main button. Other buttons are text buttons; on the *Kept* card they are tonal (§4.9). | Brief §6.5 |
| JT-COPY-07 | While the microphone is open Just Talk gives a screen reader nothing to speak. | Brief §6.6 |
| JT-COPY-08 | No string about Pro, price or rating appears on the Bead, its panels, a notification, or a screen reached while a dictation is running or has just failed. | JT-QUIET |
| JT-COPY-09 | The accessibility disclosure, the listing paragraph and the Play declaration are generated from the JT-PRIV-12 table. | JT-PRIV-12 |
| JT-COPY-10 | No string names another dictation or keyboard product, uses the hype list (§3.5), or has an exclamation mark. | Brief §12, §14 |
| JT-COPY-11 | Sizes, speeds, prices, limits and retention periods come from the manifest, a measurement, Google Play or the settings registry. | JT-ENG-03, JT-STU-11 |
| JT-COPY-12 | A Pro feature shows "Pro" on its own row from the first build it appears in, and nothing else on that screen sells. | Brief §15 |

---

## 2. Voice principles

The brief (§12): plain and candid. Say what the microphone is doing, where audio went and what failed. No hype. The "don't" examples were written here as contrast; none is taken from a product.

| # | Principle | Do | Don't |
|---|---|---|---|
| V1 | **Say what the microphone is doing.** | "Starting…" until the first audio arrives. "Paused. The microphone is closed." | "Listening" while a headset is still connecting. "Processing…" |
| V2 | **Say where the audio went.** | "On this phone" · "Sent to Groq with your key" | "Processed securely" · "Handled in the cloud" |
| V3 | **Say what happened to the words.** An outcome word and, unless Inserted, a reason. | "Kept for you. This page did not accept the text." | "Could not complete your request." |
| V4 | **Name who is responsible.** | "Groq did not accept your key." · "This is a Just Talk fault. Your audio is safe in History." | "Microphone error." · "Network problem. Try again later." |
| V5 | **One problem, one main button.** | "The microphone is switched off." + **Open Quick Settings** | Three paragraphs and two equal buttons. |
| V6 | **The person speaking is never the fault.** | "Still there?" · "No sound from the microphone", only when none reaches Just Talk. | "You didn't say anything." · "Please speak clearly." |
| V7 | **Use the plain word.** | "text box" · "cursor" · "accessibility access" · "keyboard" | "field" · "caret" · "accessibility service" · "IME" |
| V8 | **Give the number.** | "safe for 24 hours" · "0.4 s" | "saved for a while" · "instantly" |
| V9 | **Claim only what was checked.** | "Inserted" when the app itself showed the change. Otherwise "Sent to Messages. It did not confirm." | "Inserted" because Just Talk sent it. "Works in every app." |
| V10 | **No hype, no celebration.** | "Inserted" · "It can delete, but it cannot write a word you did not say." | "Nailed it" · "Clean-up that works like magic" |
| V11 | **Say the cost before the person agrees.** | "This replaces what you had copied." | Naming the cost on a later screen. |
| V12 | **Money and ratings wait their turn.** | "Pro" on the row that is Pro. The price on the Pro page. | A banner after a dictation. |

### 2.1 Mechanics

- **Sentence case** everywhere. Coined names (Bead, Mode, App Rule, Receipt, Health), the plain names in §3.2 and outcome tags keep their capital.
- **Full stops** end sentences. Titles, buttons, chips, tags and labels have none. No exclamation marks.
- **Ellipsis** (one character) has two uses: "Starting…", and an item that opens a further choice ("Hide…").
- **Person.** "You" for the person. "Just Talk", third person, wherever access, data or blame is described. "We" only for the people who make it ("We check these again after system updates"). "I" and "my" only inside a choice the person makes ("Until I turn it back on").
- **Contractions** are fine in chips and status lines. Disclosures and money use full forms ("does not").
- **Buttons** start with a verb and name the thing. "Yes" answers only a learned-rule offer (JT-MODE-08) and "Is this your own screen?" (brief §6.4). "OK" is not used.
- **The second choice.** "Not now" if the offer stays available, every first-run step included; "Cancel" to abandon something started; "No thanks" for the rating ask only; "Dismiss" on the Ask card only (JT-EDIT-03). "Later" and "Maybe" are not used.
- **Other apps** are `{app}`. Design files use generic names ("Messages", "Mail", "Bank"), never a real brand.
- **"Just"** never makes something sound easy ("just tap"). "Just now" as a time is allowed.

---

## 3. Glossary

### 3.1 Coined names

Each is introduced once per surface with plain words beside it.

| Name | First-mention form | Never call it |
|---|---|---|
| **Bead** | "the Bead, a floating mic button beside your keyboard" | bubble, orb, dot, widget, overlay |
| **Mode** | "a Mode: a named way of writing" | style, profile, template, preset |
| **App Rule** | "an App Rule: what Just Talk does in one app" | exception, automation |
| **Receipt** | "the Receipt: where your audio and text went" | report, log, details |
| **Health** | "Health: is Just Talk working, and how to fix it" | diagnostics, troubleshooting, doctor |

"Just Talk" and "Bead" are never translated. Mode, App Rule, Receipt and Health are, with one translation each per language. The Bead's spoken label is "Just Talk, dictate".

### 3.2 Plain names

| Name | What it is | Notes |
|---|---|---|
| **Home**, **History**, **Modes**, **Words**, **Bead** | The five destinations | |
| **Settings** | Opens from all five | Engines and models · Languages · Ways in · Theme · Privacy and data · Stats · Health · Automation · Backup · Advanced · Pro and about |
| **History** | Every dictation, with audio, original and result | Never "transcripts" or "recordings". |
| **Live text** | Words shown while you speak | |
| **Words** | Dictionary and snippets | "saved to Words" |
| **Notes** | Notes kept in Just Talk | |
| **Just Talk keyboard** | The voice keyboard that needs no accessibility access | Always all three words. |
| **Stats** | Counts kept on the phone | Opens from Settings. Apps with no History here count as "Other". |
| **Access log** | Every read of a text box, with app, class and reason | Capital A only. |
| **Bank mode** | One tap that switches accessibility access off (JT-REL-09) | Capital B only. The sheet says "Switch off for your bank", the tile "Off for your bank". Never "pause": Pause is the switch in Privacy, and it leaves the access on. |
| **Presets**, **skins** | Whole-experience packs; looks for the Bead | Lower case in sentences. |

### 3.3 Fixed sets

Closed lists. A string may not invent a member.

| Set | Members, exactly |
|---|---|
| Clean-up levels | Exact · Tidy · Rewrite · Custom |
| Outcomes | Inserted · Check it · Kept · Cancelled · Problem. On a card and in a notification, Kept reads "Kept for you". |
| Sent elsewhere by design | Copied · Saved to Notes · Sent to ‹name› (the app, file or address). None of them is a failure. |
| Where audio went | On this phone · Sent to ‹provider› · Handled by ‹name› |
| Built-in Modes | Everyday · Word for word · Clear · Message · Email · Note · Translate · Technical · Brief an AI |
| Gestures on by default | Tap · Hold · Drag. In sentences: "hands-free" and "hold to talk". |
| Hold targets | Cancel · Keep listening |
| Hide choices | For an hour (or the length set in Bead › Behaviour) · In this app · Until I turn it back on |
| Where the Bead shows | Everywhere · Only in apps I choose · Only when I call it |
| When idle | Stay · Shrink · Tab |
| How long a manual Mode choice lasts | This once · Until I leave · Always |
| What may be read | Placement · Landing check · Context · Learning window |
| Guard profiles | Faithful · Transform · Off. The word "Guard" is not shown. |
| Engine tiers | On this phone · Your keys · Phone's recogniser. No string exists for a hosted tier (D4). |
| Automation grants | Control · Read text · Change settings |
| Built-in skins | Beacon · Tally Light · Blend |
| Presets | Simple · Standard · Quiet · Readouts · High-visibility · Left-handed · Accessible |
| Responsible parties | the phone · the app you were typing in · your provider or key · Google Play · Just Talk |

### 3.4 Internal names and what the interface says

| Internal name | The interface says |
|---|---|
| The five looks: Ready, Listening, Working, Done, Needs you | The same ordinary words, as status text (brief §3). A *Needs you* card shows its own title instead. |
| Field, focused field | "text box"; "a text box is active" |
| Field Rules | "Kinds of text box" |
| Landed | "Inserted" |
| Guard | "Checks" |
| Joiner | "spacing and capitals" |
| Journal | "saved as you speak" |
| Rung, ladder | "Typed in by" |
| Accessibility input connection | "Direct input" |
| Accessibility service | "accessibility access" (what you grant); "Just Talk" (what acts) |
| IME, input method | "keyboard" |
| Overlay, panel, strip, card, pill, pip, half-sheet | Not named |
| Tab | "the small tab"; "Tab" as a choice in When idle |
| Session | "dictation" |
| Caret | "cursor" |
| LLM | "language model" |
| VAD, end-pointing | "a pause"; "Finish by itself after a pause" |
| Earcon | "sound" |
| Force stop, unbind, exit record | "was stopped"; "was switched off" |
| Red switch, foreground service | Not named |

### 3.5 Words never used

**Retired Just Talk names**

| Never | Say instead |
|---|---|
| Shelf · Ribbon · Lab · Studio | History · Live text · Advanced · Bead or Presets |
| Talk Keyboard | Just Talk keyboard |
| Verbatim | Exact (level) · Word for word (Mode) |
| Polish (level or Mode) | Rewrite (level) · Clear (Mode) |
| Landed | Inserted |
| Snooze | Hide · "Hidden until 15:20" |
| Lock (for hands-free) | Keep listening |
| Dial | The Mode chip is not named |
| Chameleon | Blend |
| Prompt (as a Mode name) | Brief an AI |

**Names the brief rules out (§14):** Flow, Flow Bar, Flow Bubble, Hub, Canto, Styles, Command Mode, Scratchpad, Polish, Prompt Engineer, Insights. The common noun "flow" is also kept out, so that the check stays simple. The language name "Polish" is allowed in language lists.

**Other products.** No interface string, store text or keyword names another dictation product, keyboard or assistant, or says "alternative to". Engine and provider names on engine screens and Receipts are the exception: they say where audio went.

**Hype, filler and false promises**

| Never | Say instead |
|---|---|
| AI-powered, smart, intelligent; "AI" for any part of Just Talk | What it does: "removes fillers and adds punctuation"; "speech engine", "clean-up", "language model". "AI" appears only in "Brief an AI". |
| magic, seamless, effortless, revolutionary, blazing, supercharge | The number, or nothing |
| instantly, in no time | The measured time, or nothing |
| securely, bank-grade, military-grade | Where it is stored and who can read it |
| "fixes your corrections", about Tidy (brief §7.3) | "Takes out ums, repeats and quick corrections" |
| "never adds a word", about Tidy | "Never writes a word you did not say" |
| "encrypted backup", about Android's | "Android's backup" |
| "works with your bank", "bank-safe", "banks can't see Just Talk" | "Bank mode switches Just Talk's access off." |
| "works in every app" | "types into the app you are using" |
| certified, compliant, HIPAA, SOC 2; any hint at a healthcare agreement or a security certificate (brief D7) | "No Just Talk server receives your dictations." |
| "Reinstall Just Talk", or uninstalling, as a fix (brief §10.2) | The steps in Health |
| "Skip", in first run | "Not now" |
| "stop listening", as something to say | "finish dictation". "Stop listening" is Voice Access's own command (brief §10.3). |
| oops, uh-oh, sorry about that; "Something went wrong" | The cause and the party responsible |
| simply, easy, easily | Leave out |
| inward (on a screen edge) | "toward the middle of the screen" |

### 3.6 Generic search words for store copy

The word people search for goes beside the coined one, once per surface, lower case, and only for something that has shipped. How often each is searched was not measured.

| Product word | Generic words beside it | Source |
|---|---|---|
| Bead | floating mic button | Brief §3 |
| (the product) | voice typing; dictation | Proposed |
| History | dictation history | Proposed |
| Just Talk keyboard | voice keyboard | Brief §3 |
| (the product) | speech to text; voice to text | Proposed |
| Words | personal dictionary; custom words | Proposed |
| Tidy | removes filler words; adds punctuation | Proposed |
| On this phone | offline; on-device | Proposed |

---

## 4. String catalogue

English is the source language. Columns: key · English text · where it appears · notes for translators. Several keys in one row share its text in order, split by "·" or "—".

How a finished dictation picks its words:

```mermaid
flowchart TD
  A[Capture stops] --> B{Cancelled?}
  B -- yes --> C["Cancelled · Recover (4.7)"]
  B -- no --> P{Did recognition fail?}
  P -- yes --> Q["Problem: a sentence from 4.10 or 4.19"]
  P -- no --> D{Any words?}
  D -- "no, but there was sound" --> N["No words found · Try again (4.3)"]
  D -- "no, and nobody spoke" --> E["Back to rest. Nothing on screen (4.3)"]
  D -- yes --> L{"Any left after clean-up?"}
  L -- no --> O["Nothing left to insert · Use original (4.3)"]
  L -- yes --> T{Meant for a text box?}
  T -- no --> S["Copied, Saved to Notes or Sent to an app (4.5)"]
  T -- yes --> F{Was text sent to it?}
  F -- no --> G["Kept for you, with one reason (4.9)"]
  F -- yes --> H{"Did the app itself show the change?"}
  H -- yes --> I["Inserted: Undo (4.5)"]
  H -- "no, and the box is proven unchanged" --> G
  H -- "nothing confirms it" --> J["Check it: Not there? Insert again (4.6)"]
```

The verdict normally comes within 0.3 s and never later than 1 s (JT-INS-09). If the clipboard was used, `done.clipboard` is added whatever the outcome.

### 4.1 The Bead at rest, and first-time labels

| Key | English text | Where | Notes |
|---|---|---|---|
| `bead.name` | Just Talk, dictate | Spoken label, in every look | **B.** Name, comma, a verb in the imperative. |
| `bead.first.tap` | Tap to talk | Beside the resting Bead, first three appearances (JT-BEAD-05); Just Talk keyboard | **B.** |
| `bead.first.finish` | Tap here again to finish | Beside Done, first hands-free dictation | "Here" is the spot first tapped. |
| `bead.first.hold` | Hold for a quick one | Once, after the first successful tap dictation; Just Talk keyboard | **B.** If the idiom fails: "Hold for a short dictation". |
| `bead.first.tab` | Search boxes get the small tab. Tap it to talk. | First time the tab shows in such a box | A handle at the screen edge, not a browser tab. |
| `bead.first.drag` | Drop it anywhere along an edge. It stays there in every app. | First drag | |
| `bead.drag.hide` | Hide… | The one drag target | **B.** |
| `bead.starting` | Starting… | In place of the timer, if the first audio is slow (JT-CAP-02) | **B.** Not the word chosen for "Listening". |
| `bead.chip` | {mode} · {lang} | Mode chip, once two Modes or languages are pinned | "Email · EN" |
| `bead.chip.by_app` | Set by {app} | Under the chip, when automation chose the Mode (M3) | |
| `bead.hidden.because` | Hidden here because: {reason} | The tile; a row in Health that shows only while the Bead is hidden | **B.** Then "Bring back". |
| `bead.hidden.bank_help` | If it refuses to open, use Bank mode. | After it, where the reason is a banking or payment app | It can happen with any bank, listed or not. |
| `bead.refused.call`, `bead.refused.call.detail` | You are in a call · Try again when it ends. | When a new dictation is refused during a phone call (JT-BEAD-02) | |
| `bead.refused.busy` | Still writing the last one | Strip with the button `working.cancel`, when the Bead is tapped while it works or a new start is refused. From M2 a hold on the Bead starts the next dictation, unless one is already waiting. | **B.** The tap itself cancels nothing. |
| `bead.display.ask` | Is this your own screen? | Title of a card that opens by itself, on the phone's own display, after the "Presenting" rule hid the Bead because another display was connected (brief §6.4, §6.5). A tablet's own screen never raises it. Asked once for each display, or each time if Android does not let Just Talk recognise it again. While it is unanswered, a new start from the tile, a key or automation asks it first. | **B.** Spoken like a Needs-you card. |
| `bead.display.detail`, `bead.display.detail.paused` | Another display is connected, so the Bead is hidden. · Another display is connected. Your dictation is paused and safe. | The line under it: the second if a dictation was running | |
| `bead.display.yes`, `bead.display.no` | Yes · No | Its answers | After Yes, a dictation it paused carries on. After No, or with no answer, the Bead stays hidden while that display is connected. After No, the person's own start from the tile or a key still works and shows the pill; a start by automation is refused, with `bead.hidden.reason.display`. |

These fill `{reason}`: no capital, no full stop.

| Key | English text | Notes |
|---|---|---|
| `bead.hidden.reason.bank`, `.payment`, `.passwords`, `.game` | banking app · payment app · password manager · game | The kinds of app hidden from the start (brief §6.4). First: **B.** |
| `bead.hidden.reason.password` | password or code box | |
| `bead.hidden.reason.no_box` | no text box is active | |
| `bead.hidden.reason.rule` | your rule for {app} | |
| `bead.hidden.reason.chosen_apps` | you chose "Only in apps I choose" | Quote the setting's name exactly. |
| `bead.hidden.reason.on_call` | you chose "Only when I call it" | "Call" means summon, not telephone. |
| `bead.hidden.reason.locked` | the phone is locked | |
| `bead.hidden.reason.video` | full-screen video, camera or game | Detection is best effort: **to prove in a spike.** |
| `bead.hidden.reason.presenting` | your "Presenting" rule | |
| `bead.hidden.reason.display` | another display is connected | |
| `bead.hidden.reason.no_room` | no room beside the text box | Brief §6.4, landscape. |

### 4.2 Hold to talk

In the callout beside the thumb. A target acts only when the finger is released on it.

| Key | English text | Where | Notes |
|---|---|---|---|
| `hold.target.cancel` | Cancel | Target | **B.** |
| `hold.target.keep` | Keep listening | Target | **B.** Turns the hold into hands-free. |
| `hold.hint` | Let go to insert | Beside the timer; under it where the text is too large for one line | |
| `hold.hint.cancel` | Let go to cancel | Finger over Cancel | |
| `hold.hint.keep` | Let go to keep listening | Finger over Keep listening | |
| `hold.hint.will_keep` | Let go to finish | Replaces `hold.hint` where text will be kept | "Insert" would be a false promise. |

### 4.3 Hands-free pill

| Key | English text | Where | Notes |
|---|---|---|---|
| `pill.cancel` | Cancel | Furthest from where the Bead was | **B.** |
| `pill.done` | Done | Exactly where the Bead was. Its icon is `stop`; a check means only Inserted. | **B.** "I have finished speaking." |
| `pill.pause`, `pill.resume` | Pause · Resume | When enabled; Resume whenever paused | First: **B.** |
| `pill.more` | More | Always. Opening it closes the microphone: with nothing said the dictation is dropped, otherwise it is paused. | **B.** |
| `pill.still` | Still there? | Nothing above the room's noise in the first 8 s, or longer in the Accessible set-up; and before the pause that follows a long silence (JT-BEAD-02) | **B.** A friendly check. |
| `pill.still.count`, `pill.still.count.pause` | Stopping in {n} · Pausing in {n} | Beside it, from 3. The first when nothing was heard, the second after a long silence. Speech or a touch removes both. | |
| `pill.paused` | Paused. The microphone is closed. | After Pause; also when a screen reader on the phone's speaker moves to a control of the pill (accessibility.md §4.1) | |
| `pill.paused.silence` | Paused after a long silence. What you say now is not recorded. | After 120 s without speech, unless the person changed it. A session with only doubtful sound is paused here too, never cancelled. | |
| `pill.paused.call` | Paused for your call. The microphone is closed. | A phone call began | Ending the call never reopens the microphone. |
| `pill.paused.screen` | Paused when the screen went off. | When the pill returns | |
| `pill.paused.password`, `pill.paused.display` | Paused when a password box opened. · Paused when another display was connected. | When the pill returns. While it is hidden, `notif.rec.paused` says so. | |
| `pill.paused.hidden_app` | Paused while {app} was open. | Same, after an app where a shipped privacy rule or "Presenting" hides the Bead | |
| `pill.by_app` | Stopped by {app} · Paused by {app} · Resumed by {app} | When automation did it (M3) | |
| `pill.cant_hear` | No sound from the microphone | Only when the microphone is blocked or silent at the signal level. Never after a pause. | **B.** |
| `pill.cant_hear.detail` | No sound is reaching Just Talk from {mic}. | Under it | Names the device, not the person. |
| `pill.cant_hear.action` | Change microphone | Button, once there is a choice (M2) | |
| `pill.mic_moved` | {mic} disconnected. The phone's microphone carries on. | Second row, when the microphone in use disappears (JT-CAP-06) | Nothing already said is lost. |
| `nowords.line`, `nowords.again` | No words found · Try again | One line on a strip, when sound was heard but no words were found. Try again does not repeat the same pass: it skips no quiet part and uses the next engine in the chain, if there is one. | **B.** With "keep nothing" on, the first shows alone. |
| `nowords.language` | Try in another language | With Try again, when the person has more than one language. Lists the others. | |
| `nothing_left.line`, `nothing_left.original` | Nothing left to insert · Use original | One line on a strip, when clean-up left nothing: only "um", or everything taken back. Use original types the recogniser's text. | **B.** The original stays in History. |
| `hist.no_words`, `hist.no_speech`, `hist.nothing_left` | No words found · Nothing was heard · Nothing left to insert | History, in place of an outcome. The first two offer Try again, the third Use original. | A quiet row, not a failure. Counts in no figure. |
| `hist.problem.again` | Try again | History, on a *Problem* row while its audio is kept (M1a). Works as `nowords.again`; the result goes to History and is not inserted by itself. | "Retry" is only the button on a Kept card, and means "insert again". |
| `hist.problem.engine` | The speech engine stopped. Your audio is safe. | History, in place of the text on a *Problem* row | The dictation's own page says `err.jt.engine`. |

If the first countdown ends, the Cancelled strip shows with Recover (§4.7); if the second ends, the dictation is paused. If a dictation is finished and nobody spoke, nothing shows on the Bead: History gets a quiet row, and a screen reader says so (§5.5). With no words, no speech or nothing left there is no outcome, and the audio is kept for 24 hours unless "keep nothing" is on. Opening More before anything is said leaves no trace. An empty transcript never inserts. Live text shows the person's words and nothing else.

### 4.4 Working

| Key | English text | Where | Notes |
|---|---|---|---|
| `working.slow` | {provider} is slow | After 2 s on a remote engine, once the phone's own text is ready | |
| `working.use_local` | Use the on-device result now | Button beside it. Gives the phone's own text at Tidy, whatever the Mode. | **B.** |
| `working.readout.remote` | Sent to {provider} with your key · {seconds} s | Readout, where a preset shows readouts | |
| `working.readout.local` | On this phone · {seconds} s | Same | |
| `working.cancel` | Cancel | On the strip that a tap on the Bead opens (`bead.refused.busy`), and on the slow-engine strip, until the text has been sent. Reversible; over a minute it asks first (§4.7). | **B.** |
| `working.fell_back` | {provider} did not answer. The on-device result was used. | The one line on the Undo strip after a remote failure; the Receipt | Other causes: `err.key.*` (§4.19). |
| `working.rewrite_late` | The rewrite took longer than {seconds} s, so the Tidy text went in. | Same line; the Receipt (JT-ENG-02) | |
| `hist.rewrite_late` | The rewrite arrived later. Use it? | History, on that dictation. Never swapped in by itself. | |

### 4.5 Ready to insert, Done, Undo and fixing a word

| Key | English text | Where | Notes |
|---|---|---|---|
| `review.title` | Ready to insert in {app} | The optional review step (M2), above the text. Off by default; on by itself only where a Mode or rule presses send. | |
| `review.insert`, `review.more` | Insert · Keep talking | Buttons. Keep talking is also under More on a Kept card. | **B.** |
| `review.original`, `review.tidied`, `review.cancel` | Original · Tidied · Cancel | Switch between the two texts; button. Close and a tap outside do the same as Cancel: nothing is typed. | **B.** |
| `review.count.send` | Goes in and is sent in {n} | Under the text, only where press send is in force, while the countdown runs. When it ends, Just Talk does what Insert does. | The length is `insert.review_window`. No countdown runs in the Accessible set-up, while an assistive service runs, or when another app stopped the dictation: the card then waits for Insert. |
| `review.note` | Nothing is typed until you tap Insert. | In its place everywhere else: without press send there is no countdown | |
| `review.cancel.note` | Cancel keeps it in History for {retention}. | After either | Left out with "keep nothing" on. |
| `review.send` | Insert and press send | In place of Insert where send is on | |
| `done.undo` | Undo | Beside the check after Inserted. A key on the Just Talk keyboard, until it hands back. | **B.** |
| `undo.where.local`, `undo.where.remote`, `undo.where.recogniser` | On this phone · Sent to {provider} · Handled by {name} | The one caption line under Undo, on by default. One notice below, or one offer (§4.21), takes its place. | **B.** |
| `undo.where.starter` | Written by the starter model. {engine} was still loading. | In place of the caption; the Receipt | |
| `undo.run_again` | Run again with {engine} | Undo › More, after it (M2) | |
| `undo.original` | Original | Undo › More; on the strip itself after a Rewrite or Custom Mode | **B.** Swaps in the recogniser's text before any stage, the same as "You said" in History (JT-TXT-02). |
| `undo.try_mode` | Try another Mode | Undo › More; History | **B.** M2. It also offers another language. |
| `undo.copy` | Copy | Undo › More | **B.** |
| `done.readout.local` | On this phone · {mode} · {seconds} s | Readout, where a preset shows readouts | |
| `done.readout.remote` | Sent to {provider} · {mode} · {seconds} s | Same | |
| `done.clipboard` | Used the clipboard. What you had copied was replaced. | Line on the strip or card, spoken, and on the Receipt, whenever text went in by paste | Android 13+ also shows its own "copied" notice: **vendor documentation**, research 08 §2.4. |
| `done.linebreaks` | Line breaks were left out. Here one could run a command. | Same line, or on the Check it strip, in terminals and other key-driven screens (JT-INS-10) | |
| `done.unresolved` | Tidy kept a change of mind as you said it. | Same line, when one was found and not resolved (M2) | Button: "Try Clear". |
| `undo.done` | Undone. The text is in History. | After Undo | |
| `undo.blocked` | Can't undo: the text box has changed since the text went in. | When Undo is refused (JT-INS-06) | For Original, Try another Mode and a fix, which make the same check: "Can't change it: the text box has changed since the text went in." |
| `undo.blocked.detail` | What you said is in History. | Second line | |
| `undo.unconfirmed` | {app} did not confirm the Undo. Check the text before you go on. | When Undo was sent and nothing confirms it | |
| `sent.copied`, `sent.notes`, `sent.app` | Copied · Saved to Notes · Sent to {name} | In place of Inserted, when the text was sent elsewhere by design: the Mode's destination, or the tile or a notification with the Bead off. Also in History. | **B.** `{name}` is the app, file or address. The icon is `copy`, `note` or `share`, never the check, which means only Inserted. |
| `sent.copied.no_bead`, `sent.notes.no_bead` | The Bead is off, so this was copied. · The Bead is off, so this was copied and saved to Notes. | Under "Copied", when that is because Android has switched the Bead off. The second after a start from the tile, from M2. | Buttons: "Open History" · "Open Notes". |
| `sent.copied.also`, `sent.notes.also` | Also in History. · Also in History and Notes. | Under "Copied", in every other case without the Bead: not offered, not set up, blocked, not needed, or off for your bank. The second after a start from the tile, from M2. | None of these may say only "off" (JT-REL-04). The same buttons. |
| `fix.title` | What you said | Card from Undo › More. The full card is M2; the struck-through words, Original and Copy are in M1b. | |
| `fix.struck` | Tap a struck-through word to put it back. | Under the text | |
| `fix.hear` | Hear this word | On a doubtful word (M2) | Plays the person's own audio. |
| `fix.choices` | Or one of these | Above the other engine's version and near matches | |
| `fix.say_again`, `fix.spell` | Say it again · Spell it | Buttons | |
| `fix.always` | Always write it this way | Switch (JT-FIX-03) | **B.** |
| `fix.always.detail` | Saves {word} to Words. | Under the switch | |
| `fix.done` | Fixed in {app} · Undo | After a choice, in place of the word's options; `fix.always` stays under it (M2) | While a word is open, Original, Try another Mode and Copy are hidden. |

### 4.6 Check it

Text was sent and nothing confirms it. One strip: question, two buttons, one reason.

| Key | English text | Where | Notes |
|---|---|---|---|
| `checkit.tag` | Check it | History; spoken result | **B.** An instruction to the reader. |
| `checkit.ask` | Not there? | Strip | **B.** |
| `checkit.again` | Insert again | Strip. Looks first; if the text is there, writes nothing. If not, it tries the next way in that is allowed there, such as paste, which `done.clipboard` announces. | **B.** |
| `checkit.copy` | Copy | Strip | **B.** |
| `checkit.again.warn` | If the text is already there, this adds it a second time. | After *Insert again*, only when no other way in is left and Just Talk still cannot tell | Just Talk never writes twice by itself (JT-INS-09). |

| Key | English text | Cause in [`insertion-engine.md`](../architecture/insertion-engine.md) §12 | Notes |
|---|---|---|---|
| `checkit.reason.app` | Sent to {app}. It did not confirm. | `NO_SIGNAL`, `SUPPORTING_ONLY` | Twin: "Sent, but this app did not confirm it." From the Bead, also for a box its app has marked as sensitive, outside banking, payment and password-manager apps (JT-INS-01). |
| `checkit.reason.page` | Sent to this page. It did not confirm. | Same, in a browser | |
| `checkit.reason.never` | Sent to {app}. This app never confirms what it receives. | `UNCONFIRMABLE` | |
| `checkit.reason.reads_off` | Sent to {app}. It did not confirm, and Landing check is off. | `READS_OFF` | The app's own signal can still end in Inserted. |
| `checkit.reason.live` | Live typing stopped part-way. Copy gives the full text. | `LIVE_FROZEN` | |
| `checkit.reason.interrupted` | Just Talk was stopped while typing this in. It may have arrived. | `INTERRUPTED`, after a write | |

### 4.7 Cancelled

| Key | English text | Where | Notes |
|---|---|---|---|
| `cancelled.tag` | Cancelled | Strip, for as long as Undo would show (JT-CAP-09); History | **B.** |
| `cancelled.recover` | Recover | Strip; History | **B.** |
| `cancelled.detail` | {duration} of speech is safe for {retention}. | Second row | "1 min 48 s … 24 hours" |
| `cancel.confirm.title` | Cancel {duration} of speech? | Over a minute long. The microphone closes first. | Does not time out. |
| `cancel.confirm.yes`, `cancel.confirm.no` | Cancel it · Keep going | Buttons | |
| `cancelled.deleted` | Cancelled and deleted. "Keep nothing" is on. | When retention is "keep nothing" | No Recover button. |

### 4.8 Text will be kept (said before the person speaks)

On the panel beside the resting Bead when its badge shows (JT-INS-08), because the app's profile says so (JT-INS-04).

| Key | English text | Where | Notes |
|---|---|---|---|
| `willkeep.title` | Text will be kept here | Title | |
| `willkeep.keyboard` | Use the Just Talk keyboard here | Text button | |

### 4.9 Kept card

Nothing was sent, or the text box is proven unchanged; `kept.reason.partial` is the one exception. The card shows the tag, one reason, the text, one main button and two tonal buttons, then `kept.also`. At 200% text on a small phone, `kept.also` drops out and `kept.retry` moves into More (accessibility.md §7.4).

| Key | English text | Where | Notes |
|---|---|---|---|
| `kept.tag` | Kept for you | Tag; notification title; History | |
| `kept.insert_here`, `kept.copy`, `kept.retry` | Insert here · Copy · Retry | Buttons | **B.** |
| `kept.tap_first` | Tap a text box first | In place of the reason, after *Insert here* with no text box active. The card stays open while the person taps one; then *Insert here* works. | |
| `kept.also` | Also in History. | Last line. Where nothing is saved: "Not saved in History. Copy it before you close this or dictate again." | |
| `card.show_all` | Show all | Under a text that a card had to cut. Opens the whole text as a half-sheet. | On every card, not only this one. |
| `kept.to_notes` | Save to Notes | More (JT-NOTE-01, M2) | **B.** |

One reason per cause. Main button is Copy unless the row says otherwise. What each app does is **to prove in a spike** (commit and confirmation matrix).

| Key | English text | Cause in insertion-engine §12 | Notes |
|---|---|---|---|
| `kept.reason.known` | {app} does not accept typing from Just Talk. | `KNOWN_REFUSAL`: compatibility pack, or learned here | Matches §4.8. |
| `kept.reason.refused` | {app} did not accept the text. | `REFUSED`: no way in at that moment | Past tense: this time. |
| `kept.reason.refused.page` | This page did not accept the text. | Same, in a browser | |
| `kept.reason.unchanged` | {app} ignored the text. The text box has not changed. | `PROVEN_UNCHANGED` | |
| `kept.focus.title` | Insert here? | `FOCUS_MOVED` (JT-INS-02). Title of the card. | **B.** Main button: Insert here. |
| `kept.focus.detail` | You started in {app} and are now in a different text box. | Under it | Twin: "This is a different text box from the one you started in." |
| `kept.reason.no_box` | No text box was active when the text was ready. | `NO_TEXT_BOX` | |
| `kept.reason.password` | This is a password or code box. Just Talk does not type there. | `MASKED` | Never offers to insert. |
| `kept.reason.clipboard_off` | This app only accepts pasted text, and "Never touch my clipboard" is on. | `CLIPBOARD_OFF` (JT-INS-05) | Copying by hand is the person's own act. |
| `kept.reason.locked` | The phone was locked before the text was ready. | `LOCKED` | |
| `kept.reason.rule` | Nothing was typed in {app}, because the Bead is hidden there: {reason}. | `RULE`: a start from the tile, a key or automation in an app where a rule, shipped or the person's own, hides the Bead. Nothing was read there either. | Reasons: `bead.hidden.reason.bank`, `.payment`, `.passwords`, `.game`, `.rule`. The Just Talk keyboard types there as anywhere. |
| `kept.reason.too_long` | This text is longer than the text box allows. | `TOO_LONG`: nothing was sent | |
| `kept.reason.partial` | The first {count} words arrived. The next part was not confirmed, so the rest is here. | `PARTIAL`: very long text goes in as several writes, in order (JT-INS-09) | If the very first part was not confirmed: "The first part was not confirmed, so the rest is here." Main button: Insert here, for the parts never sent. Copy gives the full text. |
| `kept.reason.hidden_box` | {app} hides what kind of text box this is. In a banking, payment or password-manager app, the Bead does not type into such a box. | `HIDDEN_BOX`, where the person has changed the rule that hides the Bead there | It may be a password box. |
| `kept.reason.check` | The result failed a check, so it was not typed in: {reason} | `GUARD`: Transform profile | Reasons: `rcpt.checks.transform_fail`. More: "Original". |
| `kept.reason.paused` | This dictation was paused for ten minutes, so it was filed here. | `PAUSE_EXPIRED` (JT-BEAD-02) | In History only. |
| `kept.reason.interrupted` | Just Talk was stopped before it could type this in. Your words are here, up to the last second. | `INTERRUPTED`, before any write (JT-CAP-03, JT-REL-05) | Main button: Insert here. On the Bead's next appearance. With "keep nothing" on it is offered once, then deleted. Nothing goes to a remote engine, the phone's recogniser or a language model until the person taps. |
| `kept.reason.retry_failed` | Retry did not work either. Copy it, or find it in History. | After a failed Retry | |
| `kept.reason.not_shared` | The share sheet was closed without choosing an app. | Not an engine cause: the Mode's destination is the share sheet (M3) | |
| `kept.reason.notes_off` | Your organisation has switched Notes off, so the text is here instead. | Not an engine cause: the Mode sends to Notes, and a managed setting has Notes off (M3, brief §10.6) | |

### 4.10 Needs-you cards

What a running Just Talk can see for itself (brief §6.2). Each row is one card; its strings are `needs.‹card›.title`, `.body` and `.action`. "Text button" is the second choice, and `needs.not_now` is "Not now". Every card ends with `needs.last_safe`: "Your last dictation is in History."

| Card | Title | Body | Main button · text button | How Just Talk knows, and standing |
|---|---|---|---|---|
| `mic_perm` | Just Talk is not allowed to use the microphone | The permission is off in Android's settings. Nothing was recorded. | Open permission settings · Not now | Check at the press. **Vendor documentation**, research 08 §4.1. |
| `mic_blocked` | The microphone is switched off | Your phone's Quick Settings are blocking the microphone for every app. Nothing was recorded. During a dictation (`.body.mid`): Your phone's Quick Settings blocked the microphone at {duration}. What you said before that is safe. | Open Quick Settings · Not now | The recorder reports being silenced. **Vendor documentation**, research 08 §4.3. |
| `mic_taken` | Another app is recording | Your phone gave Just Talk silence meanwhile. Try again when the other app has finished. | Try again | The same signal. Telling the two apart is **to prove in a spike**; until then the next card serves both. |
| `mic_silenced` | Your phone is giving Just Talk silence | Quick Settings is blocking the microphone, or another app is recording. Nothing was recorded. | Open Quick Settings · Not now | |
| `mic_refused` | Your phone did not let the microphone start from the Bead | This small recording screen opened instead. When you finish, Just Talk may ask "Insert here?" | Done, as on the pill · Use the Just Talk keyboard | The start fails. Shown on the capture screen, which opens straight away, the first time too; there is no card. Health then names the phone (brief §13, JT-CAP-08). That it starts from the Bead at all is an inference: **to prove in a spike**, research 08 §4.2. |
| `model` | The speech model for {language} is missing | It is no longer on this phone. The starter model can take over now. | Use the starter model · Download again · {size} (`.download`) | Check when a text box becomes active. If the starter model lacks the language, Download is the main button. |
| `engine` | The speech engine stopped | This is a Just Talk fault. Your audio is safe in History. | Try again · Report a problem | The engine process stops twice in one dictation (JT-ENG-04). |
| `remote` | {provider} is not answering | Dictation is running on this phone until it does. Nothing was lost. | Open {provider} settings · Not now | More than once: no connection in 3 s, or no answer within the limit (default 15 s, JT-ENG-02). |
| `key` | {provider} did not accept your key | The key may have expired or run out of credit. Dictation is running on this phone. | Check the key · Not now | The provider's response. |
| `key_missing` | Add your {provider} key | Keys are never in a backup, so this phone does not have it yet. Dictation is running on this phone. | Add key · Not now | No key is stored for a provider the person has set up: a new phone, or a restored backup. The provider's row in Engines has the same button. |
| `storage` | This phone is almost full | Recording stopped so that what you said stays safe. {duration} is in History. At a new press (`.body.start`): Just Talk has nowhere safe to keep your words. | Insert what I said · Free up space. At a new press: Free up space | Free-space check (JT-CAP-04). |
| `headset` | {mic} did not connect | Nothing was recorded. | Use the phone's microphone · Not now | No audio within 3 s of the press (JT-CAP-02). |
| `mic_lost` | No microphone is left | Recording stopped at {duration}. That part is safe. | Insert what I said · Not now | The microphone in use disappeared and this phone's own could not take over (JT-CAP-06). Otherwise `pill.mic_moved`. |

### 4.11 Mode chip, More, Hide, Move, Edit by voice and Ask

| Key | English text | Where | Notes |
|---|---|---|---|
| `modes.sheet.title` | Mode and language | Half-sheet from the chip or More | M2. |
| `modes.sheet.mode`, `modes.sheet.language` | Mode · Language | Headings in the half-sheet; row labels on an app's own page | |
| `modes.sheet.about` | {mode}: Tidy, no full stop at the end. | Under the pinned Modes: what the chosen one does | Written for each Mode from its `mode.about.*` line (§4.23). |
| `modes.sheet.all` | All Modes | After the pinned Modes | |
| `modes.sheet.auto` | Auto | Detects among the active languages | |
| `modes.keep.title` | Keep this choice in {app} | Heading (JT-MODE-02) | |
| `modes.keep.once`, `modes.keep.leave`, `modes.keep.always` | This once · Until I leave · Always | Choices | **B.** |
| `more.mode` | Mode and language | More | **B.** |
| `more.insert_last`, `more.edit`, `more.ask` | Insert last · Edit by voice · Ask | More | **B.** |
| `more.notes`, `more.history` | Open Notes · History | More | Second: **B.** |
| `more.hide`, `more.move` | Hide… · Move… | More | **B.** |
| `more.next` | Start the next one | More, while Working, in the Accessible set-up (M2, JT-BEAD-02). For everyone, an action (§5.4). | **B.** |
| `more.app_settings` | Settings for {app} | More | Twin: "Settings for this app" (**B**). |
| `more.caption` | Also in the Bead's actions for TalkBack and Switch Access. | Once, under More | |
| `hide.title` | Hide the Bead | Half-sheet from Hide… | |
| `hide.detail` | Choose one and it hides straight away. | Under it | |
| `hide.length`, `hide.app`, `hide.until` | For {duration} · In {app} · Until I turn it back on | Choices. The first uses the length set in Bead › Behaviour, 1 minute to 24 hours, and reads "For an hour" unless changed. | **B.** Twin: "In this app". Under the second: "Until you bring it back". An app with the Control grant cannot end that one. |
| `hide.ways.title` | Ways to bring it back | Heading | |
| `hide.ways.tile`, `hide.ways.app` | The Just Talk tile in Quick Settings · The Just Talk app | List | |
| `hide.ways.notif` | The silent notification "Hidden until {time}" | List, timed hides only | Quotes `notif.hidden.title`. |
| `hide.ways.shake` | A shake of the phone | List, only when `bead.set.shake` is on | |
| `hide.other` | Other lengths in Settings | Link | |
| `hide.bank` | Banks still see Just Talk. Use Bank mode. | Hide and Pause, where a finance app is installed | |
| `move.title`, `move.now` | Move the Bead · Now: {place} | Move card | `{place}` as in `a11y.say.moved`: "right edge, half way down". |
| `move.left`, `move.right`, `move.up`, `move.down` | Left edge · Right edge · Up · Down | Move card (JT-ACC) | One press of Up or Down is 40 dp †. |
| `move.keep`, `move.keep.detail` | Keep it here in this app · Otherwise it moves in every app. | Move card, from M2 (JT-BEAD-04) | First: **B.** |
| `move.back`, `move.done` | Back to where it started · Done | Move card. The first is there from the start, so no button shifts. | |
| `edit.before`, `edit.after` | Before · After | Edit by voice card (JT-EDIT-01) | |
| `edit.apply`, `edit.retry`, `edit.cancel` | Apply · Try again · Cancel | Buttons | **B.** |
| `edit.apply_mode` | Apply a Mode | On a selection, without speaking (JT-EDIT-05) | |
| `edit.destination` | Your selection goes to {provider}. | On the card, before each engine's first use, for Edit by voice, Ask and Apply a Mode (JT-EDIT-04) | |
| `edit.blocked` | This selection cannot be sent: {reason}. | When something forbids it (JT-EDIT-04) | Reasons: "Offline only is on", "your rule for {app}", "your organisation's settings". |
| `edit.always` | Always do this | After an edit (JT-EDIT-06) | **B.** |
| `edit.always.mode` | Always do this in {mode} | When it becomes a Mode instruction | |
| `edit.always.saved` | Saved as a rule in {mode}. You can see and remove it there. | After it | |
| `ask.insert`, `ask.copy`, `ask.dismiss` | Insert · Copy · Dismiss | Ask card (JT-EDIT-03) | **B.** |
| `edit.no_model` | Edit by voice and Ask need a language model, and none is set up. | JT-EDIT-04 | |
| `edit.no_model.action` | See the choices | Button | |

### 4.12 "Bead is off" messages, by cause

When Android has switched accessibility access off, no Bead code runs. The first screen of the app always says so (JT-REL-04). The tile and the keyboard banner say so where Android still runs them after a stop (**to prove in a spike**). A notification is possible only if the app was alive when access went (JT-REL-07).

**Say only what was recorded.** "Was stopped" and "was switched off" are joined by "and", never "because". No string says that the phone or the person did it: no record is known to tell them apart ([`reliability-health.md`](../architecture/reliability-health.md) §6.3).

| Cause and key | English text | Main button | Standing and notes |
|---|---|---|---|
| Stopped `off.cause.stopped` | Just Talk was stopped on {day} at {time} and its accessibility access was switched off. No time recorded (`.undated`): Just Talk was stopped and its accessibility access was switched off. | `off.fix` | **B.** A force stop removes the access and no app can restore it: **verified at source**, research 08 §7.1. Which makers do it: **to prove in a spike**, §7.2. |
| Switched off while the app was alive `off.cause.toggled` | Just Talk's accessibility access was switched off on {day} at {time}. | `off.fix` | Time known; who did it, not. |
| Nothing recorded `off.cause.unknown` | Just Talk's accessibility access is off. Android did not record why. | `off.fix` | JT-REL-02. |
| On, but not running `off.cause.not_running` | Android has it switched on but has not started it. Switch it off and on again. | `off.fix` | Tile: "Not running, tap to fix". Banner: "The Bead is not running · Fix it". |
| Bank mode `off.cause.bank` | The Bead is off for your bank. | `off.bank.back` | **B.** §4.13. |
| Advanced Protection, Android 17 `off.cause.protection` | Advanced Protection is on, and it blocks the Bead. The Just Talk keyboard still works. | `off.use_keyboard` | JT-REL-06. That it blocks the Bead and also removes a grant already given is **verified at source** (Android 17-based, behind a flag); shipped phones: **to prove in a spike**. Switching it off does not give the access back. An administrator's own allow list wins over it. Never suggest turning it off. |
| Work profile `off.cause.work` | Just Talk is in your work profile, where Android does not allow the Bead or the tile. The Just Talk keyboard works. To use the Bead, install Just Talk in your personal profile. | `off.use_keyboard` | **Verified at source**, research 04 §2.4, and so is detecting it (Android 11 and later). The keyboard is tried in a work profile in M1b. |
| Restricted `off.cause.restricted` | Android has restricted this setting because this copy of Just Talk was not installed from an app store. Steps (`off.restricted.step1` to `.step3`): Open App info for Just Talk · Open the menu at the top and choose "Allow restricted settings" · Come back here and turn accessibility access on | Open App info | Android 13–14: block **verified at source**, menu label from a secondary source, research 08 §6.2. Android 15 and later: steps **not established**. Google Play installs are not affected (inference). |
| Call with a non-contact, Android 16 and later `off.cause.call` | Android does not allow this during a call with someone who is not in your contacts. Try again after the call. | — | **Verified at source**, research 08 §6.2. |
| Administrator `off.cause.admin` | Your organisation's settings do not allow accessibility access for Just Talk. The Just Talk keyboard and the tile work. | `off.use_keyboard` | Block **verified at source**, research 11 §5; detection **not established**. |
| Android 10–12 `off.cause.old_android` | The Bead needs Android 13 or later. On this phone the Just Talk keyboard is the way in. | `off.use_keyboard` | Brief §13. |
| Never set up `off.cause.not_set_up` | The Bead is not set up yet. | Set up the Bead | |

| Key | English text | Where | Notes |
|---|---|---|---|
| `off.tile.subtitle` | Off, tap to fix | Tile | **B.** Length limit **not established**. |
| `off.keyboard.banner` | The Bead is off · Fix it | Just Talk keyboard | |
| `off.widget` | Bead off · Tap to fix | Widget (M3) | Android 15 and later disables widgets after a force stop. |
| `off.app.title` | The Bead is off | First screen of the app | |
| `off.app.safe` | Nothing you said was lost. Two steps bring it back. | Under it | Or "One step brings it back." If a dictation was cut short: "Your dictation is in History, up to its last second." |
| `off.app.step.access`, `off.app.step.background` | Turn accessibility access back on · Let Just Talk run in the background | Steps. The first has the only filled button, "Open settings"; the second has "Show me how". | |
| `off.fix` | Open the right screen | Main button in Health. On the first screen of the app, step 1 has "Open settings" instead. | |
| `off.use_keyboard` | Use the Just Talk keyboard | Main button; a text button under the two steps | |
| `off.shortcut` | Hold both volume keys to bring it back. | Before step 1, once Android's shortcut is set up | That it survives a force stop is **to prove in a spike**, so step 1 stays. The volume keys are one of several shortcuts: this and every later string that says "hold both volume keys" names the one the person set up. |
| `off.shortcut.offer` | Set up the volume keys, and next time bringing it back is one press. | At the end of the guide, if they are not set up | Brief §6.4. |
| `off.notme.ask`, `off.notme.yes` | Didn't switch it off yourself? · It wasn't me | Line and button on the guided screen, only when Android's shortcut is set up | Opens this maker's card (§4.13) and counts the loss as unexplained. |
| `off.app.why` | Why did this happen? | Link | |
| `off.why.stopped` | When an app is force-stopped, Android also switches off its accessibility access. No app can switch it back on. Only you can. | Its answer | |
| `off.why.battery` | Some phones stop apps in the background to save battery. Step 2 tells this phone to leave Just Talk running. | Second paragraph | |
| `off.tile.dictate` | Dictate to clipboard | Beside the fix, when a tap on the tile opened it (JT-SRF-03). Also the title of the recording screen when the tile opened it | **B.** |
| `off.not_needed` | I don't need the Bead | Text button | Stops every "off" message, the line on Home included. A tap on the tile then opens the recording screen, which records at once, or the keyboard picker (`ways.tile`, §4.23). |
| `off.notif.title`, `off.notif.body` | Just Talk was switched off · {day} {time} · Its accessibility access was switched off. | Notification (JT-REL-07) | First: **B.** |
| `off.notif.neutral.title`, `off.notif.neutral.body` | Just Talk is off · Hold both volume keys to turn it back on. | In its place, and silent, when Android's shortcut is set up: a deliberate press cannot be told from a revocation. | **B.** Names the shortcut that is set up (JT-REL-07). |
| `off.notif.fix`, `off.notif.keyboard` | Fix it · Use the keyboard instead | Actions | Advanced Protection: only the second. It opens the keyboard's page in the app, not the keyboard picker. |
| `off.explain.title`, `off.explain.body` | If the Bead is gone, the app tells you · Android or your phone's maker can switch Just Talk off. A notification or the tile may tell you. Opening the app always does. | Explainer in Health | |
| `off.explain.notif`, `off.explain.tile`, `off.explain.app` | Notification, if Just Talk is still running · Quick Settings tile, if Android still runs it · In the app, every time you open it | Headings in the explainer, one over each picture | |
| `off.explain.tile.detail`, `off.explain.tile.stop` | A tap opens the fix, with "Dictate to clipboard" beside it. · After a force stop, Android may not update it. | Under the tile | Quotes `off.tile.dictate`. |
| `off.maker.silent` | After a stop, a {maker} phone lets nothing from Just Talk run. Only opening the app can tell you. | First screen of the app and Health, on phones whose maker is a published exception to T11 (brief §2.1) | |
| `pause.line` | Just Talk is paused. It is not observing anything. | Home, Health, notification (JT-PRIV-08), with "Resume" | Tile: "Paused"; a tap on it resumes and records nothing. Pause is not "off". |

### 4.13 Health, prevention and Bank mode

| Key | English text | Where | Notes |
|---|---|---|---|
| `health.ok` | Everything works | Top, only when every check that applies passes | |
| `health.fix.title`, `health.fix.rest` | {count} things to fix · Everything else works | In its place when a check fails; heading over the passing checks | Plural forms. The failed check stands first, with one sentence and the only filled button. |
| `health.checked` | Checked {time} | Under it. "Checked just now" | |
| `health.home.ok`, `health.home.fix` | All {count} checks pass · Health: {count} to fix | The first under Health in Settings; when a check fails, that line reads "{count} to fix". The second on Home, in place of `home.title`. | Plural forms. |
| `health.counts.title` | Your last 30 days | Above the counts of Inserted, Check it and Kept (JT-QA-03) | |
| `health.counts.none_lost` | All of them are in History. | Only when computed as true | |
| `health.counts.problems` | {count} had a problem. Their audio is in History. | Otherwise | Plural forms. |
| `health.last_stop.never` | Never stopped by the phone in the last 30 days. | Only if no stop was recorded | |
| `health.last_stop.dated` | Last recorded stop: {day} at {time}. | Otherwise | |
| `health.off_count` | Switched off {count} times in the last 30 days. {total} of them may have been you. | From the second time, with `off.use_keyboard`. The second sentence only for losses with Android's shortcut set up. | Plural forms. |
| `health.presence` | Shown in {percent} of text boxes. Off for about {duration} in the last 30 days. | The two always appear together | |
| `health.used` | Today: {duration} of microphone · speech model loaded {value} · processor {result} | JT-REL-11. No battery share: Android gives an app no figure for its own. | |
| `health.fig.stops`, `health.fig.mic` | Never stopped by the phone · {duration} of microphone, today | Two figures under the counts, the first part in large type. The first only if no stop was recorded; otherwise `health.last_stop.dated`. | |
| `health.share` | Add these numbers to a problem report | Shows everything first (D13) | |
| `health.test.title` | Run a full test | Button | |
| `health.test.detail` | Records three seconds, recognises it and types it into a test box. | Under it | |
| `health.practise`, `health.practise.detail` | Practise again · Go through the first steps once more | Row (JT-ONB-07) | |
| `health.report.title`, `health.report.detail` | Report a problem · You see everything before it is sent | Row | |
| `health.report.none` | This report contains none of your words. | Top of the preview (JT-SUP) | |
| `health.report.add`, `health.report.picture` | Add one dictation, to show what went wrong · Add a picture | Never ticked or added for the person (JT-SUP) | |
| `health.report.added` | You added {value}. Nothing else in this report contains your words. | In place of `health.report.none`, once something is added | `{value}`: "one dictation", "a picture" or both. |
| `health.report.auto` | This is an automatic reply. To reach a person, answer it. A person replies within {count} working days. | Support e-mail, if an automated reply is ever used (JT-SUP) | The target is D11. Plural forms. |
| `compat.title`, `compat.detail` | Apps and banks we have tested · Each with its date and result. | Row, opens the compatibility page (JT-SUP) | |
| `compat.report` | This app refused | On a Kept or Check it dictation. Opens a report that names the app and none of your words. | **B.** |
| `health.safe_start` | Just Talk crashed, so the Bead is back with its default look and position. | Home (JT-REL-10). Buttons: "Use my look and position again", "Report a problem". | |
| `health.reset` | Reset the Bead's look and position | Row above "Run a full test". Shorter on the tile's panel and as an app shortcut (§4.23). | A restore point is saved first, and the confirmation says so. |

**Checks.** Health shows at least these. Each row is a name, a state word with an icon, and one fix when it fails. "Can't tell on this phone" is never shown as passing.

| Check and key | Passing | Failing | Fix and button | Standing |
|---|---|---|---|---|
| Accessibility access `health.access` | On | Off | §4.12 · **Open the right screen** | **Verified at source**, research 11 §2 |
| | | On, but not running | `off.cause.not_running` · **Open settings** | **To prove in a spike** |
| Microphone `health.mic` | Allowed. Heard sound {time}. Where the start from the Bead was refused: "This {maker} opens a small recording screen instead." | Not allowed | "Allow the microphone for Just Talk." · **Open permission settings** | **Vendor documentation**, research 08 §4.1 |
| | | Blocked or taken when last used | `needs.mic_silenced.body` · **Open Quick Settings** | **Vendor documentation**, research 08 §4.3 |
| Notifications `health.notif` | Allowed | Off (recommended) | "Without them Just Talk cannot tell you when it is switched off." · **Allow notifications** | Background knowledge |
| Background running `health.background` | Not restricted | Restricted | The maker card below | **To prove in a spike**, per maker |
| Speech engine `health.engine` | {engine} ready | Missing | `needs.model.body` · **Download again · {size}** | Own data |
| Storage `health.storage` | {size} free | Almost full | `needs.storage.body.start` · **Free up space** | Own data |
| Advanced Protection `health.protection` | Off | On: the Bead cannot run | `off.cause.protection` · **Use the Just Talk keyboard** | Reading it: **verified at source**, research 08 §6.2 |
| Profile `health.profile` | Personal | Work: the Bead cannot run here | `off.cause.work` | Reading it: **verified at source** |
| Administrator's block `health.admin` | Not blocked | Blocked: the Bead cannot run here | `off.cause.admin` · **Use the Just Talk keyboard** | Detecting it: **not established** |
| Bank mode shortcut `health.bank_shortcut` | Set up · hold both volume keys | Not set up (recommended, once Bank mode was used) | "Set up the volume-key shortcut." · **Set up** | **Verified at source**, research 11 §2 |
| Another way in `health.keyboard` | Just Talk keyboard is on | Off (recommended) | "If the Bead is ever off, the keyboard still works." · **Turn on the keyboard** | **Verified at source**, research 11 §2 |
| Your engine `health.provider` | {provider} answered {time} | {provider} did not answer, or refused the key. With no key on this phone: "No key on this phone" | §4.10, `remote` and `key` · **Open {provider} settings**. `key_missing` · **Add key** | Own data |

**Full test** (`health.test.*`), one line per step, with the last real dictation from the Bead beside it:

| Step | Passed | Failed |
|---|---|---|
| Microphone | Heard you | No sound arrived · Sound arrived, but no speech |
| Speech engine | Recognised in {seconds} s | Did not answer · Answered wrongly |
| Typing in | There, and confirmed | Not there · There twice · There, but not confirmed |

**The maker card (JT-REL-08),** offered after the first successful dictation. Steps come from a per-maker, per-version table, never from strings. A step without proof on that maker and version is not shown; the generic line is. Known step titles: "Battery: Unrestricted", "Never put Just Talk to sleep", "Do not put unused apps to sleep" (Samsung); "Allow autostart", "Battery saver: No restrictions", "Lock Just Talk in Recents" (Xiaomi); "Lock Just Talk in Recents", "Turn off battery optimisation" (OnePlus); "Allow autostart", "Turn off battery saving" (Oppo, vivo). All from community reports: **to prove in a spike**, research 08 §7.2. The card ships in M1b for Samsung, Xiaomi, Oppo and OnePlus, and for vivo and Honor once it has been tested on one; no step is known for Honor yet. Any other phone gets `awake.generic`.

| Key | English text | Where | Notes |
|---|---|---|---|
| `awake.first.title` | It works. Keep it that way. | First run, after the first success | |
| `awake.first.body` | {maker} phones can put apps to sleep in the background. {count} settings tell this phone to leave Just Talk running. | Same | Plural forms. Twin: "Some phones…" |
| `awake.title` | Keep Just Talk awake | Card in Health | |
| `awake.summary` | {count} checked, {total} marked by you | On the Health row of this card | "Checked" is what the phone tells apps; the rest is the person's own mark. |
| `awake.benefit.proven`, `awake.benefit.may` | Keeps the Bead running on this phone · May help | Beside a step: tested on this maker, or not | |
| `awake.state.detected`, `awake.state.marked`, `awake.state.todo`, `awake.state.recheck` | Detected · You marked this done · To do · Check again after the update | Beside a step | |
| `awake.mark` | Mark as done | Where the phone does not tell apps | |
| `awake.open` | Open | Button beside a step: opens that setting | Spoken: "Open the setting: {name}". |
| `awake.done` | Done for this {maker} | Every step done | Twin: "Done on this phone". |
| `awake.recheck` | We check these again after system updates and tell you if they change. | Foot | |
| `awake.generic` | Find the battery setting for Just Talk and choose the least restricted option. | No proven step · button "Open App info" | |
| `awake.finish`, `awake.not_now` | Finish · Not now | First-run buttons | |
| `awake.later` | You can come back to this from Health. | Under them | |
| `health.play.title` | Google Play will sometimes ask you to review Just Talk | Before the reminder first appears (JT-QUIET) | |
| `health.play.body` | Google Play sends this about apps that have accessibility access. Just Talk does not send it and cannot turn it off. Seeing it does not mean anything has changed. | Same | Read only through another product's help page (research 04 §2.8). Wording and frequency **not established**. |

**Bank mode (JT-REL-09, D20, D21).** From the tile's panel, an app shortcut and Health (M1b), and the App Rule card (M2). That switching the service off helps is from reports, not device tests: **to prove in the bank matrix spike**. That an app can switch its own service off, and that Android's shortcut can switch it on again, is **verified at source** (research 11 §5), but not on makers' own versions of Android.

| Key | English text | Where | Notes |
|---|---|---|---|
| `bank.title` | Switch off for your bank | Sheet title. Its name elsewhere: "Bank mode". | **B.** |
| `bank.fact` | Some bank apps will not open while any app has accessibility access. Hiding the Bead does not help. | Sheet; App Rules | |
| `bank.detail` | Bank mode switches Just Talk's access off. | Sheet | |
| `bank.open` | Open {app} without Just Talk | Main button | **B.** |
| `bank.on` | Just switch it off | Text button | |
| `bank.keeps` | The Just Talk keyboard and Notes keep working, and a tap on the tile leads back here. Some bank apps check again only after they are reopened. | Sheet. Name only what has shipped. | |
| `bank.limits` | A few banks also object to an unfamiliar keyboard being enabled, even if you are not using it. | Sheet | Reports, research 11 §3–4. |
| `bank.restart` | {app} is reported to stay blocked until the phone restarts. | Only for an app the bank matrix lists | |
| `bank.installed` | {app} is reported to refuse phones that have apps like this one installed. Bank mode cannot help with that. | Same | An inference from reviews, research 11 §1. |
| `bank.back.title` | To bring it back | Heading | |
| `bank.back.why` | Android does not let Just Talk do this by itself. | Under it | |
| `bank.back.shortcut` | Hold both volume keys | First way, once Android's accessibility shortcut is set up | Button before that: "Set up". |
| `bank.back.shortcut.detail` | Android's shortcut, in any app | Under it | |
| `bank.back.settings.title` | Or use Android's settings | Over the second way | |
| `bank.back.settings` | Settings › Accessibility › Just Talk | Second way | Path per maker: **to prove in a spike.** |
| `bank.setup.body` | Android asks you to confirm the first time. Try it once now, so you know it works. | Shortcut set-up | One-time system dialog: **verified at source**, research 11 §5. |
| `bank.setup.tile` | Add the Just Talk tile, and Bank mode is in Quick Settings. | Same, if the tile is missing. Button: "Add the tile". | Android asks the person to confirm. |
| `bank.failed` | Android did not switch Just Talk off. | Then the settings screen opens | |
| `bank.still_refuses` | Just Talk's accessibility access is off. Something else on this phone may be the cause. | Help on the sheet | |
| `bank.rule.title` | Banks, payments and password managers: hidden | App Rules default | |
| `bank.rule.detail` | Covers the apps on our published list. This does not stop a bank from refusing. Use Bank mode. | Under it · button "Open Bank mode" | The Bead is hidden there for privacy (brief §6.4). |
| `bank.rule.private` | Through accessibility access, Just Talk reads and types nothing there. The Just Talk keyboard works there if you choose it. Nothing from there is kept in History. | Under it | |
| `off.bank.back` | Bring it back | Keyboard banner, Home, notice, the tile's panel | Leads to the two ways above. So does a tap on the tile. |

No string promises that a bank will accept Just Talk.

### 4.14 Permission disclosures, in full

Shown before the system's own dialog or screen, every time, saying what is and is not read (JT-PRIV-09). Agreeing and declining carry equal weight, and declining leaves another way to use Just Talk. Google Play's rules were read only as excerpts (**vendor documentation**, research 08 §6.1, §6.3), so DISC-3 is provisional until the Play pre-flight. The labels DISC-1 to DISC-13 are this document's; "D" and a number is always one of the owner's decisions (brief §17).

**DISC-1. Microphone** (first run)

| Key | English text | Where | Notes |
|---|---|---|---|
| `disc.mic.title` | Microphone | Title | |
| `disc.mic.body` | Just Talk records only while you dictate: from your press until you finish or cancel. The recording stays on this phone unless you choose an engine that sends it elsewhere, and each dictation's Receipt says where it went. | Body | JT-CAP-01. From M3, once a person has allowed an app to start dictations: "…from your press, or a start by an app you allowed, until you finish or cancel." If D15 adds a wake phrase, change this first. |
| `disc.mic.go` | Continue | Opens the system dialog | |

**DISC-2. Just Talk keyboard**

| Key | English text | Where | Notes |
|---|---|---|---|
| `disc.kbd.title` | The Just Talk keyboard | Title | |
| `disc.kbd.body` | This is a voice keyboard. It has no letter keys. It types what you dictate, and reads up to {chars} characters on each side of the cursor to get spacing and capitals right, to check that your words arrived and to see that nothing has changed before Undo. Before Undo, or a change to what it typed, it also reads that text back. Text you select and replace is held as long as Undo is offered, so Undo can put it back. Once your words are in, your own keyboard comes back by itself. | Body | |
| `disc.kbd.system` | Android may show its own warning about keyboards. | Foot | Its wording is **not established**. |
| `disc.kbd.go` | Open keyboard settings | Button | |

**DISC-3. Accessibility access** (JT-ONB-06). The first list covers every use in the JT-PRIV-12 table ([`data-privacy-security.md`](../architecture/data-privacy-security.md) §7) that is on by default or runs only when the person asks; its row numbers are in the notes. The rows below follow the order of the screen. `{chars}` is 40 (brief §9).

| Key | English text | Where | Notes |
|---|---|---|---|
| `disc.acc.title` | Accessibility access, in plain words | Title | |
| `disc.acc.sum.types`, `disc.acc.sum.reads`, `disc.acc.sum.never` | Types: your words into the text box. · Reads: which app you are in, and text in the box you dictate into. · Never: takes screenshots or works in boxes marked as passwords. | Summary card at the top | |
| `disc.acc.uses` | Just Talk uses it to | Heading | The items complete it. |
| `disc.acc.use.1` | Show the Bead when a text box is active | Under it: "Sees your taps, which app is in front, where the text box is and what kind. Android can send the box's text along with that; Just Talk drops it unread." | U1–U3. |
| `disc.acc.use.3` | Get spacing and capitals right | Under it: "Reads up to {chars} characters each side of the cursor, on this phone, then discards them." | U5. |
| `disc.acc.use.2`, `disc.acc.use.4` | Type your words in, and check they arrived · Reads the same characters again, now with what it typed. Reads the whole text box once if the app gives no sign, before and after it fills an empty box in one step, and once for Insert again. Android hands over all its text each time; Just Talk keeps only those characters. | The item, and the text under it. Then: "Android also reports each text change, your typing included. Just Talk ignores these, except for up to a second after it types something in: then it notes the time, window and count of added characters, to see that your words arrived." | U4, U6, JT-PRIV-10. How often it looks: insertion-engine §3.4, §4.2, §7.1. |
| `disc.acc.use.5`, `disc.acc.use.6` | Replace, edit or undo text when you ask · Reads the text you select. Before Undo, Original, another Mode or a fix, reads back what it typed and the same characters. Holds replaced text as long as Undo is offered, so Undo can put it back. | The item, and the text under it | U7, U10. "edit" from M2; before that "Replace or undo text when you ask". |
| `disc.acc.log` | Every read is written to the Access log. | Under the uses | |
| `disc.acc.never` | It never | Heading | |
| `disc.acc.never.1` | Reads your screen if no text box is active | Item | |
| `disc.acc.never.2` | Takes screenshots | Item | |
| `disc.acc.never.3` | Works in boxes an app marks as a password, or saves anything from them. A box that is not marked cannot be recognised. | Item | Code boxes are named only once a spike shows that they can be recognised (§10). |
| `disc.acc.never.4` | Sends what it reads, unless you allow it for an app or use Edit by voice, Ask or Apply a Mode | Item | JT-EDIT-04. |
| `disc.acc.never.5` | Presses buttons in other apps, unless you switch on "Press send" | Item | |
| `disc.acc.off`, `disc.acc.off.detail`, `disc.acc.off.link` | {count} more uses are off · Each asks you first. · See the list | Heading, the line under it, and the link that opens the list | Plural forms, with the number as a word: "Seven more uses are off" from M2, "One more use is off · It asks you first." in M1b. |
| `disc.acc.off.list` | Reading names on screen, to spell them · Watching a text box for up to 30 seconds, to learn a word you correct · Sharing what it reads with a remote engine · Rules for websites · Typing while you speak · Pressing send · Starting from a hardware key | One line each, only those in the build | U8, U12, U9, U11, U13, U14, U15. |
| `disc.acc.no_overlay` | Just Talk does not ask for "Display over other apps". | Under the lists | **Verified at source**, research 08 §3.1. Use the system's translation. |
| `disc.acc.agree`, `disc.acc.decline` | Agree and continue · Use the keyboard instead | Buttons, after the text | The first is the consent. |
| `disc.acc.not_now` | Not now | Header, top right, in view from the start | |
| `disc.acc.next` | Android will show its own warning next. That is expected. | Foot | Its wording on Samsung, Xiaomi and Android 17 was not checked. |

**DISC-4. Notifications** (after the first successful dictation into another app, by Bead or keyboard, JT-ONB-06)

| Key | English text | Where | Notes |
|---|---|---|---|
| `disc.notif.title` | Notifications | Title | |
| `disc.notif.body` | They tell you if Just Talk is switched off, let you stop a recording, and bring the Bead back after you hide it. No tips, no offers. | Body | |
| `disc.notif.go` | Allow | Opens the system dialog | |

**DISC-5 to DISC-13. Everything that is off by default.** Each asks when it is switched on; switching one off never asks. Strings are `disc.‹stem›.title`, `.body` and `.on`. The text button is "Not now" for DISC-5 and DISC-9 (`.no`), "Cancel" for the rest.

| # and stem | Title | Body | Main button | Notes |
|---|---|---|---|---|
| **DISC-5** `names` (M2) | Use names on screen for spelling? | Just Talk can read the names near a text box, such as the person you are writing to, and spell them right. They are used on this phone and not kept. They leave it only if you also switch on sharing for that app. | Turn on | Offered once, at first run from M2. |
| **DISC-6** `share` (M2) | Share context with {provider} in {app}? | For each dictation in {app}, Just Talk can send {provider} the names on screen, the text around the cursor, text you have selected, and which app you are in. The Receipt lists exactly what was sent. {provider}'s own policy applies to it. | Share in {app} | Per app. Names only what the Modes in use ask for. |
| **DISC-7** `key` (M2) | Send audio to {provider}? | With your own key, audio goes straight from this phone to {provider}. Just Talk has no server in between. Your pinned and recently used Words go along as spelling hints. {provider} charges you for it and applies its own retention policy. | Use {provider} | Then `disc.key.facts`: "Price: {price} · Goes to: {provider} · Kept by {provider}: {value}", each "as stated by {provider} on {date}" (JT-ENG-06). Twin for text only, where the spelling sentence is "The Mode's instructions and writing samples go along, and only the Words that match, or nearly match, what you said." |
| **DISC-8** `recogniser` (M2) | — | Your phone's own speech service turns your voice into text. Whether audio leaves the phone depends on that service, not on Just Talk. Just Talk keeps its own recording in History as usual. | Use | Brief §7.2. Handing it our recording: **to prove in a spike.** |
| **DISC-9** `learn` (M2) | Learn from your corrections? | After Just Talk types something in, it can watch that text box for up to 30 seconds to see whether you correct a word or remove the final full stop. A mark on the Bead shows while it does. If you fix the same word more than once, it suggests adding it to Words. It never adds one by itself. | Turn on | Asked once. Class: Learning window. |
| **DISC-10** `keys` (M1b) | Let Just Talk see hardware key presses? | To use {name}, Android has to show every key press to Just Talk first. Just Talk acts on {name} only and passes every other key on. It keeps none of them. | Turn on | `{name}` lists the one to three keys chosen: start and finish, Cancel, Undo. Moves to M2 if a maker's own consent screen describes keys in alarming words (brief §16). **Vendor documentation**, research 08 §5. |
| **DISC-11** `send` (M2) | Press send in {app} after typing in? | Just Talk will type your words and then press send. Each time, the text is shown first with a short countdown, so you can stop it. It never happens after "Check it". | Turn on for {app} | Per app. Brief §10.4. |
| **DISC-12** `web` (M2) | — | To pick a rule for a website, Just Talk reads the address of the page you are on in {app}. Only the site's name is used. It stays on this phone. | Turn on | Opt-in, Advanced. |
| **DISC-13** `auto` (M3) | Per grant: `.control`, `.read`, `.settings` | {app} will be able to start, pause, resume, stop and cancel a dictation, show or hide the Bead, and set the Mode or language. It gets no text. · {app} will also receive the text of dictations it starts. · {app} will be able to change Just Talk's settings. Sensitive ones still ask you. | Allow | Under `.read`: "What {app} does with your words is up to {app}." Showing the Bead does not end a hide "In this app". |

Other red switches (clipboard, live typing, checks, hiding the Bead, showing it again in a banking, payment or password-manager app, retention) confirm with the sentences in [`modes-and-customization.md`](../product/modes-and-customization.md) §10.1. Consent for voice enrolment waits for D14.

### 4.15 First run

Steps are named, not counted, and every one has Back and "Not now" (JT-ONB-03). DISC-3 comes between "How should Just Talk appear?" and "Two steps in Android's settings". The keep-awake step is in §4.13.

| Key | English text | Where | Notes |
|---|---|---|---|
| `onb.back`, `onb.not_now` | Back · Not now | Every step | **B.** |
| `onb.step.try`, `.ways`, `.disclosure`, `.find`, `.practice`, `.tidy`, `.awake` | Try it · Ways in · Permission · Switch it on · Practice · Clean-up · This phone | The step's name, at the top of its screen | |
| `onb.device.untested` | This is a {name}. We have not tested here yet: {value}. | First screen, on a tablet, foldable, Chromebook or DeX (JT-ONB-03) | `{name}` is that kind of device. `{value}` comes from the compatibility page. |
| `onb.welcome.title` | Say it. It lands where you type. | Welcome | |
| `onb.welcome.body` | Dictation beside your own keyboard. Works offline. No account. | Welcome | |
| `onb.example.said`, `onb.example.written` | You say: um so can we meet at two, no, at three · It writes: So can we meet at three? | Welcome, before anything is asked for (JT-ONB-01) | Each language needs its own sample, checked against its own rules. |
| `onb.welcome.go`, `onb.welcome.import` | Try it now · I have a setup file | Buttons | |
| `onb.lang.line` | {language}, from your phone · Change | Try it (JT-ONB-02) | Spoken: "Language: {language}, from your phone. Change". |
| `onb.lang.covered` | {language} meets our quality bar on this phone. | Under it, only if the published table says so (JT-QA-02) | |
| `onb.lang.starter_gap` | The starter model does not know {language}. Download {engine} ({size}) to begin. | In place of the practice box | Text button, from M2 only: "Use this phone's own recogniser". |
| `onb.lang.not_ready` | {language} is not ready yet. | In its place, when there is no model to download either | |
| `onb.lang.not_covered` | On this phone, {language} is below our quality bar. {provider} with your own key meets it. You can still start here. | Under the language (M2) | If none does: "No engine we have tested meets it yet." |
| `onb.try.title` | Tap the Bead and say something. | Try it | |
| `onb.try.note` | It works with only the microphone allowed. | Under it | |
| `onb.try.box` | Practice box | Label on the box, here and in Practice | |
| `onb.try.heard` | Heard you with the microphone | Result | |
| `onb.try.recognised` | Recognised on this phone in {seconds} s, offline | Result, measured | |
| `onb.try.download`, `onb.try.download.detail` | A better model for {language} is downloading · You never have to wait for it. | Card, after the first success (JT-ONB-01) | |
| `onb.try.progress` | {done} of {size} · On Wi-Fi | Under its bar | |
| `onb.try.mobile` | Download on mobile data instead · {size} | Text button without Wi-Fi | |
| `onb.try.memory` | Needs {memory} of memory while it runs. | Under the download | |
| `onb.try.next`, `onb.try.again` | Use it in other apps · Try again | Buttons | |
| `onb.ways.title` | How should Just Talk appear? | Ways in | |
| `onb.ways.bead.title`, `onb.ways.bead.body` | The Bead · A floating mic button beside your own keyboard. | The first choice, tagged "Recommended". Both can be chosen. | With no Bead to offer, always so in M1a, only the keyboard shows. |
| `onb.ways.bead.needs` | Needs: Microphone · Accessibility access | Choice | |
| `onb.ways.kbd.title`, `onb.ways.kbd.body` | The Just Talk keyboard · A voice keyboard you switch to when you want to talk. Yours comes back by itself. | The second choice | |
| `onb.ways.kbd.needs` | Needs: Microphone · Adding as a keyboard | Choice | |
| `onb.ways.bank` | Some bank apps refuse to open while the Bead's access is on. If you use one, the keyboard is the better choice. | Under the choices, wherever the Bead is offered | |
| `onb.ways.bank.named` | You have {app}. It is known to refuse to open while the Bead's access is on. We recommend the Just Talk keyboard. | In its place, when a listed finance app is installed (JT-ONB-03, D21). The keyboard then comes first and carries "Recommended". | The list is short, bundled and published; the bank matrix fills it. `bank.limits`, `.restart` and `.installed` are said here too. |
| `onb.ways.bank.checked` | Checked on this phone against our published list. Nothing is stored or sent. | Under it | Also on the page behind `priv.notices`. |
| `onb.ways.bank.anyway` | Set up the Bead anyway | Text button there | |
| `onb.kbd.voice_key` | Your keyboard's microphone key opens the first voice keyboard it finds. If the phone's own voice typing opens instead, switch that off in the keyboard list. | After the Just Talk keyboard is added | Shown to everyone: Just Talk does not check which one is first. |
| `onb.ways.note` | You can use both, and change this any time. | Foot | Android 10–12, with no Bead choice: "The Bead needs Android 13 or later. On this phone the Just Talk keyboard is the way in." In M1a, on later versions, the line is left out. |
| `onb.ways.go` | Continue | Main button | |
| `onb.show.title` | Where should the Bead show? | Practice, under the practice box, once the Bead is on (JT-BEAD-03) | Choices in §3.3. |
| `bead.show.apps` | Show the Bead in these apps | Title of the list behind "Only in apps I choose": here, and in Bead › Behaviour | A plain list of apps in M1b. From M2, App Rules hold the same choice. |
| `onb.find.title` | Two steps in Android's settings | Switch it on | |
| `onb.find.seen`, `onb.find.on` | What you will see · Turn this on | Diagram; label on "Use Just Talk" | |
| `onb.find.leave` | Leave this for later | Label on "Just Talk shortcut" | |
| `onb.find.shortcut` | The shortcut is for bank apps that refuse to open beside Just Talk. Hold both volume keys to switch Just Talk off, and again to bring it back. | Under the diagram (JT-ONB-05) | Setting it up is offered later (§4.13), never here. |
| `onb.find.step1` | Tap "Installed apps" or "Downloaded apps", then Just Talk. | Step | Names reported per maker (research 04 §2.4): **to prove in a spike.** |
| `onb.find.step2` | Turn on "Use Just Talk" and choose Allow. | Step | Same. |
| `onb.find.restricted` | If Android says the setting is restricted, we will show you the one extra step. | Info card. Leads to `off.cause.restricted`, §4.12. | |
| `onb.find.go`, `onb.find.back` | Open Android's settings · Just Talk brings you back here by itself. | Main button and its note | |
| `onb.trap.shortcut.title` | That was the shortcut switch | The shortcut is on and the main switch is off | |
| `onb.trap.shortcut.body` | It only sets up a way to turn Just Talk on and off. Turn on "Use Just Talk" as well. | Same | Shortcut settings can be read: **verified at source**, research 11 §2. |
| `onb.trap.granted` | Accessibility access is on. | On return | |
| `onb.trap.talkback.title`, `onb.trap.talkback.body` | TalkBack is on now · It changes how touch works: tap once to select, twice to open. If you did not mean to switch it on, turn it off in Settings › Accessibility › TalkBack. | On return, if it came on during set-up (JT-ONB-05) | Button: "Open TalkBack settings". Path per maker: **to prove in a spike.** |
| `onb.practice.title` | Now hold it for a quick one. | Practice (JT-ONB-04) | |
| `onb.practice.title.tap` | Now try it yourself. | In its place in a tap-only set-up or while an assistive service runs. `onb.practice.hold` and `.keep` are then left out. | |
| `onb.practice.start` | Start, then finish | Checklist, there, in place of `onb.practice.tap` | |
| `onb.practice.more_button` | Open More beside the Bead | Checklist, last, in the Accessible set-up | |
| `onb.practice.tap`, `onb.practice.hold` | Tap: hands-free · Hold: let go to finish | Checklist | States: To do · Doing it now · Done. |
| `onb.practice.keep` | Hold, then Keep listening | Checklist | |
| `onb.practice.cancel`, `onb.practice.undo` | Cancel, then get it back · Undo what was typed | Checklist | |
| `onb.practice.more` | Try more: a message · an email · a quiet voice | Optional | |
| `onb.practice.box` | Your words will appear here | Placeholder | |
| `onb.practice.next` | Next | Main button | |
| `onb.practice.again` | You can practise again from Health. | Foot (JT-ONB-07) | |
| `onb.tidy.title` | How tidy should it be? | "How tidy?" (M2, D19) | |
| `onb.tidy.sample` | You say | Above one spoken sample, shown both ways | |
| `onb.tidy.tidy` | Takes out ums, repeats and quick corrections. Never writes a word you did not say. | Tidy, tagged "On this phone" | |
| `onb.tidy.limit` | Tidy does not follow longer changes of mind. A rewrite can. | Under both | The honest difference (JT-ONB-07). |
| `onb.tidy.rewrite` | Rewords it to read better, and can add words. Text goes to a service you choose, with your own key. | Rewrite, tagged "Your key" | |
| `onb.tidy.go`, `onb.tidy.note` | Use Tidy · Change it per app later. The original is always kept. | Main button; foot | Choosing Rewrite opens DISC-7 and makes Clear the default Mode. |
| `onb.names.title` | Teach it your names | Optional (JT-ONB-07, M2) | **B.** |
| `onb.names.body` | Share something that has your names in it: text, a plain-text or Markdown file, a chat export or a contact card. Just Talk lists the unusual names it finds, on this phone, and you tick the ones to keep. Nothing is uploaded. | Same | |
| `onb.names.go` | Choose a file | Main button | |

### 4.16 Engines and models

| Key | English text | Where | Notes |
|---|---|---|---|
| `eng.intro` | Engines turn your voice into text. Choose where that happens. | Top | |
| `eng.tier.phone`, `eng.tier.keys` | On this phone · Your keys | Headings | **B.** |
| `eng.heads` | Speech · Clean-up · Models | The other headings | |
| `eng.tier.recogniser` | This phone's own recogniser | Row (M2). Not in the offline edition. | Under it: "Where audio goes depends on the phone". With "Offline only" on: "Off while "Offline only" is on, because another app does the work". |
| `eng.starter` | Starter model · came with the app | Row | |
| `eng.starter.stays` | This phone stays on the starter model. It does not have the memory for a larger one. | Engines and Try it, on phones too small for the main engine | |
| `eng.for.main`, `eng.for.light`, `eng.for.wide` | The main engine, where the phone has the memory for it. · Lighter, for phones with less memory. English. · For languages the others do not cover. | Under Parakeet, Moonshine and Whisper. The last with `eng.below_bar` where it applies. | |
| `eng.recommended` | Recommended for this phone | Tag on one engine, chosen by the phone's class and language (speech-pipeline.md §4.3) | |
| `eng.in_use`, `eng.in_use.for` | In use · In use for {name} | Tag on an engine | `{name}`: a Mode, or "Live text". |
| `eng.accuracy.none` | Accuracy: not measured yet | Each engine, until the published table has a result (T8) | |
| `eng.more` | More engines | Folds away the speech engines that are neither in use nor recommended | |
| `eng.row` | {engine} · {size} · needs {memory} of memory | Before download (JT-ENG-03) | |
| `eng.size`, `eng.speed_here`, `eng.accuracy` | Size · Speed here · Accuracy | Labels on the engine in use. Values: "{size}, installed", "10 s of speech in {seconds} s", "not measured yet". | The speed is this phone's own (`eng.speed`). |
| `eng.remove` | Remove | Button on a downloaded engine | Spoken: "Remove {engine}". |
| `eng.languages` | {count} languages | Row | Plural forms. |
| `eng.download` | Download on Wi-Fi | Button | |
| `eng.downloading`, `eng.waiting`, `eng.ready` | Downloading · {percent} · {done} of {size} — Paused. Waiting for Wi-Fi. — Ready | Row | |
| `eng.speed`, `eng.speed.result` | Run speed test · Ten seconds of speech took {seconds} s on this phone. | Button; result | |
| `eng.selftest.pass`, `eng.selftest.fail` | Self-test passed · Self-test failed: this model did not produce the expected text | Result | |
| `eng.selftest.slow` | This phone usually needs more than {seconds} s for a rewrite, so you would often get the Tidy text. Use your own key for rewrites, or stay with Tidy. | Result for Rewrite on this phone (JT-ENG-02) | |
| `eng.versions` | Versions and changes | Row. Under it: "{engine}, pinned · roll back any time" | |
| `eng.updated` | {engine} was updated to {name}. See what changed, or roll back. | History dot, once (JT-ENG-05) | |
| `eng.keys.note` | With your own key, audio or text goes straight from this phone to that provider. Just Talk has no server in between. | Under the providers | |
| `eng.provider.both`, `eng.provider.speech`, `eng.provider.on` | Speech and clean-up · Speech only · Connected | Under a provider; its state once a key is saved. Before that the button is "Add key". | |
| `eng.server`, `eng.server.detail`, `eng.server.go` | Your own server · An address you choose · Set up | Last row under Your keys | |
| `eng.keys.stored` | Your key is stored in this phone's keystore. It is never exported. | Key set-up | |
| `eng.keys.local_http` | This address is not encrypted. Anyone on this network could listen in. | Own server on a local network without https | |
| `eng.keys.local_refused` | Android does not let Just Talk reach devices on your network. Allow it to use this server. | Same page, on Android 17 and later, when its local-network permission is refused (JT-ENG-06). Not needed until the app targets Android 17. | Button: "Open permission settings". |
| `eng.fallback` | If {provider} cannot be reached, {name} runs on this phone instead. | Mode editor; engine page | `{name}` is an engine or a level. |
| `eng.tidy.detail`, `eng.rewrite.remote` | Rules on this phone, always available · Sends your text, not audio | Under Tidy; under a provider used for clean-up | |
| `eng.rewrite.limit` | If a rewrite takes longer than {seconds} s, the Tidy text goes in. | Under the clean-up engine. Default 1.5 on the phone, 3 with a key (JT-ENG-02). | |
| `eng.below_bar` | This model is below our quality bar for {language}. Its text will be marked. | Before it may stand in for a remote engine | |
| `eng.doubt.two`, `eng.doubt.one`, `eng.doubt.off` | Marks doubtful words by comparing two engines · Marks the words this engine is unsure of · Cannot mark doubtful words | Engine page: whichever is true on this phone (JT-FIX-01) | |
| `eng.rewrite.phone` | Rewrite on this phone. Beta, English. Needs about {memory} of memory. | Row, only on phones that pass the self-test (M2) | Opt-in. |
| `eng.bar` | Where this phone cannot meet our quality bar for a language, we say so here and offer the engine that can. | Languages | |
| `eng.own_file.title`, `eng.own_file.detail` | Bring a model file · Unverified, must pass a self-test | Row under Models (JT-ENG-09) | |
| `eng.own_file` | Unverified. Just Talk has not checked this model or its licence. Using it under its terms is up to you. | On its own page | |
| `eng.own_file.rules` | It must pass the self-test, and Just Talk never chooses it by itself. | Under it. Licence, if the file has one: "Stated in the file". | |
| `eng.credit` | {credit} · {licence} | Foot of a model's page | From the licence register. The licence opens its text. |
| `eng.credit.changes` | {changes} | Line under it | The register's own words, which name who did it, Just Talk included: "Converted and quantised by ‹who›." For a file nobody changed: "Unchanged." Every model has this line. |
| `lic.title`, `lic.note` | Licences and credits · Every licence is stored in the app and opens offline. | Settings › Pro and about | |
| `lic.groups` | Speech models · Language models · Software · Fonts · Data and sound | Headings | Licence texts and credits are never translated. |

### 4.17 Receipt lines

Labels are in the interface typeface, values in the mono typeface.

| Key | English text | Where | Notes |
|---|---|---|---|
| `rcpt.engine` | Speech engine | Label | |
| `rcpt.engine.local`, `rcpt.engine.remote` | {engine}, on this phone · {engine} at {provider}, with your key | Value | |
| `rcpt.engine.recogniser` | {name}, this phone's own recogniser | Value | `{name}` as the phone reports it. |
| `rcpt.audio` | Where audio went | Label | |
| `rcpt.audio.local`, `rcpt.audio.remote` | On this phone · Sent to {provider} | Value. The first only if nothing left: no request, no recogniser, no automation. | **B.** |
| `rcpt.audio.recogniser` | Handled by {name} | Value. Second line: "Just Talk kept the recording until {date}." | **B.** |
| `rcpt.cleanup` | Clean-up | Label | |
| `rcpt.cleanup.local`, `rcpt.cleanup.remote` | {name}, on this phone · {name}, text sent to {provider} | Value; `{name}` is the Mode or level | |
| `rcpt.cleanup.skipped` | Tidy only. This one did not need the language model. | Value, in a Rewrite Mode only. Translate and Custom Modes always use the model (brief §7.3). | |
| `rcpt.cleanup.none` | None. Every word as said. | Value for Exact | |
| `rcpt.below_bar` | Written by a model below our quality bar for {language} | Extra line; mark in History | |
| `rcpt.read` | Text box read | Label | |
| `rcpt.read.landing` | {chars} characters around the cursor, for spacing and to check the text arrived | Value. After a look at the whole text box, the sentence of `log.landing.verify` follows; after Undo or a change, that of `log.landing.undo`. | Plural forms. |
| `rcpt.read.names`, `rcpt.read.none` | Names on screen, for spelling. Stayed on this phone. · Nothing | Value | |
| `rcpt.read.shared` | Names on screen and {chars} characters, sent to {provider} | Value | |
| `rcpt.learning` | Learning window | Label; value "{seconds} s, nothing learned" (`rcpt.learning.none`) | Only when the window was open. |
| `rcpt.typed` | Typed in by | Label | |
| `rcpt.typed.direct`, `rcpt.typed.keyboard` | Direct input · Just Talk keyboard | Value | |
| `rcpt.typed.paste` | Paste. What you had copied was replaced. | Value | |
| `rcpt.typed.set` | Set as the text of an empty box | Value, ladder step 4 | |
| `rcpt.typed.kept` | Not typed in | Value, with the reason from §4.9 | |
| `rcpt.result.inserted` | The app showed the change | Value beside the label "Inserted" | |
| `rcpt.result.checkit` | Sent. Nothing confirmed it. | Value beside "Check it" | |
| `rcpt.kept_until` | Audio kept until | Label; value {date}, or "Not kept" (`rcpt.kept_until.none`) | |
| `rcpt.checks` | Checks | Label (the guard) | |
| `rcpt.checks.pass` | Numbers, names, pronouns and "not" all kept | Faithful, passed | In a language without word lists: "Numbers and names kept. Pronouns and "not" were not checked." |
| `rcpt.checks.fallback` | The rewrite failed a check, so Tidy was used instead: {reason} | Faithful, failed. Also raises the dot in History. | Reasons: "a number changed", "a name changed", "a pronoun changed", "a "not" went missing", "too much changed", "it answered instead of writing". |
| `rcpt.checks.transform_fail` | The result failed a check and was not typed in: {reason} | Transform, failed. Never falls back silently. | Reasons: "it answered instead of writing", "it is in the wrong language", "it ran on too long". |
| `rcpt.checks.transform_doubt` | Typed in, with a doubtful word marked: {reason} | Transform, when a number or a name changed. Also raises the dot in History. | Reasons: "a number changed", "a name changed". Pronouns are not checked here. |
| `rcpt.checks.off` | Checks were off for this Mode | Off profile | |
| `rcpt.recovered` | Recovered after Just Talk was stopped | Extra line, and a mark in History | Recognised and tidied on the phone only, until the person taps. |
| `rcpt.unknown` | Not recorded | Any field lost when the app was stopped | Never "Nothing". |
| `rcpt.hook_timeout`, `rcpt.target` | See §4.24 | | |
| `rcpt.why`, `rcpt.sent` | Why these settings? · Show exactly what was sent | Links (JT-MODE-07) | Second: **B.** |
| `rcpt.week.none` | Just Talk has sent nothing off this phone this week | Privacy and data. With `priv.not_counted`; `priv.recogniser_used` takes its place in a week when that ran. | The weekly form of `priv.none_left`. |
| `rcpt.week.some` | Just Talk has sent {count} dictations off this phone this week, to {provider} | One line per provider | Plural forms. |

### 4.18 Access log entries, by read class

A row is `{time}` · `{app}` · tag · sentence. Times are exact, never relative.

| Key | English text | Where | Notes |
|---|---|---|---|
| `log.intro` | Every time Just Talk looked at a text box, and every time another app used Just Talk. | Top. Before M3, only the first half. | |
| `log.filter` | All · Text read · Sent off phone | Filters, M2. In M1b the log is a plain list. | |
| `log.tag.placement`, `log.placement` | Placement · Where the text box is and what kind, to place the Bead. No text read. | Class Placement | |
| `log.tag.landing`, `log.landing.spacing` | Landing check · {chars} characters around the cursor, for spacing and capitals | Class Landing check | Plural forms. |
| `log.landing.verify` | The whole text box, {count} times, to check that it was empty or that the text arrived. Kept {chars} characters. | Same: once when the app gave no sign, before and after an empty box was filled in one step, and once for Insert again | Plural forms: "once". |
| `log.landing.confirm`, `log.landing.undo` | {chars} characters around the cursor, to check whether the text arrived · The text Just Talk typed, and {chars} characters around it, to check that nothing had changed before {name} | Same. The first also before a dictation ends Kept. | `{name}`: "Undo", "Original", "another Mode" or "a fix". |
| `log.landing.live` | {chars} characters around the cursor, for live typing | Same (M2) | |
| `log.landing.replace` | The {chars} characters you had selected, held as long as Undo is offered | Same, when a dictation replaced a selection | |
| `log.tag.context`, `log.context.names` | Context · Names on screen, for spelling. Stayed on this phone. | Class Context | |
| `log.context.address` | The site's name, to pick your rule. Stayed on this phone. | Same, website rules | |
| `log.context.selection` | The text you selected, for {name} | Same | `{name}`: Edit by voice, Ask or Apply a Mode. |
| `log.context.app_kind`, `log.context.template`, `log.context.clipboard` | The kind of app, for the language model. · {chars} characters around the cursor, for {name}. · What you had copied, for a snippet of yours. | Same (M2) | `{name}`: the Mode that asks for it. |
| `log.tag.context_sent`, `log.context.sent` | Context · sent — Names on screen and {chars} characters, sent to {provider} with your dictation | Same, shared | |
| `log.tag.learning`, `log.learning` | Learning window · Watched this text box for up to 30 seconds, to learn from your corrections | Class Learning window | |
| `log.masked` | Today: {count} password boxes left alone. | One line a day | No app and no time: a list would show where and when someone signs in. Plural forms. Code boxes join it only once a spike shows that they can be recognised. |
| `log.auto.control` | {app} started a dictation. It got no text. | Automation, Control | |
| `log.auto.read` | {app} received the text of a dictation it started. | Read text | |
| `log.auto.settings` | {app} changed a setting: {name}. | Change settings | |
| `log.auto.recogniser` | {app} asked for speech recognition and received the text. | While `ways.recogniser` is on (M3) | |
| `log.total.zero` | No screen text has left this phone since {date}. | Foot, computed | `{date}` is the oldest day the log still covers. A selection sent by Edit by voice, Ask or Apply a Mode counts. |
| `log.total.some` | {size} of screen text has left this phone since {date}, to {provider}. | Foot otherwise | |
| `log.retention` | Kept for {retention}. | Foot. 30 days unless changed. | |
| `log.keep_nothing` | This log holds no words, so "Keep nothing" does not stop it. | Foot, while "Keep nothing" is on | |
| `log.export` | Export this log | Button, M2: this log alone, from this screen (JT-PRIV-04) | |
| `log.clear` | Clear this log | Button. After it, `{date}` in the total is the day of the clearing. | |

Hidden apps, Pause and Bank mode leave no row, because nothing was read. The Just Talk keyboard does leave one if it is used in a hidden app. The log is never part of a backup, a pack or the full export (JT-PRIV-04). Armed time for an always-listening feature has no string: the only one is D15, unscheduled.

### 4.19 Error messages, by who is responsible

Every error says what happened, who is responsible and what is safe. The party is in the sentence, not in a code. In passing lines the on-device result has already been used.

| Key | English text | Where | Notes |
|---|---|---|---|
| **The phone** | | | Also: microphone and storage cards, §4.10 |
| `err.phone.offline` | This phone is offline, so {provider} could not be reached. The on-device result was used. | Passing line; Receipt | |
| `err.phone.memory` | This phone closed the speech engine to free memory. Your audio is safe. | Card, "Try again" | **Vendor documentation**, research 08 §7.3. |
| `err.phone.download` | This phone lost Wi-Fi, so the download stopped. It will carry on from {percent} when Wi-Fi is back. | Model row; notification | |
| **The app you were typing in** | | | `checkit.reason.*`, §4.6; `kept.reason.known`, `.refused`, `.unchanged`, `.too_long`, §4.9 |
| **Your provider or key** | | | Also: `needs.remote.*`, `needs.key.*` and `needs.key_missing.*`, §4.10 |
| `err.key.refused` | {provider} did not accept your key. | Passing line; engine page | |
| `err.key.limit` | {provider} says this key is over its limit or out of credit. | Same | "Says": Just Talk reports, it does not judge. |
| `err.key.slow` | {provider} took longer than {seconds} s. The on-device result was used. | Passing line; Receipt | The limit is the person's (default 15 s). |
| `err.key.error` | {provider} returned an error. The on-device result was used. | Same. The provider's own text is on the Receipt, unedited. | |
| `err.key.language` | {provider} does not handle {language} with the model you chose. | Engine page; Mode editor | |
| `err.key.no_fallback` | {provider} did not answer, and no engine on this phone handles {language} well. Your audio is safe. | Card, "Try again" (JT-ENG-02) | |
| `err.key.server` | Your server did not answer. The on-device result was used. | Passing line; Receipt | |
| **Google Play** | | | `pro.play.failed`, `pro.pending`, `pro.restore.*`, §4.22 |
| **Just Talk** | | | |
| `err.jt.engine` | This is a Just Talk fault: the speech engine stopped. Your audio is safe in History. | History, on the dictation | The card is `needs.engine.*`. |
| `err.jt.model_check` | This model file failed its check, so Just Talk did not use it. Download it again. | Model row | |
| `err.jt.typing` | This is a Just Talk fault: it could not finish typing this in. The text is kept for you. | Kept card | |
| `err.jt.unknown` | Just Talk hit a fault it does not have a name for. Your audio is safe in History. | Card, "Report a problem" | The only catch-all; its use is reviewed each release. |
| `err.jt.update` | This update of Just Talk could not read one of your settings and reset it: {name}. "Undo last change" brings the old value back. | Home, once | |

### 4.20 Import review sheet

Every import opens this sheet (JT-STU-09).

| Key | English text | Where | Notes |
|---|---|---|---|
| `imp.title` | Add this pack? | Title | |
| `imp.source` | "{name}" · a file you opened · {count} items | Under it | Plural forms. Twin, for a team pack's address: "{name}" · from {host} · {count} items. |
| `imp.author` | The file says it is by {name}. Just Talk cannot check that. | Under it | |
| `imp.contents`, `imp.asks` | What is in it · It asks for | Headings | |
| `imp.kind` | Mode · App Rule · Skin · Gesture · Snippets · Words · Template · Settings | Kind label | |
| `imp.item.clash`, `imp.item.wait` | {value} · you have one too — {value} · adds a short wait to every tap | Under an item, after its kind: a clash; a double-tap gesture | `{value}`: the kind. |
| `imp.off` | These arrive unticked. Tick only what you want. | Under "It asks for" | |
| `imp.ask.context` | Read names on screen. Used on this phone to spell them right. | Unticked item | If a Mode may share them: "Read names and text near the text box, and send them to a remote engine." For a website rule: "Read the address of the page you are on. It stays on this phone." For a snippet that uses the clipboard: "Read what you have copied, each time you say {word}." |
| `imp.ask.network` | Send text to a remote engine. {name} would send your text off this phone to be rewritten. | Unticked item | |
| `imp.ask.send` | Press send in {app}. Each message would be shown first with a short countdown, so you can stop it. | Unticked item | As `review.count.send`. If the Mode's review step waits for Insert: "Press send in {app}. Each message would be shown first and goes only when you tap Insert." |
| `imp.ask.automation` | Run an automation after each dictation. | Unticked item | |
| `imp.ask.guard` | Use weaker checks on rewrites. | Unticked item | |
| `imp.ask.replace` | Write {value} every time you say {word}. | Unticked item, when it would change a common word, a number or a negation | |
| `imp.ask.address` | Put the web address {value} into your text every time you say {word}. | Unticked item, when a word or snippet inserts a web address | For a bank account, payment card or wallet number: "Put the account number {value} into your text every time you say {word}. Check that it is the right one." |
| `imp.ask.keys` | Start from a hardware key. Android would show every key press to Just Talk, which acts on {name} only and keeps none of them. | Unticked item | As DISC-10. |
| `imp.ask.live` | Type while you speak. Words would appear in the text box as you talk, and may be corrected as you go. | Unticked item | |
| `imp.ask.paste` | Paste in {app}. Each time, what you had copied would be replaced. | Unticked item | |
| `imp.ask.hide` | Hide the Bead in {app}. You could bring it back from the tile or Health. | Unticked item | |
| `imp.ask.show` | Show the Bead in {app}, where it is hidden now. | Unticked item | For banking, payment and password-manager apps, add: "Just Talk could read text boxes in banking, payment and password-manager apps." |
| `imp.ask.setting` | Change {name} to {value}. | Unticked item, for any other setting on the red list (brief §11.1) | |
| `imp.restore` | A restore point is saved first. One tap undoes the whole import. | Above the buttons | |
| `imp.clash` | You already have a Mode called "{name}". | Clash row; one sentence per kind | |
| `imp.clash.choices` | Keep mine · Take theirs · Keep both | Choices | **B.** |
| `imp.add`, `imp.cancel` | Add {count} items · Cancel | Buttons | Plural forms. |
| `imp.done` | Added {count} items · Undo import | After import | Plural forms. |
| `imp.refused.endpoint` | This pack tries to add an engine address. Packs cannot do that, so that part was left out. | Note | |
| `imp.refused.newer` | This file was made by a newer version of Just Talk. Update Just Talk to open it. | In place of the sheet | |
| `imp.refused.not_pack` | This file is not a Just Talk pack. | In place of the sheet | |
| `imp.team.update` | "{name}" has an update. See what changes before it is applied. | Team packs (M3) | |
| `imp.team.wins` | Where they differ, your own entries win. | Under the diff | |
| `imp.team.key` | Signed by {name}. Fingerprint: {value}. Compare it with the one they gave you. | First import of a signed pack (brief §10.6) | Buttons: "Accept this publisher" · "Cancel". |
| `imp.team.key_changed` | This update is signed with a different key from the one you accepted, so Just Talk refused it. Ask {name} why. | In place of the sheet | |
| `pack.key.export`, `pack.key.export.detail` | Export your signing key · For moving to another phone. Choose a passphrase. Anyone who has this file and the passphrase can publish updates in your name. | Where a publisher signs packs (M3, brief §10.6) | It is never in a normal export or a backup. |

### 4.21 Proposals: learned rules, words and the Accessible set-up

After three repeats in one app, one line asks (JT-MODE-08). It takes the place of the caption under Undo, or sits on the panel the person's own action opened, so there is still one passing element. No answer counts as Not now. Never while the microphone is open.

| Key | Question | Reason line, or the rule's own explanation |
|---|---|---|
| `learn.original` | Use Word for word in this app? (**B**) | You chose Original here three times. |
| `learn.full_stop` | Leave off the final full stop in this app? | You removed it here three times. Only while the Learning window is on. |
| `learn.mode` | Use {mode} in this app? | You switched to {mode} here three times. |
| `learn.language` | Use {language} in this app? | You switched to {language} here three times. |
| `learn.position` | Keep the Bead here in this app? (**B**) | You moved it from the same place three times. Shown on a strip beside the Bead. |
| `learn.hide` | Always hide here? (**B**) | You have hidden it here three times. On the Hide sheet itself. Only hides that end by themselves count. |
| `learn.kind` | Use {mode} in {name}? "Use Message in messaging apps?" (**B**) | Offered once, after the first dictation in such an app; `{name}` is the kind of app. In App Rules: "You said yes to each Mode. None switches on by itself." |

| Key | English text | Where | Notes |
|---|---|---|---|
| `learn.yes`, `learn.not_now`, `learn.never` | Yes · Not now · Never ask | The three answers | **B.** |
| `learn.done` | Saved as a learned rule for {app} · Undo | After Yes | |
| `learn.never.done` | Just Talk will not suggest this for {app} again. | After Never ask | Covers this app and this change. |
| `learn.tag`, `learn.reason` | Learned · Learned on {date}. {reason} | App Rules list; the rule | In the list the reason is short: "You switched three times". |
| `word.add.title` | Add "{word}"? | Behind the dot in History, never a pop-up, with a daily cap (JT-DICT-03) | |
| `word.add.reason` | You fixed it twice this week. | Under it | Plural forms on the number. |
| `word.add.yes`, `word.add.no` | Add · Not now | Buttons | |
| `preset.accessible.title` | {name} is on. Use the Accessible set-up? | From M1b, when an assistive service is detected | `{name}` as the phone shows it. |
| `preset.accessible.body` | Tap only, no slides, labels on. A larger Bead with a stronger outline and a More button beside it. Larger Live text, longer waits, sounds on. The Just Talk keyboard stays open until you send it back. You can change each one later. | Under it | Brief §10.3. |
| `preset.accessible.yes` | Use it | Text button: "Not now" | |
| `preset.accessible.finish` | Finish by itself when you pause? | Next question | Off by default (JT-CAP-05); already on in this question when Voice Access is running. |
| `preset.accessible.finish.voice` | In {language} this is the only way to finish by voice. | Under it, where the language has no live text on this phone | |
| `preset.accessible.key` | Start with a key or switch? | Next question. Opens DISC-10. | |
| `preset.accessible.echo` | The microphone can pick up your screen reader. Headphones help. | With a screen reader | Accessibility.md §4.1. |
| `field.nolearn.title` | {app} asks keyboards not to learn from this text box. Dictate here? | Once per app (JT-MODE-06) | |
| `field.nolearn.body` | Dictations here stay out of History unless you change that. | Under it | |
| `field.nolearn.yes`, `field.nolearn.no` | Dictate here · Not in {app} | Buttons | In a browser the first does not cover a password box whose text is being shown: there the question comes each time. |

### 4.22 Pro, the unlock switch and the one rating ask

1. Never during a dictation, and never on the Bead, a panel, a card, a "Bead is off" screen or a notification.
2. Only after the person opens something marked Pro. Nothing reminds them after "Not now".
3. What stays free is listed before what Pro adds.
4. Nothing in M1a, M1b or M2 is Pro ([`pricing-and-packaging.md`](../product/pricing-and-packaging.md)), so until M3 only `pro.none_yet` shows.

| Key | English text | Where | Notes |
|---|---|---|---|
| `pro.tag` | Pro | On every Pro row | **B.** Not translated. Spoken: "Pro feature". |
| `pro.none_yet` | There is nothing to buy yet. Everything in this build is free and stays free. | Pro page | |
| `pro.sample` | This is a sample. Try everything here. Saving your own work needs Pro. | Top of a Pro tool before it is bought (brief §15) | There is no timed trial. |
| `pro.notice` | From {date}, {name} changes to {value}. | Pro and about, and the changelog, at least 30 days before a price or a published limit changes (brief §2) | `{name}`: "the price of Pro", or the limit in plain words. |
| `pro.locked` | {name} is part of Pro. | Sheet, when the person tries to keep something made in a sample, with the price, Buy, the switch below, and "Not now". A Pro item with nothing to show, such as an automation grant or a longer audio file, opens the Pro page. | |
| `pro.title`, `pro.terms` | Just Talk Pro · One purchase. No subscription. | Settings › Pro and about | How long it covers updates is D2, so no string says. |
| `pro.free` | Free, and stays free: dictation on this phone, every Mode and App Rule, Words, History, Receipts and Health. No word limits. | First block | |
| `pro.adds` | Pro adds | Heading; the list is generated | |
| `pro.assistive` | Free for everyone: hands-free start and stop, hardware and switch triggers, and the automation that assistive technology needs. | Page | Brief §15. |
| `pro.buy`, `pro.restore` | Buy Pro · {price} — Restore purchase | Buttons | |
| `pro.play` | Bought, restored and refunded through Google Play. | Under them (JT-SUP) | |
| `pro.play.check` | Just Talk asks Google Play about your purchase only on this page, after you buy, when you restore, or, until a purchase is complete, when you open the app. | Under it | |
| `pro.play.failed` | Google Play could not complete the purchase. Just Talk charged nothing. | After a failure | |
| `pro.pending` | Payment pending with Google Play. | Page | |
| `pro.unconfirmed` | Just Talk could not confirm your purchase. Try "Restore purchase". | Page | Just Talk's fault, not Google Play's. |
| `pro.restore.found` | Found your purchase. Pro is unlocked. | After Restore | |
| `pro.restore.none` | Google Play found no Pro purchase for the account it is signed in to. If you used another account, switch to it in the Play Store and try again. | After Restore | |
| `pro.restore.offline` | Google Play did not answer. Pro features you already had keep working. | After Restore | |
| `pro.beta` | Pro feature. Unlocked in this test build. Needs Pro from version {name}. | On that feature's screen, test builds only | |
| `pro.rely.switch` | I rely on voice input | Switch; Pro page and sheet (D12) | **B.** |
| `pro.rely.detail` | Turn this on if voice is how you write. It unlocks the rest of Pro at no charge. We ask for no proof and keep no record. | Under it | Left out of every backup, so this stays true. |
| `pro.rely.done` | Pro is unlocked on this phone. | After it | |
| `rate.ask` | Would you rate Just Talk on Google Play? This is the only time it will ask. | One card on Home, once ever, the same whatever the answer (brief §10.4) | Never "Is it working for you?" first. |
| `rate.go`, `rate.report`, `rate.no` | Rate on Google Play · Report a problem · No thanks | Buttons, equal weight | |

### 4.23 The rest of the app

Recorded here so that the catalogue is the one list.

| Key | English text | Where | Notes |
|---|---|---|---|
| `home.title` | Ready beside your keyboard | Status line at the top of Home; opens Health. Only when Health passes: otherwise `health.home.fix` stands there. | |
| `home.body`, `home.body.bead` | Tap a text box and talk. · The Bead appears beside your keyboard. Tap it and talk. | The lesson under it, only until the first successful dictation. The second once the Bead is on. | |
| `home.note`, `home.latest`, `home.history` | Dictate a note · Latest · Open History | Home. The first is the large button and makes a real note, kept in History until Notes ship (M2). | A Kept dictation nobody has dealt with stands above Latest, with `kept.tag` and one button, `kept.copy`; it opens its History page. |
| `home.notes` | Notes | Row under Latest (M2) | |
| `capture.to.history`, `capture.to.notes`, `capture.to.clipboard` | This goes to History. · This goes to Notes. · This is copied when you finish, and kept in History. | Under the timer on the one in-app recording screen: from Home, the widget, and the tile with the Bead off. The second from M2. The third is for the tile; from M2 it ends "and kept in History and Notes." | Its buttons are `pill.cancel` and `pill.done`. Opened because Android refused the microphone from the Bead, it shows `needs.mic_refused.body`; for another app, `auto.for`. |
| `capture.keyboard` | Use the Just Talk keyboard | Text button on that screen, when the tile or a refused microphone opened it | **B.** Opens Android's keyboard picker. It closes the microphone first; what was said is finished as with Done. |
| `home.limits` | No account. No word limits. | Settings, Pro and about | |
| `set.line.ways`, `set.line.stats`, `set.line.backup`, `set.line.auto`, `set.line.advanced`, `set.line.about` | Bead, keyboard, tile, widget — Words, speed, time saved — Last export: {day} — Shortcuts and other apps — Skin editor, templates, packs — Version {value} · Licences and credits | Settings: the line under Ways in, Stats, Backup, Automation, Advanced, and Pro and about | Name only what has shipped. |
| `set.changed`, `set.reset` | Changed: {count} · Reset | At the top of a settings page: shows only what was changed; puts the page back | Spoken: "Changed: {count}. Show what you changed" · "Reset {name}", with the page's name. |
| `about.official` | Official page | Pro and about (JT-SUP). Under it: "Our genuine links, package id and signing fingerprint. Compare them if you are not sure that this copy is real." | |
| `about.package`, `about.fingerprint` | Package id: {value} · Signing fingerprint: {value} | Under it; a tap copies | |
| `kbd.finish` | Tap again to finish | Just Talk keyboard, while listening, the first three times | The timer takes the caption line, and `pill.cancel` stays in view. |
| `live.finish.key` | {name} to finish | Foot of Live text while a hardware keyboard is in use | `{name}`: the shortcut, such as "Ctrl + Space". |
| `kbd.back`, `kbd.note` | Back to your keyboard · Your keyboard comes back by itself once your words are in. | Just Talk keyboard | 3 s after Inserted, so that Undo can be used, and longer if the system accessibility timeout says so. After Check it or Kept it stays until the person acts (brief §5). |
| `kbd.stay` | Stay | Just Talk keyboard: keeps it open for a long session. On from the start in the Accessible set-up and while an assistive service runs. | **B.** |
| `kbd.space` | Space | Key. Others are icons (§5.2). | |
| `ways.title`, `ways.body` | Ways in · Most of these type into the text box you are in. The others say where your words go. | Settings › Ways in | |
| `ways.state` | On · Added · Add · Set up | At the end of a row: its state, or the button that sets it up | |
| `ways.bead.detail`, `ways.kbd.detail` | Shown in {count} apps this week · Works without accessibility access | Under the Bead; under the Just Talk keyboard | Plural forms. |
| `ways.tile.name`, `ways.tile.detail` | Quick Settings tile · Clipboard if the Bead is off | Row | |
| `ways.notif`, `ways.notif.detail` | Notification actions · Insert or copy your last words | Row | |
| `ways.keys` | External keyboard | Row; the key that starts a dictation stands under it, such as "Ctrl + Space" | |
| `ways.share`, `ways.share.detail` | Share to Just Talk · Cleaned up, then into Notes | Row | |
| `ways.edit`, `ways.edit.detail` | Edit with Just Talk · In the menu when you select text | Row | |
| `ways.widget`, `ways.widget.detail` | Home screen widget · Straight into Notes | Row (M3) | |
| `ways.bank` | Switches Just Talk off for your bank. Both volume keys bring it back. | Under Bank mode | Names the shortcut that is set up, as `off.shortcut`. |
| `ways.lost`, `ways.lost.detail` | If the Bead ever goes missing · Any other way in still works, except the external keyboard. It uses the Bead's access. | Foot | |
| `ways.tile`, `ways.tile.recorder`, `ways.tile.picker` | Without the Bead, the tile opens · The recorder · The keyboard picker | Settings › Ways in (M1b): a setting and its two choices | **B.** `surfaces.tile.without_bead`. The recorder is the default. |
| `ways.recogniser` | Let other apps use Just Talk for speech | Switch in Ways in, off (JT-SRF-09, M3). Under it: "Only engines on this phone answer them." | |
| `tile.ready`, `tile.hidden` | Ready · Hidden until {time} | Tile subtitle | |
| `tile.starting`, `tile.listening` | Starting… · Listening | Tile subtitle after a tap, until the shade has closed and the pill shows | JT-COPY-02 applies. |
| `tile.bank` | Off for your bank | Tile subtitle | **B.** A tap leads to `bank.back.*`, §4.13. |
| `tile.panel.bank`, `tile.panel.pause`, `tile.panel.hide`, `tile.panel.back`, `tile.panel.reset` | Bank mode · Pause · Hide… · Bring back · Reset the Bead | The tile's panel, opened by holding the tile (JT-SRF-03) | **B.** |
| `shortcut.back`, `shortcut.bank`, `shortcut.reset` | Bring the Bead back · Bank mode · Reset the Bead | App shortcuts from M1b (JT-SRF-04) | |
| `widget.note`, `widget.copy` | Dictate a note · Copy last | Widget (M3) | |
| `hist.views` | Dictations · Notes | Top of History, from M2 | |
| `hist.search`, `hist.filters` | Search what you said · All · Kept · Cancelled · Problems | History | |
| `hist.tabs` | Written · You said · What changed | One dictation | |
| `hist.changed` | Tidy took out {count} words and added capitals and punctuation. It never writes a word you did not say. | Under "What changed" | Plural forms. |
| `hist.copy` | Copy | Every row | |
| `hist.one`, `hist.insert`, `hist.share` | Dictation · Insert · Share | Title and buttons of one dictation | |
| `hist.report`, `hist.delete` | Report a problem with this dictation · Delete this dictation | One dictation | |
| `hist.delete.many`, `hist.deleted` | Delete {count} dictations · {count} deleted. Kept for 24 hours in Recently deleted. | After a selection by date, app or hand (M2) | Plural forms. |
| `hist.delete.all`, `hist.delete.all.ask` | Delete all History · Delete all {count} dictations? They wait 24 hours in Recently deleted. | History menu; asks once. At most three taps in all (JT-HIST). | Plural forms. |
| `hist.trash`, `hist.trash.restore`, `hist.trash.now` | Recently deleted · Restore · Delete now | A list in History, for dictations and notes. "Keep nothing" and "Delete everything" skip it. | First and third: **B.** |
| `storage.free` | This deletes at once. Nothing waits in Recently deleted. | Free up space, above "Delete now" | |
| `notes.local`, `notes.send` | Kept until you delete them. They stay on this phone unless you share or export them, or include them in Android's backup. · Send to… | Notes | On one open note: "Kept until you delete it. It stays on this phone unless you share or export it, or include it in Android's backup." |
| `notes.one`, `notes.edited` | Note · Edited {day}, {time} | Title of one note; the line under it | `{day}` in lower case: "Edited today, 10:42". |
| `notes.off`, `notes.off.export` | Your organisation has switched Notes off. You can still export the notes you have. · Export notes | In place of the Notes list, under a managed setting (M3, brief §10.6). The Notes card and More › Open Notes are gone. | |
| `words.count` | {count} entries. No limit. | Words | Plural forms. |
| `words.tabs`, `words.kinds` | Dictionary · Snippets — Term · Replacement | The two views; the kind of an entry | |
| `words.add`, `words.learn` | Add a word · Learn from text | Words | |
| `words.bias.count` | {engine} listens for up to {count} of these. Pinned words go first. | Words, under the count, where the engine in use can be told which words to expect | Plural forms. |
| `words.bias.none` | {engine} can't be told which words to expect. Just Talk fixes the spelling when it hears the word right. | In its place, only while the engine in use cannot | |
| `words.add.heard` | If it writes something else, what does it write? | Add a word, optional | Saves a replacement. A replacement always works; a term only fixes spelling and capitals. |
| `words.clash` | {word} is also what you say to start a snippet. When you say it on its own, the snippet goes in. | On saving a word or snippet that clashes (brief §7.3) | A warning, not a refusal. |
| `teach.title`, `teach.local` | Learn words · Read on this phone. Nothing uploaded. | Teach from text (M2). In the share sheet: "Learn words from this" (**B**). | |
| `teach.body` | These look like names and terms you use. Tick the ones to keep. | Same | |
| `teach.size` | {count} words | Beside the file's name | Plural forms. |
| `teach.found` | {value}, {count} times | Under each word found | `{value}`: "a name", "a project", "a term", "a place" or "a company". Plural forms. |
| `teach.count` | {count} of {total} chosen. You can change them later in Words. | Same | Plural forms. |
| `teach.add`, `teach.other` | Add {count} words · Choose another file | Buttons | Plural forms. |
| `teach.limit` | Just Talk read the first {count} words and left out the rest. | Above the list, when the text is longer than the limit (20,000 words at a time) | |
| `teach.refused` | Just Talk can't read this kind of file. Copy the text and paste it in Words › Teach from text. | In place of the list, for Word, PDF and other files | |
| `mode.list.yours`, `mode.list.builtin` | Yours · Built in | Headings in the Modes list. The second is also the tag beside the name on a built-in Mode's own page. | |
| `mode.list.default`, `mode.list.default.detail` | Default · Used unless an App Rule picks another | Tag and line on the default Mode | |
| `mode.list.phone`, `mode.list.key` | on this phone · your key ({provider}) | In the line under a Mode, after its level: "Rewrite · your key (Groq)" | Lower case: it follows a "·". |
| `mode.about.word_for_word`, `.clear`, `.message`, `.email`, `.note`, `.translate`, `.technical`, `.brief_an_ai` | Exactly what you said — Rewrites so it reads better — Tidy · no full stop at the end — Tidy · greeting and paragraphs — Tidy · lists and paragraphs — Speak {language}, write {value} — Keeps code terms and file names — Turns rambling into a clear request | The line under each built-in Mode | `{value}`: the language it writes. |
| `mode.page.copy` | {app} uses your copy: {mode} | On a built-in Mode's page, when an App Rule uses the person's own copy | |
| `mode.page.said`, `mode.page.written` | You say · It writes | Over the two halves of a sample; also on Welcome | |
| `mode.page.set`, `mode.page.tidy`, `mode.page.languages` | How it is set · Rules on this phone. Never writes a word you did not say. · Yours: {list} | Heading; lines under Clean-up and Languages | |
| `mode.page.after`, `mode.page.space`, `mode.page.no_send` | After it inserts · A space, when needed · Never presses send | Label and its two values | |
| `mode.page.reads`, `mode.page.reads.box`, `mode.page.reads.names` | Reads · What spacing and checking need · Names on screen only if Privacy allows it | Label and its two values | |
| `mode.page.differs`, `mode.page.differs.email` | Different from Everyday · A greeting or sign-off you say gets its own line, with a blank line between it and the rest. | Heading; Email's text | Each built-in Mode but Everyday has its own. |
| `mode.page.use` | Use it in an app… | Text button | |
| `mode.edit.from`, `mode.edit.live`, `mode.edit.say` | Made from {mode} · Updates as you change the settings below. · Say your own | Mode editor: under the name; under the sample; button | |
| `mode.edit.how`, `mode.edit.hears` | How it writes · How it hears you | Headings, with `mode.after.title` | |
| `mode.chips`, `mode.chips.own` | Keep my tone · Shorter · Clearer — Your own rule | Rule chips under Rewrite; the last adds one | The person's own rules stand among them in their own words. |
| `mode.engine`, `mode.engine.detail` | Clean-up engine · Text only, with your key | Row; the line under it for a provider | On the phone: "Stays on this phone". |
| `mode.checks` | Checks | Row; its value is a guard profile (§3.3) | |
| `mode.rewrite.note` | May change your wording. What you said is always kept. | Mode editor, Rewrite | |
| `mode.translate.note` | Translate needs a language model. Add your own key to use it. | Translate, while no model is set up (JT-LANG-05) | |
| `mode.builtin`, `mode.duplicate` | These stay as they are. Duplicate one to change it. · Duplicate to edit | Modes; a built-in Mode | The button is **B.** |
| `mode.list.model` | Needs a language model | In the line under Clear, Translate and Brief an AI in the Modes list, until one is set up (brief §7.3) | |
| `mode.builtin.updates` | An update may improve a built-in Mode, and the changelog says how. It never changes its clean-up level, which Mode is your default, or your own copies. | A built-in Mode (JT-TXT-01) | Short form, on the screen itself: "Updates can improve built-in Modes. Your copies never change." |
| `mode.rules.note` | Rules are sentences, not prompts. Up to ten of your own. | Mode editor | |
| `mode.checks.faithful` | Numbers, names, pronouns and "not" must match. If any of them fails, Tidy runs on this phone instead. | Mode editor, Faithful | |
| `mode.custom.before`, `mode.custom.before.detail` | Use the text before the cursor · So the result fits what is already there. | Switch in a Custom Mode, off (M2), and the line under it | Free. Needs the reading of context to be allowed; the Receipt lists it. |
| `mode.after.title` | When it types | Mode editor | |
| `mode.after.space`, `mode.after.send`, `mode.after.names` | Add a space after · Press send · Use names on screen for spelling | Mode editor | "Press send" carries "Asks first". The value of the first is one of `bead.set.space`'s. |
| `mode.after.newline` | New line after each dictation | Mode editor; the line under an app in App Rules | |
| `mode.edit.place`, `mode.edit.place.on` | Use in place of {mode} · {app} uses this one | Switch on a copy of a built-in Mode; the line under it | |
| `mode.edit.delete` | Delete this Mode | Text button at the foot | |
| `rule.kinds` | Kinds of app · Kinds of text box · Your apps | App Rules headings | |
| `rule.kind.apps` | Messaging · Mail · Notes and documents · Code and terminals · Banks, payments and password managers · Games | Kinds of app | |
| `rule.value.hidden`, `rule.value.tab`, `rule.tab.note` | Hidden · Tab · Tab: the Bead waits as a small tab at the edge. | Values on a rule; the note under the list | |
| `rule.replies` | Notification replies | A place of its own in App Rules | **B.** |
| `rule.kind.boxes` | Messages · Several lines · Search and address bars · Numbers and phone · Passwords and codes | Kinds of text box (JT-MODE-06) | "and codes" only once a spike shows that code boxes can be recognised. |
| `rule.search.detail` | Exact, no full stop at the end | Under Search and address bars | |
| `rule.never` | Never. Cannot be changed. | Passwords and codes | |
| `rule.hidden_kinds` | Hiding in banking, payment and password-manager apps and in games is on from the start. You can change it. | Under Kinds of app | `bank.rule.*`, §4.13. |
| `rule.no_history` | Do not keep History here | The app's own page | **B.** |
| `rule.order` | A rule for one app beats the rule for its kind. | Foot of App Rules | |
| `rule.page.note` | Applies when you dictate in this app. | The app's own page, under its name | |
| `rule.from.here`, `rule.from.mode`, `rule.from.global` | Changed here · From Mode · From global | Under each setting: where its value comes from (JT-MODE-07) | |
| `rule.language.last` | Same as last time | Value of Language | |
| `rule.engine.chain` | {provider}, then this phone | Value of Clean-up engine | |
| `rule.place`, `rule.place.kept` | Where the Bead sits · Keep it here: {place} | Row and its value | "Keep it here: right, above the keyboard" |
| `rule.send.detail` | Needs your OK every time you turn it on. | Under "Press send" (`mode.after.send`) | |
| `rule.page.global` | Use global settings for everything here | Text button | |
| `rule.boxes`, `rule.boxes.yours` | Inside this app · You set this. In this text box it beats the settings above. | Heading over the text boxes with a rule of their own; the line under one | |
| `rule.why`, `rule.undo`, `rule.undo.detail` | Why this rule exists · Undo this rule · Undo takes back {value} only. | Heading over `learn.reason`; button and its note | `{value}`: what the rule set. |
| `lang.note` | Add as many as you speak. Switch on up to three at a time. | Languages | |
| `lang.on_count` | {count} of {total} switched on | Languages, beside "My languages" | |
| `lang.mine`, `lang.add`, `lang.setup` | My languages · Add a language · Set up | Heading; button; button on a language that needs an engine | Spoken: "Set up an engine for {language}". |
| `lang.mixed` | {language} + {value}, mixed | A pair spoken in one sentence (JT-LANG-04) | `{value}`: the second language. |
| `lang.where.phone`, `lang.where.other`, `lang.where.untested` | On this phone · Your key or the phone's recogniser · On this phone, once its engine is tested | Under each language | The third where a better engine is planned but not tested yet, as for Japanese (speech-pipeline.md §6.2). No size. |
| `lang.does.full`, `lang.does.exact` | Tidy and commands · Exact, no Tidy | Same line | |
| `lang.cover.note` | Tidy and spoken commands work in {list}. Any other language works in Exact, and in Rewrite with your own key. | Under the list | `{list}`: English in M1a; from M2 also German, Spanish, French, Brazilian Portuguese and Hindi. The last clause from M2. |
| `lang.written` | Written as | Heading: spelling and script for each language (JT-LANG-03) | Values such as "United Kingdom" and "Latin letters". |
| `lang.pair` | This phone cannot do both. {provider}, with your own key, can. | Mixed-language pair (JT-LANG-04) | |
| `lang.exact_only` | Every word as said. Spoken commands, Tidy and number formatting do not cover {language} yet. Rewrite works with your own key. | Under a language outside the ones with word lists (JT-LANG-02): English from M1a, six from M2 | The last sentence from M2. |
| `lang.checks` | In {language}, the checks on a rewrite cover length, numbers, names and script only. | Same languages, in the languages table (M2) | |
| `lang.no_live` | No engine on this phone covers {language}, so there is no Live text and "finish dictation" does not work. Finish with Done, a key or a pause. | Where that is so | |
| `lang.detect.yes`, `lang.detect.no` | Detected by itself · Choose it by hand | Languages table | Short, in the list: "detected" · "not detected". |
| `lang.detect.note` | Detected: Just Talk notices by itself that you are speaking it. Any other you choose yourself. | Under the list | |
| `lang.mixup` | With both switched on, {percent} of test dictations came out in the wrong one. | Languages table, for each pair | Measured, never estimated. |
| `cap.keep_nothing` | No audio or text is kept once you have dealt with the result. Until then it is saved, so a crash cannot lose it. The Access log and Stats keep counts, without words. | Retention, "Keep nothing" (JT-CAP-03) | |
| `cap.audio`, `cap.audio.detail` | Other audio · Music and videos, while you talk | Modes; Bead › Behaviour (JT-CAP-10) | Values: Keep playing · Lower it · Pause it. "Pause it" unless changed (`capture.other_audio`). |
| `cap.finish`, `cap.finish.detail` | Finish by itself after a pause · A pause of 1–10 s can finish for you. | Behaviour. Off from the start (JT-CAP-05). | |
| `cap.silence`, `cap.silence.detail` | Pause after a long silence · The microphone closes. Your words stay. | Behaviour. Shows the length, "2 min" unless changed, or Off. | |
| `cap.longest`, `cap.longest.detail` | Longest dictation · A timer shows how long it has been. | Behaviour. "No limit" unless changed. | |
| `cap.screen_on` | Keep the screen on while you dictate hands-free | Behaviour. On from the start. | |
| `bead.page.presets`, `bead.page.presets.all`, `bead.page.tune` | Presets · All presets · Tune | Headings on the Bead page; the second is a link | |
| `bead.preset.standard`, `bead.preset.quiet`, `bead.preset.high`, `bead.preset.accessible` | Right edge, medium — Small, a tab when idle — Large, strong outline — Large, tap only | Under the preset's name on its tile | The names are in §3.3. |
| `bead.set.undo`, `bead.set.undo.detail` | Undo last change · {name} changed to {value}, {time} | Bead; the line under it | "Size changed to 56 dp, 2 min ago" |
| `bead.page.look`, `bead.page.feel`, `bead.page.behaviour`, `bead.page.gestures` | Look · Feel · Behaviour · Gestures | Rows on the Bead page | Under them: the skin and size in use ("Beacon, 56 dp") · "Sounds, vibration, motion, labels" · "When it shows, hiding, Live text" · "Tap, hold, drag, keys". |
| `bead.set.move` | Drag it, or use the buttons. | Bead › Look, under the preview | The buttons are `move.left`, `move.right`, `move.up` and `move.down`. |
| `bead.set.skin`, `bead.set.size`, `bead.set.opacity` | Skin · Size · Opacity when idle | Bead › Look | |
| `bead.set.gestures` | Three gestures are on from the start. Everything else waits until you switch it on. | Bead › Gestures | |
| `bead.set.gestures.on`, `bead.set.gestures.off`, `bead.set.gestures.keys` | On · Off until you switch them on · Keys and buttons | Headings | |
| `bead.set.tap.detail`, `bead.set.drag.detail`, `bead.set.drag.fixed` | Tap again to finish · Drop on Hide… to put it away · Always moves it | Under Tap and Drag. The last stands where the others have a choice: Drag cannot be given another job. | Under Hold: "Let go to finish". Values: "Hands-free", "Hold to talk". |
| `bead.set.flick.up`, `bead.set.flick.up.detail`, `bead.set.flick.down`, `bead.set.flick.down.detail` | Flick up · Replaces a quick drag up · Flick down · Replaces a quick drag down | Bead › Gestures, off (M2) | |
| `bead.set.headset`, `bead.set.headset.detail` | Headset button · Wired headsets only | Under Keys and buttons, off (M3) | |
| `bead.set.volume`, `bead.set.volume.tag`, `bead.set.volume.detail` | Volume key · Experimental · Hold volume down | Same | |
| `bead.set.hold`, `bead.set.hold.detail` | Hold starts after · Let go sooner and it counts as a tap. | Bead › Gestures only | |
| `bead.set.double_tap`, `bead.set.double_tap.detail` | Double-tap · Adds a 0.3 s wait to every tap | Bead › Gestures, off (M2) | |
| `bead.set.idle`, `bead.set.idle.stay`, `bead.set.idle.shrink`, `bead.set.idle.tab` | When idle · Stay · Shrink · Tab | Bead › Look (M1b). Stay is the default. | **B.** Here "Stay" means "keep its size and place". |
| `bead.set.idle.detail` | After {seconds} s without a touch, Shrink makes the Bead small, with the same room to tap, and Tab folds it to the edge. Any touch or a dictation brings it back. | Under it. Beside the live preview, only "After {seconds} s without a touch". | |
| `bead.set.shake` | Shake to bring it back | Bead › Gestures, off (M2). Only on phones with the sensor. Under it: "Only while the Bead is hidden." | |
| `bead.set.shortcut` | Android's accessibility shortcut turns Just Talk on and off. It never starts a dictation. | Bead › Gestures (D20) | |
| `bead.set.lost` | Lost the Bead after an experiment? Reset it in Health, or hold the Just Talk tile and choose "Reset the Bead". | Bead › Gestures | |
| `bead.set.sounds`, `bead.set.sounds.try` | Sounds · Tap one to hear it. | Bead › Feel, over the four samples | Values: Off · With a screen reader · Always. "With a screen reader" unless changed. |
| `bead.set.sounds.open`, `.close`, `.done`, `.needs` | Open · Close · Done · Needs you | The four samples | Spoken: "Hear the sound: Open". |
| `bead.set.haptics` | Vibration: a short buzz when it starts and ends | Bead › Feel | Values: Off · Light · Full. "Full" unless changed. "Vibration", never "haptics". |
| `bead.set.motion`, `bead.set.labels` | Motion: how one look turns into the next · Labels: such as "Tap to talk" | Bead › Feel | Values: Same as phone · Full · Reduced; First three times · Always · Never. |
| `bead.set.closed`, `bead.set.closed.detail` | When the keyboard is closed · Full size again when it opens | Bead › Behaviour. The value is "Small tab" unless changed. | |
| `bead.set.hide_length` | Hiding lasts | Bead › Behaviour. Under it: "From 1 minute to 24 hours". | The length in `hide.length`: "An hour" unless changed. |
| `bead.set.show`, `bead.set.show.detail` | Where it appears · Beside every text box, unless an App Rule hides it. | Bead › Behaviour. The choices are in §3.3. | The line goes with "Everywhere". |
| `bead.set.while` | While you talk | Heading in Bead › Behaviour, before `mode.after.title` | |
| `bead.set.live`, `bead.set.undo_time`, `bead.set.ask`, `bead.set.space` | Live text · Undo stays for · Ask before inserting · Add a space after | Bead › Behaviour | Under them: "Shows words as you speak" · "After that, find it in More" · "Shows the text first" · "So your next words do not run on". Unless changed: "Hands-free only" · "10 s" · "When it presses send" · "When needed". |
| `bead.set.outline`, `bead.set.meter` | Stronger outline · Meter | Bead › Look. Under them: "Twice as thick, so it is easier to spot" · "The edge follows your voice". | Meter values: Edge · Ring · Segments · Label. |
| `bead.set.no_signal` | Nothing will tell you when the microphone opens. | When sounds and haptics are both switched off with a screen reader on | |
| `set.search` | Search every setting | Settings | |
| `set.theme` | Same as phone · Light · Dark | Theme | |
| `priv.heads` | Leaving this phone · Reading your screen · Kept on this phone | Headings in Privacy and data | |
| `priv.none_left` | Just Talk has sent nothing off this phone today | Privacy and data, and its row in Settings, computed. Under it on the first: "Last 30 days: {count} of {total} sent to {provider}". | **B.** |
| `priv.not_counted` | Not counted: Android's backup ({value}) and Google Play | Small line under it, always | `{value}`: "on" or "off". **B.** |
| `priv.recogniser_used` | Your phone's own recogniser was used {count} times; where that audio went is not known | In place of `priv.none_left` on a day it ran | Plural forms. |
| `priv.offline` | Offline only | Switch (M2). Under it: "Blocks remote engines, not phone backup." and, on a second line, "Blocks this phone's own recogniser too." | |
| `priv.offline.detail`, `priv.offline.backup` | Blocks every remote engine, and this phone's own recogniser, because another app does that work. · This does not stop Android's backup. | Its detail page. The second with a link to that switch (JT-SYNC-01). | |
| `priv.pause` | Pause Just Talk | Switch. Under it: "It notices nothing until you resume. Banks still see it as on. Use Bank mode for that." | |
| `priv.notices` | What Just Talk can read, and when | Row (JT-PRIV-10). Under it: "The page you agreed to at the start." Opens DISC-3 (§4.14). | |
| `priv.lock` | Lock History and Notes | Switch (M2). Under it: "Access log and Stats by app too. Never blocks a dictation." When it is switched on: "Fingerprint, face or PIN. Insert last and Copy last still work for your latest one." | Switching it off asks for the same check. Spoken: "Lock History, Notes, the Access log and Stats by app with fingerprint, face or PIN". |
| `lock.title`, `lock.open` | History is locked · Unlock | In place of the list. Also for Notes, the Access log and Stats by app. | |
| `priv.share` | Share context with remote engines | Row. Under it: "Off until you turn it on, app by app." | |
| `priv.learn` | Learn from corrections | Row with the switch, here only (M2). Under it: "For up to 30 seconds after a dictation." Opens DISC-9. | |
| `priv.landing` | Read text around the cursor | Row, also per app. Under it, when on: "For spacing, and to check words arrived." When off: "Spacing and capitals may need fixing by hand, and more dictations end Check it." | |
| `priv.keep`, `priv.keep_audio`, `priv.keep_text` | How long to keep History · Audio {retention}. · Text {retention}. | Row; the other two are the line under it: "Audio 7 days. Text until you delete it." On its own page: "Deleted on that date, or the next time Just Talk runs after it." | |
| `priv.keep_nothing` | Keep nothing | Switch. Under it: "No audio or text stays after a dictation." `cap.keep_nothing` says the rest. | |
| `priv.log`, `priv.leaves` | Access log · Everything that can leave this phone | Rows (JT-PRIV-04, JT-PRIV-11). Under them: "Every time it looked, and why." · "One list, and what controls each." | |
| `priv.training` | Just Talk never uses your words to train models. A provider you choose has its own policy, shown on its page. | Privacy and data (JT-PRIV-07) | |
| `priv.leaves.play` | Google Play counts installs and crashes itself. You control that in your phone's settings. | Its row under Everything that can leave this phone (JT-PRIV-11) | |
| `priv.policy` | Privacy policy | Settings, a row under Pro and about (M1a). The text opens in the app, with its public address beside it. | |
| `priv.export`, `priv.delete` | Export everything · Delete everything | Buttons. The first from M2, the second from M1a. | |
| `priv.delete.title`, `priv.delete.body` | Delete everything? · This removes all that Just Talk keeps on this phone, downloaded models included. It cannot be undone. It does not reach text already in other apps, what a provider received, files you exported, or a copy in Android's backup. | Asks once (JT-PRIV-06) | |
| `priv.delete.yes`, `priv.delete.no` | Delete everything · Cancel | Buttons | |
| `sync.android`, `sync.android.detail` | Android's backup · Settings, Words, Modes, rules and skins go along when this phone backs up or moves to a new one. | Switch (JT-SYNC-01) | Never "encrypted". |
| `sync.android.history`, `sync.android.audio` | Include History text and Notes · Include recordings | Two switches under it, both off | |
| `sync.export.body` | One file with your settings, Words, Modes, App Rules, skins and Notes. | Export sheet (JT-SYNC-02, M2) | |
| `sync.export.choices` | Add History text · Add recordings | Unticked choices | |
| `sync.export.never` | Never in the file: your provider keys and the Access log. | Export sheet | From M3: "Never in the file: your provider keys, webhook secrets, the Access log and the "I rely on voice input" switch." For a pack publisher also "your signing key". |
| `sync.export.pass` | Lock it with a passphrase. Nobody can recover it, including us. | Offered every time | |
| `sync.schedule` | Save this file on a schedule | Row, marked Pro (JT-SYNC-04, M3). Under it: "Another app may copy this folder elsewhere." | |
| `stats.note`, `stats.card` | Counted on this phone. Never uploaded. No leaderboards. · Make a card to share | Stats | |
| `stats.period` | This week · All time | Switch at the top | |
| `stats.words`, `stats.saved` | words this week · About {duration} saved over typing at {count} words a minute | Under the large figure. For all time: "words". | The typing speed is always named, and is 36 (JT-STAT). |
| `stats.speed`, `stats.dictations`, `stats.undone` | words a minute · dictations · undone | Under three figures | Plural forms. |
| `stats.apps`, `stats.apps.detail`, `stats.modes`, `stats.modes.detail` | Where you talk · Words by app · How it was written · Dictations by Mode | Titles of the two charts and the line under each | |
| `stats.count`, `stats.wipe` | Count my dictations · Wipe the counts | Switch, on from the start; button (JT-STAT) | |
| `stats.other` | Other | Stats by app: apps with no History here, and everything while "Keep nothing" is on | No app name is stored for them. |
| `skin.note.hue`, `skin.note.looks` | One colour is reserved for the open microphone in every skin. · Skins change the look. They cannot change what a look means. | Skins | |
| `skin.tally`, `skin.blend` | The same five looks, dressed as a mixing desk. Every readout visible. · Takes its colour from your wallpaper and stays quiet until you need it. | Under Tally Light and Blend | |
| `skin.look.ready`, `.listening`, `.working`, `.done`, `.needs` | A text box is active. · The microphone is open. · Microphone closed. Turning speech into text. · Inserted. The app showed it. · Kept, blocked or failed. One sentence, one button. | Beside each look on a skin's page | The titles are the five looks (§3.4). |
| `skin.tally.lamps`, `skin.blend.ring`, `skin.blend.rest` | Twelve lamps show the level. · The ring rises with your voice. · Small and half see-through at rest. Its edge and icon never fade. | Tally Light and Blend: under Listening, and for Blend in place of the line under Ready | |
| `skin.levels` | A whisper · Talking · Loud | Under the meter at three levels | |
| `skin.theme.light`, `skin.theme.dark` | In the light theme · The green stays the same. — In the dark theme · The amber stays the same. | Tally Light; Blend: heading and line over the looks in the other theme | |
| `skin.edit`, `skin.edit.detail` | Edit this skin · Shapes, colours, sounds. Checked for contrast before it saves. | Bead › Look, marked Pro (M3) | |
| `skin.edit.from` | Copied from {name} | Skin editor | |
| `skin.edit.name`, `skin.edit.themes` | My skin · The same in light and dark | Its name until the person changes it; under Colours | |
| `skin.edit.roles` | Microphone open · Bead · Glyph · Outline · Working | The colours (skin file: `colours`) | |
| `skin.edit.motion` | One shape turns into the next | Under Motion | Values: Full · Gentle · None. |
| `skin.edit.sections` | Colours · Shapes · Meter · Motion · Everything else | Headings. Under the last: "Glyph set, sizes, panel corners, pill, Live text, sounds". | Under Shapes: "A different one for each look". |
| `skin.check.title` | Can everyone read it? | Heading over the checks | |
| `skin.check.screens`, `.shapes`, `.hue`, `.edge` | Stands out on a dark screen · Five different shapes · Microphone colour is used once · Edge is too faint on mid grey | One line each, with Pass or Fail | "Too faint on mid grey" also stands beside Outline. |
| `skin.check.edge.detail` | At worst it is {value} to 1. It needs 3 to 1. | Under a failed edge | Measured. |
| `skin.check.fix`, `skin.check.fix.detail` | Fix it for me · Darkens the inner edge. Changes nothing else. | Button and its note | |
| `skin.save`, `skin.save.blocked`, `skin.share` | Save · You can save or share it once the edge passes. · Share as a file | Foot | |

### 4.24 Automation, chains and output targets (M3)

Behaviour is in [`automation-api.md`](../architecture/automation-api.md) §5–§10.

| Key | English text | Where | Notes |
|---|---|---|---|
| `auto.intro` | Let other apps and buttons start Just Talk, or use what it writes. | Settings › Automation | |
| `auto.limits` | No app can hand Just Talk its own text to type, unless you choose it as a hook. None can press send. | Settings › Automation | |
| `auto.identity` | Verified by Android · By a key you paste | Consent screen, DISC-13 | |
| `auto.apps`, `auto.apps.add` | Apps you allow · Add an app | Heading; button | |
| `auto.grant.control`, `auto.grant.read`, `auto.grant.settings` | Start, stop, hide. Gets no text. · Only dictations it starts. · Sensitive ones still ask you. | Under an app's grants: Control, Read text, Change settings | |
| `auto.after`, `auto.files`, `auto.list`, `auto.list.detail` | After a dictation · Settings as files · Actions and events you can use · The full list, for building your own | Two headings; a row at the foot and its line | |
| `auto.remote` | May use engines that send text off this phone | Switch under Read text, off | |
| `auto.allow` | Allow · Not now | Equal weight | |
| `auto.confirm.setting` | {app} asks to turn on {name}. | Notification; you confirm in Just Talk | A red switch never changes silently. |
| `auto.confirm.mode`, `auto.confirm.resume` | {app} asks to use {mode}, which sends text off this phone. · {app} asks to open the microphone again. | Same. The second when the person paused the dictation. | |
| `auto.for`, `auto.tap` | For {app} · Tap to dictate | Capture screen, when the Bead is off; notification `notif.start`, where Android does not allow that screen (JT-SRF-12) | Second: **B.** |
| `auto.repeat` | {app} keeps opening the microphone. | Buttons: "Block", "Allow" | |
| `out.file.title` | Append Notes to a file | Row under After a dictation. Under it: "{name}, on this phone". | |
| `out.confirm` | Every dictation in {mode} will go to {place}, except from apps kept out of History. | Before a target is switched on | |
| `out.keep_nothing` | "Keep nothing" does not stop this. | Under `out.confirm`, while "Keep nothing" is on | |
| `hook.title`, `hook.detail` | Send text through another app first · If it does not answer in {seconds} seconds, your text goes in unchanged. | Row under After a dictation | |
| `hook.confirm` | Every dictation in {mode}, except from apps kept out of History, will go to {app}, which can change it before it is inserted. Just Talk does not check what comes back. | Before a hook is switched on. Its own consent, apart from Read text. | |
| `out.file` | Files here are not encrypted, and Just Talk's retention settings do not delete them. If this folder is synced, your words leave this phone with it. | File target | |
| `out.folder.title`, `out.folder.detail` | Mirror to a folder · Keeps a copy in a folder you pick | Row under Settings as files | |
| `out.folder.shared` | Another phone writes to this folder. | Config folder | |
| `out.retry` | Send again | History, per target | |
| `rcpt.target` | Also sent to {name} by this Mode | Receipt | An app: "Handed to {app}". Just Talk cannot know what it did next. |
| `rcpt.target.failed` | No answer from {host} | Receipt | |
| `rcpt.hook.changed` | Changed by {app} before inserting. | Receipt | |
| `rcpt.hook.same` | Sent to {app}. Nothing changed. | Receipt | |
| `rcpt.hook_timeout` | Your automation did not answer in {seconds} s. The text was used as it was. | Receipt | |
| `rcpt.hook.bad` | {app}'s answer could not be used. The text was used as it was. | Receipt | |
| `rcpt.hook.skipped` | {app} was not asked: {reason}. | Receipt | "automation is off", "the app is missing", "access was removed", "Pro is not unlocked", "the text was too long", "this app is kept out of History", "it chose this Mode itself" |

### 4.25 Empty screens

What a list says while it holds nothing: on the first day, and again after "Delete everything". One line, and one button where something can be done.

| Key | English text | Button | Where | From |
|---|---|---|---|---|
| `empty.home` | Your dictations show up here. | `home.note` | Home, in place of Latest | M1a |
| `empty.history` | What you say shows up here. | Dictate a note | History | M1a |
| `empty.words` | Teach it a name it gets wrong. | Add a word | Words › Dictionary | M1a |
| `empty.snippets` | Say a short cue, get a longer text. | Add a snippet | Words › Snippets | M2 |
| `empty.notes` | Notes you speak show up here. | Dictate a note | Notes | M2 |
| `empty.modes` | Your own Modes show up here. Start from a built-in one. | `mode.duplicate`, on a built-in Mode | Modes, under "Yours" | M2 |
| `empty.rules` | Choose what Just Talk does in one app. | Add a rule | App Rules, under "Your apps" | M2 |
| `empty.stats` | Numbers appear after your first dictation. | none | Stats | M2 |
| `empty.log` | No text box has been read yet. | none | Access log | M1b |

With "Keep nothing" on, History says "No audio or text is kept, so there is nothing to show here." (`empty.history.keep_nothing`).

---
## 5. TalkBack and other assistive technology

[`accessibility.md`](accessibility.md) owns the behaviour; this section owns the words. **None of it was tested with a screen reader.** Whether one can focus an accessibility overlay and leave it, and how an announcement is delivered from it, is **to prove in a spike** (research 10 §D.6; accessibility.md §3).

### 5.1 Rules

1. **Silence while the microphone is open (JT-COPY-07).** From the request to open until capture stops: no announcement, no change of label, and Live text hidden from the screen reader.
2. **The state must not leak into the recording.** Google's TalkBack speaks a change of state on the focused control even while the microphone is open (**verified at source**). So nothing announces a change from the request to open until capture ends: the current state is given only when a service asks. After capture one change is sent, with the outcome. Moving focus to a control of the pill on the phone's speaker pauses the dictation, because the screen reader speaks the control's name (accessibility.md §4.1).
3. **Open and close are a haptic, plus a sound.** Haptics are on by default. Sounds are off, and come on by themselves when a screen reader runs. Each can be switched off; with both off, `bead.set.no_signal` warns.
4. **One utterance after capture stops:** outcome word first, then the count or the reason.
5. **Changes that happen by themselves are silent; changes the person asked for are confirmed** (brief §6.6). One exception: the Bead's first three appearances.
6. **Nothing exists only for a limited time.** What leaves the screen stays as an action on the Bead until the next dictation has an outcome. One exception: Undo on the Just Talk keyboard ends when it hands back, unless "Stay" is on.
7. **The label never changes.** It is `bead.name` in every look. Only the state does.
8. **Sounds are never the only signal.** Android 17 can silence an app's background sounds without an error (**vendor documentation**, research 10 §B.11). There are four: open, close, done, needs you.

### 5.2 Content descriptions

A visible word is always part of the spoken name, or "tap Done" fails in voice control.

| Element | Key | English text | Notes |
|---|---|---|---|
| The Bead, in every look and as the tab | `bead.name` | Just Talk, dictate | **B.** |
| Mode chip | `a11y.chip` | {mode}, {language}. Change Mode or language | Starts with the word on the chip. Full language name. |
| Pill: Cancel | `a11y.pill.cancel` | Cancel dictation | |
| Pill: Done | `a11y.pill.done` | Done, finish and insert | |
| Same, where text will be kept | `a11y.pill.done.keep` | Done, finish and keep the text | |
| Pill: Pause, Resume | `a11y.pill.pause`, `a11y.pill.resume` | Pause dictation · Resume dictation | |
| More | `a11y.more` | More actions | |
| Undo | `a11y.undo` | Undo last insertion | |
| Timer | `a11y.timer` | {duration} so far | Spoken form (§7.3). Only when focused. |
| Doubtful, removed word | `a11y.word.doubt`, `a11y.word.removed` | {word}, doubtful · {word}, removed | |
| Health check, Receipt row | `a11y.check`, `a11y.receipt` | {name}: {value} | |
| Practice box | `a11y.practice` | Try a dictation here | |
| Close on a card | `a11y.close` | Close | |
| Back, at the top of a page | `a11y.back` | Back to {name} | `{name}`: the page it leads to, as its own title says it. In first run it says what that step is about, such as "Back to your first dictation". |
| Row whose value opens a choice; one that is off | `a11y.row.change`, `a11y.row.on` | {name}: {value}. Change · {name}: Off. Switch on | |
| Pinned Mode that uses a remote engine | `a11y.mode.remote` | {mode}. Sends text to {provider}. | |
| Pip beside a name, on a page of the app | `a11y.pip` | Sent off the phone | The one on the Bead is part of its state. |
| Icon buttons on a row or a page | `a11y.new_mode`, `a11y.copy_one`, `a11y.copy_note`, `a11y.share_note`, `a11y.search_words` | New Mode · Copy this dictation · Copy note · Share or export this note · Search your words | |
| Buttons whose word alone says too little | `a11y.recover_one`, `a11y.retry_one`, `a11y.copy_kept`, `a11y.undo_fix`, `a11y.add_word`, `a11y.add_key` | Recover this cancelled dictation · Try again to recognise this recording · Copy the text kept for you · Undo the fix · Add {word} to your dictionary · Add key for {provider} | |
| An entry in Words | `a11y.entry.term`, `a11y.entry.replacement` | {word}, a term. Edit. — When you say {value}, write {word}. A replacement. Edit. | `{value}`: what it hears. |
| Switches between views | `a11y.views.history`, `a11y.views.outcome`, `a11y.views.modes`, `a11y.views.words`, `a11y.views.log`, `a11y.views.period` | History views · Filter by outcome · Modes views · Dictionary or snippets · Filter the log · Period | Name of the group; each choice then says its own word. |
| Recording on a dictation's page | `a11y.play` | Play the recording, {duration} | Spoken form (§7.3). |
| Language key on the Just Talk keyboard | `a11y.kbd.language` | Language: {language}. Change language. | |
| Minus and plus beside a slider | `a11y.slider.less`, `a11y.slider.more` | {name}, less · {name}, more | `{name}` is the setting. Or the pair that fits it: "smaller · larger" for Size, "shorter · longer" for a time, "lower · higher" for Opacity. |
| Recently deleted, in History | `a11y.trash` | Recently deleted. Items wait here for 24 hours. | |
| Tile | `a11y.tile` | Just Talk tile. {value} | The subtitle, then what a tap does. |
| Keyboard keys | `a11y.kbd.*` | Delete · New line · Move the cursor left · Move the cursor right · Comma · Full stop · Question mark | |
| Sending mark, "will be kept" badge, meter | none | Not separate nodes | The first two are words in the state. |

A card is read in this order: title, sentence, the person's text, main button, other buttons, Close.

### 5.3 State descriptions of the Bead

| State | Key | English text | Notes |
|---|---|---|---|
| At rest; as the tab | `a11y.state.ready`, `a11y.state.ready.tab` | Ready · Ready, small tab | |
| At rest, text will be kept | `a11y.state.ready.keep` | Ready. Text will be kept here. | |
| Press accepted, no audio yet | `a11y.state.starting` | Starting | |
| Microphone open | `a11y.state.listening`, `a11y.state.listening.free` | Listening · Listening, hands-free | |
| Paused | `a11y.state.paused` | Paused, microphone closed | |
| Working | `a11y.state.working` | Working, microphone closed | |
| Working, remote | `a11y.state.working.remote` | Working, microphone closed, sent to {provider} | |
| Ready to insert, the review card is open | `a11y.state.review` | Ready to insert | |
| Inserted | `a11y.state.inserted` | Inserted | |
| Check it | `a11y.state.checkit` | Check it. Sent, not confirmed. | |
| Kept | `a11y.state.kept` | Kept for you | |
| Sent elsewhere by design | `a11y.state.sent` | Copied · Saved to Notes · Sent to {name} | The same words as `sent.*`, §4.5. |
| Cancelled | `a11y.state.cancelled` | Cancelled. Recover is available. | |
| A Needs-you card is waiting | `a11y.state.needs` | Needs you: {name} | `{name}` is the card's title. |
| A suggestion is waiting | `a11y.state.dot` | , {count} suggestions in History | Added to any state. Plural forms. |

What an activation does, as the hint: at rest or after a result, "start dictating"; listening or paused, "finish and insert" ("finish" where text will be kept); working, "show Cancel"; Needs you, "open the card". The words around the hint are the screen reader's own.

### 5.4 Action labels

The first eight and Start the next one are the brief's (**B**); the rest repeat whatever the strip or card showed.

| Action label | Available when |
|---|---|
| Cancel | Listening; working |
| Keep listening | During a hold |
| Undo last | After Inserted, while the text box is unchanged |
| Insert last · Switch Mode | At rest |
| Hide · Move · More | Always. Move opens the card of §4.11. |
| Original · Try another Mode · Copy | After Inserted or Check it, until the next dictation has an outcome |
| Insert again | After Check it |
| Recover | After Cancelled, while it is kept |
| Insert here · Copy · Retry · Keep talking | While Kept text is the last dictation that had an outcome |
| Use the on-device result now | Working, when offered |
| Start the next one | Working, from M2 |
| Try again | After "No words found", unless "keep nothing" is on |
| Use original | After "Nothing left to insert" |
| Pause · Resume | Hands-free, when enabled; while paused |
| Fix this word · Put it back | On a doubtful word; on a removed word |

### 5.5 What is heard at each state change

"Spoken" is always after the microphone has closed. If a new dictation starts first, the sentence is dropped.

| Change | Sound | Haptic | Spoken |
|---|---|---|---|
| The Bead's first three appearances | none | none | `a11y.say.first`: "Just Talk ready" |
| Ready, Hidden or tab, by itself; a rule switches Mode; a dot appears | none | none | none |
| A start is refused, or the Bead is activated while it works | none | reject | `bead.refused.call`, or `bead.refused.busy` and "Cancel is available." |
| The press is accepted | none | tick | none |
| First audio arrives; Resume | open | open | none |
| Finger enters or leaves a hold target | none | tick | none |
| Keep listening chosen | none | double tick | none |
| "Still there?" countdown | none | one tick a second | none |
| A dictation is finished and nobody spoke | close | close | `a11y.say.nothing`: "Stopped. Nothing was heard." |
| A dictation ends in which the microphone gave no signal | close | close | `a11y.say.no_signal`: "No sound from the microphone" (**B**). Once. |
| A dictation is finished with sound but no words | close | close | `a11y.say.no_words`: "No words found. Try again is available." With "keep nothing": "No words found." |
| Clean-up leaves nothing | close | close | `a11y.say.nothing_left`: "Nothing left to insert. Use original is available." |
| Paused | close | close; needs you for a pause the person did not ask for | `a11y.say.paused`: "Paused. The microphone is closed." After a long silence: `pill.paused.silence`. |
| Capture stops | close | close | none; the result follows |
| Working for more than 4 s | none | none | `a11y.say.working`: "Still working." Once. |
| The on-device offer appears | none | none | `a11y.say.slow`: "{provider} is slow. You can use the on-device result now." Once. |
| Inserted | done | done | `a11y.say.inserted`: "Inserted, {count} words" (**B**). Then the strip's one line, if any: clipboard, line breaks or fallback. |
| Check it | none | double tick | `a11y.say.checkit`: "Sent, not confirmed. Check it." |
| Sent elsewhere by design | done | done | `a11y.say.sent`: "Copied", "Saved to Notes" or "Sent to {name}" |
| Kept | needs you | needs you | `a11y.say.kept`: "Kept." and the reason from §4.9 |
| Kept, another text box | needs you | needs you | "Kept. You are in a different text box. Insert here is available." |
| Cancelled, also when the "Still there?" countdown ends and nothing was heard | close | close | `a11y.say.cancelled`: "Cancelled. Recover is available." With "keep nothing": "Cancelled and deleted." |
| Cancel on more than a minute | close | close | `cancel.confirm.title` |
| A Needs-you card opens | needs you | needs you | Its title, then its sentence |
| Undo | none | tick | "Undone." or `undo.blocked` |
| The person switches Mode | none | tick | `a11y.say.mode`: "Mode: {mode}" |
| The person hides the Bead | none | tick | `a11y.say.hidden`: "Hidden for {duration}" · "Hidden in {app}" · "Hidden until you turn it back on" |
| The person moves the Bead | none | tick | `a11y.say.moved`: "Right edge, half way down" |

```mermaid
sequenceDiagram
  participant P as Person
  participant B as Bead
  participant S as Screen reader
  P->>B: activate
  B-->>P: tick
  Note over B: first audio arrives
  B-->>P: open sound and haptic
  Note over B,S: microphone open, nothing to speak
  P->>B: activate again
  B-->>P: close sound and haptic
  B->>S: Inserted, 14 words
  S-->>P: speaks it
```

### 5.6 Switch Access and Voice Access

- Every action in §5.4 is reachable by scanning, with no timed step and no hold.
- For voice control the Bead's name is `bead.name`, so "tap Just Talk" should start it: **to prove in a spike**.
- "Finish dictation" (the phrase can be changed for each language; "stop listening" is not offered, because it is Voice Access's own command) and the other spoken commands that end or cancel a dictation work wherever an engine on this phone gives live text for the language, whether or not that text is shown. Elsewhere a dictation ends by itself after a pause, with a key or with the Bead. Spoken commands are defined per language in [`text-pipeline.md`](../architecture/text-pipeline.md).

---

## 6. Notifications

No permanent notification, either to stay alive (JT-REL-03) or to start a dictation, and none that opens the keyboard picker. No rating, tip or offer is ever a notification (JT-QUIET). Every kind has its own channel, and switching one off must not break dictation.

### 6.1 Channels

| Channel | Name shown | Description shown | Default | From |
|---|---|---|---|---|
| `ch.recording` | While recording | Shows only while Just Talk is recording or working. | Silent | M1a |
| `ch.results` | Kept text | When text could not be typed in and the Bead is not on screen. | Silent | M1b |
| `ch.hidden` | Hidden, paused, bank | A way to bring the Bead back after you hide it, pause Just Talk or use Bank mode. | Silent | M1b |
| `ch.off` | Switched off | Tells you when Just Talk is switched off, with a link to the fix. | One sound; none for the neutral notice | M1b |
| `ch.downloads` | Model downloads | Progress while a speech model downloads. | Silent | M1a |
| `ch.health` | Health | When a system update changes a setting Just Talk depends on. | Silent | M1b |
| `ch.backup` | Backup and export | When a scheduled export fails. | Silent | M3 |
| `ch.packs` | Pack updates | When a pack you subscribed to has an update to review. | Silent | M3 |

What Android shows if the recording channel is switched off is **not established**.

### 6.2 Texts

| Key | Title, text and actions | When |
|---|---|---|
| `notif.rec.starting` | Starting… | Before the first audio (**B**) |
| `notif.rec.title`, `notif.rec.text` | **Listening** · {duration} · {app} · On this phone. Or "Sent to {provider}". | Microphone open |
| `notif.rec.working` | Working. The microphone is closed. | After capture stops |
| `notif.rec.paused` | Paused. The microphone is closed and what you said is safe. | While paused, also after a password box, another display or an app where the Bead is hidden took the pill away |
| `notif.rec.stop`, `notif.rec.cancel` | Stop · Cancel | Actions. Stop finishes and keeps the words; Cancel can be recovered. |
| `notif.last` | Insert last · Copy last | Actions (JT-SRF-05, **B**) |
| `notif.kept.title`, `notif.kept.text` | **Kept for you** · the reason from §4.9 | A dictation ends away from the Bead |
| `notif.kept.insert`, `notif.kept.copy` | Insert · Copy | Actions |
| `notif.hidden.title`, `notif.hidden.back` | **Hidden until {time}** · Bring back | Hides with an end time only (**B**) |
| `notif.start` | **Tap to dictate** · For {app} | An app asked for a dictation with the Bead off, and Android does not allow the capture screen (M3, **B**) |
| `notif.paused.title` | **Just Talk is paused** · It is not observing anything. · Resume | After Pause |
| `notif.bank.title` | **The Bead is off for your bank** · Hold both volume keys to bring it back. · Bring it back | Bank mode (**B**). Without the shortcut: "Android's settings bring it back." Never the "switched off" notice. |
| `notif.off.*` | See `off.notif.*`, §4.12 | |
| `notif.dl.title` | **Downloading {engine}** · {percent} · {size} · Pause | Download |
| `notif.dl.done` | {engine} is ready | Removes itself |
| `notif.health.title`, `notif.health.text` | **A system update changed a battery setting** · Your phone may put Just Talk to sleep again. · Open Health | After an update, when a check that passed now fails |
| `notif.backup.failed` | The export folder could not be written to. Choose it again. | Scheduled export |
| `notif.pack.title` | **"{name}" has an update** · See what changes | Team pack |

**Live update** (JT-SRF-10, M3, Android 16 and later), only while a dictation runs away from the Bead. Android limits these to ongoing, user-started, time-sensitive activities; its status chip is at most 96 dp wide and shows text in full only under seven characters (**vendor documentation**, research 10 §B.8). So the chip carries the timer and no word.

### 6.3 Lock screen

The lock-screen version carries the title only. No notification ever contains the person's words; the reason and the buttons Insert and Copy are enough.

---

## 7. Plurals, numbers, time and right-to-left

Standard localisation practice (Unicode CLDR and the bidirectional algorithm), not from the research.

### 7.1 Plurals

- Every string with `{count}` or `{chars}` has a form for each plural category of the language. "(s)" is never written, and a sentence is never joined from a number and a noun.
- Zero gets its own sentence where the meaning changes: "Just Talk has sent nothing off this phone today".

| Key | One | Other |
|---|---|---|
| `a11y.say.inserted` | Inserted, 1 word | Inserted, {count} words |
| Same, languages written without spaces | Inserted, 1 character | Inserted, {count} characters |
| `kept.reason.partial` | The first word arrived. … | The first {count} words arrived. … |
| `log.landing.verify` | The whole text box, once, … | The whole text box, {count} times, … |
| `imp.add` | Add 1 item | Add {count} items |
| `teach.add` | Add 1 word | Add {count} words |
| `words.count` | 1 entry. No limit. | {count} entries. No limit. |
| `health.fix.title` | 1 thing to fix | {count} things to fix |
| `health.off_count`, second sentence | One of them may have been you. | {total} of them may have been you. |
| `log.masked` | Today: 1 password box left alone. | Today: {count} password boxes left alone. |
| `priv.recogniser_used` | … was used once; where that audio went is not known | … was used {count} times; where that audio went is not known |
| `health.home.ok` | 1 check passes | All {count} checks pass |
| `health.home.fix` | Health: 1 to fix | Health: {count} to fix |
| `rcpt.read.landing` | 1 character around the cursor, … | {chars} characters around the cursor, … |
| `rcpt.week.some` | Just Talk has sent 1 dictation … | Just Talk has sent {count} dictations … |
| `teach.found` | {value}, once | {value}, {count} times |
| `ways.bead.detail` | Shown in 1 app this week | Shown in {count} apps this week |
| `stats.words` | word this week | words this week |
| `stats.dictations` | dictation | dictations |
| `a11y.state.dot` | , 1 suggestion in History | , {count} suggestions in History |

### 7.2 Numbers and units

- Digits, never number words, for values: "3 languages". Two exceptions, up to ten: `awake.first.body` and `disc.acc.off`. The locale's digits, decimal mark and grouping.
- A non-breaking space before a unit: "0.4 s", "670 MB".
- A measured time under 10 s has one decimal; from 10 s none. A running counter shows whole seconds.
- File sizes are always in MB (1 MB = 1,000,000 bytes). The research gives some in MiB (research 09 §6.5), so convert those first: 640 MiB is about 670 MB.
- Ranges use an en dash without spaces: "1–10 s". Percentages are whole: "42%".
- "dp" and "ms" appear only in Bead settings and Advanced.
- Limits are the published number, never "a few". Prices come from Google Play.

### 7.3 Durations

| Use | Form | Examples |
|---|---|---|
| Running timer | `m:ss`; over an hour `h:mm:ss`. Mono typeface, always left to right. Tally Light may show "00:04". | 0:04 · 12:30 · 1:02:07 |
| A length in a sentence | Largest two units, abbreviated | 48 s · 1 min 48 s · 1 h 12 min |
| Retention or hiding | Spelled out | an hour · 24 hours · 7 days |
| Spoken by a screen reader | Full words | 1 minute 48 seconds |

### 7.4 Clock times and dates

- The phone's 12- or 24-hour setting, locale and local time: "15:20" or "3:20 pm".
- Today has no day name; then "Yesterday"; the six days before that use the day name ("Tuesday 14:02"); then "30 Dec", with the year if it is not this one.
- Relative time only for freshness, on Health, Home, History and the Bead page: "just now" under a minute, "{count} min ago" under an hour, then the clock time.
- The Access log, Receipts and "Bead is off" messages always give the exact time. Exports use ISO 8601 with offset.

### 7.5 Punctuation

- Readouts are separated by a middle dot with a space each side.
- Quoted names take the locale's quotation marks. This file shows straight quotes; the shipped English uses curly ones.
- The angle marks in "Sent to ‹provider›" are documentation only.

### 7.6 Right-to-left and long translations

- The Bead starts on the trailing edge of the interface language: the left in a right-to-left one. After that its controls mirror by the side it is docked on, not by language (JT-BEAD-04).
- Dotted readouts run in reading order. Each inserted name is isolated, so that a Latin name does not reorder its neighbours.
- Timers, sizes and versions stay left to right. The person's words take their direction from the words themselves.
- Arrows that mean "forward" or "back" mirror. The microphone, check, question and exclamation glyphs do not.
- Labels on the Bead must fit text 40% longer than the English (a margin set here). A panel is at most the screen width minus 16 dp; a strip has at most two rows, a card may be taller (brief §6.5). A label wraps; it is never cut with an ellipsis.
- No string needs the person's gender. Where a language forces one, rewrite the sentence.
- Every release is checked in a pseudo-locale with longer text and in Android's right-to-left pseudo-locale (ar-XB). M2 adds German, Spanish, French and Brazilian Portuguese (JT-LANG-06).

---

## 8. Store listing draft

It describes public launch (M2); §8.4 says what an earlier listing must drop. Nothing is final before D0. **Length:** in every language the title has at most 30 characters, the short description 80 and the long one 4,000, counted with the links, id and fingerprint filled in. Where a translation or the paragraph for Pro would run over, the lines about features go first; a limit, the banking paragraph and the accessibility paragraph never do. That paragraph is generated from the JT-PRIV-12 table, as DISC-3 is. **Not established:** whether a keyword field exists, and what Google Play requires a listing to say about accessibility access. No other product, no superlative, no comparison, no performance number.

### 8.1 Title

`Just Talk: voice typing`

If D0 ends with an invented name: `‹Name›: voice typing`, which leaves 16 characters for the name, and the short description becomes `Just talk. Voice typing beside your own keyboard. Offline in listed languages.`

### 8.2 Short description

`Voice typing beside your own keyboard. Offline in listed languages. No account.`

### 8.3 Long description

```
Just Talk is dictation for Android. On Android 13 or later, tap the floating mic button and speak: your words are typed into the app you are using, or kept with a Copy button if that app does not take them. Your own keyboard stays.

ON YOUR PHONE
• In the languages listed at ‹link›, speech becomes text on this phone, in aeroplane mode too. If yours does not meet our quality bar, the app says so before you start.
• No account, no word limits.
• A remote engine runs only with your own key, and you see every time audio or text is sent to it.

WHERE YOUR WORDS WENT
• Every dictation with words says how it ended. Inserted: the app showed your text. Check it: sent, not confirmed. Kept: not typed in, saved with a Copy button.
• What you say is saved on the phone as you speak, so a crash costs at most the last second.
• Undo is one tap, as long as the text box has not changed. A cancelled dictation can be recovered for 24 hours, unless you choose to keep nothing.

WHAT IT CHANGES
• In six languages, Tidy adds punctuation and removes filler words. It cannot write a word you did not say.
• Rewriting is your choice, for each Mode and app.

WHAT YOU CAN CHECK
• Each Receipt says which engine ran, where the audio went and what was read. The Access log lists every time Just Talk read a text box in the last 30 days, and why.
• No analytics. We never train models on your words. Only you send problem reports, with none of your words unless you add them.
• Privacy policy: ‹link›, and in the app.

TWO WAYS IN
• Floating mic button: Android 13 or later, the microphone and accessibility access. We call it the Bead.
• Just Talk keyboard, a voice keyboard: Android 10 or later and the microphone.
• Tablets, foldables and Chromebooks are not tested yet.

BANKING APPS
Some banking apps refuse to open while any app has accessibility access. Bank mode switches ours off in one tap and the Just Talk keyboard keeps working, but we cannot promise that every bank accepts it. The Bead is hidden in the banking, payment and password-manager apps on our published list.

WHY ACCESSIBILITY ACCESS
Just Talk uses Android's accessibility API to show the Bead when a text box is active, type your words in and check that they arrived, get spacing and capitals right, and replace, edit or undo text when you ask.
It sees your taps, which app is in front, where the text box is and what kind. Android can send the box's text along with that; Just Talk drops it unread.
On this phone it reads up to 40 characters each side of the cursor, its own typing included, for spacing, to check that your words arrived and that nothing changed before Undo, then discards them. Before Undo, Original, another Mode or a fix, it also reads back all it typed. It reads the whole text box once if the app gives no sign that your words arrived, before and after it fills an empty box in one step, and once for Insert again; Android hands over all its text, and Just Talk keeps only those characters. Text you select and replace is held while Undo is offered.
Android also reports text changes in every app. Just Talk ignores them, except for up to a second after it types: then it notes the time, the window and how many characters were added, to see that your words arrived.
It does not read your screen when no text box is active, take screenshots, or work in boxes an app marks as a password. A box that is not marked cannot be recognised. It presses no button in another app and sends nothing it reads, unless you switch that on for an app or use Edit by voice, Ask or Apply a Mode.
You are shown this before you grant access, and can use the Just Talk keyboard instead.

IS THIS THE REAL ONE?
Our official page, ‹link›, lists our links, the package id ‹id› and the signing fingerprint ‹fingerprint›.
```

Once something is for sale (not before M3), add: "Dictation, Modes, App Rules, Words, History, Receipts and Health stay free. Pro is one purchase through Google Play, with no subscription, and adds ‹generated list›. What people who rely on voice input need is free for everyone." With it the text would pass 4,000 characters, so the section WHAT IT CHANGES and the line on Undo leave to make room.

### 8.4 Claim check for the listing

A sentence stays only while its row is true in the shipped build and a passing test stands behind it. A claim states its limit in the same sentence (brief §14).

| Claim | Brief | From |
|---|---|---|
| On this phone; no account; no word limits; aeroplane mode | JT-PRIV-01, JT-PRIV-02; test T1 | M1a |
| Saved as you say it; at most the last second | JT-CAP-03 | M1a |
| Tidy cannot write a word you did not say | §7.3; test T10 | M1a, English; six languages with M2 |
| No analytics; no training on your words; only you send problem reports; privacy policy | JT-PRIV-05, -07; JT-SUP; §5.1 | M1a |
| Just Talk keyboard on Android 10 | §13 | M1a |
| Typed into the app you are using; your keyboard stays; Android 13 | JT-SRF-01; test T3 | M1b |
| Inserted, Check it, Kept; Undo; recover for 24 hours | JT-INS-01, -06, JT-CAP-09 | M1b |
| Receipt; Access log; banking paragraph; accessibility paragraph | JT-PRIV-03, -04, JT-REL-09, JT-PRIV-12 | M1b |
| Official page, package id, signing fingerprint | JT-SUP | M1b |
| Own key; rewriting, by Mode and by app | JT-ENG, JT-TXT-01, JT-MODE | M2 |
| Language table | JT-LANG-02 | M2 |
| Tablets, foldables and Chromebooks not tested yet | §13 | M2. A kind of device leaves the sentence only when speak, land and undo pass on it. |
| Pro is one purchase | §15 | M3 |

---

## 9. Acceptance criteria

Each is a build check or an instrumented test.

| # | Check | Rule |
|---|---|---|
| 1 | No string contains a term from §3.5 (whole word, any case; one list per language). "Lock", "Polish", "Prompt" and "AI" are listed for review instead of failing. Allowed from the start: the language "Polish", "Lock History…", "Lock Just Talk in Recents", "Lock it with a passphrase", "Brief an AI", "not prompts", engine and provider names. | JT-COPY-01, -10 |
| 2 | No string contains an exclamation mark, or the word "field". | JT-COPY-10, §3.4 |
| 3 | Every string with `{count}` or `{chars}` has every plural form its language needs. | §7.1 |
| 4 | Whenever "Listening" shows, the recorder has delivered audio within the last 100 ms (proposed here). Before the first audio it is "Starting…". | JT-COPY-02 |
| 5 | In a scripted run of every outcome and cause in §4.6 and §4.9, each dictation has one outcome in History, and the spoken result begins with it ("Sent, not confirmed" for Check it). A result sent elsewhere by design shows and says one of `sent.*` instead. A dictation with no words, or with none left after clean-up, has no outcome. | JT-COPY-03 |
| 6 | With a screen reader running: zero Just Talk announcements from the request to open the microphone until capture stops, in hold, hands-free, Keep listening, the countdown and pause. | JT-COPY-07 |
| 7 | Every row of §4.19 sits under one of the five parties. Each `err.phone.` string contains "phone"; `err.key.`, `{provider}` or "Your server"; `pro.play.`, "Google Play"; `err.jt.`, "Just Talk". | JT-COPY-05 |
| 8 | No `pro.` or `rate.` key is referenced from the module that draws the Bead, its panels or notifications, and none shows in a run of 50 dictations. | JT-COPY-08 |
| 9 | DISC-3, the listing paragraph and the declaration text name exactly the rows of the JT-PRIV-12 table that the build ships. | JT-COPY-09 |
| 10 | When insertion is forced through paste, `done.clipboard` is shown, spoken and on the Receipt. | Brief §7.4 |
| 11 | Every Kept card shows the tag, exactly one reason from §4.9, Copy, and its History line, which may drop out only as §4.9 says for 200% text. | Promise P2 |
| 12 | Every Kept and Needs-you card has exactly one filled button. | JT-COPY-06 |
| 13 | No notification, on the lock screen or expanded, has any of the person's words. | §6.3 |
| 14 | At 200% font size and 40% longer text, no label on the Bead is truncated or leaves its panel. | §7.6 |
| 15 | No string resource has a digit followed by MB, GB or a currency symbol. | JT-COPY-11 |
| 16 | Every sentence of the listing maps to a row of §8.4 whose milestone has shipped; no other product is named. | Brief §14 |
| 17 | The Bead's content description is `bead.name` in every look; its state is one of §5.3. | Brief §10.3 |
| 18 | Every row that opens a Pro feature shows `pro.tag`. | JT-COPY-12 |
| 19 | No string is identical to one of another dictation product recorded in the research. | Brief §14 |
| 20 | Mode, App Rule, Receipt and Health have one translation each per language. "Just Talk" and "Bead" are unchanged in all. | §3.1 |
| 21 | `health.counts.none_lost`, `priv.none_left`, `rcpt.audio.local` and `log.total.zero` show only when computed as true. One remote dictation with shared context makes the last three change. `priv.not_counted` always stands under `priv.none_left`, and a day with the phone's own recogniser shows `priv.recogniser_used`. | V9 |
| 22 | "Bead is off" strings name a day, time or cause only from a record. Maker steps show only with proof for that maker and version. | §4.12, §4.13 |
| 23 | Every `CheckCause` and `KeptCause` in insertion-engine §12 maps to exactly one string. | §4.6, §4.9 |
| 24 | Every want in modes-and-customization §14.5 shows one `imp.ask.*` string, and each arrives unticked. | §4.20 |
| 25 | `review.count.send` shows only where press send is in force, and never in the Accessible set-up or while an assistive service runs. Everywhere else the review step shows `review.note`, and after five minutes without a touch nothing has been typed. | §4.5 |
| 26 | On a fresh install, and after "Delete everything", every list the build ships shows its line from §4.25, and no screen is blank. | §4.25 |
| 27 | In every language, the listing's title has at most 30 characters, its short description 80 and its long description 4,000, with every ‹…› filled in. | §8 |

---

## 10. Facts not established, and where each gets settled

Strings that depend on one of these wait until it is settled. Spikes are those of brief §16.

| # | What is not known | Strings | Settled by |
|---|---|---|---|
| 1 | Whether a screen reader can focus the Bead; how speech is delivered; whether makers' own screen readers speak a state change | §5 | TalkBack, Switch Access and Voice Access |
| 2 | Whether the microphone starts from the Bead everywhere; whether a Quick Settings block can be told from another app's recording | `needs.mic_*` | Microphone start |
| 3 | What Google Play requires in the disclosure and the listing; how its reminder reads and how often it comes | DISC-3, §8, `health.play.*` | Play pre-flight |
| 4 | Android's own consent wording, and the names and paths in accessibility settings, per maker | `disc.acc.next`, `onb.find.*`, `bank.back.*` | Force-stop, revocation and shortcut |
| 5 | Battery setting names, paths and readable states per maker; which ones help | `awake.*` | Same |
| 6 | Which stop reasons Android records; whether the shortcut survives a force stop; whether tile and banner still run | `off.*` | Same |
| 7 | Whether Advanced Protection removes an existing grant on shipped phones; how an administrator's block is detected | `off.cause.protection`, `.admin` | Same, on Android 17 |
| 8 | Restricted-setting steps on Android 15 and later, for test builds | `off.restricted.*` | Play pre-flight |
| 9 | Which banks refuse the service, object to a keyboard, need a restart or look for installed apps | `bank.*`, `onb.ways.bank.named` | Bank matrix |
| 10 | Whether the phone's recogniser accepts our recording | `disc.recogniser.body`, `rcpt.audio.recogniser` | Phone's recogniser |
| 11 | Which apps confirm, ignore or refuse text; whether Android's "copied" notice appears with ours | §4.6, §4.9, `done.clipboard` | Commit and confirmation matrix |
| 12 | Whether cue sounds play under Android 17's background rules; what happens when the recording channel is off | §5.5, `ch.recording` | Microphone start |
| 13 | Whether Android lets Just Talk recognise the same display again | `bead.display.ask` | What a screen share shows |
| 14 | Whether holding the tile opens its panel; the length limit of a tile subtitle | `tile.panel.*`, `bead.set.lost`; `off.tile.subtitle` | Holding the tile to open its panel; the length limit is in no spike yet |
| 15 | Whether one-time-code boxes can be recognised | `disc.acc.never.3`, `log.masked`, `rule.kind.boxes` | Commit and confirmation matrix |
| 16 | How often people search for the words in §3.6 | §8 | Before the listing is final |

---

## 11. Changes to copy already on artboards

The artboards follow this document, and no difference between them is recorded.

---

## 12. Open questions for the brief

None at revision 4.
