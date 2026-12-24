# 01 — Wispr Flow on Android: feature, UX and settings inventory (state as of December 2026)

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

**Research date:** 2026-12-23 · **Track:** Wispr Flow on Android, a reference checklist for Just Talk, which is an independent design
**Scope:** publicly observable behaviour, official documentation, store listing, changelogs, press and reviews. No proprietary code or assets were examined.

## How to read this report

**Claim tags**

- **[primary]** — Wispr's own help center (docs.wisprflow.ai), wisprflow.ai pages, the Google Play listing, Wispr's changelog.
- **[secondary]** — press, reviews, APK mirrors, release trackers, a third-party field guide, review aggregators.
- **[inference]** — my reasoning from the above.

**Access caveat (important).** Only GitHub-hosted pages could be read directly. Wispr's own pages, the Play listing and the press were read through **search-engine extracts that quote the page text**, not through full-page reads. The only document read in full is the GitHub-hosted third-party "Wispr Flow Field Guide" (a June 2026 compilation of the help center). Consequences:

- UI strings in quotation marks are as quoted by those extracts; they are very likely verbatim but were not checked against the live page or the app.
- Nothing here was verified on a device.
- The help center contradicts itself in places (old and new articles coexist). Section 19 logs every contradiction I found and which side I treated as current.

**Dates.** The search index showed most Android help articles updated within days to weeks of 2026-12-23. Where an article looked stale I say so.

**Second-pass verification (2026-12-23).** A second pass re-checked 51 claims with fresh searches, re-read the field guide on GitHub, and read the Android platform source for the three platform-behaviour claims. Statements that could not be corroborated are now marked *(unverified in second pass)* or attributed to their single source inline; corrections are marked *(corrected in second pass)*. The full table is in the "Verification log" at the end. The access caveat above still applies to the second pass: non-GitHub pages were again seen only as search extracts.

---

## 0. Summary

1. **Wispr Flow on Android is an overlay, not a keyboard.** A floating "Flow Bubble" appears when a text field is focused and the on-screen keyboard opens; text is inserted through an Accessibility Service, with clipboard as fallback. [primary] [W-Android], [D-Insert], [Play]
2. **It launched 2026-02-23 as "early access" with free unlimited dictation and no dictionary, snippets, styles or context awareness.** [secondary] [TC], [HH] All four have since shipped on Android. [primary] [D-Sync], [W-WhatsNew]
3. **The free tier is now capped.** Defaults are a warning at 800 words/week, a throttling "soft limit" at 1,000 and a hard block at 1,500, pooled with iOS. These numbers come from help-center articles; Wispr's public pricing page stopped publishing a mobile number in late October 2026 and now says only "Limited weekly use", and the docs say allowances vary by account. [primary] [D-Plans], [D-FreeLimit], [D-Trial]; [secondary] [PricingSaaS] Pro is $15/month or $144/year (US web list price) and on Android is now bought through Google Play billing; whether the Play price equals the web price was not verified. [primary] [D-PlanTable], [D-PlanPage]
4. **Hard limits that users cannot change:** 5-minute sessions, internet required, no language auto-detect, cleanup always on, dictation sounds always on, no mic picker, 10-minute fixed snooze, a non-editable banking-app block list. [primary] [D-Session], [D-Limits], [D-Lang], [D-SmartFmt], [D-Mic], [D-Snooze], [D-Banking]
5. **Absent on Android:** Command Mode, Scratchpad/notes, Notetaker, Insights, bulk import, creating dictionary corrections, undo / paste-last, in-app account deletion. No official widget, Quick Settings tile or notification action was found. [primary] [D-Cmd], [W-WhatsNew], [D-NotetakerRec], [D-Usage], [D-Dict], [D-Account] (Scratchpad: see section 9.) *(corrected 2026-12-24, addendum 13)*
6. **Customisation is narrow:** four bubble sizes, an opacity setting, three shrink toggles, four fixed writing styles across four fixed app categories (English only). [primary] [D-Bubble], [D-Styles]
7. **Keeping the bubble running is the most documented problem area.** A large share of the Android help center is about the bubble disappearing because of OEM battery managers and revoked accessibility. [primary] [D-Trouble], [D-Reverify], [D-Vivo]

---

## 1. Product snapshot

| Item | Value | Tag / source |
|---|---|---|
| Store name | "Wispr Flow: AI Voice-to-Text" | [primary] [Play] |
| Package ID | `com.wispr.flowapp` (docs tell users to verify this because of impersonator apps) | [primary] [D-Fake] |
| Launch | 2026-02-23, "early access", Android 13+ | [secondary] [TC], [HH] |
| Latest version seen | 2.9.1 (build 190), mirrored on APKMirror 2026-12-16; 2.9.0 mirrored 2026-12-11, with a 10 Dec date marker on Wispr's "What's new" page. *(corrected 2026-12-24, addendum 13)* | [search-extract] APKMirror via addendum 13 §4.3; [primary] [W-WhatsNew] |
| Installs / rating | 1M+ installs (Play display tier). Rating snapshots are third-party and disagree: 4.7 from 11,759 ratings (~Oct 2026, page not re-located in second pass) versus 4.6 from 18,000+ (Nov 2026). Do not quote either as exact. | [secondary] [IndieTower], [Tenet] |
| Award | Google's US "Best of Play 2026" list (announced 2026-11-17) names Wispr Flow in its innovation category (reported as "Best Innovative App"); the first pass saw the corresponding winner badge on the Play listing. | [secondary] [BestOfPlay]; [primary] [Play] |
| Positioning on Play | "voice-to-text accessibility tool"; names users with motor impairments, Parkinson's, arthritis, RSI, dyslexia, ADHD, stuttering, visual impairments | [primary] [Play] |
| Entry point | Flow Bubble overlay only; "On Android, Flow does not use a keyboard." | [primary] [W-Android] |
| Speech model | Canto-2 (launched late Nov 2026) available on Android "in the Americas", other regions rolling out | [primary] [W-Canto2], [W-WhatsNew] |

---

## 2. Timeline: launch to December 2026

Version dates come from APK mirrors and a release tracker, so treat them as approximate. [secondary] [APKPure], [RelSh] In the second pass the APKPure version page could not be re-located through search (other mirrors showed older snapshots), so rows sourced only to [APKPure] were marked unverified; first-seen dates in the open review dataset now corroborate 1.4.1, 1.5.2, 1.7.x and 1.8.5 *(corrected 2026-12-24, addendum 13)*; the 2.2.4 entry on [RelSh] and the "What's new" entries were re-confirmed, and the version notes for 1.5.2, 1.6.0, 1.8.2, 1.8.5 and 2.0.0 were re-read in the field guide (a single third-party source).

| Date (2026) | Version | Change | Tag / source |
|---|---|---|---|
| Feb 23 | 1.0.x | Launch. Bubble, tap and hold modes, 100+ languages, free unlimited "for a limited time". Missing: dictionary, snippets, per-app styles, name/context recognition. Wispr also claimed an infrastructure rewrite making dictation 30% faster. | [secondary] [TC], [HH]; [primary] [W-Changelog-Launch] |
| by late Mar | 1.3.4–1.4.1 | Dictionary present (1.4.1 notes fix "dictionary sync" crashes). 1.4.1 (Mar 27): "Introducing Personalization Styles!" — Formal, Casual, Very Casual, Excited by app category. | [secondary] [APKPure] |
| Apr 2 | 1.5.2 | "NEW: Snippets!"; copy-to-clipboard button near the bubble; fixes for bubble disappearing. | [secondary] [APKPure] |
| Apr | 1.6.0 | Hiding the bubble now stops dictation and releases the microphone immediately. | [secondary] [FG-audio] |
| Apr 4–16 | 1.6.x | Bubble visibility; more reliable insertion on Android 16+. | [secondary] [APKPure] |
| Apr 21–23 | 1.7.1 / 1.7.3 | Battery, memory and CPU optimisation in background; crash fix. | [secondary] [APKPure] |
| Apr 27 | 1.8.2 / 1.8.5 | Snippet replacements applied during dictation; style changes apply to next dictation; dictionary search fix. | [secondary] [APKPure], [FG-snip] |
| mid-year | 2.0.0 | Fix for insertions into WhatsApp, Telegram, Messenger, Signal, Slack, Teams, Discord, Instagram, Snapchat, Google Messages, Gmail being wrongly treated as failures. | [secondary] [FG-snip] |
| Jul–Aug | — | "Flow Bubble recovery: If the bubble disappears, it now recovers on its own, and you'll get a system notification if it needs a nudge." Accessibility-permission recovery. Xiaomi/OnePlus battery and overlay fixes. Bubble sizing, snooze and shrink cleanup. Exact entry date ambiguous (Jul 2 or Aug 28). | [primary] [W-WhatsNew] |
| Aug 21 | 2.2.4 | Google sign-in via secure in-app browser tab; reports keep sending if you leave the screen; Settings UI improvements. | [secondary] [RelSh], [APKPure] |
| Sep 4 | 2.3.2 | Sign-in reliably returns to the app; missing app lands on Play Store. | [secondary] [RelSh] |
| by Sep 9 | 2.4.1 | First seen in a review. *(corrected 2026-12-24, addendum 13)* | [primary] [ReviewsRepo] |
| by Sep 17 | 2.5.2 | First seen in a review. The weekly word cap and Google Play billing arrive at about this build, with no "What's new" entry. *(corrected 2026-12-24, addendum 13)* | [primary] [ReviewsRepo]; [inference] |
| by Sep 28 | 2.6.2 | First seen in a review. *(corrected 2026-12-24, addendum 13)* | [primary] [ReviewsRepo] |
| by Oct 10 | 2.7.6 | First seen in a review; the dataset ends 2026-10-11. *(corrected 2026-12-24, addendum 13)* | [primary] [ReviewsRepo] |
| undated | — | "fully compatible with Android 16"; service "recovers automatically if your device's battery manager stops it"; shake-to-unsnooze only fires when actually snoozed. | [primary] [W-WhatsNew] |
| Oct–Nov | 2.7.7–2.8.8 | Bug-fix and stability releases. Mirrored: 2.8.6 Nov 14, 2.8.7 Nov 15, 2.8.8 Nov 20–22. *(corrected 2026-12-24, addendum 13)* | [secondary] [APKPure] |
| by mid-Mar | — | A help article ("Accessibility Permission on Android", extract shows last updated 2026-03-15) already says the accessibility permission also enables Context awareness: Flow reads text near the active field when dictation starts, to spell names. So some context awareness predates November. *(added in second pass)* | [primary] [D-A11yPerm] |
| late Nov | — | Canto-2 model (Wispr post dated 2026-11-23; press coverage 2026-11-25). "Context-Aware Dictation" entry: "Flow on Android now reads the surrounding text in your input field before transcribing." | [primary] [W-Canto2], [W-WhatsNew]; [secondary] [9to5Mac] |
| Dec 11 | 2.9.0 | "Share Wispr Flow from your Android phone" (Refer a friend, Copy / Share Invite). | [primary] [W-WhatsNew]; [secondary] [APKPure] |
| Dec 16 | 2.9.1 (build 190) | Mirrored on APKMirror; change notes not seen. *(corrected 2026-12-24, addendum 13)* | [search-extract] addendum 13 §4.3 |

Two commercial changes have no announcement I could find:

- **Free unlimited ended.** Launch coverage said unlimited "for a limited time"; current docs describe a weekly cap. Third-party blogs still said "unlimited" as late as Oct 2026 (and some still do in December). [primary] [D-Plans]; [secondary] [HH] *(Added in second pass:)* a pricing-page change tracker reports that Wispr's pricing page changed Android from "Unlimited" to a 1,000 words/week mobile cap shared with iPhone in the week of 2026-09-21, and replaced the number with "Limited weekly use" around 2026-10-20 to 10-26. This is a third-party tracker of the public pricing page, not an announcement, and it does not show when the cap was enforced in the app. [secondary] [PricingSaaS]
- **Billing moved to Google Play.** The June 2026 field guide says there was no in-app subscription management and the real app did not sell in-app purchases. Current docs say upgrades "should go through Google Play". [secondary] [FG]; [primary] [D-Fake], [D-Plans]

---

## 3. System requirements and device support

| Requirement | Detail | Tag / source |
|---|---|---|
| OS | Android 13 or later, "no maximum version"; compatible with Android 16 | [primary] [D-SysReq], [W-WhatsNew] |
| RAM | 6 GB or more recommended; less "may run slowly or unreliably" | [primary] [D-SysReq] |
| Storage | about 500 MB free, plus space for recordings | [primary] [D-SysReq] |
| Sensors | Accelerometer **required** for Play installation and the shake gesture; devices without one cannot install | [primary] [D-SysReq], [D-Devices] |
| Network | Internet required for transcription | [primary] [D-Limits] |
| Tablets / foldables | "may work but are not officially optimized" | [primary] [D-Devices] |
| Chromebooks, Android Go, VMs, remote desktop | Not supported | [primary] [D-SysReq], [D-Devices] |
| Work profile | Must be installed in the **personal** profile; the accessibility service cannot be enabled from a work-profile install. A personal-profile service still works in work apps. No MDM deployment on Android. This matches the Android platform source, which states "Only the profile parent can install accessibility services" (it is a platform rule, not a Wispr choice, and will bind Just Talk too). The June 2026 field guide instead said Flow "works on Android work profiles"; treat that as superseded. | [primary] [D-Work], [AOSP-AMS]; [secondary] [FG] |
| Play availability | Meeting the version requirement "does not guarantee" availability | [primary] [D-SysReq] |

The June 2026 field guide said tablets, foldables and Chromebooks were supported; current docs are more conservative. [secondary] [FG]

---

## 4. Onboarding and permissions

