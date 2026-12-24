# Architecture overview

**Status:** follows design brief revision 4; not built and not tested on a phone. The working preview in this repository covers part of this design and is built differently; [`../product/preview-to-design.md`](../product/preview-to-design.md) compares the two.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4. Where the two disagree, the brief wins.
**Read this if you are** starting any module, reviewing a change that crosses a module or process boundary, or deciding where a piece of state or an error belongs.

This document fixes the shape: processes, modules, contracts, threads, state and failure rules. These documents own the details and win on them:

| Subject | Document |
|---|---|
| Manifest, permissions, overlay windows, microphone start, Play policy | [`android-integration.md`](android-integration.md) |
| Capture, journal format, engines, models | [`speech-pipeline.md`](speech-pipeline.md) |
| Commands, dictionary, formatter, Tidy, Guard, Joiner | [`text-pipeline.md`](text-pipeline.md) |
| Focus tracking, insertion ladder, confirming a write | [`insertion-engine.md`](insertion-engine.md) |
| Encryption, retention, Receipt, Access log, what can leave the phone | [`data-privacy-security.md`](data-privacy-security.md) |
| Health, Bank mode, recovery from a stop | [`reliability-health.md`](reliability-health.md) |
| Intents, grants, hooks | [`automation-api.md`](automation-api.md) |
| Bead windows, touch, looks | [`../ux/bead-spec.md`](../ux/bead-spec.md) |
| Settings registry schema, how settings resolve | [`../product/modes-and-customization.md`](../product/modes-and-customization.md) |
| Spikes S1–S16 and L1–L9 | [`../product/roadmap.md`](../product/roadmap.md) |
| Decisions | [`adr/`](adr/) |

**Standing of claims.** **[source]** read in platform or library source code by the research. **[vendor]** vendor documentation, some of it seen only as excerpts. **[spike]** to prove; the spike is named. **[not established]** the research does not cover it. **†** marks a starting value proposed here, to be replaced by a measurement. `ARC-n` labels are local to this document and are not feature IDs.

## 1. System context

```mermaid
flowchart LR
    P([Person speaking])
    subgraph PHONE[The phone]
        subgraph JT[Just Talk]
            APP[App process]
            ENG[Engine process]
        end
        SYS[Android: accessibility, input, audio, tiles]
        TGT[The app being typed in]
        REC[Phone's recogniser]
        AUTO[Automation apps, M3]
    end
    PROV[Speech or language provider the user chose]
    PLAY[Google Play: model files, billing, updates]
    MOD[Public mirror of the model files]
    P -->|touch, voice| SYS
    SYS <-->|focus, frames, windows| APP
    APP -->|text, through Android| TGT
    APP <-->|audio, text| ENG
    ENG -.->|M2, if its spike passes| REC
    ENG -.->|only with a key set up| PROV
    APP -.->|model downloads, purchase| PLAY
    APP -.->|model downloads, second source| MOD
    AUTO -.->|granted per app| APP
```

Solid lines exist in the default set-up. There is no Just Talk server; the hosted relay (D4) would be one more provider.

Six rules follow from the brief and shape everything below:

1. **One core, many surfaces.** Every surface starts the same session through the same coordinator (brief §5).
2. **Journal before anything else.** Audio enters the journal before an engine sees it and is flushed at least every 500 ms †; finished text is flushed before a field sees it (JT-CAP-03).
3. **Success needs proof from the app itself,** never from the code that did the work (JT-INS-01).
4. **A model may fail at any moment** without the Bead or the keyboard noticing more than a delay (JT-ENG-04).
5. **One way out.** All our own network traffic passes through one module, which is absent from the offline edition (JT-PRIV-02, JT-PRIV-11). Google Play's client libraries, for model files and purchases, are the one door beside it ([`data-privacy-security.md`](data-privacy-security.md) §1).
6. **One reader.** Nothing reads another app's text box except through the read gate, which demands a class and a reason and, from M1b, writes the Access log (JT-CTX, JT-PRIV-04; [`data-privacy-security.md`](data-privacy-security.md) §1).

## 2. Process model

| Process | Hosts | Lives | If it dies |
|---|---|---|---|
| **App** (default process) | Accessibility service (focus tracker, Bead windows, inserter, health monitor, key triggers), Just Talk keyboard, capture service, tile, screens, session coordinator, text stages, journal, database | While Android binds the accessibility service or keyboard, or a screen is open | The session is recovered from the journal at the next start. Android binds an enabled service again after a plain kill: **[source]** for Android 14 (research 04 log 12), other versions and makers **[spike S4]** |
| **Engine** (`:engine`, private) | Speech runtime and models, voice-activity detection, punctuation model, on-device language model, provider clients, phone's-recogniser adapter | Bound at field focus, released after idle (§7) | The app process restarts it and replays audio from the journal (§6) |

**Why two.**

- The recommended large speech model peaks at about 800–1,200 MB in two third-party phone measurements (research 09 §2.2) **[spike S5]**, and Android 17 adds an app memory limiter **[vendor]** (research 08 §7.3; §14 says how it may count). Neither memory pressure nor a native crash may take the Bead down.
- The accessibility input connection, node handles and overlay windows belong to the running service instance. Keeping focus tracking, inserter and capture in its process saves a hop and lets the service itself hold the microphone foreground state (JT-CAP-01).

**Why not three.** There is one microphone, one session and one database writer; a separate keyboard process would need a cross-process lock on all three. The cost: an uncaught exception in any screen also takes down the Bead. The journal limits the damage, and S4 measures how fast each maker's build binds the service again.

**Android components**

| Component | Kind | Exported | First |
|---|---|---|---|
| `BeadService` | Accessibility service, foreground type `microphone` | To the system only | M1b, Android 13+ |
| `VoiceKeyboardService` | Input method, registered as a voice keyboard | To the system only | M1a |
| `CaptureService` | Foreground service, type `microphone`, alive only during a session started from the keyboard or a Just Talk screen | No | M1a |
| `EngineHostService` | Bound service in `:engine` | No | M1a |
| `StatusTileService` | Quick Settings tile | To the system only | M1b |
| Screens, share and selection entries | Activities | Entry points only | M1a onward |
| System recogniser, automation entry | Service, receiver, activity | Yes. The recogniser is off until the user switches it on; automation checks its grants per app | M3 |

