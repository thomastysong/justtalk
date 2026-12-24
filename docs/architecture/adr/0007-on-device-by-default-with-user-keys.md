# 0007. On this phone by default, with the user's own keys as the upgrade

- **Status:** Proposed (draft for review); the owner decides D4 and D9
- **Owner document:** [design brief](../../00-design-brief.md) §7.2 (JT-ENG), §10 (JT-PRIV-01, -02)
- **Read this if you are…** building engine choice, first run, provider clients or price copy

## Context

Phones can run dictation-grade recognition offline: the leading candidate covers 25 European languages in about 670 MB on disk; the starter candidate is 78 MB (research 09 §2.2, §6). Speed and accuracy figures are someone else's **[spike S5]**. In one study, opening a provider's streaming session took a median of 0.66–1.4 s (research 09 §3.2).

## Decision

1. The default engine runs on the phone, free, with no account or server. A starter model ships with the app; a better one downloads later.
2. Users may add their own provider key (M2). Audio or text goes only where they chose.
3. A Mode may chain up to three speech engines. The last is on the phone wherever one covers the language, and finishes if a remote one fails: key missing or refused, no connection within 3 s, or no answer within 15 s (adjustable). The Receipt says so.
4. From M2, an engine on the phone is the default for a language and phone class only if it meets the quality bar (JT-QA-02). Where it falls short, first run says so and offers the best option. Where no engine covers a language well, the fallback is the kept audio with Try again; a below-bar model runs only with permission, its text marked.
5. A Rewrite slower than 1.5 s on the phone, or 3 s with a key (adjustable), gives way to the Tidy text.

Models: [speech pipeline](../speech-pipeline.md) §4.

## Consequences

- In the default set-up no audio, text or identifiers leave Just Talk (T1). Android's own backup and Google Play's traffic are named apart (JT-PRIV-11).
- Hindi, mixed Hindi and English, and Cantonese need a key or the phone's recogniser until a model meets the bar (brief §9).
- The offline edition ([0014](0014-two-editions-one-network-module.md)) is this design without provider keys or the phone's own recogniser.
- Key users pay their provider. We show its price and retention.

## Revisit when

- **S5:** no model meets the bar and T4 on a phone class.
- **S6:** Tidy plus on-device Rewrite misses the bar on mid-range phones. D4 then adds a text-only relay that keeps nothing, after the M2 scorecard.

## Alternatives considered

- **Cloud by default.** Needs a server and a network.
- **The phone's recogniser by default.** 27% English word errors in noise in one phone test (research 09 §2.2). A named engine if L6 passes.
- **The phone's built-in language model for clean-up.** It refused a keyboard's calls on one phone (research 15 §3.7), and is expected to refuse the Bead's **[spike]**.

## Open questions for the brief

None at revision 4.
