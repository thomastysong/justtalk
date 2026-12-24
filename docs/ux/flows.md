# Key flows

**Status:** follows design brief revision 4; not built and not tested on a phone. The working preview covers a few of these paths and makes some different choices ([`preview-to-design.md`](../product/preview-to-design.md)).
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4. Where the two disagree, the brief wins.
**Read this if you are…** an engineer building a path from start to finish (first run, one dictation, a recovery); a designer drawing the screens it passes; or a tester turning the success criteria into checks.

This file says how the parts meet in sequence, what the user sees at each step, and what happens when a step fails. It is also the specification for first run (F-01, F-02) and for the History, Notes, Stats and support screens ([§6](#6-history-notes-stats-and-support-screens)). The other parts are specified elsewhere: the Bead in [`bead-spec.md`](bead-spec.md), wording in [`copy.md`](copy.md), assistive services in [`accessibility.md`](accessibility.md), insertion in [`insertion-engine.md`](../architecture/insertion-engine.md), Health, recovery and Bank mode in [`reliability-health.md`](../architecture/reliability-health.md), engines in [`speech-pipeline.md`](../architecture/speech-pipeline.md), platform behaviour in [`android-integration.md`](../architecture/android-integration.md).

## 1. How to read this

### 1.1 Conventions

| Convention | Meaning |
|---|---|
| **F-01 … F-19** | Flow labels local to this file. Feature IDs (`JT-…`) are the brief's. [§6](#6-history-notes-stats-and-support-screens) numbers the items inside JT-HIST, JT-STAT and JT-SUP (`JT-HIST/1`). |
| **S1, X1** | Success criterion and failure branch of a flow. Cite as `F-05.S2`, `F-05.X3`. A *spike* is always written "spike S4" and is numbered in [`roadmap.md`](../product/roadmap.md). |
| **PC-01 …** | A platform claim, with its standing and spike, in `android-integration.md` §13. |
| **Tap** | One deliberate touch on a Just Talk control, a system dialog or a system setting. A press-and-hold is one tap. Touches in the host app and speech are not counted. |
| **Target · Counted** | *Target* is a number the brief sets. *Counted* is the taps this design needs: not a measurement, not a promise. |
| **[source]** | Verified at source: the research read the platform code. Not the same as tested on a phone. |
| **[vendor]** | Vendor documentation, some of it seen only as excerpts. |
| **[spike]** | To prove in a spike. No flow ships relying on it before then. |
| **[not established]** | The research has no answer. |
| **†** | A value to be tuned. It is set by the brief or the linked document, or here where neither gives one. |
| **Quoted strings** | Draft wording. The content is binding (the cause, who is responsible, one main button). `‹…›` is filled in at run time. |

Sample sizes and injected delays in success criteria are choices for a test, not limits.

### 1.2 Flow index

Taps, times and artboards are given in each flow. [`screens.md`](screens.md) shows and describes every artboard.

| Flow | Ships | Flow | Ships |
|---|---|---|---|
| [F-01](#f-01-first-run-on-android-13-and-later) First run, Android 13+ | M1a, M1b, M2 | [F-11](#f-11-the-just-talk-keyboard-loop) Just Talk keyboard loop | M1a |
| [F-02](#f-02-first-run-on-android-1012) First run, Android 10–12 | M1a | [F-12](#f-12-the-phone-switches-the-bead-off) The phone switches the Bead off | M1b |
| [F-03](#f-03-hold-to-talk) Hold to talk | M1b | [F-13](#f-13-bank-mode-and-the-way-back) Bank mode and the way back | M1b |
| [F-04](#f-04-hands-free) Hands-free | M1b | [F-14](#f-14-an-engine-fails-or-is-slow) Engine fails or is slow | M1b, M2 |
| [F-05](#f-05-insertion-outcomes-and-undo) Insertion outcomes and Undo | M1a, M1b | [F-15](#f-15-the-process-is-killed-mid-dictation) Process killed mid-dictation | M1a, M1b |
| [F-06](#f-06-fix-a-word-and-make-it-stick) Fix a word and make it stick | M2 | [F-16](#f-16-adding-your-own-key) Adding your own key | M2 |
| [F-07](#f-07-cancel-and-recover) Cancel and recover | M1b | [F-17](#f-17-importing-a-pack) Importing a pack | M2 |
| [F-08](#f-08-switch-mode-or-language-and-make-it-the-rule) Switch Mode or language | M2 | [F-18](#f-18-moving-to-a-new-phone) Moving to a new phone | M2 |
| [F-09](#f-09-a-rule-that-proposes-itself) A rule that proposes itself | M2 | [F-19](#f-19-teaching-words-from-a-document) Teaching words from a document | M2 |
| [F-10](#f-10-edit-by-voice) Edit by voice | M2 | | |

## 2. What every flow shares

### 2.1 The core loop

Every dictation, from any surface, runs the same pipeline (brief §7) and ends in exactly one outcome. The full state table is `bead-spec.md` §6.

```mermaid
stateDiagram-v2
    state "Needs you" as NeedsYou
    [*] --> Ready: text box active
    Ready --> Listening: press, tap or another trigger
    Listening --> Paused: Pause, More, long silence, a call, screen off, a password box, another display, an app where the Bead must hide
    Paused --> Listening: Resume
    Paused --> Working: Done
    Listening --> Working: release, Done, finish dictation, auto-finish
    Listening --> Cancelled: Cancel
    Listening --> NeedsYou: microphone blocked, or none left
    Working --> Cancelled: Cancel
    Working --> Done: text sent
    Working --> NeedsYou: Kept, Problem or Insert here
    Working --> Ready: no words, or nothing left to insert
    Cancelled --> Working: Recover
    Done --> Ready: next touch, or 10 s
    Cancelled --> Ready: next touch, or 10 s
    NeedsYou --> Ready: answered
```

| Outcome | Meaning | Where the words are | What the user can do |
|---|---|---|---|
| **Inserted** | The app itself showed the change (JT-INS-01) | In the text box and in History | Undo · Original · Copy; from M2 also Try another Mode and fix a word (F-05 step 6) |
| **Check it** | Text was sent and nothing confirms it | Probably in the text box; certainly in History | "Not there?" Insert again · Copy |
| **Kept** | Nothing was sent, or the text box is proven unchanged | In History | Insert here · Copy · Retry; under More, Save to Notes (M2) |
| **Cancelled** | The user cancelled, or a silent session was cancelled for them | In History for 24 h by default | Recover |
| **Problem** | No text could be made; the audio is safe | Audio in History | Try again · open in History |

When the text was sent somewhere else by design, people see "Copied", "Saved to Notes" or "Sent to ‹name›" (the app, file or address) in place of these words (brief §3), with the copy, note or share icon in place of the check. That is not a failure. A share sheet closed without a choice ends *Kept*.

### 2.2 Rules that hold in every flow

A flow never restates these. A branch that breaks one is a defect in the flow.

| # | Rule | Brief |
|---|---|---|
| R1 | Audio and session state are in the journal before anything else happens to them. | JT-CAP-03 |
| R2 | Every dictation ends in exactly one outcome and appears in History, from M1b with a Receipt. Exceptions: "keep nothing", apps and text boxes kept out of History, and a session with no words, or with nothing left to insert, which has no outcome and keeps its audio for a day at most (F-03 step 8). | P2, JT-PRIV-03 |
| R3 | At most one unconfirmed write per dictation. After it, only the user can insert again. | JT-INS-09 |
| R4 | The microphone hue and the size step appear the moment the microphone opens and leave the moment it closes. The timer, the open cue and the word "Listening" wait until audio is really coming in; until then the label is "Starting…". In a hold the timer joins when the hold is confirmed. | §6.1 |
| R5 | While the microphone is open Just Talk never speaks. Open and close are a haptic, plus an earcon where sounds are on (off by default; on when a screen reader is running). A refused start plays the reject haptic, and so does a pause the user did not ask for. | §6.6 |
| R6 | At most one passing element after a dictation. Word proposals and changed-meaning notes wait in History behind a dot. | §10.4 |
| R7 | A Needs you card has one plain sentence and one main button. Other actions are secondary. | §6.2 |
| R8 | An error names who is responsible: the phone, the app you were typing in, your provider or key, Google Play, or Just Talk. | §10.5 |
| R9 | No control exists only for a limited time. What a strip offered stays in More and in the accessibility actions until the next dictation that ends with an outcome (a session without one does not count), and in History after that. One exception: on the Just Talk keyboard Undo ends when it hands back, unless "Stay" is on (F-11). | §6.5, §10.3 |
| R10 | Red switches never change as a side effect. Switching one on is confirmed by itself; switching one off needs no confirmation. | §11.1 |
| R11 | A strip is at most two rows. A card never covers the caret line or the text it is about, and opening one never moves the Bead. Anything you type into, scroll, browse or choose from a longer list (Mode and language, Hide…) is a half-sheet. A sheet you only tap or scroll never takes focus from the text box, and closes with its Close button or a tap outside, not with Back. One you type in takes focus and closes with Back too; the dictation stays bound to the box it started in. | §6.5 |
| R12 | Password text boxes that the app masks: no Bead, no dictation, nothing saved. Not configurable. The same for one-time-code text boxes, as far as spike S2 shows that they can be recognised. | JT-MODE-06 |
| R13 | Banking, payment and password-manager apps on our published list: the Bead is hidden by default, the accessibility service reads and types nothing there and History keeps nothing from there (M1b). The Just Talk keyboard, if the user chooses it there, works as in any app. From M2 the user can change this for each app; showing the Bead there again asks first. In any app where an App Rule hides the Bead, shipped or the user's own, a dictation can still be started from the tile, a key or automation; nothing is read or typed there, and it ends *Kept* (F-05.X18). | §6.4 |

### 2.3 Platform facts that decide a branch

`android-integration.md` §13 lists every platform claim with its standing and spike; flows cite it by its PC number. These are the facts it does not list.

| Fact | Standing | Flows |
|---|---|---|
| The accessibility input connection has no composing text, so true live text in the text box exists only in a keyboard. | **[source]** research 08 §2.1 | F-04, F-11 |
| A commit first finalises any word the user's own keyboard was composing. | **[source]** research 14 §2.1 | F-05 |
| An app without focus can write the clipboard but not read it, so the Bead path cannot restore what the user had copied. Android 13+ shows its own notice on every copy; a "sensitive" mark hides the preview. | Rules **[source]**, notice **[vendor]**; research 08 §2.4 | F-05 |
| A Just Talk window that takes focus ends the target text box's input session. | Inference, research 08 §3.3 **[spike]** | F-06, [§6](#6-history-notes-stats-and-support-screens) |
| Google Play policy forbids using the accessibility API to record call audio. | **[vendor]** excerpt, research 08 §4.3 | F-03 |
| Android's consent dialog for an accessibility service ignores taps while another app's overlay covers it. | **[source]** research 08 log 17 | F-01 |
| Android's accessibility screen has a "shortcut" switch beside the main one, and people turn on the wrong one. | Another vendor's help pages, research 04 log 17; detecting it **[spike]** | F-01, F-12 |
| What Android's backup and phone-to-phone transfer carry: size limits, stores, whether any grant moves. | **[not established]** | F-18 |

## 3. The flows

"Must not repeat" names the complaints a flow answers, from research 04 unless another source is given.

### F-01 First run on Android 13 and later

**Brief:** JT-ONB-01…07, JT-PRIV-09, JT-REL-08, JT-BEAD-05, D21. **Ships:** in-app and keyboard stages M1a; Bead stage M1b; the three optional steps M2.
**Must not repeat** (§2.4, §2.9): a sign-in wall; grants piled up before the first word; the wrong-switch trap answered with a generic error; a setup that cannot be finished.
**Artboards:** Welcome (WelcomeTalkBack while TalkBack runs) → TryFirst → WaysIn → Disclosure → FindSwitch → Practice (PracticeTapOnly in a tap-only set-up) → HomeFirstDay → BeadReady (BeadAccessible in the Accessible set-up) → KeepAwake → Home; from M2, HowTidy and TeachFromText. Also Languages, Engines, Health, BeadBehaviour.
**Taps:** counted 4 to the first in-app dictation; 13–15 to the first inserted through the Bead, system screens included.
**Time (T7):** first opening to first in-app dictation under 60 s with one permission; tapping Install (on Wi-Fi) to first inserted dictation under two minutes. Neither waits for the larger model.

```mermaid
flowchart TD
    A["First opening. No account"] --> B["Welcome: a clean-up example, language preset"]
    B --> C{"Does the starter model cover this language?"}
    C -- "No" --> C2["Say so on this screen and offer the choices (X3)"]
    C -- "Yes" --> D["TryFirst: tap to talk"]
    C2 --> D
    D --> E{"Microphone permission"}
    E -- "Denied" --> E2["Explain, Try again (X1)"]
    E2 --> E
    E -- "Allowed" --> F["Speak. The words appear in the practice box"]
    F --> G["Offer the better model. It downloads in the background"]
    G --> T{"Is the Bead offered here?"}
    T -- "No" --> T2["WaysIn: only the Just Talk keyboard, with the reason (X6 to X8)"]
    T2 -- "Keyboard" --> K["System keyboard settings: switch on, confirm"]
    T2 -- "Not now" --> P
    T -- "Yes" --> FI{"Finance app known to refuse accessibility services?"}
    FI -- "No" --> H["WaysIn: the Bead, marked Recommended, then the Just Talk keyboard. Choose either, both or neither"]
    FI -- "Yes" --> FI2["WaysIn: the app is named; the keyboard comes first and is marked Recommended (X17)"]
    FI2 -- "Keyboard" --> K
    FI2 -- "Set up the Bead anyway" --> I
    FI2 -- "Not now" --> P
    H -- "Keyboard" --> K
    K -- "Bead chosen too" --> I
    K -- "Keyboard only" --> P
    H -- "Bead" --> I["Disclosure: what is and is not read"]
    I -- "Not now" --> H
    I -- "Agree" --> J["FindSwitch: a picture of the main switch"]
    J --> J2["Accessibility settings: Just Talk on, Allow"]
    J2 --> J3{"Grant detected?"}
    J3 -- "No" --> J4["Not on yet, with the likely trap (X9 to X13, X18)"]
    J4 --> J
    J3 -- "Yes" --> L["The app returns by itself. Practice with the real Bead"]
    H -- "Not now" --> P["Practice with a ghosted Bead"]
    L --> M["First dictation inserted in another app"]
    M --> N["Notifications, with the reason. Then this maker's card"]
    N --> O["Home"]
    P --> O
```

**Steps.** Every step has Back and "Not now". Each grant is noticed within 2 s. No step opens a browser or a web page; the provider's page in F-16 opens only when the user taps its link.

| # | Screen | What happens | Taps |
|---|---|---|---|
| 1 | Welcome | No account. One before-and-after example of the clean-up. The language is preset from the phone, with one line saying which tier covers it: "English runs on this phone." Changing it opens Languages; M1a offers English and any language whose engine has passed spike S5. On a tablet, foldable, Chromebook or DeX this screen also says what has not been tested there. If TalkBack, Switch Access or Voice Access is running, the **Accessible** set-up is offered (§10.3). "I have a setup file" (M2) leads to F-18. | 1 |
| 2 | TryFirst | A practice box with a Bead drawn inside the app, and one plain line on what the microphone records and when (JT-PRIV-09). The first tap raises Android's microphone dialog. On Allow the recorder starts by itself. While an assistive service runs, Allow only grants the permission: focus returns to the Bead and the recorder waits for a press. | 2 |
| 3 | TryFirst | The starter model inside the app recognises on the phone: no download, no network. (Candidate: 78 MB, eight languages, research 09 §2.2 and §6.5; spike S5 decides.) Done finishes; the sentence appears with Undo beside it. | 1 |
| 4 | TryFirst | One card: "A better model for ‹language› is ‹size›. It needs ‹memory›. Download on Wi-Fi · Use mobile data · Later." It is resumable and never blocks dictation. In M1a a phone too small for the main engine stays on the starter model and does not see this card. | 1 |
| 5 | WaysIn | "How should Just Talk appear?" Two cards, in this order, each useful alone; both can be chosen. Steps are named, never counted. **Bead,** marked Recommended: "A floating mic button beside your own keyboard. Needs accessibility access." **Just Talk keyboard:** "A voice keyboard you switch to when you want to talk. Yours comes back by itself." Before Android's keyboard list opens, a page of its own says what the keyboard reads (copy.md §4.14, DISC-2): up to 40 characters each side of the cursor and, before Undo or a change to what it typed, that text too, all on this phone (JT-PRIV-09). If a finance app on the bundled, published list is installed, this screen names it, before any permission; the keyboard then comes first and carries the mark (X17). The check runs on the phone; its result is not stored or sent. Where the Bead is not offered, and always in M1a, only the keyboard shows. Each grant is asked for only after its way in was chosen; with both chosen, step 6 comes before step 7. | 1 |
| 6 | System | Keyboard stage, if chosen: Android's keyboard list; switch Just Talk keyboard on and confirm. Whether the app can return by itself after this grant is **[not established]**. Afterwards a hint says that a keyboard's microphone key opens the first voice keyboard it finds: if the phone's own voice typing opens instead, switch that off in the same list (F-11.X12). | 2–3 |
| 7 | Disclosure | Bead stage, before any system screen: the four read classes and their defaults (brief §9); "No screenshots, ever"; "Outside text boxes Just Talk is dormant"; a link to the table of every use of the accessibility API, inside the app (JT-PRIV-12). **Agree** · Not now. Google Play requires a prominent disclosure and consent **[vendor]** (research 08 §6.1). | 1 |
| 8 | FindSwitch | A picture of the system screen: where Just Talk is, which switch is the main one, and which is the shortcut to leave for later. One button opens accessibility settings. A direct link to our own page is not guaranteed **[source]** (research 11 §5). | 1 |
| 9 | System | Just Talk in the list, the main switch on, Allow. | 3–4 |
| 10 | Practice | The app returns by itself when the grant is detected; that this works on every maker's build is **[spike]**. The practice box teaches tap, hold, Keep listening, Cancel and Undo. With the tap-only bindings, or while an assistive service runs, the hold tasks are left out. Optional exercises: a message, an email, a quiet voice. One choice sits below and needs no tap to go on: where the Bead shows (**Everywhere** · Only in apps I choose · Only when I call it). In M1b "Only in apps I choose" is a plain list of apps; App Rules take it over in M2. | 0–1 |
| 11 | BeadReady | In another app the Bead shows "Tap to talk" on its first three appearances, and a running screen reader says "Just Talk ready". Tap, speak, tap Done: F-05. After the first successful tap dictation, once: "Hold for a quick one". | 2 |
| 12 | KeepAwake | After the first successful dictation into another app, by Bead or keyboard, never before. First the notifications ask, with its reason: "Let Just Talk tell you if your phone switches it off." Then, if the Bead is set up, the card for this phone's maker (`reliability-health.md` §7): Samsung, Xiaomi, Oppo and OnePlus have one in M1b; vivo and Honor get theirs once it has been tested on one of their phones. Until then, and for any other maker, there is Android's own battery step. | 0–2 |
| 13 | HowTidy, TeachFromText | From M2, three optional steps. **"How tidy?"** shows one sentence both ways and offers Tidy (on this phone, the default) or a smarter rewrite with your own key (F-16), which makes Clear the default Mode, with the difference stated honestly. **"Teach it your names"** is F-19. **"Names on this phone"** is one switch, off, with its own confirmation (R10): names visible near the text box are used to spell better, and stay on the phone (brief §9, *Context*). | 0–4 |
| 14 | Home | A status line that opens Health ("Ready beside your keyboard", or "Health: 1 to fix" when a check fails) and a large button, **Dictate a note**, that makes a real note ([§6.2](#62-notes-jt-note)). Under them: a *Kept* dictation nobody has dealt with, if there is one, with Copy; Latest; and from M2 Notes. The lesson "Tap a text box and talk." shows only until the first successful dictation. Health explains Google Play's periodic accessibility reminder before it first appears. First run can be replayed from Health. | 0 |

**Success criteria**

- **S1** On the three reference phones, in aeroplane mode with only the microphone granted, first opening to a sentence in TryFirst takes under 60 s.
- **S2** From tapping Install on Wi-Fi to a first inserted dictation in a messaging app takes a first-time user under two minutes.
- **S3** Nothing before step 3 needs a network, a download, an account or a second permission, and no step opens a browser or a web page.
- **S4** Every step has Back and "Not now", and after any skip in-app dictation works with the microphone alone. No screen shows a step count.
- **S5** The app never requests "Display over other apps".
- **S6** Leaving at any step and reopening resumes there; Home names what is not set up.
- **S7** With each trap X6–X13 and X18 simulated, the user sees the named sentence and never a generic error.
- **S8** Five of five first-time users insert a sentence within 10 s of first seeing the Bead, and within 30 s with TalkBack (T9).
- **S9** With a listed finance app installed, its name, the limits known for it and the keyboard recommendation are on screen before the Disclosure.
- **S10** The notifications ask and the maker's card never appear before the first successful dictation into another app.
- **S11** After each grant the app shows within 2 s that it has noticed.
- **S12** In M1b, four in five first-time users finish the accessibility step unaided. One of the phones is a OnePlus.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Microphone permission denied | "Just Talk needs the microphone to hear you. Nothing is recorded until you tap." **Try again**, or **Open settings** once Android stops showing its dialog | The keyboard and Bead stages stay visible and say they need the microphone |
| X2 | The starter model fails to load | "The built-in speech model didn't start. This is Just Talk's fault, not your phone's." **Run the self-test** · Report a problem | Retry, or download another model |
| X3 | The starter model does not cover the language | On the first screen: "The built-in model doesn't cover ‹language› yet." **Download ‹model›, ‹size›** · Try it in ‹covered language›. With no model to download: "‹Language› is not ready yet." From M2 also: Use this phone's recogniser (if its spike passes; not with "offline only" on, nor in the offline edition) | T7 cannot hold on the download route; Welcome says how large the download is |
| X4 | The on-device tier misses the quality bar here (JT-QA-02) | "On this phone, ‹language› is better with ‹engine›." | Dictation still works on the phone |
| X5 | Not enough storage for the better model | "Not enough space (needs ‹size›)." | The starter model stays; the offer returns in Engines |
| X6 | Installed in a work profile (PC-31) | In place of the Bead card: "Just Talk is in your work profile, where Android does not allow the Bead or the tile. The Just Talk keyboard works. To use the Bead, install Just Talk in your personal profile." | Keyboard stage. It is tested in a work profile in M1b |
| X7 | Advanced Protection on Android 17 (PC-30) | "Advanced Protection blocks apps like this from accessibility access. Use the Just Talk keyboard instead." | Keyboard stage; no Disclosure or FindSwitch |
| X8 | An administrator blocks the service | "Your organisation has switched this off on this phone." | Keyboard stage |
| X9 | Installed from a file, so Android blocks the switch | "Android blocks this switch for apps installed from a file. First: App info → ⋮ → Allow restricted settings." (Android 13–14 **[source]**; steps for 15+ **[not established]**) | Testers only; that Play installs are spared is an inference (PC-29) |
| X10 | The shortcut switch was turned on, not the main one | "Not on yet. The switch you used only adds a shortcut. Turn on the one labelled ‹label›." If both are on, nothing is wrong | If detection fails, this is the first hint whenever the grant is missing |
| X11 | Allow did not respond, because another app's overlay covered the dialog | "If Allow didn't respond, pause screen dimmers or floating apps, then try again." | Step 8 |
| X12 | A call with a non-contact on Android 16+ (PC-41) | "Android blocks this during this call. Try again after it." | Step 8 later |
| X13 | The user returns without granting | "Not on yet." **Try again** · Not now | "Not now" goes to WaysIn; nothing loops |
| X14 | The Disclosure is declined | Bead card: "Not set up. You can turn it on any time in Settings › Ways in." | Keyboard and in-app dictation unaffected |
| X15 | Notifications declined | Nothing more is asked. Health lists it as recommended and says what is lost | F-12.X1 |
| X16 | A maker's setting cannot be detected as done | The user ticks it, and it reads "You marked this done" | Only the battery state is known to be readable (`reliability-health.md` §7) |
| X17 | A listed finance app is installed | "You have ‹app› on this phone. It is known to refuse to open while any app has accessibility access, so we suggest the keyboard." Any limit known for that app follows (F-13). The keyboard comes first and is marked Recommended. **Use the keyboard** · Set up the Bead anyway | Choosing the Bead goes on to the Disclosure; Bank mode is named as the way to open the app |
| X18 | TalkBack came on by mistake during set-up | "TalkBack is on now", what it changes, and "If you did not mean to switch it on, turn it off in Settings › Accessibility › TalkBack." **Open TalkBack settings** | The step the user was on |
| X19 | The language has no spoken commands, Tidy or Formatter yet (brief §9: all but English in M1a, all but six languages from M2) | The first screen says that this language is not tidied yet and is written as spoken | Dictation works in Exact, and from M2 in Rewrite with the user's key |

### F-02 First run on Android 10–12

**Brief:** JT-ONB-03, JT-SRF-02, §5.1, §13. **Ships:** M1a.
**Must not repeat** (§2.13): shutting these phones out. About 32% of active devices run a version below Android 13 (research 04 log 36).
**Artboards:** Welcome → TryFirst → WaysIn → Practice → Keyboard → Home. Also Bead.
**Taps:** counted 4 to the first in-app dictation, then 7–9 to the first through the Just Talk keyboard. **Time:** as F-01.

```mermaid
flowchart TD
    A["Welcome and TryFirst, as F-01 steps 1 to 4"] --> C["WaysIn: Just Talk keyboard. No Bead card, with the reason"]
    C -- "Set up" --> D["System keyboard settings: switch on, confirm"]
    D --> E["Practice: get in, speak, watch it hand back"]
    C -- "Not now" --> H["Home: dictate in the app, copy or share"]
    E --> F["In another app: switch keyboard, speak, tap again"]
    F --> G["The text is typed in. Your keyboard comes back by itself"]
    G --> H
```

**What differs from F-01**

1. **WaysIn** shows one card and one sentence: "The floating mic button needs Android 13 or later. On this phone Just Talk types through its own keyboard." The Bead destination says the same and leads to the keyboard's settings.
2. **No Disclosure, FindSwitch or maker's card:** there is no accessibility service. Notifications need no runtime permission on these versions (background knowledge, research 08 §11).
3. **Practice** teaches F-11 on the user's own keyboard: getting in, speaking, and the hand-back.
4. **The tile** (M1b) opens the capture screen, which records at once. The text goes to the clipboard and History, and from M2 to Notes too; never into the text box. The screen's button **Use the Just Talk keyboard** opens Android's keyboard picker, and one setting makes the tile open that first (F-11 step 1).
5. The phone's recogniser is not offered: Just Talk can hand it a recording only on Android 13+ (brief §7.2).

**Success criteria**

- **S1** F-01.S1, S3, S4 and S6 hold unchanged.
- **S2** No screen on Android 10–12 offers the Bead or links to accessibility settings.
- **S3** Tapping Install to the first text typed through the Just Talk keyboard takes under two minutes, and the outcome is Inserted where the editor reports its cursor (F-05 step 5).
- **S4** Afterwards the previous keyboard is back with no tap (F-11.S2).

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | F-01.X1 to X5 | As F-01, without the recogniser | — |
| X2 | The user's keyboard shows no way to switch | Practice shows the route this phone has: the system switch button, or the tile from M1b. If neither: "Open Settings › ‹path› to switch keyboards." | Paths per maker: spike S9 |
| X3 | The user expected a floating button | Home and the store text say: "Floating mic button: Android 13 or later." | A Bead that only hands to the keyboard on Android 11–12 is a spike, not a promise (§13) |

### F-03 Hold to talk

**Brief:** §6.3, JT-BEAD-01, JT-CAP-01, -02, -05, -06, -08, JT-ENG-07. **Ships:** M1b.
**Must not repeat** (§2.3, §2.17): recording that starts late; first words missing; recording refused offline; quiet speech lost.
**Artboards:** BeadReady → Main → BeadWorking → BeadDone (or BeadCheckIt, BeadKept, BeadNeedsYou). Drag: BeadMove. Timing: BeadGestures.
**Taps:** counted 1.
**Time:** from the Bead responding (about 100 ms after touch) to first captured audio p95 under 150 ms on the phone microphone (T6); release to text p50 under 0.6 s for a ten-second utterance, offline, mid-range phone (T4).

```mermaid
flowchart TD
    T0["Touch down on the Bead"] --> S{"In the first 100 ms or so?"}
    S -- "Leaves the slop radius" --> DR["Drag. The microphone never opens"]
    S -- "Lifts inside slop" --> TAP["Tap: hands-free, F-04"]
    S -- "Still down inside slop" --> PR["Press: recorder starts, journal opens, engines come up"]
    PR --> CUE["Microphone open: hue and size. First audio: cue, Listening"]
    CUE --> H{"Still down at the hold threshold?"}
    H -- "No, or the system took the touch away" --> TAP
    H -- "Yes" --> CO["Callout: level, timer, Cancel, Keep listening"]
    CO --> REL{"Where is the finger released?"}
    REL -- "Cancel" --> CAN["Cancelled, Recover: F-07"]
    REL -- "Keep listening" --> TAP
    REL -- "On the Bead" --> Q{"Within 600 ms or so, with no speech?"}
    REL -- "Anywhere else" --> W["Microphone closes. Working"]
    Q -- "Yes" --> TAP
    Q -- "No" --> W
    W --> EMP{"Were any words found?"}
    EMP -- "No, but there was sound" --> NW["No words found, Try again"]
    EMP -- "No, nobody spoke" --> RDY["Ready. Nothing shown, a quiet row in History"]
    EMP -- "Yes" --> TX{"Do the text stages leave anything?"}
    TX -- "Yes" --> INS["Insertion: F-05"]
    TX -- "No" --> NL["Nothing left to insert, Use original"]
    NL -- "Use original" --> INS
```

**Steps**

1. **Before the touch.** The starter model loads when a text box gains focus, and the default model with it in apps where you dictated recently; otherwise that one loads at the press (JT-CAP-01, spike S15). No recorder runs.
2. **Classify the touch** (JT-BEAD-01). Leaving the slop radius (8 dp †, bead-spec) before about 100 ms is a drag. Still inside at about 100 ms is a press: the recorder starts and that audio is kept, so a finger that rests before it drags opens the microphone. Lifting sooner is a quick tap; the recorder starts at the lift.
3. **Press.** The accessibility service promotes itself to a microphone foreground service (PC-11 **[spike]**). The dictation is bound to this text box. The journal opens, any remote connection opens, and audio is buffered until engines are ready.
4. **Listening cue** (R4, R5) on the first audio, not on the touch. A slow start shows "Starting…", never "Listening".
5. **Hold confirmed** at 250 ms, or at the phone's "touch and hold delay" if the user has changed it. The timer joins, and the callout opens beside the thumb with **Keep listening** and **Cancel** (positions in bead-spec §7). A target acts only when the finger is released on it, and both stay visible for the whole hold.
6. **Release** off both targets closes the microphone (R4) and the look becomes Working. Voice-activity detection never discards audio from a hold.
7. **Forgiving press.** A hold released on the Bead within about 600 ms with no speech continues as hands-free. A second press within 500 ms is ignored, unless double-tap is switched on.
8. **Result.** An empty transcript inserts nothing. If sound was heard, one line says "No words found · Try again". Try again does not repeat the same pass: it skips no quiet part, because a whisper can be missed (`speech-pipeline.md` §3), uses the next engine in the chain if there is one, and lets the user pick another of their languages. If nobody spoke, the session ends silently, with a quiet row in History; with a screen reader running it says "Stopped. Nothing was heard." Otherwise the text stages run. If they leave nothing (only "um", or all of it taken back), nothing is typed and one line says "Nothing left to insert · Use original"; the original stays in History. If they leave text, F-05 takes over.

   In all three cases without text the audio is kept for 24 hours †, and the session has no outcome and counts in no figure. With "keep nothing" on, nothing is kept and Try again is not offered.

**Success criteria**

- **S1** T6 holds at p95 on the phone microphone.
- **S2** Across 200 scripted drags that leave the slop radius within 100 ms the recorder never starts and Android's microphone indicator never lights.
- **S3** In a frame-by-frame capture the hue appears in the frame the microphone opens and is gone in the frame it closes; the timer shows only once audio is coming in and the hold is confirmed.
- **S4** A whispered clip played during a hold is recognised from its first word.
- **S5** T4 holds on the mid-range reference phone with the model loaded. The first dictation in an app rarely used is reported apart.
- **S6** A hold released on the Bead after 400 ms of silence leaves the hands-free pill on screen and inserts nothing.
- **S7** In aeroplane mode the whole flow completes on the default engine (T1).
- **S8** Speech too faint to recognise inserts nothing. If sound was heard, "No words found · Try again" shows; a take in which nobody spoke returns to Ready with nothing shown and a quiet row in History. A take of "um" alone, in Tidy, inserts nothing and shows "Nothing left to insert · Use original". Clips of music, with and without singing, are run and reported, but are not a gate.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Microphone permission removed | "Just Talk no longer has the microphone permission." **Turn on** | Opens the permission. Nothing was recorded |
| X2 | Microphone switched off phone-wide | "The microphone is switched off for the whole phone in Quick Settings." **Show me** | Told apart from a quiet speaker at the signal level. Telling it from another app's recording is **[spike]** (PC-17) |
| X3 | The microphone gives no signal at all, for example because another app holds it | "No sound from the microphone", with the cause if it is known. **Try again** | Audio already journaled is kept. Never shown for a pause. A screen reader says it once the microphone is closed |
| X4 | Android refuses the microphone start | The Bead opens a small capture screen straight away, the first time too, and Health names the phone (brief §13). If that fails too: "Android did not let Just Talk open the microphone from here." **Use the notification** (where allowed) · Use the Just Talk keyboard | The capture screen (artboard Capture) takes focus from the text box, so the dictation may end in "Insert here?" (F-05). Where spike S3 clears it, a transparent start is used instead. Start paths: `android-integration.md` §6 |
| X5 | A chosen headset is still connecting | "Starting…", with no timer until the first audio | After 3 s † without audio, Needs you with the cause and **Use the phone's microphone** |
| X6 | The speech model is missing or unreadable | The starter model serves the languages it covers. Otherwise: "The speech model for ‹language› is missing." **Fix** | Audio is journaled; Problem; Try again once a model exists |
| X7 | Focus moves to another text box or app | Recording goes on. At release: "Insert here?" | F-05 step 2. A password box, or an app where a shipped privacy rule or "Presenting" hides the Bead, pauses it instead (F-04.X4) |
| X8 | The text box disappears | Recording goes on. At release: Kept | F-05 |
| X9 | The system takes the touch away (rotation, a system gesture) | The session becomes hands-free, with the pill | Nothing said is lost |
| X10 | A phone call starts, or the screen turns off | "Paused. The microphone is closed." **Resume** · Done | The session is kept; call audio is never captured. A new dictation during a call is refused: "You are in a call" |
| X11 | Free storage falls to the floor (200 MB †, `reliability-health.md` §10) | "This phone is almost full. Recording stopped so that what you said stays safe." **Insert what I said** · Free up space | The text stages still run on what was captured |
| X12 | The engine fails or is slow | F-14 | — |
| X13 | The process is killed | F-15 | — |
| X14 | A new start, or a tap on the Bead, while the last one is Working | "Still writing the last one", with **Cancel** until the text has been sent. The tap itself cancels nothing. From M2 a *hold* on the Bead starts the next dictation; the microphone opens only when the hold is confirmed. **Start the next one** among the accessibility actions does the same, and in the Accessible set-up it is also under More, which stays on screen while Working. One waits at most. The tile, the keyboard and keys go on refusing | Only a shortcut: waiting for Done does the same. Results go in in order, each to its own text box. Undo and More act on the latest one that finished; earlier ones are in History |
| X15 | The microphone in use disappears, such as a headset that disconnects | Recording moves to the phone's microphone, and the pill says so | Nothing already said is lost. Connecting a new device mid-dictation changes nothing (JT-CAP-06) |

### F-04 Hands-free

**Brief:** §6.3, JT-BEAD-02, JT-CAP-04, -05, -10, §6.5, §10.3. **Ships:** M1b; Live text M2.
**Must not repeat** (§2.16, §2.12): a session cap with no timer; a session only a touch can start or end.
**Artboards:** BeadReady or BeadTab → BeadHandsFree → BeadWorking → BeadDone. Also BeadCancelled, BeadMore, Bead.
**Taps:** counted 2 (start, Done); 1 with auto-finish or "finish dictation"; 0 touches when started with an external key and finished by voice.
**Time:** T9: a first-time user inserts a sentence within 10 s of first seeing the Bead, 30 s with TalkBack. T5: a 20-minute dictation completes, with one 60 s pause in it, and once more with the phone's screen timeout at its shortest.

```mermaid
flowchart TD
    A["Tap the Bead or the tab, or start another way"] --> B["Pill: Cancel, scallop with microphone, timer, More, Done"]
    B --> C{"Anything above the room's noise in the first 8 s?"}
    C -- "No" --> D["Still there? countdown"]
    D --> D2{"Speech or a touch on the pill?"}
    D2 -- "No" --> D3["Cancelled, Recover. Nothing inserted"]
    D2 -- "Yes" --> E
    C -- "Yes" --> E["Listening"]
    E --> F{"What happens next?"}
    F -- "Done, 'finish dictation', or auto-finish" --> W["Microphone closes. Working"]
    F -- "120 s without speech" --> LS["Still there? countdown"]
    LS -- "Speech or a touch" --> E
    LS -- "Neither" --> P["Paused, microphone closed: Resume, Done"]
    F -- "Pause, a call, screen off, a password box, an app where the Bead must hide" --> P
    F -- "More" --> MO{"Was anything said?"}
    MO -- "No" --> MO2["Dropped without a trace. More opens"]
    MO -- "Yes" --> P
    F -- "Cancel" --> X["Cancelled, Recover: F-07"]
    P -- "Resume" --> E
    P -- "Done" --> W
    W --> I["Text stages, then insertion: F-05"]
```

**Steps**

1. **Start** with any of: a tap on the Bead or the tab; activating the Bead from TalkBack, Switch Access or Voice Access ("tap Just Talk"); a key or switch on an external keyboard, once turned on (up to three: start and finish, Cancel, Undo); the tile while the Bead is on, where a second tap finishes. On a tap on the tile the microphone opens at once and the tile says "Listening"; then the service closes the shade, and the dictation is bound to the text box that takes the focus back within 500 ms † (if none does, Done asks). The second tap opens the shade again, so there too the shade closes before the text box is checked and written to (spike S3). No standing notification starts a dictation. Nor does Android's accessibility shortcut: it turns Just Talk on and off (D20). **When idle**, one setting, says how the Bead waits: Stay (default) · Shrink · Tab. After 4 s † without a touch, Shrink draws it at its smallest size with the same touch target, and Tab folds it to the edge. Any touch or a dictation brings the full shape back.
2. **The pill:** Cancel · the scallop with the microphone · timer · More · Done. The scallop is its largest and brightest item. Done carries the `stop` icon, because a check only ever means *Inserted*, and sits exactly where the Bead was; Cancel is furthest from it. Pause and the Mode chip appear when enabled or relevant. There is no session cap; the timer counts up.
3. **More** closes the microphone. A session in which nothing was said is dropped without a trace; one with speech is paused. From rest, More is therefore two taps on the same side of the screen; in the Accessible set-up a More button also sits beside the Ready Bead.
4. **Live text** (M2), on by default in hands-free: drawn over the top of the keyboard (about its suggestion bar and first row), inside its bounds, only while the microphone is open; attached to the Bead when there is no on-screen keyboard. It takes and ignores touches. It comes from the engine on this phone (without one: F-14.X13). Typing live into the text box is a separate red switch, off (JT-INS-07).
5. **Nothing above the room's noise in the first 8 s:** "Still there?" for 3 s † (bead-spec), then the session cancels, with Recover. Sound that may be speech counts as speech, so a session with only doubtful sound is never cancelled.
6. **Long silence** (120 s † without speech, adjustable, can be off): the same countdown, then paused with the microphone closed. What is said after that is not recorded, and the pill says so. Speech or a touch during the countdown carries on. A session with only doubtful sound pauses here too. Left alone for ten minutes, a paused session is filed in History as Kept and never inserted.
7. **Finish:** Done; "finish dictation" (a phrase that can be changed per language; it acts where an engine on this phone gives live text for the language, shown or not, and elsewhere auto-finish, a key or the Bead ends the dictation); or auto-finish after a pause (off, or 1–10 s; 2 s where enabled). Then as F-03 step 8.

**With a screen reader.** The Bead is one node, "Just Talk, dictate", with its state; activating it starts and stops. Nothing is spoken while the microphone is open (R5). If the screen reader speaks through the phone's speaker, moving focus to a control of the pill pauses the dictation, because the control's name would be recorded; finishing needs no move ([`accessibility.md`](accessibility.md) §4.1). Afterwards the outcome is spoken: "Inserted, 14 words", or the reason. Just Talk waits for the screen reader's own speech to end before it records (JT-CAP-10), so T6 is reported separately for that case.

**Success criteria**

- **S1** T9 passes on the default set-up with no instructions.
- **S2** A 20-minute dictation with one 60 s pause completes and its outcome is not Problem (T5), also when nobody touches the phone and its screen timeout is at its shortest.
- **S3** A session started by accident and left silent ends in 8 s plus the countdown, inserts nothing and leaves a recoverable item in History.
- **S4** Thinking pauses of up to 60 s produce no pause of the session, no "No sound from the microphone" and no cancellation.
- **S5** With auto-finish at 2 s and an external key as the trigger, a dictation needs no touch on the screen, and Cancel and Undo each have a key.
- **S6** With TalkBack on, no Just Talk speech is in the journaled audio of 20 dictations.
- **S7** While the session is Paused, Android's microphone indicator is off.
- **S8** Opening More before speaking leaves nothing in History.
- **S9** With whispered and atypical clips from the fixed set, no session is cancelled while the speaker is talking.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | F-03.X1 to X6, X10 to X15 | As F-03 | — |
| X2 | The text box loses focus or the user changes app | The session goes on and the pill stays. The recording notification carries Stop and Cancel; from M3 a live update shows the time on Android 16+ | At Done: "Insert here?", or Kept (F-05) |
| X3 | The screen turns off | The session pauses with the microphone closed; on unlock the pill reads "Paused" | "Keep the screen on while listening" is on from the start for hands-free, so this happens only if the user turns the screen off, or the setting. Screen-off capture is Notes, M3 (D16) |
| X4 | The Bead must hide (lock screen, a password box taking focus, another display connected, or an app coming to the front where a shipped privacy rule or "Presenting" hides it) | The dictation pauses, and the pill and any open card hide. The notification, which Android is asked to show at once, says it is paused and safe | They return when they may show (bead-spec §6). A dictation started in such an app keeps its pill. For another display Just Talk first asks whose screen it is ([§4.2](#42-tablets-foldables-and-hardware-keyboards)) |
| X5 | "finish dictation" was meant as words | The session finishes early; the words so far go in, and one tap goes on | The phrase needs a pause on at least one side, and can be changed or switched off |
| X6 | The language spoken is not an active one | Wrong or no text | Try another Mode re-runs it in the right language; the Mode chip sets the language for the next one (F-08) |
| X7 | The text box asks keyboards not to learn (terminals, some code editors) | The tab. Its first tap asks once per app whether to dictate there | Out of History by default (JT-MODE-06) |

### F-05 Insertion outcomes and Undo

**Brief:** §7.4 JT-INS-01…10, §6.2, §6.5, JT-QA-03. **Ships:** outcomes and Undo on the Just Talk keyboard M1a (F-11); the Bead M1b; *Ready to insert* and press send M2. Mechanism and timing: [`insertion-engine.md`](../architecture/insertion-engine.md).
**Must not repeat** (§2.1): text sent to the clipboard with no clear signal; text lost without notice; text inserted twice; a draft replaced; text in the wrong box after a quick switch.
**Artboards:** BeadWillKeep → BeadWorking → BeadDone, BeadCheckIt or BeadKept; BeadReview; "Insert here?" is the BeadKept card with the question as its title, and has no screen of its own; BeadFix; History, HistoryDetail, Notes, Health, AccessLog, Stats.
**Taps:** target: Undo 1. Counted: Insert again 1; Insert here 1. If no text box has focus, the card stays open while the user taps one.
**Time:** the text shows as soon as the app draws it; the verdict follows, normally within 0.3 s and never later than 1 s.

```mermaid
flowchart TD
    S["Final text is ready"] --> B{"Is it the same text box as at the start?"}
    B -- "Changed, or cannot tell" --> ASK["Insert here?"]
    ASK -- "Insert here" --> P
    ASK -- "Copy, or closed" --> KEPT
    B -- "None has focus, it is now masked, or a rule hides the Bead here" --> KEPT["Kept: Insert here, Copy, Retry"]
    B -- "Yes" --> P["Next rung the profile allows. Write once"]
    P --> R{"Was anything sent?"}
    R -- "No" --> N{"Is another rung allowed?"}
    R -- "Yes" --> V{"Does the app itself show the new text within 1 s?"}
    V -- "Yes" --> INS["Inserted: check, then Undo"]
    V -- "Proven unchanged" --> N
    V -- "Nothing confirms it" --> CHK["Check it: Insert again, Copy"]
    N -- "Yes" --> P
    N -- "No" --> KEPT
    CHK -- "Insert again" --> RE{"Read again: is it there now?"}
    RE -- "Yes" --> INS
    RE -- "No" --> P
    INS --> U{"Undo tapped. Is the text box unchanged?"}
    U -- "Yes" --> UN["Text removed. A replaced selection comes back"]
    U -- "No" --> UNO["Undo says why. Copy and Original remain"]
```

**The ladder as this flow uses it**

| Rung | Channel | Tried when | Notes |
|---|---|---|---|
| 1 | Just Talk keyboard's own connection | It is the current keyboard (F-11) | Rungs 2–4 never run behind it |
| 2 | Commit through the accessibility connection | Android 13+, Bead on. The default | The connection is fetched again for every write. The call returns nothing (PC-04) |
| 3 | Paste, with a sensitive clip that clears itself | Rung 2 sent nothing or is proven not to have arrived, and every level allows the clipboard | What the user had copied is gone, and this is always announced. Removed by "Never touch my clipboard" (JT-INS-05) |
| 4 | Set-text | Rungs 2 and 3 sent nothing or are proven not to have arrived, and the text box is **proven empty** | Never used to splice into a draft. One look at the box before it, to prove it empty, and always one after it |
| 5 | **Kept** | Nothing above could write | — |

Key events are not in the ladder; only a compatibility-pack entry can name them.

**Steps**

1. **Warn first** (JT-INS-08). Where the learned profile or the compatibility pack says text will be kept, Ready carries the *will be kept* badge before the user speaks and offers the Just Talk keyboard.
2. **Check the binding** (JT-INS-02). Same text box: go on. Changed, or not sure: "Insert here?" None has focus: Kept.
3. **Choose the rung** from the profile for this app and kind of text box (JT-INS-04). With none, the Bead starts at rung 2. After three dictations in a row † that the app gave no sign of because it had replaced its text box, the next one starts at rung 3, announced as always. The user can override it per app.
4. **Write once.** Another rung is tried only if nothing was sent, or after proof that the first write did not arrive.
5. **Verify.** *Inserted* needs the app's own signal: a text-changed event whose added-character count matches while the binding holds, or a separate read of the screen that finds the new text. In the Just Talk keyboard, the editor's report that the cursor moved by the expected length, with a matching read, counts too. Reading back through the connection that wrote is never proof by itself. The reads are of the *Landing check* class and go in the Access log (from M1b): up to 40 characters each side of the caret, which includes the text Just Talk has just typed. The same read proves a text box unchanged before Undo and before *Kept*. A look at the whole text box happens only once for a write if the app sends no sign, once before and always once after rung 4, and once for Insert again; everything but those characters is dropped at once.
6. **Show the outcome** (R6).
   - **Inserted:** Undo, which acts at once, and More. After a Rewrite or Custom Mode the strip also holds **Original**, one tap; after Tidy or Exact it is under More. One caption line under them says where the speech was handled ("On this phone") or, in its place, makes one offer (F-09). Readouts such as word count and time are separate and off by default. More also holds Copy and the text with removed words struck through (tap one to restore it). From M2 it is the full Fix card, with Try another Mode and doubtful words (F-06).
   - **Check it:** "Not there?" **Insert again** · Copy, and "Sent to ‹app›. It did not confirm."
   - **Kept:** "Kept for you", one reason, the text, one main button for its cause (copy.md §4.9: **Copy**, unless the cause names Insert here, as when the focus moved), the other two of Copy, Insert here and Retry, "Also in History". While it says "Tap a text box first", a tap on a text box does not fold it.

   A strip folds on the next touch in the app or after 10 s (longer if the system accessibility timeout says so). Its actions stay in More and the accessibility actions until the next dictation that ends with an outcome (R9).

   **Ready to insert** (M2) is an optional review step before any of this, off by default: it names the app, shows the text and offers **Insert** · Keep talking · Original or tidied · Cancel. Close and a tap outside do the same as Cancel: nothing is typed, and the words stay recoverable for 24 hours. It waits for Insert, except where a Mode or rule presses send: there a visible countdown may finish it, but never in the Accessible set-up or while an assistive service runs. *Kept* offers Keep talking under More.
7. **Record.** History gets the outcome and the Receipt; the profile and Health's three counts are updated.

**Undo** (JT-INS-06) follows an Inserted outcome. A fresh read goes back over all the text Just Talk typed, and nothing else beyond the 40 characters each side. If that text is unchanged at the caret, Undo deletes exactly that, whether or not it can be selected first, and restores any selection it replaced, which is held on the phone until the next dictation that ends with an outcome. Otherwise it changes nothing and says why.

**Original, Try another Mode and a fix** (F-06, F-08) make the same read first, with the same refusals. In an editor that ignores text selection they remove the insertion the way Undo does and type the new text, as one step that Undo can take back.

**The Kept card.** **Insert here** binds to the text box focused now and runs the ladder from the top. **Retry** repeats in the original text box and once ignores the profile. **Copy** works even with "Never touch my clipboard" on.

**Success criteria**

- **S1** T3: in the 50 most-used apps (not counting those where a shipped rule hides the Bead) every dictation ends Inserted, Check it or Kept, the fiftieth message in one open chat and a 20-minute dictation included; none lost, none duplicated; the three rates are reported.
- **S2** With "sent, no signal" injected at each rung, the outcome is Check it and exactly one write is logged.
- **S3** In a log audit, every Inserted outcome has the app's own signal recorded, and its kind.
- **S4** Where rung 2 works, the clipboard is unchanged after 100 dictations on default settings.
- **S5** Every use of rung 3 is announced, marks the clip sensitive and clears it.
- **S6** Undo in an unchanged text box restores it exactly, a replaced selection included. In a changed one it alters nothing and gives the reason.
- **S7** With the caret in the middle of a draft, nothing outside the insertion point or selection changes.
- **S8** Health's three counts equal those in History.
- **S9** Where the profile says keep-only, the badge is on screen before the first audio frame.
- **S10** No verdict comes later than 1 s, and the text is never held back to wait for one.
- **S11** After a dictation that ends Inserted, a session without an outcome (opened and dropped, no words, nothing left to insert) leaves Undo and More working on the inserted text.
- **S12** Without press send, *Ready to insert* stays on screen until the user answers.
- **S13** In an app where an App Rule hides the Bead, a dictation started from the tile ends Kept with Copy, and the Access log holds no read there.
- **S14** With no text box focused at the end, one tap on a text box and one on Insert here puts the text in.

**Failure branches**

| # | Trigger | What the user sees | Where the words are |
|---|---|---|---|
| X1 | Focus moved to another text box or app | Kept card titled "Insert here?" **Insert here** · Copy · Retry | History; in the text box after Insert here |
| X2 | No text box has focus at the end | Kept: "There was nowhere to put this." **Copy** · Insert here · Retry. Insert here waits: "Tap a text box first". The card stays open while the user taps one, and Insert here then works | History |
| X3 | Rung 2 has no connection | Nothing yet; the next allowed rung runs | — |
| X4 | Text was sent and nothing confirms it (terminals, some web pages, self-drawn text boxes) | Check it. Never a second write by itself | Probably the text box; History |
| X5 | Rung 3 was used | Second row: "Used the clipboard. What you had copied was replaced." Android also shows its own notice | Text box; History |
| X6 | The clipboard is not allowed and rung 2 could not write | Kept: "‹App› didn't accept typed text, and pasting is switched off." | History |
| X7 | The app altered the text as it arrived (autocorrect, trimming) | Inserted if the text is there though altered. HistoryDetail shows both | Text box; History |
| X8 | The text box changed before Undo | "Can't undo: the text was changed after it was inserted." Copy and Original remain | Unchanged |
| X9 | Keep-only profile, and the user dictates anyway | Kept: "‹App› doesn't let Just Talk type here." | History. Retry runs the ladder once |
| X10 | Insert again, though the text had arrived | The read is repeated first. If the text is there, nothing is written and the outcome becomes Inserted. If it is not, or nothing can tell, the user is believed: the next allowed rung runs (paste, announced). If none is left, the text goes in once more the same way, after a warning that it may then be there twice | Text box; History |
| X11 | *Landing check* is switched off | Spacing and capitals are not adjusted. A text-changed event can still confirm Inserted, but more dictations end Check it, and Undo, Original, Try another Mode and a fix cannot change the text box, because each needs a read. Settings says so at the switch | Text box; History |
| X12 | The Mode or rule presses send | *Ready to insert* is on by itself (§10.4), and a visible countdown may finish it, except in the Accessible set-up or while an assistive service runs. Send is pressed only after Inserted, never after Check it or Kept, in a dictation another app started or stopped, or after a hook changed the text | Text box |
| X13 | The user's keyboard was composing a word | That word is finished and the dictation follows it; the Joiner sets the space | Text box |
| X14 | A new dictation starts while a strip shows | The strip goes. Its actions stay in More and the accessibility actions until a dictation ends with an outcome; one that ends without an outcome leaves them as they were | After that, History |
| X15 | Line breaks in a terminal or other key-driven screen | They are held back unless a rule allows them, because a line break can run a command (JT-INS-10) | Text box, on one line |
| X16 | Very long text goes in as several writes, and one is not confirmed | The rest is Kept, and the card says which part arrived | Part in the text box; all in History |
| X17 | The app has marked the text box as sensitive to accessibility tools (Bead only: the keyboard cannot see the mark) | In any app where an App Rule hides the Bead (R13, X18), banking, payment and password-manager apps included, nothing is written: Kept. Elsewhere there is one write, which ends Check it | In those apps the card, and History if it is kept for that app. Elsewhere History, and probably the text box |
| X18 | The dictation was started from the tile, a key or automation (M3) in an app where an App Rule hides the Bead (R13) | The accessibility service reads and types nothing there, in any box, marked or not. Kept, with the reason, for example "Nothing was typed in ‹app›, because the Bead is hidden there: banking app." **Copy**. Insert here and Retry are not offered while that app is in front | The card, and History if it is kept for that app |

### F-06 Fix a word and make it stick

**Brief:** §7.5 JT-FIX-01…03, JT-DICT-01, -02, -04. **Ships:** M2. From M1b, More already holds the struck-through words, Original and Copy.
**Must not repeat** (brief §1 item 4; §2.11): names and numbers wrong again and again, with no way on the phone to correct once and be done.
**Artboards:** BeadDone → BeadFix → BeadFixed; History → HistoryDetail; Words; Stats.
**Taps:** counted 3 (More beside Undo, the word, a correction), plus 1 to make it stick.

```mermaid
flowchart TD
    A["Inserted. Tap More beside Undo"] --> B["Fix card: doubtful words are underlined"]
    B --> C["Tap a word. Its slice of audio plays"]
    C --> D{"Which correction?"}
    D -- "The other engine's version" --> E["Replacement chosen"]
    D -- "A near match from Words" --> E
    D -- "Hold and say just that word again" --> E
    D -- "Spell it, in a half-sheet" --> E
    E --> F{"Is the text box unchanged since?"}
    F -- "Yes" --> G["Replaced there, through the same verified insertion"]
    F -- "No" --> H["Fixed in History only. The card says why and offers Copy"]
    G --> I{"Always write it this way?"}
    H --> I
    I -- "Tapped" --> J["Saved to Words: everywhere, this Mode or this app"]
    I -- "Ignored" --> K["This dictation only"]
```

**Steps**

1. **Mark.** Doubtful words are underlined on the Fix card, in Live text and in History. Doubt comes from disagreement between the live and final engines, and from engine confidence where there is one. Any word can be tapped; the underline only says where to look first.
2. **Hear.** The card plays that word's slice. Without word timing it plays the phrase around it and says so (`speech-pipeline.md` §8).
3. **Choose:** the other engine's version; a near match from Words; hold to say just that word again; or spell it. Spelling needs a keyboard, so it opens a half-sheet that takes focus (R11).
4. **Apply.** If the text box is unchanged, the word is replaced through the same verified insertion, with the same three outcomes. Just Talk first reads back what it typed (F-05, Undo). The word is found by its recorded position, never by searching. If the text box changed, only History is corrected. The card then reads "Fixed in ‹app› · Undo", or says that only History was fixed (X5).
5. **Make it stick.** "Always write it this way" saves a *replacement* (heard → written) when the heard form is known, otherwise a *term*. Scope defaults to everywhere. It then works in three layers: recogniser biasing, deterministic replacement, clean-up hints.
6. **Count.** Stats records fixes beside Undo and Original, per engine.

**Success criteria**

- **S1** On the fixed clip set, tapping an underlined word plays audio that contains it. How many words are marked, and how many must be right, are set in `speech-pipeline.md` §8.
- **S2** After "Always write it this way", re-running the clip on the same engine writes the corrected form. A *replacement* holds on every engine.
- **S3** A fix applied in the text box changes no other character.
- **S4** With the text box changed after insertion, the fix never touches it.
- **S5** The whole flow completes in aeroplane mode on the default engine.
- **S6** Every action on the card is reachable with TalkBack and Switch Access, and none leaves on a timer.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | No word is doubtful | No underlines; words can still be tapped | — |
| X2 | Only one engine ran | No "other version"; the other choices remain | Doubt then comes from engine confidence alone, and Engines says so (`speech-pipeline.md` §8) |
| X3 | No audio was kept ("keep nothing", or it has expired) | "No recording was kept for this one." Say again and spell remain | — |
| X4 | The strip has folded | More until the next dictation that ends with an outcome, then History | R9 |
| X5 | The text box changed since insertion | "The text has changed, so this was fixed in History only." **Copy** | — |
| X6 | "Say it again" hears nothing | The card stays as it was. No error | — |
| X7 | The fix is sent but not confirmed | Check it (F-05.X4) | — |
| X8 | The dictation was Check it or Kept | The fix applies to the History text; Insert again and Insert here use it | — |
| X9 | The engine can be biased with fewer words than Words holds | Words shows the number this engine uses; pinned terms go first | Beyond that number a term still fixes spelling and capitals when the word is heard right; a replacement always works. Biasing on the default model: spike S7 |
| X10 | Words already maps this differently | "Words already writes ‹x› as ‹y› in ‹scope›." **Replace it** · Keep both scopes | — |
| X11 | The word is also a snippet cue | A warning on saving. Both can stay | Cues are matched against the words as heard, before replacements run |

### F-07 Cancel and recover

**Brief:** §6.1 principle 4, JT-CAP-09, §6.3. **Ships:** M1b.
**Must not repeat:** one slip of the thumb discarding a long dictation.
**Artboards:** Main, BeadHandsFree or BeadWorking → BeadCancelled → BeadWorking → BeadDone; History, HistoryDetail.
**Taps:** counted 1 to cancel, 2 when the session is over a minute; 1 to recover. **Time:** cancelled sessions stay 24 hours by default.

```mermaid
flowchart TD
    A["Listening, Paused or Working"] --> B["Cancel"]
    B --> C{"Has text already been sent?"}
    C -- "Yes" --> C2["Too late. The outcome stands and offers Undo: F-05"]
    C -- "No" --> D{"Longer than a minute?"}
    D -- "Yes" --> E["Microphone closes. Cancel it, or Keep going"]
    E -- "Keep going" --> F["Paused (or Working): Resume, Done"]
    E -- "Cancel it" --> G
    D -- "No" --> G{"Is 'keep nothing' on?"}
    G -- "No" --> H["Cancelled, Recover. In History for 24 h"]
    G -- "Yes" --> I["Cancelled and deleted"]
    H -- "Recover" --> J["Working, then insertion: F-05"]
    H -- "Ignored" --> K["History: Recover, Insert, Copy, Try another Mode"]
```

**Steps**

1. **Five routes to Cancel:** releasing a hold on the Cancel target; Cancel on the pill or, while Working, on the strip that a tap on the Bead opens; Cancel on the recording notification; the Cancel accessibility action; an external key set to Cancel. Cancel is offered while listening and working, never after text was sent.
2. **What it does.** The microphone closes (R4). Nothing is inserted. The journal keeps the audio and state.
3. **Over a minute** it asks for a confirming tap: **Cancel it** · **Keep going**. The microphone is already closed.
4. **Cancelled · Recover** shows for as long as Undo would (F-05 step 6). After that Recover is in More and the accessibility actions until the next dictation that ends with an outcome, and in History.
5. **Recover** goes on as if the session had been finished: Working, text stages, then F-05 with its binding check.
6. **Retention.** After 24 hours (default) audio and text are deleted. With "keep nothing" they are deleted at once and the strip says "Cancelled and deleted".

**Success criteria**

- **S1** After Cancel at any point before a write, the text box is unchanged.
- **S2** Recover in the same text box gives the text that finishing would have given on the same engine.
- **S3** A cancelled session is in History's Cancelled filter with its audio for 24 h (default) and absent after.
- **S4** With "keep nothing", no audio or text of the session is on storage one second after Cancel, and the strip said so.
- **S5** Cancelling a 61-second session without the confirming tap leaves it paused and recoverable.
- **S6** Killing the process straight after Cancel leaves the session in History, still Cancelled (F-15).

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Cancel arrives as the text is being sent | If the write went out: the outcome, with Undo. If not: Cancelled · Recover | The journal logs "send issued" before the write, so the two cannot be confused |
| X2 | Recover after moving to another text box | "Insert here?" (F-05.X1) | — |
| X3 | Recover after 24 h | The item is gone. The Cancelled filter states the rule: "Cancelled dictations are deleted after 24 hours. Change in Privacy and data." | — |
| X4 | "Still there?" cancelled the session | Cancelled · Recover, as above | F-04 step 5 |
| X5 | The engine fails on Recover | F-14 | The audio is still in the journal |

### F-08 Switch Mode or language and make it the rule

**Brief:** §6.3, JT-MODE-02, -03, -07, JT-TXT-01, JT-LANG-01, -04. **Ships:** M2.
**Must not repeat** (§2.14, §2.15): clean-up that cannot be turned down; no language switch where you dictate; a hidden Save button.
**Artboards:** BeadReady → BeadModes → BeadReady; BeadDone → BeadFix → BeadModes; BeadMore; AppRules, RuleEditor, Modes, ModeEditor, Languages, HistoryDetail.
**Taps:** counted 2 to switch once (chip, Mode); 3 to make it the rule (chip, Mode, Always); 3 after speaking (More, Try another Mode, then the Mode or language).
**Time:** T13: a first-time user makes one app use Word for word, unaided, within a minute.

```mermaid
flowchart TD
    A{"Before or after speaking?"}
    A -- "Before" --> B["Tap the Mode chip above the Ready Bead"]
    B --> D["Pick a Mode or a language"]
    D --> E{"How long?"}
    E -- "This once (preselected)" --> F["The next dictation only"]
    E -- "Until I leave" --> G["Until the user leaves the app"]
    E -- "Always" --> H["An App Rule for this app"]
    A -- "After" --> I["More beside Undo, Try another Mode"]
    I --> J["Pick a Mode or a language. Re-run without speaking again"]
    J --> K{"Is the text box unchanged?"}
    K -- "Yes" --> L["Replaced through verified insertion"]
    K -- "No" --> M["Kept: Insert here, Copy"]
    F --> N["Dictate: F-03 or F-04"]
    G --> N
    H --> N
```

**Steps**

1. **The chip** shows above the Ready Bead once two or more Modes or languages are pinned: the Mode's glyph and, with more than one active language, the language. Otherwise the same list opens from More or the Switch Mode accessibility action.
2. **The list** is a half-sheet that never takes focus from the text box (R11), with up to five pinned Modes and up to three active languages. A Mode that would send audio or text off the phone carries the sending pip.
3. **How long:** This once (so picking a Mode and doing nothing else changes one dictation) · Until I leave · Always. The heading names the app: "Keep this choice in ‹app›".
4. **Always** writes an App Rule. One line confirms it, "‹Mode› is now the rule in ‹app› · Undo", and AppRules lists it with its reason ("You chose this on ‹date›").
5. **After speaking,** Try another Mode, which also offers another language, re-runs the dictation from its stored original or audio, and always with the Mode's language model if it has one, however short the take (JT-TXT-04). In the text box it replaces the earlier result only if nothing changed, after the same read as Undo (F-05). History has the same action for any dictation.
6. **How settings resolve** is JT-MODE-07; the Receipt can show "why these settings".

**Success criteria**

- **S1** "This once" changes exactly one dictation.
- **S2** "Until I leave" ends when another app comes to the front, and does not return with the user.
- **S3** "Always" makes one App Rule, shown with its reason, removable there and from the confirmation line.
- **S4** A switch never changes a red switch. If the Mode needs one a higher level forbids, it runs without it and the Receipt names that level.
- **S5** Try another Mode never leaves both versions in the text box.
- **S6** Every choice in the list is reachable by TalkBack and Switch Access.
- **S7** T13 passes with first-time users.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | The Mode needs a remote engine that this app, the Mode or the global setting forbids | Under the Mode: "Runs on this phone here: remote engines are off for ‹level›." | The chain falls to its local engine. No pip |
| X2 | The Mode needs a language model and none is set up | "Needs a language model" and **Set up**. Modes that work from rules alone stay available | What each built-in Mode does without a model: `modes-and-customization.md` §2.2 |
| X3 | The language has no model on this phone | "‹Language› needs a download (‹size›)." **Download** · Use ‹remote engine›. A model below the quality bar runs only if the user allows it, and its text is marked | The previous language stays until it is ready |
| X4 | No on-device engine handles this pair of languages | "Mixing ‹A› and ‹B› needs ‹engine›." (JT-LANG-04) | — |
| X5 | Try another Mode when no audio was kept | "No recording was kept, so this can only be re-cleaned, not re-heard." | The text stages re-run from the original |
| X6 | The Guard rejects the new Mode's output | F-14.X5 and X6 | — |
| X7 | "Always" meets an existing rule for the app | "Replaces your rule ‹name›. Undo" | The most specific match wins, setting by setting, and the list shows it |
| X8 | The chosen Mode presses send | Making the rule asks for that red switch by itself (R10) | — |
| X9 | The app ends the text box's input session while the list is open | Nothing, if it takes up input again; otherwise the Bead returns when the user taps the text box | The list itself never takes focus (R11) |

### F-09 A rule that proposes itself

**Brief:** JT-MODE-08, P6, §10.4, §11.1. **Ships:** M2.
**Must not repeat** (brief §1 item 10; §2.7): per-app behaviour only for people who build a rule list by hand.
**Artboards:** BeadDone, BeadModes, BeadMove or BeadHide → AppRules.
**Taps:** counted 1 (Yes). **Trigger:** three repeats of the same action in one app.

```mermaid
flowchart TD
    A["The user repeats a counted action in an app"] --> B["A counter goes up. No content is stored"]
    B --> C{"Third repeat here?"}
    C -- "No" --> A
    C -- "Yes" --> D["One line, once: Yes, Not now, Never ask"]
    D -- "Yes" --> E["App Rule, marked learned, with its reason and Undo"]
    D -- "Not now, or no answer" --> F["Counter resets. Asked again later"]
    D -- "Never ask" --> G["Never again for this app and this change"]
```

| Repeated action (three times in one app) | Draft line | The rule it writes |
|---|---|---|
| Chose Original | "Use Word for word in this app?" | Default Mode Word for word |
| Switched to Mode ‹M› | "Use ‹M› in this app?" | Default Mode ‹M› |
| Switched to language ‹L› | "Use ‹L› in this app?" | Language ‹L› |
| Removed the final full stop | "Leave off the final full stop in this app?" | No final full stop |
| Dragged the Bead from the same spot | "Keep the Bead here in this app?" | Per-app position |
| Hid the Bead for a while | "Always hide here?" | Hidden here. **A red switch** |

**Steps**

1. **Count.** An action, an app, a number; never words. Knowing which app is in front is a *Placement* read, so this works with *Context* off. Only hides that end by themselves count: "In this app" already hides the Bead there until the user brings it back. The window and thresholds are in `modes-and-customization.md` §8.2 (three repeats within the last 10 dictations and 30 days †).
2. **Offer once,** as one line in place of the usual caption under Undo, so there is still one passing element. An offer from dragging shows as a strip beside the Bead; one from hiding is on the Hide sheet itself.
3. **Answer.** Yes · Not now · Never ask. No answer counts as Not now; the offer can return after 30 days †.
4. **Yes** writes the rule and shows "Saved as a learned rule for ‹app› · Undo". AppRules marks it *learned*, with its reason ("You chose Original here 3 times").
5. **Red switches.** Only the hide proposal touches one. The Hide sheet it sits on lists the ways back, and the Yes is its confirmation (R10). No proposal ever offers to press send, use a remote engine or read context.

**Shipped Mode rules** by kind of app are offered the same way, not switched on: once, after the first dictation in such an app, "Use Message in messaging apps?" (§8).

**Success criteria**

- **S1** The third repeat produces exactly one line; the first and second none.
- **S2** After 50 dictations with proposals on, storage holds counters only.
- **S3** An accepted rule takes effect on the next dictation there, and Undo restores the earlier behaviour.
- **S4** After "Never ask", ten more repeats of that action in that app produce no line.
- **S5** A proposal never appears while the microphone is open, and never as a notification or a pop-up.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | The final full stop was removed by typing | Counted only while the *Learning window* is on (off by default, JT-DICT-03) | Otherwise nothing is noticed, and this proposal never appears |
| X2 | A rule already sets the same thing | No proposal | — |
| X3 | The learned rule turns out wrong | More › "Settings for this app" opens it with **Remove** | — |
| X4 | The user wants none of this | One switch in Modes turns proposals off and deletes the counters | — |

### F-10 Edit by voice

**Brief:** JT-EDIT-01…06, JT-TXT-03, JT-SRF-08. **Ships:** M2, from the Bead and from the selection menu.
**Must not repeat** (§2.11): voice editing of selected text missing on the phone.
**Artboards:** BeadMore → BeadEdit → BeadDone; SystemSurfaces (selection menu); AccessLog; Engines.
**Taps:** counted, after selecting text in the app: 4–5 from the Bead (the Bead, More, Edit by voice, Done unless finished by voice or a pause, Apply); 2–3 from the selection menu (the action, Done, Apply), plus the menu's overflow where the app hides it there.

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant A as Host app
    participant B as Bead or selection action
    participant M as Language model
    U->>A: Select text
    U->>B: Edit by voice, or Edit with Just Talk
    alt No language model is set up
        B-->>U: Editing needs a language model. Here are the choices
    else A model is available
        B->>A: Read the selection (from the Bead only)
        Note over B,A: A Context read, in the Access log
        U->>B: Say the change, or tap a Mode
        B->>M: Selection and instruction
        M-->>B: Edited text
        B-->>U: Diff card with Apply, Try again, Cancel
        alt Apply
            B->>A: Replace the selection through verified insertion
            B-->>U: Outcome and Undo. Then: Always do this?
        else Try again
            U->>B: Say it differently
        else Cancel
            B-->>U: Nothing changed
        end
    end
```

**Steps**

1. **Enter.** From the Bead: tap, More, Edit by voice (opening More drops a session in which nothing was said). From any app that shows Android's standard selection menu: "Edit with Just Talk", which needs no accessibility access and works on Android 10+. With no selection, Edit works on the last dictation.
2. **No model?** The user is told before speaking, with the choices (X1).
3. **Read the selection.** From the Bead this is a *Context* read. From the selection menu the app hands the text over and nothing is read. Choosing Edit, Ask or Apply a Mode on a selection is consent to send that selection, unless a rule, "offline only" or managed configuration forbids it; before an engine's first use the card names the destination (JT-EDIT-04).
4. **Say the change,** or tap a Mode to apply it to the selection with no speech (JT-EDIT-05). Only Edit and Ask follow an instruction found in speech.
5. **Diff card.** Before and after, with changed numbers, names and negations highlighted: **Apply** · Try again · Cancel. It is a card and does not cover the selected text. Text too long for it opens in a half-sheet.
6. **Apply** replaces the selection through the verified insertion of F-05, or returns the text to the app from the selection menu. **Undo** restores the original while the text box is unchanged.
7. **Make it stick** (JT-EDIT-06). "Always do this" shows the dictionary rule or Mode instruction it would save, and saves it only when confirmed.

**Ask** (JT-EDIT-03) is beside Edit by voice in More and shares its entry points and X1, X2 and X8. Its answer opens in a card with Insert · Copy · Dismiss (a long one in a half-sheet), can hand off to the phone's search app, and never inserts by itself.

**Success criteria**

- **S1** Nothing in the host app changes before Apply.
- **S2** Apply replaces exactly the selected range.
- **S3** Each edit from the Bead adds one Access log entry naming the app, the class and the reason; one from the selection menu adds none.
- **S4** With no model set up, the user is told before the microphone opens, and nothing leaves the phone.
- **S5** Where remote engines are off for this app, the selection stays on the phone. The destination was named before each engine's first use, and the Receipt of an edit that was sent lists exactly what was sent.
- **S6** Undo after Apply restores the original exactly.
- **S7** "Delete the last sentence", dictated normally, is written as text.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | No language model is set up | "Editing needs a language model." On this phone (where it can run one) · your key (F-16) | JT-EDIT-04 |
| X2 | The only model is remote and a rule keeps this app on the phone | "‹App› is set to keep text on this phone." **Allow for this app** · Cancel | The rule wins over the choice of Edit. Allow changes the rule: a red switch, confirmed by itself. If "offline only" or managed configuration forbids it, the card says so and has no Allow |
| X3 | Nothing is selected and there is no last dictation | "Select some text first." | — |
| X4 | The selection cannot be read (PC-36) | "Just Talk can't read the selection in ‹app›. Use Edit with Just Talk in the selection menu, or copy the text." | — |
| X5 | The app ended the text box's input session while the card was open | Nothing, if the same text box takes up input again; otherwise "Insert here?" or Kept | The card and its half-sheet never take focus (R11) |
| X6 | The text changed while the card was open | **Copy** in place of Apply: "The text has changed since you selected it." | — |
| X7 | The selection is read-only (PC-40) | **Copy** in place of Apply | — |
| X8 | The model times out, fails, or its answer fails a check | "‹Engine› didn't answer", or why the answer was refused. **Try again** · Cancel | Nothing changed |
| X9 | The model returns the same text | "No change." **Try again** | — |
| X10 | Apply is sent but not confirmed | Check it (F-05.X4) | — |

### F-11 The Just Talk keyboard loop

**Brief:** §5, JT-SRF-02, -03, -05, JT-REL-06, §7.4 rung 1, D17. **Ships:** M1a; the tile entry M1b; the App Rule M2.
**Who walks it:** anyone without the Bead: Android 10–12, Advanced Protection, a work profile, a strict finance app, Bank mode, or accessibility access declined. It is a fallback, not an equal.
**Must not repeat** (§2.12, §2.13, §2.19): a dead overlay that means no dictation.
**Artboards:** Keyboard; KeyboardListening; Capture; SystemSurfaces; WaysIn; AppRules; Notes.
**Taps:** target 2 in (to be confirmed by spike S9), 0 out. From the tile: 3 in, or 2 if it is set to open the keyboard picker. Counted for one dictation: 2 in, 1 to start, 0–1 to finish, 0 out. If two taps in cannot be met on the common keyboards, a typing keyboard moves up the roadmap (D17).

```mermaid
flowchart TD
    A["A text box is focused. The user's own keyboard shows"] --> B{"How does the user get in?"}
    B -- "Microphone key on their keyboard, if it finds ours first: one tap" --> J["Just Talk keyboard opens"]
    B -- "System keyboard-switch key" --> P["System keyboard picker"]
    B -- "Tile, where the Bead cannot type" --> T{"Without the Bead, the tile opens"}
    T -- "The recorder (default)" --> C["The capture screen records at once. The words go to the clipboard and History"]
    C -- "Use the Just Talk keyboard" --> P
    T -- "The keyboard picker, through a small Just Talk window" --> P
    P -- "Pick Just Talk keyboard" --> J
    J --> M{"Masked password or one-time-code text box?"}
    M -- "Yes" --> M2["No microphone control. One key: back to your keyboard"]
    M -- "No" --> L["Tap to talk. Words appear in the text box as you speak"]
    L --> D["Tap again, 'finish dictation', or auto-finish"]
    D --> R["Rung 1: the final text replaces the live text"]
    R --> O{"Outcome"}
    O -- "Inserted" --> S{"Is 'Stay' on?"}
    S -- "No" --> H["Undo for 3 s, then hands back by itself. The text is in History"]
    S -- "Yes" --> L2["Stays, with Undo and editing keys"]
    O -- "Check it or Kept" --> K["Stays until the user acts"]
```

**Steps**

1. **Get in.** (a) The system keyboard-switch key, then pick Just Talk keyboard. (b) The tile (M1b), where the Bead cannot type: Android 10–12, the Bead never set up or blocked by Advanced Protection or an administrator, or "I don't need the Bead". A tap opens the capture screen, which records at once; the words go to the clipboard and History, and from M2 to Notes too. Its text button **Use the Just Talk keyboard** opens Android's keyboard picker; then pick: three taps. The button closes the microphone first: a recording in which nothing was said is dropped, and one with words is finished as with Done. Settings › Ways in has one setting for this, "Without the Bead, the tile opens": *The recorder* (default) · *The keyboard picker*. With the second, the tile opens a small Just Talk window, which opens the picker as soon as it has the focus, and nothing is recorded; then pick: two taps. With the Bead on, a tap on the tile starts a dictation instead (F-04). Otherwise, if Android has switched the Bead off, it opens the fix (F-12), and in Bank mode the way back (F-13). On a locked phone every tap on the tile asks for the unlock first, and nothing is recorded before that **[spike S3]**. Android ignores a request that comes from the tile itself **[source]** (PC-19). (c) The microphone key of a keyboard that supports voice keyboards: one tap. Just Talk registers as a voice keyboard, and the key opens the first one that keyboard finds. If the phone's own voice typing is on, it often opens that instead (X12). Gboard and Samsung Keyboard are reported not to hand over (research 08 log 30, from another project's README; spike S9).
2. **On it:** the Bead, with level and timer: tap it to start and again to finish; Cancel, in the place of the Undo key while listening; a key back to your keyboard, always visible; delete, new line, cursor movement, common punctuation and Undo; the Mode chip (M2); and, where the Bead was set up and is now off, the banner of F-12.
3. **Speak.** One tap starts. Live text is true live text: words are composed in the text box itself and corrected in place.
4. **Finish** with a second tap on the Bead, "finish dictation" or auto-finish. The final text replaces the live text through the keyboard's own connection. The editor's report that the cursor moved by the expected length, with a matching read, makes it Inserted without accessibility access; otherwise Check it.
5. **Get out.** The keyboard hands back by itself 3 s † after *Inserted* (`switchToPreviousInputMethod()` **[source]**, PC-18). After *Check it* or *Kept* it stays until the user acts, so that the buttons work. The system accessibility timeout lengthens the 3 s. "Stay" keeps the keyboard open for long sessions; it is on in the Accessible set-up and while an assistive service runs.
6. **Undo** shows until the hand-back. After that nothing of ours is attached to the text box, so Undo is gone. The text is in History, and the notification offers Insert last and Copy last (M1b).

**The App Rule "use the Just Talk keyboard here"** hides the Bead in that app and offers the switch. It does not change the keyboard by itself, and it does not satisfy a banking app: only Bank mode does (F-13).

**Success criteria**

- **S1** On each reference phone, the Just Talk keyboard is on screen within two taps by at least one route of step 1.
- **S2** With "Stay" off and the default accessibility timeout, the keyboard hands back 3 s † after *Inserted* with no touch, and the previous one shows within another 500 ms † (spike S9). After *Check it* or *Kept* it never leaves by itself.
- **S3** Text appears in the text box while speaking; after the finish it holds the final text once, with nothing left over.
- **S4** The whole flow works with the accessibility service off, and on Android 10.
- **S5** With "Stay" on, five dictations in a row need one tap each to start and none to return.
- **S6** In a masked text box there is no microphone control and nothing is recorded (R12).
- **S7** Every dictation is in History, from M1b with a Receipt naming rung 1.
- **S8** On Android 10–12, a tap on the tile records at once and the words are on the clipboard and in History. With *The keyboard picker* chosen, the same tap opens the picker and records nothing. Once picked, by either way, the Just Talk keyboard types into the text box the user came from.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | The phone shows no keyboard-switch key | Where the Bead cannot type, Practice and WaysIn show the tile route; otherwise the path in Settings (F-02.X2) | Spike S9 |
| X2 | The text box does not get its focus and keyboard back after the capture screen or the tile's window | The user taps the text box again | One more tap: four from the recorder, three from the picker. Spike S9 |
| X3 | The Just Talk keyboard is not switched on | WaysIn, at the keyboard stage | F-01 step 6 |
| X4 | The microphone permission is missing | "Just Talk needs the microphone." **Turn on** | — |
| X5 | The hand-back does nothing (no previous keyboard known) | The keyboard stays; its back key opens the picker | Spike S9 |
| X6 | A masked text box | "Just Talk doesn't dictate into password boxes." Back key only | R12 |
| X7 | The text box goes away while listening | The keyboard closes with it. The recording notification becomes "Kept" with Insert last · Copy last | History. With the Bead off, Insert last goes to the clipboard |
| X8 | The user picks another keyboard mid-dictation | The recorder stops and the words are Kept | The connection belonged to the keyboard that left |
| X9 | The user wants to type a word | The back key works at any time; a running session is Kept, as X8 | — |
| X10 | The engine fails or the process is killed | F-14, F-15 | — |
| X11 | A bank objects to this keyboard | The bank's own message. If it minds the keyboard being *selected*, the hand-back helps; two reports say *enabled* was enough (research 11 §3.5), and then only switching the keyboard off does | F-13.X2 |
| X12 | The microphone key opens the phone's own voice typing | That keyboard. First run and WaysIn say: "Your keyboard's microphone key opens the first voice keyboard it finds. If the phone's own voice typing opens instead, switch that off in the keyboard list." | Routes (a) and (b) are not affected |

### F-12 The phone switches the Bead off

**Brief:** §6.2, JT-REL-01, -02, -04, -06, -07, -08, -10. **Ships:** M1b. Detection, wording and thresholds: [`reliability-health.md`](../architecture/reliability-health.md) §2–§7.
**Must not repeat** (§2.2): the button gone with no warning; the user left to find out why; "something isn't right".
**Artboards:** BeadOffApp; BeadOff (the explainer); SystemSurfaces; Keyboard (banner); Home; HealthFix; Health; FindSwitch; KeepAwake; BeadHide.
**Taps:** counted 1 press where Android's shortcut is set up; otherwise 4–6: the surface that reports it (1), then the system screen (3–5, by maker). An app cannot switch its own service on.
**Time:** T11: seven days without opening the app, and the Bead is there or the user was told.

With its service off, the Bead cannot report this. The surfaces the user opens must say it.

```mermaid
flowchart TD
    C{"What happened?"}
    C -- "Process killed, reboot, app update, or a swipe from Recents that is no force stop" --> R["Android binds the service again. The Bead returns by itself"]
    C -- "Access switched off while the app is alive" --> N["Notice at once: Just Talk was switched off"]
    C -- "Force stop" --> Z["No Just Talk code runs. No notice is possible"]
    C -- "Advanced Protection turned on" --> AP["The reason, and the Just Talk keyboard. No fix button"]
    N --> W{"What does the user open?"}
    Z --> W
    W -- "The app" --> HM["The Bead is off, full screen"]
    W -- "Tile, where Android still runs it" --> T["Off, tap to fix. Beside it: Dictate to clipboard"]
    W -- "Just Talk keyboard, likewise" --> KB["The Bead is off. Fix it"]
    W -- "The notice" --> HL
    HM --> HL["The cause, if Android recorded one. Button: Open settings"]
    T --> HL
    KB --> HL
    HL --> SH{"Is Android's shortcut set to Just Talk?"}
    SH -- "Yes" --> SC["Hold both volume keys, or the gesture in use"]
    SH -- "No" --> SYS["Accessibility settings, with a picture. The shortcut is offered"]
    SC --> BK["The Bead is back, shown over the practice box"]
    SYS --> BK
    BK --> KA["Prevention card, if this maker's steps are not done"]
```

Every cause, how it is detected and what Android does is in `reliability-health.md` §2. Three things decide this flow:

- After a plain process kill, a reboot, an app update, or a swipe from Recents that the phone does not treat as a force stop, Android binds the service again and there is nothing to tell. Read in AOSP 14; makers' builds **[spike S4]** (PC-25). A cut-off dictation follows F-15.
- A force stop takes the service off the enabled list **[source]** (PC-24), and no notice is possible. Whether the tile and the keyboard banner still work afterwards is **[spike S4]** (PC-26).
- Advanced Protection on Android 17 blocks services like this one **[vendor]** (excerpt) and removes a grant that exists. Switching it off does not bring the grant back. Both are read in a 17-based source, behind a flag **[source]**; shipped phones are **[spike S4]** (PC-30).

**Not off, though it can look that way.** No surface may use the word "off" alone for these. Bank mode is the user's own switch, so it says "off for your bank".

| State | Tile says | Way back |
|---|---|---|
| Hidden by a rule | "Hidden here because: banking app". For a bank the panel adds "If it refuses to open, use Bank mode." | From M2, "Settings for this app": the app's own page, which offers shown, tab or never. Showing it in a banking, payment or password-manager app asks first |
| Hidden with "In this app" | "Hidden here because: your rule for ‹app›" | Until the user brings it back: the tile's panel or Health; from M2 also the app's page. `SHOW` from another app (M3) cannot end it |
| Hidden for a while | "Hidden until 15:20" | The tile's panel; the silent "Hidden until 15:20 · Bring back" notification; Health; an app shortcut; from M2 a shake, if switched on in Bead › Gestures (off by default) |
| Only when I call it, or only in chosen apps | "Tap to dictate" | Tile |
| Paused (JT-PRIV-08) | "Paused" | Resume, by a tap on the tile (which records nothing), on its panel, in Privacy or on Home |
| Bank mode | "Off for your bank" | F-13 |
| Switched on, but not running | "Not running, tap to fix" | Switch it off and on again |
| Android 10–12; blocked by Advanced Protection or an administrator | No status; a tap opens the capture screen or, if chosen, the keyboard picker (F-11 step 1) | Just Talk keyboard (F-02, F-11) |

**Steps to get back**

1. **Any reporting surface** leads to the same guided fix. On the tile, **Dictate to clipboard** is beside it. Someone who has said "I don't need the Bead" is not asked again: a tap on the tile opens the capture screen, which records at once, or the keyboard picker if they chose that (F-11 step 1), and Home drops the line.
2. **The cause, in one sentence.** Recorded: "Just Talk was stopped on Tuesday at 14:02 and its accessibility access was switched off." Not recorded: "Just Talk's accessibility access is off. Android did not record why." The phone is blamed only when a record says so.
3. **One button, "Open settings".** The shortcut comes first if it is set up ("Hold both volume keys", or the gesture the user chose); Android then turns the service on with no consent dialog **[source]** (research 11 §5). Otherwise accessibility settings, with a picture of the main switch, and an offer to set the shortcut up for next time. The traps of F-01 (X9 to X12) apply.
4. **Return.** The app comes back by itself and shows the Bead over the practice box. Health's self-test is offered, not forced.
5. **Prevention.** If the phone was the cause and this maker's steps are not done, the card follows. Each step reads *Detected*, *You marked this done*, *To do* or, once the system has been updated, *Check again after the update*.
6. **The Disclosure is not repeated,** because nothing about what is read has changed. Whether Google Play expects consent again is part of spike S1.

**Success criteria**

- **S1** After a force stop, the app's first screen says the Bead is off and leads to the fix, unless the user has said they do not need the Bead. The tile and keyboard do the same on every phone where spike S4 shows they run.
- **S2** Switching the service off while the app is alive posts the notice within 2 s †.
- **S3** From any reporting surface the system screen is at most two taps away.
- **S4** With a recorded cause the sentence gives the day, the time and what was switched off. Without one it says Android did not record why. It never says "something went wrong", and nothing advises reinstalling the app.
- **S5** After a plain process kill the Bead is there at the next text box, with no user action.
- **S6** After a reboot and unlock, an app update or, where the phone does not treat it as a force stop, a swipe from Recents, the Bead appears at the first text box.
- **S7** Just Talk holds no permanent foreground service or notification to stay alive (JT-REL-03).
- **S8** Each state in the "not off" table shows its own wording.
- **S9** T11 passes on each reference phone, or its maker is named as a published exception.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Notifications are not allowed | No notice. Home, and the tile and keyboard where they run, still say it | Health lists it as recommended |
| X2 | Force stop | Nothing until a surface is opened. The prevention card says so in advance: "If your phone force-stops Just Talk, it cannot tell you until you open it." | No background check is relied on: research 08 §7.3 calls it not kill-proof |
| X3 | The tile was never added | The app icon remains. First run and Health offer to add the tile | — |
| X4 | A "not off" state is taken for a fault | Tile, Home and Health give the reason and the way back | — |
| X5 | It happens again without explanation (from the second time in 30 days †) | Health says how often, and recommends the Just Talk keyboard as the main way in on this phone | The Bead stays available |
| X6 | Advanced Protection | "Advanced Protection is on, and it blocks the Bead. The Just Talk keyboard still works." | Switching Advanced Protection off does not bring the grant back **[source]** (17-based): the user switches Just Talk on again |
| X7 | Work profile, restricted settings or a call | The matching sentence of F-01.X6, X9 or X12 | — |
| X8 | A system update reset the maker's settings | "A system update changed a battery setting." **Open Health** | KeepAwake |
| X9 | The service goes off during a dictation | The audio so far is in the journal | F-15 |
| X10 | A widget is the user's only surface (M3) | Nothing: on 15+ a force stop disables widgets | The app still says it |
| X11 | A setting cannot be detected as done | "You marked this done" | F-01.X16 |
| X12 | The shortcut is set up, so a deliberate press cannot be told from a revocation | The notice is silent and neutral, and names the shortcut the user set up: "Just Talk is off. Hold both volume keys to turn it back on." The guided screen asks "Didn't switch it off yourself?" · **It wasn't me** | JT-REL-07. That tap opens this maker's prevention card and counts the loss as unexplained (X5) |
| X13 | Just Talk crashed within two minutes † of starting, or three times in ten minutes | The Bead comes back with the default look and position until the user asks for their own | Safe start (JT-REL-10). After a second quick crash Android waits about 30 minutes before it starts the service again **[source]** (`reliability-health.md` §9) |

### F-13 Bank mode and the way back

**Brief:** §6.4, JT-REL-09, D20, D21. **Ships:** M1b from the tile's panel, an app shortcut and Health; the App Rule card M2. State, order and failure handling: [`reliability-health.md`](../architecture/reliability-health.md) §8.
**Must not repeat** (§2.10; research 11): "hide in this app" offered as the answer to a banking app that refuses to run.
**Artboards:** BankMode; SystemSurfaces; AppRules; BeadMore; BeadHide; FindSwitch; Health; Home; Keyboard.
**Taps:** target 1 on the control (§6.4). Counted from the tile: 2, because holding the tile opens its panel. Back: 1 press with Android's shortcut; 4–6 without it (as F-12).

Some banking and payment apps refuse to run while *any* app's accessibility service is on. They read the phone's list of enabled services **[source]** (PC-23), so hiding the Bead, excluding the app or using a work profile does not help. Which banks do this, and whether they then run, rests on reports: spike S10.

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant P as Tile panel, app shortcut, Health or rule card
    participant S as Just Talk service
    participant A as Android
    U->>P: Open ‹your bank› without Just Talk
    P->>S: Bank mode
    S->>S: Keep any session. Post the silent notice
    S->>A: Switch itself off
    A-->>P: The service has left the enabled list
    P->>A: Now open the bank
    U->>A: Later: Android's shortcut
    A->>S: Service on, with no consent dialog
    S-->>U: The Bead is back. Bank mode is cleared
```

**Steps**

1. **First use: set up the way back.** Just Talk offers to set up Android's **accessibility shortcut** (both volume keys, or a gesture), ending with a practice run, because the first volume-key use on a phone shows a system dialog **[source]** (research 11 §5). It never suggests a shortcut another service uses. "Not now" goes on; the way back is then Settings. If the tile is missing, it offers to add that too.
2. **Say it where the user looks first.** Hide… and Pause carry "Banks still see Just Talk. Use Bank mode." where a finance app is installed. The rule that hides the Bead in banking and payment apps (R13) says: "This does not stop a bank from refusing. Use Bank mode." "Settings for this app" and AppRules (M2) lead to Bank mode.
3. **Switch off, one tap.** Hold the tile to open its panel, or use the app shortcut or Health: *Bank mode*, whose sheet is titled "Switch off for your bank", or *Open ‹your bank› without Just Talk*, which opens the bank only once the service is off. Many of these apps check as they start.
4. **What the tap does.** A running session is Kept. If the Just Talk keyboard is selected, it hands back. The service switches itself off within 2 s † (`disableSelf()` **[source]**, PC-21). A silent notice says "The Bead is off for your bank" and shows the way back. The alarm of F-12 is never raised.
5. **While it is on,** the Just Talk keyboard and Notes keep working, and a tap on the tile leads back to switching Just Talk on.
6. **The way back.** Hold both volume keys, or use the gesture. The shortcut is also offered in the "Bead is off" guide and in Health. Without it: tile, notice, keyboard banner or Home, then the guided path in Settings. Nothing switches on by itself: Just Talk cannot do that, and with its service off it cannot see the user leave the bank.

**Three limits are stated,** and for a listed app before the Bead is first switched on (F-01.X17). A few banks also object to an unfamiliar keyboard being *enabled*, not only selected. One payment app, reported in India, stays blocked until the phone restarts. One South African bank is reported to look for the app being *installed*, which Bank mode cannot help. Copy never says a bank will accept Just Talk.

**Success criteria**

- **S1** One tap on the control removes Just Talk's service from Android's enabled list, and the Bead with it, within 2 s †.
- **S2** In Bank mode a dictation through the Just Talk keyboard reaches the text box, one in the app reaches History (Notes from M2), and a tap on the tile opens the way back instead of dictating.
- **S3** Entering Bank mode raises no "was switched off" notice and is not counted as a loss in Health.
- **S4** The tile, the keyboard banner and Home say the Bead is off for your bank, and each leads back.
- **S5** When the service connects again, the Bead is there and Bank mode is cleared with no further tap.
- **S6** Hide…, Pause and AppRules each say that hiding does not change what a bank can detect.
- **S7** With the shortcut set up and practised, coming back needs no trip through Settings on the phones where spike S4 shows it works.
- **S8** For each app in the bank matrix, the result with Bank mode on is recorded and published: reported, never promised.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Android does not switch the service off | "Android did not switch Just Talk off", and the settings screen | The notice is withdrawn and Bank mode is not claimed |
| X2 | The bank still refuses with the service off | "Just Talk's accessibility access is off. Something else on this phone may be the cause." For an app the matrix lists, its known limit is named: the keyboard, the restart, or the installation itself | — |
| X3 | The bank was opened first and has already refused. This can happen with any bank, listed or not | The bank's own message. The tile's panel and Health say "If it refuses to open, use Bank mode." where a shipped rule hides the Bead. Bank mode, then open it again; next time, *Open ‹your bank› without Just Talk* | — |
| X4 | The user forgets to switch back | The tile, the keyboard banner and Home keep saying it. There is no second notice | — |
| X5 | Notifications are not allowed | The other three surfaces carry it | — |
| X6 | A dictation is running | It is Kept; History has it | R2 |
| X7 | On the way back: a call, or restricted settings | F-01.X12, X9 | — |
| X8 | Android 10–12, Advanced Protection or a work profile | Bank mode is not offered: there is no service to switch off | F-11 |
| X9 | Several features share the shortcut | Android shows a chooser **[source]**; pick Just Talk | Set-up avoids this where it can |

### F-14 An engine fails or is slow

**Brief:** JT-ENG-02, -04, -07, -08, JT-CAP-03, §6.2, §7.3 step 6, §10.5. **Ships:** M1b for the local engine; remote engines and chains M2. Limits and order: [`speech-pipeline.md`](../architecture/speech-pipeline.md) §5.
**Must not repeat** (§2.3): recording refused without a connection; a spinner that never ends; words lost when the service did not answer.
**Artboards:** BeadWorking; BeadDone; BeadKept; BeadNeedsYou; HistoryDetail; Engines; Health.
**Taps:** counted 0 when the chain falls back by itself; 1 for "Use the on-device result now".
**Time (JT-ENG-02):** no connection within 3 s, or no answer within a settable limit (15 s by default), is a failure; the on-device offer appears after 2 s of Working. Rewrite has its own limit: 1.5 s on the phone, 3 s with your key, both adjustable.

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant B as Bead
    participant L as Engine on this phone
    participant R as Remote engine
    participant X as Text box
    U->>B: Press
    B->>B: Audio and state go to the journal
    B->>L: Audio. Always runs, if it covers the language
    B->>R: Open the connection at the press
    alt The remote engine answers in time
        R-->>B: Final text
    else Key refused, no connection in 3 s, or no answer in 15 s
        Note over B,R: Next step in the chain. The last is local, where one covers the language
        L-->>B: Final text
    else Still Working after 2 s
        B-->>U: Use the on-device result now
        U->>B: Tap
        L-->>B: This phone's own text, at Tidy
        B->>R: Cancel the request
    end
    B->>X: Insert once, F-05
    B-->>U: Outcome, and one line if an engine fell back
```

**What the user is told.** A fallback is one line on the strip already showing (R6). The sending pip stays only if audio or text did leave the phone. A cause that repeats until the user acts (key refused, no credit, model missing) raises Needs you **once until it is fixed**; one that may pass is said on the strip only.

**Success criteria**

- **S1** With a remote engine first and the network cut at the press, mid-utterance and at release, each dictation ends Inserted, Check it or Kept with the local engine's text, and the strip names the cause.
- **S2** In no injected failure is the user asked to speak again.
- **S3** With the remote engine delayed by 30 s, the offer appears at 2 s; one tap inserts once; nothing more is inserted when the late answer arrives.
- **S4** Killing the engine process during Working leaves the Bead on screen and Cancel responsive. The session completes after the restart, or ends as Problem with its audio in History.
- **S5** The Receipt of every degraded dictation lists the engines tried, the reason each was left, and where audio and text went.
- **S6** In a Transform Mode no untransformed text reaches the text box unless the user tapped "Use the on-device result now" or Insert here on the card of X5.
- **S7** Each message names one of the five parties of R8.
- **S8** A refused key produces one Needs you card across ten dictations, not ten.

**Failure branches**

| # | Trigger | What the user sees | Outcome | Party named |
|---|---|---|---|---|
| X1 | No network at the press, remote engine first | Nothing different while speaking; no pip. "Done on this phone: no connection." | As F-05 | The phone |
| X2 | The connection drops mid-dictation | "Done on this phone: ‹provider› stopped answering." The pip stays. The next step gets the whole recording from the journal | As F-05 | Your provider |
| X3 | The remote engine is slow after release | "‹Provider› is slow" · **Use the on-device result now**, with Cancel on a second row. The first inserts the phone's own text at Tidy, whatever the Mode | As F-05 | Your provider |
| X4 | The provider refuses the key, or reports no credit or a limit | The local result goes in with its line. Then, once: "‹Provider› did not accept your key." **Check the key** (F-16) | As F-05 | Your provider key |
| X5 | Clean-up fails, or the Guard rejects it, in a *Transform* Mode (Translate, Custom) | Kept card: "‹Mode› couldn't be applied: ‹reason›." **Copy** · Insert here, which puts in the Tidy text, labelled as not transformed · Retry. A changed number or name does not lead here: the text goes in with that word marked doubtful | Kept | Your provider, or Just Talk |
| X6 | The same in a *Faithful* Mode (Tidy, Rewrite) | The Tidy text is inserted; the Receipt is marked with the reason; nothing pops up | As F-05 | Your provider, or Just Talk |
| X7 | The engine process crashes | Working goes on; Cancel responds. It restarts once and re-runs from the journal. After a second crash: "Just Talk's speech engine stopped. What you said is safe." **Try again** · Open in History | Problem | Just Talk |
| X8 | The model file is missing or fails its check | The starter model serves the languages it covers, and a download is offered. Otherwise: "The speech model for ‹language› is missing." **Fix** | Problem, or as F-05 | Just Talk |
| X9 | Every engine in the chain fails | "Just Talk couldn't turn that into text. What you said is safe." **Try again** · Open in History | Problem | Just Talk |
| X10 | The phone's own recogniser stops (used only where it accepts our recording, and never with "offline only" on or in the offline edition) | The local engine re-runs it: "Done on this phone: the phone's speech service stopped." | As F-05 | The phone |
| X11 | The local engine is slow on a long dictation | Working, with Cancel. If the user leaves the text box, F-05 step 2 applies at the finish | As F-05 | — |
| X12 | A transform hook times out (M3) | The text is used as it was; the Receipt says a hook ran (§11.5) | As F-05 | The hook's app |
| X13 | No on-device engine covers the language well, and the remote one fails | Said before speaking: "Needs a connection." There is no live text. Afterwards: "‹Language› has no speech model on this phone. What you said is safe." **Try again** · Download ‹model›. A below-bar model runs only if allowed, and its text is marked | Problem | Your provider, or the phone |
| X14 | Rewrite passes its limit | The Tidy text goes in. A Rewrite that arrives late waits in History and is never swapped in by itself. The self-test says if this phone usually misses the limit, and suggests the user's key or Tidy | As F-05 | Your provider, or Just Talk |

### F-15 The process is killed mid-dictation

**Brief:** JT-CAP-03, JT-REL-05, JT-HIST, T2, JT-INS-01, -02. **Ships:** journal and recovery M1a; the card on the Bead M1b. States, order and retries: `reliability-health.md` §5.
**Must not repeat** (§2.1, §2.2): a dictation that vanishes with the service, with no trace.
**Artboards:** BeadKept; BeadNeedsYou; BeadCheckIt; Home; History; HistoryDetail; Health.
**Taps:** counted 1 (Insert here), once a text box is focused.
**Time:** a crash or kill costs at most the last second of audio.

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant B as Bead and service
    participant J as Journal
    participant A as Android
    participant H as History
    U->>B: Dictating
    B->>J: Audio and state, written as captured
    A-xB: Process killed
    alt Plain kill: the service stays enabled
        A->>B: Binds the service again
    else Force stop: the service is off
        U->>B: Opens the app, or a surface that still runs. F-12
    end
    B->>J: Is there an unfinished session?
    J-->>B: Audio to within a second, and the last state
    B->>B: Recognise on this phone, then Tidy at most
    B->>H: Entry marked Recovered
    alt A send had been issued before the kill
        B-->>U: Check it, with Insert again
    else Nothing was sent
        B-->>U: Kept, with Insert here and Copy
    end
```

What recovery does from each state the journal can hold is the table in `reliability-health.md` §5.

**Steps**

1. **While dictating** (R1). The journal records "send issued" before a rung sends.
2. **The kill.** After a plain kill Android binds the service again (PC-25 **[spike]**). After a force stop, code runs only when the user opens a surface (F-12).
3. **On start** Just Talk looks for unfinished sessions and recovers them, newest first, with an engine on this phone. Nothing goes to a remote engine, recogniser or language model until the user taps.
4. **Never insert by itself.** The binding died with the process. A recovered session is Kept; if a send had been issued without a verdict it is Check it and nothing is sent again (R3); a finished or cancelled one stays as it was.
5. **Where it shows.** The newest one opens one card at the Bead's next appearance: "Just Talk was stopped while you were talking. Here is what you said." **Insert here** · Copy. The others wait in History, marked "Recovered". After a force stop the app's first screen shows two things: the Bead is off, and the recovered dictation with Copy.
6. **The Receipt** says it was recovered, when, and the cause if Android recorded one. Try another Mode re-runs it at the Mode's own level.

**Success criteria**

- **S1** Across 100 dictations with the process killed at a random moment, every session is in History afterwards and its audio is at most one second short (T2).
- **S2** No recovered session reaches a text box without a tap.
- **S3** A session killed after "send issued" is never sent again automatically, and shows Check it.
- **S4** After a plain kill the card is on the Bead at the next text box, with no other action.
- **S5** After a force stop, opening the app shows both the Bead's state and the recovered dictation.
- **S6** A second kill during recovery leaves the session recoverable, with no duplicate in History.
- **S7** A session cancelled before the kill is still Cancelled.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | The kill fell inside the last second of speech | The card adds: "The last second may be missing." | — |
| X2 | The journal file is damaged | What can be read is recovered. If nothing can: "Just Talk couldn't recover this recording." | Problem; Report a problem |
| X3 | This maker's build does not bind the service again | As a force stop (F-12) | Spike S4 |
| X4 | No speech model is available | "Not transcribed yet" in History, with **Try again** | F-14.X8 |
| X5 | A 20-minute session is recovered | "Recovering ‹n› min of audio…" in History until the text is ready | — |
| X6 | "Keep nothing" is on | The recovered words are offered once first, then deleted | JT-CAP-03 |
| X7 | The phone restarted and is not yet unlocked | Recovery waits for the unlock | Background, research 08 §7.3 |
| X8 | Only the engine process died | The Bead never left: F-14.X7 | — |
| X9 | The user has moved to another app | Insert here binds to the text box focused now | F-05 |
| X10 | Recovery itself fails twice † | Problem: the audio can be played, with **Try again** by hand | Prevents a crash loop |
| X11 | No words were found | No card. If sound was heard, History says "No words found · Try again"; if nobody spoke, it has a quiet row | The audio is kept as in F-03 step 8 |

### F-16 Adding your own key

**Brief:** §7.2 "Your keys", JT-ENG-06, -08, JT-PRIV-01, -11, §11.1, §6.2. **Ships:** M2.
**Must not repeat** (§2.3, §2.5, §2.9): a mandatory account; speech that can go only to one company's servers; no word on where audio goes or how long it is kept.
**Artboards:** Settings → Engines; ModeEditor; Privacy.
**Taps:** counted 7–8 from Home: Settings, Engines and models, Add your own key, the provider, Paste, Test, Use it, confirm. Getting a key from the provider is outside the count.
**Time:** "one-minute key setup" (§7.2), measured here from "Add your own key" to a passed test with the key already copied.

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant E as Engines screen
    participant K as Android Keystore
    participant P as Provider
    U->>E: Add your own key, pick a provider
    E-->>U: Price, destination, the provider's retention
    U->>E: Paste the key, then Test
    E->>P: A built-in clip, with the key
    alt The provider accepts it
        P-->>E: Text and the round-trip time
        E->>K: Protect and store the key
        E-->>U: Works. Use it for which Modes?
        U->>E: Pick a Mode, confirm sending audio
        E-->>U: Chain for that Mode: provider first, this phone last
    else Refused, or not reached
        P-->>E: Error
        E-->>U: Who is responsible, and what to do. Nothing is switched on
    end
```

**Steps**

1. **Enter** from Settings › Engines and models, from a Mode's engine chain, or from any card that says an engine is needed (F-01 step 13, F-08.X2, F-10.X1). No Just Talk account is asked for at any point.
2. **Pick a provider,** or "Another address" for a server of your own. The list and its order are in `speech-pipeline.md` §4.7.
3. **Read before you paste.** The page states the price, the destination and the provider's own retention, plus: "Audio goes straight from this phone to ‹provider›. Just Talk has no server in between." It adds which Words go along as spelling hints: to a speech provider the pinned and recently used ones, to a language model only those that match, or nearly match, the take (JT-PRIV-11). A link opens the provider's page for creating a key.
4. **Paste.** One box with a **Paste** button; the key is masked once entered. "Another address" asks for the address, the key and the model name. Addresses use https, except a server on the local network, which gets a warning. On Android 17 and later, once the app targets that version, saving such an address raises Android's local-network permission **[source]** (17-based; `android-integration.md` §9).
5. **Test.** One button (recommended in research 09 §6.2). It sends a short clip that ships with the app, never the user's voice, and shows the text that came back and the round-trip time.
6. **Store.** The key is protected by the Android Keystore and is never in an export, pack, backup or diagnostics file (`data-privacy-security.md` §4).
7. **Switch it on, by itself** (R10): "Use ‹provider› for speech in ‹Mode›? What you dictate in this Mode will be sent to ‹provider›." **Turn on** · Not now. The chain holds up to three engines, the last on this phone where one covers the language. An App Rule or "offline only" can still forbid it, and the Receipt says which level did.
8. **Afterwards** the Receipt reads "Sent to ‹provider›", and Privacy lists the provider under "everything that can leave the phone".

**Success criteria**

- **S1** With a valid key on the clipboard, first-time users get from "Add your own key" to a passed test in under 60 s.
- **S2** The key is absent, in any readable form, from app storage, exports, backup, packs, logs, History and diagnostics.
- **S3** Price, destination and retention are on screen before the key can be entered.
- **S4** No request reaches the provider before Test, and the test carries only the built-in clip.
- **S5** No dictation leaves the phone until the confirmation of step 7; after it, each one that does shows the pip and a Receipt naming the provider.
- **S6** Network inspection shows requests going to the provider's host and to no Just Talk host.
- **S7** Removing the key deletes it, every chain that used it runs on the phone, and each affected Mode says so.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | The provider refuses the key | "‹Provider› did not accept your key." | Not stored; the text stays for correction |
| X2 | No network during the test | "No connection, so this key couldn't be tested." | It can be saved as "Not tested" and joins no chain until a test passes |
| X3 | No credit, or a limit | "‹Provider› says this key is over its limit or out of credit." | As X1 |
| X4 | The address does not answer | "Nothing answered at ‹address›." | — |
| X5 | It answers in a shape Just Talk cannot read | "‹Address› answered, but not in a format Just Talk understands." | — |
| X6 | The model name is unknown there | "‹Address› has no model called ‹name›." | — |
| X7 | "Offline only" is on | "Offline only is switched on. Turn it off to use ‹provider›." | A separate confirmation |
| X8 | Managed configuration allows on-device engines only (M3) | "Your organisation allows speech on this phone only." | §10.6 |
| X9 | The offline edition (M3) | "Your keys" is absent: that edition has no internet permission (D9) | — |
| X10 | The key is gone later (new phone, restore) | Engines shows "Add your ‹provider› key" with the button **Add key**, and "Dictation is running on this phone." It never says that the provider refused the key | F-18 |
| X11 | The key is still on the clipboard after saving | "Your key is still on the clipboard. **Clear it**" | Clearing it is background knowledge (research 08 §13) **[spike]** |
| X12 | The user leaves to fetch a key and returns | The screen is as they left it | — |
| X13 | The address is not https and is not on the local network | "Just Talk only sends audio over a secure connection. Use an https address." | Not saved |
| X14 | Android's local-network permission is refused | "Android does not let Just Talk reach devices on your network. Allow it to use this server." **Open permission settings** | That server joins no chain; every other engine works |

### F-17 Importing a pack

**Brief:** §11.4 JT-STU-09, §11.1 JT-STU-10, JT-MODE-04, JT-DICT-04, §10.6. **Ships:** M2; signed team packs M3. Importing is Free; authoring a pack is Pro. Format, wants and caps: [`modes-and-customization.md`](../product/modes-and-customization.md) §14.
**Must not repeat:** an import that quietly switches on sending, reading or pressing send; a preset with no way back.
**Artboards:** ImportReview; Settings; Modes, AppRules, Words, BeadLook, BeadGestures.
**Taps:** counted 2 (open the file with Just Talk, Import), plus 2 for each permission switched on (tick, confirm).

```mermaid
flowchart TD
    A["A file, or a link or QR code with the data inside it"] --> B["Checked on the phone. Nothing is fetched"]
    B --> C{"Can Just Talk read it?"}
    C -- "No" --> C2["This isn't a Just Talk file. Nothing changed"]
    C -- "Yes" --> D["ImportReview"]
    D --> E["Items: ticked"]
    D --> F["What each item wants: unticked"]
    D --> G["Clashes: keep mine, take theirs, keep both"]
    F -- "Tick a want" --> M["Its own confirmation"]
    M --> F
    E --> H{"Import or Cancel?"}
    F --> H
    G --> H
    H -- "Cancel" --> I["Nothing written"]
    H -- "Import" --> J["Restore point"]
    J --> K["Ticked items are written, all or none"]
    K --> L["Imported 6 items. Undo"]
```

**Steps**

1. **Arrive.** A file opened with Just Talk or picked from Modes, Words or Settings; or a link or QR code that carries one item inside it. A pack travels only as a file, except a team pack (M3), which may be fetched from an https address the member entered. There is no Just Talk server.
2. **Check.** Each item is parsed and run through the validator for its kind: skin, bindings, Mode, safe patterns, published limits.
3. **The review sheet** has four parts and one main button.
   - **Items,** with kind and a tick. Ordinary items arrive ticked. Templates and expansions open in full.
   - **What each item wants,** in plain words, unticked: reads context · sends to a network · presses send · runs automation · weaker guard · replaces a common word, a number or a negation · inserts a web address, an account number or the clipboard · shows the Bead where it is now hidden, and the rest of the red switches, listed in §14.5 there. Ticking one is that red switch's confirmation (R10). An item without its want still works, without that ability, and says so where it is used.
   - **Clashes:** keep mine · take theirs · keep both.
   - **Engines** are named by role: "This Mode uses ‹my speech engine›. On this phone that is ‹engine›."

   **Import ‹n› items** · Cancel, with "A restore point is taken first."
4. **Import.** A restore point is taken, then the ticked items are written.
5. **Result.** "Imported 6 items · Undo", and where each went.

**Success criteria**

- **S1** Importing a pack whose items want everything, with no want ticked, changes no red switch.
- **S2** A restore point exists before the first write, and "Undo last change" returns the exact earlier state.
- **S3** A pack built by hand to include a key, an endpoint address or a webhook switched on imports without them, and the sheet says what was ignored.
- **S4** Network inspection shows no request during the whole flow, for a file, a link and a QR code.
- **S5** Cancel writes nothing.
- **S6** A kill during step 4 leaves either every ticked item or none.
- **S7** Each want is a labelled switch reachable with TalkBack and Switch Access.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Not a pack or item, or an unreadable zip | "This file isn't a Just Talk pack." | Nothing changed |
| X2 | An item has a newer `schema` | Listed, greyed: "Needs a newer version of Just Talk." | The rest can be imported |
| X3 | An item fails its validator | Listed with the reason ("These gestures leave no way to start") | The rest can be imported |
| X4 | It carries a key, an address, History or audio | "This pack tried to include ‹thing›. Ignored." | — |
| X5 | A link or QR code is cut short | "This link is incomplete." | A file is the way that always works |
| X6 | No engine fills a role | Imported and marked "Needs an engine" | F-16 |
| X7 | "Presses send" is ticked | Its confirmation, which says that each text is shown first with a short countdown. *Ready to insert* then switches on for that Mode | F-05.X12 |
| X8 | A rule names an app that is not installed | Imported, inactive: "App not installed" | — |
| X9 | A rule would hide the Bead in an app, or show it where it is now hidden | A want like the others: off until ticked | — |
| X10 | Managed configuration pins or forbids packs (M3) | "Your organisation manages packs on this phone." | §10.6 |
| X11 | Undo is used after other changes | Settings lists what else it will undo, then asks | — |

### F-18 Moving to a new phone

**Brief:** JT-SYNC-01, -02, -04, JT-HIST, JT-ENG-06, §10.5, §11.1. **Ships:** M2; scheduled export M3 (Pro). What each route carries, item by item: [`data-privacy-security.md`](../architecture/data-privacy-security.md) §10.
**Must not repeat** (§2.9): History and settings tied to an account and lost with it.
**Artboards:** Privacy; Settings (Backup); Welcome; ImportReview; Home; Engines.
**Taps:** counted: by transfer, only the grants of F-01; by file, about 4 on the old phone and 3 on the new one, plus the grants.

```mermaid
flowchart TD
    A{"Which route?"}
    A -- "Android backup or phone-to-phone transfer" --> B["Settings, Words, Modes, rules and skins. History only if opted in"]
    A -- "One file" --> C["Old phone: Settings, Backup, Export everything"]
    C --> C2["Choose History text, audio and a passphrase. Move the file"]
    C2 --> E["New phone: Welcome, I have a setup file"]
    E --> F["ImportReview, restore point, import"]
    A -- "Nothing was backed up" --> G["Normal first run: F-01 or F-02"]
    B --> H["Home lists what is still to do"]
    F --> H
    H --> I["Microphone"]
    H --> J["Bead: accessibility access again. Or the Just Talk keyboard"]
    H --> K["Provider keys: enter again, F-16"]
    H --> L["Speech model: download again"]
    H --> M["Red switches: confirm each one again"]
```

**What moves**

| Thing | Android backup or transfer | One file |
|---|---|---|
| Settings, Words, snippets, Modes, App Rules, skins, gestures | Yes, unless opted out | Yes |
| History text; History audio; Notes | Only if opted in | History text and audio are separate choices; Notes are included |
| Provider keys; Access log | Never | Never |
| Red switches | Arrive off when they are in the risky direction; protective choices arrive as they were | Same |
| Microphone, notifications, accessibility access, the keyboard switched on | Assumed not: they are grants on the phone. What Android carries is **[not established]** | No |
| Downloaded models; the maker's battery settings; Stats; learned insertion profiles | No | No |
| Pro | No: it comes back from Google Play when the user opens Settings › Pro and about or chooses Restore (§10.5). The "I rely on voice input" switch is in no backup | Same |

**Steps**

1. **Before the move.** Privacy › Backup says it in a sentence: "Your settings, words, Modes and rules are backed up by Android. History is not. **Include History**". The opt-out is on the same screen. "Offline only" does not stop Android's own backup, and says so. In the offline edition (M3) backup starts off.
2. **Transfer route.** The user sets up the new phone with Android's own transfer. On first opening Just Talk finds its settings present.
3. **File route.** Old phone: Export everything; History text and audio are separate choices, and a passphrase is offered. New phone: Welcome › "I have a setup file", then the review sheet of F-17.
4. **Home on the new phone** opens with what is still to do, each one tap to start: the microphone; the Bead or the Just Talk keyboard; each provider whose key is missing: "Add your ‹provider› key", with **Add key**; "Better model for ‹language›: download (‹size›)"; "3 switches were on, on your old phone: review".
5. **Dictation works at once** in the app, once the microphone is allowed.

**Success criteria**

- **S1** After the transfer route on defaults, an export from the new phone matches the old phone's for Words, Modes, App Rules, skins and settings that are not red switches; History is absent.
- **S2** After the file route the same holds, plus what was chosen from History.
- **S3** No provider key is on the new phone after either route; each engine that needs one says so.
- **S4** Home lists exactly the missing grants, keys and downloads, and nothing already done.
- **S5** A red switch that was on is off on the new phone until confirmed.
- **S6** With Android backup opted out, the backup set holds nothing of Just Talk's.
- **S7** The first dictation on the new phone completes before any download finishes.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | The transfer carried no app data, or backup was opted out | The normal first run, with "I have a setup file" | F-01 |
| X2 | History was expected and is not there | "History was not in your backup. If you still have your old phone, export it there." | — |
| X3 | The file was made by a newer version | "Update Just Talk first." | Nothing changed |
| X4 | The file is damaged | "This backup file is damaged. Nothing was changed." | — |
| X5 | Not enough space for History audio | "‹n› recordings were skipped: not enough space." The rest is imported | — |
| X6 | The new phone runs Android 10–12, is a work profile, or has Advanced Protection | Bead settings arrive and wait; Home gives the reason | F-02, F-11 |
| X7 | It cannot run the old phone's model | Engines offers one that fits; Modes name engines by role and keep working | — |
| X8 | Rules for apps not installed | Inactive until the app is installed | — |
| X9 | The old phone is gone and nothing was backed up | Nothing can be restored, and Welcome does not pretend otherwise | — |
| X10 | Both phones stay in use | They drift apart: there is no live sync (JT-SYNC-03, later) | — |
| X11 | The passphrase is wrong or forgotten | "That passphrase doesn't open this file." It cannot be recovered; the export screen says so before it is set | — |

### F-19 Teaching words from a document

**Brief:** JT-DICT-01, -02, -04, -05, JT-SRF-07, JT-ONB-07, §9. **Ships:** M2, with the share entry; sharing audio is M3.
**Must not repeat** (brief §1 item 4; §2.11): names misspelled for ever; a dictionary typed in one entry at a time; a contacts permission asked in order to spell names.
**Artboards:** SystemSurfaces (share sheet) → TeachFromText → Words.
**Taps:** counted 3 (Just Talk in the share sheet, "Learn words from this", Add), plus 1 for each word ticked.

```mermaid
flowchart TD
    A{"How does the text arrive?"}
    A -- "Shared from any app" --> B["Share sheet: Just Talk, Learn words from this"]
    A -- "In the app" --> C["Words, Teach from text: paste, or pick a file"]
    A -- "First run or Health" --> D["Teach it your names"]
    D --> C
    B --> E["Read on this phone. Nothing is uploaded"]
    C --> E
    E --> F{"Any unusual names or terms?"}
    F -- "No" --> G["None found"]
    F -- "Yes" --> H["TeachFromText: a list, nothing ticked"]
    H --> I["Tick the ones to keep. Pick a scope"]
    I --> J["Saved to Words. The shared text is discarded"]
```

**Steps**

1. **Arrive** by one of the three routes above, with shared or pasted text, a plain-text or Markdown file, a chat export or a contact card. Word and PDF files wait until a reader for them has passed the [licence register](../architecture/licence-register.md). No contacts permission is requested.
2. **Read on the phone.** No address inside the document is fetched.
3. **The list.** Each row: the word, how often it appears, a few words of where, and an empty tick. Words already in Words are left out. Phone numbers, email addresses and street addresses are never offered; a contact card yields its name only.
4. **Scope and room.** Everywhere by default; this Mode or this app is one tap away. One line says how many words this engine can be biased with and how many are in use; the limit depends on the engine (`speech-pipeline.md` §4.6), and pinned terms go first.
5. **Add.** The ticked words become *terms*. "Added 9 words · Undo".
6. **Discard.** The shared text is not stored, not in History and not in any backup.
7. **If a word still comes out wrong,** F-06 turns it into a *replacement*, which holds on every engine.

**Success criteria**

- **S1** Network inspection shows no request during the flow, even with a remote engine switched on.
- **S2** The app declares no contacts permission, and a shared contact card yields its names.
- **S3** Nothing is ticked on arrival, and nothing is added without a tick.
- **S4** After a name from the fixed clip set is added, its clip is written with that spelling on engines that support biasing (spike S7).
- **S5** After the flow the shared text is absent from storage, History and the backup set.
- **S6** Each entry appears in Words with its scope, and "Undo" removes exactly those.
- **S7** With a test document holding phone numbers, email addresses and street addresses, none appears in the list.
- **S8** From a text file of 25,000 words, exactly 20,000 † are read, and the list says that the rest was left out.

**Failure branches**

| # | Trigger | What the user sees | Then |
|---|---|---|---|
| X1 | Nothing unusual is found | "No unusual names or terms found." | — |
| X2 | A kind of file Just Talk cannot read | "Just Talk can't read this kind of file. Copy the text and paste it in Words › Teach from text." | Word and PDF files are among these for now (step 1) |
| X3 | The document is very long | Up to 20,000 words † are read at a time, and the list says that the rest was left out | The user can share the rest separately |
| X4 | There are very many candidates | Sorted by how often they appear, with search | — |
| X5 | More words are ticked than the engine can be biased with | All are saved; step 4's line says how many this engine uses | Words has no ceiling |
| X6 | The document's language is not an active one | The words are added; one line says so | F-08 |
| X7 | The process is killed while the list is built | Nothing was saved. Share it again | — |
| X8 | Picking a file needs a permission on this phone | **[not established]** | §5 |

## 4. Variants that apply to every flow

### 4.1 Without gestures, timing or sight

Every flow must be walkable with TalkBack, Switch Access or Voice Access (§10.3). None may depend on a hold, a drag or a control that leaves on a timer (R9). The **Accessible** set-up ships in M1b and is offered at Welcome when one of those services is running; its values and per-task criteria are in [`accessibility.md`](accessibility.md) §6 and §10.

| A flow asks for | The same thing with no gesture and no timing |
|---|---|
| Tap the Bead (F-04) | Activate "Just Talk, dictate"; "tap Just Talk" in Voice Access; an external key or switch |
| Hold (F-03) | Not needed: activating starts a hands-free session |
| Release on Cancel or Keep listening (F-03, F-07) | The accessibility actions of the same names |
| Tap Done (F-04) | Activate the node again; press the key again; say "finish dictation" where it acts (F-04 step 7); auto-finish |
| Undo, Recover, Insert again (F-05, F-07) | The actions Undo last, Recover and Insert last, until the next dictation that ends with an outcome; then History |
| Drag to move, or onto Hide… (F-09, F-12) | The actions Move and Hide; Move… and Hide… in More |
| Hold to start the next dictation while one is Working (F-03.X14, M2) | **Start the next one** among the actions, and under More in the Accessible set-up |
| Mode chip, More (F-08, F-10) | The actions Switch Mode and More; in the Accessible set-up, a More button beside the Ready Bead |
| Bring the Bead back, or reset it, with none on screen (F-12) | The tile's panel (hold the tile), Health, an app shortcut |

How the three services behave on this kind of window is spike S8. In Google's TalkBack 16.2, swiping skips accessibility-overlay windows unless the window's root node reports the class name of Material's FloatingActionButton; touch exploration still works **[source]**. S8 tries that class name first. T9's 30 seconds rests on that spike. Artboards: BeadAccessible; LargeText, for 200% text.

### 4.2 Tablets, foldables and hardware keyboards

Artboard: **Tablet**. The layouts ship in M3. Up to three keys or switches on an external keyboard ship in M1b, or in M2 if a phone maker's consent screen describes them in alarming words (JT-SRF-06, brief §16).

- The full Bead shows when a hardware keyboard is in use and there is no on-screen one (JT-BEAD-03). Whether input sessions start and survive in that case is PC-03 **[spike]**.
- The Bead has one position per orientation and display, and from M3 per posture (JT-BEAD-04). From M1b it stays on screen after a fold or unfold. Rotating or unfolding mid-dictation moves it; the session goes on (F-03.X9).
- When another display is connected, the Bead hides and a running session pauses with its words kept (M1b). A desktop mode or a monitor counts as another display; a tablet's own screen does not. The card "Is this your own screen?" then opens by itself on the phone's own display, an exception (brief §6.5) because it protects the user. Yes: the Bead returns and the session carries on. No, or no answer: the Bead stays hidden while that display is connected. While the question is open, a new start asks it first. After No, the user's own start from the tile or a key works and shows the pill; a start by automation (M3) is refused, with the reason. The answer is remembered for that display if Android lets Just Talk recognise it again; if not, the question comes each time (spike S12).
- The app's own screens use two columns when wide (brief §5.1).
- ChromeOS and Samsung DeX are tested in M3 (spike L3). Support for them, for tablets or for foldables is claimed only after speak, land and undo pass there (brief §13).

### 4.3 Without a network

Only these steps need a connection: downloading a model (F-01 step 4, F-18), testing and using a provider key (F-16), and the remote branches of F-08, F-10 and F-14. Every other step passes in aeroplane mode on the default engine (T1).

## 5. Spikes and gaps

Described in [`roadmap.md`](../product/roadmap.md). Here: which flows each decides, and what the flow does if the answer is bad.

| Spike | Decides | If the answer is bad |
|---|---|---|
| **S1** Play pre-flight | F-01 steps 5–9; F-12 step 6 | M1b is not released. F-02 and F-11 are unaffected |
| **S2** Input-connection matrix | F-05 rungs 2–4 and the Check it ceiling; F-06 step 4; F-10 step 6 | The app's profile ships as keep-only, or with the rule "use the Just Talk keyboard here" |
| **S2** One-time-code text boxes: can they be recognised? | R12 | The Bead shows there as in any text box, and the documents say so |
| **S2** Touch: slop, the phone's own touch-and-hold delay, one touch followed across windows (PC-49) | F-03 steps 2 and 5 | The slop radius and the hold threshold are reset in the brief; the hold targets are drawn where the Bead's own window can follow the finger |
| **S3** Microphone start | F-03 step 3 and T6; F-04 | The small capture screen; failing that, the notification or the Just Talk keyboard on that build |
| **S3** Cues: haptics from an overlay (PC-50), and whether the recording picks up a cue (PC-51) | R5; F-03 step 4 | The cue changes. It never counts as speech |
| **S3** Tile start and finish: does the text box take the focus back within 500 ms † once the shade is closed? (PC-52) | F-04 step 1 | Done asks "Insert here?" on that build |
| **S3** Holding the tile (PC-46) | F-12; F-13 step 3 | The panel's controls are reached from Health and the app shortcuts |
| **S4** Force stop, revocation, the shortcut | F-12; F-13 steps 4–6; F-15 step 2; KeepAwake | "You marked this done" in place of a detected tick; every kill treated as a force stop; back through Settings |
| **S5** On-device benchmark | F-01 step 3, X3 and X4; T4 | Welcome says which tier covers the language and offers the best available |
| **S7** Vocabulary biasing | F-06 step 5; F-19.S4 | Saved words act as replacements and clean-up hints only |
| **S8** Assistive services on the overlay | §4.1; F-04; T9 | The Just Talk keyboard becomes the main way in for those users |
| **S9** Keyboard hand-off | F-02; F-11 | F-11.X2: one more tap in; D17 reopens if no way in takes two |
| **S10** Bank matrix | F-13; the list behind F-01.X17 | The app is listed as "use the keyboard" |
| **S12** What a screen share shows; recognising a display again (PC-48) | F-04.X4; §4.2 | "Is this your own screen?" is asked each time |
| **S14** Doubtful-word marks | F-06 step 1 | Nothing is underlined where the marks are too often wrong, and Engines says so. Any word can still be tapped |
| **S15** Idle cost | F-03 step 1 | Models load at the press |

**Not in any spike yet:** whether the app can come forward by itself after each grant, per maker (F-01 steps 6 and 10); telling the shortcut switch from the main one (F-01.X10); what Android's backup and transfer carry (F-18); whether a text box takes up input again after a Just Talk sheet had focus (F-06 step 3, and the search of §6.1 below); whether picking a file needs a permission (F-19.X8).

## 6. History, Notes, Stats and support screens

First run is F-01 and F-02. This section specifies the app screens that no other document owns. Acceptance criteria are in [`prd.md`](../product/prd.md) §7.15–7.17 and §7.23, what is stored in [`data-privacy-security.md`](../architecture/data-privacy-security.md) §2, and what each screen says while it is empty in [`copy.md`](copy.md).

### 6.1 History (JT-HIST)

**Artboards:** History, HistoryEmpty, HistoryDetail.

| ID | Rule | Ships |
|---|---|---|
| JT-HIST/1 | **The list.** One row for each dictation, newest first: its text, app, time and outcome, or where it was sent by design ([§2.1](#21-the-core-loop)). Every row has Copy; a cancelled one has Recover, one with sound but no words has Try again, and one with nothing left to insert has Use original. A finished session in which nobody spoke has a quiet row. A *Problem* row has Try again while its audio is kept. It works as after "No words found" (JT-BEAD-01 AC10); the result goes to History and is not inserted by itself. Filters: All, Kept, Cancelled, Problems. | M1a; search M2 |
| JT-HIST/2 | **One dictation.** The audio, the original, the result and what changed between them, the Mode, the engines, the app, the outcome and the Receipt (from M1b). Actions: play, edit, Insert, Copy, Try another Mode, Share, Save to Notes, Report a problem, Delete. Insert runs the ladder of F-05 into the text box that has focus. | Play, Copy, Report a problem and Delete M1a; Insert M1b; the rest M2 |
| JT-HIST/3 | **What waits here.** Word proposals and changed-meaning notes, behind a dot, with a daily cap and never as a pop-up. A recovered dictation (F-15) and a late Rewrite (F-14.X14) wait on their own row. | With each feature |
| JT-HIST/4 | **How long.** Audio 7 days, text until deleted, cancelled dictations 24 hours, the audio of a session with no words or nothing left to insert 24 hours †, all inside a storage budget and all adjustable in Privacy and data. Expired items are deleted on that date, or the next time Just Talk runs after it. "Keep nothing" keeps no row. The finished journal file is the audio kept here. Each app's page in App Rules has "Do not keep History here". | M1a; the app page M2 |
| JT-HIST/5 | **Delete** one, by date, by app or many at once. Deleted items wait 24 hours in **Recently deleted**, where each can be restored, or removed at once with **Delete now**. "Keep nothing" and "Delete everything" skip it. "Free up space" also deletes at once, and says so first. "Delete everything" asks first. One item, or all of History, goes in at most three taps from the History screen. | One, and "Delete everything", M1a; by date, by app and many M2 |
| JT-HIST/6 | **Lock,** optional: fingerprint, face or PIN on History, Notes, the Access log and Stats by app. Switching it off asks for the same check. It never blocks a dictation. While locked, Insert last and Copy last still work for the latest dictation on an unlocked phone. | M2 |
| JT-HIST/7 | **Over another app,** from More, History opens as a half-sheet. Typing in its search takes focus; the dictation stays bound to its text box (R11). | M1b; search M2 |

### 6.2 Notes (JT-NOTE)

**Artboard:** Notes. **Ships:** M2; long capture M3.

- **Before M2** the Home microphone, "Dictate a note", already makes a real note. It is kept in History until Notes ship.
- **JT-NOTE-01 Ways in.** Over the current app: Notes in More opens the Notes card, a half-sheet (R11). A dictation made there becomes a note and never touches the app's text box. *Kept* text can be sent there. In the app: the Home microphone, the Notes tab in History, and Save to Notes on a dictation. Without the Bead: the tile, and from M3 the widget.
- **JT-NOTE-02 Managing.** A list by date, search, pin, edit, version history, simple formatting, share and export. Notes are kept until deleted; a deleted note waits 24 hours in Recently deleted (JT-HIST/5). With "Notes off" in managed configuration (M3) the Notes list and card are hidden, existing notes can still be exported, and a Mode that sends to Notes ends *Kept*. For Android's backup they follow the choice made for History (F-18).
- **JT-NOTE-03 Changing.** A Mode or Edit by voice can be applied to a note, with the diff card of F-10.
- **JT-NOTE-04 Long capture** with the screen off (M3) ships only with clear recording indicators and consent guidance per region (D16, spike L5).

### 6.3 Stats (JT-STAT)

**Artboard:** Stats, opened from Settings.

| ID | Rule | Ships |
|---|---|---|
| JT-STAT/1 | Counted on the phone from the start and never uploaded. One control switches Stats off; another wipes them. | M2 |
| JT-STAT/2 | Shows words, speed and time saved, by app and by Mode, and how often Undo and Original were used, per engine. Time saved names the typing speed it is compared with. Apps kept out of History, and everything while "keep nothing" is on, count as "Other", with no app name. | M2 |
| JT-STAT/3 | Optional: a streak calendar, and a share card that the user sends. No leaderboards. | M2 |
| JT-STAT/4 | Trends and CSV export, labelled Pro. They open on a sample before buying; there is no timed trial. | M3 |

### 6.4 Support (JT-SUP)

**Artboards:** Health, Settings, HistoryDetail.

| ID | Rule | Ships |
|---|---|---|
| JT-SUP/1 | **Report a problem** opens from a dictation in History, from error cards and, from M1b, from Health. It builds a file with none of the user's words, shows all of it, and only then opens the share sheet. The user can add one dictation by hand, to show a wrong transcript; it is never ticked for them. They can also attach a picture themselves. Nothing uploads by itself. Contents: `data-privacy-security.md` §12. | M1a |
| JT-SUP/2 | **"This app refused"** is a choice in Report a problem. These reports feed the compatibility page. | M1b |
| JT-SUP/3 | **Health links** to the public issue tracker, the changelog, the known issues and the compatibility page (apps and banks tested, with date and result), and states the reply target (proposed: a person within three working days, D11). An automated reply says that it is one and how to reach a person. | M1b |
| JT-SUP/4 | **Settings › Pro and about,** two taps from Home, holds buy, restore, refunds and licences. Just Talk asks Google Play about purchases only on this page, after buying, on Restore or, while a purchase is unfinished, when the app opens. A change to a price or a published limit is shown here and in the changelog at least 30 days before. The privacy policy has its own row in Settings, under Pro and about. Layout: [`pricing-and-packaging.md`](../product/pricing-and-packaging.md) §5. | Licences and privacy policy M1a; purchases M3 |
| JT-SUP/5 | **Licences and credits** works offline and is generated from the [licence register](../architecture/licence-register.md). | M1a |
| JT-SUP/6 | **Official page:** the genuine links, the package id and the signing fingerprint, repeated in Pro and about and in the store listing, so that a fake can be spotted. | M1b, once D0 has fixed the id |

## Open questions for the brief

None at revision 4.
