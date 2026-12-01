# Changelog

## 2.0.0

- 24 adaptive lossless compression paths (16 existing + 8 PPM context models).
- Select PersianBase32 or English GSM-85 output.
- Optional AES-256-GCM protection, with 96-bit tag and 16-byte salt; same compression engine in both modes.
- Manual or random passphrases; optional Keystore-protected local storage, no Android permissions.
- Automatic format detection, SMS estimates and warnings when payload expands.
- Legacy plain decoding and older v2 draft protected decoding.
- Automated core tests and four-mode benchmark comparisons.

Both endpoints must update to use new formats. This version has no independent security audit. Actual APK permissions, installation and carrier transport must be verified before public release.