One shipping open-source app already declares its accessibility service with the `microphone` foreground type and promotes it while recording **[source]** (research 06 §B.3, §B.4). Whether that works from an overlay touch on every version and maker is **[spike S3]**; the chain was read in Android 14, 16 and a 17-based source tree and is undocumented (research 08 §4.2). A Bead press, a tile tap and a key press are separate routes, each with its own stored result ([`android-integration.md`](android-integration.md) §6.2 and §6.3).

One manifest fact is architectural, because Android ignores run-time changes to it: the service must **not** set `flagRequestAccessibilityButton`, or Bank mode loses its way back **[source]** (research 11 §5).

## 3. Module map

Code namespaces and the application id avoid the product name until it is cleared (D0). The preview's id does not yet; changing it is the first step of the build path (brief §13).

```mermaid
flowchart TB
    APPM[":app"]
    subgraph SURF["Surfaces"]
        BEAD[":surface:bead"]
        KEYB[":surface:keyboard"]
        QUICK[":surface:quick"]
        SCREENS[":surface:screens"]
        INTEROP[":surface:interop"]
    end
    subgraph CORE["Core"]
        SESSION[":core:session"]
        AUDIO[":core:audio"]
        JOURNAL[":core:journal"]
        TEXT[":core:text"]
        INSERT[":core:insert"]
        SETTINGS[":core:settings"]
        HEALTH[":core:health"]
        DATA[":core:data"]
        DESIGN[":core:design"]
        BILLING[":core:billing"]
        SECRETS[":core:secrets"]
        NET[":core:net"]
    end
    subgraph ENGINE["Engine"]
        EAPI[":engine:api"]
        HOST[":engine:host"]
        SPEECH[":engine:speech"]
        LM[":engine:language"]
        PLATFORM[":engine:platform"]
        REMOTE[":engine:remote"]
        MODELS[":engine:models"]
    end
    CONTRACT[":core:contract"]
    APPM --> SURF
    APPM --> CORE
    APPM --> EAPI
    APPM --> HOST
    APPM --> MODELS
    SURF --> CONTRACT
    SURF --> DESIGN
    BEAD --> INSERT
    BEAD --> AUDIO
    KEYB --> INSERT
    HOST --> SPEECH
    HOST --> LM
    HOST --> PLATFORM
    HOST --> REMOTE
    HOST --> EAPI
    SPEECH --> EAPI
    LM --> EAPI
    PLATFORM --> EAPI
    REMOTE --> EAPI
    MODELS --> CONTRACT
    CORE --> CONTRACT
    EAPI --> CONTRACT
```

| Module | One line |
|---|---|
| `:app` | Manifest, editions, the app process's hand-written object graph, and the ports the engine process is given. Sees every module except the four engine implementations. |
| `:surface:bead` | Accessibility service, focus tracker, overlay windows, touch reading, key triggers. |
| `:surface:keyboard` | The Just Talk keyboard and its hand-back. |
| `:surface:quick` | Tile and its panel, notification actions, three app shortcuts (M1b); widget, the other shortcuts, live update (M3). |
| `:surface:screens` | All Compose screens and first run. |
| `:surface:interop` | Share target for text, selection action (M2); shared audio, system recogniser, automation, output targets, team pack addresses (M3). |
| `:core:contract` | Interfaces, ids and typed results of §4, plus the ports for storage, secrets, network and the read gate. Pure Kotlin, no Android types, depends on nothing. |
| `:core:session` | Coordinator, session state machine, recovery. Pure Kotlin; receives everything else as contracts. |
| `:core:audio` | Recorder, ring buffer, energy detector, `CaptureService`, microphone choice, earcons, other-audio behaviour. |
| `:core:journal` | Encrypted append-only record of a session. |
| `:core:text` | The seven text stages, and building the request to a language model (the session sends it). Pure Kotlin; touches no file, database or network. |
| `:core:insert` | Ladder, judge and per-app profiles, written against ports that the Bead and the keyboard implement, so it runs in unit tests. |
| `:core:settings` | Registry, App Rule matching, resolution, rule offers, restore points, import validation. |
| `:core:health` | Checks, stop records, Bank mode, outcome counts. |
| `:core:data` | Encrypted database, DataStore, History files, retention, export. |
| `:core:design` | Theme, skins, Bead renderer (shared by the overlay and previews). |
| `:core:billing` | The only code that knows whether Pro is owned. Asks Google Play only on the Pro page, after buying, on Restore, or when the app opens while a purchase is unfinished. |
| `:core:secrets` | Provider keys and other secrets, wrapped by the Android Keystore. |
| `:core:net` | The only HTTP client, behind the network port. Checks "offline only", counts bytes per destination. |
| `:engine:api` | Cross-process interface (§6); app-side client, engine registry, chain runner, doubt marker (JT-FIX-01). |
| `:engine:host` | The engine process's service and its small object graph: loads, unloads, self-tests, queues. |
| `:engine:speech` | On-device speech runtime, voice-activity detection, punctuation. |
| `:engine:language` | On-device Rewrite beta (M2); on-device translation (M3, if spike L9 passes). |
| `:engine:platform` | The phone's recogniser (M2, if spike L6 passes). |
| `:engine:remote` | Your-key speech and language providers (M2). |
| `:engine:models` | Catalogue, download from Google Play or the mirror, hash check, file import. Runs in the app process. |
| `:tools:bench`, `:tools:insert-rig` | The JT-QA-01 harness; a debug-only rig that sends a fixed string through the real service. |

**Allowed dependencies, checked in the build**

- Surfaces never depend on each other, on `:core:data` or on an engine implementation.
- `:core:*` modules do not depend on each other. They meet through ports in `:core:contract`, and `:app` joins them.
- `:engine:speech`, `:engine:language`, `:engine:platform` and `:engine:remote` are visible to `:engine:host` only.
- An HTTP library may appear in the dependencies of `:core:net` only. Three modules may use the network port: `:engine:remote`, `:engine:models` and, for webhooks and team pack addresses, `:surface:interop`. In the offline edition `:app` binds the port to a version that always refuses, so the other modules compile without `:core:net`, and `:engine:host` is built without `:engine:remote` and `:engine:platform`.
- Google's client libraries (model delivery, billing) may appear in `:engine:models` and `:core:billing` only. If the source is opened (D1), it must also build without them (brief §14).
- Only `:surface:bead` and `:surface:keyboard` implement the read gate. A node or input-connection read anywhere else fails the build.

## 4. Core contracts

**Illustrative sketches, not final signatures.** Fields that a detail document owns are trimmed.

