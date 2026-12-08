# ADR-008: ICM setup with a tool-neutral AGENTS.md core

**Date:** 2026-12-08 19:05:18 · **Status:** accepted

- **Context:** The repo is going public for people who use Claude, Cursor, Codex, Grok and other coding agents. (source: launch intake 2026-12-08)
- **Decision:** `AGENTS.md` holds the shared rules; `CLAUDE.md` imports it with `@AGENTS.md` and `.cursor/rules/icm-memory.mdc` points to it. Memory lives in `docs/memory/`. code-review-graph is registered for Claude Code and Cursor (`--no-hooks`, no global Cursor hooks); `.mcp.json` and `.cursor/mcp.json` are git-ignored because they hold machine paths. project-studio writing guardrails are on.
- **Rejected:** CLAUDE.md-only rules (other agents would miss them); committing MCP files (machine paths in a public repo).
- **Consequences:** Each cloner runs `code-review-graph install` themselves; the committed `.claude/settings.json` hooks skip when the tool is missing.
