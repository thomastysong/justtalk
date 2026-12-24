# From the preview to the design

**Status:** follows the [design brief](../00-design-brief.md), revision 4. Compares it with the preview app, version 0.1.0, at commit bd1d83c. The code was read in full. Its 40 checks and the text examples below were run on a desktop; nothing was run on a phone or a virtual device.

**Read this if you are…**

- the owner, and want to know what exists, what differs and what to decide (parts 1 and 4);
- building next, and need the defects and the order of work (parts 5 and 6);
- testing, and need to know what the automatic checks prove (parts 2 and 7).

Where the two differ, neither is wrong: the brief says what the finished product does, and part 4 says what to do until then. § always means a section of the brief. S and L numbers are spikes in the [roadmap](roadmap.md), T numbers the release tests in §2.1, and D numbers the owner's decisions in §17.

## 1. Where the preview stands

| | Today |
|---|---|
| **P1** It hears you right | Not measured. Words come from the phone's own recogniser. No quality bar, and no marking of doubtful words. |
| **P2** It lands, and you can see it | Half. Text is typed straight into the box, once, never through the clipboard. No confirmation and no Undo. |
| **P3** It only changes what you allow | Good base: rules only, original one tap away. But the default English rules damage everyday sentences (F4, F11), so T10 would fail. |
| **P4** It is yours, and you can check | Strong on "yours": no account, no internet permission, encrypted text. Nothing yet to check it with. |
| **P5** It is there, or tells you why | Weak. The app shows its state, but the button does not return after a restart and no stop is explained. |
| **P6** It bends | Some: style, language, review and history per app; size, side, colour, icon and opacity. No Modes, bindings or export. |
| **M1a** | Works: in-app dictation, language choice, Theme. Partly: History, dictionary, English clean-up, deleting everything, a table of where data goes. Missing: keyboard, practice box, own capture and journal, the phone's microphone as the default, own engine, settings registry, problem report, privacy policy, licences screen, billing boundary. |
| **M1b** | Works: floating button, tap, hold and drag, one way of inserting, size, side, opacity. Partly: first run, apps hidden for privacy (part 4, row 9), "When idle" (it shrinks after 5 seconds; there is no Tab, and Stay is not the default). Missing: confirmed results, Undo, tile, notification actions, app shortcuts, hardware keys, Bank mode, the "Presenting" rule, handling of a lost microphone, Receipt, Access log, official page, compatibility page, most of Health. |
| **Release tests** | None of T1–T13 has been run. |
| **In short** | Furthest ahead on typing into other apps, which the brief treats as a risk. Furthest behind on saving speech first, which is where the brief starts. |

## 2. What the preview already proves

### 2.1 Proven on a virtual device

| Result | Evidence |
|---|---|
| Text typed through Android's accessibility input connection reaches a separate app exactly once. No "Display over other apps" permission is needed. | `app/src/androidTest/java/dev/justtalk/Smoke.java:157-172` |
| Nothing is typed before Insert is pressed. Removing the app from the list hides the button. | `app/src/androidTest/java/dev/justtalk/Smoke.java:168, 173-174` |
| A test can run beside the real accessibility service. The research records two projects where this failed ([research 14](../research/14-addendum-insertion-verification-and-app-compat.md), design implication 12). Here the test starts first and the service is switched on afterwards. | `checks/emulator.sh:14-23` |
| The microphone service starts from the visible app on Android 15. | `app/src/androidTest/java/dev/justtalk/Smoke.java:150-156` |
| Dictionary and History survive saving and are not readable in storage. | `app/src/androidTest/java/dev/justtalk/Smoke.java:77-88` |
| 40 text and insertion-safety checks pass without a phone. | `checks/Checks.java:11-58` |

**Limits of that evidence**

- **One virtual device:** plain Android 15, no phone maker's software (`.github/workflows/android.yml:41-43`).
- **No speech.** A stand-in recogniser always returns the same sentence (`fixture/src/main/java/dev/justtalk/fixture/CannedSpeech.java:17`). The test also switches the app to "Android default" (`app/src/androidTest/java/dev/justtalk/Smoke.java:151`), so the on-device setting people start with has never run there.
- **One editor:** a standard Android text box (`fixture/src/main/java/dev/justtalk/fixture/Editor.java:17`).
- **No touches.** The test presses buttons in code (`app/src/androidTest/java/dev/justtalk/Smoke.java:160`), so tap, hold and drag are untested.
- **An earlier commit.** The recorded pass is for d87eeba (`docs/ACCEPTANCE.md:7`); bd1d83c, the commit compared here, adds only documents to it. Before anything else, get a pass on the main branch as it is now. Start the workflow by hand if no push or pull request has started it, because a push of documents alone does not.

### 2.2 Ideas to carry over

