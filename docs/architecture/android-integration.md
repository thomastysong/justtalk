# Android platform integration

- **Status:** follows design brief revision 4; not built and not tested on a phone.
- **Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4. The brief wins wherever this file differs.
- **Read this if you are…** building the accessibility service, the Bead's windows, the microphone service or the Just Talk keyboard; writing the manifest or the Play declarations; or planning the spikes.

Owned elsewhere: processes, threads and modules in [`overview.md`](overview.md); gestures and looks in [`../ux/bead-spec.md`](../ux/bead-spec.md); writing and confirming text in [`insertion-engine.md`](insertion-engine.md); what is read and stored in [`data-privacy-security.md`](data-privacy-security.md); Health screens in [`reliability-health.md`](reliability-health.md).

## 1. How to read the claims

| Label | Meaning |
|---|---|
| **[source]** | Verified at source: the platform code was read. Not the same as tested. Versions stand behind it where they matter; "17-based" is one public source tree based on Android 17. |
| **[vendor]** | Vendor documentation. **[vendor, excerpt]**: only a search excerpt was seen. |
| **[spike]** | To prove in a spike. Includes inference, community reports and background knowledge. |
| **[not established]** | The research has no answer. |

"R08 §4.2" means research report 08, section 4.2. S1–S16 and L1–L9 are the spikes in [`../product/roadmap.md`](../product/roadmap.md). **†** marks a starting value proposed here or in the document linked beside it, not a measured one. Section 13 lists the platform claims the design rests on.

The working preview has shown two of them on one virtual device with plain Android 15: a commit through the accessibility connection reached a standard text box exactly once, and a visible Just Talk screen started the microphone service ([preview to design](../product/preview-to-design.md) §2.1). A virtual device proves nothing about a phone maker's build.

## 2. How Just Talk sits in Android

```mermaid
flowchart LR
  subgraph main["App process"]
    A11Y["BeadService (accessibility)<br/>focus tracker · overlay · inserter · key triggers"]
    IME["VoiceKeyboardService"]
    CAP["CaptureService<br/>microphone type"]
    ENTRY["Tile · notification actions · share · selection action · screens"]
  end
  ENG["Engine process"]
  FIELD["Focused text box in another app"]
  A11Y -- "accessibility input connection" --> FIELD
  IME -- "keyboard input connection" --> FIELD
  A11Y -- "audio" --> ENG
  IME --> CAP
  ENTRY --> CAP
  CAP -- "audio" --> ENG
  ENTRY --> A11Y
```

| Android | Ways in | Channel into the text box |
|---|---|---|
| 13–17 (API 33–37) | Bead, plus everything below | Accessibility input connection; keyboard input connection |
| 10–12 (API 29–32) | Just Talk keyboard, in-app dictation, tile, share target, selection action | Keyboard input connection only |

On Android 10–12 the accessibility service is meant to be disabled by a version-qualified resource, so that the phone does not list it. That this works is **[not established]**; S1 tests it. Nothing here depends on S11, the spike on a keyboard-calling Bead for Android 11–12. The M1a build leaves `BeadService` and its manifest entry out; the service first ships in M1b (overview §10). The component table, with what is exported and when it ships, is in [`overview.md`](overview.md) §2.

## 3. The accessibility service

### 3.1 Declared configuration

From R14 §7 and R11 §5, which replace the values in R08 §9. The one departure from R14 is the view-id flag.

| Setting | Value | Why this is the minimum |
|---|---|---|
| Event: view focused | on | Backup focus signal where no input session starts |
| Event: view clicked | on | A tap on a box that already has focus may send no focus event **[spike S2]** |
| Events: window state changed, windows changed | on | App switches; keyboard shown, hidden, moved |
| Event: view text changed | on, always | Evidence that an insertion landed. The handler drops the event unless an insertion awaits its verdict; then it stores time, window and count of added characters, and nothing else (JT-PRIV-10). Not switched per dictation: Chromium emits only subscribed types, and its reaction time is unmeasured. S2 compares it with the connection's own cursor report; if that is as reliable, this event goes (JT-INS-01) |
| Event: window content changed | **never** | Fires on every keystroke; another project removed it after measuring typing lag (R14 §7) |
| Event: text selection changed | **never** | The input connection reports caret moves |
| `flagInputMethodEditor` | on | Opens the input connection (§3.2) |
| `flagRetrieveInteractiveWindows` | on | Without it there is no window list: no keyboard bounds, no hiding rules **[vendor]** |
| `flagReportViewIds` | **never** | Ruled out by JT-PRIV-10. R14 suggests it for telling boxes in one app apart; profiles (JT-INS-04) use app, class, input type and hint instead ([insertion engine](insertion-engine.md) §6.1) |
| `flagRequestAccessibilityButton` | **never** | With it, Android's shortcut calls into the service instead of switching it on and off, which breaks the way back from Bank mode. Fixed at build time **[source]** |
| `flagRequestFilterKeyEvents` | off until the user sets a hardware key | JT-PRIV-10, JT-SRF-06 |
| `canRequestFilterKeyEvents` | true | The flag needs the declared capability. It is in the first public manifest (M1b), so S1 puts it to Play and records what each maker's consent dialog says about it. If one describes it in alarming words, the hardware keys move to M2 and the first public build does not declare it (brief §16) |
| `canRetrieveWindowContent` | true | Password check, box position, the independent read behind *Inserted*, the paste and set-text rungs. Android can hand over a box's text along with its position and kind; that text is dropped unread (JT-CTX, *Placement*) |
| Screenshot, gesture-dispatch, touch-exploration capabilities | not declared | No feature needs them |
| `isAccessibilityTool` | false | D3 |
| `notificationTimeout` | 0 | A delay would hold back landing evidence; the service debounces for itself |
| Package filter | none | Dictation works in any app. Events from hidden apps are dropped on the handler's first line, and nothing else is read or typed there. By default these are the banking, payment and password-manager apps on our published list (brief §6.4); from M2 the user can change that per app |
| `description`, `summary` | plain language | Android shows them before the user agrees |

- **Still less?** The preview types with no events and no window content at all, but cannot confirm what it typed. Whatever S2 shows to be unnecessary is dropped.
- **Runtime changes** to the service info must set `flagInputMethodEditor` again or the input channel is lost (R14 §7). One function owns this.
- **Handlers** ignore our own windows' changes for 500 ms †, debounce discovery by 120–150 ms †, and read nodes off the main thread, only a few levels deep (R14 §7). The debounce applies to events, never to the input callbacks, which have to meet the 150 ms of JT-BEAD-03. Input-connection callbacks arrive on the service's main thread, so nothing may block it **[source]** (R14 §2).
- **Consent dialog.** Android 16 lists two fixed items ("View and control screen", "View and perform actions") whatever the service declares **[source]** (R08 log 22). Makers' dialogs are unchecked; S1 records them on every phone of the maker set.

### 3.2 The accessibility input connection

From Android 13, a service that sets `flagInputMethodEditor` gets an input channel beside the user's own keyboard, driven by the same start-input signal **[source]** (R08 §2.1).

| It can | It cannot |
|---|---|
| `commitText`: insert at the caret or replace the selection | Show composing (provisional) text, so no true live text in the box |
| `setSelection`, `deleteSurroundingText` | Batch edits |
| `getSurroundingText`: read around the caret | Report where the caret is on screen |
| `sendKeyEvent`, `performEditorAction`, `performContextMenuAction` | Insert images or files |
| `getCursorCapsMode`, `clearMetaKeyStates` | Say whether a write arrived: every write returns nothing |

