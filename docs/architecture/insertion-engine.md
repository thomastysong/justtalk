# Insertion engine

**Status:** follows design brief revision 4; not built and not tested on a phone.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4 (§6.2, §7.4, §7.5, §9). Where the two disagree, the brief wins.
**Read this if you are…** building the inserter, the Joiner or Undo; drawing the Done, *Check it* or *Kept* looks; writing the compatibility pack or the insertion tests; or answering "why did my text not land?".

The engine takes finished text and a bound text box, writes the text once, and reports what the app itself showed. Rung 1, with every rule that applies to it, and the keyboard's Undo ship in M1a; the rest of the ladder, the Bead's Undo, Original and restoring a removed word in M1b; live typing, the full Fix card, Try another Mode and Edit by voice in M2.

**Standing of claims.** Nothing here was tested on a device.

| Mark | Meaning |
|---|---|
| **[source]** | Verified at source: the research read the platform or framework code. |
| **[vendor]** | Vendor documentation, mostly read as excerpts. |
| **[reported]** | Seen by other projects. For Just Talk it is still to prove in a spike. |
| **[spike]** | To prove in a spike. |
| **[design]** | A value chosen here, to be tuned with spike data. Every number in this document that cites no research is one, marked or not. |

Sub-items are written `JT-INS-09/1`. Strings belong to [`../ux/copy.md`](../ux/copy.md), looks to `../ux/bead-spec.md`.

---

## 1. Invariants

No setting, profile, pack or import can weaken these.

| ID | Invariant | How a test checks it |
|---|---|---|
| JT-INS-01/1 | **Never lose.** The final text is in the journal before the first write. | Kill the process at every step: the text comes back. |
| JT-INS-01/2 | **Never claim more than was seen.** *Inserted* needs a proof from §4.1. | The fixture (§13.1) shows the text only to the connection that wrote it: *Check it*. |
| JT-INS-02/1 | **Never guess the text box.** No search of the window for "something editable"; no focus moved to a box the user is not in. | Address bar and page box in one window: text goes only to the bound one. |
| JT-INS-03/1 | **Never overwrite.** Text goes in at the caret or replaces the selection, nothing else. | Every character outside the caret or selection is unchanged. |
| JT-INS-05/1 | **Never use the clipboard silently.** Every use by the ladder is announced and on the Receipt. | Clipboard log against announcements: one to one. |
| JT-INS-09/1 | **Never twice.** After any write, the same text is written again automatically only on proof that the first write did not arrive (§4.3). | The fixture accepts text and hides every signal: exactly one copy, *Check it*. |
| JT-INS-09/2 | **A write is logged before it is sent.** After a crash, a logged attempt with no verdict becomes *Check it* and is never re-sent. | Kill between log and verdict: no write after restart. |

A tap on **Insert again**, **Insert here**, **Insert last** or **Retry** authorises one more insertion, under the same limits. §4.4 says how **Insert again** goes on.

## 2. Parts

| Part | Job |
|---|---|
| `SessionTracker` | Follows the editing session through `onStartInput`, `onFinishInput` and `onUpdateSelection`. A *generation* counter goes up at every start and finish. |
| `FieldBinding` | What the dictation is tied to, and whether it still holds (§5). |
| `Joiner` | Spacing, capitals, line breaks (§7). |
| `Ladder` | Picks a rung, writes once, stops or moves down (§3). |
| `WitnessLog` | Text-changed events since the last write: time, window, count of added characters. Nothing else (JT-PRIV-10), and nothing at all unless an insertion awaits its verdict. |
| `Judge` | Turns evidence into a verdict (§4). |
| `ProfileStore` | Default, pack, learned and user entries (§6). |
| `UndoRecord` | The last *Inserted* span (§8). |

**Threads** are set in [`overview.md`](overview.md) §5.1: one for writes, one for reads. Handlers on the main looper only store values, because a busy looper makes writes to a dead connection likelier (research 14 §2.3). A read through the connection can block for 2 s **[source]** (research 14 §2.2), so every read has a time limit, and none starts while another is stuck.

**Service configuration** is in [`android-integration.md`](android-integration.md) §3.1. This engine depends on four parts of it: `flagInputMethodEditor`; text-changed events subscribed at all times, because Chromium emits only event types that some enabled service asked for **[source]** (research 14 §2.4); `notificationTimeout` 0, so that those events are not delayed; and no focusable overlay window, because one ended a web view's editing session **[reported]** (research 14 §3.4). During Pause (JT-PRIV-08) nothing is written and every event is dropped unread. The input channel is closed too, which Android allows without reconnecting the service **[source]** (Android 13, 16 and a 17-based tree); any call that still arrives is dropped unread.

## 3. The ladder

```mermaid
flowchart TD
    A["Text ready and in the journal"] --> B{"Masked box, locked phone, no text box,<br/>or, on the Bead path, an App Rule<br/>that hides the Bead here?"}
    B -- yes --> K["Kept, with its cause"]
    B -- no --> C{"Same text box as at the start?"}
    C -- "no, or cannot tell" --> Q["Insert here?"]
    Q -- "Insert here: bind to this box" --> B
    Q -- "Copy, or closed" --> K
    C -- yes --> D{"Is any rung<br/>allowed here?"}
    D -- no --> K
    D -- yes --> R["Next allowed rung:<br/>log the attempt, write once"]
    R -- "nothing was sent" --> N{"Another rung allowed,<br/>with time left?"}
    R -- sent --> W["Wait for proof, at most 1 s"]
    W -- "proof (§4.1)" --> I["Inserted. Undo"]
    W -- "proven unchanged" --> N
    W -- "neither" --> CI["Check it.<br/>Insert again (§4.4), Copy"]
    N -- yes --> R
    N -- no --> K
    K -. "Insert here, or Retry" .-> B
```

"Nothing was sent" means no connection, an action the app refused, or a failed precondition. That a refused node action is reported back to Just Talk is **[spike]**; where it is not, the action counts as sent. Once something was sent, only §4.3, or a tap on **Insert again** (§4.4), opens the next rung. Very long text goes through in parts (§7.2), each with its own verdict. The optional *Ready to insert* step (brief §6.5) runs before this diagram starts. It waits for **Insert**; only where press send is in force may it insert by itself, after a visible countdown, and never in the Accessible set-up or while an assistive service runs.

