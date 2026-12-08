# Design source: Rafael HUD

> **Notice.** This folder is the design behind RAFAEL Hub, kept in the repo so it can inspire other projects: a Claude theme, a desktop widget, a web dashboard, another TV.

![The RAFAEL home screen on a TV](../docs/assets/shared-home-01-top.png)

## What is here

| File | What it is | Opens with |
|---|---|---|
| `tokens.css` | Colors, fonts and three small classes (plate, tag, hint) as CSS custom properties | Any web project: `<link rel="stylesheet" href="design/tokens.css">` |
| `tokens.json` | The same values as JSON, for theme files, Figma plugins or app code | Anything that reads JSON |
| `Main.dc.html` | The home screen mockup (1920x1080): HUD, favorites, panels, screensaver states | The claude.ai design canvas (see below) |
| `VoiceCore.dc.html` | The voice core mockup (1920x1080) | The claude.ai design canvas |
| `canvas.json` | Board layout of the two mockups | The claude.ai design canvas |
| `fonts/` | Noto Sans Runic (SIL OFL, license beside it) for the mockups' ring lettering | Loaded by the mockups and `video/bg.html` |

The `.dc.html` files are the exact sources of the owner's claude.ai design artifact "TV Home Screen - Rafael HUD" (copied 2026-12-08; the only change is that the Google Fonts links now point to the bundled fonts). They need the design canvas runtime (`support.js`), which belongs to claude.ai and is not in this repo, so a browser shows their `{{placeholders}}` when you open them directly. To work on them, upload the three files to a claude.ai design canvas, or ask your agent to read them as reference.

## Reusing the look

- **Colors and type:** start from `tokens.css` or `tokens.json`. Teal lines on a near-black plate, gold for what matters, Rajdhani for words and Share Tech Mono for codes.
- **The animated core:** use `web/voice-core/`, a dependency-free web copy that runs anywhere (`VoiceCore.mount(el, { palette: 'gold' })`).
- **Every measurement:** [`THEME.md`](../THEME.md) lists layout, core layers, motion and sounds, each cited to the code.
- **Voice of the copy:** Rafael answers in tags (Notice, Answer, Report, Warning, Tip) and short sentences.

Keep it original: the glyphs are an invented script and the voice is synthetic. Do not add the anime's art, lettering, logos or voice (ADR-006).
