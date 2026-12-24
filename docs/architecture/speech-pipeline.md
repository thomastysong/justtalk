# Speech pipeline

**Status:** follows design brief revision 4; not built and not tested on a phone.
**Owner document:** [`00-design-brief.md`](../00-design-brief.md). If this file disagrees with it, the brief wins.
**Read this if you are…** building capture, the journal, the engine process, the model manager or the measuring harness; choosing models; or testing T1, T2, T4, T5, T6, T8 or T12.

This file owns JT-CAP, JT-ENG and JT-QA, and the speech half of JT-LANG and JT-FIX: from touch to raw transcript. Processes, threads and interfaces are in [`overview.md`](overview.md); how Android lets the microphone start is in [`android-integration.md`](android-integration.md) §6; what happens to the words next is in [`text-pipeline.md`](text-pipeline.md). Requirement-level acceptance criteria are in the [PRD](../product/prd.md) §7.4–7.6. Spikes are defined in the [roadmap](../product/roadmap.md) §4.

**How claims are marked.** Nothing here was run on a device.

| Mark | Meaning |
|---|---|
| **[source]** | Read in source code, a repository file or a licence file |
| **[vendor]** | Vendor documentation or the vendor's own figures. Android, Google and provider pages were seen only as search extracts |
| **[one bench]** | One outside author's measurement on one phone: an order of magnitude, not a fact about our phones |
| **[spike]** | An inference, to prove in a spike |
| † | A starting value chosen here; S5 replaces it unless another spike is named |

## 1. Shape

```mermaid
flowchart LR
  subgraph M["App process"]
    T[Press] --> R[Recorder] --> RB[Ring buffer] --> J[(Journal)]
    RB --> E[Level and energy detector]
    C[Chain runner]
  end
  subgraph G["Engine process"]
    V[Speech detector] --> S[Segmenter]
    S --> L[Live engine]
    S --> F[Final engine]
    X[Remote clients]
  end
  J -- "frames by sample index" --> V
  J -- "frames by sample index" --> X
  L -- partials --> C
  F -- words --> C
  X -- words --> C
  C --> D[Doubt marker] --> TP[Text pipeline]
```

1. **One clock.** Every time value is a sample index from the start of the session. A pause adds a marker, never samples.
2. **Journal first.** The journal thread takes each frame into its open record, then passes it to the engines without waiting for the flush. An engine that starts late, restarts or falls behind is fed from the sample it missed.
3. **No model runs in the app process**, not even the speech detector (JT-ENG-04). If the engine process is down, timers run on the energy detector alone.

| Milestone | What this pipeline ships |
|---|---|
| **M1a** | Keyboard and in-app capture with the phone microphone, journal, model manager, harness; **one** default engine plus the starter; live text in the keyboard. English; any other language only once its engine has passed S5, and then in Exact. A phone that cannot run the default stays on the starter |
| **M1b** | Capture from the Bead, auto-finish, screen-reader handling, a lost microphone handled |
| **M2** | The languages table, *My languages* and mixed pairs, remote engines and chains, "offline only", the phone's recogniser if L6 passes, Live text on the Bead, doubtful words, microphone picker, other-audio choices, model rollback |
| **M3** | Shared audio files, system recogniser, *Quiet voice* and *Noisy place*, bring a model file, the offline edition |
| **Later** | *Only my voice* |

## 2. Capture

### 2.1 Format and source

| Item | Decision | Basis |
|---|---|---|
| Audio source | `VOICE_RECOGNITION` on every path, never marked privacy-sensitive | The audio-policy branch for an accessibility service "on top" admits only this source or `HOTWORD` **[source]**; behaviour per maker **[spike S3]** (research 08 §4.2) |
| Format | 16 kHz, mono, 16-bit PCM: 1.92 MB a minute | Research 08 §4.4 |
| Buffers | Recorder at least 500 ms †; ring 10 s †; overflow is a reported failure, not a silent gap | Survives a scheduling stall |
| Silenced microphone | Register `AudioRecordingCallback` before capture; check `isClientSilenced()` | **[vendor]** (research 08 §4.3) |
| "No sound from the microphone" | Silenced, or one second † (S3) of exact zeros | Never triggered by a quiet speaker (JT-BEAD-02) |

### 2.2 Start (JT-CAP-01, JT-CAP-02)

1. **Touch down.** Nothing opens.
2. **Classified as a press** (about 100 ms, or on lift if earlier). This is the zero point of T6. In parallel: the service promotes itself, the recorder starts, the journal opens, the engine process is woken and the first remote connection opens (JT-ENG-07). The hue and the size step show from the moment the microphone opens, with the label "Starting…".
3. **First audio frame.** The open cue (a haptic, and an earcon where sounds are on), the timer and the word "Listening" come now, never before. In a hold the timer joins when the hold is confirmed.
4. **Engines catch up** from sample 0 whenever they are ready.

The keyboard, the app and other triggers skip step 1. On the Working Bead a tap opens no microphone: it shows "Still writing the last one" (brief §6.2). So a hold there (M2) counts as a press only when it is confirmed at the hold threshold; the microphone opens then, not at 100 ms. What happens when Android refuses the start (JT-CAP-08) is in android-integration §6.3.

The open cue, sound or haptic, may be heard in the recording (spike S3), so its sample range is journaled and never counts as speech; the audio under it is kept, because the user may already be talking. People also let go early: S5 tests 0, 100 and 200 ms of extra recording after release. The default is 0, because the hue must match the recorder.

### 2.3 What voice-activity detection may do (JT-CAP-05)

A frame counts as speech if **either** detector says so: Silero VAD (MIT, about 2 MB, under 1 ms a chunk **[vendor]**) **or** energy at least 6 dB † above a running noise floor (the quietest level of the last 5 s †). In one study, dropping what Silero called silence raised word errors on whispers from 10.1% to 51.4%, and from 11.5% to 38.3% on a 107-speaker set (research 09 §5.1; probably an earlier Silero version). TEN VAD did far better there but is excluded: its licence forbids competing with its owner's offerings **[source]**.

