# Roadmap, spikes and exit measures

**Status:** follows design brief revision 4. No spike has run; every threshold is a target, not a result.  
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4, mainly §2.1, §16 and §17. The brief wins.  
**Read this if you are…** picking up a spike, deciding what a milestone contains or when it is finished, or looking for the test result a design or an owner decision is waiting for.

This document owns the spikes, each milestone's scope, the order of work and the risk register. How a test is measured, the lab and the release gates belong to [`test-strategy.md`](../architecture/test-strategy.md). The app already in this repository is a preview; [`preview-to-design.md`](preview-to-design.md) says what carries over.

## 1. How to read this document

| Mark | Meaning |
|---|---|
| **[source]** | Verified at source: platform or library code, or a project's repository, read by the research. Android code was read at Android 16, unless versions stand behind the mark; "17-based" is one public source tree based on Android 17. |
| **[vendor]** | Vendor documentation. **[vendor, excerpt]** means seen only as a search excerpt. Speed and accuracy figures are the vendor's own. |
| **[spike]** | To prove in a spike: an inference, a third party's measurement or report, or a claim with no source in the research. |
| **not established** | The research has no answer. The spike that must supply one is named. |
| **†** | A number proposed here, to be confirmed by the owner or replaced by a spike. Unmarked targets come from the brief or from the document cited beside them. |

Nothing in the research was tested on a phone.

**Labels.** S1–S16 are the spikes that gate M1a, M1b and M2. L1–L9 are later spikes, each gating one item. T1–T13 are the tests of brief §2.1. PC numbers are the platform claims in [`android-integration.md`](../architecture/android-integration.md) §13. RK numbers are rows of §7. Feature IDs (`JT-…`) and decisions (D…) are the brief's; none is added here.

## 2. The plan at a glance

**The first build step is a new application id.** The preview's id contains the working name (D0, brief §13). Changing it later makes a different app, and testers lose their data. The steps after it are in [`preview-to-design.md`](preview-to-design.md) §6.

| Stage | Building may start when | It reaches people when | It is finished when |
|---|---|---|---|
| **Spikes** | Now. Only S1 waits, for the publisher account (S13b) | — | Each has a written result: pass, fail, or pass with a named design change |
| **M1a**, closed test: the core without accessibility | S5, S6 and S9 have reported on the part being built | A closed track exists (S13b) and every shipped component has a signed licence row (S13c) | §5.1 passes. The owner then takes D17 |
| **M1b**, beta: it lands | Alongside M1a, each part once its spike has reported: S2 insertion, S3 capture, S8 the overlay, S16 where the Bead rests, S4 and S10 Health and Bank mode, S12 the panels | **S1 has passed.** A closed beta first; open to everyone only when the name is cleared (S13a) | §5.2 passes, with M1a's measures repeated on the Bead path |
| **M2**, public launch: it bends, and it hears you right | §5.2 passes and D18 is decided, because it can bring Pro tools forward into M2 | D0, D1 and D2 are decided | §5.3 passes and the scorecard is published |
| **M3**, everywhere: reach | M2 is public; each item's later spike has reported | Per item | §5.4 passes |
| **Later**: depth | The owner says so, per item, after the M2 scorecard | — | Per item |

Four rules, all from brief §16 and §2.1:

1. **The core loop is finished and measured before side features start.** No M2 feature work begins while an M1b exit measure is failing.
2. **M1b is built alongside M1a, but not released until the Play pre-flight passes.**
3. **Each milestone's exit measures are the tests marked for it or for an earlier one.** A number not measured counts as a fail. In M1a and M1b, losing a T8 group to a rival does not hold up the milestone: the loss is published, and first run says so for that language. From M2 it also stops that engine from being the default there.
4. **The scorecard runs on every feature release.** An urgent fix may ship on the automated tests alone.

## 3. Test bench shared by the spikes

### 3.1 Phones and markets

Brief §2.1 names three reference phones by class. S5 names the models; they then serve every scorecard. Units per phone and how they are set up: test-strategy §3.6.

| Pool | What | Used for |
|---|---|---|
| **Reference: flagship** | One current flagship | Scorecard, S5–S7, S14–S16 |
| **Reference: mid-range Samsung** | One mid-range Samsung. T4 is judged on it | Scorecard, S2–S10, S14–S16 |
| **Reference: 4 GB Xiaomi** | One Xiaomi with 4 GB of memory, the hardest case | Scorecard, S2–S7, S14–S16 |
| **Version ladder** | Pixel phones on Android 13, 14, 15, 16 and 17. One more Pixel on the current Android 18 beta: nothing is promised for it yet, and what breaks is recorded, not judged | S2, S3, S12; the beta in S2, S3 and the memory step of S5 |
| **Maker set** | Samsung, Xiaomi, Oppo and OnePlus on 2026 firmware (One UI 8, HyperOS 3, ColorOS 16, OxygenOS 16), which nobody in the research has checked (research 08 §13) | S3, S4, S10 |
| **Android 10–12 set** | One Pixel, one Samsung and one Xiaomi on Android 11 or 12, and one phone on Android 10 | S9, S11 |
| **Accessories** | Bluetooth keyboard, wired headset with a button, classic Bluetooth headset, LE Audio headset, external display | S2, S3, S8, S12, L1, L3 |
| **Large screens** | One tablet and one foldable; for M3 also a Chromebook and a Samsung phone that runs DeX † | L3 |

**Launch markets (D23):** the United States, the United Kingdom and India for M1b; Germany, Spain, France and Brazil join for M2. The 50-app list, the bank matrix, the clip set and the name search follow them. For India, M1b is judged on Indian-accented English; Hindi, and Hindi mixed with English, are measured on the bench from M1b and become a gate once an engine on the phone is offered for them. A market joins only with a licence-cleared engine on the phone for its language, or with first run saying what that language needs.

### 3.2 One spike skeleton

S1, S2, S3, S4, S8, S10, S12, S15 and S16 need the same small app, built once:

- an accessibility service configured as M1b's will be: the input-connection and window-list flags; focus, click, window and text-changed events only; the key capability declared but off; the accessibility button and view ids never requested (JT-PRIV-10);
- a Bead drawn as an accessibility overlay, one focusable, clickable node labelled "Just Talk, dictate";
- promotion of the service to a microphone foreground service on a press;
- an inserter that can be forced to one rung of the ladder (brief §7.4);
- a stub Just Talk keyboard, registered as a voice keyboard, that commits a fixed string and hands back;
- a tile whose panel switches the service off (JT-REL-09), and the disclosure screen (JT-PRIV-09);
- a debug-only broadcast that sends a fixed string through the real service, because two projects found that test instrumentation cannot hold a bound accessibility service (research 14, design implication 12), though the preview's test did, on a virtual device, by starting before the service (preview-to-design §2.1);
- a local log of times and outcomes that holds none of the user's words.

It is throwaway code, and its application id and listing title avoid the product name (brief §13, D0). The plain-Android part of S2, S3, S4 and S9 can run first on virtual devices (preview-to-design §6): a refusal there settles the question, a pass only earns the test on phones.

### 3.3 Which spike sets which test

Targets are in brief §2.1; samples, clocks and pass lines in test-strategy §2.

| Test | In short | Number set by | First gate |
|---|---|---|---|
| **T1** | Aeroplane mode; in the default set-up no audio, text or identifier leaves Just Talk, with and without a VPN. Android's own backup and Google Play's traffic are named apart (JT-PRIV-11) | Brief | M1a |
| **T2** | Killed mid-sentence, the words come back | Brief | M1a |
| **T3** | 50 apps, three outcomes, 0 lost, 0 duplicated; the fiftieth message in one chat and a 20-minute dictation included. Apps where a shipped rule hides the Bead are left out | Ceiling for *Check it*: S2 | M1b |
| **T4** | Release to text, with the model loaded; the first dictation in an app rarely used is reported apart | S5 confirms or resets p50 and sets p95 | M1a |
| **T5** | Twenty minutes, with a 60 s pause in it and the phone's shortest screen timeout | Brief | M1a |
| **T6** | First audio, timed from the moment the Bead responds (about 100 ms after touch); reported separately with a screen reader running | Brief; S3 shows whether it is reachable | M1b |
| **T7** | (a) Tapping Install to first inserted dictation; (b) first opening the app to first dictation inside it | Brief | M1a by keyboard, M1b by Bead |
| **T8** | Accuracy and edits against the rivals | S5 | M1a (English, and any other language offered), M2 (each launch language); §2, rule 3 says what a loss stops |
| **T9** | First sight of the Bead | Brief; S8 pilots it | M1b |
| **T10** | Tidy adds nothing, and leaves clean sentences alone | Brief; S6 | M1a |
| **T11** | Seven days untouched | Brief; S4 | M1b |
| **T12** | Idle cost | S15 | M1b |
| **T13** | Word for word in one app | Brief | M2 |

## 4. Spikes

A spike answers one question with a measurement and ends in a short written result: the numbers, pass or fail against the line stated here, the design change if it failed, and the [decision records](../architecture/adr/README.md) it touches. A spike that "mostly worked" has failed until its design change is written down and accepted.

### 4.0 Summary

| Spike | Needed for | Feeds |
|---|---|---|
| **S1** Play pre-flight | M1b release | D3 |
| **S2** Input-connection matrix | M1b insertion; T3 | — |
| **S3** Microphone start, and holding the tile | M1b capture and the tile's panel; T6 | Target Android version |
| **S4** Force-stop, revocation, shortcut | M1b release; T11 | D20 |
| **S5** Speech benchmark and quality bar | M1a; T4, T8 | D4 |
| **S6** Tidy rules, and a tagging model | M1a; T10 | D4, D19 |
| **S7** Vocabulary biasing | M1a exit | — |
| **S8** Assistive technology | M1b overlay; T9 | D3 |
| **S9** Keyboard hand-off | M1a; T7 | D17 |
| **S10** Bank matrix | M1b release | D21 |
| **S11** Android 11–12 trigger | Nothing; it can only add scope | Brief §13 |
| **S12** What a screen share shows | M1b release | Brief §6.4 |
| **S13** Name, publisher, licences | Any public listing (a); S1 and M1a (b); M1a (c) | D0, D1, D11 |
| **S14** Doubtful-word marks | M2, fix it once | Brief §7.5 |
| **S15** Idle cost | M1b release; T12 | JT-CAP-01 |
| **S16** Keeping clear | M1b, where the Bead rests | JT-BEAD-04 |

### 4.1 S1: Play pre-flight

**Question.** Will Google Play accept, on a testing track, an app whose accessibility service draws an overlay, types through the input connection and starts a microphone service, on the stricter disclosure route (D3)? What do the policies say when read in full?

**Known.**

- A service not declared as an accessibility tool needs prominent disclosure, consent, and a declaration with a video **[vendor, excerpt]** (research 08 §6.1). Each foreground-service type needs its own declaration and video **[vendor]** (§6.3).
- Google announced a clarification of these rules on 29 October 2026; its text is unread (§6.1).
- The policy bars recording call audio, changing settings without permission, and apps that "autonomously initiate, plan, and execute actions or decisions" **[vendor, excerpt]** (§6.1). An app must stay useful to someone who declines (§6.3), which the Just Talk keyboard provides.
- Review time, and whether a closed track applies the same checks as production, are not established.

**Method.**

1. Read in full, and archive with the date, the pages on the accessibility API, the October announcement, sensitive permissions, foreground-service types, data safety (how on-device processing, your-key traffic and backup are declared), battery optimisation (a permission Just Talk does not request), and the deadline for 16 KB memory pages.
2. Draft the JT-PRIV-11 and JT-PRIV-12 tables. Check M1b–M3 against the text clause by clause, naming: the Landing check with its looks at the whole text box (for a write with no sign, before and after set-text, for Insert again), the text Just Talk typed read back for Undo, Original, Try another Mode and a fix (JT-INS-06), the Learning window (JT-DICT-03), "send it" and press send, Context sent to a remote engine (JT-CTX), the automation interface (JT-AUTO), and the key capability, which M1b's hardware keys need in the first public manifest (JT-SRF-06).
3. Put the privacy policy (JT-SUP) at a public address in the publisher's name (D11), and link it in the Play Console and in the app. Then submit the skeleton to closed testing with both declarations and both videos, declaring every capability the design uses up to M3.
4. **Billing pre-flight:** buy, restore and refund a placeholder product; record what the billing library sends (JT-PRIV-11). Try the purchase without the internet permission: if it fails, the Pro tools are left out of the offline edition, which is free (D9).
5. On the installed build, record: Android's consent text with the key capability declared, on every phone of the maker set; the size limits of Google Play's asset delivery for model files (JT-ENG-03); whether a Play install avoids restricted settings (PC-29); whether a version-specific resource hides the service on Android 10–12 (PC-39); whether declaring a new capability in an update makes users grant access again; and when Play's periodic accessibility reminder appears (JT-QUIET).
6. Log every reviewer message and the time each step took.