Rules, **[source]** (R14 §2) unless marked:

1. Fetch the connection again for every write and test it for null. "Input started" can be true while it is null. This keeps out a stale connection; it does not help where the connection is live but the app has replaced its text box (insertion engine §3.2 and §6.2).
2. Call `getSurroundingText` off the main thread; it can block for 2 seconds. Null means "cannot tell", not "empty".
3. A commit first finalises the word the user's keyboard was composing.
4. In `onUpdateSelection`, trust the new selection and composing range only.
5. Boxes inside the keyboard's own window (its translate or writing tools) cannot be reached.
6. A dictation is bound to display, window, box and input-session count. If any differs at write time, ask "Insert here?" (JT-INS-02).
7. One report has Android 17 restarting input twice in two messaging apps. The effect on this channel is unknown **[spike S2]**.

### 3.3 Lifecycle

```mermaid
stateDiagram-v2
  [*] --> Off
  Off --> On: user or shortcut switches access on
  state On {
    [*] --> Dormant
    Dormant --> Observing: input session starts
    Observing --> Dormant: input session ends
    Observing --> Dictating: Bead press
    Dictating --> Observing: result shown
  }
  On --> Waiting: process killed, reboot, update
  Waiting --> On: Android binds the service again
  On --> Paused: Pause (JT-PRIV-08)
  Paused --> On: Resume
  On --> Off: user, Bank mode, maker, force stop
  Paused --> Off: same causes
```

In *Waiting*, access is still on but no code of ours runs. The states that Health shows are in [`reliability-health.md`](reliability-health.md) §3.1.

| Moment | Code that can run | What Just Talk does |
|---|---|---|
| `onServiceConnected` | All | Checks grants, clears any "off" state, looks for a text box that is already active. During first run, brings the set-up screen back within 2 s (JT-ONB-05) **[spike]**. No model |
| Text box active | All | Shows the Bead; loads the starter model, and the default model too in apps where the user dictated recently (JT-CAP-01) |
| `onInterrupt` | All | Nothing. It is meant for services that speak; a recording must not end because of it **[spike S4]** |
| `onUnbind` | Briefly | Records the time, ends the session and leaves it to recovery, removes windows. Posts "Just Talk was switched off" (JT-REL-07) only if the service has left Android's enabled setting and Bank mode did not ask for it; if the accessibility shortcut is set up, the notice is silent and neutral, and names that shortcut. The second look that keeps an app update from raising a false alarm is in reliability-health §4.2 |
| `onDestroy` | Briefly; not guaranteed | The same, if `onUnbind` never ran |
| Process killed or force-stopped | None | Journal survives; see §10 |

How long `onUnbind` leaves is **[not established]**, so anything that matters is written earlier. Health compares three signals: our name in Android's enabled setting, our service in the list of bound ones, and a connect callback in this process. The setting may hold the long or the short spelling of the name; compare both (R14).

Three ways to be quiet, kept apart in code and copy:

| | Hide | Pause (JT-PRIV-08) | Bank mode (JT-REL-09) |
|---|---|---|---|
| In Android's enabled setting, so banks see it | Yes | Yes | **No** |
| Events | Normal | All unsubscribed; nothing read or logged. The input channel closes too, without reconnecting the service **[source]** (13, 16, 17-based); makers' builds **[spike S2]**. Any call that still arrives is dropped unread | None |
| Way back | Tile, silent notification, app shortcut, Health; from M2 also a shake, if switched on | Tile's panel, Privacy, Health | Android's accessibility shortcut, or the guided Settings path |

Because banks still see a paused service, Pause links to Bank mode.

### 3.4 Bank mode at platform level

Entry: the tile's panel, an app shortcut and Health in M1b; the App Rule card in M2. The stored state, the wording and what can go wrong are in reliability-health §8.

```mermaid
sequenceDiagram
  actor U as User
  participant P as Tile panel, Health or shortcut window
  participant S as BeadService
  participant A as Android
  U->>P: Open ‹your bank› without Just Talk
  P->>S: Bank mode
  S->>S: End any session as Kept, hand back our keyboard, store the fact
  S->>A: Post the silent notice "The Bead is off for your bank"
  S->>A: disableSelf()
  A-->>P: Service neither enabled nor bound, within 2 s †
  P->>A: Open the banking app
  U->>A: Later: accessibility shortcut
  A->>S: Bind
```

- `disableSelf()` removes the service from the enabled setting. No app can enable its own service **[source]** (R11 §5).
- The fact is stored first, so that a kill in between cannot raise the "switched off" alarm. If the service is still there after 2 s †, Just Talk says so and opens the settings screen.
- The shortcut switches it back on with no consent dialog if the app targets above API 29 and does not request the accessibility button. Read in AOSP 13–16 and one Android 17-based source **[source]**; makers' builds **[spike S4]**.
- The first use ever of the volume-key shortcut shows a system dialog instead. If several features share the shortcut, a chooser appears **[source]**. So set-up ends with a practice run. Setting it up is offered at the first use of Bank mode, in the "Bead is off" guide and in Health.
- A direct link to our page in accessibility settings is not guaranteed: that intent is for system apps **[source]**.
- The bank is opened from a visible Just Talk window. An App Rule card drawn by the Bead dies with the service, so it first hands over to such a window **[spike S10]**.

## 4. The overlay

### 4.1 Windows

All use `TYPE_ACCESSIBILITY_OVERLAY`: no permission beyond the service **[source]** (R08 §3.1).

| Window | Holds | Flags and size |
|---|---|---|
| **Bead** | Bead or tab; one node, "Just Talk, dictate" | Not focusable, not touch-modal, no layout limits, cutout mode "always". Sized to the touch target, at least 48 × 48 dp, also when the idle Bead shrinks (brief §6.2); never full screen |
| **Panel** | Strip or card | As the Bead, plus "watch outside touch" to close on an outside tap |
| **Sheet** | Half-sheet that the user only taps or scrolls: Mode and language, Hide… | As the panel |
| **Visual layer** | Hold targets, drag target | Not focusable, not touchable |
| **Live text** (M2) | Provisional words over the top of the keyboard (about its suggestion bar and first row); beside the Bead or pill when no keyboard shows | Not focusable, not touch-modal. It takes touches and ignores them, so that nobody types on keys they cannot see (bead spec §9). Over the keyboard it is clipped to the keyboard's bounds. Exists only while the microphone is open |

**No overlay window ever becomes focusable,** sheets included. One that did ended a web view's input session (R14 §3). Back goes to the window that has focus, so an overlay sheet closes with its Close button or a tap outside, not with Back. A sheet the user types in (the search in History, Notes) is an activity in Just Talk's own window and does take focus (brief §6.5); like our other app windows, it also closes with Back. The dictation stays bound to the box it started in: after the sheet closes, that box is found again or the user is asked "Insert here?".

Flag behaviour is **[vendor]** (R08 §3.3). Android 14 adds overlays that attach to an app window and follow it **[vendor]**. M1b does not use them, to keep one code path.

### 4.2 Layering and hiding

