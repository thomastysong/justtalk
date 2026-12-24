# Licence register

**Status:** draft for review; follows brief revision 4. Date: 2026-12-24.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4, mainly §14. If this file and the brief disagree, the brief wins.
**Read this if you are** adding a library, model, font or data file to Just Talk; building the model manager, the release build or the "Licences and credits" screen; or signing off spike S13(c) in [`../product/roadmap.md`](../product/roadmap.md).

**Where it stands today.** No row is signed and no file is pinned, so nothing can ship yet. For the first closed test (M1a), the research read a permissive licence file for three things: sherpa-onnx's own code, the Moonshine streaming models and Silero VAD. Everything else M1a needs is still to verify: the libraries inside sherpa-onnx, the four fonts, the database encryption, every Android and Google library, the clips, number tables, our own language pack and artwork, and Parakeet. Until Parakeet is signed, the default engine is provisional (brief §14). [§8](#8-before-m1a) is the work list.

This is engineering triage from public files, not legal advice.

## 1. The rule

1. **Not verified at source means not shippable.** "At source" means a named person read it at the exact version we ship. For code, fonts and data, *it* is the publisher's own licence file. For a model, it is the publisher's own model card at a fixed revision, archived, plus the licence file if there is one. If a model has no card, the publisher's documentation beside the file stands in, archived the same way. A converter's restatement is never proof.
2. **Anything that reaches someone outside the team needs a row:** in the app package, downloaded by the app, or uploaded to any Google Play track, asset packs included. That covers the S1 skeleton. Models still *to verify* may be tested on the team's own phones and go no further.
3. **Excluded:** source-available and non-commercial components, and any licence that limits who may use the thing, for what, or how much they may earn.
4. **Components under GPL, AGPL or LGPL stay out** until decision D1 settles the client's own licence (brief §14). D1's answer then changes the allowed list in check LR-C4. MPL-2.0 is allowed for unmodified files compiled into a library, with its notice and a link to that exact source.
5. **Google's client libraries are the one exception to open licences:** a short list of named libraries, in the main edition and the offline edition only ([§3.6](#36-android-libraries)).
6. **A code licence covers model weights only if it says so, or if the weights sit in that repository.** Otherwise the weights need their own proof.
7. **Converted, quantised or fine-tuned files carry every licence in the chain:** original model, fine-tune, converter.
8. **Reading MIT or Apache projects to learn is fine. Copying a file from one needs a row first** (D10), and that file's own header checked, because single files can carry other terms (research 06 §C.7). Prompts are never copied (brief §14).

| Status | Meaning |
|---|---|
| **Cleared** | The research read the licence file, the terms are allowed, and it covers this component. Before it ships it must be read again at the pinned version, its proof archived (rule 1) and the row signed (§5). |
| **To verify** | Not shippable. The licence is unread, seen second-hand, disputed or unknown. |
| **Excluded** | Not used. §4 gives the reason and what would reopen it. |

| Standing | What the research did |
|---|---|
| **File read** | Opened the project's licence file. Links pointed at the newest version, not a fixed one (research 06, source credibility). |
| **Repository statement** | Read it in a README, model document or font metadata on GitHub, not in a licence file. |
| **Search extract** | Saw it only as a search-engine summary. Every Hugging Face model card is in this group or the next. |
| **Not verified** | Found nothing usable, or recorded that it did not check. |

## 2. Duties by licence

The register tables name a licence; this table says what that costs us. It is the author's reading; S13 confirms each line against the licence text.