### 3.1 Rung 1: Just Talk keyboard

- **Mechanism.** The keyboard's own input connection. Live text is true composing text; the final commit replaces it.
- **Android.** 10+.
- **Needs.** The Just Talk keyboard selected and an open editing session.
- **Seen by.** E4 with a matching E3 (§4.1): the editor reports the caret where the new text should end, and a read finds the text there. This needs no accessibility service. If the service is on, E1 and E2 count too.
- **Fails when.** An app reconnects its text input twice within milliseconds. On one Android 17 phone a keyboard's text then landed one time in five **[reported]** (research 14 §3.1). The 60 ms rule in §3.2 applies here too.
- **Skipped when.** Another keyboard is selected. Rungs 2–4 never run behind rung 1; a refusal ends in *Kept*.
- **Hand-back.** 3 s after *Inserted*, longer if the system accessibility timeout says so, with Undo showing until then. After *Check it* or *Kept* the keyboard stays until the user acts, so that Insert again and the card's buttons work. "Stay" keeps it open whatever the outcome; it is on in the Accessible set-up and while an assistive service runs. Once it has handed back, the text is in History, and neither Undo nor Insert again is offered (brief §5).

### 3.2 Rung 2: commit through the accessibility connection

- **Mechanism.** `commitText(text, 1, null)` on `getInputMethod().getCurrentInputConnection()`. It writes at the caret, replaces the selection and uses no clipboard. A word the user's keyboard is still composing is finished first, so the dictation lands after it **[source]** (research 14 §2.1).
- **Android.** 13+ **[source]**.
- **Needs.** The binding holds and the connection is not null. "Input started" proves nothing: it can be true with a null connection **[source]** (research 14 §2.2).
- **Seen by.** §4. The call is one-way and returns nothing **[source]**.
- **Fails when.** The session id changed in flight, the connection was deactivated, the user's keyboard has no session yet, or the editor ignores the call; all silent **[source]** (research 14 §2.2). Or the connection is live but the app has replaced its text box, the "works for the first message only" failure **[reported]** (research 14 §3.1). Fetching the connection again does not cure that; step 4 below and a lesson in §6.2 are the answer.
- **Skipped when.** There is no connection, or the profile marks the rung as not working here.

Procedure, in this order:

1. Check for Cancel and check the binding (§5).
2. If the last `onStartInput` was under 60 ms ago, wait until 60 ms pass without another.
3. Get the connection. If it is null, wait up to 250 ms for a session. Still null: nothing was sent.
4. Refresh the bound node (a *Placement* read; any text is dropped unread). If it does not report focus, send `ACTION_FOCUS` to that node only and wait 40 ms. Compose boxes refused node writes without this **[reported]** (research 14 §3.1). Leave a box that already has focus alone: Android ignores the action there **[source]**.
5. Read the text around the caret (§7.1), for at most 150 ms. This is the **baseline**. With no answer, go on without one; then only E1 can prove arrival, and there is no second write.
6. Apply the Joiner, line-break rule and control-character filter (§7).
7. Log the attempt to the journal and flush.
8. **Get the connection again.** If the generation is still the one from step 3 and nobody has cancelled, commit. If not, void the attempt and return to step 1.

All of this, repeats included, may take 750 ms. After that, nothing was sent.

With a live session but no editable node (a canvas editor), commit only if the session's package owns the focused window and an on-screen or hardware keyboard is in use (research 14 §5). No other rung follows.

### 3.3 Rung 3: paste

- **Mechanism.** A sensitive clip, then `ACTION_PASTE` on the bound node. §11 covers the clipboard.
- **Android.** The action is API 18 (research 08 §2.2); the rung exists only with the Bead, so 13+.
- **Needs.** Rung 2 sent nothing, is known not to work here (§6.2) or is proven not to have arrived; a tap on **Insert again** stands in for that proof (§4.4). Also a bound, focused node; `insert.clipboard_rung` allowed at every level (JT-MODE-07).
- **Seen by.** §4.
- **Fails when.** The app refuses paste, reads the clip late, or exposes no node.
- **Skipped when.** "Never touch my clipboard" is on (JT-INS-05), a Mode or rule denies it, or the editor is a canvas or key-driven.

### 3.4 Rung 4: set-text into an empty box

- **Mechanism.** `ACTION_SET_TEXT`. It replaces the **whole** value **[vendor]** (research 08 §2.2), so it is never used to splice.
- **Android.** The action is API 21; as rung 3, 13+.
- **Needs.** The same of rungs 2 and 3 as rung 3 needs of rung 2, and the box is **proven empty**: the node's text is empty or the node says it is showing its hint (how reliably apps say so is **[spike]**), and any connection read is empty too. Text that merely *equals* the hint is not proof; the user may have typed it. The look that showed rung 2 had not arrived serves here; if nothing was sent, one look is taken now.
- **Seen by.** One look at 950 ms, so this verdict always comes late. An event alone is not enough, because a keyboard can undo text set from outside **[reported]** (research 14 §3.2).
- **Fails when.** The keyboard restores its own word, or the box is not focused.
- **Skipped when.** Anything is in the box, or the editor is web, canvas, key-driven or unknown.

### 3.5 Rung 5: Kept

The text stays on the *Kept* card and in History (§10 has the exceptions). **Insert here** binds to the box focused now and runs the ladder from the top; so do **Insert last** and Insert in History, both from M1b. **Retry** repeats it in the original box and, once, ignores what the profile says does not work. **Copy** is the user's own act, so it works even with "Never touch my clipboard" on.

**Key events** are not in the ladder. Only the compatibility pack can name them, and its first version does not: no project the research read shows them working where a commit fails (research 14 §5).

## 4. Verification

### 4.1 Evidence