On AOSP 16 the accessibility overlay is layer 31; the keyboard is 13, the status bar 15, the shade 17, the navigation bar 24 **[source]** (R08 log 4–5). Android's own floating accessibility button is on layer 25 **[source]**, so the Bead would cover it; the Bead rests clear of it instead (bead spec §11) **[spike S16]**. Apps that hide ordinary overlays do not hide the Bead, and nothing hides it on the lock screen, so Just Talk has to. The full order of reasons is in bead spec §10. Where the table says that a running session is paused, its pill hides and the notification says that it is paused and safe.

| Situation | Signal | Response |
|---|---|---|
| Screen off or locked | Screen-off broadcast, `KeyguardManager` | Remove all windows; pause a running session |
| Masked box | Editor type or node password flag | Remove the Bead (§5); pause a running session |
| An app where a shipped privacy rule or "Presenting" hides the Bead comes to the front | Window list | Hide; pause a running session, unless it was started there. An open card hides too. Pill and card return when that app is left (brief §6.3) |
| Shade open, no reply focused | Window list | Hide, best effort **[spike S2]** |
| Full-screen video, camera, games | Window bounds; no input session | Hide, best effort **[spike S2]** |
| Another display is connected | Display list. Whether anything tells presenting from the user's own monitor or a desktop mode is **[not established]** (S12), so Just Talk asks | Hide, by the "Presenting" rule (M1b), and pause a running session. Desktop modes and monitors count as another display; a tablet's own screen does not. The card "Is this your own screen?" opens by itself on the phone's own display, the one exception in brief §6.5. Yes: the Bead returns and the session carries on. No, or no answer: the Bead stays hidden while that display is connected. While the question is open, a new start from the tile, a key or automation asks it first. After No, a start of the user's own from the tile or a key works and shows the pill; a start by automation is refused with the reason. The answer is remembered for that display if S12 shows that Android lets us recognise it again. If not, the question is asked each time |
| Screen share | None: Just Talk cannot detect one | The same rule hides the Bead in a shipped list of meeting apps |
| Picture-in-picture | Window flag **[vendor]** | Slide along own edge |

Layer order on makers' builds is unchecked **[spike S2]**.

**Blanking in screen shares.** Surfaces that show the user's words are marked sensitive with `View.setContentSensitivity`, public from Android 15. Android then blanks the window, but only in captures made through its screen-capture service and only while one runs; it does not check the kind of window, so an overlay can ask **[source]** (16). Some system captures and a developer setting bypass it, and it does nothing for screenshots or a mirrored display. S12 tests the panel and Live text windows, and records screenshots, mirroring and Recents apart. Until it passes, no copy promises blanking (brief §6.4), and the "Presenting" rule is the protection.

### 4.3 Touch

- The Bead window receives the whole gesture that starts on it, wherever the finger goes **[spike S2]**. Hold and drag targets are drawn in the visual layer and hit-tested from that touch stream; the Bead window is not resized mid-gesture.
- Classification follows JT-BEAD-01; S2 records each phone's touch slop and touch-and-hold delay. On the Working Bead (M2) the microphone opens only when the hold is confirmed, not at the press. A cancelled touch turns a press into a hands-free session.
- Accessibility overlays are trusted, so their pass-through touches are not blocked **[source]**.
- "Not focusable" is about window focus. The Bead is still one node that TalkBack, Switch Access and Voice Access should reach. In Google's TalkBack 16.2, swiping skips accessibility-overlay windows unless the window's root node reports the class name of Material's `FloatingActionButton`; touch exploration still works **[source]**. S8 therefore tests first with that class name on the root of each Just Talk overlay window, label and actions unchanged, on Google's and Samsung's TalkBack **[spike S8]**. It rests on a special case in TalkBack that could change.

**System gestures.** An edge-docked Bead sits where the back gesture starts, and the brief has it rest clear of that gesture (JT-BEAD-04). An overlay may ask Android to keep that gesture off an area. Android shares about 200 dp of protected edge between all windows, the topmost first **[source]** (16), so what the Bead takes is taken from the app below. The request therefore covers only the tab, or the Bead while it is being dragged, and is withdrawn at rest (bead spec §11). How wide the gesture's zone is on each phone is **[not established]**. S16 tests both, and that an app's own edge gesture still works while the tab shows (PC-08). A quick swipe that loses the race to Back never opens the microphone, because it leaves slop inside 100 ms and counts as a drag. A slower one may already have started a dictation; the cancelled touch leaves it hands-free, with Cancel on the pill. If exclusion fails, dragging starts from the inner half † of the target.

### 4.4 Insets, rotation, displays

- System bars and cutout come from the overlay's root insets or window metrics. The keyboard's top comes from its window bounds, not from keyboard insets, which a non-focusable window may never receive **[spike S2]**.
- Positions are stored as edge plus fraction, per orientation and display, and per fold posture from M3 (JT-BEAD-04). They are clamped on every configuration change, so from M1b the Bead stays on screen after a fold or unfold.
- Android 17 may not restore the keyboard after rotation **[vendor]**. The Bead then becomes the tab.
- `getWindowsOnAllDisplays()` (API 30) lists windows per display **[vendor]**. The Bead belongs to the window, and display, with input focus. Fold, desktop windows, external displays, ChromeOS and Samsung DeX are tested in M3 with L3.

## 5. Detecting a text box and the keyboard

| Signal | API | Tells us | Reliability |
|---|---|---|---|
| `onStartInput`, `onFinishInput` with editor info | 33 | A box takes text; its type and hints | Best: the keyboard's own signal **[source]**. With only a hardware keyboard: expected from the code, unless a maker sets `config_preventImeStartupUnlessTextEditor`, which is off in AOSP (R08 §1.2) **[spike S2]**. Focus and click events are the second trigger |
| View focused, view clicked | 4 | Focus moved; a box was tapped | One app moved the keyboard in with no focus event |
| `findFocus` for input | 21 | The focused node | Can be a non-editable node while the session is live |
| Node editable, password, bounds | 18+ | Kind and place | Some browsers expose no page nodes |
| Character positions | 26 | The caret line, to avoid covering it | Optional; many boxes may not answer |
| Keyboard window in the window list | 21 | Keyboard visible, and where | Docked: good **[vendor]**. Floating or split **[spike S2]** |
| Hardware keyboard in use | — | Full Bead without an on-screen keyboard | Which signal to use is **[not established]**; S2 |

Sources: R08 §1.1, R14 §3–4.

```mermaid
flowchart TD
  E["Session start, focus, click or window change"] --> H{"Hidden app, Pause<br/>or lock screen?"}
  H -- yes --> N["No Bead"]
  H -- no --> S{"Input session live?"}
  S -- no --> N
  S -- yes --> P{"Password by editor type<br/>OR node flag?"}
  P -- yes --> N
  P -- no --> K{"Keyboard visible or<br/>hardware keyboard in use?"}
  K -- no --> T["Tab"]
  K -- yes --> F{"Search, address, number<br/>or phone box?"}
  F -- yes --> T
  F -- no --> B["Full Bead"]
```

