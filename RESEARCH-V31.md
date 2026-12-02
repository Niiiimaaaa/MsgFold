# MsgFold 3.1.0 engineering report

## Scope
Baseline is the supplied 3.0.1 source (codec identical to 3.0.0). Changes are independent original Java implementations; no external project code or private user messages are copied. The 3.0.1 empty-counter fixes are retained. The model uses original common-word lists and frozen synthetic priors, not a downloaded language corpus. The old 32 candidates are still available; eight new candidates use IDs 32–39 and are bounded to 4096 bytes. The escape/header overhead of new GSM-85 frames is accounted for by requiring a two-byte improvement over old candidates.

## Reproducible results
`tests/V31Benchmark.java` tests 102 existing fixtures and 40 additional synthetic examples authored after freezing the new dictionaries. This is a regression set, not a representative real-world corpus. Reproduce with `bash tests/run-core.sh`. The CSV contains no original message text. Plain frame lengths are computed with actual encoders; protected frame lengths are derived from fixed frame sizes and checked with actual encrypted frames in the dedicated tests. SMS estimates assume ordinary 160/153 GSM septets and 70/67 UTF-16 units. Actual billing is not established.

| Metric | 3.0.0/3.0.1 | 3.1.0 |
|---|---:|---:|
| Packed bytes | 5352 | 5298 |
| Persian plain characters | 8419 | 8338 |
| English plain characters | 6886 | 6834 |
| Persian protected characters | 14384 | 14303 |
| English protected characters | 11856 | 11804 |
| Persian plain SMS | 169 | 168 |
| English plain SMS | 142 | 142 |
| Persian protected SMS | 284 | 283 |
| English protected SMS | 145 | 144 |

12/142 improved payloads; zero regressions in all nine compared metrics. Fresh 40 fixtures: 1336 -> 1328 bytes; 2/40 improved; Persian plain SMS 43 -> 42. The incremental improvement is small (1.01% aggregate bytes), not a 3:1 or 5:1 claim. The main release benefit beyond v3.0 is improved interoperability, UI corrections, dual-alphabet estimates and additional bounded options. CPU and memory overhead on real Android hardware remain unmeasured.

## External corpus research
The previous GitHub research run completed according to the user's screenshot. Its actual report archive was not supplied. Downloading UCI from this execution environment failed DNS resolution. The existing external-corpus workflow remains research-only; its report continues to use the 32-path v3.0 baseline for reproducibility. No corpus-derived binary model is included in this release. A future frozen model needs a documented license, provenance, independent held-out validation and a new immutable codec ID.

## Compatibility and security
Same application ID, signing certificate, Keystore preferences, AES-256-GCM, 96-bit tag, 128-bit random salt and PBKDF2-HMAC-SHA256 600000 iterations. No new Android permission. New outgoing frames require v3.1+ unless a compatible mode is selected. Decoder supports prior supported formats. No independent cryptographic audit. The Windows portable build is not Authenticode-signed. Android device/carrier testing and Windows portable testing are still required.