**Devices.** One Pixel and one Samsung; for step 5 also the maker set and one phone on Android 10–12.

**Pass.** Both declarations accepted, the skeleton installable with no open policy notice, the purchase cycle complete, and nothing in the M1b–M3 design forbidden by the text. If closed testing turns out to skip a check that production applies, the pre-flight is not passed until the first track that applies it.

**If it fails.** M1b is not released; M1a, which has no accessibility service, is unaffected. *One use refused:* cut or redesign it, revise JT-PRIV-12, resubmit. *A maker's consent screen lists key filtering in alarming words:* the hardware keys move to M2, and the first public build does not declare them. *Overlay, input connection or microphone start refused outright:* the Bead cannot ship through Play as designed; the Just Talk keyboard becomes the main surface everywhere, P2 and P5 need rewording, and D3 is the only other route.

### 4.2 S2: Accessibility input-connection matrix, 50 most-used apps

**Question.** In each app and each kind of text box, does a commit through the accessibility input connection (rung 2) arrive; does the app itself then show it (JT-INS-01); and where it does not, which rung works and can be confirmed?

The matrix, cases, fixture app and gates are in [`insertion-engine.md`](../architecture/insertion-engine.md) §13, the nine unknowns in its §15, and the rules for choosing and freezing the 50 apps in test-strategy §4.1. The research has no ranking of apps; S2's first output is that list. Difficult apps outside it are tested and reported apart. Apps where a shipped rule hides the Bead are left out of the 50 here as in T3.

**Known.**

- From Android 13 an opted-in service gets the keyboard's input-start signal and a nine-method connection **[source]** (research 08 §2.1). Commits return nothing, and the app side can drop one silently in at least seven situations **[source]** (research 14 §2.2).
- Reading back through the connection that wrote can confirm text the app had discarded. A text-changed event is the best witness, but it is missing in Chrome's address bar and from boxes marked sensitive (research 14 §2, §6). Other projects, on a few phones, saw commits verified after 8–172 ms, and one toolkit's screen reading still stale 279–300 ms after a visible write, sometimes longer **[spike]**.
- No device evidence covers Google Docs, Flutter, React Native, terminals, notification replies or games. On Android 17 two messaging apps are reported to restart input twice within milliseconds (research 14 §3.1, §4).

**Method.** Answer first: does Android's UI test driver disturb the service under test? By Android's documentation it suspends other services unless a flag is set **[vendor]** (preview-to-design §7), so set the flag or avoid the driver. Then run the matrix, 20 runs per case, forcing one rung at a time; ground truth is a screenshot or the fixture app's own report, never the service. On the same pass record:

- the Bead's trigger with a hardware keyboard and no on-screen keyboard, and whether the session outlives the keyboard (PC-03; JT-BEAD-03);
- which apps expose the caret line, the keyboard's bounds and the send button (brief §6.1), and whether an edge-docked Bead can be dragged without triggering Back (PC-08), for S16;
- per maker, the overlay over the lock screen, shade, full-screen video, camera and games (PC-05 to PC-07);
- typing speed with the service on and off (PC-35), as a first look for S15;
- whether the report that the cursor moved is as reliable on the Bead path as a text-changed event; if so, Just Talk needs fewer accessibility events (JT-INS-01);
- floating chats (conversation bubbles and chat heads): whether the text box reports focus, and whether the Bead then appears;
- boxes marked accessibility-sensitive, which hide their nodes but keep the connection (PC-36);
- a short check that the input channel can be closed and reopened without reconnecting, for Pause (JT-PRIV-08), on each maker's phone, also while a box has focus. Android's own code allows it **[source]** (13, 16, 17-based). Any call that still arrives while paused is dropped unread;
- whether a text-changed event can name its box, how often it answers and how long it takes (JT-INS-01);
- how one-time-code boxes can be recognised (JT-MODE-06);
- whether one touch can be followed across windows (PC-49), and each phone's touch slop and touch-and-hold delay (JT-BEAD-01);
- three external keys (start and finish, Cancel, Undo): 1,000 † presses, 0 meant for an app swallowed (PC-32; JT-SRF-06);
- whether the text-selection action can replace a selection (PC-40; JT-SRF-08).

**Devices.** The three reference phones; Pixels on Android 13 and 17 in full, 14–16 as insertion-engine §13.2 sets out; Gboard and Samsung Keyboard; a Bluetooth keyboard.

**Pass.**

1. Nothing lost, duplicated or altered outside the caret or selection; no *Inserted* that is absent and no *Kept* that is present. Not negotiable. A *Check it* whose text is not in the box: 0 in the 50-message runs; elsewhere it is counted and published per app, under a ceiling this spike sets.
2. Rung 2 delivers in the main text box of at least 45 † of the 50 apps on every reference phone.
3. At least 40 † of the 50 end *Inserted*. The measured *Check it* rate sets T3's ceiling.
4. The verdict comes within 0.3 s for 95% of *Inserted* results and never after 1 s (JT-INS-09).
5. Every other app has a decided profile: a lower rung that can be confirmed, or *Kept* with the *will be kept* badge (JT-INS-08).
6. The Bead's trigger fires in the main box of all 50 apps, and with a hardware keyboard on the Pixel and the Samsung.

**If it fails.** *Line 1:* the rules are wrong; no second write is allowed anywhere until they are fixed and rerun. *Lines 2 or 6 on one maker:* there the Bead hands to the Just Talk keyboard, or first run leads with the keyboard, and P2 is qualified for that maker. *Line 3:* more dictations end *Check it*, without Undo, and the compatibility page says where. *Line 4:* JT-INS-09's times are reset in the brief. *Single apps:* they ship in the compatibility pack as *Kept*, with "use the Just Talk keyboard here" suggested (brief §5).

**Output.** The frozen app list, version 0 of the compatibility pack (JT-INS-04), T3's ceiling, the ceiling for a *Check it* whose text is not in the box, and the per-maker hiding table.

### 4.3 S3: Microphone start from the Bead, per version and maker

**Question.** With no Just Talk screen visible, can a Bead press promote the service to a microphone foreground service and deliver real audio on Android 13–17 and on Pixel, Samsung, Xiaomi and Oppo, inside T6? Does holding the tile open its panel, and does the text box take the focus back after a start from the tile (JT-SRF-03)?

**Known** (research 08 §4).

- Android binds an enabled accessibility service with flags that lead to background-start and microphone access while the phone is awake **[source]** (the flags are the same in 13, 16 and 17-based). A visible overlay window is a second reason, which a start from the tile or a key does not have. This is undocumented and never run on a phone; the research calls it "partially confirmed" (log 7). One shipping open-source app is built this way **[source]** (research 06 §B.3).
- Without that access, starting a microphone service throws from Android 14 **[vendor]**. The capture path expects the voice-recognition audio source **[source]**.
- Android 17 silently blocks sound from apps without a visible screen or a qualifying service **[vendor, excerpt]**, which threatens the open and close cues.
- Recorder start-up time is not established.

**Method.** Run 200 † presses per phone and version on each start path of android-integration §6.2: **A** the service promotes itself, logged apart for its three routes (**A1** a tap on the overlay, **A2** the tile, **A3** a key or shortcut); **B** a notification posted because another start was refused; **C** the Just Talk keyboard; **E** a Just Talk screen, as the control, and whether the service can open the small capture screen straight from a Bead press; **F** a transparent activity, checking whether it ends the box's session. (D, the widget, waits for M3.) Log touch-down, press classified, promotion returned, recorder started, first frame, and whether that frame is real audio. Conditions: Bead hidden and the start coming from the tile or an external key (PC-38); screen turning off mid-session; another app recording; a call in progress, when a new dictation must be refused with the reason; microphone blocked in Quick Settings (PC-17); a classic Bluetooth headset connected; a new microphone connected, and the one in use lost, mid-dictation (JT-CAP-06); Android 17's audio hardening set to throw. Also measure:

- 500 † drags: the microphone indicator never appears (JT-BEAD-01);
- 50 † spoken clips that begin at the touch: what is lost before classification, on the phone microphone and on Bluetooth;
- whether preparing the recorder when a box gains focus, without starting it, lights the indicator;
- whether holding the tile opens the panel over another app, on each version and maker (PC-46);
- whether a tap on the tile of a locked phone asks for the unlock first, and then does what it does on an unlocked one (PC-38);
- whether an overlay can play haptics (PC-50), and whether a haptic or the open sound is heard in the recording (PC-51), where it must never count as speech;
- from the tile over a focused box, on each maker: whether the box takes the focus back within 500 ms †, at the start and at the finish.

**Devices.** The version ladder, the maker set and the reference phones.

**Pass.** (1) Path A gives real audio on every press by each of its three routes, screen on, in every cell, a call and a blocked microphone apart. (2) T6 holds on the three reference phones. (3) The system indicator is lit only between recorder start and stop. (4) On Android 17, at the target version M1b ships with, both cues play when sounds are on. (5) Holding the tile opens the panel on every phone. (6) After a start from the tile the box takes the focus back within 500 ms †, at the start and at the finish, on every phone.

**If it fails.** *Line 1:* on that phone a refused start opens a small capture screen at once (E), or uses the transparent start (F) where it passed, and Health names the phone (brief §13). Focus leaves the text box, so the dictation may end in "Insert here?". A route is skipped only after two refusals in a row †, until an app or system update; the other routes stay in use. *Line 1, Android 17 generally, and the capture screen fails too:* the Bead there hands to the Just Talk keyboard, and brief §13 needs a row. *Line 2:* prepare the recorder at focus if the indicator allows it, else the owner resets T6. *Line 4:* haptics carry the cues on 17, and the target version stays at 36 until the cause is found (overview §11). *Line 5:* on that phone the panel's controls are reached from Health, Privacy and the app shortcuts. *Line 6:* on that phone a dictation started from the tile is bound to no box, so Done asks "Insert here?".

**Output.** Start path per route, version and maker; T6 per phone; the phones where holding the tile works; which cues the recording picks up.

### 4.4 S4: Force-stop, revocation and the accessibility shortcut, per maker

**Question.** When is Just Talk merely killed, when force-stopped, and when does its accessibility access go? After each, which surfaces can still tell the user (JT-REL-04), what cause can be shown (JT-REL-02), which prevention steps help (JT-REL-08), and does Android's accessibility shortcut turn the service off and on (D20)?

**Known.**

- A force stop removes the service from the enabled list, and an app cannot put itself back **[source]** (research 08 §7.1). After a plain kill, Android 14's code binds the service again **[source]** (research 04, log 12); other versions and makers **[spike]**.
- From Android 15 a force stop also cancels pending intents and disables widgets **[vendor]** (research 08 §7.1).
- One shipping app found 21 of 99 installs losing the grant at least once, most for no known reason (research 14 §3.4) **[spike]**. Reports on makers are community-written and partly old (research 08 §7.2).
- The shortcut can switch a service back on without a dialog if the service targets an Android version above 10 and never requests the accessibility button **[source]**; makers untested (research 11 §5).

**Method.** Two seven-day runs per phone, without and with that maker's prevention steps, logging every text-box focus and whether the Bead was there. A daily script covers swipe from Recents, "clean all", battery saver, overnight idle, three days unopened, reboot, app update, system update and force stop. After each event record what happened to the process and the grant; the recorded cause and time; which of tile, keyboard, app and notification still respond; taps to the fix and whether a direct link exists; and whether each prevention step's done state can be read. Add:

- the shortcut: assign it, switch off and on, then again after a force stop and after Bank mode; and what the chooser does when TalkBack already uses it;
- what the service can post at unbind (JT-REL-07; PC-27);
- Advanced Protection on Android 17 (PC-30): a 17-based source tree also removes a grant already given, behind a flag **[source]**, so check what shipped phones do;
- a work profile (PC-31), where only the keyboard has to work, makers' own spaces such as Samsung Secure Folder, and an administrator's block in the personal profile;
- switching access on during a call from an unknown number (PC-41);
- how long Android waits before it starts the service again after a second quick crash (about 30 minutes **[source]**, 13, 16 and 17-based; JT-REL-10);
- the further questions in [`reliability-health.md`](../architecture/reliability-health.md) §13.

