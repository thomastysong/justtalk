# Reliability and Health

**Status:** follows design brief revision 4; not built and not tested on a phone.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md). Where the two disagree, the brief wins.
**Read this if you are…** building `:core:health`, session recovery or the engine supervisor; writing the "Bead is off", Bank mode or prevention screens; running spikes S4, S5 or S10; or testing T2, T11 or T12.

This file owns JT-REL and the Health side of JT-QA-03. Owned elsewhere: processes and error types in [`overview.md`](overview.md); platform mechanics of the service, the microphone start and Bank mode in [`android-integration.md`](android-integration.md); the journal's file format, storage floor and models in [`speech-pipeline.md`](speech-pipeline.md); rigs, phones and release gates in [`test-strategy.md`](test-strategy.md); what is stored and for how long in [`data-privacy-security.md`](data-privacy-security.md); final strings in [`../ux/copy.md`](../ux/copy.md).

**Ships.** Recovery, engine supervision and storage (§5, §9, §10) in M1a; the rest in M1b. Later parts are marked M2 or M3.

**Standing of claims.** **[source]** platform code read by the research. **[vendor]** vendor documentation, partly seen as excerpts. **[background]** general platform knowledge the research did not verify. **[spike Sn]** to prove; spikes are in [`../product/roadmap.md`](../product/roadmap.md) §4. **[not established]** the research has no answer. **†** a starting value proposed here. `RF-n` labels are local to this file; `C1`–`C13` are checks under JT-REL-01, and `JT-REL-nn/Sn` are acceptance tests.

## 1. Rules

1. **Only the user can switch access back on.** No app can enable its own accessibility service **[source]** (research 11 §5).
2. **The Bead never reports its own absence.** Another surface does.
3. **Say only what was recorded.** "Was stopped" and "access was switched off" are two facts joined by "and", never by "because". Copy never blames the phone or the user without a record that tells them apart.
4. **Words first.** Unfinished sessions are found before any clean-up, and recovering them never waits for the Bead to return.
5. **Every surface computes the state live.** Stored facts explain it; they never prove "on".
6. **Nothing keeps watch between dictations:** no repeating timer, background job, wake lock or standing notification (JT-REL-03, JT-REL-11). Apart from short timers for what is on the screen, such as *When idle* and Undo, the only timers are the two one-shot ones of overview §7. The price is that a loss nobody witnessed is found at the next touch. A periodic check is not kill-proof (research 08 §7.3); it is added only if S4 finds that access often vanishes while the app is dead but not force-stopped.
7. **Never advise reinstalling.** No message, guide or error tells the user to remove the app and install it again (JT-REL-02).

## 2. What can stop Just Talk

*Home* is the app's first screen, *Tile* the Quick Settings tile, *Banner* the line in the Just Talk keyboard, *Notice* a notification.

| # | What happens | Can our code run? | Detected by | User is told | Way back |
|---|---|---|---|---|---|
| RF-1 | Access switched off while the app is alive: Settings, Android's shortcut, or the phone | Briefly, in the unbind callback; how long is **[not established]** | Unbind plus the enabled list (§3.1) | Notice at once; then Home, Tile, Banner | Guided fix (§4.3) |
| RF-2 | Access removed while the process is dead (reported after updates and deep sleep, research 04 §2.2) | No, until a surface is opened | Enabled list at the next process start | At the next Just Talk surface | Guided fix, then prevention (§7) |
| RF-3 | Force stop, by the user or a phone maker. Android removes the service from the enabled list **[source]** (research 08 log 6); on 15+ it also cancels pending intents and disables widgets **[vendor]** | No, until a surface is opened. Tile and keyboard: **[spike S4]** | As RF-2, plus Android's own record (§6.3) | Home always; Tile and Banner where they still run | As RF-2 |
| RF-4 | Process killed: memory, or a swipe from Recents that the phone does not treat as a force stop | Again, once Android binds the service (§3.2) | Unfinished journal; exit record | Not told, unless a dictation was cut short: recovered card (§5) | None needed |
| RF-5 | App process keeps crashing, or access is on but the service never starts | Yes, in short runs | Exit records and the time of the last start (§9); enabled but not connected for 10 s † | Home, Tile, Banner: "On, but not running" | Safe start (§9); switch off and on again |
| RF-6 | Battery restriction or app sleeping | Until it acts | Check C4 | Health. Never a Notice in advance | Maker card (§7) |
| RF-7 | Microphone permission removed, blocked phone-wide, or held by another app | Yes | Permission check; silenced callback **[vendor]**; no signal at all during a session | *Needs you* on the Bead or keyboard; during a session, "No sound from the microphone" | The permission, Quick Settings, or another way in (JT-CAP-08) |
| RF-8 | Phone refuses to start the microphone from the Bead | Yes | Exception at start | A small capture screen opens at once, the first time too, or a transparent start where S3 clears one; Health names the phone (brief §13) | The capture screen, or the keyboard; tried again after an update |
| RF-9 | Model missing or corrupt | Yes | File check; hash after a failed load | *Needs you*; Health | Starter model at once where it covers the language, else audio kept; download again |
| RF-10 | Engine crash or hang | Yes: separate process | Supervisor (§9) | Longer Working; after a second loss, *Problem* with the audio safe | Automatic once; then *Try again* |
| RF-11 | No network | Yes | Engine chain (JT-ENG-02) | On the result and the Receipt. Never an alarm | On-device result; for a language no on-device engine covers well, audio kept with *Try again* |
| RF-12 | Storage full | Yes | Free space before and during a session | Session stops and is kept, with the reason | §10 |
| RF-13 | App update | Again, once bound | App version changed since the last start | Not told, if the Bead returns | None needed (JT-REL-10) |
| RF-14 | Reboot | After first unlock **[spike S4]** | — | Not told | None needed |
| RF-15 | Advanced Protection, Android 17: blocks services not declared as accessibility tools **[vendor, excerpt]** and removes a grant that exists; both seen behind a flag in one Android 17-based source **[source]** (the block: research 11 §5), shipped phones **[spike S4]**. In that source an administrator's own allow list overrides it | Unknown **[spike S4]** | State readable from Android 16 **[source]** | Home and Health: reason, no "fix" | Just Talk keyboard (JT-REL-06). Switching Advanced Protection off does not restore the grant: the user must switch Just Talk on again |
| RF-16 | Installed in a work profile: the service cannot be enabled **[source]** (research 04 log 18), and Android offers no tile there **[source]** | Yes, except the Bead and the tile | `UserManager.isManagedProfile()`, Android 11+ **[source]** | First run, Home, Health | The Just Talk keyboard; for the Bead or the tile, an install in the personal profile |
| RF-17 | Administrator block, applied when the service binds **[source]** (research 11 §5) | Yes, except the Bead | Method **[not established]** | As RF-16, naming the organisation | Keyboard and tile |
| RF-18 | Switching back on is refused: a call with a non-contact (16+), or a test build installed from a file **[source]** (research 08 §6.2) | Yes | The guided fix returns without access | In the guided fix | After the call; or allow the restricted setting |
| RF-19 | Notifications off | Yes | Check C3 | Health (recommended, not broken) | Allow. Until then RF-1 behaves like RF-2 |
| RF-20 | App data cleared, or Android's own limits on apps nobody opens | **[not established]** | Bead set up in Android, but no facts stored | Home, as first run | First run (§13) |
| RF-21 | The microphone in use disappears, for example a headset disconnects | Yes | Device change during capture | The pill says so | Recording moves to the phone's microphone; nothing already said is lost (JT-CAP-06) |