| Job | Hold to talk | Hands-free |
|---|---|---|
| Discard audio | **Never.** Every sample from first frame to release reaches the recogniser | The journal keeps everything. Stretches over 2 s † where neither detector hears speech skip the recogniser; if the take comes back empty they are decoded after all |
| Trim the ends | No | Yes, leaving 500 ms † before and 300 ms † after |
| Cut segments (§4.4) | Yes; every sample belongs to a segment | Yes |
| Timers: 8 s without a sound, 120 s † without speech, auto-finish (below) | None | Yes |
| Short hold (under about 600 ms), released on the Bead, with no speech becomes a tap | Yes | — |
| Neither detector heard speech, yet the engine returned text (Whisper invents phrases on silence) | Text that is only a lone mark or a phrase on the bundled phantom list ("you", "Thank you for watching") counts as an empty result. **Any other text is used**, because it may be a whisper; the Receipt notes it | Same |

**No signal, no words and nobody spoke** are three different cases (JT-BEAD-01, JT-BEAD-02):

| Case | How it is known | What happens |
|---|---|---|
| No signal | The microphone is silenced or sends only zeros (§2.1) | "No sound from the microphone" shows during the session. A screen reader says it once, after the microphone has closed |
| No words | Either detector heard something, but the result is empty | One line says "No words found · Try again". *Try again* does not repeat the same pass: it skips no quiet part, uses the next engine in the chain if there is one, and lets the user pick another of their languages |
| Nobody spoke | The user finished the session, there was a signal, neither detector heard speech, and the result is empty | The session ends silently, with a quiet row in History. With a screen reader running it says "Stopped. Nothing was heard." |

The last two have no outcome, count in no figure, are `no_words` for automation, and keep their audio (§3). A hands-free session that "Still there?" cancels is *Cancelled · Recover* instead.

**"Still there?"** (JT-BEAD-02). *Doubtful* sound is loud enough for the energy detector, but Silero does not call it speech. For the 8 s limit it counts as speech, so the countdown cancels only a hands-free session in which neither detector has heard anything. The 120 s † limit (`capture.long_silence_pause_s`, can be off) runs from the last speech Silero heard, or from the start if it heard none. The same countdown shows, then the session pauses. So a session with only doubtful sound is paused, never cancelled. What is said after the pause is not recorded, and the pill says so.

**Auto-finish** is off by default; when on, 1–10 s, default 2 s, counted from the last speech either detector heard. A turn-end model (Smart Turn v3.2: BSD-2-Clause, 8 MB, 23 languages **[source]**) may later lengthen the wait after an unfinished sentence, never shorten it.

### 2.4 Microphones and Bluetooth (JT-CAP-06)

The phone microphone is used even when a headset is connected. Each other input is opted in once per device.

| Input | Route | Expect |
|---|---|---|
| Phone, wired, USB | `setPreferredDevice()` | No added delay expected; not checked at source **[spike S3]** |
| Classic Bluetooth | Android 12+: `setCommunicationDevice()`; on error clear and retry once. Android 10 and 11: `startBluetoothSco()`, which fails silently without `MODIFY_AUDIO_SETTINGS` **[source]**. That permission is granted at install and never asked for (android-integration §9) | Lower audio quality **[vendor]**; about 1 s to open, an estimate (research 08 §4.4) |
| LE Audio | `setPreferredDevice()` on a `TYPE_BLE_HEADSET` input | Better quality **[vendor]** |
| Hearing aid | In the picker when Android lists it as an input; opened by the route for the type Android reports | Which phones list one is not established |

The Bead says "Starting…" until the headset delivers a frame. After 3 s † (S3) *Needs you* names the headset and offers "Use the phone's microphone". Connecting a device mid-session changes nothing. If the microphone in use disappears, capture moves to the phone's own, the pill says so, the journal records it, and nothing already said is lost (M1b).

### 2.5 Other sound (JT-CAP-10)

- **Other audio.** Default **pause**: music from the phone's speaker would be recorded, and background voices broke every recogniser in the one dictation study (research 09 §3.2). *Pause* and *lower* are transient audio-focus requests made once the service is in the foreground and released when the recorder stops, not when text lands.
- **Interruptions.** An incoming call, the screen turning off, a password box taking focus, another display being connected, or an app where a shipped privacy rule or Presenting hides the Bead coming to the front pauses the session, with the microphone closed. If the user says that the display is their own, the dictation carries on. A pause left alone for ten minutes is filed in History as *Kept*, never inserted (JT-BEAD-02). During a call no dictation can start: the Bead says "You are in a call".
- **The screen** stays on while the user dictates hands-free, because a pause follows when it turns off. The setting (`capture.keep_screen_on`) can be switched off.
- **Screen reader.** Default *wait for it*: the recorder starts when its speech stops, or after 1.5 s †, so T6 is reported separately with a screen reader running. Android tells an app which kinds of audio are playing **[source]**, and Google's TalkBack speaks with the accessibility usage **[source]**, so the recorder waits until none of that kind is active. S8 confirms this with other screen readers; if it fails, the wait is a fixed delay. On the phone's speaker, moving the screen reader's focus to a control of the pill pauses the session, because the control's name would be recorded. *Cancel its echo* stays hidden until proven: the echo-cancelling audio source is privacy-sensitive and falls outside the policy branch in §2.1.

### 2.6 Optional aids (JT-CAP-07)

All off by default. They change only the copy sent to the engine; the journal keeps the original.

| Aid | What it does | Offered when |
|---|---|---|
| *Quiet voice* | Raises gain, never skips a stretch, prefers the engine with the best whispered score | Always |
| *Noisy place* | Noise suppression in the bundled runtime (GTCRN or DPDFNet) | Per engine, only if the noisy clips get no worse. Evidence is mixed (research 09 §5.4) |
| *Only my voice* (later, D14) | Isolates the speaker after a 3-second sample (VoxLock, Apache-2.0 **[source]**) | After its own spike |

## 3. Journal (JT-CAP-03, JT-CAP-04)

One append-only file per session, in app-private storage that opens only after first unlock, excluded from backup.

| Record | Contents |
|---|---|
| Head (record 0, in clear) | Format version, random session id, wrapped session key. Nothing else is readable without the key |
| Session | Start time, input device, surface, Mode id and version, active languages, resolved chain |
| Audio | 0.5 s † of samples (16,000 bytes) with the first sample index |
| Event | Paused, resumed, device changed, open-cue range, released, cancelled, engine left and why, send issued, outcome or why there is none |
| Segment, result | Words with their times; the original; the final text |

