# Research index and method

This folder holds the evidence behind the [design brief](../00-design-brief.md) for Just Talk (working name), an Android-only voice-dictation app. It covers Wispr Flow and what its users say, the other products, what Android allows, and the speech and design building blocks available. Researched 23–24 December 2026.

**Nothing here was tested on a phone. Only pages hosted on GitHub were read directly; everything else was seen as search-engine extracts.**

**Start with the three `00-` files.** They merge the other fifteen. When files disagree: addenda 11–15 win, then a report's "Corrections applied" lines, then its verification log, then its body.

## Files

| File | What it is | Most useful finding |
|---|---|---|
| [00 Feature inventory](00-wispr-flow-feature-inventory.md) | Everything Wispr Flow is documented to do, 268 rows | 119 are on Android, 27 partly, 93 not |
| [00 Complaint ledger](00-complaint-ledger.md) | 22 ranked problems, each with testable requirements | Words lost or not landing come first |
| [00 Opportunity map](00-opportunity-map.md) | Rivals, 36 ranked openings, platform facts, risks | The app to beat on features is Dictate Keyboard, which is open source |
| [01 Wispr Flow on Android](01-wispr-flow-android.md) | Features, settings, limits | A floating button, not a keyboard; five-minute sessions; needs internet |
| [02 Wispr Flow elsewhere](02-wispr-flow-desktop-ios.md) | Mac, Windows, iOS, prices, history | No offline dictation on any plan |
| [03 Complaints, all platforms](03-complaints-general.md) | 21 ranked themes, and what people love | 464 mobile reviews praise the clean-up; about 26 want their exact words |
| [04 Complaints, Android](04-complaints-android.md) | 21 ranked issues | A force stop removes the accessibility permission, and no app can restore its own |
| [05 How Wispr Flow works](05-wispr-internals.md) | Its public statements only | All transcription happens in the cloud |
| [06 Open source](06-open-source-landscape.md) | Projects, models, licences | Which parts can be reused, and which licences forbid it |
| [07 Competitors](07-commercial-competitors.md) | Products, prices, feature matrix | Clean-up alone no longer sets an Android app apart |
| [08 Android platform](08-android-platform.md) | What Android and Google Play permit | From Android 13 a floating button can type into other apps without the "display over other apps" permission |
| [09 Speech and AI](09-speech-ai-stack.md) | Engines, models, costs | A 640 MiB model covers 25 European languages offline; the cost is memory |
| [10 Design and UX](10-design-ux.md) | Visual and interaction patterns | None of the products reviewed uses shape as its sound meter |
| [11 Banking apps](11-addendum-banking-apps-reject-accessibility-services.md) | Why some refuse to run | They look for an enabled accessibility service; hiding the button changes nothing |
| [12 Android reviews](12-addendum-android-review-dataset-second-pass.md) | 4,119 public reviews, complaints re-ranked | 406 reviewers complained about steps that come before a first dictation |
| [13 Android parity](13-addendum-wispr-android-parity-reconcile.md) | One settled table for December 2026 | No language auto-detect and no switch for clean-up |
| [14 Insertion](14-addendum-insertion-verification-and-app-compat.md) | Whether inserted text lands, and what proves it | The insert call reports nothing back; the best witness is the app's own text-changed event |
| [15 Offline clean-up](15-addendum-offline-cleanup-quality-default-tier.md) | Rules against small models | In one English desktop test, rules fixed 95.5% of fillers and lost no words, but fixed no self-corrections |

## How it was done

| Step | What happened |
|---|---|
| 1. Ten parallel tracks | Reports 01–10, each with its own sources and evidence tags |
| 2. Verification | A second pass tried to refute each report's most important, least supported and most precise claims |
| 3. Completeness critique | Asked what was missing or contradictory |
| 4. Five addenda | Reports 11–15 filled those gaps; their corrections went back into 01–10 |
| 5. Synthesis | The `00-` files |
| 6. Fairness pass | Removed teardown detail, reproduced prompts, individuals' names and unverified claims about companies. 05, 06 and 07 list their edits |

## How far to trust each kind of claim

| Claim about | How it was seen | Trust |
|---|---|---|
| Stock Android behaviour | Source code read, mostly Android 13–16, plus one Android 17 file | High for stock; phone makers' versions may differ |
| Open-source apps and licences | Code, licence files and issues read | High for the code; authors' measurements were not checked |
| What users say | 7,007 store reviews read as data, ending 11 October 2026 | High for wording; hand counts about ±10%. Reviewers are self-selected. Reddit and YouTube were out of reach |
| What Wispr Flow does | Its help pages as extracts; an unofficial guide frozen in June 2026, read directly | Medium. Pages contradict each other, and quotations may be inexact |
| Other commercial products, prices | Vendor and press extracts | Medium to low. Re-check before use |
| Google Play rules | Extracts | Medium that a rule exists; low for wording |
| Speed, accuracy, memory | Other people's tests on other hardware | Direction only; figures from different tests cannot be compared |
| How other products look | Text descriptions; no screenshot was viewed | Low |

