# The Bead: interaction specification

**Status:** follows design brief revision 4; not built and not tested on a phone.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4. The brief wins over this file.
**Read this if you are…** building the overlay, its touch handling or its panels; drawing any Bead state; or writing tests for `JT-BEAD`.

The Bead needs Android 13 or later. Everything here ships in M1b unless marked M2 or M3.

## 1. How to read this

| Mark | Meaning |
|---|---|
| **[source]** | Verified at source: the research read the platform code. |
| **[vendor]** | Vendor documentation. |
| **[spike]** | To prove in a spike (§20 says which). |
| **†** | A value to tune in testing: the brief marks it so, or gives none and it was chosen here. |

No mark: from the brief. Nothing was tested on a device. Sizes are in dp. "Dock side" is the screen edge the Bead rests on; "centre side" is the other way.

Owned elsewhere: build geometry, edges, springs and haptic constants in [`design-language.md`](../design/design-language.md); wording in [`copy.md`](copy.md); outcomes in [`insertion-engine.md`](../architecture/insertion-engine.md); windows and services in [`android-integration.md`](../architecture/android-integration.md); assistive services in [`accessibility.md`](accessibility.md); setting ids and ranges in [`modes-and-customization.md`](../product/modes-and-customization.md).

## 2. Principles

1. **One writer.** Only the state machine in §6 sets look, size, state text, haptic and sound.
2. **The microphone drives the hue.** It is open from the moment the recorder starts to the moment it stops. Hue and size change in the first display frame after each, with no fade. The timer, the open cue and the word "Listening" wait for the first audio frame.
3. **The microphone is never open where the Bead cannot show it.** If the Bead must disappear, the dictation pauses.
4. **Only a touch, key or command opens the microphone.** Unlocking the phone or ending a call never reopens it, and Android's accessibility shortcut turns Just Talk on and off instead (D20).
5. **The spot under the thumb is stable.** Start and finish are one place, and nothing moves under a finger.
6. **Everything timed has an untimed twin** in More, the accessibility actions or History.
7. **The overlay never takes focus.** Taking it would end the text box's session (inference, research 08 §3.3; one project reports it for web pages, research 14 §3.4).

## 3. Anatomy and sizes

| Part | Size | Notes |
|---|---|---|
| Resting Bead (every look except Listening) | 56 default, 28–96 | 8 from the edge, or further in where the back gesture starts (§11). |
| Listening Bead, in a hold | 76 (1.36 × resting size, and at least 12 larger) | 6 from the edge. Grows away from the nearest obstacle in §11. |
| Touch box | Visible size, never under 48 × 48 | Shifts to the centre side if the edge would clip it. |
| Ready, shrunk by *When idle* (§10) | 28 | Its touch box does not change. |
| Tab | 16 × 56, centre-side corners radius 10, with a 3 × 20 bar | Touch box 48 × 56. |
| Mode chip (M2) | 32 high in a 48 touch box | 8 above the Bead's touch box, flush with its dock side. Its own touch box extends upward. |
| More button, Accessible set-up only | 48 | Beside the Ready Bead, 8 from its touch box on the centre side. It opens More without opening the microphone. It stays on screen while Working, so that "Start the next one" is in reach (M2). |
| Strip | 48 high per row, at most two rows; the pill is 56 | 8 from the Bead. |
| Card | Radius 20, padding 16, width at most 420† | 8 from the Bead. |
| Half-sheet | Full width | Rises from the bottom edge, over the keyboard. |
| Badge | 18 circle, 10 icon | §4. |

Strips, cards and sheets grow with the system text size, not with the Bead. So do the hold readout, its labels, the Mode chip and the first-time label: their heights here and in §7 are minimums (accessibility.md §7.4). No strip or card is wider than the screen minus 16.

**Touch boxes** never overlap. Separate controls are at least 8 apart. Parts of one component may touch: the pill, list rows, segments, tiles of one grid, the bottom bar. Inside a strip or card, an action that types, removes or sends text keeps 8 to its neighbour. For words inside running text, a touch goes to the nearest word that can be tapped, so their boxes do not overlap.

**Outline rule.** Every floating shape ends in two tones, Ink then Porcelain, each at least 1.5 wide, so one of them always has 3:1 against what is behind it (design language §3.3). Idle opacity (20–100%, default 100%) fades only the fill; ring and glyph stay opaque. It starts 4 s† after the last touch, the same delay as *When idle* (§10), and ends at touch-down.

**Windows** (flags and layers: android-integration.md §4).

- The overlay draws above the keyboard and the notification shade in open-source Android **[source]** (research 08 §3.1). By the same layer numbers nothing hides it on the lock screen either (inference), so §10 must. Phone makers' builds: **[spike]**.
- There is one window for the Bead, sized to its touch box and never resized while a finger is down, one each for the Mode chip and the More button, and one for the open strip, card or sheet. Touches outside them reach the app **[vendor]** (research 08 §3.3).
- A layer that takes no touches holds whatever is drawn outside the Bead's box: rings, shadow, the grown Listening Bead, labels, the hold targets and the Hide… target. Targets are tested against the touch that began on the Bead **[spike]**.
- Surfaces that show the user's words are marked sensitive. Whether Android then blanks them in a screen share is not established: for an overlay the research has only the secure-window flag, by inference (research 08 §3.4) **[spike]**. Until that spike passes, no copy promises blanking, and the "Presenting" rule (§10) is the protection.

## 4. The five looks

| Look | Silhouette | Glyph | Fill · glyph · edge |
|---|---|---|---|
| **Ready** | Soft square | Microphone | Ink · Porcelain · Porcelain |
| **Listening** | Nine-lobed scallop, a size larger | The same microphone | Microphone hue · Ink · Ink then Porcelain |
| **Working** | Circle with a travelling wavy edge | Centre dot | Porcelain · Ink · Ink then Porcelain |
| **Done** | Smooth circle | Check for *Inserted* only; question mark for *Check it*; `copy`, `note` or `share` for text sent elsewhere by design | Ink · Porcelain · Porcelain |
| **Needs you** | Soft diamond | Exclamation mark | Ink · Porcelain · Porcelain |

**Ready and Listening** share the microphone; outline, size and timer tell them apart. **Hold and hands-free** share silhouette, glyph, hue, meter and timer. In a hold the Bead itself is the scallop. Hands-free, a 48 scallop with the microphone sits in the pill, always its brightest and largest item, and the pill is the size step: 56 wide becomes 244.

**The meter.** Lobe depth follows the real microphone level. Silence keeps shallow lobes, so Listening never looks like Done; no signal at all gives a still edge.

**No look of their own.** *Starting* is Ready until the microphone opens, then Listening without its timer. *Cancelled* is Ready with its strip. *Paused* is the pill with its scallop still and Porcelain, and the timer stopped.

**Modifiers** sit on the Bead's centre side.

| Modifier | Where | Shown |
|---|---|---|
| **Sending pip** (leaving-the-phone arrow; M2, with remote engines) | Lower corner; on the pill, the scallop's lower corner | From the press until the dictation's panel closes, if audio or text leaves the phone. |
| **Will be kept** badge (tray) | Upper corner | On Ready and the tab, before speaking, where JT-INS-08 applies. |

From M2 the dock-side upper corner can hold one mark: the learning mark while the learning window (JT-DICT-03) is open, else a dot of 8 while a proposal waits in History.

## 5. How a touch is read (JT-BEAD-01)