**Devices.** A Pixel and the maker set. vivo and Honor only if to hand: each gets its own prevention card once the steps are tested on one, and Android's own battery step until then (JT-REL-08). Huawei, Realme, Motorola and Transsion, also only if to hand (steps for them: research 04 §2.2).

**Pass.** (1) After every ordinary kill, reboot and app update, and after a swipe from Recents where the phone does not treat it as a force stop, the Bead is back at the next text box with no action (JT-REL-10). (2) Every induced stop or revocation is reported by the first Just Talk surface the user touches: 100%. (3) Where the process is alive at unbind, the JT-REL-07 notice is posted: 100%. (4) With prevention, the Bead is present at 99% † or more of text-box focuses over seven days on every phone. (5) The shortcut turns the service off and on without a trip through Settings on every maker.

**If it fails.** *Line 1:* P5 is untrue on that phone, and it blocks M1b. *Line 2:* that surface leaves JT-REL-04's list for that maker and version. If the tile and the keyboard are both silent, the maker is named as a published exception to T11, and the app says so when it is opened. *Line 4, one maker:* first run recommends the keyboard there, labels the Bead "this phone may switch it off", and presence is published per maker; *two or more makers:* the default surface on Android 13+ becomes an owner decision. *Line 5:* that maker's Bank mode shows the guided path only (D20). *A done state cannot be read:* its card says "You marked this done" (JT-REL-08).

**Output.** A per-maker table (event, effect, what we can detect, which surface reports it, fix and taps), the presence figure and the prevention cards.

### 4.5 S5: On-device speech benchmark and quality bar

**Question.** On each reference phone, how do the candidate models score on word errors, edits per 100 words, release-to-text, peak memory, battery and heat, and how do the three rivals score on the same clips? The answers fix the starter model (JT-ONB-01), the default per language and phone class (JT-QA-02), T4's p95, the memory rule (JT-ENG-03) and the first languages table (JT-LANG-02). Two more: which text identifier checks that a result is in an active language, and how often does Parakeet leave the active set (JT-LANG-01)?

**Known.** Every figure is someone else's (research 09 §2.2, unless noted):

| Candidate | Download | Peak memory | Speed | Standing |
|---|---|---|---|---|
| Parakeet TDT 0.6b v3, int8, 25 European languages | 671 MB | About 1,000 MB on one Snapdragon 870 phone; 830–890 MB, high-water 1,170 MB, on one 6 GB Snapdragon 6 Gen 3 phone | One decode at 0.085–0.15 × real time; first load 4–7 s | Two individuals **[spike]** |
| Moonshine v2 Medium streaming, English | 416 MB | 967 MB | 420 ms on a Pixel 10a | Speed **[vendor]**; size and memory **[spike]** |
| Moonshine v2 Small streaming, English | 224 MB | 730 MB | 234 ms | Same |
| Moonshine v2 Tiny streaming, English; proposed starter | 78 MB | 391–435 MB | 92 ms | Same |

- One decode after release cannot meet T4: at those speeds ten seconds of speech takes 0.85–1.5 s. Decoding while you speak is estimated at 0.2–0.5 s, by inference (§6.3) **[spike]**.
- Parakeet drops sentences without about 0.5 s of leading silence, and int8 files exported before 14 December 2026 lose words on long far-field speech **[source]** (research 06 §C.2). Only later exports are tested.
- A detector that discarded audio raised whispered errors from 10.1% to 51.4% with one speaker, and from 11.5% to 38.3% with 107 (§5.1). JT-CAP-05 forbids it in hold-to-talk.

**Method.** The clip set (at least 50 † clips per group per language, 10 † speakers, with consent; accents, whispers and, where volunteers agree, atypical speech are groups of their own, scored apart), the metrics, the bar and the open model questions are in [`speech-pipeline.md`](../architecture/speech-pipeline.md) §10–11; the rival protocol is in test-strategy §5.1. Clips of music, with and without singing, are run and reported but are not a gate, because a detector that keeps whispers may also pass singing. In order:

1. Name and freeze the three phones, the clip set and the scoring script. The third rival is the most-starred maintained open-source Android voice keyboard, chosen at each milestone and kept until the next. Read each rival's terms on automated use. Agree the battery method.
2. Build the JT-QA-01 harness: clips in; text, times, engine-process peak memory, battery and heat per ten minutes out.
3. Run each candidate on each phone, file-fed and by loudspeaker; Parakeet as one decode and while speaking. An engine whose native library fails the 16 KB page check (test-strategy §3.9) is not a candidate until it has been rebuilt.
4. Run the rivals by loudspeaker.
5. Stress: 20 minutes (T5); time to load each model, at focus and at the press; the engine killed mid-utterance (JT-ENG-04); Android 17's memory limiter (research 08 §7.3): the limit, read with the platform's shell command, which process was killed and when, and whether model weights mapped from a file count towards it. The source sets the limit per process **[source]** (17-based), Google's guide sets it for the whole app **[vendor]**, and the design assumes the stricter; whether Android kills the engine process first during a session, and which audio frame size suits the hand-over between processes ([`overview.md`](../architecture/overview.md) §6, §14).

**Devices.** The three reference phones. English first, with the accents of the three M1b markets, then Hindi and Hindi mixed with English (§3.1), then each language proposed for M2, starting with German, Spanish, French and Brazilian Portuguese.

**Pass.** Four results that hold together: (1) a starter model with which T7(b) is met on all three phones; (2) for English, at least one model per phone class that meets T4 and does not lose to any rival on word errors or edits (T8); (3) a memory rule under which that model completes T5 without its process being killed; (4) a p95 for T4 and battery and heat figures to publish.

**If it fails.** *A class loses to a rival:* the scorecard prints the gap and first run says so; from M2 the engine is not the default there (§2, rule 3). *T4 missed on the mid-range Samsung:* the owner accepts the measured p50 or changes that class's default. *The Xiaomi cannot hold the default model:* it stays on the starter in M1a, and the languages table says so. *No starter model meets 60 s:* T7 is restated in the brief.

**Output.** Harness, clip set, named phones, the bar per language and class, memory tiers, and licence rows for every model tested (S13c).

### 4.6 S6: Tidy rules, and whether a tagging model adds enough

**Question.** On the clip set, how far do rules alone get in English without touching clean sentences? Would a small model that only labels words *keep* or *drop* add enough to be worth shipping? And does Tidy plus on-device Rewrite meet the bar on the mid-range phone, which decides D4?

**Known.** Research 15 §3 found one published evaluation, on a desktop: 261 hand-written English cases. Rules fixed 95.5% of filler cases and 91.7% of stutters, lost no words and left clean text alone, but resolved none of the self-corrections. Small language models with a guard resolved 96–100% of those, and still lost words or changed up to 8% of clean text. No ready, licensed tagging model was found. On-device rewriting took 0.45–0.93 s on one Snapdragon 8 Gen 3 phone and is estimated at 2–3 s on mid-range phones (§3.3); its quality on a phone is unpublished. Google's on-device language model refuses calls from a keyboard, as one project measured, and probably from the overlay too (§3.7); it is not part of the plan (brief §7.2). All **[spike]**.

**Method.** Test sets, scoring and gates are in [`text-pipeline.md`](../architecture/text-pipeline.md) §16: 300 † clean sentences, some with command words in their ordinary sense ("trial period", "a new line of shoes"), 500 † with fillers, repeats, corrections and lists, and 10,000 † generated inputs. Run on the S5 default model's output: (a) nothing; (b) rules; (c) rules plus a tagging model, if one with a usable licence and training data can be found or trained; (d) on-device Rewrite with the Guard and its 1.5 s limit (JT-ENG-02), on the flagship and the mid-range Samsung. Measure edits per 100 words, words lost per 1,000, clean sentences changed, added time and memory, file size, how often the Guard rejects, and how often the time limit puts the Tidy text in instead.

**Devices.** The three reference phones.

**Pass.** (1) T10: 0 words added and 100% of clean sentences unchanged. (2) Rules need fewer edits than no clean-up in every group and lose no word on the clean set. (3) T4 still holds with Tidy on.

**A tagging model is worth adding** only if it needs fewer edits than rules alone, loses no more words, keeps T10, adds at most 50 ms † at p95 on the Xiaomi, is at most 10 MB †, and has signed licence rows for model and training data.

**If it fails.** *Line 1:* the rule that broke is removed; Tidy never ships with a violation. *Line 2:* that switch of the Tidy recipe is off by default. *No tagging model qualifies:* nothing changes, because Tidy is rules only (D19) and nothing depends on the model (brief §7.3). *D4:* if (d) loses to a rival on edits, or adds more than 1 s at p90 on the mid-range Samsung, brief §17 already gives the answer: a text-only, no-retention relay for Rewrite, prepaid through Google Play with no account, after the M2 scorecard and never before.

**Output.** The text sets and scoring script, the rule list with per-rule results, the ceiling † for other words Tidy loses on the Edits set, per 1,000, a yes or no on the tagging model, and a D4 recommendation with numbers.

### 4.7 S7: Vocabulary biasing on the default model

**Question.** Does biasing the default model with the user's terms get names right more often; at what cost in speed, memory and false insertions; and up to how many terms?

**Known.** The runtime supports hot words with a slower search for Parakeet **[source]**; the gain and the cost on a phone are unpublished (research 09 §5.6) **[spike]**. Moonshine's streaming models take up to 200 terms from a context passage and claim up to 40% fewer errors **[vendor]** (research 09 §2.2).

**Method.** The names clips of S5, plus control clips with words that sound like listed terms. Lists of 10, 100 and 1,000 † terms; no biasing, biasing only, replacement only, both.

**Devices.** The three reference phones.

**Pass** (at 100 terms, every phone, all †). (1) Errors on listed terms fall by at least a third. (2) At most one false insertion per 1,000 words. (3) Word errors elsewhere rise by at most 0.2 points. (4) T4 holds.

**If it fails.** Biasing is off for that model, its capability flag says so (JT-ENG-01), and Words says "‹engine› can't be told which words to expect. Just Talk fixes the spelling when it hears the word right." where it would show a number. "Teach it your names" then rests on replacement and Fix it once, and its copy changes from "it will hear these" to "it will correct these". For English, a model with built-in key terms becomes the candidate default if it meets S5's bar.

**Output.** Biasing on or off per model, the published term limit per engine (JT-DICT), and the names row of the bar.

### 4.8 S8: Assistive-technology compatibility

**Question.** Can people using TalkBack, Switch Access or Voice Access find the Bead, start and finish a dictation, hear the result, undo it and return to the app, with the Bead built as brief §10.3 says?

**Known.** The research tested no assistive technology. In Google's TalkBack 16.2, swiping skips accessibility-overlay windows unless the window's root node reports the class name of Material's FloatingActionButton; touch exploration still works **[source]**. This rests on a special case in TalkBack that could change. TalkBack speaks a change of state on the focused node, and the name of a control that gains focus, even while the microphone is open **[source]**. One report describes a rival's button that a screen reader could not click, and that stayed hidden above a very short braille keyboard (research 04 §2.18). Voice Access listens through the microphone, so the two may conflict (research 08 §4.3).

**Method.** Test first with that class name on the root of each Just Talk overlay window, label and actions unchanged, on Google's and Samsung's TalkBack **[spike]**. Tasks and scripts are in [`accessibility.md`](../ux/accessibility.md) §6 and §13.

| Tool | What is tested |
|---|---|
| **TalkBack** | Reach the Bead by swiping and by touch; hear "Just Talk, dictate" and its state; start, stop, hear the outcome after capture ends; run each action; return to the box. Repeat with TalkBack's braille keyboard |
| **Switch Access** | One switch with auto-scan, and two switches: steps to the Bead and to Done; Cancel; Undo |
| **Voice Access** | "Tap Just Talk"; which app hears, types and acts; stop by "finish dictation" and by auto-finish |
| **External key or switch** | Start and finish, Cancel and Undo by key, with no touch; a key already used by Switch Access |
| **Recording hygiene** | 20 † TalkBack sessions on the phone speaker: screen-reader speech in the recording (JT-CAP-10); cues heard clearly. Move to Pause, More, Cancel and Done while speaking: none of their names is in the transcript. Just Talk sends no change of state while the microphone is open; check what other makers' screen readers say. The speech has ended when Android reports no accessibility audio playing: confirm it with Samsung's TalkBack and two speech engines, else the wait is a fixed delay |
| **Android's floating accessibility button** | Stays reachable beside the Bead, by touch and with each tool |

