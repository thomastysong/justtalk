# Opportunity map: where Just Talk can be decisively better

**Date:** 2026-12-24. **Brief:** written against revision 3 of the [design brief](../00-design-brief.md); the last column was brought up to revision 4. **Input:** the reports in this folder only; no new web research.

**How far to trust this.** Only pages on GitHub were read directly; everything else was seen as search-engine extracts, often of a vendor's own marketing. Nothing was tested on a device. Where reports 01–10 disagree with addenda 11–15, the addenda win.

**Citations.** `R07 §3.1` means report 07, section 3.1: [R01](01-wispr-flow-android.md) · [R02](02-wispr-flow-desktop-ios.md) · [R03](03-complaints-general.md) · [R04](04-complaints-android.md) · [R05](05-wispr-internals.md) · [R06](06-open-source-landscape.md) · [R07](07-commercial-competitors.md) · [R08](08-android-platform.md) · [R09](09-speech-ai-stack.md) · [R10](10-design-ux.md) · [R11](11-addendum-banking-apps-reject-accessibility-services.md) · [R12](12-addendum-android-review-dataset-second-pass.md) · [R13](13-addendum-wispr-android-parity-reconcile.md) · [R14](14-addendum-insertion-verification-and-app-compat.md) · [R15](15-addendum-offline-cleanup-quality-default-tier.md) · [Inventory](00-wispr-flow-feature-inventory.md).

**Review counts** come from 4,119 public Android reviews of Wispr Flow, 19 February to 11 October 2026 (R12). They count written reviews, not users. A language model labelled them; its "reliability" label matched hand labels only half the time, so narrow sub-counts are safer than totals.

## The answer in one table

| Where the lead can be real | Where it cannot |
|---|---|
| Proving that text landed, and warning before you speak when it will not (O-02) | "AI removes the ums": free from Google, Microsoft, Nothing and Granola |
| Marking doubtful words and fixing them once (O-05) | "Offline", "no account", "your own keys", "custom prompts": Dictate Keyboard has them, and Spokenly says it does |
| Clean-up that is unable to write a word, with a diff (O-06, O-07) | A floating button over your own keyboard: at least eight products |
| A receipt for every dictation, and an honest route through banking apps (O-10, O-11) | Matching Wispr's cloud accuracy in noise with a phone-sized model (R05 §11) |
| Per-app rules that propose themselves (O-16) | Free-form self-correction offline: nobody ships it, and rules cannot do it (R15 §1) |

**The benchmark is Dictate Keyboard, not Wispr Flow.** It is open source, sold on Google Play for a small one-time fee, and already covers most of the "missing" feature list. What it is not known to offer is proof, per-app modes and guidance.

---

## 1. Android competitors, December 2026

"n/d" = not documented in anything retrieved. "Claim" = vendor's statement only. "Weak" = one source, or sources that conflict. "Read" = repository read directly.

### 1.1 Main table

