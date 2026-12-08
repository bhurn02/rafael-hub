# Shared by install.ps1 and scripts\*.ps1: finds adb and picks the TV. Dot-source it: . "$PSScriptRoot\scripts\tv.ps1"
# Sets $adb and $Tv. With -Tv given, connects to it (port 5555 if none). Without -Tv, uses the one device
# `adb devices` lists, asks when there are several, and stops when there are none.

function Resolve-Adb {
    $onPath = Get-Command adb -ErrorAction SilentlyContinue
    if ($onPath) { return $onPath.Source }
    foreach ($p in "$env:LOCALAPPDATA\Android\platform-tools\adb.exe", "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe") {
        if (Test-Path $p) { return $p }
    }
    throw "adb not found. Install Android platform-tools and put adb on PATH: https://developer.android.com/tools/releases/platform-tools"
}

function Resolve-Tv([string]$Tv) {
    if ($Tv) {
        if ($Tv -notmatch ':') { $Tv = "${Tv}:5555" }
        & $adb connect $Tv | Out-Null
        if ((& $adb -s $Tv get-state 2>$null) -ne 'device') {
            throw "Could not reach $Tv. Check the TV is on, network debugging is allowed, and accept the prompt on the TV."
        }
        return $Tv
    }
    $devices = @(& $adb devices | Select-Object -Skip 1 | Where-Object { $_ -match "`tdevice$" } | ForEach-Object { ($_ -split "`t")[0] })
    if ($devices.Count -eq 1) { return $devices[0] }
    if ($devices.Count -eq 0) {
        throw "No TV connected. Run again with -Tv <your TV IP> (Settings > Network > About on the TV shows it)."
    }
    "Several devices are connected:"
    for ($i = 0; $i -lt $devices.Count; $i++) { "  [$($i + 1)] $($devices[$i])" }
    $pick = [int](Read-Host "Which one is the TV? (1-$($devices.Count))")
    if ($pick -lt 1 -or $pick -gt $devices.Count) { throw "No device picked." }
    return $devices[$pick - 1]
}

$adb = Resolve-Adb
$Tv  = Resolve-Tv $Tv
"TV: $Tv"
