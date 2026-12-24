# Parity matrix: every Wispr Flow feature, and what Just Talk does about it

**Status:** draft; every row checked a second time. Checked against the [design brief](../00-design-brief.md), revision 4 (as edited at 01:34 UTC on 2026-12-24), and the [feature inventory](../research/00-wispr-flow-feature-inventory.md) (268 rows, state of 2026-12-23). The brief wins.  
**Read this if you are…** checking that nothing people rely on in Wispr Flow is lost; deciding what may be dropped; setting a tier or milestone; or writing a claim that compares the two.

**Evidence.** Nothing here was tested on a phone. Only pages hosted on GitHub were read directly; everything else about Wispr Flow was seen as search-engine extracts. The Just Talk columns are what the brief promises, not what has been built or measured. Do not quote a row in public without checking both sides first.

**In short.** Of 268 rows, 111 are better, 65 the same, 57 replaced by something different or matched only in part, 19 not kept and 16 are gaps the brief does not mention. Of the 126 features Wispr Flow has on Android today, 54 are better and 32 the same. Parity rule 2 passes, with one line to fix. Rule 1 does not, as written: section 2 lists the exceptions, and section 4 proposes an answer for each gap. "§" always means a section of the brief, unless another file is named.

## 1. Counts

| Status | Meaning |
|---|---|
| **Better** | The brief promises the same thing plus something concrete, or removes the limit. The row says what |
| **Same** | The brief promises an equivalent. Also used where it promises more but the extra rests on a spike, or something else is lost |
| **Replaced by** | The need is met another way, only in part, or only as an experiment. The row says how it differs |
| **Not kept** | Dropped on purpose, with the reason |
| **Gap** | The brief says nothing. Not one of the brief's four statuses: each gap needs a decision, then takes one of them |

**By area**

| Area (as in the inventory) | Better | Same | Replaced by | Not kept | Gap | Rows |
|---|---:|---:|---:|---:|---:|---:|
| 1. Activation & triggers | 6 | 10 | 4 | – | – | 20 |
| 2. Overlay (Flow Bar / Flow Bubble) behaviour & settings | 17 | 10 | 5 | – | 2 | 34 |
| 3. Dictation engine & session limits | 10 | 4 | 5 | 1 | – | 20 |
| 4. AI auto-edits / cleanup / Smart Formatting | 5 | 4 | 3 | – | – | 12 |
| 5. Styles & tone | 5 | 1 | 4 | – | – | 10 |
| 6. Command Mode & Transforms | 4 | 5 | 2 | – | 1 | 12 |
| 7. Dictionary | 4 | 3 | 1 | – | 1 | 9 |
| 8. Snippets | 3 | 3 | 1 | – | – | 7 |
| 9. Scratchpad / Notes | 1 | 2 | 2 | – | 1 | 6 |
| 10. Notetaker / meetings | – | – | 3 | – | 3 | 6 |
| 11. History & recovery | 13 | – | 1 | – | – | 14 |
| 12. Languages & translation | 1 | 4 | 3 | – | – | 8 |
| 13. Context awareness | 5 | 1 | 2 | 1 | – | 9 |
| 14. Audio input, sounds & haptics | 6 | 2 | – | – | 2 | 10 |
| 15. Insights & stats | 1 | 1 | 1 | 2 | 1 | 6 |
| 16. Coding / IDE features | – | 2 | 2 | – | – | 4 |
| 17. Accounts, sync & teams | 1 | – | 5 | 7 | – | 13 |
| 18. Privacy & data controls | 7 | 2 | 1 | – | 2 | 12 |
| 19. Integrations & API | 1 | – | 2 | – | 2 | 5 |
| 20. Pricing, plans & limits | 8 | 1 | 6 | 2 | – | 17 |
| 21. Platform support & requirements | 2 | 3 | 1 | 3 | – | 9 |
| 22. Onboarding & permissions | 7 | 5 | – | 1 | – | 13 |
| 23. App shell, notifications & support | 4 | 2 | 3 | 2 | 1 | 12 |
| **All** | **111** | **65** | **57** | **19** | **16** | **268** |

**By what Wispr Flow has on Android today**

| Android there | Better | Same | Replaced by | Not kept | Gap | Rows |
|---|---:|---:|---:|---:|---:|---:|
| On Android there (Yes, Partial, Assume present) | 54 | 32 | 27 | 8 | 5 | 126 |
| A limit or fault on Android there | 20 | 3 | – | 1 | 1 | 25 |
| Not on Android there (No) | 32 | 26 | 23 | 5 | 7 | 93 |
| Unknown on Android there | 2 | 2 | 1 | 1 | 1 | 7 |
| Another platform's own version (n/a) | 3 | 2 | 6 | 4 | 2 | 17 |

## 2. The two parity rules (brief §18)

| Rule | Tested on | Result |
|---|---|---|
| **1.** Every Wispr Flow Android feature ships by M2, except those in D7 | 126 rows: Yes, Partial or Assume present, leaving out rows that only describe a limit | **Not met as written.** 93 pass, 8 are covered by D7, 25 are exceptions (below) |
| **2.** Nothing free there on 2026-12-23 is Pro here | The same rows, against brief §15 | **Pass, with one line to fix.** No row that is free there needs Pro here. But §15 makes live sync of everything except words, snippets and Modes Pro. App Rules do part of the job of their styles, which sync free, so App Rules belong on the free side |

**Exceptions to rule 1**

| Rows | What is missing or late | Weight | Proposed |
|---|---|---|---|
| WF-047 | Matched only in part: the Bead hides in banking and payment apps (§6.4). Password managers are not named, and nothing says those apps are not read | High: a privacy default people already have | Name password managers in §6.4; say nothing is read and History keeps nothing there; list the rule in §16 under M1b. The Modes spec (§6.4, row S1) still ships it switched off |
| WF-077, WF-078, WF-079, WF-080, WF-151, WF-155 | Languages. The brief promises commands and Tidy in English and names no other language for M2; D23 lets a market join with first run only saying what its language needs. Mixed Hindi and English may need your own key; Cantonese is not named | High for anyone not dictating in English | Name in §16 the languages that ship with commands, Tidy and an engine at M2, at least those of the D23 markets |
| WF-033, WF-034 | No setting shrinks a Bead that is not in use | Medium | Add "Rest as a tab" in M1b (gap table) |
| WF-171 | No promise about a microphone that disappears mid-sentence | Medium | Copy the speech spec's rule into JT-CAP-06 (gap table) |
| WF-081 | Units ("5 kg") are not named; numbers, dates and currency are | Low | Add "units" to the Formatter line in §7.3, as in the text spec |
| WF-268 | No way to tell a fake Just Talk app | Low | Publish the package id and signing fingerprint (gap table) |
| WF-205 | Healthcare agreement: neither promised nor dropped | Low on a phone | Add to D7 (gap table) |
| WF-116, WF-122, WF-194, WF-197 | Team packs and managed settings are M3. Word lists and snippet sets can be shared as files in M2 | Low: team plans only | Name team features as an exception in §18 |
| WF-029, WF-238 | Tablets, foldables and a place per fold posture are M3 | Low: Wispr calls these devices unsupported | Name as an exception; in M1b the Bead must still stay on screen after a fold |
| WF-219, WF-226, WF-227, WF-231 | Buying, restoring and the voice-reliance switch come with Pro in M3 | None: nothing is on sale before then | Name as an exception in §18 |
| WF-200 | E-mail preferences are dropped, but D7 does not list them | None: there is no account and no address | Add "and everything that follows from an account" to D7 |
| WF-235 | Mac, Windows, Linux and iPhone versions | None for Android | The Android app itself ships from M1a; no change |

**Covered by D7:** WF-095, WF-188, WF-189, WF-191, WF-192, WF-195, WF-230, WF-262. WF-095 and WF-191 are live sync, which backup, phone transfer and one file replace until our own sync ships; the others are not kept.

**Counted as passing, though part of the row comes later.** What Wispr Flow has today is matched by M2 in each: Quiet voice (WF-072), Noisy place (WF-177), the Pro tools (WF-218) and the offline edition (WF-256) are extras in M3. Shake (WF-037) has no clear milestone, but other ways back come in M1b. Samsung DeX (WF-052) has no milestone; it works poorly there.

**Free there, but with a cost here.** Rule 2 is about Pro, and these are not Pro. They still differ from Wispr Flow's free plan: languages the phone's engines handle badly (WF-151), mixed Hindi and English (WF-155), free-form changes of mind (WF-078) and the "Excited" manner (WF-087) may need your own key, at the provider's price. Rewrite on the phone is free, but so far only in English and on phones with about 8 GB of memory or more.

## 3. Not kept, with reasons

| Rows | Not kept | Reason | In D7? |
|---|---|---|---|
| WF-188, WF-189, WF-190, WF-192, WF-200 | Account, sign-in, changing the e-mail address, switching accounts, e-mail preferences | Just Talk needs no account (JT-PRIV-01), so none of these has anything to act on | Mandatory sign-in: yes. The rest follows from it |
| WF-160 | Screenshot context | "No screenshots, ever" (§9) | Yes |
| WF-182 | Team leaderboard | Stats stay on the phone and compare you with nobody (JT-STAT) | Yes |
| WF-195, WF-198 | Single sign-on; web dashboard for managers | No accounts and no Just Talk server | Yes |
| WF-230 | Referral rewards | They need an account and a server; nothing is metered, so there is no free month to give | Yes |
| WF-262 | Rating prompts by notification or pop-up | At most one in-app ask, ever, shown the same way whatever you answer (§10.4) | Yes |
| WF-263 | Forced updates | An update is never forced before you can dictate on the phone (§2) | Yes |
| WF-183 | Nudge cards for limits, streaks and tips | Quiet by default: one passing element after a dictation (§10.4) | No; add |
| WF-061 | Connecting to Wispr's service | Independent design (§14) | Not a feature |
| WF-232, WF-235, WF-240, WF-242, WF-255 | Mac, Windows, Linux and iPhone versions, with their prices, requirements, permissions and shell | Android only (brief header) | Not Android features |

**Parts of kept rows that are dropped**

