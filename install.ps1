# Installs RAFAEL on the TV. Nothing is uninstalled; -SetHome disables (not removes) Google TV home so RAFAEL wins.
# Usage:  .\install.ps1                 install + let Recent read app usage (Home stays Google TV)
#         .\install.ps1 -SetHome        also make RAFAEL the Home screen
#         .\install.ps1 -Screensaver    also make RAFAEL the screensaver
# Undo everything:  .\scripts\restore-home.ps1 [-Uninstall]
param([switch]$SetHome, [switch]$Screensaver, [string]$Tv)

. "$PSScriptRoot\scripts\tv.ps1"   # sets $adb and $Tv (-Tv, or the one TV adb sees)
& $adb -s $Tv install -r "$PSScriptRoot\RAFAEL.apk"
& $adb -s $Tv shell "appops set io.rafael.home GET_USAGE_STATS allow"
& $adb -s $Tv shell "pm grant io.rafael.home android.permission.RECORD_AUDIO"   # Rafael listening (hold OK)
if ($SetHome) {
    & $adb -s $Tv shell "cmd role add-role-holder --user 0 android.app.role.HOME io.rafael.home"
    & $adb -s $Tv shell "cmd package set-home-activity io.rafael.home/.MainActivity"
    # Google TV launcher outranks any other home on this TV: disable it (restore-home.ps1 re-enables it)
    & $adb -s $Tv shell "pm disable-user --user 0 com.google.android.tvlauncher"
    & $adb -s $Tv shell "am start -a android.intent.action.MAIN -c android.intent.category.HOME" | Out-Null
}
if ($Screensaver) { & $adb -s $Tv shell "settings put secure screensaver_components io.rafael.home/.RafaelDream" }
"Home is now:"; & $adb -s $Tv shell "cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME" | Select-Object -Last 1
"Screensaver: $(& $adb -s $Tv shell 'settings get secure screensaver_components')"
