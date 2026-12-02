package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
/** New synthetic holdout, authored after fixing the dictionaries. Not a real corpus. */
public class V31Benchmark {
  static final String[] FRESH={
    "مادربزرگ زنگ زد گفت عصر سر بزنیم. اگه خریدی داری اول انجام بده که بعدش دیر نشه.",
    "کلید انباری زیر گلدون نیست، گذاشتمش داخل کشوی کنار در ورودی.",
    "بلیت قطار رو گرفتی؟ صندلی کنار پنجره باشه بهتره، منظره مسیر خیلی قشنگه.",
    "یه نفر از تعمیرگاه اومد و گفت تا شنبه قطعه یدکی به دستش میرسه.",
    "امروز سر کلاس درباره انرژی خورشیدی صحبت کردیم، استاد یه کتاب معرفی کرد.",
    "گربه همسایه اومده بود توی حیاط، ظرف آب گذاشتم براش و در رو باز کردم.",
    "برای مهمونی امشب سالاد درست کردم، اگه میوه نداری از مسیر برگشت بخر.",
    "میشه فردا صبح منو برسونی ترمینال؟ وسایلم سنگینه و اتوبوس خیلی زود حرکت میکنه.",
    "مراجعه‌کنندگان می‌توانند با ارائه اصل رسید، مدارک خود را از واحد پذیرش دریافت نمایند.",
    "مقادیر اندازه‌گیری‌شده باید همراه با عدم قطعیت و مشخصات ابزار در پرونده ثبت شوند.",
    "مهلت ارسال پیشنهادهای مالی تا پایان وقت اداری روز چهارشنبه تمدید شده است.",
    "لطفاً هنگام نصب قطعات، فاصله مجاز از دیواره و جهت گردش هوا را رعایت کنید.",
    "گزارش بازرسی پس از دریافت تأییدیه مسئول ایمنی به واحد بهره‌برداری ارسال خواهد شد.",
    "خرید اقلام مصرفی از محل بودجه مصوب و بر اساس تعداد افراد حاضر انجام می‌شود.",
    "The garden gate is stuck again. Could you bring a screwdriver when you come over?",
    "My sister has borrowed the suitcase, so I will need a smaller bag for the trip.",
    "I left the tickets on the kitchen table next to the blue mug. Please bring both of them.",
    "The bakery closes early on Sundays. We should buy bread before visiting the museum.",
    "I found a quiet place near the river where we could have a picnic next month.",
    "Can you turn the heating down a little? The upstairs rooms are already warm enough.",
    "The delivery driver left the parcel with our neighbour because nobody answered the door.",
    "There is a small leak under the sink. I put a bowl underneath until the plumber arrives.",
    "The survey results will be reviewed by a separate team before the findings are published.",
    "A replacement sensor has been ordered and will be fitted during the next maintenance visit.",
    "All invoices must include a purchase order number and the supplier's registered address.",
    "The experiment was repeated three times to estimate the variation in measured temperature.",
    "Please بررسی کن فایل report-final.xlsx توی مسیر D:\\Reports موجوده یا نه.",
    "مقدار فشار ۲٫۴ bar بود ولی نمایشگر خطای calibration required نشون میده.",
    "جلسه online ساعت 14:45 برگزار میشه؛ لطفاً قبلش camera و microphone رو تست کن.",
    "https://example.invalid/articles?topic=energy&lang=en&page=18&order=asc",
    "https://example.invalid/files/2026/december/report.pdf?download=1&preview=false",
    "{\"sensor\":\"A-07\",\"temperature\":18.25,\"humidity\":52,\"active\":true}",
    "2a2eb6fc-086b-439c-90c1-b88f6d2e9f71",
    "vJ3!qP8_6nH2#xB5-wS4",
    "  سلام\u200c دنیا! \t café, 東京, 🇩🇪\r\n\u0000e\u0301  ",
    "👩‍💻🛠️📚🌷🚆👨‍👩‍👦\nمرحبا بالعالم",
    "Hello!",
    "رسیدم، نگران نباش.",
    "Please call me when you can.",
    "بسته رسید؟"
  };
  static int[] metrics(Codec.Packed p){
    int n=p.data.length;String fa=Codec.persianWire(new byte[n+1],false),en=Codec.densePacked(p),fae=Codec.persianWire(new byte[n+29],false),ene=p.method>=32?"?"+Codec.base85(new byte[n+29]):"a"+Codec.base85(new byte[n+28]);
    return new int[]{n,fa.length(),en.length(),fae.length(),ene.length(),Codec.smsParts(fa),Codec.smsParts(en),Codec.smsParts(fae),Codec.smsParts(ene)};
  }
  public static void main(String[] args)throws Exception{
    List<String> all=new ArrayList<>(Arrays.asList(ReleaseTest.S));all.addAll(Arrays.asList(FinalBenchmark.EXTRA));all.addAll(Arrays.asList(ResearchBenchmark.EXTRA));all.addAll(Arrays.asList(V3Benchmark.FRESH));all.addAll(Arrays.asList(FRESH));
    System.out.println("case,codepoints,utf8,source_sms,old_method,new_method,old_bytes,old_fa,old_en,old_fa_secure,old_en_secure,old_fa_sms,old_en_sms,old_fa_secure_sms,old_en_secure_sms,new_bytes,new_fa,new_en,new_fa_secure,new_en_secure,new_fa_sms,new_en_sms,new_fa_secure_sms,new_en_secure_sms");
    int i=0;for(String s:all){i++;Codec.Packed a=Codec.packLimit(s,32),b=Codec.pack(s);int[] x=metrics(a),y=metrics(b);for(int j=0;j<x.length;j++)if(y[j]>x[j])throw new AssertionError("regression "+i+" column "+j);if(!s.equals(Codec.decode(Codec.densePacked(b)))||!s.equals(Codec.decode(Codec.plainPacked(b,true,false)))||!s.equals(Codec.decode(Codec.plainPacked(b,false,false))))throw new AssertionError("roundtrip "+i);
      System.out.printf(Locale.ROOT,"%s-%03d,%d,%d,%d,%s,%s",i<=102?"existing":"fresh",i,s.codePointCount(0,s.length()),s.getBytes(StandardCharsets.UTF_8).length,Codec.smsParts(s),a.methodName(),b.methodName());for(int[] row:new int[][]{x,y})for(int v:row)System.out.print(","+v);System.out.println();
    }
  }
}