### 4.1 Flow

The docs give two slightly different step orders; this is the union. [primary] [D-Install], [D-SetupGuide], [D-First]

1. **Install** from Google Play.
2. **Sign in** — Google, Apple, Microsoft, SSO or email, all shown on the login screen. An account is mandatory. The method cannot be changed after account creation. Android has no CAPTCHA. [primary] [D-Install]; [secondary] [FG-trouble]
3. **Languages** — at least one must be selected; saved account languages or the device language are preselected. "Add more" opens a searchable picker, then Done, then Next. [primary] [D-SetupGuide]
4. **Practice tutorial** — tap the tutorial text box, tap the bubble (this triggers the microphone prompt), speak, tap to stop. A second exercise teaches press-and-hold. Optional email and note exercises can be skipped. [primary] [D-SetupGuide]
5. **Display over other apps** — cannot be skipped.
6. **Accessibility** — cannot be skipped in current builds; "Not now" returns to the same screen. A consent screen with "Agree" / "Not now" precedes Android settings. [primary] [D-Work], [D-SetupGuide]; [secondary] [FG]
7. **Battery optimisation exemption** — skippable on every device.
8. **Notifications** — skippable.
9. **Privacy choice** — "Improve the model for everyone" or "Don't share data". New users start with sharing selected. [primary] [D-Install]
10. **Style setup** — a "Make Flow sound like you" card stays on Style and Home until completed. [primary] [D-Styles]

### 4.2 Permissions requested and why

| Permission | Why | Skippable? | If missing | Tag / source |
|---|---|---|---|---|
| Microphone (`RECORD_AUDIO`) | Record dictation | Requested on first bubble tap | Bubble visible but cannot dictate; Home card "We can't hear you" → "Allow Microphone" | [primary] [D-Devices], [D-Trouble] |
| Display over other apps (`SYSTEM_ALERT_WINDOW`) | Draw the bubble | No | No bubble; Home card "Enable Flow bubble on screen". Can vanish silently if revoked while running. | [primary] [D-Setup], [D-Trouble] |
| Accessibility Service | (1) detect a focused text field so the bubble appears, (2) insert text, (3) detect whether the keyboard is open | No | Home card "Flow can't insert text" → "Go to Settings"; warning triangle on bubble | [primary] [Play], [D-Trouble] |
| Notifications (`POST_NOTIFICATIONS`) | Ongoing "Voice dictation is ready" notification, alerts, tips | Yes | Falls back to on-screen messages | [primary] [D-SetupGuide] |
| Battery optimisation exemption | Keep the background service alive | Yes | Home card "Keep Wispr Flow running"; bubble may be killed | [primary] [D-Install], [D-Vivo] |
| OEM extras | Autostart, "never sleeping", lock in recents (Samsung, Xiaomi/Redmi/POCO, vivo, OPPO, OnePlus, Huawei/Honor, Realme, Motorola, Tecno/Infinix/itel) | n/a | Bubble dies in background | [primary] [D-Trouble], [D-Vivo] |

Exact manifest permission names (`RECORD_AUDIO` etc.) are my mapping from the user-facing names; the manifest was not inspected. [inference]

**What the accessibility service reads, per Wispr:** "on-screen text, text-field layout, app/website names and URLs, limited text-box contents, and input-field types". It "does not ask to control gestures on your behalf or to filter your key presses". [primary] [D-PlayPerm]

**Play disclosure:** the listing says the app does "NOT use the Accessibility Service to collect, store, or share any personal data from other apps when dictation is not active", and justifies the service because Android has no "standard API for third-party apps to detect text field focus or insert text into other apps". [primary] [Play]

**The shortcut toggle.** Android offers a separate "Wispr Flow shortcut" toggle next to the main service. Setup cannot advance while it is on; the older flow showed an error titled "Oops, something isn't right." [primary] [D-SetupGuide]; [secondary] [FG]

**Google Play prompts.** Play periodically asks users to review apps with accessibility access. Wispr says it cannot turn these off. [primary] [D-PlayPerm]

---

## 5. The Flow Bubble in detail

### 5.1 When it appears and disappears

- **Default rule:** a focused, editable text field **and** the on-screen keyboard visible. "The bubble appears as the keyboard opens and hides as it starts closing." [primary] [D-Trouble]
- **Keyboard-free option:** a Settings switch removes the keyboard requirement so a focused editable field alone reveals the bubble. I could not find the switch's label. [primary] [D-Trouble], [D-NotifReply]
- **During a dictation** (starting, recording, processing) closing the keyboard or leaving the field does not hide it. [primary] [D-Setup]
- **Hidden in:** password, PIN, numeric and phone-number fields, including custom fields the app marks as password. [primary] [D-Limits]
- **Hidden app-wide in:** password managers and a Wispr-maintained list of banking, payment, wallet and fintech apps (see 5.8). [primary] [D-Banking]
- **Exceptions:** inline notification reply boxes and browser address bars show the bubble even where field type would normally suppress it. Docs warn not to dictate passwords or 2FA codes there. [primary] [D-NotifReply]
- **Known non-working surfaces:** launcher search, Settings search, system quick-search, in-call/dialer screens; Chrome's address bar can reject text even when the bubble shows. [primary] [D-Paste], [D-NotifReply]
- **Apps with custom input systems** "may not yet be supported". [primary] [W-Android]

### 5.2 Gestures

| Gesture | Result | Tag / source |
|---|---|---|
| Tap | Start a latched ("hands-free") recording. A checkmark stops and submits. | [primary] [D-First], [D-HandsFree] |
| Press and hold | Push-to-talk; release stops and submits. No Done button is shown during a hold. | [primary] [D-First] |
| X (cancel) | Tap-started: cancels recording or transcription immediately and returns to idle. Hold-started: Cancel appears about 3 seconds into transcription *(the 3-second figure was not re-located in the second pass; unverified)*. | [primary] [D-First] |
| Drag | Moves the bubble; it snaps to the nearest left or right edge. Dragging a shrunken bubble does not expand it. Dragging while dictating is allowed. | [primary] [D-Setup], [D-Trouble] |
| Slow drag to bottom centre | Snooze target appears; release over it to snooze. A quick flick will not show the target. | [primary] [D-Snooze] |
| Shake phone twice | Ends snooze early (see 5.6). | [primary] [D-Snooze] |
| Repeated taps / holds | Reported as needing at least half a second between them, with faster repeats ignored silently. *(Unverified in second pass: the only "half a second" rule the re-search found is in the desktop first-dictation article, about hotkey taps, so this may be a desktop rule misattributed to Android. Do not use as a parity number.)* | [primary] [D-First] (uncertain) |

There is no double-tap, swipe, long-press menu, or voice trigger on the bubble. [primary] [D-Mic], [D-HandsFree] No hardware-button trigger exists. [secondary] [FG-model]

The exact hold-detection threshold is not documented. [inference]

### 5.3 What the bubble shows

| State | Behaviour | Tag / source |
|---|---|---|
| Idle (full) | Wispr icon; tappable | [primary] [D-First] |
| Idle (shrunken) | Compact icon, or a dot if "Shrink to a dot" is on | [primary] [D-Bubble] |
| Recording | Start sound, live waveform, checkmark and X. Taps on the bubble body are ignored; only the on-bubble buttons respond. | [secondary] [FG]; [primary] [D-First] |
| Processing | Done unavailable; only Cancel remains | [primary] [D-First] |
| Slow | Toast "Taking longer than usual. Your audio is saved in the app." | [primary] [D-Slow] |
| Transcription failed | "Failed to transcribe. Saved in the app." Retry button on the bubble; tapping the Wispr icon instead starts a new dictation | [primary] [D-Slow], [D-First] |
| Insertion failed | Text copied to clipboard and saved to Home; "Text copied to clipboard" notification; Paste action on the bubble; a Copy button beside the bubble for about 5 seconds when insertion cannot be confirmed | [primary] [D-Insert], [D-Paste], [D-Retry] |
| Offline | Bubble turns grey; tap and hold blocked; "No internet. Try again later" | [primary] [D-Limits], [D-Slow] |
| Reconnecting | Spinner; not tappable; snooze unavailable. TalkBack: "Flow Bubble is reconnecting. Dictation paused." | [primary] [D-Trouble], [D-A11y] |
| Accessibility revoked | Warning triangle; tap opens the repair screen | [primary] [D-Reverify] |
| Stopped responding | Retry icon; tap to reconnect | [primary] [D-Trouble] |
| Word limit | Notice or upgrade sheet in place of a recording (see 13) | [primary] [D-Plans] |
| Session near limit | One heavy vibration and a message at about 4 minutes | [primary] [D-Session] |

Recording, processing, errors and repair all restore a shrunken bubble to full size. [primary] [D-Bubble]

### 5.4 Position

- Default dock is the right edge. [primary] [D-Snooze]
- Free vertical placement; horizontal snaps to left or right edge. [primary] [D-Setup]
- Vertical position is preserved across rotation; landscape and reverse-landscape are handled, including navigation bars and display cutouts. [primary] [D-Trouble]
- After a snooze the bubble returns to the default right-edge position, **not** where the user left it. [primary] [D-Snooze]
- No per-app position memory is documented. [inference]

### 5.5 Size, opacity, shrink

All under side drawer → Settings. [primary] [D-Bubble]

| Setting | Options | Default | Tag / source |
|---|---|---|---|
| Flow Bubble Size | Slider with four unnamed stops: 0.7×, 0.85×, 1.0×, 1.15×; live preview; Reset (restores only the default size, not shrink settings or opacity) | **0.85×** (second stop) per the current customisation article as extracted in Dec 2026; an older extract said 1.0×. *(corrected in second pass: previously "unresolved")* | [primary] [D-Bubble], [D-Mic], [D-FirstOld] |
| Flow Bubble Opacity | Has its own Reset. Wispr's "What's new" gives the range, 20% to 100%; the five steps and the 80% default come only from the June 2026 third-party field guide. *(corrected 2026-12-24, addendum 13)* | 80% per field guide only | [primary] [D-Snooze], [W-WhatsNew]; [secondary] [FG] |
| Shrink the bubble when not in use | Master toggle; idle bubble shrinks after 5 seconds | Off | [primary] [D-Bubble] |
| ↳ Shrink to a dot | Idle bubble becomes a dot instead of a compact icon | Off; needs master on | [primary] [D-Bubble] |
| ↳ Shrink the bubble in search fields | Shrinks immediately in in-app search/filter inputs. Browser URL bars do not count. | Off; needs master on | [primary] [D-Bubble] |

A shrunken bubble restores and starts dictation in one tap. Size, opacity and shrink preferences are saved per account on the device. [primary] [D-Bubble], [D-Switch]

### 5.6 Snooze

- **How:** drag slowly to the bottom-centre target and release; vibration confirms. Only possible while idle in a text field. [primary] [D-Snooze]
- **Duration:** 10 minutes, "cannot be customized", ends automatically. [primary] [D-Snooze]
- **While snoozed:** tapping a field or typing does not reveal the bubble. [primary] [D-Snooze]
- **Wake early:** shake the unlocked phone "firmly twice within 1.2 seconds, in any direction", or open the app and tap "End snooze now" on the "Bubble is snoozed" Home card. [primary] [D-Snooze] The help articles disagree on one detail: the troubleshooting article says a text field and keyboard must be open for the shake to bring the bubble back, while the hands-free article says no text field is needed and the bubble reappears at the next focused field. [primary] [D-Trouble], [D-HandsFree]
- **Edge cases:** does not survive a force-stop; shake is blocked inside banking apps; snooze is unavailable while the accessibility repair prompt shows. [primary] [D-Snooze]; [secondary] [FG]
- **Strings (field guide):** "Wispr Flow is snoozed for 10 min. Shake your phone to bring it back." and "Wispr Flow is back!" [secondary] [FG]

### 5.7 Per-app hiding

No user-defined per-app hide list is documented. The only app-level suppression is Wispr's own banking list, and "You cannot edit the restricted-app list." [primary] [D-Banking]

### 5.8 Banking-app detection

- Android only; cannot be turned off. [primary] [D-Banking]
- Covers named apps such as PayPal, Venmo, Cash App, Google Wallet, PhonePe, BHIM, Wise, Revolut, FNB Banking App. The number of apps is unknown: "over 100" is the field guide's figure and no current extract gives a count. *(corrected 2026-12-24, addendum 13)* [primary] [D-Banking]; [secondary] [FG]
- Coverage is per app package, not per bank. Banking websites in browsers are not covered. New apps arrive only with app updates. [primary] [D-Banking]
- Effect: bubble hidden, no field text read, shake-to-unsnooze blocked. Toast: "Flow Bubble is disabled inside banking apps". [primary] [D-Banking], [D-Paste] This does not satisfy the banks that object: they refuse to run while Flow's accessibility service is enabled, whether or not the bubble shows. *(corrected 2026-12-24, addendum 11)*
- A dictation in progress when a banking app opens is stopped and the transcript copied to the clipboard. [secondary] [FG]

### 5.9 Accessibility of the bubble itself

Tested with TalkBack. TalkBack announces bottom-nav tabs and Dictionary controls; Dictionary edit/delete are swipe actions. Known gaps: looping setup videos have no description and a shortcut-error icon is announced only as "Image". [primary] [D-A11y]

---

## 6. Text insertion

