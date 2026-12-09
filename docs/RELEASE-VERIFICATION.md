# Release verification and evidence — MsgFold 5.1.0

[فارسی](#راهنمای-فارسی) · [Official release](https://github.com/Niiiimaaaa/MsgFold/releases/tag/v5.1.0) · [Security policy](../SECURITY.md)

## Source and build provenance

The public release tag `v5.1.0` points to commit `f73f1e4`. The maintainer verified that the 117 files staged for public release matched the corresponding Git blobs from the validated private development tree before publishing. The private development history is not part of this source export. Later documentation-only commits on `main` do not alter the released tag or its assets.

The published [signed APK workflow](https://github.com/Niiiimaaaa/MsgFold/blob/v5.1.0/.github/workflows/release.yml) runs source UI checks and core tests, builds the release APK, aligns it, signs it with the maintainer's release key, verifies the certificate and alignment, checks bundled models and permissions, and computes SHA-256. The [desktop workflow](https://github.com/Niiiimaaaa/MsgFold/blob/v5.1.0/.github/workflows/desktop.yml) builds desktop artifacts and runs its configured tests. The maintainer reported successful stable builds and matched the four downloaded/exported assets against the build checksum manifests and the previously recorded source ZIP hash. A public debug APK CI run alone is not evidence that the official signed asset is authentic. The final signed artifacts originated in the private development CI; this document is a maintainer record, not an independently witnessed attestation or a bit-for-bit reproducible-build certificate.

## Verify the files yourself

Download the assets and `SHA256SUMS.txt` from the official release. Expected release SHA-256 values recorded at publication:

```text
0537e0b91f197ace77a1df343c0e56dfae73bf03815655b07560b1be5a93e395  MsgFold-v5.1.0-Public-Source.zip
e84ba16b9b6ecc2b53e4613326408398059ee8f8c7f27cd083f484b99176ff6a  MsgFold-v5.1.0.apk
089064291b35dace1e7818f466dc3d6b0e307882e51c086ef54331703f424f7b  MsgFold-Windows-x64-v5.1.0.zip
061dcaafb7ec1e035e320f268ae770626bb964d1eafd000e0cd302ac177f4159  MsgFold-Desktop-v5.1.0.jar
```

Linux: `sha256sum -c SHA256SUMS.txt`. Windows PowerShell: `Get-FileHash -Algorithm SHA256 .\MsgFold-v5.1.0.apk` (repeat for the other three files). Compare the results exactly. A hash from the same download location checks consistency, not independent trust in the publisher.

With Android SDK Build Tools installed, run:

```bash
apksigner verify --verbose --print-certs MsgFold-v5.1.0.apk
```

The expected signing certificate SHA-256 fingerprint, pinned in the release workflow, is:

```text
25605c6d9d8e0cd7e96a423ad814c27c017bcdb3dee8336b31f385f0f6e9cfe1
```

A successful APK signature verification and a match with the trusted certificate fingerprint establish continuity with that signing key, not that the app is free of vulnerabilities. Do not confuse the APK file SHA-256 with the certificate fingerprint. No Windows Authenticode signature or professional audit is asserted here.

## Review and testing scope

During RC13 development a separate AI reviewer inspected source excerpts and documentation without executing a complete build. Its findings prompted RC14 lifecycle, UI, provenance and regression-test changes. This was an additional static source review, not a human third-party penetration test, professional cryptographic audit or formal certification. The maintainer later ran the integrated CI and stable build processes. The final JVM suite and UI source checks cover recorded cases; they do not prove every input, handset, carrier or threat is covered. Device rendering is not established by source checks.

Reproduce the core tests from the release tag:

```bash
git clone --branch v5.1.0 https://github.com/Niiiimaaaa/MsgFold.git
cd MsgFold
bash tests/run-core.sh
python3 tests/check-android-ui.py
```

Use JDK 17+ and Bash/Python as specified in the [user guide](USER-GUIDE.md). See the [engineering results](ENGINEERING.md) and [SMS experiments](SMS-TARIFF.md) for scope, benchmark units and limitations. No new paid SMS is necessary to run these automated checks.

## راهنمای فارسی

تگ عمومی `v5.1.0` روی کامیت `f73f1e4` قرار دارد. پیش از انتشار، توسعه‌دهنده تطابق محتوای ۱۱۷ فایل سورس عمومی را با درخت اعتبارسنجی‌شده توسعه خصوصی بررسی کرد. تاریخچه خصوصی منتقل نشده است و تغییر مستندات شاخه main، تگ یا فایل‌های انتشار اولیه را تغییر نمی‌دهد.

فایل APK رسمی در Workflow امضا و با ابزار apksigner بررسی شده و کنترل مدل‌ها، مجوزها و هم‌ترازی نیز در آن تعریف شده است. توسعه‌دهنده موفقیت ساخت Stable و تطابق چهار فایل با هش‌های مرجع را گزارش کرده است. ساخت عمومی Debug به‌تنهایی اثبات اعتبار APK رسمی نیست؛ ساخت امضاشده در CI خصوصی انجام شده و این سند گزارش توسعه‌دهنده است، نه گواهی مستقل یا اثبات ساخت بایت‌به‌بایت.

برای بررسی، فایل‌ها و SHA256SUMS.txt را از [انتشار رسمی](https://github.com/Niiiimaaaa/MsgFold/releases/tag/v5.1.0) دریافت کنید. مقادیر مرجع چهار فایل در بخش انگلیسی بالا درج شده‌اند. در ویندوز از دستور `Get-FileHash -Algorithm SHA256` و در لینوکس از `sha256sum -c SHA256SUMS.txt` استفاده کنید. با ابزار apksigner می‌توانید امضای APK را بررسی و اثرانگشت گواهی را با مقدار مرجع بالا تطبیق دهید. هش فایل با اثرانگشت گواهی امضا متفاوت است. تطابق امضا و هش معادل اثبات امنیت نرم‌افزار نیست؛ ادعای امضای Authenticode ویندوز نیز مطرح نشده است.

بازبینی RC13 توسط یک مدل هوش مصنوعی جداگانه به شکل ایستا و بدون اجرای ساخت کامل انجام شد و یافته‌های آن در RC14 به اصلاح رابط، چرخه عمر، منشأ مدل‌ها و آزمون‌ها انجامید. این بازبینی جایگزین ممیزی تخصصی مستقل رمزنگاری نیست. آزمون‌های CI و هسته نرم‌افزار شواهد رگرسیون‌اند و عملکرد تمام دستگاه‌ها و مسیرهای اپراتوری را تضمین نمی‌کنند.

برای بازتولید آزمون‌ها از دستورهای بالا و [راهنمای فارسی](USER-GUIDE.fa.md)، [مقاله مهندسی](ENGINEERING.fa.md) و [پژوهش تعرفه پیامک](SMS-TARIFF.fa.md) استفاده کنید. اجرای آزمون خودکار نیازمند ارسال پیامک پولی نیست.
