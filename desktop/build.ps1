$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
$root = (Get-Location).Path
$out = Join-Path $root 'desktop/build'
$version = [regex]::Match((Get-Content app/build.gradle -Raw), "versionName '([0-9]+\.[0-9]+\.[0-9]+)'").Groups[1].Value
if (!$version) { throw 'Missing versionName' }
New-Item -ItemType Directory -Force "$out/classes", "$out/dist" | Out-Null
$core = @('Codec','Compact','BitText','ArithmeticText') | ForEach-Object { "app/src/main/java/ir/parspack/sms/$_.java" }
$sources = @(Get-ChildItem desktop/src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -d "$out/classes" @core @sources
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
$jar = "$out/dist/MsgFold-Desktop-v$version.jar"
& jar --create --file $jar --main-class ir.parspack.sms.DesktopApp -C "$out/classes" . -C desktop/assets msgfold-icon.png -C . LICENSE
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
& java -jar $jar --self-test
if ($LASTEXITCODE -ne 0) { throw 'Self-test failed' }
if ($env:OS -eq 'Windows_NT') {
    $image = "$out/image"
    if (Test-Path "$image/MsgFold") { Remove-Item "$image/MsgFold" -Recurse -Force }
    & jpackage --type app-image --name MsgFold --app-version $version --vendor Nima --icon desktop/assets/msgfold.ico --input "$out/dist" --main-jar (Split-Path $jar -Leaf) --main-class ir.parspack.sms.DesktopApp --dest $image --add-modules "java.desktop,jdk.crypto.ec"
    if ($LASTEXITCODE -ne 0) { throw 'jpackage failed' }
    Copy-Item LICENSE "$image/MsgFold/LICENSE.txt" -Force
    $zip = "$out/MsgFold-Windows-x64-v$version.zip"
    Compress-Archive -Path "$image/MsgFold" -DestinationPath $zip -Force
    Copy-Item $jar $out -Force
    $files = @($zip,"$out/MsgFold-Desktop-v$version.jar")
    $lines = foreach ($f in $files) { "{0}  {1}" -f (Get-FileHash $f -Algorithm SHA256).Hash.ToLowerInvariant(),(Split-Path $f -Leaf) }
    $lines | Set-Content "$out/SHA256SUMS-desktop.txt" -Encoding ascii
}
