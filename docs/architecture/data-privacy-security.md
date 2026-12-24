# Data, privacy and security

**Status:** draft for review, follows brief revision 4. Nothing here has been built or tested on a device.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4 (§9, §10.1, §10.6, §11.4, §11.5, §13). Where the two disagree, the brief wins.
**Read this if you are…** storing, reading or sending anything of the user's, adding a dependency, or preparing the disclosure or the Play forms.

| Mark | Meaning |
|---|---|
| **[source]** | Verified at source: the research read the platform code. |
| **[vendor]** | Vendor documentation, some of it seen only as excerpts. |
| **[reported]** | A third party's report. |
| **[spike]** | To prove. S and L numbers are spikes in [`../product/roadmap.md`](../product/roadmap.md). |
| **[not established]** | The research has no answer; collected in §14. |
| **†** | A value proposed here. |

"R08 §2.4" is research 08 §2.4. D numbers are decisions in brief §17. Rows here are numbered U (use of accessibility), X (exit from the phone) and TH (threat).

## 1. Two gates

Brief §10.1 rests on two pieces of code. Nothing of ours may bypass them.

```mermaid
flowchart LR
    OTHER["Other apps' text boxes"] -->|"class + reason"| RG["Read gate"]
    RG --> CORE["Session, text stages, inserter"]
    RG --> AL[("Access log")]
    MIC["Microphone"] --> J[("Journal, encrypted")] --> CORE
    CORE --> DB[("Database, encrypted")]
    CORE -->|"typed request"| NG["Network gate, :core:net"]
    NG --> EG[("Egress ledger")]
    NG -.->|"only what §8 lists"| OUT["Outside"]
    AL --> R["Receipt"]
    EG --> R
```

| Gate | Rule | How it is enforced |
|---|---|---|
| **Read gate** (`ReadGate`) | The only code that may read another app's nodes or an input connection. Each call names a class and a reason. The gate refuses while Pause is on, in a masked box or hidden app (once it knows that it is one), or when a setting denies the class. The hidden-app rule binds the accessibility service only. It trims to the bound in §6 and logs before it returns. | Port in `:core:contract`, implemented by the Bead and the keyboard. The build fails on a read outside it. |
| **Network gate** (`:core:net`) | The only code of ours that may open a connection. It checks "offline only", the destination and the kind of content, and counts the bytes of each request body. | The module rules of [`overview.md`](overview.md) §3; a network capture on every release (§8). |

- **JT-PRIV-11/1 Content carries its origin:** dictation, Words, or Context read from the screen. The request builder refuses Context for a remote engine unless sharing is on for that app, so a name read under *Names on this phone* cannot leave as a spelling hint. It can still leave inside the text, if you said it. One exception: choosing Edit, Ask or Apply a Mode on a selection is consent to send that selection, unless "offline only", an App Rule or managed configuration forbids it (JT-EDIT-04).
- **JT-PRIV-11/2 Google Play is the one door beside the gate.** It fetches model packs and handles purchases for us, through client libraries on the named exception list (brief §14). Our calls to it obey "offline only" and get a ledger line saying what was asked, without a byte count. So does each use of the phone's recogniser (X6), which is another app.

## 2. Data inventory

Everything is in app-private storage. "App" means code running as Just Talk; "you" means whoever holds the unlocked phone. ‡: behind the lock when it is on (JT-PRIV-06/9).

| Data | Where | Encrypted | Kept by default | Who can read it |
|---|---|---|---|---|
| Audio being recorded | Journal folder, one per session | Yes, one key per session | Until the session closes; the file then becomes the History audio | App |
| History audio | Files; one row per stretch | Yes, one key per recording | 7 days, inside a 1,000 MB † budget (100–20,000 †); a week at half an hour a day is about 400 MB raw | App, you ‡ |
| Original, result, edits, doubtful words | Database | Yes | Until deleted | App, you ‡ |
| Cancelled sessions; the audio of a session without an outcome (no words found, nobody spoke, or nothing left to insert; brief §6.3); deleted dictations and notes (*Recently deleted*, §11) | As above | Yes | 24 hours († for a session without an outcome) | App, you ‡ |
| Receipts and exact text requests | Database | Yes | With their dictation | App, you ‡ |
| Access log, egress ledger (no words) | Database | Yes | 30 days (7–90 †) | App, you ‡ |
| Notes | Database | Yes | Until deleted. The managed key *Notes off* (M3) hides them and keeps them for export | App, you ‡ |
| Words, snippets, Modes, App Rules, skins, bindings, settings, restore points | Database | Yes | Until changed; last ten restore points | App, you |
| Insertion profiles, learned-rule counters, Health totals | Database | Yes | Profiles until reset; counters 30 days without a repeat; Health 90 days † | App, you |
| Stats | Database | Yes | 13 months † | App, you; by app ‡ |
| Pro state; the "I rely on voice input" switch | Database | Yes | Until changed. The switch never leaves this phone in any file (D12) | App, you |
| Provider keys, webhook secrets, team pack signing key (M3), hosted credit key (D4) | Secrets file | Yes, by a Keystore key | Until removed | App, at the moment of use. You see the last four characters † |
| Text read from other apps | Memory (§6.1). Stored only where you act on it: Context you send, a selection you edit, a word proposal | Yes, where stored | As its dictation or proposal | App, you ‡ |
| Models | App files | No; hash-pinned | Until removed | App |
| Which apps on our list of finance apps are installed | Memory, checked when needed | – | Not stored, never sent | App |
| Operational facts (first-run stage; Bank mode; service connects and stops, [`reliability-health.md`](reliability-health.md) §3.3) | DataStore | No; contains no user content | Until deleted; last 20 stops | App, you |

**Rules**