```kotlin
// ── Session ───────────────────────────────────────────────
interface SessionCoordinator {                 // exactly one, in the app process
    val state: StateFlow<SessionState>         // the newest session
    val finishing: StateFlow<SessionState?>    // M2: the one before it, while still Working (§5.3)
    fun start(request: StartRequest): StartResult      // Started(id) | Busy | Refused(failure)
    fun send(command: SessionCommand)          // Finish, Cancel, Recover, KeepListening,
}                                              // KeepTalking, Pause, Resume, UseOnDeviceResult
class Session(
    val id: SessionId,
    val target: TargetBinding?,                // the field focused at the press; from the tile, the one
                                               // focused once the shade has closed; null = no field
    val settings: ResolvedSettings,            // frozen at the press
)
sealed interface SessionState {
    data object Idle : SessionState
    data class Starting(val s: Session) : SessionState     // no audio frame yet: "Starting…"
    data class Listening(val s: Session) : SessionState    // first frame has arrived
    data class Paused(val s: Session, val why: PauseReason) : SessionState
    data class Working(val s: Session, val step: Step) : SessionState
    data class Ended(val s: Session, val outcome: Outcome) : SessionState
    data class Empty(val s: Session, val kind: EmptyKind) : SessionState   // no outcome, in no count
}
enum class EmptyKind {                         // JT-BEAD-01; all three are `no_words` in automation
    NO_WORDS,                                  // sound was heard but no words were found
    NOBODY_SPOKE,                              // finished, and nobody had spoken
    NOTHING_LEFT                               // the text stages left nothing to insert
}
sealed interface Outcome {
    data class Attempted(val report: InsertionReport) : Outcome  // Inserted, Check it or Kept
    data class Delivered(val to: Destination) : Outcome          // sent elsewhere by design: "Copied",
                                               // "Saved to Notes" or "Sent to ‹name›". A share sheet
                                               // closed without a choice ends Kept (brief §3)
    data object Cancelled : Outcome
    data class Problem(val failure: Failure) : Outcome           // audio is in the journal
}

// ── Recogniser ────────────────────────────────────────────
interface Recogniser {
    val info: EngineInfo                       // id, pinned version, capabilities, destination
    suspend fun prepare(spec: RecogniserSpec): Res<Unit>         // load, or open a connection
    fun open(spec: RecogniserSpec): RecognitionStream
}
interface RecognitionStream : AutoCloseable {
    suspend fun feed(frame: AudioFrame)        // numbered; suspends when the engine is behind
    val events: Flow<RecognitionEvent>         // Speech, Silence, Partial, Segment(through, words)
    suspend fun finish(): Res<Transcript>
}
data class Capabilities(                       // JT-ENG-01; more in speech-pipeline.md §4.1.
                                               // Callers read flags, never engine ids
    val onDevice: Boolean, val liveText: Boolean, val languages: Set<LanguageTag>,
    val maxBiasTerms: Int, val punctuates: Boolean, val cleansUp: Boolean,
    val leadingSilenceMs: Int, val maxSegmentSeconds: Int?, val minMemoryMb: Int?,
)

// ── Text stage ────────────────────────────────────────────
interface TextStage {                          // pure: clock, locale and caret text are passed in
    val id: StageId     // COMMANDS, DICTIONARY, FORMATTER, SNIPPETS, CLEAN_UP, GUARD, JOINER
    fun apply(input: TakeText, config: StageConfig, inputs: StageInputs): Res<TakeText>
}
class TakeText(
    val original: String,                      // set once, never replaced (JT-TXT-02)
    val tokens: List<Token>,                   // the current text; see text-pipeline.md §2
    val edits: List<Edit>,                     // which stage changed what; feeds the diff
    val flags: Set<Flag>,                      // facts, and requested actions such as "press send"
)

// ── Inserter ──────────────────────────────────────────────
interface Inserter {
    fun forecast(target: TargetBinding): Forecast          // drives the "will be kept" badge
    suspend fun insert(take: TakeText, target: TargetBinding): InsertionReport
    suspend fun undo(record: UndoRecord): UndoResult
}
class InsertionReport(val result: InsertionResult, val attempts: List<Attempt>, val clipboardUsed: Boolean)
sealed interface InsertionResult {             // full type: insertion-engine.md §12
    data class Inserted(val rung: Rung, val proof: Proof, val undo: UndoRecord?) : InsertionResult
    data class CheckIt(val rung: Rung, val cause: CheckCause) : InsertionResult
    data class Kept(val cause: KeptCause) : InsertionResult
}
enum class Proof { EVENT, NODE, CARET }        // JT-INS-01. CARET: the editor's own cursor report
                                               // with a matching read, Just Talk keyboard only

// ── Engine registry ───────────────────────────────────────
interface EngineRegistry {
    val engines: StateFlow<List<EngineEntry>>  // info, installed?, self-test result
    fun chain(settings: ResolvedSettings): List<Recogniser>  // 1–3; the last on device, where
                                               // one covers the language (JT-ENG-08)
    fun languageModel(settings: ResolvedSettings): LanguageModel?     // null = Tidy only
    fun warm(settings: ResolvedSettings, why: WarmReason)
    fun release(why: ReleaseReason)
}

// ── Settings registry ─────────────────────────────────────
interface SettingsRegistry {
    val declarations: List<Setting<*>>         // JT-STU-11: declared once
    fun resolve(facts: SessionFacts): ResolvedSettings       // value + level + source, per setting
    suspend fun <T> set(setting: Setting<T>, scope: Scope, value: T,
                        origin: Origin): SetResult           // Done | OutOfRange | NeedsConfirming
    suspend fun restorePoint(reason: RestoreReason): RestorePointId
}

// ── Health check ──────────────────────────────────────────
interface HealthCheck {
    val id: HealthCheckId
    suspend fun run(): HealthResult
}
sealed interface HealthResult {
    data object Working : HealthResult
    data object NotApplicable : HealthResult
    data class Broken(val failure: Failure, val fix: GuidedFix?) : HealthResult
    data class Unknown(val why: String) : HealthResult       // never shown as Working
}

// ── Shared ────────────────────────────────────────────────
sealed interface Res<out T> {
    data class Ok<T>(val value: T) : Res<T>
    data class Failed(val failure: Failure) : Res<Nothing>
}
interface Failure { val code: String; val party: Party }
enum class Party { PHONE, TARGET_APP, PROVIDER, GOOGLE_PLAY, JUST_TALK }   // brief §10.5
```

Notes that the sketches cannot show:

