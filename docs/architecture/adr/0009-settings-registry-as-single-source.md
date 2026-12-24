# 0009. Declare every setting once, in one registry

- **Status:** Proposed (draft for review)
- **Owner document:** [design brief](../../00-design-brief.md) §11.1 (JT-STU-11), JT-MODE-07
- **Read this if you are…** adding a setting, or building Settings, Modes, export or automation

## Context

Search, reset, "changed from default", presets, files and automation must cover every setting, and a setting can hold a value at four levels. Written by hand, each of those features would keep its own list, and the lists would drift. Some settings can also do harm if a shared file changes them silently.

## Decision

1. Every setting is declared once: id, type, range, default, depth, allowed levels, whether it is a red switch, whether it exports. The schema is in [Modes and customisation](../../product/modes-and-customization.md) §9.
2. Screens, search, "changed from default", reset, export files, import checks and the automation "set" action are generated from the declarations.
3. One resolver applies the order: this dictation → App Rule → Mode → global. Permission-like settings need every level to allow.
4. Red switches never change through a preset, or through an import unless you tick them yourself, and always confirm when switched on.
5. The database holds the values and is the source of truth. The config folder is a mirror. DataStore holds operational facts only, never a setting.

It ships in M1a, before there are many settings to convert.

## Consequences

- Adding a setting is one declaration, and it is searchable, resettable and exportable at once.
- A setting id is a public contract. It is never reused, and renaming one needs a tested migration.
- Published ranges can widen and never narrow.
- The build fails if code reads an undeclared setting.
- Generated screens can look dull. Screens that need a picture, such as the Bead's look, are laid out by hand but take every control from the registry.

## Revisit when

No spike covers this. Review it at the M2 scope freeze, and reopen it if:

- more than five settings (a proposed limit) need behaviour the schema cannot express;
- people fail T13 because of generated screens;
- opening the database makes the Bead miss its 200 ms (a starting value) to appear ([Bead spec](../../ux/bead-spec.md) §10). The cost is not established; measure it in M1a, before the Bead depends on it.

## Alternatives considered

- **Hand-written screens and lists.** Faster at first; the lists drift apart.
- **Files as the source of truth.** Attractive to experts, but Android gives users no access to an app's private files, and edits could bypass the red switches.
- **Settings sent from a server.** There is no server, and quality never changes silently (JT-ENG-05).

## Open questions for the brief

None at revision 4.