Android's accessibility shortcut is not a way to start (D20); its on-and-off behaviour is S4's. Then pilot T9 with three † first-time TalkBack users.

**Devices.** One Pixel on Android 16 or 17 and one Samsung, each with its own TalkBack; a Bluetooth keyboard; a third-party screen reader if to hand.

**Pass.** (1) Every task completed on both phones without sighted help. (2) TalkBack focus enters and leaves the overlay by swiping. (3) All eight actions of JT-ACC reachable from TalkBack and Switch Access (Switch Mode is a stub until M2). (4) No screen-reader speech in any of the 20 transcripts. (5) All three pilot users insert a sentence within 30 s.

**If it fails.** *Line 2:* for screen-reader users the way in becomes the external key, the tile and the Just Talk keyboard, with outcomes spoken after capture and Undo added to the notification actions; T9, JT-ACC and JT-SRF-05 change in the brief. *Line 3:* those actions move to More as a half-sheet in Just Talk's own window. *Voice Access cannot share the microphone:* the limit and the working order of steps go in Health. *Line 4:* Just Talk waits longer than the planned 1.5 s (accessibility §4.1) for the screen reader to finish, or cancels its echo (JT-CAP-10), and T6 for screen-reader users is published with that delay.

**Output.** A compatibility table, the defaults of the Accessible set-up, the T9 script and evidence for D3.

### 4.9 S9: Keyboard hand-off matrix

**Question.** From each common keyboard, how many taps does it take to reach the Just Talk keyboard, and does it hand back by itself? Does registering it as a voice keyboard make the microphone key of keyboards that support one open it directly, with the phone's own voice typing on and off? How many taps do the tile's two ways to Android's keyboard picker take, through the capture screen (three by the design) and straight to the picker (two)? The brief's target of two taps in and none out (§5) stands until this spike confirms it.

**Known.** Gboard and Samsung Keyboard do not hand their microphone key to other apps; several open-source keyboards do; SwiftKey does with one setting switched off. These are other keyboard developers' statements (research 06 §B.1) **[spike]**. A keyboard can switch back to the previous one **[source]** (research 08 §5). The current keyboard may start a foreground service **[vendor]** (§4.1); whether that includes the microphone is not stated (PC-15). Android ignores a request for the picker from the tile itself **[source]** (13, 14, 16, 17-based), so the capture screen, or a small Just Talk window, asks for it (PC-19). A microphone key opens the first voice keyboard its keyboard finds, often the phone's own voice typing where that is on (PC-20). An accessibility service can switch to an enabled keyboard from Android 11, and switch its own app's keyboard on or off from Android 13 unless an administrator blocks it **[source]** (13, 16, 17-based); makers **[spike]**.

**Method.** Fix six † keyboards, including Gboard, Samsung Keyboard, SwiftKey and one that hands over its microphone key. With the stub keyboard, 50 † trials per keyboard, phone and route:

| Route in | Record |
|---|---|
| The keyboard's own microphone key (PC-20), with the phone's own voice typing on and off | Which voice keyboard opens; taps in both cases |
| The system keyboard-switch key | Shown under gesture and three-button navigation or not; taps |
| The tile set to The recorder: the capture screen, then its button "Use the Just Talk keyboard" | Records at once or not; whether the button opens the picker; taps; whether the box gets its focus, cursor and keyboard back |
| The tile set to The keyboard picker, through a small Just Talk window | Opens over the app or not; taps; whether the box gets its focus, cursor and keyboard back |
| The service switching the keyboard (Android 13+) | Works or not on each maker's phone; any prompt |

Route out: time until the previous keyboard is back, whether it is the right one, and whether the box kept focus, text and caret. Also: T4, T6 and T7 by the keyboard, true live text, and how often the editor's own report that the cursor moved, with a matching read, is right as proof of *Inserted* (JT-INS-01).

**Devices.** The reference phones, Pixels on Android 13 and 17, and the Android 10–12 set.

**Pass.** (1) Every keyboard and phone has a route of at most two taps. (2) After *Inserted* the return needs no tap, comes 3 s † later so that Undo can be used, works in at least 99% † of trials and takes at most 500 ms †; after *Check it* or *Kept* the keyboard stays (brief §5). (3) Nothing is lost or duplicated, and nobody is left on the Just Talk keyboard with no visible way back. (4) T7(a) by keyboard is met on all three reference phones.

**If it fails.** *Line 1:* onboarding states the real count for the user's keyboard; at the end of M1a, more than two taps on the common keyboards moves a typing keyboard up the plan (D17). *The picker will not open:* the button and the setting leave brief §5, the tile only records, and the keyboard-switch key is the documented route. *Line 2:* a "Back to ‹keyboard›" key is always shown and "Stay" becomes the default on those keyboards.

**Output.** The matrix with tap counts and return times, onboarding copy per keyboard, and a D17 note.

### 4.10 S10: Bank matrix

**Question.** Which banking and payment apps refuse to run while Just Talk's service is on, or while its keyboard is enabled or selected? Does Bank mode (JT-REL-09) satisfy them, and does the user get back easily?

**Known** (research 11).

- 41 of 4,119 Android reviews of one rival (1.0%) report a banking app refusing or flagging it (§1). Research 11 §3.1 names the apps known to refuse a service installed from Google Play.
- Any app can read the list of enabled services **[source]** (§2), so hiding the Bead, excluding the app or using a work profile does not help (§4.2).
- A service can switch itself off, which removes it from that list **[source]** (§5). One payment app, in India, is reported to stay blocked until the phone restarts (§3.1).
- One South African bank is reported to look for the app being *installed* (§1), which Bank mode cannot help.
- One group of banks rejects keyboards it does not know when they are selected; two reports say enabled was enough (§3.5).

**Method.** The main banking and payment apps of each launch market (D23): the 20 † most installed, plus every app research 11 §3 names there. Testers are customers of that bank; credentials are never scripted or stored. For each app record opened, signed in, refused, the message shown and, with the service on and the default hiding switched off, whether the Bead appears at its boxes:

| | Keyboard not enabled | Keyboard enabled | Keyboard selected |
|---|---|---|---|
| **Service on** | ✔ | ✔ | ✔ |
| **Service off** (Bank mode) | ✔ | ✔ | ✔ |
| **Service off, after a restart** | ✔ | ✔ | ✔ |

All builds come from a Play track; two † apps are repeated with a sideloaded build. Also record a payment approval that arrives as a push while the service is on, and whether it can still be completed after Bank mode; and whether any app needs the Just Talk keyboard switched off too. An app that still refuses with the service off is tried once with Just Talk not installed. Then, on the maker set: time from the tap to the service leaving the list, *Open ‹your bank› without Just Talk* in one step, the notice "The Bead is off for your bank", and the way back by the shortcut and by the guided path.

**Devices.** The reference phones and one Pixel; the maker set for Bank mode.

**Pass.** (1) Every cell has a dated result. (2) Every app that runs without Just Talk also runs in Bank mode, or after the restart its card announces. (3) Bank mode takes one tap, and the service is off the list before the bank opens. (4) The shortcut brings the Bead back without a trip through Settings.

**If it fails.** *Line 2:* the app objects to Just Talk being installed, and nothing in the design helps. It joins the bundled list that makes first run recommend against the Bead (JT-ONB-03, D21) and the known-issues list, with the app's own wording. *Line 3:* the promise of "one tap" in brief §6.4 changes. *Line 4:* see S4. *Refused because of our keyboard:* the advice there is to keep the usual keyboard selected, switch ours off if enabled is enough to offend, and dictate inside Just Talk. We never work around an app's choice.

**Output.** The bundled list of known-strict finance apps, the banks' part of the public compatibility page, Bank mode's flow per maker, and the "banking" entry of App Rules' kinds of app. Repeated each quarter †.

### 4.11 S11: Android 11–12 Bead as a trigger

**Question.** Where the input connection does not exist, can a Bead act purely as a trigger: switch to the Just Talk keyboard, let it record and commit (rung 1), and switch back? Brief §13 calls this "a spike, not a promise".

**Known.** Overlays work there **[vendor]** (research 08 §3.1). Android 11 and 12 are 10.5% and 9.6% of devices, from press coverage in October 2026 (research 04 §2.13). The call by which the service switches keyboards exists from Android 11 **[source]** (S9); makers **[spike]**. The keyboard, not the service, would open the microphone (path C). Paste and set-text are not fallbacks here (brief §13).

**Method.** Skeleton and stub keyboard, the ten highest-ranked apps of the S2 list, 100 trials per phone †. Record any system prompt, touch to first audio, focus, text, caret and selection through both switches, how long the keyboard area changes, the keyboard that returns, the result when ours is not enabled, and any block the maker adds.

**Devices.** The Pixel, Samsung and Xiaomi of the Android 10–12 set.

**Pass** (all †). (1) At least 99% of trials end *Inserted* with the user's keyboard restored. (2) Nothing lost or duplicated. (3) No system prompt per use. (4) Touch to first audio at most 400 ms at p95, showing "Starting…" until then.

**If it fails.** Nothing changes: no Bead on Android 10–12. **If it passes,** the owner is asked to add a row to brief §13 and JT-SRF-01, no earlier than M2 †; T6 would not apply to it, and Android 10 stays keyboard-only.

### 4.12 S12: What a screen share shows

**Question.** Surfaces that show your words are marked sensitive, but brief §6.4 promises no blanking until this spike confirms it. Does any marking keep our overlay panels out of a share, recording, cast or screenshot? What protects people on Android 13 and 14? Can the same display be recognised when it is connected again?

**Known.** Android 15's `View.setContentSensitivity` works on an overlay and blanks a window in captures made through Android's screen-capture service **[source]** (PC-09). Some system captures and a developer setting bypass it, and it does nothing for screenshots or a mirrored display. The research infers that an accessibility overlay is captured like any other window, and that the secure-window flag would keep it out (research 08 §3.1, §3.4) **[spike]**.

**Method.**

1. Show a panel of fixed text in four builds: unmarked; secure-window flag; Android 15+ marking; both.
2. Capture each with the screen recorder (whole screen and one app), a share in two meeting apps, a cast, a mirrored external display, a screenshot and the Recents thumbnail. Note whether the text shows, whether anything else is blanked, and whether the panel still looks right on the phone.
3. Confirm that the service has no signal that a capture is running. Record whether anything tells casting from the user's own monitor or a desktop mode (PC-47). The "Presenting" rule does not rely on it: it hides the Bead on any other display until the user answers yes to "Is this your own screen?", asked on the phone's own display.
4. Connect the same display twice, and a second one, and record whether Just Talk can tell which is which (PC-48).

**Devices.** The version ladder, the mid-range Samsung and the Xiaomi.

**Pass.** (1) On Android 15 and later, on all three makers, the text is absent from every capture made through the screen-capture service in 5 of 5 † trials, and nothing else is blanked. Screenshots, mirroring and Recents are recorded separately, and promised only if they pass by another means. (2) For Android 13 and 14 there is a stated outcome: the secure-window flag passes the same test, or the limit is written down.

**If it fails.** *Only the secure-window flag works:* word-bearing panels carry it always, and Settings says they are missing from your own screenshots. *Neither works:* the "Presenting" rule remains the protection, Live text defaults to *never* in meeting apps, and the privacy page says plainly that these surfaces can appear in a recording. *A display cannot be recognised again:* the question is asked each time.

**Output.** A table of version, maker, capture type and marking, and the marking M1b builds in.

### 4.13 S13: Name, publisher identity and licence sign-off

No engineering, and each can stop a release on its own.

