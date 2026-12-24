# 00 — Complaint ledger: the problems Just Talk must demonstrably solve

**Scope:** what people report as wrong with Wispr Flow, ranked, with Android weighted up. **State as of:** 2026-12-24. **Built from:** addendum 12 (the base), reports 03 and 04, addenda 11, 13 and 14. Where they disagree the addenda win. No new web research was done.

This is a design input, not a review of Wispr Flow, and Just Talk is an independent design. Most people who rate that app like it (see "Counter-evidence"). The ledger lists what users report going wrong because those are the problems Just Talk sets out to solve. A review is one person's report; no entry is a finding of fault against any company.

## How to read this

**What was and was not seen.** Nothing was tested on a device. Only GitHub-hosted pages were read directly: the public review dataset, open-source issue threads, Android source, and the unofficial Wispr Flow Field Guide. Wispr's own pages, the Play listing, the press, X, Trustpilot and G2 were seen as search-engine extracts. Reddit and YouTube could not be reached.

**Evidence tags**

| Tag | Meaning |
|---|---|
| `review` | A user's own words, read directly in the dataset. A report, not a verified fault. |
| `vendor` | Wispr's own page or post, seen as a search extract. The strongest evidence here for what the product does. |
| `guide` | The unofficial Field Guide, read directly; content frozen 2026-06-18. |
| `third party` | Press, another developer, a mirror or tracker. Says who. |
| `inference` | Our reasoning. |

**Reviews** are cited as (`id`, date, stars, 👍 helpful votes). The id is the first eight characters after `play_` in the [dataset file][csv]. *Translated* means the dataset's machine translation.

**Counts** all come from that dataset: 7,007 store reviews, of which **4,119 are Android** (2026-02-19 to 2026-10-11, US Play endpoint). It effectively stops at version 2.6 (one later review); the current version is 2.9.1, so nothing here measures the last ten weeks.

| Count type | How it was made | Trust |
|---|---|---|
| **label** | Android reviews that a language model marked "Specific Complaint" in that category | 94% right on the label and 90% on the category in a 120-row check. "Reliability & Bugs" scored only 50% on category. |
| **hand** | Every review in the group read and coded in one pass by one coder | About ±10% |
| **pattern** | Text search, spot-checked | Shown with ≈ |

One review can carry several complaints. **Do not add counts across rows.**

**Ranking rule.** Android complaint count, then severity (does it stop use, or make people leave?), then mean stars and helpful votes. A failure before the first dictation outranks an equal one after it. The order is a judgement built on counts. It follows addendum 12 with four changes: banks move above bubble placement (fewer reports, but people uninstall); offline, outages and slowness are one entry and move up; advertising, billing and support are one entry; the five-minute limit and lost long dictations sit inside C-01.

**Severity:** *Blocker* (cannot start, or must uninstall) · *Major* (loses work or trust) · *Moderate* (daily friction) · *Minor*.

**Fix status** is Wispr's, in December 2026: *Open by design* · *Open* · *Partly fixed* · *Improved, not verified*.

**Requirements** (C-xx.Rn) say what the ideal product does, worded so a tester can pass or fail them. Where a number is a target that a spike must confirm, it says *target*.

### Counter-evidence that applies to the whole list

- Google Play shows about 4.6–4.7★ from roughly 23,000 ratings and over a million installs in December 2026 (`vendor` listing, extract, [Play][play]). Google Play's US Best of 2026 list names it "Best Innovative App" (`third party`, extracts).
- In the dataset, 66% of Android reviews give 4–5★ and the mean is 3.77★ (iPhone: 4.42★). 1,355 Android reviews contain specific praise; 1,649 contain a specific complaint.
- Several problems fell sharply after launch. Per 100 reviews, before and after 21 September: reliability 13.9 → 6.1, setup 4.3 → 1.5, sign-in 3.2 → 1.0. Part of that is a change in who was reviewing: a wave of price complaints arrived in the same weeks.
- Written reviews over-represent the very pleased and the very annoyed.

---

## The ledger

### C-01 · The words are lost, or do not land

You speak, it finishes, and the text is not in the field. Either nothing comes back, or it went to the clipboard, or a long dictation is gone. Less often it lands twice, or the field's own hint ("Message") is typed in front.

**Who:** everyone; chat apps most (WhatsApp is named in 22 reviews, 8 saying only the first message works).
**Count:** 512 complaints (label), 2.39★, 👍1,224. Inside them, by hand: 77 "nothing came back", 70 "not pasted or went to the clipboard" (134 people in all), ≈21 lost a long dictation, 106 "it used to work", ≈9 name the five-minute limit, 4 the "Message" bug, 2 duplicates.
**Severity:** Major. When it happens, work is lost, and the user cannot predict it.

- "minutes of dictation can simply vanish because nothing is cached locally." (`b4e8509a`, 2026-02-27, 1★, 👍107), the most-upvoted Android review. `review`
- "Clicking checkmark only works on first message. All others take in the recording but don't paste the transcription." (`fea6b42e`, 2026-02-27, 1★, 👍40) `review`
- "90% of my messages copy to the clipboard and then I have to paste them to the message box" (`d8e8719b`, 2026-09-22, 1★, 👍11) `review`
- Wispr, in a post by its CEO: "a 0.1% failure rate meant thousands of people hitting issues daily." The same post says satisfaction recovered after new features were paused. ([X, 2026-04-03][ceo]) `vendor`

*Against:* "I have never 'lost' a dictation even when it fails" (`faeb0ba0`, 2026-09-07, 5★, 👍9) `review`

**Root cause.** Android's insert call returns nothing, so an app can drop text with no error ([addendum 14][a14], from Android source). An app that replaces its text box after a message is sent, so that later text goes into the discarded one, fits the "first message only" pattern (`inference`, from addendum 14 §1). Some apps report their hint text as if it were content ([PR #127][pr127], another project) `third party`. Audio is transcribed remotely, so a dropped upload leaves nothing unless the recording was saved.
**Fix status: Partly fixed.** Clipboard fallback, a copy button, History and Retry exist; the [2.3.0 notes][d230] (2026-09-01) say dictated text now lands more reliably. Still documented: "In apps where direct insertion cannot be verified, Flow falls back to the clipboard and shows a notification" ([guide][fg06]); "Some apps report a paste failure even though the text landed, and pasting again duplicates it" (`vendor`); and "The 5-minute limit cannot be changed or disabled, and there is no remaining-time display." ([vendor][dlimit])

