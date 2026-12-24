# Just Talk — screen kit (Beacon skin)

How the screens in `docs/design/canvas/` are drawn. The look itself is defined in the [design language](../../docs/design/design-language.md); if the two differ, the design language wins. For anything not covered here, follow `Main.dc.html` (the Bead over another app) and `Home.dc.html` (a screen of the app).

## 0. What Just Talk is (so the screens make sense)

Just Talk is an Android voice-dictation product. A small floating control, the **Bead**, appears beside the user's own keyboard whenever a text box is focused, in any app. Tap it (hands-free) or hold it (hold to talk) and speak; clean text is typed into the text box. It works fully on the phone with no account. Its promises: it hears you right; it lands and you can see that it did; it only changes what you allow; it is yours and you can check; it is there or it tells you why; it bends. The canonical product brief is `docs/00-design-brief.md`.

Vocabulary (use these words exactly, capitalised as shown). Coined: **Bead**, **Mode**, **App Rule**, **Receipt**, **Health**. Plain: **History** (every dictation), **Live text** (words shown while you speak), **Words** (dictionary and snippets), **Notes**, **Just Talk keyboard**, **Stats**, **Settings**. Clean-up levels: **Exact · Tidy · Rewrite · Custom**. Built-in Modes: **Everyday** (default), **Word for word**, **Clear**, **Message**, **Email**, **Note**, **Translate**, **Technical**, **Brief an AI**. Outcomes of a dictation: **Inserted** (typed in and verified), **Check it** (sent, cannot be confirmed), **Kept** (could not insert; saved for you), **Cancelled**, **Problem**. Where audio went: **On this phone** or **Sent to ‹provider›**. Skins: **Beacon** (default), **Tally Light**, **Blend**.

Default gestures on the Bead, and there are only three: **Tap** starts hands-free (tap the same spot again, where **Done** now sits, to finish). **Hold** is hold to talk (let go to finish; while holding, two labelled targets appear: **Keep listening** and **Cancel**, and a target acts only if you let go on it). **Drag** moves it (one target appears at the bottom: **Hide…**). Everything else is off until the user switches it on.

Voice of the copy: plain, short, candid. Say what the microphone is doing, where audio went, and what failed. Sentence case everywhere. No exclamation marks, no hype, no "AI-powered", no "magic", no "seamless". Never write lorem ipsum. Use realistic everyday content (messages to friends, a work email, a shopping note). Never use real brand names of other apps in host screens: say "Messages", "Mail", "Work chat", "Browser", "Notes app", "Bank". Engine names are the exception on engine screens: on-device models are "Parakeet", "Moonshine", "Whisper"; remote providers appear as "Groq", "OpenAI", "Deepgram", "Your own server". Never name any other dictation product.

## 1. Hard rules (each one is checked)

1. One file per artboard, a complete `.dc.html` using the skeleton in §2. Static markup only: **no `{{holes}}`, no `<sc-if>`, no `<sc-for>`, no `<dc-import>`**, no script-built UI. Repeat list rows by writing them out.
2. Root element is a fixed-size `<div>`: phone screens are **390 × 844**. Everything is positioned inside it; `overflow: hidden` on the root. Nothing may be clipped, overlap by accident, or run outside the root.
3. Inline `style="…"` on every element. `<helmet><style>` holds only `body{margin:0}`, link colours, and `@keyframes` (with a `prefers-reduced-motion` rule that stops them).
4. **No fake status bar** (no clock, battery, signal). **No copy of a real keyboard**: where the user's keyboard would be, draw the block of blank keys from §7. No device frame, no notch.
5. **No emoji or pictograph characters anywhere.** Icons are inline stroke SVG from `icons.json` (§5).
6. **The Beacon colour `#FF5A1F` means "the microphone is open" and nothing else.** It may appear only on the Bead (or its miniature) while listening, and the element that carries it must have the attribute `data-mic-open`. Never on buttons, links, selection, badges, illustrations or decoration. A screen where the microphone is not open has no orange at all. **The floating Bead and its panels are otherwise only Ink and Porcelain: no Mint and no Raspberry on the overlay.** Mint and Raspberry are for pass and fail inside the app, always with an icon and a word.
7. No gradients (the dashed connector made with `repeating-linear-gradient` is the only exception), no glassmorphism, no left-border accent cards, no drop shadows on in-app cards. Shadows are only for things floating over another app (Bead, Live text, panels, sheets).
8. Controls are real elements: `<button>` for actions, `<a href="Other.dc.html">` for navigation (style the `<a>` itself as the button or row; never put a `<button>` inside an `<a>`). Never `onclick` or `role="button"` on a div. Icon-only controls need `aria-label`. Decorative SVG gets `aria-hidden="true"`.
9. Every tappable thing is at least **44 px** in both directions (48 preferred). Small visual chips that are tappable get a 44 px tall hit box. Targets never overlap, and separate controls are at least 8 px apart. Parts of one component may touch: the pill, list rows, segments, tiles of one grid, the bottom bar. Inside a strip or card, an action that types, removes or sends text keeps 8 px to its neighbour.
10. Text contrast at least 4.5:1. Use only the text/background pairs in §3. Do not invent greys.
11. Do not copy any other product's look. In particular: no cream or yellow paper backgrounds, no serif type, no lilac or teal accents, no equaliser bars or waveform bars as a microphone meter (the Bead's scalloped edge is the meter), no dark pill with white bars.
12. No filler: no invented statistics for decoration, no fake testimonials, no placeholder sections. Every element must be something the product would really show.
13. Spell it "Just Talk" (two words). Colour is never the only signal: pair it with a shape, icon or word.