- **JT-PRIV-06/1 Expiry without a timer.** Nothing wakes the phone to delete. Expired items are hidden at once and removed at process start, session end and the first text box of each day †. If Just Talk never runs again, the encrypted files stay until it is uninstalled. The retention page and the privacy policy say so: "Deleted on that date, or the next time Just Talk runs after it."
- **JT-PRIV-06/2 Budget.** Over budget, the oldest audio goes first; text is never dropped. A recording with no text shows its deletion date.
- **JT-PRIV-06/3 "Keep nothing".** No History row, audio file or stored Receipt. The journal still protects the session while it runs. It goes, with the Receipt, when the result is dismissed or the next dictation starts, or at once on Cancel; words recovered after a kill are offered once first (JT-CAP-03). A session in which no words were found or nobody spoke keeps no audio, and *Try again* is not offered. The Access log and egress ledger keep their lines, because they hold no words, and the Access log says so. Stats still count, but under "Other", without the app's name. Boxes that ask keyboards not to learn, and banking, payment and password-manager apps (§7), work this way by default, and an App Rule can say the same for any app ("Do not keep History here"). From these boxes and apps no hook, output target or automation event gets text either ([`automation-api.md`](automation-api.md) §4).
- **JT-PRIV-06/4 Temporary files.** A file made for the share sheet is removed after one hour † or at the next start.
- **JT-PRIV-06/9 The lock (M2).** Off by default. When on, opening or exporting † History, Notes, the Access log or Stats by app asks for the phone's own fingerprint, face or PIN check, and Home lists the latest dictations without their words †. It never blocks a dictation, its Undo or a *Kept* card, and *Insert last* and *Copy last* still work for the latest dictation on an unlocked phone. Switching it off asks for the same check. It guards screens; it is not a second key.

Encryption protects files copied off the phone. It does not protect against someone using the unlocked phone, or a rooted phone while Just Talk runs.

## 3. Database

Room, opened only by the app process. Ids are random; times are UTC milliseconds. `→` is a reference. The encryption layer is not chosen (§14).

