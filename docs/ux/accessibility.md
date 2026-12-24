# Accessibility

**Status:** follows design brief revision 4; not built, and not tested on a phone or with a person.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4, mainly §6, §10.3 and §10.4. Where this document and the brief disagree, the brief wins.
**Read this if you are…** an engineer building the Bead, a panel, an app screen or the settings registry; a designer drawing any of them; a tester running TalkBack, Switch Access or Voice Access.

This document owns the `JT-ACC` items. Related detail lives elsewhere: spoken strings, state names and action names in [`copy.md`](copy.md) §5; colours, edges and reduced motion in [`../design/design-language.md`](../design/design-language.md); Bead geometry, states and panels in [`bead-spec.md`](bead-spec.md); setting ids, ranges and presets in [`../product/modes-and-customization.md`](../product/modes-and-customization.md) §9 and §11.

| Mark | Meaning |
|---|---|
| **[source]** | The platform's source or API reference, or TalkBack's published source, was read. Not the same as tested on a phone. |
| **[vendor]** | Vendor documentation, often seen only as an excerpt. |
| **[spike]** | To prove in a spike: S8, assistive technology on the overlay ([roadmap](../product/roadmap.md) §4.8), unless another is named. |
| **[computed]** | Calculated for this document from colour values. |
| **†** | A value or rule proposed here, to be tuned. No evidence stands behind the number. |

## 1. Who this is for

In the public review dataset for a rival app, 53 Android reviews praise dictation for a health or accessibility benefit; several are from screen-reader users (research 12 §5.18).

| People | What they need from Just Talk | Main sections |
|---|---|---|
| **People who rely on voice** (typing is slow, painful or impossible) | Start, finish, correct and recover with little or no touch. Patience with pauses and unusual speech. | 5, 6, 8 |
| **Screen-reader users** | A Bead they can find, that says its state, and that never types the phone's own speech. | 3, 4 |
| **Switch users** | Every task by stepping and selecting; nothing that expires while they step. | 5, 6 |
| **Tremor or limited reach** | Large targets, forgiveness for drift and double presses, no drag they must do. | 8 |
| **Low vision** | Size, contrast on any background, text at 200%. | 7, 10 |
| **Colour-vision differences** | State from shape, size and words. | 7 |
| **Cognitive load** (attention, memory, fatigue, reading) | One thing at a time, the same words in the same places, and a way to undo. | 9 |

Assistive features are free for everyone; the rest of Pro unlocks with one switch, with no proof asked and no record kept, not even in a backup (brief §15).

## 2. Floors that customisation cannot break

No skin, preset, import, App Rule, binding or automation call can go below these. "Held by" names what enforces each one.