## 2. File skeleton (copy exactly; change the title, the root contents and the size)

```html
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>A few words naming this screen</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link href="https://fonts.googleapis.com/css2?family=Atkinson+Hyperlegible+Next:wght@400;600&family=Bricolage+Grotesque:opsz,wght@12..96,500;12..96,700&family=Geist+Mono:wght@500&family=Instrument+Sans:wght@400;500;600&display=swap" rel="stylesheet">
<style>
body{margin:0}
a{color:#101728}a:hover{color:#1B2540}
</style>
</helmet>
<div style="width: 390px; height: 844px; position: relative; overflow: hidden; background: #F7F7F5; font-family: 'Instrument Sans', system-ui, sans-serif; color: #101728">
  …
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{"$preview":{"width":390,"height":844}}'>
class Component extends DCLogic {
  renderVals() {
    return {};
  }
}
</script>
</body>
</html>
```

The `<script src="./support.js"></script>` line must be exactly that. `$preview` must equal the root size. Close every non-void element; quote every attribute. Use HTML comments sparingly to label regions.

## 3. Colour tokens

| Token | Hex | Use |
|---|---|---|
| Ink | `#101728` | Primary text on light. Primary buttons. Selected states. Overlay surfaces (Live text, pill, panels, the Bead). |
| Ink Raised | `#1B2540` | Chips and raised areas on Ink. |
| Ink Line | `#2E3A59` | Hairlines and outlines on Ink. |
| Porcelain | `#F7F7F5` | App background (light). Text on Ink. |
| Paper | `#FFFFFF` | Cards on Porcelain. |
| Mist | `#ECEEF2` | Quiet fills: tonal buttons, tags, input backgrounds, quiet cards. |
| Line | `#DDE0E6` | 1 px borders and dividers on light. |
| Slate | `#5A6275` | Secondary text on Porcelain, Paper, Mist. |
| Slate Light | `#9AA3B8` | Secondary text on Ink and Ink Raised. Never on light. |
| Beacon | `#FF5A1F` | Microphone open. Only with `data-mic-open`. Always drawn with a 3-unit Ink outline when it sits over a light surface. |
| Beacon Deep | `#B93A0A` | The word "Listening" as text on light, only next to a listening Bead. |
| Mint | `#3DDC97` | Passing, on Ink, inside the app only. |
| Mint Deep | `#0B7A4B` | Inserted / passing text on light; on Mint Tint `#E3F6EC`. Inside the app only. |
| Raspberry | `#FF4F8B` | Failing, on Ink, inside the app only. |
| Raspberry Deep | `#C2185B` | Problem text and destructive actions on light; on Raspberry Tint `#FCE4EC`. Inside the app only. |

Allowed text pairs: Ink on Porcelain / Paper / Mist / Mint / Raspberry / Beacon; Porcelain on Ink / Ink Raised; Slate on Porcelain / Paper / Mist; Slate Light on Ink / Ink Raised; Mint on Ink; Raspberry on Ink; Mint Deep on Porcelain / Paper / Mint Tint; Raspberry Deep on Porcelain / Paper / Raspberry Tint; Beacon Deep on Porcelain / Paper.

