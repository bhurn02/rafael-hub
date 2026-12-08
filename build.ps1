# Builds RAFAEL.apk without Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Needs: Android SDK build-tools 34.0.0 + platforms;android-34 (in %LOCALAPPDATA%\Android\Sdk) and a JDK.
$ErrorActionPreference = 'Stop'
$sdk  = "$env:LOCALAPPDATA\Android\Sdk"
$bt   = "$sdk\build-tools\34.0.0"
$jar  = "$sdk\platforms\android-34\android.jar"
$app  = "$PSScriptRoot\app"
$out  = "$PSScriptRoot\out"
if (-not (Test-Path $jar)) { throw "Android platform 34 missing: run sdkmanager first (see README)." }

Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force "$out\res", "$out\gen", "$out\classes" | Out-Null

& "$bt\aapt2.exe" compile --dir "$app\res" -o "$out\res.zip"
& "$bt\aapt2.exe" link -o "$out\unsigned.apk" -I $jar --manifest "$app\AndroidManifest.xml" `
    --java "$out\gen" --min-sdk-version 26 --target-sdk-version 29 "$out\res.zip"
if ($LASTEXITCODE) { throw 'aapt2 link failed' }
# aapt2 on Windows stores asset paths with backslashes; add them ourselves (forward slashes, media stored)
& python "$PSScriptRoot\tools\add_assets.py" "$out\unsigned.apk" "$app\assets"
if ($LASTEXITCODE) { throw 'adding assets failed' }
# API keys for Continue watching (Trakt, TMDB): secrets.properties in the repo root, git-ignored, packed only into the APK
if (Test-Path "$PSScriptRoot\secrets.properties") {
    New-Item -ItemType Directory -Force "$out\secrets" | Out-Null
    Copy-Item "$PSScriptRoot\secrets.properties" "$out\secrets\secrets.properties"
    & python "$PSScriptRoot\tools\add_assets.py" "$out\unsigned.apk" "$out\secrets" | Out-Null
}

$src = Get-ChildItem -Recurse "$app\src", "$out\gen" -Filter *.java | ForEach-Object FullName
# javac writes notes to stderr; Windows PowerShell would turn those into a terminating error under 'Stop'
$ErrorActionPreference = 'Continue'
& javac -nowarn --release 8 -classpath $jar -d "$out\classes" @src 2>&1 | ForEach-Object { "$_" } | Where-Object { $_ -notmatch 'warning: \[options\]|^1 warning|^3 warnings|^Note:' }
$javacExit = $LASTEXITCODE
$ErrorActionPreference = 'Stop'
if ($javacExit) { throw 'javac failed' }

$classes = Get-ChildItem -Recurse "$out\classes" -Filter *.class | ForEach-Object FullName
& "$bt\d8.bat" --min-api 26 --lib $jar --output $out @classes
if ($LASTEXITCODE) { throw 'd8 failed' }

Push-Location $out
& "$bt\aapt.exe" add unsigned.apk classes.dex | Out-Null
Pop-Location

& "$bt\zipalign.exe" -f -p 4 "$out\unsigned.apk" "$out\aligned.apk"
$ks = "$PSScriptRoot\rafael.keystore"
if (-not (Test-Path $ks)) {
    $kt = Join-Path (Split-Path (Get-Command java).Source) 'keytool.exe'
    if (-not (Test-Path $kt)) { $kt = Get-ChildItem "$env:ProgramFiles\Java" -Recurse -Filter keytool.exe | Select-Object -First 1 -ExpandProperty FullName }
    & $kt -genkeypair -keystore $ks -alias rafael -keyalg RSA -keysize 2048 -validity 10000 `
        -storepass rafael-home -keypass rafael-home -dname "CN=RAFAEL Home" 2>&1 | Out-Null
}
& "$bt\apksigner.bat" sign --ks $ks --ks-pass pass:rafael-home --key-pass pass:rafael-home --out "$PSScriptRoot\RAFAEL.apk" "$out\aligned.apk"
if ($LASTEXITCODE) { throw 'apksigner failed' }
"Built: $PSScriptRoot\RAFAEL.apk  ($([math]::Round((Get-Item "$PSScriptRoot\RAFAEL.apk").Length/1MB,1)) MB)"