**Not a failure:** Bank mode, Pause (JT-PRIV-08), and Hidden by a rule or for a while. Bank mode is called "off for your bank", never only "off"; the other two are never called "off".

**How common it is.** One shipping dictation app counted 21 of 99 installs losing accessibility access at least once: 43 losses, 36 later recovered, most of them orderly stops with no known cause (research 14 §3.4; that developer's own figures).

## 3. Presence

### 3.1 One state, three signals

`PresenceMonitor` in `:core:health` answers one question for every surface: is the Bead there, and if not, why?

| Signal | Read from | Proves |
|---|---|---|
| **Enabled** | `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES`, long or short spelling of our name | The user's switch is on |
| **Bound** | `AccessibilityManager.getEnabledAccessibilityServiceList()`, which returns bound services | Android has started it |
| **Connected** | Our own `onServiceConnected` in this process | It can work |

The first two are readable by any app **[source]** (research 11 §2). *Bound* is used to confirm that Bank mode took effect (§8). Only *Connected* proves "on": in a work profile the bound list is the personal profile's **[source]** (research 11 §2), so it can show another copy of Just Talk.

The state is computed afresh each time a surface asks. The first row that matches gives it:

| # | Condition | State |
|---|---|---|
| 1 | Connected, whatever else is reported | `On`. Paused and Hidden are details of it |
| 2 | Android 10–12, work-profile install, administrator block, or Advanced Protection on under Android 17 | `Unavailable` |
| 3 | Not enabled, `bank_since` set | `BankMode` |
| 4 | Not enabled, `bead_wanted` unset or no | `NotSetUp` |
| 5 | Not enabled | `Off` |
| 6 | Enabled, not connected, first seen so by this process less than 10 s † ago | `Connecting` |
| 7 | The same, 10 s † or more | `NotRunning` |

- **"I don't need the Bead"** on Home sets `bead_wanted` to no and stops every "off" message, Home's included, for people who switched it off for good (JT-REL-04).
- When any check of §6.1 changes between working and not, the automation event *health changed* fires (M3).

### 3.2 How the Bead comes back

| After | What Android does | Standing |
|---|---|---|
| Process kill or crash | Marks the service crashed, keeps it enabled, binds it again; after a second quick crash only about 30 minutes later (§9) | **[source]** for Android 14 (research 04 log 12). Other versions and makers **[spike S4]** |
| Swipe from Recents | On stock Android, a plain kill: the Bead returns. On some makers' phones, by report, a force stop: it does not (RF-3) | **[spike S4]** |
| Reboot | Binds enabled services after first unlock | **[background]**, **[spike S4]** |
| App update | Binds the service again | **[spike S4]** |

No boot receiver, restart alarm or second service is used. On every connect, in this order:

1. Record "connected"; clear Bank mode and withdraw any "switched off" Notice.
2. Load settings, off the main thread. The Bead is not drawn before this.
3. **Look for a text box that is already active.** Its start signal may have been sent while we were dead **[spike S4]**. If there is one, the Bead appears within 1 s † of the connect.
4. Hand unfinished journals to recovery (§5).
5. If the app version or Android's build changed, run the re-checks of §6.4.

### 3.3 Facts kept

In DataStore, no user content, readable without opening the database:

| Fact | Written |
|---|---|
| `bead_wanted` | Set to yes on every connect, to no by "I don't need the Bead"; unset before the first connect |
| `connected_at` | Every connect |
| `last_seen_at` | While handling a text-box focus, at most every 15 min † |
| `disconnected_at`, `disconnect_kind` | In the unbind callback, before anything else |
| `bank_since` | Before Bank mode switches the service off |
| `started_at` | Every start of the app process, once the previous value has been read (§9) |
| `app_version`, `os_build` | End of each start |
| `stops` | The last 20 † stops: time, class, certainty, process. Android's records are copied here at each start, so later pruning does not matter |

## 4. "Bead is off"

### 4.1 Surfaces and wording (JT-REL-04)

| State | Tile subtitle | Keyboard banner | Home, first line | Notice |
|---|---|---|---|---|
| **Off** | "Off, tap to fix" | "The Bead is off · Fix it" | "The Bead is off", the cause (§6.3), and the two steps; the first has the button **Open settings** | §4.2 |
| **NotRunning** | "Not running, tap to fix" | "The Bead is not running · Fix it" | "Android has it switched on but has not started it. Switch it off and on again." | None |
| **Connecting** | "Starting…" | None | None | None |
| **BankMode** | "Off for your bank" | "The Bead is off for your bank · Bring it back" | "The Bead is off for your bank", since when, and the way back | Silent (§8) |
| **Unavailable** | No status; a tap opens the capture screen or, if chosen, the keyboard picker (below). In a work profile there is no tile | None | The reason, button **Use the Just Talk keyboard** | None, except at unbind (§4.2) |
| **NotSetUp** | No status; a tap as for Unavailable | None | "The Bead is not set up yet." **Set up the Bead**. No line after "I don't need the Bead" | None |
| Paused | "Paused"; a tap resumes and records nothing | None | "Just Talk is paused. It is not observing anything." **Resume** | Silent |
| Hidden | "Hidden until 15:20", or "Hidden here because: banking app" (the row of [bead-spec](../ux/bead-spec.md) §10 that won) | None | The same, with **Bring back** | Silent, timed hides only |

- **Home always reports,** except after "I don't need the Bead". Tile and banner report where Android still runs them after a stop **[spike S4]**. A surface that fails on a maker's phone is removed from that phone's promise, in Health's text too. If both are silent, that maker is named as a published exception to T11, and the app says so when it is opened. The widget joins in M3; Android 15+ disables it after a force stop.
- **Tapping the tile when it says "tap to fix"** opens the guided fix (§4.3), with **Dictate to clipboard** beside it: the text goes to the clipboard and History, and from M2 to Notes too (JT-SRF-03).
- **Where the Bead cannot type** (Unavailable, NotSetUp, or after "I don't need the Bead"), a tap on the tile opens the capture screen, which records at once; the text goes to the same places. The screen's button **Use the Just Talk keyboard** opens Android's keyboard picker. The setting "Without the Bead, the tile opens" (`surfaces.tile.without_bead`: the recorder, by default, or the keyboard picker) can make the tap open the picker instead.
- **In an app where an App Rule hides the Bead,** a tap still dictates, but that dictation ends *Kept*, with Copy, and says why (brief §6.4). For Bank mode see §8. On a locked phone a tap asks for the unlock first, in every state **[spike S3]**. Holding the tile opens its panel in every state **[spike S3]**.
- **Android 10–12:** the Bead was never offered, so Home shows no Bead line at all.
- If a dictation was cut short, Home shows the recovered words above the status.
- **Pause always links to Bank mode:** "Banks still see Just Talk. Use Bank mode." Hidden shows the same line where an app from the bundled finance list is installed. Where the reason for hiding is "banking app", the tile's panel and Health add: "If it refuses to open, use Bank mode."

### 4.2 The notice posted at unbind (JT-REL-07)

```mermaid
flowchart TD
  U["onUnbind, or onDestroy if unbind never ran"] --> F["Write disconnected_at. Stop a Bead session's recorder. Its journal goes to recovery"]
  F --> B{"bank_since set, or a practice run open?"}
  B -- yes --> Q["No alarm"]
  B -- no --> E{"Still in the enabled setting?"}
  E -- no --> P["Post the notice now"]
  E -- yes --> W["Look again after 1 s †"]
  W -- "gone" --> P
  W -- "still enabled" --> S["Post nothing: update, shutdown or rebind"]
```

**"At once" means within 2 s † of the callback.** The second look exists so that an app update never raises a false alarm. When the service switches itself off, the setting has already changed by the time unbind runs **[source]** (Android 13, 16 and 17-based). For the other causes, and on makers' versions, S4 finds out.

The first row that applies gives the text:

| Case | Text | Actions |
|---|---|---|
| Advanced Protection on (Android 17) | "Just Talk was switched off" · "Advanced Protection is on, and it blocks the Bead." | **Use the keyboard instead** |
| Android's accessibility shortcut is set up for Just Talk | "Just Talk is off" · "Hold both volume keys to turn it back on.", naming the shortcut the person set up. A deliberate press cannot be told from a revocation, so the wording is neutral | **Fix it** · **Use the keyboard instead** |
| Otherwise | "Just Talk was switched off" · "‹day› ‹time› · Its accessibility access was switched off." | **Fix it** · **Use the keyboard instead** |

- Which shortcut is set up is read from Android's shortcut settings **[source]** (research 11 §2).
- **A practice run** (§8, step 1) switches the service off on purpose. If the user leaves it with the service still off, the notice is posted then.
- Own channel; one notice at most; sounds once, but the neutral one is silent (JT-REL-07); withdrawn on the next connect. If it cannot be posted, the next surface carries the message.

### 4.3 The way back

The same guided fix opens from every surface; the system screen is at most two taps away.

1. **Shortcut first, if it is set up:** "Hold both volume keys" (or the gesture in use). Android then enables the service with no consent dialog **[source]** (research 11 §5). Whether the assignment survives a force stop, and makers' versions, are **[spike S4]**; until proven, step 2 is shown beside it.
2. **Otherwise Android's accessibility settings,** with a picture of the main switch for this maker. Android shows its full-access warning again (one project's report, research 14 §3.4). A direct link to our own page is not guaranteed **[source]** (research 11 §5).
3. **Return.** The app notices the grant within 2 s and comes back by itself (JT-ONB-05), with the Bead over the practice box. If the user returns without access, the guide names the block it can detect (RF-15 to RF-18), or shows the picture again. If access is on but the service still does not start after one off-and-on, it names an administrator's block as a possible cause and offers the Just Talk keyboard.
4. **Offer the shortcut** if it is not set up, so that next time step 1 applies (brief §6.4). Set-up ends with a practice run.
5. **Prevention** (§7) follows if this maker's steps are not done. Exception: RF-1 with the shortcut set up, which was probably deliberate. There the guided screen asks one line instead, "Didn't switch it off yourself?", with the button **It wasn't me**. The button opens this maker's card and counts the loss as unexplained.
6. **From the second unexplained loss in 30 days †,** Health says how often it has happened and recommends the Just Talk keyboard as the main way in on this phone. The Bead stays available. Every loss is *unexplained* except Advanced Protection and that same RF-1 case, unless the user tapped **It wasn't me**. Without that tap, Health still counts the RF-1 case in the total, as "may have been you".