| Preview idea | Where | What becomes of it |
|---|---|---|
| A sample that shows the clean-up before any permission | `app/src/main/java/dev/justtalk/MainActivity.java:248-251` | The brief now shows one on the first screen, before anything is asked for (JT-ONB-01). It is worth having in the Tidy settings too |
| A microphone on the first screen that makes a real note | `app/src/main/java/dev/justtalk/MainActivity.java:148-155` | The brief now has it on Home as the button "Dictate a note"; the note stays in History until Notes ship (§5.1) |
| Keep talking before inserting | `app/src/main/java/dev/justtalk/BubbleService.java:314` | The brief now has *Keep talking* on the review step, "Ready to insert", and under More on the *Kept* card (§6.5) |
| Swap original and cleaned text on a panel that names the target app | `app/src/main/java/dev/justtalk/BubbleService.java:301, 311-313` | The brief now has both on "Ready to insert" (§6.5) |
| One page per app, with a switch that keeps the app out of History | `app/src/main/java/dev/justtalk/Options.java:235-251` | The brief now gives every app one page, with "Do not keep History here" (§8) |
| A snippet needs the whole utterance, so a signature cannot appear mid-sentence | `app/src/main/java/dev/justtalk/Format.java:65-68` | The brief's rule is now slightly wider: the whole take, or a cue set off by pauses (JT-SNIP) |
| No accessibility events and no window content requested | `app/src/main/res/xml/typing.xml:1-8` | The brief still asks for a few events (JT-PRIV-10). Step 7 shows whether they are needed |
| A one-use insertion ticket that a focus or cursor change cancels | `app/src/main/java/dev/justtalk/Guard.java:20-34` | Reuse the class and its checks |
| Settings on every tab, Copy on every History row, a System, Light or Dark choice, two columns on wide screens | `app/src/main/java/dev/justtalk/Kit.java:193`; `app/src/main/java/dev/justtalk/MainActivity.java:123-128, 319`; `app/src/main/java/dev/justtalk/Options.java:326-327` | The brief now has all four (§5.1, JT-HIST) |

## 3. Feature status

All 148 IDs in the brief: **8 Built, 42 Partly, 16 Different choice, 81 Not built,** and JT-SRF-11, which is retired. "Partly" means at least one named part works. "Different choice" means the preview does something else on purpose (part 4).

IDs are shortened: in the SRF row, 05 is JT-SRF-05. "Group" is the ID without a number, such as JT-CAP.

| Area | Built | Partly: what works | Different choice | Not built |
|---|---|---|---|---|
| **SRF** Ways in | 01 floating control | 05 notification: open and turn off only | – | 02 keyboard; 03 tile; 04 widget, app shortcuts; 06 hardware keys; 07 share target; 08 selection menu; 09 system recogniser; 10 live update; 12 automation |
| **ONB** First run | – | Group; 01 clean-up example, then dictation in the app with one permission; 02 language preset from the phone; 03 staged permissions, no keyboard stage; 06 disclosure before accessibility access | – | 04 practice; 05 trap guards; 07 optional steps |
| **BEAD** Floating control | – | 04 one saved place | 01 reading a touch; 02 session manners; 03 where it shows | 05 learning labels |
| **CAP** Capture | – | 02 says "Starting…", early words not kept; 08 plain reasons | Group: the phone's recogniser records; 01 standing session; 04 five-minute stop; 09 Cancel discards | 03 journal; 05 pause detection; 06 microphone picker; 07 quiet voice; 10 other audio |
| **ENG** Engines | 04 recogniser runs outside the app | – | Group: phone's recogniser only; 02 reports failure, no fallback | 01 engine interface; 03 model manager; 05 pinned versions; 06 own keys; 07 early connection; 08 chains; 09 own model file |
| **TXT** Text stages | 03 never obeys speech | Group: some Tidy rules, English; 01 style per app; 02 original kept, no diff | – | 04 model skipped for short text (there is no model) |
| **INS** Insertion | 05 clipboard untouched; 09 never twice | Group: one method; 01 reports only "kept"; 03 at the cursor, refuses a selection | 02 focus change ends the session | 04 app profiles; 06 Undo; 07 live text in a keyboard, live typing; 08 warn first; 10 terminals |
| **MODE** Modes | – | Group: six styles; 02 per app only; 05 Talk works unset; 06 fixed text-box rules; 07 two levels | – | 01 own Modes; 03 try another; 04 files; 08 learned rules |
| **DICT** Dictionary | – | Group: 300 entries; 01 replacements only; 02 two layers of three | – | 03 learning; 04 import, export; 05 teach from text |
| **SNIP** Snippets | – | Group: plain text, whole utterance | – | – |
| **LANG** Languages | – | Group: one at a time, per app | – | 01 my languages; 02 coverage table; 03 script; 04 mixed; 05 translate; 06 interface languages (English only) |
| **CTX** What is read | – | – | Group: almost nothing | – |
| **HIST** History | – | Group: text, search, copy, share | – | – |
| **NOTE** Notes | – | Group: dictations made on Talk; 02 through History | – | 01 card; 03 apply a Mode; 04 long capture |
| **STAT** Stats | – | Group: seven days of counts | – | – |
| **SYNC** Backup | – | – | 01 backup off | Group; 02 one-file export; 03 live sync; 04 scheduled export |
| **PRIV** Privacy | 01 no account; 02 on-device default; 05 no analytics | Group; 06 encrypted, no export; 07 warns about the provider; 08 hides, still connected; 09 accessibility only; 11 a table by kind of data, not by destination; 12 prose, no table | 10 no events at all | 03 Receipt; 04 Access log |
| **REL** Reliability | – | Group; 01 connection check; 04 shown in the app only | 03 standing service; 10 no return after a restart | 02 cause of a stop; 05 survives a kill; 06 Advanced Protection; 07 "switched off" notice; 08 prevention card; 09 Bank mode; 11 idle budget |
| **ACC** Accessibility | – | Group: large targets, labels, no hold-only path | – | – |
| **QUIET** Quiet | – | – | Group: review first | – |
| **SUP** Support | – | Group: plain error messages | – | – |
| **QA** Quality bar | – | – | – | Group; 01; 02; 03 |
| **FIX** Fix it once | – | – | – | Group; 01; 02; 03 |
| **EDIT** Edit by voice, Ask | – | – | – | Group; 01; 02; 03; 04; 05; 06 |
| **TEAM** Work and teams | – | – | – | Group |
| **STU** Look, bindings, sharing, settings | – | 01 colour, icon, size and opacity, no skin files | – | 04 bindings; 09 sharing; 10 restore points; 11 settings registry |
| **AUTO** Automation | – | – | – | Group |

