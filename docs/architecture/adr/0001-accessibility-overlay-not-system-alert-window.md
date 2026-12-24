# 0001. Draw the Bead as an accessibility overlay

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §5, §6.4 (JT-SRF-01)
- **Read this if you are…** building the Bead's windows or the first-run grants

## Context

The Bead must sit over any app, including the top of the keyboard. Android has two window types for this. Read in Android 16 source; phone makers' builds are unchecked **[source]** (research 08 §3.1, log 3–5):

| | Accessibility overlay | App overlay (`SYSTEM_ALERT_WINDOW`) |
|---|---|---|
| Extra grant | None beyond accessibility access | "Display over other apps" |
| Layer | 31; the keyboard is 13, the notification shade 17 | 11, below the keyboard |
| Touches can pass through | Yes, it is trusted | Only at opacity 0.8 or less |
| Hidden by apps that hide overlays | No | Yes |

The Bead needs accessibility access anyway, to type ([0003](0003-insert-through-the-accessibility-input-connection.md)).

## Decision

1. The accessibility service draws every Bead surface as `TYPE_ACCESSIBILITY_OVERLAY`.
2. Just Talk never declares `SYSTEM_ALERT_WINDOW`.
3. No overlay window is ever focusable, half-sheets that people only tap or scroll included. Those close with a Close button or a tap outside, not with Back. A sheet they type in opens in Just Talk's own window. In another project an overlay that took focus ended a web page's editing session (research 14 §4) **[spike S2]**.

Windows and flags: [Android integration](../android-integration.md) §4.

## Consequences

- One grant fewer. Builds installed from a file meet one blocked switch fewer on Android 15 and later **[source]** (research 08 §3.1).
- Nothing hides the Bead for us. Just Talk must hide it by rule in banking, payment, password-manager and meeting apps and when another display is connected; on the lock screen; and, as best it can, in the shade, full-screen video, the camera and games.
- When the service is switched off, the Bead goes with it and cannot say so. A notice (JT-REL-07) and other surfaces (JT-REL-04) must.
- By report, banking apps object mostly to the enabled service, not the overlay (research 11 §3), so this choice does not help there ([0011](0011-bank-mode-owns-the-accessibility-shortcut.md)).

## Revisit when

- **S1:** Google Play refuses the overlay.
- **S2:** a main phone maker's build draws it below the keyboard, or hides it.
- **S8:** TalkBack, Switch Access or Voice Access cannot reach it.

The fallback is the Just Talk keyboard, not an app overlay.

## Alternatives considered

- **App overlay.** A second grant, below the keyboard, hidden by some apps, and unable to type.
- **Overlays attached to an app window (Android 14+)** **[vendor]** (research 08 §3.2). They follow the window, but Android 13 would need separate code.
- **Android's own bubbles.** For conversations only (research 08 §5).
- **Keyboard only.** Loses dictation beside the user's keyboard.

## Open questions for the brief

None at revision 4.