| Row | Dropped part | Reason |
|---|---|---|
| WF-196 | Directory provisioning and audit logs | D7 and §10.6. The Access log stays on the phone |
| WF-194 | Seats, invites and one bill for a team | No accounts; packs replace them. Central billing is not in D7 |
| WF-231 | Student, educator and similar prices | Regional prices (D2) and the "I rely on voice input" switch (D12) instead |
| WF-125 | Images and tabs in notes | Not in JT-NOTE-02 |
| WF-178 | Speed percentile against other typists | Stats are never uploaded, so there is nobody to compare with |
| WF-099 | Building an app by voice command | Ask answers or hands off to search; it does not act |
| WF-136 | Next meeting in the Mac menu bar | Android only |

## 4. Gaps: the brief says nothing

Each needs one line in the brief. "D7" means: list it as deliberately not kept, with this reason.

| Rows | Feature | Proposed resolution | Where |
|---|---|---|---|
| WF-033, WF-034 | Shrinking when idle, to an icon or a dot | Add "Rest as a tab": the Bead waits as the tab until you touch it or a dictation starts. The Modes spec already has the setting (`bead.rest_as_tab`). No separate dot | §6.2 and §11.1; M1b, Free |
| WF-171 | A headset connected or lost mid-dictation | Connecting one changes nothing. If the microphone in use disappears, recording moves to the phone microphone, the pill says so and nothing already said is lost (speech spec) | JT-CAP-06; M1b |
| WF-268 | Telling the real app from a fake | Show the package id and signing fingerprint in "Pro and about", on the compatibility page and in the store listing, once D0 fixes the id | JT-SUP; M2 |
| WF-117 | A word that is both a term and a snippet cue | Allow it. Match the snippet cue against the words as heard, before replacements run, and warn when saving a clash | §7.3 stages 2 and 4; M2 |
| WF-131, WF-132, WF-133, WF-214, WF-215 | Meeting assistant: recording calls, summaries, briefs, questions across meetings, links to AI tools and work apps | D7: it is a second product, it needs servers and other people's consent, and the core loop comes first (§16). Long Notes capture (M3) and speaker labels (Later) stay as planned under D16 | D7 |
| WF-100 | Recalling past dictations and reading the calendar by command | D7: it needs calendar access and would send History to a language model. History search does the finding | D7 |
| WF-181 | Voice Profile: persona, catch phrase, peak time | D7: it profiles what you say. Stats count, they do not characterise | D7 |
| WF-205, WF-206 | Healthcare agreement; security certificates | D7: no Just Talk server receives dictations, so there is no service to certify and no party to sign an agreement. Claim neither, and do not hint at compliance. Look again if D4 adds a relay | D7 and §10.6 |
| WF-130 | An organisation switching notes off | Add "Notes off" to the managed keys | §10.6; M3 |
| WF-176 | Hearing aid as the microphone | Offer it in the microphone picker if Android lists it as an input; add one device to the microphone tests. The claim about Wispr Flow is itself unproven | JT-CAP-06; M2 |

**Matches one line in the brief would complete.** The feature is there, but the brief leaves part of it open.

| Rows | Left open | Proposed line | Where |
|---|---|---|---|
| WF-077 to WF-080, WF-151, WF-155 | Which languages have an engine, commands and Tidy by M2 | Name them; mixed Hindi and English and Cantonese included, or said to need a key | §16 (M2), JT-LANG-02 |
| WF-191 | Whether App Rules sync free | "Live sync of words, snippets, Modes and App Rules" is free; say the same in JT-SYNC-03 | §15, §9 |
| WF-081 | Units | "numbers, units, dates, currency" | §7.3 stage 3 |
| WF-251 | Which phone makers get a keep-alive card | Name them, or say what an uncovered maker's owner sees | JT-REL-08 |
| WF-260 | When the Theme setting ships | M1a: the settings screen exists from then | §16 |
| WF-037, WF-039 | When shake ships. §6.3 lists it with the gestures (M2); the Modes spec says M3 | Say M2 or M3 | §16 |
| WF-229 | Whether a Pro tool can be tried first. The pricing spec leans to a preview without saving | "Pro tools open on a sample before you buy; no timed trial" | §15 |
| WF-149 | How to report a wrong transcript when a report never holds your words | Let the person add one dictation by hand, unticked by default; or say plainly that they cannot | §10.5, JT-PRIV-05 |

## 5. Where a match is thin

Someone switching could notice a difference in these rows, whatever their status says.

| Rows | What to know |
|---|---|
| WF-044, WF-254 | When Android takes accessibility access away, their bubble can stay and show a repair sign. The Bead vanishes. The app always says so; whether the tile and keyboard still can is a spike |
| WF-047 | Wispr Flow also hides in password managers and says it reads nothing there. The brief covers banking and payment apps only |
| WF-048, WF-050, WF-051, WF-067, WF-068, WF-186 | Bank mode and insertion rest on reports and source reading. The spikes decide |
| WF-053, WF-267 | Theirs is tested with TalkBack. Ours is designed for it, and a spike must show that it works on the overlay |
| WF-059, WF-060, WF-072, WF-073 | No accuracy or speed figure for Just Talk exists. T4 and T8 decide |
| WF-064 | With the screen off, a dictation pauses. The iPhone app carries on. Ours comes with Notes in M3 |
| WF-070, WF-143 | If the paste step is used, what you had copied is lost. Wispr Flow restores it on desktop, not, as far as documented, on Android |
| WF-076, WF-087, WF-097, WF-102 | Rewording, some styles, and editing by voice need your own key or a phone that can run a model. Wispr Flow includes the model in its price |
| WF-077, WF-078 | Tidy removes "um" and "uh" but leaves "like" and "you know" alone (text spec). It resolves only simple swaps; Wispr Flow uses a language model for this at no charge |
| WF-095, WF-191 | Someone with two devices keeps them in step by hand until live sync ships (Later) |
| WF-109, WF-110 | The default engine has no proven way to be steered by your words (speech spec); a spike decides. Replacements work in any case |
| WF-118 | Inside a sentence, a snippet cue needs a pause on both sides. Wispr Flow documents no such need |
| WF-151, WF-152, WF-154, WF-155 | Wispr Flow lists 100+ languages from its cloud. The brief promises a table per language, not a number. On the phone alone, many languages may be weak or missing. Detection covers three languages at a time, and the table does not yet say which can be detected |

## 6. The matrix

In the inventory's order and grouping.

| Column | How to read it |
|---|---|
| **Feature** | Wispr Flow's behaviour, on any platform, in a few words. Limits, sources and confidence are in the inventory |
| **Android there today** | The inventory's value for version 2.9.1. **limit**: a restriction, not something to match. **°**: the inventory's evidence is weak. n/a names the Android row, where there is one |
| **Just Talk** | Feature ID and one line |
| **Tier** | Free, or Pro (one purchase). **LM**: needs a language model, which is free on phones that can run it (opt-in beta, English) or your own key at the provider's price |
| **Milestone** | When the match is reached, then what is added later. "Not set": the brief gives none |

### 6.1 Activation & triggers

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-001 | **Push-to-talk hotkey.** Hold a key, speak, release | No (bubble hold instead) | JT-SRF-01 hold the Bead; JT-SRF-06 a key on an external keyboard starts and finishes | Free | M1b | **Same**: Holding the Bead is push-to-talk on a phone |
| WF-002 | **Brief-hold cancel.** Mac: a hold under about 0.5 s cancels | No° | JT-BEAD-01 a press under 250 ms is a tap, not a hold | Free | M1b | **Replaced by**: A short press starts hands-free instead of cancelling |
| WF-003 | **Hands-free (latched) mode, desktop.** Shortcut or bar click latches recording | Partial (tap on the bubble) | JT-BEAD-02 tap starts hands-free; tap the same spot to finish | Free | M1b | **Better**: No 20-minute stop; a long silence pauses instead |
| WF-004 | **Bubble tap = latched recording.** Tap to start; tick submits, X cancels | Yes | JT-SRF-01 tap the Bead; Done sits exactly where the Bead was | Free | M1b | **Better**: Same spot starts and finishes, a timer shows, no 5-minute stop |
| WF-005 | **Bubble press-and-hold = push-to-talk.** Hold to record, release to submit | Yes | JT-SRF-01 hold; Cancel and Keep listening appear beside the thumb | Free | M1b; M2 (changing the threshold) | **Better**: A hold can be cancelled or made hands-free; the threshold is published and adjustable |
| WF-006 | **Cancel (Android).** X discards at once; no way back | Yes | JT-CAP-09 Cancel, then Recover; kept 24 hours in History | Free | M1b | **Better**: Cancel can be taken back |
| WF-007 | **Cancel with undo (desktop).** Esc cancels; the notice offers Undo | No | JT-CAP-09 Recover on the Bead; JT-SRF-06 a Cancel key | Free | M1b | **Same**: Both let you undo a cancel |
| WF-008 | **Shortcut customisation.** Rebind seven actions; three keys at most | No | JT-STU-04 one table of triggers and actions, global or per app | Free | M1b (three keys); M2 (gestures); M3 (other hardware) | **Same**: More kinds of trigger, and per app; but three keys against their seven actions, and the keys may slip to M2 (§16) |
| WF-009 | **Mouse-button triggers.** Middle click and Mouse 4–10 | No | JT-SRF-06 mouse and stylus buttons, experimental | Free | M3 | **Replaced by**: Listed only as an experiment (JT-SRF-06), so not a match we can count on |
| WF-010 | **Paste / copy last transcript.** Shortcuts paste or copy the last text | No | JT-SRF-05 Insert last and Copy last in the notification; Insert last also in More | Free | M1b | **Same**: Insert last is also one of the Bead's accessibility actions |
| WF-011 | **"Press enter" spoken send.** Say "press enter" last to send | No° | §7.3 stage 1 "send it"; press send after inserting, per Mode | Free | M2 | **Same**: Off by default; allowed app by app |
| WF-012 | **Direct routing shortcuts.** Shortcuts send text to Slack, e-mail or calendar (title only) | No° | JT-AUTO output targets: a Mode hands its result to an app | Free (share sheet); Pro (sends by itself) | M3 | **Replaced by**: A key can start a Mode that sends to a chosen app |
| WF-013 | **Hardware control surfaces.** Logitech keys start dictation and show state | No | JT-SRF-06 keys on any external keyboard; JT-SRF-12 automation | Free | M1b (keys); M3 | **Replaced by**: No plug-in for one maker's hardware |
| WF-014 | **iOS keyboard trigger.** Mic key on Wispr's keyboard; user swipes back | No (top Android request) | JT-SRF-02 Just Talk keyboard | Free | M1a | **Same**: Returns to your own keyboard by itself, 3 s after *Inserted*, with no second app to keep open. Getting in takes up to two taps, a target a spike must confirm; the brief calls it "a fallback, not an equal" on some keyboards |
| WF-015 | **OS-level entry points.** Action Button, Siri Shortcuts, widget, Live Activity | No (no tile, widget or notification action) | JT-SRF-03 tile; -05 notification actions; -04 shortcuts and widget; -10 live update | Free | M1b; M3 (widget, start shortcuts, live update) | **Same**: Android's own equivalents |
| WF-016 | **Continuous Dictation (iOS).** Keep dictating while switching apps | No (app switch undocumented) | JT-BEAD-02 the session goes on; JT-INS-02 asks "Insert here?" | Free | M1b | **Same**: Never writes into the new app unasked |
| WF-017 | **Android: bubble is the only trigger.** Nothing else starts a dictation | Yes (limit) | JT-SRF-02 keyboard; -03 tile; -06 keys; Home microphone | Free | M1a; M1b | **Better**: Several ways in, some with no text box open |
| WF-018 | **Processing gate (sequential pipeline).** No new dictation while the last one processes | Yes° (limit) | §6.2 a hold starts the next one while the Bead works | Free | M2 | **Better**: One can wait; results go in in order, each to its own text box |
| WF-019 | **Tap debounce.** Repeat taps ignored for a moment | Unknown° | JT-BEAD-01 a second press within 500 ms is ignored | Free | M1b | **Same**: Our number is our own; theirs is unverified |
| WF-020 | **Wake word / voice trigger.** None for dictation | No° | §10.3 start by Voice Access, end with "stop listening"; wake phrase is D15 | Free | M1b; Later (wake phrase) | **Same**: Neither has a wake word at launch |

