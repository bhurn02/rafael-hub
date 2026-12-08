# Records the TV screen to an MP4 on this PC, plus a 9:16 vertical cut for Reels / TikTok / Shorts.
# Usage:  .\scripts\record.ps1                 (60 s)
#         .\scripts\record.ps1 -Seconds 150    (Android records at most 180 s per take; longer runs are joined)
# Note: Android 11's screen recorder captures picture only, no sound. For Rafael's voice, film the TV with
# a phone at the same time and use its audio, or add music in your editor.
param([int]$Seconds = 60, [string]$Tv, [string]$Out = "$env:USERPROFILE\Videos\RAFAEL")

. "$PSScriptRoot\tv.ps1"   # sets $adb and $Tv (-Tv, or the one TV adb sees)
New-Item -ItemType Directory -Force $Out | Out-Null
$stamp = Get-Date -Format 'yyyy-MM-dd_HHmmss'
$parts = @(); $left = $Seconds; $n = 0
"Recording $Seconds s... use the remote now."
while ($left -gt 0) {
    $take = [Math]::Min(180, $left); $n++
    & $adb -s $Tv shell "screenrecord --bit-rate 16000000 --time-limit $take /sdcard/rafael_rec_$n.mp4" 2>$null | Out-Null
    $local = Join-Path $Out "part_$n.mp4"
    & $adb -s $Tv pull "/sdcard/rafael_rec_$n.mp4" $local | Out-Null
    & $adb -s $Tv shell "rm /sdcard/rafael_rec_$n.mp4"
    $parts += $local; $left -= $take
}
$wide = Join-Path $Out "rafael_$stamp.mp4"
if ($parts.Count -eq 1) { Move-Item $parts[0] $wide -Force }
else {
    $list = Join-Path $Out 'parts.txt'
    $parts | ForEach-Object { "file '$($_ -replace '\\','/')'" } | Set-Content $list -Encoding ascii
    ffmpeg -v error -y -f concat -safe 0 -i $list -c copy $wide
    Remove-Item $list, $parts
}
# 9:16 vertical: the centre of the screen (voice core + tiles), scaled to 1080x1920
$tall = Join-Path $Out "rafael_${stamp}_vertical.mp4"
ffmpeg -v error -y -i $wide -vf "crop=608:1080:656:0,scale=1080:1920:flags=lanczos,fps=30" -c:v libx264 -crf 18 -preset slow -pix_fmt yuv420p -movflags +faststart $tall
"Saved:`n  $wide`n  $tall"