| Quantity | Value | Rule |
|---|---|---|
| Slop radius | 8† | Or the platform's own touch slop if larger (value not established). 24† in the Accessible set-up. |
| Press | 100 ms after touch-down | Still inside slop: the recorder starts. Fixed. |
| Hold threshold, *T* | 250 ms | The callout opens: level, timer and targets. The system "touch and hold delay" replaces 250 ms only if the user has changed it. A value set in Just Talk (150–1,000 ms) wins over both. |
| Forgiving press | Hold released on the Bead by 600 ms, or by *T* + 350 ms† if that is later, with no speech | Becomes hands-free. A doubtful level counts as speech, so a whisper is never thrown away. |
| Slow start | No audio frame 150 ms† after the recorder was asked to start | "Starting…" shows where the timer will be, until the first frame. Hue and size wait only for the microphone. |
| Failed start | No audio frame after 3 s† | Needs you, with another way in (JT-CAP-08). |
| Second press | Within 500 ms of the last one | Ignored, on the Bead, on Done and on the same key (JT-ACC-20), so a tremor does not end a dictation at birth. Fixed. Counted from touch-down to touch-down†, so the next press can follow a longer hold at once. Not applied while double-tap is on. |

A longer *T* moves the limit of a tap, the callout with its timer, and the end of the forgiving press (850 ms at *T* = 500, 1,350 ms at 1,000). It never moves the 100 ms press, the hue or the size step.

- **Drag:** the touch leaves slop before 100 ms. The recorder never starts. A tab takes the full Ready shape, and the Bead follows the finger.
- **Tap:** a lift before *T*. If it lifts before 100 ms, the recorder starts at the lift.
- **Hold:** still down at *T*. Once a touch is a press, moving the finger only aims at the targets; it never moves the Bead.
- **Taken away:** if the system takes the touch, the dictation becomes hands-free. If a call took it, B26 then pauses it.
- **Hardware keys:** up to three on an external keyboard, each off until recorded: start and finish, Cancel, Undo. On the first, a press shorter than *T* acts as a tap, a longer one as a hold without targets.
- **Double-tap** (M2, off by default): a tap waits 300 ms for a second one. A recorder that a press has already started keeps running meanwhile; a second tap drops that recording without a trace†. Flicks and their distances: modes-and-customization §12.3.

## 6. States and transitions

```mermaid
stateDiagram-v2
    state "Ready or Tab" as Rest
    state "Listening (hold)" as Hold
    state "Listening (hands-free)" as Free
    state "Still there?" as Still
    state "Cancel it?" as Ask
    state "Ready to insert (M2)" as Review
    state "Done: Inserted" as Inserted
    state "Done: Check it" as CheckIt
    state "Needs you" as Needs
    [*] --> Hidden
    Hidden --> Rest: rules allow
    Rest --> Hidden: rules forbid
    Rest --> Touched: touch down
    Touched --> Dragging: leaves slop first
    Dragging --> Rest: dropped
    Touched --> Starting: press or quick tap
    Starting --> Hold: audio, finger down
    Starting --> Free: audio, finger up
    Starting --> Needs: refused or no audio
    Starting --> Rest: tap again
    Hold --> Free: tap, Keep listening, touch taken away
    Hold --> Working: released
    Hold --> Cancelled: released on Cancel
    Hold --> Ask: same, after 1 min
    Free --> Still: 8 s with nothing heard, or 120 s without speech
    Still --> Free: speech or touch
    Still --> Cancelled: countdown ends, nothing heard
    Still --> Paused: countdown ends, long silence
    Free --> Paused: Pause, More, call, screen off, password box, app that hides the Bead, other display
    Paused --> Starting: Resume
    Paused --> Working: Done
    Paused --> Rest: 10 min, kept in History
    Free --> Working: Done
    Free --> Cancelled: Cancel
    Free --> Ask: Cancel after 1 min
    Ask --> Cancelled: Cancel it
    Ask --> Paused: Keep going
    Working --> Inserted: the app shows it
    Working --> CheckIt: sent, no signal
    Working --> Needs: kept or problem
    Working --> Cancelled: Cancel
    Working --> Ask: Cancel, after 1 min
    Working --> Review: review is on
    Working --> Starting: hold, next dictation (M2)
    Review --> Working: Insert, or the countdown before a send ends
    Review --> Starting: Keep talking
    Review --> Cancelled: Cancel
    Working --> Rest: no words, or nothing left to insert
    Cancelled --> Working: Recover
    Inserted --> Rest: touch or 10 s
    CheckIt --> Rest: touch or 10 s
    CheckIt --> Working: Insert again
    Cancelled --> Rest: touch or 10 s
    Needs --> Working: Insert here or Retry
    Needs --> Starting: Keep talking
    Needs --> Rest: answered or folded
```

The table is complete; the diagram shows the main paths. "Session" is the text box's editing session, "dictation" is ours. "Rest" is Ready, Tab or Hidden, whichever §10 gives. "Any Listening" includes Still there? Transitions are numbered B1 to B65 so that they are not confused with the brief's tests T1 to T13. The numbers are fixed names, not an order.

