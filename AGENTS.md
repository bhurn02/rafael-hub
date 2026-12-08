# RAFAEL Hub: Agent Rules (Claude Code, Cursor, Codex, Grok and other coding agents)

RAFAEL Hub is an Android TV home screen and screensaver themed on Rafael from *That Time I Got Reincarnated as a Slime*. It is plain Java with no Gradle, built and installed from Windows PowerShell over adb. This file is the tool-neutral rule set; `CLAUDE.md` and `.cursor/rules/icm-memory.mdc` point here.

## Mandatory Knowledge Graph Search Protocol
Before reading, grepping or globbing to explore the codebase:
1. **Symbol and impact lookups:** use the `code-review-graph` MCP tools (`query_graph_tool`, `get_impact_radius_tool`, `semantic_search_nodes_tool`) when your tool has them. Each machine registers them itself: `code-review-graph install --platform <claude-code|cursor|...> --no-instructions`.
2. **Architecture and communities:** run `graphify query "<question>"` (or `graphify path "<A>" "<B>"`) for cross-module paths.
3. Neither installed: read `docs/memory/01-architecture.md` (module map) and open only the files it names.

## Required Context & Documentation Hierarchy

### 1. ICM Memory & Code Rules (layered: index loaded, detail on demand)
- `docs/memory/00-index.md` (always)
- `docs/memory/03-rules.md` (always)

Before the first change of a session, read `docs/memory/04-current-sprint.md` and search `docs/memory/02-decisions.md` for `queued` and for the current task. Read `docs/memory/01-architecture.md` and `docs/memory/05-backlog.md` when the task touches structure or priorities, then open only the detail files (`decisions/`, `archive/`) the task needs. `graphify-out/GRAPH_REPORT.md` (if present) for graph context.

### 2. Product Specifications
- `README.md` (what the app does, install, going back to Google TV, voice core API)
- No PRD or user journey exists; the code is the source of truth.

## Building RAFAEL for someone's TV
When a user pastes `PROMPT.md`, follow it: offer the scan or the specs path, back up before any change, reuse `build.ps1`, `install.ps1` and `scripts/restore-home.ps1`, and verify with screenshots from the TV. `THEME.md` holds every color, font, size, layer and voice line needed to rebuild or port the look; it cites the source lines, and the code wins when they disagree.

## Engineering & Architectural Guardrails
- Strictly follow `docs/memory/03-rules.md` before generating any code.
- Plain Java 8 and the Android SDK only: no Gradle, no third-party libraries. `build.ps1` must keep working.
- Never commit `rafael.keystore`, `secrets.properties` or APKs. No home IPs, user paths or watch history in docs or images.
- All art, glyphs and voice stay original; never add the anime's art, lettering or voice.
- **Protected areas:** `scripts/restore-home.ps1` (the way back to Google TV) changes only with a tested restore.
- **Writing discipline:** zero CDN links (fonts are bundled in `app/assets/fonts/`); no em dashes (U+2014) or en dashes (U+2013) in prose, copy, comments or docs; no generic purple or blue AI gradients.
- **Timestamps:** `YYYY-MM-DD HH:mm:ss` in memory files, ADRs and logs.

## Mission & Definition of Done
- Execute tasks aligned with `docs/memory/04-current-sprint.md` and the active branch.
- Preserve the patterns in `docs/memory/02-decisions.md` and the dependencies the knowledge graph shows.
- Done means: `.\build.ps1` succeeds, the change is checked on a TV (`.\install.ps1`), and memory is updated. There are no automated tests or lint yet (BL-QA-001).

## Session Wrap-Up Protocol
Before completing any task or making a git commit, in order:
1. Update core memory files in `docs/memory/`:
   - `00-index.md` "Now": active work, queued decisions, conventions.
   - `04-current-sprint.md`: one line per finished batch or task; finished runs move to `archive/`.
   - `02-decisions.md`: new decisions as `decisions/ADR-NNN-short-name.md` plus one index row; set `built <commit>` on rows that shipped.
   - `01-architecture.md`: structural changes and the module map.
2. Run codebase graph updates at the project root (when installed):
   - `code-review-graph build`
   - `graphify update .`

**Performance Rule:** never run full graph updates during active coding; only once at the final wrap-up.
