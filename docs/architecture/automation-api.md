# Automation interface

**Status:** draft for review, follows brief revision 4. Nothing here has been built or tested on a device.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md) (§11.5, §11.2, §10.1, §10.6, §5 JT-SRF-12, §3, §15). Where the two disagree, the brief wins.
**Read this if you are…** building `:surface:interop`; writing an app, a button mapper or an automation task that drives Just Talk; or reviewing what another app can make Just Talk do.

This document owns the JT-AUTO namespace. Milestone M3, after spike L8 (§14); Android 10 and later. The Control grant is free; items marked **Pro** follow brief §15, and "I rely on voice input" unlocks them. Until Pro is unlocked, its tools here (hook, steps, targets, config folder) open on a sample.

**Placeholder names.** `com.example.justtalk` stands for the real namespace until the name is cleared (D0). So do `jt_` in plugin variables and the header names in §8.3. They change once, before the first public M3 build.

**Standing of claims.** **[source]** read in platform source by the research. **[vendor]** vendor documentation. **[spike]** to prove. **[not established]** not covered by the research; the proof is an AP item in §14. **†** a starting value proposed here.

**Precedent.** None of the commercial Android dictation apps reviewed was found to expose intents or webhooks; one open-source app has start, stop, cancel and toggle intents (research 07 §3.11, §5.2). That shows demand, not a design to follow.

## 1. Design rules

| ID | Rule |
|---|---|
| JT-AUTO-01 | **Closed and versioned.** The actions, events, extras and errors below are the whole interface. |
| JT-AUTO-02 | **Three grants per calling app,** each given separately by the user on the phone: Control, Read text, Change settings (§5). The entries carry no Android permission; this check is the gate. |
| JT-AUTO-03 | **It never acts inside other apps.** Automation starts and stops capture. The only thing typed anywhere is the result of a dictation somebody spoke, as changed by a hook where the user chose one (§7). |
| JT-AUTO-04 | **Never silent.** A session started by another app shows every open-microphone sign, and its pill names the app. The pill also names any app that stops, pauses or resumes a session. |
| JT-AUTO-05 | **Logged.** One Access log row per identified call, refused or not, and per grant given or withdrawn, without words. If an engine off the phone ran, the row names the host. Text that leaves by an event, hook or target is on the dictation's Receipt under "Also sent to". |
| JT-AUTO-06 | **Text goes only where the user pointed:** one app, file or server. Nothing is sent to "whoever is listening". |

Sections 4, 6, 7, 8, 9, 10 and 11 are JT-AUTO-07 to JT-AUTO-13, in that order.

**What no call can do,** whatever its grants: pass text to be typed into another app (only a hook the user chose may answer with text, §7); insert the last result; read a text box; press send or trigger "send it"; reopen a microphone the user paused; switch the Bead's accessibility service on, which Android allows no app to do **[source]** (research 11 §5); use Bank mode; lift Pause (JT-PRIV-08); change a grant or any `automation.*` setting; turn on a red switch without a tap on the phone; unlock Pro.

Bank mode is left out because an automation that reacts as a bank opens is too late for a check made at launch (research 11 §3.5, §4.2).

## 2. Ways in

| Entry | For |
|---|---|
| **Command entry** (exported receiver) | Every action of §3, addressed to Just Talk's package, with no screen |
| **Screen entry** (exported activity) | `START` and `TOGGLE` when the Bead is off. Same strings and extras; opens the capture screen. |
| **Grant screen** (exported activity) | An app asking for access with `…action.REQUEST_GRANTS` (§5.2). It does nothing without the user. |
| **Plugin** | Tasker and automation apps that load the same kind of plugin (§6) |

Automation is off as installed and switches on when the user approves the first app or hook.

Checks run in this order, and the first failure is the answer: caller identified → within limits → automation on → action, version and extras valid → grant held → Pro active, if needed.

### 2.1 Who is calling

Just Talk does not trust an Android broadcast to say who sent it. A caller is identified in one of two ways. A call with neither, or with a wrong key, gets no answer and is only counted.

| Way | How | Proves | For |
|---|---|---|---|
| **Reply identity** | The call carries `REPLY_TO`, a pending intent the caller made. The caller is the app Android recorded as its maker. | Who made the reply intent **[not established]** (AP-1) | Apps that write code for this interface |
| **Key** | In Settings › Automation the user picks an installed app, and Just Talk shows a random 128-bit key, once, to paste into it. The call carries `KEY`. | Only that the sender has the key | Button mappers and automation apps that can send an intent but not a reply intent |

- A key belongs to the app the user picked. Replies, events and text go to that app, never to whoever used the key. **A stolen key can use that app's grants, visibly; it cannot obtain a word.**
- Just Talk stores only a hash of the key. "Replace key" ends the old one at once.
- A grant is bound to package name and signing certificate. A changed certificate voids the grant and key, and the user is told.
- Where AP-1 fails, that Android version uses keys only.

## 3. Actions

Action strings start with `com.example.justtalk.action.`, extras with `com.example.justtalk.extra.`; tables show the last part.

**Common extras.** `API` (int; missing means 1). `CALL_ID` (string, up to 64 characters, echoed back). `KEY` (string) or `REPLY_TO` (pending intent). With `KEY`, replies arrive as an addressed broadcast, `com.example.justtalk.REPLY`.

Extras are strings unless a type is given. A Mode is named by id or exact name; **use the id**, which its page shows, because built-in names are translated and people rename their own.