## 5. The journal and session recovery (JT-REL-05)

The file format, encryption and one-second bound are in [`speech-pipeline.md`](speech-pipeline.md) §3. This section owns what happens to a session whose process died.

```mermaid
stateDiagram-v2
  [*] --> Open: press
  Open --> Closed: outcome, or the reason there is none, then History row
  Open --> Orphan: neither of them at a process start, or after unbind
  Orphan --> Closed: no audio, or text and outcome already known
  Orphan --> Queued: audio or text still to work on
  Queued --> Decoding: engine free, no live session
  Decoding --> Queued: a live session starts, or the first attempt died
  Decoding --> Closed: text made, or the reason there is none
  Decoding --> SetAside: second attempt died, or no engine for the language
  SetAside --> Queued: user taps Try again
  SetAside --> Closed: user deletes it, or retention ends
```

| Last good record in the journal | Recovery does | Ends as |
|---|---|---|
| No audio | Deletes the file | Nothing shown |
| Audio, no original | Decodes from the end of the last finished segment, then the text stages | Kept |
| Original, no final text | Text stages | Kept |
| Final text, no "send issued" | Nothing to compute | Kept |
| "Send issued", no outcome | **Never sends again** | Check it |
| Cancelled | Nothing; the 24 hours go on | Cancelled |
| Outcome, or the reason there is none, but no History row | Writes the row | As recorded |
| Decodes to nothing, or the text stages leave nothing | Keeps the audio 24 hours †, but not with "keep nothing" on; no card | No outcome. History shows "No words found · Try again" if sound was heard, a quiet row if nobody spoke, or "Nothing left to insert · Use original" (brief §6.3). What *Try again* does is in [`speech-pipeline.md`](speech-pipeline.md) §2.3 |
| Damaged | Uses every record that passes its check | Kept, or *Problem* if none does |