**The ideal product**
- C-01.R1 Writes audio and state to the phone as they are captured. Kill the app, force-stop it or cut the network at any moment: at most the last second is missing, and the dictation is in History afterwards.
- C-01.R2 Ends every dictation in exactly one visible outcome: landed, unconfirmed, or kept. Never silence.
- C-01.R3 Says "landed" only when the target app itself shows the change. False "landed" results across the 50 most-used apps: zero.
- C-01.R4 Never writes twice. At most one unconfirmed write per dictation; another method is tried only after proof that the first did not arrive.
- C-01.R5 Lands the 2nd, 10th and 50th dictation in one open chat exactly as it lands the first (WhatsApp, Telegram, Messenger, Signal, Google Messages, Instagram).
- C-01.R6 If text does not land, keeps it on screen with Insert, Copy and Retry until dismissed. Retry uses the saved audio.
- C-01.R7 Never treats a hint as text, and never replaces an existing draft.
- C-01.R8 Has no fixed session length. A 20-minute dictation completes and is inserted whole.
- C-01.R9 Uses the clipboard only after a proven failure, says so, and lets the user forbid it.
- C-01.R10 Warns before you speak in an app where text is known not to land.
- C-01.R11 Writes to the box where the dictation began; if focus has moved, it asks.

### C-02 · Setup cannot be finished

Permission screens that do not notice the permission was given, a practice step that freezes, no Back or Skip.

**Who:** new users. OnePlus, Samsung, Xiaomi, Pixel, vivo and Honor are all named.
**Count:** 154 complaints (label, all re-read by hand), 1.70★, 122 at 1–2★, 👍276. By step: "display over other apps" 26 (1.31★), practice step 23, permissions switching off again 22 (see C-05), too long or confusing 33, stuck at an unnamed step 15, too many permissions 10. Eight ask to skip the tutorial. About seven took Android's app list to be a chooser for where Flow should appear.
**Severity:** Blocker. With C-03 and C-06, 406 reviewers (about one Android review in ten, mean 1.66★) complain about something that comes before the first dictation.

- "I'm stuck on the OPEN SETTING screen. there is no back or forward" (`87055134`, 2026-05-14, 1★, 👍18) `review`
- "On Android can't get past the screen to enable drawing over other apps, even though that is enabled for apps." (`212a8fd5`, 2026-02-24, 1★, 👍11) `review`
- "Accessibility setup is required to finish onboarding and has no Skip option." ([vendor][dsetup]) `vendor`

**Root cause.** Three system permissions are mandatory and each is granted on a different Android screen; the overlay one is needed because "the Flow Bubble cannot run without it" (`vendor`). The step also fails if the user turns on the accessibility *shortcut* instead of the service (documented; named in 2–3 reviews).
**Fix status: Improved, not verified.** Complaints fell from 4.3 to 1.5 per 100. The mandatory steps remain; battery and notification steps can be skipped.

**The ideal product**
- C-02.R1 Gives a first dictation inside the app in under 60 seconds from first opening it, with only the microphone permission.
- C-02.R2 Never asks for "display over other apps".
- C-02.R3 Has Back, Skip and "finish later" on every setup step. No step can trap the user, including after a refusal.
- C-02.R4 Reads each permission's real state on return and advances by itself within 2 seconds. If the permission is missing, it says what it found and reopens the right screen.
- C-02.R5 Recognises when the shortcut was switched on instead of the service, and says which switch to use.
- C-02.R6 Makes the practice step optional. If practice fails, it names the cause: microphone, speech engine or insertion.
- C-02.R7 Explains Android's list before opening it. *Target:* four in five first-time users finish the accessibility step unaided on Samsung, Pixel, Xiaomi and OnePlus.
- C-02.R8 Still works for someone who refuses the accessibility permission (C-06.R1).

### C-03 · Sign-in fails, and an account is compulsory

Google sign-in loops back to the start, codes do not arrive, "Open Wispr Flow" does nothing. Some object to needing an account at all.

**Who:** new users; people whose session ended.
**Count:** 116 complaints (label, hand-read), **1.41★, the lowest of any large category**, 100 at 1–2★, 👍332. Google sign-in 40, browser loop 24, email or code 23, server error 16, account-linking dead end 8, forced account 5–7. 59 were in February–March; 6 came in the first 11 days of October.
**Severity:** Blocker.

- "When I try to login using Google, it just returns me to the download page." (`57c03e5d`, 2026-02-25, 1★, 👍53) `review`
- "try with google says use gmail; try with gmail says use googleauthentication, neither works" (`d2f82970`, 2026-04-24, 1★, 👍6) `review`
- "why do i have to sign in to try it out?" (`6566841e`, 2026-02-24, 1★, 👍1) `review`
- "Returning to the app is not automatic" ([vendor][dlogin]) `vendor`

**Root cause.** Sign-in leaves the app for a browser and must find its way back; a cloud service needs an account to meter use (`inference`). Status mirrors list sign-in incidents on 27 March, 14–15 April and 9–10 June 2026 (`third party`).
**Fix status: Partly fixed.** Sign-in fixes shipped in August and September 2026. The account is still mandatory.

**The ideal product**
- C-03.R1 Needs no account to install, set up, dictate, or use anything that is free.
- C-03.R2 Opens no browser during first run.
- C-03.R3 Restores purchases through the store account. A failed restore never blocks dictation.
- C-03.R4 Keeps dictating on the phone when every server we run is unreachable.
- C-03.R5 If an optional sign-in is ever added, its expiry, failure or sign-out never deletes local data and never blocks dictation.

### C-04 · Wrong, missing or invented words, and quality that drifts

Misheard words, first words clipped, text nobody said, a dictionary that is ignored, and a sense that it was better before.

**Who:** everyone; more often non-English speakers (C-08), Bluetooth users and long-term users.
**Count:** 296 accuracy complaints (label), 2.89★, 123 at 1–2★, 👍535. Hand-read inside that: first words dropped ≈14, words added or invented 24 (2.29★). "It got worse" is claimed in 251 Android reviews across all categories, 91 of them in September.
**Severity:** Major. It is also the top reason for praise (L-01), so the complaint is about consistency.

- "it's becoming a problem to see my entire transcription rewritten with random words and interpretations" (`d7ddea4c`, 2026-07-27, 1★, 👍16) `review`
- "Now it seems like it doesn't pick up the first 2-3 words I say 95% of the time." (`5b5ec646`, 2026-07-21, 2★, 👍13) `review`
- "Voice recognition and punctuation have gotten worse every single month it's been available on this platform." (`2e143793`, 2026-05-04, 1★, 👍2) `review`
- Wispr's [changelog, 2026-07-09][whatsnew], on a clean-up setting: "the biggest driver of recent accuracy issues". "Missing first words in transcriptions" is a [listed known issue][dfw]. `vendor`

