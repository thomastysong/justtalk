# 14 — Addendum: does accessibility insertion really land, per app, and what proves it?

Research date: 2026-12-23. Follow-up to reports [06](06-open-source-landscape.md) (Part B) and [08](08-android-platform.md) (§1–§2).
Those reports assume `AccessibilityInputConnection.commitText` works in essentially every app and that a read-back detects failures; 08 marks coverage as inference. This addendum checks that assumption against source code and issue history.

## 0. How to read this

**Evidence tags**

- **[primary]** — I read the source file, issue, PR or commit page directly. Code facts come from raw files. Issue and PR pages were read in condensed form, so their wording here is paraphrase.
- **[search-extract]** — seen only as a web-search result summary (Wispr's help centre and other non-GitHub pages could not be opened directly).
- **[inference]** — my conclusion from the evidence; not observed by anyone on a device.
- **[background]** — general Android knowledge, not re-verified here.

**Rung abbreviations used throughout**

| Code | Route |
|---|---|
| **C** | `AccessibilityInputConnection.commitText` (API 33+, needs `flagInputMethodEditor`) |
| **C-session** | C with no editable node visible: trust the live input session alone |
| **P** | put text on clipboard, then `ACTION_PASTE` on the node |
| **S-empty** | `ACTION_SET_TEXT` only into a field proven empty |
| **S-splice** | `ACTION_SET_TEXT` with the whole field rebuilt around the cursor |
| **H** | hold: text stays in the app (and optionally on the clipboard) for a manual paste |

**Which Dictate issues matter.** #132 (an OpenRouter model-list bug, though two insertion commits reference it) and #382 (a keyboard-feature audit) are not insertion bugs. The insertion history in Dictate is #156, #161, #276, #277, #278, #310, #314, #392, #415, #443, #465, #528. HeliBoard #2845 is a feature request with no insertion content. [primary]

**Licences.** Dictate Keyboard is Apache-2.0 and Ramble is MIT, so their code can be studied and reused with attribution. EnviousWispr-Android and Termux are GPLv3: ideas only, no code. Check openWispr's licence before reusing anything. Third-party write-ups about how closed-source apps insert text exist; they are unverified and were not used for the design. Just Talk does not inspect or copy proprietary code.

---

## 1. Bottom line

1. **`commitText` is the widest route, but it is fire-and-forget by construction.** The AIDL is `oneway`, the Java method returns `void`, the invoker swallows `RemoteException`, and the app side drops the call without telling anyone in at least seven situations (§2.2). [primary]
2. **Reading back through the same connection cannot catch the worst failure.** Dictate measured the connection "reporting back what it wrote even into an editor the app had thrown away" (WhatsApp after send, Gemini after submit). [primary]
3. **Reading back through the accessibility node also lies.** A Compose field's node still read empty 279–300 ms after a visible write, and several apps return placeholder text as content. [primary]
4. **The most independent witness is `TYPE_VIEW_TEXT_CHANGED` with `addedCount > 0` in the target window after the write.** TextView, Compose, Chromium and Flutter all emit it. It has two known blind spots: Chrome's address bar suppresses it, and views marked data-sensitive never deliver it to a non-tool service. [primary]
5. **Commit works in apps where node actions fail outright**: the Claude app, Samsung Notes' canvas editor, Gmail. Node-only apps (openWispr, VoiceX, WonderWhisper) fail in exactly those places. [primary]
6. **Some targets cannot be proven at all**: terminals (the editor clears its buffer after every commit), self-drawn UIs with no nodes, windows with no readable root. For those the honest outcome is "sent, unverified" plus a one-tap paste, never a green tick. [primary + inference]
7. **Duplicates are the opposite failure and just as real.** Both mature projects ended up forbidding a second write unless non-arrival is proven. [primary]
8. **The accessibility grant itself disappears.** One shipping app measured 21 of 99 installs losing the switch at least once; while off, every dictation silently became clipboard-only. [primary]

---

## 2. What AOSP guarantees (and does not)

Source: `aosp-mirror/platform_frameworks_base`, branch `main`, HEAD `1cdfff555f4a` on the day of reading. Report 08 read `android16-qpr1-release`; nothing below contradicts it.

### 2.1 The call path

1. Service calls `getInputMethod().getCurrentInputConnection().commitText(text, 1, null)`. `getCurrentInputConnection()` is null when no input is started. ([InputMethod.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/accessibilityservice/InputMethod.java)) [primary]
2. The wrapper forwards to [`IRemoteAccessibilityInputConnectionInvoker`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/com/android/internal/inputmethod/IRemoteAccessibilityInputConnectionInvoker.java), which stamps the call with the session id it was created with and catches `RemoteException` in an empty block. The interface is [`oneway`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/com/android/internal/inputmethod/IRemoteAccessibilityInputConnection.aidl). [primary]
3. In the target app, [`RemoteInputConnectionImpl`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/view/inputmethod/RemoteInputConnectionImpl.java) posts a task to the editor's input-connection thread. In order, the task: (a) stops silently if the call's session id is no longer the current one; (b) logs a warning and stops if the connection is null or already deactivated; (c) otherwise finishes any composing text and commits the new text, as one batch edit. [primary]

Three consequences: the boolean returned by the editor's own `commitText` is discarded; the user's half-typed (composing) word is finalised first, so the dictation lands after it instead of replacing it; and the only trace of a dropped call is a `Log.w` in the *other* app's log. [primary]

### 2.2 Where a commit disappears silently

| # | Situation | Mechanism | Tag |
|---|---|---|---|
| 1 | No usable connection | `getCurrentInputConnection()` is null. Unlike a real keyboard, an accessibility IME is never handed the dummy fallback connection: when the view supplies none, `doStartInput` receives null, finishes any started input and returns ("A11y IME should not observe fallback InputConnection"). If no input was started before, `onStartInput` still fires and `getCurrentInputStarted()` becomes true while the connection stays null, so "started" alone proves nothing: test the connection for null. A view that returns null from `onCreateInputConnection` is invisible to this route. | [primary] |
| 2 | Stale session id | `mCurrentSessionId` is bumped whenever the app invalidates input (`scheduleInvalidateInput`, e.g. the app replaces the text programmatically). Calls in flight with the old id are dropped by the session-id check, step (a) in §2.1. | [primary] |
| 3 | Connection deactivated | Every new `startInput` deactivates the previously served connection ([InputMethodManager.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/view/inputmethod/InputMethodManager.java)). The service keeps the old object until its own asynchronous `startInput` arrives on the main looper, so there is a window where it writes to a dead connection. | [primary] |
| 4 | Binder failure | `RemoteException` caught and ignored in the invoker. | [primary] |
| 5 | The system never started input | `InputMethodManagerService.startInputUncheckedLocked` returns before attaching accessibility sessions when there is no IME-target window, the IME is hidden by display policy, no IME is selected, or `config_preventImeStartupUnlessTextEditor` blocks startup. ([InputMethodManagerService.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/inputmethod/InputMethodManagerService.java)) | [primary] |
| 6 | The real keyboard has no session yet | The accessibility start is chained to the IME's: "We don't start input when session for a11y is created. We start input when input method start input". If the selected keyboard is slow, crashed or mid-switch, the accessibility route has nothing either. Switching keyboards unbinds accessibility input too. | [primary] |
| 7 | The editor ignores it | The editor's `commitText` can return false or do nothing; nobody looks. | [primary] |
| 8 | Right connection, wrong editor | The connection is live, the write succeeds, but the app has visually replaced that editor. Not an AOSP rule: measured by Dictate (§3.1). | [primary] |

`getSurroundingText` from the service returns **null** in cases 1–4 as well, and also when the service's cancellation group was cancelled by `unbindInput` or the 2000 ms wait expires ([RemoteAccessibilityInputConnection.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/com/android/internal/inputmethod/RemoteAccessibilityInputConnection.java)). So null means "cannot tell", not "failed". Because the call can block for two seconds it must run off the main thread. [primary]

**An ordering property worth using.** The app-side handlers for `commitText` and `getSurroundingText` post to the same `Handler`, in arrival order. A non-null `getSurroundingText` that returns after a commit therefore proves two things: the session was still live at read time, and the commit runnable had already run (applied or dropped). After such a "barrier read" there is no late arrival still queued in the framework. [primary for the shared handler; inference for using it as a barrier — binder ordering of one-way calls on one object is background knowledge, and editors that apply text asynchronously, such as Chromium's threaded connection, may still lag]

### 2.3 Hardware keyboards and restricted windows

- **Hardware keyboard attached.** In `InputMethodManagerService` the hardware-keyboard state feeds the IME-switcher and "show keyboard with hardware keyboard" logic; it is not among the early returns in `startInputUncheckedLocked`. Input sessions should still start, so C should still work, but a bubble that only appears "while an IME window is visible" will not show. [primary for the code reading; inference for the behaviour — nobody in the trackers I read tested it]
- **Data-sensitive views (Android 14+).** `AbstractAccessibilityServiceConnection.clientWantsEventLocked` drops any event flagged `isAccessibilityDataSensitive` unless the service declares `isAccessibilityTool`. Play reserves that flag for real assistive tools, so a dictation app must assume those nodes and events are invisible. The input connection is a separate channel and is not filtered this way. ([source](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/accessibility/java/com/android/server/accessibility/AbstractAccessibilityServiceConnection.java); Play stance per [openWispr PR #72](https://github.com/RohitAg13/openWispr/pull/72) and [EnviousWispr #622](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/622)) [primary]
- **Keyboard-owned fields.** Fields drawn inside the keyboard's own window (Gboard's translate box, Samsung keyboard's AI field) live in a non-focusable IME window and never hold input focus, so there is no session to commit into. ([Dictate #310](https://github.com/DevEmperor/DictateKeyboard/issues/310), [openWispr #87](https://github.com/RohitAg13/openWispr/issues/87)) [primary]
- **Only services that asked for IME APIs get sessions**, and delivery is posted to the service's main looper ([AccessibilityManagerService.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java)). A busy main thread delays `onStartInput`, widening the stale-connection window of row 3. [primary + inference]

### 2.4 Which signals exist after a successful write

| Signal | Who emits it | Caveats | Tag |
|---|---|---|---|
| `TYPE_VIEW_TEXT_CHANGED` with `fromIndex`, `addedCount`, `removedCount`, `beforeText` | [`TextView`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/widget/TextView.java) (its `ChangeWatcher`), Compose ([delegate](https://github.com/androidx/androidx/blob/androidx-main/compose/ui/ui/src/androidMain/kotlin/androidx/compose/ui/platform/AndroidComposeViewAccessibilityDelegateCompat.android.kt)), Chromium ([WebContentsAccessibilityImpl](https://github.com/chromium/chromium/blob/main/content/public/android/java/src/org/chromium/content/browser/accessibility/WebContentsAccessibilityImpl.java)), Flutter ([AccessibilityBridge](https://github.com/flutter/flutter/blob/master/engine/src/flutter/shell/platform/android/io/flutter/view/AccessibilityBridge.java)) | TextView only when the view is focused. Chromium only emits event types that some enabled service subscribed to, so the service must subscribe. Compose apps bundle their own Compose version. Chrome's address bar filters it (§4). Data-sensitive views never deliver it. | [primary] |
| `TYPE_VIEW_TEXT_SELECTION_CHANGED` | same four | High frequency: fires on every caret move while the user types. | [primary] |
| `onUpdateSelection` on the service's `InputMethod` | the editor, via `InputMethodManager.updateSelection` | Arrives on the IME channel with no event subscription. Only forwarded when an IME session is available and the selection really changed. On `main` the wrapper passes `oldSelEnd` twice (`onUpdateSelection(oldSelEnd, oldSelEnd, newSelStart, …)`), so only the `new*` and `candidates*` values are trustworthy. None of the projects below uses it as the success witness. | [primary] |
| Node text read-back | any exposed node | Lag, placeholders, lossy text (§3). | [primary] |
| Connection read-back | the editor behind the session | Precise, but blind to row 8. | [primary] |

---

## 3. What the open-source projects learned

### 3.1 Dictate Keyboard — a verified multi-rung ladder

Files: [DictateAccessibilityService.kt](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/overlay/DictateAccessibilityService.kt) (1,603 lines), [accessibility_service_config.xml](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/res/xml/accessibility_service_config.xml). All [primary].

**Ladder as shipped**

1. Find the target with `findFocus(FOCUS_INPUT)` only, then descend at most 6 levels preferring the child that reports focus. Never search the whole window: that put text into Chrome's address bar ([#310](https://github.com/DevEmperor/DictateKeyboard/issues/310)).
2. If the target does not report focus: `ACTION_FOCUS`, `refresh()`, wait 40 ms. Compose fields refuse `ACTION_SET_TEXT` otherwise ([#156](https://github.com/DevEmperor/DictateKeyboard/issues/156)).
3. Snapshot the whole field through the connection (`getSurroundingText(8192, 8192, 0)`) before writing.
4. **C**, then verify.
5. If there is no node and the verdict is negative: **stop**, do not write again, hand the text to the clipboard. This is the duplicate guard.
6. **S-splice**, rebuilt only around content that was proven (connection content, or an empty node, or a node whose claimed length survives an `ACTION_SET_SELECTION` probe), then verify.
7. **P** (clip marked `EXTRA_IS_SENSITIVE`), verify, and clear the clipboard 400 ms later only when confirmed.
8. Last resort: S-splice around guessed content. Whole sequence retried once after 60 ms.

**Verification (`landedInField`)**: three witnesses, in order — a text-added event since the write in the same window; node text when a node exists; connection text only when there is no node. Poll every 40 ms, up to 250 ms per write, capped at 900 ms for the whole insert. The rule is "only a demonstrably unchanged field counts as a failure", because apps capitalise, trim and reflow what they receive.

**Bug history that produced it**

| Issue | What happened | Fix |
|---|---|---|
| [#156](https://github.com/DevEmperor/DictateKeyboard/issues/156) | Gemini's Compose prompt box swallowed writes; green tick shown over nothing | Focus first; report failures |
| [#161](https://github.com/DevEmperor/DictateKeyboard/issues/161) | Works once, fails on later uses: the connection pointed at an editor the app had discarded (WhatsApp clearing its composer on send; Gemini rebuilding its box) | Refocus + 40 ms, commit first, retry after 60 ms |
| [#276](https://github.com/DevEmperor/DictateKeyboard/issues/276) | Gemini failed "two out of three times"; on Android 13+ the connection step always "won" so fallbacks never ran | led to #277 |
| [#277](https://github.com/DevEmperor/DictateKeyboard/issues/277) | `commitText` returning nothing was being treated as success | Read-back; unchanged = failure. Device test (Galaxy A55, Android 16, SwiftKey): 12 of 12 inserted, insert + verify 9 ms min, 16 ms median, 67 ms max. The negative branch was not device-verified. |
| [#310](https://github.com/DevEmperor/DictateKeyboard/issues/310) | Text went to Chrome's URL bar / Gboard's translate box | No whole-window search. Follow-up commit: Dictate's own Compose settings field read empty 279 ms after a visible write, so `typeViewTextChanged` was added as the independent witness (`addedCount > 0` only, handler stores a timestamp and window id and nothing else) |
| [#314](https://github.com/DevEmperor/DictateKeyboard/issues/314) | Android 11: placeholder prepended ("Message" in Telegram and WhatsApp; "Ask Meta AI or Search" in WhatsApp search, which also reports the caret at 1) | Treat hint-equal text as empty; probe the field's claim instead of trusting its cursor |
| [#443](https://github.com/DevEmperor/DictateKeyboard/issues/443) | Streaming preview: a connection swallowed the final commit in AOSP Messaging | Final commit verified the same way as batch |
| [#465](https://github.com/DevEmperor/DictateKeyboard/issues/465) | Android 17 (vivo): WhatsApp and Google Messages "reconnect their text input twice in a row, a few milliseconds apart"; text sent by a *keyboard* voice button landed 1 time in 5. Same reports in FUTO voice input | Workaround was the floating button; root cause open |
| [#528](https://github.com/DevEmperor/DictateKeyboard/issues/528) (open) | CodeMirror 6 `contenteditable` inside a Capacitor WebView: whole-field read fails; plain `<input>`/`<textarea>` in the same WebView work | none yet |

Also: on Android 12 and below every insert uses the rebuild and paste routes because the connection does not exist. Requiring the focused node itself to be editable "would break dictation in Compose, WebView, and Flutter apps, where focus often lands on a wrapper" ([#415](https://github.com/DevEmperor/DictateKeyboard/issues/415)). Some apps object to any enabled accessibility service, so an app block list must skip node lookups entirely ([#392](https://github.com/DevEmperor/DictateKeyboard/issues/392)). [primary]

### 3.2 Ramble — simple ladder, single late check

Files: [YapBubble.java](https://github.com/rileygramlich/ramble/blob/HEAD/android/app/src/main/java/dev/rileygramlich/yap/YapBubble.java), [bubble.xml](https://github.com/rileygramlich/ramble/blob/HEAD/android/app/src/main/res/xml/bubble.xml). All [primary].

- C first ("works in apps whose boxes ignore the accessibility actions below (Compose, web views)"), then one check after 350 ms: node text contains the payload, or grew by at least its length. With no node it simply trusts the write.
- S-splice only when the field is empty or the cursor is inside; then P; on failure a toast: "Couldn't type into <app>, so it's on the clipboard. Long-press the box to paste."
- Comments record two field facts: a real phone's keyboard "can quietly undo text set from outside", because it keeps its own idea of the word being typed, and Google Messages reporting its placeholder as text ("typing after it gave 'Message hello'").
- "Some apps (web views especially) don't report it to findFocus, so look through each window as well" — the opposite choice to Dictate's #310 fix, and the riskier one.

### 3.3 openWispr — what happens without the commit route

Node-only: `ACTION_SET_TEXT` on the focused editable, else clipboard. All [primary].

- Fails in the ChatGPT app, Samsung browser, Samsung keyboard's AI field and Samsung Notes on an S24 Ultra (Android 16), where the reporter says Wispr Flow works ([#87](https://github.com/RohitAg13/openWispr/issues/87)); ChatGPT app on Pixel 10 Pro, Android 17 ([#103](https://github.com/RohitAg13/openWispr/issues/103)); WeChat ([#98](https://github.com/RohitAg13/openWispr/issues/98)); several "always copying to clipboard" reports (#100, #106, #111).
- Per-app table on a Samsung SM-S938B, Android 16 ([PR #72](https://github.com/RohitAg13/openWispr/pull/72)): Samsung Notes `editable=false ime=true`; Chrome and ChatGPT editable; Claude with no editable node in its tree.
- [#78](https://github.com/RohitAg13/openWispr/issues/78): when insertion fails, the app writes the clipboard and Android 13+ shows its own "Copied" notice, so the failure looks like success. A `Toast` raised from the background service never appeared. Backstop before giving up was about 2.3 s.
- [PR #121](https://github.com/RohitAg13/openWispr/pull/121): `enabled_accessibility_services` stores the component in two spellings; the app thought the service was off and silently used the clipboard.
- [PR #122](https://github.com/RohitAg13/openWispr/pull/122): the clipboard can be written from the background but not read; a snapshot for later restore must be taken by a focused activity.
- [#75](https://github.com/RohitAg13/openWispr/issues/75): a sideloaded update silently revoked the accessibility grant minutes later (One UI, Android 16).

### 3.4 EnviousWispr-Android — "one route, one write" (GPLv3, ideas only)

Files: [design doc for #141](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/blob/HEAD/docs/feature-requests/issue-141-2026-09-13-insertion-cascade.md), [EditorInputSession.kt](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/blob/HEAD/app/src/main/java/com/envi/wispr/paste/EditorInputSession.kt), [PasteAccessibilityService.kt](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/blob/HEAD/app/src/main/java/com/envi/wispr/paste/PasteAccessibilityService.kt). All [primary].

- **Policy.** Pick COMMIT when the input session provably belongs to the pinned field (same window, same node, session started, a generation counter bumped on every `onStartInput`/`onFinishInput` unchanged), else PASTE. Exactly one content write per dictation, then only judge. Three review rounds each found another duplicate-write path in the earlier multi-tier design. Whole-field `ACTION_SET_TEXT` was deleted.
- **Why the old design was wrong** ([#141](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/141)): it said "Copied" on dictations that had landed. Gmail reports the caret as 0/0 before and after every write and ignores `ACTION_SET_SELECTION` (21 logged attempts on a Galaxy S26); its node text is lossy (a rewrite flattened blank lines).
- **Judge.** Read a window around the caret through the connection before and after; verified when the before-side ends with old tail + payload and the after-side is unchanged. Chrome reports `SurroundingText.offset == -1`, so short windows fall back to the node. Polls on a tick (125 ms in the design doc) to a deadline without writing again.
- **Measured.** Chrome textarea, Android 16 emulator: 5 of 5 `route=COMMIT outcome=VERIFIED` in 12–143 ms. Gmail on S26: 4 of 5 verified in 8–172 ms, one hedged on a trailing-space quirk ([PR #143](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/pull/143)).
- **Diagnostics.** One content-free line per insert: `insertion api= route= written= returned= evidence= outcome= attempts= ms= target=`.

**Later app-specific findings (December 2026)**

| Issue | Finding |
|---|---|
| [#668](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/668) | Samsung Notes body (S26 Ultra, Android 17): the input-focused node is a non-editable `ScrollView`; the keyboard is up and a session with a real input type is live. Fix: accept the live session when no editable node is focused (package match + keyboard visible), commit, and never paste on such targets. |
| [#662](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/662) | Claude app 1.261216.19 on S26 Ultra: its box is an editable `EditText`, not data-sensitive; `route=COMMIT outcome=VERIFIED`. The bug was discovery: the keyboard moved into the box without a focus event. Fix: also trigger discovery on `onStartInput`; bubble then appeared in 118–271 ms, 15 of 15. |
| [#495](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/495) | Chrome address bar (S26): words landed first try, but the judge retried 20 times for 2.5 s and ended `UNVERIFIED`, 6 of 6, adding 2.5 s to every take. The bar trims the trailing space. Fixed by judging against what the bar kept: `evidence=NODE outcome=VERIFIED attempts=1` in Chrome and Brave. No text-changed event reaches the service from the bar. |
| [#606](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/606) | DuckDuckGo: showing the app's own stop window ends the WebView's input session and it does not restart until the user taps, so web boxes go by PASTE (node-verified). The address bar loses focus and gets nothing; a refocus mechanism was built and removed because it could paste into a field the user had left. |
| [#604](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/604) | Samsung Internet page fields expose no web nodes at all (focused node is a plain `FrameLayout`); Chrome, Brave and DuckDuckGo expose the same page's fields. Clipboard only, by decision. (Filed before the #668 session tier existed; whether that tier now covers it is not recorded.) |
| [#603](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/603) | Gmail compose opened from a `mailto:` link: the window's root was null at start, so no target could be pinned. A late pin was rejected twice in review because nothing ties a late-found node to the field the dictation started in. Clipboard only. |
| [#622](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/622) (open) | The accessibility switch goes off in the field: 14 of 89 installs (later reading 21 of 99, 43 losses, 36 recovered, half within 4 hours). Samsung 19% vs others 11%, not shown to be significant. Most were orderly stops, cause unknown. While off, text goes to the clipboard. Each re-enable re-triggers Android's full-access warning. |

**Closed-source apps.** Third-party write-ups about how Wispr Flow inserts text exist. They are unverified and were not used for the design; Wispr's own help pages (§3.6) are the source used here for its behaviour.

### 3.5 Other trackers

- **VoiceX** [#2](https://github.com/saad-git-007/voicex-offline-voice-typing-android/issues/2) (open): on Android 16 the Claude app's field "accepted neither PASTE nor SET_TEXT"; the app shows "Copied (couldn't paste here)". Commit route not tried. [primary]
- **WonderWhisper** [#1](https://github.com/dkapo88/WonderWhisper/issues/1) (open): dictating into Termux on a Galaxy S23+ (Android 16): direct insertion failed, every paste method failed, the transcript plus a trailing newline was left on the clipboard, and the user's previous clip was lost because the background read returned null and was treated as "empty". [primary]
- **notune** [#126](https://github.com/notune/android_transcribe_app/issues/126): `ACTION_SET_TEXT`/`ACTION_PASTE` claimed to insert at the cursor in Telegram, Signal and Messages on a Pixel 7, Android 16. [primary]
- **flo** [#2](https://github.com/zackify/flo/issues/2) (open): proposes C to avoid the Android 13 clipboard notice; claims it works in Google Keep, Telegram and search fields. [primary]
- **dsh-Go** [#102](https://github.com/ccch1mneyyy/dsh-Go/issues/102) (open): WeChat reports "0 items" in its accessibility tree; C is proposed but nobody reports testing it there. [primary]
- **ramblr** [#156](https://github.com/trevornk/ramblr/issues/156): banking and UPI apps are reported to detect any enabled accessibility service and to require it to be switched off; that is a detection problem, not an insertion problem. Its `flagInputMethodEditor` spike was planned but never device-verified in the thread. [primary]
- **voxdroid** [#100](https://github.com/iteramen/voxdroid/issues/100): from source, `commitText("\n")` ends in a plain text replace ([BaseInputConnection](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/view/inputmethod/BaseInputConnection.java)) and never reaches the editor action, so a line break should not send a chat message. Left untested on WhatsApp and Telegram. [primary for the source reading; device result missing]
- Of 217 GitHub issues that mention Wispr Flow and Android, only the first page of results, and of a narrower search on insertion terms, was read. Most ask for a similar bubble in another project and say nothing about insertion. [primary]

### 3.6 Wispr Flow's own published behaviour

All [search-extract] from docs.wisprflow.ai result summaries; I could not open the pages.

- When insertion fails **or cannot be confirmed**, Flow copies the dictation to the clipboard labelled "Wispr Flow", shows "Text copied to clipboard" when notifications are allowed, and offers a bubble copy button for about 5 seconds. ([messaging-apps article](https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack))
- "Some apps report a paste failure even though the text landed", so users are told to check the field before pasting to avoid duplicates. A stalled app can leave text on the clipboard "rather than risk a late duplicate".
- Flow refuses to insert into an app that is neither where dictation started nor the current foreground app.
- Clipboard fallback is documented for non-editable fields, unfinished insertion, and fields holding more than 100,000 characters. ([known limitations](https://docs.wisprflow.ai/articles/4048537120-what-to-expect-from-flow-accuracy-and-known-limitations))
- Notification reply boxes and browser address bars are listed as supported, but "Chrome's address bar can reject dictated text even when the bubble appears", and custom reply interfaces or non-standard address bars may not work. Address-bar text is not read as context because URLs can hold session tokens. ([article](https://docs.wisprflow.ai/articles/5090227041-dictating-in-notification-reply-boxes-and-browser-address-bars))
- The retry button can end with "Failed to paste text. It is still on your clipboard." Android 13 or later is required.

So Wispr Flow's documentation describes the same three outcomes this report recommends (landed, failed, unconfirmed) and the same duplicate worry. [inference]

---

## 4. App-compatibility matrix

"Works" means evidence that the rung delivered text. Where no one tested, the cell says so.

| App class | Rung that works | Known failure modes | Fix or handling | Trustworthy signal |
|---|---|---|---|---|
| **Native `EditText`** (Messages, Telegram, Signal, WhatsApp, Keep) | **C** — Dictate 12/12 (A55, Android 16); EnviousWispr in WhatsApp and Messages. P and S also work (notune). [primary] | Connection bound to a discarded editor after the app clears its composer (#161). Placeholder returned as text on node routes (WhatsApp, Telegram, Google Messages). Keyboard undoing text set from outside. AOSP Messaging swallowing a streamed final commit (#443). | Commit, never splice. Treat hint-equal text as empty. Verify the final commit even after streaming. | Text-changed event (TextView emits it for the focused view), then node. |
| **Compose `TextField`** (Gemini, many new apps) | **C** when the field holds focus. [primary] | Field refuses node actions unless focused (#156). Box rebuilt after submit leaves a stale session (#161, #276). Node text lags 279–300 ms, sometimes seconds. | `ACTION_FOCUS` + ~40 ms settle. Re-pin on every `onStartInput`. Do not fail on node read alone. | Text-changed event (Compose computes `addedCount` by diffing); connection window. |
| **WebView / Chrome page fields** | **C** — 5/5 verified in a Chrome textarea (Android 16 emulator). **P** where the session has ended (DuckDuckGo). [primary] | `findFocus` from the root can return a different node than the pinned editor. `getSurroundingText` reports offset −1 and can return null. `contenteditable`/CodeMirror 6 whole-field reads fail (#528). The WebView session can end when an overlay window takes focus and not restart until a tap. `ACTION_SET_TEXT` replaces the entire value and moves the caret to the end (Chromium source). Samsung Internet exposes no page nodes. | Pin the node at dictation start and keep it. Never S on web content. Keep the bubble window non-focusable so it cannot end the session. Fall to P, then H. | Node delta for short fields; text-changed event (Chromium emits it only if subscribed). |
| **React Native** | **C** expected; RN's `TextInput` is a native `EditText` subclass. [background + inference] | None found in any tracker read. A controlled input that rewrites its text from JS invalidates the session, which cancels calls still in flight (§2.2 row 2). [inference] | Treat as native; rely on the barrier read to detect a dropped call. | As native. **Not device-verified.** |
| **Flutter** | **C** expected through Flutter's standard input connection; the engine bridge also implements `ACTION_SET_TEXT` and `ACTION_PASTE`. [primary for the bridge source; inference for C] | Focus often lands on a wrapper node (Dictate #415). No field reports found either way. | Session-based targeting rather than "focused node is editable". | Text-changed event (the bridge emits it for the focused field). **Not device-verified.** |
| **Google Docs** | **Unknown.** No source or issue evidence found in 37 search hits. Wispr documents a clipboard fallback for "large or complex app screens" and for fields over 100,000 characters. [search-extract] | By analogy with Gmail and Samsung Notes: caret reported as 0/0, lossy node text, focused node not editable. [inference] | C or C-session only; never S (it would rewrite the document); judge with a small connection window, not a whole-field read. | Connection window. **Must be device-tested before any claim.** |
| **Rich native editors** (Gmail compose, Samsung Notes) | **C** in Gmail (4/5 verified, 8–172 ms, S26). **C-session** in Samsung Notes' canvas body. [primary] | Gmail: caret always 0/0, ignores `ACTION_SET_SELECTION`, node text flattens whitespace. Notes: focused node is a non-editable `ScrollView`. Gmail from a `mailto:` link: window root null at start, nothing to pin. | Session tier with package match + visible keyboard. No paste on canvas pins. Rootless window: H. | Connection window. |
| **Terminal apps** (Termux) | **C probably delivers**: Termux builds a `BaseInputConnection` whose `commitText` forwards the text to the terminal and then clears its buffer ([TerminalView.java](https://github.com/termux/termux-app/blob/master/terminal-view/src/main/java/com/termux/view/TerminalView.java)). [primary for the source; inference for the result] Node routes fail (WonderWhisper #1). [primary] | Read-back is always empty by construction, so nothing can be proven. Input type is `TYPE_NULL`, which a "real input type" session rule would reject. The view is not an editable node. A newline in the payload would execute the command line. | Opt-in "terminal" profile: blind commit, strip newlines, no auto-enter, outcome shown as "sent, not verifiable". | None. **Not device-verified.** |
| **Games / self-drawn UIs** (Unity, WeChat-style) | **Unknown; often only H.** WeChat exposes "0 items" (dsh-Go #102) and openWispr falls to the clipboard there (#98). [primary] | No nodes to pin or read. If the view supplies no input connection, the accessibility route sees no session at all (§2.2 row 1). | C-session if and only if a session with the foreground package is live; otherwise H. | Connection window at best. **Not device-verified.** |
| **Hardened apps** (banking, some AI chat apps) | **C** where a session exists: Claude verified (EnviousWispr #662) while node actions were refused there (VoiceX #2). [primary] | Nodes hidden as data-sensitive (Android 14+). Some apps refuse to run with any accessibility service enabled. | Commit-first; per-app block list that skips node lookups entirely. | Connection window; events may be withheld. |
| **Notification reply boxes** | **C expected**: SystemUI's reply field is a real `EditText` subclass that requests focus and shows the keyboard itself ([RemoteInputView.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/packages/SystemUI/src/com/android/systemui/statusbar/policy/RemoteInputView.java)). [primary for the source; inference for C] Wispr lists these as supported, with custom reply UIs excepted. [search-extract] | The owning package is `com.android.systemui`, not the messaging app, so per-app styles and block lists keyed on package pick the wrong profile. OEM shades differ. | Treat SystemUI as its own context ("reply"). | As native. **Not device-verified.** |
| **Browser address bar** | **C** — lands first try in Chrome and Brave; Samsung Internet's bar verifies and behaves normally. [primary] | Chrome's bar trims the trailing space and may rewrite text, so an exact-match judge spins for seconds (#495). It filters text-changed and selection-changed events except those its autocomplete model synthesises ([AutocompleteEditText.java](https://github.com/chromium/chromium/blob/main/chrome/browser/ui/android/omnibox/java/src/org/chromium/chrome/browser/omnibox/AutocompleteEditText.java)). DuckDuckGo's bar loses focus when an overlay opens. A whole-window search can target the bar by mistake (#310). Wispr: "can reject dictated text". [search-extract] | Judge by "field changed", tolerate trimmed whitespace. Never refocus on a guess. Do not read the bar's text as context. | Node read. Not the event. |
| **Keyboard-owned fields** (Gboard translate, Samsung keyboard AI) | **None.** [primary] | No input focus is possible in an IME window. | Hide the bubble or go straight to H. | — |

---

## 5. Recommended ladder

This refines report 08's ladder (commit → paste → set-text splice → per-character key events → hold). Everything in this section is [inference] built on the evidence above.

**Step 0 — Pin at the start of dictation, not at the end.** Record window id, package, the focused node if any, the input-session generation, and `EditorInfo` (package, input type, field id). Take the pin from `findFocus(FOCUS_INPUT)` and `onStartInput`, never from a whole-window search.

**Step 1 — Commit (C).** Preconditions: session started with a non-null connection; its `EditorInfo.packageName` equals the pinned package; the pinned window is still the focused window; generation unchanged, or changed and re-pinned within the same window. Before writing, read a small window around the caret off the main thread. Write once.

**Step 2 — Judge (§6).** Three outcomes, not two:

- **VERIFIED**: any one positive witness.
- **FAILED**: a barrier read returned non-null and shows the field byte-identical, no text-added event arrived, and the node (if any) is unchanged. Only this outcome permits another write.
- **UNPROVEN**: anything else (null reads, no node, terminal-style editors, time-out).

**Step 3 — Paste (P)**, only after FAILED or when Step 1's preconditions were not met but a pinned node exists. Verify by node or event. Clear the clip only after confirmation.

**Step 4 — Set-text into a proven-empty field (S-empty)**, only after P is FAILED. Never splice a non-empty field: placeholders get prepended, whitespace gets flattened, and web fields lose their caret.

**Step 5 — Session-only commit (C-session)** when there is no editable node at all: live session, package match, soft keyboard visible. No paste fallback behind it.

**Step 6 — Hold (H).** Keep the text, offer one-tap paste (§8).

**Rules that cut across steps**

- **At most one unverifiable write per dictation.** An UNPROVEN outcome ends the ladder.
- **Never move focus to make a write possible** beyond re-focusing the pinned node itself.
- **Per-character `sendKeyEvent` is dropped from the default ladder.** No project I read uses it for text, and nothing shows it reaching fields that commit does not. Keep it only as an experiment for terminals.
- **Per-app profile** (learned on device, shipped as data): preferred rung, judge type (exact, changed-only, none), newline policy, block flag.

Dictate's multi-rung design and EnviousWispr's single-write design disagree on how many writes are allowed. The three-outcome judge reconciles them: Dictate's later rungs run only on FAILED, and EnviousWispr's "judge, do not rewrite" applies to UNPROVEN.

---

## 6. Which success signal to trust, and for how long

**Ranking**

1. **Text-added event** (`TYPE_VIEW_TEXT_CHANGED`, `addedCount > 0`, same window id, timestamp after the write). Independent of both the route and the node cache. Positive-only: its absence proves nothing (address bar, data-sensitive views, unfocused views). [primary for behaviour; inference for ranking]
2. **Connection window delta**, when session identity is pinned by a generation counter. Precise to the character and fast. Blind to "right connection, wrong editor" unless identity was checked. [primary]
3. **Node text delta.** Needed for Chrome (offset −1) and address bars. Can lag hundreds of milliseconds in Compose, so it is a weak negative. [primary]
4. **`onUpdateSelection`** advancing by roughly the payload length. Free on the IME channel and unused by every project read; worth prototyping as a fourth positive witness. [inference]

Use "changed", not "equals what we sent": apps capitalise, trim and reflow. Use an exact-suffix check only on the connection window, with tolerance for one trimmed trailing space. [primary: Dictate #277, EnviousWispr #495]

**Observed timings**

| Measurement | Value | Source |
|---|---|---|
| Insert + verify, native field | 9 / 16 / 67 ms (min / median / max), n=12 | Dictate #277 |
| Verified commit, Gmail on S26 | 8–172 ms, n=4 | EnviousWispr PR #143 |
| Verified commit, Chrome textarea (emulator) | 12–143 ms, n=5 | EnviousWispr PR #143 |
| Compose node still stale after a landed write | 279–300 ms, sometimes seconds | Dictate #310 follow-up |
| Dictate's windows | poll 40 ms; 250 ms per write; 900 ms total; retry after 60 ms; focus settle 40 ms | source |
| Ramble's window | one check at 350 ms | source |
| EnviousWispr's old deadline | 2.5 s, felt as "insert 2.5 s" on every take | #495 |
| Returning editor exposed after a window event | 1–2 s (bubble retries at 250, 750, 2250 ms) | EnviousWispr PR #143 |

**Recommended windows** [inference]

- **0–300 ms, active phase**: poll every 40 ms for any positive witness; issue one barrier read. Covers every measured success (max 172 ms) with margin.
- **At 300 ms**: decide FAILED only on the strict rule in §5. Otherwise continue.
- **300–1000 ms, passive phase**: no writes; keep listening for the event and re-read the node at ~500 and ~1000 ms to absorb Compose lag.
- **After 1000 ms**: UNPROVEN.
- The user-visible "done" state must not wait for the passive phase. Show a neutral "sent" at once and upgrade it to a tick, or to the paste chip, when the verdict arrives.

---

## 7. Minimal event subscription that avoids jank

**What the four projects subscribe to** [primary]

| Project | Event types | `notificationTimeout` |
|---|---|---|
| Ramble | focused, clicked, window-state, windows-changed | 100 ms |
| EnviousWispr | the same four; adds text-changed only while watching an edit, and content-changed only in a temporary mode, by replacing `serviceInfo` at runtime | 50 ms |
| openWispr | config file not read; PR #72 adds windows-changed (needed to notice keyboard dismissal) with a 120 ms debounce | not read |
| Dictate | the same four + text-selection-changed (debounced 150 ms) + text-changed (timestamp-only handler) | 0 |

Nobody subscribes to `typeWindowContentChanged` permanently. Dictate removed it after measuring visible typing lag: it fires on every keystroke and each one triggered a full node fetch. [primary]

**Recommendation** [inference]

- Events: `typeViewFocused | typeViewClicked | typeWindowStateChanged | typeWindowsChanged | typeViewTextChanged`.
- Flags: `flagRetrieveInteractiveWindows | flagInputMethodEditor`, plus `flagReportViewIds` for per-app profiles. `isAccessibilityTool="false"`.
- `notificationTimeout="0"`, with coalescing done in the service, so the text-changed witness is not delayed.
- The text-changed handler does three assignments (time, window id, added count) and returns. No node access, ever.
- Skip `typeViewTextSelectionChanged`; take caret and composing state from `onUpdateSelection`.
- Keep text-changed subscribed statically rather than toggling it per dictation: Chromium decides which events to emit from the set of enabled services' subscriptions, and how quickly it reacts to a runtime change is unmeasured.
- In handlers: ignore your own windows' changes for ~500 ms, ignore geometry-only window changes, debounce discovery by ~120–150 ms, never walk a tree deeper than a few levels, and do all reads off the main thread.
- Trigger field discovery from `onStartInput` as well as from focus events; the Claude-app bug was a keyboard that moved without a focus event.
- If runtime `serviceInfo` replacement is ever used, set `flagInputMethodEditor` there too or the IME channel is lost.

---

## 8. The fallback when nothing can be proven

**What others show** — Ramble: "Couldn't type into <app>, so it's on the clipboard. Long-press the box to paste." VoiceX: "Copied (couldn't paste here)". EnviousWispr: "Copied. Press and hold, then tap Paste." versus the hedged "Copied too, if it did not arrive. Press and hold, then tap Paste." openWispr: a clipboard mark on the bubble for 2.6 s. [primary] Wispr: "Text copied to clipboard" plus a 5-second copy button and a retry that can end in "Failed to paste text. It is still on your clipboard." [search-extract]

**Traps already hit by others** [primary]

- Android 13+ announces every clipboard write with its own "Copied" notice, which reads as success.
- A `Toast` from a background service may never show; use the app's own overlay.
- Writing the clipboard destroys the user's clip, and it cannot be restored from the background.
- Saying "Copied" when the text did land is its own bug (EnviousWispr #141).
- A stray trailing newline on the clip executes or sends when pasted into a terminal or chat.

**Recommended behaviour** [inference]

| Verdict | Clipboard | What the user sees |
|---|---|---|
| VERIFIED | untouched | quiet tick |
| FAILED | written (marked sensitive, no trailing newline) | "Copied — tap to paste". The tap is a user-initiated paste into whatever field is focused now, then verified again. |
| UNPROVEN | **untouched** | "Sent. Not there? Tap to paste." The chip stays ~8 s; tapping it copies and pastes. |
| Service not bound | n/a | Told **before** recording starts, with a one-tap route to re-enable. |

Every dictation is also in History regardless of verdict, so text is never lost even if the chip is missed. Leaving the clipboard alone on UNPROVEN avoids both the misleading system notice and the duplicate-paste invitation.

---

## Design implications for Just Talk

1. **Replace the "commit works everywhere, read-back catches failures" assumption** in reports 06 and 08 with a three-outcome model: VERIFIED, FAILED, UNPROVEN. Design the UI states and the History entry around all three.
2. **Commit-first with pinned identity.** Pin window, package, node and session generation when dictation starts; bump the generation on every `onStartInput`/`onFinishInput`; refuse to write when identity cannot be re-established. This is what stops text landing in the wrong field.
3. **Independent verification is mandatory.** Subscribe to `typeViewTextChanged` with a three-assignment handler and use it as the first witness; add the connection window and node as second and third. Prototype `onUpdateSelection` as a fourth.
4. **One unverifiable write, ever.** A second write needs proof of non-arrival. This single rule prevents the duplicate class of bugs that both mature projects spent multiple review rounds on.
5. **Drop whole-field `ACTION_SET_TEXT` splicing.** Keep set-text for proven-empty fields only. If the minimum is Android 13, the pre-13 rebuild path and its placeholder bugs disappear entirely.
6. **Keep the bubble and any "stop" surface non-focusable.** A focusable overlay ended a WebView's input session and forced the paste route.
7. **Ship per-app profiles as data**: preferred rung, judge type, newline policy, block flag. Seed them from the matrix in §4 and expose them in settings, which fits the product's customisability goal.
8. **Special contexts need their own handling**: terminals (blind commit, newline stripped, never auto-enter), address bars (changed-only judge, no context read), notification replies (package is SystemUI), keyboard-owned fields (no bubble).
9. **Verification must not cost latency.** Show "sent" immediately; let the verdict upgrade it. A 2.5-second judge was experienced as a 2.5-second-slower product.
10. **Treat the accessibility grant as perishable.** Track real bound state from lifecycle callbacks, not the settings string; compare both component spellings; check before recording; give a one-tap repair. Expect roughly one install in five to lose the grant at some point.
11. **Content-free insert telemetry** from day one: `api, route, evidence, outcome, attempts, ms, target package`, never the text. Without it none of the bugs in §3 would have been diagnosable.
12. **Build a debug-only insertion rig** (a broadcast that injects a fixed string through the real service). Instrumentation cannot hold a bound accessibility service, and both Ramble and EnviousWispr needed such a rig to test at all.
13. **Publish an honest compatibility page.** Wispr's help centre already covers address bars, complex screens and unconfirmed inserts. Stating per-app status plainly, with the paste chip as the guaranteed floor, is a clear answer to "text silently lost".

---

## Unresolved

1. **Google Docs**: no source, issue or documentation evidence for any rung. Needs a device test of commit, session-only commit and paste in the Docs app (and Sheets cells).
2. **Flutter and React Native**: source says commit and the text-changed witness should work; no field report confirms it.
3. **Terminals**: Termux's source implies a blind commit delivers; unverified on a device, and other terminal apps were not read.
4. **Games and Unity/Unreal text input, WeChat-style self-drawn UIs**: whether a usable input session exists is untested.
5. **Notification reply boxes**: SystemUI's field is a normal editor in AOSP; OEM shades (One UI, HyperOS, OriginOS) and bubble gating over the shade are untested.
6. **Hardware keyboard sessions**: code reading says sessions still start; nobody tested commit with a physical keyboard attached, or bubble discovery when no soft keyboard shows.
7. **Android 17 double reconnect** (Dictate #465): proven to drop text sent by a keyboard; its effect on the accessibility commit route is unknown and directly relevant to §2.2 rows 2–3.
8. **The barrier-read idea** (§2.2) rests on handler ordering that I read in source but did not test; Chromium's threaded connection may break it.
9. **`onUpdateSelection` as a witness**: unused by every project read; reliability across Compose, Chromium and Flutter is unknown, and the `oldSelStart` argument is wrong on AOSP `main`.
10. **Samsung Internet page fields**: no nodes are exposed; whether a session-only commit lands there was never tried.
11. **Dictate's negative branch** (a proven-unchanged field triggering the next rung) was never device-verified by its author; false-FAILED rates are unknown.
12. **Text-changed events from password or data-sensitive fields**: filtered for non-tool services by source reading; not confirmed on a device, and irrelevant if Just Talk refuses those fields.
13. **Why accessibility grants switch off** in the field (EnviousWispr #622) is still open upstream; its two-week telemetry report was due after this research date.
14. **Line breaks in chat apps**: source reading says a committed newline does not send; WhatsApp and Telegram with "Enter is send" were left untested upstream.
15. **Wispr help-centre statements** are search extracts only; exact wording and current validity could not be checked.
