# 12 — Addendum: Android-only pass over the open 7,007-review dataset

Research date: 2026-12-23 (finished 2026-12-24 UTC). Follow-up to reports [01](01-wispr-flow-android.md), [03](03-complaints-general.md), [04](04-complaints-android.md), [05](05-wispr-internals.md) and [07](07-commercial-competitors.md).
Reports 01, 04, 05 and 07 first treated the review dashboard at `wispr-reviews-site.vercel.app` as anonymous and unverifiable. It is the front end of a public GitHub repository that holds every review's text. Of the earlier reports only 03 queried it; addendum [13](13-addendum-wispr-android-parity-reconcile.md) searched it by keyword for feature parity. This addendum reads the repository's method files, then rebuilds the Android complaint ledger from the 4,119 Android rows. Complaints are users' reports, not verified faults.

## 0. How to read this

**Evidence tags**

- **[primary]** — the file was read, or the number computed, directly. For the dataset this means: the repository was cloned at commit `d858bb9` (2026-10-22), its method files were read in full, and every count below was computed from [`data/annotated_reviews.csv`][csv]. The repository's pipeline was not executed.
- **[search-extract]** — seen only as a web-search result summary. Wispr's help centre, Google Play, press and vendor sites could not be opened directly.
- **[inference]** — my conclusion from the evidence.

**Three kinds of count appear, and they are not equally solid.**

| Kind | How it was made | Trust |
|---|---|---|
| **Label count** | Filter on the dataset's LLM-assigned `labels` and `categories` columns | As good as the labels (section 2.2). Exact as arithmetic |
| **Hand count** | Every review in a group was read and coded (setup 154, bubble 264, login 116, battery 48, banking 63, feature requests 269, plus smaller groups) | One coder, one pass. Treat as ±10% |
| **Pattern count** | A regular expression over the review text and its English translation | Approximate. Marked "≈" and only used where the matches were read |

**Quotes** are verbatim from the `review_text` field. Each carries the first eight characters of the review's ID after `play_` (unique across the Android rows), the UTC date, stars, the reviewer's app version where recorded, and helpful votes (👍). Quotes marked *(LLM translation from xx)* come from the dataset's `english_translation` column, which the labelling model wrote; the original is in another language. A quote is one user's claim.

**Scope.** Android rows only (`platform = android`), 2026-02-19 → 2026-10-11. Nothing after 11 October 2026 is in the data, so versions 2.7 and later are invisible here. Nothing was verified on a device.

**Other sources.** Search-engine extracts (19 searches), plus direct GitHub reads of the repository's method files, one open-source pull request and three AOSP source files. The parity table in addendum 13 is not repeated here.

## 1. Bottom line

1. **The source is open and checkable.** The dashboard is built from [github.com/abhinavgupta0809/wispr-reviews][repo]: 7,007 public store reviews (4,119 Google Play, 2,888 App Store), each with its text, date, stars, app version, helpful votes and LLM labels. The earlier description ("anonymous, no method, no review text") was wrong. [primary]
2. **Its limits are real but different from the ones the reports assumed.** Labels were written by an LLM and checked against only 120 hand-labelled rows. Category agreement was 50% for "Reliability & Bugs" and untested for "Setup & Permissions" and "Battery & Performance". Play was scraped through the US endpoint only. Star averages swing by more than a full star between weeks, in step with surges in volume. [primary]; the cause of the surges is not known
3. **Report 04's headline numbers are both-platform counts with category-wide star averages attached.** Android-only values are lower in count and lower in stars for every funnel issue: setup 154 complaints at 1.70★ (04 says 168 at 2.26★), sign-in 116 at 1.41★, privacy 147 at 1.86★. [primary]
4. **Three of report 04's rows are wrong in substance.**
   - Row 10 (banking) describes Wispr hiding its bubble. Zero reviews complain about that. 45 say **the bank or payment app refuses to run, or shows a security warning, while Flow's accessibility service or overlay is on**. [primary, hand count]
   - Battery drain is "not substantiated" in 04. There are 44 Android complaints: about 26 on battery, 5 on heat, about 16 on a slower keyboard or phone. [primary, hand count]
   - Transcription accuracy is not a row in 04 at all. It is the second-largest complaint category on Android (296 reviews) and the largest non-price category in September 2026. [primary, label count]
5. **Before a first dictation, 406 Android reviewers were already complaining** about sign-in, setup or permissions-and-privacy, at a mean of 1.66★; 322 of them gave one or two stars. This is the clearest opening for a better design. [primary]
6. **The single most common concrete setup failure is the overlay-permission step with no way forward** (26 of 154), then the practice-dictation step (23), then permissions that switch themselves off after setup (22). The "shortcut toggle" trap the reports dwell on accounts for 2–3. [primary, hand count]
7. **A real keyboard is the top feature request.** 60 Android reviews ask for a keyboard, a microphone inside their existing keyboard, or to become the system voice input. Seven reviewers say the opposite: they like not having to switch keyboards. Build both paths. [primary, hand count]
8. **After the free cap arrived on about 21 September 2026, price became the main complaint.** In the 21 days after, 170 of 792 Android reviews (21%) complained about the price or the limit or asked for a change to them, against 64 of 3,327 (1.9%) before. The mean fell from 4.43★ in the three weeks before to 3.82★. The price users name as fair clusters at about US$5 a month; 16 reviews ask for a one-time purchase or cite a rival that has one. [primary]
9. **The most-upvoted Android review (👍107) is about lost dictations, not about any single bug:** "minutes of dictation can simply vanish because nothing is cached locally." Offline mode is asked for by only about 20 reviewers, but "never lose what I said" is the top-voted demand in the corpus. [primary]

## 2. The source, verified

### 2.1 What it is

- Repository: [abhinavgupta0809/wispr-reviews][repo], "Independent analysis of 7,007 public app store reviews of Wispr Flow. Not affiliated with Wispr." Five commits, 2026-10-12 → 2026-10-22. [primary] [repo]
- As far as the repository shows, the work is independent of Wispr and of any competitor. [primary]
- Contents read in full: [README][readme], [docs/TAXONOMY.md][taxonomy], [docs/annotation_prompt.md][prompt], [docs/handover/02-eval.md][eval], [data/volume_report.md][volume], [analysis/insights.json][insights]. Analysis file: [data/annotated_reviews.csv][csv], 7,007 rows, 26 columns (`review_id`, `platform`, `country`, `store_lang`, `timestamp`, `date_utc`, `rating`, `title`, `review_text`, `app_version`, `thumbs_up`, `has_dev_reply`, `labels`, `categories`, `sentiment_rating`, `language`, `needs_translation`, `english_translation`, `topic`, `competitors`, `regression_claim`, `rating_mismatch`, `is_low_signal`, `is_duplicate_text`, `is_truncated`, `annotation_error`). [primary]
- Run time of the scrape: 2026-10-12T21:31:07Z. Android dates run 2026-02-19 → 2026-10-11; iOS 2025-05-23 → 2026-10-11. [primary] [volume]

### 2.2 Method limits

| Limit | What the files say | Consequence for this addendum | Tag |
|---|---|---|---|
| LLM labels | Each review gets 1–2 of six labels (Specific Praise, Specific Complaint, Feature Request, Generic Good, Generic Bad, Nonsense; the first is primary) and 0–2 of 22 categories, assigned by an LLM from a fixed prompt | Counts by category are model judgements | [primary] [taxonomy], [prompt] |
| Small gold set | 120 hand-labelled rows. Primary label 113/120 = 94.17%. Primary category 83/92 = 90.22%. Low-signal flag 24/28 = 85.71%. Sentiment within one point 100% | The 94% figure is for the six labels, not for categories | [primary] [eval] |
| Weak or untested categories | Per-category agreement: Reliability & Bugs 9/18 = 50%; Desktop & Platform Parity 2/9; Pricing & Value 2/5; Language Support 3/6; Floating Bubble 5/7; Login 4/4; Privacy 3/3. **Setup & Permissions and Battery & Performance had no gold rows** | "Reliability & Bugs" is a wide bucket; setup and battery counts were therefore re-read by hand here | [primary] [eval] |
| US Play endpoint | `PLAY_COUNTRY = "us"` is fixed; 36 language streams were requested from it. Android `country` is empty; `store_lang` is the first stream that returned the review | Reviews Play serves only to other countries may be missing. Regional patterns cannot be measured | [primary] [config], [readme] |
| Six languages omitted | Urdu, Bengali, Tamil, Marathi, Malay and Telugu: "Play returned zero Wispr Flow reviews for" them on 2026-10-12 "and the pinned scraper library raises on a fully empty stream" | South Asian language complaints are under-represented except where written in English or Hindi | [primary] [config] |
| Not the whole store | "Daily true counts describe the retrieved corpus, not all reviews on the stores." Play listing snapshots in December 2026 show about 22.6K ratings at 4.6–4.7★ | 4,119 text reviews at 3.77★ are the self-selected, written subset. Star means here are not store ratings | [primary] [readme]; listing figures [search-extract] [Play], [IndieTower] |
| 500-character cut | `is_truncated` marks Android text of 500 characters. The longest Android review is exactly 500 characters and 22 rows sit at that length; iOS rows run to 2,696 | Long Android reviews lose their ending. I found no Google statement of the limit | [primary]; limit origin unresolved |
| Identity and replies dropped | Reviewer names and developer reply text are not stored; only a `has_dev_reply` flag | Cannot read Wispr's answers. 394 Android reviews have a reply (12.5% of complaint reviews) | [primary] |
| Scraper behaviour | The pinned library is `google-play-scraper` 1.2.7. Its README says `lang` and `country` default to `en` and `us`, and that Play serves at most 200 reviews per page; it does not say which language and country combinations return reviews | Coverage by language cannot be proven complete from the library's documentation | [primary] [gps] |
| Short reviews | 26.6% of Android reviews are 40 characters or fewer; 1,238 are flagged low-signal | About a third of rows carry no usable detail | [primary] |
| Blank versions | 541 Android rows have no `app_version`; they average 2.62★ and 55% are 1–2★ | People who never got the app working are over-represented among blank-version rows. Version tables understate early-funnel failures | [primary]; reading [inference] |

### 2.3 Launch date: 13 or 23 February 2026?

- The README and `pipeline/config.py` both say "Android launched Feb 13, 2026" and give no source. [primary] [readme], [config]
- The repository's own data contradicts a 13 February public launch: the earliest Android review is 2026-02-19 on build **0.9.5**; there are five Android reviews before 23 February; then 48 on 23 February and 70 on 24 February. Version 1.0.0 first appears on 23 February. [primary] [csv], [volume]
- A store-listing tracker dates the Google Play listing to 13 February 2026 and notes that Play dates an app per country. TechCrunch dated the launch 23 February 2026. [search-extract] [IndieTower], [TechCrunch]
- **Resolution:** 13 February is the date the Play listing was created (the "Released on" date). A 0.9.x pre-release was installable and reviewable from at least 19 February. The public launch, with 1.0.0, was 23 February. Reports that date the launch 23 February are right; the dataset's "Feb 13" is the listing date. [inference from the three items above]

### 2.4 Reconciling the dashboard numbers the reports quote

All of these were re-computed. [primary]