- **Tidy cannot write a word because its type cannot.** Its operations can delete, punctuate, change case, break a line, number a list, and put a corrected word in the place of the one it corrects. None can carry a word that was not said. Digits come from the Formatter before it ([`text-pipeline.md`](text-pipeline.md) §7.3). T10 checks the result; the type prevents the class of bug.
- **A start names no gesture.** At the press nobody knows yet whether it is a tap or a hold. `KeepListening` makes the session hands-free: on a tap, on that target, or when Android interrupts the press (JT-BEAD-01).
- **The language model is not a stage.** In Rewrite and Custom the session calls it between clean-up and the Guard, so every stage stays pure and testable.
- **The Joiner is a text stage that the inserter calls.** It needs to know what surrounds the caret at the moment of writing, first from where our own last insertion ended, then from a read. So it runs inside `insert`, once per attempt.
- **Mapping to the looks.** `Starting` and `Listening` differ because the timer, the open cue and the word "Listening" wait for the first audio frame (JT-CAP-02). The hue and the size step do not wait: they follow the recorder, on when it opens and off when it closes (brief §6.1). `Ended` maps to Done or Needs you. `Empty` goes straight back to Ready: for `NO_WORDS` one line says "No words found · Try again", for `NOTHING_LEFT` "Nothing left to insert · Use original", and for `NOBODY_SPOKE` there is only a quiet row in History. It is not "the next dictation": Undo and More keep serving the last one that had an outcome. A hands-free session in which nothing was heard ends through the "Still there?" countdown as `Cancelled`; after a long silence the same countdown leads to `Paused`. In `Idle` the Bead itself decides between Ready, the tab and Hidden.
- **A binding is an identity, not a handle.** `TargetBinding` holds display, window, box and an input-session count. The connection itself is fetched again for every write (brief §7.4).

## 5. The life of a dictation

Bead path, hold gesture, default on-device engine, field in focus, engine already warm.

```mermaid
sequenceDiagram
    autonumber
    actor P as Person
    participant B as Bead (main)
    participant S as Session (main)
    participant C as Capture thread
    participant J as Journal thread
    participant E as Engine process
    participant T as Text stages
    participant I as Insert thread
    participant A as App being typed in
    participant D as Database
    Note over B,E: Field gained focus earlier: engine process bound, model loading or loaded
    P->>B: Touch, still inside slop at about 100 ms
    B->>S: start(target)
    S->>S: Freeze settings, bind target
    S->>C: Promote service, start recorder
    S->>J: Open session record
    C-->>B: Recorder open: hue, size step
    C-->>B: First frame: open cue, "Listening"
    Note over B: Still down at 250 ms: a hold, timer and targets shown
    loop While listening
        C->>J: Samples
        J->>E: Same samples, in order
        J->>J: Seal and flush, every 500 ms at most
        E-->>B: Live text
        E-->>J: Finished segment
    end
    P->>B: Release
    B->>S: Finish
    S->>C: Stop recorder, hue leaves
    J->>E: Tail, then finish
    E-->>S: Transcript
    S->>T: Original
    T-->>S: Finished text, not yet joined
    S->>J: Original and finished text
    S->>I: insert(take, target)
    I->>A: Same box? Read around the caret
    A-->>I: Up to 40 characters each side
    I->>J: Joined text, "send issued"
    I->>A: Fresh connection, one commit
    A-->>I: Text-changed event
    I-->>S: Inserted, with its proof
    S->>B: Done, Undo
    S->>D: History entry and Receipt, then the journal file becomes its audio
```

If the box is not the one bound at the press, nothing is read or written and the user is asked "Insert here?" (JT-INS-02); if no box has focus, the text is *Kept*. It is *Kept* too, with Copy and the reason, where an App Rule hides the Bead; the accessibility service reads and types nothing there, however the dictation was started (brief §6.4). An empty transcript, or one of which the text stages leave nothing, ends as `Empty`, and nothing is inserted.

### 5.1 Threads

| Thread | Owns | Must never |
|---|---|---|
| **Main**, app | Service, keyboard and touch callbacks; overlay drawing; session state | Touch a file, the database, a node or a connection read; wait for another process |
| **Capture**, app | Recorder read loop, energy level for the Bead's edge | Block. It writes to a 10 s ring †; overflow is a typed failure |
| **Journal**, app, single | Seal, append, flush; pass the same samples to the engine | Wait for the engine. One that falls behind is fed from the journal file |
| **Text**, app, one job at a time | Stages, Guard | Touch a file, the network or a field |
| **Insert**, app, single | Every write to another app's field; the judge | Run two inserts at once, or out of order |
| **Field read**, app, single | Reads through the connection and of nodes, with a time limit | Start a read while one is stuck |
| **Database**, app | Transactions | — |
| **Binder**, engine | Put frames in a queue | Decode |
| **Decode**, engine, one per loaded model | Loading and inference | — |
| **Network**, engine and model download | Provider calls | Run while "offline only" is on |
| **Main**, engine | The phone's recogniser, whose interface is main-thread only **[source]** (research 08 §8) | — |

Reads have their own thread because one can wait two seconds for the other app **[source]** (research 14 §2.2).

### 5.2 Latency budgets

Budgets are allocations † of the brief's targets, to be replaced by S2, S3 and S5 results. A step over its share is a defect even when the total passes.

**Press to first captured audio** (T6: p95 under 150 ms from the moment the Bead responds, phone microphone)

| Step | Thread | p95 |
|---|---|---|
| Freeze settings, bind target, open the session | Main; journal opens in parallel | 10 ms |
| Promote the service and start the recorder | Main, capture. Order set by S3 | 110 ms |
| First 10 ms block delivered | Capture | 10 ms |
| Spare | | 20 ms |

**Release to text visible** (T4: p50 under 0.6 s, offline, mid-range phone, ten-second utterance, warm engine)

| Step | Thread | p50 | Basis |
|---|---|---|---|
| Stop, flush the tail to journal and engine | Capture, journal | 30 ms | † |
| Decode the tail, final transcript | Decode | 380 ms | 0–350 ms for the last segment on one Snapdragon 870 phone (research 09 §6.3) **[spike S5]** |
| Text stages at Exact or Tidy | Text | 20 ms | Rules estimated at under 10 ms (research 15 §6), the target [`text-pipeline.md`](text-pipeline.md) §2.1 sets itself |
| Check the box, read around the caret, join | Insert, field read | 40 ms | †; the read is time-boxed at 150 ms †, then the text is joined without context |
| Write the joined text and "send issued" to the journal | Journal | 10 ms | † |
| Fetch the connection again, commit, until the app draws it | Insert, then the app | 60 ms | Insert plus verify: 16 ms median, 67 ms maximum over 12 tries by one project on one phone (research 14 §6) **[spike S2]** |
| Spare | | 60 ms | |

