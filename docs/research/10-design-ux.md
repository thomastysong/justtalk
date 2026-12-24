# 10 — Visual and interaction design research

*Corrected 2026-12-24 from addenda 11 to 15. Each change is marked inline and listed under "Corrections applied from the addenda" in the verification log; those lines win over anything older in this report.*

Track: visual and interaction design for Just Talk (Android-only AI dictation).
Research date: 2026-12-23.

**The one-paragraph answer.** Wispr Flow looks like a warm editorial magazine (lemon-cream paper, a classical serif, lilac and forest-teal accents) wrapped around a deliberately tiny, monochrome utility (a dark pill or circle with white waveform bars). Just Talk can be clearly different and clearly more Android by doing three things: reserve one saturated colour for "the microphone is open" and nothing else, replace the waveform-in-a-circle with a shape-morphing bead built on Material 3 Expressive's spring and shape system, and treat the overlay as a small instrument with gestures, undo and honest states rather than a button. I recommend the "Beacon" direction in section 7, with the other two directions shipped as built-in skins.

Tags used throughout: **[primary]** official docs, store listing, first-party statement or source code; **[secondary]** press, reviews, forum posts, third-party analyses; **[inference]** my reasoning.

---

## 0. Method and access limits (read this first)

- **What could be read in full:** `github.com` and `raw.githubusercontent.com` (AndroidX and AOSP-mirror source, GitHub issues, the Google Fonts repository, the community Wispr field guide). Claims from these are tagged [primary] for what the page itself says.
- **What could be read only as search excerpts:** `developer.android.com`, `wisprflow.ai`, `docs.wisprflow.ai`, `m3.material.io`, all press sites, Play/App Store pages and every competitor site. These could not be opened directly. Where a Wispr page is cited, I saw an excerpt, not the page. I mark these "(excerpt)".
- **Unpinned quotes.** The search tool sometimes returned a quote with a list of result links but did not say which link it came from. Those quotes are real search output, but I mark them "URL not pinned" and list the candidate links. Treat them as weaker evidence.
- **Verification pass.** Quoted strings were checked against the page, search extract or source file they came from. Three quotes failed and were rewritten as paraphrase.
- **No images.** I could not view a single screenshot, store image or video. Every description of how Wispr Flow *looks* is reconstructed from text. This is the largest limit on Part A and is repeated in section 10.
- **Other tracks.** Wispr feature facts already established in [01-wispr-flow-android.md](01-wispr-flow-android.md), [02-wispr-flow-desktop-ios.md](02-wispr-flow-desktop-ios.md), [03-complaints-general.md](03-complaints-general.md) and [07-commercial-competitors.md](07-commercial-competitors.md) are reused with a pointer rather than re-derived.
- **Second pass (2026-12-23).** A fact-check re-tested 69 claims. It read the Compose Material 3 source and the `1.5.0-beta01` API signature file, AOSP `HapticFeedbackConstants` at four release tags, `MagnetizedObject` and the bubble controllers that use it, the Glance API file, the Google Fonts metadata, the field-guide chapters and every GitHub issue cited, read one small library's source for its defaults, recomputed all 33 contrast ratios, and ran fresh searches for the rest. Statements it changed are marked *(2nd pass)* or *(corrected in 2nd pass)*; the full table is in the [Verification log](#verification-log-second-pass-2026-12-23) at the end. The same access limit applied: only GitHub could be opened directly, everything else was read through search summaries.

---

## 1. Headline findings

