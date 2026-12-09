$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Install JDK 17 or add Android Studio JBR to PATH.' }
if (-not (Get-Command gradle -ErrorAction SilentlyContinue)) { throw 'Install Gradle 8.11.1 and add it to PATH, or open this folder in Android Studio and use Build > Build APK(s).' }
if (-not $env:ANDROID_HOME -and -not (Test-Path 'local.properties')) {
    $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
    if (-not (Test-Path $sdk)) { throw 'Install Android SDK Platform 36 and Build Tools 35.0.0 in Android Studio.' }
    $env:ANDROID_HOME = $sdk
}
& gradle --no-daemon :app:assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Gradle build failed.' }
$apk = Join-Path $PSScriptRoot 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apk)) { throw 'APK not found.' }
Write-Host "MsgFold APK: $apk"