**Root cause.** Models and clean-up settings change on a server, so users cannot see or undo a change. Clipped openings are put down to Bluetooth microphones waking up (`vendor`). Invented words are typical of language-model clean-up and of speech models fed silence (`inference`).
**Fix status: Partly fixed.** A new speech model (November 2026) is claimed to cut word errors from 3.2% to 2.7% ([9to5Mac][canto], vendor figures, not independently tested). Android has no start-delay setting.

**The ideal product**
- C-04.R1 Is measured on a fixed clip set (quiet, noisy, whispered, names, numbers, two languages) against Wispr Flow and Gboard. Results are published for every release.
- C-04.R2 Starts capturing at the press: first audio within 150 ms at p95 on the phone microphone, and the "listening" cue never precedes real capture.
- C-04.R3 Keeps the last word: nothing spoken before release is cut off.
- C-04.R4 Inserts nothing when given silence, music or background noise.
- C-04.R5 Pins and lists engine and model versions. Quality never changes without a changelog entry, and the user can go back.
- C-04.R6 Applies a new dictionary word in the very next dictation, on the phone, with no sync needed.
- C-04.R7 Marks doubtful words and lets the user fix one in two taps, with "always write it this way".
- C-04.R8 Re-runs saved audio with another engine or clean-up level, without speaking again.

### C-05 · The bubble vanishes or the service dies

The button disappears and no in-app control brings it back; Android's accessibility switch has turned itself off.

**Who:** owners of Samsung, Xiaomi, OnePlus, vivo and Honor phones name it. Too few reviews name a phone to rank makers.
**Count:** 96 of 264 bubble reviews (hand), 2.59★, plus 22 under setup where permissions switch off. 34 mention reinstalling and 27 restarting the phone.
**Severity:** Major. The whole product disappears.

- "The popup bubble has completely disappeared and no way to get it back in the app or setting." (`94792460`, 2026-04-04, 4★, 👍4) `review`
- "The floating icon disappears whenever Wispr Flow gets an update on the Play Store" (`2384d7d7`, 2026-04-08, 2★, 👍10) `review`
- "after 7 days every week I manually have to give it Accessibility permission why?" (`d97dc726`, 2026-05-08, 1★, 👍1) `review`
- "Flow can't restore accessibility on its own once it has been turned off" ([vendor][drev]) `vendor`

**Root cause.** A force-stop removes an app's accessibility service from the enabled list, and no app can switch itself back on (Android source, addendum 11). Phone makers' battery managers cause such stops. This is not special to Wispr: another developer's dictation app counted 21 of 99 installs losing the switch at least once ([EnviousWispr #622][env622]) `third party`.
**Fix status: Partly fixed.** Warnings, a re-verify flow and automatic recovery arrived between about May and August 2026. Pattern-matched complaints fell from 2.4 to 0.3 per 100. The platform limit remains for every app, including Just Talk.

**The ideal product**
- C-05.R1 Survives a reboot and an app update on every reference phone, and being swiped from Recents wherever the phone maker does not treat that as a force-stop. Where it does, C-05.R3 applies.
- C-05.R2 After seven days unused on each reference phone, is either still there or has told the user it is not.
- C-05.R3 Announces a switch-off at once if any part of it is still running, otherwise at the next contact with the app, tile or keyboard.
- C-05.R4 States the cause when Android recorded one, says so when it did not, and opens the right screen in one tap. Never advises reinstalling.
- C-05.R5 Offers this phone's prevention steps after the first success, and shows which are done.
- C-05.R6 Always has a way to dictate that does not need the service.

### C-06 · People do not trust the access it asks for, or what happens to their words

Accessibility access asks for more trust than some people will give a dictation app. Audio is processed in the cloud, use of data to improve the models is on by default for Free and Pro, and transcripts stay in the app. These are worries about the permission and the defaults; no misuse of data was found.

**Who:** privacy-minded users, regulated workers; many never start.
**Count:** 147 complaints (label), 1.86★, 108 at 1–2★, 👍305. By pattern: ≈37 name accessibility or screen reading, ≈33 cloud audio, training or retention. 29 refused or uninstalled before use; 20 express strong distrust of the permission. Separately, ≈15 of the 32 history complaints ask to clear transcripts or not keep them (hand).
**Severity:** Blocker for this group.

- "I don't give an AI startup full read access to everything displayed on my phone." (`7d653504`, 2026-03-12, 1★, 👍28, translated) `review`
- "I'd be happy to try again once Accessibility is not a hard requirement." (`ce3cf451`, 2026-03-26, 3★, 👍3) `review`
- "Currently I have to log out/in to clear all history." (`d118e9a8`, 2026-06-30, 5★, 👍2) `review`
- Wispr says the service "asks only to read the content of the window you are typing in", does not monitor key presses ([vendor][dplay]), and collects no personal data from other apps while dictation is inactive (Play listing). "Improve the model for everyone" is on by default for Free and Pro ([security overview][dsec]). `vendor`

**Root cause.** Typing into other apps on Android needs either a keyboard or an accessibility service, and Wispr chose the second. Processing is remote.
**Fix status: Partly fixed.** December help pages describe local storage choices (keep, 24 hours, never). They also say "On Android, there is no dictation cloud storage switch" and describe no single button that clears everything. Wispr reports a SOC 2 Type II report (August 2026) and ISO 27001 certification. Accessibility access remains mandatory.

**The ideal product**
- C-06.R1 Dictates usefully with no accessibility access: a voice keyboard, and dictation inside the app.
- C-06.R2 Before asking, says on one screen what is read, what is never read, when, and where it goes. It matches a published table word for word.
- C-06.R3 Takes no screenshots and reads nothing outside the text box in use. Password fields are never read.
- C-06.R4 In the default set-up, a network capture shows no audio, text or identifiers leaving the phone.
- C-06.R5 Never trains on user data, so there is no such setting; analytics are off unless switched on.
- C-06.R6 Shows for each dictation what was read, which engine ran and where data went.
- C-06.R7 Deletes one item or all history from the History screen in at most three taps, and offers "keep nothing".
- C-06.R8 Pauses all observation with one tap.
- C-06.R9 Offers a lock on History.

### C-07 · A surprise word limit, and a price many find too high

Dictation on Android was launched as free and unlimited; around 21 September 2026 it was capped at 1,000 words a week.

**Who:** free users, students, people outside high-income markets, people who only use a phone.
**Count:** 208 people complain about price or the limit (157 and 101 by label), 2.39★, 119 at 1–2★, 👍290. After the limit, 21% of Android reviews concern it (170 of 792), against 1.9% before. 32 say there was no warning. Of those naming a fair price, about ten say near US$5 a month and five say $7.50–10; 16 want a one-time purchase.
**Severity:** Major; a Blocker once the weekly allowance is gone.