| Figure as quoted in 01/04/05/07 | What it actually is | Android-only value |
|---|---|---|
| 592 reliability complaints "at 2.51★" | Reviews on **both platforms** whose **primary** label is Specific Complaint and which carry the category. 2.51★ is the mean of *every* review in the category, praise included | 481 by the same rule; 512 with the complaint label in either position, at **2.39★** |
| "81% on Android" | 481 of 592 | — |
| 240 bubble complaints "at 2.84★" | Same rule | 239; 253 either position, at 2.63★ |
| 83 "disappears", 53 "banking" | Pattern matches inside the bubble category | 83 and 51. Hand count: 93–96 and 45 (sections 5.2, 5.10) |
| 168 setup complaints "at 2.26★" | Same rule, both platforms | 150; 154 either position, at **1.70★** |
| 191 privacy complaints "at 1.94★" and "196 naming access" | 191 is the primary-label rule; 196 is the either-position rule. Same theme, two counting rules | 143 and 147, at 1.86★ |
| 138 login complaints "at 1.46★" | Same rule | 116, at **1.41★** |
| Pricing 331 reviews / 209 complaints; Free Word Limit 127 | Both platforms | 221 reviews / 157 complaints at 2.39★; 107 reviews / 101 complaints at 2.24★ |
| 47 word-limit reviews in the week of 21 September; price reviews "to 78" | Every review in the category that week, whatever its label | All 47 are Android (46 carry the complaint label). Pricing: 77 Android reviews, 71 complaints |
| 34 say the limit came "without warning" | Pattern match | 32 on Android, 30 of them after 21 September |
| 211 feature requests (3%) | Both platforms, primary label only | 149 primary; **269** with the label in either position (6.5% of Android reviews) |
| 89 want a keyboard | Feature Request label plus either of two categories; not a keyword match | 66 by that rule; 60 by hand count (section 6) |
| Android 3.77★ vs iPhone 4.42★ | Means of retrieved text reviews | 3.769 and 4.421 |
| "A category row with a negative count" (04's doubt) | A review can hold two labels, so label counts within a category can exceed the review count; any remainder computed by subtraction can go negative | Arithmetic artefact, not corrupt data [inference] |

## 3. Android overview

### 3.1 Size and stars

- 4,119 reviews. Mean 3.769★. 1★ 777, 2★ 315, 3★ 311, 4★ 394, 5★ 2,322. [primary]
- 434 of the 2,716 four- and five-star reviews still carry a Specific Complaint label. Complaints are not confined to low ratings. [primary]
- Review language (LLM-detected): English 3,397, Spanish 95, German 88, French 79, Portuguese 68, Russian 62, Hindi including romanised 53, Polish 42, Italian 38, Dutch 28, Czech 22, Arabic 19. [primary]

### 3.2 By label

| Label | As primary label | Share | Mean★ | In either position | Mean★ |
|---|---|---|---|---|---|
| Specific Complaint | 1,549 | 37.6% | 2.28 | 1,649 | 2.40 |
| Specific Praise | 1,183 | 28.7% | 4.93 | 1,355 | 4.76 |
| Generic Good | 1,069 | 26.0% | 4.91 | 1,478 | — |
| Feature Request | 149 | 3.6% | 3.97 | 269 | 3.77 |
| Generic Bad | 137 | 3.3% | 1.42 | 138 | — |
| Nonsense | 32 | 0.8% | — | — | — |

All rows [primary].

### 3.3 By category (complaint reviews, either label position)

"👍" is the sum of helpful votes on those complaint reviews; "share of 👍" is against all 3,229 helpful votes on Android complaint reviews.

| Category | All reviews | Mean★ (all) | Complaints | Mean★ (complaints) | 1–2★ | 👍 | Share of 👍 | 👍 per review |
|---|---|---|---|---|---|---|---|---|
| Reliability & Bugs | 542 | 2.53 | 512 | 2.39 | 297 | 1,224 | 37.9% | 2.39 |
| Transcription Accuracy | 707 | 4.09 | 296 | 2.89 | 123 | 535 | 16.6% | 1.81 |
| Floating Bubble & Overlay | 282 | 2.84 | 253 | 2.63 | 118 | 673 | 20.8% | 2.66 |
| Pricing & Value | 221 | 3.12 | 157 | 2.39 | 89 | 204 | 6.3% | 1.30 |
| Setup & Permissions | 158 | 1.78 | 154 | 1.70 | 122 | 276 | 8.5% | 1.79 |
| Privacy & Security | 152 | 1.97 | 147 | 1.86 | 108 | 305 | 9.4% | 2.07 |
| Language Support | 243 | 3.60 | 133 | 2.62 | 67 | 224 | 6.9% | 1.68 |
| Login & Account | 116 | 1.41 | 116 | 1.41 | 100 | 332 | 10.3% | 2.86 |
| Free Word Limit | 107 | 2.31 | 101 | 2.24 | 65 | 170 | 5.3% | 1.68 |
| Desktop & Platform Parity | 167 | — | 81 | 2.83 | 39 | 269 | 8.3% | 3.32 |
| AI Editing & Formatting | 317 | 4.55 | 73 | 3.48 | 18 | 172 | 5.3% | 2.36 |
| UI / UX | 169 | — | 59 | 2.81 | 29 | 107 | 3.3% | 1.81 |
| Battery & Performance | 48 | 2.90 | 44 | 2.73 | 25 | 99 | 3.1% | 2.25 |
| Keyboard & App Switching | 59 | — | 42 | 2.48 | 23 | 137 | 4.2% | 3.26 |
| Speed | 100 | — | 40 | 2.83 | 23 | 70 | 2.2% | 1.75 |
| Notes & History | 56 | — | 32 | 2.69 | 16 | 67 | 2.1% | 2.09 |
| Ads & Marketing | 37 | — | 28 | 1.50 | 25 | 83 | 2.6% | 2.96 |
| Billing & Subscription | 26 | 1.81 | 26 | 1.81 | 20 | 46 | 1.4% | 1.77 |
| Customer Support | 33 | — | 19 | 2.11 | 14 | 28 | 0.9% | 1.47 |

All rows [primary]. A review can sit in two categories, so columns do not sum to totals.

Praise for comparison: accuracy 514 reviews (4.73★), time saved 364, AI editing 265, ease and speed 165, multilingual 122, better than the phone's built-in dictation 106, health or accessibility 53. [primary]

### 3.4 By month

| Month | Reviews | Mean★ | 1–2★ | Reliability | Accuracy | Bubble | Setup | Privacy | Login | Word limit | Pricing | Language | Battery |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Feb (19th on) | 223 | 3.35 | 37.2% | 31 | 8 | 14 | 17 | 10 | 30 | 0 | 3 | 8 | 5 |
| Mar | 528 | 3.20 | 40.0% | 121 | 42 | 58 | 26 | 28 | 29 | 0 | 5 | 21 | 12 |
| Apr | 584 | 3.79 | 25.7% | 92 | 34 | 57 | 20 | 26 | 8 | 2 | 6 | 12 | 6 |
| May | 320 | 3.68 | 28.1% | 42 | 32 | 26 | 14 | 14 | 12 | 0 | 8 | 10 | 5 |
| Jun | 245 | 3.27 | 39.6% | 45 | 25 | 22 | 21 | 9 | 14 | 1 | 4 | 8 | 3 |
| Jul | 265 | 3.37 | 35.5% | 32 | 34 | 20 | 15 | 14 | 8 | 2 | 3 | 13 | 2 |
| Aug | 616 | 4.17 | 17.0% | 63 | 41 | 28 | 17 | 18 | 4 | 1 | 8 | 20 | 5 |
| Sep | 975 | 4.14 | 17.8% | 69 | 61 | 23 | 18 | 16 | 5 | 62 | 88 | 34 | 4 |
| Oct (to 11th) | 363 | 3.86 | 24.2% | 17 | 19 | 5 | 6 | 12 | 6 | 33 | 32 | 7 | 2 |

Complaint-review counts per category. All rows [primary].

**Weekly pattern.** Most weeks run at 3.1–3.6★ with 30–45% of reviews at one or two stars and 40–140 reviews (the three weeks after the April surge sit at 3.8–3.95★). Six weeks differ: 20 April (254 reviews, 4.34★) and the five weeks from 17 August to 14 September (173–218 reviews a week, 4.26–4.53★, 7–15% low). Volume and stars rise together. [primary]

- The cause is not known. Wispr documents an in-app rating prompt on Android, and prompts of that kind can raise volume and stars together, but its rollout dates were not found. [search-extract] [D-Review]; link [inference]
- Consequence: **mean stars by month or version are not a safe measure of quality.** Use complaint counts and per-100-review rates instead. [inference]
- Worst week: 3 August 2026, 68 reviews at 2.75★, 21 reliability complaints. This matches the multi-day Android dictation incident in report 04 row 20. Two reviewers name it: "second day in a row where it fails to transcribe because of server issues after a long capture" (`38fdcf18`, 2026-08-03, 1★, v2.1.5). [primary]

### 3.5 Before and after the free cap (cut at 2026-09-21)

| Window | Days | Reviews | Mean★ | 1–2★ |
|---|---|---|---|---|
| All earlier (19 Feb → 20 Sep) | 214 | 3,327 | 3.758 | 26.7% |
| Three weeks before (31 Aug → 20 Sep) | 21 | 566 | **4.428** | 10.2% |
| After (21 Sep → 11 Oct) | 21 | 792 | **3.817** | 25.9% |

Complaint reviews per 100 reviews:

| Category | All earlier | Three weeks before | After |
|---|---|---|---|
| Free Word Limit | 0.2 | 0.2 | **11.9** |
| Pricing & Value | 1.2 | 0.9 | **14.6** |
| Reliability & Bugs | 13.9 | 6.7 | 6.1 |
| Transcription Accuracy | 7.6 | 6.9 | 5.3 |
| Floating Bubble | 7.3 | 3.7 | 1.1 |
| Setup & Permissions | 4.3 | 2.1 | 1.5 |
| Privacy & Security | 3.9 | 1.9 | 2.3 |
| Login & Account | 3.2 | 0.5 | 1.0 |
| Language Support | 3.5 | 4.2 | 2.3 |
| Battery & Performance | 1.2 | 0.7 | 0.4 |

All rows [primary].

- The fair comparison is the three weeks before against the three weeks after: 4.43★ → 3.82★, and one- and two-star reviews from 10% to 26%. Comparing against the whole earlier period (3.76★) hides the drop. [primary]
- Daily: 20 September 4.31★ with no word-limit or pricing complaints; 21 September 4.21★ with 2 and 3; 22 September 3.67★ with 9 word-limit and 14 pricing complaints; 23 September 3.57★ with 11 and 15. The change reached users on 21–22 September. [primary]
- 170 of the 792 post-cap reviews (21%) complain about the limit or the price or ask for a change to them, against 64 of 3,327 before (1.9%). Counting complaint labels only: 162 (20.5%) against 46 (1.4%). [primary]
- Other complaint rates fall after the cap. Part of that is dilution by price reviews and the earlier surge; part may be real fixes in 2.x. Three weeks of data cannot separate them. [inference]
- No announcement of the cap or its date was found in any search; current help pages state 1,000 words a week on Android with a hard stop at 1,500. [search-extract] [D-FreeTier], [D-Plans]

### 3.6 By app version

| Version (as reported by reviewers) | Reviews | Mean★ | 1–2★ | Largest complaint categories |
|---|---|---|---|---|
| 0.9.5 | 3 | 5.00 | 0% | — (19–21 Feb, pre-release) |
| 1.0.0 | 207 | 3.38 | 36% | Reliability 31, Login 30, Setup 15, Bubble 13 |
| 1.0.4 | 161 | 3.23 | 40% | Reliability 36, Bubble 20, Accuracy 16 |
| 1.3.2 | 66 | 3.38 | 33% | Reliability 14, Bubble 8 |
| 1.4.1 | 74 | 3.51 | 36% | Reliability 21, Bubble 12 |
| 1.6.2 | 23 | 2.65 | 61% | Reliability 5 |
| 1.6.3 | 77 | 3.39 | 36% | Reliability 19, Bubble 12 |
| 1.7.1 / 1.7.3 | 70 / 146 | 4.33 / 4.60 | 11% / 5% | Accuracy 15 on 1.7.3 (20 April surge week) |
| 1.9.1 | 185 | 3.63 | 30% | Reliability 24, Accuracy 21, Bubble 13 |
| 2.0.1 / 2.0.9 | 91 / 112 | 3.34 / 3.74 | 37% / 25% | Reliability 20 and 12; Bubble 11 and 12 |
| 2.1.3 / 2.1.5 / 2.1.7 | 110 / 79 / 102 | 3.53 / 3.33 / 3.82 | 34% / 38% / 25% | Accuracy 21 on 2.1.3; Reliability 23 on 2.1.5 (August incident) |
| 2.2.0 / 2.2.4 | 114 / 302 | 4.58 / 4.60 | 9% / 6% | Accuracy 20 on 2.2.4 (August–September surge) |
| 2.3.1 / 2.4.1 | 266 / 186 | 4.48 / 4.51 | 10% / 9% | Accuracy 24 and Reliability 19 on 2.3.1 |
| 2.5.2 | 410 | 4.06 | 19% | Pricing 58, Word limit 37, Reliability 28 |
| 2.6.2 | 326 | 4.04 | 21% | Word limit 31, Pricing 28 |
| (blank) | 541 | 2.62 | 55% | Reliability 89, Privacy 66, Bubble 50, Accuracy 44, Setup 37 |

All rows [primary]. By major.minor: 1.0 386 reviews at 3.33★; 1.6 172 at 3.30★; 1.7 216 at 4.51★; 2.0 251 at 3.55★; 2.1 291 at 3.58★; 2.2 416 at 4.60★; 2.5 410 at 4.06★; 2.6 326 at 4.04★. The version is the reviewer's installed build at review time, not the build that caused the problem.

## 4. Re-ranked Android complaint ledger

Ordering rule: number of Android complaint reviews first; then mean stars and helpful votes; funnel position breaks ties (a failure before first use outranks one after). "04 row" is the rank in report 04. Rates are complaint reviews per 100 reviews before → after 21 September.

| New rank | Issue | Android evidence | Mean★ | 👍 | Per 100: before → after | 04 row | Basis |
|---|---|---|---|---|---|---|---|
| 1 | **Dictation ends and the words are lost or do not land** (nothing comes back, copied to clipboard instead, long dictation vanishes) | 512 reliability complaints; inside them 77 "nothing came back", 70 "not pasted / clipboard" (134 together), ≈21 "long dictation lost", 106 "it used to work" | 2.39 | 1,224 | 13.9 → 6.1 | 1 | Label + pattern + hand |
| 2 | **Stopped before the first dictation: setup and permissions** | 154 complaints. By step: overlay step stuck 26, practice step stuck 23, permissions revoked after setup 22, too long or confusing 33, stuck (step unknown) 15 | 1.70 | 276 | 4.3 → 1.5 | 4 | Hand |
| 3 | **Stopped before the first dictation: sign-in** | 116 complaints, 100 at 1–2★. Google sign-in named in 40; browser hand-off loop 24; email or code fails 23 | **1.41** | 332 | 3.2 → 1.0 | 9 | Hand + pattern |
| 4 | **Wrong words: accuracy, dropped first words, invented text, quality decline** | 296 accuracy complaints; first words dropped ≈14; invented or added words 24; "got worse" claims 251 across all categories | 2.89 | 535 | 7.6 → 5.3 | *(absent)* | Label + hand |
| 5 | **Bubble disappears or the service dies** | 93–96 of 264 bubble reviews; plus 22 in setup (permissions switch off) | 2.59 | — | 2.4 → 0.3 (pattern) | 2 | Hand |
| 6 | **Privacy and trust in the accessibility permission** | 147 complaints; about a third name accessibility or screen reading; 29 refused or uninstalled before use | 1.86 | 305 | 3.9 → 2.3 | 5 | Label + pattern |
| 7 | **Price and the surprise cap** | 157 pricing + 101 word-limit complaints (208 distinct; 234 with requests); 32 "no warning" | 2.39 / 2.24 | 204 / 170 | 1.4 → 20.5 (either category) | 6 | Label + pattern |
| 8 | **Language handling** (wrong language, mixed speech, Indian languages, no romanised output) | 133 complaints, 161 with requests; wrong language 36–51; Hindi/Hinglish 31; other Indian languages 34 | 2.62 | 224 | 4.2 → 2.5 | 15 | Label + pattern |
| 9 | **Bubble in the way, no per-app control, no fixed position** | 51–54 of 264 bubble reviews; 10 ask for per-app control | 2.69 | 205 | — | 7 | Hand |
| 10 | **Banks and payment apps refuse to run while Flow is enabled** | 45 reviews (51 by the dataset's pattern); 4 more name other blocked apps | 2.80–3.07 | 142 | 1.4 → 0.4 | 10 (misread) | Hand |
| 11 | **No keyboard; one trigger only** | 60 reviews ask for a keyboard or keyboard microphone; 5 hands-free; 2–4 hardware keyboard; 1 power button | 3.44 (requests) | 177 | 1.7 → 1.0 | 12 | Hand |
| 12 | **Missing desktop features on Android** | 81 parity complaints, but most are "desktop works, Android does not". Named features: dictionary 26, styles 20, history or audio retrieval 15, snippets 9, Notetaker 8 | 2.83 | 269 | 2.2 → 0.1 | 11 | Label + pattern |
| 13 | **Battery, heat, slower keyboard or phone** | 44 complaints: ≈26 battery, 5 heat, ≈16 slowdown | 2.73 | 99 | 1.2 → 0.4 | *(called unsubstantiated)* | Hand |
| 14 | **Permanent notifications** | ≈34 reviews: system "displaying over other apps" notice 17, app's own persistent notifications 16, accessibility notice 3; 5 say they uninstalled over it | ≈3.0 | — | — | 8 | Hand |
| 15 | **Advertising expectations; billing** | Ads & Marketing 28 at 1.50★; Billing & Subscription 26 at 1.81★ | 1.50 / 1.81 | 83 / 46 | 0.5 → 1.3; 0.6 → 0.8 | *(absent)* | Label |
| 16 | **No offline mode; weak-signal failure** | ≈20 reviews | ≈3.0 | — | — | 3 | Hand |
| 17 | **Over-editing, forced formatting** | 19 over-editing complaints at 3.37★; 73 editing complaints in all | 3.37 | 62 | 0.5 → 0.1 | 14 | Label + pattern |
| 18 | **Device and form-factor gaps** | Chromebook 14 mentions (12 complaints); tablets ≈10 real complaints; DeX 3; hardware keyboard 4; "not compatible" 5; older Android 2 | — | — | — | 13 | Pattern + hand |
| 19 | **Customer support** | 19 complaints | 2.11 | 28 | — | *(absent)* | Label |
| 20 | **Five-minute cap** | ≈9 explicit | — | — | — | 16 | Hand |
| 21 | **Microphone, Bluetooth, media** | Bluetooth mic 2; pause media 5; breaks calls 1; background noise 8 | — | — | — | 17 | Hand |
| 22 | **Work profiles** | 2 (plus 1 GrapheneOS profile) | 1.0 | — | — | 19 | Hand |
| 23 | **Assistive technology conflicts** | 1 (TalkBack trap during setup); assistive users otherwise praise the app (53 praise reviews) | — | — | — | 18 | Hand |
| 24 | **Fake apps; outages** | 2 mention look-alikes; the 3 August week is the worst in the data | — | — | — | 20 | Hand |

All rows [primary] for the counts; the ordering is [inference].

**Caveat on rank 1.** "Reliability & Bugs" had 50% category agreement on the gold set. The sub-counts are safer than the 512 total. [primary] [eval]

## 5. Report 04's twenty issues against the reviews

Each block gives the Android count and a few short quotes. Quotes are [primary] excerpts: the words are verbatim, cuts inside a quote are marked […], and LLM translations are labelled.

### 5.1 Row 1 — Text does not land

**Count.** 512 reliability complaints (2.39★). Sub-counts by the dataset's own patterns: "nothing came back / failed to transcribe" 77 (2.13★, 👍334); "not pasted / clipboard" 70 (2.84★, 👍312); 134 distinct between them. Monthly: March 46, April 23, then 6–19 a month to September, none in the first 11 days of October. Hand-read sub-patterns: works on the first message in a chat then fails until the user leaves and re-enters the chat (8 WhatsApp reviews); duplicated text (2); "Message" inserted as the first word (4, section 9). [primary]

- "minutes of dictation can simply vanish because nothing is cached locally. […] you risk total data loss during any glitch." (`b4e8509a`, 2026-02-27, 1★, v1.0.0, 👍107 — the most-upvoted Android review in the corpus)
- "Clicking checkmark only works on first message. All others take in the recording but don't paste the transcription." (`fea6b42e`, 2026-02-27, 1★, v1.0.0, 👍40)
- On WhatsApp: "I have to close that app and open it again for Wispr to work again." (`ebb3c9c9`, 2026-03-10, 2★, v1.0.4, 👍26)
- "Instead of just quickly inserting your text, it just sends it over to the clipboard […] It doesn't do it pretty frequently too." (`5d1eff7a`, 2026-09-12, 3★, v2.3.1, 👍16). The last sentence is ambiguous and may mean that insertion often fails.
- "90% of my messages copy to the clipboard and then I have to paste them to the message box" (`d8e8719b`, 2026-09-22, 1★, v2.3.1, 👍11)

Counter-signal: "I have never 'lost' a dictation even when it fails (which is usually due to data connection issues)" (`faeb0ba0`, 2026-09-07, 5★, v2.3.1, 👍9). The in-app history with a retry is valued where it works.

### 5.2 Row 2 — Bubble disappears, service killed, accessibility revoked

**Count.** 93 of the 264 bubble reviews (complaints and requests) have "it disappears, will not appear or stops" as their main point, 96 mention it (2.59★). Peak April (29), still 8 in September. A further 13–14 say it never appears in one specific app or context (section 9). In the setup category, 22 more say permissions switch themselves off after setup. Among negative Android reviews, 34 mention reinstalling and 27 mention rebooting the phone. Devices named: Xiaomi, OnePlus 13, Honor 600, Honor (unspecified), vivo X300 Ultra, Motorola, Galaxy Z Fold 7, POCO F5, Redmi Note 13 Pro. [primary, hand count]

- "The popup bubble has completely disappeared and no way to get it back in the app or setting. Unfortunately became unusable." (`94792460`, 2026-04-04, 4★)
- "the icon that you tap to speak disappears, but it's still on the screen in invisible mode." (`491df1fd`, 2026-03-30, 3★)
- "The floating icon disappears whenever Wispr Flow gets an update on the Play Store" (`2384d7d7`, 2026-04-08, 2★, 👍10)
- On an Honor 600: "every couple of days I have to uninstall and reinstall the app to get everything working correctly." (`8a967997`, 2026-08-10, 3★, v2.1.7)
- "after 7 days every week I manually have to give it Accessibility permission" (`d97dc726`, 2026-05-08, 1★, v1.9.0)

Further variants worth designing against: "When I close this app from Recent Apps, the bubble will automatically disappear" (`deafb944`, 2026-08-29, 3★, v2.2.4); "it keeps saying "This service is malfunctioning."" on OriginOS 6 (`a605cf5a`, 2026-06-17, 4★, v2.0.7).

Third-party guides attribute self-disabling accessibility services to manufacturer battery managers and cleaners force-stopping the app, after which Android switches the service off and the app cannot re-enable it. [search-extract] [OEM-A11y], [OEM-A11y2]

### 5.3 Row 3 — Cloud-only: offline, weak signal, start delay, clipped first words

**Count.** About 20 reviews complain about or ask for offline or weak-signal operation (26 pattern matches, 20 on reading); 6 of the 269 feature requests ask for an offline or local model. First words dropped: 17 pattern matches, 14 on reading, growing from June to September, 4 naming a Pixel. Speed complaints: 40. [primary, hand count]

- "if the internet connection's slow or spotty at all, you just lose everything you said and you have to do it again." (`fd762b36`, 2026-06-08, 3★, v2.0.1, 👍13)
- "if connection drops, Wispr fails to transcribe and doesn't save the audio to transcribe later once restored." (`dfa7eff6`, 2026-09-23, 4★, v2.5.2)
- "Great app and works well if you have signal needs offline or downloaded capability. uninstalled since I can't use it when signal is weak" (`14ce8494`, 2026-04-17, 3★, v1.6.4)
- "Now it seems like it doesn't pick up the first 2-3 words I say 95% of the time." (`5b5ec646`, 2026-07-21, 2★, v2.1.3, 👍13 — a paying user)
- On a Pixel 10 Pro XL: "the beginning of the dictation still gets skipped because the microphone activation still takes too long." (`88917e91`, 2026-08-26, 4★, v2.2.4, 👍7)

By review volume this is far smaller than report 04's "High–Critical" suggests. By helpful votes the underlying demand (do not lose my words) is the largest in the corpus; see 5.1.

### 5.4 Row 4 — Setup friction

**Count.** 154 complaints at 1.70★, 122 of them at 1–2★. Step breakdown in section 7. [primary, hand count]

- On a OnePlus 12: "I'm stuck on the OPEN SETTING screen. there is no back or forward" (`87055134`, 2026-05-14, 1★, v1.9.1, 👍18)
- The practice bubble froze: "I went back 3 times to redo it from the beginning and still the same problem" (`9a7841db`, 2026-07-10, 1★, v2.1.3, 👍18)
- "there is no next button there is no confirm button. I stuck on the set up screen" (`17f90d77`, 2026-06-04, 1★, v2.0.1)
- "bro i just uninstalled....as the setup process is way more than setting up a new pc..." (`68cdc0aa`, 2026-04-12, 1★)
- "great app,worst setup/tutorial process. Needs a skip function for all that bs" (`6d238b62`, 2026-10-03, 3★, v2.5.2)

### 5.5 Row 5 — Privacy and trust

**Count.** 147 complaints at 1.86★, 108 at 1–2★. Overlapping sub-themes by pattern: accessibility or screen-reading permission named ≈37 (about 49 with "full access / full control" wording); "too many, invasive, creepy" permissions 28; refused or uninstalled before using 29; cloud audio, training or retention 33; account or personal data 22; strongly worded distrust 20; wants a keyboard instead 17; wants it optional or copy-only 14. These describe how the permission feels; no review documents misuse. [primary, pattern count read in full]

- *(LLM translation from German)* "I don't give an AI startup full read access to everything displayed on my phone." (`7d653504`, 2026-03-12, 1★, v1.0.4, 👍28)
- "why does it need access to what's on my screen at all times to even work? […] I just want the dictation" (`a2978a16`, 2026-07-24, 1★, 👍18)
- "I'd be happy to try again once Accessibility is not a hard requirement." (`ce3cf451`, 2026-03-26, 3★)
- One reviewer objected that cloud storage had been added as an opt-out setting beside Privacy Mode (`c921ddf4`, 2026-06-26, 1★, v2.0.9)
- "there's a huge display of everything I've ever said to it, whether confidential or not" (`5083c27a`, 2026-09-09, 1★, v2.3.1, 👍11)

### 5.6 Row 6 — Pricing and the cap

**Count.** Pricing & Value 157 complaints (2.39★), 120 of them from September on; Free Word Limit 101 (2.24★), 95 from September on; 234 distinct reviews with requests included, 170 after 21 September. "No warning" 32. Billing 26 at 1.81★. Price points in section 10. [primary]

- "out of nowhere 2 days ago I was informed that there is a "1000 word weekly limit" […] there was NO notice, NO warning" (`b1a4ec30`, 2026-09-25, 2★, v2.5.2)
- "they recently tightened enforcement on free limits with zero heads-up or usage warnings." (`f9bb8a3e`, 2026-10-01, 1★, v2.6.2)
- "I would have paid for it if I'd known in advance." (`0d3a7b1a`, 2026-09-29, 1★, v2.6.2)
- A five-star reviewer said they still saw the app described as free and unlimited after reaching the limit (`b19bb662`, 2026-10-08, 5★, v2.6.2)

32 Android reviews say in their own words that there was no warning. The launch offer was described as "for a limited time", and whether Wispr announced its end somewhere is not known.

### 5.7 Row 7 — Bubble gets in the way

**Count.** 51 of 264 bubble reviews have this as the main point, 54 mention it (2.69★, 👍205; 21 in March). 10 ask for per-app control. Position forgotten or wanted locked: 5. [primary, hand count]

- "The bubble opens and closes on a delay and is either reachable with my thumb or is not blocking something, never both." (`d8f5fde5`, 2026-03-05, 2★, v1.0.4)
- "it should also allow you to pick which apps you want to use it on, or not" (`029a3726`, 2026-03-09, 4★, v1.0.4)
- "you cannot even put it where you exactly want, it automatically sticks to the edges with a predefined margin!" (`1defb944`, 2026-05-30, 1★)
- "Have the floating overlay remember its position even after restart, and have it remember individual positions for portrait and landscape screen orientations." (`56627767`, 2026-06-24, 3★)
- "I hate that it's all or nothing. The Wispr Flow dictate bubble either appears over every app or nowhere." (`a58f21ef`, 2026-04-13, 2★, v1.6.4)

### 5.8 Row 8 — Nags

**Count.** About 34 reviews complain about a notification that will not go away: the Android "displaying over other apps" notice 17; the app's own persistent notifications ("is running", "Wispr Flow is ready", two slots) 16; the accessibility notice 3. Five say they uninstalled because of the system notice. Devices named: Galaxy S24 Ultra, S25, Z Fold 4, vivo, Xiaomi on Android 14 with HyperOS. **Review-prompt complaints: no reviews found. Forced-sound complaints: no reviews found.** Play Protect reminders: no reviews found by name. [primary, hand count]

- "the constant Android "displaying over other apps" notification is a dealbreaker. I had to uninstall." (`794975bf`, 2026-05-21, 2★, v1.9.1)
- "There is no way to stop […] the system messages that WisprFlow is going to display over other apps." (`f7681d06`, 2026-08-31, 3★, v2.2.4, 👍8, Galaxy S24 Ultra). It says the warning returned about every half hour.
- "On Android 14 + HyperOS, the SYSTEM_ALERT_WINDOW notification keeps appearing ""Wispr Flow is displaying over other apps"." even after swiping it off." (`4f96709f`, 2026-04-04, 1★, v1.5.2)
- "Accessibility is already on, so there is always a separate persistent notification." (`30534010`, 2026-08-13, 1★, v2.1.7)
- "two persistent notifications when I'm not even using the app is obnoxious." (`dfeb1a0d`, 2026-08-08, 1★, v2.1.5)

Why the system notice appears, from AOSP source [primary] [AOSP-Session], [AOSP-WM], [AOSP-AWN]:

- `Session.onWindowSurfaceVisibilityChanged` returns early unless `isSystemAlertWindowType(type)` is true. That function lists `TYPE_PHONE`, `TYPE_PRIORITY_PHONE`, `TYPE_SYSTEM_ALERT`, `TYPE_SYSTEM_ERROR`, `TYPE_SYSTEM_OVERLAY` and `TYPE_APPLICATION_OVERLAY`. `TYPE_ACCESSIBILITY_OVERLAY` and input-method windows are not in the list.
- When such a window from a non-system app becomes visible, the system posts `AlertWindowNotification`: `setOngoing(true)`, on a per-app channel created with `IMPORTANCE_MIN` and `setBlockable(true)`.
- So on stock Android the notice exists only while an application-overlay window is showing, and the user can block its channel. Reviewers on Samsung, vivo and Xiaomi say they cannot. An input method's own window never triggers it. [primary for AOSP; OEM difference from reviews]

### 5.9 Row 9 — Sign-in failures and "destructive sign-out"

**Count.** 116 complaints at 1.41★, the lowest-rated category on Android, 100 at 1–2★, 👍332 (2.86 per review, the highest of any category with more than 100 complaints). 59 of 116 fall in February and March; 6 in the first 11 days of October. By pattern, read in full: Google sign-in named 40; browser hand-off or redirect loop 24; email, link or code fails 23; a quoted server error 16; account-linking dead end ("exists, use Google" then Google fails) 8; forced account before trying 5–7; paid or desktop account not recognised 5; cannot delete account 4; logged out and asked to sign in again 4; Chromebook 3. [primary, hand + pattern]

- "No ability to login with email making it unusable." (`5f8189d3`, 2026-02-21, 1★, 👍59 — written two days before the public launch)
- "When I try to login using Google, it just returns me to the download page." (`57c03e5d`, 2026-02-25, 1★, v1.0.0, 👍53)
- "google login takes me to browser. but after logging in, "open wispr flow" button doesn't open the app. and the aap still says login" (`d87ea020`, 2026-07-24, 1★)
- "endless loop - wont allow log in - try with google says use gmail; try with gmail says use googleauthentication, neither works" (`d2f82970`, 2026-04-24, 1★, v1.7.3)
- "why do i have to sign in to try it out?" (`6566841e`, 2026-02-24)

**Destructive sign-out: no complaint found.** Two reviewers describe it as the only way to clear history: "Currently I have to log out/in to clear all history." (`d118e9a8`, 2026-06-30, 5★, v2.0.9). The behaviour is real; nobody in 4,119 reviews complains of losing transcripts to it. One launch-week review (👍42) ties a broken bubble to "the sign-in/out process" (`68f6ad61`, 2026-02-24, 1★, v1.0.0). [primary]

Wispr's help pages say the return from the browser to the app is manual (the user taps "Open Wispr Flow") and that the browser sign-in must be finished within five minutes. [search-extract] [D-Login], [D-OpenFlow]

### 5.10 Row 10 — Banking and "sensitive" apps

**Count.** All 63 reviews that mention a bank, payment or finance app were read. [primary, hand count]

- **45** say a banking, payment or finance app **refuses to run, blocks a payment, or shows a security warning** while Flow's accessibility service or overlay is enabled.
- **4** more say other apps are blocked (Duolingo; "other apps and web pages" on a Pixel 10 Pro XL; a carrier store app; unspecified).
- **0** complain that Wispr hides its own bubble inside banking apps.
- **2** complain of the opposite: the bubble showing inside a banking or payment app (`192ba98a`, 👍27; `2b95467a`).
- About 8 ask for a per-app exclusion list or a quick off switch; 2–3 ask for a keyboard as the fix.
- FNB (South Africa) is named in 8; Alior Business (Poland) in 1. Complaints run from 23 February to 4 October 2026.

Quotes:

- "it's using accessibility access which is blocked by lots of financial apps" (`c18923aa`, 2026-02-23, 1★, v1.0.0, 👍28)
- "my FNB banking app blocked payment approvals with a "Malicious software detected" warning. […] I did install this from Google Play" (`fcbfc9e6`, 2026-03-02, 3★)
- "I have to constantly uninstall it when I use my financial applications and then reinstall it" (`bf227d33`, 2026-08-07, 2★)
- "It would be great if I could include or exclude apps from that list." (`01d02492`, 2026-09-30, 2★)
- "mobile banking app wont work with Flow activated." (`0696a219`, 2026-10-04, 1★)

These warnings are the bank app's general reaction to an enabled accessibility service; nothing found suggests Wispr Flow is harmful. Why hiding the bubble does not help: Wispr's banking detection hides the bubble and stops reading text in a built-in list of financial apps. The accessibility service stays enabled, and that is what the bank checks. [search-extract] [D-Banking]; mechanism [inference]. A security write-up describes the usual check: an app lists enabled accessibility services and flags those able to read window content. [search-extract] [BankDetect]

### 5.11 Row 11 — Feature gap against desktop and iOS

**Count.** 81 parity complaints (2.83★, 👍269, the highest helpful votes per review of any category at 3.32). Most of the top-voted ones are reliability comparisons ("desktop is 5/5, this works 1/10"), not feature requests. Named features among Android complaints and requests, by pattern: dictionary or custom words 26, styles or tone 20, history or audio retrieval 15, snippets 9, Notetaker 8, Polish or Transform 4, Command Mode 3. 19 of 269 feature requests are parity requests. Addendum 13 covers which of these have since shipped. [primary]

- "It would help me retrieve the original audio source to review, understand, and correct dictation or transcription mistakes" (`2aff6585`, 2026-04-09, 4★, v1.6.3, 👍25)
- "The words you add to the dictionary are never used either." (`6d8d18ad`, 2026-07-05, 2★, v2.0.9)
- "snippets! they must be also typing activated and not just voice activated" (`8c1a0c1f`, 2026-09-21, 4★, v2.5.2 — a paying user who says they will not renew without it)
- "please add custom styles to the android app" (`73aebfa9`, 2026-05-03, 5★, v1.8.8)
- "Reliable and useful on Android, too, though the advanced features are missing." (`10d452a2`, 2026-04-24, 5★, v1.7.3)

### 5.12 Row 12 — One trigger only

**Count.** 60 reviews ask for a keyboard, a microphone button inside their keyboard, or to replace the system voice input: 41 carry the Feature Request label and 19 are complaints without it. The dataset's "keyboard" cluster (66 on Android) is defined by label and category, not by words, so it includes bubble-control requests and misses complaint-only reviews. Other triggers: hands-free or voice start 5; hardware keyboard attached, so no bubble 2–4; power-button shortcut 1; Quick Settings tile or widget 2–3; Wear OS or watch 5. Shake-to-show was removed and four reviewers miss it or want it extended. [primary, hand count]

- "the best thing for Wispr Flow is to build their own custom Android keyboard." (`2b9f7ebf`, 2026-03-30, 3★, v1.4.1, 👍31 — the most-upvoted bubble review)
- "It can't be used as the default app for the microphone on other keyboards. The floating button is always in the way of something." (`2af292d2`, 2026-04-29, 3★, v1.8.5, 👍20)
- "I wish they could just add it as a button on the keyboard or make a normal keyboard with Wispr as the voice input option." (`51f46867`, 2026-03-18, 2★, v1.2.2, 👍8)
- "Please make the app usable with a connected keyboard." (`9985ebd8`, 2026-07-08, 3★, v2.0.9)
- "Add shortcuts like hold power button to speak" (`825590fe`, 2026-02-27, 3★, v1.0.0)

Counter-signal, 7 reviews: "The best part is that on Android it doesn't replace your usual keyboard (I use SwiftKey), but acts as a complementary floating button." *(LLM translation from Spanish)* (`f6d9dc0e`, 2026-07-10, 5★, v2.1.3, 👍7). And of a keyboard-based alternative: "I just don't like having to switch keyboards every time." (`737ef8dc`, 2026-09-02, 5★).

No announced Wispr plan was found for an Android keyboard; its Android page still says Flow "does not use a keyboard". [search-extract] [W-Android]

### 5.13 Row 13 — Device exclusion

**Count.** Reviewers who cannot install cannot usually review, so this is under-counted by design. Pattern counts on reading: "not compatible with your device" 5 (three say a working install later became incompatible); older Android 2; Chromebook 14 mentions, 12 complaints; tablets about 10 real complaints among 25 mentions; DeX 3; an Android version is named in only 9 reviews. [primary]; under-count [inference]

- "can you also make this application available for older versions of Android?" (`ce5e3b41`, 2026-06-02, 5★)
- "until I had to update it again, and it said "this app isn't compatible with your device anymore"." (`0886422e`, 2026-04-30, 2★, v1.6.1)
- "Despite company marketing, this product does not work on Chromebook." (`540aa8bb`, 2026-07-01, 1★, v2.0.9, 👍7)
- "PLEASE make it compatable with SamsungDeX on the S25 Ultra, it just doesnt pop up or give the short cut on DeX" (`ea6861bf`, 2026-09-13, 1★, v2.4.1)
- "it can not run on Xiaomi phone. error the closed app" (`2f3f4b01`, 2026-02-24, 1★, v1.0.0, 👍9)

### 5.14 Row 14 — Over-editing

**Count.** 19 over-editing complaints at 3.37★ by the dataset's pattern; 73 editing-and-formatting complaints in all at 3.48★, the mildest complaint category. Invented or added words: 24 (2.29★). 20 feature requests ask for more control over clean-up (strict mode, punctuation, bullets, styles, emoji). [primary]

- "It now rephrases the text so aggressively that often the meaning is completely different, shifting positive and negative signs, making a "he" out of "you."" (`992689aa`, 2026-09-09, 4★, v2.3.1)
- ""So were the changes the developers made which caused this?" That sentence makes no sense grammatically. Wispr Flow won't write what I actually said" (`ae4dd558`, 2026-05-21, 3★, v1.9.1)
- "it keeps changing what I'm saying: removing initial or ending words or rephrasing things in a way that becomes frustrating." (`2626242c`, 2026-04-23, 3★, v1.7.1)
- *(LLM translation from Turkish)* "It would be better to have the option I want for each app." (`cc89003d`, 2026-08-03, 1★, v2.1.5)
- *(LLM translation from Czech)* "in Czech don't use any of your inserted nonsense. […] Don't put unnecessary spaces there, don't format the text, let it flow." (`b78cfcb3`, 2026-09-16, 5★, v2.4.1)

### 5.15 Row 15 — Language handling

See section 12 for counts. Quotes:

- "If I enable multiple languages in settings, it constantly guesses the wrong one" (`7eacd35e`, 2026-03-10, 1★, v1.0.4)
- "Maybe it will be good if I can change the language directly in the floating bubble." (`f7eab74d`, 2026-07-03, 4★, v2.0.9, 👍7)
- "adding multiple language makes it even worse as it assumes hindi and writes non sensical words while I'm speaking in English." (`6e5a5d18`, 2026-03-01, 2★, v1.0.0)
- "Hindi speech recognition produces too many errors, especially with longer sentences and Hinglish." (`e632a935`, 2026-08-28, 1★)
- *(LLM translation from Russian)* "I am deleting my subscription! There is no Russian language in the menu! […] Ukrainian is not understood at all!!!" (`891b7c56`, 2026-09-07, 1★, v2.3.1)

### 5.16 Row 16 — Five-minute session cap

**Count.** About 9 reviews name a five-minute limit (11 pattern matches). About 21 say a long dictation was lost, which is the larger problem and belongs with row 1. [primary, hand count]

- "nice but it has only continuously 5 minutes limit for android user. should increase time limit for android." (`fa958e5f`, 2026-05-26, 4★, v1.9.1)
- "5 min limit inconsistent, just shows "Limit reached" while I keep talking, losing it all." (`3e4f2950`, 2026-08-02, 4★, v2.1.5, 👍8)
- "you only get five minutes of recording and then you have to start it again." (`99b72fce`, 2026-09-29, 4★, v2.6.2, 👍13)
- "Sometimes I will dictate for a long time and then it just won't transcribe the dictation and all of it will go to waste." (`82f27b3b`, 2026-03-07, 1★, v1.0.4, 👍50)

### 5.17 Row 17 — Microphone and Bluetooth

**Count.** Bluetooth microphone not used: 2. Pause media while dictating: 5 (4 are requests). Breaks phone calls: 1. Background noise hurting accuracy: 8. No input picker request found. [primary, hand count]

- "Doesn't work with Bluetooth microphones on Android. Otherwise the app works great but it will only use the built-in microphone." (`2a1ef6ce`, 2026-07-12, 3★, v2.0.9)
- "Pointless, uses phone mic instead of earbuds" (`beb1ed11`, 2026-03-22, 1★, v1.3.2)
- "I do wish that they would allow it to pause media when dictating […] They do have that feature on the desktop app" (`912e8867`, 2026-05-31, 5★, v1.9.1, 👍12)
- "on phone calls the mic behavior breaks the call. When Flow is listening I can't hear the other person, and their voice isn't recorded either." (`398c5790`, 2026-04-24, 5★, v1.7.3)

### 5.18 Row 18 — Assistive technology

**Count.** No review reports the braille-keyboard conflict in report 04. One setup review reports being trapped in TalkBack. Against that, 53 Android praise reviews cite a health or accessibility benefit, and several screen-reader users praise the app. Disabled users are a satisfied core audience and are hit hard by the cap and by lost dictations. [primary]

- "I tried following your instructions but it ended up with my phone stuck in Talkback mode." (`5f7c6187`, 2026-03-15, 1★, v1.0.4)
- "The app is excellent, especially because the app is accessible with TalkBack." (`35cfa433`, 2026-05-23, 5★, v1.9.1)
- The 53 come from people who describe a disability, low vision or an injury. Personal details are left out here.
- "I wish that the button you push on your phone could make different colors" (`8447d4fc`, 2026-05-08, 4★, v1.9.0)

### 5.19 Row 19 — Work profiles

**Count.** 2 reviews, plus 1 about GrapheneOS profiles. [primary]

- "can't enable wispr flow in installed apps in accessibility because of work profile" (`1b170e7e`, 2026-05-03, 1★, v1.8.8)
- "Its design conflicts with work profile clipboard restrictions, Android auto and Wispr now wants $18/mo for it." (`d0c06ee7`, 2026-09-23, 1★)
- "with GrapheneOS can't install in different profiles or private space" (`ffecede4`, 2026-07-22, 1★, v1.9.1)

### 5.20 Row 20 — Ecosystem trust

**Count.** Look-alike apps: 2 mentions. Outage: the week of 3 August 2026 is the worst in the data (68 reviews, 2.75★, 21 reliability complaints); 7 reviews across the year blame Wispr's servers. Separately, 28 Ads & Marketing complaints (1.50★) say the advertising promised more than they got. [primary]

- "do not fall for the knock-off apps that you'd find in the playstore with similar name as this app." (`afc6b62c`, 2026-02-26, 5★, v1.0.0)
- "most of the time it fails to connect to the server […] a lot of the sentences I just dictated disappear" (`e397bb26`, 2026-08-16, 1★, v2.1.7 — a paying user)
- "Stop spending on YouTubers.Fix the app first." (`8898321a`, 2026-07-29, 2★)

### 5.21 Not in report 04: transcription accuracy

**Count.** 296 complaints at 2.89★, 123 at 1–2★, 👍535. March 42, then 25–41 a month, 61 in September. Across all categories 251 Android reviews claim the app got worse (the dataset's `regression_claim` flag), 91 of them in September. [primary]

- "it's becoming a problem to see my entire transcription rewritten with random words and interpretations and it's also not transcribing most of my sentences." (`d7ddea4c`, 2026-07-27, 1★, v2.1.5, 👍16)
- "Voice recognition and punctuation have gotten worse every single month it's been available on this platform." (`2e143793`, 2026-05-04, 1★, v1.8.8)
- "now AI is changing my speech too much and is not capturing everything I say." (`d268fbdc`, 2026-07-27, 3★, v2.1.3)
- "Transcriptions if not in perfectly quiet environment constantly come up as some random gibberish despite using varieties of microphones." (`d5b613e3`, 2026-09-08, 1★, v2.3.1, 👍7)
- *(LLM translation from Ukrainian)* "it randomly adds some words I didn't say, sometimes names and surnames, usually at the beginning of a phrase." (`cb543026`, 2026-03-09, 1★)

Accuracy is also the most-praised attribute (514 praise reviews). The complaint is about consistency and decline, not baseline quality. [primary]; reading [inference]

## 6. Feature requests, clustered

269 Android reviews carry the Feature Request label in either position (149 as the primary label). Report 03's "211" is the both-platform, primary-label count. All 269 were read and assigned to every cluster they fit; 26 make no distinct request. [primary, hand count]

| Requests | Share of 269 | Mean★ | 👍 | Cluster |
|---|---|---|---|---|
| 41 | 15.2% | 3.44 | 91 | A real keyboard, a microphone inside the usual keyboard, or to replace the system voice input (plus 19 complaint-only reviews: 60 in all) |
| 31 | 11.5% | — | — | Pricing: keep it free or raise the allowance 10; cheaper or mid tier, single-device plan 9; regional, student, accessibility, family or bring-your-own-key pricing 7; one-time or lifetime purchase 6 |
| 30 | 11.2% | 3.77 | 13 | Add or improve a language, dialect, romanised output or mid-sentence switching |
| 23 | 8.6% | 4.26 | 17 | More devices: Wear OS 5, ChromeOS 3, DeX or desktop mode 3, tablet 2, hardware keyboard 2, older Android 2, Linux 2, cover screen 1, Android Auto 1 |
| 20 | 7.4% | 3.80 | 25 | Control over clean-up: strict or verbatim mode, punctuation, bullets, styles, emoji, dictionary learning |
| 19 | 7.1% | 4.21 | 23 | Desktop features on Android: Polish or Transform, Command Mode, styles, dictionary, snippets, Notetaker |
| 16 | 5.9% | 3.56 | 31 | Bubble control: hide, on/off switch, Quick Settings tile or widget, snooze length, position lock, size, colour, shake to show |
| 14 | 5.2% | 4.14 | 21 | History: delete, bulk-clear, turn off, export |
| 10 | 3.7% | 4.00 | 48 | Per-app allow or exclude list, mostly to fix banking apps |
| 9 | 3.3% | 3.67 | 12 | Dark mode or themes |
| 8 | 3.0% | 1.75 | 26 | Dictate inside the app or a notebook mode, without accessibility |
| 6 | 2.2% | 3.00 | 42 | Recovery: retry, save or export the audio, auto-copy, paste button |
| 6 | 2.2% | 3.83 | 17 | Offline or local model |
| 6 | 2.2% | 3.33 | 3 | See the words while speaking |
| 6 | 2.2% | 3.83 | 25 | Translation mode |
| 5 | 1.9% | 4.00 | 3 | Hands-free: voice activation, auto-listen, hardware button |
| 4 | 1.5% | 4.25 | 13 | Pause media while dictating |
| 4 | 1.5% | 2.50 | 15 | Privacy controls: app lock or encryption, delete account |
| 3 | 1.1% | 3.33 | 3 | Remove the system overlay notification |
| 3 | 1.1% | 3.33 | 3 | Work in specific places: Word or OneNote, notification replies, Android Bubbles |
| 2 | 0.7% | — | — | Longer recording limit |
| 2 | 0.7% | — | — | Transcribe shared voice messages or uploaded audio and video |

Readings:

- The keyboard request is the largest and it is tied to three complaint clusters: the bubble (26 bubble reviews ask for a keyboard), privacy (17) and banking (2–3). [primary]
- Requests that got the most helpful votes per request: per-app list (4.8), recovery of lost dictations (7.0), translation (4.2). Small in number, strongly endorsed. [primary]
- The lowest-rated request cluster is "let me dictate inside the app without accessibility" (1.75★). These are people who refused the permission and left. [primary]
- Offline is requested by 6 and named in about 20 complaints. It matters less to reviewers than the reports assumed; not losing words matters more. [primary]; comparison [inference]

Quotes: "id suggest a password and encryption on the app." (`66ea9414`, 2026-06-11, 5★, v2.0.1). "There needs to be a replay or a retry option." (`b1f4b973`, 2026-03-14, 2★, v1.0.4, 👍13). "Please add an option to save the original voice recordings of our dictations! Knowing the audio is safely stored acts as the ultimate safety net." (`b9aa24a3`, 2026-10-08, 5★, v2.6.2). "it would be nice if you could hide the floating icon and only allow it to come out when the on screen keyboard is triggered." (`004d316f`, 2026-03-12, 4★, v1.0.4). "Other users suggested a keyboard. If you do, can you make the keyboard optional?" (`c2fc28cd`, 2026-05-30, 4★, v1.9.1). [primary]

## 7. Setup and permission failures by step

The "about 174" in report 03 is the both-platform count. Android has 154 complaint reviews in the category. All 154 were read and given one main code each. The category had no gold-set rows, so this hand pass is the only validation it has had. [primary, hand count]

| Step or failure | Reviews | Share | Mean★ | Notes |
|---|---|---|---|---|
| Too long, complicated or confusing; no single step named | 33 | 21.4% | 2.18 | "more than setting up a new pc" |
| **Overlay ("display over other apps") step: stuck, loop, no Next button** | **26** | 16.9% | **1.31** | Present in every month except July. About 7 read Android's app list as a per-app chooser and expected to pick apps |
| **Practice step ("press and hold", "try it"): freezes, crashes or does not hear** | **23** | 14.9% | 1.35 | 9 in launch week |
| **Permissions or accessibility switch off after setup; repeated re-granting or reinstall** | **22** | 14.3% | 2.23 | Weekly, daily, "after every single message" |
| Stuck, step not stated | 15 | 9.7% | 1.13 | — |
| Objects to the number or breadth of permissions | 10 | 6.5% | 1.30 | Overlaps privacy |
| Other | 7 | 4.5% | 2.00 | — |
| Accessibility grant not registering; shortcut-toggle loop; work profile; TalkBack enabled by mistake | 6 | 3.9% | 1.50 | The shortcut loop itself: 2–3 |
| Everything granted, still not working | 4 | 2.6% | 1.00 | — |
| A permission "not registered", unspecified | 3 | 1.9% | 3.00 | — |
| Microphone permission | 2 | 1.3% | 2.00 | — |
| Crash during setup (one at the data-consent screen) | 2 | 1.3% | 1.00 | Both in February |
| Sign-in inside setup | 1 | 0.6% | 4.00 | Sign-in has its own category (section 5.9) |

Additional tags: 8 reviews ask to skip the tutorial; 3 say they used ChatGPT or Gemini to get through setup and still failed. Devices named in setup failures: OnePlus 15, OnePlus 12, Galaxy A55, S23, S23 FE, Pixel 9 Pro, Xiaomi Pad 7, vivo X300 Ultra, Honor, POCO F5, Redmi Note. No reviewer names battery-optimisation or autostart screens as the step that stopped them; those appear later as "permissions switch off". [primary]

More quotes:

- "On Android can't get past the screen to enable drawing over other apps, even though that is enabled for apps." (`212a8fd5`, 2026-02-24, 1★, v1.0.0, 👍11)
- "I refused to allow it to display over all other apps. I only wanted it to work on word" (`3b4d045a`, 2026-04-11, 1★)
- "when I did, it still shows I need to turn it on" (`d7c7c107`, 2026-03-23, 1★, v1.3.3)
- "Turns itself off after every single message, having to re-enable permissions after every single sentence." (`796010a5`, 2026-08-01, 1★, v2.1.5)
- "I couldn't set it up. I am stuck in creating a shortcut step, even though I activated it in my android settings." (`5ba14dd5`, 2026-06-01, 1★)
- *(LLM translation from Russian)* "you can't skip it. Permissions are needed right away, all of them" (`11134058`, 2026-09-16, 2★)

## 8. Devices, manufacturers and Android versions

Mentions in any Android review, by pattern; the complaint matches were read. Few reviewers name a device, so these are illustrations, not rates. [primary, pattern count]

| Device family | Reviews | Mean★ | Complaints | What they report |
|---|---|---|---|---|
| Samsung / Galaxy | 67 | 3.45 | 43 | Bubble missing on S24 Ultra and S26 Ultra; persistent overlay notice on S24 Ultra, S25, Z Fold 4; Z Fold 7 bubble disappears and keyboard goes unresponsive; A55 phone restarts on opening the app (fixed two weeks later); S26 Ultra and S24 heat; Tab S10+ whole system slows; Tab S9 FE+ bubble missing in Samsung Notes; DeX unsupported |
| Google Pixel | 32 | 3.34 | 21 | First words dropped (Pixel 8, 9 Pro XL, 10 Pro XL); Pixel 7 Pro battery from 100% to 1% during setup; Pixel Fold duplicate text in Outlook; Pixel 10 Pro XL other apps refuse to run; keyboard closes on opening an app |
| Tablets | 25 | 3.00 | 19 | Slowdown, crash loop on launch, bubble missing with a physical keyboard, "tablet version missing" |
| Chromebook / ChromeOS | 14 | 2.71 | 12 | Sign-in loops, "does not work" |
| Xiaomi / Redmi / POCO / HyperOS | 13 | 2.31 | 11 | Cannot run at launch; bubble gone until reinstall "almost daily"; overlay notice cannot be dismissed; Redmi Note 13 Pro works once; POCO F5 crashes and needs re-enabling |
| Foldables | 9 | 3.89 | 5 | Above, plus a request to use the Flip cover screen |
| Oppo / Realme | 7 | 4.14 | 3 | Mostly praise |
| OnePlus | 4 | 2.75 | 4 | OnePlus 12 overlay-step loop; OnePlus 13 bubble stops until reboot or reinstall; text copied instead of inserted |
| vivo / OriginOS | 3 | 3.67 | 2 | "This service is malfunctioning"; overlay notice will not go away |
| Honor / Huawei | 3 | 3.33 | 3 | Permissions re-requested several times a week; reinstall every couple of days; Huawei tablet cannot install |
| Motorola | 2 | 4.50 | 1 | Bubble "occasionally fails to automatically appear" |
| Hardware keyboard attached | 4 | 3.75 | 3 | No soft keyboard, so no bubble |
| Wear OS / watch | 8 | 4.38 | 1 | Requests |
| Android Auto | 3 | 3.00 | 2 | Radio not muted while recording; wants dictation there |
| Nothing Phone | 0 | — | — | No reviews found |

An Android version is named in only 9 reviews (Android 14 with HyperOS; "pixel 8, android 16"; a question about Android 11 and 12). The data cannot rank Android versions. [primary]

## 9. Apps where insertion or the bubble fails

From 127 complaint or request reviews that name a target app or "some apps", read in full; sign-in reviews excluded. [primary, hand count]

| App or surface | Reviews | Failure described |
|---|---|---|
| **WhatsApp** | **22** | Works for the first message, then nothing lands until the user leaves the chat and returns (8); text copied to clipboard instead (3); "doesn't work in WhatsApp" (3); the word "message" or "MENSAJE" inserted first (2); duplicates (1); bubble absent in a notification reply (1); slow (2); random words (1) |
| Google Messages conversation Bubbles and Messenger chat heads | 5 | The bubble does not show above a bubbled conversation |
| Banking and payment apps | 45 | The other app refuses to run (section 5.10) |
| Facebook Messenger | 3 | Clipboard instead of insertion; chat-head case; app name inserted as first word |
| Samsung Notes | 3 | Bubble absent (S26 Ultra, Tab S9 FE+); inserted text ignores font size |
| Microsoft Word / OneNote / Outlook | 3 | Bubble absent in Word; request for Word and OneNote; duplicate text in Outlook |
| Telegram | 2 | "conflict with Telegram"; icon "does not float above" it |
| Google Docs / Sheets | 2 | Could not get it to work in Docs; bubble absent in Sheets |
| Chrome | 2 | Bubble absent in the search field; in a new tab "the keyboard disappears and so does the Wispr button" |
| Notification quick reply | 2 | Bubble absent |
| Hardware keyboard, DeX | 6–7 | No soft keyboard, so no bubble |
| Termux | 1 | "it pops up everywhere except termux" |
| WeChat | 1 | The copy fallback does not work there |
| Zangi | 1 | Stops inserting after a few idle minutes |
| Duolingo | 1 | "it seems to be blocked by Duolingo" |
| Launcher (Minimalist Phone), app drawer | 3 | Launcher mode disabled; app drawer takes 4 seconds to open |
| Password manager | 1 | Sign-up screen resets when switching to the password manager |
| Signal, Google Maps, Android Auto | 1 | Request to work "in all places where Google voice typing is available" |
| Games, full-screen video, split screen | 0 | **No reviews found** |
| Gmail, Slack, Teams, Instagram, LinkedIn as failing targets | 0 specific, 1 generic | One review says it works with none of the reviewer's apps and names Gmail and Facebook (`8cf19f55`); the other mentions are sign-in, advertising or per-app wishes |

**The "Message" bug explains itself.** Four reviews from July to September 2026 (v2.1.3–2.3.1) say the first word inserted is "message", "MENSAJE", "Gemini" or "messenger": "in WhatsApp Wispr adds the word "message" at the start of the majority of my transcriptions" (`3b1d78e5`, 2026-07-11, 3★, v2.1.3). These are the empty fields' placeholder texts. An open-source project adding an accessibility bubble hit the same thing and documents the cause: "many apps (Telegram) return their hint text ("Message") for an empty field via accessibility." [primary] [PR127]. Addendum 14 covers the remedy.

**WhatsApp's "second message" failure** is the most specific repeatable insertion bug in the corpus: "in WhatsApp I have to […] Exit the chat for it to work a second time" (`f47ed775`, 2026-02-25, 4★, v1.0.0). One reviewer reported it fixed by late August ("the chat app insertion bug was finally fixed", `88917e91`, 2026-08-26), yet another reports it on 2026-08-22 (`2e59a46b`) and a third on 2026-09-27 (`a6c7e4f4`). [primary]

## 10. Price points and one-time purchase

58 Android reviews state a money amount (12 before the cap, 46 after; mean 2.71★). All were read. [primary, hand count]

**Prices called too high**

| Price as the reviewer states it | Reviews |
|---|---|
| US$15 a month | ≈20 |
| US$144–150 a year | ≈8 |
| US$12 a month | ≈7 |
| €15 a month / €149.99–150 a year | 5 |
| £12 or £15 a month | 4 |
| US$16–18 a month (probably tax-inclusive or converted) | 4 |
| 150 Swedish kronor a month; "over one hundred yuan a month"; US$13 | 1 each |

**Prices called acceptable**

| Acceptable price | Reviews | Example |
|---|---|---|
| About US$5 a month (range $2–6, including $4.99) | 10 | "If the step up for 'Personal' was $5 per month, they would sell literally millions of seats." (`ba6e1bcd`, 2026-09-26, 5★, v2.5.2) |
| US$7.50–10 a month (£6, £9.97, £10, "under $10", "50% price reduction") | 5 | "Can't justify £12 a month, but £6 yes." (`5e5ba477`, 2026-10-01, 5★) |
| A phone-only tier below an all-devices tier | 2 | "Give me a low flat fee, say $5 to $8 for mobile, $15 for all connected devices." (`b19bb662`, 2026-10-08, 5★, v2.6.2) |
| US$15 a month is fine | 1 | A long-time user of another dictation product (`38221332`, 2026-08-13, 5★, 👍10) |
| Regional price | 1 praise, 4 requests | Brazil "a little over 30 reais" a month is praised; India, "Africa", Canada and rupee pricing are requested |

**One-time or lifetime purchase.** 16 reviews ask for it or cite a rival that offers it (24 pattern matches, 16 on reading; 7 before the cap, 9 after). Stated amounts: "a $50 one time fee or $5/month and nothing more" (`bc38a0c1`, 2026-09-23, 3★); "A one time charge, maybe. $144/yearly.. not gonna happen." (`861bafcf`, 2026-09-26, 2★); "A few dollars a month, or a one-time, lifetime purchase would be acceptable." (`79f013b1`, 2026-09-26, 3★, v2.5.2); "This model of "pay forever, you'll never own it" has been getting old. I would've considered a fair premium price for perpetual use" (`23695239`, 2026-09-30, 1★). [primary]

`79f013b1` is the review that reports 01 and 04 quote on price. It also asks that the floating button "be integrated into a keyboard app". [primary]

**Other price arguments reviewers make** [primary]:

- Benchmarks against other subscriptions: "That's 150% of Spotify, 190% of Netflix, IT'S THE SAME PRICE AS AMAZON PRIME!" (`bc38a0c1`).
- Cost-of-goods: "the api calls are a fraction of the subscription fee. other keyvoards offer using your own api & more customization of the basic prompt." (`5aaf5e44`, 2026-10-04, 3★, v2.6.2).
- Feature bundle mismatch: "I don't need any team or collaboration features - I just need a good voice to text option for the 1 phone I use it on." (`b1245c3b`, 2026-09-30, 4★, 👍7).
- Annual-only surprise: "I decided to pay the $12/month. I was disappointed when I went to pay and they require that I pay $144 up front." (`c76e3ebe`, 2026-05-16, 3★).
- Cap size: reviewers report using 2,350 and 12,000 words a week against a 1,000-word cap (`537f561c`, `0d3a7b1a`).

Published prices for context: Wispr Pro US$15 a month or US$144 a year; Typeless Pro US$12 a month billed yearly or US$30 month to month; FUTO Keyboard states "no recurring subscriptions". [search-extract] [Denker], [Typeless-Rev], [FUTO]

## 11. Competitors named, and who switched

The dataset's `competitors` column uses a short fixed list. On Android, 322 reviews name one: Google voice typing 189, "Other" 111, Samsung keyboard 20, ChatGPT 20, Typeless 12, Apple dictation 8, FUTO 5. By a name search: Gboard or Google voice typing 165, ChatGPT 24, Samsung voice input 15, Typeless 14, Gemini 13, Dragon 7, SwiftKey 6, FUTO 5. [primary]

**Came from** (mostly praise) [primary]:

- Gboard or Google voice typing: the standard comparison, usually in Wispr's favour on accuracy ("orders of magnitude" better, `093875e7`).
- Samsung voice typing: same.
- Dragon: three long-time users, all five-star.
- ChatGPT's voice input then copy and paste: "Usually, I would use ChatGPT's voice recognition to type out what I want to say, copy the text, and then paste it" (`710f734d`, 2026-08-17, 5★).
- Dictate keyboard: "I was previously using the Dictate keyboard, backed by OpenWhisper, but I find this to be much more intuitive." (`bb62bc6d`, 2026-03-20, 5★, 👍10).

**Went to, or threatened to** [primary]:

| Destination | Reviews | Reason given | Example |
|---|---|---|---|
| Back to Gboard / Google voice typing | 5 | Reliability, then price | "Uninstalled right away, I'm sticking with Gboard which is much more efficient." *(LLM translation)* (`a167cb0f`, 2026-05-28, 1★, 👍10) |
| FUTO Keyboard / FUTO voice input | 4 | Price; local model; weak signal | "I just installed FUTO instead. It's free and does the same job." (`33ad249c`, 2026-09-26, 1★). One rebuilt the bubble with an automation app on top of FUTO (`466b71c0`) |
| Unnamed "free alternatives" | 4 | Price | "there are options equally as good for free." (`fece892b`, 2026-09-28, 1★) |
| Gboard's Rambler mode | 2 | Built in | "Google's Gboard rambler feature is now much better alternative" (`3caaed4b`, 2026-09-14, 4★); "Phenomenal alternative until rambler comes to gboard in pixel 9" (`46b2d8eb`) |
| Groqboard | 1 | Cheaper, bring your own key | "340 rupees per month and it gets free if you bring your own API key" (`9b739a32`, 2026-09-23, 4★) |
| Dictate keyboard | 1 | One-time payment | (`b1aee148`, 2026-09-23, 1★) |
| Whisper Everywhere | 1 | "You pay $10 ONCE, NO ADS, own it forever […] offline" | (`113accc9`, 2026-10-03, 1★) |
| SwiftKey dictation | 1 | Free and unlimited | (`b19bb662`) |
| Gemini's own long-form voice input | 1 | "good enough" to skip the extra step | (`8a1fd2c4`, 2026-03-20, 4★) |
| Voicy | 1 | "FAR superior for half the price" | (`89738830`, 2026-09-26, 2★) |

**Compared against** [primary]: Typeless is the only rival discussed feature by feature. Reviewers credit it with translation (3 requests cite it), privacy defaults ("VoiceDash, Typeless basically are private by default", `4d7155a2`) and better accuracy for some, and fault it for being a keyboard the user must switch to and for losing dictations on a data drop (`faeb0ba0`). Others named once each: Willow Voice, Superhuman voice-to-text, Phravia, "handy", Whispering with Groq, MacWhisper with Parakeet, Doubao input method (Chinese), WeChat voice keyboard, Sarvam (requested as the Hindi model), Otter.

Context: Rambler is Google's Gemini-based dictation clean-up in Gboard, announced in May 2026, launched with Pixel 11 and extended to Pixel 10 in a November 2026 update. It removes fillers and applies spoken corrections. [search-extract] [Rambler]. This is the built-in competitor reviewers were already citing in September 2026.

## 12. Languages users complain about

Language Support holds 133 complaint reviews (2.62★) and 161 with requests. 112 of the 161 are written in English, so the reviewer's language and the complained-about language differ. Named languages, by pattern over those 161 (and over all 1,816 Android complaint or request reviews): [primary, pattern count read in part]

| Language named | In Language Support | In all complaints or requests |
|---|---|---|
| Other Indian languages together (Tamil and Tanglish, Telugu, Marathi, Gujarati, Bengali, Malayalam, Punjabi, Urdu and "Roman Urdu", Sindhi, Assamese, Nepali) and "regional languages" | 34 | 39 |
| Hindi, Hinglish, romanised Hindi | 31 | 32 |
| Czech, Slovak, Hungarian, Romanian, Bulgarian | 13 | 13 |
| English accents (Indian, Canadian, non-native) | 9 | 14 |
| German | 8 | 9 |
| Dutch, Afrikaans | 7 | 8 |
| French | 7 | 7 |
| Arabic | 6 | 8 |
| Spanish | 6 | 7 |
| Ukrainian | 5 | 5 |
| Russian | 5 | 5 |
| Swedish, Icelandic and other Nordic | 5 | 5 |
| Portuguese | 4 | 4 |
| Chinese | 3 | 5 |
| Hebrew | 3 | 3 |
| Indonesian, Filipino, Cebuano | 3 | 3 |
| Polish | 2 | 2 |
| Greek, Korean | 1 each | 3, 1 |

Themes within the 161 (overlapping) [primary, pattern count]:

| Theme | Reviews | Mean★ |
|---|---|---|
| Detects the wrong language, or outputs a different one (often translating into English) | 36 (51 by the dataset's pattern) | 3.03 |
| Poor accuracy in the named language | 34 | 2.47 |
| Mixed speech within one utterance (Hinglish, Tanglish, bilingual households) | 26 | 3.04 |
| Asks for a language to be added | 20 | 3.90 |
| Wants romanised output: speak Hindi, Telugu or Bengali and get Latin letters | ≈9 (11 pattern matches) | 2.73 |
| No quick language switch on the bubble | 5 | 3.80 |
| The app's interface is English only | 4 | 1.00 |

- South Asian languages are the largest language complaint group even though the scraper returned nothing from six South Asian and Malay language streams. The true share is probably higher. [primary]; under-count [inference]
- The requested behaviour is specific: keep the spoken language instead of translating; allow two languages in one sentence; offer Latin-script output for Indic languages "as this is very frequently used in chatting" (`eeb00566`, 2026-05-06, 4★, v1.8.8). [primary]
- Smaller, concrete defects: Hebrew written in Russian letters (`8293b400`); Urdu written as Hindi (`342c87d1`); Bengali or Assamese typed as Hindi; Afrikaans drifting into Dutch (`3ceac767`); Nepali numbers written out as words (`91f076ee`); unwanted line breaks in Swedish (`f8ab024c`); filler sounds kept in Hebrew and Ukrainian; no Canadian English (`c2fc28cd`); Chinese "clearly hasn't been properly adapted" against the free Doubao input method *(LLM translation)* (`af1334b7`, 👍16). [primary]

## 13. Battery, heat and slowdown

48 Android reviews sit in Battery & Performance: 44 complaints at 2.73★, 25 at 1–2★, 👍99. All 48 were read. About 26 mention battery drain, 5 heat, about 16 a slower keyboard, launcher or phone. Nine say they uninstalled. Three are counter-praise ("No lag", "without much battery usage"). By month: February 5, March 12, April 6, May 5, then 2–5 a month. The category had no gold-set rows. No reviewer gives a measurement. [primary, hand count]

Battery:

- "I installed it on my Pixel 7 Pro and scrolled through the setup; and my battery went from 100% to 1% in minutes" (`5c306d20`, 2026-03-04, 1★)
- "after I installed I have been twice left with a totally drained battery even without using my phone in the meantime!" (`72968602`, 2026-07-19, 3★)
- "Think charging you phone once a day is insufficient. Install Wispr and charge it twice." (`b57dcdfb`, 2026-05-30, 1★)
- "Drains battery all day with a persistent notification that is infuriating." (`b735be51`, 2026-07-06, 1★, v2.0.9)
- "Battery Life: Seemingly high power consumption significantly drains phone life." (`1448df7c`, 2026-04-26, 4★, v1.7.3)

Heat:

- "nice app but phone gets heated.. using the latest samsung s26 ultra. on removal phone is absolutely working fine." (`8ea59fca`, 2026-04-27, 2★)
- "it is very useful but drains a lot of battery and also heats the phone too, will give 5 stars if the situation changes" (`4c119522`, 2026-04-28, 2★, v1.7.3)
- "app overheating issues on s24...kindly fix it..else wonderful app... PS...quick response from support team.Issue is fixed now." (`3419790e`, 2026-06-03, 5★, v1.9.1)
- *(LLM translation from Hungarian)* "The phone gets warm from it and drains the battery, or is it just mine?" (`2c9891b3`, 2026-09-16, 3★, v2.4.1)

Slowdown:

- "When using it typing anywhere using keyboard becomes very slow. Uninstalling Wispr Flow resolved the issue." (`b17f4adb`, 2026-02-26, 2★, 👍35 — the most-upvoted review in this category)
- "app drawer used to load immediately, then with wispr flow it became 4 seconds. uninstalled wispr flow app drawer is back to immediate load" (`34dafd9a`, 2026-04-13, 2★)
- *(LLM translation from Polish)* "On the tablet it slows the whole system down a lot (Galaxy TAB S10+) - I had to uninstall it because I couldn't work." (`a862cd82`, 2026-03-04, 3★, v1.0.4)
- "using accessibility service which is always running in the background uses more. RAM" (`150d090f`, 2026-03-01, 2★)

Reading: the slowdown reports (keyboard lag, launcher lag, app drawer delay) fit an accessibility service that handles events from every app. That is a design cost of the always-on service, separate from model or network cost. [inference]

## 14. Where this overturns report 04

This describes report 04 as it stood on 2026-12-23. The corrections have since been applied there.

1. **The source.** Method limit 3, open question 3, verification rows 6 and 25, and the credibility note all said the dashboard is anonymous, shows no text and cannot be verified. It is not (section 2). [primary]
2. **Every dashboard figure in 04's table is a both-platform count** paired with a star average taken over a different set of reviews. Android values are in section 2.4. The ranking column should cite Android numbers. [primary]
3. **Row 10, banking, is misread and under-ranked.** It is not "bubble removed, cannot be overridden". It is "other apps refuse to run while Flow's accessibility service is on". Wispr's bubble-hiding does not address it and complaints continue into October. It is an architecture problem that an input-method path avoids. [primary]; architecture point [inference]
4. **Battery is substantiated.** Report 04 said "Not substantiated". There are 44 complaint reviews, 9 uninstalls and a clear slowdown sub-theme. Small (about 1% of Android reviews) but real. [primary]
5. **Open question 11's other items are answered.** Google Docs and Sheets, Termux, tablets, foldables and DeX all have user reports (sections 8 and 9). Games, full-screen and split-screen have none. [primary]
6. **Accuracy is missing from the list.** 296 complaint reviews and a strong "it got worse" signal (251 regression claims) deserve a row in the top five. [primary]
7. **Row 9, sign-in, is under-ranked.** It has the lowest stars of any category and the most helpful votes per review among the large categories. It is concentrated at launch (51% in February and March) but still present in October. "Destructive sign-out" has no complaint behind it. [primary]
8. **Row 4, setup, has the wrong numbers and the wrong emphasis.** 154 at 1.70★, not 168 at 2.26★. Reviewers get stuck on the overlay step and the practice step. Nobody names battery or autostart screens as the blocker; those show up later as permissions switching off. [primary]
9. **Row 2 is larger than quoted.** 93–96 on a full read, not 83, plus 22 "permissions switch off" reviews filed under setup. New variants: invisible but tappable; disappears on every Play update; disappears when swiped from Recents. [primary]
10. **Row 3, cloud-only, is over-ranked by frequency and under-described by cause.** About 20 reviewers raise offline or weak signal. The top-voted review in the whole corpus asks for local caching of the recording, not for offline recognition. The requirement to take from this is "never lose audio or text", which is cheaper than an offline model and comes first. [primary]; priority [inference]
11. **Row 6: the "34 without warning" figure is no longer dashboard-only.** 32 Android reviewers say it in text. Android-specific counts replace the both-platform ones. Users name a fair price. [primary]
12. **Row 8 names the wrong nags.** Review prompts and forced sounds have no complaints. The Android overlay notice (17) and Flow's own permanent notifications (16) are what people uninstall over. [primary]
13. **Row 11's evidence line is wrong for Android.** "Feature requests are only 3% of reviews (211), led by Chromebook, tablet and desktop parity" describes both platforms by primary label. On Android 6.5% of reviews carry a request and the leading request is a keyboard. [primary]
14. **Row 12 is the top feature request, not a "Medium" item with one Play review behind it.** 60 reviews. [primary]
15. **Row 16 should merge into row 1.** Nine reviews name the five-minute limit; 21 describe losing a long dictation. [primary]
16. **Rows 17, 18 and 19 have almost no review evidence** (2, 1 and 2 reviews). Keep them for completeness and severity, not frequency. Disabled users appear in the data as fans, and as people hurt by the cap. [primary]
17. **Three issues 04 does not list at all:** advertising expectations (28 complaints at 1.50★), billing and cancellation (26 at 1.81★), and customer support (19 at 2.11★). [primary]
18. **Star averages in 04 should not be read as severity over time.** Surges in review volume move the monthly mean by a full star (section 3.4). [primary]; cause [inference]

## 15. Corrected wording for reports 01, 04, 05 and 07

The corrections from this addendum were applied to reports 01, 04, 05 and 07 on 2026-12-24. Each of those reports lists them under "Corrections applied from the addenda" in its verification log.

## Design implications for Just Talk

Each item names the evidence it rests on. All are [inference] from [primary] counts unless tagged otherwise.

1. **Ship an input method as the default path, and keep an optional bubble.** 60 reviewers ask for a keyboard; 147 distrust the accessibility permission; 45 lose their banking app to it; about 34 are nagged by notifications that an input method's own window never triggers (AOSP, section 5.8); about 16 report system slowdown. Seven reviewers like keeping their own keyboard, so the bubble must stay available for them. The input-method path should need no accessibility service and no overlay permission.
2. **Never lose a recording.** Write audio to local storage before any network call, keep it until the text is confirmed in the field or the user discards it, and offer retry, copy and "send audio elsewhere" from a visible queue. The top-voted Android review, about 21 "long dictation lost" reviews and 6 recovery requests all ask for this. It also covers weak-signal use without needing an offline model on day one.
3. **Make the first dictation possible in under a minute, with no account.** 406 reviewers were lost before first use. Let people dictate inside the app at once, ask for a permission only when the feature that needs it is first used, and make every tutorial step skippable (8 reviewers ask). Sign-in should be optional and must never route through a browser hand-off that can loop (24 reviews).
4. **If the bubble path is offered, design its setup against the three observed dead ends.** After returning from the overlay settings screen, detect the grant and advance automatically; never show a screen with only "Open settings". Explain that Android's list is one switch for the app, not an app chooser (7 reviewers misread it). The practice step must have a skip and a typed fallback.
5. **Treat a dead service as a product state, not a support article.** Show a persistent, honest status in the app and in the input method ("bubble off: tap to fix"), detect revocation on resume, and take the user to the exact screen. 93–96 "it disappeared" reviews and 22 "permissions switch off" reviews describe users guessing. Reinstalling should never be the fix (34 reviews mention it).
6. **Give per-app control and a one-tap off switch.** 10 requests with the highest endorsement per request, plus the banking cluster. In the bubble path: allow-list or deny-list by app, a Quick Settings tile, position lock, and separate positions for portrait and landscape.
7. **Say plainly that banks may object to any accessibility service, and offer the path that avoids it.** Wispr's bubble-hiding did not stop the complaints. Just Talk's onboarding for the bubble path should warn about this before the grant and point to the keyboard path.
8. **Do not read or write a field's placeholder.** Four reviews show "Message" or the app's name being inserted. Addendum 14 has the mechanism; the review data shows users notice at once and call the product unusable.
9. **Price the phone on its own, near US$5 a month, with a one-time option.** Ten reviews name about $5; five name $7.50–10; 16 ask for a one-time or lifetime purchase or cite a rival that has one; two ask for a cheaper phone-only tier. Add regional pricing (Brazil's is praised; India's is requested). A bring-your-own-key mode is asked for and is already a reason people leave.
10. **Never change limits without notice.** 32 reviewers were surprised. Show the remaining allowance as a number at all times, warn well before a limit, never cut off mid-dictation, and publish changes in the app before they take effect.
11. **Keep the store listing in step with the free tier.** 28 advertising complaints at 1.50★ show the cost when people expect more than they get.
12. **Language controls on the trigger itself.** A visible language chip on the bubble and keyboard; an option to pin output to the spoken language and never translate; two-language mode for mixed speech; Latin-script output for Indic languages. These answer the 36–51 wrong-language reviews, 26 mixed-speech reviews and about 9 romanisation requests. Hindi, Hinglish and other Indian languages are the largest language group even in a scrape that missed six South Asian streams.
13. **A verbatim switch and visible clean-up levels.** 19 over-editing complaints and 20 control requests are few, but they come from heavy users; "it changed my meaning" is a trust failure. Offer off / light / full per app, and show the raw transcript one tap away.
14. **Start the microphone before the user finishes pressing.** 14 reviews on dropped first words, four on Pixels. Buffer audio from touch-down and measure time to first captured sample as a release metric.
15. **Publish a battery and memory budget and meet it.** 44 complaints, 9 uninstalls. An input method that runs only while its window is open has a structural advantage; say so with numbers.
16. **One quiet notification at most, and let the user remove it.** Sixteen reviews object to Flow's own permanent notifications. If a foreground service is needed, use one low-priority channel and explain it once.
17. **Privacy defaults that need no explanation.** No training on user audio by default, no cloud history by default, a single "delete everything" button (14 history requests; two users sign out to clear history), and an app lock option. The settings must not be renamed or moved between releases (see addendum 13).
18. **Serve assistive users deliberately.** 53 praise reviews come from people with disabilities, low vision or injuries. Test with TalkBack on, never instruct a user into TalkBack by accident, offer high-contrast and larger trigger options, and consider an accessibility price or exemption (one reviewer asks; several were cut off by the cap).
19. **Hardware-keyboard, DeX and tablet users need a trigger that does not depend on the soft keyboard.** Six or seven reviews; a hardware shortcut and an in-app scratchpad cover them.
20. **Measure what reviewers measure.** Their own numbers are "1 in 10 fails", "30% of the time", "90% copy to clipboard". Track and publish insertion success rate, lost-dictation count (target zero) and time to first dictation.

## Unresolved

1. **Whether Wispr announced the cap.** No announcement or changelog entry for the 21 September 2026 change was found in search; 32 reviewers say there was none. [search-extract]
2. **What caused the April and August–September surges in ratings.** Not known. A rating prompt is documented; its rollout dates are not. [search-extract] [D-Review]
3. **Coverage of the scrape.** The US endpoint with 36 language streams returned 4,119 text reviews; the listing shows about 22.6K ratings in December 2026. How many text reviews exist, and whether other country endpoints would return different ones, is unknown. The six empty South Asian and Malay streams were not re-tried.
4. **The 500-character limit.** The data shows a hard stop at 500 characters on Android. No Google source for the limit was found.
5. **Label quality by category.** Only 120 gold rows, none for setup or battery. The hand counts cover setup, bubble, login, battery, banking and feature requests; accuracy (296), pricing (157), language (133) and privacy (147) rest on labels plus pattern checks. No second coder has checked the codes.
6. **Reliability & Bugs boundary.** With 50% category agreement, the 512 total mixes insertion failures, server failures, crashes and bubble problems. The sub-counts are patterns, not a full read of all 512.
7. **Anything after 11 October 2026.** Versions 2.7 and 2.8, Canto-2 and any later fixes to sign-in, the bubble or insertion are outside the data. Complaint rates may have moved.
8. **What banks actually detect.** No bank statement was found; the mechanism (listing enabled accessibility services) comes from a general security write-up. Whether any bank also objects to third-party input methods was not checked here ("financial apps detect a third input device", `bf227d33`, suggests some users think so).
9. **Whether OEM builds make the overlay notice non-dismissable.** AOSP marks its channel blockable; reviewers on Samsung, vivo and Xiaomi say they cannot remove it. Not tested on a device.
10. **Battery cause.** No measurements exist in the reviews. The split between the always-on service, the overlay, the microphone and the network is unknown.
11. **Regional prices.** Brazil's "little over 30 reais" comes from one reviewer; no price list by country was found.
12. **Developer replies.** The dataset records only that 394 Android reviews have a reply. The reply text, which might state causes and fixes, was not collected.
13. **The launch-date reading.** That 13 February is the Play listing's creation date rests on one tracker summary and on the 0.9.5 reviews; Google Play itself could not be opened.

## Sources

Open dataset (read directly):

[repo]: https://github.com/abhinavgupta0809/wispr-reviews
[readme]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/README.md
[taxonomy]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/docs/TAXONOMY.md
[prompt]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/docs/annotation_prompt.md
[eval]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/docs/handover/02-eval.md
[volume]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/data/volume_report.md
[csv]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/data/annotated_reviews.csv
[insights]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/analysis/insights.json
[config]: https://github.com/abhinavgupta0809/wispr-reviews/blob/main/pipeline/config.py
[gps]: https://github.com/JoMingyu/google-play-scraper
[PR127]: https://github.com/notune/android_transcribe_app/pull/127
[AOSP-AWN]: https://github.com/aosp-mirror/platform_frameworks_base/blob/master/services/core/java/com/android/server/wm/AlertWindowNotification.java
[AOSP-Session]: https://github.com/aosp-mirror/platform_frameworks_base/blob/master/services/core/java/com/android/server/wm/Session.java
[AOSP-WM]: https://github.com/aosp-mirror/platform_frameworks_base/blob/master/core/java/android/view/WindowManager.java

- [repo] — repository root, commit `d858bb9` (2026-10-22). [primary]
- [readme], [taxonomy], [prompt], [eval], [volume], [insights], [config] — method files. [primary]
- [csv] — the 7,007-row analysis file; all counts and quotes. [primary]
- [gps] — scraper library README, read through a summarising fetch. [primary]
- [PR127] — open-source accessibility-bubble pull request; closed unmerged 2026-12-23; read through a summarising fetch. [primary]
- [AOSP-AWN], [AOSP-Session], [AOSP-WM] — raw files from the `aosp-mirror` master branch (head `1cdfff5` on 2026-12-23). The mirror may lag current Android. [primary]

Seen as search summaries only:

[TechCrunch]: https://techcrunch.com/2026/02/23/wispr-flow-launches-an-android-app-for-ai-powered-dictation/
[IndieTower]: https://indietower.com/apps/android/com.wispr.flowapp
[Play]: https://play.google.com/store/apps/details?id=com.wispr.flowapp
[W-Android]: https://wisprflow.ai/android
[D-Review]: https://docs.wisprflow.ai/articles/3403001819-the-rate-wispr-flow-notification-on-android-how-it-works-and-how-to-stop-it
[D-Banking]: https://docs.wisprflow.ai/articles/4909908692-banking-app-detection-support-in-wispr-flow
[D-FreeTier]: https://docs.wisprflow.ai/articles/4760791189-free-tier-weekly-word-cap-and-bonus-words-remove-desktop-trial-experiment
[D-Plans]: https://docs.wisprflow.ai/articles/4877130308-plans-upgrades-and-word-limits-on-android
[D-Login]: https://docs.wisprflow.ai/articles/1753832329-login-issues-with-wispr-flow
[D-OpenFlow]: https://docs.wisprflow.ai/articles/2809372297-what-to-do-if-the-app-doesn-t-start-up-after-signing-in-and-clicking-open-wispr-flow
[Denker]: https://www.denker.ai/blog/wispr-flow-pricing
[Typeless-Rev]: https://spokenly.app/blog/typeless-review
[FUTO]: https://keyboard.futo.org/
[Rambler]: https://support.google.com/pixelphone/answer/17468539?hl=en
[BankDetect]: https://devsec-blog.com/2024/03/detecting-banker-malware-installed-on-android-devices/
[OEM-A11y]: https://dam-it.io/guides/accessibility-service-keeps-turning-off-oppo-fix
[OEM-A11y2]: https://skedit.zendesk.com/hc/en-us/articles/360002987032-Accessibility-keeps-turning-off-automatically

- [TechCrunch] — Android launch dated 2026-02-23. [search-extract]
- [IndieTower] — Play listing dated 2026-02-13. [search-extract]
- [Play] — listing snapshots, December 2026: about 22.6K ratings, 4.6–4.7★, 1M+ installs. [search-extract]
- [W-Android] — "does not use a keyboard". [search-extract]
- [D-Review], [D-Banking], [D-FreeTier], [D-Plans], [D-Login], [D-OpenFlow] — Wispr help centre. [search-extract]
- [Denker], [Typeless-Rev], [FUTO] — competitor and Wispr prices. [search-extract]
- [Rambler] — Google's Pixel help page for Gboard's Rambler mode, with press coverage. [search-extract]
- [BankDetect] — how apps detect risky accessibility services. [search-extract]
- [OEM-A11y], [OEM-A11y2] — vendor guides on accessibility services switching off. [search-extract]

Searches that found nothing usable: an announcement of the free-cap change; a status-page entry for the August 2026 incident; a Google statement of the 500-character review limit; a Wispr plan for an Android keyboard; a per-app exclusion setting in Wispr Flow; a bank's own description of its "malicious software" check.
