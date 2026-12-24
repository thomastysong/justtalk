# 0005. Write the recording to a journal before anything else

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §7.1 (JT-CAP-03), JT-REL-05
- **Read this if you are…** building capture, crash recovery, History or retention

## Context

A dictation can lose its engine, its network, its microphone, its text box or its whole process halfway. Android 17 limits app memory **[vendor]** (research 08 §7.3), and a force stop ends everything at once, including accessibility access **[source]** (research 08 §7.1). Without a recording, everything must be said again.

## Decision

1. Audio and session state go to encrypted storage on the phone as they are captured. Engines are fed the same samples. A crash, kill or lost network costs at most the last second.
2. The journal is one append-only file per session, not a database table, so a press never waits for a database. The finished file becomes the History audio.
3. "Send issued" and the finished text are flushed before any write to another app.
4. After a crash the session appears in History, recognised and tidied on the phone. Nothing remote runs, and nothing is inserted, until the user taps.
5. "Keep nothing" still journals, until the result is dismissed or the next dictation starts. Words recovered after a kill are offered once first. Cancel deletes at once.

Format, encryption and flush interval (0.5 s, a starting value): [speech pipeline](../speech-pipeline.md) §3.

## Consequences

- One mechanism serves crash recovery, engine restart, provider failure, re-running with another engine, and *Try again* after "No words found" (audio kept 24 hours, a starting value).
- No session length limit is needed. Capture stops, and keeps what it has, when storage runs low (JT-CAP-04).
- Audio touches storage even with "keep nothing" on. The privacy copy must say so.
- The battery and latency cost of continuous sealing and flushing is not established.
- Raw audio takes about 1.9 MB a minute, or 400 MB for a week at 30 minutes a day.

## Revisit when

- **S5**, 20-minute session: journalling adds more than 10% (proposed) to the battery the session uses with journalling off.
- **T2:** a kill mid-sentence loses more than one second on any reference phone.
- **T6:** with journalling on, first audio misses 150 ms at p95.

The likely change is a longer flush interval, within one second, never memory only.

## Alternatives considered

- **Keep audio in memory; save at the end.** A kill loses everything.
- **Save the text only.** Nothing to re-run when an engine mishears.
- **Audio in the database.** Ties the press to opening a database.
- **Stream to a provider as the safe copy.** Breaks "on this phone" and fails with the network.

## Open questions for the brief

None at revision 4.