| Licence | Ship with the app | Show | Record changes | Share-alike |
|---|---|---|---|---|
| **MIT, BSD-2, BSD-3** | Copyright line and full licence text | Licences and credits | Not required; we record them anyway | No |
| **Apache-2.0** | Full licence text, copyright lines, and the contents of the project's NOTICE file if it has one | Licences and credits | Mark files we modified | No |
| **BSL-1.0** | Copyright line and full licence text; for compiled code alone the licence does not require it, and we do it anyway | Licences and credits | Not required; we record them anyway | No |
| **MPL-2.0** (unmodified files compiled into a library) | Notice and full licence text | Licences and credits, with a link to the exact source of the version we ship | We make none: a changed file is not allowed (rule 4) | The MPL files stay under the MPL; the rest of the app does not |
| **CC BY 4.0** (models) | Credit in the form the licensor asks for, licence name, link to the licence and to the original, and any copyright or disclaimer notice the licensor supplies | Licences and credits **and** the model's own page | State what was changed and by whom, for example "converted to ONNX and quantised to int8 by ‹who›". "Unchanged" if nothing was | No |
| **OFL** (fonts) | Licence text and copyright line for each family | Licences and credits | If the family reserves its name, a modified or subset file may not use that name | Font files stay under the OFL; to confirm that the app is unaffected |
| **OpenMDW-1.1** | Not established: terms not read | — | — | — |
| **Google client terms** (named exceptions) | Not established: terms not read | Licences and credits, marked "Google's terms, not an open licence" | — | — |

**We distribute models by more than one route.** The starter is in the app package (JT-ONB-01). The main edition gets the others from Google Play's asset delivery, with a hash-pinned public mirror as second source (JT-ENG-03). The offline edition (M3) gets them from store asset packs or by file import (D9). Every asset pack and every mirror folder holds the licence text, the credit and the change note beside the weights. The mirror is open to anyone, so its duties do not depend on the app being installed.

## 3. The register

"First used" is the earliest milestone that needs the row. File names and hashes are blank because no file has been chosen. S5 picks the models; pinning fills the rest (§5).

### 3.1 Speech runtime

| Row | Component and artefact | Used for | Licence as reported | Standing | Status | First used |
|---|---|---|---|---|---|---|
| LR-10 | **sherpa-onnx**, built from source, speech only. Newest seen: v2.0.4; tag not chosen | Recognition, speech detection, noise suppression, punctuation | Apache-2.0 | File read (research 06 log 9, 41) | **Cleared**, its own code only | M1a |
| LR-11 | **ONNX Runtime** and every other library linked into LR-10, one sub-row each. Version 1.28.2 was seen bundled, on macOS (research 09 §2.2 notes) | Inside LR-10 | Not established | Not verified | **To verify** | M1a |
| LR-11.1 | **Eigen**, linear algebra. sherpa-onnx fetches version 5.0.1 and also uses it through kaldi-decoder; ONNX Runtime pins its own copy | Inside LR-10 and LR-11 | MPL-2.0 | Repository statement: ONNX Runtime's third-party notices | **To verify** | M1a |
| LR-11.2 | **mp11**, from Boost | Inside LR-11 | BSL-1.0 | Repository statement: the same notices; ONNX Runtime's dependency list pins it | **To verify** | M1a |
| LR-12 | **Moonshine Voice** library | Second runtime, only if sherpa-onnx cannot run Moonshine as a stream (S5) or its key terms prove worth it (S7) | MIT | File read (research 06 log 40) | **Cleared** | M1a, only if needed |
| LR-13 | **transcribe.cpp** | Fallback if sherpa-onnx fails S5 | MIT | File read (research 06 log 10) | **Cleared** | M1a, only if needed |
| LR-14 | **LiteRT-LM**. Newest seen: v0.21.0 | On-device Rewrite beta: one of LR-14 and LR-15, not chosen | Apache-2.0 | File read (research 06 log 41) | **Cleared** | M2 |
| LR-15 | **llama.cpp**. Version not captured | Same | MIT | File read (research 06 log 41) | **Cleared** | M2 |

LR-12 to LR-15 are cleared for their own code only. Whichever is adopted needs sub-rows for the libraries inside it, like LR-11.

**Why speech only.** The brief asks for it (§13). *Author's note, not from the research:* the text-to-speech part of sherpa-onnx is understood to bring in a GPL phoneme library, which rule 4 keeps out. Check LR-C5 proves the shipped file has no text-to-speech code.

### 3.2 Speech models

Roles are owned by [`speech-pipeline.md`](speech-pipeline.md) §4.3. Sizes are from research 09 §2.2; figures it gives in MiB or GB are converted to MB.

