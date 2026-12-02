#!/usr/bin/env python3
"""Prepare private research splits from locally downloaded public datasets.
No training records or candidate model are published automatically.
UCI dataset: CC BY 4.0, Almeida & Hidalgo, DOI 10.24432/C5CC84.
Shekasteh: MIT repository; review underlying source rights before model distribution.
"""
import argparse, csv, hashlib, io, pathlib, zipfile

def clean(rows):
    return sorted(set(s for s in rows if s and '\n' not in s and '\r' not in s and len(s.encode('utf-8')) <= 2000))

def groupkey(s):
    # Conservative duplicate grouping, without modifying original evaluated text.
    return ' '.join(s.casefold().split())

def save(out, name, rows):
    p=out/name
    p.write_text('\n'.join(rows)+'\n', encoding='utf-8')
    return len(rows)

def main():
    p=argparse.ArgumentParser();p.add_argument('--uci',type=pathlib.Path,required=True);p.add_argument('--persian-dev',type=pathlib.Path,required=True);p.add_argument('--persian-test',type=pathlib.Path,required=True);p.add_argument('--output',type=pathlib.Path,required=True);a=p.parse_args();a.output.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(a.uci) as z:
        name=next(n for n in z.namelist() if n.rsplit('/',1)[-1]=='SMSSpamCollection')
        sms=[]
        raw=z.read(name)
        try: text=raw.decode('utf-8'); encoding='UTF-8'
        except UnicodeDecodeError: text=raw.decode('latin-1'); encoding='ISO-8859-1 fallback'
        print('UCI text encoding:',encoding)
        for line in text.splitlines():
            if line.startswith('ham\t'):sms.append(line.split('\t',1)[1])
    train=[];test=[]
    for s in clean(sms):
        split=int.from_bytes(hashlib.sha256(groupkey(s).encode('utf-8')).digest()[:8],'big')%5
        (test if split==0 else train).append(s)
    def fa(path):
        with path.open(encoding='utf-8-sig',newline='') as f:return clean(row[0] for row in (line.rstrip('\r\n').split('\t',4) for line in f) if len(row)>=5)
    ftrain=fa(a.persian_dev);ftest=fa(a.persian_test);seen={groupkey(s) for s in ftrain};ftest=[s for s in ftest if groupkey(s) not in seen]
    for name,rows in [('en-train.txt',train),('en-test.txt',test),('fa-train.txt',ftrain),('fa-test.txt',ftest)]:print(name,save(a.output,name,rows))
    for path in [a.uci,a.persian_dev,a.persian_test]:print(path.name,hashlib.sha256(path.read_bytes()).hexdigest())
if __name__=='__main__':main()
