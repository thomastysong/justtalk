# Complaint resolution

**Status:** 24 December 2026. Follows the [design brief](../00-design-brief.md), revision 4, which wins where the two differ. Not built and not tested on a phone.  
**Input:** the 22 complaints, 138 requirements and 14 loved things of the [complaint ledger](../research/00-complaint-ledger.md), in its order.  
**Standing:** this is a design, not a result. Nothing here was tested on a phone, and none of the release tests has been run. Of the evidence, only pages hosted on GitHub, including the set of 4,119 Android reviews, were read directly. Everything else was seen as search-engine extracts.

**Read this if you are…**

- the owner, and want to know what is solved, what is only better and what to decide: [§1](#1-every-complaint-on-one-page) and [§4](#4-requirements-with-a-gap);
- building or testing a feature, and need the complaint it answers and its proof: [§3](#3-the-complaints);
- writing the store listing, a help page or a reply to a user: the verdicts in [§1](#1-every-complaint-on-one-page), and [§5](#5-what-we-cannot-fix).

The complaints are what reviewers wrote about Wispr Flow. A review is one person's report, and most people who rate that app like it.

## 1. Every complaint on one page

| # | Complaint | Just Talk's answer | Verdict | Milestone |
|---|---|---|---|---|
| [C-01](#c-01--the-words-are-lost-or-do-not-land) | The words are lost, or do not land | Speech is saved before anything else happens. Every dictation with words to insert ends *Inserted*, *Check it* or *Kept* | **Reduced** | M1a keyboard, M1b Bead |
| [C-02](#c-02--setup-cannot-be-finished) | Setup cannot be finished | First dictation inside the app with one permission. Every later step can be skipped | **Reduced** | M1a, M1b for the Bead |
| [C-03](#c-03--sign-in-fails-and-an-account-is-compulsory) | Sign-in fails, and an account is compulsory | There is no account and no sign-in | **Solved by design** | M1a |
| [C-04](#c-04--wrong-missing-or-invented-words-and-quality-that-drifts) | Wrong, missing or invented words, and quality that drifts | A published scorecard, pinned versions and, from M2, doubtful words marked where the phone can, to fix once | **Reduced** | M1a, M2 for fixing |
| [C-05](#c-05--the-bubble-vanishes-or-the-service-dies) | The bubble vanishes or the service dies | Built to come back after a restart. If the phone switches it off, everything of ours that still runs says so | **Reduced** | M1b |
| [C-06](#c-06--people-do-not-trust-the-access-it-asks-for-or-what-happens-to-their-words) | People do not trust the access it asks for, or what happens to their words | Useful with no accessibility access, on the phone by default, and a Receipt for every dictation | **Reduced** | M1a, M1b for proof on screen |
| [C-07](#c-07--a-surprise-word-limit-and-a-price-many-find-too-high) | A surprise word limit, and a price many find too high | Dictation on the phone is free and unmetered, and what ships free stays free. A price or a limit changes only after 30 days' notice in the app. The price itself is undecided | **Reduced** | M1a, purchases M3 |
| [C-08](#c-08--wrong-language-mixed-speech-weak-regional-languages) | Wrong language, mixed speech, weak regional languages | You choose the languages it may detect, switch from the Bead, and see which engine handles each | **Reduced** | M2 |
| [C-09](#c-09--banking-and-payment-apps-refuse-to-run) | Banking and payment apps refuse to run | Bank mode: one tap switches Just Talk's service off, and a shortcut you set up once is meant to bring it back | **Reduced** | M1b |
| [C-10](#c-10--the-bubble-is-in-the-way-and-cannot-be-limited-to-chosen-apps) | The bubble is in the way and cannot be limited to chosen apps | It stays where you put it along an edge, slides off the caret where the app says where that is, and hides for as long as you say. You can limit it to the apps you pick, and from M2 each app can have its own rule | **Reduced** | M1b, M2 per app |
| [C-11](#c-11--one-trigger-no-keyboard) | One trigger, no keyboard | A voice keyboard first, then the Bead, a tile, and keys on an external keyboard | **Reduced** | M1a keyboard, M1b rest |
| [C-12](#c-12--online-only-weak-signal-outages-and-slowness-stop-it) | Online only: weak signal, outages and slowness stop it | Built to work in aeroplane mode. If a remote engine you added is slow, the phone's own result is used | **Reduced** | M1a, M2 for remote engines |
| [C-13](#c-13--android-gets-less-and-little-can-be-adjusted) | Android gets less, and little can be adjusted | Built for Android only, everything made and edited on the phone, every switch separate | **Reduced** | M2 |
| [C-14](#c-14--battery-heat-and-a-slower-phone) | Battery, heat and a slower phone | It listens to four kinds of event and never to every screen change. The microphone is closed between dictations | **Reduced** | M1b |
| [C-15](#c-15--notifications-that-never-go-away) | Notifications that never go away | None while idle, unless you hid or paused the Bead. One silent one while the microphone is open | **Solved by design** | M1b |
| [C-16](#c-16--it-rewrites-what-was-said-and-android-has-no-off-switch) | It rewrites what was said, and Android has no off switch | Tidy cannot write a word you did not say. Word for word is a choice. Your original is always kept, one tap away after a rewrite | **Solved by design** | M1a, M2 per app |
| [C-17](#c-17--advertising-billing-and-support) | Advertising, billing and support | Google Play billing only, no timed trial, and a public record of known faults | **Reduced** | M1a, M1b, M3 |
| [C-18](#c-18--devices-left-out) | Devices left out | Android 10 to 12 get the keyboard and app. Tablets, foldables, Chromebooks and DeX are tested for M3, and claimed only if they pass | **Reduced** | M1a, M3 |
| [C-19](#c-19--microphone-bluetooth-and-other-sound) | Microphone, Bluetooth and other sound | The phone's own microphone unless you choose another, and “Starting…” until sound arrives | **Reduced** | M1a, M1b, M2 |
| [C-20](#c-20--work-profiles) | Work profiles | Detected before set-up. The Just Talk keyboard is offered there; the Bead and the tile cannot work | **Reduced** | M1b |
| [C-21](#c-21--conflicts-with-assistive-technology) | Conflicts with assistive technology | One labelled button with its state, tested with TalkBack, Switch Access and Voice Access | **Reduced** | M1b |
| [C-22](#c-22--look-alike-apps) | Look-alike apps | Our own name is cleared before launch, and one official page lists the genuine links and the signing fingerprint. Copies cannot be stopped | **Reduced** | M1b |

**Verdicts:** 3 solved by design, 19 reduced. **Requirements:** 104 of 138 covered, 22 waiting on a spike, 10 accepted as they are, 2 partly.

## 2. How to read this

| Word | Meaning |
|---|---|
| **Solved by design** | The cause is not in the product. The named test must still pass before anyone says so in public. |
| **Reduced** | It happens less, or costs less when it does. Part of it is outside our control, or nobody has measured it yet. |
| **Not solved** | The cause remains and nothing eases it. No complaint has this verdict now. |
| **Covered** | A written requirement or gate that a tester can pass or fail. It does not mean built. |
| **Waits on S…** | The requirement and its test are written, but that spike may show it cannot be kept on some phones, or at all. [§4](#4-requirements-with-a-gap) says what people get then. |
| **Accepted** | The design does not meet the ledger's target, on purpose. [§4](#4-requirements-with-a-gap) says what it does instead, and why. |
| **Partly** | Something is missing. [§4](#4-requirements-with-a-gap) says what, and what would close it. |

| To look up | Go to |
|---|---|
| JT IDs and their criteria (AC1, “(d) AC4”) | [Product requirements](prd.md) §7. JT-PKG and AC-PKG are only in [Pricing and packaging](pricing-and-packaging.md); the brief does not number them. |
| T1 to T13, and JT-QA/K numbers | Brief [§2.1](../00-design-brief.md#21-how-we-will-know) and [Test strategy](../architecture/test-strategy.md) §6 |
| S and L numbers | Spikes in the [Roadmap](roadmap.md) §4 |
| Screens and F numbers | [Flows](../ux/flows.md); pictures in [Screens](../ux/screens.md) |
| D numbers | Decisions for the owner, brief [§17](../00-design-brief.md#17-decisions-for-the-owner) |
| Other specifications named below | [Insertion engine](../architecture/insertion-engine.md) · [Speech pipeline](../architecture/speech-pipeline.md) · [Text pipeline](../architecture/text-pipeline.md) · [Accessibility](../ux/accessibility.md) · [Copy](../ux/copy.md) · [Parity matrix](parity-matrix.md) |

**True for every entry:** no answer is a Pro item or sits in Advanced (JT-PKG-04, JT-MODE-05 AC3). Milestones: M1a closed test, M1b beta, M2 public launch, M3 everywhere.

## 3. The complaints

### C-01 · The words are lost, or do not land

| Complaint | You speak, it finishes, and the text is not in the text box, or a long dictation is gone. |
|---|---|
| **Evidence** | **Strong on size, weaker on cause.** 512 Android reviews by label (that label was right only half the time), 134 found by hand to say that nothing came back or it was not pasted; 2.39★. The stale-connection cause is an inference. |
| **What you experience** | Your words are on the phone from the first moment. A check means the app itself showed the text. *Check it* means it was sent and the app gave no sign. *Kept* holds the text on screen with Insert here, Copy and Retry. In an app known to refuse text, a badge says so before you speak. If sound was heard but no words were found, one line says “No words found · Try again”. The audio is kept for 24 hours †, and Try again listens to all of it, with another engine or language if you have one. After a long silence or when the screen turns off, the microphone closes and the pill says so. Words spoken after that are not recorded. If clean-up leaves nothing (only “um”), the line is “Nothing left to insert · Use original”. |
| **Screens** | BeadDone · BeadCheckIt · BeadKept · BeadWillKeep · History |
| **Proof** | T2, T3, T5 |
| **Milestone** | M1a keyboard, M1b Bead |
| **Verdict** | **Reduced.** Losing words is designed out. Landing them is not ours alone: some apps will refuse text and some will never confirm it. T3 publishes how often. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-01.R1 | At most the last second is lost; the dictation is in History | JT-CAP-03 AC1 · JT-REL-05 AC1 · T2 | M1a | Covered |
| C-01.R2 | One visible outcome every time, never silence | JT-INS-01 AC1 · JT-BEAD-01 AC5, AC8 (only a session in which nobody spoke ends silently; History shows it, and a screen reader is told even then) · T3 | M1a, M1b | Covered |
| C-01.R3 | “Landed” only when the app shows it; no false ones | JT-INS-01 AC2, AC7 · insertion engine §13.2, gate 2 | M1b | Covered |
| C-01.R4 | Never writes twice | JT-INS-09 AC1, AC2, AC5 · T3 | M1a, M1b | Covered |
| C-01.R5 | The 2nd, 10th and 50th message in one chat land like the first | JT-INS-01 (connection fetched again for every write, so a stale one is never used, brief §7.4). That alone does not cure it: there the connection is live, but the app has replaced its text box · T3, 50 messages in one open chat, in each of the six chat apps the ledger names | M1b | **Waits on S2** |
| C-01.R6 | Text that did not land stays, with Insert, Copy and Retry | JT-INS-01 AC4, AC9 · JT-HIST (b) AC1 | M1a, M1b | Covered |
| C-01.R7 | A hint is never text; a draft is never replaced | JT-TXT (g) AC2 · JT-INS-03 AC1, AC2, AC3 | M1a, M1b | Covered |
| C-01.R8 | No fixed length; 20 minutes goes in whole | JT-CAP-04 AC1 · JT-BEAD-02 AC1 · JT-INS-09 AC6 · T5, and T3 for landing | M1a, M1b | **Waits on S2** |
| C-01.R9 | Clipboard only after a proven failure, announced, and can be forbidden | JT-INS-05 AC1, AC3 · JT-INS-09 AC2 | M1b | Covered |
| C-01.R10 | Warns before you speak where text will not land | JT-INS-08 AC1 | M1b | Covered |
| C-01.R11 | Goes to the box where you began, or asks | JT-INS-02 AC1, AC2 | M1a, M1b | Covered |

### C-02 · Setup cannot be finished

| Complaint | Permission screens that do not notice the grant, a practice step that freezes, no Back or Skip. |
|---|---|
| **Evidence** | **Strong.** 154 Android reviews, all re-read by hand; 1.70★. Already falling for the rival: 4.3 to 1.5 per 100. |
| **What you experience** | You allow the microphone, speak, and see your sentence, with no network, account or download, in a language the starter model covers. Then come the Bead and the Just Talk keyboard: choose either or both, each useful alone and each with Back and “Not now”. Just Talk never asks for “Display over other apps”. If you turn on the shortcut by mistake, it says which switch to use. |
| **Screens** | Welcome · TryFirst · WaysIn · Disclosure · FindSwitch · Practice |
| **Proof** | T7, T9 |
| **Milestone** | M1a, M1b for the Bead |
| **Verdict** | **Reduced.** Nobody is stopped from dictating. Turning on the Bead still means a trip through Android's accessibility settings, and nobody has yet watched a first-time user do it. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-02.R1 | First dictation in under 60 seconds with only the microphone | JT-ONB-01 AC1 · T7 | M1a | **Waits on S5** |
| C-02.R2 | Never asks for “display over other apps” | JT-SRF-01 AC2 | M1b | Covered |
| C-02.R3 | Back, Skip and “finish later” everywhere; no traps | JT-ONB-03 AC1 · F-01.S4, F-01.S6 | M1a, M1b | Covered |
| C-02.R4 | Notices a grant and moves on within 2 seconds, or says what it found | JT-ONB-05 AC5 · JT-REL-01 AC2 | M1b | Covered |
| C-02.R5 | Recognises the shortcut switched on by mistake | JT-ONB-05 AC1 | M1b | Covered |
| C-02.R6 | Practice is optional and names what failed | JT-ONB-04 AC2 · JT-REL-01 AC3 · F-01.X1, F-01.X2 | M1a, M1b | Covered |
| C-02.R7 | Explains Android's list first; four in five finish the accessibility step unaided | JT-ONB-05 AC1, AC7 · F-01, step 8 | M1b | Covered |
| C-02.R8 | Still works if you refuse accessibility access | JT-SRF-02 AC1 · JT-ONB-06 AC1 | M1a, M1b | Covered |

### C-03 · Sign-in fails, and an account is compulsory

| Complaint | Sign-in loops, codes do not arrive, and some object to needing an account at all. |
|---|---|
| **Evidence** | **Strong.** 116 Android reviews read by hand; 1.41★, the lowest of any large group. |
| **What you experience** | You never see a sign-in screen, and set-up opens no browser. If you buy Pro one day, Google Play remembers it. |
| **Screens** | Welcome · TryFirst · Settings |
| **Proof** | JT-PRIV-01 AC1; T1 (no identifiers leave Just Talk) |
| **Milestone** | M1a |
| **Verdict** | **Solved by design.** The cause is not in the product. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-03.R1 | No account to install, set up or dictate | JT-PRIV-01 AC1 | M1a | Covered |
| C-03.R2 | First run opens no browser | JT-ONB-03 AC6 · F-01.S3 | M1a | Covered |
| C-03.R3 | Purchases restore through the store; failure never blocks dictation | JT-SUP (a) AC1, AC2 · AC-PKG-11 | M3 | Covered |
| C-03.R4 | Keeps dictating when every server of ours is down | JT-PRIV-02 AC1 · T1 | M1a | Covered |
| C-03.R5 | An optional sign-in never deletes data or blocks dictation | JT-PRIV-01 AC1 (none exists) | M1a | Covered |

### C-04 · Wrong, missing or invented words, and quality that drifts

| Complaint | Misheard words, clipped first words, text nobody said, an ignored dictionary, and a sense that it was better before. |
|---|---|
| **Evidence** | **Strong on size, thin on proof.** 296 Android reviews by label; 2.89★. “It got worse” is a claim in 251 reviews; nobody published a measurement. |
| **What you experience** | “Listening” appears only when sound is really being recorded. From M2, doubtful words are underlined on phones and engines that can judge them (S14); tap any word to hear it, choose again and keep the fix. The models on your phone change only in an update that says so, and from M2 you can go back. A provider's own models are outside that promise. The first short dictation in an app you rarely use may be written by the smaller starter model. The caption says so. |
| **Screens** | BeadFix · BeadFixed · HistoryDetail · Words · Engines |
| **Proof** | T4, T6, T8 |
| **Milestone** | M1a, M2 for fixing |
| **Verdict** | **Reduced.** We can measure mistakes, mark them and stop silent change. We cannot promise fewer than a cloud product until T8 is run; noise and less-covered languages are the likely weak spots. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-04.R1 | Measured on a fixed clip set against rivals, every release | JT-QA-01 AC2, AC3 · T8. Urgent fixes excepted (brief §2.1) | M1a | Covered |
| C-04.R2 | First audio within 150 ms; “listening” never comes early | JT-CAP-02 AC1, AC3 · T6 | M1a, M1b | **Waits on S3** |
| C-04.R3 | The last word is kept | JT-CAP-05 AC1 · speech pipeline §10, last-word clips | M1a | Covered |
| C-04.R4 | Nothing written for silence, music or noise | Speech pipeline §10, silence and noise clips · JT-QA-01 AC2 (music, reported) · JT-BEAD-01 AC5 | M1a, M1b | **Accepted** |
| C-04.R5 | Versions pinned and listed; you can go back | JT-ENG-05 AC1, AC2, AC3 | M1a, M2 | Covered |
| C-04.R6 | A new word works in the next dictation, on the phone | JT-DICT-02 AC1, AC3, AC4 · JT-FIX-03 AC2 | M1a, M2 | **Waits on S7** |
| C-04.R7 | Doubtful words marked and fixed in two taps | JT-FIX-01 AC1 · JT-FIX-03 AC2 · F-06 | M2 | **Accepted** |
| C-04.R8 | Saved audio can be run again another way | JT-MODE-03 AC1 | M2 | Covered |

### C-05 · The bubble vanishes or the service dies

| Complaint | The floating button disappears and no control in the app brings it back. |
|---|---|
| **Evidence** | **Strong.** 96 of 264 reviews about the button, by hand, plus 22 in set-up; 2.59★. Another developer counted 21 of 99 installs losing the switch. |
| **What you experience** | After a restart or an update the Bead should simply be there; S4 tests that on each maker's phones. If Android has switched it off, the app says when and why, where Android recorded it, and one button opens the right screen. The keyboard, tile and app still take dictation. |
| **Screens** | BeadOff · Health · KeepAwake · FindSwitch · SystemSurfaces |
| **Proof** | T11 |
| **Milestone** | M1b |
| **Verdict** | **Reduced.** Android switches the service off on a force stop, and no app can undo that. We can make it rarer, say it plainly and shorten the way back. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-05.R1 | Survives a restart, an update and, where the maker allows, a swipe from Recents | JT-REL-10 AC1, AC2 · JT-QA/K7 | M1b | **Waits on S4** |
| C-05.R2 | After seven unused days it is there, or you were told | JT-REL-04 AC1 · T11 | M1b | **Waits on S4** |
| C-05.R3 | Says at once that it was switched off, or at the next contact | JT-REL-07 AC1 · JT-REL-04 AC1, AC2 | M1b | **Waits on S4** |
| C-05.R4 | States the cause, opens the right screen, never advises reinstalling | JT-REL-02 AC1, AC2, AC3 | M1b | Covered |
| C-05.R5 | Offers this phone's prevention steps after the first success | JT-REL-08 AC1, AC2 | M1b | Covered |
| C-05.R6 | Always one way to dictate without the service | JT-SRF-02 AC1 · JT-SRF-03 AC2 | M1a, M1b | Covered |

### C-06 · People do not trust the access it asks for, or what happens to their words

| Complaint | Accessibility access asks for more trust than some will give, audio goes to a cloud, and history is hard to clear. |
|---|---|
| **Evidence** | **Strong on feeling; no misuse found.** 147 Android reviews by label; 1.86★; 29 refused or removed the app before using it. |
| **What you experience** | The Just Talk keyboard needs no accessibility access. Your words stay on the phone unless you choose an engine that sends them, and then a small mark shows on the Bead. Each dictation has a Receipt. The Access log lists every read of a text box. In the banking, payment and password-manager apps on our published list the Bead hides and the accessibility service reads and types nothing. The Just Talk keyboard, if you choose it there, works as in any app. History keeps nothing from there. From M2 you can change this per app. Deleted dictations wait 24 hours in Recently deleted; “Delete now”, “Delete everything” and “keep nothing” skip the wait. |
| **Screens** | Disclosure · Privacy · AccessLog · HistoryDetail · Keyboard |
| **Proof** | T1 |
| **Milestone** | M1a, M1b for proof on screen |
| **Verdict** | **Reduced.** The worry has a way round and a way to check. The Bead itself still needs accessibility access; Android offers no narrower permission for it. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-06.R1 | Useful with no accessibility access | JT-SRF-02 AC1 · JT-ONB-01 AC1 | M1a | Covered |
| C-06.R2 | One screen before the ask, matching a published table | JT-ONB-06 AC2 · JT-PRIV-12 AC2 | M1b | Covered |
| C-06.R3 | No screenshots; reads only the text box in use; never passwords | JT-CTX (e) AC1 · JT-MODE-06 AC2 | M1b | **Accepted** |
| C-06.R4 | A network capture shows nothing leaving | JT-PRIV-02 AC1 · T1. Android's own backup and Google Play's traffic are named apart (JT-PRIV-11) | M1a | Covered |
| C-06.R5 | No training, no setting for it, analytics off | JT-PRIV-07 AC1 · JT-PRIV-05 AC1 | M1a | Covered |
| C-06.R6 | Shows what was read, which engine ran and where data went | JT-PRIV-03 AC1, AC2 | M1b | Covered |
| C-06.R7 | Deletes one item or everything in three taps; “keep nothing” exists | JT-HIST (b) AC4, (c) AC3 · JT-PRIV-06 AC3 | M1a, M2 | Covered |
| C-06.R8 | One tap pauses everything it observes | JT-PRIV-08 AC1 | M1b | Covered |
| C-06.R9 | A lock on History | JT-HIST (b) AC5 | M2 | Covered |

### C-07 · A surprise word limit, and a price many find too high

| Complaint | A free product was capped at 1,000 words a week, and 32 reviewers say nothing warned them. |
|---|---|
| **Evidence** | **Strong.** 208 Android reviews; 2.39★. After the limit, 21% of reviews were about it, against 1.9% before. |
| **What you experience** | On the phone there is no word limit and no time limit. As planned, nothing is on sale before M3. Paid tools are labelled before you touch them, and are one purchase. A change to a price or a limit is shown in the app and the changelog at least 30 days before. |
| **Screens** | Settings |
| **Proof** | T5 for length; pricing check C2 and the soak test (PRD §3) for hidden limits |
| **Milestone** | M1a, purchases M3 |
| **Verdict** | **Reduced.** The word limit is designed out: recognition runs on the phone, so there is no server bill to pass on. The price is not settled (D2). If your language needs a remote engine, you pay that provider. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-07.R1 | No word, speed or time limit on the phone | JT-CAP-04 AC1 · JT-PKG-03, JT-PKG-08 · T5 · pricing check C2 · soak test (PRD §3) | M1a | Covered |
| C-07.R2 | Nothing that shipped free moves behind payment | JT-PKG-01 · JT-PKG-40 | M1a | Covered |
| C-07.R3 | A change to a limit or price is announced in the app first | JT-PKG-14 · AC-PKG-23 (brief §2) | M1a, M3 | Covered |
| C-07.R4 | A metered service shows what is left, and falls back to the phone at zero | D4 · JT-PKG-55, JT-PKG-56 (only if a relay is built) | Later | Covered |
| C-07.R5 | No upgrade prompt around a dictation | JT-QUIET (d) AC3 · JT-PKG-10 | M1b | Covered |
| C-07.R6 | Full price before buying; paid items labelled | JT-SUP (a) AC1, AC3 · JT-PKG-20, JT-PKG-22 | M1a, M3 | Covered |
| C-07.R7 | One purchase with regional prices | JT-PKG-12 · pricing §8.2 (D2) | M3 | **Partly** |

### C-08 · Wrong language, mixed speech, weak regional languages

| Complaint | It picks the wrong one of your languages, translates unasked, or fails when two are mixed. |
|---|---|
| **Evidence** | **Strong, and probably under-counted.** 133 Android reviews by label, 161 with requests; 2.62★. Six South Asian and Malay review streams came back empty. |
| **What you experience** | Pin two languages and a chip sits above the Bead: tap it, choose, speak. You choose up to three languages to detect. If the result comes out in another one, Just Talk is meant to notice, run it again or mark it. A language or a mix that needs a remote engine says so before you pick it. An app can remember its language. |
| **Screens** | BeadModes · Languages · AppRules |
| **Proof** | T8 |
| **Milestone** | M2 |
| **Verdict** | **Reduced.** Choosing and switching is fixable. Quality is not yet: no on-device engine in the research is proven for mixed speech. Hindi, Hindi mixed with English, and Cantonese need your key, or the phone's recogniser, until an engine on the phone meets the bar. So far, most other South Asian languages need a remote engine too. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-08.R1 | Active language on the Bead, changed in two taps | JT-LANG-01 AC3 | M2 | Covered |
| C-08.R2 | Detects only among chosen languages; mix-up rate published | JT-LANG-01 AC2 · JT-LANG-02 AC1 · T8 | M2 | **Waits on S5** |
| C-08.R3 | Runs a dictation again in another language | JT-MODE-03 AC1 | M2 | Covered |
| C-08.R4 | Never translates unless asked | JT-LANG-05 AC1, AC5 · text pipeline §10.1, G9 | M2 | Covered |
| C-08.R5 | Script and variant per language | JT-LANG-03 AC1, AC2 | M2 | Covered |
| C-08.R6 | Says which engine handles each language and pair | JT-LANG-02 AC1 · JT-LANG-04 AC1, AC2 | M2 | Covered |
| C-08.R7 | Remembers the language per app | JT-MODE-02 AC2 · JT-MODE-08 AC1 | M2 | Covered |
| C-08.R8 | Clean-up rules only where they were built | JT-LANG-02 AC1 · JT-TXT (d) AC5. English from M1a; German, Spanish, French, Brazilian Portuguese and Hindi with M2 | M1a, M2 | Covered |

### C-09 · Banking and payment apps refuse to run

| Complaint | With the accessibility service on, some finance apps close, block payments or show a warning. |
|---|---|
| **Evidence** | **Moderate in number, severe in effect.** 45 Android reviews by hand, 12 uninstalled. Android's side was read in source; which bank checks what rests on reports. |
| **What you experience** | If a finance app known to be strict is on your phone, you are told before you turn the Bead on, and the keyboard is suggested. Otherwise one tap switches the service off, or opens your bank without it. Just Talk says plainly that hiding the Bead does not help. |
| **Screens** | BankMode · WaysIn · AppRules · BeadHide · SystemSurfaces |
| **Proof** | Spike S10; then the bank matrix, repeated each quarter † and published |
| **Milestone** | M1b |
| **Verdict** | **Reduced.** The bank decides. We make stepping aside quick and honest; we cannot make a bank accept the service. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-09.R1 | Off in two taps, and back without Settings | JT-REL-09 AC1, AC2 · JT-QA/K6 | M1b | **Waits on S4, S10** |
| C-09.R2 | Opens the bank with the service off in one step | JT-REL-09 AC1 | M1b | **Waits on S10** |
| C-09.R3 | Says that hiding or excluding does not help | JT-REL-09 AC5 · F-13.S6 | M1b | Covered |
| C-09.R4 | Tells people with a strict bank app before they grant access | JT-ONB-03 AC5 (D21) | M1b | Covered |
| C-09.R5 | Keyboard, tile and app keep working; nothing is lost on return | JT-REL-09 AC4 · F-13.S2, F-13.S5 | M1b | **Accepted** |
| C-09.R6 | Tested against each market's main banks, results published | JT-SUP (brief §10.5, compatibility page) · S10 | M1b | Covered |
| C-09.R7 | Never requires uninstalling | JT-REL-09 AC1, AC5 | M1b | **Accepted** |

### C-10 · The bubble is in the way and cannot be limited to chosen apps

| Complaint | It covers send buttons and text, drifts back, lingers, and is either everywhere or nowhere. |
|---|---|
| **Evidence** | **Moderate.** 54 of 264 reviews about the button, by hand; 2.69★. Ten ask for control per app. |
| **What you experience** | Drop it at any height on either edge and it stays there, in every app. From M2 it can also rest anywhere on the screen. It steps aside for the caret and the send button where the app reports them, waits as a slim tab in search boxes, and leaves when the text box does. You choose what it does when idle: Stay (the default), Shrink or Tab. You can have it everywhere, only in apps you pick from a list, or only when you call it. Drag it to Hide… for an hour or the length you set, in this app, or until you turn it back on. A quick drag never records; if your finger rests on it first, the microphone opens. |
| **Screens** | BeadMove · BeadHide · BeadTab · BeadBehaviour · BeadLook |
| **Proof** | JT-BEAD-04 AC2, in every app of the compatibility pack |
| **Milestone** | M1b, M2 per app |
| **Verdict** | **Reduced.** Anything that floats over other apps will sometimes be in the way. Stepping aside works only where the app reports where its parts are. The keyboard is the way out for people who want nothing floating. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-10.R1 | Stays where dragged, per orientation; one app can differ | JT-BEAD-04 AC1 | M1b, M2 | Covered |
| C-10.R2 | Never covers the caret or send button in common apps | JT-BEAD-04 AC2 | M1b | **Waits on S16** |
| C-10.R3 | One app set to always, while typing or never, in two taps | JT-BEAD (c) AC3 · JT-BEAD-03 AC4 · JT-MODE-02 AC6 | M1b, M2 | **Accepted** |
| C-10.R4 | Hides for a chosen time, with a way back that needs no button | JT-BEAD (c) AC3, (d) AC4 | M1b | Covered |
| C-10.R5 | Gone within 150 ms of the text box closing | JT-BEAD-03 AC2 | M1b | Covered |
| C-10.R6 | Free choice of size and opacity; 48 dp touch target | JT-STU AC3 · JT-ACC (a) AC1 | M1b | Covered |
| C-10.R7 | A drag never records; a cancelled recording can be recovered | JT-BEAD-01 AC1, AC7 · JT-CAP-09 AC1 | M1b | **Accepted** |

### C-11 · One trigger, no keyboard

| Complaint | The floating button is the only way to start. People ask for a keyboard, a key, a tile. |
|---|---|
| **Evidence** | **Strong as a wish.** 60 Android reviews, by hand: the top Android feature request; 3.44★. |
| **What you experience** | The Just Talk keyboard types while you speak. About 3 s † after the text is in, your own keyboard is meant to come back by itself; after *Check it* or *Kept* it waits for you. Or keep yours and use the Bead. Or pull down the tile, or press a key you chose. With a key and auto-finish you can dictate without touching the screen. |
| **Screens** | Keyboard · SystemSurfaces · WaysIn · BeadGestures |
| **Proof** | T7, by keyboard; JT-SRF-02 AC1 and AC2; spike S9 for the hand-over |
| **Milestone** | M1a keyboard, M1b rest |
| **Verdict** | **Reduced.** Four ways in replace one. But it is a voice keyboard only; whether to build a typing keyboard is decided after M1a (D17). Gboard and Samsung Keyboard are reported not to hand over to it, so the brief itself calls it “a fallback, not an equal” there; and the automatic return is untested (S9). |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-11.R1 | A voice keyboard without accessibility access that hands back | JT-SRF-02 AC1, AC2 · S9 | M1a | **Waits on S9** |
| C-11.R2 | Your own keyboard is never replaced | JT-SRF-01 AC3 | M1b | Covered |
| C-11.R3 | Starts from a tile, a notification action and a hardware key | JT-SRF-03 AC1 · JT-SRF-06 AC1 | M1b | **Accepted** |
| C-11.R4 | Works with a hardware keyboard and none on screen | JT-BEAD-03 AC1 · JT-SRF-06 AC1 | M1b | **Waits on S2** |
| C-11.R5 | Start, run and finish without touch | JT-ACC (d) AC2 | M1b | **Waits on S1, S8** |

### C-12 · Online only: weak signal, outages and slowness stop it

| Complaint | No connection means no dictation, and when the service is down so is the user. |
|---|---|
| **Evidence** | **Moderate.** About 20 reviews on signal and 40 on speed; ≈2.9★. One Android outage lasted 2 days 17 hours, by a status mirror. |
| **What you experience** | It works in a tunnel, in any language the phone handles well. If you add a remote engine and it is slow, after two seconds the Bead offers the result it already has from the phone. |
| **Screens** | BeadWorking · Engines · BeadNeedsYou |
| **Proof** | T1, T4 |
| **Milestone** | M1a, M2 for remote engines |
| **Verdict** | **Reduced.** Gone for every language with a good engine on the phone. The others still need a connection; you are told before you speak, and the audio is kept (JT-ENG-02 AC4). The 0.6 s is a target S5 may reset. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-12.R1 | Start to finish in aeroplane mode, by default | JT-PRIV-02 AC1 · T1 | M1a | Covered |
| C-12.R2 | A failed remote engine finishes on the phone, in a time you set | JT-ENG-02 AC2 · JT-QA/K8 | M2 | Covered |
| C-12.R3 | Text in about 0.6 s, offline, on a mid-range phone | JT-QA-01 AC1 · T4 | M1a | **Waits on S5** |
| C-12.R4 | Names who failed | JT-SUP (d) AC1, AC2 | M1a | Covered |
| C-12.R5 | No forced update before you can dictate | PRD §3, “No surprises” | M1a | Covered |
| C-12.R6 | Works the same with a VPN on | T1, run with and without a VPN | M1a | Covered |

### C-13 · Android gets less, and little can be adjusted

| Complaint | Desktop features are missing on the phone, and many behaviours have no setting. |
|---|---|
| **Evidence** | **Moderate.** 81 Android reviews by label; 2.83★. |
| **What you experience** | You create Modes, words and snippets on the phone and share them as files. Words can appear as you speak. Select a sentence, say the change, compare, apply; this needs a language model, through your own key or, where it can run one, on the phone. Sound, vibration, theme, clean-up and other apps' audio each have their own switch. |
| **Screens** | Words · ModeEditor · BeadEdit · Notes · Settings |
| **Proof** | The [parity matrix](parity-matrix.md), row by row; T13 |
| **Milestone** | M2 |
| **Verdict** | **Reduced.** Little is left that you cannot adjust, and nothing needs a computer. But some things people have on Android today come after M2: team packs, managed settings, tablets, a place per fold posture and buying Pro tools (M3), and live sync (Later). A few are not kept, each with its reason (D7). |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-13.R1 | Every job people do with it on Android, checked row by row | Brief §18, D7 · parity matrix §2, §3 | M2 | Covered |
| C-13.R2 | Words, snippets, Modes and rules made on the phone | JT-MODE-01 AC2 · JT-DICT-01 AC1 · JT-SNIP AC1 | M1a, M2 | Covered |
| C-13.R3 | Words and snippets in and out as files | JT-DICT-04 AC1 · JT-SNIP AC5 | M2 | Covered |
| C-13.R4 | Words shown while you speak, or not | JT-SRF-02 AC1 · JT-BEAD (e) AC6. Needs an engine on the phone for that language (JT-ENG-02) | M1a, M2 | Covered |
| C-13.R5 | Play, retry, edit, share and export from History | JT-HIST (b) AC1 · JT-SYNC-02 AC2 | M2 | Covered |
| C-13.R6 | Edits selected text by voice and shows the change first | JT-EDIT-01 AC1, AC2 · JT-EDIT-04 (needs a language model) | M2 | Covered |
| C-13.R7 | Separate settings for sound, vibration, theme, clean-up and other audio | JT-BEAD (f) AC2 · JT-TXT-01 AC1 · JT-CAP-10 AC1 · brief §5.1 | M1a, M1b, M2 | Covered |
| C-13.R8 | Takes a note without another app | JT-NOTE-01 AC1 · brief §5.1, Home | M2 | Covered |

### C-14 · Battery, heat and a slower phone

| Complaint | Typing slows down, the phone warms, the battery drains. |
|---|---|
| **Evidence** | **Thin on cause.** 44 Android reviews read by hand; 2.73★. No measurement by anyone was found. |
| **What you experience** | You should notice nothing between dictations; T12 has to show it. Health shows what Just Talk used today: microphone minutes, minutes a model was loaded, and processor time. |
| **Screens** | Health |
| **Proof** | T12; spike S15 |
| **Milestone** | M1b |
| **Verdict** | **Reduced.** The one suspected cause we know of, listening to every screen change, is not used. T12 has to show the rest. Recognising speech on the phone does use battery and memory, and nobody has measured ours. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-14.R1 | No measurable typing delay | JT-REL-11 AC1 · T12 | M1b | **Waits on S15** |
| C-14.R2 | Never listens to all screen changes | JT-PRIV-10 AC1 | M1b | Covered |
| C-14.R3 | Microphone closed and processor idle between dictations | JT-CAP-01 AC1 · test strategy §7.2 | M1b | **Waits on S15** |
| C-14.R4 | A published idle limit that blocks a release | JT-REL-11 AC2 · T12 | M1b | **Waits on S15** |
| C-14.R5 | Shows today's use | JT-REL-11 AC3 | M1b | Covered |

### C-15 · Notifications that never go away

| Complaint | A standing notice that the app is “displaying over other apps”, and the app's own standing notices. |
|---|---|
| **Evidence** | **Moderate.** About 34 Android reviews by hand; ≈3★; five uninstalled over it. |
| **What you experience** | The status bar is empty unless you are speaking, or have hidden or paused the Bead. Health explains Google Play's own reminder before it first arrives. |
| **Screens** | SystemSurfaces · Health |
| **Proof** | JT-REL-03 AC1 (24 hours, no notification) |
| **Milestone** | M1b |
| **Verdict** | **Solved by design.** The Bead uses a kind of window that does not trigger Android's notice. Read in Android's source; makers' builds and Android 17 are still to be checked. Google Play's reminder is not ours to stop (§5). |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-15.R1 | No “displaying over other apps” notice | JT-SRF-01 AC2 | M1b | Covered |
| C-15.R2 | No notification while idle | JT-REL-03 AC1 · JT-SRF-05 AC4 | M1a, M1b | Covered |
| C-15.R3 | One silent notification while recording | JT-QUIET (d) AC1 · JT-SRF-05 AC4 | M1b | Covered |
| C-15.R4 | Explains Google Play's reminder in advance | JT-QUIET (d) AC4 | M1b | Covered |
| C-15.R5 | Never asks for a rating by notification | JT-QUIET (d) AC2 | M1b | Covered |

### C-16 · It rewrites what was said, and Android has no off switch

| Complaint | The text comes back rephrased, sometimes with a different meaning. |
|---|---|
| **Evidence** | **Moderate.** 19 cases by text search, 3.37★, beside 265 Android reviews that praise light editing. |
| **What you experience** | By default Just Talk deletes “um”, punctuates and makes lists. It cannot write a word you did not say. After a rewrite, Original sits beside Undo; otherwise it is under More, which also shows what was removed. Any app can be set to Word for word. |
| **Screens** | BeadFix · BeadModes · HowTidy · HistoryDetail |
| **Proof** | T10, T13; text pipeline §16.3, “Words lost, Tidy” |
| **Milestone** | M1a, M2 per app |
| **Verdict** | **Solved by design.** Rewriting happens only in a Mode you chose, and is checked before it is inserted. Rules leave rambling as it was spoken; that is the price of a tool that cannot rewrite you. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-16.R1 | An exact level | JT-TXT-01 AC3. Numbers follow the habit of the language (“three coffees”, “24 people”) unless “numbers as digits” is on; Word for word leaves them as spoken (brief §7.3) | M1a, M2 | Covered |
| C-16.R2 | By default it cannot write a word you did not say | JT-TXT (d) AC1 · T10 | M1a | Covered |
| C-16.R3 | Rejects a rewrite that changes a number, name, negation or pronoun | JT-TXT (f) AC1 | M2 | **Accepted** |
| C-16.R4 | Original always kept, one tap away, changes shown | JT-TXT-02 AC1, AC2, AC3 · JT-BEAD (e) AC5 | M1a, M1b, M2 | **Accepted** |
| C-16.R5 | Level set per app and for one dictation | JT-TXT-01 AC2 · JT-MODE-02 AC2 · T13 | M2 | Covered |
| C-16.R6 | Never answers or obeys dictated text | JT-TXT-03 AC1 | M2 | Covered |
| C-16.R7 | An update never changes the level | JT-TXT-01 AC4 · JT-MODE-01 AC3 · JT-ENG-05 AC2 | M1a, M2 | Covered |

### C-17 · Advertising, billing and support

| Complaint | Ads promised more, a trial began unasked, cancelling was hard to find, support was slow or automated. |
|---|---|
| **Evidence** | **Moderate; reviewers' accounts.** 73 Android reviews; 1.77★. The cause is not established. 17 others praise support. |
| **What you experience** | Buying, restoring and refunds sit two taps from Home. A Pro tool opens on a sample first, and there is no timed trial. “Report a problem” shows you exactly what it sends. None of your words are in it unless you add one dictation by hand; you can attach a picture too. An automated reply says that it is one, and how to reach a person. |
| **Screens** | Settings · Health |
| **Proof** | JT-SUP (a), (b) and (d) |
| **Milestone** | M1a, M1b, M3 |
| **Verdict** | **Reduced.** Billing and honesty are design choices. Answering people is work that somebody has to do, and the reply target is only proposed (D11). |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-17.R1 | The listing claims only what a test shows, limits beside the claim | Brief §14 · copy §8.4 | M1b | Covered |
| C-17.R2 | Buy, restore and refund through Google Play, two taps away | JT-SUP (a) AC1, AC4 · JT-PKG-22 | M3 | Covered |
| C-17.R3 | No trial or payment without a screen showing the total | JT-SUP (a) AC1, AC3 · JT-PKG-21 | M3 | Covered |
| C-17.R4 | Report a problem without an account; none of your words in it | JT-SUP (b) AC1, AC2; AC3 lets you add one dictation and a picture by hand | M1a | Covered |
| C-17.R5 | Published reply target, known issues and changelog | JT-SUP (c) AC1, AC2 (D11) | M1b | **Partly** |
| C-17.R6 | Automated replies are labelled | JT-SUP (c) AC2 (brief §10.5) | M1b | Covered |

### C-18 · Devices left out

| Complaint | Chromebooks, tablets, DeX and older phones are not supported. |
|---|---|
| **Evidence** | **Thin and under-counted.** About 30 Android reviews by hand; people who cannot install rarely write one. About 32% of active devices run a version older than 13. |
| **What you experience** | On an older phone you get the Just Talk keyboard, and first run says why there is no Bead. On a tablet, foldable, Chromebook or DeX the first screen says what is untested, and support is claimed only after speak, land and undo pass there. |
| **Screens** | WaysIn · Tablet · Keyboard |
| **Proof** | Spike L3 |
| **Milestone** | M1a, M3 |
| **Verdict** | **Reduced.** Older phones are served by another route. The Bead cannot exist below Android 13. Tablets, foldables, Chromebooks and DeX wait for their tests in M3. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-18.R1 | Supported devices stated in the listing and before set-up | JT-ONB-01 AC5 · JT-ONB-03 AC3 · copy §8.3 | M1a, M1b | Covered |
| C-18.R2 | Works on Android 10 to 12 | JT-SRF-02 AC1 · JT-ONB-03 AC3 | M1a | Covered |
| C-18.R3 | Needs no sensor but the microphone | Brief §13 · JT-ACC (c) AC2 | M1a, M1b | Covered |
| C-18.R4 | Tablet, foldable, DeX and ChromeOS pass before support is claimed | Brief §13 · roadmap L3 | M3 | Covered |

### C-19 · Microphone, Bluetooth and other sound

| Complaint | Headset microphones fail, music is recorded, noise spoils the result. |
|---|---|
| **Evidence** | **Thin.** About 16 Android reviews by hand; clipped first words are counted in C-04. |
| **What you experience** | A connected headset changes nothing unless you pick it. From M2, music pauses while you talk and comes back; you can choose to lower it or keep it playing. Until then music from the phone's speaker can end up in the recording. If your headset drops out, recording moves to the phone's microphone and the pill says so. If a call or another app takes the microphone, what you said is kept and one sentence says why it stopped. |
| **Screens** | BeadNeedsYou · ModeEditor · Settings |
| **Proof** | T6, T8; JT-QA/K9 |
| **Milestone** | M1a, M1b, M2 |
| **Verdict** | **Reduced.** Choice and honesty are solved. Noise is not: help for noisy places comes at M3, and the evidence that noise suppression helps is mixed. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-19.R1 | You choose the microphone; the phone's own is the default | JT-CAP-06 AC1, AC2 | M1a, M2 | Covered |
| C-19.R2 | “Starting” until a headset delivers sound | JT-CAP-02 AC3 | M1a, M1b | Covered |
| C-19.R3 | Keep playing, lower or pause other audio, then restore it | JT-CAP-10 AC1 | M2 | Covered |
| C-19.R4 | If the microphone is taken, keeps what was said and says why | JT-CAP-06 AC4 · JT-CAP-08 AC1 · JT-BEAD-02 AC4 · JT-QA/K9 | M1a, M1b | Covered |

### C-20 · Work profiles

| Complaint | The service cannot be switched on from a work profile, and nothing says so. |
|---|---|
| **Evidence** | **Thin, but certain.** Two or three reviews at 1.0★; the limit was read in Android's source. |
| **What you experience** | Installed in a work profile, Just Talk says so in place of the Bead card and sets up the keyboard instead, so that you are never sent to a switch that cannot be turned on. For the Bead and the tile, install it in your personal profile. |
| **Screens** | WaysIn · Health · Keyboard |
| **Proof** | JT-ONB-05 AC4; JT-TEAM (a). Spike S4 checks makers' own spaces only |
| **Milestone** | M1b |
| **Verdict** | **Reduced.** The limit is Android's. The dead end is designed out: from Android 11 an app can ask whether it runs in a work profile (read in source). Dictating there still means the keyboard. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-20.R1 | Detects a work-profile install and explains | JT-ONB-05 AC4 · JT-TEAM (a) AC2 | M1b | Covered |
| C-20.R2 | Works there through its keyboard | JT-TEAM (a) AC1, the keyboard, tried there in M1b · JT-REL-06 AC1 | M1b | Covered |
| C-20.R3 | Never opens a settings screen that cannot succeed | JT-ONB-05 AC4 · JT-REL-06 AC2 · F-01.X6, F-01.X7, F-01.X8 | M1b | Covered |

### C-21 · Conflicts with assistive technology

| Complaint | Set-up left one person stuck in TalkBack; the button is reported not to appear with another screen reader's braille keyboard. |
|---|---|
| **Evidence** | **Thin, but severe.** One review and one developer's report. Against that, 53 Android reviews from people it helps. |
| **What you experience** | TalkBack finds one button, “Just Talk, dictate”, and hears its state. You can start by voice, by switch or by key. Nothing disappears before you can reach it: the Just Talk keyboard, for one, stays open while an assistive service runs. If TalkBack came on during set-up, Just Talk says so and shows how to turn it off. These features are free for everyone. |
| **Screens** | WelcomeTalkBack · BeadMore · FindSwitch · PracticeTapOnly |
| **Proof** | T9 (TalkBack: within 30 seconds); spike S8 |
| **Milestone** | M1b |
| **Verdict** | **Reduced.** Designed for it, but the research tested no assistive technology. If S8 shows TalkBack cannot reach the Bead, the keyboard and an external key become the way in. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-21.R1 | Set up and used with TalkBack, Switch Access and Voice Access | JT-ACC (d) AC1, AC3 · T9 | M1b | **Waits on S8** |
| C-21.R2 | One labelled, clickable control with its state | JT-ACC (b) AC1 | M1b | Covered |
| C-21.R3 | Works beside another screen reader or braille keyboard; keeps their speech out | JT-CAP-10 AC3 · accessibility §13 | M1b | **Waits on S8** |
| C-21.R4 | Never leads into TalkBack, and shows the way out | JT-ONB-05 AC1, AC6 · accessibility §10 | M1b | Covered |
| C-21.R5 | No control exists only for a limited time | JT-ACC (c) AC1 · JT-SRF-02 AC2 (Undo on the Just Talk keyboard ends when it hands back, which it does not do by itself while an assistive service runs) | M1b | Covered |
| C-21.R6 | Hands-free, switch and key control are free | JT-PKG-05 (brief §15) | M1b | Covered |

### C-22 · Look-alike apps

| Complaint | People install a similar-named app, and may grant it accessibility access. |
|---|---|
| **Evidence** | **Thin.** Two reviews and the vendor's own warning page. |
| **What you experience** | One official page lists the genuine links, the package id and the signing fingerprint. Pro and about and the store listing repeat them, so you can check before you install or grant access. |
| **Screens** | Settings |
| **Proof** | Spike S13 |
| **Milestone** | M1b |
| **Verdict** | **Reduced.** Nobody can stop others publishing copies. We can make the real one easy to recognise, and that helps only people who check. |

| Requirement | The ledger asks | Answered and proven by | When | Status |
|---|---|---|---|---|
| C-22.R1 | A cleared, distinctive name and icon | Decision D0 · spike S13 | M1b | **Waits on S13** |
| C-22.R2 | Official links and signing fingerprint in one place | JT-SUP (c) AC4 (brief §10.5) | M1b | Covered |
| C-22.R3 | Never uses another product's name in the listing | Brief §14 · copy §9, check 16 | M1b | Covered |

## 4. Requirements with a gap

These are the requirements that are not simply covered. † marks a value to be tuned.

### Accepted

The ledger's wording stays as it is. The design misses these targets on purpose.

| Requirement | What is done instead | Why |
|---|---|---|
| C-04.R4 | Silence and background noise must give no text. Music, with and without singing, is measured and the result published, but it does not stop a release. | A detector that keeps whispers may also let singing through. |
| C-04.R7 | Three taps fix a word: More, the word, the correction. A fourth keeps the fix. Marks appear only where S14 passes. | Two taps would need a second passing element after a dictation, and one is the limit (brief §10.4). |
| C-06.R3 | The default set-up meets it, for password boxes that the app masks. Two features you can switch on read more: names visible near the text box, and a website's address for website rules. | They spell names right and pick a Mode by site. Both are off by default, and every read is in the Access log. |
| C-09.R5 | The keyboard, Notes and dictation inside the app go on working. In Bank mode a tap on the tile opens the way back instead of dictating. | With the Bead off, bringing it back is what the tile is most needed for. |
| C-09.R7 | One South African bank is reported to look for the app being installed. Just Talk says so before the Bead is switched on. | Bank mode switches the service off. It cannot hide that the app is there. |
| C-10.R3 | M1b offers “In this app” on the Hide sheet, which lasts until you bring the Bead back there. From M2 the app's own page offers shown, tab or never. | The full choice needs App Rules. “Always” is not offered, because the Bead shows only beside a text box. |
| C-10.R7 | A drag never records if the finger moves within about 100 ms. A finger that rests first opens the microphone. If nothing is said, the session cancels itself after 8 s and a 3 s † countdown. | Waiting longer would cost first words. The M1b test counts unwanted starts. |
| C-11.R3 | The tile and a key start a dictation. No notification does. | It would have to stand in the status bar all day, which C-15.R2 forbids. |
| C-16.R3 | Met for Rewrite in the six languages with word lists. In any other the Guard checks length, numbers, names and script only, and the language table says so. In Translate and in Modes made to rewrite on purpose, a changed number or name is typed and marked doubtful, and pronouns are not checked. | Negations and pronouns need a word list for each language. Rewrite is still offered there with your key, and Original stays one tap away. A translation changes words by design. |
| C-16.R4 | One tap after a Rewrite or Custom Mode. After Tidy or Exact, two: More, then Original. Once the Just Talk keyboard has handed back, it is in History. | The strip stays small, and Tidy and Exact cannot write a word you did not say. |

### Partly covered

| Requirement | What is missing | What would close it | Where |
|---|---|---|---|
| C-07.R7 | One purchase is planned. Its price and the regional prices are a hypothesis. | The owner decides D2. | D2 |
| C-17.R5 | The tracker, known issues and changelog are written. The reply target, a person within three working days, is only proposed. | The owner confirms the number. | D11 |

### Waiting on a spike

Everything the Bead does also waits on S1, Google Play's answer on the accessibility service; it is not repeated here. The fallbacks come from the roadmap (§4) and the specifications.

| Requirement | Spike | What people get if it fails |
|---|---|---|
| C-01.R5 | S2 | In that app the text goes in by paste, which replaces what you had copied, or is *Kept* with the badge shown first. |
| C-01.R8 | S2 | In an app that gives no sign, only the first part of a very long text goes in. The rest is *Kept*, and the Bead says which part arrived. |
| C-02.R1 | S5 | T7 is restated. In a language the starter model lacks, a download comes first in any case (JT-ONB-02). |
| C-04.R2 | S3 | The owner resets T6, or a small capture screen opens first on that phone. The 150 ms counts from the Bead's response, about 100 ms after the touch. |
| C-04.R6 | S7 | The word is corrected after recognition, not heard better, and only if the misheard form is known. |
| C-05.R1 | S4 | M1b is not released. |
| C-05.R2 | S4 | The maker is named as a public exception to T11, and the app says so when opened. |
| C-05.R3 | S4 | The tile or the keyboard no longer gives the warning on that maker's phones. With Android's shortcut set up, we cannot tell your own press from the phone switching us off, so that notice is silent. |
| C-08.R2 | S5 | The default engine picks the language itself and can still write another one; it is run again or marked. |
| C-09.R1 | S4, S10 | The way back is a guided trip through Settings on that maker's phones. |
| C-09.R2 | S10 | The promise of “one tap” in the brief changes. |
| C-10.R2 | S16 | The Bead waits as a tab in that app. Where an app does not say where its parts are, nothing is promised. |
| C-11.R1 | S9 | A “Back to ‹keyboard›” key instead of an automatic return. |
| C-11.R4 | S2 | On that maker's phones the Bead hands over to the Just Talk keyboard, or set-up leads with the keyboard. |
| C-11.R5 | S1, S8 | If a phone maker's consent screen describes the keys in alarming words, they move to M2. If Voice Access cannot share the microphone, Health states the limit. |
| C-12.R3 | S5 | The owner accepts the measured time, or changes the default model for that class of phone. |
| C-14.R1, R3, R4 | S15 | Models load only at the press, and the first words can take longer. If typing still slows, event types are removed. |
| C-21.R1 | S8 | For screen-reader users the external key, tile and keyboard become the way in; T9 changes. |
| C-21.R3 | S8 | Listed as a known issue. A third-party screen reader is tested only “if to hand”. |
| C-22.R1 | S13 | Rename, or change the icon. Every string that carries the name changes too. |

## 5. What we cannot fix

These limits belong to Android, phone makers, banks, Google Play, or speech recognition as it is today. Every dictation app built this way meets them. S numbers are the spikes that will say how often.

### Android

| The limit | What Just Talk does about it | Standing |
|---|---|---|
| A force stop switches our accessibility service off, and no app can switch itself back on. | The app says so when you next open it. Two steps bring it back. Whether the volume-key shortcut still works after a force stop is an S4 question. | Read in source; makers' phones S4 |
| After a force stop nothing of ours runs, so there is no instant notice. | The app's first screen says it, unless you said you do not need the Bead; tile and keyboard where Android still runs them. Android 15 and later also disable widgets. | Read in source; widgets from vendor pages; S4 |
| Android's insert call reports nothing back. Terminals, some web pages and self-drawn text boxes may never confirm. | *Check it*, one copy only, and you decide. | Read in source; how often, S2 |
| The Bead cannot put back what you had copied, if the clipboard had to be used. | It is announced. You can forbid it, and the text is then *Kept*. | Read in source |
| The way the Bead types exists only from Android 13. | Keyboard, tile and app on Android 10 to 12. | Read in source |
| No Bead and no tile in a work profile; no Bead where an administrator blocks it, or under Android 17's Advanced Protection. | Said before set-up; the keyboard instead. | Work profile: read in source. Advanced Protection: read in a 17-based source, behind a flag; shipped phones S4 |
| Just Talk cannot detect that your screen is being shared. | A “Presenting” rule hides the Bead in meeting apps, and when another display is connected until you say it is your own. | Brief §6.4 |
| Android gives an app no figure for its share of the battery. | Health shows minutes and processor time. | Brief §10.2 |

### Phone makers

| The limit | What Just Talk does about it | Standing |
|---|---|---|
| Some battery managers stop apps, and on some phones a swipe from Recents may count as a force stop. | A card for your phone's settings after the first success: for Samsung, Xiaomi, Oppo and OnePlus in M1b, for vivo and Honor once tested on one, and Android's own battery step for any other. A maker that defeats it is named publicly (T11). | Reported; S4 |
| A phone may refuse to start the microphone from the Bead. | A small capture screen opens straight away, the first time too, and Health names the phone. | Inferred from source; S3 |
| Gboard and Samsung Keyboard do not hand over to another voice keyboard. | You switch keyboards; two taps is the target. From the tile it is three, or two if you set the tile to open the keyboard picker. | One secondary source; S9 |

### Bank apps' own rules

| The limit | What Just Talk does about it | Standing |
|---|---|---|
| Some banks refuse to run while any unfamiliar accessibility service is on. Hiding the Bead, excluding the app or a work profile changes nothing they see. | Bank mode. | The check: read in source. Which banks: reports; S10 |
| A few banks object to an unfamiliar keyboard, some even when it is only enabled. | Said beforehand. You would have to switch the keyboard off too. | Reports; S10 |
| One payment app in India is reported to stay blocked until the phone restarts. | Said beforehand. | Reports; S10 |
| One South African bank is reported to look for the app being installed. | None. Uninstalling may be the only way, and we say so. | Inferred from reviews; S10 |

### Google Play

| The limit | What Just Talk does about it | Standing |
|---|---|---|
| Google Play reminds people now and then which apps have accessibility access. | Health explains it first. No app can turn it off. | Vendor extract |
| Google Play decides whether the accessibility service is accepted at all. | The keyboard stands without it. M1b waits for the pre-flight. | Policy seen only as extracts; S1 |
| Anyone can publish a similar-looking app. | Our own name and icon, and one official page with the genuine links. | Reviews |

### Sound and speech

| The limit | What Just Talk does about it | Standing |
|---|---|---|
| A wireless microphone takes about a second to open. | The phone's own is the default; otherwise “Starting…”. | An estimate; S3 |
| Engines on the phone do worse in noise and in some languages, and none is proven on mixed speech. | The language table says which. Add your own key, or use the phone's recogniser if its spike passes (M2). | Other people's tests; S5 |
| Rules cannot follow a rambling change of mind. | Left as spoken, with *Try another Mode › Clear* offered (M2). | One published evaluation |

## 6. What people love and we must keep

| # | Loved | Kept by | Proof | Milestone | Risk |
|---|---|---|---|---|---|
| L-01 | Accuracy when it is good | JT-QA-02: a loss is published and first run says so; from M2 the losing engine is not the default there | T8 | M1a | Unmeasured. The biggest risk on this list |
| L-02 | Works in any text box, replies and address bars included | JT-BEAD-03, JT-MODE-06, JT-INS-04 | T3 | M1b | Search and address bars show the tab, which also starts with one tap. How often they and notification replies take the text is an S2 question |
| L-03 | Time saved | JT-QA-01 for speed; JT-STAT shows your own figure | T4 | M1a, M2 | 0.6 s is a target the spike may reset |
| L-04 | Light clean-up | JT-TXT (d): Tidy is the default | T10 | M1a | “Actually, make that three” is meant to work and is unmeasured (S6); in the one published evaluation rules fixed none. Rambling stays |
| L-05 | My own keyboard stays | JT-SRF-01; the Just Talk keyboard is optional and hands back | JT-SRF-01 AC3 | M1b | The keyboard's hand-back waits on S9 |
| L-06 | One small control that both taps and holds | JT-BEAD-01 | T9 | M1b | — |
| L-07 | Many languages, sometimes mixed | JT-LANG-01 to JT-LANG-04 | T8 | M2 | At risk. Clean-up covers six languages by M2, and many languages need a key |
| L-08 | Better than the phone's built-in dictation | JT-QA-01: Gboard is one of the rivals in every run | T8 | M1a | Unmeasured |
| L-09 | A real help to people who find typing hard | JT-ACC, JT-SRF-06; free for everyone (D12) | T9 | M1b | Depends on S8 |
| L-10 | Getting words back when something fails | JT-CAP-03, JT-HIST, JT-MODE-03 | T2 | M1a, M2 | — |
| L-11 | Picks up quiet speech | JT-CAP-05; *Quiet voice* (JT-CAP-07) at M3 | T8 | M1a, M3 | Whispered clips are in the test from the start |
| L-12 | Names, and tone that suits the app | JT-DICT-05, JT-MODE-02 | T8, T13 | M2 | Tone per app is offered once, not switched on |
| L-13 | Words and snippets follow you between devices | JT-SYNC-01, JT-SYNC-02, JT-DICT-04 | JT-SYNC-02 AC1 | M2 | At risk. By backup or file only; live sync (JT-SYNC-03) is Later |
| L-14 | The button's size and opacity can be changed | JT-STU: 28 to 96 dp, 20 to 100% | JT-STU AC3 | M1b | — |