Host apps (other people's apps under the overlay) are drawn **muted and anonymous** so the overlay stands out: backgrounds `#ECEEF2`, bars `#F7F7F5`, bubbles and fields `#FFFFFF`, secondary fills `#D5D9E2` and `#C9CED8`, borders `#DDE0E6`, text `#3A4254` (primary) and `#5A6275` (secondary, only on `#F7F7F5` or `#FFFFFF`). No brand colours in host apps.

## 4. Type

| Role | Family | Size / line | Weight | Notes |
|---|---|---|---|---|
| Display L | Bricolage Grotesque | 34 / 36 | 700 | letter-spacing -0.6px. First-run headlines, hero. |
| Display M | Bricolage Grotesque | 28 / 32 | 700 | letter-spacing -0.4px. Screen titles. |
| Title | Bricolage Grotesque | 22 / 28 | 700 | letter-spacing -0.3px. Sheet titles, wordmark. |
| Number | Bricolage Grotesque | 44 / 46 | 700 | Rare: one real figure per screen at most. |
| Heading | Instrument Sans | 17 / 24 | 600 | Section headings. |
| Row title | Instrument Sans | 16 / 22 | 600 | List rows, card titles. |
| Body | Instrument Sans | 15 / 22 | 400 (600 for emphasis) | Explanations. |
| Small | Instrument Sans | 13 / 18 | 400 or 600 | Secondary lines, captions, labels. |
| Tiny | Instrument Sans | 12 / 16 | 600 | Tags, nav labels. Never smaller than 12. |
| Transcript | Atkinson Hyperlegible Next | 16 / 23 | 400 (600 for added words) | **The user's own words, always and only.** Dictated text, originals, diffs, Live text, snippets, dictionary entries. |
| Readout | Geist Mono | 12 / 16 or 13 / 18 | 500 | Timers, sizes, versions, Receipt lines, technical values. |

Font stacks: `'Bricolage Grotesque', system-ui, sans-serif` · `'Instrument Sans', system-ui, sans-serif` · `'Atkinson Hyperlegible Next', system-ui, sans-serif` · `'Geist Mono', ui-monospace, monospace`.

The rule that gives the product its character: **your words are set in the Transcript face; our words are set in Instrument Sans.** A Receipt is set in Geist Mono like a printed till receipt.

## 5. Icons

Inline stroke SVG only. Take the inner markup from `tools/design/icons.json` (a map of name to inner SVG markup) and wrap it like this, closing every element explicitly (`<path …></path>`, not `<path … />`):

```html
<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">…inner markup…</svg>
```

Sizes: 24 in headers and rows, 22 in bottom nav, 20 inside 40 px tiles and buttons, 14–16 inside tags. `grip` and `more` use `stroke-width="2.6"`. If you need an icon that is not in the set, draw a simple one in the same style (24 grid, 2 px stroke, round caps, no fill); do not use text glyphs as icons.

Names available: home, history, modes, words, bead-tab, gear, search, plus, minus, chevron-right, chevron-down, back, close, check, undo, redo, copy, share, trash, play, pause, stop, mic, keep-listening, snooze, clock, pin, eye-off, keyboard, phone, leaves-phone, key, shield, health, battery, bell, globe, quote, lines-ragged, lines-full, brackets, pencil, diff, download, upload, qr, grip, info, alert, message, mail, note, terminal, translate, bolt, tiles, headphones, sound, haptic, tap, gesture, sliders, replay, wrench, look, more, filter, offline, receipt, person, link, tray, apps, layers-off.

Fixed meanings: **history** = History; **modes** = Modes; **words** = Words; **bead-tab** = the Bead tab; **gear** = Settings; **sliders** = Behaviour; **gesture** = Gestures; **replay** = Practise again; **wrench** = Advanced; **stop** = Finish speaking; **health** = Health; **receipt** = Receipt; **tray** = Kept; **check** = Inserted; **alert** = Problem; **phone** = on this phone; **leaves-phone** = sent off the phone; **quote** = Exact; **lines-ragged** = Tidy; **lines-full** = Rewrite; **brackets** = Custom; **pencil** = Edit by voice; **eye-off** = hidden; **keep-listening** = Keep listening; **key** = your own key.

**The microphone glyph on the Bead** (viewBox 0 0 100 100; set `stroke` to Porcelain `#F7F7F5` on an Ink Bead, Ink `#101728` on a Beacon or Porcelain Bead):

```html
<g transform="translate(29 29) scale(1.75)" fill="none" stroke="#F7F7F5" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="3" width="6" height="11" rx="3"></rect><path d="M5 11a7 7 0 0 0 14 0M12 18v3"></path></g>
```

**Engine pip** (where audio goes; never colour alone): a hollow ring means on this phone, a filled dot with the `leaves-phone` arrow means sent off the phone.

```html
<!-- on this phone (on light; on Ink use #F7F7F5 or #9AA3B8) -->
<div style="width: 8px; height: 8px; box-sizing: border-box; border-radius: 4px; border: 2px solid #101728"></div>
<!-- sent off the phone -->
<div style="width: 8px; height: 8px; border-radius: 4px; background: #101728"></div>
```

## 6. The Bead

The Bead is drawn as SVG with `viewBox="0 0 100 100"`. Paths are in `tools/design/shapes.json`. Paste the path `d` value in full; never abbreviate it and never invent a path. **Five looks, each with its own outline and glyph**, so each reads with colour removed. The Bead has exactly one hue (Beacon) and it means the microphone is open.

| Look | Silhouette (key in shapes.json) | Fill and glyph | Size on a phone |
|---|---|---|---|
| **Ready** | `soft_square` | Ink fill, Porcelain microphone glyph (§5), and the two-tone edge below. | 56 |
| Ready, as a **tab** | no path: a div | Ink tab 16 × 56 hugging the screen edge, `border-radius: 10px 0 0 10px`, with a 3 × 20 Porcelain bar (radius 2) centred in it. Inside a 44 × 56 `<button>`. | — |
| **Listening** | `scallop_quiet` / `scallop_mid` / `scallop_loud` (edge depth follows the voice) | Beacon fill, `stroke="#101728" stroke-width="3" stroke-linejoin="round"`, Ink microphone glyph. Wrapper has `data-mic-open`. | 76 (a clear step up) |
| Listening, hands-free | the pill, §6.2 | Ink pill with a 48 px Beacon scallop inside, carrying the microphone | 56 tall |
| **Working** | `wavy_ring` | Porcelain fill, `stroke="#101728" stroke-width="6"`, Ink centre dot `<circle cx="50" cy="50" r="8">`. **No orange: the microphone is already closed.** | 56 |
| **Done** (Inserted) | circle `<circle cx="50" cy="50" r="44">` | Ink fill, Porcelain check `<path d="M32 51l12 12 24-26" fill="none" stroke="#F7F7F5" stroke-width="8" stroke-linecap="round" stroke-linejoin="round">` | 56, then Undo (§6.3) |
| Done (Check it) | same circle | Ink fill, Porcelain question mark: `<path d="M39 40a11 11 0 1 1 17 9.2c-3.5 2.3-6 4.3-6 8.800" fill="none" stroke="#F7F7F5" stroke-width="7.5" stroke-linecap="round" stroke-linejoin="round">` + `<circle cx="50" cy="71" r="4.6" fill="#F7F7F5">` | 56, then the Check it chip (§6.3) |
| **Needs you** | `soft_diamond` | Ink fill, Porcelain exclamation: `<path d="M50 30v24" stroke="#F7F7F5" stroke-width="7" stroke-linecap="round">` + `<circle cx="50" cy="68" r="4.5" fill="#F7F7F5">` | 56, with a card (§6.4) |

**The edge** (design-language.md, section 3.3). Every floating control ends in the same two tones, from the inside out: Ink, then Porcelain. On an Ink fill the fill is the first tone, so only a Porcelain ring is added; on Listening and Working an Ink ring comes first and a Porcelain ring outside it. Copy the markup from `BeadStates.dc.html`. It is there over light and dark apps alike.

Every floating Bead gets `filter: drop-shadow(0 6px 14px rgba(16,23,40,0.30))` on its SVG and is wrapped in a `<button>` (aria-label says the state, e.g. "Just Talk, dictate. Ready.") or, where it is purely illustrative, a `<div role="img" aria-label="…">`. Default dock: right edge, `right: 8px` (the 76 px listening Bead uses `right: 6px`), vertically just above the host's input row and never over its send button, the caret line or the keyboard.

Two **modifiers** (small badges, never new looks):
- **Sending pip**, lower-left corner of the Bead, only when audio or text leaves the phone for this dictation: an 18 px Porcelain circle with a 2 px Ink border holding the `leaves-phone` icon at 10 px in Ink. On-device (the default) has no marker.
- **Will be kept** badge, upper-left corner of the Ready Bead, in an app where typing in is known not to work: an 18 px Porcelain circle with a 2 px Ink border holding the `tray` icon at 10 px in Ink.

The **Mode chip** sits above the Ready Bead, right-aligned with it, 8 px between its hit box and the Bead's, only when the user has two or more pinned Modes or languages: an Ink pill 32 high (inside a 44 px hit box; it is a `<button>`), a 14 px Mode icon and e.g. "Message · EN" in Porcelain 12/16 600.

### 6.1 While holding (hold to talk)
See Main.dc.html and copy it. The Bead grows to 76 under the finger. Beside the thumb, never under it:
- a **readout** (Ink pill, 40 high, up and toward the screen centre): a 24 px Beacon scallop with a Porcelain 5-unit outline (`data-mic-open`), the timer in Readout 13/18 Porcelain, and "Let go to insert" in Small 500 Slate Light;
- **Keep listening**, straight above the Bead: a 48 px Ink circle with the `keep-listening` icon in Porcelain, label above it in 12/14 600 Ink;
- **Cancel**, toward the screen centre: a 48 px Porcelain circle with a 2 px Ink border and the `close` icon, label beside it.
Dashed connectors: `repeating-linear-gradient(#101728 0 4px, transparent 4px 9px)` at 0.35 opacity. A target acts only if the finger is released on it.

### 6.2 The pill (hands-free, after a tap)
Ink pill, 56 high and 244 wide, radius 28, padding `0 6px`, gap 4, shadow `0 8px 24px rgba(16,23,40,0.28)`, docked at the right edge so that **Done sits exactly where the Bead was**. Left to right:
- **Cancel**: a 44 px icon button, `close` in Slate Light; furthest from Done.
- **The scallop**: 48 px, Beacon (`data-mic-open`), with an Ink microphone glyph about 20 px wide and one Porcelain ring, 1.25 px, because it sits on Ink. It is always the brightest and largest item in the pill.
- **The timer**: Readout 13/18 Porcelain, 36 px wide (e.g. `0:42`).
- **More**: a 44 px icon button, `more` in Slate Light, aria-label "More". It is always there.
- **Done**: a 44 px circle with a 2 px Porcelain outline and no fill, holding the `stop` icon in Porcelain, aria-label "Done, finish and insert". Never a check: a check means *Inserted* and nothing else.

**Pause** is optional: a 44 px icon button before More, and the pill is then 292 wide.

### 6.3 After it lands
All are Ink pills, 48 high, radius 24, shadow as the pill, sitting to the left of the Done Bead, text Instrument Sans 14/20 600 Porcelain, each button at least 44 px wide. Between Undo and its neighbour, and between Insert again and Copy, leave 8 px with the divider in the middle.
- **Undo** (after Inserted): one button "Undo" with the `undo` icon, a 1 px Ink Line divider, then a 44 px `more` icon button (aria-label "More"). More opens a small Porcelain card listing **Original**, **Try another Mode**, **Copy**.
- **Check it chip** (text was sent but cannot be confirmed): "Not there?" in Slate Light 13/18, then buttons **Insert again** · **Copy** separated by dividers.
- **Cancelled chip**: "Cancelled" in Slate Light, divider, button **Recover**.
- **Still writing the last one**: that line in Slate Light, divider, button **Cancel**. A tap on the Working Bead opens it; the tap itself cancels nothing.
- **Will be kept**: two rows, "Text will be kept here" and the button **Use the Just Talk keyboard here**.

### 6.4 Cards the Bead opens
A Porcelain card over the host: radius 20, border 1 px Line, shadow `0 8px 24px rgba(16,23,40,0.28)`, padding 16, at most the screen width minus 16. It never overlaps the caret line, and opening one never moves the Bead: a wide card has its lower edge 8 px above the Bead, or sits below it if there is no room above; a narrow card, such as More, may sit beside it.
- **Kept card**: a tag row (`tray` icon + "Kept for you" + a plain reason in Small Slate, e.g. "This page did not accept the text"), the transcript (Transcript face, up to 4 lines), then buttons **Insert here** (primary, compact 44 high) · **Copy** (tonal) · **Retry** (tonal), and one Small Slate line "Also in History."
- **Needs-you card**: a 28 px Ink `soft_diamond` with the Porcelain exclamation beside a Row title that says what is wrong in plain words, one Body sentence, one main button, and at most one text button.

### 6.5 Live text
An Ink card lying over the **top of the keyboard** (about its suggestion bar and first row; inside the block of §7: left 8, right 8, top 552, radius 18, padding `12px 14px`, shadow as above), never over the host's input row. Transcript face 16/23: settled words Porcelain, words still being heard Slate Light. Footer row: engine pip + label on the left (Small 12/16 500, Slate Light), Mode name or timer in Readout on the right. Shown only while the microphone is open, and by default only in hands-free sessions.

### 6.6 Dragging
While the Bead is dragged, one target appears at the bottom centre: **Hide…** (a 72 px circle, `eye-off` icon, label beneath). Nothing else.

## 7. Host scenes (for overlay artboards)

Use one of these, laid out like Main.dc.html. Vertical map of a 390 × 844 overlay artboard: host app bar 0–64; host content 64–488; host input row 488–544 (when the host has one); keyboard block 544–844.

**The keyboard** (exactly this, on every screen: blank keys, no letters, no icons, no brand, no caption). Over a dark host the block is `#2E3A59` and the keys `#3A4254`.
```html
<div aria-hidden="true" style="position: absolute; left: 0; right: 0; top: 544px; height: 300px; background: #D9DCE3"><svg width="390" height="300" viewBox="0 0 390 300" fill="#ECEEF2" stroke="#ECEEF2" stroke-width="12" stroke-linejoin="round"><path d="M14 54h20v32h-20zM52 54h20v32h-20zM90 54h20v32h-20zM128 54h20v32h-20zM166 54h20v32h-20zM204 54h20v32h-20zM242 54h20v32h-20zM280 54h20v32h-20zM318 54h20v32h-20zM356 54h20v32h-20zM33 110h20v32h-20zM71 110h20v32h-20zM109 110h20v32h-20zM147 110h20v32h-20zM185 110h20v32h-20zM223 110h20v32h-20zM261 110h20v32h-20zM299 110h20v32h-20zM337 110h20v32h-20zM14 166h39v32h-39zM71 166h20v32h-20zM109 166h20v32h-20zM147 166h20v32h-20zM185 166h20v32h-20zM223 166h20v32h-20zM261 166h20v32h-20zM299 166h20v32h-20zM337 166h39v32h-39zM14 222h39v32h-39zM71 222h20v32h-20zM109 222h172v32h-172zM299 222h20v32h-20zM337 222h39v32h-39z"></path></svg></div>
```

Scenes: **Messages** (as in Main.dc.html); **Mail** (app bar "New message"; rows "To  Priya Nair" and "Subject  Thursday review" with 1 px `#DDE0E6` dividers; body text area with a 2 × 20 px Ink caret); **Work chat** (channel name "# launch-plan", three short messages with 28 px grey avatars); **Notes app** (title "Weekend list", a few lines); **Browser** (a rounded address bar and a web form with one text field). Keep host type at 15/21 in `#3A4254`. Any text the user dictated that now sits in a host field is still host text: draw it in the host's style, not the Transcript face.

Sheets that Just Talk opens over a host (Mode and language, hide choices): scrim `rgba(16,23,40,0.32)` over the whole host; sheet is Porcelain, radius `28px 28px 0 0`, anchored to the bottom, padding 20, with a 36 × 4 handle in `#C9CED8` centred 8 px from its top. Sheet title uses Title.

## 8. App components (for screens of the Just Talk app)

Screen frame: Porcelain background; side padding 20; header row 64 high (see Home.dc.html). A sub-screen header has a 48 px back button (`back` icon, `<a href>` to its parent) followed by the title in Title 22/28; a top-level tab has its title in Display M 28/32 at left 20, top 20, with optional 48 px icon buttons at the right.

**Bottom navigation** — on the five top-level tabs only (Home, History, Modes, Words, Bead). Copy the block from Home.dc.html exactly and move the selected state (Ink 56 × 32 pill with Porcelain icon, label 600 Ink, `aria-current="page"`) to the current tab; the others are Slate with weight 500. Links: `Home.dc.html`, `History.dc.html`, `Modes.dc.html`, `Words.dc.html`, `Bead.dc.html`. Settings is not a tab: it opens from the gear on Home (`Settings.dc.html`). The nav is 80 px tall at the bottom; keep content above y = 756.

**Buttons** (all `font-family: inherit; cursor: pointer`):
```html
<!-- primary -->
<button style="height: 52px; padding: 0 24px; border: 0; border-radius: 26px; background: #101728; color: #F7F7F5; font-family: inherit; font-size: 16px; font-weight: 600; cursor: pointer">Label</button>
<!-- secondary (outline) -->
<button style="height: 52px; padding: 0 24px; border: 1.5px solid #101728; border-radius: 26px; background: transparent; color: #101728; font-family: inherit; font-size: 16px; font-weight: 600; cursor: pointer">Label</button>
<!-- tonal, compact -->
<button style="height: 44px; padding: 0 16px; border: 0; border-radius: 22px; background: #ECEEF2; color: #101728; font-family: inherit; font-size: 14px; font-weight: 600; cursor: pointer">Label</button>
<!-- text link button -->
<a href="X.dc.html" style="height: 44px; display: inline-flex; align-items: center; font-size: 14px; font-weight: 600; color: #101728; text-decoration: underline; text-underline-offset: 3px">Label</a>
```
A primary action that leads to another artboard is an `<a>` styled as the primary button (`display: flex; align-items: center; justify-content: center; text-decoration: none`). One primary button per screen. Destructive actions are text buttons in Raspberry Deep.

**Switch** (52 × 32):
```html
<!-- on -->
<button role="switch" aria-checked="true" aria-label="…" style="width: 52px; height: 44px; padding: 6px 0; border: 0; background: transparent; cursor: pointer"><div style="width: 52px; height: 32px; box-sizing: border-box; border-radius: 16px; background: #101728; padding: 4px; display: flex; justify-content: flex-end"><div style="width: 24px; height: 24px; border-radius: 12px; background: #F7F7F5"></div></div></button>
<!-- off -->
<button role="switch" aria-checked="false" aria-label="…" style="width: 52px; height: 44px; padding: 6px 0; border: 0; background: transparent; cursor: pointer"><div style="width: 52px; height: 32px; box-sizing: border-box; border-radius: 16px; border: 2px solid #5A6275; padding: 6px; display: flex; justify-content: flex-start"><div style="width: 16px; height: 16px; border-radius: 8px; background: #5A6275"></div></div></button>
```

**Segmented control** (e.g. clean-up level): container `height: 48px; padding: 4px; border-radius: 24px; background: #ECEEF2; display: grid; grid-template-columns: repeat(N, minmax(0, 1fr)); gap: 0`; each segment is a `<button>` 40 px tall, radius 20, 14/20 600; selected = Ink background, Porcelain text; others transparent with Ink text.

**Slider** (Material 3 Expressive style): a label row 48 px high with the name in Row title at the left and, at the right, the value in Readout between a 48 px minus and a 48 px plus button (each a 36 px Mist circle with a 20 px `minus` or `plus` icon; aria-label with the setting first, e.g. "Size, smaller"). Under it a 44 px tall row, full width: track 16 px tall, radius 8; the filled part Ink, the rest `#D5D9E2`, with a 6 px gap either side of the handle; the handle is a 4 × 36 px Ink bar, radius 2.

**List row**: min-height 64; leading 40 × 40 tile (radius 12, Mist, Ink 20 px icon); Row title; optional Small Slate second line; trailing chevron-right, value in Small Slate, or switch. Rows inside one Paper card (radius 20, border 1 px Line) are separated by 1 px Line dividers inset 68 px from the left. A whole row that navigates is one `<a>`.

**Card**: Paper, radius 20, border 1 px Line, padding 16, no shadow. Quiet card: Mist, no border. Hero card: Ink, radius 28, padding 20 (one per screen at most). In the dark theme a hero card is Ink Raised with a 1 px Ink Line border, one step lighter than the page, and only its button is Porcelain; the other dark values are in the design language, section 12.

**Tag** (not tappable): height 24–28, radius 14, padding `0 10px`, Mist with Ink Tiny text; on Ink use Ink Raised with Porcelain text. Outcome tags (inside the app): Inserted = Mint Tint + Mint Deep + `check`; Check it = Mist + Ink + `info`; Kept = Mist + Ink + `tray` ("Kept for you"); Cancelled = Mist + Slate + `close`; Problem = Raspberry Tint + Raspberry Deep + `alert`. **Pro tag**: Paper with a 1 px Ink border, Ink Tiny text "Pro" (used item by item, never on a whole section).

**Choice chip** (tappable): height 44, radius 22, padding `0 16px`, 14/20 600; selected = Ink + Porcelain; unselected = Paper with 1 px Slate border + Ink.

**Text field**: height 52, radius 14, Paper, 1 px Slate border, padding `0 16px`; label above in Small 600; use a real `<label>` + `<input>` or `<textarea>` with the value in the Transcript face when it holds the user's words.

**Section heading**: Heading 17/24 600, 24 px above, 8–10 px below. No uppercase overlines, no all-caps.

**Dictation card** (History, Home): Paper card; transcript in the Transcript face (2–3 lines); footer row: "App · time" in Small Slate at left, outcome tag at right. See Home.dc.html.

**Receipt block**: Paper card with a zig-zag-free plain top; content in Readout 13/18, one fact per line as `label ........ value` pairs laid out with flex `space-between` (label Slate, value Ink): Speech engine, Where audio went, Clean-up, Text box read, Typed in by, Audio kept until.

**Diff** (what clean-up changed): Transcript face; removed words `text-decoration: line-through; color: #5A6275`; added or changed words `font-weight: 600; color: #101728; background: #ECEEF2; border-radius: 4px; padding: 0 3px` (Mist; on the dark theme Ink Line). A diff is neither pass nor fail, so it has no Mint. In a Tidy diff a marked word is always one the user said, or one from their Words. A **doubtful word** has `text-decoration: underline dotted; text-decoration-thickness: 2px; text-underline-offset: 4px`. Always paired with the labels "You said" and "Written".

## 9. Layout and spacing

4 px grid. Screen side padding 20. Gaps: 8 between related items, 12 between cards, 24 between sections. Radii: 28 hero cards and sheets, 20 cards, 14 fields, full pills for buttons and tags. Prefer flex or grid with `gap` for sibling groups. Leave air: a screen that is 70% full reads better than one crammed to the edge. Content must end above the bottom nav (y ≤ 756) or above y = 820 on screens without nav.

## 10. Check your work (required)

Render and lint:

```
node tools/design/preview.js <your-file.dc.html> docs/design/screens/<Name>.png 2
```

It prints `LINT:` lines and writes a PNG; **open the PNG and look at it.** Fix and re-render until lint is clean and the screen passes this list:

- Nothing clipped, overlapping, or outside the frame; no text running into its neighbour; no orphaned single word on a last line of a headline if a small copy change avoids it.
- Clear hierarchy: one thing is obviously the most important.
- Spacing is even and on the grid; edges align; nothing cramped against a border.
- Every colour and type style is from this kit. No orange unless the microphone is open on this screen.
- It looks like it belongs with `Main` and `Home`.
- Copy is plain, specific and true to the product.

## 11. Details (these win over anything earlier in this file)

- **The pill** is Cancel · scallop with the microphone · timer · More · Done, always.
- **Chips, strips and cards beside the Bead:** 8 px gap between the Bead's 56 px box and whatever sits beside it. Quiet Porcelain readout pills: 28 px high, 1 px Line border, Small 13/18 Slate 400 (the "where audio went" part Ink 600), shadow `0 6px 14px rgba(16,23,40,0.12)`. First-time labels: 32 px Ink pill, 13/18 600 Porcelain, 6 px nub, shadow `0 6px 14px rgba(16,23,40,0.18)`.
- **Reduced motion:** the animation is set inline, so the rule must be `@media (prefers-reduced-motion: reduce){.jt-breathe,.jt-turn,.jt-bead{animation:none !important}}` (use the class names in the file).
- **Top-level tab header:** Title/Display at y = 22 as on Home; a segmented control under it starts at y = 76. **Sub-screen header:** padding `12px 12px 0 4px`, 48 px back link, Title 22/28.
- **List rows with a tile:** 16 + 40 + 12, divider inset 68, Slate chevron.
- **Numbered steps:** 24 px Ink circles with Porcelain 13/18 600 numerals, everywhere.
- **First run has no "1 of 5" counter.** Steps can be skipped, so the header shows the step's name only.
- **People read "text box", never "field".** "Field Rules" is an internal name: on screen it is "Kinds of text box".
- A blocked or silent microphone is **"No sound from the microphone"**.
- **Tidy** is rules, not AI: never write "AI" beside it, never say it fixes changes of mind. It removes ums, stutters and repeats, resolves "no, actually three", punctuates and formats numbers.
- **Outcome wording:** *Inserted* means the app itself showed the change. *Check it* means "Sent, but this app did not confirm it".
- **Banks:** hiding the Bead does not help. The fix is **Bank mode**: Just Talk switches itself off, and Android's accessibility shortcut (both volume keys) or Settings switches it back on. The sheet says "Switch off for your bank" and the tile "Off for your bank"; "Pause" is only the switch in Privacy. No screen may suggest that a rule or the keyboard alone satisfies a bank.
- Android's accessibility shortcut turns Just Talk on and off. It never starts a dictation.