- "there was NO notice, NO warning, NOTHING!" (`b1a4ec30`, 2026-09-25, 2★, 👍1) `review`
- "If the step up for 'Personal' was $5 per month, they would sell literally millions of seats." (`ba6e1bcd`, 2026-09-26, 5★, 👍1) `review`
- "I would have paid for it if I'd known in advance." (`0d3a7b1a`, 2026-09-29, 1★) `review`
- A [pricing tracker][psaas] logged the plan page changing from unlimited to 1,000 words a week in the week of 21 September. `third party`

*In fairness:* the launch offer was described as "for a limited time". Wispr documents the stages: a warning from 800 words, slower dictation from 1,000, blocked at 1,500, reset on Sunday 23:45 UTC, and a dictation in progress is never interrupted ([vendor][dcap]). At least one reviewer says otherwise (`f9bb8a3e`).
**Root cause.** Every dictation has a server cost (`inference`). No announcement of the change was found; that is an absence in our search, not proof.
**Fix status: Open by design.** Pro is $15 a month or $144 a year.

**The ideal product**
- C-07.R1 Has no word limit, slowdown or time limit on dictation done on the phone.
- C-07.R2 Never moves something that shipped free behind payment.
- C-07.R3 Announces any change to a limit or price inside the app before it takes effect.
- C-07.R4 If a hosted service is metered, shows the exact amount left and the reset in local time; at zero it falls back to the phone and does not stop.
- C-07.R5 Shows no upgrade prompt during or just after a dictation.
- C-07.R6 Shows the full amount charged today, and what it covers, before any purchase. Paid features are labelled before they are touched.
- C-07.R7 Sells the paid tier as one purchase with regional pricing.

### C-08 · Wrong language, mixed speech, weak regional languages

It picks the wrong one of the user's languages, translates without being asked, or fails when two are mixed.

**Who:** multilingual users; Hindi and Hinglish speakers above all.
**Count:** 133 complaints (label), 161 with requests; 2.62★, 67 at 1–2★, 👍224. Wrong language 36–51, mixed speech 26, Hindi or Hinglish 31, other Indian languages 34, Latin-letter output ≈9, no quick switch 5. Under-counted: six South Asian and Malay review streams came back empty.
**Severity:** Major for them.

- "If I enable multiple languages in settings, it constantly guesses the wrong one" (`7eacd35e`, 2026-03-10, 1★, 👍6) `review`
- "Maybe it will be good if I can change the language directly in the floating bubble." (`f7eab74d`, 2026-07-03, 4★, 👍7) `review`
- "There is no Auto-detect entry on Android" ([vendor][dlang]) `vendor`

*Against:* 122 Android reviews praise its languages, some for mixed Spanish–English or German–English.
**Root cause.** Detection guesses among the languages selected, once per dictation, and the only place to change that is settings.
**Fix status: Open.** Styles work in English only.

**The ideal product**
- C-08.R1 Shows the active language on the dictation control and changes it in two taps, without leaving the app in use.
- C-08.R2 Detects only among the languages the user chose. The mix-up rate for each pair is measured and published.
- C-08.R3 Re-runs a dictation in another language without speaking again.
- C-08.R4 Never translates unless a translate mode was chosen.
- C-08.R5 Lets the user pick script and variant per language, such as Hindi in Devanagari or Latin letters, and Traditional or Simplified Chinese.
- C-08.R6 Publishes which engine handles each language and each mixed pair, and says so at the moment of choosing.
- C-08.R7 Remembers language per app.
- C-08.R8 Applies clean-up rules only in languages they were built for.

### C-09 · Banking and payment apps refuse to run

With the accessibility service on, some finance apps close, block payments or show a security warning. The warning is the bank's general reaction to an enabled service; nothing found suggests Wispr Flow is harmful.

**Who:** people with strict bank apps. FNB (South Africa) is named most, 7–8 times.
**Count:** 45 reviews (hand; a stricter reading in addendum 11 gives 41), 👍142, mean about 3★. 12 uninstalled or say they had to; 2 reinstall around every banking session. Four more name other blocked apps.
**Severity:** Blocker. The user must choose between dictation and their bank.

- "it's using accessibility access which is blocked by lots of financial apps" (`c18923aa`, 2026-02-23, 1★, 👍28) `review`
- "my FNB banking app blocked payment approvals with a "Malicious software detected" warning." (`fcbfc9e6`, 2026-03-02, 3★, 👍0) `review`
- Banks "decide what to block based on the accessibility service you have enabled, so hiding the bubble changes nothing they see" ([vendor][dbank], updated 2026-12-11) `vendor`

**Root cause.** Any app can read the list of enabled accessibility services, and some banks treat any unfamiliar one as a risk (Android source; addendum 11). This affects every dictation app built this way.
**Fix status: Open.** Wispr hides its bubble in banking apps, which by its own account does not help. Most of the ten people who ask for a per-app list want it for this; it would not help either.

**The ideal product**
- C-09.R1 Switches its service off in at most two taps without opening the app, and offers one way back that needs no trip through Settings.
- C-09.R2 Opens the bank with the service off as a single action.
- C-09.R3 Says plainly that hiding the button or excluding the app does not help.
- C-09.R4 Tells people with a finance app known to be strict *before* they grant access, and offers the keyboard instead.
- C-09.R5 Keeps the keyboard, tile and in-app dictation working while the service is off. Position and settings are unchanged when it returns.
- C-09.R6 Is tested against the main bank and payment apps of each launch market (service on, off, and off after a restart), with published results.
- C-09.R7 Never requires uninstalling.

### C-10 · The bubble is in the way and cannot be limited to chosen apps

It covers send buttons and text, drifts back to the edge, lingers after typing, and is either everywhere or nowhere.

**Who:** one-handed users, people who type and dictate, people who want it in one app.
**Count:** 54 of 264 bubble reviews (hand), 2.69★, 👍205. 10 ask for per-app control, 5 for a fixed position.
**Severity:** Moderate, but constant.

- "either reachable with my thumb or is not blocking something, never both." (`d8f5fde5`, 2026-03-05, 2★, 👍2) `review`
- "The Wispr Flow dictate bubble either appears over every app or nowhere." (`a58f21ef`, 2026-04-13, 2★, 👍0) `review`
- Fast Company: the bubble "occasionally sticks around a little longer than it should" ([article][fc]) `third party`

**Root cause.** One floating button serves every app, and its visibility is worked out from keyboard and focus signals (`inference`).
**Fix status: Partly fixed.** Four sizes, opacity from 20% to 100% and shrinking were added. Snooze is fixed at ten minutes and returns the bubble to its default edge ([vendor][dsnooze]). There is no user-set app list. Shaking to summon it anywhere was removed.