| | (a) Name, D0 | (b) Publisher, D11 | (c) Licences, brief §14 |
|---|---|---|---|
| **Question** | Can the product be listed and sold as "Just Talk" in each launch market? | Is there a verified organisation account that can publish to a testing track and sell in-app? | Does everything M1a ships or downloads have a signed row? |
| **Known** | Not cleared. No search has been done | Developer verification is enforced from 30 September 2026 in four countries and worldwide in 2027 **[vendor, excerpt]**; sideloaded builds meet extra walls before accessibility access (research 08 §6.2). Lead times are not established | The components, what was read and what was not are in [`licence-register.md`](../architecture/licence-register.md) |
| **Method** | A clearance search and written opinion for the relevant classes and markets; a search of Google Play for confusingly similar titles and look-alike icons | Open the account now. Set up billing, a support address, the public tracker and the reply target (JT-SUP; proposed: a person within three working days). Record every requirement and lead time | The ten steps of licence-register §8, starting with the exact Parakeet file; the default engine is provisional until the publisher's own model card, at a fixed revision, is read and archived. Record speaker consent for the S5 clips |
| **Pass** | A written opinion that the name can be used, or a decided alternative | A build installs from a closed track under that account | Every M1a row signed by a named person, the language packs we write ourselves included, and the "Licences and credits" screen generated from the register |
| **If it fails** | Rename; every string that carries the name changes, including the Bead's spoken label. After M2 it also costs the listing's history and reviews | S1 cannot start, so M1b cannot be released. This is the earliest item on the critical path | The component is replaced or dropped. If it is the default model, S5's ranking is read again without it |

Until (a) passes, the application id, code namespace and test listings use a placeholder, and no logo, listing or domain work starts. (c) repeats at each milestone for what it adds. D1 changes which licences are compatible, so it is decided before the first public build; until then components under GPL, AGPL or LGPL stay out. MPL-2.0 is allowed for unmodified files compiled into a library, with its notice and a link to that exact source.

### 4.14 S14: How often a doubtful-word mark is right

**Question.** When Just Talk underlines a word as doubtful (JT-FIX-01), how often is that word really wrong, and how many wrong words go unmarked? Which phones and engines can mark at all?

**Known.** Doubt comes from two engines disagreeing and from engine confidence. Comparing engines needs a phone or a chain that can run two (brief §7.5). In one benchmark the proposed starter gets about one word in nine wrong, so most disagreements with it may be its own errors; whether the default model reports confidence is not established (speech-pipeline §8) **[spike]**.

**Method.** The S5 clips and engines. Mark words by each signal alone and by all together, then compare with the reference text. Set the threshold on part of the clips and score it on the held-out fifth. Report for each phone class and engine chain: marked words that are wrong, marks per 100 words, and wrong words that were marked.

**Devices.** The three reference phones.

**Pass.** On the held-out clips at least half † of the marked words are wrong, with at most 5 † marks per 100 words, for the default engine of every phone class.

**If it fails.** A phone class or engine that misses either limit marks nothing, and Engines says so. *No class passes:* the brief's P1 can no longer say that doubtful words are marked.

**Output.** A threshold per phone class and engine, and what Engines says for each.

### 4.15 S15: Idle cost

**Question.** With the service on and nobody dictating, how much does typing slow down and how much battery goes, and how much more with shake to bring back switched on? What limit should T12 carry, and which models may load when a text box gains focus (JT-CAP-01)?

**Known.** Of 4,119 Android reviews of one rival, about 26 mention battery drain and about 16 a slower keyboard or phone (research 12 §13). One project measured visible typing lag from "window content changed" events and dropped them (research 14 §7); JT-PRIV-10 never subscribes to them. No figure for either cost is established.

**Method.** The paired runs of test-strategy §7.2, on the skeleton first and on M1b's own service as soon as it exists. The battery run is repeated four ways: no model loaded; the starter model loaded at focus; the default model as well, in apps where the tester dictated recently; and no model loaded, with shake on.

**Devices.** The three reference phones, two units of each for the battery run.

**Pass.** (1) No measurable typing slow-down, as test-strategy §7.2 defines it. (2) A published battery limit that the service meets on all three phones with models loading as JT-CAP-01 says.

**If it fails.** *Line 1:* event types are removed until it holds; S2 shows which proof of landing can do without them. *Line 2, only with models loading at focus:* models load at the press, and JT-CAP-01 changes in the brief. *Line 2 with no model loaded:* M1b is not released, because T12 is a release gate (JT-REL-11).

**Output.** T12's battery limit, the rule for loading at focus, what shake adds, and the first idle figures to publish.

### 4.16 S16: The Bead keeping clear

**Question.** Across the 50 apps, does the resting Bead stay clear of the caret line, the keyboard, the send button, the back gesture and Android's own floating accessibility button, without jitter (brief §6.1, JT-BEAD-04)?

**Known.** 51 of 264 Android reviews of one rival's bubble are mainly about it being in the way (research 12 §5.7). The rules and waiting times to test are in [`bead-spec.md`](../ux/bead-spec.md) §11. How many apps expose the positions, how wide the back-gesture zone is on each phone, and whether an overlay can be kept out of it are not established (PC-08). Android shares 200 dp of protected edge between all windows, the topmost first **[source]**.

**Method.** On S2's pass, in every app, upright and in landscape, docked left and right: type until the line wraps, scroll, send, switch to emoji and back. From a screen recording count overlaps with each obstacle, moves for each change of layout, and changes of side. Repeat the resting positions with Android's floating accessibility button on, in each maker's version. Then make 100 † drags from the docked edge and 100 † back swipes beside the Bead. Over an app that itself protects 200 dp of that edge, try the app's own edge gesture while the tab shows.

**Devices.** The three reference phones, with gesture and with three-button navigation.

**Pass.** (1) 0 overlaps at rest in every app that exposes the positions, and none with the floating accessibility button. (2) At most one move for each change of layout †, and never a change of side. (3) No drag triggers Back and no back swipe moves the Bead, wherever the phone reports the zone, and an app's own edge gesture still works while the tab shows. (4) With no free height the Bead waits as a tab, or hides and Health gives the reason.

**If it fails.** *Line 1, single apps:* the Bead waits as a tab there, through the compatibility pack. *Line 2:* it waits longer for a still layout before it moves. *Line 3:* it rests further from the edge on that phone.

**Output.** Which apps expose which positions, the resting distance from the edge per phone, and the waiting times for bead-spec §11.

### 4.17 Later spikes

Each gates one item and gets a full write-up before it starts. L6 and the early part of L3 belong to the brief's own spike list. L6 runs early enough to settle M2's scope, and L3's early part before the target Android version moves to 37 (start of §5 below). The others run after M2 is public unless there is spare capacity.

| # | Item gated | Question | Known | If it fails |
|---|---|---|---|---|
| **L1** | JT-SRF-06, the rest (M3) | Do key chords, a wired headset button and, as experiments, volume-key hold, a Bluetooth headset button and mouse or stylus buttons start a dictation without swallowing keys? | Every filtering service gets each key and has 500 ms to answer **[source]**; Samsung's and Xiaomi's consent screens are unchecked (research 08 §5, §13) | That trigger stays experimental or is cut |
| **L2** | JT-SRF-09, JT-SRF-10 (M3) | Which apps call a third-party recogniser? Does a live update meet Google's rules? | Gboard and Samsung Keyboard do not ask (brief §5); live updates are for ongoing, user-started activity **[vendor, excerpt]** (research 08 §5) | JT-SRF-09 ships with a list of callers that work; JT-SRF-10 is cut |
| **L3** | Target version 37 (early part); tablets, foldables, ChromeOS and Samsung DeX (M3) | Early part: at target 37, do our own screens resize freely on large displays? The rest: does the Bead keep its place and its window across fold, split screen, desktop windows and external displays? | Target 37 removes an app's right to refuse resizing on large displays **[vendor, excerpt]** (research 08 §3.4). Untested (§13) | The target stays at 36. Only the postures that passed ship, and support for tablets, foldables, ChromeOS or DeX is claimed only after speak, land and undo pass there (brief §13) |
| **L4** | Offline edition (M3, D9) | Will Play accept a second listing with no internet permission, models by asset pack and file, and its own declarations? | One open-source app ships a 486 MB model this way (research 06 §B.2). Size limits and review are not established | The starter model plus file import, or D9 is reopened |
| **L5** | JT-NOTE-04 (M3, D16) | Does capture run for an hour with the screen off on each maker, with a clear indicator, and what must people be told per region? | The service's own binding helps only while the phone is awake **[source]**; the microphone type has no time limit **[vendor, excerpt]** (research 08 §4.3) | Screen-on only, or Later |
| **L6** | Phone's recogniser as an engine (M2) | Fed our own recording from the engine process, does the phone's recogniser accept it, on each maker, and can the Receipt say who handled it? | Unverified (research 08 §13). One benchmark: 9.72% English word errors clean, 27.09% noisy (research 09 §2.2) | Offered only on phones that passed, or dropped |
| **L7** | Voice start (Later, D15) | Battery, policy, and a microphone indicator that is always lit | Nothing | Not built |
| **L8** | JT-SRF-12, JT-AUTO (M3) | The eight questions in [`automation-api.md`](../architecture/automation-api.md) §14: who is calling, delivery in order, starting the microphone, the plugin's format | One table row (research 08 §5) | As listed there, per question |
| **L9** | JT-LANG-05 on the phone (M3) | Can a small model made for translation do it on the phone: which language pairs, how well, at what size, memory and speed, and under which licence? | One open-source app offers offline translation (research 06 §B.3); no quality or speed figure | Translate goes on needing a key, and says so |

## 5. Milestones

Scope is a checklist of the brief's feature IDs; an ID split between milestones says which part ships. Exit measures run on the release candidate, installed from a Play track, on the three reference phones. Tests are measured as test-strategy §2 says, and its stop-ship list (§11.2) and per-milestone gates (§11.3) apply on top of the tables here. "Set by S*n*" means the milestone cannot be finished until that spike has supplied the number.

**Target Android version** (brief §13): 36 for M1a, then 37 once S3 and the early part of L3 pass and the local-network permission is handled (JT-ENG-06). Never below 30, or the accessibility shortcut stops switching Just Talk back on.

### 5.1 M1a, closed test: the core without accessibility

A build with no accessibility service in it. It proves capture, the journal, the engine, English Tidy and the keyboard loop. 30 to 50 people use it for four weeks.

**Scope**

*Ways in*

- [ ] JT-SRF-02 Just Talk keyboard: registered as a voice keyboard, so the microphone key of a keyboard that supports one opens it where it is the first voice keyboard found. The phone's own voice typing often comes first, and first run says how to switch it off; rung 1 with true live text, on by default (JT-INS-07); hands back 3 s † after *Inserted*, later if the system accessibility timeout says so, and stays after *Check it* or *Kept*; "Stay" option, on while an assistive service runs; delete, new line, cursor, punctuation and Undo keys (brief §5).
- [ ] In-app dictation: the "Dictate a note" button on Home, which makes a real note (kept in History until Notes arrives in M2), and the practice box. JT-ONB-01, JT-ONB-02 (language choice), JT-ONB-03 with the microphone and the Just Talk keyboard, the only way in it shows yet, JT-PRIV-09 for both.

*Capture and journal*

- [ ] JT-CAP-01 (short capture service), JT-CAP-02 (nothing lost; leading silence), JT-CAP-03 and JT-REL-05 (record first; survive process death), JT-CAP-04 (no session length; low storage; pause).
- [ ] JT-CAP-05 (the detector never discards hold-to-talk audio), JT-CAP-06 (phone microphone by default), JT-CAP-08 (plain reason), JT-CAP-09 (reversible Cancel, kept 24 hours), JT-CAP-10, only keeping the screen on during a hands-free dictation.
- [ ] Sound heard but no words found: one line, "No words found · Try again". Try again skips no quiet part, uses the next engine if there is one, and lets the user pick another of their languages. If the text stages leave nothing: "Nothing left to insert · Use original". A session in which nobody spoke ends silently, with a quiet row in History. In all three cases the audio is kept 24 hours † (not with "keep nothing" on), and the session has no outcome and counts in no figure (brief §6.3).

*Engine*

- [ ] JT-ENG-01 (engine abstraction), JT-ENG-03 (starter model in the app, one better model by download; phones too small for it stay on the starter), JT-ENG-04 (separate process), JT-ENG-05 (pinned versions, changelog).
- [ ] JT-QA-01 harness and clip set. Losses are published; JT-QA-02 decides defaults from M2 (§2, rule 3).

*Text*

