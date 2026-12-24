# 0013. Use sherpa-onnx, built speech-only, as the on-device runtime

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §7.2 (JT-ENG-01), §13, §14
- **Read this if you are…** building the engine process or adding a speech model

## Context

The starter and the proposed default come from different model families, and S5 may change both. One runtime should run them all on an ordinary processor, under a licence we may ship. GPL, AGPL and LGPL components stay out until D1 is decided; unmodified MPL-2.0 files compiled into a library are allowed (brief §14).

## Decision

1. sherpa-onnx (Apache-2.0) runs the speech models on the phone. One library covers recognition, speech detection, punctuation and noise suppression **[source]** (research 06 §C.1).
2. We build it from source without text to speech. That part is understood to bring in a GPL phoneme library ([licence register](../licence-register.md) §3.1). A build check proves it is absent.
3. It uses the processor. Neural accelerators need a build per chip (research 09 §2.4).
4. The app sees our engine interface, never this library.

Models: [speech pipeline](../speech-pipeline.md) §4.

## Consequences

- Native code ships in the app; only model files are downloaded.
- Libraries linked inside it need their own licence rows.
- The default model stays provisional until its publisher's card is read and archived (brief §14).
- Biasing with the user's words works for transducer models only **[source]** (research 09 §5.6).

## Revisit when

- **S5:** it cannot run the starter as a stream, or no model in it meets the bar.
- **S7:** key terms in the starter's own library justify a second runtime.
- **S13:** a linked library cannot be cleared.

## Alternatives considered

- **transcribe.cpp (MIT).** Streams, and one Android app ships it, but it is young and does not document Android (research 06 §C.1). The fallback.
- **whisper.cpp (MIT).** One model family; its author recommends the two smallest sizes on Android (research 06 §C.1).
- **The starter's own library (MIT).** One family. Only if S5 or S7 needs it.
- **The phone's recogniser.** Differs by phone ([0007](0007-on-device-by-default-with-user-keys.md)).

## Open questions for the brief

None at revision 4.