**The ideal product**
- C-10.R1 Goes where it is dragged and stays there, per orientation. One app can be given its own position.
- C-10.R2 By default never covers the caret or the send button in the 20 most-used messaging and mail apps.
- C-10.R3 Lets one app be set to always, only while typing, or never, in two taps from the button.
- C-10.R4 Hides for a time the user picks, or until recalled, with a way back that does not need the button.
- C-10.R5 Leaves within 150 ms of the text box closing (*target*).
- C-10.R6 Offers a continuous range of size and opacity with a 48 dp touch target throughout.
- C-10.R7 Never starts recording from a drag or a brush. A cancelled recording can be recovered.

### C-11 · One trigger, no keyboard

The bubble is the only way to start on Android. People ask for a keyboard, a key, a tile, hands-free start.

**Who:** people who dislike overlays, users of hardware keyboards, people who refused accessibility.
**Count:** 60 ask for a keyboard or a microphone inside theirs (hand: 41 requests, 19 complaints). It is the **top Android feature request**, at 3.44★ among requests, 👍177 for the group. Hands-free 5, hardware keyboard 2–4, tile or widget 2–3.
**Severity:** Moderate; a Blocker for those who refuse the service.

- "I think the best thing for Wispr Flow is to build their own custom Android keyboard." (`2b9f7ebf`, 2026-03-30, 3★, 👍31) `review`
- "Please make the app usable with a connected keyboard." (`9985ebd8`, 2026-07-08, 3★, 👍1) `review`

*Against:* seven reviewers like that their own keyboard stays (L-05); one asks that any keyboard be optional.
**Root cause.** A product choice: Wispr's Android page presents "does not use a keyboard" as a benefit (`vendor`).
**Fix status: Partly fixed.** A setting that shows the bubble without a keyboard open appeared around August 2026. No keyboard, tile or widget.

**The ideal product**
- C-11.R1 Includes an optional voice keyboard that works without accessibility access and hands back to the previous keyboard after inserting.
- C-11.R2 Never requires replacing the user's keyboard.
- C-11.R3 Can also be started from a Quick Settings tile, a notification action and a key on an external keyboard.
- C-11.R4 Works with a hardware keyboard attached and no on-screen keyboard showing.
- C-11.R5 Can start, run and finish a dictation without touch.

### C-12 · Online only: weak signal, outages and slowness stop it

No connection means no dictation. When the service is slow or down, so is the user.

**Who:** commuters, travellers, people on poor networks or a VPN.
**Count:** ≈20 name offline or weak signal (hand), about 3★; 6 request offline. 40 complain of speed (label), 2.83★. In the week of 3 August, when an Android incident ran, 21 of 68 reviews were reliability complaints.
**Severity:** Major. It also causes part of C-01.

- "if the internet connection's slow or spotty at all, you just lose everything you said and you have to do it again." (`fd762b36`, 2026-06-08, 3★, 👍13) `review`
- "second day in a row where it fails to transcribe because of server issues after a long capture" (`38fdcf18`, 2026-08-03, 1★, 👍1) `review`
- "Dictation failures on Android" ran from 2 to 5 August 2026, 2 days 17 hours, Android only ([status mirror][inc]) `third party`
- "offline transcription is unavailable" ([vendor][dsys]) `vendor`

*Scale:* fewer reviewers ask for offline than reports 03 and 04 assumed. What they want most is not to lose words.
**Root cause.** All recognition is remote. A required update can also block dictation (`vendor`).
**Fix status: Open by design.**

**The ideal product**
- C-12.R1 Dictates from start to finish in aeroplane mode, in the default set-up.
- C-12.R2 If a remote engine is refused, unreachable or late, finishes on the phone within a limit the user can set, and says so.
- C-12.R3 Shows text soon after release: *target* under 0.6 s at p50 for a ten-second utterance, offline, on a mid-range phone.
- C-12.R4 Names who failed: the phone, the target app, the provider, or us.
- C-12.R5 Never forces an update before the user can dictate on the phone.
- C-12.R6 Behaves the same with a VPN on.

### C-13 · Android gets less, and little can be adjusted

Features people have on desktop are missing or weaker on the phone, and many behaviours have no setting.

**Who:** paying desktop users, power users.
**Count:** 81 parity complaints (label), 2.83★, 👍269; most say "desktop works, Android does not". Named: dictionary 26, styles 20, history or audio 15, snippets 9, Notetaker 8. Requests: control over clean-up 20, dark mode 9. ≈12 want to see words while they speak (pattern, hand-read).
**Severity:** Moderate.

- "Reliable and useful on Android, too, though the advanced features are missing." (`10d452a2`, 2026-04-24, 5★, 👍0) `review`
- "The words you add to the dictionary are never used either." (`6d8d18ad`, 2026-07-05, 2★, 👍0) `review`
- "During dictation, the text doesn't appear until I stop speaking." (`3d651c24`, 2026-03-28, 2★, 👍1) `review`

**Root cause.** Android came last, in February 2026, and shares a service built for desktop (`inference`).
**Fix status: Partly fixed.** Dictionary, snippets and styles now exist on Android. Absent in December 2026 (addendum 13): voice editing, transforms, scratchpad, Notetaker, themes, tile and widget, microphone choice, sound and haptic switches, bulk dictionary import.

**The ideal product**
- C-13.R1 By public launch, covers every job people use Wispr Flow for on Android, in Just Talk's own design, checked row by row against the [feature inventory](00-wispr-flow-feature-inventory.md). Anything left out is listed with a reason.
- C-13.R2 Creates and edits everything (words, snippets, modes, rules) on the phone; no computer needed.
- C-13.R3 Imports and exports words and snippets as files, with replacement rules.
- C-13.R4 Can show words as they are spoken, on or off.
- C-13.R5 Plays, retries, edits, shares and exports any item in History.
- C-13.R6 Edits selected text by voice and shows the change before applying it.
- C-13.R7 Has a setting for sound, vibration, theme, clean-up level and other people's audio, each separately.
- C-13.R8 Takes a note without needing another app's text box.

### C-14 · Battery, heat and a slower phone

**Who:** a small group on many phones.
**Count:** 44 complaints (label, hand-read), 2.73★, 25 at 1–2★, 👍99: ≈26 battery, 5 heat, ≈16 a slower keyboard or launcher. Nine uninstalled. **No published measurement was found.**
**Severity:** Moderate; it ends use when it happens.

- "When using it typing anywhere using keyboard becomes very slow. Uninstalling Wispr Flow resolved the issue." (`b17f4adb`, 2026-02-26, 2★, 👍35) `review`
- "this App is a battery hog!" (`72968602`, 2026-07-19, 3★, 👍1) `review`