1. **Wispr's brand is cream, serif and lilac.** Its rebrand pairs the sans **Figtree** with "an editorial serif" (third parties identify EB Garamond), on a lemon-cream canvas `#FFFFEB` with near-black type, a lilac/lavender accent and deep teal `#034F46`. [primary, excerpt] [W-Rebrand]; [secondary] [Brandfetch], [WDH]
2. **Wispr's utility surfaces are monochrome and tiny on purpose.** According to one third-party frame-by-frame study (a design issue in an unrelated open-source project), the desktop Flow Bar rests as a roughly 50×8 pt white handle and grows into a dark chip with about 11 white bars; the study sums it up as "growth, not recoloring". [secondary, single source] [Eliza]
3. **The Android Flow Bubble is a floating circle** with the Wispr icon, a live waveform, a checkmark and an X, four size presets, five opacity steps and a shrink-to-dot option. Its exact colours are not documented anywhere I could read. *(2nd pass: the X comes from Wispr's docs via 01, not the field guide; the five opacity steps appear only in the unofficial field guide.)* [secondary] [FG6]; [primary, excerpt] [D-Bubble]
4. **The design complaints found are about placement, not looks.** One Android reviewer, writing the same piece for two outlets, says the bubble ends up "appearing over text or other elements" and "stays on screen after the keyboard is hidden"; Wispr itself said the desktop bar "sat right on top of a button you needed". The base is thin: one reviewer and one company post. *(2nd pass)* [secondary] [Intel]; [primary, excerpt] [W-X]
5. **Material 3 Expressive is now stable in Compose.** `androidx.compose.material3` **1.5.0 (18 Nov 2026)** graduated expressive theming, floating toolbars, button groups, split buttons, toggle buttons and wavy progress indicators. `MaterialShapes` and `LoadingIndicator` remain experimental. *(2nd pass: confirmed against the `1.5.0-beta01` API signature file in the androidx repository and Google's 18 Nov 2026 announcement.)* [primary] [M3-Rel], [M3-Api150]
6. **The motion system is two families of springs.** Spatial springs may overshoot (expressive default damping 0.8, stiffness 380; fast 0.6 / 800); effects springs never do (damping 1.0). [primary] [M3-ExprTok]
7. **Android now enforces adaptive, edge-to-edge, predictive-back apps.** Targeting API 36 removes the edge-to-edge opt-out and turns predictive back on; targeting API 37 removes the large-screen orientation/resizability opt-out. [primary] [A16-BC], [A17-BC]
8. **Live Updates fit an active dictation session, not a launcher.** They must be ongoing, user-initiated and time-sensitive, and Google says not to use them "to offer accelerated access to app functionality". The status chip is at most 96 dp wide and shows text under 7 characters in full. [primary] [LiveUpd]
9. **System bubbles are the wrong container for a dictation overlay.** Notification bubbles are for conversations; Android 17 app bubbles are created by the user long-pressing a launcher icon. [primary] [Bubbles], [AppBubbles]
10. **Android 17 can silently mute background sound.** Audio playback, focus requests and volume changes from an app with no visible activity need a foreground service that is not a short service (and, for apps targeting API 37, one with while-in-use capability); otherwise playback is silenced without an exception. Start/stop cue sounds must never be the only feedback. *(2nd pass: the rule is confirmed; the first pass's quoted words "fail silently" were not re-found. The page speaks of "silent failures", and focus requests do return `AUDIOFOCUS_REQUEST_FAILED`.)* [primary, excerpt] [A17-Audio]
11. **The category has converged on the same overlay.** Wispr, Superwhisper, Typeless (since 28 Oct 2026) and Granola all ship a floating bubble over the user's own keyboard. Tap-or-hold is documented for Wispr and Superwhisper; the one description found of Typeless is tap to start, tap to stop; Granola's gesture was not found. Granola reportedly exposes size, opacity and theme, and its help page lists a "Live typing" option that shows words as you speak. *(2nd pass)* [primary, excerpt] [Granola-Android]; [secondary] [Typeless-210], [Hex2730]
12. **Listening visuals fall into four families:** bar waveform (Wispr, Superwhisper, Recorder), glow (Gboard Rambler), orb (old ChatGPT voice) and waveform-in-pill (Gemini Live). None of the products reviewed uses shape itself as the meter. [secondary] [Eliza], [SW-Rec], [Rambler-Help], [TC-ChatGPT], [9to5-GemFeb]
13. **Undo is under-built in the commercial Android bubbles.** The best documented pattern is TypeWhisper's Android toolbar, which swaps to "Undo, Original and Correct" right after a dictation. One user, commenting on a GitHub issue, reports that Typeless has no cancel: "Once you stop recording, it pastes no matter what." That is a single unconfirmed observation. Wispr's desktop app has an undo for AI edits (per 02); its Android app has none (per 01). *(2nd pass)* [primary, excerpt] [TW-Android]; [secondary, single user] [Hex2730]
14. **Android already ships a magnetic dismiss target with numbers.** AOSP's `MagnetizedObject` uses a 4000 px/s fling threshold, a 2000 px/s maximum horizontal velocity to stick, a non-bouncy medium spring and heavy-click / tick haptics. It is an internal WM Shell class, not a public API, so Just Talk would reimplement the behaviour rather than call it. *(2nd pass)* [primary] [AOSP-Magnet]
15. **Accessibility has concrete numbers.** Android asks for 48 dp touch targets (about 9 mm). WCAG 2.2 AA asks for 24×24 CSS px minimum targets and a non-drag alternative for every drag. [primary, excerpt] [A11y-Design], [A11y-Target]; [W3C-New22]
16. **Customisation leaders teach the same three lessons:** strong defaults (Niagara), opt-in depth (Good Lock modules), and shareable configuration (TaskerNet links, Raycast's selective `.rayconfig` import, Kustom's clipboard modules). [secondary] [AA-Niagara], [TA-GoodLock], [AA-TaskerNet]; [primary, excerpt] [Raycast-IE], [Kustom]
17. **Every font I propose is verified open-licensed.** Bricolage Grotesque, Instrument Sans, Geist, Geist Mono, Space Grotesk, Hanken Grotesk, Atkinson Hyperlegible Next/Mono, JetBrains Mono, Martian Mono and Google Sans Flex are all in the Google Fonts `ofl/` tree with `license: "OFL"`. [primary] [GF]

---

## 2. Part A — Wispr Flow's visual identity and UI

### A.1 Brand system

| Element | What is known | Tag / source |
|---|---|---|
| Rebrand | "Rebranding Flow" post on Wispr's site (the author was not confirmed in the second pass). Done "in six weeks—from concept to rollout—by our in-house team of 2.5ish", led by a new Marketing Design Lead, "with a few amazing freelancers". Shipped with new creative across channels alongside the iPhone app. Date: the search index put the page at about 568 days old on 2026-12-23, which is early June 2025 and matches the June 2025 iPhone launch; nothing supports the September reading. *(2nd pass)* | [primary, excerpt] [W-Rebrand] |
| Typefaces | "Figtree, for clean modernism" paired with "an editorial serif" for warmth. Stated intent: "clarity in product, expressiveness in brand." Third-party style extractions name the serif **EB Garamond**, used at display sizes of 80–120 px, with Figtree at 16 px for body, labels and buttons. | [primary, excerpt] [W-Rebrand]; [secondary] [WDH], [Refero] |
| Palette (not official) | Brandfetch reportedly lists `#8D7CE4` (lilac), `#FFFFEB` (lemon cream), `#034F46` (deep teal). A generated style guide lists canvas `#FFFFEB`, nested panels `#E4E4D0`, lavender `#F0D7FF` for primary actions, teal `#034F46`, focus ring `#2D62FF`. An ad-tracker lists `#1A1A1A`, `#4D65FF`, `#034F46`. The values disagree on the purple and the blue. *(2nd pass: the style-guide and ad-tracker values were re-found; the Brandfetch page was not. The role of `#F0D7FF` is unclear: another view of the same guide lists it as a border token.)* | [secondary] [Brandfetch], [WDH], [AdManage] |
| Palette (official wording) | A palette meant to work across web, print and motion, staying "accessible" while feeling "bolder when needed". No hex values in the excerpts. | [primary, excerpt] [W-Rebrand] |
| Logo | "A compact black equalizer-mark-and-wordmark lockup" in a "lightly geometric" sans. Colour, dark-background and one-colour SVG variants exist in the media kit. One search summary of an App Store listing says the icon's dominant colour is black (URL not pinned; candidate [Iconly]). | [secondary] [Brandfetch]; [primary, excerpt] [W-Media] |
| Voice and tone | Homepage headlines seen in snapshots: "Don't type, just speak." and "Voice that finally works is here." Recurring claim: "4x faster than typing". Self-description: "The Voice Interface Company". Short, confident, benefit-led fragments such as "Create more, type less". | [primary, excerpt] [W-Home], [W-About] |
| Design philosophy | A company post describes a small, persistent bar that signals availability quietly and a product that becomes a habit. A design essay calls the product "a set of refusals". *(2nd pass: the post exists, but its wording was not re-found in search excerpts, so it is paraphrased here and unverified.)* | [primary, excerpt] [W-VoiceUI]; [secondary] [Medium-Taste] |

**What this means for differentiation [inference].** Wispr owns: lemon cream, classical serif display, lilac/lavender, forest teal, a black equalizer-bars mark, and blue as the "voice detected" signal (A.2). Just Talk should use none of these as primary identity.

### A.2 Desktop Flow Bar

- **Form.** A pill at the bottom centre of the screen. A podcast host called it "a little tiny lozenge, very small" that grows on hover; a "dark rounded pill-shaped lozenge overlay" with a "dotted audio waveform indicator". [secondary] [Podfeet] (NosillaCast #1089, 22 Mar 2026, a guest segment)
- **Frame-by-frame study (third party, single source).** A contributor to the elizaOS project captured the bar at 150 ms intervals in order to specify that project's own pill; nobody else has published the same measurements. Idle is a "thin white handle" of about 50×8 pt. On activation the chip grows from the handle and a start sound plays. Held listening is a dark rounded chip with about 11 dense white bars "driven by live audio", flat in silence. On release it "collapses immediately", then an end sound and a brief processing state. [secondary] [Eliza] (opened 16 Aug 2026)
- **Colour behaviour.** Wispr's doc, as captured by the desktop track, says three states (resting, recording, processing) with a white waveform when listening and blue when voice is detected. The third-party study above calls the chip "monochrome". The two disagree; I could not resolve it. [primary via 02] [D-Bar]; [secondary] [Eliza]
- **Silence handling.** After 5 s of silence the waveform goes flat with "No audio received"; at 15 s "Microphone is not working". [secondary] [FG18]
- **Movability came late.** Until July 2026 the bar was fixed at the bottom. Wispr then announced that it can be dragged to either screen edge and "remembers where you left it". The post's ID decodes to 13 Jul 2026, and Wispr's changelog places the change in its 29 Jul 2026 release *(2nd pass)*. Dragging shows a full-screen overlay with bottom, left and right drop zones. [primary, excerpt] [W-X], [D-Bar]; [secondary] [DT-Haters]
- **Quick controls.** Right-click for the mic picker and "Hide for 1 hour"; a language pill; a chevron for transforms. [via 02] [D-Bar]

### A.3 Android Flow Bubble

Behaviour is covered in depth in [01](01-wispr-flow-android.md). The visual and sensory facts:

| Aspect | What is known | Tag / source |
|---|---|---|
| Shape | "A floating circle that hovers above your existing keyboard." | [secondary] [FG6] |
| Sizes | Slider with four presets: 0.7×, 0.85×, 1.0×, 1.15×, live preview, Reset. The default is 0.85× according to 01's second pass. | [primary, excerpt] [D-Bubble] |
| Opacity | Five steps, 20–100 %, default 80 %, steps and default according to the unofficial field guide only; the 20–100 % range is also in Wispr's "What's new" *(corrected 2026-12-24, addendum 13)* | Range [primary, excerpt, via addendum 13 §3.7]; steps and default [secondary, single source] [FG6] |
| Idle forms | Full bubble with Wispr icon; compact icon after 5 s; optional dot. | [primary, excerpt] [D-Bubble] |
| Recording | "You hear a sound, see a live waveform"; a checkmark to finish (field guide) and an X to cancel (Wispr's docs via 01; the field guide chapter does not mention the X). Taps on the bubble body are ignored while recording. | [secondary] [FG6]; [primary via 01] [D-First] |
| Processing | Only Cancel remains. No streaming text is described. | [primary via 01] [D-First] |
| Offline | Bubble turns grey; "No internet. Try again later". | [primary via 01] [D-Limits] |
| Errors | Warning triangle (accessibility revoked), retry icon (stopped responding), spinner (reconnecting). | [primary via 01] [D-Trouble] |
| Snooze | Drag slowly toward the bottom: "A dark gradient fades in, a drop target expands with haptic feedback". Toast: "Wispr Flow is snoozed for 10 min. Shake your phone to bring it back." Return: haptic plus "Wispr Flow is back!". | [secondary] [FG6] |
| Docking | Snaps to left or right edge; default right; position resets after snooze. | [primary via 01] [D-Snooze] |
| Sound | Start and stop sounds on Android **cannot be turned off**, per two help-centre extracts (addendum 13 §3.4) *(corrected 2026-12-24, addendum 13)*. They follow the system sonification volume. | [via 01 and 02] [D-Mic] |
| Haptics | One heavy vibration at about 4 minutes; haptic on snooze. No haptic settings. | [primary via 01] [D-Session] |
| Colours | **Not documented.** No source I could read states the bubble's fill, icon or waveform colours. | gap |

### A.4 App chrome: Android home, onboarding, settings; iOS; desktop

- **Android navigation.** Bottom bar: Home, Dictionary, Snippets, Style. Side drawer: profile, Account, plan, Settings, Refer a friend, help. [primary via 01] [D-Nav]
- **Android Home.** A stack of status cards ("We can't hear you", "Enable Flow bubble on screen", "Flow can't insert text", "Keep Wispr Flow running", "Bubble is snoozed") above history grouped by date. No search or in-app transcript editing is documented. [primary via 01] [D-Trouble]
- **Android onboarding.** Sign-in is mandatory, then languages, a practice tutorial, overlay permission, accessibility consent ("Agree" / "Not now"), battery exemption, notifications, a data-sharing choice with sharing preselected, then style setup. Setup uses looping videos that have no screen-reader description. [primary via 01] [D-SetupGuide], [D-A11y]
- **Onboarding history.** The original flow had users dictate once into a simulated Slack box; it was replaced by three explicit use cases (core behaviour, an auto-formatting email, a whispered note). On desktop a floating checklist and picture-in-picture tutorial guide the first attempt. [secondary] [Attio], [BfM]
- **Android settings are thin.** No theme, sound, haptic, mic or snooze-duration setting exists. [primary via 01]
- **iOS.** A custom keyboard with a "Start Flow" button and a style pill beside it; in-keyboard notification cards; a streak drawer that auto-opens with a haptic; a Live Activity on the Lock Screen and Dynamic Island with stop and save buttons. [secondary] [FG5]
- **Desktop Hub.** Left sidebar (Home, Dictionary, Snippets, Style, Scratchpad, Insights, Transforms, Notetaker). Light theme by default; Dark and System added 19 Oct 2026. [via 02] [W-WhatsNew]

### A.5 UX and design criticism from reviewers and users

| Criticism | Quote | Tag / source |
|---|---|---|
| Bubble covers content | It "can also sometimes be slightly annoying" because "it ends up appearing over text or other elements on the screen". | [secondary] [Intel] |
| Bubble lingers | It "sometimes doesn't take the hint and stays on screen after the keyboard is hidden"; "occasionally sticks around a little longer than it should". | [secondary] [Intel], [FC] |
| Desktop bar in the way | "If the Flow Bar has ever sat right on top of a button you needed, we heard you." (Wispr's own words, July 2026.) | [primary, excerpt] [W-X] |
| iOS keyboard feels dated (unverified) | Two individual App Store reviews, as excerpted in the first pass, say the keyboard looks dated and does not match the iOS 26 system keyboard. Neither was re-found in the second pass. Treat them as two users' opinions, not a pattern. | [secondary, unverified] [AppStore-Rev] |
| Setup is heavy (wording unverified) | One G2 reviewer, as excerpted in the first pass, found the Android set-up hard. The second pass of 01 could not re-find this wording; a different G2 reviewer describes needing developer-options adjustments. | [secondary, via 01] [G2] |
| No sensory control | Android start sound cannot be disabled; haptics not configurable. | [via 02] |
| Recovery gesture is odd | Un-snooze requires shaking the phone "firmly twice within 1.2 seconds". | [primary via 01] [D-Snooze] |
| Narrow customisation | Product Hunt's summary lists "gaps in customization". | [secondary, via 03] |

*(2nd pass)* The first two rows are two remarks by one author, not two reviewers: the Fast Company piece refers to the writer's own "Android Intelligence" newsletter, and [Intel] appears to be the same article under the title "The new Android voice typing champion". The author describes the problem as occasional and gives the workaround of dragging the bubble elsewhere or dismissing it for a while.

The same criticism appears for a competitor: Superwhisper's recording window is described in one review as "intrusive" with a "big overlay window", and a user asked for the mini recorder to use the MacBook notch. [secondary, attribution not pinned to a single URL] An overlay that gets in the way is therefore a category problem, not a Wispr quirk. [inference]

### A.6 Do-not-copy list

| Wispr signature | Just Talk should instead |
|---|---|
| Lemon-cream canvas `#FFFFEB` | Neutral porcelain or dynamic-colour surfaces; never a yellow-tinted paper |
| Classical serif display (EB Garamond) | No serif in brand or product; an expressive grotesque |
| Figtree UI sans | A different open sans (section 7) |
| Lilac / lavender accent | A warm signal hue or wallpaper-derived colour |
| Forest teal `#034F46` | Avoid deep teal as an accent |
| Black equalizer-bars logomark | A mark with no audio bars and no speech bubble |
| Dark pill / circle with white waveform bars | A bead whose outline is the meter |
| Blue = voice detected | Blue carries no state meaning |
| "Flow", "Flow Bar", "Flow Bubble", "Hub", "Start Flow" | Original names throughout |

---

## 3. Part B — Android design language, late 2026

### B.1 Material 3 Expressive in one paragraph

Google describes M3 Expressive as "an expansion of Material Design 3, including research-backed updates to theming, components, motion, typography, and more" that "complements the Android 16 visual style and system UI". [primary] [M3-Compose] Press coverage of Google's research reports 46 studies with more than 18,000 participants over about three years, an eye-tracking result where participants found key elements "up to four times faster", and the disappearance of an age gap in spotting key actions. A Google vice-president on the boldest test screens: "We were surprised when those were the participants' preferred screens." [secondary] [Dezeen] (28 May 2025), [ChromeUnboxed] *(2nd pass: the figures and the quote were re-found in Dezeen. Google's own guidance adds a caveat that matters for skins: appeal was broad, but a strong minority of participants preferred calmer, less intense versions (search excerpt of Google's expressive-design guidance; the likely page is [Benefits of expressive design](https://developer.android.com/design/ui/wear/guides/get-started/benefits)).)*

### B.2 Compose APIs and their status (as of 23 Dec 2026)

| API | Status | Tag / source |
|---|---|---|
| `androidx.compose.material3` **1.5.0** stable, 18 Nov 2026; 1.6.0 alphas in progress (`androidx-main` is at 1.6.0-alpha03; the first pass's 16 Dec 2026 date for alpha03 was not re-found, the search index showed alpha02 on 2 Dec) *(2nd pass)* | Current | [primary] [M3-Rel], [M3-Blog] |
| `MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)` | Defaults to `expressiveLightColorScheme()` and `MotionScheme.expressive()`. Release notes: "Graduated the Expressive theming". Source still carries a TODO to switch to an expressive typography default. | [primary] [M3-Theme], [M3-Rel] |
| `MotionScheme` (`standard()`, `expressive()`), read via `MaterialTheme.motionScheme` | Stable. The experimental `LocalMotionScheme` was deprecated and then removed during the 1.5.0 alphas; it is not in the 1.5.0 API surface, so use `MaterialTheme.motionScheme`. *(2nd pass)* | [primary] [M3-Motion], [M3-Rel], [M3-Api150] |
| `MaterialShapes` + `toShape()` / `toPath()` | **Experimental** in 1.5.0. The underlying `RoundedPolygon` and `Morph` types come from the separate `androidx.graphics:graphics-shapes` library (at 1.2.0-alpha01 on `androidx-main`), so a morphing bead need not depend on the experimental M3 wrappers. *(2nd pass)* | [primary] [M3-Rel], [M3-Api150] |
| `LoadingIndicator`, `ContainedLoadingIndicator` | **Experimental** (`@ExperimentalMaterial3ExpressiveApi` in source) | [primary] [M3-Rel], [M3-LoadSrc] |
| `HorizontalFloatingToolbar`, `VerticalFloatingToolbar` | Stable; "built-in overflow handling"; standard and vibrant colour sets | [primary] [M3-Rel], [M3-FTB] |
| `FloatingActionButtonMenu`, `ToggleFloatingActionButton` | Stable: no experimental annotation in the `1.5.0-beta01` API signature file or in `androidx-main`. *(2nd pass)* | [primary] [M3-FabSrc], [M3-Api150] |
| `ButtonGroup` | Stable; "adaptive width squishing via `Modifier.animateWidth`" | [primary] [M3-Rel] |
| `SplitButtonLayout` with `SplitButtonDefaults.LeadingButton` / `TrailingButton` | Stable. *(Corrected in 2nd pass: the first pass had the names reversed. Source and the 1.5.0 API file expose `SplitButtonLayout`; there is no `SplitButton` composable.)* | [primary] [M3-Api150] |
| `ToggleButton` family | Stable; "expressive shape morphing" | [primary] [M3-Rel] |
| Wavy progress indicators | Stable. The composables are `LinearWavyProgressIndicator` and `CircularWavyProgressIndicator` in both source and the 1.5.0 API file; ignore the `WavyLinearProgressIndicator` spelling the first pass saw in a release-notes excerpt. *(2nd pass)* | [primary] [M3-WavySrc], [M3-Api150] |
| `Typography(fontFamily = …)` constructor overloads | New in 1.5.0 (absent from the 1.4.0 API file). The parameter is named `fontFamily`, not `defaultFontFamily`. *(Corrected in 2nd pass.)* | [primary] [M3-TypoSrc], [M3-Api150] |
| `Text` with `ColorProducer` | New in 1.5.0; animates colour in the draw phase without recomposition | [primary] [M3-Rel] |

### B.3 Motion physics: the actual numbers

Spatial specs are "designed to be applied to animations that may change the shape or bounds of the component"; effects specs are for things like colour and alpha. [primary] [M3-Motion]

| Token | Standard (damping / stiffness) | Expressive (damping / stiffness) |
|---|---|---|
| Default spatial | 0.9 / 700 | 0.8 / 380 |
| Fast spatial | 0.9 / 1400 | 0.6 / 800 |
| Slow spatial | 0.9 / 300 | 0.8 / 200 |
| Default effects | 1.0 / 1600 | 1.0 / 1600 |
| Fast effects | 1.0 / 3800 | 1.0 / 3800 |
| Slow effects | 1.0 / 800 | 1.0 / 800 |

Source: [M3-StdTok], [M3-ExprTok] [primary]. The rule for Just Talk [inference]: size, position and silhouette use spatial springs; colour, opacity and glow use effects springs. An overlay that bounces its colour looks broken; one that bounces its shape looks alive.

### B.4 Shape

- **35 named shapes** as `RoundedPolygon`s: Circle, Square, Slanted, Arch, Fan, Arrow, SemiCircle, Oval, Pill, Triangle, Diamond, ClamShell, Pentagon, Gem, Sunny, VerySunny, Cookie4Sided, Cookie6Sided, Cookie7Sided, Cookie9Sided, Cookie12Sided, Ghostish, Clover4Leaf, Clover8Leaf, Burst, SoftBurst, Boom, SoftBoom, Flower, Puffy, PuffyDiamond, PixelCircle, PixelTriangle, Bun, Heart. [primary] [M3-ShapesSrc]
- **Morphing** between any two is supported through `Morph` and the `toShape` / `toPath` extensions; `LoadingIndicator` "morph[s] smoothly across a sequence of `RoundedPolygon` shapes". [primary] [M3-Rel]
- **Corner scale** (dp): extra-small 4, small 8, medium 12, large 16, large-increased 20, extra-large 28, extra-large-increased 32, extra-extra-large 48, full. [primary] [M3-ShapeTok]

### B.5 Typography and colour

- 15 baseline styles plus 15 **emphasized** counterparts (`displayLargeEmphasized` … `labelSmallEmphasized`). [primary] [M3-TypoSrc]
- Dynamic colour is available on Android 12+ through `dynamicLightColorScheme` / `dynamicDarkColorScheme`; "the system of tonal palettes is critical to making any color scheme accessible by default". [primary] [M3-Compose]
- Use role pairs (`primary` / `onPrimary`, `primaryContainer` / `onPrimaryContainer`); mixing roles produces poor contrast. [primary] [M3-Compose]

### B.6 Haptics

Principles, quoted from Android's guidance [primary] [Hap-Principles]:

- "Less is more."
- "Favor rich and clear haptics over buzzy haptics." "Given the choice of buzzy haptics or no haptics for touch feedback, choose no haptics."
- "Correlate event importance and frequency with strength." Effects can "become stronger as the interaction reaches a target", for example in "dragging, dropping or snapping actions".
- "We strongly recommend co-design of visual, audio, and haptic effects."
- Avoid legacy one-shot vibrations; a good key click lasts 10–20 ms.

Implementation facts [primary] [Hap-Feedback]:

- `View.performHapticFeedback` with `HapticFeedbackConstants` is the recommended path and "doesn't require the `VIBRATE` permission". It also honours the system `HAPTIC_FEEDBACK_ENABLED` setting, and the constants "have fallback behavior" so there is "no need to evaluate specific device support". An overlay's own view should be able to call it, but I did not test that. [inference for the last sentence]
- "All haptic feedback methods respect the user's touch feedback settings by default."
- Constants that exist in source: `LONG_PRESS`, `VIRTUAL_KEY`, `KEYBOARD_PRESS/RELEASE`, `CLOCK_TICK`, `CONTEXT_CLICK`, `TEXT_HANDLE_MOVE`, `GESTURE_START`, `GESTURE_END`, `CONFIRM`, `REJECT`, `TOGGLE_ON`, `TOGGLE_OFF`, `GESTURE_THRESHOLD_ACTIVATE`, `GESTURE_THRESHOLD_DEACTIVATE`, `DRAG_START`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`. [primary] [AOSP-Haptic] *(2nd pass, checked against AOSP release tags.)* `GESTURE_START`, `GESTURE_END`, `CONFIRM` and `REJECT` first appear in Android 11 (API 30). `TOGGLE_ON`, `TOGGLE_OFF`, `GESTURE_THRESHOLD_ACTIVATE`, `GESTURE_THRESHOLD_DEACTIVATE`, `DRAG_START`, `SEGMENT_TICK` and `SEGMENT_FREQUENT_TICK` first appear in Android 14 (API 34); they are absent from the Android 13 file. [primary]

### B.7 Edge-to-edge, predictive back, adaptive layouts

- **Edge-to-edge.** Targeting API 36: `windowOptOutEdgeToEdgeEnforcement` is "deprecated and disabled". [primary] [A16-BC]
- **Predictive back.** Targeting API 36: system back animations are on by default, "`onBackPressed` is not called and `KeyEvent.KEYCODE_BACK` is not dispatched anymore". [primary] [A16-BC]
- **Adaptive.** Targeting API 36: orientation, resizability and aspect-ratio restrictions "no longer apply on displays with smallest width >= 600dp". Targeting API 37: the opt-out "will no longer be available". [primary] [A16-BC], [A17-BC]
- **IME after rotation.** On Android 17 the previous keyboard visibility is not restored after an unhandled configuration change. A bubble that keys off keyboard visibility must expect the keyboard to vanish on rotation. [primary] [A17-All]; [inference]

### B.8 Live Updates and OEM "island" surfaces

Requirements [primary] [LiveUpd]:

- Style must be Standard, `BigTextStyle`, `CallStyle`, `ProgressStyle` or `MetricStyle` (`MetricStyle` is new in Android 17); no `RemoteViews`; not colorized; must be ongoing with a title.
- Manifest permission `android.permission.POST_PROMOTED_NOTIFICATIONS`; request with `setRequestPromotedOngoing`; check `NotificationManager.canPostPromotedNotifications`.
- Usage: "activities that are ongoing, user-initiated, and time-sensitive". They are not for "accelerated access to app functionality"; for that the docs point to a widget or a Quick Settings tile.
- Status chip: "maximum width of 96dp"; "if less than 7 characters, show the whole text"; a chronometer can run in the chip. *(2nd pass: both re-found; the 7-character rule is on the Compose version of the same page.)*
- Android 17 adds semantic colours (`SEMANTIC_STYLE_INFO`, `SAFE`, `CAUTION`, `DANGER`). *(2nd pass: the API and the `INFO` and `CAUTION` constants were re-found; `SAFE` and `DANGER` match the documented green and red roles but the constant names were not seen.)* [primary] [A17-Feat]

OEM surfaces now consume the same API: Samsung's Now Bar integrates Android 16 Live Updates in One UI 8; Xiaomi's island reportedly uses the native API; OnePlus Live Alerts integrate it. [secondary] [SamMobile-NowBar], [AA-OneUI8], [Heise-LiveAlerts]

**Fit for Just Talk [inference].** A hands-free or long dictation is ongoing, user-initiated and time-sensitive, so a Live Update with a count-up timer chip and Stop/Cancel actions is legitimate while recording or processing. A permanent "tap to dictate" Live Update is not; that job belongs to a Quick Settings tile and a Glance widget.

### B.9 Bubbles are not the container

- Notification bubbles: for apps targeting Android 11+, "a notification doesn't appear as a bubble unless it meets the conversation requirements"; "in real-world applications, use bubbles for messages by humans". [primary] [Bubbles]
- Android 17: "bubbles has been formalized as a proper windowing mode". Users create an app bubble "by long-pressing an app icon on the launcher"; large screens get a bubble bar in the taskbar. The first pass read that apps need `resizeableActivity="true"`; that detail was not re-found in the second pass. No API for an app to bubble itself is documented. [primary] [Bubbles], [AppBubbles]
- Implication [inference]: the dictation overlay stays a custom window. But Just Talk's own app should be bubble-friendly (resizable, sensible at small sizes), because a bubbled Just Talk history or scratchpad is a free feature on Android 17. The overlay must also avoid the taskbar bubble bar on tablets and foldables.

### B.10 Themed icons and widgets

- Since Android 16 QPR2, "Android automatically themes app icons for apps that don't provide their own"; according to 9to5Google's report apps cannot opt out (Google's beta notes, as excerpted, say only that the system can generate a themed icon automatically when an app provides none). Supplying a monochrome layer (possible since API 33) keeps control of the result. [primary, excerpt] [AdaptiveIcon]; [secondary] [9to5-Themed] (16 Sep 2025)
- Glance 1.2.0 is stable (26 Aug 2026, re-found on the release page) and adds generated previews (`providePreview`, `setWidgetPreviews`; the latter requires API 35). *(2nd pass: method name corrected from the Glance API file.)* [primary, excerpt] [Glance-Rel]; [primary] [Glance-Api]
- Targeting API 37, a widget update whose bitmaps exceed 6 × screen width × screen height bytes (1.5 full-screen ARGB bitmaps) throws `IllegalArgumentException`; lower targets only log a warning. Widgets should be vector and text, not bitmaps. *(2nd pass: corroborated by developer reports and a quoted crash message, not by a re-read of the official page; the limit is relative to the screen, not the widget.)* [primary] [A17-BC]

### B.11 Sound, the mic indicator and Android 17

- All apps on Android 17 with background audio "must have a visible activity or must be running a foreground service that is not of type `SHORT_SERVICE`". Apps targeting API 37 additionally need a foreground service with while-in-use capability. Violations do not throw: playback is silenced and focus requests return `AUDIOFOCUS_REQUEST_FAILED`. The page refers to "silent failures" and documents `adb shell cmd audio set-enable-hardening throw` to surface them in testing. *(2nd pass; the first pass's exact quote "fail silently" was not re-found.)* [primary, excerpt] [A17-Audio]
- Android 12+ shows a system privacy indicator whenever the microphone is in use; AOSP requires the microphone and camera indicators to be green "(or a variation of green)". *(Wording corrected in 2nd pass.)* [primary, excerpt] [AOSP-Privacy]
- Implications [inference]: (1) cue sounds are a nice-to-have layered on visual and haptic feedback; (2) the system's green dot appears whenever Just Talk records, so the overlay's own "live" signal should appear and disappear in step with it, never before or after.

---

## 4. Part C — Voice UI references and patterns

### C.1 Product-by-product

| Product | Listening | Processing | Text preview | Notable | Tag / source |
|---|---|---|---|---|---|
| **Wispr Flow** desktop | Dark chip, ~11 white bars from live audio; handle grows into chip | "Brief, understated" | None (post-hoc) | Start and end sounds; flat bars and warning after 5 s silence | [secondary] [Eliza], [FG18] |
| **Wispr Flow** Android | Circle with live waveform, ✓ and X | Cancel only | None | Fixed sound; snooze drop target with haptic | [secondary] [FG6]; X per [D-First] via 01 |
| **Superwhisper** desktop | Two window styles: Classic (waveform above a text area) and Mini (a small pill with a short waveform), or None. Hover reveals stop and mode switch. | — | Text area in Classic | Reviewed as "intrusive" (unpinned quote); Android bubble since about Sep 2026 (launch month from third-party reviews, not from Superwhisper), phones only | [primary, excerpt] [SW-Rec]; [secondary] [Closetalk51], [SW-Play] |
| **Typeless** Android | Keyboard with a large mic; bubble since 2.10.0 (28 Oct 2026). One user describes it as appearing when a field is focused, summonable from the keyboard's accessibility button, tap to start and tap to stop. *(Corrected in 2nd pass: the "three show modes" in the first pass were the Hex project's own proposal, not Typeless.)* | — | None | One user reports no cancel: "Once you stop recording, it pastes no matter what." (a single GitHub comment, not confirmed by Typeless's docs) | [secondary] [Typeless-210], [Hex2730] |
| **Aqua Voice** (desktop; Realtime Mode runs on Mac and PC and is on the Max plan) | Toolbar | — | "See words live in the Aqua toolbar" (Realtime Mode, renamed July 2026) | A reviewer credits it as one of the few with live preview | [primary, excerpt] [Aqua] |
| **Granola** Android | Bubble; size, opacity, theme settings | — | "Live typing" shows words as you speak; the first pass read it as off by default, which the second pass could not confirm | "Keep screen on while dictating" | [primary, excerpt] [Granola-Android] |
| **Monologue** | Window "mostly hiding off-screen to the side" with a waveform that reacts | — | — | Described by MacStories as skeuomorphic and reminiscent of iOS 6 (the exact wording was not re-found); praised as the most polished | [secondary] [MacStories], [Cassinelli] |
| **Willow** iOS | Custom keyboard, taller than stock ("about 100 pixels taller") with a magic-pen rewrite menu | — | — | Height is itself a complaint | [secondary] URL not pinned; candidates [Willow-Rev], [MTE-Willow] |
| **Gboard Rambler** (Pixel 10/11) | "A glowing animation" on the keyboard | Text held until Done | None ("stays clear of real-time typing", URL not pinned) | Swipe the keyboard down to leave a floating rectangle. One outlet instead describes a waveform in the suggestion strip, so the look may vary by build. | [primary, excerpt] [Rambler-Help]; [secondary, one press outlet, not linked] |
| **ChatGPT voice** | Was a full-screen pulsing blue orb | — | Since 25 Nov 2025 voice runs inline with a live transcript | Orb kept as "Separate mode" | [secondary] [TC-ChatGPT] |
| **Gemini Live** | Feb 2026: floating pill with waveform background and transcript above. Apr 2026: floating overlay, waveform centre. Oct 2026: an unreleased test of a circular button with animated dots and blue glow. | — | Transcript above pill | Sep 2026: the Gemini overlay gained a minimise-to-bubble control; [Android Headlines](https://www.androidheadlines.com/2026/09/google-gemini-overlay-minimize-button-android-multitasking.html) notes the overlay "traditionally covers a large portion of the display" (2nd pass: the quote is theirs, not 9to5Google's, and no source says the change followed complaints) | [secondary] [9to5-GemFeb], [9to5-GemApr], [AA-GemOct], [9to5-GemMin] |
| **Pixel Recorder** | "Thicker, simpler waveform" after its M3 Expressive redesign (Aug 2025) | — | Live transcript tab | Oblong play / rectangular pause morph | [secondary] [9to5-Recorder] |
| **Nothing** | Flip to Record: phone face down, hold Essential Key; "a new glyph light pattern signals recording in real time" (URL not pinned) | — | — | Hardware-first feedback | [secondary] candidate [Nothing-Flip] |
| **Wispr iOS** | Live Activity / Dynamic Island with stop and save | — | — | Recording continues when locked | [secondary] [FG5] |
| **Apple dictation** | Mic key on keyboard; keyboard stays up | — | Inline | I found no reliable description of the current visual indicator | gap |

### C.2 Patterns worth keeping, and their costs

1. **Bars are the cliché.** Wispr, Superwhisper, Recorder and most similar apps use a bar waveform. One vendor blog post describes a pill built from "14 buckets, one per bar" (not re-checked in the second pass). [secondary, single vendor blog] [Freestyle] A different meter is the cheapest way to look original. [inference]
2. **Size beats colour for "hot mic".** The Wispr field study's insight, "growth, not recoloring", is right: at 8 pt a colour change is too subtle. [secondary] [Eliza] Just Talk should change silhouette *and* colour. [inference]
3. **Meters must be real.** Bars "driven by live audio" that flat-line in silence double as a dead-mic detector. A decorative animation hides failures. [secondary] [Eliza]
4. **Live text is valued but optional.** Aqua's reviewers praise it (on desktop); Granola offers it as an option (default state unconfirmed); Gboard Rambler deliberately withholds text. A preview that rewrites itself can be distracting, so it should be a setting with a calm default. [inference from sources above]
5. **Overlays shrink over time.** Gemini went from near full-screen to pill to minimisable bubble within 2026. The direction of travel is smaller and more dismissible. [secondary] [9to5-GemMin]
6. **Undo should be scoped and safe.** TypeWhisper Android shows "Undo, Original and Correct" immediately after a dictation. A TypeWhisper Mac change (pull request merged 1 Oct 2026) makes undo a no-op, with feedback, if the caret moved, the text was edited or the app or field changed. Wispr's documented desktop "Undo" reverses a cancellation, which is a different thing, and Wispr Android has no undo (01). [primary, excerpt] [TW-Android], [D-HandsFree]; [secondary] [TW-PR1409]
7. **Sound: few, short, learnable.** Google's earcon guidance: limit use to "just a few sounds that are easily distinguishable"; Material: sounds played often should be short and "suitable for being played multiple times"; "building silence into a UI design is just as important". [primary, excerpt] [Earcons], [M2-Sound]
8. **Hardware light is the most honest indicator.** Nothing's glyph pattern for recording and Android's green privacy dot both say "mic live" without any app chrome. [secondary] [Nothing-Flip]; [primary, excerpt] [AOSP-Privacy]

---

## 5. Part D — Floating overlay UX on Android

### D.1 Physics: chat heads and the system dismiss target

- Facebook built the Rebound spring library because Android's animator framework was time-based; the team wanted "velocity, friction, and spring forces" in the movement of Chat Heads. Flung heads "attract toward the edge of the screen and eventually come to rest". [primary, excerpt] [FB-Rebound] (10 Dec 2013)
- AOSP's `MagnetizedObject` (used by system bubbles) documents the dismiss-target grammar [primary] [AOSP-Magnet]:
  - Entering the magnetic field makes the object "animate to the target and become 'stuck' there", with `EFFECT_HEAVY_CLICK`.
  - Leaving the field plays `EFFECT_TICK`.
  - `flingToTargetMinVelocity = 4000f` px/s; `flingUnstuckFromTargetMinVelocity = 4000f`; `stickToTargetMaxXVelocity = 2000f` (a fast horizontal pass does not stick).
  - `flingToTargetWidthPercent = 3f`: a fling aimed within three target-widths counts.
  - Spring: `STIFFNESS_MEDIUM`, `DAMPING_RATIO_NO_BOUNCY`.
  - *(2nd pass)* These are the class defaults, all confirmed in source. The class is internal WM Shell code (Apache 2.0), not a public API. System bubbles use it and override some values: the collapsed stack keeps 4000 px/s, a bubble dragged out of the expanded row needs 6000 px/s, and the fling width is computed from screen width. Its haptics call the vibrator directly and need the `VIBRATE` permission, unlike `performHapticFeedback`. [primary] [AOSP-BubbleStack], [AOSP-BubbleExpanded]
- Wispr's snooze target only appears on a slow drag ("a quick flick will not show the target"). [primary via 01] [D-Snooze] The system pattern supports both slow drag and fling. [inference]

### D.2 Edge handles and floating keyboards

- Samsung's Edge panel handle offers Position (left/right, draggable), **Lock handle position**, Style (colour), Transparency (Low–High), Size (Small–Large), Width (Thin–Thick) and Vibration on touch. This is the best mainstream precedent for a customisable edge affordance. [primary, excerpt] [Samsung-Edge]
- Gboard's floating keyboard re-docks when dragged to the bottom edge, remembers its location, and shows its drag outline for only a few seconds after switching modes. [secondary] [AA-GboardFloat], [CW-Gboard], [9to5-GboardFloat]
- Android 11+ inline autofill puts password-manager suggestions inside the keyboard's suggestion strip, with content hidden from the keyboard until chosen. It is the least intrusive "overlay" Android has, but only the active keyboard can host it. [primary, excerpt] [IME-Autofill] A Just Talk keyboard mode could show a dictate chip there; the bubble cannot. [inference]

### D.3 Hold, lock and cancel: the WhatsApp grammar

- Original: hold the mic to record, release to send. 2017: after about half a second a padlock appears; slide up to lock. "Slide to cancel" remains; in locked mode a visible Cancel replaces the slide. 2022: draft preview before sending. [secondary] [MR-WhatsApp] (28 Nov 2017); [primary, excerpt] [Meta-Voice] (Mar 2022)
- A later beta tested tap-to-start; coverage said it "could potentially lead to accidental activation" because a tap alone starts recording. [secondary, URL not pinned]
- An open-source Compose Multiplatform reimplementation defaults to 80 dp for both slide-to-lock and slide-to-cancel and a 500 ms minimum hold. `lockThresholdDp = 100.dp` and `cancelThresholdDp = 60.dp` appear only as a tuning example in its README. These are one small library's values, not WhatsApp's. *(Corrected in 2nd pass from the library source; the first pass presented the README example as the values used.)* [secondary] [VoiceMsgLib], [VoiceMsgSrc]
- The elizaOS pill specification (the same issue as the Wispr frame study, closed as completed on 5 Sep 2026) uses 150 ms to separate click from hold, cancels silently on a hold under 500 ms with an empty transcript, and cancels on release more than 44 px off the pill. These are that project's own design values, not measurements of Wispr. *(2nd pass)* [secondary] [Eliza]
- Wispr Android has tap and hold but no slide gestures, no lock from hold, and needs half a second between presses. [primary via 01] [D-First]

### D.4 Reach and handedness

- Hoober's 2013 observation of 1,333 people using phones: 49 % one-handed, 36 % cradled, 15 % two-handed *(corrected in 2nd pass; the first pass had 10 %)*. Follow-up work summarised in the same sources found people touch the centre of the screen most accurately and the corners least accurately. The data is over a decade old and phones have grown. [secondary] [Hoober], [Smashing-Thumb]
- Implications [inference]: default dock is the thumb-side edge in the middle third of the screen height; never in a corner; a left-handed switch mirrors everything, including slide directions; on foldables and tablets, dock within thumb arc of the gripping hand, not at the far edge.

### D.5 Occlusion, auto-hide and position memory

What exists today:

- Wispr hides with the keyboard by default (an optional setting lifts this, *(corrected 2026-12-24, addendum 13)*), in password/numeric fields and in banking apps; it has shrink-after-5-s, shrink-to-dot and shrink-in-search-fields; it resets position after snooze; no per-app memory is documented. [primary via 01]
- Android's own guidance on bubbles: they "use screen real estate and cover other app content", so use them only when important. [primary] [Bubbles]
- Gemini's minimised bubble shipped with a bug where it "resets to the bottom-right corner after every minimization". Position amnesia is noticed immediately. [secondary] [9to5-GemMin]

Rules I recommend [inference]:

1. Never overlap the focused field's caret line, the keyboard, or the host app's primary action (send button). Learn the send-button region per app from accessibility node bounds.
2. Rest as an edge tab, not a floating disc. Bloom only when a field is focused.
3. Remember position per app and per orientation; fall back to a global default.
4. Hide automatically in full-screen video, camera, games, screenshots and screen recording; explain why in a one-line "hidden because…" note in the app.
5. Never let a hidden state strand the user: a Quick Settings tile and a notification action always work.

### D.6 Accessibility

- **Target size.** Android: "ensure all touch targets are at least 48 dp, even if this extends past the UI element visual"; 48 dp is about 9 mm. [primary, excerpt] [A11y-Design], [A11y-Target] WCAG 2.2 AA (2.5.8): at least 24×24 CSS px or sufficient spacing. [primary, excerpt] [W3C-Target] Wispr's 0.7× and dot states may fall below 48 dp visually; the touch target must not shrink with the visual. [inference]
- **Dragging.** WCAG 2.2 AA (2.5.7): anything done by dragging needs a single-pointer alternative. [primary, excerpt] [W3C-New22] Move, snooze, lock and cancel therefore each need a tap path and a TalkBack custom action. Android's guidance: don't "rely on gestures to complete all actions". [primary, excerpt] [A11y-Design]
- **Screen readers.** Wispr announces bubble states to TalkBack (for example "Flow Bubble is reconnecting. Dictation paused.") but its setup videos lack descriptions. [primary via 01] [D-A11y] One AOSP commit note says TalkBack could not swipe focus off `TYPE_ACCESSIBILITY_OVERLAY` windows; I could not confirm whether this still holds. [secondary, unverified]
- **Reduced motion.** Android exposes "Remove animations" only indirectly; apps read `Settings.Global.ANIMATOR_DURATION_SCALE == 0` as the signal. [secondary] [Dev-ReducedMotion] Wispr says it respects reduced motion. [via 02] [D-A11y]
- **Contrast.** A translucent bubble over arbitrary app content cannot guarantee contrast unless it adapts. Use an outline or scrim that keeps the bead's edge at 3:1 against whatever is beneath, and never go below a user-set opacity floor while armed. [inference]
- **Colour independence.** Every state must be identifiable by shape, icon and label with colour removed. [inference]
- **No motion-only or shake-only gestures.** Wispr's shake-to-unsnooze is an accessibility and reliability liability. [inference from D-Snooze]

---

## 6. Part E — Customisation UX patterns

### E.1 What the famous products actually do

| Product | Pattern | Lesson | Tag / source |
|---|---|---|---|
| **Tasker** | Four tabs (Profiles, Tasks, Scenes, Variables); share by link through TaskerNet; a "Tasky" easy mode appeared in the 6.0 beta | Power without guidance fails beginners: the interface "offers few clues to the uninitiated as to what to do first". Sharing "addresses what might be the biggest challenge for Tasker newbies". | [secondary] [AC-Tasker], [AA-TaskerNet] |
| **Nova vs Niagara** | Nova: "a dizzying array of customization options". Niagara: "all about minimalism and simplicity". | Two valid poles. Press reports say Nova's development stalled after its owner reduced the team in 2024, and that the app was sold in January 2026. The reports do not blame the option count; that a deep option surface needs sustained maintenance is my inference. *(2nd pass)* | [secondary] [AA-Niagara], [AA-Nova10] |
| **Kustom (KWGT)** | WYSIWYG editor, formulas, globals, reusable Komponents; a module can be shared as clipboard text between `##KUSTOMCLIP##` markers | Text-based sharing travels anywhere (forums, chats). Globals are stored values that formulas across a widget can reference, which is what makes one preset re-themeable. A limit to design around: Kustom's text clips do not carry globals, bitmaps or custom fonts, so a shared module can arrive incomplete. *(2nd pass)* | [primary, excerpt] [Kustom] |
| **Samsung Good Lock** | A hub; modules are opt-in (they are not installed automatically; the user chooses which to activate), grouped into "Make up" (looks) and "Life up" (function) | Split looks from behaviour; make depth opt-in per area. | [secondary] [TA-GoodLock], [AA-GoodLock] |
| **Samsung Edge handle** | Position, lock, colour, transparency, size, width, vibration on one screen | A complete, small property sheet for an edge affordance. | [primary, excerpt] [Samsung-Edge] |
| **Raycast** | Export bundles eleven categories into one passphrase-protected `.rayconfig`; import shows a per-category checklist and leaves unchecked categories untouched (2nd pass: the phrase "nothing is overwritten" belongs to the manual's V1-migration section, not to `.rayconfig` import, so conflict handling on import is unconfirmed) | Selective, safe import; encrypted export. | [primary, excerpt] [Raycast-IE] |
| **Obsidian** | Restricted mode blocks community plugins until turned off; CSS snippets live in `.obsidian/snippets/` | A safety gate before third-party content; a file-based escape hatch for experts. | [secondary] plugin docs surfaced in search |
| **Dia** | Skills: user-created shortcuts made from a prompt; a community gallery; private or shared | Create customisation in natural language; share optionally. | [secondary] [TC-Dia] (21 Jul 2025) |
| **Nothing Playground** | Describe a widget, AI builds it; a community storefront (Playground) for sharing and downloading creations, Glyph toys, camera presets and EQ profiles (the first pass's "re-mixing" quote was not re-found) | Remix culture; presets as first-class objects. | [secondary] [DL-Nothing] (30 Sep 2025) |
| **Granola / Wispr** | Bubble size, opacity, (Granola) theme | The category's current ceiling is three sliders. | [primary, excerpt] [Granola-Android], [D-Bubble] |
| **voice-bubble** (open source) | "Only while typing", size, vibration, position; theme same-as-phone/light/dark; pinch to resize; "skins and sounds" | Direct manipulation (pinch) beats a settings slider. | [primary; a small personal repository with no licence file] [VoiceBubble] |

Progressive disclosure, as NN/g defines it, "defers advanced or rarely used features to a secondary screen, making applications easier to learn and less error-prone". [secondary, quoted via third parties] [NNg]

### E.2 A customisation model for Just Talk [inference]

Three layers, each complete on its own:

1. **Pick** (30 seconds). Three to five whole-experience presets with live preview, for example Quiet, Standard, Pro HUD, High-visibility, Left-handed. Choosing one sets look, gestures, sounds, haptics and auto-hide rules together.
2. **Tune** (minutes). Per-property controls grouped as Good Lock does: *Look* (skin, colour source, shape family, size, opacity, labels), *Feel* (motion amount, haptics, sounds), *Behaviour* (when to show, where to dock, auto-hide rules, snooze durations), *Gestures* (what tap, hold, double-tap, slide directions and long-press do). Every control previews on a real bead at the top of the screen. Size and position are also adjustable directly on the overlay: pinch to resize, drag to place.
3. **Lab** (expert). Per-app profiles; a plain-text theme and config format; import and export with a selective checklist and optional passphrase; share as link, QR code or clipboard text; intents for Tasker and Routines; a community gallery behind a restricted-mode gate.

Guard rails that the references show are needed:

- Search across all settings.
- "Changed from default" filter and per-section Reset. Wispr has Reset on size and opacity only. [primary, excerpt] [D-Bubble]
- Accessibility floors that customisation cannot break: 48 dp target, 3:1 edge contrast, a non-colour state cue.
- A safe mode gesture that restores the default overlay if a custom skin makes it unusable.

---

## 7. Three original visual directions

All palettes below were checked with the WCAG contrast formula; ratios are computed, not estimated. All typefaces are SIL OFL in the Google Fonts repository. [primary] [GF] None uses cream paper, a serif, lilac, forest teal, audio bars or a speech-bubble mark.

### 7.1 Direction 1 — "Beacon" (recommended)

**Concept.** A warm signal light. One colour, Beacon orange, means "the microphone is open" and is used for nothing else: not for buttons, links, badges or marketing. Everything else is ink navy and porcelain. Material 3 Expressive shapes and springs carry the personality. The overlay is a bead whose silhouette changes with state, so state reads without colour.

**Palette.**

| Role | Dark theme | Light theme | Contrast |
|---|---|---|---|
| Surface | Ink `#101728` | Porcelain `#F7F7F5` | — |
| Raised surface | Ink Raised `#1B2540` | White `#FFFFFF` | — |
| Text | Porcelain `#F7F7F5` | Ink `#101728` | 16.66:1 both ways |
| Secondary text | Slate `#9AA3B8` | Slate Deep `#5A6275` | 7.07:1 / 5.69:1 |
| **Mic live** | Beacon `#FF5A1F` | Beacon `#FF5A1F` fill; Beacon Deep `#B93A0A` for text and thin strokes | Beacon on Ink 5.73:1; Beacon Deep on Porcelain 5.33:1 |
| On mic-live | Ink `#101728` | Ink `#101728` | 5.73:1 (white on Beacon is only 3.12:1, so do not use white) |
| Done | Mint `#3DDC97` | Mint Deep `#0B7A4B` | 10.11:1 / 5.02:1 |
| Error | Raspberry `#FF4F8B` | Raspberry Deep `#C2185B` | 5.74:1 / 5.48:1 |
| Processing | No hue: Porcelain shimmer on Ink | Ink shimmer on Porcelain | — |

Error is raspberry rather than red so it never reads as a darker Beacon. App chrome may follow wallpaper dynamic colour as an option; the mic-live colour never changes.

*(2nd pass)* All 33 ratios quoted in sections 7.1 to 7.3 were recomputed independently and match. One gap the table does not show: Beacon `#FF5A1F` as a fill directly on the light Porcelain surface is only 2.91:1, below the 3:1 edge-contrast floor this report sets in D.6 and E.2. In the light theme a Beacon fill therefore needs an Ink or Beacon Deep outline (Beacon Deep on Porcelain is 5.33:1), or must sit on a darker container. Beacon on Ink Raised is 4.86:1.

**Type.** Display and numerals: **Bricolage Grotesque** (variable `opsz`, `wdth`, `wght`). Interface: **Instrument Sans** (variable `wdth`, `wght`; the width axis lets overlay labels tighten instead of truncating). Transcript and live preview: **Atkinson Hyperlegible Next**, chosen for letter differentiation. Timers and technical readouts: **Geist Mono**.

**Shape and motion.**

- Resting: an **edge tab**, a half-pill 12 dp proud of the screen edge and 40 dp tall, with a 48 dp touch target.
- Armed: the tab blooms into a 44 dp soft square (four-sided cookie), fast spatial spring (0.6 / 800) for a small, quick overshoot.
- Listening: the bead becomes a scalloped nine-sided cookie. **Scallop depth follows input level** in real time; silence is a perfect circle. A thin outer ring shows elapsed time against the session limit.
- Colour and opacity changes use effects springs only (no bounce).
- Reduced motion: states cross-fade; the level shows as a five-step ring; no morphing.

**Overlay states.**

| State | Shape | Colour | Motion | Haptic | Sound (optional) |
|---|---|---|---|---|---|
| Idle | Edge tab | Tonal, 60–80 % opacity, auto-outline for 3:1 | Still | — | — |
| Armed (field focused) | Soft square, glyph | Ink Raised / Porcelain | Bloom | — | — |
| Listening (hold) | Scalloped bead + time ring | Beacon fill, Ink glyph | Scallops track voice | `GESTURE_START` | Rising two-note |
| Listening (locked) | Pill: timer · stop · cancel · mode | Beacon fill | Stretch to pill | `TOGGLE_ON` | — |
| Processing | Circle with wavy perimeter stroke | Beacon drains to neutral in ~150 ms, exactly when the mic closes | Wavy stroke travels | `GESTURE_END` | Falling two-note |
| Done | Circle with check, then Undo chip for 6 s | Mint pulse, then neutral | Check draws; chip slides out | `CONFIRM` | — |
| Error | Soft burst with retry glyph | Raspberry | One short shake, then still | `REJECT` | Single low note |
| Offline | Outlined (hollow) bead with small glyph; "local" pip if an on-device engine is active | Neutral outline | Still | — | — |
| Needs attention (permission lost) | Edge tab with a notch badge | Raspberry dot | Still | — | — |

### 7.2 Direction 2 — "Tally Light"

**Concept.** Broadcast and studio hardware. Graphite panels, segmented LED meters, and a tally light that turns phosphor green when the mic is live, the same colour family as Android's system mic indicator, so the two signals agree. Technical type, tabular numerals, every readout visible. For people who want an instrument.

**Palette.** Graphite `#15171A`; Panel `#1E2126`; Readout white `#E6E8EB` (14.63:1); Muted `#8B929C` (5.72:1); Phosphor (live) `#3DDC84` (10.06:1); Amber (processing) `#FFB020` (9.82:1); Tally red (error) `#FF453A` (5.27:1). Light theme: surface `#EEF0F2`, text `#15171A` (15.72:1), live `#0A7D3E` (4.58:1), processing `#8A5A00` (5.19:1), error `#C4281C` (5.01:1).

**Type.** Display: **Space Grotesk**. Interface: **Geist**. Readouts: **Martian Mono** (variable width) or **JetBrains Mono**.

**Shape and motion.** Rectangles with 8–12 dp corners, 1 dp hairlines, LED segments. Standard motion scheme (damping 0.9, almost no overshoot). No morphing; segments switch.

**Overlay states.** Idle: a 6×40 dp "fader cap" at the edge. Listening: an eight-segment vertical LED ladder driven by level, plus a green tally dot and a mono timer. Processing: amber segments chase upward. Done: all segments flash green then dim; readout such as "42 w · 0.8 s". Error: tally blinks red twice, label "RETRY". Offline: tally hollow, label "LOCAL" or "OFFLINE".

**Trade-off.** Most distinct from Wispr's softness and best for power users, but colder, and traffic-light colours need the shape and label cues for colour-blind users.

### 7.3 Direction 3 — "Chameleon"

**Concept.** The overlay that disappears. Colour comes from the user's wallpaper (Material You dynamic colour) and adapts to the luminance of whatever is under the bead. One soft pebble shape. State is carried by breathing motion and a single ring, not by hue. For people who found Wispr's bubble "in the way".

**Fallback palette** (no dynamic colour). Basalt `#121417`; Fog `#F4F5F7`; text `#ECEEF1` on Basalt (15.87:1); Muted `#959BA6` (6.60:1); Honey (listening) `#F2B134` (9.76:1); Sage (done) `#8FD3A8` (10.59:1); Rose (error) `#FF8FA3` (8.53:1). Light: Honey Deep `#8A5F00` (5.18:1), Sage Deep `#1F6F43` (5.64:1), Rose Deep `#B3261E` (5.99:1) on Fog.

**Type.** Interface: **Hanken Grotesk**. Transcript: **Atkinson Hyperlegible Next**. Numerals: **Atkinson Hyperlegible Mono**.

**Shape and motion.** One superellipse pebble (Oval / Pill / Bun family). Slow spatial springs (0.8 / 200), low amplitude.

**Overlay states.** Idle: 40 % opacity pebble that auto-tints for 3:1 edge contrast. Listening: the pebble breathes with the voice (scale 1.00–1.12) inside a thin honey ring. Processing: the ring becomes a rotating wavy line. Done: the ring closes and fades. Error: the ring opens a gap and shows a rose dot. Offline: dashed ring.

**Trade-off.** Calmest and most "native", but weakest brand recognition and the least legible mic-live signal; motion-only state needs strong reduced-motion fallbacks.

### 7.4 Comparison and recommendation

| Criterion | Beacon | Tally Light | Chameleon |
|---|---|---|---|
| Distance from Wispr's look | High | Highest | Medium |
| Honest "mic is live" signal | Strong (reserved colour + shape) | Strong (tally + system-green rhyme) | Weak (motion only) |
| Uses M3 Expressive strengths | Fully (morph, springs) | Partly | Partly |
| Mainstream warmth | High | Low | High |
| Colour-independent states | Yes (distinct silhouettes) | Needs labels | Needs care |
| Brand recognisability | High | High | Low |

**Recommendation: Beacon** as the brand and default, for four reasons:

1. It is the furthest from Wispr on every axis that matters to a first glance (hue, typography, overlay shape, meter style) while staying warm.
2. Its central rule, one colour reserved for an open microphone, answers the trust problem that the permissions complaints show (03 ranks "scary permissions" as a major complaint).
3. It is built from what Android's 2026 design system does best, shape morphing and spring motion. The spring motion scheme is stable in Compose Material 3 1.5.0; the preset `MaterialShapes` and the `toShape()` helper are still experimental, while the underlying `graphics-shapes` morphing is a separate library. *(2nd pass)*
4. Each state has its own silhouette, so it survives colour blindness, low opacity and greyscale.

Ship **Tally Light** and **Chameleon** as built-in skins. The theming engine must exist anyway for "maximum customisability", and three first-party skins prove it works. Borrow two behaviours into the default regardless of skin: Chameleon's adaptive edge contrast and quiet idle, and Tally's optional numeric readouts (a "Pro HUD" toggle).

---

## 8. Signature interaction ideas

Ideas that would make the overlay feel far better than a plain bubble. All are [inference] grounded in the cited patterns.

1. **The shape is the meter.** Scallop depth tracks input level; silence is a smooth circle. No bars anywhere.
2. **One colour means "mic open".** It appears when capture starts and drains the moment capture stops, in step with Android's green indicator.
3. **Edge tab, not a floating disc.** Rests against the edge; blooms on focus; retracts when the keyboard closes without lingering.
4. **Caret-aware placement.** The bead dodges the caret line, the keyboard and the host app's send button, and remembers a position per app and orientation.
5. **Hold, slide to lock, slide to cancel.** Push-to-talk with ghost targets that appear after about 300 ms: slide up to lock hands-free, slide inward to cancel. `GESTURE_THRESHOLD_ACTIVATE` at each threshold. Every gesture has a tap equivalent.
6. **Cancel always exists, including after you stop.** A short "holding" window before insertion with a visible Cancel; one user reports that Typeless has none.
7. **Undo chip.** For 6 seconds after insertion: Undo · Original · Redo as… Undo only acts if the field is unchanged; otherwise it explains why.
8. **Whisper ribbon.** Optional live preview docked above the keyboard, interim words shaded lighter than settled ones; tap a word to correct it before insertion. Off by default.
9. **Mode dial.** In the locked pill, swipe horizontally to change mode (Verbatim / Clean / Polish) or language, with a `SEGMENT_TICK` per stop.
10. **Time ring.** The outer ring shows the session budget; a soft tick at 60 seconds remaining replaces Wispr's single heavy buzz.
11. **Dead-mic honesty.** If the level flat-lines for 2–3 seconds the bead says "Can't hear you" and offers the mic picker. Wispr waits 5 seconds on desktop.
12. **Engine pip.** A tiny mark shows whether this dictation runs on-device or in the cloud.
13. **Magnetic targets with choices.** Drag toward the bottom for Snooze (15 min, 1 h, until tomorrow, in this app) and "Pin here for this app". System-style magnet physics. Flings count.
14. **Pinch to resize, on the bead itself.** Continuous size; the 48 dp touch target never shrinks.
15. **Never-lose-text shelf.** Long-press the bead for the last five results with Insert, Copy and Retry.
16. **Live Update while away.** If recording continues after the bead is hidden or the app changes, a status-bar chip shows a count-up timer with Stop and Cancel on the lock screen.
17. **Quiet rules you can read.** Auto-hide in full-screen video, camera, games and screen capture, with a visible "hidden because…" reason and one-tap override. No shake gestures.
18. **Left-handed mirror.** One switch flips docking side, slide directions and pill layout.
19. **Three sounds, all optional.** Start, stop, error; each has a haptic twin; a silent preset; per-app overrides.
20. **Teach by ghosting.** First-run coaching shows a ghost bead performing each gesture in place, with text descriptions for TalkBack, instead of looping videos.
21. **Accessible by construction.** TalkBack actions for Start, Stop, Lock, Cancel, Move left/right, Snooze; Switch Access support; state announcements; reduced-motion path; high-visibility preset.
22. **Skins and shareable presets.** Beacon, Tally Light and Chameleon built in; export any setup as a link, QR code or text.

---

## 9. Design implications for Just Talk

**Identity**

1. Adopt the do-not-copy list in A.6 as a hard constraint for brand and product.
2. Use Beacon as the default; keep the mic-live colour out of every non-recording use.
3. Design the logomark without audio bars or a speech bubble; the bead silhouette can be the mark.
4. Supply a monochrome adaptive-icon layer so Android's themed icons render the mark as intended (B.10).

**Platform fit**

5. Build on `MaterialExpressiveTheme` with `MotionScheme.expressive()`; isolate experimental APIs (`MaterialShapes`, `toShape()`, `LoadingIndicator`) behind an internal wrapper so a signature change does not ripple, or build the bead directly on `graphics-shapes`.
6. Spatial springs for geometry, effects springs for colour, everywhere.
7. Target API 37 behaviour from day one: edge-to-edge, predictive back, fully resizable activities, no orientation locks.
8. Use a Live Update only for an active session; use a Quick Settings tile and a Glance widget for quick start. Keep widgets vector-only.
9. Do not use system bubbles for the overlay; do make the main app bubble-friendly.

**Overlay**

10. Rest as an edge tab; bloom on focus; retract with the keyboard.
11. Never cover the caret, keyboard or send button; remember position per app.
12. Implement hold / lock / cancel starting from the open-source references in D.3 (80 dp to lock, 80 dp to cancel, hold detection somewhere between 150 and 500 ms) and tune in testing. These are starting points from two small third-party projects, not validated values. *(Corrected in 2nd pass.)*
13. Use AOSP's magnet grammar for dismiss and snooze, including fling (reimplemented: the AOSP class is internal and needs `VIBRATE` for its haptics).
14. Keep a pre-insert cancel window and a post-insert safe undo.
15. Make live preview optional and off by default.

**Feedback**

16. Every state has a distinct shape, an icon, a TalkBack announcement and a haptic; colour and sound are additive.
17. Use `HapticFeedbackConstants` through the overlay view; provide fallbacks below API 34; honour the system touch-feedback setting.
18. Treat cue sounds as optional and test them on Android 17 under background audio hardening.
19. Drive the meter from real audio and surface a dead mic within 3 seconds.

**Accessibility**

20. 48 dp minimum target at every visual size; 3:1 edge contrast at every opacity.
21. A tap and a TalkBack action for every drag; no shake or motion-only gestures.
22. A reduced-motion path keyed to animator scale 0.

**Customisation**

23. Three layers: Pick, Tune, Lab (E.2), with live preview at each.
24. Direct manipulation first: pinch to resize, drag to place, long-press for the shelf.
25. Export and import with a selective checklist; share as link, QR or text; gate community content behind a restricted mode.
26. Guard rails: search, "changed from default", per-section reset, accessibility floors, safe mode.

**Tone**

27. Wispr's voice is short and benefit-led ("Don't type, just speak."). Just Talk can be plainer and more literal: say what the mic is doing, what was sent where, and what went wrong, in the same short sentences.

---

## 10. Open questions / could not verify

1. **No screenshots were viewed.** Every visual description of Wispr Flow, including the bubble's colours, icon and waveform style, is from text. Someone should capture the current Play listing images and the app on a device before the visual spec is finalised.
2. **Wispr's official palette and serif.** Hex values come from third-party extractors that disagree; the serif's name (EB Garamond) is third-party. The media kit was not readable.
3. **Flow Bar colour behaviour.** White waveform that turns blue when voice is detected (doc, via the desktop track) versus "monochrome" (third-party study).
4. **Rebrand date.** Narrowed in the second pass to early June 2025 from the search index's page age; the page itself was still not read. The post's author is unconfirmed.
5. **`wisprflow.ai`, `docs.wisprflow.ai`, `m3.material.io` and all press sites could not be opened directly.** They need a direct check. Material guideline wording (floating toolbar placement, loading-indicator timing) is therefore unverified.
6. **Haptic constant API levels.** Resolved in the second pass from AOSP release tags (see B.6).
7. **Android 17 audio hardening and overlays.** Whether a cue sound from an accessibility service or a microphone foreground service started from an overlay tap is allowed when no activity is visible. The platform track should confirm; design assumes sound may be muted.
8. **TalkBack focus on `TYPE_ACCESSIBILITY_OVERLAY` windows.** One AOSP commit note describes a focus trap; current behaviour unknown.
9. **Competitor Android bubbles.** I found no text describing the look of the Superwhisper or Typeless bubbles, and no numeric ranges for Granola's size and opacity.
10. **Apple dictation's current indicator** and Samsung's unreleased "Refine Voice Input" UI are not described in anything I could read.
11. **Unpinned quotes.** The Superwhisper "intrusive" quote, Willow's "about 100 pixels taller", Gboard Rambler's "stays clear of real-time typing", Nothing's glyph-pattern quote, the WhatsApp tap-to-start remark and the App Store icon colour came from search summaries that did not name a single URL.
12. **Collision checks not done.** Orange-on-navy and the names Beacon, Tally Light and Chameleon have not been checked against trademarks or against other voice apps' branding. Orange is common in consumer apps generally.
13. **Font rendering.** Licences are verified; on-device rendering of the variable axes in Compose at overlay sizes is not.
14. **Thumb-reach data is from 2013–2014.** Reach defaults should be validated on current large phones and foldables.
15. **FAB menu stability.** Resolved in the second pass: `FloatingActionButtonMenu` and `ToggleFloatingActionButton` carry no experimental annotation in the `1.5.0-beta01` API signature file.
16. **Nova Launcher's status** rests on secondary reports.
17. **Still unverified after the second pass.** Whether Granola's "Live typing" is off by default, and its size, opacity and theme settings (not re-found by this pass); whether Typeless really has no cancel (one user's comment); the two App Store reviews and the G2 set-up remark; the two quoted sentences from Wispr's voice-interface post; Brandfetch's hex values; the `resizeableActivity` requirement for app bubbles; how Raycast handles conflicts on `.rayconfig` import; the Superwhisper Android launch month.
18. **Light-theme Beacon fill.** Beacon on Porcelain is 2.91:1, under the report's own 3:1 floor (see 7.1). The light-theme bead needs an outline or a darker container before the palette is final.
19. **Gesture thresholds have no solid reference.** The only numbers found are one small library's defaults (80 dp, 500 ms) and one project's design spec (150 ms, 44 px). WhatsApp's real thresholds are not published.

---

## Sources

**Wispr Flow (first-party; read as search excerpts only)**

[W-Rebrand]: https://wisprflow.ai/rebrand
[W-Media]: https://www.wisprflow.ai/media-kit
[W-Home]: https://wisprflow.ai/
[W-About]: https://wisprflow.ai/about
[W-VoiceUI]: https://wisprflow.ai/post/designing-a-natural-and-useful-voice-interface
[W-WhatsNew]: https://wisprflow.ai/whats-new
[W-X]: https://x.com/WisprFlow/status/2076772023309869289
[D-Bar]: https://docs.wisprflow.ai/articles/1790396454-move-and-dock-the-flow-bar-on-desktop
[D-Bubble]: https://docs.wisprflow.ai/articles/2807859589-customize-flow-bubble-size-and-shrink-behavior-on-android
[D-Snooze]: https://docs.wisprflow.ai/articles/3400534884-snooze-the-dictation-bubble
[D-First]: https://docs.wisprflow.ai/articles/5906198129-starting-your-first-dictation-on-android
[D-Trouble]: https://docs.wisprflow.ai/articles/5002934560-why-is-the-wispr-bar-is-not-appearing-or-disappearing
[D-Limits]: https://docs.wisprflow.ai/articles/4048537120-what-to-expect-from-flow-accuracy-and-known-limitations
[D-Session]: https://docs.wisprflow.ai/articles/2312866822-dictation-session-time-limits-on-android
[D-SetupGuide]: https://docs.wisprflow.ai/articles/3152211871-setup-guide
[D-Nav]: https://docs.wisprflow.ai/articles/5096240724-navigating-the-wispr-flow-app-desktop-ios-and-android
[D-A11y]: https://docs.wisprflow.ai/articles/3941699399-keyboard-and-screen-reader-accessibility-in-wispr-flow
[D-Mic]: https://docs.wisprflow.ai/articles/9192039587-using-wispr-flow-discreetly-microphone-guide
[D-HandsFree]: https://docs.wisprflow.ai/articles/6391241694-use-flow-hands-free

- [W-Rebrand] · [W-Media] · [W-Home] · [W-About] · [W-VoiceUI] · [W-WhatsNew] · [W-X] (July 2026)
- [D-Bar] · [D-Bubble] · [D-Snooze] · [D-First] · [D-Trouble] · [D-Limits] · [D-Session] · [D-SetupGuide] · [D-Nav] · [D-A11y] · [D-Mic] · [D-HandsFree]

**Wispr Flow (third-party)**

[Brandfetch]: https://brandfetch.com/wispr.ai
[WDH]: https://www.webdesignhot.com/design.md/wispr-flow/
[Refero]: https://styles.refero.design/style/ac53825c-1e06-4ae0-8489-cace5c5e0339
[AdManage]: https://admanage.ai/brand/wispr_flow
[Iconly]: https://iconly.design/icons/wispr-flow-6497229487
[Eliza]: https://github.com/elizaOS/eliza/issues/20483
[Podfeet]: https://www.podfeet.com/blog/2026/03/wispr-flow-scott-willsey/
[Freestyle]: https://freestylevoice.com/blog/floating-pill
[Medium-Taste]: https://medium.com/design-bootcamp/products-with-good-taste-2-wispr-flow-d40cfb6de16a
[DT-Haters]: https://www.digitaltrends.com/computing/wispr-flow-asked-its-haters-what-was-wrong-and-more-than-700-people-answered/
[Intel]: https://theintelligence.com/42374/android-voice-typing/
[FC]: https://www.fastcompany.com/91499738/wispr-flow-dictation-android-gboard-alternatives
[G2]: https://www.g2.com/products/wispr-flow/reviews
[AppStore-Rev]: https://apps.apple.com/ua/app/6497229487?see-all=reviews&platform=iphone
[Attio]: https://atlas.attio.com/replace-the-workflow
[BfM]: https://builtformars.com/design-examples/onboarding-examples
[FG5]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/05-iphone.md
[FG6]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/06-android.md
[FG18]: https://github.com/vkorost/wispr-flow-field-guide/blob/main/book/chapters/18-audio-and-hardware.md

- [Brandfetch] · [WDH] · [Refero] · [AdManage] · [Iconly]
- [Eliza] (GitHub issue, 16 Aug 2026, read in full) · [Podfeet] (Mar 2026) · [Freestyle] · [Medium-Taste] (about Sep 2026)
- [DT-Haters] · [Intel] · [FC] · [G2] · [AppStore-Rev] · [Attio] · [BfM]
- Community field guide, read in full: [FG5] · [FG6] · [FG18]

**Android platform (read in full unless marked)**

[M3-Compose]: https://developer.android.com/develop/ui/compose/designsystems/material3
[M3-Rel]: https://developer.android.com/jetpack/androidx/releases/compose-material3
[M3-Theme]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/MaterialTheme.kt
[M3-Motion]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/MotionScheme.kt
[M3-StdTok]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/StandardMotionTokens.kt
[M3-ExprTok]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/ExpressiveMotionTokens.kt
[M3-ShapesSrc]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/MaterialShapes.kt
[M3-ShapeTok]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/ShapeTokens.kt
[M3-TypoSrc]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/Typography.kt
[M3-LoadSrc]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/LoadingIndicator.kt
[M3-FabSrc]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/FloatingActionButtonMenu.kt
[M3-WavySrc]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/WavyProgressIndicator.kt
[M3-FTB]: https://developer.android.com/reference/kotlin/androidx/compose/material3/FloatingToolbarDefaults
[LiveUpd]: https://developer.android.com/develop/ui/views/notifications/live-update
[Bubbles]: https://developer.android.com/develop/ui/views/notifications/bubbles
[AppBubbles]: https://developer.android.com/develop/adaptive-apps/guides/support-bubbles
[Hap-Principles]: https://developer.android.com/develop/ui/views/haptics/haptics-principles
[Hap-Feedback]: https://developer.android.com/develop/ui/views/haptics/haptic-feedback
[AOSP-Haptic]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/core/java/android/view/HapticFeedbackConstants.java
[AOSP-Magnet]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/libs/WindowManager/Shell/shared/src/com/android/wm/shell/shared/magnetictarget/MagnetizedObject.kt
[A16-BC]: https://developer.android.com/about/versions/16/behavior-changes-16
[A17-Feat]: https://developer.android.com/about/versions/17/features
[A17-All]: https://developer.android.com/about/versions/17/behavior-changes-all
[A17-BC]: https://developer.android.com/about/versions/17/behavior-changes-17
[A17-Audio]: https://developer.android.com/about/versions/17/changes/bg-audio
[AOSP-Privacy]: https://source.android.com/docs/core/permissions/privacy-indicators
[AdaptiveIcon]: https://developer.android.com/develop/ui/views/launch/icon_design_adaptive
[Glance-Rel]: https://developer.android.com/jetpack/androidx/releases/glance
[IME-Autofill]: https://developer.android.com/identity/autofill/ime-autofill
[A11y-Design]: https://developer.android.com/design/ui/mobile/guides/foundations/accessibility
[A11y-Target]: https://support.google.com/accessibility/android/answer/7101858
[W3C-New22]: https://www.w3.org/WAI/standards-guidelines/wcag/new-in-22/
[W3C-Target]: https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum
[Dev-ReducedMotion]: https://dev.to/eevajonnapanula/android-animations-and-reduced-motion-2em2
[GF]: https://github.com/google/fonts/tree/main/ofl

- Compose Material 3: [M3-Compose] · [M3-Rel] (1.5.0, 18 Nov 2026) · source at `androidx-main`, fetched 23 Dec 2026: [M3-Theme] · [M3-Motion] · [M3-StdTok] · [M3-ExprTok] · [M3-ShapesSrc] · [M3-ShapeTok] · [M3-TypoSrc] · [M3-LoadSrc] · [M3-FabSrc] · [M3-WavySrc] · [M3-FTB] (excerpt)
- Notifications and windows: [LiveUpd] · [Bubbles] · [AppBubbles]
- Haptics: [Hap-Principles] · [Hap-Feedback] · [AOSP-Haptic]
- Overlay physics: [AOSP-Magnet]
- Platform versions: [A16-BC] · [A17-Feat] · [A17-All] · [A17-BC] · [A17-Audio]
- Excerpts only: [AOSP-Privacy] · [AdaptiveIcon] · [Glance-Rel] · [IME-Autofill] · [A11y-Design] · [A11y-Target] · [W3C-New22] · [W3C-Target] · [Dev-ReducedMotion]
- Fonts (METADATA.pb `license: "OFL"` checked per family, 23 Dec 2026): [GF]

**Material 3 Expressive and OEM surfaces (press, excerpts)**

[Dezeen]: https://www.dezeen.com/2025/05/28/google-ushers-in-age-of-expressive-interfaces-with-material-design-update/
[ChromeUnboxed]: https://chromeunboxed.com/google-leaks-the-reason-and-process-behind-their-new-material-3-expressive-design-language/
[SamMobile-NowBar]: https://www.sammobile.com/news/one-ui-8-now-bar-integrates-android-16-live-updates/
[AA-OneUI8]: https://www.androidauthority.com/one-ui-8-live-updates-support-3573794
[Heise-LiveAlerts]: https://heise.de/-10393189
[9to5-Themed]: https://9to5google.com/2025/09/16/android-16-auto-themed-icons-apps-cant-opt-out/

- [Dezeen] (28 May 2025) · [ChromeUnboxed] · [SamMobile-NowBar] (20 May 2025) · [AA-OneUI8] · [Heise-LiveAlerts] · [9to5-Themed] (16 Sep 2025)

**Voice UI references (excerpts unless marked)**

[SW-Rec]: https://superwhisper.com/docs/get-started/interface-rec-window
[SW-Play]: https://play.google.com/store/apps/details?id=com.superultra.superwhisper&hl=en
[Closetalk51]: https://github.com/gsajith/closetalk/issues/51
[Typeless-210]: https://creatorstoolbox.com/blog/typeless-2-10-android-bubble
[Hex2730]: https://github.com/anomalyco/hex/issues/2730
[Aqua]: https://aquavoice.com/
[Granola-Android]: https://docs.granola.ai/help-center/voice-typing/android
[MacStories]: https://www.macstories.net/notes/monologue-notes-cli/
[Cassinelli]: https://matthewcassinelli.com/recommended-apps-monologue-mac-ios/
[Willow-Rev]: https://apps.apple.com/app/id6753057525
[MTE-Willow]: https://maketecheasier.com/willow-dictation-keyboard-app/
[Rambler-Help]: https://support.google.com/pixelphone/answer/17468539?hl=en
[TC-ChatGPT]: https://techcrunch.com/2025/11/25/chatgpts-voice-mode-is-no-longer-a-separate-interface/
[9to5-GemFeb]: https://9to5google.com/2026/02/28/gemini-live-floating-redesign/
[9to5-GemApr]: https://9to5google.com/2026/04/07/gemini-live-redesign-android/
[AA-GemOct]: https://androidauthority.com/gemini-live-neural-expressive-audio-visualizer-redesign-3728666
[9to5-GemMin]: https://9to5google.com/2026/09/04/gemini-minimize-bubble/
[9to5-Recorder]: https://9to5google.com/2025/08/23/pixel-recorder-material-3-expressive/
[Nothing-Flip]: https://www.thetechoutlook.com/news/os/flip-to-record-now-available-on-essential-space-for-nothing-phone-3a-series/
[TW-Android]: https://www.typewhisper.com/en/docs/android/dictation-and-keyboard/
[TW-PR1409]: https://github.com/TypeWhisper/typewhisper-mac/pull/1409
[Earcons]: https://developers.google.com/assistant/conversation-design/earcons
[M2-Sound]: https://m2.material.io/design/sound/applying-sound-to-ui.html

- [SW-Rec] · [SW-Play] · [Closetalk51] · [Typeless-210] (28 Oct 2026) · [Hex2730] (24 Nov 2026, read in full) · [Aqua] · [Granola-Android]
- [MacStories] · [Cassinelli] · [Willow-Rev] · [MTE-Willow] · [Rambler-Help]
- [TC-ChatGPT] (25 Nov 2025) · [9to5-GemFeb] (28 Feb 2026) · [9to5-GemApr] (7 Apr 2026) · [AA-GemOct] (Oct 2026) · [9to5-GemMin] (4 Sep 2026) · [9to5-Recorder] (23 Aug 2025) · [Nothing-Flip]
- [TW-Android] · [TW-PR1409] · [Earcons] · [M2-Sound]

**Overlay UX (excerpts unless marked)**

[FB-Rebound]: https://engineering.fb.com/2013/12/10/android/under-the-hood-building-and-open-sourcing-the-rebound-animation-library-for-android/
[Samsung-Edge]: https://www.samsung.com/us/support/answer/ANS10002367
[AA-GboardFloat]: https://www.androidauthority.com/gboard-floating-keyboard-916346
[CW-Gboard]: https://www.computerworld.com/article/3622192/gboard-android-keyboard-trick.html
[9to5-GboardFloat]: https://9to5google.com/2023/11/10/gboard-floating-landscape/
[MR-WhatsApp]: https://www.macrumors.com/2017/11/28/whatsapp-locked-audio-recording-update/
[Meta-Voice]: https://about.fb.com/news/2022/03/new-voice-message-features-on-whatsapp/
[VoiceMsgLib]: https://klibs.io/project/NadeemIqbal/voice-message
[Hoober]: https://www.uxmatters.com/mt/archives/2013/02/how-do-users-really-hold-mobile-devices.php
[Smashing-Thumb]: https://smashingmagazine.com/2016/09/the-thumb-zone-designing-for-mobile-users
[VoiceBubble]: https://github.com/alonhasfri/voice-bubble

- [FB-Rebound] (10 Dec 2013) · [Samsung-Edge] · [AA-GboardFloat] · [CW-Gboard] · [9to5-GboardFloat] (10 Nov 2023)
- [MR-WhatsApp] (28 Nov 2017) · [Meta-Voice] (Mar 2022) · [VoiceMsgLib] · [Hoober] (Feb 2013) · [Smashing-Thumb] (Sep 2016) · [VoiceBubble] (README read in full)

**Customisation references (excerpts)**

[AC-Tasker]: https://www.androidcentral.com/tasker-review-thing-you-need-do-all-things
[AA-TaskerNet]: https://androidauthority.com/tasker-taskernet-platform-910754
[AA-Niagara]: https://www.androidauthority.com/niagara-launcher-vs-nova-launcher-3546669
[AA-Nova10]: https://www.androidauthority.com/used-nova-launcher-10-years-done-with-it-why-3659417/
[Kustom]: https://docs.kustom.rocks/
[TA-GoodLock]: https://www.techadvisor.com/article/3182041/free-good-lock-app-makes-your-samsung-galaxy-much-more-fun-and-useful.html
[AA-GoodLock]: https://www.androidauthority.com/best-samsung-good-lock-modules-2026-3712342/
[Raycast-IE]: https://manual.raycast.com/import-export
[TC-Dia]: https://techcrunch.com/2025/07/21/dia-launches-a-skill-gallery-perplexity-to-add-tasks-to-comet/
[DL-Nothing]: https://www.droid-life.com/2025/09/30/nothing-os-4-0-hits-open-beta-with-essential-apps-you-make-with-ai/
[NNg]: https://www.nngroup.com/articles/progressive-disclosure/

- [AC-Tasker] · [AA-TaskerNet] · [AA-Niagara] · [AA-Nova10] · [Kustom] · [TA-GoodLock] · [AA-GoodLock] · [Raycast-IE] · [TC-Dia] (21 Jul 2025) · [DL-Nothing] (30 Sep 2025) · [NNg]

**Sibling research files**

- [01-wispr-flow-android.md](01-wispr-flow-android.md) · [02-wispr-flow-desktop-ios.md](02-wispr-flow-desktop-ios.md) · [03-complaints-general.md](03-complaints-general.md) · [07-commercial-competitors.md](07-commercial-competitors.md)

---

## Verification log (second pass, 2026-12-23)

A fact-check of this report, aiming to refute rather than agree. Verdicts: **Confirmed** means a primary source was read directly or independent sources agree; **Partially confirmed** means part holds and the note says which part; **Unverified** means nothing corroborated it; **Contradicted** means evidence against it, now corrected in the text above. "Excerpt" means the page was seen only through a search summary. Reference keys are the ones defined in Sources, plus the extra keys listed under the table.

| # | Claim checked | Verdict | Evidence and links |
|---|---|---|---|
| 1 | Motion springs: expressive spatial 0.8/380, 0.6/800, 0.8/200; standard 0.9/700, 0.9/1400, 0.9/300; effects 1.0 with 1600, 3800, 800 in both | Confirmed | Both token files read directly; every value matches. [M3-ExprTok], [M3-StdTok] |
| 2 | material3 1.5.0 stable on 18 Nov 2026; expressive theming, floating toolbars, button groups, split buttons, toggle buttons and wavy progress graduated; `MaterialShapes` and `LoadingIndicator` still experimental | Confirmed | Date and list: Google's announcement [M3-Blog] and the AndroidX notes digest [AX-Notes] (excerpts). API status: the `1.5.0-beta01` signature file [M3-Api150] has no experimental annotation on `MaterialExpressiveTheme`, the floating toolbars, `ButtonGroup`, `SplitButtonLayout`, `ToggleButton` or the wavy indicators, and has one on `LoadingIndicator`, `MaterialShapes`, `toShape` and `toPath`. None of these exist in the 1.4.0 file [M3-Api140]. |
| 3 | `SplitButton` replaces `SplitButtonLayout` | Contradicted | Source [M3-SplitSrc] and [M3-Api150] expose `SplitButtonLayout` plus `SplitButtonDefaults`; there is no `SplitButton` composable. Corrected in B.2. |
| 4 | `LocalMotionScheme` is deprecated in favour of `MaterialTheme.motionScheme` | Partially confirmed | Release-notes excerpt: deprecated, then the experimental API was removed in 1.5.0-alpha27. It is absent from [M3-Api150]; `MaterialTheme.motionScheme` and `MaterialTheme.LocalMaterialTheme` are public. B.2 reworded. |
| 5 | `Typography(defaultFontFamily = …)` overloads are new in 1.5.0 | Partially confirmed | New constructor confirmed (7 `Typography(` entries in [M3-Api150] against 2 in [M3-Api140]); the parameter is `fontFamily`. Corrected. [M3-TypoSrc] |
| 6 | `Text` with `ColorProducer` is new in 1.5.0 | Confirmed | Present in [M3-Api150]; no `Text(...ColorProducer)` overload in [M3-Api140]. |
| 7 | FAB menu stability unknown (open question 15) | Confirmed | Resolved: `FloatingActionButtonMenu` and `ToggleFloatingActionButton` have no experimental annotation in [M3-Api150]. |
| 8 | `MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)` defaults to `expressiveLightColorScheme()` and `MotionScheme.expressive()`; typography TODO | Confirmed | Read in source. [M3-Theme] |
| 9 | 35 named `MaterialShapes` | Confirmed | Counted 35 `RoundedPolygon` properties in source; names match the list in B.4. [M3-ShapesSrc] |
| 10 | Corner scale 4, 8, 12, 16, 20, 28, 32, 48 dp and full | Confirmed | [M3-ShapeTok] |
| 11 | 15 baseline and 15 emphasized text styles | Confirmed | 30 `TextStyle` properties, 15 of them `…Emphasized`. [M3-TypoSrc] |
| 12 | material3 1.6.0-alpha03 released 16 Dec 2026 | Partially confirmed | `androidx-main` is at `COMPOSE_MATERIAL3 = "1.6.0-alpha03"` [AX-Versions]; the release date was not re-found (search index showed alpha02 on 2 Dec 2026). Softened. |
| 13 | `HapticFeedbackConstants` list; which constants need API 34 (open question 6) | Confirmed | All listed constants are public in `main`. Compared release tags: Android 10 has none of the new ones; [Android 11](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-11.0.0_r1/core/java/android/view/HapticFeedbackConstants.java) adds `GESTURE_START/END`, `CONFIRM`, `REJECT`; [Android 13](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/java/android/view/HapticFeedbackConstants.java) is unchanged; [Android 14](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-14.0.0_r1/core/java/android/view/HapticFeedbackConstants.java) adds the toggle, threshold, drag and segment constants. B.6 updated. |
| 14 | `MagnetizedObject`: 4000 px/s fling, 4000 unstuck, 2000 max X velocity, width percent 3, medium non-bouncy spring, heavy-click and tick haptics | Confirmed | All in source [AOSP-Magnet]. Added: it is internal WM Shell code; bubbles use it and override values (stack 4000 px/s [AOSP-BubbleStack], dragged-out bubble 6000 px/s [AOSP-BubbleExpanded]); its haptics need `VIBRATE`. |
| 15 | Live Updates: `POST_PROMOTED_NOTIFICATIONS`, ongoing / user-initiated / time-sensitive, chip max 96 dp, text under 7 characters shown whole | Confirmed | Official page excerpts; the 7-character rule is on the [Compose version](https://developer.android.com/develop/ui/compose/notifications/live-update) of the page. [LiveUpd] |
| 16 | `MetricStyle`; Android 17 semantic colours `INFO`, `SAFE`, `CAUTION`, `DANGER` | Partially confirmed | `MetricStyle` and the semantic colour API are Android 17 features [A17-Feat] (excerpt); `SEMANTIC_STYLE_INFO` and `SEMANTIC_STYLE_CAUTION` seen, `SAFE` and `DANGER` names not seen. |
| 17 | Android 17 background audio: visible activity or non-short foreground service; while-in-use for API 37; violations "fail silently" | Partially confirmed | Rule confirmed from page excerpts [A17-Audio] and [Android Authority](https://www.androidauthority.com/android-17-background-audio-hardening-3669109/). The exact quote was not re-found: the page says "silent failures"; focus requests return `AUDIOFOCUS_REQUEST_FAILED`. Reworded. |
| 18 | Android 17 app bubbles: windowing mode, created by long-pressing a launcher icon, bubble bar on large screens, need `resizeableActivity` | Partially confirmed | First three confirmed from the official guide excerpt [AppBubbles]; the `resizeableActivity` requirement was not re-found. Marked. |
| 19 | Targeting API 37: widget bitmaps over `6 × width × height` bytes throw `IllegalArgumentException` | Partially confirmed | Corroborated by developer reports with a quoted crash message ([HabitStreaks #21](https://github.com/Meko123456/HabitStreaks/issues/21), [Catima #3432](https://github.com/CatimaLoyalty/Android/issues/3432), search excerpts); the dimensions are the screen's. Official page not re-read. Clarified. |
| 20 | Android 17 does not restore keyboard visibility after an unhandled configuration change | Confirmed | Official page excerpt. [A17-All] |
| 21 | API 36: edge-to-edge opt-out disabled, predictive back on, large-screen restrictions ignored at sw600dp; API 37 removes the opt-out | Confirmed | Official page excerpts [A16-BC]; the API 37 removal was confirmed by the second pass of 08. |
| 22 | Android 16 QPR2 auto-themes icons and apps cannot opt out | Partially confirmed | Auto-theming confirmed (Google's QPR2 notes, excerpt). "Cannot opt out" is 9to5Google's headline [9to5-Themed]; [Android Authority](https://www.androidauthority.com/google-play-icon-theming-agreement-3597899) notes Google did not say. Attributed. |
| 23 | Glance 1.2.0 stable on 26 Aug 2026 with `providePreview` and `setWidgetPreview` | Partially confirmed | Date re-found on the release page (excerpt). Method is `setWidgetPreviews`, API 35+, per [Glance-Api]. Corrected. |
| 24 | AOSP requires the mic indicator to be "green or a shade of green" | Partially confirmed | Requirement confirmed; the page's wording is green "(or a variation of green)". Quote corrected. [AOSP-Privacy] |
| 25 | WCAG 2.2 AA: 2.5.7 dragging alternative, 2.5.8 24×24 CSS px; Android 48 dp (about 9 mm) | Partially confirmed | Both WCAG criteria confirmed from W3C excerpts [W3C-New22], [W3C-Target]. The 48 dp / 9 mm wording was not re-found in this pass; it is long-standing Google guidance. |
| 26 | Rebrand: Figtree plus "an editorial serif"; six weeks; "in-house team of 2.5ish"; author; date June or September 2025 | Partially confirmed | Typeface pairing and the six-weeks sentence re-found in excerpts of [W-Rebrand]. Authorship not found. Page age in the search index points to early June 2025. Edited. |
| 27 | Palette `#FFFFEB`, `#034F46`, `#8D7CE4` / `#F0D7FF`; serif is EB Garamond | Partially confirmed | [WDH] (third-party style extraction) and [AdManage] values re-found; the Brandfetch page was not. Nothing official. |
| 28 | Flow Bar frame study: 50×8 pt handle, about 11 white bars, "growth, not recoloring", collapses immediately | Confirmed | All phrases are in [Eliza] (read directly; opened 16 Aug 2026, closed 5 Sep 2026). It remains one contributor's study for another project. |
| 29 | Another desktop project uses 150 ms click/hold, 500 ms ghost-hold guard, 44 px slide-off cancel | Partially confirmed | Present in [Eliza] as that project's proposed design values, not observed Wispr behaviour. Reworded. |
| 30 | Podfeet: "little tiny lozenge" that grows on hover; dotted waveform | Confirmed | NosillaCast #1089, 22 Mar 2026; substance re-found in excerpts of [Podfeet]. |
| 31 | Wispr made the Flow Bar draggable in July 2026; "sat right on top of a button you needed" | Confirmed | Post re-found verbatim [W-X]; its ID decodes to 13 Jul 2026; changelog and Digital Trends put the release on 29 Jul 2026 [W-WhatsNew], [DT-Haters]. |
| 32 | Flow Bubble: floating circle, sound and waveform, checkmark and X, sizes 0.7×–1.15×, opacity 20–100 % (default 80 %), snooze strings | Partially confirmed | All in [FG6] (read directly) except the X, which the chapter does not mention (it comes from Wispr's docs via 01). The opacity range has a second source, Wispr's "What's new"; the five steps and the 80 % default do not *(corrected 2026-12-24, addendum 13)*. The guide is unofficial and AI-assembled from the help centre as of Q2 2026 ([README](https://github.com/vkorost/wispr-flow-field-guide/blob/main/README.md)). |
| 33 | Silence handling: flat waveform and "No audio received" at 5 s, "Microphone is not working" at 15 s | Confirmed | As stated in [FG18] (read directly); single unofficial source. |
| 34 | Android start sound cannot be turned off | Confirmed (extract) *(corrected 2026-12-24, addendum 13)* | Two current help-centre extracts say Android start and stop sounds always play, with no toggle (addendum 13 §3.4). Not tested on a device. |
| 35 | "Reviewers" say the bubble covers content and lingers | Partially confirmed | "appearing over text or other elements" and "sticks around a little longer than it should" re-found in [Intel] and [FC]; the "doesn't take the hint" sentence was not specifically re-found. Both outlets carry one author: the Fast Company text refers to the writer's "Android Intelligence" newsletter. Headline 4 and A.5 reworded. |
| 36 | App Store reviews: iOS keyboard looks dated and does not match iOS 26 | Unverified | Not re-found. Two user reviews at most. Paraphrased and marked unverified. |
| 37 | G2: Android set-up reported as hard | Unverified | Wording not re-found by the second pass of 01. Paraphrased and marked. |
| 38 | Wispr post: "signals availability without noise"; "disappear into your muscle memory" | Unverified | The post exists [W-VoiceUI]; neither sentence was re-found. Marked. |
| 39 | Typeless shipped a bubble in 2.10.0 on 28 Oct 2026 | Confirmed | Typeless's own X post (excerpt) and [Hex2730]; also confirmed by the second pass of 07. |
| 40 | Typeless's bubble has no cancel | Unverified | Only source is one commenter in [Hex2730] (read directly). No Typeless documentation found either way. Attributed everywhere it appears. |
| 41 | Typeless has "three show modes via accessibility button" | Contradicted | [Hex2730] describes three show modes as the proposal for Hex. For Typeless it says the bubble appears on focus, can be summoned from the accessibility button, and is tap to start, tap to stop. Corrected. |
| 42 | Wispr, Superwhisper, Typeless and Granola all ship a tap-or-hold bubble | Partially confirmed | Bubble: yes for all four. Tap-or-hold: Wispr (01) and Superwhisper (Play listing excerpt); Typeless is tap/tap per [Hex2730]; Granola not found. Reworded. |
| 43 | Granola: size, opacity, theme; "Live typing" off by default; "Keep screen on while dictating" | Partially confirmed | "Live typing ... shows words as you speak" re-found on [Granola-Android]. Default state, size, opacity, theme and keep-screen-on were not re-found in two searches (the second pass of 07 reports the appearance settings as confirmed). Softened. |
| 44 | Aqua Voice Realtime Mode shows words live in the toolbar; renamed July 2026 | Confirmed | Aqua's own pages (excerpts): [realtime page](https://aquavoice.com/realtime). It is a Mac/PC feature on the Max plan; noted. |
| 45 | TypeWhisper Android shows "Undo, Original and Correct" after a dictation | Confirmed | Official docs excerpt. [TW-Android] |
| 46 | TypeWhisper Mac "proposal" makes undo a safe no-op | Confirmed | [TW-PR1409] read directly: merged 1 Oct 2026, not just proposed. Reworded. |
| 47 | Superwhisper: Classic / Mini / None window styles; Android bubble since about Sep 2026, phones only | Partially confirmed | Window styles as described by a commenter in [Closetalk51] and Superwhisper's docs excerpt; "intrusive" is not in that issue. Launch month comes only from third-party reviews. |
| 48 | Gemini Live: pill (Feb 2026), overlay (Apr 2026), circular test (Oct 2026), minimise bubble (Sep 2026) with a position-reset bug "after complaints" | Partially confirmed | Dates and the bug re-found ([9to5-GemFeb], [9to5-GemApr], [AA-GemOct], [9to5-GemMin]). The September change is to the Gemini overlay; the "large portion of the display" quote is Android Headlines'; no source ties it to complaints; the October design is an unreleased test. Reworded. |
| 49 | ChatGPT voice moved inline on 25 Nov 2025; orb kept as "Separate mode" | Confirmed | [TC-ChatGPT] and several other outlets. |
| 50 | WhatsApp: lock after about half a second (2017), draft preview (2022) | Confirmed | [MR-WhatsApp] (28 Nov 2017), TNW for the half second, MacRumors (31 Mar 2022) for previews. |
| 51 | Compose reimplementation "uses" `lockThresholdDp = 100.dp`, `cancelThresholdDp = 60.dp` | Contradicted | Those are a README tuning example. Defaults in source are 80 dp, 80 dp and 500 ms [VoiceMsgSrc] (source read). D.3 and implication 12 corrected. |
| 52 | voice-bubble: only-while-typing, size, vibration, position, theme, pinch to resize, skins and sounds | Confirmed | README read directly [VoiceBubble]; the repository has no licence file. |
| 53 | Gboard Rambler: glowing animation, no live text, floating rectangle, Pixel 10/11 | Confirmed | Google help page and Android Authority excerpts [Rambler-Help]. |
| 54 | Monologue: "skeuomorphic design that reminds me of iOS 6"; window "mostly hiding off-screen" | Partially confirmed | MacStories does describe it as skeuomorphic and iOS 6-like; neither exact phrase was re-found. Paraphrased. |
| 55 | M3 Expressive research: 46 studies, 18,000+ participants, "up to four times faster", the "preferred screens" quote | Confirmed | [Dezeen] re-found with all four. Added Google's caveat that a strong minority preferred calmer designs. |
| 56 | Hoober: 1,333 people; 49 % one-handed, 36 % cradled, 10 % two thumbs | Contradicted | 49 % and 36 % are right; two-handed is 15 % ([Hoober]; [Roselli](https://adrianroselli.com/2013/03/observing-users-with-mobile-devices.html)). Corrected. |
| 57 | Facebook Rebound post, 10 Dec 2013 | Confirmed | [FB-Rebound] excerpt. |
| 58 | Samsung Edge handle settings: position, lock, style, transparency, size, width, vibration | Confirmed | Samsung support pages [Samsung-Edge]; width appears on some regional pages only. |
| 59 | Raycast: eleven categories, passphrase-protected `.rayconfig`, import checklist, "nothing is overwritten" | Partially confirmed | First three confirmed from [Raycast-IE] excerpts. The quoted phrase is from the V1-migration section, not `.rayconfig` import. Corrected. |
| 60 | Kustom: `##KUSTOMCLIP##` text sharing; globals | Confirmed | Kustom docs excerpt [Kustom]. Added its stated limit: globals, bitmaps and fonts are not copied. |
| 61 | Tasker "Tasky" appeared in the 6.0 beta | Confirmed | March 2022 ([9to5Google](https://9to5google.com/2022/03/23/tasker-6-0-beta-adds-simple-tasky-ui-for-automation-novices/)). |
| 62 | Nova's decline after a team downsizing "shows depth is a maintenance burden" | Partially confirmed | Layoffs (2024) and sale to Instabridge (Jan 2026) confirmed ([9to5Google](https://9to5google.com/2026/01/20/nova-launcher-new-owners-ads/), [AA-Nova10]). The causal lesson is the report's own inference; reworded. |
| 63 | Good Lock: opt-in modules ("nothing installs automatically"), "Make up" / "Life up" | Partially confirmed | Opt-in confirmed [TA-GoodLock]; the quote is a paraphrase and was unquoted; the two group names were not re-found in this pass. |
| 64 | Dia skills made "simply by asking" (21 Jul 2025); Nothing Playground "re-mixing" (30 Sep 2025) | Partially confirmed | Articles, dates and substance confirmed [TC-Dia], [DL-Nothing]; neither quoted phrase was re-found. Unquoted. |
| 65 | Earcons: "just a few sounds"; Material: "building silence into a UI design is just as important" | Confirmed | [Earcons] in substance; [M2-Sound] verbatim. |
| 66 | NN/g definition of progressive disclosure | Confirmed | Wording re-found via IxDF, attributed to Nielsen 2006. [NNg] |
| 67 | All proposed fonts are OFL in Google Fonts | Confirmed | `METADATA.pb` read for all eleven families plus Figtree and EB Garamond: `license: "OFL"`; variable axes as stated. [GF] |
| 68 | WCAG contrast ratios in sections 7.1 to 7.3 | Confirmed | All 33 recomputed with the WCAG formula; all match to two decimals. New finding: Beacon on Porcelain is 2.91:1 (under the report's 3:1 floor); note added to 7.1. |
| 69 | "Undo is under-built everywhere"; "none uses shape as the meter" | Partially confirmed | Universal negatives. 02 records a Wispr desktop "Undo AI edit"; an undo-dictation pull request for an open-source Android keyboard turned up in search ([dictus-android #281](https://github.com/getdictus/dictus-android/pull/281), not read). Both statements are now scoped to the products reviewed. |

Totals: 69 claims checked; 35 confirmed, 26 partially confirmed, 4 unverified, 4 contradicted.

### What changed in the text

- **Corrected:** the `SplitButtonLayout` name; the `Typography(fontFamily = …)` parameter; `setWidgetPreviews`; the privacy-indicator wording; Hoober's two-handed share (15 %, not 10 %); the slide-to-lock and slide-to-cancel reference values (80 dp defaults, not 100 and 60); the Typeless "three show modes" (they were Hex's proposal); the Raycast "nothing is overwritten" quote; the Gemini "covers a large portion" attribution.
- **Attributed or softened:** the Typeless no-cancel report (one user); the two App Store quotes and the G2 quote (not re-found); the Wispr voice-interface quotes; Granola's default for Live typing; the authorship and date of the rebrand post; Brandfetch's values; the "reviewers" who are one author; the Superwhisper launch month; the Nova lesson; the Dia and Nothing quotes; the "fail silently" quote; themed-icon opt-out.
- **Resolved open questions:** haptic constant API levels (30 and 34); FAB menu stability (stable); rebrand date (early June 2025).
- **Added:** Beacon on Porcelain is 2.91:1; `MagnetizedObject` is internal and bubbles override its defaults; Kustom text clips drop globals; a strong minority in Google's research preferred calmer designs; `graphics-shapes` is separate from the experimental M3 shape wrappers.

### Corrections applied from the addenda (2026-12-24)

These lines supersede the first- and second-pass log rows and body text they name. Standing of the evidence: the review dataset and other GitHub pages were read directly; everything about Wispr, Google and banks on other sites was seen as search-engine extracts; nothing was tested on a device.

| # | Where | What changed | Addendum |
|---|---|---|---|
| C1 | §A.3 Sound row; log row 34 | "Partially confirmed" → confirmed by two help-centre extracts: no sound toggle on Android | 13 |
| C2 | §A.3 Opacity row; log row 32; Source credibility (field guide) | Opacity range "single source" → also in Wispr's "What's new"; only the five steps and the 80 % default rest on the field guide. Not on addendum 13's list for this report; follows from its §3.7 | 13 |
| C3 | §D.5 first bullet on Wispr | "Hides with the keyboard" → default only. Not on addendum 13's list for this report; follows from its §3.11 | 13 |

### Source credibility

- **androidx and AOSP source on GitHub** (token files, API signature files, `HapticFeedbackConstants` at four tags, `MagnetizedObject`, bubble controllers, Glance API file). Strongest evidence here; read directly. Limits: `androidx-main` is 1.6.0-alpha code, so 1.5.0 status was taken from the `1.5.0-beta01` API file rather than a final 1.5.0 file; AOSP `main` is not any OEM's build.
- **developer.android.com, source.android.com, m3.material.io, W3C.** Authoritative, but seen only as search excerpts in both passes. Exact quotations from them should be treated as approximate; two of the first pass's quotes turned out to be paraphrases.
- **Wispr's own pages and X posts.** Reliable for what Wispr says; seen as excerpts. Two quoted sentences and the author of the rebrand post could not be re-found.
- **Field guide (wispr-flow-field-guide).** Read directly. Its README says it is unofficial, assembled with an AI pipeline from the help centre, with sources consulted through Q2 2026 and fact-checking bounded by that corpus. No independent testing. Sole source here for the opacity steps and default (the range is also Wispr's own, *(corrected 2026-12-24, addendum 13)*) and the 5 s / 15 s silence handling.
- **elizaOS/eliza issue #20483.** One contributor's frame-by-frame study written to specify another project's pill. Careful, but a single unreplicated observation of the desktop app; its timing and pixel thresholds are that project's design values.
- **anomalyco/hex issue #2730.** A backlog design proposal with comments by one user. The only source for "Typeless has no cancel". An opinion from a competitor project's contributor, not evidence of Typeless's shipped behaviour.
- **voice-message and voice-bubble.** Small personal repositories. Fine as examples of a pattern; not authorities for thresholds.
- **The Intelligence and Fast Company.** One author's hands-on impressions published twice, from the February 2026 launch build. Counts as one reviewer.
- **App Store and G2 review quotes.** Individual users; none re-found. Not evidence of a pattern.
- **webdesignhot, Brandfetch, AdManage, Refero.** Automated third-party extractions of Wispr's site. They disagree with each other and none is official; good enough for a do-not-copy list, not for stating Wispr's palette as fact.
- **Trade press (9to5Google, Android Authority, TechCrunch, MacRumors, Dezeen, MacStories, Droid Life).** Reliable for dates and attributed statements; seen as excerpts. Android Authority's Gemini item and several 9to5Google items describe unreleased or beta builds.
- **Vendor pages (Aqua, Granola, Superwhisper, TypeWhisper, Raycast, Kustom, Samsung).** Reliable for their own features; seen as excerpts. Third-party review sites supplied the Superwhisper launch month.
- **Hoober (2013).** Original observational study; the numbers are solid for 2013 phones and were misquoted in one place. Old data, as the report already says.

### Not checked in the second pass

The onboarding history ([Attio], [BfM]); the "a set of refusals" essay; the Freestyle "14 buckets" post; Samsung, Xiaomi and OnePlus Live Update integrations; the Pixel Recorder and Gboard floating-keyboard items; the haptics-principles quotations; the Wispr help-centre facts reused from 01 and 02 (those files have their own verification logs); the unpinned quotes listed in open question 11.

[M3-Api150]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/api/1.5.0-beta01.txt
[M3-Api140]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/api/1.4.0-beta03.txt
[M3-SplitSrc]: https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/SplitButton.kt
[M3-Blog]: https://m3.material.io/blog/compose-material-3-is-stable
[AX-Notes]: https://simonmarquis.github.io/androidx-release-notes/dates/2026-11-18.html
[AX-Versions]: https://github.com/androidx/androidx/blob/androidx-main/libraryversions.toml
[Glance-Api]: https://github.com/androidx/androidx/blob/androidx-main/glance/glance-appwidget/api/current.txt
[AOSP-BubbleStack]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/libs/WindowManager/Shell/src/com/android/wm/shell/bubbles/animation/StackAnimationController.java
[AOSP-BubbleExpanded]: https://github.com/aosp-mirror/platform_frameworks_base/blob/main/libs/WindowManager/Shell/src/com/android/wm/shell/bubbles/animation/ExpandedAnimationController.java
[VoiceMsgSrc]: https://github.com/NadeemIqbal/voice-message/blob/main/voice-message/src/commonMain/kotlin/io/github/nadeemiqbal/voicemessage/VoiceMessageDefaults.kt