| Product | Surface | Offline | Own keys / model choice | Custom modes | Per-app rules | Live preview | Original kept | Triggers | Min. Android | Price | Notable weakness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **Wispr Flow** 2.9.1 | Bubble | No | No / no | No; preset styles, English only | Four app categories; fixed list of banks | No | No; the raw transcript is never shown. Audio kept for retry | Tap or hold the bubble | 13 | 1,000 words a week free (stops at 1,500); $15/mo or $144/yr | Reviewers report lost text; account required; five-minute cap; three permissions |
| **Typeless** | Keyboard, plus a bubble since 28 Oct 2026 | No | No / no | No | Tone adapts by app, not editable | n/d | n/d | Mic button; tap the bubble | 7 for the keyboard (weak) | Free allowance unpublished, about 2,000 words a week (weak); $30/mo or $144/yr | No cancel once stopped (one user); text lost when it froze (one reviewer) |
| **Superwhisper** | Bubble | No on Android | Desktop yes; Android n/d | Yes, your own instructions | Desktop yes; Android n/d | n/d | n/d | Tap or hold | 13 (third party) | $8.49/mo, $84.99/yr, $249.99 once | Phones only; about 3.8★ (weak) |
| **Aqua Voice** | Button beside the keyboard | No | No / no | "Custom Instructions" in Pro; Android unconfirmed | No | Desktop only | Confirm step for edits | Button | 10; tablets too | One-time free allowance; Pro about $10–12/mo (weak) | Small free allowance; online only |
| **Willow** | Floating mic | Desktop only | No / no | No | No | n/d | n/d | Mic button | n/d | Free tier sources conflict; $15/mo or $144/yr | Its listing says text-box contents are sent to its servers when the mic is used; three weeks old |
| **Granola Voice Typing** (beta) | Bubble | n/d | No / no | No | No | Optional live typing | n/d | Tap or hold; tile switches it on and off | n/d | Free, unlimited | A side feature of a meeting product |
| **Spokenly** | Floating button | Yes (claim) | Yes / yes (claim) | Claim; Android n/d | n/d | n/d | n/d | Button | 13 | Local and own keys free; about $29 once; Pro $10–15/mo (weak) | No independent Android review found |
| **Gboard** (standard, Advanced) | Google's keyboard | Yes, with language packs | No / no | No | No | Yes for standard typing (R08 §2.1) | n/a | Mic key | Most phones; Advanced on Pixel 6+ | Free | Little clean-up outside Pixels |
| **Gboard Rambler** | Inside Gboard | Basic clean-up only | No / no | No | No | No | No preview or comparison | Tap to start and stop | Pixel 11 and most Pixel 10 models | Free; usage limit unpublished | Cloud; new Pixels only; treated notes as commands (one reviewer) |
| **SwiftKey AI voice** (beta) | Inside SwiftKey | Yes, about 160 MB | No / no | No | No | No | No | Mic key | Not Pixel-only; version n/d | Free | English only; cannot reword |
| **Nothing Essential Voice** | System feature | No | No / no | Voice shortcuts | No | n/d | n/d | Hardware key | Nothing phones | Free | One brand |
| **Dictate Keyboard** 6.5.1 (read) | Full keyboard, floating button, voice keyboard for other keyboards, Wear OS | Yes, 25-model catalogue | Yes / yes, about 19 providers, own server, fallback | Yes, plus a community library | Where the button shows, by app; no per-app modes documented | Yes, cloud and on phone | History re-inserts, replays, re-transcribes | Key, tap, hold, command word, other keyboards' mic keys | 8 | Small one-time fee (about $3.49, weak) | Rewording needs cloud or own server; polish not assessed |
| **FUTO Voice Input / Keyboard** (read) | Voice keyboard; full keyboard | Yes | No / yes | No | No | n/d | n/a | Mic key of a cooperating keyboard | n/d | Free to use; keyboard licence $6.99–11.99 once | No clean-up; does not work from Gboard or Samsung Keyboard |
| **Murmur** (read) | Pill above the keyboard | With your own local server | Yes / yes | Separate command mode | No | n/d | Yes: what was heard, what was inserted, and the audio | Pill, tile, intents, back-tap, Samsung Routines, Tasker | 8 | Open source | Needs your own provider or server |

Sources: R07 §2–4, R06 §B.2–B.3, R13 §2, R10 §1. The Dictate minimum is R06's reading of its build file; R07 says 6.

### 1.2 Smaller or unreleased

| Product | One line |
|---|---|
| VocaPhone | F-Droid. Rule-based clean-up on by default, offline: the closest shipped example of what the brief calls Tidy (R15 §3.6). |
| Offline Voice Input | No internet permission, live subtitles, file transcription. No clean-up by policy (R06 §B.2). |
| TypeWhisper | Android toolbar turns into Undo · Original · Correct after a dictation (R10 C.2). Never profiled in R07; check before claiming "nobody shows the original". |
| Samsung "Refine Voice Input" | Found in an internal One UI 9.5 build; unreleased (R07 §3.9). |
| Hex, parakeet-dictation, Private Dictation, Lexo, Dornio | Offline, free to $79 once; little or no clean-up documented (R07 §3.11). |
| Dictaboard, Tapfree, Blabby, LumeVoice | Cloud, up to $14.99 a month (R07 §3.11). |

**Price pressure.** Google, Microsoft, Nothing and Granola charge nothing. The paid cluster sits at $144 a year. Ten reviewers name about $5 a month as fair, and 16 ask for or cite a one-time price (R12 §10).

---

## 2. Table stakes

Missing one is a reason to leave. None is a reason to come.