- The chart shows the platform checks only. Hiding by choice, the "Presenting" rule, *When idle*, App Rules and full screen come from bead spec §10; the last question is a Field Rule (JT-MODE-06).
- The input session decides; events only prompt a new look. A focused editable node with no session gets no Bead (JT-BEAD-03). A dictation started there another way ends *Kept* (insertion engine §4.4).
- Never search a window for "some editable box". A project that did wrote into the browser's address bar (R14 §3.1).
- A reply typed in a notification belongs to System UI's package, not the messaging app's. App Rules therefore treat notification replies as a place of their own (brief §8).
- In floating chats (conversation bubbles, chat heads) the Bead is expected wherever the text box reports focus **[spike S2]**.
- From Android 14, boxes an app marks accessibility-sensitive send no events and show no node to services like ours; the input connection is not filtered **[source]** (R08 log 10, R14 §2). To us such a box may look like a self-drawn one with no nodes **[spike S2]**. Only the editor type can then show that it is masked. In banking, payment and password-manager apps it gets no write, even where the user has brought the Bead back; elsewhere it gets one, which ends *Check it* (JT-INS-01). This holds on the Bead path only: the Just Talk keyboard cannot see the mark.
- How to recognise a one-time-code box, or a request not to learn, is **[not established]** (S2; insertion engine §10).
- Session ended: windows gone within 150 ms (JT-BEAD-03), unless a dictation is running; then the pill stays (JT-BEAD-02).

## 6. The microphone foreground service

### 6.1 Declarations

`BeadService` and `CaptureService` both declare the foreground type `microphone` (JT-CAP-01). One open-source app ships an accessibility service declared this way **[source]** (R06 §B.3). A service is in the foreground from the press until the outcome and its cue, pauses included; a pause ends after ten minutes at the latest (JT-BEAD-02). The recorder is open only while listening. Neither service is in the foreground between sessions. The type has no platform time limit **[vendor, excerpt]**. From Android 12, Android may hold the session's notification back for about ten seconds **[source]** (13, 16, 17-based). Just Talk asks for it at once whenever the pill cannot show, and whenever a screen reader is on.

### 6.2 Start rules and paths

Since Android 12, starting a foreground service from the background throws unless exempt. Since Android 14, creating a microphone one also throws unless the app holds while-in-use access **[vendor]** (R08 §4.1). A Bead press, a tile tap and a key press happen with no Just Talk screen visible. Android can allow each for a different reason, so each is a route of its own.

| Path | From | Why it should work | Standing |
|---|---|---|---|
| **A1** | Bead press | The Bead's visible window counts as the app being visible. A3's reason applies as well | **[source]** (14, 16, 17-based); undocumented; makers **[spike S3]** |
| **A2** | Tile while the service runs | As A3. The 17-based tree also has a grant of its own for a tile tap, behind a flag | As A1 |
| **A3** | External key or another start while the service runs and none of our windows shows | Android binds enabled accessibility services with flags that pass on capabilities and allow background activity starts; the code leads from there to the while-in-use grant | As A1; the flags are the same in 13, 16 and the 17-based tree |
| **B** | A notification posted because another start was not allowed (§6.3, JT-SRF-12). No standing notification starts a dictation | Documented exemption | **[vendor]** |
| **C** | Just Talk keyboard | The current keyboard is exempt for the start; microphone access is not mentioned | **[vendor]**, **[spike S9]** |
| **D** | Widget (M3) | Documented exemption | **[vendor]** |
| **E** | A Just Talk screen, the small capture screen included | The app is visible | **[vendor]** |
| **F** | Transparent activity that starts the service and closes | Visible for a moment. Takes focus, so the box must be found again | **[spike S3]** |

```mermaid
sequenceDiagram
  actor U as User
  participant B as Bead window
  participant S as BeadService
  participant R as Recorder
  U->>B: Touch
  B->>S: Press (about 100 ms, inside slop)
  Note over S: Bind the dictation to this text box
  S->>S: Promote to foreground, type microphone
  S->>R: Open
  B-->>U: Microphone hue, "Starting…"
  R-->>S: First audio frame, to the journal
  B-->>U: Timer, open cue, "Listening"
```

- **From the tile (A2):** the shade is open and has the focus, and a tap on the tile does not close it **[source]**. So the microphone opens at once; the service closes the shade (`GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE`, public from Android 12); then the dictation is bound to the text box that takes the focus within 500 ms †. If none does, there is no binding, and Just Talk asks at the end. Only the binding waits, never the recording. A second tap, to finish, needs the shade open again, so the service closes it before the binding check and the write. Until the shade has closed, the tile itself shows "Listening"; the pill shows after. Closing the shade reads nothing. **[spike S3]:** on each maker's phones, does the box take the focus back within 500 ms, at the start and at the finish?
- **Budget:** p95 under 150 ms from the Bead's response to the first captured audio, on the phone microphone (T6). It is reported separately with a screen reader running, because Just Talk waits for its speech to end. The hue shows from the moment the recorder opens; the timer, the open cue and the word "Listening" wait for that frame (brief §6.1, JT-CAP-02).
- **Source:** `VOICE_RECOGNITION`, not marked privacy-sensitive. The strictest branch of audio policy admits an accessibility service only with that source or the hotword one, and it is how the service can record beside another app **[source]** (R08 §4.2).
- **Screen off:** the service binding protects the process only while the phone is awake **[source]**. By the brief, screen off pauses the session, and the screen stays on while the user dictates hands-free, which can be switched off (JT-CAP-10); long capture with the screen off is M3 (L5).
- **Sounds:** audio focus needs a foreground service from Android 15. On 17, sounds played without one fail silently, and at target 37 it must also hold while-in-use access **[vendor]**. Cues and other-audio requests happen only while the service is in the foreground. Whether the open sound or a haptic is heard in the recording is **[spike S3]**.
- **Calls:** a call pauses the session. During a call a new dictation is refused, with the reason. Call audio is never captured.

### 6.3 When Android refuses

| What happens | How we know | What the user sees | Next |
|---|---|---|---|
| Start refused | Exception on promotion | A small capture screen opens straight away, the first time too (brief §13; that the service may open one from there is **[spike S3]**). Where S3 cleared path F, that opens instead. The screen says plainly that the phone did not let the microphone start. The Just Talk keyboard and, where notifications are allowed, path B are the other ways in | Path E or F. Both take focus, so the box is found again or the user is asked "Insert here?". Health names the phone, version and path |
| Refused twice in a row † on the same route | Result stored per route: A1, A2, A3 | The same, without trying that route first | The other two routes go on as before. The route is tried again after a system or app update. S3 logs the three apart |
| Microphone permission missing | Check at press | Needs you: opens the permission | No session |
| Microphone switched off phone-wide, held by another app, or giving no signal at all | `isClientSilenced()` **[vendor]** covers the first two; telling them apart is **[spike S3]**. No signal: every sample is zero (bead spec §12) | "No sound from the microphone", with the cause if known. A screen reader says it once the microphone is closed | Session stays; recovers if it clears |
| No first frame | Timer, 3 s † (bead spec) | "Starting…", then the plain reason | Offer the phone's microphone if a headset was chosen |
| The microphone in use disappears | Audio device change (background knowledge **[spike S3]**) | The pill says that recording has moved to the phone's microphone | Session goes on; nothing already said is lost. A newly connected device changes nothing (JT-CAP-06) |

A refusal never shows the microphone hue and never loses the binding to the box. Strings belong to [`../ux/copy.md`](../ux/copy.md).

## 7. The Just Talk keyboard

An `InputMethodService` on every supported version. It needs no accessibility access.

