# MsgFold 3.0.0 — research and validation report

## Scope

Based on the unpublished 2.2.0 source and the 2.1.0 published baseline. Added four deterministic integer context-mixture models (IDs 28–31) using the existing immutable synthetic language priors; no external model or external codec implementation was imported. Persian adaptive Base42 (letters and Persian digits) reduces representation overhead when shorter than Base32. GSM-85 remains unchanged. Protected frames retain the existing 29-byte overhead, AES-256-GCM 96-bit tag, 16-byte salt, and PBKDF2-HMAC-SHA256 at 600,000 iterations. The model change does not constitute a security audit. Original v2.0–v2.1 compatibility mode emits old codec IDs and Base32 only. Version code 11, package ir.parspack.sms, unchanged KeyVault and signing key.

## Benchmark

102 synthetic engineering inputs: 62 existing fixtures and 40 separately written after the model changes. Not a real-world representative or independent sampled corpus. Benchmark uses the frozen 24/28/32 candidate subsets; the 62-case historical baseline totals match the original v2.2 report. Plain frames are encoded and decoded; encrypted lengths are calculated exactly from fixed wire overhead and radix block sizes, not obtained by encrypting every row. Encrypted roundtrips and tampering are tested separately.

| Metric | v2.1 | v2.2 | v3.0 |
|---|---:|---:|---:|
| Packed bytes | 4361 | 4091 | 4016 |
| Persian plain units | 7187 | 6752 | 6307 |
| English plain units | 5594 | 5256 | 5161 |
| Persian protected units | 11749 | 11318 | 10591 |
| English protected units | 9164 | 8826 | 8731 |
| Persian plain estimated SMS | 149 | 138 | 126 |
| English plain estimated SMS | 103 | 102 | 102 |
| Persian protected estimated SMS | 217 | 215 | 209 |
| English protected estimated SMS | 105 | 105 | 105 |
| Aggregate payload bits/Unicode code point | 3.573 | 3.352 | 3.290 |

65 of 102 payloads improved compared with v2.1; 49 improved compared with v2.2; none of the 102 increased in payload size, wire length, or estimated segments. On the 40 new fixtures, 24 payloads improved relative to v2.2. The segment improvements are modest, mostly in Persian. Results do not imply a guaranteed 3:1 or 5:1 ratio. Raw fallback remains a candidate, but encoding may expand arbitrary inputs. No plaintext fallback is emitted without the user's explicit decision.

Reproduce: `bash tests/run-core.sh` runs tests. To reproduce the benchmark, compile the four core files plus ReleaseTest, FinalBenchmark, ResearchBenchmark, and V3Benchmark using javac --release 17 and run `ir.parspack.sms.V3Benchmark`. See `tests/v3-benchmark.csv`.

## External-corpus research (not shipped in the runtime)

The local execution environment could not download the real corpora. The training/evaluation tool is implemented and smoke-tested with original synthetic lines; full dataset evaluation has NOT run. The new manual `research.yml` workflow fetches public data, records the source commit and hashes, trains bounded context tables on the training split, excludes exact duplicate records, and reports held-out comparisons. Models are research-only and have no wire IDs; neither source text nor candidate model files are uploaded by CI. The current model must remain frozen for IDs 28–31.

- English: [UCI SMS Spam Collection](https://archive.ics.uci.edu/dataset/228/sms+spam+collection), Almeida & Hidalgo, DOI 10.24432/C5CC84, CC BY 4.0 as declared by UCI. Only ham rows; deterministic hash-grouped 80/20 split. This is a historic English SMS corpus, not representative of all current messages.
- Persian: [Shekasteh](https://github.com/rasoolims/Shekasteh), dev for exploratory training and test for held-out evaluation. Repository declares MIT; original genres include subtitles, novels and forums, so underlying rights require review before distributing any model. The same source/work may occur in both splits; no guarantee of semantic or source-level independence. The code filters exact and whitespace/casefold duplicate groups. The [ParsMap](https://huggingface.co/datasets/sbunlp/ParsMap) corpus is gated; no acceptance or license bypass attempted.
- Inspiration: [Bornomala](https://github.com/Mayamoho/bornomala), [Stats3](https://doi.org/10.4236/ijcns.2013.612053), [SMAC](https://github.com/servalproject/smac), and [Unishox2](https://github.com/siara-cc/Unishox2). No code copied; no direct head-to-head benchmark claimed.

The research model uses a two-pass context-frequency selection (max 16,384 contexts by default, order 0–3, up to 2 MB of mapped training bytes), deterministic integer frequencies and sparse export. It measures the candidate standalone and a hypothetical adaptive selection versus v3 on identical held-out text; encrypted segment estimates assume unchanged protocol overhead. This is an exploratory prototype, not a fully validated corpus-scale production training system. More data, stronger source-level splits, external codec comparison and mobile latency/peak heap measurements are required for a major performance claim.

## Release gate

Passed local JVM suites and Linux Swing smoke test; old/new compatibility tested with independent 2.1 and 2.2 JVM builds. Android SDK/Gradle and Windows packaging not available in this environment. Build the signed APK with existing GitHub secrets, verify certificate and permissions, install over official v2.1 without uninstalling, verify saved passphrase, test both alphabets over real carrier SMS including Persian digit preservation, and test Windows portable. Keep v2.1 as latest stable until verified. No independent cryptographic security audit. No automatic changes to the public repository.
