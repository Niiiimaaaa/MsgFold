# MsgFold v2.1.0 — New identity

Created by **Nima**. A fully offline Android and desktop utility for lossless text compression with optional encryption. Supports Android 8.0 and newer.

## What is new

- New MsgFold name and icon across Android and desktop.
- New Windows launcher name and icon.
- Existing Android signing identity, application ID, saved passwords and message compatibility are preserved.
- No changes to the compression or encryption engine.

## Features

- Discreet creator credit: tap the Android title for About or long-press for the signature.
- Desktop companion with the same wire format, including optional encryption, Persian Base32 and GSM-85.
- Portable Windows x64 ZIP (includes Java runtime) and a cross-platform Java 17+ JAR. Desktop passphrases are entered per operation and are not saved.

- 24 adaptive compression paths, including statistical PPM models.
- Persian and English text, Unicode, links and structured text.
- Two text output formats: Persian Base32 and GSM-85 (ordinary GSM-7 SMS characters).
- Optional AES-256-GCM encryption with a shared passphrase; manual or randomly generated passphrases, with optional Android Keystore-protected storage.
- Zero requested Android permissions; no Internet dependency, advertisements or message history.
- Copy and paste workflow; SMS segment estimates and expansion warnings.
- Compact responsive layout, independent text scrolling, and automatic typing focus mode that hides other panels when the software keyboard is visible.
- Compatible with the final v2.0.0 wire format.

## Download and use

Download the signed Android APK from Assets below. On Windows, extract the entire portable ZIP and run MsgFold.exe; alternatively use the JAR with Java 17+. Desktop packages are not Authenticode-signed. Install on both phones. Select the output format, choose whether to enable encryption, compress and copy the result. To recover a message, paste it in Restore mode. Both devices must use the same passphrase for encrypted messages.

Compression-only output is not confidential. Compression ratios depend on the input; some messages may grow. SMS transport and tariffs depend on the carrier and messaging app. The cryptography has not been independently audited. Do not use a weak passphrase for sensitive content.

Existing official installations can update in place using the same signing certificate. Previous debug installations may need to be removed before installing the signed release. Keep your shared passphrase before uninstalling, because app-private saved data will be removed. Future updates will use the same signing key.

---

نسخه عمومی MsgFold، ابزار آفلاین فشرده‌سازی متن و رمزنگاری اختیاری برای اندروید ۸ به بالا؛ بدون درخواست مجوز اندروید. رابط کاربری برای نمایشگرهای کوچک بهینه شده و هنگام تایپ، کادر ورودی فضای آزاد صفحه را در اختیار می‌گیرد. خروجی فارسی یا انگلیسی را انتخاب کنید و با Copy برای ارسال دستی آماده کنید. در گوشی گیرنده از حالت بازیابی استفاده کنید. در حالت رمزنگاری، رمز مشترک باید یکسان باشد. فشرده‌سازی به‌تنهایی محرمانگی ایجاد نمی‌کند و نسبت ثابت فشرده‌سازی تضمین نمی‌شود.

نسخه دسکتاپ با موتور مشترک اندروید و بدون نیاز به اینترنت نیز ارائه می‌شود. در دسکتاپ رمز به‌صورت دائمی ذخیره نمی‌شود. سازنده: **Nima**.