- The verdict is outside T4: normally within 0.3 s, never later than 1 s, and it never delays the text (JT-INS-09).
- **T4 holds only if words are decoded during speech.** One decode after release takes an estimated 0.85–1.5 s for ten seconds of speech on the recommended model (research 09 §6.3).
- Rewrite and remote engines are not covered by T4. Their time limits are in §9.

### 5.3 Other paths

| Path | Difference |
|---|---|
| **Just Talk keyboard** | `CaptureService` holds the microphone; partial text is true composing text; rung 1 only, proven by the editor's cursor report, so M1a has *Inserted* and Undo. Hands back by itself 3 s † after *Inserted*, or later if the system accessibility timeout says so, unless "Stay" is on; after *Check it* or *Kept* it stays until the user acts (brief §5). |
| **Tile with the Bead on** | The shade has the focus, so only the binding waits: the microphone opens, the service closes the shade, then the session is bound to the box that takes the focus within 500 ms †. A second tap, to finish, closes the shade again before the binding check and the write ([`android-integration.md`](android-integration.md) §6.2). |
| **"Dictate a note" on Home, or the tile with the Bead off** | No target. Home's button makes a note, kept in History until Notes ship (M2). If Android has switched the Bead off, a tap on the tile opens the fix first, with "Dictate to clipboard" beside it, unless the user said "I don't need the Bead". In Bank mode it leads back to switching Just Talk on; while paused it resumes and records nothing. Where the Bead cannot type (Android 10–12, never set up, blocked by Advanced Protection or an administrator, or not needed), the tap opens the capture screen, which records at once, or, if `surfaces.tile.without_bead` says so, the keyboard picker, which starts no session. The tile's result goes to the clipboard and History, and from M2 to Notes too (brief §5). Ends as `Delivered`. |
| **Remote engine in the chain** | Its connection opens at the press (JT-ENG-07). Where an on-device engine covers the language, it runs in parallel for live text and fallback (JT-ENG-02). |
| **Try another Mode; Try again after "No words found" or on a *Problem* row in History** | A job, not a session: starts from History audio or the original, never opens the microphone, waits while a session is live. Try again does not repeat the same pass: it skips no quiet part, uses the next engine in the chain if there is one, and lets the user pick another of their languages. After "No words found" the audio is kept for 24 hours †; with "keep nothing" on it is not, and Try again is not offered (JT-BEAD-01). On a *Problem* row it is offered while the audio is kept, from M1a, and the result goes to History and is not inserted by itself (JT-HIST). |
| **Edit by voice, Ask** (M2) | The spoken request is recorded and recognised like a dictation, but has its own type, which cannot be inserted. The model's answer goes to a card; only Apply or Insert writes, through the same inserter ([`text-pipeline.md`](text-pipeline.md) §13). |
| **Recovery** | Starts from an unfinished journal record. Recognised and tidied on the phone; nothing goes to a remote engine or language model until the user taps. Never inserts by itself (JT-CAP-03). |

**One session at a time.** `start` returns `Busy` while another session is Starting, Listening, Paused or Working, whichever surface asks; while it is Working, people read "Still writing the last one". A tap on the working Bead is not a start and cancels nothing: it opens that strip, whose Cancel button sends `Cancel`, reversible and possible until the text has been sent (brief §6.2).

**One exception, from M2:** a *hold* on the working Bead starts the next session. The microphone opens only when the hold is confirmed, because a shorter touch there only opens the strip. "Start the next one", in the accessibility actions and, in the Accessible set-up, under More, does the same without a hold (brief §6.2). Each session stays bound to its own text box and results go in in order. At most one may wait; another start is then `Busy`.

## 6. Between processes

One private bound interface joins the two processes. They ship in one package, so there is no version negotiation.

| Call | Direction | Notes |
|---|---|---|
| `warm(spec)`, `release()` | App → engine | One-way. Loading progress returns by callback. |
| `open(spec)` | App → engine | Spec carries model id, languages, bias terms and the offline-only state, because the engine process never opens the database. |
| `feed(from, bytes)` | App → engine | One-way. Live frames are 100 ms (3,200 bytes at 16 kHz mono 16-bit). |
| `finish()`, `cancel()` | App → engine | One-way. |
| `runText(spec, text)` | App → engine | Rewrite, Custom, Edit by voice, Ask. The Guard runs in the app process on what returns. |
| `ack`, `partial`, `segment(through)`, `final`, `failed`, `memoryLow`, `egress` | Engine → app | One-way callbacks, delivered to the session. |

- **Flow control.** A frame is at most 32 KB † and at most 8 † may be unacknowledged. Waiting frames stay in the journal file, so the recorder never stalls. The same rule covers live speech, replay and shared audio files. Binder's own limits are **[not established]**; S5 checks these values.
- **Engine loss.** The journal stores each finished segment. When the engine process dies, the client binds it again and replays from the end of the last finished segment, once. A second loss in the same session ends in *Problem* with the audio safe. The user sees Working for longer, and Cancel keeps responding. Hangs are treated as a loss; the limits are in [`reliability-health.md`](reliability-health.md) §9.
- **Keys never cross.** The app process names a provider by id; the engine process reads the key through `:core:secrets`, which keeps its own encrypted file, at the moment of use.
- **Egress is counted at the door.** `:core:net` reports destination and kind before the first byte leaves, and the byte count when the request ends. In the engine process both go to the app as `egress`, so losing that process never turns "sent" into "on this phone". The Receipt and "Just Talk has sent nothing off this phone today" are built from those records, not from what an engine says about itself. The line under the second names what the door cannot count: Android's backup and Google Play. The phone's recogniser is outside this door too: it writes a record without a byte count, and its Receipt line reads "Handled by ‹name›".

Other apps reach Just Talk only through the exported M3 entries ([`automation-api.md`](automation-api.md)).

## 7. Start-up and memory

**App process start**, whichever component caused it:

1. Build the object graph lazily; load no model and open no connection.
2. Open the database off the main thread. The Bead is not shown until settings are loaded, so it never appears in the wrong place or in a hidden app.
3. Scan the journal for unfinished sessions, and only then run retention clean-up, so that nothing is deleted unrecognised.
4. Record "service connected" for Health.

