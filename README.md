[![Release](https://img.shields.io/github/v/release/Niiiimaaaa/ParsPack)](https://github.com/Niiiimaaaa/ParsPack/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Niiiimaaaa/ParsPack/total)](https://github.com/Niiiimaaaa/ParsPack/releases)
[![License](https://img.shields.io/github/license/Niiiimaaaa/ParsPack)](LICENSE)
![Android](https://img.shields.io/badge/Android-8.0%2B-green)
![Windows](https://img.shields.io/badge/Windows-x64-blue)
![Permissions](https://img.shields.io/badge/Permissions-Zero-green)
![Internet](https://img.shields.io/badge/Internet-Not%20required-green)
![Creator](https://img.shields.io/badge/Created%20by-Nima-purple)

## Download

[Download the latest release](https://github.com/Niiiimaaaa/ParsPack/releases/latest)

[Android APK](https://github.com/Niiiimaaaa/ParsPack/releases/latest/download/ParsPack-v2.0.3.apk) |
[Windows Portable](https://github.com/Niiiimaaaa/ParsPack/releases/latest/download/ParsPack-Windows-x64-v2.0.3.zip) |
[Desktop JAR](https://github.com/Niiiimaaaa/ParsPack/releases/latest/download/ParsPack-Desktop-v2.0.3.jar)

[راهنمای فارسی](README.fa.md)

---
# ParsPack 2.0.3 — Offline Text Compression + Optional Encryption

**Created by Nima.** Android + desktop, fully offline. Tap the Android brand header for About, or long-press for a discreet creator credit. The typing-focus layout and wire format are unchanged.

**Desktop:** [Windows portable package and Java JAR instructions](desktop/README.md). Desktop uses the same codec, accepts both alphabets and optional encryption, and does not persist passwords.

[راهنمای فارسی](README.fa.md) · [Changelog](CHANGELOG.md)

ParsPack is an Android utility for lossless compression of Persian, English, URLs, structured text and arbitrary valid Unicode. It copies encoded text to your clipboard for manual delivery by ordinary text SMS or another app. **No Android permissions, no Internet dependency, no binary SMS, no SMS sending/reading, no saved messages; optional locally saved passphrase.** Android 8+.

## Use

Version 2.0.2 adds automatic typing focus mode. While the main input has focus and the software keyboard is visible, the header, mode switches, compression controls and output panel are temporarily hidden so the input can use the available height. Paste, Clear, text count and a Done typing button remain available. Closing the keyboard restores the normal layout without replacing the input or changing compression settings. On very short windows the outer scroll remains available. The final 2.0.0 message format is unchanged.

1. Install the same version on both devices. Enter or PASTE the original text.
2. Select exactly one output mode: English GSM-85 (default, ASCII letters plus GSM-7 punctuation/digits) or Persian Base32 (32 Persian letters).
3. Leave encryption OFF for minimum size, or turn it ON and enter a nonempty shared passphrase. Manual passwords are not trimmed or padded; spaces and letter case matter. Use a long randomly generated or high-entropy memorized passphrase. Random mode generates 24 random bytes represented as 32 URL-safe ASCII characters. Both users must know exactly the same password. Do not send passwords alongside messages.
4. Press Compress, inspect character counts and Android SMS segment estimates, then COPY. Send the string exactly; do not modify or add text. Base85 punctuation can be altered by some messaging apps. If this happens, use Persian output. In Restore mode, paste the received string; the application detects encoding and whether a passphrase is needed. Enter the same password if requested.
5. By default the password is requested per operation. Optionally select Save password, or use KEY to set, change or remove a saved password. The passphrase is encrypted with an Android Keystore AES-GCM wrapping key and only ciphertext is stored in app-private preferences; no storage permission is needed. Backup and transfer of preferences are disabled. The saved passphrase is automatically used for protected messages, and a failed restore can prompt for a different password. The optional key-copy button writes it to the system clipboard explicitly; avoid using that button if you want a memory-only workflow. Clear the clipboard after use. The application cannot guarantee that keyboards, clipboard managers, accessibility services or a compromised OS never retain a password.

Compression-only output is **not encryption**. Anyone who knows the public format can recover it, and there is no integrity protection. New encrypted output uses AES-256-GCM with a 96-bit tag (see security tradeoff below). Weak passwords can still be guessed offline. Encryption does not hide sender/recipient metadata, message length or traffic. If confidentiality is required, do not accept a plaintext replacement as if it were authenticated. This project has not undergone independent security review.

## Compression and output

24 reversible candidates: the previous 16 paths (RAW, raw DEFLATE, two dictionary DEFLATE modes, phrase tokens, compact structural tokens, compact+DEFLATE, three bit-packed text tables, two order-1 arithmetic paths, compact Unicode mapping, map+DEFLATE, map+dictionary DEFLATE, map+arithmetic), plus eight prediction-by-partial-matching (PPM-style) arithmetic paths. The latter use Unicode-mapped or compact-tokenized data, order 0, 1, 2 or 3 contexts, escape backoff with exclusion, and deterministic adaptation. The frozen priors use the existing vocabulary and original synthetic generic sentences. They are **not a trained corpus-scale model**. New paths are tried for inputs of 4–8192 UTF-8 bytes when their intermediate data also fit the 8192-byte bound. Larger inputs still use the original 16 bounded candidates. This limits CPU and memory use on older Android phones. No external runtime dependencies, models or network calls.

The identical compressor is used in both protected and unprotected modes. The smallest byte payload wins; all candidate methods have equal header cost within an output mode and the radix encoders have monotone lengths. No claim of global optimality or guaranteed 5:1 ratio: arbitrary random strings may be incompressible, and encoding/encryption can expand them. The program does not silently send plaintext or switch the selected alphabet. The UI warns when output does not reduce SMS count or grows in length. Android SmsMessage.calculateLength estimates segments; actual tariffs, delivery and punctuation preservation must be tested with the carrier. If no savings occur, send the original text separately only if privacy is unnecessary.

### Security tradeoff

New protected frames use AES-256-GCM with a 96-bit authentication tag instead of the earlier draft's 128-bit tag. This saves four transmitted bytes; the authentication margin is correspondingly lower. The full 16-byte random salt and PBKDF2-HMAC-SHA256 with 600,000 iterations are retained. The domain-separated KDF prevents reuse of the old protocol's derived key. This is not a security audit. For a manually chosen short password, offline guessing remains possible. Plain frames have no authentication; malformed-input tests are not evidence of universal corruption detection.

## Wire specification

Max original input: 100,000 UTF-8 bytes. No Unicode normalization or whitespace removal of original text. Existing method IDs 0–15 and their dictionaries are frozen. Additional method IDs 16–23 map to MAP-PPM1, MAP-PPM2, COMPACT-PPM1, COMPACT-PPM2, MAP-PPM0, MAP-PPM3, COMPACT-PPM0, COMPACT-PPM3 in that order. See Codec.java and ArithmeticText.java for immutable tables and byte-exact implementations. PPM payload begins with a varint uncompressed intermediate byte length, then arithmetic bitstream; canonical re-encoding is checked on decode. PpmText is intentionally a package-private class in ArithmeticText.java to retain compatibility with the earlier CI command's explicit source list.

- Plain frame: 0x30 OR method (0–11), 0x40 OR method (12–15), or 0x60 OR (method−16) for 16–23, followed by compressed payload. PersianBase32 uses the 32-letter ALPHABET in Codec. English GSM-85 represents method in one prefix character from `!#$%&()*,-.:;<=>` (0–15) or `01234567` (16–23), then radix-85 encodes the payload in big-endian groups of up to 8 bytes (0,2,3,4,5,7,8,9,10 digits for 0–8 bytes). Alphabet is 85 printable ASCII characters from the basic GSM-7 table. Custom format, not Ascii85/Z85. Canonical blocks checked on decode. Legacy Base64 without padding and v1.1/v1.2 plain frames remain decodable.
- New protected frame: one byte 0x80 OR method (0–23), 16-byte random salt, then AES-GCM ciphertext and 12-byte tag. PBKDF2-HMAC-SHA256 with 600,000 iterations derives a new 256-bit AES key using the ASCII domain string `ParsPack-v2-GCM96` concatenated with the random salt. GCM nonce is the first 12 bytes of that random salt; fresh salt-specific keys and nonces depend on cryptographic randomness. AAD is the header byte. Total fixed byte overhead is 29, including header. Persian mode Base32-encodes the frame. English mode represents the header by one prefix character `abcdefghijklmnopqrstuvwx` (method 0–23), followed by GSM-85 encoding of the salt and ciphertext/tag; this avoids encoding the header twice.
- Old draft v2 protected frames (0x50 OR method 0–15, 16-byte salt, 16-byte GCM tag, PBKDF2 without domain prefix, legacy English `?`+radix-85 frame) can still be decoded, and are tested. Old v1.0 encrypted frames are NOT compatible. Older clients do not understand new method IDs or new encryption. Update both parties before exchanging these frames.

## Build and tests

Java 17, Android SDK 35, Gradle 8.9, AGP 8.7.3. `bash tests/run-core.sh` runs JVM tests; see `tests/results.txt` and `tests/release-results.txt`. GitHub Actions compiles the debug APK on push/manual execution. The workflow checks the APK for requested Android permissions. Download the latest successful artifact from Actions → Summary → Artifacts. Debug builds may be signed with different keys by different runners, so upgrades may require uninstalling the old app. Use a stable private signing key before publishing a release APK. A separate manually triggered signing workflow is included; see [RELEASE.md](RELEASE.md).

The tests exercise 3,800 randomized plain wire roundtrips, 5,000 direct previous-codec tests, 2,400 direct PPM roundtrips, 80 seeded PPM truncation rejection tests, eight PPM size-limit roundtrips, eight protected roundtrips with both output modes and four passphrase types, six protected new-codec roundtrips, two legacy v2 encrypted fixtures, rejection of wrong/missing passwords and altered encrypted frames, fresh salts, boundaries, and legacy plain decoding. `tests/FinalBenchmark.java` measures four modes on 42 synthetic inputs; see `tests/final-benchmark.csv` and `tests/final-comparison.csv`. These are engineering fixtures, not a representative corpus or statistical population. The original vocabulary was already tuned for some earlier fixtures. The 20 added holdout messages were not used to construct the PPM priors. No private message is included in the repository.

JVM tests were run using OpenJDK 21 (source/API compilation target 17); Android APK compilation, on-device password entry and Keystore, and real carrier transmission of this version have not been verified in this environment. No Brotli, Zstandard, or external trained language model is included. The maintainer reported successful on-device operation of 2.0.0; the maintainer also reported successful 2.0.1 layout with the keyboard closed, but limited input space with it open. The maintainer subsequently reported successful 2.0.2 keyboard behavior. The 2.0.3 About interactions, signed APK, Windows package and cross-device interoperability still require CI and on-device verification. The desktop JAR passed shared-codec tests and a Swing smoke test on Linux. This source is not an independently validated release APK. See RELEASE.md for signing and publishing instructions.
