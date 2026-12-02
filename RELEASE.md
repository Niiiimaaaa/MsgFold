# Publishing MsgFold

## 1. Test the 3.1.0 UI and wire format

Use the existing `Build test APK` workflow. Use a separate test device for Debug APKs, or use the signed release workflow to upgrade existing official installs without deleting data. Check that empty input/output counters display no dash or zero, that counts appear for nonempty text and disappear on clearing, and that editor geometry is stable. Check portrait with keyboard closed, long input and output, keyboard open, landscape, large system fonts, both output alphabets, encrypted/unencrypted recovery and saved passphrases. The old format remains supported; verify About compatibility mode with an actual older client. With the main editor focused and the soft keyboard open, check that only the input panel, its buttons, counter and Done typing are visible. Close the keyboard both with Done typing and system Back; verify that both encode and restore layouts return, long text and cursor position remain intact, and no keyboard is needed for Paste. Check the password dialog separately. Outer scrolling is retained on extremely short windows. The maintainer reported that the 2.0.2 keyboard UI works well. Verify the 3.1.0 About dialog and long-press credit on the device; neither adds permanent screen height.

## 2. Reuse the existing private signing key

**Existing maintainer: skip key generation and secret setup if already configured. Never replace the existing signing key.** The historical filename, alias and secret names below are intentional compatibility identifiers.

Use a trusted local computer with Java 17 or a compatible JDK (Android Studio and the Android SDK are not needed for this step). From a private folder **outside the repository**, run:

```powershell
keytool -genkeypair -v -storetype PKCS12 -keystore parspack-release.p12 -alias parspack -keyalg RSA -keysize 3072 -validity 10000
```

Choose a strong store password. PKCS12 uses the same store and key password. Store the keystore and password in safe, separate backups. Do not lose or replace this key: future Android upgrades need the same signing certificate. Do not upload it, its Base64 text, or password to the public repository, an issue, a commit, or a chat. Never commit signing secrets.

In GitHub → Settings → Secrets and variables → Actions → New repository secret, create `PARSPACK_STORE_PASSWORD` with the store password. On the trusted local Windows computer, convert the keystore to Base64 and copy directly to the clipboard:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\parspack-release.p12).Path)) | Set-Clipboard
```

Create repository secret `PARSPACK_KEYSTORE_B64` and paste it into the secret value field only. Clear the clipboard (and clipboard history if enabled). Base64 is not encryption. A GitHub Actions secret is available to authorized workflows: review workflow changes and restrict write access to trusted maintainers. For stronger protection, sign locally instead. See https://developer.android.com/studio/publish/app-signing and https://docs.github.com/en/actions/security-for-github-actions/security-guides/using-secrets-in-github-actions.

## 3. Build the signed APK online

Add `.github/workflows/release.yml` to the actual hidden `.github` folder (not `github`). It runs only manually on main. Actions → Build signed release APK → Run workflow → main. It runs the Java tests, builds an unsigned release, aligns and signs it with your key, verifies the signature and checks that no Android permissions are requested. It uploads `MsgFold-signed-release` containing the signed APK and `SHA256SUMS.txt`. It does not publish automatically. Review the new build logs before using the APK.

Download and extract the artifact. A debug APK signed with a different certificate cannot be upgraded in-place; uninstall it before installing the release APK, only after retaining any saved shared passphrase outside the app. Uninstalling clears private app data. Verify the signed APK on both devices before publishing. Retain the same signing key for future releases.

## 4. Build desktop assets

After committing both workflows and all source, Actions → Build Windows desktop app → Run workflow → main. Download `MsgFold-desktop-release` from the successful run. Extract the artifact; verify the Windows portable ZIP by extracting its entire folder and launching MsgFold.exe on Windows x64. Test Android-to-desktop and desktop-to-Android, both alphabets, with and without encryption, including a Unicode passphrase. Verify the correct SHA-256 for each downloaded asset. Desktop needs no Android signing key, and the Windows package is not Authenticode-signed. For JAR usage see [desktop/README.md](desktop/README.md).

## 5. Publish

Open the repository's Releases → Draft a new release. Create tag `v3.1.0` targeting the exact tested source commit (not an unrelated later main commit). Title `MsgFold v3.1.0 — Adaptive Compression`. Attach the signed `.apk` and `SHA256SUMS.txt` (not the Android artifact ZIP), plus the tested desktop portable ZIP, JAR and `SHA256SUMS-desktop.txt` (not the desktop outer artifact ZIP). Ensure both builds correspond to the same source commit. Use the release notes in RELEASE-NOTES.md; publish only once testing is complete. The project uses the MIT License; retain the license and bundled runtime notices.

## v3-specific gates

Use the existing signing key and install the signed APK over the official v2.1 release; do not uninstall first. Confirm the previous passphrase remains saved. Advanced Persian mode may include Persian digits; confirm byte-exact clipboard and real SMS transfer. In About, Compatibility mode must send to v2.1 in both alphabets with encryption enabled and disabled. Run the separate `Research corpus compression` workflow for real-data exploration; it does not change application sources, produce a public model or publish releases. Keep v3 as a pre-release until the gates pass.

Before a stable release, test the three compatibility profiles, check both SMS estimates, upgrade a signed v2.1.0 or v3.0.0 installation without uninstalling, verify saved passphrase and transfer actual Persian/English text with and without encryption. Confirm all files are from the same commit.
