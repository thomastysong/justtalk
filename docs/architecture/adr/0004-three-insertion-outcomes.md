# 0004. Three insertion outcomes: Inserted, Check it, Kept

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §7.4 (JT-INS-01, -06, -09)
- **Read this if you are…** building verification, Undo, the Done look or Health's counts

## Context

A commit returns nothing, so sending proves nothing ([0003](0003-insert-through-the-accessibility-input-connection.md)). Nor, for the Bead, does reading back through the same connection: one project saw it confirm text in an editor the app had thrown away (research 14 §1) **[spike]**. Terminals and some web pages give no signal at all.

## Decision

| Outcome | Meaning | Offered |
|---|---|---|
| **Inserted** | The app itself showed the change | Undo |
| **Check it** | Text was sent; nothing confirms it | Insert again · Copy |
| **Kept** | Nothing was sent, or the box is proven unchanged | Insert here · Copy · Retry |

Proof of *Inserted*:

- **Bead:** a text-changed event with the matching count of added characters, while the session is still bound to that box; or a separate screen read that finds the new text.
- **Just Talk keyboard:** the editor reports that the cursor moved by the expected length, and a read matches. Undo lasts until the keyboard hands back, normally 3 s later (a starting value).

Limits:

- At most one unconfirmed write per dictation. Another rung needs proof that the first did not arrive, or a tap on Insert again after which a look does not find the text. "No answer" is not proof.
- Very long text goes in as several writes. If one is not confirmed, the rest is *Kept*, and the Bead says which part arrived.
- The verdict normally comes within 0.3 s and never later than 1 s. The text never waits for it.
- "Send issued" is journalled before each write, so recovery never writes twice.

Text sent elsewhere by design has its own words, such as "Copied" (brief §3). A session in which no words were found, nobody spoke or nothing was left to insert has no outcome and counts in no figure (brief §6.3).

## Consequences

- "It lands" becomes three counts the user can see (JT-QA-03).
- The service always receives text-changed events. It ignores them unless an insertion awaits its verdict, and then keeps only time, window and count (JT-PRIV-10).
- Undo, Original, Try another Mode and a fix first read back the text Just Talk typed, and nothing else beyond 40 characters each side of the caret (brief §9).
- Blind spots need rules per kind of box: Chrome's address bar sends no such event, and one project's screen read ran 0.3 s behind (research 14 §4, §6) **[spike S2]**.

## Revisit when

- **S2:** one false *Inserted* or *Kept*. No second write until the evidence rules are fixed.
- **S2:** on the Bead, cursor reports prove as reliable as events, so the subscription can go.
- **S9:** the keyboard's cursor report proves unreliable.
- **T3:** *Check it* exceeds the ceiling S2 set.

## Alternatives considered

- **Two outcomes.** Forces a claim we cannot support, or a double write.
- **Retry until confirmed.** Duplicates text wherever a box cannot confirm.
- **Copy to the clipboard when unsure.** Destroys what the user copied.

## Open questions for the brief

None at revision 4.