**Root cause.** Unknown for Wispr Flow. Another dictation app, Dictate, measured typing lag from listening to every screen-content change and stopped doing so ([its configuration][dictate]; addendum 14) `third party`. Whether Wispr's service does this is not known.
**Fix status: Improved, not verified.** Complaints fell from 1.2 to 0.4 per 100; one reviewer says support fixed overheating.

**The ideal product**
- C-14.R1 Adds no measurable typing delay with the service on, compared with off, on three reference phones.
- C-14.R2 Never subscribes to all screen-content changes.
- C-14.R3 Keeps the microphone closed and the processor idle between dictations.
- C-14.R4 Stays under a published idle-battery limit; exceeding it blocks a release.
- C-14.R5 Shows the user what it used today.

### C-15 · Notifications that never go away

**Who:** people who keep a clean status bar.
**Count:** ≈34 reviews (hand), about 3★: Android's "displaying over other apps" notice 17, the app's own notices 16, the accessibility notice 3. Five uninstalled over it.
**Severity:** Moderate.

- "the constant Android "displaying over other apps" notification is a dealbreaker." (`794975bf`, 2026-05-21, 2★, 👍1) `review`
- "two persistent notifications when I'm not even using the app is obnoxious." (`dfeb1a0d`, 2026-08-08, 1★, 👍1) `review`

**Root cause.** Android posts that notice for apps using the overlay permission. A window owned by an accessibility service does not need that permission or trigger the notice (Android source, addendum 12).
**Fix status: Open.**

**The ideal product**
- C-15.R1 Causes no "displaying over other apps" notice, ever.
- C-15.R2 Shows no notification while it is idle and working normally.
- C-15.R3 Shows one silent notification while the microphone is open, and removes it when it closes.
- C-15.R4 Explains Google Play's periodic accessibility reminder before the first one arrives. No app can turn that reminder off.
- C-15.R5 Never asks for a rating by notification.

### C-16 · It rewrites what was said, and Android has no off switch

**Who:** writers, professionals quoting others, people with a distinct voice.
**Count:** 19 over-editing complaints (pattern, 3.37★) of 73 about editing (3.48★). Small beside 265 Android reviews that praise editing.
**Severity:** Major when meaning changes; otherwise Minor.

- "It now rephrases the text so aggressively that often the meaning is completely different" (`992689aa`, 2026-09-09, 4★, 👍3) `review`
- "Wispr Flow won't write what I actually said" (`ae4dd558`, 2026-05-21, 3★, 👍1) `review`
- Smart Formatting: "Android (always applied, no toggle)" ([vendor][dsmart]) `vendor`

**Root cause.** A language model edits every dictation at a level set on the server (`inference`).
**Fix status: Partly fixed.** The July 2026 change was meant to stop over-correction. No Android switch was found; one older help page describes one, so check on a phone.

**The ideal product**
- C-16.R1 Offers an exact level where the inserted words equal the recognised words.
- C-16.R2 By default can delete, punctuate and format, but cannot write a word that was not said.
- C-16.R3 Rejects any rewrite that changes a number, name, negation or pronoun, and falls back to the gentler version.
- C-16.R4 Always keeps the original, one tap away, with a view of what changed.
- C-16.R5 Sets the level per app and for a single dictation, before or after speaking.
- C-16.R6 Never answers a question or obeys an instruction found in dictated text.
- C-16.R7 Never changes the level in an update.

### C-17 · Advertising, billing and support

Some reviewers say the advertising promised more than they got, that a trial began without their asking, that they could not find how to cancel, or that support was slow or automated.

**Who:** new installers, payers, people with a fault.
**Count:** 73 people across three labels, **1.77★**, 59 at 1–2★, 👍157: ads 28 (1.50★), billing 26 (1.81★), support 19 (2.11★). Hand-read: 6 could not find how to cancel, 3 say a trial began without asking, about 8 say support never answered. Trustpilot shows about 2.5–2.7 from 39–47 reviews (extract; a small sample, newest seen March 2026).
**Severity:** Major for trust; low volume.

- "Stop spending on YouTubers.Fix the app first." (`8898321a`, 2026-07-29, 2★, 👍0) `review`
- "once the trial period ceased there was no way to commence a paid subscription through the app." (`458bb4d0`, 2026-06-04, 1★, 👍13) `review`
- "All of the support is just AI responses." (`cae0e391`, 2026-10-03, 2★, 👍0) `review`

*Against:* 17 Android reviews praise support, and 394 Android reviews carry a public reply from Wispr.
**Root cause.** Not established; these are reviewers' accounts. Billing sat outside Google Play until about mid-September 2026, which would explain part of it (`inference`).
**Fix status: Partly fixed.** Google Play billing now exists.

**The ideal product**
- C-17.R1 Claims in the listing only what a published test shows, with limits beside the claim.
- C-17.R2 Buys, restores and refunds through Google Play, reachable from the app in two taps.
- C-17.R3 Starts no trial and takes no payment without a purchase screen showing the total.
- C-17.R4 Reports a problem from inside the app with no account. The user sees what is sent, and it contains none of their words.
- C-17.R5 Publishes a reply target, a known-issues list and a changelog for every release.
- C-17.R6 Labels automated replies as automated.

### C-18 · Devices left out

**Who:** Chromebook, tablet and DeX users; about 32% of active Android devices run a version older than 13.
**Count (hand):** Chromebook 12 complaints in 14 mentions, tablets ≈10, "not compatible" 5, DeX 3, older Android 2. Under-counted, because people who cannot install rarely review.
**Severity:** Blocker for them.

- "Despite company marketing, this product does not work on Chromebook." (`540aa8bb`, 2026-07-01, 1★, 👍7) `review`
- "PLEASE make it compatable with SamsungDeX on the S25 Ultra" (`ea6861bf`, 2026-09-13, 1★, 👍3) `review`

**Root cause.** The accessibility insertion channel needs Android 13; Wispr also requires an accelerometer ([vendor][dsys]).
**Fix status: Open.** Tablets and foldables "may work but are not officially optimized"; Chromebooks are not supported (`vendor`).

**The ideal product**
- C-18.R1 States supported devices in the listing, and says so on an unsupported one before any setup.
- C-18.R2 Works on Android 10–12 through the keyboard and in-app dictation.
- C-18.R3 Requires no sensor other than a microphone.
- C-18.R4 Passes the core test (speak, land, undo) on a tablet, a foldable in both states, DeX and ChromeOS before claiming support.

### C-19 · Microphone, Bluetooth and other sound

**Who:** headset users, people dictating over music or in noise.
**Count (hand):** background noise 8, pause other audio 5, Bluetooth microphone 2, breaks calls 1. First-word clipping is in C-04.
**Severity:** Moderate.

