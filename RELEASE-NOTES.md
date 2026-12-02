# MsgFold v3.1.0 — Adaptive Compression

**More message. Less space.** Created by Nima · MIT License.

## What's new since v2.1.0

- Up to 40 adaptive lossless compression candidates, including PPM, context mixtures and bilingual word tokenization.
- Persian adaptive Base32/Base42 encoding and English GSM-85.
- Compare both output modes' estimated SMS counts after compression, with or without optional AES-256-GCM encryption.
- Three outgoing compatibility profiles for v3.1+, v3.0.x and v2.0–v2.1 clients.
- Fixed blank input/output counters on Android and desktop; retained typing focus mode.
- Offline operation, zero Android permissions, optional Android Keystore-protected password storage.
- Reproducible benchmark and external corpus research tools.

The 142 synthetic fixture benchmark shows 5352 → 5298 packed bytes relative to v3.0, with no length regressions in that set. Real corpus models are not included. No guaranteed compression ratio or carrier cost saving.

## Downloads

- Android 8+: signed `MsgFold-v3.1.0.apk`.
- Windows x64: extract the entire `MsgFold-Windows-x64-v3.1.0.zip`, then run `MsgFold.exe` (Java runtime included).
- Windows, Linux, macOS: `MsgFold-Desktop-v3.1.0.jar`, requires Java 17+.
- SHA-256 files verify download integrity.

Upgrade the previously signed official Android release using the same signing certificate; do not uninstall solely to upgrade. Use the appropriate compatibility mode in About when sending to an older version. Compression alone is not encryption. Encryption has not been independently audited. Windows executable is not Authenticode-signed. Actual SMS costs and carrier character preservation vary.

---

## فارسی — MsgFold 3.1.0

پیام بیشتر، حجم کمتر. نسخه جدید دارای حداکثر ۴۰ مسیر فشرده‌سازی تطبیقی، واژه‌کدگذاری فارسی و انگلیسی، خروجی فارسی تطبیقی Base32/Base42 و خروجی انگلیسی GSM-85 است. شمارنده‌های خالی اصلاح شده‌اند و تعداد تخمینی پیامک در هر دو حالت نمایش داده می‌شود. از پنجره About می‌توان حالت سازگاری با نسخه‌های ۳.۰ یا ۲.۰ تا ۲.۱ را انتخاب کرد. رمزنگاری اختیاری و ذخیره رمز محافظت‌شده در اندروید حفظ شده است. برنامه آفلاین و بدون مجوز اندروید است.

در آزمون ۱۴۲ ورودی ساختگی، مجموع حجم فشرده نسبت به نسخه ۳.۰ حدود ۱٪ کاهش یافته است. مدل واقعی پیکره زبانی در این نسخه وجود ندارد و کاهش حجم یا هزینه برای همه پیام‌ها تضمین نمی‌شود.

**طراحی و توسعه: Nima | MIT License**

> Release candidate: before publishing as stable, verify final signed APK installation/upgrade, saved passwords, actual SMS delivery and Windows portable operation.
