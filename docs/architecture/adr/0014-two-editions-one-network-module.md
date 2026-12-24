# 0014. Two store editions, one network module

- **Status:** Proposed (draft for review); the owner decides D9
- **Owner document:** [design brief](../../00-design-brief.md) §10.1 (JT-PRIV-02, -03, -11), §17 (D9)
- **Read this if you are…** adding network code or building a release

## Context

Model downloads and your-key engines need the internet. Some people want proof that nothing can leave. An "offline only" switch is a promise kept by our code; a missing internet permission is enforced by Android.

## Decision

1. One code base builds two Google Play listings: the main edition, and the offline edition (M3), which has no internet permission.
2. One module, `:core:net`, holds the only HTTP client. It checks "offline only" and the destination, and counts what is sent. Google Play's libraries, for models and purchases, are the one door beside it.
3. The offline edition is built without that module, your-key engines, the phone's recogniser, webhooks and team pack addresses.
4. Its models come from store asset packs or a file. It is free, and leaves out the Pro tools if a purchase cannot work without the permission.
5. Its build fails if the permission or an HTTP library appears.

Rules: [overview](../overview.md) §3 and §10; [privacy](../data-privacy-security.md) §8.

## Consequences

- Receipts rest on what the module counted, not on an engine's report.
- Each release has two listings to declare and test.
- Android's backup still exists. In the offline edition it starts off.

## Revisit when

- **L4:** Google Play refuses the second listing, or asset packs cannot carry the models.
- **S1:** the billing pre-flight settles whether purchases work without the permission.
- A network capture shows a destination missing from the published table (JT-PRIV-11).

## Alternatives considered

- **One edition with a switch.** The switch stays, but it asks for trust.
- **An offline build outside Google Play.** Such apps trip extra bank checks (research 11 §3.2) and Android blocks (research 08 §6.2).
- **Network code in each feature.** Nowhere to check everything.
- **Two code bases.** They drift apart.

## Open questions for the brief

None at revision 4.
