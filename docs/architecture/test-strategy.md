# Test strategy and quality bar

**Status:** follows design brief revision 4. Nothing here has been run on a phone. Every pass line is a target. Only the preview app's own checks have run so far (§3.4).
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4, mainly §2.1, §7.0 and §16. The brief wins.
**Read this if you are…** building a component, setting up the test phones or the build server, or deciding whether a release may ship.

This document owns how the tests of brief §2.1 are measured, how the test phones are used, the lab, the head-to-head protocol and the release gates. Component checks stay with their owners:

| Subject | Owner |
|---|---|
| Insertion cases, matrix, gates | [`insertion-engine.md`](insertion-engine.md) §6.3, §13 |
| Clip set, speech metrics, engine checks | [`speech-pipeline.md`](speech-pipeline.md) §9–11 |
| Text sets, edits formula, text gates | [`text-pipeline.md`](text-pipeline.md) §16 |
| Fault checks ARC-1 to ARC-10 | [`overview.md`](overview.md) §14 |
| Service, overlay, manifest | [`android-integration.md`](android-integration.md) §14 |
| Bead | [`../ux/bead-spec.md`](../ux/bead-spec.md) §19 |
| Journal, Health, force stop, Bank mode | [`reliability-health.md`](reliability-health.md) §12 |
| Receipt, Access log, storage, diagnostics | [`data-privacy-security.md`](data-privacy-security.md) §12, §15 |
| Skins, bindings, imports | [`../product/modes-and-customization.md`](../product/modes-and-customization.md) §12.5, §13.4, §14 |
| Spikes S1–S16 and L1–L9, phone pools, markets | [`../product/roadmap.md`](../product/roadmap.md) §3–4 |

**Marks.** **[source]** read in platform source. **[vendor]** vendor documentation. **[reports]** user or community reports. **[spike Sn]** to prove in that spike. **†** proposed here, to be reset by a spike or the first runs.

## 1. What "done" means

**A feature is done** when:

1. every brief promise behind its ID has a named check, here or in its owner document, and the check passes;
2. it passed on the worst of the three reference phones, not on average, unless the test names one phone;
3. each Android behaviour it relies on has a dated result from one of our phones;
4. every way it can fail ends in a state the brief names (*Inserted*, *Check it*, *Kept*, *Cancelled*, *Problem*) or, when there is nothing to type, in the line "No words found · Try again" or "Nothing left to insert · Use original", never in silence. A session in which nobody spoke is no failure: it ends silently, or with one spoken line under a screen reader, and leaves a quiet row in History (brief §6.3);
5. it keeps the floors of accessibility §2.

**A release is done** when the gates in §11 pass on the build Google Play delivers. *Release* here means a feature release; an urgent fix has its own, shorter path (§11.1). A number not measured counts as a fail. Changing a target means changing the brief, before the run.

## 2. The scorecard

One row per test, per reference phone. "First" is the first milestone it gates; it gates every later one too.

| Test | How it is measured | Sample † | Pass | First |
|---|---|---|---|---|
| **T1** offline and private | (a) Aeroplane mode, each surface, with the starter model and again with the downloaded one where that phone gets one. (b) Default set-up, models downloaded, network on: a capture on the phone that names the app behind each connection, from the press to 60 s after the result; then the same run with a VPN on. (c) The same capture over a first day of use | 20 per surface; 20 without a VPN and 20 with one; one day | (a) All produce text. (b) All produce text, with 0 bytes from Just Talk. (c) Only destinations in the JT-PRIV-11 table, and no audio, text or identifier in what was sent. Android's own backup and Google Play's traffic are left out of the count; that table names them | M1a |
| **T2** killed mid-sentence | Kills at random moments while a known clip plays: 40 app process, 40 engine process, 10 force stop, 10 reboot | 100 per phone, split across surfaces | Every session is in History with its words; at most the last 1 s of audio is missing (JT-CAP-03) | M1a |
| **T3** it lands | The lab's run (§4) on the release build, and the long runs of insertion-engine §13.2: 50 messages in one open chat, in each of the six chat apps the [complaint ledger](../research/00-complaint-ledger.md) names (C-01.R5), and a 20-minute dictation in each of two text boxes | 50 apps; each long run once per phone | 0 lost, 0 duplicated, every result one of the three, in the long runs too. In the 50-message runs the text is in the visible box all 50 times; an app that misses this ships with the learned start at paste or the badge, and is named on the compatibility page. The three rates and *sent but absent* (§4.2) published; *Check it*, and *sent but absent* outside those runs, at or under the ceilings S2 sets | M1b |
| **T4** release to text | Ten-second clips through a loudspeaker, half with no pause over 300 ms, network off, model loaded. Clock: finger release or Done, to the words drawn in the text box | 100 per phone | On the mid-range Samsung p50 under 0.6 s; p95 under the limit S5 sets. The other two phones, and cold starts (§7.1), are reported apart | M1a |
| **T5** twenty minutes | A 20-minute reading on an idle phone set to its shortest screen timeout, then one with notifications, app switches and a call (which pauses it; the tester resumes). Both have a 60 s pause in them | 2 per surface | Completes with no segment missing; in History | M1a |
| **T6** first audio | Bead press, phone microphone. Clock: the press is classified, to the first frame of real audio, not zeros. Reported beside it, with no limit: time from touch-down, and starts from the keyboard, tile and external key. Runs with a screen reader on are reported separately, because Just Talk waits for its speech to end | 200 presses per phone | p95 under 150 ms | M1b |
| **T7** first minutes | A person follows only what the screen says, and is filmed. (a) Tap Install, to the first dictation inserted in another app. (b) First open, to the first dictation inside the app, one permission. Wi-Fi at a recorded 50 Mbit/s †. The larger model's download is held back so that it cannot finish | 5 fresh installs per phone | (a) Under 2 min. (b) Under 60 s | M1a with the keyboard; M1b with the Bead |
| **T8** accuracy | §5. Scored apart: short takes answered by the starter while the default model loads (speech §4.5) | Whole clip set | Published per group; the starter's takes beside the warm figure, with the share of dictations that took that path. From M2, no default tier loses on word errors or on edits per 100 words; M1a and M1b follow §5.2 | M1a |
| **T9** found at first sight | Moderated, first-time users, no hints. Clock starts when the Bead first appears | Two rounds of 5; one round of 5 with TalkBack | 5 of 5 in each round: within 10 s, or 30 s with TalkBack | M1b |
| **T10** Tidy adds nothing | Whole clip set, the Clean and Edits sets, 10,000 generated utterances | Every build | 0 words added; 100% of Clean unchanged, command words in their ordinary sense included ("trial period", "colon cancer", "a new line of shoes"), in every language that has commands | M1a |
| **T11** still there after a week | First run and prevention card done, then seven days of ordinary use, app never opened, charged once a day. A tester focuses a text box three times a day | 1 run per phone | At every check the Bead appears, or a notice, the tile or the keyboard had already said it was off. A maker whose phone silences all three is named as a published exception, and the app says so when it is opened; this does not block | M1b |
| **T12** idle cost | §7.2 | §7.2 | No typing slow-down as §7.2 defines it; battery under the limit S15 sets, then published | M1b |
| **T13** Word for word | Moderated: "make WhatsApp keep exactly what you say" | 5 first-time users | 5 of 5 † within 60 s | M2 |

