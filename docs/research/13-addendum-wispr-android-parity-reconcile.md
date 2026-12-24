# 13 — Addendum: what Wispr Flow for Android actually ships (reconciled, 2026-12-23)

**Research date:** 2026-12-23 · **Role:** targeted follow-up to reports 01–10 · **Scope:** the Android app only (`com.wispr.flowapp`): settings, toggles, limits, billing, help-centre and release-note inventory.

## 0. How to read this addendum

**Why it exists.** Reports 01–10 disagree on basic Android facts (Auto-detect, formatting toggle, local-history options, sounds, session cap, accessibility skip, opacity, billing, tablets, latest version). This addendum settles each one with the most recent dated evidence, lists help-centre articles nobody inventoried, and adds the parity rows that were missing.

**Claim tags**

- **[primary]** — I read the document itself. That means GitHub only: the unofficial field guide, GitHub issues, and a public dataset of 7,007 store reviews (4,119 Android, 2026-02-19 → 2026-10-11) with per-review date and app version ([reviews CSV][rev-csv]). A review is still one user's claim; "primary" only means the text was read directly.
- **[search-extract]** — seen only as a web-search result summary. docs.wisprflow.ai, wisprflow.ai, roadmap.wisprflow.ai, play.google.com and all APK mirrors could not be opened directly. The search tool returns a written summary with embedded fragments of page text, so quoted strings are **as relayed by that summary** and may be lightly paraphrased.
- **[inference]** — my reasoning.

**Dates.** Help-centre pages rarely surfaced an explicit "updated" date. Where the search summary gave only a page age ("11 days old"), I converted it to an approximate date and marked it "≈". Treat those as index-age signals, not edit stamps.

**Parity status values.** *Present* · *Absent* · *Removed* (shipped once, later withdrawn) · **Assume present** (sources conflict, so the checklist errs toward inclusion).

**Limits.** Help-centre and store pages were seen only as search extracts, six GitHub pages were read directly, and the Android review file was searched by keyword. Nothing was verified on a device.

---

## 1. Bottom line

1. **Latest version is 2.9.1 (build 190), mirrored 2026-12-16**; 2.9.0 was mirrored 2026-12-11. Report 05 is right; report 01's "2.9.0" is one patch release stale. [search-extract] [APKMirror][apkm]
2. **No Auto-detect on Android.** Three current troubleshooting articles say so in near-identical words. The "page updated 2026-11-26 lists Android under Auto-detect" reading in reports 03 and 05 could not be reproduced in several differently worded searches. [search-extract] [D-WrongLang], [D-Lang], [D-Worse]
3. **No Smart Formatting toggle, no sound toggle, 5-minute cap, accessibility step not skippable.** All four are confirmed by pages dated or indexed in December 2026. [search-extract]
4. **Privacy controls changed during 2026 and the reports each caught a different moment.** A "Privacy Mode" toggle existed on Android from v1.0.0 (March). Users saw a cloud-storage switch from June. As late as 2026-09-23 a reviewer found no local-history option and no context-awareness control. December help pages describe a three-way *Local data storage* option and say there is *no* cloud-storage switch. [primary] [rev-csv]; [search-extract] [D-Privacy], [D-Switch]
5. **Opacity range (20%–100%) is in Wispr's own "What's new" page**, not only in the field guide. The five steps and 80% default remain field-guide-only. [search-extract] [W-WhatsNew]; [primary] [FG]
6. **Billing is Google Play in-app, with web subscriptions also honoured.** Play lists in-app purchases at $15.00–$143.99 per item; the billing permission appears in a 2.5.2 listing; reviewers quote $15/month and $144/year from 2026-09-21. Report 05's "no Google Play billing" is stale. [search-extract] [IndieTower], [Aptoide], [D-Plans]; [primary] [rev-csv]
7. **Weekly cap: warn 800 / slow 1,000 / block 1,500; reset Sunday 23:45 UTC.** The "Sunday 12 a.m. PT" text is a desktop display label that Wispr's own article says does not govern. [search-extract] [D-FreeLimit]
8. **Only one per-version Android help article exists: 2.3.0 (2026-09-01).** No "What's new in Wispr Flow for Android 2.4 … 2.9.1" article surfaced in several searches. The word cap, Play billing, the keyboard-free switch and local-storage options all shipped without a changelog entry I could find. [search-extract]; [inference]
9. **45 help-centre articles that report 01 never listed** are registered in section 5 (24 of them appear in no report at all), plus four collections no report names. Section 7 turns the gaps into 27 new parity rows.
10. **One feature was removed and is still requested:** early builds let users shake the phone to summon the bubble anywhere; by 1.8.5 the shake only ends a snooze. [primary] [rev-csv]

---

## 2. Current Android feature and settings surface (one table, dated 2026-12-23)

"01 row" refers to report 01 section 18. "NEW" means no row in report 01 section 18 or report 02's inventory.