## 4. Where the two chose differently

| # | Preview, and why | Design, and why | Recommendation | Owner? |
|---|---|---|---|---|
| **1 Review before inserting** | On, because people complained of changed wording (`docs/PRODUCT.md:16`; `app/src/main/java/dev/justtalk/BubbleService.java:205`). There is also no Undo to fall back on. | Off. Faster and quieter, with Undo one tap away (§10.4). | The brief now says the same: on until confirmation and Undo work (step 13). Then off, with a switch per app; the finished review step, "Ready to insert", comes with M2 (§16). It waits for Insert, except where press send is in force: there a visible countdown may finish it (§10.4). | **Yes,** D22 |
| **2 Where it shows** | Only in apps you choose, because people disliked a button in the wrong apps (`docs/PRODUCT.md:14`; `app/src/main/java/dev/justtalk/Store.java:38`). | Everywhere, so it works with no set-up. "Only in apps I choose" is an option: a plain list of apps in M1b, taken over by App Rules in M2 (§6.4). | The brief now says: chosen apps until step 13, then ask once at set-up, with Everywhere as the default. Show the choices side by side. | **Yes,** D22: which is preselected |
| **3 Between dictations** | You start a session and a notification stays. Starting from the visible app avoids Android's background limits, so the button does not come back by itself after a restart (`docs/ARCHITECTURE.md:24, 28`; `app/src/main/java/dev/justtalk/Session.java:27-33`). | No standing notice. The button opens the microphone each time (JT-CAP-01, JT-REL-03). | Keep it until step 8 and tests on phones pass. Then drop it (step 20). For a phone that still refuses, the brief now says: the button opens a small capture screen straight away, the first time too; the dictation may end in "Insert here?", and Health names the phone (§13). Where S3 clears it, a transparent start can take the place of that screen. | No: evidence decides |
| **4 Proof of landing** | Asks for no events, to keep access narrow, so a sent text is only "Requested" (`app/src/main/java/dev/justtalk/BubbleService.java:361`). | Asks for a few, because a text-changed event is one of the two proofs it accepts; the other is a separate read of the screen (JT-PRIV-10, JT-INS-01). | The brief now names a candidate: the cursor-moved signal, which the preview already receives (`app/src/main/java/dev/justtalk/BubbleService.java:69`). Step 7 compares the two. The research suggests the same test and found no project that relies on that signal ([research 14](../research/14-addendum-insertion-verification-and-app-compat.md)). If it is as reliable, keep the narrower access. | No: evidence decides |
| **5 Focus changes while you talk** | Stops and keeps a draft, so text cannot land in the wrong place (`app/src/main/java/dev/justtalk/BubbleService.java:63-76`). | Carries on and asks "Insert here?", so a thought is not cut off. Only a password box taking focus, another display, or an app where a privacy rule or the "Presenting" rule hides the Bead pauses it (JT-BEAD-02, JT-INS-02). | The brief now combines them: the listening goes on, and nothing is written elsewhere without asking (step 14). | No |
| **6 Cancel** | The words are gone at once (`docs/PRODUCT.md:23`; `app/src/main/java/dev/justtalk/BubbleService.java:386`). No reason is written down; it is simple and private. | Recoverable for 24 hours, because slips happen (JT-CAP-09). | The brief now chooses the design's for the finished product. It arrives with step 17. "Keep nothing" deletes at once and says so. | **Yes,** D22 |
| **7 Speech engine** | Android's own recogniser: nothing to ship, no audio handled. It never switches engine by itself, so nothing goes online unasked (`app/src/main/java/dev/justtalk/Voice.java:39-46`; `docs/ARCHITECTURE.md:29`). | A bundled engine: known quality on every phone, and audio saved first (§7.2). | The design's. The phone's recogniser becomes a named option in M2 if its spike (L6) passes, but not in the offline edition or with "offline only" on, because another app does the work (§7.2). The preview's own plan also adds an engine (`docs/PRODUCT.md:44`). In one published one-phone test, the recogniser's English errors rose from 9.7% to 27.1% in noise ([research 09](../research/09-speech-ai-stack.md)). | No |
| **8 Five-minute stop** | A safety stop for each segment (`app/src/main/java/dev/justtalk/Voice.java:60`; `docs/PRODUCT.md:37`). | No limit, because lost long dictations are a leading complaint (JT-CAP-04). | Say "Stopped at 5 minutes" now. Remove it with own capture (step 17). | No |
| **9 Finance and password apps** | Blocked by words in the app's package name, to keep the button out of them (`app/src/main/java/dev/justtalk/Guard.java:8-13`). This also blocks a name containing "foodbank" or "purchase", and misses a bank whose name has none of the words. | Also hidden by default in the banking, payment and password-manager apps on our published list, for privacy. The accessibility service reads and types nothing there, and History keeps nothing from there. A dictation started there from the tile or a key ends *Kept*, with Copy, and says why. The Just Talk keyboard, if you choose it there, works as in any app. This ships with the first Bead (M1b); from M2 you can change it per app, and showing the Bead there again asks first. Bank mode as well, because some banks refuse to run while any accessibility service is on, shown or hidden (§6.4). | Both: they solve different problems. Put a tested list first and keep the word match as a guess that the user can then overrule. Show hidden apps with the reason; today they are left out of the list. | No |
| **10 Reading near the cursor** | One character each side, per app, off by default (`app/src/main/java/dev/justtalk/Options.java:244`). | Up to 40 characters each side, for spacing and capitals, to confirm that text arrived, and to prove the text box unchanged before Undo or before saying *Kept*. Undo, Original, Try another Mode and a fix also read back the text Just Talk typed. It looks at the whole text box once for a write if the app gives no sign that text arrived, before and after filling an empty box in one step, and once for Insert again: Android hands over all of it, and everything but those characters is dropped at once. A selection you replace is held for Undo until the next dictation has an outcome. On by default, and can be turned off (Landing check, §9). Reading names near the text box is a separate switch, *Names on this phone*, which comes with M2 (JT-ONB-07). | The brief now says: the preview's until step 13, then the design's, and the disclosure says all of it. Do first what reads nothing: like the brief, start from where our own last insertion ended (§7.3, F10). | **Yes,** D22 |
| **11 What is kept** | Up to 100 entries for seven days, text only, no backup: little to leak (`app/src/main/java/dev/justtalk/Store.java:114-124`; `app/src/main/AndroidManifest.xml:16`). | Text until deleted, audio for seven days, settings and words backed up, so little vanishes. Deleted entries wait 24 hours in Recently deleted. History joins the backup only if you ask (JT-HIST, JT-SYNC-01). | The brief now says: the preview's until step 13, then the design's. Keep the preview's shorter choices as options. | **Yes,** D22 |
| **12 Names** | Bubble, Verbatim, styles: plain words people know. Verbatim also skips the dictionary, snippets and spoken commands (`app/src/main/java/dev/justtalk/Format.java:43`). | Bead, Exact, Modes: names of its own (§3, §14). Exact keeps every word and writes numbers the way the language usually does ("three coffees", "24 people") unless "numbers as digits" is on. Word for word, the Mode built on it, turns the whole Formatter off, so numbers stay as spoken. Both still run those three, each with a switch. | Bead, Exact, Modes. Under Exact, say in one line what still applies. | No: §3 settles it |
| **13 Orange** | The brand colour: resting button, tabs, switches (`app/src/main/java/dev/justtalk/Kit.java:73, 113, 205`). You can swap it for five others (`app/src/main/java/dev/justtalk/Art.java:13`). The listening strip is mostly dark. | Only while the microphone is open, so you can tell at a glance (§6.1, §12). | The design's rule. The two oranges are nearly identical, so the warmth stays. Dark switches also fix weak contrast: orange on white is 2.9:1. | No: the rule holds in every skin (§11.3). D5 only picks the default skin |
| **14 Paper and wave mark** | Warm off-white. Five sound bars are the icon, header and default button (`app/src/main/res/drawable/launcher.xml:4-5`; `app/src/main/java/dev/justtalk/Art.java:45-48`). | Neutral off-white, and no sound-bar mark (§12, §14). | Default to the microphone glyph now, and change the mark before any listing. The ribbons on Talk can stay if coloured only while listening. | **Yes,** D0: no logo work before the name is cleared |
| **15 Application id** | `dev.justtalk`, the working name (`app/build.gradle:4, 8`). | No product name in the id until the name is cleared (§13, D0). | The brief now says: change it now, as the first step (step 0). A later change makes it a different app: people lose their data and must grant access again. Today it costs little, because builds signed with different test keys cannot update each other anyway (`README.md:32`). | **Yes, now:** D0 |
| **16 Code and Android versions** | Java, no libraries, Android 13 and later, target version 35: small and quick to build (`docs/ARCHITECTURE.md:5`; `app/build.gradle:9-10`). | Kotlin, Compose, many modules; the app from Android 10; target version 36 for M1a, then 37 (§13). | Write new parts as Kotlin modules beside the app. Lower the minimum when the keyboard arrives (step 19). Raise the target in step 12. | No |
| **17 When the microphone opens** | After a tap, or 320 ms into a hold, so standby never listens (`app/src/main/java/dev/justtalk/BubbleService.java:159, 179`). | About 100 ms into a press, so first words are kept (JT-BEAD-01). | The design's, once Just Talk records for itself. A drag that starts sooner still never opens it; a finger that rests before dragging does. | No |
| **18 Internet permission** | None, so the app itself cannot send anything over the internet (`app/src/main/AndroidManifest.xml:2-5`; `README.md:49`). | The main edition has it, for model downloads and your own keys. A separate offline edition does not (JT-PRIV-02, D9). | Stay without it until a step needs it: step 18, if the larger model comes from the public mirror and not through Google Play (JT-ENG-03). Android shows no prompt when it is added, so tell people. | No: D9 covers it |

