# ADR-001: Build the APK without Gradle (build.ps1)

**Date:** 2026-12-08 · **Status:** accepted · `[inferred]` from the code; no doc records the decision

- **Context:** A small Android TV app built on a Windows PC with only the SDK build tools. (source: `build.ps1`, commit 9709b4f)
- **Decision:** `build.ps1` runs aapt2, javac, d8, zipalign and apksigner directly; assets are added by `tools/add_assets.py` because aapt2 on Windows stores backslash paths. (source: `build.ps1:1-25`)
- **Rejected:** Gradle and Android Studio projects. Rationale: not recorded in the project's docs.
- **Consequences:** No dependency resolution: no third-party libraries. Builds need build-tools 34.0.0 and platform 34 at fixed paths. Only Windows PowerShell is supported as written.