| # | From | Event and guard | To | Side effects | Signal (§13) |
|---|---|---|---|---|---|
| B1 | Hidden | §10 gives Ready or Tab | Ready, Tab | The starter model loads, and the default one in apps where you dictated recently (JT-CAP-01) | — |
| B2 | Rest | §10 changes | Rest | Gone within 150 ms of the session ending | — |
| B62 | Ready | *When idle* is Shrink or Tab, and 4 s† pass without a touch | Ready, Tab | Shrink: Ready is drawn at 28. Tab: it folds to the edge | — |
| B63 | Ready or Tab, after B62 | Touch on the Bead, or a dictation started another way | Touched · Starting | The full shape comes back | — |
| B3 | Rest, Done, Cancelled | Touch down | Touched | Open strip closes; its actions stay in More | — |
| B4 | Touched | Leaves slop before 100 ms | Dragging | Hide… target opens | `grab` |
| B5 | Touched | Lifts inside slop before 100 ms | Starting | As B6, at the lift | `tick` |
| B6 | Touched | Inside slop at 100 ms | Starting | Microphone service, journal, recorder and remote connections start; bound to this text box | `tick` |
| B55 | Touched | Press or quick tap during a phone call | Rest | Microphone stays closed. Strip: "You are in a call" | `refuse` |
| B56 | Starting | Microphone open | Starting | Hue and size step: the scallop, or the pill round Done once the finger is up | — |
| B7 | Starting | First audio frame, finger down | Listening (hold) | Meter | `open` |
| B8 | Starting | First audio frame, finger up | Listening (hands-free) | Meter and timer | `open` |
| B9 | Starting | 150 ms without audio | Starting | "Starting…" | — |
| B10 | Starting | Refused, or 3 s without audio | Needs you | Card names the cause. Where a tap cannot open the microphone from the Bead, a small capture screen opens instead, straight away and the first time too (brief §13), or a transparent start where S3 clears one; focus leaves the text box, so the dictation may end in "Insert here?" | `problem` |
| B11 | Starting, Listening (hold) | *T* reached, finger down | same | Callout opens: level, timer, targets | — |
| B12 | Listening (hold) | Lift before *T*, forgiving press, or touch taken away | Listening (hands-free) | Same recording goes on | — |
| B13 | Listening (hold) | Released on Keep listening | Listening (hands-free) | As B12 | `two ticks` |
| B14 | Listening (hold) | Released on Cancel | Cancelled, or Cancel it? after 1 min | As B21, B22 | `close` |
| B15 | Listening (hold) | Released anywhere else | Working | Recorder stops | `close` |
| B16 | Listening (hands-free) | Done, "finish dictation" (or the phrase set for that language) where an engine on the phone gives live text for the language, shown or not, auto-finish, the start key or the tile | Working | Recorder stops | `close` |
| B17 | Listening (hands-free) | 8 s since the start with nothing above the room's noise · 120 s† without speech (§12) | Still there? | 3 s† countdown on the second row | `tick` each second |
| B18 | Still there? | Speech, or a touch on the pill | Listening (hands-free) | Countdown goes | — |
| B19 | Still there? | Countdown ends, after the 8 s · after the 120 s† | Cancelled · Paused | As B21 · As B20 | `close` · `paused` |
| B20 | Hands-free, Still there? | Pause; More or Mode chip after speech; with a screen reader on the phone's speaker, its focus moves to a control of the pill (accessibility.md §4.1) | Paused | Recorder stops; pill offers Resume | `close` |
| B21 | Listening (hands-free), Paused, Working | Cancel, dictation up to 1 min, text not sent | Cancelled | Recorder stops; nothing inserted; kept 24 h by default | `close`, or `tick` if the microphone was already closed |
| B22 | same | Cancel, dictation over 1 min | Cancel it? | Recorder stops. The question does not time out. If Working, nothing is inserted until answered | `close`, if it was recording |
| B23 | Cancel it? | Cancel it · Keep going | Cancelled · Paused (or Working) | — | `tick` |
| B24 | Hands-free, Still there? | More or Mode chip, nothing said | Rest, card or sheet open | Dictation dropped without a trace | `close` |
| B25 | Paused | More or Mode chip | Paused, card or sheet open | — | — |
| B26 | Starting, any Listening | Phone call, screen off, or the Bead must hide: a password box takes focus, another display is connected (§10 rows 1–3), or an app comes to the front where a shipped privacy rule or "Presenting" hides the Bead (§10 row 6). A dictation started in such an app goes on | Paused | Kept in the journal. If the pill has to hide, any open card hides with it, and the notification, which Android is asked to show at once, says that the dictation is paused and safe; both return when they may show | `paused` |
| B27 | Any Listening | Storage low, or no microphone left | Needs you | Recording is safe; card offers to insert it | `problem` |
| B61 | Any Listening | The microphone in use disappears | same | Recording moves to the phone's microphone, and the pill says so. Nothing already said is lost | — |
| B28 | Any Listening | Text box loses focus to anything but a password box, or an app opens that is not one of B26 | same | Pill stays where it is | — |
| B29 | Paused | Resume, or Yes to "Is this your own screen?" where the display paused it | Starting | New audio joins the same dictation | — |
| B30 | Paused | Done · 10 min with no touch | Working · Rest | After 10 min the text is *Kept* in History, never inserted | `tick` · — |
| B31 | Working | Tap on the Bead | Working | Cancels nothing. Strip: "Still writing the last one", with Cancel (B21, B22). If the Slow engine strip is open it stays, because it has Cancel too. Once the text is sent, a tap does nothing until the verdict, 1 s at most | `refuse` |
| B32 | Working | Any new start in M1b. From M2, any but B57 | Working | Microphone stays closed. The strip of B31 | `refuse` |
| B57 | Working | Held to *T* on the Bead, or "Start the next one" in the accessibility actions or, in the Accessible set-up, under More; no other dictation waiting (M2) | Starting | As B6, but only at *T*, because a shorter touch is a tap (B31). The last dictation goes on behind the new one (below) | `tick` |
| B33 | Working | 2 s on a remote engine, on-device text ready | Working | Strip: "Use the on-device result now". It inserts the phone's own text at Tidy, whatever the Mode | — |
| B34 | Working | Remote engine fails, or Rewrite passes its time limit (JT-ENG-02) | Working | The on-device result or the Tidy text is used; the Undo strip says so. A late Rewrite waits in History | — |
| B35 | Working | No words, and nobody spoke · no words, but sound was heard | Rest · Rest, strip open | Ends silently, with a quiet row in History · Strip: "No words found". Either way the audio is kept 24 h† (not with "keep nothing" on), and the session has no outcome and counts in no figure | — |
| B60 | Rest, after "No words found" | Try again | Working | Not the same pass again: no quiet part is skipped, the next engine in the chain is used if there is one, and the user can pick another of their languages | `tick` |
| B64 | Working | The text stages leave nothing: only "um", or all of it taken back | Rest, strip open | Nothing is typed. Strip: "Nothing left to insert". The original stays in History. Audio, outcome and figures as in B35 | — |
| B65 | Rest, after "Nothing left to insert" | Use original | Working | The original goes in, by B38 | `tick` |
| B36 | Working | Text ready, and review is on, or a Mode or rule presses send (M2) | Review | "Ready to insert" card; nothing written yet | — |
| B58 | Review, Needs you: Kept | Keep talking | Starting | New audio joins the same dictation | — |
| B37 | Review | Insert, or the countdown ends, which runs only where send is pressed · Cancel, Close or a tap outside | Working · as B21, B22 | Then B38. Send is pressed only after *Inserted* | `tick` |
| B38 | Working | Text ready, same text box | Working | One write; very long text goes in as several, in order. From here to the verdict there is no Cancel, except that between two pieces of a long text it stops those not yet sent | — |
| B39 | Working | The app shows the change | Done: Inserted | Undo strip | `done` |
| B40 | Working | Sent, nothing confirms within 1 s | Done: Check it | Check it strip; never a second write | `two ticks` |
| B41 | Working | Nothing sent, no text box has focus, an App Rule hides the Bead here (§10 row 6), the text box is proven unchanged, a piece of a long text is not confirmed or was stopped with Cancel, or a share sheet is closed without a choice (M3) | Needs you: Kept | Kept card; for a long text it says which part arrived | `problem` |
| B42 | Working | The text box changed, or may have | Needs you: Kept | Card asks "Insert here?" | `problem` |
| B59 | Working | Text went elsewhere by design: the clipboard or Notes (M2); an app, file or address (M3) | Done, with the `copy`, `note` or `share` icon, never a check | Strip: "Copied", "Saved to Notes" or "Sent to ‹name›" | `done` |
| B43 | Working | No engine produced text | Needs you: problem | Audio safe in History | `problem` |
| B44 | Done, Cancelled | Next touch outside, or 10 s | Rest | Actions stay until the next dictation that ends with an outcome | — |
| B45 | Done: Inserted | Undo, text box unchanged | Rest | Text removed; otherwise it stays and the strip says why | `tick` |
| B46 | Done: Check it | Insert again · Copy | Working · Rest | Looks for the text first. If it is not there, the next allowed rung runs (paste, announced); if none is left, or no look is possible, the text is written once more the same way, after a warning (insertion-engine §4.4) | `tick` |
| B47 | Cancelled | Recover | Working | As if finished normally | `tick` |
| B48 | Needs you: Kept | Insert here or Retry · Copy | Working · Rest | Runs the ladder again (insertion-engine §3.5) | `tick` |
| B49 | Needs you | Outside touch, or tap on the Bead | Needs you, folded | Diamond without card; tap opens it again. While a *Kept* card says "Tap a text box first", a touch that puts the focus in a text box does not fold it, and Insert here becomes active | — |
| B50 | Needs you, folded | *Kept*: 10 s, counted once a text box has had the focus since the card opened. Blocked: the cause is gone | Rest | Kept text stays under Insert last and in History | — |
| B51 | Needs you, folded | Hold, and the microphone works | Starting | As B6 | — |
| B52 | Dragging | Dropped | Rest, or the Hide sheet | §11 | `tick` |
| B53 | Starting | Another tap, Cancel or More | Rest; Paused after a Resume or Keep talking | Start is dropped; nothing recorded | `tick` |
| B54 | Any | Process killed | — | Bead returns at rest; the words are in History (JT-CAP-03). After a crash within two minutes† of starting, or after three crashes in ten minutes, it has the default look and position until the user asks for theirs (JT-REL-10) | — |

