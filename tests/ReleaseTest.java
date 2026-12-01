package ir.parspack.sms;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.security.SecureRandom;

public class ReleaseTest {
 static final String[] N={"Persian casual A","Persian casual B","Persian casual C","Persian formal","English A","English B","English C","Mixed text","URL","Subscription URL","Proxy address","Proxy URL","Random password","UUID","VLESS illustrative","JSON","Base64","Hex","Unicode and whitespace","Repeated text","Persian long","English long"};
 static final String[] S={
 "سلام خوبی؟ امروز میتونی بیای خونه ما؟ من تا ساعت هفت سر کار هستم.",
 "سلام، لطفاً وقتی رسیدی بهم اطلاع بده. من هنوز توی راه هستم و احتمالاً کمی دیر می‌رسم.",
 "فکر کنم بهتره پنجشنبه بریم خرید، چون فردا باید تا غروب توی اداره بمونم. اگه فرصت کردی به مامان هم بگو که نگران نباشه.",
 "با سلام و احترام، خواهشمند است مدارک مربوط به درخواست ثبت‌شده را تا پایان وقت اداری ارسال فرمایید. از همکاری شما سپاسگزارم.",
 "Hi, I hope you are doing well. Please let me know when you arrive at the office tomorrow morning.",
 "We need to finish the report before the end of the day. Could you send me the latest version of the document?",
 "The server is running normally, but the connection might be unavailable for a few minutes during the update.",
 "سلام، لطفا این لینک https://example.org/a?q=hello را بررسی کن و نتیجه رو بفرست. Thanks!",
 "https://example.org/a?q=hello%20world&x=123",
 "https://example.net/subscription?token=Zy9fX4-7Mb9vJz2QkP8A",
 "203.0.113.42:1080",
 "socks5://example-user:sample-password@203.0.113.42:1080",
 "n$9Q!Y7*dx2@rK#L",
 "f3b92e08-7c14-4d6a-9b51-38e2c76a0d42",
 "vless://f3b92e08-7c14-4d6a-9b51-38e2c76a0d42@192.0.2.10:443?encryption=none&security=tls&type=ws&host=example.com&path=%2Fwebsocket&sni=example.com&fp=chrome#سرور آزمایشی",
 "{\"name\":\"Example\",\"server\":\"example.net\",\"port\":443,\"enabled\":true,\"version\":2,\"config\":{\"username\":\"sample\",\"password\":\"not-a-secret\"}}",
 "qL6tQmF5edF7yY93FS+kGSbJXf9zWx7U87X7lcIuZkQ=",
 "c1c371e0d698ba112889e174c4b381f46f8a7259ad4b6c088edd127a19c88513",
 "  نیم‌فاصله\nHello 👋\r\nمرحبا ك ي  \t\u0000e\u0301\u202f𐍈  ",
 "سلام ".repeat(100),
 "سلام، امیدوارم حالت خوب باشه. فردا صبح حدود ساعت هشت از خونه حرکت می‌کنم و اگه ترافیک زیاد نباشه، تا ساعت نه به دفتر می‌رسم. لطفاً قبل از اینکه راه بیفتی با من تماس بگیر و خبر بده که چه ساعتی می‌رسی. مدارک جلسه رو هم فراموش نکن چون باید قبل از ظهر همه چیز رو آماده کنیم. اگه برنامه تغییر کرد، حتماً بهم اطلاع بده.",
 "Good morning. I wanted to check whether you are available for a meeting tomorrow afternoon. We have several items to discuss, including the updated timeline, the budget and the documents that need to be reviewed before the end of the week. Please let me know what time works best for you and I will send you the details."
 };
 static int sms(String s){if(s.isEmpty())return 0;String normal="@£$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà";String ext="\f^{}\\[~]|€";int n=0;for(int i=0;i<s.length();i++){char c=s.charAt(i);if(normal.indexOf(c)>=0)n++;else if(ext.indexOf(c)>=0)n+=2;else return s.length()<=70?1:(s.length()+66)/67;}return n<=160?1:(n+152)/153;}
 static void eq(boolean cond,String reason){if(!cond)throw new AssertionError(reason);}
 static void reject(String encoded,byte[] key)throws Exception{boolean bad=false;try{Codec.decode(encoded,key);}catch(Exception x){bad=true;}eq(bad,"accepted malformed wire");}
 public static void main(String[] args)throws Exception{
   byte[] key=Codec.newKey();System.out.println("case,utf16,utf8,packed,method,out_chars,source_sms,out_sms");
   for(int i=0;i<S.length;i++){String s=S[i];Codec.Packed p=Codec.pack(s);String out=Codec.encode(s,key);eq(s.equals(Codec.decode(out,key)),N[i]);eq(p.data.length<=s.getBytes(StandardCharsets.UTF_8).length,"expanding compressor");eq(out.chars().allMatch(c->Codec.ALPHABET.indexOf(c)>=0),"alphabet");System.out.printf(Locale.ROOT,"%s,%d,%d,%d,%s,%d,%d,%d%n",N[i],s.length(),s.getBytes(StandardCharsets.UTF_8).length,p.data.length,p.methodName(),out.length(),sms(s),Codec.smsParts(out));}
   Random r=new Random(41219);for(int i=0;i<1000;i++){StringBuilder b=new StringBuilder();for(int j=0,n=r.nextInt(240);j<n;j++){int cp;do{cp=r.nextInt(0x110000);}while(cp>=0xd800&&cp<=0xdfff);if(r.nextBoolean())cp=32+r.nextInt(95);if(r.nextInt(5)==0)cp=0x600+r.nextInt(256);b.appendCodePoint(cp);}String s=b.toString();byte[] raw=s.getBytes(StandardCharsets.UTF_8);eq(Arrays.equals(raw,ArithmeticText.decode(ArithmeticText.encode(raw))),"arithmetic fuzz");eq(Arrays.equals(raw,Compact.decode(Compact.encode(raw))),"compact fuzz "+i);for(int mode=0;mode<3;mode++)eq(Arrays.equals(raw,BitText.decode(BitText.encode(raw,mode),mode)),"bit fuzz");eq(s.equals(Codec.decode(Codec.encode(s,key),key)),"wire fuzz "+i);}
   // Legacy fixture produced by the unchanged v0.1.0 Java engine in a separate JVM.
   String legacy=java.nio.file.Files.readString(java.nio.file.Path.of("tests/legacy-fixture.txt"),StandardCharsets.UTF_8).trim();if(!legacy.isEmpty()){eq("سلام نسخه قبلی\nHello!".equals(Codec.decode(legacy,new byte[16])),"legacy compatibility");}
   for(String s:new String[]{"a".repeat(100000),"ا".repeat(50000),"\uD83D\uDE00".repeat(25000)})eq(s.equals(Codec.decode(Codec.encode(s,key),key)),"max size");
   String msg=Codec.encode("Test verification",key);reject(msg,Codec.newKey());reject(msg.substring(0,msg.length()-1),key);reject(msg+"!",key);reject(msg+"ا",key);for(int i=0;i<msg.length();i++){char c=msg.charAt(i);reject(msg.substring(0,i)+(c=='ا'?'ب':'ا')+msg.substring(i+1),key);}eq(!msg.equals(Codec.encode("Test verification",key)),"nonce");
   boolean rejected=false;try{Codec.pack("\uD800");}catch(IllegalArgumentException ex){rejected=true;}eq(rejected,"unpaired surrogate");
   System.err.println("PASS: "+S.length+" benchmark samples, 1000 full-wire random roundtrips, 5000 direct codec roundtrips, 3 max-size roundtrips, tamper checks, invalid Unicode; legacy fixture "+(legacy.isEmpty()?"NOT SUPPLIED":"verified"));
 }
}