- [ ] English Exact and Tidy as one setting, backed by the built-in Modes Word for word and Everyday; no Mode editor. Any other language whose engine has passed S5 works in Exact.
- [ ] English spoken commands (new line, new paragraph, spoken punctuation, "scratch that", "finish dictation"), number, unit, date, currency and symbol formatting, and the Joiner. Numbers follow the habit of the language ("three coffees", "24 people") unless "numbers as digits" is on, at Exact as at Tidy; Word for word leaves them as spoken.
- [ ] JT-TXT-02 the original is always kept, shown beside the result.
- [ ] On the keyboard path: JT-INS-01 (three outcomes; the editor's own report that the cursor moved, with a matching read, is the app's signal), JT-INS-06 (Undo, until the keyboard hands back), JT-INS-02 (bound to its text box), JT-INS-03 (never overwrites), JT-INS-09 (never twice), JT-INS-10 (line breaks held back), and *Kept* with Insert here · Copy · Retry.

*Words, History, settings*

- [ ] JT-DICT-01, terms and replacements only. JT-DICT-02, replacement, plus biasing if S7 passed.
- [ ] Basic History (JT-HIST): audio, original, result, outcome; play, Copy; Try again on a *Problem* while its audio is kept; Delete, one item or all in at most three taps, with 24 hours in Recently deleted; default retention and "keep nothing", which skips that wait, as "Delete everything" does.
- [ ] JT-STU-11 settings registry with search, reset and "changed from default". JT-STU-10 restore points. Theme: the phone's, Light or Dark (brief §5.1). JT-LANG-06: English, with every text translatable from the first build.

*Trust and business*

- [ ] JT-PRIV-01 (no account), JT-PRIV-05 (no analytics), JT-PRIV-06 (encrypted; retention you set; delete everything; export comes in M2), JT-PRIV-07 (no training), JT-PRIV-11 (the published table of what can leave the phone). JT-REL-03 (no permanent service or notification).
- [ ] Billing boundary (brief §15): the line between Free and Pro in the code, tried with test purchases. Nothing is on sale; the purchase flow is M3. A Pro feature is labelled Pro from its first build.
- [ ] A privacy policy at a public address and in the app (JT-SUP).
- [ ] "Report a problem" with none of the user's words, unless they add one dictation or a picture by hand (JT-SUP). Offline "Licences and credits" screen (brief §14), with a change note for every model and our own language packs listed as our own work.

**Out.** Any accessibility service, so no Bead, tile, notification actions beyond the recording notice, Health, Receipt or Access log. Mode and App Rule screens. Remote engines, Rewrite, Custom. The Live text panel. Backup, Stats. Any language that has not passed S5.

**Depends on.** S5 (starter model, default, memory rule, phones); S6 (the rule list); S9 (routes and copy per keyboard); S13b and S13c; S7 by exit; D0 for the application id; D6, D10, D11, D19, D22, D23.

**Exit measures**

| Measure | Target | Set by |
|---|---|---|
| T1, T2, T5 on the keyboard and in the app | Pass (T2: 0 sessions lost in 100 † kills per phone, at most the last 1 s missing) | Brief |
| T4, keyboard | p50 under 0.6 s and p95 under S5's limit on the mid-range Samsung | S5 |
| T7(a) by keyboard; T7(b) | Under two minutes; under 60 s | Brief |
| T8, English and any other language offered | Published per group of speakers and conditions; first run says where we lose (§2, rule 3) | S5 |
| T10 | 0 words added; clean sentences unchanged, command words in their ordinary sense included; checked on every build | Brief |
| Keyboard insertion across the S2 app list | 0 lost, 0 duplicated; the three rates reported | S2's list |
| Keyboard loop | At most two taps in, none out; the return meets S9's second line | S9 |
| Peak memory, battery, heat | Inside the tier; published | S5 |
| Touch to first audio, keyboard and app | Reported (T6 itself starts in M1b) | — |
| Testers' outcomes | Shares of *Inserted*, *Check it*, *Kept* and *Problem* from counters they choose to add to a problem report (D13); no target | — |

**At exit the owner decides D17,** with S9's matrix in hand: more than two taps into the Just Talk keyboard on the common keyboards moves a typing keyboard up; otherwise not before M3.

### 5.2 M1b, beta: it lands

Built alongside M1a. **Not released until S1 has passed.** It starts as a closed beta and opens to everyone only when the name is cleared (D0).

**Scope**

*The Bead*

- [ ] JT-SRF-01 on Android 13+. JT-BEAD-01 touch reading and the three gestures: tap, hold (Cancel, Keep listening), drag (Hide…).
- [ ] The five looks, the tab, the *will be kept* badge. Strips (pill, Undo, *Check it*, *Cancelled*, "No words found", "Still writing the last one") and cards (*Kept*, *Needs you*, and More with Original, Copy and the removed words).
- [ ] JT-BEAD-02 session manners; a new start while the last dictation is Working is refused with the strip "Still writing the last one", which a tap on the Working Bead opens too and which holds Cancel. JT-BEAD-03 when it shows, with Everywhere · Only in apps I choose (a plain list; App Rules take it over in M2) · Only when I call it. JT-BEAD-04 one position per orientation and display, clear of the back gesture and of Android's floating accessibility button as S16 found, and still on screen after a fold or unfold; size, side, idle opacity, hide length; "When idle": Stay (default) · Shrink · Tab; both act after 4 s † without a touch; **Move** in More, so no move needs a drag. JT-BEAD-05 learning labels.
- [ ] JT-BEAD (f): haptics, on by default; four sounds, off unless a screen reader is running; each can be switched off; no speech while the microphone is open.
- [ ] JT-MODE-06, the shipped defaults by kind of text box, visible but not editable; never in password boxes the app masks, nor in one-time-code boxes as far as S2 shows they can be recognised.
- [ ] Hidden on the lock screen, and elsewhere as S2 found per maker; panels marked as S12 chose. Hidden by default in the banking, payment and password-manager apps on our published list, for privacy: the service reads and types nothing there, and History keeps nothing from there. A running dictation pauses when such an app comes to the front. A dictation started from the tile or a key in any app where a rule hides the Bead ends *Kept*, with Copy, and says why. The Just Talk keyboard works there as in any app. JT-STU-01, Beacon only.
- [ ] The "Presenting" rule (brief §6.4): one switch with a shipped list of meeting apps. It hides the Bead in those apps and when another display is connected, desktop modes and monitors included, a tablet's own screen not; a running dictation pauses. The card "Is this your own screen?" then opens by itself on the phone's own display. Yes: the Bead returns and the dictation carries on. No, or no answer: the Bead stays hidden while that display is connected. While the question is open a start from the tile or a key asks it first; after No, it works and shows the pill. The answer is remembered for that display, if S12 shows that it can be recognised again.

*Insertion*

- [ ] Rungs 2 to 5 of the ladder, and the Joiner on the Bead path.
- [ ] JT-INS-01, by a text-changed event or a separate read of the screen; JT-INS-02, JT-INS-03, JT-INS-06, JT-INS-09 and JT-INS-10 as in M1a; JT-INS-04 (learned profile and first compatibility pack), JT-INS-05 ("Never touch my clipboard"), JT-INS-08 (warn first). Insert from History (JT-HIST).
- [ ] JT-CTX, the Placement and Landing check classes.

*Capture on the Bead path*

- [ ] JT-CAP-01 by the start path S3 chose; on a phone that refuses, a small capture screen, or the transparent start where S3 cleared it, opens straight away, the first time too, and Health names the phone. JT-CAP-02 with "Starting…"; JT-CAP-06, a lost microphone: recording moves to the phone's own, the pill says so, and nothing already said is lost; connecting a new one changes nothing; JT-CAP-09 "Cancelled · Recover"; JT-CAP-10, only keeping screen-reader speech out.

*There, or it tells you why*

- [ ] JT-REL-01 Health with self-test and outcome counts (JT-QA-03). JT-REL-02 cause. JT-REL-04 "Bead is off" on the app, tile and keyboard. JT-REL-06 Advanced Protection and work profiles. JT-REL-07 "was switched off" notice. JT-REL-08 prevention cards for Samsung, Xiaomi, Oppo and OnePlus, for vivo and Honor once tested on one, and Android's own battery step for any other maker; each step is Detected, You marked this done, To do, or Check again after the update. JT-REL-10 back after a reboot, an update and, where the phone does not treat it as a force stop, a swipe from Recents, with the safe start after a crash within two minutes † of starting, or after three crashes in ten minutes. JT-REL-11 idle budget, with today's use in minutes and processor time.
- [ ] JT-REL-09 Bank mode from the tile's panel, an app shortcut and Health (the App Rule card joins in M2), *Open ‹your bank› without Just Talk*, and the notice "The Bead is off for your bank". While Bank mode is on the tile reads "Off for your bank", and a tap on it leads back to switching Just Talk on. The accessibility shortcut is offered when Bank mode is first used, in the "Bead is off" guide and in Health, not in first run.
- [ ] JT-SRF-03 tile, with its panel: Bank mode, Pause, Hide, Bring back, Reset the Bead. A tap opens the microphone at once; then the shade closes and the text box takes the focus back. JT-SRF-04, three app shortcuts only: bring the Bead back, Bank mode, reset the Bead. JT-SRF-05 notification actions; no standing notification starts a dictation. With the Bead off, text goes to the clipboard and History. Where the Bead cannot type (Android 10–12, never set up, blocked by Advanced Protection or an administrator, or "I don't need the Bead"), a tap on the tile opens the capture screen, which records at once and has the button "Use the Just Talk keyboard"; the setting "Without the Bead, the tile opens" can make it the keyboard picker instead. Otherwise, if Android switched the Bead off, a tap opens the fix, with "Dictate to clipboard" beside it. On a locked phone a tap asks for the unlock first.
- [ ] JT-SRF-06, up to three keys or switches on an external keyboard: start and finish, Cancel, Undo. Off until the user sets them; in M2 instead if S1 found alarming consent wording.

*Accessibility (JT-ACC)*

- [ ] 48 dp target, 3:1 edge, one labelled node with state and actions; TalkBack, Switch Access and Voice Access as S8 established.
- [ ] Start without touch from those three or an external key; finish by "finish dictation" (a phrase the user can change per language; it acts where an engine on the phone gives live text, although Live text is not shown before M2), by auto-finish (JT-CAP-05) or by the same key. The Accessible set-up, with More beside the Ready Bead and "Stay" on for the keyboard, offered when an assistive service is detected.

*First run and trust*

- [ ] JT-ONB-01 to JT-ONB-06, now with the Bead first and marked Recommended, and with the finance-app advice, which puts the keyboard first (D21); only the phone's recogniser in JT-ONB-02 waits for M2. People who use only the keyboard are asked for notifications too, after their first dictation into another app.
- [ ] JT-PRIV-03 Receipt. JT-PRIV-04 Access log as a plain list, kept 30 days unless changed. JT-PRIV-08 Pause and dormancy. JT-PRIV-09 before accessibility access. JT-PRIV-10 (fewest events). JT-PRIV-12 (every use of the accessibility API) published beside JT-PRIV-11, both as S1 had them accepted.
- [ ] JT-QUIET where it applies. An official page with the genuine links, package id and signing fingerprint, repeated in the app and the listing. Public tracker, changelog, known issues and compatibility page, linked from Health; "This app refused" reports feed the page (JT-SUP).

**Out.** Mode and App Rule screens and the Mode chip. Remote engines and the sending pip. Rewrite, Custom, the Live text panel, the Fix card. Gestures beyond the three. Presets other than the Accessible set-up. Other skins. Search and export in the Access log. Notes. The widget and every other app shortcut. Hardware triggers beyond the three keys. Any start by Android's accessibility shortcut, which turns Just Talk on and off (D20), or by the accessibility button, which is never requested (JT-PRIV-10). "Send it".

**Depends on.** Before the closed beta: **S1**, S2, S3, S4, S8, S10, S12, S15, S16; D3, D5, D20, D21, D22. Before it opens to everyone: S13a. Before it ends: M1a's exit measures.

**Exit measures**

