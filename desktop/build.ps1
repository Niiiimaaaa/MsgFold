$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
$root = (Get-Location).Path
$out = Join-Path $root 'desktop/build'
$version = [regex]::Match((Get-Content app/build.gradle -Raw), "versionName '([0-9]+\.[0-9]+\.[0-9]+)'").Groups[1].Value
if (!$version) { throw 'Missing versionName' }
$label = [regex]::Match((Get-Content 'desktop/src/ir/parspack/sms/DesktopApp.java' -Raw), 'VERSION="([^"]+)"').Groups[1].Value
if ($label -notmatch ('^' + [regex]::Escape($version) + '(?:-RC[0-9]+)?$')) { throw 'Desktop release label mismatch' }
foreach ($dir in @("$out/classes", "$out/dist")) { if (Test-Path $dir) { Remove-Item $dir -Recurse -Force } }
New-Item -ItemType Directory -Force "$out/classes", "$out/dist" | Out-Null
$core = @('Codec','Compact','BitText','ArithmeticText','SparseKnModel','V4Models','SmsTariffEngine','HighDensityTransport','NextFrame','Optimizer5','LegacyCodec','LegacyCompact','LegacyBitText','LegacyArithmeticText','UiText') | ForEach-Object { "app/src/main/java/ir/parspack/sms/$_.java" }
$sources = @(Get-ChildItem desktop/src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -d "$out/classes" @core @sources
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }
$jar = "$out/dist/MsgFold-Desktop-v$label.jar"
& jar --create --file $jar --main-class ir.parspack.sms.DesktopApp -C "$out/classes" . -C app/src/main/resources . -C desktop/assets msgfold-icon.png -C . LICENSE -C . MODEL-NOTICE.txt
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
& python tools/check-bundled-models.py $jar
if ($LASTEXITCODE -ne 0) { throw 'Bundled model verification failed' }
& java -jar $jar --self-test
if ($LASTEXITCODE -ne 0) { throw 'Self-test failed' }
if ($env:OS -eq 'Windows_NT') {
    $image = "$out/image"
    if (Test-Path "$image/MsgFold") { Remove-Item "$image/MsgFold" -Recurse -Force }
    & jpackage --type app-image --name MsgFold --app-version $version --vendor Nima --icon desktop/assets/msgfold.ico --input "$out/dist" --main-jar (Split-Path $jar -Leaf) --main-class ir.parspack.sms.DesktopApp --dest $image --add-modules "java.desktop,java.prefs,jdk.crypto.ec"
    if ($LASTEXITCODE -ne 0) { throw 'jpackage failed' }
    Copy-Item LICENSE "$image/MsgFold/LICENSE.txt" -Force
    Copy-Item MODEL-NOTICE.txt "$image/MsgFold/MODEL-NOTICE.txt" -Force
    $credits = "$image/MsgFold/model-attribution"
    New-Item -ItemType Directory -Force $credits | Out-Null
    foreach ($name in @('TATOEBA-CONTRIBUTORS.tsv','TATOEBA-SENTENCE-IDS.tsv','MODEL-PROVENANCE.json')) {
        Copy-Item "app/src/main/resources/ir/parspack/sms/models/$name" $credits -Force
    }
    $zip = "$out/MsgFold-Windows-x64-v$label.zip"
    Compress-Archive -Path "$image/MsgFold" -DestinationPath $zip -Force
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::OpenRead($zip)
    try {
        $entries = @($archive.Entries | ForEach-Object { $_.FullName.Replace('\','/') })
        foreach ($notice in @('MsgFold/LICENSE.txt','MsgFold/MODEL-NOTICE.txt','MsgFold/MsgFold.exe','MsgFold/model-attribution/TATOEBA-CONTRIBUTORS.tsv','MsgFold/model-attribution/TATOEBA-SENTENCE-IDS.tsv','MsgFold/model-attribution/MODEL-PROVENANCE.json')) {
            if ($notice -notin $entries) { throw "Missing Windows ZIP entry: $notice" }
        }
    } finally { $archive.Dispose() }
    Copy-Item $jar $out -Force
    $files = @($zip,"$out/MsgFold-Desktop-v$label.jar")
    $lines = foreach ($f in $files) { "{0}  {1}" -f (Get-FileHash $f -Algorithm SHA256).Hash.ToLowerInvariant(),(Split-Path $f -Leaf) }
    $lines | Set-Content "$out/SHA256SUMS-desktop.txt" -Encoding ascii
}
