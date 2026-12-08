# RAFAEL Hub Launch Plan

**Updated:** 2026-12-08 19:16:07 (project-studio launch L1) · **Status:** awaiting owner signature
**Target type:** Open-Source Git Project (Android TV theme + an AI-agent build kit) · **Commercializing:** no · **License:** MIT (no `LICENSE` file yet; added in L2 on the owner's say-so, BL-REL-001)

## 1. Who it is for

**Primary: anime fans of *That Time I Got Reincarnated as a Slime* (転生したらスライムだった件, Tensei Shitara Slime Datta Ken, Tensura) who want Rafael, the Great Sage, running their TV.** Naming: wherever Rafael, the Great Sage, is named for the public, name the series too, in English and Japanese, so people outside the fandom recognize him (owner, 2026-12-09). They own an Android TV or Google TV, watch through Stremio, Nuvio, YouTube or Bilibili, and may never have opened a terminal. They find things on r/TenseiSlime, anime Facebook groups, Instagram and Threads reels, and r/AndroidTV. (source: owner, launch intake 2026-12-08 19:16:07; app list from `MainActivity.java:46-49`)

**Secondary: tinkerers with a coding agent** (Claude Code, Cursor, Codex, Grok, Gemini CLI) who want to point the agent at a repo and get a themed home screen on their own TV model. They look on GitHub, Hacker News and AI-tool directories. (source: owner, launch intake)

## 2. The pain, in one sentence

Your TV's home screen is generic, heavy and full of things you did not pick, and there is no way to make it feel like the character you love; RAFAEL Hub turns it into Rafael: an animated core that speaks, listens when you hold OK, reads out what you focus, and actually frees memory with `Clean up`. (source: `VoiceCore.java`, `Listen.java`, `Audio.sayName`, `MainActivity.cleanUp`)

## 3. Origin story (README "How this started")

The owner's Hisense A4 (Android 11, ARMv7, 2 GB RAM) was slow. They asked Claude to tune it over ADB, backed up the untouched TV first (snapshot 2026-12-08 14:14), then wanted Rafael from Tensura as the home screen instead. Claude Code built it the same afternoon: first commit 14:55, voice core, hold-OK listening, spoken names, Inputs and Clean up by 15:25, Favorites, Continue watching and real ADB Clean up by 16:16. (source: owner; `README.md` backup snapshots; `git log`)

## 4. Differentiation (named alternatives)

| | What it is | What RAFAEL Hub does differently |
|---|---|---|
| Stock Google TV home | Ad and recommendation rows, heavy on 2 GB TVs | Character home, real memory Clean up, reversible (ADR-003, ADR-007) |
| Projectivy Launcher | Customizable third-party launcher (Play Store) | A character theme with voice: core that pulses with Rafael's voice, spoken navigation, hold-OK talk |
| FLauncher | Open-source minimal launcher | Same, plus Stremio and Trakt Continue watching (ADR-004) |
| [cleanyourtv](https://github.com/Gathin23/cleanyourtv) | Debloat any Android TV and install an Apple TV-style launcher via a coding-agent prompt | Shares the agent-driven setup and the nothing-uninstalled restore; RAFAEL is a fan theme with a personality, not a debloater |
| [free-my-tv](https://github.com/simbasjungles/free-my-tv) | Ad-free home for Google TV, LG webOS, Samsung Tizen; trending picks, weather | RAFAEL targets one fandom and character; Android TV only today |
| [couch-tv](https://github.com/Seagey/couch-tv) | Own home screen plus a phone remote, scenes, Keep watching | RAFAEL's hook is Rafael himself: voice lines, listening, Great Sage HUD |

(sources: the three repos' READMEs and descriptions fetched with `gh api` on 2026-12-08; RAFAEL facts from the ADRs listed)

## 5. Adoption goal

**One primary goal: fans rebuild it with AI.** Success is a fan cloning the repo, pasting `PROMPT.md` into their coding agent, and getting Rafael on their own TV model. Stars and APK downloads are secondary signals. No number is claimed until L2 fetches it.

## 6. The offer (three doors, one primary)

1. **Primary CTA: "Summon Rafael with your AI."** Clone, open the folder in Claude Code, Cursor, Codex, Grok or Gemini CLI, and paste `PROMPT.md`. The user picks one of two starts:
   - **Let the agent find it:** the agent scans the Wi-Fi for the TV, identifies its model and Android version, and walks the user through developer mode and network debugging, the way Claude did for the Hisense A4 (prompts O1 to O3).
   - **Give the specs:** the user states the TV's IP, brand and model, and Android version (from the TV's About screen), and the agent skips the scan.
   Then it reads `AGENTS.md` and `THEME.md`, builds with `build.ps1` (or adapts it), installs, sets Home, and checks each step with screenshots. (new files in L2)
2. **No PC: install from the TV's browser.** Download `RAFAEL.apk` from the v1.0 Release in the TV's browser and allow that browser to install unknown apps (the owner installed Bilibili this way, prompt O8). Honest scope today: RAFAEL opens as an app, the voice and the microphone prompt work, and Clean up works once network debugging is allowed; making it the Home screen and filling Recent still need adb from a PC (`install.ps1 -SetHome`), because Google TV Home takes Home back on TVs like the A4 and usage access is not requested in the app. A "Make RAFAEL Home" button that runs those commands through RAFAEL's own adb link would remove the PC step (BL-APP-001, not built).
3. **PC, no agent: download the APK and run `install.ps1 -Tv <your TV IP>:5555`.** The scripts must stop defaulting to the owner's TV: use the single device `adb devices` lists, ask when there are several, and require `-Tv` otherwise (BL-REL-005, L2 or L3).
4. **The way back** sits beside all three: `scripts/restore-home.ps1`, nothing uninstalled.

`cro` check: one primary action per section; the README hero carries only the AI path, and the browser and PC doors are rows in "Start here".

## 6a. Voice: Rimuru summons Rafael

The README and every launch post are told by the reader-as-Rimuru, who calls on Rafael for help; Rafael answers in the same tags the app already shows: **Notice**, **Answer**, **Report** (source: `MainActivity.java` `notice` and `showSub` calls, e.g. "System online. Welcome back.").

- **Headings and hooks** carry the bit: "Rafael, can you take over my TV?" / "**Answer.** Affirmative. Initiating home screen analysis."
- **Rafael's lines** are short, formal and dry, in **Notice / Answer / Report** form; Rimuru's lines are casual and excited.
- **Steps stay plain.** Commands, prerequisites, warnings and the restore guide are written straight, with at most one Rafael line before or after a block. A fan who has never used a terminal must still follow them.
- **Original lines only.** No dialogue quoted from the light novel, manga or anime, no official art or logos; the repo is an unofficial fan theme and says so (ADR-006).
- **Truth beats the bit.** Rafael never "reports" a number or capability the code or a live fetch does not back (L2 fact-check applies to in-character lines too).

## 6b. Credits (README section "Rafael's toolkit")

Every skill and tool the build used, verified against the session transcript (2026-12-08). The README credits each one with its link and what it did; no skill is listed that was not used.

| Credit | Used for | Evidence |
|---|---|---|
| [lemo-opuscar](https://github.com/lemomo-ai/lemo-opuscar) (motion-graphics film skill) | The **hologram-hud** style guide behind the Great Sage HUD look; its voice tools installed Kokoro | loaded 03:41; mockup "rebuilt in the hologram-hud style" 03:46 |
| [video-shotcraft](https://github.com/Vincentwei1021/video-shotcraft) (motion-graphics skill and gallery) | Motion references from its gallery (orbit-ring title, ambient moves) | installed and browsed 03:31 to 03:36 |
| Meng To's `url-to-motion-design` skill | The method for the voice core: rebuild the look of reference frames as an original scene | 04:37 to 04:42; source confirmed by the owner 2026-12-09: https://github.com/mengto/skills |
| `frontend-design` | Direction for the first Sage HUD mockup | 03:13 |
| `find-skills` | Searched the skill registries for a HUD skill (none trustworthy) | 03:12 |
| `claude-in-chrome` | Browsed the TV app and reference pages | 02:41 |
| Kokoro TTS, voice `af_heart` (Apache-2.0), via [kokoro-onnx](https://github.com/thewh1teagle/kokoro-onnx) | Rafael's voice lines and spoken names | 03:41 to 05:15; `app/assets/voice/` |
| Rajdhani and Share Tech Mono (SIL Open Font License) | HUD type, bundled in `app/assets/fonts/` | `app/assets/fonts/` |
| `project-studio` with `product-marketing`, `copywriting`, `cro`, `dx-fact-check`, `copy-editing`, `stop-slop` | README, ICM memory, this launch plan | 05:18 onward; ledger |
| Claude Code (Claude Opus) | Built the app, the scripts and the docs with the owner | git history, co-author lines |

## 7. L2 deliverables (what this plan approves)

| File | Purpose |
|---|---|
| `README.md` | Rewritten on the cleanyourtv structure: banner (demo.gif), badges that carry signal (license, release), **Start here** table, How this started, How it works, Quick start (AI prompt), What you get (screenshots), Will it work on my TV, Doing it by hand, Restoring, Questions, Contributing, fan disclaimer. Fan voice, Great Sage flavor in headings, plain steps. |
| `PROMPT.md` | Copy-paste prompt for any coding agent: the user chooses scan or specs; on scan, find the TV on the network and identify model and Android version; guide the user through developer mode and network debugging step by step, connect over adb, check compatibility (Android TV 8.0+), back up, build, install, set Home, verify with screenshots, never uninstall. |
| `THEME.md` | The design spec an agent needs to recreate the theme on another TV: palette, fonts (bundled), voice core geometry recipe, HUD layout at 1920x1080, tile and panel rules, sound effects, voice line list and loudness envelopes, what must stay original. |
| `AGENTS.md` | Already the agent rule core (ICM I4); gains a short "building for another TV" section pointing at `THEME.md`. |
| `LICENSE` | MIT, holder name from the owner. |
| `CONTRIBUTING.md`, issue templates | "My TV model works" report and bug template. |

Scrub in L2/L3: the owner's TV IP default in docs becomes `<your TV IP>` (scripts keep a `-Tv` parameter), personal backup path removed (BL-REL-002).

## 8. Open questions for the owner (answer when signing)

1. Copyright holder name for the MIT `LICENSE` (GitHub handle `bhurn02`, or your name?).
2. "All TV models": the APK runs on Android TV and Google TV 8.0+. Samsung (Tizen) and LG (webOS) cannot run an APK; `web/voice-core/` could seed a web version, but none is built. The README will say Android TV and Google TV only, and list Tizen and webOS as "help wanted". OK?

## 9. L4 channels (drafts only, nothing posted)

- Reddit: r/TenseiSlime, r/AndroidTV, r/ClaudeAI (each to its rules)
- Show HN
- Awesome lists (Android TV) and AI skill or agent directories, as pull-request summaries
- Facebook, Threads and Instagram: captions drafted to go with a video highlight the owner will cut with a video content creator skill from `docs/assets/demo.gif` and `scripts/record.ps1` footage

## L2 fact-check (2026-12-08 19:51:37)

| Claim | Source | Verdict |
|---|---|---|
| `install.ps1`, `restore-home.ps1`, `record.ps1` take `-Tv` | `install.ps1:6`, `scripts/*.ps1:6` | confirmed |
| Voice lines quoted in README and THEME | `tools/voice-lines.json` | confirmed |
| Favorites hold 8 apps; Recent shows up to 7 | `MainActivity.java:1059`, `buildRecent` | confirmed |
| Inputs states CONNECTED, STANDBY, NO DEVICE | `MainActivity.java:729-730` | confirmed |
| HUD and core colors, layers, speeds | `Hud.java:18-25`, `VoiceCore.java:118-232` | confirmed |
| Mic permission asked on the TV at first listen | `MainActivity.java:105-106` | confirmed |
| Browser install: Home and Recent need a PC once | code (no in-app Home switch or usage-access prompt) | unverified on a device: `UNVERIFIED(test a browser install on a TV)`, acknowledged as the plan's door 2 |
| Releases page link | no release yet | resolved by L3 (v1.0 release) |
| Credits: lemo-opuscar, video-shotcraft, MengTo/Skills url-to-motion-design, project-studio | transcript 2026-12-08; `gh api repos/MengTo/Skills`; `gh repo list bhurn02` (project-studio PUBLIC) | confirmed |
| Popularity | `gh api repos/bhurn02/rafael-hub` -> {"forks":0,"stars":0,"visibility":"private"}; downloads: not published; external use: none found (2 unrelated name hits) | no popularity claim made |
| Personal data in public docs | grep for TV IP, user path in README, PROMPT, THEME, CONTRIBUTING, AGENTS, templates | none; script defaults remain for L3 (BL-REL-005) |

## L2 refresh (2026-12-08 23:24:55)

After d3a4176, 736d74f and 84b6c1c (voice and layout, Call me Sensei, design source, EDIT tile):

| Claim or asset | Check | Result |
|---|---|---|
| Favorites options | README What you get, THEME layout | EDIT tile described; Menu kept as a note |
| Call me Sensei | README voice section, THEME section 7, PROMPT optional step | seven takes listed; English lines named; `jf_alpha` and misaki credited |
| Design source | README repository map, THEME color section | `design/tokens.css` and `tokens.json` linked; Noto Sans Runic credited |
| Settings, home and app-options images | retaken on the Hisense A4 with a fresh log | current |
| `shared-home-03-recent.png`, `demo.gif` | show the old log, "MENU FOR OPTIONS" and "+ ADD" | retaken 2026-12-08 23:30; the owner chose to show their Stremio Continue watching posters |