- **A session without an outcome** (B24, B35, B53, B64) is not "the next dictation". Undo and More go on serving the last one that had an outcome.
- **Timed closings** (10 s) use the system accessibility timeout if it is longer. A card that opened by itself ignores outside touches for 500 ms†, so a tap already on its way does not dismiss it unread.
- **Blocked before speaking.** If the microphone or model is known to be unavailable when a text box gains focus, the Bead shows Needs you without a card. A tap opens it.
- **A card or sheet the user opened** (More, Fix, Mode and language, Hide, Move) closes on Close or an outside touch and changes no state.
- **When the session ends,** a Done or Cancelled strip goes with it. An unfinished dictation and an unanswered *Kept* card stay, except over an app of B26: there the pill and the card hide until the user leaves it. If the Bead must hide while Working (§10 rows 1–3, or an app of B26), the work goes on, the text is *Kept*, and the card opens when the Bead may show again.
- **Two dictations at once** (M2, B57). Waiting for Done does the same as the hold, so there is no visible control for this outside the Accessible set-up. One dictation waits at most. Results go in in order, each to the text box it started in. The Bead shows the newer dictation, and Cancel acts on that one†. While the microphone is open the older one opens nothing and gives no signal; if it ended as anything but *Inserted*, its strip or card opens when the microphone closes†. Undo and More act on the latest one that finished. Earlier ones are in History.

## 7. The hold callout

Measured from the centre of the Listening Bead, which is 44 from the screen edge. *c* is the centre side, *u* is up. Other Bead sizes keep the same gaps from its edge.

```
              Keep listening   (0, 92u)
  [level  0:04  Let go to insert]  (from 52c, 86u)

  Cancel  (116c, 0)            Bead (0, 0) at the edge
```

| Part | Centre | Size | Label |
|---|---|---|---|
| Readout | Near end at 52c, 86u | Pill at least 40 high, at most 200 wide, ending at least 8 from the far side of the screen | 24 scallop, timer, then what letting go will do, in up to two lines. Until the first audio, "Starting…" stands in for the timer |
| Keep listening | 0, 92u | 48 circle | Beyond the circle, flush with the dock side, about 96 wide, two lines; wider if a word needs it, then moved inward to stay on screen |
| Cancel | 116c, 0 | 48 circle, Porcelain fill | On the centre side of the circle, or above it if there is no room |

- **Arming.** A target arms when the finger comes within 36† of its centre and disarms beyond 44†. Arming fills the target, changes the readout ("Let go to cancel") and gives `arm`; leaving gives `disarm`. Only a release on an armed target acts.
- Where text will be kept, the readout says "Let go to finish". The Mode chip and first-time label go at touch-down.

| Dock | *c* | *u* |
|---|---|---|
| Right edge | Left | Up |
| Left edge | Right | Up |
| Either edge, less than 156 from the Bead's centre to the top safe edge | as above | Keep listening flips to 92 below, its label under it |
| Either edge, less than 114 to the top | as above | The readout flips to 86 below as well |
| Free placement | Toward the farther side edge | Up, with the same flips |
| Keyboard-corner dock | Away from that corner | Up |

**Right-to-left.** Geometry follows the dock side, never the language. A right-to-left interface starts docked left, so *c* is right. Text inside labels and the readout follows the language; the timer runs left to right.

On a screen 320 wide the callout reaches 296 from the dock edge at the default size, with the Bead resting 8 from it. At size 96 the readout has 161 left and wraps to two lines.

## 8. The hands-free pill

The pill is 56 high and 244 wide, or 292 with Pause. From the centre side to the edge: Cancel, scallop, timer, More, Done. Right dock, distances from the screen edge; every touch box is the pill's full height. Left dock is the mirror image.

| Part | Drawn at | Touch box | |
|---|---|---|---|
| **Done**, 44 circle with a 2 Porcelain outline, no fill, and the `stop` icon (a rounded square) in Porcelain | 14–58 | 0–64 | Covers the Bead's whole former box. Not a check: that comes only after Working. |
| **More** | 62–106 | 64–112 | Always present. |
| Timer | 110–146 | none | "Starting…" until the first audio, `0:42`, then `1:02:07`; the pill grows to the centre side. |
| Scallop, 48, with the microphone (about 20) and a Porcelain ring | 150–198 | none | The meter. Dragging it or the timer moves the pill. Dropped past the middle of the screen, it docks on the other side as the mirror image; the microphone stays open. |
| **Cancel** | 202–246 | 198–252 | Furthest from Done. |

- **Pause**, when enabled, takes a 48 slot between the timer and More. **Resume** takes the same slot whenever the dictation is paused, even if Pause is off. Done never moves.
- **Second row,** one thing at a time, in this order: "Cancel it?", "No sound from the microphone" or a change of microphone, "Still there?" with "Stopping in 3" or, before a pause, "Pausing in 3", then the reason for the pause ("Paused. The microphone is closed."), the first-time label, the Mode chip. The chip keeps the place it had above the Ready Bead.
- **Other Bead sizes.** The pill's height is the Bead's size held between 56 and 72†. Done's touch box always covers the Bead's old box: above 56 it grows in both directions, and the other parts shift to the centre side by the same amount. If the pill would pass its maximum width, it wraps as in accessibility.md §7.4.
- A skin may reorder Pause, More and the chip. It cannot move Done or Cancel.

## 9. Panels

Strips and cards are two sizes of one component (brief §6.5). Every card and half-sheet has a Close button.

1. A strip keeps the Bead's vertical centre and grows to the centre side. A caption line goes under the strip, or above it if there is no room. A second row of buttons goes above. *Will be kept* reads from the top: its line first, its button beside the Bead.
2. A wide card ends 8 above the Bead, the caret line and the text it is about, whichever is highest; if it does not fit there, it starts 8 below the lowest of them, over the keyboard. A narrow one, such as More, may sit beside the Bead, clear of the caret line and that text.
3. If it fits nowhere, it cuts the user's text to 4 lines, then 2, and "Show all" opens a half-sheet. What a *Kept* card drops after that, at 200% text on a small phone, is in [accessibility.md](accessibility.md) §7.4.
4. A **half-sheet** holds what the user types into, scrolls, browses or picks from a longer list. One that is only tapped or scrolled, such as Mode and language, Hide or a long answer, is an overlay like the rest: it never takes focus from the text box, and closes with Close or a tap outside, not with Back. One that is typed in, such as Notes, or History with its search, takes focus and also closes with Back; the dictation stays bound to the text box it started in.
5. One panel or sheet at a time. A strip or card has the Bead visible beside, above or below it, and opening one never moves the Bead. The exception is "Is this your own screen?", which opens while the Bead is hidden.

