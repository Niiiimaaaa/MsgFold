<div align="center">
  <img src="assets/msgfold-icon.png" width="112" height="112" alt="MsgFold app icon">
  <h1>MsgFold</h1>
  <p><strong>پیام‌های کوتاه‌تر، ارتباط هوشمندتر.</strong></p>
  <p>فشرده‌سازی بدون اتلاف، رمزنگاری اختیاری و بهینه‌سازی هزینه پیامک؛ کاملاً آفلاین.</p>
  <p>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/latest"><img src="https://img.shields.io/github/v/release/Niiiimaaaa/MsgFold?style=flat-square&color=0D9488&label=release" alt="Latest release"></a>
    <a href="https://github.com/Niiiimaaaa/MsgFold/actions/workflows/build.yml"><img src="https://github.com/Niiiimaaaa/MsgFold/actions/workflows/build.yml/badge.svg?branch=main" alt="Build test APK"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/code_license-MIT-64748B?style=flat-square" alt="MIT code license"></a>
    <img src="https://img.shields.io/badge/processing-offline-0D9488?style=flat-square" alt="Offline processing">
  </p>
  <p>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-v5.1.0.apk"><img src="https://img.shields.io/badge/Android-Download_APK-087F5B?style=for-the-badge&logo=android&logoColor=white" alt="Download Android APK"></a>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Windows-x64-v5.1.0.zip"><img src="https://img.shields.io/badge/Windows-Portable_ZIP-2563EB?style=for-the-badge" alt="Download Windows ZIP"></a>
    <a href="https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Desktop-v5.1.0.jar"><img src="https://img.shields.io/badge/Desktop-Java_JAR-475569?style=for-the-badge" alt="Download Java JAR"></a>
  </p>
  <p><a href="README.md">English</a> · فارسی · <a href="https://github.com/Niiiimaaaa/MsgFold/releases/latest">آخرین انتشار</a> · <a href="CHANGELOG.md">تاریخچه</a> · <a href="https://github.com/Niiiimaaaa/MsgFold/issues">گزارش مشکل</a></p>
</div>

## دانلود و نصب

| پلتفرم | پیش‌نیاز | دریافت |
| --- | --- | --- |
| اندروید | اندروید ۸ به بالا (API 26) | [APK امضاشده](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-v5.1.0.apk) |
| ویندوز | x64، همراه محیط اجرای جاوا | [بسته پرتابل ZIP](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Windows-x64-v5.1.0.zip) |
| ویندوز، لینوکس و macOS | Java 17+ | [فایل JAR](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-Desktop-v5.1.0.jar) |
| توسعه‌دهندگان | سورس، آزمون‌ها و مستندات | [سورس عمومی ZIP](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/MsgFold-v5.1.0-Public-Source.zip) |

