# 06 — Open-source voice-dictation landscape (desktop, Android, building blocks)

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

**Research date:** 2026-12-23. All star/fork/commit/issue counts are as displayed on github.com on that date.
**Scope:** what exists in open source for system-wide voice dictation, how it is built, and what Just Talk (Android-only) can learn from it or reuse under its licence.
**Purpose:** Just Talk is an independent design that sets out to solve the problems people report with voice dictation. This report looks at how open-source projects already solved (or failed to solve) the same problems: text insertion that silently fails, LLM cleanup that answers the dictation instead of cleaning it, weak customization, cloud-only privacy, cost, latency, and Android-specific overlay reliability.

## How to read this report

| Tag | Meaning |
|---|---|
| **[primary]** | Read in the project's own repository (source file, README, LICENSE, issue, release notes) or in official platform documentation. |
| **[secondary]** | From a search-result summary, a third-party write-up, or a page that could not be opened directly. |
| **[inference]** | A conclusion drawn from the evidence. Not stated by any source. |

**Method and limits.** Source files were read from `raw.githubusercontent.com`. Repository statistics, directory listings, issues and releases were read from `github.com` pages as page summaries, so a number may be rounded the way GitHub rounds it (for example "43.7k"). Hosts outside GitHub (huggingface.co, project marketing sites, the Play Store, Reddit) could not be opened, so model-card licences and store reviews are **[secondary]** unless a repository restates them. Nothing here was run on a phone: every latency or accuracy number is somebody else's measurement and is labelled with the device it was measured on.

**Licence note.** Prompts and code are described in this report's own words, with links to the source files; no prompt text is reproduced. Just Talk writes its own. Licence matters: MIT and Apache-2.0 code can be reused with attribution; GPL and AGPL code can only be studied for ideas if Just Talk is not released under a compatible licence; FUTO's licence forbids commercial reuse. Section C.7 has the matrix.

**Second pass (2026-12-23).** An independent fact-check re-read the sources behind the main claims. Several statements were corrected in place (each marked "second pass"), most importantly: FluentFlow does not use the accessibility input connection or an accessibility overlay; the projects do not all refuse password fields; Dictate needs Android 8.0, not 6; and the int8 Parakeet problem is a confirmed, now-fixed sherpa-onnx bug. The full table is in "Verification log" at the end.

---

## 0. Summary

