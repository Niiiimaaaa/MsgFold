# MsgFold wire specification — v5

This registry describes the v5 framing in MsgFold 5.1.0. Historical IDs and frozen models are immutable. This is an application-specific format, not a standardized carrier protocol. See `Codec.java`, `NextFrame.java`, `Optimizer5.java` and `HighDensityTransport.java` for the precise implementation.

## Binary framing
- Plain: `F0 || codec-id || compressed payload || CRC32` (unsigned CRC32, four bytes big endian, computed over all preceding bytes). CRC is error detection only, not authentication. With a one-byte ID, overhead is 6 bytes.
- Protected: `F1 || salt[16] || AES-256-GCM(ciphertext) || tag[16]`. The encrypted plaintext is `codec-id || compressed payload`. AAD is the byte F1. The tag is 128 bits. The 96-bit nonce is the first 12 bytes of the freshly generated random salt; a per-salt key is derived. One-byte ID overhead is 34 bytes.
- KDF: encode the exact passphrase as strict UTF-8 (no normalization, no trim), standard padded Base64 (ASCII), then PBKDF2-HMAC-SHA256 with 600000 iterations, salt equal to ASCII `MsgFold-v5-PBKDF2-GCM128` concatenated with the 16-byte random salt; derive 32 bytes. Password preprocessing makes the platform KDF input unambiguously ASCII. This is a new domain-separated profile, not compatible with old ciphertext. No claim of independent security audit. Strong random passphrases are recommended; no anonymity, traffic hiding or metadata privacy is provided by encryption alone.
- Codec ID is canonical unsigned base-128 little-endian varint (up to 3 bytes parsed); currently only IDs 0–41 are valid. Unknown IDs, overlong representations, invalid lengths, invalid UTF-8 and failed authentication/checksums are rejected. Application original/payload byte limit 100000; transport parsing is bounded. GCM encryption occurs once after selecting the outgoing combination, not repeatedly to chase low tariff.

## Transports
| Transport | v5 marker | historical marker |
|---|---|---|
| GSM-85 | ASCII S, then existing canonical Base85 of entire frame | old algorithm-dependent prefixes retained |
| Persian Base32 | existing alphabet; frame header identifies F0/F1 | all old headers retained |
| Persian Base42 | Persian ۰, then existing radix42 | same marker, old header retained |
| Ultra | U+2802 | U+2801 |
| Hybrid | Persian ۲ | Persian ۱ |

New Ultra/Hybrid use the same constrained block encoding and capacity rules but no additional outer CRC, because the new binary frame already has CRC or AEAD. Old Ultra/Hybrid retain outer CRC32. Do not reinterpret a legacy marker as new. Hybrid satisfies the empirical V3 criterion on each estimated segment; carrier-specific transformations are not guaranteed. Transport marker and size remain observable.

## Frozen algorithm registry (same mappings for old IDs and v5 inner IDs)

| ID | Name |
|---:|---|
| 0 | RAW |
| 1 | DEFLATE |
| 2 | DICT-DEFLATE |
| 3 | PHRASE |
| 4 | COMPACT |
| 5 | COMPACT-DEFLATE |
| 6 | EXTENDED-DEFLATE |
| 7 | BIT-PERSIAN |
| 8 | BIT-ENGLISH |
| 9 | BIT-MIXED |
| 10 | ARITHMETIC |
| 11 | COMPACT-ARITHMETIC |
| 12 | UNICODE-MAP |
| 13 | MAP-DEFLATE |
| 14 | MAP-DICT-DEFLATE |
| 15 | MAP-ARITHMETIC |
| 16 | MAP-PPM1 |
| 17 | MAP-PPM2 |
| 18 | COMPACT-PPM1 |
| 19 | COMPACT-PPM2 |
| 20 | MAP-PPM0 |
| 21 | MAP-PPM3 |
| 22 | COMPACT-PPM0 |
| 23 | COMPACT-PPM3 |
| 24 | FA-MAP-PPM3 |
| 25 | EN-MAP-PPM3 |
| 26 | FA-COMPACT-PPM2 |
| 27 | EN-COMPACT-PPM2 |
| 28 | FA-MAP-MIX |
| 29 | EN-MAP-MIX |
| 30 | FA-COMPACT-MIX |
| 31 | EN-COMPACT-MIX |
| 32 | FA-MAP-MIX31 |
| 33 | EN-MAP-MIX31 |
| 34 | FA-COMPACT-MIX31 |
| 35 | EN-COMPACT-MIX31 |
| 36 | FA-WORD |
| 37 | EN-WORD |
| 38 | FA-WORD-MIX |
| 39 | EN-WORD-MIX |
| 40 | FA-SPARSE-KN-R1 |
| 41 | EN-SPARSE-KN-R1 |

IDs 40 and 41 retain the exact v4 model bytes and hashes documented in MODEL-NOTICE.txt. The old 0x20–0x2B collision between v1.0 raw-key encryption and v2.2+ plain frames is handled using legacy authentication where the original key is available. If ambiguous, no authenticated result is claimed without authentication. Historic source evidence and reproducible test manifest are in tests/historical-source-manifest.tsv.