**On disk.** Each record is a 16-byte clear prefix (4-byte marker, type, record number, payload length), the sealed payload, and a 16-byte tag. A reader that meets a bad prefix or tag skips to the next marker, so damage costs one record.

**Write cadence.** Each audio record is sealed, written and flushed as it fills. A kill loses at most the open record and the write in flight, inside the brief's one second. S5 measures what the flush costs on slow storage.

**Encryption.** AES-256-GCM under a per-session key, itself wrapped by an Android Keystore key that needs no user prompt. The nonce is the record number; session id and prefix are authenticated, so records cannot be swapped. Recovery writes to a second file with its own key, because continuing the first could reuse the number of a torn record. Key policy belongs to [`data-privacy-security.md`](data-privacy-security.md) §4.

**Recovery**

| What died | What happens |
|---|---|
| Engine process | Restarted and fed from the end of the last finished segment, once. A second loss in the same session ends in *Problem*, audio safe |
| App process | At next start ([`reliability-health.md`](reliability-health.md) §5) the good records are recognised and tidied **on this phone; nothing goes to a remote recogniser or language model until the user taps**. The session appears in History as recovered and is never inserted by itself |
| Network | §5 |

**Retention.** When a session closes, its History row is committed first; the file is then moved, not copied, to become the History audio.