| Topic | Design | Standing |
|---|---|---|
| Text | Full input connection: composing text for true live text, then commit. The editor's own cursor report, with a matching read, is the proof of *Inserted* (JT-INS-01) | **[source]** for the connection; the proof **[spike S9]** |
| Hand-back | `switchToPreviousInputMethod()` 3 s † after *Inserted*, with Undo showing until then; the system accessibility timeout lengthens the 3 s. After *Check it* or *Kept* the keyboard stays until the user acts. "Stay" keeps it open, and is on in the Accessible set-up and while an assistive service runs (brief §5, insertion engine §3.1) | **[source]**, Android 10 and later. Result with no previous keyboard unknown **[spike S9]** |
| Registration | As a voice keyboard (JT-SRF-02): one subtype, mode `voice`, language-neutral; languages are a Just Talk setting | The microphone key opens the first voice keyboard your keyboard finds. Android's own lookup returns one, and puts system keyboards first **[source]** (13, 16, 17-based). So if the phone's own voice typing is on, it often opens that instead; switched off in the keyboard list, Just Talk opens. First run gives this as a hint and does not check: Android hides other keyboards from us without a `<queries>` entry. Gboard and Samsung Keyboard are reported not to support voice keyboards. Each keyboard, with the phone's own voice typing on and off: **[spike S9]** |
| In, by hand | System keyboard-switch key, then pick | Paths per maker **[spike S9]** |
| In, from the tile | Only where the Bead cannot type (§8). As it comes, the tile opens the capture screen, which records at once; its button **Use the Just Talk keyboard** stops the recording and opens the system keyboard picker: three taps, the pick included. With `surfaces.tile.without_bead` set to the keyboard picker, the tile opens a small Just Talk window, which opens the picker as soon as it has the focus: two taps. With the service on, a tap on the tile starts a dictation instead | Not from the tile itself: Android ignores the request unless the app owns the focused window or the current keyboard **[source]** (13, 14, 16, 17-based). **[spike S9]:** the taps by both ways, and whether the text box gets its focus, cursor and keyboard back |
| In, by the service | It can switch to the Just Talk keyboard from Android 11, and from Android 13 also switch that keyboard on or off in the phone's list, unless an administrator blocks it. Bank mode does not do so: the keyboard goes on working there (reliability-health §8) | Public calls **[source]** (13, 16, 17-based); makers **[spike S9]**. Upside only |
| Capture | `CaptureService`, path C | **[spike S9]** |
| Masked box | No microphone key; nothing recorded or saved | Password types come with the editor info; one-time codes, see §5 |
| Phone's built-in language model | Not part of the plan (brief §7.2); never called | One project measured the refusal on one phone; Google's rule was seen second-hand (R15 §3.7) |
| "Bead is off" banner | Reads stored state at each opening | After a force stop **[spike S4]** |

Any app can see which keyboard is selected **[source]**, and one bank group refuses an unfamiliar one; by two reports it need only be *enabled* (R11 §3.5). Handing back helps only where selection is the trigger. Where the Bead is hidden by default (§3.1), the keyboard works as in any app if the user chooses it, and History keeps nothing from there (brief §6.4). Known limits are stated by app name before the Bead is switched on (JT-ONB-03).

## 8. Other entry points

All but hardware keys work in some form without accessibility access. Where each one's text goes is in brief §5; without the Bead, nothing here types into another app's box, except the selection action where the app allows it.

In an app where an App Rule, shipped or the user's own, hides the Bead, a dictation started from the tile, a key or automation still runs. The service reads and types nothing there, in any box, and the dictation ends *Kept*, with Copy, and says why (brief §6.4; insertion engine §10). The Just Talk keyboard works there as anywhere.

| ID | Entry | From | API | Limits |
|---|---|---|---|---|
| JT-SRF-03 | Quick Settings tile | M1b | all; prompt to add it, 33 | A tap does not make the app visible **[spike S3]**. Service running: path A2 (§6.2). In a work profile there is no tile (§10). In Bank mode: the tap leads back to switching Just Talk on (§3.4). Paused: the tap resumes and records nothing. Android 10–12, Bead never set up, blocked by Advanced Protection or an administrator (§10), or "I don't need the Bead" chosen: the capture screen, which records at once, path E; or the keyboard picker, if `surfaces.tile.without_bead` says so (§7). Otherwise, Bead switched off by Android: the tap opens the fix, with **Dictate to clipboard** beside it. Phone locked: the tile asks for the unlock first (`unlockAndRun`, background knowledge **[spike S3]**), then does the same; no microphone opens before that. From target 34, opening a screen needs a `PendingIntent` (background knowledge). Holding the tile opens its panel (Bank mode, Pause, Hide, Bring back, Reset the Bead): Android's long-press opens the app's activity for `ACTION_QS_TILE_PREFERENCES` (background knowledge **[spike S3]**). The tile cannot switch the service on **[source]** |
| JT-SRF-04 | App shortcuts: bring the Bead back, Bank mode, reset. Widget and the other shortcuts | M1b. M3 | all | Path D for the widget. Widgets are disabled after a force stop on 15+ **[vendor]** |
| JT-SRF-05 | Notification actions | M1b | all; permission, 33 | Insert last, Copy last, Stop, Cancel, Bring back; none starts a dictation. The user can dismiss the notification |
| JT-SRF-06 | Up to three external-keyboard keys (start and finish, Cancel, Undo); the other triggers | M1b (§3.1); M3 | 33 (product rule) | The service must answer each key within 500 ms and handle down and up as a pair. Other key-filtering services see the same keys. Nothing arrives while the phone is asleep **[source]** (R08 §5) |
| JT-SRF-07 | Share target: text; audio | M2; M3 | all | None found. "Learn words from this" (M2) takes text, plain-text and Markdown files, chat exports and contact cards; Word and PDF files wait for a reader that has passed the licence check (JT-DICT-05) |
| JT-SRF-08 | Selection action, `ACTION_PROCESS_TEXT` | M2 | 23 | Often under More; returns text only if the selection is editable **[spike S2]** |
| JT-SRF-09 | `RecognitionService` | M3 | all | Off until the user switches on "Let other apps use Just Talk for speech"; only engines on this phone serve it. Each use writes an Access log row and shows the open-microphone signs with the app's name. Callers must name Just Talk; the system default is tied to the assistant. One session at a time, recorded under the caller's identity **[source]** (L2) |
| JT-SRF-10 | Live update | M3 | 36 | Only while a session runs away from the Bead; Google's guidance excludes standing shortcuts. Needs its own permission, a standard style and an ongoing notification **[vendor]** (L2) |
| JT-SRF-12 | Automation | M3 | all | With the Bead off, a start opens a capture screen, path E, or shows "Tap to dictate", path B, where Android does not allow that. The rest is in [`automation-api.md`](automation-api.md) (L8) |

Android's accessibility shortcut is not an entry point: it switches Just Talk on and off (D20). Not used: the Bubbles API (conversations only) and the assistant role (it would replace the user's assistant).

## 9. Permissions and the manifest

