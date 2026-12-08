# ADR-011: An EDIT tile ends the favorites row and opens All apps for app options

**Date:** 2026-12-08 22:55:19 · **Status:** built 84b6c1c

- **Context:** On the home screen, Menu on a favorite opened its app options. The Hisense A4 takes Menu for its own system panel, so favorites had no way into options there, and the hint "MENU FOR OPTIONS" was wrong. Holding OK on home already means "talk to Rafael". (source: on-TV test 2026-12-08, BL-UI-004)
- **Decision:** The tile at the end of the favorites row is always shown: "+ ADD" with no favorites, "EDIT" otherwise (it used to vanish at 8). It opens All apps on the favorite last focused, where holding OK opens app options. Hints read "FAVORITES · EDIT FOR OPTIONS" and "ALL APPS · HOLD OK FOR OPTIONS". Menu still works on remotes that pass it through. Spoken name `fav_edit` ("Edit favorites."), listed in `tools/voice-names.json`.
- **Rejected:** hold OK on a favorite for options (breaks "hold OK anywhere to talk"); a longer hold for options (two hold lengths are hard to learn and to time); Up or Left on a favorite (hidden, collides with D-pad focus moves).
- **Consequences:** Options for a favorite take two presses more than Menu did. The row's ends hold focus (Right past EDIT used to fall to Continue watching), so `capture.ps1` reaches EDIT with Right x8. `fav_edit` rendered with `kokoro_onnx` 0.6.1 (`kokoro-v1.0.onnx`), trimmed and leveled to the other names (about -19 dB mean). Checked on the Hisense A4 2026-12-08 23:06:12.
