# 0011. Bank mode owns Android's accessibility shortcut

- **Status:** Proposed (draft for review); the owner decides D20 and D21
- **Owner document:** [design brief](../../00-design-brief.md) §6.4 (JT-REL-09)
- **Read this if you are…** building Bank mode, the manifest, first run or the bindings list

## Context

Some banking apps reportedly refuse to run while any app's accessibility service is on. Any app can read the list of enabled services, so hiding the Bead changes nothing **[source]** (research 11 §2). A service can switch itself off with `disableSelf()`; no app can switch its own service on. Android's accessibility shortcut can, if the app targets above API 29 and does not request the accessibility button **[source]** (research 11 §5). With the button requested it calls into the service instead, so it can resume Just Talk or start dictation, never both.

## Decision

1. The shortcut turns Just Talk on and off. It is not a dictation trigger, nor in the bindings list.
2. The manifest never sets `flagRequestAccessibilityButton`, and the target API level is never below 30. The build checks both.
3. Bank mode calls `disableSelf()` in one tap, from the tile's panel, an app shortcut, Health or the App Rule card. *Open ‹your bank› without Just Talk* opens the bank once the service is off.
4. Just Talk offers the shortcut when Bank mode is first used, in the "Bead is off" guide and in Health, not in first run (JT-ONB-05). Without it, a guided path in Settings leads back.
5. When first run finds a finance app known to refuse such services, it names the app and its known limits, and recommends the keyboard.

Sequence: [Android integration](../android-integration.md) §3.4.

## Consequences

- Starting without touch uses the Bead's node or a hardware key.
- A deliberate press cannot be told from a revocation, so with the shortcut set up the "off" notice is silent and neutral, and names it (JT-REL-07).
- The first volume-key use shows a system dialog, and a shared shortcut a chooser **[source]**, so set-up ends with a practice run.
- Unsolved, by report (research 11 §3) **[spike S10]**: one payment app stays blocked until restart, a few banks object to an unfamiliar keyboard being enabled, one looks for the installed app.

## Revisit when

- **S4:** the shortcut does not toggle Just Talk on a main maker's phones. Bank mode then leads to Settings.
- **S10:** banks still refuse with the service off.
- **S8:** people who cannot touch the screen cannot start reliably.

## Alternatives considered

- **Shortcut starts dictation.** Every pause would end in Settings.
- **Resume through developer tools.** Some banks block those too.
- **Declare Just Talk an accessibility tool.** No report shows it helps, and it would dodge a fraud control.

## Open questions for the brief

None at revision 4.
