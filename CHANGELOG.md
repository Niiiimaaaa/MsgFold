# Changelog

## 3.1.0 (release candidate)

- Add eight bounded adaptive paths (40 total), including exact bilingual word tokenization and alternative integer context mixing.
- Compare estimated Persian and English SMS counts from the same packed payload, without encrypting twice.
- Add outgoing compatibility profile for v3.0.x; preserve v2.0–v2.1 mode.
- Preserve empty-counter and keyboard-focus fixes.
- Respect GSM extension and UTF-16 surrogate segment boundaries in desktop estimates.
- Preserve signing identity, Keystore, encryption parameters and prior wire decoders.
- Add 142-fixture regression benchmark and new format tests. Real-corpus and device testing remain pending.

## 3.0.1 (release candidate)

- Hide empty input and output counters on Android and desktop without collapsing their reserved layout rows.
- Keep real text counts and SMS estimates visible.
- Preserve all v3.0.0 codecs, encryption and message formats.
- Add desktop empty-counter regression checks.

## 3.0.0 (release candidate)

- Add four context-mixture compression candidates (32 total).
- Add adaptive Persian Base42/Base32 output; preserve GSM-85.
- Preserve v2.0–v2.1 compatibility mode and all previously supported input frames.
- Keep existing Android signing identity, Keystore and encryption parameters.
- Add a reproducible 102-fixture benchmark and external-corpus research tooling.
- Correct shared GSM-7 segment estimates; add v3 tests to Android CI.
- Real corpus training and device/carrier release gates remain pending.

## 2.2.0 (research preview)

- Add four language-biased PPM candidates (28 total).
- Retain all prior codec IDs and add distinct IDs 24–27.
- Add outgoing compatibility mode to Android and desktop About dialogs.
- Keep encryption, Keystore, application ID and signing identity unchanged.
- Add 20 new synthetic holdout fixtures and 640 direct model tests.
- See RESEARCH.md for measured gains and limitations.

## 2.1.0

- New MsgFold identity and launcher artwork for Android and desktop.
- Rename release artifacts and Windows executable.
- Keep Android application ID, signing certificate, saved-passphrase identifiers and wire format unchanged.
- Retain the MIT license and include it in desktop distributions.
- No compression, encryption or permission changes.

## 2.0.3

- Add discreet About and long-press creator credit: Nima.
- Add offline desktop Swing application using the identical Android codec.
- Add Java JAR and Windows portable packaging workflow.
- Preserve keyboard-focus layout, wire format, compression, encryption, key storage and Android permissions.

## 2.0.2

- Automatic typing focus mode while the software keyboard is visible in the main input.
- Temporarily hide nonessential controls and output; retain Paste, Clear, counter and Done typing.
- Restore the previous encode/decode layout when the keyboard closes.
- Keep the existing editor, text, compression settings and saved passphrases.
- No changes to compression, encryption, key storage, wire format or permissions.

## 2.0.1

- Compact responsive main screen; input and output share available height.
- Long text scrolls inside its own panel; short windows and open keyboards retain outer scrolling as a fallback.
- Scrollable password dialog, compact spacing and 48 dp action buttons.
- No changes to compression, encryption, key storage, wire format or permissions.
- Add separate manual signed release build workflow.

## 2.0.0

- 24 adaptive lossless compression paths (16 existing + 8 PPM context models).
- Select PersianBase32 or English GSM-85 output.
- Optional AES-256-GCM protection, with 96-bit tag and 16-byte salt; same compression engine in both modes.
- Manual or random passphrases; optional Keystore-protected local storage, no Android permissions.
- Automatic format detection, SMS estimates and warnings when payload expands.
- Legacy plain decoding and older v2 draft protected decoding.
- Automated core tests and four-mode benchmark comparisons.

Both endpoints must update to use new formats. This version has no independent security audit. Actual APK permissions, installation and carrier transport must be verified before public release.