| Measure | Target | Set by |
|---|---|---|
| T1, T2, T4, T5, T8, T10 again, on the Bead path | As M1a; T8 with the accents of the three markets (§3.1) | S5 |
| T3 | 0 lost, 0 duplicated, every result one of the three; *Check it* under its ceiling | S2 |
| *Kept* without the *will be kept* badge first | Share under S2's figure | S2 |
| Health's three counts | Equal the ground truth of a lab run | Brief §7.0 |
| T6 | p95 under 150 ms on the phone microphone; reported separately with a screen reader running | Brief; S3 |
| Drags | 0 microphone openings in 500 † per phone | JT-BEAD-01 |
| Unwanted microphone starts | Counted and published per phone, with no limit: a finger that rests before it drags opens the microphone | JT-BEAD-01 |
| Session ended | Bead gone within 150 ms in 100 † exits per phone | JT-BEAD-03 |
| Keeping clear | S16's four lines hold on this build | S16 |
| T7(a) by Bead | Under two minutes | Brief |
| T9 | 5 of 5 within 10 s; 5 of 5 within 30 s with TalkBack | Brief |
| Assistive technology | Every S8 task passes | S8 |
| Switching on accessibility access | 4 of 5 first-time users finish the step unaided; one of the phones is a OnePlus | JT-ONB-05 |
| T11 | On all three phones the Bead is there, or something that still runs told the user; a maker that silences everything is a published exception. Presence at least 99% † with prevention, published per maker | S4 |
| Stops reported | 100% of induced stops, by the first surface touched | S4 |
| Work profile | The Just Talk keyboard passes in one | Brief §10.6 |
| T12 | No measurable typing slow-down; battery under its limit | S15 |
| Pause | 0 events handled in a ten-minute paused session; no text read while no text box is active | JT-PRIV-08 |
| Access log | 100% of reads in a scripted session appear, with app, class and reason | JT-PRIV-04 |
| Bank mode | Off in one tap; the shortcut brings it back; bank results on the compatibility page | S10, S4 |
| Hardware keys | 0 presses meant for an app swallowed in 1,000 † | S2 |
| Google Play | Both declarations accepted for this build; no open notice | S1 |
| Beta outcomes | Shares of the three outcomes, from counters added to problem reports (D13): reported, and set as M2's floor | — |

### 5.3 M2, public launch: it bends, and it hears you right

The first public release. Every feature Wispr Flow had on Android on 2026-12-23 ships by now, apart from the exceptions and partial matches in brief §18, and nothing that is free there on Android is Pro here. The exceptions are: what D7 drops; team packs and managed settings, tablets and a place per fold posture, and buying Pro tools, all in M3; and live sync, Later.

**Scope**

*Modes and rules*

- [ ] JT-MODE-01 (unlimited Modes), JT-MODE-02 (switch by rule and by hand), JT-MODE-03 (Try another Mode or language, also from More under Undo), JT-MODE-05 (no set-up needed), JT-MODE-07 (how settings resolve); the nine built-in Modes, read-only, with "Duplicate to edit"; the Mode chip. App Rules, with one page per app that includes "Do not keep History here". The shipped Mode rules by kind of app are offered once each and stay off until accepted. JT-MODE-06, the "Presenting" rule and the kinds of app hidden for privacy become editable; JT-MODE-08 (learned rules).
- [ ] After-insert behaviour, with press send and "send it" as red switches and the optional review step, "Ready to insert" (JT-QUIET): where press send is in force it may insert after a visible countdown, but never in the Accessible set-up or while an assistive service runs; there and elsewhere it waits for Insert.
- [ ] JT-MODE-04 and JT-STU-09, sharing files with the review sheet.

*Engines and clean-up*

- [ ] JT-ENG-02 in full, with Rewrite's own limits (1.5 s on the phone, 3 s with a key; then the Tidy text goes in), JT-ENG-06 (your keys, with guided setup and "Add your ‹provider› key" where one is absent), JT-ENG-07 (connect at the press), JT-ENG-08 (engine chains); the sending pip; "Use the on-device result now"; JT-ENG-05 rollback; the "offline only" switch (JT-PRIV-02). A hold while the last dictation is Working starts the next one, and so does "Start the next one" in the accessibility actions and, in the Accessible set-up, under More (brief §6.2).
- [ ] Rewrite and Custom with rule chips; for a Custom Mode the free switch "Use the text before the cursor", off by default; the Guard's three profiles; Original on the Undo strip after either; JT-TXT-01 (level belongs to the Mode, and no update changes it), JT-TXT-03 (dictation never obeys speech), JT-TXT-04 (short takes skip the model in Faithful Modes, never in Transform or Custom ones). On-device Rewrite as an opt-in beta: English, phones that pass the self-test (about 8 GB and up).
- [ ] JT-ONB-07 "How tidy?", "Teach it your names" and "Names on this phone". The phone's recogniser where L6 passed, in JT-ONB-02 too.

*Hearing you right*

- [ ] JT-QA-02 now decides the default engine for each language and phone class.
- [ ] JT-FIX-01 to JT-FIX-03 and the Fix card, with doubtful words marked where S14 passed. JT-DICT-01 to JT-DICT-05 (words, up to learning, import and teach from text) and JT-SNIP (snippets) in full. JT-SRF-07, text: clean up text and "Learn words from this", which also takes plain-text and Markdown files, up to 20,000 words † at a time; Word and PDF files wait for a reader that has passed the licence register.
- [ ] JT-LANG-01 (My languages), JT-LANG-02 (languages table, with the languages that can be detected and how often a pair is mixed up; spoken commands, Tidy and Formatter in German, Spanish, French, Brazilian Portuguese and Hindi as well as English), JT-LANG-03 (variants and scripts), JT-LANG-04 (mixed pairs), JT-LANG-05 (Translate, which says it needs a key), JT-LANG-06 (the app in German, Spanish, French and Brazilian Portuguese); JT-CAP-06 microphone picker, with hearing aids where Android lists them; JT-CAP-10 other audio per Mode. Recognising Hindi, mixed Hindi and English, or Cantonese needs the user's key or the phone's recogniser until an engine on the phone meets the bar.

*Editing and reading*

- [ ] JT-EDIT-01 to JT-EDIT-06 (Edit by voice, Ask, apply a Mode, make it stick), with JT-SRF-08, the text-selection action. The Live text panel. JT-INS-07 live typing on the Bead path, off by default.
- [ ] JT-CTX, the Context class and Learning window. JT-PRIV-04 search and export.

*Making it yours, and keeping it*

- [ ] Gestures, with shake to bring back (off by default, only on phones with the sensor), and JT-STU-04 bindings for the triggers that exist; the other six presets; Tally Light and Blend. From JT-BEAD-04, free placement, the keyboard-corner dock and a position per app.
- [ ] JT-NOTE-01 to JT-NOTE-03 (Notes card, list, Modes on a note); without the Bead, what the tile records now goes to Notes too. JT-SYNC-01 (Android backup), JT-SYNC-02 (one-file export and import, which completes JT-PRIV-06). Basic Stats (JT-STAT). JT-HIST in full, with the optional lock on History, Notes, the Access log and Stats by app, and deleting by date, by app or many at once. JT-QUIET and JT-SUP in full, except the purchase flow.

**Out.** Everything listed for M3 and Later.

**Depends on.** M1b's exit measures; S5 repeated for each launch language, S6 for each language that gains Tidy, and D23's condition for each market that joins (§3.1); S7's and S14's results; L6 for that engine only; D0, D1, D2, D8, D13 and D18.

**Exit measures**

| Measure | Target | Set by |
|---|---|---|
| T1–T13, against the three rivals where they apply | All pass; scorecard published | Brief |
| T8 per launch language | No default tier loses; elsewhere onboarding and the languages table say so | S5 |
| T3 | *Inserted* at or above M1b's rate on the updated list | M1b |
| T13 | 5 of 5 † within a minute | Brief |
| Network cut mid-dictation | 100 of 100 † end with on-device text inserted or *Kept*, and the Receipt says so | JT-ENG-02 |
| Faithful guard | 0 answers inserted; 0 outputs accepted with a dropped or swapped negation, number, name or pronoun (length, numbers, names and script only, in a language without word lists); false rejections under S6's figure | S6 |
| Release to text with Rewrite | p50 and p95 per engine tier published; on the phone, at most 1 s added at p90 on the mid-range Samsung before it leaves beta (text-pipeline §16.3); share that hit the time limit published | S6 |
| Names | S7's four lines hold | S7 |
| Doubtful-word marks | S14's limits hold wherever marks are shown | S14 |
| Fix it once | After "always write it this way", right in 20 of 20 † replays | JT-FIX-03 |
| Learned rules | Offered at the third repeat, never before; the store holds no content | JT-MODE-08 |
| Red switches | A pack that sets every one switches on 0 | Brief §11.1 |
| Access log | As in M1b, Context and Learning window reads included | JT-PRIV-04 |
| "Offline only" on | 0 connections from Just Talk in a one-hour scripted session | JT-PRIV-02 |
| Real-world outcomes | *Inserted* share at or above the floor set at M1b's exit | M1b |
| Bead presence | Published per maker | S4 |
| Parity | No Android row later than M2, apart from the exceptions and partial matches in brief §18; nothing that is free there on Android is Pro here | Brief §18 |
| Pro | Nothing on sale; any Pro feature in the build is labelled. If D18 brings Pro tools forward, M3's purchase measure applies here | Brief §15 |

### 5.4 M3, everywhere: reach

Nothing here may lower an M2 measure.

**Scope**

- [ ] JT-SRF-04 widget and the remaining app shortcuts. JT-SRF-06, the rest, as L1 allowed. JT-SRF-07, audio (free up to 15 minutes; longer files and subtitles export are Pro). JT-SRF-09 system recogniser, off until the user switches it on, served by engines on this phone only. JT-SRF-10 live update.
- [ ] JT-SRF-12 and JT-AUTO: intents and Tasker plugin, three grants (Control is free, the other two are Pro), events; the share sheet as a destination (free); sending by itself to an app, file or address, multi-step actions, transform hook and config folder (Pro).
- [ ] Tablets and foldables: JT-BEAD-04, a place per fold posture; layouts for our own screens. ChromeOS and Samsung DeX, tested with L3.
- [ ] JT-NOTE-04 long capture (D16). JT-TEAM: managed configuration, and signed team packs whose publisher can export the signing key behind a passphrase to change phones. The offline edition, free (JT-PRIV-02, D9).
- [ ] JT-CAP-07, Quiet voice and Noisy place. JT-ENG-09, bring a model file (Free, Advanced). JT-LANG-05 on the phone, if L9 passed.
- [ ] Pro tools, each as it is ready and each opening on a sample before purchase (one with nothing to show opens the Pro page): skin editor, template editor with test bench, pack authoring (signing a team pack included), JT-SYNC-04 scheduled backup, JT-STAT trends and CSV export.
- [ ] The purchase flow, with the first Pro tool: buy, restore, refund (JT-SUP), with an unfinished purchase checked each time the app opens until it is complete, and "I rely on voice input" (D12). If the launch must earn, it comes into M2 with the template editor and scheduled backup (D18).

**Out.** Later. A full typing keyboard, unless D17 moved it up.

**Depends on.** M2 public and holding; L1 (hardware triggers), L2 (recogniser, live update), L3 (tablets, foldables, ChromeOS, DeX), L4 and D9 (offline edition), L5 and D16 (long capture), L8 (automation), L9 (translation); D12; and S1's finding on whether new capabilities need a new review.

**Exit measures**

| Measure | Target | Set by |
|---|---|---|
| No regression | Every M2 measure still passes | M2 |
| Each new way in | Every dictation ends in a named outcome; 0 lost in 100 † kills per surface | Brief §5 |
| Hardware triggers | 0 presses meant for an app swallowed in 1,000 †; answer time inside the platform's 500 ms by L1's margin | L1 |
| Widget after a force stop | It, or what replaces it where Android disabled it, leads to the "Bead is off" path | S4 |
| Text-selection action | Which of the 50 apps show it: published, no target | — |
| Automation grants | A caller with only Control receives no text in any event; every call is in the Access log | JT-AUTO |
| Live update | Only while a session runs away from the Bead | JT-SRF-10 |
| Fold, unfold, rotate | Position kept and caret line clear in 100 of 100 † transitions | L3 |
| Tablets, foldables, ChromeOS and DeX | Speak, land and undo pass there, or support is not claimed | L3 |
| Long capture | A screen-off capture of L5's length completes with the indicator showing; 0 lost under T2's kills | L5 |
| Offline edition | No internet permission in the package; T1–T5 and T8 as the main edition; models install from an asset pack and from a file | L4 |
| Purchase | Buy, restore and refund pass, an unfinished purchase included; every Pro feature labelled | Brief §15 |
| Managed configuration | Each of the eight keys in brief §10.6 enforced and shown as managed | JT-TEAM |
| Team packs | An update shows a diff first; one signed with a changed key is refused; a personal entry wins a clash | JT-TEAM |

### 5.5 Later: depth

No dates and no exit numbers. Each item needs its own spike and an owner decision after the M2 scorecard; D18 decides how many are tried.

