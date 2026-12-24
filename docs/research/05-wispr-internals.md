# 05 — How Wispr Flow works, from public statements

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

**Subject:** how Wispr Flow handles a dictation, from public statements only.
**Compiled:** 2026-12-23. **Scope:** desktop (Mac/Windows), iOS and Android, with the Android "Flow Bubble" as the focus.
**Purpose:** show what users of this kind of product already expect, and where Just Talk (an independent, Android-only, local-first design with its own code and look) can serve them better.

This project did not decompile, run or intercept Wispr software. What follows comes from Wispr's and its vendors' own publications, store metadata, press and reviews.

**Third-party teardowns.** Write-ups that take apart Wispr's desktop client exist. They were read as background in the first research pass. Their detail and links are left out of this report, and they are not a reference for Just Talk's design ([brief §14](../00-design-brief.md)).

---

## 0. Method, evidence labels and access limits

| Label | Meaning |
|---|---|
| **[primary]** | Wispr's own blog, help center, Trust Center, store listing, job posts, status page; or a vendor's first-party case study (Baseten). |
| **[secondary]** | Press, reviews, forum posts, public datasets, and community digests of Wispr's help center. |
| **[inference]** | Reasoning from the evidence. Not a documented fact. |

**Access limit that affects confidence.** Only pages on `github.com` and `raw.githubusercontent.com` could be opened directly. Every `wisprflow.ai`, `docs.wisprflow.ai`, `trust.wispr.ai`, `baseten.co`, press and store page was read through search-engine extracts, not by opening the page. Nothing was tested on a device. So:

- GitHub-hosted sources (the community field guide, the open-source projects, the review dataset) were read directly.
- Quotes attributed to Wispr pages are **as relayed by the search extract**. Re-open the page before using any of them in marketing or legal text.
- No APK was downloaded. Android manifest facts come from public app-listing sites (APKMirror, APKPure, Softonic, apk.dog, Uptodown) and from Wispr's Play listing and docs.

**Boundary.** Just Talk does not call Wispr's backend and does not use its credentials, code, prompts or assets (§12.7).

---

## 1. Executive summary