Reports 08 and 10 say Android's developer site was also opened in the first pass; report 10's log says not. Treat it as extracts.

### Confidence legend

| Label | Meaning |
|---|---|
| **High** | Source read directly, or independently corroborated |
| **Medium** | Official page seen only as an extract, or two secondary sources agree |
| **Low** | One weak or old source, or our own reasoning (`[inference]`) |

No label means "seen working on a phone". The tag `[primary]` varies: in 01–05 and 07 it says who published a claim, not that the page was opened; in 06, 08, 09 and 11–15 it means read directly; 10 adds "excerpt" where the page was not opened.

## Verification scoreboard

Counted from the log at the end of each report, after later corrections.

| Report | Claims | Confirmed | Partly | Unverified | Contradicted | Other | Corrections from addenda |
|---|---|---|---|---|---|---|---|
| 01 | 51 | 31 | 15 | 4 | 1 | – | 15 |
| 02 | 40 | 22 | 15 | 2 | 1 | – | 3 |
| 03 | 48 | 19 | 17 | 8 | 4 | – | 10 |
| 04 | 50 | 26 | 15 | 6 | 3 | – | 32 |
| 05 | 36 | 18 | 10 | 2 | 1 | 5 withdrawn | 9 |
| 06 | 43 | 28 | 10 | 2 | 3 | – | 3 |
| 07 | 45 | 27 | 10 | 1 | 7 | – | 7 |
| 08 | 31 | 20 | 10 | 0 | 1 | – | 10 |
| 09 | 44 | 24 | 14 | 4 | 1 | 1 not checked | 4 |
| 10 | 69 | 35 | 26 | 4 | 4 | – | 3 |
| **All** | **457** | **250 (55%)** | **142 (31%)** | **33 (7%)** | **26 (6%)** | **6** | **96** |

- "Confirmed" for a page outside GitHub means a second extract or source agreed, not that the page was opened.
- "Partly" includes "verified with corrections" and split verdicts. Contradicted claims were corrected in the text.
- The pass picked important and doubtful claims, so these are not error rates for whole reports.
- Addenda 11–15 have no verification log. Each ends with what it could not settle.

## The ten most important things still unverified

S-numbers are the planned tests in the [roadmap](../product/roadmap.md).

| # | Open question | How to settle it | Evidence so far |
|---|---|---|---|
| 1 | How often does text land, and how often can that be proven? | Phone: 50 most-used apps, plus Google Docs, terminals, notification replies and repeat messages in one chat, checked by screenshot (S2) | 14 §4, §6 |
| 2 | Will Google Play accept the design? | Read Play Console Help answers 10964491, 16558241 and 18100766 (the 29 October 2026 change) in full, then submit a skeleton to closed testing (S1) | 08 §6, §13 |
| 3 | Does the microphone start from the floating button with none of our screens open? | Phone: Android 13–17 on Pixel, Samsung, Xiaomi and Oppo; time the first audio (S3) | 08 §4 |
| 4 | What switches the accessibility permission off in daily use? | Phone: two seven-day runs per maker, with and without battery settings changed (S4). Read EnviousWispr-Android issue 622 for field data | 14 §3.4, 08 §7 |
| 5 | Which banks refuse, does switching off cure it, and does Android's shortcut switch it back on? | Phone: service on, off, and off after a restart; keyboard enabled or selected; per market (S10, S4) | 11 §3, §5 |
| 6 | How fast, accurate and hungry is on-device speech on ordinary phones? | Phone: one clip set on three phones, against rivals (S5) | 09 §2.2, §8 |
| 7 | Is rules-only clean-up good enough, and beyond English? | Score the same clips for edits needed and words lost (S6), then repeat per language | 15 §3, §9 |
| 8 | Can the app tell which words it probably got wrong? | Score marked words: how many are real errors, and how many real errors are marked | An idea only: 09 §5.9, opportunity map P-8 |
| 9 | What does the current Wispr Flow (2.9.1) do? | Phone: the 31 checks in inventory §26, on a Pixel and a Samsung | 13 §9 |
| 10 | Are the model licences and prices as reported? | Read each publisher's model card at the shipped version (S13), and each provider's price page | 09 §3, §8; [licence register](../architecture/licence-register.md) |

Close behind: screen-reader and switch use (S8), idle battery and typing cost, and reaching the voice keyboard from other keyboards (S9).

## Independence

Just Talk is not affiliated with or endorsed by Wispr or any other company named here; product names belong to their owners. The research used public information, and open-source projects under their licences. No proprietary code, credentials, prompts or assets were used, and no Wispr software was decompiled, run or intercepted. Third-party teardowns of Wispr's desktop app were read as background in the first pass; their detail was removed, and they are not a reference for the design ([brief §14](../00-design-brief.md#14-independent-design-rules)).

Complaints are users' reports, not findings of fault; Wispr Flow is well rated overall. Two sources carry much weight: a public [review dataset](https://github.com/abhinavgupta0809/wispr-reviews) and the unofficial [Wispr Flow Field Guide](https://github.com/vkorost/wispr-flow-field-guide).
