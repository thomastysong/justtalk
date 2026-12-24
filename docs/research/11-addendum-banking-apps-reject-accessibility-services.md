# 11 — Addendum: banking and payment apps that reject accessibility services (and sometimes keyboards)

Follow-up to reports 03, 04 and 08. Researched 2026-12-23.

**Question.** How do Android banking, payment and UPI apps decide to block when an accessibility service or overlay is present, can any manifest choice or "pause" design avoid it, and what does that mean for Just Talk's default insertion surface?

**How to read the tags**

- **[primary]** — read directly on 2026-12-23: AOSP/LineageOS source files and the review CSV in full; GitHub issues, PRs and READMEs in condensed form, so quotations from them are short and should be re-checked before being reused verbatim.
- **[search-extract]** — seen only as a search-engine summary (Wispr, Google, bank and vendor pages could not be opened directly).
- **[inference]** — reasoning from the above.

A "[primary]" tag on an issue means the report was read, not that the reporter's diagnosis is correct. Most reports are single-device observations. Statements about a named bank or app are reports by users, developers or the company's own pages, not tests by this project, and any app update can change them.

---

## 0. Bottom line

1. **The dominant trigger is the enabled accessibility service itself, not the overlay and not the bubble.** A third-party app can read the list of enabled accessibility services with no permission and no package-visibility filtering ([`getEnabledAccessibilityServiceList`][aosp-ams]) **[primary]**. An open-source dictation app tested this directly: ICICI iMobile still warned with no bubble drawn, and narrowing the service's event mask changed nothing ([openWispr PR #130][openwispr-130]) **[primary]**. Wispr's own help article says the same: banking apps "decide what to block based on the accessibility service you have enabled, so hiding the bubble changes nothing they see" ([Wispr banking article][wispr-bank]) **[search-extract]**.
2. **An in-app exclusion list cannot fix this.** Hiding the bubble for a listed app leaves the service in the enabled list. Only switching the service off does (§4).
3. **The planned no-overlay-permission design avoids a minority of cases only.** Not declaring `SYSTEM_ALERT_WINDOW` sidesteps overlay-permission checks and `HIDE_OVERLAY_WINDOWS`, and that is worth keeping, but most reports are about the service (§3, §7).
4. **Installing from Google Play avoids one large family of blocks, not all of them.** Singapore and Malaysian banks, Wise, Paytm and several European banking SDKs block *sideloaded* apps with accessibility enabled (§3.2). The banks that blocked Play-installed Wispr Flow (FNB, Alior Business and the unnamed banks in 32 other reviews) evidently do not depend on install source, and Google Pay India is reported to block a Play-installed app too (§3.1). For BankID, ENBD X, InstaPay, mBank and several others the reports do not say how the blocked app was installed, so they could belong to either family.
5. **`isAccessibilityTool` is readable by banks but no report shows it helping.** The flag is self-declared, and in the one report that tests it, a Serbian bank blanks its screen for a third-party screen reader that declares the flag while Google TalkBack gets through ([SandFly #387][sandfly-387]) **[primary]**. Play Integrity's exemption is for services that passed Google's enhanced accessibility review ([Play Integrity verdicts][pi-verdicts]) **[search-extract]**. Three maintainers independently refused to declare the flag for policy reasons (§4.2).
6. **A keyboard is not automatically safe either.** HSBC-group apps (HSBC UK, first direct, HSBC Australia) are reported to refuse to run when a keyboard outside their allowlist is the selected keyboard, and two October 2026 reports say merely *enabled* is now enough (§3.5) **[primary]**. This is one bank group against dozens for accessibility, but it removes "the keyboard path always works" as a promise.
7. **A real one-tap pause and a no-Settings resume both exist on Android 13–17, with a manifest condition.** `disableSelf()` removes the service from the enabled list. The system accessibility shortcut (hold both volume keys, or the accessibility button/gesture) turns a service back on without opening Settings, **provided the service does not set `flagRequestAccessibilityButton`** — if it does, Android deletes its shortcut assignment the moment it is switched off, and the flag is fixed by the manifest (§5) **[primary]**. The accessibility button or shortcut can therefore be a dictation trigger or the resume control, not both.
8. **Recommendation: the bubble should not be an unconditional default.** Keep the design brief's staged first run (in-app dictation, then keyboard, then bubble). At the bubble step, recommend the keyboard instead when a known-strict finance app is installed (today: Google Pay India and FNB; candidates such as BankID need testing), and for everyone make bank mode and its resume shortcut part of turning the bubble on. Do not promise that the bubble works alongside banking apps. Details and UX copy are under "Design implications".

---

## 1. What the 53 "banking" reviews actually say

Source: [a public review dataset][wr-repo], `data/raw_reviews.csv` (7,007 reviews; 4,119 Android, dated 2026-02-19 to 2026-10-11) **[primary]**. Android rows have no country: the `country` column is empty and `store_lang` is the Play language stream that returned the review, not the reviewer's location ([README][wr-repo]) **[primary]**.

The dataset's "53" comes from a regular expression applied to complaint and feature-request reviews ([`analysis/insights.json`][wr-insights], entry `i_banking`) **[primary]**. I re-read every Android review matching that pattern or a broader one (bank, payment, UPI, wallet, malicious, malware, fraud, financial).

| Class | Count | Notes |
|---|---|---|
| Bank or payment app refuses to run, or flags Flow | **41** | 1.0% of all Android reviews in the file |
| Ambiguous | 2 | e.g. "conflicts with bank apps not showing it" |
| The reverse complaint: the bubble appeared over a banking app | 2 | One of them is widely upvoted |
| Privacy worry or unrelated match | remainder | General distrust, antivirus warnings, pricing |

Within the 41 **[primary]**:

| Measure | Result |
|---|---|
| Ratings | 1★ 8, 2★ 6, 3★ 11, 4★ 7, 5★ 9; mean 3.07. Many praise the product and name this as the one blocker |
| Named institutions | FNB / First National Bank, South Africa: 7 reviews. "South African banking apps" generally: 1. Alior Business, Poland: 1. MTN Store app, South Africa: 1 (same review as one FNB mention). **32 of 41 name no bank** |
| UPI or Indian apps named | None. The file ends on 2026-10-11, before Google Pay India's November 2026 change (§3.1) |
| Wording | 18 use "malicious", "malware" or "suspicious software". The one quoted bank message is FNB's "Malicious software detected" |
| What the reviewer blames | Accessibility or "special access": 7. Overlay or bubble: 8, several marked as a guess. Not stated: the rest |
| What they did next | Uninstalled Flow, or said they must: 12. Uninstall and reinstall around every banking session: 2. Switch Flow off before banking and back on after: 6. No action stated: 14 |
| What they asked for | A keyboard or no-bubble mode: 3. An exclusion list or quick toggle: 4 |
| Developer replied | 4 of 41 |
| By month | Feb 1, Mar 10, Apr 3, May 6, Jun 1, Jul 6, Aug 7, Sep 6, Oct 1 — steady, not a launch-week spike |

The bank messages are generic warnings about enabled accessibility services or installed apps. Nothing seen in this research suggests that Wispr Flow itself is malicious.

Three reviews define the design problem (paraphrased) **[primary]**:

- One reviewer says many financial apps block accessibility access, so they switch Flow off before using any banking app.
- One reports that FNB blocked payment approvals with a "Malicious software detected" warning although Flow came from Google Play, and that they had to uninstall it.
- One otherwise satisfied reviewer says that once Flow is switched off they cannot switch it back on from the app, so they uninstall and reinstall every time.

**Reading.** FNB behaves differently from the rest: reviewers consistently say uninstalling was required, which points to an installed-app scan rather than an enabled-service check **[inference]**. One July review says South African banks can be used if Flow is disabled first, so even this is not uniform. I found no public description of FNB's mechanism (see Unresolved).

---

## 2. What another app can read about Just Talk

All from source. `aosp-mirror` `main` is Android 16-era (its `Build.java` ends at `BAKLAVA`); Android 17 behaviour was checked on LineageOS `lineage-24.0`, whose `Build.java` defines `CINNAMON_BUN = 37`.

| Signal | API | Who can read it | Source |
|---|---|---|---|
| Which accessibility services are **enabled and bound** | `AccessibilityManager.getEnabledAccessibilityServiceList()` | Any app. No permission check (annotated `@RequiresNoPermission` from Android 15); returns `userState.mBoundServices` with **no** package-visibility filter. Same logic in Android 13, 14, 15, 16 and LineageOS 24 | [AccessibilityManagerService.java][aosp-ams] **[primary]** |
| The same list as a string | `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` | Any app; the key is `@Readable` | [Settings.java][aosp-settings] **[primary]** |
| Which services are **installed** | `getInstalledAccessibilityServiceList()` | Filtered by package visibility (`filterAppAccess`), so the caller needs `QUERY_ALL_PACKAGES` or a matching `<queries>` entry | [AccessibilityManagerService.java][aosp-ams] **[primary]** |
| Per service: package, component, capabilities, flags, **`isAccessibilityTool()`** | Getters on `AccessibilityServiceInfo` | Any app that received the info object. The tool flag is a public getter and is parcelled. It is read straight from the manifest attribute with no verification | [AccessibilityServiceInfo.java][aosp-asi] **[primary]** |
| Work profile, Secure Folder, Private Space | — | No isolation: "We treat calls from a profile as if made by its parent as profiles share the accessibility state of the parent" | [AccessibilityManagerService.java][aosp-ams], [AccessibilitySecurityPolicy.java][aosp-secpol] **[primary]** |
| Shortcut assignments | `ACCESSIBILITY_SHORTCUT_TARGET_SERVICE`, `ACCESSIBILITY_BUTTON_TARGETS` | Any app; both `@Readable`. A paused service that is still assigned to a shortcut is therefore visible in principle | [Settings.java][aosp-settings] **[primary]** |
| The **selected** keyboard | `Settings.Secure.DEFAULT_INPUT_METHOD`; `InputMethodManager` | Any app. The selected input method is always visible to callers | [Settings.java][aosp-settings], [InputMethodManagerService.java][aosp-imms] **[primary]** |
| Other **enabled** keyboards | `getEnabledInputMethodList()` | Subject to package visibility. The raw setting is readable only by apps targeting API 33 or lower | same **[primary]** |
| Another app's overlay permission state | `AppOpsManager` check on `SYSTEM_ALERT_WINDOW` | `checkOperation` validates the package, not that caller and target match, so an app that can see the package can ask | [AppOpsService.java][aosp-appops] **[primary]**; that banks do this is **[inference]** |
| An accessibility overlay window | — | Not hideable: `setHideOverlayWindows` affects only alert-window types and toasts, and `TYPE_ACCESSIBILITY_OVERLAY` is not one of them | [WindowState.java][aosp-ws], [WindowManager.java][aosp-wm] **[primary]** |
| Install source of another package | Installer package name | RASP SDKs expose it per detected app (`installerStore`) | [Free-RASP-Flutter changelog][talsec-changelog] **[primary]** |

Consequences:

- A tool-flagged service **is** distinguishable from a non-tool one by any app. Because the flag is self-declared, a careful bank has no reason to trust it **[inference]**; the one report that tests it shows a tool-flagged service still shut out (§3.1).
- Narrowing `packageNames`, the event mask or the capabilities does not remove the service from the enabled list. One contributor tested `packageNames` against Swedish BankID and it still errored ([curbox #171][curbox-171]) **[primary]**.
- Work profiles and Secure Folder cannot hide the service. Reports agree for Samsung Secure Folder, work profiles and first direct ("irrespective of profile") ([curbox #284][curbox-284], [PrivSec #128][privsec-128]) **[primary]**. One GrapheneOS user says Private Space worked ([curbox #284][curbox-284]); another developer says it did not for Google Pay (not linked). HSBC is reported to refuse to run inside Private Space or Secure Folder at all ([The Register forum][reg-hsbc]) **[search-extract]**. Treat profiles as not a mitigation.

---

## 3. How banks and security SDKs decide

Five distinct checks appear in the evidence. Most bank apps do not publish which one they use, so the family is often an inference from which workaround worked. The most important unknown in many reports is how the blocked app was installed: without it, a "blocks any service" rule and a "blocks sideloaded services" rule look the same.

### 3.1 Blocks while a service is enabled, where the blocked app came from Play or its source is not stated

| App / region | What the user sees | Blocked app installed from | Evidence | Tag |
|---|---|---|---|---|
| **FNB, South Africa** | "Malicious software detected" | **Play** | Wispr Flow reviews; most reviewers had to uninstall (§1) | [primary], mechanism unknown |
| **Alior Business, Poland** | Not quoted | **Play** | No operations until Flow is switched off (§1) | [primary] |
| Unnamed banks in 32 Wispr reviews | "malicious", "malware", refusals | **Play** | §1 | [primary] |
| **Google Pay, India** | "Payments blocked due to suspicious activity"; later "…Restart your phone to unblock" | — | Google's help page says payments are paused when it finds "unrecognized downloaded app(s) with active accessibility permissions", tells users to switch them off and restart, and says Google Pay follows NPCI's Mobile Application Security Framework 2025 ([Google Pay Help][gpay-help], [security alerts][gpay-alerts]) | [search-extract] |
| | | **Play** | A developer reports their Play-installed focus app has triggered the block since mid-November 2026, and that they were referred between the Play and Google Pay support teams ([Play Developer Community][gpay-thread]) | [search-extract] |
| | | Not stated | Two independent developers report that in recent builds the block persists after the service is switched off until the phone is restarted (not linked) | [primary], single device |
| | | Not stated | A dictation app's user: access returned "a couple of hours" after disabling the service ([voicey #1][voicey-1]). Another maintainer: Google Pay needs every downloaded accessibility app off plus a restart ([ig-group-guard #8][igg-8]) | [primary] |
| **BankID** (Sweden; the launcher report does not name a country) | Error naming the offending app | Not stated | Refuses to run while an accessibility service is active; a launcher and a focus app are both affected; restricting `packageNames` did not help; apps that need no accessibility service are fine. One reporter saw it stop on a Samsung S25+ and return after an update ([Kvaesitso #1567][kv-1567], [curbox #171][curbox-171]) | [primary] |
| **ENBD X, UAE** | "For security reasons, this app cannot be used with VoiceOver enabled" | Not stated | Triggered by one focus app but not by Bitwarden or SD Maid on the same phone, so it is not a bare "list non-empty" test ([Mindful #343][mindful-343]) | [primary] |
| **Raiffeisen Moja mBanka, Serbia** | Whole screen empty to the service | Not stated | Blank for a third-party screen reader that declares itself an accessibility tool; Google TalkBack works; another Serbian bank's app works with both ([SandFly #387][sandfly-387]) | [primary] |
| **InstaPay, Egypt** | Not quoted | Not stated | "won't work if you enabled Accessibility permission to any app" ([PrivSec #1144][privsec-1144]) | [primary] |
| **mBank, Poland** | "security incompatibility" (paraphrase) | Not stated | Blocked with a dictation app's service on ([vocaphone #525][voca-525]) | [primary] |
| **BCA, Indonesia; Axis Mobile and SBI YONO, India** | Not quoted | Not stated | Blocked while another accessibility-based app's service is on; fine once it is off ([nectarlink #147][nl-147]) | [primary] |
| **RHB, Malaysia** | Pop-up at launch | — | From 17 November 2026 users must turn off Accessibility Services before login ([RHB notice][rhb]) | [search-extract]; one summary, a second search did not confirm it |
| **Thailand** | — | — | Banks suspend the app when accessibility services are enabled, following Bank of Thailand measures ([Blognone][bot-th]) | [search-extract], weak |
| Unnamed banks | Various | Outside Play or not stated | Lawnchair, SD Maid SE, AODLed, TitanTools ([Lawnchair #5520][lc-5520], [SD Maid SE #2074][sdm-2074], [AODLed #22][aod-22], [titantools #16][tt-16]) | [primary] |
| Unnamed banks | — | **Play** | A Play-listed dictation keyboard tells users to turn its accessibility service off "and your bank apps work again" ([Dictate Keyboard][dictate-play]) | [search-extract] |

Only the rows marked **Play** show that a store-installed, non-tool service is blocked. The "Not stated" rows may turn out to belong in §3.2.

Regulation is now driving this in at least India: NPCI's framework is described in an NPCI conference deck as including controls that block "misuse of accessibility services and screen mirroring" ([PCI SSC slides][npci-slides]; vendor summaries [Zimperium][npci-zimp]) **[search-extract]**. The circular itself was not read.

### 3.2 A sideloaded app with accessibility enabled

| App / region | Evidence | Tag |
|---|---|---|
| **DBS digibank, OCBC, UOB TMRW** (Singapore, Malaysia) | The banks' own pages: access is restricted when an app from outside official stores has accessibility permission on; uninstall it or switch the permission off ([DBS][dbs], [OCBC][ocbc], [UOB][uob]) | [search-extract] |
| **Wise** | Help article: the app can refuse to run when an accessibility app is active, with unofficial and non-store apps the main concern; switch the permission off and restart Wise ([Wise help][wise]) | [search-extract] |
| **Paytm, ICICI iMobile, BHIM** (India) | The same app's Play build does not trigger the block; its F-Droid and GitHub builds do. Paytm support said they block any non-Play app with a running accessibility service ([rethink-app #2861][rethink-2861]). A different developer says Paytm does not block on an idle accessibility service at all (not linked); the two are unreconciled | [primary] |
| **ICICI iMobile** | Warning names the app and shows a close-app countdown; fires with no bubble on screen; disappears after `disableSelf()` ([openWispr PR #130][openwispr-130]). Exact title reported as "Accessibility Permission Detected!" | [primary]; title is [search-extract] |
| **Axis, ICICI** | Message asks the user to disable the app's accessibility permission ([SwiftSlate #124][swiftslate-124]) | [primary] |
| **German co-operative and savings-bank apps** (VR Banking, VR SecureGo plus, a Sparkasse-family app) and a Raiffeisen app | The maintainer of an affected app reports two checks: any sideloaded app with accessibility enabled, and a list of known apps. The first does not concern store installs ([AmbientMusicMod #254][amm-254]) | [primary], maintainer's own account |
| **HSBC UK** | Customers locked out after installing Bitwarden from F-Droid ([Hacker News][hn-hsbc], [Tech News Day][tnd-hsbc]) | [search-extract] |
| **Hang Seng, Hong Kong** | Owner's summary of the bank's rules: sideloaded apps with accessibility on, debugging options, cloned apps ([titantools #16][tt-16]) | [primary] |
| **UBS, Switzerland** | Cannot log in with an F-Droid build's service running; maintainer says the Play build should work with most banks ([curbox #284][curbox-284]) | [primary] |
| **Nu** (country not stated) | A dictation app's author found Play-installed apps with accessibility on were not flagged while the sideloaded build was; marked tentative ([voz-local #19][voz-19]) | [primary] |

Play Integrity's "app access risk" verdict is the documented way to build this check: it reports other running apps that could capture the screen, control the device or draw overlays, prefixed `KNOWN_` for Play-installed or preloaded apps and `UNKNOWN_` for everything else, and it "automatically excludes verified accessibility services that have been through an enhanced Google Play accessibility review" ([Play Integrity verdicts][pi-verdicts], [Android Authority][aa-pi]) **[search-extract]**. A Play-installed non-tool service therefore still appears, as `KNOWN_*`; each bank chooses whether to act on it **[inference]**.

### 3.3 A scan of installed apps

Switching the service off does not help here.

- One app is refused because its name is on a security SDK's blocklist, not because of its service ([AmbientMusicMod #254][amm-254]) **[primary]**.
- Talsec's freeRASP, an open RASP SDK, scans installed apps against blocklisted package names and hashes, "risky permissions" and trusted install sources, and reports each hit with its installer store, reasons and permissions ([Free-RASP-Community README][talsec-community], [freeMalwareDetection README][talsec-fmd], [changelog][talsec-changelog]) **[primary]**. Its documentation describes sideloaded source plus accessibility plus overlay capability as a high-confidence indicator, and by default scans only user-installed and sideloaded packages ([Talsec docs][talsec-heur]) **[search-extract]**.
- Nordea's Danish and Norwegian apps refused to start in 2024 when TalkBack was merely installed; fixed server-side in June 2024 ([PrivSec #452][privsec-452], [#118][privsec-118]) **[primary]**.
- A bank told an SD Maid SE user to uninstall the app ([SD Maid SE #2074][sdm-2074]) **[primary]**. FNB's behaviour towards Wispr Flow fits here too **[inference]**.

### 3.4 Overlays

- DBS's business app, IDEAL, restricts access over the overlay permission; switching "display over other apps" off restores it ([DBS IDEAL][dbs-ideal]) **[search-extract]**.
- Play Integrity has a separate `*_OVERLAYS` response ([Play Integrity verdicts][pi-verdicts]) **[search-extract]**. A developer reports Google Pay acting on it, but on their own phone removing the overlay did not unblock payments; switching accessibility off did (not linked) **[primary]**.
- Eight Wispr reviewers blame the overlay, mostly as a guess (§1). The one controlled test found the overlay irrelevant ([openWispr PR #130][openwispr-130]) **[primary]**.

An accessibility overlay cannot be hidden or detected through the overlay APIs (§2). The only thing a bank can see is the service that draws it.

### 3.5 Keyboards outside an allowlist (HSBC group)

- **HSBC UK**: "We've detected apps on your device that pose a potential security risk"; the app shuts down. Offered fixes: switch to the device default keyboard, or uninstall. Switching the selected keyboard to SwiftKey lets the app run; the check repeats at launch and on return from Recents ([hackerskeyboard #997][hk-997]) **[primary]**.
- A Play-store build of FUTO Keyboard is affected, and the maintainer says HSBC keeps "a limited whitelist of keyboards" ([FUTO keyboard #773][futo-773]) **[primary]**. So this is a package allowlist, not an install-source test **[inference]**.
- **first direct** v6.00.0 (October 2026) lists the detected apps and offers "turn off accessibility for these app(s)", "switch to device default keyboard" or remove them; the reporter says it clears only when all third-party keyboards are disabled ([PrivSec #128][privsec-128]) **[primary]**. A second report from October 2026 also says an enabled-but-inactive keyboard is enough ([essentials #1228][ess-1228]) **[primary]**.
- **HSBC Australia** support: the bank "may restrict the mobile app usage if you are using untrusted keyboard" ([HeliBoard #2422][heli-2422]) **[primary]**. HSBC US's Play Store listing is reported to say the app "may restrict the use of certain third-party keyboard apps" (search summary only; not linked) **[search-extract]**.
- Automations that switch keyboard when the bank opens act too late for a launch-time check ([essentials #1228][ess-1228]) **[primary]**.

### 3.6 Other signals that travel with these

- Developer options, USB or wireless debugging: RBC and Hang Seng ([titantools #16][tt-16]); Google Pay India, according to one developer (not linked) **[primary]**. Tools that need developer options are therefore no answer for bank users.
- Active screen sharing and known remote-access apps: DBS ([DBS][dbs]) **[search-extract]**; Paytm, according to one developer (not linked) **[primary]**.
- Content hiding rather than refusal: views marked accessibility-data-sensitive, and freeRASP's `blockScreenControl`, expose nothing to non-tool services ([changelog][talsec-changelog]) **[primary]**. Report 08's R18 covers this case and only this case.

---

## 4. What worked and what did not

### 4.1 Worked

| Mitigation | Evidence | Limits |
|---|---|---|
| **Switch the service off** | Reported to work for almost every case in §3.1 and §3.2 | Google Pay India is reported to stay blocked until the phone restarts. Launch-time checks need the bank app reopened. Does nothing for §3.3 |
| **Install from Google Play** | Rethink's Play build passes Paytm, iMobile and BHIM; Curbox's maintainer says its Play variant should work with most banking apps; the Singapore and Malaysian rules are written that way | Only fixes §3.2 |
| **`disableSelf()` behind a tile or button** | iMobile's warning "disappears after one tile tap" ([openWispr PR #130][openwispr-130]); also shipped by [ig-group-guard][igg-readme], [VozLocal][voz-19], [StayClean][stayclean-3] | Re-enabling needs Settings or the shortcut (§5) |
| **Auto-pause when a listed bank app opens** | StayClean's "Bank Pass" turns its own service off when a bank or UPI app opens; Google Pay and one other app then complete payments ([StayClean #3][stayclean-3]) | Too late for apps that check at launch; needs a "switch back on" prompt afterwards |
| **Volume-key accessibility shortcut to resume** | Documented as the re-enable route by [ig-group-guard][igg-readme]; confirmed in source (§5) | One-time setup in Settings; untested on OEM skins |
| **Automatic pausing by tools that need developer options** | One accessibility app's "Pause for banking apps" is reported to work with Axis and YONO ([nectarlink #147][nl-147]) | Needs a computer or developer options, which some banks also block. Not used by Just Talk |
| **Stop needing accessibility for the feature** | Kvaesitso removed the requirement for two gestures ([PR #1784][kv-1784]). Two dictation projects concluded an IME should be the main surface ([ramblr #99][ramblr-99], [ThumbFree #11][thumbfree-11]) | The only complete fix |

### 4.2 Did not work, or no evidence that it works

| Idea | Result |
|---|---|
| Hiding the bubble, or drawing nothing | iMobile still warns ([openWispr PR #130][openwispr-130]) |
| Narrowing the event mask or idling the service | No change (same source) |
| Restricting `packageNames` | BankID still errors ([curbox #171][curbox-171]) |
| Removing `canRetrieveWindowContent` | **Not tested by anyone I found.** One developer treats read-only services as lower risk, but that is a heuristic (not linked). See Unresolved item 2 |
| Declaring `isAccessibilityTool` | No report of it helping. A self-declared screen reader is still blocked ([SandFly #387][sandfly-387]). Rejected on policy grounds by [titantools][tt-16], [ig-group-guard][igg-8] and [ramblr][ramblr-99] |
| An exempt list inside the app | Cannot work: the check is whether the service is enabled, not what it does in the bank app ([stillquest #37][sq-37], [SwiftSlate #124][swiftslate-124]) |
| Dropping the overlay permission | Helps only §3.4 |
| Work profile, Secure Folder, Shelter | No (§2) |
| Clearing Google Pay's block without a restart | No. Google's help page asks for a restart ([Google Pay Help][gpay-help]), and one developer reports the same (not linked) |
| Asking the bank to allowlist | No success reported for keyboards or screen readers ([FUTO #773][futo-773], [HeliBoard #2422][heli-2422]) |
| An automation app that switches things off as the bank opens | Races the launch check; one dictation app's service could not be reliably restored afterwards ([ramblr #254][ramblr-254], [essentials #1228][ess-1228]) |

---

## 5. Pause and resume: what the platform allows

**Pause.** `AccessibilityService.disableSelf()` removes the component from the enabled set and rewrites `ENABLED_ACCESSIBILITY_SERVICES` ([AccessibilityServiceConnection.java][aosp-asc]) **[primary]**. After it runs, neither readable signal in §2 shows the service.

**Resume.** No app can enable its own service. The system's accessibility shortcut can. For an app that targets above Android 10 and does not request the accessibility button, using the shortcut switches the service on if it is off and off if it is on. (For apps that target Android 10 or lower, only the hardware shortcut does this.)

This logic is present, unchanged in substance, in `android13-release`, `android14-release`, `android15-release`, `android16-release`, `main` and LineageOS `lineage-24.0` (Android 17) ([AccessibilityManagerService.java][aosp-ams], [LineageOS 24][los24-ams]) **[primary]**. Points that matter:

- **There is no `isAccessibilityTool` condition.** A non-tool service is toggled like any other.
- **It applies to every shortcut type** for an app targeting above Android 10 that does not request the accessibility button: holding both volume keys, the accessibility button or floating button, and the gesture.
- **Requesting the accessibility button breaks it.** For a service with `flagRequestAccessibilityButton`, the shortcut calls back into the running service instead of toggling it, and when the service is unbound Android removes it from every shortcut ("Remove the shortcut target for the unbound service which is requesting accessibility button") ([`removeShortcutTargetForUnboundServiceLocked`][aosp-ams]) **[primary]**. The user would have to re-assign the shortcut in Settings after every pause, which is no better than re-enabling the service there.
- **The flag cannot be dropped just before pausing.** For apps targeting above Android 10 it is taken from the manifest and runtime changes are ignored ([`updateDynamicallyConfigurableProperties`][aosp-asi]) **[primary]**.
- **So it is a build-time choice.** Either the accessibility button and shortcut start dictation (flag set), or they pause and resume the service (flag not set). Report 08 §12 and the design brief (JT-SRF-06) list them as dictation triggers; that and a shortcut-based resume are mutually exclusive.
- **No consent dialog on resume.** The shortcut path enables the service directly, and Settings is told no warning is needed for a service that is already assigned to a shortcut ([`isAccessibilityServiceWarningRequired`][aosp-ams]) **[primary]**. The very first use of the volume-key shortcut on a device shows a one-time system dialog instead of toggling; later uses show a toast ([AccessibilityShortcutController.java][aosp-asc-ctl]) **[primary]**.
- **Setup is a one-time trip to Settings**: Accessibility → Just Talk → Shortcut. The intent that opens a service's detail page is `@SystemApi`, so a direct deep link is not guaranteed ([Settings.java][aosp-settings]) **[primary]**.
- **If several features share one shortcut**, the system shows a chooser rather than toggling ([AccessibilityManagerService.java][aosp-ams]) **[primary]**.
- **A Quick Settings tile cannot resume.** The "Quick Settings" shortcut type only adds the app's own `TileService` to the panel; clicks go to the app ([`updateA11yTileServicesInQuickSettingsPanel`][aosp-ams]) **[primary]**. Every project that shipped a tile found the same: it can pause, not resume ([openWispr PR #130][openwispr-130], [ig-group-guard][igg-readme]).
- **Restrictions still apply at bind time**: device-admin policy, restricted settings for sideloaded apps, and in the Android 17 source an Advanced Protection restriction (`DISALLOW_NON_TOOL_ACCESSIBILITY_SERVICE`, behind a feature flag) under which only system or tool-declared packages are permitted ([LineageOS 24][los24-ams]) **[primary]**.

Not verified: behaviour on One UI, HyperOS and ColorOS, which ship their own accessibility settings (see Unresolved).

---

## 6. What Wispr and the other dictation apps say

- **Wispr Flow.** The banking article (updated 2026-12-11) covers Flow hiding its own bubble in listed apps. It says that this "changes nothing" banks see, says Android "can restrict accessibility in banking apps, which may interrupt Flow's connection without turning off its permission" and that Flow reconnects when the banking app closes, and asks users to report undetected apps to support. A companion article says only the user can re-enable accessibility after turning it off ([banking article][wispr-bank], [accessibility permission][wispr-a11y]) **[search-extract]**. No Wispr page found describes a control that switches the service off for banking; the documented route is Android Settings. Flow on Android has no keyboard mode (reports 01 and 03).
- I could not match "Android can restrict accessibility in banking apps" to anything in AOSP. The Android 17 accessibility manager contains no per-app mechanism that disconnects a service; the only app-driven restriction is filtering of data-sensitive views and events ([LineageOS 24][los24-ams]) **[primary, negative finding]**. It may describe an OEM feature or Flow's own handling (see Unresolved).
- **Typeless.** No help page on banking apps was found. It ships both a keyboard and a bubble (report 07).
- **Aqua Voice and Willow Voice.** Both Play listings describe an AccessibilityService-based design; neither mentions banking apps ([Aqua][aqua-play], [Willow][willow-play]) **[search-extract]**.
- **Dictate Keyboard** tells users on its listing to turn its accessibility service off "and your bank apps work again" ([Play listing][dictate-play]) **[search-extract]**.
- **Open-source dictation apps** hit the same wall within weeks of each other in late 2026: [openWispr][openwispr-130], [VozLocal][voz-19], [Voicey][voicey-1], [Vocaphone][voca-525], [SwiftSlate][swiftslate-124], [ramblr][ramblr-254] **[primary]**.

---

## 7. Detection signals against Just Talk's planned configurations

The table exists so that Just Talk can warn users honestly and pause itself. It is not a guide to avoiding a bank's checks, which are fraud controls (see "Bank mode", item 11).

Configurations:

- **A** — Bubble on, installed from Play: non-tool accessibility service enabled, `TYPE_ACCESSIBILITY_OVERLAY`, no overlay permission.
- **B** — The same build sideloaded (GitHub or F-Droid).
- **C** — Bubble paused: service switched off, app still installed.
- **D** — Voice keyboard enabled, selected only while dictating, then handed back to the user's keyboard.
- **E** — Dictation pad only: tile, launcher shortcut or share target opening Just Talk's own screen; result returned by clipboard or share. No enabled system component.

| Signal (section) | A | B | C | D | E |
|---|---|---|---|---|---|
| An enabled, non-exempt accessibility service, whatever its install source (3.1) | **Trips** | **Trips** | Clear; Google Pay India may need a reboot if the service was on earlier | Clear | Clear |
| Sideloaded app with accessibility enabled (3.2) | Clear | **Trips** | Clear | Clear | Clear |
| Play Integrity app access risk, if the bank acts on it (3.2) | Likely `KNOWN_CONTROLLING` | Likely `UNKNOWN_CONTROLLING` | Clear | Unknown | Clear |
| Installed-app scan: blocklist or permission heuristics (3.3) | Possible | More likely | Possible | Unlikely | Unlikely |
| Overlay permission held (3.4) | Clear | Clear | Clear | Clear | Clear |
| Overlay window detection or hiding (3.4) | Not detectable | Not detectable | n/a | n/a | n/a |
| Selected keyboard not on allowlist (3.5) | n/a | n/a | n/a | Clear at bank launch if hand-back worked; **trips** if Just Talk is left selected | Clear |
| Enabled keyboard not on allowlist (3.5, HSBC late 2026) | n/a | n/a | n/a | **Trips** | Clear |
| Developer options or ADB (3.6) | Clear | Clear | Clear, unless a privileged pause tool is used | Clear | Clear |
| Screen capture or sharing (3.6) | Clear while no screenshot or projection feature is used | same | Clear | Clear | Clear |
| Sensitive views hidden from non-tool services (3.6) | Field detection through the view tree fails; whether insertion through the input connection still works is untested | same | n/a | Works: keyboards get a normal input connection | n/a |
| Android 17 Advanced Protection | Service blocked | Service blocked | n/a | Works | Works |

Rows marked "likely" or "unknown" are **[inference]**; the Play Integrity categories for a specific service cannot be known without testing.

---

## Design implications for Just Talk

### Default surface

**Recommendation: the bubble is offered, never assumed; which surface first run recommends depends on what is installed.**

The design brief already stages first run as in-app dictation, then the Just Talk keyboard, then the bubble (JT-ONB-01 and -03), and already contains Bank mode (JT-REL-09). That order is right and should stay. What this research adds is the rule for the third step:

1. **A known-strict finance app is installed → recommend staying on the keyboard**, and say why. "Known-strict" means an app shown to block a Play-installed service: on today's evidence FNB, Alior Business and (from search extracts) Google Pay India. BankID, ENBD X, InstaPay, mBank and RHB are candidates until tested (§3.1). Checking for a short list of packages needs only `<queries>` entries, not broad package visibility **[inference]**.
2. **No such app → recommend the bubble**, with the banking disclosure shown before Android's accessibility dialog and Bank mode set up in the same flow.
3. **Never auto-enable or silently default.** The user sees both options and the trade-off either way.

Why not bubble-first for everyone:

- The bubble's enabling condition, an accessibility service that is switched on, is exactly what the largest family of bank checks looks for, and no manifest setting changes that.
- The trend is against it. In the last quarter of 2026: Google Pay India began blocking on enabled services and added a restart requirement, RHB announced a login block, and Android 17's Advanced Protection restricts non-tool services.
- For Wispr, 1% of all Android reviews are about this one issue and 14 of those 41 reviewers describe uninstalling. The same dataset records 66 Android requests for a keyboard in place of the bubble (report 03).

Why not keyboard-first for everyone:

- Outside the strict apps, the evidence for a Play-installed service being blocked is thin: most European, Singaporean and Malaysian rules target sideloaded apps, and nothing was found for US banks.
- The keyboard has its own exposure (HSBC group) and a clumsier loop, which the brief already calls "a fallback, not an equal".

If only one global default can be shipped, with no install check: bubble, with Bank mode set up during onboarding — except for an India launch, where it should be the keyboard until device testing shows otherwise. This is a judgement on incomplete evidence **[inference]**; Unresolved item 1 is the test that would settle it.

### Bank mode: what the brief's JT-REL-09 needs to say

1. **Pause is `disableSelf()`, not hiding.** Offer it from the bubble's menu, the Quick Settings tile, the session notification and Settings. Keep "Pause Just Talk" (service off) visibly separate from "Hide in this app" (service still on), so the exclusion list proposed in reports 03 and 04 is never mistaken for a banking fix.
2. **The "guided way back" should be the system accessibility shortcut**, set up during bubble onboarding. Until it is set up, the way back is a notification that opens Accessibility settings.
3. **That forces a choice the brief has not made.** JT-SRF-06 lists "Android's accessibility button and shortcut" as dictation triggers for M1b. The same control cannot also resume a paused service (§5). Recommendation: give the shortcut to resume. Dictation has many other triggers; resume has no other route that avoids Settings.
4. **Onboarding trap guard JT-ONB-05** treats the accessibility "shortcut" switch as a mistake to steer users away from. With shortcut-based resume it becomes a deliberate second step, so the guard has to distinguish "turned on the shortcut instead of the service" from "turned on both".
5. **An App Rule is too late for apps that check at launch.** Add an "open safely" path: a user-editable list of finance apps launched from Just Talk's tile or an app shortcut, which pauses first and then opens the bank. A foreground-triggered rule can remain as a second line, followed by a prompt to reopen the bank.
6. **The brief's suggested banking rule, "use the Just Talk keyboard here", does nothing by itself.** The bank still sees the enabled service. The rule has to mean "pause the service and use the keyboard", and for HSBC-group apps the advice is the opposite: keep the user's usual keyboard selected and dictate in Just Talk's own screen.
7. **Keyboard hand-back is a banking requirement.** If Just Talk is left as the selected keyboard, HSBC-group apps refuse to start. Hand back on every exit path, make "stay" an explicit choice, and tell HSBC customers how to disable the keyboard.
8. **Google Pay India needs its own copy.** Warn before the bubble is enabled that payments can stay blocked until the phone restarts, and after a pause offer "restart now" guidance for that app.
9. **Manifest rules that follow:** target above API 29; do not set `flagRequestAccessibilityButton`; no `SYSTEM_ALERT_WINDOW`; no screenshot capability; one stable `applicationId` on every channel.
10. **No privileged grants.** Tools that need developer options are not part of the design; some banks also block phones with those options on.
11. **No circumvention.** Do not spoof the installer, do not declare `isAccessibilityTool` to pass a check, do not ship a second package to dodge a blocklist. These are fraud controls; the product's job is to get out of their way quickly and honestly.
12. **A compatibility programme.** An in-app "a banking app complained" report capturing bank, country, exact message, Android version and active surface; a public compatibility list; outreach to RASP vendors and banks. Wispr asks users to report undetected apps to support; no public compatibility list from it was found.

### Corrections to earlier documents

- **Report 08, R18** ("Banking/secure apps hide views … Impact Low"): split it. Hidden views stay Low. "Banking and payment apps refuse to run while the service is enabled" should be **High impact** for the bubble, with likelihood varying by country. Add "HSBC-group apps reject non-allowlisted keyboards" as a separate Medium risk for the keyboard.
- **Report 08 §12 item 13 and design brief JT-SRF-06**: the accessibility button and shortcut cannot be both a dictation trigger and the Bank-mode resume control.
- **Report 03 §4 item 9**: 'a one-tap "pause" plus a user-editable exclusion list' should read "a one-tap pause that switches the service off, plus a resume shortcut". The exclusion list is a privacy and annoyance feature only. "An IME-only mode avoids that" holds except for HSBC-group apps.
- **Report 04 §4.10**: "where a bank hides third-party overlays, the keyboard path still works" misreads the mechanism. Banks do not hide the overlay; they refuse to run while the service is enabled. The keyboard path works only once the service is off, and not with HSBC-group apps if Just Talk is the selected keyboard.
- **Report 08, distribution**: Play-first has a second justification. A sideloaded build trips an additional family of bank checks, so any GitHub or F-Droid build should carry that warning.
- **Design brief D3** (tool status): tool status is not a banking fix on the evidence here. If Google's enhanced accessibility review were ever granted, Play Integrity would stop reporting the service, which would help only with banks that rely on that verdict **[inference]**.

### UX copy (drafts)

Onboarding choice:

> **How do you want to dictate?**
> **Just Talk keyboard** — a microphone that appears when you type. Needs microphone access only.
> **Floating bubble** — dictate over any app without switching keyboards. Needs Accessibility access. Some banking and payment apps will not open while this is on; you can pause it in one tap.

With a known-strict app installed, the keyboard carries the "Recommended" label and one more line:

> You have [app] on this phone. [app] is known to block while any app has Accessibility access, so we suggest the keyboard.

Bubble opt-in, before the system dialog:

> **Before you turn on the bubble**
> Banks and payment apps often check whether any app has Accessibility access, and some refuse to open if one does. They cannot tell what Just Talk does with it, so they block to be safe.
> When that happens, pause Just Talk, use your bank, then resume. We will set up both now.
> If you use Google Pay in India, the keyboard is the better choice: Google Pay can stay blocked until you restart your phone.

Shortcut setup:

> **Set your resume shortcut**
> Android will not let any app switch its own Accessibility access back on. Holding both volume keys can.
> In the next screen, tap **Just Talk shortcut** and choose **Hold volume keys**.

(The setting's labels differ between phone makers and were not checked on devices; the copy must be written per maker.)

Paused notification:

> **Just Talk bubble is paused**
> Banking apps can open now. The Just Talk keyboard still works.
> Hold both volume keys to resume.

When a listed app is opened with the bubble on:

> **Pause Just Talk for [app]?**
> [app] may refuse to open while the bubble is on.
> [Pause and open [app]] [Keep bubble on]

After the user reports a block:

> **[app] would not open**
> This is [app]'s security check, not a fault on your phone, and nothing was shared. Pause Just Talk and reopen [app]. If it still refuses, tell us the exact message and we will add it to the compatibility list.

Never use: "works with all your apps", "bank-safe", "banks can't see Just Talk".

---

## Unresolved

1. **No device testing was possible.** Every per-bank row is a third-party report, and many do not say how the blocked app was installed, so the split between "blocks any service" and "blocks sideloaded services" is uncertain for BankID, ENBD X, InstaPay, mBank and others. The decisive experiment is a matrix of (Play-installed vs sideloaded) × (service on, service off, off after reboot) × (keyboard enabled, selected) against the top banking and payment apps in each launch market.
2. **Is a minimal-capability service treated differently?** A service with `flagInputMethodEditor` and no `canRetrieveWindowContent` still gets the text-insertion API, since that depends only on the flag ([AbstractAccessibilityServiceConnection.java][aosp-aasc]) **[primary]**. Whether any bank or Play Integrity treats such a service differently is untested, and it would cost the bubble its field detection.
3. **FNB's mechanism.** Why a Play-installed app is reported as "Malicious software" and must be uninstalled is unknown; no FNB or vendor statement was found.
4. **Which Play Integrity category a dictation service lands in**, and whether a selected or enabled third-party keyboard affects the verdict at all. Google's page was seen only as search extracts.
5. **NPCI's framework text.** Whether it mandates blocking any accessibility service or only "misuse", and whether it exempts store-installed apps, was seen only through vendor summaries. Other UPI apps are reported not to block today but could follow Google Pay.
6. **Google's "enhanced accessibility review".** How an app obtains it, and whether voice input qualifies, ties into the open `isAccessibilityTool` question in report 08. The 29 October 2026 policy clarification is still unread.
7. **Wispr's "Android can restrict accessibility in banking apps".** Not found in AOSP; possibly an OEM payment-protection feature.
8. **OEM behaviour of the accessibility shortcut** on One UI, HyperOS, ColorOS and others, including whether the volume-key toggle is offered for third-party services and whether a direct link to the service's shortcut page works.
9. **HSBC's current rule.** Selected-only (through mid-2026) or any enabled third-party keyboard (two October 2026 reports); and whether a voice-only keyboard is treated like a typing keyboard.
10. **Typeless, Aqua and Willow.** No public statement on this was found; their Play reviews were not examined.
11. **Country coverage is uneven.** GitHub reports skew to India, the Nordics, the UK and German-speaking Europe. Nothing was found for the United States beyond one HSBC US listing note, which may mean US banks rarely block or simply that nobody filed an issue.
12. **The review dataset ends on 2026-10-11** and carries no country for Android reviews, so it under-represents India after Google Pay's change.

---

## Sources

**AOSP and LineageOS (read directly)**

- [AccessibilityManagerService.java, aosp-mirror `main`][aosp-ams] — also read on `android13-release`, `android14-release`, `android15-release`, `android16-release`
- [AccessibilityManagerService.java, LineageOS `lineage-24.0`][los24-ams]
- [AccessibilitySecurityPolicy.java][aosp-secpol] · [AccessibilityServiceInfo.java][aosp-asi] · [AccessibilityServiceConnection.java][aosp-asc] · [AbstractAccessibilityServiceConnection.java][aosp-aasc] · [AccessibilityShortcutController.java][aosp-asc-ctl]
- [Settings.java][aosp-settings] · [WindowState.java][aosp-ws] · [WindowManager.java][aosp-wm] · [AppOpsService.java][aosp-appops] · [InputMethodManagerService.java][aosp-imms]

**Review data (read directly)**

- [public review dataset][wr-repo] · [`analysis/insights.json`][wr-insights]

**GitHub issues, PRs and docs (read in condensed form)**

- Dictation apps: [openWispr PR #130][openwispr-130] · [voz-local #19][voz-19] · [voicey #1][voicey-1] · [vocaphone #525][voca-525] · [SwiftSlate #124][swiftslate-124] · [ramblr #254][ramblr-254] · [ramblr #99][ramblr-99] · [ThumbFree #11][thumbfree-11]
- Other accessibility apps: [Kvaesitso #1567][kv-1567] · [Kvaesitso PR #1784][kv-1784] · [nectarlink #147][nl-147] · [curbox #284][curbox-284] · [curbox #171][curbox-171] · [titantools #16][tt-16] · [stillquest #37][sq-37] · [ig-group-guard #8][igg-8] · [ig-group-guard README][igg-readme] · [AODLed #22][aod-22] · [Mindful #343][mindful-343] · [SD Maid SE #2074][sdm-2074] · [AmbientMusicMod #254][amm-254] · [rethink-app #2861][rethink-2861] · [StayClean #3][stayclean-3] · [SandFly #387][sandfly-387] · [Lawnchair #5520][lc-5520]
- Keyboards: [hackerskeyboard #997][hk-997] · [FUTO keyboard #773][futo-773] · [HeliBoard #2422][heli-2422] · [essentials #1228][ess-1228]
- Bank compatibility reports: [PrivSec #128 first direct][privsec-128] · [#1144 InstaPay][privsec-1144] · [#452 Nordea Norway][privsec-452] · [#118 Nordea Denmark][privsec-118]
- Google Pay India: independent developer write-ups were read; they are not linked because they accompany workaround tools
- RASP: [Free-RASP-Community README][talsec-community] · [freeMalwareDetection README][talsec-fmd] · [Free-RASP-Flutter changelog][talsec-changelog]

**Seen as search extracts only**

- Wispr: [banking app detection][wispr-bank] · [accessibility permission][wispr-a11y]
- Google: [Play Integrity verdicts][pi-verdicts] · [Google Pay Help: payments blocked for safety][gpay-help] · [Google Pay security alerts][gpay-alerts] · [Play Developer Community thread][gpay-thread] · [Android Authority on app access risk][aa-pi]
- Banks and regulators: [DBS][dbs] · [DBS IDEAL][dbs-ideal] · [OCBC][ocbc] · [UOB][uob] · [Wise][wise] · [RHB notice][rhb] · [Blognone on the Bank of Thailand][bot-th] · [NPCI slides][npci-slides] · [Zimperium on the NPCI framework][npci-zimp]
- HSBC: [Hacker News][hn-hsbc] · [Tech News Day][tnd-hsbc] · [The Register forum][reg-hsbc]
- Vendors and listings: [Talsec behavioural heuristics][talsec-heur] · [Aqua Voice][aqua-play] · [Willow Voice][willow-play] · [Dictate Keyboard][dictate-play]

[aosp-ams]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java
[los24-ams]: https://github.com/LineageOS/android_frameworks_base/blob/lineage-24.0/services/accessibility/java/com/android/server/accessibility/AccessibilityManagerService.java
[aosp-secpol]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/accessibility/java/com/android/server/accessibility/AccessibilitySecurityPolicy.java
[aosp-asi]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/accessibilityservice/AccessibilityServiceInfo.java
[aosp-asc]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/accessibility/java/com/android/server/accessibility/AccessibilityServiceConnection.java
[aosp-aasc]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/accessibility/java/com/android/server/accessibility/AbstractAccessibilityServiceConnection.java
[aosp-asc-ctl]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/com/android/internal/accessibility/AccessibilityShortcutController.java
[aosp-settings]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/provider/Settings.java
[aosp-ws]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/wm/WindowState.java
[aosp-wm]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/view/WindowManager.java
[aosp-appops]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/appop/AppOpsService.java
[aosp-imms]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/inputmethod/InputMethodManagerService.java
[wr-repo]: https://github.com/abhinavgupta0809/wispr-reviews
[wr-insights]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/analysis/insights.json
[openwispr-130]: https://github.com/RohitAg13/openWispr/pull/130
[voz-19]: https://github.com/lander16/voz-local/issues/19
[voicey-1]: https://github.com/PrashikshitSaini/voicey/issues/1
[voca-525]: https://github.com/VocaHQ/vocaphone/issues/525
[swiftslate-124]: https://github.com/Musheer360/SwiftSlate/issues/124
[ramblr-254]: https://github.com/trevornk/ramblr/issues/254
[ramblr-99]: https://github.com/trevornk/ramblr/issues/99
[thumbfree-11]: https://github.com/kabrapratik28/ThumbFree/issues/11
[kv-1567]: https://github.com/MM2-0/Kvaesitso/issues/1567
[kv-1784]: https://github.com/MM2-0/Kvaesitso/pull/1784
[nl-147]: https://github.com/thtbee/nectarlink/issues/147
[curbox-284]: https://github.com/curbox-app/curbox-android/issues/284
[curbox-171]: https://github.com/curbox-app/curbox-android/issues/171
[tt-16]: https://github.com/jasonlok000/titantools/issues/16
[sq-37]: https://github.com/Daanish2003/stillquest/issues/37
[igg-8]: https://github.com/prabhath112/ig-group-guard/issues/8
[igg-readme]: https://github.com/prabhath112/ig-group-guard
[aod-22]: https://github.com/7Ds7/AODLed/issues/22
[mindful-343]: https://github.com/akaMrNagar/Mindful/issues/343
[sdm-2074]: https://github.com/d4rken-org/sdmaid-se/discussions/2074
[amm-254]: https://github.com/KieronQuinn/AmbientMusicMod/issues/254
[rethink-2861]: https://github.com/celzero/rethink-app/issues/2861
[stayclean-3]: https://github.com/abhilashongit/StayClean/issues/3
[sandfly-387]: https://github.com/aaron-gh/SandFly/issues/387
[lc-5520]: https://github.com/LawnchairLauncher/lawnchair/issues/5520
[hk-997]: https://github.com/klausw/hackerskeyboard/issues/997
[futo-773]: https://github.com/futo-org/android-keyboard/issues/773
[heli-2422]: https://github.com/HeliBorg/HeliBoard/discussions/2422
[ess-1228]: https://github.com/sameerasw/essentials/issues/1228
[privsec-128]: https://github.com/PrivSec-dev/banking-apps-compat-report/issues/128
[privsec-1144]: https://github.com/PrivSec-dev/banking-apps-compat-report/issues/1144
[privsec-452]: https://github.com/PrivSec-dev/banking-apps-compat-report/issues/452
[privsec-118]: https://github.com/PrivSec-dev/banking-apps-compat-report/issues/118
[talsec-community]: https://github.com/talsec/Free-RASP-Community
[talsec-fmd]: https://github.com/talsec/freeMalwareDetection
[talsec-changelog]: https://github.com/talsec/Free-RASP-Flutter/blob/master/CHANGELOG.md
[talsec-heur]: https://docs.talsec.app/freerasp/freemalwaredetection/detection-layers/behavioral-heuristics
[wispr-bank]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[wispr-a11y]: https://docs.wisprflow.ai/articles/7669452251-accessibility-permission-on-android
[pi-verdicts]: https://developer.android.com/google/play/integrity/verdicts
[aa-pi]: https://www.androidauthority.com/play-integrity-app-access-risk-3480649/
[gpay-help]: https://support.google.com/pay/india/answer/17165523?hl=en
[gpay-alerts]: https://support.google.com/pay/india/answer/16886058?hl=en
[gpay-thread]: https://support.google.com/googleplay/android-developer/thread/480849956/google-pay-india-blocks-payments-when-our-app-s-accessibility-is-on?hl=en
[dbs]: https://dbs.com.sg/personal/support/general-digibank-security-malware-jailbroken-device.html
[dbs-ideal]: https://www.dbs.com.sg/sme/support/general-ideal-security-malware-jailbroken-device
[ocbc]: https://www.ocbc.com/personal-banking/help-and-support/digital-banking/online-banking-security
[uob]: https://www.uob.com.my/personal/digital-banking/pib/security/how-you-can-protect-yourself/malware-scams/index.page
[wise]: https://wise.com/help/articles/2VY1UipwbdHKjqRdXzq2t6/the-wise-app-does-not-work-due-to-an-accessibility-setting-what-can-i-do
[rhb]: https://www.rhbgroup.com/-/media/Files/others/highlights/announcements/H20261026-1.pdf
[bot-th]: https://www.blognone.com/node/132716
[npci-slides]: https://www.pcisecuritystandards.org/wp-content/uploads/2026/11/APCM_WED_08_KULKARNI_FINAL.pdf
[npci-zimp]: https://zimperium.com/blog/india-just-raised-the-bar-on-mobile-app-security
[hn-hsbc]: https://news.ycombinator.com/item?id=46431453
[tnd-hsbc]: https://technewsday.com/hsbc-blocks-customers-using-sideloaded-bitwarden-from-mobile-banking-app/
[reg-hsbc]: https://forums.theregister.com/forum/all/2026/09/24/20267/
[aqua-play]: https://play.google.com/store/apps/details?id=com.aquavoice.android
[willow-play]: https://play.google.com/store/apps/details?id=com.willowvoice.android
[dictate-play]: https://play.google.com/store/apps/details?id=net.devemperor.dictate
