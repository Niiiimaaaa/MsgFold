#!/usr/bin/env python3
"""Build public credits from locally recovered evidence, not from invented names."""
import argparse, csv, hashlib, json
from collections import Counter
from pathlib import Path
p=argparse.ArgumentParser(); p.add_argument('--work',type=Path,required=True); p.add_argument('--evidence',type=Path,required=True); p.add_argument('--root',type=Path,default=Path(__file__).resolve().parents[1]); a=p.parse_args()
def sha(p): return hashlib.sha256(p.read_bytes()).hexdigest()
def require(ok,msg):
    if not ok: raise SystemExit(msg)
source='f773468f3e7db7dd8ae998371c1a0e6e488b7b9211680dbd5f9cf34ef1ae25b5'
metadata='de79aae59782098ed1a5d00303c77b29bdf20b7012d3cb4d969de90e144d6bb1'
require(sha(a.work/'fa.bz2')==source,'Persian source mismatch')
require(sha(a.work/'fa-detailed.tsv.bz2')==metadata,'Metadata mismatch')
require(sha(a.work/'en.bz2')=='5f618742ccf2485934b2f56573d6b4f61bc7a6ccc6e87e0c12ddb6a47f554cfa','English source mismatch')
train=a.work/'splits/fa-train.txt'
require(sha(train)=='b8ca31c07c527fc67e9dae789752a960d6ad1e0974073b19702b06381a2f701a','Training file mismatch')
lines=train.read_text(encoding='utf-8').rstrip('\n').split('\n')
require(len(lines)==12003,'Training length mismatch')
summary=json.loads((a.evidence/'recovery-summary.json').read_text(encoding='utf-8'))
require(all(summary.get(k)==v for k,v in dict(source_sha256=source,metadata_sha256=metadata,training_records=12003,mapped_bytes=419302,source_ids=12003,matched_nonempty_usernames=12003).items()),'Recovery summary mismatch')
with (a.evidence/'fa-r1-attribution-evidence.tsv').open(encoding='utf-8',newline='') as f: rows=list(csv.DictReader(f,delimiter='\t'))
require(len(rows)==12003,'Evidence length mismatch')
indices=set(); ids=set(); counts=Counter(); credits=[]
for row in rows:
    i=int(row['training_index']); sid=row['source_id']; name=row['matching_metadata_username']
    require(1<=i<=12003 and i not in indices and sid.isascii() and sid.isdecimal() and sid not in ids and name.strip() and not any(c in name for c in '\t\r\n'), 'Invalid/duplicate evidence row')
    require(hashlib.sha256(lines[i-1].encode('utf-8')).hexdigest()==row['sentence_sha256'],'Training hash mismatch')
    indices.add(i);ids.add(sid);counts[name]+=1;credits.append((sid,name,'https://tatoeba.org/en/sentences/show/'+sid))
require(len(counts)==195,'Contributor count mismatch')
with (a.evidence/'contributors.tsv').open(encoding='utf-8',newline='') as f: supplied={r['username']:int(r['matched_sentences']) for r in csv.DictReader(f,delimiter='\t')}
require(supplied==dict(counts),'Contributor file mismatch')
# Verify ID and username against the actual locally downloaded metadata, and exact original text against source.
import bz2
wanted={sid:(name,lines[int(row['training_index'])-1]) for row,(sid,name,url) in zip(rows,credits)}
for file,is_meta in [(a.work/'fa.bz2',False),(a.work/'fa-detailed.tsv.bz2',True)]:
    found=set()
    with bz2.open(file,'rt',encoding='utf-8-sig') as f:
        for line in f:
            v=line.rstrip('\r\n').split('\t'); sid=v[0]
            if sid not in wanted: continue
            name,text=wanted[sid]
            require(len(v)>=3 and v[1]=='pes' and v[2]==text and (not is_meta or (len(v)>=4 and v[3]==name)),'Source or metadata text mismatch: '+sid)
            found.add(sid)
    require(found==ids,'Missing source or metadata IDs')
out=a.root/'app/src/main/resources/ir/parspack/sms/models'
models={'fa-v4-r1.bin':'d2ed5faa86510712e66d1de2f357bfc144c1b224ff628035e43b4171d567b680','en-v4-r1.bin':'333036f1fb156346f511f615e43857f18271dcec6420578c7f694023220e21eb'}
for name,digest in models.items(): require(sha(out/name)==digest,'Frozen model mismatch: '+name)
for name,header,data in [('TATOEBA-CONTRIBUTORS.tsv',['username','matched_sentences'],sorted(counts.items())),('TATOEBA-SENTENCE-IDS.tsv',['source_id','matching_metadata_username','source_url'],sorted(credits,key=lambda x:int(x[0])))]:
    with (out/name).open('w',encoding='utf-8',newline='') as f:
        w=csv.writer(f,delimiter='\t',lineterminator='\n');w.writerow(header);w.writerows(data)
report={'source':'https://tatoeba.org','source_sha256':source,'metadata_sha256':metadata,'recovery_date':'2026-12-09','training_records':12003,'unique_contributors':195,'matched_records':12003,'model_sha256':models,'source_license_fa':'https://creativecommons.org/licenses/by/2.0/fr/','source_license_en':'https://creativecommons.org/publicdomain/zero/1.0/','scope':'Matching source IDs and snapshot usernames; not an independent legal clearance. No raw sentence text included.','english_source_sha256':sha(a.work/'en.bz2'),'credits_sha256':{n:sha(out/n) for n in ('TATOEBA-CONTRIBUTORS.tsv','TATOEBA-SENTENCE-IDS.tsv')}}
(out/'MODEL-PROVENANCE.json').write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf-8')
print('PASS: 12003 exact records, 195 contributors, both frozen models; public attribution files generated.')
