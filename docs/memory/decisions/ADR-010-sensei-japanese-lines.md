# ADR-010: "Call me Sensei" plays Japanese takes rendered with misaki phonemes

**Date:** 2026-12-08 21:16:41 · **Status:** accepted

- **Context:** The owner wanted Rafael to address them as 先生 in Japanese. Kokoro's espeak-ng front end reads kanji as "Chinese letter" and garbles kana (おかえりなさい came out "okeɽinsi"). (source: owner prompt 2026-12-08, phoneme test)
- **Decision:** An optional setting (`Audio.SENSEI`, off by default). When on, `Audio.play` uses `<id>_ja.ogg` if it exists, else the English clip. Seven takes: boot, analysis, report, clean, not_heard, plus cleaning and clean_partial (added 2026-12-08 23:12:40 so "take over" and "clean up" stay Japanese end to end; the owner heard English mid take over). Every `_ja` clip needs a row in `voice/env.txt` (RMS per 800-sample frame at 24 kHz over the peak, 2 decimals), or `Audio.play` falls back to English. Voice Kokoro `jf_alpha`; phonemes from misaki `JAG2P` (OpenJTalk) fed to Kokoro with `is_phonemes=True`. Captions stay English. Text and phonemes in `tools/voice-lines-ja.json`.
- **Rejected:** espeak-ng Japanese (unintelligible); edge-tts neural voices (online service, redistribution terms unclear); "Rimuru-sama" (assumes the user is Rimuru, ties the app to the character's name, ADR-006).
- **Consequences:** Rendering Japanese needs a separate venv with `misaki`, `pyopenjtalk-plus`, `fugashi`, `unidic-lite`, `jaconv`, `mojimoji` (Python 3.12). Not yet heard on the TV.