Seven rows need the owner. Rows 1, 2, 6, 10 and 11 are the five defaults of decision D22: the brief gives the finished product's answer, and the preview's stricter choices are right until confirmation and Undo work. Rows 14 and 15 belong to D0. Row 15 comes first, because once builds can update in place (step 12) it gets costlier with every install. One more decision shapes the work in part 6: the test and launch markets (D23).

## 5. Defects to fix first

F1–F6 come first: they lose words, change meaning or leave the app. All were found by reading the code. The text examples in F4, F10, F11, F12 and F16 were run; the rest has not been reproduced on a device. "Confirm" marks the two that depend most on how Android behaves.

| # | Trigger and result | Where | Smallest fix |
|---|---|---|---|
| **F1** | On Talk, hold the microphone and let the thumb drift slightly up or down (about 8 dp) while the page can scroll. The dictation is discarded without a word. | `app/src/main/java/dev/justtalk/MainActivity.java:202-205`; `app/src/main/java/dev/justtalk/Kit.java:195-198` | When the hold starts, tell the page not to take over the touch. If the touch is still interrupted, carry on hands-free instead of cancelling, as JT-BEAD-01 says. |
| **F2** | Dock the button left, tap to start, then tap the same spot to finish. Cancel is there, and the words are gone. A right-to-left phone language does the same on the right. | `app/src/main/java/dev/justtalk/BubbleService.java:134, 254, 283, 386` | Set the strip's direction from the docked side, so Finish is under the thumb. What Cancel keeps is row 6 of part 4. |
| **F3** | Hold, say a sentence, pause, keep talking. The recogniser usually stops at a pause, even with the finger still down, and the rest is not heard. The documents already warn that Android may stop at a pause (`docs/PRODUCT.md:37`). | `app/src/main/java/dev/justtalk/BubbleService.java:230-238`; `app/src/main/java/dev/justtalk/Voice.java:113, 123-128` | While the finger is down, keep the text and start another segment. Words in the gap may still be lost, so also try Android's segmented session. |
| **F4** | Say "period", "colon", "comma" or "new line" as ordinary words. "She missed her period this month" becomes "She missed her. this month." "He has colon cancer" becomes "He has: cancer." The documents advise switching the rule off when you talk about punctuation (`docs/PRODUCT.md:25`), but these sentences do not. | `app/src/main/java/dev/justtalk/Format.java:26-30, 51-55` | The brief now sets the rule: a command never fires inside a sentence that needs the word (§7.3). Do not convert after words such as "a", "the" or "her", or before "of". Keep a short exception list for the rest, such as "colon cancer". The preview's code sees no pauses, so the other half of the rule, a pause on at least one side, waits for step 18. |
| **F5** | Press Back in Allowed apps. You probably leave the app instead of going back a page, because the handler is registered without its manifest switch. Confirm. | `app/src/main/java/dev/justtalk/MainActivity.java:40`; `app/src/main/AndroidManifest.xml:15-19` | Add `android:enableOnBackInvokedCallback="true"`, together with F6. |
| **F6** | While Talk is listening, tap the Talk tab or change style, language or engine. The words are discarded. | `app/src/main/java/dev/justtalk/MainActivity.java:69, 73-77`; `app/src/main/java/dev/justtalk/Options.java:19-21` | Save whenever a dictation is running, not only when the page changes. Make Back use the same path. |
| **F7** | Rotate, lock the phone or change text box while dictating. The strip vanishes and nothing says the draft was kept. | `app/src/main/java/dev/justtalk/BubbleService.java:376-379` | Show "Draft kept in Just Talk". |
| **F8** | Decline notifications, then cause any error. Messages over other apps are pop-ups that Android probably hides in that case ([research 14](../research/14-addendum-insertion-verification-and-app-compat.md) warns of the same). Confirm. | `app/src/main/java/dev/justtalk/BubbleService.java:393` | Show messages in the app's own overlay. |
| **F9** | On the floating button, finish a dictation that already shows words. The timer keeps running and nothing says the microphone has closed. | `app/src/main/java/dev/justtalk/BubbleService.java:223, 266-273` | Stop the timer and show "Finishing…". |
| **F10** | Dictate twice in a row: "Hello there.How are you." | `app/src/main/java/dev/justtalk/BubbleService.java:346` | If the cursor is where our last insertion ended, add a space. |
| **F11** | Other default rules damage text. "We never close Friday, actually Sunday we do" becomes "We never close Sunday we do." "One thing I like is that number two pencils work" becomes a numbered list. "Uh-huh" becomes "-huh". "Hello, comma, how are you?" becomes "Hello,,, how are you?" "iPhone is good" becomes "IPhone is good." | `app/src/main/java/dev/justtalk/Format.java:23-25, 47, 50-62, 71` | Never replace a day or time when the second one starts a clause of its own (§7.3). Require "number one" for a list. Treat a hyphen as part of the word. Absorb punctuation beside a spoken mark. Leave a first word alone if it already has a capital. |
| **F12** | Continue after a pause: "let's meet on" and "Friday at the park" become "Let's meet on. Friday at the park." | `app/src/main/java/dev/justtalk/BubbleService.java:233-234, 242` | Format the whole take again after each part. |
| **F13** | Android ends the app during review. The words are lost, because they are only in memory until you insert, tap the text or move away. | `app/src/main/java/dev/justtalk/BubbleService.java:233-237, 361` | Save one encrypted pending draft after each result. Remove it on Insert or Cancel. |
| **F14** | Edit a draft, then tap outside the sheet or rotate. The edits are lost. | `app/src/main/java/dev/justtalk/Kit.java:141`; `app/src/main/java/dev/justtalk/MainActivity.java:49-52, 66` | Keep changed text when the sheet closes. |
| **F15** | Drop the button at the bottom to pause it. It returns near the bottom, though the documents say its place is kept (`docs/PRODUCT.md:14`). | `app/src/main/java/dev/justtalk/BubbleService.java:171-175, 193-196` | Check for the pause area before saving the position. |
| **F16** | Smaller: "my sign off" misses the snippet "my sign-off". Icon and text buttons are not announced as buttons. An interrupted hold on the floating button discards words. | `app/src/main/java/dev/justtalk/Format.java:66-68`; `app/src/main/java/dev/justtalk/Art.java:28`; `app/src/main/java/dev/justtalk/Kit.java:71-75`; `app/src/main/java/dev/justtalk/BubbleService.java:181-184` | Ignore hyphens when matching. Give both the button role. Carry on hands-free, as in F1. |

