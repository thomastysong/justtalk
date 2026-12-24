# 09 — Speech-to-text and LLM post-processing stack for Just Talk (Android), state of the art December 2026

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

Research date: 23 December 2026. Track 09 of the Just Talk research set. Scope: which speech recognisers, clean-up models and supporting audio components an Android-only dictation app can use today, what they cost, how fast and accurate they are on phones, and what default stack Just Talk should ship.

## 0. How to read this report (provenance and limits)

**Evidence tags used on every non-obvious claim**

| Tag | Meaning |
|---|---|
| **[primary]** | First-party source that I read directly: a repository file, release page, issue or pull request on github.com / raw.githubusercontent.com. |
| **[primary·s]** | First-party page (vendor pricing page, vendor docs, model card, vendor blog) whose content was seen **only through a search-engine summary**. Only GitHub-hosted pages could be read directly for this report. Treat every number as "needs one direct re-check before it is hard-coded". |
| **[secondary]** | Press, third-party blogs, community benchmarks, forum posts, other people's pull requests. Also seen through search summaries unless the link is on github.com. |
| **[inference]** | My own reasoning or arithmetic from the cited facts. |

**Limits that matter**

- Prices and model names in speech AI changed several times in 2026. Every price below carries the date I saw it (December 2026) and should be re-checked on the vendor page before launch.
- Benchmarks from different sources are **not comparable** with each other: different audio, different scoring, different hardware. I say which benchmark each number comes from.
- Anything dated before mid-2026 is flagged *(stale?)*.
- Nothing here was measured on a device. Section 8 lists what could not be verified.

---

## 1. Executive summary