| # | Area | Item | State on 2026-12-23 | Most recent evidence (date) | Tag | Parity status | 01 row |
|---|---|---|---|---|---|---|---|
| S1 | Platform | Latest version | 2.9.1 (build 190), 50.06 MB; 2.9.0 on 12-11; 2.8.8 on 11-20 | APKMirror upload 2026-12-16 20:45 UTC; one cached Play listing shows "Updated on" 14 Dec 2026 (older caches show Sep and Nov dates) | [search-extract] [apkm], [Play] | — | §1 (stale) |
| S2 | Platform | OS floor | Android 13 (API 33); target API 36 seen on older builds | APKMirror 2.9.1 page; help article ≈2026-10-31 | [search-extract] [apkm], [D-SysReq] | Present | 1 |
| S3 | Platform | Tablets, foldables | "may work but are not officially optimized"; reviewers do run it on tablets | [D-Devices] ≈2026-12-12; reviews 04-24 → 09-20 | [search-extract]; [primary] [rev-csv] | Present (unsupported) | 3 |
| S4 | Platform | Chromebook, VM, remote desktop, Android Go | "not supported" / "not officially supported"; reviewers report installs on Chromebooks that work badly | [D-Devices] ≈12-12; reviews 08-23, 09-07, 10-06 | [search-extract]; [primary] | Absent | 4 |
| S5 | Platform | Samsung DeX, hardware keyboard | Bubble does not appear by default because no soft keyboard opens | reviews 04-24, 04-29, 08-29, 09-13 | [primary] [rev-csv] | Absent (default) | 15 |
| S6 | Platform | Forced update gate | "Update Required" prompt "cannot be dismissed"; "Update Now" opens the Play listing; "Dictation stays blocked until you update" | Help-centre extract; the article was not identified in the summary | [search-extract] | Present | NEW |
| S7 | Onboarding | Account and sign-in | Mandatory. Google, Apple, Microsoft, SSO, email. "Continue with SSO" is required when the organisation enforces it | report 01 row 6; [D-ProFAQ] | [search-extract] | Present | 6 |
| S8 | Onboarding | Tutorial | Tap and hold practice; one reviewer: "Intro tutorial is unskippable" | review 2026-10-02 (v2.5.2) | [primary] [rev-csv] | Present | 7 |
| S9 | Onboarding | Accessibility step | "required to finish onboarding and has no Skip option"; "Not now" returns to the same screen; advances only with "Use Wispr Flow" on and "Wispr Flow shortcut" off | [D-Setup] ≈12-17/19 | [search-extract] | Present (mandatory) | 10 |
| S10 | Onboarding | Battery, notifications | The battery step "always offers Skip"; notifications also offer Skip | [D-Setup] ≈12-17/19 | [search-extract] | Present | 11, 12 |
| S11 | Bubble | Appear rule (default) | Focused editable field **and** on-screen keyboard open, "even with an external keyboard" | [D-Trouble] | [search-extract] | Present | 15 |
| S12 | Bubble | Keyboard-free option | A Settings switch exists; docs call it "the optional setting to show the bubble without the keyboard". Third parties call it "show-with-keyboard". Exact label unknown | [D-NotifReply]; GitHub issues 2026-09-14, 09-28 | [search-extract]; [primary] [OW-71], [FL-11] | Present (label unverified) | 16 |
| S13 | Bubble | Shake to summon anywhere | Existed in early builds; gone by 1.8.5. Shake now "works only while snoozed" | reviews 04-28, 06-24; [D-HandsFree] | [primary]; [search-extract] | **Removed** | NEW |
| S14 | Bubble | Size | Slider, four sizes "small, default, large, and extra large" (0.7×/0.85×/1.0×/1.15×); default is "the second-smallest preset"; Reset affects the slider only | [D-Bubble] ≈12-12 | [search-extract] | Present | 24 |
| S15 | Bubble | Opacity | "Flow Bubble Opacity" with Reset; slider "from 20% to 100%". Five steps and 80% default: field guide only | [W-WhatsNew] entry "v1.52"; [D-Trouble]; [FG] (June) | [search-extract]; [primary] | Present | 25 |
| S16 | Bubble | Shrink toggles (3) | Off by default; idle shrink after 5 s | [D-Bubble] ≈12-12; [W-WhatsNew] | [search-extract] | Present | 26–28 |
| S17 | Bubble | Snooze | Fixed 10 min; ends with "End snooze now" or a rapid shake, phone unlocked, accessibility on, not in banking apps | [D-HandsFree], [D-Snooze] ≈10-18 | [search-extract] | Present | 29–31 |
| S18 | Bubble | Banking / payment / password-manager hiding | Automatic, Android only, "cannot be turned off", list not editable. No count published in current extracts | [D-Banking] (reported updated 12-11) | [search-extract] | Present | 38 |
| S19 | Bubble | User per-app hide list | None; a reviewer asks to "include or exclude apps from that list" | review 2026-09-30 | [primary] | Absent | 41 |
| S20 | Dictation | Session cap | 5 minutes. Warning at 3:59 ("1 minute left before you reach the 5-minute limit."), stop and submit at 4:59. "cannot be changed or disabled, and there is no remaining-time display" | [D-Session], [D-HandsFree] | [search-extract] | Present | 43, 44 |
| S21 | Dictation | Languages | Manual list: Settings → Languages → Add more → Done → Save. "Android has no Auto-detect entry." One language per dictation, chosen among the selected ones. No quick switch on the bubble. "English - Canadian" not listed on mobile | [D-Lang], [D-WrongLang], [D-Worse]; review 09-07 | [search-extract]; [primary] | Present | 54, 55 |
| S22 | Dictation | Smart Formatting | "always applied on Android, with no toggle"; lists arrive as plain text | [D-SmartFmt] 2026-12-11; [D-SFB] ≈12-12 | [search-extract] | Present; toggle Absent | 47–50 |
| S23 | Dictation | Styles | Personal: Formal / Casual / Very casual. Work, Email, Other: Formal / Casual / Excited. English only. "Gen Z is not supported on Android" | [D-Styles] | [search-extract] | Present | 51 |
| S24 | Dictation | Context awareness | Reads surrounding text in the field and limited screen context for names. No Android switch documented; a reviewer says "context-awareness controls are missing" | [W-WhatsNew]; [D-Context]; review 2026-09-23 | [search-extract]; [primary] | Feature Present; toggle **Assume present** | 53 |
| S25 | Dictation | Dictionary | + button; only "the 200 most recently modified words" used; synced corrections usable but cannot be created | [D-Dict] | [search-extract] | Present | 67–69 |
| S26 | Dictation | Snippets | 60-character trigger; no expansion cap in the editor; swipe to edit. "On Android, compatible apps receive formatted text; others receive plain text" | [D-Snip] | [search-extract] | Present | 72 |
| S27 | Dictation | Command Mode, Transforms | Not on Android | [D-Cmd] via report 01; review 04-24 ("advanced features are missing") | [search-extract]; [primary] | Absent | 59 |
| S28 | Dictation | Scratchpad / dictate inside the app | "not yet available on Android"; "no Scratch Pad on Android" | [W-WhatsNew]; [D-Mic]; reviews 09-13, 09-24 | [search-extract]; [primary] | Absent | 82 |
| S29 | Dictation | Notetaker | Not on Android; "coming to Android phones in 2027" | [W-Notetaker] | [search-extract] | Absent | 83 |
| S30 | Audio | Start/stop sounds | "always play on Android — there's no toggle"; they "follow the system sonification volume" | An Android guide (not identified in the summary) and [D-Mic] | [search-extract] | Present; toggle Absent | 89 |
| S31 | Audio | Haptics | Tied to events (session warning, snooze); no setting | [D-Session], [D-Snooze] | [search-extract] | Present; toggle Absent | 90 |
| S32 | Audio | Microphone | No picker. One article: an input change "keeps recording from Android's chosen input without restarting"; if the active mic disappears, Flow "stops and offers Insert". Another guide says a device change stops recording | [D-MicChoose] vs [D-Mic] | [search-extract] | Present; behaviour conflict | 87, 88 |
| S33 | Appearance | Theme / dark mode | No Android theme setting found. Desktop got dark mode 2026-10-19 | [W-WhatsNew]; six reviews ask for it, 02-23 → 08-25 | [search-extract]; [primary] | Absent | NEW |
| S34 | History | Per-item actions | ⋮ → Retry, Report, Delete ("Delete transcript" dialog). Oldest entries and audio are pruned at the device limit, sooner when storage is low. History is "never included in Google cloud backup or device-to-device transfer" | [D-Delete], [D-Retry] | [search-extract] | Present | 77, 78 |
| S35 | History | Clear all | Docs: sign-out is "the only documented way to clear everything at once" (or Local data storage = never) | [D-Delete]; reviews 03-02, 05-23, 06-30 | [search-extract]; [primary] | Absent as a button | NEW |
| S36 | Privacy | "Improve the model for everyone" | Settings → DATA & PRIVACY. Formerly "Privacy Mode"; reviewers mention it on v1.0.0 (2026-03-01) | [D-Setup]; [W-Data]; reviews 03-01, 03-10 | [search-extract]; [primary] | Present | 93 |
| S37 | Privacy | Local data storage | Two December articles: normal storage, delete after 24 hours, or no storage, "subject to" organisation rules. Absent per reviewer on 2026-09-23 | [D-Switch], [D-Retry]; review 09-23 | [search-extract]; [primary] | **Assume present** | 81 |
| S38 | Privacy | Dictation cloud storage switch | December docs: "On Android, there is no dictation cloud storage switch". Reviewers saw one on 06-26 and 09-23 | [D-Privacy]; reviews | [search-extract]; [primary] | **Assume present** | NEW |
| S39 | Privacy | Data copy / deletion requests | Through support ("Dashboard drawer → Report an issue"); no in-app account deletion | [D-DataReq], [D-Delete] | [search-extract] | Present (support-only) | 95 |
| S40 | Privacy | Organisation / HIPAA locks | Shown as locked settings; no BAA signing on Android | [D-HIPAA] | [search-extract] | Present | NEW |
| S41 | Plans | Free weekly cap | Warning 800, soft limit 1,000 (slows), hard cap 1,500 ("No words remaining"). Pooled with iOS. "Your limits can differ from these defaults." An older live page says 2,500 / 3,000 | [D-Plans]; [D-FreeLimit] (indexed 2026-12-23) | [search-extract] | Present | 96 |
| S42 | Plans | Weekly reset | "Sunday at 23:45 UTC", new week from 23:46; display may lag about 15 minutes. Android article: "Sunday or Monday locally" | [D-FreeLimit], [D-LimitReset] | [search-extract] | Present | 96 |
| S43 | Plans | Usage display | Bar beneath the drawer profile card, measured against the soft limit; messages give a level, not a count. One reviewer saw "168 words remaining" | [D-Plans], [D-Usage]; review 09-23 | [search-extract]; [primary] | Present; number **Assume present** | 96 |
| S44 | Plans | Purchase path | Drawer → profile / Account → Manage plan → Plans → Explore plan → choose plan → Google Play checkout. Web purchases are also recognised | [D-Plans], [D-Fake] | [search-extract] | Present | 97 |
| S45 | Plans | In-app management | "Cancel plan" (opens Play), "Resubscribe on Google Play", "Restore Purchases" at the foot of the paywall, "Manage your Google Play subscription". Web-billed plans: read-only "Go to the desktop app to manage plan" | [D-Plans], [D-Restore] | [search-extract] | Present | NEW (partly 97) |
| S46 | Plans | Trial on sign-up | Docs: none by default on Android. Reviewers describe one: "My trial ends in two weeks" (05-01), auto-enrolled "PRO TRIAL" / "14-day trial" (05-12), "2-week trial" (09-28) | [D-Trial] via report 01; reviews | [search-extract]; [primary] | **Assume present** | 98 |
| S47 | Plans | Refer a friend | v2.9.0+: Copy / Share Invite, invite list, "Remind them" (up to two reminders, a day apart). The referral help article still says Android has no referral controls | [W-WhatsNew] 12-10/15; [D-Refer] | [search-extract] | **Assume present** | 86 |
| S48 | Plans | Discounts | Student / educator pricing by support request; may require web checkout instead of Play billing | [D-Discount] | [search-extract] | Present (support-only) | NEW |
| S49 | Shell | Bottom bar | Home, Dictionary, Snippets (navigation article); Style (styles article) | [D-Nav], [D-Styles] | [search-extract] | Present | §7.1 |
| S50 | Shell | Drawer | Profile card with usage, Account, Manage plan, Settings, Report an issue, Share feedback, Refer a friend, "Get unlimited words" / "Upgrade now" | [D-Nav], [D-Plans] | [search-extract] | Present | NEW (partly) |
| S51 | Shell | Stats | Insights is "desktop only — not on iOS or Android". Android keeps local word count, streak, WPM, apps used; reset on sign-out | [D-Usage] ≈11-10 | [search-extract] | Present (minimal) | 76, 84 |
| S52 | Shell | Support forms | Report an issue / Share feedback with one image (PNG, JPEG, BMP, WebP, ≤10 MB); leaving the screen discards the draft. Transcript reports have no attachment and are kept for training regardless of the sharing setting | [D-Support] | [search-extract] | Present | 85 (partly) |
| S53 | Shell | Notification channels | "Accessibility Status", "Weekly word limit and subscription updates", "App Feedback" (appears only after the first review notification). "Session Limits" was not re-found | [D-Notif] | [search-extract] | Present | 99 |
| S54 | Shell | Widget, Quick Settings tile, notification action | None found; reviewers ask (03-02 "no widget", 04-17, 06-27) | reviews | [primary] | Absent | 101 |

