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
 public static void main(String[] args)throws Exception{
   System.out.println("case,utf16,utf8,packed,method,base64_chars,source_sms,base64_sms,persian_chars,persian_sms,gsm85_chars,gsm85_sms");
   for(int i=0;i<S.length;i++){String s=S[i];Codec.Packed p=Codec.pack(s);String out=Codec.encode(s);eq(s.equals(Codec.decode(out)),N[i]);eq(p.data.length<=s.getBytes(StandardCharsets.UTF_8).length,"expanding compressor");eq(out.matches("[A-Za-z0-9+/]+"),"GSM7 alphabet");String fa=Codec.encode(s,true);eq(s.equals(Codec.decode(fa)),"Persian compatibility");eq(fa.chars().allMatch(c->Codec.wireAlphabet(fa,true).indexOf(c)>=0),"Persian alphabet");eq(Codec.smsParts(out)<=Codec.smsParts(fa),"English SMS count");String dense=Codec.encodeDense(s);eq(s.equals(Codec.decode(dense)),"dense roundtrip");eq(dense.chars().allMatch(c->Codec.GSM85.indexOf(c)>=0),"dense alphabet");eq(sms(dense)==Codec.smsParts(dense),"dense sms count");System.out.printf(Locale.ROOT,"%s,%d,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d%n",N[i],s.length(),s.getBytes(StandardCharsets.UTF_8).length,p.data.length,p.methodName(),out.length(),sms(s),Codec.smsParts(out),fa.length(),Codec.smsParts(fa),dense.length(),Codec.smsParts(dense));}
   Random r=new Random(41219);for(int i=0;i<1000;i++){StringBuilder b=new StringBuilder();for(int j=0,n=r.nextInt(240);j<n;j++){int cp;do{cp=r.nextInt(0x110000);}while(cp>=0xd800&&cp<=0xdfff);if(r.nextBoolean())cp=32+r.nextInt(95);if(r.nextInt(5)==0)cp=0x600+r.nextInt(256);b.appendCodePoint(cp);}String s=b.toString();byte[] raw=s.getBytes(StandardCharsets.UTF_8);eq(Arrays.equals(raw,ArithmeticText.decode(ArithmeticText.encode(raw))),"arithmetic fuzz");eq(Arrays.equals(raw,Compact.decode(Compact.encode(raw))),"compact fuzz "+i);for(int mode=0;mode<3;mode++)eq(Arrays.equals(raw,BitText.decode(BitText.encode(raw,mode),mode)),"bit fuzz");eq(s.equals(Codec.decode(Codec.encode(s))),"wire fuzz "+i);eq(s.equals(Codec.decode(Codec.encode(s,true))),"Persian wire fuzz "+i);eq(s.equals(Codec.decode(Codec.encodeDense(s))),"dense wire fuzz "+i);}
   for(int len=0;len<=100;len++){byte[] data=new byte[len];r.nextBytes(data);eq(Arrays.equals(data,Codec.unbase85(Codec.base85(data))),"dense binary random");Arrays.fill(data,(byte)255);eq(Arrays.equals(data,Codec.unbase85(Codec.base85(data))),"dense max value");Arrays.fill(data,(byte)0);eq(Arrays.equals(data,Codec.unbase85(Codec.base85(data))),"dense zero");}
   eq(Codec.GSM85.length()==85 && Codec.GSM85.chars().distinct().count()==85,"85 alphabet");
   for(String s:new String[]{"a".repeat(100000),"ا".repeat(50000),"\uD83D\uDE00".repeat(25000)})eq(s.equals(Codec.decode(Codec.encode(s))),"max size");
   eq(Codec.smsParts("A".repeat(160))==1 && Codec.smsParts("A".repeat(161))==2 && Codec.smsParts("A".repeat(306))==2 && Codec.smsParts("A".repeat(307))==3,"GSM7 segment boundaries");
   eq(Codec.smsParts("ا".repeat(70))==1 && Codec.smsParts("ا".repeat(71))==2,"Persian segment boundaries");
   String sample="سلام خوبی؟ فردا کی میای دفتر؟!؟";
   String out=Codec.encode(sample);eq(sample.equals(Codec.decode(out)),"user sample");
   String sf=Codec.encode(sample,true),sd=Codec.encodeDense(sample);eq(sample.equals(Codec.decode(sd)),"dense short");System.out.printf("Short Persian synthetic,%d,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d%n",sample.length(),sample.getBytes(StandardCharsets.UTF_8).length,Codec.pack(sample).data.length,Codec.pack(sample).methodName(),out.length(),sms(sample),Codec.smsParts(out),sf.length(),Codec.smsParts(sf),sd.length(),Codec.smsParts(sd));
   System.out.println("SHORT_SAMPLE_OUTPUT="+out);
   eq(sample.equals(Codec.decode("چظازسخچثظپشطبچنیصپشطبپزفصسجمسخژق")),"v1.1 Persian fixture");
   String old=java.nio.file.Files.readString(java.nio.file.Path.of("tests/legacy-fixture.txt"),StandardCharsets.UTF_8).trim();
   boolean oldRejected=false;try{Codec.decode(old);}catch(Exception ex){oldRejected=true;}eq(oldRejected,"legacy encrypted frame accepted");
   boolean rejected=false;try{Codec.pack("\uD800");}catch(IllegalArgumentException ex){rejected=true;}eq(rejected,"unpaired surrogate");
   // Version 2 authenticated frames: both alphabets, non-ASCII and arbitrary-length passphrases.
   String secretSample="سلام 👋 Hello!  نیم‌فاصله\nhttps://example.org/a";
   for(String pass:new String[]{"x","یک عبارت مشترک فارسی ۱۲۳","A longer shared password ! 👋 ","a".repeat(200)}){
     for(boolean fa:new boolean[]{false,true}){char[] pw=pass.toCharArray();String e=Codec.encodeProtected(secretSample,fa,pw);
       eq(Codec.isProtected(e),"protected detection");eq(secretSample.equals(Codec.decode(e,pw)),"protected recovery");
       eq(!e.equals(Codec.encodeProtected(secretSample,fa,pw)),"random salt");
       boolean wrong=false;try{Codec.decode(e,"wrong password".toCharArray());}catch(Exception x){wrong=true;}eq(wrong,"wrong key accepted");
       boolean missing=false;try{Codec.decode(e);}catch(Exception x){missing=true;}eq(missing,"missing key accepted");
       int pos=e.length()/2;char c=e.charAt(pos);String alphabet=Codec.wireAlphabet(e,fa);char changed=alphabet.charAt((alphabet.indexOf(c)+1)%alphabet.length());String tampered=e.substring(0,pos)+changed+e.substring(pos+1);boolean bad=false;try{Codec.decode(tampered,pw);}catch(Exception x){bad=true;}eq(bad,"tampered frame accepted");
       Arrays.fill(pw,'\0');
     }
   }
   // Exercise all eight new context paths directly, independent of automatic selection.
   Random ppmRandom=new Random(89031);
   for(int i=0;i<300;i++){byte[] data=new byte[ppmRandom.nextInt(260)];ppmRandom.nextBytes(data);if(i%3==0)data=Codec.map(S[i%S.length].getBytes(StandardCharsets.UTF_8));
     for(boolean c:new boolean[]{false,true})for(int order=0;order<=3;order++){byte[] z=PpmText.encode(data,c,order);eq(Arrays.equals(data,PpmText.decode(z,c,order)),"PPM direct roundtrip");if(i%30==0){boolean bad=false;try{PpmText.decode(Arrays.copyOf(z,z.length-1),c,order);}catch(Exception ex){bad=true;}eq(bad,"PPM truncated");}}
   }
   byte[] limit=new byte[PpmText.LIMIT];ppmRandom.nextBytes(limit);for(boolean c:new boolean[]{false,true})for(int order=0;order<=3;order++)eq(Arrays.equals(limit,PpmText.decode(PpmText.encode(limit,c,order),c,order)),"PPM max size");
   for(String fixture:new String[]{"?;@4.6D?i0,gD>@z+0qX-Ke3.hZ-Ifnc.H68+3B#LCGSt#!d/1j8b9EuxVLW=d?,e6jqL9B","ررحلگضگضضکدژشخگغچژضقجقبوغذرذطثضطخارظمضضعسگگبظشفتسفقتخقخوبجرسضرفچحغتگجنصصژپمفهاژقگغفافضعسکز"}){eq(Codec.isProtected(fixture),"legacy v2 protection detection");eq("Legacy v2 fixture سلام 👋".equals(Codec.decode(fixture,"Legacy test key".toCharArray())),"legacy v2 encrypted fixture");}
   for(String text:new String[]{S[1],S[3],S[21]})for(boolean fa:new boolean[]{false,true}){eq(Codec.pack(text).method>=16,"new codec exercised");String f=Codec.encodeProtected(text,fa,"test only 123".toCharArray());eq(Codec.isProtected(f)&&text.equals(Codec.decode(f,"test only 123".toCharArray())),"new method protected");}
   System.err.println("PASS: 2400 direct PPM roundtrips, 80 truncation rejections, 8 PPM size-limit roundtrips, 2 legacy v2 encrypted fixtures, 6 protected PPM frames.");
   eq(!Codec.isProtected(Codec.encodeDense(secretSample)),"plain detection");eq(Codec.randomPassword().length()==32,"generated key length");
   System.err.println("PASS: 8 protected roundtrips, 8 wrong passwords, 8 missing passwords, 8 tampered frames, 8 randomized salts; 4 password styles, both output alphabets.");
   System.err.println("PASS: 23 benchmark samples, 3000 full-wire random roundtrips (Base64, Persian, GSM-85), 5000 direct codec roundtrips, 3 max-size roundtrips, invalid Unicode, old frame rejected.");
 }
}