### 6.2 Overlay (Flow Bar / Flow Bubble) behaviour & settings

**2a. Desktop Flow Bar**

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-021 | **Flow Bar.** Floating pill: resting, recording, processing | Partial (the bubble) | JT-SRF-01 the Bead, five looks | Free | M1b | **Replaced by**: Our own control, told apart by outline, not colour |
| WF-022 | **Bar docking.** Drag to dock left or right; follows the display | Partial (snaps to an edge) | JT-BEAD-04 drag; either side; one position per orientation and display | Free | M1b | **Same**: Rests on an edge by default |
| WF-023 | **Hide / snooze the bar.** Hide for 1 hour or for good; hide from screen capture | Partial (10-minute snooze only) | §6.3 Hide…: for an hour, in this app, until I turn it back on | Free | M1b | **Same**: Any length from 1 minute to 24 hours, and per app. Hiding from a screen share is only a spike; the "Presenting" rule hides the Bead in meeting apps and when another display is connected instead |
| WF-024 | **Bar quick controls.** Right-click for microphone, language, auto-apply | No° | §6.3 More and the Mode chip; JT-CAP-06 microphone in Settings | Free | M1b (More); M2 (chip, microphone) | **Replaced by**: Mode and language are two taps from rest; the microphone is chosen in Settings, not from the Bead |

**2b. Android Flow Bubble**

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-025 | **Appear rule (default).** Text box focused and keyboard open | Yes | JT-BEAD-03 also shows with a hardware keyboard | Free | M1b | **Better**: You choose Everywhere, Only in apps I choose, or Only when I call it |
| WF-026 | **Keyboard-free reveal.** Optional switch: focus alone shows it | Yes (label unverified) | JT-BEAD-03 with the keyboard dismissed, the tab stays; tap it to talk | Free | M1b | **Same**: No switch to find |
| WF-027 | **Disappear rule.** Hides with the keyboard; stays during a dictation | Yes | JT-BEAD-03 gone within 150 ms; JT-BEAD-02 the pill stays while you talk | Free | M1b | **Same** |
| WF-028 | **Drag and dock.** Free height, snaps to left or right edge | Yes | JT-BEAD-04 drag, or Move with buttons; free placement and corner dock | Free | M1b; M2 (free, corner) | **Better**: Can be moved without dragging; not tied to an edge |
| WF-029 | **Rotation handling.** Keeps height on rotation; adapts to folds | Yes | JT-BEAD-04 one position per orientation, posture and display | Free | M1b; M3 (fold postures) | **Same**: The Bead stays on screen after a fold; a remembered place per fold posture comes later |
| WF-030 | **Position memory.** One global place, lost after a snooze | Partial (one global position; lost after a snooze) | JT-BEAD-04 one per orientation, plus "Keep it here in this app" | Free | M1b; M2 (per app) | **Better**: A per-app place exists |
| WF-031 | **Bubble size.** Four stops, 0.7× to 1.15× | Yes | §11.1 Bead size, 28–96 dp | Free | M1b | **Better**: Any size in a wider range; the touch target stays 48 dp |
| WF-032 | **Bubble opacity.** 20–100% | Yes | §11.1 idle opacity 20–100%, default 100% | Free | M1b | **Same**: The edge keeps 3:1 contrast at every opacity |
| WF-033 | **Shrink when idle.** Optional: shrinks after 5 s idle | Yes | §6.2 "Rest as a tab": the Bead waits as the slim tab until you touch it or a dictation starts | Free | M1b | **Same**: Off by default, as theirs is. Small from the start, not after 5 idle seconds |
| WF-034 | **Shrink to a dot.** Optional: shrinks to a dot | Yes | §6.2 "Rest as a tab" is the one smaller form | Free | M1b | **Replaced by**: A tab at the edge, not a dot |
| WF-035 | **Shrink in search fields.** Optional: shrinks in search boxes, not browser bars | Yes | JT-MODE-06 search and address bars get the tab | Free | M1b | **Better**: On by default and covers browser address bars |
| WF-036 | **Snooze.** Fixed 10 minutes, by a slow drag | Yes | §6.3 drag to Hide… | Free | M1b | **Better**: You choose how long |
| WF-037 | **Shake to end snooze.** Two firm shakes end a snooze | Yes | §6.2 tile, notification, app shortcut or Health; shake is opt-in (JT-STU-04) | Free | M1b; M3 (shake) | **Better**: Four ways back that need no motion. Shake itself comes later |
| WF-038 | **End snooze in app.** "End snooze now" on Home | Yes | JT-SRF-05 "Hidden until 15:20 · Bring back"; the tile | Free | M1b | **Better**: No need to open the app |
| WF-039 | **Shake to summon the bubble anywhere.** A shake brought it up anywhere | No (removed) | JT-SRF-03 tile; JT-STU-04 shake while hidden, opt-in | Free | M1b; M3 (shake) | **Replaced by**: The tile starts a dictation anywhere. Shake only brings back a hidden Bead, not one where no text box is open |
| WF-040 | **Recording state.** Start sound, waveform, tick and X | Yes | §6.2 Listening: colour, a step up in size, a timer; the edge follows your voice | Free | M1b | **Better**: Shows elapsed time and reads without colour |
| WF-041 | **Processing state.** Only Cancel works; text appears at the end | Yes | §6.2 Working: Cancel is reversible; "Use the on-device result now" | Free | M1b; M2 (remote engines) | **Better**: A slow engine never holds your words |
| WF-042 | **Error and recovery states on the bubble.** Toast, Retry, clipboard; Copy button for 5 s | Yes | JT-INS-01 Inserted, Check it or Kept, with buttons | Free | M1b | **Better**: Every dictation ends in a named outcome; Kept text waits for you |
| WF-043 | **Offline state.** Bubble turns grey; tap and hold blocked | Yes | JT-PRIV-02 dictation runs on the phone | Free | M1a; M1b (Bead) | **Better**: There is no offline state |
| WF-044 | **Reconnect / repair states.** Spinner, warning triangle, retry icon | Yes | JT-REL-04 "Bead is off" in the app, and on the tile and keyboard where Android still runs them (spike); JT-REL-07 a notice if the app is alive; JT-REL-01 Health | Free | M1b | **Replaced by**: Their bubble can show its own repair sign; the Bead cannot, because it goes when the service goes (§6.2). The cause and time are given where Android recorded them |
| WF-045 | **Word-limit and session-limit states.** Upgrade sheet or time-limit warning | Yes | No word or session limit (§2, JT-CAP-04) | Free | M1a | **Better**: Nothing to warn about |
| WF-046 | **Sensitive-field hiding.** Hidden in password, PIN, number and phone boxes | Yes | JT-MODE-06 never in masked or one-time-code boxes; the tab in number and phone boxes | Free | M1b; M2 (editing) | **Same**: Never in masked or one-time-code boxes. Number and phone boxes get the tab, so numbers can be dictated; a PIN box the app does not mask would get it too |
| WF-047 | **Banking / payment / password-manager hiding.** Hides by itself in banking apps and password managers; reads nothing there | Yes (fixed list) | §6.4 hidden by default in banking, payment and password-manager apps; nothing is read there and History keeps nothing from there | Free | M1b; M2 (editing) | **Better**: The same default, and you can change it per app; their list is fixed |
| WF-048 | **A pause that satisfies banking apps.** None: switch the service off in Android Settings | No | JT-REL-09 Bank mode switches the service off | Free | M1b | **Better**: One tap does what they send you to Android Settings for, and Android's shortcut brings it back. Some banks object even so (§6.4); reports, not tests |
| WF-049 | **User per-app hide / allow list.** None | No | JT-BEAD-03 Only in apps I choose; Hide… In this app; App Rules | Free | M1b; M2 (App Rules) | **Better**: You decide where it shows; they fix the list |
| WF-050 | **Notification replies and browser address bars.** Works there; Chrome may reject the text | Yes | §6.4 works in inline replies; address bars get Exact and no final full stop | Free | M1b | **Same**: No final full stop in an address bar. Whether text lands in replies and address bars is part of the insertion spike |
| WF-051 | **Surfaces where the bubble does not work.** Launcher search, dialler, custom input | Yes (limit; documented gaps) | JT-INS-08 "will be kept" badge; JT-SUP compatibility page | Free | M1b | **Better**: In apps known to refuse text you are told before you speak. In an unknown app you find out afterwards, and the text is kept |
| WF-052 | **Hardware keyboard / Samsung DeX.** Needs the keyboard-free switch; DeX poor | Partial (needs the keyboard-free switch) | JT-BEAD-03 full Bead with a hardware keyboard; DeX planned, pending tests | Free | M1b; DeX not set | **Same**: Hardware keyboards need no switch here. DeX support is claimed only after speak, land and undo pass there (§13) |
| WF-053 | **Screen-reader support for the bubble and app.** Works with TalkBack; some gaps | Yes | JT-ACC one labelled node with actions: Cancel, Undo, Move, Switch Mode, More | Free | M1b | **Same**: Move and Undo as actions are promised on top, but TalkBack, Switch Access and Voice Access on the overlay are still a spike; theirs is already tested with TalkBack |
| WF-054 | **Bubble appearance options.** None beyond size, opacity, shrink | No | JT-STU-01 three skins; JT-STU-04 gestures | Free; Pro (skin editor) | M2; M3 (editor) | **Better**: Colour, shape, meter and gestures can change |

