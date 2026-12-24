# 15 — Addendum: can the offline first-run tier deliver the cleanup people praise, or must the default be hybrid?

Research date: 23 December 2026. Follow-up to reports 03, 06, 07 and 09 of the Just Talk research set. It closes open question 23 of report 09 ("clean-up quality of any on-device model on dictation transcripts: no benchmark exists publicly") as far as public evidence allows, and answers open question 22 (AICore's foreground rule) for input methods.

## 0. How to read this addendum

**Evidence tags**

| Tag | Meaning |
|---|---|
| **[primary]** | The file itself was read in a public GitHub repository. Commit ids are given where a number depends on one. |
| **[primary·d]** | A GitHub issue, pull request or release page read in condensed form. First-party text, but the figures were not checked line by line. Re-check before hard-coding. |
| **[search-extract]** | Seen only as a search-engine summary (press, Hugging Face model cards, vendor docs, arXiv). Only GitHub-hosted pages could be read directly. |
| **[inference]** | Reasoning or arithmetic from the cited facts. |

**Limits**

- Nothing here was measured on a phone for this report.
- Almost every quality number comes from a developer evaluating their own app on a desktop. Only the speed numbers are from phones.
- The benchmarks use different test sets and scoring, so numbers from different rows of a table cannot be compared with each other.
- All quality evidence is for English. No measured cleanup result for any other language was found.

## 1. Answer in brief

1. **The praised part of cleanup is achievable offline without a language model.** Report 03's dataset says the 464 cleanup-praise reviews are "nearly all praise for punctuation and filler-word removal". Punctuation and capitals come from the recogniser; fillers and repeated words come from delete-only rules. In the one published evaluation, rules fixed 95.5% of filler cases and 91.7% of stutter cases, returned every clean sentence unchanged and lost zero spoken words [primary] (section 3.1).
2. **The part rules cannot do is free-form self-correction, tone and restructuring.** The same rules scored 0% on self-corrections; small fine-tuned models scored 96–100% [primary].
3. **Small on-device models pay for that with damage to clean text.** With a guard, the two 0.6–0.8B models still changed up to 8% of sentences that needed no change, and lost or altered spoken words on both test sets [primary]. A second benchmark puts sub-500M models at 21–30% of a frontier model's score with 7–15% harmful outputs [primary·d].
4. **Every developer who measured or shipped this chose rules as the default and the model as opt-in.** useful-voice (recommendation: "Ship rules-only"), Transcripted ("Smarter cleanup" switch, "off by default"), SpeakoFlow (AI cleanup "Off by default") on desktop; VocaPhone on Android (rules on, grammar model off) [primary]. localflow recommends a cloud model in onboarding over its own local one (41/41 test cases against 32/41) [primary].
5. **Phone latency splits by device class.** A fine-tuned 0.6B model: about 0.45–0.93 s per dictation on a Snapdragon 8 Gen 3 CPU [primary·d], about 2–3 s on a Snapdragon 870 or Dimensity 8300 GPU [primary for the token speeds; own arithmetic for a 40-word take], and 4.5–8 s on a budget phone for 270M–1B models [search-extract]. Gemma 4 E2B is a 2.59 GB download that Google's own Gallery app gates to phones with 8 GB RAM or more [primary].
6. **Gemini Nano is not available to a keyboard.** ML Kit GenAI Rewriting called from an `InputMethodService` on a Galaxy S25 Ultra returned `BACKGROUND_USE_BLOCKED` in 13 ms [primary·d]. It cannot be the offline polish engine.
7. **No shipping Android product does Wispr-grade self-correction offline.** SwiftKey AI voice, Gboard Rambler's offline fallback and VocaPhone remove fillers and punctuate; the one offline LLM product reviewed (Google AI Edge Eloquent, iOS/macOS) was reported to add unrelated phrases [search-extract].
8. **Recommendation: first-run default = offline, rules-only cleanup, with the polish choice put in front of the user during onboarding.** Cloud polish is the recommended upgrade for Wispr-grade behaviour. On-device model polish is an opt-in beta, English only, enabled only after a device self-test. Section 6 gives the reasons and the conditions that would change this.
9. **Honest headline:** "AI dictation that works fully offline, with on-device clean-up" is supportable. "Offline AI rewrite", "fixes your corrections offline" or "Wispr-quality offline" are not (section 7).

## 2. What the earlier reports already say (not repeated here)

- Report 09 §6.1 makes Tier 1 "fully offline, no account" with deterministic text stages, and offers Gemma 4 E2B polish on flagships at +1.0–1.3 s. §8 lists questions 22 and 23 as open.
- Report 03 (executive summary point 3 and the accuracy section): in mobile store reviews clean-up is praised in 464 reviews at about 4.9★, and only about 26 reviews ask for their exact words. Dataset note: "Nearly all praise for punctuation and filler-word removal. The complaints want exact words or more control." About 20 of 7,007 mobile-store reviews ask for offline use.
- Report 07 §5.2–5.3 ranks offline as the most-repeated request across products and names "offline with AI cleanup" as the main unowned differentiator.
- Reports 01 and 02 document Wispr's Smart Formatting: filler, false-start and repetition removal; backtracking on cues ("scratch that", "actually", "no wait"); spoken punctuation; "new line" and "new paragraph"; automatic lists from "one… two…" or "first… second…"; numbers and units. It is always on in Android with no toggle.

**The two reports do not actually conflict** [inference]. Report 03 counts people who already chose a cloud product, so few of them ask for offline. Report 07 counts what people ask of the whole category. Both are satisfied by a product whose default is offline and whose cleanup covers what the 464 reviewers praise. The evidence below says that part is punctuation and filler removal, which does not need the cloud.

## 3. Evidence

### 3.1 Measured cleanup quality: rules against small models

#### (a) useful-voice: rules, S1-mini and SpeakoFlow Mini on 261 hand-written cases

Source: [`evals/results/2026-10-16-cleanup.md` at commit bb754d9](https://github.com/wasimjalali/useful-voice/blob/bb754d9/evals/results/2026-10-16-cleanup.md), from [PR #48](https://github.com/wasimjalali/useful-voice/pull/48) [primary]. Desktop app. English. Input was already punctuated by a cloud recogniser. The decision rule was fixed before the final runs: ship the model only if rules + model + guard loses no more spoken words than rules alone on both sets.

In-sample set: 188 cases, 88 of them clean. Held-out set: 73 cases, 38 clean, written before any run. Figures are in-sample / held-out.

| Variant | Restraint (clean text returned unchanged) | Edit accuracy | Spoken words lost | Guard reject rate |
|---|---|---|---|---|
| Do nothing | 100% / 100% | 1.0% / 0.0% | 0 / 0 | – |
| **Rules only** | **100% / 100%** | 48.0% / 31.4% | **0 / 0** | – |
| Rules + S1-mini | 72.7% / 84.2% | 92.0% / 85.7% | 9 / 4 | – |
| Rules + S1-mini + guard | 92.0% / 92.1% | 89.0% / 77.1% | 4 / 4 | 69.7% / 68.5% |
| Rules + SpeakoFlow Mini | 89.8% / 92.1% | 84.0% / 71.4% | 12 / 5 | – |
| Rules + SpeakoFlow Mini + guard | 96.6% / 100% | 85.0% / 68.6% | 3 / 0 | 77.7% / 78.1% |

Per group, in-sample (rules / + S1-mini + guard / + SpeakoFlow Mini + guard) [primary]:

| Group (cases) | Rules | + S1-mini + guard | + SpeakoFlow Mini + guard |
|---|---|---|---|
| Clean text (88) | 100% | 92.0% | 96.6% |
| Filler (22) | 95.5% | 95.5% | 100% |
| Stutter (12) | 91.7% | 91.7% | 91.7% |
| **Self-correction (24)** | **0.0%** | **95.8%** | **100%** |
| Spoken numbers, emails, times (14) | 0.0% | 71.4% | 21.4% |
| Email dictation (6) | 83.3% | 83.3% | 100% |
| Coding-agent prompts (16) | 56.2% | 81.2% | 81.2% |
| File mentions (6) | 33.3% | 100% | 100% |

What it shows:

- Verdict in the file: "**Ship rules-only. Keep S1-mini behind a hidden flag.**" [primary]
- The model adds nothing on fillers and stutters. All of its gain is self-correction and formatting [primary].
- The rules had no number formatter and no correction rule, so those two groups score 0% by construction. They hold 38 of the 100 in-sample edit cases [inference from the table]. Rules with a number formatter and cue-based corrections would score higher than 48%, by an amount nobody has measured [inference].
- The models are worse than deterministic formatting at numbers. SpeakoFlow Mini turned "room three oh four" into "room three and four" (missed by the guard and by the metric) and, unguarded, shortened "three point two million dollars" to "three million dollars" [primary].
- Model failures on clean text: "He said that that was" lost a "that"; "She had had enough" became "had enough"; unguarded S1-mini dropped "no" from "No, no, I did not say that." and rewrote "gonna" [primary].
- The guard rejects about 70–78% of model outputs. Most rejects are harmless: of S1-mini's 131 in-sample rejects, 124 had exactly the input's words, 4 dropped content, 2 dropped a negation and 1 changed a number [primary]. So on most dictations the model has nothing to add, and its compute is wasted unless takes are routed first [inference].
- Models: S1-mini Q4_K_M 484 MB; SpeakoFlow Mini 0.8B Q4_K_M 542 MB; llama.cpp, temperature 0 [primary].
- Desktop latency: S1-mini median 455–568 ms on a 4-vCPU Xeon (p95 669–4,200 ms), 168–196 ms on a 3-core M1 VM; SpeakoFlow Mini 753–800 ms and 268–361 ms. Peak memory about 1.0–1.6 GB depending on context size [primary].
- Status: the PR added the rules, the guard and the evaluation to the core library but had not yet wired them into the app ("shipped in this PR, not wired in") [primary]. It was reverted two days later as part of a general "take the complexity back out" rollback, not because of the evaluation [primary·d] ([PR #63](https://github.com/wasimjalali/useful-voice/pull/63)). So this is a measured recommendation, not a record of what users received.

#### (b) Transcripted: regex, Gemma 4 E2B, Apple's model and sub-500M models on 400 real dictations

Source: [PR #2722](https://github.com/r3dbars/transcripted/pull/2722), merged 2026-12-01 [primary·d for the numbers; primary for the router, prompt and guard source files]. macOS app. Scores are relative to a frontier cloud model ("Opus" = 100%), judged blind on 400 held-out real dictations. The PR does not name the hardware or the sub-500M models.

| Approach | Score against frontier | Harmful outputs | Speed |
|---|---|---|---|
| Regex rules only | 66% | 0.3% (another section of the PR says ~0.7%) | under 1 ms |
| Gemma 4 E2B (3.1 GB GGUF) + merge guard | 83%, 74% paste-ready | 2.5% | routed 22–55-word takes in 180–388 ms on a Mac |
| Apple FoundationModels (on-device) | 39% | 5.9% | 57–62 tok/s, p95 2.7 s |
| Sub-500M models | 21–30% | 7–15% (47–90% on takes over 100 words) | – |

Other findings in the PR [primary·d]:

- Always-on Gemma had 3.0–7.3% harm; routing only the takes that need it cut harm to about 1.6%.
- On takes under 8 words Gemma scored worse than regex and introduced harm.
- On 8–30-word takes regex captured about 75% of the frontier model's gain.
- About 56% of dictations paste immediately under the router.
- The model path is limited to Macs with 16 GiB or more and is skipped when the machine is hot, in Low Power Mode, or when the predicted decode time exceeds 1.5–1.8 s.
- The feature ships as a "Smarter cleanup" switch that is off by default. This one is confirmed in the commit message itself: "put the AI pass behind a Smarter cleanup switch, off by default" (commit 6a9d360f, 2026-12-01) [primary].

Read in source [primary] ([router](https://github.com/r3dbars/transcripted/blob/HEAD/Sources/Support/DictationSmartCleanupRouter.swift), [prompt](https://github.com/r3dbars/transcripted/blob/HEAD/Sources/Support/DictationSmartCleanupPrompt.swift), [merge guard](https://github.com/r3dbars/transcripted/blob/HEAD/Sources/Support/DictationSmartCleanupMergeGuard.swift), [rules](https://github.com/r3dbars/transcripted/blob/HEAD/Sources/Support/DictationSpokenCleanupRules.swift)):

- The model is used only for English takes of 8 words or more that are long (40+ words), contain a near-repeat (a repeated word pair within 2–7 words), or have an unpunctuated run of 18+ words.
- The prompt (paraphrased) asks for the smallest possible edits, forbids rewording, adding words or answering the dictation, asks for clean text back unchanged, and gives nine worked examples of spoken self-corrections.
- A guard aligns output to input and falls back to the rules text on empty output, refusal or chatter, excessive deletion or excessive expansion.
- The rules file covers filler "like" and "you know" with grammar-word checks, cut-off word starts, repeated phrases, spoken version numbers, a comma before "but", question marks on short question-shaped sentences and sentence capitals. "Every rule is a regular expression plus a short list of grammar words. No model and nothing learned at runtime."

#### (c) localflow: a 351 MB fine-tune against a cloud model

Source: [README](https://github.com/radiumcoders/localflow) [primary]. Desktop app.

| Cleanup | Under 30 words | 100+ words | Test cases passed | Memory |
|---|---|---|---|---|
| `localflow-clean` (Qwen3.5 0.8B fine-tune, English-only vocabulary, 351 MB), GPU | ~0.06 s | ~0.34 s | 32/41 | ~530 MB |
| Same, CPU only (desktop) | ~0.25 s | ~1.8 s | 32/41 | ~510 MB |
| Claude Haiku 5.5 (user's key) | ~1.0–1.3 s | ~2 s | 41/41 | – |

- On 142 held-out examples the local model matched the expected text exactly in 51% [primary].
- Onboarding recommends the cloud model; the local model takes over when the cloud cannot be reached [primary].
- If the model's answer is much longer, adds words or drops a stretch with no correction near it, the user gets "the transcript as heard" [primary].
- Cutting the vocabulary to English shrank the file to 351 MB [primary]. That is a route to a smaller phone download [inference].

#### (d) Other quality signals

- **SpeakoFlow Mini's own card** [search-extract]: Qwen3.5-0.8B LoRA, 833 MB, CPU median 2,509 ms per transcript; self-reported restraint 92.6%, edit accuracy 48.8%, content damage 10.7%. A do-nothing baseline scored 50.0% overall and four of seven tested systems scored below it. The card calls its evaluation "a demonstration… not a benchmark". The app's rules layer already handles fillers, punctuation, capitals and number formatting with no model.
- **S1-mini** (Superwhisper, August 2026) [search-extract]: Qwen3-0.6B fine-tune, 596M parameters, English only, 462–484 MB at Q4_K_M; works per segment, so a correction that spans a segment boundary is missed.
- **FluidVoice** [primary] ([README](https://github.com/altic-dev/FluidVoice)): Fluid 1.1 Ripple (~600 MB) and Splash (~750 MB) are "research previews, so review their changes before sending"; Ripple "can miss harder corrections that Splash catches". Apple Silicon only.
- **WMKeyboard** (Android keyboard) [primary] ([docs](https://github.com/wasi-master/wmkeyboard/blob/HEAD/docs/src/content/docs/tools/ai.mdx)): 350M models tend to pass an obvious grammar error through unchanged; a model of 1B or more "does better at the cost of speed and memory". The docs also say "There's no published speed benchmark".
- **DRES** disfluency benchmark on Switchboard [search-extract] ([arXiv 2509.20321](https://arxiv.org/abs/2509.20321); [repository](https://github.com/mariateleki/dres) README read [primary], results file not committed): small and base models under-delete, reasoning models over-delete fluent words, Qwen3-1.7B does worse than its smaller and larger siblings, and fine-tuning lifts a 3B model from the high 60s to above 90 F1 at a cost to generalisation.
- **Taggers** [search-extract]: "Meg v1", a 25.5 MB non-autoregressive edit tagger, reports 90.44% disfluency F1, 0.00% unnecessary edits on clean text and 1.87 ms on an Apple Silicon CPU (author's numbers, no phone result). Google's small-BERT disfluency tagger ([arXiv 2104.10769](https://arxiv.org/abs/2104.10769)) goes down to 1.3 MiB with latency measured on a Pixel 3a; the F1 table was not retrievable.
- **One reviewer's experience** [search-extract] ([personal blog, 2026](https://adamjones.me/blog/best-dictation-apps-2026/)): small local Gemma 4 models for cleanup were "worse than no cleanup", possibly a set-up fault.

### 3.2 Failure taxonomy (what a cleanup model does wrong)

Source: [dictation-from-scratch](https://github.com/DenisAmbrosov/dictation-from-scratch), commit 7ddd6cd, README and notebooks 04 and 05 [primary]. This is a macOS teaching project using a 27B cloud model. Its value is the taxonomy, which applies more strongly to smaller models.

| Failure | Example or description | Source |
|---|---|---|
| A prompt cannot enforce a constraint | "requests a constraint, it cannot enforce one" | README [primary] |
| Invents content | Added a clause the speaker never said | README [primary] |
| Launders a recogniser error | Turns a mis-hearing into fluent, plausible, wrong text | README [primary] |
| Answers the dictation | A dictated question gets an answer instead of a transcript. "Your own voice is a prompt injection" | README [primary] |
| Summarises | A 40-word dictation cut to 40% with the meaning inverted | README [primary] |
| Fabricates from the corrected-away word | Input "…move the meeting to Tuesday sorry Wednesday because uh John is out…" with Gmail tone context produced "John is unavailable on Tuesday" and a "[Your Name]" sign-off | notebook 04, committed output [primary] |
| Context leaks into output | App context supplied for tone appears in the text | README [primary] |
| Drops words from valid repetition | "that that", "had had", "No, no" | useful-voice [primary] |
| Corrupts numbers | "three oh four" → "three and four"; "three point two million" → "three million"; "root 2" → "1.5" | useful-voice, localflow [primary] |
| Loops or repeats list items | A 270M fine-tune "sometimes repeats list items or loops, so the app falls back to the raw transcript" | Hugging Face card [search-extract] |
| Thinks instead of answering | "Avoid 'thinking' models (e.g. Qwen3): they spend the 3 s budget reasoning" | [VoiceType](https://github.com/CurlyRishabh/VoiceType) [primary] |
| Misses the error entirely | 350M models pass a grammar error through | WMKeyboard [primary] |
| Over-deletes on long takes | Sub-500M models: 47–90% harm above 100 words | Transcripted [primary·d] |

Two side notes from the same project [primary]:

- The recogniser decides how much there is to clean. Whisper silently drops fillers; another cloud recogniser keeps them.
- The README and the committed notebook give different latency figures. The README says the strict prompt halves latency; in the notebook the strict prompt took 499 ms for 36 tokens against 354–417 ms for the naive prompt. The README says its figures came from "earlier, longer versions". Treat the latency figures as unverified.

The strict prompt in notebook 05 shows which rules a baseline needs [primary, paraphrased]: add nothing the speaker did not say, leave an unfinished sentence unfinished, do not rephrase, reorder or change tone, and keep all content. The transcript is delimited as data. Just Talk writes its own prompts from rules like these and reuses no project's text.

### 3.3 Phone speed, memory and size

| Model (file) | Phone / chip | Runtime and backend | Read tok/s | Write tok/s | First token | Memory | Source |
|---|---|---|---|---|---|---|---|
| S1-mini Q4_0, tied embeddings (325.6 MB, down from 462 MB) | OnePlus 13R, Snapdragon 8 Gen 3, 12 GB | llama.cpp CPU, 4 cores, context 768 | – | 55–80 | – | ~502 MB peak | [release notes](https://github.com/abotmaker/jarvoice-models/releases/tag/s1-mini-q4_0-tied-v1) [primary·d]; device confirmed in README [primary] |
| Qwen3-0.6B int4 (343 MB) | POCO F3, Snapdragon 870, 8 GB | LiteRT-LM 0.20.0, GPU | 648 | 33.2 | 0.43 s | – | [boar-app evidence](https://github.com/rferrari/boar-app/blob/main/docs/evidence/2026-11-28-litert-f3-x6/README.md) [primary] |
| Same | Xiaomi, Dimensity 8300, 12 GB | LiteRT-LM GPU | 348 | 24.2 | 0.78 s | – | same [primary] |
| Same | both phones | LiteRT-LM CPU, 6 threads | ~57 | 6.1–7.1 | – | – | same [primary] |
| Qwen3-1.7B int4 (977 MB) | POCO F3 / Xiaomi | LiteRT-LM GPU | 229 / 119 | 16.1 / 12.3 | 1.2 s / 2.25 s | – | same [primary] |
| LFM2.5-230M int4 (178 MB) | POCO F3 / Xiaomi | LiteRT-LM | – | – | whole small task 0.42–0.56 s / 0.73–1.08 s | – | same [primary] |
| Gemma 3 1B q4, Qualcomm NPU build (690 MB) | Galaxy S24, Snapdragon 8 Gen 3 | LiteRT-LM NPU | – | 77.8–82.3 | 37 ms native, 152 ms via API | – | [llamadart #513](https://github.com/leehack/llamadart/issues/513) [primary·d] |
| Gemma 3 1B int4 | Pixel 9 Pro XL, Tensor G4 | NPU | 626 | 19.2–19.5 | ~235 ms | – | [pixel-tensor-npu PR #1](https://github.com/xThr45hx-npu/pixel-tensor-npu/pull/1) [primary·d] |
| Gemma 3 1B | Galaxy S24 Ultra | LiteRT GPU | – | ~133 | ~0.5 s | – | model card [search-extract] |
| 270M function-calling variant (288 MB) | Galaxy S25 Ultra | LiteRT CPU, 4 threads | ~1,718 | 125.9 | 0.3 s | 551 MB peak | model card [search-extract] |
| LFM2-350M Q4_0 | Galaxy S25, Snapdragon 8 Elite | llama.cpp CPU | 1,067 | 194.1 | – | – | [arXiv 2511.23404](https://arxiv.org/abs/2511.23404) [search-extract] |
| Qwen3 0.6B Q6_K | Galaxy A05s, Snapdragon 680 | llama.cpp CPU | – | 11.0–14.8 | – | – | community benchmark [search-extract] |
| Gemma 3 270M fine-tune, int8 | Moto G Power 5G 2024 | LiteRT-LM CPU | – | – | **~4.5 s per message** | – | Hugging Face model card (CKaffeVoice) [search-extract] |
| Gemma 3 1B sibling of the above | same | same | – | – | **6–8 s per message** | – | same [search-extract] |
| Gemma 4 E2B (2.59 GB) | Galaxy S26 Ultra | LiteRT-LM GPU / CPU | 3,808 / 557 | 52.1 / 46.9 | 0.3 s / 1.8 s | 676 MB / 1,733 MB | report 09 §4.3 |
| Gemma 4 E2B | Galaxy A35 | – | – | 5–7 | – | – | report 09 §4.3 |

**Per-dictation times actually reported**

- S1-mini on the OnePlus 13R: 452–709 ms for short and self-correcting dictations (17–30 output tokens), 576–927 ms for email and bullet-list formatting, 2.88 s for a ~120-word dictation. The author used prompt-lookup speculative decoding, which helps because cleanup output mostly copies the input. No quality evaluation was published [primary·d].
- Qwen3-0.6B on the two mid-range phones, running two short helper tasks in a chat app (suggesting follow-ups, picking a tool; not dictation cleanup): 1.7–1.85 s on the Snapdragon 870 and about 3.1 s on the Dimensity 8300. The 230M model took 0.42–0.56 s and 0.73–1.08 s, but got fewer tool choices right (11–15 of 22 against 19 of 22) [primary] (boar-app).
- An Android keyboard pull request claims 0.3–1 s per clean-up plus 1–2 s first load on a Galaxy S25 with S1-mini, but the same PR also says "Not yet tested on a phone" [primary·d] ([gillspeak PR #23](https://github.com/hkgill/gillspeak/pull/23)). Treat as unverified.

**What that means for a 40-word dictation** (about 55 output tokens) [inference]:

| Device class | Example | Fine-tuned 0.6B model | Gemma 3 1B | Gemma 4 E2B |
|---|---|---|---|---|
| Flagship 2024 or newer, 12 GB | Snapdragon 8 Gen 3 / 8 Elite | 0.5–0.9 s (CPU, measured) | ~0.8 s (Qualcomm NPU) | 1.0–1.4 s (GPU) |
| Pixel flagship | Tensor G4 | not measured | ~3 s (NPU or CPU, ~19 tok/s) | not measured |
| Mid-range 2021–2024, 8–12 GB | Snapdragon 870, Dimensity 8300 | 2–3 s (GPU; matches the 1.7–3.1 s measured for other short tasks); 13 s or more on LiteRT CPU | slower | not viable |
| Budget | Moto G Power 5G 2024, Galaxy A-series | 4.5 s for a 270M model | 6–8 s | ~9 s or more |

For scale: Wispr's whole published budget from end of speech to formatted text is 700 ms, of which the LLM gets under 200 ms (report 05). On a flagship, on-device polish alone uses about that whole budget. On a mid-range phone it uses three to four times that [inference].

**Sizes** [primary], except the Gemma 4 E2B GGUF figure [primary·d]:

| Model | LiteRT-LM file | GGUF |
|---|---|---|
| SmolLM2 135M | 143 MB | – |
| LFM2.5-230M | 178 MB | – |
| Gemma 3 270M | 289–304 MB | 292 MB |
| LFM2.5 350M | – | 379 MB |
| Qwen3 0.6B | 343–347 MB | 639 MB (S1-mini fine-tune: 325.6–484 MB) |
| Gemma 3 1B | 584 MB (Qualcomm NPU build 689–690 MB) | 806 MB |
| Qwen 2.5 1.5B | 1.6 GB | – |
| Gemma 4 E2B | **2.59 GB** | 3.1 GB |
| Gemma 4 E4B | 3.66 GB | – |

Sources: [WMKeyboard catalogue](https://github.com/wasi-master/wmkeyboard/blob/HEAD/docs/src/content/docs/tools/ai.mdx), boar-app evidence, [Google AI Edge Gallery allowlist 1_0_25 at commit 8f9a716](https://github.com/google-ai-edge/gallery/blob/8f9a716bf518fd67a0dc288293e71fbc55cdb625/model_allowlists/1_0_25.json).

Report 09 §6.5 left Gemma 4 E2B's size as "multi-GB (exact size not captured)". It is 2,588,147,712 bytes in the Gallery allowlist [primary].

**Google's own RAM gates** in the Gallery allowlist [primary]: Gemma 3 270M variants and Gemma 3 1B need 6 GB; Gemma 4 E2B needs 8 GB; Gemma 4 E4B needs 12 GB.

**Battery** [search-extract]: Google's only public figure is 0.75% of a Pixel 9 Pro battery for 25 conversations with the 270M model at int4, of unspecified length. No energy figure for dictation cleanup was found.

### 3.4 Runtime reliability on phones

| Problem | Evidence |
|---|---|
| Speed swings five-fold between sessions | Qwen3-1.7B on the Dimensity 8300 phone ranged 2.9–15.3 tok/s, cause unknown [primary] (boar-app) |
| Throttling under sustained load | Galaxy S24 Ultra and iPhone 16 Pro could not sustain a 1.5B model; the iPhone lost nearly half its throughput within two runs [search-extract] ([arXiv 2603.23640](https://arxiv.org/abs/2603.23640)) |
| GPU backend emits garbage | Gemma 3 270M outputs endless `<pad>` on GPU (Pixel 8a, Galaxy S26, macOS); CPU is fine; open since August 2026 [primary·d] ([LiteRT-LM #3280](https://github.com/google-ai-edge/LiteRT-LM/issues/3280)) |
| Quantised conversion breaks the model | An int4 conversion produced 32 repeated "7" characters; the 8-bit file passed [primary·d] (llamadart #513) |
| Upstream files change under you | On 14 December 2026 the Gemma 4 files on Hugging Face were replaced with builds for a newer runtime, breaking loads; the fix is pinned commits and SHA-256 checks [primary] (WMKeyboard docs) |
| Memory pressure | With a chat model and a 0.6B model loaded, an 8 GB phone had 0.07–0.29 GB free [primary] (boar-app) |
| NPU builds are per chipset | File names carry the chip (`sm8650`, `sm8750`); the Qualcomm runtime adds a 75 MB library [primary·d] ([WMKeyboard #804](https://github.com/wasi-master/wmkeyboard/issues/804)) |
| Long tail latency | Desktop p95 up to 4.2 s and single requests of 9.9–19.1 s on a busy VM [primary] (useful-voice) |
| Licence strings | S1-mini is Apache-2.0 with a naming term; LFM models use a revenue-capped open licence; VoiceInk Refine is limited to its own app [primary / search-extract] |

### 3.5 What shipping products do offline

| Product | Offline behaviour | Evidence |
|---|---|---|
| **SwiftKey "AI voice"** (beta 9.13.16.4, English only) | 152–163 MB download. Removes "um" and "ah", punctuates. No live preview, no rewrite, no tone, no voice-edit commands. In one comparison it "mostly transcribed the words as spoken, including the correction" when the speaker changed plan mid-sentence, while Rambler resolved it. No accuracy measurement exists. | [Android Authority](https://www.androidauthority.com/swiftkey-ai-voice-mode-3709656/), [9to5Google](https://9to5google.com/2026/09/15/swiftkey-ai-voice-pixel-11-rambler-copy-android/) and a secondary comparison [search-extract] |
| **Gboard Rambler, offline fallback** | Rambler itself is cloud with a usage limit. After the limit or offline it becomes "effectively the offline voice typing seen on previous Pixel phones". Google's help page says "Basic cleanup, punctuation, and capitalization remain active". One hands-on: the offline engine "is good at cutting filler, but everything else gets typed out literally". No source says the fallback uses Gemini Nano. | [Android Authority](https://www.androidauthority.com/gboard-rambler-usage-limit-3699660/), [Gboard help](https://support.google.com/gboard/answer/17468539?hl=en) [search-extract] |
| **Google AI Edge Eloquent** (iOS and macOS only) | Gemma-based, fully offline. Reviewer: the offline model "added phrases completely unrelated" a couple of times and ignored new-line and dash commands more often than Wispr, though it "works decently well given how lightweight it is". Another outlet was positive. | [Android Authority comparison](https://www.androidauthority.com/google-ai-edge-eloquent-vs-wispr-flow-3678620/) [search-extract] |
| **Nothing Essential Voice** | Not offline: text is generated on a server. Anecdotal praise only. | [Android Authority](https://www.androidauthority.com/nothing-essential-voice-3660276/) [search-extract] |
| **Samsung "Refine Voice Input"** (leak, One UI 9.5) | Cleans fillers and hesitations after the user stops speaking. Sources disagree on whether it runs on the device. | [SamMobile](https://sammobile.com/news/samsung-keyboard-gboard-rambler-feature-one-ui-9-5) [search-extract] |
| **FUTO Voice Input / Keyboard** | No filler removal or LLM cleanup found in the README or in search. | [README](https://github.com/futo-org/voice-input) [primary] |
| **Dictate Keyboard** | On-device transcription and translation only. Rewording goes to cloud providers, Ollama or a self-hosted server. | [README](https://github.com/DevEmperor/Dictate) [primary] |

**Pattern** [inference]: every shipping offline product stops at filler removal plus punctuation. That matches what rules and the recogniser can do, and it is the level the big vendors judged safe to ship without a network.

### 3.6 Apps that attempt on-device polish (Android unless marked)

| App | What it does | Status | Source |
|---|---|---|---|
| **VocaPhone** (F-Droid) | Speech clean-up is on by default: hesitation sounds, false starts and repeated words are dropped and missing punctuation is filled in, on the phone, "with no model and no network call". Optional English grammar fix with "a 28 MB on-device model", off by default, which "can occasionally change a sentence that was already right". | Shipping | [README](https://github.com/VocaHQ/vocaphone) [primary] |
| **VoiceType** | Stage 1 rules in Kotlin: fillers, standalone "like" and "you know", **self-corrections by rule ("at 5 no wait 6", "Monday I mean Tuesday")**, spoken commands. Stage 2 optional LiteRT-LM polish (Gemma 3 1B int4 recommended) with a hard 3 s timeout and a guard that "rejects translated, answered, invented or truncated output". | "Not yet run on a real phone." | [README](https://github.com/CurlyRishabh/VoiceType) [primary] |
| **SpeakoFlow** | "Dictation already removes filler words on every recording. AI cleanup goes further". AI cleanup is "Off by default"; the model is "a 795 MB download" and "handles English"; 10 s timeout; fails soft to raw text; history keeps both versions; model unloads after 15 minutes. | Shipping on Windows, macOS and Linux only; listed because its cleanup model is the one other projects reuse | [docs](https://github.com/AbhishekBarali/SpeakoFlow/blob/HEAD/docs-site/writing/ai-cleanup.mdx) [primary] |
| **Jarvoice** | S1-mini as an on-device cleanup model on Android with the speed figures in 3.3. | Self-reported, no quality data | release notes [primary·d] |
| **gillspeak** | S1-mini on CPU; dictations over about 3,500 characters keep the rules text; failed validation, cut-off or empty output falls back to rules; model released after 10 idle minutes. | Open PR, untested on a phone | PR #23 [primary·d] |
| **CKaffeVoice** | Gemma 3 270M fine-tuned on 2,624 synthetic pairs; validator pass 92–95% (1B sibling 99%); 4.5 s and 6–8 s per message on a budget phone; "Condensed" mode sometimes drops items from long rambles. | Self-reported | Hugging Face card [search-extract] |
| **WMKeyboard** | Catalogue of LiteRT-LM and GGUF models for "Fix grammar"; uses a rule-based checker for offline grammar. | Shipping | docs [primary] |
| **denyut** | Proposal for a 237 MB 2-bit 270M polisher. "Nothing here is measured on the phone." | Proposal | [issue #24](https://github.com/irvan-putra/denyut/issues/24) [primary·d] |
| **Sasayaki**, **phone-whisper** | Cleanup through a server or an OpenAI-compatible endpoint, not on the phone. Sasayaki has a `PostProcessingBenchmark` that checks self-corrections and language preservation in five languages; no results published. | Shipping | READMEs [primary] |

**No Android app was found with a published quality evaluation of on-device polish on a phone.** [primary for the absence in the repositories read; inference that none exists]

### 3.7 Gemini Nano through ML Kit GenAI: not callable from a keyboard

- The Proofreading API has an input type for voice: `ProofreaderOptions.InputType.VOICE`, next to `KEYBOARD`. Languages in the sample: English, Japanese, German, French, Italian, Spanish, Korean [primary] ([ProofreadingActivity.kt](https://github.com/googlesamples/mlkit/blob/master/android/genai/app/src/main/java/com/google/mlkit/genai/demo/kotlin/ProofreadingActivity.kt)). So Google designed it for dictation clean-up inside an app's own screen.
- **Measured from an input method** [primary·d] ([WMKeyboard #804](https://github.com/wasi-master/wmkeyboard/issues/804), closed 2026-10-20): on a Galaxy S25 Ultra with Android 16, ML Kit GenAI Rewriting called from the keyboard's `InputMethodService` failed with `BACKGROUND_USE_BLOCKED` (code 30) after 13 ms, with the keyboard visible over another app. "The visible keyboard counts as background." The same call from the app's own settings screen worked. "The block comes back in milliseconds… so retrying will not help." Bringing up an activity was rejected because it would take focus and close the keyboard.
- A second report [primary·d] ([mlkit #1069](https://github.com/googlesamples/mlkit/issues/1069), open, no reply from Google): AICore refuses inference when the app has no resumed activity (Pixel 10 Pro XL, Android 17). `checkStatus()` still succeeds in the background, so a feature check does not reveal the block.
- Google's overview page, as digested in a [GitHub-hosted notes repository](https://github.com/brentmercado/android-on-device-ai/blob/main/wiki/sources/2026-04-30-ml-kit-genai-overview.md) [primary for the notes file; it is a third party's reading of Google's page]: "GenAI API inference is permitted only when the app is the top foreground application." Three error codes: `BUSY` (short-period rate limit; back off), `PER_APP_BATTERY_USE_QUOTA_EXCEEDED` (long-duration quota) and `BACKGROUND_USE_BLOCKED`. No numeric quota is published.
- **Accessibility service or overlay bubble: not tested by anyone found.** Neither is a resumed activity, so the same block is expected [inference].

**Consequence** [inference]: Gemini Nano can polish text only inside Just Talk's own activities (a scratchpad, the history screen, a full-screen compose view). It cannot be the engine behind the keyboard or the bubble. This answers report 09's question 22 for input methods.

### 3.8 Punctuation, casing and number formatting per language

- **sherpa-onnx ships two punctuation models** [primary] ([docs](https://github.com/k2-fsa/sherpa/blob/master/docs/source/onnx/punctuation/pretrained_models.rst)):
  - English: a CNN-BiLSTM that adds punctuation and casing, 7.1 MB int8 (28 MB float). Example: "how are you i am fine thank you" → "How are you? I am fine. Thank you."
  - Chinese + English: CT-Transformer, 72 MB int8 (281 MB float). It emits full-width Chinese punctuation even on English text.
  - No other languages. No separate truecasing model.
- **Number formatting in sherpa-onnx** [primary]: a `rule_fsts` option loads finite-state rules at recognition time. The only published rule file is for Chinese numbers (25 KB).
- **Grammar sources for other languages** [primary]: [WeTextProcessing](https://github.com/wenet-e2e/WeTextProcessing) (Apache-2.0) has normalisation and inverse-normalisation grammars for 19 languages in the repository, plus Hindi–English and Spanish–English code-mixed inverse normalisation; its published package includes only Chinese, English and Japanese. [NeMo-text-processing](https://github.com/NVIDIA/NeMo-text-processing) is Apache-2.0, built on the same toolkit. Compiling those grammars to rule files that sherpa-onnx can load is plausible but was not verified [inference].
- **The recogniser can do this itself.** An Android bundle of a Parakeet-class model fine-tuned for "Clean Mode" emits `$25,000`, `3:30 p.m.`, punctuation and capitals directly, at 250 ms for 4 s of speech on a Snapdragon 8 Gen 3 CPU and 60 ms on its NPU [primary] ([jarvoice-models README](https://github.com/abotmaker/jarvoice-models)). Whether that mode also drops fillers was not verified. Google's Gallery app now lists a 615 MB Parakeet TDT 0.6B build for LiteRT-LM [primary].

## 4. Table: approach × quality evidence × latency × size × device class

"Added latency" is on top of speech recognition. "Device class": **Any** = every phone that can run the recogniser; **Mid** = 2021–2024 mid-range with 8 GB; **Flagship** = Snapdragon 8 Gen 3 class or newer with 12 GB.

| # | Approach | Quality evidence | Added latency | Download / memory | Device class | Verdict |
|---|---|---|---|---|---|---|
| 1 | **Delete-only rules**: hesitation sounds, repeated function words, spoken punctuation and commands, sentence capitals | Fillers 95.5%, stutters 91.7%, restraint 100%, 0 words lost [primary]. Regex-only = 66% of a frontier model, 0.3–0.7% harm [primary·d]. Shipped on by default by VocaPhone, SwiftKey, Rambler offline. | Under 1 ms to 10 ms | None | Any | **Default, always on** |
| 2 | **Rule or finite-state number formatting** (numbers, times, money, emails) | No accuracy figure found. Small LLMs are worse here: 21–71% and they corrupt numbers [primary]. SpeakoFlow does it by rule [search-extract]. | Milliseconds | Kilobytes to a few MB per language | Any | **Default; never give numbers to a small LLM** |
| 3 | **Cue-based correction and list rules** ("scratch that", "no wait 6", "I mean Tuesday"; "one… two… three") | Implemented in VoiceType, untested [primary]. Wispr's own spec is cue-based and conservative (report 01). Free-form self-correction by rules: 0% [primary]. | Milliseconds | None | Any | **Default for explicit cues only**; needs Just Talk's own test set |
| 4 | **Recogniser-native formatting** (punctuation, capitals, numbers from the speech model) | "100% identical" formatting after quantisation in one bundle [primary]; Whisper drops fillers itself [primary]. | 0 | Part of the recogniser (486–615 MB) | Any that runs the recogniser | **Prefer a recogniser that does this** |
| 5 | **Punctuation and casing tagger** | Example outputs only; English and Chinese only [primary]. | Not measured on a phone; small model | 7.1 MB (English), 72 MB (Chinese + English) | Any | Only for a streaming recogniser that emits no punctuation |
| 6 | **Disfluency edit tagger** (deletes only; cannot invent words) | 90.44% F1, 0.00% unnecessary edits (author-reported, desktop); Google small-BERT measured on a Pixel 3a [search-extract]. | ~2 ms on a laptop CPU; phone figure not captured | 1.3–25.5 MB | Any | **Most promising unshipped option**; no ready, licensed Android model was found |
| 7 | **Sub-500M LLM** (Gemma 3 270M, LFM2.5 230–350M, SmolLM2), including fine-tunes | 21–30% of frontier, 7–15% harm [primary·d]; misses non-spelling errors [primary]; loops [search-extract]; 92–95% validator pass for one fine-tune [search-extract]. | 0.4–1.1 s on mid-range for a small task [primary]; 4.5 s on a budget phone [search-extract]; ~0.75 s on a flagship [inference] | 143–380 MB; ~0.5 GB RAM | Mid and up for speed, but quality is the limit | **Do not ship as polish** |
| 8 | **Fine-tuned 0.6–0.8B cleanup LLM** (S1-mini, SpeakoFlow Mini, localflow-clean) + rules + guard | Self-correction 96–100%; edit accuracy 69–89%; restraint 92–100%; still loses words; guard rejects ~70–78% [primary]. 32/41 against a cloud model's 41/41 [primary]. English only. | 0.45–0.93 s flagship CPU [primary·d]; 2–3 s mid-range GPU [primary + inference]; 13 s or more on mid-range LiteRT CPU [inference] | 325–540 MB; ~0.5 GB RAM | **Flagship only** for acceptable latency | **Opt-in beta**, selectively routed |
| 9 | **Gemma 3 1B** general model + guard | "Does better" than 350M at grammar [primary]; no cleanup benchmark. | ~0.8 s on Qualcomm NPU [inference from primary·d]; ~3 s on Tensor G4; 6–8 s budget [search-extract] | 584–690 MB; 6 GB RAM gate [primary] | Flagship (Qualcomm NPU builds are per chip) | Opt-in alternative; unproven quality |
| 10 | **Gemma 4 E2B** general model + guard + routing | 83% of frontier, 74% paste-ready, 2.5% harm (1.6% with routing) on a Mac [primary·d]. | 1.0–1.4 s on S26 Ultra GPU; ~3 s on its CPU; ~9 s or more on Galaxy A35 [inference from report 09] | **2.59 GB**; 8 GB RAM gate [primary] | Flagship with 12 GB | Opt-in for enthusiasts; the size rules it out as a default |
| 11 | **Gemini Nano via ML Kit GenAI** (Proofreading with `InputType.VOICE`, Rewriting) | No dictation benchmark. 7 languages. Input under 256 tokens (report 09). | Not measured | 0 (system model) | AICore phones only | **Blocked from a keyboard** [primary·d]; usable only inside Just Talk's own screens |
| 12 | **Cloud LLM cleanup with offline fallback** (hybrid) | Reference level: frontier = 100% [primary·d]; 41/41 [primary]. Still fabricates when given tone context [primary]. | 0.35–0.5 s for a fast hosted model [primary]; 1.0–1.3 s for one mid-tier API [primary]; Wispr budgets under 200 ms plus 200 ms network (report 05) | None | Any, needs network and a key or account | **Recommended upgrade, offered in onboarding** |

## 5. Wispr's Smart Formatting, split by what each behaviour needs

| Behaviour (reports 01, 02) | Deterministic rules | Small tagger | LLM | Notes and evidence |
|---|---|---|---|---|
| Remove hesitation sounds ("um", "uh", "er", "hmm") | **Yes** | – | – | 95.5% by rules, with guards for "uh huh" and for fillers that are being mentioned [primary] |
| Remove repeated words and stutters | **Yes**, for a closed list of function words | Better | – | 91.7% by rules. Never collapse numbers or "that that", "had had", "no, no" [primary] |
| Remove "like", "you know", "so", "I mean", "well" used as fillers | Partly, with grammar-word checks [primary] | **Yes** | – | Meaning depends on context. Wispr's documentation notes that a meaningful leading "so" can be dropped (report 01) |
| False starts with no cue ("I went to the, I drove to the store") | Only cut-off word fragments | **Yes** (this is the classic tagging task) | Yes | A tagger can only delete, so it cannot invent text [inference] |
| Spoken punctuation ("comma", "period", "question mark") | **Yes** | – | – | Ambiguity ("period" as a noun) is handled by position rules, for example only at the end of a line in VoiceType [primary] |
| "New line", "new paragraph" | **Yes** | – | – | Wispr applies these even with Smart Formatting off (report 02), which suggests rules there too [inference] |
| Automatic punctuation and capitals | From the recogniser, or rules for sentence starts and short questions | **Yes** (7.1 MB, English) | – | Most current recognisers already emit both [primary] |
| Numbers, units, times, money, emails | **Yes** (finite-state rules, or the recogniser) | – | **No**: small models corrupt numbers | [primary] |
| Lists from "one… two… three" or "first… second… third" | **Yes**, when two or three markers appear in order [inference] | – | Needed for lists with no cue words | No measured evidence for rule-based lists. "First" is often not a list marker; Wispr sometimes drops list words (report 04) |
| Backtracking on an explicit cue with a like-for-like replacement ("5 pm, no actually 6 pm"; "Monday I mean Tuesday"; "scratch that") | **Yes**, conservatively: same type on both sides, or delete back to the last sentence break for "scratch that" | Yes | Yes | Wispr's own rule is conservative: a cue alone is not enough, and ambiguous cases keep both versions (report 01) |
| Free-form self-correction ("Tuesday sorry Wednesday because…"; restated clauses; corrections that change sentence structure) | **No** (0%) | Partly, when the fix is a pure deletion | **Yes** (96–100% with a fine-tuned 0.6–0.8B model) | The single largest gap between rules and models [primary] |
| Grammar repair | Rule-based checker for common errors | 28 MB grammar model (VocaPhone) | **Yes**, 1B or larger | 350M models miss it [primary] |
| Tone and styles (Formal, Casual, Excited), per app | Only punctuation-level style (drop the final period, lower-case) | – | **Yes** | Tone context is also where the fabricated "John is unavailable on Tuesday" came from [primary] |
| Paragraphing by topic, email layout, headings, rewording for clarity | No | No | **Yes** | Wispr's "Medium" level; reviewers' "it changed my meaning" complaints concern this kind of edit (report 03) |
| Fixing misheard names from screen context | Dictionary and replacement rules | – | **Yes** | |

**Summary** [inference]: of the behaviours Wispr documents, fillers, repeats, spoken punctuation, line commands, numbers, cue-driven lists and cue-driven like-for-like corrections are deterministic. Context-dependent fillers, uncued false starts and deletion-only corrections fit a small tagger. Free-form self-correction, grammar, tone and restructuring need a language model.

## 6. Recommendation for the first-run default

**Make the first-run default offline, rules-only cleanup, and put the polish choice in front of the user during onboarding. Do not make "offline + small model" the default. Do not make hybrid cloud cleanup the silent default.**

In full:

| Tier | What runs | When |
|---|---|---|
| **Default (every phone, no account, no network)** | Recogniser with native punctuation and capitals → delete-only filler and repeat rules → spoken commands → number formatting → cue-based corrections and lists | Always. Under 10 ms added. |
| **Recommended upgrade, offered on one onboarding screen** | Cloud polish with the user's key or a Just Talk account. Falls back to the default tier offline or on timeout. | Opt-in, one tap. |
| **Beta upgrade, offered only after a device self-test passes** | A fine-tuned 0.6–0.8B model on the phone, routed only to takes that need it, guarded, time-boxed. English only. | Opt-in. Flagship-class phones. |

**Why not "offline + small model" as the default**

1. It loses words on text that needed no change, even with a guard, in the only two evaluations that measured it [primary; primary·d].
2. Latency is acceptable only on flagship chips. On a Snapdragon 870 or Dimensity 8300 it is 2–3 s, and on budget phones 4.5–8 s (section 3.3).
3. It adds a 325–540 MB download on top of a 486–615 MB recogniser, before the user has seen the product work [inference from sizes].
4. It is English only. The default must work in every language the recogniser supports.
5. Phone runtimes are not yet dependable: garbage output on GPU, broken quantised files, five-fold speed swings, upstream files replaced without notice (section 3.4).
6. No phone-side quality evaluation exists for any of these models.
7. Four independent developers who measured or shipped this chose rules by default and the model as opt-in (section 1, point 4).

**Why not hybrid as the default**

1. It breaks the first-run promise of no account and no network (report 09 §6.1), which answers three of the top complaints: privacy, cloud dependence, account required (report 03).
2. The behaviour most reviewers praise does not need it (report 03's dataset note).
3. Cloud cleanup has its own failure modes: fabricated content with tone context [primary], and Wispr's own release note about a clean-up setting that was "too aggressive for some users" (report 03).
4. Offline is the most-repeated request across the category (report 07).

**Why hybrid must still be one tap away**

1. Free-form self-correction is the one praised Wispr behaviour that rules score 0% on [primary]. Report 03 lists "removes filler and self-corrections" among the things people love.
2. A cloud model is the only option that is both fast and accurate on every phone: 41/41 against 32/41 for a local fine-tune [primary].
3. Users who switch from Wispr will test "at 2… actually 3" in the first minute [inference]. The cue-based rule covers that exact phrasing; anything less tidy needs a model.

**What would change this recommendation**

- A Just Talk evaluation on real phones where a guarded model loses no more spoken words than rules on clean text and the 90th-percentile added latency stays under about 1 s on the median supported phone. Then on-device polish can become the default on phones that pass the self-test.
- A licensed edit tagger of a few tens of MB with measured phone results. That could be added to the default tier, because it can only delete.
- Google allowing AICore inference from input methods.
- A fine-tuned cleanup model that covers more than English.

## 7. Wording the product can honestly use for the offline tier

**Supportable claims**

| Claim | Basis |
|---|---|
| "Works fully offline. No account. Your voice never leaves your phone." | Tier design (report 09) |
| "AI dictation that works offline" | The recogniser is a neural model; the claim is about dictation, not about rewriting |
| "On-device clean-up: removes ums and repeated words, adds punctuation and capitals, formats numbers and times, and follows spoken commands like 'new line' and 'scratch that'." | Section 5, deterministic column |
| "Clean-up never adds a word you did not say." | True by construction for delete-and-format rules [inference]. Keep it only if every rule is delete-only or a fixed format conversion |
| "You can always see and restore exactly what you said." | Raw transcript kept (report 09 guard-rails) |

**Claims to avoid for the offline tier**

| Avoid | Why |
|---|---|
| "Offline AI cleanup", "AI rewrite", "AI polish" without qualification | The default offline tier has no language model |
| "Understands when you change your mind" or "fixes self-corrections" | Rules score 0% on free-form corrections; only explicit cues are handled |
| "Same quality as Wispr Flow, offline" | No evidence; best local fine-tune passed 32/41 where a cloud model passed 41/41 |
| "Adapts your tone to each app" offline | Needs a language model |
| "Works in N languages" for clean-up | Rules, number formatting and every cleanup model found are per language; evidence is English only |
| Any accuracy percentage | No Just Talk measurement exists yet |

**Suggested strings**

- Tier name: **Tidy** (default) / **Polish** (upgrade).
- Tidy, one line: "Removes ums and repeats, punctuates, formats numbers. On your phone. Never rewrites you."
- Onboarding choice screen: "Tidy is on and works offline. Want more? Polish also resolves spoken corrections ('at two… actually three'), fixes grammar and matches your tone."
  - "Cloud Polish — fastest and most accurate. Sends the text of your dictation to [provider]. Falls back to Tidy when you are offline."
  - "On-device Polish (beta, English) — runs on this phone, [size] download. Your phone scored [n] s in the speed check. If a result looks unsafe, you get the Tidy text instead."
- When the on-device option is hidden: "On-device Polish needs a faster phone. Tidy and Cloud Polish work on this one."
- Headline for the differentiator in report 07: "Offline by default. Polish when you want it, on your phone or in the cloud." This is honest. "Offline with AI cleanup" as a flat claim is honest only for phones that pass the self-test and only in English.

## 8. Design implications for Just Talk

1. **Keep report 09's Tier 1 default, and widen what "rules" means.** Add three rule families beyond fillers: number formatting, cue-based corrections ("scratch that", "no wait", "I mean", "actually" with a like-for-like replacement) and cue-based lists. These close the most visible gap with Wispr at zero latency.
2. **Make the rules delete-only or fixed-format, and idempotent.** Follow patterns that others have tested: a closed list of function words for repeat collapse; never touch numbers, "that that", "had had", "no, no", "uh huh"; never collapse across a line break; leave URLs, paths and file names alone [primary] (useful-voice, Transcripted).
3. **Choose a recogniser that already emits punctuation, capitals and formatted numbers.** That removes the need for a punctuation model in most languages and makes offline output look "cleaned" for free. Ship the 7.1 MB English punctuation model only for a streaming recogniser that has none.
4. **Never send numbers, negations or names through a small model unprotected.** Format numbers by rule before the model, and reject any model output that changes, drops or invents a number or a negation [primary] (useful-voice guard list).
5. **Route, do not run always.** Send a take to a model only when it is long, has a near-repeat or correction cue that rules did not resolve, or has a long unpunctuated run. Skip takes under 8 words. In one benchmark this cut harm from 3.0–7.3% to about 1.6% and let about 56% of dictations paste instantly [primary·d].
6. **Guard and fall back.** Checks to include: empty output, thinking tags, wrappers or chatter, length ratio, changed numbers, dropped or invented negation, share of content words dropped or added, reordering, with an exemption for a short correction span. On any failure insert the Tidy text. Keep raw, Tidy and Polish versions in history.
7. **Time-box on-device polish and gate it by a self-test.** Run a short check at opt-in (load time, tokens per second, free memory) and enable only above a threshold [inference]. Skip the model when the phone is hot, in battery saver or short of memory. Unload after idle. Suggested hard timeout: 1.5 s, then insert Tidy [inference; Transcripted uses 1.5–1.8 s, VoiceType 3 s, SpeakoFlow 10 s].
8. **Prefer the llama.cpp CPU path for a fine-tuned 0.6B model on flagships; do not depend on the GPU backend.** The only sub-second phone measurement used CPU with speculative decoding [primary·d]; the GPU backend has an open garbage-output bug for the 270M model [primary·d]. Avoid "thinking" variants or disable thinking.
9. **Pin model files by commit and SHA-256 and host a mirror.** Upstream files were replaced without notice in December 2026 [primary].
10. **Do not plan on Gemini Nano for the keyboard or bubble.** Offer it only inside Just Talk's own screens (scratchpad, history "Polish this" action), using Proofreading with the voice input type, and handle `BUSY`, quota and background-blocked errors by falling back to Tidy.
11. **Consider a tagger as the medium-term default upgrade.** A delete-only edit tagger of 1–30 MB would add context-dependent fillers, uncued false starts and deletion-only corrections with no risk of invented text. None was found ready to ship, so this is a build item: train on Switchboard-style data plus synthetic dictation, and evaluate on Just Talk's own set.
12. **Build the evaluation before the feature.** Use the method useful-voice describes: a held-out set written before any run; metrics for restraint, edit accuracy, spoken words lost, harm and guard reject rate; per-group scores; a decision rule fixed in advance. Run it on at least one flagship, one mid-range and one budget phone. Sasayaki's benchmark shows how to add per-language self-correction and language-preservation checks.
13. **Onboarding flow** [inference]: (a) pick a language and download the recogniser; (b) first dictation works at once with Tidy; (c) one screen offers Polish with the three honest descriptions from section 7; (d) the on-device option appears only if the self-test passes. No account step before the first dictation.
14. **Per-language honesty in the UI.** Show which Tidy features are available for the chosen language (fillers and number formatting need per-language rules), and mark Polish as English-only until tested otherwise.
15. **Give the user the control Wispr lacks on Android.** Verbatim / Tidy / Polish selectable per app and per dictation, with a visible diff and one-tap revert (report 03's lesson: "give control", not "remove clean-up").

## 9. Unresolved

1. **No phone-side quality benchmark exists for any on-device cleanup model.** All quality numbers are from desktops and from the developers' own test sets. Report 09's question 23 is narrowed, not closed.
2. **The S1-mini phone speed figures are one developer's release notes**, read in condensed form, with no quality data. They need reproducing on at least a Snapdragon 8 Gen 3, a Tensor and a mid-range MediaTek phone.
3. **How much of the gap rules can close with number formatting and cue-based corrections is unmeasured.** The 48% / 31% edit-accuracy figures are for rules without either.
4. **Rule-based list detection has no measured false-positive rate.**
5. **No ready-to-ship, licensed disfluency tagger for Android was found.** "Meg v1" figures are author-reported and its licence and weights were not verified; Google's small-BERT F1 table was not retrievable.
6. **Multilingual cleanup:** every fine-tuned cleanup model found is English only; punctuation models exist only for English and Chinese; finite-state number grammars exist for 19 languages but loading them in sherpa-onnx on Android was not verified.
7. **AICore from an accessibility service, an overlay window or a transparent activity was not tested by anyone found.** Only the input-method case is measured. Numeric AICore quotas are unpublished. Gemini Nano's latency and quality on dictation text are unknown.
8. **Transcripted's benchmark** does not name its hardware, its judge or the sub-500M models, and gives two different harm figures for regex (0.3% and ~0.7%). The figures were read in condensed form.
9. **SwiftKey AI voice internals** (what the 152–163 MB model contains, whether a language model is involved, how it handles self-correction) are not documented; the one comparison is a single secondary source.
10. **Whether Rambler's offline fallback uses Gemini Nano** is not stated by any source found.
11. **Samsung "Refine Voice Input"**: on-device or cloud is unresolved, and it was a leak as of November 2026.
12. **Energy cost** of running a 0.6B model per dictation on a phone: no figure found.
13. **llama.cpp and MLC Android discussion threads** were not read directly; phone speed evidence for them comes from third-party repositories and search extracts. Google's benchmark tables for LiteRT-LM could not be opened.
14. **Whether "Clean Mode" recognisers drop fillers** as well as formatting numbers was not verified.
15. **FUTO**: absence of cleanup features is inferred from its README and from search returning nothing; its keyboard's settings were not inspected.
16. **CKaffeVoice, SpeakoFlow Mini card, S1-mini card, the Gemma 3 1B and 270M LiteRT cards and the LFM2 speed figures** are search extracts of model cards and should be re-read at source before they are quoted publicly.