---

## 3. Disputed items: evidence and verdicts

### 3.1 Auto-detect language

- **Verdict:** not on Android. **Right:** reports 01, 04, 07. **Not reproduced:** the conflict flagged by reports 03 (row 16) and 05 (row 19).
- Wrong-language article: "There is no Auto-detect entry on Android, and Save stays disabled without an error until you select at least one language." [search-extract] [D-WrongLang]
- Multi-language article: "Android has no Auto-detect entry." With nothing selected, the screen asks the user to add a language and Save stays disabled. It also says "Auto-detect on Mac, Windows, and iOS lets Flow choose from all supported languages". [search-extract] [D-Lang]
- "Transcription suddenly got worse": "Android has no Auto-detect toggle, and at least one language must be selected." [search-extract] [D-Worse]
- The only contrary text is an older Android getting-started page: "Android uses automatic language detection — there is no language picker in the Android app". Three of today's summaries flagged it as the older page. Report 01 attributes it to the old first-dictation article, report 04 to the navigation article. [search-extract] [D-FirstOld]
- The reading in reports 03 and 05 most likely came from this page or from a summary that merged the desktop and Android steps of the wrong-language article. [inference]
- Review data: zero of 4,119 Android reviews mention auto-detect. One says "Android lacks the quick language switch available on Windows" (2026-09-07, v2.3.1). [primary] [rev-csv]
- **Nuance that explains the confusion:** with several languages selected, Flow still picks one per dictation ("Selecting languages narrows what Flow can choose from"). That is automatic choice within a user-defined set, without an "Auto-detect (all languages)" entry. [search-extract] [D-Lang]; [inference]
- **Parity:** "pick among selected languages" = Present. "Auto-detect all" = Absent in Wispr; keep it in Just Talk's checklist as an improvement.

### 3.2 Smart Formatting toggle

- **Verdict:** no toggle. **Right:** reports 01–05, which all say so. No current extract supports an Android toggle. The only inconsistency found today concerns other platforms: one article says the toggle "applies across your Wispr account", another that it "applies per device".
- "Smart Formatting is always applied on Android, with no toggle" — article dated 2026-12-11. [search-extract] [D-SmartFmt]
- The general article lists "Android (always applied, no toggle)"; iOS has Settings → Personalization → Smart Formatting. [search-extract] [D-SFB]
- Loose end: one Android reviewer writes "Auto-cleanup setting is light not medium" (2026-09-09, v2.3.1). That is a desktop setting name; the reviewer is probably describing the account's desktop app. [primary] [rev-csv]; [inference]

### 3.3 Local data storage versus "Privacy Mode only"

- **Verdict:** both camps were right for different dates; December docs describe the three-way option. Mark **assume present**.
- Timeline from reviews [primary] [rev-csv]:
  - 2026-03-01 (v1.0.0): "all text is stored (visible) in the app, regardless of privacy mode". A privacy toggle existed at launch, so the field guide's "no privacy-mode setting" was already wrong in Q2.
  - 2026-06-26 (v2.0.9): "They added Cloud Sync server storage as an opt-out feature … and placed it beside 'Privacy mode'".
  - 2026-06-30 (v2.0.9): "Currently I have to log out/in to clear all history."
  - 2026-09-23: "There is no option to disable local transcript history, and context-awareness controls are missing."
- December help pages [search-extract]:
  - Switching accounts on Android: "Data & Privacy → Local data storage" offers "normal storage, deletion after 24 hours or no storage", subject to the organisation's requirements. [D-Switch]
  - Retry article: "normal storage, deletion after 24 hours, or Never store, the stricter of your choice and your organization's policy applies." [D-Retry]
  - Deletion article (desktop wording of the same options): "Store data locally (default), Auto-delete local data every 24hrs, Never store data locally". For Android it still says sign-out is the only documented way to clear everything. [D-Delete]
  - Sharing article: "On Android, there is no dictation cloud storage switch"; server-side retention of dictation text follows "Improve the model for everyone". [D-Privacy]
- **Which report is right:** report 01 (three options) matches December documentation. Reports 03 and 04 ("Privacy Mode toggle, no local-history options") match what users saw through September. Report 05 ("no local-data setting", Q2) is stale. The option therefore appeared between October and December 2026, or is gated by account. [inference]

### 3.4 Start/stop sound toggle

- **Verdict:** no toggle. **Right:** reports 01, 02, 10. Report 04's "unverified" can be closed.
- One Android guide says the start and stop sounds "always play on Android — there's no toggle" and "follow the system sonification volume". The summary did not name the article; its result list held the setup and first-dictation guides. [search-extract] [D-Setup], [D-FirstOld]
- The microphone guide lists Android as the platform where sounds are "always on and cannot be disabled". iOS has an "Interaction sounds" switch; desktop has Settings → System → Sound. [search-extract] [D-Mic]
- New detail: because the tones follow a system volume stream, lowering that stream is the only way to quiet them. [inference]

### 3.5 Session maximum (5 minutes, "none", or "10 minute limit")

- **Verdict:** 5 minutes. All reports agree; the loose ends are explained.
- "The 5-minute limit cannot be changed or disabled, and there is no remaining-time display." Warning at 3:59, stop and submit at 4:59; each session gets a fresh five minutes. [search-extract] [D-Session] (report 03 cites the same title at [D-Session2])
- **"No maximum":** the sentence "Android has no maximum recording duration" sits in the *desktop* article "Longer dictation sessions — now up to 20 minutes" (index age about two months). Another extract of the same article already gives the 4-minute warning and 5-minute stop, so the stale line is a leftover. [search-extract] [D-Session20]
- **"10 minute limit":** one Play review, 2026-09-23, from a device still on v2.1.3: "Voice dictation 10 minute limit at a time is fine." Five other reviews between April and September say five minutes (for example 2026-05-26: "it has only continuously 5 minutes limit for android user"). Treat the 10-minute remark as one user's approximation. [primary] [rev-csv]
- Wikipedia's description of configurable "Flow Sessions" with adjustable timeouts has no support in Wispr's documentation. [search-extract]; [inference]

### 3.6 Is the accessibility step skippable?

- **Verdict:** no. **Right:** reports 01 and 07.
- "Accessibility setup is required to finish onboarding and has no Skip option." "Not now returns to the permission screen; Open settings reopens the notice." "The Accessibility step advances only when access is granted and the shortcut is off." Battery and notification steps offer Skip. Setup article index age 4–6 days. [search-extract] [D-Setup]
- The conflict comes from report 08, which relays that the "Accessibility Permission on Android" article says the permission can be skipped. That article's text did not surface today (see 3.8), so the contrary sentence could not be checked. The setup article is the newer page. [search-extract]; [inference]
- One user agrees with the setup article: "Can you add an ability to operate without accessibility? Intro tutorial is unskippable." (2026-10-02, v2.5.2). [primary] [rev-csv]

### 3.7 Bubble opacity: steps and where it is documented

- **Verdict:** range official, steps unofficial. Report 01's "the range comes only from the field guide" needs correcting.
- "What's new" entry labelled "v1.52": "a new opacity slider in Settings lets you set it anywhere from 20% to 100%", alongside the 5-second auto-shrink. Android 1.5.2 first appears in reviews on 2026-04-02. [search-extract] [W-WhatsNew]; [primary] [rev-csv]
- Troubleshooting article: "Low opacity: Open settings and tap Reset next to Flow Bubble Opacity." [search-extract] [D-Trouble]
- Field guide: "Five steps from 20% to 100% (default 80%) in Settings, then Flow Bubble Opacity, also with a Reset button." [primary] [FG]
- Users: "when I changed Bubble Size & Opacity in Settings, the Bubble Disappears" (2026-05-18, v1.9.1); "adjustable transparency" (2026-05-20). [primary] [rev-csv]
- Documented in: "What's new" (range), troubleshooting and snooze articles (label, Reset). The dedicated customisation article covers size and shrink only. [search-extract]

### 3.8 Context awareness: toggle and date