1. **Primary path:** the Accessibility Service inserts into the focused field. [primary] [D-Insert]
2. **Verification:** Flow tries to confirm the text landed. Some apps cannot be checked, "so no clipboard notification or copy button may appear even when text is missing". [primary] [D-Insert]
3. **Fallback:** copy to clipboard, save to Home history, show a Paste option and notification. A refused insertion into a sensitive field goes to the clipboard and is hidden from Android's copy preview and keyboard suggestions. [primary] [D-Insert] Platform note *(second pass)*: the mechanism for this is the clip flag `ClipDescription.EXTRA_IS_SENSITIVE`, which the Android source describes as only "a rendering hint" that "does not change clipboard behavior or add additional security". The system copy preview honours it; whether a keyboard hides the clip from its suggestions is up to that keyboard, so "hidden from keyboard suggestions" cannot be guaranteed by any app. [primary] [AOSP-Clip]
4. **No guaranteed retry:** "a stalled app can leave text on the clipboard rather than risk a late duplicate." [primary] [D-Insert]
5. **Wrong-app protection:** Flow says it guards against inserting into the wrong app after an app switch or in split-screen. [primary] [D-Setup]
6. **Snippets:** compatible apps receive formatted text; other apps receive plain text. The July 2026 "What's new" entry said plain text "for now". *(corrected 2026-12-24, addendum 13)* [primary] [D-Snip], [W-WhatsNew]
7. **False failures:** "some apps report a paste failure even though the text landed, and pasting again duplicates it." [primary] [D-Paste]

Text appears only after processing completes; no live streaming transcript is described anywhere. [inference]

Direct insertion is claimed for WhatsApp, Telegram, Messenger, Instagram, Teams, Signal, Slack, Discord, Snapchat, Google Messages and Gmail. [secondary] [FG]

---

## 7. App structure

### 7.1 Navigation

- **Bottom bar:** Home, Dictionary, Snippets, Style. One article lists only the first three; the Styles article says Style is in the bottom bar. [primary] [D-Nav], [D-Styles]
- **Side drawer (menu button):** profile card, Account, plan details, Settings, Refer a friend, "Upgrade now" (only from the soft limit onward), help/"Still need help?". [primary] [D-Nav], [D-Plans], [D-Account]

### 7.2 Home

- **Status cards:** "We can't hear you", "Enable Flow bubble on screen", "Flow can't insert text", "Flow Bubble Disabled" (→ "Turn Back On"), "Keep Wispr Flow running", "Bubble is snoozed" (→ "End snooze now"), "Flow isn't responding" (→ "Restart Flow"), "Wispr Flow stopped" (→ "Fix in Settings", which opens a floating guide over Accessibility settings), word-limit cards, "Make Flow sound like you". [primary] [D-Trouble], [D-Plans], [D-Styles]
- **Statistics.** Signing out resets local word count, streak, WPM and apps used. The full Insights page is desktop-only. [primary] [D-Usage]
- **History** grouped by date. Tap a card to copy. The ⋮ menu has Copy, Retry, Report, Delete. Only failed dictations can be retried, and only while their audio still exists. [primary] [D-Retry]
- No in-app editing of a transcript, no search, and no re-insert action are documented for Android. [inference]

### 7.3 Settings found in documentation

| Setting | Notes | Tag / source |
|---|---|---|
| Languages | Add more → Done → Save. At least one required. No Auto-detect. | [primary] [D-Lang] |
| Flow Bubble Size | See 5.5 | [primary] [D-Bubble] |
| Flow Bubble Opacity | See 5.5 | [primary] [D-Snooze] |
| Shrink toggles (3) | See 5.5 | [primary] [D-Bubble] |
| Show bubble without keyboard | Label unverified | [primary] [D-Trouble] |
| DATA & PRIVACY → Improve the model for everyone | On by default for new users; can be locked by an organisation or HIPAA agreement | [primary] [D-Privacy], [D-Install] |
| DATA & PRIVACY → Local data storage | "Where available": normal storage, delete after 24 hours, or no storage. Takes effect immediately with no confirmation; "Never store" wipes existing history. | [primary] [D-Switch], [D-Privacy] |
| Account → Manage plan | Opens Plans; Google Play checkout | [primary] [D-Plans] |
| Account → Sign out | Dialog "Sign out and delete transcripts?" | [primary] [D-Switch] |

"Flow's in-app Settings has no permission toggles"; permissions are managed in Android settings. [primary] [D-PlayPerm]

**Not present as settings on Android:** formatting/cleanup toggle, sound toggle, haptics toggle, microphone picker, snooze duration, session length, hotkeys, theme. [primary] [D-SmartFmt], [D-Mic], [D-Snooze], [D-Session]

---

## 8. AI features on Android

### 8.1 Smart Formatting (auto-edit)

- Always on. "Smart Formatting is always applied on Android, with no toggle." [primary] [D-SmartFmt]
- Removes fillers ("um"), false starts and repetitions "unless they add clear meaning". [primary] [D-SmartFmt]
- **Backtracking:** cue phrases such as "scratch that" or "actually" delete the retracted words. A cue alone is not enough; an unfinished fragment with no replacement stays; ambiguous replacements keep both versions. Play example: "5 pm, no actually 6 pm" becomes "6 pm". [primary] [D-SmartFmt], [Play]
- Spoken punctuation ("comma") becomes symbols; numbers and units are standardised; paragraphs and numbered lists are handled automatically. [primary] [D-SmartFmt], [Play]
- Wispr documents the failure mode itself: it can drop a leading "so", remove deliberate repetition or rewrite a phrase. [primary] [D-SmartFmt]
- The desktop "Auto Cleanup" level control is not on Android. [secondary] [FG-cleanup]

### 8.2 Styles

- Four categories: Personal, Work, Email, Other. Flow assigns apps to categories; no user mapping is documented. [primary] [D-Styles]
- Four styles: **Formal** (caps and punctuation), **Casual** (caps, less punctuation), **Very Casual** (no caps or punctuation; Personal only), **Excited** (more exclamations; Work, Email, Other only). [primary] [D-Styles]
- Defaults: Personal → Casual; Work, Email, Other → Formal. [primary] [D-Styles]
- Changes need Save; apply to new dictations only. [primary] [D-Styles]
- **English only.** "Gen Z is not supported on Android." [primary] [D-Styles], [D-SmartFmt]
- No free-form custom prompt or user-defined style is documented. [inference]

### 8.3 Dictionary

- Add via Dictionary tab → +. 60 characters per word. [primary] [D-Dict]
- **Only the 200 most recently modified words are used for dictation on Android.** [primary] [D-Dict]
- Corrections (misspelling → replacement): Android "uses synced corrections but cannot create them". [primary] [D-Dict]
- No starring, sorting or bulk import. [secondary] [FG-dict]
- A word cannot be both a dictionary entry and a snippet trigger. [primary] [D-Snip]
- Refreshes at sign-in and whenever Dictionary is opened. Team/shared tabs appear for eligible plans. [primary] [D-Dict] The field guide is more specific: on Android only Enterprise ("Business plan") users with active or trialing status see the team filter chips; individual Pro does not unlock them. [secondary] [FG-dict]

### 8.4 Snippets

- Snippets tab → +. Trigger capped at 60 characters ("Snippet is too long (max 60 characters)"); duplicates rejected ("This snippet already exists"). [primary] [D-Snip]
- No expansion cap in the editor, but expansions over 4,000 characters are skipped by sync. [primary] [D-Snip]
- Edit by swiping left-to-right; delete by swiping right-to-left. [secondary] [FG-snip]
- Cached locally; sync at sign-in and when the tab is opened. [primary] [D-Snip]

### 8.5 Context awareness

- **Two stages, not one** *(corrected in second pass)*. (a) An Android help article whose extract shows "last updated March 15, 2026" already says the accessibility permission also enables Context awareness: Flow reads text visible near the active input field at the moment dictation starts, for example to spell an email recipient's name correctly. (b) Around 2026-11-25 the "What's new" page added "Context-Aware Dictation": Flow "now reads the surrounding text in your input field before transcribing", to continue sentences, match tone and avoid repeated words. The first pass dated all Android context awareness to (b). [primary] [D-A11yPerm], [W-WhatsNew]
- Never reads existing text from password, number, phone-number or URL fields; reads nothing in restricted banking apps. [primary] [D-Install], [D-NotifReply], [D-A11yPerm]
- **Off-switch:** the Context Awareness help article documents a Settings → Data and Privacy → "Context awareness" toggle for Mac and Windows only. No Android toggle is documented; the only Android-side control the docs describe is turning off the accessibility service in Android Settings, which also stops text insertion. One third-party guide says the toggle's Android availability is "rolling out"; this is unconfirmed. [primary] [D-Context], [D-A11yPerm]; [secondary] unconfirmed third-party guide

### 8.6 Languages

- "100+ languages". Play names Spanish, French, Chinese, Thai, Hindi and Hinglish. [primary] [Play], [D-Lang]
- **No Auto-detect on Android.** At least one language must be chosen. [primary] [D-Lang], [D-WrongLang]
- One language is detected per dictation, not per word. Some languages (Urdu, Hebrew, Greek, Tamil) cannot be identified from speech and must be selected explicitly. [primary] [D-Lang]
- Mutually exclusive pairs: English / British English, Hindi / Hinglish, Traditional / Simplified Chinese, German / Swiss German. [primary] [D-Lang]
- No quick language switch on the bubble. [primary] [D-Lang]
- **Translation:** no dictate-in-one-language, output-in-another mode is documented for Android dictation. TechCrunch's launch piece mentioned "translation in over 100 languages", which the docs do not support. [primary] [D-Lang], [D-Limits]; [secondary] [TC]

### 8.7 Whisper / quiet speech

Marketing says Flow "works even when you're whispering". There is no whisper-mode setting; the docs' advice is to put the microphone closer to the mouth. [primary] [W-Features], [D-Mic]

---

## 9. Absent on Android

| Feature | Status | Tag / source |
|---|---|---|
| Command Mode / edit by voice | "Available on: Mac, Windows"; paid only | [primary] [D-Cmd] |
| Scratchpad / notes | "It is not yet available on Android" (about Scratchpad). The sentence dates from the launch changelog of 2026-02-23, but a current help article also lists "no Scratch Pad on Android", and September 2026 reviewers still ask for one. *(corrected 2026-12-24, addendum 13)* | [primary] [W-Changelog-Launch]; [primary] help article not named by the extract, probably [D-Mic]; [ReviewsRepo] |
| Notetaker (meetings) | Recording is Mac/Windows; viewing/search adds iOS. Homepage: "On Android, dictation is available now, and Notetaker is coming soon." | [primary] [D-NotetakerRec], [W-Home] |
| Language auto-detect | Not available | [primary] [D-Lang] |
| Cleanup level / off switch | Not available | [primary] [D-SmartFmt] |
| Sound off | "Dictation sounds are always on and cannot be disabled on Android." | [primary] [D-Mic] |
| Microphone picker | None; Android routes input | [primary] [D-MicChoose] |
| Undo / Paste Last Transcript | Documented for Mac and Windows only | [primary] [D-Retry] |
| Insights page | Desktop only | [primary] [D-Usage] |
| Bulk import | Desktop only | [primary] [D-Snip] |
| Create dictionary corrections | Not on Android | [primary] [D-Dict] |
| Delete account in app | No button; support ticket | [primary] [D-Account] |
| Audio file upload | Not documented for Android | [inference] |
| Widget, Quick Settings tile, notification action to start dictation | Nothing in official docs (re-checked in second pass). One third-party blog describes a tile and a widget; no official page does, so it is not relied on. | [inference] |
| Offline dictation | Not available | [primary] [D-Limits] |
| Service-status banners | Desktop only | [secondary] [FG-trouble] |

---

## 10. Audio

- **Input:** whatever Android routes. To change it, "change system routing or disconnect the unwanted device". [primary] [D-MicChoose]
- **Bluetooth:** works, but docs call it "less reliable" and recommend built-in or wired mics; earbuds "compress audio and can miss the start of what you say". [primary] [D-MicChoose], [D-Mic]
- **Device change mid-session:** sources conflict. One guide says connecting or removing an audio device stops recording; the Android microphone article says Flow "keeps recording from Android's chosen input without restarting" and only stops, offering Insert, if the active mic disappears. *(corrected 2026-12-24, addendum 13)* [primary] [D-Mic], [D-MicChoose]
- **Hearing aids:** the field guide says that on Android 16 Flow "supports switching to your hearing aid's microphone during dictation"; current docs only say to confirm the hearing aid is connected. *(Unverified in second pass: no official Wispr text was found for this, and the Android 16 platform feature reported in the press is a switch between hearing-aid and phone microphones for voice calls with LE Audio hearing aids, not for dictation apps.)* [secondary] [FG-audio], [AA-HearingAids]; [primary] [D-MicChoose]
- **No "mute music" toggle.** [secondary] [FG-audio]
- **Sounds:** start/stop sounds cannot be disabled. [primary] [D-Mic]

---

## 11. Offline and error behaviour

- Starting offline is blocked: grey bubble, "No internet. Try again later", nothing recorded. [primary] [D-Slow]
- A mid-dictation drop keeps the audio: "Taking longer than usual. Your audio is saved in the app." [primary] [D-Slow]
- Failure: "Failed to transcribe. Saved in the app." Retry from the bubble or the history card; retry is unavailable offline. [primary] [D-Retry]
- Retry errors: "Retry failed. Audio file not found." / "This recording is too long to transcribe again". [primary] [D-Retry]
- A successful retry updates the card in place and does **not** paste; the user copies and pastes manually. [primary] [D-Retry]

---

## 12. Account, sync, privacy and data

