#!/usr/bin/env python3
"""Export only the reviewed release tree, not the private Git history."""
import argparse, subprocess, io, tarfile, zipfile, re
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True);a=p.parse_args()
root=Path(__file__).resolve().parents[1]
def git(*args):return subprocess.check_output(['git','-C',str(root),*args])
if git('status','--porcelain','--untracked-files=no').strip():raise SystemExit('Commit final stable changes before export')
files=set(git('ls-tree','-r','--name-only','HEAD').decode().splitlines())
exact={'.gitattributes','.gitignore','LICENSE','MODEL-NOTICE.txt','README.md','README.fa.md','CHANGELOG.md','RELEASE-NOTES.md','RELEASE-NOTES.fa.md','WIRE-PROTOCOL-v5.md','BUILD.ps1','build.gradle','settings.gradle','gradle.properties','app/build.gradle','desktop/README.md','desktop/build.ps1','assets/msgfold-icon.png','.github/workflows/build.yml','.github/workflows/release.yml','.github/workflows/desktop.yml','docs/ENGINEERING.md','docs/ENGINEERING.fa.md','docs/SMS-TARIFF.md','docs/SMS-TARIFF.fa.md','research-v4/prepare_v4.py','research-v4/train_mkn_v4.py','research-v4/recover-fa-provenance.py','research-v4/R1-provenance.json','research-v4/LICENSE','tools/check-bundled-models.py','tools/check-permissions.py','tools/finalize-attribution.py','tools/export-public-source.py','tests/run-core.sh','tests/run-desktop-ui.sh','tests/check-android-ui.py','tests/legacy-fixture.txt','tests/historical-v5.tsv','tests/historical-source-manifest.tsv','tests/tariff-v3-controlled.tsv'}
# Include Java tests actually compiled by the two reproducible test runners.
for script in ('tests/run-core.sh','tests/run-desktop-ui.sh'):
    s=git('show','HEAD:'+script).decode();
    for group in re.findall(r'tests/\{([^}]+)\}\.java',s):exact.update('tests/'+n+'.java' for n in group.split(','))
missing=exact-files
if missing:raise SystemExit('Missing required public paths: '+str(sorted(missing)))
paths=sorted(exact|{f for f in files if f.startswith(('app/src/main/','desktop/src/','desktop/tests/','desktop/assets/'))})
for f in paths:
    if f.endswith(('.jks','.p12','.pfx','.keystore','.pyc')) or '/__pycache__/' in f or '/private-work/' in f:raise SystemExit('Unexpected private path '+f)
for n in ('TATOEBA-CONTRIBUTORS.tsv','TATOEBA-SENTENCE-IDS.tsv','MODEL-PROVENANCE.json'):
    if 'app/src/main/resources/ir/parspack/sms/models/'+n not in paths:raise SystemExit('Missing attribution '+n)
if a.out.exists():raise SystemExit('Output exists; choose a fresh path')
a.out.parent.mkdir(parents=True,exist_ok=True)
with zipfile.ZipFile(a.out,'x',zipfile.ZIP_DEFLATED) as z:
    for f in paths:z.writestr(f,git('show','HEAD:'+f))
print('Exported',len(paths),'files from',git('rev-parse','HEAD').decode().strip(),'to',a.out)