[هش SHA-256](https://github.com/Niiiimaaaa/MsgFold/releases/download/v5.1.0/SHA256SUMS.txt) · [یادداشت انتشار](RELEASE-NOTES.fa.md)

## چرا MsgFold؟

| قابلیت | کاربرد |
| --- | --- |
| فشرده‌سازی تطبیقی | ۴۲ شناسه ثبت‌شده، از جمله مدل‌های آماری فارسی و انگلیسی |
| رمزنگاری اختیاری | AES-256-GCM و PBKDF2-HMAC-SHA256 |
| بهینه‌سازی هوشمند | چهار هدف مستقل برای هزینه، تعداد پیامک، تعداد نویسه و حجم بایتی فشرده |
| پنج روش انتقال | Base32، Base42، GSM85، Ultra و Hybrid |
| سازگاری تاریخی | تشخیص خودکار قالب‌های قدیمی پشتیبانی‌شده |
| آفلاین و دوزبانه | فارسی و انگلیسی، تم روشن و تیره، هسته مشترک اندروید و دسکتاپ |

## معماری چهارلایه

```mermaid
flowchart LR
    A[متن اصلی] --> B[فشرده‌سازی]
    B --> C[رمزنگاری اختیاری]
    C --> D[کدگذاری انتقال]
    D --> E[کپی یا ارسال]
    O[هدف بهینه‌سازی] -.-> B
    O -.-> D
```

نمای مفهومی؛ بهینه‌ساز کاندیداهای سازگار را پیش از تولید فریم نهایی ارزیابی می‌کند.

## دستاورد پژوهشی: وقتی دو پیامک از یک پیامک ارزان‌تر است

نمونه ثبت‌شده آزمون بهینه‌ساز برای فریم محافظت‌شده ۷۴ بایتی:

| روش | نویسه | قطعه مدل‌شده | هزینه تخمینی |
| --- | ---: | ---: | ---: |
| GSM85 | ۹۴ | ۱ | ۵۲۴ ریال |
| Hybrid | ۷۳ | ۲ | ۴۶۸ ریال |

Hybrid در این مثال **۱۰٫۷٪ ارزان‌تر** است. تعرفه تجربی است، نه تضمین صورتحساب اپراتور. [پژوهش کامل](docs/SMS-TARIFF.fa.md).

## شروع سریع

۱. متن اصلی را وارد یا بچسبانید. هدف بهینه‌سازی و در تنظیمات ← فشرده‌سازی، فرمت خروجی را انتخاب کنید. انتخاب الگوریتم را در حالت عادی روی خودکار بگذارید.

۲. در صورت نیاز رمزنگاری را فعال کنید. کلید رمز مشترک قوی را از مسیر امن دیگری با گیرنده هماهنگ کنید؛ کلید همراه پیام ارسال نمی‌شود. فشرده‌سازی بدون رمزنگاری محرمانه نیست.

۳. دکمه فشرده‌سازی یا فشرده‌سازی و رمزنگاری را بزنید. قالب واقعی خروجی، تعداد پیامک‌ها و هزینه تخمینی را بررسی کنید. بعضی متن‌های کوتاه یا غیرقابل فشرده‌سازی به دلیل سربار فریم بزرگ‌تر می‌شوند.

۴. خروجی را دقیقاً کپی کنید یا در اندروید از «ارسال پیام فشرده از طریق پیامک» استفاده کنید. پیش از ارسال داخلی، شماره، سیم‌کارت، تعداد قطعه‌ها و هزینه را بررسی کنید. «ارسال متن اصلی طولانی از طریق پیامک» حتی در حالت رمزنگاری فعال، متن **بدون رمزنگاری** را ارسال می‌کند.

۵. گیرنده رشته دریافتی را در بخش بازیابی وارد کند. برنامه فرمت‌های پشتیبانی‌شده و شناسه فشرده‌ساز را خودکار تشخیص می‌دهد؛ برای پیام محافظت‌شده کلید صحیح یا کلید تاریخی لازم است. انتخاب فرمت خروجی روی دریافت اثر ندارد. رشته فشرده را دست‌کاری یا نرمال‌سازی نکنید.

## پژوهش مهندسی و اعتبارسنجی

| شواهد ثبت‌شده اعتبارسنجی 5.1.0 | نتیجه |
|---|---:|
| شناسه‌های فشرده‌سازی و روش‌های انتقال | ۴۲ / ۵ |
| فریم‌های تاریخی تولیدشده از سورس | ۲۸۵ از ۱۸ آرشیو |
| رفت‌وبرگشت ماتریس هدف/خانواده/رمزنگاری | ۱۶۰ |
| مقایسه رتبه کاندیداها | ۱۴٬۷۲۰ |
| بازپخش تعرفه کنترل‌شده | ۸۰/۸۲ دقیق، ۸۲/۸۲ اسمی |

مقالات جامع مهندسی همراه با فرمول‌ها، مثال‌ها، پیوند سورس، داده تجربی و مراجع علمی:

- **[از نظریه اطلاعات تا سامانه ارتباط آفلاین](docs/ENGINEERING.fa.md)** — آنتروپی، PPM، مدل‌های آماری تنک، AES-GCM، فریم، سازگاری و آزمون‌های رگرسیون. [English](docs/ENGINEERING.md)
- **[فراتر از شمارش نویسه‌ها؛ ظرفیت پیامک، کشف تعرفه ایران و Hybrid](docs/SMS-TARIFF.fa.md)** — ظرفیت GSM-7/Unicode، آزمایش‌های مرزی، استنتاج V3، برنامه‌ریزی پویا و بهینه‌سازی قیمت. [English](docs/SMS-TARIFF.md)

این مقاله‌ها گزارش پژوهشی-مهندسی پروژه‌اند، نه گواهی امنیت یا تعرفه قطعی ملی. نرخ‌های درج‌شده پیش‌فرض تجربی‌اند و تعداد آزمون‌ها اثبات امنیت نیست؛ روش و محدودیت‌ها در مقاله‌ها شرح داده شده‌اند.

## راهنما و مستندات

- [راهنمای کامل استفاده، تنظیمات، حریم خصوصی و ساخت](docs/USER-GUIDE.fa.md)
- [پروتکل انتقال](WIRE-PROTOCOL-v5.md) · [راهنمای ساخت دسکتاپ](desktop/README.md) · [آزمون‌ها](tests/)
- [مجوز MIT کد برنامه](LICENSE) · [انتساب مدل‌های آماری](MODEL-NOTICE.txt)

فشرده‌سازی به‌تنهایی محرمانه نیست؛ رمزنگاری فراداده پیامک را پنهان نمی‌کند. برنامه مجوز اینترنت یا خواندن پیامک دریافتی ندارد؛ ارسال مستقیم و انتخاب سیم‌کارت می‌توانند مجوز اختیاری درخواست کنند. نرخ‌ها و نسبت فشرده‌سازی تضمین‌شده نیستند.

[مشارکت‌کنندگان](app/src/main/resources/ir/parspack/sms/models/TATOEBA-CONTRIBUTORS.tsv) · [شناسه جملات](app/src/main/resources/ir/parspack/sms/models/TATOEBA-SENTENCE-IDS.tsv) · [منشأ مدل‌ها](app/src/main/resources/ir/parspack/sms/models/MODEL-PROVENANCE.json)

<div align="center">
  <strong>Created by Nima</strong>
</div>