1. **Wispr Flow is a thin client in front of a cloud pipeline.** No ASR or LLM runs on the device on any platform. Wispr says "Transcription always happens in the cloud" and "We don't offer on-prem, private tenant, or offline deployment today" [primary] ([privacy](https://wisprflow.ai/privacy), [security](https://wisprflow.ai/security), [data controls](https://wisprflow.ai/data-controls), [enterprise privacy](https://wisprflow.ai/enterprise-privacy)).
2. **The pipeline is two stages: ASR, then an LLM formatter.** The published budget is 700 ms p99 from end of speech to formatted text: under 200 ms ASR, under 200 ms LLM, 200 ms network [primary] ([Technical challenges, Sept 2025](https://wisprflow.ai/post/technical-challenges); [Baseten case study](https://www.baseten.co/resources/customers/wispr-flow/)).
3. **The ASR stage changed in 2026.** Until autumn 2026 Flow "ran several speech recognizers on each dictation and used the best result"; it then moved to its own model, Canto 1 (previewed 2026-08-17 alongside the Series B announcement, rolled out in mid-September, research post dated 2026-09-17), and Canto-2 (research post dated 2026-11-23) [primary] ([Canto 1 results, 2026-11-09](https://wisprflow.ai/canto-1-results); [Canto-2](https://wisprflow.ai/canto-2)).
4. **The formatter was a fine-tuned Meta Llama on Baseten (AWS, TensorRT-LLM)**, required to emit 100+ tokens in under 250 ms [primary] ([Baseten](https://www.baseten.co/resources/customers/wispr-flow/)). Whether that is still the formatter in December 2026 is not public.
5. **Wispr does not document how its apps talk to its servers.** That detail is not needed for Just Talk and is not covered here.
6. **Context is read on the device and sent with the request.** Wispr says "relevant context (nearby text, proper nouns, app metadata, dictionary entries, and … variable and file names) is sent to Wispr's servers" [primary] ([Context Awareness doc](https://docs.wisprflow.ai/articles/4678293671-feature-context-awareness)).
7. **Desktop text insertion goes through the clipboard**: the app pastes, then puts the previous clipboard content back. In a slow app the dictation can stay on the clipboard for up to about 7 seconds [primary] ([Wispr docs](https://docs.wisprflow.ai/articles/4048537120)).
8. **Android is a different client design**: a Kotlin app with a floating overlay bubble (`SYSTEM_ALERT_WINDOW`) and an AccessibilityService that detects text fields and keyboard visibility and inserts text directly into the focused field, with clipboard fallback [primary] ([Play listing](https://play.google.com/store/apps/details?id=com.wispr.flowapp); [Android text insertion doc](https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack)). The exact accessibility action used is not documented.
9. **Android is the most constrained Wispr client**: 5-minute session cap, no recording at all when offline, no cleanup-level control, replacement rules cannot be created, bubble appears only with the soft keyboard by default (an optional switch lifts this; *(corrected 2026-12-24, addendum 13)*), and the bubble dies under OEM battery management [primary] (§3.2, §8, §11).
10. **Privacy and compliance.** Wispr's help center has described Privacy Mode as off by default, so dictation data may be used to improve the product unless the user changes it. Wispr says it "proactively invalidated" its earlier SOC 2 Type II and ISO 27001 certificates in March 2026 over concerns at its original auditor, and that a new SOC 2 Type II report has since been issued. Processing is in the United States. There is no end-to-end encryption and no offline mode [primary, self-reported] (§10).

---

## 2. Evidence base

| # | Source | Type | Date | What it gives | Reliability |
|---|---|---|---|---|---|
| A | [Technical challenges behind Flow](https://wisprflow.ai/post/technical-challenges) | primary | Sept 2025 | Latency budget, context-conditioned ASR ambition, code-switching and whisper limits | High, but targets not measurements |
| B | [Baseten customer story](https://www.baseten.co/resources/customers/wispr-flow/) (reposted on [Wispr blog](https://wisprflow.ai/post/wispr-flow-creates-effortless-voice-dictation-with-llama-on-baseten), 2025-09-05) | primary (vendor) | Sept 2025 | Fine-tuned Llama, TensorRT-LLM, Chains, AWS, 700 ms p99, 100+ tokens < 250 ms | High for 2025 state |
| C | [Canto](https://wisprflow.ai/canto) (page dated 2026-09-17; model first previewed 2026-08-17), [Canto 1 results](https://wisprflow.ai/canto-1-results) (2026-11-09), [Canto-2](https://wisprflow.ai/canto-2) (2026-11-23) | primary | Aug–Nov 2026 | In-house ASR, training method, dictionary attention, edit-rate and latency deltas | High for claims made; self-reported |
| D | [Wispr help center](https://docs.wisprflow.ai) Android, privacy and troubleshooting articles | primary | updated through Dec 2026 | Android behaviour, limits, clipboard timings, permissions | High; some articles contradict each other |
| E | [Trust Center](https://trust.wispr.ai/) | primary | Dec 2026 | Subprocessors | High but incomplete (DPA Annex 2 is fuller) |
| F–I | Third-party write-ups about the inside of the desktop apps | secondary | 2026 | **Not used.** Neither linked nor repeated here (see the note at the top) | Single authors; not checked |
| J | [Community field guide](https://github.com/vkorost/wispr-flow-field-guide) | secondary | June 2026 | Unofficial, AI-assisted digest of 100+ help-center articles (through Q2 2026) | Medium; useful index to primary docs, some items stale (its Android work-profile, Chromebook and hands-free statements are superseded by Wispr's current docs) |
| K | Public app-listing sites: APKMirror, Uptodown, APKPure, Softonic, apk.dog | secondary | 2026 | Package name, SDK levels, permission labels | Medium; partial lists, versions differ |
| L | Open-source projects that also use a floating dictation control: [TalkToMe PR #3](https://github.com/bsaiprasad13-main/TalkToMe/pull/3), [android_transcribe_app #126](https://github.com/notune/android_transcribe_app/issues/126), [HeliBoard #2845](https://github.com/HeliBorg/HeliBoard/issues/2845) | secondary | Oct 2026 | How such a control behaves on Android, and what breaks | Medium; about those projects, not Wispr's code |

Not found: any public SDK inventory for the Android app. The Android behaviour in §7.3 and §8 is therefore docs plus inference.

---

## 3. Q1 — End-to-end pipeline, key press to inserted text

### 3.1 Desktop pipeline, as Wispr describes it

| Step | What happens | Evidence |
|---|---|---|
| Trigger | A global shortcut. Defaults: Fn (Mac), Ctrl+Win (Windows); hands-free Fn+Space / Ctrl+Win+Space. | [primary] via [J ch. 2](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/02-the-dictation-model.md) |
| Capture | The microphone records while a waveform shows. | [primary] (design post below) |
| Context | Nearby text, names, app details and dictionary entries are gathered (§5.1). | [primary] (Context Awareness doc) |
| Send | Audio and context go to Wispr's servers. | [primary] (§1) |
| Recognise | A speech model turns the audio into text (§4). | [primary] A, C |
| Format | A language model turns that into punctuated, cleaned text (§4). | [primary] A, B |
| Insert | The text is pasted into the focused field and the clipboard is restored (§7). | [primary] (known-limitations doc) |
| Learn | A name corrected right after a dictation can be added to the dictionary (§6). | [primary] (dictionary doc) |

**The UI deliberately shows no live partial text.** Wispr's design post criticises real-time streaming transcription as "fast but shallow", with words appearing before they are settled [primary] ([Designing a natural and useful voice interface](https://wisprflow.ai/post/designing-a-natural-and-useful-voice-interface)). The user sees a waveform, then the finished text.

**One dictation at a time.** A new dictation is blocked while the previous one is processing ("Flow was processing your last transcript") [primary, via J ch. 2].

### 3.2 Android pipeline

| Step | What is documented | Label |
|---|---|---|
| Trigger | The Flow Bubble appears when a text field is focused and the on-screen keyboard opens (the default; an optional setting removes the keyboard condition, *(corrected 2026-12-24, addendum 13)*). Tap to start and tap the checkmark to finish, or press-and-hold and release. A "hands-free lock" is listed for Android in a November 2026 doc. | [primary] ([first dictation](https://docs.wisprflow.ai/articles/2296441257-starting-your-first-dictation-on-android), [hands-free](https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free)) |
| Capture | Microphone permission is requested on first tap. Background operation uses an ongoing notification that reads "Voice dictation is ready". | [primary] ([install guide](https://docs.wisprflow.ai/articles/2809924024-android-download-installation-guide); notification wording from the Android help articles, exact article not pinned) |
| Context | "Flow on Android now reads the surrounding text in your input field before transcribing" (dated 2026-03-31 here; addendum 13 §3.8 places the same sentence in about late November 2026, so the date is unresolved *(corrected 2026-12-24, addendum 13)*), and Android users can add dictionary words. | [primary] ([What's new, March 2026](https://wisprflow.ai/whats-new/march-2026)) |
| Upload | Requires internet. When offline the controls are greyed out and a blocked start shows "No internet. Try again later." Nothing is recorded. | [primary, via extracts] ([hands-free doc](https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free); [session limits doc](https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android)) |
| Transport | Not documented. | — |
| Insert | Direct insertion into the focused field through the accessibility service; clipboard fallback with a Paste action on the bubble. | [primary] (§7.3) |
| Limit | 5 minutes per session, warning at about 4 minutes, auto-submit at 5 (doc versions give the exact times as 3:59 and 4:59; the cap "cannot be changed or disabled"). | [primary] (session limits doc; [2.3.0 notes, 2026-09-01](https://docs.wisprflow.ai/articles/5321737861-what-s-new-in-wispr-flow-for-android-2-3-0)) |

### 3.3 iOS pipeline

- A custom keyboard extension is the only system-wide surface. It needs **Full Access** (for network) and microphone permission [primary] ([keyboard setup](https://docs.wisprflow.ai/articles/7453988911-set-up-the-flow-keyboard-on-iphone)).
- **Flow Sessions**: because a keyboard extension cannot open the mic by itself, starting from the keyboard bounces the user to the Flow app, which starts a mic session and returns. "During a Flow session, the mic is on, but Flow is not processing any data." Sessions end from the Live Activity, Dynamic Island or app [primary] ([iPhone FAQ](https://docs.wisprflow.ai/iphone/faq)).
- Since iOS 26.4 the automatic return may not work, and users may have to swipe back manually [primary] ([Adapting to iOS 26.4](https://docs.wisprflow.ai/articles/6269634092-adapting-to-ios-26-4)); [secondary] ([Cult of Mac](https://cultofmac.com/news/third-party-voice-typing-iphone-finally-works-way-should)).
- Session cap is 5 minutes with no warning [primary, via J ch. 2].

### 3.4 Latency numbers

| Number | Who says it | Notes |
|---|---|---|
| ≤ 700 ms end of speech → formatted text, **p99** | Wispr / Baseten [primary] ([A](https://wisprflow.ai/post/technical-challenges), [B](https://www.baseten.co/resources/customers/wispr-flow/)) | A target. Wispr says it measures latency "on a p90 or p99 basis for each user". |
| < 200 ms ASR, < 200 ms LLM, ≤ 200 ms network | Wispr [primary] (A) | Sums to 600 ms; Wispr does not itemise the remaining 100 ms. |
| 100+ tokens in < 250 ms for the Llama formatter | Baseten [primary] (B) | |
| "< 500 ms LLM inference for millions of requests" | Wispr ML Engineer job post [primary] ([Ashby](https://jobs.ashbyhq.com/wispr-flow/9cf022b6-55b1-4fcc-940a-6988bd94b6d3)) | |
| Dictations taking > 1 s fell 54% on desktop and 37% on mobile after Canto 1 | Wispr [primary] ([Canto 1 results](https://wisprflow.ai/canto-1-results)) | Implies a meaningful share of dictations exceeded 1 s before, and that mobile improved less. |
| 534 ms median, 10.5 s clip | Morph (competitor) [secondary] ([2026-11-30](https://www.morphllm.com/blog/speech-to-text)) | Vendor-run benchmark. |
| 400 ms short / 900 ms average / 700 ms long | Willow (competitor) [secondary] ([Sept 2026](https://willowvoice.com/blog/wispr-flow-worth-it-review)) | Vendor-run. |
| "one to two seconds end-to-end on a normal connection" | [revnu review](https://revnu.partners/blog/wispr-flow) [secondary] | Anecdotal. |

No independent latency measurement of the **Android** app was found.

---

## 4. Q2 — Which ASR and LLM models and providers

### 4.1 Timeline

| Period | ASR | Formatter LLM | Evidence |
|---|---|---|---|
| 2025 | Not named. Wispr described *building* "context-conditioned ASR models". | Fine-tuned Meta Llama on dedicated Baseten deployments (AWS), TensorRT-LLM engine builder, Baseten Chains for the multi-step pipeline. | [primary] A, B |
| To autumn 2026 | "Flow ran several speech recognizers on each dictation and used the best result." | Not updated publicly. | [primary] ([Canto 1 results](https://wisprflow.ai/canto-1-results)) |
| 2026-08-17 | **Canto previewed** alongside the $280M Series B announcement; press describes it as a 2-billion-parameter speech model with no availability date given at the time. | — | [secondary] ([TechCrunch](https://techcrunch.com/2026/08/17/wispr-raises-280m-at-2b-valuation-as-it-looks-beyond-dictation/), [Analytics India Magazine](https://analyticsindiamag.com/ai-news/wispr-bags-280-mn-at-2-bn-valuation-previews-canto-speech-model), [Reworked](https://www.reworked.co/ai-platforms/wispr-hits-2b-valuation-launches-canto-voice-model/)) |
| Mid-Sept 2026 → | **Canto 1**, in-house, in production ("What's new" entry dated 2026-09-15; research post dated 2026-09-17). 3.4% WER on about 10 h (9.8 h in one Wispr page) of English Flow dictations from 2,300+ speakers. A/B tested against the multi-recognizer setup, then replaced it. | — | [primary] ([Canto](https://wisprflow.ai/canto); [What's new](https://wisprflow.ai/whats-new); [X post](https://x.com/WisprFlow/status/2100640514186072347)) |
| 2026-11-23 → | **Canto-2** (research post dated 2026-11-23; press coverage 11-24/25), about 10× Canto 1. 2.7% English WER (vs 3.4% Gemini 3.1 Pro and 3.7% GPT Transcribe in Wispr's own test; Canto 1 scores about 3.2% on this benchmark); multilingual WER 9.9% → 6.3% across 14 languages; hard-term recall 41.2% → 69.2%. All figures are Wispr's own tests; no independent replication was found. | — | [primary] ([Canto-2](https://wisprflow.ai/canto-2)); [secondary] ([9to5Mac](https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/), [The New Stack](https://thenewstack.io/wispr-canto-speech-recognition/), [i-scoop](https://www.i-scoop.eu/wispr-canto-2/)) |

### 4.2 The recognizers before Canto

Wispr has not named them. Its only statement found is that Flow "ran several speech recognizers on each dictation and used the best result" [primary] ([Canto 1 results](https://wisprflow.ai/canto-1-results)). Vendor names that circulate elsewhere are not confirmed by Wispr and are not repeated here.

### 4.3 How Canto is built [primary] ([Canto](https://wisprflow.ai/canto), [Canto-2](https://wisprflow.ai/canto-2))

- Starts from a model "pretrained on millions of hours of speech and text", then post-trained with supervised fine-tuning and reinforcement learning (GRPO). The base model is not named.
- Canto-2 adds "Entity-GRPO" plus an "attention shaping" reward so the model attends to dictionary entries at the moment it writes a name, without inserting unspoken terms. Reported: 62.3% recall for the combined method vs 56.7% for Entity-GRPO alone. False-flip figures differ between sources (2.6% in one secondary report; "no statistically significant difference" in another reading of Wispr's post) [primary/secondary] ([The Deep View](https://www.thedeepview.com/articles/how-new-wispr-flow-new-model-keeps-edge-over-rivals), [i-scoop](https://www.i-scoop.eu/wispr-canto-2/)).
- Wispr's own caveats: Canto 1 "sometimes trusted [provided context] too readily"; recall drops as the dictionary grows (tested at 2,000 entries); about 31% of the hardest terms are still missed.
- Parameter counts do not appear in the Canto research posts as read here, but press coverage of the 2026-08-17 preview consistently describes Canto as a 2-billion-parameter model [secondary, multiple outlets] ([TechCrunch](https://techcrunch.com/2026/08/17/wispr-raises-280m-at-2b-valuation-as-it-looks-beyond-dictation/), [Analytics India Magazine](https://analyticsindiamag.com/ai-news/wispr-bags-280-mn-at-2-bn-valuation-previews-canto-speech-model); also [Fora Soft](https://www.forasoft.com/learn/ai-for-video-engineering/articles-ai/whisper-flow-app-engineering-walkthrough)). Canto-2 is described as about ten times larger; no absolute figure for it was found.
- Wispr's posts, as read here, do not describe the training data in detail.

### 4.4 Infrastructure and providers

- **Baseten on AWS** for inference [primary] (B). Default region US East (AWS us-east-1) [primary] ([subprocessors doc](https://docs.wisprflow.ai/articles/5375461355-subprocessors-third-party-security)).
- **Trust Center subprocessors (Dec 2026):** the visible part of the list names Amazon Web Services, Baseten, Vercel, OpenAI and Supabase, followed by a "View more" link, so the public list is longer than what was read here; an update notice says **Meta (Muse)** and **Crustdata** were added in late December 2026 [primary, via extract] ([Trust Center](https://trust.wispr.ai/)).
- Third-party reviews additionally name Anthropic, Cerebras and Fireworks, and say the complete list is Annex 2 of the DPA with about 34 entities [secondary, conflicting] ([getroutines](https://getroutines.ai/transparency/wispr-flow), [kintal](https://kintal.co/thinking/what-wispr-flow-actually-does)).
- **Developer API**: Wispr has documented a "Voice Interface API", but its quickstart page says "We currently aren't offering the API service" [primary, via extract of a page that may be stale] ([API docs](https://api-docs.wisprflow.ai/quickstart)). Newer third-party pages describe approval-based access, so the current policy is unclear. Just Talk does not use it.

---

## 5. Q3 — What context is captured on each platform, and how it is used

### 5.1 Desktop (Mac, Windows)

**What Wispr says it uses** [primary] ([Context Awareness doc](https://docs.wisprflow.ai/articles/4678293671-feature-context-awareness); [data controls](https://wisprflow.ai/data-controls)):

| Kind of context | What it is for |
|---|---|
| App name and website domain | Choosing formatting. May be used even with Context Awareness off |
| Text near the cursor | Continuation, spacing and spelling |
| Proper nouns and dictionary entries | Spelling names |
| Variable and file names in code editors | Spelling code terms; file names from Cursor, Windsurf and VS Code are remembered across sessions (via J ch. 9) |
| Conversation text in Slack and Apple Messages | Dedicated handling; Notion placeholder text is detected and ignored (via [J ch. 9](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/09-context-awareness.md), citing the same doc) |

- Wispr describes the feature as using "limited, relevant text from the app you're dictating in to spell names correctly and better understand you". It is on by default on Mac and Windows. Toggle: Settings > Data and Privacy.
- Password fields are excluded; custom password inputs may be missed.
- Banking and financial apps and Wispr Flow itself are skipped.

**Screenshots.** Wispr's docs describe screen capture for reading names as a separate option, off by default, that also requires Context Awareness. They say screenshots are "stripped on upload … never persisted server-side" [primary, via extracts and J ch. 21]. For what reviewers have reported, see §10.3.

**Stored locally.** Desktop history is kept on the computer by default; the user can choose deletion every 24 hours or no storage (§10.1).

### 5.2 Android

- The accessibility service is "limited to reading window content: on-screen text, text-field layout, app/website names and URLs, limited text-box contents, and input-field types". It "does not ask to control gestures on your behalf or to filter your key presses" [primary] ([Android system requirements](https://docs.wisprflow.ai/articles/6344532666-android-system-requirements); [accessibility permission](https://docs.wisprflow.ai/articles/7669452251-accessibility-permission-on-android)).
- Play listing disclosure: Android has no standard API to detect text-field focus or insert text into other apps, so the service is used to detect text fields, insert dictated text and detect keyboard visibility; it is not used "to collect, store, or share any personal data from other apps when dictation is not active" [primary, via aggregator copies] ([Play listing](https://play.google.com/store/apps/details?id=com.wispr.flowapp), [AppGoblin](https://appgoblin.info/apps/com.wispr.flowapp), [Similarweb](https://www.similarweb.com/app/google/com.wispr.flowapp/)).
- Reads the surrounding text of the input field before transcribing (start date unresolved, see §3.2; *(corrected 2026-12-24, addendum 13)*) [primary].
- Excluded: password, numeric and phone-number fields (except system notification replies and supported browser address bars); selected banking/payment apps, where the bubble is hidden and text reading is excluded [primary] (same docs; [banking detection](https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow)).
- 2.3.0 notes: "Flow does not read content from URL/address bars or banking apps" [primary].
- Not confirmed anywhere: whether visible names elsewhere on screen (outside the focused field) are uploaded on Android, and whether Android has a Context Awareness off-switch.

### 5.3 iOS

- "On iPhone it reads only the focused text field" [secondary] ([spokenly review](https://spokenly.app/blog/wispr-flow-review)). Password, secure, one-time-code and credit-card fields are excluded from typing-data collection [primary, via extract].
- After iOS 26.4, "styles no longer auto-adjust by app on iOS" (the default style applies everywhere unless overridden); Wispr shipped mitigations such as a per-category default in the app [primary, as summarised in [J ch. 5](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/05-iphone.md)].

### 5.4 How context is used

1. **Vocabulary biasing in ASR.** Dictionary terms and the supplied context reach the speech model; Canto is trained to use them only when they are spoken [primary] (C).
2. **Continuation and spacing.** The text before and after the cursor decides capitalisation, leading and trailing spaces, and whether a trailing period is dropped [primary] ([Styles doc](https://docs.wisprflow.ai/articles/2368263928-how-to-setup-flow-styles)).
3. **Style selection by app category.** The user's style for the kind of app in use is applied.
   - Documented categories: newer versions of the [Styles doc](https://docs.wisprflow.ai/articles/2368263928-how-to-setup-flow-styles) list six (AI, Email, Work messaging, Personal messaging, Document, Other) [primary, via extract]. The Q2 2026 docs listed four, with a tie-break priority of Personal messaging, then Email, then Work messaging, then Other [primary, via [J ch. 12](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/12-styles-and-bulk-setup.md)].
   - Styles: Formal, Casual, Very Casual (Personal only), Excited (Work/Email/Other).
   - Defaults: Android and iOS default Personal to Casual and the rest to Formal; desktop defaults everything to Formal [primary].
   - Casual drops the final period for dictations up to 10 sentences [primary, via extract].
   - Styles only apply when the language is English (American or British) [primary, via J ch. 12].
4. **Editing strength.** Auto Cleanup offers None/Light/Medium/High on desktop. It is one global setting, stored per device, with no per-app override. Auto Cleanup levels were Mac/Windows only as of Q2 2026; on Android the older Smart Formatting behaviour is always on and cannot be turned off, and iOS has only an on/off toggle [primary, as summarised in [J ch. 7](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/07-cleanup-engine.md)].

---

## 6. Q4 — Personalization, dictionary and auto-learning

| Mechanism | How it works | Evidence |
|---|---|---|
| Personal dictionary | A list of words sent with each dictation and used to bias recognition. 60-character limit per entry. Syncs across devices: desktop at app start, iOS on load, Android at sign-in and when the Dictionary screen opens. | [primary] ([dictionary doc](https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary); J ch. 10) |
| Per-dictation payload cap | On Mac and Windows, "each dictation carries up to 200 entries from each list — your personal corrections, your team's corrections, your personal snippets, and your team's snippets"; when a list is longer, the 200 most recently edited entries are sent. On Android, only the 200 most recently modified words are used as vocabulary. | [primary, via extract] (same doc; [snippets doc](https://docs.wisprflow.ai/articles/5784437944-create-and-use-snippets)) |
| Names from the app in use | Used alongside the dictionary when Context Awareness is on. | [primary] (Context Awareness doc) |
| Starred words | Higher priority when lists are large. Desktop only; star state is local to each device. | [primary, via J] |
| Replacement rules | Fixed misspelling → correction pairs, one rule per word, applied after transcription. Cannot be created on Android. | [primary, via J ch. 10] |
| Snippets | Spoken trigger → expansion text. | [primary] |
| Auto-add to dictionary | After inserting text, the client watches the same field. If the user corrects the spelling of a word, a proper noun or uncommon name is auto-added; common words are excluded. Desktop marks these entries with a sparkle icon; an older help page describes an "Auto-learned" tab and the trigger as correcting a single word and then pressing Enter. Desktop setting name: "Auto-add to Dictionary". | [primary] ([dictionary doc](https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary)) |
| Company statement on edit watching | "It learns from edits when you edit a dictation immediately after speaking, but otherwise is not monitoring your keystrokes." | [primary, relayed in reviews] |
| Styles | Per-category style choice (§5.4). | [primary] |
| Model-level personalization | 2025: Llama "fine-tuned on user context and preferences" (Baseten). 2026: "As Flow learns the names and vocabulary someone uses, Canto 1 can put that knowledge to work more effectively for that user". | [primary] (B, C) |
| Global training on user data | "Improve the model for everyone" controls whether audio, transcripts and edits train Wispr's models (§10.2). | [primary] |

[inference] Publicly described personalization is **conditioning at request time**, not per-user model weights: the user's dictionary, snippets, style and context accompany each dictation, and one shared model uses them. Nothing public describes per-user fine-tunes. "Gets better with use" would then mean that the user's dictionary grows (manually or through auto-add) and the shared model gets better at using it.

A constraint Wispr stated in 2025: "most personalization data must live on a user's device", so context has to be represented in a form the ASR model or LLM can consume per request [primary] (A).

---

## 7. Q5 — Text insertion and clipboard handling per platform

### 7.1 Windows

Wispr's docs describe the user-visible behaviour [primary, via extracts] ([known limitations](https://docs.wisprflow.ai/articles/4048537120), [terminal doc](https://docs.wisprflow.ai/articles/6478598909-using-flow-with-linux-wsl-and-terminal-applications), [remote desktop doc](https://docs.wisprflow.ai/articles/7336156466-use-flow-with-remote-desktops-citrix-rdp-vdi), [IDE doc](https://docs.wisprflow.ai/articles/6434410694-use-flow-with-cursor-vs-code-and-other-ides)):

- **Method.** The dictation is pasted. Cursor, VS Code and Windsurf are pasted into with Shift+Insert.
- **Restore.** After a paste into a terminal the previous clipboard returns "about half a second after the terminal reads the dictated text". In a slow app or remote viewer the dictation can stay on the clipboard for "up to about 7 seconds".
- **What is restored.** Text, HTML and common images, but not file drops, PDF, RTF, audio or CSV.
- **Slow targets.** Wispr has a separate article for remote desktops.

### 7.2 macOS

- Accessibility permission is "required to insert dictations"; Screen Recording is optional for dictation [primary] ([setup guide](https://docs.wisprflow.ai/articles/3152211871-setup-guide)).
- Flow "waits up to about 1 second for the app to hand over the prior clipboard, then pastes regardless"; it restores the old contents afterwards unless something new was copied; in a busy app the dictation can stay on the clipboard "for up to about 7 seconds" (this figure sits in the doc's combined Mac-and-Windows section, so it is not Mac-only) [primary, via extract] ([known limitations](https://docs.wisprflow.ai/articles/4048537120)).
- Recovery shortcut "Paste Last Transcript": Cmd+Ctrl+V (Mac), Shift+Alt+Z (Windows) [primary].

### 7.3 Android

All [primary] from [Reliable text insertion in messaging apps on Android](https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack) and [first dictation](https://docs.wisprflow.ai/articles/2296441257-starting-your-first-dictation-on-android) unless marked.

- "Flow inserts text directly into the focused field in most apps", including WhatsApp, Telegram, Messenger, Instagram, Teams, Signal, Slack, Discord, Snapchat, Google Messages and Gmail, with no manual paste.
- If insertion "fails or can't be confirmed", Flow copies the dictation to the clipboard labelled "Wispr Flow" and shows "Text copied to clipboard".
- The bubble shows a **Paste** action that retries; on a second failure: "Failed to paste text. It is still on your clipboard."
- After a successful dictation a copy button appears beside the bubble for 5 seconds.
- During recovery Flow "does not replace existing field contents, and adds text at the end when cursor placement cannot be determined". A stalled app leaves text on the clipboard "rather than risk a late duplicate". The docs also warn that some apps report a paste failure even though the text landed, so pasting again can duplicate it.
- The transcript is saved to history either way; failed and empty transcriptions are saved too.
- "A small number of apps with custom input systems may not yet be supported."
- Reviewers report cases where transcription completes but nothing is inserted [secondary] ([Blip](https://www.blipai.app/blog/wispr-flow-for-android), a blog on another product's site). For counts from store reviews see [addendum 12](12-addendum-android-review-dataset-second-pass.md).

[inference] The documented behaviour (insert at cursor, confirm by reading back, never overwrite existing content, append when the cursor is unknown, separate "Paste" retry) fits a ladder of: compute new field text from before/after-cursor text and apply `ACTION_SET_TEXT` plus `ACTION_SET_SELECTION`; verify by re-reading the node; otherwise set the clipboard and try `ACTION_PASTE`; otherwise leave it on the clipboard. Two open-source projects with a similar control describe a simpler ladder: one merged PR inserts at the cursor with `ACTION_SET_TEXT`, falls back to `ACTION_PASTE` (restoring the clipboard when readable) and then to the clipboard, and one feature proposal names `ACTION_SET_TEXT` / `ACTION_PASTE`; neither mentions `ACTION_SET_SELECTION` or read-back verification ([TalkToMe PR #3](https://github.com/bsaiprasad13-main/TalkToMe/pull/3), [android_transcribe_app #126](https://github.com/notune/android_transcribe_app/issues/126)). These describe those projects, not Wispr; Wispr has not published which actions it uses.

### 7.4 iOS

Text goes in through the keyboard extension, so no clipboard or accessibility is involved for normal dictation [inference: standard `textDocumentProxy` insertion]. Shortcut-based dictation ("Quick Dictation to Clipboard") writes to the clipboard when the Flow keyboard is not active [primary, via J ch. 5].

### 7.5 Summary

| Platform | Primary method | Clipboard touched? | Verification |
|---|---|---|---|
| Windows | Paste (Shift+Insert in some code editors) | Yes; restored, usually after about half a second, up to ~7 s in a slow app | Not documented |
| macOS | Paste | Yes; restored, up to ~7 s in a busy app | Not documented |
| Android | Accessibility insertion into focused node | Only on fallback (then not restored) | Read-back; "can't be confirmed" → fallback |
| iOS | Keyboard extension insert | No | n/a |

---

## 8. Q6 — How the Android bubble detects text fields and positions itself

### 8.1 Published app metadata

| Item | Value | Source |
|---|---|---|
| Package | `com.wispr.flowapp`; developer "Wispr AI, Inc." | [secondary] (APKMirror listing); [primary] ([fake-apps doc](https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow)) |
| Launch | 2026-02-23 | [primary] ([changelog](https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket)); [secondary] ([TechCrunch](https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation)) |
| Versions | 1.0.x at launch (APKMirror lists a 1.0.0 build) → 2.9.1 (build 190), listed with an upload date of 2026-12-16. Listing-page dates are inconsistent with each other, so treat the date as approximate. | [secondary] (Uptodown and APKMirror listings) |
| SDK levels | minSdk 33 (Android 13), targetSdk 36 (Android 16) | [secondary] (APKMirror) |
| Manifest size | v2.4.1: 21 permissions, 3 features | [secondary] (APKMirror) |
| Language/stack | Kotlin; job posts ask for "floating overlay UI/UX" and tight integration with accessibility APIs | [primary] ([Android Engineer (Kotlin)](https://jobs.av.vc/companies/wispr-ai-2/jobs/50325091-android-engineer-kotlin), [Software Engineer, Android](https://jobs.8vc.com/companies/wispr-flow-2-6fe53922-de8d-4957-b9c1-5947be3ff563/jobs/58523346-software-engineer-android)) |
| Device rules | Android 13+; **accelerometer required** (Play blocks install without one); tablets/foldables "may work but are not officially optimized"; Chromebooks and Android Go not officially supported. (The June 2026 field guide and an older Wispr roadmap entry said tablets and Chromebooks were supported; the help-center page updated 2026-12-12 is taken as current.) | [primary, via extract] ([supported devices](https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements)) |
| Billing | Google Play billing in the app since about mid-September 2026 (v2.5.2); subscriptions bought at wisprflow.ai are also honoured. The field guide's "no Google Play billing" is out of date. *(corrected 2026-12-24, addendum 13)* | [primary, via extracts] addendum 13 §3.12; superseded: [via J ch. 6] |

**Permissions seen across listings** [secondary; partial and version-dependent]:

- `RECORD_AUDIO`, `SYSTEM_ALERT_WINDOW`, `INTERNET`, `POST_NOTIFICATIONS` (APKPure, 2.8.8).
- `FOREGROUND_SERVICE` with type **specialUse** in 1.0.4 and still labelled in 2.8.8; `FOREGROUND_SERVICE_MICROPHONE` in 2.0.1 and 2.5.2 (APKMirror; apk.dog).
- `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, wake-lock (Softonic, apk.dog).
- `com.google.android.gms.permission.AD_ID` and `BIND_GET_INSTALL_REFERRER_SERVICE` (APKMirror 2.4.1), which apps commonly use for install attribution.
- The accessibility service is declared as a service (protected by `BIND_ACCESSIBILITY_SERVICE`), which store permission lists do not show.

No tracker or SDK inventory for the Android build was found.

### 8.2 Detection

- The accessibility service detects text fields and keyboard visibility [primary] (Play disclosure).
- "The bubble appears whenever the on-screen keyboard opens" with a focused text field, and hides when the keyboard is dismissed or focus leaves. That is the default; since about August 2026 an optional setting shows the bubble without the keyboard (label unknown) *(corrected 2026-12-24, addendum 13)* [primary] ([troubleshooting](https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing)).
- With a hardware keyboard the soft keyboard does not open, so the bubble does not appear unless that setting is on *(corrected 2026-12-24, addendum 13)* [primary, via J ch. 2].
- Suppressed for password, PIN, numeric and phone fields. Notification replies and browser address bars are explicit exceptions that "can override this protection" [primary] ([notification replies doc](https://docs.wisprflow.ai/articles/5090227041-dictating-in-notification-reply-boxes-and-browser-address-bars)).
- Banking detection: a built-in list of apps, number unknown ("over 100" is the field guide's figure and no current extract gives a count; *(corrected 2026-12-24, addendum 13)*; named examples in doc extracts include PayPal, Cash App, Google Wallet, PhonePe, BHIM and Wise; Venmo and Revolut are named in current extracts too). Automatic, Android-only, **cannot be turned off**; coverage is per listed app, so unrecognised apps and banking websites in browsers are not covered; unlisted apps "can be considered for a future update". The same doc notes that banking apps make their own blocking decisions when an accessibility service is enabled, which hiding the bubble does not change [primary, via extracts] ([banking doc, updated 2026-12-11](https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow)).
- Accessibility scope: reads window content; no gesture control; no key-event filtering [primary].

[inference] In Android terms: an AccessibilityService with `canRetrieveWindowContent`, listening for focus, text-selection and `TYPE_WINDOWS_CHANGED` events, checking for an input-method window, and reading the focused node's `isEditable`, `isPassword` and input type. It does not set `canPerformGestures` or `canRequestFilterKeyEvents`. The banking list is probably a built-in list of app identifiers.

### 8.3 Positioning and bubble behaviour

All [primary] unless marked.

- Docks to the **left or right screen edge**, appearing "as soon as the keyboard starts opening" (via J ch. 6). Draggable; dragging moves it without expanding; during dictation only dragging works.
- Repositions after landscape rotation and on foldable screen changes (via J ch. 2, 6).
- One open-source project with a similar control remembers the dragged edge and height [secondary] (TalkToMe PR #3). Wispr's docs do not say whether position persists.
- **Size**: slider snapping to four stops, default 0.85× (0.7×, 0.85×, 1.0×, 1.15×). **Opacity**: five steps, 20–100%, default 80%. **Shrink**: off by default; idle bubble shrinks after 5 s; optional "shrink to a dot" and "shrink in search fields" ([bubble size doc, updated 2026-12-09](https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android)). Preferences are saved per account.
- **Snooze**: drag to a bottom drop target → hidden for a fixed 10 minutes; shake the phone to restore (two sharp shakes within 1.2 s), or "End snooze now" in the app. Snooze does not survive a force-stop ([snooze doc](https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble)).
- **Status signalling**: spinner while reconnecting; warning triangle when accessibility needs re-granting, which opens a "Flow can't insert text" repair flow.
- Requires "Display over other apps"; turning it off removes the bubble.

[inference] The bubble is an ordinary app overlay (`TYPE_APPLICATION_OVERLAY`, hence `SYSTEM_ALERT_WINDOW`) hosted by a foreground service, separate from the accessibility service. An accessibility overlay (`TYPE_ACCESSIBILITY_OVERLAY`) would not need the overlay permission; this was checked against AOSP source, where that window type is not an alert-window type and is gated on an accessibility-service window token instead (see the Verification log). The author of one open-source project who started with a separate-service design reported that a sticky microphone foreground service could not be restarted from the background on Android 14+, crashed, and caused Android to flag its accessibility service as malfunctioning; moving the bubble into the accessibility service fixed it [secondary, single author] ([TalkToMe PR #3](https://github.com/bsaiprasad13-main/TalkToMe/pull/3)). The platform rule behind that report is real (AOSP refuses a microphone-type foreground service start when the app is not in an eligible foreground state), but whether the same mechanism contributes to Wispr's own "bubble disappeared" reports is not established; Wispr's docs attribute those to revoked overlay permission and OEM battery management.

### 8.4 Lifecycle and reliability

- Setup needs Microphone, Display over other apps and the Flow accessibility service; the separate "Wispr Flow shortcut" accessibility toggle must stay **off** or setup shows "Oops, something isn't right" [primary] ([Android setup](https://docs.wisprflow.ai/articles/8858845757-setup-wispr-flow-on-android-android-settings)).
- Restarts itself after reboot or update while accessibility stays enabled; a force-stop blocks restart until the app is opened [primary].
- OEM battery management kills the service. Wispr documents per-OEM fixes for Samsung, Xiaomi/Redmi/POCO, Huawei/Honor, Oppo, Vivo, OnePlus, Motorola, Realme, Transsion [primary, via J ch. 6].
- Work profiles: the accessibility service cannot be enabled from a work-profile install, so Wispr tells users to install in the personal profile, where the service then also works in work apps [primary, via extract] ([work profiles](https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles)). This supersedes the June 2026 field guide, which said Flow "works on Android work profiles". No Android MDM deployment (as of Q2 2026) [primary, via J ch. 6].
- Google Play periodically asks users to review the accessibility grant; Wispr cannot switch this off [primary] ([Play permissions doc](https://docs.wisprflow.ai/articles/1842649381-why-does-google-play-keep-asking-about-wispr-flow-permissions)).
- An independent public dataset of store reviews ([wispr-reviews](https://github.com/abhinavgupta0809/wispr-reviews)) confirms both themes on Android: 93–96 reviews say the bubble disappears or stops, and 45 say banking or payment apps refuse to run while Flow's accessibility service is enabled (none complains about Flow hiding its bubble). [primary: addendum 12] *(corrected 2026-12-24, addendum 12)*
- Fast Company's reviewer: "the floating bubble icon occasionally sticks around a little longer than it should" [secondary] ([Fast Company](https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives)).

---

## 9. Q7 — What runs on-device vs in the cloud

| Function | Where | Evidence |
|---|---|---|
| Trigger (shortcut, bubble, keyboard) | Device | docs |
| Audio capture | Device | docs |
| Reading context | Device, then sent | [primary] Context Awareness doc |
| App → category classification | Not documented | — |
| **Speech recognition** | **Cloud only** | [primary] "Transcription always happens in the cloud" |
| **Formatting / cleanup / backtrack / lists** | **Cloud** | [primary] A, B |
| Command Mode / Transforms | Cloud | [inference] from the cloud-only statements |
| Dictionary, snippets, styles | Stored in Wispr's backend and synced regardless of Privacy Mode; sent with each request | [primary, via J ch. 21] |
| Text insertion | Device | docs |
| Noticing a correction for auto-learn | Device; corrections can be used for training when sharing is on | [primary] |
| History and audio | Kept on the computer on desktop; Android keeps transcripts until sign-out, or per the Local data storage choice (keep / 24 h / never) in December docs *(corrected 2026-12-24, addendum 13)* | [primary, via J] |
| Usage statistics | Cloud (§10.1) | [primary] |
| Any on-device VAD / endpointing model | Not found | — |

Wispr's stated reason for cloud-only: "everyone gets the newest model instantly and dictation doesn't drain your battery the way local processing would" [primary] ([enterprise privacy](https://wisprflow.ai/enterprise-privacy)). A podcast summary describes "prioritizing massive cloud models over edge models" for noisy real-world conditions [secondary] ([Notable Capital](https://www.notablecap.com/blog/a-keyboard-less-future-reinventing-a-150-year-old-interface-with-wispr-flow)).

---

## 10. Q8 — Security, privacy and compliance posture

### 10.1 Controls Wispr documents [primary unless marked]

- **Transport and storage**: TLS 1.2+ in transit, AES-256 at rest. No end-to-end encryption (the backend must decrypt audio), no customer-managed keys, no FedRAMP [via third-party summary of the [security FAQ](https://docs.wisprflow.ai/articles/3467817258-security-and-compliance-faq) and J ch. 21].
- **Residency**: all processing and storage in the United States (AWS us-east-1); EU/UK transfers under SCCs; no EU region.
- **No voiceprints** or biometric identifiers are derived [via J ch. 21].
- **Privacy Mode / Zero Data Retention**: when on, "none of your dictation data is stored or used for model training by Wispr or any third party"; audio is "processed for transcription and immediately discarded"; subprocessors are bound to zero retention ([Privacy Mode doc](https://docs.wisprflow.ai/articles/6274675613-privacy-mode-data-retention)).
- **Default audio handling**: "your audio is deleted as soon as it's transcribed, unless you've turned on Dictation cloud storage" ([privacy](https://wisprflow.ai/privacy)).
- **Not covered by the privacy toggles**: usage statistics such as word counts are collected "regardless of your data controls"; dictionary and snippets are always stored server-side.
- **Local retention (desktop)**: store locally (default), auto-delete every 24 h, or never store. iOS has an auto-delete toggle. Android had no local-data setting in Q2 2026 [via J ch. 21], and a reviewer still found none on 2026-09-23. December help pages describe the same three choices on Android, subject to the organisation's rules; sign-out remains the only documented way to clear everything at once. *(corrected 2026-12-24, addendum 13)*
- **Android 2.3.0 (2026-09-01)**: sign-in session encrypted on device; audio uploaded "only when privacy settings allow it" ([2.3.0 notes](https://docs.wisprflow.ai/articles/5321737861-what-s-new-in-wispr-flow-for-android-2-3-0)).
- **Enterprise**: admin-enforced ZDR, context-awareness lock, local-data policy, IP allowlist; HIPAA BAA signable in-app, which locks Privacy Mode on permanently.
- **Network allowlist for IT**: Wispr publishes the domains a company network must allow ([network config](https://docs.wisprflow.ai/articles/2021284475-configure-your-network-for-wispr-flow)).

### 10.2 Training default — sources conflict

- Wispr's help center: "Privacy Mode is off by default. When off, dictation data may be used to improve Wispr Flow" [primary].
- Several 2026 reviews say training is now opt-in; others say it is on unless the user turns it off [secondary, conflicting] ([getroutines](https://getroutines.ai/transparency/wispr-flow)).
- The toggle is now named "Improve the model for everyone" [primary].
- Treat the consumer default as **unverified**.

### 10.3 Certificates, reported concerns and imitation apps

| When | What | Evidence |
|---|---|---|
| Dates differ by source | **Reported concern about screen images.** Several review and competitor blogs say an earlier version of the context feature sent images of the active window and that users objected to how this was disclosed. No primary source was found, and the accounts disagree on dates and details. The field guide says only that the Screen OCR component "drew scrutiny in late 2025". **Counter-evidence:** Wispr's current docs say Context Awareness uses text, that screen capture is a separate option that is off by default, and that screenshots are not kept on its servers. | [secondary, unverified]; [J ch. 21](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/21-privacy-security-data.md) |
| March 2026 | Wispr says its earlier SOC 2 Type II and ISO 27001 certificates were "proactively invalidated in March 2026 due to platform integrity concerns at the original auditor". The concern Wispr names is about the auditor, not about Wispr's own controls. | [primary, via J ch. 21 citing the security FAQ] |
| April 2026 | New SOC 2 Type I from A-LIGN, clean opinion. ISO 27001:2022 Stage 1 done, Stage 2 planned June 2026. | same |
| Later 2026 | Wispr's own pages now say the SOC 2 Type II audit is complete: its enterprise-privacy page says the report is available through the Trust Center, and a Wispr article says the report was issued 2026-08-31 covering 2026-04-23 to 2026-07-23. Third-party reviews that say the observation period is still open appear to predate that. Wispr's pages differ on ISO 27001 (one says the certificate is pending issue, another that a current A-LIGN certificate is held). HIPAA is offered through a signed BAA on Growth and Enterprise plans rather than as a certification. None of the reports themselves were seen. | [primary, via extracts, self-reported] ([enterprise privacy](https://wisprflow.ai/enterprise-privacy), [Wispr safety article](https://wisprflow.ai/dictation-blogs/is-wispr-flow-safe-security-and-privacy)); request the reports from the [Trust Center](https://trust.wispr.ai/) |
| 2026 | Further third-party claims about the desktop apps and the company. Each rests on one author or one competitor, none concerns Android, and none was verified. They are not repeated here, and nothing in the design depends on them. | not used |
| Ongoing | Wispr warns that imitation "Wispr Flow" apps have appeared on Google Play. | [primary] ([fake-apps doc](https://docs.wisprflow.ai/articles/6573848530-fake-android-apps-impersonating-wispr-flow)) |
| Play Data safety | "may share … Personal info, Financial info and 5 others"; "may collect … Personal info, Financial info and 6 others". | [primary, summary only] ([Play listing](https://play.google.com/store/apps/details?id=com.wispr.flowapp)) |

### 10.4 Availability

Status-page incidents in 2026 include slow transcription (Jan 21), dictation latency across regions (May 27–Jun 3, Jun 27), a Jun 2 "Dictation latency incident (us, europe, apac)" that the status page tagged "Full outage" while its text described slower-than-normal speeds and said dictation "may not work reliably", and login unavailable across platforms (Jun 9–10; existing sessions and dictation were reported unaffected) [primary, via extracts] ([status page](https://statuspage.incident.io/wispr-flow/incidents/2b51m99d), [StatusGator](https://statusgator.com/services/wispr-flow)). An Android dictation-failure incident resolved Aug 5 appears only on a [third-party tracker](https://servicealert.ai/incident/wisprflow/01kz2dfb2nfg0dmpedjczsx96s); it was not found in Wispr's own status history. Because nothing runs locally, any incident that affects the dictation backend degrades or stops dictation.

---

## 11. Q9 — Technical limits an Android-native, local-first design can improve on

Ordered by how directly a local-first Android app removes them.

| # | Weakness | Evidence | Why local-first Android wins |
|---|---|---|---|
| 1 | **No offline mode at all.** On Android, offline means no recording: controls greyed out, "No internet. Try again later." | [primary] §3.2 | On-device ASR works in airplane mode. At minimum, record and queue. |
| 2 | **A fixed network tax.** 200 ms of the 700 ms budget is network. Dictations over 1 s fell 54% on desktop but only 37% on mobile after Canto 1, which implies slow dictations were common and that mobile lags [inference]. | [primary] §3.4 for the numbers | No uplink and no connection to set up. |
| 3 | **Cloud incidents degrade or stop the product.** | [primary] §10.4 | Local path has no shared failure domain. |
| 4 | **Audio and nearby-text context are processed on US servers**, without end-to-end encryption. | [primary] §5, §10 | Context can be used entirely on the device and never leave it. |
| 5 | **5-minute session cap on Android**, auto-submit at the limit. | [primary] §3.2 | Local streaming ASR has no server-side session budget. |
| 6 | **Bubble appears only with the soft keyboard by default**; hardware-keyboard users need an optional setting *(corrected 2026-12-24, addendum 13)*; one entry point. | [primary] §8.2 | Offer more triggers: Quick Settings tile, notification action, hardware key, IME mic key, assistant gesture. |
| 7 | **Bubble vanishes under OEM battery management**; setup needs three permissions plus a per-OEM exemption; overlay and accessibility are separate moving parts. | [primary] §8.4; [secondary] TalkToMe | Host the bubble inside the accessibility service (`TYPE_ACCESSIBILITY_OVERLAY`), drop `SYSTEM_ALERT_WINDOW`, keep the mic service short-lived, self-diagnose. |
| 8 | **Insertion is unverifiable in some apps**; the fallback leaves the dictation on the clipboard in place of what was there. | [primary] §7.3 | Offer an IME path (`InputConnection.commitText`), which needs no accessibility and no clipboard; keep accessibility as the no-keyboard-switch path. |
| 9 | **Banking suppression is a fixed list the user cannot change**; it covers listed apps only. | [primary] §8.2 | User-editable per-app allow/deny rules, with safe defaults, for privacy and annoyance. For banks that refuse to run while the service is enabled, only switching the service off works: a one-tap pause plus a resume shortcut *(corrected 2026-12-24, addendum 11)*. |
| 10 | **Cleanup control is coarse.** One global level on desktop; on Android formatting is always on. No per-app cleanup, no user prompts. | [primary, via J] §5.4 | Per-app and per-category profiles, user-editable instructions, a true verbatim mode. |
| 11 | **Dictionary handling is uneven**: 200-entry-per-list cap per dictation, recall falls with large dictionaries, stars do not sync, replacement rules cannot be created on Android. | [primary] §6 | Local biasing with no payload cap; full editing on the phone. |
| 12 | **No live transcript**; strictly sequential pipeline ("Flow was processing your last transcript"). | [primary] §3.1 | Local streaming can show words as they are recognised and accept the next dictation immediately. |
| 13 | **Language handling on Android**: no auto-detect (three current help articles, *(corrected 2026-12-24, addendum 13)*); code-switching is a stated weak spot; AI cleanup is tuned for English. | [primary] A; via J | Design goal, not a given: needs a multilingual on-device model. |
| 14 | **Platform gates**: Android 13+ only, accelerometer required, no work-profile accessibility, no tablet/foldable optimisation, no Chromebook. | [primary] §8.1 | Lower minSdk, no sensor requirement, tablet layouts. |
| 15 | **Desktop resource use.** Several 2026 reviews repeat a figure of about 800 MB idle RAM and 8% CPU; it was not traced to one measurement. | [secondary, unverified] | Not applicable to Android. General rule for Just Talk: publish an idle budget, ship no service keys inside the app, and no third-party analytics by default. |
| 16 | **Privacy defaults and proof.** Privacy Mode documented as off by default; users cannot see per dictation what was sent. | [primary] §10.1, §10.2; the second half is [inference] (no such view is documented) | Verifiable privacy: no account, no network permission needed for core dictation, open data inspector. |
| 17 | **Audio-edge defects acknowledged in Known Issues**: first words clipped with Bluetooth mics; missing audio chunks on unstable networks (iOS). | [primary] ([missing first words](https://docs.wisprflow.ai/articles/3566082841-fix-missing-first-words-in-transcriptions), [missing chunks](https://docs.wisprflow.ai/articles/9620169737-ios-missing-audio-chunks-during-unstable-internet)) | Pre-roll buffering and local capture remove the network half; Bluetooth warm-up still needs handling. |

**Where Wispr is strong and local-first is at risk** (to keep the design honest):

- A cloud ASR about ten times the size of its predecessor, trained with RL on dictation data, at 2.7% English WER in Wispr's test. No phone-sized model matches that in noise and whisper conditions today [inference].
- A fine-tuned LLM formatter returning 100+ tokens in under 250 ms. On-device LLM cleanup on mid-range phones will be slower and hotter.
- Mature paste behaviour across many desktop apps, including slow and remote ones.
- Cross-device sync of dictionary, snippets and styles.

---

## 12. Design implications for Just Talk

### 12.1 Architecture

1. **Make the device the default processing location and the cloud an explicit, per-profile option.** Wispr says it does not offer this today (§1). Core dictation should work with the network permission unused.
2. **Keep the two-stage shape (recognise, then rewrite) but make each stage pluggable**: on-device ASR / user's own cloud ASR key; no rewrite / rules-only rewrite / on-device LLM / user's own cloud LLM. Keep the recognised text and the rewritten text as two separate results and show both to the user.
3. **Show both texts and allow instant revert.** Wispr does not show the raw transcript on Android. A one-tap "use what I actually said" is a direct answer to over-aggressive cleanup.
4. **Stream partial text optionally.** Wispr chose not to; make it a setting (off for people who find it distracting, on for people who want feedback).
5. **Allow overlapping work.** Let the user start the next dictation while the previous one is still being rewritten.
6. **No session cap.** Chunk long dictations locally.

### 12.2 Latency targets to beat

| Stage | Wispr's public number | Just Talk target (local path) |
|---|---|---|
| Network | 200 ms budget | 0 |
| ASR finalisation after end of speech | < 200 ms | ≤ 200 ms with streaming recognition during speech |
| Formatting | < 200 ms (100+ tokens < 250 ms) | Rules-only: < 30 ms. On-device LLM: publish honest numbers per device tier |
| End of speech → text inserted | 700 ms p99 target; 400–900 ms in competitor tests | ≤ 400 ms p90 for verbatim/light cleanup on a current flagship; measure and publish p50/p90/p99 on-device |

Wispr reports p99 per user. Just Talk should record the same metric locally and show it to the user, since it is a claim users cannot otherwise check.

### 12.3 Overlay and service design

7. **Host the bubble in the accessibility service as a `TYPE_ACCESSIBILITY_OVERLAY`.** One permission fewer than Wispr (no "Display over other apps"; confirmed against AOSP source, see the Verification log), one fewer process to be killed, and it avoids the Android 14+ background mic-service restart crash described by the author of a similar project (§8.3). Two checks before committing to this: (a) the microphone foreground service must still be started while the app counts as foreground. In current AOSP a uid with a visible non-toast system window, which includes an accessibility overlay, is treated as foreground for that check, so start recording from a tap on the visible bubble and never rely on a sticky restart; verify on real devices and OEM builds. (b) Google Play's accessibility-API policy and the fact that some banking apps react to any enabled accessibility service still apply.
8. **Offer an IME surface as well.** An input method can insert with `commitText` and needs no accessibility grant. [inference] It should also avoid Play's accessibility-permission review prompts and be usable inside a work profile, but a device or profile owner can restrict third-party input methods (and accessibility services) by policy, so enterprise devices are not guaranteed. Let users pick bubble, keyboard, or both.
9. **More triggers than Wispr's single bubble**: Quick Settings tile, persistent-notification action, home-screen widget, hardware keyboard shortcut, volume/side-key mapping where allowed, and assistant-gesture launch. This also fixes "no bubble with a hardware keyboard".
10. **Bubble customisation beyond Wispr's four sizes and five opacity steps**: continuous size and opacity, per-app remembered position, edge or free placement, themes, configurable gestures (tap, hold, double-tap, swipe actions), configurable snooze durations, and unsnooze that does not depend on an accelerometer.
11. **Self-healing and an OEM battery wizard.** Detect the manufacturer, deep-link to the exact settings screen, and verify the exemption. Wispr documents this manually per OEM.
12. **User-controlled exclusions.** Ship sensible defaults (password fields via `isPassword`, known finance apps) but let users edit the list per app and per field type. Wispr's list is fixed and cannot be overridden. This does not solve the banking problem: banks look for the enabled service, not the bubble, so also offer a one-tap pause that switches the service off *(corrected 2026-12-24, addendum 11)*.

### 12.4 Text insertion

13. **Insertion ladder with verification**, in this order: `commitText` (through Just Talk's keyboard if active, otherwise the accessibility input connection) → judge the result as verified, failed or unproven → `ACTION_PASTE` only after a proven failure → `ACTION_SET_TEXT` only into a field proven empty → hold the text and offer a one-tap paste. An unproven result ends the ladder, so at most one unverifiable write is made. Do not rebuild a non-empty field with set-text *(corrected 2026-12-24, addendum 14)*.
14. **Treat the clipboard as hostile ground.** Use it as little as possible: a background service cannot read the user's old clip on Android, so it cannot be saved and restored *(corrected 2026-12-24, addendum 14)*. Clear Just Talk's own clip only after the paste is confirmed, and mark dictated clips as sensitive (`ClipDescription.EXTRA_IS_SENSITIVE`) so the system redacts them in clipboard previews; the platform documents this as a rendering hint only, not a security control.
15. **Keep a per-app insertion profile** (method that worked, delays needed), learned locally.

### 12.5 Context and personalization

16. **Use the context signals that matter, and keep them on the device**: text before and after the cursor, app package → category, visible names. Provide a "what was read for this dictation" inspector.
17. **Dictionary without payload caps**: local biasing, starred terms that sync, replacement rules creatable on the phone, import/export.
18. **Auto-learn from edits, transparently.** Watch the field for a short, visible window after insertion; propose the learned word rather than silently adding it; never observe outside that window.
19. **Per-app and per-category style and cleanup**, with user-editable instructions. Wispr offers fixed styles per category and one global cleanup level.

### 12.6 Trust

20. **No account required, no third-party analytics by default, no embedded service credentials.** (Wispr's docs say an account is required.)
21. **Local history encrypted at rest with user-set retention**, including "never store". Android Wispr users could clear history only by signing out through September 2026; December help pages describe a keep / 24 h / never choice *(corrected 2026-12-24, addendum 13)*.
22. **If cloud options exist, show exactly what leaves the device per request** and let users bring their own keys.

### 12.7 Boundaries

23. **Do not interoperate with Wispr's backend.** Do not use unofficial clients or teardown write-ups, and do not take protocol, data model or prompts from them. What a dictation request contains follows from Just Talk's own needs (§12.5).
24. **Use none of its names or look**: "Flow Bubble", "Flow Bar", "Flow Sessions", "Canto", and Wispr's visual identity are theirs.

---

## 13. Open questions / could not verify

1. **Android internals.** Not documented: the exact accessibility actions used for insertion, the overlay window type, the foreground-service configuration and the transport. Just Talk does not depend on any of them.
2. **Full Android manifest.** Listings give partial permission sets that differ by version and site (APKMirror says 21 permissions for 2.4.1; apk.dog says 19 for 2.8.8). The full list and the three declared features were not retrievable.
3. **Android context scope.** Whether on-screen text outside the focused field is uploaded on Android, and whether Android has a Context Awareness toggle (none documented; a reviewer on 2026-09-23 says it is missing). A privacy toggle and local-data choices do exist *(corrected 2026-12-24, addendum 13)*.
4. **Current formatter model.** Fine-tuned Llama on Baseten is confirmed for 2025 only. The role of OpenAI and Meta (Muse) in December 2026 is unknown.
5. **Canto details.** Base model, parameter count, serving hardware, per-stage latency, and whether Canto also does formatting.
6. **Identity of the pre-Canto recognizers.** Not named by Wispr (§4.2).
7. **Subprocessor list.** The part of the Trust Center list read here names five vendors plus two recently added ones, behind a "View more" link, so the full public list was not seen; secondary sources give longer lists. Not reconciled.
8. **Training default for consumer accounts** in December 2026 (opt-in vs opt-out). Sources conflict.
9. **Reports about screen images** (§10.3). Secondary sources disagree on dates and details, and no primary source was found in either pass. Do not repeat them as fact.
10. **SOC 2 Type II / ISO 27001 status** as of December 2026. Wispr's own pages now say the SOC 2 Type II report was issued (2026-08-31, per a Wispr article); ISO 27001 status differs between Wispr pages. No report or certificate was seen.
11. **Independent latency measurements**, especially on Android. Only Wispr's targets and competitor-run benchmarks exist.
12. **Third-party claims about the desktop apps** were not verified and are not used (§10.3).
13. **Bubble position persistence** and exact placement algorithm relative to the keyboard are not documented by Wispr.
14. **Direct page access.** Because Wispr, Baseten, store and press pages could not be opened, every quote from them should be re-checked against the live page.
15. **Canto dates.** Resolved in the second pass: Canto was first previewed on 2026-08-17 with the Series B announcement (multiple press reports); the 2026-09-17 date is the later research post, and Wispr's "What's new" page dates the production switch to 2026-09-15.
16. **Docs drift.** Some help-center facts here come from a June 2026 compilation (field guide) and may have changed (Android auto-detect is settled: none, *(corrected 2026-12-24, addendum 13)*): hands-free, cleanup controls, work-profile support and dictionary limits (one article states a 40-entry limit for manually added personal entries, which conflicts with other docs).

---

## 14. Source list

**Wispr first-party**
- Technical challenges behind Flow (Sept 2025): https://wisprflow.ai/post/technical-challenges
- Baseten case study repost (2025-09-05): https://wisprflow.ai/post/wispr-flow-creates-effortless-voice-dictation-with-llama-on-baseten
- Designing a natural and useful voice interface: https://wisprflow.ai/post/designing-a-natural-and-useful-voice-interface
- Canto (2026-09-17): https://wisprflow.ai/canto — Canto 1 results (2026-11-09): https://wisprflow.ai/canto-1-results — Canto-2 (2026-11-23): https://wisprflow.ai/canto-2
- Data controls: https://wisprflow.ai/data-controls — Enterprise privacy: https://wisprflow.ai/enterprise-privacy — Privacy: https://wisprflow.ai/privacy — Security: https://wisprflow.ai/security
- Trust Center: https://trust.wispr.ai/
- Android page: https://wisprflow.ai/android — Android launch changelog (2026-02-23): https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket — What's new, March 2026: https://wisprflow.ai/whats-new/march-2026
- Help center (docs.wisprflow.ai): articles 7669452251 (Android accessibility), 8858845757 (Android setup), 2809924024 (install), 2296441257 (first dictation), 6344532666 (Android requirements), 1036674442 (supported devices), 2354103297 (Android text insertion), 5090227041 (notification replies/address bars), 4909908692 (banking detection), 2807859589 (bubble size), 3400534884 (snooze), 2312866822 (Android session limits), 5321737861 (Android 2.3.0), 1522331174 (work profiles), 1842649381 (Play permission prompts), 5002934560 (bar/bubble troubleshooting), 6573848530 (fake apps), 4678293671 (Context Awareness), 4052411709 (dictionary), 2368263928 (Styles), 4048537120 (known limitations), 6434410694 (IDEs), 3152211871 (setup guide), 6391241694 (hands-free), 7453988911 (iOS keyboard), 6269634092 (iOS 26.4), 3467817258 (security FAQ), 6274675613 (Privacy Mode), 5375461355 (subprocessors), 2021284475 (network config), 3566082841 and 9620169737 (known audio issues)
- API docs: https://api-docs.wisprflow.ai/introduction
- Play listing: https://play.google.com/store/apps/details?id=com.wispr.flowapp
- Status: https://statuspage.incident.io/wispr-flow/incidents/2b51m99d
- Jobs: https://jobs.ashbyhq.com/wispr-flow/9cf022b6-55b1-4fcc-940a-6988bd94b6d3 , https://jobs.av.vc/companies/wispr-ai-2/jobs/50325091-android-engineer-kotlin , https://jobs.8vc.com/companies/wispr-flow-2-6fe53922-de8d-4957-b9c1-5947be3ff563/jobs/58523346-software-engineer-android

**Vendor first-party**
- Baseten: https://www.baseten.co/resources/customers/wispr-flow/

**Community sources and open-source projects (read directly on GitHub)**
- Field guide, June 2026, chapters 2, 5, 6, 7, 9, 10, 21: https://github.com/vkorost/wispr-flow-field-guide
- Review dataset: https://github.com/abhinavgupta0809/wispr-reviews
- dictation-from-scratch (Oct 2026): https://github.com/DenisAmbrosov/dictation-from-scratch
- TalkToMe PR #3 (2026-10-03): https://github.com/bsaiprasad13-main/TalkToMe/pull/3
- android_transcribe_app #126 (2026-10-02): https://github.com/notune/android_transcribe_app/issues/126
- HeliBoard #2845 (2026-10-01): https://github.com/HeliBorg/HeliBoard/issues/2845

**Third-party, read via search extracts**
- App-listing sites: APKMirror, Uptodown, APKPure, Softonic, apk.dog (not linked); AppGoblin and Similarweb (links in §5.2)
- Press: https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation , https://9to5google.com/2026/02/23/flow-dramatically-improves-android-voice-typing-without-replacing-gboard/ , https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives , https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/ , https://thenewstack.io/wispr-canto-speech-recognition/ , https://www.thedeepview.com/articles/how-new-wispr-flow-new-model-keeps-edge-over-rivals , https://cultofmac.com/news/third-party-voice-typing-iphone-finally-works-way-should
- Benchmarks (competitor-run): https://www.morphllm.com/blog/speech-to-text (2026-11-30), https://willowvoice.com/blog/wispr-flow-worth-it-review
- Privacy reviews: https://getroutines.ai/transparency/wispr-flow , https://kintal.co/thinking/what-wispr-flow-actually-does
- Other: https://revnu.partners/blog/wispr-flow , https://www.blipai.app/blog/wispr-flow-for-android , https://statusgator.com/services/wispr-flow , https://www.notablecap.com/blog/a-keyboard-less-future-reinventing-a-150-year-old-interface-with-wispr-flow

---

## Verification log (second pass, 2026-12-23)

An independent second pass re-checked the claims a product design would lean on most, every claim resting on one weak source, every precise number or date, and every critical statement about a company. Method: fresh, differently worded searches (search-engine extracts only for non-GitHub pages, as in the first pass), plus direct reading of the cited GitHub repositories and of AOSP source on the `aosp-mirror/platform_frameworks_base` mirror (`main` branch). Verdicts: **confirmed** (primary source read directly, or independent corroboration), **partially confirmed** (the stated part holds), **unverified** (could not corroborate), **contradicted** (evidence against), **withdrawn** (taken out of the public version on 2026-12-24; the row number is kept so that references still work). Text above was edited where a verdict required it; the edits are listed after the table.

| # | Claim checked | Verdict | Evidence and links |
|---|---|---|---|
| 1 | All transcription is in the cloud; no offline, on-prem or private-tenant option | Confirmed | Wispr [privacy](https://wisprflow.ai/privacy) and [security](https://wisprflow.ai/security) pages (extracts carry both quotes). |
| 2 | 700 ms p99 budget; < 200 ms ASR, < 200 ms LLM, 200 ms network; 100+ tokens in < 250 ms; fine-tuned Llama on Baseten (AWS, TensorRT-LLM, Chains) | Confirmed (self-reported targets, 2025) | Extracts of [Wispr's post](https://wisprflow.ai/post/technical-challenges) and the [Baseten case study](https://www.baseten.co/resources/customers/wispr-flow/) agree. An unrelated open-source project, read directly, quotes the same budget ([dictation-from-scratch](https://github.com/DenisAmbrosov/dictation-from-scratch)). No independent measurement. |
| 3 | Canto 1 "announced 2026-09-17"; Canto-2 dated 2026-11-24 in some places and 2026-11-23 in others | Partially confirmed; dates corrected | Canto was previewed 2026-08-17 with the Series B ([TechCrunch](https://techcrunch.com/2026/08/17/wispr-raises-280m-at-2b-valuation-as-it-looks-beyond-dictation/), [Analytics India Magazine](https://analyticsindiamag.com/ai-news/wispr-bags-280-mn-at-2-bn-valuation-previews-canto-speech-model)); production switch dated 2026-09-15 on [What's new](https://wisprflow.ai/whats-new); research post 2026-09-17. The Canto-2 post is dated 2026-11-23 ([Canto-2](https://wisprflow.ai/canto-2)); press followed on 11-24/25. The report contradicted itself on the Canto-2 date; now 2026-11-23 throughout. |
| 4 | Before Canto 1, Flow ran several recognizers per dictation; dictations over 1 s fell 54% (desktop) and 37% (mobile) | Confirmed (self-reported) | Extract of [Canto 1 results](https://wisprflow.ai/canto-1-results). These are reductions in slow dictations, not general speed-ups; no baseline or sample size is published. |
| 5 | Canto-2: 2.7% English WER vs 3.4% Gemini 3.1 Pro and 3.7% GPT Transcribe; 9.9% → 6.3% over 14 languages; hard-term recall 41.2% → 69.2% | Confirmed as Wispr's own figures | [i-scoop](https://www.i-scoop.eu/wispr-canto-2/) gives 2.73 / 3.39 / 3.73 and 3.16 for Canto 1 on the same set; [9to5Mac](https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/). No independent replication; the model was not on a public leaderboard. |
| 6 | "Parameter counts are not published; a 2-billion figure comes from one unverified article" | Contradicted | Multiple outlets reported a 2-billion-parameter model at the 2026-08-17 preview (TechCrunch, Analytics India Magazine, [Reworked](https://www.reworked.co/ai-platforms/wispr-hits-2b-valuation-launches-canto-voice-model/)). §4.3 corrected. |
| 7 | How the desktop client talks to its servers | Withdrawn | Rested only on third-party write-ups about the desktop client; not needed for the design. |
| 8 | Context goes to the server with each dictation | Confirmed at the level Wispr describes it | Wispr's Context Awareness doc sentence, as relayed in [field guide ch. 9](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/09-context-awareness.md). Finer detail from third-party write-ups is withdrawn. |
| 9 | Which recognizers ran before Canto | Withdrawn | Wispr has not named them; the names rested on third-party write-ups. |
| 10 | Windows: dictation is pasted, with Shift+Insert in Cursor, VS Code and Windsurf | Confirmed for what the docs say | Wispr's [IDE doc](https://docs.wisprflow.ai/articles/6434410694-use-flow-with-cursor-vs-code-and-other-ides). Finer timing detail from third-party write-ups is withdrawn. |
| 11 | Docs: clipboard returns "about half a second after the paste"; "up to about 7 seconds" exposure on Mac | Partially confirmed; wording corrected | The half-second figure is "after the terminal reads the dictated text" on Windows; the 7-second figure is in the combined Mac-and-Windows section and in the remote-desktop article for Windows ([known limitations](https://docs.wisprflow.ai/articles/4048537120), [remote desktop doc](https://docs.wisprflow.ai/articles/7336156466-use-flow-with-remote-desktops-citrix-rdp-vdi)). §7.1, §7.2, §7.5 corrected. |
| 12 | Each dictation carries up to 200 entries per list | Confirmed, scope added | [Dictionary doc](https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary) extract: applies on Mac and Windows, most recently edited 200; on Android only the 200 most recently modified words are used. |
| 13 | Android client is an accessibility service plus an overlay bubble, not a keyboard; launched 2026-02-23 | Confirmed | [Wispr changelog](https://roadmap.wisprflow.ai/changelog/wispr-flow-is-now-live-on-android-robotrocket), [TechCrunch](https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation), [9to5Google](https://9to5google.com/2026/02/23/flow-dramatically-improves-android-voice-typing-without-replacing-gboard/); Play accessibility disclosure as mirrored on [Similarweb](https://www.similarweb.com/app/google/com.wispr.flowapp/). |
| 14 | Android insertion: direct insert, clipboard fallback labelled "Wispr Flow", Paste retry, never replaces existing content | Partially confirmed | [Insertion doc](https://docs.wisprflow.ai/articles/2354103297-reliable-text-insertion-in-messaging-apps-on-android-whatsapp-telegram-messenger-signal-slack) extract confirms the fallback, the label, the toast and that non-empty or unreadable fields are left untouched. The exact second-failure string was seen only as a fragment. New nuance: some apps report failure although the text landed. The accessibility actions used remain undocumented. |
| 15 | 5-minute Android session cap, warning near 4 minutes, no recording offline | Confirmed | [Session limits doc](https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android) (two versions; times given as 3:59 / 4:59) and [hands-free doc](https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free) for the offline message; [field guide ch. 6](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md) read directly. |
| 16 | `com.wispr.flowapp`, minSdk 33, targetSdk 36; accelerometer required; bubble sizes 0.7/0.85/1.0/1.15 (default 0.85), opacity 20–100% default 80%, shrink after 5 s, 10-minute snooze, two shakes within 1.2 s | Confirmed (opacity default via the field guide only) | APKMirror extracts show "Min: Android 13 (API 33), Target: Android 16 (API 36)" on several builds; [bubble doc](https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android); [snooze doc](https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble); field guide ch. 6. The 2.9.1 upload date is approximate. |
| 17 | Banking detection: 100+ apps, cannot be turned off | Confirmed, except the count, which is unknown *(corrected 2026-12-24, addendum 13)* | [Banking doc](https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow) extract: automatic, Android only, cannot be turned off, per-app coverage. Venmo and Revolut were re-confirmed as named examples in addendum 13 §3.15. |
| 18 | Work-profile installs cannot enable the accessibility service; tablets "not officially optimized"; Chromebooks unsupported | Confirmed against current docs; the field guide is stale here | [Work profiles doc](https://docs.wisprflow.ai/articles/1522331174-using-wispr-flow-on-android-work-profiles), [supported devices](https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements) (updated 2026-12-12). Field guide ch. 6 (June 2026) says the opposite on both points. |
| 19 | Android: formatting always on with no cleanup levels; no language auto-detect | Confirmed *(corrected 2026-12-24, addendum 13)* | [Android Smart Formatting doc](https://docs.wisprflow.ai/articles/6568835559-why-wispr-flow-sometimes-removes-or-changes-words-on-android-smart-formatting): "always applied, no toggle on Android". [Multi-language doc](https://docs.wisprflow.ai/articles/3191899797-use-flow-with-multiple-languages): Android has no Auto-detect entry; the conflict reported for a November 2026 troubleshooting article could not be reproduced: that article also says "There is no Auto-detect entry on Android". |
| 20 | OEM battery management kills the service; per-OEM fixes; restart rules | Confirmed | Field guide ch. 6 (read directly, citing Wispr docs); [troubleshooting doc](https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing) extract. |
| 21 | Author of a similar project: a separate sticky microphone foreground service cannot restart from the background on Android 14+ and gets the accessibility service flagged; `TYPE_ACCESSIBILITY_OVERLAY` removes the overlay permission | Confirmed (PR and AOSP read directly) | [TalkToMe PR #3](https://github.com/bsaiprasad13-main/TalkToMe/pull/3) says exactly this (single author; tested on one device). AOSP: [`PhoneWindowManager.checkAddPermission`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/policy/PhoneWindowManager.java) returns `ADD_OKAY` for `TYPE_ACCESSIBILITY_OVERLAY` without the `SYSTEM_ALERT_WINDOW` app-op (newer builds note a separate `CREATE_ACCESSIBILITY_OVERLAY` app-op, default allowed); [`WindowManagerService`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/wm/WindowManagerService.java) requires an accessibility-service window token. [`ActiveServices`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/am/ActiveServices.java) throws for a microphone-type foreground service unless the app is "in the eligible state/exemptions to access the foreground only permission", and blocks some types from `BOOT_COMPLETED`. Whether this explains any Wispr failure is not established. |
| 22 | Design claim: a mic service started from an accessibility-hosted bubble is allowed | Partially confirmed (AOSP `main` only) | `ActiveServices.shouldAllowFgsWhileInUsePermissionLocked` allows the start when `isUidForeground` is true; [`ActivityTaskManagerService.hasActiveVisibleWindow`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/wm/ActivityTaskManagerService.java) counts any visible non-toast system window of the uid ([`WindowState`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/services/core/java/com/android/server/wm/WindowState.java)). Not tested on devices or OEM builds. |
| 23 | Design claim: an IME needs no accessibility grant and works in work profiles | Partially confirmed | Standard IME behaviour; but [`DevicePolicyManager.setPermittedInputMethods`](https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/app/admin/DevicePolicyManager.java) lets an admin restrict third-party IMEs, and `setPermittedAccessibilityServices` does the same for accessibility services. The "exempt from Play's accessibility prompts" part is inference. §12.3 reworded. |
| 24 | Reports that an earlier context feature sent screen images, and how the company responded | Unverified at source | Repeated by several review pages, most of them on competitors' sites. They disagree on the date and on the details. No original thread or Wispr statement was found in two passes. Field guide ch. 21 supports only "scrutiny in late 2025" of the Screen OCR option. Reduced on 2026-12-24 to one attributed row with the counter-evidence (§10.3). |
| 25 | Earlier SOC 2 Type II and ISO 27001 certificates withdrawn in March 2026 | Confirmed as Wispr's own statement, seen through extracts | Wispr's wording, as relayed by field guide ch. 21 (read directly) and by reviews, is "proactively invalidated in March 2026 due to platform integrity concerns at the original auditor". Wispr names no other company, and names given by third parties are not repeated here. |
| 26 | SOC 2 Type II / ISO status in late 2026 "unclear" | Partially confirmed; updated | Wispr's [enterprise privacy](https://wisprflow.ai/enterprise-privacy) page says the Type II audit is complete; a [Wispr article](https://wisprflow.ai/dictation-blogs/is-wispr-flow-safe-security-and-privacy) dates the report 2026-08-31 (period 2026-04-23 to 2026-07-23). ISO 27001 wording still differs between Wispr pages. Self-reported; no report seen. |
| 27 | Trust Center lists AWS, Baseten, Vercel, OpenAI, Supabase; Meta (Muse) and Crustdata added; "seven vendors" | Partially confirmed | Names and the update notice confirmed via extract of the [Trust Center](https://trust.wispr.ai/). The visible list ends in "View more", so the count of seven was wrong; third-party counts are unverified. §4.4 and §13 corrected. |
| 28 | Consumer training default | Unverified (sources conflict) | Wispr pages do not state the default clearly; third-party pages say both "off by default" and "on by default". The report already treats this as unverified; unchanged apart from §1 wording. |
| 29 | Claims in a single-author write-up about the macOS app | Withdrawn | One author, not replicated, partly seen only through competitors' summaries. Not used. |
| 30 | A competitor's account of an interview with the company | Withdrawn | One competitor source, not checked against the recording. Not used. |
| 31 | Review aggregator: 240 Android bubble complaints (83 / 53) | Verified with corrections *(corrected 2026-12-24, addendum 12)* | Source is a public GitHub repository with review text. Android: 253 bubble complaints; 93–96 'disappears'; 45 'banking apps refuse to run'. See addendum 12. |
| 32 | Status incidents: "full outage" Jun 2; login unavailable Jun 9–10; Android dictation failures resolved Aug 5 | Partially confirmed | Jun 2 is a "Dictation latency incident" tagged "Full outage" on the [status page](https://statuspage.incident.io/wispr-flow/incidents/01KT3H6F2Z4ERVGFH9DQDSDW8A); Jun 9–10 login incident confirmed ([status page](https://statuspage.incident.io/wispr-flow/incidents/rw3g4y07)). The Aug 5 Android incident was not found on Wispr's status history. §8.4 and §10.4 reworded. |
| 33 | Competitor benchmarks: 534 ms median (Morph); 400 / 900 / 700 ms (Willow) | Confirmed as published; not independently verified | [Morph](https://www.morphllm.com/blog/speech-to-text) (2026-11-30, 10.5 s clip) and [Willow](https://willowvoice.com/blog/wispr-flow-worth-it-review). Both vendors rank their own product first. |
| 34 | Developer API exists but Wispr "isn't offering the API service" | Partially confirmed | The [API quickstart](https://api-docs.wisprflow.ai/quickstart) extract carries the quote but may be stale; newer third-party pages describe approval-based access. |
| 35 | What the macOS app stores locally, in detail | Withdrawn | Rested only on third-party write-ups. Wispr's own storage choices are in §10.1. |
| 36 | Fast Company reviewer's bubble remark | Confirmed via extract | [Fast Company](https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives). |

**Edits made in this pass**

- Canto timeline corrected (preview 2026-08-17, production mid-September, Canto-2 post 2026-11-23) in §1, §2, §4.1, §4.3 and §13; the 2-billion-parameter figure is now attributed to press coverage.
- §10.3 reworded so that each report is attributed and marked as reported or self-reported; §1 item 10 and §11 aligned.
- SOC 2 Type II status updated to what Wispr's own pages now say.
- Clipboard timing statements corrected (§7.1, §7.2, §7.5); 200-entry cap scoped by platform (§6).
- Android: work-profile, device-support, banking-list, offline-message and session-limit statements re-sourced to current docs; aggregator complaint counts removed (reinstated 2026-12-24, C-lines below); third-party status-tracker entry marked unverified (§3.2, §8.1, §8.2, §8.4, §10.4).
- "Exactly this ladder" softened to what the two projects' pages actually say (§7.3); the link between that project's crash and any Wispr behaviour marked as not established (§8.3).
- Design implications 7, 8 and 14 given AOSP-checked caveats (§12.3, §12.4).
- Trust Center subprocessor count and Developer API status clarified (§4.4, §13).

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §1 item 9; §3.2 Trigger; §8.2; §11 row 6 | "Bubble only with the soft keyboard" → default only; an optional setting has existed since about August 2026. Not on addendum 13's list for this report; follows from its §3.11 | 13 |
| C2 | §8.1 Billing | "No Google Play billing" → Play billing live since about mid-September 2026, web subscriptions also honoured | 13 |
| C3 | §9 storage row; §10 Local retention; §12 item 21; §13 item 3 | "Android has no local-data setting" → true through September 2026; December docs describe keep / 24 h / never. Privacy toggle confirmed | 13 |
| C4 | §11 row 13; §13 item 16; log row 19 | Auto-detect conflict → not reproducible; three current articles say none on Android | 13 |
| C5 | §8.2 banking; log row 17 | "100+ apps" → number unknown; Venmo and Revolut re-confirmed as named | 13 |
| C6 | §11 row 9; §12.3 item 12 | Editable exclusion list presented as the answer to banking → privacy and annoyance only; banks need the service switched off | 11 |
| C7 | §12.4 items 13 and 14 | Ladder commit → set-text splice → paste with clipboard restore → commit, judge, paste only on proven failure, set-text only into an empty field, hold. The old clip cannot be restored from the background | 14 |
| C8 | §8.4; Sources; log row 31; Source credibility | Counts removed as anonymous → reinstated from the public dataset with Android values | 12 |
| C9 | §3.2 Context; §5.2 | "Since 2026-03-31" → start date unresolved: March here, about late November in addendum 13. Not on addendum 13's list for this report; follows from its §3.8 | 13 |

### Edits for publication (2026-12-24)

| # | What changed |
|---|---|
| P1 | Teardown-derived detail removed from §1, §2, §3.1, §4.2, §4.4, §5, §6, §7.1, §7.2, §7.5, §9, §10.3, §11 and §13, with its links; log rows 7, 9, 29, 30 and 35 withdrawn, rows 8 and 10 narrowed |
| P2 | §10.3 reduced to Wispr's own statements plus one attributed, unverified report with its counter-evidence; other unverified claims removed |
| P3 | Names of individuals removed; "Wispr", "the company" or "a reviewer" used instead |
| P4 | Links to app-download pages removed; the listing sites are named only |

**Source credibility**

- **Wispr help center, product pages, Trust Center, status page** — primary and current, but read only through search extracts; pages disagree with each other on ISO 27001, HIPAA wording and some Android timings. Compliance claims are self-reported.
- **Community field guide** — AI-assisted digest of help-center articles through Q2 2026. Good index, but already stale on work profiles, Chromebooks and hands-free on Android; use Wispr's current docs when they differ.
- **TalkToMe PR #3, android_transcribe_app #126, HeliBoard #2845** — evidence about those projects, not about Wispr. The PR was tested on one device; the platform rules it cites were confirmed in AOSP.
- **AOSP mirror (`aosp-mirror/platform_frameworks_base`, `main`)** — authoritative for platform behaviour at that branch; OEM builds and released versions can differ.
- **Competitor and review blogs (getroutines, kintal, Willow, Morph and others)** — several compete with Wispr; they repeat each other and disagree on dates. Treated as leads, never as confirmation.
- **Third-party write-ups about the desktop apps** — not used (see the note at the top).
- **wispr-reviews** — public review dataset with a web front end; numbers reinstated from addendum 12. *(corrected 2026-12-24, addendum 12)*
- **App-listing sites (APKMirror, Uptodown, APKPure, Softonic, apk.dog)** — consistent on package name and SDK levels; partial and inconsistent on permissions and dates.
- **Press (TechCrunch, 9to5Google, 9to5Mac, Fast Company, The New Stack)** — reliable for dates and launches; model metrics in them are Wispr's own.