### 6.3 Dictation engine & session limits

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-055 | **Cloud-only pipeline.** All speech goes to the cloud | Yes (limit; cloud only, no offline mode) | JT-PRIV-02 on the phone by default | Free | M1a | **Better**: Works in aeroplane mode (T1) |
| WF-056 | **Behaviour without network.** Cannot start offline; a mid-way drop keeps audio | Yes (limit) | JT-CAP-03 journal; JT-ENG-02 a local engine, where one covers the language | Free | M1a | **Better**: Starts and finishes offline. If no engine on the phone covers the language, the audio is kept with Retry |
| WF-057 | **iOS offline drafts ("Turtle mode").** On-device drafts when offline (title only) | No° | JT-ENG-02 a local engine, where one covers the language | Free | M1a | **Same**: Text on the phone when offline. Theirs is known from a title only, so no more is claimed |
| WF-058 | **Network diagnostics and VPN compatibility.** No connection test; a help article | No (help article only) | JT-REL-01 self-test; JT-SUP errors name the provider or key | Free | M1b; M2 (your keys) | **Better**: The default needs no network. T1 is run with and without a VPN |
| WF-059 | **Speech models.** Own cloud model, same on every plan | Yes (Americas first) | §7.2 engines you choose; JT-ENG-05 pinned versions | Free | M1a; M2 (your keys) | **Replaced by**: Accuracy is unproven until T8 measures both |
| WF-060 | **LLM formatter and latency budget.** Language model formats; target 700 ms | Yes | §7.3 Tidy, rules only; T4 target under 0.6 s offline | Free | M1a | **Replaced by**: Our speed is a target, not a measurement |
| WF-061 | **Client transport.** Not documented | Unknown° | None: Just Talk never connects to Wispr's service | — | — | **Not kept**: Independent design (§14) |
| WF-062 | **Session cap (Android).** 5 minutes, then it submits | Yes (limit; fixed) | JT-CAP-04 no fixed length | Free | M1a | **Better**: T5 runs 20 minutes; stops only when storage is low, and keeps the text |
| WF-063 | **Session cap (desktop).** 20 minutes, then it pastes | n/a (WF-062) | JT-CAP-04 no fixed length | Free | M1a | **Better**: No automatic stop |
| WF-064 | **Session behaviour (iOS).** 5 minutes; carries on when locked | n/a (WF-062) | JT-CAP-04 no cap; JT-BEAD-02 screen off pauses and keeps; JT-NOTE-04 | Free | M1b; M3 (screen-off Notes) | **Replaced by**: An ordinary dictation pauses when the screen goes off |
| WF-065 | **Elapsed / remaining-time display.** None on Android | No | JT-BEAD-02 elapsed timer | Free | M1b | **Better**: Shown in every session; they show none |
| WF-066 | **Live streaming transcript.** None: a waveform, then finished text | No | JT-SRF-02 live text in the keyboard; §6.5 Live text over the keyboard | Free | M1a; M2 (with the Bead) | **Better**: They show no words until the end. Needs an engine on the phone that covers the language |
| WF-067 | **Text insertion (Android).** Accessibility service inserts; clipboard if it fails | Yes | §7.4 commit like a keyboard; JT-INS-03 never overwrites a draft | Free | M1a; M1b (Bead) | **Same**: Built to avoid two faults reported there (only the first message lands; the hint is typed in). The insertion spike and T3, which includes the fiftieth message in one open chat, test whether it does |
| WF-068 | **Insertion verification and its limits.** Tries to confirm; may say nothing | Yes | JT-INS-01 only the app's own signal counts; JT-INS-09 never twice | Free | M1a; M1b (Bead) | **Better**: Text that cannot be confirmed is always shown as Check it. How often that happens is not known yet (T3) |
| WF-069 | **Wrong-app guard.** Refuses to insert into an unrelated app | Yes | JT-INS-02 tied to the text box, not just the app | Free | M1a; M1b (Bead) | **Better**: A different box in the same app is protected too |
| WF-070 | **Text insertion (desktop).** Pastes, then restores the clipboard | n/a (WF-067) | §7.4 no clipboard first; JT-INS-05 can forbid it | Free | M1b | **Replaced by**: When paste is used it is announced, but your copied item cannot be restored |
| WF-071 | **Text insertion (iOS).** Through the iPhone keyboard | n/a° (WF-067) | JT-SRF-02 through the keyboard's own connection | Free | M1a | **Same** |
| WF-072 | **Whisper / quiet speech.** Claimed to work; no setting | Partial (claim only; no setting) | JT-CAP-05 quiet speech is never discarded; JT-CAP-07 Quiet voice; T8 | Free | M1a; M3 (Quiet voice) | **Same**: A setting comes in M3. Whether whispering is understood as well as there is what T8 will show |
| WF-073 | **Speed claims.** "30% faster" at launch | Yes | §2.1 scorecard with T4 and T8 | Free | M1a | **Replaced by**: A published test against rivals instead of a claim. It does not say who is faster until it is run |
| WF-074 | **Audio / video file transcription.** Not supported | No | JT-SRF-07 transcribe shared audio up to 15 minutes | Free; Pro (longer, subtitles) | M3 | **Better**: They have none. Audio only, not video |

### 6.4 AI auto-edits / cleanup / Smart Formatting

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-075 | **Smart Formatting (switch).** Always on, no switch | Partial (feature yes, control no) | §7.3 Exact or Tidy; a recipe of switches | Free | M1a; M2 (recipe) | **Better**: Each part has its own switch |
| WF-076 | **Auto Cleanup level (Beta).** None, Light, Medium; one setting for all apps | No | §7.3 Exact, Tidy, Rewrite, Custom | Free; LM (Rewrite, Custom) | M1a; M2 (Rewrite, Custom) | **Same**: Set per Mode and per app, which theirs is not. But fixing grammar and rewording (their Light and Medium) need a language model here |
| WF-077 | **Filler removal.** Removes um, uh, false starts, repeats | Yes (always on) | §7.3 Tidy removes fillers, stutters and repeats | Free | M1a (English); M2 (five more languages) | **Replaced by**: Rules, not a language model. "Like", "you know" and false starts with no cue stay in (text spec); one published test of such rules caught about nine fillers in ten |
| WF-078 | **Backtrack (self-correction).** "5 pm, no actually 6 pm" becomes "6 pm" | Yes (always on) | §7.3 Tidy handles like-for-like swaps with a cue | Free; LM (free-form) | M1a (English); M2 (five more languages, Rewrite) | **Replaced by**: Tidy fixes simple swaps only; the brief says it does not promise more (§7.3). Freer changes of mind need Rewrite |
| WF-079 | **Automatic lists and paragraphs.** Spoken sequences become lists | Yes (plain-text lists) | §7.3 Tidy: lists, and paragraphs at long pauses | Free | M1a (English); M2 (five more languages) | **Same** |
| WF-080 | **Spoken punctuation and breaks.** "Comma", "new line", "new paragraph" | Yes | §7.3 stage 1 spoken commands | Free | M1a (English); M2 (five more languages) | **Same**: Tested not to fire in "trial period" |
| WF-081 | **Numbers and units.** Standardises numbers and units | Yes | §7.3 stage 3 Formatter: numbers, units, dates, currency | Free | M1a (English); M2 (five more languages, variants) | **Same**: Works the same whichever engine you use |
| WF-082 | **Context-aware punctuation and capitalisation.** Drops the full stop in chats; fits the cursor | Yes | §7.3 Joiner; Message Mode | Free | M1a; M2 (Message) | **Same** |
| WF-083 | **Capitalisation control.** No setting | No° | §7.3 recipe: capitals, casual lower case | Free | M2 | **Better**: No setting was found there |
| WF-084 | **Diff and undo of AI edits.** Desktop diff with Accept and Undo | No° (raw text never shown) | JT-TXT-02 original always kept, with a diff; Original and the struck-through words under More | Free | M1b; M2 (Original on the strip) | **Better**: Tap one removed word to bring it back. After a Rewrite, Original is one tap on the Undo strip |
| WF-085 | **Documented cleanup failure modes.** Can drop or rewrite words; no opt-out | Yes (limit) | §7.3 Tidy cannot write a word; Exact | Free | M1a | **Better**: T10 checks that Tidy adds nothing. It can still delete too much, so the original is kept |
| WF-086 | **Per-app or per-dictation cleanup level.** None | No° | JT-TXT-01 level per Mode and app; JT-MODE-03 Try another Mode | Free | M2 | **Better**: They have one setting for everything, or none |

