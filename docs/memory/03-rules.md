# RAFAEL Hub Engineering Rules

**Updated:** 2026-12-08 19:02:43 (project-studio icm-setup)
**Apply before generating or merging code.** Review every session.

---

## 1. Architecture Boundaries

1. Plain Java 8 and the Android SDK only; no Gradle and no third-party libraries (source: `build.ps1`, ADR-001)
2. Keep animation cheap: draw geometry once into bitmaps and transform per frame (source: ADR-005)
3. Back on the home screen closes panels and never leaves home (source: `MainActivity.onKeyDown`)

## 2. Data Access & Security

1. Never commit `rafael.keystore`, `*.jks`, `secrets.properties` or built APKs (source: `.gitignore`)
2. API keys go only into the APK through `secrets.properties`; `secrets.properties.example` lists every key with no values (source: `build.ps1`, `secrets.properties.example`)
3. Store only session keys or tokens for linked accounts, never passwords (source: `Watch.java`, `README.md`)
4. Nothing on the TV is uninstalled to install RAFAEL; every change has an undo in `scripts/restore-home.ps1` (source: ADR-007)
5. No personal data in the public repo: no home IPs, user paths, personal emails or watch history in docs, images or commit metadata; `.githooks/pre-commit` enforces it (source: launch intake 2026-12-08, ADR-012)

## 3. UI / UX Guardrails

1. All artwork, glyphs and voice are original; never add the anime's art, lettering or voice (source: ADR-006)
2. Fonts are bundled in `app/assets/fonts/`; web and design files load them locally, zero CDN links (project-studio guardrail)
3. No em dashes or en dashes in prose, copy, alt text, metadata or comments. Use a colon, comma, middle dot, or "to"
4. No generic purple, violet, indigo or blue AI gradients or gradient text; the theme's gold and teal light comes from the voice core palette (project-studio guardrail)
5. Every focusable tile is reachable by D-pad and speaks its name when Speak names is on (source: `Audio.sayName`)
6. Naming: wherever "Rafael, the Great Sage" is named for the public (README, prompts, repo description, posts), name the series too: *That Time I Got Reincarnated as a Slime* (転生したらスライムだった件, *Tensei Shitara Slime Datta Ken*), so people outside the fandom recognize her (source: owner 2026-12-09)
7. Rafael is female: use she, her and herself in every doc, caption, post and comment, never he, his or him (source: owner 2026-12-09)

## 4. Documentation & Memory

1. Timestamps use `YYYY-MM-DD HH:mm:ss`.
2. Every decision with a real alternative becomes `decisions/ADR-NNN-short-name.md` plus one row in `02-decisions.md`.
3. README images are rendered by `docs/.capture/capture.ps1`, never hand-edited.

## 5. Knowledge Graph & Session Wrap-Up

1. Query the graphs before broad file reads.
2. Run `code-review-graph build` and `graphify update .` only at wrap-up.

## 6. Quick Pre-Merge Checklist

- [ ] `.\build.ps1` succeeds (no automated tests or lint exist yet: BL-QA-001)
- [ ] Installed on a TV and the change checked on screen
- [ ] No CDN links, em or en dashes, or banned gradients in the diff
- [ ] Memory files updated; graphs rebuilt at wrap-up
