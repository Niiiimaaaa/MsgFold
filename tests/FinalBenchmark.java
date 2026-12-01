package ir.parspack.sms;

/** Reproducible benchmark; all messages are synthetic and use illustrative addresses. */
public class FinalBenchmark {
  static final String[] EXTRA={
    "مامان گفت مهمونی کنسله، قرار شد هفته بعد خونه عمه جمع بشیم. به بقیه هم خبر میدی؟",
    "چند دقیقه دیگه میرسم ایستگاه، اگه اتوبوس رو از دست بدم باید تاکسی بگیرم.",
    "سفارش به دستم رسید ولی یکی از قطعه‌ها شکسته بود. عکسش رو میفرستم ببین میشه عوضش کرد؟",
    "جهت پیگیری درخواست، شماره پرونده و تاریخ ثبت را در فرم مربوطه وارد نمایید.",
    "بعد از بارش باران، هوای شهر خنک‌تر شد و مردم برای قدم زدن به پارک رفتند.",
    "امروز ساعت ۱۴:۳۵ جلسه‌ام تموم میشه. بعدش باید برم داروخونه و بانک.",
    "The package arrived this afternoon, but one of the cables was missing from the box.",
    "I left the tickets in the kitchen drawer next to the blue notebook. Could you bring them?",
    "We should postpone the appointment until Thursday because the technician is not available.",
    "A small amount of water was leaking from the pipe underneath the sink.",
    "فایل report-final.csv رو از پوشه Documents کپی کن؛ checksum رو هم verify کن.",
    "https://example.invalid/api/v3/items?page=7&sort=created_at&limit=100",
    "https://example.invalid/sub?key=8dKx7qPj4vC9nW2m&format=raw",
    "socks5://demo:7Rk4Yz2q@198.51.100.27:3128",
    "trojan://SamplePassword99@proxy.example.invalid:443?security=tls&sni=proxy.example.invalid#Demo",
    "{\"status\":200,\"items\":[{\"name\":\"A\",\"qty\":2},{\"name\":\"B\",\"qty\":5}],\"next\":null}",
    "f8Q#zL0@T9!W3k%Y", "8ae3b4df5eae43918089a333b8f58f2c", " \tسلام\n👩🏽‍💻  Café  你好\r\n ",
    "این یک متن آزمایشی است. ".repeat(12)
  };
  static void run(String name,String s)throws Exception{
    Codec.Packed p=Codec.pack(s);char[] k="Public benchmark test passphrase".toCharArray();
    String fa=Codec.encode(s,true),en=Codec.encodeDense(s),fae=Codec.encodeProtected(s,true,k),ene=Codec.encodeProtected(s,false,k);
    for(String out:new String[]{fa,en,fae,ene})if(!s.equals(Codec.decode(out,k)))throw new AssertionError(name);
    System.out.printf(java.util.Locale.ROOT,"%s,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",name,s.length(),ReleaseTest.sms(s),p.methodName(),p.data.length,fa.length(),en.length(),fae.length(),ene.length(),ReleaseTest.sms(fa),ReleaseTest.sms(en),ReleaseTest.sms(fae),ReleaseTest.sms(ene));
    java.util.Arrays.fill(k,'\0');
  }
  public static void main(String[] args)throws Exception{
    System.out.println("case,source_utf16,source_sms,method,payload_bytes,fa_chars,en_chars,fa_encrypted_chars,en_encrypted_chars,fa_sms,en_sms,fa_encrypted_sms,en_encrypted_sms");
    for(int i=0;i<ReleaseTest.S.length;i++)run(ReleaseTest.N[i],ReleaseTest.S[i]);
    for(int i=0;i<EXTRA.length;i++)run("holdout-"+(i+1),EXTRA[i]);
  }
}
