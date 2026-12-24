# 00 — Wispr Flow feature inventory (canonical parity checklist, state as of 2026-12-23)

**Role:** synthesis of reports 01–10 and addenda 11–15 in this folder. **Scope:** everything Wispr Flow is documented to do on Android, iPhone, Mac, Windows, Linux and web as of December 2026. **Purpose:** the floor Just Talk, an independent design, must meet or beat on Android. No Wispr code, assets or branding were used.

## How to read this file

**Evidence limits (apply to every row).** Nothing was tested on a device. wisprflow.ai, docs.wisprflow.ai and play.google.com were never opened; official pages were seen only as search-engine extracts. Only GitHub-hosted sources were read directly: the unofficial *Wispr Flow Field Guide* (a help-centre compilation, content frozen 2026-06-18), a public dataset of 7,007 store reviews (4,119 Android, 2026-02-19 → 2026-10-11), third-party issue threads, and AOSP source mirrors. Third-party technical write-ups about Wispr's desktop client exist; nothing in this file or in Just Talk's design relies on them.

**Layout.** Sections 1–23 are the feature tables. Section 24 lists the gaps, 25 the caps, timers and behaviours with no setting, 26 what to check on a phone. Link targets for the sources are at the end.

**IDs.** `WF-001` to `WF-268`, in reading order. They are now fixed: add new rows with the next free number after that, wherever they sit, and never renumber or reuse one. `G1`… and `U1`… number the lists in sections 24 and 26 only.

**Android today** is one of six values, as of version 2.9.1 (build 190, mirrored 2026-12-16). A note may follow in brackets.

| Value | Meaning |
|---|---|
| **Yes** | Documented or reported on Android |
| **Yes (limit…)** | True of Android, but the row is a restriction, cost or known fault, not something to match |
| **Partial** | Some of it is there; the note says what is missing |
| **No** | Absent, removed, or possible only by asking support or using the web |
| **Assume present** | Sources conflict; the checklist errs toward inclusion (addendum 13) |
| **Unknown** | No source says either way |
| **n/a** | Describes another platform's own version, or the company; the note points to the Android row where there is one |

**Confidence**

| Label | Meaning |
|---|---|
| **High** | A primary source was read directly, or the claim is independently corroborated (for example an official extract plus review data read directly, press, or a second independent article). |
| **Med** | Official source seen only as a search extract, or two secondary sources agree. |
| **Low** | One weak source (field guide only, one blog, one reviewer), a stale source, an article title only, or inference. |

**Other platforms.** A = Android · i = iPhone and iPad · M = Mac · W = Windows · L = Linux (released 2026-12-16; "L" appears only where a source names it) · Web = browser admin portal.

**Source.** `NN §x` is a report in this folder and its section; `#n` is that report's inventory row; `log #n` its verification log; `S` and `N` rows are the tables in addendum 13, sections 2 and 7. All of S1–S54 and N1–N27 are cited in at least one row. Bracketed labels link to the pages listed under "External references".

**Which source wins.** Addenda 11–15 override reports 01–10. Within a report, its verification log overrides its body. Claims marked *contradicted* or *unverified* there are left out or labelled. Where a disagreement is still open, the row says so.

## Count

"Features" counts rows, and some rows are limits or facts about a platform. Use the Partial and No columns as the size of the gap, not as a score.

| Section | IDs | Features | Yes | of which limits | Partial | No | Assume present | Unknown | n/a |
|---|---|---|---|---|---|---|---|---|---|
| 1. Activation & triggers | WF-001 to WF-020 | 20 | 5 | 2 | 1 | 13 | 0 | 1 | 0 |
| 2. Overlay (Flow Bar / Flow Bubble) behaviour & settings | WF-021 to WF-054 | 34 | 24 | 1 | 5 | 5 | 0 | 0 | 0 |
| 3. Dictation engine & session limits | WF-055 to WF-074 | 20 | 9 | 3 | 1 | 5 | 0 | 1 | 4 |
| 4. AI auto-edits / cleanup / Smart Formatting | WF-075 to WF-086 | 12 | 7 | 1 | 1 | 4 | 0 | 0 | 0 |
| 5. Styles & tone | WF-087 to WF-096 | 10 | 7 | 1 | 0 | 3 | 0 | 0 | 0 |
| 6. Command Mode & Transforms | WF-097 to WF-108 | 12 | 0 | 0 | 0 | 12 | 0 | 0 | 0 |
| 7. Dictionary | WF-109 to WF-117 | 9 | 3 | 2 | 2 | 3 | 0 | 1 | 0 |
| 8. Snippets | WF-118 to WF-124 | 7 | 3 | 1 | 2 | 2 | 0 | 0 | 0 |
| 9. Scratchpad / Notes | WF-125 to WF-130 | 6 | 0 | 0 | 0 | 5 | 0 | 0 | 1 |
| 10. Notetaker / meetings | WF-131 to WF-136 | 6 | 0 | 0 | 0 | 6 | 0 | 0 | 0 |
| 11. History & recovery | WF-137 to WF-150 | 14 | 8 | 3 | 1 | 5 | 0 | 0 | 0 |
| 12. Languages & translation | WF-151 to WF-158 | 8 | 4 | 1 | 0 | 3 | 0 | 1 | 0 |
| 13. Context awareness | WF-159 to WF-167 | 9 | 2 | 0 | 1 | 2 | 1 | 0 | 3 |
| 14. Audio input, sounds & haptics | WF-168 to WF-177 | 10 | 2 | 0 | 4 | 3 | 0 | 1 | 0 |
| 15. Insights & stats | WF-178 to WF-183 | 6 | 1 | 0 | 0 | 5 | 0 | 0 | 0 |
| 16. Coding / IDE features | WF-184 to WF-187 | 4 | 0 | 0 | 0 | 4 | 0 | 0 | 0 |
| 17. Accounts, sync & teams | WF-188 to WF-200 | 13 | 5 | 0 | 4 | 4 | 0 | 0 | 0 |
| 18. Privacy & data controls | WF-201 to WF-212 | 12 | 5 | 1 | 1 | 1 | 2 | 1 | 2 |
| 19. Integrations & API | WF-213 to WF-217 | 5 | 0 | 0 | 0 | 5 | 0 | 0 | 0 |
| 20. Pricing, plans & limits | WF-218 to WF-234 | 17 | 10 | 6 | 2 | 1 | 2 | 0 | 2 |
| 21. Platform support & requirements | WF-235 to WF-243 | 9 | 4 | 1 | 1 | 1 | 0 | 0 | 3 |
| 22. Onboarding & permissions | WF-244 to WF-256 | 13 | 12 | 1 | 0 | 0 | 0 | 0 | 1 |
| 23. App shell, notifications & support | WF-257 to WF-268 | 12 | 8 | 1 | 1 | 1 | 0 | 1 | 1 |
| **All** | WF-001 to WF-268 | **268** | **119** | 25 | **27** | **93** | 5 | 7 | 17 |

---

## 1. Activation & triggers

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-001 | Push-to-talk hotkey | Hold key, speak, release; cleaned text is pasted into the focused field. Defaults: Mac **Fn** (Ctrl+Opt on Macs without Fn). Windows default is disputed: **Caps Lock** per the current hands-free article (Ctrl+Win selectable), **Ctrl+Win** per the Q2-2026 field guide. Treat Caps Lock as current. | No (no hotkey; bubble hold is the analogue, WF-005) | M W L: Yes | Free | Med (Windows default Low) | 02 §2.1 #1, §6 · [D-HandsFree] |
| WF-002 | Brief-hold cancel | Mac: a hold under ~0.5 s counts as a tap and cancels. | No | M | Free | Low (field guide only) | 02 §2.1 #2 · [FG-model] |
| WF-003 | Hands-free (latched) mode, desktop | **Fn+Space** (Mac) / **Ctrl+Win+Space** (Windows); also by clicking the Flow Bar or double-tapping push-to-talk within 0.5 s; triple-tap dismisses. Stop with the same shortcut or the stop icon; clicking the bar does not stop a hands-free recording. | Partial (tap-to-latch on the bubble, WF-004) | M W L: Yes | Free | Med | 02 §2.1 #3 · [D-HandsFree] |
| WF-004 | Bubble tap = latched recording | Tap the idle bubble: start sound, live waveform, ✓ and X appear. ✓ stops and submits. Taps on the bubble body are ignored while recording. A shrunken bubble restores and starts in one tap. | Yes | — (Android-only surface) | Free until word cap | High | 01 §5.2–5.3, §18 #18 · [D-First], [TC-Android] |
| WF-005 | Bubble press-and-hold = push-to-talk | Hold records, release stops and submits. No Done button during a hold. Hold-detection threshold is not documented. | Yes | — | Free until word cap | High | 01 §5.2, §18 #19 · [D-First] |
| WF-006 | Cancel (Android) | X discards. Tap-started: cancels recording or transcription immediately and returns to idle. Hold-started: Cancel appears about 3 s into transcription (the 3 s figure is unverified). No undo of a cancel. | Yes | — | All | Med (3 s: Low) | 01 §5.2, §19, log #5 · [D-First] |
| WF-007 | Cancel with undo (desktop) | **Esc** (remappable) cancels; the notice offers Undo; audio is kept in history for recovery. On Windows Esc still reaches the focused app. | No | M W | Free | Med | 02 §2.1 #6 · [D-HandsFree], [D-Keys] |
| WF-008 | Shortcut customisation | Settings → Shortcuts. Rebindable: push-to-talk, hands-free, Enter rebind, Command Mode, paste last, copy last, cancel. Rules: ≤3 keys, ≥1 modifier (Esc for Cancel excepted), one action per shortcut, OS-reserved combos blocked, Caps Lock is the only non-modifier bindable alone. Up to four bindings per action (field guide only). Per device; never syncs. | No | M W | Free | Med (four bindings: Low) | 02 §2.1 #4, log #40 · [D-Keys] |
| WF-009 | Mouse-button triggers | Middle click and Mouse 4–10 bindable, alone or with a modifier; left/right excluded; the button loses its normal function. Logitech MX side buttons via Logi Options+ may not bind. | No | M W | Free | Med | 02 §2.1 #5 · [D-HandsFree] |
| WF-010 | Paste / copy last transcript | Paste last: Ctrl+Cmd+V (Mac), Alt+Shift+Z (Windows). Copy last: Ctrl+Cmd+C / Alt+Shift+X. Paste-last first retries dismissed, failed or unformatted dictations from saved audio. | No ("Undo / Paste Last Transcript" is documented for Mac and Windows only) | M W | Free | Med | 02 §2.1 #7; 01 §9 · [D-Retry] |
| WF-011 | "Press enter" spoken send | Saying "press enter" at the very end strips the phrase, pastes, then sends Enter. One-time confirmation; toggle in Settings → Experimental. Enter can be reassigned to another key. | No | M W | Free | Low–Med (field guide + undated roadmap entry) | 02 §2.1 #8 · [FG-cmd] |
| WF-012 | Direct routing shortcuts | An official article is titled "Route dictation directly to Slack, Email, or Calendar with keyboard shortcuts". Behaviour was not retrieved. | No | M W (assumed) | Unknown | Low (title only) | 02 §2.1 #9, §8 · [D-Route] |
| WF-013 | Hardware control surfaces | **Official:** Wispr Flow plugin for Logi Options+ (MX Keypad and similar) from 2026-12-15; keys map to push-to-talk, hands-free, Notetaker, Polish and show ready / recording / finishing. **Not a Wispr feature:** the Elgato Stream Deck "Wispr Flow Controls" plugin is an independent community plugin. | No (no hardware-button or headset trigger) | M (W not confirmed) | Free | High (Logitech) | 02 §2.1 #15, log #26–27 · [Logi] |
| WF-014 | iOS keyboard trigger | Mic key on the Flow keyboard. The Flow app must hold the audio session ("Start Flow"); since iOS 26.4 the app no longer returns automatically and the user swipes back. Lockdown Mode shows a Start button instead of the mic. | No (Android is an overlay, not a keyboard; a keyboard is the top Android request, 60 reviews) | i | Free | Med | 02 §2.9 #83–84; 12 §5.12 · [D-iOSKb], [D-iOS264] |
| WF-015 | OS-level entry points | iOS: Action Button (six shortcuts incl. Quick Dictation to Notes / Clipboard), six auto-installed Siri Shortcuts, Back Tap, two Control Center controls, Lock Screen widget, Live Activity. Needs Live Activities enabled. | No (no widget, Quick Settings tile, notification action, assistant gesture or hardware trigger in official docs; reviewers ask for them; one blog describing a tile and widget is uncorroborated) | i: Yes | Free | Med (iOS); High (Android absence) | 02 §2.9 #87; 01 §9, §18 #101–102; 13 §2 S54 · [D-iOSSc], [RevCSV] |
| WF-016 | Continuous Dictation (iOS) | Keep dictating while switching apps. Off by default; Settings → General; iOS app 2.0.9+; closing the Flow app ends it. Shipped early Dec 2026 (12-03 or 12-10). | No (whether a latched Android recording survives an app switch is undocumented; early reviews say it can drop) | i | Free | Med | 02 §2.9 #86, §6; 01 §17, §21 · [W-WhatsNew], [Releasebot] |
| WF-017 | Android: bubble is the only trigger | No double-tap, swipe, long-press menu, voice trigger or wake word on the bubble; no trigger when no text field is focused (see WF-127). | Yes (limit) | Desktop and iOS have several entry points | — | High | 01 §5.2, log #2; 13 §2 S28, S54 · [FG-android] |
| WF-018 | Processing gate (sequential pipeline) | Desktop: a new dictation is blocked while the previous one processes ("Flow was processing your last transcript", with Cancel). Android: while processing only Cancel is available. | Yes (limit) | M W | Free | Low–Med (field guide; Android from help extract) | 02 §2.1 #13; 01 §5.3 · [FG-model], [D-First] |
| WF-019 | Tap debounce | A minimum of half a second between repeats was read for Android in the first pass; the second pass found it only in the desktop hotkey article. Do not use as an Android parity number. | Unknown | M W (hotkey taps) | — | Low (unverified) | 01 §5.2, log #5 |
| WF-020 | Wake word / voice trigger | None for dictation on any platform. Two versions of the Command Mode article disagree on whether "Hey Flow" / "ask perplexity" at the start of a dictation runs a command. | No | M W: disputed | Paid (Command Mode) | Low | 02 §6; 13 §3.9 · [D-Cmd], [D-Mic] |

## 2. Overlay (Flow Bar / Flow Bubble) behaviour & settings

### 2a. Desktop Flow Bar

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-021 | Flow Bar | Small floating pill with three states: resting, recording, processing. White waveform when listening, blue when voice is detected. Click to start. | Partial (Flow Bubble is the analogue) | M W | Free | Med | 02 §2.1 #10 · [D-Bar] |
| WF-022 | Bar docking | Drag to dock left or right edge (full-screen overlay with drop zones); follows the display under the cursor. | Partial (edge snap, WF-028) | M W | Free | Med | 02 §2.1 #10 · [D-Bar] |
| WF-023 | Hide / snooze the bar | Right-click → "Hide for 1 hour" (only when resting and hovered). Settings → System → "Show Flow Bar at all times" off hides it indefinitely. "Don't show Notepad and Flow Bar in screen capture" hides it from screen shares. | Partial (fixed 10-min snooze only, WF-036; no permanent hide, no screen-capture exclusion documented) | M W | Free | Med | 02 §2.1 #11 · [D-Bar], [D-Trouble] |
| WF-024 | Bar quick controls | Right-click opens the mic picker; a language pill/globe switches between selected languages; a chevron opens "Auto Apply After Dictation" for transforms. | No (no menu, language switch or mic picker on the bubble) | M W | Free; transforms paid | Low–Med (field guide) | 02 §2.1 #12; 13 §3.1 · [FG-audio] |