After a reboot nothing runs before the first unlock, when the app's storage opens. JT-REL-10 relies on Android binding enabled services then **[spike S4]**; no boot receiver is declared (research 08 §9).

**Engine lifetime.** Exact rules and per-phone thresholds are in [`speech-pipeline.md`](speech-pipeline.md).

| Event | Action |
|---|---|
| A field gains focus and a surface is showing | Bind the engine process and load the starter model. Load the default model with it in apps where the user dictated recently; elsewhere it loads at the press (JT-CAP-01). T12 decides whether this holds **[spike S15]** |
| Field is masked, hidden by a rule, or loading on focus is switched off | Load nothing |
| Press while the model is still loading | Record at once; audio waits in the journal; loading hides behind speech. The Bead shows Listening, because audio is coming in |
| Session ends | Keep models loaded |
| Idle for 5 minutes † (`engines.unload_after_idle`) | Release models, unbind; Android may end the process |
| Android reports memory pressure between sessions | Release the final engine first, then the live engine |
| Bank mode, Pause, or the service is switched off | Release and unbind at once, unless the keyboard is using the engine |

- The first load of the large model took 4–7 s on one mid-range phone (research 09 §2.2) **[spike S5]**. T4 is measured with the model loaded, so the first dictation in an app the user rarely uses is reported apart (brief §2.1); [`speech-pipeline.md`](speech-pipeline.md) §4.5 says when the starter model answers instead.
- Where a phone cannot hold a live engine beside the large model **[spike S5]**, one engine does both jobs.
- **Idle cost (JT-REL-11).** With no field focused, the app process does nothing but receive the few event types in JT-PRIV-10. Between sessions there is no polling, wake lock or foreground service (JT-REL-03), and with nothing of ours on screen no timer except two one-shot ones: the engine unload above and the end of a timed Hide. What is on screen has its own short ones, such as the one idle delay, 4 s †, after which the Bead takes its idle opacity and "When idle" shrinks it or folds it to the tab, if the user chose that (brief §6.2).

## 8. State: who owns it and where it lives

| State | Owner | Where | Survives a kill | In Android backup |
|---|---|---|---|---|
| Session state, target binding, frozen settings | `:core:session` | Memory; each change also appended to the journal | Through the journal | No |
| Text around the caret, selected text that was replaced | `:core:insert` | Memory, held for Undo until the next dictation with an outcome at the latest | No, by design | No |
| Journal: audio, segments, original, final text, "send issued" | `:core:journal` | One encrypted append-only file per session | Yes, to within the last second | No |
| History audio | `:core:data` | Encrypted files. The journal file is moved, not copied | Yes | Opt-in |
| History text, Receipts, Notes | `:core:data` | Encrypted database | Yes | Opt-in |
| Setting values at every level, the user's own Modes, App Rules, Words, skins, bindings | `:core:settings` through `:core:data` | Encrypted database, the source of truth | Yes | Yes (JT-SYNC-01), except "I rely on voice input" (D12) |
| Restore points, Access log, egress records, learned-rule counters, insertion profiles, Stats, Health totals | `:core:data` | Encrypted database | Yes | No |
| Operational facts: first-run stage, last service connect and disconnect, when the app process last started (safe start, JT-REL-10), Bead wanted or not, Bank mode on, installed models, self-test results | Their modules | DataStore | Yes | No |
| Provider keys, webhook secrets, a pack publisher's signing key (M3) | `:core:secrets` | Encrypted values, key held by the Android Keystore | Yes | Never |
| Speech and language models | `:engine:models` | App files, one folder per model and hash, not encrypted | Yes | No |
| Built-in Modes, compatibility pack, licence register, kinds of app, strict finance apps | Read-only assets | In the app package | — | — |

Rules:

- **Database or DataStore.** If a person can change it in Settings, or it came from them, it is in the database. DataStore holds only facts the code records about itself, never user content, and can be read without opening the database, as the tile must to say why the Bead is off. For the same reason it holds one answer from the user, "I don't need the Bead" ([`reliability-health.md`](reliability-health.md) §3.3).
- **One writer.** Only the app process opens the database, DataStore and journal.
- **The journal is a file, not a table,** so the press never waits for a database to open. At the end the History row is committed first, then the file is moved; the session id makes a repeat harmless.
- **The "send issued" mark is written before the commit.** After a kill, a record with the mark becomes *Check it* and one without becomes *Kept*, so recovery never writes twice.
- **"Keep nothing"** deletes the journal file when its result is dismissed or the next dictation starts, or at once on Cancel and when nobody spoke or no words were found, and writes no History row. Words recovered after a kill are offered once first (JT-CAP-03, JT-CAP-09).
- **Backup carries an export, not the database file,** because a database sealed with a key from the old phone's Keystore is not expected to open on a new one **[not established]**.

## 9. Errors and typed results

1. Nothing throws across a module or process boundary. A boundary returns `Res`, `InsertionReport` or `HealthResult`. Coroutine cancellation is the only exception that passes through.
2. Every `Failure` names a party, and the message shown says who is responsible (brief §10.5).
3. A failure after the first audio frame never discards audio. The session ends as *Problem* or *Kept*, with its record intact.
4. "Cannot tell" is a value of its own (`CheckIt`, `Unknown`). It is never rounded up to success or down to failure.
5. Diagnostics carry failure codes, rungs, evidence and timings, never text or audio, unless the user adds one dictation by hand (JT-PRIV-05).