| Panel | Size | Opens | Content, in order | Milestone |
|---|---|---|---|---|
| **Will be kept** | Strip | The first time the badge shows in an app† | "Text will be kept here" · Use the Just Talk keyboard here. Closes as Undo does | M1b |
| **Refused** | Strip | B31, B32, B55 | "Still writing the last one" · Cancel, until the text has been sent; or "You are in a call". Closes as Undo does | M1b |
| **Undo** | Strip | B39 | Undo (acts at once) · Original, after a Rewrite or Custom Mode (M2) · More. The second row holds one caption line, on by default, the first that applies: clipboard used; line breaks held back (JT-INS-10); engine or Rewrite fell back; one offer (M2: a learned rule, JT-MODE-08, or a shipped Mode by kind of app); where the speech was handled ("On this phone"). Readouts such as word count and time are separate, and off by default | M1b |
| **Check it** | Strip | B40 | "Not there?" · Insert again · Copy. Second row: "Sent to ‹app›. It did not confirm.", or that line breaks were held back | M1b |
| **Sent elsewhere** | Strip | B59 | "Copied", "Saved to Notes" or "Sent to ‹name›" (the app, file or address) · More | M2, M3 |
| **No words found** | Strip | B35 | "No words found" · Try again, which also lets the user pick another of their languages. With "keep nothing" on there is no Try again. Closes as Undo does | M1b |
| **Nothing left to insert** | Strip | B64 | "Nothing left to insert" · Use original. Closes as Undo does | M1b |
| **Cancelled** | Strip | B14, B19, B21 | "Cancelled" · Recover. With "keep nothing": "Cancelled and deleted", no button | M1b |
| **Slow engine** | Strip | B33 | "‹Provider› is slow" · Use the on-device result now. Second row: Cancel | M2 |
| **Kept** | Card | B41 | "Kept for you" and one reason · the text · one main button for its cause ([copy.md](copy.md) §4.9; it is Copy where the app or page refused the text) · the other two of Copy, Insert here and Retry · More · "Also in History". More holds Keep talking and, from M2, Save to Notes (JT-NOTE-01). With no text box focused, Insert here waits: "Tap a text box first" (B49) | M1b |
| **Insert here?** | Card | B42 | The Kept card, with the question as its title | M1b |
| **Needs you** | Card | B10, B27, B43 | What is wrong · one sentence, which says whether anything was recorded · one main button · at most one text button. Causes: copy.md §4.10 | M1b |
| **Dictate here?** | Card | First tap where §10 row 11 applies | "‹App› asks keyboards not to learn from this text box" · "Dictations here stay out of History" · Dictate here · Not in this app | M1b |
| **Is this your own screen?** | Card | By itself, the one exception in brief §6.5, after another display is connected (§10 row 3): at once† if that paused a dictation, else at the next text box† | Yes · No, on the phone's own display. Yes: the Bead returns, and a dictation the display had paused carries on. No, or no answer: the Bead stays hidden while that display is connected, and the words are kept. While the question is open, a new start asks it first. After No, a start of the user's own from the tile or a key works and shows the pill; a start by automation (M3) is refused, with the reason. The answer is remembered for that display if Android lets Just Talk recognise it again **[spike]**; if not, the question comes each time | M1b |
| **Ready to insert** | Card | B36 | The app's name · the text, with a switch between original and tidied · Insert, or "Insert and press send" where a Mode or rule presses send · Keep talking · Cancel. Close and a tap outside do the same as Cancel. Where send is pressed, a visible countdown (at least 2 s†, or none) then does what Insert does. The system accessibility timeout lengthens it, and touching or focusing the card stops it. It does not run in the Accessible set-up or while an assistive service runs. There, and wherever send is not pressed, the card waits for Insert. Off by default | M2 |
| **More, after a result** | Card | More on the Undo strip | The text with removed words struck through, tap to restore · Original · Copy · from M2, Try another Mode or language (naming Clear if a correction was left unresolved, brief §7.3). From M2 it is the full **Fix** card, with doubtful words underlined where the phone or engine chain can mark them; tapping one offers hear it, alternatives, say it again, spell it, and after a choice "Always write it this way" (JT-FIX) | M1b, M2 |
| **Edit** | Card | Edit by voice, after the spoken change (JT-EDIT) | Before · After · Apply · Try again · Cancel · "Always do this". Before an engine's first use it names where the selection goes (JT-EDIT-04) | M2 |
| **Ask** | Card, or a half-sheet for a long answer | Ask, after the spoken question | The answer · Insert · Copy · Dismiss. Names the destination as Edit does | M2 |
| **Mode and language** | Half-sheet | Mode chip, More | Up to five pinned Modes, remote ones marked with the pip · up to three languages and Auto · This once, Until I leave, Always | M2 |
| **More** | Card | More on the pill, the More button beside Ready, accessibility action | First, the last result's actions: Undo, Original, Try another Mode, Copy, Recover (a session without an outcome, such as one dropped by opening More, does not clear them) · Start the next one, while Working, in the Accessible set-up (M2) · Insert last · Mode and language · Edit by voice · Ask · Notes · History · Hide… · Move… · Settings for this app. Items not yet shipped are absent | M1b |
| **Hide** | Half-sheet | Hide… target, More | For an hour (this first choice uses, and names, the length set in Bead › Behaviour: 1 minute to 24 hours, default an hour) · In this app (hidden there until the user brings it back) · Until I turn it back on · ways to bring it back · "Other lengths in Settings". Acts on the first tap, or when a paused dictation ends. From M2, after three temporary hides in one app: "Always hide here?" (JT-MODE-08); a yes writes an App Rule | M1b |
| **Move** | Card | More, accessibility action | Left edge · Right edge · Up · Down (40 dp † at a press) · Back to where it started. From M2: Keep it here in this app. The card does not follow the Bead: it opens centred, in the half of the screen away from the Bead, and stays there while the user presses. It keeps room for "Back to where it started" from the start, so no button shifts. Only if the Bead would come to lie under it does the card move to the other half | M1b |
| **Keep the Bead here?** | Strip | Third drag from the same spot in one app (JT-MODE-08) | "Keep the Bead here in this app?" · Yes · Not now · Never ask. No answer counts as Not now | M2 |

While a word, an edit or a question is being spoken from a card, the Bead beside it is Listening like any other time: hue, size step and timer. "Spell it" needs a keyboard, so it opens a half-sheet.

**Live text** (M2) is a layer, not a panel. It shows only while the microphone is open; default hands-free only. Where no engine on the phone covers the language, there is none.

- **With an on-screen keyboard:** inside its bounds, 8 from its top edge and sides, two lines plus a footer (where the audio goes; the Mode).
- **Without one:** attached to the pill on its centre side, at most 420 wide.
- Settled words are full strength; words still changing are dimmer.
- Its window takes touches and ignores them, so nobody types on keys they cannot see. The rest of the keyboard keeps working.

## 10. When it shows (JT-BEAD-03)

The first match from the top wins, and is the reason Health and the tile report ("Hidden here because: banking app"). For a bank, Health and the tile's panel add: "If it refuses to open, use Bank mode."

| # | Condition | Shows | Can be changed? |
|---|---|---|---|
| 1 | Phone locked or screen off | Hidden | No |
| 2 | Password text box that the app masks, or one-time-code text box, as far as it can be recognised (S2) | Hidden, nothing saved | No |
| 3 | Another display is connected, and the user has not said it is their own screen ("Presenting") | Hidden; asks (§9). After No, a dictation the user starts from the tile or a key shows its pill | Yes |
| 4 | A dictation is unfinished (recording, paused, Working or in Review), or a Kept card is open or folded. Not in an app where a shipped privacy rule or "Presenting" hides the Bead (row 6), unless the dictation was started there (B26) | Stays as it is | — |
| 5 | The user hid it, for a time or until turned back on, or paused Just Talk (JT-PRIV-08) | Hidden | Ways back: brief §6.2, and from M2 a shake (below) |
| 6 | "In this app" was chosen on the Hide sheet; a rule hides it here ("Presenting" in a meeting app; for privacy, the banking, payment and password-manager apps on our published list, where the accessibility service reads and types nothing and History keeps nothing; from M2 "Always hide here" and "use the Just Talk keyboard here"); or the Just Talk keyboard is the current keyboard† | Hidden | Yes; the privacy rule from M2, and showing the Bead there asks first |
| 7 | "Only in apps I choose" (a plain list; App Rules take it over in M2), and this is not one | Hidden | Yes |
| 8 | "Only when I call it", and nobody has | Hidden | Yes |
| 9 | No editing session | Hidden | — |
| 10 | Full-screen video, camera, game, or the notification shade without a focused reply | Hidden, best effort **[spike]** | From M2 |
| 11 | The text box asks keyboards not to learn, and this app has not been answered yet | Tab; the first tap asks once instead of recording (§9). A yes moves on to the rows below, and stays out of History by default | Yes |
| 12 | Session active, keyboard dismissed, no hardware keyboard in use | Tab | Yes |
| 13 | Search, address, number or phone text box | Tab | From M2 |
| 14 | *When idle* is Shrink or Tab (default: Stay), and the Bead has been idle for 4 s† (B62) | Shrink: Ready at its smallest size. Tab: the tab | Yes |
| 15 | Anything else, inline notification replies included | Ready | Yes |