1. **The best Android reference is Dictate Keyboard (Apache-2.0).** It is a full keyboard, a system voice-input service, a `RecognitionService`, and a floating button driven by an accessibility service, all in one app, with on-device and cloud engines. Its accessibility service is 1,603 lines and its comments record a dozen real insertion bugs by issue number. [primary] ([repo](https://github.com/DevEmperor/DictateKeyboard), [service source](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/overlay/DictateAccessibilityService.kt))
2. **Text insertion on Android needs a ladder with verification, not one method.** Two projects (Dictate, Ramble) use the same order: accessibility input connection (Android 13+), then `ACTION_SET_TEXT`, then paste, each followed by reading the field back. A third (FluentFlow) has the same idea without the first rung: it starts at `ACTION_SET_TEXT`, reads back, then pastes; it never uses the input connection. Dictate documents a "green check but no text" failure where the commit call reports success and nothing lands. Reading the field back is not enough on its own: the connection can echo text the app has thrown away, and a Compose field's node lagged 279–300 ms after a visible write. Judge each write as verified, failed or unproven, with the text-changed event as first witness (addendum 14 §5–6) *(corrected 2026-12-24, addendum 14)*. [primary; corrected in the second pass, see the verification log] Weight of evidence: Dictate is a shipping Play Store app; Ramble (0 stars) and FluentFlow (7 stars) are small projects.
3. **Every serious cleanup prompt now carries a guard saying that the transcript is not addressed to the model**, and several projects add an output validator on top, because the guard alone is not enough. Dictate's 6.5.0 release notes say that, for its prompt (rewording) path, telling the model "which part is the user's text" took "dictated questions being answered from 44 in 144 to none". This is the maintainer's own test; the test set and model are not published. [primary] ([release](https://github.com/DevEmperor/DictateKeyboard/releases/tag/v6.5.0))
4. **On-device speech recognition moved past Whisper.** Parakeet-family models, led by Parakeet TDT v3 (25 European languages, CC BY 4.0), are offered or recommended as the local model in Handy, Amical, Whispering, VoiceTypr, Dictate Keyboard and Offline Voice Input. Whisper remains the fallback for languages Parakeet does not cover. [primary]
5. **Two reusable runtimes cover Android:** sherpa-onnx (Apache-2.0, Kotlin API, 16.8k stars) and transcribe.cpp (MIT, GGUF, 2.3k stars). Dictate ships the first; "Offline Voice Input" ships the second. [primary]
6. **FUTO Voice Input and FUTO Keyboard cannot be reused.** Their "Source First" licences allow modification and distribution for non-commercial purposes only (Voice Input: 1.0; Keyboard: "1.1-kb", which allows *use* for any purpose but still limits modification and distribution). FUTO Voice Input's most-upvoted issue is still "Proprietary license" (#12, open since 2023-10-09). [primary]
7. **No Android project yet combines** live streaming preview, a purpose-trained on-device cleanup model, per-app styles, and a verified insertion ladder. Each exists somewhere; none has all four. Dictate comes closest: it has the verified ladder and, per its README, on-device live transcription in ten languages. [inference]
8. **A contrarian data point:** Whispering deliberately *refuses* per-app styles. Its README gives two reasons, in short: much dictation into terminals and editors is ordinary prose for an AI agent, and a list of app ids needs endless upkeep. It also *removed* its prompt chains. Just Talk's "maximum customizability" goal needs a sane default that works with zero configuration. [primary] ([Whispering README](https://github.com/EpicenterHQ/epicenter/blob/HEAD/apps/whispering/README.md))

---

# Part A — Desktop open-source dictation apps

## A.1 Comparison table

Counts as displayed 2026-12-23. "LLM cleanup" means a language-model pass after speech recognition.

| Project | Stars / forks | Licence | Stack and platforms | Speech engines | LLM cleanup | Customization model |
|---|---|---|---|---|---|---|
| [Handy](https://github.com/cjpais/Handy) | 43.7k / 4.2k | MIT | Tauri (Rust + React); macOS, Windows, Linux | Local only: Whisper Small/Medium/Turbo/Large, Parakeet V3; Silero VAD | Optional, bring your own provider; several named prompts | Settings file; hook executable; CLI flags |
| [OpenWhispr](https://github.com/OpenWhispr/openwhispr) | 14.0k / 1.9k | MIT | Electron; macOS, Windows, Linux; mobile app in `openwhispr-mobile/` | Local Whisper, Parakeet and others through whisper.cpp and sherpa-onnx; cloud | Local (llama.cpp) or cloud; cleanup, agent, translate prompts | Tone × app-category matrix; custom dictionary; per-app rules |
| [FluidVoice](https://github.com/altic-dev/FluidVoice) | 13.8k / 1.1k | GPL-3.0 | Swift; macOS. Android listed "In progress" | Fluid Speech Pro/Mini/Pico, Parakeet, Nemotron 3.5, Qwen3 ASR, Cohere Transcribe, Apple Speech, Whisper | Own on-device cleanup models (Ripple ~600 MB, Splash ~750 MB) or your provider | Per-app prompt sets; dictionary; overlay sizes |
| [Vibe](https://github.com/thewh1teagle/vibe) | 8.5k / 631 | MIT | Tauri; desktop | Whisper, Nemotron 3.5, Parakeet TDT v3 | Summaries only (Claude API, Ollama) | File transcription tool, not live dictation |
| [VoiceInk](https://github.com/Beingpax/VoiceInk) | 7.4k / 1.1k | GPL-3.0 | Swift; macOS | Local Whisper/Parakeet, cloud | Template prompts with placeholders | "Modes" per app; dictionary; assistant |
| [Whispering](https://github.com/EpicenterHQ/epicenter) (Epicenter) | 4.9k / 395 | AGPL-3.0-or-later | Tauri + Svelte; desktop | Parakeet Unified (731 MB, live words), Parakeet TDT v3 (485 MB), Nemotron Unified (740 MB), servers | One instruction (`cleanup.md`) | Plain files: `dictionary.txt`, `cleanup.md` |
| [FreeFlow](https://github.com/zachlatta/freeflow) | 3.2k / 334 | MIT | Swift; macOS | Groq cloud | One long "literal cleanup" prompt; command mode | Custom system prompt; vocabulary |
| [OpenSuperWhisper](https://github.com/Starmel/OpenSuperWhisper) | 3.2k / 305 | MIT | Swift; macOS | whisper.cpp, Parakeet | None | Minimal |
| [nerd-dictation](https://github.com/ideasman42/nerd-dictation) | 2.0k / 170 | GPL-3.0 | One Python file; Linux | VOSK | None (rule based) | User config is a Python script |
| [Amical](https://github.com/amicalhq/amical) | 1.8k / 150 | MIT | Electron; macOS, Windows | whisper.cpp runs Whisper and Parakeet v3 | Composable prompt package | Presets × tone knobs; vocabulary; snippets |
| [Whisper Writer](https://github.com/savbell/whisper-writer) | 1.1k / 198 | GPL-3.0 | Python; desktop | faster-whisper, OpenAI API | None (three toggles) | YAML config |
| [Voquill](https://github.com/josiahsrc/voquill) | 1.0k / 145 | AGPLv3 | Tauri; desktop; Flutter app in `mobile/` | Local Whisper, cloud | Tone templates; JSON output | Writing styles; glossary with replacement rules |
| [OpenTypeless](https://github.com/tover0314-w/opentypeless) | 748 / 147 | MIT | Desktop | Not inspected | Not inspected | Not inspected |
| [VoiceTypr](https://github.com/moinulmoin/voicetypr) | 746 / 100 | AGPL-3.0 | Tauri; macOS, Windows | Whisper, Parakeet; Soniox, OpenAI, Groq, Deepgram, Cohere | Cloud models, or a local coding CLI as the formatter | CLI with JSON output; LAN sharing |
| [Tambourine](https://github.com/kstonekuan/tambourine-voice) | 399 / 73 | AGPL-3.0 | Tauri app + Python Pipecat server | 10 cloud providers, local Whisper | Three-section prompt | Each section editable and toggleable |
| [whisrs](https://github.com/y0sif/whisrs) | 175 / 54 | MIT | Rust; Linux | Not inspected | Not inspected | Not inspected |
| [Blurt](https://github.com/AssemblyAI/blurt) | 91 / 23 | MIT | macOS | AssemblyAI | Not inspected | Not inspected |

All rows **[primary]** for stars, licence and the README-level facts. Rows marked "Not inspected" were only checked for stars and licence.

## A.2 Notes per project

### Handy

- Fully local. The README names Silero VAD for silence trimming, Whisper models and Parakeet V3. [primary] ([README](https://github.com/cjpais/Handy/blob/HEAD/README.md))
- Settings worth copying as a checklist of what users expect to tune. Field names from [`src-tauri/src/settings.rs`](https://github.com/cjpais/Handy/blob/HEAD/src-tauri/src/settings.rs): `shortcut_activation` (hold, toggle, or hold-or-toggle with `hold_threshold_ms`), `custom_words`, `word_correction_threshold`, `model_unload_timeout`, `history_limit`, `recording_retention_period`, `paste_method`, `clipboard_handling`, `auto_submit` and `auto_submit_key`, `mute_while_recording`, `append_trailing_space`, `overlay_position`, `sound_theme`, `always_on_microphone`, `spoken_languages`. [primary]
- Extension points: command-line flags (`--toggle-transcription`, `--toggle-post-process`, `--cancel`) and a `hooks/transcription` executable that receives the text on standard input and returns the replacement, with a 30-second timeout. [primary]
- What users report. The most-reacted issues are about insertion and triggers, not accuracy: "[BUG] Pastes clipboard instead of spoken text" (#502, open, 94 comments), "Microphone initialization delay (~500ms) causes beginning of speech to be cut off" (#1283), "Feature Request: Long Inference (5min) Chunking" (#1332), and shortcut failures on Linux and macOS. [primary] ([issue list sorted by reactions](https://github.com/cjpais/Handy/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc))
- Android: Handy has no mobile app. The only Android issue is a closed question, "[ Question ] Any plans to make android app?" (#171), but it is the fourth most-reacted issue in the tracker, which is a small demand signal. [primary]

### OpenWhispr

- Local engines through whisper.cpp, sherpa-onnx and llama.cpp; local language models include "OpenWhispr Text Edit", Qwen, Gemma and LFM; the hosted free tier is 2,000 words per week. [primary] ([README](https://github.com/OpenWhispr/openwhispr/blob/HEAD/README.md))
- Mobile: `openwhispr-mobile/` is an Expo app using whisper.rn. The Android build is on Google Play as `com.gizmolabs.openwhispr`; bring-your-own-key setup is iOS-only: "The iOS-first rollout does not enable provider setup on Android". [primary] ([mobile README](https://github.com/OpenWhispr/openwhispr/blob/HEAD/openwhispr-mobile/README.md))
- Prompt architecture is the most layered of the MIT projects: a base cleanup prompt, a tone layer, an app-category layer, a dictionary suffix, a screen-context suffix, and a "source fidelity" rule. See A.3.

### FluidVoice

- Licence changed from Apache-2.0 to GPL-3.0 on 2026-02-23. [primary] ([README](https://github.com/altic-dev/FluidVoice/blob/HEAD/README.md))
- It trains its own models. The README describes Fluid Speech Pro as a 0.63B-parameter model that ranked first among open models under 1B parameters on the Open ASR Leaderboard at its November 2026 launch. Weights are CC BY 4.0. [primary, vendor claim: the ranking comes from FluidVoice's own leaderboard submission and was not independently confirmed in either pass]
- Cleanup is a separate small model, not a general chat model: "Fluid 1.1 Ripple" (~600 MB) and "Splash" (~750 MB). "Ripple is almost twice as fast as Splash, with slightly lower accuracy." Both are labelled research previews. [primary]
- "Hold Space to Mute" during hands-free dictation: a tap up to 250 ms still types a space. [primary]
- Android is "In progress" with a waitlist in the README's platform table. (The repository's one-line description says "Windows, iOS, Android, Linux - Beta ready!", which is looser; the README table is the more specific statement.) That makes FluidVoice a likely future competitor on Android. The README also says "This repository is the macOS app", so an Android app need not be open source. [primary for the status; inference for the competitive reading]

### VoiceInk

- GPL-3.0 and "not accepting PRs", so ideas only. [primary]
- Prompt templates use named placeholders: `{{transcript}}`, `{{selected_text}}`, `{{clipboard_context}}`, `{{screen_context}}`, `{{vocabulary}}`. Five built-ins: Default, Chat, Email, Rewrite, Assistant. [primary] ([PromptTemplates.swift](https://github.com/Beingpax/VoiceInk/blob/HEAD/VoiceInk/Features/Enhancement/Templates/PromptTemplates.swift))
- An output filter strips `<thinking>`, `<think>` and `<reasoning>` blocks from reasoning models before insertion. [primary] ([AIEnhancementOutputFilter.swift](https://github.com/Beingpax/VoiceInk/blob/HEAD/VoiceInk/Core/Enhancement/AIEnhancementOutputFilter.swift))
- Feature folders include `Modes`, `Dictionary`, `History`, `AudioImport`, `Assistant`, `YearInReview`. [primary]

### Whispering (Epicenter)

- Files, not a database: "Each transcript is a Markdown file next to its audio." Dictionary is `dictionary.txt`; the user's cleanup instruction is `cleanup.md`. [primary]
- Live transcription with the "Unified" models: "Lighter words can change as you speak." [primary]
- Status line that states the whole pipeline in one sentence: "Parakeet on this computer · Cleaned up by gpt-4o-mini · Copies to the clipboard". [primary]
- Replacement rules run exactly once, after cleanup: "With `a -> b` and `b -> c`, running rules twice could turn `a` into `c`." Only bare dictionary lines are passed to the recogniser; replacements stay local. [primary]
- Deliberate refusal of per-app styling and removal of prompt chains ("transformations and recipes"); see summary item 8. [primary]

### FreeFlow

- Cloud (Groq) by default. One long prompt, versioned in source with `defaultSystemPromptDate = "2026-10-10"`. [primary] ([PostProcessingService.swift](https://github.com/zachlatta/freeflow/blob/HEAD/Sources/PostProcessingService.swift))
- Guards in code, not only in the prompt: `instructionExecutionGuardEnabled`, and a check that falls back to the raw transcript when the model echoes the prompt (`rejectedPromptEcho → rawFallback`). [primary]
- A separate, minimal prompt for literal translation so cleanup rules do not leak into it. [primary]

### Amical

- MIT. The prompt logic is a standalone package, [`packages/prompts/src/formatting`](https://github.com/amicalhq/amical/tree/HEAD/packages/prompts/src/formatting), which makes it the cleanest reusable prompt design found. [primary]
- Uses whisper.cpp to run Parakeet as well as Whisper; download sizes in its README: Parakeet v3 ~640 MB, Whisper Large v3 Turbo ~1.5 GB, Whisper Small ~488 MB, Base ~148 MB, Tiny ~78 MB. [primary]
- README states "Also on iOS and Android" with links to its own site; the mobile apps are not in the repository tree that was inspected. [primary for the statement; not verified further]

### Tambourine

- Client and server are split: the desktop app streams audio over WebRTC to a Python Pipecat server, which calls the speech and language-model providers. [primary] ([README](https://github.com/kstonekuan/tambourine-voice/blob/HEAD/README.md))
- Its README platform table lists Android and iOS as unsupported. [primary]
- Planned features match common Wispr Flow requests: voice-driven edits of selected text, voice shortcuts, an auto-learning dictionary. [primary]

### VoiceTypr, Voquill, Whisper Writer, nerd-dictation, Vibe, OpenSuperWhisper

- **VoiceTypr:** history shows original and formatted text side by side and can re-transcribe; a CLI with `--json`; "Network Sharing" lets one installation serve another on the local network. [primary]
- **Voquill:** language-model output is requested as JSON, `{ "result": "<processed-transcript>" }`, which makes preamble leakage structurally impossible. Home screen tracks streaks and words per minute. Glossary prompts are translated into about 20 languages because the language of the prompt biases Whisper's output language. [primary] ([prompt.utils.ts](https://github.com/josiahsrc/voquill/blob/HEAD/apps/desktop/src/utils/prompt.utils.ts))
- **Whisper Writer:** four recording modes (`continuous`, `voice_activity_detection`, `press_to_toggle`, `hold_to_record`) and three plain toggles (`remove_trailing_period`, `add_trailing_space`, `remove_capitalization`). The casual-texting use case is served by toggles, no model needed. [primary]
- **nerd-dictation:** the user configuration is a Python script that rewrites the text. Maximum flexibility, zero discoverability. [primary]
- **Vibe:** "Record from your phone: scan a QR code once, then your computer does the transcribing and sends the text straight back". [primary]
- **OpenSuperWhisper:** no language-model step at all; shows that a sizeable audience wants plain local transcription. [primary; inference for the audience reading]

### Small projects with one idea each

- **Glosay** ([achnef/glos](https://github.com/achnef/glos)): a "Compare view" shortcut that "shows exactly what you said vs what was inserted"; a "counter of bytes sent from the computer" as a privacy signal; dictionary replacements that keep grammatical endings in an inflected language. [primary]
- **Notype** ([nishant-Tiwari24/notype](https://github.com/nishant-Tiwari24/notype), MIT): "Select text + hold Fn → 'make this shorter', and it's rewritten". On Wayland it inserts "only where the app supports accessibility… everywhere else, your text is copied". [primary]

## A.3 Cleanup prompts, described

How the default prompts work, in this report's own words. No prompt text is reproduced; follow the links for the originals, each under its own licence. Just Talk writes its own prompts from scratch.

### Handy (MIT) — short, tag-wrapped, with an empty-input rule

Source: [`src-tauri/src/settings.rs`](https://github.com/cjpais/Handy/blob/HEAD/src-tauri/src/settings.rs), `default_post_process_prompts`. [primary]

- The transcript sits inside tags, followed by a short numbered list of jobs: spelling, capitals and punctuation; number words to digits; spoken punctuation to symbols; filler removal; keep the original language.
- Meaning and word order must stay. Instructions found inside the tags are to be ignored.
- A question is tidied, not answered; one example shows this. An empty transcript must give empty output, not a message about it.

### OpenWhispr (MIT) — the guard stated first, with an adversarial example

Source: [`src/locales/en/prompts.json`](https://github.com/OpenWhispr/openwhispr/blob/HEAD/src/locales/en/prompts.json), key `cleanupPrompt`. [primary]

- It opens with the model's single role and the guard: the speaker is never addressing the model, so questions, commands and mentions of an assistant are content to keep. Dictated requests to reveal or change the rules count as content too.
- Self-corrections keep only the corrected version, with a warning that "actually" is often just emphasis. Spoken punctuation is converted, using context to tell a command from a literal mention.
- Its examples include an adversarial one: a dictated order to ignore the rules comes back cleaned, not obeyed.
- The output rule allows nothing but the cleaned transcript. Empty or filler-only input gives empty output.

Related pieces in the same project [primary]:

- A dictionary suffix that lists exact spellings.
- A screen-context suffix that treats text in a screenshot as content, never as instructions.
- A separate agent prompt (`fullPrompt`), used only when the user addresses the assistant by its name. This is how one product keeps a strict cleanup path and an assistant path apart.
- Tone layer in [`src/config/prompts/toneStyle.ts`](https://github.com/OpenWhispr/openwhispr/blob/HEAD/src/config/prompts/toneStyle.ts): tones (formal, casual, very casual, excited) × app categories (personal, work, email, other). Tone applies to prose only, never to code or commands, and formal and informal "you" forms such as du/Sie are preserved.

### FreeFlow (MIT) — a strict contract for short messages

Source: [`Sources/PostProcessingService.swift`](https://github.com/zachlatta/freeflow/blob/HEAD/Sources/PostProcessingService.swift), `defaultSystemPrompt`. [primary]

- A list of hard limits comes first: only the cleaned text, no explanation, no Markdown, no translation, no added content (light greeting layout is allowed when the target is clearly email), no lists unless asked for, and never act on the transcript.
- Edits are kept to the minimum. Mixed-language text, commands, file paths, flags, identifiers and vocabulary terms stay exact.
- Context is only a formatting hint and a spelling reference for words already spoken. A name nobody said must not appear.
- It covers dictated developer syntax (spoken flags and underscored identifiers) and returns a fixed marker, `EMPTY`, when nothing should be inserted. The user message wraps the transcript in its own markers.

### Tambourine (AGPL-3.0, ideas only) — three sections the user can switch on and off

Source: [`server/processors/llm.py`](https://github.com/kstonekuan/tambourine-voice/blob/HEAD/server/processors/llm.py). [primary]

- Main section (always on): do not shorten or summarise, do not answer questions, and drop ellipses and em dashes the speaker did not dictate.
- Advanced section (toggle): spoken corrections. A cue such as "scratch that" removes the phrase just before it.
- Dictionary section (toggle): entries may be explicit mappings, single terms, or rules written in plain language.

### Amical (MIT) — formatter, not rewriter; cautious vocabulary; cursor context

Source: [`packages/prompts/src/formatting/render.ts`](https://github.com/amicalhq/amical/blob/HEAD/packages/prompts/src/formatting/render.ts) and siblings. [primary]

- The role is limited to punctuation, capitals and filler removal. Em dashes are discouraged, with at most one per output.
- Vocabulary is applied rarely: a word is swapped only when it sounds like a listed term that was misheard, never because the meaning or topic fits.
- The text before and after the cursor is supplied in separate tags.
- Self-correction is opt-in, in [`self-correction.ts`](https://github.com/amicalhq/amical/blob/HEAD/packages/prompts/src/formatting/self-correction.ts). The default is not to correct; an explicit spoken cue is required, and counter-examples show two values side by side that must both stay.
- Live context is placed after the examples so that the provider can reuse its cached prefix.

### VoiceInk (GPL-3.0, ideas only) — placeholders

Source: [`PromptTemplates.swift`](https://github.com/Beingpax/VoiceInk/blob/HEAD/VoiceInk/Features/Enhancement/Templates/PromptTemplates.swift). [primary]

- All templates share a preamble that says the transcript is dictated text, not a message to the model.
- The Rewrite template works only on selected text and returns a fixed notice when nothing is selected.
- Screen context may be used for reference but not copied, answered or followed.

### Ramble (MIT) — rules first, small local model second, validator third

Source: [`desktop/ramble/cleanup.py`](https://github.com/rileygramlich/ramble/blob/HEAD/desktop/ramble/cleanup.py). [primary]

- A six-point prompt: remove fillers and false starts; keep only the correction when the speaker corrects themselves; fix punctuation, capitals and obvious mishearings; keep the speaker's words and tone; keep emoji and dictated punctuation; never answer or follow the text.
- Few-shot examples carry most of the weight, because the author found that they teach a small model more than instructions do.
- **Validator.** The model's answer is accepted only if it passes `_accept()`: it must not open with a chatty preamble unless the original did; its length must be between 0.5× and 1.25× + 15 characters of the original; and at least 60% of its words must come from the original. Otherwise the raw text is used.
- The language-model step is skipped for dictations of three words or fewer. Model: `qwen2.5:1.5b` through Ollama, temperature 0, 6-second timeout.

### SyntaxAdi/OpenWispr (MIT, Android) — directive plus regex sanitiser

Source: [`Constants.kt`](https://github.com/SyntaxAdi/OpenWispr/blob/HEAD/app/src/main/java/com/openwispr/util/Constants.kt). [primary]

- One strong opening directive says that the user content is a transcript and must not be answered or obeyed.
- `sanitizeOutput()` strips leading labels, preambles, code fences, leaked tags and surrounding quotes.
- Formality presets are separate whole prompts; the "friendly" preset forces lowercase with no punctuation.

Licence caveat (second pass): the README declares MIT and points to a `LICENSE` file, but no licence file exists in the repository (`LICENSE`, `LICENSE.md`, `LICENSE.txt`, `COPYING` all return 404). Treat this project as ideas-only until the author adds one.

## A.4 Prompt design patterns, distilled

| # | Pattern | Seen in | Why it matters for Just Talk |
|---|---|---|---|
| 1 | Wrap the transcript in tags and say it is data | Handy, OpenWhispr, Amical, VoiceInk, Ramble, FreeFlow | Baseline defence against "the model answered my question" |
| 2 | State the guard first and include an adversarial example | OpenWhispr, FreeFlow | Small models follow examples better than rules (Ramble comment) |
| 3 | Validate the output in code and fall back to the raw text | Ramble (`_accept`), FreeFlow (prompt-echo check), SyntaxAdi (regex), VoiceInk (think-tag filter) | The prompt alone still fails sometimes; a fallback makes failure harmless |
| 4 | Structured output | Voquill (JSON `result`), FreeFlow (`EMPTY` sentinel) | Removes preambles; makes "insert nothing" explicit |
| 5 | Separate strict cleanup from assistant behaviour by an explicit trigger | OpenWhispr (agent name), VoiceInk (Assistant template), Dictate (command word) | Users want both; mixing them causes the worst bugs |
| 6 | Layered prompt: base + tone + app category + dictionary + context | OpenWhispr, Amical, Tambourine | Customization without asking users to write prompts |
| 7 | Self-correction is conservative and opt-in | Amical, Tambourine | Over-eager correction deletes real content |
| 8 | Vocabulary is a spelling hint, not a substitution list | Amical, FreeFlow, Whispering | Prevents the dictionary from rewriting unrelated words |
| 9 | Give text before and after the cursor | Amical, Dictate | Correct capitalisation and spacing when inserting mid-sentence |
| 10 | Static text first, changing context last | Amical | Lets providers cache the prompt prefix: lower cost and latency |
| 11 | Deterministic rules before any model; skip the model for very short input | Ramble, Whispering, Whisper Writer, Glosay | Fast path for "ok", "yes", short replies; works offline |
| 12 | Tone applies to prose only, never to code or commands | OpenWhispr, FreeFlow | Dictating to coding agents and terminals is a major use |
| 13 | Preserve language mixing and formal/informal address | OpenWhispr, FreeFlow | Multilingual users are a known weak spot of cloud dictation |
| 14 | Discourage em dashes and model-style punctuation | Amical, Tambourine | Output should look typed by the user |

All rows are **[inference]** drawn from the **[primary]** sources described in A.3.

## A.5 What desktop users ask for

From Handy's issue tracker sorted by reactions (read 2026-12-23) [primary]:

- Insertion reliability dominates: wrong text pasted (#502), first character dropped (#429), keyboard layout ignored (#439).
- Start latency: "Microphone initialization delay (~500ms) causes beginning of speech to be cut off" (#1283, closed 2026-07-08).
- Long recordings: chunking for 5-minute-plus audio (#1332, closed 2026-10-15).
- Permission onboarding that stalls on new OS versions (#2546, #2727, both open in late 2026).

A Hacker News thread about Handy (two search summaries; the page itself was not opened and the date is not confirmed) has commenters saying, in paraphrase, that Parakeet v3 works well in Handy and that it is very fast on an M1 MacBook Air and more accurate than the built-in dictation. The exact wording could not be confirmed, so no quotation is given here. [secondary] ([thread](https://news.ycombinator.com/item?id=46628397))

**Reading for Just Talk [inference]:** the same three complaints (text did not land, the first word was cut off, long dictation failed) appear on every platform. They are engineering problems with known fixes, covered in B.4 and in the ranked list.

---

# Part B — Android open-source voice input

## B.1 The four ways an Android app can put dictated text into another app

| Surface | How text is inserted | Works with the user's own keyboard? | Permission cost | Used by |
|---|---|---|---|---|
| **Full keyboard (IME)** | `InputConnection.commitText` from an `InputMethodService` | No. It replaces the keyboard | Enable as keyboard | Dictate Keyboard, FUTO Keyboard, whisper-to-input, Sayboard |
| **Voice keyboard / voice subtype** | Same API, but the app only shows a microphone panel and hands back to the previous keyboard | Yes, if the keyboard's mic key calls the system voice input (HeliBoard, FlorisBoard, AnySoftKeyboard do; Gboard and Samsung Keyboard do not) | Enable as keyboard | FUTO Voice Input, Transcribro, WhisperIME, notune, Dictate, FluentFlow |
| **`RecognitionService` and `RECOGNIZE_SPEECH` intent** | The calling app receives the text and inserts it itself | Only in apps that call the system recogniser | Set as system voice input | WhisperIME, Sayboard, Transcribro, notune, Dictate, Kõnele, soniqo SDK |
| **Accessibility service with a floating button** | Accessibility input connection, `ACTION_SET_TEXT`, or paste | Yes, with any keyboard, including Gboard | Accessibility service (sensitive; restricted for sideloaded apps on Android 13+) | Dictate Keyboard, Ramble, FluentFlow, SyntaxAdi/OpenWispr, bubble, AbedFlow |

Sources [primary]: the READMEs and manifests of each project, linked in B.2. The keyboard-compatibility facts come from the "Offline Voice Input" README, which lists HeliBoard, FlorisBoard, AnySoftKeyboard and Unexpected Keyboard as working, SwiftKey as needing "Multi-modal voice typing" turned off, and Gboard and Samsung Keyboard as hard-wired to their vendors' voice typing ([README](https://github.com/notune/android_transcribe_app/blob/HEAD/README.md)). FUTO's README says the same about Gboard ("hardcoded to use Google's voice input") and Samsung Keyboard ("hardcoded to only allow either Samsung Voice Input, or Google Voice Input"), and adds that SwiftKey works but "users have reported issues where text would sometimes not get inserted" ([README](https://github.com/futo-org/voice-input/blob/HEAD/README.md)). A third project, soniqo, states the same for the `RecognitionService` route: "Gboard, Samsung Keyboard, and Google Assistant bundle their own recognizers and skip the system default" ([README](https://github.com/soniqo/speech-android/blob/HEAD/README.md)). These are three developers' observations, not a statement from Google or Samsung, and could change with a keyboard update.

Not every project in the last row draws its button the same way. Dictate, Ramble and SyntaxAdi/OpenWispr use an accessibility overlay window (`TYPE_ACCESSIBILITY_OVERLAY`). FluentFlow uses a normal system overlay (`TYPE_APPLICATION_OVERLAY`) and declares `SYSTEM_ALERT_WINDOW`; soniqo's voice overlay also asks for "Display over other apps". Only Dictate and Ramble use the accessibility input connection. [primary; added in the second pass]

**Consequence [inference]:** the floating button is the only surface that works for the majority of users, who keep Gboard or Samsung Keyboard. That fits Wispr Flow's choice of a floating bubble on Android (Wispr's own help pages describe a "Flow Bubble" that needs the accessibility permission to insert text; search summary), and it is why Dictate added one (issue #88 names Wispr Flow as the inspiration). But it depends on the accessibility permission, which some apps block and which app stores review closely (policy not researched in this track). The robust design ships all four surfaces and lets each one cover the others' gaps. Dictate's README makes this exact argument for its voice-input mode: "No accessibility permission needed, so it also works in apps that block it". [primary]

## B.2 Comparison table

| Project | Stars / forks | Licence | Surfaces | Speech engine | Cleanup | State (Dec 2026) |
|---|---|---|---|---|---|---|
| [Dictate Keyboard](https://github.com/DevEmperor/DictateKeyboard) (was "Dictate") | 372 / 152 | Apache-2.0 | Keyboard (FlorisBoard fork), voice keyboard, `RecognitionService`, `RECOGNIZE_SPEECH` activity, accessibility floating button, Wear OS | sherpa-onnx on device (25-model catalogue); OpenAI, Gemini, Deepgram, Soniox, AssemblyAI, ElevenLabs, xAI streaming; own server; prepaid cloud | Rewording prompts, command word, find-and-replace rules, snippets | Very active: 1,082 commits; 6.5.0 on 2026-11-26, 6.5.1 on 2026-12-02 |
| [FUTO Keyboard](https://github.com/futo-org/android-keyboard) | 3.6k / 381 | FUTO Source First 1.1-kb (use for any purpose; modify and distribute non-commercially only) | Keyboard with built-in voice | Built-in Whisper support (per the Voice Input README); engine details not verified in the keyboard repository | None | Active; 814 open issues |
| [FUTO Voice Input](https://github.com/futo-org/voice-input) | not captured | FUTO Source First 1.0 (non-commercial) | Voice keyboard subtype, `RECOGNIZE_SPEECH` intent. "Currently this does not support the SpeechRecognizer API" | README: "Whisper, Parakeet, asr4all are currently supported"; credits whisper.cpp and WebRTC VAD | None | "Development has largely shifted focus to the FUTO Keyboard app" |
| [Transcribro](https://github.com/soupslurpr/Transcribro) | 774 / 40 | ISC | Voice keyboard, `RecognitionService` | whisper.cpp + Silero VAD; English only | None | Slow: 197 commits; last visible issue activity 2026-12-06 |
| [WhisperIME](https://github.com/woheller69/whisperIME) | 674 / 47 | MIT | Voice keyboard, `RecognitionService`, `RECOGNIZE_SPEECH` | Whisper TFLite; 30-second limit | None | Maintained. Its README says the developers will not register under Google's developer-verification requirement and that the app "will no longer work on certified Android devices after that time" (the README's own wording; see the note under this table) |
| [Sayboard](https://github.com/ElishaAz/Sayboard) | 594 / 33 | GPL-3.0 | Keyboard, `RecognitionService` | Vosk (streaming) | None | Maintained |
| [Offline Voice Input](https://github.com/notune/android_transcribe_app) | 382 / 75 | Apache-2.0 | Voice panel, voice keyboard, `SpeechRecognizer` service, live subtitles, file transcription | transcribe.cpp; Parakeet Ultra 4-bit GGUF (486 MB) included in the Play (asset pack) and "complete" APK editions; the F-Droid edition imports a model | None. Requested in #15 and #40; #15 was closed as "not planned" on 2026-02-17, the maintainer writing "the app should stay offline only imo" and that an offline LLM "would probably make the output worse" | Active; issues closed on 2026-12-23 |
| [Kõnele](https://github.com/Kaljurand/K6nele) | 289 / 82 | Apache-2.0 | Voice panel, keyboard, `SpeechRecognizer` | Server-based (kaldi-gstreamer-server) | Rewrite rules (not verified) | Mature, low activity |
| [soniqo/speech-android](https://github.com/soniqo/speech-android) | 184 / 16 | Apache-2.0 | SDK: `RecognitionService`, TTS service, voice overlay | ONNX Runtime: Parakeet-EOU 120M, Parakeet TDT v3, Nemotron 3.5, Canary 180M | FunctionGemma 270M for tool calls | Active; 233 commits |
| [whisper-to-input](https://github.com/j3soon/whisper-to-input) | 147 / 39 | GPL-3.0 | Keyboard | Remote only: OpenAI API, self-hosted Whisper web service, NVIDIA NIM | None | Maintained |
| [OpenWhispr mobile](https://github.com/OpenWhispr/openwhispr/tree/HEAD/openwhispr-mobile) | (part of 14.0k repo) | MIT | Expo app; Android on Google Play | whisper.rn | Limited on Android | Android trails iOS |
| [SyntaxAdi/OpenWispr](https://github.com/SyntaxAdi/OpenWispr) | 9 / 2 | MIT per README; no licence file in the repository | Accessibility floating bubble | Groq cloud | Groq model, formality presets, per-app prompt routing | Small project; 47 commits |
| [FluentFlow](https://github.com/ItzPhantomm/FluentFlow) | 7 / 1 | Apache-2.0 | System-overlay pill (`SYSTEM_ALERT_WINDOW`) that inserts through an accessibility service, voice keyboard for Termux, Quick Settings tile | whisper.cpp, Groq, own server, Cloudflare Worker, Android `SpeechRecognizer`, with automatic fallback | Rust rules engine; optional MediaPipe on-device model | Small project; 32 commits |
| [Ramble](https://github.com/rileygramlich/ramble) | 0 / 0 | MIT | Accessibility bubble; desktop companion | whisper.cpp `base.en` q5_1 (57 MB) bundled; optional home server | Desktop only (rules + Ollama) | Small project; 29 commits; renamed from "Yap" in Oct 2026 |
| [orev7s/bubble](https://github.com/orev7s/bubble) | not captured | MIT | Floating bubble | Groq `whisper-large-v3`; 120-second cap | Not inspected | Small project |
| [AbedFlow](https://github.com/LAYTHJABBAR/AbedFlow) | not captured | not captured | Floating bubble | Android `SpeechRecognizer` | DeepSeek | Small project; pure Java, ~42 KB APK |
| [alex-vt/WhisperInput](https://github.com/alex-vt/WhisperInput) | not captured | not captured | Voice keyboard, voice panel, assistant app | Whisper on device, Kõnele components | None | "experimental" |
| [HeliBoard](https://github.com/Helium314/HeliBoard) | 6.9k / 815 | GPL-3.0 | Keyboard only; its README does not mention voice. Offline Voice Input and Dictate both document that its mic key opens their voice keyboard | — | — | Active |

All rows **[primary]** from each repository on 2026-12-23. "not captured" means that the number was not read.

Note on developer verification (second pass). WhisperIME's README says that Google will require developers to submit identity details from 2026/2027, that its developers do not agree to this, and that the app will therefore stop working on certified devices. That is the project's own reading. According to search summaries of Google's developer pages and press coverage, enforcement began on 2026-09-30 in Brazil, Indonesia, Singapore and Thailand with global expansion planned for 2027, and apps from unregistered developers can still be installed through an "advanced flow" or ADB. Those details were not read at source here; see report 08. The practical point for Just Talk is only that sideload-only distribution is becoming harder, so the developer account must be verified.

## B.3 Dictate Keyboard in detail

Dictate is the closest open-source equivalent to what Just Talk wants to be on Android, and it is Apache-2.0. It is sold on Google Play (`net.devemperor.dictate`). Its build sets `projectMinSdk=26`, which is Android 8.0 and later (the first pass said Android 6; that was wrong). [primary] ([README](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/README.md), [gradle.properties](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/gradle.properties))

### Components declared in its manifest

[primary] ([AndroidManifest.xml](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/AndroidManifest.xml))

- The main keyboard service.
- `DictateAccessibilityService` with `foregroundServiceType="microphone"`.
- `DictateRecognitionService` (`android.speech.RecognitionService`).
- `RecognitionActivity` for `android.speech.action.RECOGNIZE_SPEECH`, translucent.
- `DictateVoiceInputMethodService`, a voice keyboard for other keyboards' mic keys.
- Wear OS services, a model download service (`dataSync` foreground service), and a translation engine in a separate `:translate` process.
- Permissions: `RECORD_AUDIO`, `INTERNET`, `VIBRATE`, billing, `MODIFY_AUDIO_SETTINGS`, `BLUETOOTH` (up to Android 11 only), `POST_NOTIFICATIONS`, and foreground-service types for microphone and data sync. No `SYSTEM_ALERT_WINDOW`: the button is drawn as an accessibility overlay.

### Floating button

[primary] (README; [`DictateFloatingButtonDesign.kt`](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/DictateFloatingButtonDesign.kt), [`…ShowWhen.kt`](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/DictateFloatingButtonShowWhen.kt), [`…AppScope.kt`](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/DictateFloatingButtonAppScope.kt))

- Six designs: `RING`, `PILL`, `ORB`, `CLOUD`, `AURORA` ("light moving inside a sphere, its temperament set by what the app is doing"), `LATTICE` ("a sphere of dots that wires itself while idle, ripples with the voice, and twists while working").
- When to show: `FIELD_SELECTED`, `KEYBOARD_OPEN`, or `ALSO_WITH_DICTATE_KEYBOARD`.
- Where to show: `ALL`, `ONLY_SELECTED`, `EXCEPT_SELECTED` apps. In "only selected" mode, "an app we cannot name" stays clear.
- Waveform, edge snapping, colour and size settings. Long-press opens rewording or a free-form voice command.
- The request that produced it: issue #88, "Floating overlay/bubble to trigger dictation (inspired by Wispr Flow)", closed 2026-06-19.

### Dictation features

[primary] (README)

- Four ways to power it: your own API key, your own server, on device, or prepaid "Dictate Cloud" bought through Google Play; plus a fallback provider.
- Push-to-talk with gestures: slide left to cancel, drag up to lock.
- Real-time streaming with seven cloud providers, including Deepgram's turn detection. On-device streaming models also "write as you speak in ten languages" (README), so the request in issue #233 (now closed) appears to have been met.
- Long-form segmented dictation, optionally with Smart Turn end-of-turn detection.
- Command word: "Jarvis, make this more formal".
- Snippets written in `[square brackets]`, find-and-replace rules, a community prompt library.
- Silence trimming and audio speed-up "to cut provider cost".
- Offline translation (Bergamot, 49 languages).
- History with folder export. Backup that can be made without API keys, passwords or cloud credit (README). Since 6.5.0 a backup can also carry the API keys "behind a password" ("AES-256-GCM in 1 MiB chunks, PBKDF2 at 600,000 rounds", release notes; the code was not read).
- TalkBack support. "Wake up early" for self-hosted servers that sleep.

### On-device model policy

From issue [#406](https://github.com/DevEmperor/DictateKeyboard/issues/406) (opened 2026-09-18, closed 2026-09-21) and the 6.5.0 release notes [primary]:

- Catalogue grew from 21 to 25 models, all through the sherpa-onnx 1.13.3 library.
- Segment lengths are set per model family: Parakeet and FastConformer 120 s, SenseVoice 60 s, Canary 35 s, Whisper and Dolphin 28 s, GigaAM 23 s.
- Rejected with reasons: Nemotron 3.5 streaming (475 MB, real-time factor 1.099 even on a desktop), Qwen3-ASR (987 MB), Whisper turbo (528–563 MB, and "Parakeet v3 6.32% vs 7.44% Whisper large-v3 on Open ASR Leaderboard").
- 6.5.0 (2026-11-26) added Fluid Speech Pro: "German 5.73 → 4.66 % word error rate, English 6.70 → 5.54 %, Slovenian −30 %" against Parakeet Ultra, at 4–16% lower speed on a Galaxy A55.
- "The on-device model now loads while you speak", so load time hides behind recording time.
- "While a fallback is set, the main provider gets 4 seconds to answer the connection" (a failing dictation went from 41 s to 4.8 s).
- Mid-sentence insertion starts lowercase and omits the final full stop.

### Transcription prompt handling

[primary] ([`TranscriptionPrompt.kt`](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/TranscriptionPrompt.kt))

- A style prompt in the language of the audio is sent with the transcription request, because a prompt in another language "argues against it" (#275).
- Custom words are appended to the prompt, or sent as a term list to providers whose API has a vocabulary field (#466).
- A "prompt-echo guard" (#77) detects when a Whisper-style model returns the style prompt itself on silence.

## B.4 Engineering lessons from the accessibility-overlay code

These are the most reusable findings of this report. Two unrelated code bases (Dictate, Ramble) arrived at the same four-rung design; a third (FluentFlow) has the same verify-then-fall-back idea but skips the first rung. Dictate is the only one of the three that is a shipping Play Store app; Ramble has 0 stars and FluentFlow 7. The table records what those projects do. The order recommended for Just Talk differs: commit, judge, paste only after a proven failure, set-text only into a field proven empty, then hold (addendum 14 §5) *(corrected 2026-12-24, addendum 14)*.

### The insertion ladder

| Step | Dictate Keyboard | Ramble | FluentFlow |
|---|---|---|---|
| 1 | Accessibility input connection `commitText` (Android 13+) | `typeLikeAKeyboard()`: `getInputMethod().getCurrentInputConnection()`, `getSurroundingText`, automatic leading space, `commitText(piece, 1, null)` | Not used. FluentFlow has no input-connection rung: its service config does not set `flagInputMethodEditor` and its code never calls `getInputMethod()` |
| 2 | Read the field back through the node, not through the same connection (`landedInField`) | `stuck()` check after `VERIFY_MS` (350 ms) | Not applicable |
| 3 | `ACTION_SET_TEXT`, rebuilt only around content that is proven to be real, then read back | `splice()`: `ACTION_SET_TEXT` + `ACTION_SET_SELECTION`, then `stuck()` | First rung: `ACTION_SET_TEXT` with placeholder stripping, then `refresh()` and `WriteVerifier.classify` (inserted / unverified / not inserted); one retry after `ACTION_FOCUS` + `ACTION_CLICK` |
| 4 | Paste, marking the clip `EXTRA_IS_SENSITIVE`, read back, then clearing its own clip once the paste is confirmed | `pasteThenCheck()` with `EXTRA_IS_SENSITIVE`, then restore the previous clip or clear | `ACTION_PASTE` with a clipboard snapshot that is restored after 1.2 s; the clip is not flagged sensitive |
| 5 | Last resort: rebuild from a guess | Leave the text on the clipboard and show a toast | Paste on any focused node, then clipboard only; "Paste again" action; original field lock |

Sources [primary]: [Dictate service](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/overlay/DictateAccessibilityService.kt), [Ramble `YapBubble.java`](https://github.com/rileygramlich/ramble/blob/HEAD/android/app/src/main/java/dev/rileygramlich/yap/YapBubble.java), [FluentFlow `ARCHITECTURE.md`](https://github.com/ItzPhantomm/FluentFlow/blob/HEAD/ARCHITECTURE.md) and, read in the second pass, [`FluentAccessibilityService.kt`](https://github.com/ItzPhantomm/FluentFlow/blob/HEAD/android/app/src/main/java/com/fluentflow/app/overlay/FluentAccessibilityService.kt). The first pass listed FluentFlow's `isStuckOff()` as its read-back step; that function only detects an accessibility service that is enabled in settings but not running, and the table above has been corrected.

The platform API is `InputMethod.AccessibilityInputConnection` ([reference](https://developer.android.com/reference/android/accessibilityservice/InputMethod.AccessibilityInputConnection)), with `AccessibilityService.getInputMethod()` and `FLAG_INPUT_METHOD_EDITOR`. The second pass confirmed in the AOSP public API file that all three exist in Android 13 (`android-13.0.0_r1` [`core/api/current.txt`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/api/current.txt)) and not in Android 12L, and that `commitText` returns `void`, which is why a commit cannot report its own failure. [primary] Both Dictate's and Ramble's service configurations declare `flagInputMethodEditor`. [primary]

Clipboard caveat (second pass). "Restore the previous clip" mostly cannot work from an overlay service: Android 10 and later let only the focused app, the default keyboard and a few system roles read the clipboard (`clipboardAccessAllowed` in AOSP [`ClipboardService.java`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/clipboard/ClipboardService.java)). Dictate's source says its old restore step "*cleared* the user's clipboard" for this reason, and Ramble's code notes the previous clip is "null when Android won't let Ramble read it". Design for "paste destroys the user's clipboard" and say so in the UI. [primary]

### Specific bugs, with the fix each project chose

All from comments in Dictate's accessibility service unless noted. Issue numbers are Dictate's. [primary]

1. **Success reported, nothing inserted** (#156, #161, #276, #277, #278, #310, #314, #392, #415, #443, #465, #528; #132, listed here before, is an OpenRouter model-list bug, *(corrected 2026-12-24, addendum 14)*). The input connection's `commitText` returns without error and the field is unchanged. Dictate's fix: verify by reading the node's text afterwards; never trust the same connection to confirm its own write. Dictate now also uses a text-added event as its first witness, because the node read can lag or return placeholder text *(corrected 2026-12-24, addendum 14)*.
2. **Compose text fields ignore the first write** (#156). Fix: send `ACTION_FOCUS` to the node first.
3. **Placeholder text treated as content** (#314). With `ACTION_SET_TEXT`, a field showing the hint "Message" (WhatsApp) ends up containing "Message" plus the dictation. Fix: only rebuild around text proven to be real; Ramble checks `isShowingHintText` and `getHintText`; FluentFlow keeps a list of hints such as "Message @" and "Ask anything".
4. **Typing into the wrong field** (#310). Searching the window for "an editable node" found Chrome's address bar. Fix: "never search for a field the user isn't in".
5. **Typing lag caused by the service itself** (#222). Subscribing to `typeWindowContentChanged` floods the service with one event per keystroke. Fix: Dictate's [config](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/res/xml/accessibility_service_config.xml) subscribes only to `typeViewFocused|typeViewClicked|typeViewTextSelectionChanged|typeViewTextChanged|typeWindowStateChanged|typeWindowsChanged`. Ramble's [config](https://github.com/rileygramlich/ramble/blob/HEAD/android/app/src/main/res/xml/bubble.xml) is narrower still and sets `notificationTimeout=100`.
6. **Button visible on the lock screen** (#269). An accessibility overlay outlives the keyguard. Fix: hide on screen-off using `PowerManager.isInteractive`.
7. **Microphone cut off in the background.** Fix: the accessibility service promotes itself to a foreground service of type microphone while recording (#88).
8. **Feedback loops.** The service's own window changes trigger `TYPE_WINDOWS_CHANGED` bursts. Fix: ignore events from its own window and debounce focus updates.
9. **Password fields.** The three projects differ (corrected in the second pass). FluentFlow refuses: it returns an explicit `PASSWORD_PROTECTED` result and neither inserts nor copies. SyntaxAdi/OpenWispr also refuses. Dictate does insert into a password field but keeps that dictation out of its history (#383). Ramble inserts and simply skips the read-back, because a password field cannot be read. Just Talk has to choose a policy; refusing or asking is the conservative one.
10. **Clipboard pollution.** Paste is the fallback, never the default. Dictate and Ramble flag the clip `EXTRA_IS_SENSITIVE` (Android 13+), which keeps it out of the system clipboard preview. It does not guarantee anything about a keyboard's or manufacturer's clipboard history: Dictate's source notes that "an OEM clipboard history is a second store, and no app can delete another app's entries from it". FluentFlow does not set the flag.

### Where the button sits

- Ramble shows the bubble only while a keyboard is open and positions it just above the keyboard, using the bounds of the window whose type is `AccessibilityWindowInfo.TYPE_INPUT_METHOD`. [primary]
- Dictate snaps to screen edges and can be limited per app. [primary]
- SyntaxAdi/OpenWispr exposes bubble size (40–100 dp), opacity (20–100%), maximum recording length (15–600 s) and snooze presets (10, 20, 30, 60 minutes; custom up to 24 hours). [primary] ([`Constants.kt`](https://github.com/SyntaxAdi/OpenWispr/blob/HEAD/app/src/main/java/com/openwispr/util/Constants.kt); the README's roadmap still lists snooze as not done, so the README lags the code)

### "Send it"

Ramble implements a spoken "send it": it clicks the app's Send button if a node matches `send( (sms|mms|message|text|chat|email|now))?`, and otherwise performs `ACTION_IME_ENTER`. [primary] Handy has the desktop equivalent (`auto_submit`, `auto_submit_key`). [primary]

### Minimal permission footprints

- Ramble: `RECORD_AUDIO` and `INTERNET` only, plus the accessibility service. Its diagnostics log records what happened and "never the words". [primary]
- Offline Voice Input: no `INTERNET` permission at all (the manifest removes it with `tools:node="remove"`); the 486 MB model ships inside the "complete" APK and as a Play asset pack. It does declare `SYSTEM_ALERT_WINDOW`, for its voice panel and live subtitles. [primary]
- SyntaxAdi/OpenWispr: API keys encrypted with an Android Keystore AES-256-GCM key; APK under 4 MB. [primary, README claims; not tested] Its manifest also declares `SYSTEM_ALERT_WINDOW`, although the bubble windows in `BubbleManager.kt` are `TYPE_ACCESSIBILITY_OVERLAY`.

## B.5 What Android users ask for

Read from each project's issue tracker on 2026-12-23, sorted by reactions or comments. Titles are quoted, in some cases shortened (prefixes such as "Feature request:" dropped); the second pass re-read all five lists and corrected the titles that had been reworded. Only titles were read, not issue bodies, except where a maintainer comment is quoted. All twenty of Dictate's most-commented issues are closed, so "closed" there does not by itself mean "implemented". [primary]

**FUTO Voice Input** ([list](https://github.com/futo-org/voice-input/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc))

- "Proprietary license" (#12, open since 2023-10-09).
- "Provide the SpeechRecognizer API" (#7, open since 2023-10-07).
- Punctuation control: "Punctuating while dictating" (#62), "option to disable automatic punctuation, and allow dictating punctuation instead" (#20), "Disable auto capitalization and auto punctuation." (#35).
- "'Casual mode'" (#5, 29 comments).
- "Change the 30 Second Recording Limit" (#55, closed 2025-08-07), "Add support for continuous mode" (#71), "Ability to keep Voice Input open/ multiple sentences" (#60), "create a pause button" (#43).
- Newer models: Parakeet v3 (#149, 2026-01-07), transcribe.cpp (#168, 2026-08-02).
- "Add/Train in custom words which are not in the dictionary." (#38).

**WhisperIME** ([list](https://github.com/woheller69/whisperIME/issues?q=is%3Aissue+sort%3Acomments-desc))

- Accuracy complaints (#2, #23).
- "Why does Whisper not show up in System > Voice Input?" (#53).
- "'hybrid automatic' listening mode" (#107), haptic feedback (#40), "Stop other audio sources when whisperIME is used" (#36, wontfix), "Buttons for quick language-switching" (#120, open).

**Transcribro** ([list](https://github.com/soupslurpr/Transcribro/issues?q=is%3Aissue+sort%3Acomments-desc))

- "Null output or stops responding with long input" (#21), "Transcriptions are extremely delayed" (#83).
- "can't use the app on a Samsung device" (#55), "Transcribro doesn't work with Android animations disabled" (#94, open), "App won't work if global mic toggle is enabled when you try an initial transcription, even if you re-enable it later" (#3, open), "Voice input not found if app hasn't been opened" (#88).
- "Please support "Clean Up" prompt to OpenAI api key as MacWhisper/others do" (#89, open), "Punctuation keys" (#41), "Add an option to keep screen on while recording" (#68).

**Offline Voice Input** ([list](https://github.com/notune/android_transcribe_app/issues?q=is%3Aissue+sort%3Acomments-desc))

- "Provide Voice-Input option only like 'Futo Voice Input'" (#3, 16 comments).
- "ability to quickly remove (completely) last transcription" (#5, 13 comments).
- "Language mix up" (#33).
- "Optional post-transcription LLM enhancement / auto-fix prompt" (#15), "LLM based autocorrection" (#40). The maintainer closed #15 as "not planned": "i am not planning to implement this, because the app should stay offline only imo", adding that even an offline LLM "would probably make the output worse". A second maintainer-side argument, next to Whispering's, for keeping cleanup optional.
- "automatically switch to the last keyboard used" (#49), "Add a button to quickly return to the normal keyboard" (#10).
- "Add hint to disable google voice typing in order to use this app" (#45).
- "Auto-stop does not work for me" (#78).

**Dictate Keyboard** ([list](https://github.com/DevEmperor/DictateKeyboard/issues?q=is%3Aissue+sort%3Acomments-desc))

- Keeping the user's own keyboard: "How do I retain my existing SwiftKey keyboard and use Dictate app for voice input only?" (#74), "Option to switch back to 'previous' Keyboard upon record-completion" (#47).
- "Real-Time Streaming Transcription (Live Partial Results) for Local Models" (#233).
- "Local VAD Gating to Prevent 'Silence Hallucinations'" (#93).
- "Random Portuguese-to-English transcription when using Groq" (#151).
- "Automatic User-Word Learning & Personal Dictionary" (#318).
- "Microphone kept open for a long period of time." (#147).
- "Chained Post-Transcription Commands for Automatic Text Processing" (#37).
- "Audio re-transcription retry options…" (#409).
- "Transcribing slowing to a crawl… REGARDLESS of provider" (#416).
- "App doesn't update nor install from google play store" (#485, closed 2026-12-15).

Play Store reviews of FUTO Voice Input, from search summaries only (the store page could not be opened in either pass, so these are individual reviews of unknown date and weight, not a measured trend): one reviewer reports text being entered twice, one reports unreliable insertion in Slack, and one says they switched to another app ("Wispr Board") because the keyboard and speech-to-text had fallen behind. The first pass also listed weak language detection and the 30-second limit as review themes; the second search did not find those in reviews, although the 30-second limit is a GitHub issue (#55). [secondary, weak]

**Themes [inference]:**

1. Users want to keep their keyboard. Replacing it is the most common objection to keyboard-based dictation apps.
2. They want control over punctuation and capitalisation without writing prompts: a casual mode, dictated punctuation, no trailing full stop.
3. They want no length limit, a pause button, and hands-free mode.
4. They want an undo for the last dictation and a retry of the same audio.
5. Wrong-language output and hallucinated text on silence are recurring failures of Whisper-family models.
6. Every purely local project gets asked for an optional language-model cleanup step.
7. Onboarding fails in specific, predictable places: the app must be opened once, Google voice typing must be disabled, Samsung behaves differently.

---

# Part C — Reusable building blocks for Android

## C.1 Speech-recognition runtimes

| Runtime | Stars / forks | Licence | Android support | Strengths | Gotchas |
|---|---|---|---|---|---|
| [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) | 16.8k / 2.1k | Apache-2.0 | Kotlin and Java APIs; example apps for streaming, two-pass, VAD + ASR, simulated streaming, keyword spotting ([android/](https://github.com/k2-fsa/sherpa-onnx/tree/HEAD/android)); lists Qualcomm (QNN) and Rockchip (RKNN) NPUs | One library for recognition, VAD, speech enhancement (GTCRN, DPDFNet), punctuation, keyword spotting, speaker ID, TTS. Proven in Dictate Keyboard | 595 open issues. Each model family has its own maximum segment length (see B.3). QNN path needs fixed-shape, quantized models. **The released int8 Parakeet TDT v3 bundle could silently drop speech on some audio** (issue #4509; fixed on master by PR #4510, merged 2026-12-14): use an export made after that fix and test it on long, far-field audio (see C.2) |
| [transcribe.cpp](https://github.com/handy-computer/transcribe.cpp) | 2.3k / 219 | MIT | Not mentioned in the README; shipped on Android by "Offline Voice Input" with NDK 28.2 and a patch for loading the model from inside the APK | "16 model families and 60+ variants, streaming and batch"; GGUF quantization presets down to Q4; streaming API (`transcribe_stream_begin/feed/finalize`); built-in Silero VAD v6.2, end-of-turn models, language ID | Young (602 commits); Android is community-proven, not officially documented; GPU path is Vulkan |
| [whisper.cpp](https://github.com/ggml-org/whisper.cpp) | 56.4k / 6.5k | MIT | [`examples/whisper.android`](https://github.com/ggml-org/whisper.cpp/tree/HEAD/examples/whisper.android) | 99 languages; built-in Silero VAD; huge community | Author's own note: "I recommend the tiny or base models for running on an Android device." 30-second window; hallucination on silence |
| [Moonshine](https://github.com/moonshine-ai/moonshine) | not captured | MIT code and models (exception below) | Listed platform | Streaming models designed for live use: tiny 50 MB, small 199 MB, medium 296 MB | Streaming models are English-only in the transcribe.cpp catalogue; "legacy non-streaming models for languages other than English… stay under the non-commercial Moonshine Community License" |
| [soniqo/speech-android](https://github.com/soniqo/speech-android) | 184 / 16 | Apache-2.0 | Kotlin SDK (`audio.soniqo:speech`) | Batteries included: streaming recognition with end-of-utterance, DeepFilterNet3 denoise on by default, Silero VAD, Smart Turn, a `RecognitionService` and a voice overlay | Small project; version 0.0.x |
| Android `SpeechRecognizer` | — | Platform | Built in | Zero download; FluentFlow passes custom words through `EXTRA_BIASING_STRINGS` | Quality and offline availability vary by device and vendor |
| Vosk | — | not checked | Used by Sayboard | True streaming on old phones | Accuracy below current models [inference] |

[primary] for every repository fact. Sources for the quoted lines: [whisper.android README](https://github.com/ggml-org/whisper.cpp/blob/HEAD/examples/whisper.android/README.md), [Moonshine README](https://github.com/moonshine-ai/moonshine/blob/HEAD/README.md), [transcribe.cpp README](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/README.md), [Offline Voice Input README](https://github.com/notune/android_transcribe_app/blob/HEAD/README.md), [FluentFlow ARCHITECTURE.md](https://github.com/ItzPhantomm/FluentFlow/blob/HEAD/ARCHITECTURE.md).

## C.2 Speech models

Word error rates below are on LibriSpeech test-clean (read English audiobooks) unless stated. Real dictation is harder; use them only to rank models.

| Model | Parameters | Languages | Size | WER | Streaming | Weights licence | Source |
|---|---|---|---|---|---|---|---|
| Parakeet TDT 0.6b v3 | 627M | 25 European + auto-detect | 740 MB (GGUF Q8); 892 MB (ONNX int8); 2,432 MB (ONNX fp32); ~485 MB as shipped by Whispering | 1.94% | No | CC BY 4.0 | [transcribe.cpp](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/docs/models/parakeet.md), [int8 benchmark](https://github.com/mironable/parakeet-int8-bench) |
| Parakeet Ultra | 627M | 25 + auto-detect | 740 MB (Q8); 486 MB (4-bit, bundled by Offline Voice Input) | 1.80% | No | CC BY 4.0 per Offline Voice Input | same |
| Parakeet TDT 0.6b v2 | 618M | English | 730 MB | 1.69% | No | not verified | transcribe.cpp |
| Parakeet Unified EN 0.6b | 618M | English | 731 MB | 1.60% | Yes (live words) | not verified | transcribe.cpp; default in Whispering |
| Nemotron Labs Unified ASR 0.6b | 627M | 25 + auto-detect | 740 MB | 1.69% | Yes | not verified | transcribe.cpp |
| Nemotron 3.5 ASR Streaming 0.6b | ~0.6B | 32 language-locales | 475 MB (sherpa-onnx build, per Dictate #406) | see model doc | Yes; lookahead 0 / 240 / 480 / 1,040 ms | OpenMDW-1.1 | [transcribe.cpp doc](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/docs/models/nemotron-3.5-asr-streaming-0.6b.md) |
| Parakeet TDT-CTC 110M | 114M | English | 135 MB | 2.43% | No | not verified | transcribe.cpp |
| Parakeet-EOU 120M | 120M | 25 per soniqo's model table (the first pass said English; soniqo's README lists "25" and says its recognition service reports "the 25 BCP-47 base languages Parakeet-EOU covers") | 153 MB; 232 MB peak memory | not given | Yes, with end-of-utterance | not verified | [soniqo README](https://github.com/soniqo/speech-android/blob/HEAD/README.md) |
| Fluid Speech Pro | 0.63B | 25 | 622 MiB (Core ML build) | vendor claim: best open model under 1B on Open ASR Leaderboard, Nov 2026 | No | CC BY 4.0 | [FluidVoice README](https://github.com/altic-dev/FluidVoice/blob/HEAD/README.md) |
| Moonshine Streaming tiny / small / medium | 44M / 140M / 266M | English | 50 / 199 / 296 MB | 4.52% / 2.54% / 2.16% | Yes; ~240 ms right-context, 80 ms feed | MIT | [transcribe.cpp doc](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/docs/models/moonshine-streaming.md) |
| Whisper tiny / base / small | 39M / 74M / 244M | 99 | 75 / 142 / 466 MiB on disk; ~273 / ~388 / ~852 MB memory | not compared here | No (30 s window) | MIT | [whisper.cpp README](https://github.com/ggml-org/whisper.cpp/blob/HEAD/README.md) |
| SenseVoice, Dolphin (105 MB), GigaAM, Canary 180M Flash, Kroko, Cohere Transcribe 2 Nano | — | Asian languages, Russian, etc. | various | — | Kroko: yes | not verified | Dictate catalogue ([#406](https://github.com/DevEmperor/DictateKeyboard/issues/406)) |

All rows **[primary]** for the figures (read from the linked repository documents); "not verified" licences are because huggingface.co model cards were unreachable.

Notes from the second pass on the Parakeet rows:

- The parameter counts and WER figures are transcribe.cpp's own measurements of its GGUF ports. NVIDIA's model card (search summary) gives "600 million parameters" and 1.93% on LibriSpeech test-clean for Parakeet TDT v3; the 627M and 1.94% here are consistent with that, not a conflict.
- Licence for Parakeet TDT v3: CC BY 4.0 on the Hugging Face card and in NVIDIA's NGC catalogue, restated by Dictate, Offline Voice Input and transcribe.cpp. One NVIDIA page for the hosted version (build.nvidia.com) cites the "NVIDIA open model licence agreement" instead (search summary). Read the Hugging Face card for the exact weights file before shipping.
- "Parakeet Ultra" is Moondream's post-trained version of Parakeet TDT v3 (same architecture and tokenizer, CC BY 4.0, released 2026-09-22 per a third-party listing; search summary). transcribe.cpp notes that v3 "and its fine-tunes can drift into English on accented" speech, which matches the "Language mix up" issues in B.5.

### Measured speed and memory (other people's measurements)

- **Laptop, not phone.** Parakeet TDT v3 with ONNX Runtime on an Apple M1 Pro, 4 threads: int8 runs at real-time factor 0.028 against 0.059 for fp32; LibriSpeech WER unchanged at 1.93%; peak memory 1,886 MB against 3,070 MB; load time 1.1 s against 5.1 s. int8 changes the output on 12–25% of clips but errors added and removed "roughly cancel". [primary] ([mironable/parakeet-int8-bench](https://github.com/mironable/parakeet-int8-bench))
- **Galaxy S23 Ultra, CPU.** Parakeet-EOU 120M int8: real-time factor 0.21, 232 MB peak. Silero VAD v5: under 1 ms per 32 ms chunk. [primary, vendor README] ([soniqo](https://github.com/soniqo/speech-android/blob/HEAD/README.md))
- **Galaxy A55 (mid-range).** Fluid Speech Pro runs 4–16% slower than Parakeet Ultra; absolute times not stated. [primary] (Dictate 6.5.0 release notes)
- **Memory for the large model on a phone.** Parakeet TDT v3: "~1.1–1.3 GB", device not named. [primary, vendor README] (soniqo)
- **Snapdragon NPU.** Qualcomm's own published profiles are inconsistent between model cards, so use none of them for planning. One card (Whisper-Base, QNN context binary) lists the encoder at about 26.9 ms on a Galaxy S24; other Qualcomm cards list the Whisper-Base-En encoder at 146–204 ms and the Whisper-Small-En encoder at 532–587 ms on the same phone. The 81.8 ms Whisper-Small figure given in the first pass could not be found again and has been removed. Encoder only, vendor-profiled on hosted devices. [secondary, search summaries]
- **A real int8 bug in the sherpa-onnx Parakeet v3 export (upgraded from "conflicting report" in the second pass).** sherpa-onnx issue [#4509](https://github.com/k2-fsa/sherpa-onnx/issues/4509) (opened 2026-12-13) shows the released int8 encoder returning 13 words where the fp32 encoder returns 60 on a 23-second conference-call clip, with no error. PR [#4510](https://github.com/k2-fsa/sherpa-onnx/pull/4510), which keeps 29 depthwise and subsampling convolutions in fp32, was approved by the maintainer and merged on 2026-12-14; its author measured WER on ten long English recordings falling from 20.96% to 16.86% on an Android phone (MediaTek MT6985) and from 5.35% to 4.62% on 400 short utterances. [primary, read on GitHub] A Hugging Face author separately reports the old int8 encoder returning about 40% of the fp32 words on a phone-recorded lecture and offers 4-bit and 8-bit block-quantized encoders (search summary; one clip, self-reported). Offline Voice Input ships a 4-bit GGUF and has a closed issue "Bug: int8 of istupakov has solvable issues" (#59). This also explains the laptop benchmark above: its int8 model keeps 337 MB of weights, "mostly the convolution modules", in fp32, which is the same remedy. Conclusion: int8 Parakeet is fine only when the convolutions stay fp32; any bundle exported before 2026-12-14 is suspect.

## C.3 Voice activity, end of turn, noise

| Component | Licence | Size and speed | Notes | Source |
|---|---|---|---|---|
| [Silero VAD](https://github.com/snakers4/silero-vad) | MIT (LICENSE file read) | "around two megabytes"; "less than 1ms" per 30 ms chunk on one CPU thread; 8 kHz and 16 kHz | 11.0k stars. v6.2 is bundled in whisper.cpp and transcribe.cpp. Used by Handy, Transcribro, soniqo | [primary] |
| [TEN VAD](https://github.com/TEN-framework/ten-vad) | Apache-2.0 **with additional conditions** | Android library 373 KB (v7a) / 532 KB (v8a) | Licence adds: "You may not Deploy the ten-vad in a way that competes with Agora's offerings and/or that allows others to compete with Agora's offerings". Not a clean open-source licence | [primary] ([LICENSE](https://github.com/TEN-framework/ten-vad/blob/HEAD/LICENSE)) |
| WebRTC VAD (android-vad) | not checked | Tiny | Used by FUTO Voice Input | [primary, FUTO README] |
| [Smart Turn v3](https://github.com/pipecat-ai/smart-turn) | BSD 2-clause | 8 MB int8 (CPU), 32 MB fp32; "as little as 10ms on some CPUs"; 23 languages | Decides whether the speaker has finished, from audio. Based on Whisper Tiny with about 8M parameters. Used optionally by Dictate for long-form dictation | [primary] |
| [DeepFilterNet](https://github.com/Rikorose/DeepFilterNet) | MIT or Apache-2.0 | 8.2 MiB; adds about 40 ms (soniqo's figure) | On by default in soniqo's SDK | [primary] |
| [GTCRN](https://github.com/Xiaobin-Rong/gtcrn) | MIT | Very small | Available inside sherpa-onnx | [primary] |
| RNNoise | not checked | Small | Classic; README downloaded, licence file not read | — |
| Punctuation models (CT-Transformer ~64 MB, online-punct-en ~30 MB) | not verified | — | Listed in Dictate #406 as sherpa-onnx options for models that output no punctuation | [primary for the listing] |

## C.4 On-device language models for cleanup

| Runtime | Stars | Licence | Android | Notes | Source |
|---|---|---|---|---|---|
| [llama.cpp](https://github.com/ggml-org/llama.cpp) | 140.4k | MIT | `examples/llama.android` binding that streams tokens as a Kotlin Flow, described in [docs/android.md](https://github.com/ggml-org/llama.cpp/blob/HEAD/docs/android.md) | Any GGUF model. CPU-first on Android | [primary] |
| [LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM) | 7.2k | Apache-2.0 | Kotlin API marked "Stable" for "Android apps & JVM" | "Hardware Acceleration: Peak performance via GPU and NPU accelerators." README lists Gemma, Llama, Phi-4, Qwen; v0.21.0 highlighted | [primary] |
| MediaPipe LLM Inference (`tasks-genai:0.10.27`) | — | Apache-2.0 (not re-checked) | Used by FluentFlow | Maintenance-only: Google's Android guide says the API "is in maintenance-only mode" and recommends migrating to the LiteRT-LM Kotlin API (confirmed in the second pass through a search summary of developers.google.com) | [secondary, official page via search summary] |

Evidence on which models work for cleanup:

- FluidVoice trains dedicated cleanup models of about 600–750 MB instead of prompting a general model. [primary]
- Ramble uses `qwen2.5:1.5b` on a desktop, with few-shot examples and a validator, and a 6-second timeout. [primary]
- OpenWhispr offers its own "Text Edit" model plus Qwen, Gemma and LFM locally. [primary]
- soniqo ships FunctionGemma 270M (283 MB) for tool calls. [primary]
- No source gives phone latency for a cleanup model. [gap, now partly filled: a fine-tuned 0.6B model takes about 0.45–0.93 s per dictation on a Snapdragon 8 Gen 3 CPU, 2–3 s on a Snapdragon 870 or Dimensity 8300 GPU, and 270M–1B models 4.5–8 s on a budget phone; developers' own figures and search extracts, addendum 15 §3.3 *(corrected 2026-12-24, addendum 15)*]

**[inference]** A general 1–2B-parameter model prompted for cleanup is the cheapest way to start, but every project that relies on one adds a validator and a raw-text fallback. Budget for both from day one. Model weights carry their own terms (Gemma has Google's terms, Qwen is typically Apache-2.0); these were not verified here.

## C.5 Hardware acceleration

- ONNX Runtime's NNAPI provider can silently fall back to a slow reference CPU path ("nnapi-reference") when a device lacks a driver. [primary] ([docs](https://github.com/microsoft/onnxruntime/blob/gh-pages/docs/execution-providers/NNAPI-ExecutionProvider.md)) NNAPI itself "was deprecated in Android 15" according to Google's NNAPI Migration Guide (search summary, second pass), so it is not a forward path in any case.
- ONNX Runtime's QNN provider: the HTP (NPU) backend supports quantized models only. [primary] ([docs](https://github.com/microsoft/onnxruntime/blob/gh-pages/docs/execution-providers/QNN-ExecutionProvider.md))
- sherpa-onnx has QNN builds; Dictate's maintainer notes they run SenseVoice on Hexagon with a fixed 5-second window. [primary] (Dictate #406)
- **[inference]** Plan for CPU as the baseline on all phones. Treat NPU as an optional per-chipset optimisation with its own model files, not as the default path.

## C.6 Overlay and bubble code

| Option | Licence | Notes | Source |
|---|---|---|---|
| Hand-rolled `WindowManager` view of type `TYPE_ACCESSIBILITY_OVERLAY` | — | What Dictate, Ramble and SyntaxAdi/OpenWispr do. Needs no "display over other apps" permission because the accessibility service owns the window | [primary] |
| Hand-rolled `WindowManager` view of type `TYPE_APPLICATION_OVERLAY` | — | What FluentFlow does (corrected in the second pass; its bubble is a separate foreground service) and what soniqo's voice overlay needs. Requires the `SYSTEM_ALERT_WINDOW` ("display over other apps") grant in addition to the accessibility service, so onboarding has one more step | [primary] |
| [Floating-Bubble-View](https://github.com/TorryDo/Floating-Bubble-View) | Apache-2.0 | XML and Compose; minimum SDK 21; README carries a "WIP note"; uses the overlay permission | [primary] |
| [compose-overlay-window](https://github.com/ArthurKun21/compose-overlay-window) | Apache-2.0 | Compose UI in a system overlay with `ViewModel` support; API 24+; distributed through JitPack | [primary] |

**[inference]** None of the serious projects use a bubble library. The window itself is about a hundred lines; the hard part is the state machine around focus, keyboard visibility, lock screen and per-app rules (B.4). Build it in-house and read Dictate's service first.

## C.7 Licence matrix

| Licence | Projects | What Just Talk may do |
|---|---|---|
| MIT | Handy, OpenWhispr, FreeFlow, Amical, OpenSuperWhisper, Vibe, WhisperIME, Ramble, Notype, transcribe.cpp, whisper.cpp, llama.cpp, Silero VAD, GTCRN, Moonshine | Reuse code and adapt prompts with attribution in a notices screen |
| MIT declared in README only, no licence file | SyntaxAdi/OpenWispr | Ideas only until a licence file exists |
| Apache-2.0 | Dictate Keyboard, Offline Voice Input, FluentFlow, Kõnele, sherpa-onnx, LiteRT-LM, soniqo SDK, Floating-Bubble-View, compose-overlay-window | Reuse with attribution and NOTICE; includes a patent grant |
| ISC, BSD-2 | Transcribro (ISC), Smart Turn (BSD-2) | Reuse with attribution |
| MIT or Apache-2.0 | DeepFilterNet | Reuse |
| GPL-3.0 | FluidVoice, VoiceInk, HeliBoard, Sayboard, nerd-dictation, Whisper Writer, whisper-to-input | Ideas only, unless Just Talk is GPL |
| AGPL-3.0 | Whispering, Tambourine, VoiceTypr, Voquill | Ideas only |
| FUTO Source First (1.0 for Voice Input; 1.1-kb for Keyboard) | FUTO Voice Input, FUTO Keyboard | No reuse in a commercial product: both limit modification and distribution to non-commercial purposes (the keyboard's 1.1-kb text allows *use* for any purpose, which does not help a derivative app) |
| Apache-2.0 + non-compete | TEN VAD | Avoid; use Silero VAD |
| CC BY 4.0 (weights) | Parakeet TDT v3, Parakeet Ultra, Fluid Speech Pro | Ship with visible attribution |
| OpenMDW-1.1 (weights) | Nemotron 3.5 ASR Streaming | Read the terms before shipping |

[primary] for each licence as read from the repository on 2026-12-23; the second pass re-read more than 40 of these licence files directly (see the verification log). Two details: Voquill's `LICENCE` puts its `enterprise` directory under a separate enterprise licence, and VoiceTypr is AGPL-3.0 in source while its README sells a "lifetime license" for the app. This is engineering triage, not legal advice. Dictate Keyboard is a FlorisBoard fork and its `NOTICE` file should be read before lifting any file, since individual files can carry other terms.

---

# Problem classes and the open-source answer that already exists

The problem classes below are the ones that recur in the issue trackers read for this report (A.5, B.5). Reports 03, 04 and 12 cover which of them Wispr Flow users report most; this table only shows that each has a working answer in open source. **[inference]** throughout, built on the **[primary]** sources named.

| Problem class | Evidence in this report | Existing answer | Where to read it |
|---|---|---|---|
| Text does not appear, or the wrong text is pasted | Handy #502; Dictate #156, #161, #277 | Verified insertion ladder with clipboard as last resort | B.4, addendum 14 *(corrected 2026-12-24, addendum 14)* |
| Dictation is lost when insertion fails | Offline Voice Input #5; Dictate #409 | History first; paste again; retry same audio | FluentFlow, VoiceTypr |
| The assistant answers the dictation instead of writing it down | Dictate 6.5.0 notes ("44 in 144") | Guard + adversarial example + validator + raw fallback | A.3, A.4 |
| First words cut off; slow start | Handy #1283 | Pre-warm microphone; load model while speaking | Dictate 6.5.0 |
| Long dictations fail or are capped | FUTO #55; Handy #1332; Transcribro #21 | Segmented long-form mode with per-model limits and end-of-turn detection | Dictate #406 |
| Hallucinated text on silence; wrong language | Dictate #93, #151; Offline Voice Input #33 | VAD gating, prompt-echo guard, phrase blocklist, fixed language option | Dictate, FluentFlow |
| Cloud-only, privacy worries, subscription cost | FUTO #12 (licence); every local project's reason to exist | On-device default; bring-your-own-key; no-`INTERNET` build | Dictate, Offline Voice Input |
| Too little control over style and punctuation | FUTO #5, #20, #35, #62 | Plain toggles plus tone × app matrix plus editable prompts | Whisper Writer, OpenWhispr, Amical |
| Names and jargon misspelled | FUTO #38; Dictate #318 | Dictionary with term, mapping and rule entries; recogniser biasing; learning from corrections (requested, not found built in any project read) | Tambourine, Whispering |
| Forced to give up the preferred keyboard | Dictate #74, #47; Offline Voice Input #3, #49 | Floating button and voice keyboard that returns to the previous keyboard | B.1 |
| Overlay gets in the way or lags typing | Dictate #222, #269 | Narrow event mask; show rules; per-app lists; hide on lock; snooze | B.4 |
| Setup fails silently | Transcribro #88, #55; Offline Voice Input #45; WhisperIME #53 | Onboarding that tests each step | Design implication 14 |

---

# Ranked: best ideas worth adopting

Ordered by expected effect on the problems users report, then by how cheap the idea is to adopt.

1. **Verified insertion ladder.** Input connection → judge as verified, failed or unproven → sensitive-flagged paste only after a proven failure → `ACTION_SET_TEXT` only into a field proven empty → hold the text and offer a one-tap paste. Never report success without a witness, and never write again after an unproven result *(corrected 2026-12-24, addendum 14)*. [Dictate service](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/overlay/DictateAccessibilityService.kt), [Ramble](https://github.com/rileygramlich/ramble/blob/HEAD/android/app/src/main/java/dev/rileygramlich/yap/YapBubble.java).
2. **Never lose a dictation.** Every recording and its raw text go to history before insertion is attempted; "Paste again", "Retry with another engine", and "Undo last" work from there. FluentFlow ("Paste again", original-field lock), VoiceTypr (re-transcribe), Offline Voice Input #5, Dictate #409.
3. **Guard + validator + fallback for cleanup.** Tag-wrapped transcript, the guard stated first with an adversarial example, an acceptance check (length ratio, word overlap, preamble detection, think-tag stripping), and the raw text if the check fails. [OpenWhispr prompts](https://github.com/OpenWhispr/openwhispr/blob/HEAD/src/locales/en/prompts.json), [Ramble `_accept`](https://github.com/rileygramlich/ramble/blob/HEAD/desktop/ramble/cleanup.py), [FreeFlow](https://github.com/zachlatta/freeflow/blob/HEAD/Sources/PostProcessingService.swift).
4. **Ship all four Android surfaces**, so the user keeps Gboard if they want, and still has dictation where accessibility is blocked. Dictate's manifest is the template.
5. **On-device by default with Parakeet-class models, cloud as an option, automatic fallback.** Dictate's four power modes and 4-second fallback timeout; FluentFlow's five engines.
6. **Load the model while the user is speaking, and pre-warm the microphone.** Dictate 6.5.0; Handy #1283 shows what happens otherwise.
7. **Rules before models.** Deterministic pass for fillers, spoken punctuation, numbers, replacements and snippets; skip the language model for very short input. Ramble, Whispering, Whisper Writer, FluentFlow's Rust pipeline.
8. **Layered style system instead of a prompt box.** Base + tone + app category + dictionary + cursor context, with code and commands exempt from tone. [OpenWhispr `toneStyle.ts`](https://github.com/OpenWhispr/openwhispr/blob/HEAD/src/config/prompts/toneStyle.ts), [Amical package](https://github.com/amicalhq/amical/tree/HEAD/packages/prompts/src/formatting).
9. **Explicit trigger to leave cleanup mode.** A command word or a different gesture switches to "assistant" or "edit selected text"; plain dictation never executes. OpenWhispr agent name, Dictate command word, VoiceInk Rewrite template.
10. **Cursor-aware insertion.** Read text before and after the cursor; lowercase and drop the full stop mid-sentence; add a leading space when needed. Dictate 6.5.0, Amical, Ramble.
11. **Narrow accessibility event mask.** Do not subscribe to content-changed events; debounce; ignore your own window. [Dictate config](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/res/xml/accessibility_service_config.xml).
12. **Bubble that knows where it is.** Show only with a focused field or open keyboard, sit above the keyboard, hide on lock, per-app allow and deny lists, snooze. Ramble, Dictate, SyntaxAdi.
13. **Conservative, opt-in self-correction.** Only with an explicit spoken cue. [Amical `self-correction.ts`](https://github.com/amicalhq/amical/blob/HEAD/packages/prompts/src/formatting/self-correction.ts).
14. **Dictionary with three entry types** (term, mapping, natural-language rule), applied once after cleanup, with only bare terms passed to the recogniser. Tambourine, Whispering.
15. **Silence gating and hallucination filters.** VAD before recognition, prompt-echo detection, a phrase blocklist per language. Dictate #77 and #93, FluentFlow's 13-language list.
16. **Per-model segment lengths and long-form mode with end-of-turn detection.** Dictate #406, Smart Turn.
17. **Pipeline transparency.** One status line that says which engine ran, whether cleanup ran and where the audio went; a compare view of spoken versus inserted text; a counter of bytes sent. Whispering, Glosay, VoiceTypr.
18. **Push-to-talk gestures on the bubble.** Hold to talk, slide to cancel, drag up to lock hands-free; a mute gesture during hands-free. Dictate, FluidVoice.
19. **"Send it" and auto-submit**, off by default. Ramble, Handy.
20. **Extension points for power users.** Prompt templates with named placeholders, import and export of settings without secrets, an intent or hook that receives the text. VoiceInk placeholders, Handy hook, Dictate backup.
21. **Cost reducers for cloud users.** Trim silence, speed up audio, put static prompt text first for provider caching. Dictate, Amical.
22. **Privacy-visible build choices.** A fully offline flavour with no `INTERNET` permission; diagnostics that never contain the words. Offline Voice Input, Ramble.

---

# Design implications for Just Talk

Each item is an **[inference]** from the evidence above.

## Architecture

1. **One engine, four front doors.** Build a single dictation core (capture → VAD → recognition → rules → optional cleanup → insertion) and expose it through an accessibility bubble, a voice keyboard that returns to the previous keyboard, a `RecognitionService`, and the `RECOGNIZE_SPEECH` activity. A full keyboard is optional and expensive; Dictate needed a FlorisBoard fork to get one.
2. **Insertion is a subsystem with its own tests.** Implement the ladder in B.4 with a typed result per attempt (verified, failed, unproven, blocked password, no field, held). Allow at most one unverifiable write per dictation *(corrected 2026-12-24, addendum 14)*. Keep a compatibility test list of apps that are known to misbehave: WhatsApp (hint text), Chrome (address bar), Compose fields, Slack, Termux. Decide the password-field policy explicitly (the reference projects disagree: FluentFlow refuses, Dictate inserts but keeps it out of history), and treat a paste as destroying the user's clipboard, because a background service cannot read the old clip to restore it.
3. **History is the safety net.** Write audio and raw transcript to local storage before cleanup and insertion. Everything after that can be retried.
4. **Recognition runtime.** Start with sherpa-onnx (Apache-2.0, Kotlin API, already proven on Android by Dictate). Keep the engine behind an interface so transcribe.cpp can be added for GGUF 4-bit models and live streaming. Do not use FUTO code or TEN VAD. Pin model files by hash and re-test every quantized export on long, far-field recordings before shipping: the int8 Parakeet v3 bundle that sherpa-onnx distributed until 2026-12-14 dropped speech without any error (C.2).
5. **Default models.** Parakeet TDT v3 class for the 25 European languages, a Whisper model for the rest, and a small streaming English model (Moonshine Streaming or Parakeet Unified) for live preview. Download after install with a clear size label; offer a "lite" tier near 135–200 MB for low-memory phones.
6. **Cleanup tiers.** Tier 0 rules (always, offline). Tier 1 on-device small model through llama.cpp or LiteRT-LM (optional download; an opt-in beta, English only, enabled after a device self-test, because small models change clean text *(corrected 2026-12-24, addendum 15)*). Tier 2 cloud model with the user's key or Just Talk's service. Each tier has the validator and falls back to the tier below.
7. **CPU first.** Treat NPU acceleration as a later optimisation per chipset.

## Product and customization

8. **Works with zero setup.** Whispering's reasoning for refusing per-app styles is a warning, and so is the Offline Voice Input maintainer's refusal to add LLM cleanup at all (B.5). Defaults must be good without touching settings; customization is layered on top and every layer is optional.
9. **Styles as a matrix, prompts as an escape hatch.** Tone × app category × toggles (casual lowercase, no trailing full stop, dictated punctuation, numbers as digits), then an advanced editor with named placeholders for people who want it.
10. **Two clearly different modes.** Dictation never answers. A separate gesture or command word enters "edit selection" or "ask". Show the mode on the bubble.
11. **Bubble customization that matches or exceeds Dictate:** design, size, opacity, colour, position memory per app or per orientation, when to show, where to show, snooze, gestures.
12. **Trust features as first-class UI:** engine and destination shown per dictation, compare view, "nothing left this phone" indicator, offline-only switch.
13. **Controls users ask every project for:** pause, no length limit, undo last, retry, quick language switch, keep screen on, haptics and sounds, stop other audio while recording.

## Onboarding and distribution

14. **Onboarding must test, not just explain.** After each permission, run a live check (bubble appears over a sample field; text lands; microphone records) and name the fix when it fails: sideloaded "restricted settings", battery optimisation, Google voice typing still selected, service switched off by the system.
15. **Accessibility use needs a clear, narrow justification** in the store listing and in the app, with a non-accessibility path (voice keyboard) that keeps the app useful if the permission is refused or the service is killed.

## Competitive position

16. **The gap is integration quality, not a missing technology.** Dictate has breadth; FluidVoice has its own models and lists Android as in progress; OpenWhispr has brand and an Android app with limited features. Just Talk can lead on on-device cleanup, design and zero-setup defaults, where no Android project read here is strong. On insertion reliability and live preview the bar is already high: Dictate ships a verified insertion ladder (with known blind spots in terminals, self-drawn screens and address bars, addendum 14 §4) and on-device live transcription in ten languages, so Just Talk has to match that first and then exceed it. (The first pass called all four areas "weakest"; that overstated the gap.) *(corrected 2026-12-24, addendum 14)*

---

# Open questions / could not verify

1. **No independent Android latency benchmarks.** No measured end-of-speech-to-text times for Parakeet TDT v3, Fluid Speech Pro or Whisper on named phones were found, apart from one vendor table (Galaxy S23 Ultra, small model only) and a relative figure on a Galaxy A55. Just Talk needs its own benchmark on low, mid and high-end devices before choosing default models.
2. **Quantization quality on phone microphones.** Largely resolved in the second pass: the int8 loss was a real bug in sherpa-onnx's Parakeet v3 export (issue #4509), fixed on 2026-12-14 by keeping the convolutions in fp32 (PR #4510), which is also what the laptop benchmark's int8 model does. Still open: nobody here measured the fixed int8 or the 4-bit GGUF on Just Talk's own phone recordings, and the fix's author did not measure non-English WER.
3. **Model-card licences.** huggingface.co was unreachable. Licences for Parakeet v2, Parakeet Unified, Nemotron Unified, Parakeet-EOU, SenseVoice, Dolphin, GigaAM, Canary, Kroko, Cohere Transcribe 2 Nano, the punctuation models, and all language-model weights (Gemma, Qwen, FunctionGemma) were not verified at source. CC BY 4.0 for Parakeet TDT v3 is restated by two repositories.
4. **On-device cleanup latency on a phone.** Partly answered: addendum 15 §3.3 has phone timings for 270M–1B and 0.6B models. No phone-side quality benchmark exists *(corrected 2026-12-24, addendum 15)*.
5. **Store reviews and Reddit.** Play Store and Reddit pages were unreachable. User sentiment for FUTO, Dictate and OpenWhispr on Android comes from issue trackers (primary) and search snippets (secondary) only.
6. **FUTO Keyboard internals** (voice pipeline, fine-tune details) were not inspected, because the licence rules out reuse. FUTO Voice Input star count was not captured.
7. **Kõnele rewrite rules.** The documentation site was not reachable; the feature is known to exist but its format was not verified.
8. **Projects found but not inspected:** OSSFlow (GPL-3.0, Android 14+), "openless", "Wispr Board", Marmalade STT, ThomasWCode/DictationApp-Android, OpenTypeless, whisrs, Blurt internals, the contents of Voquill's Flutter `mobile/` folder (whether it has a keyboard or accessibility service), and Amical's Android app (not in the repository tree I read).
9. **MediaPipe LLM Inference status** (maintenance-only, superseded by LiteRT-LM) was confirmed in the second pass through a search summary of Google's Android guide. **NNAPI deprecation** (deprecated in Android 15) was likewise confirmed through a search summary of Google's NNAPI Migration Guide. Neither page was opened directly.
10. **Google Play policy** for accessibility-based dictation was not researched here; see report 08. The developer-verification requirement that WhisperIME's README warns about was corroborated only through search summaries in the second pass (see the note under the B.2 table); the exact dates, countries and the "advanced flow" for unregistered apps should be confirmed at source.
11. **Repository statistics** were read as page summaries and are rounded as GitHub displays them. Latest release tags for sherpa-onnx, whisper.cpp, llama.cpp and LiteRT-LM were not visible on the pages read.
12. **RNNoise, Vosk and android-vad licences** were not read.

---

## Verification log (second pass, 2026-12-23)

An independent fact-check that tried to refute the load-bearing claims above. Method: source files, licences, manifests and READMEs were downloaded again from `raw.githubusercontent.com` and searched directly (not summarised); GitHub issue, release and repository pages were read as page summaries; Android platform facts were checked in the AOSP mirror; everything outside GitHub was reachable only as search-result summaries and is marked "search summary". The text above was edited wherever a claim was wrong or stronger than its evidence; each edit says "second pass".

Verdicts: **confirmed** (primary source read directly, or independent corroboration), **partly** (only the stated part holds), **unverified** (could not corroborate), **contradicted** (evidence against; text corrected).

| # | Claim checked | Verdict | Evidence |
|---|---|---|---|
| 1 | Dictate Keyboard is Apache-2.0; one manifest declares the keyboard, an accessibility service with `foregroundServiceType="microphone"`, a `RecognitionService`, a `RECOGNIZE_SPEECH` activity and a voice keyboard; no `SYSTEM_ALERT_WINDOW`; service file is 1,603 lines; 372 stars / 152 forks / 1,082 commits; 6.5.0 on 26 Nov, 6.5.1 on 2 Dec | confirmed | [manifest](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/AndroidManifest.xml), [LICENSE](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/LICENSE), `wc -l` on the [service](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/kotlin/dev/patrickgold/florisboard/dictate/overlay/DictateAccessibilityService.kt), [repo page](https://github.com/DevEmperor/DictateKeyboard), [releases](https://github.com/DevEmperor/DictateKeyboard/releases). The manifest also declares `BLUETOOTH` (maxSdk 30), now listed |
| 2 | Dictate, Ramble and FluentFlow each implement the same ladder: accessibility input connection, then `ACTION_SET_TEXT`, then sensitive-flagged paste, with read-back | partly | True for Dictate (`commitTextIntoFocused`, steps 1–4) and Ramble (`insert`, `typeLikeAKeyboard`, `splice`, `pasteThenCheck`). **False for FluentFlow**: [`FluentAccessibilityService.kt`](https://github.com/ItzPhantomm/FluentFlow/blob/HEAD/android/app/src/main/java/com/fluentflow/app/overlay/FluentAccessibilityService.kt) has no input-connection code, its [service config](https://github.com/ItzPhantomm/FluentFlow/blob/HEAD/android/app/src/main/res/xml/accessibility_service_config.xml) lacks `flagInputMethodEditor`, its paste is not flagged sensitive, and `isStuckOff()` is a service-liveness check, not a read-back. Summary item 2 and B.4 corrected |
| 3 | The input-connection commit can "succeed" while the field stays unchanged (Dictate #156, #161, #277; #132 removed, it is a model-list bug *(corrected 2026-12-24, addendum 14)*) | confirmed | Dictate source comments at the cited issue numbers; AOSP API shows `AccessibilityInputConnection.commitText` returns `void` ([current.txt, Android 13](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/api/current.txt)) |
| 4 | `InputMethod.AccessibilityInputConnection`, `FLAG_INPUT_METHOD_EDITOR` and `ClipDescription.EXTRA_IS_SENSITIVE` are API 33 | confirmed | Present in AOSP `android-13.0.0_r1` `core/api/current.txt`, absent from `android-12.1.0_r1`. First pass had this from a search summary only |
| 5 | Dictate's accessibility config deliberately omits `typeWindowContentChanged` because of per-keystroke lag (#222) | confirmed | Comment and event list in [accessibility_service_config.xml](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/src/main/res/xml/accessibility_service_config.xml) |
| 6 | Gboard and Samsung Keyboard do not hand their mic key to third-party voice input; HeliBoard, FlorisBoard, AnySoftKeyboard do; SwiftKey needs a setting changed | confirmed (developer statements) | Three project READMEs agree: [Offline Voice Input](https://github.com/notune/android_transcribe_app/blob/HEAD/README.md), [FUTO Voice Input](https://github.com/futo-org/voice-input/blob/HEAD/README.md), [soniqo](https://github.com/soniqo/speech-android/blob/HEAD/README.md). No statement from Google or Samsung was found; a fresh search found no working workaround |
| 7 | FUTO code cannot be reused commercially; "Proprietary license" (#12) open since 2023-10-09 and top by reactions | partly | Voice Input: Source First 1.0, non-commercial use and modification ([LICENSE.md](https://github.com/futo-org/voice-input/blob/HEAD/LICENSE.md)). Keyboard: the file is headed "1.1-kb" and says "You may use the software for any purpose" but modify and distribute only non-commercially ([LICENSE.md](https://github.com/futo-org/android-keyboard/blob/HEAD/LICENSE.md)). Reuse conclusion holds; wording corrected. Issue #12 confirmed on the [issue list](https://github.com/futo-org/voice-input/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc) |
| 8 | FUTO Voice Input runs "whisper.cpp, WebRTC VAD"; FUTO Keyboard runs "whisper.cpp with FUTO fine-tunes" | partly | Voice Input README now says "Whisper, Parakeet, asr4all are currently supported" and credits whisper.cpp and WebRTC VAD. The keyboard's engine is not described in its repository page; cell marked not verified |
| 9 | sherpa-onnx: Apache-2.0, Kotlin and Java APIs, QNN and RKNN, 16.8k stars; Dictate vendors 1.13.3 with a 25-model catalogue | confirmed | [LICENSE](https://github.com/k2-fsa/sherpa-onnx/blob/HEAD/LICENSE), [README](https://github.com/k2-fsa/sherpa-onnx/blob/HEAD/README.md), Dictate [`app/build.gradle.kts`](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/app/build.gradle.kts) (`sherpa-onnx-1.13.3.jar`), [issue #406](https://github.com/DevEmperor/DictateKeyboard/issues/406). Note: upstream is at 2.0.x according to issue #4509, so Dictate's vendored copy is old |
| 10 | transcribe.cpp: MIT, "16 model families and 60+ variants, streaming and batch", README silent on Android; Offline Voice Input ships it with a 486 MB 4-bit Parakeet Ultra and no `INTERNET` permission | confirmed | [README](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/README.md), [LICENSE](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/LICENSE), Offline Voice Input [manifest](https://github.com/notune/android_transcribe_app/blob/HEAD/app/src/main/AndroidManifest.xml) (`INTERNET` with `tools:node="remove"`). Nuance added: the model is in the Play and "complete" editions, not the F-Droid one |
| 11 | Parakeet TDT v3: 627M parameters, 25 languages, 740 MB Q8, 892 MB int8, 1.94% WER, CC BY 4.0 | confirmed, with a licence caveat | [transcribe.cpp parakeet.md](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/docs/models/parakeet.md), [int8 benchmark](https://github.com/mironable/parakeet-int8-bench). NVIDIA's card: 600M, 1.93%, CC BY 4.0 on Hugging Face and NGC; one NVIDIA page cites its open model licence (search summary) |
| 12 | Laptop int8 benchmark: RTF 0.028 vs 0.059, WER 1.93% unchanged, peak memory 3,070 → 1,886 MB, load 5.1 → 1.1 s | confirmed | [mironable/parakeet-int8-bench README](https://github.com/mironable/parakeet-int8-bench/blob/HEAD/README.md); single author, Apple M1 Pro, 300 clips per set |
| 13 | "A separate, unverified report says int8 Parakeet loses far-field speech" | confirmed and upgraded | sherpa-onnx [#4509](https://github.com/k2-fsa/sherpa-onnx/issues/4509) (13 vs 60 words) and merged PR [#4510](https://github.com/k2-fsa/sherpa-onnx/pull/4510) (2026-12-14). C.1, C.2, implication 4 and open question 2 rewritten |
| 14 | Dictate #406: catalogue 21 → 25, per-family segment lengths, Nemotron / Qwen3-ASR / Whisper turbo rejected, QNN SenseVoice 5-second window | confirmed | [Issue #406](https://github.com/DevEmperor/DictateKeyboard/issues/406), opened 2026-09-18, closed 2026-09-21 |
| 15 | Dictate 6.5.0: Fluid Speech Pro German 5.73 → 4.66%, English 6.70 → 5.54%, 4–16% slower on a Galaxy A55; model loads while speaking; 4-second fallback; "44 in 144 to none" | confirmed | [Release v6.5.0](https://github.com/DevEmperor/DictateKeyboard/releases/tag/v6.5.0). Context added: 44/144 refers to the prompt path and is the maintainer's own, unpublished test; WER figures are the maintainer's measurements |
| 16 | How the default cleanup prompts of Handy, OpenWhispr, FreeFlow, Amical, Ramble (MIT) and Tambourine, VoiceInk, Voquill, SyntaxAdi work | confirmed | Each prompt was read in the cited file at HEAD (`settings.rs`, `prompts.json`, `toneStyle.ts`, `PostProcessingService.swift`, `render.ts`, `self-correction.ts`, `cleanup.py`, `llm.py`, `PromptTemplates.swift`, `prompt.utils.ts`, `Constants.kt`). Ramble's `_accept` thresholds (0.5×, 1.25× + 15, 0.6 overlap, ≤ 3 words, temperature 0, 6 s) confirmed. The prompt text itself was replaced by descriptions on 2026-12-24 |
| 17 | TEN VAD is Apache-2.0 plus a non-compete naming Agora; Silero VAD is MIT, about 2 MB, under 1 ms per 30 ms chunk | confirmed | [TEN VAD LICENSE](https://github.com/TEN-framework/ten-vad/blob/HEAD/LICENSE), [Silero README](https://github.com/snakers4/silero-vad/blob/HEAD/README.md) and LICENSE |
| 18 | Smart Turn: BSD 2-clause, 8 MB int8, 23 languages, Whisper Tiny base, about 8M parameters | confirmed | [README](https://github.com/pipecat-ai/smart-turn/blob/HEAD/README.md) (now titled "Smart Turn v3.2") and LICENSE |
| 19 | llama.cpp Android binding collects tokens in a Kotlin `Flow`; LiteRT-LM Kotlin API is "Stable" for "Android apps & JVM" with GPU and NPU acceleration | confirmed | [llama.cpp docs/android.md](https://github.com/ggml-org/llama.cpp/blob/HEAD/docs/android.md), [LiteRT-LM README](https://github.com/google-ai-edge/LiteRT-LM/blob/HEAD/README.md) |
| 20 | ONNX Runtime: QNN HTP backend "only supports quantized models"; NNAPI may fall back to the slower "nnapi-reference" CPU path | confirmed | [QNN doc](https://github.com/microsoft/onnxruntime/blob/gh-pages/docs/execution-providers/QNN-ExecutionProvider.md), [NNAPI doc](https://github.com/microsoft/onnxruntime/blob/gh-pages/docs/execution-providers/NNAPI-ExecutionProvider.md). Added: NNAPI deprecated in Android 15 (search summary of Google's guide) |
| 21 | whisper.cpp: "I recommend the tiny or base models for running on an Android device"; memory about 273 / 388 / 852 MB | confirmed | [whisper.android README](https://github.com/ggml-org/whisper.cpp/blob/HEAD/examples/whisper.android/README.md), [README table](https://github.com/ggml-org/whisper.cpp/blob/HEAD/README.md) |
| 22 | FluidVoice: Android "In progress" with waitlist; GPL-3.0 since 2026-02-23; Ripple about 600 MB, Splash about 750 MB; 250 ms tap | confirmed | [README](https://github.com/altic-dev/FluidVoice/blob/HEAD/README.md). The repository description says "Windows, iOS, Android, Linux - Beta ready!"; noted |
| 23 | Fluid Speech Pro "ranked first among open models under 1B parameters on the Open ASR Leaderboard" | unverified | Vendor's own statement and submission (README, vendor blog and model card via search summary). No independent ranking was found. Text now says so |
| 24 | OpenWhispr: Android app on Google Play (`com.gizmolabs.openwhispr`), Expo + whisper.rn, provider setup iOS-only, 2,000 hosted words per week | confirmed | [mobile README](https://github.com/OpenWhispr/openwhispr/blob/HEAD/openwhispr-mobile/README.md), [README](https://github.com/OpenWhispr/openwhispr/blob/HEAD/README.md) |
| 25 | Whispering "removed per-app styles and prompt chains" | partly | README: per-app style reading is "Refused"; chains ("transformations and recipes") were "removed". The reasons are paraphrased in summary item 8 |
| 26 | Dictate "supports Android 6 and later" | contradicted | [`gradle.properties`](https://github.com/DevEmperor/DictateKeyboard/blob/HEAD/gradle.properties): `projectMinSdk=26` (Android 8.0). The README does not state a minimum. Corrected |
| 27 | Dictate: "Encrypted backup that leaves API keys out (AES-256-GCM, PBKDF2 with 600,000 rounds)" | partly | README: an archive can be made without keys. 6.5.0 release notes: "A backup can carry the API keys, behind a password", "AES-256-GCM in 1 MiB chunks, PBKDF2 at 600,000 rounds". The encryption is for the backup that includes keys. Corrected; code not read |
| 28 | "All three refuse to insert when `isPassword` is true" | contradicted | Only FluentFlow (and SyntaxAdi) refuse. Dictate inserts and excludes the dictation from history (`focusedFieldIsPasswordNow`, #383). Ramble inserts and skips verification (`stuck()` returns true for password fields). Corrected |
| 29 | "`TYPE_ACCESSIBILITY_OVERLAY` is what Dictate, Ramble and FluentFlow all do" | contradicted for FluentFlow | FluentFlow's [`FloatingBubbleService.kt`](https://github.com/ItzPhantomm/FluentFlow/blob/HEAD/android/app/src/main/java/com/fluentflow/app/overlay/FloatingBubbleService.kt) uses `TYPE_APPLICATION_OVERLAY` and its manifest declares `SYSTEM_ALERT_WINDOW`. Dictate, Ramble and SyntaxAdi use the accessibility overlay. B.1, B.2 and C.6 corrected |
| 30 | A sensitive-flagged clip "does not appear in clipboard previews or history"; projects "restore the previous clip" | partly | The flag hides the system preview only; Dictate's source says OEM clipboard history is outside an app's control. Restoring needs a clipboard read that Android 10+ denies to background apps (AOSP [`ClipboardService.clipboardAccessAllowed`](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/clipboard/ClipboardService.java)). Caveat added |
| 31 | Parakeet-EOU 120M is English-only; RTF 0.21 and 232 MB peak on a Galaxy S23 Ultra | partly | Speed and memory confirmed in the [soniqo README](https://github.com/soniqo/speech-android/blob/HEAD/README.md) (vendor's own table). Languages: the README lists 25, not English only. Corrected |
| 32 | SyntaxAdi/OpenWispr is MIT; README documents bubble size 40–100 dp, opacity 20–100%, 15–600 s, snooze presets | partly | The values are in [`Constants.kt`](https://github.com/SyntaxAdi/OpenWispr/blob/HEAD/app/src/main/java/com/openwispr/util/Constants.kt), not the README. No licence file exists in the repository. Citation corrected; moved to "ideas only" in C.7 |
| 33 | Handy: 43.7k stars / 4.2k forks; #502 open with 94 comments; #1283, #1332, #429, #439, #2546, #2727 as described | confirmed | [Repo page](https://github.com/cjpais/Handy), [issues by reactions](https://github.com/cjpais/Handy/issues?q=is%3Aissue+sort%3Areactions-%2B1-desc). Three titles had been reworded inside quotation marks; replaced with the exact titles. Added: #171 (Android app question) is fourth by reactions |
| 34 | Android user requests listed in B.5 (FUTO Voice Input, WhisperIME, Transcribro, Offline Voice Input, Dictate issue titles, states and numbers) | confirmed for titles | All five issue lists re-read. Only titles were read. Some titles had been reworded; fixed. Offline Voice Input #15 was closed as "not planned"; maintainer's reason added |
| 35 | WhisperIME's README warns the app will stop working on certified devices because of Google's developer-verification rule | confirmed as the README's statement | [README](https://github.com/woheller69/whisperIME/blob/HEAD/README.md), paraphrased under the B.2 table. Google's programme itself (enforcement from 2026-09-30 in four countries, global in 2027, advanced flow for unregistered apps) is from search summaries of Google and press pages and was not read at source |
| 36 | Hacker News quotations about Handy and Parakeet v3 | unverified | Two search summaries confirm the thread and the sentiment but not the exact words. Quotation marks removed; paraphrase kept |
| 37 | Qualcomm AI Hub: Whisper-Base encoder 26.9 ms on a Galaxy S24; Whisper-Small encoder 81.8 ms | partly | 26.892 ms found for one Whisper-Base card (QNN context binary). 81.8 ms not found; other Qualcomm cards show 146–204 ms (Base-En) and 532–587 ms (Small-En) on the same phone (search summaries). The 81.8 ms figure was removed |
| 38 | FUTO Voice Input Play Store reviews: repeated text, weak language detection, 30-second limit, Slack insertion, a reviewer who "switched to Wispr Board" | partly, weak | A second search summary shows the repeated-text, Slack and "Wispr Board" reviews. Language detection and the 30-second limit were not found in reviews. Store page never opened; text now says so |
| 39 | MediaPipe LLM Inference is maintenance-only, LiteRT-LM is the successor | confirmed (search summary of Google's guide) | developers.google.com Android guide: "maintenance-only mode", migrate to the LiteRT-LM Kotlin API |
| 40 | Moonshine: code and models MIT, except legacy non-streaming non-English models under a non-commercial licence; streaming tiny / small / medium 50 / 199 / 296 MB, 4.52 / 2.54 / 2.16% WER | confirmed | [Moonshine LICENSE](https://github.com/moonshine-ai/moonshine/blob/HEAD/LICENSE), [transcribe.cpp doc](https://github.com/handy-computer/transcribe.cpp/blob/HEAD/docs/models/moonshine-streaming.md) |
| 41 | Licence matrix (C.7) | confirmed, one exception | Licence files read directly for Handy, OpenWhispr, FreeFlow, Amical, Vibe, OpenSuperWhisper, WhisperIME, Ramble, Notype, bubble, Blurt, whisrs, OpenTypeless, transcribe.cpp, whisper.cpp, llama.cpp, Silero VAD, GTCRN (MIT); Dictate, Offline Voice Input, FluentFlow, Kõnele, sherpa-onnx, LiteRT-LM, soniqo, Floating-Bubble-View, compose-overlay-window (Apache-2.0); Transcribro (ISC); Smart Turn (BSD-2); FluidVoice, VoiceInk, HeliBoard, Sayboard, nerd-dictation, Whisper Writer, whisper-to-input (GPL-3.0); Epicenter, Tambourine, VoiceTypr, Voquill (AGPL-3.0). Exception: SyntaxAdi/OpenWispr has no licence file |
| 42 | Wispr Flow on Android is a floating bubble that depends on the accessibility permission | confirmed (search summary of Wispr's help pages and press) | Wispr help articles describe the "Flow Bubble" and an accessibility grant "required to insert dictations"; launch coverage dated 2026-02-23 |
| 43 | Accessibility services are restricted for sideloaded apps on Android 13+ | confirmed (press and vendor support pages via search summary) | "Restricted settings" described consistently by several independent outlets; SyntaxAdi's README documents the same block for its APK. Not read on an official Google page |

### Internal contradictions found and fixed

- Summary item 2 said three projects use the input connection; B.4's own table gave FluentFlow only "Accessibility injection". FluentFlow does not use it.
- B.1 listed FluentFlow as an accessibility floating button and C.6 said it draws an accessibility overlay; its manifest and bubble service show a system overlay with `SYSTEM_ALERT_WINDOW`.
- B.5 lists live on-device streaming (#233) among Dictate users' requests without saying that the Dictate README already advertises on-device live transcription. Noted in B.3.
- Design implication 16 called insertion reliability and live preview areas "where current Android projects are weakest", against the report's own account of Dictate. Reworded.
- The quantization section set a laptop benchmark ("int8 is fine") against a "conflicting report". They agree once the upstream bug is understood: int8 is fine when convolutions stay fp32.

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | Summary item 2; B.4 intro; Specific bugs item 1; complaint table; ranked idea 1; design implications 2 and 16; log row 3 | Ladder with set-text second and "read the field back" as proof → three outcomes, text-changed event as first witness, paste only after proven failure, set-text only into an empty field, one unverifiable write at most | 14 |
| C2 | Specific bugs item 1; complaint table; log row 3 | Dictate #132 removed from the insertion bugs (it is an OpenRouter model-list bug); the real issue list given | 14 |
| C3 | Cleanup latency gap; design implication 6; open question 4 | "No phone latency figures" → figures exist. On-device model tier → opt-in beta, English only, after a self-test | 15 |

### Edits for publication (2026-12-24)

| # | What changed |
|---|---|
| P1 | A.3: every reproduced prompt replaced by a description with a link; log row 16 reworded |
| P2 | Long README quotations (Whispering, FluidVoice, WhisperIME) paraphrased |
| P3 | Framing: Part A title, scope and purpose lines reworded; notes about how the research was run removed |

### Source credibility

- **Strong (read directly at HEAD on 2026-12-23):** source files, manifests, licence files and READMEs of Dictate Keyboard, Ramble, FluentFlow, SyntaxAdi/OpenWispr, Offline Voice Input, FUTO Voice Input, Handy, OpenWhispr, FreeFlow, Amical, VoiceInk, Tambourine, Whispering, Voquill, FluidVoice, sherpa-onnx, transcribe.cpp, whisper.cpp, Moonshine, soniqo, llama.cpp, LiteRT-LM, ONNX Runtime docs, TEN VAD, Silero VAD, Smart Turn, and the AOSP mirror for platform APIs. HEAD moves; none of these links is pinned to a commit.
- **Good but summarised:** GitHub issue lists, single issues, release notes and star counts were read as page summaries. Numbers and titles matched across two passes, but long quotations from release notes were returned in fragments.
- **Single-developer evidence, treat as anecdote:** Ramble (0 stars, 29 commits) and FluentFlow (7 stars, 32 commits) are small projects. They show that a design is possible, not that it is reliable at scale. Dictate Keyboard is the only Android reference here that is a maintained, paid Play Store app, and almost all the insertion lessons come from its one maintainer's code comments.
- **Vendor self-measurement:** Fluid Speech Pro's leaderboard rank and WER (FluidVoice), the Fluid Speech Pro vs Parakeet Ultra WER and Galaxy A55 speed and the "44 in 144" figure (Dictate's maintainer), Galaxy S23 Ultra speed and memory (soniqo), "under 4 MB" and Keystore encryption (SyntaxAdi README), model WER tables (transcribe.cpp's own ports), Qualcomm AI Hub profiles. None was reproduced.
- **Single-author benchmarks:** `mironable/parakeet-int8-bench` (one laptop, 300 clips per set) and the sherpa-onnx #4509 / #4510 measurements (one reporter, English only, though the fix was approved and merged by the sherpa-onnx maintainer).
- **Weak (search summaries of pages that could not be opened):** Hacker News comments, Play Store reviews of FUTO Voice Input, Hugging Face model cards, Qualcomm AI Hub, Google's developer-verification, MediaPipe and NNAPI pages, Wispr Flow help pages, press coverage of Android "restricted settings". Use them as pointers only; anything a design decision depends on should be re-read at source.
- **Developer statements about other companies' products:** the claims that Gboard and Samsung Keyboard ignore third-party voice input, and WhisperIME's statement about Google's developer verification, are the open-source developers' own descriptions. They are consistent across projects but are not confirmed by Google or Samsung.