**Rules**

1. Scan at every process start, off the main thread, before retention clean-up; also after an unbind that cut a session short. Newest session first.
2. On this phone only. A recovered session goes to no remote engine, recogniser or language model, until the user taps (JT-CAP-03). Until then clean-up is at most Tidy; *Try another Mode* applies the Mode's own level.
3. Start 10 s † after process start, or at once if a Just Talk screen is open. If the last stop was for memory, use the smallest installed engine that covers the language.
4. Write the attempt number **before** each attempt. After two † attempts that died, set the session aside as *Problem*: audio playable, *Try again* by hand. One bad recording can never cause a crash loop.
5. History rows are keyed by session id, so a kill during recovery cannot create a second row.
6. **Never insert by itself.** The newest recovered session opens one *Kept* card (Insert here · Copy) at the first of: the Bead's next appearance, the Just Talk keyboard's next opening, Home. In M1a and on Android 10–12 that means the keyboard or Home. The others wait in History marked "Recovered". The Receipt says so, with the cause if known.
7. **"Keep nothing", and text boxes kept out of History:** there is no History to wait in, so each recovered session is offered once, newest first. A new dictation does not delete words that have not been offered yet. Once offered, they are deleted when dismissed or when the next dictation starts (JT-CAP-03).

## 6. Health (JT-REL-01)

### 6.1 Checks

Health has at least these checks. Each returns Working, Broken, Not applicable or Unknown. Unknown is never shown as Working. *Recommended* checks count as "to fix" but never as "not working".

| ID | Check | Measured by | Fix | Standing |
|---|---|---|---|---|
| C1 | **Accessibility access:** on and connected | Presence (§3.1), in the words of §4.1, with the reason when hidden | §4.3 | **[source]** |
| C2 | **Microphone** | Permission; result and start path of the last start; silenced flag. A phone-wide block shows only while recording, so the row says when it last heard sound | Permission, or Quick Settings | **[vendor]** (research 08 §4.3). Telling a block from another app's recording: **[spike S3]** |
| C3 | **Notifications** (recommended) | App permission and the "Switched off" channel | Allow | **[background]** |
| C4 | **Battery restrictions** (recommended) | `isIgnoringBatteryOptimizations`, plus the maker's steps | §7 | **[background]** (named in research 08 §7.3); what makers report **[spike S4]** |
| C5 | **Speech engine** | Files and sizes present; last load; last self-test; losses in 7 days | Download again; use the starter | Own data |
| C6 | **Storage** | Free space against §10 | Storage screen | Own data |
| C7 | **Advanced Protection** (16+) | `isAdvancedProtectionEnabled()` | Keyboard. On 16 it is only a note: the block arrives with 17 | Reading **[source]**; block as RF-15 |
| C8 | **Work profile** | `UserManager.isManagedProfile()`, Android 11+; needs no permission | The Just Talk keyboard | **[source]** |
| C9 | **Last recorded stop** | `stops` (§3.3) | "Why did this happen?" | §6.3 |
| C10 | **Way back by shortcut** (recommended once Bank mode has been used or access was lost) | Whether Android's shortcut settings name Just Talk | Set up and practise | **[source]** (research 11 §2) |
| C11 | **Another way in** (recommended) | Just Talk keyboard enabled | Enable | **[source]** (research 11 §2) |
| C12 | **Your engine** (M2, only with a provider set up) | Key present; last answer per provider | Key page, naming the provider; **Add key** if the key is missing | Own data |
| C13 | **Administrator's block** in the personal profile | — | Keyboard and tile | Method **[not established]** (S4) |

