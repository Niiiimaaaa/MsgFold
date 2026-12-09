<div align="center">
  <img src="assets/msgfold-icon-clean.png" width="112" height="112" alt="MsgFold app icon">
  <h1>MsgFold</h1>
  <p><strong>Less text. Smarter messaging.</strong></p>
  <p>Offline lossless text compression, optional authenticated encryption, and SMS cost optimization.</p>
  <p>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/latest"><img src="https://img.shields.io/github/v/release/Niiiimaaaa/MsgFold?style=flat-square&color=0D9488&label=release" alt="Latest release"></a>
    <a href="https://github.com/Niiiimaaaa/MsgFold/actions/workflows/build.yml"><img src="https://github.com/Niiiimaaaa/MsgFold/actions/workflows/build.yml/badge.svg?branch=main" alt="Build test APK"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/code_license-MIT-64748B?style=flat-square" alt="MIT code license"></a>
    <img src="https://img.shields.io/badge/processing-offline-0D9488?style=flat-square" alt="Offline processing">
  </p>
  <p>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-v5.1.0.apk"><img src="https://img.shields.io/badge/Android-Download_APK-087F5B?style=for-the-badge&logo=android&logoColor=white" alt="Download Android APK"></a>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Windows-x64-v5.1.0.zip"><img src="https://img.shields.io/badge/Windows-Portable_ZIP-2563EB?style=for-the-badge" alt="Download Windows ZIP"></a>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Desktop-v5.1.0.jar"><img src="https://img.shields.io/badge/Desktop-Java_JAR-475569?style=for-the-badge" alt="Download Java JAR"></a>
  </p>
  <p>English · <a href="README.fa.md">فارسی</a> · <a href="https://github.com/Niiiimaaaa/MsgFold/releases/latest">Latest release</a> · <a href="CHANGELOG.md">Changelog</a> · <a href="https://github.com/Niiiimaaaa/MsgFold/issues">Report an issue</a></p>
</div>

## What MsgFold is built for

**Stay in touch when mobile data or internet access is unavailable, provided ordinary SMS service still works.** MsgFold is a local text-processing tool, not an internet messenger or a VPN. It was designed around the limited capacity and cost of text-only channels, with particular attention to Persian messages and Iranian SMS billing.

On Android, you can compress a long message, optionally protect its contents with a shared passphrase, compare the estimated number and price of SMS parts, and send the resulting text directly from MsgFold after confirmation. You can also use the phone's messaging app or copy the output into another text channel. The receiver opens MsgFold and restores the exact original message, including whitespace and Unicode characters, using the same passphrase if encryption was enabled. No account, server or internet connection is needed for processing. Desktop shares the codec and supports copy/paste rather than direct cellular sending.

| Situation | What MsgFold offers |
| --- | --- |
| Internet disruption, but SMS still available | Offline message compression, optional encryption and direct Android SMS sending. |
| Long Persian or English messages | Adaptive selection of a lossless codec, with trained language models and a RAW candidate. |
| Expensive SMS | Compare original and encoded text; select a cost, segment-count or character-count objective. The Iranian tariff model is empirical and rates are editable. |
| Text-only channels outside Iran | Compression, encryption, transport selection and segment-count optimization remain useful independently of Iranian tariff rules. |
| Receiving historical MsgFold messages | Automatic recognition of supported older formats, without matching the sender's outgoing settings. |

### Practical uses during internet outages

When internet access is disrupted but SMS service remains available, MsgFold can help exchange information needed for communication and recovery:

- **VPN and proxy configurations:** transfer configuration strings, subscription URLs and connection parameters as lossless text, preserving their exact contents. Enable encryption when they contain credentials or other sensitive values.
- **Website addresses and essential information:** share URLs, contact details, instructions and longer written messages even when online messaging services are inaccessible. Receiving a URL or configuration does not itself restore internet access.
- **Private correspondence over ordinary SMS:** optionally encrypt the compressed message with AES-256-GCM and a strong shared passphrase before sending. This is designed to protect the message contents from carriers and other parties who can access or intercept the transmitted SMS, provided the key and endpoints remain secure. It does not hide the fact that an encrypted message was sent, the sender or recipient numbers, timing, message length or other network metadata. Compression or transport encoding alone provides no confidentiality.

MsgFold does not establish a VPN connection or bypass network restrictions by itself. Both parties need a compatible decoder, and protected messages require the shared passphrase agreed through a separate secure channel. See the [security policy](SECURITY.md) for limitations.

**A concrete compression example:** in the project's recorded JVM benchmark, one 224-byte formal Persian sample compressed to a 38-byte payload (5.89:1, or 83.0% fewer payload bytes). The protected v5 frame would be 72 bytes before transport encoding. This is a measured example for the compression layer, not a promise of 5.89× fewer SMS or a universal average. The final SMS cost also depends on the selected transport and segment boundaries. See [measurements and methodology](docs/ENGINEERING.md#6-reproducible-results-not-marketing-ratios).

MsgFold can be useful without encryption, and encryption can be useful even when compression saves little. Very short or random texts can grow after framing. Both endpoints need a compatible decoder for encoded messages; ordinary SMS coverage is still required for SMS delivery.

## Download & install