### 6.5 Styles & tone

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-087 | **Styles per app category.** Four presets for four kinds of app | Yes | JT-MODE-01, -02 Modes and App Rules | Free; LM (Rewrite, Custom) | M2 | **Same**: Any number of Modes, chosen per app and editable. But extra exclamation marks ("Excited") need Custom, so a language model |
| WF-088 | **"Gen Z" style.** Extra preset, not on Android | No | §7.3 Custom, in your own words | Free, LM | M2 | **Replaced by**: No built-in slang Mode |
| WF-089 | **English-only.** Styles work in English only | Yes (limit) | JT-LANG-02 a table of what works in each language | Free | M2 | **Better**: The full stop, lower case and Custom are not tied to English, and Tidy's rules cover six languages by M2 |
| WF-090 | **Defaults.** Personal casual, the rest formal | Yes | §8 "Use Message in messaging apps?", asked once | Free | M2 | **Replaced by**: Nothing changes how you write until you say yes |
| WF-091 | **App → category mapping.** Wispr decides which app is which | Yes (no user mapping) | §8 App Rules per app or kind of app | Free | M2 | **Better**: You decide |
| WF-092 | **Applying a change.** Save, then the next dictation only | Yes | JT-MODE-03 Try another Mode | Free | M2 | **Better**: Also re-runs a dictation already made |
| WF-093 | **Style setup prompt.** A card stays until you finish it | Yes | JT-ONB-07 "How tidy?" | Free | M2 | **Replaced by**: One optional step, no standing card |
| WF-094 | **iOS keyboard style switcher.** A style picked on the keyboard lasts 15 minutes | No | JT-MODE-02 the Mode chip, above the Bead | Free | M2 | **Better**: This once, while I am in this app, or always here |
| WF-095 | **Style sync.** Styles follow the account across devices | Yes° | JT-SYNC-01, -02 backup, phone transfer, one file; JT-SYNC-03 live sync | Free | M2; Later (live sync) | **Replaced by**: A copy, not a live link, until our own sync ships (D7) |
| WF-096 | **User-defined styles / free-form prompt.** Not possible | No° | JT-MODE-01 your own Modes; rule chips; Custom | Free; LM (Rewrite, Custom) | M2 | **Better**: They offer presets only |

### 6.6 Command Mode & Transforms

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-097 | **Command Mode: edit selection.** Select text and say the change | No | JT-EDIT-01 Edit by voice | Free, LM | M2 | **Better**: Shows before and after, then you apply. Not Pro, but needs your own key or a phone that can run a model |
| WF-098 | **Command Mode: generate / ask.** Ask with nothing selected; answer goes in | No | JT-EDIT-03 Ask: speak a question, get an answer | Free, LM | M2 | **Same**: The answer waits in a card with Insert and Copy |
| WF-099 | **Web search hand-off.** Opens Perplexity | No | JT-EDIT-03 hands off to the phone's search app | Free, LM | M2 | **Replaced by**: Your search app, not a fixed one |
| WF-100 | **Recall and calendar read.** Recalls past dictations and reads the calendar | No° | None. History can be searched (JT-HIST) | — | — | **Not kept**: Would need your calendar, and would send History to a language model (D7) |
| WF-101 | **Voice-configured rules.** A spoken preference becomes a setting | No° | JT-EDIT-06 "Always do this" after an edit | Free, LM | M2 | **Replaced by**: Only offered after an edit, and only as a dictionary rule or a Mode instruction; you cannot just say a preference |
| WF-102 | **Transforms (Beta).** One shortcut rewrites the selection | No | JT-EDIT-05 apply a Mode; JT-SRF-08 selection menu | Free, LM | M2 | **Better**: Any Mode, your own included, with before and after shown. Not Pro, but needs a language model |
| WF-103 | **Auto Apply After Dictation.** A rewrite runs after every dictation | No | §8 the Mode an App Rule picks | Free, LM | M2 | **Better**: Set per app |
| WF-104 | **Custom transforms.** Eight, stored on one computer | No | JT-MODE-01 unlimited; JT-MODE-04 export | Free, LM | M2 | **Better**: No ceiling, and they can be moved |
| WF-105 | **Polish rules.** Seven switches, five own rules | No° | §7.3 rule chips: Shorter, Clearer, Keep my tone, ten of your own | Free, LM | M2 | **Same**: Three chips and ten rules of your own, against seven switches and five |
| WF-106 | **Writing samples.** Up to five samples per prompt | No° | §8 writing samples in a Mode | Free, LM | M2 | **Same** |
| WF-107 | **Polish on iOS.** Polish on iPhone, rolling out | No° | JT-EDIT-05 apply a Mode to the selection | Free, LM | M2 | **Same** |
| WF-108 | **Translate selected text.** Only as an edit of selected text | No | JT-EDIT-05 with Translate Mode | Free, LM | M2 | **Same**: Needs your key until the M3 spike (JT-LANG-05) |

### 6.7 Dictionary

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-109 | **Personal dictionary.** Add words, 60 characters each | Yes | JT-DICT-01 terms and replacements | Free | M1a; M2 (all kinds) | **Same**: No ceiling, no account, scopes per app and Mode. Whether the default engine can be steered by your words is a spike; until then a term helps less than a replacement |
| WF-110 | **Active-set cap.** Only the 200 most recent words count | Yes (limit) | JT-DICT-02 replacements always run; pinned terms win | Free | M1a; M2 (biasing) | **Same**: Engines have a limit here too; it is shown, and replacements have none |
| WF-111 | **Replacement rules ("Correct a misspelling").** Synced rules apply; cannot be made on Android | Partial (read-only) | JT-DICT-01 replacement: heard → written | Free | M1a | **Better**: Made on the phone |
| WF-112 | **Auto-learned words.** Desktop adds corrected names by itself | Unknown (no Android auto-learn setting documented) | JT-DICT-03 proposes a word; JT-DICT-05 Teach from text | Free | M2 | **Better**: Asks before adding; also learns from text you share |
| WF-113 | **Starred priority / sorting.** Starred words win | No° | §9 pinned terms win | Free | M2 | **Same**: Sorting is not specified |
| WF-114 | **Bulk import.** CSV, paid, 1,000 entries | No | JT-DICT-04 CSV, plain lists, other apps' lists | Free | M2 | **Better**: Free, on the phone, more formats |
| WF-115 | **Export.** None | No° | JT-DICT-04 and JT-SNIP export to a file | Free | M2 | **Better**: They have no export |
| WF-116 | **Team / shared dictionary.** Shared words from a team plan | Partial (view/use on eligible plans) | JT-STU-09 word list as a file; JT-TEAM signed pack that updates | Free | M2 (file); M3 (pack) | **Replaced by**: No team account; you see a diff before an update |
| WF-117 | **Dictionary / snippet uniqueness.** A word cannot be both term and snippet | Yes (limit) | §7.3 stage 4: cues are matched against the words as heard, before replacements | Free | M2 | **Better**: One word can be both; saving a clash warns you |

### 6.8 Snippets

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-118 | **Snippets (voice text expansion).** Say the trigger, get up to 4,000 characters | Yes | JT-SNIP say a cue, get the expansion | Free | M2 | **Same**: 20,000 characters, and variables. But inside a sentence the cue needs pauses around it; theirs does not |
| WF-119 | **Rich-text snippets.** Formatted text in some apps | Partial (formatted only in compatible apps) | JT-SNIP rich text where the text box accepts it | Free | M2 | **Same** |
| WF-120 | **Android snippet editing.** Add, edit, delete by swipe | Yes | §5.1 Words: snippets | Free | M2 | **Same** |
| WF-121 | **Snippet bulk import.** JSON, paid | No | JT-SNIP import and export | Free | M2 | **Better**: Free, and it exports |
| WF-122 | **Team snippets.** Shared replies from a team plan | Partial (by sync) | JT-STU-09 snippet set as a file; JT-TEAM signed pack | Free | M2 (file); M3 (pack) | **Replaced by**: As WF-116 |
| WF-123 | **Long-snippet insertion.** Long ones may paste in part | Yes (limit; known failure) | JT-INS-09 several writes, in order | Free | M2 | **Better**: Says which part arrived and keeps the rest |
| WF-124 | **Variables / placeholders in snippets.** None | No° | JT-SNIP date, time, cursor, a prompt, clipboard | Free | M2 | **Better**: They have static text only. The clipboard variable works in the keyboard and the app only |

### 6.9 Scratchpad / Notes

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-125 | **Scratchpad (desktop).** Floating pad, tabs, images, versions | No | JT-NOTE-01, -02 Notes card over the current app | Free | M2 | **Replaced by**: Pin, search and versions; no images or tabs |
| WF-126 | **Scratchpad / Notes (iPhone).** Notes by date, searchable | No | JT-NOTE-02 list by date, search, pin, edit, versions | Free | M2 | **Same** |
| WF-127 | **Scratchpad on Android / dictate with no field focused.** Absent | No | §5.1 Home microphone; JT-SRF-03 tile | Free | M1a (in the app); M1b (tile); M2 (Notes) | **Better**: Dictate with no text box open |
| WF-128 | **Notes sync.** Notes follow the account | No | JT-SYNC-01, -02 opt-in backup and file; JT-SYNC-03 | Free; Pro (live sync) | M2; Later (live sync) | **Replaced by**: A copy, not a live link |
| WF-129 | **Scratchpad as paste-failure safety net.** A failed paste opens the pad | No° (clipboard and history) | §7.4 Kept; send it to Notes | Free | M1b; M2 (Notes) | **Same** |
| WF-130 | **Admin: disable Scratchpad.** Organisation switch | n/a (no Scratchpad on Android) | JT-TEAM managed key: Notes off | Free | M3 | **Same** |

