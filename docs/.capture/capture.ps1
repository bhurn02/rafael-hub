# Re-shoots the README visuals from the live TV over ADB. Writes docs/assets/*.png and docs/assets/demo.gif.
# Usage:  .\docs\.capture\capture.ps1 [-Tv <your TV IP>] [-SkipCleanUp] [-SkipDemo] [-DemoOnly]
# Needs:  the TV on, RAFAEL installed as Home (.\install.ps1 -SetHome -Screensaver), ffmpeg on PATH for the GIF.
# Note:   the Clean up shot really runs Clean up (force-stops apps on the TV). Pass -SkipCleanUp to leave it out.
# Note:   Recent and Continue watching show what the TV really played; check the PNGs before committing them.
param([string]$Tv, [switch]$SkipCleanUp, [switch]$SkipDemo, [switch]$DemoOnly)
$ErrorActionPreference = 'Stop'

. "$PSScriptRoot\..\..\scripts\tv.ps1"   # sets $adb and $Tv (-Tv, or the one TV adb sees)
$assets = Join-Path $PSScriptRoot '..\assets'
New-Item -ItemType Directory -Force $assets | Out-Null

function Send-Key([string]$key, [int]$times = 1, [int]$waitMs = 450) {
    for ($i = 0; $i -lt $times; $i++) { & $adb -s $Tv shell "input keyevent $key"; Start-Sleep -Milliseconds $waitMs }
}
function Save-Shot([string]$name, [int]$settleMs = 1500) {
    Start-Sleep -Milliseconds $settleMs
    $remote = "/sdcard/rafael_cap.png"
    & $adb -s $Tv shell "screencap -p $remote"
    & $adb -s $Tv pull $remote (Join-Path $assets "$name.png") | Out-Null
    & $adb -s $Tv shell "rm $remote"
    if ((Get-Item (Join-Path $assets "$name.png")).Length -lt 10000) { throw "$name.png looks empty: is the TV screen on?" }
    "  $name.png"
}
function Assert-Rafael([string]$what) {
    $focus = & $adb -s $Tv shell "dumpsys window | grep mCurrentFocus"
    if ("$focus" -notmatch 'io\.rafael\.home') { throw "$what : RAFAEL is not in front ($focus)" }
}
function Reset-Home {                                   # Home while home: closes panels; then pin focus to the favorites row
    Send-Key KEYCODE_HOME 2 1500
    Send-Key KEYCODE_DPAD_UP 4 250
    Assert-Rafael 'reset'
}
function Open-AppTile([int]$index) {                    # 0 All apps, 1 Inputs, 2 Clean up, 3 Settings, 4 Rafael
    Send-Key KEYCODE_DPAD_DOWN 1 600                    # first favorite down lands on All apps (Left there escapes to Recent)
    if ($index) { Send-Key KEYCODE_DPAD_RIGHT $index 350 }
    Assert-Rafael "tile $index"
    Send-Key KEYCODE_DPAD_CENTER 1 1200
}

"Capturing from $Tv"
Send-Key KEYCODE_WAKEUP 1 1500
Send-Key KEYCODE_BACK 1 1500                            # leave the screensaver if it is running
Reset-Home
if (-not $DemoOnly) {
Save-Shot 'shared-home-01-top'

Send-Key KEYCODE_DPAD_RIGHT 8 250                       # EDIT closes the favorites row (some TVs take Menu)
Assert-Rafael 'edit'
Send-Key KEYCODE_DPAD_CENTER 1 1200                     # All apps, on the last favorite
& $adb -s $Tv shell "input keyevent --longpress KEYCODE_DPAD_CENTER"   # hold OK: app options
Save-Shot 'shared-home-02-app-options'
Reset-Home

Open-AppTile 1                                          # Inputs
Save-Shot 'shared-inputs-01-list'
Reset-Home

Open-AppTile 4                                          # Rafael CFG
Save-Shot 'shared-config-01-settings'
Reset-Home

& $adb -s $Tv shell "input keyevent --longpress KEYCODE_DPAD_CENTER"   # hold OK: Rafael listens
Save-Shot 'shared-talk-01-listening' 1200
Send-Key KEYCODE_BACK 1 800                             # stop listening
Reset-Home

Send-Key KEYCODE_DPAD_DOWN 2 700                        # app row, then the page slides to Recent
Save-Shot 'shared-home-03-recent'
Reset-Home

if (-not $SkipCleanUp) {
    & $adb -s $Tv shell "am start -n io.rafael.home/.MainActivity --es rafael_action clean" | Out-Null
    Save-Shot 'shared-clean-up-01-result' 9000           # 600 ms delay, ADB work, then the report line
    Reset-Home
}

& $adb -s $Tv shell "am start -n com.android.systemui/.Somnambulator" | Out-Null   # start the screensaver now
Save-Shot 'shared-screensaver-01-clock' 4000
Send-Key KEYCODE_WAKEUP 1 500
Reset-Home

}

if (-not $SkipDemo) {
    # Hero loop, 25 s (adb key presses are slow): Favorites, hold OK to talk to Rafael, then the screensaver
    $remote = '/sdcard/rafael_demo.mp4'
    $job = Start-Job { param($a, $t, $r) & $a -s $t shell "screenrecord --bit-rate 8000000 --time-limit 25 $r" } -ArgumentList $adb, $Tv, $remote
    Start-Sleep -Milliseconds 1200
    Send-Key KEYCODE_DPAD_RIGHT 2 500
    & $adb -s $Tv shell "input keyevent --longpress KEYCODE_DPAD_CENTER"
    Start-Sleep -Milliseconds 3000                      # listening pulse
    Send-Key KEYCODE_BACK 1 1000
    & $adb -s $Tv shell "am start -n com.android.systemui/.Somnambulator" | Out-Null
    Wait-Job $job | Out-Null; Remove-Job $job
    $mp4 = Join-Path $env:TEMP 'rafael_demo.mp4'
    & $adb -s $Tv pull $remote $mp4 | Out-Null
    & $adb -s $Tv shell "rm $remote"
    $gif = Join-Path $assets 'demo.gif'
    ffmpeg -v error -y -i $mp4 -vf "fps=8,scale=640:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=64[p];[b][p]paletteuse=dither=bayer:bayer_scale=4" $gif
    Remove-Item $mp4
    Send-Key KEYCODE_BACK 1 1000
    Reset-Home
    "  demo.gif ($([Math]::Round((Get-Item $gif).Length / 1MB, 1)) MB)"
}
"Done. Review each image before committing (no personal titles, no dev overlays)."
