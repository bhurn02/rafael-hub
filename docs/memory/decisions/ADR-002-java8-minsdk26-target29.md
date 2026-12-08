# ADR-002: Java 8 bytecode, minSdk 26, targetSdk 29

**Date:** 2026-12-08 · **Status:** accepted · `[inferred]` from the code; no doc records the decision

- **Context:** Target device is a Hisense A4 (Android 11, ARMv7, 2 GB RAM); the app should run on Android 8.0 and newer. (source: `README.md`, `app/AndroidManifest.xml:7`)
- **Decision:** Compile with `javac --release 8`, `d8 --min-api 26`; manifest minSdkVersion 26, targetSdkVersion 29. (source: `build.ps1`, `app/AndroidManifest.xml:7`)
- **Rejected:** Rationale for targetSdk 29 is not recorded in the project's docs.
- **Consequences:** Newer Java language features are unavailable. Runs on Android TV 8.0+.