| Row | Component and artefact | Used for | Licence as reported | Standing | Status | First used |
|---|---|---|---|---|---|---|
| LR-20 | **Moonshine v2 Tiny streaming**, one file set per language (inferred, `speech-pipeline.md` §4.3): English, Spanish, German, Arabic, Japanese, Mandarin, Tagalog, Vietnamese. 78 MB. No file from before 30 July 2026 | Starter; live engine on High phones | MIT | File read; it covers the models (research 06 log 40; 09 §2.2 notes) | **Cleared**, these languages only | M1a: English, and any other of these languages that has passed S5 |
| LR-21 | **Moonshine v2 Small streaming**: English 224 MB, Spanish 122 MB, German, Japanese | Default on Low phones, from M2 | MIT | Same | **Cleared** | M2; M1a if S5 picks it as the main engine |
| LR-22 | **Moonshine v2 Medium streaming**: English, 416 MB | English alternative | MIT | Same | **Cleared** | M1a, if S5 picks it |
| LR-23 | **Parakeet TDT 0.6b v3**, int8 ONNX: encoder, decoder, joiner and tokens, about 670 MB on disk. Only an export made after the 14 December 2026 fix | Default on Mid and High phones | CC BY 4.0. One NVIDIA page, for the hosted version, names the "NVIDIA open model licence agreement" instead | Search extract of the card and NVIDIA's catalogue; restated in three repositories (research 06 §C.2 notes, log 11; 09 log 42) | **To verify** | M1a, if S5 picks it |
| LR-24 | **Whisper base and small**, int8 ONNX, 153–161 and 358–375 MB | Last resort for languages nothing else covers | MIT | Repository statement. The licence file read was whisper.cpp's, not OpenAI's for the weights | **To verify** | M2 |
| LR-25 | **SenseVoiceSmall**, int8, 237 MB | Candidate for Cantonese, Korean, Japanese, Mandarin | None captured | Not verified (research 09 §8 item 5) | **To verify** | M2 |
| LR-26 | **Nemotron 3.5 ASR Streaming 0.6b**, 475 or 627 MB (sources differ) | Experimental: Hindi, Turkish, Korean, Arabic | OpenMDW-1.1 | Repository statement; terms not read (research 06 §C.2) | **To verify** | M2 |
| LR-27 | **Qwen3-ASR 0.6B**, about 1,000 MB | Optional, not planned | Apache-2.0 | Repository statement: §2.2 cites the licence file, but log 41 re-read only the README. Whether it covers the weights is not established (research 09) | **To verify** | None planned |

**If Parakeet does not clear:** M1a can still ship English on Moonshine alone. From M2 the loss is large. Parakeet is the planned engine for 25 European languages, its fallback, Whisper, is not cleared either, and Moonshine covers neither French nor Portuguese. If no engine on the phone is cleared for those two, France and Brazil join at M2 only with first run saying that the language needs the user's own key or the phone's recogniser (D23).

**Who converted the files matters.** The research did not establish who makes the sherpa-onnx packages of Moonshine and Parakeet, or whether they carry the original notices. If they do not, we convert from the publisher's files ourselves and say so in the change note.

**Also named in the research, not planned.** All are *to verify*. None may enter the model manifest without a row of its own.

