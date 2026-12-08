# Product marketing context: RAFAEL Hub

- **Updated:** 2026-12-08 16:18:04
- **README vibe:** 1 Visual
- **Repo visibility:** private (github.com/bhurn02/rafael-hub)

## Target reader

1. The owner, months from now: how to build, install, change and undo it. (Source: `install.ps1`, `scripts/restore-home.ps1`)
2. A tinkerer with an older Android TV (Android 8.0 or newer) who wants a lighter, personal home screen. (Source: `app/AndroidManifest.xml` minSdkVersion 26)

## Painful problem

- The stock Google TV home is heavy on a 2 GB TV and fills the screen with promotions the owner did not ask for. (Source: the TV's own state: `install.ps1 -SetHome` has to disable `com.google.android.tvlauncher` to take Home)
- A plain app cannot free memory or force-stop other apps, so "cleaner" apps on Android TV do little. (Source: `AdbSelf.java` header, `MainActivity.cleanUp`)
- Stremio and Nuvio resume rows exist only inside Google's launcher. (Source: `Watch.java` header; Android restricts Watch Next reads to the system launcher)

## Differentiators (each backed by code)

- Original animated voice core that pulses with the real loudness of Rafael's voice lines. (`VoiceCore.java`, `Audio.level()`, `app/assets/voice/env.txt`)
- Spoken navigation: tile, setting and input names read out on focus, original Kokoro voice `af_heart`. (`Audio.sayName`, `app/assets/voice/names/`)
- Hold OK to talk to Rafael: open apps, search, report memory, clean up. (`Listen.java`, `MainActivity.command`)
- Real Clean up through the TV's own ADB: force-stops apps, kills background processes, trims caches, reports MB freed. (`AdbSelf.java`, `MainActivity.cleanUp`)
- Continue watching from a device-linked Stremio account and Trakt, without typing a password on the TV. (`Watch.java`)
- Inputs list (HDMI, AV) with live connection state. (`MainActivity.showInputs`)
- Screensaver that reuses the voice core. (`RafaelDream.java`)
- Reversible: nothing is uninstalled; one command or a few remote presses bring Google TV back. (`scripts/restore-home.ps1`, README section "Going back")
- No Gradle: one PowerShell script builds and signs the APK. (`build.ps1`)

## Alternatives

- Keep the Google TV home (heavy, ads, resume rows only for apps Google surfaces).
- Third-party launchers (Projectivy, FLauncher): lighter, but no voice core, spoken navigation or ADB-backed clean up.
- By hand: Settings > Apps > Force stop per app, Device Assistant for memory.

## Primary call to action

Build and install it on your TV: `.\build.ps1` then `.\install.ps1 -SetHome -Screensaver`, with the one-command way back right beside it.

## Ownership note

Inspired by the Rafael and "Wise One" visuals of *That Time I Got Reincarnated as a Slime*. All artwork, glyphs and voice are original; the anime's art, lettering and voice are not used. (Source: existing README intro)