**What a clean run proves.** After *n* independent runs with no failure, the true failure rate can still be about 3/*n* (95%): 14% after 20 runs, 3% after 100. Five people out of five shows only that at least about 55% would succeed. So every zero is published with its *n*.

**When a people test misses.** Fix the design and start again with five new people. Never add a sixth, and never reuse a participant.

**The accessibility step (M1b).** Five † first-time users switch on accessibility access from first run, with no help. The phones include a OnePlus from the maker set (roadmap §3.1). Pass: at least four of the five finish (complaint C-02.R7).

**Unwanted microphone starts (M1b)** are counted and published per phone, with no limit set: a finger that rests on the Bead before it drags opens the microphone by design (brief §6.3). The count is every dictation that a touch opened and in which nothing was said, during T7, T9 and T11.

## 3. Layers and devices

### 3.1 Layers

| # | Layer | What it settles | Runs on | When |
|---|---|---|---|---|
| 1 | Text-stage unit tests | Each pure stage does what its table says | Build server, plain JVM | Every change |
| 2 | State and contract tests with fakes | Session, journal, insertion judge, registry, validators, engine contract | Build server, plain JVM | Every change |
| 3 | Real engines, file-fed | The contract and the 100-clip set (speech §10) | One phone; nightly on three | Engine or capture change; nightly |
| 4 | Fixture apps with the real keyboard and the real service | Every kind of text box, every failure we can provoke | Emulators: keyboard on Android 10–17, service on 13–17; nightly on phones | Every merge; nightly |
| 5 | Instrumented overlay and accessibility | Windows, focus, nodes, looks, touch bounds | As layer 4 | Every merge; nightly |
| 6 | Compatibility lab | Real apps | Phones | Weekly and per release (§4) |
| 7 | End to end | Speech in the air to words in a real app; the scorecard | Reference phones | Every release |
| 8 | People | What no script can judge (§12) | Labs, homes | Per milestone |

A bug found in layers 6 to 8 is first reproduced lower down, as a golden file or a fixture screen.

### 3.2 Golden files

- One file per case: input, locale, settings, expected output, one line saying why. Clock, locale and random seed are fixed.
- The expected output is written by a person before the rule exists. No tool accepts all new outputs at once.
- Each language with spoken commands has goldens that use every command word in its ordinary sense (brief §7.3).
- Changing an expected output needs a second reviewer and a changelog entry (JT-ENG-05).
- A reported text bug becomes a golden in invented words, never the reporter's.
- Random utterances check properties: Tidy's output is words of its input, in order, with only a corrected word moved into the place of the one it corrects (brief §7.3); a stage run twice changes nothing more; no stage exceeds its time budget.

### 3.3 Engine contract tests

One suite runs unchanged against every engine behind JT-ENG-01: bundled, remote and fake.

| Label | Assertion |
|---|---|
| JT-QA/E1 | Capability flags are true: an engine flagged for live text produces it; one flagged on-device opens no connection |
| JT-QA/E2 | Silence, room noise, the open sound or a haptic alone, and an empty take return no words, not an error. Music is measured apart (§5) |
| JT-QA/E3 | After a cancel, or once a fallback has been used, a late answer changes nothing in the text box. A late Rewrite waits in History (JT-ENG-02) |
| JT-QA/E4 | Missing key, refused key, no connection within 3 s, no answer within 15 s, a Rewrite over its limit (1.5 s on the phone, 3 s with a key), malformed answer, lost process, wrong hash: each returns its own typed failure |
| JT-QA/E5 † | A pinned on-device model gives the same text for the same file twice |

The fakes can be slow, silent, wrong, late or dying. Remote engines run against a local stand-in server on every change, and against the real providers weekly †, with our own key and clips; a weekly failure warns but does not block.

### 3.4 Fixture apps

Built with `:tools:insert-rig`, starting from the preview's `fixture/` app; never shipped; each with its own package name so that per-app memory (JT-INS-04) is exercised. Insertion-engine §13.1 lists the misbehaving screens; these are the well-behaved ones.

| Fixture app | Text boxes |
|---|---|
| Android views | Single line, multi-line, search, web address, email address, number, phone, suggestions list, password, visible password, one-time code; each also inside a dialog, a bottom sheet and split screen |
| Compose | The same kinds |
| Web view | `input` of each text type, `textarea`, rich editor, a box inside a frame, a one-time code split over six boxes, a six-digit box not marked as a code, a password box whose "show password" button turns it into plain text |
| Flutter; React Native | Single line, multi-line, masked |
| Self-drawn | A canvas with an input session; one without; a key-driven screen that accepts key events only |
| System | A notification that accepts replies, posted by the fixture |

Each screen reports its true content on a channel Just Talk cannot see. After every write the rig compares that truth with the outcome shown and checks that nothing outside the caret or selection moved. In masked boxes the Bead never appears and no content is read; the same holds for one-time-code boxes as far as S2 shows they can be recognised. The unmarked six-digit box gets the tab, like any number box. The password box shown as plain text gets the tab, and Just Talk asks before it reads anything there; a Yes for a browser does not cover such boxes.

**Running beside the real service.** A test can run beside the real accessibility service. The preview's CI does so on a virtual Android 15 device: it starts the test first and switches the service on afterwards ([`../product/preview-to-design.md`](../product/preview-to-design.md) §2.1). Two open-source projects had found that instrumentation could not (research 14, design implication 12). Android's UI test driver needs care: it suppresses other accessibility services unless its do-not-suppress flag is set **[vendor]** (preview-to-design §7; the research did not check this). The preview does not use that driver. The rig follows the preview's order and sets the flag wherever it uses the driver. Where that does not work, a debug-only broadcast sends a fixed string through the real service. **[spike S2]** confirms the flag. Either way, the truth comes from a screenshot or the fixture's own report, never from the driver or the service.

### 3.5 Overlay and accessibility tests

The owners' criteria run as code. Every merge also compares screenshots of the five looks × shipped skins × light and dark × motion on and off, at 28, 56 and 96 dp; a difference needs a designer's approval.

### 3.6 Reference phones

A flagship, a mid-range Samsung and a Xiaomi with 4 GB of memory. Roadmap §3.1 sets the pools; S5 names the models.

- Four units † of each: one for T11, two for the paired runs of §7.2, one for everything else.
- Bought retail, maker's defaults, not rooted. Firmware, battery health and free storage are recorded with every run.
- Models stay fixed within a milestone. A replacement is measured beside the old one for one release.

### 3.7 Versions

| Android | What must work | Test phones | Depth |
|---|---|---|---|
| 10, 11, 12 | Keyboard, in-app, tile; the Bead absent and explained | One on Android 10; Pixel, Samsung and Xiaomi on 11–12 | Keyboard and in-app script; the tile with both choices of `surfaces.tile.without_bead` (android-integration §14, criterion 18) |
| 13 | Everything; oldest Bead version | Pixel | Full |
| 14, 15 | Everything; from 15, a force stop also disables widgets and cancels pending intents (research 08 §7.1) **[vendor]** | Pixel | Short |
| 16 | Everything; the version whose source the research read | Pixel, maker phones | Full |
| 17 | Everything; new background-audio limits and a memory limiter (research 08 §4.1, §7.3) **[vendor]**; on one vivo phone two messaging apps restarted input twice and lost text a keyboard sent (research 14 §3.1) **[reports]** | Pixel | Full, with Android's audio-hardening test switch set to *throw* (research 08 §4.1, §10 R13) |
| 18 (in beta since December 2026 **[vendor]**) | Nothing promised yet; what breaks is recorded | One Pixel on the current beta | S2, S3 and the memory step of S5, at the first beta and at the one Google calls platform-stable |

Full and Short are F and S in insertion-engine §13.2. About a third of devices are older than Android 13 (press coverage, research 04 §2.13), so the first row matters. The first release after Android 18 is final has passed the Full script on it.

### 3.8 Makers

| Maker | Why it is here | Must be run there |
|---|---|---|
| Samsung | Most-named in the reviews (67 mentions, research 12 §8); puts apps to sleep **[reports]** | Everything |
| Xiaomi | Autostart and battery limits **[reports]** | Everything |
| Oppo, OnePlus | Services killed at screen-off (an old Oppo model); settings reset by updates (OnePlus) **[reports]** | Microphone start, revocation, T11, force stop, accessibility shortcut, notification replies; on a OnePlus, the accessibility step (§2) |
| vivo, Honor | Each gets its own prevention card only once the steps are tested on one of its phones; until then Android's own battery step is shown (JT-REL-08) | The card's steps, if a phone can be had |

These reports are partly dated and unchecked on 2026 firmware (research 08 §7.2, §13); S4 replaces them. Tablets, foldables, ChromeOS and Samsung DeX are tested in M3, with spike L3; support for any of them is claimed only after speak, land and undo pass there (brief §13).

**Emulators** are evidence for logic, layout, nodes and plain-Android input; never for microphone start, latency, memory, battery, heat or makers.

**Installs.** Every gate runs on a build from a Google Play test track. Sideloaded builds meet extra walls (research 08 §6.2) and extra objections from banking apps (research 11).

### 3.9 Memory pages of 16 KB

Google Play requires every native library in an app to support them **[vendor]**; S1 reads the deadline again. The speech runtime is by far the largest one.

| Label | Check | When |
|---|---|---|
| JT-QA/B1 | Every 64-bit native library in the package has its load segments aligned to 16 KB, and the package passes `zipalign -c -P 16`. The second check alone does not look inside the libraries | Every change |
| JT-QA/B2 | On an emulator image with 16 KB pages, the app loads a model and transcribes a clip | Every release |

## 4. The compatibility lab

### 4.1 Choosing the 50 apps

The research has no ranking of apps by use. S2 picks one public source per launch market (D23): the United States, the United Kingdom and India for M1b, plus Germany, Spain, France and Brazil for M2. The list serves T3 and the commit matrix (S2); T2 does not use it. Then, by rule:

1. Leave out, with the reason recorded: apps with no text box, keyboards, launchers, apps where a shipped rule hides the Bead (password managers and meeting apps, for example), and apps we cannot get a test account for. Banking and payment apps go to §4.4.
2. Merge the markets' rankings by average rank and take the first 50. An app missing from one market's list counts there as one place below its last †.
3. Freeze the list for the milestone. Redraw it for the next one; an app that drops out is tested once more.
4. Test the hard cases as well (insertion-engine §13.2; research 12 §9), **but report them apart**. T3's rates cover the 50 only.

Ranking, exclusions and list are published with the results.

### 4.2 What is recorded

One row per run:

- **Where:** app, phone, firmware, Android, Just Talk and keyboard versions; install source; date; script version.
- **What:** kind of text box, editor family, case, rung, clipboard allowed or not.
- **Truth:** the box before and after, from a screenshot; *lost* (neither in the box nor kept), *sent but absent* (*Check it*, and the text is not in the box), *doubled*, *altered elsewhere*.
- **Claim:** outcome, evidence seen, ms to visible, ms to verdict, badge shown beforehand or not.
- **Bead** (S16; JT-BEAD-04/A1): shown or not; at rest, clear of the caret line, the keyboard and the send button where the app exposes them; any clash with the back gesture.

Only fixture sentences are dictated, between accounts we own.

### 4.3 Load and cadence

At 10 s a run †, the full matrix (15 cases × 20 runs × 50 apps) is about 42 hours per phone; the short one (5 cases × 5 runs) is about 3.5. The long runs (§2, T3) add about an hour and a half per phone: 300 messages, then 40 minutes of dictation. Hence:

| Trigger | Run |
|---|---|
| Weekly | Short, one phone, every listed app whose version changed, and every app named in a "This app refused" report since the last run (brief §10.5) |
| Release candidate | Short on all; Full for any app whose result or version changed, or whose rung code changed; the long runs on the three reference phones |
| Milestone; new Android version | Full on all |

### 4.4 From runs to the compatibility pack

Insertion-engine §6.3 owns the pack's contents, its second-person review and the public compatibility page made from it. The page is live from M1b and gives a date and a result for every app and bank tested (brief §10.5). A script turns the run rows into the pack:

- **JT-QA/C1** The same rows always give the same file, byte for byte. Every entry carries its run ids; one without them fails the build.
- **JT-QA/C2** A rung becomes an entry's starting rung only if it lost, doubled and altered nothing, and nothing was *sent but absent*, in at least 20 runs on every phone tested.
- **JT-QA/C3** Where runs or phones disagree about the best rung, no entry is written, the phone learns for itself (JT-INS-04), and the case is flagged for a person.
- **JT-QA/C4** An entry not re-run for two releases † is marked "last checked ‹date›" on the public page.
- **JT-QA/C5** With the pack removed, still nothing is lost or doubled.

**Bank matrix (S10).** Kept apart, because the question is whether the *bank* works. For the main banking and payment apps of each launch market: service on, off, and off after a restart; keyboard not enabled, enabled, and selected; Play-installed and, for two apps †, sideloaded. Also, where the app has one: a payment approval that arrives as a push while the service is on, and whether it can still be completed after Bank mode. An app that still refuses is tried once with Just Talk not installed. The tester is that bank's customer; we record opened, signed in, refused and the message shown, never a credential. The result goes on the compatibility page and feeds Bank mode and D21. Repeated each quarter †.

## 5. Speech quality and the head-to-head

Speech-pipeline §10 owns the clips, their number, the held-out fifth, the metrics and the interval. The groups scored and published apart are the brief's: quiet, noisy, whispered, accents, names, numbers, two languages and, where volunteers agree, atypical speech. English comes first, with accents from each M1b market. M1a also offers any other language whose engine has passed S5, and that language is then scored too. For India, M1b is judged on Indian-accented English; Hindi and Hindi mixed with English are measured on the bench and reported from M1b, and become a gate only when an engine on the phone is offered for them (D23). German, Spanish, French and Brazilian Portuguese join for M2.

Clips of music, with and without singing, are in the set as well. How often they give text is published and never stops a release (brief §2.1): a detector that keeps whispers may also let singing through.

Groups are never averaged: in one study two systems tied on quiet speech (7.4% and 7.3% word errors) but scored 34.7% and 8.8% on 16 whispered clips from one speaker (research 09 §3.2, log 10).

### 5.1 Protocol

| Label | Rule |
|---|---|
| JT-QA-01/1 **Rivals** | Measured on every feature release: Wispr Flow, Gboard voice typing and the leading open-source voice keyboard. The last is the most-starred maintained one on the day a milestone's testing starts, and it stays the rival until the next milestone (brief §2.1). Its name, star count and version are recorded. Before M1a testing, S5 uses whichever leads when it runs. Public apps only, never a private interface (brief §14). |
| JT-QA-01/2 **Set-up** | Current store version, fresh install, a new user's defaults, same phone. Version, date, plan and settings are recorded. If a maker documents a better setting for a clip group, that is a second row, for us as for them. |
| JT-QA-01/3 **Sound** | One loudspeaker at a fixed distance, a second for noise, the phone's own microphone, equal measured level at the phone. Just Talk is played the same way: file-fed numbers never appear beside a rival's. |
| JT-QA-01/4 **Order** | Random clip order, products interleaved, three plays † of each. Every play counts; no retries. |
| JT-QA-01/5 **Network** | One Wi-Fi network, delay and speed recorded; then a pass in aeroplane mode. A product that gives nothing offline is shown as "does not work offline", not as an error rate. |
| JT-QA-01/6 **What is scored** | The text that ends up in a plain fixture box. An empty box means every word is wrong, and counts as a failed dictation. |
| JT-QA-01/7 **Scoring** | One script for all, references frozen first. Two people who cannot see the product name re-score 10% † by hand. If they differ from the script on more than 2% † of words, it is fixed and every product re-scored. |
| JT-QA-01/8 **Time** | From release (or the product's own stop) to the last change of the text, from a screen recording at 60 frames a second or more. |
| JT-QA-01/9 **Verdict** | Written before the run. A product *loses* a row when the 95% interval of the difference, resampling speakers, lies wholly on the worse side. Otherwise the row says "no clear difference". |

For rivals we report word errors, edits, release-to-text and T5, plus peak memory, battery and heat where these can be read from outside. At each milestone they also do the short lab run (§4.3), scored only as arrived, lost or doubled †. A cell that cannot be measured says so. At 15 s a play †, seven groups of 50 clips, three plays and four products take about 18 hours per phone and language; atypical speech comes on top.

Before the first run, each rival's terms are checked for limits on automated use and published comparisons (**not established**).

### 5.2 What a result changes

**JT-QA-02/1** The table of defaults per language and phone class is generated from the scorecard file, and so is the onboarding sentence for each. Neither is edited by hand. From M2, a tier with a losing row cannot be the default there. In M1a and M1b the on-device engine is the only one, so a losing row is published and first run says so for that language, but it does not stop the milestone (T8).

### 5.3 Publication

One page per feature release, generated from the result files: every row of §2 that applies for Just Talk, the rival rows of §5.1, counts, intervals, phones, versions, dates and settings. Rows we lose come first. Per-clip scores can be downloaded; audio only where the speaker agreed. A maker who shows us an error gets a dated correction. No rival is named in the store listing, and every claim there needs a passing test behind it and states its limit in the same sentence (brief §14).

## 6. Kill, revocation and chaos tests

Each row runs on every surface that exists at that milestone, on the three reference phones; † rows also on Oppo and OnePlus.

| Label | What we do | What must be true after |
|---|---|---|
| JT-QA/K1 | Kill the app process at a random moment of a dictation | Session in History, at most 1 s lost, recognised and tidied on the phone; nothing goes to a remote engine or language model until the user taps. With "keep nothing" on, the words are offered once, then deleted (JT-CAP-03). Whether the Bead returns by itself: **[spike S4]**. |
| JT-QA/K2 | Kill the engine process, or take its memory | Bead stays; the same dictation completes. Two losses in one session end in *Problem* with playable audio. |
| JT-QA/K3 | Kill between the write and the verdict | Never a second write (ARC-4). History says *Check it*. |
| JT-QA/K4 † | Force stop | Android switches the service off **[source]** (research 08 §7.1). The first Just Talk surface opened says the Bead is off. Words are safe. Whether tile and keyboard still run: **[spike S4]**. |
| JT-QA/K5 † | Switch the service off in Settings while the app lives, idle and mid-dictation | "Just Talk was switched off" within 2 s †, or, if the accessibility shortcut is set up, the silent, neutral notice that names it; a running dictation is kept (JT-REL-07). |
| JT-QA/K6 † | Bank mode, then back by the accessibility shortcut | As android-integration §14, criterion 10. |
| JT-QA/K7 † | Reboot, app update, system update and a swipe from Recents, idle and mid-dictation | The Bead returns with nothing tapped (JT-REL-10); the session is recovered; a system update triggers the prevention re-check. Where a maker treats the swipe as a force stop, K4 applies instead. |
| JT-QA/K8 | Cut the network before the press, mid-speech, at release; make it slow but alive | On-device text after 3 s without a connection or 15 s without an answer; Tidy text when a Rewrite passes its limit; and it says so. In a language no on-device engine covers well, the audio is kept with *Try again* (JT-ENG-02). |
| JT-QA/K9 | Incoming call; screen off; a password box takes focus; another display is connected (Bead only); an app where a shipped privacy rule or Presenting hides the Bead comes to the front (Bead only); another app takes the microphone; microphone switched off in Quick Settings; from M1b, the microphone in use disappears, or a new one is connected; a start during a call | Audio so far is kept, the reason is shown, and the Bead never says *Listening* while no sound arrives. A password box, another display and such an app also hide the pill and any open card, which return when the user leaves; a dictation started in such an app keeps its pill. "Is this your own screen?" shows on the phone's own display, and a tablet's own screen never raises it. Yes carries on; no, or no answer, keeps the Bead hidden while that display is connected. A new start while the question is open asks it first. After no, a start of the user's own from the tile or a key works and shows the pill, and a start by automation (M3) is refused with the reason. When the microphone in use disappears, recording moves to the phone's own and the pill says so; a new one changes nothing (JT-CAP-06). The start during a call is refused with the reason. A pause left for ten minutes ends *Kept*, never inserted (JT-BEAD-02). |
| JT-QA/K10 | Fill storage during a 20-minute take | Stops at the floor, keeps everything, says so (JT-CAP-04). |
| JT-QA/K11 | Memory pressure, battery saver, a hot phone; on Android 17 the memory limiter | Work is shed in the order of speech §9.2. Recording is never shed. |
| JT-QA/K12 | Take away the microphone or notification permission mid-session | Session kept; plain reason given. |
| JT-QA/K13 | Close the app typed into, rotate, split the screen, switch keyboard, switch chat, during *Listening* and *Working*; start again during *Working* | The text goes where the dictation began, or the user is asked "Insert here?" (JT-INS-02). A tap on the Working Bead cancels nothing: it opens the strip "Still writing the last one", with a Cancel button. The second start is refused with the same strip; from M2 a hold on the Bead, or *Start the next one*, is queued, one at most, and each result goes in in order to its own text box (brief §6.2). |
| JT-QA/K14 | Change the clock and time zone during a session and across retention limits | No session lost, none deleted early. |

**The nightly storm.** For 8 hours † a script mixes these events at random with known clips dictated into fixture boxes. One invariant: *sessions with speech = sessions that ended in a named outcome or in one of the two lines of §1, item 4*, with 0 lost, 0 doubled and no open microphone outside a session. The random seed is stored for replay.

**T11** is run twice: with the prevention steps, which is the gate, and without them, which is published. On each phone one of the two runs has Android's accessibility shortcut set up, because the notice is then silent and neutral (JT-REL-07). One project saw 21 of 99 installs lose the grant at least once (research 14 §3.4), so a clean week on three phones is weak evidence; numbers that users choose to send (D13) are the follow-up.

## 7. Speed, memory, battery and heat

### 7.1 During dictation

| Quantity | Method | Limit |
|---|---|---|
| Step times | Each step of overview §5.2, recorded without content (ARC-9). Checked against a screen recording on 20 runs †; if they differ by more than 30 ms †, the recording wins | Each step's share there |
| Cold start | T4 for the first dictation in an app you rarely use, where the default model loads only at the press (JT-CAP-01); T4 with the engine process stopped; T4 after a reboot | Reported. No words lost (JT-CAP-02/S1) |
| Memory | Peak of the app and engine processes over a 10-minute take, sampled twice a second | Engine: speech §9.2. App process at idle: S15 sets it |
| Battery | 10 minutes of continuous speech, 3 runs †, unplugged, starting between 80% and 40% charge, aeroplane mode, fixed brightness, room at 20–24 °C †. The same screen without dictation is subtracted | S5 sets it; published per ten minutes |
| Heat | Battery temperature rise in the same runs | At most 3 °C per ten minutes † (speech §9.2) |

A method and a limit for battery are **not established**. S5 adopts the phone's own charge counter only if it agrees with an external meter within 10% †.

A result more than 10% † worse than the last release, on any reference phone, blocks until explained.

### 7.2 Idle (T12)

**Typing.** The most-upvoted performance complaint about one rival is a slower keyboard (research 12 §13). A script types the same 500 characters † through the phone's own keyboard in five apps †, WhatsApp and Chrome among them, service on and off in alternation, 20 pairs. The pairs run in apps with a recent dictation, so the models load while the script types: the default model on the mid-range Samsung, the starter on the Xiaomi. It times key to drawn letter; the same pairs time opening the app drawer and switching apps. *No measurable slow-down* means: the 95% interval of the difference includes zero **and** its upper end is under 5 ms † per key. The second half stops a merely noisy test from passing. The first 10 s † after focus are judged apart, against the same limit.

**Battery.** Two units of one model side by side, service on in one, off in the other. Both get the same scripted day: 100 † text-box focuses, no dictation. The roles swap daily for six days †. The upper end of the 95% interval of the daily difference must be under the limit S15 sets. Half the text boxes are in apps with a recent dictation, so that both the starter and the default model load at focus (JT-CAP-01). S15 also runs it with no model loaded, with the starter alone, and with shake to bring back switched on.

**At rest.** Once the idle unload time has passed (5 minutes †, speech §4.5): no engine process, no foreground service, no recorder, no wake-ups caused by Just Talk. JT-REL-03/S1 repeats this over 24 hours.

## 8. Accessibility

[`../ux/accessibility.md`](../ux/accessibility.md) §2 and §13 own the floors, scripts and people. For a release:

- The floors that can be automated (JT-ACC-01 to 14) run on every merge.
- The TalkBack, Switch Access, Voice Access and keyboard-only scripts are run by hand every release.
- Whether these tools can enter and leave an accessibility overlay at all is **[spike S8]**. If not, the fallback in roadmap §4.8 applies and T9 changes in the brief first.
- Before M1b leaves beta, the paid panel has done every task on their own phones. A finding that stops a task blocks the release.

## 9. Privacy checks

All automated. One hit blocks a release (§11.2).

**The canary** is a fixed list of invented words, used as dictation, names, app title, clipboard, surrounding text and provider key. It passes through every surface and every failure in §6. A scanner then looks for each word as UTF-8 and UTF-16, lower-cased, URL-encoded and base64.

| Label | Promise | Check | When |
|---|---|---|---|
| JT-QA/N1 | No words in logs or diagnostics (JT-PRIV-05) | 0 hits in the device log, our log, crash records, metrics, notifications, tile text and the "Report a problem" bundle. No dictation is ticked beforehand; the bundle holds words only if the user adds a dictation or a picture by hand (brief §10.5) | Every merge with a fake engine; nightly on phones with a real one |
| JT-QA/N2 | Same, at build time | The type, logger and exception rules of JT-PRIV-05/1 are build checks | Every change |
| JT-QA/N3 | Nothing leaves in "offline only" (JT-PRIV-02) | With every optional feature of the milestone set up, turn it on and trigger every row of the JT-PRIV-11 table: `:core:net` refuses each call (ARC-6), the phone's recogniser is not offered, and the capture shows 0 bytes from Just Talk. Outside this switch: Android's own backup, checked against its own setting (JT-SYNC-01); Google Play's own statistics; and what the user hands to another app or a file | From M2, every merge; capture nightly |
| JT-QA/N4 | Known destinations only (JT-PRIV-11) | A network client outside `:core:net` fails the build. The nightly capture reaches only destinations in the published table. From M2, plain http is refused as JT-PRIV-02/A2 says | Every change; nightly |
| JT-QA/N5 | Offline edition (D9) | ARC-7 on the built package; then T1 on it | Every M3 build |
| JT-QA/N6 | Dormant outside text boxes (JT-PRIV-08) | Replay 10,000 † recorded window and click events with no text box focused: 0 node reads, 0 database writes, no window, no model load (ARC-8) | Every merge |
| JT-QA/N7 | Pause (JT-PRIV-08) | The same replay with text boxes focused and Pause on: the same zeros, and no new Access log row. The input channel is closed; any call that still arrives is dropped unread | Every merge |
| JT-QA/N8 | Fewest events (JT-PRIV-10) | The running service's subscription and flags equal android-integration §3.1 | Every merge |
| JT-QA/N9 | Text changes are ignored unless an insertion awaits its verdict; then only time, window and count are kept (JT-PRIV-10) | Feed events holding canary text, with and without such an insertion; scan memory snapshots, database and logs after the handler returns. Without one, nothing at all is stored | Nightly |
| JT-QA/N10 | Masked boxes, and one-time-code boxes as far as S2 shows they can be recognised; banking, payment and password-manager apps (brief §6.4) | Bead shown 0 times, and content read by the service 0 times, across fixture and web boxes, and in a fixture app listed as each of those three kinds. There, and in a fixture app that a rule of the user's hides the Bead in, the service also types nothing into any box, marked as sensitive to accessibility tools or not: a dictation started from the tile, a key or, from M3, automation ends *Kept*, with Copy, and says why (brief §6.4). The Just Talk keyboard works there as in any app. History keeps nothing from the three kinds | Every merge |
| JT-QA/N11 | Access log is complete (JT-PRIV-04) | JT-PRIV-04/A1, after every rig run | From M1b, every merge |
| JT-QA/N12 | Receipt is true (JT-PRIV-03) | JT-PRIV-03/A1 and A3, against a stand-in provider | From M1b for on-device ("nothing"); from M2 for keys |
| JT-QA/N13 | Encrypted; deletion is real (JT-PRIV-06) | JT-PRIV-06/A1 to A3 and A6. After retention expires, after 24 hours in *Recently deleted*, after *Delete now*, *Free up space* or *Delete everything*, and after a "keep nothing" result is dismissed: 0 hits in the decrypted database, its write-ahead file and the audio folder | Nightly |
| JT-QA/N14 | One story (JT-PRIV-09, JT-PRIV-12) | The script of android-integration §14, criterion 14 | Every release |

Two limits. A clean scan does not prove the encryption sound; that takes a security review before M2. Encrypted traffic can be read only in a test build that trusts our certificate; the released build is checked by destination and size.

## 10. Validators, imports and fuzzing

Modes-and-customization owns the rules and their numbers. These tests ask whether the validator is right.

| Label | Check |
|---|---|
| JT-QA/V1 **Skins** | Every shipped skin passes in every build. One crafted file per rule is refused with that rule's label and the measured number; for the wallpaper rule the fallback colours are used instead. |
| JT-QA/V2 **Skins, independently** | Generate 10,000 † random skins. Render every accepted one and measure the pixels: the microphone-open colour appears only while the microphone is open; the edge reaches 3:1 on 20 † backdrops; no two looks share a silhouette; with motion off, *Listening* still differs from *Ready*. A skin that passes the file check and fails the pixels is a validator bug. |
| JT-QA/V3 **Bindings** | Generate 10,000 † random sets, some merged with an App Rule or an import. In every accepted one, a search finds a way to start and a way to cancel. |
| JT-QA/V4 **Crafted packs** | Path climbing, absolute paths, links, nested and doubled entries, wrong hash, a missing or unlisted file, an entry that expands more than 100 times, 501 items, truncation. Each is refused before any item is read. |
| JT-QA/V5 **Crafted items** | Unknown kind, future schema, deep nesting, absurd numbers, broken UTF-8, text-direction tricks in names, a snippet of 20,001 characters, a template of 8,001, four engines in a chain, four steps after a dictation, a Bead of 97 dp. Each is refused or skipped with its reason. |
| JT-QA/V6 **Red switches and secrets** | A pack that tries to add an endpoint, a key, History or audio, to change every red switch of brief §11.1, and to bring in one of each item on the red list of §11.4, such as a replacement of a common word, a number or a negation, a rule that shows the Bead where one hides it, or an entry that inserts a web address, an account number or the clipboard. Endpoint and secrets are refused; red-list items arrive unticked, and no red switch changes until the user ticks it (JT-STU-09, JT-STU-11). Repeated through each preset, a restore, automation and the config folder as each ships. |
| JT-QA/V7 **All or nothing** | Kill the app at 100 † random points while an import is applied: all items are there, or none. The restore point exists, and *Undo last change* returns every value (JT-STU-10). |
| JT-QA/V8 **Round trip** | Export, wipe, import: every item is the same, byte for byte, red switches off until ticked. No item or pack holds a canary key, address or History text. |
| JT-QA/V9 **Old files** | One file of each kind from every released version still opens; the database migrates from every released version with nothing lost. No Mode's level has changed, and the default Mode is the same (JT-TXT-01). |

**Fuzzing.** One coverage-guided target per reader of outside data: item JSON, pack zip, word-list CSV, link and QR payload, config folder, full backup, provider answers, automation calls, and a user's own model file (JT-ENG-09). Each runs 60 s † on every change that touches it and 8 hours † a week. A failure is a crash, a hang over 2 s †, growth over 100 MB †, a file outside the staging folder, a network call, or a database change before the user presses Import. Every failing input joins the permanent set.

## 11. Release gates

### 11.1 Path to release

```mermaid
flowchart LR
  C[Change] -->|layers 1, 2, build checks| M[Merge]
  M -->|layers 4, 5, privacy, validators| N[Nightly on phones]
  N -->|clips, storm, canary| RC[Release candidate<br/>on a Play test track]
  RC -->|lab, scorecard, rivals,<br/>T11 and T12: seven days| G{Gates}
  G -->|pass| S[Staged release]
  G -->|fail| C
  N -->|urgent fix:<br/>automated tests alone| S
  S -->|in stages| P[Scorecard and<br/>compatibility page]
```

T11 makes seven days the shortest time from candidate to release.

**An urgent fix** may ship on the automated tests alone (brief §2.1): everything up to and including the nightly run, on that build. The last scorecard stays published with its own version and date, and the next feature release runs everything.

The stages (5%, 25%, 100% †, at least two days † each) stop on one confirmed lost or doubled dictation, or any words found in a log. With analytics off, the signals are the public tracker, counts people add to a problem report (D13), and Google Play's own install and crash statistics, which have a row in the JT-PRIV-11 table. Staged release and those statistics are background knowledge, not in the research.

### 11.2 Stop-ship list

No waiver, at any milestone, on:

1. a dictation lost or doubled, or text altered outside the caret or selection;
2. *Inserted* shown when the text is not there;
3. the microphone open outside a session, or a cue that says otherwise;
4. a canary hit, an unlisted destination, or content read from a masked box or in an app the privacy rule hides the Bead in (JT-QA/N10);
5. a red switch turned on without the user's own confirmation;
6. a word added by Tidy;
7. a default engine that is worse than in the last release beyond the interval or, from M2, one that loses to a rival;
8. a floor of accessibility §2 broken.

The tests of §2 cannot be waived at a milestone's exit; that would change the brief. Anything else may be waived once, by the owner in writing, until the next release, with a line in the public known-issues list.

### 11.3 Per milestone

Each row adds to the ones above it. Roadmap §4–5 owns scope, spike exits and the other exit measures. B labels are in §3.9, K in §6, N in §9, V in §10.

| Milestone | Tests that gate | Also required |
|---|---|---|
| **Spikes** | None. They set the numbers | Phones, app list and clip set frozen. The same build measured twice shows no clear difference on any row. Every "set by spike" in §2 has a number or a brief change |
| **M1a** closed test | T1, T2, T4, T5, T7 by keyboard, T8 (English, and any other language offered), T10 | Keyboard and in-app script on Android 10–17. Manifest contains no accessibility service. Keyboard insertion in the fixtures and the short lab run: 0 lost, 0 doubled, and no *Inserted* that the truth denies; here the editor's own cursor report, with a matching read, is the proof (JT-INS-01). K1–K4, K7 and K9–K14 on the keyboard and in the app. B1 and B2 (§3.9). N1, N2, N4, N13. V9 starts with the first build |
| **M1b** beta | + T3, T6, T7 with the Bead, T9, T11, T12, the accessibility step (§2); the M1a tests again on the Bead path | Play pre-flight (S1) passed. Every insertion gate. K1–K14 except K8. Bank matrix for the three M1b markets, on the live compatibility page. N6–N12 and N14. V1 for Beacon. Accessibility scripts at entry, people panel before beta ends. Health's counts equal the rig's (JT-QA-03/S1). The Just Talk keyboard passes in a work profile, and neither the Bead nor the tile is offered there (brief §10.6). Unwanted microphone starts counted (§2) |
| **M2** public | + T13; T8 for every launch language; T10 for the five languages that gain commands and Tidy (brief §9) | App list and bank matrix for all seven markets. Each joining market has a licence-cleared engine on the phone for its language, or first run says what that language needs (D23). Engine contract for each provider offered; K8; N3. V1–V8 for skins, bindings, Modes, words, and file sharing. Shake to bring back, once switched on, returns a hidden Bead on every reference phone that has the sensor (brief §11.2). Doubtful-word marks within S14's limits, or off (JT-FIX-01/S1). Guard gates of text §16.3. Security review † closed. First-time-user round repeated in each launch language † |
| **M3** | All, and again on tablets, foldables, ChromeOS and Samsung DeX, each if spike L3 passed for it | N5 for the offline edition. Automation grants and hooks, as L8 allowed. On-device translation only if L9 passed. V2, V3 and V6 for whatever the skin, template and pack editors can produce. A model file the user brings: fuzzed, and refused unless it passes the self-test (JT-ENG-09). Team packs: a changed key, or a signature that does not match, is refused (brief §10.6) |

## 12. What the build server cannot test

| What | Why not | Who and where | How often |
|---|---|---|---|
| Makers switching the service off; their consent screens | Closed firmware, over days | Tester, maker phones | T11 each release; S4 script on new firmware |
| Sound, Bluetooth, rivals, battery, heat | Real air, real hardware | Quiet room, reference phones | Each release |
| The 50 apps | Accounts, updates, moving layouts | Scripts on phones; a person for what breaks | §4.3 |
| Banks | Only a customer can sign in | Volunteers, one per bank and market | Quarterly † |
| T7, T9, T13, the accessibility step | First sight cannot be simulated | Moderated, new people each time | Each milestone; when first run or the Bead changes |
| Assistive technology in daily use | Scripts pass where people get stuck | Paid panel | Before M1b leaves beta, before M2, then yearly † |
| Changed meaning; "as the speaker would want it" | A judgement | Blind reviewers, native in the language | Each new language or model |
| The looks at 28 dp, in sunlight and in grey | Displays and eyes | Five testers | Each new skin |
| Policy and declarations | Google's reviewers decide | Owner, through the test track | Each policy or manifest change |

## 13. Added to the spikes

- **S2, first:** confirm that the UI test driver, with its flag set, leaves the service under test alone. Then the source of the app ranking, and the time per run.
- **S5:** rivals' terms; the battery method; a capture tool that names the app behind each connection, with a VPN on too; how repeatable a loudspeaker run is. If two runs of one product differ by more than the gap we want to detect, clips or plays go up.
- **S15:** whether 5 ms per key is a limit people cannot feel and the rig can resolve.

## Open questions for the brief

None at revision 4.
