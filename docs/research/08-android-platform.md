# Track 08 — Android platform feasibility and policy (Android 13–17)

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

*Research date: 2026-12-23. Scope: what the Android platform and Google Play actually allow for a floating "talk anywhere" dictation product ("Just Talk"), and what that means for the architecture.*

*Second-pass fact-check applied 2026-12-23: statements that were wrong, misattributed or unsupported have been corrected in place (look for "second pass"); the full list of checks is in the "Verification log" at the end of this file.*

## How to read this document

Every non-obvious claim carries a tag and a link.

| Tag | Meaning |
|---|---|
| **[primary]** | AOSP source code or a first-party repo, read directly, or official Android documentation (developer.android.com). The second pass could see that site only as search excerpts, so re-read a page before relying on its exact wording. |
| **[primary·snippet]** | A primary page seen only as a search-engine excerpt, because the page could not be opened directly for this report (support.google.com, developers.google.com, source.android.com, play.google.com, docs.wisprflow.ai). Treat as *probably right, re-read before relying on the exact wording*. |
| **[secondary]** | Press, forum, third-party repo, community knowledge base. |
| **[inference]** | Reasoning from the cited facts. Needs an on-device test before it becomes a design commitment. |
| **[background]** | Stated from general Android engineering knowledge without a page read for this report. A link is given where one exists so it can be checked. All such items are repeated in "Open questions". |

AOSP citations are to the `android16-qpr1-release` branch of the public GitHub mirror, the newest branch that was readable (no Android 17 source could be read — see "Open questions"). `frameworks/av` and the Permission mainline module were read through the LineageOS `lineage-23.0` mirrors (Android 16-based), which track AOSP for these files.

---

## 0. Bottom line

