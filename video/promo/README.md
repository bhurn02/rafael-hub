# Reels promo (BL-MKT-001)

A 20 second, 1080x1920, 30 fps vertical promo for Reels, Shorts and TikTok. Rafael speaks the Sensei takes (`app/assets/voice/*_ja.ogg`), with English captions. The core pulses from the same `voice/env.txt` rows the TV app uses.

| Time | Scene | Voice |
|---|---|---|
| 0.0 to 3.0 s | Voice core, RAFAEL wordmark, hook "The Great Sage now runs my TV" with the series name | `boot_ja`: System online. Welcome back, Sensei. |
| 3.0 to 7.9 s | Real TV footage: hold OK, listening, analysis | `analysis_ja`: Understood, Sensei. Starting home screen analysis. |
| 7.9 to 16.3 s | Real TV footage: take over, cleaning, complete | `cleaning_ja`, then `clean_ja` |
| 16.3 to 20.0 s | End card: a home screen for Android TV, free and open source, repo URL (kept above the bottom strip TikTok and Reels cover) | none |

## Render

The footage is the owner's phone clip of RAFAEL on their TV. It is not in the repo. Cut it to frames first, outside the repo (the source is portrait after rotation; the crop keeps the TV and drops the room and the laptop):

```powershell
ffmpeg -ss 4 -t 21 -i "<demo clip>.mp4" -an -vf "scale=1080:1920,crop=1080:700:0:370,fps=30" -q:v 3 "<frames dir>\f%04d.jpg"
```

Then, from this folder:

```powershell
node render.mjs "<frames dir>" ..\..\out\promo\rafael-reels-sensei-20s.mp4
node render.mjs "<frames dir>" ..\..\out\promo\still.jpg --still 1.5,5.5,11.5,18   # preview stills only
```

Needs Node, `playwright-core` with Chromium, and ffmpeg. The voice and app sounds are mixed by ffmpeg at the times in `TIMELINE` (`reels.html`), loudness normalized to -14 LUFS. A different clip needs new `first` frame numbers in `SEGS`.
