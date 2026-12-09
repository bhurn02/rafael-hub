# RAFAEL Theme Spec

> **Notice.** This file is the design spec. An agent can rebuild the RAFAEL look on another Android TV, or port it to another platform, from this page and the assets it names.

Every value here is copied from the source files it cites. When a value and the code disagree, the code wins: fix this file.

## 1. What must stay true

1. **The voice core leads.** Every screen keeps the animated core visible behind the UI. Tiles stay dimmed until focused. (`MainActivity.java`, `VoiceCore.java`)
2. **Rafael speaks in tags.** On-screen captions and the log use **Notice**, **Answer**, **Report**, **Warning** and **Tip**. (`MainActivity.notice`, `showSub`)
3. **Original only.** The glyphs are an invented script generated from a seed, and the voice is the synthetic Kokoro `af_heart` (`jf_alpha` for the optional Japanese lines). Never use the anime's art, lettering, logos or voice actors. (ADR-006)
4. **Light on old TVs.** Draw geometry once into alpha bitmaps and only rotate them per frame (about 30 fps). No video decoder, no per-frame path building. (`VoiceCore.java:20-23`, ADR-005)
5. **Reversible.** Nothing on the TV is uninstalled. Every change has an undo. (`install.ps1`, `scripts/restore-home.ps1`)

## 2. Canvas

- Design size **1920x1080**; every position below is in those units and scaled to the screen. (`MainActivity.at`, `Hud.px`)
- Background `#02090B` under the core. (`MainActivity.build`)
- The core sits at **(960, 360)** at scale **0.7** on the home screen. (`new VoiceCore(this, 960, 360, 0.7f, ...)`)

## 3. Color

The same colors and fonts ship as [`design/tokens.css`](design/tokens.css) and [`design/tokens.json`](design/tokens.json) for reuse in other projects.

HUD (text, lines, panels), from `Hud.java`:

| Token | Value | Use |
|---|---|---|
| `LINE` | `#3DFFE5` | Teal lines, focus brackets, caption bars |
| `LINE_SOFT` | `#3DFFE5` at 28% | Quiet borders |
| `HOT` | `#DCF9F5` | Bright highlights |
| `GOLD` | `#FFC53D` | Tips, the Uninstall action, warnings that matter |
| `TEXT` | `#E6FBFF` | Primary text |
| `MUTED` | `#9FC9D3` | Secondary text |
| `DIM` | `#7FA9B3` | Hints and labels |
| `PLATE` | `#010810` at 78% | Panel backgrounds |

Voice core ("Ultimate gold"), from `VoiceCore.java`:

| Token | Value | Use |
|---|---|---|
| `GOLD` | `#FFB31F` | Diamond, rays, rings |
| `HOT` | `#FFE9A8` | Inner diamond, glyph strips, tiny ring |
| `TEAL` | `#52D7E8` | Outer glyph band |
| `WHITE` | `#FFFDF4` | Core light |
| Ground | `#5A2A06` to `#2A1003` to `#0B0502`, radial from the core | Warm backdrop |
| Light spots | teal `#28C8BE`, `#28AADC`, `#28C8AA` and amber `#FFAA3C`, `#FFD278`, `#FFBE5A`, 40 to 50% alpha, blurred | Six soft bokeh spots at fixed screen fractions |

`web/voice-core/voice-core.js` also ships a **teal** ("Wise One") palette.

## 4. Type

Bundled in `app/assets/fonts/` (SIL Open Font License). Never load them from a CDN.

| Role | Font | Example |
|---|---|---|
| Title "RAFAEL", large numbers | Rajdhani Light | 64 sp title with wide letter spacing |
| Body, captions | Rajdhani Medium | 28 sp caption text |
| Tile and section labels | Rajdhani SemiBold | 21 to 25 sp tile names, 22 sp RECENT |
| Status, codes, hints | Share Tech Mono | 13 to 20 sp, letter spacing 0.15 to 0.2 |

(`Hud.java:32-35`, `MainActivity.build`, `appTile`)

## 5. The voice core recipe

Layers from back to front. Radius in design units around the core; rotation in degrees per second (`t` in seconds). (`VoiceCore.java:118-232`)

| Layer | Shape | Color | Motion |
|---|---|---|---|
| Ground | Warm radial plus six light spots, blurred once at half size | see Color | static |
| Band | Glyph ring at r 650, glyph scale 2.7 | `TEAL` at 55% | -1.2 deg/s |
| Statics | Circles at r 560 and 720 (thin), r 296 and 366 (glow) | `GOLD` | static, brighter with voice |
| Rays 1 and 2 | Two ray fans, each line with a light streak shooting outward | white, `GOLD` | +1.5 and -2.25 deg/s, brighter with voice |
| Triangles A | Two triangles at r 520 (hexagram) | `GOLD` | +4 deg/s |
| Triangles B | Two triangles at r 430 | `GOLD` | -6 deg/s |
| Diamond | Diamond r 400 (gold stroke, dark fill) and r 344, side chevrons, four glyph strips | `GOLD`, `HOT` | breathes 1.25% over 7 s |
| Inner ring | Glyph ring at r 331 | `GOLD` | +4 deg/s |
| Tiny ring | Glyph ring at r 470, glyph scale 0.42 | `HOT` | -6 deg/s |
| Halo | Radial white to amber, r 260 | white to `#FF961E` | scales 0.9 + 0.35 x loudness |
| Core | Two uneven 14-sided rings (r 158 and 140) around a starburst, drifting petals | white, gold | +25.7 deg/s, scales 0.94 + 0.2 x loudness |