| # | Must have | Why | Brief |
|---|---|---|---|
| TS-1 | Punctuation, capitals, filler and repeat removal by default | Now free from several large vendors. Praise for clean-up is nearly all about these (R15 §1) | JT-TXT stage 5, Tidy |
| TS-2 | A floating control over your own keyboard, tap and hold | The most-praised idea in the category (R04 §3) | JT-SRF-01, §6.3 |
| TS-3 | Works in any text box, notification replies and address bars included | Praised by name (R03 §3) | JT-INS-01…04 |
| TS-4 | Cued self-correction and spoken lists | "Actually, make that three" is a loved moment (R03 §3) | JT-TXT stages 1 and 5 |
| TS-5 | Cancel, retry, history with audio | Wispr retries from saved audio; one reviewer of Typeless reports losing text when it froze, and one developer reports that it has no cancel (R07 §3.1) | JT-CAP-09, JT-HIST |
| TS-6 | Dictionary and snippets on the phone | 26 and 9 parity requests (R12 §4) | JT-DICT, JT-SNIP |
| TS-7 | Many languages and quick switching | 161 language mentions (R12 §12) | JT-LANG-01, -02 |
| TS-8 | Tone suited to the app | Wispr, Typeless and Superwhisper offer a form of it | JT-MODE-02 |
| TS-9 | Whispering works | Praised in Wispr (R04 §3) | JT-CAP-05, -07 |
| TS-10 | Never appears in password fields | Wispr and Granola do it (R07 §2, §3.5) | JT-MODE-06 |
| TS-11 | Bubble size, opacity, hide, dark look | 16 and 9 requests (R12 §6) | JT-BEAD-03, -04, JT-STU-01 |
| TS-12 | A statement that audio is not kept or used for training | Most rivals claim some form of it; Wispr's Privacy Mode is off by default (R07 §2). Proof is an opportunity (O-10) | JT-PRIV-07 |
| TS-13 | A usable free tier | Granola is free and unlimited; Google, Microsoft and Nothing charge nothing | §15 |

---

## 3. Ranked opportunities

**Ranking rule:** how many people it hurts and how badly, then how open the field is, then cost. The order is this report's judgement. **Size** is relative engineering effort: S small, M medium, L large or a research risk. **Open** = no Android product found doing it (absence of evidence, not proof).