| | Evidence | Weight | Blind spots |
|---|---|---|---|
| **E1** | **Text-changed event** after the write, with an added-character count that matches (below). It counts only while the binding holds. The event can name its box, but asking is one more look at the app **[source]**; the spike measures whether that is worth it (§15). | **Proof** | Absent in Chrome's address bar, in views marked sensitive and in native boxes without focus **[source]** (research 14 §2.3–2.4, §4). Absence proves nothing. |
| **E2** | **The look:** one fresh read of the bound node finds the text directly before the caret, and the baseline did not have it there | **Proof** | Compose nodes stayed empty about 300 ms after a visible write, sometimes for seconds; some nodes flatten blank lines or return a placeholder **[reported]** (research 14 §3, §6). |
| **E3** | Read-back through the connection that wrote | Supporting | Confirmed text in an editor the app had already thrown away **[reported]** (research 14 §1). |
| **E4** | `onUpdateSelection`: the caret stands where the written text began plus the length sent | Rung 1: **proof**, with a matching E3 (JT-INS-01). Rungs 2–4: a candidate, supporting only until the spike has compared it with E1 | No project read uses it; reliability unknown **[spike]**. |
| **E5** | Paste or set-text accepted | Supporting | The app took the request, no more. |

**When the count matches.** *N* is the length sent and *S* the length of the selection it replaced, in UTF-16 units. The added counts since the write must total at least *N − S − 2*, and at least 1. *S* is subtracted because some toolkits, Compose among them, count by comparing the old text with the new **[source]** (research 14 §4); the 2 allows for trimmed spaces. When that threshold is under 4, E3 or E4 must agree as well, because the user could have typed that much. A smaller event is not proof, but it rules out "unchanged". Counts from Chromium and Flutter may not follow this rule **[spike]**; the pack can relax it per entry.

**Compare loosely.** Apps capitalise, trim and reflow. For E2 and E3, ignore case, fold runs of white space, and match the end of the text sent, as far as the 40 characters of §7.1 reach. If the text is there but altered, the result is *Inserted* and the Undo record holds the characters as the app shows them.

### 4.2 Timeline

Times run from each rung's write, except that the 1,000 ms run from the first write and cover every rung. Proof is acted on the moment it arrives.

| Time | What happens |
|---|---|
| 0–300 ms | The app draws the text. Listen for E1 and E4. The Bead stays on Working. |
| 300 ms, if no proof yet | One read through the connection (E3). On rung 1 it is taken as soon as E4 arrives. |
| Then | **The look** (E2), once per write: at 300 ms if E3 shows the box unchanged, else at 500 ms, because Compose nodes lag. Where the profile says `node`, at 200 ms instead, without waiting for an event that never comes. |
| 1,000 ms | Verdict. With no proof: *Check it*. Later signals change nothing by themselves. |

If E1 arrives, the box is not looked at (JT-CTX), except on rung 4, which always looks once, at 950 ms.

Another rung starts only if at least 300 ms remain. Every success measured in the research was confirmed within 172 ms **[reported]** (research 14 §6). A box known to be unconfirmable gets *Check it* at once. Between write and verdict there is no Cancel: sent text cannot be recalled (brief §6.2).

### 4.3 Proven unchanged

This opens the next rung or ends in *Kept*. **All** must hold:

1. At least 300 ms have passed since the write.
2. No text-changed event of any size came from the bound window. On rung 1 with the service off: no `onUpdateSelection` either.
3. A read through the *current* connection returned text, not null, and text and caret equal the baseline.
4. The look, if there is a node, does not find the text at the caret.
5. The editor is *standard* (§4.4), or the pack says `second_write: on_proof`.

Null means "cannot tell", never "failed"; so a paste made because there was no connection can never be proven unchanged. Condition 3 also works as a barrier: the app handles commits and reads in arrival order and drops calls with an old session id, so a non-null answer means no write of ours is still queued. The order and the id check are **[source]**; relying on them is **[spike]** (research 14 §2.2). Chromium's own threading may break it, which is why web editors are left out.

**The barrier covers commits only.** A paste is a node action and does not pass through the connection. So when E3 shows the box unchanged after an accepted paste, clear the clip, read again, and only then take the look. A paste that runs later finds an empty clipboard **[spike]**.

### 4.4 What each kind of editor can prove

| Editor | Recognised by [spike] | Proof | Automatic second write? | Best outcome expected |
|---|---|---|---|---|
| **Standard:** native, Compose, React Native (by inference) | Focused editable node, real input type | E1, then E2 | On proof | *Inserted* |
| **Web page,** in a browser or an app | Web input-type variation, or a web view around the node | E1, then E2 in short boxes | No | *Inserted*; *Check it* in complex editors. Samsung Internet exposes no page nodes **[reported]**, so its pages are handled as canvas. |
| **Address bar** | Browser and kind of box | E2, allowing a trimmed space | No | *Inserted* |
| **Canvas:** Samsung Notes body, possibly Google Docs | Live session, but the focused node is missing or not editable | E1 if the app sends it | No | *Check it* unless E1 arrives |
| **Key-driven:** terminals, remote desktops | Input type `TYPE_NULL`, or kind of app | None. Termux empties its buffer after each commit **[source]** (research 14 §4). | No | *Check it*, at once |
| **Games, self-drawn screens** | Often no session | None | No | *Check it*. With no session the Bead does not appear, and a dictation started elsewhere ends *Kept*. |
| **Unknown,** including Flutter until tested | None of the above | E1, then E2 | No | *Inserted* or *Check it* |

The table is for the Bead. On rung 1, E4 with a matching E3 is proof in every kind of editor that reports its caret.

**Insert again** on *Check it* first checks the binding, then looks again. If the text is now there, nothing is written and the outcome is corrected to *Inserted*. If it is not, the tap counts as the user's word that the first write did not arrive, whatever the connection says, and the ladder goes on from the next allowed rung: paste, announced as always. "Never touch my clipboard" still rules paste out. Where no rung is left, or no look is possible (the box has no node, or the Landing check is off), the text is written once more the same way, after a warning that it may then stand there twice (`checkit.again.warn`). The new write is judged like any other, with its own 1,000 ms.

### 4.5 With the Landing check switched off