| Reported as | Models |
|---|---|
| CC BY 4.0 | Parakeet Ultra (Moondream's further-trained Parakeet v3, so two credits); Fluid Speech Pro; Kyutai STT (no Android runtime) |
| Apache-2.0 | Zipformer and X-ASR ("typical, check each"); Vosk models (most of them; the few under AGPL or LGPL stay out by rule 4); Voxtral Mini 4B Realtime (needs a server) |
| MIT | Whisper large-v3-turbo; Distil-Whisper (not re-checked) |
| Reports conflict | Kroko (CC BY-SA, non-commercial or Apache-2.0); Cohere Transcribe 2 Nano (Apache-2.0, but one paper table marks some rows CC BY-NC) |
| Nothing captured | Parakeet TDT v2, Parakeet Unified EN, Parakeet TDT-CTC 110M, Parakeet-EOU 120M, Nemotron Labs Unified, Nemotron Speech Streaming EN, Canary 180M Flash, Dolphin, GigaAM, the Parakeet-class "Clean Mode" bundle in research 15 §3.8 |

### 3.3 Speech detection and other small models

| Row | Component and artefact | Used for | Licence as reported | Standing | Status | First used |
|---|---|---|---|---|---|---|
| LR-30 | **Silero VAD**, ONNX, about 2 MB. Newest seen: v6.3 | Trimming, segments, ending hands-free sessions | MIT | File read; the model sits in that repository (research 06 log 17, 41; 09 §5.1). It has no model card, so the documentation there is the proof (rule 1) | **Cleared** | M1a |
| LR-31 | **Smart Turn v3.2**, int8, 8 MB | May lengthen the wait after an unfinished sentence | BSD-2-Clause | File read; cover for the weights not established (research 06 log 18) | **To verify** | Later |
| LR-32 | **GTCRN** or **DPDFNet**, as packaged for sherpa-onnx | *Noisy place* | GTCRN: MIT. DPDFNet: none captured | GTCRN: file read (research 06 log 41), packaged weights unchecked. DPDFNet: not verified | **To verify** | M3 |
| LR-33 | **VoxLock** | *Only my voice* (D14) | Apache-2.0 | Repository statement (research 09 §5.4) | **To verify** | Later |
| LR-34 | **English punctuation and capitals model** for sherpa-onnx, int8, 7.1 MB (research 15 §3.8) | Only if the chosen engine writes no punctuation | None captured | Not verified (research 06 §C.3) | **To verify** | M1a, only if needed |
| LR-35 | **Tidy tagging model** and its **training data**, two rows | Optional addition to Tidy (S6) | No ready, licensed model was found. "Meg v1" was seen; its licence was not verified | Not verified (research 15 §9 item 5) | **To verify** | None planned |
| LR-36 | **On-device translation model** | Translate Mode without a key (JT-LANG-05), if its spike passes | None chosen; the research names no candidate | Not verified | **To verify** | M3 |

The research also lists DeepFilterNet (MIT or Apache-2.0), RNNoise and WebRTC VAD (both unchecked; research 06 §C.3), FireRedVAD (none captured; research 09 §5.1) and a Chinese–English punctuation model (not verified; research 06 §C.3). None is planned.

### 3.4 On-device language models (Rewrite beta, M2)

No model has been chosen and none is cleared.

| Row | Component and artefact | Licence as reported | Standing | Status |
|---|---|---|---|---|
| LR-40 | **S1-mini**, a fine-tune of Qwen3-0.6B, 325.6–484 MB. The smallest file is a third party's repackaging | Apache-2.0 with a naming term | Mixed; the term itself is not quoted (research 15 §3.4) | **To verify**: the naming term, the base model, the repackager |
| LR-41 | **SpeakoFlow Mini 0.8B**, a fine-tune of Qwen3.5-0.8B, 542 MB | None captured | Not verified | **To verify** |
| LR-42 | **localflow-clean**, a fine-tune of Qwen3.5 0.8B, 351 MB | None captured | Not verified | **To verify** |
| LR-43 | **Qwen3 0.6B** (343 MB) and **1.7B** (977 MB), LiteRT-LM files | "Typically Apache-2.0" | Not verified (research 06 §C.4) | **To verify** |
| LR-44 | **Gemma 4 E2B**, LiteRT-LM file, 2,590 MB. The published files were replaced on 14 December 2026, so pin a revision | Reports disagree. Research 09 §2.2: Gemma terms. Apache-2.0 is also reported, with no source found in the research; to be confirmed on the card | Not verified | **To verify**. Excluded if the card shows Google's own terms |

Smaller general models such as SmolLM2 have no row: research 15 §4 advises against using any language model under 500M parameters for clean-up.

### 3.5 Fonts (bundled, never fetched)

All four were checked the same way: the licence line `OFL` in each family's metadata file in the Google Fonts repository (research 10 log 67). That is a repository statement. The licence texts, copyright lines and reserved names were not read.

| Row | Family and artefact | Used for | Licence | Status | First used |
|---|---|---|---|---|---|
| LR-50 | **Bricolage Grotesque**, variable (`opsz`, `wdth`, `wght`) | Display | SIL Open Font License | **To verify** | M1a |
| LR-51 | **Instrument Sans**, variable (`wdth`, `wght`) | Interface | Same | **To verify** | M1a |
| LR-52 | **Atkinson Hyperlegible Next** | The user's words | Same | **To verify** | M1a |
| LR-53 | **Geist Mono** | Timers, Receipts | Same | **To verify** | M1a |

Ship the files unmodified until the reserved names are known. Subsetting, or cutting out an axis, is a modification.

### 3.6 Android libraries

The research states no licence for any of these, so every row is **to verify**. The current preview app declares no library dependencies (`app/build.gradle`).

| Row | Component and artefact | Used for | Note | First used |
|---|---|---|---|---|
| LR-60 | **Database encryption under Room** | History, settings, Words, Receipts | **No candidate named in the research** ([`overview.md`](overview.md) §12). *Author's suggestion, not from the research:* start with SQLCipher for Android. Check its licence, any separate commercial edition, and the cryptography library it links to | M1a |
| LR-61 | **Kotlin** standard library, coroutines, serialization | Everywhere | Versions not chosen | M1a |
| LR-62 | **Jetpack**: Compose, Material 3 (1.5.0 stable, research 10 log 2), `graphics-shapes`, Room, DataStore | Screens, Bead, storage | One sub-row per artefact, including indirect ones | M1a |
| LR-63 | **Google Play Billing** client | Pro | Named exception (below). Its terms are not in the research | S1 (billing pre-flight), then M1a |
| LR-64 | **HTTP client** in `:core:net` | Model downloads from the mirror; remote engines | None chosen. Provider kits are not used: remote engines are plain HTTPS calls | M1a |
| LR-65 | **Linear-time pattern matcher** | *Pattern* entries in Words | None chosen ([`text-pipeline.md`](text-pipeline.md) §16.4) | M2 |
| LR-66 | **Passphrase key derivation** for encrypted exports | Full export (JT-SYNC-02); a team pack publisher's signing key (JT-TEAM) | None chosen ([`data-privacy-security.md`](data-privacy-security.md) §14) | M2; signing key M3 |
| LR-67 | **Glance** (1.2.0 stable), QR code library, Tasker plug-in library, readers for Word and PDF files | Widget; sharing; automation; Teach from text (JT-DICT-05) | One sub-row each. Only Glance is named in the research. Until a reader's sub-row is signed, Teach from text leaves Word and PDF files out; plain text and Markdown need no library | Widget and automation M3; QR M2; a reader once one is cleared |
| LR-68 | **Google Play asset delivery** client | Model delivery (JT-ENG-03, D9) | Named exception (below). Whether delivery needs a client library, and its terms, are not established | M1a, only if needed |
| LR-69 | **Ed25519 signature** library | Signed team packs (JT-TEAM) | None chosen. Whether Android's own cryptography is enough is not established ([`data-privacy-security.md`](data-privacy-security.md) §14) | M3, only if needed |

**The Google exception list** is LR-63 and LR-68, and nothing else. A library is on it only if all of these hold:

- The brief requires the Google service it reaches (D11 for billing, JT-ENG-03 and D9 for delivery) and there is no openly licensed way to use that service.
- It is in the main edition and the offline edition only. If D1 opens the source, that source must also build without it.
- Its terms were read, archived and signed like any other row, and do not limit what a user may do with Just Talk.
- It is listed on the licences screen as "Google's terms, not an open licence".

Adding a name is a reviewed change to this document. Advertising, analytics and ML Kit libraries never qualify.

Android's own interfaces need no row, because we do not distribute them. The same goes for the phone's recogniser. Build and test tools need a row only if some of their code ends up in the package.

### 3.7 Data, sound and artwork

| Row | Component | Used for | What the row must hold | Status | First used |
|---|---|---|---|---|---|
| LR-70 | **Self-test and speed-test clips**, shipped in the app | JT-ENG-03 | Speaker's written consent to public distribution | **To verify**: not recorded yet | M1a |
| LR-71 | **S5 clip set**, not shipped | JT-QA-01 | Speaker consent; the licence of any public recordings mixed in, and of the music clips, with and without singing | **To verify** | Spikes |
| LR-72 | **Text tables**: number, unit and locale tables, common words, emoji names, script conversion, language identification, word segmentation | Formatter, Words, languages | Source and licence of each table; none chosen | **To verify** | M1a (English numbers and units); rest M2 |
| LR-73 | **Number grammars**: WeTextProcessing, NeMo-text-processing | Optional, for Formatter languages after English | Both reported Apache-2.0: repository statement (research 15 §3.8) | **To verify** | None planned |
| LR-74 | **Icons, silhouettes, sounds, haptic patterns** | Look and feel | Author, and assignment of rights to the publisher. Anything taken from a library gets its own row | **To verify** | M1a |
| LR-75 | **Our own lists**: compatibility pack; kinds of app, among them banking, payment and password-manager apps; meeting apps; finance apps known to refuse accessibility services | Insertion, hiding the Bead, App Rules, first run | Author and rights as LR-74, and where each fact came from. No list is copied from another project | **To verify** | M1b |
| LR-76 | **Our own language packs**: spoken commands, exception lists, word lists | Commands, Tidy, the Guard | Our own work: author and rights as LR-74, for each language. Nothing is translated or copied from another project | **To verify** | M1a (English); five more languages M2 |

## 4. Excluded

| Component | Reason | Standing | Instead, or what would reopen it |
|---|---|---|---|
| **TEN VAD** | Apache-2.0 with added conditions: it may not be deployed "in a way that competes with Agora's offerings" | File read (research 06 log 17; 09 log 39) | Silero VAD with an energy detector |
| **Moonshine models under its Community License**: Korean Tiny and Ukrainian Base; the older non-streaming Arabic, Japanese, Korean, Mandarin, Ukrainian and Vietnamese models; Spanish Base | Non-commercial | File read (research 09 §2.2 notes) | LR-20 to LR-22. Reopens if a later release relicenses them |
| **FUTO Voice Input and FUTO Keyboard** | Source First licences allow changes and distribution only for non-commercial purposes | File read (research 06 log 7) | — |
| **Gemma 3 and earlier**, and fine-tunes such as CKaffeVoice | Reported to be under Google's own terms | Terms not read (research 06 §C.4); exclusion proposed | LR-40 to LR-44 |
| **LFM2 and LFM2.5** | Licence capped by revenue | Mixed (research 15 §3.4) | Same |
| **VoiceInk Refine** | Limited to its own app | Mixed (research 15 §3.4) | Same |
| **GPL-3.0 code**: FluidVoice, VoiceInk, HeliBoard, Sayboard, nerd-dictation, Whisper Writer, whisper-to-input, EnviousWispr-Android, Termux | Copyleft: ideas only | Files read, except EnviousWispr-Android and Termux, which are stated in research 14's introduction (research 06 log 41) | D1, if the client itself takes a compatible licence |
| **AGPL-3.0 code**: Whispering, Tambourine, VoiceTypr, Voquill, parakeet-dictation | Same | Files read; parakeet-dictation from its README (research 06 log 41; 07 log 33) | Same |
| **Any library under LGPL** | Same (rule 4). None is planned | — | D1 |
| **MPL-2.0 files we would have to change** | Rule 4 allows only unmodified ones | — | D1 |
| **Code with no licence file**: SyntaxAdi/OpenWispr, voice-bubble | No file, so no clear permission | Repository read (research 06 log 32; 10 log 52) | A licence file |
| **ML Kit GenAI libraries**, including Gemini Nano | Proprietary, and refused when another app is on top | Search extract; one developer's keyboard test (research 09 §2.2, 15 §3.7) | Not part of the plan (brief §7.2) |

Proprietary code, prompts, assets and third-party teardown write-ups are covered by brief §14.

## 5. How a row gets signed

```mermaid
stateDiagram-v2
    [*] --> ToVerify: component proposed
    ToVerify --> Cleared: licence read at source and allowed
    ToVerify --> Excluded: terms not allowed
    Cleared --> Signed: pinned, proof stored, duties written
    Signed --> ToVerify: version or file changes
    Signed --> Excluded: withdrawn
```

*Signed* is not a fourth status. It is a *Cleared* row with every field below filled in.

The register the build reads is one file, `licences/register.json`, with proofs in `licences/proof/‹row›/`. Once it exists it is the authority for status, versions and hashes; this document keeps the rule, the candidates and the exclusions. Example row, unsigned:

```json
{
  "row": "LR-23",
  "component": "Parakeet TDT 0.6b v3",
  "kind": "model",
  "delivery": ["asset-pack", "mirror"],
  "editions": ["play", "offline"],
  "artefacts": [{ "name": "encoder", "bytes": 0, "sha256": "‹hash›" }],
  "source": "‹publisher address at a fixed revision›",
  "licence": "CC-BY-4.0",
  "proof": [{ "file": "‹archived card›", "sha256": "‹hash›", "revision": "‹fixed revision›", "readBy": "‹name›", "readOn": "‹date›" }],
  "duties": { "copyright": "", "licenceText": "", "credit": "‹as the card asks›", "licenceLink": "‹address›", "changes": "‹what, by whom›", "noticeFile": "" },
  "status": "to-verify",
  "signedBy": "",
  "signedOn": ""
}
```

- `kind`: `library` · `model` · `font` · `data` · `artwork`. `delivery`, one or more of: `in-app` · `asset-pack` · `mirror`. `editions`: `play` (main edition) · `offline` (offline edition).
- Row ids are permanent and never reused. Sub-rows are `LR-11.1`, `LR-11.2` and so on.
- **The proof is a stored copy, not a link.** Pages change, and upstream model files have been replaced without notice (research 15 §3.4).
- **Withdrawal.** If a shipped component turns out not to be allowed, the mirror stops serving it that day and an update without it goes to every Play track that carries it. The update removes it from the manifest, names the replacement engine and says so in the changelog (JT-ENG-05). How fast an asset pack already on Google Play can be withdrawn is not established.

## 6. How the build enforces it

The model manifest in [`speech-pipeline.md`](speech-pipeline.md) §7 carries `licence.id`, `licence.registerRow` and `licence.notice`. The build fills `notice` from the row's `duties`, so the words exist once.

Pull requests report failures. **Any build uploaded to a Play track stops on them.** Each check has a test that plants the fault and expects the failure.

| Check | The build fails when | Planted fault |
|---|---|---|
| LR-C1 | A library in the resolved release dependencies, direct or indirect, has no row | Add a small unlisted library |
| LR-C2 | A model in the manifest, or a font, sound or data file in the package, has no row | Add a font file |
| LR-C3 | A row used by this build is not `cleared`, has a placeholder or is unsigned, or its proof file is missing or does not match its hash | Blank `signedBy`; change one byte of a proof |
| LR-C4 | A licence id is outside the allowed list below, or the manifest and the register disagree | Set a row to `GPL-3.0-only`; put `google-client` on LR-64 |
| LR-C5 | The list of sources fetched and linked into the native libraries differs from the LR-11 sub-rows, or the speech library contains text-to-speech code | Switch text-to-speech on |
| LR-C6 | A shipped or downloadable file's SHA-256 differs from its row. A new version always needs a new signature | Swap a model file |
| LR-C7 | A duty is empty. Any model: `changes`. CC BY: `credit` or `licenceLink`. MIT, BSD, BSL-1.0, Apache-2.0 and OFL: `copyright` or `licenceText`. MPL-2.0: `licenceText` or `licenceLink` (the exact source); the build also fails if its `changes` is not "Unchanged". `own-work`: `copyright`. `google-client`: `licenceLink`. Any row: `noticeFile`, where the proof folder has a NOTICE file | Blank `changes` on LR-23 |
| LR-C8 | A name or hash on the excluded list appears anywhere in the package or manifest | Add a TEN VAD file |
| LR-C9 | The rows on the generated screen are not exactly the rows used by this edition | Hide one row |

**Allowed licence ids:** `MIT`, `BSD-2-Clause`, `BSD-3-Clause`, `BSL-1.0`, `Apache-2.0`; `MPL-2.0` for unmodified files compiled into a library; `CC-BY-4.0` for models only; `OFL-1.1` for fonts only; `google-client` for LR-63 and LR-68 only, in the main edition and the offline edition; `own-work` for our own recordings, lists, language packs and artwork, with the consent or assignment as proof. Adding an id is a reviewed change to this document.

The two editions differ: the offline edition has no rows for components it does not contain. It contains the Billing client only if a purchase works without the internet permission (D9).

### 6.1 The "Licences and credits" screen

In Settings › Pro and about, two taps from Home (brief §5.1), and generated on every build. Nobody edits it by hand.

- **Groups:** speech models, language models, software, fonts, data and sound. Inside a group, alphabetical.
- **Each entry:** name, version, credit or copyright line, licence name, change note if there is one, and for MPL-2.0 the address of the exact source. For a model the note is always there: it says who converted and quantised the file, or "Unchanged". Opening it shows the full licence text and any NOTICE contents.
- **Models are listed whether or not they are downloaded.** The same credit block appears at the foot of the model's own page (`eng.credit` and `eng.credit.changes` in [`../ux/copy.md`](../ux/copy.md)).
- **Offline.** Every text is in the package. Web addresses are shown as text that can be copied, and the screen never needs them.
- **Languages.** Labels are translated. Licence texts and credits stay as published.
- **TalkBack.** Groups are headings, each entry is one item, and licence texts scroll at the largest font size.

Acceptance: in aeroplane mode, straight after install, every entry opens its full text, and the entries match the rows of the installed build.

## 7. Models the user brings (JT-ENG-09, M3)

- **No row.** We do not distribute the file, so its terms are between the user and its publisher. The import sheet says so once (`eng.own_file` in [`../ux/copy.md`](../ux/copy.md)).
- The model's page shows "Unverified", the file name and its hash. If the file states a licence, the page shows it as "Stated in the file", never as checked.
- It never appears in "Licences and credits".
- **Our own models imported from a file are different.** In the offline edition, file import is also a delivery route for them (D9). A file whose hash matches a signed row keeps that row, its credit and its page.
- **It never leaves the phone through us.** Model files are not in packs, exports, backup or diagnostics. Packs name engines by role (brief §11.4).
- **We do not work around our own rule.** The app, help pages and tracker templates do not link to or suggest models that §4 excludes.

Remote engines need no row either: nothing of theirs is shipped. The engine's page states price, destination and the provider's retention policy (JT-ENG-06).

## 8. Before M1a

This is the work of S13(c). Each step ends in signed rows. Model cards must be opened in an ordinary browser, because the research could not reach them.

| # | Rows | Do | Done when |
|---|---|---|---|
| 1 | LR-23 | Open the publisher's card at the revision of the chosen file. Settle CC BY 4.0 against the "NVIDIA open model licence agreement". Copy the requested credit and the 25 languages. Establish who made the export and that it postdates the fix | One licence, one credit line, one change note. If unsettled when S5 reports, M1a ships on Moonshine |
| 2 | LR-20 to LR-22 | Read the licence again at the pinned version and archive the publisher's model card (rule 1). Match each file to the MIT list, not the Community License list. Find out who made the sherpa-onnx packages | Every file in the manifest is on the MIT side |
| 3 | LR-10, LR-11; LR-12 or LR-13 if S5 needs one | Pick the tag and build speech only. List every linked library from the build itself, not from documentation; LR-11.1 and LR-11.2 are already known. Read each licence and any NOTICE | LR-C5 passes and every sub-row is signed |
| 4 | LR-30 | Pin the version; read the licence and archive the publisher's documentation beside the file at that version | Signed |
| 5 | LR-60 | Choose the encryption approach with the owner of `data-privacy-security.md`; read its licence and those of what it links to. The fallback named there, encrypting the text columns ourselves, needs no row if it uses only Android's own cryptography | Signed, or no component needed |
| 6 | LR-50 to LR-53 | Read each family's licence file; record its version, copyright lines and reserved names; decide whether to subset | Four signed rows |
| 7 | LR-61 to LR-64, LR-68 | Generate the dependency list from the release build, including indirect ones. Read the Billing terms first, because S1 uploads that library. Establish whether asset delivery needs a client library | LR-C1 passes; the exceptions meet the four conditions in §3.6 |
| 8 | LR-70, LR-72, LR-74, LR-76 | Consent forms for shipped clips; a source for the English number and unit tables; authorship records for icons, sounds and the English language pack | Signed |
| 9 | LR-34 | Only if S5 chooses an engine that writes no punctuation | Signed or dropped |
| 10 | All | Build the nine checks and the generated screen | Each planted fault fails the build |

The S1 skeleton is uploaded to a Play track and may be ready before this list is. Keep it to Android's own fonts, the Billing client for the pre-flight and the fewest other libraries, each with a signed row.

For M2, start with LR-24 (Whisper): it is the only planned cover for most languages outside Parakeet's and Moonshine's. Then LR-25, LR-26, and one model from §3.4.

## Open questions for the brief

None at revision 4.