| Failure | Found by | What happens | Ends as |
|---|---|---|---|
| Microphone permission missing | Session start | Needs you with another way in (JT-CAP-08) | Problem |
| Android refuses to start the microphone from the Bead | Session start | The Bead opens a small capture screen straight away, the first time too, and Health names the phone (brief §13) | Normal, or "Insert here?", because focus left the text box |
| Microphone blocked or silenced | Recording callback **[vendor]** (research 08 §4.3) and signal level | "No sound from the microphone", reason named | Session continues or Problem |
| The microphone in use disappears | Audio device change **[spike S3]** | Recording moves to the phone's microphone and the pill says so; nothing already said is lost (JT-CAP-06) | Session continues |
| Storage low | Journal | Stop, keep, say so (JT-CAP-04) | Whatever the captured part produces |
| No engine that may run covers the language | Registry | Needs you, opens Engines; audio kept, with Try again. A below-bar model on the phone runs only if the user allows it, and its text is marked (JT-ENG-02) | Problem |
| Engine process lost or hung | Engine client | One replay, then stop (§6) | Normal, or Problem |
| Provider refuses the key, no connection in 3 s, no answer in 15 s (adjustable) | `:engine:remote` | Next engine in the chain, at last the on-device result; Receipt says so (JT-ENG-02) | Normal, or Problem with Try again where no engine on the phone covers the language |
| A provider key is absent (new phone, restored backup) | `:core:secrets` | As above, but the message is its own: "Add your {provider} key", with **Add key** | Normal, or Problem with Try again where no engine on the phone covers the language |
| Rewrite not back in 1.5 s on the phone, or 3 s with a key (adjustable) | Session | The Tidy text goes in. A late Rewrite waits in History and is never swapped in by itself (JT-ENG-02) | Normal |
| Model output rejected | Guard | Faithful: Tidy text, Receipt marked. Transform: never falls back silently (brief §7.3); [`text-pipeline.md`](text-pipeline.md) §10.2 | Normal, or Kept with the reason |
| A text stage fails | Stage runner | Skip that stage, mark the Receipt. A broken Guard counts as a rejection | Normal |
| Field gone, or known not to accept text | Inserter | Text kept | Kept |
| An App Rule hides the Bead in the app in front | Session, before the inserter | Nothing read or typed there; Copy, with the reason (brief §6.4) | Kept |
| Sent, no proof within 1 s | Judge | No second write | Check it |
| Database unavailable | `:core:data` | Dictation still works from the journal; History catches up later | Normal |

## 10. Editions and builds

| | Main edition (`play`) | Offline edition (`offline`; M3, D9) |
|---|---|---|
| Listing and application id | Main listing | Second listing, its own id |
| Internet permission | Yes | **None.** The build fails if the merged manifest contains it |
| `:core:net`, `:engine:remote`, `:engine:platform` | Present | Not compiled in (§3) |
| Remote engines, webhook target, team pack addresses | By milestone | Absent, not greyed out |
| Models | Starter in the app; others from Google Play's asset delivery, with a public mirror as second source; resumable, hash-pinned (JT-ENG-03) | Starter in the app; others by store asset pack or file import **[spike L4]** |
| Phone's recogniser | If L6 passes; not while "offline only" is on | Absent, because another app does the work |
| Price | Free, with Pro through Google Play billing | Free. The Pro tools are left out if a purchase cannot work without the internet permission (D9) |
| Android's backup | On, with an opt-out | Starts off |
| Everything else | Same code | Same code |

- **M1a contains no accessibility service.** `:surface:bead` brings its own manifest entry and is left out of the closed-test artefact until the Play pre-flight passes (brief §16).
- **Android 10–12 get the same package.** The accessibility service is disabled there by a version-qualified resource, so it is not listed in the phone's settings **[not established]** (§14).
- **Debug builds only:** the insertion rig, strict thread checks, fault injection. A release build that contains `:tools:*` fails.
- **Speech library.** Built from source with speech recognition only, one row per linked component in [`licence-register.md`](licence-register.md). Native code ships in the app and is never downloaded; only model weights are (research 08 §8). Every 64-bit native library in the package must support 16 KB memory pages, a condition of Google Play **[vendor]**; a build check covers all of them ([`test-strategy.md`](test-strategy.md) §3.9).

## 11. Android versions

**Minimum: Android 10 (API 29)** for the app, **Android 13 (API 33)** for the Bead (D6). **Compile against API 37.** **Target:** 36 for M1a, then 37 once two spikes pass (brief §13): S3 must show microphone start and earcons working at that target, and L3 that our screens resize freely, because 37 removes the large-screen opt-out **[vendor]**. The local-network permission that 37 brings must be handled first ([`android-integration.md`](android-integration.md) §9). Never below 30: only the volume-key form of the accessibility shortcut would then still bring Just Talk back from Bank mode **[source]** (research 11 §5). Google Play's required target level is **[not established]**.

| Capability or limit | 10–12 | 13 | 14 | 15 | 16 | 17 | Standing |
|---|---|---|---|---|---|---|---|
| Just Talk keyboard, tile, share, selection action | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | Brief §5 |
| Accessibility input connection, so Bead and rung 2 | — | ✔ | ✔ | ✔ | ✔ | ? | [source] to 16. On 17 only other projects' issue reports, with some failures (research 14 §3), S2 |
| Phone's recogniser takes our recording | — | ? | ? | ? | ? | ? | Interface [source]; behaviour L6 |
| Microphone service needs a declared type and while-in-use access | — | — | ✔ | ✔ | ✔ | ✔ | [vendor]; from the Bead, S3 |
| Views marked data-sensitive are hidden from our service | — | — | ✔ | ✔ | ✔ | ✔ | [source] |
| Our text surfaces are blanked in screen shares (not in screenshots or on a mirrored display) | — | — | — | ? | ? | ? | Interface [source]; effect S12 |
| Live update | — | — | — | — | ✔ | ✔ | [vendor] |
| Advanced Protection blocks our service and removes its grant | — | — | — | — | — | ✔ | [vendor], excerpt; seen behind a flag in one Android 17-based source (research 11 §5) |
| Audio focus needs a foreground service | — | — | — | ✔ | ✔ | ✔ | [vendor] |
| Every sound needs one too; app memory limiter | — | — | — | — | — | ✔ | [vendor] |

Only rows that change what a module does are listed; the full matrix is in [`android-integration.md`](android-integration.md) §12. Both draw on research 08 §11. Code asks a capability object ("can commit through accessibility"), never a version number, so that a spike result changes one file. Testers install from Play tracks, because file installs meet extra blocks from Android 13 **[source]** (research 08 §6.2).

## 12. Technology choices

The records are in [`adr/`](adr/). "To write" means no record exists yet; it takes the next free number.