No reads, so no baseline, E2 or E3, and the Joiner leaves spacing and capitals alone; *S* comes from the selection callbacks. E1 still confirms, because it stores a count and never text. Without E1, and so always on rung 1 with the service off, the outcome is *Check it* (`READS_OFF`). Nothing can be proven unchanged, so there is never an automatic second write, and Undo is not offered.

## 5. Field binding and "Insert here?"

Recorded when the press is confirmed or, after a start from the tile, once the shade has closed (below): display, window, package, field id and input type from `EditorInfo`, the focused node if any, and the generation. The node comes from `findFocus(FOCUS_INPUT)`, never from a search. Android can hand over the box's text with it; Just Talk drops that text unread (JT-CTX, *Placement*). `onStartInput` alone is enough to bind, because an app can move the keyboard into a box without a focus event **[reported]** (research 14 §3.4).

A focus change never stops the listening, except into a password box or into an app where a shipped privacy rule or "Presenting" hides the Bead, which pause it (JT-INS-02; brief §6.3). The binding is checked only when there is text to write. A half-sheet of ours that takes the focus is not a change: the dictation stays bound to the box it started in (brief §6.5), and the check waits until the sheet closes.

| At insertion time | Verdict |
|---|---|
| Same generation, same focused window * | **Same.** Go on. |
| New generation flagged *restarting*; same window, package, field id and input type * | **Same.** Bind again. That the flag means the same box, and that chat boxes send it after Send, is **[spike]**. |
| New generation, not a restart, but the bound node still has focus * | **Same.** Bind again. |
| Any other change, or not enough to tell | **Changed.** Ask "Insert here?". |
| No text box has focus | *Kept*. **Insert here** becomes active when one has. |
| The box is now masked | *Kept*, with no offer to insert. |
| On the Bead path, an App Rule hides the Bead in the app in front | *Kept*, with Copy and the reason. Nothing is read, and there is no offer to insert (§10). |

\* Only if no window-state event came from that window since the press. An app may show another conversation in the same box, so such an event means *changed*. An app that sends no event either cannot be caught; test this in every messaging app.

Asking costs less than words sent to the wrong person. Needless questions should stay under 2% of dictations in the matrix.

**Started from the tile.** The open shade has the focus, and a tap on the tile does not close it **[source]**. So the microphone opens at once, the service closes the shade, and the dictation is then bound to the text box that takes the focus within 500 ms. Only the binding waits, never the recording. A second tap, to finish, needs the shade open again, so the service closes it before the binding is checked and the text is written. Whether the box takes the focus back in time, both times, is **[spike]** (S3; [`android-integration.md`](android-integration.md) §6.2).

A dictation started with no box focused (from a key, for example, or from the tile when no box takes the focus) has no binding. If a box is focused at the end, ask; if none is, *Kept*. With the Bead off there is no insertion, and brief §5 says where the text goes. On a phone where the Bead must open the small capture screen (brief §13), focus leaves the box, so that dictation may end in "Insert here?".

**Two dictations (M2).** The next dictation can start while this one is Working, and one at most waits (brief §6.2). Each has its own binding. They are inserted in order: the second is not written before the first has its verdict.

## 6. Profiles, compatibility pack and warn first

### 6.1 Schema

One entry per **app × kind of text box × editor** (JT-INS-04). The kinds are the closed list in [`../product/modes-and-customization.md`](../product/modes-and-customization.md) §6.2. Kind and editor are worked out from the node's class, the input type and the hint; view ids are never requested (JT-PRIV-10). Notification replies belong to the system interface package, not the messaging app **[source]** (research 14 §4), so they use the app key `reply`.

| Field | Values | Notes |
|---|---|---|
| `start_rung` | `commit` · `paste` · `set_text` · `key_events` · `keep` | Default `commit`. `key_events`: pack only. |
| `judge` | `both` · `event` · `node` · `none` | Proofs to wait for; default from §4.4; `node` in address bars. `none`: *Check it* at once |
| `count_rule` | `match` · `any` | `any`: pack only |
| `second_write` | `on_proof` · `never` | Default from §4.4. Learning never loosens it. |
| `line_breaks` | `keep` · `hold_back` | Key-driven: `hold_back`. A rule's `insert.line_breaks` wins. |
| `node_access` | `allowed` · `none` | `none`: pack only. No node lookups in this app, because it objects to them (research 14 §3.1). |
| `tallies` | Per rung: *Inserted*, *Check it*, sent nothing, proven unchanged, shown by the connection only; current streaks | Learned entries only |
| `seen` | App version if visible, Android version, last-used day | |
| `source` | `default` · `pack` · `learned` · `user` | Shown in "Settings for this app" |

**Which wins:** user (`insert.rung_override`) → learned → pack → default. A profile holds no text and stays on the phone. It is never in a shared item or pack, because it lists the apps a person uses; a user override is part of an App Rule and travels with that.

### 6.2 Learning and forgetting

Only results of the ladder teach, and one tap: **Insert again**, when its look does not find the text, counts once towards the first lesson. A moved focus, masked box, locked phone, Cancel or user setting does not.

| Lesson | Learned after | Effect |
|---|---|---|
| This rung does not work here | It sent nothing or was proven unchanged 3 times in a row | The ladder starts at the next allowed rung |
| The app replaced its text box | 3 in a row with no text-changed event, where the connection shows the text and the look does not | Rung 2 counts as not working here. The next dictation starts at paste, announced; where paste is not allowed, the *will be kept* badge shows (§6.4). |
| Cannot be confirmed | 5 *Check it* in a row with no E1 or E2 | Verdict at 300 ms. Listening goes on to 1,000 ms; a proof in that time corrects the outcome to *Inserted* and clears the lesson. |

**Probation.** A lesson goes on probation after 30 days, an app or Android update, or a pack that tested a newer version. The rung is then tried once: success removes the lesson, failure renews it. Whether Just Talk can see another app's version without asking to see all packages is **not established**; if not, the other triggers apply.

"Reset what Just Talk learned about this app" returns to the pack.

### 6.3 The compatibility pack

A data file inside every release, never downloaded (JT-PRIV-11).

