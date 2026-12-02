# MsgFold 3.0.0 — Adaptive Compression (release candidate)

**More message. Less space.** Created by Nima · MIT License.

- 32 adaptive lossless compression candidates, including four new context-mixture models.
- Persian Adaptive output selects the smaller of Base32 and Base42 (letters + Persian digits).
- English GSM-85 retained; optional AES-256-GCM unchanged.
- Compatibility mode in About supports older v2.0–v2.1 clients, and earlier supported frames remain readable.
- Preserves offline operation, zero Android permissions, optional Keystore-protected password storage, typing focus, and Android/desktop shared codec.
- 102 synthetic fixtures: compared with v2.1, packed bytes decreased 7.9%, Persian plain output length 12.2%, and estimated Persian plain SMS count 15.4%. No guaranteed ratio. English SMS count changed only slightly.
- New external-corpus research tooling; full real-corpus evaluation is pending.

Install the signed APK over the official prior version using the same certificate. Debug APKs may require a separate installation. Extract the entire Windows portable ZIP before launching MsgFold.exe. Cross-platform JAR requires Java 17+.

Encryption is optional; compression alone is not confidential. The encryption code has not been independently audited. Windows executable is not Authenticode-signed. Carrier digit and punctuation preservation must be tested. Do not publish as stable until the release checks pass.

## فارسی

نسخه ۳ دارای ۳۲ مسیر فشرده‌سازی، چهار مدل آماری آمیخته و خروجی تطبیقی فارسی Base32/Base42 است. رمزنگاری اختیاری و خروجی GSM-85 بدون تغییر باقی مانده‌اند. حالت سازگاری از بخش About امکان ارسال به نسخه‌های ۲.۰ تا ۲.۱ را فراهم می‌کند. در بنچمارک ۱۰۲ پیام ساختگی، تعداد پیامک تخمینی فارسی بدون رمز از ۱۴۹ به ۱۲۶ رسید. آموزش پیکره واقعی هنوز انجام نشده و نسبت فشرده‌سازی تضمین‌شده نیست. پیش از انتشار پایدار، APK امضاشده، انتقال پیامک و نسخه ویندوز باید آزمایش شوند.