- **Glyphs:** 26 invented glyphs from a seeded generator (`seed = 7`, LCG `seed * 9301 + 49297 mod 233280`). Same recipe in `web/voice-core/voice-core.js`. (`VoiceCore.Glyphs`)
- **Loudness drives everything:** `amp` eases toward `0.2 + 0.8 x level` while Rafael speaks, and idles at `0.15 + 0.1 sin(1.3 t)`. Level comes from `app/assets/voice/env.txt`, each clip's loudness at 30 fps. (`VoiceCore.onDraw`, `Audio.level()`)
- **Listening (hold OK)** fakes a level of `0.3 + 0.22 sin(4.2 t) + 0.1 sin(11 t)` so the core breathes faster. (`MainActivity.build`)

## 6. Home layout

| Element | Position (x, y, w, h) | Notes |
|---|---|---|
| Title "RAFAEL" and subtitle | top left | Rolls in letter by letter on start |
| Chips: MEMORY FREE, STORAGE FREE, LINK, SYSTEM | (110, 190 + i x 78, 250, 68) | Live values; the only place the numbers appear |
| Clock and status (SYSTEM NOMINAL / ATTENTION REQUIRED) | top right | |
| RAFAEL // LOG | right, 300 wide, top 190 | Last five lines Rafael said or heard, each with an HH:mm:ss stamp and its tag; the hold-OK tip below |
| Favorites row | label (0, 652), row (0, 688, 1920, 160), centered | Up to 8 apps, dimmed until focused, then an "EDIT" tile ("+ ADD" when empty) that opens All apps |
| App row | (420, 880, 1096, 60) | All apps, Inputs, Clean up, Settings, Rafael |
| Hint | (0, 984) | DOWN FOR RECENT · CONTINUE WATCHING |
| RECENT | label (110, 1090), row (110, 1130, 1700, 160), below the screen until Down | Up to 7 recent apps |
| CONTINUE WATCHING | label (110, 1326), row (110, 1370, 1700, 320) | Posters from Stremio and Trakt |
| Caption bar | bottom center, 48 margin | Four level bars, tag, text |

The rows start below the core's lower point (y 640) so the core stands clear. Pressing Down slides the whole page up to Recent; Home brings focus back to the first favorite. Panels (All apps, App options, Inputs, Rafael settings) are plates titled `RAFAEL // <NAME>` with a mono hint line such as `OK TOGGLE · BACK CLOSE`. (`MainActivity.java:280-372`, `showInputs`, `showConfig`)

## 7. Sound and voice

| Asset | Where | What |
|---|---|---|
| Sound effects | `app/assets/sfx/`: `boot`, `lock`, `move`, `notice`, `warn` (`.ogg`) | Generated by `tools/make_sfx.py`; `move` on focus, `lock` on launch |
| Voice lines | `app/assets/voice/*.ogg`, text in `tools/voice-lines.json` | Kokoro TTS, voice `af_heart`, speed 1.0 |
| Sensei lines | `app/assets/voice/<id>_ja.ogg`, text and phonemes in `tools/voice-lines-ja.json` | Kokoro `jf_alpha`; phonemes from misaki `JAG2P` (OpenJTalk), never espeak-ng, which reads kanji as "Chinese letter". Played instead of `<id>` when **Call me Sensei** is on |
| Spoken names | `app/assets/voice/names/`, list in `tools/voice-names.json` | Tile, setting and app names read on focus |
| Loudness | `app/assets/voice/env.txt` | Per-clip loudness at 30 fps, drives the core |

Voice lines (from `tools/voice-lines.json`): "System online. Welcome back." · "Notice. Available memory is below two hundred megabytes. Closing background apps is recommended." · "Warning. Storage is almost full. Only three hundred megabytes remain." · "Warning. System instability detected. An app has stopped responding. A restart is advised." · "Notice. Network connection lost. Attempting to reconnect." · "Notice. Network connection restored." · "Launching Stremio." (and Nuvio, YouTube, Bilibili) · "Resuming where you left off." · "Clean up complete. Background apps closed, memory reclaimed." · "Affirmative. Initiating home screen analysis." and 32 generic action lines (search, settings, inputs, favorites, force stop, app info, uninstall, accounts, listening errors).

Every action speaks. The caption shows the specific text ("Anilab stopped."), the voice says a generic line with the same meaning ("Application stopped."), so no clip has to name an app. `MainActivity.speak` shows and speaks; `voice` speaks for actions whose result is a panel. Rafael never talks over herself: a line asked for while another plays waits for it, and only the newest waiting line is kept (`Audio.say`).

To add a line: append it to `tools/voice-lines.json`, render it with Kokoro `af_heart`, compute its loudness envelope at 30 fps into `env.txt` (RMS per 800 samples at 24 kHz, divided by the clip's peak, two decimals), and rebuild.

To add a Sensei take for line `<id>`: append `<id>_ja` to `tools/voice-lines-ja.json` with phonemes from misaki `JAG2P`, render them with Kokoro `jf_alpha` and `is_phonemes=True`, trim the silence, level it to the other takes (about -19 dB mean), and add its `env.txt` row. Without that row `Audio.play` falls back to the English clip. Takes so far: `boot`, `analysis`, `report`, `cleaning`, `clean`, `clean_partial`, `not_heard`.

## 8. Porting notes

- **Another Android TV:** use the app as is. Only the scripts' `-Tv` address and, on some brands, the stock launcher package `install.ps1 -SetHome` disables, change.
- **A browser-based TV (Samsung Tizen, LG webOS):** not built. `web/voice-core/` is a dependency-free web copy of the core and the natural starting point. Help wanted.
- **Another screen size:** keep the 1920x1080 design units and scale.