- **When they run:** when Health or Home opens, on return from a fix, after a failed dictation, after an app or system update. Never on a timer.
- Home's status line is the worst result. "Everything works" needs every applicable check to be Working; a step the user marked as done counts.
- On Android 10–12, and after "I don't need the Bead", C1, C4, C7, C10 and C13 are Not applicable.
- **Also on this screen:** the self-test, the numbers of §11, Reset the Bead, the reason with **Bring back** while the Bead is hidden, Report a problem, replay first run, links to the public tracker, changelog, known-issues list and compatibility page (JT-SUP), and an explanation of Google Play's accessibility reminder before it first appears (JT-QUIET).

### 6.2 The self-test

One button, about ten seconds, on Health's own screen with its own text box. No History row; the clip is deleted at the end.

| Step | Does | Passes when | Failure says |
|---|---|---|---|
| 1 Microphone | Records 3 s through the normal session path | First frame within 3 s; not silenced; not all zeros | "No sound arrived", or "Sound arrived, but no speech" |
| 2 Speech engine | Decodes a bundled clip, then the user's words | The bundled clip gives its expected words | "Did not answer", or "Answered wrongly" |
| 3 Typing in | Commits a fixed sentence through the Bead's route if On, then the keyboard's if it is the current one | The box holds the sentence exactly once **and** the inserter's verdict is *Inserted* | "Not there", "There twice", or "There, but not confirmed" |

Because the box is ours, step 3 also tests the witness behind *Inserted*. The bundled clip lets the engine pass when nobody speaks.

**What a pass does not prove:** that another app accepts text, or that the microphone may start with no Just Talk screen visible (PC-11 in `android-integration.md`). So Health also shows the last real dictation from the Bead, with its time and outcome.

### 6.3 Naming the cause (JT-REL-02)

First match wins. *Certainty* decides how the sentence is phrased.

| # | Enabled? | Our record | Android's record | Certainty | Sentence on Home |
|---|---|---|---|---|---|
| 1 | No | — | Advanced Protection on (17) | Recorded state | "Advanced Protection is on, and it blocks the Bead. The Just Talk keyboard still works." |
| 2 | No | `bank_since` | — | Recorded | "The Bead is off for your bank." |
| 3 | No | Unbind ran | — | Time yes, who no | "Just Talk's accessibility access was switched off on Tuesday at 14:02." |
| 4 | No | No unbind | Force-stopped (15+), or an exit record that S4 maps to a stop | Recorded | "Just Talk was stopped on Tuesday at 14:02 and its accessibility access was switched off." Without a recorded time, the day and time are left out |
| 5 | No | No unbind | Anything else, or nothing | Unknown | "Just Talk's accessibility access is off. Android did not record why." |
| 6 | Yes, not connected | — | — | Recorded state | The NotRunning line of §4.1 |

| Android | Available record | Standing |
|---|---|---|
| 10 | None. There is no Bead here, so only cut-short sessions are affected | — |
| 11–14 | Reason and time of past process exits (`ApplicationExitInfo`) | **[background]**, **[spike S4]** |
| 15–17 | The same, plus `ApplicationStartInfo.wasForceStopped()` | **[vendor]** (research 08 §7.1) |
| 17 | Memory-limiter kills: `REASON_OTHER` with "MemoryLimiter:AnonSwap" in the description; a dedicated `REASON_MEMORY_LIMITER` is described for 17 QPR2 | **[vendor, excerpt]** (research 08 §7.3) |

**Limits**

- An exit record says why a **process** ended, not why access was lost.
- Whether a person's force stop and a maker's are recorded differently is **[not established]**, so neither is named.
- The app and the engine process each leave records. Only the app's explain a missing Bead.
- The map from Android's reasons to our classes (stopped · memory · crash · update · unknown) ships as data filled in by S4. A reason not in the map is *unknown*.

### 6.4 After a system update (JT-REL-08)

Some makers are reported to reset battery settings with firmware updates (research 08 §7.2). When a process start finds a new Android build:

1. Re-run every check, and the self-test of each installed model.
2. Forget "microphone start refused" results, so the normal path is tried again. An app update does this too.
3. Steps the user marked by hand change to *Check again after the update*.
4. If a check that was Working is now Broken or restricted: **one** silent notice, "A system update changed a battery setting", with **Open Health**, and the Home line. If only hand-marked steps are in doubt: the Home line alone.

If Android starts nothing of ours after the update, this happens at the next surface.

## 7. Prevention, per phone maker (JT-REL-08)

The card appears once, after the first successful dictation into another app and only if the Bead is set up, then lives in Health. Samsung, Xiaomi, Oppo and OnePlus have cards in M1b; vivo and Honor get theirs once tested on one. Until then, and for any other maker, there is Android's own battery step: the generic card in the table below. A maker's card covers up to four kinds of step: unrestricted battery, never-sleeping apps, autostart, lock in Recents. Candidate steps per maker are in [`android-integration.md`](android-integration.md) §10; they come from community pages of varying age. **Exact screens, names and paths must be verified per maker and per version before any is shown.** So the steps are data, not code, shipped read-only with each release. Structure only:

```json
{
  "maker": "‹manufacturer value›", "skinVersions": "‹range›", "androidVersions": "‹range›",
  "steps": [{
    "id": "battery_unrestricted",
    "settingName": { "en": "‹label exactly as this build shows it›" },
    "open": ["‹direct screen, if one was proven›", "app_info"],
    "detect": "battery_optimisation | maker_probe | none",
    "resetByUpdate": "yes | no | unknown",
    "proof": { "run": "‹S4 run›", "phone": "‹model›", "build": "‹firmware›",
               "date": "‹date›", "changedOutcome": "yes | no | unknown" }
  }]
}
```

| Rule | Detail |
|---|---|
| No proof, no path | An entry without `proof` for this maker and version range is not used. The generic card shows instead: "Find the battery setting for Just Talk and choose the least restricted option", opening App info |
| Honest benefit | `changedOutcome: yes` → "Keeps the Bead running on this phone". `unknown` → "May help". `no` → dropped |
| Step states | *Detected* · *You marked this done* · *To do* · *Check again after the update* (§6.4). Only the battery-optimisation state is expected to be readable **[spike S4]**; autostart has one community probe, for older Xiaomi firmware (research 08 §7.2) |
| No direct screen | Fall back along `open`; if a screen fails to open, record it and use the next |
| No permission request | Just Talk links to the battery setting and never requests the exemption (research 08 §7.3) |

If the Bead does not survive on a maker's phones even with every step applied, first run recommends the keyboard there (roadmap S4).

## 8. Bank mode (JT-REL-09)

The platform sequence is in [`android-integration.md`](android-integration.md) §3.4. This section owns the state, the order and what can go wrong. Entry: the tile's panel, an app shortcut and Health in M1b; the App Rule card in M2. Offered only when Presence is On, Connecting or NotRunning; in the other states the service is already off, and *Open ‹your bank›* simply opens the bank.

| Step | Do | If it fails |
|---|---|---|
| 1 | First use only: offer to set up Android's shortcut, ending with a practice run (off, then on again), and to add the tile if it is missing. The first volume-key use on a phone shows a system dialog instead of toggling **[source]** (research 11 §5) | "Not now" continues; the way back is then Settings |
| 2 | End any session as *Kept* | — |
| 3 | If the Just Talk keyboard is selected, hand back to the previous one | Say that some banks object to it |
| 4 | Write `bank_since`, **then** post the silent notice "The Bead is off for your bank" | Notice missing: Tile, Banner and Home still say it |
| 5 | `disableSelf()`; wait until the service is neither enabled nor bound, at most 2 s † | Clear `bank_since`, withdraw the notice, say "Android did not switch Just Talk off", and open the settings screen |
| 6 | With *Open ‹your bank› without Just Talk*: only now open the bank | Say so; the service stays off |

- **Step 4 comes before step 5** so that a kill between them cannot raise the alarm of §4.2.
- **While it is on:** the keyboard and Notes work, and a tap on the tile opens the way back. Bank mode survives a reboot, update or force stop and is never counted as a loss.
- **The way back** is §4.3, steps 1 and 2. With the shortcut set up, the notice names it: "Hold both volume keys to bring it back." Connecting clears Bank mode with no further tap.
- **Forgotten:** Home, Tile and Banner keep saying it. There is no second notice.
- **Three limits,** stated on this sheet and, for a listed app, before the Bead is first switched on (JT-ONB-03): a few banks also object to an unfamiliar keyboard being *enabled*; one payment app (reported in India) stays blocked until the phone restarts; one South African bank is reported to look for the app being *installed*, which Bank mode cannot help. All rest on reports **[spike S10]**. From Android 13 the service could also switch its own keyboard off and on again **[source]**; Bank mode does not, and S10 finds out whether any bank needs it.
- **The bank still refuses:** for an app the bank matrix lists, name its limit. Otherwise: "Just Talk's accessibility access is off. Something else on this phone may be the cause." Both lead to **This app refused** in Report a problem, which feeds the compatibility page (JT-SUP).
- **No promise.** Copy never says a bank will accept Just Talk.

## 9. Engine supervision and watchdogs

`EngineSupervisor` sits in the app process, in front of the client described in [`overview.md`](overview.md) §6. Watchdogs run only while a session, load or job is active.

| Watch | Trips when | Action |
|---|---|---|
| Engine process gone | Binder reports it | Bind again and replay from the journal, **once** per session; a second loss ends in *Problem* |
| Load hangs | 20 s † without "ready" (4–7 s measured on one phone, research 09 §2.2) | End the process; load the starter model |
| Decode hangs | No callback for the longer of 10 s † and three times the expected decode time | Treat as a loss |
| Rewrite late (M2) | 1.5 s on the phone, 3 s with a key (JT-ENG-02) | The Tidy text goes in; a late result waits in History. Not a loss unless the process is gone |
| Bad model | A load fails | Re-hash. Mismatch: quarantine the file, use the starter, offer the download |
| Repeated losses | Two † with the same model in 24 h | Run its self-test. On failure, or if the cause was memory, use the next smaller installed engine until the user chooses again |
| No first audio frame | 3 s | "Starting…" becomes the plain reason |
| Recorder without a session | Any time | Close the microphone at once and log a defect |
| Bead drawn but not usable | After each show: its window is not attached, is off-screen, or is fully transparent | Remove and add it once; then log a defect. A review of another product describes such an invisible control (research 12 §5.2) |
| App process crashes | Once within two minutes † of starting, or three times in 10 min | Safe start |