### 6.10 Notetaker / meetings

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-131 | **Bot-free meeting recorder.** Records calls and rooms; writes a summary | No ("coming soon") | None for calls or summaries. Nearest: JT-NOTE-04 (M3), speaker labels (Later), both under D16 | — | — | **Not kept**: The meeting assistant is dropped (D7) |
| WF-132 | **Notetaker settings.** Call detection, 30 min to 3 h, 21 languages | No | None | — | — | **Not kept**: Part of the meeting assistant (D7) |
| WF-133 | **Briefs, Ask, sharing, organisation.** Briefs, questions across meetings, sharing | No | None | — | — | **Not kept**: Part of the meeting assistant (D7) |
| WF-134 | **iPhone scope.** Room recording on iPhone, also when locked | No | JT-NOTE-04 long capture with the screen off | Free | M3 | **Replaced by**: Transcript in Notes; no summary promised |
| WF-135 | **Retention and allowance.** Free keeps 30 days of meetings | No | §9 Notes are kept until you delete them | Free | M2; M3 (long capture) | **Replaced by**: No allowance and no expiry |
| WF-136 | **Meeting-recording recovery; menu-bar agenda.** Recovers a broken recording; Mac agenda | No | JT-CAP-03 the journal covers every session | Free | M1a; M3 (long capture) | **Replaced by**: Every dictation can be recovered, but there is no meeting recording to recover and no calendar |

### 6.11 History & recovery

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-137 | **History list.** By date; copy, retry, report, delete | Yes | JT-HIST every dictation, with its outcome | Free | M1a | **Better**: Adds audio, the original and the outcome |
| WF-138 | **Search, edit, re-insert in history.** None on Android | No° | JT-HIST search, edit, Insert | Free | M1a (Insert); M2 (search, edit) | **Better**: They have none of the three on Android |
| WF-139 | **History capacity (Android).** 25,000 to 100,000 entries by free space | Yes (limit) | JT-HIST you set age and storage budget | Free | M1a | **Better**: Text stays until you delete it |
| WF-140 | **History never syncs.** Local only; a new phone starts empty | Yes (limit) | JT-SYNC-01, -02 backup or file, if you opt in | Free | M2 | **Better**: History can move to a new phone |
| WF-141 | **Retry / re-transcribe.** Failed ones only, needs internet | Yes (failed only) | JT-HIST Retry; JT-MODE-03 Try another Mode or language | Free | M1b; M2 (any dictation) | **Better**: Any dictation, in any Mode or language, offline too, while its audio is kept (7 days by default) |
| WF-142 | **Audio retention and playback.** Audio stored, no playback | Partial (stored, no playback) | JT-HIST play; 7 days by default | Free | M1a | **Better**: You can hear it and set how long it stays |
| WF-143 | **Clipboard fallback (Android).** Failed text overwrites the clipboard | Yes | §7.4 Kept; JT-INS-05 "Never touch my clipboard" | Free | M1b | **Better**: The clipboard step is announced and can be forbidden |
| WF-144 | **Recover after timeout.** Button after the 20-minute stop | No (submits at 4:59) | JT-CAP-03 the journal saves speech as you talk | Free | M1a | **Better**: No timeout; a killed session comes back |
| WF-145 | **Undo / re-insert last result.** None | No | JT-INS-06 Undo; JT-SRF-05 Insert last | Free | M1a (keyboard); M1b | **Better**: They have neither on Android. On the keyboard, Undo lasts only until it hands back to yours |
| WF-146 | **Delete one entry.** Delete; server copies remain | Yes | JT-HIST Delete; 24 hours in Recently deleted, or "Delete now" | Free | M1a | **Better**: Can be taken back for a day, and Just Talk holds no other copy |
| WF-147 | **Clear all history.** Only by signing out | No | JT-PRIV-06 delete everything; JT-HIST by date or app | Free | M1a; M2 (by date, app) | **Better**: No sign-out needed; pick what goes |
| WF-148 | **Sign-out wipes local data.** Signing out deletes everything | Yes (limit) | JT-PRIV-01 no account | Free | M1a | **Better**: Nothing to sign out of |
| WF-149 | **Report a transcript.** Sends the transcript; may train on it | Yes | JT-SUP Report a problem; you can add that one dictation by hand | Free | M1a | **Better**: Nothing goes until you have seen it, and nothing is used for training (JT-PRIV-07) |
| WF-150 | **Export history.** None | No° | JT-SYNC-02 History and audio in one file | Free | M2 | **Better**: They have no export |