| Permission or entry | Why | When asked | Without it |
|---|---|---|---|
| `RECORD_AUDIO` | Dictation | First tap on the microphone in the app | No dictation |
| Accessibility access (`BIND_ACCESSIBILITY_SERVICE`) | The Bead | After the disclosure; skippable; 13+ | No Bead; all else works |
| Enabled as a keyboard (`BIND_INPUT_METHOD`) | The Just Talk keyboard | Own first-run stage; skippable | No keyboard path |
| `POST_NOTIFICATIONS` (13+) | Session, "switched off" and Bank mode notices; path B | After the first successful dictation into another app, by Bead or keyboard (JT-ONB-06) | Those are lost; tile, keyboard and app still report |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE` | Capture outside the app | — | No capture |
| `POST_PROMOTED_NOTIFICATIONS` (16+, M3) | Live update | — | Ordinary notification |
| `INTERNET` | Models from the public mirror (JT-ENG-03), your-key engines | — | How the offline edition (D9) ships |
| `ACCESS_LOCAL_NETWORK` (17+, M2) | A speech server on the user's own local network (JT-ENG-06). Not needed for an address reached through a VPN | When such an address is saved, on Android 17+ and only once the app targets 37 **[source]** (17-based) | That server cannot be reached; other engines work |
| `MODIFY_AUDIO_SETTINGS` | The Bluetooth microphone route on Android 10 and 11, `startBluetoothSco()` ([speech pipeline](speech-pipeline.md) §2.4). Granted at install | — | A classic Bluetooth microphone fails there, and Android only logs a warning **[source]** (13, 16) |
| `QUERY_ADVANCED_PROTECTION_MODE` (16+) | Health names the block | — | Health can only guess |
| Play billing permission | Pro | — | No purchase |
| `<queries>`: bundled finance list | Warning by name before the grant (JT-ONB-03, D21). The check stays on the phone; nothing is stored or sent | — | No warning |
| `<queries>`: launcher apps | App picker for "Only in apps I choose" (M1b) and App Rules (M2) | — | Shorter list |
| `<uses-feature>`: microphone, required | The only hardware the app requires (brief §13). Anything Google Play would otherwise assume, such as a touchscreen, is declared not required (background knowledge) | — | Not offered on a device without a microphone |

"—" means declared, never asked. The tile and recognition services also need their standard system-only bind permissions. The target API is 36 for M1a, then 37 once the microphone and large-screen spikes pass (S3, L3) and the local-network permission is handled, and never below 30, because Bank mode's way back depends on it (brief §13). The application id and code namespace avoid the product name until D0 is closed. The preview's id contains it, so changing the id is the first step of the build path (brief §13). Each edition keeps one id on every channel; the offline edition is a second listing with its own (overview §10). Libraries can add permissions when the manifest is merged, so criterion 1 of §14 checks the merged one.

**Never requested:** display over other apps, ignore battery optimisations, boot broadcast, all installed packages, contacts, SMS, location. Haptics should need none (R10 §B.6); that an overlay can play them is **[spike S3]**. Whether noticing a call, or a model download that goes on after the app is closed, needs more is **[not established]**.

## 10. What can switch Just Talk off

| Event | What Android does | Standing | Designed response |
|---|---|---|---|
| Process killed; swiped from Recents | Service stays enabled and is bound again. Some makers are reported to force-stop instead | Kill: **[source]** for Android 14 (R04 log 12). Other versions, swipes and makers: **[spike S4]** | Journal recovers the session (JT-REL-05). The Bead returns unless the phone treated the swipe as a force stop (JT-REL-10); then the next row applies |
| Force stop | Service leaves the enabled setting. On 15+ pending intents are cancelled, widgets disabled, and the app can read that it was force-stopped | **[source]** (R08 log 6); 15+ **[vendor]** | The first surface that Android still runs says "Bead is off" and leads to the fix (JT-REL-02, -04). Home always does, unless the user said they do not need the Bead; tile and keyboard banner **[spike S4]** |
| Access switched off by user or maker | Unbind while alive | **[spike S4]** | A notice within 2 s † (JT-REL-07; §3.3; reliability-health §4.2) |
| Reboot, app update | Bound again; after a reboot, once the phone is first unlocked | **[spike S4]** | JT-REL-10. Not direct-boot aware |
| A second crash within two minutes of a restart | Android waits about 30 minutes before it binds the service again, then 60 | **[source]** (13, 16, 17-based); makers **[spike S4]** | Safe start already after the first such crash (JT-REL-10; reliability-health §9) |
| Memory limiter (17) | Kills a process about 30 seconds after the limit is passed | **[source]** (17-based). Whether the limit is per process or for the whole app: overview §14 | Models live in the engine process (JT-ENG-04) |
| Restricted settings: installed from a file, 13–14 | Switch blocked until App info → "Allow restricted settings" | **[source]** | Guide shows the extra step. Testers only |
| Enhanced Confirmation Mode: file or unlisted store, 15+ | Switch blocked | **[source]** | As above; exact steps **[not established]** |
| Installed from the web | Play Protect may block the install | **[vendor, excerpt]** | Test through Play tracks |
| Call with a non-contact, 16+ | Switching on is blocked | **[source]** | "Android blocks this during this call. Try again after it." |
| Advanced Protection | Readable from 16. Android 17 blocks services not declared as accessibility tools and removes a grant that exists. Switching Advanced Protection off does not bring the grant back: the user has to switch Just Talk on again. An administrator's own allow list wins over the block | Reading **[source]**; block **[vendor, excerpt]**; block and removal **[source]** (17-based, behind a flag); on shipped phones **[spike S4]** | On 17: say why, lead to the keyboard, do not offer the Bead step (JT-REL-06). On 16 it is only a note in Health |
| Work-profile install | Only the personal profile can install accessibility services, and Quick Settings lists only its tiles | **[source]** (R04 §2.4; tiles: 13, 16, 17-based) | Reason shown in place of the Bead step; only the Just Talk keyboard is offered (JT-TEAM), and tested in a work profile in M1b. `UserManager.isManagedProfile()` tells us, from Android 11 and without a permission **[source]**. Makers' own spaces, such as Samsung Secure Folder: **[spike S4]** |
| Administrator block | Checked when the service binds | **[source]** (R11 §5) | Reason shown in place of the Bead step; keyboard and tile offered. How to detect it in the personal profile is **[not established]** (S4) |

Health also reads the last exit reason (API 30, background knowledge **[spike S4]**) and the battery-restriction state. Where Android recorded nothing, Health says so.

**Task killers.** Candidate steps for the prevention cards (JT-REL-08), from community pages of varying age (R08 §7.2; for Honor, R04 §2.2). None is shown to a user until S4 has proved it for that maker and version (reliability-health §7).

| Maker | Steps | Named card |
|---|---|---|
| Samsung | Unrestricted battery; never-sleeping apps; turn off putting unused apps to sleep | M1b |
| Xiaomi | Autostart; no battery restrictions; lock in Recents | M1b |
| Oppo | Startup manager; battery limits off | M1b |
| OnePlus | Lock in Recents; battery optimisation off (updates may reset it) | M1b |
| vivo | Autostart; battery limits off | Once tested on a vivo phone |
| Honor | Battery optimisation off | Once tested on an Honor phone |
| Any other, and vivo and Honor until tested | Android's own battery step | Generic step, M1b |

No permanent foreground service or notification is used as a defence (JT-REL-03).

## 11. Google Play policy

**The research saw almost all of this as excerpts.** S1 reads and archives every page before the skeleton is submitted. On 29 October 2026 Google announced a clarification of the accessibility-tool and disclosure rules, with at least 30 days to comply. Its text was not obtained, and it may already be in force (R08 §6.1).

| Requirement | Standing | What Just Talk does |
|---|---|---|
| Only services designed to help people with disabilities may declare themselves accessibility tools | **[vendor, excerpt]** | Declares false (D3) |
| Others: prominent in-app disclosure and consent | **[vendor, excerpt]** | Full screen before the system page: what is read, when, what never is. **Agree** and **Not now** carry equal weight |
| Accessibility declaration in Play Console, with a video | **[vendor, excerpt]** | Text from the JT-PRIV-12 table. Video shows disclosure, consent, dictation, Pause |
| No bypassing privacy controls, changing settings without permission, or recording call audio | **[vendor, excerpt]** | None done. Bank checks and sensitive marks are never worked around |
| No app that may "autonomously initiate, plan, and execute actions or decisions" | **[vendor, excerpt]** | Every write follows a dictation the user made. Press send is a red switch; S1 checks it by name |
| A privacy policy at a public address, linked in Play Console and in the app | **[vendor, excerpt]** | Ready before the S1 upload; in the app from M1a, as its own row in Settings under Pro and about |
| Stay useful when access is declined | **[vendor, excerpt]** | Keyboard, tile, share, Notes |
| Declare each foreground-service type, with a description and video (target 34+) | **[vendor]** | `microphone` only |
| Battery-optimisation permission is restricted | Seen second-hand **[spike S1]** | Not requested; Health links to the system screen |
| Data safety form covers audio and transcripts | On-device-only processing **[not established]** | Filled from JT-PRIV-11 after S1 |

One press report counts "voice-based input tools" as accessibility tools. No Google page confirms it. On current evidence the declaration would not help with banking apps (D3).

The two lists below are our reading; S1 confirms them.

**The listing must say:** that Just Talk uses the accessibility API to show the Bead at text boxes, insert dictated text and confirm it landed; what is read and when; that the Bead needs Android 13; that the rest works without that access; the official page's address, the package id and the signing fingerprint (brief §10.5); the address of the privacy policy. All of it fits in 4,000 characters, in every language.

**The listing must not say:** that it works in every app; that it is safe for, or hidden from, banking apps; that it is an accessibility tool, unless D3 changes; that screen shares never show it, until S12 reports; that it hides in every bank, rather than in the apps on our published list; that it never works in one-time-code boxes, until S2 shows that they can be recognised; that it supports tablets, foldables, ChromeOS or DeX, until speak, land and undo pass there (brief §13); that audio never leaves the phone, without naming what the user can switch on; any claim without a passing test behind it, or without its limit in the same sentence; any other product's name in title, description or keywords (brief §14).

Disclosure, listing, declaration and service description come from one table, so they cannot disagree.

## 12. Capability matrix

✔ available or in force; — not; * expected, not verified on this version.

| Capability or rule | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 |
|---|---|---|---|---|---|---|---|---|
| Just Talk keyboard, tile, share, selection action | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| **Bead**, through the accessibility input connection | — | — | — | ✔ | ✔ | ✔ | ✔ | ✔* |
| Overlay attached to a window's surface | — | — | — | — | ✔ | ✔ | ✔ | ✔ |
| Window list for all displays; last exit reason | — | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| Microphone indicator and phone-wide switch | — | — | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| Background foreground-service starts limited | — | — | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| Phone's on-device recogniser callable | — | — | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| …fed with our own recording (L6) | — | — | — | ✔* | ✔* | ✔* | ✔* | ✔* |
| Notification permission; system "copied" notice | — | — | — | ✔ | ✔ | ✔ | ✔ | ✔ |
| Microphone type and access checked at creation | — | — | — | — | ✔ | ✔ | ✔ | ✔ |
| Sensitive views hidden from us | — | — | — | — | ✔ | ✔ | ✔ | ✔ |
| Audio focus needs foreground service (target 35) | — | — | — | — | — | ✔ | ✔ | ✔ |
| Force stop also cancels pending intents, disables widgets | — | — | — | — | — | ✔ | ✔ | ✔ |
| File installs: restricted settings | — | — | — | ✔ | ✔ | — | — | — |
| File installs: enhanced confirmation | — | — | — | — | — | ✔ | ✔ | ✔ |
| Switch-on blocked in calls with non-contacts | — | — | — | — | — | — | ✔ | ✔ |
| Live update; Advanced Protection readable | — | — | — | — | — | — | ✔ | ✔ |
| Advanced Protection blocks the Bead | — | — | — | — | — | — | — | ✔* |
| Background sounds restricted; memory limiter | — | — | — | — | — | — | — | ✔ |

Sources: R08 §11 for 13–17; R08 §1–8 for 10–12. Android 18 (API 38) has been in beta since December 2026; nothing here has been checked against it ([test strategy](test-strategy.md) §3.7).

## 13. Platform claims this design relies on

| # | Claim | Standing | Research | Spike |
|---|---|---|---|---|
| PC-01 | An opted-in service gets the nine-method input connection from Android 13 | Verified at source; one commit seen on a virtual device, Android 15; 17 assumed | R08 log 1–2 | S2 |
| PC-02 | Input sessions start in the 50 most-used apps, web boxes, terminals, replies, floating chats | To prove | R14 §3–4 | S2 |
| PC-03 | They start with only a hardware keyboard, and survive keyboard dismissal | To prove | R08 §1.2, R14 §2 | S2 |
| PC-04 | Writes return nothing and can be dropped silently | Verified at source | R14 §2 | S2 |
| PC-05 | The overlay needs no overlay permission, sits above the keyboard, is trusted for touch, and cannot be hidden by apps | Verified at source, AOSP 16; makers to prove | R08 log 3–5 | S2 |
| PC-06 | A non-focusable overlay leaves the box's session alone | Vendor documentation | R08 §3.3 | S2 |
| PC-07 | Lock screen, shade and full screen can be noticed well enough to hide | To prove | R08 §3.4 | S2 |
| PC-08 | An edge-docked Bead can rest and be dragged without triggering Back | That an overlay may ask, within 200 dp per edge shared by all windows: verified at source, 16. The rest: to prove | none | S16 |
| PC-09 | Word-bearing overlays can be blanked in screen shares | Captures through the screen-capture service, from Android 15: the call is verified at source, its effect to prove. Screenshots and mirrored displays: not covered by it | R08 §3.4 | S12 |
| PC-10 | TalkBack, Switch Access and Voice Access can reach the Bead | To prove. Swiping in Google's TalkBack needs the class name of §4.3 (verified at source, 16.2) | R10 §D.6 | S8 |
| PC-11 | A Bead press may start the microphone service, 13–17 | Verified at source for 14, 16 and a 17-based tree, undocumented; makers to prove | R08 log 7 | S3 |
| PC-12 | The service can record beside another app | Verified at source | R08 §4.2 | S3 |
| PC-13 | First audio arrives inside T6 | To prove | none | S3 |
| PC-14 | Notification and widget taps may start it | Vendor documentation | R08 §4.1 | S3 |
| PC-15 | The current keyboard may start it, with microphone access | Start: vendor documentation. Access: to prove | R08 §5 | S9 |
| PC-16 | A microphone service has no time limit | Vendor documentation (excerpt) | R08 log 27 | S3 |
| PC-17 | A blocked microphone can be told from silence, and a phone-wide block from another app's recording | First: vendor documentation. Second: to prove | R08 §4.3 | S3 |
| PC-18 | The keyboard can hand back by itself, from Android 10 | Verified at source | R08 §5 | S9 |
| PC-19 | The tile can open the keyboard picker over another app | Not from the tile itself: verified at source, 13, 14, 16, 17-based. Through the capture screen or a small Just Talk window: to prove | none | S9 |
| PC-20 | Keyboards with a voice key find our `voice` subtype | Android's lookup returns one keyboard, system ones first: verified at source. Each keyboard, with the phone's own voice typing on and off: to prove | R08 log 30 | S9 |
| PC-21 | The service can switch itself off, and the accessibility shortcut can switch it on without a dialog | Verified at source; makers to prove | R11 §5 | S4, S10 |
| PC-22 | With the service off, banks that refused will run | To prove; by report one payment app needs a restart and one bank objects to the app being installed | R11 | S10 |
| PC-23 | Any app can read the enabled services and selected keyboard | Verified at source | R11 §2 | S10 |
| PC-24 | Force stop removes the service from the enabled setting | Verified at source; makers to prove | R08 log 6 | S4 |
| PC-25 | After a kill, reboot or update the service is bound again | Kill: verified at source, Android 14. The rest: to prove | R04 log 12, R08 §7 | S4 |
| PC-26 | Tile subtitle and keyboard banner work after a force stop | Not established | none | S4 |
| PC-27 | `onUnbind` leaves time to post a notification | Not established | none | S4 |
| PC-28 | Exit reason and time are readable from Android 11 | To prove | R08 §7.3 | S4 |
| PC-29 | Restricted settings and enhanced confirmation spare Play installs | To prove (inference) | R08 §6.2 | S1 |
| PC-30 | Advanced Protection on 17 blocks us and removes the grant | Verified at source, 17-based, behind a flag; shipped phones to prove | R08 §6.2 | S4 |
| PC-31 | A work-profile install can hold neither the service nor the tile, and can tell that it is one (Android 11+) | Verified at source; makers' own spaces to prove | R04 §2.4 | S4 |
| PC-32 | Key filtering delivers external-keyboard keys while the phone is awake | Verified at source | R08 §5 | S2, L1 |
| PC-33 | Live update rules | Vendor documentation | R08 §5 | L2 |
| PC-34 | Play accepts the design on the disclosure route | To prove; policy seen as excerpts | R08 §6 | S1 |
| PC-35 | Our event subscription does not slow typing | To prove | R14 §7 | S15 |
| PC-36 | Accessibility-sensitive boxes hide nodes and events but keep the input connection | Verified at source | R14 §2 | S2 |
| PC-37 | Sounds and audio focus work from our foreground service on 15–17 | Vendor documentation | R08 §4.1 | S3 |
| PC-38 | A tile tap can reach the running service or open a capture screen, on a locked phone after the unlock | To prove | R08 §5 | S3 |
| PC-39 | A resource switch hides the service on Android 10–12 | Not established | none | S1 |
| PC-40 | The selection action can replace the selection | To prove | R08 §5 | S2 |
| PC-41 | Unknown calls block switching on, 16+ | Verified at source | R08 log 11 | S4 |
| PC-42 | The window list shows whether the keyboard is visible, and where | Docked: vendor documentation. Floating or split: to prove | R08 §1.1 | S2 |
| PC-43 | From Android 15 a force stop also cancels pending intents and disables widgets | Vendor documentation | R08 §7.1 | S4 |
| PC-44 | Android 16's consent dialog shows the same two items whatever the service declares | Verified at source; makers to prove | R08 log 22 | S1 |
| PC-45 | The phone's built-in language model refuses calls from a keyboard | One project's measurement on one phone | R15 §3.7 | None: not part of the plan |
| PC-46 | Holding the tile can open its panel | To prove (background knowledge) | none | S3 |
| PC-47 | Casting can be told from the user's own monitor and from a desktop mode. Not relied on: §4.2 asks about every other display | Not established | none | S12 |
| PC-48 | A display can be recognised when it is connected again. If not, the question in §4.2 is asked each time | Not established | none | S12 |
| PC-49 | A touch that starts on the Bead reaches its window to the end, so targets drawn in another window can be hit-tested | To prove | none | S2 |
| PC-50 | An overlay can play haptics | To prove (inference) | R10 §B.6 | S3 |
| PC-51 | Neither the open sound nor a haptic is heard in the recording | Not established | none | S3 |
| PC-52 | After a tile tap the service can close the shade, and the text box then takes the focus back in time | Closing: public call from Android 12. Focus: to prove | none | S3 |
| PC-53 | The service can switch to our keyboard (11+) and switch it on or off (13+) | Verified at source; makers to prove | none | S9 |
| PC-54 | The input channel can be closed and reopened without reconnecting the service | Verified at source, 13, 16, 17-based; makers to prove | none | S2 |

## 14. Acceptance criteria

Run on the roadmap's version ladder and maker set. Counts are †.

1. A build check on the merged manifest fails on any event type, flag or capability not in §3.1, any permission or required hardware not in §9, a target API below 30, or `isAccessibilityTool` true.
2. An instrumented build asserts on every layout change that no overlay window, sheets included, is focusable.
3. In 100 show, drag, panel and sheet cycles over an active text box, the input session never ends and the keyboard never closes because of us.
4. Session end to last window removed: at most 150 ms (JT-BEAD-03).
5. The Bead appears 0 times in the masked-box test set, and 0 times on the lock screen in 50 lock cycles per phone.
6. 500 drags per phone that leave slop before 100 ms open the microphone 0 times.
7. 100 Bead presses per Android version and maker are logged by start path. Every refusal shows the plain reason and none shows the microphone hue. T6 holds on path A1, or Health names the phone and its capture-screen path has its own figure.
8. No Just Talk foreground service exists 5 s † after a session ends.
9. While paused, handlers, the input channel's included, record no app, window or text, and the Access log gains no rows.
10. Bank mode takes one tap; before the bank opens, the service is in neither the enabled setting nor `getEnabledAccessibilityServiceList()`; no "switched off" alert appears; the shortcut brings the Bead back.
11. After a forced stop, the first Just Talk surface opened says the Bead is off. A surface that S4 finds dead after a stop on a maker's phone is left out there and not promised.
12. With accessibility declined, on Android 10 and 17, keyboard dictation lands in the box and every shipped entry in §8 except hardware keys works.
13. Switching the service on causes no measurable typing slow-down (T12), as [test strategy](test-strategy.md) §7.2 defines it. S15 judges this.
14. A script confirms that disclosure, listing, declaration and service description name the same uses as JT-PRIV-12.
15. In 50 dictations started from the tile or a key in apps where an App Rule hides the Bead, with a shipped rule and, from M2, with one of the tester's own, the service makes no read and no write there, and each ends *Kept*, with Copy and the reason.
16. While "Is this your own screen?" is open, no start from the tile, a key or (M3) automation opens the microphone before it is answered. After No, the tile and a key start a dictation with the pill shown, and automation is refused.
17. In 50 dictations started and finished from the tile over a focused text box, the microphone opens before the shade closes, the box has the focus back within 500 ms † both times, and none ends in "Insert here?" or *Kept* for want of a text box.
18. On Android 10–12, and on 13 or later after "I don't need the Bead", 50 taps on the tile each open the capture screen with the microphone open and end with the words on the clipboard and in History. With `surfaces.tile.without_bead` set to the keyboard picker, 50 taps each open the picker and the microphone never opens. On a locked phone, with the Bead on and without it, 20 taps each ask for the unlock, and the microphone opens 0 times before it.

## 15. Open questions for the brief

None at revision 4.
