# Contributing to RAFAEL Hub

> **Notice.** Thank you for helping Rafael reach more TVs.

## The most useful contribution: a TV model report

Tried RAFAEL on a TV other than the Hisense A4? Open an issue with the **TV model report** template: brand and model, Android version, how you installed (agent, browser or by hand), and what worked. Screenshots from `adb exec-out screencap -p` help.

## Code and assets

1. Read [`AGENTS.md`](AGENTS.md) and [`docs/memory/03-rules.md`](docs/memory/03-rules.md) first. They apply to people and coding agents alike.
2. Plain Java 8 and the Android SDK only: no Gradle, no third-party libraries. `.\build.ps1` must still build.
3. Test on a real TV (`.\install.ps1 -Tv <TV IP>:5555`) and say which model in the pull request.
4. Keep everything original: no art, lettering, logos or voice from the anime. New voice lines use Kokoro `af_heart`; Japanese Sensei takes use `jf_alpha` with misaki phonemes (see [`THEME.md`](THEME.md), section 7).
5. Never commit `rafael.keystore`, `secrets.properties`, APKs, your TV's IP address, personal paths or your personal email. Turn on the leak guard once per clone: `git config core.hooksPath .githooks`. To keep your email out of commits, use your GitHub noreply address (`git config user.email <id>+<login>@users.noreply.github.com`).
6. Writing style: no em or en dashes, no CDN links for fonts or scripts.

## Wanted

- A web version for Samsung (Tizen) and LG (webOS), starting from `web/voice-core/`
- A "Make RAFAEL Home" button that switches Home from the TV itself (backlog BL-APP-001)
- macOS and Linux equivalents of the PowerShell scripts (BL-PORT-001)
- Japanese Sensei takes for more lines (launches, favorites, inputs), rendered the same way as the existing ones
