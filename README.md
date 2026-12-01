# ParsPack 1.1.0 — Compression Only

ParsPack is an offline Android text compressor for Persian, English, and Unicode text. It uses ordinary copy/paste, does not send SMS, and requests no Android permissions. **This version has no encryption, authentication or shared key. Anyone with the format or app can recover the original text. Do not send sensitive information through it expecting privacy.**

## Usage

Install version 1.1.0 on both devices. Enter or paste text, select compression, then copy the result. To recover the original text, paste the received string in recovery mode. No keys are needed. Do not alter the encoded characters. The app displays estimated SMS segments and warns when there is no size/segment saving. Short or high-entropy inputs may grow. When compression is not beneficial, consider sending the original text if appropriate. Version 1.0 encrypted messages are not compatible; retain the old app and key if recovery is needed. Old key preferences may remain after an in-place update, but 1.1.0 never reads them. Uninstalling clears app data; first preserve anything needed from the old version.

## Format and compression

The twelve existing reversible codecs are retained: RAW, DEFLATE, dictionary DEFLATE, phrase DP, Compact, Compact + DEFLATE, extended dictionary DEFLATE, Persian/English/mixed bit packing, adaptive arithmetic, and Compact + arithmetic. The smallest byte payload wins. The v3 frame is one byte (0x30 OR method 0–11) followed by the packed payload. PersianBase32 encoding uses the original alphabet and canonical zero padding. No nonce, tag, checksum, authentication or encryption is present. Invalid frames may be rejected but corruption can sometimes decode to different text. Max input: 100,000 UTF-8 bytes. No normalization, no server and no Internet access. The result is not guaranteed to be shorter than the input: a Persian SMS carries at most 43 bytes using this encoding, including the header. SMS counts are estimates; operator tariffs and delivery are not verified.

## Build

Android 8+ (minSdk 26), Java 17, compileSdk 35, Gradle 8.9, AGP 8.7.3. On the existing GitHub repository keep the working `.github/workflows/build.yml`; commit the updated files and download the debug APK artifact from the successful Actions run. Alternatively use `gradle --no-daemon :app:assembleDebug` locally with Android SDK 35. Output: `app/build/outputs/apk/debug/app-debug.apk`. The source has passed JVM tests but this updated APK has not been built or device-tested here. GitHub-hosted debug builds may have different signing keys; uninstall the old APK before installing if Android reports signature conflict. For a public release use a stable signing key, keep it private, and test the signed APK.

## Test results

Run `bash tests/run-core.sh`. The two Java test programs cover 1,400 random full-wire roundtrips, 5,000 direct codec roundtrips, 32 fixed examples (including the user sample), three maximum-size cases, invalid input and rejection of the old encrypted format. `tests/benchmark.csv` reports the current benchmark, `tests/comparison.csv` compares 1.0 and 1.1, and `tests/benchmark-v0.1.csv` is historical. These are illustrative samples, not independent population estimates. The example `سلام خوبی؟ بی ادبه کی بودی تو؟!؟` has 32 UTF-16 characters, 57 UTF-8 bytes, 22 packed bytes, and 37 final Persian characters (formerly 69). There is no universal compression ratio. Tests do not establish protection against tampering or confidentiality.
