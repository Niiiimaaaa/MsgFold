package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
public class CoreTest {
 public static void main(String[] args) throws Exception {
  byte[] key=Codec.newKey();
  if(!Arrays.equals(key,Codec.importKey(Codec.exportKey(key))))throw new AssertionError("key roundtrip");
  String[] samples={"سلام، فردا ساعت هشت به خانه بیا.","سلام، امیدوارم حالت خوب باشه. فردا صبح حدود ساعت هشت از خونه حرکت می‌کنم و اگه ترافیک زیاد نباشه، تا ساعت نه به دفتر می‌رسم. لطفاً قبل از اینکه راه بیفتی با من تماس بگیر و خبر بده که چه ساعتی می‌رسی. مدارک جلسه رو هم فراموش نکن چون باید قبل از ظهر همه چیز رو آماده کنیم. اگه برنامه تغییر کرد، حتماً بهم اطلاع بده.","به نظرم امروز هوا برای پیاده‌روی خیلی مناسب نیست؛ می‌خواهی پنجشنبه دوباره هماهنگ کنیم؟", "https://example.org/a?q=hello%20world&x=123", "vless://f3b92e08-7c14-4d6a-9b51-38e2c76a0d42@192.0.2.10:443?encryption=none&security=tls&type=ws&host=example.com&path=%2Fwebsocket&sni=example.com&fp=chrome#سرور آزمایشی", "  نیم‌فاصله\nHello 👋\r\nمرحبا ك ي  ","سلام ".repeat(100),"", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"};
  System.out.println("case | UTF16 chars | UTF8 bytes | compressed bytes | method | output chars | output SMS");
  for(int i=0;i<samples.length;i++){String s=samples[i],e=Codec.encode(s,key);if(!s.equals(Codec.decode(e,key)))throw new AssertionError("roundtrip "+i);Codec.Packed p=Codec.pack(s);System.out.printf("%d | %d | %d | %d | %s | %d | %d%n",i+1,s.length(),s.getBytes(StandardCharsets.UTF_8).length,p.data.length,p.methodName(),e.length(),Codec.smsParts(e));}
  Random rand=new Random(42);
  for(int i=0;i<400;i++){StringBuilder s=new StringBuilder();for(int j=0,n=rand.nextInt(300);j<n;j++){int cp=rand.nextBoolean()?32+rand.nextInt(95):0x600+rand.nextInt(0x100);s.appendCodePoint(cp);}String e=Codec.encode(s.toString(),key);if(!Codec.decode(e,key).equals(s.toString()))throw new AssertionError("random roundtrip");}
  String e=Codec.encode("سلام",key);if(e.equals(Codec.encode("سلام",key)))throw new AssertionError("nonce repeat");
  boolean rejected=false;try{Codec.decode(e,Codec.newKey());}catch(Exception x){rejected=true;}if(!rejected)throw new AssertionError("wrong key accepted");
  rejected=false;int pos=20;String altered=e.substring(0,pos)+(e.charAt(pos)=='ا'?'ب':'ا')+e.substring(pos+1);try{Codec.decode(altered,key);}catch(Exception x){rejected=true;}if(!rejected)throw new AssertionError("tamper accepted");
  rejected=false;try{Codec.decode(e.substring(0,e.length()-3),key);}catch(Exception x){rejected=true;}if(!rejected)throw new AssertionError("truncated accepted");
  System.out.println("PASS: 9 samples, 400 randomized roundtrips, wrong key, tamper, truncation, random nonce, key import/export.");
 }
}