## 6. Build path

One row is one pull request, or a short series for the larger ones (13, 17–19, 21, 22). Files without a folder are in `app/src/main/java/dev/justtalk/`. Fixes are worth making even in code that will be replaced: each leaves a check the replacement must pass.

Five jobs are not pull requests and should start now: the Google Play pre-flight (S1), the bank matrix (S10), name and publisher clearance (S13), test phones, and collecting the recorded clips and test sentences that steps 4 and 18 are measured on (S5, S6). The markets they cover are the United States, the United Kingdom and India for M1b; Germany, Spain, France and Brazil join for M2 (D23). For India, collect Indian-accented English, on which M1b is judged, and Hindi and mixed Hindi and English, which are measured and reported. Add clips of music, with and without singing; they are measured and reported but are not a gate (§2.1). S1 cannot be submitted until row 15 is decided and a publisher account exists.

| Step | Goal | JT IDs | Files | What CI can check | Spike |
|---|---|---|---|---|---|
| **First** | | | | | |
| 0 | A neutral application id and code namespace: row 15 of part 4 | – | `app/build.gradle`, every file that names the old id, `checks/`, `fixture/` | No product name in the id or namespace; every existing check passes under the new id | – |
| **Fixes** | | | | | |
| 1 | Stop discarding words: F1, F2, F5, F6, F16 | BEAD-01, BEAD-04, CAP, SNIP, ACC | MainActivity, BubbleService, Format, Art, Kit, manifest | Real touches: a drifting hold, a left-docked double tap, Back | – |
| 2 | Hold through a pause: F3, F12 | CAP-05, BEAD-02 | BubbleService, MainActivity, Voice, fixture | Stand-in recogniser ends early while the finger is down | – |
| 3 | Say what is happening: F7–F9, F15, the five-minute message, and one line, "No words found", when sound was heard but no words were found. "Try again" joins that line in step 17, because it needs the kept audio. If the rules leave nothing (only "um"), say "Nothing left to insert · Use original". If nobody spoke, end silently, with a quiet row in History; with a screen reader running, say "Stopped. Nothing was heard." | BEAD-01, BEAD-02, BEAD-04, CAP-04 | BubbleService, MainActivity, Voice | Notifications declined; rotate while listening; read the strip; the stand-in recogniser reports no match, then no speech, then only "um" | – |
| 4 | Safe default rules: F4, F10, F11 | TXT, SNIP | Format, BubbleService, `checks/` | Every sentence in part 5; clean sentences unchanged; no word added (T10) | S6, text part |
| 5 | Drafts survive: F13, F14 | REL-05, part of CAP-03 | Store, BubbleService, Kit, MainActivity | Stop the app during review; the draft returns | – |
| **Spikes** | *(test code only; `probe/` is the throwaway skeleton the roadmap describes, with a neutral id)* | | | | |
| 6 | Wider test bed: Android 13–16, web, Compose, masked, terminal-like and text-ignoring editors | INS-03, INS-10, MODE-06 | `fixture/`, `checks/`, workflow | Exactly one correct write, or none, in each | S2, first part |
| 7 | Which signal proves landing: cursor moved, text changed, or read-back | INS-01, PRIV-10 | New `probe/` module, `fixture/` | Each signal against the test editor's own report of what it holds, with delay | S2 |
| 8 | Open the microphone from the button with no app screen visible | CAP-01, REL-03 | `probe/`, workflow | Whether plain Android refuses, by version. A refusal settles it; a pass only earns the test on phones | S3, first part |
| 9 | What survives a kill, a swipe from Recents, a force stop, an update and a restart | REL-02, REL-07, REL-10 | `probe/`, `checks/emulator.sh` | Service state and recorded cause after each | S4, plain Android |
| 10 | Overlay facts: does it see the keyboard, can a screen reader reach it, does it block screenshots, can the service switch itself off | BEAD-03, ACC, REL-09 | `probe/`, `checks/` | All four. The first decides whether "Only with keyboard" (`app/src/main/java/dev/justtalk/BubbleService.java:115-119`) can stay | S8, S10, S12, in part |
| **Identity** | | | | | |
| 11 | Names, mark and the orange rule: rows 12–14 of part 4 | STU-01 | Art, Kit, drawables, `checks/`, the virtual-device test | 3:1 contrast; one microphone-open colour | S13 |
| 12 | A release build for target version 36, with a stable key held outside the repository, so updates keep data (`docs/PRODUCT.md:46`). Mark the microphone as required: it is the only hardware the app requires (§13), and the preview marks it as not required (`app/src/main/AndroidManifest.xml:6`) | PRIV-11, PRIV-12 | Workflow, `app/build.gradle`, manifest | Permissions and accessibility settings match a fixed list; the microphone is the only required hardware; an update keeps History | S1, input |
| **It lands** | | | | | |
| 13 | *Inserted*, *Check it*, *Kept*, then Undo, with Original, Copy and the struck-through words under More. Try another Mode and the Fix card join them in M2 | INS-01, INS-06, TXT-02 | New insertion module, BubbleService | All three outcomes on the step 6 editors; Undo refuses a changed box | Uses S2; the Landing check (§9) sets what may be read |
| 14 | "Insert here?" after a focus change | INS-02, BEAD-02 | Insertion module, Guard | Change box while dictating: nothing lands unasked, nothing is lost; moving into a password box, or into an app where a privacy rule hides the button, pauses the dictation | – |
| **Foundations** | | | | | |
| 15 | Settings registry and restore points | STU-10, STU-11, MODE-07 | New settings module, Store, Options | Each default declared once; export and import match | – |
| 16 | Engine interface, with the phone's recogniser behind it | ENG-01 | New engine module, Voice | One set of engine tests, run on the stand-in now and on our own engine in step 18 | L6, preparation |
| 17 | Record first: own capture from the phone's microphone, and an encrypted journal | CAP-02 to 05, part of CAP-06, CAP-09, REL-05 | New capture and journal modules, Session | Kill while a recorded clip plays in: at most one second lost (T2). A 20-minute clip with a 60 s pause in it, fed faster than real time, completes (T5). A take with no words, or in which nobody spoke, keeps its audio for 24 hours (a proposed value, §6.3), and "Try again" recognises it with no quiet part skipped and in another language if you pick one. A blocked or silent microphone shows "No sound from the microphone" | Uses S3. Reaches users before step 18 only if L6 shows the phone's recogniser accepts our recording |
| 18 | On-device engine and starter model | ENG-02 to 05, QA-01, QA-02, ONB-01, PRIV-11 | New engine process, clip set, manifest | Word errors on the clip set; text from music is reported, not a gate; works with the network off (T1, in part) | S5, accuracy only |
| 19 | Just Talk keyboard, registered as a voice keyboard, and the app from Android 10 | SRF-02, ONB-03, INS-01, INS-06, INS-07 | New keyboard module, `app/build.gradle` | Types with live text; ends *Inserted* on the editor's own cursor report and a matching read; then shows Undo for 3 s (a proposed value, §5; longer if the system accessibility timeout says so) and hands back to the previous keyboard; stays open after *Check it* or *Kept*, and always with "Stay" on, as it is in the Accessible set-up and while an assistive service runs | S9, plain Android |
| **There, or it says why** | | | | | |
| 20 | The button opens the microphone itself: no standing notice, and it is back after a restart. Where the phone refuses, the capture screen of row 3 of part 4 | CAP-01, REL-03, REL-10 | Session, BubbleService, manifest | No notice between dictations; the button is there after a restart and a swipe from Recents; a forced refusal opens the capture screen at the first tap | Uses S3, S4 |
| 21 | Health, "is off" notices, tile, notification actions | REL-01, 02, 04, 07; SRF-03, 05 | New health module, Session | Each stop from step 9 is reported; no text in the app advises reinstalling it | Uses S4 |
| 22 | Bank mode. First run: the finance-app advice; Back and "Not now" on every step; no browser or web page; a grant noticed within 2 s; if TalkBack came on during set-up, say so and show how to turn it off; on a tablet, foldable, Chromebook or DeX, say first what is untested | REL-09, ONB-03, ONB-05 | Health module, Options, MainActivity | One tap switches the service off; the shortcut brings it back, and a tap on the tile leads back to switching it on; every step can be left by Back and by "Not now"; a grant shows within 2 s | Uses S10 |
| 23 | Receipt, a plain Access log, and outcomes in History | PRIV-03, PRIV-04, HIST, QA-03 | History module, MainActivity | Each outcome records engine, destination and what was read; every read is in the log with app, class and reason | – |