| # | Unmet need | Evidence | What makes it possible | Size | Main risk | Who already does it | Brief |
|---|---|---|---|---|---|---|---|
| **O-01** | Nothing I said is ever lost | 77 reviews "nothing came back", about 21 long dictations gone; the most-upvoted Android review asks for local caching; recovery requests average 7 helpful votes each, the most of any request (R12 §4–6) | Write audio to disk as it is captured; keep a small journal; recognise again on the phone (R08 §7.3, R05 §11) | M | Storage and privacy of saved audio | Partly: Dictate, Murmur and Wispr keep retryable audio. Surviving a kill mid-sentence: open | JT-CAP-03, JT-CAP-09, JT-HIST, JT-REL-05 |
| **O-02** | The text lands, and I can tell | 70 reviews "not pasted" or left on the clipboard; WhatsApp named 22 times, 8 of them "works for the first message only" (R12 §9) | Commit through the accessibility input connection, fetched fresh per write; the app's own text-changed event as witness; one unproven write at most (R14 §5–6) | L | Some screens can never be proven | Dictate verifies; EnviousWispr allows one write. Warning *before* you speak: open | JT-INS-01…04, JT-INS-08, JT-INS-09, JT-QA-03 |
| **O-03** | Let me try it before you ask for anything | 406 reviewers stopped before a first dictation; sign-in is the angriest topic at 1.41★ (116 complaints), setup 1.70★ (154); eight wanted to dictate inside the app without the permission (R12 §4–7) | A starter model shipped with the app; microphone permission only; later grants one at a time (R09 §6.5, R08 §5) | M | Starter model quality makes the first impression | Offline apps need no account; none documents staged grants | JT-ONB-01…05, JT-PRIV-01 |
| **O-04** | It is still there next week, or it tells me why | 93–96 reviews say the bubble disappears; 21 of 99 installs of one app lost the grant at least once (R12 §4, R14 §3.4) | Guided prevention per phone maker; stop reasons read from Android; the tile and keyboard as places that can still speak (R08 §7) | L | A force stop removes the grant and no app can restore it | Wispr shows a warning triangle while alive. Naming the cause: open | JT-REL-01, -02, -04, -07, -08, -10 |
| **O-05** | Right words, and a mistake fixed once stays fixed | 296 accuracy complaints; 24 mention invented words (R12 §5.21); names are the weakest word class, up to 9.7 points worse (R09 §3.2) | Compare the live engine with the final one, add engine confidence, replay that slice of audio, save the fix (R09 §5.6, §5.9) | L | Marking too many words is worse than marking none | Dictionaries are common. Doubtful words marked in place: open | JT-FIX-01…03, JT-DICT-02 |
| **O-06** | Tidy my speech without changing what I meant | 19 over-editing complaints and 20 requests for control (R12 §4, §6); Rambler treated notes as commands (R07 §3.9) | Delete-only rules fixed 95.5% of fillers and lost no words in one published test (R15 §3.1) | M | English first; the free-form corrections people notice stay undone | VocaPhone ships similar rules. A stated guarantee tested each release: open | JT-TXT-01, JT-TXT-03, Tidy, T10 |
| **O-07** | Show me what changed and give me mine back | Wispr never shows the raw transcript on Android; Rambler has no comparison (Inventory G2, R07 §5.2) | Keep both texts; diff them; undo only if the field is unchanged (R10 C.2) | M | Undo is unsafe once the field has moved on | Murmur's history; TypeWhisper's toolbar (vendor page). A diff at the point of insertion: open | JT-TXT-02, JT-INS-06, Guard |
| **O-08** | A keyboard option that does not replace mine | A keyboard, or a mic inside the usual one, is the top request (60 reviews); seven praise keeping their own (R12 §4–6) | A voice keyboard has true live text, needs no accessibility access, works under Advanced Protection and can hand back by itself (R08 §5, §12) | M | Getting in may take two taps; Gboard will not call it | Typeless and Dictate ship a keyboard and a bubble. Automatic hand-back in a commercial app: open | JT-SRF-02, D17 |
| **O-09** | Quality that does not drift | 251 reviews say it got worse; Wispr itself reported a fall in its satisfaction score in April 2026 and says it has since recovered (R12 §4, R07 §2) | Pin model files by hash; one clip set for every release; let users roll back (R09 §7) | M | A published scorecard can show us losing | None found on Android | JT-ENG-05, JT-QA-01, -02, T8 |
| **O-10** | Prove what you do with my screen and voice | 147 privacy complaints at 1.86★; 29 refused or uninstalled before use (R12 §4) | On-device default; per-dictation record of engines, reads and destinations; an edition with no internet permission (R06 ideas 17, 22; R05 §11) | M | A receipt is only as good as its tests | Offline Voice Input has no internet permission. A receipt and an access log: open | JT-PRIV-02…05, JT-PRIV-11, -12, D9 |
| **O-11** | My bank will not open with this installed | 45 reviews; 12–14 uninstalled over it (R12 §5.10, R11 §1) | The service can switch itself off; Android's accessibility shortcut can switch it on again without Settings (R11 §5) | M | Phone makers' versions untested; one payment app may need a reboot | Dictate tells users to do it by hand. One-tap pause with a way back: open | JT-REL-09, JT-ONB-03, D20, D21 |
| **O-12** | No meter, no surprise | 157 price and 101 cap complaints; 32 say no warning; after the cap 21 of every 100 reviews were about it (R12 §4) | On-device recognition costs nothing per word; own-key use starts at about $1 a month for a heavy user (R09 §6.4) | S | One-time income has to fund updates | Spokenly and Dictate are close; Granola is free | §15, D2, D18 |
| **O-13** | My languages, my script, mixed in one sentence | 161 mentions: wrong language 36–51, Hindi or Hinglish 31, other Indian languages 34 (R12 §12) | Restrict detection to the user's set; pick the engine per language; publish a table of what works (R09 §3.2, §5.5) | L | On-device engines barely cover Indian languages or mixing | Typeless, Rambler and Wispr mix languages in the cloud. A published honest table: open | JT-LANG-01…04 |
| **O-14** | In the right place, only where I want it | 51–54 reviews say it is in the way; per-app control averages 4.8 helpful votes a request (R12 §4, §6) | Caret, keyboard and field positions are readable; app lists are cheap (R08 §1, R06 §B.4) | M | Some apps hide positions; full-screen detection is best effort | Dictate has show-where lists; Granola size and opacity. Avoiding the send button: open | JT-BEAD-03, -04, JT-MODE-06 |
| **O-15** | Write differently in different apps, my way | 20 parity requests for styles; Wispr has four categories in English (R12 §4, R13 §3.10) | The focused app is known; a mode is stored settings (R09 §6.2) | M | Too many settings for most people | Superwhisper has modes; per-app switching on Android unconfirmed | JT-MODE-01…04 |
| **O-16** | It should learn how I like it without my setting it up | Inference from the control requests in O-14 and O-15 | Count repeated choices on the phone, then offer one rule (no report covers this; ordinary code) | S | A prompt too many is a nag | Open | JT-MODE-08 |
| **O-17** | Stop eating my first words; hear me when I whisper | About 14 reviews on first words (R12 §4); in one study a voice detector that drops audio raised whispered errors from 10% to 51% (R09 §5.1) | Record from the press; never discard audio in hold mode; phone microphone by default (R08 §4.4, R09 §5.3) | M | Bluetooth microphones take about a second to open | No Android product publishes a figure | JT-CAP-02, -05, -06, -07, T6 |
| **O-18** | Let me talk as long as I like, and pause | About nine reviews on the five-minute stop (R12 §4) | A microphone service has no time limit; decode in segments (R08 §4, R09 §6.3) | S | Heat and storage | Dictate (claim). Typeless and Willow reportedly cap below ten minutes | JT-CAP-04, JT-BEAD-02, T5 |
| **O-19** | Know my names without typing them in | 26 dictionary complaints (R12 §4) | Share any text to the app, pull out unusual words on the phone, bias the engine with them (R09 §5.6) | S | Gain from biasing on the default model is unmeasured | Granola borrows names from its meeting notes. From any text you share: open | JT-DICT-05, JT-ONB-07 |
| **O-20** | Start it without hunting for a bubble | 16 bubble-control requests include a tile or widget; five want hands-free (R12 §6) | Tile, notification, one hardware key, intents (R08 §5) | M | Key events must be answered in 500 ms and stop with the screen off | Murmur is best; Nothing has a hardware key | JT-SRF-03…06, JT-SRF-12, JT-AUTO |
| **O-21** | The mic key I already have should open it | Part of the 60 keyboard reviews: 41 requests ask for a keyboard or a mic inside the usual one (R12 §6) | HeliBoard, FlorisBoard, AnySoftKeyboard and SwiftKey can call another app's voice keyboard; no accessibility access needed (R06 §B.1, R08 §5) | S | Gboard and Samsung Keyboard refuse, so reach is small | Dictate, FUTO, Transcribro, Offline Voice Input | JT-SRF-02 |
| **O-22** | My engine, my key, my server | Low volume (six ask for offline); loud among enthusiasts (R12 §6, R06 §B.5) | One interface with capability flags; keys in the Android Keystore (R09 §3.3, §6.2) | M | Every provider breaks in its own way | Dictate, Murmur, Spokenly (claim) | JT-ENG-01, -06, -08, -09 |
| **O-23** | Change what I have written by voice, separately from dictating | 19 ask for desktop features, Command Mode among them (R12 §6); forum users want two separate triggers (R07 §5.3) | Read and replace the selection; the system text menu needs no accessibility access (R08 §5, §12) | M | Needs a language model | Aqua, Typeless; Dictate and Murmur separate the triggers. A diff before applying: open | JT-EDIT-01…06, JT-SRF-08 |
| **O-24** | See the words while I speak | Six reviews (R12 §6); Wispr, Rambler and SwiftKey show nothing | A small streaming model drives a preview; real live text only in a keyboard (R09 §5.7, R08 §0) | M | A preview that rewrites itself distracts | Dictate, Granola (optional) | JT-ENG-02, JT-INS-07, §6.5 |
| **O-25** | I depend on voice; do not make me touch, shake or time anything | 53 praise reviews from assistive use (R12 §5.18); Wispr's snooze ends with a shake and nothing starts hands-free (R03 §2.20) | A labelled overlay node with actions, external switch, stop phrase (R08 §3, §5) | M | Behaviour with TalkBack and Voice Access untested | Dictate supports TalkBack. Full hands-free path: open | JT-ACC, JT-SUP, D12 |
| **O-26** | Do not slow, heat or nag my phone | 44 battery, heat and slowdown complaints, nine uninstalled; about 34 on permanent notifications (R12 §4) | Accessibility overlays need no "displaying over other apps" notice; a narrow event list; no always-on service (R08 §3.1, R14 §7) | M | Idle cost still unmeasured | Dictate and Ramble use the same overlay type. A published idle budget: open | JT-QUIET, JT-REL-03, JT-REL-11, JT-PRIV-10, T12 |
| **O-27** | Tell me which apps and banks work before I find out | Follows from O-02 and O-11; Wispr asks users to email support (R11 §6) | Generate the page from the same file the inserter uses; add an in-app "this bank refused" report (R11 design item 12, R14 design item 13) | S | Must be kept current | Open | Compatibility page, §16 (M1b); [insertion spec](../architecture/insertion-engine.md) |
| **O-28** | Keep other people out of my dictations | 14 ask to delete, bulk-clear or export history; four ask for an app lock, encryption or account deletion (R12 §6) | Android's own unlock prompt over History and Notes; delete by date or app (standard platform features, not covered in the reports) | S | A lock on History must not block inserting | Open (n/d elsewhere) | JT-HIST (delete by date or app; optional lock, M2) |
| **O-29** | Work on my tablet, DeX, Chromebook and older phone | Chromebook 14, tablets about 10, DeX 3, hardware keyboard 4 (R12 §8) | Show on the editing session, not the keyboard; voice keyboard from Android 10 (R08 §12) | L | A test matrix that grows fast | Aqua supports tablets and Android 10; Dictate Android 8 | JT-SRF-02, JT-BEAD-03, D6, M3 |
| **O-30** | Turn a voice note someone sent me into text | Two requests (R12 §6), with no policy risk | Share target plus the same on-device engine (R08 §5) | S | Long files on slow phones | Dictate, Offline Voice Input; Superwhisper charges for it | JT-SRF-07 |
| **O-31** | Translate offline | Six requests, 25 helpful votes (R12 §6) | An open translation engine already runs on phones in Dictate, 49 languages (R06 §B.3) | M | Large downloads; plain style; licence check | Dictate | JT-LANG-05; on the phone only if a spike passes (M3) |
| **O-32** | "Thursday, well, actually the week after" fixed offline | Rules score 0% on this; small models 96–100% but alter up to 8% of clean text (R15 §3.1) | A tagger that may only keep or drop words cannot invent one (brief §7.3) | L | Research risk; English only at first | Open on Android | Spike only (§7.3, §16) |
| **O-33** | An app in my language | Four reviews, all 1★, that the interface is English only (R12 §12) | Ordinary Android localisation; the copy deck is already written to be translated | S | Permission and privacy wording must be exact in each language | Mostly n/d | §16: four more interface languages (M2) |
| **O-34** | Make it mine and share it | 9 ask for themes, 16 for bubble control (R12 §6) | Every setting declared once; skins and modes as text files (R10 §1 item 16, §8 item 22) | L | Choice overload; unsafe imports | Dictate has a prompt library and six button designs. Skins, bindings and rules as files: open | JT-STU-01, -04, -09…11, JT-MODE-04 |
| **O-35** | Work over floating chats | Five reviews: no bubble over Messages or Messenger bubbles (R12 §9) | An accessibility overlay sits above them in principle (R08 §3) | S | Untested | Open | **none** |
| **O-36** | Move over from another app in a minute | Inference: reviewers name rivals they came from or left for (R12 §11) | Accept the word-list files other apps export; show a review sheet | S | Formats unknown; do not read another app's storage | Open | Partly: JT-DICT-04 takes plain lists only |

