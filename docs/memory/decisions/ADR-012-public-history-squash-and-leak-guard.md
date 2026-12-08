# ADR-012: Publish a squashed history under a noreply author, guarded by a leak hook

**Date:** 2026-12-09 00:20:00 · **Status:** built d7b1900

- **Context:** The private repo's history held the owner's TV IP (8 commits), a Windows user path (3 commits) and the owner's personal email as author of every commit. Going public would publish all of it, and GitHub can serve unreferenced commits by SHA after a force push. The owner chose to prioritize leak prevention (2026-12-09).
- **Decision:** The public `main` starts from one commit of the scrubbed tree, authored `bhurn02 <4716448+bhurn02@users.noreply.github.com>`; this clone uses that identity. `.githooks/pre-commit` blocks private IPs, user folder paths, personal emails, keys and signing or build files (enable with `git config core.hooksPath .githooks`). The full old history is kept privately as `C:\System\rafael-hub-history-backup-2026-12-09.bundle`, outside the repo.
- **Rejected:** releasing the history as is (leaks IP, path, email); rewriting history with filter-repo (keeps the story but every rewritten commit must be checked, and a force push to the same GitHub repo can leave old SHAs reachable).
- **Consequences:** Commit-level history before v1.0 is gone from the public repo; ADRs and the sprint ledger keep the story, and old SHAs in memory files point into the private bundle. On GitHub the old repo was renamed `bhurn02/rafael-hub-archive` (private) and a new `bhurn02/rafael-hub` was created, so old objects cannot be fetched by SHA from the public repo.