Steps 13, 14 and 20–23 are mostly M1b: build them alongside M1a, but release nothing with the Bead until the Play pre-flight passes, and open it to everyone only when the name is cleared (§16). Steps 15–19 cover most of M1a. Modes and App Rules, which take over today's six styles and app pages, follow in M2.

Still needed for those releases, and not in this path: the practice box, number formatting, deleting everything, the problem report, privacy policy, licences screen and billing boundary (M1a); the five looks and their strips and cards, Tab as a choice in "When idle" and Stay as its default, the shipped defaults by kind of text box, the "Presenting" rule, the hidden-app list of row 9, a lost microphone (recording moves to the phone's own and the strip says so), screen-reader speech kept out of the recording, the rest of first run, prevention cards, up to three hardware keys, three app shortcuts, the official page, public tracker, changelog and compatibility page, the Accessible set-up, and a test of the keyboard in a work profile (M1b).

## 7. What CI can and cannot prove

The workflow runs on every pull request, and on pushes to main that change more than documents (`.github/workflows/android.yml:2-9`).

| It can prove | It cannot prove |
|---|---|
| Text rules, for every sentence written down | That real speech is recognised well |
| Exactly one write, or none, in editors we build | The same in the 50 most-used apps |
| That plain Android allows or refuses something, by version | That a phone maker's version does the same |
| That a session survives a kill or restart on a clean device | That the button is still there after a week (T11) |
| Word errors of an engine on recorded clips | Speed, memory, heat and battery (T4, T6, T12) |
| That labels and actions exist for a screen reader | That a person can use them (T9) |
| That the permissions in the build match the published list | That Google Play accepts them, or that a bank app will run |

**Three cautions for whoever extends it**

- **Drive step 8 from outside the app.** A test running inside an app can hold start permissions an ordinary app lacks, and so pass falsely.
- **Take care with Android's UI test driver.** By Android's documentation it suspends other accessibility services while connected, unless a flag says otherwise. Set the flag or avoid the driver. The current test does not use it.
- **Watch the clock.** The job stops at 18 minutes (`.github/workflows/android.yml:15`). Run each Android version as its own job, and feed long clips faster than real time.
