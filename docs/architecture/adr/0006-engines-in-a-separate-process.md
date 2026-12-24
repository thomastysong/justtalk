# 0006. Run engines in a separate process

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §7.2 (JT-ENG-04), §13
- **Read this if you are…** building the engine host, the audio hand-over or crash recovery

## Context

The recommended large speech model peaked at about 0.8–1.2 GB in two third-party phone tests (research 09 §2.2) **[spike S5]**. Android 17 adds an app memory limiter **[vendor]** (research 08 §7.3). Native speech code can also crash. If it shares a process with the accessibility service, either event removes the Bead.

## Decision

Two processes. [Overview](../overview.md) §2 and §6 own the interface.

| Process | Holds |
|---|---|
| App | Accessibility service, Bead, Just Talk keyboard, capture, journal, text stages, inserter, database, screens |
| `:engine` (private) | Speech runtime ([0013](0013-sherpa-onnx-speech-only-runtime.md)) and models, punctuation model, on-device language model, provider clients |

- The starter model loads when a text box gains focus, and the default model with it in apps where the user dictated recently, otherwise at the press (JT-CAP-01). Both unload after idle.
- If the engine process dies, the app restarts it once and replays audio from the journal. A second loss in the same session ends as *Problem*, with the audio safe.
- The Bead and keyboard show a delay, never a crash.

## Consequences

- A bad model file or a memory kill costs a pause, not the Bead.
- Audio is copied between processes. Frame size and queue length are starting values **[spike S5]**.
- Start-up has more states to test: not bound, loading, ready, lost.
- An uncaught exception in a Just Talk screen still takes the Bead down: screens share the app process.

## Revisit when

- **S5**, on S4's phones: killing the engine process disturbs the overlay or keyboard on any main maker.
- **S5** on Android 17: the memory limiter counts both processes together, so the split does not protect the Bead from it. Accounts differ: per process **[source]** (17-based tree) or for the whole app **[vendor]**. We design for the stricter: both together under the limit for an app that is not visible.
- **S5:** Android kills the engine process first during a session, or hand-over breaks T4 (under 0.6 s from release to text at p50, with the model loaded).

## Alternatives considered

- **One process.** Simplest and fastest, but every model fault removes the Bead.
- **One process per engine.** More memory, for faults that seldom overlap.
- **A third process for the keyboard or the screens.** Microphone, session and database would need locks across processes. Reconsider if screen crashes prove common.
- **The phone's own recogniser only.** No large model of ours, but one benchmark found it poor in noise (research 09 §2.2), and it leaves no recording unless it accepts our audio (roadmap L6).

## Open questions for the brief

None at revision 4.