- **Signals.** The session comes from the input-method callbacks given to accessibility services on Android 13 and later **[source]**, backed up by focus events; the keyboard from the window list **[vendor]** (research 08 §1.1–1.2). How to recognise a one-time-code box, a box that asks keyboards not to learn, or a hardware keyboard in use is not established **[spike]**.
- **Timing.** Shown within 200 ms†. A gap of up to 100 ms† between two text boxes does not hide it. Removal, fade included, ends within 150 ms.
- **"Presenting"** (rows 3 and 6) is one switch in M1b, with a shipped list of meeting apps; editing it comes with Modes (M2). It covers any other display until the user answers. Desktop modes and monitors count as another display; a tablet's own screen does not. Just Talk cannot detect a screen share.
- **Calling it** (row 8) from the tile's panel, an app shortcut or a hardware key shows Ready until the session ends. `SHOW` from another app (M3) cannot end a hide chosen with "In this app" (row 6).
- **A tap on the tile** starts a dictation. The microphone opens at once, and the tile itself says "Listening". Then the service closes the shade, the pill shows, and the dictation is bound to the text box that takes the focus back within 500 ms†; if none does, it has no text box and Done asks. A second tap opens the shade again, so at the finish too the shade closes before the text box is checked and written to **[spike]**. On a locked phone the tap asks for the unlock first, and the microphone stays closed until then. While Just Talk is paused (JT-PRIV-08) the tap resumes it and records nothing; the next tap dictates.
- **A start where an App Rule hides the Bead** (row 6), shipped or the user's own, from the tile, a key or automation (M3): the pill shows while the dictation runs, but the accessibility service reads and types nothing in that app, in any box, marked or not. The dictation ends *Kept*, with Copy, and says why; Insert here and Retry are not offered while that app is in front. The Just Talk keyboard works there as anywhere.
- **Shake to bring back** (M2, off by default, only on phones with the sensor) does what Bring back does.
- **Out of reach.** Text boxes inside a keyboard's own window have no session (research 14 §2.3), so no Bead. Hiding the Bead does not satisfy a banking app; Bank mode is what the product offers there (JT-REL-09).
- ***Bead is off*** is not a state: with the service off, by Bank mode or by the phone, nothing can be drawn (brief §10.2).

## 11. Where it sits (JT-BEAD-04)

**Stored position:** side, plus height as a fraction of the safe area, for each display and orientation, and from M3 for each fold posture. A plain drag writes it. A per-app position (M2) exists only after "Keep it here in this app" and is listed in that app's rule.

**Never dragged:** the trailing edge of the interface language, 8 above the text box if that rests on the keyboard, else 8 above the keyboard, else half way up.

**Avoidance.** Obstacles, each grown by 8:

| Obstacle | From | If unknown |
|---|---|---|
| Keyboard | Keyboard window region **[vendor]** | Safe-area bottom |
| Caret line, taken across the full window width so that a strip clears it too | Character positions **[vendor]**; coverage by app **[spike]** | The whole text box, if it is at most three lines high; else ignored |
| Send button | Position of a button beside the text box, learned per app **[spike]** | Ignored |
| Android's floating accessibility button | Window list: the touchable region of a small system window at the edge **[spike]** | If a button shortcut is assigned but no such window is found, 64–112 above the keyboard stays free on that edge |
| Picture-in-picture window, system bars, cutout, taskbar | Window list and insets | — |

1. Start from the per-app position, else the stored one.
2. If the Bead (with its Mode chip and More button) overlaps an obstacle in its column, move it along its edge to the nearest free height. On a tie, go up.
3. If no height is free for the Bead, as can happen in landscape, use the tab, then a tab 40† high. If even that would cover the text box, hide. Health gives the reason: "no room beside the text box".
4. Wait for the layout to be still for 150 ms† before moving, glide, and return 500 ms† after the obstacle goes.
5. Never move while a finger is down, a panel is open or the microphone is open. Avoidance never changes sides.

Spike S16 owns the pass lines for avoidance and for the back gesture, and confirms or resets the times above.

These reads are of the *Placement* class: positions and kinds. Android can hand over a text box's text along with them; Just Talk drops it unread. They are refreshed on focus, click, window-change and text-changed events only, never on "window content changed" (JT-PRIV-10).

**Dragging.** The Bead grows by 8, a dashed outline marks where it came from, and one 72 target, **Hide…**, opens at the bottom centre, its centre at least 72 above the safe edge, or above the text box if one rests there. Within 72† of that centre the Bead sticks to it (`arm`); pulling out frees it (`disarm`). Dropped there, the Bead goes home and the Hide sheet opens. Dropped elsewhere, it springs to the nearer side at the finger's speed. The target never shows while the microphone is open.

**Back gesture.** Where the phone reports its back-gesture zone, the Bead rests clear of it: as far from the edge as the zone is wide, if that is more than 8. The other distances from the edge in §3, §7 and §8 then grow by the same amount. The tab has to stay at the edge. Android shares 200 dp of protected edge between all windows, the topmost first **[source]** (Android 16). So only the tab, or the Bead while it is being dragged, asks to be kept out of the edge swipe, and at rest the Bead withdraws the request. How wide the zone is on each phone, and whether makers' builds follow the same rule, is **[spike]**.

**Other docks** (M2): *free* stores both axes and avoids by the shortest move on either; *keyboard corner* rests on the keyboard's top corner at the dock side, clear of the text box.

## 12. Session manners (JT-BEAD-02)

| Manner | Rule | Setting |
|---|---|---|
| No cap | Length never ends a dictation. The timer always shows. | — |
| No speech | 8 s with nothing above the room's noise, a 3 s† countdown, then Cancelled, with Recover (B17–B19). Hands-free only. A doubtful level counts as speech here too (§5), so a session with only doubtful sound is never cancelled; it pauses as below. | 5–60 s, off |
| Long silence | 120 s† without recognised speech, the same countdown, then Paused (B17–B19). What the user says after that is not recorded, and the pill says so. | 5–300 s, off |
| Auto-finish after a pause (JT-CAP-05) | Off by default. When on, 2 s of silence after speech → Working (B16). | 1–10 s, off |
| Screen | Stays on while the user dictates hands-free (JT-CAP-10). | On, off |
| Interruptions | A call, the screen turning off, a password box taking focus, another display being connected (§10 row 3), or an app coming to the front where a shipped privacy rule or "Presenting" hides the Bead pauses (B26). Losing the text box in any other way or changing app does not (B28). During a call a new dictation is refused (B55). | — |
| Microphones | Connecting a new device changes nothing. Losing the one in use does not stop the dictation (B61). | — |
| Forgotten pause | After 10 min, filed in History as *Kept*; never inserted (B30). | — |
| Forgiving press; no words found; nothing left to insert | §5; B35; B64. | 300–1,500 ms; — |
| Dead microphone | "No sound from the microphone" after 1 s† in which the phone reports the recorder silenced **[vendor]** (research 08 §4.3) or every sample is zero. Never for a quiet room. A screen reader says it once the microphone is closed. | — |

## 13. Feedback

| Signal | Haptic (design language §9) | Sound | Used for |
|---|---|---|---|
| `open` | `start` | Open | Microphone is open |
| `close` | `end` | Close | Microphone has closed. Used for nothing else |
| `paused` | `reject` | Close | Microphone has closed for a pause the user did not ask for: a long silence, a call, the screen turning off, the Bead having to hide |
| `tick` | `tick` | — | Press accepted; small confirmations |
| `two ticks` | `tick` twice, 80 ms† apart | — | Keep listening; *Check it* |
| `arm`, `disarm` | `threshold-on`, `threshold-off` | — | Hold targets, Hide… |
| `grab` | `drag` | — | Drag begins |
| `done` | `confirm` | Done | Inserted; text sent elsewhere by design |
| `problem` | `reject` | Needs you | Needs you |
| `refuse` | `reject` | — | A press that cannot start a dictation |

Haptics are on by default. The four sounds are off by default and come on by themselves when a screen reader is running. Each can be switched off. Android 17 can silence sounds without an error **[vendor]** (research 10 §B.11), so none is ever the only signal. Neither the open sound nor a haptic may reach the transcript **[spike]**.

