#!/usr/bin/env python3
import re,sys,pathlib
s=pathlib.Path(sys.argv[1]).read_text()
permissions=set(re.findall(r"uses-permission[^:]*:\s*name='([^']+)'",s))
expected={'android.permission.SEND_SMS','android.permission.READ_PHONE_STATE'}
if permissions!=expected:
    raise SystemExit(f'Permission mismatch: expected {expected}, got {permissions}')
print('Exact Android permission allowlist verified:', sorted(permissions))
