# ADR-003: Clean up through the TV's own adbd at 127.0.0.1:5555

**Date:** 2026-12-08 · **Status:** accepted · `[inferred]` from the code; no doc records the decision

- **Context:** A normal app cannot force-stop other apps or trim caches, so cleaner apps do little. (source: `app/src/io/rafael/home/AdbSelf.java:29-31`, `MainActivity.cleanUp`)
- **Decision:** RAFAEL speaks the ADB protocol to the TV's own adbd, trusted once via the TV's debugging prompt, and runs force-stop, kill-all and trim-caches. Without trust it falls back to the Hisense optimizer intent or killBackgroundProcesses. (source: `AdbSelf.java`, `MainActivity.java:657-700`)
- **Rejected:** Plain ActivityManager calls only (frees little). Rationale beyond the code comment: not recorded.
- **Consequences:** Needs network debugging on and a one-time Always allow. Works the same on any TV with adbd on 5555.