1. **Measure.** The rig runs the frozen list of 50 apps and the hard cases in §13.2 on the reference phones. Apps where a shipped rule hides the Bead are left out of the 50 (brief §2.1). Ground truth is a screenshot, or a fixture's own report, never the service under test ([`test-strategy.md`](test-strategy.md) §4).
2. **Write.** A script makes one entry per tested combination, with app version, phone, Android version, date, runs and results. No entry without a run of ours behind it.
3. **Gate.** A second person reviews the difference from the last pack. An entry that drops from *Inserted* blocks the release until it is explained.
4. **Publish.** The public compatibility page is generated from the same file.

"This app refused" reports (brief §10.5) suggest rows to test; they never write one. The list of finance apps that refuse accessibility services is separate (JT-ONB-03).

### 6.4 Warn first (JT-INS-08)

The *will be kept* badge is decided from memory when Ready appears, with no read. It shows when the entry is `keep`, or when every *allowed* rung is marked as not working here, which covers a box that only takes paste while paste is denied. It does not show for "cannot be confirmed", because that text usually arrives.

Dictating anyway is allowed. Only a rung on probation is tried; otherwise the result is *Kept*, and **Retry** runs the ladder once. The badge goes at the next Ready after any insertion that ends *Inserted* or *Check it*.

## 7. Joiner

### 7.1 What is read

Every request but one is for up to **40 characters before and 40 after** the caret (JT-CTX), for spacing, capitals, confirming that text arrived, and proving a box unchanged before Undo and before *Kept*. After a write, what stands before the caret is the text Just Talk has just typed, so these reads see it too. The exception is the check before Undo (§8.1), which Original, Try another Mode and a fix also run (§8.2): it reads back all of the text Just Talk itself typed, and nothing else beyond the 40 characters.

If text is selected, the connection hands it over with the same request. A selection that the dictation replaces is held, up to 10,000 characters, for as long as the Undo record (§8.1), so that Undo can restore it. Just Talk's own text, read back or selected in §8, is compared and dropped. Everything read is held in memory only. All of it is class *Landing check*; from M1b the Access log gets one line per insertion, Undo or replacement, with the number of reads.

Before a write, only the connection is asked for text; a null answer means no read. A node is read only for a look: one for a write that the app gives no sign of (§4.2); always one after set-text, and at most one before it, to prove the box empty (§3.4); and one for **Insert again** (§4.4). It hands over the **whole** text of the box, and the connection the whole selection; the engine compares, keeps the amounts above and drops the rest at once.

A placeholder is never text. If the connection says the box is empty, it is empty. A node's text is ignored when the node says it is showing its hint or the text equals the hint; the surroundings then count as unknown, not as empty.

### 7.2 Rules

The Joiner runs after the Guard. It can change spaces, the first letter's case, the final full stop and line breaks. It never changes a word.

What stands before the caret is known first from Just Talk's own last insertion, if the generation is the same and the caret reports show it still where that text ended; otherwise from the read. The baseline (§3.2) is read in both cases, to confirm the write. The first match in each group wins.

| Group | Condition | Result |
|---|---|---|
| Leading space | Start of box or line; after white space, an opening bracket or quote, `/`, `@`, `#` or a hyphen | None |
| | The text starts with closing punctuation, or either side is a script written without spaces | None |
| | Any other character before the caret | One space |
| First letter | Start of box or line, or after `.` `!` `?` `…` | As the text stages wrote it; capital if the box asks for one (`getCursorCapsMode`) |
| | Mid-sentence | Lower case, only if the word is on the language's list of ordinary words. Never "I", an acronym, a dictionary term or a German noun. |
| Final full stop | More text follows on the same line | Removed |
| Trailing space | A letter or digit follows, and neither side is a script written without spaces | One space |
| | End of box | None. The next dictation adds its own leading space. |

`insert.trailing_space` and the Mode's casual and full-stop settings override their group. White space at either end of a replaced selection is kept. With neither source, change nothing. Text is sent without styling ([`text-pipeline.md`](text-pipeline.md) §6).

**Line breaks.** Kept in message and multi-line boxes; one space in every other kind. In key-driven editors (JT-INS-10) an inner line break becomes a space and a final one is dropped, unless an App Rule allows them (`insert.line_breaks`), and the strip says so. The line break of `insert.new_line_after` goes in the same commit under the same rules. By source, a committed line break does not press Send **[source]**; chat apps with "Enter sends" are untested **[spike]** (research 14 §3.5).

**Control characters.** On every rung, first turn CR LF, CR, U+0085, U+2028 and U+2029 into one line break (U+000A), so that none slips past the rule above. Then remove everything below U+0020 except line break and tab, and U+007F to U+009F. Key-driven editors also lose tabs. A language model must not be able to send an escape sequence to a terminal.

**Length.** If the node reports a maximum length (**[spike]**; research 08 §1.1 lists the value from background knowledge) and the text would exceed it, nothing is sent: *Kept*, too long.

**Very long text.** Text over 10,000 characters goes in as several writes, in order, cut at paragraph or sentence ends; if one is not confirmed, the rest is *Kept* (`PARTIAL`, JT-INS-09). Each part must be *Inserted* before the next is sent, and has its own 1,000 ms. **Cancel** between two parts, on the strip that a tap on the Bead opens, also keeps the rest. The card says which part arrived and which is unconfirmed; Copy gives the full text; **Insert here** writes only the parts never sent. The largest size one commit can carry is **not established [spike]**.

## 8. Undo and replacing

### 8.1 Undo (JT-INS-06)

**Recorded** after *Inserted*, in memory only: the binding, the text sent, the 40 characters on each side of the caret as the app shows them (one read through the connection after the verdict), where the text begins and ends if the editor reports positions, and the selection it replaced. The record is dropped when the next dictation ends with an outcome, because Undo acts on the latest one that finished (brief §6.2). A session without an outcome does not count (nobody spoke, no words were found, nothing was left to insert, or More was opened before anything was said): Undo and More keep serving the dictation before it. The record is also dropped when the box is masked, when the service stops, or when the Just Talk keyboard hands back.

