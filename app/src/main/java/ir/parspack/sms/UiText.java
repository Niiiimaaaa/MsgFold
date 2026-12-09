package ir.parspack.sms;
import java.util.Locale;
/** UI text only. Never include these strings in the wire payload. */
final class UiText {
 final boolean fa;
 UiText(String preference){fa="fa".equals(preference)||("system".equals(preference)&&Locale.getDefault().getLanguage().equals("fa"));}
 String t(String en,String persian){return fa?persian:en;}
 String goal(Codec.Objective o){switch(o){case COST:return t("Lowest SMS cost in Iran","کمترین هزینه پیامک در ایران");case SEGMENTS:return t("Fewest SMS parts","کمترین تعداد پیامک‌ها");case CHARACTERS:return t("Fewest output characters","کمترین تعداد کاراکترها");default:return t("Maximum lossless compression","بیشترین فشرده‌سازی بدون اتلاف");}}
 String[] goals(){Codec.Objective[] v=Codec.Objective.values();String[] a=new String[v.length];for(int i=0;i<v.length;i++)a[i]=goal(v[i]);return a;}
 String[] modes(){return new String[]{t("Automatic (recommended)","خودکار (پیشنهادی)"),t("Custom automatic","خودکار سفارشی"),t("Manual","دستی")};}
 String[] methods(){String[] a=new String[42];for(int i=0;i<a.length;i++)a[i]=i+" — "+Codec.methodName(i)+" · "+(i==0?t("No compression","بدون فشرده‌سازی"):i<=6?t("Dictionary / structural","واژه‌نامه / ساختاری"):i<=9?t("Bit coding","کدگذاری بیتی"):i<=15?t("Entropy / mapping","آنتروپی / نگاشت"):i<=27?t("PPM prediction","پیش‌بینی PPM"):i<=35?t("Context mixing","ترکیب زمینه"):i<=39?t("Word model","مدل واژگان"):t("Statistical model","مدل آماری"));return a;}
 String[] families(){return new String[]{t("Automatic (recommended)","خودکار (پیشنهادی)"),t("Persian — letters and digits","فارسی — حروف و اعداد فارسی"),t("English — GSM-7 compatible","انگلیسی — سازگار با GSM-7"),t("Unicode — Ultra / Hybrid","یونیکد — اولترا / ترکیبی")};}
 String[] wires(){return new String[]{t("English — GSM-85","انگلیسی — GSM-85"),t("Persian — Base32","فارسی — Base32"),t("Persian — Base42","فارسی — Base42"),t("Ultra — Base255","اولترا — Base255"),t("Hybrid — tariff aware","ترکیبی — بهینه‌سازی هزینه")};}
 String[] targets(){return new String[]{t("Latest — v5 (recommended)","آخرین نسخه — ۵ (پیشنهادی)"),t("Send to v4.1","ارسال به نسخه ۴٫۱"),t("Send to v4.0","ارسال به نسخه ۴٫۰"),t("Send to v3.1","ارسال به نسخه ۳٫۱"),t("Send to v3.0","ارسال به نسخه ۳٫۰"),t("Send to v2.0–2.1","ارسال به نسخه ۲٫۰ تا ۲٫۱")};}
 static final int[] TARGETS={50,43,42,40,32,24};
 static int targetIndex(int t){for(int i=0;i<TARGETS.length;i++)if(TARGETS[i]==t)return i;return 0;}
 String[] statColumns(SmsTariffEngine.Estimate e){return new String[]{t("Chars: ","کاراکتر: ")+(e==null?"–":e.codePoints),t("SMS ≈ ","پیامک‌ها ≈ ")+(e==null?"–":e.count()),t("Cost ≈ ","هزینه ≈ ")+(e==null?"–":e.cost)+t(" IRR"," ریال")};}
 String count(SmsTariffEngine.Estimate e){return t("Characters: ","کاراکتر: ")+e.codePoints+"\n"+t("Est. SMS count: ","تعداد پیامک‌ها (تخمینی): ")+e.count()+"\n"+t("Est. cost (IRR): ","هزینه تخمینی (ریال): ")+e.cost;}
 String change(long before,long after){if(before==0)return t("Cost difference (IRR): ","اختلاف هزینه (ریال): ")+(after-before);double v=100.0*Math.abs((double)before-after)/before;return (after>before?t("Cost increase: ","افزایش هزینه: "):t("Cost savings: ","صرفه‌جویی در هزینه: "))+String.format(Locale.ROOT,"%.1f%%",v);}
 String result(Optimizer5.Result r,SmsTariffEngine.Estimate before,boolean detail){String s=change(before.cost,r.estimate.cost)+"\n"+t("Output format: ","فرمت خروجی: ")+wires()[r.wire.ordinal()]+"\n"+(r.secure?t("Encrypted","رمزنگاری‌شده"):t("Not encrypted — no confidentiality","بدون رمزنگاری — غیرمحرمانه"));if(detail)s+="\n"+t("Codec: ","الگوریتم: ")+Codec.methodName(r.method)+" ("+r.method+")\n"+t("Input / payload / frame (bytes): ","ورودی / فشرده / فریم (بایت): ")+r.inputBytes+" / "+r.payloadBytes+" / "+r.frameBytes+"\n"+t("Processing (ms): ","پردازش (میلی‌ثانیه): ")+r.elapsedNanos/1_000_000+"\n"+t("Persian / English SMS count: ","تعداد پیامک‌های فارسی / انگلیسی: ")+r.estimate.persianSegments+" / "+r.estimate.englishSegments;return s;}
 String failure(boolean decode){return decode?t("Cannot restore: wrong key, damaged message or unsupported format.","بازیابی ممکن نیست: کلید رمز نادرست، پیام آسیب‌دیده یا فرمت ناشناخته."):t("Cannot encode with these settings. Check the input and selected methods.","تولید پیام با این تنظیمات ممکن نیست. متن و روش‌های منتخب را بررسی کنید.");}
 String legacyHint(){return t("Old messages may require the original 22-character Base64 key. No sender version is needed.","پیام‌های اولیه ممکن است به کلید اصلی ۲۲ کاراکتری Base64 نیاز داشته باشند؛ دانستن نسخه فرستنده لازم نیست.");}
}
