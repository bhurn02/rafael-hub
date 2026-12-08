# Restores the TV's original Google TV home screen.
# Usage:  .\restore-home.ps1               (switch Home back to Google TV, keep RAFAEL installed)
#         .\restore-home.ps1 -Uninstall    (also uninstall the RAFAEL launcher)
# No PC? See README, 'Going back to the Google TV home screen'. Re-enable Google TV Home FIRST, then uninstall RAFAEL;
# uninstalling RAFAEL while Google TV Home is still disabled leaves the TV with no home screen.
param([switch]$Uninstall, [string]$Tv)

. "$PSScriptRoot\tv.ps1"   # sets $adb and $Tv (-Tv, or the one TV adb sees)
$orig = 'com.google.android.tvlauncher/.MainActivity'   # from backup\*\home-activity.txt
$ours = 'io.rafael.home'

& $adb -s $Tv shell "pm enable --user 0 com.google.android.tvlauncher" | Out-Null
& $adb -s $Tv shell "cmd role remove-role-holder --user 0 android.app.role.HOME $ours" | Out-Null
& $adb -s $Tv shell "cmd role add-role-holder --user 0 android.app.role.HOME com.google.android.tvlauncher" | Out-Null
& $adb -s $Tv shell "cmd package set-home-activity $orig"
# original screensaver (from backup\*\settings-secure.txt)
& $adb -s $Tv shell "pm enable --user 0 com.google.android.backdrop" | Out-Null
& $adb -s $Tv shell "settings put secure screensaver_components com.google.android.backdrop/.Backdrop"
if ($Uninstall) { & $adb -s $Tv uninstall $ours }
& $adb -s $Tv shell "am start -a android.intent.action.MAIN -c android.intent.category.HOME" | Out-Null
"Home is now:"; & $adb -s $Tv shell "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME" | Select-Object -Last 1
