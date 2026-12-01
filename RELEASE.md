# Publishing ParsPack

## 1. Test the 2.0.2 UI

Use the existing `Build test APK` workflow. Install the latest debug artifact on both devices. Check portrait with keyboard closed, long input and output, keyboard open, landscape, large system fonts, both output alphabets, encrypted/unencrypted recovery and saved passphrases. The 2.0.0 wire format is unchanged. With the main editor focused and the soft keyboard open, check that only the input panel, its buttons, counter and Done typing are visible. Close the keyboard both with Done typing and system Back; verify that both encode and restore layouts return, long text and cursor position remain intact, and no keyboard is needed for Paste. Check the password dialog separately. Outer scrolling is retained on extremely short windows. The 2.0.2 UI has not yet been tested on an Android device in the build-preparation environment.

## 2. Create and keep a private signing key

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

Add `.github/workflows/release.yml` to the actual hidden `.github` folder (not `github`). It runs only manually on main. Actions → Build signed release APK → Run workflow → main. It runs the Java tests, builds an unsigned release, aligns and signs it with your key, verifies the signature and checks that no Android permissions are requested. It uploads `ParsPack-signed-release` containing the signed APK and `SHA256SUMS.txt`. It does not publish automatically. This workflow has not yet been executed in GitHub; review its logs before using the APK.

Download and extract the artifact. A debug APK signed with a different certificate cannot be upgraded in-place; uninstall it before installing the release APK, only after retaining any saved shared passphrase outside the app. Uninstalling clears private app data. Verify the signed APK on both devices before publishing. Retain the same signing key for future releases.

## 4. Publish

Open the repository's Releases → Draft a new release. Create tag `v2.0.2` targeting the exact tested source commit (not an unrelated later main commit). Title `ParsPack v2.0.2 — First Public Release`. Attach the signed `.apk` and `SHA256SUMS.txt` (not the artifact ZIP). Use the release notes in RELEASE-NOTES.md; publish only once testing is complete. If an open-source license is desired, decide on a license and add it before tagging; a public repository alone does not grant a general open-source license.
