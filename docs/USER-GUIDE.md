# MsgFold 5.1.0 — Complete user and developer guide

[فارسی](../README.fa.md) · [Change history](../CHANGELOG.md) · [SMS engineering and Iranian tariff model](SMS-TARIFF.md) · [Compression, cryptography and protocol](ENGINEERING.md)

<img src="../assets/msgfold-icon.png" width="96" alt="MsgFold">

MsgFold compresses text without loss, optionally encrypts it, and converts the binary result to a text alphabet suitable for sending through a text channel. Android and Windows/Java share the codec. The app can work offline. It is not a network tunneling app, a carrier billing service or an anonymity tool.

MIT licenses the application code. The bundled statistical models have separate source attribution; see [MODEL-NOTICE.txt](../MODEL-NOTICE.txt). The project does not claim independent security certification or universal carrier compatibility.

## Engineering research & reproducibility

**Why can two SMS cost less than one?** MsgFold separates compression, authentication, transport encoding and monetary optimization. Its Hybrid transport uses an exact combinatorial count of valid strings and reversible integer ranking to satisfy the empirical tariff constraint per segment. The protected 74-byte example in the test suite uses 73 Hybrid characters (2 modeled parts, 468 IRR) versus 94 GSM85 characters (1 part, 524 IRR). The optimum changes with the objective and rates.

| Evidence from the v5.1.0 validation | Recorded result |
|---|---:|
| Production compression identifiers / transports | 42 / 5 |
| Source-generated historical fixtures | 285 from 18 archives |
| Goal/family/security round trips | 160 |
| Candidate-ranking comparisons | 14,720 |
| Controlled tariff replay | 80/82 exact; 82/82 nominal |

Explore the full engineering articles, with equations, worked examples, source links, empirical data and scientific references:

- **[From information theory to offline communication](ENGINEERING.md)** — entropy, PPM, sparse language models, AES-GCM, wire framing, interoperability and regression evidence. [فارسی](ENGINEERING.fa.md)
- **[Beyond character counts: SMS capacity, Iranian tariff inference and Hybrid coding](SMS-TARIFF.md)** — GSM-7/Unicode capacity, measured boundary cases, V3 inference, dynamic programming and cost optimization. [فارسی](SMS-TARIFF.fa.md)

These are engineering articles, not independent certification or nationwide billing guarantees. The tariff figures are experimental defaults; the test counts are not a security proof. See the articles for methodology and limitations.

## Quick start
1. Paste or enter original text. Select an optimization goal and, under Settings → Compression, an output format. Leave algorithm selection automatic unless you need a specific expert configuration.
2. Optionally enable encryption. Agree on a strong shared passphrase using a separate secure channel. It is never transmitted with the message. Compression alone is not confidential.
3. Tap Compress (or Compress & encrypt). Review the actual output format, predicted SMS count and estimated cost. A very short or incompressible message can grow; compare the estimates before sending.
4. Copy the exact output, or on Android choose Send compressed SMS and review the recipient, SIM, segmentation and cost before confirming. Send original long text is a separate **plaintext** action even when encryption is enabled.
5. The recipient pastes the received string into Restore. The decoder detects supported wire formats and compression IDs automatically; if protected it needs the correct shared passphrase or historical key. The outgoing format selector has no effect on incoming decoding. Do not edit or normalize encoded strings.

## Settings
| Goal | Optimized measure |
|---|---|
| Lowest SMS cost in Iran | Predicted total price using editable rates and Tariff V3 |
| Fewest SMS parts | Number of modeled segments |
| Fewest output characters | Length of the encoded transport string |
| Maximum lossless compression | Compressed payload bytes, before framing and text encoding |

| Output format | Allowed transports |
|---|---|
| Automatic (recommended) | All compatible transports |
| Persian | Persian Base32 or Base42 |
| English | GSM-85, an ASCII single-septet subset of GSM-7 |
| Unicode | Ultra (Braille) or Hybrid (mixed constrained alphabet) |

Persian itself uses Unicode; the UI's Unicode label specifically denotes high-density non-GSM transports. English is useful if an SMS route does not preserve non-GSM characters. It cannot guarantee delivery. A manually selected format is a hard restriction; changing the goal does not change it. Custom/manual method masks and the outgoing receiver-version profile further restrict the set. Incompatible combinations are rejected, not silently switched. Restore remains independent. Settings → Compression and Settings → Advanced expose the related outgoing settings together so conflicts can be resolved before saving. Advanced also exposes technical details. Reset compression settings restores goal, family, algorithm mode and receiver compatibility to defaults. Cancelling leaves the previous saved settings unchanged.

## Android SMS and privacy
Android 8+ (API 26), target/compile SDK 36. Compression, encryption, restoring and copying need no SMS permission. Direct sending optionally requests SEND_SMS; explicit SIM selection optionally requests READ_PHONE_STATE. System contact picker does not require the address-book permission. No INTERNET or incoming-SMS permission. The program can also open the system messaging app; that app may choose SMS/RCS/MMS under its own rules. Direct SMS review checks Android's returned segment boundaries and exact join. Delivery status is not a guarantee of receipt unless a delivery report is received; reports can be absent or separately charged. Default cap is 20 parts, configurable 1–255, not a network guarantee. No automatic retry or switching SIM. Android may retain sent SMS; MsgFold keeps no message history, but a pending-send marker and preferences can persist. Saved shared passphrase is optional and wrapped with Android Keystore. Clipboard, screen, endpoints and backups outside the app remain risks. Desktop provides copy/paste rather than direct cellular sending.

## Build and verify
Use JDK 17, Gradle 8.11.1, Android SDK 36, Build Tools 35.0.0. `bash tests/run-core.sh` runs the Java tests; `python3 tests/check-android-ui.py` checks source invariants (not UI rendering). `gradle --no-daemon :app:assembleDebug` builds a debug APK; use the maintainer’s signed workflow for an in-place upgrade of a signed APK. Never share signing keys or CI secrets. The workflow verifies the permission allowlist, bundled model hashes and release certificate. On Windows, `desktop/build.ps1` builds the Java JAR and Windows app image (with Java runtime). Run `java -jar MsgFold-Desktop-v5.1.0.jar --self-test`. Do not distribute unsigned or debug builds as stable. Compare SHA256 and signing certificate with a trusted source.

## Learn more / audit
- [SMS encoding, segment boundaries, Iran tariff experiments and economic optimization](SMS-TARIFF.md) ([فارسی](SMS-TARIFF.fa.md))
- [Architecture, compression, cryptographic framing, compatibility and threat model](ENGINEERING.md) ([فارسی](ENGINEERING.fa.md))
- [Frozen wire protocol and codec registry](../WIRE-PROTOCOL-v5.md), [model notice](../MODEL-NOTICE.txt), [release notes](../RELEASE-NOTES.md), `tests/`.
- No claim of certified security, universal operator pricing or guaranteed compression ratio.

## Downloads and source attribution
The release assets are the signed APK, Windows x64 portable ZIP, Java 17+ JAR and SHA256 sums. See [release notes](../RELEASE-NOTES.md). Model credits: [contributors](../app/src/main/resources/ir/parspack/sms/models/TATOEBA-CONTRIBUTORS.tsv), [sentence IDs and source links](../app/src/main/resources/ir/parspack/sms/models/TATOEBA-SENTENCE-IDS.tsv), [provenance and hashes](../app/src/main/resources/ir/parspack/sms/models/MODEL-PROVENANCE.json). The original corpus is not distributed in the release tree.
