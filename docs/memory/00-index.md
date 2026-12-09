# 00 Memory Index (always loaded)

**Updated:** 2026-12-09 22:30:00 (promo re-render)
**How it works:** like a skill. This file and `03-rules.md` load every session through `AGENTS.md` and `CLAUDE.md`. The index files below hold one line per item; detail files open only when the task touches them.

## Files

| File | Holds | Read when |
|---|---|---|
| [01-architecture.md](01-architecture.md) | Overview, surfaces, module map | Adding, moving or connecting classes, panels, assets, scripts |
| [02-decisions.md](02-decisions.md) | ADR index with Status and Target, files in `decisions/` | Changing behavior or structure; starting a batch (search `queued`) |
| [03-rules.md](03-rules.md) | Engineering rules and the pre-merge gate | Always loaded |
| [04-current-sprint.md](04-current-sprint.md) | Active goals, project-studio ledger, open items | Session start, before any change |
| [05-backlog.md](05-backlog.md) | Future work by priority | Picking the next task; deferring work |
| `archive/` | Closed sprints and finished or parked runs | History questions only |

## Now

- **Active:** launch run done (L1 to L4); repo public; L4 drafts await the owner word for word
- **Resume:** owner posts L4 drafts in checklist order (`docs/rafael-hub/04-launch-plan.md`, L4); promo re-rendered for TikTok/IG/FB/Threads (D7), owner reviews and posts
- **Queued decisions:** none
- **Open items:** 3 in `04-current-sprint.md`

## Conventions

- **Test data:** the owner's Hisense A4 over adb; captures via `docs/.capture/capture.ps1`
- **Gate:** `.\build.ps1`, then install and check on the TV (no tests or lint yet)

## Writing memory

- **Layers:** index files stay short (00 and 03 under 6 KB, 01, 02, 04, 05 under 10 KB); a line that needs more becomes a link to a detail file.
- **Decisions:** new file `decisions/ADR-NNN-short-name.md` plus one row in `02-decisions.md`.
- **Wrap-up:** update Now, set ADR statuses that shipped, one line per batch in the ledger with detail in `log/`, move finished runs to `archive/`, then `icm_check.py --strict` and the graph rebuild.
