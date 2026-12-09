#!/usr/bin/env python3
"""Private evidence recovery, NOT a redistribution authorization.
Use the exact original per-language Tatoeba export. Never substitute a newer snapshot.
Outputs only record IDs/hashes and, if supplied, matching detailed metadata usernames.
"""
import argparse, bz2, csv, hashlib, json
from collections import defaultdict
from pathlib import Path
from prepare_v4 import select, split, tatoeba, codec_map

EXPECTED='f773468f3e7db7dd8ae998371c1a0e6e488b7b9211680dbd5f9cf34ef1ae25b5'

def sha(path):
    with path.open('rb') as f: return hashlib.file_digest(f,'sha256').hexdigest() if hasattr(hashlib,'file_digest') else hashlib.sha256(f.read()).hexdigest()

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source',type=Path,required=True)
    p.add_argument('--detailed',type=Path,help='Optional historical sentences_detailed.tsv.bz2 (ID, language, text, username, dates)')
    p.add_argument('--out',type=Path,required=True)
    a=p.parse_args()
    if sha(a.source)!=EXPECTED: raise SystemExit('Wrong snapshot SHA256; refusing to reconstruct ID 40 from a different corpus.')
    rows=select(tatoeba(a.source,'pes'),15000);parts=split(rows)
    train=[];total=0
    for s in parts[0]:
        n=len(codec_map(s))
        if total+n<=2_000_000:train.append(s);total+=n
    if (len(train),len(parts[1]),len(parts[2]),total)!=(12003,1480,1517,419302):raise SystemExit('Training split differs from R1 provenance; investigate before proceeding.')
    selected=set(train);ids=defaultdict(list)
    with bz2.open(a.source,'rt',encoding='utf-8-sig') as f:
        for line in f:
            v=line.rstrip('\r\n').split('\t')
            if len(v) in (3,4) and v[0].isdigit() and v[1]=='pes' and v[2] in selected:ids[v[2]].append(v[0])
    if set(ids)!=selected:raise SystemExit('Missing sentence IDs')
    by_id={i:s for s,values in ids.items() for i in values};metadata={}
    if a.detailed:
        with bz2.open(a.detailed,'rt',encoding='utf-8-sig') as f:
            for line in f:
                v=line.rstrip('\r\n').split('\t')
                if len(v)>=4 and v[0] in by_id and v[1]=='pes' and v[2]==by_id[v[0]]:metadata[v[0]]=v[3]
    a.out.mkdir(parents=True,exist_ok=False)
    with (a.out/'fa-r1-attribution-evidence.tsv').open('w',encoding='utf-8',newline='') as f:
        w=csv.writer(f,delimiter='\t');w.writerow(['training_index','sentence_sha256','source_id','matching_metadata_username'])
        for k,s in enumerate(train,1):
            for i in sorted(ids[s],key=int):w.writerow([k,hashlib.sha256(s.encode('utf-8')).hexdigest(),i,metadata.get(i,'')])
    report={'source_sha256':EXPECTED,'training_records':len(train),'mapped_bytes':total,'source_ids':len(by_id),'matched_nonempty_usernames':sum(bool(v) for v in metadata.values()),'metadata_sha256':sha(a.detailed) if a.detailed else None,'warning':'Matching detailed metadata is evidence only; verify historical authors, licenses and model redistribution rights separately. Identical duplicate rows may have several IDs. No sentence text or trained model is written.'}
    (a.out/'recovery-summary.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8');print(json.dumps(report,indent=2))
if __name__=='__main__':main()