| Moment | Shape and glyph | Signal | Spoken, with a screen reader |
|---|---|---|---|
| Appears, hides, shrinks or becomes a tab by itself | Ready, tab | none | "Just Talk ready" the first three times the Bead appears; after that, nothing |
| Press accepted | Bead presses in to 94% | `tick` | nothing |
| Start refused, or a tap while Working | No change, Refused strip | `refuse` | "You are in a call", or "Still writing the last one. Cancel is available." |
| Microphone opens | Scallop, larger, hue | none | nothing |
| Slow start | "Starting…" in place of the timer | none | nothing |
| First audio | Edge moves; timer, in a hold from *T* | `open` | nothing |
| Still there? | Second row counts down | `tick` | nothing |
| Paused | Pill, still Porcelain scallop | `close`, or `paused` if the user did not ask for it | "Paused. The microphone is closed." |
| Finished | Wavy circle | `close` | nothing; the result follows |
| Slow engine offer (M2) | Wavy circle, strip | none | The offer, once |
| Inserted | Circle, check | `done` | "Inserted, 14 words" (characters where words are not spaced), then the clipboard notice if paste was used |
| Sent elsewhere (M2) | Circle, with `copy`, `note` or `share` for "Copied", "Saved to Notes" and "Sent to ‹name›" | `done` | "Copied", "Saved to Notes" or "Sent to ‹name›" |
| Check it | Circle, question mark | `two ticks` | "Sent, not confirmed. Check it." |
| Kept, problem, blocked | Diamond, exclamation mark | `problem` | The outcome, then the reason |
| Cancelled | Ready, Cancelled strip | `close`, or `tick` if already closed | "Cancelled. Recover is available." |
| Nobody spoke, in a finished session (B35) | Ready | no second signal | "Stopped. Nothing was heard." |
| Sound, but no words (B35) | Ready, No words found strip | no second signal | "No words found. Try again is available." |
| Nothing left to insert (B64) | Ready, Nothing left to insert strip | no second signal | "Nothing left to insert. Use original is available." |
| No signal from the microphone (§12) | Second row of the pill | none | "No sound from the microphone", once the microphone is closed |
| Hidden, moved or Mode changed by the user | as chosen | `tick` | What changed, once |

**While the microphone is open nothing is spoken**, and no change of state is announced. With a screen reader on the phone's speaker, reading the state by moving focus pauses the dictation (accessibility.md §4.1).

## 14. Learning (JT-BEAD-05)

One label at a time, 32 high with a pointer, beside the control it explains.

| Label | Appears | Retires |
|---|---|---|
| "Tap to talk" | Ready, first three appearances | After the third. One counts when the label has shown for 1 s†. |
| "Hold for a quick one" | The next Ready after the first tap dictation that succeeded; goes before "Tap to talk" | After one showing |
| "Tap here again to finish" | Beside Done, first hands-free dictation | At Done |
| "Search boxes get the small tab. Tap it to talk." | First tab in such a box | After one showing |
| "Drop it anywhere along an edge…" | First drag | At the drop |

A label leaves on any touch or after 5 s† (or the accessibility timeout). Setting: first times, always, never. The hold targets and Hide… keep their labels for good.

## 15. Accessibility

[`accessibility.md`](accessibility.md) §3 owns the node, its order, its actions and focus. This spec depends on:

- **One node** in every look, named "Just Talk, dictate", with the look as its state. Activating it does what a tap does.
- **In the pill** the node moves to the scallop and timer and keeps focus. Done is its own button. Either one finishes.
- **Actions** when they apply: Cancel, Keep listening, Undo last, Insert last, Start the next one (M2), Hide, Move, Switch Mode, More; and whatever button the last strip or card showed, until the next dictation that ends with an outcome.
- **Badges, pip and marks** are words in the state ("Ready. Text will be kept here."), not nodes. The meter is hidden, and so is Live text while the microphone is open.
- **Opening the microphone** may first wait for the screen reader to stop speaking (JT-CAP-10, accessibility.md §4.1). The Bead says "Starting…" meanwhile.
- **Nothing needs a hold, a drag or a time limit.** Exploring by touch or stepping with a switch never counts as an outside touch.
- **The Accessible set-up** (M1b): tap only, labels always on, a larger Bead at full opacity with a stronger outline, a More button beside it (§3), larger Live text, 30 s before "Still there?", more drift allowed in a press (§5), no slides, all sounds, "Stay" on the Just Talk keyboard. Its values are in accessibility.md §8 and §10.
- In Google's TalkBack 16.2, swiping skips accessibility-overlay windows unless the window's root node reports the class name of Material's FloatingActionButton; touch exploration still works **[source]**. S8 tries that class name first (accessibility.md §3). Whether Switch Access and Voice Access can reach and leave an overlay node is **[spike]**.

## 16. Motion

Springs are Material's expressive set **[source]** (research 10 §B.3), named as in the design language §8. Times are calculated to within 2% of the target, not measured.

| Movement | Spring: damping / stiffness | About | Reduced motion |
|---|---|---|---|
| Appear; size step; change of look; Ready ↔ tab or its smallest size; pill opens | `spatial.fast` 0.6 / 800 | 210 ms | Size: cut. Shape: cross-fade, at most 100 ms |
| Strip or card opens; drop to the edge; avoidance glide | `spatial.default` 0.8 / 380 | 190 ms | Fade in at the new place |
| Half-sheet opens | `spatial.slow` 0.8 / 200 | 270 ms | Fade in place |
| Neutral colours and opacity | `effects.default` 1.0 / 1600 | 150 ms | Same |
| Anything leaving | `effects.fast` 1.0 / 3800 | 95 ms | Same |
| Microphone hue | None: cut | One frame | Same |
| Meter | Follows the level | — | Still scallop with a five-step ring, at most three changes a second |
| Working wave | Constant speed | 1.6 s a turn | Still edge, the dot alternating once a second, and the word "Working" |

- Position and shape may overshoot; colour and opacity never do. Nothing loops except the Working wave.
- Touches act on the final layout at once. No animation delays input.
- "Reduced" is the system's animation scale at zero (secondary source, research 10 §D.6) or the Bead's own switch.

## 17. Edge cases

| Case | Behaviour |
|---|---|
| **Rotation** | The Bead takes that orientation's position. Hands-free goes on; a hold becomes hands-free. On Android 17 the keyboard may not come back **[vendor]** (research 10 §B.7), so expect the tab. |
| **Split screen, freeform windows** | One position per display. Obstacles come from the window with input focus, so the Bead may rest over the other app. Moving between the two follows B28 and B42. |
| **Foldable** | From M1b the Bead stays on screen after a fold or unfold. From M3, folded, open and half-open are separate postures, each with its own position. Half-open, the Bead and its panels keep 24† clear of the fold. How the service learns the posture: **[spike]**. |
| **Floating or split keyboard** | Only the area it really covers is an obstacle. Live text goes inside it if it is at least 320† wide, else to the pill. |
| **Hardware keyboard** | Ready shows with no on-screen keyboard. Live text attaches to the pill. Whether every maker's build then reports the session is **[spike]** (research 08 §1.2). |
| **Another display, desktop mode** | Hidden until the user says it is their own screen (§10 row 3). From M3 the Bead then follows the display that has input focus **[spike]**. |
| **Notification reply** | A place of its own in App Rules, "Notification replies": the text box belongs to the system **[source]** (research 14 §4). |
| **Floating chats** (conversation bubbles, chat heads) | The Bead is expected wherever the text box reports focus **[spike]**. |
| **Right-to-left** | Starts on the left edge; then §7. |
| **Large text** | Strips wrap to two rows, then drop captions. Done, Cancel and Undo are never dropped or cut short. The pill: accessibility.md §7.4. |

## 18. What customisation may change