### 2b. Android Flow Bubble

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-025 | Appear rule (default) | Bubble shows only when an editable field is focused **and** the on-screen keyboard is open, "even with an external keyboard". | Yes | — | All | High | 01 §5.1, §18 #15; 13 §2 S11 · [D-Trouble], [RevCSV] |
| WF-026 | Keyboard-free reveal | Optional Settings switch ("the optional setting to show the bubble without the keyboard"): a focused editable field alone reveals the bubble. Exact label and location unknown. Arrived between late Jul and mid-Sep 2026; no release note was found. | Yes (label unverified) | — | All | High (existence); Low (label) | 13 §3.11, S12; 01 §5.1 · [D-NotifReply], [OW-71], [FL-11] |
| WF-027 | Disappear rule | Hides as the keyboard starts closing. During starting / recording / processing it stays even if the keyboard closes or focus leaves. Hiding the bubble stops dictation and releases the mic immediately (since 1.6.0). | Yes | — | All | Med | 01 §5.1, §2, §18 #17 · [D-Setup], [FG-audio] |
| WF-028 | Drag and dock | Free vertical placement; snaps to left or right edge; default right edge. Dragging while dictating is allowed (it is the only gesture that works during dictation); dragging a shrunken bubble does not expand it. | Yes | Desktop bar docks left/right | All | Med | 01 §5.2, §5.4, §18 #22; 05 §8.3 · [D-Setup], [D-Trouble] |
| WF-029 | Rotation handling | Vertical position preserved across rotation; landscape and reverse-landscape handled incl. navigation bars and cutouts; repositions on foldable screen changes (field guide). | Yes | — | All | Med | 01 §5.4, §18 #23 · [D-Trouble] |
| WF-030 | Position memory | One global position. No per-app position. After a snooze the bubble returns to the default right edge, not where the user left it. | Partial (one global position; lost after a snooze) | — | All | Med (per-app absence: Low, inference) | 01 §5.4 · [D-Snooze] |
| WF-031 | Bubble size | Settings → Flow Bubble Size: slider with four stops ("small, default, large, and extra large" = 0.7× / 0.85× / 1.0× / 1.15×), live preview, default 0.85× (second stop). Reset restores size only. | Yes | — | All | Med | 01 §5.5, log #6; 13 §2 S14 · [D-Bubble] |
| WF-032 | Bubble opacity | "Flow Bubble Opacity" slider 20%–100% with its own Reset (range is in Wispr's "What's new", entry "v1.52"). Five steps and 80% default come from the field guide only. | Yes | — | All | Med (range); Low (steps, default) | 13 §3.7, S15; 01 §5.5 · [W-WhatsNew], [FG-android] |
| WF-033 | Shrink when idle | "Shrink the bubble when not in use": idle bubble shrinks to a compact icon after a fixed 5 s. Off by default. Recording, processing, errors and repair restore full size. | Yes | — | All | Med | 01 §5.5, §18 #26; 13 S16 · [D-Bubble] |
| WF-034 | Shrink to a dot | Sub-toggle: idle bubble becomes a dot. Off; needs the master toggle. | Yes | — | All | Med | 01 §5.5, #27 · [D-Bubble] |
| WF-035 | Shrink in search fields | Sub-toggle: shrinks immediately in in-app search/filter inputs; browser URL bars do not count. Off; needs the master toggle. | Yes | — | All | Med | 01 §5.5, #28 · [D-Bubble] |
| WF-036 | Snooze | Drag **slowly** to a bottom-centre target and release (a quick flick does not show the target); vibration confirms. Only while idle in a text field. Fixed **10 minutes**, "cannot be customized". While snoozed, focusing a field or typing does not reveal the bubble. Does not survive a force-stop; unavailable while reconnecting or while the accessibility repair prompt shows. | Yes | Desktop: "Hide for 1 hour" | All | High | 01 §5.6, log #8; 13 S17 · [D-Snooze] |
| WF-037 | Shake to end snooze | Shake the unlocked phone "firmly twice within 1.2 seconds, in any direction". Blocked inside banking apps; accessibility must be on. Articles disagree on whether a text field must be open (troubleshooting: yes; hands-free: no, bubble returns at the next focused field). | Yes | — | All | Med | 01 §5.6, §19; 13 S17 · [D-Snooze], [D-HandsFree] |
| WF-038 | End snooze in app | "End snooze now" on the "Bubble is snoozed" Home card. | Yes | — | All | Med | 01 §5.6, #31 · [D-Snooze] |
| WF-039 | Shake to summon the bubble anywhere | **Removed.** Early builds let a shake summon the bubble anywhere; by 1.8.5 (Apr 2026) the shake only ends a snooze. Still requested in reviews. | No (removed) | — | — | High (review data read directly) | 13 §1 item 10, S13, N22 · [RevCSV] |
| WF-040 | Recording state | Start sound, live waveform, ✓ and X; body taps ignored. | Yes | Desktop bar waveform | All | Med | 01 §5.3, #32 · [FG-android], [D-First] |
| WF-041 | Processing state | Done unavailable; only Cancel remains. Text appears only after processing; no streaming preview. | Yes | — | All | Med | 01 §5.3, #33 · [D-First] |
| WF-042 | Error and recovery states on the bubble | Slow: toast "Taking longer than usual. Your audio is saved in the app." Failed: "Failed to transcribe. Saved in the app." + Retry on the bubble (tapping the icon instead starts a new dictation). Insertion failed: Paste action on the bubble, "Text copied to clipboard" notification, Copy button beside the bubble for ~5 s when insertion cannot be confirmed. | Yes | — | All | Med | 01 §5.3, #34 · [D-Slow], [D-Paste], [D-Retry] |
| WF-043 | Offline state | Bubble turns grey; tap and hold blocked; "No internet. Try again later". | Yes | — | All | Med | 01 §5.3, §11, #35 · [D-Limits], [D-Slow] |
| WF-044 | Reconnect / repair states | Reconnecting: spinner, not tappable, snooze unavailable (TalkBack: "Flow Bubble is reconnecting. Dictation paused."). Accessibility revoked: warning triangle, tap opens repair screen. Stopped responding: retry icon. | Yes | — | All | Med | 01 §5.3, #36 · [D-Trouble], [D-Reverify], [D-A11y] |
| WF-045 | Word-limit and session-limit states | Word limit: a notice or upgrade sheet replaces a recording (WF-220). Session: one heavy vibration and a message at ~4 min (WF-062). | Yes | — | Free (word limit) | Med | 01 §5.3 · [D-Plans], [D-Session] |
| WF-046 | Sensitive-field hiding | Hidden in password, PIN, numeric and phone-number fields, including custom fields the app marks as password. | Yes | iOS: auto-switches to the system keyboard for number/phone/decimal/email fields | All | Med | 01 §5.1, #37; 02 #88 · [D-Limits] |
| WF-047 | Banking / payment / password-manager hiding | Automatic, Android only, per app package, "cannot be turned off", list not editable, updated only with app updates; banking websites in browsers not covered. Effect: bubble hidden, no field text read, shake blocked; toast "Flow Bubble is disabled inside banking apps". Named: PayPal, Venmo, Cash App, Google Wallet, Google Pay, PhonePe, BHIM, Wise, Revolut, FNB, "Thai banking apps", password managers. **List size unknown** ("over 100" is field-guide-only; "over 130 apps across 9 regions" in report 07 was not reproducible). Edge case: if detection is briefly unavailable, typing or a shake can momentarily reveal the bubble. A dictation in progress when a banking app opens is stopped and copied to clipboard (field guide). Hiding does not stop banks refusing to run: see WF-048. | Yes | Desktop: banking/financial apps are skipped for context reading only | All | High (existence, fixed); Low (count) | 01 §5.8; 13 §3.15, S18; 11 §6 · [D-Banking], [FG-android] |
| WF-048 | A pause that satisfies banking apps | None. Some banking apps look at which accessibility services are enabled; Wispr's help centre says hiding the bubble does not change what they see. The documented route is switching the service off in Android Settings before banking and back on afterwards. 45 Android reviews say a bank or payment app refuses to run, or flags Flow, while Flow is enabled. | No | No (Android-only problem) | — | Med | 11 §1, §6; 12 §4 rank 10 · [D-Banking], [D-A11yPerm], [RevCSV] |
| WF-049 | User per-app hide / allow list | None. "You cannot edit the restricted-app list." Reviewers ask to include/exclude apps. | No | Desktop: none found either | — | High | 01 §5.7, #41; 13 S19 · [D-Banking], [RevCSV] |
| WF-050 | Notification replies and browser address bars | Bubble shows in standard inline notification reply boxes and in Chrome / Firefox / Edge address bars even where field type would suppress it; Chrome's address bar can reject the text. Docs warn not to dictate passwords or 2FA codes there. | Yes | — | All | Med | 01 §5.1, #39–40 · [D-NotifReply] |
| WF-051 | Surfaces where the bubble does not work | Launcher search, Settings search, system quick-search, in-call/dialer screens; apps with custom input systems "may not yet be supported". | Yes (limit; documented gaps) | — | — | Med | 01 §5.1 · [D-Paste], [W-Android] |
| WF-052 | Hardware keyboard / Samsung DeX | With no soft keyboard the bubble does not appear by default (needs WF-026); reviewers report DeX and tablet-with-keyboard as unusable. | Partial (needs the keyboard-free switch) | — | — | High (reviews read directly) | 13 §2 S5, §3.13 · [RevCSV] |
| WF-053 | Screen-reader support for the bubble and app | Tested with TalkBack; bottom-nav and Dictionary controls announced; Dictionary edit/delete are swipe actions. Known gaps: looping setup videos undescribed; one error icon announced as "Image". | Yes | VoiceOver / NVDA / JAWS tested on other platforms | All | Med | 01 §5.9, #42; 02 #76 · [D-A11y] |
| WF-054 | Bubble appearance options | Only size, opacity and shrink. No colour, shape, icon or theme option; no gesture remapping. | No | — | — | Med (absence in docs) | 01 §0 item 6, §20; 13 S33 |

## 3. Dictation engine & session limits

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-055 | Cloud-only pipeline | Audio → Wispr cloud speech model → LLM formatter → insert at cursor. "Transcription always happens in the cloud"; "We don't offer on-prem, private tenant, or offline deployment today." Internet required; no offline or on-device dictation on any plan or platform. Notetaker can record offline but transcribes later in the cloud. Possible iOS exception: WF-057. | Yes (limit; cloud only, no offline mode) | Same on M W L i | All | High | 02 §1, log #1; 05 §1, §9, log #1; 01 §12, #45 · [D-Limits], [W-Data] |
| WF-056 | Behaviour without network | Android: starting offline is blocked (grey bubble, nothing recorded). A mid-dictation drop keeps the audio for Retry. iOS has a known issue of missing audio chunks on unstable connections. | Yes (limit) | Desktop: retry within 14 days | All | Med | 01 §11; 05 §11 · [D-Slow], [D-Retry] |
| WF-057 | iOS offline drafts ("Turtle mode") | Known from an article title only: "Turtle mode on iOS: on-device drafts and tap to insert". A third-party GitHub issue says the draft is made only when the cloud is unreachable. | No | i (existence not confirmed) | Unknown | Low (title only) | 02 #90 · [D-Turtle], [VoxMD] |
| WF-058 | Network diagnostics and VPN compatibility | No built-in connection test. A help article covers VPN, proxy and DNS-filter problems on Android; the field guide relays that Flow does not work with most VPNs. A second article tells IT teams what to allow. | No (help article only) | No (help article only) | — | Med; Low (VPN statement) | 13 §5.3, N17; 03 §2.5; 05 §10.1 · [D-Network], [D-NetCfg], [FG-trouble] |
| WF-059 | Speech models | Before autumn 2026 Flow "ran several speech recognizers on each dictation and used the best result". **Canto 1** (in-house; previewed 2026-08-17, production ≈2026-09-15, research post 09-17; press: ~2 B parameters; "all users" not independently confirmed). **Canto-2** (post dated 2026-11-23, rollout from 11-24; ~10× larger): "Mac, Windows, iOS, and Android in the Americas", other regions rolling out. Wispr-reported only: English WER 3.16% → 2.73%; 14-language average 9.9% → 6.3%; hard dictionary-term recall 41% → 69%; ~31% of the hardest terms still missed; recall drops as the dictionary grows. Same engine on every tier. | Yes (Americas; elsewhere rolling out) | all | All | High (dates); Med (numbers are vendor benchmarks) | 02 §2.12 #109–110, log #22–23; 05 §4, log #3–6; 01 §1 · [W-Canto2], [9to5Mac-Canto2] |
| WF-060 | LLM formatter and latency budget | 2025 state: fine-tuned Meta Llama on Baseten (AWS, TensorRT-LLM), 100+ tokens in <250 ms; whether it is still the formatter in Dec 2026 is not public. Published target: **≤700 ms p99** from end of speech to formatted text (<200 ms ASR, <200 ms LLM, 200 ms network). After Canto 1, dictations taking >1 s fell 54% on desktop and 37% on mobile (Wispr's figures). Competitor-run tests report ~400–900 ms. No independent Android latency measurement exists. | Yes | all | All | Med (self-reported targets) | 05 §3.4, §4, log #2, #4, #33 · [W-TechChallenges], [Baseten] |
| WF-061 | Client transport | How the apps talk to Wispr's service is not documented by the company. Third-party technical write-ups about the desktop client exist and were not used for the design. Just Talk never connects to Wispr's service. | Unknown | Unknown | — | Low (not documented) | 05 §3 |
| WF-062 | Session cap (Android) | **5 minutes.** Warning at 3:59 ("1 minute left before you reach the 5-minute limit.") with one heavy vibration; automatic stop-and-submit at 4:59; audio is transcribed, not discarded. "Cannot be changed or disabled, and there is no remaining-time display." Each session gets a fresh five minutes. Applies to every plan (paid not stated explicitly). Stale texts saying "no maximum", "6 minutes" or a reviewer's "10 minute limit" are superseded. | Yes (limit; fixed) | — | All | High | 13 §3.5, S20; 01 §13.4 · [D-Session], [D-HandsFree], [RevCSV] |
| WF-063 | Session cap (desktop) | **20 minutes**; warning at 19; auto-stop and paste at 20 with a "Recover text" button; Free and Pro alike; no setting extends it. | n/a (Android cap: WF-062) | M W | All | High | 02 §2.1 #14, log #7 · [D-Session20], [FG-model] |
| WF-064 | Session behaviour (iOS) | Fixed **5 minutes**, no advance warning per the field guide. Recording continues when locked or in another app, with a stop control on the Lock Screen and Dynamic Island. Idle auto-stop setting "Disable Flow after": Never / 1 hour / 15 min / 5 min (default) / Immediately. | n/a (Android cap: WF-062) | i | All | Med | 02 §2.1 #14, §2.9 #85 · [D-Orange], [D-iOSKb] |
| WF-065 | Elapsed / remaining-time display | None on Android. | No | Desktop: warning at 19 min only | — | Med | 01 §18 #44; 13 S20 · [D-Session] |
| WF-066 | Live streaming transcript | Absent by design: the UI shows a waveform and then the finished text (Wispr's design post calls live streaming "fast but shallow"). iOS Scratchpad: "after processing, not word by word". | No | No (M W i) | — | Med | 05 §3.1; 01 §6, #60; 02 #52 · [W-VoiceDesign] |
| WF-067 | Text insertion (Android) | Accessibility Service inserts into the focused field (which accessibility action is used is undocumented). During recovery Flow "does not replace existing field contents, and adds text at the end when cursor placement cannot be determined". Direct insertion claimed for WhatsApp, Telegram, Messenger, Instagram, Teams, Signal, Slack, Discord, Snapchat, Google Messages, Gmail (2.0.0 fixed false failures there). "More reliable text-field insertion" in 2.3.0. Goes to the clipboard instead when the target is not editable, insertion does not finish, the screen is large or complex, or the field holds more than **100,000 characters**. Reviews to late Sep 2026 report two repeatable WhatsApp faults: only the first message in a chat lands, and the hint word "Message" is inserted. | Yes | — | All | High | 01 §6, log #2; 05 §7.3, log #14; 13 §4.1; 14 §3.6, §4; 12 §9 · [D-Insert], [Play], [FG-android] |
| WF-068 | Insertion verification and its limits | Flow tries to confirm the text landed; some apps cannot be checked, "so no clipboard notification or copy button may appear even when text is missing". No guaranteed retry: "a stalled app can leave text on the clipboard rather than risk a late duplicate." Some apps report a paste failure though the text landed; pasting again duplicates it. | Yes | — | All | Med | 01 §6 · [D-Insert], [D-Paste] |
| WF-069 | Wrong-app guard | Flow says it guards against inserting into the wrong app after an app switch or in split-screen: it refuses to insert into an app that is neither where dictation started nor the current foreground app. | Yes | iOS: inserts only if the user returns to the same app within 3 s, else text stays in History | All | Med | 01 §6, #64; 14 §3.6; 02 #85 · [D-Setup], [D-iOSKb] |
| WF-070 | Text insertion (desktop) | Pastes through the clipboard and then puts the previous content back, per Wispr's docs: in a Windows terminal, about half a second after the terminal reads the text; in a slow app or remote viewer the dictation can stay on the clipboard "up to about 7 seconds"; not restored if the user copied something meanwhile. Restoration covers text, HTML and common images, not files, PDF, RTF, audio or CSV. Dictated text is marked concealed so clipboard managers skip it (field guide). Cursor, VS Code and Windsurf on Windows are pasted into with Shift+Insert. Non-QWERTY layouts can break the paste keystroke (help article; report 03 relays a field-guide line that adds Android). | n/a (Android insertion: WF-067) | M W | Free | Med | 05 §7; 02 §2.6 #66; 03 §2.1; 13 §5.3 · [D-Limits], [D-IDE], [FG-coding] |
| WF-071 | Text insertion (iOS) | Through the keyboard extension (no clipboard). "Quick Dictation to Clipboard" shortcut writes to the clipboard when the Flow keyboard is not active. | n/a (Android insertion: WF-067) | i | Free | Low–Med | 05 §7.4; 02 #88 · [FG-ios] |
| WF-072 | Whisper / quiet speech | Marketed as working "even when you're whispering". No whisper-mode setting on any platform; docs advise speaking ~1 cm from the mic, choosing the mic manually and turning sounds off. | Partial (claim only; no setting) | Same (M W i) | Free | Med | 01 §8.7; 02 §2.7 #70 · [D-Mic], [W-Features] |
| WF-073 | Speed claims | Android launch claimed an infrastructure rewrite making dictation "30% faster". The free tier is slowed past the soft word limit (WF-220). | Yes | — | — | Med (vendor claim via press) | 01 §2, log #1 · [TC-Android], [W-ChangelogLaunch] |
| WF-074 | Audio / video file transcription | **Not supported** on any platform or plan; only live microphone speech and meetings Flow records itself. (Otter / Granola TXT/SRT transcript import exists in Notetaker.) | No | No | — | High | 02 §2.5 #58, log #15; 13 N18 · [D-Upload] |

## 4. AI auto-edits / cleanup / Smart Formatting

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-075 | Smart Formatting (switch) | Fixes punctuation, capitalisation and spacing; does not fix misheard words. On by default. Desktop toggle; iOS toggle (Settings → Personalization → Smart Formatting). **Android: "always applied on Android, with no toggle".** Wispr's own articles disagree on whether the toggle applies per account or per device elsewhere. | Partial (feature yes, control no) | M W i: toggle | Free | High | 13 §3.2, S22; 01 §8.1; 02 #17 · [D-SmartFmt], [D-SFB], [FG-cleanup] |
| WF-076 | Auto Cleanup level (Beta) | Flow hub → Style → Auto cleanup. **None** pastes the raw transcript (and turns AI formatting off for non-English); **Light** removes fillers and fixes grammar; **Medium** also rewords for clarity and concision. **High/Full retired** (a saved High becomes Medium). Default disputed: Light per one third-party post, Medium per the June field guide. Global, stored per device, not per app. Wispr's changelog (9 Jul 2026) says the setting was "too aggressive for some users". | No (no level, no verbatim mode) | M W | Free | Med (levels); Low (default) | 02 §2.2 #16, §6, log #9; 01 §8.1, §17 · [D-AutoCleanup], [FG-cleanup] |
| WF-077 | Filler removal | Removes "um", "uh", "like", false starts and repetitions "unless they add clear meaning". Always on on Android; on at Light and above on desktop. | Yes (always on) | all | Free | Med | 01 §8.1, #47; 02 #19 · [D-SmartFmt], [D-AutoCleanup] |
| WF-078 | Backtrack (self-correction) | Cue phrases ("scratch that", "actually", "no actually") delete the retracted words: "5 pm, no actually 6 pm" → "6 pm". A cue alone is not enough; an unfinished fragment with no replacement stays; ambiguous replacements keep both versions. Part of Smart Formatting (off when it is off). | Yes (always on) | M W i | Free | High | 01 §8.1, #48; 02 #18 · [D-SmartFmt], [D-SFB], [Play] |
| WF-079 | Automatic lists and paragraphs | Numbers or sequence words ("one… two…", "first… second…") produce a list; paragraphs inserted automatically. On Android lists arrive as plain text. | Yes (plain-text lists) | all | Free | Med | 01 §8.1, #49; 02 #20; 13 S22 · [D-SFB], [D-SmartFmt] |
| WF-080 | Spoken punctuation and breaks | Say the mark by name ("period", "comma", "question mark"); spoken punctuation beats automatic. "New line" and "new paragraph" work regardless of the Smart Formatting setting. | Yes | all | Free | Med | 02 #21; 01 §8.1 · [D-SFB] |
| WF-081 | Numbers and units | Numbers and units are standardised. | Yes | all (assumed) | Free | Med | 01 §8.1 · [D-SmartFmt], [Play] |
| WF-082 | Context-aware punctuation and capitalisation | In messaging apps Formal keeps the final period; Casual and Very casual drop it (Casual: for dictations up to 10 sentences). Text before/after the cursor decides leading/trailing spaces and capitalisation. Capitalisation adapts to cursor position (mid-sentence vs start). | Yes | all | Free | Med | 02 #22; 05 §5.4 · [D-Styles], [D-Caps] |
| WF-083 | Capitalisation control | Rules only: no user setting found on any platform. A help article is titled "Why Flow capitalizes words mid-sentence, and how to control it"; the control it describes was not retrieved. | No | No (not confirmed) | — | Low–Med (absence) | 02 #22; 13 §5.3, N20 · [D-Caps] |
| WF-084 | Diff and undo of AI edits | Opt+O / Win+Alt+O opens a diff of the last cleanup or transform (additions highlighted, removals struck through) with Accept, Undo, Copy, thumbs, Retry. "Undo AI edit" on the Home tab restores the raw dictation. | No (raw transcript not exposed; no "show original") | M W | Free; transforms paid | Low (field guide only) | 02 §2.2 #23 · [FG-cleanup] |
| WF-085 | Documented cleanup failure modes | Wispr's own Android article says cleanup can drop a leading "so", remove deliberate repetition or rewrite a phrase. No way to opt out on Android. | Yes (limit) | Desktop can choose None | — | Med | 01 §8.1 · [D-SmartFmt] |
| WF-086 | Per-app or per-dictation cleanup level | None on any platform. | No | No | — | Low–Med (field guide + absence) | 02 §5 item 3 · [FG-cleanup] |

## 5. Styles & tone

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-087 | Styles per app category | Four fixed categories: Personal (messages), Work (messages), Email, Other. Four fixed styles: **Formal** (caps + punctuation), **Casual** (caps, less punctuation), **Very casual** (no caps, little punctuation; Personal only), **Excited** (more exclamation marks; Work / Email / Other only). A save is needed on Android: WF-092. | Yes | M W i | Free | High | 01 §8.2, log #23; 02 #34; 13 §3.10, S23 · [D-Styles] |
| WF-088 | "Gen Z" style | "Gen Z is not supported on Android and follows the no-style trailing-period rule" — so a fifth style exists on at least one other platform (which one is not documented; report 02 lists only four). | No | Exists somewhere (unknown) | Unknown | Med | 13 §3.10; 01 §8.2 · [D-Styles] |
| WF-089 | English-only | Style formatting applies only to English; the tab is hidden if no English variant is selected. | Yes (limit) | all | — | Med | 01 §8.2; 02 #35, log #10 · [D-Styles] |
| WF-090 | Defaults | Mac/Windows: every category Formal. iOS/Android: Personal (incl. Messages, WhatsApp) Casual, others Formal. | Yes | M W i | — | Med | 01 §8.2; 02 #36; 13 §3.10 · [D-Styles] |
| WF-091 | App → category mapping | Automatic and not user-editable. Instagram, Discord, Signal = personal; LinkedIn = work. Tie-break order Personal → Email → Work → Other. | Yes (no user mapping) | all | — | Med | 02 #37; 01 §8.2 · [FG-styles] |
| WF-092 | Applying a change | Android: changes need Save and apply to the next dictation only. | Yes | — | — | Med | 01 §8.2 · [D-Styles] |
| WF-093 | Style setup prompt | "Make Flow sound like you" card stays on Style and Home until completed. | Yes | — | — | Med | 01 §4.1 · [D-Styles] |
| WF-094 | iOS keyboard style switcher | Tapping the style name on the keyboard shows the four styles; a keyboard-picked style lasts **15 minutes** after the dictation that used it, then reverts. Added because iOS 26.4 stopped per-app style detection. | No (no on-bubble style switch) | i | Free | Med | 02 §2.4 #38 · [D-Styles], [D-iOS264] |
| WF-095 | Style sync | Preferences sync across devices, last write wins, up to an hour to propagate. | Yes | all | — | Low (field guide) | 02 #39 · [FG-styles] |
| WF-096 | User-defined styles / free-form prompt | Not found on any platform; the Styles tab offers only presets. Custom tone exists only through desktop Transforms prompts and writing samples. | No | No (workaround on M W, paid) | — | Low–Med (absence) | 02 #40, log #10; 01 §8.2 |

## 6. Command Mode & Transforms

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-097 | Command Mode: edit selection | Off by default (Settings → Experimental). Hold **Fn+Ctrl** (Mac) / **Ctrl+Win+Alt** (Windows), speak an instruction, release; the selection is replaced; undo with Cmd/Ctrl+Z. Selection ceiling **1,000 words**. Output pasted as returned, without dictation formatting. | No | M W ("Available on: Mac, Windows") | Paid or active trial | High | 02 §2.3 #24, log #11; 01 §9; 13 S27 · [D-Cmd], [FG-cmd] |
| WF-098 | Command Mode: generate / ask | With nothing selected, the answer or draft is inserted at the cursor. No wake word needed. | No | M W | Paid | Med | 02 #25 · [D-Cmd] |
| WF-099 | Web search hand-off | Search-type commands open Perplexity with the selected text appended; app-building commands open the result in the browser. On iOS, spoken command phrases can open a web search, but in-place editing is "not currently working". | No | M W; i partial | Paid | Med | 02 #26, log #11 · [D-Cmd] |
| WF-100 | Recall and calendar read | Command Mode can recall content from past dictations, notes or meetings and read calendar events and reminders; it cannot create them. | No | M W | Paid | Low (field guide) | 02 #27 · [FG-cmd] |
| WF-101 | Voice-configured rules | Saying a preference ("Always capitalize acronyms") is recognised as a settings change and shown with an Apply button. | No | M W | Paid | Low (field guide) | 02 #28 · [FG-cmd] |
| WF-102 | Transforms (Beta) | Highlight text, press a shortcut, AI rewrites in place in any supported app. Built-ins: **Polish** (Opt+1 / Win+Alt+1) and **Prompt Engineer** (Opt+2 / Win+Alt+2). 1–1,000 words per run. Shipped 2026-05-01 (v1.5.113). | No | M W | Paid or trial | High | 02 #29, log #12 · [D-Transforms], [RelSh] |
| WF-103 | Auto Apply After Dictation | A transform can run automatically after every dictation (chevron on the Flow Bar). | No | M W | Paid | Med | 02 #12, #29 · [D-Transforms], [FG-cmd] |
| WF-104 | Custom transforms | Name + prompt + shortcut. Up to **eight** custom transforms; stored per machine; do not sync. | No | M W | Paid | High | 02 #30, log #12 · [D-TfCfg], [FG-styles] |
| WF-105 | Polish rules | Five toggleable defaults (Make more concise, Reword for clarity, Reorder for readability, Add structure for readability, Maintain your tone), two Pro-only (Clarify main point, Refine phrasing for impact), plus up to five custom rules of ≤50 words. | No | M W | Mixed | Low (field guide) | 02 #31 · [FG-styles] |
| WF-106 | Writing samples | Up to 5 samples per prompt, 50–500 words each; sync Mac ↔ Windows; not on iOS; with model-improvement off only metadata is uploaded. | No | M W | Paid | Low (field guide) | 02 #32 · [FG-styles] |
| WF-107 | Polish on iOS | Rolling out gradually (Q2 2026), 10-word minimum, 1,000-word maximum. | No | i (rollout) | Unknown | Low (field guide) | 02 #33 · [FG-cmd] |
| WF-108 | Translate selected text | Only as a Command Mode edit of selected text (WF-157). | No | M W | Paid | Med | 02 #69 · [D-Lang] |

## 7. Dictionary

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-109 | Personal dictionary | Add words (Android: Dictionary tab → +). **60 characters** per entry. Syncs across devices; Android refreshes at sign-in and whenever Dictionary is opened. Shipped on Android by late Mar 2026 (absent at launch). | Yes | M W i | Free | High | 01 §8.3, log #16; 02 #41; 13 S25 · [D-Dict], [FG-dict] |
| WF-110 | Active-set cap | Desktop: each dictation carries up to **200 entries from each list** (personal words, team words, corrections, snippets). **Android uses only the 200 most recently modified words.** A stale article mentions "40 manually-added entries" (unverified). | Yes (limit) | M W: 200 per list | — | High (vendor docs, two extracts + field guide) | 01 §8.3; 02 #44, §6, log #13; 13 S25 · [D-Dict], [D-Shared] |
| WF-111 | Replacement rules ("Correct a misspelling") | Map a recurring wrong spelling to the right one. Create on Mac / Windows / iOS. **Android applies synced corrections but cannot create them.** | Partial (read-only) | M W i | Free | High | 01 §8.3, #69; 02 #42 · [D-Dict], [FG-dict] |
| WF-112 | Auto-learned words | With "Auto-add to Dictionary" on (System → Extras), Flow watches the same field after inserting; if the user corrects the spelling of a proper noun or uncommon name, it is added automatically (common words excluded). Wispr: "It learns from edits when you edit a dictation immediately after speaking, but otherwise is not monitoring your keystrokes." Further detail: entries carry a ✨ badge and are learned "from corrections, app context, meeting summaries, or transcripts"; only when local storage is "normal". An undated "What's new" entry says "Android users can now teach Flow their vocabulary" (scope unclear). | Unknown (no Android auto-learn setting documented) | M W | Free | Med (desktop); Low (Android) | 02 #43, #112; 05 §6; 13 §4.2 · [D-Dict], [W-WhatsNew] |
| WF-113 | Starred priority / sorting | Starred words win conflicts; star state is local to each desktop. No starring or sorting on Android. | No | M W | Free | Low (field guide) | 02 #45; 01 §8.3, #70 · [FG-dict] |
| WF-114 | Bulk import | Dictionary via CSV; ≤1,000 valid entries and ≤3 MB per file (3 MB: field guide + one blog); duplicates filtered case-insensitively. Settings → Experimental. | No | M W | Paid or active trial | Med | 02 #46, log #13; 01 §9 · [D-Bulk] |
| WF-115 | Export | No dictionary or snippet export found on any platform. | No | No | — | Low (absence) | 01 §20 item 21; 02 §7 item 10 |
| WF-116 | Team / shared dictionary | Shared words apply to every member; scope whole organisation or a department; optional admin approval ("pending"); only admins edit shared entries; personal entries win. Tier disputed (Pro per several reviews; Growth/Enterprise per field guide). Android shows team filter chips only for Enterprise ("Business plan") users with active or trialing status. | Partial (view/use on eligible plans) | all | Team plans (tier disputed) | Med | 02 #47, §6; 01 §8.3, log #50 · [D-Dict], [FG-dict] |
| WF-117 | Dictionary / snippet uniqueness | A word cannot be both a dictionary entry and a snippet trigger. | Yes (limit) | all (assumed) | — | Med | 01 §8.3, #73 · [D-Snip] |

## 8. Snippets

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-118 | Snippets (voice text expansion) | Say the trigger alone or inside a sentence; the saved expansion replaces it. Trigger ≤**60 characters** ("Snippet is too long (max 60 characters)"); duplicates rejected. Expansion ≤**4,000 characters** incl. formatting (Android editor has no cap, but >4,000 is skipped by sync). Longest match wins; the 200 most recently edited snippets expand inline, older ones only when spoken alone. Android since 1.5.2 (2026-04-02); applied during dictation since 1.8.x. Expands by voice only: typing the trigger does nothing (one reviewer asks for it). | Yes | M W i | Free | High | 01 §8.4, #72; 02 #48, log #13; 13 S26; 12 §5.11 · [D-Snip], [RevCSV] |
| WF-119 | Rich-text snippets | Bold, italic, bulleted/numbered lists, links, Markdown-style shortcuts on desktop. Mobile: reports disagree — "plain text for now" (What's new, Nov 2026; reports 01, 02) versus "On Android, compatible apps receive formatted text; others receive plain text" (current snippets article per addendum 13). Use the latter. | Partial (formatted only in compatible apps) | M W full; i plain | Free | Med | 13 S26, §6; 02 #49; 01 §6 · [D-Snip], [W-WhatsNew] |
| WF-120 | Android snippet editing | Snippets tab → +; swipe left-to-right to edit, right-to-left to delete. Cached locally; sync at sign-in and when the tab is opened. | Yes | — | Free | Med (swipe directions: Low) | 01 §8.4 · [D-Snip], [FG-snip] |
| WF-121 | Snippet bulk import | JSON (`name`, `text`); same ≤1,000 entries / ≤3 MB limits. | No | M W | Paid or trial | Med | 02 #46 · [D-Bulk] |
| WF-122 | Team snippets | Shared library for approved replies, links, templates; personal snippets take priority. | Partial (via sync on eligible plans; Android UI not documented) | all | Team plans | Med | 02 #50 · [D-Snip] |
| WF-123 | Long-snippet insertion | A troubleshooting guide exists for "Snippets pasting only part of the text or code". | Yes (limit; known failure) | M W | — | Med | 13 §5.3, N21 · [D-SnipPartial] |
| WF-124 | Variables / placeholders in snippets | None found (static text only). | No | No | — | Low (absence) | 02 §7 item 11 |

## 9. Scratchpad / Notes

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-125 | Scratchpad (desktop) | Replaced Flow Notes on 2026-05-01 (v1.5.113). Floating panel that does not steal focus; shortcut **Opt+S** / **Win+Alt+S**; five tabs per window; rich text; images (≤5 MB each, ≤10 per note); pinning (local per device); version history; transforms bar with suggestion chips. | No | M W | Free | Med | 02 §2.5 #51 · [D-Scratch], [FG-notes] |
| WF-126 | Scratchpad / Notes (iPhone) | Scratchpad tab; "+" then dictate; text arrives after processing. Notes grouped by date; search covers titles and bodies; pull to refresh. Action Button "Quick Dictation to Notes" (2026-05-01). | No | i | Free | Med | 02 #52, §4 · [D-iOSNotes], [W-WhatsNew] |
| WF-127 | Scratchpad on Android / dictate with no field focused | **Absent.** "No hands-free voice trigger (tap the bubble to begin) and no Scratch Pad on Android"; "It is not yet available on Android." Reviewers ask for an in-app record button. Report 01 called its source stale; addendum 13 confirms with a current article. | No | M W i | — | High | 13 §3.9, S28; 01 §9 · [D-Mic], [W-WhatsNew], [RevCSV] |
| WF-128 | Notes sync | Scratchpad notes sync across devices, independent of the dictation cloud-storage switch since 2026-09-28 (earlier required Cloud Sync). | No | M W i | Free | Med | 02 #52, §6 · [W-WhatsNew] |
| WF-129 | Scratchpad as paste-failure safety net | If text cannot be pasted, desktop Flow opens the Scratchpad with the transcript inside. | No (Android falls back to clipboard + history, WF-143) | M W | Free | Low (field guide) | 02 #53 · [FG-notes] |
| WF-130 | Admin: disable Scratchpad | Organisation setting to turn Scratchpad (Notes) off. | n/a (no Scratchpad on Android) | Web admin | Growth / Enterprise | Med | 02 #94 · [D-NoScratch] |

## 10. Notetaker / meetings

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-131 | Bot-free meeting recorder | Records Zoom, Google Meet, Teams, Slack huddles and in-person meetings from the device; no bot joins. Live transcript, then a second pass over the full recording for a summary by topic with decisions and owners. Mac 2026-08-05, Windows 09-15, iPhone 11-18, Linux 12-16. | No ("On Android, dictation is available now, and Notetaker is coming soon"; one extract says "coming to Android phones in 2027") | M W i L | Free with limits | High | 02 §2.11 #104, log #21; 13 S29 · [W-NtPost], [W-Notetaker], [9to5Mac-Nt] |
| WF-132 | Notetaker settings | "Automatically detect any call" on; "Start Notetaker automatically" off; max length 30 min / 1 h / **2 h default** / 3 h; "Stop when call ends" on. 21 languages, auto-detected; live-transcript translation. | No | M W | — | Med | 02 #105, #69 · [D-NtSet], [D-NtLang] |
| WF-133 | Briefs, Ask, sharing, organisation | Pre-meeting briefs from Gmail, Slack, past notes and the web with source links; "Ask Wispr" across meeting history with citations; share by link or email; folders (Oct 2026); natural-language filing and meeting summaries (Dec 2026); speaker detection and @-mentions (2026-10-30); meeting search; Otter transcript import (2026-09-04); slide capture from Google Meet screen shares (date disputed: 10-09 vs 11-27). | No | M W i | Free / Pro | Med | 02 #106, §4, §6 · [W-NtPost], [W-WhatsNew] |
| WF-134 | iPhone scope | Records conversations in the room only (not phone or video calls); starts from widgets or the Action Button; keeps recording when locked. | No | i | Free | Med | 02 #107 · [W-NtIos] |
| WF-135 | Retention and allowance | Free: last 30 days of meetings; Pro: unlimited history. Whether Free recording is unlimited is disputed (pricing page per trackers: "Unlimited meetings · 30-day meeting history"; Wispr FAQ: weekly meeting limit, one outlet says 50/week). Uploaded meeting audio kept 7 days by default (marketing page only). | No | M W i L | Free / Pro | Med (30-day); Low (allowance) | 02 #108, §6, log #38 · [D-PlanTable], [W-Pricing] |
| WF-136 | Meeting-recording recovery; menu-bar agenda | Recovery of interrupted meeting recordings (2026-10-09). macOS menu bar can show the next meeting and free time. | No | M W; menu bar M | — | Med | 13 §4.2; 02 #113 · [W-WhatsNew], [D-Menubar] |

## 11. History & recovery

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-137 | History list | Android Home: grouped by date; tap a card to copy; ⋮ → Copy, Retry, Report, Delete ("Delete transcript" dialog). Desktop Home: searchable; hover to copy or flag. iOS Home: by date, newest first. | Yes | M W i | Free | Med | 01 §7.2, #77; 02 #54; 13 S34 · [D-Retry], [D-Delete], [D-Nav] |
| WF-138 | Search, edit, re-insert in history | Android: no search, no in-app transcript editing, no re-insert action documented. | No | M W: search | — | Low (absence in docs) | 01 §7.2, #80 |
| WF-139 | History capacity (Android) | Scales with free space: 100,000 entries at ≥1 GB, 50,000 at 500 MB–1 GB, 25,000 below 500 MB. Oldest entries and audio are pruned at the limit, sooner when storage is low. | Yes (limit) | — | All | Med | 01 §12, log #28; 13 S34 · [D-Retry], [D-Delete] |
| WF-140 | History never syncs | Local to each device on every platform; on Android "never included in Google cloud backup or device-to-device transfer" (a new phone starts empty). Nuance: one extract says Android uploads history *metadata*, and transcript text/audio with consent when sharing is on; local deletion does not remove copies Wispr already holds. | Yes (limit) | M W i same | All | High | 01 §12, log #28; 02 #54, log #14 · [D-Sync], [D-Retry], [D-Privacy] |
| WF-141 | Retry / re-transcribe | Re-transcribes audio saved on the recording device; needs a connection; result replaces the entry and is **not auto-pasted**; dictionary replacements and casing are not reapplied; "Cannot retry while dictating." Android: only failed dictations, only while audio exists; errors "Retry failed. Audio file not found." / "This recording is too long to transcribe again". Desktop: 14-day window. | Yes (failed only) | M W i | Free | Med | 01 §11, #65; 02 #55 · [D-Retry] |
| WF-142 | Audio retention and playback | Desktop audio kept 14 days then cleared (text remains); playback in history since v1.6.399 (2026-08-05); iOS playback from History. Android keeps audio for retry; no playback or download documented. | Partial (stored, no playback) | M W i | Free | High (14 days); Low (Android playback absence) | 02 #56, log #14 · [D-Retry], [D-iOSPlay] |
| WF-143 | Clipboard fallback (Android) | When insertion fails or "can't be confirmed": text copied to clipboard (clip labelled "Wispr Flow"; it overwrites what was there, and no source says the old content is put back), saved to Home history (failed and empty transcriptions are saved too), "Text copied to clipboard" notification (tap opens the app), Paste action on the bubble that retries (second failure: "Failed to paste text. It is still on your clipboard."). A Copy button shows on the bubble for ~5 s when insertion fails or cannot be confirmed (addendum 14; report 05 has it after every successful dictation, which is superseded). Refused insertion into a sensitive field is marked sensitive (hidden from Android's copy preview; whether keyboards hide it is up to the keyboard — the platform flag is only "a rendering hint"). | Yes | Desktop: Scratchpad fallback | All | High (flag semantics read in AOSP source) | 01 §6, log #20, #62–63; 05 §7.3, log #14; 14 §3.6 · [D-Insert], [AOSP-Clip] |
| WF-144 | Recover after timeout | Desktop: "Recover text" button after the 20-minute auto-stop. | No (Android auto-submits at 4:59) | M W | Free | Med | 02 #14 · [D-Session20] |
| WF-145 | Undo / re-insert last result | None on Android. | No | M W (paste last, Undo AI edit) | — | Med | 01 §9, #66 · [D-Retry] |
| WF-146 | Delete one entry | ⋮ → Delete. Does not remove copies already on Wispr's servers. | Yes | M W i | All | Med | 13 S34 · [D-Delete] |
| WF-147 | Clear all history | No button on Android: sign-out is "the only documented way to clear everything at once" (or set Local data storage to Never). Reviewers ask for it. | No | Desktop/iOS: via storage policy | — | High | 13 S35, N5 · [D-Delete], [RevCSV] |
| WF-148 | Sign-out wipes local data | Dialog "Sign out and delete transcripts?"; deletes all local transcripts and tries to delete audio ("some audio files may remain"); also clears device dictionary, snippets, styles and local stats; signing in as another account wipes the previous account's history. | Yes (limit) | — | All | Med | 01 §12, §19 · [D-Switch], [D-Sync] |
| WF-149 | Report a transcript | From history ⋮ → Report. Reported dictations are always kept and may be used for training regardless of the sharing setting; no attachment. | Yes | M W i (flag) | All | Med | 01 §12, #85; 13 S52 · [D-Retry], [D-Support] |
| WF-150 | Export history | No export found on any platform; data copy only by support request (WF-209). | No | No | — | Low–Med (absence) | 13 N6; 02 §7 item 19 |

## 12. Languages & translation

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-151 | Language coverage | "100+ languages". **One language per dictation, not per word** (no code-switching except the Hinglish variant). Full punctuation and capitalisation for 33 languages. | Yes | all | Free | High | 02 §2.7 #67, log #16; 01 §8.6 · [D-Lang] |
| WF-152 | Auto-detect (all languages) | Mac / Windows / iOS have an Auto-detect entry that picks from all supported languages; it can identify **23** languages from speech. **Android has no Auto-detect entry** (three current articles; zero of 4,119 Android reviews mention it). Reports 03 and 05 read an Android Auto-detect on 2026-11-26; addendum 13 could not reproduce it and attributes it to a stale page. | No | M W i | Free | High | 13 §3.1, S21; 01 §8.6, log #22; 02 #67 · [D-Lang], [D-WrongLang], [D-Worse] |
| WF-153 | Android language selection | Settings → Languages → Add more → Done → Save. At least one required ("No languages selected. Tap Add more to get started."; Save disabled). With several selected, Flow still picks one per dictation among them. Saved per account on the device; account or device language preselected at onboarding. | Yes | — | Free | High | 13 §3.1; 01 §7.3, §12 · [D-Lang], [D-WrongLang] |
| WF-154 | Languages that cannot be auto-identified | Some languages must be selected explicitly (extracts and reviews name Urdu, Hebrew, Tamil, Bengali, Ukrainian; "Greek" not corroborated). | Yes (limit) | all | — | Med | 01 §8.6; 02 #67 · [D-Lang] |
| WF-155 | Variants and exclusive pairs | British English, Canadian English (desktop only; "English - Canadian" not listed on mobile), Swiss German, Simplified/Traditional Chinese, Cantonese, **Hinglish** (mixed Hindi-English, never auto-detected). Mutually exclusive: English / British English, Hindi / Hinglish, Traditional / Simplified Chinese, German / Swiss German. | Yes (minus Canadian English) | M W i | Free | Med | 01 §8.6; 02 #68; 13 S21 · [D-Lang] |
| WF-156 | Quick language switch | Desktop: language pill/globe on the Flow Bar and a tray Languages submenu ("one-click language switching", Mar 2026). **Android: none on the bubble**; a reviewer notes "Android lacks the quick language switch available on Windows". | No | M W | Free | High (Android absence) | 13 §3.1, S21; 02 #12, #113 · [D-Lang], [RevCSV] |
| WF-157 | Translate-on-dictate | No speak-in-one-language, output-in-another mode on any platform. Translation exists only as a Command Mode edit of selected text (desktop, paid) and live-transcript translation in Notetaker. TechCrunch's "translation in over 100 languages" at the Android launch is not supported by the docs. | No | No (workarounds M W) | — | High | 02 #69, log #16; 01 §8.6, log #49 · [D-Lang], [D-NtLang] |
| WF-158 | App UI languages | Flow Hub (desktop) UI added four languages on 2026-06-10 (date medium confidence). Android UI localisation not documented. | Unknown | M W | — | Low | 02 §4 · [W-WhatsNew] |

## 13. Context awareness

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-159 | Context Awareness (desktop) | On by default on Mac, Windows, Linux. Can include app information, on-screen text, conversation text and participants, coding variable and file names; on Mac the focused area's content; text before and after a highlight. Purpose: spell names and match style. Skipped: password fields (custom password inputs may be missed), banking/financial apps, Flow itself. Dedicated conversation context for Slack and Apple Messages; file names from Cursor / Windsurf / VS Code remembered across sessions. Wispr's article says the relevant context (nearby text, proper nouns, app metadata, dictionary entries, variable and file names) is sent to its servers with the dictation. Mac needs Accessibility permission; Windows needs none. | n/a (Android: WF-163) | M W L | Free | Med (docs extract + field guide) | 02 §2.6 #59, log #18; 05 §5.1 · [D-Context], [FG-ctx] |
| WF-160 | Screenshot / screen-OCR context | A separate screen-capture option, **off by default** per the field guide and several Dec 2026 reviews (full-display screenshot used to extract proper nouns). Other sources say current help text describes text-only context. The field guide says the option "drew scrutiny in late 2025"; the current docs describe it as separate and off by default. | No | M W (state disputed) | Free | Low–Med | 02 #60, §4, log #18, #25 · [D-Context], [FG-privacy] |
| WF-161 | App categories used for context | AI, Email, Work messaging, Personal messaging, Document, Other (report 05 says newer Styles docs also list these six; the Styles tab still exposes four). Dictation proceeds without app info if the app is not recognised. | Partial (style categories only: Personal / Work / Email / Other) | M W | — | Med | 02 #61; 05 §5.4 · [D-Context] |
| WF-162 | Turning it off (desktop) | Settings → Data and Privacy → "Context awareness". When off, Flow still reads text immediately around the cursor but uses it only on-device; name and dictionary words are still sent; app name and website domain may still drive formatting. | n/a (Android switch: WF-164) | M W | — | Med | 02 #62; 13 §3.8 · [D-Context], [W-Safe] |
| WF-163 | Context awareness (Android) | Two stages. (a) By 2026-03-15 (article date not re-confirmed): the accessibility permission lets Flow read text visible near the active field when dictation starts, to spell names ("limited screen context"). (b) ≈late Nov 2026 "Context-Aware Dictation": "Flow on Android now reads the surrounding text in your input field before transcribing" (continue sentences, match tone, avoid repeats). Never reads existing text from password, number, phone-number or URL fields; nothing in restricted banking apps. Absent at launch. **Date conflict:** report 05 reads the "surrounding text" entry on a "What's new, March 2026" page (2026-03-31); reports 01 and 13 place it beside Canto-2 (≈2026-11-24); unresolved. Whether on-screen text outside the focused field is uploaded on Android is not confirmed. | Yes | iOS: reads only the focused text field (one review); excludes password, OTP and card fields | All | Med (feature); Low (dates, scope) | 13 §3.8, S24; 01 §8.5, log #30; 05 §3.2, §5.2–5.3 · [W-WhatsNew], [D-A11yPerm] |
| WF-164 | Context-awareness off-switch (Android) | None documented as of 2026-12-23; a reviewer on 2026-09-23 says "context-awareness controls are missing". The only documented control is disabling the accessibility service, which also stops insertion. One third-party blog says an Android toggle is "rolling out" (unconfirmed). | Assume present (evidence says no: none is documented and a reviewer found none on 2026-09-23) | M W: toggle | — | Med (absence) | 13 §3.8, S24, N10; 01 §8.5 · [D-Context], [RevCSV] |
| WF-165 | What the Android accessibility service reads | Per Wispr: "on-screen text, text-field layout, app/website names and URLs, limited text-box contents, and input-field types"; it "does not ask to control gestures on your behalf or to filter your key presses". Play listing: does "NOT use the Accessibility Service to collect, store, or share any personal data from other apps when dictation is not active". | Yes | — | All | Med (vendor statement; quote confirmed in third-party copies) | 01 §4.2, log #48 · [D-PlayPerm], [Play] |
| WF-166 | Org-wide context control | Enterprise admins can disable Context Awareness for everyone. | n/a (web admin setting; reaches Android through the account) | Web admin | Growth / Enterprise | Med | 02 #62, #94 · [D-Context] |
| WF-167 | Per-dictation record of what context was sent | None found on any platform. | No | No | — | Low (absence) | 02 §7 item 21 |

## 14. Audio input, sounds & haptics

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-168 | Microphone selection | Desktop picker (Settings → General → Microphone, or right-click the bar): Auto-detect, built-in, externals, live level meter; AirPods flagged with a warning; virtual/routing devices (Krisp, NVIDIA Broadcast, BlackHole, VDI) selectable since v1.6.580 (2026-08-21). iOS: only a "Use Built-In Mic" toggle. **Android: no picker**; "change system routing or disconnect the unwanted device". | No | M W full; i toggle | Free | High | 02 §2.7 #71, log #37; 01 §10, #87 · [D-MicChoose], [FG-audio] |
| WF-169 | Bluetooth / wired / USB mics (Android) | Work through system routing; Bluetooth is "less reliable"; earbuds "compress audio and can miss the start of what you say" (see WF-170). Two reviewers say Flow used only the built-in microphone; one says it breaks phone calls. | Yes (with caveats) | — | All | Med | 01 §10, #88; 12 §5.17 · [D-MicChoose], [D-Mic] |
| WF-170 | Start-of-speech capture (pre-roll) | No pre-roll buffer and no start-delay setting documented. "Missing first words in transcriptions" is a listed known issue, blamed on Bluetooth microphone wake-up; the advice is to pause, or start with a filler word. About 14 Android reviews report dropped first words. | No (known fault) | No (same known issue) | — | Med | 13 N16; 03 §2.11; 04 §2.3; 12 §4 rank 4 · [D-MissingFirst], [RevCSV] |
| WF-171 | Mic route change mid-dictation (Android) | Wispr's articles disagree: one says an input change "keeps recording from Android's chosen input without restarting" and only a vanished active mic stops recording and "offers Insert"; another says connecting or removing a device stops recording. | Yes (behaviour unresolved) | — | All | Low (conflict) | 13 S32, §6, §9 item 12; 01 §10 · [D-MicChoose], [D-Mic] |
| WF-172 | Silence / dead-mic warnings | Desktop: flat waveform and "No audio received" after 5 s of silence; "Microphone is not working" after 15 s (field guide); since 2026-10-09 an immediate warning when the mic registers no sound. Android: Home card "We can't hear you" for a missing mic permission only. | Partial (missing-permission card only) | M W | Free | Low–Med | 02 #72; 13 §4.2; 01 §7.2 · [FG-audio], [W-WhatsNew] |
| WF-173 | Start / stop sounds | Desktop: "Dictation and notification sounds" toggle (Settings → System → Sound), on by default (start, stop, paste, alert). iOS: "Interaction sounds" toggle, on by default; keyboard start/stop sounds added 2026-11-27. **Android: "always play on Android — there's no toggle"**; they "follow the system sonification volume" (lowering that stream is the only way to quiet them). | Partial (sounds yes, control no) | M W i: toggle | Free | High | 13 §3.4, S30, N26; 02 #73, log #37; 01 §10 · [D-Mic], [D-FirstOld] |
| WF-174 | Mute other audio while dictating | "Mute music/all audio while dictating": off by default on Mac, on by default on Windows. iOS does not pause background audio. Android: no such toggle. | No | M W | Free | Med (desktop); Low (Android, field guide) | 02 #74; 01 §10 · [D-Mute], [D-iOSBg], [FG-audio] |
| WF-175 | Haptics | Android: one heavy vibration at the ~4-minute session warning; vibration confirming snooze. iOS: haptic when the streak drawer opens. No haptic setting on any platform. | Partial (events only, no control) | i | Free | Med | 01 #90; 02 #75; 13 S31 · [D-Session], [D-Snooze] |
| WF-176 | Hearing-aid microphone | Field guide only: on Android 16 Flow "supports switching to your hearing aid's microphone during dictation". No official text found; the Android 16 platform feature in the press is for voice calls. Treat as not established. | Unknown | — | — | Low (unverified) | 01 §10, log #46 · [FG-audio] |
| WF-177 | Input level meter / gain control | Desktop mic picker shows a live level meter. Android bubble shows a waveform only; no gain or noise-suppression setting on any platform. | Partial (waveform) | M W | — | Low–Med | 02 #71; 01 §5.3 · [FG-audio] |

## 15. Insights & stats

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-178 | Insights page | Desktop only ("not on iOS or Android", though mobile dictation feeds the totals): WPM gauge with percentile against typists (~52 WPM baseline), "Corrections by Flow", lifetime words with month-over-month badge, usage by category (personal messages, work messages, emails, AI prompts, documents, other), streak heatmap with current and longest streak. Redesigned 2026-12-15 as one page ("Your Flow") adding meeting time captured by Notetaker. | No | M W | Free | High | 02 §2.8 #77, #81, log #36; 13 S51 · [D-Usage], [FG-insights] |
| WF-179 | Android Home stats | Local word count, streak, WPM and apps used on Home; reset on sign-out. | Yes (minimal) | i: similar | Free | Med | 01 §7.2, #76; 13 S51 · [D-Usage] |
| WF-180 | Share cards | One-click sharing of speed, streak or Voice Profile; meeting topics and people never included; nine card types (field guide). | No | M W | Free | Med | 02 #78 · [W-WhatsNew], [FG-insights] |
| WF-181 | Voice Profile | Personalised summary (persona, peak time, catch phrase, most-used word) built from locally stored transcripts; hidden under auto-delete or never-store. | No | M W | Free | Low–Med | 02 #79 · [FG-insights] |
| WF-182 | Team leaderboard | Ranking by total words, WPM, streak, desktop words, mobile words; refreshed hourly; admins can hide it; extended to Pro teams Nov 2026. | No | M W | Pro teams and above | Med | 02 #80 · [W-WhatsNew], [FG-insights] |
| WF-183 | In-keyboard nudges (iOS) | Cards for word-limit warnings, first-week streak (5 days in 7), milestones, Action Button setup. | No (Android uses Home cards and notifications) | i | Free | Med | 02 #82 · [D-iOSNotif] |

## 16. Coding / IDE features

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-184 | Variable recognition | Reads code symbols from the IDE so "clear pasteboard" becomes `clearPasteboard`. Works in Cursor, Windsurf and standard VS Code (not Insiders). Off by default; Settings → Vibe coding. | No | M W | Free | Med | 02 §2.6 #63 · [D-IDE], [FG-coding] |
| WF-185 | File tagging | Say a filename ("index dot ts") or "tag/at" + name; Flow attaches the file in Cursor and Windsurf AI chat panels only; multiple files per dictation; not in terminals or VS Code/Copilot. Launched 2025-07-30. | No | M W | Free | Med | 02 #64 · [D-IDE], [W-FileTag] |
| WF-186 | Terminal and CLI handling | Direct paste in common terminals; long dictations into Claude Code and Codex CLIs are pasted in plain-text parts on Mac; WSL / SSH / tmux need Paste last transcript. | No | M W L | Free | Med | 02 #65 · [D-IDE], [D-WSL] |
| WF-187 | Prompt Engineer transform; "AI prompts" category | Built-in transform that rewrites selected text into a structured prompt (WF-102); "AI" is a recognised app category for context and Insights. | No | M W | Paid (transform) | Med | 02 #29, #61, #77 · [D-Transforms] |

## 17. Accounts, sync & teams

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-188 | Account requirement and sign-in | Account mandatory on every platform. Google, Apple, Microsoft, SSO or email on the login screen; "Continue with SSO" required when the organisation enforces it. No CAPTCHA on Android (field guide). | Yes (mandatory) | all | All | High | 01 §4.1, #6; 13 S7 · [D-Install], [D-ProFAQ] |
| WF-189 | Browser sign-in hand-off | Sign-in opens a secure in-app browser tab (since 2.2.4) and, per Wispr, returns to the app reliably since 2.3.2. 24 Android reviews (to 2026-10-11) describe a hand-off loop. | Yes | M W: browser hand-off too | All | Med | 13 §4.2, §5.3, N15; 12 §4 rank 3 · [RelSh], [RevCSV] |
| WF-190 | Change e-mail or sign-in method | Support request only. | No (support only) | No (support only) | All | Low–Med | 13 §5.3, N14 · [D-EmailChange] |
| WF-191 | Sync model | Follows the account: dictionary, snippets, styles, "Improve the model for everyone", dictation cloud-storage setting, plan (report 02 adds language preferences; report 01 says Android languages are per account *on the device*). Per device: shortcuts, microphone, sounds, pins, stars, cleanup level, custom transform slots, bubble size/opacity/shrink, history and audio. | Yes | all | All | Med | 01 §12; 02 #117 · [D-Sync], [D-Switch] |
| WF-192 | Switching accounts (Android) | Signing in as a different account wipes the previous account's local history; bubble preferences are stored per account on the device. | Yes | — | All | Med | 01 §12; 13 §3.3 · [D-Switch] |
| WF-193 | Delete account | No in-app button on Android; support request ("Dashboard drawer → Report an issue"). Signing out or deleting the account does not cancel a Play subscription. | No (support only) | Unknown | All | Med | 01 §9, #95; 13 S39, §3.12 · [D-Account], [D-DataReq] |
| WF-194 | Team workspace | Invite teammates, centralised billing, user management; each invited teammate gets 14 days of Pro. Teams tier folded into Pro on 2025-11-07. Join / leave a team supported. | Partial (membership honoured; no admin UI) | all; admin on Web | Pro | Med | 02 §2.10 #91, §3.5; 13 N13 · [D-PlanTable], [W-TeamsPro] |
| WF-195 | SSO | SAML 2.0 (Okta, Microsoft Entra ID, Google Workspace, OneLogin); "Enforce SSO" blocks other sign-in methods; multiple e-mail domains. | Yes (sign-in) | all | Growth and above | Med | 02 #92; 13 N11 · [D-PlanTable], [FG-teams] |
| WF-196 | Enterprise IT | SCIM provisioning, exportable audit logs (API/SIEM "in progress"), MDM deployment (Jamf, Kandji, Intune, Group Policy; update-cadence policy), domain capture via DNS TXT, IP allowlist (≤64 CIDR ranges, field guide), cost centres, free IT Admin seats. **No MDM deployment on Android.** | No (no MDM on Android) | M W; Web admin | Enterprise | Med | 02 #93; 01 §3 · [W-EntPriv], [FG-teams] |
| WF-197 | Admin data controls | Org-wide Context Awareness on/off, enforce zero data retention, local storage policy (normal / 24 h / never), disable Scratchpad, Notetaker on/off. On Android, organisation- or HIPAA-locked settings appear as locked (read-only); an Enterprise sales card shows only to Growth organisations. | Partial (locks shown) | all; Web admin | Growth / Enterprise | Med | 02 #94; 13 S40, N12 · [D-HIPAA], [D-NoScratch] |
| WF-198 | Team insights (admin) | Dashboard: time saved (vs 40 WPM typing), money saved (salary slider $20–$300/h, default $100), AI prompt quality, per-member table, CSV export capped at 100,000 rows; advanced dashboards need Enterprise. | No | Web | Enterprise (preview on Pro) | Low–Med (field guide) | 02 #95 · [FG-teams], [W-Pricing] |
| WF-199 | Android work profile | Must be installed in the **personal** profile; the accessibility service cannot be enabled from a work-profile install (platform rule: "Only the profile parent can install accessibility services"); a personal-profile service still works in work apps. | Partial (personal-profile install only) | — | All | High (AOSP source read directly) | 01 §3, log #18 · [D-Work], [AOSP-AMS] |
| WF-200 | E-mail / marketing preferences | Help article exists for e-mail preferences and marketing opt-out (web). | Partial (web) | all | All | Low (title only) | 13 §5.3, N8 |

## 18. Privacy & data controls

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-201 | Model-training control | "Improve the model for everyone" (formerly "Privacy Mode"). **On by default for Free and Pro**, opt-out offered in onboarding; locked off for Enterprise (reviews say Growth too). Off withholds audio, transcripts and edits from training, but metadata (word count, duration, app, URL, timestamp, mic, language, edit stats) is still uploaded. Android: Settings → DATA & PRIVACY; present since v1.0.0. One review reads the 2026-08-19 privacy policy as describing training as opt-in, and report 05 treats the consumer default as unverified; report 02's second pass (independent reviews, a tester finding it on in a free account) is the better-supported reading. Usage statistics are collected "regardless of your data controls"; dictionary and snippets are always stored server-side. | Yes | all | All | High (control); Med (default on) | 02 §2.10 #96, log #17; 05 §10.1–10.2, log #28; 13 S36; 01 §7.3 · [W-Data], [D-Privacy], [RevCSV] |
| WF-202 | Dictation cloud-storage switch | Separate switch introduced as "Cloud Sync" on 2026-06-17 (on by default, opt-out); off means audio is discarded after processing ("your audio is deleted as soon as it's transcribed, unless you've turned on Dictation cloud storage"). Android: reviewers saw the switch on 2026-06-26 and 09-23; December docs say "On Android, there is no dictation cloud storage switch" and that retention follows the training setting. | Assume present (sources conflict) | M W i | All | Med (desktop); Low (Android state) | 13 §3.3, S38, N9; 02 #97 · [D-Privacy], [W-WhatsNew], [RevCSV] |
| WF-203 | Local data storage policy | Store locally (default) / auto-delete every 24 hours / never store; takes effect immediately with no confirmation; "Never store" wipes existing history; the stricter of user and organisation policy applies. iOS: "Automatically delete transcripts" toggle. Android: described by two December articles ("where available"), but a reviewer on 2026-09-23 found no such option — it appeared in Q4 2026 or is account-gated. Reports 03/04/05 ("no local-history options") are stale. | Assume present (December docs yes; users did not have it by 2026-09-23) | M W i | Free; org-enforceable | Med | 13 §3.3, S37; 01 §7.3, log #29; 02 #57 · [D-Switch], [D-Retry], [D-Privacy] |
| WF-204 | Zero data retention | Org-level "Enforce zero data retention": "none of your dictation data is stored or used for model training by Wispr or any third party"; audio "processed for transcription and immediately discarded"; subprocessors bound to zero retention. | n/a (set by the organisation; reaches Android through the account) | all | Growth / Enterprise | Med | 02 #98; 05 §10.1 · [D-PrivOld], [D-PrivMode] |
| WF-205 | HIPAA | Signed BAA on Growth and Enterprise makes dictation and Notetaker "HIPAA-ready"; none on Free / Pro / Student. Accepting the BAA turns MCP connectors off (admin can re-enable). Android shows the locks but cannot sign a BAA. | Partial (locks shown; agreement signed elsewhere) | all | Growth and above | Med | 02 #99; 13 S40 · [D-HIPAA], [W-Pricing] |
| WF-206 | Certifications | SOC 2 Type I completed April 2026 (A-LIGN). Wispr's pages say a new SOC 2 Type II report was issued 2026-08-31 (period 2026-04-23 → 07-23). Wispr says it "proactively invalidated" its earlier SOC 2 Type II and ISO 27001 certificates in March 2026 because of concerns at its original auditor, not findings about its own controls. ISO 27001 status is worded differently on different pages. All self-reported; no report was seen. | n/a (company-wide) | — | — | Med (as Wispr's own account) | 02 #100, log #24; 05 §10.3, log #25–26 · [W-EntPriv], [FG-privacy] |
| WF-207 | Data location and encryption | All customer data processed and stored in the United States (AWS us-east-1); EU/UK transfers under SCCs; no EU region, no on-prem, no customer-managed keys, no end-to-end encryption. TLS 1.2+ in transit, AES-256 at rest; no voiceprints. Android 2.3.0: sign-in session encrypted on device; audio uploaded "only when privacy settings allow it". | Yes | all | — | Med | 02 #101, log #2; 05 §10.1; 01 §12; 13 §4.1 · [FG-privacy], [W-Security], [D-Android230] |
| WF-208 | Subprocessors and telemetry | Trust Center (visible part): AWS, Baseten, Vercel, OpenAI, Supabase, plus Meta (Muse) and Crustdata added late Dec 2026, then "View more" (third-party counts of 24–34 unverified). Third-party AI providers are said not to train on customer data. No published list of analytics SDKs was found for the Android app; store listings show the `AD_ID` and install-referrer permissions. | Unknown (Android SDKs not inventoried) | M W | — | Med (Trust Center extract); Low (Android) | 05 §4.4, §8.1, log #27 · [TrustCenter] |
| WF-209 | Data copy / deletion requests | By support request only; no in-app export or account deletion on Android. | No (support only) | all (support) | All | Med | 13 S39, N6 · [D-DataReq] |
| WF-210 | Sensitive-content safeguards (Android) | Bubble hidden in password-type fields and banking apps (WF-046, WF-047); context never read from password / number / phone / URL fields; refused insertions go to a clipboard entry flagged sensitive. | Yes | — | All | Med | 01 §5.1, §6, §8.5 · [D-Limits], [D-Insert] |
| WF-211 | Play Data safety declaration | As cached: may share "Personal info, Financial info and 5 others"; may collect "Personal info, Audio and 5 others"; encrypted in transit; deletion can be requested. Counts differ between regional caches; this is a self-declaration in Google's categories, not evidence of a specific practice. | Yes | — | — | Low–Med | 13 §4.4; 01 §12, log #44 · [Play] |
| WF-212 | Google Play accessibility review prompts | Play periodically asks users to review apps with accessibility access; Wispr says it cannot turn these off. | Yes (limit) | — | — | Med | 01 §4.2 · [D-PlayPerm] |

## 19. Integrations & API

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-213 | Voice Interface API | Wispr publishes documentation for a speech API. **Not generally available:** the docs say "not currently offering the API service", with selected partners only (page may be out of date; newer third-party pages describe approval-based access). Just Talk does not use it. | No | — | Partners only | Med | 02 §2.10 #102, log #20; 05 §4.4, log #34 · [W-API] |
| WF-214 | MCP connector | Read-only MCP server exposing meetings, summaries, briefs, Scratchpad notes and connected calendar to Claude, ChatGPT and other MCP clients. Not dictation history. Needs Notetaker and cloud sync. Added to Pro ≈2026-12-01. | No | Server-side (M W i data) | Pro (per pricing tracker) | Med | 02 #103, log #20 · [D-MCP], [PricingSaaS] |
| WF-215 | App connectors | Notetaker briefs pull from Gmail, Slack, calendar and (per one review) Notion; Perplexity hand-off in Command Mode; Otter / Granola transcript import. | No | M W i | Pro / Growth Full | Low–Med | 02 #26, #106, §3.1 · [W-NtPost] |
| WF-216 | Hardware plugins | Logitech Logi Options+ plugin (official, 2026-12-15). See WF-013. | No | M | Free | High | 02 #15 · [Logi] |
| WF-217 | Android automation surface | No public intents, Tasker/automation plugin, share-sheet target, widget or Quick Settings tile documented. | No | iOS: Siri Shortcuts | — | Med (absence) | 01 §9; 13 S54 |

## 20. Pricing, plans & limits

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-218 | Plans (US web list, Dec 2026) | **Free** (formerly Flow Basic): limited weekly dictation, Dictionary, Snippets, Styles, History, Notetaker with 30-day history. **Pro** $15/user/month or $144/user/year ($12/mo): unlimited dictation, unlimited Notetaker history, Command Mode, Transforms, early features, priority support, team invites, MCP/app connectors. **Growth** Limited seat $23/mo or $216/yr; Full seat $33/mo or $312/yr (unlimited Notetaker history): SAML SSO, multiple domains, admin and HIPAA controls. Whether the Limited seat includes Notetaker is disputed (help centre: dictation only; pricing page per trackers: 30-day Notetaker). **Enterprise** custom. Prices fixed per currency in 24 currencies. | Yes (Free and Pro apply) | all | — | High (prices); Low (Limited-seat scope) | 02 §3.1, log #3–4; 01 §13.1, log #13 · [D-PlanTable], [W-Pricing], [AppStore] |
| WF-219 | What Pro buys on Android | Only removal of the word cap: every Android feature is in Free, and the Pro-gated features (Command Mode, Transforms, Notetaker history, bulk import) are not on Android. | Yes | — | Pro | Med (inference from tier tables) | 01 §13.1 |
| WF-220 | Free weekly word cap (Android) | Defaults: warning band from **800** ("Flow will slow down once you reach your limit."), soft limit **1,000** (dictation **slowed**; a notice replaces one bubble press per week; drawer shows "Upgrade now"), hard cap **1,500** ("No words remaining" / "Upgrade to continue using Flow."; every press blocked; card cannot be dismissed; a dictation in progress is never interrupted). "Your limits can differ from these defaults." A still-live older page says 2,500 / 3,000. Introduced ≈2026-09-17–21 (v2.5.2), with no announcement found, after launch-era "free, unlimited dictation for ALL users" for a limited time. | Yes (limit) | Desktop and iOS differ | Free | High (1,000/week matches reviews); Med (800 / 1,500) | 13 §3.14, S41; 01 §13.2, log #9 · [D-Plans], [D-FreeLimit], [RevCSV], [PricingSaaS] |
| WF-221 | Mobile pooling | iOS and Android "share one mobile weekly total". This does not square with separate iOS rows (550 / 750 current doc; 1,000 / 1,500 in Q2 2026) in the same doc; unresolved. Desktop counter is separate. | Yes (limit; pooled with iOS) | i | Free | Low–Med (conflict) | 02 §3.2, log #6; 01 §13.2 · [D-FreeLimit], [UsagePricing] |
| WF-222 | Free weekly word cap (desktop) | Soft 2,000 (slower after), hard 5,000 words/week. One-time bonus: the first time a qualifying new desktop user hits 2,000, the cap rises by 8,000 to 10,000 for that week (field guide). | n/a (Android cap: WF-220) | M W | Free | High (2,000 / 5,000); Low (bonus) | 02 §3.2, log #5 · [D-FreeLimit], [FG-plans] |
| WF-223 | Weekly reset | Fixed window for everyone: "Sunday at 23:45 UTC", new week from 23:46; display may lag ~15 min; no rollover. The "Sunday 12 a.m. PT" text is a desktop display label that does not govern (addendum 13). Android article: "Sunday or Monday locally". | Yes (limit) | all | Free | Med | 13 §3.14, S42; 02 §3.2 · [D-FreeLimit], [D-LimitReset] |
| WF-224 | Usage display (Android) | Bar beneath the drawer profile card measured against the soft limit; messages give a stage, not a count; pricing page says only "Limited weekly use". One reviewer saw "168 words remaining". No reset time shown. | Partial (bar and stage; assume a number can appear) | Desktop shows numbers | Free | Med | 13 S43, N24; 01 §13.2 · [D-Plans], [D-PlanPage], [RevCSV] |
| WF-225 | Limits can change without notice | Docs: allowances "vary by platform and account" and can change without an app update. | Yes (limit) | all | Free | Med | 02 §3.2; 01 §13.2 · [D-FreeLimit] |
| WF-226 | Purchase path (Android) | Drawer → profile / Account → Manage plan → Plans → Explore plan → choose plan → **Google Play checkout** (in-app billing live since ≈v2.5.2, mid-Sep 2026; Play lists items at $15.00–$143.99). Web subscriptions are also honoured; recognition can lag "several minutes" ("press the Flow bubble to request a plan check"). Report 05's "no Google Play billing" is stale. | Yes | iOS: App Store IAP; desktop: web | Pro | High | 13 §3.12, S44; 01 §13.3, log #14 · [D-Plans], [D-Fake], [IndieTower], [RevCSV] |
| WF-227 | In-app plan management (Android) | "Cancel plan" (opens Play), "Resubscribe on Google Play", "Restore Purchases" at the foot of the paywall, "Manage your Google Play subscription". Web-billed plans: read-only "Go to the desktop app to manage plan". | Yes | i: Restore Purchases | Pro | Med | 13 S45, N2 · [D-Plans], [D-Restore] |
| WF-228 | Billing portal and invoices | Web portal for billing, invoices and cancelling web-billed plans (from the article title; text not seen). | No (web only) | Web | Pro and above | Low (title only) | 13 §5.3, N3 · [D-Billing] |
| WF-229 | Trials | Docs: no default trial on Android sign-up; desktop auto-trial (14 days) reportedly removed for most new solo signups since Aug 2026 (other guides still say 14 days). Reviewers describe an Android "PRO TRIAL" / "14-day trial" / "2-week trial" (May–Oct 2026). Referred users 30 days; verified students ~90 days; team invites 14 days. | Assume present (docs say no; reviewers describe one) | M W i | — | Low–Med (conflict) | 13 S46; 02 §3.3, log #35; 01 §13.3 · [D-Trial], [RevCSV] |
| WF-230 | Refer a friend | Friend gets a 30-day Pro trial; referrer earns a free month once the friend dictates 2,000 words or upgrades (field guide); credit not earned by Google Play subscribers. Android v2.9.0+ (2026-12-10/15): Copy / Share Invite, invite list, "Remind them" (up to two reminders, a day apart). The referral help article still says Android has no referral controls (stale). | Assume present (2.9.0 entry says yes; help article says no) | M W i | All | Med | 13 S47, N25; 01 §13.3, #86; 02 §3.3 · [W-WhatsNew], [D-Refer] |
| WF-231 | Discounts | Students 50% off Pro ($7.50/mo or $6/mo annual; App Store $7.49/mo or $72/yr); educators 40%; non-profit, accessibility, military, senior categories; one promo code at a time; not applicable to App Store subscriptions. On Android: by support request, may require web checkout instead of Play billing. A "40% accessibility discount" on the Play listing was not confirmed. | Partial (support only) | M W i | — | Med | 02 §3.3; 13 S48, N4; 01 §13.3 · [W-Pricing], [D-Discount] |
| WF-232 | App Store prices (iOS) | Pro $15.00/month, $143.99/year, weekly plan $4.49 (App Store only); student $7.49/month, $72.00/year. Google Play checkout price not seen; reviewers quote $15/month, $144/year, £12/month. | n/a (Play checkout price not seen) | i | Pro | Med | 02 §3.3, log #34; 13 §3.12 · [AppStore], [RevCSV] |
| WF-233 | What is paywalled | Unlimited words; Command Mode; Transforms and custom prompts; bulk import; the Experimental settings page; two Polish rules; unlimited Notetaker history; MCP/app connectors; team workspace. Not gated: accuracy (same engine), Dictionary, Snippets, History, Styles. | Yes (limit; on Android only the word cap is sold) | M W i | Pro | Med | 02 §3.4 · [D-PlanTable], [FG-plans] |
| WF-234 | Session caps apply to every plan | 20 min desktop, 5 min mobile regardless of plan (mobile paid tiers not stated explicitly). | Yes (limit) | all | All | Med | 02 §3.2, log #7 · [D-Session20] |

## 21. Platform support & requirements

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-235 | Platforms and launch dates | Mac 2024-09-30; Windows 2025-03-12; iOS 2025-06-03; Android 2026-02-23 ("early access"; Play listing created 02-13, 0.9.x builds reviewed from 02-19); Linux 2026-12-16 (Ubuntu 22.04+, Fedora, Debian, Mint 22, Arch; x86_64). Web: admin portal and account pages only (no browser dictation app found). | Yes | M W i L | — | High | 02 §4, log #21, #31–32; 01 §1; 12 §2.3 · [TC-Android], [W-Linux] |
| WF-236 | Android form factor | Kotlin app: overlay bubble (ordinary app overlay, hence the overlay permission) + Accessibility Service; minSdk 33, targetSdk 36; "On Android, Flow does not use a keyboard." Package `com.wispr.flowapp`; latest 2.9.1 (build 190, 50.06 MB, mirrored 2026-12-16); 1M+ installs; Google "Best of Play 2026" innovation category. | Yes | iOS = keyboard; desktop = hotkey + bar | — | High | 13 §1, S1; 01 §1, log #2, #32; 05 §8.1, log #13, #16 · [W-Android], [APKM], [Play] |
| WF-237 | Android requirements | Android 13+ (API 33), "no maximum version", Android 16 compatible; 6 GB RAM recommended; ~500 MB free plus recordings; **accelerometer required to install**; internet required; Play availability "not guaranteed" by version alone. | Yes (limit) | — | — | Med | 01 §3, log #17; 13 S2 · [D-SysReq], [D-Devices] |
| WF-238 | Tablets and foldables | "May work but are not officially optimized"; reviewers run it on tablets with poor results. | Partial (unsupported) | iPad: native app | — | High | 13 §3.13, S3; 01 §3 · [D-Devices], [RevCSV] |
| WF-239 | Chromebook, Android Go, VMs, remote desktop | Not supported. | No | VMs / remote desktop unsupported on desktop too | — | Med | 13 S4; 01 §3; 02 #116 · [D-Devices], [D-SysReq] |
| WF-240 | Desktop and iOS requirements | macOS 12+ (Apple Silicon or Intel), 8 GB RAM, ~500 MB. Windows 10/11 **x64 only** (ARM unsupported), 8 GB RAM, ~200 MB; Notetaker on Windows needs 16 GB RAM and 2 GB storage. iPhone iOS 18.3+ or the native iPad app. Linux x86_64 only. Windows client is Electron. | n/a (Android: WF-237) | M W i L | — | Med | 02 §2.13 #116, §5 item 13, log #39 · [D-Devices] |
| WF-241 | iOS form factor | Third-party keyboard needing Full Access, microphone permission and a signed-in account. Real QWERTY with autocorrect, auto-capitalisation, hold-to-accelerate delete; iPhone text-replacement shortcuts expand since ≈2026-12-19; no swipe typing found. Some corporate Outlook setups block third-party keyboards. | n/a (Android: WF-236) | i | Free | Med | 02 §2.9 #83, #88–89 · [D-iOSKb], [FG-ios] |
| WF-242 | Desktop shell | Mac: menu bar only (no Dock icon, not in Cmd+Tab), launches at login; Windows: system tray; tray menu has a Languages submenu. Pending updates held until the user is idle (2026-10-02). | n/a (Android: WF-257) | M W | — | Low–Med | 02 #113; 13 §4.2 · [FG], [W-WhatsNew] |
| WF-243 | Start on boot (Android) | Starts on boot when accessibility is granted (`RECEIVE_BOOT_COMPLETED` seen on mirrors). | Yes | Desktop: launch at login | — | Low–Med | 01 §15, #14; 13 §4.4 · [FG-android], [Aptoide] |

## 22. Onboarding & permissions

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-244 | Android onboarding sequence | Install from Play → sign in (mandatory) → languages (≥1) → practice tutorial → Display over other apps → Accessibility → battery exemption → notifications → privacy choice → style setup. Docs give two slightly different orders. | Yes | — | All | Med | 01 §4.1 · [D-Install], [D-SetupGuide], [D-First] |
| WF-245 | Practice tutorial | Tap the tutorial text box, tap the bubble (triggers the mic prompt), speak, tap to stop; second exercise teaches press-and-hold; optional e-mail and note exercises can be skipped. One reviewer: "Intro tutorial is unskippable". | Yes | Desktop/iOS have their own | All | Med | 01 §4.1; 13 S8 · [D-SetupGuide], [RevCSV] |
| WF-246 | Microphone permission | `RECORD_AUDIO`, requested on first bubble tap. Missing: bubble visible but cannot dictate; Home card "We can't hear you" → "Allow Microphone". | Yes | M W i: mic required | All | Med | 01 §4.2, #8 · [D-Devices], [D-Trouble] |
| WF-247 | Display over other apps | `SYSTEM_ALERT_WINDOW`; mandatory, cannot be skipped. Can vanish silently if revoked while running; Home card "Enable Flow bubble on screen". | Yes (mandatory) | — | All | Med | 01 §4.2, #9 · [D-Setup], [D-Trouble] |
| WF-248 | Accessibility Service | Used to detect a focused text field, insert text and detect whether the keyboard is open. **Mandatory:** "required to finish onboarding and has no Skip option"; a consent screen ("Agree" / "Not now") precedes Android settings; "Not now" returns to the same screen. Report 08's relay that it can be skipped is superseded. | Yes (mandatory, no accessibility-free mode) | Mac: Accessibility permission required; Windows: none | All | High | 13 §3.6, S9; 01 §4 · [D-Setup], [RevCSV], [Play] |
| WF-249 | Accessibility shortcut toggle | Android's separate "Wispr Flow shortcut" toggle must stay off; setup advances only with "Use Wispr Flow" on and the shortcut off (older flow: error "Oops, something isn't right."). | Yes (limit) | — | All | Med | 01 §4.2; 13 S9 · [D-SetupGuide], [D-Setup] |
| WF-250 | Battery-optimisation exemption | `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`; the step "always offers Skip". Missing: Home card "Keep Wispr Flow running". | Yes (optional) | — | All | Med | 01 §4, #11; 13 S10 · [D-Setup], [D-Install] |
| WF-251 | OEM keep-alive steps | Per-OEM guidance for autostart, "never sleeping", lock in recents: Samsung, Xiaomi/Redmi/POCO, vivo (three steps), OPPO, OnePlus, Huawei/Honor, Realme, Motorola, Tecno/Infinix/itel. Clearing Flow from Recents on Xiaomi/Redmi/POCO or OnePlus fully stops it. | Yes | — | All | Med | 01 §4.2, §15 · [D-Trouble], [D-Vivo] |
| WF-252 | Notification permission | `POST_NOTIFICATIONS`; skippable; falls back to on-screen messages. | Yes (optional) | — | All | Med | 01 §4.2, #12 · [D-SetupGuide] |
| WF-253 | Privacy choice at setup | "Improve the model for everyone" (pre-selected) or "Don't share data". | Yes | all (opt-out in onboarding) | All | Med | 01 §4.1, #13 · [D-Install] |
| WF-254 | Service recovery after kill / revoke | "Flow Bubble recovery" (Jul–Aug 2026): the bubble recovers on its own or a notification asks for a nudge; "Restart Flow" can take about a minute. After a **force stop** nothing restarts until the user reopens Flow or reboots, and stock Android also removes the accessibility grant. Wispr's docs say some phone makers' software can switch accessibility off without notice; permissions may need re-verifying after updates. | Yes | — | All | High (platform behaviour read in AOSP) | 01 §15, log #19 · [D-Reverify], [W-WhatsNew], [AOSP-AMS] |
| WF-255 | Permissions on other platforms | Mac: Microphone and Accessibility required; Screen Recording optional (Notetaker, screenshot context). Windows: microphone only. iOS: keyboard Full Access and microphone. | n/a (Android: WF-246 to WF-252) | M W i | — | Low–Med | 02 #115 · [FG], [D-iOSKb] |
| WF-256 | Android manifest permissions (as shown by mirrors) | `RECORD_AUDIO`, `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE` (+ `_MICROPHONE`, `_SPECIAL_USE`), `RECEIVE_BOOT_COMPLETED`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `WAKE_LOCK`, `VIBRATE`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`, `INTERNET`, `AD_ID`, `com.android.vending.BILLING` (2.5.2+), install-referrer binding. No manifest was read; counts differ by listing. | Yes | — | — | Low–Med | 13 §4.4 · [Aptoide], [APKM] |

## 23. App shell, notifications & support

| ID | Feature | Exact behaviour and limits | Android today | Other platforms | Plan tier | Confidence | Source |
|---|---|---|---|---|---|---|---|
| WF-257 | Android app structure | Bottom bar: Home, Dictionary, Snippets, Style (one article lists only the first three). Side drawer: profile card with usage bar, Account, Manage plan, Settings, Report an issue, Share feedback, Refer a friend, "Get unlimited words" / "Upgrade now". In-app Settings has no permission toggles. | Yes | — | All | Med | 01 §7.1; 13 S49–S50 · [D-Nav], [D-Plans] |
| WF-258 | Home status cards | "We can't hear you", "Enable Flow bubble on screen", "Flow can't insert text", "Flow Bubble Disabled" (→ "Turn Back On"), "Keep Wispr Flow running", "Bubble is snoozed", "Flow isn't responding" (→ "Restart Flow"), "Wispr Flow stopped" (→ "Fix in Settings", floating guide over Accessibility settings), word-limit cards, "Make Flow sound like you". | Yes | — | All | Med | 01 §7.2, #75 · [D-Trouble], [D-Plans] |
| WF-259 | Desktop Hub and settings map | Sidebar: Home, Dictionary, Snippets, Style(s), Scratchpad/Notes, Insights, Transforms, Notetaker; Settings and Help. Settings: General (Shortcuts, Microphone, Languages), System (Sound, Flow Bar, launch at login, Scratchpad behaviour, Extras), Vibe coding, Experimental, Data and Privacy, Account. iOS: side menu, Home, tabs for Style, Scratchpad, Notetaker. | n/a (Android: WF-257) | M W i | — | Med (map is assembled by inference) | 02 §2.13 #111–114 · [D-Nav] |
| WF-260 | Theme / dark mode | Desktop: Dark / Light (default) / System since 2026-10-19. **Android: no theme setting found**; six reviews ask for dark mode. | No | M W | Free | Med | 13 S33, N23; 02 #111 · [W-WhatsNew], [RevCSV] |
| WF-261 | Android notifications and channels | Ongoing "Voice dictation is ready" (keeps the service alive). Channels: "Accessibility Status" ("Wispr Flow needs attention"), "Weekly word limit and subscription updates", "App Feedback" (appears after the first review notification); "Session Limits" was not re-found. Also "Text copied to clipboard" and tips / getting-started reminders. Android adds its own "displaying over other apps" notice; about 34 reviews complain about permanent notifications. | Yes | iOS: per-category notification settings | All | Med | 01 §14; 13 S53; 12 §4 rank 14 · [D-Notif], [D-SetupGuide] |
| WF-262 | "Enjoying Flow?" review prompt | Only after ≥3 successful dictations and ≥500 words (that day, per the latest extract); at most one notification and one automatic dialog per app version per installation; stopped from its dialog (muting the channel alone does not stop the in-app dialog). | Yes | — | All | Med | 01 §14, log #43 · [D-Review] |
| WF-263 | Forced update gate | "Update Required" prompt "cannot be dismissed"; "Update Now" opens the Play listing; "Dictation stays blocked until you update". | Yes (limit) | Desktop: updates wait until idle | All | Low–Med (extract; article not identified) | 13 S6, N1 |
| WF-264 | Support and feedback forms | Drawer → Report an issue / Share feedback with one image (PNG, JPEG, BMP, WebP, ≤10 MB); leaving the screen discards the draft (reports keep sending since 2.2.4). | Yes | all | All | Med | 13 S52, N7; 01 §12 · [D-Support] |
| WF-265 | Service-status notices | In-app incident banners and slow-dictation notifications "only for active incidents"; public status page (2026-05-01). Field guide: desktop only; Android scope not seen. 2026 incidents on the status page include slow transcription (Jan 21), dictation latency across regions (May 27–Jun 3, Jun 27; Jun 2 tagged "Full outage"), login unavailable (Jun 9–10); dictation depends on the cloud service (WF-055). | Unknown | M W | All | Low–Med | 02 #118; 13 N19; 05 §10.4, log #32; 01 §9 · [D-Status], [StatusPage] |
| WF-266 | Release notes | "What's new" page mixes platforms. Only one per-version Android article exists (2.3.0, 2026-09-01); no changelog entry was found for the word cap, Play billing, the keyboard-free switch or the local-storage options. | Partial (one article, 2.3.0) | — | — | Med | 13 §4.1–4.2, N27 · [D-Android230], [W-WhatsNew] |
| WF-267 | App accessibility | Keyboard navigation, focus rings, VoiceOver / NVDA / JAWS / TalkBack tested, reduced motion respected; known gaps in the Hub top bar and icon-only buttons. Play listing positions the Android app as a "voice-to-text accessibility tool". | Yes | all | Free | Med | 02 #76; 01 §1 · [D-A11y], [Play] |
| WF-268 | Impersonator-app guidance | Docs tell users to verify package `com.wispr.flowapp` because of fake Android apps. | Yes | — | — | Med | 01 §1 · [D-Fake] |

## 24. Android gaps against desktop

Desktop means Mac and Windows; Linux coverage is mostly undocumented. Order is my judgement of what matters most on a phone [inference]. Review counts are Android reviews to 2026-10-11, from addendum 12 sections 5 and 6; "—" means no count was made. They count written reviews, not users.

### 24a. On desktop, missing or weaker on Android

| # | Gap | Desktop has | Android has instead | Desktop tier | Android reviews asking | IDs |
|---|---|---|---|---|---|---|
| G1 | Control over clean-up | Levels None / Light / Medium; Smart Formatting switch | Always on; no verbatim mode | Free | 20 want more control | WF-075, WF-076 |
| G2 | Seeing and undoing what the AI changed | Diff view, "Undo AI edit" | Raw transcript never shown | Free | — | WF-084 |
| G3 | Getting the last dictation back | Paste last, copy last, "Recover text" | Clipboard fallback and Home history, by hand | Free | 6 (recovery cluster) | WF-010, WF-145, WF-144 |
| G4 | Undoing a cancel | Esc cancels, notice offers Undo, audio kept | X discards for good | Free | — | WF-007 |
| G5 | Session length | 20 minutes, warning at 19 | 5 minutes, warning at 3:59, no timer | All | About 9 name the limit | WF-063, WF-062, WF-065 |
| G6 | Choosing the language | Auto-detect entry; one-click switch on the bar and tray | Manual list in Settings; nothing on the bubble | Free | 30 (all language requests) | WF-152, WF-156, WF-024 |
| G7 | Dictating with no text field | Scratchpad, notes sync, opens itself when a paste fails | Nothing; the bubble needs a focused field | Free | 8 | WF-125, WF-127, WF-128, WF-129 |
| G8 | Editing selected text by voice | Command Mode: edit, draft, search, recall, translate a selection, spoken settings changes | Nothing | Paid | 3 name it | WF-097, WF-098, WF-099, WF-100, WF-101, WF-108 |
| G9 | One-key rewrites | Transforms: Polish, Prompt Engineer, eight custom, auto-apply, writing samples | Nothing | Paid (some Polish rules free) | 4 name them | WF-102, WF-103, WF-104, WF-105, WF-106, WF-187 |
| G10 | Dictionary tools | Create replacement rules, auto-learn, stars, CSV import | Add and delete words; synced rules apply but cannot be made; auto-learn unknown | Free; import paid | 26 name the dictionary | WF-111, WF-112, WF-113, WF-114 |
| G11 | Snippet and shared-library tools | Rich text everywhere, JSON import, team library | Rich text only in compatible apps; team items by sync | Free; import paid; team plans | 9 name snippets | WF-119, WF-121, WF-122, WF-116 |
| G12 | History tools | Search, audio playback, clearing through the storage policy | List, copy, retry, delete one entry | Free | 14 (delete, bulk clear, turn off, export) | WF-138, WF-142, WF-147 |
| G13 | Triggers beyond the bubble | Remappable hotkeys, mouse buttons, Logitech keys | Two fixed gestures: tap to latch, hold to talk | Free | 5 hands-free or hardware button | WF-001, WF-002, WF-003, WF-008, WF-009, WF-013, WF-216 |
| G14 | Sending without touching | "Press enter" at the end; routing shortcuts to Slack, email, calendar (title only); wake phrase disputed | Nothing | Free; wake phrase paid | — | WF-011, WF-012, WF-020 |
| G15 | Microphone choice and warnings | Picker, level meter, "No audio received" warnings | System routing; waveform; a card for a missing permission only | Free | 0 for a picker; 2 say Bluetooth is not used | WF-168, WF-177, WF-172 |
| G16 | Sound control | Sounds toggle; mute other audio while dictating | Sounds always play; other audio keeps playing | Free | 4 want media paused | WF-173, WF-174 |
| G17 | Context control | Off switch; more app categories; optional screenshot context (state disputed) | No documented switch; four style categories | Free | — | WF-164, WF-161, WF-160 |
| G18 | Hiding the control | Hide for 1 hour or for good; hide from screen capture; docks on any display | 10-minute snooze only; snaps to an edge | Free | 16 (all bubble-control requests) | WF-023, WF-021, WF-022 |
| G19 | Meetings | Notetaker, briefs, Ask, recovery, MCP and app connectors | Nothing ("coming soon"; one extract says 2027) | Free with limits; Pro | 8 name it | WF-131, WF-132, WF-133, WF-135, WF-136, WF-214, WF-215 |
| G20 | Free allowance | Slows at 2,000 words a week, blocks at 5,000; numbers shown | Slows at 1,000, blocks at 1,500, shared with iPhone; a stage, not a number | Free | 10 want it free or larger | WF-222, WF-220, WF-224 |
| G21 | Theme | Dark / Light / System | None found | Free | 9 | WF-260 |
| G22 | Statistics | Insights page, share cards, Voice Profile, team leaderboard | Word count, streak, WPM, apps used | Free; leaderboard on teams | — | WF-178, WF-180, WF-181, WF-182 |
| G23 | Coding help | Variable recognition, file tagging, terminal handling | Nothing | Free | — | WF-184, WF-185, WF-186 |
| G24 | Work administration | MDM, admin controls, team insights, HIPAA agreement, billing portal | Locks shown read-only; membership honoured | Pro to Enterprise | — | WF-194, WF-196, WF-197, WF-198, WF-205, WF-228 |
| G25 | Service status and app language | Incident banners; interface in more languages | Not seen for Android (unknown) | All | — | WF-265, WF-158 |

### 24b. Every other Partial, No, Assume present or Unknown row

| Group | IDs |
|---|---|
| Only the iPhone has it | WF-014 keyboard; WF-015 widgets, Action Button, Siri Shortcuts; WF-016 dictation across apps; WF-094 style switch on the keyboard; WF-126 notes; WF-107 Polish; WF-134 room recording; WF-057 offline drafts (unconfirmed); WF-183 in-keyboard cards |
| Android's own weak spots | WF-048 banking pause; WF-049 per-app hide list; WF-052 hardware keyboard and DeX; WF-030 position memory; WF-054 bubble look; WF-039 shake to summon (removed); WF-175 haptic control; WF-238 tablets; WF-239 Chromebooks; WF-199 work profiles; WF-217 automation; WF-266 release notes; WF-193 account deletion |
| Missing on every platform | WF-066 live text; WF-074 file transcription; WF-072 whisper setting; WF-058 connection test; WF-170 pre-roll; WF-086 clean-up per app; WF-083 capitalisation setting; WF-096 custom styles; WF-157 translate-on-dictate; WF-124 snippet variables; WF-115 and WF-150 export; WF-167 record of what was sent; WF-209 self-serve data requests; WF-190 changing sign-in; WF-213 open API |
| Elsewhere, or not a real loss | WF-088 "Gen Z" style (platform unknown); WF-200 e-mail preferences (web); WF-231 discounts (support request) |
| Sources conflict: assume present | WF-203 local storage policy; WF-202 cloud-storage switch; WF-229 sign-up trial; WF-230 referral |
| Not known | WF-019 tap debounce; WF-061 transport; WF-176 hearing-aid microphone; WF-208 analytics SDKs |

## 25. Hard limits and fixed behaviours

Unless marked, every value is documented by Wispr but was read only as a search extract. The confidence labels are in the feature rows.

### 25a. Caps that apply on Android

| Cap | Android | Desktop and iPhone | Can the user change it? | ID |
|---|---|---|---|---|
| One dictation | 5 minutes | Desktop 20 minutes; iPhone 5 minutes | No | WF-062 |
| Free words per week | Warning from 800, slowed at 1,000, blocked at 1,500; shared with iPhone | Desktop: slowed at 2,000, blocked at 5,000. iPhone: 550 / 750 or 1,000 / 1,500 (conflict) | Only by paying. Wispr says limits vary by account and can change without an app update | WF-220, WF-221, WF-225 |
| Languages per dictation | 1, chosen among those selected; at least 1 must be selected | 1 | No | WF-151, WF-153 |
| Dictionary entry | 60 characters | Same | No | WF-109 |
| Dictionary words used per dictation | The 200 most recently modified | 200 from each list | No | WF-110 |
| Snippet trigger | 60 characters | Same | No | WF-118 |
| Snippet expansion | 4,000 characters for sync; the Android editor has no cap | 4,000 characters | No | WF-118 |
| Snippets that expand mid-sentence | The 200 most recently edited; older ones only when spoken alone | Same | No | WF-118 |
| Size of the target field | Over 100,000 characters goes to the clipboard | Not seen | No | WF-067 |
| History entries | 100,000 with ≥1 GB free; 50,000 with 500 MB–1 GB; 25,000 below that | No count documented; desktop audio 14 days | No | WF-139 |
| Styles | Four presets, four app categories, English only | Same | No | WF-087, WF-089 |
| Bubble size | Four stops, 0.7× to 1.15× | — | Within the four | WF-031 |
| Bubble opacity | 20% to 100% (five steps per the field guide only) | — | Within the range | WF-032 |
| Support attachment | One image, 10 MB | Same form | No | WF-264 |
| Phone | Android 13, an accelerometer, a Play-compatible device; 6 GB RAM recommended | See WF-240 | No | WF-237 |

### 25b. Caps on features Android does not have

| Feature | Cap | ID |
|---|---|---|
| Command Mode selection | 1,000 words | WF-097 |
| Transforms | 1–1,000 words per run; eight custom | WF-102, WF-104 |
| Polish rules | Five custom rules of ≤50 words | WF-105 |
| Writing samples | Five per prompt, 50–500 words each | WF-106 |
| Polish on iPhone | 10–1,000 words | WF-107 |
| Bulk import | 1,000 entries, 3 MB per file | WF-114, WF-121 |
| Shortcuts | Three keys, one action each | WF-008 |
| Scratchpad | Five tabs per window; 10 images per note, 5 MB each | WF-125 |
| Notetaker | Two hours by default, three at most; Free keeps 30 days | WF-132, WF-135 |
| Speech identified by Auto-detect | 23 languages | WF-152 |
| Team insights export; IP allowlist | 100,000 rows; 64 ranges | WF-198, WF-196 |

### 25c. Timers

| Event | Time | Platform | ID |
|---|---|---|---|
| Session warning, then auto-submit | 3:59, then 4:59 | Android | WF-062 |
| Idle bubble shrinks (when switched on) | 5 s | Android | WF-033 |
| Snooze | 10 minutes | Android | WF-036 |
| Shake to end snooze | Two shakes within 1.2 s | Android | WF-037 |
| Copy button after a failed or unconfirmed insertion | About 5 s | Android | WF-042 |
| Cancel appears in a hold-started dictation | About 3 s into transcription (unverified) | Android | WF-006 |
| "Restart Flow" | Up to about a minute | Android | WF-254 |
| A web purchase is recognised | "Several minutes" | Android | WF-226 |
| Weekly word count resets | Sunday 23:45 UTC; display lags about 15 minutes | All | WF-223 |
| Style changes reach other devices | Up to an hour (field guide) | All | WF-095 |
| Session warning, then auto-stop | 19, then 20 minutes | Desktop | WF-063 |
| Brief hold counts as a tap | Under about 0.5 s | Mac | WF-002 |
| Double-tap to latch | Within 0.5 s | Desktop | WF-003 |
| Clipboard restored after a paste | About 0.5 s in a Windows terminal; up to about 7 s in a slow app | Desktop | WF-070 |
| No-sound warnings | 5 s and 15 s (field guide) | Desktop | WF-172 |
| Audio kept for retry | 14 days | Desktop | WF-142 |
| Return to the same app or text stays in History | 3 s | iPhone | WF-069 |
| Style picked on the keyboard reverts | 15 minutes | iPhone | WF-094 |

### 25d. Fixed on Android, with no setting

"None found" means no source mentions a setting; it is weaker than "documented".

| Behaviour | What is fixed | Evidence for "no setting" | Setting on another platform? | ID |
|---|---|---|---|---|
| Clean-up | Always applied, fillers and backtracking included | Documented | Yes | WF-075, WF-077, WF-078 |
| Start and stop sounds | Always play; loudness follows the system sonification volume | Documented | Yes | WF-173 |
| Vibration | Session warning and snooze only | None found | No | WF-175 |
| Session length and timer display | 5 minutes, no countdown | Documented | No | WF-062, WF-065 |
| Snooze length | 10 minutes | Documented | Bar can be hidden for good | WF-036 |
| Gestures | Tap latches, hold talks, slow drag to the bottom snoozes; taps on the body do nothing while recording | None found | Hotkeys can be remapped | WF-004, WF-005 |
| Bubble look and position | No colour, shape or theme; returns to the right edge after a snooze | None found | Theme on desktop | WF-054, WF-030 |
| Hiding in banking apps and password managers | Automatic; the list cannot be seen or edited | Documented | Android only | WF-047 |
| Hiding in password, PIN, number and phone fields | Automatic | None found | iPhone switches keyboard | WF-046 |
| Where processing happens | Cloud only, in the United States | Documented | No | WF-055, WF-207 |
| One dictation at a time | Only Cancel works while the last one is processed | Documented | No | WF-018 |
| Microphone | Whatever Android routes | Documented | Yes | WF-168 |
| App-to-style mapping | Wispr's list decides the category | None found | No | WF-091 |
| Clipboard fallback | Overwrites the clipboard; no source says the old content is put back | None found | Desktop restores it | WF-143 |
| Retry | Failed dictations only; the result is not pasted | Documented | Desktop does not paste it either | WF-141 |
| History | Never syncs or backs up; signing out deletes it | Documented | Never syncs anywhere | WF-140, WF-148 |
| Account, overlay and accessibility permission | All mandatory; accessibility has no Skip | Documented | Account mandatory everywhere | WF-188, WF-247, WF-248 |
| Usage statistics; reported transcripts | Collected and kept whatever the training setting says | Documented | Same | WF-201, WF-149 |
| Forced update | Cannot be dismissed; dictation blocked until updated | Extract; article not identified | Desktop waits until idle | WF-263 |

## 26. Unknowns to confirm on a device

Nothing in this file was tried on a phone. This list needs version 2.9.1 or later, installed from Play, on one Pixel and one Samsung. "Assumed" is what this file uses until someone checks.

| # | Question | Assumed | How to check | ID |
|---|---|---|---|---|
| U1 | Does Settings offer Local data storage (normal / 24 hours / never) to an ordinary account? | Yes | Settings → Data & Privacy, on a fresh free account | WF-203 |
| U2 | Is there a dictation cloud-storage switch? | Yes | Same screen | WF-202 |
| U3 | Is there a context-awareness switch? | Yes, though evidence says no | Same screen | WF-164 |
| U4 | Is "Improve the model for everyone" pre-selected at setup? | Yes | Note the state before touching it | WF-201, WF-253 |
| U5 | What is the keyboard-free switch called, where is it, and is it off by default? | It exists; off | Settings; then focus a field with the keyboard closed | WF-026 |
| U6 | With that switch on, does the bubble appear with a hardware keyboard and in DeX? | Partly | Pair a Bluetooth keyboard; dock the Samsung | WF-052 |
| U7 | How many opacity steps, and what default? | Five, 80% | Move the slider; tap Reset | WF-032 |
| U8 | Is a number of words or a reset time ever shown? | A number can appear | Drawer card and plan page, near 800 words and again near 1,000 | WF-224 |
| U9 | Which weekly limits does a fresh account get: 1,000 / 1,500 or 2,500 / 3,000? | 1,000 / 1,500 | Count words to the slowdown | WF-220 |
| U10 | Does a new account start on a trial, and how long? | Yes, 14 days | Plan page right after sign-up | WF-229 |
| U11 | What does Play checkout charge? | $15 a month, $144 a year | Open checkout; do not buy | WF-226, WF-232 |
| U12 | Is there a language entry for Auto-detect? | No | Settings → Languages | WF-152 |
| U13 | How long must a press last to count as a hold? Are fast repeat taps ignored? When does Cancel appear after a hold? | Unknown; unknown; about 3 s | Screen recording, frame by frame | WF-005, WF-019, WF-006 |
| U14 | Does a latched recording survive an app switch, screen lock or incoming call? | No | Try each | WF-016 |
| U15 | What happens when a headset connects or disconnects mid-dictation? | Keeps recording; stops if the active microphone vanishes | Bluetooth on and off; unplug USB | WF-171 |
| U16 | Are first words lost, and is it only over Bluetooth? | Yes; mostly Bluetooth | Count aloud from the tap, 20 times each on phone and earbuds | WF-170 |
| U17 | When does the Copy button appear? | Only after a failed or unconfirmed insertion | Dictate into Messages, then into an app that rejects text | WF-143 |
| U18 | Do the WhatsApp faults remain (second message does not land; the hint text "Message" is inserted)? | Yes | Ten messages in one chat | WF-067 |
| U19 | Does insertion work in Google Docs, Sheets and Word? | Unknown | Try each, mid-paragraph | WF-067 |
| U20 | Which apps receive formatted snippets, and do long snippets land whole? | Few; not always | Bold snippet into Gmail, Docs, WhatsApp; then a 4,000-character one | WF-119, WF-123 |
| U21 | Does Flow learn a corrected name on Android? | Unknown | Correct a rare name after insertion; look in Dictionary | WF-112 |
| U22 | What exactly do the bottom bar, drawer, Settings and history menus contain, including any theme, playback or search? | As in the rows | Screenshot every screen | WF-257, WF-260, WF-142, WF-138 |
| U23 | Is the referral screen there, with reminders? | Yes | Drawer | WF-230 |
| U24 | Must a text field be open for the shake that ends a snooze? | No | Shake on the home screen, then focus a field | WF-037 |
| U25 | Does Flow lose its accessibility connection while a banking app is open, and come back after? | It can | Open a listed app; return; dictate | WF-048 |
| U26 | Is there a widget or Quick Settings tile? | No | Widget picker; tile editor | WF-015 |
| U27 | Which volume control changes the tones? | The system sonification volume | Lower each volume in turn | WF-173 |
| U28 | Which notification channels exist? | Three, plus the ongoing one | Android's app notification settings | WF-261 |
| U29 | How long from the end of speech to text on the phone? | No independent figure | Screen recording; 20 short and 20 long dictations, Wi-Fi and mobile data | WF-060 |
| U30 | Can a hearing aid be the microphone on Android 16? Is the interface translated? | Not established; unknown | Hearing aid if available; change the phone language | WF-176, WF-158 |
| U31 | What does the bubble look like: shape, colours, motion? | No screenshot was viewed | Look at every state. For understanding only; Just Talk has its own visual design | WF-040 |

U1–U5, U7, U12, U22, U23, U26 and U28 are one pass through Settings.

**A phone alone will not settle these:** the size and membership of the banking list (WF-047); which regions have Canto-2 (WF-059); when reading of the surrounding text began, and what is uploaded (WF-163); the transport and analytics SDKs (WF-061, WF-208: not published, and not something to probe); whether iPhone and Android words really share one total (WF-221, needs both phones); team dictionary and snippets (WF-116, WF-122, need a team account); status banners (WF-265, need a live incident); iOS offline drafts (WF-057, needs an iPhone).

## External references

Bracketed labels in the Source column link to these pages. GitHub pages were read directly; all others were seen only as search extracts. An address that ends in a bare article number had no title text in the reports. Links were not opened when this list was made.

**Wispr help centre**

[D-A11y]: https://docs.wisprflow.ai/articles/3941699399-keyboard-and-screen-reader-accessibility-in-wispr-flow
[D-A11yPerm]: https://docs.wisprflow.ai/articles/7669452251-accessibility-permission-on-android
[D-Account]: https://docs.wisprflow.ai/articles/7339517111-manage-your-flow-account
[D-Android230]: https://docs.wisprflow.ai/articles/5321737861-what-s-new-in-wispr-flow-for-android-2-3-0
[D-AutoCleanup]: https://docs.wisprflow.ai/articles/4283510616-auto-cleanup-control-how-much-flow-edits-your-dictation-beta
[D-Banking]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[D-Bar]: https://docs.wisprflow.ai/articles/1790396454-move-and-dock-the-flow-bar-on-desktop
[D-Billing]: https://docs.wisprflow.ai/articles/4152811715
[D-Bubble]: https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android
[D-Bulk]: https://docs.wisprflow.ai/articles/8955301725-how-do-i-bulk-import-for-dictionary-and-snippets
[D-Caps]: https://docs.wisprflow.ai/articles/4518230910-why-flow-capitalizes-words-mid-sentence-and-how-to-control-it
[D-Cmd]: https://docs.wisprflow.ai/articles/4816967992-how-to-use-command-mode
[D-Context]: https://docs.wisprflow.ai/articles/4678293671-feature-context-awareness
[D-DataReq]: https://docs.wisprflow.ai/articles/8254696706-data-requests-get-a-copy-of-your-data-or-ask-us-to-delete-it
[D-Delete]: https://docs.wisprflow.ai/articles/4465314211-delete-transcripts-and-history-in-wispr-flow
[D-Devices]: https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements
[D-Dict]: https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary
[D-Discount]: https://docs.wisprflow.ai/articles/1128761434-flow-discounts
[D-EmailChange]: https://docs.wisprflow.ai/articles/7810355955
[D-Fake]: https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow
[D-First]: https://docs.wisprflow.ai/articles/5906198129-starting-your-first-dictation-on-android
[D-FirstOld]: https://docs.wisprflow.ai/articles/2296441257-Starting-Your-First-Dictation-on-Android
[D-FreeLimit]: https://docs.wisprflow.ai/articles/4760791189-free-tier-weekly-word-cap-and-bonus-words-remove-desktop-trial-experiment
[D-HandsFree]: https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free
[D-HIPAA]: https://docs.wisprflow.ai/articles/4218718535-hipaa-compliance-healthcare-use
[D-IDE]: https://docs.wisprflow.ai/articles/6434410694-use-flow-with-cursor-vs-code-and-other-ides
[D-Insert]: https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack
[D-Install]: https://docs.wisprflow.ai/articles/2809924024-android-download-installation-guide
[D-iOS264]: https://docs.wisprflow.ai/articles/6269634092-adapting-to-ios-26-4
[D-iOSBg]: https://docs.wisprflow.ai/articles/8415579688-why-wispr-flow-doesn-t-pause-background-audio-on-iphone-ios
[D-iOSKb]: https://docs.wisprflow.ai/articles/7453988911-set-up-the-flow-keyboard-on-iphone
[D-iOSNotes]: https://docs.wisprflow.ai/articles/3529886556-using-notes-in-wispr-flow-for-ios
[D-iOSNotif]: https://docs.wisprflow.ai/articles/9454889914-how-to-disable-wispr-flow-notifications-on-ios
[D-iOSPlay]: https://docs.wisprflow.ai/articles/7143508770-play-back-your-recordings-from-history-on-ios
[D-iOSSc]: https://docs.wisprflow.ai/articles/1986921789-how-to-set-up-flow-shortcuts-for-iphone
[D-Keys]: https://docs.wisprflow.ai/articles/2612050838-supported-unsupported-keyboard-hotkey-shortcuts
[D-Lang]: https://docs.wisprflow.ai/articles/3191899797-use-flow-with-multiple-languages
[D-LimitReset]: https://docs.wisprflow.ai/articles/3715544288-weekly-word-limit-not-resetting-troubleshooting-guide
[D-Limits]: https://docs.wisprflow.ai/articles/4048537120-what-to-expect-from-flow-accuracy-and-known-limitations
[D-MCP]: https://docs.wisprflow.ai/articles/5166327995-switching-to-wispr-flow-keep-all-your-notetakers-in-one-place-mcp
[D-Menubar]: https://docs.wisprflow.ai/articles/4995380154-see-your-next-meeting-and-free-time-in-the-macos-menu-bar
[D-Mic]: https://docs.wisprflow.ai/articles/9192039587-using-wispr-flow-discreetly-microphone-guide
[D-MicChoose]: https://docs.wisprflow.ai/articles/8884408990-connect-and-set-up-external-audio-devices
[D-MissingFirst]: https://docs.wisprflow.ai/articles/3566082841-fix-missing-first-words-in-transcriptions
[D-Mute]: https://docs.wisprflow.ai/articles/7231650589-auto-mute-music-while-dictating-on-macos-how-audio-detection-works
[D-Nav]: https://docs.wisprflow.ai/articles/5096240724-navigating-the-wispr-flow-app-desktop-ios-and-android
[D-NetCfg]: https://docs.wisprflow.ai/articles/2021284475-configure-your-network-for-wispr-flow
[D-Network]: https://docs.wisprflow.ai/articles/3834764683-why-vpns-or-security-tools-can-block-wispr-flow
[D-NoScratch]: https://docs.wisprflow.ai/articles/2440859657-disable-scratchpad-notes-for-your-organization
[D-Notif]: https://docs.wisprflow.ai/articles/2250194357-customize-notification-preferences-by-category
[D-NotifReply]: https://docs.wisprflow.ai/articles/5090227041-dictating-in-notification-reply-boxes-and-browser-address-bars
[D-NtLang]: https://docs.wisprflow.ai/articles/3512887047-use-notetaker-with-multiple-languages
[D-NtSet]: https://docs.wisprflow.ai/articles/9319084321-notetaker-settings-explained-beta
[D-Orange]: https://docs.wisprflow.ai/articles/3634682593-why-the-orange-dot-or-mic-indicator-stays-on-after-dictating-ios
[D-Paste]: https://docs.wisprflow.ai/articles/7971211038-fix-text-not-pasting-after-dictation
[D-PlanPage]: https://docs.wisprflow.ai/articles/2196559107-the-plan-page-on-wispr-flow-for-android-upgrade-manage-and-troubleshoot
[D-Plans]: https://docs.wisprflow.ai/articles/4877130308-plans-upgrades-and-word-limits-on-android
[D-PlanTable]: https://docs.wisprflow.ai/articles/9559327591-flow-plans-and-what-s-included
[D-PlayPerm]: https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions
[D-Privacy]: https://docs.wisprflow.ai/articles/9609615338-private-cloud-sync-and-data-sharing-preferences-in-wispr-flow
[D-PrivMode]: https://docs.wisprflow.ai/articles/6274675613-privacy-mode-data-retention
[D-PrivOld]: https://docs.wisprflow.ai/articles/4709791908-understanding-privacy-mode-and-cloud-sync
[D-ProFAQ]: https://docs.wisprflow.ai/articles/2458545840-FAQs-for-Flow-Pro-team-and-Flow-Enterprise-plans
[D-Refer]: https://docs.wisprflow.ai/articles/6496688316-how-to-find-your-referral-link
[D-Restore]: https://docs.wisprflow.ai/articles/6026477326-restore-purchases-on-wispr-flow-for-ios
[D-Retry]: https://docs.wisprflow.ai/articles/2503460374-retry-failed-transcriptions
[D-Reverify]: https://docs.wisprflow.ai/articles/5510622673-re-verify-wispr-flow-permissions-after-updating
[D-Review]: https://docs.wisprflow.ai/articles/3403001819-the-rate-wispr-flow-notification-on-android-how-it-works-and-how-to-stop-it
[D-Route]: https://docs.wisprflow.ai/articles/5298382595-route-dictation-directly-to-slack-email-or-calendar-with-keyboard-shortcuts
[D-Scratch]: https://docs.wisprflow.ai/articles/9618237082-using-the-scratchpad-to-save-and-edit-notes
[D-Session]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[D-Session20]: https://docs.wisprflow.ai/articles/4841123325-longer-dictation-sessions-now-up-to-20-minutes
[D-Setup]: https://docs.wisprflow.ai/articles/8858845757-setup-wispr-flow-on-android-android-settings
[D-SetupGuide]: https://docs.wisprflow.ai/articles/3152211871-setup-guide
[D-SFB]: https://docs.wisprflow.ai/articles/5373093536-how-do-i-use-smart-formatting-and-backtrack
[D-Shared]: https://docs.wisprflow.ai/articles/9639977157-view-shared-dictionary-words-and-snippets-in-the-admin-portal
[D-Slow]: https://docs.wisprflow.ai/articles/4984532368-fix-taking-longer-than-usual-and-transcription-errors
[D-SmartFmt]: https://docs.wisprflow.ai/articles/6568835559-why-wispr-flow-sometimes-removes-or-changes-words-on-android-smart-formatting
[D-Snip]: https://docs.wisprflow.ai/articles/5784437944-create-and-use-snippets
[D-SnipPartial]: https://docs.wisprflow.ai/articles/4816874402
[D-Snooze]: https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble
[D-Status]: https://docs.wisprflow.ai/articles/8923966034-service-status-alerts-incident-banners-and-slow-dictation-notifications
[D-Styles]: https://docs.wisprflow.ai/articles/2368263928-how-to-setup-flow-styles
[D-Support]: https://docs.wisprflow.ai/articles/7837779518-getting-help-with-wispr-flow-reporting-flagging-and-contacting-support
[D-Switch]: https://docs.wisprflow.ai/articles/1846165703-switching-accounts-on-android
[D-Sync]: https://docs.wisprflow.ai/articles/5284722493-sync-flow-across-your-devices
[D-SysReq]: https://docs.wisprflow.ai/articles/6344532666-android-system-requirements
[D-TfCfg]: https://docs.wisprflow.ai/articles/2719941210-how-to-configure-polish-shortcuts-and-custom-prompts
[D-Transforms]: https://docs.wisprflow.ai/articles/8068950331-how-to-use-transforms-beta
[D-Trial]: https://docs.wisprflow.ai/articles/7140488640-trial-end-value-summary-in-wispr-flow
[D-Trouble]: https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing
[D-Turtle]: https://docs.wisprflow.ai/articles/2752539613-turtle-mode-on-ios-on-device-drafts-and-tap-to-insert
[D-Upload]: https://docs.wisprflow.ai/articles/7689167034-can-i-upload-audio-files-to-wispr-flow-for-transcription
[D-Usage]: https://docs.wisprflow.ai/articles/8760230576-your-usage-tab-track-your-dictation-stats-in-wispr-flow
[D-Vivo]: https://docs.wisprflow.ai/articles/8718704523-keep-wispr-flow-running-on-your-vivo-phone
[D-Work]: https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles
[D-Worse]: https://docs.wisprflow.ai/articles/6901148133-transcription-suddenly-got-worse-or-feels-less-accurate
[D-WrongLang]: https://docs.wisprflow.ai/articles/5899191431-flow-is-transcribing-in-the-wrong-language
[D-WSL]: https://docs.wisprflow.ai/articles/6478598909-using-flow-with-linux-wsl-and-terminal-applications
[W-API]: https://api-docs.wisprflow.ai/introduction

[D-A11y] · [D-A11yPerm] · [D-Account] · [D-Android230] · [D-AutoCleanup] · [D-Banking] · [D-Bar] · [D-Billing] · [D-Bubble] · [D-Bulk] · [D-Caps] · [D-Cmd] · [D-Context] · [D-DataReq] · [D-Delete] · [D-Devices] · [D-Dict] · [D-Discount] · [D-EmailChange] · [D-Fake] · [D-First] · [D-FirstOld] · [D-FreeLimit] · [D-HandsFree] · [D-HIPAA] · [D-IDE] · [D-Insert] · [D-Install] · [D-iOS264] · [D-iOSBg] · [D-iOSKb] · [D-iOSNotes] · [D-iOSNotif] · [D-iOSPlay] · [D-iOSSc] · [D-Keys] · [D-Lang] · [D-LimitReset] · [D-Limits] · [D-MCP] · [D-Menubar] · [D-Mic] · [D-MicChoose] · [D-MissingFirst] · [D-Mute] · [D-Nav] · [D-NetCfg] · [D-Network] · [D-NoScratch] · [D-Notif] · [D-NotifReply] · [D-NtLang] · [D-NtSet] · [D-Orange] · [D-Paste] · [D-PlanPage] · [D-Plans] · [D-PlanTable] · [D-PlayPerm] · [D-Privacy] · [D-PrivMode] · [D-PrivOld] · [D-ProFAQ] · [D-Refer] · [D-Restore] · [D-Retry] · [D-Reverify] · [D-Review] · [D-Route] · [D-Scratch] · [D-Session] · [D-Session20] · [D-Setup] · [D-SetupGuide] · [D-SFB] · [D-Shared] · [D-Slow] · [D-SmartFmt] · [D-Snip] · [D-SnipPartial] · [D-Snooze] · [D-Status] · [D-Styles] · [D-Support] · [D-Switch] · [D-Sync] · [D-SysReq] · [D-TfCfg] · [D-Transforms] · [D-Trial] · [D-Trouble] · [D-Turtle] · [D-Upload] · [D-Usage] · [D-Vivo] · [D-Work] · [D-Worse] · [D-WrongLang] · [D-WSL] · [W-API]

**Read directly on GitHub**

[AOSP-AMS]: https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java
[AOSP-Clip]: https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/core/java/android/content/ClipDescription.java
[FG]: https://github.com/vkorost/wispr-flow-field-guide
[FG-android]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[FG-audio]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/18-audio-and-hardware.md
[FG-cleanup]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/07-cleanup-engine.md
[FG-cmd]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/08-command-mode-transforms.md
[FG-coding]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/14-coding.md
[FG-ctx]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/09-context-awareness.md
[FG-dict]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/10-dictionary.md
[FG-insights]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/22-usage-and-insights.md
[FG-ios]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/05-iphone.md
[FG-model]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/02-the-dictation-model.md
[FG-notes]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/16-notes-and-capture.md
[FG-plans]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/19-plans-billing-limits.md
[FG-privacy]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/21-privacy-security-data.md
[FG-snip]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/11-snippets.md
[FG-styles]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/12-styles-and-bulk-setup.md
[FG-teams]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/23-teams-and-enterprise.md
[FG-trouble]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/24-troubleshooting.md
[FL-11]: https://github.com/raviumeshkulkarni-web/Fluence-Android/issues/11
[OW-71]: https://github.com/RohitAg13/openWispr/issues/71
[RevCSV]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/data/raw_reviews.csv
[VoxMD]: https://github.com/CodyBontecou/vox.md/issues/215

[AOSP-AMS] · [AOSP-Clip] · [FG] · [FG-android] · [FG-audio] · [FG-cleanup] · [FG-cmd] · [FG-coding] · [FG-ctx] · [FG-dict] · [FG-insights] · [FG-ios] · [FG-model] · [FG-notes] · [FG-plans] · [FG-privacy] · [FG-snip] · [FG-styles] · [FG-teams] · [FG-trouble] · [FL-11] · [OW-71] · [RevCSV] · [VoxMD]

**Wispr site, API and status pages**

[Aptoide]: https://wispr-flow.en.aptoide.com/app
[StatusPage]: https://statuspage.incident.io/wispr-flow
[TrustCenter]: https://trust.wispr.ai/
[W-Android]: https://wisprflow.ai/android
[W-Canto2]: https://wisprflow.ai/post/introducing-canto-2
[W-ChangelogLaunch]: https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket
[W-Data]: https://wisprflow.ai/data-controls
[W-EntPriv]: https://wisprflow.ai/enterprise-privacy
[W-Features]: https://wisprflow.ai/features
[W-FileTag]: https://wisprflow.ai/post/file-tagging-in-cursor
[W-Linux]: https://wisprflow.ai/post/flow-on-linux
[W-Notetaker]: https://wisprflow.ai/notetaker
[W-NtIos]: https://wisprflow.ai/post/notetaker-on-iphone
[W-NtPost]: https://wisprflow.ai/post/wispr-flow-notetaker
[W-Pricing]: https://wisprflow.ai/pricing
[W-Safe]: https://wisprflow.ai/dictation-blogs/is-wispr-flow-safe-security-and-privacy
[W-Security]: https://wisprflow.ai/security
[W-TeamsPro]: https://roadmap.wisprflow.ai/changelog/flow-pro-is-now-for-teams-too-with-free-14
[W-TechChallenges]: https://wisprflow.ai/post/technical-challenges
[W-VoiceDesign]: https://wisprflow.ai/post/designing-a-natural-and-useful-voice-interface
[W-WhatsNew]: https://wisprflow.ai/whats-new

[Aptoide] · [StatusPage] · [TrustCenter] · [W-Android] · [W-Canto2] · [W-ChangelogLaunch] · [W-Data] · [W-EntPriv] · [W-Features] · [W-FileTag] · [W-Linux] · [W-Notetaker] · [W-NtIos] · [W-NtPost] · [W-Pricing] · [W-Safe] · [W-Security] · [W-TeamsPro] · [W-TechChallenges] · [W-VoiceDesign] · [W-WhatsNew]

**Stores, trackers and press**

[9to5Mac-Canto2]: https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/
[9to5Mac-Nt]: https://9to5mac.com/2026/08/05/wispr-flow-takes-on-ai-meeting-assistants-with-notetaker-its-first-product-beyond-dictation/
[APKM]: https://www.apkmirror.com/apk/wispr-ai-inc/wispr-flow-ai-voice-to-text/
[AppStore]: https://apps.apple.com/us/app/wispr-flow/id6497229487
[Baseten]: https://www.baseten.co/resources/customers/wispr-flow/
[IndieTower]: https://indietower.com/apps/android/com.wispr.flowapp
[Logi]: https://www.logitech.com/blog/2026/12/15/your-voice-one-key-away-wispr-flow-comes-to-mx-keypad/
[Play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp
[PricingSaaS]: https://pricingsaas.com/companies/wisprflow/diffs/2026W39
[Releasebot]: https://releasebot.io/updates/wispr-flow
[RelSh]: https://releases.sh/wispr-flow
[TC-Android]: https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation
[UsagePricing]: https://www.usagepricing.com/blueprint/activity/wisprflow-2026-10-23-free-iphone-word-limit-cut

[9to5Mac-Canto2] · [9to5Mac-Nt] · [APKM] · [AppStore] · [Baseten] · [IndieTower] · [Logi] · [Play] · [PricingSaaS] · [Releasebot] · [RelSh] · [TC-Android] · [UsagePricing]