| Action | Extras (default) | Grant | What it does |
|---|---|---|---|
| `START` | `MODE` (resolved as usual); `LANGUAGE`: tag (the Mode's); `TARGET`: `field` · `clipboard` · `notes` · `caller` (where the Mode sends it); `HANDS_FREE`: boolean (true) | Control; `caller` also needs Read text and the microphone permission (§3.1) | Starts a dictation (§3.1). |
| `STOP` | — | Control | Finishes, as Done does. |
| `CANCEL` | — | Control | Cancels, reversibly (JT-CAP-09). A session longer than a minute is paused, the phone asks for the confirming tap, and the reply is `needs_confirmation`. |
| `TOGGLE` | As `START` | Control | Starts if idle; stops if listening or paused. While Working it returns `busy` and cancels nothing. |
| `PAUSE`, `RESUME` | — | Control | Closes and reopens the microphone within the session. `RESUME` is refused as a start is (§3.1) on a locked phone, in a call, while a masked box is focused, or while another display is connected that the user has not said is their own. |
| `SET_MODE` | `MODE`; `LASTS`: `once` · `app` (`once`) | Control | As picking "This once" or "Until I leave" on the Mode chip, which then reads "Set by ‹app›". The lasting default is `SET` on `mode.default`. |
| `SET_LANGUAGE` | `LANGUAGE`, from *My languages*; `LASTS` | Control | As above. |
| `HIDE` | `MINUTES`: int, 1–1,440 (until shown again) | Control | Hides the Bead. "In this app" is not offered: only the user can choose it. |
| `SHOW` | — | Control | Ends a hide. It does not override an App Rule or the user's own "In this app"; it answers `ok` all the same, and only the phone shows the reason. |
| `TRY_LAST` | `MODE` (the dictation's); `LANGUAGE` (the dictation's); at least one of the two is required | Read text (**Pro**) | Re-runs the last dictation this app started, in another Mode or language, and returns the text. A session without an outcome (`no_words`, §4) does not count as the last one. History gains a version; nothing is inserted. |
| `CLEAN_TEXT` | `TEXT`: up to 20,000 characters †; `MODE` (`mode.default`); `LANGUAGE` | Read text (**Pro**) | Runs the text stages from clean-up onward and returns the text. Nothing is inserted or saved in History. |
| `TRANSCRIBE_FILE` | `FILE`: a content address, with read permission given in the call; `MODE` (`mode.default`); `LANGUAGE` | Read text (**Pro**) | Recognises and cleans an audio file, returns the text and saves a History item. |
| `SET` | `SETTING`: id; `VALUE`: in the type the registry declares; `SCOPE`: `global` · `mode` · `app_rule` (`global`); `SCOPE_ID`: the Mode or rule | Change settings (**Pro**) | Changes one declared setting (§3.3). |

`STOP`, `CANCEL`, `PAUSE` and a stopping `TOGGLE` act on the session in progress, whoever started it. If an app stops a session it did not start, nothing presses send: the review step waits for Insert. `RESUME` works only on a pause the same app made; otherwise it answers `needs_confirmation`, and the user resumes on the phone. The pill names any app that stopped, paused or resumed the session.

**An app that chooses the Mode gains no text by it.**

- If an app chose the Mode, a hook or app target that is the same app is skipped in dictations it did not start; in its own it needs Read text. The Receipt says so.
- `SET_MODE`, and `SET` on `mode.default`, naming a Mode with a remote engine or a webhook answer `needs_confirmation`: nothing changes until the user confirms on the phone.

`TARGET` replaces only the place the Mode names. The Mode's automation steps (§8.1) still run.

`HANDS_FREE=false` means "until I send `STOP`", for a button that is held down. There is no "Still there?" countdown and no auto-finish. Instead, 30 s † without speech (sooner than the usual long silence, 120 s †), from the start or after the last word, pauses the session with the microphone closed, even where the user has switched the long-silence pause off. So a lost `STOP` cannot leave the microphone open.

### 3.1 Starting

| State of the phone | What `START` does |
|---|---|
| Bead on, unlocked, nothing running | Starts through the running service, bound to the focused text box **[spike S3]** (path A1 while the Bead shows, otherwise A3, in [`android-integration.md`](android-integration.md) §6.2). If the phone refuses the microphone there, the capture screen opens straight away (brief §13). |
| No text box focused | Starts, with `WARNING=no_text_box`. A `field` result is *Kept*, with Insert here. |
| An App Rule or "In this app" hides the Bead here. By default a rule does so in the banking, payment and password-manager apps on our list. | Starts. Just Talk reads and types nothing there, in any text box. A `field` result is *Kept*, with Copy but no Insert here, and the phone says why. Only an app with Read text gets `WARNING=hidden_by_rule`; one with Control alone is not told. |
| A masked box is focused | `not_available_here`, for every target. The display case below gives the same code, so the reply does not say which it is: Control does not cover the kind of box. |
| The box asks keyboards not to learn, and the user has not answered for this app | Shows "Dictate here?" (brief §6.4) and replies `needs_confirmation`. The microphone stays closed. |
| Another display is connected, and nobody has said yet whether it is the user's own | Asks "Is this your own screen?" on the phone's own display (brief §6.4) and replies `needs_confirmation`. The microphone stays closed. |
| Another display is connected, and the user has said that it is not their own | `not_available_here`. The user can still start from the tile or a key. |
| **Bead off, or Android 10–12** | Sent to the screen entry, the start opens the capture screen. The command entry may not open the microphone from the background **[vendor]** (research 08 §4.1) and, we assume, cannot open a screen (AP-3). So it replies `needs_screen` and, where notifications are allowed, posts a "Tap to dictate" notification for that one request, naming the app; a tap on a notification is one of Android's exemptions **[vendor]** (same). `field` then means the clipboard and History, or History alone under "Never touch my clipboard"; `TARGET_USED` says which. |
| Locked, or screen off | `locked` |
| A phone call is in progress (JT-BEAD-02) | `in_call` |
| Paused by the user (JT-PRIV-08) | `paused` |
| A session is running or Working | `busy` |

- `ok` means the session exists. `STARTED` (§4) means audio is coming in.
- While the Bead is on, prefer the command entry. The screen entry takes focus for a moment before it hands over, so the box must be found again or the user is asked "Insert here?" **[spike S3]**.
- With `TARGET=caller` the pill reads "For ‹app›" throughout. If the text cannot be delivered, the outcome is *Kept*.
- `TARGET=caller`, `TRY_LAST` and text in events need the calling app itself to hold Android's microphone permission, checked each time; otherwise an app could listen through Just Talk without it. Without the permission the two actions answer `not_granted`, and events carry no text, with `WITHHELD=not_granted`.
- In a dictation another app started or stopped, nothing presses send: not a Mode, a rule or a spoken "send it" (brief §11.5). The Receipt says so.

### 3.2 Replies and errors

Every identified call gets a reply within 1 s †, unless §10 drops it. Actions that return text, and `START` with `TARGET=caller`, answer `accepted` first, then send a final reply with the same `CALL_ID`.

| Reply extra | When |
|---|---|
| `RESULT` (string) | Always: `ok`, `accepted` or an error code |
| `API_MIN`, `API_MAX` (int); `CALL_ID` | Always; if sent |
| `MESSAGE` (string) | With an error. English, for logs; its wording may change |
| `SESSION_ID`, `JOB_ID` (string) | Session or job actions |
| `TARGET_USED`, `WARNING` (string) | `START`, `TOGGLE` |
| `TEXT` (string) | Final replies, up to 20,000 characters † |
| `TEXT_FILE` (content address, read permission included) | Instead of `TEXT` when it is longer (AP-4) |
| `LEVEL_USED` (string), `FELL_BACK` (boolean) | Final replies: the clean-up level that ran, and whether the Guard, a time limit, a missing model or a language without that level (brief §9) lowered it |
| `GRANTED` (string list) | `REQUEST_GRANTS`: the grants the app now holds |
| `RETRY_AFTER_MS` (long) | With `rate_limited` |

| Error | Meaning |
|---|---|
| `off` | Automation is switched off, by the user or by managed configuration |
| `not_granted`, `pro_required` | The grant, or the microphone permission of §3.1, is missing; or the grant is held, but Pro is not active |
| `rate_limited`, `too_large` | §10 |
| `unknown_action`, `unsupported_version`, `bad_argument` | Refused; `MESSAGE` names the extra |
| `unknown_mode`, `language_not_ready` | No such Mode, or an ambiguous name; language not set up |
| `needs_screen`, `locked`, `in_call`, `paused`, `busy`, `not_available_here` | §3.1. `busy` also means a full job queue (§10). |
| `no_microphone` | Permission missing, or Android refused the start and no capture screen could open |
| `nothing_running`, `nothing_to_retry` | Nothing to stop, cancel, pause or resume; no earlier dictation by this app in History, not counting deleted ones, sessions without an outcome and those whose text §4 withholds, or its audio is gone and `LANGUAGE` asks for another language |
| `bead_off` | Answer to `SHOW` and `HIDE`: there is no Bead to show. They never say that a rule or "In this app" hides it here, because that would tell which kind of app is open. |
| `needs_confirmation` | Waiting for a tap on the phone; nothing has changed yet |
| `setting_not_allowed` | Unknown setting, wrong scope, or one automation may not touch |
| `file_unreadable` | Refused before any work |
| `remote_not_allowed` | The Mode needs an engine off the phone and this app may not use one (§5.1) |
| `no_words` | Final reply: nobody spoke, no words were found, or the text stages left nothing, as in `FINISHED` (§4) |
| `failed` | Final reply: recognition or a Transform Mode failed. Any audio is in History. |

A caller must treat a code it does not know as a failure.

### 3.3 Changing settings

`SET` goes through the settings registry (JT-STU-11), so range, type and scope are checked in one place. Values out of range are refused, never clamped.

- **Red switches**, among them showing the Bead where a rule hides it, wait as a notification, "‹app› asks to turn on ‹setting›", until the user confirms in Just Talk ([`modes-and-customization.md`](../product/modes-and-customization.md) §10.2, R4). Turning one off needs no confirmation. A request expires after 10 minutes †; each app has one at a time.
- **Always refused:** `automation.*`; `insert.target` set to `automation`; `privacy.lock.enabled`, `privacy.access_log.keep_days` and `privacy.backup.*`; "I rely on voice input"; anything pinned by managed configuration.
- A restore point is taken before an app's first change each day †. Settings shows "Changed by ‹app›" beside the value.
- No action reads settings.
- This interface adds three settings to the registry, none of them exported: `automation.enabled` (global, off), `automation.steps` (Mode, empty; Advanced) and `automation.config_folder.sets` (global, empty; Advanced).

## 4. Events

Event strings start with `com.example.justtalk.event.`. Each is a separate broadcast addressed to one granted app (AP-7).

| Event | Sent when | Extras with Control | Added with Read text, for dictations this app started |
|---|---|---|---|
| `STARTED` | The first audio frame arrives | `SESSION_ID`, `MODE`, `LANGUAGE`, `AT` | — |
| `INSERTED` | The insertion is verified (JT-INS-01) | `SESSION_ID`, `AT` | `TEXT`, `ORIGINAL` |
| `KEPT` | The outcome is *Kept* | `SESSION_ID`, `AT` | `TEXT`, `ORIGINAL` |
| `FAILED` | The outcome is *Problem* | `SESSION_ID`, `AT`, `CODE`: `no_microphone` · `failed` | — |
| `FINISHED` | The session ends, whatever the outcome | `SESSION_ID`, `AT`, `RECOVERED`, `OUTCOME`: `inserted` · `check_it` · `kept` · `no_words` · `cancelled` · `problem` · `delivered` | `TEXT`, `ORIGINAL`, unless `OUTCOME` is `no_words`, `cancelled` or `problem` |
| `HEALTH_CHANGED` | A Health check starts or stops working | `CHECK`: a fixed id per check in [`reliability-health.md`](reliability-health.md) §6.1; `WORKING` | — |

`AT` is an ISO 8601 time in UTC. `RECOVERED` and `WORKING` are booleans. `MODE` is the Mode's id. `ORIGINAL` is the recogniser's text before any stage (JT-TXT-02).

- Each `STARTED` is followed by exactly one `FINISHED`. If the process died between them, it comes after recovery with `RECOVERED=true`. A session that never got audio sends `FAILED` and `FINISHED` only. `no_words` stands for a session without an outcome (JT-BEAD-01): it was finished and nobody spoke, sound was heard but no words were found, or the text stages left nothing ("Nothing left to insert"). Its audio is kept for 24 hours †, unless "keep nothing" is on. A hands-free session in which nothing was heard, ended by "Still there?", finishes as `cancelled`; so does one dropped because the user opened More before saying anything, of which nothing is kept. One left paused for ten minutes finishes as `kept` (JT-BEAD-02).
- *Check it* has no event of its own: read `OUTCOME`, and never treat it as success.
- `delivered` means the result went somewhere other than a text box by design: the clipboard, Notes, the caller or an output target. It is not a failure. People see "Copied", "Saved to Notes" or "Sent to ‹name›", the name of the app, file or address (brief §3).
- Text inserted later, from *Kept* or, after `no_words` or `problem`, through Try again or Use original, produces an `INSERTED` with the old `SESSION_ID`.
- **Whose dictations.** By default an app hears only about those it started. "Tell it about every dictation, without the words" is a tick inside Control, off by default, because timing alone says something about a person.
- **Text covers only dictations the app started** (brief §11.5). To pass on every dictation of a kind, give a Mode an output target (§8).
- No event names the app being typed into; the consent screen promises text and nothing else.
- **Withheld text.** Text stays inside Just Talk when it was dictated in a text box that asks keyboards not to learn from it, or in an app kept out of History, as banking, payment and password-manager apps are by default. An event then leaves it out, with `WITHHELD=private_box`; a result for the caller ends *Kept*; hooks (§7) and targets (§8.2) get nothing. The general "keep nothing" setting withholds nothing.
- Events are not queued. One the app cannot receive is lost; History is the record.

## 5. Grants

### 5.1 The three grants

| Grant | Tier | Allows | Does not allow |
|---|---|---|---|
| **Control** | Free | The rows marked Control in §3; events without text | Any text or word count; the app or kind of box typed into |
| **Read text** | Pro | The rows marked Read text; `TARGET=caller`; text in events for its own dictations. For the text of dictations the app must also hold Android's microphone permission itself (§3.1) | Other dictations; History; anything on the screen |
| **Change settings** | Pro | `SET` | Red switches without a tap; the refused list of §3.3 |

No grant implies another. If Pro ends, the two Pro grants answer `pro_required`; they are kept and resume if Pro returns.

**Engines off the phone.** Remote engines need every level to allow them (JT-MODE-07). For `CLEAN_TEXT`, `TRANSCRIBE_FILE` and `TRY_LAST` the calling app is one of those levels: "May use engines that send text off this phone" is a switch under Read text, off by default. While it is off, a Rewrite Mode without an on-device model falls back to Tidy with `FELL_BACK=true`, and a Mode that cannot fall back returns `remote_not_allowed`. `TRY_LAST` treats a recovered dictation the same way, whatever the switch says, until the user taps it (JT-CAP-03). `START` follows the Mode: the user is there and sees the sending pip.

**Managed configuration.** The key *automation off* (brief §10.6) switches off everything in this document except the share sheet: calls, events, hooks, the other output targets and the config folder. A Mode with no other place for its result then ends *Kept*. Under the key *Notes off*, a dictation meant for Notes, by its Mode or by `TARGET=notes`, ends *Kept*.

### 5.2 The consent screen

Only the app's own screen or the user can open it (brief §11.5, JT-PRIV-04/6): the app with `REQUEST_GRANTS` or the plugin's set-up, the user from Settings › Automation › Add an app. A call never opens it. `REQUEST_GRANTS` carries `REPLY_TO` and `GRANTS`, a string list of `control`, `read_text`, `change_settings`. *Not now* answers `not_granted`. If the app cannot be identified, the screen says so and points to Add an app.

1. The app's icon, name and package name, read from Android and not from the caller, and how it is identified: "Verified by Android" or "By a key you paste".
2. Three switches, **all off**, each with its sentence from [`copy.md`](../ux/copy.md) (disclosure DISC-13). A grant the app asked for is marked "asked for", never switched on in advance. Without Pro, the switches for Read text and Change settings open the Pro page and stay off.
3. Under Control, the tick of §4. Under Read text, the remote-engine switch and "What ‹app› does with your words is up to ‹app›".
4. **Allow** (disabled until a switch is on) and **Not now**, of equal weight.
5. With a key: the key, Copy, and where to paste it.

The screen ignores touches while covered ([`data-privacy-security.md`](data-privacy-security.md) §13.2, TH10). After two *Not now* answers an app cannot open it again; the user can still add the app from Settings.

### 5.3 Changing your mind

Settings › Automation lists each app with its grants, last use, calls this week and a link to its Access log rows, and each hook and target app with the Modes that use it. Every grant is its own switch, and "Remove" deletes grants, key, hooks and targets for that app. One master switch turns off calls, events and hooks; output targets and the config folder have their own switches. A change applies to the next call and stops running jobs. A dictation in progress goes on, but its text no longer goes to the app.

Grants, keys and addresses are never exported, mirrored or backed up. A new phone starts with none.

## 6. The plugin

The plugin's wire format, time limits, way of returning variables and the licence of any helper library are **[not established]** (AP-5). What the user sees is fixed here.

| Part | Entries |
|---|---|
| **Actions** | One for each action of §3, in plain words ("Start dictating", "Clean this text"). The set-up screen is Just Talk's own: Modes, languages and settings are picked from lists. |
| **Events** | The six of §4. Filters: Mode, outcome, "only dictations I started". |
| **Hook** | Event "Text to transform" and action "Return the text" (§7). They reach only the task the user chose as the hook. |

| Variable | Set by | Needs |
|---|---|---|
| `%jt_result`, `%jt_message` | Every action | Any grant |
| `%jt_session`, `%jt_mode`, `%jt_language`, `%jt_outcome`, `%jt_at` | Events; `START` | Control |
| `%jt_check`, `%jt_working` | Health event | Control |
| `%jt_text`, `%jt_original` | Events and actions that carry them | Read text |
| `%jt_hook_id`, `%jt_hook_text` | "Text to transform" | Being the chosen hook |

The first plugin entry a user adds shows the consent screen for the automation app. Just Talk then writes the key into the saved configuration itself. If the app that opened the set-up screen cannot be identified, the user picks it from the list of installed apps. "Wait for the result" is a tick on actions that return text, on by default.

## 7. The transform hook (Advanced, Pro)

A Mode may send its text to one chosen task or app and use what comes back. The hook runs after the Guard and before the Joiner, so it sees the text Just Talk would have inserted, without spacing that depends on the box.

```mermaid
sequenceDiagram
  participant T as Text stages
  participant H as Hook runner
  participant A as Chosen app
  participant I as Inserter
  T->>H: Text after the Guard, saved to the journal
  H->>A: TRANSFORM (HOOK_ID, TEXT, DEADLINE_MS)
  alt Valid reply in time
    A-->>H: TRANSFORMED (HOOK_ID, TEXT)
    H->>I: Returned text
  else Timeout or bad reply
    H->>I: Text as it was
  end
```

| | Contract |
|---|---|
| Request | `com.example.justtalk.hook.TRANSFORM`, addressed to the chosen app: `API`, `HOOK_ID` (random, single use), `TEXT`, `MODE`, `LANGUAGE`, `DEADLINE_MS` (long). Not the original, and not the app being typed into. |
| Reply | `com.example.justtalk.hook.TRANSFORMED` to the command entry: `HOOK_ID`, `TEXT`. The unguessable id, sent to one app only, ties the reply to the request, so no key or reply intent is needed. |
| Timeout | `automation.hook.timeout_ms`: 1,000–10,000 ms, default 3,000 ms † |
| Size | Request: up to 20,000 characters †. Reply: up to four times the request, at least 500 and at most 20,000 characters †. |
| Consent | Per Mode, by hand on this phone: "Every dictation in ‹Mode›, except from apps kept out of History, will go to ‹app›, which can change it before it is inserted. Just Talk does not check what comes back.", and a confirming tap. This is **not** the Read text grant, which covers only dictations the app started. It gives the app no other access. |

| What happens | Text used | Receipt line |
|---|---|---|
| Valid reply | Returned text | "Changed by ‹app› before inserting." The diff shows the change, and Original still works. |
| Same text returned | Unchanged | "Sent to ‹app›. Nothing changed." |
| No answer in time | As it was | "Your automation did not answer in {seconds} s. The text was used as it was." |
| Empty, too long, or not text | As it was | "‹App›'s answer could not be used. The text was used as it was." |
| App missing, hook removed, automation off, Pro not active, request too long, text withheld (§4), or the app chose the Mode itself (§3) | As it was | "‹App› was not asked: ‹reason›.", for example "this app is kept out of History" or "it chose this Mode itself" |

- A late reply is dropped and logged. The hook is asked once per run; Try another Mode is a new run. Working shows as usual, and Cancel responds at once.
- **Returned text is data.** It cannot fire "send it" or any spoken command. In key-driven screens its line breaks are held back unless an App Rule allows them there (JT-INS-10). If the hook changed the text, nothing presses send (brief §11.5).
- The Guard does not check the answer (brief §11.5): the user chose this app to change the words.
- **Never sent to a hook:** text withheld by §4, and sessions recovered after a kill.
- While a hook waits, text jobs from the same app return `busy`, so a hook cannot call itself.

## 8. Automation steps and output targets

The share sheet as a Mode's destination is free. Steps, and sending the result by itself to a named app, file or address, are **Pro** (brief §15).

### 8.1 Steps

A Mode has one main destination, `insert.target`. It may also have up to **three automation steps** (brief §11.1), in order: at most one hook, always first, then deliveries on top of the main destination.

| `insert.target` | Result |
|---|---|
| `field`, `clipboard`, `notes` | Goes there first. Deliveries run once that outcome is known. |
| `automation` | The deliveries are the only place. The Mode cannot be saved without one. |
| `share` | Opens the share sheet. Never a step, because it opens a screen. |

- Deliveries run once, in order, never after *Cancelled* or *Problem*. One failing does not stop the next.
- Where deliveries are the only place: one success is `delivered`; an unanswered webhook with no other success is *Check it*; none, text withheld (§4), or Pro no longer active, is *Kept*, with Insert here, Copy and Retry.
- **Undo does not reach a file, an app or a server.** The Receipt lists each target and its outcome.
- Try another Mode, recovery and import never deliver by themselves. History offers "Send again" per target.

### 8.2 The four targets

| Target | Set up by | Delivers | Counts as delivered when |
|---|---|---|---|
| **Share** (free) | Choosing it in the Mode | Text to Android's share sheet, from Just Talk's own window. The user picks the app each time. | The user picks an app, which Android reports **[vendor]** ([sharing guide](https://developer.android.com/training/sharing/send)). A sheet closed without a choice ends *Kept*. |
| **Intent** | Picking an installed app and, optionally, an action string | `com.example.justtalk.output.RESULT` (or the chosen action), addressed to that app: `DELIVERY_ID`, `TEXT`, `MODE`, `LANGUAGE`, `AT` | It was handed to Android. Nobody knows whether the app acted, so the Receipt says "Handed to ‹app›". |
| **Append to file** | Picking a file or folder with Android's picker | One entry at the end of the file | The write returned without an error |
| **Webhook** | Typing an https address | One POST (§8.3) | The answer is 2xx |

**Rules for all four**

- Set up only by hand, on this phone, in Just Talk. An address never travels in a pack, mirror, backup or `SET` call. An imported Mode that wanted one arrives set to `field` with the target off (modes document §14.4).
- Except for Share, setting one up shows "Every dictation in ‹Mode› will go to ‹place›, except from apps kept out of History" and needs a confirming tap. That tap is the consent, so an intent target needs no grant; the app is still listed in Settings › Automation.
- The original and the app typed into are sent only if ticked for that target. Audio is never sent.
- Text withheld by §4 is not delivered. The general "keep nothing" does not stop a target, and the set-up screen says so.

**Append to file.** The place is one file, or a folder and a name pattern (default `{date}-{mode}.md`). The format is *text*, with a template of up to 500 characters † (default `{time}  {text}`), or *JSON lines*, one object per dictation with `id`, `at`, `mode`, `language` and `text`. Placeholders: `{date}`, `{time}`, `{mode}`, `{language}`, `{text}`; `{text}` is refused in names, and unsafe characters there become `-`. Files are UTF-8 with a line break after each entry. If the place cannot append, it writes one new file per dictation. Lasting access and append support are **[not established]** (AP-6). If access is lost, the delivery fails and Health says so.

The set-up screen says: "Files here are not encrypted, and Just Talk's retention settings do not delete them. If this folder is synced, your words leave this phone with it."

### 8.3 Webhook

| | Rule |
|---|---|
| Address | https only, local servers included. A redirect or an invalid certificate is a failure; there is no bypass. |
| Availability | Absent from the offline edition. Blocked by "offline only", by the managed keys *on-device only* and *automation off*, and in apps whose App Rule keeps engines on the phone. |
| Request | POST, `application/json`, up to 256 KB †, through `:core:net`, so it counts in what Just Talk has sent off the phone ([`data-privacy-security.md`](data-privacy-security.md) §5) |
| Secrets | An optional authorisation header, and a signing secret Just Talk makes. Both are stored as provider keys are (JT-ENG-06). |
| Signature | `X-JustTalk-Signature`: HMAC-SHA-256 over `X-JustTalk-Timestamp`, a full stop and the body |
| Time limit | 3 s to connect, 10 s for an answer † |
| Retry | Once, only if no connection was made. **Never once the request may have been sent**: the Receipt says "No answer from ‹host›", and "Send again" reuses `delivery_id` so the server can spot a repeat. |
| Answer | Only the status is read. The body is discarded and never becomes text. |
| Set-up | Shows the exact JSON and sends one test with made-up text before the target can be switched on |

```json
{
  "api": 1,
  "delivery_id": "d_7c1f0a52",
  "at": "2027-03-02T09:14:05Z",
  "mode": "Note",
  "language": "en-GB",
  "text": "Order more printer paper before Friday."
}
```

In files and webhooks `mode` is the Mode's name. The sending pip shows in any Mode with a webhook, even when every engine is on the phone.

## 9. The config folder (Advanced, Pro)

Settings as files in a folder the user picks. **The database is the source of truth:** the mirror is written automatically and read back only when the user says so.

### 9.1 Layout

```
‹picked folder›/
  mirror.json         who wrote this, when, and each file's id, kind, version and sha256
  settings.json       global values (kind "settings")
  modes/              for example meeting-follow-up--m_7f3k2p9d.json
  rules/  skins/  bindings/  templates/
  words/  snippets/   only if ticked at set-up: they can hold people's names
```

One file per item, in the item format of the sharing contract (modes document §14.1): UTF-8 JSON with a fixed indent and key order, so that a diff shows only real changes. The id in the file decides what it is; the file name is for people. Built-in Modes are not written.

**Never written:** everything the sharing contract never exports, including settings marked *no export* (modes document §14.4), plus automation grants, keys and addresses, and Pro state. The other red switches are written under `"red"` for information and ignored when read.

### 9.2 Writing

Items are written 2 s † after the last change and at most every 10 s †, through a temporary file swapped into place where the folder allows it (AP-6). The database remembers the hash it last wrote for each file. Changes missed because the process died are written at the next start.

### 9.3 Reading back, and conflicts

Hashes are compared when Settings › Automation › Config folder is opened and when the user taps **Check for changes**. Accepted changes go through the ordinary import: validation, review sheet, wants unticked, restore point (JT-STU-09, JT-STU-10).

| In the folder | In the database | What happens |
|---|---|---|
| Unchanged | Changed | The file is written |
| Changed | Unchanged | Offered on the review sheet. If declined, "Write mine over it" is one tap. |
| Changed | Changed | A clash: keep mine · take theirs · keep both. The file is left alone until answered. |
| File deleted | Any | Not a deletion. The item stays, and its file returns at the next change or on "Write everything again". |
| New file | — | Offered as a new item. If its id is already in use, as in a sync app's conflict copy, it is a clash. |
| Invalid, or a newer `schema` | Any | Refused with file, line and rule. The database keeps its value and the file is left as it is. |
| Folder missing or access lost | Any | The mirror stops and Health says so. No setting changes. |
| `mirror.json` from another phone | Any | The mirror stops: "Another phone writes to this folder." Pick another folder, or take this one over. |

## 10. Limits and abuse

| Limit, per calling app | Value † |
|---|---|
| Calls | 30 a minute, and 10 in any 10 s. `STOP`, `CANCEL`, `PAUSE` and a `TOGGLE` that stops are exempt: closing the microphone always works. |
| Starts (`START`, `TOGGLE`); `SET` | 12 a minute; 10 a minute |
| Text and file jobs | 1 running, 5 waiting, then `busy`; they wait while anyone is dictating |
| Text in one call | 20,000 characters |
| File length | No fixed cap; refused if it would cross the low-storage limit (JT-CAP-04) |
| Refused calls | After 10 a day from an app with no grants, dropped without a reply. Repeats within a minute share one log row with a count. |

| Abuse | Defence |
|---|---|
| An app opens the microphone to listen in | Audio is never returned, but text is, so the caller needs its own microphone permission (§3.1). JT-AUTO-04 applies, and a locked phone refuses. |
| It keeps opening it | After three starts in a row in which nothing is said, the app is blocked for 10 minutes † and the user is asked: "‹App› keeps opening the microphone." Block · Allow. Allow ends the block. |
| It plays speech aloud after `START` | It would be recorded like any sound nearby. The microphone signs and the app's name show, and the Receipt names it. This risk remains. |
| It polls to learn which app or box is open | `SHOW` and `HIDE` answer the same everywhere, and `START` gives one code for a masked box and for another display (§3.1) |
| It uses another app's key, or a reply intent it got from that app | It can use that app's Control and `SET`, and shows in the log. Red switches still ask, and text goes only to the owner (§2.1). This risk remains. |
| It uses a reply intent to borrow Just Talk's right to open screens over other apps, which comes with the accessibility binding **[source]** (research 08 §4.2) | Replies are sent without lending that right (AP-1). Just Talk never launches a screen a caller supplied. |
| It passes a file it cannot read itself, or one of Just Talk's own | File paths and Just Talk's own addresses are refused; the caller's permission is checked (AP-8) |
| It puts instructions in `CLEAN_TEXT` | The text is content, never a request (JT-TXT-03); the Mode's guard profile runs |
| It cancels, finishes or pauses the user's dictations | Cancel is reversible and long sessions ask first; a finished one is never sent; the pill or strip names the app |
| An approved app passes text on | Cannot be prevented; the consent screen says so |

**Google Play.** The accessibility policy, seen as an excerpt, rules out apps that "autonomously initiate, plan, and execute actions or decisions" (**[vendor]**, research 08 §6.1). The answer is JT-AUTO-03. Spike S1 checks this interface by name.

## 11. Versions

- One whole number, `API`, now 1. A call outside `API_MIN`–`API_MAX` gets `unsupported_version`.
- **Within a version** nothing is removed, renamed or given a new meaning, no default changes and no limit goes down. A change to a limit is shown in the app and the changelog at least 30 days before (brief §2). Optional extras, actions, events and error codes may be added, so callers ignore what they do not know.
- **Anything else needs a new version.** The old one keeps working for at least 12 months † and at least two releases.
- **Deprecation.** A deprecated action still works, adds `WARNING=deprecated`, names its replacement in the changelog and marks the app in Settings.
- **One exception:** a security hole may be closed at once, with a changelog entry that says what stopped working.
- Hook, output and webhook formats carry the same number. The published reference and the code are built from one definition.

## 12. Worked examples

### 12.1 A hardware-button app starts a dictation in a Mode

Needs Control (free) and the Bead on.

1. Settings › Automation › Add an app › the button app. Switch on **Control**. Copy the key.
2. In the button app, send a broadcast to package `com.example.justtalk` on key down and another on key up:

```
key down   action   com.example.justtalk.action.START
           extras   com.example.justtalk.extra.KEY         = ‹key›
                    com.example.justtalk.extra.MODE        = "builtin.message"
                    com.example.justtalk.extra.HANDS_FREE  = false
key up     action   com.example.justtalk.action.STOP
           extras   com.example.justtalk.extra.KEY         = ‹key›
```

3. Hold the button in a chat, speak, let go. The pill names the button app, which receives no text.

A button that cannot report its release sends `TOGGLE` on key down, without `HANDS_FREE`.

### 12.2 Every note goes to a file

Needs Pro and no other app.

1. Modes › Note › Duplicate to edit. Name it "Note to file".
2. Result goes to: **Notes**. Add a step, **Append to file**: folder `Journal`, name `{date}.md`, template `- {time} {text}`. Confirm.
3. Dictate "Order more printer paper before Friday". The note is saved, then `Journal/2027-03-02.md` gains:

```
- 09:14 Order more printer paper before Friday.
```

### 12.3 Another app has a piece of text cleaned

Needs Read text (Pro). The app opens `REQUEST_GRANTS` once with `GRANTS = [read_text]` and the user allows it. Extra names are shortened here.

```
request    action   com.example.justtalk.action.CLEAN_TEXT
           extras   API = 1, CALL_ID = "42", REPLY_TO = ‹pending intent›
                    TEXT = "so um we need need three chairs", MODE = "builtin.everyday"
reply 1    RESULT = accepted, CALL_ID = "42", JOB_ID = "j_19c4"
reply 2    RESULT = ok, CALL_ID = "42", JOB_ID = "j_19c4",
           LEVEL_USED = tidy, FELL_BACK = false, TEXT = "So we need three chairs."
```

## 13. Acceptance criteria

| # | Check |
|---|---|
| JT-SRF-12/A1 | Bead on: `START` begins a session bound to the focused box. Bead off: the screen entry opens the capture screen; the command entry replies `needs_screen` and shows "Tap to dictate". |
| JT-SRF-12/A2 | With `HANDS_FREE=false`, no speech and no `STOP`, the microphone is closed within 31 s, with the long-silence pause on or off. |
| JT-SRF-12/A3 | Each row of §3.1 has a scripted test that gets the reply named there. |
| JT-AUTO-01/A1 | A fuzz test of unknown actions, wrong types and oversized text gives the named error every time, and never a crash or a session. |
| JT-AUTO-02/A1 | For each action and each of the eight combinations of grants, only what §3 and §5.1 allow succeeds. |
| JT-AUTO-02/A2 | In 1,000 mixed sessions, a caller with Control alone receives no dictated word, word count, app name or kind of box. A script that polls `SHOW` and `HIDE` over a bank, a game and an ordinary app gets identical replies. |
| JT-AUTO-02/A3 | A second app using a stolen key receives nothing; the reply reaches the key's owner. An app re-signed with another certificate has no grants. |
| JT-AUTO-02/A4 | An app with Control and Read text, but without Android's microphone permission, gets `not_granted` for `TARGET=caller` and `TRY_LAST`, and no text in any event. |
| JT-AUTO-03/A1 | With all three grants, in its own sessions and in those the user started, no sequence of calls passes text to be typed into another app, presses send, reopens a microphone the user paused, switches on an output target, or turns on a red switch without a tap. |
| JT-AUTO-04/A1 | Every session an app starts shows the listening look from the moment the microphone opens, and names the app. So does the pill when an app stops, pauses or resumes the user's own session. |
| JT-AUTO-05/A1 | Identified calls equal logged calls, counting grouped refusals. No row holds dictated words. |
| JT-AUTO-06/A1 | An app with no grant that listens for every string here receives nothing. |
| JT-AUTO-06/A2 | A dictation with the Just Talk keyboard in a password manager on our list, in a Mode with a hook, a webhook and a file, reaches none of them, and no event carries its text. If they were its only places, it ends *Kept*. |
| JT-AUTO-07/A1 | With the process killed at a random moment in 100 sessions, each `STARTED` has exactly one `FINISHED` after recovery. |
| JT-AUTO-07/A2 | A finished session in which nobody spoke, one with sound but no words, and one of which the text stages leave nothing each send `FINISHED` with `no_words`, and no `INSERTED`, `KEPT` or `FAILED`. One in which nothing was heard, ended by "Still there?", sends `cancelled`. |
| JT-AUTO-08/A1 | The plugin offers every action of §3 and every event of §4, built from the same definition. |
| JT-AUTO-09/A1 | With a hook that never answers, text is inserted, unchanged, within the timeout plus the normal insertion time, with the Receipt line. |
| JT-AUTO-09/A2 | A hook that returns "send it" never sends. One that returns a line break in a terminal with no rule allowing it runs nothing. |
| JT-AUTO-09/A3 | An app chosen only as a hook gets `not_granted` for every action of §3. One that also holds Control and picks its own Mode with `SET_MODE` receives nothing from the user's next dictation. |
| JT-AUTO-10/A1 | A webhook that takes the request and never answers receives one request, not two. |
| JT-AUTO-10/A2 | http, redirects and invalid certificates are refused. The offline edition contains no webhook code. |
| JT-AUTO-10/A3 | Importing a crafted Mode with an address, a hook and steps causes no delivery and no network request. |
| JT-AUTO-11/A1 | Each row of §9.3 has a scripted test; none changes a setting without the review sheet. |
| JT-AUTO-11/A2 | A search of the mirror for keys, addresses, grants and History text finds nothing. |
| JT-AUTO-12/A1 | A caller that starts and abandons sessions is blocked after the third; its `STOP` still works. |
| JT-AUTO-13/A1 | A change that removes, renames or narrows anything in the current version fails the build. |

## 14. To prove before building

The research has one table row on automation (research 08 §5). These questions are spike **L8** in [`roadmap.md`](../product/roadmap.md).

| # | Question | If it fails |
|---|---|---|
| AP-1 | On Android 10–17, does the platform reliably say which app made a pending intent, or sent a broadcast? Can Just Talk add extras to a caller's pending intent and send it without lending the right to open screens? | Keys only |
| AP-2 | On each maker's phones, do broadcasts from a background app arrive promptly and in order (a `STOP` right behind its `START`), and can they start the microphone through the running service? What happens after a force stop? | The screen entry on those phones |
| AP-3 | From which callers does the screen entry open while another app is in front? Would a pending intent made by Just Talk help, since Android exempts one sent from a visible app **[vendor]** (research 08 §4.1)? | With the Bead off, the "Tap to dictate" notification is the only way |
| AP-4 | How much text fits in one intent? | A lower limit, set before publishing |
| AP-5 | The plugin's wire format, waiting time, variables and library licence; which automation apps load it; can its set-up screen identify the app that opened it? | Intents and keys only, until solved |
| AP-6 | Do picked files and folders stay accessible after a reboot, and support append and swap, on the phone and in cloud folders? | One file per dictation; whole-file writes in the mirror |
| AP-7 | Do automation apps receive broadcasts addressed to them while in the background? | Events through the plugin only |
| AP-8 | Can Just Talk check that the caller itself could read a file it passes? | Files only through the share target |

## 15. Open questions for the brief

None at revision 4.