| Table | Columns | Deleted with |
|---|---|---|
| `sessions` | id · started_at · ended_at · tz_offset · surface · trigger · caller → `automation_callers` · app_pkg · box_kind · mode_id · mode_version · languages · speech_ms · word_count · outcome (empty for a session without one, §2) · cause · failure_code · recovered · current_version · text_expires_at · audio_expires_at · deleted_at | Text expiry, or Delete (§11) |
| `audio_segments` | id · session → · seq · file · start_ms · length_ms · codec · bytes · wrapped_key · state (present, expired, deleted) | Audio expiry or Delete (the row stays, without file and key) |
| `transcripts` | id · session → · version · cause (dictation, other Mode, late Rewrite, fix, edit, recovery) · mode_id · mode_version · original · result · rejected (a result the Guard refused) · tokens · edits · rules_version · engine_ids · created_at | Session |
| `spans` | id · transcript → · start · end (UTF-16) · start_ms · end_ms · kind (doubtful, removed, replaced, marked number or name) · alternatives · confidence · resolved_by | Session |
| `outcomes` | id · session → · version · at · verdict · cause · rung · proof (event, node, or caret on the keyboard) · altered · clipboard_used · ms_to_verdict · attempts · badge_shown · undo (none, done, refused and why) | Session |
| `receipts` | session → · version · sealed_at · complete · body (§5) | Session |
| `sent_payloads` | id · session → · version · request_no · host · body (text) · audio_from_ms · audio_to_ms · encoding · sha256 | Session |
| `egress` | id · at · session (nullable) · requester · host · purpose · kind (audio, text, context, words, file, purchase) · bytes_out · bytes_in (both empty for Google Play and the phone's recogniser) · result | Own retention; `session` is blanked when the dictation goes |
| `access_log` | §6 | Own retention |
| `words` | id · set → · kind (term, replacement, pattern, instruction) · heard · written · language · pinned · scope · origin · uses · last_used_day | User |
| `word_proposals` | id · heard · written · scope · seen · state · created_at | Answer, or 30 days † |
| `snippets` | id · set → · cue · expansion · format · scope · origin | User |
| `item_sets` | id · kind (words, snippets) · name · origin · pack → | User |
| `modes` | id · name · glyph · version · origin · based_on · pinned · notes · body (setting values) · pack → | User. Built-in Modes ship in the app and are not rows |
| `rules` | id · name · enabled · origin · match · app_pkg · mode → · overrides · reason · last_matched_day · pack → | User |
| `items` | id · kind (skin, bindings, template) · name · version · body · origin · pack → | User |
| `packs` | id · name · version · imported_at · publisher, public key and address (team packs, M3) | User |
| `output_targets` (M3) | id · mode → · kind (hook, file, app, webhook) · place · template · secret_ref · confirmed_at | User, or its Mode |
| `settings` | setting_id · value · changed_at · changed_by (user, preset, import, automation, managed) | Reset |
| `restore_points` | id · at · cause · body | Eleventh drops the oldest |
| `engines` | id · role · provider · address · model · secret_ref · local_http · policy_read_on | User |
| `insertion_profiles` | app_pkg · box_kind · editor · start_rung · judge · count_rule · second_write · line_breaks · tallies · seen_versions · last_used_day · source | "Reset what Just Talk learned" |
| `counters` | app_pkg · action · key · count (0–3) · last_dates · answer · answered_at | Switching the feature off |
| `stats_daily` | day · app_pkg (empty, shown as "Other", for what JT-PRIV-06/3 keeps out of History) · mode_id · engine_id · dictations · words · speech_ms · outcome counts · undo_count · original_count | 13 months †, or Stats switched off or wiped |
| `health_daily` | day · app_pkg (nullable) · measure (outcomes, time to confirm, losses, microphone and model minutes, processor time) · key · value | 90 days †, or cleared |
| `notes`, `note_versions` | id · title · body · pinned · session (nullable) · created_at · updated_at · deleted_at | Delete (§11) |
| `automation_callers` (M3) | id · package · signing_digest · key_hash · control · read_text · change_settings (each with its date) · all_events · remote_engines · last_call_at | Revoke, or Delete everything |

```mermaid
erDiagram
    sessions ||--o{ audio_segments : "recorded as"
    sessions ||--o{ transcripts : "has versions"
    transcripts ||--o{ spans : marks
    sessions ||--o{ outcomes : "ended as"
    sessions ||--|{ receipts : "explained by"
    sessions |o--o{ egress : caused
    sessions ||--o{ sent_payloads : sent
    sessions |o--o{ access_log : "read for"
    automation_callers |o--o{ sessions : started
    automation_callers |o--o{ access_log : "logged as"
    modes |o--o{ rules : "chosen by"
    modes |o--o{ sessions : "ran with"
    modes ||--o{ output_targets : "delivers to"
    packs |o--o{ item_sets : brought
    packs |o--o{ modes : brought
    packs |o--o{ rules : brought
    item_sets ||--o{ words : holds
    item_sets ||--o{ snippets : holds
    sessions |o--o{ notes : "saved to"
```

- `sessions.mode_id` is a value, not an enforced reference: the Mode may since be gone. The Receipt keeps the resolved settings.
- `sent_payloads` does not point at `egress`, whose lines expire on their own.
- Search runs inside the encrypted database; there is no plain-text index.
- A database that cannot be opened: [`overview.md`](overview.md) §9.

## 4. Keys

| Key | Held | Protects | Destroyed by |
|---|---|---|---|
| **Store key** | Android Keystore, no user prompt | Wraps the database key | Delete everything |
| **Audio key** | Android Keystore, no user prompt | Wraps recording keys | Delete everything. "Delete all History" starts a new key once no session is running; the old one goes when the last recording it wraps does |
| **Secrets key** | Android Keystore, no user prompt | Encrypts provider keys, webhook secrets, the pack signing key, the credit key and a scheduled export's passphrase | Delete everything |
| **Database key** | Random 256-bit, stored wrapped, in memory while the database is open | The database | With the store key |
| **Recording key** | Random 256-bit per recording, wrapped in the journal's `head`, then in `audio_segments` | One recording (format in [`speech-pipeline.md`](speech-pipeline.md) §3) | Deleting the recording |
| **Export key** | Derived from the passphrase, never stored | One export file | — |
| **Pack signing key** (M3) | Ed25519, made on the publisher's phone, in the secrets file | Proves that a team pack update comes from the same publisher (§9) | Delete everything |

1. AES-256-GCM wherever Just Talk chooses the cipher; no nonce is reused under one key.
2. No user prompt, because a dictation must be saved without one.
3. The engine process receives a provider id and unwraps the key at the moment of use. It never holds the database key.
4. **If the Keystore refuses,** dictation goes on with a journal key held only in memory, so a process kill would lose that session, and Health says so. Nothing is written unencrypted instead.
5. A provider key is sent only to the host it was saved for. Redirects to another host are refused.

## 5. The Receipt (JT-PRIV-03)

One per dictation from M1b, one version per re-run. It holds facts, counts and codes; the words live in `transcripts` and `sent_payloads`.

| Field | Content | Supplied by |
|---|---|---|
| Identity | Time, surface, what started it, app, kind of text box, Mode and version | Session |
| Speech engine | Each engine that ran: name, version, whose result was used, why others were not | Engine client |
| Where audio went | On this phone · Sent to ‹provider› (host, seconds, bytes) · Handled by ‹name›, with what Just Talk itself kept | Egress ledger; for the phone's recogniser, the adapter |
| Where text went | The same, per request, with each block's name and length | Egress ledger |
| Text stages | The list in [`text-pipeline.md`](text-pipeline.md) §15 | Text stages |
| What was read | Class, reason, number of reads, characters, and whether any of it left the phone | Read gate |
| How it was typed in | Rung, proof, outcome, cause, clipboard used, altered | Inserter |
| Also sent to | Output targets, hooks and calling apps that received text | Automation |
| Kept until | Audio date, text date | Computed when shown |
| Why these settings | Setting, value, level, source ([`../product/modes-and-customization.md`](../product/modes-and-customization.md) §7.4) | Settings registry |
| What was sent | Exact text requests, with the key masked. For audio: time range, encoding, hash and the spelling hints sent with it, playable while the recording exists | `sent_payloads` |

- **JT-PRIV-03/1 Written by witnesses.** The gate, never an engine, describes network use.
- **JT-PRIV-03/2 "On this phone" is earned.** It is shown only if the ledger has no line for the session, the phone's recogniser was not called, no target, hook or calling app received text, and `complete` is true. If the app died mid-session, unknown fields read "Not recorded", never "Nothing".
- **JT-PRIV-03/3 Sealed, then amended.** A Receipt is sealed at the verdict. Undo, *Insert again*, a fix, a re-run or a late Rewrite (JT-ENG-02) adds a dated line; nothing is rewritten.
- **JT-PRIV-03/4 The daily and weekly figures** are computed from `egress`, not from Receipts, so deleting a dictation cannot turn "1 sent" into "nothing". With nothing sent, the line reads "Just Talk has sent nothing off this phone today" (or "this week"). A fixed line under it names what the gate cannot see: "Not counted: Android's backup (‹on or off›, from its switch, X8) and Google Play". If the phone's recogniser ran in that time, "Your phone's own recogniser was used ‹n› times; where that audio went is not known" takes the place of the "nothing" line. Downloads and purchases are listed below.

## 6. The Access log (JT-PRIV-04)

Written from the first Bead (M1b), as a plain list; search, filters and export of the log itself come in M2. In M1a there is no log yet, and the keyboard's reads around the caret are described when it is set up (`disc.kbd`).

### 6.1 Read classes and bounds

| Class | Reads | Bound | Held |
|---|---|---|---|
| **Placement** | Which app and window, the box's kind and position, the caret line's position, the keyboard's bounds | No text. Android can hand over the box's text along with these; the gate drops it unread | While the box is active |
| **Landing check** | Text around the caret, for spacing, capitals, confirming that text arrived, and proving a box unchanged before Undo and before *Kept*; the selection a dictation replaces; a look at the whole box in the cases listed below | Up to 40 characters each side of the caret, text Just Talk has just typed included. Undo, Original, Try another Mode and a fix first read back all of the text Just Talk typed, and nothing else beyond the 40. Selection up to 10,000 † ([`insertion-engine.md`](insertion-engine.md) §7.1) | Memory: characters until the verdict and Undo no longer need them, a selection until the next dictation with an outcome |
| **Context** | Text or names near the box; the kind of app, when a language model is told it; text for a template's Context placeholders, or before the cursor for a Custom Mode where you switch that on; a selection handed to Edit by voice, Ask or Apply a Mode; the page address for website rules; the clipboard, when a snippet of yours asks (keyboard and app only) | Names: 200 nodes and 2,000 characters †. Template text: 500 characters each side (0–2,000) †, per Mode. Website: host only | Memory, until the dictation ends |
| **Learning window** | The inserted text, to see whether you corrected a word or removed the final full stop (JT-MODE-08) | One read †, at the end of a window of at most 30 s, marked on the Bead. It ends without a read if focus moves, the text is sent, Pause starts or a new dictation begins | Only a proposal of at most four words, or a count |

A look hands Just Talk the **whole** text of the box; the gate keeps the bound and drops the rest at once. A look is taken once for a write if the app gives no sign that the text arrived; once before set-text, to prove the box empty, and always once after it; and once for *Insert again*. If an earlier write in the same dictation was looked at, that look serves as the one before set-text. The disclosure says what a look hands over (`disc.acc.use.4`).

Knowing which app is in front is Placement, not Context, so rules for an app or kind of app, and their offers, work with Context off.

### 6.2 Entry

| Field | Example | Note |
|---|---|---|
| `at` | 2027-03-02T14:02:11+01:00 | Exact, never relative |
| `kind` | `read` · `grant` · `call` · `armed` | `armed`: from–to, for an always-listening feature (D15) |
| `app_pkg`, `box_kind` | A messaging app, `message` | Never a window title, address or name |
| `class`, `reasons` | `landing`; `spacing`, `look` | Closed lists, below |
| `reads`, `chars` | 2, 118 | Counts of what was kept, never text |
| `surface`, `session`, `caller` | Bead, a session id, none | Session is blanked when the dictation goes |
| `left_phone_to` | none | A host, for shared Context |

**Reasons.** Placement: `bead` · `keyboard`. Landing check: `spacing` · `confirm` (text arrived, or the box is unchanged before *Kept*) · `look` (Android handed over the whole box) · `undo` (nothing changed, with the text Just Talk typed read back) · `replace` · `live_typing`. Context: `names` · `app_kind` · `template` · `selection` · `website` · `clipboard`. Learning window: `correction`.

**What makes an entry**

1. Placement: one per editing session in which the Bead or the Just Talk keyboard was available.
2. Landing check: one per insertion, Undo or replacement, with the number of reads.
3. Context: one per dictation or edit and reason, or per website check.
4. Learning window: one per window, even if nothing was proposed.
5. Automation (M3): one per grant given or withdrawn, and one per call; repeats of a refused call share a row. An app that uses Just Talk as its speech recogniser (JT-SRF-09) gets one per use.

- **JT-PRIV-04/1 Written first.** The entry is queued before the read returns to its caller. If the queue is full, the read is refused.
- **JT-PRIV-04/2 It is a diary of app use,** so it expires, can be cleared at any time and is never in the one-file export, a pack, a backup or a diagnostics bundle. You can export it on its own, from its own screen (M2); the sheet says what a list of apps can reveal †. Its total always names a date: "No screen text has left this phone since ‹date›", the oldest day the log still covers. A selection sent by Edit by voice, Ask or Apply a Mode counts.
- **JT-PRIV-04/3 Not reading makes no entry.** Pause leaves no row. A hidden app leaves none either, unless you use the Just Talk keyboard there. Masked boxes add to one daily count without app or time; a list would show when and where the user signs in.
- **JT-PRIV-04/4** Text the user hands over (share target, selection menu) is not a read. It appears on the Receipt.

## 7. Every use of the accessibility API (JT-PRIV-12)

The source for the in-app disclosure, the store listing, the Play declaration and the service description. A build check fails unless each names exactly the rows the build ships. The same check holds the consent texts for X2 to X4 (§8) and U12 to everything their rows name. The last column gives the text's key in [`../ux/copy.md`](../ux/copy.md) §4.14.

| # | Use | What is read | Events and calls | Default | Disclosed |
|---|---|---|---|---|---|
| U1 | Show the Bead beside an active text box, clear of the caret and keyboard | Placement | Input-session callbacks; focus, click, window-state, windows-changed events | On with the Bead (M1b) | `disc.acc` |
| U2 | Choose or offer the rule for this app, kind of app and kind of box; hide in the banking, payment and password-manager apps on our published list; stay out of masked boxes | Placement: package, input type, password flag | As U1 | On; the masked rule is fixed | `disc.acc` |
| U3 | Hide on the lock screen, in the shade, in full screen | Placement: window list | Windows-changed event | On | `disc.acc` |
| U4 | Type the dictation into the box | Nothing; before set-text, a Landing check, to prove the box is empty (looks: §6.1) | Commit; focus on the same box; paste or set-text where the ladder allows | On; paste can be switched off | `disc.acc` |
| U5 | Spacing and capitals | Landing check | Read around the caret | On; can be switched off | `disc.acc` |
| U6 | Confirm it arrived | From text-changed events in the second † after a write: time, window, count of added characters. If none comes, and always after set-text: a Landing check, one look at the box per write | Text-changed event; caret callbacks; node read | On. The look can be switched off | `disc.acc` |
| U7 | Undo, Original, Try another Mode, fix a word, replace the last dictation | Landing check, with the text Just Talk typed and the selection it replaced | Read, set selection, delete, commit | On, at your tap | `disc.acc` |
| U8 | Use names or text near the box to spell and to choose a Mode; give a Custom Mode the text before the cursor, where you switch that on; tell a language model on this phone the kind of app | Context, on this phone | Node read | Off; names offered once (M2) | `disc.names`; for a Custom Mode, on switching on |
| U9 | Send Context with a dictation | Context | Node or caret read | Off, per app (M2) | `disc.share` |
| U10 | Edit by voice, Ask, or a Mode, on a selection | Context: the selection | Read, then commit on Apply | At your command (M2) | The card names the destination |
| U11 | Website rules | Context: the page address, host only | Node read in browsers you tick | Off (M2) | `disc.web` |
| U12 | Learn from corrections, and from a final full stop you remove | Learning window | Caret callbacks, one read | Off (M2) | `disc.learn` |
| U13 | Live typing | Landing check | Read, delete, commit | Off (M2) | On switching on |
| U14 | Press send | Nothing | Editor action | Off, per app and Mode (M2) | `disc.send` |
| U15 | Start, Cancel or Undo from up to three hardware keys | Key presses; all but the chosen keys pass on untouched | Key filtering | Off (M1b; M2 if a phone maker's consent screen describes keys in alarming words) | `disc.keys` |
| U16 | Record while you dictate | Microphone, not the screen | The service becomes a microphone foreground service | Per dictation | `disc.mic` |
| U17 | Bank mode | Nothing | The service switches itself off | At your tap | At first use |

**Never declared or used:** screenshots, gestures, touch exploration, window-content-changed and selection-changed events, view ids, the accessibility button.

**Pause (JT-PRIV-08)**, in Privacy and on the tile's panel, removes the Bead, drops every event and stops all reads. It also closes the input channel where the phone allows that without reconnecting; elsewhere the channel's calls are dropped unread ([`android-integration.md`](android-integration.md) §3.3). Banks still see the service as on, so Pause links to Bank mode.

**Banking, payment and password-manager apps on our published list.** From M1b the accessibility service reads nothing there and types nothing into any box, whether or not the app has marked it as sensitive to accessibility tools. The same holds in any other app where an App Rule, shipped or yours, hides the Bead. A dictation started there from the tile, a key or automation ends *Kept*, with Copy, and says why (brief §6.4). The Just Talk keyboard, if you choose it there, works as in any app; it cannot see the mark. Either way History keeps nothing from banking, payment and password-manager apps. From M2 you can change this per app; showing the Bead there again asks first, because its reads start again, and a marked box there still gets no write. A bank that is not on the list, or is open in a browser, is treated like any other app until you hide the Bead there. In the same way, only a box its app marks as a password is known to be one; whether one-time-code boxes can be recognised is **[spike S2]**.

**The Just Talk keyboard uses none of this.** It reads around the caret through its own connection, as a Landing check, logged the same way and disclosed in `disc.kbd`.

Android sends a text-changed event for typing in any app, not only for dictation, and the event object can carry text **[source]** (R14 §2.4). So:

- **JT-PRIV-10/1** The handler never touches the event's text fields. With no insertion awaiting its verdict it stores nothing; a verdict takes a second at most.
- **JT-PRIV-10/2** The disclosure says both: Just Talk ignores these events, except for up to a second after it types something in, and then it notes the time, window and count of added characters (`disc.acc.use.4`). If S2 finds the caret callbacks as reliable, the subscription and that line are dropped (JT-INS-01).

## 8. Everything that can leave the phone (JT-PRIV-11)

There is no account, and nothing is sent for training: no code path and no setting for it exists (JT-PRIV-01, -07). Any server contacted sees the phone's IP address and the time. Just Talk adds no id or cookie, and sends one fixed client name. The table is in the app from M1a, showing the rows that build ships.

| # | Item | What goes | Destination | When | Default | Control |
|---|---|---|---|---|---|---|
| X1 | Model download | A request for a named file | Google Play's asset delivery first, our public mirror second (JT-ENG-03) | You accept a download or update | Offered at first run; Wi-Fi only | Per model; offline only |
| X2 | Speech to your-key engine (M2) | That dictation's audio, language, and your pinned and recently used Words as spelling hints | The provider or server you set up | A Mode's chain names it, or you tap Test (our own clip) | Off | Key, Mode, App Rule; hints: a switch per engine †; offline only |
| X3 | Text to your-key language model (M2) | Text after Tidy, instructions, samples, and the Words that match, or nearly match, this text as hints; for Edit by voice, the selection and your spoken request; for Ask, your question and any selection; for Apply a Mode, the selection; the kind of text box, language, date and time, if the template uses them | Same | Rewrite, Custom, Edit, Ask or Apply a Mode, when a model is needed | Off | Same. Choosing Edit, Ask or Apply a Mode on a selection is consent; the card names the destination before each engine's first use |
| X4 | Context with X2 or X3 (M2) | Names, text around the caret, a selection a template asks for, the app's name or kind | Same | In apps you enabled | Off, per app | Per app and Mode; offline only |
| X5 | Hosted relay (only if D4 adds it) | Text only, credit key | Just Talk's relay | A Mode's Rewrite uses it | Off | Red switch; offline only |
| X6 | Phone's recogniser (M2, if spike L6 passes) | Audio, language and, where the service takes them, the same Words as hints. Whether it uses the network cannot be seen | The phone's speech service | A Mode's chain names it | Off | Mode; unavailable while offline only is on, and absent from the offline edition |
| X7 | Google Play billing (M3) | Purchase requests and ownership checks, no words; anything more is **[not established]** | Google Play | On the Pro page, after buying, on Restore, and when the app opens while a purchase is unfinished | Only then | Offline only |
| X8 | Android backup and transfer (M2) | §10 | Your backup account or new phone | When Android runs it | On for what §10 marks Yes; History and Notes opt-in | Privacy and data. Not stopped by offline only, which says so and offers this switch |
| X9 | Diagnostics, or Health's counts (D13) | §12 | Where you send it | You share a report | Never by itself | You see it first |
| X10 | Items and packs you share | The items you tick | Whoever gets the file, link or code | You export | — | Export sheet |
| X11 | Team pack updates (M3) | A request for the pack | The https address you entered | You subscribed | Off | Unsubscribe; offline only |
| X12 | Output targets (M3) | The result, Mode, language and time; the original and the app typed into only if ticked; to a webhook, also one test with made-up text | Webhook (https only), another app, a file | A Mode uses one | Off | Mode; the webhook also by offline only |
| X13 | Automation, hooks and speech recognition for other apps (M3) | Text, to apps holding *Read text*, to a hook you chose, and to an app that asks for speech recognition while you allow it (JT-SRF-09); times, Mode and language, without text, to an app with *Control* | That app | It starts a dictation or asks for recognition, or the hook runs; times of every dictation only if ticked | Off | A grant per app; a hook by its own consent (§13.1); one switch for speech recognition, which only engines on this phone serve |
| X14 | Full (M2), scheduled (M3) or config-folder (M3) export; the Access log, on its own (M2); Stats as CSV (M3); a publisher's pack signing key, on its own (M3) | §11; the log's rows; the totals; the key, under a passphrase | A folder you pick; another app may upload that folder | You export, or on schedule | Off | Backup; the log's own screen; Stats; pack authoring |
| X15 | Insert, copy, share, search hand-off, Stats card, a link to the tracker, the changelog, the compatibility page, the privacy policy, the official page or a provider | That text, image or page visit | The app you chose | Your action | — | — |
| X16 | Google Play's own install and crash statistics | Gathered by Google Play, not by Just Talk; what they hold is **[not established]**. Our crash records carry no words (§12) | Google | When Google Play gathers them | As the phone is set | The phone's settings; not stopped by offline only |

Nothing else may connect: no analytics, crash upload, remote configuration or advertising library, no web view, no font or asset fetched at run time. Live sync (JT-SYNC-03, later) needs its own row first.

**The release capture (T1)** runs with and without a VPN. In the default set-up it must show no audio, text or identifiers leaving Just Talk. It leaves out Android's own backup (X8) and Google Play's traffic (X7, X16 and its part of X1), which this table names instead. Any other destination seen in it and missing from the table blocks the release.

**JT-PRIV-11/3 A recovered dictation waits for you.** After a crash or a kill, nothing of it goes to a remote engine, the phone's recogniser or a language model until you tap (JT-CAP-03).

Managed configuration (M3, brief §10.6) can force on-device only, limit engines, set retention, pin packs, and turn off Context, the clipboard rung and Notes (existing notes can still be exported). It can also turn automation off, output targets and the config folder included, but not the share sheet.

### 8.1 Who may open a connection

| Component | Rows | Offline edition |
|---|---|---|
| `:engine:models` | X1: asset delivery through Google Play, the mirror through the gate | Store asset packs and file import only (D9) **[spike L4]** |
| `:engine:remote` | X2–X5 | Absent |
| `:surface:interop` | X11, webhook of X12 | Absent |
| `:core:billing`, through Google Play | X7 | The edition is free. Present only if a purchase works without the internet permission; if not, the Pro tools are left out (D9) |

- **Addresses** are https with no way past a certificate error. Plain http is allowed only with the warning of JT-ENG-06 and while the name resolves to a private address, checked at each connection. Android's network security file cannot name address ranges, so plain http is opened there for the whole app and refused by `:core:net` for every address that is not private (JT-PRIV-02/A2).
- **JT-PRIV-02/1 "Offline only"** (M2) makes the gate refuse everything, closes open connections, stops downloads and billing calls, and disables the phone's recogniser. The permission is still in the package, so this promise is kept by code.
- **JT-PRIV-02/2 The offline edition** (M3) has no internet permission, so Android enforces it. The build fails if the merged manifest gains the permission or an HTTP library appears. It states two limits: Android can still back up what you switch on, and apps you share text with have their own network access.

### 8.2 Provider data handling

Retention and training defaults are **[not established]**: the research has excerpts and third-party summaries for some speech providers (R09 §3.1), nothing for the rest (R09 §8 item 16) or for language-model providers. So:

- **Read, not remembered (JT-ENG-06).** An engine page states a provider's retention or training policy only after someone has read it on the provider's own page, with the date. Until then it says so and links there.
- Where a provider offers a no-retention option per request, Just Talk uses it by default † and the Receipt says so.

## 9. Imports, packs and other untrusted input

The contract, size caps and review sheet are in [`../product/modes-and-customization.md`](../product/modes-and-customization.md) §14. In addition:

| Input | Rule |
|---|---|
| **Any file, link or code** | Size and nesting (32 levels †) checked before parsing. A failure changes nothing. A link can only open the review sheet. |
| **Zip** | Entry names must match the manifest; paths, links and nested archives are refused. Never unpacked to a path taken from the file. |
| **Names and notes** | Plain text. Control and text-direction characters are removed. Nothing is tappable. |
| **Replacements and snippets** | **JT-PRIV-06/5** An imported list can change meaning without a model: "no" to "yes", or one account number to another. Entries that replace a common word, a number or a negation, or that insert a web address, an account number (an IBAN, a payment card or a crypto wallet) or the clipboard, are on the red list (brief §11.4) and arrive unticked. E-mail addresses and phone numbers arrive ticked but are shown. Red entries are listed apart, and the diff names the pack behind each replacement. Patterns must pass [`text-pipeline.md`](text-pipeline.md) §4.3. |
| **App Rules** | A rule that hides the Bead, or shows it where one hides it now, is on the red list too. The second says what it would let Just Talk read, such as text boxes in banking apps. |
| **Templates** | Shown in full. The fence and the Guard still apply. |
| **Team pack** (M3) | A file, or fetched from the https address you entered, signed with its publisher's key. The first import shows the publisher's name and a short fingerprint to accept; an update signed with another key is refused, with the reason. Updates show a diff and your own entries win. |
| **Your own export** | Its maker cannot be proved, so it gets the same review sheet. |
| **Model files** | Downloads must match the SHA-256 in the app's catalogue, whichever source served them. A file you bring is parsed by native code (TH7). |
| **Shared text, files and audio** | Read on this phone; no address inside them is fetched. |
| **Provider replies** | Text only, at most 1 MB †. Control characters are removed before insertion. |

## 10. Backup and transfer (JT-SYNC-01)

Android's backup carries an export, not the database, because the database key is not expected to work on another phone **[not established]**. In the offline edition the Android column starts off.

| Data | Android backup and transfer | One-file export |
|---|---|---|
| Settings, Words, snippets, Modes, App Rules, skins, bindings | Yes, with an opt-out | Yes |
| History text, with Receipts | Only if you opt in | Separate choice |
| History audio | Only if you opt in, separately | Separate choice |
| Notes | With History text, if you opt in | Yes |
| Provider keys, webhook secrets | Never | Never |
| Team pack signing key (M3) | Never | Never. It has an export of its own (§11) |
| Access log, egress ledger | Never | Never |
| The "I rely on voice input" switch (D12) | Never | Never |
| Exact requests, profiles, counters, restore points, Health totals, Stats, automation grants, output target addresses, voice profile | No | No |
| Engine set-ups, without keys | Yes; they arrive off, and each asks for its key ("Add your ‹provider› key") | Provider names only: a file cannot bring in an address |
| Hosted credit key (D4) | Only if the backup is shown to be end-to-end encrypted | Only with a passphrase |
| Models, journal | No | No |

- **JT-PRIV-06/6 A restore never loosens anything.** Red switches in their risky direction arrive off and Home lists them. Choices that protect (offline only, "keep nothing", shorter retention, "Never touch my clipboard", Landing check off, hidden apps, the lock) arrive as they were. The rule that keeps them out of shared items must not strip them from your own backup.
- **JT-PRIV-06/7 No readable copy left behind.** The payload is made when Android asks for it and deleted when the backup ends.
- How strongly Android encrypts each route is **[not established]** (§14). So the copy says "Android's backup" and never calls it encrypted.

## 11. Export and delete

**Export everything (JT-SYNC-02, M2).** One file: a manifest plus the item formats of the sharing contract. History text and audio are separate ticks, off. The sheet names what is never inside.

- A passphrase is offered every time and suggested when History or Notes are included. It encrypts the whole file except a header with the format and key-derivation settings. The sheet says there is no recovery.
- A scheduled export (JT-SYNC-04, Pro, M3) uses a passphrase stored under the secrets key. The sheet warns that another app may sync that folder elsewhere.
- Import takes a restore point and obeys §9 and JT-PRIV-06/6.
- A publisher can export the **pack signing key** (M3) on its own, always under a passphrase, to move to another phone.

**Delete**

| Action | Removes |
|---|---|
| Delete one dictation | Session, audio and its key, every version, Receipt, requests |
| Delete many, by date or by app; Delete all History | The same for each. "All" also replaces the audio key (§4) |
| Delete a note | The note and its versions |
| Free up space | The models, audio and text you pick, at once |
| Clear the Access log | Log and ledger. The weekly figure then reads "since ‹date›" |
| Remove a key | The key; Modes that used it fall back to the phone |
| **Delete everything** | All of §2, models included |

The first three rows move dictations and notes to History › **Recently deleted** for 24 hours. There each can be restored, or removed at once with **Delete now**; its data and key go when it leaves. "Free up space" skips this wait and says so first; "Keep nothing" and "Delete everything" skip it too (JT-HIST). One item, or all of History, goes in at most three taps from the History screen.

**JT-PRIV-06/8 Delete everything** (from M1a) asks once and has no Undo. It ends any session; writes a "deleting" mark; destroys the Keystore keys first, so that what remains is unreadable; deletes files, database, DataStore and cache; gives up folder access; returns to first run. If interrupted, the next start finishes before anything else runs. The confirmation lists what it cannot reach: text in other apps, what providers received, exported files, Android's existing backup copy.

## 12. Diagnostics and "no words in logs" (JT-PRIV-05)

Diagnostics are a file you build, read and send yourself. Just Talk uploads nothing by itself, and no setting makes it.

**In the bundle:** app, Android, phone, engine and model versions; Health results; settings by id, without free text; failure codes; timings; insertion records ([`insertion-engine.md`](insertion-engine.md) §14); the last recorded stop; Health's counts if you tick them (D13). Apps appear by kind, except the one you are reporting, which you can untick. **Your words and audio** are not in it unless you add one dictation by hand, which is never ticked for you. You can also attach a picture yourself. **Never in it:** keys, addresses, provider error bodies (they can echo text), Words entries, names of Modes and packs, Access log rows, the "I rely on voice input" switch.

**JT-PRIV-05/1 How the rule is enforced**

| Layer | Mechanism |
|---|---|
| Types | User text and audio are held in types whose printed form is a length only |
| Logger | One logging port. It accepts codes, numbers, durations and ids, never a string. Direct platform logging fails the build |
| Exceptions | The failure code, exception type and stack frames are kept. The message is dropped, because libraries put input in messages. An uncaught exception is re-raised without it, so that Android's own crash record lacks it too; the canary test has to prove that |
| Native code | Built with logging off; the canary test checks that it is |
| Notifications | They never contain words. *Copy last* and *Insert last* do nothing on a locked phone † |
| **Canary test** | For every release, marked phrases go through each path: success, *Kept*, a provider error that echoes its input, a crash in each process, hook timeout, import failure. The system log, all files, notifications, the bundle (no dictation added) and crash traces are then searched. One hit blocks the release |

## 13. Callers, threats and open decisions

### 13.1 Automation callers and grants (JT-AUTO, M3)

The API, the ways a caller is identified and the call limits are in [`automation-api.md`](automation-api.md). What this document requires of it:

| Grant | Allows | Never allows |
|---|---|---|
| **Control** | Starting, stopping, cancelling, toggling, pausing, resuming, showing, hiding, Mode and language | Any text; the app being typed into; a dictation's length; ending a hide you set with "In this app"; reopening a microphone you paused; without your confirmation, choosing a Mode with a remote engine or a webhook |
| **Read text** | Results of dictations that caller started, if it holds Android's microphone permission itself, and of text or files it supplies | History, other dictations, anything read from the screen. Remote engines need a further switch |
| **Change settings** | Settings in the registry, in range | Switching on a red switch without your confirmation on the phone; changing the lock, how long the Access log is kept, or backup |

- **JT-PRIV-04/5 Identity.** A grant belongs to a package name plus its signing certificate; a changed certificate voids it. A caller that cannot be identified is refused.
- **JT-PRIV-04/6 Asking.** Only a screen that app or you opened can give a grant. Grants are given one by one, listed with last use, and withdrawn with one tap.
- **JT-PRIV-04/7 Never silent.** A dictation started by an app shows the usual open-microphone signs and names the app. It is refused on a locked phone. The pill also names an app that stops, pauses or resumes your own dictation, and an app can resume only a pause it made itself.
- **JT-PRIV-04/8 No reach.** No grant reads, taps or types in other apps, or lowers a read class. Press send and "send it" are refused in a dictation another app started or stopped, and after a hook changed the text.
- **JT-PRIV-04/9 A hook is not a grant.** It has its own consent, per Mode ([`automation-api.md`](automation-api.md) §7), and no other access: if that app chose the Mode, the hook is skipped in dictations it did not start. The Guard does not check its answer; the Receipt says that a hook ran.

### 13.2 Threat model

**Assets:** speech and text · text in other apps · provider keys and credit · the record of which apps you use · the truth of what is typed in your name · the microphone.

| # | Adversary | What they try | Mitigation | What remains, and how serious (our judgement) |
|---|---|---|---|---|
| TH1 | **Malicious pack** | Send text out, press send, weaken the Guard, alter words | No addresses in items; red items arrive unticked; replacements reviewed (§9); restore point | A user who ticks without reading. Medium |
| TH2 | **Malicious calling app** | Open the microphone, collect text, change settings | §13.1 | An app you granted *Read text*, or chose as a hook, can misuse what it gets, and a hook can change the words; a stolen key can open the microphone, visibly, but gets no text. Low |
| TH3 | **Hostile text on screen**, or in a selection, a shared file or someone's voice | Steer the language model through the prompt | Context is off by default; random fence per request; Guard. The model has no tools, and its output is only text: it cannot fire "send it", control characters are removed, and terminals get no line breaks unless your rule allows them | With *Transform* or checks off, false text can pass the Guard. The diff shows it. Whether fences hold on small models is **[spike S6]**. Medium |
| TH4 | **Lost or stolen phone**, or someone close who can unlock it | Read History or the log, use keys | Files encrypted; nothing shown on the lock screen; short audio retention; "keep nothing", overall or per app; the lock (JT-PRIV-06/9) | The lock is off unless you set it, and whoever knows the phone's PIN passes it too. High if unlocked |
| TH5 | **Compromised or careless provider** | Keep or leak audio and text; return altered text | Off by default; exact record of what went; replies treated as untrusted | What was sent cannot be recalled or its retention checked. High for those who opt in |
| TH6 | **Curious app reading the clipboard** | Read dictated text | Paste is a fallback, marked sensitive and cleared within 1 s; can be switched off. Only the focused app, the selected keyboard and a few system roles can read the clipboard **[source]** (R08 §2.4) | The keyboard, or a clipboard history, may keep a copy **[reported]** (R06 §B.4). *Copy* stays until replaced. Low |
| TH7 | **Hostile model file** you brought (M3) | Attack the native parser | Advanced only, file layouts checked, separate process | That process shares the app's identity, so an exploit would reach its data. See §14 item 8. High, rare |
| TH8 | **Network attacker, or a false server** | Read or alter traffic | https, no certificate bypass, keys bound to a host | Plain http to a local server can be read on that network. Low |
| TH9 | **Another accessibility service, or a screen recording** | Read our panels | Marking and secure flags where S12 shows they work. The "Presenting" rule (M1b) hides the Bead in meeting apps, and while another display is connected unless you say that it is your own | Cannot be prevented in general. A dictation you start yourself while the Bead is hidden for another display still shows the pill. Medium |
| TH10 | **App drawing over our screens** | Trick a tap on a grant or review sheet | They ignore touches while covered, as Android's own consent dialog does **[source]** (R08 log 17) | Low |
| TH11 | **Any app** | See that Just Talk is enabled | None but Bank mode: any app can read the list of enabled services **[source]** (R11 §2) | Certain while the Bead is on |
| TH12 | **Just Talk itself**: a bug, a bad dependency, a stolen release key | It can read text boxes and reach the network | The two gates; release capture; dependency list reviewed; open client with reproducible builds (D1) | The largest single risk. The offline edition is the strongest answer |

### 13.3 Open decisions, without legal conclusions

Each needs the owner and qualified advice for each launch market (D23). The research does not cover law.

| Subject | What the design does | To decide | Before |
|---|---|---|---|
| **Privacy policy** | Google Play asks for one at a public address and inside the app **[vendor]**. Ours is generated from §2, §7, §8 and §11, says that a deletion can be late (JT-PRIV-06/1), and is in Settings › Pro and about as text, with its address | The publisher it names (D11) and its public address | The first Play upload (S1) |
| **Children's data** | No account and no question about age. Nothing is collected by default | Intended age group and Play's declaration for it; whether remote engines need an age statement | First store listing |
| **Voice enrolment** (*Only my voice*, D14, later) | Not built. If built: its own consent screen, stored only on this phone, never in backup, export or a request, one-tap delete | Whether to keep recordings or only a derived profile; how launch markets treat a voice profile; the consent wording | Any code that stores a voice profile |
| **Recording other people** (D16) | Call audio is never captured. An open microphone always shows. A bystander's voice is still recorded and, with a remote engine, sent | Guidance per region; whether long capture needs a reminder at the start | Long Notes capture (M3) |

## 14. To prove or choose

| # | Item | If it fails | Owner |
|---|---|---|---|
| 1 | Encryption layer under Room: licence, cold-open time, 16 KB pages, search, wiping of freed pages | Encrypt the text and app-name columns; search in memory | Choose before M1a |
| 2 | Keystore **[not established]**: one key used from two processes, speed at press, hardware backing, behaviour after update and restore, failures by maker | Unwrap in the app process | M1a build task |
| 3 | Backup: encryption by route, requiring end-to-end, payload on demand, size limit, copies after "Delete everything" | History and Notes stay out of Android backup | Before M2 |
| 4 | Passphrase derivation: function, cost on the 4 GB reference phone, licence | — | Before M2 |
| 5 | Which ways of calling identify the caller (automation-api §14) | Offer only those that do | Before M3 (L8) |
| 6 | What Play's billing library and asset delivery send, what Google Play gathers by itself, whether delivery needs a client library, and whose traffic it shows as in a capture | List it in X1, X7 and X16 | Billing pre-flight (S1) |
| 7 | Policy reading of U6, U12, U14 and X4; how the Data safety form treats on-device processing, your-key traffic and backup | Cut or redesign that use | S1 |
| 8 | Running model files you bring in a process without permissions | Catalogue files only | Before M3 |
| 9 | Each provider's retention and training policy, read at source | The engine page says it is not confirmed | Before each engine page ships |
| 10 | The lock **[not established]**: asking for the phone's own check on Android 10–17, and phones with no screen lock | Offer it only where it works | Before M2 |
| 11 | Making and checking Ed25519 signatures on Android 10–17 **[not established]**: in the platform, or a library with its own licence row | Another signature type | Before M3 |

## 15. Release checks

Checks already stated in §7, §8, §8.1 and §12 are not repeated. Rigs are in [`test-strategy.md`](test-strategy.md).

| ID | Passes when |
|---|---|
| JT-PRIV-02/A1 | With "offline only" on, the regression run produces no connection from Just Talk and no call to Google Play's libraries |
| JT-PRIV-02/A2 | Plain http is refused for every address that is not private, given as a number or as a name, also when a name changes from a private address to a public one |
| JT-PRIV-03/A1 | In 100 scripted dictations over all engines, each Receipt's destinations, byte counts and requests equal the capture |
| JT-PRIV-03/A2 | The app killed mid-request never leaves a Receipt that says "On this phone" |
| JT-PRIV-03/A3 | "Just Talk has sent nothing" never shows for a day or week in which a your-key engine, a webhook or the phone's recogniser ran, and the line under it always matches the switch for Android's backup |
| JT-PRIV-04/A1 | From M1b: instrumented reads and logged reads are equal, by app, class and reason; no read exceeds §6.1 after trimming |
| JT-PRIV-04/A2 | A caller with Control alone receives no text, app or length; a re-signed caller is refused |
| JT-PRIV-06/A1 | A copy of the app's files, without the Keystore, yields no words, audio, keys or app names |
| JT-PRIV-06/A2 | "Delete everything", killed at each step, ends with no file or key from before |
| JT-PRIV-06/A3 | In 50 seeded profiles, backup, one-file export and pack files contain no provider key, pack signing key, log line or "I rely on voice input" state, and exports and packs no address |
| JT-PRIV-06/A4 | A restore with every red switch on leaves them off, and keeps every protective choice |
| JT-PRIV-06/A5 | With the lock on, no screen or export shows a word of History or Notes, or a log row, or Stats by app, before the check; 20 dictations made meanwhile all finish. The lock cannot be switched off without the check, nor by an app with *Change settings* |
| JT-PRIV-06/A6 | Dictations in apps and boxes kept out of History, and all dictations while "keep nothing" is on, leave no app name in Stats |
| JT-PRIV-08/A1 | An hour of use with no text box active reads no text and adds no row; so does an hour paused |
| JT-PRIV-10/A1 | Typing 1,000 characters by hand stores nothing from text-changed events |

## Open questions for the brief

None at revision 4.
