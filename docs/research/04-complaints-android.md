# 04 — Android-specific complaints, bugs and friction with Wispr Flow

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

Report 4 of 10 for **Just Talk**, an independent design for an Android-only AI dictation app.
Compiled 2026-12-23. Scope: publicly observable behaviour, first-party documentation, press, store reviews and open-source issue trackers. No proprietary code or assets were examined. Complaints are users' reports, not verified faults.

## 0. How to read this report

**Claim tags**

- **[primary]** — Wispr's own help centre, website, changelog, status page or Play listing; Google/Android documentation; a public issue tracker read directly.
- **[secondary]** — press, review sites, review aggregators, store reviews quoted by a third party, forum posts.
- **[inference]** — my reasoning. Treat as a hypothesis to test, not a fact.

**Method limits that affect confidence (read this first)**

1. Only GitHub-hosted pages could be read directly, and nothing was tested on a device. Everything from `docs.wisprflow.ai`, `play.google.com`, `9to5google.com` and other hosts was seen as search-index extracts. Quotes from them are **as extracted by the search index** and may be truncated or lightly normalised. Four GitHub pages were read directly and are marked "read directly".
2. Nothing was retrievable from Reddit, X/Twitter or YouTube. No Reddit, X or YouTube evidence appears in this report. That is a gap, not a finding of absence.
3. The largest quantitative source, [wispr-reviews-site.vercel.app][rev], is the front end of a public GitHub repository ([abhinavgupta0809/wispr-reviews][rev-repo]) holding 7,007 Google Play and App Store reviews (4,119 Android), 2025-05-23 → 2026-10-11, with full text, dates, versions and LLM-assigned labels. The labels were checked against 120 hand-labelled reviews (94% label agreement, 90% category agreement; 50% for Reliability & Bugs; Setup and Battery untested). Play was scraped through the US endpoint only. Counts below are from the Android rows unless stated; see addendum 12. *(corrected 2026-12-24, addendum 12)*
4. Wispr's help centre changes quickly and contradicts itself in places (noted inline). Article ages are as reported by the search index in December 2026.
5. A second checking pass on 2026-12-23 re-checked 50 claims with fresh searches and direct reads of GitHub and AOSP source. Statements it changed or could not corroborate are marked "second pass" inline; the full table is in the [Verification log](#verification-log-second-pass-2026-12-23) at the end. That pass had the same reading limit.

**Baseline facts**

- Wispr Flow for Android launched 2026-02-23 as "early access", free with no usage caps ([TechCrunch, 2026-02-23][tc]; [9to5Google, 2026-02-23][9to5]; [Wispr changelog][launchlog]). [primary/secondary]
- It is a floating "Flow Bubble" over the user's existing keyboard, not an IME. Wispr's Android FAQ: "On Android, Flow does not use a keyboard." ([wisprflow.ai/android][wandroid]; the sentence is as extracted in the first pass and was not re-found, but the bubble-over-keyboard design is confirmed by Wispr's page, press and the field guide) [primary]
- Package `com.wispr.flowapp` (confirmed by Wispr's fake-apps article). The Android 13 minimum and the overlay requirement are confirmed by Wispr's own docs. Versions 2.8.4, 2.8.6 and 2.8.8 are referenced in public GitHub issues from November–December 2026 ([EnviousWispr #668][env668]; [SandFly #271][sf271], both read directly). [secondary]
- Store standing: Play listing snapshots show 4.6–4.8★ and 1M+ downloads, with review counts between about 4K and 24K depending on snapshot date and locale ([Play listing][play]; re-confirmed in the second pass, most recent snapshots 4.6–4.7★ from about 23.6–23.9K reviews). AppBrain is reported to show 4.37/5 from 9.8K ratings and about 1.5M downloads ([AppBrain][appbrain]; not re-found in the second pass). It won "Best Innovative App" in Google Play's Best of 2026 (US), announced 2026-11-17 ([Google blog][gbest]; confirmed). [primary/secondary]
- The third-party review analysis puts Android at 3.77★ against 4.42★ on iPhone, and says 81% of "dictation fails, hangs or does not paste" complaints come from Android although Android is 59% of the reviews ([review analysis][rev]). These are means over the written reviews in that dashboard's sample, not store ratings (the Play listing shows 4.6–4.8★), so they are not comparable with the bullet above. [primary: computed from the open dataset; means of written reviews, not store ratings] *(corrected 2026-12-24, addendum 12)*
- A second automated aggregator that summarises low-star Play reviews shows no review text and gives inconsistent counts, so it is not used. [secondary, unverified]

The product is well liked overall. The complaints below are concentrated in a few areas that an Android-native design can address directly.

---

## 1. Ranked issue list (summary)

Ranking is frequency × severity, using the evidence available. "Documented" means Wispr has a help article or changelog entry for the failure mode. The numbers in the # column are the second-pass order. Addendum 12 §4 re-ranks the list on Android rows only: lost or unlanded words stay first, then setup, sign-in, wrong words, and the disappearing bubble. *(corrected 2026-12-24, addendum 12)*

| # | Issue | Severity | Frequency signal | Documented by Wispr? | Status at Dec 2026 |
|---|-------|----------|------------------|--------------------|--------------------|
| 1 | Dictation finishes but text does not land (clipboard fallback, silent loss, duplicates, draft overwritten) | Critical | 512 Android reliability complaints at 2.39★; 134 say nothing came back or it was not pasted [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes — 4 articles | Partly mitigated; still documented as current behaviour |
| 2 | Bubble disappears / service killed / accessibility silently revoked | Critical | 93–96 of 264 Android bubble reviews on a full read, plus 22 "permissions switch off" reviews under setup [rev-repo]; whole OEM help section *(corrected 2026-12-24, addendum 12)* | Yes | Auto-recovery added May–Aug 2026; OEM kills still documented |
| 3 | Cloud-only: no offline, hangs on weak mobile data, start delay, clipped first words | High–Critical | About 20 Android reviews on offline or weak signal; 14 on dropped first words; the top-voted review (👍107) asks for local caching [rev-repo]. Also named by Android Police (×2) and 9to5 commenters *(corrected 2026-12-24, addendum 12)* | Yes | Unchanged; offline "unavailable" |
| 4 | Setup friction: 3 permissions + battery + OEM autostart, traps in the flow | High | 154 Android complaints at 1.70★: overlay step stuck 26, practice step stuck 23, permissions switch off 22 [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Unchanged in structure |
| 5 | Privacy and trust: an always-on accessibility service, and cloud audio | High | 147 Android complaints at 1.86★; about a third name accessibility or screen reading [rev-repo]; a 9to5Google reader comment *(corrected 2026-12-24, addendum 12)* | Partly | Disclosure text; Android has a basic Privacy Mode toggle (now labelled "Improve the model for everyone") with fewer controls than desktop/iOS. No local-history option through September 2026; December docs describe one (keep / 24 h / never) *(corrected 2026-12-24, addendum 13)* |
| 6 | Pricing: "free, no caps" early access became a 1,000-word weekly cap | High | 46 Android word-limit complaints in the week of 21 Sep against about 0.2 per 100 reviews before; 21% of post-cap reviews complain of price or limit; 32 say there was no warning [rev-repo] *(corrected 2026-12-24, addendum 12)*; pricing-page change independently dated 2026-09-21 | Yes (limits doc) | In force; public pages no longer state a number |
| 7 | Bubble gets in the way: covers UI, lingers, appears everywhere, loses position | Medium–High | 51–54 of 264 Android bubble reviews; 10 ask for per-app control [rev-repo]; the two "only gripes" of the most favourable professional reviewer *(corrected 2026-12-24, addendum 12)* | Partly | Shrink/opacity/snooze added; no per-app control |
| 8 | Nags: system "displaying over other apps" notice and the app's own permanent notifications *(corrected 2026-12-24, addendum 12)* | Medium | About 34 Android reviews; 5 uninstalled over the system notice. No review complains of the review prompt or sounds [rev-repo]; 3 help articles | Yes | Unchanged |
| 9 | Sign-in failures *(corrected 2026-12-24, addendum 12)* | Medium–High | 116 Android complaints at 1.41★, the lowest-rated category; half in Feb–Mar, still present in Oct. No complaint about sign-out deleting data [rev-repo] | Yes | Sign-in fixes Aug–Sep 2026 |
| 10 | Banking and payment apps refuse to run, or show a security warning, while its accessibility service is enabled *(corrected 2026-12-24, addendum 12)* | Medium | 45 Android reviews, Feb → Oct 2026; none complain that Flow hides its bubble [rev-repo] | Yes | Not fixed by bubble-hiding |
| 11 | Android feature gap vs desktop/iOS (Command Mode, Scratchpad, rich snippets, fuller privacy controls, history sync) | Medium | 81 Android parity complaints; dictionary 26, styles 20, snippets 9; 19 parity feature requests [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Partly closed |
| 12 | One trigger only: no keyboard, hardware key, tile, widget, Wear OS, voice trigger; needs the soft keyboard on screen by default | Medium | 60 Android reviews ask for a keyboard or a keyboard microphone: the largest feature request [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Mostly unchanged; an optional setting now shows the bubble without the keyboard *(corrected 2026-12-24, addendum 13)* |
| 13 | Device exclusion: Android 13+, accelerometer, tablets/foldables/Chromebooks/Go | Medium | ~32% of active devices below Android 13; ≈30 Android reviews across Chromebook, tablets, DeX and "not compatible" [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Unchanged |
| 14 | Over-editing with no off switch (Smart Formatting always on) | Medium | Play/AppBrain reviews; help article; 19 over-editing complaints at 3.37★ [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Unchanged |
| 15 | Language handling: no per-dictation switch, wrong language, weak regional languages | Medium | 133 Android complaints at 2.62★; Hindi/Hinglish 31, other Indian languages 34 [rev-repo]; 2 help articles *(corrected 2026-12-24, addendum 12)* | Yes | No Auto-detect on Android; the "automatic detection" page is an older leftover *(corrected 2026-12-24, addendum 13)* |
| 16 | Five-minute session cap with no timer | Low–Medium | Help article; ≈9 reviews name the cap, ≈21 report a long dictation lost [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Unchanged |
| 17 | Microphone and Bluetooth: no input picker, Bluetooth "less reliable" | Low–Medium | Help articles; 2 Bluetooth, 5 media-pause reviews [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Unchanged |
| 18 | Incompatible with a third-party screen reader's braille keyboard (bubble invisible; no clickable node reported) | Low volume, High for those affected | SandFly #271 (one report); 1 TalkBack trap during setup, 53 accessibility praise reviews [rev-repo] *(corrected 2026-12-24, addendum 12)* | No; Wispr says Flow is tested with TalkBack only | Worked around by the other project |
| 19 | Work profiles and managed devices | Low | Help article; 2 Android reviews [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Unsupported |
| 20 | Ecosystem trust: impersonator apps; a multi-day Android dictation incident (about 2 d 17 h) | Low | Help article; status-page mirrors; 2 look-alike mentions; worst week 3 Aug 2026 at 2.75★ [rev-repo] *(corrected 2026-12-24, addendum 12)* | Yes | Ongoing / resolved |
| 21 | Wrong words: accuracy complaints and decline over time | High | 296 Android complaints at 2.89★; 251 "got worse" claims [rev-repo] | Not assessed here | Missing from the second-pass list; see addendum 12 §5.21 *(corrected 2026-12-24, addendum 12)* |

---

## 2. Issues in detail

### 2.1 Dictation finishes but the text does not land

**What happens.** The user speaks, transcription completes, and the text is not in the field. Variants:

- **Clipboard fallback.** Flow copies the text and expects a manual paste. The help article says that when insertion fails the transcript "is copied to the clipboard before the error appears and remains in the app's History", with a Paste action on the bubble or long-press → Paste ([Fix text not pasting][dpaste]). A Copy button appears "only when insertion can't be confirmed" and lasts about 5 seconds ([same][dpaste]). [primary]
- **Silent loss.** "Some insertions in WhatsApp and Telegram can't be verified, so no clipboard notification or copy button may appear even when text is missing" ([messaging apps article][dmsg]; wording as extracted in the first pass — second-pass extracts of the same help pages speak of insertion that cannot be confirmed and say a Copy button appears in that case, including when no confirmation arrives, so treat the "no notice at all" variant as documented once and not re-confirmed). Launcher search, Settings search and dialer screens can also fail to receive text ([Fix text not pasting][dpaste]). [primary]
- **Duplicates.** "Some apps report a paste failure even though the text landed, and pasting again duplicates it" ([non-QWERTY/insert article][dnq]). Flow deliberately avoids automatic retries "because a stalled app could otherwise produce a late duplicate" ([messaging apps article][dmsg]). [primary]
- **Existing draft overwritten or text misplaced (conflicting, unverified).** In the first pass's extract, the setup guide warns that dictating with the cursor in the middle or at the start of an existing draft "can replace that draft text in some apps" and recommends dictating at the end of the field or into an empty one ([Android setup][dsetup]). The second pass could not re-find that sentence. Its extracts of the current help pages say the opposite for the recovery path (paraphrased from the extracts): Flow does not replace existing field contents, adds text at the end when it cannot determine cursor placement, and leaves non-empty or unreadable fields untouched. The failure that is documented today is therefore misplacement (appended at the end instead of at the cursor) or a refusal to insert; outright overwrite may be older behaviour. Needs a hands-on test before it is quoted as a current Wispr defect. [primary, conflicting]
- **Wrong field.** The changelog lists a fix for "text landing in the wrong input field when switching between fields quickly" ([What's new][wnew]). [primary]
- **Timing sensitivity.** Dictating while the keyboard is still sliding in or out can misplace text; users are told to tap the field so the cursor blinks, "including after sending a message or switching chats" ([messaging apps article][dmsg]). [primary]
- **Chrome address bar** "can reject insertion and trigger clipboard recovery" (help centre; surfaced alongside [notification replies and address bars][dreply] and [bubble troubleshooting][dbubble]). [primary]

**User and press quotes**

- Google Play review (US listing, undated in extract): dictation on "a Samsung or Android" is copied to the clipboard instead of the message field, and "It's been like this for months and they still haven't fixed it." ([Play listing][play]) [secondary]
- Google Play review (2026-09-12, 3★, v2.3.1, 👍16): "Instead of just quickly inserting your text, it just sends it over to the clipboard […] It doesn't do it pretty frequently too." The last sentence is ambiguous; do not read it as "rare". ([open dataset][rev-repo], `5d1eff7a`) [primary] *(corrected 2026-12-24, addendum 12)*
- Make Tech Easier hands-on (2026): the most common issue is a paste bug; "When that happens, you need to copy and paste it manually." The reviewer also reports that switching apps mid-session can drop the dictation connection and that closing and reopening the app usually restores it ([Make Tech Easier][mte]). [secondary]
- Counter-signal: one Play reviewer says they "never 'lost' a dictation" because failures stay retrievable ([Play listing][play]). [secondary]

**Devices / OS.** Not device-bound. Samsung is named in the Play review. App-bound: WhatsApp, Telegram, Messenger, Signal and Slack have a dedicated article ([messaging apps][dmsg]); Wispr says "a small number of apps with custom input systems may not yet be supported" ([Android FAQ][wandroid]). A separate open-source bubble app documented the same class of failure in Samsung Notes "custom-canvas" editors on a Galaxy S26 Ultra running Android 17 ([EnviousWispr #668][env668], read directly; that issue reports Wispr Flow itself worked in that editor). [primary/secondary]

**Frequency.** Highest of any category: 512 Android complaint reviews at 2.39★ (592 on both platforms by the dashboard's primary-label rule, 81% of them Android). The category label agreed with hand labels in only 9 of 18 test cases, so treat the total as a wide bucket. ([open dataset][rev-repo]) [primary] *(corrected 2026-12-24, addendum 12)*

**Severity.** Critical. It affects the product's main job, and the silent variant costs the most trust.

**Wispr's response.** Four help articles; clipboard and History as a safety net; a wrong-field fix in the changelog; no automatic retry by design. Still described as current behaviour in articles updated late 2026. [primary]

**Root cause (Android).** [inference, with platform facts]

- A non-IME app has only indirect ways to write into another app: accessibility actions on a node (`ACTION_SET_TEXT`, which replaces the whole field value — AOSP documents it as "sets the text of the node ... will also put the cursor at the end of text" — and `ACTION_PASTE`, which depends on focus and the clipboard), or the clipboard itself. Custom editors, WebViews and game-engine UIs often expose no usable node or do not report success, so the caller cannot confirm the result. That matches "cannot be verified", "replace that draft text", and the duplicate-on-retry warning. Wispr's Play listing states the constraint directly: "Android does not provide a standard API for third-party apps to detect text field focus or insert text into other apps" ([Play listing][play]; the sentence was matched on listing pages in the second pass but not re-read in full; the same disclosure says the service is used "exclusively for detecting text fields" and "inserting dictated text"). [primary for the quote]
- That statement is true for ordinary apps but not for input methods. An IME inserts at the cursor through `InputConnection.commitText`, in every app that accepts typing. Since API 33 an accessibility service can also obtain a restricted input connection: `InputMethod.AccessibilityInputConnection.commitText` is "Added in API level 33" and commits text and moves the cursor ([Android reference][aic]). Confirmed against AOSP in the second pass: `android.accessibilityservice.InputMethod`, `AccessibilityService.onCreateInputMethod()` and `FLAG_INPUT_METHOD_EDITOR` are in the Android 13 public API list and absent from Android 12L; the source comment says that with no composing text "the new text is inserted at the cursor position, removing text inside the selection if any". [primary]
- EnviousWispr #668 also makes statements about how Wispr Flow is built. It does not say how they were established. They are unverified and were not used for this design, so they are not repeated here. [secondary, unverified]

**What Just Talk should do.** See §4.1. In short: a layered insertion engine with a real IME path, a check after each write that may answer "cannot tell" *(corrected 2026-12-24, addendum 14)*, a visible outcome every time, and a ledger so nothing is ever lost.

---

### 2.2 Bubble disappears; service killed; accessibility silently revoked

**What happens.** The bubble stops appearing, usually after the phone's battery manager kills the process, after an update, after a force-stop, or after the OS turns the accessibility service off.

- "Some Android manufacturers restrict background apps aggressively, which stops the Flow Bubble from appearing" ([bubble troubleshooting][dbubble]). [primary]
- On OnePlus, Xiaomi, Huawei, OPPO, vivo and Samsung devices: "The system may silently revoke Flow's accessibility permission; the bubble then shows a warning triangle and you get a notification" ([re-verify permissions][drev]). A sibling article words it as battery management that can "silently stop Flow's background service or pause its accessibility permission" ([messaging apps article][dmsg]). [primary]
- "Flow can't restore accessibility on its own once it has been turned off" and "Restarting cannot grant revoked permissions" ([work profiles][dwork]; [re-verify permissions][drev]). [primary]
- After a force-stop "Android blocks that restart — open the app once to bring the bubble back"; no notification, bubble or background recovery occurs until the app is reopened or the phone reboots ([bubble troubleshooting][dbubble]; [Play permissions FAQ][dplay]). [primary]
- OnePlus "can stop Flow even when it is not recording, and a battery exemption does not prevent every such stop"; the optimisation setting can revert to "Optimized" after a system update (help centre Android setup articles; surfaced with the [install guide][dinstall] and [first dictation][dfirst], exact article not pinned down). [primary]
- vivo: "Flow cannot recover from deep sleep on its own"; the fix is Autostart + battery exemption + locking the app in Recents, and avoiding vivo's task killer ([vivo article][dvivo]). [primary]
- Revoking "Display over other apps" while the bubble runs "can make the bubble disappear silently" ([re-verify permissions][drev]). [primary]

**Per-OEM steps Wispr asks users to perform** ([first dictation][dfirst]; [field guide ch. 6][fg], read directly; [vivo][dvivo]; [bubble troubleshooting][dbubble]): [primary/secondary]

| OEM | Required user steps |
|-----|---------------------|
| Pixel / stock | Settings → Apps → Wispr Flow → Battery → Unrestricted |
| Samsung One UI | Battery → Unrestricted; add to "Never sleeping apps"; turn off "Put unused apps to sleep" |
| Xiaomi / Redmi / POCO | Autostart on **and** battery saver "No restrictions" (both mandatory); lock in Recents |
| OnePlus | Battery optimisation "Don't optimize"; App Auto-Launch on; lock in Recents; recheck after OS updates |
| OPPO | "Allow Auto-Launch" and "Allow Background Activity" (separate switches) |
| vivo | Autostart; battery exemption; lock in Recents |
| Huawei / Honor | Battery optimisation "Don't allow" |
| Realme, Motorola/Lenovo, Transsion (Tecno, Infinix, itel) | "Not optimized" / "Don't optimize" |

Second-pass note on this table: the Samsung, Xiaomi, OPPO, vivo, Huawei/Honor, Realme, Motorola and Transsion rows match the field guide chapter read directly. Two rows go beyond it and rest on help-centre extracts only: the field guide says Pixel and stock Android need "no manufacturer-specific steps", and lists OnePlus with only "Don't optimize" (the Auto-Launch, Recents-lock and recheck steps are from the docs extracts). The field guide is itself an unofficial, AI-assisted digest of Wispr's help centre as of Q2 2026 with no hands-on testing, so it is not independent of the docs.

**Quotes**

- Netizens Choice review (2026): "some Play Store reviewers report the floating bubble crashing or closing on Samsung One UI and aggressive battery-saver devices"; the battery exemption "is not optional in practice: skip it and the bubble disconnects in the background" ([Netizens Choice][netz]). [secondary]
- Field guide: "Aggressive battery management on Samsung, Xiaomi, Huawei, Oppo, Vivo, and similar devices is the most common cause of the bubble disappearing" ([field guide ch. 6][fg]). [secondary]

**Frequency.** 253 Android complaint reviews about the bubble at 2.63★. On a full read of 264 bubble reviews, 93–96 say it disappears or stops. ([open dataset][rev-repo]) [primary] *(corrected 2026-12-24, addendum 12)*

**Severity.** Critical. The product appears to have uninstalled itself, and recovery needs a trip into Settings.

**Wispr's response.** Substantial and ongoing: service "recovers if the battery manager stops it" and Android 16 compatibility (v1.5.113, 2026-05-01); "If the bubble disappears, it now recovers on its own, and you'll get a system notification if it needs a nudge" (v2.0.9, 2026-07-02); bubble self-restore, detection of revoked accessibility, and Xiaomi/OnePlus battery and overlay fixes (2026-08-28); a "Flow Bubble Disabled → Turn Back On" home card; a "Wispr Flow needs attention" notification ([What's new][wnew]; [changelog][clog]; [re-verify permissions][drev]). Changelog version labels do not match Play version names. Second pass: the wording of the bubble-recovery entry was re-confirmed, and a 2026-05-01 "An Update on Wispr Flow Reliability" post exists, but the exact dates and version labels above are as extracted in the first pass and were not independently confirmed; "v2.0.9" also appears against a 2026-12-10 entry on Wispr's What's new page, so treat the labels and the July date as approximate. [primary]

**Root cause (Android).** [inference, with supporting sources]

- OEM power managers kill or freeze background processes regardless of AOSP rules, and an app cannot switch its own accessibility service back on. Corrected in the second pass from AOSP source: switching the service off on force-stop is stock Android behaviour, not an OEM quirk. `AccessibilityManagerService.onHandleForceStop` removes every enabled accessibility service belonging to a force-stopped package from `ENABLED_ACCESSIBILITY_SERVICES` ([AOSP, android-14.0.0_r1][aospams]). So any battery manager or "clean up" action that force-stops the app, rather than merely killing its process, disables the service on every Android build; a plain process kill does not, and the system rebinds the service. Revocations beyond that (after OS updates, in deep sleep) are OEM behaviour reported by users and by other vendors' help pages, not verified in source ([Samsung community thread][samacc], where a user reports force-stop switching the permission off; [dontkillmyapp OnePlus][dkma]; Grammarly, Norton and AdGuard support pages surfaced in the second pass describe the same pattern on Samsung, Xiaomi and OnePlus). [primary for the AOSP fact; secondary otherwise]
- A separate open-source bubble project found a second mechanism: a companion microphone foreground service failing to restart from the background on Android 14+, with repeated crashes causing Android to flag the accessibility service as malfunctioning. Its fix was to move the bubble into the accessibility service as a `TYPE_ACCESSIBILITY_OVERLAY` and run the recording service only while dictating ([TalkToMe PR #3, 2026-10-03][ttm], read directly). This describes that project, not Wispr. [secondary]

**What Just Talk should do.** See §4.2.

---

### 2.3 Cloud-only: no offline, hangs on weak data, start delay

**What happens.**

- Offline is not supported. "Flow requires an internet connection to transcribe your speech using our fastest models" ([Android FAQ][wandroid]); "offline transcription is unavailable" ([system requirements][dsys]). [primary]
- Offline, the bubble turns grey; "controls are greyed out and neither tapping nor holding starts recording; a blocked start briefly shows 'No internet. Try again later.'" ([slow or failed transcription][dslow]; [bubble troubleshooting][dbubble]). So the user cannot even capture audio for later. [primary]
- Mid-dictation network loss: if connectivity drops after hold-to-talk starts, releasing still submits; the user may see "Taking longer than usual. Your audio is saved in the app." or "Failed to transcribe. Saved in the app." Retry is a single attempt, History retries do not paste automatically, and audio is not retained under low storage, history limits or a never-store setting ([slow or failed transcription][dslow]). [primary]
- Start latency and clipped first words: "Missing first words in transcriptions" is a listed known issue; Android has no start-delay setting, and the advice is to wait before speaking, especially on wireless mics ([missing first words][dfw]). [primary]

**Quotes**

- Android Police: "if you're in an area with poor connectivity or no internet at all, you won't be able to use it." ([Android Police][ap2]) [secondary]
- Android Police (March 2026): "in areas with spotty internet, it does not always work properly" and "It also does not work on-device, like voice typing on Pixels and iPhones." ([Android Police][ap1]) [secondary]
- Google Play review, Pixel 9 Pro XL, about June 2026: "Sometimes it starts after I've already started talking" ([Play listing][play]). [secondary]
- AppBrain review (2026): "you have to give it 3 to 4 seconds before you can actually speak" ([AppBrain][appbrain]). [secondary]
- A reader comment on the 9to5Google launch article (2026-02-23): "If this isn't being processed on device then I'm not giving all this data to another 3rd party company" ([9to5Google][9to5]). Re-confirmed in the second pass. [secondary]
- Counter-signal: the same Android Police reviewer calls latency "bare minimum" and "miles ahead of" Gboard on a good connection ([Android Police][ap1]). [secondary]
- Second-pass caveat: none of the Android Police sentences quoted in this report could be re-found; the only independent trace is Wikipedia's summary that an Android Police review noted the app requires an internet connection. The substance (cloud-only) is confirmed by Wispr's own FAQ; the exact wording is as extracted in the first pass.

**Devices / OS.** All. Worst on mobile data and in transit.

**Frequency.** Named as a drawback in the two Android Police pieces extracted and in a reader comment on the launch story; no count available. Service-side incidents add to it: a status-page incident titled "Dictation failures on Android" ran from 2026-08-02 23:38 UTC to 2026-08-05 16:52 UTC (2 days 17 hours) with other platforms reported unaffected, plus cross-platform latency incidents on 2026-06-02 and 2026-06-27 ([incident mirror][inc]; [StatusGator][sg]; [status page][status]). The August times were re-confirmed in the second pass from two third-party mirrors of the status page; the official page was not readable, the share of Android users affected is not stated, and one mirror notes that the notice time does not establish when failures began. The June dates were not re-checked; a third-party log describes a run of latency and outage incidents from 2026-05-27 to 2026-06-03. [primary/secondary]

**Severity.** High, and Critical where the user has no signal, because recording itself is refused.

**Wispr's response.** None on offline. Audio is saved locally for retry. [primary]

**Root cause.** Architectural choice (server-side ASR and LLM cleanup), not a platform limit. Recording is gated on connectivity by design. [inference]

**What Just Talk should do.** See §4.3.

---

### 2.4 Setup friction and traps

**What the user must do before the first word.** Sign in through a browser hand-off; grant **Display over other apps**; read an "Accessibility Permissions Required" disclosure and choose Agree or Not now; find "Wispr Flow" in Accessibility settings (under "Installed apps" on Samsung, "Downloaded apps" on Pixel/OnePlus/Realme, with an extra confirmation dialog on Xiaomi); grant the **Microphone**; then set the battery exemption and, on many OEMs, Autostart ([Android setup][dsetup]; [field guide ch. 6][fg]). [primary/secondary]

**Traps Wispr documents**

- **The shortcut toggle.** Android shows a separate "Wispr Flow shortcut" switch next to the service switch. Enabling it produces an error screen titled "Oops, something isn't right" and setup will not advance until it is turned off ([Android setup][dsetup]; [Play permissions FAQ][dplay]). The same "Oops" text can also mean microphone access is missing ([Android setup][dsetup]). [primary]
- **Overlay permission cannot be skipped**: "the Flow Bubble cannot run without it" ([Android setup][dsetup]). [primary]
- **Xiaomi** may not report the battery change until the app is reopened ([first dictation][dfirst]). [primary]
- **Restricted settings.** "Browser-downloaded or sideloaded copies can be blocked by Android's Restricted Settings or Enhanced Confirmation Mode", and for those installs Android "can block re-enabling access or revoke it after a force stop". The help centre mentions "Allow restricted settings" only in passing, with no steps ([Play permissions FAQ][dplay]; [work profiles][dwork]). [primary]
- **Work profile.** "Flow's accessibility service cannot be enabled from a work-profile installation" ([work profiles][dwork]). [primary]

**Quotes**

- Beebom hands-on (2026): "You have to grant a sensitive accessibility permission to use Wispr Flow on Android, which may put off many people." ([Beebom][beebom]) [secondary]
- Google Play review: stuck in the "allow Wispr Flow to appear over other apps" step; the apps the reviewer wanted to dictate into "did not appear on the menu" and there was nothing to tap to finish ([Play listing][play]). The reviewer evidently read Android's system list of apps as a list of dictation targets. [secondary]

**Frequency.** 158 Android reviews in "Setup & Permissions", 154 of them complaints, at 1.70★ (both platforms: 206 and 168). ([open dataset][rev-repo]) [primary] *(corrected 2026-12-24, addendum 12)* Product Hunt review tags list "complex setup" five times, not Android-specific ([Wurd summary][wurd]). [secondary]

**Severity.** High. This is the funnel; users who fail here never see the product work.

**Root cause (Android).** [primary for the platform facts]

- Restricted settings: since Android 13 the OS blocks accessibility for apps installed outside a store-style installer session until the user finds "Allow restricted settings"; Android 15 extends this through Enhanced Confirmation Mode ([Google support][grs]; [Android Authority][aaecm]). Version facts confirmed against AOSP in the second pass: the `ACCESS_RESTRICTED_SETTINGS` app-op first appears in Android 13 source and the Enhanced Confirmation service in the Android 15 system API.
- Work profiles: AOSP's accessibility manager carries the comment "Only the profile parent can install accessibility services", which matches Wispr's statement that the service cannot be enabled from a work-profile install. (The unofficial field guide's Q2 2026 text says Flow "works on Android work profiles"; the first-party article is more specific and is preferred here.)
- The overlay permission and the accessibility permission are separate special-access screens, each a full-screen detour out of the app.
- The Android system UI offers the accessibility shortcut toggle on the same screen, which Wispr cannot hide.

**What Just Talk should do.** See §4.4.

---

### 2.5 Privacy and trust in an always-on accessibility service

**What the product says it can see.** Accessibility access covers "on-screen text, text-field layout, app/website names and URLs, limited text-box contents, and input-field types" ([Android setup][dsetup]). Wispr says the service "asks only to read the content of the window you are typing in" and does not request gesture control or the ability to monitor key presses ([Play permissions FAQ][dplay]) and that it does "NOT use the Accessibility Service to collect, store, or share any personal data from other apps when dictation is not active" ([Play listing][play]). The listing gives four uses: detect an active text field, insert text, detect whether the keyboard is open, and "limited diagnostics and crash logging". [primary]

**Why users remain uneasy**

- The service runs all the time and starts at boot ([field guide ch. 6][fg]). [secondary]
- Audio always goes to Wispr's servers ([Android FAQ][wandroid]); third-party privacy guides say Privacy Mode "stops training only" and that "all transcription runs on Wispr's servers, so audio does leave your device" (surfaced from [LumeVoice][lume] and [Routines][routines]; which guide carries which sentence was not pinned down). [primary/secondary]
- Android's Privacy Mode / Data & Privacy controls lagged other platforms, but the toggle now exists (corrected in the second pass). One help page says "The Android app does not have a Privacy Mode / Data & Privacy setting; that toggle is available on desktop and iOS" ([navigation article][dnav]); a later third-party guide says Android's Data & Privacy section, Privacy Mode toggle and Cloud Sync "are being rolled out and may not yet be visible to all Android users" (same two guides). Second-pass extracts of first-party pages supersede both: Wispr's Security Overview says the Android toggle sits in Settings under "Data & Privacy" and can also be chosen during onboarding, and that Privacy Mode is off by default; a compliance page says Android supports only a basic toggle, without HIPAA BAA signing or enterprise compliance settings; the data-controls page says the Android control is now labelled "Improve the model for everyone" and that Android has no dictation cloud-storage switch ([Security Overview][dsec]; [data controls][wdata]). The remaining gap is depth of control, not absence. Local history: a reviewer still found no way to switch it off on 2026-09-23 (read directly), while December help pages describe a Local data storage choice of keep, delete after 24 hours or never store, subject to the organisation's rules (search extract). *(corrected 2026-12-24, addendum 13)* [primary/secondary]
- Google Play periodically reminds users to review apps holding accessibility access. Wispr: "These reminders come from Google Play, not Flow, and Flow cannot turn them off" ([Play permissions FAQ][dplay]). Each reminder reads as a warning about the app. [primary]

**Quotes**

- 9to5Google reader comment, 2026-02-23: quoted in §2.3. [secondary]
- 9to5Google, 2026-04-26: "you'll also have to trust Wispr on the privacy side of things" ([9to5Google][9to5b]). [secondary]
- 147 Android complaint reviews; about a third name the accessibility or screen-reading permission. ([open dataset][rev-repo]) [primary] *(corrected 2026-12-24, addendum 12)*

**Frequency.** 147 Android privacy and security complaints at 1.86★ (191 on both platforms by the primary-label rule and 196 by the either-label rule: one theme, two counting rules). [primary] *(corrected 2026-12-24, addendum 12)*

**Severity.** High. Low volume relative to reliability, but it is the theme most likely to block an install outright.

**Platform direction.** Android 17's Advanced Protection Mode restricts the AccessibilityService API to apps verified as accessibility tools (`isAccessibilityTool`); reports say voice-input tools are on Google's qualifying list while automation tools, assistants and launchers are not, and that non-qualifying services are revoked when the mode is switched on ([The Hacker News, 2026-10][thn]; [Security Affairs][secaff]). Confirmed in the second pass by further coverage (Android Authority, heise, Malwarebytes, and an earlier Hacker News piece from March 2026, when the change first appeared in Android 17 Beta 2): the qualifying categories quoted from Google are screen readers, switch-based input, voice-based input tools and braille tools; antivirus, automation tools, assistants, cleaners, password managers and launchers are named as not qualifying; existing grants are revoked while the mode is on. `isAccessibilityTool` itself has been a public manifest attribute since Android 12 (AOSP API list). Whether a general-purpose dictation bubble may legitimately declare itself an accessibility tool under Play policy, and so qualifies in practice, is unverified. [secondary]

**What Just Talk should do.** See §4.5.

---

### 2.6 Pricing: "free, no caps" became a weekly word limit

**Timeline**

- Launch, 2026-02-23: "free on Android... No caps on usage" during early access; 9to5Google predicted it "will probably not last long" ([9to5Google][9to5]). Fast Company: "completely free on Android—for now" ([Fast Company][fc]). [secondary]
- 2026-09-21: an independent pricing-page tracker records Wispr's Free plan changing that day from "Unlimited" on Android to a 1,000-words-per-week cap shared with iPhone, with desktop staying at 2,000 ([PricingSaaS, week 2026-W39][psaas39]; found in the second pass, and the first independent corroboration of the date). The same tracker records the pricing page replacing the number with "Limited weekly use on mobile" on 2026-10-20 and with "Limited words per week" in November ([PricingSaaS][psaasvague]).
- Week of 2026-09-21: the review analysis records 47 reviews about the free word limit that week against 0.4 per week before, "mostly on Android 2.5.2"; price complaints went from 2.8 a week to 78; 60 reviews pair the limit with price (2.17★); **34 say it arrived without warning** ([review analysis][rev]). The open dataset confirms the pattern on Android: 46 word-limit and 71 pricing complaints in the week of 21 September; 32 Android reviews say the limit arrived without warning. [primary] *(corrected 2026-12-24, addendum 12)*
- Current documented limits (Free plan): warning at 800 words, slowdown ("soft limit") at 1,000, hard block at 1,500 per week; Android and iOS share one weekly mobile count; reset Sunday or Monday by locale; limits "can differ" per account and "change without an app update". An older article gives 2,500/3,000 for Android ([Android plans][dplans]; [free-tier limits][dfree]). Second pass: partly corroborated. A third-party snapshot of the help centre dated 2026-10-23 gives Android 1,000 (slowdown) and 1,500 (block) and iPhone 550 and 750 ([UsagePricing][upricing]); help-centre extracts say warnings begin within 200 words of the allowance (consistent with 800), that the allowance is "pooled across your phones" on iOS and Android, and that Android "shows which stage you are in rather than counting words". Wispr's public pricing page no longer states any number. Different per-platform figures alongside a pooled allowance are not reconciled. [primary]
- Pro price: Wispr's pricing page shows $12 per month billed annually (second-pass extract; also the figure 9to5Google and HotHardware gave at launch), and several 2026 guides and The Next Web give $15 for month-to-month billing. Those two figures are the annual and monthly rates of the same plan, not a contradiction. A different pair of figures in one late-2026 guide was not corroborated ([9to5Google][9to5]; [Play listing][play]; [AppBrain][appbrain]). Check the live pricing page before quoting a number. [secondary]
- Billing moved. Earlier docs said "Subscriptions cannot be purchased in the Android app — plans are managed on the web" ([navigation][dnav]); the current Android plans article says upgrades go through Google Play, and that after a web upgrade Android dictation "may stay blocked briefly" ([Android plans][dplans]). Play billing probably arrived with the cap. Second-pass extracts confirm the current state: limits apply to "Free accounts without an active Google Play subscription" and cancelling or resubscribing "completes in the Google Play Store". The field guide's Q2 2026 statement that the real app never bills through Google Play is therefore out of date. [primary; "probably arrived with the cap" is inference]

**Quotes**

- AppBrain review, September 2026: the app is "enforcing a paywall and only offering 1k words/wk for free"; "$15/mo is way too high" ([AppBrain][appbrain]). [secondary]
- Google Play review: torn between five stars "because of how well it works" and one for the price: "A few dollars a month, or a one-time, lifetime purchase would be acceptable." (2026-09-26, 3★, v2.5.2; [open dataset][rev-repo], `79f013b1`) [primary] *(corrected 2026-12-24, addendum 12)*.
- Google Play review: "I have to use it in all the apps when the keyboard pops up." ([Play listing][play]). [secondary]

**Frequency.** Android: "Pricing & Value" 221 reviews (157 complaints at 2.39★); "Free Word Limit" 107 reviews (101 complaints at 2.24★). [primary] *(corrected 2026-12-24, addendum 12)*

**Severity.** High for retention and reputation. Reviewers object to being surprised as much as to the price. Whether the change was announced is not established: launch coverage and Wispr's own changelog called the free period "limited time", no announcement of its end was found in either pass, and 32 Android reviewers say in their own words that there was no notice. *(corrected 2026-12-24, addendum 12)*

**What Just Talk should do.** See §4.6.

---

### 2.7 The bubble gets in the way

**What happens**

- **Covers content.** Fast Company's reviewer, otherwise the app's strongest advocate, lists it as one of only two gripes: the bubble "ends up appearing over text or other elements on the screen that you actually want to see" ([Fast Company][fc]). The second pass re-confirmed the "My only two gripes" framing and the lingering quote below; this sentence was cut off in every extract and is as extracted in the first pass. [secondary]
- **Lingers.** The other gripe: "The floating bubble icon occasionally sticks around a little longer than it should" after the keyboard closes ([Fast Company][fc]; same column at [The Intelligence][ti]). [secondary]
- **Appears everywhere.** Google Play review: "can't choose which apps I want to use it in" ([Play listing][play]). Another Play review, quoted by Wurd, complains of a button "floating on the side all the time" ([Wurd][wurd]). There is no per-app allow or block list in the documentation. [secondary]
- **Appears in odd places.** A Play reviewer says the overlay shows up at random spots ([Play listing][play], paraphrased in extract). [secondary]
- **Position is not kept.** The bubble snaps only to the left or right edge; vertical position survives rotation, but "however snooze ends, the bubble returns to its default right-edge position when it reappears, not where you left it" ([snooze][dsnooze]; [first dictation][dfirst]; re-confirmed in the second pass, where one extract adds "the right edge, 35% down the screen" and an older article version says "the nearest screen edge"). No per-app position exists. [primary]
- **Hiding is awkward.** Snooze is the only hide: drag to the bottom, fixed 10 minutes, no setting; unavailable mid-dictation; a shrunken bubble can block the snooze gesture; ending early means shaking the phone twice or opening the app ([snooze][dsnooze]; [field guide ch. 6][fg]). The shake gesture is why the app requires an accelerometer ([system requirements][dsys]). [primary]
- **Blocked by other overlays.** "If Flow reports another app is covering it, pause screen dimmers or other overlays and try again" ([bubble troubleshooting][dbubble]). [primary]

**Existing controls.** Size in four steps (0.7×, 0.85×, 1.0×, 1.15×); opacity in five steps from 20% to 100% (default 80%); "Shrink the bubble when not in use" (off by default, shrinks after 5 seconds idle), "Shrink to a dot", and "Shrink the bubble in search fields" ([bubble size][dsize]; [field guide ch. 6][fg]). Preferences are saved per account. [primary/secondary]

**Frequency.** 51–54 of 264 Android bubble reviews on a full read; 10 ask for per-app control ([open dataset][rev-repo]) [primary] *(corrected 2026-12-24, addendum 12)*; the two gripes of the most positive professional review. [secondary]

**Severity.** Medium–High. It is constant low-grade friction on a surface the user sees hundreds of times a day.

**Root cause (Android).** [inference] The bubble's visibility is derived from watching keyboard and focus state through accessibility events rather than from being the keyboard, so show/hide lags or misses transitions. How Wispr implements this is not known. A fixed edge-snap and one global position ignore that each app has its own send button, toolbar and FAB.

**What Just Talk should do.** See §4.7.

---

### 2.8 Nags: notifications, overlay warnings, reminders, sounds

- **Permanent notification.** "Background operation uses an ongoing Wispr Flow notification, which says 'Voice dictation is ready'"; users are told to leave the category enabled ([Android setup][dsetup]; the notification's text was not re-found in the second pass, though an ongoing notification is what a foreground service requires). A Play reviewer said a notification "in the notification bar at all times" would make them uninstall ([Play listing][play]). [primary/secondary]
- **System overlay warning.** Wispr warns: "Do not disable Display over other apps to silence Android's overlay notification. This removes the bubble" ([bubble troubleshooting][dbubble]). Galaxy S24 Ultra reviewer: "There is no way to stop, at least that I could find, to stop the system messages"; the warning returned about every half hour ([Play listing][play]) (2026-08-31, 3★, v2.2.4, 👍8; the review names the notice: "the system messages that WisprFlow is going to display over other apps". 17 Android reviews complain of this notice and 5 say they uninstalled over it; [open dataset][rev-repo], `f7681d06`) [primary] *(corrected 2026-12-24, addendum 12)*. [primary/secondary]
- **Google Play accessibility reminders** that Wispr cannot turn off ([Play permissions FAQ][dplay]). [primary]
- **Review prompt.** "Enjoying Flow?" arrives as a notification when the phone is unlocked, after 500 words and 3 successful dictations; one notification and one dialog per app version; turning off the "App Feedback" channel does not stop the in-app dialog ([review prompt][dreview]). [primary]
- **Sounds cannot be turned off.** "Dictation start and stop sounds always play on Android — there's no toggle"; they follow the system sonification volume. The discreet guide and a second Android guide, which the extract did not name, both say so (addendum 13 §3.4). The iPhone app has an "Interaction sounds" setting and desktop has Settings → System → Sound. No Android review complains of the sounds. ([discreet guide][ddisc]) [primary, search extract] *(corrected 2026-12-24, addenda 12 and 13)*
- **Word-limit alerts** are a further notification channel ([notification preferences][dnotif]). [primary]

**Severity.** Medium. **Root cause:** a separate `SYSTEM_ALERT_WINDOW` overlay plus a long-running foreground service produce OS-level notices the app does not control; an overlay drawn by the accessibility service itself needs neither ([TalkToMe PR #3][ttm]). [inference] Supported by AOSP source read in the second pass: the system's "displaying over other apps" notification (`AlertWindowNotification`) is posted only for system-alert window types, and `TYPE_ACCESSIBILITY_OVERLAY` is not one of them ([AOSP `Session.java`][aospsession]); the window policy admits `TYPE_ACCESSIBILITY_OVERLAY` without the `SYSTEM_ALERT_WINDOW` check ([AOSP `PhoneWindowManager.java`][aosppwm]). The S24 Ultra reviewer's half-hourly "system messages" were this notice: the full review says so. *(corrected 2026-12-24, addendum 12)*

**What Just Talk should do.** See §4.8.

---

### 2.9 Sign-in failures (and what sign-out deletes)

- Sign-in leaves the app for a browser. "Returning to the app is not automatic"; if the wrong browser opens the user is told to copy the sign-in link; only one attempt can run at a time; attempts time out ([login issues][dlogin]; [app does not open after sign-in][dopen]). [primary]
- Fixes shipped late: Google sign-in moved to an in-app browser tab (2026-08-21); "Signing in on Android now reliably hands you back to Flow no matter which provider or browser you used" (2026-09); a crash on Samsung devices with the default browser disabled was fixed ([changelog][clog]; [What's new][wnew]). A status-page incident titled "Sign-in and sign-up services degraded" began on 2026-03-27 at 15:19 UTC and affected all platforms ([status incident][incsign], as cited in the first pass; start time from a [third-party mirror][pingoru] and all-platform scope from a third-party reliability log on getvoibe.com, apparently a competing vendor, both found in the second pass). The first pass's "redirect loops" detail was not corroborated (Wispr's known-issues list mentions redirect loops for website downloads, not sign-in), and the two second-pass sources disagree on how long the incident lasted. [primary/secondary]
- "Android sign-out deletes that device's transcripts and audio with no local undo, and after you confirm, sign-out cannot be canceled"; history is device-local, does not sync, and is excluded from Google backup and device transfer ([switching accounts][dswitch]; [sync][dsync]). Second pass: local deletion of transcripts and audio on sign-out, the "Sign out and delete transcripts?" prompt, "after you confirm, sign-out cannot be canceled", and no cross-device sync were all re-confirmed; the "no local undo" wording and the backup/device-transfer exclusion were not re-found. [primary]

**Frequency.** "Login & Account": 116 Android complaints at 1.41★, the lowest-rated category on Android (140 reviews at 1.46★ on both platforms). None complains that sign-out deleted data; that point rests on Wispr's documentation only. [primary] *(corrected 2026-12-24, addendum 12)*

**Severity.** Medium–High. An account wall in front of a dictation tool is pure friction, and it failed often enough to be the worst-rated theme.

**What Just Talk should do.** No account required for core use; see §4.9.

---

### 2.10 Banking apps that refuse to run, and apps where Flow hides itself

- Flow hides the bubble in over 100 recognised banking, payment, wallet and fintech apps (PayPal, Venmo, Cash App, Google Wallet, PhonePe, BHIM, Wise, Revolut and others). "Detection works only on Android and cannot be turned off." Dictation in progress when such an app opens is stopped and the transcript goes to the clipboard ([banking detection][dbank]; [field guide ch. 6][fg]). Second pass: "works on Android only, and cannot be turned off" was re-confirmed from the first-party article; the "over 100" figure is the field guide's citation of that article, and no current extract gives a count, so treat the number as unknown *(corrected 2026-12-24, addendum 13)*; of the app names, only BHIM (plus the FNB Banking App and UPI apps such as Google Pay) appeared in second-pass extracts, so the longer list is as extracted in the first pass. [primary/secondary]
- Coverage is per app, not per bank; unlisted apps and banking websites are not covered ([banking detection][dbank]). So the rule is both unavoidable where it applies and unreliable where the user might want it. [primary]
- Separately, "Android can independently restrict accessibility in banking apps, briefly interrupting Flow's connection when you enter or leave one" ([banking detection][dbank]). [primary]
- The bubble is also hidden in password, PIN, numeric and phone-number fields and in password managers ([bubble troubleshooting][dbubble]). Few would object to the password rule; numeric and phone fields are more debatable. [primary]

**Frequency.** 45 Android reviews say a banking, payment or finance app refuses to run or shows a security warning while Flow's accessibility service or overlay is on. None complains that Flow hides its bubble; two complain it showed inside a banking app. [primary, full read of 63 reviews] *(corrected 2026-12-24, addendum 12)*

**Severity.** High for the people affected: 12 of the 41 reviews classed in addendum 11 say they uninstalled Flow or must. Hiding the bubble does not help: most of these checks look for the enabled accessibility service (FNB may look for the installed app), not for the bubble. *(corrected 2026-12-24, addendum 11)*

**Root cause (Android).** [primary for the platform facts] Financial apps are encouraged to defend against overlays and screen-reading services: `HIDE_OVERLAY_WINDOWS` / `Window.setHideOverlayWindows(true)` (Android 12+) removes third-party overlays from above an activity ([Android fraud-prevention guide][ahide]; both the permission and the method are in the Android 12 public API list and absent from Android 11, per AOSP), and apps can restrict sensitive views from non-accessibility-tool services. Wispr pre-empts that with its own blanket list. Its own article states the limit of that approach: banking apps "decide what to block based on the accessibility service you have enabled", so hiding the bubble does not change what a bank app detects (second-pass extract of [banking detection][dbank]).

**What Just Talk should do.** See §4.10.

---

### 2.11 Android feature gap against desktop and iOS

Status as documented; the help centre is inconsistent, so each row carries its source.

| Capability | Android status | Source |
|------------|----------------|--------|
| Command Mode (voice editing of selected text) | Desktop only; "No Android UI or gesture exists" (Q2 2026) | [field guide ch. 6][fg] [secondary] |
| Scratchpad / notes | "It is not yet available on Android" (beta 2026-05-01); "no Scratch Pad" | [changelog][clog]; [discreet guide][ddisc] [primary] |
| Dictionary, Snippets, Writing Styles | One page: "not yet available on Android". Others: they sync to Android and reload on sign-in. Field guide: replacement rules cannot be created on Android; no bulk import; no starring or sorting | [navigation][dnav]; [switching accounts][dswitch]; [field guide ch. 6][fg] [conflicting] |
| Rich-text snippets | Compatible apps receive formatted text, others plain text (current article). The July 2026 changelog said "as plain text for now" *(corrected 2026-12-24, addendum 13)* | Addendum 13 §6 (search extract); [changelog][clog] [primary] |
| Smart Formatting toggle | None: "Android (always applied, no toggle)" | [Smart Formatting on Android][dsmart] [primary] |
| Privacy Mode | Basic toggle present under Data & Privacy, now labelled "Improve the model for everyone"; no HIPAA BAA or enterprise compliance settings and no dictation cloud-storage switch. Older pages said missing, then "being rolled out" (corrected in second pass). No local-history option through September 2026; December docs describe three (keep / 24 h / never) *(corrected 2026-12-24, addendum 13)* | [Security Overview][dsec]; [data controls][wdata] [primary]; older: [navigation][dnav], [LumeVoice][lume] / [Routines][routines] |
| History | Device-local, no sync, not in backups | [sync][dsync] [primary] |
| Session length | 5 minutes on Android; 20 on desktop | [session limits][dlimit]; [20-minute article][d20] [primary] |
| Hands-free / voice trigger | None; a tap is always required | [discreet guide][ddisc] [primary] |
| Sound toggle | None; sounds always play (see §2.8) *(corrected 2026-12-24, addendum 13)* | [discreet guide][ddisc] [primary, search extract] |
| Microphone picker | None | [mic troubleshooting][dmic] [primary] |
| Notetaker | "Coming soon" on Android | [wisprflow.ai][wandroid] [primary] |
| Newest model (Canto-2, announced 2026-11-23/24) | Not an Android gap (corrected in second pass): Wispr's What's new page and press say it is live "on Mac, Windows, iOS, and Android in the Americas, with rollout to other regions underway" — the regional staging applies to every platform | [What's new][wnew] [primary]; [9to5Mac, 2026-11-25][9to5mac] [secondary] |
| Enterprise / MDM | Not available on Android | [work profiles][dwork] [primary] |

Netizens Choice calls Android "the least mature of the four platforms" ([Netizens Choice][netz]); Make Tech Easier calls it "clearly still catching up" ([Make Tech Easier][mte]). [secondary] On Android 269 reviews (6.5%) carry a feature request; the largest clusters are a real keyboard (41), pricing options (31), languages (30), more devices (23), clean-up controls (20) and desktop features (19). [primary] *(corrected 2026-12-24, addendum 12)*

**Severity.** Medium. **What Just Talk should do.** See §4.11.

---

### 2.12 One trigger only, and it needs the soft keyboard

- The bubble is the only entry point. No keyboard/IME mode, no hardware-key trigger, no Quick Settings tile, no widget, no Wear OS, no assistant hook and no voice trigger were found in any first-party source ([Android FAQ][wandroid]; [discreet guide][ddisc]). Third-party pages claiming widgets and shortcuts also misstate the minimum OS and were not relied on. [primary; absence]
- Wispr says its service "does not request gesture control or the ability to monitor your key presses" ([Play permissions FAQ][dplay]; re-confirmed in the second pass, and a second help article says Flow "does not read your key presses"). A service that does not request key-event filtering cannot offer a volume-key trigger as built. [primary; last sentence inference]
- The bubble appears only with the on-screen keyboard: the troubleshooting page says to focus a field "with the on-screen keyboard open—even with an external keyboard" ([bubble troubleshooting][dbubble]); the field guide says that with an external keyboard or a collapsed soft keyboard "the bubble does not appear" ([field guide ch. 6][fg]). That is the default; since about August 2026 an optional setting shows the bubble without the keyboard (label unknown). The default is hostile to tablets with keyboards, DeX and Chromebooks. *(corrected 2026-12-24, addendum 13)* [primary/secondary]
- Some users want a keyboard. A Play reviewer describes using the floating icon as a stopgap until keyboard integration arrives ([Play listing][play], paraphrased in extract). CleverType markets against the bubble on exactly this point in its own comparison post: a keyboard mic needs no Accessibility grant ([CleverType][ct]; vendor marketing, re-read via search extract in the second pass). Conversely, reviewers praise Flow for **not** replacing the keyboard the way Typeless does ([Fast Company][fc]; [MakeUseOf][muo]). The demand is for choice. [secondary]

**Severity.** Medium. **What Just Talk should do.** See §4.12.

---

### 2.13 Device exclusion

- **Android 13 or later**; Android 12 is not supported ([system requirements][dsys]). Using the per-version shares reported in October 2026 coverage of Google's distribution data (Android 17 1%, 16 25.4%, 15 14.7%, 14 15.3%, 13 11.8%; Android 12 9.6%, Android 11 10.5%), about 68% of active devices qualify and about 32% are excluded ([9to5Google, 2026-10-30][dist]; [Android Authority, October 2026][aadist]; the sum is my arithmetic). Re-checked in the second pass: the per-version figures match coverage from several outlets, which trace them to Android Studio's distribution data dated 2026-10-19 (Google publishes no public chart); 1 + 25.4 + 14.7 + 15.3 + 11.8 = 68.2%, leaving 31.8%, which agrees with Android Authority's "43.6% on Android 13 or older" minus Android 13's 11.8%. These are worldwide shares of devices that reach Google Play, not shares of likely dictation-app buyers. [primary/secondary/inference]
- **Accelerometer required**; devices without one "cannot install Flow from Google Play" ([system requirements][dsys]; re-confirmed). [primary]
- **6 GB RAM recommended**, about 500 MB free storage ([system requirements][dsys]; the RAM and storage figures were cut off in second-pass extracts and are not re-confirmed). [primary]
- **Tablets and foldables** "may work but are not officially optimized"; the FAQ says "not yet optimized for these devices" ([system requirements][dsys]; [Android FAQ][wandroid]). [primary]
- **Chromebooks and Android Go** "not officially supported"; virtual machines and remote desktops unsupported ([system requirements][dsys]; [supported devices][ddev]). The tablet, foldable, Chromebook and Android Go wording was re-confirmed from first-party pages in the second pass. The unofficial field guide (Q2 2026) instead says tablets, foldables and Chromebooks on Android 13+ are supported; the first-party wording is used here. [primary]
- Competitors use this: Aqua Voice's own Android page and its 2026-10-06 launch release say Android 10 or later (and, per the extract, that Android Go is unsupported because it does not allow the floating button); CleverType's own comparison post says it runs on Android 7.0 and up ([Aqua Voice][aqua]; [CleverType][ct]). Both are vendor statements. The first pass cited Fast Company for the Aqua figure; that article predates Aqua's Android release, so the citation is replaced. [secondary]

**Root cause.** [inference] The API-33 floor coincides with the release that gave accessibility services a restricted input connection ([Android reference][aic]) and with restricted-settings changes; an IME-based path has no such floor. The accelerometer rule exists only for shake-to-unsnooze (the field guide says the same, citing Wispr's requirements article).

**Severity.** Medium. **What Just Talk should do.** See §4.13.

---

### 2.14 Over-editing with no off switch

- Smart Formatting is "always applied, no toggle" on Android. It removes fillers, false starts and repetitions, applies backtracking on "scratch that", "actually", "no wait", converts spoken punctuation and can drop list markers such as "first" and "finally"; it "can wrongly remove a meaningful leading 'so' or deliberate emphasis" ([Smart Formatting on Android][dsmart]). [primary]
- Play reviewers say the app often turns casual speech into bullet lists and sometimes rewords speech ([Play listing][play], paraphrased in extract). AppBrain review: it "puts enough punctuation in there, even when it's set to casual" ([AppBrain][appbrain]). [secondary]
- Android Police: it "tends to struggle with longer, more complex sentences" ([Android Police][ap1]). [secondary]
- Others want more rewriting: Fast Company notes Flow formats less dramatically than Typeless and frames it as preference ([Fast Company][fc]). [secondary]

**Severity.** Medium. The fix is control, not a different default. See §4.11.

---

### 2.15 Language handling

- Android has no Auto-detect entry; at least one language must be selected, and Flow picks among the selected ones. Three current articles agree. The contrary text is an older page *(corrected 2026-12-24, addendum 13)*. It says "Android uses automatic language detection — there is no language picker in the Android app" ([navigation][dnav]); the troubleshooting page says "There is no Auto-detect entry on Android, and Save stays disabled without an error until you select at least one language" ([wrong language][dlang]). The field guide (Q2 2026) describes Settings → Languages → Add more → Done → Save, where leaving without Save discards the change ([field guide ch. 6][fg]). [primary/secondary]
- "Flow detects one language per dictation, not per word" ([multiple languages][dmulti]). Hinglish must be selected explicitly ([wrong language][dlang]). No quick switch on the bubble. [primary]
- AppBrain review: "good for English, Hindi, Chinglish but still not optimized for the regional languages" ([AppBrain][appbrain]). Wurd quotes a Play review asking for translation ([Wurd][wurd]). [secondary]

**Severity.** Medium, higher in India, which Wispr itself treats as a growth market ([TechCrunch, 2026-05-09][tcind]). See §4.11.

---

### 2.16 Five-minute session cap

"The 5-minute limit cannot be changed or disabled, and there is no remaining-time display." A warning arrives at about 3:59 and auto-submit at about 4:59; a long dictation "can be cut off mid-sentence" ([session limits][dlimit]; [known limitations][dexp]). Desktop allows 20 minutes ([20-minute article][d20]). Re-confirmed in the second pass ("cannot be changed or disabled", no countdown display, warning at 3:59); the same help centre still carries older text saying Android enforces no maximum and an FAQ mentioning a 6-minute limit, which the newer Android article supersedes. The "no maximum" sentence is a leftover in the desktop 20-minute article. *(corrected 2026-12-24, addendum 13)* [primary] Severity Low–Medium. See §4.3.

### 2.17 Microphone and Bluetooth

"Android supplies the active input and Flow has no in-app picker"; "Bluetooth devices are less reliable"; for whisper dictation Wispr recommends a wired headset or clip-on mic because Bluetooth earbuds "add delay and compression" ([mic troubleshooting][dmic]; [discreet guide][ddisc]). Another app holding the microphone can block capture ([mic troubleshooting][dmic]). A SandFly screen-reader contributor reports Flow picking up the screen reader's speech through the speaker when left listening, avoided by short dictations or headphones ([SandFly #271][sf271]). [primary/secondary] Severity Low–Medium. See §4.14.

### 2.18 Assistive-technology incompatibility

On a Galaxy S24 running Android 17 with Wispr Flow 2.8.8, a contributor to SandFly, an open-source Android screen reader (Apache 2.0) with an on-screen braille keyboard, reported on 2026-11-26 that Flow's bubble stayed invisible above the braille keyboard, whose window is very short, and that the bubble exposed no clickable control to the screen reader. SandFly's accepted fix (closed 2026-11-29) gives its braille keyboard a window of ordinary keyboard height ([SandFly #271][sf271], read directly in both passes; paraphrased). This is one report about one third-party screen reader.

Corrected in the second pass: a first-party statement does exist. Wispr's help centre has an article, "Keyboard navigation and screen reader accessibility", which per search extracts lists Android as supported, says Flow is tested with VoiceOver on Mac and iOS, NVDA and JAWS on Windows and TalkBack on Android while other screen readers are untested, and describes TalkBack announcements for the bottom navigation, Dictionary controls and some bubble states ("Flow Bubble is reconnecting…", "Start new dictation") ([screen reader article][da11y]). So the SandFly report shows a gap with an untested third-party screen reader, not evidence that TalkBack users cannot use the bubble; no independent TalkBack test was found. [primary/secondary] Severity: low volume, high impact for those affected; voice input matters most to exactly these users. See §4.12.

### 2.19 Work profiles and managed devices

Flow must be installed in the personal profile; work-profile installs cannot enable the service; "full work-profile deployment and enterprise management are not available" on Android ([work profiles][dwork]). [primary] Severity Low.

### 2.20 Ecosystem trust

Impersonator apps on Google Play ("Whisper Flow" and similar) prompted a first-party warning article ([fake apps][dfake]); AppBrain lists several apps with similar names ([AppBrain][appbrain]). The August 2026 Android dictation incident is covered in §2.3. [primary/secondary] Severity Low for Wispr; relevant to Just Talk's naming and listing hygiene.

---

## 3. What Android users praise (keep or improve on all of it)

1. **Accuracy and cleanup.** "It is consistently so much better than the standard Gboard/Android voice input, it'll blow your mind." ([Fast Company][fc]). Play reviewers cite "above 99% accuracy" ([Play listing][play]). The open dataset counts 874 reviews praising accuracy on both platforms; the 4.28★ beside that figure is the average of the whole category, complaints included ([open dataset][rev-repo]). *(corrected 2026-12-24, addendum 12)* [secondary]
2. **It does not replace the keyboard.** The bubble over Gboard is the headline in 9to5Google, Fast Company and MakeUseOf, in explicit contrast to Typeless, which "takes over your entire system keyboard" ([9to5Google][9to5]; [Fast Company][fc]; [MakeUseOf][muo]). One Play review: "the overlay bubble is very helpful" ([Play listing][play]). [secondary]
3. **Two gestures on one control.** Tap for hands-free with a checkmark to finish; hold for push-to-talk and release to insert ([first dictation][dfirst]). [primary]
4. **Whisper-level input.** A reviewer can "speak so softly that no one else can hear me in the mall" ([AppBrain][appbrain]). [secondary]
5. **Speed on a good connection.** "Bare minimum" latency, "miles ahead" of Gboard ([Android Police][ap1]). Wispr claimed a rewrite made dictation 30% faster at Android launch ([TechCrunch][tc]). [secondary]
6. **Context awareness.** 9to5Google says its main advantage over Gboard on Pixel is "understanding context" ([9to5Google, 2026-04-26][9to5b]); TechCrunch notes it formats text according to the app in use ([TechCrunch][tc]). [secondary]
7. **Mixed-language support**, including Hinglish; coverage of the regional Play awards says the India edition credits its Hindi and Hinglish support ([Gadget Hacks][ghbest]; [Business Standard][bsbest]). [secondary]
8. **Recoverability.** Audio and transcripts are kept for retry; a reviewer "never 'lost' a dictation" ([Play listing][play]; [slow or failed transcription][dslow]). [primary/secondary]
9. **Reach into notification replies and browser address bars** ([notification replies][dreply]). [primary]
10. **Visible effort on bubble comfort**: size, opacity, shrink-to-dot, shrink in search fields, snooze ([bubble size][dsize]). [primary]
11. **Sensible secure-field behaviour**: no bubble in password fields, clipboard copies marked sensitive ([bubble troubleshooting][dbubble]). [primary]

---

## 4. Design implications for Just Talk

Each item names the complaint it answers. Platform mechanisms are proposals to validate in the architecture track.

### 4.1 Never lose words, and always say where they went (answers 2.1)

1. **Layered insertion engine**, chosen per app and per field, in this order: (a) the Just Talk input method's own `InputConnection.commitText` when the user has it active; (b) the accessibility service's restricted input connection (`AccessibilityInputConnection.commitText`, API 33+), which inserts at the cursor rather than replacing the field; (c) selection-aware set-text that reads the field, splices at the selection and restores the cursor; (d) paste with the user's clipboard saved and restored; (e) a one-tap "Paste" chip. [inference] Changed by addendum 14: after a commit, judge the result as verified, failed or unproven; paste only after a proven failure; use set-text only in a field proven empty, never spliced into existing text, so step (c) is dropped; the user's clipboard cannot be restored from a background service. *(corrected 2026-12-24, addendum 14)*
2. **Read-back verification** after every insertion where the field can be read. Where it cannot, show a small persistent chip — "Inserted? Undo · Insert again" — instead of a 5-second button or silence. Read-back alone is not proof: the connection can report text the app has discarded and a node can lag, so use the text-changed event as first witness and allow one unverifiable write at most. *(corrected 2026-12-24, addendum 14)*
3. **Outcome ledger.** Every dictation lands in a "Recent" tray reachable from the bubble in one gesture, with its audio, raw transcript, cleaned text, target app and insertion result. Reinsert, copy or share from there.
4. **Never overwrite a draft.** If the cursor is mid-text, insert at the cursor or append; never replace. Offer one-tap undo that survives further typing.
5. **Per-app strategy memory with a user override** ("In WhatsApp always use: paste"), plus a shipped compatibility table updated without an app release.
6. **Focus lock.** Bind a dictation to the field that was focused at start. If focus changed, ask "Insert here or keep in tray?" instead of guessing.
7. A user-visible **"Test this app"** action that runs an insertion self-test in the current field and records which strategy works.

### 4.2 A bubble that cannot quietly die (answers 2.2)

1. Draw the bubble **inside the accessibility service** as an accessibility overlay, so the bubble is alive exactly when the service is, with no separate overlay permission and no second long-running service to be killed. Run a microphone foreground service only while recording. [inference, supported by [TalkToMe PR #3][ttm]] Second-pass check against AOSP source (android-13/14 tags): the window policy admits `TYPE_ACCESSIBILITY_OVERLAY` without `SYSTEM_ALERT_WINDOW` ([`PhoneWindowManager`][aosppwm]); no "displaying over other apps" notification is posted for it ([`Session`][aospsession]); and a visible non-app window of that type makes the app count as foreground for starting a while-in-use (microphone) foreground service ([`ActiveServices`][aospas], `isUidForeground` → `hasActiveVisibleWindow`). One cost: holding `SYSTEM_ALERT_WINDOW` is itself an exemption from background foreground-service-start limits (`REASON_SYSTEM_ALERT_WINDOW_PERMISSION` in the same file), and dropping the permission gives that up, so starting the recorder when no bubble is on screen (tile, widget, hardware key) needs its own allowed path. This is a reading of Android 14 source only; behaviour on Android 15–17 and on OEM builds must be tested in the architecture track.
2. A **Health screen** with live checks: service bound, last heartbeat, microphone, battery exemption, OEM autostart, notification channel. Each failed check has one button that deep-links to the exact OEM settings page, with a per-OEM, per-OS-version step card.
3. **Detect silent death** from the next foreground launch, boot, or any other surviving entry point, and say plainly what happened: "Your phone turned Just Talk's service off at 14:02. Turn it back on."
4. **Entry points that do not depend on the service**: input method, Quick Settings tile, widget, share target, text-selection action. If the service is off the user can still dictate.
5. Ask for the battery exemption **after** the first successful dictation, with the reason stated, not as a setup gate.

### 4.3 Offline-first, record-first (answers 2.3, 2.16)

1. **On-device speech recognition as a first-class engine**, selectable per language, with cloud engines optional. The user chooses per network state: always local, local when offline or metered, always cloud.
2. **Record first, always.** Capture starts on touch-down into a local buffer with a short pre-roll so first words are never clipped. Connectivity is never a condition for recording.
3. **Queue and deliver.** If the chosen engine is unreachable, transcribe locally at once and, if the user wants, upgrade the text when the network returns; the result goes to the tray and a notification.
4. **No fixed five-minute cap.** Stream and commit in chunks; show an elapsed-time ring; let long dictations run until stopped, with configurable auto-stop on silence.
5. Show **which engine produced each result** and its latency in the tray.

### 4.4 Setup that works before it asks for anything (answers 2.4)

1. **Progressive permissions.** Stage 0 needs only the microphone: dictate inside Just Talk and copy or share. Stage 1 adds the keyboard (one system switch, no accessibility). Stage 2 adds the bubble (accessibility). Each stage is useful by itself; nothing is a wall.
2. One special-access screen for the bubble, not two, by avoiding a separate overlay permission (see 4.2).
3. **Guard the known traps**: detect the accessibility shortcut toggle and explain it in place; detect a work-profile install; detect restricted settings and show the exact "Allow restricted settings" path for that device.
4. A **30-second interactive rehearsal** of the system screens before leaving the app, and automatic return when the grant is detected.
5. **No account required** to dictate. Sign-in is only for optional sync.

### 4.5 Privacy the user can verify (answers 2.5)

1. Local processing by default; no audio leaves the phone unless the user selects a cloud engine, and a visible indicator marks every cloud call.
2. **Screen context off by default**, switchable per app, with an **access log** listing every time the service read anything: time, app, what, why.
3. A plain-language permission page stating what the service can do and what Just Talk does with it, plus "pause the service for 1 hour / until I turn it on".
4. The service is **dormant outside editable fields** and outside the user's allowed apps; say so, and make it checkable in the log.
5. Publish the accessibility-service module's source, or at minimum its manifest and configuration.
6. Decide deliberately whether the product qualifies as an accessibility tool under Play policy and Android 17 Advanced Protection, and design the keyboard path as the fallback where the service is not allowed.

### 4.6 Pricing without surprises (answers 2.6)

1. On-device dictation is free and unmetered, permanently, and the listing says so.
2. Cloud features are metered transparently with an in-app meter, and bring-your-own-key is supported.
3. Never hard-block mid-use: when a cloud allowance runs out, fall back to the local engine and say so.
4. Any pricing change gets in-app notice at least 30 days ahead and existing users keep their terms for a stated period.

### 4.7 A bubble that stays out of the way (answers 2.7)

1. **Per-app rules**: always, never, or only when summoned; plus a global "only in apps I choose" mode.
2. **Per-app, per-orientation, per-fold-posture position memory**, free placement rather than edge-only, and automatic avoidance of the send button and toolbars using the field and button bounds the service already sees.
3. **Dock mode**: a slim strip attached to the top of the keyboard as an alternative to a floating circle.
4. Hide the instant the editor loses focus, driven by input-session callbacks rather than polling.
5. **Snooze with choices** — 10 minutes, 1 hour, until tomorrow, in this app — and several ways back: notification action, tile, widget. No shake, no accelerometer requirement.
6. Continuous size and opacity, themes, optional labels, left-handed layout, and a "ghost" state that passes touches through until long-pressed.

### 4.8 Quiet by default (answers 2.8)

1. No permanent notification while idle if the platform allows it for the chosen architecture; one silent, minimal notification only while recording.
2. Every notification type on its own channel, all off-able without breaking dictation.
3. No rating prompts as notifications. At most one in-app ask, after a clear success, dismissible forever.
4. Start and stop cues selectable: sound, haptic, visual only.

### 4.9 Accounts and history (answers 2.9)

Local history with export; optional end-to-end-encrypted sync; signing out never deletes local data without an explicit, separate choice; history included in device backup if the user opts in.

### 4.10 Sensitive apps under user control (answers 2.10)

Passwords and one-time-code fields: never. Financial apps: hidden and unread by default, but the user may allow dictation per app; hiding the bubble is a privacy and annoyance rule and does not satisfy a bank. Banks do not hide the overlay; they refuse to run while the accessibility service is enabled. The keyboard path works only once the service is off, and not with HSBC-group apps if Just Talk is the selected keyboard. *(corrected 2026-12-24, addendum 11)* Show which rule hid the bubble ("Hidden by your rule for PayPal") so absence is never a mystery.

### 4.11 Full feature set on the phone (answers 2.11, 2.14, 2.15)

Ship Android with voice editing of selected text, per-app styles, snippets with rich text, a dictionary editable on the phone with import and export, a notes scratchpad, a cleanup-level control from verbatim to rewrite with per-app defaults, a language chip on the bubble for one-tap switching, multi-language pinning, and optional auto-detect. Show raw and cleaned text side by side in the tray so over-editing is visible and reversible.

### 4.12 Many ways in (answers 2.12, 2.18)

Input method with a voice-first layout and one-tap return to the previous keyboard; Quick Settings tile; home and lock-screen widget; app shortcut and intents for automation apps; assistant or side-key assignment; headset button; Wear OS tile; optional volume-key hold as an explicit opt-in. The bubble must work **without** a soft keyboard (hardware keyboards, DeX, Chromebooks), must be a properly labelled clickable node with custom actions for TalkBack and switch access, and must not transcribe the phone's own speech output.

### 4.13 Wider device support (answers 2.13)

Set the minimum OS as low as the keyboard path allows and treat the accessibility bubble as an enhancement on Android 13+. No accelerometer requirement. Design layouts for tablets, foldables (both postures), DeX and ChromeOS from the start, and test on low-RAM devices.

### 4.14 Audio input control (answers 2.17)

In-app microphone picker with per-device memory, a live level meter, explicit Bluetooth handling with a wired or built-in fallback, and a clear message when another app holds the microphone.

### Priority order for the design brief

P0: 4.1, 4.2, 4.3, 4.4. P1: 4.5, 4.7, 4.6, 4.12. P2: 4.8, 4.9, 4.10, 4.11, 4.13, 4.14.

---

## 5. Coverage checklist

| Topic | Finding | Evidence strength |
|-----------------|---------|-------------------|
| Bubble covering UI / in the way | Confirmed (§2.7) | Press + Play reviews |
| Bubble not remembering position | Resets to right edge after snooze; no per-app position (§2.7) | First-party docs |
| Bubble lingering | Confirmed (§2.7) | Press |
| Bubble missing | Confirmed, many causes (§2.2) | Docs + open dataset *(corrected 2026-12-24, addendum 12)* |
| Setup friction, scary accessibility wording | Confirmed (§2.4, §2.5); exact consent text not retrieved | Docs + press + aggregator |
| "Restricted settings" on sideloaded installs | Confirmed; no step-by-step help (§2.4) | Docs + Google |
| Android version requirement | Android 13+, ~32% excluded (§2.13) | Docs + distribution data |
| No offline | Confirmed; recording refused offline (§2.3) | Docs + press |
| Latency on mobile networks | Confirmed qualitatively (§2.3) | Press + reviews; no measurements |
| Battery drain | **Small but substantiated.** 44 Android complaint reviews at 2.73★: about 26 battery, 5 heat, 16 slower keyboard or phone; 9 uninstalls. No measurements *(corrected 2026-12-24, addendum 12)* | Moderate |
| Lost audio when network drops | Audio normally saved; single retry; edge cases lose it (§2.3) | Docs |
| Text in wrong place / duplicated | Both documented (§2.1); draft-overwrite wording not re-confirmed and contradicted by current help text for the recovery path | Docs + changelog; no user quotes for duplicates |
| Apps where insertion fails | WhatsApp, Telegram, Messenger, Signal, Slack, Chrome address bar, launcher/Settings search, dialer (§2.1). Reviews also name Google Docs, Google Sheets and Termux (one or two each, addendum 12 §9); Compose fields are covered by open-source issue trackers (addendum 14 §4) *(corrected 2026-12-24, addenda 12 and 14)* | Docs + a few reviews |
| No keyboard option | Confirmed (§2.12) | Docs + review + competitor |
| No hardware-key trigger | Confirmed by absence and by Wispr's key-filter statement (§2.12) | Docs |
| No Wear OS / widget / tile | Confirmed by absence (§2.12) | Docs (absence) |
| Tablet / foldable / DeX | "Not officially optimized"; soft keyboard required by default; user reports exist for tablets, a foldable and DeX (addendum 12 §8) *(corrected 2026-12-24, addendum 12)* | Docs + reviews |
| Missing desktop features | Confirmed, partly closed (§2.11) | Docs + changelog, conflicting |
| Language switching | No quick switch; one language per dictation (§2.15) | Docs, conflicting |
| Pricing change after early access | Confirmed; pricing page changed 2026-09-21 (§2.6) | Independent pricing tracker + open dataset + docs + reviews; no announcement found *(corrected 2026-12-24, addendum 12)* |
| Privacy of always-on accessibility | Confirmed (§2.5) | Docs + press + aggregator |
| Games / full-screen apps | **Nothing found** | Gap |
| Conflicts with other overlays | Screen dimmers can block the bubble (§2.7) | Docs |
| Password fields | Bubble hidden by design (§2.10) | Docs |
| Banking apps | The bank app refuses to run while the service is enabled; Flow also hides its bubble there, which does not help (§2.10) *(corrected 2026-12-24, addenda 11 and 12)* | Docs + open dataset |
| Bluetooth mic | "Less reliable", no picker (§2.17) | Docs |
| Notification annoyance | Confirmed (§2.8): about 34 Android reviews, 17 on the system overlay notice *(corrected 2026-12-24, addendum 12)* | Docs + Play reviews |

---

## 6. Open questions / could not verify

1. **No direct page reads outside GitHub.** Every docs.wisprflow.ai, Play Store and press citation rests on search-index extracts. Wording may differ slightly from the live pages.
2. **Reddit, X/Twitter and YouTube** were unreachable and may hold more device-specific reports.
3. **The review dataset** ([rev-repo]) is public and was re-analysed in addendum 12. Remaining limits: LLM labels validated on 120 rows; US Play endpoint only; six language streams empty; data ends 2026-10-11; star means are over written reviews and move with surges in review volume. The two privacy figures are reconciled (two counting rules). The negative count is an artefact of reviews holding two labels. *(corrected 2026-12-24, addendum 12)*
4. **Play review quotes** are short extracts from regional listing pages; most are undated and star ratings were not captured. The "system messages every half hour" report on the S24 Ultra is the Android "displaying over other apps" notice (the review says so in full). Dated, versioned text for Play reviews to 2026-10-11 is in the open dataset. *(corrected 2026-12-24, addendum 12)*
5. **Attribution within a publisher or help centre.** An Android Police remark about hanging could not be re-found and has been removed. The Privacy Mode rollout sentences come from one of two third-party guides. The OnePlus "can stop Flow even when it is not recording" sentence and the Chrome address-bar sentence are from Wispr's help centre, but the exact article was not pinned down.
6. **Exact wording of the in-app accessibility consent screen** was not retrieved; only its title ("Accessibility Permissions Required") and buttons (Agree / Not now).
7. **End of early access.** No first-party announcement was found. The date is now corroborated independently: a pricing-page tracker records the Android free limit changing from unlimited to 1,000 words a week on 2026-09-21 (second pass). Current limits vary by account, two help articles disagree (800/1,000/1,500 vs 2,500/3,000), and Wispr's public pages stopped stating numbers in October–November 2026.
8. **Current Android feature status** for Dictionary, Snippets, Styles, Privacy Mode and the language picker is contradictory across help articles. Needs a hands-on check on v2.8.x. The language picker is settled (no Auto-detect); Privacy Mode is settled apart from which accounts get the Local data storage choice. *(corrected 2026-12-24, addendum 13)*
9. **Bubble position persistence** across app restarts and reboots is undocumented; only the post-snooze reset is confirmed.
10. **How Wispr draws its bubble and inserts text** is not established here. The mandatory overlay permission suggests an application overlay. Just Talk should not rely on, or seek, details of Wispr's implementation beyond its public documentation.
11. **Games, full-screen and split-screen behaviour:** no user reports found in 4,119 Android reviews. Battery, Google Docs and Sheets, Termux, tablets, foldables and DeX now have reports; see addendum 12 sections 8, 9 and 13. *(corrected 2026-12-24, addendum 12)*
12. **Root cause and fix version** of the 2026-08-02 to 2026-08-05 Android outage are not public in the sources reached.
13. **Whether Wispr's service is declared as an accessibility tool**, and how Android 17 Advanced Protection treats it, is unknown.
14. **TalkBack support** in Wispr Flow: corrected in the second pass. Wispr's help centre says Flow is tested with TalkBack on Android (§2.18). No independent TalkBack test was found; the SandFly issue concerns a different, untested screen reader.
15. The **API-33 minimum** being caused by the accessibility input-connection API is my inference.
16. **Whether dictating mid-draft can overwrite the draft** in current versions (§2.1): first-pass and second-pass extracts of Wispr's help centre conflict. Needs a hands-on test.
17. **Sound toggle:** resolved, none (§2.8) *(corrected 2026-12-24, addendum 13)*. The exact text of the ongoing notification was not re-confirmed.
18. **Canto-2 availability** was misread in the first pass as an Android-only regional limit; it is a regional rollout on all platforms (§2.11).

---

[rev]: https://wispr-reviews-site.vercel.app/
[rev-repo]: https://github.com/abhinavgupta0809/wispr-reviews
[play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp&hl=en_US
[appbrain]: https://www.appbrain.com/app/wispr-flow-ai-voice-to-text/com.wispr.flowapp
[gbest]: https://blog.google/products-and-platforms/platforms/google-play/best-of-play-awards-2026/
[wandroid]: https://wisprflow.ai/android
[wnew]: https://wisprflow.ai/whats-new
[clog]: https://roadmap.wisprflow.ai/changelog
[launchlog]: https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket
[status]: https://statuspage.incident.io/wispr-flow
[inc]: https://servicealert.ai/incident/wisprflow/01kz2dfb2nfg0dmpedjczsx96s
[sg]: https://statusgator.com/services/wispr-flow
[incsign]: https://statuspage.incident.io/wispr-flow/incidents/01KMQTATK2BXMPX3XSEVNYKCKV
[tc]: https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation/
[tcind]: https://techcrunch.com/2026/05/09/voice-ai-in-india-is-hard-wispr-flow-is-betting-on-it-anyway/
[9to5]: https://9to5google.com/2026/02/23/flow-dramatically-improves-android-voice-typing-without-replacing-gboard/
[9to5b]: https://9to5google.com/2026/04/26/google-pixel-voice-to-text-android-app/
[dist]: https://9to5google.com/2026/10/30/android-17-is-on-1-of-devices-after-four-months-android-16-on-over-25/
[fc]: https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives
[ti]: https://theintelligence.com/42374/android-voice-typing/
[ap1]: https://www.androidpolice.com/i-finally-trust-voice-typing-android-not-because-google/
[ap2]: https://www.androidpolice.com/wispr-flow-app-android-voice-typing-experience/
[mte]: https://maketecheasier.com/wispr-flow-android/
[beebom]: https://beebom.com/wispr-flow-ai-dictation-app-transcribes-voice-faster-than-typing/
[muo]: https://www.makeuseof.com/ditched-android-keyboard-typing-for-a-week/
[netz]: https://netizenschoice.com/wispr-flow-review-2026-ai-voice-dictation-pricing-features-android-app-and-alternatives
[wurd]: https://wurd.ai/blog/wispr-flow-pros-and-cons
[lume]: https://lumevoice.com/blog/is-wispr-flow-safe/
[routines]: https://getroutines.ai/transparency/wispr-flow
[aadist]: https://androidauthority.com/android-distribution-numbers-october-2026-3729798
[ghbest]: https://android.gadgethacks.com/news/google-play-best-of-2026-winners-why-regions-differ/
[bsbest]: https://www.business-standard.com/technology/tech-news/google-play-names-best-apps-and-games-of-2026-here-are-indian-apps-in-list-126111900351_1.html
[ct]: https://www.clevertype.co/post/wispr-flow-for-android-vs-clevertype-a-floating-mic-or-a-full-keyboard
[fg]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[env668]: https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/668
[sf271]: https://github.com/aaron-gh/SandFly/issues/271
[ttm]: https://github.com/bsaiprasad13-main/TalkToMe/pull/3
[aic]: https://developer.android.com/reference/android/accessibilityservice/InputMethod.AccessibilityInputConnection
[ahide]: https://developer.android.com/security/fraud-prevention/activities
[grs]: https://support.google.com/android/answer/12623953?hl=en
[aaecm]: https://www.androidauthority.com/android-15-enhanced-confirmation-mode-3436697
[thn]: https://thehackernews.com/2026/10/android-17-advanced-protection-locks.html
[secaff]: https://securityaffairs.com/189497/security/advanced-protection-mode-in-android-17-prevents-apps-from-misusing-accessibility-services.html
[samacc]: https://r1.community.samsung.com/t5/galaxy-s/accessibility-keeps-turning-itself-off/td-p/22542025
[dkma]: https://dontkillmyapp.com/oneplus
[dbubble]: https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing
[dsetup]: https://docs.wisprflow.ai/articles/8858845757-setup-wispr-flow-on-android-android-settings
[dfirst]: https://docs.wisprflow.ai/articles/5906198129-starting-your-first-dictation-on-android
[dplay]: https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions
[dsnooze]: https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble
[dmsg]: https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack
[dsize]: https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android
[dreply]: https://docs.wisprflow.ai/articles/5090227041-dictating-in-notification-reply-boxes-and-browser-address-bars
[dwork]: https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles
[drev]: https://docs.wisprflow.ai/articles/5510622673-re-verify-wispr-flow-permissions-after-updating
[dslow]: https://docs.wisprflow.ai/articles/4984532368-fix-taking-longer-than-usual-and-transcription-errors
[dsys]: https://docs.wisprflow.ai/articles/6344532666-android-system-requirements
[ddev]: https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements
[dinstall]: https://docs.wisprflow.ai/articles/2809924024-android-download-installation-guide
[dfake]: https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow
[dbank]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[dlimit]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[d20]: https://docs.wisprflow.ai/articles/4841123325-longer-dictation-sessions-now-up-to-20-minutes
[dreview]: https://docs.wisprflow.ai/articles/3403001819-the-rate-wispr-flow-notification-on-android-how-it-works-and-how-to-stop-it
[dsmart]: https://docs.wisprflow.ai/articles/6568835559-why-wispr-flow-sometimes-removes-or-changes-words-on-android-smart-formatting
[dplans]: https://docs.wisprflow.ai/articles/4877130308-plans-upgrades-and-word-limits-on-android
[dfree]: https://docs.wisprflow.ai/articles/4760791189-free-tier-weekly-word-cap-and-bonus-words-remove-desktop-trial-experiment
[dpaste]: https://docs.wisprflow.ai/articles/7971211038-fix-text-not-pasting-after-dictation
[dnq]: https://docs.wisprflow.ai/articles/1621472516-flow-fails-to-detect-text-fields-or-inserts-incorrectly-on-non-qwerty-keyboard-layouts
[dmic]: https://docs.wisprflow.ai/articles/4351452717-troubleshooting-mic-issues
[dfw]: https://docs.wisprflow.ai/articles/3566082841-fix-missing-first-words-in-transcriptions
[dvivo]: https://docs.wisprflow.ai/articles/8718704523-keep-wispr-flow-running-on-your-vivo-phone
[ddisc]: https://docs.wisprflow.ai/articles/9192039587-using-wispr-flow-discreetly-microphone-guide
[dnav]: https://docs.wisprflow.ai/articles/5096240724-navigating-the-wispr-flow-app-desktop-ios-and-android
[dlang]: https://docs.wisprflow.ai/articles/5899191431-flow-is-transcribing-in-the-wrong-language
[dmulti]: https://docs.wisprflow.ai/articles/3191899797-use-flow-with-multiple-languages
[dexp]: https://docs.wisprflow.ai/articles/4048537120-what-to-expect-from-flow-accuracy-and-known-limitations
[dsync]: https://docs.wisprflow.ai/articles/5284722493-sync-flow-across-your-devices
[dswitch]: https://docs.wisprflow.ai/articles/1846165703-switching-accounts-on-android
[dlogin]: https://docs.wisprflow.ai/articles/1753832329-login-issues-with-wispr-flow
[dopen]: https://docs.wisprflow.ai/articles/2809372297-what-to-do-if-the-app-doesn-t-start-up-after-signing-in-and-clicking-open-wispr-flow
[dnotif]: https://docs.wisprflow.ai/articles/2250194357-customize-notification-preferences-by-category
[psaas39]: https://pricingsaas.com/companies/wisprflow/diffs/2026W39
[psaasvague]: https://pricingsaas.com/news/article/wisprflow-swaps-its-1-000-word-mobile-dictation-cap-for-vague-wording
[upricing]: https://www.usagepricing.com/blueprint/activity/wisprflow-2026-10-23-free-iphone-word-limit-cut
[9to5mac]: https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/
[dsec]: https://docs.wisprflow.ai/articles/3147443438-security-overview
[wdata]: https://wisprflow.ai/data-controls
[da11y]: https://docs.wisprflow.ai/articles/3941699399-keyboard-and-screen-reader-accessibility-in-wispr-flow
[aqua]: https://aquavoice.com/android
[pingoru]: https://pingoru.io/providers/wispr-flow/incidents/2897
[aospams]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java#L793-L830
[aospsession]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/core/java/com/android/server/wm/Session.java#L729-L758
[aosppwm]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/policy/PhoneWindowManager.java#L2518-L2545
[aospas]: https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/core/java/com/android/server/am/ActiveServices.java#L7522-L7545

---

## Verification log (second pass, 2026-12-23)

Second check of this report. Method: fresh, differently worded web searches (result summaries only; no non-GitHub page could be opened), direct reads of the four cited GitHub pages, and direct reads of AOSP source on the `aosp-mirror/platform_frameworks_base` GitHub mirror at tags `android-11.0.0_r1`, `android-12.1.0_r1`, `android-13.0.0_r1`, `android-14.0.0_r1` and `android-15.0.0_r1`. Verdicts: **confirmed** (independent corroboration or primary source read directly), **partial** (stated part holds), **unverified** (could not corroborate; the default), **contradicted** (evidence against). "Extract" means text returned by the search index, not a page read.

| # | Claim checked | Verdict | Evidence and notes |
|---|---------------|---------|--------------------|
| 1 | Android launch 2026-02-23, free with no usage caps during early access | confirmed | [9to5Google](https://9to5google.com/2026/02/23/flow-dramatically-improves-android-voice-typing-without-replacing-gboard/) (free, no caps on usage, per extract), [Wispr changelog](https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket) ("for a limited time ... free, unlimited dictation"), [HotHardware](https://hothardware.com/news/wispr-flow-ai-dictation-app-android), [TechCrunch](https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation/) headline and date |
| 2 | Flow on Android is a bubble over the existing keyboard, not an IME; FAQ sentence "On Android, Flow does not use a keyboard." | partial | Substance confirmed by 9to5Google, Fast Company, the field guide and Wispr's Android page extract ("Flow works alongside your existing keyboard"). The exact FAQ sentence was not re-found |
| 3 | Build details from an app-mirror listing | unverified | The page could not be re-found. Details removed. The Android 13 minimum and the overlay permission are confirmed by Wispr docs and the field guide |
| 4 | Play listing 4.6–4.8★, 1M+ downloads | confirmed | Several listing snapshots: 4.7★/23.9K, 4.6★/23.6K, 4.8★/4.08K, 4.6★/14.7K (en-IN); IndieTower 4.7/11,759. Review-count range widened to "about 4K–24K". AppBrain's 4.37/9.8K/1.5M was not re-found (unverified) |
| 5 | "Best Innovative App", Google Play Best of 2026 (US) | confirmed | [Google blog](https://blog.google/products-and-platforms/platforms/google-play/best-of-play-awards-2026/) and secondary coverage ([Android Central](https://www.androidcentral.com/apps-software/google-play-store/best-of-2026-google-play-top-winners-celebrations), [TalkAndroid](https://www.talkandroid.com/535595-google-play-best-of-2026-apps-games-books/)); announced 2026-11-17 |
| 6 | Review dashboard: 7,007 reviews; 592 reliability complaints at 2.51★, 81% Android; 240 bubble (83 disappear, 53 banking); 168 setup; 191 privacy; 138 login; Android 3.77★ vs iPhone 4.42★ | verified with corrections *(corrected 2026-12-24, addendum 12)* | Source is the public repository [rev-repo]; totals reproduced from its CSV. Figures are both-platform, primary-label counts; the star values are category-wide means. Android-only values are in addendum 12 section 2.4. Second-pass note, now superseded: the [dashboard](https://wispr-reviews-site.vercel.app/) was reached by the search index and the quoted figures match it, so transcription is right. No other source carries any of the figures; the "7,007" total was not seen; the page shows a negative count in one category row; author and method are not stated. Its averages are over written reviews and differ sharply from the store rating |
| 7 | A second aggregator's summary of low-star reviews | unverified | Not found by any second-pass search; its counts are inconsistent. Detail removed |
| 8 | Insertion failure → clipboard + History; Copy button when insertion cannot be confirmed | confirmed (extract) | Help-centre extracts: "When insertion fails, Flow copies the transcript, offers Paste in the Flow Bubble and saves the transcription in history"; Copy button "appears when insertion can't be confirmed". Docs differ between versions on when the Copy button shows |
| 9 | WhatsApp/Telegram: no notice at all may appear even when text is missing | unverified | Exact sentence not re-found; nearest current wording speaks of insertion that cannot be confirmed, with a Copy button. Report text now says so |
| 10 | Dictating mid-draft "can replace that draft text in some apps" | unverified, with counter-evidence | Not re-found. Current extracts (paraphrased): Flow does not replace existing field contents, adds text at the end when it cannot determine cursor placement, and leaves non-empty or unreadable fields untouched. Report bullet rewritten as conflicting |
| 11 | Force-stop: nothing recovers until the app is reopened; Flow cannot re-enable accessibility | confirmed | Docs extracts ("After a force-stop, Android blocks automatic restart"; "Only you can re-enable accessibility ... Flow cannot restore that permission automatically"). AOSP: [`AccessibilityManagerService.onHandleForceStop`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java#L793-L830) removes the package's services from the enabled list |
| 12 | "Several OEM builds switch the service off when the process is killed or force-stopped" | partial (corrected) | Force-stop disabling the service is stock AOSP, not OEM-specific (row 11). On a plain process death AOSP marks the service crashed, keeps it enabled and rebinds with `BIND_AUTO_CREATE` ([`AccessibilityServiceConnection`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/accessibility/java/com/android/server/accessibility/AccessibilityServiceConnection.java#L372-L393)). OEM revocation beyond that is user- and vendor-reported only (Samsung community, Grammarly, Norton, AdGuard support pages) |
| 13 | Per-OEM step table | partial | Matches the [field guide chapter](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md) (read directly) for Samsung, Xiaomi, OPPO, vivo, Huawei/Honor, Realme, Motorola, Transsion. Field guide says Pixel needs no steps and lists OnePlus with "Don't optimize" only; the extra Pixel and OnePlus steps rest on docs extracts |
| 14 | No offline; recording refused offline; grey bubble; "No internet. Try again later." | confirmed (extract) | Docs extracts: bubble "turns grey when the device is offline"; "neither tap nor hold starts recording"; FAQ "Flow requires an internet connection to transcribe your speech using our fastest models" |
| 15 | "Dictation failures on Android" incident 2026-08-02 to 2026-08-05, about 2 d 17 h, Android only | confirmed (mirrors) | [ServiceAlert mirror](https://servicealert.ai/incident/wisprflow/01kz2dfb2nfg0dmpedjczsx96s): start 2026-08-02 23:38 UTC, resolved 2026-08-05 16:52 UTC, other platforms unaffected; [StatusGator](https://statusgator.com/services/wispr-flow): about 2 d 17 h 21 m. Computed interval 2 d 17 h 14 m. Official status page not readable. Ranked-table wording "3-day outage" changed; extent of impact unknown |
| 16 | Sign-in outage "with redirect loops" on 2026-03-27 | partial | A "Sign-in and sign-up services degraded" incident starting 2026-03-27 15:19 UTC is listed by [Pingoru](https://pingoru.io/providers/wispr-flow/incidents/2897) (incident id as returned by search; could be a neighbouring entry) and a third-party reliability log (getvoibe.com, apparently a competing vendor). "Redirect loops" not found; duration disputed. Report text corrected |
| 17 | Accessibility shortcut toggle causes "Oops, something isn't right"; same text can mean missing microphone access | confirmed (extract) | Help-centre extracts of the accessibility-permission, setup and Play-permissions articles |
| 18 | Accessibility service cannot be enabled from a work-profile install | confirmed | [Work profiles article](https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles) extract; consistent with the AOSP comment "Only the profile parent can install accessibility services" (same file as row 11, L803–804). The field guide's "Flow works on Android work profiles" is contradicted by the first-party article |
| 19 | Restricted settings since Android 13; Enhanced Confirmation Mode in Android 15 | confirmed | AOSP: `OP_ACCESS_RESTRICTED_SETTINGS` present in [`AppOpsManager` android-13.0.0_r1](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/java/android/app/AppOpsManager.java#L1335), absent at `android-12.1.0_r1`; `ECM_ENHANCED_CONFIRMATION_SERVICE` in the [Android 15 system API](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-15.0.0_r1/core/api/system-current.txt#L3790) |
| 20 | Android 17 Advanced Protection restricts the accessibility API to `isAccessibilityTool` apps; voice-input tools qualify; others revoked | confirmed (press) | [The Hacker News, March 2026](https://thehackernews.com/2026/03/android-17-blocks-non-accessibility.html) and [October 2026](https://thehackernews.com/2026/10/android-17-advanced-protection-locks.html), [Android Authority](https://www.androidauthority.com/android-17-beta-2-advanced-protection-mode-accessibility-apps-3648860), [Security Affairs](https://securityaffairs.com/189497/security/advanced-protection-mode-in-android-17-prevents-apps-from-misusing-accessibility-services.html), heise, Malwarebytes. Google's developer page was not read. Whether a general dictation app may declare `isAccessibilityTool` is open |
| 21 | Android "lacks Privacy Mode" / "still rolling out" | contradicted (outdated) | First-party extracts: [Security Overview](https://docs.wisprflow.ai/articles/3147443438-security-overview) places the Android toggle in Settings → Data & Privacy and in onboarding, off by default, a compliance page calls the Android toggle basic; [data controls](https://wisprflow.ai/data-controls) says it is now labelled "Improve the model for everyone". Report corrected in §1, §2.5, §2.11 |
| 22 | Wispr: service "asks only to read the content of the window you are typing in"; no gesture control or key-press monitoring; Play reminders cannot be turned off by Flow | confirmed (extract) | [Play permissions article](https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions) extract. §2.12 previously quoted a different wording ("filter your key presses") for the same statement; fixed |
| 23 | Play listing: "Android does not provide a standard API ..." and "does NOT use the Accessibility Service to collect ... when dictation is not active" | partial | Second sentence confirmed via listing mirrors. First sentence: an exact-phrase search matched the Play and APKMirror listing pages but returned a paraphrase |
| 24 | Free cap arrived in the week of 2026-09-21 | confirmed | [PricingSaaS 2026-W39](https://pricingsaas.com/companies/wisprflow/diffs/2026W39): Android free limit "Unlimited" → 1,000/week on 2026-09-21, shared with iPhone. ISO week 39 of 2026 begins Monday 2026-09-21. Independent of the review dashboard |
| 25 | Cap "arrived without warning" (34 reviews) | supported by user reports *(corrected 2026-12-24, addendum 12)* | 32 Android reviews say there was no warning. No Wispr announcement found. Launch coverage and Wispr's changelog called the free period limited-time; no end-of-offer announcement found. Severity sentence in §2.6 softened |
| 26 | Limits: warn 800, slow 1,000, block 1,500 per week; shared Android/iOS count | partial | [UsagePricing](https://www.usagepricing.com/blueprint/activity/wisprflow-2026-10-23-free-iphone-word-limit-cut) snapshot: Android 1,000/1,500, iPhone 550/750 (2026-10-23). Help extracts: warnings within 200 words of the allowance; allowance "pooled across your phones". Wispr's pricing page dropped numbers ([PricingSaaS](https://pricingsaas.com/news/article/wisprflow-swaps-its-1-000-word-mobile-dictation-cap-for-vague-wording)). Per-platform numbers vs pooled allowance not reconciled |
| 27 | Pro price "quoted inconsistently" at $12, $15, $20 | partial (reframed) | Pricing-page extract: $12/month billed annually; third-party guides and The Next Web: $15 month-to-month. Same plan, two billing periods. $20/$15 not corroborated |
| 28 | Fast Company: only two gripes — bubble lingers; bubble covers content | partial | "My only two gripes with Wispr Flow on Android" and "occasionally sticks around a little longer than it should" re-confirmed ([Fast Company](https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives)). The second gripe's sentence was cut off in every extract |
| 29 | 9to5Google reader comment | partial | Comment text re-confirmed; its rank among comments was not |
| 30 | Snooze fixed at 10 min; bubble returns to default right edge; size 4 steps; opacity 20–100% | confirmed | Snooze article extracts ("default right-edge position ... not where you left it"; duration "cannot be customized"); size and opacity values in the field guide read directly (which cites Wispr's article) |
| 31 | Banking detection: Android only, cannot be turned off, "over 100" apps | partial | "works on Android only, and cannot be turned off" confirmed by extract of the [article](https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow). "Over 100" is the field guide citing that article. Named apps other than BHIM were not re-seen No current extract gives a count; treat the number as unknown *(corrected 2026-12-24, addendum 13)* |
| 32 | Five-minute Android session cap, no countdown, cannot be changed; desktop 20 minutes | confirmed (extract) | [Session limits article](https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android) extract; field guide agrees. Older help text (no maximum; 6 minutes) still exists |
| 33 | Smart Formatting "always applied, no toggle" on Android | confirmed (extract) | Two help articles |
| 34 | Start/stop sounds "always play on Android — there's no toggle" | confirmed (extract) *(corrected 2026-12-24, addendum 13)* | Two Wispr help-centre extracts say Android sounds always play with no toggle (addendum 13 §3.4). §2.8 and §2.11 restored |
| 35 | Requirements: Android 13+, accelerometer, tablets/foldables not officially optimized, Chromebook/Android Go unsupported, 6 GB RAM | partial | All confirmed by extract except the RAM/storage figures (cut off). Field guide contradicts on tablets/Chromebooks |
| 36 | About 32% of active devices are below Android 13 | confirmed | Per-version figures match [9to5Google](https://9to5google.com/2026/10/30/android-17-is-on-1-of-devices-after-four-months-android-16-on-over-25/), Android Authority, Beebom (Android Studio data, 2026-10-19). 1+25.4+14.7+15.3+11.8 = 68.2; 100−68.2 = 31.8; cross-check 43.6−11.8 = 31.8 |
| 37 | Aqua Voice Android 10+; CleverType Android 7+ | confirmed (vendor statements) | [Aqua Voice Android page](https://aquavoice.com/android) and 2026-10-06 press release; [CleverType post](https://www.clevertype.co/post/wispr-flow-for-android-vs-clevertype-a-floating-mic-or-a-full-keyboard) (Android 7.0 and up, per extract). The report's Fast Company citation for Aqua was wrong and is replaced |
| 38 | `AccessibilityInputConnection.commitText` exists from API 33 and inserts at the cursor | confirmed | [`InputMethod.java` at android-13.0.0_r1](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/java/android/accessibilityservice/InputMethod.java#L197-L239) (file is 404 at `android-12.1.0_r1`); `onCreateInputMethod`, `FLAG_INPUT_METHOD_EDITOR` in the Android 13 `core/api/current.txt`, absent in 12L |
| 39 | `ACTION_SET_TEXT` replaces the whole field value | confirmed | [`AccessibilityNodeInfo.java`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/java/android/view/accessibility/AccessibilityNodeInfo.java#L431-L446): "sets the text of the node ... will also put the cursor at the end of text" |
| 40 | `HIDE_OVERLAY_WINDOWS` / `setHideOverlayWindows` from Android 12 | confirmed | Present in `core/api/current.txt` at `android-12.1.0_r1`, absent at `android-11.0.0_r1` |
| 41 | Accessibility overlay needs no "Display over other apps" grant and avoids the system overlay notice (TalkToMe PR; §2.8, §4.2) | confirmed | [TalkToMe PR #3](https://github.com/bsaiprasad13-main/TalkToMe/pull/3) read directly (merged 2026-10-03; tested by its author on one device). AOSP: [`PhoneWindowManager.checkAddPermission`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/policy/PhoneWindowManager.java#L2518-L2545), [`Session.onWindowSurfaceVisibilityChanged`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/core/java/com/android/server/wm/Session.java#L729-L758), [`ActiveServices`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/services/core/java/com/android/server/am/ActiveServices.java#L7522-L7545). Caveat added to §4.2 about the lost `SYSTEM_ALERT_WINDOW` foreground-service exemption |
| 42 | EnviousWispr #668: statements about how Wispr Flow is built | unverified | [Issue](https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/668) read directly (opened and closed 2026-12-20; Galaxy S26 Ultra, Android 17; says Wispr Flow worked in the same Samsung Notes editor). It does not say how its statements were established. Removed from §2.1 and §2.7; not used for the design |
| 43 | SandFly #271: bubble invisible above the braille keyboard; no clickable control; Wispr Flow 2.8.8, Galaxy S24, Android 17 | confirmed | [Issue](https://github.com/aaron-gh/SandFly/issues/271) read directly (opened 2026-11-26, closed 2026-11-29). Personal detail removed |
| 44 | "No first-party statement on TalkBack support was found" | contradicted | Wispr's ["Keyboard navigation and screen reader accessibility"](https://docs.wisprflow.ai/articles/3941699399-keyboard-and-screen-reader-accessibility-in-wispr-flow) article (extract): tested with TalkBack on Android; other screen readers untested. §2.18 and open question 14 corrected |
| 45 | Canto-2 reached "Android in the Americas only at launch" (listed as an Android gap) | contradicted | [9to5Mac](https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/) and Wispr's What's new page: "Mac, Windows, iOS, and Android in the Americas, with rollout to other regions underway". Regional, not platform, staging. Wispr's post is dated 2026-11-23; press says 11-24. Table row corrected |
| 46 | Survivability fixes dated 2026-05-01 (v1.5.113), 2026-07-02 (v2.0.9), 2026-08-28 | partial | Bubble-recovery entry text confirmed; a 2026-05-01 reliability post exists. Dates and version labels not independently confirmed; "v2.0.9" also appears against a 2026-12-10 entry. Report softened |
| 47 | Android Police quotations (three pieces) | unverified | None re-found. Wikipedia summarises an Android Police review as noting the internet requirement. Caveat added in §2.3; one removed from §2.1 |
| 48 | Make Tech Easier: paste bug is the most common issue | partial | One second-pass extract supports the paste problem being called the most common issue and the app feeling like an early release; a second search could not re-find the passage. App-switch disconnection not re-found |
| 49 | Sign-out deletes local transcripts and audio irreversibly; no sync | confirmed (extract) | [Switching accounts](https://docs.wisprflow.ai/articles/1846165703-switching-accounts-on-android) and related articles. "No local undo" wording and backup exclusion not re-found |
| 50 | TechCrunch: infrastructure rewrite made dictation 30% faster; TechCrunch India piece dated 2026-05-09 | confirmed | TechCrunch extracts for both articles; Wispr's own launch post repeats the 30% figure (company claim) |

Arithmetic and internal-consistency checks: Android 13+ share (68.2% / 31.8%) holds; August incident length holds (2 d 17 h); ISO week 2026-W39 starts 2026-09-21. Inconsistencies fixed: "3-day outage" (table) vs "2 days 17 hours" (§2.3); "every Android Police piece" vs "×2"; one Wispr statement quoted with two different wordings (§2.5, §2.12); "$12 vs $15" presented as a contradiction; Privacy Mode status; Canto-2 row.

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §0 method limit 3; §6 item 3; log row 6; Source credibility | "Anonymous dashboard, method and counts unverifiable" → front end of a public repository with full review text, dates, versions and hand-checked labels | 12 |
| C2 | §0 baseline, Android 3.77★ against iPhone 4.42★ | 60% → 59% of the reviews; tag raised from unverified to primary | 12 |
| C3 | §1 ranking note | Order is the second-pass order; addendum 12 §4 holds the re-ranked ledger | 12 |
| C4 | §1 table, frequency cells of rows 1–20 | Both-platform dashboard counts → Android-only counts from the open dataset | 12 |
| C5 | §1 rows 8, 9 and 10, issue cells | Nags = system overlay notice plus permanent notifications; sign-in only (no review complains about sign-out deleting data); banks refuse to run while the service is enabled (not Flow hiding its bubble). Row 10 status: "By design" → "Not fixed by bubble-hiding" | 12 |
| C6 | §1 new row 21 | Added the missing issue: wrong words and decline over time | 12 |
| C7 | §1 row 15; §2.15; §6 item 8 | "Contradictory docs" on language → no Auto-detect on Android; the contrary page is an older one | 13 |
| C8 | §1 row 5; §2.5; §2.11 Privacy Mode row | "Fewer controls" stood for "no local-history options"; that was true through September 2026, December docs describe keep / 24 h / never | 13 |
| C9 | §2.1 Play review on the clipboard | Paraphrase with "not very frequent" → verbatim text; the last sentence is ambiguous | 12 |
| C10 | §2.1 Frequency | 592 at 2.51★ → 512 Android complaints at 2.39★, with the label-quality warning | 12 |
| C11 | §2.2 Frequency | 240 at 2.84★, 83 disappear → 253 at 2.63★, 93–96 disappear or stop on a full read | 12 |
| C12 | §2.4 Frequency | 168 complaints at 2.26★ → 154 Android complaints at 1.70★ | 12 |
| C13 | §2.5 quote bullet and Frequency | 191 / 196 unreconciled → 147 Android complaints at 1.86★; the two figures are two counting rules | 12 |
| C14 | §2.6 week of 21 September; Severity; log row 25 | "Without warning" count unverified → 32 Android reviewers say so in their own words; whether Wispr announced the change is still open | 12 |
| C15 | §2.6 Play quote on price | Paraphrase → verbatim review `79f013b1` | 12 |
| C16 | §2.6 Frequency | 331 and 127 both-platform reviews → 221 and 107 Android reviews | 12 |
| C17 | §2.7 Frequency | "Part of the 240" → 51–54 of 264 Android bubble reviews | 12 |
| C18 | §2.8 Sounds; §2.11 Sound toggle row; §6 item 17; log row 34 | "Unverified" → confirmed by two help-centre extracts: no toggle on Android | 13 |
| C19 | §2.8 overlay warning and root cause; §6 item 4 | S24 Ultra "system messages" unidentified → they are Android's "displaying over other apps" notice; 17 Android reviews complain of it, 5 uninstalled | 12 |
| C20 | §2.9 heading and Frequency | "Destructive sign-out" as a complaint → no review complains of it; 116 Android sign-in complaints at 1.41★ | 12 |
| C21 | §2.10 heading, Frequency, Severity; §5 Banking row | Reviewers mean the bank refusing to run, not Flow withdrawing its bubble. 53 (pattern match) → 45 on a full read (addendum 11's own class count is 41). Severity Medium → High for those affected | 11, 12 |
| C22 | §2.10 first bullet; log row 31 | "Over 100" apps → number unknown; no current extract gives a count | 13 |
| C23 | §2.11 Rich-text snippets row | Plain text only → formatted text in compatible apps | 13 |
| C24 | §2.11 feature requests | 3% of reviews, led by platform parity → 6.5% of Android reviews, led by a real keyboard | 12 |
| C25 | §1 row 12; §2.12 | "Bubble only with the on-screen keyboard" → that is the default; an optional switch has existed since about August 2026 | 13 |
| C26 | §2.16 | The "no maximum" text is a leftover line in the desktop article, not a second Android limit | 13 |
| C27 | §3 item 1 | 874 praise reviews "at 4.28★" → both-platform count; the star value is the category mean | 12 |
| C28 | §2.1 closing line; §4.1 items 1 and 2 | Splice-with-set-text and "read-back verifies" → three outcomes, paste only after proven failure, set-text only into an empty field | 14 |
| C29 | §4.10 | "Where a bank hides overlays, the keyboard path still works" → banks refuse to run while the service is enabled; the keyboard helps only once the service is off, and not with HSBC-group apps | 11 |
| C30 | §5 Battery drain row | "Not substantiated" → small but substantiated (44 Android complaints) | 12 |
| C31 | §5 rows on insertion failures, tablets/DeX, notifications | "No user reports found" → reports now exist | 12, 14 |
| C32 | §6 item 11 | Battery, Docs/Sheets, Termux, tablets, foldables and DeX no longer lack reports; only games, full-screen and split-screen do | 12 |

### Source credibility

- **Wispr help centre, changelog, pricing and Play listing (first-party).** Authoritative for what Wispr says, but every item here is a search-index extract, article versions conflict with each other, and the pages change month to month. Quote only after a direct read.
- **AOSP source on GitHub and public GitHub issues/PRs (read directly).** Strongest evidence in the report for platform behaviour. Source reads cover Android 11–15 tags only; Android 16 and 17 behaviour was not read.
- **`wispr-reviews-site.vercel.app` (review dashboard).** Front end of the public repository `abhinavgupta0809/wispr-reviews`: named GitHub author, documented method, full review text, LLM labels with a 120-row hand check. Independent of Wispr. Good for counts and quotes; weak for the Reliability category boundary, for anything regional, and for star trends. *(corrected 2026-12-24, addendum 12)*
- **`vkorost/wispr-flow-field-guide` (GitHub).** Unofficial and, by its own README, AI-assisted: built from a scraped copy of Wispr's help centre plus LLM-synthesised research, fact-checked only against that help centre, no hands-on testing, last updated June 2026. It is a digest of the first-party docs, not independent confirmation, and is stale on billing, work profiles, device support and privacy controls.
- **EnviousWispr #668 and TalkToMe PR #3.** Single developers of other dictation apps. Used for their own apps' behaviour only. What they say about Wispr Flow's internals is unverified and was not used. EnviousWispr-Android is GPLv3, so no code from it goes into Just Talk.
- **SandFly #271.** One contributor's bug report about one third-party screen reader on one device; credible in detail, narrow in scope.
- **Status mirrors (ServiceAlert, StatusGator, Pingoru) and the `getvoibe.com` reliability log.** Mirrors agree with each other on the August incident; the log appears to be run by a competing dictation vendor and is used only for scope.
- **PricingSaaS and UsagePricing.** Automated pricing-page trackers; good for dates of page changes, weak for what users actually experienced.
- **Competitor or affiliate blogs (CleverType, LumeVoice, Routines, Wurd, Netizens Choice, others).** Commercial content. Used only for the vendors' own product facts or as attributed opinion; their statements about Wispr (Privacy Mode status, prices, "least mature platform") could not be confirmed, or were out of date, where checked.
- **Press (9to5Google, Fast Company, TechCrunch, Android Police, Make Tech Easier, Beebom).** Reliable outlets, but quotations are index extracts; Android Police wording in particular could not be re-found.
- **Play and AppBrain review quotations.** Undated fragments without ratings; anecdotes, not measures.
