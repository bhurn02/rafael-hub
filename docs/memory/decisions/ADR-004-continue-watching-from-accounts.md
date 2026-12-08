# ADR-004: Continue watching from Stremio and Trakt accounts

**Date:** 2026-12-08 · **Status:** accepted · `[inferred]` from the code; no doc records the decision

- **Context:** Android exposes Watch Next resume rows to the system launcher only. (source: `README.md` Continue watching, `Watch.java` header)
- **Decision:** Read Stremio's library via a device-linked session key (link.stremio.com) and Trakt playback via OAuth device code; TMDB supplies posters for Trakt items. Keys live in git-ignored `secrets.properties` packed into the APK. (source: `Watch.java:74-203`, `build.ps1`, `secrets.properties.example`)
- **Rejected:** Reading Watch Next directly (blocked for non-system launchers).
- **Consequences:** Each builder needs their own Trakt and TMDB keys. Other streaming apps are not covered.
