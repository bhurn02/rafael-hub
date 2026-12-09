<p align="center">
  <img src="docs/assets/demo.gif" alt="RAFAEL Hub on an Android TV: focus moves along Favorites, Rafael listens when OK is held, then the screensaver clock takes over" width="800">
</p>

<h1 align="center">RAFAEL Hub</h1>

<p align="center">
  <b>Summon Rafael, the Great Sage, as your Android TV home screen.</b><br>
  A fan-made theme for <i>That Time I Got Reincarnated as a Slime</i> (転生したらスライムだった件, <i>Tensei Shitara Slime Datta Ken</i>): an animated voice core that speaks, listens when you hold OK, reads out what you focus, and frees your TV's memory for real.
</p>

<p align="center">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/badge/license-MIT-3DFFE5?style=flat&labelColor=02090B"></a>
  <img alt="Android TV and Google TV 8.0 or newer" src="https://img.shields.io/badge/Android%20TV%20%C2%B7%20Google%20TV-8.0%2B-FFC53D?style=flat&labelColor=02090B">
  <img alt="Built with Claude Code" src="https://img.shields.io/badge/built%20with-Claude%20Code-E6FBFF?style=flat&labelColor=02090B">
</p>

> **Rimuru:** Rafael, my TV's home screen is slow and full of stuff I never asked for. Can you take over?
>
> **Answer.** Affirmative. Initiating home screen analysis.

## Start here