- **Never silent.** A switch to a smaller engine appears on the Receipt and in Health (JT-ENG-05).
- **When safe start applies** (JT-REL-10). After a crash within two minutes † of starting, or three crashes in ten minutes. For the first, two signs must agree: Android's last exit record for the app process says crash, native crash or not responding, and that run ended less than two minutes after `started_at` (§3.3). A short run alone is not enough, because a memory kill, a force stop, an update, a switch-off or a restart of the phone also ends one. Crashes of the engine process never count. One early crash has to be enough: after a second one within two minutes of a start, Android waits about 30 minutes before it starts the service again, then longer **[source]** (Android 13 to 17). S4 measures the wait on makers' phones.
- **What safe start does:** until the user asks for their own back, the default look and position, no model loading at focus, and learned insertion profiles ignored. Hide rules, "keep nothing" and every red switch stay as the user set them, and nothing they made is changed. Home says "Just Talk crashed, so the Bead is back with its default look and position", with **Use my look and position again** and **Report a problem**. Ending the loop matters: one project reports that repeated crashes made Android mark its service as malfunctioning (research 04 §2.2).
- **Not built:** anything that restarts the accessibility service, or a foreground service that guards it.

## 10. Storage pressure

| Free space | Just Talk does |
|---|---|
| 1,000 MB † or more | Nothing |
| Under 1,000 MB † | C6 turns *recommended*. Unfinished downloads are removed, and old model versions whose successor has passed its self-test, without waiting for their usual seven days (all can be downloaded again). New downloads are refused, with the sizes |
| At `capture.low_storage_floor_mb` (200 MB †) | A running session stops and keeps what it has. A new press is refused: "This phone is almost full. Just Talk has nowhere safe to keep your words." Button: **Free up space** |
| A write fails above the floor | As at the floor; the last flushed second is kept |

- **Never deleted to make room:** unfinished sessions, text, Notes, or audio still inside the user's retention period. Retention and the History budget run as set; pressure never shortens them.
- **Free up space** lists models, audio and text with sizes. Audio is offered oldest first and deleted only by a tap on **Delete now**. This deletes at once, and the list says so first. A dictation or note deleted in the ordinary way waits 24 hours in Recently deleted, where it would still take up space (JT-HIST).
- The floor is also the reserve for closing the open session and writing its History row.
- Models live in app storage, not the cache, so that Android's cache clean-up should not remove them **[spike S5]**.

## 11. Numbers kept on the phone

Health's own daily totals, kept 90 days †, shown for 30. They are separate from Stats (JT-STAT). No text, no audio, no times of day; one tap clears them. Insertion figures in detail are in [`insertion-engine.md`](insertion-engine.md) §14.

| Number | Definition |
|---|---|
| **Outcomes** (JT-QA-03) | *Inserted*, *Check it*, *Kept*, *Problem*: count and share. *Cancelled* is counted apart. A session in which no words were found, nobody spoke or nothing was left to insert has no outcome and is not counted |
| **Presence rate** | Text boxes where the Bead was shown within 200 ms †, out of those where [`bead-spec.md`](../ux/bead-spec.md) §10 says Ready or tab |
| **Time off** | From the recorded stop (or `last_seen_at`, marked "about") to the next connect. Bank mode is excluded |
| **Losses** | Times access was lost, by class of §6.3; those that "may have been you" (§4.3) are marked. Practice runs and Bank mode are excluded |
| **Recovered** | Sessions found unfinished, by the outcome each ended with |
| **Engine losses** | Per model: crash, hang, memory |
| **Time to text** | Release to commit, and release to the app's own signal: p50 and p95, per engine |
| **Used today** (JT-REL-11) | Minutes the microphone was open, minutes a model was loaded, processor time of both processes. Never a battery figure: Android gives an app none for its own share |

**Presence rate alone would lie.** With the service off, no text box is seen, so nothing is missed. Health always shows it together with time off: "Shown in 99% of text boxes. Off for about 6 hours in the last 30 days."

**Sharing (D13, JT-PRIV-05)** is off, manual and visible. The numbers leave the phone only inside a problem report. **Add these numbers to a problem report** opens "Report a problem" with this part alone ticked, shows all of it, and hands the file to Android's share sheet; the user picks where it goes. Nothing is sent by itself. The rest of the bundle, and the one dictation or picture a person can add by hand, are in [`data-privacy-security.md`](data-privacy-security.md) §12. The numbers themselves:

- Contain: 30-day totals, app version, Android version, phone maker and model, engines used.
- Never contain: words, audio, dates, keys, provider addresses, or any identifier.
- Apps appear by kind. Their names are a separate, unticked choice, because a list of apps says a lot about a person.
- Published rates come from the test rigs, never from shared numbers.

## 12. Acceptance tests

Phones, rigs and the nightly random run are in [`test-strategy.md`](test-strategy.md) §6; its labels JT-QA/K1–K14 are the events, and the rows below are what must hold for JT-REL. Storage, network, microphone and clock faults are K8–K10, K12 and K14 there and are not repeated. A row marked * can fail because of the phone: the result is then published per maker, and the promise on that phone changes.

**Kill tests**

