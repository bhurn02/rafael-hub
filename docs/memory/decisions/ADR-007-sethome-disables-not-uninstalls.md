# ADR-007: Taking Home disables Google TV Home, never uninstalls it

**Date:** 2026-12-08 · **Status:** accepted · `[inferred]` from the code; no doc records the decision

- **Context:** On the Hisense A4 Google TV Home takes Home back from any other launcher. (source: `install.ps1:14-17`)
- **Decision:** `install.ps1 -SetHome` sets the HOME role and runs `pm disable-user` on `com.google.android.tvlauncher`; `scripts/restore-home.ps1` re-enables it and Backdrop. (source: `install.ps1`, `scripts/restore-home.ps1`)
- **Rejected:** Uninstalling updates of the stock launcher. Rationale beyond the code comment: not recorded.
- **Consequences:** Fully reversible from a PC or from the TV's settings; order matters when removing RAFAEL without a PC (README).
