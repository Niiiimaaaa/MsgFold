#!/usr/bin/env python3
import hashlib,sys,zipfile
expected={"fa-v4-r1.bin":"d2ed5faa86510712e66d1de2f357bfc144c1b224ff628035e43b4171d567b680","en-v4-r1.bin":"333036f1fb156346f511f615e43857f18271dcec6420578c7f694023220e21eb"}
with zipfile.ZipFile(sys.argv[1]) as z:
    for name,digest in expected.items():
        path="ir/parspack/sms/models/"+name
        assert z.namelist().count(path)==1, "Missing/duplicate bundled model: "+path
        assert hashlib.sha256(z.read(path)).hexdigest()==digest,"Wrong bundled model: "+path
        print("Verified",path,digest)

    from pathlib import Path
    root = Path(__file__).resolve().parents[1] / "app/src/main/resources/ir/parspack/sms/models"
    for name in ("NOTICE.txt", "TATOEBA-CONTRIBUTORS.tsv", "TATOEBA-SENTENCE-IDS.tsv", "MODEL-PROVENANCE.json"):
        path = "ir/parspack/sms/models/" + name
        assert z.namelist().count(path) == 1, "Missing/duplicate notice: " + path
        assert z.read(path) == (root / name).read_bytes(), "Incorrect notice: " + path
        print("Verified attribution", path)