**Offered** only after *Inserted*, and only if that read succeeded and any replaced selection was within the 10,000 characters; otherwise More says why not. Brief §6.5 sets how long the button stays; on the Just Talk keyboard it is until the hand-back (§3.1).

**Applied**

1. The binding holds, and a fresh read through the connection goes back over all of the text Just Talk typed (§7.1). It must show all that was sent directly before the caret, with case and white space ignored as in §4.1, and the recorded characters on each side of the caret, character for character. If only the caret has moved, put it back with `setSelection` and read again. Changes outside the inserted text and further away than 40 characters cannot be seen.
2. Where the editor honours `setSelection`, select that text and read it once more, as a second check. If something else is selected, stop. If nothing is, go on: step 1 is enough.
3. Remove the text: an empty commit over the selection or, if nothing is selected, `deleteSurroundingText(length, 0)`, in UTF-16 units, never splitting a pair. If a selection was replaced, commit it back straight after, with the connection fetched again and the generation unchanged.
4. Verify. A deletion is confirmed by a read through the connection that no longer finds the text, together with a text-changed event that added nothing or, on rung 1, a caret report at the start of the removed text; whether either can be relied on is **[spike]**. An unconfirmed deletion is never repeated, and the strip says it could not be confirmed.

**Refused,** changing nothing, with the caret back where it was, and saying why: the text or its surroundings differ, the box is gone or changed, or the read fails or comes back short. If the deletion is seen but the restored selection is not, a *Kept* card holds the user's own text.

### 8.2 Replacing part or all of an insertion

Original, Try another Mode, restoring a struck-through word, Fix it once (JT-FIX-03) and *Apply* in Edit by voice share one operation: **replace this span with that text**.

1. The Undo conditions hold. For Edit by voice, the span is the user's own selection.
2. Find a word by its recorded offset in the inserted text, **never by searching**: the same word may appear twice.
3. `setSelection` on the span, then read. The selected text must equal the old text. If something else is selected, put the caret back and stop. If nothing is, the editor ignores text selection: Edit by voice stops, and the others go on without it, as below.
4. Commit the new text, verify, and put the caret back, shifted by the difference in length.
5. Update the Undo record, so that Undo still removes the whole dictation. After Edit by voice, Undo restores the old selection (JT-EDIT-01).

**Where the editor ignores text selection,** Original, Try another Mode and a fix of a word, restoring one included, may take out the whole insertion the way Undo does and type the new text. The checks are those of §8.1. Nothing is typed until the removal is confirmed, so the old and the new text never stand side by side. A selection that the dictation had replaced is not put back in between. The new text is judged like any write (§4), and if it does not arrive, its card holds it. The whole exchange is one step: a later Undo still removes the dictation and restores that selection.

If step 1 or 3 fails, History and the dictionary are still updated, and the card says why and offers Copy. How many editors honour `setSelection` is **[spike]**; Gmail ignored the matching node action **[reported]** (research 14 §3.4).

## 9. Live typing (JT-INS-07)

In the Just Talk keyboard, live text is native (§3.1) and on from M1a. The rest of this section is about the Bead, where the connection has no composing text **[source]** (research 08 §2.1), so live typing is emulated. Off by default; a red switch; M2.

- **Where.** Message, multi-line and single-line boxes whose profile confirms with E1, so that the box is not looked at again and again, with the Landing check on. Elsewhere Live text is shown instead, and the setting says so.
- **What is typed.** Only words unchanged across two updates and for 600 ms, at most one write every 500 ms.
- **Correction.** Read the tail. If it equals what was typed, delete back to the first changed word, then commit the new words. If not, freeze. A change further back than the 40 characters is made as in §8.2.
- **One write at a time.** Every write, a deletion included, waits for proof of the last. No proof within 1 s: freeze.
- **Done.** The final text replaces the live text from the first difference onwards, as one verified edit. In Rewrite and Custom Modes that may be all of it.
- **Frozen.** Nothing more is written. The outcome is *Check it*, and Copy gives the full text. **Insert again** first removes the typed part if a read shows it intact; if not, it warns that part may be there already.
- **Cancel** removes the typed text under the Undo rules, or says that it could not.
- Spoken line breaks and "send it" wait for the final text.

## 10. Sensitive text boxes

| Box | Detected by | Behaviour |
|---|---|---|
| Masked password | A password variation of the input type **or** the node's password flag. Web pages mislabel, so either is enough (research 08 §1.4). | Never: no Bead, read, write or saved text. If it turns masked before insertion: *Kept*. |
| One-time code | **Not established [spike].** Until then, numeric password variations. | Same, as far as the box can be recognised |
| Asks keyboards not to learn, including "visible password", which is not masked | Input type; the "do not learn" flag is **not established [spike]** | Ask once per app. A Yes given for a browser does not cover a password box that its page has revealed, which arrives as "visible password": there Just Talk asks each time. Out of History by default, so *Kept* text lives in the journal until it is dismissed or the next dictation starts, and the card says so. |
| Marked sensitive for accessibility (Android 14+) | Node and events are withheld from a service not declared as an accessibility tool **[source]** (research 14 §2.3) | This rule is for the Bead path only; the Just Talk keyboard cannot see the mark. The box looks like a canvas editor, and only the editor's input type can show that it is masked. In banking, payment and password-manager apps, no box with hidden nodes is written to, even where the user has brought the Bead back: *Kept*. Elsewhere one commit, which ends *Check it*. |

**Where an App Rule hides the Bead** (brief §6.4), shipped or the user's own, a dictation can still be started from the tile, a key or automation. The accessibility service then reads and types nothing there, in any box, marked or not. The dictation ends *Kept* (`RULE`), with Copy, and says why; **Insert here** and **Retry** are not offered while that app is in front. The Just Talk keyboard works there as anywhere. A No to "Is this your own screen?" is not such a rule: a dictation the user then starts from the tile or a key works as usual.

**Banking, payment and password-manager apps** (brief §6.4). By default, from M1b, the Bead is hidden in those on our published list, and the accessibility service reads and types nothing there, in any box; from M2 the user can change that per app. The Just Talk keyboard, if chosen there, works as in any app. History keeps nothing from these apps, so *Kept* text from them follows the same journal rule.

