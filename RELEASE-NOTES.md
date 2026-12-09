# MsgFold v5.1.0

[فارسی](RELEASE-NOTES.fa.md)

Lossless offline text compression with optional authenticated encryption, Android and Windows/Java.

- Four independent optimization goals and four output families; five text transports.
- Empirical Iranian SMS cost estimation with editable rates, separate from GSM-7/Unicode segmentation.
- Automatic supported historical-format decoding; both frozen models retained byte-for-byte.
- AES-256-GCM and PBKDF2-HMAC-SHA256 in the current encrypted format; legacy formats retained for compatibility.
- Android direct SMS preview and explicit consent; no Internet or incoming-SMS permission. Desktop copies text, not cellular SMS.
- Persian/English UI, light/dark Android themes, independent settings and audit-driven UI/lifecycle fixes.

## Downloads

Use the signed `MsgFold-v5.1.0.apk`, `MsgFold-Windows-x64-v5.1.0.zip` (extract all files, launch MsgFold.exe), or `MsgFold-Desktop-v5.1.0.jar` (Java 17+). Verify the accompanying SHA256 sums. The Windows launcher is not Authenticode-signed. Android updates require the original signing certificate.

## Notes

No guaranteed compression ratio, carrier price or carrier delivery. SMS may incur charges. Compression alone is not encryption. The static independent audit informed the RC14 fixes; this is not a security certification. See the [engineering guide](docs/ENGINEERING.md), [SMS guide](docs/SMS-TARIFF.md), and [model notice](MODEL-NOTICE.txt).
