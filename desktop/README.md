# MsgFold Desktop 5.1.0

[English main README](../README.md) · [راهنمای فارسی](../README.fa.md) · [Model notice](../MODEL-NOTICE.txt)

See the model notice for source attribution and licensing scope.

The Java desktop app shares the Android codec and both frozen models; there is no separate wire implementation. Four objectives and four output families independently constrain five transports, with automatic incoming detection for supported versions. Settings also expose expert algorithm and receiver-version choices. Passphrases are entered per operation and not persisted by desktop. The app does not directly send SMS, retrieve contacts or synchronize a phone. Clipboard and OS behavior are outside its privacy boundary.

## Run

- Windows x64: extract the entire `MsgFold-Windows-x64-v5.1.0.zip`, then run `MsgFold.exe` inside its folder. Java runtime included. The launcher is not Authenticode-signed; check SHA256 and origin.
- Windows/Linux/macOS: install Java 17+ with a GUI, then run `java -jar MsgFold-Desktop-v5.1.0.jar`. For self-test add `--self-test`.
- Compare published SHA256 with the release artifact. Keep the included LICENSE and MODEL-NOTICE.

## Use

Paste original text, choose Compress, optionally enable encryption, select goal and output format in settings, and copy output. Restore automatically identifies the supported incoming format; use the exact shared passphrase when required. Non-sensitive settings persist; outgoing settings do not restrict decoding. SMS counts and costs are estimates, not carrier bills. See the [tariff guide](../docs/SMS-TARIFF.md) and [engineering guide](../docs/ENGINEERING.md).

## Build and test

Run `desktop/build.ps1` on Windows with JDK 17+ and jpackage, or run the GitHub Actions desktop workflow. Core and Swing tests run before Windows packaging. The Windows ZIP includes LICENSE.txt and MODEL-NOTICE.txt alongside the launcher; the JAR contains both. Actual Windows launcher and Android interoperability still require acceptance.