| May change | May not change |
|---|---|
| Size 28–96, idle opacity 20–100%, side, dock style, *When idle* | The 48 touch box; the 3:1 edge |
| Skin: colours, silhouettes, glyphs, meter style, order of Pause, More and chip | Five looks and their meaning; one microphone hue, used for nothing else |
| *T*, forgiving press, no-speech, silence, auto-finish and review times | The 100 ms press rule; 500 ms before a second press; targets act only on release; review before a press of send |
| What tap, hold and the optional gestures do | Drag to move; Cancel and Done and their places; one way to start |
| Haptics, sounds, labels, readouts, motion | Silence while the microphone is open; when the hue turns on and off; the size step; the timer |
| Where it shows; when Live text shows | §10 rows 1 and 2; Live text staying inside the keyboard |

Reset never needs the Bead: the tile's panel (hold the tile), an app shortcut, or Health.

## 19. Acceptance criteria

The brief's T3, T6 and T9 are also measured on this control.

| ID | Check |
|---|---|
| JT-BEAD-01/A1 | In 200 scripted drags that leave slop before 100 ms, the recorder never starts. |
| JT-BEAD-01/A2 | Touches of 60, 150 and 240 ms end hands-free. The recorder is asked to start at 60 ms for the first and at 100 ms for the others, within one display frame. |
| JT-BEAD-01/A3 | With *T* at 1,000 ms, hue and size show when the microphone opens, and the callout with timer and targets at 1,000 ms. |
| JT-BEAD-01/A4 | Two taps 150 ms apart on Ready leave one dictation running; on Done they do not cancel it. |
| JT-BEAD-01/A5 | A quiet spoken hold released at 500 ms goes to Working. |
| JT-BEAD-01/A6 | In M1b a hold while Working leaves the microphone closed and says "Still writing the last one". From M2 two dictations made back to back go in in order, each to its own text box, and a third start is refused. |
| JT-BEAD-01/A7 | Sound without words shows "No words found · Try again"; a finished session in which nobody spoke shows nothing; a take of "um" alone, in Tidy, shows "Nothing left to insert · Use original". None of the three inserts anything, counts in a figure or clears the last result's actions. Their audio is in History for 24 h†, and never with "keep nothing" on. |
| JT-BEAD-01/A8 | A tap on the Working Bead more than 500 ms after the last press cancels nothing: the strip opens, and without a tap on Cancel the dictation ends as it would have. |
| JT-BEAD-02/A1 | A silent hands-free dictation is cancelled at 11 s and can be recovered. |
| JT-BEAD-02/A2 | A 60 s pause after speech changes nothing. At 120 s† the countdown shows; when it ends, the recorder is off, the hue is gone and the pill says that the microphone is closed. |
| JT-BEAD-02/A3 | More after speech pauses; More before speech leaves no History item. |
| JT-BEAD-02/A4 | A call, the screen turning off, a password box taking focus, another display being connected (§10 row 3) or an app of B26 coming to the front pauses within 500 ms† with the words so far kept. Ending the call, unlocking or leaving that app does not open the microphone. |
| JT-BEAD-02/A5 | With auto-finish at 2 s, a 1.5 s pause changes nothing and 2 s of silence goes to Working. |
| JT-BEAD-02/A6 | A paused dictation left for 10 minutes is in History as *Kept* and in no text box. |
| JT-BEAD-02/A7 | With whispered and atypical clips, no hands-free dictation is cancelled while the speaker is talking. |
| JT-BEAD-03/A1 | Each row of §10, alone and with every later row true (for row 4, in the app where the dictation was started), gives its own result and reason. |
| JT-BEAD-03/A2 | Gone within 150 ms of the session ending; no flicker when focus moves between two text boxes within 100 ms. |
| JT-BEAD-03/A3 | In a dictation started from the Bead, the recorder never runs with neither Bead nor pill on screen. |
| JT-BEAD-03/A4 | With *When idle* on Shrink or Tab, the Bead takes that form 4 s† after the last touch; on Stay it never does. The shrunk Bead's touch box is as large as before. One tap on either form brings the full shape back and starts a dictation. With idle opacity under 100%, the fill fades after the same 4 s†. |
| JT-BEAD-03/A5 | With another display connected: Yes carries the paused dictation on; after No, a start from the tile or a key shows the pill, and a start by automation (M3) is refused with the reason. |
| JT-BEAD-03/A6 | In an app where an App Rule hides the Bead, a dictation started from the tile or a key ends *Kept* with Copy and the reason. The Access log holds no read there, and the text box is unchanged. |
| JT-BEAD-04/A1 | In the 50 test apps, where positions are exposed, the resting Bead never overlaps the caret line, the keyboard, the send button, the back-gesture zone or Android's floating accessibility button, by S16's pass lines. |
| JT-BEAD-04/A2 | Avoidance never changes sides or moves the Bead under a finger, and always returns it. |
| JT-BEAD-04/A3 | At sizes 28, 56 and 96, on both sides, the Bead's box lies inside Done's touch box, and on a screen 320 wide no part of the callout is clipped or covers another. |
| JT-BEAD-04/A4 | On the Move card, repeated presses on one spot always hit the same button. |
| JT-BEAD-05/A1 | "Tap to talk" shows three times, "Hold for a quick one" once. |
| JT-BEAD/A1 | In greyscale at size 28, any two looks differ in outline, and all but Ready and Listening in glyph. A check shows for *Inserted* and for nothing else. |
| JT-BEAD/A2 | The hue is on in the first display frame after the microphone opens and gone in the first after it closes. The timer, the open cue and the word "Listening" never come before the first audio frame. |
| JT-BEAD/A3 | Every transition gives exactly its signal in §6. Twenty recordings made with a screen reader on hold no Just Talk speech. |
| JT-BEAD/A4 | No card covers the caret line or the text it is about; no strip or card is wider than the screen minus 16, and opening one never moves the Bead. |
| JT-BEAD/A5 | Every action in §9 can be done without a hold, a drag or a time limit. |
| JT-BEAD/A6 | With reduced motion, the hue, size step, level and timer all still show. |
| JT-BEAD/A7 | Opening and closing any strip, card, or half-sheet that is only tapped or scrolled, leaves the text box's session and the keyboard as they were. |
| JT-BEAD/A8 | Where a rule presses send, nothing is written before Review ends, and send is pressed only after *Inserted*. Where none does, and in the Accessible set-up or while an assistive service runs, Review never ends by itself (M2). |
| JT-BEAD/A9 | A *Kept* card opened with no text box focused stays while one is tapped, and one tap on Insert here then puts the text in. |

## 20. Spikes this depends on

| Spike ([roadmap](../product/roadmap.md) §4) | Decides |
|---|---|
| S3: microphone start from the Bead, per maker | §5 slow and failed starts, B10; the brief's T6 |
| S3: whether the open sound or a haptic is heard in the recording; whether an overlay can play haptics | §13 |
| S3: holding the tile to open its panel; whether the text box takes the focus back after a tap on the tile, at the start and at the finish | §10, §18 |
| S8: TalkBack, Switch Access, Voice Access on the overlay | §15 |
| S2: overlay over lock screen, shade, full-screen video and camera, per maker | §10 rows 1 and 10 |
| S2: recognising one-time-code and no-learning boxes, and a hardware keyboard in use | §10 rows 2, 11 and 12 |
| S2: caret, keyboard (floating and split too) and send-button positions in the 50 test apps; which apps keep a session after the keyboard closes; floating chats | §10 row 12, §11, §17 |
| S2: one touch followed across windows; the platform's touch slop; the "touch and hold delay" phones ship with, to tell when the user has changed it | §3, §5 |
| S12: blanking overlay windows in screen shares; whether Android lets Just Talk recognise the same display again | §3, §9 |
| S14: how often a doubtful-word mark is right | §9, Fix |
| S16: keeping clear of caret, keyboard, send button, back gesture and Android's floating accessibility button, without jitter; whether an app that protects its own edge keeps its edge gesture while the tab shows | §11 |
| L3 (M3): posture; other displays | §17 |

## 21. Open questions for the brief

None at revision 4.