| ID | Floor | Test | Held by |
|---|---|---|---|
| JT-ACC-01 | **Target.** Every control takes touches over at least 48 × 48 dp: in the app, on every panel, and on the Bead at every visual size from 28 to 96 dp, when it shrinks while idle, and as the tab. Targets never overlap. Separate controls are at least 8 dp apart. Parts of one component may touch: the pill, list rows, segments, tiles of one grid, the bottom bar. Inside a strip or card, an action that types, removes or sends text keeps 8 dp to its neighbour. For words inside running text, a touch goes to the nearest tappable word, so boxes do not overlap. | Measure touch bounds and gaps on every screen, strip, card and sheet, and on the Bead at 28, 44, 56, 64 and 96 dp, shrunk, and as the tab. | Bead renderer; screen audit |
| JT-ACC-02 | **Edge.** The permanent two-tone edge (§7.1) gives each look at least one closed contour that reaches 3:1 against any flat backdrop, at 20–100% opacity. | Check DL-02 in design-language §15.1. | Edge rule; skin validator |
| JT-ACC-03 | **Text.** All text reaches 4.5:1, at every size. | Contrast check on every colour pair in every built-in skin. | Closed colour list; skin validator |
| JT-ACC-04 | **No colour alone.** The five looks, all outcomes and all errors read in greyscale. | Check DL-06, at 28 dp: five of five people sort the looks correctly from greyscale images without words. | Skin validator |
| JT-ACC-05 | **One node.** The Bead is one focusable, clickable node with a fixed label, a state and named actions (§3). | Read the node tree in every look. | Instrumented test |
| JT-ACC-06 | **Nothing gesture-only.** Every action has a visible control or a menu item, and an accessibility action. | Do every shipped action in brief §11.2 without a hold, drag or flick. | Bindings validator |
| JT-ACC-07 | **Nothing expires.** An action shown for a limited time stays available elsewhere until the next dictation that ends with an outcome. One exception: on the Just Talk keyboard Undo ends when it hands back, unless "Stay" is on (§3.4). | Leave each strip for 60 s, then reach each of its actions. Repeat on the Just Talk keyboard, once in the Accessible set-up and once with only a screen reader running. | §3.4 |
| JT-ACC-08 | **No motion needed.** Nothing requires moving the phone. | Run every task on a phone lying flat. | Shake (M2) is opt-in and only repeats what the tile does |
| JT-ACC-09 | **Silence.** Just Talk sends nothing to be spoken from the request to open the microphone until capture has stopped. | Log announcements over 50 dictations: zero in that window. | One announcer class that checks the recorder |
| JT-ACC-10 | **A cue without sight.** Opening and closing the microphone each give a sound and a haptic, both on by default when a screen reader is running. Only the person can switch them off. A preset, import or rule that would do so is applied without that change, and says so †. | Start and finish with the screen covered; repeat with sound muted. With TalkBack on, apply the Quiet preset: both cues remain. | Settings registry |
| JT-ACC-11 | **Text size.** At a system font size of 200% no label is cut off, overlapped or replaced by an icon. One exception: the labels of the bottom bar stop growing at 130%, because a longer word would not fit its fifth of a narrow screen. | Screenshot test at 100, 130 and 200%, on a 360 dp wide screen, with a 40% longer pseudo-language. | Layout rules in §7.4 |
| JT-ACC-12 | **Reduced motion** removes movement and keeps every cue. | §7.5, look by look. | Skin validator |
| JT-ACC-13 | **No touch needed** to start or finish a dictation. | Complete one by each route in §5. | Release gate |
| JT-ACC-14 | **A way back.** A reset that does not need the Bead (the tile's panel, an app shortcut, Health) restores size, opacity, position, labels and gestures to Standard, or to the Accessible set-up if that was in use †. | Make the Bead 28 dp at 20% opacity, then reset from each route. | Not rebindable |

If someone turns off both sound and haptics while a screen reader is running, the setting says at once: "Nothing will tell you when the microphone opens." It does not refuse †.

## 3. The Bead as an accessibility node

Whether assistive services can reach and leave an accessibility overlay is **[spike]**. In Google's TalkBack 16.2, swiping skips accessibility-overlay windows unless the window's root node reports the class name of Material's FloatingActionButton. Touch exploration still works **[source]**. So S8 tests first with that class name on the root of each Just Talk overlay window, label and actions unchanged, on Google's and Samsung's TalkBack. This rests on a special case in TalkBack that could change. The rest of this section is the design to test.

### 3.1 The node

| Property | Value |
|---|---|
| Role | Button. The root of each overlay window also reports the class name above **[spike]**. |
| Label | "Just Talk, dictate". The same in every look and as the tab. |
| State | One short phrase from copy.md §5.3, for example "Ready" or "Listening, hands-free". Includes "will be kept" and the sending pip, which are not nodes of their own. |
| Activate | See below. The hint names the result ("start dictating", "finish and insert"). |
| Focusable | By accessibility focus only. The window never takes *input* focus, so the text box keeps its caret and keyboard. The window flag is **[source]** (research 08 §3.3); one project reports that an overlay which took input focus ended a web page's editing session (research 14 §3.4). |
| Live region | None (§4.3) |
| Identity | The same node through every look, so focus stays on it while it changes. Strips and cards open in a second overlay window (bead-spec §3); whether focus can follow the node into the pill, and swipe from one overlay window to the next, is **[spike]**. |

| Look | Activating the Bead |
|---|---|
| Ready, tab | Starts hands-free |
| Listening, or paused | Finishes |
| Working | Cancels nothing. It opens the strip "Still writing the last one" with a Cancel button, reversible, until the text has been sent. After that there is nothing left to cancel. |
| Done, *Check it* | Starts a new dictation |
| Needs you | Opens the card |

### 3.2 What else is a node

| When | Nodes, in reading order |
|---|---|
| Ready | Bead · More, in the Accessible set-up · Mode chip, if shown (M2) |
| Hands-free | Bead (drawn as the pill's live level and timer) · Done · More · Pause or Resume, and Mode chip, if shown · Cancel |
| Working | Bead · More, in the Accessible set-up, with "Start the next one" in it (M2) · the buttons of the strip, if one is open: "Use the on-device result now" (M2) and Cancel, or Cancel alone on "Still writing the last one" |
| Done, *Check it*, *Cancelled*, "No words found" or "Nothing left to insert" | Bead · the strip's buttons |
| A card | Title (heading) · sentence · the person's text · main button · other buttons · Close |

- In the pill, **Done** is a button of its own at the Bead's old position. The Bead's node moves to the level and timer and keeps focus. Activating either finishes.
- **A control's spoken name starts with the word the interface uses for it.** Otherwise "tap Done" fails in voice control. Done is therefore named "Done, finish and insert", or "Done, finish and keep the text" where text will be kept.
- Under More after a result (M1b), each removed word is a node of its own, read in words ("um, removed"). Activating it puts the word back.
- The meter, the ring and decorative shapes are hidden from assistive services.

### 3.3 Actions

The Bead always offers the brief's list when each applies: Cancel, Keep listening (during a hold), Undo last, Insert last, Hide, Move, Switch Mode (M2), More, and Start the next one (while Working, M2). After a dictation it adds whatever the strip or card offered, on its face or under its More: Original, Copy, Try another Mode (M2), Insert again, Recover, Try again, Use original, Insert here, Retry, Keep talking. Original is on the strip itself after a Rewrite or Custom Mode (M2) and under More otherwise; the action is there both ways. Order: actions about the last dictation first, More last †.

**Move**, also in More, opens a card with four buttons: left edge, right edge, up, down. From M2 the card also holds "Keep it here in this app". One press of Up or Down moves the Bead 40 dp †. The new place is spoken ("Right edge, half way down"). The card does not move with the Bead, so no button shifts under a finger that presses several times (bead-spec §9).

### 3.4 Focus, and things that close

| # | Rule |
|---|---|
| 1 | Just Talk never moves accessibility focus on its own. A card the person opened takes focus on its title; closing it returns focus to the Bead. One exception: where the phone does not let the Bead open the microphone, the capture screen opens straight away, the first time too, and takes focus (brief §13). It follows JT-ACC-16: it opens the microphone once the screen reader has stopped speaking. |
| 2 | A card that opens because the words need a decision (*Kept*, *Needs you*, and *Ready to insert* where the review step is on, M2) is spoken, and its buttons are added to the Bead's actions. Focus stays where it was. |
| 3 | Moving past the first or last node leaves the overlay for the app. No trap **[spike]**: leaving by swipe depends on the class name in §3. Every card and half-sheet has a Close button. A card, or a sheet that is only tapped or scrolled, never takes input focus. It closes with Close or a tap outside, not with Back, which would go to the app (inference). A sheet the person types in, and a window of the app, also close with Back. |
| 4 | When the editing session ends, the Bead goes within 150 ms (JT-BEAD-03). If it had focus, focus must land in the app, not nowhere **[spike]**. The same holds when a password box takes focus, when any other display is connected, or when an app comes to the front in which a shipped privacy rule or Presenting hides the Bead: the dictation pauses, the pill and any open card hide, and the notification says that it is paused and safe. They return when the person leaves. A dictation started in such an app keeps its pill. A display also brings the card "Is this your own screen?" (M1b), on the phone's own display. It opens by itself because it protects the person, and is spoken as in rule 2. Its buttons are on the card, because the Bead is hidden. Yes carries the dictation on. After No, or with no answer, the words are kept and the Bead stays hidden while that display is connected. While the question is open, a new start asks it first. After No, the person's own start from the tile or a key works and shows the pill; one by automation (M3) is refused, with the reason. |
| 5 | **JT-ACC-15** Exploring by touch, stepping with a switch and moving focus do not count as a touch outside. They never fold a strip away or close a card. Telling them apart from a real touch is **[spike]**. |
| 6 | A short or unusual keyboard counts as a visible keyboard. A braille keyboard about 144 px tall is reported to have made another product's bubble disappear (research 04 §2.18). Do not test keyboard height. |

| Time limit | Default | What the person can do |
|---|---|---|
| Undo, *Check it*, *Cancelled*, "No words found", "Nothing left to insert" and "Still writing the last one" strips | 10 s | The system accessibility timeout lengthens it. The actions stay on the Bead and in More until the next dictation that ends with an outcome. A cancelled dictation stays in History for 24 h, and so does the audio of a session with no words, or with nothing left to insert (24 h †), unless "keep nothing" is on. |
| The Just Talk keyboard after *Inserted* | 3 s †, with Undo showing; then it hands back | The system accessibility timeout lengthens it. "Stay" keeps the keyboard open, and is on in the Accessible set-up and while an assistive service runs. Once the keyboard has handed back, the text is in History, but Undo is no longer offered. After *Check it* or *Kept* the keyboard stays until the person acts. |
| Cards | None † | Closed only by the person: Close, or a tap outside. A *Kept* card that says "Tap a text box first" stays while the person taps one. |
| *Ready to insert*, only where a Mode or rule presses send (M2) | A visible countdown, 2 s † or longer; then the text goes in and is sent | Set it to none. It does not run in the Accessible set-up or while an assistive service runs; the card then waits for Insert. The system accessibility timeout lengthens it, and touching or focusing the card stops it. Everywhere else the step waits for Insert. Close and a tap outside do the same as Cancel. |
| Nothing heard above the room's noise at the start | 8 s, then a short "Still there?" countdown, then *Cancelled*, with Recover | 5–60 s, or off. 30 s in the Accessible preset. A session with only doubtful sound is never cancelled (§8). |
| Long silence after speech, or only doubtful sound | 120 s †, then the same countdown, then paused | Adjustable, or off. Everything up to the pause is kept. What is said after it is not recorded, and the pill says so. |
| A paused dictation left alone | 10 minutes, then filed in History as *Kept* | Insert it from History. It is never inserted by itself. |
| Auto-finish after a pause | Off | 1–10 s |
| A deleted dictation or note | 24 h in Recently deleted | Restore it there. "Delete now" and "Free up space" remove it at once, and say so first. "Keep nothing" and "Delete everything" skip Recently deleted. |

## 4. Sound, speech and the open microphone

A screen reader talks through the same phone that is listening. One report describes a dictation app picking up a screen reader's speech from the speaker; short dictations or headphones avoided it (research 04 §2.17).

### 4.1 Opening the microphone

```mermaid
flowchart TD
  A["Bead activated or key pressed"] --> B{"Screen reader running, and sound on the phone speaker?"}
  B -- no --> E["Open the microphone: hue on, state Starting"]
  B -- yes --> C["State: Starting. Wait until it stops speaking, 1.5 s at most †"]
  C --> E
  E --> F["First audio frame: timer, state Listening, open sound, open haptic"]
  F --> G["Silent until capture stops: no speech, no state-change event"]
  G --> H["Close sound and haptic"]
  H --> I["One utterance: the outcome"]
```

- **JT-ACC-16 Wait first, cancel echo second** (JT-CAP-10). Waiting is the default (`capture.screen_reader_speech`). Android tells an app which kinds of audio are playing **[source]**, and Google's TalkBack speaks with the accessibility usage **[source]**. Just Talk waits until none is active, at most 1.5 s †. S8 confirms it with Samsung's TalkBack and two speech engines; if it fails, the wait is a fixed delay. T6 is reported separately with a screen reader running (brief §2.1).
- **Echo cancelling may not be available on the Bead.** Android's guide lists it with the voice-call audio source **[vendor]** (research 08 §4.4), while the rule that most readily lets an accessibility service record beside other apps admits only the recognition sources **[source]** (research 08 §4.2). That the two exclude each other is an inference **[spike]**.
- **Focus speech.** With a screen reader on the phone speaker, moving focus to a control of the pill pauses the dictation as Pause does (bead-spec B20: `close`, microphone closed), because the screen reader speaks the control's name, even into an open microphone **[source]**. Resume, or Keep talking, goes on after the wait in JT-ACC-16. Finishing needs no move: focus stays on the Bead, and activating it again finishes. With headphones nothing pauses.
- **Other speech during a dictation.** Google's TalkBack holds back most notification speech while the microphone is open on the speaker; toasts and incoming calls are still spoken **[source]**. Other screen readers are not established. The Accessible set-up says: "The microphone can pick up your screen reader. Headphones help."
- **A hearing aid** is offered in the microphone picker when Android lists it as an input (M2, JT-CAP-06).
- **State changes.** Google's TalkBack speaks a change of state on the focused node even while the microphone is open **[source]**. So the node sends no state-change event from the request to open until capture ends; it returns the current state only when a service asks. After capture it sends one, with the outcome.

### 4.2 Sounds and haptics

There are four sounds: open, close, done, needs you (when each fires: bead-spec §13). They are off by default and come on by themselves when a screen reader is running; each can be switched off. Haptics are on by default. Each sound has its own haptic, because Android 17 can silence an app's background sound without an error **[vendor]** (research 10 §B.11). It allows sound from a running foreground service **[vendor]** (research 08 §4.1), so the service stays in the foreground until the outcome sound has played. Whether an overlay can play haptics is **[spike]** (S3). So is whether the recording picks up the open sound or a haptic: the same clip, recorded with and without them, must give the same transcript.

### 4.3 What is spoken, and when

No node on the overlay is a live region. While the microphone is open, the timer and any line on the pill, such as "No sound from the microphone" or the one that says recording has moved to the phone's microphone (JT-CAP-06), are read only when focused, which on the phone speaker pauses the dictation (§4.1). The first is also spoken once the microphone is closed. Live text is hidden from assistive services while the microphone is open. Which mechanism delivers speech from an overlay is not established **[spike]**.

| Moment | Spoken |
|---|---|
| The Bead appears, the first three times | "Just Talk ready" |
| Ready, Hidden or tab, changing by itself after that, *When idle* included | Nothing |
| Hidden, moved or Mode changed because the person asked | Yes, one short confirmation |
| A start is refused, or the Bead is activated while Working | The reason: "Still writing the last one", and that Cancel is available, or "You are in a call". The reject haptic plays with a refused start. |
| From the request to open until capture stops | Nothing. The "Still there?" countdown is one haptic tick a second. |
| Outcome known | One utterance after the close sound: the outcome word, then the count or the reason ("Inserted, 14 words"; characters in languages written without spaces). It adds the clipboard notice when paste was used, which the brief always announces (§7.4). The verdict normally takes 0.3 s and never more than 1 s (JT-INS-09). |
| "Still there?" ran out | After a start with nothing heard, as *Cancelled*: "Cancelled", and that Recover is available. After a long silence, as Paused. |
| Sound was heard, but no words were found | "No words found", and that Try again is available. It does not repeat the same pass: it skips no quiet part, uses the next engine if there is one, and lets the person pick another of their languages. With "keep nothing" on it is not offered. |
| The text stages left nothing (only "um", or all of it taken back) | "Nothing left to insert", and that Use original is available |
| A finished session in which nobody spoke | "Stopped. Nothing was heard." |
| No signal from the microphone during the session | "No sound from the microphone", once the microphone is closed |
| Paused | "Paused. The microphone is closed." |
| Working for more than 4 s † | "Still working", once |
| A remote engine is slow (M2) | The on-device offer, once |
| A new dictation starts first | The unspoken utterance is dropped, never delayed into the open microphone |

If the app or the screen reader reads the inserted text aloud itself, Just Talk's utterance waits its turn and does not interrupt **[spike]**.

**JT-ACC-17 Cancelling a long session.** Cancel on a session over a minute closes the microphone first, then asks. The question can then be spoken, and it does not time out.

## 5. Starting and finishing without touch

| Route | Start | Finish | Milestone |
|---|---|---|---|
| **TalkBack** | Focus the Bead, activate | Activate again, say "finish dictation", or auto-finish | M1b |
| **Switch Access** | Step to the Bead, select | Select Done, say "finish dictation", or auto-finish | M1b |
| **Voice Access** | "Tap Just Talk" | "Finish dictation" or auto-finish | M1b |
| **One key or switch on an external keyboard** | Press | Press again, say "finish dictation", or auto-finish | M1b |
| Automation | Start action | Stop action | M3 |

All four M1b routes are **[spike]**. "Finish dictation" acts where an engine on the phone gives live text for the language, shown or not, and the language has spoken commands: English from M1a; German, Spanish, French and Brazilian Portuguese with M2. Other languages use their own words for it, and the phrase can be changed for each language. It needs a pause on at least one side. Not "stop listening": that is Voice Access's own command to pause itself **[vendor]**. Hindi also gets spoken commands with M2, but has no live text until an engine on the phone covers it. There, and in every other language, auto-finish, a key or the Bead ends the dictation.

**The keys.** There can be up to three: start and finish, Cancel, Undo. The person records each one by pressing it. An accessibility service can see keys before apps do, only while the phone is awake **[source]** (research 08 §5). Key filtering is a red switch: no preset turns it on. With the *tap only* bindings a long press on the start key also counts as a tap †. Every service that filters keys receives every key **[source]** (research 08, log 22); if Switch Access works that way (not established), a switch it already uses would trigger both, so the set-up says so and asks for a different one.

**The accessibility shortcut does not start a dictation.** It turns Just Talk on and off (D20).

**JT-ACC-18 Offering that shortcut safely.** It is offered when Bank mode is first used, in the "Bead is off" guide and in Health, not at first run. It may already be assigned to TalkBack or a switch service. When two features share one shortcut, Android shows a chooser instead of toggling **[source]** (research 11 §5). So Just Talk:

1. checks which shortcuts are assigned (readable by any app **[source]**, research 11 §2) and never suggests one that is in use;
2. for people who cannot press two keys at once, suggests Android's on-screen accessibility button, which toggles a service the same way as long as that service does not claim the button for itself **[source]** (JT-PRIV-10 says it never does); phone makers' versions are **[spike]**. The Bead rests clear of that button (bead-spec §11);
3. ends with a practice run, because the first use of the volume-key shortcut on a phone shows a system dialog instead of toggling **[source]** (research 11 §5);
4. otherwise gives the guided path through Settings.

Once a shortcut is set up, the silent "Just Talk is off" notice names it, whichever one it is (JT-REL-07).

**Bank mode** switches off Just Talk only. It never touches another accessibility service.

**When there is no Bead** (Android 10–12, Advanced Protection, work profile, Bank mode, and by default the banking, payment and password-manager apps on our published list), the Just Talk keyboard is the route. In a work profile it is the only one: there is no tile there either. Its keys follow every floor in §2, and it always offers tap to start and tap to finish beside hold. Where an App Rule hides the Bead, a dictation can still be started from the tile, a key or automation (M3). The accessibility service reads and types nothing in that app, so it ends *Kept*, with Copy, and says why.

## 6. Core tasks by Switch Access and Voice Access

These steps use visible controls only, because whether either service offers a node's custom actions is **[spike]**. "Select" means step to it and press the switch. Tasks start with a text box in use, unless they open Just Talk or the tile. They assume the Accessible set-up, where More sits beside the Ready Bead.

| Task | Switch Access | Voice Access |
|---|---|---|
| **Dictate** | 1. Select the Bead. <br>2. Wait for the open cue; speak. <br>3. Select Done. | 1. "Tap Just Talk". <br>2. Wait for the open cue; speak. <br>3. "Finish dictation", or pause if auto-finish is on. |
| **Go on after a pause** | Select Resume, or Done to finish. | "Tap Resume", or "tap Done". |
| **Cancel, recover** | 1. Select Cancel. <br>2. Over a minute: select "Cancel it". <br>3. To get it back, select Recover, or open it in History. | 1. "Tap Cancel". <br>2. Over a minute: "tap Cancel it". <br>3. "Tap Recover", or open it in History. |
| **Cancel while it is Working** | 1. Select the Bead. <br>2. Select Cancel on the strip. | 1. "Tap Just Talk". <br>2. "Tap Cancel". |
| **Start the next one** while the last is Working (M2) | 1. Select More. <br>2. Select Start the next one. | 1. "Tap More". <br>2. "Tap Start the next one". |
| **Undo** | 1. Select Undo beside the Bead. <br>2. If it has gone: More, then Undo. | 1. "Tap Undo". <br>2. If it has gone: "tap More", "tap Undo". |
| **Insert last** | 1. Select More. <br>2. Select Insert last. | 1. "Tap More". <br>2. "Tap Insert last". |
| **Switch Mode** (M2) | 1. Select the Mode chip, or More, then Mode. <br>2. Select the Mode. | 1. "Tap" and the Mode's name on the chip ("tap Everyday"), or go through More. <br>2. "Tap" and the Mode's name. |
| **Text was not confirmed** (*Check it*) | 1. Look for the text. <br>2. If it is not there, select Insert again or Copy. | 1. The same. <br>2. "Tap Insert again" or "tap Copy". |
| **Text was kept** | 1. Select Insert here, Copy or Retry on the card. <br>2. Later: History, the item, Insert. | 1. "Tap Insert here", "tap Copy" or "tap Retry". <br>2. Later: the same in History. |
| **Hide, bring back** | 1. More, Hide, then one of the three choices. <br>2. Back: the tile's panel, "Bring back" in the notification, the app shortcut, or Health. | 1. "Tap More", "tap Hide", then "tap" and the choice. <br>2. Back: the same four places. |
| **Move** | 1. Select More, then Move. <br>2. Select an edge, or step up or down. | 1. "Tap More", "tap Move". <br>2. "Tap Left edge" or "tap Up". |
| **Switch off for a bank, and back** | 1. Open the tile's panel or the app shortcut, select "Switch off for your bank". Both need a hold; without one, open Just Talk, then Health, and select it there. <br>2. Back: the shortcut from JT-ACC-18. Without it, select the tile or open Home; both lead to the guided path. | The same, by name. |
| **Reset** | 1. Open Just Talk, then Health. <br>2. Select "Reset the Bead's look and position". | The same, by name. |

- **Without the Accessible set-up, More from rest opens the microphone for a moment.** It takes two steps: the Bead, then More on the pill. Opening More closes the microphone again, and a session with nothing said leaves no trace (brief §6.3). By voice, the words "tap More" may themselves be captured; the session is then paused, not dropped, and needs "tap Cancel".
- **Finish by voice with "finish dictation" or auto-finish, not "tap Done".** Just Talk removes its own command from the text, but would type the words "tap Done".
- **JT-ACC-19 Position without dragging.** The app's Bead screen has the side and height as buttons, with the same steps as Move. This route never opens the microphone, so it serves people who cannot drag and do not use the Accessible set-up.
- **Voice Access is the least certain route** (§14). Whether it also acts on, or types, words meant for Just Talk is not established.
- The Fix card, Edit by voice and Ask (all M2) follow §3.4.

## 7. Seeing

### 7.1 Contrast in the Beacon skin

Ratios are WCAG 2 contrast **[computed]**. All pairs and the ring construction: design-language §3.2 and §3.3.

| Foreground | Background | Ratio | Floor | Verdict |
|---|---|---|---|---|
| Ink `#101728` | Porcelain `#F7F7F5` | 16.66 | 4.5 | Text, both ways round |
| Slate `#5A6275` | Porcelain | 5.69 | 4.5 | Secondary text on light |
| Slate | Mist `#ECEEF2` | 5.26 | 4.5 | Secondary text on quiet fills |
| Slate | Ink | 2.93 | 4.5 | **Never** |
| Slate Light `#9AA3B8` | Ink | 7.07 | 4.5 | Secondary text on the overlay |
| Slate Light | Paper `#FFFFFF` | 2.53 | 4.5 | **Never** |
| Ink | Beacon `#FF5A1F` | 5.73 | 4.5 | Glyph on a listening Bead |
| Porcelain | Beacon | 2.91 | 3 | **Never**, as glyph or as edge |
| Mint Deep `#0B7A4B` | Porcelain | 5.02 | 4.5 | Passed checks, in the app only |
| Raspberry Deep `#C2185B` | Porcelain | 5.48 | 4.5 | Failed checks and destructive actions, in the app only |
| Line `#DDE0E6` | Porcelain | 1.23 | 3 | Decoration; never the only edge of a control |

No single fill is safe over every app: Beacon fails 3:1 over a light one, and Just Talk takes no screenshots, so it cannot measure what is behind it. Every overlay shape therefore carries a permanent two-tone edge, Ink then Porcelain, that does not fade with the fill.

### 7.2 One hue

On the Bead, colour says one thing: the microphone is open. *Done* and *Needs you* are Ink and Porcelain for three reasons: a second colour would make the first a code to learn; pass and fail colours are the ones people confuse (§7.3); and a coloured *Done* would blur the moment the hue vanishes. The size step and the timer each say the same thing as the hue, so nobody needs to see it. Ready and Listening share the microphone glyph; outline, size and timer tell them apart. The word "Listening" is set in Ink or Porcelain, never in the hue.

### 7.3 Greyscale and colour vision

Simulated at full severity with the matrices of Machado and others (2009) **[computed]**: a simulation, not a test with people. The research does not cover the matrices, so check them against the paper before relying on a figure. Difference is CIEDE2000; under 10 counts as too close †.

| Pair | Measure | Typical | Protan | Deutan | Tritan | Greyscale |
|---|---|---|---|---|---|---|
| Beacon and Ink (Listening against Ready) | Contrast | 5.73 | 4.13 | 6.80 | 4.78 | 5.73 |
| Mint Deep and Raspberry Deep (pass and fail) | Difference | 70.6 | 26.3 | **3.6** | 60.7 | **2.2** |
| Beacon and Raspberry `#FF4F8B` | Difference | 27.7 | 34.2 | 19.0 | **5.4** | **0.0** |

Listening stays above 3:1 against Ready throughout. Pass and fail are close to identical for deutan vision and in greyscale, so the word beside them is required. Raspberry can look like Beacon, so it stays off the overlay.

Checks for every built-in skin: the five looks at 28 dp, in greyscale and each simulation, with motion off; and with the phone's colour inversion on, where size and timer must still read.

### 7.4 Text at 200%

- All overlay and app text follows the system font size. `live_text.scale_pct` (85–200%, M2) multiplies on top, for the person's own words.
- **The pill.** When the widest contents it can hold, "Starting…" included, do not fit in the screen width minus 16 dp, in this order: Pause moves into More; then level and timer take a first row and the buttons a second. Done keeps its position in both layouts, and the layout does not change during a dictation.
- **The hold readout, its labels, the Mode chip, the first-time label and segments** grow in height with the text; sizes in bead-spec §3 and §7 are minimums. Segments that no longer fit stack as rows.
- **The bottom bar** is the one exception (JT-ACC-11): its labels stop growing at 130%.
- **Strips** wrap to two rows, then drop their explanatory caption. A button's word is never dropped or cut.
- **Cards** never scroll, with the one exception below (brief §6.5). A card that does not fit cuts the person's text to four lines, then two, and "Show all" opens the half-sheet (bead-spec §9). The main button is always visible.
- **The *Kept* card, one step further.** If it still does not fit, as at 200% text on a small phone, "Also in History." drops out, Retry moves into More, and the text shows two lines and scrolls.
- "Tap to talk" wraps to two lines.
- In the app, rows grow; two-column layouts become one column at 130% and above †.

### 7.5 Reduced motion

Follows Android's "Remove animations", read as an animation scale of zero (research 10 §D.6, secondary source), or `bead.motion` set to reduced. Timings: bead-spec §16.

| Movement | Reduced-motion equivalent |
|---|---|
| Morph between looks | A cross-fade of at most 100 ms, with no in-between shapes |
| Growth into Listening; shrinking when idle, and growing back | The new size, at once |
| Edge following the voice | A still scallop with a ring in five steps, changing at most three times a second † |
| Travelling edge while working | A still wavy edge, a centre dot that alternates once a second, and the word "Working" |
| Panels growing from the Bead | A fade in place, 100 ms at most |
| Sliding out of the way | Fades out, then in at the new place |
| Hue on and off | Unchanged: it never fades |

Nothing flashes more than three times a second, with or without reduced motion.

## 8. Reaching and pressing

| Need | Design |
|---|---|
| **Size** | 48 dp target at every size; Bead up to 96 dp. Touches outside the target reach the app underneath, except on Live text, which takes and ignores them so that nobody types on keys they cannot see. |
| **Slow or quick presses** | A quick lift is a tap, and so is a hold let go on the Bead within about 600 ms with no speech (JT-BEAD-01). |
| **Hold threshold** | 150–1,000 ms; default 250 ms, or the phone's "touch and hold delay" if the person has changed it. On a Working Bead the microphone opens only once the hold is confirmed (M2). The setting has a try-it area that shows "tap" or "hold" for each press †. |
| **No holding** | In the Accessible preset a long press is a tap. Holding is never required. While the Bead is Working, Start the next one (M2) does what a hold does: as an accessibility action and, in the Accessible set-up, under More. Waiting for Done does the same, so it needs no visible control elsewhere. |
| **Double presses** (JT-ACC-20) | A second press within 500 ms of the last one, on the Bead or the same key, is ignored. Otherwise a tremor could start and stop a dictation. A press on a Working Bead cancels nothing. If double-tap is on, it is read first. |
| **Drift** (JT-ACC-21) | In the Accessible preset the finger may drift 24 dp † before a press becomes a drag. A drag of less than that puts the Bead back where it was. |
| **Hold targets** | Act only on release, so sliding off is always safe. |
| **Reach** | The Bead can sit on either edge at any height; its controls mirror to that side and its panels grow from it. Done and Cancel are at opposite ends of the pill. The Bead rests clear of Android's own floating accessibility button, which sits on the same edge (bead-spec §11). |
| **Dragging** | Move and Hide have buttons (§3.3, §6). A finger that rests before it drags opens the microphone; the buttons in JT-ACC-19 never do. Every slider has a minus and a plus button with 48 dp targets, named with the setting ("Size, smaller"); reordering has Move up and Move down. |
| **Unusual speech and long pauses** | Voice detection never discards audio in hold-to-talk (JT-CAP-05). Hands-free, a doubtful level counts as speech too, so the "Still there?" countdown to *Cancelled* starts only when nothing above the room's noise is heard. A session with only doubtful sound is never cancelled: after the long-silence time, 120 s †, it pauses, and Resume goes on. Auto-finish is off by default and goes up to 10 s. Tidy removes stutters and repeated words; Exact keeps every word. How well any engine recognises atypical speech is not established; the clip set (JT-QA-01) includes it where volunteers agree, and results are published per group (T8). |

## 9. Thinking and remembering

- **One passing element** after a dictation (JT-QUIET). Everything else waits in History behind a dot.
- **Plain sentences.** One sentence, one main button, and who is responsible (JT-SUP; copy.md owns the rules).
- **Same words, same places.** Done stays at the Bead's old spot, Cancel furthest from it. Each outcome has one word in the strip, History and speech.

| What you did | How to take it back |
|---|---|
| Inserted text | Undo last; Original brings back the recogniser's text, before any change |
| Cancelled | Recover, or History for 24 h |
| Hid the Bead | Bring back, from the tile's panel, the notification, the app shortcut or Health |
| Moved it | Move again, or reset |
| Accepted a learned rule (M2) | Undo it in the rule list |
| Applied a preset, import or reset | "Undo last change"; the last ten states are kept |
| Turned on Bank mode | The shortcut (§5), or the guided path from the tile or Home (§6) |
| Deleted a dictation or note, one or many | Restore, in Recently deleted (§3.4). "Delete everything" cannot be taken back, so it asks first. |

## 10. The Accessible and High-visibility presets

**Accessible** changes how the Bead is *used*. **High-visibility** changes how it *looks*. Brief §11.1 gives Standard's size and opacity, and brief §10.3 says what Accessible contains, "Stay" on the Just Talk keyboard included. The other values are proposals from modes-and-customization §11.1, which wins if they drift.

| Setting | Standard | Accessible | High-visibility | Why |
|---|---|---|---|---|
| `bead.size_dp` | 56 | 64 | 64 | Easier to find and hit |
| `bead.idle_opacity_pct` | 100 | 100 | 100 | Never faded |
| `bead.label.show` | first three | always | always | Words beside the shape |
| `bead.outline.strong` | off | on | on | Double-width edge |
| `bead.more_beside_ready` | off | on | off | More without opening the microphone |
| `bead.sounds` | with a screen reader | always | always | All four sounds, even without a screen reader |
| `live_text.scale_pct` (M2) | 100 | 130 | 130 | Larger words |
| `bindings.active_set` | default | tap only | default | No hold, no slides |
| `capture.no_speech_cancel_s` | 8 | 30 | 8 | Time to begin speaking |
| `gesture.drift_allowance_dp` (JT-ACC-21) | system | 24 † | system | Room for a tremor |
| `insert.review_window`, where a Mode or rule presses send (M2) | 2 s † countdown; wait for Insert while an assistive service runs | wait for Insert | as Standard | A message that has been sent cannot be taken back |
| `keyboard.after_insert` | return; stay while an assistive service runs | stay | as Standard | Undo stays in reach on the Just Talk keyboard |

The same in all three: `bead.skin` Beacon; `bead.idle` stay; `bead.readouts` off; `bead.motion` follow system; `bead.haptics` full; and from M2 `bead.mode_chip.show` auto and `live_text.show` hands-free only.

**JT-ACC-22 Offering it.** The Accessible set-up ships in M1b with these values; the other presets come in M2.

- It is offered at first run, or later when a service is first seen, if TalkBack (including a phone maker's version), Switch Access or Voice Access is on. Any app can read which services are enabled **[source]** (research 11 §2). Just Talk matches a short bundled list, because other kinds of app use accessibility services too.
- It asks before applying, once per service. What was detected never enters diagnostics.
- It is always available by hand on the Bead screen, because low vision and tremor cannot be detected.
- It takes a restore point and changes no red switch.
- Two questions follow, each skippable: "Finish by itself when you pause?" (off, or 1–10 s) and "Start with a key or switch?" (a red switch, so it confirms). When Voice Access is the service detected, the first shows with On preselected and says that it is the only way to finish by voice in a language without live text.

**JT-ACC-23 TalkBack switched on by mistake** (JT-ONB-05). One reviewer of another product got stuck in TalkBack after following set-up steps (research 12 §5.18). The guide names the exact row to press. If TalkBack was off before the Settings trip and on after it, Just Talk says so and shows how to turn it off. The test is in §13.

## 11. App screens

| Screen | Headings | Focus order and notes |
|---|---|---|
| **First run** | One per step, by name, never "1 of 5" | Heading, reason, main button, then "Not now" and Back, which every step has. The before-and-after example is text, labelled in words. A finance-app warning (JT-ONB-03) is read before the permission button. No step relies on a video. The practice step says where the Bead is ("right edge, half way down") and waits. With the tap-only bindings, or while an assistive service runs, it leaves out the hold tasks. While an assistive service runs, Allow only grants the microphone: focus returns to the Bead, and the recorder waits for a press. |
| **Home** | Home; latest dictations; Notes (M2) | The status line first, which links to Health, then "Dictate a note", a dictation still kept for the person, if there is one, the latest dictations, and Notes. Until the first dictation has landed, the short lesson comes after the status line. "Dictate a note" opens the capture screen, which follows §4. |
| **History** | History; one per day | Search, then the list. Each item is one node: outcome, first words, app, time. Its buttons, Copy among them, are also actions. "12 results" is announced after typing stops. |
| **One dictation** | Your words; Changes; Receipt | Changes are read in words: "um, removed", never shown by strike-through or colour alone. |
| **Modes, Words** (Modes M2) | Screen name; group names | Rules are read as a sentence: "In Messages, use Word for word". |
| **Bead** | Presets; Look; Feel; Behaviour; Gestures | Look, Feel, Behaviour and Gestures are pages of their own. The preview is described in text ("64 dp, right edge, labels on") and updates when a value changes. |
| **Settings** | Section names | Search first. "Changed from default" is in the text, not only a dot. |
| **Health** | Working or not working, then one per check | Each row: name, state word, fix button. Health also has the reset and, while the Bead is hidden, the reason with "Bring back"; neither needs a hold. The state of a prevention step is one of four: Detected, You marked this done, To do, Check again after the update. |
| **Half-sheets** (Mode and language, Hide…, History, Notes, a long answer) | Sheet title | Title takes accessibility focus; closing (§3.4, rule 3) returns it to what opened it. |

Rules for every screen:

- **Headings** are marked as headings, one screen title each, no skipped levels.
- **Focus order** follows reading order. The five destinations come last and say which is selected. Focus is never lost after a delete: it goes to the next item.
- **Forms.** Every box has a visible label that stays while typing. Errors are words with an icon, under the box, spoken when they appear and included in the box's description. The first error takes focus on submit. Paste always works, including for provider keys. Nothing is asked twice in one flow.
- **Sliders and steppers** speak value and unit ("56 dp") and move in steps. The minus and plus buttons come after the value in focus order, and each press speaks the new value.
- **Empty screens** say in one sentence what will appear there. Their button, where there is one, follows it.
- **Progress** (model downloads) is announced at the start, every 25% † and at the end, never while the microphone is open.
- **Keyboard focus** shows the ring in design-language §10.2: 3 dp, Ink on light and Porcelain on dark. Never Beacon.
- **Language.** Dictated words carry their language, so a screen reader can pick the right voice. Support is **[spike]**.

## 12. WCAG 2.2 AA checklist

A yardstick: WCAG is written for web pages. The research confirmed only 2.5.7 and 2.5.8 with W3C (research 10, log 25); check the rest against the published standard before claiming conformance. **Design** means designed to meet it, not tested.

| Criteria | Features, and how they meet it | Status |
|---|---|---|
| 1.1.1 Text alternatives | JT-ACC-05: node labels §3; icons in the app | Design |
| 1.2.1–1.2.5 Time-based media | JT-HIST: audio has its transcript. JT-ONB: no video-only instructions | Design |
| 1.3.1, 1.3.2 Structure, sequence | §3.2, §11 | Design |
| 1.3.3–1.3.5 Senses, orientation, input purpose | Help names controls by their word; no screen is locked to one orientation; no form asks for personal details | Design |
| 1.4.1 Use of colour | JT-ACC-04, §7.3 | Design |
| 1.4.3 Contrast | JT-ACC-03, JT-STU-01 | Computed |
| 1.4.4, 1.4.10 Resize, reflow | JT-ACC-11, §7.4. The labels of the bottom bar stop at 130% | Design; **Gap** for that bar |
| 1.4.11 Non-text contrast | JT-ACC-02, JT-STU-01 | Computed; screenshot test |
| 1.4.2, 1.4.5, 1.4.13 Audio control, images of text, hover | JT-HIST playback has Stop; no images of text; nothing appears only on hover | Design |
| 1.4.12 Text spacing | No equivalent Android setting established | Not applicable |
| 2.1.1 Keyboard | App: yes. Bead (JT-SRF-06): up to three keys for start and finish, Cancel and Undo; the rest needs the app or an assistive service | **Gap** for the rest |
| 2.1.2 No trap | §3.4 rule 3 | **Spike** |
| 2.1.4 Single-key shortcuts | JT-SRF-06: each key is off until chosen, and can be changed | Design |
| 2.2.1, 2.2.2, 2.3.1 Timing, moving content, flashes | JT-ACC-07, JT-BEAD-02, §3.4 table; §7.5 | Design |
| 2.4.1–2.4.7, 2.4.11 Navigation and focus | §11; JT-BEAD-04 keeps the Bead off the caret line; sheets scroll the focused box into view | Design |
| 2.5.1, 2.5.4 Gestures, motion | JT-ACC-06, JT-ACC-08: no multi-finger, path or motion gesture needed | Design |
| 2.5.2 Pointer cancellation | JT-BEAD-01 opens the microphone during a press; Cancel (JT-CAP-09) and Undo reverse it | Design |
| 2.5.3 Label in name | §3.2 | Design |
| 2.5.7 Dragging | Move in More, JT-ACC-19, §8 | Design |
| 2.5.8 Target size | JT-ACC-01 is stricter | Design |
| 3.1.1, 3.1.2 Language | JT-LANG, §11 | **Spike** |
| 3.2.1–3.2.4, 3.2.6 Predictable, consistent help | §9; Settings opens from all five destinations; Health and "Report a problem" in fixed places | Design |
| 3.3.1–3.3.4, 3.3.7 Errors, redundant entry | §11 forms; restore points (JT-STU-10); Recently deleted (§3.4) | Design |
| 3.3.8 Accessible sign-in | JT-PRIV-01: no account; keys can be pasted. The optional lock on History, Notes, the Access log and Stats by app (M2) takes a fingerprint, face or PIN, asks for the same check when it is switched off, and never blocks a dictation | Design |
| 4.1.2, 4.1.3 Name, role, value; status messages | JT-ACC-05, §4.3 | **Spike** on the overlay |

## 13. Test plan

**On every build.** The tests named in §2; every overlay node has a role, a name and at least one action; no image without a label or a decorative mark; no string in a Just Talk window under 4.5:1.

**The spike, then every release.** The spike uses one Pixel and one Samsung phone. Releases use the three reference phones (brief §2.1) and Pixels on Android 13 and the newest version, each with its maker's TalkBack.

| Tool | Script | Passes when |
|---|---|---|
| **TalkBack** | Every task in §6, by swiping and by exploring. All of §11. | No sighted help; focus enters and leaves the overlay; each action does what its button does |
| TalkBack, swiping (S8) | Swipe to the Bead, to its strip, card, Mode chip and More button, and off again, first with the FloatingActionButton class name on each window's root, then without it. Google's and Samsung's TalkBack | Every node is reached and left by swiping in at least one of the two; which one is recorded for each TalkBack |
| TalkBack, first time | "Just Talk ready" is heard on the first three appearances and not on the fourth. T9: find the Bead and insert a sentence | Both hold; T9 is five of five within 30 s |
| TalkBack, by mistake (JT-ACC-23) | At the Settings step of first run, turn on TalkBack instead of Just Talk and go back to the app | Within 2 s † Just Talk says that TalkBack is on and shows how to turn it off. The way out works with TalkBack running and ends at the step the person left. |
| TalkBack on the phone speaker | 20 dictations †, five interrupted by a notification | No Just Talk speech in any recording; no screen-reader speech in the 15 uninterrupted ones. In the other five it is counted and published. |
| TalkBack, focus speech | On the phone speaker, move to Pause, More, Cancel and Done while speaking; then Resume | The dictation pauses at each move and goes on after Resume; none of the four names, and no state word, is in the transcript |
| **Braille keyboard, braille display** | Bead appears; outcome reaches the display | Both true |
| A third-party screen reader | §6 "Dictate" and "Undo" | Works, or is listed as a known issue |
| **Switch Access** | §6, one switch with auto-scan and two switches. Count steps to the Bead and to Done. | Every task finished; nothing expired while stepping |
| **Voice Access** | §6. Record which app hears, types and acts on each phrase, "finish dictation" first. | No duplicate or stray words in 20 dictations †; "finish dictation" ends the dictation and leaves Voice Access listening |
| **Quiet and atypical speech** | Whispered and atypical clips (JT-QA-01), hands-free, on the default settings | None is cancelled while the speaker is talking |
| **Accessible set-up, and each assistive service** | First-run practice to the end. A rule that presses send (M2), left alone for 60 s | Every practice task can be done; nothing is sent |
| **Android's floating accessibility button on** | Show the Bead at its first position, on both edges, with the keyboard open and closed | Neither covers the other |
| **External keyboard only** | Start, finish, Cancel, Undo, all app screens | §12 row 2.1.1 as written |
| **Display settings** | 200% font, largest display size, bold text, colour inversion, colour correction, magnification, animations off, dark theme | JT-ACC-04, 11 and 12 hold |
| **System sound off, haptics off** | One at a time | The other cue still marks open and close |

**With people**, before M1b leaves beta †: at least three screen-reader users, two switch users, two who control the phone by voice, two with tremor, two with low vision, and two whose speech is atypical. They are paid and use their own phones and settings. A finding that stops a task blocks the release.

## 14. Designed but unproven

| Claim | Depends on | If it fails |
|---|---|---|
| TalkBack reaches and leaves the Bead by swiping | A special case for floating action buttons in Google's TalkBack, and other makers' versions having it (§3) | The key, the tile and the Just Talk keyboard become the screen-reader route, and T9 must change in the brief |
| Focus follows the Bead into the pill | Focus across two overlay windows | Draw the pill in the Bead's own window † |
| Custom actions show in TalkBack and Switch Access | Same as the first row | More, as a sheet in Just Talk's own window, carries every action; opening it may cost the text box its focus |
| "Tap Just Talk" starts a dictation | Voice Access seeing overlay nodes | Any other way the spike finds for it to reach the overlay; then the key |
| Voice Access and Just Talk can listen together | Shared microphone | Publish the limit and the working order of steps in Health |
| "Finish dictation" is not a Voice Access command and is not typed by it | Voice Access's command list | Another phrase, or auto-finish |
| Up to three keys ship in M1b | How phone makers' consent screens describe key filtering | The keys move to M2, and the first public build does not declare them |
| No screen reader reads the state into the open microphone when no event is sent | A check on other makers' screen readers | The node goes on returning the state from before the start until capture has ended |
| The wait keeps screen-reader speech out | The signal from playing audio, with Samsung's TalkBack and other speech engines | A fixed delay, and the headphones advice |
| Outcomes are spoken from an overlay | An announcement mechanism that works there | A sound per outcome, and the state read on focus |
| Opening and closing give a haptic | Haptics from an overlay (S3) | The sound alone marks them, and JT-ACC-10 is not met with sound muted |
| Holding the tile opens its panel | Phone makers' versions of Quick Settings (S3) | Bank mode, bringing the Bead back and the reset are reached from Health and the app shortcuts |
| The on-screen accessibility button turns Just Talk back on | Phone makers' settings | Guided path only |
| The Bead can find that button and stay clear of it | The list of windows, and phone makers' versions (S16) | Its usual place is kept free on that edge while a button shortcut is assigned |

Advanced Protection on Android 17 blocks accessibility services not declared as accessibility tools **[vendor]** (research 08 §6.1), so it would take the Bead from some of the people it helps most: an input to D3.

## Open questions for the brief

None at revision 4.