| You have | Go to |
|---|---|
| **A computer and a coding agent** (Claude Code, Cursor, Codex, Grok, Gemini CLI) | [Summon Rafael with your AI](#summon-rafael-with-your-ai): paste one prompt, the agent does the rest. |
| **Only the TV remote** | [Install from the TV's browser](#install-from-the-tvs-browser): the app runs, but making it Home still needs a computer once. |
| **A computer, no agent** | [Doing it by hand](#doing-it-by-hand): three PowerShell commands. |
| **A Samsung (Tizen) or LG (webOS) TV** | Not supported yet: those TVs cannot install Android apps. [Help wanted](#will-it-work-on-my-tv). |
| **Changed your mind** | [Going back to Google TV](#going-back-to-google-tv): nothing was uninstalled. |

[How this started](#how-this-started) · [What you get](#what-you-get) · [Summon Rafael](#summon-rafael-with-your-ai) · [By hand](#doing-it-by-hand) · [Continue watching](#continue-watching) · [Going back](#going-back-to-google-tv) · [Questions](#questions) · [Rafael's toolkit](#rafaels-toolkit) · [Contributing](#contributing)

## How this started

It began as a slow TV, not a theme. On 2026-12-08 the owner of a Hisense A4 (Android 11, 2 GB RAM) asked Claude Code a simple question: *"can you find my tv and connect to it?"* Claude found it on the Wi-Fi, walked them through turning on network debugging, installed Bilibili, and started cutting the lag: stopping memory hogs, halving the menu animations, clearing caches.

Then came the real question: *"how about we customize our own home screen?"* The idea was Rafael from Tensura crossed with a Jarvis HUD. A few mockups later (a sphere that looked generic, then glyph rings, a gold diamond and a voice that pulses with every word), the answer was *"wow awesome! that's what i've been looking for!"* By the end of the afternoon the TV booted into RAFAEL: favorites, spoken names, hold OK to talk, a real Clean up, Continue watching, and a screensaver that matches.

Every prompt from that day is the recipe. This repo packages it so your own agent can do the same on your TV.

## What you get

> **Report.** Home screen analysis complete. Listing capabilities.

![The RAFAEL home screen: voice core, the RAFAEL // LOG, the Favorites row and the All apps, Inputs, Clean up, Settings and Rafael tiles](docs/assets/shared-home-01-top.png)

| Part | What it does |
|---|---|
| **The voice core** | Glyph rings, a gold diamond and light rays, drawn live and pulsing with the real loudness of Rafael's voice. Light enough for a 2 GB TV. |
| **Rafael's voice** | Every action answers out loud: launches, searches, Force stop, favorites, inputs, Clean up, warnings. The caption shows the details ("Anilab stopped.") and the voice says the meaning ("Application stopped."). Lines never talk over each other. It also reads tile, setting and app names on focus. See [About Rafael's voice](#about-rafaels-voice). |
| **Hold OK to talk** | Say "take over" (Rafael analyses, then runs Clean up), "scan" or "analyze" (a status verdict only), an app name (Stremio, Nuvio, YouTube, Bilibili), "search YouTube for ...", "clean up", "settings", "live TV" or "memory". Anything else becomes a web search. |
| **RAFAEL // LOG** | A slim panel on the right with Rafael's last five lines and what she heard you say, each with the time. Memory, storage, link and system stay in the left column, so nothing is shown twice. |
| **Favorites** | Up to 8 apps you pick, dimmed until focused so the core leads. **EDIT** at the end of the row opens **All apps** on your favorite; there, hold OK on an app for Open, Add or Remove from favorites, Move left or right, Force stop, App info, Uninstall. (**Menu** on a favorite does the same on remotes that pass the key through; on the Hisense A4 the TV takes Menu for its own panel.) |
| **Recent and Continue watching** | Press Down: apps you used, and shows in progress from your Stremio and Trakt accounts. |
| **Inputs** | Every HDMI and AV input with its live state: `CONNECTED`, `STANDBY` or `NO DEVICE`. |
| **Clean up that works** | Force-stops apps, kills background processes and trims caches through the TV's own debugging link, then reports the memory it freed. |
| **A matching screensaver** | The voice core at full size with a clock: `RAFAEL // STANDBY`. |

![Hold OK: the voice core pulses while Rafael listens, and the caption reads Listening, Speak now](docs/assets/shared-talk-01-listening.png)

| | |
|---|---|
| ![RAFAEL // INPUTS: HDMI and AV inputs with their connection state](docs/assets/shared-inputs-01-list.png) | ![RAFAEL // SETTINGS: sound, voice and motion toggles, Call me Sensei, plus Stremio and Trakt links](docs/assets/shared-config-01-settings.png) |
| ![App options for a favorite, reached through EDIT: Open, Remove from favorites, Move left, Force stop, App info, Uninstall](docs/assets/shared-home-02-app-options.png) | ![RAFAEL // STANDBY: the screensaver with the voice core, the time and the date](docs/assets/shared-screensaver-01-clock.png) |

![Recent and Continue watching, one page down](docs/assets/shared-home-03-recent.png)

<!-- TODO(capture): docs/assets/shared-clean-up-01-result.png. Run .\docs\.capture\capture.ps1 (without -SkipCleanUp) while nothing is playing; it force-stops apps. Shows: the Clean up report caption. -->

## Will it work on my TV?

> **Answer.** Compatibility depends on the operating system, not the brand.

| TV | Works? |
|---|---|
| **Android TV or Google TV, Android 8.0 (API 26) or newer** (Sony, TCL, Hisense Android models, Xiaomi, Philips Android, and others) | Yes. Built and tested on a Hisense A4 with Android 11. |
| **Samsung (Tizen), LG (webOS), Roku, Hisense VIDAA** | No: they cannot install Android apps. A web version could start from `web/voice-core/`. Help wanted. |

## Summon Rafael with your AI

> **Rimuru:** Rafael, set it up for me.
>
> **Answer.** Understood. I will ask before every change.

You need a computer on the same Wi-Fi as the TV, a coding agent, and about fifteen minutes.

| Step | What to do |
|---|---|
| **1. Get the code** | `git clone https://github.com/bhurn02/rafael-hub` and open the folder in your coding agent. |
| **2. Paste the prompt** | Copy [`PROMPT.md`](PROMPT.md) into the agent. |
| **3. Choose how to find the TV** | **Find it for me:** the agent scans your Wi-Fi, identifies the model and walks you through turning on debugging. **I'll give you the specs:** tell it the TV's IP address, model and Android version. |
| **4. Follow along** | Accept "Allow USB debugging?" on the TV and answer yes or no as the agent asks. It backs up, builds, installs, makes RAFAEL Home and checks each step with screenshots from the TV. |

The agent reads [`AGENTS.md`](AGENTS.md) (rules for working in this repo) and [`THEME.md`](THEME.md) (colors, fonts, voice core geometry, layout, sounds and voice lines), so it reuses this repo's scripts instead of guessing.

## Install from the TV's browser

1. On the TV, allow your browser to install unknown apps (Settings > Apps > Security or Special app access > Install unknown apps).
2. Download `RAFAEL.apk` from the [Releases page](https://github.com/bhurn02/rafael-hub/releases) in that browser and open it.

What works this way: RAFAEL opens as an app, Rafael speaks and listens (the TV asks for the microphone once), and Clean up works after you turn on network debugging and tick **Always allow**. What does not yet: becoming the Home screen and filling **Recent**, because on many TVs Google TV Home takes Home back, and switching it off needs a computer once (`install.ps1 -SetHome`). A "Make RAFAEL Home" button that does it from the TV is planned.

## Doing it by hand

On Windows PowerShell, with a JDK (`javac` on PATH), Python 3, and the Android SDK in `%LOCALAPPDATA%\Android\Sdk` with `build-tools;34.0.0` and `platforms;android-34`. `adb` is taken from PATH, or from `%LOCALAPPDATA%\Android\platform-tools`. Turn on network debugging on the TV and note its IP address.

```powershell
.\build.ps1                                                # writes RAFAEL.apk; creates rafael.keystore on first run
.\install.ps1 -Tv 192.168.1.50:5555                        # install only; Home stays Google TV
.\install.ps1 -SetHome -Screensaver -Tv 192.168.1.50:5555  # make RAFAEL the home screen and the screensaver
```

Use your TV's address in place of `192.168.1.50`. If `adb devices` already lists your TV and nothing else, you can leave `-Tv` out; with several devices the scripts ask which one. Keep `rafael.keystore` (git-ignored): updates must be signed with the same key, or Android refuses to install them over the existing app. `install.ps1` also lets RAFAEL read app usage (for **Recent**) and grants the microphone.

### How it fits together

```mermaid
flowchart LR
    subgraph TV["Android TV: io.rafael.home"]
        Main[MainActivity] --> Core[VoiceCore]
        Main --> Audio[Audio]
        Main --> Listen[Listen]
        Main --> Watch[Watch]
        Main --> Adb[AdbSelf]
        Dream[RafaelDream] --> Core
        Audio -- loudness --> Core
    end
    Listen --> Speech[Android SpeechRecognizer]
    Main --> Inputs[TvInputManager]
    Adb --> Adbd["adbd 127.0.0.1:5555"]
    Watch --> Stremio["api.strem.io, link.stremio.com"]
    Watch --> Trakt[api.trakt.tv]
    Watch --> TMDB[api.themoviedb.org]
    PC["PC: build.ps1, install.ps1"] -- adb over Wi-Fi --> TV
```

### Clean up from the PC

```powershell
adb shell am start -n io.rafael.home/.MainActivity --es rafael_action clean    # run Clean up
adb shell am start -n io.rafael.home/.MainActivity --es rafael_action adbkey   # ask the TV to trust RAFAEL again
```

## Continue watching

Android keeps Stremio's and Nuvio's resume lists for the system launcher only, so RAFAEL reads them from your accounts instead, in **Rafael** settings (the **Rafael** tile, or **Menu** where no app is focused):

- **Stremio account > LINK** shows a code and a QR. Approve it on your phone at link.stremio.com. RAFAEL stores only a session key.
- **Trakt (Nuvio) > LINK** shows a code for trakt.tv/activate. It shows **NO KEY** until you add free API keys:
  1. Copy `secrets.properties.example` to `secrets.properties` (git-ignored).
  2. Create a Trakt app at `https://trakt.tv/oauth/applications/new` with the redirect URI `urn:ietf:wg:oauth:2.0:oob`, and fill in `trakt.client_id` and `trakt.client_secret`.
  3. Add a TMDB key for posters as `tmdb.key` (a v3 API key or a v4 read token).
  4. Run `.\build.ps1` and `.\install.ps1` again. The keys go into the APK only, and the APK is not committed.

## Going back to Google TV

> **Notice.** No files were destroyed. Restoration is fully supported.

`install.ps1 -SetHome` only **disables** Google TV Home (`com.google.android.tvlauncher`), because on TVs like the Hisense A4 it otherwise takes Home back from any other launcher. Going back means turning it on again.

### From the PC (one command)

```powershell
.\scripts\restore-home.ps1 -Tv 192.168.1.50:5555              # Google TV home and the Backdrop screensaver come back; RAFAEL stays
.\scripts\restore-home.ps1 -Uninstall -Tv 192.168.1.50:5555   # same, and RAFAEL is removed
```

The script re-enables Google TV Home, gives it the Home role, re-enables Backdrop and sets it as the screensaver, then presses Home and prints which home screen is active. If the TV asks "Allow USB debugging?", accept it and run the script again.

### From the TV, without a PC

Order matters: **turn Google TV Home back on first**, then remove RAFAEL. If RAFAEL is uninstalled while Google TV Home is still off, the TV has no home screen until a PC fixes it.

1. Open **Settings** (the Settings tile on RAFAEL, or the gear in the TV's quick menu).
2. Go to **Apps > See all apps > Show system apps**.
3. Open **Google TV Home** (it may be listed as *Android TV Home* or *com.google.android.tvlauncher*), then choose **Enable**.
4. Press **Home** on the remote. If the TV asks which home screen to use, pick Google TV Home and choose *Always*.
5. Optional: in the same list open **RAFAEL** and choose **Uninstall**.
6. Optional, screensaver: **Settings > Device Preferences > Screen saver**, choose *Backdrop* (enable *Backdrop* under system apps first if it is not offered).

## Questions

**Is this official?** No. RAFAEL Hub is an unofficial fan theme. All artwork, glyphs and voice are original: the glyphs are an invented script and the voice is the synthetic Kokoro `af_heart` (and `jf_alpha` for the optional Japanese lines). The anime's art, lettering and voice are not used.

### About Rafael's voice

Rafael's voice in the anime belongs to its voice actors. Copying or cloning a real actor's voice needs their permission, and a fan project has no way to get it, so RAFAEL never imitates them. Every line is spoken by **Kokoro**, an open text-to-speech model (Apache-2.0), with its built-in synthetic voices: `af_heart` in English and `jf_alpha` for the optional Japanese lines. Neither is trained on, or styled after, any actor.

**Call me Sensei.** Turn this on in **Rafael** settings and Rafael greets you, runs "take over" and Clean up from start to finish, reports, and asks you to say it again in Japanese, calling you 先生 (sensei): "システム起動。おかえりなさい、先生。" These lines use Kokoro's synthetic Japanese voice `jf_alpha`, with the Japanese read by [misaki](https://github.com/hexgrad/misaki) and OpenJTalk so the words come out right. Captions stay in English, and other lines (app launches, favorites, inputs) stay in English too. Off by default.

The lines are rendered ahead of time, so the TV needs no internet and no AI to speak. Each one is a short `.ogg` in `app/assets/voice/`, its text is in `tools/voice-lines.json` (the Japanese takes, with their phonemes, in `tools/voice-lines-ja.json`), and `env.txt` holds its loudness so the voice core pulses in time. To add or change a line, see the voice section of [`THEME.md`](THEME.md). Please keep contributions synthetic or your own voice: no clips from the anime and no voice clones of real people.

**Does it need a PC after install?** No. The PC builds, installs and (optionally) restores. Clean up runs on the TV itself once you tick **Always allow**.

**Why did Clean up open Device Assistant, or say "Partial clean up"?** The TV has not allowed RAFAEL's debugging connection yet, so RAFAEL falls back to the TV's own optimizer (Hisense) or to closing background apps. Run the `adbkey` command above and tick **Always allow**.

**Can I use the voice core elsewhere?** Yes. `web/voice-core/` is a dependency-free web copy:

```html
<div id="stage" style="width:100%;height:100vh"></div>
<script src="voice-core.js"></script>
<script>
  const core = VoiceCore.mount(document.getElementById('stage'), { palette: 'gold', geometry: 'both' });
  button.onclick = () => core.speak('voice/boot.ogg');   // pulses with the clip's real loudness
  core.listen(true);                                      // listening pulse
  core.level(0.6);                                        // or drive it yourself, 0..1 (null = automatic)
</script>
```

Options: `palette` (`gold` or `teal`), `geometry` (`diamond`, `hexagram` or `both`), `motion` (follows `prefers-reduced-motion` by default), `centerY` (default 520), `scale` (default 1). Open `web/voice-core/index.html` for a demo.

**Can I record my own demo?** `.\scripts\record.ps1 -Seconds 30 -Tv 192.168.1.50:5555` saves to `%USERPROFILE%\Videos\RAFAEL`. Android 11's recorder captures picture only, no sound.

## Rafael's toolkit

> **Report.** Listing every skill and tool used in the summoning.

| Credit | What it did |
|---|---|
| [lemo-opuscar](https://github.com/lemomo-ai/lemo-opuscar) by lemomo-ai | Motion graphics: its **hologram-hud** style is the base of the RAFAEL HUD look, and its voice tools set up Kokoro |
| [video-shotcraft](https://github.com/Vincentwei1021/video-shotcraft) by Vincentwei1021 | Motion graphics: reference moves from its gallery, like the orbiting ring titles |
| [`url-to-motion-design`](https://github.com/MengTo/Skills/tree/main/agent-skills/media/url-to-motion-design) from [Meng To's Skills](https://github.com/MengTo/Skills) | The method behind the voice core: rebuilding the look of reference frames as an original animated scene |
| [project-studio](https://github.com/bhurn02/project-studio) by kinetic.bhurn | This README, the agent memory in `docs/memory/`, and the launch plan |
| `frontend-design`, `find-skills`, `claude-in-chrome` | The first HUD mockup, the skill search, and browsing references |
| [Kokoro TTS](https://github.com/thewh1teagle/kokoro-onnx), voices `af_heart` and `jf_alpha` (Apache-2.0) | Rafael's voice lines and spoken names, and the Japanese Sensei lines |
| [misaki](https://github.com/hexgrad/misaki) with OpenJTalk | Reads the Japanese lines into phonemes so Kokoro pronounces them right |
| Rajdhani and Share Tech Mono (SIL Open Font License) | The HUD type, bundled in `app/assets/fonts/` |
| Noto Sans Runic (SIL Open Font License) | Glyph lettering in the design mockups, bundled in `design/fonts/` |
| [Claude Code](https://claude.com/claude-code) | Built the app, scripts and docs with the owner in one day |

## Repository map

| Path | What it is |
| --- | --- |
| `app/` | The launcher (`io.rafael.home`, minSdk 26, targetSdk 29): Java sources, manifest, fonts, sound effects and voice lines |
| `PROMPT.md` | The prompt to paste into your coding agent |
| `THEME.md` | The design spec: colors, fonts, voice core recipe, layout, sounds, voice lines |
| `AGENTS.md`, `CLAUDE.md`, `.cursor/rules/` | Rules for coding agents working in this repo |
| `docs/memory/` | The project's memory: architecture, decisions, rules, backlog |
| `web/voice-core/` | The reusable web copy of the voice core |
| `design/` | Design source: `tokens.css` and `tokens.json` for reusing the look in other projects, plus the claude.ai mockups (`.dc.html`) of the home HUD and voice core; see [`design/README.md`](design/README.md) |
| `tools/` | `add_assets.py`, `make_sfx.py`, the voice line and name lists |
| `build.ps1`, `install.ps1` | Build the APK without Gradle; install it over adb |
| `scripts/` | `restore-home.ps1` (the way back), `record.ps1` (screen recording) |
| `docs/.capture/capture.ps1` | Re-shoots the images in this README from the TV |

## Contributing

> **Notice.** Reports from other TV models are the most valuable contribution.

Tried it on another TV? Open an issue with the model and what worked, using the **TV model report** template. Bug reports, Tizen and webOS ports, and new original voice lines are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE) © 2026 kinetic.bhurn ([github.com/bhurn02](https://github.com/bhurn02)).

RAFAEL Hub is an unofficial fan project. *That Time I Got Reincarnated as a Slime* (転生したらスライムだった件, *Tensei Shitara Slime Datta Ken*) and its characters belong to their creators and publishers; this project is not affiliated with or endorsed by them.