| Choice | Reason | ADR |
|---|---|---|
| Kotlin, Compose with Material 3 Expressive, multi-module Gradle | Named in the brief. Expressive theming and components are stable in Compose Material 3 1.5.0; its shape library is still experimental and stays behind `:core:design` (research 10 §B.2) | To write |
| Accessibility overlay, no "display over other apps" | One grant fewer, sits above the keyboard, not hidden by system dialogs **[source]** (research 08 §3.1) | [0001](adr/0001-accessibility-overlay-not-system-alert-window.md) |
| Minimum 10, Bead 13 | D6 | [0002](adr/0002-bead-requires-android-13.md) |
| Commit through the accessibility connection | The channel keyboards use; no clipboard | [0003](adr/0003-insert-through-the-accessibility-input-connection.md) |
| Three outcomes; one unconfirmed write | The commit reports nothing back | [0004](adr/0004-three-insertion-outcomes.md) |
| Journal as an append-only encrypted file | The press must not wait for a database | [0005](adr/0005-record-first-journal.md) |
| Two processes | A model crash must not take the Bead down (§2) | [0006](adr/0006-engines-in-a-separate-process.md) |
| On-device engines by default, the user's own keys as the upgrade | No server, no account; T1 | [0007](adr/0007-on-device-by-default-with-user-keys.md) |
| Text stages over tokens and recorded edits; Tidy as typed operations; language models only behind the Guard | "Tidy cannot write a word" becomes checkable | [0008](adr/0008-tidy-is-rules-and-cannot-add-words.md) |
| Settings declared once | Screens, search, reset, export and automation come from one list | [0009](adr/0009-settings-registry-as-single-source.md) |
| One hue, driven by the recorder | The colour cannot disagree with the microphone | [0010](adr/0010-one-hue-means-microphone-open.md) |
| Accessibility shortcut reserved for on and off; target API never below 30 | The way back from Bank mode (D20, §11) | [0011](adr/0011-bank-mode-owns-the-accessibility-shortcut.md) |
| Service promotes itself to a microphone foreground service | Honest notification; meets Android 17's audio rules as documented; one shipping precedent; S3 decides | [0012](adr/0012-microphone-service-inside-the-accessibility-service.md) |
| sherpa-onnx, speech-only build, on the processor | One Apache-2.0 runtime for recognition, speech detection and punctuation (research 09 §2.1); no per-chip builds | [0013](adr/0013-sherpa-onnx-speech-only-runtime.md) |
| Room, encrypted, as the only source of truth; DataStore for operational facts | One place to back up, reset and export | To write |
| AIDL with acknowledged frames; no shared memory | One mechanism for live speech, replay and files | To write |
| One network module; two editions from one code base | The offline edition (D9) and the Receipt both depend on it | [0014](adr/0014-two-editions-one-network-module.md) |
| Written from scratch; Apache and MIT projects studied, not forked | D10 | [0015](adr/0015-written-from-scratch-not-forked.md) |

**Not chosen yet.** The encryption layer under Room (the research covers none: licence, cold-open time and support for 16 KB memory pages must be checked), and the on-device language runtime (S6 and the Rewrite beta). The default speech model is provisional until its licence is proven at the source (brief §14).

## 13. Deliberately not built

| Not built | Why |
|---|---|
| A server, an account, an analytics library | Brief §10.1. D4 may add a relay |
| A permanent foreground service, or a watchdog that restarts the service | JT-REL-03. No app can switch its own service on **[source]** (research 11 §5) |
| A subscription to "window content changed" | It slows typing (JT-PRIV-10) |
| Key events in the default ladder; set-text into a non-empty field | No evidence of benefit; overwrites drafts (brief §7.4) |
| The accessibility button as a trigger | It would cost Bank mode its way back |
| Rewrite on the phone's built-in language model (Gemini Nano) | Not part of the plan (brief §7.2): refused when another app is on top [vendor], and seen refused from a keyboard on one phone (research 15 §3.7) |
| Phone-specific neural accelerators in M1 | They need a model compiled per chip family; the processor is the baseline (research 09 §2.4) |
| Downloadable engine code or plug-ins | Only weights are downloaded (§10) |
| A third process for provider clients | Little gain in reliability; the network module already isolates egress. Isolating model files the user brings is still open ([`data-privacy-security.md`](data-privacy-security.md) §14) |
| A typing keyboard | D17 |

## 14. Assumptions to prove

The design leans on these. Each has an owner.

| Assumption | If false | Owner |
|---|---|---|
| The service can promote itself and record from an overlay touch, Android 13–17, main makers | The small capture screen of §9 on that phone, or a transparent start where S3 clears one | S3 |
| The commit reaches the most-used apps with usable proof | More *Check it*; more apps show *will be kept* | S2 |
| Tail-only decoding meets T4 on the mid-range phone | T4 is reset, or the smaller model becomes the default there | S5 |
| Killing the engine process leaves the app process and the overlay untouched on every maker | ADR 0006 is reopened | S5, with S4's phones |
| App and engine together stay under Android 17's memory limit for an app that is not visible. One reading is a limit per process **[source]** (17-based tree); the other is one limit for all processes of the app **[vendor]**. We design for the stricter one, and a foreground service counts as not visible **[source]** | The split does not protect the Bead from the limiter, only from crashes; ADR 0006 is reopened | S5, which records the limit, which process was killed and when, and whether weights mapped from a file count |
| Android does not kill the bound engine process first during a session | Give it foreground state for the session | S5 |
| The frame size and window of §6 suit Binder | Change two constants, or move audio to shared memory | S5 |
| Both processes can use the same Keystore key | Keys are unwrapped in the app process and passed for one call | Build task ([`data-privacy-security.md`](data-privacy-security.md) §14) |
| The version-qualified resource hides the service on Android 10–12 | It stays listed and explains itself | S1 |
| A database key does not transfer to a new phone | Backup could be simpler; the export still works | Data document |

### Architecture checks

| # | Check | How |
|---|---|---|
| ARC-1 | The dependency rules of §3 hold | Build check on every change |
| ARC-2 | No file, database, node or connection read on the app's main thread | Strict thread checks in debug, run over the insertion rig |
| ARC-3 | Killing the engine process once at a random moment in each of 100 dictations leaves the Bead on screen, and every session ends with its text or its audio in History | Fault injection (T2) |
| ARC-4 | Killing the app process between "send issued" and the verdict never yields a second write | Fault injection |
| ARC-5 | No write is sent before its text and the "send issued" mark are flushed to the journal | Order assertion in the inserter's tests |
| ARC-6 | With no key set up, a network capture during dictation shows no traffic from Just Talk (Android's own backup and Google Play's traffic are counted apart, as in T1); with "offline only" on, `:core:net` refuses every call | T1, unit test |
| ARC-7 | The offline package has no internet permission and no HTTP library | Static check of the artefact |
| ARC-8 | An event storm with no field focused causes no node read and no database write | Event replay in a test |
| ARC-9 | Each latency step of §5.2 is recorded without content and reported per release | `:tools:bench` |
| ARC-10 | A second `start` during a session returns `Busy` from every surface, except the M2 start of §5.3; with one result waiting, that returns `Busy` too | Coordinator test |

## 15. Open questions for the brief

None at revision 4.
