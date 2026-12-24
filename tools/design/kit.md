# Just Talk: the screen kit

How the screens in `docs/design/canvas/` are drawn. The look itself is defined in the [design language](../../docs/design/design-language.md); if the two differ, the design language wins. For anything not covered here, follow `Main.dc.html` (the Bead over another app) and `Home.dc.html` (a screen of the app).

Beside this file:

| File | Holds |
|---|---|
| `parts/pill.html` | The hands-free pill: right, left, with Pause, paused, Tally Light, Blend |
| `parts/keyboard.html` | The user's own keyboard: over a light app, over a dark app, small |
| `parts/card.html` | Where a card or strip goes beside the Bead |
| `parts/slider.html`, `parts/chips.html`, `parts/hero.html` | Slider row, choice chips, the dark hero card |
| `icons.json` | Every icon by name |
| `shapes.json` | The outlines of the Bead |
| `preview.js` | Draws a screen and checks it |

**Copy a part as it stands.** The comment at the top of each says what you may set.

## 1. The product in one minute

Just Talk is voice dictation for Android. A small floating button, the **Bead**, stands beside your own keyboard whenever a text box is active, in any app. Speak, and clean text is typed into the box. It works on the phone, without an account.

- **Tap** starts hands-free; tap the same spot again, where Done now is, to finish.
- **Hold** is hold to talk; let go to finish. Two labelled targets appear, Keep listening and Cancel, and each acts only if you let go on it.
- **Drag** moves it. One target appears at the bottom: Hide…
- Every other gesture is off until the user switches it on.

**Words, exactly as written here.** Bead, Mode, App Rule, Receipt, Health, History, Live text, Words, Notes, Stats, Settings, Just Talk keyboard. Clean-up: Exact, Tidy, Rewrite, Custom. Modes: Everyday (default), Word for word, Clear, Message, Email, Note, Translate, Technical, Brief an AI. Outcomes: Inserted, Check it, Kept for you, Cancelled, Problem. Where audio went: On this phone, or Sent to ‹provider›.

**Voice.** Plain, short, candid, sentence case. Say what the microphone does, where audio went and what failed. No exclamation marks, no hype, no "AI-powered". Real everyday content, never lorem ipsum.

| Say | Not |
|---|---|
| text box; "Kinds of text box" | field, Field Rules |
| No sound from the microphone | can't hear you |
| Sent, but this app did not confirm it (Check it) | Inserted, unless the app itself showed the change |
| Switch off for your bank (sheet), Off for your bank (tile) | Pause, which is only the switch in Privacy |
| Tidy removes ums, stutters and repeats, punctuates, writes numbers | "AI" beside Tidy, or any claim that it changes words |

Other apps have invented names: Messages, Mail, Work chat, Browser, Notes app, Bank. Engines carry their real names, on screens about engines: Parakeet, Moonshine, Whisper; Groq, OpenAI, Deepgram, Your own server. Never name another dictation product. For a bank app the answer is Bank mode, never hiding the Bead and never the keyboard alone. Android's accessibility shortcut switches Just Talk on and off; it never starts a dictation.

## 2. Hard rules

1. One complete `.dc.html` per artboard, from the skeleton in §3. Static markup: no `{{holes}}`, `<sc-if>`, `<sc-for>` or `<dc-import>`. `BeadTry` is the one interactive board.
2. The root is a `<div>` of fixed size, 390 wide and 844 high or as tall as the content, with `overflow: hidden`. Nothing is clipped or overlaps by accident.
3. Styles are inline. `<helmet><style>` holds `body{margin:0}`, link colours and `@keyframes`, with a `prefers-reduced-motion` rule that stops them. The animation is inline, so that rule needs `!important`.
4. **A screen holds only what a user would see.** No captions for the reader of the design. The explainers are the exception: BeadStates, BeadOff, LargeText, SystemSurfaces, SkinTally, SkinBlend.
5. No status bar, clock, phone frame, emoji, photo or invented statistic.
6. **Orange `#FF5A1F` means that the microphone is open, and nothing else.** It is the fill of a listening Bead or its scallop, on an element with `data-mic-open`. No text, button, link, badge or decoration has it.
7. **The Bead and what stands beside it are Ink and Porcelain.** Mint and Raspberry mean pass and fail inside the app, always with an icon and a word.
8. A check means *Inserted*, or a check that passed. Finishing a dictation is `stop`.
9. No gradients, except a dashed line from `repeating-linear-gradient`. No glass, no thick left border on a card, no row of bars as a sound meter, no serif type, no cream, lilac or teal. Shadows only on what floats over another app.
10. `<button>` for actions, `<a href="Other.dc.html">` for ways to another screen, never one inside the other. An icon alone has an `aria-label`; a decorative SVG has `aria-hidden="true"`.
11. A touch target is 48 × 48. A drawing may be 44 high, and the check fails anything smaller. Separate controls are 8 apart. Parts of one component may touch.
12. Colour is never the only signal.

## 3. Skeleton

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

`$preview` equals the size of the root. Quote every attribute and close every element, also inside an SVG: `<path …></path>`.

## 4. Colour

| Token | Hex | Use | In the dark theme |
|---|---|---|---|
| Ink | `#101728` | Text, primary button, selection, the Bead and its panels | Page `#101728`; text, primary button and selection turn Porcelain |
| Ink Raised | `#1B2540` | Small areas on Ink | Cards, sheets, hero card |
| Ink Line | `#2E3A59` | Hairlines on Ink | Card borders, tonal buttons, slider track |
| Porcelain | `#F7F7F5` | Page; text on Ink | |
| Paper | `#FFFFFF` | Cards, bottom bar | Ink Raised; the bottom bar is Ink Deep `#0C1220` |
| Mist | `#ECEEF2` | Tonal buttons, tags, quiet cards | Ink Line; tags on a card Ink |
| Line | `#DDE0E6` | Dividers and card borders, never the only edge of a control | Ink Line |
| Slate | `#5A6275` | Second lines; edges of controls | Slate Light |
| Slate Light | `#9AA3B8` | Second lines and control edges on Ink, never on light | |
| Beacon | `#FF5A1F` | The open microphone | the same |
| Mint Deep on Mint Tint | `#0B7A4B` on `#E3F6EC` | Pass, in the app | Mint `#3DDC97` on `#16352F` |
| Raspberry Deep on Raspberry Tint | `#C2185B` on `#FCE4EC` | Fail and delete, in the app | Raspberry `#FF4F8B` on `#331C36` |

Add no other colour. Text is at least 4.5:1. In the dark theme the Bead, pill, strips and Live text stay as they are; cards, sheets and the Just Talk keyboard follow the theme.

## 5. Type

| Role | Family | Size / line, weight | Use |
|---|---|---|---|
| Display L | Bricolage Grotesque | 34/36, 700, -0.6px | First-run headline, hero card |
| Display M | Bricolage Grotesque | 28/32, 700, -0.4px | Titles of the five tabs |
| Title | Bricolage Grotesque | 22/28, 700, -0.3px | Sub-screens, sheets, wordmark |
| Number | Bricolage Grotesque | 44/46, 700, -0.6px | One real figure per screen at most |
| Heading | Instrument Sans | 17/24, 600 | Sections |
| Row title | Instrument Sans | 16/22, 600 | Rows, card titles, large buttons |
| Body | Instrument Sans | 15/22, 400 or 600 | Explanations |
| Action | Instrument Sans | 14/20, 600 | Compact buttons, chips, segments, strips |
| Small | Instrument Sans | 13/18, 400 or 600 | Second lines, labels |
| Tiny | Instrument Sans | 12/16, 600 | Tags, tab labels. Nothing is smaller. |
| Transcript | Atkinson Hyperlegible Next | 16/23, 400 or 600 | The user's own words |
| Readout | Geist Mono | 13/18 or 12/16, 500 | Timers, values, Receipt lines |

**The user's words are in the Transcript face, ours in Instrument Sans.** That holds for dictated text, both sides of a diff, dictionary entries, snippets and Notes. Text that already stands in another app is in that app's style. No capitals for whole words.

## 6. Icons

Take the inner markup from `icons.json`:

```html
<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">…</svg>
```

24 in headers and rows, 22 in the bottom bar, 20 in 40 tiles and in buttons, 14 to 16 in tags with stroke 2.6, 10 in badges. `more` and `grip` always have stroke 2.6. An icon that is not in the set is drawn in the same way and added to `icons.json`.

These mean one thing each:

| | |
|---|---|
| Places | `home`, `history`, `modes`, `words`, `bead-tab` (`bead-tab-selected` in the Ink pill of the bottom bar), `gear` Settings, `health`, `receipt` |
| Pages of the Bead and Settings | `look`, `haptic` Feel, `sliders` Behaviour, `gesture` Gestures, `wrench` Advanced, `replay` Practise again |
| Dictating | `mic` dictate, `stop` finish, `keep-listening`, `close` cancel, `undo`, `pencil` Edit by voice |
| Outcomes | `check` Inserted or passed, `info` Check it, `tray` Kept, `alert` problem, `copy`, `note` saved to Notes, `share` |
| Clean-up | `quote` Exact, `lines-ragged` Tidy, `lines-full` Rewrite, `brackets` Custom. The Mode Brief an AI has `brief`. |
| Privacy | `phone` on this phone, `leaves-phone` sent off it, `key` your own key, `password` a password box, `eye-off` hidden, `trash` delete |

The padlock is `keep-listening` and never means privacy. `clock` is a time or a duration, never History.

**Where audio goes** has its own mark, always with words: a hollow ring, 8 with a 2 px edge, is on this phone; a filled dot of 8 with `leaves-phone` is sent.

## 7. The Bead and what stands beside it

An SVG with `viewBox="0 0 100 100"` and a path from `shapes.json`, pasted whole. `BeadStates.dc.html` shows all looks.

| Look | Shape | Fill, glyph | Size |
|---|---|---|---|
| Ready | `soft_square` | Ink, Porcelain microphone | 56 |
| Tab | 16 × 56 bar at the edge, inner corners 10 | Ink, a 3 × 20 Porcelain bar | touch box 48 × 56 |
| Listening | `scallop_quiet`, `_mid`, `_loud` | Beacon, Ink microphone, `data-mic-open` | 76 |
| Working | `wavy_ring` | Porcelain, Ink dot of radius 8. The microphone is closed: no orange. | 56 |
| Done | circle, radius 44 | Ink; check for Inserted, question mark for Check it, `copy`, `note` or `share` for text sent elsewhere | 56 |
| Needs you | `soft_diamond` | Ink, exclamation mark | 56 |

The microphone: `<g transform="translate(29 29) scale(1.75)" fill="none" stroke="#F7F7F5" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">` with `mic` from `icons.json` inside.

**The edge.** Everything that floats and can be tapped ends in Ink, then Porcelain, so that it shows on any app.
- Ink fill: `stroke="#F7F7F5" stroke-width="6" style="paint-order: stroke"` on the path. On a pill or strip: `box-shadow: 0 0 0 1.7px #F7F7F5` before the shadow.
- Listening: the path twice. First without fill, Porcelain stroke 12; then Beacon with an Ink stroke of 6 and `paint-order: stroke`.
- Working: the path twice. First without fill, Porcelain stroke 12; then Porcelain with an Ink stroke of 6.

Shadow of a Bead: `filter: drop-shadow(0 6px 14px rgba(16,23,40,0.30))`. Of a panel: `0 8px 24px rgba(16,23,40,0.28)`.

**Place.** 8 from the screen edge (76 wide: 6), just above the host's text box, clear of its send button, the caret line and the keyboard. It stays there through the whole dictation, and opening a card never moves it. Badges are 18, Porcelain with a 2 px Ink edge and an icon of 10, on the side away from the edge: `leaves-phone` below when something is sent, `tray` above where text will be kept.

| Beside it | Drawing |
|---|---|
| Hold to talk | Copy `Main.dc.html`: readout 40 high with a 24 scallop and the timer; Keep listening above the Bead, Ink; Cancel toward the centre, Porcelain with a 2 px Ink edge; both 48 with a label |
| Hands-free pill | `parts/pill.html`. The scallop with the microphone is the first thing you see. Done stands where the Bead was. |
| First-time label | Ink pill 32 high, 13/18 600, with a small pointer |
| Mode chip | Ink pill 32 high in a 48 touch box, 14 icon, Tiny; above Ready, 8 between the touch boxes; only with two or more pinned Modes or languages |
| Strip | Ink pill 48 high, at most two rows, Action in Porcelain, Ink Line dividers; 8 between Undo and its neighbour, and between Insert again and Copy. Undo first, More last. |
| Caption under a strip | Porcelain pill 28 high, 1 px Line, Small: one line |
| Card | Porcelain, radius 20, padding 16, 1 px Line, buttons 44 high. Placed by `parts/card.html`. One panel at a time. |
| Live text | Ink, radius 18, padding 12 14, over the top of the keyboard: 8 from its sides and top. Settled words Porcelain, the rest Slate Light. Foot: where audio goes, and the Mode. Only while the microphone is open. |
| Half-sheet | Porcelain, radius 28 at the top, padding 20, a 36 × 4 handle `#C9CED8`, `close`; behind it `rgba(16,23,40,0.32)` |
| Hide… target | Ink circle of 72 at the bottom centre, `eye-off`, label under it |

## 8. The app underneath

Quiet and anonymous, so that the Bead stands out: background `#ECEEF2`, bars `#F7F7F5`, bubbles and boxes `#FFFFFF`, shapes `#D5D9E2` and `#C9CED8`, hairlines `#DDE0E6`, text 15/21 in `#3A4254`, second lines `#5A6275` on bars and boxes only. Dark app: background `#3A4254`, bars, boxes and the keyboard block `#2C3343`, box edges `#5A6275`, blank keys `#3A4254`, text `#D5D9E2`.

From the top of an 844 artboard: app bar 0 to 64, content to 488, text box 488 to 544, keyboard 544 to 844. The keyboard is always `parts/keyboard.html`: blank keys, never a copy of a real one, never a caption.

Scenes in use: Messages (Maya), Mail (to Priya Nair, "Thursday review"), Work chat (# launch-plan), Notes app ("Weekend list"), Browser (an address bar and a form), Terminal.

## 9. Screens of the app

**Frame.** Porcelain, 20 at the sides, header 64 high. The five tabs: Display M at the left and a 48 `gear` at the right. A sub-screen: padding `12px 12px 0 4px`, a 48 `back` link to its parent, then Title. The bottom bar is on the five tabs only: copy it from `Home.dc.html` and move the selected pill.

**Spacing.** Steps of 4. 8 between related items, 12 between cards, 24 between sections. A screen that is 70% full reads better than a full one: let it grow taller before you crowd it.

| Component | Drawing |
|---|---|
| Primary button | 52 high, padding 24, radius 26, Ink, Row title in Porcelain. One per screen. |
| Secondary button | The same with a 1.5 px Ink edge and no fill |
| Tonal button | 44 high, padding 16, radius 22, Mist, Action |
| Text button | 48 touch box, Action, underlined 3 below. Delete: Raspberry Deep with `trash`. |
| Switch | 52 × 32 in a 48 touch box, `role="switch"`. On: Ink, 24 Porcelain thumb at the right. Off: 2 px Slate edge, 16 Slate thumb at the left. |
| Segments | Trough 48 high, padding 4, Mist; segments 40 high, the selected one Ink |
| Slider | `parts/slider.html`: always with minus and plus |
| Choice chip | `parts/chips.html`: unselected with a Slate edge |
| Text box | 52 high, radius 14, Paper, 1 px **Slate** edge, padding 16, a real `<label>` above in Small 600 |
| Row | 64 high or more: 16, a 40 Mist tile (radius 12, icon 20), 12, Row title and a Small second line, then chevron, value or switch. Dividers start at 68. A row that leads on is one `<a>`. |
| Card | Paper, radius 20, padding 16, 1 px Line, no shadow. Quiet card: Mist, no border. |
| Hero card | `parts/hero.html`: dark in both themes, one per screen at most |
| Selected tile | 2 px Ink edge and a check. What is not selected never has an Ink edge. |
| Tag | 24 high, 28 outside a list, padding 10, Tiny, Mist. Inserted: Mint. Problem: Raspberry. Check it, Kept for you, Cancelled: neutral. Pro: Paper with a 1 px Ink edge, item by item. |
| Dictation card | Transcript in two or three lines; under it app and time in Small, and the outcome tag |
| Receipt | Card in Readout 13/18, one fact per line, label Slate at the left, value Ink at the right |
| Diff | Transcript face under "You said" and "Written". Removed: struck through, Slate. Added: 600 on Mist, radius 4. Doubtful: dotted underline, 2 thick, 4 below. Never Mint. In a Tidy diff each marked word is one the user said or one of their Words. |
| Steps | Ink circles of 24 with Porcelain numerals, for instructions on one screen. First run shows the name of the step, not a count. |
| Empty screen | One icon, 36, in a Mist soft square of 88 (the Bead's shape), one Heading line, one button; no search or filters |
| Not available | Mist fill, Slate label and a line that says why. Never faded text. |

## 10. Check

```
node tools/design/preview.js docs/design/canvas/<Name>.dc.html docs/design/screens/<Name>.png 2
```

It must print `LINT: clean`. Then open the picture and ask:

- Is one thing clearly the most important?
- Is anything clipped, crowded, off the grid or running into its neighbour? A single word left on the last line?
- Is there orange, and is the microphone open?
- Is every word on it one that a user would see, plain and true?
- Does it belong with Main and Home, and would a stranger find it beautiful?

If the height changed, change `$preview` with the root, and in `docs/design/canvas/canvas.json`.
