# ADR-009: Every action speaks, with generic pre-rendered lines and a voice queue

**Date:** 2026-12-08 20:32:32 · **Status:** accepted

- **Context:** The owner asked that every command and option answer out loud (Force stop only showed text), and that "Rafael, take over" really clean up. Clips are rendered offline with Kokoro `af_heart`, so they cannot say app names that change per TV. Back-to-back lines (take over, then clean up) talked over each other. (source: owner prompts 2026-12-08)
- **Decision:** The caption carries the specifics ("Anilab stopped."); the voice says a generic line with the same meaning ("Application stopped."). `MainActivity.speak` shows and speaks, `voice` speaks for panel actions, `notice` hides its caption when the voice is off. `Audio.say` queues one line behind the one playing (latest wins); `stopVoice` drops it. "take over" runs analysis then Clean up; "scan" and "analyze" only report.
- **Rejected:** On-device TTS (Android's engine sounds unlike `af_heart` and varies by TV); one clip per app (unbounded); interrupting the current line (cut off the take-over acknowledgement).
- **Consequences:** 45 clips (1.5 MB) in `app/assets/voice/`; a new line needs its text in `tools/voice-lines.json`, a Kokoro render and an `env.txt` row (RMS per 800 samples at 24 kHz over the clip peak).
