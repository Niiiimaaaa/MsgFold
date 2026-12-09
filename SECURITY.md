# Security policy

[فارسی](#سیاست-امنیتی)

## Reporting a vulnerability

Please use [GitHub private vulnerability reporting](https://github.com/Niiiimaaaa/MsgFold/security/advisories/new) if enabled for this repository. If it is unavailable, open a public issue asking for a private reporting channel, without including exploit details, private messages, passwords or signing keys. Include the affected version, platform, minimal reproduction and impact in the private report. No response-time guarantee is made.

Use the latest official stable release for ordinary use. Older wire formats are retained for interoperability; decoding support does not mean older application releases receive security updates or offer the same protection as the current encrypted profile.

## Security boundaries

- MsgFold processes text locally. Android has no Internet, incoming-SMS or address-book permission. Optional direct SMS and SIM selection use `SEND_SMS` and `READ_PHONE_STATE`. The system contact picker is used instead of direct address-book access.
- The current protected wire profile uses AES-256-GCM and PBKDF2-HMAC-SHA256 with 600,000 iterations. Use a high-entropy shared passphrase exchanged through a separate authenticated secure channel. Compression and transport encoding alone do not provide confidentiality.
- The original-text send action sends plaintext, even if encryption is enabled. Message length, phone numbers, timing and other cellular metadata are not concealed. Replay protection, automated key agreement, identity verification and forward secrecy are not provided. Device compromise, keyboards, clipboard and system SMS records remain outside the protection of the wire format.
- The project has automated regression tests and an AI-assisted separate static source review. It has not undergone a professional independent cryptographic audit or formal security certification. Test results are not a proof of security.

See the [protocol specification](WIRE-PROTOCOL-v5.md), [engineering threat model](docs/ENGINEERING.md#43-threat-model-and-non-goals) and [release verification guide](docs/RELEASE-VERIFICATION.md).

## سیاست امنیتی

برای گزارش آسیب‌پذیری، در صورت فعال بودن، از [گزارش خصوصی GitHub](https://github.com/Niiiimaaaa/MsgFold/security/advisories/new) استفاده کنید. اگر در دسترس نبود، در Issues فقط درخواست راه ارتباط خصوصی کنید؛ جزئیات بهره‌برداری، پیام‌های خصوصی، رمزها یا کلید امضا را عمومی نکنید. نسخه، پلتفرم، روش بازتولید و اثر آسیب‌پذیری را خصوصی گزارش کنید. زمان پاسخ تضمین نشده است.

نسخه پایدار رسمی جدید را استفاده کنید. قابلیت بازیابی پیام‌های قدیمی به معنی تضمین به‌روزرسانی امنیتی نسخه‌های قدیمی یا برابری امنیت تمام پروفایل‌ها نیست.

پردازش متن محلی است. ارسال مستقیم و انتخاب سیم‌کارت می‌توانند مجوز اختیاری درخواست کنند؛ برنامه مجوز اینترنت، خواندن پیامک دریافتی یا دفترچه مخاطبین ندارد. رمزنگاری فعلی از AES-256-GCM و PBKDF2-HMAC-SHA256 با ۶۰۰ هزار تکرار استفاده می‌کند. کلید مشترک قوی را از مسیر جداگانه و امن هماهنگ کنید. فشرده‌سازی و کدگذاری انتقال رمزنگاری نیستند. ارسال متن اصلی، حتی با فعال بودن رمزنگاری، به شکل آشکار است.

فراداده، شماره تلفن و طول پیام پنهان نمی‌شوند. حفاظت در برابر بازپخش، تبادل خودکار کلید، تأیید هویت مستقل و محرمانگی پیشرو فراهم نیست. امنیت دستگاه و کلیپ‌بورد و سوابق پیامک سیستم‌عامل نیز خارج از محدوده پروتکل‌اند.

پروژه آزمون‌های رگرسیون و بازبینی ایستای سورس توسط یک مدل هوش مصنوعی جداگانه دارد؛ این موارد معادل ممیزی حرفه‌ای مستقل رمزنگاری یا گواهی امنیت نیستند. [مقاله مهندسی فارسی](docs/ENGINEERING.fa.md) و [راهنمای اعتبارسنجی انتشار](docs/RELEASE-VERIFICATION.md#راهنمای-فارسی) را ببینید.