**Reading the ranking.** O-01 to O-07 decide whether the product is better at all; O-08 to O-16 decide who switches; the rest widen reach. O-21, O-27, O-28, O-33 and O-35 are small and were absent from revision 3; revision 4 takes them up.

---

## 4. Platform facts the architecture must respect

**High** = read in platform or project source code. **Medium** = official page seen as an extract, or one developer's measurement. **Low** = inference. We confirmed none on a phone; phone makers' versions may differ.

| # | Fact | Consequence | Confidence | Source |
|---|---|---|---|---|
| F-01 | The accessibility input connection exists from Android 13. It has nine methods and no composing text. | Bead needs 13+; true live text only in the keyboard | High | R08 §0, §2.1 |
| F-02 | A commit returns nothing and is dropped silently in at least seven situations. Reading back through the same connection can report text that never arrived. | Never infer success from sending | High | R14 §1–2 |
| F-03 | The best witness is the app's own text-changed event. Chrome's address bar suppresses it; data-sensitive boxes hide it; terminals cannot be proven at all. | Three outcomes, not two; one unproven write at most | High | R14 §2.4, §6 |
| F-04 | An accessibility overlay needs no "display over other apps" permission and sits above the keyboard. Taking focus can end a web page's editing session. | Keep the resting Bead non-focusable | High | R08 §3, R14 §4 |
| F-05 | A force stop removes the service from the enabled list. No app can switch its own service on. | "Bead is off" must be told by the app, tile or keyboard | High | R08 §7.1, R11 §5 |
| F-06 | A service can switch itself off. The accessibility shortcut brings it back only if the app does not request the accessibility button. A tile cannot. | The shortcut is for resume, not dictation | High; phone makers untested | R11 §5 |
| F-07 | Any app can read the list of enabled services. Hiding the bubble or excluding an app changes nothing. | Only switching off helps with banks | High | R11 §2, §4.2 |
| F-08 | HSBC-group apps refuse unfamiliar keyboards when selected, and reportedly when merely enabled. | The keyboard is not a guaranteed fallback either | Medium | R11 §3.5 |
| F-09 | Android 17 Advanced Protection blocks accessibility services not declared as tools, and the whole package if any one is not. | Detect it; send those users to the keyboard | High in source, behind a flag | R07 §3.2, R08 §6 |
| F-10 | Google Play requires in-app disclosure, consent, a declaration and a video for accessibility use. The wording revised 29 October 2026 has not been read. | Read it in full before building | Medium | R08 §6.1 |
| F-11 | An accessibility service appears able to start a microphone service from a tap on its overlay, through undocumented binding flags. | Have a second start path ready | Low to medium | R08 §4.2, risk R4 |
| F-12 | A microphone service has no time limit; the green indicator stays lit while it is open. | No cap needed; never keep it open between dictations | Medium | R08 §4 |
| F-13 | A background app can write the clipboard but not read it. Pasting destroys the user's copy, and Android 13+ announces it. | Clipboard only as an announced last resort | High | R08 §2.4, R14 §8 |
| F-14 | Subscribing to window-content-changed events is reported to slow typing. | Keep the event list minimal | Medium | R14 §7 |
| F-15 | Gemini Nano refused a call from a visible keyboard in 13 ms; an overlay is expected to be treated the same. | Do not depend on it for clean-up | Medium; overlay Low | R15 §3.7 |
| F-16 | Gboard and Samsung Keyboard do not call other voice keyboards; several open keyboards and SwiftKey can. | Two-tap entry is the common case | Medium | R06 §B.1, R08 §5 |
| F-17 | The best on-device model for 25 European languages peaks around 0.8–1.2 GB of memory. Android 17 limits memory per app. | Separate engine process; smaller model on 4–6 GB phones | Medium | R09 §2.2, §6.1; R08 §7.3 |
| F-18 | One packaged version of that model silently dropped speech until a fix on 14 December 2026; it also needs about 0.5 s of leading silence. | Pin file hashes; retest every update; pad audio | High; padding Medium | R06 §C.2, R09 §2.2 |
| F-19 | In a notification reply the text box belongs to the system, not the messaging app. | Per-app rules need another way to know the app there | Medium | R14 §4 |
| F-20 | System bubbles are for conversations; live updates only for running activities. | Neither can host the Bead | Medium | R10 §1, R08 §5 |
| F-21 | Android 17 may silence sounds from apps with no visible activity. | A sound is never the only cue | Medium | R10 §1 |
| F-22 | Sideloaded builds meet restricted settings, Play Protect and extra bank checks. | Google Play first, for tests too | High for restricted settings; Medium for the rest | R08 §6.2, R11 §3.2 |