### 6.12 Languages & translation

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-151 | **Language coverage.** 100+ languages, one per dictation | Yes | JT-LANG-02 table per language; JT-LANG-04 mixed pairs | Free (your key or the phone's recogniser where no engine on the phone is good enough) | M1a (English); M2 | **Replaced by**: Commands and Tidy in six languages by M2. Any other language an engine covers works in Exact, and in Rewrite with your key. No total promised |
| WF-152 | **Auto-detect (all languages).** Desktop and iPhone detect from all | No | JT-LANG-01 detects among up to three active; JT-LANG-02 the table shows how often a pair is mixed up | Free | M2 | **Replaced by**: Three at a time, not all |
| WF-153 | **Android language selection.** Pick one or more; at least one | Yes | JT-ONB-02; JT-LANG-01 a list of any length, three active | Free | M1a; M2 (several) | **Same** |
| WF-154 | **Languages that cannot be auto-identified.** Some must be picked by hand | Yes (limit) | JT-LANG-01 you pick; the chip switches; JT-LANG-02 the table says which can be detected | Free | M2 | **Same**: Some must be picked by hand here too |
| WF-155 | **Variants and exclusive pairs.** British, Swiss German, Cantonese, Hinglish | Yes (minus Canadian English) | JT-LANG-03 variants and scripts; JT-LANG-04 mixed pairs | Free (your key or the phone's recogniser for mixed Hindi and English, and for Cantonese) | M1a (English); M2 | **Replaced by**: Spellings and scripts, yes. Recognising Cantonese, or Hindi alone or mixed with English, needs your key or the phone's recogniser until an engine on the phone meets the bar |
| WF-156 | **Quick language switch.** One click on desktop | No | JT-LANG-01 the Mode chip switches language | Free | M2 | **Same** |
| WF-157 | **Translate-on-dictate.** None on any platform | No | JT-LANG-05 Translate Mode | Free, LM | M2 | **Better**: They have none. Needs your key until the M3 spike |
| WF-158 | **App UI languages.** Desktop has several | Unknown° | JT-LANG-06 English; then German, Spanish, French, Brazilian Portuguese | Free | M1a; M2 (four more) | **Same** |

### 6.13 Context awareness

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-159 | **Context Awareness (desktop).** Reads app, screen and conversation; sends it | n/a (WF-163) | §9 Context, by class | Free | M2 | **Replaced by**: Off for remote engines until you allow it per app |
| WF-160 | **Screenshot / screen-OCR context.** Optional full-screen screenshot | No° | §9 "No screenshots, ever" | — | — | **Not kept**: Never takes screenshots (D7) |
| WF-161 | **App categories used for context.** Six kinds of app | Partial (four, for styles) | §8 rules by app, kind of app and kind of text box | Free | M2 | **Better**: Finer, and you can set them |
| WF-162 | **Turning it off (desktop).** Desktop switch; app name still used | n/a (WF-164) | §9 Context switch and per-app consent | Free | M2 | **Better**: Remote sharing starts off |
| WF-163 | **Context awareness (Android).** Reads nearby text before transcribing | Yes | §9 Landing check; Context for names | Free | M1b; M2 (Context) | **Replaced by**: By default it reads up to 40 characters each side of the caret, for spacing and capitals and to check that the text arrived; names if you switch that on. Nothing promises to match the tone or avoid repeats, as theirs does. Every read is in the Access log |
| WF-164 | **Context-awareness off-switch (Android).** None documented | Assume present (likely absent) | §9 switches for Landing check, Context and Learning window; JT-PRIV-08 Pause | Free | M1b; M2 (Context) | **Better**: Each class has its own switch |
| WF-165 | **What the Android accessibility service reads.** Statement in the listing and help pages | Yes | JT-PRIV-12 table of every use; JT-PRIV-04 Access log | Free | M1b | **Better**: You can check it on your own phone |
| WF-166 | **Org-wide context control.** Admins switch it off for all | n/a (web admin setting; reaches Android through the account) | JT-TEAM managed key: context off | Free | M3 | **Same** |
| WF-167 | **Per-dictation record of what context was sent.** None | No° | JT-PRIV-03 a Receipt for every dictation | Free | M1b | **Better**: They have none. "Show exactly what was sent" |

### 6.14 Audio input, sounds & haptics

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-168 | **Microphone selection.** Desktop picker with level meter | No | JT-CAP-06 microphone picker | Free | M2 | **Same** |
| WF-169 | **Bluetooth / wired / USB mics (Android).** Follows Android's routing | Yes (with caveats) | JT-CAP-06 phone microphone by default; opt in per headset | Free | M1a; M2 (headsets) | **Better**: A headset never takes over unasked. Until M2 only the phone's own microphone is used |
| WF-170 | **Start-of-speech capture (pre-roll).** None; first words can be lost | No (known fault) | JT-CAP-02 audio kept from the press; the cue waits for real audio | Free | M1a; M1b (Bead) | **Better**: Late headsets show "Starting…". How fast the first audio arrives is a target (T6), and starting from the Bead is a spike on some makers |
| WF-171 | **Mic route change mid-dictation (Android).** Keeps going or stops; articles disagree | Yes° (behaviour unresolved) | JT-CAP-06 connecting a device changes nothing; if the microphone in use disappears, recording moves to the phone's own and the pill says so | Free | M1b | **Better**: Nothing already said is lost, and the dictation goes on. Both of their articles say that losing the microphone stops it |
| WF-172 | **Silence / dead-mic warnings.** Desktop warns at 5 and 15 s | Partial° (missing-permission card only) | JT-BEAD-02 "No sound from the microphone"; Needs you | Free | M1b | **Better**: Never shown because you paused to think |
| WF-173 | **Start / stop sounds.** Always play | Partial (sounds yes, control no) | §6.6 four sounds, each with a switch | Free | M1b | **Better**: Off by default; on with a screen reader |
| WF-174 | **Mute other audio while dictating.** Desktop mutes music | No | JT-CAP-10 keep playing, lower or pause | Free | M2 | **Better**: Three choices, per Mode |
| WF-175 | **Haptics.** Session warning and snooze only | Partial (events only, no control) | §6.6 a haptic for every state change | Free | M1b | **Better**: Can be switched off |
| WF-176 | **Hearing-aid microphone.** Unproven claim about hearing-aid microphones | Unknown° | JT-CAP-06 in the microphone picker, where Android lists it as an input | Free | M2 | **Same**: Which phones list one is not known. The claim about theirs is unproven too |
| WF-177 | **Input level meter / gain control.** Desktop level meter; no gain control | Partial° (waveform) | §6.1 the edge follows your voice; JT-CAP-07 Noisy place | Free | M1b; M3 (Noisy place) | **Same**: No gain control in either |

### 6.15 Insights & stats

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-178 | **Insights page.** Speed percentile, corrections, streak map | No | JT-STAT words, speed, time saved, by app and Mode | Free; Pro (trends) | M2; M3 (trends) | **Replaced by**: No percentile; trends over time are Pro |
| WF-179 | **Android Home stats.** Words, streak, speed, apps | Yes (minimal) | JT-STAT words, speed, time saved, streak calendar | Free | M2 | **Better**: Adds time saved, use by Mode and how often you used Undo. Opens from Settings, not Home |
| WF-180 | **Share cards.** Nine card types | No | JT-STAT a share card you send yourself | Free | M2 | **Same**: One card |
| WF-181 | **Voice Profile.** Persona, peak time, catch phrase | No° | None | — | — | **Not kept**: Stats count; they do not describe you (D7) |
| WF-182 | **Team leaderboard.** Ranks the team by words and speed | No | None | — | — | **Not kept**: Stats compare you with nobody (D7) |
| WF-183 | **In-keyboard nudges (iOS).** Cards for limits, streaks and tips | No | None: §10.4 one passing element at most | — | — | **Not kept**: Quiet by default (D7) |

### 6.16 Coding / IDE features

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-184 | **Variable recognition.** Reads code symbols from the editor | No | §8 Technical Mode | Free | M2 | **Replaced by**: Keeps code terms; does not read an editor's symbols |
| WF-185 | **File tagging.** Say a file name to attach it | No | §8 Technical Mode: "index dot ts" → `index.ts` | Free | M2 | **Replaced by**: Writes the name; attaches nothing |
| WF-186 | **Terminal and CLI handling.** Pastes into terminals in parts | No | JT-INS-10 line breaks held back; Check it | Free | M1a; M1b (Bead) | **Same**: Nothing runs by accident. Expect Check it, not Inserted; landing in terminals is part of the insertion spike |
| WF-187 | **Prompt Engineer transform; "AI prompts" category.** Turns text into a prompt | No | §8 Brief an AI | Free, LM | M2 | **Same** |

### 6.17 Accounts, sync & teams

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-188 | **Account requirement and sign-in.** Account needed everywhere | Yes (mandatory) | JT-PRIV-01 no account | — | — | **Not kept**: Mandatory sign-in is dropped (D7) |
| WF-189 | **Browser sign-in hand-off.** Sign-in through a browser tab | Yes | JT-PRIV-01 no account | — | — | **Not kept**: Nothing to sign in to (D7) |
| WF-190 | **Change e-mail or sign-in method.** By support request | No° (support only) | JT-PRIV-01 no account | — | — | **Not kept**: No account, no sign-in e-mail (D7) |
| WF-191 | **Sync model.** Words, snippets, styles and plan follow the account | Yes | JT-SYNC-01, -02 backup, phone transfer, one file; JT-SYNC-03 live sync | Free | M2; Later (live sync) | **Replaced by**: A copy, not a live link, until our own sync ships (D7) |
| WF-192 | **Switching accounts (Android).** Wipes the last account's history | Yes | JT-PRIV-01 no account | — | — | **Not kept**: No accounts to switch (D7) |
| WF-193 | **Delete account.** By support request | No (support only) | JT-PRIV-06 delete everything, in the app | Free | M1a | **Replaced by**: At once, with no request |
| WF-194 | **Team workspace.** Invites, seats, one bill | Partial (membership only) | JT-TEAM signed packs | Free | M3 | **Replaced by**: No seats, invites or central billing |
| WF-195 | **SSO.** SAML sign-in | Yes (sign-in) | None | — | — | **Not kept**: No accounts (D7) |
| WF-196 | **Enterprise IT.** Provisioning, audit logs, device management | No (no MDM on Android) | JT-TEAM managed configuration | Free | M3 | **Replaced by**: Device management yes; provisioning and audit logs not kept (§10.6) |
| WF-197 | **Admin data controls.** Organisation locks | Partial (locks shown) | JT-TEAM managed keys: on-device only, allowed engines, context off, Notes off, retention and more | Free | M3 | **Replaced by**: Set by the phone's management, not a web admin |
| WF-198 | **Team insights (admin).** Web dashboard for managers | No° | None | — | — | **Not kept**: No hosted dashboards (D7) |
| WF-199 | **Android work profile.** Must be installed in the personal profile | Partial (personal-profile install only) | JT-TEAM keyboard and tile work inside the work profile; JT-REL-06 | Free | M1a; M1b (tile, detection) | **Better**: A work-profile install can dictate; the Bead still needs a personal one |
| WF-200 | **E-mail / marketing preferences.** Marketing opt-out on the web | Partial° (web) | None | — | — | **Not kept**: No account, so no address to write to (D7) |

### 6.18 Privacy & data controls

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-201 | **Model-training control.** On by default; can opt out | Yes | JT-PRIV-07 never trains | Free | M1a | **Better**: Nothing to opt out of |
| WF-202 | **Dictation cloud-storage switch.** Cloud copy of dictations | Assume present (sources conflict) | JT-PRIV-02 on the phone; "offline only" switch | Free | M1a; M2 (switch) | **Better**: There is no Just Talk cloud copy to switch off |
| WF-203 | **Local data storage policy.** Keep, 24 hours, or never | Assume present (users did not have it by September) | JT-HIST retention, "keep nothing" | Free | M1a | **Better**: Audio and text set apart, plus a storage budget |
| WF-204 | **Zero data retention.** Organisation setting | n/a (set by the organisation; reaches Android through the account) | JT-PRIV-02 nothing sent by default; JT-TEAM "on-device only" | Free | M1a; M3 (managed) | **Replaced by**: With your key, the provider's own policy applies and is shown |
| WF-205 | **HIPAA.** Signed agreement on Growth and up | Partial (locks shown; agreement signed elsewhere) | None | — | — | **Not kept**: No Just Talk server receives dictations, so we claim nothing here (D7) |
| WF-206 | **Certifications.** SOC 2, self-reported | n/a (company-wide) | None | — | — | **Not kept**: As WF-205 (D7) |
| WF-207 | **Data location and encryption.** United States only, encrypted | Yes | JT-PRIV-06 encrypted on the phone | Free | M1a | **Better**: No Just Talk server holds your words |
| WF-208 | **Subprocessors and telemetry.** Several processors; Android trackers unknown | Unknown | JT-PRIV-05 no analytics; JT-PRIV-11 table | Free | M1a | **Better**: Everything that can leave is listed, with a control |
| WF-209 | **Data copy / deletion requests.** By support request | No (support only) | JT-PRIV-06 delete everything; JT-SYNC-02 one-file copy | Free | M1a; M2 (one file) | **Better**: Done in the app |
| WF-210 | **Sensitive-content safeguards (Android).** Hidden in password boxes; sensitive clips flagged | Yes | JT-MODE-06 masked and one-time-code boxes: never; §7.4 sensitive, self-clearing clip | Free | M1b | **Same**: Banking apps: see WF-047 |
| WF-211 | **Play Data safety declaration.** Google's categories | Yes° | JT-PRIV-11, -12 two published tables | Free | M1a; M1b (accessibility table) | **Better**: Names each destination and how to stop it |
| WF-212 | **Google Play accessibility review prompts.** Play asks users to review access | Yes (limit) | §10.4 Health explains it first | Free | M1b | **Same**: The same prompt from Google Play; you are told beforehand |

### 6.19 Integrations & API

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-213 | **Voice Interface API.** Partners only | No | JT-SRF-09 recogniser for other apps; JT-SRF-12 | Free; Pro (text grants) | M3 | **Replaced by**: For apps on the phone, not a web service |
| WF-214 | **MCP connector.** Gives meetings and notes to AI tools | No | None | — | — | **Not kept**: Part of the meeting assistant (D7) |
| WF-215 | **App connectors.** Gmail, Slack, calendar, Perplexity | No° | None | — | — | **Not kept**: Part of the meeting assistant (D7). Search hand-off: see WF-099 |
| WF-216 | **Hardware plugins.** Logitech plug-in | No | JT-SRF-06 keys on any external keyboard | Free | M1b; M3 | **Replaced by**: As WF-013 |
| WF-217 | **Android automation surface.** None | No | JT-SRF-03 tile; JT-SRF-07 share target; JT-AUTO, JT-SRF-12 intents and Tasker | Free (Control); Pro (text, settings, hooks) | M1b (tile); M2 (share); M3 (automation, after its spike) | **Better**: They have none of these. The tile and the share target do not wait for the automation spike |

### 6.20 Pricing, plans & limits

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-218 | **Plans (US web list, Dec 2026).** Free with a weekly cap; Pro $15 a month | Yes (Free and Pro apply) | §15 Free, and one Pro purchase | Free; Pro | M1a; M3 (Pro) | **Replaced by**: No subscription and no metered dictation |
| WF-219 | **What Pro buys on Android.** Removes the word cap | Yes | §15 Pro: editors, automation, scheduled backup | Pro | M3 | **Replaced by**: Sells tools, never words |
| WF-220 | **Free weekly word cap (Android).** Slowed at 1,000, blocked at 1,500 | Yes (limit) | §2 on-device dictation is unmetered | Free | M1a | **Better**: No cap |
| WF-221 | **Mobile pooling.** iPhone and Android share one total | Yes° (limit; pooled with iOS) | §2 no total | Free | M1a | **Better**: No cap |
| WF-222 | **Free weekly word cap (desktop).** Slowed at 2,000, blocked at 5,000 | n/a (WF-220) | §2 no cap | Free | M1a | **Better**: No cap |
| WF-223 | **Weekly reset.** Sunday 23:45 UTC | Yes (limit) | §2 nothing to reset | Free | M1a | **Better**: No cap |
| WF-224 | **Usage display (Android).** A bar and a stage, seldom a number | Partial (bar and stage; assume a number can appear) | §2 nothing to meter | Free | M1a | **Better**: No allowance; Stats counts words if you want them |
| WF-225 | **Limits can change without notice.** Vary by account, without an update | Yes (limit) | §2, §11.1 every limit is published and only goes up | Free | M1a | **Better**: A written rule; a change is shown in the app at least 30 days before |
| WF-226 | **Purchase path (Android).** Google Play checkout | Yes | JT-SUP Google Play | Pro | M3 | **Same** |
| WF-227 | **In-app plan management (Android).** Cancel, resubscribe, restore | Yes | §5.1 Pro and about: buy, restore, refunds | Pro | M3 | **Replaced by**: No plan to cancel |
| WF-228 | **Billing portal and invoices.** Web portal | No° (web only) | D11 Google Play only | Pro | M3 | **Replaced by**: Bought and refunded through Google Play only |
| WF-229 | **Trials.** Conflicting reports, up to 14 days | Assume present° (docs say no) | §2, §15 unlimited dictation, free; a Pro tool opens on a sample before you buy | Free | M1a; M3 (Pro tools) | **Replaced by**: No timed trial. What their Pro sells on Android, words without a cap, is free here with no end date |
| WF-230 | **Refer a friend.** A free month for referrals | Assume present (sources conflict) | None | — | — | **Not kept**: Nothing is metered, so nothing to reward (D7) |
| WF-231 | **Discounts.** Students, educators and others | Partial (support only) | D12 "I rely on voice input"; D2 regional prices | Free | M3 | **Replaced by**: A switch with no proof asked; no student or educator price |
| WF-232 | **App Store prices (iOS).** Weekly, monthly, yearly on Apple's store | n/a (Play checkout price not seen) | None | — | — | **Not kept**: Android only |
| WF-233 | **What is paywalled.** Words, rewriting, bulk import, commands | Yes (limit; on Android only the word cap is sold) | §15 dictation, clean-up, editing and import are Free | Free; Pro | M1a; M3 (Pro) | **Better**: None of those four is Pro here. Rewriting and commands still need your own key or a phone that can run a model |
| WF-234 | **Session caps apply to every plan.** 5 or 20 minutes on every plan | Yes (limit) | JT-CAP-04 no fixed length | Free | M1a | **Better**: No cap |

### 6.21 Platform support & requirements

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-235 | **Platforms and launch dates.** Mac, Windows, Linux, iPhone, Android | Yes | Android only (brief header) | — | — | **Not kept**: Desktop and iPhone versions; the Android app ships from M1a |
| WF-236 | **Android form factor.** Overlay bubble plus accessibility service | Yes | JT-SRF-01 accessibility overlay; JT-SRF-02 keyboard | Free | M1a; M1b (Bead) | **Better**: No "display over other apps"; a keyboard as well |
| WF-237 | **Android requirements.** Android 13, accelerometer, internet | Yes (limit) | D6 app from Android 10, Bead from 13 | Free | M1a | **Better**: Serves Android 10–12 too, by the keyboard only. A microphone is the only hardware required (§13), and internet is optional |
| WF-238 | **Tablets and foldables.** "Not officially optimized" | Partial (unsupported) | §16 tablets and foldables; JT-BEAD-04 | Free | M3 | **Same**: Designed for, but not before M3 and after a large-screen spike. Until then no better than there, and the first screen says what is untested |
| WF-239 | **Chromebook, Android Go, VMs, remote desktop.** Not supported | No | ChromeOS planned, pending tests, and claimed only once it passes them (§13). Nothing said about Android Go, virtual machines or remote desktop | — | Not set | **Same**: Neither supports them today |
| WF-240 | **Desktop and iOS requirements.** macOS 12, Windows x64, iOS 18.3 | n/a (WF-237) | None | — | — | **Not kept**: Android only |
| WF-241 | **iOS form factor.** Typing keyboard with full access | n/a (WF-236) | JT-SRF-02 voice keyboard; typing keyboard is D17 | Free | M1a | **Replaced by**: Your own keyboard stays for typing |
| WF-242 | **Desktop shell.** Menu bar, tray, launch at login | n/a° (WF-257) | None | — | — | **Not kept**: Android only |
| WF-243 | **Start on boot (Android).** Starts after a reboot | Yes° | JT-REL-10 the Bead returns after a reboot | Free | M1b | **Same**: Also after an app update |

### 6.22 Onboarding & permissions

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-244 | **Android onboarding sequence.** Sign in, then permissions, then style | Yes | JT-ONB-01 dictate inside the app first; JT-ONB-03 grants in stages | Free | M1a; M1b (Bead) | **Better**: First dictation needs one permission and no account; every step has Back and "Not now", and no browser opens |
| WF-245 | **Practice tutorial.** Tap and hold exercises | Yes | JT-ONB-04 practice box | Free | M1a; M1b (Bead) | **Better**: Also teaches Cancel, Keep listening and Undo |
| WF-246 | **Microphone permission.** Asked at the first tap | Yes | JT-ONB-01; Needs you if it is removed | Free | M1a | **Same** |
| WF-247 | **Display over other apps.** Required, cannot be skipped | Yes (mandatory) | Never asked for (§5) | Free | M1b | **Better**: No permission and no standing notice |
| WF-248 | **Accessibility Service.** Required, no way round | Yes (mandatory, no accessibility-free mode) | JT-ONB-03; JT-SRF-02 needs none | Free | M1a | **Better**: Optional: the keyboard works without it |
| WF-249 | **Accessibility shortcut toggle.** Must stay off during set-up | Yes (limit) | JT-ONB-05 the guide points at the main switch | Free | M1b | **Better**: Explained, and later useful for Bank mode (D20) |
| WF-250 | **Battery-optimisation exemption.** Asked during set-up, can be skipped | Yes (optional) | JT-ONB-06, JT-REL-08 a battery step, after the first success | Free | M1b | **Same**: Also skippable |
| WF-251 | **OEM keep-alive steps.** Guides for ten makers | Yes | JT-REL-08 a card for this phone's maker | Free | M1b | **Same**: Only your phone's steps, with a done state, checked again after updates. Cards for six makers; any other gets Android's own battery step. They cover at least ten |
| WF-252 | **Notification permission.** Can be skipped | Yes (optional) | JT-ONB-06 asked with the reason | Free | M1b | **Same**: Asked after the first dictation into another app |
| WF-253 | **Privacy choice at setup.** Sharing pre-selected | Yes | JT-PRIV-07 no data sharing, so no question | Free | M1a | **Better**: Nothing to decline |
| WF-254 | **Service recovery after kill / revoke.** Bubble recovers or a notice asks | Yes | JT-REL-02, -04, -07; JT-REL-05 words come back | Free | M1b | **Same**: Names the cause where Android recorded it, and unfinished words come back. Whether anything can tell you after a force stop is a spike |
| WF-255 | **Permissions on other platforms.** Mac, Windows and iOS permissions | n/a° (WF-246 to WF-252) | None | — | — | **Not kept**: Android only |
| WF-256 | **Android manifest permissions (as shown by mirrors).** Overlay, advertising id, billing and more | Yes° | §5, JT-PRIV-10; JT-PRIV-02 offline edition | Free | M1b; M3 (offline edition) | **Better**: No overlay permission; one edition with no internet permission |

### 6.23 App shell, notifications & support

| WF ID | Feature | Android there today | Just Talk | Tier | Milestone | Status |
|---|---|---|---|---|---|---|
| WF-257 | **Android app structure.** Four tabs and a drawer | Yes | §5.1 five destinations and Settings | Free | M1a; M2 (all five) | **Replaced by**: Our own structure (§14) |
| WF-258 | **Home status cards.** Ten kinds of card | Yes | JT-REL-01 one status line and Health | Free | M1b | **Better**: One place, with guided steps and a self-test |
| WF-259 | **Desktop Hub and settings map.** Desktop sidebar and settings | n/a (WF-257) | §5.1; JT-STU-11 settings search and reset | Free | M1a; M2 (all five) | **Replaced by**: Our own structure (§14) |
| WF-260 | **Theme / dark mode.** Desktop: dark, light, system | No | §5.1 Settings › Theme: the phone's, Light or Dark | Free | M1a | **Same** |
| WF-261 | **Android notifications and channels.** A standing notice and three channels | Yes | JT-REL-03 no permanent notification; §10.4 | Free | M1b | **Better**: Nothing stands there between dictations; the recording notice is silent |
| WF-262 | **"Enjoying Flow?" review prompt.** Notification and dialog after 500 words | Yes | §10.4 one in-app ask, ever | — | — | **Not kept**: No pop-up or notification asks (D7) |
| WF-263 | **Forced update gate.** Dictation blocked until you update | Yes° (limit) | §2 never forced before you can dictate on the phone | — | — | **Not kept**: You can always dictate on the phone (D7) |
| WF-264 | **Support and feedback forms.** Form with one image | Yes | JT-SUP Report a problem; public tracker | Free | M1a; M1b (tracker) | **Better**: You see what is sent; the reply target is published. Adding a picture is not mentioned |
| WF-265 | **Service-status notices.** Banners for incidents (desktop) | Unknown° | JT-SUP errors name the party at fault | Free | M1b; M2 (your keys) | **Replaced by**: The default depends on no server |
| WF-266 | **Release notes.** One Android article | Partial (one article, 2.3.0) | JT-SUP changelog and known issues; JT-ENG-05 | Free | M1b | **Better**: Every release, and every change to a model, prompt or clean-up recipe |
| WF-267 | **App accessibility.** TalkBack tested; some gaps | Yes | JT-ACC built for TalkBack, Switch Access and Voice Access | Free | M1b | **Same**: 3:1 edge at every opacity, and a start without touch, are promised; the overlay part is still a spike (WF-053) |
| WF-268 | **Impersonator-app guidance.** Tells users how to spot fakes | Yes | JT-SUP official page: the genuine links, package id and signing fingerprint, repeated in the app and the listing | Free | M1b | **Better**: Adds the signing fingerprint, and puts it in the app and the listing too. Waits for D0, which fixes the id |
