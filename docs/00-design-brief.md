# Just Talk — Design Brief

**Status:** canonical, revision 4. Not built and not tested on a phone. [§19](#19-what-changed) lists what changed. Every other design document derives from this one; if one disagrees, this brief wins until it is changed here first. `PRODUCT.md`, `ARCHITECTURE.md`, `ACCEPTANCE.md` and the project README are different: they describe the working preview as it is built. † marks a value to be tuned.
**Platform:** Android only. Phones first; tablets and foldables designed for; ChromeOS and Samsung DeX planned, pending tests.
**Name:** "Just Talk" is a working name and has not been cleared (decision D0).
**Date:** 2026-12-24.

**Contents:** [1 Problem](#1-the-problem) · [2 Promises](#2-the-six-promises) · [3 Vocabulary](#3-vocabulary) · [4 Who it is for](#4-who-it-is-for-and-what-they-switch-from) · [5 Surfaces](#5-surfaces-many-ways-in-one-core) · [6 Bead](#6-the-bead) · [7 Voice to text](#7-from-voice-to-text) · [8 Modes and rules](#8-modes-and-rules-jt-mode) · [9 Words, languages, context, history](#9-words-languages-context-history) · [10 Trust](#10-trust) · [11 Customisation](#11-customisation) · [12 Look](#12-look) · [13 Architecture](#13-architecture-in-brief) · [14 Independent design](#14-independent-design-rules) · [15 Packaging](#15-packaging) · [16 What ships when](#16-what-ships-when) · [17 Decisions](#17-decisions-for-the-owner) · [18 Parity](#18-parity) · [19 What changed](#19-what-changed)

Just Talk is a voice-dictation product for Android. You speak; the right words land in whatever app you are using. It is designed to keep everything people like about Wispr Flow, fix what they complain about, and be far more adjustable. It is an independent design: its own name, look, code, prompts and vocabulary (see [§14](#14-independent-design-rules)).

A **working Android preview** (version 0.1.0) is in this repository. It covers part of this design and makes some different choices. [`product/preview-to-design.md`](product/preview-to-design.md) compares the two and gives the order of work.

Evidence for the claims here is in [`research/`](research/README.md). Nothing in the research was tested on a device; facts about other products come from public pages read through search results, and are labelled by confidence there. Feature IDs (`JT-…`) are stable and are used by the parity ledger, the complaint-resolution matrix and the specs.

---

## 1. The problem

The [complaint ledger](research/00-complaint-ledger.md) ranks 22 problems (C-01 to C-22) by how many Android reviewers report them and how much harm they do. In its order, those that shape this design:

1. **The words are lost or do not land** (C-01). Dictation finishes and the text is not in the text box, or went to the clipboard with no clear signal, or arrived twice, or replaced a draft, or a long recording is gone. By far the largest group.
2. **Setup cannot be finished** (C-02): permission screens that do not register, traps in Android's accessibility settings, a practice step with no way out.
3. **Sign-in fails, and an account is compulsory** (C-03). The lowest-rated of the large groups.
4. **Wrong, missing or invented words** (C-04), above all names, numbers and mixed languages; quality that changes without notice.
5. **The overlay vanishes** (C-05). Phone makers stop the service or remove its access, and nothing says so.
6. **It asks for alarming access** (C-06) and offers little proof of what it does with it.
7. **Limits and prices arrive without warning** (C-07).
8. **Wrong language or script** (C-08), no switching mid-sentence, weak regional languages.
9. **Banking and payment apps refuse to run** (C-09) while any app's accessibility service is on. Hiding the bubble does not help (§6.4).
10. **The overlay is in the way** (C-10): it covers the send button and cannot be limited to chosen apps. **One trigger, no keyboard** (C-11): a real keyboard surface is the most-requested feature.
11. **It only works online** (C-12). **Android gets less, and little can be adjusted** (C-13): fixed gestures, four sizes, one snooze length, no model choice.
12. **Battery, heat and a slower phone** (C-14). **Notifications that never go away** (C-15).
13. **The AI rewrites what was said** (C-16), with no off switch on the phone and no way to see the original.
14. **Advertising, billing and support** (C-17), devices left out (C-18), microphone trouble (C-19), work profiles (C-20), clashes with assistive technology (C-21), look-alike apps (C-22).

[`product/complaint-resolution.md`](product/complaint-resolution.md) answers every one of them, and says where the answer is only partial.

The things people love are simple and must be kept: it works in any text box, including notification replies and address bars; it is fast; one control does tap and hold; light clean-up that fixes fillers, punctuation, lists and "actually, make that three"; your own keyboard stays; names it has seen are spelled right.

Basic "AI removes the ums" is now given away by Google, Microsoft and others, and offline, account-free dictation with your own keys already exists on Android. **Just Talk does not win by having those. It must have them, and add what we did not find in any Android app we looked at (24 December 2026): a warning before you speak where text will not land, doubtful words marked in place, and a Receipt for every dictation.** That is what the six promises are for. The [opportunity map](research/00-opportunity-map.md) says who already does which part.

## 2. The six promises

Every design decision is judged against these.

| # | Promise | What it means in practice |
|---|---|---|
| P1 | **It hears you right.** | A published quality bar per language and phone class. Doubtful words are marked after you speak; tap one to fix it and it stays fixed. Teach it your names from any text you share to it. |
| P2 | **It lands, and you can see that it did.** | Every dictation is written to the phone before anything else happens. Text is typed straight into the field, not through the clipboard. Every insertion ends as *Inserted*, *Check it* or *Kept*, never silently lost and never doubled. Undo is one tap. The Bead warns you before you speak in an app where text will be kept instead. |
| P3 | **It only changes what you allow.** | Tidy is rules, not a language model: it can delete, punctuate and format, and it cannot write a word you did not say. Rewriting is a choice per Mode and per app. A guard checks numbers, names, negations and pronouns (in a language without word lists: length, numbers, names and script). The original is always kept and a diff shows every change. |
| P4 | **It is yours, and you can check.** | Works on the phone with no account. Every dictation has a Receipt; every read of a text box is in an Access log; an offline edition has no internet permission; "Just Talk has sent nothing off this phone today" is a line you can see, with what it does not count (Android's backup, Google Play) named under it. |
| P5 | **It is there, or it tells you why.** | Survives ordinary process kills. When the phone switches it off, you are told the next time you open Just Talk or reach for any of its surfaces Android still lets run, with guided steps. There is always another way in. |
| P6 | **It bends.** | Modes that switch by app. Rules that propose themselves from what you do. Look, gestures, engines and automation that are yours to change and to share as files. Defaults that need no setup. |

Underpinning trust: **no surprises.** On-device dictation is free and unmetered. Every real limit is a published number, and a change to a price or a limit is shown in the app and the changelog at least 30 days before. A feature that has shipped free stays free. The on-device version of a feature is never priced above its cloud version. An update is never forced before you can dictate on the phone. Losing Pro never deletes or breaks anything you made.

### 2.1 How we will know

"Much better" is a test, not a claim. Each feature release is run against Wispr Flow, Gboard voice typing and the leading open-source voice keyboard (the most-starred maintained one, chosen at each milestone and kept until the next) on three reference phones (a flagship, a mid-range Samsung, a Xiaomi with 4 GB of memory) and the scorecard is published. An urgent fix may ship on the automated tests alone.

| Test | What must be true | Promise | First applies |
|---|---|---|---|
| T1 | Dictation works in aeroplane mode, and in the default set-up a network capture shows no audio, text or identifiers leaving Just Talk, with and without a VPN. Android's own backup and Google Play's traffic are named apart (JT-PRIV-11). | P4 | M1a |
| T2 | Kill the app mid-sentence: the words come back. | P2 | M1a |
| T3 | In the 50 most-used apps every dictation ends *Inserted*, *Check it* or *Kept*; none is lost and none is duplicated, including the fiftieth message in one open chat and a 20-minute dictation. The three rates are reported; the ceiling for *Check it* is set by the spike. | P2 | M1b |
| T4 | Release-to-text, offline, mid-range phone, ten-second utterance: target p50 under 0.6 s. This assumes the words are decoded while you speak and only the tail is decoded after release; the spike confirms or resets the number. | P1 | M1a |
| T5 | A 20-minute dictation completes, with a 60 s pause in it and with the phone's shortest screen timeout. | P2 | M1a |
| T6 | From the moment the Bead responds (about 100 ms after touch) to the first captured audio: p95 under 150 ms on the phone microphone. Reported separately with a screen reader running, because Just Talk waits for its speech to end. | P2 | M1b |
| T7 | From tapping Install (on Wi-Fi) to the first inserted dictation: under two minutes. From first opening the app to the first dictation inside it: under 60 seconds with one permission. Neither waits for the larger model. | P6 | M1a, M1b |
| T8 | Word accuracy and "edits needed per 100 words" on a fixed clip set (quiet, noisy, whispered, accents, names, numbers, two languages and, where volunteers agree, atypical speech) against the same rivals, published per group. "Loses" means worse by more than the confidence interval of the clip set. A loss is published and first run says so for that language; from M2 it also stops that engine from being the default. | P1 | M1a |
| T9 | Five of five first-time users insert a sentence within ten seconds of first seeing the Bead, with no instructions; within thirty seconds using TalkBack. | P6 | M1b |
| T10 | Tidy adds no word on the whole clip set, and leaves already-clean sentences unchanged, including ones that use command words in their ordinary sense ("trial period", "a new line of shoes"). | P3 | M1a |
| T11 | Seven days on each reference phone without opening the app: the Bead is still there, or the user was told by something that still runs. A phone maker that silences everything is named as a published exception. | P5 | M1b |
| T12 | Idle cost: no measurable typing slow-down, and battery use between dictations under a limit set by the spike and then published. | P5 | M1b |
| T13 | A first-time user makes one app use Word for word, unaided, within a minute. | P6 | M2 |

From M2, a tier that loses to the rival on a language or phone class is not the default there, and onboarding says so. T4 is measured with the model loaded; the first dictation in an app you rarely use is reported apart. Apps where a shipped rule hides the Bead are left out of the 50 in T3 and in the commit matrix (§16, Spikes). Clips of music, with and without singing, are measured and reported but are not a gate. Hindi and mixed Hindi and English are measured on the bench from M1b and become a gate once an engine on the phone is offered for them.

## 3. Vocabulary

User-facing coined names are few; everything else uses the plain word people search for.

| Name | What it is |
|---|---|
| **Bead** | The floating control that appears beside your keyboard. Spoken label: "Just Talk, dictate". Store copy also says "floating mic button". |
| **Mode** | A named way of writing: engine, languages, clean-up, instructions, what happens after inserting. |
| **App Rule** | What Just Talk does in one app, kind of app or kind of field. |
| **Receipt** | The record attached to every dictation: which engines ran, where audio and text went, what was read. |
| **Health** | One screen that says whether Just Talk is working and walks you through the fix when it is not. |

Plain names: **History** (every dictation, with audio, original and result), **Live text** (words shown while you speak), **Words** (dictionary and snippets), **Notes**, **Just Talk keyboard** (the voice keyboard that needs no accessibility access), **Stats**, **Settings**. Clean-up levels: **Exact · Tidy · Rewrite · Custom**. Outcomes: **Inserted · Check it · Kept · Cancelled · Problem**; when the text was sent elsewhere by design, "Copied", "Saved to Notes" or "Sent to ‹name›" (the app, file or address; a share sheet closed without a choice ends *Kept*). Where audio went: **On this phone**, **Sent to ‹provider›**, or, for the recogniser built into the phone, **Handled by ‹name›**.

The five looks (Ready, Listening, Working, Done, Needs you) are ordinary words and may be used as status text. People read "text box", never "field"; *Field Rules* is the internal name for App Rules that match a kind of text box. Internal only: Landed (verified insertion), Guard, Joiner, Journal. "Just Talk" and "Bead" are never translated; Mode, App Rule, Receipt and Health are.

## 4. Who it is for, and what they switch from

- **Samsung and other non-Pixel owners** with weak built-in dictation and no access to Google's newest voice typing. First minute: it works in their messaging app, offline, with their keyboard untouched.
- **Wispr Flow and Typeless users** who hit a weekly cap, the session limit, a sign-in wall or a vanished bubble. First minute: no account, no cap, and a Bead that explains itself.
- **Privacy-first users and work phones** that cannot send audio to a third party. First minute: aeroplane mode, and a Receipt that says nothing left.
- **Tinkerers** who want their own models, prompts, gestures and automations.
- **People who rely on voice** because typing is slow, painful or impossible. The Bead is a first-class accessibility citizen and can be started without touching the screen.
- **Multilingual speakers**, including people who mix two languages in one sentence. Where on-device engines cannot do that yet, Just Talk says so and offers the engine that can.

## 5. Surfaces: many ways in, one core

One dictation core is exposed through several surfaces, so a dead overlay never means no dictation. Nothing can type into another app without either the accessibility service or the Just Talk keyboard being active; the table says where the text goes otherwise.

| ID | Surface | Android | Works without accessibility access? | Where the text goes | Milestone |
|---|---|---|---|---|---|
| JT-SRF-01 | **Bead** (accessibility overlay; leaves no "displaying over other apps" notice) | 13+ | No | Into the focused field | M1b |
| JT-SRF-02 | **Just Talk keyboard** (voice keyboard that hands back to yours; registered as one, so the microphone key of a keyboard that supports it can open it) | 10+ | Yes | Into the focused field, with true live text | M1a |
| JT-SRF-03 | **Quick Settings tile** | 10+ | Yes | Field if the Bead is on: the microphone opens at once, then the shade closes and the text box takes the focus back (the same when you finish); else the clipboard and History, and from M2 Notes too. Also shows status. Where the Bead cannot type (Android 10–12, the Bead never set up or blocked by Advanced Protection or an administrator, or you said "I don't need the Bead"), a tap opens the capture screen, Just Talk's own recording screen, which records at once; one setting makes it open the keyboard picker instead (see the keyboard loop below). Otherwise, if Android has switched the Bead off, a tap opens the fix, with "Dictate to clipboard" beside it. On a locked phone a tap asks you to unlock first, and nothing is recorded before that. Holding it opens its panel: Bank mode, Pause, Hide, Bring back, Reset the Bead. | M1b |
| JT-SRF-04 | Home-screen widget; app shortcuts (bring the Bead back, Bank mode and reset come with M1b) | 10+ | Yes | Notes or clipboard | M3 |
| JT-SRF-05 | Notification actions (insert last, copy last, stop, cancel, bring back). No standing notification starts a dictation | 10+ | Yes | Field if the Bead is on; else clipboard | M1b |
| JT-SRF-06 | Hardware triggers: up to three keys or switches on an external keyboard (start and finish, Cancel, Undo; M1b); wired headset button. Experimental: volume-key hold, Bluetooth headset button (tap to toggle), mouse and stylus buttons. Android's own accessibility shortcut is **not** a dictation trigger: it turns Just Talk on and off (§6.4). | 13+ | No | Field | Keys M1b; rest M3 |
| JT-SRF-07 | Share target: transcribe audio, clean up text, **learn words from this** | 10+ | Yes | Back to the share sheet, Notes or History | Text M2; audio M3 |
| JT-SRF-08 | Text-selection action "Edit with Just Talk" | 10+ | Yes, in apps that show the standard menu (often under More) | Replaces the selection where the app allows | M2 |
| JT-SRF-09 | System speech recogniser for apps and keyboards that ask for one (Gboard and Samsung Keyboard do not). Off until you switch it on; only engines on this phone serve it | 10+ | Yes | Back to the caller | M3 |
| JT-SRF-10 | Live update (Android 16+), only while a session runs away from the Bead | 16+ | Yes | — | M3 |
| JT-SRF-12 | Automation: intents and a Tasker plugin (§11.5) | 10+ | Start needs the Bead on; otherwise it opens a capture screen, or shows "Tap to dictate" where Android does not allow that | As requested | M3 |
| — | JT-SRF-11 is retired and will not be reused. | | | | |
| later | Assistant role; Wear OS; wake phrase "Voice start" (D15) | — | — | — | unscheduled |

The Bead is drawn by the accessibility service as an accessibility overlay. **Just Talk never asks for "Display over other apps".** Grants: two required for the Bead (microphone, accessibility access) and one recommended (notifications); some phones also need a battery setting. The Just Talk keyboard needs the microphone and to be enabled as a keyboard. Dictating inside the app needs the microphone only.

**The Just Talk keyboard loop.** It is a fallback, not an equal, on keyboards that will not hand over to it. Getting in: the system keyboard-switch key, or the microphone key of a keyboard that supports voice keyboards, or, where the Bead cannot type, the tile. There a tap on the tile opens the capture screen, which records at once and has the text button "Use the Just Talk keyboard"; the button opens Android's keyboard picker (three taps). One setting changes it: "Without the Bead, the tile opens" **The recorder** (default) · The keyboard picker, which a small Just Talk window then opens straight away (two taps). The target is two taps; a spike measures every way in, both of the tile's included. The microphone key opens the first voice keyboard your keyboard finds; if the phone's own voice typing is on, it often opens that instead, and first run says how to switch it off. Getting out: it returns to your previous keyboard by itself, 3 s † after *Inserted* so that Undo can be used; after *Check it* or *Kept* it stays until you act; "Stay" is an option for long sessions, and is on in the Accessible set-up and while an assistive service runs. The 3 s follow the system accessibility timeout. An App Rule can say "use the Just Talk keyboard here"; it hides the Bead there and offers the switch. It does not by itself satisfy a banking app (§6.4). While it is open the keyboard also gives you delete, new line, cursor movement, common punctuation and Undo; once it has handed back, the text is in History but Undo is no longer offered, because nothing of ours is attached to the field.

### 5.1 App structure

Five destinations: **Home** (a status line that links to Health; a large "Dictate a note" button that makes a real note, kept in History until Notes ship; a *Kept* dictation first if there is one; the latest dictations; then Notes (M2). A short lesson shows only until the first successful dictation) · **History** (search, every dictation, Notes) · **Modes** (Modes and App Rules) · **Words** (dictionary, snippets) · **Bead** (presets, look, feel, behaviour, gestures). **Settings** opens from all five: Engines and models, Languages, Ways in, Theme (the phone's, Light or Dark), Privacy and data, Stats, Health, Automation, Backup, Advanced, Pro and about (buy, restore, refunds and licences, two taps from Home), and under it the privacy policy. Wide screens use two columns. On Android 10–12 the Bead destination explains why it is not offered and leads to the keyboard's settings. Settings search, reset and a "changed from default" filter are global. Pro features are marked item by item; nothing a complaint depends on sits in Advanced or behind Pro. The Bead's More menu offers "Settings for this app".

### 5.2 First run (JT-ONB)

- JT-ONB-01 First dictation inside the app within 60 seconds of first opening it, with the microphone permission only, on a small starter model shipped with the app. The first screen shows one before-and-after example of the clean-up before anything is asked for. The better model downloads afterwards (size, memory need and a mobile-data choice shown) and never blocks dictation.
- JT-ONB-02 Language choice, preset from the phone, decides which model is offered and says plainly which tier covers it. If the starter model does not cover the language, the first screen says so and offers the download, or from M2 the phone's own recogniser, instead of a bad first result.
- JT-ONB-03 Grants in stages, each useful alone and each skippable: the microphone first, then only what a chosen way in needs. "How should Just Talk appear?" shows the Bead first, marked Recommended, then the Just Talk keyboard; both can be chosen. Where the Bead is not offered (in M1a, on Android 10–12, or where the phone does not allow it) only the keyboard shows. Steps are named, not counted ("1 of 5" is wrong when steps can be skipped), and every step has Back and "Not now". No browser or web page opens. On a tablet, foldable, Chromebook or DeX the first screen says what is untested. **If a finance app known to refuse accessibility services is installed, this screen says so by name before the permission, shows the keyboard first and marks the keyboard as Recommended**; the list is short, bundled and published, and the check stays on the phone. Limits known for that app (§6.4) are said there too.
- JT-ONB-04 A practice field teaches tap, hold, Keep listening, Cancel and Undo with a ghosted Bead; the hold tasks are left out in a tap-only set-up or while an assistive service runs. Optional exercises: a message, an email, a quiet voice.
- JT-ONB-05 Trap guards: the accessibility "shortcut" switch mistaken for the main one (the guide points at the main switch and says to leave the other one for later), restricted settings, work-profile installs, administrator blocks; TalkBack switched on by mistake (Just Talk says so and shows how to turn it off); the app notices a grant within 2 s and returns by itself.
- JT-ONB-06 Plain disclosure before accessibility access (JT-PRIV-09). Notifications are asked for after the first successful dictation into another app, by Bead or keyboard, with the reason. The battery step is offered after the first success, not before.
- JT-ONB-07 Three optional steps from M2: **"How tidy?"**, one screen that offers Tidy (on this phone, the default) or a smarter rewrite with your own key (which makes Clear the default Mode), with an honest sentence about the difference; "Teach it your names" (JT-DICT-05); and "Names on this phone" (§9). First run is replayable from Health.

## 6. The Bead

The Bead is the product's signature. Full detail: [`ux/bead-spec.md`](ux/bead-spec.md).

### 6.1 Principles

1. **Five looks, each with its own outline**, readable with colour removed. Ready and Listening share the microphone glyph; outline, size and timer tell them apart.
2. **The Bead has exactly one hue, and it means the microphone is open.** Open is shown three ways: that hue, a clear step up in size (hands-free, the pill is that step), and a running timer. Any one alone is enough. Hue and size change the moment the microphone opens and go back the moment it closes. The timer, the open cue and the word "Listening" wait until audio is really coming in (usually a few hundredths of a second; longer with a wireless headset); until then the label is "Starting…". In a hold the timer joins when the hold is confirmed. Done and problems are neutral on the Bead.
3. **The shape is the meter.** While listening, the Bead's edge follows your voice. There are no bars.
4. **Cancel while listening and working; Undo after it lands.** Cancel is reversible (JT-CAP-09).
5. **The resting Bead never overlaps the caret line, the keyboard or the send button** where the app exposes their positions. Anything larger is a *panel* (§6.5).
6. **Nothing is gesture-only.** Every action has a visible control or a menu item, and a TalkBack action.
7. **Quiet by default** (§10.4): at most one passing element after a dictation.

### 6.2 The five looks

| Look | Silhouette | Meaning |
|---|---|---|
| **Ready** | Soft square with a microphone glyph. Collapses to a slim **tab** at the edge when it should stay out of the way, or when idle, if you choose so. **When idle**: Stay (default) · Shrink · Tab. After 4 s † without a touch, Shrink draws it at its smallest size with the same touch target, and Tab folds it to the edge; any touch brings it back. | A text box is active. |
| **Listening** | Scalloped bead with the microphone glyph, in the microphone hue; its edge follows your voice; timer. In a hold it grows under the thumb; hands-free it sits in the pill and is the largest and brightest item there. | The microphone is open. |
| **Working** | Circle with a travelling wavy edge. No hue: the microphone is already closed. | Recognising and cleaning. After two seconds on a remote engine it offers "Use the on-device result now" (on the phone's own text at Tidy, whatever the Mode). A tap on the Bead while it works cancels nothing: it opens the strip "Still writing the last one" with a Cancel button (reversible, until the text has been sent). From M2 a *hold* starts the next dictation (the microphone opens once the hold is confirmed): results go in in order, each to its own text box, with one waiting at most (waiting for Done does the same; "Start the next one" is in the accessibility actions, and in the Accessible set-up under More, which stays on screen while Working); Undo and More act on the latest one that ended with an outcome. Until then a new start is refused with the same strip. |
| **Done** | Circle with a check, then a small **Undo** beside it. *Check it* shows the same circle with a question mark and "Not there? Insert again · Copy". Text sent elsewhere by design shows it with the copy, note or share icon, never a check. | Inserted and verified, sent but not confirmable, or sent elsewhere by design. |
| **Needs you** | Soft diamond with an exclamation mark, opening a card with one plain sentence and one main button. | *Kept* (could not insert: Insert here · Copy · Retry), a problem (audio is safe), or something a live service can see is wrong: microphone permission removed, microphone blocked in Quick Settings, model missing, engine failing. |

Modifiers, not states: a **sending pip** appears only when audio or text leaves the phone for this dictation (the default, on-device, is unmarked); a **will be kept** badge appears before you speak in an app where insertion is known not to work.

**Absences.** *Hidden*: no text box, or a rule hides it; the reason is shown in Health and on the tile ("Hidden here because: banking app"). *Hidden for a while*: your choice from the drag target; ways back that need no motion are the tile, a silent "Hidden until 15:20 · Bring back" notification, an app shortcut and Health. *Bead is off* is **not** something the Bead can show: when Android has switched the accessibility service off or the app was force-stopped, no Just Talk code is running. §10.2 says how the user learns it.

### 6.3 Default gestures

Three, and only three, are on by default.

| Gesture | Action |
|---|---|
| **Tap** | Start hands-free. The pill's Done button sits exactly where the Bead was, so tapping the same spot again finishes. |
| **Hold** | Hold to talk; let go to finish. When the hold is confirmed, a callout opens beside the thumb with the live level and timer and two labelled targets: **Cancel** and **Keep listening**. A target acts only when the finger is released on it. |
| **Drag** | Move it. One target at the bottom, **Hide…**, opens: For an hour (or the length you set) · In this app · Until I turn it back on. |

Shown only when relevant, with no gesture: a **Mode chip** above the Ready Bead once you have two or more pinned Modes or languages; tap it to switch. A **More** button is always on the hands-free pill and in the Bead's accessibility actions; it reaches Mode, language, Insert last, History, Notes, Edit by voice, Ask, Move, Hide and "Settings for this app". **Move** nudges the Bead with buttons, sends it to the other edge, and holds "Keep it here in this app", so no move needs a drag. Opening More closes the microphone: a session in which nothing was said yet is dropped without a trace, one with speech is paused. From rest, More is therefore two taps on the same side of the screen; in the Accessible set-up a More button also sits beside the Ready Bead.

Off until switched on in Bead › Gestures: double-tap (it adds a 0.3 s wait to every tap), flicks, slides without a visible target, hardware keys, shake to bring back (§11.2).

**How a touch is read (JT-BEAD-01).** A touch that leaves the slop radius before ~100 ms is a drag and never opens the microphone. A touch still inside slop at ~100 ms is a press: the recorder starts and that audio is kept (on a Working Bead only once the hold is confirmed, §6.2). Lifting before the hold threshold (250 ms, or the phone's "touch and hold delay" if you have changed it) is a tap, including a very quick one that lifts before 100 ms; staying is a hold. A press the system interrupts (a call, a gesture) becomes hands-free, so nothing said is lost. A hold released on the Bead within ~600 ms with no speech is treated as a tap. A second press within 500 ms is ignored, unless double-tap is switched on. An empty transcript never inserts. If sound was heard but no words were found, one line says "No words found · Try again"; Try again does not repeat the same pass: it skips no quiet part, uses the next engine if there is one, and lets you pick another of your languages. If the text stages leave nothing (only "um", or all of it taken back), the line is "Nothing left to insert · Use original". A session you finish in which nobody spoke ends silently, with a quiet row in History; a screen reader says "Stopped. Nothing was heard." In all three cases the audio is kept for 24 hours † (not with "keep nothing" on), there is no outcome, and nothing is counted.

**Session manners (JT-BEAD-02).** No session cap; an elapsed timer shows. A hands-free session in which nothing above the room's noise is heard in the first 8 s shows a short "Still there?" countdown and then cancels (*Cancelled · Recover*). Sound that may be speech counts as speech, so a session with only doubtful sound is never cancelled. After 120 s † without speech (adjustable, can be off) the same countdown shows and the session pauses with the microphone closed; what you say after that is not recorded, and the pill says so. "No sound from the microphone" appears only when the microphone is blocked or silent at the signal level, never because you paused to think; a screen reader says it once the microphone is closed. If the text box loses focus or you change app, the dictation goes on and the pill stays; at Done, Just Talk asks "Insert here?". A phone call or the screen turning off pauses the session and keeps it. So do a password box taking focus, another display being connected, and an app where a shipped privacy rule or Presenting hides the Bead coming to the front; these also hide the pill and any open card, which return when you leave (answering that the display is your own carries the dictation on). A dictation you started in such an app keeps its pill. During a call a new dictation is refused, with the reason. A paused session left alone for ten minutes is filed in History as *Kept*; it is never inserted.

### 6.4 When and where it shows

- **When (JT-BEAD-03).** Full Bead when an editing session is active *and* the on-screen keyboard is visible or a hardware keyboard is in use. Session active but keyboard dismissed: the tab. (While you drag it, the Bead always takes its full shape.) Tapping the tab starts a dictation like the Bead itself. Session ended: removed within 150 ms. It works in inline notification replies. A global choice, made at first run and changeable any time: **Everywhere** (default) · **Only in apps I choose** (a plain list; App Rules take it over in M2) · **Only when I call it**.
- **Field Rules (JT-MODE-06).** Shipped, visible, editable defaults by kind of field: message and multi-line → Ready; search and address bars → tab, Exact, no final full stop; number and phone → tab; password fields the app masks → never, not configurable, nothing saved; the same for one-time-code fields, as far as a spike shows they can be recognised. These defaults ship with the first Bead (M1b); editing them comes with Modes (M2). Fields that merely ask keyboards not to learn (terminals, some code editors) ask once per app and stay out of History by default.
- **Where (JT-BEAD-04).** One position per orientation and display (per fold posture from M3; after a fold or unfold the Bead always stays on screen), set by a plain drag and used in every app. A per-app position exists only when you choose "Keep it here in this app". Automatic avoidance may slide the Bead along its own edge by the smallest distance, visibly, and return it; it never changes sides. The side it is docked on sets the mirroring of its controls. It rests clear of the back gesture and of Android's own floating accessibility button. Where no height is free (landscape), it waits as a tab, and if even that would cover the text box it hides and Health says why. It starts on the trailing edge of the interface language. Alternatives to the edge: free placement; keyboard-corner dock.
- **Hidden by default in the banking, payment and password-manager apps on our published list**, for privacy, from M1b: the accessibility service reads and types nothing there and History keeps nothing from there. You can hide it in any other app, and from M2 change the default per app; showing it again asks first. The Just Talk keyboard, if you choose it there, works as in any app. A dictation started from the tile, a key or automation in an app where any App Rule hides the Bead ends *Kept*, with Copy, and says why.
- **Hidden by itself** on the lock screen, in masked fields, and (best effort, tested per phone maker) in the notification shade without a focused reply, full-screen video, camera and games. It cannot detect screen sharing. A "Presenting" rule, shipped with the first Bead, hides it in meeting apps and when another display is connected; desktop modes and monitors are no exception, a tablet's own screen is not another display. The first time, the phone asks "Is this your own screen?". Yes carries a paused dictation on. No, or no answer, keeps the Bead hidden there. A new start while the question is open asks it first; after No, your own start from the tile or a key works and shows the pill, and automation is refused. The answer is remembered for that display, if a spike shows that Android lets us recognise it again. Surfaces that show your words are also marked sensitive; whether Android then blanks them in a share is a spike, not a promise.
- **Banking apps (JT-REL-09).** Some banking and payment apps refuse to run while *any* app's accessibility service is switched on. All of this rests on reports, not device tests; the bank matrix is a required spike.
  - *Why hiding does not help.* These apps look at the phone's list of enabled services, so hiding the Bead, excluding the app or using a work profile changes nothing, and Just Talk says so.
  - *What does work* is **Bank mode**: one tap on "Switch off for your bank" (from the tile's panel, an app shortcut, Health or the App Rule card), and the service switches itself off. *Open ‹your bank› without Just Talk* does both in one step, because many of these apps check as they start. Android does not let an app switch itself back on, so the way back is Android's own **accessibility shortcut** (both volume keys, or a gesture), which Just Talk offers to set up when Bank mode is first used, in the "Bead is off" guide and in Health; without it, the guided path in Settings. That is why the shortcut turns Just Talk on and off instead of starting a dictation. Choosing Bank mode never triggers the "was switched off" notice; a silent "The Bead is off for your bank" shows the way back, and the tile reads "Off for your bank" and leads back with a tap. The Just Talk keyboard and Notes keep working.
  - *Three limits*, stated before the Bead is switched on when such an app is found: a few banks also object to an unfamiliar keyboard being *enabled*, not only selected; one payment app (reported in India) stays blocked until the phone restarts; and one South African bank is reported to look for the app being *installed*, which Bank mode cannot help.

### 6.5 Panels

Two sizes of one component, both growing from the Bead toward the screen centre and at most the screen width minus 16 dp. Opening one never moves the Bead. A **strip** (the pill, Undo, *Check it*, *Cancelled*, "No words found", "Still writing the last one") is at most two rows. A **card** (*Kept*, *Needs you*, Fix, the Edit diff, More) is taller, never covers the caret line or the text it is about, and opens only because you tapped something or because your words need you (one exception: "Is this your own screen?"). Both close on an outside tap (but a *Kept* card that says "Tap a text box first" stays while you tap one) and respect the system accessibility timeout. Anything you type into, scroll, browse or choose from a longer list (History, Notes, a long answer, Mode and language, Hide…) opens as a half-sheet. One exception: at the largest text sizes, the two lines of text on a *Kept* card scroll where they are. A sheet you only tap or scroll never takes focus from the text box and closes with its Close button or a tap outside; one you type in does take focus, closes with Back too, and the dictation stays bound to the box it started in.

- **Hands-free pill:** Cancel · scallop with the microphone · timer · More · Done, with Done at the Bead's original spot and Cancel furthest from it. Done carries the `stop` icon (a rounded square), because a check means only *Inserted*. Pause and the Mode chip appear when enabled or relevant.
- **Undo:** one button that acts at once, plus More holding Original, Copy and the removed words, struck through (tap one to restore it), and from M2 Try another Mode and the Fix card. After a Rewrite or Custom Mode, Original sits on the strip itself. One caption line under it says where the speech was handled ("On this phone") or, in its place, makes one offer. It folds away on the next touch in the app or after 10 seconds (longer if the system accessibility timeout says so); Undo, Original, Try another Mode and Copy stay in More and in the accessibility actions until the next dictation has an outcome.
- **Live text:** drawn over the top of the keyboard (about its suggestion bar and first row; inside the keyboard's bounds, never over the app's compose row) only while the microphone is open; attached to the Bead when there is no on-screen keyboard. It takes and ignores touches, so nobody types on keys they cannot see. Default: hands-free only. Options: never · always.
- **Ready to insert** (the optional review step, §10.4): names the app, shows the text, and offers Insert · Keep talking · Original or tidied · Cancel. Close and a tap outside do the same as Cancel: nothing is typed, and the words stay recoverable for 24 hours. *Kept* offers Keep talking under More.
- **Fix card (JT-FIX):** see §7.5.

### 6.6 Feedback and learning

Every state change gives shape, glyph, haptic and (optionally) sound. **While the microphone is open Just Talk never speaks**: open and close are an earcon plus a haptic; speech comes only after capture stops ("Inserted, 14 words", characters in languages written without spaces, or the reason). Ready and Hidden changes that happen by themselves are silent; ones you asked for are confirmed. Haptics are on by default. The four sounds (open, close, done, needs you) are off by default and come on by themselves when a screen reader is running; the first three times the Bead appears, the screen reader announces it. Each can be switched off.

Learning (JT-BEAD-05): for its first three appearances Ready carries a label, "Tap to talk"; after the first successful tap, once, "Hold for a quick one". Hold targets are always visible during a hold. The first drag shows the Hide… target with its label. Nothing in the default set is discoverable only by accident.

## 7. From voice to text

Full detail: [`architecture/speech-pipeline.md`](architecture/speech-pipeline.md), [`architecture/text-pipeline.md`](architecture/text-pipeline.md), [`architecture/insertion-engine.md`](architecture/insertion-engine.md).

```
press ─► Capture ─► Journal ─► Recognise ─► Text stages ─► Insert ─► Verify ─► History
          mic        audio +     local live    commands →      ladder     the app's     outcome,
          service    state on    text + final  dictionary →                  own signal    Undo,
                     disk        engine        format → clean-up → guard → join         Receipt
```

### 7.0 Quality bar (JT-QA)

- JT-QA-01 One clip set and one measuring harness, run in Spikes and on every feature release against the rivals in §2.1: word errors, edits needed per 100 words after default clean-up, release-to-text p50/p95, peak memory, battery and heat per ten minutes.
- JT-QA-02 An on-device engine becomes the default for a language and phone class only if it meets the bar, from M2; otherwise onboarding says so and offers the best available option.
- JT-QA-03 Health shows the user's own counts of Inserted, Check it and Kept, so "it lands" is a number.

### 7.1 Capture (JT-CAP)

- JT-CAP-01 Nothing keeps the microphone open between dictations. The accessibility service promotes itself to a microphone foreground service for the length of a session; a separate short service serves the keyboard and in-app capture. A loaded model is not an open microphone: the starter model loads when a text box gains focus, and the default model with it in apps where you dictated recently, otherwise at the press. T12 decides whether this holds.
- JT-CAP-02 **Nothing you say after the Bead responds is lost.** The recorder starts when a touch is classified as a press (§6.3) and that audio is kept; audio is buffered while engines and connections come up; the listening cue fires on the first audio frame. If the start is slow (a headset connecting), the Bead says "Starting…", not "Listening". Engines that need leading silence are padded.
- JT-CAP-03 **Record-first journal.** Audio and session state are written to encrypted local storage as they are captured. A crash, kill or network loss costs at most the last second; the session reappears in History, recognised and tidied on the phone; nothing goes to a remote engine or language model until you tap. With "keep nothing" on, the journal still protects the session while it runs and until its result is dismissed or the next dictation starts, then it is deleted; words recovered after a kill are offered once first. The finished journal file becomes the History audio.
- JT-CAP-04 No fixed session length; stops and keeps when free storage runs low. Pause and resume.
- JT-CAP-05 Voice-activity detection trims, segments and ends hands-free sessions (auto-finish after a pause: off · 1–10 s, default 2 s where enabled) and is never used to discard audio in hold-to-talk: quiet and whispered speech must survive.
- JT-CAP-06 Microphone picker; the phone microphone by default even when a Bluetooth headset is connected; per-device opt-in; a hearing aid where Android lists it as an input. Connecting a device mid-sentence changes nothing. If the microphone in use disappears, recording moves to the phone's own, the pill says so, and nothing already said is lost.
- JT-CAP-07 Optional: *Quiet voice*, *Noisy place*, *Only my voice* (after a short enrolment; D14).
- JT-CAP-08 If the microphone cannot start, the reason is shown plainly with another way in.
- JT-CAP-09 **Cancel is reversible.** After Cancel the Bead shows "Cancelled · Recover" for as long as Undo would show; cancelled sessions stay in History for 24 hours by default ("keep nothing" deletes at once and says so). Cancelling a session longer than a minute asks for a confirming tap.
- JT-CAP-10 While I talk, other audio: keep playing · lower · pause, per Mode. The screen stays on while you dictate hands-free (can be switched off). Screen-reader speech is kept out of the recording by waiting for it, by cancelling its echo, or, on the phone's speaker, by pausing when focus moves to a control of the pill.

### 7.2 Engines (JT-ENG)

Engines are settings, not architecture.

| Tier | Speech | Clean-up | Leaves the phone | Cost to user |
|---|---|---|---|---|
| **On this phone** (default) | Bundled runtime; a small starter model ships with the app; better models download by language, memory and chip | Tidy (rules; no language model). Rewrite on the phone is an opt-in beta: English, phones that pass the self-test (about 8 GB of memory and up). | Nothing | Free |
| **Your keys** | Any supported provider or any OpenAI-compatible address, including your own server, with a guided one-minute key setup | Same | Audio or text goes straight from the phone to the provider you chose | The provider's price |
| **Phone's recogniser** | The speech service built into the phone, as a named engine | Tidy | Depends on the phone; the Receipt says "Handled by ‹name›" and what Just Talk itself kept. Offered where Just Talk can hand it its own recording (Android 13+, to be confirmed), so the journal still holds. Not offered in the offline edition or with "offline only" on, because another app does the work. | Free |
| **Hosted** (decision D4) | — | A text-only, no-retention relay for Rewrite, so audio still never leaves the phone | Text only | Prepaid, no account |

- JT-ENG-01 Engine abstraction with capability flags (live text, languages, vocabulary biasing, built-in clean-up, on-device).
- JT-ENG-02 A local engine always runs for live text and as the guaranteed fallback, where one covers the language; where none does, there is no live text. Remote failure degrades to local and says so; it never loses the dictation. "Failure" is a refused key, no connection within 3 s, or no answer within a limit you can set (default 15 s). **Rewrite has its own limit, 1.5 s on the phone and 3 s with your key, both adjustable: then the Tidy text goes in.** A Rewrite that arrives late waits in History and is never swapped in by itself. The self-test says if this phone usually misses the limit. For a language no on-device engine covers well, the guaranteed fallback is the kept audio with Try again; a below-bar model runs only if you allow it, and its text is marked.
- JT-ENG-03 Model manager: size and memory need before download; Wi-Fi by default; resumable; hash-pinned; from Google Play's asset delivery in the main edition, with a public mirror as second source; unload after idle; a self-test and speed test the user can run.
- JT-ENG-04 Engines run in a separate process so a model crash never takes the Bead down.
- JT-ENG-05 Model and prompt versions are pinned and listed in a changelog; the user can roll back. Quality never changes silently.
- JT-ENG-06 Keys live in the Android Keystore. Addresses must be https, except a server on your own local network, which is allowed with a warning (once the app targets Android 17, Android also asks for a local-network permission). Each engine's page states price, destination and the provider's own retention policy.
- JT-ENG-07 Remote connections open at the press so setup hides behind speech.
- JT-ENG-08 Per Mode: an ordered chain of up to three engines (the last is always local, where one covers the language) with a connection timeout; an engine per language; trim-silence and speed-up for key users.
- JT-ENG-09 *Bring a model file* (Advanced): labelled unverified, must pass the self-test, never chosen automatically.

The phone maker's or Google's built-in small language model is not part of the plan: it is reported to refuse work from a keyboard and is expected to refuse it from the Bead.

### 7.3 Text stages (JT-TXT)

Ordered; each stage is visible and can be switched off per Mode.

1. **Spoken commands** (rules, offline, per language): new line, new paragraph, spoken punctuation, "scratch that", "finish dictation" (ends the dictation; acts where an engine on the phone gives live text, shown or not), "send it" (opt-in per app; fires only from the user's own words in that dictation, never from model output or automation). User phrases map to actions. A command needs a pause on at least one side and never fires inside a sentence that needs the word ("trial period"); each language has its own exception list and tests.
2. **Dictionary and replacements** (§9).
3. **Formatter:** numbers, units, dates, currency, symbols, emoji by name; in the six languages of §9 (JT-LANG-02), with local variants (en-GB, en-US, de-CH…); identical regardless of engine.
4. **Snippets** (§9). Cues are matched against the words as heard, before replacements, so a word can be both a term and a cue; saving a clash warns you.
5. **Clean-up** at the Mode's level:

| Level | What it does | How |
|---|---|---|
| **Exact** | Every word as said. Numbers follow the habit of the language ("three coffees", "24 people") unless "numbers as digits" is on, here as in Tidy; Word for word leaves them as spoken. | Nothing. |
| **Tidy** (default) | Punctuation and capitals; removes fillers, stutters and repeated words; resolves self-corrections that carry a cue and swap like for like ("at two, no, at three"; "two coffees, actually make that three" becomes "three coffees"), never when the second part starts a clause of its own; turns "first… second…" into a list and long pauses into paragraphs. **It can delete, punctuate, break lines, format numbers, and put a corrected word in the place of the one it corrects. It cannot write a word you did not say.** | Rules, plus a small punctuation model where the recogniser does not punctuate. English first; each language says which rules it has. A *recipe* of switches per Mode (punctuation, capitals, fillers, self-corrections, lists and paragraphs, numbers as digits, final full stop, casual lower case). |
| **Rewrite** | Rewords for grammar and flow. | A language model: on the phone where it can run one (free), your key, or the hosted relay. Plain-language rule chips (Shorter · Clearer · Keep my tone · up to ten of your own) instead of a prompt. |
| **Custom** | Your instructions: tone, format, translation, a brief for an AI, anything. | A language model with your template (Advanced: placeholders, model settings, a test bench that runs a draft on any History item). A free switch, "Use the text before the cursor" (M2, off by default), lets the result fit what is already there. |

6. **Guard**, with a profile per Mode. *Faithful* (Tidy and Rewrite): model output is treated as untrusted; rejected if it answers instead of transcribing, drifts in length or word overlap, or drops or swaps a negation, number, name or pronoun; falls back to Tidy and marks the Receipt. *Transform* (Translate, Custom Modes that rewrite on purpose): no overlap test and no lower length limit; keeps answer detection, number and name checks, an output-language check and an upper length limit; never falls back silently. *Off*: Advanced only, marked on the Receipt.
7. **Joiner.** Spacing and capitals, first from where Just Talk's own last insertion ended, then from the text around the caret. A placeholder ("Message") is never treated as text.

**What Tidy does not promise.** Free-form changes of mind ("let's do Thursday, well, actually my sister is in town so the week after") need a language model. In the one published evaluation the research found, delete-only rules fixed about nine fillers in ten and lost no words, but resolved none of those. So the copy never says "fixes your corrections" about Tidy, and a dictation with an unresolved correction offers *Try another Mode › Clear*. A small tagging model (keep-or-drop labels only) is a spike that could raise Tidy later; nothing depends on it.

**When a language model runs at all.** Rewrite sends a take to the model only when it needs one; short or already clean takes pass through Tidy alone, which is faster and safer. Translate and Custom always use it. The Receipt says which happened.

- JT-TXT-01 The clean-up level belongs to the Mode. No update changes a Mode's level or which Mode is the default; a changed recipe is in the changelog. Changing it for one dictation is "Try another Mode", before or after speaking.
- JT-TXT-02 The original (the recogniser's text before any stage) is always kept. Undo › Original swaps it in. A diff shows exactly what changed.
- JT-TXT-03 Dictation never answers questions or follows instructions found in speech. Only Edit by voice and Ask do, from the selection menu or More.
- JT-TXT-04 Faithful Modes skip the language model for takes of seven words or fewer, unless you asked for the re-run; Transform and Custom Modes never skip, whatever checks they use.

### 7.4 Insertion (JT-INS)

A subsystem with a typed result for every attempt. Android's commit call returns nothing: an app can drop the text without any error. So Just Talk never infers success from having sent.

1. Just Talk keyboard: the standard input connection (true live text).
2. Bead, Android 13+: commit through the accessibility input connection — the channel keyboards use; no clipboard. The connection is fetched again for every write, so a stale one is never used. That alone does not cure the "works for the first message only" failure: there the connection is live, but the app has replaced its text box. After three such misses in a row † in an app, the next dictation there starts at paste, or shows the *will be kept* badge where paste is not allowed.
3. Paste through accessibility with a sensitive, self-clearing clip. **This replaces what you had copied**, cannot restore it on the Bead path, and is always announced.
4. Set-text, only into a text box proven to be empty.
5. **Kept:** the text stays with Insert here · Copy · Retry, and in History.

Key events are not a rung: no project the research read shows them working where a commit fails. They remain a compatibility-pack override.

- JT-INS-01 Three outcomes. **Inserted**: the app itself showed the change, through a text-changed event from the text box we wrote to, or a separate read of the screen that finds the new text. Reading back through the connection that did the writing is supporting evidence, never proof. A text-changed event counts only if the added-character count matches and the session is still bound to that box. The event can name its box, but asking is one more look at the app; the spike measures whether that is worth it. In the Just Talk keyboard, the editor's own report that the cursor moved by the expected length, with a matching read, counts as the app's signal. On the Bead path that report is a candidate the spike compares: if it is as reliable, Just Talk needs fewer accessibility events. **Check it**: text was sent and nothing confirms it (terminals, some web pages, self-drawn text boxes). **Kept**: nothing was sent, or the text box is proven unchanged. On the Bead path, a box its app has marked as sensitive to accessibility tools gets no write in banking, payment and password-manager apps, and elsewhere one write that ends *Check it*.
- JT-INS-09 **Never twice.** At most one unconfirmed write per dictation. Another rung is tried only after proof that the first did not arrive, or when you tap Insert again and a look does not find the text. The text appears as soon as the app draws it; the verdict follows, normally within 0.3 s and never later than 1 s, and the Bead never delays the text to wait for it. Very long text goes in as several writes in order; if one is not confirmed the rest is *Kept*, and the Bead says which part arrived.
- JT-INS-10 In terminals and other key-driven screens, line breaks are held back unless a rule allows them, because a line break can run a command.
- JT-INS-02 A dictation is bound to the text box that was focused when it started. A focus change never stops the listening (except into a password box or an app where a privacy rule hides the Bead, which pause it), and nothing is ever written somewhere else without asking "Insert here?".
- JT-INS-03 Never overwrites a draft: inserts at the caret or replaces the selection only.
- JT-INS-04 A per-app, per-kind-of-field profile is learned on the phone (which rung works and is confirmable) and a tested compatibility pack for the most-used apps ships with every release. The user can override.
- JT-INS-05 "Never touch my clipboard" removes rung 3.
- JT-INS-06 Undo of the last verified insertion, only if the text box is unchanged; otherwise it says why. For this it reads back the text Just Talk itself typed; Original, Try another Mode and a fix do the same, and where an editor ignores selection they remove and type again as Undo would.
- JT-INS-07 Live text in the Just Talk keyboard is native and on from M1a. On the Bead path live typing into the text box is emulated, optional and off by default.
- JT-INS-08 **Warn first.** Where the profile says text will be kept, the Bead shows the *will be kept* badge before you speak.

### 7.5 Fix it once (JT-FIX)

- JT-FIX-01 After a dictation, doubtful words are underlined on the Fix card, in Live text and in History. Doubt comes from disagreement between the live engine and the final engine, and from engine confidence where available. Comparing two engines needs a phone or chain that can run two; Engines says which applies.
- JT-FIX-02 Tap a word: hear that slice of audio; pick the other engine's version or a near dictionary match; or hold to say just that word again; or spell it.
- JT-FIX-03 The fix is applied in the field through the same verified insertion, and "always write it this way" saves it to the dictionary with a scope.

## 8. Modes and rules (JT-MODE)

A **Mode** bundles: name, glyph, engine chain, languages, clean-up level and recipe, instructions and writing samples, guard profile, what may be read (§9), dictionary and snippet sets, after-insert behaviour (trailing space, new line, press send, casual lower case, no final full stop), where the result goes (field · clipboard · Notes · share · automation) and other-audio behaviour.

Built-in Modes, none sharing a name with a level or the product, are read-only; "Duplicate to edit" makes your own copy, so an update can improve ours without touching yours:

- **Everyday** (Tidy; default)
- **Word for word** (Exact; the whole Formatter off, spoken punctuation still works)
- **Clear** (Rewrite)
- **Message** (Tidy, no final full stop)
- **Email**
- **Note** (lists and paragraphs)
- **Translate** (speak one language, write another)
- **Technical** (keeps code terms, file names and commands; "index dot ts" → `index.ts`)
- **Brief an AI** (turns rambling into a structured request)

A table in [`product/modes-and-customization.md`](product/modes-and-customization.md) says what each does with and without a language model; Message, Email, Note and Technical work from deterministic behaviour alone.

An **App Rule** is a match plus a default Mode plus optional overrides of any Mode or Bead setting. Matches: app · kind of app (from a bundled list updated with releases; games from the platform category) · kind of field · website inside browsers you choose (opt-in, Advanced, logged) · connected audio device · display or posture. The most specific match wins, setting by setting, and the rule list shows it. Every app has one page that holds everything for it, including "Do not keep History here". Notification replies are a place of their own. **Shipped Mode rules by kind of app are offered, not switched on:** once, after your first dictation in such an app, "Use Message in messaging apps?". Rules always explain themselves.

- JT-MODE-01 Unlimited user Modes, editable on the phone.
- JT-MODE-02 Modes switch by rule and by hand. A manual choice lasts, for the app you are in: This once · Until I leave · Always.
- JT-MODE-03 **Try another Mode** re-runs any dictation in another Mode or language, now or from History, without re-speaking.
- JT-MODE-04 Modes, rules, words, skins and bindings export and import as files under the sharing contract (§11.4).
- JT-MODE-05 Defaults work with no setup. Nothing requires customisation.
- JT-MODE-06 Field Rules (§6.4).
- JT-MODE-07 **How settings resolve:** this dictation → App Rule → Mode → global. Permission-like settings (reading context, pressing send, remote engines, the clipboard rung) need every level to allow. Each Receipt can show "why these settings".
- JT-MODE-08 **Rules that write themselves.** Just Talk counts a few of your own repeated actions on the phone (chose Original, removed the final full stop, switched Mode or language, dragged the Bead from the same spot, hid it for a while in the same app). After three repeats in one app it offers one line, in place of the usual caption under Undo so there is still only one passing element: "Use Word for word in this app?" — Yes · Not now · Never ask (about this app and this change). No answer means Not now. Offers from dragging show beside the Bead ("Keep the Bead here in this app?"); offers from hiding are on the Hide sheet ("Always hide here?"). Hiding "in this app" by hand lasts until you bring the Bead back there; an accepted offer writes an App Rule. Accepted rules are marked *learned*, show their reason and can be undone. Counters only; no content is stored. Noticing a removed full stop needs the Learning window (§9), so it counts only when that is on.

### Edit by voice and Ask (JT-EDIT)

- JT-EDIT-01 Select text (or use the last dictation), choose Edit, say the change. A diff card shows before and after with Apply · Try again · Cancel. Undo restores.
- JT-EDIT-02 Reached from More on the Bead and from the system selection menu.
- JT-EDIT-03 **Ask:** speak a question; the answer appears in a card with Insert · Copy · Dismiss, and can hand off to the phone's search app. Never inserts by itself.
- JT-EDIT-04 Both need a language model; if none is set up, Just Talk says so and offers the choices. Choosing Edit, Ask or Apply a Mode on a selection is consent to send that selection, unless a rule or "offline only" forbids it; the card names the destination before each engine's first use.
- JT-EDIT-05 **Apply a Mode to the selection** with one tap and no speech, with the same diff card.
- JT-EDIT-06 **Make it stick:** after an edit, "Always do this" shows and then saves a dictionary rule or a Mode instruction.

## 9. Words, languages, context, history

**Dictionary (JT-DICT).** No ceiling on entries; the number each engine can be biased with is shown, and pinned terms win. JT-DICT-01 kinds: *term*, *replacement* (heard → written), *pattern* (a safe regular expression with a test box), *instruction* (a sentence for the language model only, labelled as having no effect in Exact or Tidy). JT-DICT-02 three layers: recogniser biasing, deterministic replacement, clean-up hints. JT-DICT-03 learning from corrections is an explicit opt-in asked once; Just Talk then watches the field for a short, indicated window after insertion and **proposes** a word in History behind a dot on the Bead. It never adds silently. JT-DICT-04 import (one term per line, two-column CSV, or the word lists other dictation apps and keyboards export, each format once checked) and export; scopes global, per Mode, per app. JT-DICT-05 **Teach from text:** share text, a plain-text or Markdown file, a chat export or a contact card to Just Talk and choose "Learn words from this" (Word and PDF files once a reader for them has passed the licence check); it lists unusual names and terms on the phone and you tick the ones to keep. Nothing is uploaded and no contacts permission is needed.

**Snippets (JT-SNIP).** Say a cue as the whole take, or set off by pauses, and get the expansion: variables (date, time, cursor position, a prompt for input; clipboard in the keyboard and the app only), rich text where the field accepts it, scopes, import and export.

**Languages (JT-LANG).** JT-LANG-01 a "My languages" list of any length; up to three active for detection at a time; the Mode chip shows and switches them. JT-LANG-02 a published table per language: which engine tier meets the quality bar on the phone and which needs a remote engine; which text stages (commands, Tidy, Formatter, Rewrite) are available, which languages can be detected, and how often a pair is mixed up. Where a language has no word lists the Guard checks length, numbers, names and script only, and the table says so. **With commands, Tidy and Formatter: English from M1a; German, Spanish, French, Brazilian Portuguese and Hindi with M2.** Recognising Hindi, mixed Hindi and English, or Cantonese needs your key or the phone's recogniser until an engine on the phone meets the bar. Any other language whose engine has passed the benchmark works in Exact (from M1a where it has), and in Rewrite with your key. Outside Translate, the result is in the language you spoke. JT-LANG-03 output variant and script per language (for example Hindi in Devanagari or Latin letters, or Chinese in Simplified or Traditional characters). JT-LANG-04 mixed-language pairs are offered with the engine that handles them and labelled "needs engine X"; where no on-device engine can, that is stated. JT-LANG-05 Translate Mode; it needs a key until the on-device translation spike (M3) says otherwise. JT-LANG-06 the app itself speaks English first, then German, Spanish, French and Brazilian Portuguese with M2; every text is translatable from the first build.

**What may be read (JT-CTX).** Four named classes, used in the Receipt, the Access log and the disclosure:

| Class | What | Default |
|---|---|---|
| **Placement** | Which app is in front, and a text box's position and kind. Android can hand over the box's text along with these; Just Talk drops it unread. | On whenever the Bead is on. |
| **Landing check** | Up to 40 characters each side of the caret, for spacing, capitals, confirming that text arrived and proving a text box unchanged before Undo and before saying *Kept*. Undo, Original, Try another Mode and a fix also read back the text Just Talk itself typed. A look at the whole text box happens once for a write if the app sends no sign that text arrived, before and after filling an empty box in one step, and once for Insert again: Android hands over all of its text, and everything but those characters is dropped at once. If your dictation replaces selected text, that selection is held as long as Undo is offered (until the next dictation has an outcome), so Undo can put it back. All on the phone. | On. Can be turned off: spacing is then not adjusted and more dictations end *Check it*. |
| **Context** | Text or visible names near the text box, used to spell and to choose a Mode; the text before the cursor, for a Custom Mode where you switch that on; telling a language model the kind of app; a selection you hand to Edit by voice; the clipboard, when a snippet of yours asks for it; a web page's address, if you use rules for websites. | *Names on this phone*: one switch, offered once at first run (from M2). *Shared with a remote engine*: off until enabled per app; the Receipt lists exactly what was sent. |
| **Learning window** | The same text box, for up to 30 seconds after an insertion, to notice a word you corrected. | Off. Opt-in (JT-DICT-03), with a mark on the Bead while it is open. |

No screenshots, ever.

**History (JT-HIST).** Every dictation: audio, original, result, Mode, engines, app, outcome, Receipt. Search, play, edit, Insert, Copy, Try another Mode, Share, Save to Notes, Report a problem, Delete (one, by date, by app or many; deleted items wait 24 hours in Recently deleted, or go at once with "Delete now" or "Free up space", which say so first; "keep nothing" and "Delete everything" skip the wait; notes work the same way). One item, or all of History, goes in at most three taps. Every row has Copy. A *Problem* row has Try again while its audio is kept (M1a): it works as after "No words found" (JT-BEAD-01), and the result goes to History and is not inserted by itself. An optional lock on History, Notes, the Access log and Stats by app (M2) never blocks a dictation, and switching it off asks for the same check; Insert last and Copy last keep working for the latest one. Retention is yours (defaults: audio 7 days, text until deleted, with a storage budget; "keep nothing" exists). History survives crashes, kills and updates; a new phone if backup is on.

**Notes (JT-NOTE).** JT-NOTE-01 a Notes card opens over the current app from the Bead; Kept text can be sent there. JT-NOTE-02 list by date, search, pin, edit, version history, simple formatting, share and export. JT-NOTE-03 apply a Mode or Edit by voice to a note. Notes are kept until deleted. JT-NOTE-04 long capture with the screen off (M3; D16).

**Stats (JT-STAT).** On the phone, on from the start and easy to switch off and wipe, never uploaded: words, speed, time saved, by app and by Mode, and how often you used Undo or Original per engine. Apps kept out of History, and everything while "keep nothing" is on, count as "Other", with no app name. An optional streak calendar and a share card you send yourself. No leaderboards.

**Backup and moving phones (JT-SYNC).** JT-SYNC-01 settings, words, Modes, rules and skins ride Android's own backup and phone-to-phone transfer, with an opt-out; History text and audio, and Notes, are opt-in. "Offline only" does not stop Android's own backup; it says so and offers that switch. In the offline edition backup starts off. JT-SYNC-02 one-file export and import of everything you made, with History and audio as separate choices, encrypted with a passphrase if you want; provider keys and the Access log are never in it. JT-SYNC-04 the same file on a schedule, to a folder you pick. JT-SYNC-03 live sync between your devices through your own storage (later); words, snippets, Modes and App Rules sync free.

## 10. Trust

### 10.1 Privacy (JT-PRIV) — [`architecture/data-privacy-security.md`](architecture/data-privacy-security.md)

- JT-PRIV-01 No account for on-device or your-own-key use.
- JT-PRIV-02 On-device by default. An "offline only" switch. A separate **offline edition** with no internet permission (D9).
- JT-PRIV-03 **Receipt** for every dictation: engines, where audio and text went, what was read and in which class, retention, why these settings; "show exactly what was sent".
- JT-PRIV-04 **Access log:** every read of a text box, with app, class and reason, written from the first Bead (M1b; search and its own export in M2) and kept 30 days unless you change it. It holds no words, so "keep nothing" does not stop it. It is never part of a backup, a full export or a pack. Time during which an always-listening feature is armed is logged too.
- JT-PRIV-05 No analytics by default. Diagnostics are only the bundle you send yourself; nothing uploads by itself, and it contains none of your words unless you add one dictation by hand.
- JT-PRIV-06 Encrypted local storage; retention you set; export and delete everything.
- JT-PRIV-07 Just Talk never trains on your data and has no setting for it. Providers you choose are shown with their own policy.
- JT-PRIV-08 Pause, in Privacy and on the tile's panel: one tap stops the service observing anything until resumed; while paused, a tap on the tile resumes and records nothing (it drops every event, and closes the input channel where the phone allows that without reconnecting, and drops its calls unread where not). Banks still see the service as on, so Pause links to Bank mode. Outside text boxes the service is dormant; both are testable requirements.
- JT-PRIV-09 Plain disclosure before each grant, stating what is and is not read.
- JT-PRIV-10 The service subscribes to the fewest event types that work: focus, clicks, window changes and text-changed events. Android reports every text change, your own typing included; Just Talk ignores them, except for up to a second after it types something in: then it notes the time, window and count of added characters, to confirm the insertion. It never subscribes to "window content changed", which is reported to slow typing. It never asks for the accessibility button or for view ids. The key capability is declared but off until you turn it on.
- JT-PRIV-11 **Everything that can leave the phone** is one published table: model downloads, your-key calls, the hosted relay, Play billing, system backup, the phone's recogniser, diagnostics you send, shared packs, output targets and webhooks, hooks and apps you gave an automation grant, your own exports, Google Play's own install and crash statistics, and the Words sent as spelling hints (pinned and recently used ones to a remote recogniser, only those that match or nearly match the take to a language model) — each with its destination and, where there is one, its control. The full table is in the privacy specification. Fonts and assets are bundled, never fetched.
- JT-PRIV-12 **Every use of the accessibility API** is one published table (what is read, which events, default) that feeds the in-app disclosure, the store listing and the Play declaration.

### 10.2 Reliability (JT-REL) — [`architecture/reliability-health.md`](architecture/reliability-health.md)

- JT-REL-01 **Health:** live checks (accessibility access on and connected, microphone, notifications, battery restrictions, Advanced Protection, work profile, last recorded stop) with guided steps and a direct link where the phone offers one; a self-test that proves microphone → engine → insertion; the user's own outcome counts.
- JT-REL-02 Plain cause where Android recorded one: "Just Talk was stopped on Tuesday at 14:02 and its accessibility access was switched off." with a button that opens the right screen. Where Android recorded no cause it says so. Nothing ever advises reinstalling.
- JT-REL-03 No permanent foreground service or notification just to stay alive.
- JT-REL-04 **Bead is off** is shown by everything that can still run: always the first screen of the app (unless you said you do not need the Bead); the tile's subtitle ("Off, tap to fix") and a banner in the Just Talk keyboard where Android still runs them after a stop (a spike; Android 15+ disables widgets after a force stop).
- JT-REL-05 Journaled sessions survive process death.
- JT-REL-06 Advanced Protection and work-profile users are guided to the Just Talk keyboard, and told why.
- JT-REL-07 When the service is unbound or destroyed while the app is still alive (a user toggle, a phone maker's revocation), it posts "Just Talk was switched off" at once with a link to the fix. If the accessibility shortcut is set up, the notice is silent and neutral ("Just Talk is off. Hold both volume keys to turn it back on.", naming the shortcut you set up), because a deliberate press cannot be told from a revocation.
- JT-REL-08 **Prevention:** after the first successful dictation, a card for this phone's maker (unrestricted battery, never-sleeping apps, autostart, lock in Recents) for Samsung, Xiaomi, Oppo and OnePlus, for vivo and Honor once tested on one, and Android's own battery step for any other. Each step is Detected, "You marked this done", To do, or "Check again after the update".
- JT-REL-09 Bank mode (§6.4).
- JT-REL-10 The Bead returns after a reboot, after an app update and, where the phone does not treat it as a force stop, after a swipe from Recents. After a crash within two minutes † of starting, or after three crashes in ten minutes, it returns with the default look and position until you ask for yours (safe start).
- JT-REL-11 **Idle budget:** T12 is a release gate, and Health shows what Just Talk used today: microphone minutes, minutes a model was loaded and processor time. Android gives an app no figure for its own battery share, so none is shown.

### 10.3 Accessibility (JT-ACC) — [`ux/accessibility.md`](ux/accessibility.md)

A 48 dp touch target at every visual size. 3:1 edge contrast at every opacity through a permanent two-tone edge (one light, one dark), because the Bead cannot see what is behind it. The Bead is one focusable, clickable node labelled "Just Talk, dictate" with its state; activating it starts and stops; actions: Cancel, Keep listening, Undo last, Insert last, Hide, Move, Switch Mode, More, and from M2 Start the next one. No control exists only for a limited time (one exception: Undo on the Just Talk keyboard ends when it hands back, unless "Stay" is on). No gesture is motion-only. Works with TalkBack, Switch Access and Voice Access; started without touch by activating the Bead from any of those three ("tap Just Talk" in Voice Access) or with one key or switch on an external keyboard, and finished by "finish dictation" (a phrase you can change per language, which needs live text on the phone, so not in Hindi yet; "stop listening" is not offered, because it is Voice Access's own command), by auto-finish after a pause, or by the same key (all M1b). Android's accessibility shortcut is reserved for turning Just Talk on and off (§6.4). An **Accessible** set-up (tap only, labels on, larger Bead at full opacity with a stronger outline, a More button beside it, larger Live text, a longer wait before "Still there?", more drift allowed in a press, no slides, sounds on, "Stay" on the Just Talk keyboard) is offered from M1b when an assistive service is detected; the other presets come with M2. A reset that needs no Bead: the tile's panel (hold the tile), an app shortcut, Health.

### 10.4 Quiet by default (JT-QUIET)

At most one passing element after a dictation. The Undo strip is small: Undo acts at once, More opens the rest. Word proposals and changed-meaning notes collect in History behind a dot, never a pop-up, with a daily cap. The review step before inserting is off by default and switches on by itself only where a Mode or rule presses send; there a visible countdown may finish it (never in the Accessible set-up or while an assistive service runs), elsewhere it waits for Insert. (The preview keeps it on until confirmation and Undo work.) The recording notification is silent and minimal. No rating prompt as a notification, and at most one in-app ask, ever, shown the same way whatever you answer. No upgrade prompt during dictation. Health explains Google Play's periodic accessibility reminder before it first appears.

### 10.5 Support and billing (JT-SUP)

Bought, restored and refunded through Google Play, with the terms stated in the app; purchases are checked only on the Pro page, after buying, on Restore, and when the app opens while a purchase is unfinished. "Report a problem" builds a diagnostics bundle with none of your words and shows it to you before sharing; you can add one dictation or a picture by hand. An automated reply says that it is one and how to reach a person. A public issue tracker, changelog, known-issues list and **compatibility page** (apps and banks tested, with date and result; "This app refused" reports feed it; M1b), linked from Health. An **official page** lists the genuine links, package id and signing fingerprint, repeated in the app and the listing, so a fake can be spotted. A published reply target (proposed: a person within three working days). Error messages name the responsible party: the phone, the app you were typing in, your provider or key, Google Play, or Just Talk.

### 10.6 Work and teams (JT-TEAM)

Inside a work profile only the Just Talk keyboard works; Android allows neither the Bead nor the tile there, so both need Just Talk in the personal profile. Health detects which case applies. *Team packs*: a pack signed with its publisher's key (accepted once by name and fingerprint; a changed key is refused, and the publisher can export the key behind a passphrase to change phones), as a file or fetched from an https address the member entered (words, Modes, rules); updates show a diff before applying; personal entries win. Managed configuration keys (on-device only, allowed engines, context off, retention, clipboard rung off, automation off (output targets and the config folder too, but not the share sheet), Notes off (list and card hidden, existing notes can still be exported, a Mode that sends to Notes ends *Kept*), pinned packs). Not kept: single sign-on, directory provisioning, audit logs, hosted admin dashboards (D7).

## 11. Customisation

Three depths keep defaults simple: **Presets** (whole-experience packs with live preview: Simple · Standard · Quiet · Readouts · High-visibility · Left-handed · Accessible) → the **Bead** sections (Look · Feel · Behaviour · Gestures) and per-surface settings (keyboard, tile, widget, notification) → **Advanced** (skin editor, template editor, packs, hooks, config folder).

### 11.1 Contracts that keep "maximum" safe

- **Settings registry (JT-STU-11).** Every setting is declared once: id, type, range, default, depth, allowed scopes (global · Mode · App Rule · this dictation), whether it is a *red switch*, whether it exports. Screens, search, "changed from default", reset, export files and the automation "set" action are generated from it. It ships in M1a.
- **Red switches** never change through a preset, or through an import unless you tick them yourself, and always confirm when switched on (retention confirms both ways): press send and "send it", remote engines, reading context, the clipboard rung, key filtering, live typing, guard profile, a rule that hides the Bead or shows it where one hides it, retention.
- **Restore points (JT-STU-10).** One is taken before any preset, import or reset; "Undo last change" and the last ten states are kept.
- **Limits and ranges** are published, e.g. Bead size 28–96 dp (target always ≥ 48 dp); idle opacity 20–100%; hide length 1 min–24 h; hold threshold 150–1,000 ms; auto-finish 1–10 s; Modes unlimited (chip shows up to five pinned); snippet 20,000 characters; template 8,000 characters; three engines in a chain; three automation steps after a dictation. Resting defaults: Bead 56 dp, idle opacity 100%, 1.36 times larger while you hold. The full table is in [`product/modes-and-customization.md`](product/modes-and-customization.md). Published limits only go up.

### 11.2 Bindings (JT-STU-04)

One table: trigger → action (+ argument), global or per App Rule. *Triggers* (closed list): Bead tap, hold, double-tap, hold-then-release on a target, flicks; pill buttons; tile; widget buttons; notification actions; app shortcuts; external-keyboard key or chord; wired headset button; volume-key hold (experimental); Bluetooth headset, mouse and stylus buttons (experimental); shake while hidden (opt-in, only on phones with the sensor); Just Talk keyboard keys; a spoken phrase (only while you are dictating, only from your own words); automation intent. Android's accessibility shortcut is not in the list: it turns Just Talk on and off (D20). *Actions* (closed, versioned): start, stop, cancel, keep listening, pause, start in Mode ‹x›, set language, try another Mode, insert last, undo last, copy last, Edit by voice, Ask, open Notes, open History, hide, show, bank mode, switch keyboard, press send, toggle Live text, open Health, none. Timing settings have ranges. Not rebindable: drag to move, Cancel and Done on the pill, the reset. A validator refuses a set with no way to start and warns on clashes.

### 11.3 Skins (JT-STU-01)

A skin is one text file: colour roles (surface, glyph, outline, microphone-open, working) for light and dark or "from wallpaper"; one silhouette per look from the built-in shape library; meter style (edge, ring, segments, label); glyph set; sizes and opacities; motion amount; pill order; Live text style; optional sound and haptic sets. Not skinnable: the five looks, the presence of Cancel and Done, the 48 dp target, and when the microphone hue turns on and off. **Each skin has exactly one microphone-open colour, the same in light and dark, used for nothing else in that skin.** The validator refuses a skin whose microphone-open colour is too close to any other fill, whose edge contrast is under 3:1, whose looks share a silhouette, or whose reduced-motion rendering loses the listening cue. Built in: **Beacon** (default), **Tally Light** (studio-instrument look with readouts), **Blend** (takes wallpaper colour and stays quiet). All three pass the same validator.

### 11.4 Sharing contract (JT-STU-09)

An *item* is one Mode, rule, skin, bindings set, snippet set, word list, template or set of plain settings, as one text file with `schema` and `kind`; a *pack* is a zip of items plus a manifest; presets are built-in packs. Never in an item or pack: keys, History, audio, the Access log. (Your own full export is JT-SYNC-02.) Items name engines by role ("my speech engine"), never by address; a pack cannot add an endpoint. Every import opens a review sheet: a checklist in which ordinary items arrive ticked and anything on the red list (every red switch of §11.1, a network address or automation, or an entry that replaces a common word, a number or a negation or inserts a web address, an account number or the clipboard) arrives **unticked** with a plain sentence saying what it wants; clash choices (keep mine · take theirs · keep both); and a restore point. Transports: file always; a link or QR code only with the data inside it (no server); a team pack's address (§10.6) is the one exception. A public pack library is decision D8.

### 11.5 Automation (JT-AUTO) — [`architecture/automation-api.md`](architecture/automation-api.md)

A closed, published API. Actions: start (Mode, language, target, hands-free), stop, cancel, toggle, pause, resume, set Mode, set language, show, hide, try last in another Mode or language, clean this text, transcribe this file, set a setting (red switches still ask you). Events: started, finished, inserted, kept, failed, health changed. Three separate grants per calling app, given only on a screen that app or you opened, listed in Settings and written to the Access log: **Control** (no text; it can resume only a pause it made, and choosing a Mode with a remote engine or a webhook asks you first), **Read text** (only of dictations that app started, and only if it holds the microphone permission itself), **Change settings**. An optional *transform hook* (Advanced) sends text to a chosen task or app before inserting, with a timeout; on timeout the text is used as it was. The Receipt says a hook ran; the Guard does not check its answer, so it has its own consent. Press send is refused in a dictation another app started or stopped, and after a hook changed the text. Automation can start and stop capture; it cannot act inside other apps. Output targets per Mode: the share sheet (free), or by itself to a named app, a file or a webhook (https only; absent from the offline edition; shown on the Receipt; never switched on by an import). Neither a hook nor a target gets text from an app kept out of History or from a box that asks keyboards not to learn. A *config folder* mirrors settings as files into a folder you pick; the database stays the source of truth.

## 12. Look

Full detail: [`design/design-language.md`](design/design-language.md). Screens: [`design/screens/`](design/screens/), explained in [Screens](ux/screens.md).

- **Default skin: Beacon.** Ink `#101728` and Porcelain `#F7F7F5`. One hue, Beacon `#FF5A1F`, means "microphone open" and appears nowhere else — not on buttons, links, marketing or the app icon's resting state. A truthful picture of a listening Bead may show it. The Bead is otherwise Ink and Porcelain; Done and problems are neutral on the Bead. In the app, Mint marks a passed check and Raspberry a failed one or a destructive action, always with a word.
- **Type:** Bricolage Grotesque (display), Instrument Sans (interface), Atkinson Hyperlegible Next (your words, always and only), Geist Mono (timers, Receipts). All open-licensed and bundled.
- **Shape and motion:** Material 3 Expressive — shape morphing between the five silhouettes, springs for position and shape, plain fades for colour. Reduced motion keeps every cue.
- **Voice:** plain and candid. Say what the microphone is doing, where audio went and what failed. No hype.

## 13. Architecture in brief

Kotlin, Jetpack Compose with Material 3 Expressive, multi-module Gradle. One accessibility service hosts focus tracking, the overlay, the inserter and the health monitor, and promotes itself to a microphone foreground service during a session. A separate engine process hosts on-device models (sherpa-onnx, built speech-only) and remote clients. Room with encryption for History and settings, which is the source of truth; DataStore for operational facts only; Keystore for keys. Details and decisions: [`architecture/`](architecture/overview.md), [`architecture/adr/`](architecture/adr/).

| Android | What works |
|---|---|
| **13 and later** | Everything, including the Bead. |
| **10–12** | Just Talk keyboard, Notes, tile, share target, selection action. No Bead: the clean insertion channel does not exist there, and the alternatives are the mechanisms behind the largest complaint. A Bead-as-trigger that hands to the keyboard on Android 11–12 is a spike, not a promise. |

Google Play is the primary channel. Target Android version: 36 for M1a, then 37 once the microphone and large-screen spikes pass and the local-network permission is handled; never below 30, or the accessibility shortcut stops switching Just Talk back on. A microphone is the only hardware the app requires. Support for tablets, foldables, ChromeOS or DeX is claimed only after speak, land and undo pass there. If a phone refuses to start the microphone from the Bead, the Bead opens a small capture screen, or starts through a transparent one where the spike clears that, straight away and the first time too (focus leaves the text box, so the dictation may end in "Insert here?"), and Health names the phone. The application id and code namespace avoid the product name until it is cleared (D0); the preview's id does not yet, and changing it is the first step of the build path.

## 14. Independent-design rules

- No Wispr Flow code, prompts, assets, credentials or private interfaces. Research used public information and open-source projects under their licences. Third-party write-ups about how other products work inside exist; they are not a reference for Just Talk's protocol, data model or prompts.
- Prompts are written from scratch. Nothing is reused from the copyleft-licensed prompts described in the research.
- None of Wispr's names (Flow, Flow Bar, Flow Bubble, Hub, Canto, Styles, Command Mode, Scratchpad, Polish, Prompt Engineer, Insights) and none of its look: no lemon-cream paper, no serif display, no lilac or forest teal, no equaliser-bars mark, no dark pill with white waveform bars. The app's navigation does not mirror its tabs.
- Store title, description and keywords never use another product's name. Comparisons appear only in long-form pages with verified facts. A claim in the listing needs a passing test behind it and states its limit in the same sentence.
- **Licence register** ([`architecture/licence-register.md`](architecture/licence-register.md)): one row per shipped or downloadable component with exact file, licence, proof and duty (for example Parakeet: credit, licence link and a note saying who converted and quantised the file, on the model's page). Not verified at source means not shippable; for a model, the proof is the publisher's own model card at a fixed revision, archived, or, where there is none, the publisher's documentation beside the file. The default engine is provisional until that is done. Components under GPL, AGPL or LGPL stay out until D1 is decided. MPL-2.0 is allowed for unmodified files compiled into a library, with its notice and a link to that exact source. Google's client libraries are a short, named exception list for the main and offline editions; opened source (D1) must also build without them. Source-available and non-commercial components are excluded. An offline "Licences and credits" screen is generated from the register.

## 15. Packaging

| | Free | Pro (one purchase) |
|---|---|---|
| Dictation on this phone | Unlimited, every surface that starts and lands a dictation | — |
| Clean-up | Exact, Tidy, and Rewrite or Custom on the phone or with your key; Edit by voice and Ask; engine chains; bring a model file | Hosted relay credit is separate (D4) |
| Modes, App Rules, Field Rules, learned rules | Unlimited | — |
| Words, snippets, teach from text, fix it once | Unlimited | — |
| History, Receipts, Access log, Health, basic Stats | Yes | Trends and CSV export |
| Bead presets, Look, Feel, Behaviour, Gestures, three skins | Yes | Skin editor |
| Import or subscribe to a shared pack; obey managed configuration; export and import your own data; Android backup; live sync of words, snippets, Modes and App Rules | Yes | Authoring packs; scheduled backup; live sync of the rest |
| Automation | Control grant (start, stop, cancel, toggle, pause, resume, show, hide, set Mode or language); the share sheet as a destination | Read-text and change-settings grants, hooks, multi-step actions, sending by itself to an app, file or address, config folder |
| Advanced | Everything not listed on the right | Template editor with placeholders, model settings and test bench |
| Files | Transcribe shared audio up to 15 minutes; long Notes capture | Longer files; subtitles export |

Rules: nothing that was free in Wispr Flow on Android at the research date (2026-12-23) is Pro here. Assistive features (hands-free start and stop, hardware and switch triggers, the automation needed by assistive technology) are free for everyone. The rest of Pro unlocks with one switch, "I rely on voice input", with no proof asked and no record kept, not even in a backup (D12). One-time stays one-time: a buyer keeps everything they bought, and a later major version may sell new tools, never the old ones again. A Pro feature is labelled Pro from the first build it appears in, and a Pro tool opens on a sample before you buy; an item with nothing to show opens the Pro page. There is no timed trial. Signing a team pack is part of pack authoring, with no recurring charge. Price hypothesis and economics: [`product/pricing-and-packaging.md`](product/pricing-and-packaging.md).

## 16. What ships when

| Milestone | Theme | Contents |
|---|---|---|
| **Spikes** | Prove the risky parts first | *Play pre-flight*: read the current policies in full and take a skeleton (service, Bead, microphone service, disclosure) through closed testing with the accessibility and foreground-service declarations; a billing pre-flight. Commit and confirmation matrix across the top 50 apps, including terminals, web text boxes and notification replies. **Bank matrix**: service on, off, and off after a restart, and keyboard selected or not, against the main banking and payment apps of each launch market. Microphone start from the Bead on Android 13–17 and Samsung, Xiaomi, Oppo, Pixel. Force-stop, revocation and accessibility-shortcut behaviour per maker. On-device benchmark (speed, accuracy, memory, battery) and the quality bar. Tidy rules on the clip set, and whether a tagging model adds enough. Vocabulary biasing on the default model. TalkBack, Switch Access and Voice Access on the overlay. Keyboard hand-off matrix. The phone's recogniser fed with our own recording. How often a doubtful-word mark is right. Idle cost: typing delay and battery with the service on and unused, and with shake on. The Bead keeping clear of caret, send button, back gesture and Android's floating accessibility button across the 50 apps. Whether a text box takes the focus back after a start from the tile. How one-time-code boxes can be recognised. What a screen share shows, and whether the same display can be recognised again. Holding the tile to open its panel. Whether the open sound or a haptic is heard in the recording. Large screens and target version 37. Name and icon search, publisher identity and licence sign-off. |
| **M1a — closed test** (30 to 50 people, four weeks) | The core without accessibility | Just Talk keyboard with live text and Undo, in-app dictation and practice box, capture and journal, one engine plus the starter model (small phones stay on the starter), English Exact and Tidy with spoken commands and number formatting, basic History, language choice, basic words, the phone's microphone as default, the screen kept on during a hands-free dictation, the "what can leave the phone" table, settings registry with restore points, Theme, delete everything, "Report a problem", privacy policy, licences screen, billing boundary. |
| **M1b — beta** | It lands | Bead (three gestures, five looks, strips and cards), insertion ladder with three outcomes, Undo, Health, prevention cards and "Bead is off" paths, **Bank mode**, tile, notification actions, three app shortcuts, up to three hardware keys (they move to M2 if a phone maker's consent screen describes them in alarming words), the "Presenting" rule, the Accessible set-up, first run, Receipt, the Access log as a plain list, the shipped kinds-of-text-box defaults, screen-reader speech kept out of the recording, a lost microphone handled, Beacon skin, size, side, opacity and hide length, "When idle", banking and password apps hidden, the keyboard tried in a work profile, the official page, public tracker, changelog and compatibility page. Built alongside M1a, but not released until the Play pre-flight passes, and opened to everyone only when the name is cleared. |
| **M2 — public launch** | It bends, and it hears you right | Modes, App and Field Rules, learned rules, your-key engines with guided setup, the phone's recogniser as an engine if its spike passes, Rewrite and Custom, the on-device Rewrite beta, the optional review step, press send and "send it", "How tidy?", fix it once, teach from text with its share entry, Edit by voice and Ask with the text-selection action, full words and snippets, Live text and live typing, my languages, output variants, mixed pairs and the languages table (six languages with commands and Tidy, §9), microphone and other-audio choices, Access log search and export, the History lock, four more interface languages, gestures with shake to bring back, presets, Tally Light and Blend, Notes card, file sharing and backup, "offline only", Context, model rollback, free placement, corner dock and per-app position, basic Stats. |
| **M3 — everywhere** | Reach | Widget, shortcuts, remaining hardware triggers, audio through the share target, system recogniser, automation (after its spike), on-device translation if its spike passes, live update, tablets and foldables, ChromeOS and DeX if they pass, long Notes capture, team packs and managed configuration, offline edition, Quiet voice and Noisy place, bring a model file; the purchase flow with "I rely on voice input", and the Pro tools (skin editor, template editor, pack authoring, scheduled backup, Stats trends and CSV export, longer audio files and subtitles) as each is ready. |
| **Later** | Depth | Only my voice, live sync, pack library, Wear OS, hosted relay if chosen, Voice start, meeting-length sessions with speaker labels, assistant role. Each needs an owner decision after the M2 scorecard. |

Each milestone's exit measures are the tests in §2.1 marked for it or for an earlier one, with numbers set by the spikes. Scope discipline: the core loop (speak → lands → trusted) is finished and measured before side features start.

## 17. Decisions for the owner

Needed now: D0, D11 and D23. The others are settled at the milestone they name; the [roadmap](product/roadmap.md) says which test or milestone informs each.

| # | Decision | Recommendation |
|---|---|---|
| D0 | **Name and application id.** "Just Talk" is a working name and has not been cleared for use. The preview's application id contains it. | Change the id now: later it makes a different app, and testers lose their data. Get a clearance search before any logo, listing or domain work. Options: keep with a written opinion; pair an invented, registrable word with "just talk" as the tagline; rename. Keep the name out of package ids until cleared. |
| D1 | Open-source the client? | Open the whole client or none: partial opening proves little. Recommended: whole client, reproducible builds, Pro enforced only in store builds. |
| D2 | What Pro sells, and the price | As §15. Hypothesis: one purchase in the mid-teens to mid-twenties (USD), regional pricing, covers every 1.x release. |
| D3 | Declare the service as an accessibility tool on Google Play? | Build to the stricter disclosure route regardless. Pursue tool status only if the product is honestly positioned and tested as assistive voice input. On current evidence it does not help with banking apps. |
| D4 | Hosted clean-up | Decide after the Tidy spike. If Tidy plus on-device Rewrite meets the bar on mid-range phones, stay server-free. If not, add a text-only, no-retention relay for Rewrite after the M2 scorecard, prepaid through Google Play with no account, so audio still never leaves the phone. It would use the same time limit as your key, and a Rewrite that arrives after it is not charged. It would show what is left, and at zero Tidy on the phone carries on. |
| D5 | Default skin | Beacon. |
| D6 | Minimum Android | App: 10. Bead: 13. |
| D7 | Features deliberately not kept from Wispr Flow | Leaderboards and referral rewards; mandatory sign-in and everything that follows from an account, including live sync (backup and files replace it until our own sync ships); the meeting assistant (call recording, summaries, links to other tools); recalling past dictations or reading the calendar by command; a voice profile; a healthcare agreement and security certificates (no Just Talk server receives dictations, so claim neither); nudge cards; screenshot context, review prompts that pop up or steer by rating, forced updates, single sign-on and directory provisioning, audit logs, seats and one bill for a team, hosted admin dashboards. Listed in the parity matrix with reasons. |
| D8 | A public library of shared packs | Curated, read-only repository; no in-app uploads until there is a moderation plan. |
| D9 | Offline edition | A second store listing with no internet permission, models by store asset packs and file import. Not a sideload-only build: apps installed from outside Google Play trip extra bank checks. The edition is free. If a purchase cannot work without the internet permission, the Pro tools are left out of it. |
| D10 | Build from scratch or start from an Apache-2.0 open-source keyboard | From scratch for the Bead and pipeline; study, do not fork. |
| D11 | Publisher identity, billing and support | Organisation account; Google Play billing only; public tracker and a stated reply target (proposed: a person within three working days). |
| D12 | "I rely on voice input" unlock with no proof | Yes. Some people who do not need it will use it, and that is accepted. |
| D13 | Measuring field quality with analytics off | On-device counters the user can add to a problem report. No automatic upload. |
| D14 | Voice enrolment for "Only my voice" | Explicit consent wording; stored only on the phone; deletable. |
| D15 | "Voice start" wake phrase | Off by default, later, after a spike on battery, policy and the always-lit microphone indicator. It is the one exception to "nothing keeps the microphone open". |
| D16 | Screen-off and meeting-length capture | Ship only with clear recording indicators and per-region consent guidance. |
| D17 | A full typing keyboard with a microphone key | A keyboard surface is the most-requested Android feature in the review dataset (about 60 of 4,119 reviews). The voice keyboard in M1a answers most of it. Decide at the end of M1a, with the hand-off matrix in hand: if getting into the Just Talk keyboard takes more than two taps on the common keyboards, a typing keyboard moves up; otherwise not before M3. |
| D18 | What the business must be | Choose: self-funding, break-even, or public good. Scope after M2 follows from the answer. As planned, nothing is on sale until M3; if the launch must earn, the template editor and scheduled backup are the two Pro tools to bring into M2. |
| D19 | Default clean-up | Tidy, on the phone, rules only. A smarter rewrite is offered once, in "How tidy?", and never switched on silently. |
| D20 | What Android's accessibility shortcut does | It turns Just Talk on and off, because it is the only way back from Bank mode without a trip through Settings. It cannot also start a dictation. |
| D21 | Who should be told to skip the Bead | People with a finance app known to refuse accessibility services. First run says so before asking, and recommends the keyboard. |
| D22 | Five defaults where the preview chose differently: review before inserting, where the Bead shows, what Cancel promises, how long things are kept, and reading near the cursor | As in this brief for the finished product: insert at once with Undo, everywhere (asked once at set-up), Cancel recoverable for 24 hours, text kept until deleted, and up to 40 characters each side of the cursor read on the phone for spacing. The preview's stricter choices are right until confirmation and Undo work. Reasons side by side in [`product/preview-to-design.md`](product/preview-to-design.md). |
| D23 | Test and launch markets | United States, United Kingdom and India for M1b; Germany, Spain, France and Brazil join for M2. The app list, bank matrix, clip set and name search follow from this. For India, M1b is judged on Indian-accented English; Hindi and mixed Hindi are measured and reported. A market joins only with a licence-cleared engine on the phone for its language, or with first run saying what that language needs. |

## 18. Parity

[`product/parity-matrix.md`](product/parity-matrix.md) has one row per Wispr Flow feature on any platform, with the Just Talk feature, tier, milestone and status: *Better · Same · Replaced by · Not kept (reason)*. It uses the inventory's WF numbers, one row per number. Two rules. First, every feature Wispr Flow had on Android on 2026-12-23 ships by M2; the named exceptions are D7, team packs and managed settings, tablets and a place per fold posture, and buying Pro tools (all M3), and live sync (Later). Five are matched only in part by M2 and are named in the matrix: how many languages get clean-up; Hindi, mixed Hindi and English, and Cantonese without a key; free-form changes of mind; fillers such as "like"; and fitting the tone of the text already there. Second, nothing that is free there on Android is Pro here. [`product/complaint-resolution.md`](product/complaint-resolution.md) does the same for every complaint in the ledger.

## 19. What changed

### Revision 4

| Change | Why | Source |
|---|---|---|
| On the Just Talk keyboard, the editor's own cursor report counts as proof of landing | Without it every dictation in M1a would end *Check it* with no Undo | Insertion and architecture specs |
| The Landing check says exactly what it reads, including one look at the whole text box when an app gives no sign | "A bounded number of characters" was not the whole truth | Privacy spec |
| Shipped Mode rules by kind of app are offered, not switched on; built-in Modes are read-only | P3: it only changes what you allow | Modes spec, screen review |
| Commands never fire inside a sentence that needs the word; tests cover it | The preview's rules turn "her period this month" into punctuation | Preview code review |
| Rewrite has a time limit and falls back to Tidy | On-device limits were set for remote speech only | Addendum 15 |
| Health shows minutes, not battery percentage | Android gives an app no figure for its own share | Reliability spec |
| Sounds are off by default; haptics are on | "Sounds always play" is a reported complaint | Research 04 |
| Move without dragging; More beside the Bead in the Accessible set-up; Cancel and Undo by key from M1b | Nothing is gesture-only | Accessibility spec |
| Compatibility page, History lock, bulk delete, four more interface languages, spikes for doubt marks, idle cost and avoidance | Asked for in reviews, or promised here and tested nowhere | [Opportunity map](research/00-opportunity-map.md) |
| Tidy's promise names the one move it makes; Placement says Android can hand over text that is dropped unread; the Access log is outside every export | The short versions were not quite true | Text, privacy and insertion specs |
| Results sent elsewhere have their own words; the offline edition is free; live sync of words, snippets, Modes and App Rules will be free | Gaps and clashes with the promises in §2 | Copy, pricing |
| Gaps against Wispr Flow closed: password managers, shrinking when idle, shake, a lost microphone, units, six languages, an official page; everything not kept is named in D7 | The row-by-row comparison found 16 gaps | [Parity matrix](product/parity-matrix.md) |
| Pronouns in the Guard, "No words found", Original on the strip after a Rewrite, 30 days' notice, stable Modes, more tests | 37 of 138 complaint requirements were not fully met | [Complaint resolution](product/complaint-resolution.md) |
| Clean-up example before any permission, a real note from Home, Keep talking, one page per app, Settings from every tab | The working preview already does these, and does them well | [Preview to design](product/preview-to-design.md) |
| A tap on the Working Bead cancels nothing; the automatic pause comes after two minutes; "finish dictation" ends a dictation; safe start after one early crash; unmodified MPL-2.0 files allowed | An impatient tap or a long thought would have cost people their words; "stop listening" belongs to Voice Access; the speech runtime contains such files | Full review |
| Narrower claims: work profile, tile, microphone key, password boxes, "sent nothing", parity, what others lack | The platform's source and our own research did not support the wider wording | Full review |

### Revision 3

| Change | Why | Source |
|---|---|---|
| *Inserted* now needs the app's own signal, not a read-back through the connection that wrote | The commit call reports nothing, and that read-back is reported to confirm text the app had already discarded | [Addendum 14](research/14-addendum-insertion-verification-and-app-compat.md) |
| At most one unconfirmed write; key events leave the default ladder; set-text only into an empty box | Duplicates are the mirror image of lost text | Addendum 14 |
| Tidy is rules only; the tagging model is optional; on-device Rewrite is an opt-in beta | No ready, licensed tagging model was found, and small language models damage clean text | [Addendum 15](research/15-addendum-offline-cleanup-quality-default-tier.md) |
| Bank mode ships with the Bead and owns the accessibility shortcut | Banks look at the list of enabled services; only switching the service off helps | [Addendum 11](research/11-addendum-banking-apps-reject-accessibility-services.md) |
| First run recommends the keyboard when a known-strict finance app is installed | Same | Addendum 11 |
| The problem list is re-weighted; D17 has a date | Counts from 4,119 public Android reviews | [Addendum 12](research/12-addendum-android-review-dataset-second-pass.md) |
| Four more release tests (T10–T13) and each test tied to a promise and a milestone | Two promises had no test | Spec writers |
| Every feature has a milestone; tiers settled for Edit, Ask, engine chains and model files | About twenty features were in no milestone | Spec writers |
| More is always on the hands-free pill; strips and cards replace the two-row limit | More had no visible way in from rest; four designed cards broke the rule | Screen reviews |
