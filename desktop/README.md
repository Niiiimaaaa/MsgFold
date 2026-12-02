# MsgFold Desktop 3.1.0 — Created by Nima

Empty input and output counters are visually blank; counts appear when text is present.

The desktop application uses the exact same four Java codec source files as Android, directly from `app/src/main/java/ir/parspack/sms`. No separate wire implementation or network dependency. It supports both output alphabets, compression, optional authenticated encryption and automatic restoration of supported frames. Passphrases are entered per operation and are not saved to disk by MsgFold Desktop. No message history, telemetry or network service. The OS/clipboard/keyboard may retain data outside the application. The desktop does not retrieve SMS from a phone; paste the received string yourself.

## Windows (recommended)

Download `MsgFold-Windows-x64-v3.1.0.zip` from the official release once available, extract the **entire** folder, and launch `MsgFold.exe`. The portable package includes a Java runtime. It is not Authenticode-signed; Windows may display a SmartScreen warning. Check the release source and published SHA-256 before running. Do not copy just the EXE out of its folder.

## Java version (Windows/Linux/macOS)

With Java 17 or newer and a graphical desktop, run `java -jar MsgFold-Desktop-v3.1.0.jar`. To verify the shared codec: `java -jar MsgFold-Desktop-v3.1.0.jar --self-test`. The jar has no external dependencies. There is no need to run an Android emulator.

## Usage

Paste or type the text in the top field. Select Compress or Restore. For compression, choose English GSM-85 or Persian Adaptive (Base32/Base42) and optionally Encrypt. Enter exactly the same nonempty shared passphrase used on Android. Copy the lower field. For restoration, the format and encryption requirement are detected automatically; encrypted messages prompt for the passphrase. The desktop SMS count is an estimate based on standard GSM-7/Unicode capacity, not a carrier-specific calculation. Unencrypted output provides no confidentiality or authentication. Weak passphrases can be guessed offline.

## Build and verification

On Windows x64 with JDK 17+ (including jpackage), run `powershell -NoProfile -ExecutionPolicy Bypass -File desktop/build.ps1` from the repo. GitHub Actions also includes a manually triggered `Build Windows desktop app` workflow. It builds and tests the JAR, packages a Windows portable app image using jpackage, and uploads a ZIP, JAR and SHA256SUMS-desktop.txt. No Android signing secrets are needed for desktop. The new Windows launcher and package must be built and tested in GitHub Actions and on Windows.

The JAR was compiled with JDK 21 targeting Java 17 and tested with 16 bidirectional shared-codec combinations, both alphabets and protection modes, Unicode passwords and incorrect-password rejection. The desktop Swing window and multiline input/compress/recovery were smoke-tested under a Linux virtual display. Actual Android↔Windows interoperability and Windows launcher execution still require device verification. Desktop passwords are deliberately not persisted; Android's Keystore storage is unchanged.

Use the About dialog to enable outgoing compatibility with versions 2.0–2.1. Advanced mode is the default, with new wire IDs; the compatibility choice is session-only.