| Session | Kept |
|---|---|
| Normal | Audio 7 days, text until deleted (user's setting) |
| Cancelled; an empty result, with or without sound (§2.3); a take of which the text stages left nothing ([`text-pipeline.md`](text-pipeline.md) §1) | 24 hours († for the last two), so a whisper an engine missed can be re-run. Exception: opening More when neither detector heard speech drops the session at once (brief §6.3) |
| "Keep nothing" on, or an app or text box kept out of History (brief §6.4, §8) | Until the result is dismissed or the next dictation starts; Cancel deletes at once, and so does an empty result, with no *Try again*. Words recovered after a kill are offered once before their file is deleted |

At 30 minutes a day, seven days of raw audio is about 400 MB. The file may be compressed later, while the phone is charging; a lossless codec is worth testing, and none has been chosen.

**Storage floor.** At 200 MB † free (settable, 100–2,000 MB †) a session stops, keeps what it has and says why; below it a press is refused with the reason. There is no time limit: a microphone foreground service has none on the platform **[vendor]** (research 08 §4.3).

## 4. Engines

### 4.1 Contract (JT-ENG-01)

The interface is in overview §4. This file adds these capability flags to it:

| Flag | Read by |
|---|---|
| `detectsWithinOwnSet`, `acceptsLanguageHints` | Language choice (§6) |
| `biasing`: none, prompt or terms | Vocabulary (§4.6) |
| `wordTimes`, `confidence` | Segmenter, doubt marker (§8) |
| `speedOnThisPhone`, from the speed test | Default choice, engine picker |

A **transcript**, before any text stage, is *the original* (JT-TXT-02). It is a list of words, each with an id, text, start and end sample, and confidence and language if known, plus the pause lengths Tidy uses for paragraphs. Text stages must carry source word ids onto every output word; §8 depends on it.

### 4.2 Runtime

**sherpa-onnx** (Apache-2.0), speech-only build, on the processor with four threads †. One library covers every model family below plus Silero, noise suppression, language identification, punctuation and forced alignment, and it ships in an Android dictation app today **[source]** (research 06 §B.3).

- **Open risk for the starter.** sherpa-onnx loads Moonshine v2 **[source]**, but whether it runs the streaming models as streams is not established. If it does not, Moonshine's own library (MIT) ships too, or transcribe.cpp, which documents streaming for the English ones (research 06 §C.2).
- That library also holds Moonshine's key terms; sherpa-onnx documents hot words for transducer models only **[source]**. S7 decides whether they alone are worth a second runtime.
- transcribe.cpp (MIT) is the fallback if sherpa-onnx fails S5. One Android app ships it with a 486 MB, 4-bit fine-tune of Parakeet v3 **[source]** (research 06 §B.2).
- **16 KB memory pages.** Google Play requires native libraries to support them **[vendor]**. An engine whose library fails the build check ([`test-strategy.md`](test-strategy.md) §3.9) is no candidate until it is rebuilt.
- Neural processors come later: Qualcomm builds are one binary per chip with a fixed window, and no MediaTek build was found (research 09 §2.4). Native code is never downloaded, only weights.

### 4.3 Models

Candidates: S5 picks. Accuracy is English word errors, clean / noisy; *load* is processing time as a share of the audio length while streaming. Both come from one Snapdragon 870 phone on 20–100 clips a row (research 09 §2.2). Sizes are in MB; figures the research gives in MiB or GB are converted. "Not shippable yet" means the [`licence-register.md`](licence-register.md) row is not cleared. Until Parakeet's row is, the default on Mid and High phones is provisional (brief §14).

| Model | Planned role | Languages | Download | Peak memory | Accuracy and speed **[one bench]** | Licence |
|---|---|---|---|---|---|---|
| **Moonshine v2 Tiny streaming** | **Starter**; live engine on High | English, Spanish, German, Arabic, Japanese, Mandarin, Tagalog, Vietnamese | 78 MB | 391–435 MB | 11.25% / 14.43%; final text 0–84 ms after speech; load 0.40–0.42 | MIT **[source]** |
| **Moonshine v2 Small streaming** | **Default on Low**, from M2 | English, Spanish, German, Japanese | 224 MB English, 122 MB Spanish | 730 / 640 MB | 7.36% / 8.92%; 199–478 ms; load 0.70–0.73 | MIT **[source]** |
| **Parakeet TDT 0.6b v3**, int8 | **Default on Mid and High** | 25 European, detected automatically | 671 MB | 830–1,170 MB | 4.97% / 9.34%; Spanish 4.47%; load 0.59–0.61 when re-decoding for live text. Second author, Snapdragon 6 Gen 3: one decode takes 0.085–0.15 × the audio length, first load 4–7 s | CC BY 4.0, seen second-hand; one NVIDIA page names another licence. Not shippable yet |
| Moonshine v2 Medium streaming | English alternative on Mid and High | English | 416 MB | 967 MB | 4.71% / 7.02%; 515–749 ms; load 0.78–0.81 | MIT **[source]** |
| SenseVoiceSmall | Candidate | Mandarin, Cantonese, Japanese, Korean, English | 237 MB | Not measured | None | Not verified. Not shippable yet |
| Nemotron 3.5 streaming 0.6b | Experimental | 19 "transcription-ready" locales, among them Hindi, Turkish, Korean, Arabic | 475 or 627 MB; sources differ | Not measured | None on a phone; slower than real time on one maintainer's desktop | OpenMDW-1.1, terms not read. Not shippable yet |
| Whisper base / small, int8 | Last resort where nothing else covers the language; runs only if the user allows it (§5) | 99 in name | 153–161 / 358–375 MB | 572 / 997 MB | 11.88% / 22.82%; 5.31% / 14.43%, but small ran at 1.24–1.36 × real time | MIT per repository; the weights' own licence file was not read. Not shippable yet |

What the table hides:

- **Known export defect.** int8 Parakeet v3 files made before 14 December 2026 silently drop speech on some recordings **[source]** (research 06 §C.2). Only later exports may ship. The figures above may predate the fix, so S5 measures them all again.
- **Small is not that small, or that light.** It saves only about 100–440 MB of peak memory over Parakeet, and it kept a 2021 chip busy for 0.70–0.73 of real time. A 4 GB phone may have to stay on Tiny.
- **The audio was fed from files.** The author saw about 0.2 s more delay from a live microphone.
- **Medium is a real rival for English.** On that phone it beat Parakeet clean and noisy, and it streams, but its load leaves little room for heat. Parakeet is the plan because one file covers 25 languages. S5 compares them directly.
- **The starter is one file set per language** (inferred from Small's per-language sizes). The app ships English. Each of the other seven is a first-run download under JT-ONB-02, offered once it has passed S5.
- **Only some Moonshine files are free to ship.** The streaming models and English Tiny and Base are MIT. Its Korean and Ukrainian models, and the older non-streaming models in other languages, are non-commercial and never listed **[source]**. Files from before 30 July 2026 had worse quantisation; pin later ones.

**Phone classes** (all values †):

| Class | Rule | Live engine | Final engine |
|---|---|---|---|
| **Low** | Either Mid condition fails, or Parakeet fails its self-test | The final engine's own partials | M1a and M1b: Tiny, the starter. From M2: Moonshine Small if it keeps up (§4.4, long dictation), else Tiny |
| **Mid** | Android reports 4,832 MB of memory or more, and Parakeet decodes at 0.15 × the audio length or faster (§4.4) | Parakeet, re-decoding the open segment | Parakeet |
| **High** | Mid, plus room for both models at once (about 8 GB phones and up), and both keep up together | Moonshine Tiny where it covers the language, else as Mid | Parakeet |

4,832 MB is another project's untested estimate (research 09 §6.1), used first because it falls between 4 GB and 6 GB phones. It puts the 4 GB Xiaomi, one of the three reference phones (brief §2.1), in Low.

### 4.4 Segments, live text and the final pass

Decoding a ten-second take once, after release, would take 0.85–1.5 s at the published rates and miss T4. So the final engine decodes **while the user speaks** and only the tail is left.

For engines that do not stream (Parakeet, Whisper, SenseVoice):

1. **Cut at a pause:** 400 ms † without speech and at least 1.5 s † in the open segment.
2. **No pause?** Decode the open segment every 1.0 s †. Words that two decodes in a row agree on, and that end at least 0.5 s † before the end of the earlier one, are settled. Split after the last settled word with 0.5 s † of overlap; drop repeats at the seam by matching word and time.
3. **Hard limit:** the smaller of 30 s † and the engine's own maximum. One shipping app uses 28 s for Whisper, 60 s for SenseVoice and 120 s for Parakeet (research 06 §B.3).
4. **Pad** 0.5 s of silence before each segment for Parakeet; without it whole sentences vanished **[one bench]**.

**What that leaves at release.** By arithmetic, for a speaker who never pauses the open segment is 2.0 s long just after a decode and 3.0 s just before the next. With the padding, the tail takes 0.21–0.53 s at the published rates. A phone at 0.15 × meets the 380 ms share of §9.1 for tails up to 2.0 s; the 3.0 s case needs 0.108 × or faster. T4 is a median and pauses shorten the tail, so 0.15 × is the starting limit for the Mid class; S5 sets the interval and the limit together. Re-decoding costs up to 0.53 s of work per second of speech. A decode still running at release adds to this, because it has to be stopped or waited for; whether sherpa-onnx can stop one is not established.

Step 2 needs word times. An engine without them cuts only at pauses and cannot promise T4 for a speaker who never pauses. Short segments also lose context, so S5 compares segmented with whole-take decoding on accuracy as well as speed. If accuracy falls beyond the confidence interval, longer segments win and T4 is reset.

Streaming engines need no segments; they are finalised at long pauses and at release.

**Live text** is always local, so a language that no engine on the phone covers has none (§5). A phone under strain sheds it (§9.2). The final engine's words replace it segment by segment, and settled text does not change again. "Finish dictation", like every spoken command that ends or cancels, is matched on live text, shown or not. So on the Bead it works from M1b, before Live text is shown there in M2. Where there is none, Done, a key or auto-finish ends the dictation.

**Long dictation.** Memory does not grow with length, because audio is fed from the journal. An engine slower than speech falls behind without limit, so one that takes more than 0.8 × the audio length † after 20 minutes on that phone is never a default there and carries a warning if chosen. Moonshine Medium was at that edge on the one phone measured (§4.3). Shared audio files (M3) and the system recogniser (M3, engines on this phone only) use this same path.

**A second dictation** (M2). A hold, or *Start the next one*, while the last take is still Working starts a new session (§2.2); at most one waits (brief §6.2). Its audio goes to its own journal file, and the engine finishes the first take before it starts on the second, so results come out in order.

### 4.5 Cold start

When a text box gains focus, the starter model loads, and the default model with it in apps where the user dictated recently. Elsewhere the default model loads at the press (JT-CAP-01). T12 decides whether this holds; S15 measures it and sets what counts as recent. Models unload 5 minutes † after last use. If the default model is still loading 2 s † after release (`engines.default_model_wait_s`), the starter's text is used where it covers the language, and the caption under Undo and the Receipt say so. The kept audio can be run again with the default model: in More, from M2. If memory does not allow both (S5), or the language is not covered, Working continues until the default model finishes.

### 4.6 Vocabulary biasing

The first of the three dictionary layers (JT-DICT-02). Terms sent: the user's pinned Words first, then those used most recently in this app and Mode, cut at the engine's limit, which the user can see.

| Engine | Mechanism | Limit | Standing |
|---|---|---|---|
| Parakeet, Nemotron | Hot words with beam search in sherpa-onnx | Set by S7 | Exists **[source]**; benefit and speed cost unmeasured. Off until S7 passes |
| Moonshine streaming | Key terms, or a context passage, in its own library | 200 terms taken from a passage; list limit not established | "Up to 40%" fewer errors **[vendor]** |
| Whisper | A text prompt | Short | Soft, and may add words that were not said (inference, research 09 §5.6) |
| SenseVoiceSmall | None | — | — |
| Phone's recogniser | `EXTRA_BIASING_STRINGS`, Android 13+ | Not established | Support varies by phone **[spike L6]** |
| Remote | Key terms or free-text hints | Often 100 terms; providers' pages conflict | **[vendor]** |

So the default model has no proven biasing. Every engine still gets replacements after recognition. A remote recogniser gets the same pinned and recently used Words as spelling hints (JT-PRIV-11), and the Receipt lists them.

### 4.7 Remote engines through the user's keys (M2)

| Family | Shape | First providers | Notes |
|---|---|---|---|
| **A. Send a clip** | One HTTPS upload, OpenAI-compatible | Groq, OpenAI `gpt-transcribe`, any address including the user's own server | Built first: one client covers many providers |
| **B. Stream** | One provider-specific socket per session | Soniox, ElevenLabs, OpenAI `gpt-live-transcribe`; then Deepgram | One adapter each |

Prices, limits and retention terms were seen only as search extracts (research 09 §3.1); each is read on the provider's page before the engine's own page states it (JT-ENG-06). Plain http is refused except for a server on the user's local network, with a warning. Once the app targets Android 17, such a server also needs Android's local-network permission, asked for when its address is saved (android-integration §9). Model names are settings, not constants: OpenAI shuts down three transcription models on 26 February 2027.

- **Setting up a key** ends with a test clip sent to the provider; a failure names who is responsible: the key, the provider or the network.
- **Connection.** Streaming sessions took a median 0.66–1.4 s to open in one study, so audio is buffered and sent as a burst; whether each provider accepts one is to test. Only the first remote step opens early, because one provider is reported to bill open time.
- **Family A.** Up to 30 s †: one request at release. Longer: cut at pauses into 20–30 s † pieces, sent while the user speaks. Groq bills at least 10 s a request.
- **Wait after end of audio.** Medians of 357–760 ms for the streaming providers above (Soniox not tested); 292 ms for a 10 s clip through Groq from one desktop.
- **Built-in clean-up** (ElevenLabs, Gemini) is off by default and enabled per language: it made some Arabic dialects much worse (research 09 §3.2).
- **Trim silence and speed-up** are off by default and apply to family A only. Trimming never applies in hold to talk. The speed-up factor is not established.

### 4.8 The phone's recogniser as a named engine (M2 if L6 passes)

Android's `SpeechRecognizer`, on-device variant only, offered only where a test on that phone shows it accepts Just Talk's own audio (`EXTRA_AUDIO_SOURCE`, Android 13+), so the journal still holds.

Limits, stated on its page: "not intended to be used for continuous recognition" **[vendor]**, so long takes go segment by segment; languages depend on installed packs; English errors rose from 9.72% clean to 27.09% noisy **[one bench]**; and its version can change without Just Talk knowing, so JT-ENG-05 cannot cover it. It is not offered in the offline edition or while "offline only" is on, because another app does the work, and it is never a silent fallback. The Receipt says "Handled by ‹name›" and what Just Talk itself kept. Google's ML Kit speech recognition is not planned: it is a pre-release, and Google's GenAI interfaces refuse calls from an app that is not in front **[vendor]**; whether that covers its basic mode is not established.

## 5. Chain and fallback (JT-ENG-02, JT-ENG-08)

```mermaid
flowchart TD
  P[Press] --> R["Resolve chain: Mode, then engine per language"]
  R --> K{"Remote step allowed at every level, and not offline only?"}
  K -- no --> O["On-phone result"]
  K -- yes --> A["First remote step and on-phone engine, side by side"]
  A --> W{Remote answers in time?}
  W -- yes --> U[Use it]
  W -- failure --> N{Another remote step?}
  N -- yes --> W
  N -- no --> O
  O -- text --> U2["Use it, say so, list it on the Receipt"]
  O -- "none, or below the bar and not allowed" --> B["Problem: audio safe, Try again"]
```

| Failure | Limit | Next |
|---|---|---|
| Key missing, key refused, no credit | At once | Next step; *Needs you* once, until fixed. A missing key (new phone, restored backup) has its own message, "Add your ‹provider› key", with **Add key** |
| No connection | 3 s (settable 2–15 s †) | Next step |
| Connection drops | At once, no reconnect | Next step gets the **whole take** from the journal |
| No answer | 15 s from release (settable 5–60 s †), shared by all remote steps | The on-device result |
| Rewrite is late ([`text-pipeline.md`](text-pipeline.md) §9.3) | 1.5 s on the phone, 3 s with a key (both settable) | The Tidy text goes in. A Rewrite that arrives late waits in History and is never swapped in by itself |

- A chain holds up to three engines. Where an engine on the phone covers the language, the last is always `speech.on_phone`, and the user cannot remove it.
- The phone's **final** engine decodes alongside a remote one, so the fallback is ready at release and disagreement can be measured (§8). In battery saver, or when the phone is hot, §9.2 sheds that work; the fallback then decodes from the journal.
- **For the Receipt** the chain runner hands over each step with its engine, version and destination, why a step was passed over, the terms sent as bias, and whether trimming, speed-up or the starter was used.
- After 2 s of Working on a remote engine the Bead offers "Use the on-device result now": the phone's own text at Tidy, whatever the Mode. Once a transcript is used, open speech requests are cancelled and a late transcript is ignored.
- **Languages no on-device engine covers well** (§6.2). The guaranteed fallback is the kept audio with *Try again*. A below-bar model runs only if the user allows it for that language, and its text is marked; until then there is no live text in that language either. The Mode chip and the languages table say "needs a connection" before the user speaks.

## 6. Languages (JT-LANG)

### 6.1 Choosing the language

1. **One active language:** no detection. Force it where the engine allows; elsewhere item 4 applies here too.
2. **Two or three inside one engine that detects for itself** (Parakeet): that engine decides per segment.
3. **Two or three needing different engines:** identify the language on the first 3 s † of speech, or at release if sooner, choosing only among the active ones, while audio is buffered. If the best two are within 0.2 † in probability, use the language last used in this app. The only identifier the research shows taking a candidate list is Whisper's, in sherpa-onnx **[source]**; it is one more download, and its size, speed and accuracy on 3 s of speech are for S5.
4. **Check the result.** Outside Translate, the result is in the language spoken. An identifier for text, not chosen yet, checks what the engine wrote. A result in a language outside the active set is run again in the likeliest active language, on an engine that can be told the language. Where none can, it goes in marked doubtful, and More offers another language. This matters most for Parakeet, which picks the language itself and can drift into English on accented speech (research 06 §C.2). The check cannot see a mix-up between two active languages. §10 measures both: how often a result leaves the active set, and how often each pair is mixed up.
5. The Mode chip shows the language used. *Try another Mode* re-runs the take in another one (JT-MODE-03).

Detection is never open-ended: in one project it turned accented English into Ukrainian (research 09 §5.5).

### 6.2 What runs where

A first draft of JT-LANG-02, speech only. Commands, Tidy and Formatter need a language pack ([`text-pipeline.md`](text-pipeline.md) §3.1): English from M1a; German, Spanish, French, Brazilian Portuguese and Hindi from M2. Any other language whose engine has passed the benchmark (§10) works in Exact, from M1a where it has, and in Rewrite with the user's key. The published table also says which languages can be detected automatically and how often each pair is mixed up (§10). **No row has met the quality bar yet.**

| Language | On this phone: Low | On this phone: Mid, High | Gap to state |
|---|---|---|---|
| English | Moonshine Small or Tiny | Parakeet or Moonshine Medium | — |
| Spanish, German | Moonshine Small or Tiny | Parakeet | German: no phone measurement |
| Others in Parakeet's 25 | Whisper base, weak | Parakeet | Little evidence per language; Polish 7.4–7.7% word errors on 150 clips. The 25 names are copied from the model card at licence sign-off |
| Japanese | Moonshine Small or Tiny | Same, or SenseVoice | Small: 17.2% character errors |
| Mandarin | Moonshine Tiny | Same, or SenseVoice | Not measured on a phone |
| Cantonese, Korean | Whisper base, weak | SenseVoice; Nemotron for Korean | Neither licence cleared. Cantonese: below |
| Arabic | Moonshine Tiny | Same, or Nemotron | Dialects not measured |
| Vietnamese, Tagalog | Moonshine Tiny | Same | Not measured on a phone |
| Hindi, Turkish | Whisper base, weak | Nemotron, experimental | Hindi: below. Turkish needs a remote engine today |
| Tamil, Telugu, Bengali, Marathi, Urdu, other South Asian | Whisper base where it covers them, weak | Whisper base or small, weak | Needs a remote engine today. With Hindi, the largest group of language complaints (research 12 §12) |
| Hebrew, Indonesian, others | Whisper base, weak | Whisper base or small, weak | Needs a remote engine today |

**Hindi, mixed Hindi and English, and Cantonese** need the user's key or the phone's recogniser until an engine on the phone meets the bar (brief §9).

"Weak" means expected to miss the bar: Moonshine's authors report Whisper base under 20% word errors in only 5 of 82 languages (research 09 §2.2). It is labelled so, and runs only if the user allows it (§5).

**Script and variant** (JT-LANG-03) are applied after recognition where conversion is deterministic. Hindi in Latin letters is not; it needs an engine that writes it, or a language model.

### 6.3 Two languages in one sentence (JT-LANG-04)

No on-device engine is proven to do this. Parakeet covers pairs inside its 25 but was never tested on mixed sentences; S5's two-language clips decide. Among remote engines, with one language selected Gemini, Deepgram and self-hosted Whisper lost 86–99% of the other language's words, and still 33–46% with both selected; `gpt-live-transcribe` lost 20% or less (research 09 §3.2). Until our own clips say otherwise, a tested pair reads "needs OpenAI live transcription" and an untested one "not tested yet". Hindi–English, also untested, is labelled as §6.2 says. Every active language is sent to engines that accept hints.

## 7. Model manager (JT-ENG-03, -05, -09)

**Manifest.** Part of the app, not fetched, so the model list changes only with an update that has a changelog entry. One entry per model, one `files` item per file (Parakeet has four: encoder, decoder, joiner, tokens):

```json
{
  "id": "parakeet-tdt-0.6b-v3-int8", "version": "‹our number›",
  "assetPack": "‹pack name›", "runtime": "sherpa-onnx", "roles": ["live", "final"], "languages": ["‹from the card›"],
  "files": [{ "name": "encoder", "bytes": 0, "sha256": "‹hash›", "url": "‹our mirror›" }],
  "memoryMb": 0, "minReportedMemoryMb": 4832,
  "flags": { "punctuates": true, "biasing": "none", "wordTimes": false, "confidence": false,
             "maxSegmentSeconds": 30, "leadingSilenceMs": 500 },
  "licence": { "id": "CC-BY-4.0", "registerRow": "‹row›", "notice": "‹credit, licence link, who converted and quantised the file›" },
  "evidence": "‹harness run id›"
}
```

A flag stays false until S5 proves it. The build fails if an entry has a placeholder, no licence-register row or no harness run.

| Topic | Rule |
|---|---|
| Source | Main edition: Google Play's asset delivery first, our own public mirror second. Files from either are pinned by SHA-256, and never fetched from upstream, where files have been replaced without notice (research 15 §3.4). Play's size limits are for S1; who hosts the mirror is not decided. The offline edition uses store asset packs and file import (D9) |
| Before download | Shows size in MB and memory need; needs free space for the download plus the storage floor (§3). Wi-Fi by default; mobile data is an explicit choice each time |
| During | Resumable. Files move into place only when every hash matches; a mismatch is deleted and reported |
| Storage | One folder per model and hash, outside backups. Re-hashed after a failed load and from Health, not at every load |
| Self-test | Quiet, noisy, whispered and silent clips. Passes if it loads, stays inside its memory budget, gets 90% † of the expected words on the quiet clip and 60% † on the noisy and whispered ones, and writes nothing on silence. Runs after download, after a system update and on request; a failing model is not used. For on-device Rewrite it also says if this phone usually misses the time limit (§5), and suggests the user's key or Tidy |
| Speed test | User-run: a fixed 10-second clip, three times. Shows "10 seconds of speech takes ‹n› s on this phone" and peak memory |
| Unload | After idle (now · 1 · 5 · 30 min · never), on low memory, and when the phone is very hot |
| Update and rollback | The old version stays until the new one passes its self-test and seven days † have passed; later rollbacks (M2) download it again. The mirror keeps every version that shipped |
| Bring a model file | Advanced. Accepts only the file layouts sherpa-onnx reads for the families in §4.3. Labelled unverified on its page and every Receipt; must pass the self-test; never chosen automatically |

## 8. Doubtful words and "hear this word" (JT-FIX)

| Signal | Available | Trust |
|---|---|---|
| Two engines disagree, ignoring case, punctuation and number style | High: live against final. Any class with a remote engine first: phone against remote | Weak alone: the starter gets about one word in nine wrong **[one bench]**, so most disagreements are its own errors |
| Engine confidence | Where flagged. Not established for Parakeet in sherpa-onnx | Stronger, if it exists |
| The word changed between successive decodes (§4.4) | Mid and High | Unmeasured; S14 decides whether it may be used |
| Sounds like a dictionary term but is not one; or is a name, number or negation | Always | Raises the score: errors here cost most |

Comparing two engines needs a phone or a chain that can run two; Engines says which signals apply.

The signals combine into one score per word. The threshold is fitted on the clip set (S14) to two limits: at least half † of marked words are really wrong, and no more than 5 marks † per 100 words. A phone class that cannot reach both marks nothing.

**Slicing.** A displayed word maps through its source ids to sample times: the engine's own, otherwise forced alignment in the runtime, otherwise the whole segment. The slice runs from 150 ms † before to 150 ms † after, at least 600 ms † long, with 10 ms fades, decrypted from only the records it needs. It never crosses a pause marker and never plays while the microphone is open. A word written by a language model has no source id: the card plays the nearest source phrase and says so.

**Say just that word again** is a short capture through this same pipeline, biased with the near dictionary matches where the engine takes them.

## 9. Budgets

### 9.1 Latency, touch to text

Mid-range phone, on-device, model loaded, as T4 is measured. Every target is **set by spike**: S3 for the first three rows, S2 for the write into the app, S5 for the rest. The split after release follows overview §5.2.

| Step | Target | Known today |
|---|---|---|
| Touch → press classified | About 100 ms | Brief |
| Press → first audio frame | p95 under 150 ms (T6) | No measurement found |
| Microphone opens → hue and size step; first frame → open cue, timer and "Listening" | Next display frame | — |
| Speech begins → first live word | p50 under 1 s † with a streaming engine, under 1.5 s † when Parakeet re-decodes | 1.0–1.5 s with Parakeet **[one bench]** |
| Release → tail flushed to journal and engine | 30 ms † | — |
| Decode the tail | 380 ms † | 0–350 ms in one live run on a Snapdragon 870 **[one bench]**; 210–530 ms by arithmetic without pauses (§4.4). The only figure from a mid-range Samsung: 0.69 s for a whole 4.7 s clip on a Galaxy A36 (research 09 §2.2) |
| Text stages, journal write, join, commit | 130 ms † | Overview §5.2 |
| Spare | 60 ms | — |
| **Release → text (T4)** | **p50 under 600 ms** | p95 set by S5 |

For a remote engine, replace the decode row with the provider's wait (§4.7).

### 9.2 Memory, battery, heat

| Resource | Budget | Basis |
|---|---|---|
| No field focused, idle time passed | No engine process, foreground service or recorder | JT-CAP-01, T12 |
| Engine process peak | Low 750 MB † · Mid 1,300 MB † · High 1,800 MB † | §4.3 peaks, without Android 17's limit (below). Parakeet and Tiny together need about 1,200–1,600 MB, so Mid may not hold both |
| Battery per ten minutes of dictation; battery cost of loading at focus | Not established; S5 sets and publishes the first, S15 the second | — |
| Heat, ten minutes of continuous speech | Up to 3 °C rise † | Published six-minute runs rose 1.5–3.5 °C **[one bench]** |

Different runtime settings and weight files cut Parakeet's memory after loading by about 90% on a Mac (sherpa-onnx issue 4557), but peak use stayed near 995 MB and no Android result was found. S5 tries it.

**Android 17's memory limiter** can kill the engine process; §3 recovers from it. Two accounts differ on how it counts: the source of an Android 17-based tree sets a limit for each process **[source]**, and Google's guide speaks of one limit for all processes of the app together **[vendor]**. Both give the tighter limit, the one for an app that is not visible, to a dictation over another app. The design aims at the stricter reading: app and engine together under that limit. S5 checks the budgets above against the limits it reads on the phones.

**When the phone is hot, short of memory or in battery saver**, work is shed in this order: re-decoding for live text; the side-by-side final engine (§5); live text itself; then decoding waits until release. Recording and journaling are never shed. S5 picks the temperature levels for "hot" (shed work) and "very hot" (unload when idle); how Android reports them was not researched.

## 10. Quality bar and harness (JT-QA)

**Clip set.** Recorded for Just Talk with written speaker consent, versioned and frozen. S5's proposed minimum is 50 † clips per group per language from at least 10 † speakers: in one published study 16 whispered clips from one speaker gave an interval of 19–60%, which decides nothing. One fifth † is held out and never used for tuning. English comes first, with Indian-accented English for M1b; Hindi and Hindi mixed with English are measured on the bench and reported from M1b, and become a gate once an engine on the phone is offered for them. German, Spanish, French and Brazilian Portuguese join for M2 (D23).

| Group | What it is for |
|---|---|
| Quiet · noisy (steady noise and background voices scored apart) · whispered | T8; the detector rule in §2.3 |
| Accents of each launch market · atypical speech, where volunteers agree | T8 |
| Names · numbers · two languages | T8; S7; §6.3 |
| Ten-second takes, half with no pause over 300 ms † | T4 in its worst case |
| Speech starting at the cue; speech ending at release | Clipped first and last words |
| Silence, room noise, the open cue alone, screen-reader speech | Must produce no text |
| Music, with and without singing | Reported, not a gate: a detector that keeps whispers may also pass singing |
| Twenty-minute readings with a 60 s pause in them; far-field recordings over 20 s | T3 and T5; the export defect in §4.3 |

Clean-up clips (T10) belong to the text pipeline.

| Metric | Definition |
|---|---|
| Word errors | Against the verbatim reference, ignoring case and punctuation, numbers normalised. Character errors for languages written without spaces. Scored apart: short takes answered by the starter while the default model loads (§4.5), with the share of dictations that took this path |
| Edits per 100 words | Word edits from default clean-up output to the text "as the speaker would want it written" |
| Names, numbers | Share written exactly right |
| Mix-up rate | For each pair, with both languages active: share of one-language takes written in the other language. Published in the languages table. Reported beside it: the share of results in a language outside the active set, with one active language as well |
| Invented words | Count on the no-text group, where the bar is zero, and on the music clips, where it is only reported |
| Release-to-text | p50 and p95 with the model loaded (T4). Reported apart: the first dictation in an app the user rarely uses |
| Peak memory, battery, heat | Engine process peak; per ten minutes |

Differences use 95% intervals that resample **speakers**, not clips. "Loses" means worse by more than that interval.

**Two ways to feed it.** *File-fed* on the phone for our own regressions. *Played through a loudspeaker* into the same phone for every comparison with a rival, Just Talk included, because rivals cannot be given files. Rivals: Wispr Flow, Gboard voice typing and the leading open-source voice keyboard (the most-starred maintained one, chosen at each milestone and kept until the next), with version, settings and network recorded.

| When | Run |
|---|---|
| Every change to capture, segmenting or engines | 100 † file-fed clips, one phone |
| Nightly | Full set, file-fed, three reference phones |
| New model file, export or runtime version | Full set, against the version it replaces |
| Every feature release | Everything, plus rivals by loudspeaker; scorecard published per group. An urgent fix may ship on the automated tests alone (brief §2.1) |

**The bar.** For a language and phone class, an engine may be the default if it does not lose to any rival on word errors or edits per 100 words, writes nothing on the no-text group, meets T4 and stays inside its memory budget. Otherwise JT-QA-02 applies. In M1a and M1b, losing a group is published and first run says so for that language; from M2 it also stops that engine from being the default (T8). A release is blocked if a default engine is worse than in the previous release, beyond the interval, on any group except music.

## 11. Checks and spike questions

Setting ids, ranges and defaults (`capture.*`, `engines.*`) are in the registry in [`modes-and-customization.md`](../product/modes-and-customization.md).

**Checks added by this design**

| ID | Check |
|---|---|
| JT-CAP-02/S1 | With the engine process stopped at the press, the default model's transcript equals the one it makes when warm |
| JT-CAP-02/S2 | The open cue, the timer and "Listening" never precede the first audio frame in 1,000 † logged starts |
| JT-CAP-03/S1 | Killing the app process at 100 † random moments loses under 1 s each time, and every session is in History |
| JT-CAP-03/S2 | Changing any byte of a record after the head makes that record, and only that one, unreadable |
| JT-CAP-03/S3 | Until the user taps, recovery opens no network connection, even for a Mode with a remote recogniser or language model |
| JT-CAP-05/S1 | In hold to talk, samples received by the engine equal samples recorded, by count and hash, before padding |
| JT-CAP-05/S2 | On the whispered clips, recognised text is dropped only if it is on the phantom list |
| JT-CAP-05/S3 | Hands-free, no session of whispered or atypical clips is cancelled while the speaker is talking |
| JT-ENG-02/S1 | With the network cut before the press, mid-speech and at release, the on-device text is used and a late remote answer changes nothing |
| JT-ENG-03/S1 | A file with one wrong byte is never loaded; a download interrupted ten † times completes to the right hash |
| JT-ENG-04/S1 | One forced engine loss completes normally; two in one session end in *Problem* with the audio playable |
| JT-ENG-08/S1 | A 20-minute take without network, from a chain that starts remote, completes on the phone |
| JT-LANG-01/S1 | On clips in the active languages, one or several, a result in any other language is run again on an engine that can be told the language or, where none can, marked doubtful; the share of such results is reported. Every pair offered has a published mix-up rate |
| JT-FIX-01/S1 | Marking meets both limits in §8 on the held-out clips, or is off for that class |
| JT-FIX-02/S1 | On 200 † hand-timed words, the slice contains the whole word at least 95% † of the time |

**Questions this file adds to the spikes**

| Spike | Question |
|---|---|
| S1 | Whether Google Play's asset delivery takes files of the sizes in §4.3 |
| S5 | Size, memory and accuracy of a post-defect Parakeet export · segmented against whole-take accuracy · word times and confidence per model · Moonshine streaming inside sherpa-onnx · whether the detector rule keeps whispers with Silero v6.3 · how often music, sung or not, gives text, and whether anything stops that without losing whispers · stopping a decode at release · decode interval and Mid limit (§4.4) · Tiny and Parakeet running at once on High phones · language identification on 3 s of speech · which text identifier checks the result, and how often Parakeet leaves the active set · Android 17's memory limit on each phone, which process was killed and when, and whether model weights mapped from a file count · cost of a journal flush every 0.5 s |
| S7 | Biasing gain and cost per model |
| S8 | Whether waiting on the accessibility audio usage (§2.5) works with Samsung's TalkBack and two speech engines |
| S13 | Licences of the exact Parakeet and Whisper files, SenseVoiceSmall and Nemotron 3.5, and who converted each file |
| S14 | The threshold in §8 for each phone class and chain |
| S15 | The cost of loading at focus as §4.5 says, and what counts as recent |
| L6 | Whether the phone's recogniser accepts our audio, from the engine process, on each maker |

## Open questions for the brief

None at revision 4.
