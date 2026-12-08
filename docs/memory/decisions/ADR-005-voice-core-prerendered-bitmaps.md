# ADR-005: Voice core drawn live from pre-drawn alpha bitmaps

**Date:** 2026-12-08 · **Status:** accepted · `[inferred]` from the code; no doc records the decision

- **Context:** A 2 GB ARMv7 TV must animate the core smoothly behind the home screen. (source: `README.md`, `VoiceCore.java`)
- **Decision:** Rings, rays, diamond and hexagram are drawn once into small alpha-only bitmaps and only rotated each frame; the pulse follows each voice clip's loudness at 30 fps from `app/assets/voice/env.txt`. The old pre-rendered background video was retired. (source: `README.md` What's inside, `video/retired/BgVideo.java`)
- **Rejected:** A pre-rendered background video (`video/bg.html`, `render.mjs`), kept for reference.
- **Consequences:** Animation cost is a few bitmap rotations per frame. `web/voice-core/` mirrors the same recipe for the web.
