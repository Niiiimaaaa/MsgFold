# Compression research preview — 2.2.0

## Sources and scope

- [Bornomala](https://github.com/Mayamoho/bornomala): pretrained language-specific PPM and held-out evaluation. Its Bengali results are self-reported and not a Persian benchmark.
- [Stats3 paper](https://doi.org/10.4236/ijcns.2013.612053): precomputed language statistics for short messages. [SMAC](https://github.com/servalproject/smac) is GPLv2; no source code was copied.
- [Unishox2](https://github.com/siara-cc/Unishox2): short Unicode string compression and codec selection. No implementation was imported.

The four new candidates reuse our existing PPM arithmetic coder with immutable language-biased priors. New profiles use original synthetic Persian/English sentences plus the existing mixed training string. This is not a real-corpus trained model, not an implementation of those projects, and not a head-to-head benchmark against them. No new runtime dependency. No private messages used.

## Results

Same 42 previous synthetic fixtures, plus 20 additional synthetic fixtures written after the new priors were frozen. Compared using the actual 2.1.0 source and the 2.2.0 source in separate JVMs. The old samples are engineering fixtures, not a population sample. New fixtures are also synthetic, not independently sampled real conversations.

| Metric | 2.1.0 | 2.2.0 |
|---|---:|---:|
| Payload bytes (62) | 2441 | 2310 |
| Persian plain characters | 4033 | 3820 |
| English plain characters | 3138 | 2976 |
| Persian protected characters | 6808 | 6597 |
| English protected characters | 5308 | 5146 |
| Persian plain estimated segments | 84 | 79 |
| English plain estimated segments | 62 | 62 |
| Persian protected estimated segments | 129 | 127 |
| English protected estimated segments | 63 | 63 |

30 of 62 payloads improved; 32 unchanged, none worsened. Segment count uses a standard estimate, not operator measurements. Improvements are not guaranteed on arbitrary text.

## Validation and release gate

Prior CoreTest and ReleaseTest completed successfully; ResearchTest passed separately (640 direct profile roundtrips, 40 truncated profile rejections, all four new method IDs selected and tested in protected/plain modes). 12 old-to-new and 12 new-compatibility-to-old frames passed using separate compiled JVM versions. Desktop shared-codec self-test and Linux Swing smoke test passed. The combined test command exceeded this environment's execution time limit after the old suite completed; the new test ran separately and passed.

Android APK build, Android Keystore and UI, carrier transmission, Windows portable build, mobile latency/memory and full security audit are unverified. Do not publish as stable until these checks pass. Use the existing signing key and signed APK for upgrading official installs; no new secrets.

## Next steps

Obtain appropriately licensed Persian conversational and English SMS corpora, document provenance and split training/validation/test data before training, build compact frozen priors and compare against this baseline and external compressors on the identical test set. Measure weighted SMS segments, runtime and peak memory on older Android devices. Keep new wire IDs for model revisions.
