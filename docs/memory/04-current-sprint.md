# RAFAEL Hub Current Sprint

**Updated:** 2026-12-09 22:30:00 (promo re-render)
**Branch:** main
**Read when:** at session start and before any change. Batch detail lives in `log/`; closed history in `archive/`.

---

## Active: public release prep

- [x] Launcher, panels, Clean up, Continue watching, screensaver built (2026-12-08, commits 9709b4f to f21b3a5)
- [x] README Visual draft with rendered captures (docs D1 to D3, bb7e56d)
- [x] ICM setup (ADR-008)
- [x] Launch L1 plan signed
- [x] Launch L2 storefront
- [x] Launch: positioning for Tensura fans, AI rebuild spec, MIT, APK release

Recent commits (`git log --oneline -15`): bb7e56d docs D3 captures · 4a010d0 docs D2 README · 734ce72 docs D1 · 8080936 README backup path · f21b3a5 Favorites, Recent, Continue watching, app options, real Clean up · 476f82e mockup voice core · d34cf65 README going back · 86180aa Inputs, Clean up tile · a3585f2 spoken names · 755ecc8 settings focus, record script · 1d04b2a focus memory · 1227b70 reliable Home · aa9975c hold OK listening · f5d7d07 slower streaks · 9709b4f first commit

## project-studio

- **Started:** 2026-12-08 19:16:20
- **Mode / track:** launch / Open-Source Git Project · commercializing: no · slug: `rafael-hub` · plan: [`docs/rafael-hub/04-launch-plan.md`](../rafael-hub/04-launch-plan.md)
- **Audience:** Tensura (That Time I Got Reincarnated as a Slime) fans who want Rafael on their TV; secondary: coding-agent tinkerers
- **Goal:** fans rebuild it with AI (`PROMPT.md` + `THEME.md`); APK via GitHub Release is secondary
- **README template:** Gathin23/cleanyourtv structure (Start here table, How it works, prompt Quick start, What you get, Restoring, Questions)
- **Channels (L4, drafts only):** Reddit (r/TenseiSlime, r/AndroidTV, r/ClaudeAI), Show HN, awesome lists and AI directories, TikTok/FB/Threads/IG captions for the owner's video highlight (TikTok added 2026-12-09, posted first)
- **Owner actions:** done (repo public 2026-12-09, plan signed); next: approve and post each L4 draft
- **Earlier runs:** [docs README](archive/2026-12-08-docs-readme-run.md) (parked, D4 folds into L2) · [icm-setup](archive/2026-12-08-icm-setup-run.md) (done)