- "Doesn't work with Bluetooth microphones on Android." (`2a1ef6ce`, 2026-07-12, 3★, 👍1) `review`
- "I do wish that they would allow it to pause media when dictating" (`912e8867`, 2026-05-31, 5★, 👍12) `review`

**Root cause.** Android chooses the input, and Wispr has "no in-app picker" ([vendor][dmic]).
**Fix status: Open.** Desktop can already mute music.

**The ideal product**
- C-19.R1 Lets the user choose the microphone, using the phone's own by default even with a headset connected.
- C-19.R2 Shows "starting" until a headset is delivering sound, so nothing said after "listening" is lost.
- C-19.R3 Offers keep playing, lower or pause for other audio, and restores it afterwards.
- C-19.R4 If the microphone is taken or disappears mid-dictation, keeps what was said and says why it stopped.

### C-20 · Work profiles

**Count (hand):** 2 reviews at 1★, plus one about a separate GrapheneOS profile.
**Severity:** Blocker for managed phones; rare in reviews.

- "can't enable wispr flow in installed apps in accessibility because of work profile" (`1b170e7e`, 2026-05-03, 1★, 👍0) `review`

**Root cause.** "Flow's accessibility service cannot be enabled from a work-profile installation" ([vendor][dwork]); Android source agrees that only the personal profile can supply such a service.
**Fix status: Open** (platform limit).

**The ideal product**
- C-20.R1 Detects a work-profile install before setup and explains what will and will not work.
- C-20.R2 Works inside the work profile through its keyboard, where the administrator allows it.
- C-20.R3 Never sends the user to a settings screen that cannot succeed.

### C-21 · Conflicts with assistive technology

**Count:** 1 review (trapped in TalkBack during setup) and 1 developer report that the bubble does not appear above a third-party screen reader's braille keyboard ([SandFly #271][sandfly], Wispr Flow 2.8.8, Android 17). Against that, 53 Android reviews from people who find typing hard are praise (L-09).
**Severity:** Blocker when it happens. Kept for severity, not volume.

- "I tried following your instructions but it ended up with my phone stuck in Talkback mode." (`5f7c6187`, 2026-03-15, 1★, 👍0) `review`

*Against:* "The app is excellent, especially because the app is accessible with TalkBack." (`35cfa433`, 2026-05-23, 5★, 👍2) `review`
**Root cause.** Setup passes through Android's accessibility screens, where TalkBack and its shortcut are close by (`inference`).
**Fix status: Open.** Wispr says it tests with TalkBack.

**The ideal product**
- C-21.R1 Can be set up and used end to end with TalkBack, Switch Access and Voice Access.
- C-21.R2 Exposes the button as one labelled, clickable control with its state.
- C-21.R3 Works alongside another screen reader or a braille keyboard, and keeps the reader's speech out of the recording.
- C-21.R4 Never leads a user towards TalkBack, and gives the way out if it is turned on.
- C-21.R5 Has no control that exists only for a limited time.
- C-21.R6 Charges nothing for hands-free, switch or key control.

### C-22 · Look-alike apps

**Count (hand):** 2 reviews mention look-alike apps. Wispr publishes a [warning page][dfake]. This is done to Wispr, not by it.
**Severity:** Minor in volume; serious for anyone who grants accessibility access to the wrong app.

- "do not fall for the knock-off apps that you'd find in the playstore with similar name as this app." (`afc6b62c`, 2026-02-26, 5★, 👍3) `review`

**Fix status:** outside its control.

**The ideal product**
- C-22.R1 Has a cleared, distinctive name and icon.
- C-22.R2 Publishes its official download links and signing fingerprint in one place.
- C-22.R3 Never uses another product's name in its title, description or keywords.

---

## (a) Summary

Counts are Android complaint reviews and overlap. ★ is their mean rating.

| ID | Problem | Reviews | ★ | Severity | Wispr's status | The test that settles it |
|---|---|---|---|---|---|---|
| C-01 | Words lost or do not land | 512 (134 by hand: nothing back, not pasted) | 2.39 | Major | Partly fixed | R1 kill test; R3 and R4 across 50 apps |
| C-02 | Setup cannot be finished | 154 | 1.70 | Blocker | Improved, not verified | R1 first dictation under 60 s |
| C-03 | Sign-in fails; account compulsory | 116 | 1.41 | Blocker | Partly fixed | R1 no account |
| C-04 | Wrong words; quality drifts | 296 | 2.89 | Major | Partly fixed | R1 published clip-set scores |
| C-05 | Bubble vanishes, service dies | 96 + 22 | 2.59 | Major | Partly fixed | R2 seven-day soak |
| C-06 | Distrust of access and data use | 147 | 1.86 | Blocker for some | Partly fixed | R4 network capture |
| C-07 | Surprise limit; price | 208 | 2.39 | Major | Open by design | R1 no limit on the phone |
| C-08 | Languages | 133 | 2.62 | Major for some | Open | R2 mix-up rate per pair |
| C-09 | Banks refuse to run | 45 | ≈3 | Blocker | Open | R6 bank matrix |
| C-10 | Bubble in the way | 54 | 2.69 | Moderate | Partly fixed | R3 per-app setting in two taps |
| C-11 | One trigger, no keyboard | 60 | 3.44 | Moderate | Partly fixed | R1 voice keyboard |
| C-12 | Online only; outages; slow | ≈20 + 40 | ≈2.9 | Major | Open by design | R1 aeroplane mode |
| C-13 | Fewer features and settings | 81 | 2.83 | Moderate | Partly fixed | R1 inventory check |
| C-14 | Battery, heat, slowdown | 44 | 2.73 | Moderate | Improved, not verified | R1 typing delay |
| C-15 | Permanent notifications | ≈34 | ≈3 | Moderate | Open | R1 and R2: count is zero |
| C-16 | Rewrites with no off switch | 19 | 3.37 | Major at times | Partly fixed | R2 adds no word |
| C-17 | Ads, billing, support | 73 | 1.77 | Major for trust | Partly fixed | R3 no silent trial |
| C-18 | Devices left out | ≈30 | — | Blocker for them | Open | R4 device pass |
| C-19 | Microphone and audio | ≈16 | — | Moderate | Open | R2 headset start |
| C-20 | Work profiles | 2–3 | 1.0 | Blocker, rare | Open | R1 detect and explain |
| C-21 | Assistive-technology conflicts | 1 + 1 | — | Blocker, rare | Open | R1 full TalkBack run |
| C-22 | Look-alike apps | 2 | — | Minor | Not theirs to fix | R1 name clearance |

**If only five things are right:** nothing said is ever lost (C-01), the first dictation needs no account and no special access (C-02, C-03), the words are right and stay right (C-04), it says when Android has switched it off (C-05), and no limit arrives by surprise (C-07).