| ID | Do | Must be true |
|---|---|---|
| JT-REL-05/S1 (T2; K1, K2, K4, K7) | 100 kills per phone at random moments of a dictation, split as test-strategy §2 sets | Every session is in History; at most the last 1 s of audio missing; 0 inserted without a tap; 0 duplicate rows |
| JT-REL-05/S2 (K3) | Kill 50 † times between "send issued" and the verdict | 0 second writes; all end *Check it* |
| JT-REL-05/S3 | Kill the app again during recovery, once and twice | One row; after two, *Problem* with playable audio and no third automatic attempt |
| JT-REL-05/S4 | Recover with a chain that starts remote and a Mode that rewrites with a key, network on | No connection opened before a tap; Receipt says "Recovered" |
| JT-REL-05/S6 | With "keep nothing" on, kill two dictations, then start a third before opening any card | Both are offered once; after both are dismissed no file or row remains |
| JT-REL-10/S1 (K7) * | Kill the process, swipe the app from Recents, reboot and unlock, update the app: 20 † each | The Bead is there at the next text box with no action, and in a box already active within 1 s † of the connect. Where the phone treats the swipe as a force stop, JT-REL-04/S1 applies to it instead |
| JT-REL-07/S1 (K5) | Switch access off in Settings, and with the shortcut, app alive: 20 † each, with the shortcut set up and not | Notice within 2 s †; one at most; neutral, silent and naming that shortcut exactly when one is set up; gone after reconnecting. With notifications denied, the next surface says it |
| JT-REL-07/S2 | Update the app 20 † times; reboot 20 † times; 20 † practice runs | 0 "switched off" or "is off" notices |
| JT-REL-07/S3 | With the shortcut set up, switch access off twice; open the guided fix both times and tap **It wasn't me** once | That loss is unexplained and the maker's card opens; the other is in Health's total as "may have been you" |
| JT-REL-04/S1 * | Force stop, then open only the tile, only the keyboard, or only the app | The first one opened says the Bead is off and reaches the system screen in two taps |
| JT-REL-04/S2 | Put Presence in each state of §4.1; then tap "I don't need the Bead" | Every surface shows its own line; the wording of Off appears only for Off. After the tap no surface says "off", and the tile opens the capture screen, which records at once, or the keyboard picker where that is chosen |
| JT-REL-02/S1 | Cause each row of §6.3 on Android 13 to 17 | The sentence matches the row; no cause is claimed without its record |
| JT-REL-06/S1 * | Advanced Protection on (Android 17); a work-profile install; an administrator block | Home gives the reason (administrator: once S4 has found how to detect it); the main button is the keyboard; nothing offers to turn the Bead back on. In the work profile the keyboard dictates, and neither the Bead nor the tile is offered |
| JT-REL-09/S1 (K6) | 50 † Bank mode cycles over all M1b entries, some during a dictation, some killed between steps 4 and 5 | One tap each after the first use; service neither enabled nor bound before the bank opens; 0 alarms; 0 lost sessions; Bank mode clears on connect |
| T11 * | Test-strategy §2 and §6: seven days, a text box focused three times a day, with the prevention steps (the gate) and without (published) | At every check the Bead appears, or the notice, tile or banner had already said it was off. A maker whose phone silences all three is named as a published exception. Health's presence rate and time off agree with the tester's log |

**Chaos tests**

| ID | Do | Must be true |
|---|---|---|
| JT-REL-01/S1 | Break each check of §6.1 in turn, where a test can | Health names that check and no other; it clears without a restart once fixed |
| JT-REL-01/S2 | Self-test with a silent microphone, a dead engine, and a box that drops, doubles or hides text | The right step fails with the right line |
| JT-REL-01/S3 | Change one byte of a model; delete a model | Never loaded; starter used; next dictation succeeds |
| JT-REL-05/S5 | Freeze the engine process in load and in decode | Trips within its limit; Cancel answers throughout; at most one replay |
| JT-REL-10/S2 | Crash the app process once within two minutes of a start; crash it three times in ten minutes. Then, within two minutes of a start: kill it, force-stop it, update it, crash only the engine process | Safe start at the next start after each of the first two, and after none of the others; hidden apps stay hidden; the user's set-up is unchanged and returns on request |
| JT-REL-08/S1 | Start with a changed Android build value and a reset battery setting | One silent notice at most; hand-marked steps ask again |
| JT-REL-08/S2 | Load prevention data without `proof` | Generic card only |
| JT-REL-03/S1 | 24 h idle with the Bead on, no download running | No foreground service, notification, wake lock or scheduled job; no microphone indicator |
| JT-REL-11/S1 (T12) | Test-strategy §7.2 | "Used today" matches the rig's log within 10% †; no battery figure on any screen |
| JT-QA-03/S1 | 200 † scripted dictations with known results | Counts equal the script and History; a shared file holds no seeded phrase, date or unticked app name |

## 13. Questions this adds to the spikes

| Spike | Question |
|---|---|
| S4 | What the enabled setting and the bound list say at the moment of unbind, for: Settings, shortcut, update, shutdown, and Bank mode on makers' versions; and how long the callback has |
| S4 | How long Android waits before it starts the service again after one, two and three quick crashes |
| S4 | Does Android's shortcut assignment survive a force stop, and does using it start a force-stopped app's service? |
| S4 | Which of Android's shortcut settings names Just Talk for the volume keys and which for a gesture, per version and maker |
| S4 | How often does access vanish with the process dead and no force stop? |
| S4 | Which exit reasons appear for a user's stop, a maker's stop, a memory kill, an update; how many records are kept |
| S4 | Is the Just Talk keyboard still enabled and selectable after a force stop? |
| S4 | Does Android limit an app whose service is on but whose screens nobody opens for months? What happens after "clear storage"? |
| S4 | How to detect an administrator's block; whether makers' own spaces, such as Samsung Secure Folder, report as a work profile; and what both lists say when Just Talk is installed in both profiles |
| S5 | Load and decode limits of §9 per phone; what a memory-limiter kill of the engine process looks like |
| S10 | Time from `disableSelf()` to the service leaving both lists; whether banks accept it at once; whether any bank needs the Just Talk keyboard switched off as well |

## Open questions for the brief

None at revision 4.
