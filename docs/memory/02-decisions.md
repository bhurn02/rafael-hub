# RAFAEL Hub Decisions (index)

**Updated:** 2026-12-08 21:16:41 (Sensei and design batch)
**Read when:** before changing behavior, structure or a rule; before starting a batch (search the Status column for `queued`).
**Detail:** one file per decision in `decisions/`. Open only the rows the task touches. `[inferred]` rows come from the code; their rationale is not recorded.

**Status vocabulary:** `proposed` · `accepted` (in force, nothing pending) · `queued` (accepted, not built; Target names the batch or backlog id, and the row is listed in `00-index.md` "Now") · `built <commit>` · `superseded by ADR-NNN` · `rejected`.

| ADR | Date | Title | Status | Target |
|---|---|---|---|---|
| [ADR-001](decisions/ADR-001-build-without-gradle.md) | 2026-12-08 | Build the APK without Gradle (build.ps1) `[inferred]` | accepted | |
| [ADR-002](decisions/ADR-002-java8-minsdk26-target29.md) | 2026-12-08 | Java 8 bytecode, minSdk 26, targetSdk 29 `[inferred]` | accepted | |
| [ADR-003](decisions/ADR-003-clean-up-over-self-adb.md) | 2026-12-08 | Clean up through the TV's own adbd at 127.0.0.1:5555 `[inferred]` | accepted | |
| [ADR-004](decisions/ADR-004-continue-watching-from-accounts.md) | 2026-12-08 | Continue watching from Stremio and Trakt accounts `[inferred]` | accepted | |
| [ADR-005](decisions/ADR-005-voice-core-prerendered-bitmaps.md) | 2026-12-08 | Voice core drawn live from pre-drawn alpha bitmaps `[inferred]` | accepted | |
| [ADR-006](decisions/ADR-006-original-art-fan-theme.md) | 2026-12-08 | Original artwork and voice only (fan theme) `[inferred]` | accepted | |
| [ADR-007](decisions/ADR-007-sethome-disables-not-uninstalls.md) | 2026-12-08 | Taking Home disables Google TV Home, never uninstalls it `[inferred]` | accepted | |
| [ADR-008](decisions/ADR-008-icm-setup-agents-core.md) | 2026-12-08 | ICM setup with a tool-neutral AGENTS.md core | accepted | |
| [ADR-009](decisions/ADR-009-every-action-speaks-generic-lines.md) | 2026-12-08 | Every action speaks: generic pre-rendered lines, one-slot voice queue | built d3a4176 | |
| [ADR-010](decisions/ADR-010-sensei-japanese-lines.md) | 2026-12-08 | "Call me Sensei": Japanese takes rendered with misaki phonemes | accepted | |
| [ADR-011](decisions/ADR-011-edit-tile-for-favorite-options.md) | 2026-12-08 | EDIT tile ends the favorites row; options through All apps | built 84b6c1c | |
| [ADR-012](decisions/ADR-012-public-history-squash-and-leak-guard.md) | 2026-12-09 | Public history squashed under a noreply author; pre-commit leak guard | built d7b1900 | |