| Item | Brief | Waits for | First question |
|---|---|---|---|
| Only my voice | JT-CAP-07, D14 | M2 results in noisy places; consent wording | Does filtering on the phone help more than it harms on T8's noisy clips? |
| Live sync | JT-SYNC-03 | Use of JT-SYNC-02 | Which storage of the user's own, with no server of ours? |
| Pack library | D8 | How much people share packs as files | Who curates, and under what moderation plan? |
| Wear OS | §5 | D18 | Where does the text go? |
| Hosted relay for Rewrite, if D4 chooses it | D4 | The M2 scorecard; S6; Rewrite figures on mid-range phones | Cost per user, and abuse control with no account |
| Voice start | D15 | L7 | Battery, policy and the always-lit indicator |
| Meeting-length sessions with speaker labels | D16 | L5; JT-NOTE-04 in use | Consent guidance per region; how good labels made on the phone are |
| Assistant role | §5 | D18 | What it adds over the Bead and the tile |
| Full typing keyboard, if D17 did not move it up | D17 | Share of users on keyboard-only paths | Does the hand-off cost justify building one? |

## 6. Dependency diagram

Solid arrows must finish before the target starts or opens. Dotted arrows must finish before the target ends. The thick arrow is the gate the brief names.

```mermaid
flowchart TD
    S13B["S13b Publisher account"]
    S13C["S13c Licence sign-off"]
    S13A["S13a Name clearance"]
    ID["New application id"]
    SK["Spike skeleton, section 3.2"]
    S1["S1 Play pre-flight"]
    S2["S2 Input-connection matrix"]
    S3["S3 Microphone start"]
    S4["S4 Force-stop, revocation, shortcut"]
    S5["S5 Speech benchmark"]
    S6["S6 Tidy rules"]
    S7["S7 Vocabulary biasing"]
    S8["S8 Assistive technology"]
    S9["S9 Keyboard hand-off"]
    S10["S10 Bank matrix"]
    S11["S11 Android 11-12 trigger"]
    S12["S12 What a screen share shows"]
    S14["S14 Doubtful-word marks"]
    S15["S15 Idle cost"]
    S16["S16 Keeping clear"]
    L6["L6 Phone's recogniser"]
    LS["L1 to L5, L8 and L9"]
    L7["L7 Voice start"]

    M1A["M1a closed test"]
    M1BB["M1b, being built"]
    M1BR["M1b beta"]
    M2["M2 public launch"]
    M3["M3 everywhere"]
    LATER["Later"]

    D3{"D3 Accessibility-tool status"}
    D4{"D4 Hosted clean-up"}
    D17{"D17 Typing keyboard"}
    D18{"D18 What the business must be"}
    ROW{"Owner: add Android 11-12 to brief section 13"}
    DPUB["D0 name, D1 open source, D2 price"]
    D916["D9 offline edition, D16 long capture"]

    S13B --> S1
    SK --> S1
    SK --> S2
    SK --> S3
    SK --> S4
    SK --> S8
    SK --> S10
    SK --> S12
    SK --> S15
    SK --> S16
    S5 --> S6
    S5 --> S7
    S5 --> S14
    S5 --> S15
    S2 --> S11
    S9 --> S11
    S11 --> ROW
    S1 --> D3
    S8 --> D3
    S5 --> D4
    S6 --> D4

    ID --> M1A
    S13B --> M1A
    S13C --> M1A
    S5 --> M1A
    S6 --> M1A
    S9 --> M1A
    S7 -.-> M1A
    M1A --> D17
    S9 --> D17
    D17 -->|two taps or fewer| M3
    D17 -->|more than two taps| M2

    S2 --> M1BB
    S3 --> M1BB
    S8 --> M1BB
    S16 --> M1BB
    M1BB --> M1BR
    S1 ==> M1BR
    S4 --> M1BR
    S10 --> M1BR
    S12 --> M1BR
    S15 --> M1BR
    S13A -->|before it opens to everyone| M1BR
    M1A -.-> M1BR

    M1BR --> M2
    S14 --> M2
    L6 --> M2
    D18 -->|if the launch must earn| M2
    S13A --> DPUB
    DPUB --> M2
    M2 --> M3
    LS --> M3
    D916 --> M3
    M2 --> LATER
    D4 --> LATER
    D18 --> LATER
    L7 --> LATER
```

- **Two chains run from the first day.** Policy: S13b and the skeleton → S1 → M1b's release; its length is Play's review time, which is not established. Quality: S5 → S6 → M1a; its length is recording the clip set.
- **M1a does not wait for S1.** If the pre-flight is slow or fails, the keyboard and the core still ship to testers and still produce their test results.
- **S4 starts first among the phone spikes,** because it needs two seven-day runs. S2, S3, S4, S8, S10, S12, S15 and S16 share one skeleton and one set of phones and can overlap.
- S11 can only add scope, so nothing waits for it.

## 7. Risk register

Ratings marked **R*n*** are research 08 §10's; those marked **(j)** are this document's judgement, made without measurements. "Not established" stands until the owner spike reports.

| # | Risk | Likelihood | Impact | Mitigation | Owner spike |
|---|---|---|---|---|---|
| RK-01 | Google Play rejects or later removes the app over the accessibility API | Medium (R1) | Critical (R1) | Stricter disclosure route (D3); JT-PRIV-12 published; fewest events (JT-PRIV-10); the keyboard keeps a listing alive | S1 |
| RK-02 | Policy was read as excerpts and is wrong or changed; the 29 October 2026 text is unread | Not rated (R19) | Medium (R19) | Read and archive every page; read again before each submission | S1 |
| RK-03 | Review time or a rejection cycle delays M1b | Not established | High (j) | Start S13b and S1 first; M1a does not wait | S1, S13 |
| RK-04 | Advanced Protection on Android 17 blocks the service and may remove a grant already given | High for those users (R2) | High for them (R2) | Detect it, lead to the keyboard, say why (JT-REL-06) | S4, S9 |
| RK-05 | Makers force-stop the app and take its accessibility access | High on Xiaomi, Huawei, OnePlus, Oppo; medium on Samsung (R3) | High (R3) | Health, prevention, "Bead is off" everywhere it can show; presence published per maker | S4 |
| RK-06 | Starting the microphone from the Bead is refused on some phone or tightened later | Low–medium (R4) | High (R4) | Always a typed service; start path per phone; where the Bead is refused, a small capture screen or a transparent start that S3 cleared, and Health names the phone | S3 |
| RK-07 | First audio takes longer than 150 ms after the Bead responds | Not established | Medium (j) | Measure start-up first; prepare at focus if allowed; "Starting…" | S3 |
| RK-08 | Commits misbehave in particular apps | Medium (R5) | Medium (R5) | The app's own signal; the ladder; compatibility pack; badge | S2 |
| RK-09 | Many apps give no signal, so many dictations end *Check it* without Undo | Not established | High (j) | Ceiling in T3; profiles prefer a rung that can be confirmed; rates published per app | S2 |
| RK-10 | No composing text on the Bead path; live text feels worse than a keyboard's | Certain (R6) | Medium (R6) | Live text panel; true live text in the keyboard; live typing on the Bead path is opt-in (JT-INS-07) | S2, S9 |
| RK-11 | The paste rung replaces what the user had copied | Certain when used (R7) | Low–medium (R7) | Low on the ladder; sensitive, self-clearing, announced; JT-INS-05 | S2 |
| RK-12 | Builds installed outside Play meet extra walls | High (R8) | Medium (R8) | All testing through Play tracks | S13 |
| RK-13 | The Bead draws over the lock screen or shade | Medium if not handled (R9) | High (R9) | Just Talk hides it; checked per maker | S2 |
| RK-14 | The user's words appear in a screen share | Not established | High (j) | S12's marking; the "Presenting" rule from M1b, in meeting apps and when another display is connected; say what cannot be detected | S12 |
| RK-15 | Android's consent text sounds alarming and users refuse | High (R10) | High (R10) | Staged grants, each useful alone; practice first; plain disclosure; Receipt, Access log; D1 | S1; T7, T9 |
| RK-16 | The platform's language model cannot be called from the keyboard or the Bead | High (R11) | Medium (R11) | Not part of the plan (brief §7.2) | None |
| RK-17 | Android 17's memory limiter kills the engine | Medium (R12) | High (R12) | Memory tiers; unload after idle; a separate process, which helps only if the limit is per process | S5 |
| RK-18 | Android 17's audio hardening silences the cues | High if ignored (R13) | Low–medium (R13) | Play them from the typed service; a haptic with every cue | S3 |
| RK-19 | Another app holds the microphone | Medium (R14) | Medium (R14) | Voice-recognition source; detect silence and say so (JT-CAP-08) | S3, S8 |
| RK-20 | A Bluetooth headset delays the start and clips first words | Certain if switched to automatically (R15) | Medium (R15) | Phone microphone by default (JT-CAP-06); "Starting…" | S3 |
| RK-21 | Key filtering clashes with another service or swallows keys | Medium (R17) | Low–medium (R17) | Off until set; three keys at most in M1b; each later trigger proven first | S2, L1 |
| RK-22 | A live update is judged misuse | Medium if misused (R16) | Medium (R16) | Only while a session runs away from the Bead | L2 |
| RK-23a | Banking apps hide their boxes from us | Medium (R18a) | Low (R18a) | Offer the keyboard; never work around it | S10 |
| RK-23b | Banking apps refuse to run while the service is on | Varies by country (R18b) | High for the Bead (R18b) | Bank mode; first-run advice (D21); published list | S10 |
| RK-23c | One bank group rejects a keyboard it does not know | Low, certain for its customers (R18c) | Medium for the keyboard (R18c) | Hand back on every exit; dictate inside the app | S10 |
| RK-24 | The default model misses T4 or the bar on mid-range or low-memory phones | Not established; published figures point to a miss with one decode | High (j) | Decode while speaking; smaller default per class; JT-QA-02 | S5 |
| RK-25 | The default model needs more memory than a 4 GB phone gives | Not established; two reports of about 1,000 MB at peak | High (j) | Memory tiers; smaller default there | S5 |
| RK-26 | A model export lowers accuracy without notice | Happened once: the defect fixed on 14 December 2026 **[source]** | High (j) | Pinned files and rollback; the harness runs on every update | S5 |
| RK-27 | Rules-only Tidy is not enough: free-form corrections stay in the text | Likely (j): rules fixed none in the one published evaluation | Medium (j) | Honest copy; *Try another Mode › Clear*; "How tidy?" | S6 |
| RK-28 | A language model used for Rewrite answers the dictation or drops a negation or number | Known failure (research 09 §4.1) | High (j) | Faithful guard; original kept; diff shown | S6 |
| RK-29 | Biasing does not help, or inserts names nobody said | Not established | Medium (j) | Replacement; Fix it once; a model with key terms for English | S7 |
| RK-30 | The overlay cannot be used with TalkBack or Switch Access | Likely for swiping in Google's TalkBack, unless the window's root presents itself as a floating action button **[source]**; otherwise not established | High (j) | That class name on the root, if S8 passes with it; external key, tile and keyboard; the Accessible set-up | S8 |
| RK-31 | More than two taps into the Just Talk keyboard on common keyboards | Not established | High (j): the only way into other apps on Android 10–12, about 20% of devices for 11 and 12 alone (research 04 §2.13) | Say the real count; S11; D17 at the end of M1a | S9, S11 |
| RK-32 | The name cannot be used | Not established; not cleared | High (j) | Clear it before any public listing; keep it out of ids | S13 |
| RK-33 | A licence blocks a model, data or library | Medium (j): several are unverified | Medium (j) | Licence register; ranked alternatives from S5 | S13 |
| RK-34 | A rival changes between releases and the scorecard cannot be repeated | Likely (j) | Low–medium (j) | Record version and settings; publish the method | S5 |
| RK-35 | The clip set is too small for the published bar | Medium (j) | Medium (j) | Minimum clips and speakers; intervals published | S5 |
| RK-36 | Side features start before the core loop is measured | Medium (j) | High (j) | Exit measures gate each milestone | None: owner |
| RK-37 | The accessibility shortcut does not bring the service back on some maker | Not established | High (j): Bank mode then needs a trip through Settings | Guided path; published per maker | S4 |
| RK-38 | The service slows typing or drains the battery when idle | Not established | High (j) | Fewest events; only the starter model loads when a text box gains focus, the default one too where you dictated recently; T12 gates every feature release | S15 |

## 8. Open questions for the brief

None at revision 4.