1. **The whole product can be built on one AccessibilityService plus a microphone foreground service — without being the keyboard and without the "Display over other apps" permission.** Since Android 13 an accessibility service that sets `FLAG_INPUT_METHOD_EDITOR` receives the *same* `startInput` signal as the keyboard and gets an `InputConnection`-like object with `commitText`, `deleteSurroundingText`, `getSurroundingText`, `setSelection`, `sendKeyEvent` and `performEditorAction` **[primary]** ([InputMethod][ref-inputmethod], [AccessibilityInputConnection][ref-aic]). It can draw `TYPE_ACCESSIBILITY_OVERLAY` windows, which are *trusted* (touches pass through them, system dialogs do not hide them) and sit above the keyboard **[primary]** ([LayoutParams][ref-lp], [InputMonitor.java][aosp-inputmonitor], [WindowManagerPolicy.java][aosp-wmp]).
2. **That is one fewer special permission than Wispr Flow or Typeless ask for.** Wispr's documented setup is overlay + accessibility + microphone **[secondary]** ([Wispr field guide][wfg], an unofficial compilation of Wispr's help centre). Typeless also uses the overlay permission: a third-party design note describes its setup as granting "Show over other apps", "Accessibility access" and "Background access" **[secondary]** ([hex #2730][hex-2730]), and a third-party app listing for Typeless 2.13.0 shows `SYSTEM_ALERT_WINDOW` **[secondary, seen via search excerpt; not linked]**. Just Talk can ship the bubble with accessibility + microphone (+ notifications). The same no-overlay-permission approach (`TYPE_ACCESSIBILITY_OVERLAY`) is independently proposed in [hex #2730][hex-2730], so it is a sound choice rather than a unique one.
3. **Direct insertion can work in essentially every app that accepts a normal keyboard**, without per-app work. Wispr documents direct insertion for a named set of apps (11 messaging/mail apps, plus the Google search box, notification reply boxes and browser address bars) and says that where insertion fails or "cannot be verified" the text is left on the clipboard to paste manually **[secondary]** ([field guide][wfg] chapters 6 and 24; Wispr's ["Reliable text insertion…" article][wispr-insert] via search excerpt). The published list is introduced with "including", so it is not a strict allowlist, and Wispr does not publish how often other apps fall back *(second pass: the first draft overstated this as "only ~11 apps")*. In the app process an accessibility `commitText` runs on the very `InputConnection` the editor hands to the keyboard **[primary]** ([RemoteInputConnectionImpl.java][aosp-rici]), so it needs no per-app support in principle; real-world coverage is still an **[inference]** until the app-compat list is tested. "Essentially every app" is too strong: `commitText` is the widest route, but the app side can drop the call silently in at least seven situations, and terminals, self-drawn screens and windows without a readable root cannot be verified at all (addendum 14 §2, §4) *(corrected 2026-12-24, addendum 14)*.
4. **The largest risks are policy and survival, not capability**: (a) Google Play's Accessibility API policy and the `isAccessibilityTool` decision; (b) Android 17 Advanced Protection Mode, which blocks accessibility services that are not declared accessibility tools — listed by Google as "Accessibility Protection" **[primary·snippet]** ([Google blog, 1 Oct 2026][g-apm]) and reproduced hands-on on Android 17 Beta 2 by Android Authority **[secondary]** ([Android Authority][aa-apm], [The Hacker News, Mar 2026][thn-mar]); (c) OEM task killers — any *force stop* silently removes the service from the enabled list **[primary]** ([AccessibilityManagerService.java][aosp-ams]); (d) sideload friction (restricted settings / Enhanced Confirmation Mode / Play Protect / developer verification).
5. **The accessibility `InputConnection` has no composing-text API** — nine methods only **[primary]** ([AccessibilityInputConnection][ref-aic]). Live "streaming" text must be shown in the overlay, or emulated with commit + delete. A real keyboard (`InputMethodService`) is the only surface with true composing text, so Just Talk should *also* ship an optional voice keyboard.
6. **Google's on-device GenAI (ML Kit GenAI / Gemini Nano) is foreground-only**: inference is permitted only while the calling app is the top foreground application, and background calls "including using a foreground service" return `ErrorCode.BACKGROUND_USE_BLOCKED` **[primary·snippet]** ([ML Kit GenAI overview][mlkit-genai]; same reading in the third-party [android-on-device-ai notes][mlkit-notes]) — so it cannot power a bubble that runs while another app is on top. Measured from an input method too: on a Galaxy S25 Ultra (Android 16) a rewriting call from a visible keyboard was refused in 13 ms, by one developer's report *(corrected 2026-12-24, addendum 15)* (whether the Speech Recognition API's Basic mode is gated the same way is unverified). Offline dictation needs a bundled model (or the platform `SpeechRecognizer` on-device service as a free fallback).

---

## 1. Detecting a focused editable field system-wide

### 1.1 The signals available

| Signal | API (level) | What it tells you | Caveats |
|---|---|---|---|
| **`InputMethod.onStartInput(EditorInfo, restarting)` / `onFinishInput()`** | Accessibility IME API (33) | Exactly what the keyboard is told: an editor with an input connection just took focus. `EditorInfo` carries `inputType`, `imeOptions`, `packageName`, `fieldId`, hint/label, initial selection. | Only if the service sets `FLAG_INPUT_METHOD_EDITOR`; `getInputMethod()` "will return null if the accessibility service doesn't set the FLAG_INPUT_METHOD_EDITOR flag or the system doesn't call onCreateInputMethod()" **[primary]** ([AccessibilityService][ref-a11yservice]). Fields with no `InputConnection` never fire it. |
| `AccessibilityEvent.TYPE_VIEW_FOCUSED`, `TYPE_WINDOW_STATE_CHANGED`, `TYPE_WINDOWS_CHANGED`, `TYPE_VIEW_TEXT_SELECTION_CHANGED` | 4 / 4 / 21 / 14 **[background]** | Focus moved, a window appeared, selection moved. | `TYPE_WINDOWS_CHANGED` and `getWindows()` only work with `FLAG_RETRIEVE_INTERACTIVE_WINDOWS` **[primary]** ([AccessibilityServiceInfo][ref-a11yinfo]). Events are throttled by `notificationTimeout` and are noisy in WebViews. |
| **`findFocus(AccessibilityNodeInfo.FOCUS_INPUT)`** | 21 | The node with input focus; "The search is performed across all windows" when the service can retrieve interactive windows **[primary]** ([AccessibilityService][ref-a11yservice]). | Does not find input focus inside hierarchies embedded with `SurfaceView.setChildSurfacePackage`; the docs suggest "you could traverse all the nodes" **[primary]** (same page). |
| `AccessibilityNodeInfo.isEditable()`, `isPassword()`, `isMultiLine()`, `getInputType()`, `getHintText()`, `isShowingHintText()`, `getTextSelectionStart/End()`, `getMaxTextLength()` | 18–26 **[background]** | What kind of field it is. | Web/Flutter/Compose fill these with varying fidelity (§1.3). |
| **IME window visible**: a window with `AccessibilityWindowInfo.getType() == TYPE_INPUT_METHOD` in `getWindows()` | 21 | The soft keyboard (or its suggestion strip) is on screen; `getBoundsInScreen()` / `getRegionInScreen()` give its top edge **[primary]** ([AccessibilityWindowInfo][ref-window]). | Absent with a hardware keyboard, with `SHOW_MODE_HIDDEN`, and in apps that suppress the IME. |
| Field and caret geometry: `getBoundsInScreen()`, `getBoundsInWindow()` (34), `EXTRA_DATA_TEXT_CHARACTER_LOCATION_KEY` via `refreshWithExtraData` (26) | 14 / 34 / 26 | Where the field is, and the screen rectangle of individual characters (→ caret position). | Character-location arg length capped (20 000, API 31); off-screen characters return null rects **[primary]** ([AccessibilityNodeInfo][ref-node]). The accessibility `InputConnection` has **no** `requestCursorUpdates`, so node extra-data is the only caret source. |
| `getWindowsOnAllDisplays()` | 30 | Per-display window lists keyed by display id **[primary]** ([AccessibilityService][ref-a11yservice]). | Needed for external displays / desktop mode. |

### 1.2 Recommended detection logic

Use **`onStartInput` as the trigger and the node tree as enrichment**, not the other way round:

1. `onStartInput(editorInfo, restarting)` → an editor is live. Classify from `EditorInfo` first (it is cheap and already local): `inputType` class/variation (password variants, number, phone, URI, email, multi-line), `imeOptions` action (send/search/go/done), `packageName`.
2. In parallel, `findFocus(FOCUS_INPUT)` → bounds for bubble anchoring, `isPassword()`, hint text, existing text, selection.
3. Watch `getWindows()` for `TYPE_INPUT_METHOD` to learn the keyboard's top edge and re-anchor the bubble.
4. `onFinishInput()` / focus loss / window change → hide or dock.

**Why this differs from Wispr's documented approach.** According to the field guide, Wispr's bubble shows up "as soon as the keyboard starts opening" and by default does not appear when an external keyboard is in use or the soft keyboard is collapsed (an optional setting has lifted this since about August 2026, *(corrected 2026-12-24, addendum 13)*) **[secondary]** ([field guide][wfg]); the Play listing describes the accessibility use as "detecting text fields" / in older copies "Detecting keyboard visibility: showing or hiding the Flow bubble based on whether the on-screen keyboard is open" **[primary·snippet]** ([Play listing][wispr-play]). Keying on IME-window visibility fails with Bluetooth keyboards, tablets with keyboard covers, DeX and desktop windowing. In AOSP, the accessibility IME session is started from the regular IME `startInput` pipeline — `InputMethodManagerService.attachNewAccessibilityLocked` calls `AccessibilityManagerInternal.get().startInput(...)` with the same `EditorInfo`, with the comment "We don't start input when session for a11y is created. We start input when input method start input" **[primary]** ([InputMethodManagerService.java][aosp-imms]). So `onStartInput` should fire whenever an editor is focused, whether or not a soft keyboard is drawn **[inference — verify with a hardware keyboard attached]**. One source-level caveat found in the second pass: if a device sets `config_preventImeStartupUnlessTextEditor` (default `false` in AOSP; OEM builds can enable it), `startInputUncheckedLocked` returns `NO_EDITOR` *before* the accessibility attach when no soft-keyboard show was requested for the window (`shouldPreventImeStartupLocked`) **[primary]** ([InputMethodManagerService.java][aosp-imms], [config.xml][aosp-config]). On such builds a field focused with a hardware keyboard might not produce `onStartInput`, so keep `TYPE_VIEW_FOCUSED` + `findFocus(FOCUS_INPUT)` as a second trigger rather than relying on `onStartInput` alone.

### 1.3 Framework-specific caveats

| Target | What the accessibility tree gives | Evidence | Practical consequence |
|---|---|---|---|
| Native `EditText` (Views), React Native `TextInput` | Full: editable, password, selection, `ACTION_SET_TEXT`, `ACTION_PASTE`, `ACTION_SET_SELECTION`, real `InputConnection`. RN renders a native `EditText` **[background]**. | [AccessibilityNodeInfo][ref-node] **[primary]** | Everything works. |
| Jetpack Compose `TextField` / `BasicTextField` | The Compose accessibility delegate sets `isEditable`, `isPassword`, and exposes `ACTION_SET_TEXT`, `ACTION_PASTE`, `ACTION_SET_SELECTION`, `accessibilityActionImeEnter` and `EXTRA_DATA_TEXT_CHARACTER_LOCATION_KEY`. | [AndroidComposeViewAccessibilityDelegateCompat][compose-delegate] **[primary]** | Works; one node per text field, no per-view ids (`viewIdResourceName` usually empty unless `testTagsAsResourceId` is used **[background]**). |
| Chromium WebView / Chrome / Custom Tabs / TWAs | Virtual nodes built by `WebContentsAccessibilityImpl`; it handles `ACTION_SET_TEXT` (replaces the *whole* field value, then "Match Android framework and set the cursor to the end of the text field"), `ACTION_SET_SELECTION`, `ACTION_PASTE`, `ACTION_IME_ENTER`, and character locations. Chromium tracks what kind of services are running (`isAccessibilityToolPresent`, `isOnlyPasswordManagersEnabled`, `isComplexUserInteractionServiceEnabled`) to decide how much of the tree to build. | [WebContentsAccessibilityImpl.java][chromium-wca], [AccessibilityState.java][chromium-state] **[primary]** | Tree may be built lazily or partially depending on the service's declared capabilities/event types **[inference]**; contenteditable editors (Google Docs, Notion, Slack web) often react badly to `ACTION_SET_TEXT`. Prefer `commitText` (§2). |
| Flutter | `AccessibilityBridge` implements `ACTION_SET_SELECTION`, `ACTION_PASTE`, `ACTION_SET_TEXT`. | [AccessibilityBridge.java][flutter-ab] **[primary]** | Flutter only builds its semantics tree once an accessibility service is enabled **[background]** — it will be, because Just Talk is one. Flutter has its own `InputConnection`, so `commitText` works. |
| Unity / Unreal / custom-GL games, terminal emulators, remote-desktop clients | Usually **no** accessibility nodes for in-game text boxes; some use a hidden native `EditText`, some read raw key events. | **[background]** | No reliable field detection. If the game opens an input connection, `onStartInput` still fires and `commitText` works; if it only reads key events, `sendKeyEvent` per character is the only path, and untested: no project read uses it for text. Offer a manual "summon bubble" gesture and clipboard fallback. *(corrected 2026-12-24, addendum 14)* |
| Views that set `filterTouchesWhenObscured` or `accessibilityDataSensitive="yes"` (API 34+) | **Invisible to services that are not `isAccessibilityTool`.** `View.calculateAccessibilityDataSensitive` treats AUTO as sensitive when the view filters obscured touches or has a sensitive parent; `AccessibilityInteractionController` only exposes a view when `isRequestFromAccessibilityTool() || !view.isAccessibilityDataSensitive()`. | [View.java][aosp-view], [AccessibilityInteractionController.java][aosp-aic] **[primary]** | Banking/authenticator screens may simply have no focus node. That is acceptable (Just Talk should stay out of those fields anyway), but the UI must say *why* it is not available. |

### 1.4 Password and sensitive fields

- Detect with **both** `EditorInfo.inputType` variations (`TYPE_TEXT_VARIATION_PASSWORD`, `TYPE_TEXT_VARIATION_WEB_PASSWORD`, `TYPE_TEXT_VARIATION_VISIBLE_PASSWORD`, `TYPE_NUMBER_VARIATION_PASSWORD`) **[background]** and `AccessibilityNodeInfo.isPassword()` **[primary]** ([AccessibilityNodeInfo][ref-node]). Web pages frequently mis-declare, so OR the two.
- Per the field guide, Wispr hides its bubble in password fields, PIN fields and numeric-only inputs, and in a built-in list of banking/financial apps (number unknown; "100+" is the guide's figure, *(corrected 2026-12-24, addendum 13)*), where a toast says "Flow Bubble is disabled inside banking apps" **[secondary]** ([field guide][wfg]). The guide says this behaviour cannot be disabled. Just Talk should make the rule visible and configurable: default-deny for password types (never record into a password field), default-allow for numeric fields (dictating numbers is a legitimate use), and a per-app block/allow list. The list is a privacy and annoyance control; it does not make a bank accept an enabled accessibility service *(corrected 2026-12-24, addendum 11)*.
- Never read or log `getSurroundingText` from a password-typed editor.

---

## 2. Inserting text without being the keyboard

### 2.1 The Android 13 accessibility InputMethod API — exactly how it works

**Opt-in.** Add `flagInputMethodEditor` to `android:accessibilityFlags` (or set `FLAG_INPUT_METHOD_EDITOR`, value `0x8000`, API 33). Per the docs, the flag gives the service a subset of input-method capabilities: the input connection and text-selection change notifications **[primary]** ([AccessibilityServiceInfo][ref-a11yinfo]).

**Lifecycle.** The system calls `AccessibilityService.onCreateInputMethod()`; `getInputMethod()` then returns an `android.accessibilityservice.InputMethod` whose callbacks mirror an IME: `onStartInput(EditorInfo, boolean restarting)`, `onFinishInput()`, `onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)`, plus `getCurrentInputConnection()`, `getCurrentInputEditorInfo()`, `getCurrentInputStarted()` **[primary]** ([InputMethod][ref-inputmethod], [InputMethod.java][aosp-inputmethod]).

**Plumbing.** It is not a replacement keyboard. `InputMethodManagerService` creates an extra "accessibility session" per IME client (`requestClientSessionForAccessibilityLocked`) and, alongside the real IME, calls into `AccessibilityManagerService`, which forwards `bindInput`/`startInput` only to bound services whose `requestImeApis()` is true. The code comment: "we can always attach to accessibility because AccessibilityManagerService is always on" **[primary]** ([InputMethodManagerService.java][aosp-imms], [AccessibilityManagerService.java][aosp-ams]). The user's keyboard stays selected and visible; Just Talk types *next to* it. In the app process the accessibility calls land on the same `InputConnection` object the keyboard uses; `commitText` is wrapped in a batch edit and first calls `finishComposingText()` (source comment: "A11yIME's commitText() also triggers finishComposingText() automatically") **[primary]** ([RemoteInputConnectionImpl.java][aosp-rici]) — so a word the keyboard is still composing (underlined) is finalised the moment Just Talk commits. Independent projects report the path working in a Chrome textarea and in Gmail, with two practical caveats: Chrome can report unknown text offsets, and a `commitText` sent before the newly focused editor has started input reaches no field while appearing to succeed **[secondary]** ([EnviousWispr-Android PR #143][ew-pr], [ui-test-actions #63][uta-63]).

**The allowed surface is exactly nine methods.** `InputMethod.AccessibilityInputConnection` is documented as "the allowed list of InputConnection APIs for accessibility services" **[primary]** ([reference][ref-aic]); the wire interface `IRemoteAccessibilityInputConnection` is `oneway` and has the same nine **[primary]** ([AIDL][aosp-aidl]):

| Method | Use in Just Talk |
|---|---|
| `commitText(CharSequence text, int newCursorPosition, TextAttribute)` | Insert the transcript at the caret / replace the selection. |
| `deleteSurroundingText(int beforeLength, int afterLength)` | Retract provisional text, implement "scratch that", app-side undo. Lengths are in Java `char`s; do not split surrogate pairs. |
| `getSurroundingText(int beforeLength, int afterLength, int flags)` → `SurroundingText` (may be null) | Read context for casing/spacing, read the selection, verify before deleting. Docs: "this will trigger an IPC round-trip that will take some time. Assume this method consumes a lot of time"; the editor is "given a couple seconds to return". |
| `setSelection(int start, int end)` | Move caret, select the just-dictated range for replace-in-place. |
| `sendKeyEvent(KeyEvent)` | Enter, Backspace, Tab, Ctrl+Z, arrow keys; character fallback for key-event-only editors. |
| `performEditorAction(int editorAction)` | Voice "send"/"search"/"next": fire the field's IME action. |
| `performContextMenuAction(int id)` | `android.R.id.selectAll`, `cut`, `copy`, `paste`, `startSelectingText`, `stopSelectingText`, `copyUrl`, `switchInputMethod`. |
| `getCursorCapsMode(int reqModes)` | Whether the editor expects a capital next — auto-capitalisation that respects the field. |
| `clearMetaKeyStates(int states)` | Housekeeping after synthetic key chords. |

**Not available** (present on a real `InputConnection`, absent here): `setComposingText`, `setComposingRegion`, `finishComposingText`, `getExtractedText`, `getSelectedText`, `getTextBeforeCursor`/`getTextAfterCursor`, `commitContent` (images/GIFs), `commitCorrection`, `beginBatchEdit`/`endBatchEdit`, `performPrivateCommand`, `requestCursorUpdates` **[primary]** (absence verified against [reference][ref-aic] and [InputMethod.java][aosp-inputmethod]).

**Hard limits and how to design around them**

| Limit | Consequence | Design answer |
|---|---|---|
| No composing text | Cannot show underlined, replaceable partial hypotheses the way Gboard voice typing does. | Default: stream partials **in the overlay** and commit once, final. Optional "live typing" mode: commit only the *stable prefix* of the hypothesis (words unchanged for N ms), and when a correction touches committed text, `getSurroundingText` → confirm the tail still equals what we typed → `deleteSurroundingText(n, 0)` → `commitText(corrected)`. |
| No batch edit | Delete-then-commit is two edits; apps with their own autosave/"typing…" indicators may flicker; each edit is a separate undo step. | Keep live-typing corrections rare; coalesce; prefer final-only commit in chat apps. |
| `oneway` calls, slow reads | No return value from `commitText`; cannot know synchronously that it landed. | After commit, judge the result as verified, failed or unproven. First witness: `TYPE_VIEW_TEXT_CHANGED` with `addedCount > 0` in the target window; then the connection window and the node. A read through the same connection is not proof on its own, because it can echo an editor the app has discarded. Write again only after a proven failure (§2.3) *(corrected 2026-12-24, addendum 14)*. |
| Needs an input connection | Fields with `inputType="none"`, custom canvas editors and some games give `getCurrentInputConnection() == null`. | Fall back to node actions or clipboard. |
| No rich content | Cannot insert images/stickers. | Not needed for dictation. |
| API 33+ | Not available on Android 12 and lower. | Matches the Android 13 minimum already chosen (Wispr also requires Android 13+ **[secondary]** [field guide][wfg]). |

**Undo.** There is no undo method. Options: (a) app-side undo — remember `(package, fieldId, insertedText, caretAfter)` and, if `getSurroundingText` still ends with `insertedText` at the caret, `deleteSurroundingText(len, 0)` and restore any replaced selection; (b) best-effort `sendKeyEvent` Ctrl+Z, which standard `TextView` honours **[background]** but many web/Flutter editors do not. Ship (a); it is deterministic and also powers "scratch that".

**Reading selection / surrounding text.** `getSurroundingText(before, after, 0)` returns text plus selection offsets, so the selected text is a substring — this covers "rewrite what I selected" (Wispr's Command Mode, which is *not* available on Android **[secondary]** [field guide][wfg]). Secondary source: the focused node's `getText()` and `getTextSelectionStart()/End()` **[primary]** ([AccessibilityNodeInfo][ref-node]).

### 2.2 Node actions (the pre-Android-13 technique, still the fallback)

| Action | API | Behaviour | Problems |
|---|---|---|---|
| `ACTION_SET_TEXT` (+ `ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE`) | 21 | Replaces the **entire** field content; "will also put the cursor at the end of text" **[primary]** ([AccessibilityNodeInfo][ref-node]). | To insert at the caret you must read text + selection, splice, set all, then `ACTION_SET_SELECTION`. Destroys spans/mentions/rich formatting, resets undo history, fights with web editors (Chromium sets the whole value then moves the caret to the end — [WebContentsAccessibilityImpl][chromium-wca] **[primary]**). Truncated when node text is truncated. |
| `ACTION_PASTE` | 18 | Pastes the primary clip at the caret, replacing the selection. | Requires overwriting the clipboard (§2.4). |
| `ACTION_SET_SELECTION` (`ACTION_ARGUMENT_SELECTION_START_INT/END_INT`) | 18 | Moves caret / selects. | — |
| `ACTION_CUT`, `ACTION_COPY`, `ACTION_FOCUS` | 18 / 18 / 14 | — | — |

### 2.3 Recommended insertion ladder

1. **`AccessibilityInputConnection.commitText`** — default everywhere.
2. **Judge the result**: verified, failed or unproven. An unproven result ends the ladder, so at most one unverifiable write is made per dictation *(corrected 2026-12-24, addendum 14)*.
3. **`ACTION_PASTE` with a transient clip** — when the commit is proven to have failed, or when there is a focused editable node but no input connection. *(corrected 2026-12-24, addendum 14)*
4. **`ACTION_SET_TEXT`** — only into a field proven empty, after a failed paste. Never splice a non-empty field: placeholders get prepended, whitespace is flattened and web fields lose their caret *(corrected 2026-12-24, addendum 14)*.
   Per-character `sendKeyEvent` is dropped from the default ladder; no project read uses it for text. Keep it as an experiment for terminals *(corrected 2026-12-24, addendum 14)*.
5. **Hold-for-paste** — keep the text in the overlay with one-tap "Insert" / "Copy", and in a notification action. Never silently drop a transcript.

An open-source dictation project that drafted the same feature in Nov 2026 planned only an `ACTION_SET_TEXT` splice, a paste and a hold (`ACTION_SET_TEXT` splice, then clipboard + `ACTION_PASTE`, then leave the text on the clipboard with a toast and a "Paste last" notification action) and does not mention the InputMethod API **[secondary]** ([hex #2730][hex-2730], opened 2026-11-24; a design proposal, not shipped code). Rung 1 is not unique, though: at least one other small project merged a `commitText`-via-accessibility path in Sep 2026 **[secondary]** ([EnviousWispr-Android PR #143][ew-pr]). Treat it as an advantage over Wispr's documented behaviour, not as a moat *(second pass: the first draft called it "a real differentiator")*. (Rungs named instead of numbered: *(corrected 2026-12-24, addendum 14)*)

### 2.4 Clipboard rules (they shape the fallback)

- **Writing** the clipboard is always allowed: "Writing is allowed without focus" **[primary]** ([ClipboardService.java][aosp-clipboard]).
- **Reading** it is only allowed for the app with window focus, the **default IME** ("The default IME is always allowed to access the clipboard"), content-capture / augmented-autofill services, or holders of the privileged `READ_CLIPBOARD_IN_BACKGROUND` **[primary]** (same file). An accessibility service drawing a non-focusable overlay is none of these, so it **cannot save and restore the user's previous clipboard** around a paste — unless it briefly takes window focus (a focusable overlay or activity of the same UID satisfies the "applications with focus" check), which would end the target field's input session and is therefore not usable mid-dictation **[inference from the same file, added in the second pass]**. The hex design note reaches the same conclusion: "a background service can't read the old clip back on Android 10+ to restore it" **[secondary]** ([hex #2730][hex-2730]).
- Android 13+ shows a system confirmation with a content preview whenever something is copied; setting `ClipDescription.EXTRA_IS_SENSITIVE` hides the preview **[primary·snippet]** ([secure clipboard handling][d-clip]). Android 12+ shows a toast when an app reads clipboard data that came from another app **[primary·snippet]** (same page, localized versions).
- Consequences: clipboard-paste is visibly noisy (a "copied" chip on every dictation on Android 13+), destroys what the user had copied, and can leak the transcript into clipboard history of the keyboard. It must be a fallback, flagged in the UI ("Used clipboard — your previous copy was replaced"), with `EXTRA_IS_SENSITIVE` set and the clip cleared afterwards (`clearPrimaryClip()`, API 28 **[background]**).

### 2.5 What competitors do

- Wispr Flow Android: documented direct insertion in "popular messaging apps, including" WhatsApp, Telegram, Messenger, Instagram, Teams, Signal, Slack, Discord, Snapchat, Google Messages and Gmail (plus the Google search box, notification replies and browser address bars); "in apps where direct insertion cannot be verified" the text is copied to the clipboard and a notification / copy button lets the user paste **[secondary]** ([field guide][wfg]; [Wispr "Reliable text insertion…" article][wispr-insert] via search excerpt). Wispr's "Android system requirements" article is reported to say that accessibility is required to insert dictated text and that the step cannot be skipped, while its "Accessibility Permission on Android" article is reported to say the permission can be skipped during setup and enabled later — the newer setup article settles it: "Accessibility setup is required to finish onboarding and has no Skip option" *(corrected 2026-12-24, addendum 13)*. The contrary article's text could not be found again **[primary·snippet]** ([system requirements][wispr-sysreq], [accessibility permission][wispr-a11y]; the Play-permissions article is [here][wispr-perm]).
- Typeless: its listing says that, with consent, it uses accessibility access to detect the active keyboard and text field and to insert dictated text through its bubble while another keyboard is in use **[primary·snippet]** ([Play listing][typeless-play]; the second pass could not re-find this sentence and only saw a third-party review paraphrasing it).
- Neither documents which mechanism they use; no proprietary code was inspected for this report.

---

## 3. Drawing the overlay

### 3.1 Two window types, very different privileges

| | `TYPE_ACCESSIBILITY_OVERLAY` (API 22) | `TYPE_APPLICATION_OVERLAY` (API 26) |
|---|---|---|
| Permission | None beyond the enabled accessibility service. Must be added with the service's own (window) context. | `SYSTEM_ALERT_WINDOW` — a separate "Display over other apps" special-access screen. |
| Z-order (AOSP window layer) | **31** — above the IME (13), status bar (15), notification shade (17), voice-interaction (21) and navigation bar (24) **[primary]** ([WindowManagerPolicy.java][aosp-wmp]). | **11** — *below* the IME; docs: "below critical system windows like the status bar or IME" **[primary]** ([LayoutParams][ref-lp], [WindowManagerPolicy.java][aosp-wmp]). |
| Trusted for touch pass-through (Android 12+) | **Yes.** Docs list "accessibility windows (TYPE_ACCESSIBILITY_OVERLAY), the IME (TYPE_INPUT_METHOD) and assistant windows (TYPE_VOICE_INTERACTION)" as trusted; `InputMonitor.isTrustedOverlay` includes it **[primary]** ([LayoutParams][ref-lp], [InputMonitor.java][aosp-inputmonitor]). | **No.** "Windows of type TYPE_APPLICATION_OVERLAY are not trusted." A pass-through (`FLAG_NOT_TOUCHABLE`) SAW window only lets touches through if its alpha ≤ `InputManager.getMaximumObscuringOpacityForTouch()` (0.8); stacked windows combine as `1-(1-a)(1-b)` **[primary]** ([LayoutParams][ref-lp]). Otherwise logcat shows "Untrusted touch due to occlusion by PACKAGE_NAME" **[primary]** ([Android 12 changes][d-a12]). |
| Hidden by `HIDE_OVERLAY_WINDOWS` / `Window.setHideOverlayWindows(true)` | **No.** `WindowState.setForceHideNonSystemOverlayWindowIfNeeded` only acts on system-alert window types (`TYPE_PHONE`, `TYPE_SYSTEM_ALERT`, `TYPE_SYSTEM_ERROR`, `TYPE_SYSTEM_OVERLAY`, `TYPE_APPLICATION_OVERLAY`, …) and toasts **[primary]** ([WindowState.java][aosp-windowstate]). | **Yes.** Permission dialogs, the accessibility-consent screen, payment and settings screens make SAW bubbles vanish. |
| Process priority side-effect | — | "The system will adjust the importance of processes with this window type to reduce the chance of the low-memory-killer killing them" **[primary]** ([LayoutParams][ref-lp]). |
| Enhanced Confirmation Mode (sideloads, Android 15+) | Accessibility toggle is guarded. | `SYSTEM_ALERT_WINDOW` is *also* guarded — a second blocked toggle for sideloaded builds **[primary]** ([EnhancedConfirmationService.java][los-ecs]). |

**Consequences**

- **Use `TYPE_ACCESSIBILITY_OVERLAY` for the bubble.** One permission fewer; the bubble can legitimately sit over the keyboard's edge or even be drawn *on* the keyboard (e.g. a mic handle over the space bar), which a SAW bubble cannot do because it is layered beneath the IME.
- **A known overlay failure mode does not apply to Just Talk's own bubble.** Wispr's install guide is reported to say that if another app's overlay (for example a screen dimmer) covers its consent screen, taps are ignored **[primary·snippet]** ([Wispr install guide][wispr-install], via search excerpt; *second pass: this is not in the field-guide chapter the first draft cited*). That is the obscured-touch defence reacting to untrusted windows; AOSP's own accessibility-consent dialog does the same (source comment: "Filter obscured touches by consuming them") and additionally hides non-system overlays while it is shown **[primary]** ([AccessibilityServiceWarning.java][aosp-asw]). A trusted overlay cannot obscure another window in the input dispatcher's bookkeeping: `canBeObscuredBy()` returns `false` when the other window carries `InputConfig::TRUSTED_OVERLAY` **[primary]** ([InputDispatcher.cpp, LineageOS 23.0 mirror][los-id]), and both `TYPE_ACCESSIBILITY_OVERLAY` windows and SurfaceControl-attached accessibility overlays are marked trusted ([InputMonitor.java][aosp-inputmonitor], [AccessibilityManagerService.java][aosp-ams]). So Just Talk's accessibility overlay does not trip `filterTouchesWhenObscured` / untrusted-touch blocking in other apps **[primary for AOSP-derived Android 16, verified in the second pass; OEM skins untested]**.
- **New responsibility: layer 31 is above the notification shade and the lock screen.** Nothing hides the bubble for us. Just Talk must hide it when the shade is down, on the keyguard, during screenshots/screen-recording if the user wants, and in the user's blocked apps (detect through `getWindows()` types, `KeyguardManager`, screen on/off) **[inference from layer numbers]**.
- **`FLAG_SECURE` content.** Another app's `FLAG_SECURE` affects capture, not drawing: an accessibility overlay can still be shown above a secure window **[inference]**, while `takeScreenshot`/`takeScreenshotOfWindow` fail with `ERROR_TAKE_SCREENSHOT_SECURE_WINDOW` **[primary]** ([AccessibilityService][ref-a11yservice]). Just Talk should set `FLAG_SECURE` on any overlay surface showing transcript text when the *target* field is sensitive, so transcripts do not leak into screen recordings.

### 3.2 Android 14+: SurfaceControl-attached overlays

`attachAccessibilityOverlayToDisplay(int displayId, SurfaceControl)` and `attachAccessibilityOverlayToWindow(int accessibilityWindowId, SurfaceControl)` (API 34) take a `SurfaceControl` obtained from a `SurfaceControlViewHost` (`viewHost.getSurfacePackage().getSurfaceControl()`). Window-attached overlays "move, grow and shrink as the window does" and use window coordinates; display-attached overlays are for "service configuration or general service UI"; removal is `new SurfaceControl.Transaction().reparent(sc, null).apply()`; several can be stacked with `setLayer` **[primary]** ([AccessibilityService][ref-a11yservice]).

Use: attach an **inline affordance to the app window that owns the focused field** (it tracks split-screen resizes, freeform window moves and animations for free), and keep the draggable bubble as a display-level overlay. On Android 13 fall back to `WindowManager.addView` with `TYPE_ACCESSIBILITY_OVERLAY` and manual re-positioning.

### 3.3 Window flags for a well-behaved bubble

| Need | Flags / attributes | Source |
|---|---|---|
| Never steal focus or dismiss the keyboard | `FLAG_NOT_FOCUSABLE` — also makes the window "Z-ordered and positioned independently of any active input method" | **[primary]** [LayoutParams][ref-lp] |
| Touches outside the bubble go to the app | `FLAG_NOT_TOUCH_MODAL`; size the window to the bubble, not the screen | **[primary]** same |
| Dismiss an expanded panel on outside tap | `FLAG_WATCH_OUTSIDE_TOUCH` | **[primary]** same |
| A purely visual layer (waveform glow, caret-anchored hint) | `FLAG_NOT_TOUCHABLE` — passes through because accessibility overlays are trusted | **[primary]** same |
| Editing inside the overlay (correcting a transcript) | Temporarily clear `FLAG_NOT_FOCUSABLE` — **this moves IME focus to the overlay and ends the target app's input session**. Prefer in-overlay controls that do not need a keyboard, or re-acquire the field afterwards. | **[inference]** |
| Draw into cutout / under system bars | `layoutInDisplayCutoutMode` (`ALWAYS`, API 30), `FLAG_LAYOUT_NO_LIMITS` | **[primary]** same |

### 3.4 Environment matrix

| Situation | Behaviour and required handling |
|---|---|
| Immersive / fullscreen video and games | Accessibility overlays still draw (layer 31). Default to *auto-hide in fullscreen and landscape games*, with a per-app override; offer a hardware-key or accessibility-button summon instead. **[inference]** |
| Split-screen / freeform / desktop windowing | Two or more app windows are interactive. Anchor to the window that owns input focus (`AccessibilityWindowInfo.isFocused()` + `findFocus`), use window-attached overlays on API 34+. `TYPE_SPLIT_SCREEN_DIVIDER` windows are in the list **[primary]** ([AccessibilityWindowInfo][ref-window]). |
| Foldables | Fold/unfold changes display size and sometimes display id. Persist bubble position as *edge + fraction* per posture, re-clamp on configuration change. Android 17 removes the orientation/resizability opt-outs on ≥600 dp screens for apps targeting API 37 **[primary]** ([Android 17 changes][d-a17]) — Just Talk's own activities must be fully resizable. |
| External displays / Samsung DeX / connected displays | Use `getWindowsOnAllDisplays()` (API 30) and attach the overlay to the display that holds input focus (`attachAccessibilityOverlayToDisplay(displayId, …)` on 34+, or a display window context) **[primary]** ([AccessibilityService][ref-a11yservice]). DeX-specific behaviour was not tested **[open question]**. |
| Edge-to-edge (enforced for target 35+) | Applies to Just Talk's activities **[primary]** ([Android 15 changes][d-a15]). The overlay must do its own safe-area maths: read system-bar/cutout insets from the overlay root view or `WindowMetrics`, and the keyboard top from the `TYPE_INPUT_METHOD` window bounds — a non-focusable overlay window is not an IME target, so it should not rely on IME insets being dispatched to it **[inference]**. |
| IME shows/hides, rotates | Re-anchor on `TYPE_WINDOWS_CHANGED`. Android 17: "IME visibility not restored after unhandled configuration change" **[primary]** ([Android 17 changes][d-a17all]) — after rotation the keyboard may be gone while the field stays focused; the bubble must not assume keyboard == focus. |
| Picture-in-picture | PiP windows are flagged (`isInPictureInPictureMode()`); avoid overlapping them. **[primary]** ([AccessibilityWindowInfo][ref-window]) |
| Screen sharing / casting | Overlay is captured like any window; set `FLAG_SECURE` on transcript surfaces if the user enables "hide from screen share". **[inference]** |

### 3.5 What Wispr exposes today (baseline to beat)

Bubble sizes 0.7×/0.85×/1.0×/1.15×; opacity 20–100 % (default 80 %); snooze 10 min by dragging to the bottom, shake to un-snooze (hence the accelerometer requirement); hidden with external keyboards; a warning triangle on the bubble (plus a notification and a "Flow Bubble Disabled" home-screen card) when the accessibility connection is lost and has to be re-enabled **[secondary]** ([field guide][wfg], chapters 2, 6 and 24; *second pass: the first draft quoted a UI string, "Flow Bubble disconnected. Tap to re-grant accessibility.", that does not appear in the cited source and has been removed*). The 80 % default opacity matches the 0.8 untrusted-touch threshold for SAW windows — consistent with a `TYPE_APPLICATION_OVERLAY` implementation **[inference]**.

---

## 4. Microphone capture rules

### 4.1 The rules for ordinary apps

| Rule | Since | Source |
|---|---|---|
| Only foreground apps / foreground services get real audio; background capture yields silence. | Android 9 | **[primary]** [Sharing audio input][d-sharing] |
| Status-bar microphone indicator and Quick Settings mic kill-switch. | Android 12 | **[primary]** [Android 12 changes][d-a12] |
| A foreground service must declare a type. Microphone: `android:foregroundServiceType="microphone"`, permission `FOREGROUND_SERVICE_MICROPHONE`, runtime `RECORD_AUDIO`. | Android 14 (target 34) | **[primary]** [FGS types][d-fgs-types] |
| A microphone foreground service cannot be created while the app is in the background, nor launched from a `BOOT_COMPLETED` receiver, "with a few exceptions". Violations throw `SecurityException` at creation on 14+. | 14 | **[primary]** [FGS types][d-fgs-types], [BG-start restrictions][d-fgs-bg] |
| Starting any FGS from the background throws `ForegroundServiceStartNotAllowedException` unless an exemption applies. Relevant exemptions: user acts on "a UI element related to your app… bubble, notification, widget, or activity"; "Your app can start an activity from the background"; "Your app is the device's current input method"; battery optimisation turned off; holds `SYSTEM_ALERT_WINDOW` (**target 35+: "and the app must currently have a visible overlay window"**). | Android 12 (target 31) / 15 | **[primary]** [BG-start restrictions][d-fgs-bg] |
| While-in-use (mic/camera/location) exemptions for background-started FGS: "A system component starts the service"; interaction with app widgets; interaction with a notification; a `PendingIntent` "sent from a different, visible app"; "an app which provides the VoiceInteractionService"; privileged `START_ACTIVITIES_FROM_BACKGROUND`. Failure log: "Foreground service started from background can not have location/camera/microphone access: service SERVICE_NAME". | Android 11–14 | **[primary]** [BG-start restrictions][d-fgs-bg] |
| `BOOT_COMPLETED` receivers cannot launch `microphone` (and several other) FGS types. | 14 for mic; 15 extends the list | **[primary]** [Android 15 changes][d-a15] |
| Audio focus requests succeed only for the top app or an app running a foreground service; else `AUDIOFOCUS_REQUEST_FAILED`. | Android 15 (target 35) | **[primary]** [Android 15 changes][d-a15] |
| Background audio hardening: playback, audio-focus and volume APIs need a visible activity or a non-`shortService` FGS; for target 37 the FGS must also hold while-in-use capability. Failures are silent. Debug with `adb shell cmd audio set-enable-hardening <enable|disable|throw>`; logs tagged `AudioHardening`. | Android 17 | **[primary]** [Android 17 background audio][d-a17audio] |

### 4.2 What an accessibility service gets that an ordinary app does not

Three independent mechanisms, all read from source:

1. **Process state and capabilities from the system binding.** `AccessibilityServiceConnection.bindLocked` binds every enabled service with `BIND_AUTO_CREATE | BIND_FOREGROUND_SERVICE_WHILE_AWAKE | BIND_ALLOW_BACKGROUND_ACTIVITY_STARTS | BIND_INCLUDE_CAPABILITIES` **[primary]** ([AccessibilityServiceConnection.java][aosp-asc]). `BIND_INCLUDE_CAPABILITIES` is documented as passing the binder's capabilities to the bound app, if that app holds the permissions itself, so it can have while-in-use access (location, camera, microphone) from the background; `BIND_FOREGROUND_SERVICE_WHILE_AWAKE` is "Like BIND_FOREGROUND_SERVICE, but only applies while the device is awake" **[primary]** ([Context.java][aosp-context]).
2. **Foreground-service while-in-use grant.** `ActiveServices.shouldAllowFgsWhileInUsePermissionLocked` grants while-in-use when "the WindowManager allows background activity start… The binding flag BIND_ALLOW_BACKGROUND_ACTIVITY_STARTS is also allowed by the check here" (reason code `REASON_ACTIVITY_STARTER`) **[primary]** ([ActiveServices.java][aosp-activeservices]). An enabled accessibility service's process is bound with exactly that flag. Second-pass trace of the rest of the chain on the same branch: the bind flag sets `ServiceRecord.setAllowedBgActivityStartsByBinding(true)` → the hosting process receives a `BackgroundStartPrivileges.ALLOW_BAL` token → `BackgroundLaunchProcessController` allows foreground-service starts "by token" → `areBackgroundFgsStartsAllowed()` is true → `REASON_ACTIVITY_STARTER` **[primary]** ([ServiceRecord.java][aosp-sr], [BackgroundLaunchProcessController.java][aosp-blpc]). The flag is `@SystemApi` and honoured only for binders holding `START_ACTIVITIES_FROM_BACKGROUND` (the system server does).
3. **Audio policy.** The developer guide: "Privileged apps … include the Google Assistant, and all accessibility services"; "If the service's UI is on top, both the service and the app receive audio input"; during a voice call "The call always receives audio. The app can capture audio if it is an accessibility service" **[primary]** ([Sharing audio input][d-sharing]). The native policy (`AudioPolicyService::updateUidStates_l`) spells out two cases in which an accessibility service may capture: (a) the assistant is not on top and there is no privacy-sensitive capture or call, or the client holds the privileged `CAPTURE_AUDIO_OUTPUT` permission; (b) the service is on top and the source is `VOICE_RECOGNITION` or `HOTWORD`. Accessibility clients are left out of the "top or latest active" ranking so that they do not mask regular clients that started earlier **[primary]** ([AudioPolicyService.cpp][los-aps]). Second-pass reading of the same file: "accessibility on TOP" (`UidPolicy::isA11yOnTop`) is true when *any* accessibility UID has a process state between `PROCESS_STATE_TOP` and `PROCESS_STATE_BOUND_FOREGROUND_SERVICE` — the state the `BIND_FOREGROUND_SERVICE_WHILE_AWAKE` binding gives an enabled service while the device is awake — not "owns the top activity". During a call or VoIP session a service without `CAPTURE_AUDIO_OUTPUT` passes only through that branch, i.e. only with a `VOICE_RECOGNITION`/`HOTWORD` source.

**What follows [inference — must be confirmed on Pixel + Samsung + Xiaomi, Android 13–17, before it is a commitment]:**

- While the screen is on, an enabled accessibility service can open `AudioRecord` and start a `microphone` foreground service from an overlay tap even though no activity of the app is visible, on every version 13–17.
- It can capture **concurrently** with another app that is already recording (voice-message recording in WhatsApp, a video call) without silencing that app — and it is not silenced by it, except when the other capture is privacy-sensitive and Just Talk is not "on top".
- **Use `MediaRecorder.AudioSource.VOICE_RECOGNITION`.** The "accessibility service on top" branch of the policy only admits `VOICE_RECOGNITION`/`HOTWORD` sources; `MIC` or `UNPROCESSED` fall into the stricter branch.
- The official docs do **not** list accessibility services among the foreground-service exemptions ([BG-start restrictions][d-fgs-bg]). The behaviour above comes from the bind flags, so it is an implementation detail that could be tightened. Keep a fallback: a transparent, no-animation trampoline activity that becomes visible, starts the FGS, and finishes (the hex design note anticipates the same fallback for some OEMs: "a transparent trampoline activity can be brought forward for one frame to start it" **[secondary]** [hex #2730][hex-2730]).

### 4.3 Recommended capture design

- **Always run a `microphone` foreground service for the duration of a dictation**, even though the accessibility binding alone may be enough. Reasons: (a) a visible, user-controllable notification is the honest signal and what Play reviewers expect; (b) `BIND_FOREGROUND_SERVICE_WHILE_AWAKE` stops helping when the screen turns off, so long-form dictation with the screen off needs a real FGS; (c) Android 17 audio hardening requires an FGS with while-in-use (or a visible activity) before start/stop earcons, audio-focus requests or ducking will work **[primary]** ([d-a17audio]); (d) resistance to OEM killers (Samsung's statement about FGS on One UI 6+, §7).
- **No artificial session cap.** Wispr caps Android sessions at 5 minutes (warning at ~4) versus 20 on desktop **[secondary]** ([field guide][wfg]; corroborated in the second pass by Wispr's own ["Dictation session time limits on Android" article][wispr-session] via search excerpt, which adds that the limit cannot be changed). Nothing in the platform requires that; a `microphone` FGS has no timeout (the 6-hours-per-24-hours limit applies to `dataSync` and `mediaProcessing`; `shortService` is ~3 min) **[primary]** ([FGS types][d-fgs-types], [Android 15 changes][d-a15]).
- **Privacy indicator is non-negotiable and fine.** The green dot/chip appears whenever the mic is open (Android 12+). Never hold the mic open "warm" to shave latency — users will read a permanent green dot as the app always listening. Open on press, close on release.
- **Detect being muted.** Register `AudioManager.AudioRecordingCallback` before capture and check `AudioRecordingConfiguration.isClientSilenced()`; this catches the Quick Settings mic toggle and concurrent-capture losses **[primary]** ([Sharing audio input][d-sharing]). Show "Microphone is blocked in Quick Settings" rather than returning an empty transcript.
- **Audio focus is optional and user-controlled**: "pause my music while I dictate" → `AUDIOFOCUS_GAIN_TRANSIENT` requested from the FGS; "keep playing" → no request. Remember Android 15/17 make this fail silently without FGS/WIU.
- **Never capture call audio.** Technically an accessibility service may capture during a call; Play policy forbids using the Accessibility API for recording remote call audio **[primary·snippet]** ([Play Accessibility API policy][play-a11y]). Disable dictation into non-text contexts during calls, or record only when a text field is focused and say so.

### 4.4 Input device selection

| Topic | Facts | Design |
|---|---|---|
| Sources | `VOICE_RECOGNITION` (ASR-tuned), `UNPROCESSED` (API 24, device-dependent), `MIC`, `VOICE_COMMUNICATION` (AEC/NS; privacy-sensitive by default), `CAMCORDER` (privacy-sensitive). `setPrivacySensitive()` API 30; "UNPROCESSED is not" private by default **[primary]** ([Sharing audio input][d-sharing]). | Default `VOICE_RECOGNITION`, 16 kHz mono PCM. Advanced toggle for `UNPROCESSED` only where the device advertises support. Do not mark capture privacy-sensitive (it would silence the app the user is dictating into if that app also records). |
| Classic Bluetooth headsets | Mic requires the SCO/HFP link; "Bluetooth classic lowers audio quality when using Bluetooth microphones" **[primary·snippet]** ([BLE audio overview][d-ble-rec]). `startBluetoothSco()` → apps "must migrate … to `setCommunicationDevice()`" from Android 13; choose from `availableCommunicationDevices`, on error `clearCommunicationDevice()` then retry **[primary·snippet]** ([Audio Manager guide][d-ble-am]). | Default: **phone mic even when a BT headset is connected** (no profile switch, no music degradation, no ~1 s link delay). Opt-in "use headset mic" per device. |
| LE Audio | Input "can use the latest AudioManager API for nearly all use cases, excluding phone calls"; find `AudioDeviceInfo.TYPE_BLE_HEADSET` via `getDevices(GET_DEVICES_INPUTS)`; `setPreferredDevice()`; sampling up to 32 kHz **[primary·snippet]** ([BLE audio recording][d-ble-rec]). | Prefer LE Audio mics automatically when present (quality is acceptable). |
| Wired / USB mics | `AudioRecord.setPreferredDevice(AudioDeviceInfo)` **[background]**. | Per-device preference list; show the active input in the bubble. |

---

## 5. Alternative and complementary surfaces

| Surface | What it gives | Constraints | Verdict |
|---|---|---|---|
| **Accessibility service + overlay bubble** | Works beside any keyboard; field detection; insertion; hardware keys. | Policy scrutiny; can be disabled by force-stop; blocked under Advanced Protection if not a declared tool. | **Primary surface.** |
| **`InputMethodService` (voice keyboard)** | The only surface with full `InputConnection` (composing text, `getExtractedText`, `commitContent`). The current IME is exempt from FGS background-start limits ("Your app is the device's current input method") **[primary]** ([d-fgs-bg]); the default IME may always read the clipboard **[primary]** ([ClipboardService][aosp-clipboard]). `switchToPreviousInputMethod()` ("Force switch to the last used input method and subtype") lets it hand control back after one utterance **[primary]** ([InputMethodService.java][aosp-ims]). Needs *no* accessibility permission. | User must enable it in keyboard settings and switch to it (globe key / IME picker); two keyboards is friction. A voice-only IME can declare a `voice` subtype so that keyboards with a "switch to voice IME" mic key jump to it. Precedent: FUTO Voice Input integrates as an "IME with `voice` subtype mode" (and through the `RECOGNIZE_SPEECH` intent) and is invoked from the mic key of supporting keyboards (FUTO Keyboard, HeliBoard, FlorisBoard, AnySoftKeyboard, Unexpected Keyboard, AOSP Keyboard; Grammarly and SwiftKey with caveats). Its README lists **Gboard and Samsung Keyboard as incompatible** — described as "hardcoded" to Google's / Samsung's own voice input — so this hand-off does not reach the two most common keyboards **[secondary — project README read directly in the second pass]** ([FUTO voice-input][futo]). | **Ship as the second surface**: the no-accessibility path, the Advanced-Protection path, and the best live-typing path. |
| **`RecognitionService`** | Other apps calling `SpeechRecognizer` / `ACTION_RECOGNIZE_SPEECH` can use Just Talk's engine. Implement `onStartListening`/`onStopListening`/`onCancel`; record through the caller's attribution (`setNextAttributionSource(callback.getCallingAttributionSource())`); default one concurrent session **[primary]** ([RecognitionService.java][aosp-recognitionservice]). | Callers must target it explicitly (`createSpeechRecognizer(ctx, ComponentName)`; needs `<queries>` on target 30+) or the user must make it the system voice-input default, which on current Android is tied to the selected assistant **[secondary]** ([AAOS voice interaction guide][aosp-via], developer reports). `SpeechRecognizer` is "not intended to be used for continuous recognition" **[primary]** ([SpeechRecognizer.java][aosp-speechrecognizer]). | **Ship, low priority** — cheap, and makes Just Talk the engine behind other keyboards' mic buttons where the user allows. |
| **`ACTION_RECOGNIZE_SPEECH` activity** | Shows in the chooser when apps fire the classic voice-input intent. | Rarely used by modern apps. | Bundle with the above. |
| **`VoiceInteractionService` / Assistant role** | Explicit while-in-use exemption ("an app which provides the VoiceInteractionService") and elevated-FGS treatment in Android 17 audio hardening **[primary]** ([d-fgs-bg], [d-a17audio]); trusted `TYPE_VOICE_INTERACTION` window; long-press power/home, corner swipe invocation. | The assistant role cannot be requested with a dialog — only a Settings deep link **[secondary]** (developer reports; [AOSP roles][aosp-roles] **[primary·snippet]**). It *replaces Gemini* as the user's digital assistant. | **Optional "power user" mode**, never required. |
| **Quick Settings tile (`TileService`)** | One swipe + tap from anywhere; `requestAddTileService()` (API 33) prompts to add it **[background]**. Live Updates guidance itself recommends "an app widget or a custom Quick Settings tile" for quick access **[primary]** ([Live Updates][d-live]). | A tile click is not a visible-activity state; on target 34+ `startActivityAndCollapse` needs a `PendingIntent` **[background]**. If the accessibility service is running, the tile just messages it in-process; otherwise go through a trampoline activity. | **Ship** (toggle bubble, start dictation, snooze). |
| **App shortcuts** (static, dynamic, pinned) | Launcher long-press: "Dictate a note", "Transcribe audio file", "Pause bubble for 1 h". | Launches an activity. | **Ship.** |
| **Glance app widget** | Home-screen mic button; "starts by interacting with app widgets" is a while-in-use exemption **[primary]** ([d-fgs-bg]). | Android 17 is reported to cap widget bitmap memory; the formula given in the first draft (6 × w × h bytes) could not be re-confirmed in the second pass, so re-read the page before relying on it **[unverified]** ([d-a17all]). | **Ship** (quick note → clipboard/Notes). |
| **Live Updates** (Android 16, API 36) | Status-bar chip + top-of-shade + lock-screen presence for an ongoing activity. Requires `POST_PROMOTED_NOTIFICATIONS`, `setRequestPromotedOngoing(true)`, standard/BigText/Call/Progress/Metric style, ongoing, title, no custom views, not colorized; `canPostPromotedNotifications()`; chip text via `setShortCriticalText` **[primary]** ([Live Updates][d-live]). | "Use Live Updates for activities that are ongoing, user-initiated, and time-sensitive"; "Don't use Live Updates to offer accelerated access to app functionality"; "quick access to app features" is listed as inappropriate **[primary]** (same). | **Use only while a dictation/transcription is actually running** (elapsed time, "Transcribing…"). A permanent "tap to talk" chip would violate the guidance. |
| **Bubbles API** (API 30) | System-managed floating bubble. | "Android only allows you to bubble conversations"; the "bubble anything" work in Android 16/17 is a user-driven tablet feature, not a developer API **[secondary]** ([Android Authority][aa-bubble]). | **Do not use** for the dictation bubble. |
| **Notification actions** | Ongoing notification with "Dictate" / "Paste last" actions; tapping a notification action is a while-in-use exemption **[primary]** ([d-fgs-bg]). | `POST_NOTIFICATIONS` runtime permission (Android 13+) **[background]**; users can dismiss FGS notifications. | **Ship** — it is also the universal fallback when the bubble is off. |
| **Hardware keys via `onKeyEvent`** | With `FLAG_REQUEST_FILTER_KEY_EVENTS` + `canRequestFilterKeyEvents`, the service sees key events "before they are passed to the device policy, the input method, or applications" and can consume them **[primary]** ([AccessibilityService][ref-a11yservice]). Enables push-to-talk on volume keys, headset button, and **external-keyboard hotkeys** (the Wispr-desktop interaction, on tablets/DeX/Chromebooks). | Only events the policy would pass to the user are filtered (`FLAG_PASS_TO_USER`), i.e. not while the device is non-interactive **[primary]** ([AccessibilityInputFilter.java][aosp-aif]); services have 500 ms to answer (`ON_KEY_EVENT_TIMEOUT_MILLIS`) **[primary]** ([KeyEventDispatcher.java][aosp-ked]); down/up must be handled as a pair. One developer removed an unused `flagRequestFilterKeyEvents` declaration in the belief that it "is what makes Android warn the user that the app can observe what they type" **[secondary]** ([screen_translate PR #21][st-pr]). *Second pass: that is not what current AOSP does.* The Android 16 consent dialog is a fixed layout with two generic items ("View and control screen", "View and perform actions") and does not read the service's capabilities; the per-capability string "Observe text you type" still exists in framework resources (`capability_title_canRequestFilterKeyEvents`, exposed through `AccessibilityServiceInfo.getCapabilityInfos()`) and may still be displayed by OEM settings apps or old releases **[primary]** ([AccessibilityServiceWarning.java][aosp-asw], [strings.xml][aosp-strings]). | **Ship as opt-in**, off by default, explained honestly. A separate build flavour / second service purely to avoid a consent-screen warning is probably unnecessary on AOSP-based Android 13+ (see left); check the Samsung and Xiaomi consent screens before deciding. |
| **Accessibility button / gesture / shortcut** | `FLAG_REQUEST_ACCESSIBILITY_BUTTON` (API 26): system-drawn floating button or nav-bar button, two-finger swipe-up, volume-keys hold shortcut. | One target per shortcut slot; competes with other services. | **Do not use as a dictation trigger** *(corrected 2026-12-24, addendum 11)*: a service that requests the button loses the shortcut whenever it is switched off, and that shortcut is the only quick way to resume after a banking pause. The first two passes said "ship" as a no-bubble summon (the hex proposal makes it the default **[secondary]** [hex #2730][hex-2730]). |
| **Samsung side key / S Pen, Pixel Quick Tap** | Users can map side-key double-press or long-press, and Quick Tap, to "open app" → Just Talk's trampoline "start dictation" activity **[background]**. | No public API to register; user configuration only. S Pen remote (Air actions) SDK status on 2025+ devices unverified. | **Document in onboarding**; no code dependency. |
| **Text selection toolbar (`ACTION_PROCESS_TEXT`, API 23)** | "Just Talk: rewrite / fix / translate" on any selected text; returns replacement text when not read-only **[background]**. | Appears in an overflow menu in many apps. | **Ship** — a no-accessibility route to Command-Mode-style editing. |
| **Share target (`ACTION_SEND` audio/text)** | Transcribe shared voice notes and audio files; clean up shared text. | — | **Ship** — high value, zero policy risk. |
| **Wear OS** | Tile/complication to capture on the watch and insert on the phone; Live Updates are bridged to Wear OS **[primary]** ([Live Updates][d-live]). | Separate app, Data Layer sync; not researched in depth. | **Later.** |
| **Android Auto / Automotive** | — | Car apps are restricted to template categories; accessibility overlays do not project. ECM is not applied on Automotive/Leanback **[primary]** ([EnhancedConfirmationService.java][los-ecs]). Not researched further. | **Out of scope.** |
| **Tasker / automation** | Exported, permission-guarded intents and a Tasker plugin: start/stop dictation, set mode, get last transcript. | Background starts must go through the running service or a notification/activity. | **Ship** — "maximum customisability" audience. |

---

## 6. Google Play policy and platform gatekeeping

> support.google.com could not be opened directly for this report. Policy text below is from search-engine excerpts of the official pages and from press; **exact current wording must be re-read before submission**.

### 6.1 Accessibility API policy

- Only services "designed to help people with disabilities access their device or otherwise overcome challenges stemming from their disabilities" may declare `android:isAccessibilityTool="true"`. Tools are exempt from the prominent-disclosure/consent requirement; every other app using the API must show a prominent in-app disclosure, obtain consent, and complete the Accessibility declaration in Play Console (with a demonstration video) **[primary·snippet]** ([Play: Use of the AccessibilityService API][play-a11y]). The Permissions Declaration Form has been required since 3 Nov 2021 for apps targeting Android 12+ **[primary·snippet]** (same).
- Not allowed with the API: bypassing Android privacy/security controls or changing settings without permission; recording remote call audio; and apps that "autonomously initiate, plan, and execute actions or decisions" (with an exemption for declared tools serving their disability purpose) **[primary·snippet]** (same).
- **29 Oct 2026 policy announcement**: Google "clarified the policy summary on the isAccessibilityTool flag usage and disclosure requirements based on app designation", with at least 30 days to comply **[primary·snippet]** ([Play policy announcements][play-ann]). The revised text was not obtained (second pass: a fresh search confirms the announcement page and its one-line summary, nothing more).
- `isAccessibilityTool` is a manifest attribute read at API 31+: "Indicates if the service is used to assist users with disabilities" **[primary]** ([AccessibilityServiceInfo][ref-a11yinfo]).

**How comparable apps present themselves**

- Wispr Flow's Play listing (as excerpted by search engines and third-party listing mirrors, not read on Google Play itself; the first quotation is abridged from a longer list of purposes): "Wispr Flow uses the Accessibility Service exclusively for detecting text fields, and diagnostics and crash logging" and "Wispr Flow does NOT use the Accessibility Service to collect, store, or share any personal data from other apps when dictation is not active"; its help centre has an article titled "Why Does Google Play Keep Asking About Wispr Flow Permissions?" and another on re-verifying permissions after updates **[primary·snippet]** ([Play listing][wispr-play], [help centre][wispr-perm], [re-verify][wispr-reverify]). Data-safety summary: may share "Personal info, Financial info and 5 others", may collect "Personal info, Audio and 5 others" **[primary·snippet]** ([Play listing][wispr-play]).
- Typeless's listing carries a consent-style sentence ("With your consent, Typeless uses accessibility access to detect the active keyboard and text field and insert your dictated text…") **[primary·snippet]** ([Play listing][typeless-play]).
- Both read like the **non-tool route** (prominent disclosure + declaration) rather than a claimed accessibility tool **[inference — neither manifest's `isAccessibilityTool` value was inspected]**.
- Password managers are the long-standing precedent for non-tool use: Chromium even has a dedicated state for it (`isOnlyPasswordManagersEnabled`) **[primary]** ([AccessibilityState.java][chromium-state]). Their primary mechanism is the Autofill framework, with accessibility as a disclosed fallback **[background]**.

**The `isAccessibilityTool` decision for Just Talk**

| | Declare as accessibility tool | Do not declare (disclosure route) |
|---|---|---|
| Play review | Must genuinely be designed for people with disabilities; mis-declaring is an enforcement risk. One press report attributes to Google a list of qualifying categories that includes "voice-based input tools" alongside screen readers, switch input and Braille **[secondary — single source; the wording could not be found on a Google page or in other coverage during the second pass, so treat it as unverified]** ([The Hacker News, Mar 2026][thn-mar]). Play's policy page is excerpted as defining accessibility tools as apps whose primary purpose is to support users with disabilities **[primary·snippet]** ([play-a11y]). | Standard path used by overlay/dictation/password apps: disclosure screen, consent, declaration form + video. |
| Android 17 Advanced Protection Mode | Keeps working. | **Blocked** when the user turns Advanced Protection on (the dialog text is reported as "Restricted by Advanced Protection Program"); several outlets also report that an existing grant is revoked **[primary·snippet + secondary]** ([Google blog][g-apm], [Android Authority][aa-apm], [heise][heise-apm], [THN Mar 2026][thn-mar], [THN Oct 2026][thn-oct], [Security Affairs][secaff]). |
| Views marked accessibility-data-sensitive (API 34+) | Visible. | Hidden **[primary]** ([AccessibilityInteractionController.java][aosp-aic]). |
| Enabling the service during an untrusted phone call (Android 16+) | Allowed. | Blocked **[primary]** ([EnhancedConfirmationService.java][los-ecs]). |
| Autonomous-action restriction | Exempt for core purpose. | Applies — matters for any future "agent" features (e.g. "send it", multi-step commands). |

Recommendation: **build to the stricter non-tool bar regardless** (disclosure, consent, minimal data, declaration), and separately pursue tool status only if the product is honestly positioned and engineered as an assistive voice-input tool (full hands-free operation, switch/voice-access-grade coverage, accessibility testing). This is a product-positioning decision for the owner, with legal/policy review; it should not be assumed.

### 6.2 Installation-source gatekeeping (matters for betas, GitHub releases, F-Droid-style distribution)

| Mechanism | Version | Effect | Source |
|---|---|---|---|
| **Restricted settings** | Android 13–14 | Apps installed from a local/downloaded file get `OP_ACCESS_RESTRICTED_SETTINGS = MODE_ERRORED`; the accessibility toggle is greyed out until the user opens App info → ⋮ → "Allow restricted settings". | **[primary]** [InstallPackageHelper.java][aosp-iph]; **[secondary]** [hex #2730][hex-2730] |
| **Enhanced Confirmation Mode** | Android 15+ | Guarded settings widen to: SMS permissions, `BIND_DEVICE_ADMIN`, **accessibility service**, notification access, **`SYSTEM_ALERT_WINDOW`**, usage stats, dialer/SMS roles. Guarded when the install source is a local/downloaded file or the installer is not on the OEM allowlist; "ECM doesn't consider a transitive chain of trust for install sources". | **[primary]** [EnhancedConfirmationService.java][los-ecs]; **[secondary]** [Android Authority][aa-ecm], [Android Police][ap-ecm] |
| **In-call protection** | Android 16+ | During a call with a non-contact, enabling an accessibility service or "install unknown apps" is blocked unless the app is an accessibility tool. | **[primary]** [EnhancedConfirmationService.java][los-ecs]; **[secondary]** [Android Authority][aa-calls] |
| **Play Protect enhanced fraud protection** | Piloted by country since Feb 2024 (Singapore, then Thailand, Brazil, India; all users in Malaysia Apr 2026). Second pass: Google's 2025 ecosystem-safety report is excerpted as saying the feature now covers 185 markets / 2.8 billion devices, so assume it applies almost everywhere **[primary·snippet]** | Blocks *installation* of internet-sideloaded apps (from a browser, messaging app or file manager) that declare `RECEIVE_SMS`, `READ_SMS`, notification-listener or **accessibility**. | **[secondary]** [TechCrunch, Oct 2024][tc-fraud], [Google Malaysia, Apr 2026][g-my], [CSA Singapore][csa-sg], [Google 2025 report][g-safe2025] |
| **Android developer verification** | Enforced from 30 Sep 2026 in Brazil, Indonesia, Singapore, Thailand; global in 2027 | Apps must be registered by a verified developer to install on certified devices; unverified apps need ADB or the one-time "advanced flow" (developer mode, restart, a one-day wait, then re-authentication; available from Aug 2026). | **[primary·snippet]** [Android Developers Blog][d-devverif], [FAQ][d-devverif-faq], [Mar 2026 post][d-devverif-mar]; **[secondary]** [Android Authority][aa-devverif] |
| **Advanced Protection Mode** | Android 16 (API), accessibility lock in Android 17 | `AdvancedProtectionManager.isAdvancedProtectionEnabled()` + callback, permission `QUERY_ADVANCED_PROTECTION_MODE` **[primary]** ([AdvancedProtectionManager.java][aosp-apm]). Blocks sideloading; from Android 17 blocks non-tool accessibility services ("Accessibility Protection") **[primary·snippet]** ([Google blog, 1 Oct 2026][g-apm]) **[secondary]** ([Android Authority][aa-apm], [THN][thn-mar]). The Android 17 developer behaviour-change pages read in the first pass do not mention it, and the Android 16 QPR1 `AdvancedProtectionManager` has no accessibility feature id, so developer-facing detail (how the tool check is made, whether a callback fires) is still missing. | see cells |

Implication: **Google Play (with a verified developer account) must be the primary channel.** A sideloaded accessibility app now faces up to four separate walls. A second reason: a sideloaded build with accessibility enabled trips an extra family of bank checks (Singapore, Malaysia, Wise, Paytm and several European banking SDKs), so any GitHub or F-Droid build should carry that warning *(corrected 2026-12-24, addendum 11)*. Play-installed apps are not subject to restricted settings/ECM **[inference from the install-source checks]**. The onboarding must still detect and explain each wall for testers on sideloaded builds. A maintainer comment on an open-source dictation project says of its sideloaded preview build that "play protect has flagged it before over a permission" **[secondary — one comment, which permission is not stated]** ([hex #2730][hex-2730]).

### 6.3 Foreground-service, permission and data declarations

- Apps targeting Android 14+ must declare each FGS type in Play Console (App content → Foreground service permissions) with a description and video **[primary]** ([FGS types][d-fgs-types]). `microphone` fits ("Continue microphone capture from the background, such as voice recorders or communication apps"). Avoid `specialUse` — it requires a reviewed justification.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` is a Play-restricted permission with a short list of acceptable uses; the exact list was not retrievable. dontkillmyapp warns: "Devs cannot ask for it automatically as they risk being kicked out from the Play Store due to policy violations" **[secondary]** ([dontkillmyapp Samsung][dkma-samsung-user]). The first draft said Typeless declares it (from a third-party app listing for 2.13.0); the second pass could confirm `SYSTEM_ALERT_WINDOW` in that listing but not this permission, so treat the claim as **[unverified]** (the "Background access" step described in [hex #2730][hex-2730] is consistent with a battery-exemption request but does not prove the manifest entry). Safer: do not declare it; deep-link to the system battery-optimisation list / app-info battery page and let the user choose.
- Play restricted-permission rules in general: do not deny "a reasonable alternative" to a user who declines; the app must remain functional **[primary·snippet]** ([Play permissions policy][play-perm]). → Just Talk must be useful without accessibility (keyboard, share target, tile, in-app notes).
- Data safety: audio and transcripts are user data. If audio is sent to a server it must be declared as collected (and, depending on vendor terms, shared). The precise treatment of purely on-device/ephemeral processing was not re-read **[open question]**. Wispr's own form lists audio as collected **[primary·snippet]** ([Play listing][wispr-play]).
- Payments: Wispr sold subscriptions only on its website until about mid-September 2026; Android upgrades now go through Google Play, and web subscriptions are also honoured *(corrected 2026-12-24, addendum 13)* **[primary·snippet, via addendum 13 §3.12]**; Just Talk's billing approach is a separate policy question outside this track.

---

## 7. Reliability: staying alive and noticing when you are not

### 7.1 The single most important fact

**A force stop removes the accessibility service from the enabled list.** `AccessibilityManagerService.onPackagesForceStoppedLocked` removes the package's components from the enabled-services set and persists `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` **[primary]** ([AccessibilityManagerService.java][aosp-ams]). The user must go back to Settings and toggle it on again; an app cannot re-enable itself. Any OEM "optimiser" that force-stops (as opposed to merely killing the process) therefore produces exactly the complaint every accessibility-based app gets: *"it turned itself off"*. Android 15 additionally cancels pending intents and disables widgets on force stop, and exposes `ApplicationStartInfo.wasForceStopped()` **[primary]** ([Android 15 changes][d-a15all]).

Wispr's documentation, as compiled in the field guide, is consistent with the pattern: "On Samsung and other OEM devices, the system can silently drop Flow's accessibility connection without any in-app warning" (a notification and a warning triangle on the bubble now lead to accessibility settings), a help article on re-verifying permissions after updates, and OEM-specific setup steps (Samsung: Unrestricted + "Never sleeping apps" + disable "Put unused apps to sleep"; Xiaomi: Autostart + no battery restrictions) **[secondary]** ([field guide][wfg], [re-verify][wispr-reverify]).

A plain process kill (low memory, swipe from recents on stock Android) is different: the service stays enabled and the system rebinds it **[background — rebind-after-crash logic was seen in AMS but not traced end-to-end]**.

### 7.2 OEM background killers (dontkillmyapp.com, Urbandroid; repo read directly)

| OEM (rank) | Behaviour reported | User-side fix | Source |
|---|---|---|---|
| Huawei (#1) | PowerGenie "kills everything not whitelisted" (EMUI 9+); `HwPFWService` force-stops apps holding a wakelock > 60 min unless the tag is whitelisted (`AudioMix`, `AudioIn`, `AudioDup`, `AudioDirectOut`…). | App launch → "Manage manually", all three toggles on. | [explanation][dkma-huawei], [dev][dkma-huawei-dev] |
| Xiaomi (#2) | "non-standard background process limitations and non-standard permissions… no APIs and no documentation". | Autostart (MIUI 14: "Settings > Apps > Your app > App permissions > Background autostart"); battery saver "No restrictions"; lock the app in recents. Autostart state can be probed with [XomaDev/MIUI-autostart][miui-autostart] (tested up to MIUI 14 per the page). | [explanation][dkma-xiaomi-expl], [user][dkma-xiaomi-user], [dev][dkma-xiaomi-dev] |
| OnePlus (#3) | "one of the most severe background limits on the market"; "those settings even got reset with firmware updates". | Lock in recents; disable battery optimisation (may revert). | [explanation][dkma-oneplus] |
| Samsung (#4) | "After 3 days any unused app will not be able to start from background"; the "Put unused apps to sleep" option "is the major headache we see on Samsung"; "Samsung may re-add them later after a firmware update". Android 11: "Apps can no longer hold wake lock in foreground services". **Note added by dontkillmyapp in July 2024**, quoting a Samsung statement from a May 2023 Android Developers Blog post ([link][g-bgwork]): from One UI 6.0, foreground services of apps that target Android 14 and follow its foreground-service policy are "guaranteed to work as intended". Android 14 adds Good Guardians (Memory/Battery Guardian). Dev guidance: "No known solution on dev end". | Battery → Background usage limits → add to **Never sleeping apps**; disable **Put unused apps to sleep**; App info → Battery → **Unrestricted**. | [explanation][dkma-samsung], [user][dkma-samsung-user] |
| Oppo / ColorOS | "Background services are being killed (including accessibility services, which then need re-enabling) every time you turn the screen off" (the page says its information is only for the Oppo F1S, a 2016 device). | Pin in recents; startup manager; battery optimisation off; persistent notification. | [user][dkma-oppo-user], [explanation][dkma-oppo] |
| Vivo, Realme | Autostart managers; power-saving modes kill background apps. | Vivo: Settings → More settings → Applications → Autostart; Realme: Settings → Battery → App battery management. | [vivo][dkma-vivo], [realme][dkma-realme] |

(These are community reports of varying age **[secondary]**; device-specific paths change between firmware versions.)

### 7.3 What Just Talk should do about it

1. **Health model, always visible.** A single "Just Talk status" screen and bubble state derived from: accessibility enabled? (`AccessibilityManager.getEnabledAccessibilityServiceList`), service connected (`onServiceConnected` heartbeat), mic permission, notification permission, battery-optimisation state (`PowerManager.isIgnoringBatteryOptimizations`), last exit reason (`ActivityManager.getHistoricalProcessExitReasons` → `ApplicationExitInfo`, API 30 **[background]**; Android 17 memory-limiter kills are reported as `REASON_OTHER` with a description containing "MemoryLimiter:AnonSwap", and a dedicated `REASON_MEMORY_LIMITER` is described for Android 17 QPR2 (API 37.2) **[primary·snippet — second pass, two official pages seen only as search excerpts]** [d-a17all], [d-a17mem]), Advanced Protection state (API 36).
2. **Tell the user what happened, specifically.** "Samsung put Just Talk to sleep on Tuesday at 14:02 and switched off its accessibility access. Two taps fix it permanently →". A generic "Oops, something isn't right" is not enough. (The [field guide][wfg] reports that wording in Wispr Flow when the wrong toggle is used **[secondary]**.)
3. **A fallback notifier that survives the service.** When the service is disabled, the app has no running code. Options: a periodic WorkManager check (not killed-proof), a check on every app open / tile click / widget tap / keyboard open, and a "Just Talk isn't running" hint in the optional keyboard surface.
4. **OEM-aware guided fix-it**, keyed on `Build.MANUFACTURER` + One UI/HyperOS/ColorOS version, with deep links where intents exist and screenshots where they do not. Re-run it after OS updates (OEMs reset these lists).
5. **Use the foreground service during capture only**; do not keep a permanent FGS just to stay alive — the accessibility binding already keeps the process at bound-foreground-service priority while the screen is on **[primary]** ([AccessibilityServiceConnection.java][aosp-asc]), and a permanent notification is a known irritant.
6. **Battery-optimisation exemption is optional and user-initiated** (link to settings; see §6.3).
7. **Process death mid-dictation.** Stream audio to a local ring buffer / temp file as it is captured and keep the pending transcript in a small on-disk journal, so a kill loses at most the last second and the text can be offered on restart. Never hold the only copy of a transcript in memory.
8. **Direct Boot.** Not needed: dictation is meaningless before first unlock. Keep the service non-direct-boot-aware (credential-encrypted storage only); the system binds enabled services after unlock **[background]**. Per the field guide, Wispr's bubble starts automatically on device boot when accessibility is granted, and after a background kill it restarts the next time the app is brought to the foreground if the user is signed in and accessibility is still enabled **[secondary]** ([field guide][wfg]; *second pass: the first draft's "after app updates" is not in the cited chapter*).
9. **Memory.** Android 17's app memory limiter makes a large in-process speech model a kill risk **[primary]** ([d-a17all]). Load models on demand, prefer memory-mapped weights, release after an idle timeout, and consider a separate `:engine` process so that a model OOM never takes down the accessibility service (and therefore the bubble).

---

## 8. On-device AI services the platform offers

| Option | What it is | Availability | Usable from a bubble over another app? |
|---|---|---|---|
| **ML Kit GenAI Speech Recognition** | Basic mode: a traditional on-device model, on most devices with API 31 or higher. Advanced mode: Gemini Nano, with "broader language coverage and better quality", on Pixel 10 only at the time of the post. Artifact `com.google.mlkit:genai-speech-recognition:1.0.0-alpha1` at announcement; streaming `PartialTextResponse`/`FinalTextResponse`; `AudioSource.fromMic()` **[primary]** ([Android Developers Blog, 21 Jul 2026][d-ondevice-blog]). Second pass: the official page now shows `1.0.0-alpha2` and still lists Pixel 10 as the only Advanced-mode device ("more devices in development") **[primary·snippet]** ([ML Kit speech recognition][mlkit-speech]). | Alpha/beta API; device- and locale-dependent; model downloaded by AICore. | **Probably not.** Official docs: inference is permitted only when the app is the top foreground application; background use "including using a foreground service" returns `ErrorCode.BACKGROUND_USE_BLOCKED` (the Embeddings API is the stated exception) **[primary·snippet]** ([ML Kit GenAI overview][mlkit-genai]). Quotas: `BUSY` and `PER_APP_BATTERY_USE_QUOTA_EXCEEDED`; one developer report measured `BUSY` after ~36–41 consecutive Prompt API generations on a Pixel 10 Pro XL with the app in the foreground **[secondary]** ([mlkit#1070][mlkit-issue], opened 9 Aug 2026, no Google reply visible; [notes][mlkit-notes]; [aicore-radar][aicore-radar]). Whether Basic-mode speech recognition is subject to the same gate is unverified. |
| **ML Kit GenAI Prompt / Rewriting / Proofreading / Summarization (Gemini Nano)** | Prompt API `genai-prompt:1.0.0-beta3`, structured output, `ModelPreference.FULL/FAST`; Gemini Nano "now running on over 140 million devices"; Gemini Nano 4 on the Gemma 4 architecture **[primary]** ([blog][d-ondevice-blog]). | Supported flagship devices only. | Same foreground-only limits **[secondary]**, and a visible keyboard counts as background ([WMKeyboard #804](https://github.com/wasi-master/wmkeyboard/issues/804)) *(corrected 2026-12-24, addendum 15)*. Fine for in-app screens (history, notes, rewriting inside Just Talk's own activity). |
| **Platform `SpeechRecognizer`** | `createOnDeviceSpeechRecognizer(Context)` (API 31; throws `UnsupportedOperationException` if `!isOnDeviceRecognitionAvailable`), `checkRecognitionSupport`, `triggerModelDownload` (API 33). Intent extras include `EXTRA_PARTIAL_RESULTS`, `EXTRA_BIASING_STRINGS`, `EXTRA_ENABLE_FORMATTING`, `EXTRA_SEGMENTED_SESSION`, `EXTRA_AUDIO_SOURCE` (feed your own audio), `EXTRA_REQUEST_WORD_TIMING`, `EXTRA_ENABLE_LANGUAGE_DETECTION`, silence-length extras **[primary]** ([SpeechRecognizer.java][aosp-speechrecognizer], [RecognizerIntent.java][aosp-recognizerintent]). | Whatever recognition service the device ships (Google's on Pixel/most GMS devices). Main-thread only; "not intended to be used for continuous recognition"; error codes 1–15 incl. `ERROR_RECOGNIZER_BUSY`, `ERROR_TOO_MANY_REQUESTS`, `ERROR_LANGUAGE_UNAVAILABLE`. | **Yes in principle** — it is a bound system service, not gated on the caller being the top app **[inference — test]**. Quality and extras support vary by implementation; no custom vocabulary beyond biasing strings; no control over the model. Good as a **zero-download offline fallback**, not as the headline engine. |
| **Bundled model (Whisper-/Parakeet-/Moonshine-class) on LiteRT or ONNX Runtime** | App ships and runs its own model. | Everywhere; quality/latency scale with SoC. | **Yes.** Only route to guaranteed offline dictation everywhere — the gap in Wispr (its requirements list an internet connection and say offline transcription is not available **[secondary]** [field guide][wfg]; Wispr's own first-dictation article is excerpted as saying dictation needs an internet connection). |

**Acceleration.** NNAPI is deprecated as of Android 15; Google's migration guide points to LiteRT (TensorFlow Lite) in Google Play services with the GPU delegate **[primary·snippet]** ([NNAPI migration guide][d-nnapi]). For Qualcomm NPUs, the LiteRT Qualcomm AI Engine Direct (QNN) accelerator replaced the older TFLite QNN delegate; Google's Nov 2025 post reports 90 supported ops and 64 of 72 benchmark models fully delegated **[secondary]** ([Google Developers Blog][litert-qnn]). MediaTek/Google Tensor NPU delegate status was not verified. Android 17 also makes native libraries loaded with `System.load` read-only-required for target 37 **[primary]** ([d-a17]) — do not download and `dlopen` code; ship delegates in the APK/feature modules and download only weights.

**Design consequence.** Engine abstraction with at least four back-ends: cloud (best quality), bundled on-device (offline, private), platform `SpeechRecognizer` (free fallback), ML Kit GenAI (opportunistic, in-app only until the foreground gate is proven not to apply). The cleanup/formatting LLM step needs the same abstraction; Gemini Nano cannot be assumed from the bubble.

---

## 9. Recommended integration architecture

```
                         ┌───────────────────────────────────────────────┐
  user's keyboard        │  JustTalkAccessibilityService  (main process) │
  (Gboard, Samsung…) ◄───┤  flags: INPUT_METHOD_EDITOR,                  │
        ▲                │         RETRIEVE_INTERACTIVE_WINDOWS,         │
        │ same startInput│         REPORT_VIEW_IDS,                      │
        │                │         (opt-in) REQUEST_FILTER_KEY_EVENTS    │
  focused editor ────────►  • FocusTracker: onStartInput / findFocus     │
        ▲                │  • OverlayController: TYPE_ACCESSIBILITY_     │
        │ commitText…    │    OVERLAY (13) / SurfaceControl attach (14+) │
        └────────────────┤  • Inserter: A11y commit → judge → paste      │
                         │    if failed → set-text if empty → hold       │
                         │  • KeyTriggers, HealthMonitor                 │
                         └───────┬───────────────────────────┬───────────┘
                                 │ start on user gesture     │ binder
                         ┌───────▼────────────┐      ┌───────▼───────────────┐
                         │ DictationService   │      │ :engine process       │
                         │ FGS type=microphone│─────►│ cloud / bundled model │
                         │ AudioRecord        │ PCM  │ / SpeechRecognizer /  │
                         │ VOICE_RECOGNITION  │      │ ML Kit (in-app only)  │
                         │ notification +     │      └───────────────────────┘
                         │ Live Update (16+)  │
                         └────────────────────┘
  Secondary surfaces (no accessibility needed): JustTalkIME (voice keyboard, voice subtype,
  switchToPreviousInputMethod) · QS tile · widget · app shortcuts · notification actions ·
  ACTION_PROCESS_TEXT · share target · RecognitionService · Tasker intents · (optional) assistant role
```

*Diagram corrected 2026-12-24, addenda 11 and 14: the accessibility-button flag is not requested (it would break the shortcut that resumes a paused service), and the inserter judges each write before trying another.*

| Job | Surface | Why |
|---|---|---|
| Know that a text field is active | Accessibility IME `onStartInput` (+ node tree for geometry/type) | Same signal the keyboard gets; works without a soft keyboard. |
| Show the bubble | `TYPE_ACCESSIBILITY_OVERLAY`; window-attached overlay on 14+ | No overlay permission; trusted; above the IME; survives `HIDE_OVERLAY_WINDOWS`. |
| Capture audio | `microphone` FGS started from the service on a user gesture; `VOICE_RECOGNITION` | Policy-clean, screen-off capable, Android 17 audio-hardening compliant. |
| Insert text | `AccessibilityInputConnection.commitText` → ladder | Widest route, clipboard-free, but not universal and not self-confirming *(corrected 2026-12-24, addendum 14)*. |
| Live partials | Overlay preview by default; optional commit/delete emulation; true composing only in the IME surface | API limit. |
| Edit selected text by voice | `getSurroundingText` + `commitText`; `ACTION_PROCESS_TEXT` without accessibility | Brings Command-Mode-style editing to Android. |
| Hands-free trigger | Opt-in `onKeyEvent` (volume, headset, external keyboard); QS tile; side-key mapping | No bubble needed in games/fullscreen. The accessibility shortcut is reserved for pause and resume *(corrected 2026-12-24, addendum 11)*. |
| Work without accessibility | Voice IME; share/process-text; tile → in-app capture → clipboard | Play "reasonable alternative"; Advanced Protection users; cautious users. |
| Ongoing status | FGS notification; Live Update only during an active session | Guideline-compliant. |
| Survive | Health monitor + OEM guided fixes + journaled transcripts + separate engine process | Force-stop reality. |

**Permission budget (Play build):** `RECORD_AUDIO` (runtime), `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, `POST_NOTIFICATIONS` (runtime), `POST_PROMOTED_NOTIFICATIONS`, `INTERNET` (cloud engines; absent in an "offline flavour"), `BIND_ACCESSIBILITY_SERVICE` on the service, `BIND_INPUT_METHOD` on the IME, optionally `QUERY_ADVANCED_PROTECTION_MODE`. **Not requested:** `SYSTEM_ALERT_WINDOW`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `RECEIVE_BOOT_COMPLETED` (the system rebinds the service), `QUERY_ALL_PACKAGES`, any SMS/contacts/location permission, accelerometer.

**Accessibility service configuration (minimum necessary):** event types limited to focus, click, window and text changes (`typeViewTextChanged` is the witness that an insert landed; its handler only records time, window and count; take selection from `onUpdateSelection`) *(corrected 2026-12-24, addendum 14)*; `canRetrieveWindowContent=true`; `notificationTimeout` 0 with coalescing in the service, so that witness is not delayed; no `packageNames` filter by default but a user block-list enforced first thing in the event handler; `canRequestFilterKeyEvents` only in the opt-in configuration; `isAccessibilityTool` per the decision in §6.1; `android:description`/`summary` written in plain language because they are shown on the system consent screen.

---

## 10. Risk register

| # | Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|---|
| R1 | Play rejects or later removes the app over Accessibility API use | Medium | Critical | Follow the non-tool route fully (disclosure, consent, declaration, video); minimal event types; no screen-content upload by default; keep a fully functional non-accessibility mode (IME + share + tile) so the listing can survive with the service disabled. Re-read the 29 Oct 2026 policy text before submission. |
| R2 | Android 17 Advanced Protection blocks the service for non-tool apps | High for AAPM users (a minority, security-conscious) | High for them | Detect with `AdvancedProtectionManager`; switch those users to the IME surface automatically; evaluate tool designation honestly. |
| R3 | OEM force-stop disables the service | High on Xiaomi/Huawei/OnePlus/Oppo, medium on Samsung | High (silent failure) | §7.3 health model, guided fixes, exit-reason diagnostics, non-service entry points that notice and explain. |
| R4 | Accessibility-service mic privileges (bind flags) are tightened in a future release | Low–medium | High | Always use a typed FGS; trampoline-activity fallback; notification-action and IME start paths, both of which are documented exemptions. |
| R5 | `commitText` via accessibility misbehaves in specific apps (custom editors, games, remote desktops) | Medium | Medium | Three-outcome judge (verified, failed, unproven) + insertion ladder, one unverifiable write at most *(corrected 2026-12-24, addendum 14)*; per-app method override in settings; never lose the transcript. |
| R6 | No composing text → "live typing" feels worse than Gboard voice typing | Certain | Medium | Overlay preview by default; emulated live typing opt-in; true composing in the IME surface. |
| R7 | Clipboard fallback destroys user clipboard / shows system "copied" UI | Certain when used | Low–medium | Last rungs only; `EXTRA_IS_SENSITIVE`; clear after paste; tell the user. |
| R8 | Sideload walls (restricted settings, ECM, Play Protect, developer verification) block testers and non-Play users | High | Medium | Play as primary channel incl. closed/open testing tracks; verified developer account; in-app explainer for each wall. |
| R9 | Bubble drawn over lock screen, shade, or sensitive apps because accessibility overlays are top-layer | Medium (if not handled) | High (trust) | Explicit hide rules for keyguard/shade/fullscreen/blocked apps; tests per OEM skin. |
| R10 | Users perceive "can observe everything you type / view and control screen" consent text as intrusive | High | High | Plain-language pre-permission screen; data-flow diagram; local-only mode; open-source the accessibility module or publish an audit; no key-event filtering unless opted in. |
| R11 | ML Kit GenAI unusable from the bubble or the keyboard (foreground gate, quotas) | High (measured from a keyboard; bubble inferred) *(corrected 2026-12-24, addendum 15)* | Medium | Do not depend on it; bundled model + platform recogniser. |
| R12 | Android 17 memory limiter kills the process with a large model loaded | Medium | High (takes the bubble down) | Separate engine process; mmap; idle unload; quantised models sized per device class. |
| R13 | Android 17 background-audio hardening silently mutes earcons / focus requests | High if ignored | Low–medium | Play sounds and request focus only from the FGS with WIU; test with `cmd audio set-enable-hardening throw`. |
| R14 | Concurrent capture conflicts (other app records with a privacy-sensitive source, call active) | Medium | Medium | `VOICE_RECOGNITION` source; `isClientSilenced()` detection and clear messaging. |
| R15 | Bluetooth SCO switching degrades music / adds latency | Certain if auto-enabled | Medium | Phone mic by default; explicit per-device opt-in; prefer LE Audio. |
| R16 | Live Update misuse flagged (persistent quick-access chip) | Medium if misused | Medium | Only during active sessions. |
| R17 | Key-event filtering conflicts with another service (every key-filtering service receives each event and any one can consume it; all share the 500 ms window — [KeyEventDispatcher.java][aosp-ked]) or, on some OEM skins / old releases, adds "Observe text you type" consent text | Medium | Low–medium | Opt-in; detect conflicts; alternative triggers. |
| R18a | Banking/secure apps hide views (`accessibilityDataSensitive`) or users expect dictation there | Medium | Low | Explain; offer IME surface; never try to circumvent. *(corrected 2026-12-24, addendum 11)* |
| R18b | Banking and payment apps refuse to run while the accessibility service is enabled, bubble visible or not | Varies by country (FNB in South Africa and Google Pay India are known strict) | High for the bubble | One-tap pause that switches the service off (`disableSelf()`), plus a shortcut to resume; recommend the keyboard instead where a known-strict finance app is installed. A per-app block list does not help. *(corrected 2026-12-24, addendum 11)* |
| R18c | HSBC-group apps reject keyboards they do not recognise | Low, but certain for their customers | Medium for the keyboard | Keep the usual keyboard selected and dictate in Just Talk's own screen. *(corrected 2026-12-24, addendum 11)* |
| R19 | Policy facts in this report were read from snippets, not full pages | — | Medium | Re-verify §6 against live Play Console Help before design freeze. |

---

## 11. Per-Android-version capability matrix

| Capability / constraint | 13 (API 33) | 14 (API 34) | 15 (API 35) | 16 (API 36) | 17 (API 37) |
|---|---|---|---|---|---|
| Accessibility IME API (`FLAG_INPUT_METHOD_EDITOR`, `commitText`…) | ✔ introduced | ✔ | ✔ | ✔ | ✔ (source not readable; assumed) |
| `TYPE_ACCESSIBILITY_OVERLAY` via WindowManager | ✔ | ✔ | ✔ | ✔ | ✔ |
| `attachAccessibilityOverlayToDisplay/Window` (window-tracking overlays) | ✖ | ✔ | ✔ | ✔ | ✔ |
| `getBoundsInWindow`, `takeScreenshotOfWindow`, `onMotionEvent` | ✖ | ✔ | ✔ | ✔ | ✔ |
| Sensitive views hidden from non-tool services (`accessibilityDataSensitive`) | ✖ | ✔ | ✔ | ✔ | ✔ |
| Untrusted-touch blocking of SAW overlays (n/a to a11y overlays) | ✔ (since 12) | ✔ | ✔ | ✔ | ✔ |
| Clipboard copy confirmation UI | ✔ introduced | ✔ | ✔ | ✔ | ✔ |
| `POST_NOTIFICATIONS` runtime permission | ✔ introduced | ✔ | ✔ | ✔ | ✔ |
| FGS type must be declared; mic FGS creation checks while-in-use (`SecurityException`) | ✖ (BG-start rules from 12 apply) | ✔ | ✔ | ✔ | ✔ |
| SAW-based FGS exemption requires a *visible* overlay | ✖ | ✖ | ✔ (target 35) | ✔ | ✔ |
| Audio focus needs top app or FGS | ✖ | ✖ | ✔ (target 35) | ✔ | ✔ |
| Background audio hardening (playback/focus/volume need activity or FGS; WIU for target 37) | ✖ | ✖ | ✖ | ✖ | ✔ |
| Sideload: "Allow restricted settings" for accessibility | ✔ introduced | ✔ | superseded | — | — |
| Sideload: Enhanced Confirmation Mode (adds SAW, usage stats, roles; installer allowlist) | ✖ | ✖ | ✔ | ✔ | ✔ |
| Blocking a11y enable during untrusted calls (non-tools) | ✖ | ✖ | ✖ | ✔ | ✔ |
| Advanced Protection API | ✖ | ✖ | ✖ | ✔ | ✔ |
| Advanced Protection blocks non-tool accessibility services | ✖ | ✖ | ✖ | ✖ | ✔ (Google blog + press; no source code read) |
| Force stop also cancels PendingIntents / disables widgets; `wasForceStopped()` | ✖ | ✖ | ✔ | ✔ | ✔ |
| Edge-to-edge enforced for app activities | ✖ | ✖ | ✔ (target 35) | ✔ | ✔ |
| Large-screen resizability/orientation opt-out removed | ✖ | ✖ | ✖ | opt-out still possible **[background]** | ✔ removed (target 37) |
| Live Updates (promoted ongoing notifications) | ✖ | ✖ | ✖ | ✔ | ✔ (+ semantic colours) |
| App memory limiter | ✖ | ✖ | ✖ | ✖ | ✔ |
| `createOnDeviceSpeechRecognizer`, `EXTRA_AUDIO_SOURCE`, `EXTRA_SEGMENTED_SESSION` | ✔ | ✔ | ✔ | ✔ | ✔ |
| ML Kit GenAI Speech (Basic, API 31+) / Advanced (Gemini Nano devices) | ✔ / device-dependent | ✔ / dd | ✔ / dd | ✔ / dd | ✔ / dd |
| NNAPI | available | available | deprecated | deprecated | deprecated |
| Developer verification enforcement (certified devices; by country, not OS version) | from 30 Sep 2026 in BR/ID/SG/TH; global 2027 | same | same | same | same |

Sources for rows: §§1–8 above. Cells marked "(target N)" apply once Just Talk's `targetSdkVersion` reaches N; a new app in December 2026 will in practice target API 36 or 37.

---

## 12. Design implications for Just Talk

**Solve the reported Wispr-on-Android pain points with platform choices, not patches**

1. **Two permissions, not three.** Use `TYPE_ACCESSIBILITY_OVERLAY`; never ask for "Display over other apps". Shorter onboarding, no ECM double-wall, no vanishing bubble on system dialogs, no blocked taps on consent screens.
2. **Insert everywhere by default, not app by app.** Make `AccessibilityInputConnection.commitText` the default path; treat clipboard as a visible, last-resort fallback that never loses text. Do not assume the commit landed: judge it, show "sent, unverified" with a one-tap paste when it cannot be proven, and keep per-app profiles as data *(corrected 2026-12-24, addendum 14)*.
3. **Work without an on-screen keyboard.** Trigger on `onStartInput`, so Bluetooth keyboards, tablets, DeX and foldables in laptop posture all get the bubble; add external-keyboard push-to-talk via opt-in key filtering.
4. **No 5-minute cap.** A `microphone` foreground service has no platform time limit; offer long-form sessions with screen-off capture and a Live Update showing elapsed time.
5. **Offline mode.** Bundle an on-device engine; the platform's Gemini Nano cannot be used from a keyboard, nor, by inference, from an overlay *(corrected 2026-12-24, addendum 15)*.
6. **Explain failures precisely.** Replace generic errors with a health model that names the cause (force-stopped by OEM, mic toggled off in Quick Settings, Advanced Protection, restricted settings) and deep-links to the fix.
7. **Voice editing on Android.** `getSurroundingText` + `setSelection` + `commitText` enable select-and-rewrite and "scratch that"; `ACTION_PROCESS_TEXT` provides the same without accessibility.
8. **User-controlled sensitivity rules.** Password fields: never. Numeric fields, banking apps, incognito tabs: visible, explained, configurable defaults — not silent disappearance. For a bank that refuses to run, hiding the bubble is not enough: offer a pause that switches the service off *(corrected 2026-12-24, addendum 11)*.

**Structural decisions**

9. **Ship a voice keyboard (IME) alongside the bubble.** It is the fallback for Advanced Protection users, for people who refuse accessibility access or must keep the service off for a banking app (HSBC-group apps excepted, *(corrected 2026-12-24, addendum 11)*), and the only place true composing text exists. Use `switchToPreviousInputMethod()` to return to the user's keyboard automatically.
10. **Always run the typed foreground service while recording**, with `VOICE_RECOGNITION` source, started on an explicit user gesture; never keep the mic warm.
11. **Separate engine process** so model memory pressure cannot kill the overlay; journal audio and transcripts to disk during capture.
12. **Bubble must police itself**: hide on keyguard, notification shade, fullscreen media/games (default), blocked apps, and during screen sharing if requested — the system will not do it for an accessibility overlay.
13. **Customisation surface the platform supports**: bubble size/opacity/position per posture and per display; anchor mode (free-floating, keyboard-edge, field-attached on API 34+); triggers (tap, hold, double-tap, volume/headset/keyboard keys, tile, widget, side key); insertion method per app; audio-focus behaviour; mic device per headset; live-typing vs final-only; auto-send via `performEditorAction`. The accessibility button and shortcut are not on the trigger list: they cannot both start dictation and resume a paused service, and resuming needs them more *(corrected 2026-12-24, addendum 11)*.
14. **Live Updates only for active sessions**; a Quick Settings tile and widget for quick access.
15. **Play-first distribution with a verified developer identity**; treat sideloading as a tester-only path with explicit guidance for restricted settings / ECM / Play Protect, and a warning that more banking apps object to a sideloaded build *(corrected 2026-12-24, addendum 11)*.
16. **Decide `isAccessibilityTool` deliberately** with policy review; design so the product passes as a non-tool either way.
17. **Do not request battery-optimisation exemption by permission**; guide users to the setting.
18. **Privacy posture as a feature**: minimal accessibility event types, no screen content leaves the device unless a context feature is switched on, no key-event capability unless opted in, `FLAG_SECURE` on transcript surfaces in sensitive contexts.

---

## 13. Open questions / could not verify

**Hosts that could not be opened directly for this report** (facts from them are snippet-level): support.google.com (all Google Play policy text), developers.google.com (ML Kit GenAI reference pages, LiteRT NPU docs), source.android.com, android-developers.googleblog.com, play.google.com (store listings), docs.wisprflow.ai, thehackernews.com / securityaffairs.com / androidauthority.com / androidpolice.com / techcrunch.com (press), dontkillmyapp.com (read through its GitHub repository instead).

1. **Exact current wording of the Play Accessibility API policy and the 29 Oct 2026 clarification** on `isAccessibilityTool` and disclosure. Second pass: answer 18100766 is the 29 Oct 2026 announcement, 10964491 the AccessibilityService API policy page and 16558241 the sensitive-permissions page; the wording itself is still unread.
2. **Whether Google would accept a dictation app as an accessibility tool.** The "voice-based input tools" wording comes from press coverage of Android 17 Advanced Protection, not from a policy page.
3. **Android 17 Advanced Protection accessibility lock**: Google's 1 Oct 2026 blog post lists it ("Accessibility Protection") and several outlets reproduce it, but the developer behaviour-change pages read here do not mention it and no Android 17 AOSP source was readable in the first two passes. Addendum 11 has since read LineageOS 24.0 (Android 17): `DISALLOW_NON_TOOL_ACCESSIBILITY_SERVICE`, behind a feature flag, permits only system or tool-declared packages *(corrected 2026-12-24, addendum 11)*. How the system decides an app is a tool, and whether revoked grants come back when the mode is turned off, are not established.
4. **Accessibility-service microphone behaviour** (capture and FGS start from an overlay tap with no visible activity; concurrent capture; behaviour with screen off) is inferred from bind flags, `ActiveServices` and `AudioPolicyService` source on Android 16-era code. Needs a device matrix test (Pixel, Samsung, Xiaomi; Android 13/14/15/16/17), including Android 17 background-activity-launch hardening.
5. **`onStartInput` with a hardware keyboard / no soft keyboard**, and whether every mainstream editor (Chrome contenteditable, Google Docs, Notion, Slack, WeChat, games) accepts `commitText` from the accessibility connection — needs an app-compat test list. Partly answered: addendum 14 §4 has a per-app-class matrix from open-source projects; Google Docs and most games remain unknown *(corrected 2026-12-24, addendum 14)*.
6. **Whether enabling `FLAG_INPUT_METHOD_EDITOR` changes the system consent text** shown to users, and exactly what text `canRequestFilterKeyEvents` adds on Android 16/17. Second pass: the AOSP Android 16 consent dialog is static and capability-independent (§5, hardware-keys row), so neither flag changes it there; Samsung/Xiaomi/Android 17 consent screens remain unchecked.
7. **Trusted-overlay treatment in obscured-touch filtering** (`filterTouchesWhenObscured`, `FLAG_WINDOW_IS_OBSCURED`) for accessibility overlays — verified in the second pass against the LineageOS 23.0 `InputDispatcher.cpp` (`canBeObscuredBy`, §3.1); OEM builds untested.
8. **Accessibility overlay visibility over keyguard / notification shade** on each OEM skin (layer numbers are AOSP; OEMs may differ).
9. **Samsung DeX, desktop windowing and connected-display behaviour** of accessibility overlays and of IME focus across displays.
10. **ML Kit GenAI Speech Recognition**: current version, device and language lists, quotas, and whether Basic mode is subject to the foreground-only gate.
11. **Platform `SpeechRecognizer` from a background-bound service**: whether Google's on-device recogniser honours `EXTRA_AUDIO_SOURCE`, `EXTRA_SEGMENTED_SESSION`, formatting and biasing extras on current devices.
12. **Play policy for `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`** (acceptable-use list) and the data-safety treatment of on-device/ephemeral audio processing.
13. **How Wispr Flow and Typeless are actually implemented** (window type, insertion method, `isAccessibilityTool` value). Only public listings/docs and a third-party field guide were read; no app package was inspected. Second pass: search excerpts place the "cannot be skipped" statement in Wispr's "Android system requirements" article, and Wispr's newer setup article says the same (no Skip option); the article that said it can be skipped is older and could not be found again *(corrected 2026-12-24, addendum 13)*.
14. **Items stated from background knowledge without a page read for this report**: API levels of several `AccessibilityEvent`/`AccessibilityNodeInfo` members; `EditorInfo` password variations; React Native/Flutter/game-engine accessibility behaviour beyond the source files cited; TextView Ctrl+Z; `clearPrimaryClip`; `TileService.requestAddTileService` and the `PendingIntent` requirement for `startActivityAndCollapse`; `ACTION_PROCESS_TEXT` details; Samsung side-key / S Pen / Pixel Quick Tap mapping; `ApplicationExitInfo`; Direct Boot binding order; rebind-after-crash; Android 16 large-screen opt-out; Autofill as password managers' primary mechanism; IME service bind flags; Wear OS and Android Auto constraints; 16 KB page-size requirement for native libraries (not covered).
15. **OEM killer behaviour on 2026 firmware** (One UI 8, HyperOS 3, ColorOS 16, OxygenOS 16): dontkillmyapp entries are community-maintained and partly dated.
16. **No Android 17 (API 37) framework source** was available; all code citations are Android 16 QPR1. Addendum 11 read the accessibility manager in LineageOS 24.0 (Android 17) *(corrected 2026-12-24, addendum 11)*.

---

<!-- Link definitions -->
[ref-a11yservice]: https://developer.android.com/reference/android/accessibilityservice/AccessibilityService
[ref-a11yinfo]: https://developer.android.com/reference/android/accessibilityservice/AccessibilityServiceInfo
[ref-inputmethod]: https://developer.android.com/reference/android/accessibilityservice/InputMethod
[ref-aic]: https://developer.android.com/reference/android/accessibilityservice/InputMethod.AccessibilityInputConnection
[ref-node]: https://developer.android.com/reference/android/view/accessibility/AccessibilityNodeInfo
[ref-window]: https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo
[ref-lp]: https://developer.android.com/reference/android/view/WindowManager.LayoutParams
[aosp-inputmethod]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/accessibilityservice/InputMethod.java
[aosp-aidl]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/com/android/internal/inputmethod/IRemoteAccessibilityInputConnection.aidl
[aosp-ams]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java
[aosp-asc]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/accessibility/java/com/android/server/accessibility/AccessibilityServiceConnection.java
[aosp-aif]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/accessibility/java/com/android/server/accessibility/AccessibilityInputFilter.java
[aosp-ked]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/accessibility/java/com/android/server/accessibility/KeyEventDispatcher.java
[aosp-imms]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/inputmethod/InputMethodManagerService.java
[aosp-windowstate]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/wm/WindowState.java
[aosp-inputmonitor]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/wm/InputMonitor.java
[aosp-wmp]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/policy/WindowManagerPolicy.java
[aosp-view]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/view/View.java
[aosp-aic]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/view/AccessibilityInteractionController.java
[aosp-context]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/content/Context.java
[aosp-activeservices]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/am/ActiveServices.java
[aosp-clipboard]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/clipboard/ClipboardService.java
[aosp-speechrecognizer]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/speech/SpeechRecognizer.java
[aosp-recognitionservice]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/speech/RecognitionService.java
[aosp-recognizerintent]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/speech/RecognizerIntent.java
[aosp-ims]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/inputmethodservice/InputMethodService.java
[aosp-iph]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/pm/InstallPackageHelper.java
[aosp-apm]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/security/advancedprotection/AdvancedProtectionManager.java
[los-aps]: https://github.com/LineageOS/android_frameworks_av/blob/lineage-23.0/services/audiopolicy/service/AudioPolicyService.cpp
[los-ecs]: https://github.com/LineageOS/android_packages_modules_Permission/blob/lineage-23.0/service/java/com/android/ecm/EnhancedConfirmationService.java
[d-fgs-types]: https://developer.android.com/develop/background-work/services/fgs/service-types
[d-fgs-bg]: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
[d-a12]: https://developer.android.com/about/versions/12/behavior-changes-all
[d-a15]: https://developer.android.com/about/versions/15/behavior-changes-15
[d-a15all]: https://developer.android.com/about/versions/15/behavior-changes-all
[d-a17all]: https://developer.android.com/about/versions/17/behavior-changes-all
[d-a17]: https://developer.android.com/about/versions/17/behavior-changes-17
[d-a17audio]: https://developer.android.com/about/versions/17/changes/bg-audio
[d-sharing]: https://developer.android.com/media/platform/sharing-audio-input
[d-live]: https://developer.android.com/develop/ui/views/notifications/live-update
[d-ondevice-blog]: https://developer.android.com/blog/posts/build-intelligent-android-apps-on-device-inference
[d-clip]: https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling
[d-nnapi]: https://developer.android.com/ndk/guides/neuralnetworks/migration-guide
[d-ble-rec]: https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-recording
[d-ble-am]: https://developer.android.com/develop/connectivity/bluetooth/ble-audio/audio-manager
[d-devverif]: https://developer.android.com/blog/posts/android-developer-verification-rolling-out-to-all-developers-on-play-console-and-android-developer-console
[play-a11y]: https://support.google.com/googleplay/android-developer/answer/10964491
[play-ann]: https://support.google.com/googleplay/android-developer/answer/18100766
[play-perm]: https://support.google.com/googleplay/android-developer/answer/16558241
[wfg]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[wispr-play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp
[wispr-perm]: https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions
[wispr-reverify]: https://docs.wisprflow.ai/articles/5510622673-re-verify-wispr-flow-permissions-after-updating
[typeless-play]: https://play.google.com/store/apps/details?id=com.typeless.mobile
[hex-2730]: https://github.com/anomalyco/hex/issues/2730
[futo]: https://github.com/futo-org/voice-input
[st-pr]: https://github.com/JiantaoFu/screen_translate/pull/21
[compose-delegate]: https://github.com/androidx/androidx/blob/androidx-main/compose/ui/ui/src/androidMain/kotlin/androidx/compose/ui/platform/AndroidComposeViewAccessibilityDelegateCompat.android.kt
[chromium-wca]: https://github.com/chromium/chromium/blob/main/content/public/android/java/src/org/chromium/content/browser/accessibility/WebContentsAccessibilityImpl.java
[chromium-state]: https://github.com/chromium/chromium/blob/main/ui/accessibility/android/java/src/org/chromium/ui/accessibility/AccessibilityState.java
[flutter-ab]: https://github.com/flutter/flutter/blob/master/engine/src/flutter/shell/platform/android/io/flutter/view/AccessibilityBridge.java
[mlkit-notes]: https://github.com/brentmercado/android-on-device-ai/blob/main/wiki/sources/2026-04-30-ml-kit-genai-overview.md
[mlkit-issue]: https://github.com/googlesamples/mlkit/issues/1070
[aicore-radar]: https://github.com/NagaYu/aicore-radar
[litert-qnn]: https://developers.googleblog.com/unlocking-peak-performance-on-qualcomm-npu-with-litert/
[thn-mar]: https://thehackernews.com/2026/03/android-17-blocks-non-accessibility.html
[thn-oct]: https://thehackernews.com/2026/10/android-17-advanced-protection-locks.html
[secaff]: https://securityaffairs.com/189497/security/advanced-protection-mode-in-android-17-prevents-apps-from-misusing-accessibility-services.html
[aa-ecm]: https://www.androidauthority.com/android-15-enhanced-confirmation-mode-3436697/
[ap-ecm]: https://www.androidpolice.com/android-15-enhanced-confirmation-mode-sideloading/
[aa-calls]: https://www.androidauthority.com/android-16-phone-call-protections-3526068/
[aa-devverif]: https://www.androidauthority.com/android-sideloading-changes-timeline-3679204/
[aa-bubble]: https://www.androidauthority.com/android-16-bubble-anything-3489112
[tc-fraud]: https://techcrunch.com/2024/10/03/google-pilots-blocking-some-sideloaded-apps-in-india
[g-my]: https://blog.google/intl/en-my/company-news/technology/google-launches-enhanced-protection-in-google/
[csa-sg]: https://www.csa.gov.sg/news-events/press-releases/google-partners-with-the-cyber-security-agency-of-singapore-to-pilot-a-new-enhanced-security-feature-to-better-protect-android-mobile-users-from-scams/
[aosp-roles]: https://source.android.com/docs/core/permissions/android-roles
[aosp-via]: https://source.android.com/docs/automotive/voice/voice_interaction_guide
[dkma-samsung]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/samsung/explanation.md
[dkma-samsung-user]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/samsung/user.md
[dkma-xiaomi-user]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/xiaomi/user.md
[dkma-xiaomi-dev]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/xiaomi/dev.md
[dkma-oneplus]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/oneplus/explanation.md
[dkma-oppo]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/oppo/explanation.md
[dkma-vivo]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/vivo/user.md
[dkma-realme]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/realme/user.md
[dkma-huawei]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/huawei/explanation.md
[miui-autostart]: https://github.com/XomaDev/MIUI-autostart

<!-- Link definitions added in the second pass -->
[aosp-rici]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/android/view/inputmethod/RemoteInputConnectionImpl.java
[aosp-config]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/res/res/values/config.xml
[aosp-asw]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/java/com/android/internal/accessibility/dialog/AccessibilityServiceWarning.java
[aosp-strings]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/core/res/res/values/strings.xml
[aosp-sr]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/am/ServiceRecord.java
[aosp-blpc]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android16-qpr1-release/services/core/java/com/android/server/wm/BackgroundLaunchProcessController.java
[los-id]: https://github.com/LineageOS/android_frameworks_native/blob/lineage-23.0/services/inputflinger/dispatcher/InputDispatcher.cpp
[wispr-insert]: https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack
[wispr-sysreq]: https://docs.wisprflow.ai/articles/6344532666-android-system-requirements
[wispr-a11y]: https://docs.wisprflow.ai/articles/7669452251-accessibility-permission-on-android
[wispr-install]: https://docs.wisprflow.ai/articles/2809924024-android-download-installation-guide
[wispr-session]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[g-apm]: https://blog.google/security/android-advanced-protection-updates/
[aa-apm]: https://www.androidauthority.com/android-17-beta-2-advanced-protection-mode-accessibility-apps-3648860
[heise-apm]: https://heise.de/-11210703
[mlkit-genai]: https://developers.google.com/ml-kit/genai
[mlkit-speech]: https://developers.google.com/ml-kit/genai/speech-recognition/android
[ew-pr]: https://github.com/Envious-Labs-LLC/EnviousWispr-Android/pull/143
[uta-63]: https://github.com/ui-test-actions/ui-test-actions/issues/63
[g-safe2025]: https://blog.google/security/keeping-google-play-android-app-ecosystem-safe-2025/
[d-devverif-faq]: https://developer.android.com/developer-verification/guides/faq
[d-devverif-mar]: https://android-developers.googleblog.com/2026/03/android-developer-verification.html
[g-bgwork]: https://android-developers.googleblog.com/2023/05/improving-consistency-of-background-work-on-android.html
[d-a17mem]: https://developer.android.com/blog/posts/prioritizing-memory-efficiency-essential-steps-for-android-17
[dkma-huawei-dev]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/huawei/dev.md
[dkma-xiaomi-expl]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/xiaomi/explanation.md
[dkma-oppo-user]: https://github.com/urbandroid-team/dont-kill-my-app/blob/master/_vendors-content/oppo/user.md
[litert-qnn-blog]: https://developers.googleblog.com/unlocking-peak-performance-on-qualcomm-npu-with-litert/

---

## Verification log (second pass, 2026-12-23)

Re-check of the claims this report depends on most. Method: AOSP / LineageOS / third-party repository files were downloaded from GitHub and read directly; everything on other hosts (Google, Wispr, press) was reachable only as search-engine excerpts, so "snippet" below means *not read in full*. Verdicts: **confirmed** (primary source read directly, or independent corroboration), **partially confirmed** (the stated part holds), **unverified** (could not corroborate), **contradicted** (evidence against). Where a verdict required a change, the text above was edited and marked "second pass".

| # | Claim checked | Verdict | Evidence |
|---|---|---|---|
| 1 | An accessibility service with `FLAG_INPUT_METHOD_EDITOR` (API 33, value `0x8000`) gets `onStartInput`/`onFinishInput`/`onUpdateSelection` and an input connection of exactly nine methods; no composing text, batch edit, `getExtractedText`, `commitContent`, `requestCursorUpdates`. | **confirmed** | [AIDL][aosp-aidl] is `oneway` with exactly `commitText`, `setSelection`, `getSurroundingText`, `deleteSurroundingText`, `sendKeyEvent`, `performEditorAction`, `performContextMenuAction`, `getCursorCapsMode`, `clearMetaKeyStates`; [InputMethod.java][aosp-inputmethod] exposes the same nine; `FLAG_INPUT_METHOD_EDITOR = 1 << 15` in `AccessibilityServiceInfo.java`. |
| 2 | The accessibility IME session is driven from the normal `startInput` pipeline and runs beside the user's keyboard; `commitText` is "the same code path" a keyboard uses. | **confirmed** (with two new caveats) | [InputMethodManagerService.java][aosp-imms] (`attachNewAccessibilityLocked`, both quoted comments present); [RemoteInputConnectionImpl.java][aosp-rici] runs `ic.finishComposingText(); ic.commitText(…)` on the editor's own `InputConnection`. Caveats added to §1.2 / §2.1: `config_preventImeStartupUnlessTextEditor` can return before the accessibility attach; the keyboard's composing text is auto-finished. Third-party corroboration that it works in Chrome and Gmail: [EnviousWispr-Android PR #143][ew-pr], [ui-test-actions #63][uta-63]. |
| 3 | `TYPE_ACCESSIBILITY_OVERLAY` is a trusted overlay; `TYPE_APPLICATION_OVERLAY` is untrusted and passes touches only at opacity ≤ 0.8. | **confirmed** | `InputMonitor.isTrustedOverlay` lists `TYPE_ACCESSIBILITY_OVERLAY` ([InputMonitor.java][aosp-inputmonitor]); `WindowState.getTouchOcclusionMode` uses `USE_OPACITY` for system-alert types; SurfaceControl-attached overlays get `setTrustedOverlay(sc, true)` ([AMS][aosp-ams]); 0.8 default corroborated by developer.android.com tapjacking page and the Android Developers "Untrusted touch events" post (snippets). The former open inference about `FLAG_WINDOW_IS_OBSCURED` is now verified: `canBeObscuredBy()` returns false for `TRUSTED_OVERLAY` windows ([InputDispatcher.cpp][los-id]). |
| 4 | `HIDE_OVERLAY_WINDOWS` hides only system-alert window types and toasts, not accessibility overlays. | **confirmed** | `WindowState.setForceHideNonSystemOverlayWindowIfNeeded` returns early unless `isSystemAlertWindowType(baseType)` or `TYPE_TOAST`; `isSystemAlertWindowType` = `TYPE_PHONE`, `TYPE_PRIORITY_PHONE`, `TYPE_SYSTEM_ALERT`, `TYPE_SYSTEM_ERROR`, `TYPE_SYSTEM_OVERLAY`, `TYPE_APPLICATION_OVERLAY` ([WindowState.java][aosp-windowstate], `WindowManager.java`). |
| 5 | AOSP window layers: application overlay 11, IME 13, status bar 15, notification shade 17, voice interaction 21, navigation bar 24, accessibility overlay 31. | **confirmed** | `getWindowLayerFromTypeLw` in [WindowManagerPolicy.java][aosp-wmp], every number matches. AOSP only; OEM policy not checked. |
| 6 | A force stop removes the package's accessibility services from `ENABLED_ACCESSIBILITY_SERVICES`. | **confirmed** | `onPackagesForceStoppedLocked` removes the components from `mEnabledServices` and persists the setting; called from the package monitor's `onHandleForceStop` ([AMS][aosp-ams]). |
| 7 | Enabled accessibility services are bound with `BIND_FOREGROUND_SERVICE_WHILE_AWAKE \| BIND_ALLOW_BACKGROUND_ACTIVITY_STARTS \| BIND_INCLUDE_CAPABILITIES`, which should let a microphone FGS start from an overlay tap with no visible activity. | **partially confirmed** | The flags ([AccessibilityServiceConnection.java][aosp-asc]) and the whole grant chain are in source: `ServiceRecord.setAllowedBgActivityStartsByBinding` → `ALLOW_BAL` token → `BackgroundLaunchProcessController` "allowed by token" → `REASON_ACTIVITY_STARTER` in `shouldAllowFgsWhileInUsePermissionLocked` ([ServiceRecord.java][aosp-sr], [BLPC][aosp-blpc], [ActiveServices.java][aosp-activeservices]). Still an undocumented implementation detail of Android 16 QPR1 source; no device test, no Android 17 source. Keep the inference tag and the trampoline fallback. |
| 8 | Audio policy privileges accessibility UIDs for capture; the "on top" branch admits only `VOICE_RECOGNITION`/`HOTWORD`. | **confirmed** (meaning of "on top" clarified) | [AudioPolicyService.cpp][los-aps] `updateUidStates_l`, quoted comments present. `isA11yOnTop()` = any accessibility UID with process state TOP…BOUND_FOREGROUND_SERVICE; in-call capture without `CAPTURE_AUDIO_OUTPUT` passes only via that branch. §4.2 updated. LineageOS 23.0 mirror, not AOSP proper. |
| 9 | Clipboard: writes always allowed; reads only for the focused app, default IME, content-capture / augmented-autofill services or `READ_CLIPBOARD_IN_BACKGROUND`; so an accessibility service cannot restore the user's previous clip. | **partially confirmed** | Rules confirmed verbatim in `clipboardAccessAllowed` ([ClipboardService.java][aosp-clipboard]). "Cannot restore" holds only while the app has no focused window; a focusable window of the same UID would pass the check (at the cost of ending the target's input session). §2.4 reworded; the hex quotation was corrected to its actual wording. |
| 10 | On API 34+, accessibility-data-sensitive views (explicit, or auto when `filterTouchesWhenObscured`) are exposed only to `isAccessibilityTool` services. | **confirmed** | `View.calculateAccessibilityDataSensitive` and `AccessibilityInteractionController.isVisibleToAccessibilityService` ([View.java][aosp-view], [AIC][aosp-aic]). |
| 11 | Enhanced Confirmation Mode guards accessibility and `SYSTEM_ALERT_WINDOW` (among others) for local/downloaded-file installs and non-allowlisted installers; enabling an accessibility service during an untrusted call is blocked unless it is a tool; restricted settings set `MODE_ERRORED` on Android 13–14. | **confirmed** | `PER_PACKAGE_PROTECTED_SETTINGS`, `UNTRUSTED_CALL_RESTRICTED_SETTINGS`, the "transitive chain of trust" comment and the `isAccessibilityTool` check in [EnhancedConfirmationService.java][los-ecs]; `OP_ACCESS_RESTRICTED_SETTINGS` / `MODE_ERRORED` in [InstallPackageHelper.java][aosp-iph]. Pre-installed installers are also trusted (minor detail not in the table). |
| 12 | Play policy: `isAccessibilityTool` only for disability-focused services; others need disclosure, consent and a declaration; clarification announced 29 Oct 2026. | **partially confirmed** | A fresh search returns the same three Play Console Help pages and the announcement's one-line summary ("Clarified the policy summary on the isAccessibilityTool flag usage and disclosure requirements based on app designation"). Snippet-level only; the full wording was not read. Page ids resolved in §13. |
| 13 | Android 17 Advanced Protection blocks accessibility services not declared as tools and revokes existing grants; Google counts "voice-based input tools" as tools. | **partially confirmed** | Block: Google's own post lists "Accessibility Protection" ([Google blog, 1 Oct 2026][g-apm], snippet) and Android Authority reproduced it on Beta 2 with dynamicSpot ([aa-apm]); also [heise][heise-apm], Security Affairs, Malwarebytes, SC World. Revocation: reported by several outlets, not by a Google page seen here. "Voice-based input tools": **unverified** — found only in the one THN article; two targeted searches found no Google page or other outlet with that wording. Text softened in §6.1. |
| 14 | Wispr Flow Android needs overlay + accessibility + microphone, shows its bubble with the on-screen keyboard (default only, *(corrected 2026-12-24, addendum 13)*), hides it in password/numeric fields and banking apps, caps sessions at 5 minutes and needs internet. | **confirmed** (secondary) | All present in the [field guide][wfg] chapter read directly; the 5-minute cap and internet requirement are corroborated by Wispr help-centre excerpts ([session limits][wispr-session]). |
| 15 | Wispr inserts directly "only in ~11 named apps", otherwise clipboard. | **partially confirmed** — overstated | The guide says "popular messaging apps, including" the 11, and elsewhere adds the Google search box, Outlook, notification replies and browser address bars; fallback is described as happening when insertion fails / cannot be verified. Reworded in §0.3, §2.5, §12.2. |
| 16 | Wispr UI string "Flow Bubble disconnected. Tap to re-grant accessibility." (attributed to the field guide). | **contradicted** (not in the cited source) | The string does not occur anywhere in the field-guide repository (all 26 chapter files searched). The guide describes a warning triangle, a notification and a "Flow Bubble Disabled" card instead. Quotation removed from §3.5 and §7.1. |
| 17 | "Wispr's guidance: another app's overlay over a consent screen makes taps be ignored" (attributed to the field guide). | **partially confirmed** — wrong source | Not in the field guide; a search excerpt of Wispr's own install guide says so ([wispr-install]). Mechanism confirmed in AOSP: the consent dialog consumes obscured touches ([AccessibilityServiceWarning.java][aosp-asw]). Attribution fixed in §3.1. |
| 18 | Typeless requires "overlay + accessibility + microphone" (per hex #2730) and declares `SYSTEM_ALERT_WINDOW` and `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. | **partially confirmed** | hex #2730 actually lists "Show over other apps", "Accessibility access", "Background access". `SYSTEM_ALERT_WINDOW` in the 2.13.0 permission list is corroborated by a search excerpt of a third-party app listing (not linked). The battery-optimisation permission could not be corroborated. §0.2 and §6.3 corrected. |
| 19 | hex #2730 (opened 2026-11-24) plans `ACTION_SET_TEXT` → paste → hold on clipboard, without the InputMethod API; notes restricted settings, a trampoline activity and Play Protect. | **confirmed**, quotations corrected | Issue read directly. Three "quotations" in the first draft were paraphrases and have been replaced with the issue's wording; the Play Protect remark is a single commenter's sentence. The issue also proposes `TYPE_ACCESSIBILITY_OVERLAY` without `SYSTEM_ALERT_WINDOW`. |
| 20 | ML Kit GenAI Speech Recognition: Basic mode (API 31+) and Advanced mode (Gemini Nano, Pixel 10), announced 21 Jul 2026; GenAI APIs are foreground-only with quotas. | **confirmed** (snippet) | Blog post "Build intelligent Android apps: On-device inference", 21 Jul 2026, with the 140 million devices and Gemini Nano 4 / Gemma 4 statements; the official overview states top-foreground-only and `BACKGROUND_USE_BLOCKED` "including using a foreground service" ([mlkit-genai]); current artifact `1.0.0-alpha2` ([mlkit-speech]). [mlkit#1070][mlkit-issue] (read directly) is about the `BUSY` quota after ~36–41 Prompt API calls, not about background blocking — citation narrowed. |
| 21 | Live Updates need `POST_PROMOTED_NOTIFICATIONS`; guidance limits them to ongoing, user-initiated, time-sensitive activities and excludes quick access to app features. | **confirmed** (snippet) | English page excerpt: "Use Live Updates for activities that are ongoing, user-initiated, and time-sensitive"; the accelerated-access sentence and the widget / Quick Settings tile advice were seen in the Traditional-Chinese version of the same official page. |
| 22 | Key filtering sees only `FLAG_PASS_TO_USER` events and has a 500 ms timeout; declaring it "adds a line to the consent screen"; "only one filter is effective". | **partially confirmed** — two sub-claims contradicted | `FLAG_PASS_TO_USER` check in [AccessibilityInputFilter.java][aosp-aif] and `ON_KEY_EVENT_TIMEOUT_MILLIS = 500` in [KeyEventDispatcher.java][aosp-ked]: confirmed. Consent-screen line: **contradicted for AOSP Android 16** — the dialog is static ([AccessibilityServiceWarning.java][aosp-asw]); the old capability string survives only in resources. "Only one filter effective": **contradicted** — `notifyKeyEventLocked` sends each event to every key-filtering service. §5 and R17 corrected. |
| 23 | dontkillmyapp: Huawei, Xiaomi, OnePlus, Samsung ranked worst; Samsung 3-day sleep; Samsung's One UI 6.0 foreground-service statement; Oppo kills accessibility services. | **confirmed** (community source) | Repository read directly: `position` 1–4 in `_vendors/*.md`; all quotations present. Corrections: the Samsung statement comes from a May 2023 Android Developers Blog post (added to the page in 07/2024); the Oppo sentence is in `oppo/user.md` and that page says it only covers the Oppo F1S; the Huawei wakelock details are in `huawei/dev.md`. |
| 24 | Developer verification is enforced from 30 Sep 2026 in Brazil, Indonesia, Singapore and Thailand, globally in 2027; unverified apps need ADB or an "advanced flow" with a 24-hour wait. | **confirmed** (snippet), wording adjusted | developer.android.com developer-verification pages and FAQ; the wait is described as a one-time "one-day" wait and the advanced flow as available from Aug 2026. |
| 25 | Play Protect enhanced fraud protection blocks internet-sideloaded apps that declare accessibility; rollout Singapore/Thailand/Brazil/India, Malaysia Apr 2026. | **confirmed** (snippet), scope understated | Google Malaysia post (Apr 2026), TechCrunch (Feb and Oct 2024), Google India post. Google's 2025 safety report is excerpted as "185 markets … 2.8 billion Android devices" — added to §6.2. |
| 26 | Android 17 background-audio hardening (visible activity or non-`shortService` FGS; while-in-use; `cmd audio set-enable-hardening`). | **confirmed** (snippet) | developer.android.com "Background audio hardening" page excerpts; Android Authority says violations may be blocked without an error. |
| 27 | A `microphone` FGS has no platform timeout; the 6-hour limit applies to `dataSync` and `mediaProcessing`. | **confirmed** (snippet) | developer.android.com FGS timeout page: "Currently, this only applies to dataSync and mediaProcessing". The ~3-minute `shortService` figure was not re-checked. |
| 28 | Android 17: app memory limiter with `REASON_MEMORY_LIMITER`; widget bitmap cap of 6 × w × h bytes; `System.load` libraries must be read-only for target 37; large-screen orientation/resizability opt-out removed for target 37. | **partially confirmed** | Memory limiter, `System.load` read-only rule and large-screen opt-out removal confirmed by official-page excerpts. `REASON_MEMORY_LIMITER` is described for Android 17 QPR2 (API 37.2); earlier kills are `REASON_OTHER` with "MemoryLimiter:AnonSwap". Widget formula **unverified**. §5 and §7.3 adjusted. |
| 29 | LiteRT Qualcomm (QNN) accelerator: 90 ops, 64 of 72 benchmark models fully delegated (Nov 2025). | **confirmed** (snippet) | Google Developers Blog, 24 Nov 2025 ([litert-qnn-blog]); also InfoQ and Edge AI Vision summaries. |
| 30 | FUTO Voice Input is invoked from the mic key of supporting keyboards; Gboard unsupported; mechanism "not confirmed". | **confirmed**, strengthened | [README][futo] read directly: "IME with `voice` subtype mode"; Gboard and Samsung Keyboard listed as incompatible. §5 updated. |
| 31 | Wispr Play-listing sentences about the Accessibility Service; help-centre statement that accessibility "cannot be skipped". | **partially confirmed** (snippet / mirrors) | Listing sentences appear in third-party mirrors (SimilarWeb, AppStoreSpy), not read on Google Play; the first quotation is abridged. "Cannot be skipped" is excerpted from Wispr's "Android system requirements" article, and the newer setup article agrees; the contrary article is older and was not found again *(corrected 2026-12-24, addendum 13)*. Direct quotation replaced by attributed paraphrase. |

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §0.3; §2.1 limits table; §2.3 ladder; §9 diagram, Insert row and service configuration; R5; §12 item 2; §13 question 5 | "Commit works in essentially every app, a read-back confirms it" → widest route but droppable and sometimes unprovable; three outcomes; text-changed event as first witness; paste only after proven failure; set-text only into an empty field; per-character key events dropped; notificationTimeout 100 ms → 0 with coalescing | 14 |
| C2 | §2.5; §13 item 13; log row 31 | "Two Wispr articles conflict on skipping the accessibility step" → required, no Skip, per the newer setup article | 13 |
| C3 | §1.2; §1.4; log row 14 | "100+ apps" → number unknown; bubble tied to the on-screen keyboard is the default only. Not on addendum 13's list for this report; follows from its §3.11 and §3.15 | 13 |
| C4 | R18 | Split: hidden views stay Low; "banks refuse to run while the service is enabled" added as High for the bubble; "HSBC-group apps reject unrecognised keyboards" added as Medium for the keyboard. The likelihood cells are this edit's wording | 11 |
| C5 | §5 accessibility-button row; §9 diagram and Hands-free row; §12 item 13 | Accessibility button and shortcut as a dictation trigger → reserved for pausing and resuming the service; the flag is not requested | 11 |
| C6 | §1.4; §12 items 8 and 9 | Block list is a privacy control, not a banking fix; the keyboard is the fallback once the service is off | 11 |
| C7 | §6.2 implication; §12 item 15 | Play-first gains a second reason: sideloaded builds trip extra bank checks | 11 |
| C8 | §13 questions 3 and 16; Still open | "No Android 17 source read" → LineageOS 24.0's accessibility manager read; it holds the Advanced Protection restriction. Not on addendum 11's correction list; taken from its §5 | 11 |
| C9 | §0.6; §8 ML Kit row; R11; §12 item 5 | Gemini Nano "foreground-only, from documentation" → also measured: refused from a visible keyboard. Overlay case still inferred | 15 |
| C10 | §6 Payments bullet | "Website rather than Play billing" → Google Play billing live since about mid-September 2026. Not on addendum 13's list for this report; follows from its §3.12 | 13 |

### Source credibility

- **AOSP mirror (`aosp-mirror/platform_frameworks_base`, `android16-qpr1-release`) and LineageOS 23.0 mirrors** — strongest evidence in this report; read directly in both passes. Limits: Android 16-era code only (no Android 17 source), AOSP behaviour rather than Samsung / Xiaomi / Oppo builds, and `frameworks/av`, `frameworks/native` and the Permission module were read from LineageOS, which tracks AOSP but is not identical by definition.
- **developer.android.com, developers.google.com, support.google.com, blog.google** — authoritative, but in the second pass seen only as search-engine excerpts (some from localized copies). Good for *whether* something is stated, not for exact wording or exceptions. All Play-policy conclusions rest on this level.
- **[Wispr Flow field guide][wfg]** — the single source for most Wispr-on-Android facts. Its README says it was compiled, with the help of a language model, from the public help centre plus "independent research reports", last updated June 2026 (help centre accessed Q2 2026). Unofficial, second-hand and about six months old; one of its own passages is marked "inferred from research". Two statements the first draft attributed to it were not in it (#16, #17). Treat every Wispr product fact as *as documented in mid-2026*, and re-check against the live help centre before publishing comparisons.
- **[hex #2730][hex-2730]** — a design proposal (label "needs-design", backlog) by one contributor to an open-source dictation project, plus comments. Useful as an independent engineering opinion; not evidence of shipped behaviour, and its description of Typeless is that author's own observation.
- **Third-party app listing for Typeless** — a permission list seen via search excerpt, not linked; fine for "this permission is declared in that version", not for how it is used.
- **The Hacker News / Security Affairs / SC World / Malwarebytes** — largely re-reporting one another and Android Authority; **Android Authority** did hands-on testing and is the best secondary source for the Advanced Protection behaviour. The "voice-based input tools" list rests on THN alone.
- **dontkillmyapp (urbandroid-team)** — community-maintained, vendor rankings are editorial; several entries are years old (Oppo F1S, EMUI 4/5/9, MIUI ≤ 14). Good for *which settings exist*, weak for 2026 firmware behaviour.
- **[screen_translate PR #21][st-pr], [EnviousWispr-Android PR #143][ew-pr], [ui-test-actions #63][uta-63], [mlkit#1070][mlkit-issue], [aicore-radar][aicore-radar], [android-on-device-ai notes][mlkit-notes]** — individual developers' repositories and issues; anecdotal. The PR #21 rationale about the consent screen is contradicted by AOSP source (#22); the ML Kit notes are an LLM-assisted summary of an official page and agree with it.

### Still open after the second pass

- No on-device test of anything: microphone-FGS start from an overlay tap, concurrent capture, `onStartInput` with a hardware keyboard, `commitText` app coverage.
- Android 17 (API 37) source: only the accessibility manager in LineageOS 24.0 has been read, and it contains the Advanced Protection check *(corrected 2026-12-24, addendum 11)*. Any change to accessibility-service bind flags is still unknown.
- Exact Play policy wording (including the 29 Oct 2026 revision) and whether a dictation product can qualify as an accessibility tool.
- How Wispr Flow and Typeless are implemented internally; current (Dec 2026) Wispr behaviour versus the mid-2026 documentation snapshot.