---

## 5. Risks that need a prototype before anyone promises anything

"Listed" says whether the brief's Spikes row (§16) covers it.

| # | Question | If the answer is bad | What a pass looks like | Listed |
|---|---|---|---|---|
| P-1 | Will Google Play accept the accessibility and microphone declarations? | No Bead on Play; the keyboard becomes the product | A skeleton through closed testing | Yes |
| P-2 | How often does a commit land, and how often can that be proven, in the top 50 apps? Include Google Docs, Flutter, terminals, notification replies, floating chats, and WhatsApp after sending. | "Check it" shows so often that it means nothing | Rates per app; none lost or doubled | Yes, except floating chats |
| P-3 | Does the microphone start from the Bead on Android 13–17 across four makers? | An extra tap or a flash of our own screen | First audio within 150 ms, 95 times in 100 | Yes |
| P-4 | Which banks refuse, does switching off cure it, and does the shortcut bring the service back on One UI, HyperOS and ColorOS? | Bank mode is a dead end on some phones | A matrix by market and maker | Yes |
| P-5 | What switches the grant off on real phones, and which surfaces still run afterwards? | "It tells you why" is not true | Seven days untouched on each reference phone | Yes |
| P-6 | On a mid-range phone: words, speed, memory, heat | Cloud or smaller-model default for that class | 10-second utterance finished in under 0.6 s at the median | Yes |
| P-7 | Do rules alone feel clean enough to people used to Wispr? | A hosted relay is needed (D4) | No word added; edits per 100 words close to rivals | Yes |
| P-8 | **Is disagreement between two engines a good sign of a wrong word?** | Fix it once marks noise and is ignored | Most marks are real errors and most name errors are marked, on a scored clip set | **No** |
| P-9 | Do dictionary words help the default model, and at what speed cost? | Names rely on replacement rules alone | A measured gain on names | Yes |
| P-10 | How many taps to enter the voice keyboard and get back? | A full typing keyboard moves up (D17) | Two in, none out | Yes |
| P-11 | TalkBack, Switch Access and Voice Access on the overlay | Assistive claims must be cut | Start, stop and cancel in all three | Yes |
| P-12 | **What does an idle service cost in typing delay and battery?** | T12 has no number to test against | No measurable delay; a limit we can publish | **Partly**: battery during dictation only |
| P-13 | **Can the Bead avoid the caret and send button often enough, without jitter?** | Promise manual placement only | Clear of both in most of the 50 apps; never crosses the screen | **No** |
| P-14 | Will the phone's own recogniser accept our recording? | It loses the safety net, so it is not offered | Works on Pixel and Galaxy | Yes |
| P-15 | Tagger for free-form corrections (O-32) | Stay with rules | No word added; little harm to clean text | Yes |