| Platform | Requirements | Download |
| --- | --- | --- |
| Android | Android 8.0+ (API 26) | [Signed APK](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-v5.1.0.apk) |
| Windows | x64 · bundled Java runtime | [Portable ZIP](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Windows-x64-v5.1.0.zip) |
| Windows / Linux / macOS | Java 17+ | [Desktop JAR](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Desktop-v5.1.0.jar) |
| Developers | Source, tests and documentation | [Public source ZIP](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-v5.1.0-Public-Source.zip) |

[SHA-256 checksums](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/SHA256SUMS.txt) · [Release notes](RELEASE-NOTES.md)

## Why MsgFold?

| Capability | What it means for you |
| --- | --- |
| Adaptive compression | 42 registered method IDs, including statistical Persian and English models |
| Optional encryption | AES-256-GCM with PBKDF2-HMAC-SHA256 |
| Smart optimization | Four independent goals: cost, SMS count, character count and compressed payload bytes |
| Five transport methods | Base32, Base42, GSM85, Ultra and Hybrid |
| Historical compatibility | Automatic decoding of supported older wire formats |
| Offline & bilingual | Persian/English UI, light/dark themes, shared Android and desktop codec |

## Four-layer architecture

```mermaid
flowchart LR
    A[Original text] --> B[Lossless compression]
    B --> C[Optional encryption]
    C --> D[Text transport encoding]
    D --> E[Copy or send]
    O[Optimization objective] -.-> B
    O -.-> D
```

Conceptual flow; the optimizer evaluates compatible candidates before producing the final frame.

## Research highlight: when two SMS cost less than one

Recorded optimizer example for a 74-byte protected frame:

| Transport | Characters | Modeled parts | Estimated price |
| --- | ---: | ---: | ---: |
| GSM85 | 94 | 1 | 524 IRR |
| Hybrid | 73 | 2 | 468 IRR |

Hybrid is **10.7% cheaper** in this example. The tariff model is empirical, not a carrier guarantee. [Read the full study](docs/SMS-TARIFF.md).

## Quick start

1. Paste or enter original text. Select an optimization goal and, under Settings → Compression, an output format. Leave algorithm selection automatic unless you need a specific expert configuration.
2. Optionally enable encryption. Agree on a strong shared passphrase using a separate secure channel. It is never transmitted with the message. Compression alone is not confidential.
3. Tap Compress (or Compress & encrypt). Review the actual output format, predicted SMS count and estimated cost. A very short or incompressible message can grow; compare the estimates before sending.
4. Copy the exact output, or on Android choose Send compressed SMS and review the recipient, SIM, segmentation and cost before confirming. Send original long text is a separate **plaintext** action even when encryption is enabled.
5. The recipient pastes the received string into Restore. The decoder detects supported wire formats and compression IDs automatically; if protected it needs the correct shared passphrase or historical key. The outgoing format selector has no effect on incoming decoding. Do not edit or normalize encoded strings.

## Engineering research & validation

| Evidence from the v5.1.0 validation | Recorded result |
|---|---:|
| Production compression identifiers / transports | 42 / 5 |
| Source-generated historical fixtures | 285 from 18 archives |
| Goal/family/security round trips | 160 |
| Candidate-ranking comparisons | 14,720 |
| Controlled tariff replay | 80/82 exact; 82/82 nominal |

Explore the full engineering articles, with equations, worked examples, source links, empirical data and scientific references:

- **[From information theory to offline communication](docs/ENGINEERING.md)** — entropy, PPM, sparse language models, AES-GCM, wire framing, interoperability and regression evidence. [فارسی](docs/ENGINEERING.fa.md)
- **[Beyond character counts: SMS capacity, Iranian tariff inference and Hybrid coding](docs/SMS-TARIFF.md)** — GSM-7/Unicode capacity, measured boundary cases, V3 inference, dynamic programming and cost optimization. [فارسی](docs/SMS-TARIFF.fa.md)

These are engineering articles, not independent certification or nationwide billing guarantees. The tariff figures are experimental defaults; the test counts are not a security proof. See the articles for methodology and limitations.

## Documentation & development

- [Complete user guide, settings, privacy and build instructions](docs/USER-GUIDE.md)
- [Wire protocol](WIRE-PROTOCOL-v5.md) · [Desktop build](desktop/README.md) · [Tests](tests/)
- [Security policy](SECURITY.md) · [Release verification, APK signature and audit scope](docs/RELEASE-VERIFICATION.md)
- [MIT application code license](LICENSE) · [Statistical model attribution](MODEL-NOTICE.txt)

Compression alone is not confidential. Encryption does not conceal SMS metadata. Android has no internet or incoming-SMS permission; direct sending and SIM selection may request optional permissions. Prices and compression ratios are not guaranteed.

[Contributors](app/src/main/resources/ir/parspack/sms/models/TATOEBA-CONTRIBUTORS.tsv) · [Sentence IDs](app/src/main/resources/ir/parspack/sms/models/TATOEBA-SENTENCE-IDS.tsv) · [Model provenance](app/src/main/resources/ir/parspack/sms/models/MODEL-PROVENANCE.json)

<div align="center">
  <strong>Created by Nima</strong>
</div>
