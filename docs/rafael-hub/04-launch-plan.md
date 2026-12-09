# RAFAEL Hub Launch Plan

**Updated:** 2026-12-08 19:16:07 (project-studio launch L1) · **Status:** awaiting owner signature
**Target type:** Open-Source Git Project (Android TV theme + an AI-agent build kit) · **Commercializing:** no · **License:** MIT (no `LICENSE` file yet; added in L2 on the owner's say-so, BL-REL-001)

## 1. Who it is for

**Primary: anime fans of *That Time I Got Reincarnated as a Slime* (転生したらスライムだった件, Tensei Shitara Slime Datta Ken, Tensura) who want Rafael, the Great Sage, running their TV.** Naming: wherever Rafael, the Great Sage, is named for the public, name the series too, in English and Japanese, so people outside the fandom recognize her (owner, 2026-12-09). They own an Android TV or Google TV, watch through Stremio, Nuvio, YouTube or Bilibili, and may never have opened a terminal. They find things on r/TenseiSlime, anime Facebook groups, Instagram and Threads reels, and r/AndroidTV. (source: owner, launch intake 2026-12-08 19:16:07; app list from `MainActivity.java:46-49`)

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
| [couch-tv](https://github.com/Seagey/couch-tv) | Own home screen plus a phone remote, scenes, Keep watching | RAFAEL's hook is Rafael herself: voice lines, listening, Great Sage HUD |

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
- TikTok, Facebook, Threads and Instagram: captions drafted (TikTok added 2026-12-09 by the owner for its wider markets and views) to go with a video highlight the owner will cut with a video content creator skill from `docs/assets/demo.gif` and `scripts/record.ps1` footage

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

## L4 distribution kit (2026-12-09 00:28:52)

Drafts only. Nothing here has been posted, submitted or opened as a pull request. The owner approves each draft word for word before it leaves the machine.

**State at drafting:** `bhurn02/rafael-hub` public (owner flipped it 2026-12-09), 0 stars, 0 forks; `v1.0` release with `RAFAEL.apk` downloadable (HTTP 200). No popularity claim appears in any draft.

**Rules read:** Show HN guidelines (news.ycombinator.com/showhn.html, read 2026-12-09). Reddit rules for all three subreddits could not be fetched (Reddit refused automated reads): `UNVERIFIED(read each sidebar and flair list before posting)`.

### Checklist (post in this order)

| # | Channel | Why this one | Status | Draft |
|---|---|---|---|---|
| 1 | r/TenseiSlime | Primary audience: fans who know Rafael | ready (check the sidebar first) | D1 |
| 2 | TikTok, Facebook, Threads, Instagram (Reels) | Fans find things through short video; TikTok reaches the most markets and views (owner, 2026-12-09); the 20 s Sensei promo was made for this. Post TikTok first | ready: promo re-rendered 2026-12-09 with a series hook and the repo link | D7 |
| 3 | r/AndroidTV | Owners of the hardware; launcher threads are common there | ready (check the sidebar first) | D2 |
| 4 | Awesome-Android-TV-FOSS-Apps (`Generator`, 1,719 stars, updated 2026-12-08), section Launcher | The main FOSS list for Android TV; already lists AI-assisted launchers with the ✴️ mark | ready | D5 |
| 5 | r/ClaudeAI | Secondary audience: coding-agent tinkerers; the build story is the hook | ready (check the sidebar first) | D3 |
| 6 | Show HN | Tinkerers; the adb tuning and the self-adb Clean up are the interesting parts | ready, with a risk note | D4 |
| 7 | X post and thread; Dev.to outline | Build-in-public reach for the agent angle | ready | D6 |
| 8 | awesome-claude-code (`hesreallyhim`, 59,640 stars) | Agent audience | later: its CONTRIBUTING asks for users first, submission only through its web issue form, no PR | D5b |
| 9 | Product Hunt | Wide reach | later: an unofficial fan theme with no product page; low fit, owner decides | none |
| 10 | npm, PyPI, crates.io | Required rows | later, not applicable: an Android APK; no `package.json`, `pyproject.toml` or `Cargo.toml` publishes anything | none |

Left out, with reasons: skills.sh, awesome-claude-skills, Cursor directories and MCP registries (the repo has no `SKILL.md` or MCP manifest; it is an app plus a prompt); anime awesome lists (`AwesomeAnimeResearch` is research papers, `awesome-anime-sources` streaming sites, last pushed 2024).

**Spacing:** one channel per day at most, and reply to comments on the day of each post. Do not ask anyone to upvote (HN and Reddit both ban it).

### D1 · r/TenseiSlime · DRAFT

**Pre-post:** read the sidebar for fan-content and self-promotion rules and pick the fan-work or OC flair if one exists. Attach `docs/assets/demo.gif` (or the promo once re-rendered) as the post media if the subreddit allows video or GIF posts; otherwise post the link.

**Title:** I turned my TV's home screen into Rafael (Great Sage). She talks, listens when I hold OK, and actually frees up memory

**Body:**

> Report. Home screen analysis complete.

My Android TV was slow and its home screen was full of rows I never picked, so I asked an AI coding assistant to help me fix it. A few hours later the TV boots into Rafael instead: a glowing core of glyph rings that pulses while she speaks, a log of her last lines, and a "take over" command. Hold OK, say "take over", and Rafael analyses the TV, then runs Clean up and reports how much memory she freed.

She reads out the app names as you move, answers every action ("Application stopped."), and there is a "Call me Sensei" setting where she greets you in Japanese as 先生.

It is a free fan project for Android TV and Google TV (Android 8.0 or newer). It is not official: the art and glyphs are original, and the voice is a synthetic text-to-speech voice, not the anime's voice actor. Nothing on the TV gets uninstalled, and there is a script to go back to the normal home screen.

GitHub (APK and setup): https://github.com/bhurn02/rafael-hub

If you have a coding agent, you can paste one prompt from the repo and it will set Rafael up on your own TV model. Which lines would you want her to say next?

### D2 · r/AndroidTV · DRAFT

**Pre-post:** read the sidebar for self-promotion rules and the required flair (launcher or app posts often have one).

**Title:** RAFAEL Hub: an open-source, anime-themed home screen for Android TV 8.0+ with voice feedback and a memory Clean up that works

**Body:**

I built a launcher themed on Rafael, the Great Sage, from *That Time I Got Reincarnated as a Slime*, and tested it on a Hisense A4 (Android 11, 2 GB RAM).

What it does:

- An animated voice core drawn live, light enough for a 2 GB TV, that pulses with the loudness of each voice line
- Spoken feedback for launches, favorites, inputs and settings, and app names read on focus (can be turned off)
- Hold OK for voice commands: app names, "search YouTube for ...", "clean up", "settings", "live TV"
- Favorites (8), Recent apps, and Continue watching from Stremio and Trakt
- Inputs panel with each HDMI and AV state: CONNECTED, STANDBY or NO DEVICE
- Clean up that force-stops apps, kills background processes and trims caches over the TV's own network debugging link, then reports the memory freed
- A matching screensaver clock

Limits: you can install the APK from the TV's browser, but making it the Home app on Google TV, and filling Recent, still need adb from a computer once (`install.ps1 -SetHome`). Samsung, LG, Roku and VIDAA TVs cannot run it. Nothing is uninstalled, and `restore-home.ps1` puts the stock home back.

MIT licensed: https://github.com/bhurn02/rafael-hub

If you try it on another TV model, I would like to know whether it works. There is an issue template for that.

### D3 · r/ClaudeAI · DRAFT

**Pre-post:** read the sidebar; if there is a project or "Built with Claude" flair, use it and follow any rule about saying how Claude was used.

**Title:** Claude Code found my TV on the Wi-Fi, tuned it over adb, then built it an anime home screen the same afternoon

**Body:**

My Hisense A4 (Android 11, 2 GB RAM) was lagging. I opened Claude Code and asked "can you find my tv and connect to it?" It scanned the network, walked me through turning on network debugging, backed up the TV's settings, and started tuning: stopping memory hogs, halving the menu animations, clearing caches.

Then I asked whether we could make our own home screen, themed on Rafael from *Tensura*. Over the afternoon Claude Code wrote the Android app, generated the voice lines with Kokoro (an open TTS model), built and installed it over adb, and checked each step with screenshots from the TV. By the evening the TV booted into it: a voice core that pulses with Rafael's voice, hold-OK voice commands, Continue watching from Stremio and Trakt, and a Clean up that runs adb commands through the TV's own debugging link.

I packaged the session as a repo you can hand to your own agent: `PROMPT.md` has it find your TV (or take your specs), check compatibility, back up, build, install and verify. `THEME.md` is the design spec it follows. It never uninstalls anything, and a restore script undoes the Home switch.

https://github.com/bhurn02/rafael-hub (MIT)

It has only run on my TV so far. If you point your agent at a different Android TV model, tell me where it got stuck.

### D4 · Show HN · DRAFT

**Risk note:** the HN guidelines discourage "quick generated one-offs". The body leads with the work that needed a person and a real TV (adb tuning, the self-adb Clean up, testing on 2 GB hardware) and states plainly that Claude Code wrote the code. Post only after D2 has had real-TV reports, if any arrive.

**Title:** Show HN: RAFAEL Hub, an Android TV home screen with a voice, built with Claude Code over adb

**URL:** https://github.com/bhurn02/rafael-hub

**Text:**

My 2 GB Android TV was slow, so I had Claude Code connect to it over network adb, back it up, and tune it. Then we replaced the home screen with a fan theme of Rafael, the Great Sage, from the anime *That Time I Got Reincarnated as a Slime*.

Some parts that were more work than they look:

- The voice core is drawn on a Canvas each frame, and its pulse follows a loudness envelope precomputed for each voice line, so it stays smooth on an ARMv7 TV.
- Clean up connects the app to the TV's own adb daemon over the network, then force-stops apps, kills background processes and trims caches, and reports the memory freed. An unprivileged launcher cannot do that otherwise.
- Google TV takes the Home role back from third-party launchers on some models, so setting Home still needs adb from a PC once. The README says so, and `restore-home.ps1` undoes it without uninstalling anything.
- The voice is Kokoro (Apache-2.0) with stock synthetic voices, so no actor's voice is imitated.

Claude Code wrote the code; I drove it, tested on the TV and made the calls. The repo includes the prompt (`PROMPT.md`) and design spec (`THEME.md`) so another agent can rebuild it for a different TV. MIT.

### D5 · Awesome-Android-TV-FOSS-Apps · DRAFT pull request

**Where:** `README.md`, section `### Launcher`, in alphabetical order (after the entries starting with L, before any starting with S). Mark ✴️ (AI coding assisted), per the list's legend.

**Line to add:**

```markdown
- **RAFAEL Hub:** Anime fan-theme home screen (Rafael, the Great Sage, from Tensura) with a speaking voice core, hold-OK voice commands, Continue watching from Stremio and Trakt, and a memory Clean up over the TV's own adb link. [[Source](https://github.com/bhurn02/rafael-hub)] ✴️
```

**PR title:** Add RAFAEL Hub to Launcher

**PR body:** Adds RAFAEL Hub, an MIT-licensed Android TV launcher (Android 8.0+), source and APK release on GitHub. Built with an AI coding agent, so it carries the ✴️ mark. Placed alphabetically in Launcher.

### D5b · awesome-claude-code · DRAFT (later)

Submit only through the list's web issue form (`?template=recommend-resource.yml`), never a PR, and only after the repo shows outside use. One-line description, no emojis, not addressed to the reader:

> An Android TV home screen themed on an anime character, plus a prompt and design spec that let Claude Code find a TV on the network, connect over adb, and build and install the launcher for that TV model.

### D6 · X post, thread and Dev.to outline · DRAFT

**X post (attach `docs/assets/demo.gif`):**

My TV was slow, so I asked Claude Code to connect to it over adb. It ended with the TV booting into Rafael, the Great Sage, from Tensura: a voice core that talks, hold-OK voice commands, and a Clean up that frees memory. Open source, with the prompt to rebuild it for your TV: https://github.com/bhurn02/rafael-hub

**Thread (4 posts):**

1. (the post above, with `demo.gif`)
2. Step one was plain tuning. Claude found the TV on the Wi-Fi, walked me through network debugging, backed it up, then stopped memory hogs and halved the menu animations on a 2 GB Hisense A4.
3. Then the home screen. The core is drawn live and pulses from a loudness envelope per voice line. The voice is Kokoro, an open TTS model, so no actor's voice is copied. Attach `docs/assets/shared-talk-01-listening.png`.
4. Clean up connects the launcher to the TV's own adb daemon, so it can force-stop apps and trim caches. `PROMPT.md` lets your own agent repeat all of this on your TV, and `restore-home.ps1` undoes it.

**Dev.to outline:** "I asked Claude Code to fix my slow TV. It built me an anime home screen."

- First paragraph: My Hisense A4 has 2 GB of RAM and lagged on every menu. One evening I opened Claude Code and typed "can you find my tv and connect to it?" It found the TV on my Wi-Fi in a few minutes, and by the end of the afternoon the TV booted into a home screen that talks back in the voice of Rafael, the Great Sage. This is how that went, with the prompts, and how your own agent can repeat it.
- Sections: Connecting over network adb · Backing up before touching anything · Tuning a 2 GB TV · Mockups to app (glyph rings, the voice core) · A voice that is not an actor's (Kokoro) · Clean up through the TV's own adb · What still needs a PC · Packaging it as `PROMPT.md` and `THEME.md` · Going back

### D7 · TikTok, Instagram Reels, Facebook Reels, Threads · DRAFT

Video: `out/promo/rafael-reels-sensei-20s.mp4` (20 s, 1080x1920, 30 fps, Sensei voice, English captions, -14 LUFS), re-rendered 2026-12-09. One file for all four platforms. The first second names the series ("The Great Sage now runs my TV", *That Time I Got Reincarnated as a Slime* · 転スラ) so people outside the fandom know who Rafael is; the end card carries "Free and open source" and `github.com/bhurn02/rafael-hub`, placed above the bottom strip the apps cover with their own buttons. Cover frame: 1.0 s.

**Order and spacing:** TikTok first (widest reach), Instagram Reels the next day, Facebook Reels and Threads after. Upload natively to each app; a file carrying another app's watermark gets shown less. Reply to every comment in the first hour.

**TikTok** (link in bio; caption links are not clickable):

The Great Sage now runs my TV. I turned my Android TV home screen into Rafael from That Time I Got Reincarnated as a Slime (転生したらスライムだった件). Hold OK, say "take over", and she analyses the TV and cleans up its memory, calling me Sensei. It's free and open source, and you can rebuild it for your own TV by pasting one prompt into an AI coding agent. Repo link in bio.

#tensura #転スラ #rimuru #greatsage #androidtv #googletv #animetok #opensource

TikTok notes: turn on the AI-generated content label (the voice is synthetic); pin a comment with the repo name, `bhurn02/rafael-hub`. `UNVERIFIED(check TikTok's current rules on links and AI labels before posting)`.

**Instagram Reels** (link in bio; also add the repo as a Link sticker on a Story that shares the Reel):

The Great Sage now runs my TV. 🫧 Rafael from That Time I Got Reincarnated as a Slime (転生したらスライムだった件) is my Android TV home screen: hold OK, say "take over", and she analyses the TV and frees its memory. Free and open source, link in bio.

#tensura #転スラ #rimuru #greatsage #androidtv #googletv #anime #animefan

**Facebook Reels** (page, then anime groups that allow self-promotion; links work in the post):

I made my Android TV's home screen into Rafael, the Great Sage, from That Time I Got Reincarnated as a Slime (転生したらスライムだった件). She reads out each app as I move, listens when I hold OK, and on "take over" she analyses the TV and frees its memory. There is a setting where she calls you Sensei in Japanese.

It is a free, open-source fan project for Android TV and Google TV (Android 8.0 or newer), with original art and a synthetic voice, not the anime's. Download it, or have your AI agent build it for your TV: https://github.com/bhurn02/rafael-hub

**Threads** (video plus link; links work in the post):

Rafael runs my TV now. Hold OK, say "take over", and the Great Sage from That Time I Got Reincarnated as a Slime analyses the home screen and cleans up memory, calling me Sensei in Japanese. Free and open source for Android TV and Google TV: https://github.com/bhurn02/rafael-hub

### Copy pass

`copy-editing` and `stop-slop` passes applied to D1 to D7: no contrast reveals, no negation lists, no em or en dashes, no engagement bait, one emoji (D7 Instagram), every number traced to the README, the plan or a live fetch. Reddit and Facebook rules stay `UNVERIFIED` until the owner reads them.
