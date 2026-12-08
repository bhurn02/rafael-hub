**Moved:** 2026-12-08 19:02:43 from docs/memory/04-current-sprint.md, verbatim. Parked: D4 folds into `launch` L2.

# Current sprint

## project-studio

- **Started:** 2026-12-08 16:18:04
- **Mode / track:** docs / n/a · deliverable: README · vibe: 1 Visual · visuals: live TV captures over ADB (scripted, re-shootable)
- **Output:** `README.md` (repo root), assets in `docs/assets/`, capture script in `docs/.capture/`
- **Stack:** Android TV app, plain Java (no Gradle), `build.ps1` (aapt2, javac, d8, zipalign, apksigner), PowerShell install and restore scripts, Kokoro TTS voice assets
- **Inputs:** no PRD, no `03-user-journey.md`, no `DESIGN.md`, no audit report; existing `README.md` (95 lines) is a lead, the code is the judge
- **Binding constraints:** no em or en dashes, no CDN links, no blue or purple AI gradients, timestamps `YYYY-MM-DD HH:mm:ss`
- **Companions found:** product-marketing, copywriting, cro, dx-fact-check, stop-slop, copy-editing, webapp-testing
- **ICM:** not set up (no `CLAUDE.md`, Cursor rule or other memory files); `icm-setup` suggested after this run

| Batch | Status | Note |
|---|---|---|
| D1 Ground | done | `.claude/product-marketing-context.md` + skeleton below; product-marketing found, positioning drafted inline from code (no new questions needed) |
| D2 Draft | done | 2026-12-08 16:23:12: `README.md` rewritten in Vibe 1 (command CTA, hero GIF, before and after table, quickstart, Mermaid, capabilities, screen sections, config, going back, voice core, repo map, FAQ); `docs/.capture/capture.ps1` (ADB screencap + screenrecord to GIF); copywriting and cro applied inline |
| D3 Render and fact-check | done | 2026-12-08 16:42:14: 7 PNGs + `demo.gif` (25 s: Favorites, hold OK listening, screensaver; 8.5 MB) rendered over ADB; nav fixed (Left on All apps escapes to Recent); asset check clean; labels confirmed on screen (Inputs states, CFG toggles, NO KEY, Speak now); Clean up shot left as TODO(capture) (force-stops apps) |
| D4 Polish and package | open | |

**Factual skeleton (D1):**
- Prereqs: Windows PowerShell; JDK with `javac` on PATH (`build.ps1:31`); Android SDK in `%LOCALAPPDATA%\Android\Sdk` with `build-tools;34.0.0` and `platforms;android-34` (`build.ps1:4-9`); Python 3 (`tools/add_assets.py`); adb at `%LOCALAPPDATA%\Android\platform-tools\adb.exe` (`install.ps1:8`, note: not under `Sdk\`); TV with network debugging, `-Tv` param everywhere (an IP default was removed in L3a)
- Commands: `.\build.ps1` · `.\install.ps1 [-SetHome] [-Screensaver] [-Tv]` · `.\scripts\restore-home.ps1 [-Uninstall] [-Tv]` · `.\scripts\record.ps1 [-Seconds] [-Tv] [-Out]` · `adb shell am start -n io.rafael.home/.MainActivity --es rafael_action clean|adbkey` (`MainActivity.handleAction`)
- Config: `secrets.properties` (git-ignored) keys `trakt.client_id`, `trakt.client_secret`, `tmdb.key` (`secrets.properties.example`, `Watch.secret`)
- App: `io.rafael.home`, minSdk 26, targetSdk 29, versionName 1.0 (`app/AndroidManifest.xml`); HOME + LEANBACK_LAUNCHER activity, `RafaelDream` screensaver service
- Mermaid nodes: MainActivity, VoiceCore, Audio, Listen, Watch, AdbSelf, RafaelDream, Hud/Tile; external: adbd `127.0.0.1:5555`, `api.strem.io` + `link.stremio.com`, `api.trakt.tv`, TMDB, Android SpeechRecognizer, TvInputManager
- Remote keys: hold OK (talk, or app options in All apps), Menu (app options / settings), Back, Home (top) (`MainActivity.dispatchKeyEvent`, `onKeyDown`, `onNewIntent`)

**Visual slots:** all rendered by `docs/.capture/capture.ps1` into `docs/assets/`, used in `README.md`
- `demo.gif` (hero, 8 s screenrecord, ffmpeg palette GIF) · `shared-home-01-top.png` · `shared-home-02-app-options.png` (Menu on first favorite) · `shared-home-03-recent.png` (Down x2) · `shared-inputs-01-list.png` · `shared-config-01-settings.png` · `shared-clean-up-01-result.png` (really runs Clean up; `-SkipCleanUp` to omit) · `shared-screensaver-01-clock.png` (not used in README yet; drop if D3 does not place it)
**UNVERIFIED / TODO(verify) for D3:**
- confirmed: Down from the first favorite lands on All apps (Left there drops to Recent, so the script no longer presses it)
- confirmed: `Somnambulator` starts RafaelDream on this TV
- confirmed: Recent shows app banners only; Continue watching is unlinked, so no watch history in the shots
- open: `shared-clean-up-01-result.png` (TODO(capture) in README)
**Open items:** no LICENSE file (README says all rights reserved); `.claude/product-marketing-context.md` is a local working file, already committed in D1