## (b) What people love and must be kept

Counts are Android reviews labelled "Specific Praise" unless stated.

| ID | Loved | Evidence | What it means for us |
|---|---|---|---|
| L-01 | **Accuracy when it is good** | 514, 4.73★, the most-praised quality | A tier that loses on accuracy is not the default |
| L-02 | **Works in any text box**, including notification replies and address bars | Field Guide; reviews | No app list to join; unusual fields are tested |
| L-03 | **Time saved** | 364, 4.93★ | Speed is measured, not claimed |
| L-04 | **Light clean-up:** fillers, punctuation, lists, "actually, make that three" | 265, 4.84★ | Tidy is the default; do not ship raw text |
| L-05 | **My own keyboard stays** | 7 reviews, e.g. `f6d9dc0e`, 2026-07-10, 5★ | The keyboard is optional (C-11.R2) |
| L-06 | **One small control that both taps and holds** | "The overlay bubble is very helpful." (`faeb0ba0`, 2026-09-07, 5★, 👍9) | Keep the floating control; fix its faults |
| L-07 | **Many languages, sometimes mixed** | 122, 4.59★ | Do not lead with English only |
| L-08 | **Better than the phone's built-in dictation** | ≈106 comparisons (pattern) | Compare against Gboard, not only Wispr Flow |
| L-09 | **A real help to people who find typing hard** | 53 Android reviews citing a health or accessibility benefit | Assistive use is core, free and tested |
| L-10 | **Getting words back when something fails** (History, Retry) | `faeb0ba0` above; one G2 reviewer | Extends to every failure (C-01.R6) |
| L-11 | **Picks up quiet speech** | Field Guide; vendor guide | Whisper clips are in the test set |
| L-12 | **Names, and tone that suits the app** | Field Guide; reviews | Names learned on the phone; a mode per app |
| L-13 | **Words and snippets follow you between devices** | Reviews (`third party` summaries) | Free export and backup |
| L-14 | **The bubble's size and opacity can be changed** | Added after requests | Match and widen the range |

## (c) Looked for and not substantiated

Absence here means "not found in what we could read", not "does not happen".

| Claim or expected complaint | What was found |
|---|---|
| Disputes about screen capture on desktop | Secondary accounts only, mostly from competing vendors, with conflicting dates; no primary source found, so it is not repeated here. Wispr documents desktop screen reading as off by default. 3 of 7,007 reviews mention screenshots, none about this. |
| Claims about a public chart drawn from dictation data | Write-ups and press coverage. No statement by Wispr was found, and it is not about Android. |
| Compliance certificates | No fault at Wispr was found. Wispr says it invalidated earlier certificates itself in March 2026 because of concerns about an outside platform that prepared the reports, and has been re-audited since. |
| Organisations that have banned Wispr Flow | None found. |
| Bank users want the bubble shown, or are upset that it hides | 0 reviews. The complaint is that the bank refuses to run. |
| Sounds that cannot be turned off; rating prompts | Sounds are documented as fixed on Android, yet 0 Android reviews complain of either. |
| Google Play's repeated permission reminder | Documented; 0 reviews name it. |
| Signing out deletes local transcripts | Documented; 0 reviews complain. |
| A draft being overwritten | Help pages conflict; no clear review. Kept as a requirement (C-01.R7) because the cost is high. |
| Battery drain, measured | 44 reports, no measurement by anyone. |
| Battery or autostart screens stop setup | 0 reviews. They matter later (C-05). |
| Gmail, Slack, Teams or Instagram as a *specific* failing app | 0 clear cases. WhatsApp is the one named repeatedly. |
| Games, full screen or split screen | 0 reviews. |
| Clipboard contents destroyed on Android | A desktop complaint; on Android only a side-effect of the fallback. |
| Which Android version or phone is worst | Cannot be ranked: the dataset has no device field. |
| Reddit, YouTube comments, most of X | Not reachable. A gap in this ledger, not evidence of quiet. |

## Limits of this ledger

1. The dataset stops on 2026-10-11. Fixes in versions 2.7 to 2.9.1 are invisible here.
2. Hand counts have one coder. Label counts come from a model with a small check set; "Reliability & Bugs" is its weakest large category, so trust the 134 more than the 512.
3. Root causes marked `inference` are ours. A few hours with 2.9.1 on two phones would settle C-08, C-10, C-15 and C-16.
4. C-05 and C-09 come from Android itself. Just Talk uses the same service and will meet both; the requirements are about handling them, not avoiding them.

[csv]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/data/annotated_reviews.csv
[play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp
[ceo]: https://x.com/tankots/status/2040114106091344320
[a14]: 14-addendum-insertion-verification-and-app-compat.md
[fg06]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[d230]: https://docs.wisprflow.ai/articles/5321737861-what-s-new-in-wispr-flow-for-android-2-3-0
[dlimit]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[dsetup]: https://docs.wisprflow.ai/articles/8858845757-setup-wispr-flow-on-android-android-settings
[dlogin]: https://docs.wisprflow.ai/articles/1753832329-login-issues-with-wispr-flow
[whatsnew]: https://wisprflow.ai/whats-new
[dfw]: https://docs.wisprflow.ai/articles/3566082841-fix-missing-first-words-in-transcriptions
[canto]: https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/
[drev]: https://docs.wisprflow.ai/articles/5510622673-re-verify-wispr-flow-permissions-after-updating
[env622]: https://github.com/Envious-Labs-LLC/EnviousWispr-Android/issues/622
[dplay]: https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions
[dsec]: https://docs.wisprflow.ai/articles/3147443438-security-overview
[psaas]: https://pricingsaas.com/companies/wisprflow/diffs/2026W39
[dcap]: https://docs.wisprflow.ai/articles/4877130308-plans-upgrades-and-word-limits-on-android
[dlang]: https://docs.wisprflow.ai/articles/5899191431-flow-is-transcribing-in-the-wrong-language
[dbank]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[fc]: https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives
[dsnooze]: https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble
[inc]: https://servicealert.ai/incident/wisprflow/01kz2dfb2nfg0dmpedjczsx96s
[dsys]: https://docs.wisprflow.ai/articles/6344532666-android-system-requirements
[pr127]: https://github.com/notune/android_transcribe_app/pull/127
[dictate]: https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/res/xml/accessibility_service_config.xml
[dsmart]: https://docs.wisprflow.ai/articles/6568835559-why-wispr-flow-sometimes-removes-or-changes-words-on-android-smart-formatting
[dmic]: https://docs.wisprflow.ai/articles/4351452717-troubleshooting-mic-issues
[dwork]: https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles
[sandfly]: https://github.com/aaron-gh/SandFly/issues/271
[dfake]: https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow
