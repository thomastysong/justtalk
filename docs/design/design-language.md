# Design language (Beacon)

**Status:** follows design brief revision 4; not built and not tested on a phone.
**Owner document:** [`../00-design-brief.md`](../00-design-brief.md), revision 4. Where the two disagree, the brief wins.
**Read this if you are…** drawing a Just Talk screen or overlay; building the theme, the Bead renderer or a component; writing a skin or the skin validator; or reviewing a screen.

[`tokens.json`](tokens.json) holds the same values for machines; if the two differ, this document wins. The Bead's behaviour and geometry belong to [`../ux/bead-spec.md`](../ux/bead-spec.md), the skin file format to [`../product/modes-and-customization.md`](../product/modes-and-customization.md) §13, and wording to [`../ux/copy.md`](../ux/copy.md).

**Standing of claims.** Nothing here was tested on a device.

| Mark | Meaning |
|---|---|
| **[source]** | Verified at source: the platform or library source, or its API file, was read. |
| **[vendor]** | Vendor documentation, mostly read as search excerpts. |
| **[spike]** | To prove in a spike. |
| **[computed]** | Calculated from the token values: WCAG 2 contrast, CIEDE2000 colour difference (ΔE), shape overlap, spring response. |

Unmarked values are design decisions. Sizes are dp, type is sp, time is ms. One pixel on the 390-wide canvas is 1 dp.

## 1. The idea

Beacon is a signal you can read at a glance. The Bead answers one question before any other, whether the microphone is open, with one hue that means nothing else, a clear step up in size and a running timer. Everything around that signal is quiet. Three rules carry the language:

1. **One hue, one meaning.** Beacon `#FF5A1F` means the microphone is open and appears nowhere else.
2. **Your words look different from our words.** Yours are in Atkinson Hyperlegible Next, always and only. Ours are in Instrument Sans.
3. **Shape carries the state; colour only confirms it.** Each of the five looks has its own outline. Ready and Listening share the microphone glyph; outline, size and timer tell them apart.

## 2. What it deliberately is not

Brief §14 bans a specific look. Each ban is a rule a reviewer can check.

| Never | In Beacon |
|---|---|
| Lemon-cream or yellow-tinted paper | Light surfaces are Porcelain, Paper and Mist. None has CIELAB chroma above 3 (Mist is 2.2; the banned cream is about 10 **[computed]**). |
| A serif display face | Four families, none a serif. |
| Lilac, or forest teal | No accent colour. The palette in §3.1 is closed. Blue never carries a state (research 10 §A.6). |
| An equaliser-bars mark | The mark is the Bead's silhouette. No audio bars, no speech bubble. |
| A dark pill with white waveform bars | The Bead's edge is the meter (§5.2). Nothing draws side-by-side bars driven by audio. |

House bans: gradients, glass and blur, accent stripes on cards, emoji and pictographs, all-caps labels, exclamation marks in copy.

Not yet checked: whether orange on navy, or a skin's name, sits too close to another product's branding (research 10 §10, item 12).

## 3. Colour

### 3.1 Palette

The list is closed. A colour that is not here fails review.

| Token | Hex | Role | Allowed |
|---|---|---|---|
| Ink | `#101728` | Text on light, primary buttons, selection, the Bead, overlay surfaces. Dark-theme background. | Everywhere |
| Ink Deep | `#0C1220` | Navigation bar, dark theme. | That bar only |
| Ink Raised | `#1B2540` | Chips on Ink. Cards, dark theme. | On Ink |
| Ink Line | `#2E3A59` | Hairlines on Ink. Tonal buttons, dark theme. | On Ink; the only text on it is Porcelain |
| Porcelain | `#F7F7F5` | App background, light theme. Text and glyphs on Ink. | Everywhere |
| Paper | `#FFFFFF` | Cards, navigation bar. | Light theme, in the app |
| Mist | `#ECEEF2` | Quiet fills: tonal buttons, tags, quiet cards. | Light surfaces; pressed primary button, dark theme |
| Line | `#DDE0E6` | Hairlines on light. Pressed quiet fills. | Never the sole edge of a control (1.23:1 on Porcelain) |
| Slate | `#5A6275` | Secondary text and control edges on light. | Light surfaces only |
| Slate Light | `#9AA3B8` | Secondary text and control edges on Ink. | Dark surfaces only |
| **Beacon** | `#FF5A1F` | **The microphone is open.** | §3.4 only |
| Mint / Mint Deep | `#3DDC97` / `#0B7A4B` | A passed check, on dark / on light. | In the app only (§3.5) |
| Mint Tint / Mint Shade | `#E3F6EC` / `#16352F` | Fill behind pass text, light / dark. | Tag-sized fills in the app |
| Raspberry / Raspberry Deep | `#FF4F8B` / `#C2185B` | A failed check or a destructive action, on dark / on light. | In the app only |
| Raspberry Tint / Raspberry Shade | `#FCE4EC` / `#331C36` | Fill behind fail text, light / dark. | Tag-sized fills in the app |
| Track / Handle | `#D5D9E2` / `#C9CED8` | Unfilled slider track / sheet handle. | Those uses, light theme. Dark: Ink Line. |

Raspberry is not a red, so that a failure never reads as a darker Beacon. Mint Shade is close to the teal that §2 rules out (ΔE 9.6 **[computed]**, research 10 §A.1), so it stays tag-sized.

### 3.2 Text pairs

These are all the text pairs allowed, both themes, with WCAG contrast ratios **[computed]**. The floor is 4.5:1 at every size. Host scenes are in §11; the other two skins' pairs are in modes §13.5.

| Text | On (ratio) |
|---|---|
| Ink | Paper 17.87 · Porcelain 16.66 · Mint Tint 15.88 · Mist 15.38 · Raspberry Tint 14.85 · Line 13.51 · Mint 10.11 · Raspberry 5.74 · Beacon 5.73 |
| Porcelain | Ink Deep 17.43 · Ink 16.66 · Ink Raised 14.13 · Ink Line 10.49 · Raspberry Deep 5.48 |
| Slate | Paper 6.11 · Porcelain 5.69 · Mist 5.26 · Line 4.62 |
| Slate Light | Ink Deep 7.40 · Ink 7.07 · Ink Raised 6.00 |
| Mint | Ink 10.11 · Ink Raised 8.58 · Mint Shade 7.50 |
| Mint Deep | Paper 5.39 · Porcelain 5.02 · Mint Tint 4.78 |
| Raspberry | Ink 5.74 · Raspberry Shade 4.96 · Ink Raised 4.87 |
| Raspberry Deep | Paper 5.87 · Porcelain 5.48 · Raspberry Tint 4.88 |

**Tempting and wrong:** Beacon as text, on anything; Porcelain on Beacon (2.91), Paper on Beacon (3.12), Slate Light on Paper (2.53), Slate on Ink (2.93), Slate Light on Ink Line (4.45).

### 3.3 Edges

Anything that must be found without reading it (the Bead's edge, a control's edge, a state glyph) needs 3:1. Fill alone cannot promise that **[computed]**: Beacon is 2.91:1 on Porcelain and 2.68:1 on Mist, and an Ink fill over white falls under 3:1 below 46% opacity, while the brief allows 20%.

Just Talk takes no screenshots, so the Bead cannot know what is behind it. Its outline is therefore a permanent two-tone edge that works on any background (brief §10.3):

> **The edge rule.** Every floating control ends in the same two tones, from the inside out: Ink, then Porcelain.

| Fill | Ink tone | Porcelain tone |
|---|---|---|
| Ink (Ready, Done, Needs you, tab, Mode chip, label, pill, strips, hold readout, Keep listening and Hide… targets) | The fill itself | Ring |
| Beacon (Listening), Porcelain (Working, Cancel target) | Ring | Second ring outside it |
| Any fill below 100% opacity | Ring | Second ring outside it |

- The two tones are 16.66:1 apart, so against any flat background one of them has at least 4.08:1 (√16.66) **[computed]**; DL-02 tests it. Whether the edge is easy to see over a photograph is **[spike]**.
- Rings are drawn outward from the silhouette and are not counted in any size here. Each is 3% of the size (the Bead's size, or another control's height) and at least 1.5 dp. "Stronger outline" doubles that to 6% and 3 dp. It is off by default, because the rule never depends on it, and on in the Accessible set-up.
- One ring is not drawn outward: the Ink ring on Working is always 6% and is centred on the wavy outline, 3% inside it and 3% outside. Drawn wholly outward, it pinches between the waves. The Porcelain ring starts where it ends.
- Leave 10% of the size, and at least 6 dp, clear on every side, so that nothing clips the rings.
- Idle opacity fades the fill only, after the same 4 s † without a touch as *When idle* (§5.1). Rings and glyph stay at 100%, and below 100% the glyph gains a 1 dp halo in the opposite tone.
- Badges are Porcelain with one Ink ring; their fill is the second tone.
- Beacon inside an Ink surface (the pill, the hold readout) takes one Porcelain ring, 1.25 dp wide.
- Shadows never count towards contrast. Cards, sheets and Live text are containers, not controls: they take a 1 dp hairline and a shadow.

### 3.4 The one-hue rule

Beacon may appear in these places and no others:

1. The fill of the Listening Bead.
2. The scallop in the hands-free pill, 48 with the microphone, and the small one, 24, in the hold readout.
3. The Listening Bead on Just Talk's own surfaces while *they* hold the microphone: practice box, Just Talk keyboard, capture screen (§10.4). Whether the recording notification can show it in colour is **[spike]**; if not, its icon and timer carry the state.
4. A truthful picture of a listening Bead, in the store listing or in help (brief §12).

Never on text, buttons, links, focus rings, selection, progress, badges, charts, warnings, the launcher icon, onboarding decoration or marketing colour. The word "Listening" is Ink or Porcelain.

**Timing.** The hue is cut in with the first display frame after the microphone opens and cut out with the first after it closes. It never fades, because a fade would show it over a closed microphone. The size step starts with it. The timer, the open cue and the word "Listening" wait for the first audio frame; until then the label is "Starting…". In a hold the timer joins when the hold is confirmed (brief §6.1). Pausing closes the microphone: the pill's scallop turns Porcelain and still, and keeps its microphone, in Ink. Android's own microphone indicator is required to be green **[vendor]** (research 10 §B.11); how closely the two can keep step is **[spike]**. Live updates cannot be colourised **[vendor]** (research 10 §B.8).

**Enforcement.** On the canvas, every element using the hue carries `data-mic-open`, and a lint fails any other use. In code, Beacon is not a Material colour role: it is one token read only by the listening renderer. Other skins follow the same rule. Each has one microphone-open colour value, the same in both themes; "too close" (brief §11.3) means ΔE under 25 from any other fill, a starting value to check on real displays. Beacon's nearest neighbour among fills, Raspberry, is 27.7 away **[computed]**.

### 3.5 Pass and fail stay in the app

Mint marks a passed check. Raspberry marks a failed check or a destructive action. Both are allowed only in Just Talk's own windows and always with an icon and a word. They never appear on the Bead, its panels, Live text, the Just Talk keyboard, the tile, a widget or a notification, where Done and problems are Ink and Porcelain, told apart by silhouette, glyph and words. Mint Deep and Raspberry Deep are the same grey without colour (1.09:1 **[computed]**), which is why the icon and word are not optional. Mint needs a check that Just Talk made. Of the four states of a prevention step (JT-REL-08), only "Detected" is Mint; "You marked this done", "To do" and "Check again after the update" are neutral.

| Outcome tag | Fill, light / dark | Text and icon, light / dark | Icon |
|---|---|---|---|
| Inserted | Mint Tint / Mint Shade | Mint Deep / Mint | `check` |
| Check it | Mist / Ink | Ink / Porcelain | `info` |
| Kept for you | Mist / Ink | Ink / Porcelain | `tray` |
| Cancelled | Mist / Ink | Slate / Slate Light | `close` |
| Copied, Saved to Notes, Sent to ‹name› | Mist / Ink | Ink / Porcelain | `copy`, `note`, `share` |
| Problem | Raspberry Tint / Raspberry Shade | Raspberry Deep / Raspberry | `alert` |

*Kept*, *Check it* and text sent elsewhere by design are not failures and are not coloured. Nor are "No words found", "Nothing left to insert" and a take in which nobody spoke: they have no outcome and so take no tag (brief §6.3). Raspberry Deep (Raspberry on dark) also marks validation messages and, with the `trash` icon and a verb, destructive text buttons. A diff is neither pass nor fail, so it is neutral (§10.3).

## 4. Typography

### 4.1 Families

| Family | Job |
|---|---|
| **Bricolage Grotesque** | Display: headlines, screen titles, the wordmark, one big number. |
| **Instrument Sans** | Our words: every label, button, explanation and status. |
| **Atkinson Hyperlegible Next** | Your words, always and only. |
| **Geist Mono** | Timers, sizes, versions, Receipts. |

