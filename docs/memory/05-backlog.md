# RAFAEL Hub Backlog (Future Phases)

**Updated:** 2026-12-08 19:02:43 (project-studio icm-setup)
**Priority flags:** Green = Core · Yellow = Post-Core · Red = Nice-to-Have

---

| ID | Item | Priority | Source |
|---|---|---|---|
| BL-REL-001 | Add an MIT `LICENSE` for the public release | Green | launch intake 2026-12-08 |
| BL-REL-002 | Done 2026-12-09: no TV IP default or user path in scripts or renderers (L3a) | Done | launch intake 2026-12-08, `README.md` |
| BL-REL-003 | Signed APK as a GitHub Release (keystore stays private) | Green | launch intake 2026-12-08 |
| BL-REL-004 | Tool-neutral rebuild spec so Claude, Cursor, Codex or Grok can build the theme for other TV models | Green | launch intake 2026-12-08 |
| BL-DOC-001 | Capture `shared-clean-up-01-result.png` (TODO(capture) in README) | Yellow | docs D3 ledger |
| BL-QA-001 | No automated tests or lint; gate is build plus on-TV check | Yellow | `build.ps1` |
| BL-UI-001 | Done 2026-12-08: `design/*.dc.html` and `video/bg*.html` load bundled fonts (`app/assets/fonts`, `design/fonts/NotoSansRunic`) | Done | rules scan 2026-12-08 |
| BL-UI-002 | `design/Main.dc.html:5` title has an en dash | Red | rules scan 2026-12-08 |
| BL-UI-003 | Teal and cyan radial bokeh in `design/` and `video/bg.html` trips the blue-gradient scan; theme light, keep unless the owner says otherwise | Red | rules scan 2026-12-08 |
| BL-PORT-001 | Scripts assume Windows and a fixed adb path; macOS and Linux builders need equivalents | Yellow | `build.ps1`, `install.ps1` |
| BL-APP-001 | "Make RAFAEL Home" and usage-access setup from Rafael settings through `AdbSelf`, so the browser install needs no PC | Yellow | launch L1 review 2026-12-08 |
| BL-UI-004 | Done 2026-12-08: EDIT tile ends the favorites row and opens All apps; hints fixed (ADR-011); checked on the TV | Done | on-TV test 2026-12-08 |
| BL-DOC-002 | Done 2026-12-08: `capture.ps1` reaches app options through EDIT and hold OK; home and app-options shots retaken, alt text fixed | Done | capture 2026-12-08 |
| BL-DOC-003 | `capture.ps1` privacy mode: hide Continue watching posters (watch history) in captures | Green | capture 2026-12-08 |
| BL-REL-005 | Done 2026-12-09: `scripts/tv.ps1` picks -Tv, the single adb device, or asks (L3a) | Done | `install.ps1:6`, `scripts/*.ps1` |
| BL-UI-005 | Done 2026-12-08: `fav_edit` spoken name rendered (Kokoro `af_heart`) | Done | ADR-011 |
| BL-MKT-001 | Done 2026-12-09 00:02:10: 20 s vertical Reels promo with the Sensei voice over the owner's TV footage (`video/promo/`) | Done | owner request 2026-12-08 23:40:04 |