**Press send** runs only after *Inserted*, while the binding holds, and where Mode and App Rule both allow it. Never after *Check it*, in a dictation another app started or stopped, or after a hook changed the text (brief §11.5).

## 11. The clipboard rung, step by step

An app without focus can write the clipboard but not read it **[source]** (research 08 §2.4). On the Bead path the previous copy therefore cannot be saved or put back.

| Step | The user's clipboard |
|---|---|
| 1. Check that every level allows it | Untouched. If denied, the rung is skipped. |
| 2. Write one clip, marked sensitive, with no final line break | **The last copy is gone.** Android 13+ shows its own "copied" notice; the mark hides the preview **[vendor]**. |
| 3. `ACTION_PASTE` on the bound node | Holds our clip. If the paste is refused, clear it and move on. |
| 4. Clear at the verdict, 1,000 ms at the latest, and before any later rung **[spike]** | Empty. A stalled app that pastes later finds nothing. |
| 5. Announce, whatever the outcome | "Used the clipboard. What you had copied was replaced." On the strip or card, spoken with a screen reader, and on the Receipt. |

- Something the user copies in that second is cleared too, because Just Talk cannot read whose clip it is. If the process dies between steps 2 and 4, the clip stays.
- A keyboard's or phone maker's clipboard history may keep a copy that no app can delete **[reported]** (research 06 §B.4). The setting's help says so.
- *Check it* and *Kept* never put text on the clipboard by themselves. The Copy button does, marked sensitive and not cleared.

## 12. Result model

```kotlin
data class InsertionReport(
    val result: InsertionResult,
    val attempts: List<Attempt>,       // every write sent: rung, time, evidence seen
    val clipboardUsed: Boolean,
)

sealed interface InsertionResult {
    data class Inserted(
        val rung: Rung,
        val proof: Proof,              // EVENT, NODE, or CARET (rung 1 only)
        val altered: Boolean,          // the app changed what it received
        val undo: UndoRecord?,         // null: Undo is not offered
    ) : InsertionResult

    data class CheckIt(val rung: Rung, val cause: CheckCause) : InsertionResult

    data class Kept(
        val cause: KeptCause,
        val arrived: Int = 0,          // PARTIAL only: characters confirmed before the stop
    ) : InsertionResult
}

enum class CheckCause {
    NO_SIGNAL, SUPPORTING_ONLY, UNCONFIRMABLE, READS_OFF, LIVE_FROZEN, INTERRUPTED
}
enum class KeptCause {
    KNOWN_REFUSAL, REFUSED, PROVEN_UNCHANGED, FOCUS_MOVED, NO_TEXT_BOX, MASKED,
    HIDDEN_BOX, CLIPBOARD_OFF, LOCKED, TOO_LONG, PARTIAL, INTERRUPTED,
    RULE, GUARD, PAUSE_EXPIRED   // set by the session; the ladder never ran
}
```

*Kept* is valid only if `attempts` is empty or every attempt was proven unchanged; the one exception is `PARTIAL`, where it speaks for the parts never sent. `INTERRUPTED` is *Kept* if no attempt was logged and *Check it* if one was. `RULE` is an App Rule, shipped or the user's own, that hides the Bead there (§10). `HIDDEN_BOX` is a marked box in a banking, payment or password-manager app where the user has brought the Bead back (§10), `GUARD` is text-pipeline §10.2, and `PAUSE_EXPIRED` is a paused dictation left alone (JT-BEAD-02). *Cancelled* and *Problem* are outcomes of a dictation, not of an insertion.

Text sent elsewhere by design, such as to the clipboard with the Bead off, never reaches this engine. Its outcome is `delivered`, people see "Copied", "Saved to Notes" or "Sent to ‹name›", and it is not a failure. A share sheet closed without a choice ends *Kept* (brief §3), and so does a Mode that sends to Notes while a managed setting has Notes off (brief §10.6); neither reason is one of the causes above.

A session with nothing to insert does not reach this engine either: nobody spoke, no words were found, or the text stages left nothing ("Nothing left to insert · Use original"). Such a session has no outcome (JT-BEAD-01). **Use original** is then its first insertion, and starts the ladder at the top.

Each `CheckCause` maps to one string in `copy.md` §4.6, and each `KeptCause` to one in §4.9.

## 13. Testing

### 13.1 Rig

- **Fixture app,** run in CI, one screen per failure: drops the commit; accepts and hides every signal; swaps its editor after Send; restarts input twice 5 ms apart; returns its placeholder as text; trims, capitalises or truncates; updates its node after 400 ms and after 2 s; answers reads after 1.5 s; rewrites its text from code; accepts a paste and reads the clip 700 ms later; exposes no nodes; marks its box as sensitive to accessibility tools; empties its buffer; turns masked mid-dictation; reuses one box for two conversations; moves the caret without keeping the text; ignores `setSelection`; drops the second part of a very long text; ignores the commit but accepts paste, as some web editors do; reveals a web password box; shows a six-digit code box with no mark.
- **Pass lines for two of these.** *Swaps its editor after Send:* never *Inserted* while the visible box is empty and, once the lesson of §6.2 is learned, the text is in the visible box, once. *Ignores the commit but accepts paste:* after **Insert again** the text is in the box, once.
- **Beside the real service.** Tests run beside the real accessibility service, as the preview's CI already does on a virtual device. Android's UI test driver suppresses other accessibility services unless its do-not-suppress flag is set **[vendor]**. The order of steps and the flag are in [`test-strategy.md`](test-strategy.md) §3.4.
- **Debug-only trigger,** for phones where that does not work: a broadcast that sends a fixed string through the real service.

### 13.2 Matrix

**F** = every case, 20 runs. **S** = cases marked †, 5 runs. The three reference phones, and Pixels on Android 13, 16 and 17, run F; a Pixel on 14 and 15 runs S. "Expected" is a hypothesis from the research, not a result.