- **Account required.** [primary] [D-Install]
- **Syncs:** dictionary, snippets, styles, "Improve the model for everyone", dictation cloud-storage setting, plan. [primary] [D-Sync]
- **Per account on this device:** languages, bubble size and opacity. [primary] [D-Switch]
- **Never syncs to other devices:** dictation history and audio. They are excluded from Google cloud backup and device-to-device transfer; a new phone starts empty. [primary] [D-Retry], [D-Sync] Nuance *(second pass)*: "device-local" describes what the user can get back, not what leaves the phone. One help-center extract says Android uploads history metadata, and uploads transcript text and audio only with consent and when sharing is enabled; local deletion does not remove copies Wispr already holds. [primary] [D-Privacy] (extract)
- **History capacity** scales with free space: 100,000 entries at ≥1 GB, 50,000 at 500 MB–1 GB, 25,000 below 500 MB. [primary] [D-Retry]
- **Sign-out** deletes all local transcripts and attempts to delete audio ("some audio files may remain"). Signing in as a different account wipes the previous account's history. [primary] [D-Switch]
- **Data sharing:** "Improve the model for everyone" controls whether dictation text is kept on Wispr's servers. Reported dictations are always kept and may be used for training. [primary] [D-Install]
- **Processing is cloud-side.** Wispr's own material says the Canto-2 model runs in Wispr's cloud, and dictation needs an internet connection. [primary] [W-Canto2], [D-Limits]; [secondary] [MTE]
- **Play Data safety** *(unverified in second pass)*: the first pass read, in a search extract of the Play listing, that data "may be shared with third parties" in categories including personal and financial info, that data is encrypted in transit, and that deletion can be requested. The second pass could not re-locate the Data safety section at all, so the categories are not confirmed. Note also that this section is the developer's self-declaration in Google's standard categories ("financial info" commonly covers purchase history); it is not evidence of any specific data practice and should not be cited as such without reading the live listing. Wispr separately publishes a subprocessor list and states that its third-party AI providers do not train on customer data. [primary] [Play] (unconfirmed extract), [W-Security]
- **Support attachments:** PNG, JPEG, BMP or WebP, one file, 10 MB. [secondary] [FG-trouble]

---

## 13. Pricing and limits on Android

### 13.1 Plans (US list prices)

| Plan | Price | What it adds | Tag / source |
|---|---|---|---|
| Free (Basic) | $0 | Limited dictation; dictionary, snippets, styles, languages | [primary] [D-PlanTable] |
| Pro | $15/user/month or $144/user/year ($12/month) | Unlimited dictation, unlimited Notetaker history, early access, priority support | [primary] [D-PlanTable] |
| Growth | $23/mo or $216/yr dictation only; $33/mo or $312/yr with Notetaker | SAML SSO, multiple domains, admin controls | [primary] [D-PlanTable] |
| Enterprise | Custom | Premium support, CSM | [primary] [D-PlanTable] |

Prices are set per currency in 24 currencies. [primary] [D-PlanTable] Second-pass check: Wispr's billing FAQ and pricing page agree on Pro at $15 monthly or $12/month billed annually ($144/year, "saves 20%"), and the business page shows Growth at $23 (limited seat) and $33 (full seat) per month, $18 and $26 on annual billing ($216 and $312 a year). Some trackers list only the annual-equivalent figures ($12, $18), which is why sources appear to disagree. These are web list prices; the price shown in Google Play checkout was not seen.

On Android, Pro's practical value is the removal of the word cap: every Android feature surface is in Free, and the Pro-gated features (Command Mode, Notetaker) are not on Android. [inference]

### 13.2 Weekly word limit (Free)

| Stage | Default | Behaviour | Tag / source |
|---|---|---|---|
| Warning | 800 words | "Flow will slow down once you reach your limit." | [primary] [D-Plans] |
| Soft limit | 1,000 | Dictation is slowed but continues. A notice takes the place of one bubble press per week. Drawer shows "Upgrade now". | [primary] [D-Plans] |
| Hard cap | 1,500 | "No words remaining" / "Upgrade to continue using Flow." Every press blocked. Card cannot be dismissed. A dictation in progress is never interrupted. | [primary] [D-Plans] |

- Android and iOS allowances are **pooled** across the user's phones (wording as extracted); desktop is listed separately at 2,000 (slow-down) / 5,000 (block). [primary] [D-FreeLimit], [D-PlanPage] The first pass also recorded "iOS alone is listed at 550 / 750". Second pass: a third-party pricing tracker reports that a help-centre page published 2026-10-23 cut the iPhone allowance to 550 words a week while listing Android at 1,000 / 1,500; the 750 figure was not seen, and other pages still say about 1,000 on iPhone. How a 550-word iPhone allowance and a 1,000-word Android allowance combine in a "pooled" count is not explained anywhere I could find. *(Partially confirmed; the iOS numbers are not needed for Android parity.)* [secondary] [UsagePricing]
- Fixed weekly window shared by everyone; no rollover. [primary] [D-FreeLimit] The window resets Sunday 23:45 UTC. "Sunday, 12 a.m. PT" is a label the desktop app may show; the UTC schedule governs. *(corrected 2026-12-24, addendum 13)*
- "Allowances vary by platform and account", even between Free accounts. [primary] [D-FreeLimit]
- **The app shows a stage, not a number.** The Android Plan-page help article (as extracted) says Android shows which stage you are in rather than a word count, and a help-center table gives the Android limit only as "Shown in the app". The public pricing page has said only "Limited weekly use" for mobile since late October 2026. So 800 / 1,000 / 1,500 are documented defaults, not something a user can see or rely on. [primary] [D-PlanPage]; [secondary] [PricingSaaS] *(added in second pass)*
- An older Android page lists 2,500 / 3,000. [primary] [D-Plans]

### 13.3 Buying and trials

- Path: Upgrade now → Explore plan → choose plan → Google Play checkout. Recognition can lag "several minutes". Cancel opens Play. [primary] [D-Plans]
- **Trial on sign-up: assume present.** The docs say Android sign-ups get none by default, but reviewers describe a two-week or 14-day trial (2026-05-01, 05-12, 09-28; [ReviewsRepo]). *(corrected 2026-12-24, addendum 13)* Referred accounts get a 30-day Pro trial. [primary] [D-Trial], [D-Refer]
- Referral credit is not earned by Google Play subscribers. [primary] [D-Refer]
- A 40% accessibility discount was seen once in a first-pass search extract of the Play listing. The second pass found no evidence for it anywhere. *(Unverified; treat as not established.)* [unconfirmed extract]

### 13.4 Session length

- Cap: about 5 minutes; "cannot be changed or disabled, and there is no remaining-time display". [primary] [D-Session]
- Warning with one heavy vibration at about 4:00 (one article says 3:59); auto stop-and-submit at about 5:00 (4:59). Audio is transcribed, not discarded. [primary] [D-Session], [D-HandsFree]
- Warning string: "1 minute left before you reach the 5-minute limit." (field guide; the same string appears in second-pass extracts of the official session-limit article) [secondary] [FG-model]; [primary] [D-Session]
- Desktop allows 20 minutes. [primary] [D-Session20]

---

## 14. Notifications

| Notification / channel | Purpose | Tag / source |
|---|---|---|
| Ongoing: "Voice dictation is ready" | Keeps background service alive; docs say keep enabled | [primary] [D-SetupGuide] |
| "Accessibility Status" channel | "Wispr Flow needs attention" — "Re-enable accessibility for Wispr Flow to keep working." | [primary] [D-PlayPerm], [D-Notif] |
| "Weekly word limit and subscription updates" | Word-limit alerts | [primary] [D-Notif] |
| "App Feedback" | "Enjoying Flow?" review prompt | [primary] [D-Review] |
| "Session Limits" | "Session ended" alert (one extract names this channel; others do not, and addendum 13 did not re-find it, so treat it as unconfirmed *(corrected 2026-12-24, addendum 13)*) | [primary] [D-Session] |
| "Text copied to clipboard" | Insertion fallback; tapping opens the app | [primary] [D-Paste] |
| Tips and getting-started reminders | Marketing/onboarding | [primary] [D-SetupGuide] |

**Review prompt rules:** only after at least 3 successful dictations and at least 500 words (the second-pass extract reads "that day"; the first pass read "500+ total words" and "on a day with no failed dictation", which was not re-confirmed); at most one notification and one automatic dialog per app version per installation. Per the help article, the way to stop it is to open the "Enjoying Flow?" dialog (for example from the notification) and dismiss it, rate, or send feedback; the first pass read this as stopping both the notification and the dialog permanently. Muting the "App Feedback" notification category alone does not stop the in-app dialog. [primary] [D-Review]

---

## 15. Reliability and recovery

- **OEM battery management is the top documented cause of a missing bubble.** Fix paths are OEM-specific (Samsung "Never sleeping apps" + Unrestricted; Xiaomi autostart + "No restrictions" + lock in recents; vivo needs three separate steps). [primary] [D-Trouble], [D-Vivo]
- Clearing Flow from Recents on Xiaomi/Redmi/POCO or OnePlus fully stops it. [primary] [D-Trouble]
- After a **force stop** there is no restart, notification or bubble until the user reopens Flow or reboots. [primary] [D-Reverify] Platform note *(second pass, read in source)*: on Android 14 to 16 the system's force-stop handler also removes the stopped package's services from the enabled-accessibility-services setting. So after a force stop (Settings, an OEM task killer, or a "cleaner" app) the accessibility grant itself is normally gone and must be given again by the user; reopening the app is not enough on stock behaviour, and no app can prevent or undo this. This applies equally to Just Talk. [primary] [AOSP-AMS]
- Wispr's docs say some phone makers' software can switch accessibility off without notice; Flow cannot re-grant it. [primary] [D-Reverify], [D-First]
- "Restart Flow" can take about a minute. [primary] [D-Trouble]
- Starts on boot when accessibility is granted. [secondary] [FG]
- A mic-permission-revoked crash loop on Android 14+ was fixed. [secondary] [FG-trouble]

---

## 16. Known limitations listed in official docs (consolidated)

1. Internet required; no offline mode. [D-Limits]
2. 5-minute session cap, not configurable, no countdown. [D-Session]
3. Bubble needs the on-screen keyboard by default. [D-Trouble]
4. Hidden in password/PIN/numeric/phone fields and in a fixed list of finance apps. [D-Banking]
5. No Auto-detect language; one language per dictation. [D-Lang]
6. Smart Formatting cannot be turned off and can change meaning. [D-SmartFmt]
7. Styles are English-only and limited to four presets. [D-Styles]
8. Only 200 dictionary words are active. [D-Dict]
9. Sounds cannot be turned off. [D-Mic]
10. No microphone picker; Bluetooth "less reliable". [D-MicChoose]
11. Insertion can fail or be unverifiable; retries not guaranteed; duplicates possible. [D-Insert], [D-Paste]
12. History is device-local, lost on sign-out and on a new phone. [D-Switch], [D-Retry]
13. Tablets and foldables not optimised; Chromebooks and Android Go unsupported; accelerometer required. [D-SysReq]
14. Work-profile installs cannot enable accessibility. [D-Work]
15. Snooze is fixed at 10 minutes and resets bubble position. [D-Snooze]
16. Free tier throttles at 1,000 words/week and blocks at 1,500. [D-Plans]

All [primary].

---

## 17. Review and complaint signals (Android-specific)

This is a thin sample; reports 03 and 04 and addendum 12 cover complaints in depth.

