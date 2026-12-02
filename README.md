<p align="center">
  <img src="assets/msgfold-icon.png" alt="MsgFold app icon" width="120">
</p>

<h1 align="center">MsgFold</h1>
<p align="center"><strong>More message. Less space.</strong></p>
<p align="center">Offline lossless text compression · Optional encryption · Android &amp; Desktop</p>
<p align="center">Created by <strong>Nima</strong></p>

[![Release](https://img.shields.io/github/v/release/Niiiimaaaa/MsgFold)](https://github.com/Niiiimaaaa/MsgFold/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Niiiimaaaa/MsgFold/total)](https://github.com/Niiiimaaaa/MsgFold/releases)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84)
![Windows](https://img.shields.io/badge/Windows-x64-0078D4)
![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Permissions](https://img.shields.io/badge/Android%20permissions-Zero-green)
![Offline](https://img.shields.io/badge/Runtime-Offline-00897B)

**English** · [فارسی](README.fa.md) · [Changelog](CHANGELOG.md) · [Latest release](https://github.com/Niiiimaaaa/MsgFold/releases/latest)

## Overview

MsgFold is a free, open-source utility for compressing text into a transferable string and restoring it without losing the original content. It is designed particularly for short messages, Persian and English text, URLs and structured text, including situations where an Internet connection is unavailable.

The app does not send or receive SMS itself. Copy its output and send it manually through your ordinary SMS app or another text channel. The recipient pastes the received string into MsgFold to restore it. Both parties must support the outgoing message format. Optional encryption adds confidentiality and authentication to supported protected frames.

Android and desktop share the same Java codec. The Android app requests no permissions and the desktop app does not require network services. No message history is maintained by MsgFold.

## Downloads

**[Download the latest public release](https://github.com/Niiiimaaaa/MsgFold/releases/latest)**

The following files correspond to v3.1.0 and become available when that release is published. If the release is not yet available, use the latest public release above.

| Platform | Download v3.1.0 | Requirements |
|---|---|---|
| Android | [Signed APK](https://github.com/Niiiimaaaa/MsgFold/releases/download/v3.1.0/MsgFold-v3.1.0.apk) | Android 8.0+ (API 26+) |
| Windows | [Portable ZIP](https://github.com/Niiiimaaaa/MsgFold/releases/download/v3.1.0/MsgFold-Windows-x64-v3.1.0.zip) | Windows x64; Java runtime included |
| Windows / Linux / macOS | [Desktop JAR](https://github.com/Niiiimaaaa/MsgFold/releases/download/v3.1.0/MsgFold-Desktop-v3.1.0.jar) | Java 17+ and graphical desktop |

SHA-256 checksums are included with the release assets. Download from the official repository and verify the corresponding file before running it.

## Features in v3.1.0

- Up to **40 adaptive lossless compression paths** for eligible inputs, including raw fallback, DEFLATE, dictionaries, bit-packed text, structural tokens, Unicode mapping, arithmetic coding, PPM-style models, context mixing and bilingual word tokens.
- Persian, English and mixed Unicode input; original whitespace, case and valid Unicode are preserved.
- Persian Adaptive output (Base32/Base42) and English GSM-85 output.
- Optional AES-256-GCM authenticated encryption and shared passphrases.
- Manual passwords and random password generation; optional Android Keystore-protected password storage.
- Automatic detection of supported incoming encodings and protected frames.
- Side-by-side estimated Persian and English SMS counts using the same selected payload.
- Three outgoing compatibility profiles for communicating with previous versions.
- Automatic typing focus mode on Android; independent text scrolling; blank counters when fields are empty.
- Android and desktop interoperability; a portable Windows distribution and cross-platform JAR.
- No Internet dependency, Android permissions, SMS access, advertisements, analytics, or message history.

## Installation

### Android

1. Download the signed APK from the release page.
2. Open it using Android's package installer and approve installation if prompted. Android may require permission for the installer to install apps from that source; MsgFold itself requests no Android permissions.
3. For an update, install over the previous official signed version. The package ID and official signing certificate are preserved, and the version code increases. If Android rejects the update, check the installed app's signing certificate and version before uninstalling. A debug build can have a different signature; uninstalling removes private app data, including any saved passphrase.

### Windows Portable

Extract the **entire** ZIP archive to a folder, then run `MsgFold.exe`. Keep the `app` and `runtime` folders and included license notices with the executable. No separate Java installation is required. The Windows executable is not Authenticode-signed; Windows may display a SmartScreen warning. Verify its origin and checksum.

### Java (Windows, Linux and macOS)

Install Java 17 or newer, then open a terminal in the JAR's directory:

```sh
java -jar MsgFold-Desktop-v3.1.0.jar
```

Run the built-in desktop codec test with:

```sh
java -jar MsgFold-Desktop-v3.1.0.jar --self-test
```

See [desktop/README.md](desktop/README.md) for additional desktop instructions.

## How to use

### Compress and send

1. Select **Compress** / فشرده‌سازی and type or paste the original message in the upper field.
2. Choose **English (GSM-85)** or **Persian Adaptive** output. The selection controls the encoded representation, not the language of the original text.
3. Keep encryption off for minimum overhead, or enable it and enter a nonempty shared passphrase. Both parties need exactly the same passphrase, including spaces and case.
4. Press Compress, inspect the output and the estimated SMS counts for both alphabets. If another output alphabet is preferable, select it and compress again.
5. Press COPY and send the resulting string without altering its characters, digits, punctuation or spacing. Do not send the password alongside it.

### Restore a received message

1. Select **Restore** / بازیابی and paste the received string into the upper field.
2. Press the restore button. The app detects supported incoming formats automatically.
3. If encryption is detected, enter the same shared password when requested (or use the previously saved Android password).
4. Read or copy the restored text in the lower field.

### Passphrases and typing

- Android's **KEY** dialog lets you set, change or remove an optional saved passphrase. Saved passphrases are wrapped with an Android Keystore AES-GCM key and ciphertext is stored in app-private preferences; app backup/transfer is disabled. A saved password can be reused automatically and a different password can be requested after a failed restore.
- Desktop requests the passphrase per operation and does not persist it to disk. A manually chosen passphrase is not trimmed or padded. Random generation uses 24 random bytes represented by 32 URL-safe ASCII characters.
- When the Android input editor is focused and the soft keyboard appears, the header, middle controls and output panel are temporarily hidden. Paste, Clear, text count and Done typing remain available. Closing the keyboard restores the normal layout. Extremely short windows retain outer scrolling.
- Tap the Android brand header to open About; long-press it to see the creator credit. The compatibility selector is in About.

## Compatibility

Choose the outgoing profile in **About → Version compatibility** according to the receiving device:

| Profile | Eligible compression paths | Recipient |
|---|---:|---|
| Advanced (default) | 40 | v3.1.0 or later with matching format support |
| Compatibility — v3.0.x | 32 | v3.0.x |
| Compatibility — v2.0–v2.1 | 24 | v2.0–v2.1; Persian output uses Base32 only |

The profile lasts for the current app instance. It restricts outgoing encoding only; the decoder still accepts all supported older formats. Supported historical plain and draft v2 protected frames can be restored; old v1.0 encrypted frames are not supported. New formats cannot be decoded by an older app unless an appropriate outgoing compatibility profile was selected on the sender.

## Compression and SMS estimates

The engine evaluates bounded reversible candidates and selects a small payload among the eligible paths. It accounts conservatively for the additional header overhead of new v3.1 formats. The same compressor is used with and without encryption. Some methods are limited to shorter inputs and intermediates to bound resource consumption. Maximum original input is 100,000 UTF-8 bytes.

| Output | Representation | Typical single / concatenated SMS capacity |
|---|---|---|
| English GSM-85 | 85 printable characters from the basic GSM-7 alphabet; a custom radix-85 encoding, not an SMS standard called GSM-85 | 160 / 153 septets |
| Persian Adaptive | 32 Persian letters, or 32 letters plus 10 Persian digits when the complete Base42 result is shorter | 70 / 67 UTF-16 code units |

These are common SMS capacities, not guarantees. Android uses `SmsMessage.calculateLength` for the selected message; desktop uses standard capacity estimates. Actual segmentation, billing and character preservation depend on the sending app, carrier and network. Some channels may alter punctuation or digits. Test a real round trip with your carrier; use the v2-compatible Persian output if Persian digits are modified in transit. A smaller output does not necessarily mean a cheaper SMS. Compare segment counts using your actual operator tariffs.

The app never automatically sends the original plaintext or silently switches the selected alphabet. Encoding and encryption have overhead; short or high-entropy inputs may become longer. Compression alone is not encryption. A fixed 3:1 or 5:1 ratio is not guaranteed.

## Benchmarks

The following figures are aggregate **synthetic engineering fixture** results, not carrier measurements or a representative language corpus.

### v3.1.0 vs v3.0.0 (142 inputs)

| Metric | v3.0.0 | v3.1.0 |
|---|---:|---:|
| Packed payload bytes | 5,352 | 5,298 |
| Persian, plain — characters | 8,419 | 8,338 |
| English, plain — characters | 6,886 | 6,834 |
| Persian, encrypted — characters | 14,384 | 14,303 |
| English, encrypted — characters | 11,856 | 11,804 |
| Persian, plain — estimated SMS | 169 | 168 |
| English, plain — estimated SMS | 142 | 142 |
| Persian, encrypted — estimated SMS | 284 | 283 |
| English, encrypted — estimated SMS | 145 | 144 |

12 of 142 payloads improved; no regression was observed in the compared metrics on this set. Aggregate payload size decreased by approximately 1.01% versus v3.0.0. The v3.0.0 report separately compares 102 inputs with v2.1.0: Persian plain estimated SMS decreased from 149 to 126. These are separate comparisons, not a direct 142-input v2.1.0 vs v3.1.0 test.

Plain output lengths use actual encoders. Protected lengths in the benchmark are derived from fixed frame sizes and checked by dedicated encrypted-frame tests. Real-world savings, mobile latency and peak memory are not established by these figures.

- [v3.1 engineering report](RESEARCH-V31.md) and [benchmark CSV](tests/v31-benchmark.csv)
- [v3 research report](RESEARCH-V3.md) and [benchmark CSV](tests/v3-benchmark.csv)
- [v3.1 test results](tests/v31-test-results.txt)

## Security and privacy

| Parameter | Value |
|---|---|
| Encryption | Optional AES-256-GCM |
| KDF | PBKDF2-HMAC-SHA256, 600,000 iterations |
| Random salt | 128 bits (16 bytes) |
| Authentication tag | 96 bits (12 bytes) |
| Fixed protected binary-frame overhead | 29 bytes, before textual encoding |
| Android passphrase storage | Optional Android Keystore-protected local storage |
| Desktop passphrase storage | No persistent storage by MsgFold |

The 96-bit tag reduces overhead compared with a 128-bit tag but also reduces the authentication margin. Use a strong random or high-entropy memorized passphrase; weak passwords can be guessed offline. Unencrypted messages have no confidentiality or cryptographic authentication. Anyone with the public decoder can restore them. Encryption does not hide sender/recipient metadata, message length or traffic patterns. The app cannot guarantee that keyboards, clipboard history, accessibility services or a compromised operating system do not retain data. Clear sensitive clipboard contents after use and avoid copying passwords if you prefer a memory-only workflow.

**No independent security audit has been completed.** Automated round-trip and tampering tests are not a substitute for one. Do not treat MsgFold as an independently audited secure messenger.

Official Android APKs use the existing RSA-3072 signing certificate. Its SHA-256 certificate fingerprint (not the APK file hash) is:

```text
25605c6d9d8e0cd7e96a423ad814c27c017bcdb3dee8336b31f385f0f6e9cfe1
```

To verify a file hash on Windows, use `Get-FileHash -Algorithm SHA256 <filename>` in PowerShell; on Linux use `sha256sum <filename>`; on macOS use `shasum -a 256 <filename>`. Compare against the corresponding published checksum file. For APK signature verification use Android SDK `apksigner verify --verbose --print-certs` with the APK path.

## Build from source

Requirements for Android: JDK 17, Android SDK Platform 35, Build Tools 35.0.0, Gradle 8.9, Android Gradle Plugin 8.7.3. Minimum Android API 26; target SDK 34. No external runtime libraries or downloaded language model are required.

```sh
git clone https://github.com/Niiiimaaaa/MsgFold.git
cd MsgFold
bash tests/run-core.sh
gradle --no-daemon :app:assembleDebug
```

On Windows you may use `BUILD.ps1` with the required JDK, Gradle and SDK configured. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Alternatively open the project in Android Studio.

For Windows desktop, use JDK 17+ with `jpackage` and run from the project root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File desktop/build.ps1
```

The script builds and tests the JAR, then packages the Windows x64 app image with its runtime and writes release assets under `desktop/build/`.

### GitHub Actions

| Workflow | Trigger | Purpose |
|---|---|---|
| Build test APK | Push / manual | JVM tests, debug APK, permission check |
| Build signed release APK | Manual on main | Tests, signed APK, certificate and permission checks, checksum |
| Build Windows desktop app | Manual | JAR tests, portable Windows package, checksums |
| Research corpus compression | Manual | Experimental dataset preparation and held-out reports; does not change the app |

Artifacts are downloadable from the corresponding successful Actions run. They are not automatically published as releases. Use the same tested commit for all release assets. Maintainers should reuse the original private signing key and configured secrets; never commit them. See [RELEASE.md](RELEASE.md) for the full release checklist and signing instructions.

## Architecture and protocol

The Android and desktop applications share `Codec.java`, `Compact.java`, `BitText.java` and `ArithmeticText.java` under [`app/src/main/java/ir/parspack/sms`](app/src/main/java/ir/parspack/sms). The Android UI and `KeyVault.java` are platform-specific. Desktop sources are in [`desktop/src`](desktop/src). The historic Android application ID `ir.parspack.sms` and legacy internal identifiers are preserved intentionally for upgrade, saved-password and wire compatibility. Do not rename or change immutable protocol constants just to match the brand.

<details>
<summary>Wire format specification (historical formats and v3.1)</summary>

Max original input: 100,000 UTF-8 bytes. No Unicode normalization or whitespace removal of original text. Existing method IDs 0–15 and their dictionaries are frozen. Additional method IDs 16–23 map to MAP-PPM1, MAP-PPM2, COMPACT-PPM1, COMPACT-PPM2, MAP-PPM0, MAP-PPM3, COMPACT-PPM0, COMPACT-PPM3 in that order. See Codec.java and ArithmeticText.java for immutable tables and byte-exact implementations. PPM payload begins with a varint uncompressed intermediate byte length, then arithmetic bitstream; canonical re-encoding is checked on decode. PpmText is intentionally a package-private class in ArithmeticText.java to retain compatibility with the earlier CI command's explicit source list.

- Plain frame: 0x30 OR method (0–11), 0x40 OR method (12–15), or 0x60 OR (method−16) for 16–23, followed by compressed payload. PersianBase32 uses the 32-letter ALPHABET in Codec. English GSM-85 represents method in one prefix character from `!#$%&()*,-.:;<=>` (0–15) or `01234567` (16–23), then radix-85 encodes the payload in big-endian groups of up to 8 bytes (0,2,3,4,5,7,8,9,10 digits for 0–8 bytes). Alphabet is 85 printable ASCII characters from the basic GSM-7 table. Custom format, not Ascii85/Z85. Canonical blocks checked on decode. Legacy Base64 without padding and v1.1/v1.2 plain frames remain decodable.
- New protected frame: one byte 0x80 OR method (0–23), 16-byte random salt, then AES-GCM ciphertext and 12-byte tag. PBKDF2-HMAC-SHA256 with 600,000 iterations derives a new 256-bit AES key using the ASCII domain string `ParsPack-v2-GCM96` concatenated with the random salt. GCM nonce is the first 12 bytes of that random salt; fresh salt-specific keys and nonces depend on cryptographic randomness. AAD is the header byte. Total fixed byte overhead is 29, including header. Persian mode Base32-encodes the frame. English mode represents the header by one prefix character `abcdefghijklmnopqrstuvwx` (method 0–23), followed by GSM-85 encoding of the salt and ciphertext/tag; this avoids encoding the header twice.
- Old draft v2 protected frames (0x50 OR method 0–15, 16-byte salt, 16-byte GCM tag, PBKDF2 without domain prefix, legacy English `?`+radix-85 frame) can still be decoded, and are tested. Old v1.0 encrypted frames are NOT compatible. Older clients do not understand new method IDs or new encryption. Update both parties before exchanging these frames.

### 2.2.0 extension

Methods 24–27 are FA-MAP-PPM3, EN-MAP-PPM3, FA-COMPACT-PPM2, EN-COMPACT-PPM2, in that order. Plain byte headers are 0x20–0x23, and dense English prefixes are `89@_`. Protected byte headers are 0x98–0x9B; their dense prefixes are `yz` followed by the double-quote and apostrophe characters. All prior headers, KDF parameters, tag sizes and alphabets are unchanged. The original priors are frozen. New training literals in ArithmeticText.java are immutable for these IDs.

### 3.0.0 extension

Methods 28–31: FA-MAP-MIX, EN-MAP-MIX, FA-COMPACT-MIX, EN-COMPACT-MIX. Plain byte headers 0x24–0x27, English prefixes `ABCD`; protected byte headers 0x9C–0x9F, English prefixes `EFGH`. These uppercase prefixes do not overlap previously supported initial Base64 header characters. The existing arithmetic range coder uses deterministic integer interpolation over context orders 0–3, with the frozen v2.2 profiles. Payload is a varint intermediate length followed by an arithmetic stream; the decoder validates canonical re-encoding. Inputs and intermediates for these four methods are capped at 4096 bytes. No change to previous codec IDs, GCM parameters or key derivation.

Persian Adaptive: original Base32 or `۰` (U+06F0) followed by Base42. Base42 uses `ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهی۰۱۲۳۴۵۶۷۸۹`, big-endian groups of up to 16 bytes, using 0,2,3,5,6,8,9,11,12,14,15,17,18,20,21,23,24 digits for 0–16 bytes. It encodes the complete plain/protected frame. Choose Base42 only if total length is strictly smaller. The v2.0–v2.1 compatibility profile always emits the original Base32; v3.0.x supports Base42. Do not normalize digits or other characters; test carrier preservation. Both outputs are estimated as Unicode SMS; actual billing is not guaranteed.

The corpus research tooling in `tools/` and `tests/CorpusResearch.java` creates a bounded candidate statistical model and evaluates on separate held-out lines. Candidate models are not used in runtime or assigned wire IDs. A manual GitHub workflow can fetch and evaluate public datasets; it exports only aggregate and per-row numeric reports. It does not publish corpus text or models. Review dataset provenance and rights before any model redistribution.

### v3.1 extension

- IDs 32–35: alternative frozen context-mixture arithmetic models on mapped Persian, mapped English, compact Persian and compact English streams, respectively. IDs 36–37: Persian and English word token streams. IDs 38–39: those token streams followed by the alternative arithmetic model. All eight candidates are bounded to 4–4096 original UTF-8 bytes and the mixture intermediate is bounded to 4096 bytes.
- Plain binary header: `0x28`–`0x2f`. Protected binary header: `0xa0`–`0xa7`; the existing 29-byte overhead, salt/KDF, nonce construction and tag remain unchanged. GSM-85 extended frames use `?` followed by the full binary frame encoded by the existing radix-85 blocks. Legacy `?` encrypted frames with header `0x50`–`0x5f` remain supported. Persian uses the existing adaptive Base32/Base42. Old wire tables and IDs are frozen.
- Word dictionaries: deterministic order from the original bilingual common-word lists, exact Unicode characters, ASCII, and frozen Compact token vocabulary. IDs 0–239 occupy one byte; IDs 240 and above use a two-byte index with first byte 240–254; byte 255 is a literal run followed by an unsigned nonzero one-byte length and the original bytes. No normalization. All malformed token indices/runs are rejected and decoded output is bounded.
- The alternative mixing distribution uses the same fixed scale 16384, weights `min(252, floor(256*N/(N+D+1)))` with positive symbol frequencies (N is context count, D distinct symbols), compared to the v3.0 distribution. The frozen priors and precise integer implementation in ArithmeticText.java and Compact.java are normative. No external trained model is shipped.
- About compatibility modes: 40 candidates (v3.1+), 32 (v3.0.x), or 24 and Persian Base32 (v2.0–v2.1). Compatibility only limits outgoing encoding; all modes read all supported prior frames. The setting is session-local.
- Segment estimates on desktop now respect GSM extension-character and UTF-16 surrogate boundaries. Actual carrier behavior can differ. The app does not automatically send plaintext or switch the selected output alphabet.

</details>

## Research and development

The frozen language priors and word lists in v3.1.0 are based on original synthetic material, not large-scale real conversational corpora. Experimental corpus tools are in [`tools/`](tools/) and [`tests/CorpusResearch.java`](tests/CorpusResearch.java). The separate research workflow evaluates public datasets and exports numerical reports; its current baseline is the v3.0 32-path engine. It does not integrate a new model into the runtime or publish a release.

Research references and inspiration: [Bornomala](https://github.com/Mayamoho/bornomala), [SMAC](https://github.com/servalproject/smac), [Unishox2](https://github.com/siara-cc/Unishox2), [Improving Compression of Short Messages (2013)](https://doi.org/10.4236/ijcns.2013.612053). Experimental datasets include the [UCI SMS Spam Collection](https://archive.ics.uci.edu/dataset/228/sms+spam+collection) and [Shekasteh](https://github.com/rasoolims/Shekasteh). See the research reports for provenance and license limitations. No external project code or private user messages are copied into the new codec paths. No independently reproduced head-to-head superiority over those projects is claimed.

## Validation and release status

The supplied local JVM test report records successful randomized and direct codec round trips, malformed-input tests, wrong-password and tamper rejection, 48 cross-version frames with v2.1/v3.0, 16 shared desktop/mobile codec combinations and a Linux Swing UI smoke test. The regression benchmark covers 142 synthetic inputs. The GitHub debug build of v3.1.0 was reported successful. Signed APK installation and in-place upgrade, Windows portable execution, physical Android/Windows interoperability and actual SMS delivery are separate release checks; consult the release and test reports for the verified state. No independent security audit or production integration of real-corpus models has been completed.

## Contributing

Issues and pull requests are welcome. For bugs, include the app version, platform, expected behavior, actual behavior and a reproducible **non-sensitive** example. Do not publish private messages, shared passwords, signing keys or other secrets in issues or logs. For compression improvements, include reproducible round-trip tests, compatibility considerations and benchmark results. New wire methods must use new immutable IDs rather than changing published decoder behavior.

[Report an issue](https://github.com/Niiiimaaaa/MsgFold/issues) · [View release history](https://github.com/Niiiimaaaa/MsgFold/releases)

## License and credits

**Created by Nima.** Copyright (c) 2026 Nima. Released under the [MIT License](LICENSE). Preserve the applicable bundled Java runtime notices when redistributing the Windows portable package.

**Privacy by Design. Offline by Default.**

**Compress. Encrypt. Share.**
