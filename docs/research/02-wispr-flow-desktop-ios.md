# 02 — Wispr Flow on Mac, Windows and iOS: feature inventory, pricing and evolution

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

**Research date:** 2026-12-23 (UTC). **Track:** mature platforms (Mac, Windows, iOS; Linux noted because it launched on 2026-12-16). Android is covered only where it shows the gap Just Talk must close.

## 0. How to read this report

**Claim tags**

- **[primary]** — the claim comes from a Wispr-owned page (wisprflow.ai, docs.wisprflow.ai, api-docs.wisprflow.ai, roadmap.wisprflow.ai) or an app-store listing.
- **[secondary]** — press, reviews, changelog aggregators, pricing trackers, or the independent *Wispr Flow Field Guide*.
- **[inference]** — my reasoning from the evidence.

**Access limitation that affects every [primary] tag.** Only GitHub-hosted pages could be read directly. Official pages were read through search-engine page summaries, not in a browser, and nothing was tested on a device. Where a number matters to the design, treat it as "official page, read indirectly" and check it against the live page. Nothing here is taken from Wispr's code or assets.

**The Field Guide.** The [Wispr Flow Field Guide][fg] (GitHub, "Last updated: June 2026", help-center corpus through Q2 2026, CC BY-NC-SA) is an unofficial book assembled from the docs.wisprflow.ai help center, with per-chapter endnotes pointing at the official articles. I read 13 chapters in full from the raw files and the key-points sections of the rest. It is a good map of Q2 2026 behaviour but it is secondary, and several details have changed since (flagged in §6).

**Dates.** "Retrieved" means I saw the page summary on 2026-12-23. Wispr ships roughly weekly, and its own pages disagree with each other in places; §6 lists every conflict I found.

**Second pass (2026-12-23).** A second pass re-tested 40 claims with fresh searches and by reading the Field Guide chapters directly from GitHub. Statements it changed are marked **[2nd pass]**; the full table of verdicts is in the "Verification log" at the end. The same access limit applied: only GitHub could be opened directly, everything else was read through search summaries.

---

## 1. Executive summary

