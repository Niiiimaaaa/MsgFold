package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
/** Frozen synthetic engineering fixtures; no real-corpus claims. */
public class V3Benchmark {
  static final String[] FRESH={
    "برو از نونوایی سر کوچه دو تا نون سنگک بگیر، من تا برگردی میز رو میچینم.",
    "امروز رفتم برای گرفتن کارت جدید ولی گفتن باید فرم درخواست رو آنلاین پر کنم.",
    "دیشب صدای بارون نمیذاشت بخوابم. صبح که پنجره رو باز کردم دیدم حیاط پر از برگ شده.",
    "سیم شارژر رو از پریز کشیدی؟ اگه یادت رفته من برم قبل از اینکه از خونه دور بشیم.",
    "بچه‌ها گفتن میخوان بعد از کلاس برن سینما. ساعت برگشتشون رو بهم بگو که نگران نشم.",
    "اگه فرصت شد یه کم از اون ترشی که درست کردی برام بیار، خیلی خوشمزه بود.",
    "از نگهبانی تماس گرفتن و گفتن بسته رو تحویل گرفتن، فردا میرم ازشون میگیرم.",
    "میشه برای جمعه یه میز رزرو کنی؟ اگه همه موافق باشن بعد از شام هم قدم میزنیم.",
    "نسخه چاپی نقشه در بایگانی موجود است؛ لطفاً مشخصات فنی تجهیز را با جدول تطبیق دهید.",
    "به دلیل محدودیت ظرفیت انبار، تحویل تجهیزات سنگین تا پایان عملیات تخلیه امکان‌پذیر نیست.",
    "جلسه بررسی بودجه با حضور نمایندگان واحدها برگزار شد و تصمیم نهایی به هفته آینده موکول گردید.",
    "برای ثبت نام، یک تصویر خوانا از مدرک شناسایی و رسید پرداخت را در سامانه بارگذاری نمایید.",
    "درجه حرارت محیط در سه نقطه مختلف ثبت و میانگین مقادیر برای محاسبات بعدی استفاده شد.",
    "نوسان فشار آب ممکن است به علت گرفتگی صافی ورودی باشد. ابتدا مسیر جریان را بررسی کنید.",
    "The librarian found my missing book behind the counter. I'll pick it up after lunch.",
    "Could you move the chairs away from the window? The painter is coming in the morning.",
    "We ran out of milk, so I made tea instead. There are some biscuits in the tin if you're hungry.",
    "My train was cancelled and the next one is not due until nine. Don't wait for me at the station.",
    "The new shoes are comfortable, but the left one has a small mark on the heel.",
    "I'm leaving the office shortly. Let me know if you want anything from the supermarket.",
    "The committee will announce its decision once the final safety assessment has been completed.",
    "Please attach the signed delivery receipt to the invoice before sending it to the finance team.",
    "Measure the distance between the two mounting holes and record the result in millimeters.",
    "We have received the replacement component and plan to test it under normal operating conditions.",
    "تا ساعت 08:15 گزارش CSV رو توی فولدر shared بذار؛ بعدش backup بگیر و به من خبر بده.",
    "مدل AHU-12 خطای sensor fault داده؛ مقدار دمای supply و return رو مقایسه کن.",
    "Please confirm پرداخت مبلغ ۲۵۰٬۰۰۰ ریال انجام شده و شماره پیگیری را ارسال کنید.",
    "https://example.invalid/calendar/events?from=2026-03-01&to=2026-03-31&timezone=UTC",
    "https://example.invalid/products?category=books&lang=fa&sort=price&limit=20",
    "{\"room\":\"A21\",\"readings\":[21.5,22.0,22.1],\"units\":\"C\",\"valid\":true}",
    "status=ok; request_id=1f0b22d1-1b1a-4492-ae34-9b3b0ac58ae0; retry=0; timestamp=2026-01-10T09:30:00Z",
    "user-demo@example.invalid:Q6m!7Az2w9K#",
    "aB9Q7mX2wP4nT8sK1vL0zR6eJ3cU5yH",
    "07c13e5fe5b718160f1ef9c94b36ef0c73f8a03e919c1aa2",
    "  سلام\tچطوری؟\r\nمرحبا ك ي — café ☕️ 你好\n ",
    "😀😃😄😁😆😅😂🙂🙃😉😊🥲\n👩🏾‍🔧 👨‍👩‍👦",
    "گزارش نخست تهیه شد. گزارش دوم هنوز آماده نیست. گزارش سوم پس از بازدید تکمیل خواهد شد. ".repeat(4),
    "The first measurement was taken before sunrise. The second measurement was taken after sunset. ".repeat(4),
    "هر روز یه اتفاق کوچیک میفته که برنامه‌هامون رو به هم میزنه. مهم اینه که عجله نکنیم، اول فکر کنیم ببینیم چه گزینه‌هایی داریم و بعد بهترینش رو انتخاب کنیم. فردا اگر هوا مساعد بود میریم دفتر و همه موضوعات رو با هم مرور میکنیم. تا اون موقع لطفا هیچ کاری رو بدون هماهنگی انجام نده.",
    "I spoke with the supplier this morning. They confirmed that the parts are in stock, but they cannot guarantee the delivery date until the shipping company has collected the parcel. We can wait until Wednesday or arrange to pick everything up ourselves. Please tell me which option works better for you."
  };
  static int[] metrics(Codec.Packed p,boolean legacy){
    byte[] plain=new byte[p.data.length+1],secure=new byte[p.data.length+29];
    // Radix output lengths are value-independent for any given block length.
    String fa=Codec.persianWire(plain,legacy), en=Codec.densePacked(p), fae=Codec.persianWire(secure,legacy), ene="a"+Codec.base85(new byte[p.data.length+28]);
    return new int[]{p.data.length,fa.length(),en.length(),fae.length(),ene.length(),Codec.smsParts(fa),Codec.smsParts(en),Codec.smsParts(fae),Codec.smsParts(ene)};
  }
  public static void main(String[] args)throws Exception{
    System.out.println("case,utf16,codepoints,utf8,source_sms,method_v21,method_v22,method_v30,v21_bytes,v21_fa,v21_en,v21_fa_secure,v21_en_secure,v21_fa_sms,v21_en_sms,v21_fa_secure_sms,v21_en_secure_sms,v22_bytes,v22_fa,v22_en,v22_fa_secure,v22_en_secure,v22_fa_sms,v22_en_sms,v22_fa_secure_sms,v22_en_secure_sms,v30_bytes,v30_fa,v30_en,v30_fa_secure,v30_en_secure,v30_fa_sms,v30_en_sms,v30_fa_secure_sms,v30_en_secure_sms");
    List<String> all=new ArrayList<>(Arrays.asList(ReleaseTest.S));all.addAll(Arrays.asList(FinalBenchmark.EXTRA));all.addAll(Arrays.asList(ResearchBenchmark.EXTRA));all.addAll(Arrays.asList(FRESH));int i=0;
    for(String s:all){i++;Codec.Packed a=Codec.packLimit(s,24),b=Codec.packLimit(s,28),c=Codec.packLimit(s,32);int[] x=metrics(a,true),y=metrics(b,true),z=metrics(c,false);for(int j=0;j<x.length;j++)if(z[j]>x[j]||z[j]>y[j])throw new AssertionError("regression "+i+" column "+j);
      if(!s.equals(Codec.decode(Codec.plainPacked(c,true,false)))||!s.equals(Codec.decode(Codec.densePacked(c))))throw new AssertionError("roundtrip");
      System.out.printf(Locale.ROOT,"%s-%03d,%d,%d,%d,%d,%s,%s,%s",i<=62?"existing":"fresh",i,s.length(),s.codePointCount(0,s.length()),s.getBytes(StandardCharsets.UTF_8).length,Codec.smsParts(s),a.methodName(),b.methodName(),c.methodName());for(int[] row:new int[][]{x,y,z})for(int v:row)System.out.print(","+v);System.out.println();
    }
  }
}
