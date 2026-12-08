# RAFAEL Hub Engineering & ICM Memory Workflow

@AGENTS.md

## Mandatory Knowledge Graph Search Protocol
Before using `Read`, `Grep`, `Glob`, or `Bash` to explore the codebase:
1. **Sub-second Symbol & Impact Lookups:** Use `code-review-graph` MCP tools (`query_graph_tool`, `get_impact_radius_tool`, `semantic_search_nodes_tool`) to trace function callers, data access, and blast radius.
2. **Macro Architecture & Communities:** Run `graphify query "<question>"` via Bash for community relationships, architectural dependencies, or cross-module paths (`graphify path "<A>" "<B>"`).

## Required Context & Documentation Hierarchy
Read the active project memory and specification files before modifying code:

### 1. ICM Memory & Code Rules (layered: index loaded, detail on demand)
@docs/memory/00-index.md
@docs/memory/03-rules.md

Before the first change of a session, read `docs/memory/04-current-sprint.md` and search `docs/memory/02-decisions.md` for `queued` and for the current task. Read `docs/memory/01-architecture.md` and `docs/memory/05-backlog.md` when the task touches structure or priorities.

The rest of the hierarchy, the guardrails, the Definition of Done and the wrap-up steps are in `AGENTS.md` (imported above), shared with Cursor, Codex and other agents.

### 2. Product Specifications
- `README.md` (no PRD or user journey; the code is the source of truth)

## Engineering & Architectural Guardrails
- Strictly follow `docs/memory/03-rules.md` before generating any code.
- Plain Java 8 and the Android SDK only (no Gradle, no libraries); see `AGENTS.md`.
- **Protected areas:** `scripts/restore-home.ps1`.
- **Timestamps:** write `YYYY-MM-DD HH:mm:ss` in memory files, ADRs, and logs.

## Mission & Definition of Done
- Execute tasks strictly aligned with `docs/memory/04-current-sprint.md` and the active branch scope.
- Done means: the gate passes (`.\build.ps1`, then install and check on the TV; no tests or lint yet), and memory is updated.

## Session Wrap-Up Protocol
Before completing any task or making a git commit, execute in order:
1. Update core memory files in `docs/memory/` (`00-index.md` Now, `04-current-sprint.md`, `02-decisions.md`, `01-architecture.md`), as `AGENTS.md` lists.
   - Check: `python <project-studio-dir>/scripts/icm_check.py --strict` (memory rows must be ok).
2. Run codebase graph updates at the project root:
   - `code-review-graph build`
   - `graphify update .`

**Performance Rule:** NEVER run full graph updates during active coding. Only run them once during the final wrap-up step.