1. **Flow is a cloud rewriter, not a transcriber.** Audio goes to Wispr's US cloud, a speech model transcribes it, an LLM pass cleans it up, and the result is pasted at the cursor. There is no offline or on-device dictation mode on any plan. [secondary — [Field Guide ch.1/ch.21][fg21], June 2026; corroborated by the official "What is Wispr Flow?" page saying transcription needs an internet connection, [primary][whatis]] **[2nd pass]** Two edge cases exist only as article titles or secondary mentions and do not change this: an iOS "Turtle mode" on-device draft (row 90) and offline *recording* in Notetaker, which still needs a connection before anything is transcribed.
2. **The desktop apps are the full product; iOS is a keyboard with workarounds.** Command Mode, Transforms, Auto Cleanup levels, Insights, bulk import, the mic picker, variable recognition and file tagging are Mac/Windows only. iOS gets dictation, Styles, Dictionary, Snippets, Scratchpad/Notes, and many OS entry points (Action Button, Siri, widgets, Live Activity). [primary — [Command Mode][cmd], [Usage tab][usage], [IDE doc][ide]; secondary — [Field Guide][fg]]
3. **2026 turned Flow into a suite.** Android (Feb 23), Transforms and Scratchpad (May 1), Notetaker on Mac (Aug 5), Windows (Sep 15) and iPhone (Nov 18), in-house speech models Canto (Sep 17) and Canto-2 (Nov 24), a Growth plan (Aug 28), an MCP connector for meeting notes, and Linux (Dec 16). [primary — [What's new][wn]; secondary — [9to5Mac][9to5nt], [TechCrunch][tcandroid]]
4. **Pricing as of Dec 2026:** Free; Pro $15/user/month or $144/user/year; Growth $23/month or $216/year per "Limited" seat, $33/month or $312/year per "Full" seat with unlimited Notetaker history; Enterprise custom. [primary — [plans doc][plans], [pricing][pricing]] **[2nd pass]** The prices are corroborated; what a Limited seat includes is not. The help-centre plans doc is reported to call it dictation-only, while pricing trackers and reviews of the December pricing page say it includes Notetaker with 30-day history (§6).
5. **Customisation is shallow.** Four documented tone styles, plus a "Gen Z" style outside Android *(corrected 2026-12-24, addendum 13)*, across four fixed app categories (English only), a three-step global cleanup dial, up to eight custom rewrite prompts on desktop only. No per-app cleanup, no user-defined styles in the Styles tab, no translation-on-dictate, no file transcription, no public API. [primary — [Styles][styles], [Auto Cleanup][ac], [file upload][upload], [API intro][api]]

---

## 2. Numbered feature inventory

Platforms: **M** = Mac, **W** = Windows, **L** = Linux (from 2026-12-16), **i** = iPhone/iPad, **A** = Android. Plan: tier required as best documented.

### 2.1 Activation and the Flow Bar

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 1 | Push-to-talk | Hold the key, speak, release; text is pasted into the focused field. Defaults: **Fn** on Mac (**Ctrl+Opt** on Macs without Fn). **Windows [2nd pass]:** the current official hands-free doc (search summary, 2026-12-23) lists **Caps Lock** as the default push-to-talk key, with **Ctrl+Win** selectable at setup or later; the Q2 2026 Field Guide and most community guides still give Ctrl+Win as the default (see §6). | M W L | Free | [primary — hands-free doc][hf], retrieved 2026-12-23; [secondary — Field Guide ch.2, ch.3][fg2] |
| 2 | Brief-hold cancel | On Mac a hold under ~0.5 s counts as a tap and cancels. | M | Free | [secondary — Field Guide ch.2][fg2], June 2026 |
| 3 | Hands-free (lock) mode | **Fn+Space** (Mac) / **Ctrl+Win+Space** (Windows). Also started by clicking the Flow Bar or **double-tapping push-to-talk within half a second**; triple-tap dismisses. Stop with the same shortcut or the stop icon. In hands-free, clicking the bar does *not* stop recording. | M W L | Free | [primary — hands-free doc][hf]; [secondary — Field Guide ch.2, ch.15][fg15] |
| 4 | Shortcut customisation | Settings → Shortcuts. Rebindable actions: push-to-talk, hands-free, Enter rebind, Command Mode, paste last transcript, copy last transcript, cancel. Rules: ≤3 keys, at least one modifier (Esc for Cancel is the exception), one action per shortcut, OS-reserved combos blocked, Caps Lock is the only non-modifier that can be bound alone. Up to **four bindings per action**. Shortcuts are per device and do not sync. | M W | Free | [primary — hands-free doc][hf], [shortcuts doc][keys], [sync doc][sync]; [secondary — Field Guide ch.2][fg2] |
| 5 | Mouse-button triggers | Middle click, Mouse 4–10 can be bound, alone or with a modifier; left/right click excluded. The bound button loses its normal function. Logitech MX side buttons via Logi Options+ may not bind. | M W | Free | [primary — hands-free doc][hf]; [secondary — Field Guide ch.2][fg2] |
| 6 | Cancel with undo | **Esc** (remappable) cancels; the cancellation notice offers Undo; audio is kept in history so it can be recovered. On Windows Esc still reaches the focused app. | M W | Free | [primary — hands-free doc][hf], [shortcuts doc][keys] |
| 7 | Paste / copy last transcript | Paste last: **Ctrl+Cmd+V** (Mac), **Alt+Shift+Z** (Windows). Copy last: **Ctrl+Cmd+C** (Mac), **Alt+Shift+X** (Windows). Paste-last first retries dismissed, failed or unformatted dictations from saved audio. | M W | Free | [primary — retry doc][retry], [hands-free doc][hf] |
| 8 | "Press enter" voice command | Saying "press enter" at the very end strips the phrase, pastes, then sends Enter. One-time confirmation on first use; toggle in Settings → Experimental. Enter can also be reassigned to another key. | M W | Free | [secondary — Field Guide ch.2, ch.8][fg8]; [primary — roadmap changelog][roadmap] (Enter reassignment, undated) |
| 9 | Direct routing shortcuts | An official article is titled "Route dictation directly to Slack, Email, or Calendar with keyboard shortcuts"; I could not retrieve what the routing does beyond the general shortcut system. | M W | unknown | [primary — article title only][route]; see §8 |
| 10 | Flow Bar | Small floating bubble with three states: resting, recording, processing. White waveform when listening, blue when voice is detected. Click to start. Drag to dock left or right edge (full-screen overlay with drop zones); follows the display under the cursor. | M W | Free | [primary — Flow Bar doc][bar]; [secondary — Field Guide ch.2][fg2] |
| 11 | Hide / snooze the bar | Right-click → "Hide for 1 hour" (only when resting and hovered). Settings → System → "Show Flow Bar at all times" off hides it indefinitely. "Don't show Notepad and Flow Bar in screen capture" hides it from screen shares. | M W | Free | [primary — Flow Bar doc][bar], [troubleshooting][bartrouble] |
| 12 | Bar quick controls | Right-click opens the mic picker; a language pill/globe on the bar switches between selected languages; a chevron opens "Auto Apply After Dictation" for transforms. | M W | Free / paid for transforms | [secondary — Field Guide ch.8, ch.13, ch.18][fg18] |
| 13 | Processing gate | A new dictation is blocked while the previous one is processing ("Flow was processing your last transcript"), with a Cancel option. The pipeline is sequential. | M W | Free | [secondary — Field Guide ch.2][fg2] |
| 14 | Session length cap | **20 minutes** per dictation on desktop, warning at 19 minutes, auto-stop and paste at 20, "Recover text" button; applies to Free and Pro; no setting extends it. **iOS: fixed 5 minutes**, with no advance warning per the Field Guide. | M W / i | Free | [primary — 20-minute doc][long], [orange-dot doc][orange]; [secondary — Field Guide ch.2][fg2] |
| 15 | Hardware control surfaces | **Logitech (official):** a Wispr Flow plugin for Logi Options+ supports devices such as the MX Keypad from 2026-12-15; keys can be assigned to dictation (push-to-talk or hands-free), Notetaker, Polish and other Flow actions and show whether Flow is ready, recording or finishing. **Elgato Stream Deck (third-party) [2nd pass]:** a plugin named "Wispr Flow Controls" is on the Elgato Marketplace, but its listing describes it as an independent community plugin, not affiliated with or endorsed by Wispr Flow or Elgato. The listing gives 15 actions (among them push-to-talk, hands-free, Command Mode, cancel, a custom Flow shortcut with tap/hold/toggle/timed-hold/repeat, and a Transform dial for Stream Deck +) and requires macOS 13+, Stream Deck 7.1+ and Flow with matching shortcuts. Treat it as evidence of demand, not as a Wispr feature; the full action list from the first pass was not re-confirmed. | M | Free (needs Flow) | [primary — What's new, 2026-12-15][wn]; [secondary — Logitech blog, 2026-12-15][logi]; [secondary — third-party Elgato Marketplace listing][elgato] |

### 2.2 AI auto-edits

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 16 | Auto Cleanup dial (Beta) | Flow hub → Style → Auto cleanup. **None** pastes the raw transcript; **Light** removes fillers and fixes grammar (default when nothing is set); **Medium** adds rewording for clarity and concision. **High/Full are retired**: a saved High becomes Medium. None also turns AI formatting off for non-English. Global, not per app. | M W | Free | [primary — Auto Cleanup doc][ac], retrieved 2026-12-23 |
| 17 | Smart Formatting | On by default; fixes punctuation, capitalisation and spacing, does not fix misheard words. Desktop toggle; iOS on/off toggle; Android always on. | M W i A | Free | [primary — Smart Formatting doc][sf], [capitalisation doc][caps]; iOS toggle per [secondary — Field Guide ch.7][fg7] |
| 18 | Backtrack (self-correction) | "actually", "scratch that" and natural restatements are resolved: "Let's do coffee at 2 actually 3" → "Let's do coffee at 3." Part of Smart Formatting; off when Smart Formatting is off. | M W i A | Free | [primary — Smart Formatting doc][sf] |
| 19 | Filler removal | Filler words are removed at Light and above (the Field Guide gives um, uh, like as examples). | all | Free | [primary — Auto Cleanup doc][ac]; [secondary — Field Guide ch.7][fg7] |
| 20 | Automatic lists | Numbers or sequence words ("one… two…", "first… second…") produce a list. | all | Free | [primary — Smart Formatting doc][sf] |
| 21 | Spoken punctuation and breaks | Say the mark by name ("period", "comma", "question mark"); spoken punctuation beats automatic punctuation. "New line" and "new paragraph" work regardless of the Smart Formatting setting. | all | Free | [primary — Smart Formatting doc][sf] |
| 22 | Context-aware punctuation | In messaging apps Formal keeps the final period; Casual and Very casual drop it. Capitalisation adapts to cursor position. | all | Free | [primary — Styles doc][styles], [capitalisation doc][caps] |
| 23 | Diff and undo of AI edits | **Opt+O** / **Win+Alt+O** opens a diff of the last cleanup or transform (additions highlighted, removals struck through) with Accept, Undo, Copy, thumbs, Retry. "Undo AI edit" on the Home tab restores the raw dictation. | M W | Free / paid for transforms | [secondary — Field Guide ch.7, ch.8][fg7], June 2026 |

### 2.3 Command Mode and Transforms

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 24 | Command Mode — edit selection | Off by default; enable in Settings → Experimental. Hold **Fn+Ctrl** (Mac) / **Ctrl+Win+Alt** (Windows), speak an instruction, release; the selection is replaced. Undo with Cmd/Ctrl+Z. Selection ceiling **1,000 words**. Output is pasted as returned, without dictation formatting. | M W | **Paid plan or active trial** | [primary — Command Mode doc][cmd]; [secondary — Field Guide ch.8][fg8] |
| 25 | Command Mode — generate / ask | With nothing selected, the answer or draft is inserted at the cursor. No wake word is needed. | M W | Paid | [primary — Command Mode doc][cmd] |
| 26 | Web search via Perplexity | Search-type commands open Perplexity with the selected text appended to the query. App-building commands open the result in the browser. On iOS, spoken command phrases can open a web search, but in-place text editing is described as not currently working. | M W (i partial) | Paid | [primary — Command Mode doc][cmd] |
| 27 | Recall and calendar read | Command Mode can recall content from past dictations, notes or meetings, and read calendar events and reminders; it cannot create them. | M W | Paid | [secondary — Field Guide ch.8][fg8], June 2026 |
| 28 | Voice-configured rules | Saying a preference ("Always capitalize acronyms", "never use exclamation marks") is recognised as a settings change and shown with an Apply button. | M W | Paid | [secondary — Field Guide ch.8][fg8] |
| 29 | Transforms (Beta) | Highlight text, press a shortcut, AI rewrites in place, in any app Flow supports. Built-ins: **Polish** (Opt+1 / Win+Alt+1) and **Prompt Engineer** (Opt+2 / Win+Alt+2). Can also run automatically after every dictation. 1–1,000 words per run. | M W | Paid or trial (per Field Guide) | [primary — Transforms doc][tf], [What's new, 2026-05-01][wn]; [secondary — Field Guide ch.8][fg8] |
| 30 | Custom transforms | Name + prompt + shortcut required to save. Up to **eight custom** transforms. Custom prompt slots are stored per machine and do not sync. | M W | Paid | [primary — Transforms config doc][tfcfg]; [secondary — Field Guide ch.12][fg12] |
| 31 | Polish rules | Five toggleable defaults (Make more concise, Reword for clarity, Reorder for readability, Add structure for readability, Maintain your tone), two Pro-only (Clarify main point, Refine phrasing for impact), plus up to five custom rules of ≤50 words. | M W | mixed | [secondary — Field Guide ch.12][fg12] |
| 32 | Writing samples | Up to 5 samples per prompt, 50–500 words each; sync between Mac and Windows; not on iOS; with model-improvement off only metadata is uploaded. | M W | Paid | [secondary — Field Guide ch.8, ch.12][fg12] |
| 33 | Polish on iOS | Rolling out gradually (Q2 2026) with a 10-word minimum and 1,000-word maximum. | i | unknown | [secondary — Field Guide ch.8][fg8] |

### 2.4 Styles

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 34 | Styles per app category | Four categories: **Personal messages, Work messages, Email, Other**. Four styles: **Formal, Casual, Very casual, Excited**. Very casual is Personal-only (drops capitals and some punctuation); Excited is for Work/Email/Other (more exclamation marks). A fifth style, **Gen Z**, exists on another platform: the Styles article says it "is not supported on Android" (search extract; which platforms offer it was not stated) *(corrected 2026-12-24, addendum 13)*. | M W i A | Free | [primary — Styles doc][styles] |
| 35 | English-only | Style formatting applies only to English; the tab is hidden if no English variant is selected. | all | — | [primary — Styles doc][styles]; [secondary — Field Guide ch.12][fg12] |
| 36 | Defaults | Mac/Windows default every category to Formal; iOS and Android default Personal to Casual and the rest to Formal. | all | — | [primary — Styles doc][styles] |
| 37 | App → category mapping | Automatic. Instagram, Discord and Signal are personal messaging; LinkedIn is work messaging. Tie-break order: Personal → Email → Work → Other. | all | — | [primary — roadmap changelog][roadmap]; [secondary — Field Guide ch.12][fg12] |
| 38 | iOS keyboard style switcher | Tapping the active style name on the keyboard shows the four styles; a keyboard-picked style lasts **15 minutes** after the dictation that used it, then reverts. Added because iOS 26.4 stopped per-app style detection. | i | Free | [primary — Styles doc][styles], [iOS 26.4 doc][ios264] |
| 39 | Style sync | Preferences sync across devices, last write wins, up to an hour to propagate. | all | — | [secondary — Field Guide ch.12][fg12] |
| 40 | User-defined styles | **Not found.** The Styles tab offers only the four presets. Custom tone is achieved through Transforms prompts and writing samples (desktop). | — | — | [inference] from [Styles doc][styles] and [Transforms doc][tf] |

### 2.5 Dictionary, snippets, notes, history

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 41 | Personal dictionary | Add words under Dictionary → Personal; 60 characters per field on desktop. Syncs across devices. | all | Free | [primary — Dictionary doc][dict] |
| 42 | Replacement rules | "Correct a misspelling": map a recurring wrong spelling to the right one. Create on Mac/Windows/iOS; **Android can use synced corrections but cannot create them**. | M W i (A read-only) | Free | [primary — Dictionary doc][dict] |
| 43 | Auto-learned words | Flow adds certain corrected words automatically when the setting is on; entries carry a ✨ badge and are learned "from corrections, app context, meeting summaries, or transcripts". Only when local storage policy allows normal storage. | M W | Free | [primary — Dictionary doc][dict] |
| 44 | Per-dictation cap | Each desktop dictation carries up to **200 entries from each list** (personal and team words, corrections, snippets). Android uses only the 200 most recently modified words. | M W A | — | [primary — Dictionary doc][dict], [shared-dictionary doc][shared] |
| 45 | Starred priority | Starred words win conflicts; star state is local to each desktop. | M W | Free | [secondary — Field Guide ch.10][fg10] |
| 46 | Bulk import | Dictionary via CSV, snippets via JSON (`name`, `text`); **≤1,000 valid entries and ≤3 MB per file**; duplicates filtered case-insensitively. Desktop only; enabled under Settings → Experimental. | M W | Paid or active trial | [primary — bulk import doc][bulk]; [secondary — Field Guide ch.12][fg12] |
| 47 | Team dictionary | Shared words apply to every member. Scope can be whole organisation or a department. Where the org reviews changes, a shared word is "pending" until an admin approves. Only admins edit shared entries; personal entries win over shared ones. | all | Team features (tier disputed, §6) | [primary — Dictionary doc][dict], [roadmap changelog][roadmap] |
| 48 | Snippets | Say the trigger alone or inside a sentence and the saved expansion replaces it. Trigger ≤60 characters; expansion ≤4,000 characters including formatting; longest match wins; the 200 most recently edited snippets expand inline (older ones only when spoken alone). | all | Free | [primary — Snippets doc][snip] |
| 49 | Rich-text snippets | Bold, italic, bulleted/numbered lists, links, Markdown-style shortcuts. On Android, compatible apps receive formatted text and others plain text *(corrected 2026-12-24, addendum 13)*. On iOS they paste as plain text for now. | M W (A compatible apps; i plain) | Free | [primary — Snippets doc][snip], [What's new, Nov 2026][wn] |
| 50 | Team snippets | Shared library for approved replies, links and templates; personal snippets take priority. | all | Team features | [primary — Snippets doc][snip]; [secondary — Field Guide ch.11][fg] |
| 51 | Scratchpad (desktop) | Replaced Flow Notes on desktop on 2026-05-01 (v1.5.113). Floating panel that does not steal focus; default shortcut **Opt+S** / **Win+Alt+S**; five tabs per window; rich text; images (≤5 MB each, ≤10 per note); pinning (local per device); version history; a transforms bar with suggestion chips. | M W | Free | [primary — Scratchpad doc][scratch]; [secondary — toolfolio changelog][toolfolio], [Field Guide ch.16][fg16] |
| 52 | Scratchpad / Notes (iPhone) | Scratchpad tab; "+" then dictate; text arrives after processing, not word by word. Notes grouped by date; search covers titles and bodies; pull to refresh. Sync is independent of dictation cloud storage (since 2026-09-28). | i | Free | [primary — iOS Notes doc][iosnotes], [What's new, 2026-09-28][wn] |
| 53 | Paste-failure safety net | If text cannot be pasted, Flow opens the Scratchpad with the transcript inside. (The Field Guide describes insertion as clipboard-based; it does not separately say the text is left on the clipboard after a failed paste, so that detail from the first pass is dropped.) | M W | Free | [secondary — Field Guide ch.16, ch.17][fg16] |
| 54 | History | Local to each device; never syncs. Desktop Home tab searches history; hover to copy or flag. iOS Home lists history by date, newest first. | all | Free | [primary — navigation doc][nav], [sync doc][sync] |
| 55 | Retry / re-transcribe | Re-transcribes the audio saved on the recording device. Desktop: needs a connection, **14-day window**; result replaces the entry and is not auto-pasted; dictionary replacements and casing are not reapplied. "Cannot retry while dictating." | M W i A | Free | [primary — retry doc][retry] |
| 56 | Audio playback and download | Desktop audio is kept 14 days then cleared (text remains). Playback in dictation history shipped in Desktop v1.6.399 (2026-08-05). iOS has playback from History. | M W i | Free | [primary — retry doc][retry], [iOS playback doc][iosplay]; [secondary — releases.sh][relsh] |
| 57 | Local storage policy | Store locally (default) / auto-delete every 24 hours / never store. Never-store deletes existing local history. iOS: "Automatically delete transcripts" toggle. | M W i | Free; org-enforceable | [primary — retry doc][retry]; [secondary — Field Guide ch.21][fg21] |
| 58 | File / audio upload | **Not supported** on any platform or plan: Flow transcribes only live microphone speech and meetings it records itself. | — | — | [primary — upload doc][upload] |

### 2.6 Context awareness and developer features

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 59 | Context Awareness | On by default on Mac, Windows, Linux. Can include app information, on-screen text, conversation text and participants, coding variable and file names; on Mac the focused area's content; text before and after a highlight. Purpose: spell names correctly and match style. Mac needs Accessibility permission; Windows needs none. | M W L | Free | [primary — Context Awareness doc][ctx] |
| 60 | Screenshot context | A separate screen-capture option, **off by default** (the Field Guide calls it "Screen OCR": a full-display screenshot used to extract proper nouns, stripped on upload). **[2nd pass]** Several December 2026 reviews agree; others say the current help text describes text-only context and no longer mentions screenshots. Check the toggle in a live install. | M W | Free | [primary — Context Awareness doc][ctx]; [secondary — Field Guide ch.9, ch.21][fg21] |
| 61 | App categories for context | AI, Email, Work messaging, Personal messaging, Document, Other. Dictation proceeds without app info if the app is not recognised. | M W | — | [primary — Context Awareness doc][ctx] |
| 62 | Turning it off | Flow still reads text immediately around the cursor but uses it only on-device; name and dictionary words are still sent; app name and website domain may still drive formatting. Enterprise admins can disable for everyone. | M W | — | [primary — Context Awareness doc][ctx], [is-it-safe page][safe] |
| 63 | Variable recognition | Reads code symbols from the IDE so "clear pasteboard" becomes `clearPasteboard`. Works in Cursor, Windsurf and standard VS Code (not VS Code Insiders). Off by default; Settings → Vibe coding. | M W | Free | [primary — IDE doc][ide]; [secondary — Field Guide ch.14][fg14] |
| 64 | File tagging | Say a filename ("index dot ts") or "tag/at" + name; Flow attaches the file in **Cursor and Windsurf AI chat panels only**. Multiple files per dictation. Not in terminals; not in VS Code/Copilot. Launched 2025-07-30. | M W | Free | [primary — IDE doc][ide], [file-tagging post, 2025-07-30][filetag] |
| 65 | Terminal and CLI handling | Direct paste in common terminals; long dictations into **Claude Code and Codex CLIs** are pasted in plain-text parts on Mac; WSL/SSH/tmux need Paste last transcript. | M W | Free | [primary — IDE doc][ide], [Linux/WSL/terminal doc][wsl]; [secondary — Field Guide ch.14][fg14] |
| 66 | Clipboard hygiene | Dictated text is marked concealed so clipboard managers skip it; previous clipboard is restored after paste (not for files, PDFs, audio). | M W | Free | [secondary — Field Guide ch.14][fg14] |

### 2.7 Languages, audio, feedback

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 67 | Language coverage | "100+ languages". **One language per dictation, not per word.** Auto-detect on Mac, Windows, iOS; it can identify **23** languages from speech (others must be selected by hand; third-party reviews name Urdu, Hebrew, Tamil, Bengali and Ukrainian, and the first pass's "Greek" was not corroborated). Full punctuation and capitalisation for 33 languages. Settings → General → (Dictation) Languages. | M W i (A without auto-detect per Field Guide) | Free | [primary — multi-language doc][lang]; [secondary — Field Guide ch.13][fg] |
| 68 | Variants | British English, Canadian English (desktop only), Swiss German, Simplified/Traditional Chinese, Cantonese, **Hinglish** (mixed Hindi-English, never auto-detected). | M W i | Free | [primary — multi-language doc][lang] |
| 69 | Translation | No speak-in-one-language, output-in-another mode found. Translation exists only as a Command Mode edit of selected text (desktop, paid) and as live-transcript translation in Notetaker. | — | — | [primary — multi-language doc][lang], [Notetaker languages doc][ntlang]; [secondary — Dictāta comparison][dictata] |
| 70 | Whisper / discreet dictation | Marketed as whispering "just as accurately as normal speech" with a close mic; the docs describe **no dedicated toggle**, only mic placement (speak ~1 cm from the mic), manual mic selection and turning sounds off. | all | Free | [primary — mic guide][mic], [microphones page][mics], [open-office page][office] |
| 71 | Microphone selection | Desktop picker (Settings → General → Microphone, or right-click the bar): Auto-detect, built-in, externals, live level meter. AirPods flagged with a warning. Virtual and routing devices (Krisp, NVIDIA Broadcast, BlackHole, VDI redirects) selectable since v1.6.580. iOS: only a "Use Built-In Mic" toggle. | M W / i | Free | [primary — What's new][wn], [mic guide][mic]; [secondary — Field Guide ch.18][fg18] |
| 72 | Silence warnings | Flat waveform and "No audio received" after 5 s of silence; "Microphone is not working" after 15 s. | M W | Free | [secondary — Field Guide ch.18][fg18] |
| 73 | Sound feedback | Desktop: "Dictation and notification sounds" in Settings → System → Sound, on by default (start, stop, paste, alert). iOS: Settings → Interaction sounds, on by default; keyboard start/stop sounds added 2026-11-27. **Android: sounds cannot be turned off.** | M W i A | Free | [primary — mic guide][mic], [What's new, 2026-11-27][wn] |
| 74 | Mute other audio | "Mute music/all audio while dictating": off by default on Mac, on by default on Windows. iOS does not pause background audio. | M W | Free | [primary — auto-mute doc][mute], [iOS background audio doc][iosbg]; [secondary — Field Guide ch.18][fg18] |
| 75 | Haptics | iOS: haptic when the streak drawer opens after a dictation. (Android: vibration with the ~4-minute warning.) No haptic settings documented. | i A | Free | [secondary — Field Guide ch.5][fg5]; [primary — 20-minute doc][long] |
| 76 | Accessibility | Keyboard navigation, focus rings, VoiceOver / NVDA / JAWS / TalkBack tested, reduced-motion respected; known gaps in the Hub top bar and icon-only buttons. | all | Free | [primary — accessibility doc][a11y]; [secondary — Field Guide ch.2][fg2] |

### 2.8 Stats and gamification

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 77 | Insights (desktop only) | WPM gauge with percentile against keyboard typists (~52 WPM baseline), "Corrections by Flow", lifetime words with month-over-month badge, usage by category (personal messages, work messages, emails, AI prompts, documents, other), streak heatmap with current and longest streak. Not available on iOS or Android, though mobile dictation feeds the totals. | M W | Free | [primary — Usage tab doc][usage]; [secondary — Field Guide ch.22][fg22] |
| 78 | Share cards | One-click sharing of speed, streak or Voice Profile; meeting topics and people are never included. Nine card types per the Field Guide. | M W | Free | [primary — What's new][wn]; [secondary — Field Guide ch.22][fg22] |
| 79 | Voice Profile | Personalised summary (persona, peak time, catch phrase, most-used word) built from locally stored transcripts; hidden under auto-delete or never-store. | M W | Free | [secondary — Field Guide ch.22][fg22], [savi.fyi product notes, 2026-11-10][savi] |
| 80 | Leaderboard | Team ranking by total words, WPM, streak, desktop words, mobile words; refreshed hourly; admins can hide it. Extended to Pro teams in Nov 2026. | M W | Pro teams and above | [primary — What's new, Nov 2026][wn]; [secondary — Field Guide ch.22][fg22] |
| 81 | Insights redesign | Mid-December 2026: one page ("Your Flow") combining dictation and meeting stats — streak calendar, meeting time captured by Notetaker, dictation speed vs typing. | M W | Free | [primary — What's new, 2026-12-15][wn]; [secondary — Releasebot, 2026-12-18][relbot] |
| 82 | iOS nudges | In-keyboard cards: word-limit warnings, first-week streak (5 days in 7), milestones, Action Button setup prompt. | i | Free | [primary — iOS notifications doc][iosnotif]; [secondary — Field Guide ch.5][fg5] |

### 2.9 iOS specifics

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 83 | Keyboard extension | Flow is a third-party keyboard. Needs **Full Access**, microphone permission and a signed-in account. iPhone on iOS 18.3+, or the native iPad app. | i | Free | [primary — keyboard setup doc][ioskb], [system requirements][sysreq] |
| 84 | Start Flow / swipe-back | The keyboard needs the Flow app to hold the audio session. Since iOS 26.4, tapping "Start Flow" no longer returns automatically; the user swipes back. Lockdown Mode shows a Start button instead of the mic. | i | — | [primary — iOS 26.4 doc][ios264], [keyboard setup doc][ioskb] |
| 85 | Session behaviour | 5-minute cap. If the keyboard is hidden, text is inserted only if the user returns to the same app within **3 seconds**, otherwise it stays in History. Recording continues when locked or in another app, with a stop control on the Lock Screen and Dynamic Island. An idle-session auto-stop setting ("Disable Flow after": Never, 1 hour, 15 min, 5 min default, Immediately). | i | — | [primary — orange-dot doc][orange], [keyboard setup doc][ioskb], [shortcuts doc][iossc], [20-minute doc][long] |
| 86 | Continuous Dictation | Keep dictating while switching apps. Off by default; setting in General; iOS 2.0.9+; closing the Flow app ends the dictation. Shipped in early December 2026: 2026-12-10 per the What's new excerpt, about 2026-12-03 per Releasebot (date unresolved). | i | Free | [primary — What's new, 2026-12-10][wn]; [secondary — Releasebot][relbot] |
| 87 | System entry points | Action Button (six shortcuts), six auto-installed Siri Shortcuts, Back Tap, two Control Center controls, Lock Screen widget, Live Activity. Starts from these need Live Activities enabled. | i | Free | [primary — iOS shortcuts doc][iossc], [Action Button doc][action] |
| 88 | Field handling | Auto-switches to the system keyboard for number, phone, decimal and email-address fields. Some corporate Outlook setups block third-party keyboards; workaround is Quick Dictation to Clipboard. | i | — | [secondary — Field Guide ch.5, ch.15][fg5] |
| 89 | Typing keyboard | Real QWERTY with autocorrect, auto-capitalisation and hold-to-accelerate delete (one character per tap, whole words after ~2 s). iPhone text-replacement shortcuts expand since ~2026-12-19. No swipe typing found. | i | Free | [primary — What's new][wn]; [secondary — Releasebot][relbot], [Quill Flow comparison, Aug 2026][quill] |
| 90 | Offline fallback | A help article is titled "Turtle mode on iOS: on-device drafts and tap to insert"; a secondary source says an on-device draft is made only when the cloud is unreachable. Body not retrieved. **[2nd pass]** That secondary source is a GitHub issue in another open-source project that paraphrases the article without quoting it. | i | unknown | [primary — article slug only][turtle]; [secondary — third-party GitHub issue][voxmd]; see §8 |

### 2.10 Teams, enterprise, privacy, integrations

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 91 | Team workspace | Invite teammates, centralised billing, user management; each teammate gets 14 days of Pro before billing. | all | Pro | [primary — plans doc][plans] |
| 92 | SSO | SAML 2.0 (Okta, Microsoft Entra ID, Google Workspace, OneLogin); "Enforce SSO" blocks other sign-in methods. | all | Growth and above | [primary — plans doc][plans]; [secondary — Field Guide ch.23][fg23] |
| 93 | Enterprise IT | SCIM provisioning, audit logs (exportable; API and SIEM connectors described as in progress), MDM deployment (Jamf, Kandji, Intune, Group Policy; update cadence policy), domain capture via DNS TXT, IP allowlist (≤64 CIDR ranges), cost centres, free IT Admin seats. | all | Enterprise | [primary — enterprise privacy page][entpriv], [pricing][pricing]; [secondary — Field Guide ch.23][fg23] |
| 94 | Admin data controls | Org-wide Context Awareness on/off, enforce zero data retention, local storage policy (normal / 24 h / never), disable Scratchpad, Notetaker on/off. | all | Growth / Enterprise | [primary — disable-Scratchpad doc][noscratch], [What's new][wn]; [secondary — Field Guide ch.23][fg23] |
| 95 | Team insights | Admin dashboard: time saved (vs 40 WPM typing), money saved (salary slider $20–$300/h, default $100), AI prompt quality (vs an 8-word typed prompt), per-member table, CSV export capped at 100,000 rows. Advanced dashboards need Enterprise. | web | Enterprise (preview on Pro) | [secondary — Field Guide ch.23][fg23]; [primary — pricing][pricing] |
| 96 | Model-training control | "Improve the model for everyone" (formerly "Privacy Mode"). **On by default for Free and Pro**, with an opt-out in onboarding; disabled and locked for Enterprise (reviews say Growth too). Off withholds audio, transcripts and edits from training, but metadata (word count, duration, app, URL, timestamp, mic, language, edit stats) is still uploaded. **[2nd pass]** Corroborated by several independent reviews quoting the help centre; one review reads Wispr's privacy policy (dated 2026-08-19) as describing training as opt-in; the two texts were not compared here. | all | all | [primary — data-controls page][datactl], [privacy settings doc][priv]; [secondary — lumevoice, sprecho, tl;dv reviews, see Verification log] |
| 97 | Dictation cloud storage | Separate switch (introduced as "Cloud Sync" on 2026-06-17). Off means audio is discarded after processing rather than stored. Independent of the training switch. | M W i | all | [primary — privacy settings doc][priv], [What's new, 2026-06-17][wn] |
| 98 | Zero data retention | Org-level "Enforce zero data retention". | all | Growth / Enterprise | [primary — privacy settings doc][priv] |
| 99 | HIPAA | Signed BAA on Growth and Enterprise makes dictation and Notetaker "HIPAA-ready"; Free, Pro and Student have no BAA. Accepting the BAA turns MCP connectors off (admin can re-enable). | all | Growth and above | [primary — pricing / business pages][pricing], [HIPAA doc][hipaa] |
| 100 | Certifications | SOC 2 Type I completed April 2026 (A-LIGN). A Wispr [safety article][safe], as extracted, dates a new SOC 2 Type II report to 2026-08-31. Wispr's security documentation, as relayed by the Field Guide and two independent reviews, says the company "proactively invalidated" its earlier Type II report and ISO 27001 certificate in March 2026 because of concerns at its original auditor, not because of findings about its own controls **[2nd pass: reworded and attributed]**. ISO 27001 status is worded differently on different Wispr pages. No report was seen | — | — | [primary — enterprise privacy page][entpriv]; [secondary — Field Guide ch.21][fg21], [getroutines.ai][getroutines], [kintal.co][kintal] |
| 101 | Data location | All customer data processed and stored in the United States; no EU region, no on-prem, no customer-managed keys. TLS 1.2+ in transit, AES-256 at rest; no voiceprints. | — | — | [secondary — Field Guide ch.21][fg21], [sprecho GDPR guide][sprecho] |
| 102 | Voice Interface API | Wispr publishes documentation for a speech API. The docs say it is **not currently offered generally** and that Wispr works with selected partners. Technical details are left out here: Just Talk does not use it | — | partners | [primary — API docs][api] |
| 103 | MCP connector | Read-only MCP server exposing meetings, summaries, briefs, Scratchpad notes and connected calendar to Claude, ChatGPT and other MCP clients. **Not dictation history.** Needs Notetaker and cloud sync. | — | Pro (per pricing tracker) | [primary — MCP doc][mcp]; [secondary — PricingSaaS, 2026-12-01][psdec] |

### 2.11 Notetaker (new product, 2026)

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 104 | Bot-free meeting recorder | Records Zoom, Google Meet, Teams, Slack huddles and in-person meetings from the device; no bot joins. Live transcript, then a re-read of the full recording for the final summary by topic with decisions and owners. | M (Aug 5), W (Sep 15), i (Nov 18), L (Dec 16); Android "coming soon" (one outlet reports 2027) | Free with limits | [primary — Notetaker post][ntpost], [Windows post][ntwin], [iPhone post][ntios], [Linux post][linux]; [secondary — 9to5Mac, 2026-08-05][9to5nt] |
| 105 | Settings | "Automatically detect any call" on by default; "Start Notetaker automatically" off; max length 30 min / 1 h / **2 h default** / 3 h; "Stop when call ends" on. 21 languages, auto-detected. | M W | — | [primary — Notetaker settings doc][ntset], [Notetaker languages doc][ntlang] |
| 106 | Briefs, Ask, sharing | Pre-meeting briefs from Gmail, Slack, past notes and the web with source links; "Ask Wispr" answers across meeting history with citations; share by link or email; folders (Oct 2026) and filing by natural-language request (Dec 2026); Otter transcript import (2026-09-04); slides captured from Google Meet screen shares. | M W i | Free / Pro | [primary — Notetaker pages][ntpost], [What's new][wn] |
| 107 | iPhone scope | Records conversations in the room only, not phone or video calls; starts from widgets or the Action Button; keeps recording when locked. | i | Free | [primary — iPhone post][ntios], [What's new][wn] |
| 108 | Retention | Free: last 30 days of meetings accessible; Pro: unlimited history. **[2nd pass]** Whether Free recording is unlimited is disputed: trackers report the pricing page changed to "Unlimited meetings · 30-day meeting history" in late November 2026, while Wispr's own FAQ and recent guides still describe a weekly meeting limit (one outlet cites 50 recorded meetings a week). Uploaded meeting audio kept 7 days by default (stated on a Wispr Notetaker marketing page; the Notetaker settings doc did not confirm it). | — | Free / Pro | [primary — plans doc][plans], [pricing FAQ][pricing], [Notetaker pages][ntpost] |

### 2.12 Speech models

| # | Feature | Exact behaviour | Platforms | Plan | Source |
|---|---|---|---|---|---|
| 109 | Canto | First in-house model, announced 2026-09-17. That every user was moved to it on that day rests on the What's new excerpt and one blog; the announcement itself does not say so **[2nd pass]**. Wispr-reported 3.4% WER on 9.8 hours of English Flow dictation from 2,300+ speakers (Wispr's own evaluation). | all | all | [primary — Wispr on X][cantox], [What's new, 2026-09-17][wn]; [secondary — BenchLM][benchlm] |
| 110 | Canto-2 | Rolled out from 2026-11-24, Americas first. Wispr-reported: English WER 3.16% → 2.73% (~2.7%); average across 14 languages 9.9% → 6.3%; recall of hard dictionary terms 41% → 69%. All numbers are Wispr's own tests. | all | all | [primary — Canto-2 post][canto2]; [secondary — 9to5Mac, 2026-11-25][9to5c2], [FourWeekMBA][fwmba] |

### 2.13 App structure, settings map and system requirements

| # | Item | Detail | Platforms | Source |
|---|---|---|---|---|
| 111 | Desktop "Hub" | Main window with a left sidebar: Home (searchable transcript history; hover an entry to copy or flag), Dictionary, Snippets, Style(s), Scratchpad/Notes, Insights, Transforms, Notetaker; Settings and Help at the bottom. Dark, Light (default) or System theme since 2026-10-19. | M W | [primary — navigation doc][nav], [What's new][wn]; [secondary — savi.fyi product notes on Mac v1.6.1457, 2026-11-10][savi] |
| 112 | Desktop settings map | General → Shortcuts, Microphone, Languages. System → Sound, "Show Flow Bar at all times", launch at login, Scratchpad open behaviour, Extras (auto-add to dictionary). Vibe coding → Variable recognition, File tagging. Experimental → Command Mode, "press enter", bulk import. Data and Privacy → model improvement, cloud storage, Context Awareness, local storage policy. Account → Plans and Billing. | M W | [inference] assembled from the official docs cited in rows 4, 11, 43, 46, 59, 63, 73 and 96, plus [secondary — Field Guide][fg] |
| 113 | Menu-bar / tray app | On Mac Flow lives in the menu bar only (no Dock icon, not in Cmd+Tab) and launches at login; on Windows it sits in the system tray. Tray menu has a Languages submenu. The macOS menu bar can show the next meeting and free time. | M W | [secondary — Field Guide ch.4, ch.13][fg]; [primary — menu-bar meeting doc][menubar] |
| 114 | iOS app | Side menu (profile, Settings, help); Home with history grouped by date; tabs for Style, Scratchpad and (since 2026-11-18) Notetaker. | i | [primary — navigation doc][nav], [iPhone post][ntios] |
| 115 | Permissions | Mac: Microphone and Accessibility required, Screen Recording optional (needed for Notetaker and screenshot context). Windows: microphone only. iOS: keyboard Full Access and microphone. | M W i | [secondary — Field Guide ch.3, ch.4][fg]; [primary — keyboard setup doc][ioskb], [What's new, 2026-12-18][wn] |
| 116 | System requirements | macOS 12+ (Apple Silicon or Intel), 8 GB RAM recommended, ~500 MB. Windows 10/11 **x64 only** (ARM/Snapdragon unsupported), 8 GB RAM, ~200 MB; Notetaker on Windows needs 16 GB RAM and 2 GB storage. iPhone iOS 18.3+ or the native iPad app. Linux x86_64 only. Chromebooks, VMs and remote desktops unsupported. | M W i L | [primary — system requirements][sysreq] |
| 117 | Sync model | Dictionary, snippets, language and style preferences follow the account. Shortcuts, microphone, sounds, pins, stars, cleanup level, custom transform slots and history are per device. | all | [primary — sync doc][sync]; [secondary — Field Guide ch.7, ch.8, ch.10][fg] |
| 118 | Service status | In-app incident banners and slow-dictation notifications; public status page (added 2026-05-01). | M W | [primary — status alerts doc][status]; [secondary — toolfolio][toolfolio] |

### 2.14 Reception

- Wispr, announcing Canto (Sep 2026), reported a 3.4% word error rate on 9.8 hours of English Flow dictation from more than 2,300 speakers, "the lowest among the models we tested". It is the company's own evaluation. [primary — [Wispr Flow on X][cantox]]
- **[2nd pass]** Two user comments on the Notetaker launch quoted in the first pass could not be re-found and have been removed.
- tl;dv, a competitor in meeting notes, tested Flow against Apple Dictation on 2026-12-20 and reported that Flow won every run on Mac and iPhone (9 of 12 planted names and numbers on the Mac against Apple's 6), reaching 11 of 12 once three dictionary words were added, and that neither tool ever wrote "tl;dv" correctly. It is a vendor-run test with ten scripted readings. [secondary — [tl;dv review][tldv]]

App Store review pages could not be opened, so no store reviews are quoted here.

---

## 3. Pricing

### 3.1 Current plans (Dec 2026)

| Plan | Monthly | Annual | What it adds | Source |
|---|---|---|---|---|
| **Free** (formerly "Flow Basic") | $0 | $0 | Limited weekly dictation in any app on Mac, Windows, iOS, Android; Dictionary, Snippets, Styles, History; Notetaker with 30-day history | [primary — plans doc][plans] |
| **Pro** | $15 / user | $144 / user ($12/mo) | Unlimited dictation, unlimited Notetaker history, Command Mode and Transforms, early features, priority support, teammate invites, central billing | [primary — plans doc][plans], [Command Mode doc][cmd] |
| **Growth — Limited seat** | $23 / user | $216 / user ($18/mo) | SAML SSO, multiple email domains, member administration, org-wide privacy and HIPAA controls. **Notetaker scope disputed [2nd pass]:** the help-centre plans doc is reported to describe this seat as dictation only; trackers and reviews of the December pricing page say it includes Notetaker with 30 days of history | [primary — plans doc][plans]; [secondary — PricingSaaS, 2026-12-07][psw50], [UsagePricing, 2026-12-01][usagep], [independent pricing review][pricingreview] |
| **Growth — Full seat** | $33 / user | $312 / user ($26/mo) | The above plus unlimited Notetaker history (one review adds Gmail/Slack/Notion connectors and note sharing); seats can be mixed | same |
| **Enterprise** | custom | custom | SCIM, audit logs, MDM, domain capture, advanced dashboards, dedicated support, bulk discounts | [primary — pricing][pricing], [enterprise privacy][entpriv] |

Prices are fixed per currency in 24 currencies rather than converted from USD. [primary — [pricing][pricing]]

**[2nd pass]** The pricing page headlines the annual-billing rates (Pro $12, Growth $18 / $26 per user per month); the monthly-billing figures in the table ($15, $23, $33) come from the plans doc and third-party pricing guides. The annual totals are consistent with both ($144 = 12 × $12, $216 = 12 × $18, $312 = 12 × $26).

### 3.2 Free-tier limits

| Platform | Soft limit (slower after) | Hard cap (blocked) | Source |
|---|---|---|---|
| Mac / Windows | 2,000 words/week | 5,000 words/week | [primary — free-tier doc][free] |
| iOS | 550 (current doc) — 1,000 (Q2 2026) | 750 (current doc) — 1,500 (Q2 2026) | [primary — free-tier doc][free]; [secondary — Field Guide ch.19][fg19] |
| Android | 1,000 (current doc); an older version says 2,500 | 1,500 (current doc); older version 3,000. Launch-era coverage and some blogs describe Android as unlimited on Free; the current help-centre table does not support that **[2nd pass]** | [primary — free-tier doc][free]; [secondary — Willow blog][willow], [dictaflow][dictaflow] |

- Reset: Sunday 23:45 UTC. The desktop app may show "Sunday, 12 a.m. PT", but the UTC schedule governs *(corrected 2026-12-24, addendum 13)*; unused words do not carry over. [primary — [free-tier doc][free]; secondary — [Field Guide ch.19][fg19]]
- One-time bonus: the first time a qualifying new desktop user hits 2,000 words, the cap is raised by 8,000 to 10,000 for that week. [secondary — [Field Guide ch.19][fg19]]
- Desktop and mobile counters are separate; the current doc says iOS and Android share one mobile total. [primary — [free-tier doc][free]] **[2nd pass]** A shared mobile total does not square with separate iOS (550/750) and Android (1,000/1,500) rows in the same doc; the second-pass searches returned both sets again and could not resolve which applies. Do not design around a specific mobile number.
- The docs say limits vary by platform and account and can change without an app update. [primary — [free-tier doc][free]]
- Session caps (20 min desktop, 5 min mobile) apply to every plan. [primary — [20-minute doc][long]]

### 3.3 Trials, discounts, referrals

- **Trial:** historically a 14-day Pro trial for new users. A pricing tracker reports the automatic trial on signup was removed and new signups land on Free; the help article slug itself reads "remove-desktop-trial-experiment". Each invited teammate still gets 14 days of Pro. [secondary — [PricingSaaS][ps]; primary — [free-tier doc][free], [plans doc][plans]] **[2nd pass]** Two more third-party pricing guides date the change to August 2026 and limit it to most new solo desktop signups (referred users 30 days, verified students 90 days, team invites 14 days); other guides, and reportedly the pricing page, still describe a 14-day default. Unresolved.
- **Students:** 50% off Pro; the help centre describes $7.50/month or $6/month billed annually and a ~90-day trial. App Store student plans reported at $7.49/month or $72/year. [primary — [pricing][pricing]; secondary — [Field Guide ch.19][fg19], [Blip pricing post][blip]]
- **Educators:** 40% off. Other verified categories: non-profit, accessibility, military, senior. One promo code at a time; discounts cannot be applied to App Store subscriptions. [primary — [pricing][pricing]; secondary — [Field Guide ch.19][fg19]]
- **Referral:** friend gets a 30-day Pro trial; referrer earns one free month once the friend dictates 2,000 words or upgrades. [secondary — [Field Guide ch.19][fg19]]
- **App Store:** Pro $15.00/month, $143.99/year, and a weekly plan at $4.49 (App Store only); student $7.49/month or $72.00/year. [secondary — [Blip pricing post][blip]] **[2nd pass]** The same five prices appear in the search summary of the US [App Store listing][appstore]'s in-app purchases, so these are now corroborated (still read indirectly).

### 3.4 What is gated behind payment

Unlimited words; Command Mode; Transforms and custom prompts; bulk import; the Experimental settings page; two Polish rules; unlimited Notetaker history; MCP/app connectors; team workspace. [primary — [Command Mode doc][cmd], [bulk import doc][bulk], [plans doc][plans]; secondary — [Field Guide ch.8, ch.12][fg12], [PricingSaaS][psdec]]

Not gated: transcription accuracy (same engine on every tier), Dictionary, Snippets and History [secondary — [Field Guide ch.19][fg19]]. Styles, Scratchpad, Insights, variable recognition and file tagging are listed as free on the strength of the "Free" entries in rows 34, 51, 63, 64 and 77, not because Field Guide ch.19 says so **[2nd pass: attribution narrowed]**. [inference]

### 3.5 Pricing history

| Date | Change | Source |
|---|---|---|
| 2025-03-12 | Flow Basic $0; Flow Pro $15 / $12 annual; Flow Teams $12 / $10 annual with 3-seat minimum. An Enterprise list price of $24/user/month is given by the trackers only and could not be corroborated **[2nd pass: unverified]** | [secondary — Halopen][halopen], [PricingSaaS][ps] |
| 2025-11-07 | Teams tier folded into Pro ("Flow Pro is now for teams too"); the old Teams plan had required upfront payment and three seats **[2nd pass: date from Wispr's changelog]** | [primary — roadmap changelog entry, 2025-11-07][teamspro]; [secondary — PricingSaaS][ps] |
| 2025-11-23 | 14-day Pro trial shown; Enterprise price hidden | [secondary — Halopen][halopen] |
| 2026-08-28 | Growth published at $23 / $18 annual; "most Enterprise features without a sales call" | [primary — What's new][wn]; [secondary — Halopen][halopen] |
| 2026-09-14 | Growth with unlimited Notetaker at $33 / $26 annual | [secondary — Halopen][halopen] |
| Nov 2026 | Pricing page wording for Free Notetaker reported to change from "limited" to unlimited meetings with 30-day history; Wispr's FAQ and guides still describe a weekly meeting limit (row 108) | [secondary — PricingSaaS][ps] |
| 2026-12-01 to 12-07 | Growth split into Limited ($18) and Full ($26) seats; MCP and app connectors added to Pro | [secondary — PricingSaaS][psdec], [PricingSaaS week 50][psw50] |

One search excerpt of the What's new page attached "March 31, 2026" to an entry about meeting summaries and the self-serve Growth plan. Notetaker did not exist until August 2026, so I treat that date as a parsing error and use 2026-08-28. [inference]

---

## 4. Dated timeline of major releases

| Date | Release | Source |
|---|---|---|
| 2021 | Wispr founded to build a silent-speech wearable. (The Field Guide, citing Wispr's security FAQ, gives 2023 as the founding year of Wispr AI, Inc., the Delaware corporation.) | [secondary — Wikipedia][wiki], [Field Guide ch.21][fg21] |
| 2024-07 | Hardware work stopped; pivot to Flow (by 2024-07-18 according to a company post on Product Hunt) | [secondary — insnaps][insnaps], [company post on Product Hunt][phpivot] |
| 2024-09-30 | Flow launches on Mac, announced with a $12M raise (some sources date the launch to October 2024) | [secondary — Product Hunt][ph], [press release, 2024-09-30][vca] |
| 2025-03-12/13 | Windows app; Command Mode already present | [secondary — TalkAndroid, 2025-03-13][talkandroid], [Product Hunt][ph] |
| 2025-06-03 | iOS keyboard app | [secondary — TechCrunch][tcios] |
| 2025-06 | $30M Series A (Menlo Ventures) | [secondary — aiwiki][aiwiki], [Sacra][sacra] |
| 2025-07-30 | File tagging in Cursor | [primary — post][filetag] |
| 2025-11 | $25M extension led by Notable Capital; the $700M valuation is reported by Sacra and The Bridge, not announced by the company | [secondary — aiwiki][aiwiki], [Sacra][sacra], [TechCrunch, 2025-11-20][tcnotable] |
| late 2025 | Questions about screen context **[2nd pass: reworded]**. The Field Guide says the screen-capture part of Context Awareness "drew scrutiny in late 2025" over how clearly it was disclosed. Against that: the current docs describe screenshot capture as a separate option, off by default (row 60). Other accounts of the episode could not be traced to a primary source and are not repeated here. | [secondary — Field Guide ch.21][fg21]; [primary — Context Awareness doc][ctx] |
| 2026-02-23 | Android app | [secondary — TechCrunch][tcandroid] |
| 2026-03 | 20-minute desktop sessions, one-click language switching, iOS style controls (month per a newsletter roundup; one third-party review found in the second pass also dates the 20-minute change to March 2026. A blog that puts it in October 2026 is contradicted by the June 2026 Field Guide, which already documents the 20-minute cap) | [secondary — TWIATA week 14][twiata], [Field Guide ch.2][fg2] |
| 2026-03 | "Master Plan" post: voice actions being prototyped with power users | [primary — post][master] |
| 2026-03 / 04 | Change of auditor: Wispr says it invalidated its earlier SOC 2 Type II / ISO 27001 certificates itself; SOC 2 Type I completed with A-LIGN (row 100) | [secondary — Field Guide ch.21][fg21], [getroutines.ai][getroutines], [kintal.co][kintal] |
| 2026-05-01 | Transforms (beta), Scratchpad replaces Flow Notes (v1.5.113), status page, iOS Action Button "Quick Dictation to Notes". The v1.5.113 contents are corroborated by releases.sh; the exact date is not | [primary — What's new][wn]; [secondary — toolfolio][toolfolio], [releases.sh][relsh] |
| by 2026-06 | Insights page (Your Usage, Leaderboard, Your Voice) live on desktop; exact launch date not established | [secondary — Field Guide ch.22][fg22] |
| 2026-06-10 | Flow Hub UI in four new languages (date from a search excerpt; medium confidence) | [primary — What's new][wn] |
| 2026-06-17 | Cloud Sync setting alongside Privacy Mode | [primary — What's new][wn] |
| 2026-06-24 | Model-regression fix after a summer accuracy dip; A/B tests and wider benchmarks before model releases (date medium confidence) | [primary — What's new][wn]; [secondary — Medium, Products With Good Taste][medium] |
| 2026-08-05 | **Notetaker** on Mac; audio playback in history (v1.6.399) | [primary — post][ntpost]; [secondary — 9to5Mac][9to5nt], [releases.sh][relsh] |
| 2026-08-17 | $280M Series B at $2B (Menlo Ventures); total funding about $361M | [primary — Wispr Series B post][seriesb]; [secondary — Fortune, 2026-08-17][fortune], [Wikipedia][wiki] |
| 2026-08-21 | v1.6.580: virtual/routing mics; more audit-log events | [secondary — releases.sh][relsh] |
| 2026-08-28 | Self-serve Growth plan | [primary — What's new][wn] |
| 2026-09-04 | Otter import; desktop updates wait until idle | [primary — What's new][wn] |
| 2026-09-15 | Notetaker on Windows | [primary — post][ntwin] |
| 2026-09-17 | **Canto** announced ("for all users" per the What's new excerpt; not independently confirmed) | [primary — What's new][wn]; [secondary — BenchLM][benchlm] |
| 2026-09-28 | Scratchpad sync independent of cloud storage | [primary — What's new][wn] |
| 2026-10 | Notetaker folders (Oct 16), dark mode (Oct 19), speaker detection and @-mentions (Oct 30) | [primary — What's new][wn]; [secondary — hodapress][hoda], [releases.sh][relsh] |
| 2026-11-18 | Notetaker on iPhone | [primary — post][ntios] |
| 2026-11-24 | **Canto-2** | [primary — post][canto2]; [secondary — 9to5Mac][9to5c2] |
| 2026-11-27 | iOS keyboard start/stop sounds; Meet slide capture on Mac | [primary — What's new][wn] |
| 2026-12-01/07 | Growth Limited/Full seats; MCP on Pro | [secondary — PricingSaaS][psdec] |
| 2026-12-10 | Continuous Dictation on iOS (Releasebot dates it about 2026-12-03) | [primary — What's new][wn]; [secondary — Releasebot][relbot] |
| 2026-12-15 | Insights redesign with meeting stats ("Your Flow"); Logitech device support (the Logitech part is confirmed by Logitech's own blog) | [primary — What's new][wn]; [secondary — Releasebot][relbot], [Logitech blog][logi] |
| 2026-12-16 | **Linux** app (Ubuntu 22.04+, Fedora, Debian, Mint 22, Arch; x86_64 only) | [primary — post][linux] |
| ~2026-12-19 | iPhone text replacement; improved meeting search | [secondary — Releasebot][relbot] |

**Not found in 2026:** any hardware product, anything named "Flow Lens", a shipped autonomous agent, file transcription, or an offline mode. Voice actions remain a stated roadmap item. [primary — [Master Plan][master], [upload doc][upload]; secondary — [AI for Work newsletter][aifw]]

---

## 5. What the mature platforms still do not do

These are the gaps a challenger can use. Each is documented, not assumed.

1. **No offline dictation**; US-only cloud processing. [secondary — [Field Guide ch.21][fg21]]
2. **One language per dictation**; no code-switching inside an utterance; no translate-on-dictate. [primary — [multi-language doc][lang]]
3. **Cleanup is global**; no per-app or per-dictation level. [secondary — [Field Guide ch.7][fg7]]
4. **Styles are fixed presets, English only** (four, plus Gen Z outside Android) *(corrected 2026-12-24, addendum 13)*. [primary — [Styles doc][styles]]
5. **Command Mode and Transforms are desktop-only and paid**; in-place editing is described as not currently working on iOS. [primary — [Command Mode doc][cmd]]
6. **History never syncs** and desktop audio lasts 14 days. [primary — [sync doc][sync], [retry doc][retry]]
7. **Dictionary is capped at 200 entries per dictation.** [primary — [Dictionary doc][dict]]
8. **No file or audio upload.** [primary — [upload doc][upload]]
9. **No public API**; the only open integration is a read-only MCP server for meetings. [primary — [API docs][api], [MCP doc][mcp]]
10. **Model training is on by default** for Free and Pro, with an opt-out shown in onboarding. [primary — [data-controls page][datactl]; corroborated by independent reviews in the second pass]
11. **Short mobile sessions** (5 minutes). [primary — [orange-dot doc][orange]]
12. **Sequential pipeline**: no new dictation while the last one processes. [secondary — [Field Guide ch.2][fg2]]
13. **Windows on ARM unsupported**; the Windows client is Electron. Third-party memory figures exist, but Wispr publishes none and none was checked here, so no number is given. [primary — [system requirements][sysreq]; secondary — [Field Guide ch.3][fg]]
14. **Free-tier limits are hard to predict**: a soft slowdown, a hard cap, and numbers that differ by page and can change without an app update. [primary — [free-tier doc][free]]

---

## 6. Conflicts between sources (verify before relying on them)

| Topic | Version A | Version B | My read |
|---|---|---|---|
| Auto Cleanup levels | None / Light / Medium / High, Medium default (Field Guide, Q2 2026; roadmap page) | None / Light / Medium, High retired, Light default ([current help article][ac]) | B is current; a November 2026 product write-up also shows a "three-step cleanup dial" ([savi.fyi][savi]). [inference] |
| iOS free cap | 1,000 soft / 1,500 hard (Q2 2026) | 550 soft / 750 hard (current doc) | Limits were tightened or vary by account; unverified. |
| Android free cap | 1,000 / 1,500; 2,500 / 3,000; "unlimited for a limited time" | — | Second-pass searches found the current help-centre table at 1,000 / 1,500 (shared with iOS); "unlimited" looks like launch-era messaging repeated by third parties. Still read indirectly. |
| Growth launch | "2026-03-31" in one excerpt of What's new | 2026-08-28 on What's new and two trackers | A is almost certainly a mis-parsed date (the same entry mentions meeting summaries, which did not exist before August). [inference] |
| Insights page date | Present by Q2 2026 with Your Usage / Leaderboard / Your Voice tabs (Field Guide) | Excerpts of What's new attach "new Insights page" text to May 1, July 2 and Dec 15, 2026 | Insights existed by June 2026; the meeting-time version is the Dec 15 redesign. Intermediate dates are unreliable. [inference] |
| Windows push-to-talk default | Ctrl+Win (Field Guide, most community guides; Field Guide ch.3 says Caps Lock cannot be used) | Caps Lock, with Ctrl+Win selectable at setup or later (current hands-free doc per a second-pass search, page updated mid-December 2026) | B is the current official text; A was true in Q2 2026. Probably changed in late 2026. **[2nd pass]** |
| Growth "Limited" seat | Dictation only, no Notetaker (help-centre plans doc; Wispr's Notetaker cost guide) | Includes Notetaker with 30-day history; Full seat = unlimited history plus connectors (PricingSaaS, UsagePricing, a December review of the pricing page) | Unresolved; UsagePricing itself flags that the help centre and the pricing page disagree. **[2nd pass]** |
| Free Notetaker allowance | Unlimited meetings, 30-day history (pricing page per trackers, late Nov 2026) | "Limited Notetaker" with a weekly meeting limit (Wispr FAQ and recent guides; one outlet says 50 a week) | Unresolved. **[2nd pass]** |
| Continuous Dictation ship date | 2026-12-10 (What's new excerpt) | about 2026-12-03 (Releasebot) | Early December either way. **[2nd pass]** |
| Founding year | 2021 (Wikipedia, press profiles) | 2023 (Wispr security FAQ per Field Guide ch.21) | Probably the difference between the start of the work and the current corporation; not material. **[2nd pass]** |
| Team dictionary tier | Pro includes shared dictionary and snippets (several reviews) | Growth / Enterprise only (one review, Field Guide) | Unresolved; the official pricing page was not readable. |
| "Dictate through any mic" date | 2026-08-21 (v1.6.580, releases.sh) | 2026-10-02 (official page per one search) | Shipped in v1.6.580; the later date may be a restated entry. [inference] |
| Meet slide capture | 2026-10-09 | 2026-11-27 | Unresolved. |
| Command Mode wake phrases | "Hey Flow" / "ask perplexity" at the start of a dictation run as a command when Command Mode is on | Those phrases do not start Command Mode | Two versions of the same help article; unresolved. |
| Scratchpad sync vs cloud setting | Requires Cloud Sync (What's new, May) | Independent of dictation cloud storage (docs, Sep 28 entry) | B is later. [inference] |
| SOC 2 Type II / ISO 27001 | "Available through Trust Center" / "holds a current certification" | "Pending issue" / observation period under way | Wispr's pages word this differently; probably written at different dates. [inference] |
| Transform slots | 9 slots, slot 1 fixed (Field Guide ch.8) | 8 custom + 2 built-in = 10 cards (Field Guide ch.12) | Eight custom transforms is the consistent figure. |
| Personal dictionary size | "40 manually-added entries" in one help article (per Field Guide ch.10) | 1,000-entry imports and 200-per-dictation cap elsewhere | The 40 figure looks stale or scoped to one feature; unverified. |

---

## 7. Design implications for Just Talk

Each item ties to an inventory row. Parity with the row is the floor; the recommendation is where the evidence shows room to do better on Android.

**Core loop**

1. **Match the trigger grammar, then add Android-native triggers.** Wispr's desktop grammar is hold = push-to-talk, double-tap = lock, triple-tap = dismiss, Esc = cancel with undo (rows 1–6). Just Talk's bubble should support tap, long-press, double-tap-to-lock and swipe-to-cancel with undo, and add entry points Wispr's iOS app proves people want: a Quick Settings tile, home and lock-screen widgets, headset-button and volume-key triggers, an assistant-gesture slot, and an ongoing notification with stop/save (rows 85, 87).
2. **Never lose words.** Cover the same needs as Wispr's safety nets: paste-last, copy-last, recover-after-timeout, clipboard fallback plus a scratchpad that opens with the text (rows 7, 14, 53). Add a persistent "last 10 dictations" tray on the bubble.
3. **Remove the session cap.** Mobile is capped at 5 minutes (row 14). Long-form dictation with chunked processing and a visible timer is a direct win.
4. **Allow overlapping dictations.** Wispr blocks a new dictation while processing (row 13). Queue them.
5. **Ship a spoken "send" command.** "Press enter" exists on desktop only (row 8).

**Customisation (the stated differentiator)**

6. **Per-app everything.** Wispr's cleanup level is global (row 16) and Styles map four presets to four categories (row 34). Let users set cleanup level, style, language, dictionary scope and auto-send per app, with category defaults.
7. **User-defined styles.** Wispr has none in the Styles tab (row 40). A style in Just Talk should be a named prompt plus optional writing samples, assignable to apps, working in every language (Wispr is English-only, row 35).
8. **Transforms on the phone.** Custom rewrite prompts are desktop-only and paid (rows 29–32). Offer them from the bubble and from Android's text-selection menu, with a diff and one-tap revert to raw (row 23).
9. **Voice editing of selected text on mobile.** Wispr says this does not work on iOS (row 26). Android accessibility and IME APIs make it feasible.
10. **A real dictionary on the phone.** Wispr Android cannot create replacement rules, star words or bulk import (rows 42, 45, 46). Support all three, plus import/export, and show an auto-learn review queue (row 43).
11. **Snippets with variables.** Wispr snippets are static rich text (rows 48–49). Add placeholders (date, clipboard, cursor position).
12. **Configurable feedback.** On Android Wispr's sounds cannot be turned off (row 73) and haptics are not configurable (row 75). Expose sound set, volume, haptic pattern and a silent mode.
13. **Mic control.** Wispr Android has no mic picker (row 71). Offer per-device preference (built-in, wired, Bluetooth, hearing aid) and a level meter.

**Capabilities Wispr lacks**

14. **Offline and hybrid engines.** No offline mode exists (§5.1). On-device speech recognition with optional cloud polish, and bring-your-own-key, answer both the privacy and the connectivity complaint.
15. **Mixed-language and translate-on-dictate.** One language per dictation and no translation (rows 67, 69).
16. **Audio-file transcription** via the share sheet (row 58).
17. **Explicit whisper mode.** Wispr markets it but ships only mic advice (row 70). A toggle that raises gain and biases the model is a visible feature.
18. **Open automation.** Wispr's API is not generally available (row 102). Intents, a Tasker/automation plugin and an MCP server over the user's own history would be distinctive.
19. **History the user owns.** Searchable, exportable, optional encrypted sync, user-set audio retention, re-run with a different style or model (rows 54–57).

**Trust**

20. **Training off by default, and say so.** Wispr's is reported as on by default for Free and Pro, with an opt-out in onboarding (row 96). Screen context is a sensitive feature for users in general (§4): ask first and show what was read.
21. **A "what was sent" inspector.** Show, per dictation, exactly which context left the device (rows 59–62).
22. **Predictable free tier.** Wispr's caps are soft/hard, platform-specific and can change without an app update (§3.2). Publish one number, or make on-device dictation free and unlimited.

**Later, not launch**

23. Insights on the phone (Wispr's are desktop-only, row 77), kept private and optional.
24. A meeting recorder: Wispr's Notetaker is "coming soon" on Android (row 104); one outlet reports 2027.
25. Team dictionary, snippets and admin controls (rows 47, 50, 91–95).

---

## 8. Open questions / could not verify

1. **Direct page access.** Every official claim was read through search summaries. `wisprflow.ai`, `docs.wisprflow.ai` and `api-docs.wisprflow.ai` need a line-by-line check in a browser.
2. **The live pricing page.** Exact feature bullets per plan, whether the free word numbers are printed there, and which tier holds team dictionary and snippets.
3. **Free-tier mobile caps.** Three different sets of numbers for iOS and Android.
4. **App Store listing.** Current version (2.0.4 seen on one storefront; 2.0.9 referenced for Continuous Dictation), star rating, review count and in-app purchase prices.
5. **Direct routing to Slack, Email or Calendar.** I have the article title only.
6. **"Turtle mode" on iOS.** A help-article slug suggests on-device drafts when the cloud is unreachable; body not retrieved.
7. **January–March 2026 changelog** and the dated 2025 changelog on roadmap.wisprflow.ai (launch dates for Command Mode, Styles, Snippets, Flow Notes, team features).
8. **Custom styles.** I found no user-defined style in the Styles tab; absence is inferred, not confirmed.
9. **Models and subprocessors.** Which LLM does the rewrite pass, and who the subprocessors are (Trust Center not readable).
10. **Trial state.** Whether new accounts in Dec 2026 get a 14-day Pro trial or land on Free.
11. **Insights on mobile.** The Dec 2026 redesign may have changed "desktop only".
12. **Windows default hotkey.** Ctrl+Win vs Caps Lock as the first-run default. The second pass found the current official doc listing Caps Lock; confirm in a fresh install.
13. **Field Guide accuracy.** It is an unofficial secondary source; its specific numbers (0.5 s hold, 5 s/15 s silence warnings, slider ranges) were not cross-checked against the live articles.
14. **Search-tool fidelity.** Several summaries noted "jumbled" changelog excerpts; individual dates in §4 could be off by an entry.
15. **Growth Limited seat and Free Notetaker allowance.** Wispr's help centre and pricing page appear to disagree on both (§6). Needs a direct read of both pages.
16. **Screen context in 2025.** No primary source was found for how the feature behaved in 2025 or what changed afterwards. Only the current, documented behaviour is used here (rows 59–62).
17. **User quotes.** No verbatim user quote in this report is verified, and none should be reused.

---

## Sources

Official (read indirectly, retrieved 2026-12-23):
[What's new][wn] · [roadmap changelog][roadmap] · [pricing][pricing] · [plans doc][plans] · [free-tier doc][free] · [What is Wispr Flow?][whatis] · [hands-free][hf] · [shortcuts][keys] · [routing article][route] · [Flow Bar][bar] · [Flow Bar troubleshooting][bartrouble] · [20-minute sessions][long] · [Auto Cleanup][ac] · [Smart Formatting & Backtrack][sf] · [capitalisation][caps] · [Command Mode][cmd] · [Transforms][tf] · [Transforms config][tfcfg] · [Styles][styles] · [iOS 26.4][ios264] · [Dictionary][dict] · [shared dictionary][shared] · [bulk import][bulk] · [Snippets][snip] · [Scratchpad][scratch] · [iOS Notes][iosnotes] · [disable Scratchpad][noscratch] · [retry][retry] · [iOS playback][iosplay] · [audio upload][upload] · [Context Awareness][ctx] · [IDEs][ide] · [Linux/WSL/terminal][wsl] · [languages][lang] · [Notetaker languages][ntlang] · [mic guide][mic] · [microphones][mics] · [open office][office] · [auto-mute][mute] · [iOS background audio][iosbg] · [accessibility][a11y] · [Usage tab][usage] · [iOS notifications][iosnotif] · [iOS keyboard][ioskb] · [iOS shortcuts][iossc] · [Action Button][action] · [orange dot][orange] · [Turtle mode slug][turtle] · [system requirements][sysreq] · [sync][sync] · [navigation][nav] · [privacy settings][priv] · [data controls][datactl] · [is it safe][safe] · [enterprise privacy][entpriv] · [HIPAA][hipaa] · [API intro][api] · [MCP][mcp] · [Notetaker post][ntpost] · [Notetaker Windows][ntwin] · [Notetaker iPhone][ntios] · [Notetaker settings][ntset] · [Notetaker privacy][ntpriv] · [Linux post][linux] · [Canto-2 post][canto2] · [Canto on X][cantox] · [file tagging post][filetag] · [Master Plan][master] · [Series B post][seriesb] · [changelog, 2025-11-07][teamspro] · [App Store listing][appstore]

Secondary:
[Field Guide][fg] · [Elgato listing (third-party community plugin)][elgato] · [Logitech blog][logi] · [9to5Mac Notetaker][9to5nt] · [9to5Mac Canto-2][9to5c2] · [TechCrunch iOS][tcios] · [TechCrunch Android][tcandroid] · [TalkAndroid Windows][talkandroid] · [Product Hunt][ph] · [Wikipedia][wiki] · [PricingSaaS][ps] · [PricingSaaS Dec 1][psdec] · [PricingSaaS week 50][psw50] · [Halopen][halopen] · [Releasebot][relbot] · [releases.sh][relsh] · [toolfolio][toolfolio] · [hodapress][hoda] · [savi.fyi product notes][savi] · [sprecho][sprecho] · [Blip][blip] · [Willow][willow] · [Quill Flow][quill] · [Dictāta][dictata] · [vox.md issue][voxmd] · [FourWeekMBA][fwmba] · [TWIATA][twiata] · [aiwiki][aiwiki] · [insnaps][insnaps] · [AI for Work][aifw] · [Medium][medium] · [tl;dv][tldv]

Added in the second pass (all secondary unless noted; read through search summaries):
[Fortune][fortune] · [Sacra][sacra] · [TechCrunch, Notable round][tcnotable] · [press release, 2024-09-30][vca] · [company post on Product Hunt][phpivot] · [BenchLM][benchlm] · [getroutines.ai][getroutines] · [kintal.co][kintal] · [UsagePricing][usagep] · [independent pricing review][pricingreview] · [dictaflow][dictaflow] · [yaptotext][yap]

[wn]: https://wisprflow.ai/whats-new
[roadmap]: https://roadmap.wisprflow.ai/changelog
[pricing]: https://wisprflow.ai/pricing
[plans]: https://docs.wisprflow.ai/articles/9559327591-flow-plans-and-what-s-included
[free]: https://docs.wisprflow.ai/articles/4760791189-free-tier-weekly-word-cap-and-bonus-words-remove-desktop-trial-experiment
[whatis]: https://docs.wisprflow.ai/articles/2772472373-what-is-flow
[hf]: https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free
[keys]: https://docs.wisprflow.ai/articles/2612050838-supported-unsupported-keyboard-hotkey-shortcuts
[route]: https://docs.wisprflow.ai/articles/5298382595-route-dictation-directly-to-slack-email-or-calendar-with-keyboard-shortcuts
[bar]: https://docs.wisprflow.ai/articles/1790396454-move-and-dock-the-flow-bar-on-desktop
[bartrouble]: https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing
[long]: https://docs.wisprflow.ai/articles/4841123325-longer-dictation-sessions-now-up-to-20-minutes
[ac]: https://docs.wisprflow.ai/articles/4283510616-auto-cleanup-control-how-much-flow-edits-your-dictation-beta
[sf]: https://docs.wisprflow.ai/articles/5373093536-how-do-i-use-smart-formatting-and-backtrack
[caps]: https://docs.wisprflow.ai/articles/4518230910-why-flow-capitalizes-words-mid-sentence-and-how-to-control-it
[cmd]: https://docs.wisprflow.ai/articles/4816967992-how-to-use-command-mode
[tf]: https://docs.wisprflow.ai/articles/8068950331-how-to-use-transforms-beta
[tfcfg]: https://docs.wisprflow.ai/articles/2719941210-how-to-configure-polish-shortcuts-and-custom-prompts
[styles]: https://docs.wisprflow.ai/articles/2368263928-how-to-setup-flow-styles
[ios264]: https://docs.wisprflow.ai/articles/6269634092-adapting-to-ios-26-4
[dict]: https://docs.wisprflow.ai/articles/4052411709-teach-flow-your-words-with-the-dictionary
[shared]: https://docs.wisprflow.ai/articles/9639977157-view-shared-dictionary-words-and-snippets-in-the-admin-portal
[bulk]: https://docs.wisprflow.ai/articles/8955301725-how-do-i-bulk-import-for-dictionary-and-snippets
[snip]: https://docs.wisprflow.ai/articles/5784437944-create-and-use-snippets
[scratch]: https://docs.wisprflow.ai/articles/9618237082-using-the-scratchpad-to-save-and-edit-notes
[iosnotes]: https://docs.wisprflow.ai/articles/3529886556-using-notes-in-wispr-flow-for-ios
[noscratch]: https://docs.wisprflow.ai/articles/2440859657-disable-scratchpad-notes-for-your-organization
[retry]: https://docs.wisprflow.ai/articles/2503460374-retry-failed-transcriptions
[iosplay]: https://docs.wisprflow.ai/articles/7143508770-play-back-your-recordings-from-history-on-ios
[upload]: https://docs.wisprflow.ai/articles/7689167034-can-i-upload-audio-files-to-wispr-flow-for-transcription
[ctx]: https://docs.wisprflow.ai/articles/4678293671-feature-context-awareness
[ide]: https://docs.wisprflow.ai/articles/6434410694-use-flow-with-cursor-vs-code-and-other-ides
[wsl]: https://docs.wisprflow.ai/articles/6478598909-using-flow-with-linux-wsl-and-terminal-applications
[lang]: https://docs.wisprflow.ai/articles/3191899797-use-flow-with-multiple-languages
[ntlang]: https://docs.wisprflow.ai/articles/3512887047-use-notetaker-with-multiple-languages
[mic]: https://docs.wisprflow.ai/articles/9192039587-using-wispr-flow-discreetly-microphone-guide
[mics]: https://wisprflow.ai/microphones
[office]: https://wisprflow.ai/workflow/whispering-in-an-open-office
[mute]: https://docs.wisprflow.ai/articles/7231650589-auto-mute-music-while-dictating-on-macos-how-audio-detection-works
[iosbg]: https://docs.wisprflow.ai/articles/8415579688-why-wispr-flow-doesn-t-pause-background-audio-on-iphone-ios
[a11y]: https://docs.wisprflow.ai/articles/3941699399-keyboard-and-screen-reader-accessibility-in-wispr-flow
[usage]: https://docs.wisprflow.ai/articles/8760230576-your-usage-tab-track-your-dictation-stats-in-wispr-flow
[iosnotif]: https://docs.wisprflow.ai/articles/9454889914-how-to-disable-wispr-flow-notifications-on-ios
[ioskb]: https://docs.wisprflow.ai/articles/7453988911-set-up-the-flow-keyboard-on-iphone
[iossc]: https://docs.wisprflow.ai/articles/1986921789-how-to-set-up-flow-shortcuts-for-iphone
[action]: https://docs.wisprflow.ai/articles/4500510662-set-up-the-action-button-for-flow-on-iphone
[orange]: https://docs.wisprflow.ai/articles/3634682593-why-the-orange-dot-or-mic-indicator-stays-on-after-dictating-ios
[turtle]: https://docs.wisprflow.ai/articles/2752539613-turtle-mode-on-ios-on-device-drafts-and-tap-to-insert
[sysreq]: https://docs.wisprflow.ai/articles/1036674442-supported-devices-and-system-requirements
[sync]: https://docs.wisprflow.ai/articles/5284722493-sync-flow-across-your-devices
[nav]: https://docs.wisprflow.ai/articles/5096240724-navigating-the-wispr-flow-app-desktop-ios-and-android
[priv]: https://docs.wisprflow.ai/articles/4709791908-understanding-privacy-mode-and-cloud-sync
[datactl]: https://wisprflow.ai/data-controls
[safe]: https://wisprflow.ai/dictation-blogs/is-wispr-flow-safe-security-and-privacy
[entpriv]: https://wisprflow.ai/enterprise-privacy
[hipaa]: https://docs.wisprflow.ai/articles/4218718535-hipaa-compliance-healthcare-use
[api]: https://api-docs.wisprflow.ai/introduction
[mcp]: https://docs.wisprflow.ai/articles/5166327995-switching-to-wispr-flow-keep-all-your-notetakers-in-one-place-mcp
[ntpost]: https://wisprflow.ai/post/wispr-flow-notetaker
[ntwin]: https://wisprflow.ai/post/notetaker-on-windows
[ntios]: https://wisprflow.ai/post/notetaker-on-iphone
[ntset]: https://docs.wisprflow.ai/articles/9319084321-notetaker-settings-explained-beta
[ntpriv]: https://wisprflow.ai/notetaker/most-private-ai-notetaker
[linux]: https://wisprflow.ai/post/flow-on-linux
[canto2]: https://wisprflow.ai/post/introducing-canto-2
[cantox]: https://x.com/WisprFlow/status/2100640514186072347
[filetag]: https://wisprflow.ai/post/file-tagging-in-cursor
[master]: https://wisprflow.ai/post/the-master-plan
[elgato]: https://marketplace.elgato.com/product/wispr-flow-controls-ec51d6b0-fee9-4f23-aa0f-4f53537123f6
[fg]: https://github.com/vkorost/wispr-flow-field-guide
[fg2]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/02-the-dictation-model.md
[fg5]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/05-iphone.md
[fg7]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/07-cleanup-engine.md
[fg8]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/08-command-mode-transforms.md
[fg10]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/10-dictionary.md
[fg12]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/12-styles-and-bulk-setup.md
[fg14]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/14-coding.md
[fg15]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/15-writing-email-messaging.md
[fg16]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/16-notes-and-capture.md
[fg18]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/18-audio-and-hardware.md
[fg19]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/19-plans-billing-limits.md
[fg21]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/21-privacy-security-data.md
[fg22]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/22-usage-and-insights.md
[fg23]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/23-teams-and-enterprise.md
[9to5nt]: https://9to5mac.com/2026/08/05/wispr-flow-takes-on-ai-meeting-assistants-with-notetaker-its-first-product-beyond-dictation/
[9to5c2]: https://9to5mac.com/2026/11/25/wispr-flow-improves-dictation-accuracy-with-new-canto-2-speech-to-text-model/
[tcios]: https://techcrunch.com/2025/06/03/wispr-flow-releases-ios-app-in-a-bid-to-make-dictation-feel-effortless/
[tcandroid]: https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation
[talkandroid]: https://www.talkandroid.com/502491-wispr-flow-window-launch/
[ph]: https://www.producthunt.com/products/wisprflow/awards
[wiki]: https://en.wikipedia.org/wiki/Wispr_Flow
[ps]: https://pricingsaas.com/companies/wisprflow
[psdec]: https://pricingsaas.com/companies/wisprflow/diffs/2026D335
[psw50]: https://pricingsaas.com/companies/wisprflow/diffs/2026W50
[halopen]: https://halopen.com/wispr-flow-pricing/
[relbot]: https://releasebot.io/updates/wispr-flow
[relsh]: https://releases.sh/wispr-flow/overview
[toolfolio]: https://toolfolio.com/tools/wispr-flow/changelog
[hoda]: https://hodapress.com/tools/wisprflow/
[savi]: https://savi.fyi/notes/wispr-flow-teardown
[sprecho]: https://sprecho.ai/blog/is-wispr-flow-gdpr-compliant
[blip]: https://www.blipai.app/blog/wispr-flow-pricing
[willow]: https://willowvoice.com/blog/wispr-flow-free-plan-alternatives
[quill]: https://quillflow.app/blog/quill-flow-vs-wispr-flow
[dictata]: https://dictata.app/en/blog/wispr-flow-alternative
[voxmd]: https://github.com/CodyBontecou/vox.md/issues/215
[fwmba]: https://fourweekmba.com/ai-wispr-canto-2-posts-2-7-dictation-errors-vs-openais-3-7/
[twiata]: https://paragraph.com/@twiata/this-week-in-all-things-ai-week-14-2026
[aiwiki]: https://aiwiki.ai/wiki/wispr
[insnaps]: https://www.insnaps.app/news/wispr-flow-voice-pivot/
[aifw]: https://newsletter.aiforwork.co/p/wispr-flow-preps-voice-ai-s-next-breakthrough
[medium]: https://medium.com/design-bootcamp/products-with-good-taste-2-wispr-flow-d40cfb6de16a
[tldv]: https://tldv.io/blog/wisprflow/
[menubar]: https://docs.wisprflow.ai/articles/4995380154-see-your-next-meeting-and-free-time-in-the-macos-menu-bar
[status]: https://docs.wisprflow.ai/articles/8923966034-service-status-alerts-incident-banners-and-slow-dictation-notifications
[logi]: https://www.logitech.com/blog/2026/12/15/your-voice-one-key-away-wispr-flow-comes-to-mx-keypad/
[seriesb]: https://wisprflow.ai/post/series-b
[fortune]: https://fortune.com/2026/08/17/wispr-2-billion-valuation-dictations-only-the-beginning/
[sacra]: https://sacra.com/c/wispr
[tcnotable]: https://techcrunch.com/2025/11/20/as-its-voice-dectation-app-takes-off-wispr-secures-25m-from-notable-capital/
[vca]: https://www.vcaonline.com/news/2024093002/wispr-raises-12m-and-launches-wispr-flow-to-replace-keyboards-with-voice/
[phpivot]: https://www.producthunt.com/p/wisprflow/how-wispr-flow-found-pmf-through-a-pivot
[teamspro]: https://roadmap.wisprflow.ai/changelog/flow-pro-is-now-for-teams-too-with-free-14
[appstore]: https://apps.apple.com/us/app/wispr-flow/id6497229487
[benchlm]: https://benchlm.ai/models/wispr-canto
[getroutines]: https://getroutines.ai/transparency/wispr-flow
[kintal]: https://kintal.co/thinking/what-wispr-flow-actually-does
[usagep]: https://www.usagepricing.com/blueprint/activity/wisprflow-2026-12-01-growth-limited-full-seats
[pricingreview]: https://justinmckelvey.com/blog/wispr-flow-pricing
[dictaflow]: https://dictaflow.io/blog/wispr-flow-android-free-word-limit-2026.html
[yap]: https://yaptotext.com/wispr-flow-hands-free

---

## Verification log (second pass, 2026-12-23)

**Method.** Re-check of 40 claims: the 20 load-bearing claims from the first pass, plus every claim found resting on one weak source, a precise number or date, or a sensitive statement about a company. Each was re-searched with different wording. The Field Guide chapters and one GitHub issue were read directly from GitHub (raw files); every other page, including all Wispr pages, was still only readable through search-tool summaries, so "confirmed" below means "corroborated by an independent source or by a direct read of a GitHub-hosted source", not "seen on wisprflow.ai". Verdicts: **confirmed**, **partially confirmed**, **unverified**, **contradicted**.

| # | Claim (report location) | Verdict | Evidence found in the second pass | Links |
|---|---|---|---|---|
| 1 | No offline or on-device dictation on any plan; cloud-only (§1.1, §5.1) | confirmed | Field Guide ch.1 (read directly) quotes the help centre: "Flow requires an internet connection for voice transcription", and states no offline fallback on any tier. Several independent reviews quote Wispr's data-controls page that transcription always happens in the cloud. Caveats: iOS "Turtle mode" is known only from an article title and a third-party GitHub issue; Notetaker has an "offline meeting recording" article, which is deferred cloud processing, not on-device transcription. | [FG ch.1](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/01-what-flow-is.md), [vox.md issue][voxmd], [speakoflow](https://www.speakoflow.com/blog/does-wispr-flow-work-offline) |
| 2 | All customer data processed and stored in the US; no EU region (row 101) | partially confirmed | Field Guide ch.21 (read directly) says so, citing Wispr's security FAQ; one competitor blog quotes the enterprise page as offering no on-prem, private-tenant or offline deployment. No Wispr page was read. | [FG ch.21][fg21] |
| 3 | Pro $15/user/month or $144/user/year (§1.4, §3.1) | confirmed | Three independent pricing guides and the App Store listing ($15.00 / $143.99); the pricing page headlines $12/month on annual billing, which equals $144/year. | [eesel](https://www.eesel.ai/blog/wispr-flow-pricing), [App Store][appstore] |
| 4 | Growth $23/month or $216/year "dictation-only" and $33/month or $312/year with Notetaker (§1.4, §3.1) | partially confirmed | Prices hold: $18 / $26 per month on annual billing (pricing page, PricingSaaS, UsagePricing), $23 / $33 on monthly billing (Wispr's Notetaker cost guide, one review). The "dictation-only" label is contested: the December pricing page as reported by trackers and a review gives the Limited seat Notetaker with 30-day history; UsagePricing notes the help centre still says dictation only. Report edited to show both. | [PricingSaaS news](https://pricingsaas.com/news/article/wisprflow-split-its-growth-plan-into-separate-seat-tiers), [UsagePricing][usagep], [independent pricing review][pricingreview], [Wispr cost guide](https://wisprflow.ai/notetaker/how-muh-does-an-ai-notetaker-cost) |
| 5 | Free desktop allowance 2,000 words/week soft, 5,000 hard, reset Sunday 12 am PT (§3.2) | confirmed, except the reset time *(corrected 2026-12-24, addendum 13)* | The reset is governed by Sunday 23:45 UTC; "12 am PT" is a desktop label. Field Guide ch.19 (read directly, citing the help centre) and at least four independent guides; Logitech-launch coverage repeats 2,000 words/week. | [FG ch.19][fg19], [weesper](https://weesperneonflow.ai/en/blog/2026-06-06-wispr-flow-free-plan-limits-2026/) |
| 6 | Free mobile caps are inconsistent across Wispr's own pages (§3.2, §6) | confirmed | Searches again returned iOS 550/750 and 1,000/1,500, Android 1,000/1,500 and 2,500/3,000, plus "iOS and Android share one mobile total". The sub-claim that Android is unlimited is contradicted by the current help-centre table as summarised; it appears to be launch-era messaging. | [free-tier doc][free], [dictaflow][dictaflow] |
| 7 | Session cap 20 minutes on desktop, 5 minutes on iOS, on every plan (row 14, §3.2) | partially confirmed | Desktop 20 minutes for Free and Pro: official article summary and Field Guide ch.2. Mobile 5 minutes: Field Guide ch.2/ch.6, Wispr's Android session-limit article, one guide. No source states the mobile cap for paid plans explicitly. | [20-minute doc][long], [Android limits doc](https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android), [FG ch.2][fg2] |
| 8 | Desktop shortcut defaults incl. Windows push-to-talk Ctrl+Win (row 1, 3, 7, 24) | partially confirmed | Mac Fn, hands-free Fn+Space / Ctrl+Win+Space, double-tap lock, Command Mode and paste-last shortcuts match the Field Guide and community guides. Windows push-to-talk: the current official doc lists Caps Lock as the default with Ctrl+Win as the alternative. Row 1 and §6 edited. | [hands-free doc][hf], [FG ch.3](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/03-windows.md) |
| 9 | Auto Cleanup is None / Light (default) / Medium, High retired, global (row 16, §6) | partially confirmed | Three levels and High-converts-to-Medium: official article summary. "Light is the default": one third-party post only. Wispr's What's new page still describes four levels, and the June 2026 Field Guide has four with Medium default. "Not per app": Field Guide ch.7 says the setting is stored per device. | [Auto Cleanup doc][ac], [FG ch.7][fg7] |
| 10 | Styles: four presets, four categories, English only, no user-defined styles (rows 34–40) | partially confirmed | Presets, categories and desktop defaults: official article summary. The Styles article also names a fifth preset, Gen Z, as not supported on Android *(corrected 2026-12-24, addendum 13)*. No source describes user-created styles (absence, not proof). "English only" is supported by the Field Guide and an older Wispr page; no current statement found. | [Styles doc][styles], [Wispr style post](https://wisprflow.ai/post/personalized-style) |
| 11 | Command Mode: Mac/Windows, off by default, paid or trial, 1,000-word ceiling, Perplexity search, no in-place editing on iOS (rows 24–26) | confirmed | Independent reviews confirm desktop-only, off by default, paid or trial, Perplexity hand-off, and iOS limited to opening searches. The 1,000-word ceiling is in Field Guide ch.8 (read directly), which cites the help article; one outlier review claims Pro unlocks it "across platforms". | [FG ch.8][fg8], [Command Mode doc][cmd]; the reviews were seen only as a combined search summary |
| 12 | Transforms: Polish and Prompt Engineer built in, up to eight custom, 1–1,000 words, auto-apply (rows 29–30) | confirmed | Official Transforms article summary ("You can add eight custom prompts"), Field Guide ch.8/ch.12, a Medium post on the "eight custom slots", a review describing Auto Apply After Dictation. v1.5.113 contents corroborated by releases.sh; the 2026-05-01 date was not. | [Transforms doc][tf], [FG ch.12][fg12], [releases.sh](https://releases.sh/release/rel_eLZUErhaqh55ehPvFTw76-desktop-v1-5-113-scratchpad-transforms-and-more) |
| 13 | 200 entries per list per dictation; 60-character trigger; 4,000-character expansion; import cap 1,000 entries and 3 MB (rows 44, 46, 48) | confirmed | 200 / 60 / 4,000 / 1,000 all appear in official article summaries. The 3 MB figure is in Field Guide ch.12 and one blog only. | [Dictionary doc][dict], [bulk import doc][bulk], [Blabby](https://www.blabby.ai/blog/dictation-custom-vocabulary) |
| 14 | History is local per device; desktop audio kept 14 days (rows 54–56) | confirmed | Official retry article summary (14-day expiry message quoted), Field Guide ch.21. Field Guide ch.21's opening line "audio is not persisted locally" contradicts its own later 14-day statement; the 14-day figure is the documented one. | [retry doc][retry], [FG ch.21][fg21] |
| 15 | No audio or video file upload on any platform or plan (row 58) | confirmed | Official article summary plus a second official FAQ that recommends other tools for files; only TXT/SRT imports from Otter and Granola exist. | [upload doc][upload] |
| 16 | One language per dictation; auto-detect covers 23 languages; no translate-on-dictate (rows 67, 69) | confirmed | Official article summary gives "one language per dictation, not per word" and a 23-language auto-detect list; reviews confirm translation only via Command Mode edits and Notetaker live transcripts. The example "Greek" was not corroborated (edited). | [languages doc][lang], [Notetaker languages doc][ntlang] |
| 17 | "Improve the model for everyone" is on by default for Free and Pro, locked off for Enterprise; metadata still uploaded when off (row 96, §5.10) | confirmed | Several independent reviews quote the help centre; tl;dv found it switched on in a free account; the metadata list matches an official article summary. Caveat added: one review reads the 2026-08-19 privacy policy as describing training as opt-in. | [privacy settings doc][priv], [lumevoice](https://lumevoice.com/blog/is-wispr-flow-safe/), [sprecho](https://sprecho.ai/blog/wispr-flow-privacy-mode-cloud-storage-zero-retention-explained) |
| 18 | Context Awareness on by default on desktop; screenshot capture a separate option, off by default (rows 59–60) | partially confirmed | On by default: Field Guide ch.9 and December 2026 reviews. Screenshot option off by default: Field Guide ch.9/ch.21 and several reviews; but other sources say the current docs describe text-only context. Row 60 edited. | [FG ch.9](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/09-context-awareness.md); the reviews were seen only as a combined search summary |
| 19 | iOS: keyboard needing Full Access and iOS 18.3+; OS entry points; Continuous Dictation shipped 2026-12-10, off by default (rows 83–87) | partially confirmed | Full Access, iOS 18.3, Action Button, Siri Shortcuts, Control Center, Live Activity: Field Guide ch.5. Continuous Dictation (iOS app 2.0.9+, Settings → General, off by default): release-notes summary. The date is Dec 10 in one excerpt and about Dec 3 on Releasebot. | [FG ch.5][fg5], [Releasebot][relbot] |
| 20 | Voice Interface API documented but not generally available; MCP server is the only open integration (rows 102–103) | partially confirmed | API not generally available: api-docs summary ("not currently offering the API service", selected partners) and TechCrunch (Nov 2025). MCP on Pro is reported by pricing trackers; the "read-only, meetings only" scope was not re-tested. | [API intro][api], [TechCrunch][tcnotable] |
| 21 | Notetaker: Mac 2026-08-05, Windows 2026-09-15, iPhone 2026-11-18, Linux 2026-12-16; not on Android (row 104, §4) | confirmed | Mac: TechCrunch, 9to5Mac, Wispr post. Windows: two reviews incl. tl;dv. iPhone: Wispr post, Unite.AI, PricingSaaS. Linux (x86-64, Ubuntu 22.04+, Fedora, Debian, Mint 22, Arch): Wispr post and Releasebot. Android: "coming soon"; one outlet says 2027. | [TechCrunch](https://techcrunch.com/2026/08/05/wispr-flow-is-preparing-to-launch-a-meeting-notetaker-updated-terms-suggest/), [tl;dv Notetaker review](https://tldv.io/blog/wispr-flow-notetaker-review/), [Linux post][linux] |
| 22 | Canto: all users moved on 2026-09-17; 3.4% WER on 9.8 h from 2,300+ speakers (row 109) | partially confirmed | Announcement date and the WER wording: Wispr's X post and BenchLM. "All users on that date": one blog citing release notes; a reply on the launch post asking whether it was live went unanswered. Edited. | [Wispr on X][cantox], [BenchLM][benchlm] |
| 23 | Canto-2: from 2026-11-24, Americas first; English about 2.7% WER; 14-language average 9.9% → 6.3%; hard-term recall 41% → 69% (row 110) | confirmed | Wispr's Canto-2 page and five outlets; English is 3.16% → 2.73%. Americas-first with other regions pending is confirmed by several outlets as of 2026-12-10. All figures are Wispr's own benchmarks. | [Canto-2 page](https://wisprflow.ai/canto-2), [i-scoop](https://www.i-scoop.eu/wispr-canto-2/), [FourWeekMBA][fwmba] |
| 24 | Earlier SOC 2 Type II and ISO 27001 certificates invalidated by Wispr in March 2026; SOC 2 Type I done April 2026 with A-LIGN (row 100, §4) | confirmed (as Wispr's own account) | Field Guide ch.21 (read directly) and two independent reviews relay the same help-centre statement: Wispr says it invalidated the certificates itself because of concerns at its original auditor. Reworded so it reads as Wispr's statement, not a finding against Wispr. | [FG ch.21][fg21], [getroutines.ai][getroutines], [kintal.co][kintal] |
| 25 | Public questions about screen context in late 2025 (§4, §7.20) | partially confirmed | Supported: the feature "drew scrutiny in late 2025" (Field Guide ch.21). The current docs describe screenshot capture as separate and off by default. Everything else first noted about the episode lacked a primary source and has been removed; timeline row rewritten. | [FG ch.21][fg21], [Context Awareness doc][ctx] |
| 26 | Stream Deck plugin "Wispr Flow Controls" tagged [primary] as a Wispr hardware integration (row 15) | contradicted | The Elgato listing itself says it is an independent community plugin, not affiliated with or endorsed by Wispr Flow or Elgato. 15 actions and the macOS 13 / Stream Deck 7.1 requirements hold; the "Polish / Prompt Engineer / View Changes" actions were not found (a Transform dial was). Row corrected and the source moved to secondary. | [Elgato listing][elgato] |
| 27 | Logitech devices such as the MX Keypad supported from 2026-12-15 (row 15) | confirmed | Logitech's own blog post dated 2026-12-15 and two news items; this one is an official Wispr plugin via Logi Options+. | [Logitech blog][logi] |
| 28 | Two user comments on the Notetaker launch (§2.14) | unverified | Neither could be traced to its source. Both removed. | — |
| 29 | tl;dv test: Flow beat Apple Dictation in every run; 11 of 12 names and numbers after three dictionary words; "tl;dv" never written correctly (§2.14) | confirmed | The review summary matches and adds detail (test on 2026-12-20, ten scripted readings, 9 of 12 vs Apple's 6 on Mac). It is a vendor-run test. | [tl;dv review][tldv] |
| 30 | Funding: $30M Series A (June 2025); $25M extension at $700M (Nov 2025); $280M Series B at $2B on 2026-08-17 (§4) | confirmed | Sacra, TechCrunch, Fortune, Wispr's own Series B post; total about $361M. The $700M figure is reported by Sacra and The Bridge, not announced. | [Sacra][sacra], [Fortune][fortune], [Series B post][seriesb] |
| 31 | Founded 2021; hardware cancelled July 2024; Mac launch 2024-09-30 (§4) | confirmed | Wikipedia and profiles (2021); a company post on Product Hunt (hardware stopped by 2024-07-18); a press release dated 2024-09-30. Conflict noted: Wispr's security FAQ per the Field Guide gives 2023 for the corporation. | [company post on Product Hunt][phpivot], [press release][vca] |
| 32 | Windows 2025-03-12, iOS 2025-06-03, Android 2026-02-23 (§4) | confirmed | Product Hunt listing (Windows; single source for the exact day), TechCrunch for iOS and Android. | [TechCrunch iOS][tcios], [TechCrunch Android][tcandroid] |
| 33 | March 2025 price list: Teams $12 / $10 with 3-seat minimum; Enterprise $24/user/month (§3.5) | partially confirmed | Teams tier and three-seat minimum: a pricing blog and Wispr's own 2025-11-07 changelog entry folding Teams into Pro. The $24 Enterprise figure could not be found anywhere else; marked unverified. | [changelog 2025-11-07][teamspro] |
| 34 | App Store prices: $15.00/month, $143.99/year, $4.49/week; student $7.49/month, $72/year (§3.3) | confirmed | Search summary of the US App Store listing's in-app purchases shows all five. | [App Store][appstore] |
| 35 | Automatic 14-day Pro trial removed for new signups (§3.3) | partially confirmed | Two further pricing guides say most new solo desktop signups have started on Free since August 2026; other guides and reportedly the pricing page still promise 14 days. | [fabric](https://fabric.so/comparison/wispr-flow-pricing), [rubil](https://www.rubil.io/blog/wispr-flow-pricing) |
| 36 | Insights are desktop-only (row 77, §7.23) | confirmed | Official Usage-tab article summary: "available on Mac and Windows desktop only — not on iOS or Android"; Field Guide ch.22. | [Usage tab doc][usage], [FG ch.22][fg22] |
| 37 | Android: start/stop sounds cannot be turned off; no in-app mic picker (rows 71, 73; §7.12–13) | confirmed | Wispr's Android getting-started article summary ("always play on Android — there's no toggle"); Field Guide ch.18 on the mic picker. | [Android doc](https://docs.wisprflow.ai/articles/2296441257-Starting-Your-First-Dictation-on-Android), [FG ch.18][fg18] |
| 38 | Free Notetaker: unlimited recording with 30-day history (row 108, §3.5) | partially confirmed | 30-day history is consistent everywhere. "Unlimited" is the pricing-page wording per trackers; Wispr's FAQ and guides still describe a weekly meeting limit. Edited. | [PricingSaaS][ps], [Wispr free-notetaker guide](https://wisprflow.ai/notetaker/free-ai-notetaker) |
| 39 | Memory use of the Windows client (§5.13) | unverified | Field Guide ch.3 infers a figure from third-party benchmarks; Wispr publishes none. The number has been removed. | [FG ch.3](https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/03-windows.md) |
| 40 | Field Guide-only numbers: 0.5 s hold-to-cancel, four bindings per action, 5 s / 15 s silence warnings, $20–$300 salary slider, 100,000-row export, 64 CIDR ranges, 8,000-word bonus (rows 2, 4, 72, 93, 95; §3.2) | partially confirmed | All of these are in the Field Guide exactly as the report states them (chapters read directly). None was checked against a live Wispr article. Two attributions were wrong and are fixed: Field Guide ch.19 does not list Scratchpad, Insights or the coding features as ungated (§3.4), and the Field Guide does not say a failed paste leaves the text on the clipboard (row 53). | [Field Guide][fg] |

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §1 item 5; row 34; §5 item 4; log row 10 | "Four styles" → four plus a Gen Z style that exists outside Android; platforms not stated in the extract | 13 |
| C2 | Row 49 | Android snippets "paste as plain text" → formatted text in compatible apps, plain text elsewhere | 13 |
| C3 | §3.2 Reset; log row 5 | Sunday 12 am Pacific → Sunday 23:45 UTC; the Pacific time is a desktop label. Not on addendum 13's list for this report; applied for consistency with its §3.14 | 13 |

### Source credibility

- **Wispr's own pages** (wisprflow.ai, docs.wisprflow.ai, api-docs.wisprflow.ai): authoritative but never opened directly in either pass. They also disagree with each other on at least five points (Growth Limited seat, free Notetaker allowance, mobile word caps, cleanup levels, certifications). Treat any single Wispr number as provisional.
- **Wispr Flow Field Guide** (GitHub, June 2026): the only substantial source read in full. It is compiled from the help centre, dated Q2 2026, and out of date on cleanup levels and the Windows default key. It flags its own inferences. Good for structure, weak for anything that changes monthly.
- **Pricing trackers** (PricingSaaS, UsagePricing, Halopen): consistent with each other on prices and dates; the only source for the 2025 Enterprise list price, which stays unverified.
- **Press** (TechCrunch, Fortune, 9to5Mac, Logitech's blog): reliable for launch dates and funding; they repeat Wispr's benchmark numbers without independent testing.
- **Blogs of companies that sell dictation products** (Willow, Blip, Quill Flow, Dictāta, sprecho, Weesper and similar): commercially interested. Used as leads for what a product offers, not as evidence about Wispr's conduct.
- **tl;dv**: a competitor in meeting notes running its own test; useful as one data point on accuracy, not a benchmark.
- **vox.md GitHub issue**: paraphrases a Wispr page without quoting it. Weak evidence for one row (90).
- **Elgato Marketplace listing**: reliable about the plugin, but the plugin is a community project, not Wispr's.
- **Aggregators and wikis** (aiwiki, insnaps, toolfolio, releases.sh, Releasebot, hodapress): fine for pointing at a changelog entry; individual dates differ by up to a week between them.
- **Social posts**: none could be re-verified; no verbatim user quote in this report should be reused.