---

## 6. Stay clear of

| Area | Do not | Do instead |
|---|---|---|
| Names | Flow, Flow Bar, Flow Bubble, Hub, Canto, Styles, Command Mode, Scratchpad, Polish, Prompt Engineer, Insights | Bead, Mode, Receipt, Health and plain words (brief §3) |
| Look | Lemon-cream background, serif display type, the Figtree typeface, lilac, forest teal, an audio-bars logo, a dark pill with white waveform bars, blue for "voice detected" (R10 A.6) | A shape whose edge is the meter; one hue that means the microphone is open |
| Structure | Wispr's tab layout; its fixed style categories; its bubble pictures | The brief's five destinations; modes and rules the user owns |
| Other rivals | Dictate's six button designs; Rambler's glow | Same rule: patterns are fair, expression is not |
| Code and prompts | Teardown write-ups or unofficial clients as a reference for protocol, data model or prompts; any project for getting round another product's limits; prompts or code from GPL and AGPL projects | Write from scratch; study permissively licensed code and credit it |
| Components | FUTO code (non-commercial), TEN VAD (bars competing uses) until cleared, non-commercial Moonshine models, models with unclear licences (R06 §C.7, R09 §7) | Licence register: not verified at source means not shippable |
| Claims | "Wispr-quality offline", "fixes your corrections offline", "works in every app", "bank-safe", "nobody else does this" | The claim, the test behind it and the date (R15 §7) |
| Reputation | Repeat unverified claims about another company | Prove our own behaviour |
| Platform trust | Declare the service an accessibility tool to dodge blocks; try to get round a store's, a phone's or a bank's checks | Tell the user the trade-off and offer Bank mode (R11 §4.2) |
| Business habits | Forced updates before dictation, mandatory sign-in, mid-task upgrade prompts, unpublished limits, advertising that leaves people expecting more than the app gives (28 complaints about Wispr's at 1.50★, R12 §4) | Published limits; a listing line only when a test backs it |

---

## 7. What would change this map

| Event | Effect |
|---|---|
| Samsung ships clean-up in its keyboard, or Rambler reaches ordinary phones | Clean-up is free to the largest target group; O-01, O-02, O-05, O-07 and O-10 carry the product |
| Dictate adds per-app modes | The lead in O-15 closes |
| Google restricts accessibility use further | O-08 and O-21 become the main product |
| P-2 or P-8 fails | The first two promises in the brief need rewriting |
