# RAFAEL Hub Architecture

**Product:** RAFAEL Hub · an Android TV home screen and screensaver themed on Rafael (That Time I Got Reincarnated as a Slime), with a live voice core, spoken navigation and a real Clean up (source: `README.md`)
**Updated:** 2026-12-08 19:02:43 (project-studio icm-setup)
**PRD:** none · **Journey:** none · **README:** `README.md`
**Read when:** before a change that adds, moves or connects classes, panels, assets or scripts.

---

## Product Priorities (north star)

1. Feel like Rafael: the voice core leads every screen and reacts to Rafael's voice (source: `VoiceCore.java`, `Audio.java`)
2. Light on a 2 GB TV: bitmap-rotated animation, real memory clean up (source: ADR-003, ADR-005)
3. Reversible: nothing uninstalled, one command back to Google TV (source: ADR-007)

## 1. Surfaces and Routes

| Surface | Entry | Audience | Status |
|---|---|---|---|
| Home screen (Favorites, app row, Recent, Continue watching) | `MainActivity` (HOME + LEANBACK_LAUNCHER) | TV viewer | shipped |
| Panels: All apps, App options, Inputs, Rafael settings, Stremio and Trakt link | `MainActivity.showAllApps`, `showAppOptions`, `showInputs`, `showConfig`, `showStremioLink`, `showTraktLink` | TV viewer | shipped |
| Talk to Rafael (hold OK) | `Listen.java`, `MainActivity.command` | TV viewer | shipped |
| Screensaver | `RafaelDream` (DreamService) | TV viewer | shipped |
| PC actions | `am start ... --es rafael_action clean|adbkey` | owner | shipped |
| Web voice core | `web/voice-core/` | web developers | shipped |

(source: `app/AndroidManifest.xml`, `app/src/io/rafael/home/MainActivity.java`)

## 2. Stack

- **App:** plain Java 8 on Android (minSdk 26, targetSdk 29), no Gradle, no third-party libraries (source: `build.ps1`, `app/AndroidManifest.xml`)
- **Build and deploy:** Windows PowerShell scripts over adb (`build.ps1`, `install.ps1`, `scripts/*.ps1`); Python 3 for `tools/` (source: `build.ps1`, `tools/`)
- **Assets:** Rajdhani and Share Tech Mono fonts, generated OGG sound effects, Kokoro TTS voice lines with loudness envelopes (source: `app/assets/`, `tools/make_sfx.py`, `tools/voice-lines.json`)
- **External services:** api.strem.io, link.stremio.com, api.trakt.tv, api.themoviedb.org (source: `Watch.java`)

## 3. Code Structure

```text
app/src/io/rafael/home/   MainActivity (home, panels, commands), VoiceCore, Audio, Listen, Watch, AdbSelf, RafaelDream, Hud, Tile
app/assets/               fonts/, sfx/, voice/ (lines, names, env.txt)
app/res/                  banner and icon drawables
tools/                    add_assets.py, make_sfx.py, voice line and name lists
scripts/                  restore-home.ps1, record.ps1, tv.ps1 (shared: finds adb, picks the TV)
web/voice-core/           dependency-free web copy of the voice core
design/                   mockup canvases (.dc.html)
video/                    retired pre-rendered background, kept for reference; video/promo/ renders the Reels promo (BL-MKT-001)
docs/                     README assets, capture script, memory
```

## Module map

| Module | Holds | File |
|---|---|---|
| Home and panels | layout, focus, overlays, commands, Clean up | `MainActivity.java` |
| Voice core | geometry bitmaps, rotation, pulse | `VoiceCore.java` |
| Sound and voice | sfx, voice lines (one-slot queue, never overlap; `_ja` takes when Sensei is on), loudness level, settings flags | `Audio.java` |
| Listening | SpeechRecognizer wrapper | `Listen.java` |
| Continue watching | Stremio and Trakt clients, TMDB posters | `Watch.java` |
| Self ADB | ADB protocol client to 127.0.0.1:5555 | `AdbSelf.java` |
| Screensaver | DreamService with core and clock | `RafaelDream.java` |
| HUD helpers | fonts, colors, text, plates | `Hud.java`, `Tile.java` |

## 4. Related Memory & Specs

- Decisions: `docs/memory/02-decisions.md` · Rules: `docs/memory/03-rules.md` · Sprint: `docs/memory/04-current-sprint.md` · Backlog: `docs/memory/05-backlog.md`
- README visuals: `docs/assets/`, re-shot by `docs/.capture/capture.ps1`