| Batch | Status | Commit | Notes |
|---|---|---|---|
| L1 Positioning and offer | done | ab58084 | signed by owner; plan written 2026-12-08 19:16:20; product-marketing, cro inline; pricing skipped (not commercializing) |
| L2 Storefront and reality audit | done | | 2026-12-08 19:51:37: README (cleanyourtv structure, Rimuru voice, credits), PROMPT.md, THEME.md, LICENSE (kinetic.bhurn), CONTRIBUTING, issue templates; fact-check in plan; 0 stars, private; readme-studio, copywriting, dx-fact-check, stop-slop inline |
| Voice and layout (between L2 and L3) | done | d3a4176 | 2026-12-08 20:32:32: "take over" runs analysis then Clean up (ADR-009); 32 generic action voices; voice queue, no overlap; RAFAEL // LOG card (300 wide, last five lines, no repeated stats); rows lowered so the core stands clear; THEME.md, README voice section, 5 captures re-rendered |
| Sensei and design source | done | | 2026-12-08 21:16:41: "Call me Sensei" setting, 5 Japanese takes (ADR-010, not yet heard on the TV); design/ tokens.css, tokens.json, README; bundled fonts in design and video (BL-UI-001); prompt logs gitignored |
| EDIT tile (BL-UI-004, BL-DOC-002, BL-UI-005) | done | | 2026-12-08 23:06:12: EDIT ends the favorites row and opens All apps on the last favorite; hold OK there for options (ADR-011); hints fixed; row ends hold focus; `fav_edit` name rendered; checked on the Hisense A4; home and app-options shots retaken by hand with the capture.ps1 key sequence (a full run would capture watch history, BL-DOC-003); Sensei on, analysis played `analysis_ja` and `report_ja` |
| Sensei take over fix | done | | 2026-12-08 23:12:40: owner heard English mid take over; `cleaning_ja` and `clean_partial_ja` added (ADR-010), leveled to -19.2 dB, env rows added; installed, owner to listen |
| L2 refresh | done | | 2026-12-08 23:24:55: README, THEME, CONTRIBUTING, PROMPT updated for Sensei (seven takes), EDIT and design tokens; settings shot retaken with a fresh log; Recent shot and demo.gif retaken; the owner chose to show their Stremio posters |
| Reels promo (BL-MKT-001) | done | | 2026-12-09 00:02:10: 20 s, 1080x1920 promo in `out/promo/` (gitignored), source in `video/promo/`; Sensei takes over the owner's TV footage (take over: analysis, cleaning, complete), English captions, -14 LUFS; owner reviewed and passed it 2026-12-09 |
| L3a Scrub (BL-REL-002, BL-REL-005) | done | | 2026-12-09 00:10:00: `scripts/tv.ps1` picks the TV (-Tv, the single adb device, or asks) and finds adb on PATH or LOCALAPPDATA; install, restore-home, record, capture use it, no IP defaults; renderers read PLAYWRIGHT_DIR (default ~/lemo-opuscar), no user path; README notes; Meng To credit confirmed; build gate passed. restore-home.ps1 tested on the Hisense A4 2026-12-09: install (auto-picked TV), restore (Google TV home, Backdrop, launcher enabled, RAFAEL kept), install -SetHome -Screensaver back; leak guard hook `.githooks/pre-commit` and noreply identity; history squash prepared (ADR-012) |
| L3b History swap (ADR-012) | done | d7b1900 | 2026-12-09: old repo renamed `bhurn02/rafael-hub-archive` (private, full history); new private `bhurn02/rafael-hub` holds one commit under the noreply author; local main follows it. Commit SHAs above this row live only in the archive and the bundle |
| L3c Release | done | 0cdec97 | 2026-12-09: description (series in English and Japanese) and 11 topics set; v1.0 release with `RAFAEL.apk` (SHA-256 A36BA712...2C95), repo still private; owner flips to public |
| L4 Distribution kit | done | | 2026-12-09 00:28:52: repo public (owner); 10-row checklist and drafts D1 to D7 in the launch plan, nothing posted; ready: r/TenseiSlime, r/AndroidTV, r/ClaudeAI, Show HN (risk note), Awesome-Android-TV-FOSS-Apps PR, X and Dev.to; later: FB/Threads/IG (promo render deleted, re-render), awesome-claude-code (wants users first), Product Hunt, package registries; Reddit rules UNVERIFIED (fetch refused); launch, directory-submissions, community-marketing, social, copy-editing, stop-slop inline |
| Promo re-render for TikTok, Reels, FB, Threads | done | | 2026-12-09 22:30:00: `out/promo/rafael-reels-sensei-20s.mp4` re-rendered (20 s, 1080x1920, -14.1 LUFS); first-second hook names the series, end card adds "Free and open source" and the repo URL above the app UI strip; D7 captions rewritten per platform (TikTok first, link in bio on TikTok and IG, link in post on FB and Threads); social skill inline; owner to review and post |

## Done: BL-MKT-001 (queued by the owner 2026-12-08 23:40:04)

- **BL-MKT-001: 20-second vertical promo of RAFAEL for Reels, with the Sensei voice.** 9:16 (1080x1920), about 20 s, Japanese Sensei lines as the voice (`app/assets/voice/*_ja.ogg`, captions in English). The owner allows splicing in their own TV footage (3840x2160 HEVC, 30 fps, AAC audio, 26.8 s; read it in place, keep it out of the repo). Other sources: TV screenrecord over adb (ask first), `docs/assets/` images, `web/voice-core/`, `video/bg*.html`. Feeds L4 (FB, Threads, IG captions). Keep it original (ADR-006): no anime art, lettering or voice.

## Open items

- No PRD or user journey: launch and later modes read the code and README only
- ADR rationales are not recorded in any doc; confirm or correct ADR-001 to ADR-007
- Captures show linked watch history once an account is linked (BL-DOC-003); the owner accepted their Stremio posters in the current README images (2026-12-08)

## Guardrails

- Follow `docs/memory/03-rules.md`.