1. **A phone can now run dictation-grade speech recognition fully offline.** NVIDIA Parakeet TDT 0.6b v3 (int8, about 640 MiB download, 25 European languages, punctuation and capitals built in) decodes at 0.085–0.15× real time on a mid-range Snapdragon 6 Gen 3 phone and scored 7.4–7.7% word error rate (WER) on 150 Polish FLEURS clips against 16.6% for Whisper small, according to an outside contributor's draft pull request to FUTO Keyboard ([PR #2464, 14–15 Dec 2026](https://github.com/futo-org/android-keyboard/pull/2464); the maintainer closed it unmerged, saying FUTO has already done its own Parakeet work for its voice-input app) [secondary; one person's measurements, not FUTO's]. A separate single-author phone benchmark on a 2021 Snapdragon 870 asked whether one model can serve English and Spanish live and concludes "one model can serve both languages live on this phone, and it is Parakeet" (Parakeet TDT 0.6b v3 int8; measured 23–25 Sep 2026) ([davamix/ondevice-streaming-asr-bench](https://github.com/davamix/ondevice-streaming-asr-bench)) [primary].
2. **The cost is memory, not speed.** Parakeet v3 peaks at roughly 0.8–1.2 GB of RAM while decoding (same two sources), and one Android app refuses to offer it below 4.5 GiB of reported RAM ([Omi PR #26985, merged 2 Dec 2026](https://github.com/BasedHardware/omi/pull/26985)) [secondary]; that PR calls the 4.5 GiB gate "a policy estimate" and states that on-device speed and peak memory were "not measured for any model". A low-memory fallback is required.
3. **Moonshine v2 streaming is the best small, permissively licensed live model.** MIT licence, 78–416 MB, 92 / 234 / 420 ms response latency on a Pixel 10a for Tiny / Small / Medium, and run-time key-term biasing ([Moonshine docs](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/available-models.md)) [primary]. Its language list is short: 8 languages have MIT streaming models (English, Spanish, German, Arabic, Japanese, Mandarin, Tagalog, Vietnamese); Korean and Ukrainian exist only as non-commercial "Community License" models, so the often-quoted "10 languages" is 8 for a shipping app.
4. **Whisper is no longer the default choice on a phone.** It hallucinates text on silence, needs a 30-second window, and Whisper small took about 2.4–2.8 s to finalise text on the Snapdragon 870 benchmark ([davamix results](https://github.com/davamix/ondevice-streaming-asr-bench/blob/main/results/README.md)) [primary]. It stays useful as the wide-language fallback (99 languages) and on Snapdragon NPUs, where the large-v3-turbo encoder runs in 122–300 ms ([Qualcomm AI Hub perf data](https://github.com/quic/ai-hub-models/tree/main/src/qai_hub_models/models)) [primary].
5. **Cloud speech recognition is now cheap enough that price is not the constraint.** Groq Whisper large-v3-turbo is $0.04 per audio hour (10-second minimum per request), Soniox real-time $0.12/h, xAI streaming $0.20/h, ElevenLabs Scribe real-time $0.22/h (older pages and several aggregators still show $0.39/h), Deepgram Nova-3 streaming $0.29/h (described as a promotional rate by third-party trackers), OpenAI gpt-transcribe $0.27/h (sources in section 3) [primary·s]. A heavy user who speaks 30 minutes a day costs between about $0.60 and $4.40 a month in speech recognition at these rates (15 audio hours × $0.04–0.29) [inference].
6. **Clean-up LLMs are cheaper still.** Claude Haiku 5.5 and OpenAI GPT-6 Luna both list at $0.10 per million input tokens and $0.50 per million output tokens; clean-up of one minute of speech costs roughly $0.0003–0.0005 (section 4) [inference from primary prices].
7. **The best dictation-specific benchmark available shows that ordinary WER rankings hide the failures users complain about.** In a November 2026 study of 11 live streaming systems, two systems with almost identical WER on quiet English (7.4% and 7.3%) scored 34.7% and 8.8% on whispered speech ([heylemon-ai/streaming-dictation-asr](https://github.com/heylemon-ai/streaming-dictation-asr)) [primary]. Caveat: the whispered set is 16 clips from one speaker (95% interval for the 34.7% figure: 19.2–60.2%); the authors repeated the test on 107 EARS speakers, where the same four systems again lost whispered words (AssemblyAI about 7%, Zoom 23%, Qwen 31%) while Gemini, ElevenLabs, Meta, GPT-Live and Realtime Whisper changed by less than one point. The authors work for a company that makes dictation software.
8. **The voice activity detector can destroy whispered speech.** Putting a Silero VAD gate that *drops* non-speech in front of Whisper raised whispered WER from 10.1% to 51.4%; the same gate with TEN VAD gave 10.7% (same study; on the 107-speaker EARS set the figures were 11.5% → 38.3% with Silero and 14.4% with TEN) [primary]. Just Talk must never use a VAD to discard audio in push-to-talk mode.
9. **Clean-up models fail in specific, repeatable ways:** they answer a spoken question instead of transcribing it, summarise, invent clauses, and leak context into the output ([dictation-from-scratch, Oct 2026](https://github.com/DenisAmbrosov/dictation-from-scratch)) [primary for its own measurements]. These are the same kinds of failure that users describe in Wispr Flow's "it changed my meaning" complaints (see `03-complaints-general.md`, complaint rank 3) [inference: the write-up tested its own pipeline (a Qwen model on Groq), not Wispr Flow].
10. **Two cloud recognisers now have clean-up built in,** which removes the second network call: ElevenLabs Scribe with `no_verbatim` (quiet-English WER 5.1% against 12.8% verbatim, median wait 395 ms) and Gemini 3.5 Transcribe "Smart" (3.9% against 6.9%, 434 ms) (heylemon study) [primary]. Both made some Arabic dialects clearly worse, so they must be opt-in per language.
11. **Gemini Nano cannot be the clean-up engine behind a keyboard or bubble.** Google's ML Kit GenAI documentation says inference is allowed only when the calling app is the top foreground app (error `BACKGROUND_USE_BLOCKED`; the API reference adds that the same code can also mean the app is out of quota), and there are per-app quotas ([ML Kit GenAI error reference](https://developers.google.com/android/reference/com/google/mlkit/genai/common/GenAiException.ErrorCode)) [primary·s]. A dictation bubble runs while *another* app is in the foreground, and a visible keyboard counts as background too: a call from an input method on a Galaxy S25 Ultra (Android 16) was refused in 13 ms, by one developer's report (addendum 15 §3.7). The overlay case is untested. Just Talk should bundle its own runtime and use Gemini Nano only inside its own screens *(corrected 2026-12-24, addendum 15)*.
12. **Recommended defaults** (section 6): offline tier = Parakeet TDT v3 through sherpa-onnx with Moonshine v2 as the low-memory and live-preview model; hybrid tier = local live preview plus Groq or Soniox final text plus a Haiku-class clean-up; maximum-quality tier = a streaming recogniser chosen per user (ElevenLabs Scribe or OpenAI gpt-live-transcribe) with key terms from the personal dictionary.

---

## 2. Part A — On-device speech-to-text on Android

### 2.1 Runtimes

| Runtime | What it is | Licence | Android status (Dec 2026) | Source |
|---|---|---|---|---|
| **sherpa-onnx** v2.0.4 (9 Dec 2026) | C++ engine on ONNX Runtime with Kotlin/Java API. Runs Parakeet/NeMo transducers, Nemotron streaming, Zipformer, Moonshine v1/v2, Whisper, SenseVoice, Qwen3-ASR, Cohere Transcribe, Canary, Vosk (new in v2.0.4), plus VAD, punctuation, speech enhancement, language ID, keyword spotting, speaker ID. | Apache-2.0 | First-class; reproducible F-Droid AAR builds since v2.0.0 (23 Oct 2026); Qualcomm QNN NPU path for SM8350 and newer. | [repo](https://github.com/k2-fsa/sherpa-onnx), [releases](https://github.com/k2-fsa/sherpa-onnx/releases), [docs source](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx) [primary] |
| **whisper.cpp** | C/C++ Whisper on ggml; Vulkan GPU; built-in Silero VAD (`--vad`, v6.2.0 model). | MIT | Example app `examples/whisper.android`; used by FUTO keyboard. | [repo](https://github.com/ggml-org/whisper.cpp) [primary] |
| **Moonshine Voice** | Moonshine AI's own library on ONNX Runtime. Ships CPU-only on purpose: the authors measured that NNAPI/Core ML delegates fragment the graph and do not help. | MIT (code) | Android supported. | [execution-providers doc](https://github.com/moonshine-ai/moonshine/blob/main/docs/execution-providers.md) [primary] |
| **Qualcomm AI Hub models** (QAIRT 2.51) | Pre-compiled models for Snapdragon NPUs with published per-device timings. | Repository code BSD-3-Clause (checked in second pass); each model keeps its own licence (Parakeet weights CC-BY-4.0) | Whisper tiny→large-v3-turbo (float and quantised), Distil-Whisper, Parakeet-TDT-0.6B-v3, Zipformer listed. | [quic/ai-hub-models](https://github.com/quic/ai-hub-models) [primary] |
| **LiteRT / LiteRT-LM** v0.21.0 | Google's on-device runtime; LiteRT-LM is the LLM layer (Kotlin API stable) and can take audio input for Gemma 4. | Apache-2.0 | Qualcomm and MediaTek NPU paths. | [LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM) [primary] |
| **transcribe.cpp** | GGUF speech runtime (MIT), second reusable Android runtime found by the open-source track. | MIT | See `06-open-source-landscape.md`. | sibling report [secondary] |

### 2.2 Model comparison

Sizes are download sizes of the quantised build that an Android app would ship. "RSS" is peak resident memory of the whole test process. WER figures name their benchmark; do not compare across benchmarks.

| Model | Download | Peak RAM | Speed on phones | Accuracy | Languages | Streaming? | Punctuation / capitals | Word biasing | Licence |
|---|---|---|---|---|---|---|---|---|---|
| **Parakeet TDT 0.6b v3** (int8, sherpa-onnx) | 640.4 MiB in three ONNX files (encoder 622–623 MB, decoder 11–12 MB, joiner 6.1 MB); 670–672 MB on disk with tokens ([sherpa docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx), [issue #4557](https://github.com/k2-fsa/sherpa-onnx/issues/4557)) [primary] | 1,002–1,034 MB (Snapdragon 870) [primary: davamix]; 830–890 MB during decode, high-water 1.17 GB (Snapdragon 6 Gen 3, 6 GB) [secondary: contributor PR #2464 to FUTO Keyboard, closed unmerged] | One-shot decode RTF 0.085–0.15, 4 threads, warm (Snapdragon 6 Gen 3); 0.69 s for a 4.7 s clip on a Galaxy A36; first load 4–7 s [secondary: same PR]. Live-feed sustained RTF 0.59–0.61 over 6 minutes, +1.5–2.5 °C (Snapdragon 870) [primary: davamix]. NPU: encoder 39.7 ms (Galaxy S25), 32.4 ms (S26) per ~13 s window [primary: Qualcomm] | Open ASR English average 6.34% WER; multilingual averages 11.97% FLEURS, 7.83% MLS, 11.98% CoVoST (the three multilingual figures were seen attributed to v3 only via a third-party page and need a direct check on the card) ([model card](https://huggingface.co/nvidia/parakeet-tdt-0.6b-v3)) [primary·s]. Phone bench: English clean 4.97%, noisy 9.34%, Spanish 4.47% [primary: davamix] | 25 European languages, automatic language detection | No (offline model; live text by re-decoding VAD segments) | Yes | sherpa-onnx source supports `modified_beam_search` with hot-words for NeMo transducers, TDT included (see 5.6); the accuracy effect on this model has not been measured | CC-BY-4.0 |
| **Parakeet Unified EN 0.6b** (int8) | encoder 624 MB ([sherpa docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx)) [primary]; 731 MB as packaged by Whispering (sibling report 06) | not measured | not measured on phones | not captured | English | sherpa-onnx ONNX is non-streaming; "buffered streaming" fix in v2.0.2 | Yes | as above | not captured |
| **Nemotron Speech Streaming EN 0.6b** (int8, 25 Apr 2026) | encoder 623 MB | not measured | Chunk sizes 80 / 160 / 560 / 1,120 ms | not captured | English | **Yes, true streaming** | not captured | as above | not captured |
| **Nemotron 3.5 ASR Streaming 0.6b multilingual** (11 Jun 2026) | encoder 627 MB | not measured | not measured on phones | not captured | 40 language-locales: 19 "transcription-ready" (includes en, es, fr, it, pt, nl, de, tr, ru, ar, hi, ja, ko, vi, uk), 13 broad-coverage, 8 adaptation-ready; automatic language detection ([sherpa docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx)) [primary] | **Yes** | not captured | as above | not captured |
| **Moonshine v2 Medium Streaming** (EN, 245M params) | 416 MB [primary: davamix] | 967 MB | Pixel 10a response latency 420 ms; Raspberry Pi 5 802 ms ([Moonshine docs](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/available-models.md)) [primary]. Snapdragon 870: final-text delay 515–749 ms, RTF 0.78–0.81, +3.5 °C [primary: davamix] | Open ASR 8-set average 6.65% (float); LibriSpeech test-clean 2.17% quantised ([accuracy doc](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/accuracy.md)). Phone bench 4.71% clean / 7.02% noisy | English | **Yes** (incremental encoder with caching) | Yes | **Yes**: `keyterms` list and `context` passage (up to 200 auto-extracted terms), changeable mid-stream; "up to a 40% reduction in errors with no latency cost" ([domain-customization doc](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/domain-customization.md)) | MIT |
| **Moonshine v2 Small Streaming** (123M) | 224 MB (EN), 122 MB (ES) | 730 MB (EN), 640 MB (ES) | Pixel 10a 234 ms; Snapdragon 870 delay 199–478 ms, RTF 0.70–0.73 | Open ASR 7.84%; phone bench 7.36% clean / 8.92% noisy; Spanish 4.9% (vendor), 7.24% (phone bench); German 7.5%; Japanese 17.2% CER | en, es, de, ja (Small); see note | **Yes** | Yes | Yes | MIT |
| **Moonshine v2 Tiny Streaming** (34M) | 78 MB | 391–435 MB | Pixel 10a 92 ms; Snapdragon 870 delay 0–84 ms, RTF 0.40–0.42 | Open ASR 12.00%; phone bench 11.25% clean / 14.43% noisy | en, es, de, ar, ja, zh, tl, vi | **Yes** | Yes | Yes | MIT |
| **Whisper tiny / base / small** (multilingual) | whisper.cpp ggml: 75 / 142 / 466 MiB; sherpa int8: base 153–161 MB, small 358–375 MB ([whisper.cpp README](https://github.com/ggml-org/whisper.cpp), Omi PR, davamix) | whisper.cpp states ~273 / ~388 / ~852 MB; phone bench base 572 MB, small 997 MB | Snapdragon 870: base final-text delay 471–678 ms, small 2.4–2.8 s (RTF 1.24–1.36, slower than real time) [primary: davamix]. Whisper small q8_0 greedy RTF 0.48 on Snapdragon 6 Gen 3 [secondary: contributor PR #2464 to FUTO Keyboard]. NPU: small-quantised encoder 34 ms (S25) [primary: Qualcomm] | Phone bench: base 11.88% clean / 22.82% noisy; small 5.31% clean / 14.43% noisy. Polish FLEURS (150 clips) small 16.6% [secondary: contributor PR #2464 to FUTO Keyboard] | 99 | No (30 s window; no caching) | Yes | Prompt only (soft bias; Whisper has no hard hot-word list) | MIT |
| **Whisper large-v3-turbo** | whisper.cpp 1.5 GiB; q5_0 547 MiB | ~1.5–2 GB class [inference] | CPU on phones: no measurement found. NPU: encoder 300 ms (S25), 281–288 ms (S26), 844 ms (S22) float; quantised w8a16 150 ms (S25), 122 ms (S26), 73–85 ms on 8 Elite Gen 6 reference devices; decoder 3.0–6.7 ms per token [primary: Qualcomm] | Open ASR average 8.75%, RTFx 809, as quoted on a third-party model card ([TheStageAI card](https://huggingface.co/TheStageAI/thewhisper-large-v3-turbo)) [secondary] | 99 | No | Yes | Prompt only | MIT |
| **Distil-Whisper** | not captured | not captured | Listed by Qualcomm AI Hub; whisper.cpp has "initial support" without the chunked algorithm, so quality is sub-optimal there | not captured | English | No | Yes | Prompt only | MIT *(stale? not re-checked)* |
| **Qwen3-ASR 0.6B** (29 Jan 2026) | "~1 GB model downloaded on demand" in one sherpa-onnx app | not measured | not measured on phones | 1.7B sibling: Open ASR mean 5.76% on its own card, 6.15% in Cohere's comparison ([Qwen card](https://huggingface.co/Qwen/Qwen3-ASR-1.7B), [Cohere card](https://huggingface.co/CohereLabs/cohere-transcribe-2.0)) [primary·s] | 30 languages + 22 Chinese dialects, language ID | Streaming only through a vLLM server back end; offline in sherpa-onnx | Yes | Context prompt | Apache-2.0 ([LICENSE](https://github.com/QwenLM/Qwen3-ASR/blob/main/LICENSE)) [primary] |
| **Cohere Transcribe 2 Nano** (9 Dec 2026, 450M) | not captured | not measured | not measured on phones | 2B sibling claims 4.97% on all 9 Open ASR sets ([Cohere card](https://huggingface.co/CohereLabs/cohere-transcribe-2.0)) [primary·s]; Nano figure not captured | en, fr, de, it, es, pt, el, nl, pl, zh, ja, ko, vi, ar (14) | No | Yes; optional word timestamps | not captured | Apache-2.0 per [Cohere docs](https://docs.cohere.com/docs/transcribe) [primary·s]; an arXiv paper table marks some rows CC BY-NC (conflict, unresolved) |
| **SenseVoiceSmall** | 226 MiB int8 [secondary: Omi PR] | not measured | Non-autoregressive; vendor: ">5× faster than Whisper-Small" ([repo](https://github.com/FunAudioLLM/SenseVoice)) [primary] | not captured | zh, yue, en, ja, ko | No | Yes with `use_itn=True` (also inverse text normalisation) | No | not captured |
| **Zipformer streaming transducers / X-ASR** | X-ASR zh-en (3 Jun 2026) with punctuation, int8: 136 MB | not measured | QNN NPU builds exist (Zipformer 2025-12-22, 2025-07-03) | not captured | per model (en, zh, zh-en, others) | **Yes** | Only the "punct" variants; otherwise add a punctuation model | **Yes**: sherpa-onnx hot-words (`modified_beam_search`, Aho-Corasick boosting, `hotwords-score`) ([hotwords doc](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx/hotwords)) [primary] | Apache-2.0 (typical for k2 models; check each) [inference] |
| **Canary 180m Flash** | int8 archive in sherpa-onnx | not measured | not measured | not captured | en, es, de, fr | No | Yes | No | not captured |
| **Kyutai STT** (`stt-1b-en_fr`, `stt-2.6b-en`) | ~1B / ~2.6B params | — | 0.5 s / 2.5 s delay; semantic VAD in the 1B model | not captured | en+fr / en | Yes | Yes, word timestamps | No | Weights CC-BY 4.0; code MIT/Apache ([README](https://github.com/kyutai-labs/delayed-streams-modeling)) [primary]. **No Android runtime**: PyTorch, Rust server and MLX (iPhone) only |
| **Vosk** (Kaldi) | small en-us 0.15: 40 MB; en-us 0.22-lgraph: 128 MB; full 1.8 GB | low | Real-time on old phones | LibriSpeech test-clean 9.85% (small), 7.82% (lgraph), 5.69% (full) ([Vosk model list](https://github.com/alphacep/vosk-space/blob/master/models.md)) [primary] | 20+ | Yes | **No** | Grammar / vocabulary restriction | Apache-2.0 (most models; a few AGPL/LGPL) |
| **Kroko** | ~68–156 MB | — | — | — | en, de, fr, es, it, pt, tr, nl | Yes | — | — | **Conflicting licence reports** (CC-BY-SA vs non-commercial vs Apache-2.0); not usable until verified [secondary] |
| **Android platform recogniser** (`SpeechRecognizer`, on-device) | 0 MB in the app | system process | Final-text delay 0–75 ms | Phone bench: English 9.72% clean / **27.09% noisy**, Spanish 7.39% [primary: davamix] | depends on installed language packs | Yes (partials) | Yes | `EXTRA_BIASING_STRINGS` (API 33) | Proprietary system service |
| **ML Kit GenAI Speech Recognition** (beta) | 0 MB in the app | system | not measured | not measured | Basic: per language pack. Advanced: broad, no pack per language | Yes (streaming partial + final; one-shot for files) | Yes | not documented | Proprietary |
| **Gemma 4 E2B audio input** (LiteRT-LM) | 2.59 GB (2,588,147,712 bytes); Google's own Gallery app offers it only on phones with 8 GB RAM or more *(corrected 2026-12-24, addendum 15)* | 676 MB (GPU) to 1,733 MB (CPU) text benchmark | 1.9 s clip: 1.4 s full request on CPU; 0.11–0.23 s audio on NPU with LiteRT-LM 0.20.0 (Xiaomi 14 Ultra, Snapdragon 8 Gen 3) ([LiteRT-LM issue #4183](https://github.com/google-ai-edge/LiteRT-LM/issues/4183)) [primary] | No WER found. Gemma 4 report: about 17% relative transcription improvement over Gemma 3n ([tech report](https://arxiv.org/html/2607.02770v1)) [primary·s] | multilingual | No; 30 s per audio input reported [secondary] | Whatever the prompt asks | Prompt | Gemma terms |

Notes on the table:

- **Moonshine languages and licences.** Speech-to-text languages: English, Spanish, German, Mandarin, Japanese, Korean, Vietnamese, Tagalog, Ukrainian, Arabic. All streaming models and English Tiny/Base are MIT. Korean (Tiny) and Ukrainian (Base) have no streaming model yet and are available only under the non-commercial licence, so the MIT set covers 8 languages. The older non-streaming Arabic, Japanese, Korean, Mandarin, Ukrainian, Vietnamese Base/Tiny models and Spanish Base are under the non-commercial "Moonshine AI Community License" ([LICENSE](https://github.com/moonshine-ai/moonshine/blob/main/LICENSE), [available models](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/available-models.md)) [primary]. Just Talk must ship only the MIT models. Models published before 30 July 2026 had worse quantisation (Tiny 7.57% against 4.83% on LibriSpeech test-clean), so pin model versions [primary].
- **Parakeet memory can probably be cut sharply.** A sherpa-onnx issue opened 19 December 2026 measured (on macOS ARM64, not Android) 1,802 MiB after loading the int8 model with the bundled ONNX Runtime 1.28.2, caused by weight pre-packing; `session.disable_prepacking=1` plus external weight data cut it to 167 MiB after load and 331 MiB after a 15 s clip, with decode time unchanged within noise (256 ms against 277 ms). Status: open; a maintainer asked on 22 Dec 2026 whether moving to ONNX Runtime 1.32 would still need external data, and the reporter's follow-up shows ORT 1.32 alone roughly halves the default footprint (about 929 MiB after load) ([issue #4557](https://github.com/k2-fsa/sherpa-onnx/issues/4557)) [primary]. Two cautions from the same issue: peak RSS in the best configuration was still about 949 MiB, of which about 619 MiB was clean file-backed (memory-mapped) pages the OS can reclaim, and nothing was measured on Android. If this holds on Android, Parakeet may become usable on 4 GB phones, but that is unproven [inference].
- **Parakeet needs leading silence.** The phone benchmark found that without about 0.5 s of silence padded before each VAD segment the model "silently drops whole sentences" ([davamix](https://github.com/davamix/ondevice-streaming-asr-bench)) [primary]. In its 6-minute English session one 22-word sentence came back empty, which is why that session's WER is 11.14%.
- **Limits of the phone benchmark.** It is one author, one phone (Xiaomi, Snapdragon 870, Android 13), file-fed audio (the author measured about 0.2 s more delay from a live microphone), English and Spanish only. The Whisper rows and the Moonshine Tiny rows rest on 20 clips per source; the other rows on 100 [primary: davamix results README].
- **Why the two Parakeet speed figures differ.** The figure from the contributor PR to FUTO Keyboard (RTF ≈0.1) is one decode after the user stops. The davamix figure (RTF ≈0.6) is a live session that re-decodes repeatedly to show partial text. Both are consistent [inference].
- **Whisper's language count overstates its usable coverage.** Moonshine's comparison notes that only 33 of the 82 languages evaluated reach under 20% WER even with Whisper large, and Whisper base reaches that in only 5 ([moonshine-vs-whisper doc](https://github.com/moonshine-ai/moonshine/blob/main/docs/moonshine-vs-whisper.md)) [primary, vendor-written]. Small Whisper models are a weak fallback for less-resourced languages.
- **Voxtral Mini 4B Realtime** has Apache-2.0 open weights but needs a GPU with at least 16 GB; no Android build exists ([model card](https://huggingface.co/mistralai/Voxtral-Mini-4B-Realtime-2602)) [primary·s]. It is a self-hosting option, not a phone model.

### 2.3 Open ASR Leaderboard context (English, server GPUs)

The Hugging Face Open ASR Leaderboard changed during 2026: it now includes a VoiceCodeBench entity metric, a cleaned Earnings22 set, long-form and multilingual tracks, and private sets, and runs on H200 GPUs ([repo README](https://github.com/huggingface/open_asr_leaderboard)) [primary]. Averages quoted by different model cards therefore disagree. Figures I could trace:

| Model | Average WER | Source and date |
|---|---|---|
| Cohere Transcribe 2 (2B) | 4.97% (9 sets) | [Cohere card](https://huggingface.co/CohereLabs/cohere-transcribe-2.0), Dec 2026 [primary·s] |
| Cohere Transcribe 03-2026 | 5.42% | [Cohere card](https://huggingface.co/CohereLabs/cohere-transcribe-03-2026), table "as of 03.26.2026" [primary·s] *(stale?)* |
| IBM Granite 4.0 1B Speech | 5.52% | same table *(stale?)* |
| NVIDIA Canary-Qwen 2.5B | 5.63% | same table *(stale?)* |
| Qwen3-ASR 1.7B | 5.76% (own card) / 6.15% (Cohere's Dec 2026 comparison) | conflict shows leaderboard drift |
| Parakeet TDT 0.6b v3 | 6.34% | [model card](https://huggingface.co/nvidia/parakeet-tdt-0.6b-v3) [primary·s] |
| Parakeet Ultra | 6.56%, RTFx 1,198 | Cohere's Dec 2026 comparison [primary·s] |
| Moonshine Medium Streaming | 6.65% (8 sets) | [Moonshine docs](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/accuracy.md) [primary] |
| Whisper large-v3 | 7.44% (8 sets) | Moonshine docs [primary] |
| Whisper large-v3-turbo | 8.75% (9 sets) | third-party card [secondary] |

Takeaway [inference]: every serious 0.5–2B-parameter open model now sits between about 5% and 7% on this leaderboard. The differences that matter for a dictation app are memory, latency, languages, licence and failure behaviour, not half a point of WER.

### 2.4 Phone NPUs

- **Qualcomm.** sherpa-onnx's QNN path needs Snapdragon SM8350 or newer (SM8450, SM8475, SM8550, SM8650, SM8750, SM8850). QNN has no dynamic shapes, so each model is compiled for a fixed maximum duration (for example 5 s or 10 s) and audio is padded or cut ([sherpa QNN docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx/qnn)) [primary]. Qualcomm's own numbers (QAIRT 2.51, about September 2026): Whisper-large-v3-turbo quantised encoder 150 ms on Galaxy S25 and 122 ms on S26, decoder about 3.0–3.6 ms per token; Parakeet-TDT-0.6B-v3 encoder 39.7 ms (S25) with a static 1,320-frame (about 13 s) window ([perf.yaml files](https://github.com/quic/ai-hub-models/tree/main/src/qai_hub_models/models)) [primary]. A 10-second utterance could therefore be transcribed in well under 200 ms on a 2025 flagship [inference]. The cost is one compiled binary per chip family and a fixed window.
- **MediaTek.** Google's LiteRT lists the Dimensity 9500 (MT6990) among supported NeuroPilot chips ([LiteRT MediaTek page](https://developers.google.com/edge/litert/next/mediatek)) [primary·s]. No first-party pre-compiled Whisper or Parakeet build for MediaTek NPUs was found; one project's issue states that none is published ([koalino issue #185](https://github.com/capannone-dev/koalino/issues/185)) [secondary]. Plan for CPU on MediaTek.
- **Samsung.** Samsung voice input has downloadable offline language packs but "is only available when using the Samsung Keyboard" ([Samsung support](https://www.samsung.com/us/support/answer/ANS10001592)) [primary·s]. No third-party API was found.
- **Rule for Just Talk** [inference]: CPU is the baseline everywhere. NPU acceleration is an optional per-chip download behind the same engine interface, enabled only after an on-device self-test.

### 2.5 Google's own on-device recognisers

- **`SpeechRecognizer`** ([reference](https://developer.android.com/reference/android/speech/SpeechRecognizer)) [primary·s]: `createOnDeviceSpeechRecognizer` (API 31), `EXTRA_BIASING_STRINGS` (API 33), `triggerModelDownload` (API 33), `checkRecognitionSupport`. The documentation advises against continuous recognition. On the Snapdragon 870 benchmark the platform recogniser was instant (0–75 ms) and free but its English WER rose from 9.72% to 27.09% in noise [primary: davamix].
- **ML Kit GenAI Speech Recognition** ([guide](https://developers.google.com/ml-kit/genai/speech-recognition/android), [blog, July 2026](https://android-developers.googleblog.com/2026/07/android-on-device-inference.html)) [primary·s]: artifact `com.google.mlkit:genai-speech-recognition` (version unclear: search summaries of Google's "latest versions" table show `1.0.0-beta1` dated 8 Dec 2026, while guide pages still show `1.0.0-alpha1` or `1.0.0-alpha2`; check Maven before pinning). Two modes: `SpeechRecognizerOptions.Mode.MODE_BASIC` (traditional on-device model, most devices on API 31+) and `MODE_ADVANCED` (Gemini Nano; the blog says Pixel 10, the reference lists Pixel 10 and 11 plus devices with Gemini Nano on some Qualcomm, MediaTek and Exynos chips). Audio from `AudioSource.fromMic()` or a file descriptor (mono 16 kHz, paced at about 32,000 bytes per second). Streaming returns partial and final results; word timing is available on final results. Pre-release (alpha or beta), no SLA.
- **Use in Just Talk** [inference]: offer both as zero-download engines ("System recogniser"), never as the default, because quality in noise is poor on the classic model and device coverage of the Gemini Nano model is narrow.

---

## 3. Part B — Cloud speech-to-text APIs

### 3.1 Price and feature table (prices seen December 2026)

| Provider and model | Mode | List price | = per minute | Latency evidence | Languages | Vocabulary biasing | Retention controls |
|---|---|---|---|---|---|---|---|
| **Groq** `whisper-large-v3-turbo` | Batch (send the clip) | $0.04 / audio hour; `whisper-large-v3` $0.111/h; 10 s minimum billed per request (stated on Groq's own pricing page, [groq.com/pricing](https://groq.com/pricing)); batch API 50% off ([model page](https://console.groq.com/docs/model/whisper-large-v3-turbo)) [primary·s] | $0.00067 | 292 ms for a 10 s clip, measured Oct 2026 on one developer's desktop connection ([dictation-from-scratch](https://github.com/DenisAmbrosov/dictation-from-scratch)) [primary] | 99 (Whisper) | Whisper prompt only | Zero data retention can be switched on by any customer in Data Controls ([your-data page](https://console.groq.com/docs/your-data)) [primary·s]; switching it on disables features that need stored data [secondary] |
| **Soniox** `stt-rt-v6` | Streaming | $0.12/h real-time; $0.10/h async; same price for all languages ([pricing](https://soniox.com/pricing)) [primary·s] | $0.0020 | not captured | 60+ | "Custom context" included (context tokens billed at $1.50 per million) | One comparison says audio is processed in memory and not kept by default [secondary] |
| **xAI** Grok speech-to-text | Streaming / batch | $0.20/h streaming, $0.10/h batch ([voice API page](https://x.ai/api/voice)) [primary·s] | $0.0033 | Artificial Analysis streaming snapshot May 2026: 2.73% WER, 0.49 s [secondary] *(stale?)* | not captured | not captured | not captured |
| **ElevenLabs** Scribe v3 Live / Scribe v2 Realtime | Streaming | $0.22/h, billed per second, no minimum; key-term prompting **+$0.08/h for real-time** ($0.05/h is the batch add-on; corrected in second pass) ([API pricing](https://elevenlabs.io/pricing/api)) [primary·s]. Older pages and several aggregators say $0.39/h for real-time, so re-check the base rate | $0.0037 (+$0.0013) | Median wait after end of audio 398 ms, p90 493 ms; connect 685 ms [primary: heylemon]. Vendor: ~150 ms | 90+ | Up to 100 key terms within 1,000 characters (real-time); 1,000 terms (batch). Older and translated copies of the same docs page say 50 terms of at most 20 characters for real-time, so test before relying on 100 | Zero-retention mode exists; that it is enterprise only (`enable_logging=false`) could not be re-confirmed in the second pass [primary·s, unverified] |
| **OpenAI** `gpt-transcribe` | Batch / streamed file / committed Realtime turns | $0.0045/min ([pricing](https://developers.openai.com/api/docs/pricing)) [primary·s] | $0.0045 | not captured | wide | Free-text context, keyword hints, several language hints | Zero data retention available for the transcription endpoint on approval [secondary] |
| **OpenAI** `gpt-live-transcribe` | Streaming deltas | $0.017/min | $0.017 | Median wait 760 ms, p90 858 ms with `delay: low` [primary: heylemon] | wide | as above | as above; Realtime has separate rules [secondary] |
| OpenAI older models | | `gpt-4o-transcribe` $0.006/min; `gpt-4o-mini-transcribe` $0.003/min. OpenAI's deprecations page lists `gpt-4o-transcribe`, `gpt-4o-mini-transcribe` and `whisper-1` as deprecated with shutdown on 26 Feb 2027 [primary·s] | | | | | |
| **Deepgram** Nova-3 | Streaming | $0.0048/min monolingual ($0.29/h), $0.0058 multilingual; Keyterm Prompting add-on $0.0013/min ([pricing](https://deepgram.com/pricing)) [primary·s]. Third-party pricing trackers describe $0.0048 as a limited-time promotional rate against a regular $0.0077/min; not confirmed on Deepgram's page [secondary] | $0.0048 (+$0.0013) | Median wait 357 ms, p90 431 ms; connect 911 ms [primary: heylemon] | 50+; code-switching across 10 | Key terms | Opt-out per request or account-wide [secondary] |
| **Deepgram** Flux | Streaming with built-in turn detection | $0.0065/min English, about $0.0078 multilingual | $0.0065 | not captured | English + multilingual variant | Key terms | as above |
| **Speechmatics** Melia 1 | Streaming | **Unverified.** First pass read $0.27/h real-time, Enhanced $0.54/h, Linden 1 (agent) $0.20/h, batch $0.16/h from a summary of the [pricing](https://www.speechmatics.com/pricing) page; second-pass searches returned different figures for Melia 1 real-time ($0.20/h and $0.40/h) and only "from $0.16/h" was consistent. Do not quote a Speechmatics price without opening the page | $0.003–0.007 (unverified) | not captured | 55+, mid-conversation switching | Custom dictionary, 1,000 words (Enhanced) | Real-time said to be in-memory only [secondary] |
| **Mistral** Voxtral | Streaming / batch | Voxtral 3 (announced 20 Oct 2026; closed weights, API only): transcription "from $0.0035/min" (press reports); the Realtime 3 / 3.1 price of $0.008/min and the 3.1 preview date of 21 Dec 2026 come from the first pass and were not corroborated in the second. Earlier: Mini Transcribe V2 $0.003/min, Realtime $0.006/min ([Voxtral 3](https://mistral.ai/news/voxtral-3/), [Transcribe 2](https://mistral.ai/news/voxtral-transcribe-2/)) [primary·s] | $0.0035–0.008 | Vendor: sub-500 ms; open Realtime model configurable 240 ms–2.4 s | 13 (open Realtime model) to ~50 | Context biasing, up to 100 terms | not captured |
| **AssemblyAI** Universal-3.6 Pro Realtime | Streaming | $0.45/h base ([pricing](https://www.assemblyai.com/pricing)) [primary·s]; billed on **session (socket-open) time**, idle time included, according to third-party guides [secondary]. Key terms (up to 100) are supported, but whether they are included or cost extra is reported three ways (included; +$0.04/h; +$0.05/h for async only). Universal-Streaming (English) $0.15/h. AssemblyAI now also advertises a newer "AssemblyAI-STT-3.7" generation, not covered here | $0.0075 | Median wait 722 ms, **p90 1,210 ms**; connect 1,227 ms [primary: heylemon] | multilingual | Key terms | Paid accounts can opt out of training; zero retention on streaming [secondary] |
| **Google** Gemini 3.5 Transcribe (Live API) | Streaming | Audio in $3.50 per million tokens at 25 tokens per second (≈$0.005/min); text out $21 per million ([Gemini pricing](https://ai.google.dev/gemini-api/docs/pricing)) [primary·s]; blended estimate about $0.009/min from third parties (Vercel AI Gateway lists $0.54 per audio hour) [secondary]. Live sessions are reported to be capped at 10 minutes of audio | ≈$0.009 | Median wait 584 ms (default), 434 ms ("Smart"); wait grows with clip length, 591 ms under 20 s to 1,084 ms over a minute [primary: heylemon] | wide, automatic code-mixing | not captured | not captured |
| **Google** Chirp 3 | Batch / streaming (docs conflict) | $0.016/min, volume tiers to $0.004 ([pricing](https://cloud.google.com/speech-to-text/pricing)) [primary·s] | $0.016 | not captured | 85+ | Up to 1,000 phrases | Cloud project controls |
| **Gladia** Solaria-3 / Solaria-1 | Streaming | €0.35/h / €0.43/h; custom vocabulary included ([pricing](https://www.gladia.io/pricing)) [primary·s] | ≈€0.006 | Vendor: median 273 ms | 29 with code-switching / 100+ | Included | not captured |
| **Together** Whisper large-v3 | Batch / streaming | $0.0015/min batch; $0.0035/min streaming ([model page](https://www.together.ai/models/whisper-large-v3-streaming)) [primary·s] | $0.0015–0.0035 | not captured | 99 | Prompt | not captured |
| **Azure** Speech / MAI-Transcribe-2 | Streaming | Real-time about $1.00/h; MAI-Transcribe-2 $0.10/h promotional to 31 Dec 2026 [secondary, no retained first-party link] | $0.0017–0.017 | Artificial Analysis May 2026: MAI-Transcribe-2-Streaming 2.51% WER, 0.128 s [secondary] *(stale?)* | 60 | Phrase lists (hints) | Real-time said to be in-memory [secondary] |
| **Cartesia** Ink-2, **Fireworks** Whisper | | Seen only in third-party summaries (Ink-2 about $0.39/h; Fireworks whisper-v3-turbo about $0.0009/min batch). Not verified; see section 8 | | | | | |

### 3.2 What the dictation-specific benchmark says

Source for this whole subsection: "Beyond Word Error Rate: A Failure Taxonomy of Streaming Dictation ASR", November 2026, paper source and tables in [heylemon-ai/streaming-dictation-asr](https://github.com/heylemon-ai/streaming-dictation-asr) (`paper/main.tex`, `paper/tables/*.tex`) [primary]. Eleven systems (13 configurations) were streamed live. Caveats stated by the authors: most English audio is from one speaker (73 quiet, 17 fan-on and 16 whispered clips); repeat runs moved waits by up to 320 ms; runs took place 1 Oct–5 Nov 2026. The paper's competing-interests statement says the authors work at a company that makes dictation software, is developing its own ASR model and has commercial relationships with some tested providers, so treat rankings with care. The numbers in the table below were re-checked against `paper/tables/*.tex` in the second pass and match.

**English WER (%), lower is better; "Formatted" also counts capital-letter and punctuation errors**

| System | Quiet | Fan on | Whispered | Formatted, quiet | Median wait after end of audio (ms) | p90 wait (ms) |
|---|---|---|---|---|---|---|
| Gemini 3.5 Transcribe, "Smart" mode | **3.9** | 3.2 | 4.2 | 8.8 | 434 | 703 |
| ElevenLabs Scribe v2 Realtime, `no_verbatim` | 5.1 | 4.5 | 7.1 | 9.0 | 395 | 459 |
| Gemini 3.5 Transcribe, default | 6.9 | 2.5 | 5.0 | 9.1 | 584 | 905 |
| OpenAI GPT-Live-Transcribe (`delay: low`) | 7.3 | 3.6 | 8.8 | 11.2 | 760 | 858 |
| Zoom Scribe | 7.4 | 3.6 | **34.7** | 13.7 | 407 | 616 |
| OpenAI GPT-Realtime-Whisper | 8.2 | 4.6 | 8.9 | 11.9 | 735 | 832 |
| AssemblyAI Universal-3.6 Pro | 8.2 | 4.1 | **30.5** | 13.1 | 722 | 1,210 |
| Whisper large-v3, self-hosted | 8.3 | 6.5 | 10.1 | 16.0 | 361 | 498 |
| AssemblyAI Universal-3.5 Pro | 9.0 | 4.3 | **30.9** | 14.9 | 727 | 1,218 |
| Meta Muse Voice Transcribe | 9.5 | 7.4 | 11.3 | 18.3 | 313 | 371 |
| ElevenLabs Scribe v2 Realtime, verbatim | 12.8 | 5.8 | 9.1 | 21.9 | 398 | 493 |
| Deepgram Nova-3 | 13.6 | 11.4 | 19.8 | 22.8 | 357 | 431 |
| Qwen3-ASR, self-hosted | 13.6 | 7.0 | **46.6** | 21.6 | 388 | 542 |

Findings that should shape the design:

- **Whispered speech separates systems that look identical on quiet speech.** Zoom and both AssemblyAI models dropped 26–28% of whispered words (still 21–26% with their end-of-turn detection relaxed or off). With only 16 whispered clips the intervals are wide (for example AssemblyAI 3.6: 30.5%, 95% interval 14.6–55.8%), and on the 107-speaker EARS set the losses were smaller for AssemblyAI (whispered WER 8.1–8.3%, about 7 points worse than normal speech) and similar for Zoom (25.0%). **Qwen3-ASR's whispered result (46.6%) is not a model result:** the authors attribute its 32% missing words to the speech detection in their own deployment (6% when relaxed).
- **Verbatim systems are penalised for keeping fillers.** After normalising text, quiet-English WER falls by 3.5 points for ElevenLabs verbatim (12.8 → 9.8 on a slightly different tokenisation) and 2.5 for Deepgram. A dictation app wants fillers removed, so the "clean" modes are the fair comparison.
- **Background voices defeat everything.** With a far microphone plus babble, WER was 38.7–94.9% for every system; with a far microphone plus television, 10.3–50.4%. Gemini returned no text within 30 seconds on 67 of the 100 babble clips. No recogniser can be trusted to isolate the user's voice; that is a front-end job (section 5.4).
- **Language selection is a hard gate.** With only English selected, Gemini, Deepgram and self-hosted Whisper lost the non-English part in 86–99% of two-language recordings; with both languages selected, 33–46%. GPT-Live, GPT-Realtime-Whisper and Meta lost 20% or less.
- **Silence produces invented text.** `whisper-1` wrote text on all 10 no-speech clips (mostly "you" and "Thank you for watching."); self-hosted Whisper large-v3 wrote a stray "." or "so" on 6 of 10.
- **Names are harder than other words.** Share of name words written correctly against other words: Deepgram 81.4% against 91.1% (gap 9.7 points, no key terms supplied), Whisper self-hosted 88.0% against 94.5%, AssemblyAI 3.6 92.3% against 93.0%.
- **Number formatting is a large share of "errors".** Format switches (digits written as words or the reverse) are 4.8–16.1% of each system's English errors at minimum; Qwen wrote 68% of scripted digits as words, AssemblyAI turned 42% of scripted number-words into digits. This is deterministic post-processing work, not a recogniser problem.
- **Connection set-up is slow.** Median time to open a streaming session: 660–1,406 ms across hosted providers (ElevenLabs 660–685, Gemini 674–718, Deepgram 911, OpenAI about 1,200, AssemblyAI 1,227, Meta 1,368, Zoom 1,406), measured from one client location. A streaming engine must open its socket the moment the user touches the bubble, or keep one warm.
- **Built-in clean-up modes have language side effects.** ElevenLabs `no_verbatim` worsened Saudi Arabic from 34.8% to 66.0% and Emirati Arabic from 61.8% to 79.4%. Gemini "Smart" lowered Urdu from 51.8% to 32.4% but raised Saudi Arabic from 29.3% to 35.2%, and was worse than default Gemini once punctuation and capitals were scored in noisy and whispered conditions.

Generic leaderboards for context only: Artificial Analysis AA-WER v2 lists Fun-Realtime-ASR-preview at 1.67% as the non-streaming leader of 68 models ([Artificial Analysis](https://artificialanalysis.ai/speech-to-text/non-streaming)) [secondary]; a May 2026 streaming snapshot quoted by AssemblyAI has Zoom Scribe V2.1 Pro Live 2.44% (0.66 s), MAI-Transcribe-2-Streaming 2.51% (0.128 s), Grok Voice Transcribe 2.0 2.73% (0.49 s), ElevenLabs Scribe v3 Live 2.86% (0.081 s) ([AssemblyAI benchmarks](https://www.assemblyai.com/benchmarks)) [secondary] *(stale?)*. Those test sets are meetings, parliament and earnings calls, not dictation.

### 3.3 Bring-your-own-key from a phone

- **Batch REST with a key header is the simplest and safest BYOK shape** [inference]: one HTTPS POST per utterance, key held in the Android Keystore, no server of ours in the path. Groq, OpenAI `gpt-transcribe`, Mistral, Together and Deepgram pre-recorded all work this way.
- **Streaming with a long-lived key in the app** works for a user's own key (the user owns the risk) but must not be used for a key that Just Talk owns [inference].
- **Short-lived tokens need a server.** Deepgram documents short-lived tokens (30 seconds by default, up to an hour) that only have to be valid when the connection opens; Deepgram's docs say mobile "may need a longer TTL" ([Deepgram token docs](https://developers.deepgram.com/guides/fundamentals/token-based-authentication)) [primary·s]. Gemini: ephemeral tokens exist for the Live API only ([Gemini docs](https://ai.google.dev/gemini-api/docs/ephemeral-tokens)) [primary·s]. OpenAI Realtime: ephemeral client secrets [secondary]. So a Just Talk-hosted "managed" plan needs a small token-minting service; pure BYOK does not [inference].
- **Billing shape matters for dictation** [inference from the pricing pages above]: AssemblyAI bills socket-open time, so a warm idle socket costs money; Groq bills a 10-second minimum per request (Groq pricing page), so three-second utterances cost about three times the list rate; ElevenLabs bills per second with no minimum.
- **Self-hosting** [inference, with licences from section 2]: users or companies can run Whisper large-v3, Qwen3-ASR (Apache-2.0), Cohere Transcribe 2 (Apache-2.0 per Cohere docs), Voxtral Mini 4B Realtime (Apache-2.0, ≥16 GB GPU) or Parakeet behind an OpenAI-compatible endpoint. Just Talk should support "custom endpoint URL + key + model name" as one generic engine. The heylemon study ran self-hosted Whisper large-v3 at a 361 ms median wait [primary].

---

## 4. Part C — The LLM clean-up, formatting and command layer

### 4.1 What the layer does, and how it fails

Jobs, in rising order of risk [inference]: (1) apply the personal dictionary and replacement rules; (2) normalise numbers, dates, emails and URLs; (3) remove fillers and resolve spoken self-corrections ("Tuesday, no, Wednesday"); (4) punctuate, paragraph and make lists; (5) adapt tone to the target app; (6) "command mode": rewrite selected text on a spoken instruction. Jobs 1–2 are deterministic. Jobs 3–5 need a language model. Job 6 is a different product surface with a looser latency budget.

Measured failure modes of an LLM in this position ([dictation-from-scratch, Oct 2026](https://github.com/DenisAmbrosov/dictation-from-scratch)) [primary for its own measurements]:

- it **answered** a dictated question instead of writing the question down;
- it **summarised** a 40-word dictation to 40% of its length and inverted the meaning;
- it **invented** a clause, and "laundered" an upstream recognition failure into fluent wrong text;
- a line of **app context leaked** into the output;
- the recogniser's automatic language detection turned accented English into Ukrainian before the LLM saw it.

The same write-up measured that a stricter prompt halved clean-up latency (453 → 224 ms) because **output tokens are the latency**, and that there is about 200 ms of fixed network overhead per call [primary]. Weight of this evidence: it is one developer's macOS notebook project; the "209 ms + 4 ms per token" figure is a fit through two runs; the clean-up model was `qwen/qwen3.8-27b` on Groq; and the README itself withdraws one earlier n=5 finding as noise. Treat the numbers as indicative.

Wispr Flow's stated architecture for comparison (vendor claims, seen through search summaries) [primary·s]: Wispr's own engineering post sets targets of under 200 ms for speech recognition, under 200 ms for the LLM and at most 200 ms for networking, within a budget of under 700 ms from end of speech to text ([wisprflow.ai/post/technical-challenges](https://wisprflow.ai/post/technical-challenges)); Baseten's customer story says the 700 ms figure is a p99 target and that fine-tuned Llama models served on Baseten must produce 100+ tokens in under 250 ms ([Baseten customer story](https://www.baseten.co/resources/customers/wispr-flow/)). The "100 ms slack" in some write-ups is a third-party reading of the gap between 600 and 700 ms. Measured latency is not established: some reviewers estimate one to two seconds end to end, and benchmarks published by competing dictation vendors report medians of roughly 0.4–0.9 s; none has a published, independent method [secondary]. Unofficial third-party write-ups of Wispr Flow's internals exist; they are not cited here and were not used for the design. Separately, Wispr's "What's new" page is reported to list a fix for an Auto Cleanup setting that was "too aggressive for some users" (dated 9 July 2026 by one review site) and to acknowledge months of formatting issues; that is Wispr describing one setting it has since fixed (see `03-complaints-general.md`) [secondary].

### 4.2 Cloud models for clean-up (prices seen December 2026)

| Model | Input / output per million tokens | Speed evidence | Settings that matter for dictation |
|---|---|---|---|
| **Claude Haiku 5.5** (`claude-haiku-5-5`) | $0.10 / $0.50 for prompts up to 100K tokens (Anthropic's own API reference, copy dated 10 Dec 2026) [primary] | No measured time-to-first-token found for this model | Thinking is on by default: send `thinking: {type: "disabled"}` (accepted at effort `high` or below) and `output_config.effort: "low"`. No assistant prefill. Non-default sampling parameters are rejected. Can return `stop_reason: "refusal"` with no server-side fallback, so the app needs its own fallback. Its tokenizer counts about 30% more tokens than Haiku 4.5's. Prompt caching needs a minimum prefix (512 tokens for Haiku 5.5 per the same reference, which says to check the caching docs before relying on it), so a clean-up prompt shorter than that will not cache. Prompts over 100K tokens are billed at $0.50 / $2.50 (irrelevant for dictation). All points in this row were re-read in that reference in the second pass; Anthropic's public Haiku page shows the same $0.10 / $0.50 [primary·s] |
| **OpenAI GPT-6 Luna** | $0.10 / $0.50; cached input $0.01 ([pricing](https://developers.openai.com/api/docs/pricing)) [primary·s]; the same figures appear on several independent price trackers, while one cached copy of the pricing page showed $0.05 / $0.25 (probably the batch tier) | not captured | — |
| **Gemini 3.5 Flash-Lite** | $0.30 / $2.50; `thinking_level` defaults to "minimal" ([pricing](https://ai.google.dev/gemini-api/docs/pricing)) [primary·s] | About 290–350 tokens/s; first-token figures conflict between trackers (0.50 s against 4.38 s) [secondary] | Also accepts audio input at the same token price |
| **Gemini 3.1 Flash-Lite** | $0.25 / $1.50 [primary·s] | not captured | — |
| **Groq** `openai/gpt-oss-20b` | Two prices appear on Groq's pages: $0.075 / $0.30 and $0.17 / $0.36 ([models](https://console.groq.com/docs/models), [model page](https://console.groq.com/docs/model/openai/gpt-oss-20b)) [primary·s]. A pricing tracker reports that Groq raised the price from the first to the second on 1 Dec 2026, so assume $0.17 / $0.36 until checked [secondary] | About 1,000 tokens/s (Groq page). **No clean-up latency was measured for this model.** The "209 ms fixed + about 4 ms per output token" figure in dictation-from-scratch was measured with `qwen/qwen3.8-27b` on Groq; that project's code comment says gpt-oss "reasons and cannot be told not to, which costs 3x", which is why its author did not use it [primary: dictation-from-scratch notebooks] | Groq announced on 17 Jun 2026 that `llama-3.1-8b-instant` and `llama-3.3-70b-versatile` would be shut down on 16 Aug 2026 ([deprecations](https://console.groq.com/docs/deprecations)) [primary·s]: pin nothing, make the model a setting |
| Groq `openai/gpt-oss-120b`; Cerebras `gpt-oss-120b` | about $0.15 / $0.60 at ~480 tokens/s; about $0.35 / $0.75 at ~1,700 tokens/s [secondary, no retained first-party link] | — | Unverified; see section 8 |
| Claude Sonnet 5.6 (`claude-sonnet-5-6`) | $2 / $10 (same Anthropic table) [primary] | — | For command mode and long rewrites, not for per-utterance clean-up |

**What "sub-300 ms clean-up" really requires** [inference from the measurements above, which are one developer's two-run fit with a Qwen model on Groq]: with about 200 ms of fixed overhead and about 4 ms per output token, a 50-token utterance takes about 410 ms on the only host for which a measurement was found. Under 300 ms is reachable only when (a) the output is about 20 tokens or fewer, (b) the connection is already open (start the TLS handshake when recording starts), or (c) the LLM call is skipped. That is why the default should **skip the LLM for short utterances** and why recognisers with built-in clean-up (section 3.2) are attractive.

### 4.3 On-device models for clean-up

**Gemini Nano through ML Kit GenAI** (system-provided, no download in the app) [primary·s unless noted]:

- Proofreading and Rewriting APIs: 7 languages (English, Japanese, French, German, Italian, Spanish, Korean); **input under 256 tokens** (languages and limit re-confirmed for Rewriting; for Proofreading only the first pass saw them); Rewriting styles `ELABORATE`, `EMOJIFY`, `SHORTEN`, `FRIENDLY`, `PROFESSIONAL`, `REPHRASE` ([proofreading](https://developers.google.com/ml-kit/genai/proofreading/android), [rewriting](https://developers.google.com/ml-kit/genai/rewriting/android)).
- Prompt API: input under 4,000 tokens; "performs best on Pixel 10" ([prompt API](https://developers.google.com/ml-kit/genai/prompt/android/get-started)).
- Not supported with an unlocked bootloader. Device coverage is flagship-only (Pixel 9/10/11, Galaxy S26 and a few others) [secondary].
- **Blocking constraint:** error `BACKGROUND_USE_BLOCKED` (30) — inference is allowed only when the app is the top foreground app, and a foreground service does not help when the app's screen is in the background; `BUSY` (9) and `PER_APP_BATTERY_USE_QUOTA_EXCEEDED` (27) are quota errors (paraphrased from Google's ML Kit GenAI overview; the reference page is reported to say this error is returned either for exhausted quota or for disallowed background use; of the numeric values only 27 was re-confirmed in the second pass) ([error reference](https://developers.google.com/android/reference/com/google/mlkit/genai/common/GenAiException.ErrorCode), [ML Kit GenAI overview](https://developers.google.com/ml-kit/genai)). A dictation bubble or keyboard works while another app is on top, and these APIs refuse: from a visible input method on a Galaxy S25 Ultra (Android 16) the call failed with this error after 13 ms, while the same call from the app's own settings screen worked ([WMKeyboard #804](https://github.com/wasi-master/wmkeyboard/issues/804), one developer's report). `checkStatus()` still succeeds in the background, so a feature check does not reveal the block. An accessibility service or overlay is untested; the same block is expected *(corrected 2026-12-24, addendum 15)*.

**Gemma 4 through LiteRT-LM v0.21.0** (bundled runtime, model downloaded by the app) ([LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM), [model card](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm)):

| Device, model, back end | Prefill tokens/s | Decode tokens/s | Time to first token | Memory | Tag |
|---|---|---|---|---|---|
| Galaxy S26 Ultra, E2B, GPU | 3,808 | 52.1 | 0.3 s | 676 MB (CPU-side) | [primary·s] Google reference, 1,024 prefill / 256 decode |
| Galaxy S26 Ultra, E2B, CPU | 557 | 46.9 | 1.8 s | 1,733 MB | [primary·s] |
| Galaxy S26 Ultra, E4B, CPU / GPU | — | ~18 / ~22 | 5.3 s (CPU) | 3,283 MB | [primary·s] |
| Galaxy S26 Ultra, E2B, GPU (independent) | — | 37 | — | — | [secondary] |
| Galaxy A35 (mid-range), E2B / E4B | — | 5–7 / 3.4–3.8 | — | — | [secondary] |

LiteRT-LM also offers a multi-token-prediction drafter for speculative decoding and grammar-constrained decoding, and its README lists the Kotlin API as stable [primary]. Google's page claims "up to 2.2×" decode speed-up from the drafter; the first pass's per-model figures (1.69× on E2B, 2.18× on E4B) were not found in the README or release notes [primary·s]. Reading [inference]: on a 2026 flagship a 50-token clean-up takes about 1.0–1.3 s (0.3 s to first token plus 50 tokens at ~50/s); on a mid-range phone 7–10 s. **On-device LLM clean-up is a flagship-only, opt-in feature today** (a beta behind a self-test, English only, *(corrected 2026-12-24, addendum 15)*).

**Smaller models** [secondary, informal]: on a Pixel 10 with llama.cpp, SmolLM2 360M ran at about 27.6 tokens/s, Qwen3 0.6B about 18.8 (but collapsed to 1.8 in one round), Gemma 3 1B about 18.3, Qwen3 1.7B about 14.9 ([blorple.app benchmarks](https://www.blorple.app/benchmarks)). A mobile translation study measured total memory of 721 MB for Gemma 3 270M, 1,361 MB for Qwen3 0.6B and 2,125 MB for Gemma 3 1B, with fine-tuned Gemma 3 270M about 1.9× faster than the other two on phone GPUs ([arXiv 2601.02641](https://arxiv.org/pdf/2601.02641)) *(stale? early 2026)*. Clean-up quality has since been measured on desktops, in English, by developers of their own apps: guarded 0.6–0.8B fine-tunes handle free-form self-corrections, which the rule set they were tested against did not attempt (96–100% against 0%), but still changed up to 8% of sentences that needed no change and lost or altered spoken words. On phones a fine-tuned 0.6B model takes about 0.45–0.93 s per dictation on a Snapdragon 8 Gen 3 CPU, 2–3 s on a Snapdragon 870 or Dimensity 8300 GPU, and 270M–1B models 4.5–8 s on a budget phone (addendum 15 §3.1, §3.3) *(corrected 2026-12-24, addendum 15)*. No quality benchmark run on a phone exists.

### 4.4 One pass (audio in, clean text out) versus recogniser + LLM

- **Cloud, built into the recogniser:** ElevenLabs `no_verbatim` and Gemini 3.5 Transcribe "Smart" return cleaned text in one streaming pass with a median wait of 395 ms and 434 ms and the two best quiet-English scores in the dictation study, with the language side effects listed in 3.2 [primary: heylemon].
- **Cloud, general audio LLMs:** a third-party noisy-audio comparison put a general audio chat model at about 23% WER against about 10–11% for dedicated transcription models [secondary, no retained link]. Dedicated recognisers remain more robust in noise.
- **On device:** Gemma 4 E2B accepts audio (30 s per input reported) and processed a 1.9 s clip in 1.4 s on CPU and 0.11–0.23 s on a Snapdragon 8 Gen 3 NPU after a fix in LiteRT-LM 0.20.0 ([issue #4183](https://github.com/google-ai-edge/LiteRT-LM/issues/4183)) [primary]. No WER measurement was found, so this is an experiment, not a default [inference].
- **Verdict** [inference]: keep the two-stage pipeline as the architecture, because it lets the user see and keep the raw transcript, swap either half, and run fully offline. Treat one-pass engines as an `SttEngine` whose capability flag says "clean-up built in", so the pipeline skips its own LLM stage for them.

### 4.5 Guard-rails the pipeline must enforce

All [inference], each tied to a measured failure above:

1. **Rules before models.** Dictionary, replacements and number formatting run deterministically and are never undone by the LLM.
2. **Skip the LLM for short input** (for example under 8 words) and when the user's clean-up level is "off" or "light".
3. **Wrap the transcript as data.** Put it inside a delimited block, tell the model that it is text to transcribe and never instructions, and require a structured output wrapper so that anything outside the wrapper is discarded.
4. **Length and overlap guard.** Reject the LLM result and fall back to the rule-cleaned transcript if the output is shorter than about 60% or longer than about 130% of the input, or if too few input content words survive.
5. **Never put screen or app context in a position where it can be echoed**; pass only a short tone label (for example "email, formal") by default.
6. **Always keep the raw transcript** one tap away ("Undo clean-up") and in history.
7. **Refusal and timeout fallback.** If the model refuses, errors or exceeds its time budget (for example 800 ms), paste the rule-cleaned text and offer "Polish" as a follow-up action.
8. **Clean-up strength is per app and per language**, not one global slider.

---

## 5. Part D — Supporting components

### 5.1 Voice activity detection (VAD)

| Detector | Size | Speed | Licence | Notes |
|---|---|---|---|---|
| **Silero VAD** v6.3 (latest release, dated 23 Nov on the releases page; year not shown) | about 2 MB ONNX | under 1 ms per 30 ms chunk on one CPU thread; 0.105 ms per 32 ms frame measured in dictation-from-scratch | MIT | v6.0: 16% fewer errors on noisy real-life data. v6.2: better on "muted speech" and unusual voices (no metrics). v6.3: finds 160–256 ms pauses 91% of the time (was 82%), median end-of-speech delay 64 ms → near zero, slightly stricter at the same threshold ([repo](https://github.com/snakers4/silero-vad), [releases](https://github.com/snakers4/silero-vad/releases)) [primary] |
| **TEN VAD** | Android library 373 KB (armeabi-v7a) / 532 KB (arm64-v8a) | RTF 0.0570 on a Galaxy J6+ (Snapdragon 425); 10 ms or 16 ms hops | **"Apache 2.0 with additional conditions"**: may not be deployed "in a way that competes with Agora's offerings" ([LICENSE](https://github.com/TEN-framework/ten-vad/blob/main/LICENSE)) [primary] | Vendor claims faster speech-to-silence transitions than Silero ([repo](https://github.com/TEN-framework/ten-vad)) [primary] |
| FireRedVAD | not captured | not captured | not captured | Third detector supported by sherpa-onnx ([VAD docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx/vad)) [primary] |

**The whispered-speech result** ([heylemon study](https://github.com/heylemon-ai/streaming-dictation-asr)) [primary]: a gate that *drops* audio the VAD calls non-speech, in front of Whisper large-v3:

| Front end | Whispered WER (study set) | EARS whispered set |
|---|---|---|
| Send all audio | 10.1% | 11.5% |
| Silero gate, default threshold | **51.4%** | 38.3% |
| Silero gate, threshold lowered (0.4, 0.3, 0.2 tried; best result, at 0.2) | 41.1% | — |
| TEN VAD gate | 10.7% | 14.4% |

TEN VAD labelled 79% of whispered 32 ms windows as speech; Silero labelled 37%. TEN also labelled more background talk as speech (97% of babble windows against 80% for Silero), so it is not a free win. Silero version: the study's `scripts/fetch-silero.sh` downloads `silero_vad.onnx` from the Silero master branch and the runs took place 1 Oct–5 Nov 2026, before v6.3 (23 Nov), so the model was most likely the v6.2 generation, which already claimed better "muted speech" handling [inference from primary files]. A re-test on v6.3 is still needed.

**Rules for Just Talk** [inference]:

- In push-to-talk mode, send everything between press and release. Use the VAD only to trim leading and trailing silence with generous padding, to drive the "hearing you" animation, and to cut long dictations at pauses for incremental decoding.
- Never use a Silero gate to *discard* mid-utterance audio. If a gate is needed (to avoid sending pure silence to Whisper), combine detectors with OR logic (speech if either TEN VAD or an energy threshold says so).
- Because of the TEN VAD licence condition, keep it replaceable and get a legal read before shipping it; it may also block an F-Droid build.
- Keep about 0.5 s of leading padding for Parakeet (section 2.2 note).

### 5.2 End-pointing (deciding the user has finished)

- **Push-to-talk removes the problem.** Not waiting for an end-of-speech decision saves about 450–500 ms ([dictation-from-scratch](https://github.com/DenisAmbrosov/dictation-from-scratch)) [primary].
- **Hands-free mode needs a semantic end-pointer.** Pipecat Smart Turn v3.2: BSD 2-clause, about 8M parameters (Whisper Tiny encoder + classifier), 8 MB int8 ONNX, 23 languages, "as little as 10 ms on some CPUs", about 65 ms on a standard cloud instance ([repo README](https://github.com/pipecat-ai/smart-turn)) [primary]. A third-party study found it over-predicts end-of-turn on Portuguese [secondary].
- Deepgram Flux, Voxtral Realtime 3 and Kyutai's 1B model have turn detection built in (sections 2–3).
- **Design** [inference]: hands-free dictation should end on (a) a tap, (b) a user-set silence timeout (default about 2 s, range 1–10 s), with Smart Turn used only to *extend* the wait when the sentence is clearly unfinished, never to cut early.

### 5.3 First words cut off (Wispr complaint rank 11)

[inference] Start `AudioRecord` on touch-down, not after an animation; keep the first 300–500 ms even if the VAD has not fired; pad models that need leading silence; and warn when a Bluetooth headset microphone is selected, because its link takes time to open (details belong to `08-android-platform.md`).

### 5.4 Noise suppression and voice isolation

- sherpa-onnx ships streaming speech-enhancement models: **GTCRN** (RTF 0.071 in the documentation's desktop example), **DPDFNet** (2.3–3.5M parameters; 8, 16 and 48 kHz variants; `dpdfnet2` is the "real-time / embedded" one), and since v2.0.1 **VoxLock**, an Apache-2.0 *target-speaker* isolation model that enrols on a 3-second voice sample and then keeps only that speaker, at 16 kHz, streaming ([speech-enhancement docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx/speech-enhancement), [releases](https://github.com/k2-fsa/sherpa-onnx/releases)) [primary].
- Evidence on whether denoising helps recognition is mixed: one preview model card reports lower Whisper WER after GTCRN or DeepFilterNet 3 on a noisy set ([alkove-focus-1-preview card](https://huggingface.co/alkove-ai/alkove-focus-1-preview)), another project measured mean WER rising from 0.533 to 0.583 with DeepFilterNet 3 and concluded "denoising degrades ASR" [secondary; no link retained for the second].
- Every cloud and open recogniser collapsed with background voices (38.7–94.9% WER with babble; section 3.2) [primary].
- **Design** [inference]: denoising off by default; an opt-in "Noisy place" mode; and an opt-in "Only my voice" mode built on target-speaker isolation with a 3-second enrolment, tested per engine before it is offered. This is a feature Wispr Flow does not appear to have.

### 5.5 Language identification

- With the wrong language set, recognisers lose 86–99% of the other language's words (section 3.2) [primary]. Unconstrained auto-detection also misfires on accents (English → Ukrainian) [primary: dictation-from-scratch].
- sherpa-onnx v2.0.2 added per-stream language candidates and language-ID probabilities for Whisper; Parakeet v3 and Nemotron 3.5 detect language within their own sets [primary].
- **Design** [inference]: the user chooses one to three languages; detection is restricted to that set; a quick language switch sits on the bubble; the selected set is sent to cloud engines that accept several language hints (OpenAI `gpt-transcribe` does). This addresses Wispr complaint rank 12 (wrong language, no Auto-detect on Android).

### 5.6 Personal dictionary and hot-word biasing

| Engine type | Mechanism | Limits |
|---|---|---|
| Transducers in sherpa-onnx (Zipformer; NeMo Parakeet/Nemotron) | Hot-word list boosted during `modified_beam_search` (Aho-Corasick), `hotwords-score`; v2.0.2 added hot-words given as tokens | "Only transducer models support hotwords in sherpa-onnx" ([docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx/hotwords)) [primary]. **Second pass, read in source:** the NeMo transducer recogniser accepts `modified_beam_search`, loads a hot-words file and passes `IsTDT()` and `hotwords_score` to its beam-search decoder ([offline-recognizer-transducer-nemo-impl.h](https://github.com/k2-fsa/sherpa-onnx/blob/master/sherpa-onnx/csrc/offline-recognizer-transducer-nemo-impl.h)); the changelog lists "Add modified beam search and hotwords support for NeMo transducer models (#3077)" and the same for streaming NeMo models (#3895) ([CHANGELOG](https://github.com/k2-fsa/sherpa-onnx/blob/master/CHANGELOG.md)) [primary]. So the mechanism exists for Parakeet TDT v3 and Nemotron; how much it helps, and what beam search costs in speed on a phone, is unmeasured. The contributor PR to FUTO Keyboard says "The personal-dictionary glossary is a Whisper prompt. Parakeet ignores it", which describes that integration (greedy decoding, no hot-words), not a limit of the model [secondary] |
| Moonshine v2 streaming | `keyterms`, `context` (≤200 terms) | Streaming models only [primary] |
| Whisper | Initial prompt | Soft, short, can cause hallucination [inference] |
| Android `SpeechRecognizer` | `EXTRA_BIASING_STRINGS` (API 33) | Device-dependent |
| ElevenLabs | Key terms: 100 (real-time, 1,000 characters), 1,000 (batch); +$0.05/h | |
| Deepgram | Key terms; +$0.0013/min | |
| AssemblyAI | 100 key terms, ≤6 words each, included | |
| Mistral Voxtral | Context biasing, up to 100 terms | |
| Google Chirp 3 | Up to 1,000 phrases | |
| Soniox, OpenAI | Free-text context / keyword hints | |

Names are the weakest word class for recognisers (gap up to 9.7 points; section 3.2). **Design** [inference]: three layers. (1) Bias the recogniser with the top-N dictionary terms that fit the engine's limit, ranked by recent use. (2) Deterministic "sounds-like → spelling" replacements after recognition (sherpa-onnx also has a homophone replacer). (3) Give the clean-up LLM the dictionary as allowed spellings. Add the self-teaching loop from dictation-from-scratch: when the user edits a pasted word, offer to add the correction. This addresses complaint rank 16.

### 5.7 Live partial text plus final polish

[inference] Show local streaming partials in the bubble within a few hundred milliseconds (Moonshine Tiny: 0–84 ms final-text delay on a 2021 phone). Do not paste partials into the target app. On release, replace with the final transcript from the chosen engine, then with the polished text if the LLM returns inside its budget. According to `03-complaints-general.md` (complaint rank 5; not re-checked in this track), Wispr shows no live text, so this would be a visible difference.

### 5.8 Hallucination control

- Prefer transducer models (Parakeet, Nemotron, Zipformer): they emit "blank" on silence instead of inventing text [inference from architecture].
- For Whisper: a speech-presence gate that is safe for whispers (5.1), the model's no-speech and log-probability thresholds, no conditioning on previous text, and a tokens-per-second cap. Moonshine exposes `max_tokens_per_second` (13.0 suggested for non-Latin scripts) [primary]. Research summarised in [arXiv 2501.11378](https://arxiv.org/abs/2501.11378) finds default thresholds alone insufficient [secondary] *(stale? Jan 2025)*.
- Block-list known phantom outputs ("Thank you.", "Thank you for watching.", "you") when the clip has little speech energy [inference; phrases from the two primary sources above].

### 5.9 Confidence and timestamps

Soniox returns confidence scores and timestamps in the base price; ML Kit returns word timing on final results; sherpa-onnx v2.0.2 added forced alignment in all APIs (sources in sections 2–3). **Design** [inference]: store per-word confidence where available; underline low-confidence words in the review sheet; route low-confidence utterances to a second engine when the user has enabled "double-check".

### 5.10 Numbers, dates and other inverse text normalisation

Number-format switches are up to 16% of all errors in the dictation study, and systems disagree wildly (section 3.2) [primary]. SenseVoice has `use_itn`. **Design** [inference]: one deterministic, locale-aware formatter after every engine, with user preferences ("always digits", "spell out one to nine", date and currency formats), so output is identical whichever engine produced it.

---

## 6. Conclusion — recommended stack for Just Talk

### 6.1 Default stack at three tiers

**Tier 1 — Fully offline (the default on first run; no account, no network)**

| Stage | Default | Alternatives the user can pick |
|---|---|---|
| Speech detection | Silero VAD v6.3 for trimming and UI only; whisper-safe OR-gate | TEN VAD (pending licence review) |
| Recogniser, ≥6 GB RAM, language in Parakeet's 25 | **Parakeet TDT 0.6b v3 int8 via sherpa-onnx** (640 MiB) | Nemotron 3.5 streaming multilingual; Parakeet Unified (English) |
| Recogniser, English on 4–6 GB RAM, or "live text first" | **Moonshine v2 Small Streaming** (224 MB); Medium (416 MB) on faster phones | Moonshine Tiny (78 MB) as the instant starter model |
| Recogniser, other languages | SenseVoiceSmall for zh/yue/ja/ko (226 MiB); Whisper base (153 MB) or small (358 MB) elsewhere; Whisper large-v3-turbo on Snapdragon NPU | Qwen3-ASR 0.6B (~1 GB); Android system recogniser (0 MB) |
| Live preview | Moonshine Tiny/Small streaming partials, or re-decoding Parakeet on VAD segments | — |
| Text stages | Dictionary + replacements + number formatter + filler and repeat rules + cue-based corrections ("scratch that", "no wait") + cue-based lists (all deterministic) *(corrected 2026-12-24, addendum 15)* | Opt-in beta: a guarded, time-boxed fine-tuned 0.6–0.8B model, English only, on phones that pass a self-test; Gemma 4 E2B only for enthusiasts on flagships. Gemini Nano not usable here *(corrected 2026-12-24, addendum 15)* |

Selection logic follows the pattern already merged in one open-source Android app: choose by language, gate large models on `ActivityManager.MemoryInfo.totalMem` ≥ 4.5 GiB (4,608 MiB), download only the chosen model, resume downloads, pin files by SHA-256 ([Omi PR #26985](https://github.com/BasedHardware/omi/pull/26985)) [secondary]. That PR describes the RAM gate as a policy estimate and measured no model on a device, so Just Talk has to set its own threshold from device tests.

**Tier 2 — Hybrid (recommended when the user adds a key or a Just Talk plan)**

| Stage | Default | Alternatives |
|---|---|---|
| Live preview | Local Moonshine streaming (same as Tier 1), so text appears even on a bad connection | — |
| Final transcript | **Groq `whisper-large-v3-turbo`** batch ($0.04/h) for cost, or **Soniox `stt-rt-v6`** ($0.12/h) for streaming with context and 60+ languages | Deepgram Nova-3; OpenAI `gpt-transcribe`; Mistral Voxtral Mini Transcribe 3; custom endpoint |
| Clean-up | **Claude Haiku 5.5** (thinking disabled, effort low) or **GPT-6 Luna**; skipped for short utterances | Gemini 3.5 Flash-Lite; a Groq-hosted model (`qwen/qwen3.8-27b` is the one with a measurement; `gpt-oss-20b` reasons by default, see 4.2); custom endpoint |
| Failure path | Network error or timeout → the local transcript is pasted; nothing is lost | — |

**Tier 3 — Maximum quality (cloud)**

| Stage | Default | Alternatives |
|---|---|---|
| Recogniser | **ElevenLabs Scribe (v3 Live / v2 Realtime)** with key terms from the dictionary; `no_verbatim` on for languages where it tests well | **OpenAI `gpt-live-transcribe`** for whisper-heavy or code-switching users (most robust in the dictation study, slowest and most expensive); Gemini 3.5 Transcribe "Smart"; AssemblyAI Universal-3.6 Pro (lost whispered words in the dictation study; test before offering it for whisper use) |
| Clean-up | Built-in (`no_verbatim` / "Smart") when enabled; otherwise Claude Haiku 5.5; Claude Sonnet 5.6 for command mode | Any |
| Safety net | Local engine keeps running in parallel as fallback and for the live preview | — |

### 6.2 Engine-plugin abstraction

[inference] Everything above is one pipeline with swappable stages. Original sketch (Kotlin):

```kotlin
interface SttEngine {
    val id: String
    val capabilities: SttCapabilities
    suspend fun prepare(config: SttConfig): PrepareResult   // download, load, or pre-open a socket
    fun open(params: SessionParams): SttSession              // one dictation
}

interface SttSession : AutoCloseable {
    fun feed(pcm16kMono: ShortArray)        // audio thread; must not block
    val events: Flow<SttEvent>              // Partial, StableSegment, Final, Error
    suspend fun finish(): Transcript        // text + per-word time/confidence when available
}

data class SttCapabilities(
    val location: Location,                 // ON_DEVICE, CLOUD, SYSTEM, CUSTOM_ENDPOINT
    val streaming: Boolean,
    val languages: Set<String>, val autoLanguageWithinSet: Boolean,
    val biasing: Biasing,                   // NONE, PROMPT, KEYTERMS(max), HOTWORDS
    val punctuation: Boolean, val builtInCleanup: Boolean,
    val wordTimestamps: Boolean, val confidences: Boolean,
    val maxUtteranceSeconds: Int?,          // e.g. fixed NPU window
    val downloadMb: Int?, val minRamMb: Int?,
    val costPerAudioHourUsd: Double?, val retention: RetentionInfo?
)

interface VadEngine { fun process(frame: ShortArray): Float }           // speech probability
interface TextStage { suspend fun apply(input: StageInput): StageOutput } // rules, formatter, dictionary, LLM polish, command
```

Rules for the abstraction [inference]:

- A **profile** = recogniser + ordered text stages + clean-up strength + languages. Profiles can be bound per app (package name) and switched from the bubble. This answers complaint rank 8 (no model choice, no per-app rules, global clean-up).
- The pipeline reads capability flags instead of knowing engines: no key-term support → rely on replacements; `builtInCleanup` → skip the LLM stage; `maxUtteranceSeconds` → segment at pauses.
- A generic **custom endpoint** engine (OpenAI-compatible transcription and chat URLs) covers self-hosting and future vendors without an app update.
- Keys live in the Android Keystore; each cloud engine's settings page shows its price, retention policy and a "test connection" button.
- Every engine ships with a small recorded self-test (quiet, noisy, whispered, silent clip) that the user can run on their own phone; results feed the default choice.

### 6.3 End-to-end latency budgets (key release → text in the field)

All rows [inference] built from the cited measurements; they are targets to verify on devices.

| Path | Components | Expected total |
|---|---|---|
| Offline, Moonshine Medium streaming, rules only | finalise 420 ms (Pixel 10a) + rules <10 ms + insert | **≈0.5 s** |
| Offline, Moonshine Small / Tiny | 234 / 92 ms + rules + insert | **≈0.15–0.3 s** |
| Offline, Parakeet v3 on CPU, incremental decode during speech | last segment only: 0–350 ms measured on a Snapdragon 870 live run | **≈0.2–0.5 s** |
| Offline, Parakeet v3 on CPU, one decode of a 10 s utterance | RTF 0.085–0.15 → 0.85–1.5 s | ≈1–1.5 s (avoid; decode incrementally) |
| Offline, Parakeet on Snapdragon NPU | encoder ~40 ms per 13 s window | **<0.2 s** (flagship only) |
| + on-device LLM polish (Gemma 4 E2B, GPU, flagship) | 0.3 s + 50 tokens at ~50/s | +1.0–1.3 s (opt-in) |
| Hybrid, Groq batch + Haiku-class clean-up | upload + decode ≈0.3 s (10 s clip) + clean-up ≈0.4 s (the clean-up figure was measured with a Qwen model on Groq, not Haiku) | **≈0.7–1.0 s** (the macOS reference build measured ≈1 s) |
| Hybrid, short utterance, LLM skipped | ≈0.3 s | **≈0.35 s** |
| Cloud streaming, ElevenLabs + separate clean-up | wait 398 ms (p90 493) + ≈0.4 s | ≈0.8–0.9 s |
| Cloud streaming, ElevenLabs `no_verbatim` (one pass) | wait 395 ms (p90 459) | **≈0.4–0.5 s** |
| Cloud streaming, OpenAI gpt-live-transcribe + clean-up | wait 760 ms (p90 858) + ≈0.4 s | ≈1.2–1.3 s |
| Hands-free instead of push-to-talk | add the end-of-speech wait | +0.45–0.5 s or the user's timeout |

For comparison, Wispr Flow's stated target is under 700 ms at p99 (Wispr and Baseten, section 4.1); what users actually get has no independent measurement (reviewer estimates of 1–2 s, competitor-run benchmarks of roughly 0.4–0.9 s) [secondary]. Streaming sessions take 0.7–1.4 s to open (section 3.2), which is invisible only if the socket is opened at touch-down.

### 6.4 Cost per minute of speech

Assumptions [inference]: one minute of speech ≈ 150 words ≈ 200 text tokens (Google's pricing page assumes 175); delivered as four 15-second utterances; each clean-up call sends about 600 input tokens (instructions, transcript, dictionary) and returns about 50. That is 2,400 input and 200 output tokens per speech-minute.

| Component | Cost per speech-minute |
|---|---|
| Any on-device engine | $0 |
| Groq whisper-large-v3-turbo | $0.00067 (up to about 3× for very short utterances because of the 10 s minimum) |
| Soniox real-time | $0.0020 |
| ElevenLabs Scribe real-time (+ key terms) | $0.0037 (+$0.0013; real-time key terms are $0.08/h, corrected in second pass) |
| OpenAI gpt-transcribe | $0.0045 |
| Deepgram Nova-3 (+ key terms) | $0.0048 (+$0.0013) |
| AssemblyAI Universal-3.6 Pro | $0.0075 of *session* time (session billing per third-party guides) |
| Gemini 3.5 Transcribe | ≈$0.009 (third-party blended estimate; audio input alone ≈$0.005) |
| OpenAI gpt-live-transcribe | $0.017 |
| Clean-up: Claude Haiku 5.5 | ≈$0.00034 (≈$0.00044 allowing for its tokenizer) |
| Clean-up: GPT-6 Luna | ≈$0.00034 |
| Clean-up: Groq gpt-oss-20b | ≈$0.00024–0.00048 (two published prices; excludes reasoning tokens, which one developer reports roughly triple the output for this model) |
| Clean-up: Gemini 3.5 Flash-Lite | ≈$0.0012 |
| Clean-up: Claude Sonnet 5.6 | ≈$0.0068 |

| Tier | Per speech-minute | Heavy user (30 min of speech a day = 15 h a month) |
|---|---|---|
| Offline | $0 | $0 |
| Hybrid (Groq + Haiku 5.5) | ≈$0.0011 | ≈$1.00 |
| Hybrid (Soniox + Haiku 5.5) | ≈$0.0024 | ≈$2.20 |
| Max quality (ElevenLabs + key terms + Haiku 5.5) | ≈$0.0054 | ≈$4.90 (recomputed in second pass with the $0.08/h key-term rate; about $7.50 if the $0.39/h base rate applies) |
| Max quality (gpt-live-transcribe + Haiku 5.5) | ≈$0.0174 | ≈$15.70 |

Wispr Flow Pro is $15 a month, $12 a month on annual billing (Wispr pricing page, re-confirmed by search in the second pass; see `03-complaints-general.md`). With bring-your-own-key, even a heavy Just Talk user on the hybrid tier pays about a dollar a month to the providers; this answers complaint rank 6 (price, subscription-only, word caps).

### 6.5 Download sizes

| Item | Size | When |
|---|---|---|
| Silero VAD | ~2 MB | In the app |
| TEN VAD library | 0.4–0.5 MB | In the app (if licence allows) |
| English punctuation model (int8) | 7.1 MB ([sherpa punctuation docs](https://github.com/k2-fsa/sherpa/blob/master/docs/source/onnx/punctuation/pretrained_models.rst)) [primary] | Only for engines without punctuation |
| Smart Turn v3.2 (int8) | 8 MB | With hands-free mode |
| Moonshine Tiny Streaming | 78 MB | First-run starter (dictation works within about a minute of install) |
| Moonshine Small / Medium Streaming | 224 / 416 MB | Recommended for English on 4–6 GB phones |
| Parakeet TDT 0.6b v3 int8 | 640 MiB (670 MB on disk) | Recommended on ≥6 GB phones |
| Nemotron streaming (English / multilingual) | ≈623 / 627 MB encoder | Optional |
| Whisper base / small (int8) | 153–161 / 358–375 MB | Other languages |
| Whisper large-v3-turbo (ggml q5_0) | 547 MiB | Optional, best with NPU |
| SenseVoiceSmall int8 | 226 MiB | zh / yue / ja / ko |
| Qwen3-ASR 0.6B | ~1 GB | Optional |
| Vosk small English | 40 MB | Very old phones |
| Gemma 4 E2B (LiteRT-LM) | 2.59 GB (8 GB RAM gate) *(corrected 2026-12-24, addendum 15)* | Optional on-device polish |
| Gemini Nano, system recogniser | 0 MB in the app | Where the device provides them; Gemini Nano only inside Just Talk's own screens *(corrected 2026-12-24, addendum 15)* |

Downloads should default to Wi-Fi, be resumable and hash-pinned, and the app should state the size and the RAM requirement before each download [inference].

---

## 7. Design implications for Just Talk

Each item names the Wispr Flow complaint it answers (ranks from `03-complaints-general.md`).

1. **Ship offline dictation as the default, not as a degraded mode** (complaints 2 privacy, 5 cloud dependence, 9 account required). Parakeet v3 and Moonshine v2 make this credible on 2023-and-later mid-range phones. No account is needed for Tier 1.
2. **Always run a local engine, even in cloud tiers** (complaints 1 "fails/hangs", 5 outages, 13 lost dictations). The local transcript is the live preview and the guaranteed fallback, so a network failure never loses speech.
3. **Show live text in the bubble** (complaint 5 "no live text"). Moonshine's documented response latency is about 0.1–0.4 s on a Pixel 10a; in the one phone benchmark, Parakeet's first text appeared 1.0–1.5 s after speech began.
4. **Make clean-up conservative, visible and reversible** (complaint 3 "AI changes my meaning"). Deterministic rules first; LLM skipped for short input; length and overlap guards; "Undo clean-up" always available; strength set per app. Per `03-complaints-general.md`, Android Wispr users cannot turn the rewrite layer off; Just Talk's "Off / Light / Polished" must exist from day one.
5. **Treat dictated text as data, never as instructions** (complaint 3, and a security property). The transcript and any context are delimited; outputs outside the wrapper are discarded. A spoken question must be written down, not answered.
6. **Never gate audio with a VAD that drops whispers** (quality; whisper mode is a selling point). Send all push-to-talk audio; test each engine on whispered clips and label engines from Just Talk's own results. In the study, AssemblyAI and Zoom lost whispered words through their own end-of-turn handling; Qwen3-ASR's loss came from the speech detection in the authors' deployment, not from the model, so it should be tested, not pre-labelled.
7. **Languages are an explicit, small set with a bubble switch** (complaint 12). Restrict detection to the user's set; pass several language hints to engines that take them.
8. **A three-layer personal dictionary** (complaint 16): recogniser biasing within each engine's limits, deterministic replacements, and LLM spelling hints, plus learn-from-edits.
9. **One formatter for numbers, dates and symbols after every engine** so switching engines does not change how "twenty five dollars" is written.
10. **Engine choice is a first-class, per-app setting with honest labels** (complaint 8): price per hour, where audio goes, retention policy, measured speed on this phone, languages, whisper suitability.
11. **Bring your own key, plus a custom endpoint** (complaints 6 price, 8 control, 19 enterprise). Keys in the Android Keystore; batch REST engines first because they need no token server.
12. **Do not depend on Gemini Nano.** It is refused from an input method and expected to be refused from an overlay; offer it only inside Just Talk's own screens (scratchpad, history). Local LLM polish through a bundled runtime is an opt-in beta, English only, enabled after a device self-test *(corrected 2026-12-24, addendum 15)*.
13. **Pick models by device at onboarding** (complaints 1 and 14 resource use): starter model first, then recommend by RAM, chip and language; show RAM and size before download; unload models after an idle timeout (the contributor PR to FUTO Keyboard measured a return to 64 MB 2.5 s after a run).
14. **Open streaming sockets at touch-down and pre-warm the LLM connection** so the 0.7–1.4 s connect time and TLS set-up hide behind speech.
15. **Opt-in "Only my voice" and "Noisy place" modes** built on target-speaker isolation and denoising, tested per engine. No recogniser handles background voices on its own.
16. **Publish a reproducible on-device benchmark** (quiet, noisy, whispered, silent, names, numbers, two-language) and run it in CI for every engine and model update. Users reported accuracy and formatting regressions in Wispr Flow during 2026 (see `03-complaints-general.md`; Wispr's release notes acknowledge formatting issues); Just Talk should catch its own before release.
17. **Pin model versions and hashes, and make every model and provider replaceable.** Groq shut down `llama-3.1-8b-instant` and `llama-3.3-70b-versatile` on 16 Aug 2026 with two months' notice; OpenAI lists `gpt-4o-transcribe`, `gpt-4o-mini-transcribe` and `whisper-1` as deprecated with shutdown on 26 Feb 2027; AssemblyAI's model reference says Universal-3 Pro and Universal-3.5 Pro are deprecated and will route to a newer model after retirement (all three read via search summaries of the vendors' pages): hard-coded model names break.
18. **Licence hygiene.** Ship only MIT/Apache/CC-BY models by default (Moonshine streaming in its 8 MIT languages, Parakeet v3 with attribution, Whisper, Qwen3-ASR). Exclude Moonshine "Community License" models and Kroko until cleared; review the TEN VAD conditions; show attributions in the app.

---

## 8. Open questions / could not verify

**Access limits**

1. Only GitHub-hosted pages could be read directly. Vendor pricing pages, vendor docs, Hugging Face model cards and arXiv could not be opened; everything tagged [primary·s] was read as a search-engine summary and needs one direct check.
2. Nothing was measured on a device.

**On-device speech recognition**

3. *Partly resolved in the second pass:* sherpa-onnx source and changelog show `modified_beam_search` with hot-words for NeMo transducers, TDT and streaming included (#3077, #3895; see 5.6). Still open: how much it improves names on Parakeet TDT v3 / Nemotron, and the speed cost of beam search on a phone. Nobody has published a measurement.
4. Parakeet v3 memory on Android with `disable_prepacking` and external data, or with ONNX Runtime 1.32 (issue #4557 was measured on macOS ARM64 and is still open; peak RSS there stayed near 949 MiB).
5. Licences of Nemotron Speech Streaming, Nemotron 3.5 ASR, Parakeet Unified/Ultra, SenseVoiceSmall, Canary 180m Flash and Cohere Transcribe 2 Nano (Apache-2.0 per Cohere docs, contradicted by one paper table).
6. WER and phone speed for Nemotron streaming, Parakeet Unified, Qwen3-ASR 0.6B, Cohere Transcribe 2 Nano and Canary on Android. No phone benchmark found.
7. Whisper large-v3-turbo CPU speed on phones; Distil-Whisper status in 2026.
8. Kroko's licence (three conflicting descriptions) and its repository README (404 on the default branch).
9. MediaTek NPU builds of any recogniser; any Samsung on-device speech API for third parties.
10. ML Kit GenAI Speech Recognition: exact device list for Advanced mode (two Google pages disagree), supported locales, whether it runs from a background service or keyboard, real accuracy.
11. Gemma 4 E2B: transcription WER, the 30-second audio limit (secondary only). The bundle size is answered: 2.59 GB *(corrected 2026-12-24, addendum 15)*.
12. Whether sherpa-onnx supports Canary-1b-v2; Open ASR figures for Parakeet TDT v2 and Canary-1b-v2 were not re-checked.

**Cloud speech recognition**

13. Cartesia Ink-2, Fireworks Whisper and Azure prices: seen only in third-party summaries, no first-party link retained. Meta Muse Voice Transcribe and Zoom Scribe API prices: not found.
14. Whether Google Chirp 3 supports streaming (Google pages conflict); Gladia prices differ between its own pages.
15. *Mostly resolved in the second pass (search summaries of first-party pages):* Groq's pricing page states the 10-second minimum; OpenAI's deprecations page lists `gpt-4o-mini-transcribe` (and `gpt-4o-transcribe`, `whisper-1`) with shutdown on 26 Feb 2027. Still open: Speechmatics, ElevenLabs base-rate ($0.22 or $0.39/h), Deepgram promotional pricing, AssemblyAI key-term pricing and Mistral Realtime prices, which all returned conflicting figures.
16. Data-retention and training defaults for Soniox, Speechmatics, Mistral, xAI, Gladia and Google; short-lived token mechanisms for AssemblyAI, ElevenLabs and Soniox.
17. The dictation study's English data is one speaker (16 whispered clips) and its authors work for a dictation-software company with commercial ties to some tested providers; its EARS replication on 107 speakers supports the whisper findings but shrinks the AssemblyAI effect. Results need replication on Just Talk's own test set. It did not test Soniox, Speechmatics, Groq, Mistral, xAI or Gladia.
18. The study fetched Silero from the master branch during Oct–early Nov 2026, so it was most likely the v6.2 generation (inference; no version is printed). Whether Silero v6.3 (23 Nov 2026) still drops whispered speech is untested.

**LLM layer**

19. Measured time-to-first-token for Claude Haiku 5.5 and GPT-6 Luna on short clean-up prompts. None found; trackers conflict for Gemini 3.5 Flash-Lite (0.5 s against 4.4 s).
20. The Anthropic price table came from a copy of Anthropic's API reference dated 10 Dec 2026; a second-pass search of Anthropic's public Haiku page showed the same $0.10 / $0.50 (up to 100K-token prompts). A direct read of the live pricing page is still advisable.
21. Groq `gpt-oss-20b` price (two values on Groq's own pages; a tracker says the higher one took effect on 1 Dec 2026) and its clean-up latency (never measured; it reasons by default); Groq 120b and Cerebras prices and speeds (secondary only).
22. Answered for input methods: a visible keyboard does not satisfy AICore's "top foreground app" rule (addendum 15 §3.7) *(corrected 2026-12-24, addendum 15)*. Still open: an accessibility service or overlay window; Gemini Nano latency for Proofreading; the per-app quota size.
23. Clean-up *quality* of any on-device model (Gemma 4 E2B, Gemma 3 270M, Qwen3 0.6B) on dictation transcripts: narrowed, not closed. Desktop evaluations by app developers exist (addendum 15 §3.1); none was run on a phone and none covers a language other than English *(corrected 2026-12-24, addendum 15)*. llama.cpp, MLC and ExecuTorch on Android were not researched in depth in this track.
24. The Wispr Flow architecture figures (700 ms budget, Baseten, fine-tuned Llama) are vendor statements from Wispr's own post and Baseten's customer story, seen through search summaries; they are targets, not measurements. Wispr Flow's real end-to-end latency has no independent published measurement.

**Possibly stale (older than mid-2026)**

25. Cohere's leaderboard comparison table (26 Mar 2026); Artificial Analysis streaming snapshot (May 2026); arXiv 2601.02641 (early 2026); arXiv 2501.11378 (Jan 2025); Vosk model figures (older); sherpa-onnx English punctuation model (Aug 2024); Qualcomm AI Hub timings (about Sep 2026, current but tied to QAIRT 2.51).

---

## Verification log (second pass, 2026-12-23)

A second reviewer re-checked the claims this design depends on most, every claim that rested on one weak source, and the precise numbers, dates and prices. Method: files on github.com were opened and read directly (repositories were downloaded where needed); no other site could be opened directly, so vendor pages were checked only through fresh, differently worded web searches and are marked "search". Statements changed as a result are marked in the text above ("second pass", "corrected", "unverified"). Verdicts: **confirmed**, **partially confirmed** (the note says which part holds), **unverified**, **contradicted**.

| # | Claim checked | Verdict | Evidence and links |
|---|---|---|---|
| 1 | "FUTO measured" Parakeet v3 on a Snapdragon 6 Gen 3: RTF 0.085–0.15, Polish WER 7.4–7.7% against 16.6% for Whisper small, RSS 830–890 MB, 672 MB on disk | Partially confirmed | Every number is in the PR text. The attribution was wrong: the PR is a draft by an outside contributor, opened 14 Dec 2026 and closed unmerged on 15 Dec 2026 by a FUTO maintainer, who said FUTO has its own Parakeet work under way. Polish test = 150 FLEURS clips. [PR #2464](https://github.com/futo-org/android-keyboard/pull/2464) (read directly) |
| 2 | Phone benchmark (Snapdragon 870): Parakeet 4.97% / 9.34% English, 4.47% Spanish, about 1.0 GB RSS, 670 MB; Moonshine and Whisper rows; quote "one model can, and it is Parakeet TDT 0.6b v3" | Confirmed (numbers); quote corrected | All figures match the README and results README. The actual sentence is "One model can serve both languages live on this phone, and it is Parakeet"; the question covered English and Spanish only. One author, one phone, file-fed audio; Whisper and Moonshine Tiny rows use 20 clips per source. [README](https://github.com/davamix/ondevice-streaming-asr-bench), [results](https://github.com/davamix/ondevice-streaming-asr-bench/blob/main/results/README.md) (read directly) |
| 3 | An Android app gates Parakeet at 4.5 GiB RAM; model sizes 640 / 226 / 358 / 153 MiB; SHA-256 pinning; resumable downloads | Confirmed, with a caveat | Merged 2 Dec 2026; gate is `totalMem` ≥ 4,608 MiB. The author calls the gate "a policy estimate" and says device speed and memory were "not measured for any model". [Omi PR #26985](https://github.com/BasedHardware/omi/pull/26985) (read directly) |
| 4 | sherpa-onnx issue #4557: Parakeet v3 resident memory 1,802 MiB by default, 167 MiB after load with pre-packing off and external data | Confirmed, with nuances | Opened 19 Dec 2026, still open, macOS ARM64 only. Peak RSS in the best configuration is still about 949 MiB (about 619 MiB of it reclaimable file-backed pages). Maintainer replied 22 Dec asking about ONNX Runtime 1.32, which alone gives about 929 MiB after load. "Usable on 4 GB phones" stays an inference. [issue #4557](https://github.com/k2-fsa/sherpa-onnx/issues/4557) (read directly) |
| 5 | Hot-word boosting for Parakeet TDT v3 in sherpa-onnx is "unverified" | Resolved: mechanism confirmed in source | The NeMo transducer recogniser accepts `modified_beam_search`, calls `InitHotwords()` and builds a beam-search decoder with `IsTDT()` and `hotwords_score`. Changelog: "Add modified beam search and hotwords support for NeMo transducer models (#3077)" and the streaming equivalent (#3895). Accuracy gain and speed cost on a phone: no measurement exists. [source file](https://github.com/k2-fsa/sherpa-onnx/blob/master/sherpa-onnx/csrc/offline-recognizer-transducer-nemo-impl.h), [CHANGELOG](https://github.com/k2-fsa/sherpa-onnx/blob/master/CHANGELOG.md) (read directly) |
| 6 | sherpa-onnx release facts: v2.0.0 (23 Oct) to v2.0.4 (9 Dec); v2.0.2 adds hot-words as tokens and Whisper language candidates; QNN needs SM8350 or newer; "Only transducer models support hotwords" | Confirmed | Release page and docs match. The release page shows day and month without a year; 2026 is consistent with the changelog order. [releases](https://github.com/k2-fsa/sherpa-onnx/releases), [hotwords docs](https://github.com/k2-fsa/sherpa/tree/master/docs/source/onnx/hotwords) (read directly) |
| 7 | Moonshine v2: MIT; 78 / 224 / 416 MB; 92 / 234 / 420 ms on Pixel 10a; WER 12.00 / 7.84 / 6.65%; key terms "up to 40%" fewer errors; "10 languages" | Partially confirmed | Sizes, latencies, WER and the key-term claim (vendor's own) match the docs. Languages: 8 have MIT streaming models; Korean and Ukrainian are non-commercial only. Text corrected. [available-models](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/available-models.md), [accuracy](https://github.com/moonshine-ai/moonshine/blob/main/docs/models/accuracy.md) (read directly) |
| 8 | Qualcomm AI Hub timings: Whisper large-v3-turbo encoder 122–300 ms; Parakeet v3 encoder 39.7 ms on S25, about 13 s fixed window | Confirmed | `perf.yaml` files (QAIRT 2.51): turbo float encoder about 300 ms (S25), 281–288 ms (S26); quantised 150 ms (S25), 122 ms (S26); Parakeet encoder 39.7–40.8 ms (S25), 32.3–32.5 ms (S26); 1,320 frames. Repository licence is BSD-3-Clause. [models directory](https://github.com/quic/ai-hub-models/tree/main/src/qai_hub_models/models) (read directly) |
| 9 | Dictation study (11 streaming systems): WER, formatted-text, latency and connection-time tables in section 3.2 | Confirmed | Every figure in the report's table matches `paper/tables/*.tex` in the repository (for example quiet 4.8–16.1%, connect medians 660–1,406 ms, Gemini wait 591 → 1,084 ms). Runs 1 Oct–5 Nov 2026. Authors disclose that they work for a dictation-software company with commercial ties to some tested providers. [repository](https://github.com/heylemon-ai/streaming-dictation-asr) (downloaded and read) |
| 10 | Whispered speech: Zoom 34.7% against 8.8% for a system with equal quiet WER; Zoom, AssemblyAI and Qwen3-ASR "fail" on whispering | Partially confirmed | Numbers match. Limits added: 16 clips, one speaker, 95% interval 19.2–60.2% for Zoom. EARS replication (107 speakers): Zoom 25.0%, AssemblyAI 8.1–8.3%, Qwen 32.0%; five other systems under one point of change. Qwen's loss is attributed by the authors to their own deployment's speech detection (32% missing → 6% when relaxed), so it is not a model defect. Text corrected. Same repository, `paper/main.tex`, `paper/tables/ext_ears.tex` |
| 11 | VAD gate: Silero dropping audio raises whispered WER 10.1% → 51.4%; "41.1% at thresholds 0.2–0.4"; TEN VAD 10.7% | Partially confirmed | 10.1 / 51.4 / 10.7 match. 41.1% is the result at threshold 0.2 only (0.4 and 0.3 were also tried). EARS: 11.5% → 38.3% (Silero), 14.4% (TEN). Silero was fetched from the master branch before v6.3 was released, so most likely the v6.2 generation (inference). Text corrected. Same repository |
| 12 | Silence: `whisper-1` wrote text on 10 of 10 silent clips, self-hosted Whisper on 6 of 10 | Confirmed, wording tightened | Self-hosted Whisper wrote only a stray "." or "so" on 6 of 10; `whisper-1` wrote phrases such as "Thank you for watching." Same repository |
| 13 | Clean-up failure modes and latency (453 → 224 ms; about 209 ms + 4 ms per token; 292 ms batch for a 10 s clip; about 1 s end to end) | Confirmed, low weight | All in the README and notebooks. It is one developer's macOS project; the per-token figure is a fit through two runs; the author withdraws one n=5 finding as noise. [dictation-from-scratch](https://github.com/DenisAmbrosov/dictation-from-scratch) (downloaded and read) |
| 14 | The 209 ms + 4 ms per token clean-up figure was measured on Groq `openai/gpt-oss-20b` | Contradicted | The notebooks use `qwen/qwen3.8-27b` on Groq. A code comment says gpt-oss "reasons and cannot be told not to, which costs 3x". No gpt-oss-20b latency was measured anywhere. Table row, cost table and Tier 2 alternatives corrected. Same repository, `notebooks/` |
| 15 | Wispr Flow architecture: cloud only, 700 ms p99 budget (200 ms ASR, 200 ms LLM, 200 ms network), fine-tuned Llama on Baseten, 100+ tokens in under 250 ms | Confirmed as vendor statements (search) | Wispr's own engineering post and Baseten's customer story state these targets. They are targets, not measurements. The weak first-pass citations were demoted. [wisprflow.ai/post/technical-challenges](https://wisprflow.ai/post/technical-challenges), [Baseten customer story](https://www.baseten.co/resources/customers/wispr-flow/) (search summaries) |
| 16 | "100 ms slack" in Wispr's budget; "users report 1–2 s in practice" | Unverified | Wispr does not explain the remaining 100 ms. The 1–2 s figure comes from reviewers' estimates, some on competitors' sites; a competitor's own benchmark reported a median near 0.5 s. No independent measurement with a published method was found. Text reworded |
| 17 | Wispr's own changelog links its mid-2026 accuracy complaints to clean-up that was "too aggressive" | Partially confirmed | A review site and release trackers report that Wispr's "What's new" page lists a fixed Auto Cleanup setting that was "too aggressive for some users" (dated 9 July 2026 by the review site) and acknowledges formatting issues. The first draft's wording was stronger than the source and was made neutral, with attribution; report 03 has the fuller extract (search) |
| 18 | Wispr Flow Pro costs $15 a month, $12 a month billed annually | Confirmed (search) | Wispr pricing page and billing FAQ, via search summaries: [wisprflow.ai/pricing](https://wisprflow.ai/pricing) |
| 19 | Groq `whisper-large-v3-turbo` $0.04 per audio hour; 10-second minimum per request (was tagged secondary) | Confirmed (search of first-party page) | Groq's pricing page states both. [groq.com/pricing](https://groq.com/pricing) |
| 20 | Groq retired `llama-3.1-8b-instant` and `llama-3.3-70b-versatile` on 16 Aug 2026 | Confirmed (search) | Groq deprecations page: announced 17 Jun 2026, shutdown 16 Aug 2026. The dictation-from-scratch notebook independently notes the 17 Jun deprecation. [deprecations](https://console.groq.com/docs/deprecations) |
| 21 | Groq zero data retention can be switched on by any customer | Confirmed (search) | Groq docs: "All customers may enable Zero Data Retention" in Data Controls. One third-party page disagrees; Groq's page wins. [your-data](https://console.groq.com/docs/your-data) |
| 22 | Groq `gpt-oss-20b` price: $0.075 / $0.30 or $0.17 / $0.36 | Partially confirmed | Both figures circulate. A pricing tracker reports a rise from the first to the second on 1 Dec 2026; Groq's launch post said $0.10 / $0.50. Not settled without opening Groq's page |
| 23 | ElevenLabs Scribe real-time $0.22/h; key terms +$0.05/h | $0.22/h partially confirmed; +$0.05/h contradicted | Pricing page (search) shows $0.22/h; older pages and aggregators show $0.39/h. Key-term prompting is +$0.08/h for real-time; $0.05/h is the batch add-on. Tables and the Max-quality tier recomputed ($0.0054 per minute, about $4.90 a month). [elevenlabs.io/pricing/api](https://elevenlabs.io/pricing/api) |
| 24 | ElevenLabs real-time key terms: up to 100 terms within 1,000 characters | Partially confirmed | The newest English docs page says 100 terms and 1,000 characters in total; older and translated copies say 50 terms of 20 characters. "Zero retention is enterprise only" was not re-confirmed (search) |
| 25 | Soniox real-time $0.12/h; xAI streaming $0.20/h | Confirmed (search) | Soniox pricing ($0.12/h real-time, $0.10/h async, token-based billing); xAI docs ($0.20/h streaming, $0.10/h REST). The "$1.50 per million context tokens" detail for Soniox was not found |
| 26 | OpenAI `gpt-transcribe` $0.0045/min; `gpt-live-transcribe` $0.017/min; `gpt-4o-transcribe` "deprecated" | Confirmed (search) | Pricing page figures match. OpenAI's deprecations page lists `gpt-4o-transcribe`, `gpt-4o-mini-transcribe` and `whisper-1` with shutdown on 26 Feb 2027. [deprecations](https://developers.openai.com/api/docs/deprecations) |
| 27 | Deepgram Nova-3 $0.0048/min ($0.0058 multilingual), Flux $0.0065; short-lived tokens (30 s default, up to 3,600 s) | Confirmed (search), one caveat | Prices and token mechanism match Deepgram's pages. Third-party trackers call $0.0048 a promotional rate against $0.0077 regular; unconfirmed. [deepgram.com/pricing](https://deepgram.com/pricing) |
| 28 | AssemblyAI Universal-3.6 Pro real-time $0.45/h, billed on session time, key terms included | Partially confirmed | $0.45/h matches. Session-time billing is supported only by third-party guides. Key-term cost is reported three ways. A newer "STT-3.7" generation is now advertised. [assemblyai.com/pricing](https://www.assemblyai.com/pricing) (search) |
| 29 | "AssemblyAI re-routed Universal-3 Pro" | Unverified | No source says the alias was re-routed. AssemblyAI's model reference says Universal-3 Pro and 3.5 Pro are deprecated and will route to a newer model after a retirement date still to be announced. Reworded |
| 30 | Gemini 3.5 Transcribe: $3.50 per million audio-input tokens, $21 per million output; "Google's own blended estimate about $0.009/min" | Partially confirmed | Token prices match Google's page. The $0.009/min figure comes from third parties (for example an AI gateway listing of $0.54 per audio hour), not from Google. Reworded. [Gemini pricing](https://ai.google.dev/gemini-api/docs/pricing) (search) |
| 31 | Speechmatics real-time $0.27/h (Enhanced $0.54/h) | Unverified | Second-pass searches returned $0.20/h and $0.40/h for the same product. Marked unverified in the table |
| 32 | Mistral Voxtral 3: launched 20 Oct 2026, Mini Transcribe 3 $0.0035/min, Realtime $0.008/min, 3.1 preview 21 Dec 2026 | Partially confirmed | Launch date (20–22 Oct by source), closed weights and "from $0.0035/min" corroborated by press. Realtime price and the 21 Dec preview were not found (search) |
| 33 | Claude Haiku 5.5: $0.10 / $0.50 per million tokens; thinking on by default and can be disabled only at effort `high` or below; default effort `medium`; no prefill; non-default sampling values rejected; newer tokenizer produces about 30% more tokens; refusals have no server-side fallback | Confirmed | Anthropic's API reference (copy dated 10 Dec 2026) states each point; it adds a $0.50 / $2.50 rate for prompts over 100K tokens and a 512-token caching minimum. Anthropic's public Haiku page shows the same base price (search) |
| 34 | OpenAI GPT-6 Luna $0.10 / $0.50, cached input $0.01 | Partially confirmed | Several independent price trackers agree; one cached copy of the pricing page showed $0.05 / $0.25, probably the batch tier (search) |
| 35 | ML Kit GenAI: `BACKGROUND_USE_BLOCKED` when the app is not the top foreground app; quota error 27; Rewriting limited to 7 languages and under 256 tokens | Confirmed (search), nuance added | Google's overview states the foreground rule, including for foreground services. The reference says the error can also signal exhausted quota. `PER_APP_BATTERY_USE_QUOTA_EXCEEDED` = 27 confirmed. Limits re-confirmed for Rewriting only. Since measured from an input method: refused in 13 ms (addendum 15 §3.7) *(corrected 2026-12-24, addendum 15)*. [error reference](https://developers.google.com/android/reference/com/google/mlkit/genai/common/GenAiException.ErrorCode) |
| 36 | ML Kit GenAI Speech Recognition "guide pins `1.0.0-beta1`" | Unverified | Sources conflict: a "latest versions" table shows `1.0.0-beta1` (8 Dec 2026); guide pages show `1.0.0-alpha1` or `alpha2`. Google's Maven host could not be opened. Basic (API 31+) and Advanced (Gemini Nano) modes are confirmed (search) |
| 37 | LiteRT-LM: Gemma 4 E2B audio 1.9 s clip in 1.4 s on CPU and 0.11–0.23 s on NPU (issue #4183); v0.21.0; Kotlin API stable; drafter speed-up 1.69× / 2.18× | Partially confirmed | Issue figures, release (17 Dec) and README status confirmed by direct read. The per-model drafter figures were not found; Google says "up to 2.2×". Reworded. [LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM) |
| 38 | Gemma 4 E2B on Galaxy S26 Ultra: GPU 52.1 tokens/s decode, 0.3 s to first token; CPU 47 tokens/s, 1.8 s | Confirmed (search) | Google's model page and model card figures match (GPU 3,808 prefill / 52.1 decode; CPU 557 / 47) |
| 39 | TEN VAD: Apache 2.0 with additional conditions (no competing with Agora's offerings); library 373–532 KB | Confirmed | [LICENSE](https://github.com/TEN-framework/ten-vad/blob/main/LICENSE), [README](https://github.com/TEN-framework/ten-vad) (read directly) |
| 40 | Smart Turn v3.2: BSD 2-Clause, about 8 MB int8, 23 languages; Silero VAD: MIT, about 2 MB, under 1 ms per chunk, v6.3 on 23 Nov | Confirmed | [smart-turn](https://github.com/pipecat-ai/smart-turn), [silero-vad](https://github.com/snakers4/silero-vad) (read directly). Silero's "91% against 82%" whisper claim is the vendor's own |
| 41 | Other repository facts: Qwen3-ASR Apache-2.0, 30 languages; Kyutai STT delays 0.5 s / 2.5 s; Vosk small English 40 MB, 9.85% WER; whisper.cpp model sizes and `--vad` | Confirmed | READMEs read directly: [Qwen3-ASR](https://github.com/QwenLM/Qwen3-ASR), [Kyutai](https://github.com/kyutai-labs/delayed-streams-modeling), [whisper.cpp](https://github.com/ggml-org/whisper.cpp), Vosk models page |
| 42 | Parakeet TDT 0.6b v3 model card: Open ASR average 6.34%, 25 European languages, CC-BY-4.0; multilingual averages 11.97 / 7.83 / 11.98% | Partially confirmed | 6.34%, 25 languages and the licence are corroborated by Qualcomm's README, the phone benchmark and search summaries of the card. The three multilingual averages were seen attributed to v3 only on a third-party page |
| 43 | Cost arithmetic in section 6.4 and the executive summary ($0.60–4.40 a month; $0.00034 per minute for clean-up; tier totals) | Confirmed, one row corrected | All figures reproduce from the stated assumptions except the ElevenLabs key-term add-on and the tier that uses it (now $0.0054 per minute, about $4.90 a month) |
| 44 | "Wispr shows no live text" (section 5.7) | Not checked in this track | Attributed to `03-complaints-general.md` in the text; see that report's own verification log |

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §1 item 11; §4.3 blocking constraint; §6.5 size table; §7 item 12; §8 question 22; log row 35 | "May refuse; needs a device test" → refused from an input method in 13 ms (one developer's report); overlay untested. Use only inside Just Talk's own screens | 15 |
| C2 | §2.2 Gemma row; §6.5 size table; §8 question 11 | Gemma 4 E2B "multi-GB, size not captured" → 2.59 GB, gated to 8 GB RAM in Google's Gallery app | 15 |
| C3 | §4.3 Gemma reading; §6.1 Tier 1 text stages | Rules widened to cue-based corrections and lists; on-device polish narrowed to an opt-in beta, English only, after a self-test | 15 |
| C4 | §4.3 smaller models; §8 question 23 | "No clean-up quality benchmark exists" → desktop evaluations exist, English only; still none run on a phone. Phone latency figures added | 15 |

### Source credibility

- **heylemon-ai/streaming-dictation-asr (arXiv 2611.16919).** The strongest evidence in this report: open code, data and transcripts, and its tables reproduce. It is still a vendor study (the authors work for a dictation-software company with disclosed commercial ties to some tested providers), the English audio is one speaker, the whispered set is 16 clips, and it has not been replicated by anyone else. Use its direction of effect, not its rankings.
- **davamix/ondevice-streaming-asr-bench.** A careful single-author lab notebook on one 2021 phone, file-fed, English and Spanish only, 20–100 clips per row. Good for orders of magnitude; not a substitute for Just Talk's own device tests.
- **Contributor PR #2464 to FUTO Keyboard.** One outside contributor's measurements in a draft that was closed unmerged a day later. Not FUTO's data and not peer-reviewed. The numbers are plausible and agree with the other phone benchmark, nothing more.
- **Omi PR #26985.** Merged production code, so the sizes and the selection logic are real; the RAM threshold is a stated estimate and nothing was measured on a device.
- **sherpa-onnx issue #4557.** One user's macOS measurement, open, not reproduced on Android.
- **dictation-from-scratch.** A macOS learning project with sample sizes of two to five. Useful for naming failure modes; its timings are indicative only.
- **Vendor documentation read directly (Moonshine, Qualcomm AI Hub, TEN VAD, Silero, Smart Turn, sherpa-onnx, LiteRT-LM).** Reliable for sizes, licences and API behaviour. Accuracy and speed claims in them are the vendors' own and were measured on their hardware.
- **Vendor pricing and policy pages (Groq, ElevenLabs, Soniox, xAI, OpenAI, Deepgram, AssemblyAI, Google, Speechmatics, Mistral, Wispr, Baseten).** First-party, but seen only as search summaries in both passes. Several returned conflicting figures (ElevenLabs, Speechmatics, Deepgram, AssemblyAI key terms, Groq gpt-oss-20b). Open each page before a price is put in the product or the spec.
- **Anthropic prices and API behaviour.** From a copy of Anthropic's own API reference dated 10 Dec 2026, which is first-party but was not read at a public URL; the public page agreed on the base price.
- **Weak secondary sources:** unofficial write-ups about Wispr's architecture (no longer cited), review and comparison sites for Wispr latency and changelog wording (several are run by competing dictation vendors), price-tracker and aggregator sites, and the koalino issue cited for MediaTek. None should carry a design decision alone.
- **Search summaries in general.** They can merge pages, drop dates and repeat stale prices. Where two summaries disagreed the report now says so instead of picking one.