The Google Fonts repository marks all four as SIL Open Font License **[source]** (research 10 log #67). The licence texts and any reserved font names were not read, so rows LR-50 to LR-53 of the [licence register](../architecture/licence-register.md) are unsigned. Until they are signed, bundle the files unmodified: subsetting, or cutting out an axis, is a modification. The fonts are never fetched (JT-PRIV-11).

### 4.2 Roles

| Role | Family | Size / line | Weight | Tracking | Use |
|---|---|---|---|---|---|
| Number | Bricolage | 44 / 46 | 700 | −0.6 | One real figure per screen at most |
| Display L | Bricolage | 34 / 36 | 700 | −0.6 | First-run headlines, hero card |
| Display M | Bricolage | 28 / 32 | 700 | −0.4 | Titles of the five destinations |
| Title | Bricolage | 22 / 28 | 700 | −0.3 | Sub-screen and sheet titles, wordmark |
| Heading | Instrument | 17 / 24 | 600 | 0 | Section headings |
| Row title | Instrument | 16 / 22 | 600 | 0 | Rows, card titles, large buttons |
| Body | Instrument | 15 / 22 | 400 (600 for emphasis) | 0 | Explanations |
| Action | Instrument | 14 / 20 | 600 | 0 | Compact buttons, chips, segments, strip actions |
| Small | Instrument | 13 / 18 | 400, 600 | 0 | Second lines, captions, field labels |
| Tiny | Instrument | 12 / 16 | 600 | 0 | Tags, navigation labels. Nothing is smaller. |
| Transcript | Atkinson | 16 / 23 | 400 (600 for added words) | 0 | Your words |
| Readout | Geist Mono | 13 / 18, 12 / 16 | 500 | 0 | Timers, Receipt lines, values |

Sizes are `sp` and follow the system font size. At 200% containers grow in height and labels wrap; nothing is cut.

### 4.3 Your words, our words

| Yours: Transcript | Ours: Instrument Sans |
|---|---|
| Dictated text, original and result, in History, Live text and cards | Labels around them ("You said", "Written") |
| Both sides of a diff | The sentence that explains the diff |
| Dictionary entries, snippets, Notes | Names of Modes, rules, apps and engines |
| Instructions and samples you wrote for a Mode | An answer from Ask: a model wrote it |

- A result from Rewrite or Custom is still yours: it is your dictation, and its original is one tap away.
- Text inserted into another app is drawn in that app's font.
- The typeface is never the only cue, because it is lost in scripts it does not cover. Your words also sit in their own block; inside one of our sentences they take quotation marks.

**Fallback.** For a script a family does not cover, the phone's own font draws the text at the same size and weight, with line height free to grow. Which scripts each family covers is not established; check it before M1a against the languages in brief §9, Devanagari for Hindi included. How the variable width, optical-size and weight axes render in Compose at overlay sizes is **[spike]** (research 10 §10, item 13). If poorly, bundle fixed instances, once the licence rows allow it.

## 5. Shape

### 5.1 Five silhouettes

Each look is a closed curve around the centre of a 100-unit box, so any one can morph into any other. The box is the Bead's size: at 56 dp, 100 units are 56 dp and Ready's body is 49 dp wide.

| Look | Silhouette | Build geometry (radius from centre, units) | Glyph | It means |
|---|---|---|---|---|
| **Ready** | Soft square | Superellipse, half-width 44, exponent 4.4 | Microphone | A text box is active |
| **Listening** | Scallop, nine lobes | 42 ± 3.4 in silence to 41 ± 6.5 at full level | The same microphone | The microphone is open |
| **Working** | Wavy ring, fourteen waves | 41.5 ± 2, waves travelling | Centre dot, radius 8 | Recognising and cleaning; microphone closed |
| **Done** | Circle | 44 | Check for *Inserted* only; question mark for *Check it*; `copy`, `note` or `share` for text sent elsewhere by design | Inserted, sent and not confirmed, or sent elsewhere |
| **Needs you** | Soft diamond | Rotated square: 38.5 to each side, 48 to each corner, corner radius 15.6 | Exclamation mark | Kept, blocked or failed |

For the lobed shapes, *a* ± *b* means radius = *a* + *b* × cos(lobes × angle), with one lobe pointing up.

**Two looks must differ in outline, not only in glyph.** Test: with both centred on the same 100-unit box and not rescaled, the area covered by only one of them is at least 10% of the area covered by either. In the table above the closest pair, Listening in silence against Working, differs by 10.8% **[computed]**. The skin validator applies the same 10% (modes §13.4, S7).

**The tab** is Ready out of the way: a 16 × 56 Ink bar at the screen edge, 10 dp corners on its inner side, a 3 × 20 Porcelain bar inside.

**When idle** (M1b; brief §6.2) is Stay unless you change it. The other two choices act after 4 s without a touch, a value to tune. *Shrink* draws Ready at its smallest size, 28 dp, around the same centre, with the same silhouette, both edge tones and an unchanged touch target. *Tab* folds it to the tab. Any touch, or a dictation, brings back the full shape at the size you set, and the size step is always measured from that size.

### 5.2 The shape is the meter

- The scallop's depth follows the captured level, from the silence value to the full value in the table. It rises over about 50 ms and falls over about 200 ms. Start with a scale linear in decibels, from −60 dBFS (silence) to −15 dBFS (full), and tune it on real microphones, whispers included **[spike]**.
- In pictures, quiet, talking and loud are −60, −30 and −15 dBFS: 42 ± 3.4, 41.3 ± 5.5 and 41 ± 6.5. In the 48 scallop of the pill the lobes are then 3.3, 5.3 and 6.2 dp deep from valley to crest. Draw the three at the same size, side by side, so that the depth is all that changes.
- It is driven by real audio, never by a loop. No signal means a still edge.
- It never flattens into a circle, because the circle means Done.
- The lobes do not rotate. Travelling motion belongs to Working.
- A skin has one of four meter styles: **Edge** (Beacon's), **Ring**, **Segments** that follow the Bead's edge, or **Label**, a number. No skin may use a row of bars.

### 5.3 Corner radii

| Radius | Used for |
|---|---|
| 4 / 8 / 12 | Marked words in a diff / slider track / icon tile |
| 14 | Text field, skin and preset tiles |
| 20 | Cards, in the app and over other apps |
| 28 | Hero card, top of a sheet |
| Full | Buttons, chips, tags, pill, strips |
| Exceptions | 10 on the tab, 18 on Live text, 6 on the blank keys of §11 |

## 6. Iconography

- 24-unit grid, 2-unit stroke, round caps and joins, no fill (except `bead-tab` when selected), one colour from the text it sits with. Drawn line never under 1.5 dp, so icons at 14–16 dp use a 2.6–3 unit stroke.
- Sizes: 24 in headers and rows, 22 in navigation, 20 in 40 dp tiles and buttons, 14–16 in tags, 10 in badges, 36 on an empty screen.
- An icon-only control has a spoken label.
- `back`, `forward`, `chevron-right`, `undo`, `redo`, `new-line`, `backspace` and the text-line icons mirror in right-to-left languages. `history` and `replay` do not: a clock turns the same way everywhere. Nor do the cursor arrows on the Just Talk keyboard, which name a direction. The question mark takes the form the language uses.
- Each meaning below is fixed: the icon means this and nothing else.

| Icon | Means | Icon | Means |
|---|---|---|---|
| `history` | History | `quote` | Exact |
| `modes` | Modes | `lines-ragged` | Tidy |
| `words` | Words | `lines-full` | Rewrite |
| `bead-tab` | The Bead destination | `brackets` | Custom |
| `health` | Health | `pencil` | Edit by voice |
| `receipt` | Receipt | `keep-listening` | Keep listening |
| `check` | Inserted, passing | `eye-off` | Hidden |
| `alert` | Problem, failing | `key` | Your own key |
| `tray` | Kept | `mic` | Dictate |
| `phone` | On this phone | `leaves-phone` | Sent off the phone |
| `undo` | Undo | `trash` | Delete |
| `stop` | Finish speaking | `gear` | Settings |
| `gesture` | Gestures | `sliders` | Behaviour |
| `replay` | Practise again | `wrench` | Advanced |
| `copy` | Copy, copied | `note` | Saved to Notes |
| `share` | Share, sent to ‹name› | `close` | Cancel, cancelled, close |
| `brief` | Brief an AI | `password` | A password box (the padlock `keep-listening` means only Keep listening) |

How to draw the ones that are easily mistaken, in units of the grid:

| Icon | Drawing |
|---|---|
| `history` | A clock: a circle of radius 8.4, open at the upper left, ending there in an arrowhead that points back, anticlockwise. Two hands, up and to the lower right. |
| `replay` | The same open circle turned over, its arrowhead pointing clockwise. No hands. |
| `bead-tab` | The soft square of Ready, 17 wide, as an outline, with a centre dot of radius 2. Selected: the square is filled and the dot takes the colour behind it. |
| `sliders` | Three upright lines, each with a round knob at a different height. |
| `gesture` | A hand with one finger pointing up, and an open ring of radius 5.7 round the fingertip. No rays, so that it never reads as a sun. |
| `wrench` | An open-ended wrench, lying from lower left to upper right. |
| `gear` | A ring with eight square teeth and a round hole of radius 2.6. |
| `stop` | A square of 12 with corners of 2. |
| `password` | A box 18 wide and 10 high with corners of 3, and three dots in it. |

**Where audio goes** has its own mark: a hollow 8 dp ring means on this phone; a filled dot with `leaves-phone` means sent. It always has words beside it, except on the Bead's sending pip, which has a spoken label.

**App mark.** An Ink soft square with a Porcelain dot, no hue. It is a placeholder until the name is cleared (D0) and the search for look-alike icons is done (brief §16). The launcher icon supplies its own monochrome layer; without one, Android 16 QPR2 and later generate it **[vendor]** (research 10 §B.10).

## 7. Elevation

A shadow means "this floats over somebody else's app". Inside the app nothing has one; a card there is a fill and a hairline.

| Token | Shadow (Ink) | Used for |
|---|---|---|
| `bead` | 0 6 14, 30% | Bead, tab, hold targets |
| `panel` | 0 8 24, 28% | Pill, strips, cards, Live text, readout |
| `label` | 0 6 14, 18% | First-time labels |
| `quiet` | 0 6 14, 12% | Caption under a strip |
| `scrim` | Fill, 32% | Behind a sheet over an app |

Values are x-offset, y-offset, blur, opacity. Whether the platform's own elevation shadow can match them on an overlay is **[spike]**; if not, draw them.

## 8. Motion

### 8.1 Springs

The spring values are Material 3 Expressive's **[source]** (research 10 §B.3). Settling time is to within 2% of the distance **[computed]**.

| Token | Damping / stiffness | Settles | Overshoot | For |
|---|---|---|---|---|
| `spatial.fast` | 0.6 / 800 | 210 ms | 9.5% | Shape and size of the Bead |
| `spatial.default` | 0.8 / 380 | 190 ms | 1.5% | Position; panels growing |
| `spatial.slow` | 0.8 / 200 | 270 ms | 1.5% | Sheets |
| `effects.default` | 1.0 / 1600 | 150 ms | none | Opacity, neutral colours |
| `effects.fast` | 1.0 / 3800 | 95 ms | none | Things leaving |

Position, size and shape spring. Colour and opacity fade and never bounce. The microphone hue is cut (§3.4). A new state interrupts from the current value: nothing queues, and no state waits for an animation. Nothing loops at rest.

### 8.2 Transitions

| Change | Shape, size, position | Colour, opacity |
|---|---|---|
| Hidden → Ready or tab | Grows from 92%, `spatial.fast` | `effects.default` |
| Ready ↔ tab | Morph anchored to the edge, `spatial.fast` | — |
| Ready ↔ shrunk (*When idle*, §5.1) | Scales around its centre, 56 ↔ 28 dp, `spatial.fast` | — |
| Touch-down | Scales to 94%, `spatial.fast` | — |
| Drag starts | Grows by 8 dp, `spatial.fast` | — |
| Ready → Listening | Soft square → scallop, 56 → 76 dp, `spatial.fast` | Hue cut in |
| Ready, tab or Listening → pill | Pill grows inward from the Bead's spot, `spatial.fast` | Hue cut in; buttons `effects.default` |
| Listening or pill → Working | Scallop → wavy ring, back to 56 dp, `spatial.fast` | Hue cut out |
| Working | Waves travel once round in 1,600 ms, constant speed | — |
| Working → Done | Waves flatten to a circle, `spatial.fast` | Its glyph fades in, `effects.default` |
| Any → Needs you | → soft diamond, `spatial.fast`. No shake, no flash. | `effects.default` |
| Strip or card opens | Grows from the Bead, `spatial.default` | `effects.default` |
| Drag released, avoidance slide | `spatial.default`, along the edge | — |
| Anything leaves | None | `effects.fast`; gone within 150 ms (JT-BEAD-03) |

### 8.3 Reduced motion

Used when the system's animations are off (an animator duration scale of 0 is the usual signal; secondary source, research 10 §D.6) or a skin sets motion to none. Every cue survives.

| Normal | Reduced |
|---|---|
| Morph | Cross-fade, at most 100 ms, no in-between shapes |
| Size step, Shrink | Cut |
| Hue | Cut, as always |
| Edge meter | A still scallop with a five-step ring, changing at most three times a second |
| Travelling waves | Still wavy ring and the word "Working"; the centre dot alternates between 100% and 40% once a second |
| Slides and growth | Fade in place, at most 100 ms |

## 9. Sound and haptics

The palette. When each cue fires is in the bead specification §13.

| Sound | Character | Haptic twin |
|---|---|---|
| Open | Two rising notes | `start` |
| Close | The same two notes, falling | `end` |
| Done | One short high note | `confirm` |
| Needs you | One low note | `reject` |

- Each lasts at most 200 ms. No voice, no melody, no fifth sound. *Check it* and a refused start have a haptic only; for a refused start it is `reject`.
- Haptics are on by default. Sounds are off by default and come on by themselves when a screen reader is running; the Accessible set-up turns them on too. Each can be switched off (brief §6.6, §10.3).
- A sound is never the only cue. On Android 17, sound from an app with no visible screen is muted without an error unless a suitable foreground service is running **[vendor]** (research 10 §B.11). Whether ours is suitable is **[spike]**.
- Open and Close mean the microphone and are used for nothing else.

| Haptic | Platform constant | From API | Fallback |
|---|---|---|---|
| `start`, `end` | `GESTURE_START`, `GESTURE_END` | 30 | `VIRTUAL_KEY` |
| `confirm` | `CONFIRM` | 30 | `VIRTUAL_KEY` |
| `reject` | `REJECT` | 30 | `LONG_PRESS` |
| `toggle-on`, `toggle-off` | `TOGGLE_ON`, `TOGGLE_OFF` | 34 | `VIRTUAL_KEY` |
| `threshold-on`, `threshold-off` | `GESTURE_THRESHOLD_ACTIVATE`, `GESTURE_THRESHOLD_DEACTIVATE` | 34 | `CLOCK_TICK` |
| `drag` | `DRAG_START` | 34 | `LONG_PRESS` |
| `tick` | `CLOCK_TICK` | Before 30 | Not needed |

Names and API levels are **[source]** (research 10 §B.6); the fallbacks are choices. Playing them through the view call needs no vibration permission and obeys the system touch-feedback setting **[vendor]** (research 10 §B.6). That an overlay's view can make the call is **[spike]**.

## 10. Layout and components

### 10.1 Spacing and grid

- Scale: 4, 8, 12, 16, 20, 24, 32, 48. Inside a component 2, 6, 10 and 14 are allowed.
- Side margin 20. Gaps: 8 between related items, 12 between cards, 24 between sections.
- One column on phones. From 600 dp wide the bottom bar becomes a side rail and text columns stop at 640 dp; from 840 dp, list and detail sit side by side. These are starting values for milestone M3.
- Screens draw edge to edge and pad for the system bars. An app that targets Android 16 cannot opt out **[vendor]** (research 10 §B.7).
- One primary button per screen.

### 10.2 States

| State | Rule |
|---|---|
| Touch target | At least 48 × 48, whatever the drawn size. Targets never overlap. Separate controls are at least 8 dp apart. Parts of one component may touch: the pill, list rows, segments, tiles of one grid, the bottom bar. Inside a strip or card, an action that types, removes or sends text keeps 8 dp to its neighbour. For words inside running text, a touch goes to the nearest tappable word, so boxes do not overlap. |
| Pressed | One step along: Ink → Ink Raised, Mist → Line, Paper → Mist. Dark theme: Porcelain → Mist, Ink Line → Ink Raised, Ink Raised → Ink. |
| Selected | Ink fill with Porcelain content. A selected tile takes a 2 dp Ink border and a check. A choice that is not selected never has an Ink outline. |
| Focused | 3 dp ring in Ink, 2 dp gap (Porcelain in the dark theme) |
| Disabled | Mist fill, Slate label, and one line saying why. Dark theme: Ink on a card, else Ink Raised, with Slate Light. No faded text. |

### 10.3 In the app

Colours are for the light theme; §12 maps the dark one.

| Component | Size | Drawing |
|---|---|---|
| Header | 64 high | One of the five destinations: Display M, and a 48 `gear` button at the end. Sub-screen: a 48 `back` button, then Title. |
| Primary button | 52 high, padding 24 | Ink, Row title in Porcelain |
| Secondary button | 52 high, padding 24 | 1.5 dp Ink outline |
| Tonal button | 44 high, padding 16 | Mist, Action |
| Text button | 48 target | Action, underlined. Destructive: Raspberry Deep with `trash`. |
| Icon button | 48, icon 24 | No fill |
| Switch | 52 × 32 | On: Ink track, 24 Porcelain thumb at the end. Off: 2 dp Slate outline, 16 Slate thumb. |
| Segmented control | 48 high, segments 40, padding 4 | Mist trough; selected segment Ink |
| Slider | Label row 48 high; under it the track, 16 high, handle 4 × 36, 6 gap each side | Ink filled, Track unfilled. The label row starts with the name in Row title and ends with the value in Readout, centred in 48, between a 48 minus and a 48 plus button. Each button is a 36 Mist circle with a 20 icon, `minus` or `plus`, and moves one step. Its spoken name starts with the setting: "Size, smaller". The track keeps the full width. |
| List row | At least 64 high; 40 tile, 12 gap | Row title, Small second line, then chevron, value or switch. Dividers inset 68. |
| Card | Radius 20, padding 16 | Paper, 1 dp Line |
| Quiet card | Radius 20, padding 16 | Mist, no border |
| Hero card | Radius 28, padding 20 | Ink; in the dark theme Ink Raised with 1 dp Ink Line. Its one button is Porcelain with Ink content in both themes: 52 high, or 64 for "Dictate a note" on Home, with `mic` before the words. On Home the card holds the status line, a link to Health with a 48 target, and that button; until the first success the lesson stands between them, under a hairline, with the Ready Bead at 48 beside it. One hero card per screen at most. |
| Tag (not tappable) | 24 high, 28 when it stands outside a list; padding 10 | Tiny on Mist. **Pro tag:** Paper, 1 dp Ink outline, item by item. |
| Choice chip | 44 high, padding 16 | Unselected: Paper, 1 dp Slate edge. Selected: Ink. |
| Text or search field | 52 high, radius 14, padding 16 | Paper, **1 dp Slate edge** (6.11:1), Small 600 label above |
| Empty screen | At most 280 wide, centred, its middle a third of the way down the free space | The icon of the destination or list, 36 in a Mist soft square of 88, the Bead's own shape; 16 below it one line in Heading, centred; 20 below that one primary button, where there is something to do. No picture, and no search field, filter or day heading until there is an item. Where only a part of a page is empty, as on Home, in Modes and in App Rules, the line stands in a quiet card in the place of the list, with a tonal button if it has one; on Home the icon stands above it, 24 in a Paper soft square of 64, and the button is the one on the hero card. Words and buttons: "Empty screens" in copy.md. |
| Dictation card | Card | Transcript, two or three lines; app and time in Small; outcome tag. In History, also a 48 `copy` button. |
| Receipt block | Card | Readout 13 / 18, one fact per line: label in Slate, value in Ink, aligned to opposite edges. No torn-paper decoration. |
| Numbered step | 24 circle | Ink, Porcelain numeral. For instructions on one screen; first-run steps are named, not counted (JT-ONB-03). |
| Bottom navigation | 80 high | Five destinations; selected: 56 × 32 Ink pill, Tiny 600 label. The labels stop growing at 130% text size (JT-ACC-11). |

**Diff.** Transcript face, under the labels "You said" and "Written" (an edit uses "Before" and "After"). Removed words are struck through in Slate. Added words are weight 600 on a Mist mark (Ink Line in the dark theme), radius 4. In a Tidy diff a marked word is always one you said (a number or unit in its written form, or a corrected word in the place of the one it corrects) or one from your Words. Tidy cannot write a word you did not say. A doubtful word has a dotted underline, 2 dp thick, 4 dp below the text.

### 10.4 Over other apps

Behaviour, placement and closing are in the bead specification.

| Component | Size | Drawing |
|---|---|---|
| Bead | 56 (setting 28–96). Tab and *When idle*: §5.1 | §5, §3.3. Microphone glyph is 42% of the body. |
| Listening Bead | 1.36 × rest and at least 12 larger: 76 | As above, with the timer beside it. "Starting…" stands in the timer's place until the first audio frame. |
| Sending pip, *will be kept* badge | 18, icon 10 | Porcelain circle, 2 dp Ink edge, `leaves-phone` or `tray`; lower and upper corners on the side away from the screen edge |
| Learning mark; waiting-word dot (JT-DICT-03) | 18, icon 10; dot 8 | Same circle with `words` while the learning window is open; a plain dot when a proposal waits in History. Upper corner on the screen-edge side. |
| Mode chip | 32 high, target 48 | Ink pill, 14 icon, Tiny. Above Ready, 8 from the Bead's touch target. |
| More button, Accessible set-up only | 48 | Ink circle, `more` in Porcelain. Beside Ready, 8 from it. It stays while Working, so that "Start the next one" (M2) can be reached. |
| First-time label | 32 high | Ink pill, Small 600, 6 dp pointer |
| Hold readout | 40 high | Ink pill: 24 scallop, timer, "Let go to insert" in Slate Light |
| Hold targets | 48, labelled | **Keep listening:** Ink. **Cancel:** Porcelain, 2 dp Ink edge. |
| Hands-free pill | 56 high and 244 wide (292 with Pause), padding 6, gap 4 | Ink. From the end furthest from the screen edge: Cancel 44, scallop 48, timer 36, More 44, Done 44. The scallop carries the microphone, 20, in Ink, and one Porcelain ring (§3.3). It is always the largest and brightest item. Done is a 44 circle with a 2 dp Porcelain outline and no fill, holding `stop` in Porcelain, and is centred on the Bead's old centre. Cancel (`close`) and More (`more`) are icons in Slate Light, without a disc. Pause and the Mode chip join when enabled. In Tally Light the timer is 44 wide, so the pill is 252 (300 with Pause). |
| Strip: Undo, Check it, Cancelled, No words found, Nothing left to insert, Still writing the last one, a refused start, Will be kept, slow engine, an offer after a drag | 48 high per row, at most two rows | Ink, Action in Porcelain, Ink Line dividers. 8 between Undo and its neighbour, and between Insert again and Copy, with the divider in the middle of the gap. On the Undo strip, Undo comes first and More last; after a Rewrite or Custom Mode, Original sits between them (brief §6.5). No words found is one line with one action, Try again; Nothing left to insert is one line with one action, Use original; Still writing the last one is one line with one action, Cancel. Will be kept has its line in the first row and Use the Just Talk keyboard here in the second. On the slow-engine strip Cancel has the second row to itself. |
| Caption under a strip | 28 high, padding 10 | Porcelain in both themes, 1 dp Line, Small. One line: where the speech was handled, in Ink 600, or one offer in its place (brief §6.5). Readouts such as word count and time are Slate, and off by default. |
| Card: Kept, Ready to insert, Needs you, "Is this your own screen?", Fix, Edit, Ask, More, Move | At most screen width − 16, and 420; padding 16 | Porcelain, 1 dp Line, buttons 44 high |
| Live text | 8 from each side, padding 12 × 14 | Ink, 1 dp Ink Line. Settled words Porcelain, words still being heard Slate Light. Footer: where audio goes, Mode or timer. |
| **Hide…** target | 72, labelled | Ink, `eye-off` |
| Just Talk keyboard | 320 high, keys 56, padding 12 | Porcelain; every key Mist, new line included, so that the Bead is the one dark thing on it. The Bead rests at 96, its centre 148 below the top edge. Listening: see below. |
| Capture screen | A half-sheet, 494 high, padding 20 (552 from the tile, with the text button and a two-line note) | Porcelain. The one recording screen of the app: see below. |
| Half-sheet: Mode and language, Hide…, History, Notes, a long answer | Full width, radius 28 at the top, padding 20 | Porcelain, 36 × 4 handle, `close` icon button, scrim behind |

**Placement.** The Bead stays where it was: opening a strip or card never moves it. A wide card sits above the Bead with its lower edge 8 above it, or below it if there is no room above. A narrow card, such as More, may sit beside it, 8 away. The Move card opens in the half of the screen away from the Bead and stays there while the Bead moves (bead specification §9). "Is this your own screen?" is the exception: it opens by itself on the phone's own display while the Bead is hidden, so it stands alone (brief §6.4, §6.5).

**The Just Talk keyboard while listening.** The Bead grows round its centre from 96 to 131 (1.36 ×), in the hue, with the microphone and both edge tones. The timer takes the caption line above it; until the first audio frame "Starting…" stands there. Under it, the first three times, is one line, "Tap again to finish": tapping the Bead is how you finish. **Cancel** takes the place of the Undo key, the upper key on the starting side: the same Mist key, with `close`. It is about 60 from the Bead, out of the way of a tap to finish, and like Undo it only takes your words back out. Live words go straight into the text box, so no panel opens over the app. Every other key stays where it is. When the words are in, the Bead shows the check, and the Undo key is back in its place.

**The capture screen** is one screen for every recording that Just Talk makes in a window of its own: "Dictate a note" on Home, the tile, the widget, and the fallback when Android refuses the Bead the microphone. It rises from the bottom like any half-sheet, over a scrim. From the top:

1. A 48 row: "Dictate a note", from the tile "Dictate to clipboard", or "For ‹app›", in Title; at its end, where the audio goes. If the phone refused the Bead the microphone, the reason stands under it in Small. Opened for that reason, or from the tile, the screen also has the text button "Use the Just Talk keyboard" there, which opens Android's keyboard picker. The sheet grows by the height of what is added.
2. Your words as you speak, Transcript, the last four lines: settled words Ink, words still being heard Slate. Where there is no live text the space stays empty.
3. The timer, centred; under it, in Small Slate, where the words go (`capture.to.*`), in one or two centred lines.
4. The Bead, listening at 131 as on the keyboard, its centre 172 above the bottom edge, where the keyboard has it.
5. Two buttons side by side, 12 apart, each half the width: **Cancel** at the start, a secondary button, and **Done** at the end, a primary button with `stop` before the word. As in the pill, they are at opposite ends. There is no `close` icon, because these two are the ways out.

## 11. Drawing other people's apps

For mock-ups, store pictures and help pages.

- Surfaces: `#ECEEF2` background, `#F7F7F5` bars, `#FFFFFF` bubbles and boxes, `#D5D9E2` and `#C9CED8` for shapes, `#DDE0E6` hairlines. A dark host is `#3A4254`, with `#2C3343` for its bars, boxes and keyboard block, `#5A6275` for its box edges, `#3A4254` for its blank keys, and `#D5D9E2` text.
- Text, dictated text included, is `#3A4254`: 10.06:1 on boxes, 9.38 on bars, 8.66 on the background, 7.12 and 6.37 on the two shape greys, 7.33 on the keyboard block **[computed]**. Slate is allowed on boxes and bars only. Dark-host text is 7.12 on the background and 8.94 on `#2C3343`.
- Names are generic: Messages, Mail, Work chat, Browser, Notes app, Bank. No brand colour, logo or real product name.
- Your keyboard is a `#D9DCE3` block with blank keys, never a copy of a real one. The keys are `#ECEEF2` with corners of 6: no letters, no icons, no brand, no shadow and no caption. On the 390-wide canvas the block is 300 high, with 8 at each side. From the top: 56 with nothing in it, for the suggestion bar; four rows of keys 44 high, 12 apart; 32 free at the foot. Keys are 32 wide and 6 apart: ten in the first row, nine in the second, centred; the third has seven between two of 51; the fourth is 51, 32, a space bar of 184, 32, 51. On other widths the keys share the space in the same proportions. Live text covers the suggestion bar and the first row.
- No status bar, clock or phone frame.
- The hue appears only if the picture shows an open microphone.

## 12. Dark theme and Material colour roles

The app follows the phone's theme unless you choose Light or Dark in Settings › Theme. That is a setting of its own, outside skins (brief §5.1). Each role has one value per theme and a Material role to hold it, so that stock components pick it up.

| Role | Light | Dark | Material colour role |
|---|---|---|---|
| App background | Porcelain | Ink | `background`, `surface` |
| Card | Paper, Line | Ink Raised, Ink Line | `surfaceContainerLow` |
| Quiet card | Mist | Ink Raised | `surfaceVariant`, `surfaceContainerHigh`, `surfaceContainerHighest` |
| Tag, disabled fill | Mist | Ink on a card, else Ink Raised | None: own token |
| Tonal control | Mist | Ink Line | `secondaryContainer` |
| Navigation bar | Paper | Ink Deep | `surfaceContainer` |
| Sheet; card over an app | Porcelain, Line | Ink Raised, Ink Line | `surfaceContainerLowest` |
| Text | Ink | Porcelain | `onBackground`, `onSurface`, `onSecondaryContainer` |
| Secondary text | Slate | Slate Light | `onSurfaceVariant` |
| Primary action, selection | Ink / Porcelain | Porcelain / Ink | `primary` / `onPrimary` |
| Hero card | Ink / Porcelain | Ink Raised, Ink Line / Porcelain | None in light: own token. In dark, `surfaceContainerLow`, as Card |
| Hairline; slider track, sheet handle | Line; Track, Handle | Ink Line | `outlineVariant`; own tokens |
| Control edge | Slate | Slate Light | `outline` |
| Fail | Raspberry Deep, Tint | Raspberry, Shade | `error` and `onErrorContainer`, `errorContainer`; `onError` Porcelain / Ink |
| Pass | Mint Deep, Tint | Mint, Shade | None: own token |
| Microphone open | Beacon | Beacon | **None, ever** |

- **In Beacon, the Bead, tab, pill, strips and Live text do not change with the theme.** They stay Ink. The app under them may not follow the same theme, and the edge rule already handles any background. Cards, sheets and the Just Talk keyboard do follow the theme.
- In the dark theme a hero card is one step lighter than the page. Only its button is Porcelain. Inside a hero card use the dark theme's values in both themes.
- Set every other Material role too, because an unset one brings a library colour with its own hue. `secondary` and `tertiary` repeat `primary`; their containers and `primaryContainer` repeat the tonal control; `inverseSurface` and `inverseOnSurface` repeat `primary` and `onPrimary`; `inversePrimary` is the other theme's `primary`; the fixed roles are Mist with Ink; `surfaceBright` and `surfaceDim` are the app background; `surfaceTint` matches `surface`; `scrim` is Ink.
- Pass the container colour explicitly to stock sheets, cards and the navigation bar. Which role each reads by default is not established.

## 13. The other two skins

Skins dress the Bead and its panels. They do not recolour the app or change the typefaces. The contract, the validator, Beacon's complete file and the colour numbers are in [modes and customisation §13](../product/modes-and-customization.md). Its silhouettes, sizes and meter depths come from here.

| Contract field | Beacon | Tally Light | Blend |
|---|---|---|---|
| Character | A signal light | An instrument panel with readouts | Takes the wallpaper's colour, stays quiet |
| Surface (dark / light) | Ink, both | `#15171A` / `#EEF0F2` | Wallpaper; fallback `#121417` / `#F4F5F7` |
| Microphone open, one value for both themes | Beacon | Green `#3DDC84` | Amber `#F2B134`, never from the wallpaper |
| Ready | Soft square | Arch | Soft square |
| Listening | Scallop, 9 | Dial: scallop, 12 | Scallop, 9 |
| Working / Done | Wavy ring / circle | Wavy ring / circle | Wavy ring / circle |
| Needs you | Soft diamond | Gem | Soft diamond |
| Meter | Edge | Segments along the edge, plus readouts | Ring |
| Motion | Full | Reduced amount: segments switch, almost no overshoot | `spatial.slow`, small |
| Rest size, idle opacity | 56 dp, 100% | 56 dp, 100% | 40 dp, 50% |

- **Meter depth in Beacon's file** is 0.08 to 0.16 of the mean radius: 3.4 ÷ 42 and 6.5 ÷ 41 (§5.1).
- **What no skin changes:** the five looks and their meanings, when the hue turns on and off, Cancel and Done, the 48 dp target, a glyph on every look, and the edge rule, drawn with the skin's own two tones (at least 9:1 apart).
- **Secondary text on a panel** has no role in the skin file. In the other two skins it takes the glyph colour.
- **Tally Light keeps its green, so in that skin a passed check is a neutral mark.** The green is ΔE 3.6 from Mint **[computed]**, and it must mean only "microphone open". The app draws the mark in neutral colours, in both themes, and keeps its icon and word. The same holds for any skin whose microphone-open colour is within ΔE 25 of a pass or fail colour.

**Their own shapes**, on the 100-unit box of §5.1. A look that is not listed uses Beacon's shape.

| Shape | Build geometry |
|---|---|
| **Arch**, Tally Light Ready | 82 wide. A half circle of radius 41 round (50, 47), so its top is at 6, on straight sides down to a flat foot at 93. Foot corners 9. The microphone sits 2 lower than in Beacon. |
| **Dial**, Tally Light Listening | Twelve round lobes that meet in notches: radius 38.3 + 9.3 × \|cos(6 × angle)\|, so 38.3 in the notches and 47.6 on the crests. The shape is still; the lamps show the level. Its face is `#15171A` in both themes, with a hub of the green, radius 28, that holds the microphone. |
| **Lamps**, the Tally Light meter | Twelve strokes on a circle of radius 37.4, one under each lobe: 5.2 thick, round ends, about 15° long. Unlit `#4A4F57`, lit green. They light one by one from the foot, clockwise: 2 at −52 dBFS, 8 at −30, all 12 at −15. |
| **Gem**, Tally Light Needs you | Corners at (30, 6), (70, 6), (96, 36), (96, 46), (59, 96), (41, 96), (4, 46) and (4, 36), each rounded to 5. The exclamation mark sits higher: its stroke runs from 25 to 49, its dot is at 63. |
| **Ring**, the Blend meter | A circle of radius 33, 4 thick, `#121417`, inside the scallop and round the microphone, over a track of the same colour at 20%. It rises from the foot up both sides at once and closes at the top at full level. The scallop itself stays at its silent shape. |
| **At 32 dp and under** | Dial: hub 27, lamps on radius 37.6, 6.4 thick. Ring: radius 26, 7.5 thick, track 22%, and no microphone. |

With these shapes every pair of looks in Tally Light differs by at least 10.9% (the wavy ring against the circle) **[computed]**, so DL-05 passes. Blend has Beacon's silhouettes and its 10.8%.

## 14. For the Android implementer

Compose Material 3 1.5.0 is the base. API names and status are **[source]** (research 10 §B.2–B.5, corrected by its log); colour-role names are from the AndroidX `ColorScheme` source.

1. **Theme.** `MaterialExpressiveTheme(colorScheme, motionScheme, shapes, typography, content)`. Pass all four: its default colours are Material's. Put tokens with no Material role (Beacon, pass, Transcript, Readout, shadows, spacing) in Just Talk's own theme object.
2. **Motion.** `MotionScheme.expressive()` already holds the springs in §8.1; read them through `MaterialTheme.motionScheme` (`spatial.fast` is `fastSpatialSpec()`, `effects.default` is `defaultEffectsSpec()`, and so on). Spatial specs for geometry, effects specs for colour and opacity.
3. **Silhouettes.** Use Just Talk's own geometry from §5.1. `MaterialShapes`, `toShape()` and `toPath()` are still experimental; `RoundedPolygon` and `Morph` come from the separate `androidx.graphics:graphics-shapes` library. Every silhouette is one radius per angle, so blending radii directly is a second route. Which is smoother with the meter running is **[spike]**. Nearest presets, for sketches only: `Cookie4Sided`, `Cookie9Sided`, `Circle`, `Diamond`.
4. **Corner shapes.** The Material scale is 4, 8, 12, 16, 20, 28, 32, 48 and full. Ours maps to `extraSmall` 4, `small` 8, `medium` 12, `large` 14 (overridden), `largeIncreased` 20, `extraLarge` 28, `full`; the two larger slots also take 28.
5. **Type.** Fill all 15 baseline and 15 emphasised styles so no default face appears: `displayLarge` ← Number; `displayMedium`, `displaySmall` ← Display L; `headlineLarge` ← Display M; `headlineMedium`, `headlineSmall`, `titleLarge` ← Title; `titleMedium` ← Row title; `titleSmall`, `labelLarge` ← Action; `bodyLarge`, `bodyMedium` ← Body; `bodySmall` ← Small; `labelMedium`, `labelSmall` ← Tiny. The emphasised set repeats these, with body styles at 600. Large buttons set Row title themselves. Heading, Transcript and Readout stay outside, so no stock component can pick up the face reserved for your words.
6. **Stock or custom.** Stock, restyled: buttons, switch, slider, navigation, sheets; `ButtonGroup` with `ToggleButton` for segments; `LinearWavyProgressIndicator` for downloads, in Ink. Custom: everything in §10.4. Do not use `LoadingIndicator` (experimental, and a sixth shape).
7. **Elevation.** Zero tonal and shadow elevation on every stock component in the app.
8. **System surfaces.** The tile, notifications and live update are drawn by Android; supply monochrome icons and words. Widgets are vector and text only.
9. **Order.** M1a needs the theme in Light and Dark, §10.3 and the five looks, for the Just Talk keyboard, the capture screen and the practice box. M1b adds §10.4 and the edge rule, except the parts whose features arrive in M2: Mode chip, sending pip, learning mark and dot, rule offers, Live text over other apps, the Mode and language sheet, the slow-engine strip, Original on the Undo strip, and the Ready to insert, Edit, Ask and full Fix cards. In M1b, More on the Undo strip opens a card with Original, Copy and the struck-through words; Try another Mode and the full Fix card join it in M2. M2 adds the rest, and Tally Light and Blend.

## 15. Checks and spikes

### 15.1 Checks

Labels are for tests; they are not feature IDs.

| # | Check |
|---|---|
| DL-01 | The build recomputes §3.2 from `tokens.json`. Any text pair below 4.5:1, or not listed there or in §11, fails. |
| DL-02 | Each look at 28, 56 and 96 dp, at 20% and 100% idle opacity, over flat backgrounds of luminance 0, 0.05, 0.1, 0.2, 0.5 and 1: one edge tone has at least 3:1 against the background. |
| DL-03 | In golden images of every state with the microphone closed, no pixel is within ΔE 10 of the skin's microphone-open colour. |
| DL-04 | Frame capture: the hue is present in the first display frame after the microphone opens and absent in the first after it closes. The timer and the word "Listening" appear only after the first audio frame. |
| DL-05 | Every pair of silhouettes in a skin differs by at least 10% (§5.1), the listening shape taken at silence. |
| DL-06 | Shown the five looks in greyscale, without words, five of five people sort them correctly after one introduction; the same with motion off. |
| DL-07 | No text under 12 sp. No face outside the four wherever they cover the script. Transcript appears only on the left column of §4.3. |
| DL-08 | Every touch target is at least 48 × 48 dp, at every Bead size and when the Bead has shrunk, and the gaps between targets follow §10.2. |
| DL-09 | At 200% font size nothing is cut on any screen or panel. |
| DL-10 | With animations off, Listening still shows hue, size step, timer and a level. |
| DL-11 | No Mint or Raspberry on any overlay, tile, widget or notification, or on the Just Talk keyboard. |
| DL-12 | The Listening Bead is its full resting size times the skin's listening scale (Beacon 1.36), to the nearest dp, and at least 12 dp larger, in an app, on the Just Talk keyboard, on the capture screen and in the practice box, also when it starts shrunk or as the tab. Hands-free over an app, the pill is the size step, and its scallop is at least 48 and carries the microphone. |

### 15.2 Spikes this document needs

Those marked **[spike]** above, plus three: the drawing cost of the morph with the meter running on the mid-range phone; script coverage of the four families; legibility of the double ring at 28 dp on real displays.

### 15.3 Where the canvas needs to catch up

Not drawn yet:

- **On the Bead:** the "Starting…" label, the shrunk Bead, the learning mark, the waiting-word dot and the reduced-motion ring.
- **Panels:** the No words found and Nothing left to insert strips, the strips "You are in a call" and "Copied" (text sent elsewhere), the offer after a drag, Original on the Undo strip, and the cards "Dictate here?", "Insert here?", "Is this your own screen?" and Ask.
- **Screens:** the choice "Where should the Bead show?" under the practice box, the page that says what the Just Talk keyboard reads, the capture screen from Home or after a refused microphone, any right-to-left screen, any screen at 200% text except LargeText, and every dark screen except HomeDark, HistoryDark and BeadKeptDark.

## 16. Open questions for the brief

None at revision 4.