- Fast Company: the bubble "occasionally sticks around a little longer than it should". [secondary] [FC]
- Make Tech Easier (hands-on from the launch period): switching apps mid-session can drop the dictation; "still feels like an early release"; its most common issue was a paste bug where transcription completes but the text is not inserted. [secondary] [MTE]
- Android Police (Dec 2026, one writer's anecdote): "Sometimes Wispr Flow just keeps hanging, forcing me to fall back on manually typing with my thumbs." The writer ties this to the app working only online on patchy mobile data. The first pass also recorded a peak use of about 600 words/week, which was not re-checked. [secondary] [AP-Rambler]
- A Google Play review (2026-09-26, 3★, v2.5.2) is torn between five stars for how well the app works and one star for the price, which it calls "*ridiculously* overpriced"; it says "a one-time, lifetime purchase would be acceptable". The same review asks for the button to "be integrated into a keyboard app". ([open dataset][ReviewsRepo], `79f013b1`) [primary] *(corrected 2026-12-24, addendum 12)*
- G2: one reviewer says the Android bubble breaks roughly "every five to ten minutes" because of Android's security and battery optimisations *(re-confirmed)*. The first pass also quoted "the Android app setup was very hard"; that wording was not re-located, though another G2 reviewer (3.0/5) says Android needed adjustments in developer options and did not work out of the box. G2's pages for this product showed only between 6 and 19 reviews in the extracts seen. [secondary] [G2]
- An independent analysis of 7,007 public store reviews ([open dataset][ReviewsRepo], 4,119 from Google Play, to 2026-10-11) labels 253 Android reviews as bubble complaints; on a full read 93–96 say the bubble disappears and 45 say banking or payment apps refuse to run while Flow is enabled. 512 Android reviews are reliability complaints, 134 of them saying nothing came back or the text was not pasted. 147 Android reviews are privacy complaints, about a third naming the accessibility permission. Labels are LLM-assigned and were hand-checked on 120 reviews. [primary: addendum 12] *(corrected 2026-12-24, addendum 12)*
- In mid-2026 Wispr publicly invited feedback on what was not working and, according to Digital Trends, received more than 700 responses where it had expected about 50. Wispr's changelog (entry dated 9 July 2026, as quoted in coverage) attributed some accuracy complaints to an Auto Cleanup setting that was "too aggressive for some users". *(Reworded in second pass; the month of the invitation, probably June 2026, was not confirmed.)* [secondary] [DT]

---

## 18. Numbered feature inventory (parity checklist)

Tier: **All** = every plan; **Free-capped** = works on Free until the word cap; **Pro** = paid only; **None** = not on Android. Tag: P primary, S secondary, I inference.

### A. Platform and setup

| # | Feature | Exact behaviour on Android (Dec 2026) | Tier | Tag | Source |
|---|---|---|---|---|---|
| 1 | Minimum OS | Android 13+; Android 16 compatible | All | P | [D-SysReq] |
| 2 | Hardware | 6 GB RAM recommended; ~500 MB storage; accelerometer mandatory | All | P | [D-SysReq] |
| 3 | Tablets / foldables | Not officially optimised | All | P | [D-Devices] |
| 4 | Chromebook / Android Go | Not supported | None | P | [D-SysReq] |
| 5 | Work profile | Personal-profile install only | All | P | [D-Work] |
| 6 | Account | Mandatory; Google, Apple, Microsoft, SSO, email | All | P | [D-Install] |
| 7 | Onboarding tutorial | Tap practice, hold practice, optional email/note exercises | All | P | [D-SetupGuide] |
| 8 | Mic permission | Asked on first bubble tap | All | P | [D-Install] |
| 9 | Overlay permission | Mandatory | All | P | [D-Setup] |
| 10 | Accessibility service | Mandatory; consent screen; shortcut toggle must stay off | All | P | [D-SetupGuide] |
| 11 | Battery exemption | Optional; OEM-specific steps | All | P | [D-Install] |
| 12 | Notification permission | Optional | All | P | [D-SetupGuide] |
| 13 | Privacy choice at setup | "Improve the model for everyone" (default) or "Don't share data" | All | P | [D-Install] |
| 14 | Auto-start on boot | Yes when accessibility is granted | All | S | [FG] |

### B. Flow Bubble

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 15 | Appear rule | Focused editable field + on-screen keyboard | All | P | [D-Trouble] |
| 16 | Keyboard-free reveal | Optional Settings switch (label unknown) | All | P | [D-Trouble] |
| 17 | Disappear rule | Hides as keyboard starts closing; stays during an active dictation | All | P | [D-Setup] |
| 18 | Tap to toggle | Tap starts; checkmark stops and submits | Free-capped | P | [D-First] |
| 19 | Hold to talk | Hold records; release submits | Free-capped | P | [D-First] |
| 20 | Cancel | X discards; in hold mode reportedly appears ~3 s into transcription (figure unverified) | All | P | [D-First] |
| 21 | Tap debounce | Reported as ≥0.5 s between repeats; unverified, possibly a desktop rule (see 5.2) | All | P? | [D-First] |
| 22 | Drag / dock | Free vertical; snaps to left or right edge; default right | All | P | [D-Setup] |
| 23 | Rotation | Vertical position preserved; cutouts and nav bars handled | All | P | [D-Trouble] |
| 24 | Size | 4 presets (0.7×, 0.85×, 1.0×, 1.15×), default 0.85×, + Reset | All | P | [D-Bubble] |
| 25 | Opacity | Setting + Reset, 20–100% (official); 5 steps, default 80% (field guide only) *(corrected 2026-12-24, addendum 13)* | All | P/S | [D-Snooze], [W-WhatsNew], [FG] |
| 26 | Shrink when idle | Off by default; shrinks after 5 s | All | P | [D-Bubble] |
| 27 | Shrink to dot | Sub-toggle | All | P | [D-Bubble] |
| 28 | Shrink in search fields | Sub-toggle; immediate | All | P | [D-Bubble] |
| 29 | Snooze | Drag to bottom centre; fixed 10 min; position resets | All | P | [D-Snooze] |
| 30 | Shake to unsnooze | Two firm shakes within 1.2 s, phone unlocked | All | P | [D-Snooze] |
| 31 | End snooze in app | "End snooze now" on Home card | All | P | [D-Snooze] |
| 32 | Recording UI | Sound, waveform, checkmark, X | All | S | [FG] |
| 33 | Processing UI | Cancel only | All | P | [D-First] |
| 34 | Error actions | Retry (transcription), Paste (insertion), Copy button ~5 s | All | P | [D-Retry], [D-Paste] |
| 35 | Offline state | Grey; gestures blocked; toast | All | P | [D-Limits] |
| 36 | Reconnect / repair states | Spinner; warning triangle; retry icon | All | P | [D-Trouble] |
| 37 | Sensitive-field hiding | Password, PIN, numeric, phone | All | P | [D-Limits] |
| 38 | Banking-app hiding | Fixed list; not editable; cannot disable | All | P | [D-Banking] |
| 39 | Notification replies | Bubble works in standard inline reply boxes | All | P | [D-NotifReply] |
| 40 | Browser address bars | Bubble works in Chrome, Firefox, Edge; Chrome may reject text | All | P | [D-NotifReply] |
| 41 | User per-app hide list | Not available | None | P | [D-Banking] |
| 42 | TalkBack | Tested; reconnect announcements | All | P | [D-A11y] |

### C. Dictation engine

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 43 | Session cap | ~5 min; warning ~4 min with vibration; auto-submit | All | P | [D-Session] |
| 44 | Remaining-time display | None | None | P | [D-Session] |
| 45 | Internet | Required | All | P | [D-Limits] |
| 46 | Speech model | Canto-2 in the Americas, rolling out | All | P | [W-Canto2] |
| 47 | Filler removal | Always on | All | P | [D-SmartFmt] |
| 48 | Backtracking | "scratch that", "actually", with replacement | All | P | [D-SmartFmt] |
| 49 | Auto punctuation, lists, numbers | Always on | All | P | [D-SmartFmt], [Play] |
| 50 | Cleanup control | No toggle or levels | None | P | [D-SmartFmt] |
| 51 | Styles | 4 styles × 4 app categories; English only | All | P | [D-Styles] |
| 52 | Custom style / prompt | Not available | None | I | [D-Styles] |
| 53 | Context awareness | Reads text near the active field for name spelling (documented by Mar 2026) and the field's own surrounding text (since ~Nov 2026); no Android toggle documented, only disabling accessibility | All | P | [D-A11yPerm], [W-WhatsNew] |
| 54 | Languages | 100+; manual selection; one per dictation | All | P | [D-Lang] |
| 55 | Auto-detect language | Not available | None | P | [D-Lang] |
| 56 | Hinglish | Selectable; excludes Hindi | All | P | [D-Lang] |
| 57 | Translation | Not documented for Android dictation | None | P | [D-Lang] |
| 58 | Whisper speech | Claimed; no setting | All | P | [W-Features] |
| 59 | Command Mode | Desktop only | None | P | [D-Cmd] |
| 60 | Live streaming text | Not described; text arrives after processing | None | I | [D-First] |

### D. Insertion and recovery

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 61 | Insertion | Accessibility service into focused field | All | P | [D-Insert] |
| 62 | Clipboard fallback | Copy + notification + Paste action + Home entry | All | P | [D-Insert] |
| 63 | Sensitive clipboard | Marked sensitive: hidden from the system copy preview; keyboard suggestions depend on the keyboard honouring the flag | All | P | [D-Insert], [AOSP-Clip] |
| 64 | Wrong-app guard | Protects on app switch / split-screen | All | P | [D-Setup] |
| 65 | Retry failed transcription | Bubble or Home ⋮; needs stored audio; online only | All | P | [D-Retry] |
| 66 | Undo / paste last | Not available | None | P | [D-Retry] |

### E. Personalisation data

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 67 | Dictionary add | + button; 60 chars | All | P | [D-Dict] |
| 68 | Dictionary active set | 200 most recently modified | All | P | [D-Dict] |
| 69 | Dictionary corrections | Applied if synced; cannot create | All | P | [D-Dict] |
| 70 | Dictionary star / sort / import | Not available | None | S | [FG-dict] |
| 71 | Team dictionary | Tabs on eligible team plans (field guide: Enterprise/"Business plan" only on Android, not individual Pro) | Team plans | P/S | [D-Dict], [FG-dict] |
| 72 | Snippets | Trigger ≤60 chars; formatted text in compatible apps, plain text elsewhere *(corrected 2026-12-24, addendum 13)*; >4,000 chars skip sync | All | P | [D-Snip], [W-WhatsNew] |
| 73 | Dictionary/snippet uniqueness | Same word cannot be both | All | P | [D-Snip] |
| 74 | Bulk import | Desktop only | None | P | [D-Snip] |

### F. App, history, notes

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 75 | Home status cards | Mic, overlay, accessibility, disabled, battery, snoozed, not responding, stopped | All | P | [D-Trouble] |
| 76 | Home stats | Words, streak, WPM, apps used (local) | All | P | [D-Usage] |
| 77 | History | By date; tap to copy; ⋮ Copy / Retry / Report / Delete | All | P | [D-Retry] |
| 78 | History capacity | 100k / 50k / 25k entries by free space | All | P | [D-Retry] |
| 79 | History sync / backup | None to other devices or backups (history metadata may still be uploaded; see 12) | None | P | [D-Sync] |
| 80 | History search / edit | Not documented | None | I | [D-Nav] |
| 81 | Local storage option | Normal / 24 h / never ("where available"). December 2026 docs; a reviewer still could not switch local history off on 2026-09-23 *(corrected 2026-12-24, addendum 13)* | All | P | [D-Switch] |
| 82 | Scratchpad / notes | Not available (current help article and September 2026 reviews) *(corrected 2026-12-24, addendum 13)* | None | P | [W-Changelog-Launch], addendum 13 §3.9 |
| 83 | Notetaker | Not available ("coming soon") | None | P | [W-Home] |
| 84 | Insights | Desktop only | None | P | [D-Usage] |
| 85 | Report a transcript | From history ⋮ | All | P | [D-Retry] |
| 86 | Refer a friend | 2.9.0+; Copy / Share Invite, an invite list, and "Remind them" (up to two reminders, a day apart). The referral help article is out of date for Android *(corrected 2026-12-24, addendum 13)* | All | P | [W-WhatsNew] |

### G. Audio

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 87 | Mic selection | None; system routing | None | P | [D-MicChoose] |
| 88 | Bluetooth / wired / USB mics | Work via system routing; Bluetooth "less reliable" | All | P | [D-MicChoose] |
| 89 | Dictation sounds | Always on | All | P | [D-Mic] |
| 90 | Haptics | Session warning, snooze confirm; no toggle | All | P | [D-Session], [D-Snooze] |
| 91 | Hearing-aid mic | Android 16 per field guide only; unverified | All | S | [FG-audio] |

### H. Account, privacy, plan

| # | Feature | Exact behaviour | Tier | Tag | Source |
|---|---|---|---|---|---|
| 92 | Sync | Dictionary, snippets, styles, privacy settings, plan | All | P | [D-Sync] |
| 93 | Model-training toggle | "Improve the model for everyone" | All | P | [D-Privacy] |
| 94 | Sign-out | Deletes local transcripts | All | P | [D-Switch] |
| 95 | Delete account | Support ticket only | All | P | [D-Account] |
| 96 | Free weekly cap | Documented defaults 800 warn / 1,000 throttle / 1,500 block; pooled with iOS; varies by account; app shows a stage, not a count | Free | P | [D-Plans], [D-PlanPage] |
| 97 | Unlimited dictation | Pro $15/mo or $144/yr via Google Play | Pro | P | [D-PlanTable] |
| 98 | Trial | Docs: none by default; reviewers report a two-week trial, so assume present *(corrected 2026-12-24, addendum 13)*. 30 days via referral | — | P | [D-Trial], [ReviewsRepo] |
| 99 | Notifications | Ongoing ready notification + 3 confirmed alert channels; a fourth, "Session Limits", not re-found *(corrected 2026-12-24, addendum 13)* | All | P | [D-Notif] |
| 100 | Review prompt | Gated (≥3 successful dictations, ≥500 words); stopped from its dialog | All | P | [D-Review] |
| 101 | Widget / QS tile / notification action | None found officially | None | I | [D-Setup] |
| 102 | Hardware trigger | None | None | S | [FG-model] |

---

## 19. Documentation contradictions log

| Topic | Version A | Version B | Treated as current |
|---|---|---|---|
| Dictionary, snippets, styles on Android | "not yet available on Android" ([D-FirstOld]) | Available ([D-Dict], [D-Snip], [D-Styles]) | B |
| Language selection | "automatic language detection — there is no language picker" ([D-FirstOld]) | Manual selection, no Auto-detect ([D-Lang]) | B |
| Session limit | "no maximum recording duration" (older FAQ) | ~5 minutes ([D-Session]) | B |
| Warning / cutoff timing | 3:59 / 4:59 ([D-HandsFree]) | ~4:00 / ~5:00 ([D-Session]) | Same thing |
| Free word limits | 2,500 / 3,000 | 1,000 / 1,500 ([D-Plans], [D-FreeLimit]) | B |
| Subscriptions | Web only, no in-app purchase ([FG]; one current help-center extract still said this, article not identified) | Google Play billing ([D-Plans], [D-Fake]) | B |
| Data & Privacy on Android | "does not have a Privacy Mode / Data & Privacy setting" | DATA & PRIVACY section exists ([D-Privacy]) | B |
| Accessibility skippable | Can skip and enable later | No skip ([D-SetupGuide]) | B |
| Cancel in hold mode | X returns to idle "while transcription finishes in the background" ([D-FirstOld]) | X discards ([D-First]) | B |
| Default bubble size | 1.0× | "second-smallest preset" = 0.85× ([D-Bubble], Dec 2026 extract: "0.85× (default, second stop)") | B (resolved in second pass) |
| Work profiles | "Flow works on Android work profiles" ([FG], June 2026) | Personal-profile install only ([D-Work]; consistent with Android source [AOSP-AMS]) | B |
| Shake to end snooze | Needs a text field and keyboard open ([D-Trouble]) | No text field needed; bubble returns at next focused field ([D-HandsFree]) | Unresolved |
| Weekly reset time | "UTC schedule" (first-pass reading of [D-FreeLimit]); Sunday 23:45 UTC (third-party table) | Sunday 12 a.m. Pacific (older Wispr article) | Resolved: Sunday 23:45 UTC; "12 a.m. PT" is a desktop label *(corrected 2026-12-24, addendum 13)* |
| Session limit (stale FAQ) | 6 minutes with warning at 5 (older general FAQ, platform unclear) | ~5 minutes with warning at ~4 ([D-Session]) | B |
| Free-limit visibility | Numeric 1,000 / 1,500 in help articles ([D-Trial], [D-FreeLimit]) | "Shown in the app", stage only, no number ([D-PlanPage]); pricing page "Limited weekly use" | Both: numbers are defaults, UI shows no number |
| Context awareness on Android (timing) | Not at launch ([TC], [W-Android]) | Described by 2026-03-15 ([D-A11yPerm]); in-field reading added ~2026-11-25 ([W-WhatsNew]) | Two stages |
| Tablets / foldables / Chromebooks | Supported ([FG]) | Not optimised / unsupported ([D-SysReq]) | B |
| Sign-out | Deletes only transcripts ([FG]) | Also clears device dictionary, snippets, styles ([D-Sync]) | B |
| Context awareness | Mac/Windows/Linux only ([D-Context]) | Android reads surrounding text ([W-WhatsNew]) | B |
| Bottom bar | Home, Dictionary, Snippets ([D-Nav]) | plus Style ([D-Styles]) | Four tabs |
| Minimum OS | "Android 12 and later" in one aside ([D-NotifReply]) | Android 13 ([D-SysReq]) | B |

---

## 20. Design implications for Just Talk

Each item names the Wispr Flow constraint it answers.

**Entry points**

1. **More than one way in.** Flow's only trigger is the bubble (#101, #102). Offer bubble, Quick Settings tile, home/lock-screen widget, notification action, and an optional voice key via a lightweight IME, so a killed overlay never means no dictation.
2. **Keyboard-independent by default.** Flow hides without the soft keyboard unless an optional switch is set (#15, #16). Make "show when a field is focused" the default and support hardware keyboards, DeX and tablets as first-class.
3. **Dictate with no field focused.** Flow has no Scratchpad on Android (#82). Provide a capture surface that saves to notes and can be sent anywhere later.

**Bubble customisation**

4. **Remappable gestures.** Flow fixes tap = toggle and hold = talk (#18, #19). Let users assign tap, hold, double-tap and swipe directions to actions such as cancel, switch language, switch mode, re-insert last.
5. **Continuous size and opacity, plus theming.** Flow has four sizes and, per the field guide, five opacity steps (#24, #25).
6. **Position memory.** Flow resets to the right edge after snooze and has no per-app position (#22, #29). Remember position globally and per app.
7. **Configurable snooze and hide rules.** Flow's snooze is fixed at 10 minutes (#29). Offer durations, "until I switch apps", and auto-hide in full-screen video, games, camera and landscape.
8. **User-editable per-app rules.** Flow has a fixed, unpublished banking list and no user list (#38, #41). Ship a sensible default sensitive-app list that the user can see, extend and override, with per-app mode, language and style. This is a privacy and annoyance control; it does not make banking apps accept an enabled accessibility service, for which only switching the service off works. *(corrected 2026-12-24, addendum 11)*
9. **Remove the accelerometer dependency.** Flow blocks install without one (#2). Never make a gesture a hard requirement.

**Dictation**

10. **No fixed session cap; show a timer.** Flow stops at 5 minutes with no countdown (#43, #44). Stream long sessions in chunks and show elapsed time.
11. **Offline capability.** Flow blocks offline starts (#45). Provide an on-device model and/or record-now-transcribe-later with automatic insertion.
12. **Language auto-detect and one-gesture switching.** Flow has neither on Android (#54, #55).
13. **User-controlled cleanup.** Wispr's own docs say the always-on clean-up can change wording (#50). Offer verbatim, light, standard and heavy levels, per app, with the raw transcript always retained and a one-tap "show original".
14. **Custom styles.** Flow has four presets in English only (#51, #52). Allow user-written instructions per app or category, in any language.
15. **Voice editing on Android.** Command Mode is desktop-only (#59). Support "select and transform" and spoken edits on the phone.
16. **Translation mode** as an explicit output option (#57).
17. **Live feedback.** Flow shows nothing until processing ends (#60). Consider a streaming preview.

**Insertion and history**

18. **Never lose text.** Flow's fallback is a clipboard copy and a notification, with possible duplicates (#62). Keep a persistent "last result" on the bubble with re-insert, copy and undo (#66).
19. **Searchable, editable, exportable history** with optional encrypted backup. Flow's history is device-local, unsearchable in the docs, and wiped on sign-out (#77–#80, #94).
20. **Retry any dictation**, not just failures, with a different mode or style (#65).

**Personalisation data**

21. **Uncapped dictionary with on-device correction rules and import/export.** Flow uses only 200 words and cannot create corrections on Android (#68–#70, #74).
22. **Rich snippets** with variables and import/export (#72).

**Audio**

23. **Mic picker, sound and haptic toggles, Bluetooth handling.** Flow has none of these controls (#87, #89, #90).

**Trust and reliability**

24. **Reliability dashboard.** Flow spreads recovery over eight Home cards and several notification channels (#75). Provide one health screen with OEM-specific deep links, a self-test, and plain-language status. The health check must treat "accessibility grant removed" as an expected state, because Android itself removes the grant on every force stop (section 15).
25. **Minimise accessibility dependence and explain it.** 147 Android reviews in the open dataset are privacy complaints, about a third of them naming the accessibility permission (section 17) *(corrected 2026-12-24, addendum 12)*, and Google Play itself periodically prompts users to review apps holding accessibility access. Offer a mode that works without the accessibility service (IME or share-based), and a visible log of when screen content was read.
26. **Context reading as a clear toggle**, global and per app. Flow has no documented Android switch (#53).
27. **No account required for local use; in-app account deletion and data export** (#6, #95).
28. **Tablets, foldables, Chromebooks and work profiles** as supported targets (#3–#5).

**Commercial**

29. **No throttling.** Flow slows dictation at 1,000 words and blocks at 1,500, with a count shared across phones (#96). If there is a limit, show an exact meter and never degrade speed.
30. **Quiet by default.** Flow uses review prompts, tips notifications and upgrade sheets on the bubble (#99, #100). Keep the bubble free of upsell.

---

## 21. Open questions / could not verify

1. **Nothing was verified on a device or by reading full primary pages.** Every UI string and number should be spot-checked against the live app before being used as a parity test.
2. The **label and location** of the "show bubble without keyboard" switch.
3. The exact **opacity steps** in the current build (field guide only; the 20–100% range is official). Default bubble size is 0.85× per the current help article (resolved in second pass), still to be confirmed on a device. *(corrected 2026-12-24, addendum 13)*
4. Whether **Style** is a fourth bottom tab in the current build, and the full **drawer and Settings item list** in order.
5. Whether Android has a **context-awareness off switch**. Second pass: none is documented for Android (the documented toggle is Mac/Windows; one third-party guide says Android is "rolling out"); needs a device check.
6. Whether the **Local data storage** options appear for all accounts ("where available").
7. The exact **Google Play Data safety** category list and the "What's new" text for 2.9.0+.
8. Current **Play rating and install count** (third-party snapshots disagree: 4.7 from 11,759 in ~Oct vs 4.6 from 18,000+ in Nov 2026).
9. The **date the free unlimited period ended** (a pricing-page tracker puts the public change in the week of 2026-09-21; in-app enforcement date unknown) and the date Google Play billing went live (still unknown).
10. Whether the **weekly usage is shown as a number or only a stage**. Second pass: the Android Plan-page article says a stage only; to be confirmed on a device.
11. The **hold-detection threshold** and whether a latched recording survives an app switch.
12. Whether **snippet voice expansion** works reliably today and whether **Hinglish/translation** claims hold.
13. The real bubble visuals (shape, colours, animation) — no screenshots could be viewed.
14. The **40% accessibility discount** (no evidence found in second pass) and other discount terms on Android, including whether the Google Play price matches the $15 / $144 web price.
15. Whether any **widget or Quick Settings tile** exists; official docs do not mention one, and the one blog describing them is uncorroborated.
16. The Fast Company, 9to5Google, Android Police, MakeUseOf and Make Tech Easier articles were seen only as extracts; quotes are as reported there.

---

## Sources

**Wispr help center (docs.wisprflow.ai), as indexed Dec 2026**

[D-Collection]: https://docs.wisprflow.ai/collections/7190508483-android
[D-Setup]: https://docs.wisprflow.ai/articles/8858845757-setup-wispr-flow-on-android-android-settings
[D-Install]: https://docs.wisprflow.ai/articles/2809924024-android-download-installation-guide
[D-SetupGuide]: https://docs.wisprflow.ai/articles/3152211871-setup-guide
[D-First]: https://docs.wisprflow.ai/articles/5906198129-starting-your-first-dictation-on-android
[D-FirstOld]: https://docs.wisprflow.ai/articles/2296441257-starting-your-first-dictation-on-android
[D-SysReq]: https://docs.wisprflow.ai/articles/6344532666-android-system-requirements
[D-Devices]: https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements
[D-Bubble]: https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android
[D-Snooze]: https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble
[D-Trouble]: https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing
[D-Banking]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[D-Insert]: https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack
[D-NotifReply]: https://docs.wisprflow.ai/articles/5090227041-dictating-in-notification-reply-boxes-and-browser-address-bars
[D-Session]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[D-Session20]: https://docs.wisprflow.ai/articles/4841123325-longer-dictation-sessions-now-up-to-20-minutes
[D-Plans]: https://docs.wisprflow.ai/articles/4877130308-plans-upgrades-and-word-limits-on-android
[D-FreeLimit]: https://docs.wisprflow.ai/articles/4760791189-free-tier-weekly-word-cap-and-bonus-words-remove-desktop-trial-experiment
[D-PlanTable]: https://docs.wisprflow.ai/articles/9559327591-flow-plans-and-what-s-included
[D-Trial]: https://docs.wisprflow.ai/articles/7140488640-trial-end-value-summary-in-wispr-flow
[D-Refer]: https://docs.wisprflow.ai/articles/6496688316-how-to-find-your-referral-link
[D-SmartFmt]: https://docs.wisprflow.ai/articles/6568835559-why-wispr-flow-sometimes-removes-or-changes-words-on-android-smart-formatting
[D-Review]: https://docs.wisprflow.ai/articles/3403001819-the-rate-wispr-flow-notification-on-android-how-it-works-and-how-to-stop-it
[D-Work]: https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles
[D-Vivo]: https://docs.wisprflow.ai/articles/8718704523-keep-wispr-flow-running-on-your-vivo-phone
[D-Switch]: https://docs.wisprflow.ai/articles/1846165703-switching-accounts-on-android
[D-Fake]: https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow
[D-PlayPerm]: https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions
[D-Reverify]: https://docs.wisprflow.ai/articles/5510622673-re-verify-wispr-flow-permissions-after-updating
[D-HandsFree]: https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free
[D-Mic]: https://docs.wisprflow.ai/articles/9192039587-using-wispr-flow-discreetly-microphone-guide
[D-MicChoose]: https://docs.wisprflow.ai/articles/8884408990-connect-and-set-up-external-audio-devices
[D-Sync]: https://docs.wisprflow.ai/articles/5284722493-sync-flow-across-your-devices
[D-Dict]: https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary
[D-Snip]: https://docs.wisprflow.ai/articles/5784437944-create-and-use-snippets
[D-Styles]: https://docs.wisprflow.ai/articles/2368263928-how-to-setup-flow-styles
[D-Lang]: https://docs.wisprflow.ai/articles/3191899797-use-flow-with-multiple-languages
[D-WrongLang]: https://docs.wisprflow.ai/articles/5899191431-flow-is-transcribing-in-the-wrong-language
[D-Nav]: https://docs.wisprflow.ai/articles/5096240724-navigating-the-wispr-flow-app-desktop-ios-and-android
[D-Privacy]: https://docs.wisprflow.ai/articles/9609615338-private-cloud-sync-and-data-sharing-preferences-in-wispr-flow
[D-Retry]: https://docs.wisprflow.ai/articles/2503460374-retry-failed-transcriptions
[D-Slow]: https://docs.wisprflow.ai/articles/4984532368-fix-taking-longer-than-usual-and-transcription-errors
[D-Paste]: https://docs.wisprflow.ai/articles/7971211038-fix-text-not-pasting-after-dictation
[D-Limits]: https://docs.wisprflow.ai/articles/4048537120-what-to-expect-from-flow-accuracy-and-known-limitations
[D-Context]: https://docs.wisprflow.ai/articles/4678293671-feature-context-awareness
[D-Cmd]: https://docs.wisprflow.ai/articles/4816967992-how-to-use-command-mode
[D-Account]: https://docs.wisprflow.ai/articles/7339517111-manage-your-flow-account
[D-A11y]: https://docs.wisprflow.ai/articles/3941699399-keyboard-and-screen-reader-accessibility-in-wispr-flow
[D-Notif]: https://docs.wisprflow.ai/articles/2250194357-customize-notification-preferences-by-category
[D-Usage]: https://docs.wisprflow.ai/articles/8760230576-your-usage-tab-track-your-dictation-stats-in-wispr-flow
[D-NotetakerRec]: https://docs.wisprflow.ai/articles/9238501024-recording-a-meeting-with-notetaker-beta
[D-A11yPerm]: https://docs.wisprflow.ai/articles/7669452251-accessibility-permission-on-android
[D-PlanPage]: https://docs.wisprflow.ai/articles/2196559107-the-plan-page-on-wispr-flow-for-android-upgrade-manage-and-troubleshoot
[D-LimitReset]: https://docs.wisprflow.ai/articles/3715544288-weekly-word-limit-not-resetting-troubleshooting-guide
[D-BillingFAQ]: https://docs.wisprflow.ai/faqs/billing

- Android collection: [D-Collection] · Setup: [D-Setup], [D-Install], [D-SetupGuide] · First dictation: [D-First] (newer), [D-FirstOld] (older)
- Requirements: [D-SysReq], [D-Devices] · Bubble: [D-Bubble], [D-Snooze], [D-Trouble], [D-Banking], [D-NotifReply]
- Insertion and recovery: [D-Insert], [D-Paste], [D-Retry], [D-Slow] · Limits: [D-Session], [D-Session20], [D-Limits]
- Plans: [D-Plans], [D-FreeLimit], [D-PlanTable], [D-Trial], [D-Refer]
- Features: [D-SmartFmt], [D-Styles], [D-Dict], [D-Snip], [D-Lang], [D-WrongLang], [D-Context], [D-Cmd], [D-HandsFree], [D-NotetakerRec]
- Audio: [D-Mic], [D-MicChoose] · Account and privacy: [D-Sync], [D-Switch], [D-Privacy], [D-Account], [D-Work]
- Other: [D-Nav], [D-A11y], [D-Notif], [D-Usage], [D-Review], [D-Fake], [D-PlayPerm], [D-Reverify], [D-Vivo]
- Added in second pass: [D-A11yPerm] (context awareness on Android, extract dated 2026-03-15), [D-PlanPage] (Google Play billing, stage-only usage display), [D-LimitReset], [D-BillingFAQ]. The first-pass URL for [D-Plans] could not be re-located by search; [D-PlanPage] and [D-Trial] carry the same limits.

**Wispr site and store**

[W-Android]: https://wisprflow.ai/android
[W-Home]: https://wisprflow.ai/
[W-WhatsNew]: https://wisprflow.ai/whats-new
[W-Changelog-Launch]: https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket
[W-Canto2]: https://wisprflow.ai/post/introducing-canto-2
[W-Features]: https://wisprflow.ai/features
[Play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp

- [W-Android] · [W-Home] · [W-WhatsNew] · [W-Changelog-Launch] (2026-02-23) · [W-Canto2] (Nov 2026) · [W-Features] · [Play] (listing updated 2026-12-14)

**Press, reviews, trackers**

[TC]: https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation/
[9to5]: https://9to5google.com/2026/02/23/flow-dramatically-improves-android-voice-typing-without-replacing-gboard/
[FC]: https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives
[HH]: https://hothardware.com/news/wispr-flow-ai-dictation-app-android
[MTE]: https://maketecheasier.com/wispr-flow-android/
[AP-Rambler]: https://www.androidpolice.com/my-pixel-wont-get-rambler-i-found-free-alternative-that-works-on-android-phone/
[DT]: https://www.digitaltrends.com/computing/wispr-flow-asked-its-haters-what-was-wrong-and-more-than-700-people-answered/
[G2]: https://www.g2.com/products/wispr-flow/reviews_and_filters
[ReviewsSite]: https://wispr-reviews-site.vercel.app/
[ReviewsRepo]: https://github.com/abhinavgupta0809/wispr-reviews
[RelSh]: https://releases.sh/wispr-flow
[APKPure]: https://apkpure.com/wispr-flow-ai-voice-to-text/com.wispr.flowapp/versions
[IndieTower]: https://indietower.com/apps/android/com.wispr.flowapp
[FG]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[FG-model]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/02-the-dictation-model.md
[FG-cleanup]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/07-cleanup-engine.md
[FG-dict]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/10-dictionary.md
[FG-snip]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/11-snippets.md
[FG-audio]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/18-audio-and-hardware.md
[FG-trouble]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/24-troubleshooting.md
[PricingSaaS]: https://pricingsaas.com/companies/wisprflow/diffs/2026W39
[UsagePricing]: https://www.usagepricing.com/blueprint/activity/wisprflow-2026-10-23-free-iphone-word-limit-cut
[Tenet]: https://www.wearetenet.com/blog/wispr-flow-statistics
[BestOfPlay]: https://blog.google/products-and-platforms/platforms/google-play/best-of-play-awards-2026/
[9to5Mac]: https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/
[AA-HearingAids]: https://www.androidauthority.com/android-16-hearing-aids-3520978/
[W-Security]: https://wisprflow.ai/security
[AOSP-AMS]: https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java
[AOSP-Clip]: https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/core/java/android/content/ClipDescription.java

- Launch coverage (2026-02-23): [TC], [9to5], [HH], [FC] · Hands-on: [MTE], [AP-Rambler] (Dec 2026)
- Complaint signals: [DT] (mid-2026), [G2], [ReviewsSite], [ReviewsRepo] (public dataset, method documented)
- Version history: [RelSh], [APKPure], [IndieTower]
- Third-party field guide, last updated June 2026, read in full: [FG], [FG-model], [FG-cleanup], [FG-dict], [FG-snip], [FG-audio], [FG-trouble]
- Added in second pass: [PricingSaaS] and [UsagePricing] (third-party trackers of the public pricing page), [Tenet] (third-party statistics page), [BestOfPlay] (Google blog, seen as extract), [9to5Mac], [AA-HearingAids], [W-Security]
- Android platform source, read directly on GitHub (LineageOS mirror of AOSP, branches lineage-21.0, 22.2 and 23.0 = Android 14, 15, 16): [AOSP-AMS], [AOSP-Clip]

---

## Verification log (second pass, 2026-12-23)

**Method.** Fresh, differently worded web searches per claim (results seen as search extracts only; as before, only GitHub pages could be read directly). The third-party field guide was re-read in full on GitHub. Three Android platform claims were checked against the platform source on GitHub (LineageOS mirror of AOSP `frameworks/base`, branches lineage-21.0, lineage-22.2, lineage-23.0, i.e. Android 14, 15, 16). Nothing was verified on a device. "Confirmed" for a Wispr behaviour therefore usually means "a second extract of Wispr's own documentation, or an independent publication, says the same", not that the app was observed doing it.

**Verdicts:** confirmed · partially confirmed · unverified (default when uncertain) · contradicted.

| # | Claim checked | Verdict | Evidence found in second pass | Links |
|---|---|---|---|---|
| 1 | Android launch 2026-02-23 as "early access", Android 13+, free unlimited "for a limited time", "30% faster" rewrite | Confirmed | TechCrunch article dated 2026-02-23; Wispr changelog of the same date ("free, unlimited dictation for ALL users" for a limited time; early access); HotHardware (Android 13+) | [TC], [W-Changelog-Launch], [HH] |
| 2 | Overlay bubble, not a keyboard; insertion through an Accessibility Service; bubble is the only entry point | Confirmed | Docs extracts; Fast Company; Make Tech Easier; field guide ch. 2 and 6 ("The Bubble is the one entry point") | [W-Android], [FC], [MTE], [FG], [FG-model] |
| 3 | Bubble needs focused field + on-screen keyboard by default; a Settings switch removes the keyboard requirement | Confirmed (label still unknown) | Two help-article extracts describe the default and "the optional setting to show the bubble without the keyboard" | [D-HandsFree], [D-NotifReply] |
| 4 | Core gestures: tap = latched + checkmark, hold = push-to-talk, X = cancel, drag snaps to an edge | Confirmed | Field guide; TechCrunch (hold the bubble to dictate, or press once to start and press the close button to stop, as paraphrased in extracts); Fast Company | [FG], [TC], [FC] |
| 5 | Hold-mode Cancel appears "about 3 seconds" in; repeats need "half a second" between them | Unverified | Neither number found for Android. "Half a second" was found only in the desktop first-dictation article (hotkey taps). Marked in 5.2 and rows 20 to 21 | [D-First] |
| 6 | Four size presets 0.7×/0.85×/1.0×/1.15×; three shrink toggles off by default; idle shrink after 5 s; default size "unresolved" | Partially confirmed; default corrected | Presets, toggles and 5 s confirmed. Current article extract (Dec 2026) gives 0.85× as the default (second stop); Reset restores only size | [D-Bubble] |
| 7 | Opacity: five steps, 20% to 100%, default 80% | Range confirmed (extract); steps and default from one source *(corrected 2026-12-24, addendum 13)* | Present in the field guide (read directly); Wispr's "What's new" gives "anywhere from 20% to 100%"; the steps and default were not found in any official extract | [W-WhatsNew], [FG] |
| 8 | Snooze fixed at 10 min; bottom-centre drop target; two firm shakes within 1.2 s; "End snooze now"; returns to right edge | Confirmed | Extracts of the snooze article give all five points, including "1.2 seconds". Articles disagree on whether a text field must be open for the shake | [D-Snooze], [D-Trouble], [D-HandsFree] |
| 9 | Free tier defaults: warn 800, slow at 1,000, block at 1,500, pooled with iOS, varies by account | Confirmed, with caveats | Two help-article extracts (Android 1,000 / 1,500; warning 200 words before the allowance; pooled across phones); two pricing trackers. Caveats: pricing page now says "Limited weekly use"; Android UI shows a stage, not a count | [D-Trial], [D-FreeLimit], [D-PlanPage], [UsagePricing], [PricingSaaS] |
| 10 | "iOS alone is listed at 550 / 750"; weekly window "on a UTC schedule" | Partially confirmed | 550 for iPhone reported by one tracker citing a help-centre page of 2026-10-23; 750 not found. Reset time settled as Sunday 23:45 UTC; the Pacific time is a desktop label *(corrected 2026-12-24, addendum 13)*. "No rollover" confirmed | [UsagePricing], [D-FreeLimit] |
| 11 | Desktop free tier 2,000 (slow) / 5,000 (block) | Confirmed | Several independent pages quoting the help centre; tracker | [PricingSaaS] |
| 12 | End of free unlimited Android dictation: "no announcement I could find" | Partially confirmed | Still no announcement found. A tracker dates the pricing-page change (Unlimited → 1,000/week shared mobile cap) to the week of 2026-09-21 and the removal of the number to about 2026-10-20 to 10-26 | [PricingSaaS] |
| 13 | Pro $15/month or $144/year; Growth $23 or $216/yr and $33 or $312/yr | Confirmed | Billing FAQ extract ($15 monthly, $12/month annual); business page ($23 limited seat, $33 full seat; $18 and $26 annual). Arithmetic: 12×12 = 144, 18×12 = 216, 26×12 = 312. Google Play checkout price not seen | [D-BillingFAQ], [D-PlanTable] |
| 14 | Android upgrades go through Google Play billing | Confirmed | Plan-page and fake-apps article extracts ("Android upgrade purchases use Google Play"; manage in Play subscriptions). Supersedes the June field guide | [D-PlanPage], [D-Fake] |
| 15 | Session cap about 5 min, warning about 4 min, cannot be changed, no countdown; desktop 20 min | Confirmed | Session-limit article extracts (two article IDs), hands-free article (3:59 / 4:59), 20-minute desktop article, field guide. One stale general FAQ says 6 min with a warning at 5 | [D-Session], [D-HandsFree], [D-Session20], [FG-model] |
| 16 | Dictionary: only the 200 most recently modified words used on Android; 60 characters; corrections cannot be created on Android | Confirmed (vendor documentation only) | Dictionary article extract; field guide ch. 10 for the 60-character limit and corrections | [D-Dict], [FG-dict] |
| 17 | Android 13+, 6 GB RAM recommended, about 500 MB storage, accelerometer required to install, tablets/foldables not optimised, Chromebooks and Android Go unsupported | Confirmed | System-requirements and supported-devices extracts give every item | [D-SysReq], [D-Devices] |
| 18 | Work-profile installs cannot enable the accessibility service; install in the personal profile | Confirmed (docs + platform source) | Wispr article extract. Android source: "Only the profile parent can install accessibility services. Therefore we ignore packages from linked profiles." (same comment in Android 14, 15, 16 branches). The field guide's contrary line is superseded | [D-Work], [AOSP-AMS lines 6642–6646](https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java#L6642-L6646) |
| 19 | After a force stop nothing recovers "until the user reopens Flow or reboots" | Partially confirmed; report amended | Docs extract matches the wording. Android source shows the force-stop handler also removes the package's services from `ENABLED_ACCESSIBILITY_SERVICES`, so the grant must normally be given again | [D-Reverify], [AOSP-AMS lines 975–1004](https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java#L975-L1004) |
| 20 | Refused sensitive insertions are "hidden from Android's copy preview and keyboard suggestions" | Partially confirmed | The platform flag `EXTRA_IS_SENSITIVE` exists but is documented in source as "a rendering hint" that "does not change clipboard behavior or add additional security"; keyboards decide for themselves | [AOSP-Clip lines 152–161](https://github.com/LineageOS/android_frameworks_base/blob/lineage-23.0/core/java/android/content/ClipDescription.java#L152-L161) |
| 21 | Smart Formatting always on, no toggle or level on Android | Confirmed | Android Smart Formatting article; field guide ch. 7 ("always on and cannot be turned off") | [D-SmartFmt], [FG-cleanup] |
| 22 | No Auto-detect on Android; at least one language must be selected | Confirmed | Language article extracts (Android has no Auto-detect entry; Save stays disabled until a language is chosen); field guide | [D-Lang], [D-WrongLang], [FG] |
| 23 | Styles: Formal / Casual / Very Casual / Excited over Personal / Work / Email / Other; English only; "Gen Z is not supported on Android" | Confirmed | Styles article extract (Dec 2026) gives categories, per-category availability, defaults, English-only and the Gen Z line | [D-Styles] |
| 24 | Command Mode is Mac/Windows only; Notetaker "coming soon" on Android | Confirmed | Command Mode article lists Mac, Windows; homepage extract: "On Android, dictation is available now, and Notetaker is coming soon." | [D-Cmd], [W-Home] |
| 25 | "Scratchpad is not yet available on Android" | Confirmed (extract) *(corrected 2026-12-24, addendum 13)* | The sentence was found only in the 2026-02-23 launch changelog; addendum 13 then found a current help article listing "no Scratch Pad on Android", and September reviews that agree | [W-Changelog-Launch] |
| 26 | Dictation sounds cannot be disabled; no microphone picker | Confirmed | Extract dated 2026-04-30 ("start and stop tones are always on and cannot be disabled"); field guide ch. 18 | [D-Mic], [FG-audio] |
| 27 | Banking-app list is fixed, Android-only, not editable, cannot be turned off; named apps | Confirmed | Banking article extract (PayPal, Cash App, Google Wallet, PhonePe, BHIM, Wise; "Users cannot edit the list"); snooze article names Venmo and Revolut. "Over 100 apps" appears only in the field guide | [D-Banking], [D-Snooze], [FG] |
| 28 | History is device-local, capped at 100,000 / 50,000 / 25,000 entries by free space, wiped on sign-out or account switch | Confirmed, with nuance | Extracts give the three caps and the account-switch wipe. One extract adds that Android uploads history metadata, and text/audio with consent | [D-Retry], [D-Switch], [D-Privacy] |
| 29 | Local data storage options: keep / delete after 24 hours / never store | Confirmed | Extract: Settings → Data & Privacy → Local data storage → Keep stored, Auto-delete after 24 hours, Never store | [D-Privacy] |
| 30 | Context awareness shipped on Android around late Nov 2026; no Android off-switch documented | Partially confirmed; report corrected | The Nov entry is real (about 2026-11-25). But an Android help article dated 2026-03-15 already describes Context awareness there. No Android toggle is documented (holds) | [W-WhatsNew], [D-A11yPerm], [D-Context] |
| 31 | Canto-2 launched late Nov 2026; on Android "in the Americas" | Confirmed | Wispr post dated 2026-11-23; 9to5Mac 2026-11-25; availability wording matches. Accuracy figures are Wispr's own tests | [W-Canto2], [9to5Mac] |
| 32 | Play listing shows a "Best of 2026" badge | Confirmed | Google's US Best of Play 2026 list (announced 2026-11-17) names the app in its innovation category, per extracts of Google's blog and Android press | [BestOfPlay] |
| 33 | 1M+ installs; 4.7 from 11,759 ratings | Unverified (rating) | Source page not located. Another third-party page says 1M+ and 4.6 from 18,000+ (Nov 2026). No direct Play read | [IndieTower], [Tenet] |
| 34 | Latest version 2.9.0 dated 2026-12-11; Play "last updated Dec 14, 2026" | Partially confirmed | v2.9.0 ("Share Wispr Flow from your Android phone") is on the "What's new" page beside a 10 Dec 2026 marker. APKPure date and Play date not re-located | [W-WhatsNew] |
| 35 | Version numbers and dates taken from APKPure (1.3.4 to 1.8.5, 2.7.7 to 2.8.8) | Mostly corroborated *(corrected 2026-12-24, addendum 13)* | Review first-seen dates match 1.4.1, 1.5.2, 1.7.x and 1.8.5 (addendum 13 §4.3). In the second pass the APKPure page did not surface; other mirrors showed older snapshots. 2.2.4 confirmed on the release tracker; fix notes for 1.5.2, 1.6.0, 1.8.2, 1.8.5, 2.0.0 are in the field guide | [RelSh], [FG-snip], [FG-audio] |
| 36 | Review-analysis site: 240 bubble complaints (83 / 53), 592 dictation failures (81% Android), 191 about access | Verified with corrections *(corrected 2026-12-24, addendum 12)* | The site is the front end of a public repository with full review text and a documented method. The figures are both-platform counts. Android only: 253 bubble complaints (93–96 disappear, 45 banks refuse to run), 512 reliability, 147 privacy | [ReviewsRepo], addendum 12 |
| 37 | "In June 2026 the company invited complaints and received 700+ replies"; an Auto Cleanup setting named as one cause | Partially confirmed; report reworded | Digital Trends: more than 700 responses against about 50 expected; Auto Cleanup "too aggressive for some users" (changelog, 9 July). The month of the invitation was not confirmed | [DT] |
| 38 | Android Police quote about Flow "hanging" (Dec 2026) | Confirmed | Exact phrase matched to the article by search; it is one writer's anecdote, linked to patchy connectivity | [AP-Rambler] |
| 39 | Fast Company: bubble "occasionally sticks around a little longer than it should" | Confirmed | Phrase matched to the article | [FC] |
| 40 | Make Tech Easier: "still feels like an early release"; app switch can drop dictation | Confirmed | Both points appear in extracts of the article, plus a paste bug | [MTE] |
| 41 | G2: "every five to ten minutes"; "the Android app setup was very hard" | Partially confirmed | First quote found. Second wording not found; a different G2 reviewer describes needing developer-options adjustments | [G2] |
| 42 | Play review: "Deserves 5 stars … *ridiculously* overpriced" | Verified with corrected wording *(corrected 2026-12-24, addendum 12)* | Located in the open dataset as review `79f013b1`, 2026-09-26; the first-pass wording was a paraphrase | [ReviewsRepo] |
| 43 | Review-prompt rules: 500+ words, 3 successful dictations, no failed dictation that day, one per version per install | Partially confirmed | 3 dictations, 500 words and one-per-version-per-installation confirmed; "no failed dictation" not re-found; extract says the 500 words are "that day" | [D-Review] |
| 44 | Play Data safety says data may be shared with third parties "including personal and financial info"; a 40% accessibility discount | Unverified | Neither could be located. Softened and flagged in sections 12 and 13.3 | [Play] |
| 45 | No official widget, Quick Settings tile or notification action | Confirmed (absence in official docs) | Official docs describe only the bubble and the ongoing "Voice dictation is ready" notification. Only one third-party blog describes a tile and widget | [D-Setup] |
| 46 | Android 16 hearing-aid microphone for dictation | Unverified | Field guide only. Press describes the Android 16 feature as a microphone switch for voice calls with LE Audio hearing aids | [FG-audio], [AA-HearingAids] |
| 47 | Statements attributed to the field guide (UI strings, version fixes, no CAPTCHA, attachment limits, no status banners, no hardware trigger) | Confirmed as accurately quoted | All found in the cited chapters when re-read on GitHub. The guide itself is a single unofficial compilation, last updated June 2026, and is already wrong on billing, work profiles and Chromebooks | [FG], [FG-model], [FG-snip], [FG-audio], [FG-trouble] |
| 48 | Play accessibility disclosure: Android has no "standard API for third-party apps to detect text field focus or insert text into other apps" | Confirmed (as a quote) | The same text appears in third-party copies of the store description. It is Wispr's wording; an input method can insert text without accessibility, so the statement is true only for non-keyboard apps | [Play] |
| 49 | TechCrunch mentioned "translation in over 100 languages", which the docs do not support | Confirmed (TechCrunch wording) | Search extract of the article repeats the phrase; no translation mode found in Android docs | [TC] |
| 50 | Inventory row 71 lists team dictionary under tier "Pro" | Contradicted by the report's own cited source | Field guide ch. 10: on Android only Enterprise ("Business plan") users see the team filter chips. Row corrected | [FG-dict] |
| 51 | Permissions: microphone, overlay (unskippable), accessibility (unskippable in current builds); notifications and battery exemption optional; accessibility used to detect focus, insert text, detect the keyboard | Partially confirmed | Permission set, consent screen ("Agree" / "Not now") and optional battery exemption are in the field guide; the accessibility purposes match third-party copies of the Play description. "Cannot be skipped in current builds" was not re-checked | [FG], [Play], [D-SetupGuide] |

**What changed in the report text**

1. Summary item 3, section 13: free-limit numbers kept but framed as documented defaults; added that the pricing page shows no number and the app shows a stage only; added Play-price caveat; iOS 550/750 and the "UTC schedule" marked as not established (the UTC schedule has since been established: Sunday 23:45 UTC).
2. Section 1: rating figure softened and a conflicting snapshot added; award row made specific; latest-version date marked approximate.
3. Section 2: added the March 2026 context-awareness row; dated the end of free unlimited via a pricing tracker; flagged APKPure-only rows.
4. Sections 3, 15, 6: added what the Android source says about work profiles, force stop and the sensitive-clipboard flag.
5. Section 5.2 and inventory rows 20 to 21: the 3-second and half-second figures marked unverified.
6. Section 5.5 and contradictions log: default bubble size resolved to 0.85×; opacity range attributed to the field guide only (superseded: see C-lines below).
7. Section 8.3 and row 71: team dictionary tier corrected.
8. Section 8.5 and row 53: context awareness rewritten as two stages; off-switch wording tightened.
9. Sections 9, 10: Scratchpad statement dated to February 2026 (since confirmed by a current article); hearing-aid claim marked unverified.
10. Section 12: history "never syncs" nuance added; Play Data safety statement marked unverified and worded neutrally.
11. Section 14: review-prompt rules reworded to what was re-found.
12. Section 17: Digital Trends item reworded; review-site, G2 and Play-review items attributed and flagged (review-site and Play-review items since corrected, C-lines below).
13. Section 19: seven rows added or resolved. Section 21: six open questions updated. Sources: thirteen entries added.

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §1 Latest version seen | 2.9.0 → 2.9.1 (build 190), mirrored 2026-12-16 | 13 |
| C2 | §2 timeline; log row 35; Source credibility (APKPure) | Added 2.4.1, 2.5.2, 2.6.2, 2.7.6, dated 2.8.6 to 2.8.8, added 2.9.1; several APKPure-only dates corroborated by review first-seen dates | 13 |
| C3 | §5.5 opacity; row 25; log row 7; Source credibility (field guide) | 20–100% range "field guide only" → in Wispr's "What's new"; only the five steps and the 80% default rest on the field guide | 13 |
| C4 | §6 item 6; row 72 | Snippets "paste as plain text" → formatted in compatible apps, plain elsewhere | 13 |
| C5 | §0 item 5; §9 Scratchpad; row 82; log row 25 | Absence rested on one February statement → a current help article and September reviews agree | 13 |
| C6 | §10 Device change mid-session | "Stops recording" → two help articles disagree; test on a device | 13 |
| C7 | §13.2 reset; §19 weekly reset; log row 10 | Reset time unresolved → Sunday 23:45 UTC | 13 |
| C8 | §13.3; row 98 | "No default trial" → assume present: docs and reviewers disagree | 13 |
| C9 | Row 86 | Added invite list and reminders; the referral help article is out of date for Android | 13 |
| C10 | §14 Session Limits; row 99 | Fourth alert channel not re-found | 13 |
| C11 | Row 81 | Kept, with the date limit: users did not see the option through 2026-09-23 | 13 |
| C12 | §5.8 banking list size | "Over 100" → unknown | 13 |
| C13 | §5.8 effect; §20 item 8 | Added: hiding the bubble does not satisfy banks that refuse to run while the service is enabled | 11 |
| C14 | §17 Play review; log row 42 | Paraphrase → short quotations from review `79f013b1`, 2026-09-26 | 12 |
| C15 | §17 review counts; §20 item 25; log row 36; Sources; Source credibility | "Anonymous site, directional at most" → public dataset; both-platform 240 / 83 / 53 / 592 / 191 replaced with Android 253 / 93–96 / 45 / 512 / 147 | 12 |

**Source credibility**

- **Wispr help center (docs.wisprflow.ai) and wisprflow.ai.** Primary for how the product is supposed to behave, and the only source for most numbers here. Weaknesses: seen only as search extracts; old and new articles coexist and contradict each other; article IDs change (several first-pass URLs did not resurface); it is vendor self-description, not observed behaviour.
- **Android platform source (LineageOS mirror of AOSP), read directly.** Strongest evidence in this report, but it describes stock Android; OEM builds can differ.
- **TechCrunch, Fast Company, 9to5Google/9to5Mac, HotHardware, Android Police, Make Tech Easier, Digital Trends, Android Authority.** Reputable press, seen as extracts. Good for dates and for attributed quotes; the hands-on pieces are single-author anecdotes, mostly from the February launch build.
- **Field guide ([GitHub][FG]).** Read in full. An unofficial compilation of the help center as of June 2026; it adds no independent testing and is out of date on billing, work profiles, tablets/Chromebooks and sign-out. Sole source for the opacity steps and default (the range is also in Wispr's "What's new", *(corrected 2026-12-24, addendum 13)*), the "over 100" banking apps figure, several UI strings, the hearing-aid claim and most early version notes.
- **PricingSaaS, UsagePricing.** Third-party trackers of Wispr's public pricing and help pages. Useful for dating changes; they track pages, not in-app enforcement.
- **APKPure, releases.sh.** Version trackers. releases.sh re-confirmed for 2.2.4; the APKPure page could not be re-located, but review first-seen dates corroborate several of its rows *(corrected 2026-12-24, addendum 13)*.
- **IndieTower, wearetenet.** Third-party store-statistics pages that disagree with each other; neither is a substitute for reading the Play listing.
- **G2 and individual store reviews.** A handful of anonymous opinions (G2 showed 6 to 19 reviews). Colour only.
- **Store-review dataset ([repository][ReviewsRepo], [site][ReviewsSite]).** Public dataset with full review text and a documented method; independent of Wispr. Counts can be used as counts of retrieved written reviews, not as rates among all users. *(corrected 2026-12-24, addendum 12)*
- **One third-party blog describing a Flow tile and widget.** Not corroborated by any official source, and not read in full. Not relied on.
- **Blogs published by competing dictation products.** Surfaced often in searches; they have a commercial interest and some still describe Android as unlimited. Not relied on for any claim.