- **Verdict:** feature present; no Android toggle as of 2026-09-23 by user report, and none documented on 2026-12-23. Date of the in-field reading is **unresolved**.
- "Flow on Android now reads the surrounding text in your input field before transcribing." [search-extract] [W-WhatsNew]
- Dating: one search summary placed this entry in the same update as Canto-2, which that summary dated 2026-11-24 (another dated Canto-2 to 12-03). A second summary found the sentence but said "The page has no version number". A third search did not find the entry at all. Late November 2026 is the best available date, unconfirmed. [search-extract]
- Screen context was already active earlier: the Android FAQ describes "Spell names right" as using "limited screen context", and a reviewer on 2026-09-23 complains that "context-awareness controls are missing". [search-extract]; [primary] [rev-csv]
- The "Accessibility Permission on Android" article that report 01 dated 2026-03-15 exists (it appears in result lists) but its text did not surface in three searches, so the March date is not re-confirmed. [search-extract]
- Toggle: the Context Awareness article documents "Settings → Data and Privacy" → "Context awareness" for desktop only. One third-party blog lists Android as "Rolling out". [search-extract] [D-Context], [SpeakUp]
- **Right:** report 01 on "no documented Android toggle". Parity: mark the toggle **assume present**; Just Talk needs one regardless.

### 3.9 Scratchpad on Android

- **Verdict:** absent. Report 01 called its only source stale (February); a current help article and September reviews now agree.
- A help article lists "no hands-free voice trigger (tap the bubble to begin) and no Scratch Pad on Android" under features not yet on Android. The summary did not name it; the result list points to the microphone guide. [search-extract] [D-Mic]
- "What's new", Scratchpad entry: "(It is not yet available on Android.)" This may be the same February sentence report 01 saw, so it adds little. [search-extract] [W-WhatsNew]
- Homepage: "On Android, dictation is available now, and Notetaker is coming soon". [search-extract]
- Reviews: a DeX user asks Wispr to "put a record transcript button on the main page in the app" (2026-09-13); another says it does not suit note-taking on Android (2026-09-24). [primary] [rev-csv]

### 3.10 Styles scope

- **Verdict:** report 01 is right; one addition for report 02.
- Android table: Personal → Formal, Casual, Very casual; Work, Email, Other → Formal, Casual, Excited. Defaults: Personal (including Messages and WhatsApp) Casual, others Formal. "Style formatting applies in English only." [search-extract] [D-Styles]
- "Gen Z is not supported on Android and follows the no-style trailing-period rule." A fifth style named Gen Z therefore exists on another platform; report 02's inventory lists only four. [search-extract] [D-Styles]; [inference]

### 3.11 "Show bubble without keyboard"

- **Verdict:** the switch exists; label unverified. **Right:** reports 01 and 03. Reports 05 and 07 describe only the default.
- Docs: "the optional setting to show the bubble without the keyboard". [search-extract] [D-NotifReply]
- Independent sightings: an openWispr issue (2026-09-28) says "Wispr Flow already has Bubble Size, opacity, show-with-keyboard, and tap-to-stop-and-insert"; a Fluence-Android issue (2026-09-14) asks for "only show bubble when keyboard appears" because "wisprflow has that type of feature". [primary] [OW-71], [FL-11]
- Timing: a Play review of 2026-07-23 (v2.1.3) still asks Wispr to "allow the button to be triggered all the time, not triggered only with the keyboard", so the switch arrived between late July and mid-September 2026 (2.2.x–2.4.x). [primary] [rev-csv]; [inference]
- One search summary said the APKMirror 2.9.1 page carries a note about showing or hiding the bubble according to the on-screen keyboard; a follow-up search could not confirm it. [search-extract, unconfirmed]

### 3.12 Subscription purchase path and in-app management

- **Verdict:** Google Play billing in the app, plus recognition of web subscriptions. **Right:** report 01. **Stale:** report 05 section 8.1 and the field guide.
- Flow: "Tap Explore plan. Choose a paid plan. Complete Google Play checkout." Cancelling: "Cancel plan opens Play"; afterwards Plans shows an expiry date and "Resubscribe on Google Play". "Restore Purchases" sits at the bottom of the paywall. Signing out or deleting the account does not cancel the Play subscription. [search-extract] [D-Plans], [D-Restore]
- Web purchases: "Go to the desktop app to manage plan" is informational; after upgrading elsewhere, "press the Flow bubble to request a plan check", then press again. [search-extract] [D-Plans]
- Price evidence: Play in-app purchases "$15.00 to $143.99 per item" [search-extract] [IndieTower]; reviewers: "$15 a month subscription, or $12 a month if you pay annually" (2026-09-30), "$144 a year" (2026-09-23), "£12 PER MONTH" (2026-10-01). [primary] [rev-csv]
- Start date: `com.android.vending.BILLING` appears in a 2.5.2 permission list; 2.5.2 is first seen in reviews on 2026-09-17; word-limit complaints start 2026-09-21. Billing and the cap arrived together in mid-September. [search-extract] [Aptoide]; [primary]; [inference]

### 3.13 Tablets, foldables, Chromebooks

- **Verdict:** report 01 is right; the field guide's "supported" is stale.
- "may work but are not officially optimized"; "Chromebooks, virtual machines, and remote desktop environments are not supported"; Chromebooks and Android Go "not officially supported". Device guide index age 11 days (≈2026-12-12). [search-extract] [D-Devices], [D-SysReq]
- Field reports: a tablet with a physical keyboard gets no bubble (2026-04-24); one asks for tablet support (07-06); others report poor results on a tablet (09-20) and a Chromebook (08-23), and no DeX support (08-29, 09-13). [primary] [rev-csv]

### 3.14 Weekly cap thresholds and reset time

- **Verdict:** 800 / 1,000 / 1,500; reset Sunday 23:45 UTC. Resolves the "unresolved" row in report 01 section 19.
- "Android: soft limit 1,000, hard cap 1,500"; "A warning band begins 200 words before the soft limit"; iOS and Android "share one mobile weekly total". [search-extract] [D-FreeLimit] (indexed as posted 2026-12-23)
- Reset "begins Sunday at 23:45 UTC, with the new week starting at 23:46 UTC"; desktop may show "Sunday, 12 a.m. PT" but the UTC schedule governs. The Android plans article phrases it as "Sunday or Monday locally". [search-extract] [D-FreeLimit], [D-Plans]
- A second live Android page (index age ≈25 days) still says slowdown at 2,500 and cap at 3,000, applying "only to Free accounts without an active Google Play subscription". Allowances "can differ" by account. [search-extract]
- Users consistently report 1,000 per week from 2026-09-21. [primary] [rev-csv]

### 3.15 Banking block-list size (100 versus 130+)

- **Verdict:** no count in any current extract. "Over 100" is the field guide's relay of the June article; "over 130 apps across 9 regions" (report 07, second pass) could not be reproduced in three targeted searches. Treat the number as unknown.
- Named today: PayPal, Venmo, Cash App, Google Wallet, Google Pay, PhonePe, BHIM, Wise, Revolut, FNB Banking App, "Thai banking apps", plus password managers. "It works on Android only and cannot be turned off." [search-extract] [D-Banking], [D-Setup], [D-Trouble]
- New edge case, stated by the article itself: if detection is briefly unavailable, the bubble can appear for a moment in a listed banking app. [search-extract] [D-Banking]
- Field guide: "over 100 banking and financial apps (the figure appears in the Banking App Detection article)". [primary] [FG]

---

## 4. Release notes and changelog

### 4.1 Per-version Android help articles

Only one exists in the search index: **"What's new in Wispr Flow for Android 2.3.0"** (article 5321737861, dated 2026-09-01), covering more reliable text-field insertion, session encryption and the 5-minute cap. Several differently worded searches for 2.4 through 2.9.1 returned nothing. [search-extract] [D-Android230]; [inference] that none were published.

### 4.2 "What's new" (wisprflow.ai/whats-new, mirrored at roadmap.wisprflow.ai) since 2026-09

All [search-extract] [W-WhatsNew], [Releasebot], [RelSh]. Dates are as relayed and sometimes differ by a few days between summaries.

| Date | Platform | Entry |
|---|---|---|
| 2026-08-28 (tracker: 09-04) | Android v2.3.2 | Sign-in reliably returns to Flow across providers and browsers; missing app lands on Play |
| 2026-09-17 | Teams | Growth plan purchasable from the admin portal |
| 2026-10-02 | Desktop | Pending updates held until the user is idle |
| 2026-10-09 | Desktop | Meeting-recording recovery; immediate warning when the mic registers no sound |
| 2026-10-19 | Desktop | Dark mode (Dark / Light / System) |
| 2026-11-24 (one summary: 12-03) | All | Canto-2 on "Mac, Windows, iOS, and Android in the Americas" |
| ≈2026-11-24, see 3.8 | Android | "Context-Aware Dictation"; stability fixes for Samsung crashes, misplaced text when switching fields, waveform animation |
| undated | Android | "Android users can now teach Flow their vocabulary"; an entry labelled "v1.52" (opacity slider 20%–100%, 5-second auto-shrink) |
| 2026-12-08 / 12-10 | Meetings, iOS | Meeting summaries and folders; iOS Continuous Dictation |
| 2026-12-10 / 12-15 | Android v2.9.0 | "Share Wispr Flow from your Android phone": invites, 30-day Pro trial for the friend, "Remind them" (up to two reminders, a day apart) |
| 2026-12-15 | Desktop | Insights redesign; Logitech keypad support |
| 2026-12-16 / 12-18 | Desktop | Linux release; Google Meet slide capture, meeting search |