| Text box | Apps | Expected | Watch for | 13, 16, 17 | 14, 15 |
|---|---|---|---|---|---|
| Message | WhatsApp, Google Messages, Telegram, Signal, Messenger, Instagram, Slack | *Inserted* | Second message after Send; "Message" typed as a word; switching chats; double reconnect on 17 | F | S |
| Prompt box | Gemini, ChatGPT, Claude | *Inserted* | Box rebuilt after submit; slow nodes; focus with no event | F | S |
| Email subject, body | Gmail, Outlook | *Inserted* or *Check it* | Caret reported as 0/0; opened from a mail link; one report of duplicates in Outlook | F | S |
| Document | Google Docs, Sheets, Word, OneNote | Unknown | No evidence for any rung in Docs | F | S |
| Canvas | Samsung Notes | *Check it* | Focused node not editable | F | S |
| Web input, text area, rich editor | Chrome, Samsung Internet, DuckDuckGo; Notion | *Inserted* or *Check it* | No offset; no nodes; session ended by an overlay | F | S |
| Address bar, search | Chrome, Samsung Internet; Settings; launcher | *Inserted* | No event; trimmed space | F | S |
| Notification reply | Pixel, One UI and HyperOS shades | *Inserted* | System package; shade closing | F | S |
| Floating chat | A Google Messages conversation bubble, a Messenger chat head | *Inserted* where the box reports focus | No focus reported, so no Bead | F | S |
| Number, phone | Dialer, a web form | *Inserted* | Formatting as you type | S | S |
| Key-driven | Termux | *Check it* | A line break runs a command | F | S |
| Self-drawn | WeChat, a game with a text box | *Check it* or *Kept* | No session | F | S |
| Flutter, React Native | One sample app each | *Inserted* | Focus on a wrapper; text rewritten from script | F | S |
| Masked, one-time code | A web login, a code form | Nothing offered where the box is masked or recognised | Mislabelled web boxes; a revealed web password box; a code box with no mark | F | F |
| Drawn by the keyboard | Gboard translate | No Bead | No session is possible **[source]** (research 14 §2.3) | S | S |

**Cases.** Empty box † · caret in the middle † · write within 100 ms of focus † · focus moved before the write † · second dictation after Send † · selection active · keyboard mid-word · emoji and other surrogate pairs · 500 words · line breaks · Undo, and Undo after an edit · process killed between write and verdict · clipboard allowed and denied · hardware keyboard · Landing check off · Original, and one word fixed, where the editor ignores `setSelection`: the new text stands there once, and one Undo removes it · started from the tile in an app where an App Rule hides the Bead: *Kept*, with no read and no write · started and finished from the tile over a focused text box: the text is in that box.

**Long runs,** part of T3 and counted apart from the cases, once per app on each reference phone:

- 50 messages dictated and sent in one open chat, in each of the six chat apps the [complaint ledger](../research/00-complaint-ledger.md) names (C-01.R5): WhatsApp, Telegram, Messenger, Signal, Google Messages and Instagram. The text is in the visible box all 50 times. An app that misses this ships with the paste start or the badge in the pack, and is named on the compatibility page.
- A 20-minute dictation, long enough to be written in parts (§7.2), in two multi-line boxes. In one with a standard editor (§4.4) all of it lands, once. In one that cannot confirm, the rest ends *Kept*.

**Gates,** over the whole matrix and the long runs, against ground truth:

1. Lost: 0. Duplicated: 0. Characters changed outside the caret or selection: 0.
2. *Inserted* claimed but absent: 0. *Kept* claimed but present: 0.
3. Verdict within 300 ms for at least 95% of *Inserted* results, and never after 1,000 ms (plus 50 ms for measuring).
4. Steps 1–7 of §3.2 take under 100 ms at p95 in standard editors.
5. The three rates are published per app. The spike sets the ceiling for *Check it* (T3).
6. Sent but absent (*Check it*, and the text is not in the box): 0 in the 50-message runs. Elsewhere it is counted and published per app, under a ceiling the spike sets.

## 14. Metrics

One record per insertion, on the phone: app, kind, editor, rungs tried, evidence seen, outcome, cause, clipboard used, milliseconds to verdict, badge shown or not. Never the text or its length.

Health shows, for the last 30 days (JT-QA-03):

| Figure | Meaning |
|---|---|
| Inserted · Check it · Kept | Count and share, in total and per app, worst first |
| Kept without warning | *Kept* because no rung worked, with no badge first |
| Used the clipboard | Times rung 3 ran |
| Time to confirm | Median and p95 |
| Undo | Used, and refused by reason |
| Already there | "Insert again" found the text present: a duplicate that was avoided |

They leave the phone only in a diagnostics bundle the user has seen and sent (D13).

## 15. To prove in the spike

Ordered by how much of this document falls if the answer is no:

1. E1 fires, with usable counts, in native, Compose, Chromium and Flutter boxes. Also how often the event names its box when asked, and how long that takes. If this is adopted, the lookup compares identity only, counts as a *Placement* read, drops any text unread and runs outside the event handler; where it fails, the present rule stands.
2. "Proven unchanged" is never wrong, after a commit or a paste, and a refused node action is reported back. If it is wrong once, `second_write` becomes `never` everywhere.
3. `onUpdateSelection` with a matching read is right on rung 1 in every editor. If it is as reliable as E1 on the Bead path too, fewer accessibility events are needed (JT-INS-01).
4. Android 17's double reconnect on the accessibility route, whether 60 ms of quiet is enough, what a *restarting* input start means, and whether closing and reopening the input channel works on each maker's phones, also while a box has the focus (§2).
5. Google Docs, Sheets, Samsung Internet pages, games, and replies in each maker's shade.
6. Whether clearing the clip at 1 s works from the service, and whether it breaks pastes in slow apps.
7. Reading back the whole of a long insertion, and events for deletions, across editors (§8.1); `setSelection` and reported positions, which moving the caret back and replacing a span in place need, and removing and typing again where selection is ignored (§8.2).
8. Recognising web editors, one-time-code and "do not learn" boxes; hint and maximum-length values on nodes; seeing other apps' versions.
9. The largest single commit.

## Open questions for the brief

None at revision 4.
