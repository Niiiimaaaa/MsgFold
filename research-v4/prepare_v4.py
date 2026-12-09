#!/usr/bin/env python3
"""Deterministic bounded research splits. No corpus text/model in public reports.
Near duplicate grouping is heuristic (SimHash candidate buckets + exact Jaccard).
PII filter is best effort, not anonymization. Never use private user messages.
"""
import argparse,bz2,hashlib,heapq,re,zipfile,json,unicodedata,sys
from pathlib import Path
from collections import defaultdict
from train_mkn_v4 import codec_map

def digest(s):return hashlib.sha256(s.encode('utf-8')).digest()
def key(s):return ' '.join(unicodedata.normalize('NFC',s).casefold().split())
PII=re.compile(r'(?i)https?://|\b[^\s@]+@[^\s@]+\.[^\s@]+|(?:\d[\s().+-]*){7,}')
def accepted(s):return 10<=len(s)<=500 and '\t' not in s and '\n' not in s and '\r' not in s and not PII.search(s) and len(codec_map(s))<=4096

def select(rows,cap):
    seen={};
    for s in rows:
        if not accepted(s):continue
        k=key(s)
        if k not in seen or s<seen[k]:seen[k]=s
    return heapq.nsmallest(cap,seen.values(),key=lambda s:(digest(key(s)),s))

def grams(s):
    s=key(s);return set(s[i:i+5] for i in range(len(s)-4)) or {s}
def simhash(g):
    w=[0]*64
    for t in sorted(g):
        h=int.from_bytes(digest(t)[:8],'big')
        for i in range(64):w[i]+=1 if (h>>i)&1 else -1
    return sum((1<<i) for i,x in enumerate(w) if x>=0)

def split(rows):
    parent=list(range(len(rows))); buckets=defaultdict(list); gs=[]
    def root(i):
        while parent[i]!=i:parent[i]=parent[parent[i]];i=parent[i]
        return i
    for i,s in enumerate(rows):
        g=grams(s); h=simhash(g); prior=set()
        for b in range(4):
            k=(b,(h>>(16*b))&65535);prior.update(buckets[k]);buckets[k].append(i)
        for j in sorted(prior):
            if 5*len(g&gs[j])>=4*len(g|gs[j]):
                a,b=root(i),root(j);parent[max(a,b)]=min(a,b)
        gs.append(g)
    groups=defaultdict(list)
    for i,s in enumerate(rows):groups[root(i)].append(s)
    out=[[],[],[]]
    for group in groups.values():
        h=int.from_bytes(digest(min(key(s) for s in group))[:8],'big')%10
        out[0 if h<8 else 1 if h==8 else 2].extend(group)
    return out

def tatoeba(path,lang):
    # Standard export: ID, language, text. CC0 export: same + last modified.
    # Do not let the CC0 date become part of the text (and fail the tab filter).
    counts={3:0,4:0}; skipped=0
    with bz2.open(path,'rt',encoding='utf-8-sig') as f:
        for line in f:
            a=line.rstrip('\r\n').split('\t')
            if len(a) in (3,4) and a[0].isdigit() and a[1]==lang:
                counts[len(a)]+=1
                yield a[2]
            else:skipped+=1
    print(f'{lang}: parsed 3-column={counts[3]}, 4-column={counts[4]}, skipped={skipped}',file=sys.stderr,flush=True)
    if not sum(counts.values()):raise ValueError(f'No recognized Tatoeba rows for {lang}; check export format')
def uci(path):
    with zipfile.ZipFile(path) as z:
        name=next(n for n in z.namelist() if n.rsplit('/',1)[-1]=='SMSSpamCollection');raw=z.read(name)
    try:s=raw.decode('utf-8')
    except UnicodeDecodeError:s=raw.decode('latin-1')
    for line in s.splitlines():
        if line.startswith('ham\t'):yield line[4:]
def save(path,rows):
    path.write_text('\n'.join(rows)+'\n',encoding='utf-8');return len(rows)
def main():
    p=argparse.ArgumentParser();p.add_argument('--fa',type=Path,required=True);p.add_argument('--en',type=Path,required=True);p.add_argument('--uci',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--cap',type=int,default=15000);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=True)
    info={};seen=set()
    for lang,path,code in [('fa',a.fa,'pes'),('en',a.en,'eng')]:
        rows=select(tatoeba(path,code),a.cap);parts=split(rows)
        print(f'{lang}: selected={len(rows)}, train/dev/test={list(map(len,parts))}',file=sys.stderr,flush=True)
        if min(map(len,parts))<20:raise ValueError(f'Insufficient {lang} data: selected={len(rows)}, train/dev/test={list(map(len,parts))}')
        # Cap training in mapped bytes, deterministic order; preserve disjoint split.
        training=[];total=0
        for s in parts[0]:
            n=len(codec_map(s))
            if total+n<=2_000_000:training.append(s);total+=n
        parts[0]=training
        for name,part in zip(('train','dev','test'),parts):info[f'{lang}-{name}']=save(a.out/f'{lang}-{name}.txt',part)
        info[lang+'-mapped-train-bytes']=total
        seen.update(key(s) for part in parts for s in part)
    ood=[s for s in select(uci(a.uci),3000) if key(s) not in seen];info['en-ood']=save(a.out/'en-ood.txt',ood)
    for tag,p in [('fa',a.fa),('en',a.en),('uci',a.uci)]:info[tag+'-sha256']=hashlib.sha256(p.read_bytes()).hexdigest()
    print(json.dumps(info,indent=2,sort_keys=True))
if __name__=='__main__':main()