**Changes for which no entry was found:** the weekly word cap and Google Play billing (mid-September, ≈2.5.2), the keyboard-free switch (≈August), Local data storage on Android (≈Q4), and everything in 2.4.x–2.8.x. Mirror notes for those builds say only "bug fixes and stability improvements". [search-extract]; [inference]

### 4.3 Version history cross-check

First-seen dates come from the review dataset (the reviewer's installed version), so they are upper bounds on release dates. [primary] [rev-csv]

| Version | First seen in reviews | Note |
|---|---|---|
| 0.9.5 / 0.9.10 | 2026-02-19 / 02-23 | Pre-launch early access |
| 1.0.0, 1.0.3, 1.0.4 | 02-23, 03-02, 03-03 | Launch |
| 1.2.1, 1.2.2 | 03-14, 03-15 | |
| 1.3.1–1.3.4 | 03-19 → 03-24 | |
| 1.4.0, 1.4.1 | 03-26, 03-27 | Matches the "Styles" mirror note dated Mar 27 |
| 1.5.1, 1.5.2 | 04-01, 04-02 | Matches "NEW: Snippets!" on Apr 2 |
| 1.6.1–1.6.4 | 04-04 → 04-13 | |
| 1.7.1, 1.7.3 | 04-21, 04-23 | |
| 1.8.3, 1.8.5, 1.8.8 | 04-26, 04-27, 04-29 | |
| 1.9.0, 1.9.1 | 05-07, 05-12 | |
| 2.0.1, 2.0.7, 2.0.9 | 06-03, 06-14, 06-23 | |
| 2.1.3, 2.1.5, 2.1.7 | 07-05, 07-27, 08-07 | |
| 2.2.0, 2.2.4 | 08-14, 08-20 | Tracker dates 2.2.4 to Aug 21 |
| 2.3.1 | 08-29 | Help-centre 2.3.0 notes dated 09-01 |
| 2.4.1 | 09-09 | |
| 2.5.2 | 09-17 | Word cap and Play billing |
| 2.6.2 | 09-28 | |
| 2.7.6 | 10-10 | Dataset ends 10-11 |

After the dataset ends, mirrors supply the rest [search-extract] [apkm], [APKPure], [Uptodown]: 2.7.7 (late October), 2.8.0, 2.8.2, 2.8.3 (by 11-04), 2.8.6 (11-14), 2.8.7 (11-15), 2.8.8 (APKMirror 11-20, APKPure 11-22), 2.9.0 (APKMirror 12-11), **2.9.1 build 190 (APKMirror 12-16)**. Uptodown's dates run several days later because they are that site's upload dates. One GitHub issue in another project independently names a build in this range (2.8.8, on 2026-11-26; already in report 04). [primary]

The review-based dates corroborate the APKPure rows that report 01's second pass marked "unverified" (1.4.1, 1.5.2, 1.7.x, 1.8.5).

### 4.4 Permission list cross-check

Union of what mirror listings show; no manifest was read. [search-extract] [Aptoide], [Softonic], [apkm]

| Permission | Seen on |
|---|---|
| `RECORD_AUDIO` | Aptoide 2.5.2, Softonic |
| `SYSTEM_ALERT_WINDOW` | Aptoide 2.5.2, Softonic |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Softonic; Aptoide (microphone type) |
| `RECEIVE_BOOT_COMPLETED` | Aptoide 2.5.2, Softonic |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `WAKE_LOCK`, `VIBRATE`, `ACCESS_NETWORK_STATE` | Softonic |
| `com.android.vending.BILLING` | Aptoide 2.5.2 only |
| `POST_NOTIFICATIONS`, `INTERNET`, `AD_ID`, install-referrer binding, a custom `com.wispr.flowapp` receiver permission | APKMirror / APKPure (as in report 05) |

Counts differ by site and build; APKMirror shows 21 permissions for an older build. [search-extract]

AppBrain has no page for `com.wispr.flowapp`. [search-extract]

Play Data safety, as cached: may share "Personal info, Financial info and 5 others"; may collect "Personal info, Audio and 5 others"; encrypted in transit; deletion can be requested. Counts differ between regional caches. The section is the developer's own declaration in Google's standard categories, not evidence of any specific data practice. This re-locates the statement report 01 could not re-find. [search-extract] [Play]

---

## 5. Help-centre register

### 5.1 Collections and index files

| ID | Title | Size / note | Tag |
|---|---|---|---|
| 7190508483 | Android (in report 01) | 11 articles: setup (Android Settings), system requirements, install, first dictation, bubble size and shrink, text insertion in messaging apps, session time limits, banking detection, review prompt, Smart Formatting, plans and word limits | [search-extract] |
| 5686269587 | Known Issues (in report 03) | 12 articles ("current problems and status"). Identified: Fake Android Apps Impersonating Wispr Flow; Switching accounts on Android; Why Does Google Play Keep Asking…; Service status alerts; Redirect loops when downloading; Flow fails to detect text fields… on non-QWERTY layouts; "iOS: Missing audio chunks during unstable internet". Five titles not identified | [search-extract] |
| 6359960513 | Troubleshooting | Contains the Focusrite and partial-snippet-paste guides | [search-extract] |
| 3578722149 | Transcription Accuracy & Voice Quality | | [search-extract] |
| 8370538680 | Privacy, Security & Data | | [search-extract] |
| 7303194563 | Using Wispr Flow | | [search-extract] |
| — | `docs.wisprflow.ai/llms.txt` | Machine-readable index of every article by section. Not opened; the best single source for a complete list | [search-extract] |

### 5.2 Articles already in report 01 whose titles or dates changed

| ID | Current title | Date signal | Tag |
|---|---|---|---|
| 6568835559 | Why Wispr Flow Sometimes Removes or Changes Words on Android (Smart Formatting) | 2026-12-11 (explicit) | [search-extract] |
| 1842649381 | Why Does Google Play Keep Asking About Wispr Flow Permissions? | 2026-11-16 (explicit) | [search-extract] |
| 1036674442 | Supported devices and system requirements | ≈2026-12-12 | [search-extract] |
| 2807859589 | Customize Flow Bubble Size and Shrink Behavior on Android | ≈2026-12-12 | [search-extract] |
| 8858845757 | Setup Wispr Flow on Android (Android Settings) | ≈2026-12-17/19 | [search-extract] |
| 5906198129 | Starting Your First Dictation on Android (current) | ≈2026-12-17 | [search-extract] |
| 2296441257 | Starting Your First Dictation on Android (older copy, still live and partly stale) | — | [search-extract] |
| 4760791189 | Free tier weekly dictation limit | indexed 2026-12-23 | [search-extract] |
| 6344532666 | Android system requirements | ≈2026-10-31 | [search-extract] |
| 3400534884 | Snooze the Dictation Bubble | ≈2026-10-18 | [search-extract] |
| 4841123325 | Longer dictation sessions — now up to 20 minutes | ≈late Oct 2026 | [search-extract] |
| 8760230576 | Your Usage tab: Track your dictation stats in Wispr Flow | ≈2026-11-10 | [search-extract] |
| 4909908692 | Banking App Detection Support in Wispr Flow | 2026-12-11 per reports 03 and 05 | [search-extract] |
| 5899191431 | Flow is transcribing in the wrong language | 2026-11-26 per report 03 | [search-extract] |
| 2503460374 | Retry and recover a failed transcription (was "Retry failed transcriptions") | within a week | [search-extract] |
| 4984532368 | Fix slow or failed transcription (was "Fix 'Taking longer than usual'…") | — | [search-extract] |
| 8884408990 | Connect and choose a microphone for Flow | — | [search-extract] |
| 9609615338 | Manage data sharing, cloud storage and local history. Report 02 cites the same topic under ID 4709791908, which today's results did not show | — | [search-extract] |
| 3403001819 | The 'Enjoying Flow?' review prompt on Android: how it works and how to stop it | — | [search-extract] |
| 2250194357 | Customize notification preferences | — | [search-extract] |
| 2809924024 | Install Wispr Flow on Android | — | [search-extract] |
| 5002934560 | Troubleshooting the Flow Bar (Desktop) and Flow Bubble (Android) | — | [search-extract] |
| 3941699399 | Keyboard navigation and screen reader accessibility | — | [search-extract] |
| 6496688316 | Refer friends and earn Flow Pro credit (says "Available on: Mac, Windows and iPhone"; stale for Android 2.9.0) | — | [search-extract] |
| 3152211871 | Set up Wispr Flow for your first dictation | — | [search-extract] |
| 2312866822 | Dictation session time limits on Android. Report 03 cites ID 6216145749 for the same title; today's results showed only 2312866822 | — | [search-extract] |

### 5.3 Articles outside report 01's first-pass source list (47)

Of these 47, **24 are cited in no report at all**, 21 are cited only in reports 02–08, and 2 were added to report 01 in its second pass (kept here because their text could not be re-read). "Row" gives the closest existing inventory row (01 = report 01 section 18, 02 = report 02 section 2), or NEW with the section 7 row it creates. "Cited in reports" was checked by searching reports 01–10 for the article ID. All [search-extract].

| ID | Title | Android-relevant content seen | Row | Cited in reports |
|---|---|---|---|---|
| 5321737861 | What's new in Wispr Flow for Android 2.3.0 | Dated 2026-09-01: text-field reliability, session encryption, 5-minute cap | 01 #43, #61; NEW N27 | 03, 05 |
| 4465314211 | Delete transcripts and history in Wispr Flow | Per-item delete; sign-out as only bulk clear; pruning | 01 #77; NEW N5 | none |
| 8254696706 | Data requests: get a copy of your data or ask us to delete it | Export / deletion by request | NEW N6 | none |
| 7689167034 | Can I upload audio files to Wispr Flow for transcription? | Not supported | 02 #58; NEW N18 for 01 | 02 |
| 4351452717 | Fix a microphone that is silent or unavailable | Android routing, Bluetooth comparison | 01 #87–88 | 04 |
| 3566082841 | Missing first words in transcriptions | Start-of-speech clipping | NEW N16 | 03, 04, 05 |
| 6026477326 | Restore a missing mobile subscription | "Restore Purchases" | NEW N2 | none |
| 4152811715 | Manage billing, invoices and cancellation | Web billing portal (from the title; text not seen) | NEW N3 | none |
| 1128761434 | Request a Flow discount or fix student pricing | Student offer; may need web checkout | NEW N4 | none |
| 2458545840 | FAQs for Flow Pro and Flow Enterprise plans | SSO sign-in errors on Android | 02 #91–92; NEW N11 | none |
| 4218718535 | HIPAA Compliance & Healthcare Use | Android shows locks, cannot sign a BAA | 02 #99; NEW N12 | 02 |
| 9406031800 | Sign up for Flow Enterprise | Sales-led | 02 #93 | none |
| 5070348401 | Growth plan: what's included and how to buy it | Enterprise sales card on Android only for Growth organisations | 02 #91; NEW N12 | none |
| 5721680825 | How to leave a team or enterprise, and what happens to your Flow Pro | Team membership | NEW N13 | none |
| 7810355955 | Email & Sign-In Method Change Requests | Support-only change | NEW N14 | none |
| 1753832329 | Login Issues with Wispr Flow | Rejected passwords, browser sign-in stalls | 01 #6 | 04 |
| 2809372297 | What to do if the app doesn't start up after signing in and clicking "Open Wispr Flow" | Sign-in hand-off | NEW N15 | 04 |
| 8923966034 | Service status alerts: incident banners and slow-dictation notifications | Slow-dictation notices "appear only for active incidents"; platform scope not seen | 02 #118; NEW N19 for 01 | 02 |
| 6203703148 | Redirect loops when attempting to download the app from the Wispr Flow website | Website issue | none (not an app feature) | none |
| 2999006910 | Reset and restart the Wispr Flow app | Content not seen (title only, in the Known Issues and Troubleshooting result lists) | 01 #75 | none |
| 7492559320 | Quit and relaunch Wispr Flow | Mostly desktop | 01 #75 | none |
| 3155947051 | Fix Flow startup and No Model Available errors | Desktop start-up | none | none |
| 3834764683 | Fix connection and network errors | VPN, proxy, DNS filtering on Android | 01 #45; NEW N17 | 03 |
| 7837779518 | Contact support, share feedback or report a transcript | Two drawer forms, attachment rules, draft loss | 01 #85; NEW N7 | none |
| 2225791263 | Email preferences and marketing opt-out | | NEW N8 | none |
| 6901148133 | Transcription suddenly got worse or feels less accurate | Android language steps | 01 #54–55 | none |
| 5949239711 | Speak in 100 languages | | 01 #54 | none |
| 5373093536 | How do I use Smart Formatting & Backtrack | "Android (always applied, no toggle)" | 01 #47–50 | 02, 03 |
| 4518230910 | Why Flow capitalizes words mid-sentence, and how to control it | Capitalisation rules | 02 #22; NEW N20 for 01 | 02 |
| 4816874402 | Troubleshooting Guide for Snippets Pasting Only Part of the Text or Code | Long-snippet paste | 01 #72; NEW N21 | none |
| 1621472516 | Flow fails to detect text fields or inserts incorrectly on non-QWERTY keyboard layouts | Desktop | NEW for 02 | 04 |
| 2772472373 | What is Wispr Flow? | Overview; lists Mac, Windows, Linux, iPhone, iPad, Android | none | 02 |
| 6409258247 | Starting your first dictation (general) | Repeats 3:59 / 4:59 | 01 #18–20 | none |
| 9618237082 | Use and organize notes in Scratchpad | Desktop | 02 #51 | 02 |
| 3529886556 | Using Notes in Wispr Flow for iOS | iOS | 02 #52 | 02 |
| 2440859657 | Disable Scratchpad (Notes) for your organization | Admin | 02 #94 | 02 |
| 3467817258 | Security and privacy overview (reports cite a "Security overview" at ID 3147443438) | | 02 #96–101 | 03, 05 |
| 6274675613 | Privacy mode data retention | Known only from reports 05 and 07; not seen in today's results | 02 #96–98 | 05, 07 |
| 2866786454 | Search your past meetings and shared notes in Notetaker | | 02 #106 | none |
| 5166327995 | Switching to Wispr Flow: Keep All Your Notetakers in One Place (MCP) | | 02 #103 | 02 |
| 3512887047 | Use Notetaker with multiple languages | | 02 #105 | 02 |
| 9454889914 | How to Manage Wispr Flow Notifications on iOS | iOS | 02 #82 | 02 |
| 2356896572 | Review team insights and export usage | Admin | 02 #95 | none |
| 3289651546 | Fix silent dictation with a Focusrite audio interface | Desktop | 02 #71 | none |
| 7890073756 | Partnership and creator collaboration inquiries | | none | none |
| 7669452251 | Accessibility Permission on Android | In report 01's second pass; text not re-found | 01 #10, #53 | 01, 03, 05, 08 |
| 2196559107 | The Plan page on Wispr Flow for Android | In report 01's second pass; current content matches [D-Plans] | 01 #96–97 | 01 |

---

## 6. Corrections to apply to reports 01–10

| Report | Where | Change |
|---|---|---|
| 01 | §1 "Latest version seen" | 2.9.1 (build 190), mirrored 2026-12-16; 2.9.0 on 12-11 |
| 01 | §2 timeline | Add 2.4.1 (by 09-09), 2.5.2 (by 09-17: cap and Play billing), 2.6.2 (by 09-28), 2.7.6 (by 10-10), 2.8.6–2.8.8 (11-14 → 11-20). APKPure-only dates are corroborated by review first-seen dates |
| 01 | §5.5, row 25 | The 20%–100% range is in Wispr's "What's new"; only five steps and the 80% default are field-guide-only |
| 01 | §19, "Weekly reset time" | Resolved: Sunday 23:45 UTC; "12 a.m. PT" is a desktop label |
| 01 | §10 | "Connecting or removing an audio device stops recording" conflicts with the Android microphone article ("keeps recording … without restarting"; stops only if the active mic disappears, then offers Insert) |
| 01 | §6 item 6, row 72 | Snippets: formatted text in compatible apps, plain text elsewhere |
| 01 | §9, row 82 | Scratchpad absence now rests on two current sources |
| 01 | §13.3, row 98 | "No default trial" conflicts with reviewer reports of a 2-week trial; mark assume present |
| 01 | row 86 | Referral includes an invite list and "Remind them"; the referral help article is stale for Android |
| 01 | row 99 | "Session Limits" channel not re-found |
| 01 | row 81 | Keep, with the note that users did not have it through 2026-09-23 |
| 02 | rows 34, 49 | A "Gen Z" style exists outside Android; Android snippet formatting updated |
| 03 | row 16; 05 row 19 | The Auto-detect conflict is not reproducible; three current articles say no Auto-detect on Android |
| 03, 04 | privacy rows | "No local-history options" was true through September 2026; December docs describe three options |
| 04 | row 34, §2.8 | Sound toggle: resolved, none |
| 05 | §8.1 "Billing" | Wrong for December 2026: Google Play billing is live. The "2.9.1 (build 190)" row is right |
| 05 | §12 item 21 | "Clear history only by signing out" is stale if Local data storage is available |
| 07 | row 6, line 53 | "Over 130 apps across 9 regions" not reproducible; give no count |
| 10 | row 34 | Sound claim can be upgraded to confirmed |

---

## 7. Items with no row in report 01 section 18 or report 02's inventory

These should be added to the parity checklist. "Wispr" is the December 2026 state; all tags as in sections 2–5.

| # | New parity row | Wispr on Android | Just Talk target |
|---|---|---|---|
| N1 | Forced update gate | Non-dismissable "Update Required"; dictation blocked | Never hard-block local dictation on an update |
| N2 | Restore purchases / resubscribe | Present | Present if paid tiers exist |
| N3 | Billing portal, invoices | Web only | Link out or in-app receipt list |
| N4 | Discount requests | Support ticket; may force web checkout | Self-serve |
| N5 | Clear all history | No button (sign-out or "never store") | One-tap clear, plus per-item and by date range |
| N6 | Data export / deletion request | Support ticket | In-app export and delete |
| N7 | Report an issue / Share feedback forms | Present; drafts lost on leaving | Present; keep drafts |
| N8 | Email / marketing preferences | Present (web) | Off by default |
| N9 | Dictation cloud storage switch | Conflicting; **assume present** | Explicit, default off |
| N10 | Context-awareness switch | Not documented; **assume present** | Global and per-app |
| N11 | SSO sign-in, organisation-enforced | Present | Out of scope for v1; note for teams |
| N12 | Organisation / HIPAA locked settings | Present (read-only) | Out of scope for v1 |
| N13 | Join or leave a team | Present | Out of scope for v1 |
| N14 | Change e-mail or sign-in method | Support ticket | Self-serve, or no account at all |
| N15 | Browser sign-in hand-off | Present (in-app browser tab since 2.2.4) | Avoid by not requiring an account |
| N16 | Start-of-speech capture | Known problem with Bluetooth ("can miss the start") | Pre-roll buffer |
| N17 | Network diagnostics | Article only | Built-in connection test |
| N18 | Audio-file transcription | Not supported | Candidate differentiator |
| N19 | Service-status notices | Incident banners exist; Android scope not seen | In-app status for cloud engines |
| N20 | Capitalisation control | Rules only | User setting, per language |
| N21 | Long-snippet insertion | Partial-paste failures documented | Chunked, verified insertion |
| N22 | Shake to summon the bubble anywhere | **Removed** (≤1.7.x) | Offer as an optional gesture |
| N23 | Theme / dark mode | Absent | Follow system, plus manual |
| N24 | Usage meter with number and reset time | Level-only bar; **assume number present** | Exact count and local reset time |
| N25 | Referral with reminders | **Assume present** (2.9.0) | Optional; never on the bubble |
| N26 | Sound volume source | Follows a system stream; no toggle | Toggle, volume, alternative haptic |
| N27 | Per-version release notes | One article (2.3.0) in ten months | In-app changelog for every release |

---

## 8. Design implications for Just Talk

1. **Rebuild the parity checklist from section 2 and section 7, not from the field guide.** The field guide's content has not changed since 2026-06-18 (its two later commits only touched packaging and a preview image). It is out of date on billing, tablets and Chromebooks, work profiles and the keyboard-free switch, and (per report 03) on the privacy toggle. [primary] [FG], [FG-commits]
2. **Treat five rows as "assume present" and build them anyway:** Local data storage (keep / 24 h / never), a cloud-storage switch, a context-awareness switch, a numeric usage meter, and a sign-up trial. Each is cheap, and each is something reviewers asked Wispr for.
3. **Language handling is the clearest gap.** Wispr has no "detect any language" entry and no switch on the bubble; users ask for both ("change the language directly in the floating bubble", 2026-07-03). Ship auto-detect, a pinned-language chip on the bubble, and per-app language memory.
4. **Give users controls that Wispr documents as fixed:** sound toggle and volume, haptic toggle, cleanup level including verbatim, session length with a visible timer, snooze duration, theme. Sound, cleanup, session length and snooze duration are documented as fixed; no haptic or theme setting was found.
5. **Keyboard-independence should be the default, not an optional switch.** Wispr added the switch about six months after launch, with no changelog entry I could find. Support hardware keyboards, DeX, tablets and Chromebooks as first-class, and bring back an explicit "summon the bubble anywhere" gesture, which Wispr removed and users still request.
6. **Privacy settings must be complete on day one and must not move.** Wispr's toggles were renamed (Privacy Mode → Improve the model for everyone), added (Cloud Sync, on by default) and re-scoped within ten months, and one reviewer objected to where a toggle was placed. Fix the names, default everything to off, and show a per-dictation record of what was read and sent.
7. **Say what changed, every release.** No changelog entry was found for the word cap, Play billing or several settings (section 4.2). In the review data, a keyword count of cap complaints goes from five in the six months to late August to four to seven a day on 2026-09-22 to 09-25. An in-app changelog and advance notice of any limit change are low-cost trust features.
8. **If Just Talk ever meters usage, show the number, the reset time in local time, and never throttle.** Wispr shows a bar against the soft limit, slows dictation at 1,000 words, and resets at 23:45 UTC, which is mid-afternoon on Sunday in California and early Monday in India.
9. **Keep one source of truth for help text.** Wispr's help centre contradicts itself on languages, privacy settings, session length, word limits and referrals because old and duplicate articles stay live. Generate help from the same strings the app uses, and version it.
10. **Never gate local work on an update.** Wispr's "Update Required" prompt blocks dictation until the user updates. With an on-device engine, Just Talk should keep working and merely recommend the update.
11. **Sensitive-app handling should be visible and editable.** Wispr's list is not published or editable, and its docs say detection can be briefly unavailable. Ship a readable default list of at least the same size, let users add and remove apps, and explain that hiding the bubble does not stop banking apps from objecting to an enabled accessibility service (reviewers report banks refusing to open at all).
12. **Audio routing:** keep recording through a route change and offer the captured text if the microphone disappears. Add a pre-roll buffer so Bluetooth headsets do not lose the first words.
13. **Use public, lawful sources only.** Projects that modify Wispr's app or change how it is licensed are not linked or relied on here and must not inform Just Talk's code or design. The brief requires original work.

---

## 9. Unresolved

1. **Exact label and location of the keyboard-free switch.** Existence is confirmed by docs and two GitHub issues; the string is not.
2. **Opacity step count and default** (five steps, 80%) — field guide only.
3. **Whether Local data storage is available to every Android account** or only some ("where available", "subject to" organisation rules), and when it shipped.
4. **Whether a dictation cloud-storage switch still exists on Android.** Users saw one in June and September; December docs say there is none.
5. **Date of "Context-Aware Dictation" on Android** (best reading: late November 2026, beside Canto-2), the text and date of the "Accessibility Permission on Android" article, and whether any Android off-switch is rolling out.
6. **Whether new Android accounts get a Pro trial.** Docs (via report 01) say no; five reviewers between May and October 2026 describe a two-week or 14-day trial.
7. **Whether the app shows a word count.** Docs say level only; one reviewer saw "168 words remaining".
8. **The 2,500 / 3,000 Android limits** on a still-live page: an older default, an experiment group, or an error.
9. **Banking list size and membership.** No count is published in current extracts.
10. **Release notes for 2.4.x–2.9.1.** Mirrors show only generic text. The possible 2.9.1 note about keyboard-dependent bubble visibility is unconfirmed.
11. **Five of the twelve Known Issues titles**, and the full article list in `llms.txt`.
12. **Microphone route change mid-dictation:** two Wispr articles disagree.
13. **Auto-detect residue:** I could not see the page text that reports 03 and 05 read on 2026-11-26. Every extract retrieved today says there is no Auto-detect on Android, but the earlier reading cannot be positively refuted without the page.
14. **Everything here is documentary.** Help-centre text was seen only as search summaries, the review data stops on 2026-10-11, and nothing was checked on a device. A 30-minute hands-on pass through Settings on 2.9.1 would close items 1–4 and 7.

---

## Sources

**Read directly on GitHub [primary]**

[FG]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[FG-commits]: https://github.com/vkorost/wispr-flow-field-guide/commits/main/
[rev-csv]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/data/raw_reviews.csv
[OW-71]: https://github.com/RohitAg13/openWispr/issues/71
[FL-11]: https://github.com/raviumeshkulkarni-web/Fluence-Android/issues/11

- Field guide, Android chapter and commit list: [FG], [FG-commits] (seven commits; content from 2026-06-18, later commits on 08-15 and 11-03 are packaging only)
- Store-review dataset, 7,007 reviews, Android subset 4,119 (2026-02-19 → 2026-10-11): [rev-csv]. Searched by keyword; quotes are verbatim from the `review_text` field with the review's date and `app_version`
- Third-party issue threads that describe Wispr's settings in passing: [OW-71] (2026-09-28), [FL-11] (2026-09-14)

**Wispr help centre, seen as search summaries [search-extract]**

[D-WrongLang]: https://docs.wisprflow.ai/articles/5899191431-flow-is-transcribing-in-the-wrong-language
[D-Lang]: https://docs.wisprflow.ai/articles/3191899797-use-flow-with-multiple-languages
[D-Worse]: https://docs.wisprflow.ai/articles/6901148133-transcription-suddenly-got-worse-or-feels-less-accurate
[D-SmartFmt]: https://docs.wisprflow.ai/articles/6568835559-why-wispr-flow-sometimes-removes-or-changes-words-on-android-smart-formatting
[D-SFB]: https://docs.wisprflow.ai/articles/5373093536-how-do-i-use-smart-formatting-and-backtrack
[D-Privacy]: https://docs.wisprflow.ai/articles/9609615338-private-cloud-sync-and-data-sharing-preferences-in-wispr-flow
[D-Switch]: https://docs.wisprflow.ai/articles/1846165703-switching-accounts-on-android
[D-Delete]: https://docs.wisprflow.ai/articles/4465314211-delete-transcripts-and-history-in-wispr-flow
[D-DataReq]: https://docs.wisprflow.ai/articles/8254696706-data-requests-get-a-copy-of-your-data-or-ask-us-to-delete-it
[D-Retry]: https://docs.wisprflow.ai/articles/2503460374-retry-failed-transcriptions
[D-FirstOld]: https://docs.wisprflow.ai/articles/2296441257-Starting-Your-First-Dictation-on-Android
[D-Mic]: https://docs.wisprflow.ai/articles/9192039587-using-wispr-flow-discreetly-microphone-guide
[D-MicChoose]: https://docs.wisprflow.ai/articles/8884408990-connect-and-set-up-external-audio-devices
[D-Session]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[D-Session2]: https://docs.wisprflow.ai/articles/6216145749-dictation-session-time-limits-on-android
[D-Session20]: https://docs.wisprflow.ai/articles/4841123325-longer-dictation-sessions-now-up-to-20-minutes
[D-HandsFree]: https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free
[D-Setup]: https://docs.wisprflow.ai/articles/8858845757-setup-wispr-flow-on-android-android-settings
[D-Trouble]: https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing
[D-Bubble]: https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android
[D-Snooze]: https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble
[D-NotifReply]: https://docs.wisprflow.ai/articles/5090227041-dictating-in-notification-reply-boxes-and-browser-address-bars
[D-Banking]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[D-Context]: https://docs.wisprflow.ai/articles/4678293671-feature-context-awareness
[D-Styles]: https://docs.wisprflow.ai/articles/2368263928-how-to-setup-flow-styles
[D-Dict]: https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary
[D-Snip]: https://docs.wisprflow.ai/articles/5784437944-create-and-use-snippets
[D-Plans]: https://docs.wisprflow.ai/articles/4877130308-plans-upgrades-and-word-limits-on-android
[D-FreeLimit]: https://docs.wisprflow.ai/articles/4760791189-free-tier-weekly-word-cap-and-bonus-words-remove-desktop-trial-experiment
[D-LimitReset]: https://docs.wisprflow.ai/articles/3715544288-weekly-word-limit-not-resetting-troubleshooting-guide
[D-Restore]: https://docs.wisprflow.ai/articles/6026477326-restore-purchases-on-wispr-flow-for-ios
[D-Fake]: https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow
[D-Refer]: https://docs.wisprflow.ai/articles/6496688316-how-to-find-your-referral-link
[D-Discount]: https://docs.wisprflow.ai/articles/1128761434-flow-discounts
[D-ProFAQ]: https://docs.wisprflow.ai/articles/2458545840-FAQs-for-Flow-Pro-team-and-Flow-Enterprise-plans
[D-HIPAA]: https://docs.wisprflow.ai/articles/4218718535-hipaa-compliance-healthcare-use
[D-Devices]: https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements
[D-SysReq]: https://docs.wisprflow.ai/articles/6344532666-android-system-requirements
[D-Reset]: https://docs.wisprflow.ai/articles/2999006910-reset-and-restart-the-wispr-flow-app
[D-Nav]: https://docs.wisprflow.ai/articles/5096240724-navigating-the-wispr-flow-app-desktop-ios-and-android
[D-Usage]: https://docs.wisprflow.ai/articles/8760230576-your-usage-tab-track-your-dictation-stats-in-wispr-flow
[D-Support]: https://docs.wisprflow.ai/articles/7837779518-getting-help-with-wispr-flow-reporting-flagging-and-contacting-support
[D-Notif]: https://docs.wisprflow.ai/articles/2250194357-customize-notification-preferences-by-category
[D-Android230]: https://docs.wisprflow.ai/articles/5321737861-what-s-new-in-wispr-flow-for-android-2-3-0
[D-KnownIssues]: https://docs.wisprflow.ai/collections/5686269587-known_issues
[D-AndroidColl]: https://docs.wisprflow.ai/collections/7190508483-android
[D-llms]: https://docs.wisprflow.ai/llms.txt
[D-Trial]: https://docs.wisprflow.ai/articles/7140488640-trial-end-value-summary-in-wispr-flow
[D-Cmd]: https://docs.wisprflow.ai/articles/4816967992-how-to-use-command-mode

- Languages: [D-WrongLang], [D-Lang], [D-Worse] · Formatting: [D-SmartFmt], [D-SFB] · Privacy and history: [D-Privacy], [D-Switch], [D-Delete], [D-DataReq], [D-Retry]
- Audio: [D-FirstOld], [D-Mic], [D-MicChoose] · Sessions: [D-Session], [D-Session2], [D-Session20], [D-HandsFree]
- Setup and bubble: [D-Setup], [D-Trouble], [D-Bubble], [D-Snooze], [D-NotifReply], [D-Banking] · Features: [D-Context], [D-Styles], [D-Dict], [D-Snip]
- Plans: [D-Plans], [D-FreeLimit], [D-LimitReset], [D-Restore], [D-Fake], [D-Refer], [D-Discount], [D-ProFAQ], [D-HIPAA]
- Platform and shell: [D-Devices], [D-SysReq], [D-Reset], [D-Nav], [D-Usage], [D-Support], [D-Notif]
- Release notes and indexes: [D-Android230], [D-KnownIssues], [D-AndroidColl], [D-llms]
- Relied on through report 01, not re-read today: [D-Trial], [D-Cmd]
- Other article URLs follow the pattern `https://docs.wisprflow.ai/articles/<ID>` with the IDs in section 5.3

**Wispr site, store and trackers [search-extract]**

[W-WhatsNew]: https://wisprflow.ai/whats-new
[W-Notetaker]: https://wisprflow.ai/notetaker
[W-Data]: https://wisprflow.ai/data-controls
[Play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp
[apkm]: https://www.apkmirror.com/apk/wispr-ai-inc/wispr-flow-ai-voice-to-text/
[APKPure]: https://apkpure.com/wispr-flow-ai-voice-to-text/com.wispr.flowapp/versions
[Uptodown]: https://wispr-flow.en.uptodown.com/android/versions
[Aptoide]: https://wispr-flow.en.aptoide.com/app
[Softonic]: https://wispr-flow-ai-voice-to-text.en.softonic.com/android
[IndieTower]: https://indietower.com/apps/android/com.wispr.flowapp
[Releasebot]: https://releasebot.io/updates/wispr-flow
[RelSh]: https://releases.sh/wispr-flow
[SpeakUp]: https://getspeakup.app/blog/turn-off-wispr-flow-context-awareness/

- Wispr: [W-WhatsNew] (same content at roadmap.wisprflow.ai), [W-Notetaker], [W-Data] · Store: [Play]
- Version and permission mirrors: [apkm], [APKPure], [Uptodown], [Aptoide], [Softonic] · Store tracker: [IndieTower]
- Changelog trackers: [Releasebot] (104 notes, last updated 2026-12-20), [RelSh]
- Unconfirmed third-party claim that an Android context switch is "rolling out": [SpeakUp]

**Source credibility**

- **Review dataset.** Real, dated, versioned user text, read directly. Strong for "a user saw X on version Y on date Z"; weak for absence, and it ends on 2026-10-11, before 2.7.7–2.9.1.
- **Help centre via search summaries.** Authoritative in intent, but old and duplicate articles stay live, and I saw summaries rather than pages. Explicit dates were available for only three articles.
- **"What's new".** Official, but its version labels mix platforms and several Android changes never appear on it.
- **APK mirrors.** Good for version numbers and upload dates, inconsistent on permission lists, silent on release notes.
- **GitHub issues from other dictation projects.** Independent but second-hand, one sentence each.
