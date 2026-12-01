package ir.parspack.sms;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import java.nio.CharBuffer;

/** Compression-only format v3: one-byte version/method header followed by packed data. No secrecy or integrity guarantee. */
public final class Codec {
    private Codec() {}
    public static final String ALPHABET = "ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهی";
    public static final int MAX_BYTES = 100_000;
    private static final int MAX_WIRE_CHARS = 161_000;
    // Fixed v1 vocabulary. Never change its content/order without a wire version change.
    private static final String[] WORDS = {
        "سلام، ","سلام ","سلام","خوبی؟","حالت چطوره؟","امیدوارم ","حالت خوب باشه", "فردا صبح", "امروز ","فردا ","امشب ","ساعت ","حدود ساعت ","از خونه ","حرکت می‌کنم", "اگه ","اگر ","ترافیک ","زیاد نباشه", "به دفتر ","می‌رسم", "لطفاً ","لطفا ","قبل از اینکه ","قبل از ","راه بیفتی", "با من تماس بگیر", "خبر بده", "که چه ساعتی ","می‌رسی", "مدارک جلسه ","رو هم ","فراموش نکن", "چون باید ","ظهر ","همه چیز ","آماده کنیم", "برنامه ","تغییر کرد", "حتماً ","حتما ","بهم اطلاع بده", "خیلی ممنون", "ممنون", "خواهش می‌کنم", "خسته نباشی", "وقت بخیر", "صبح بخیر", "شب بخیر", "در مورد ","برای ","می‌خواستم ","میخوام ","می‌خوام ","میتونی ","می‌تونی ","میشه ","می‌شه ","نمیدونم ","نمی‌دونم ","میدونم ","می‌دونم ","درسته", "باشه", "انجام بده", "پیام بده", "تماس بگیر", "بعداً ","الان ","هنوز ","رسیدی ","رسیدم", "خونه ","خانه ","محل کار", "جلسه ","کار ","دوست ","مهمان ","خرید ","آدرس ","شماره ","تلفن ","اینترنت ","ارسال ","دریافت ","اطلاعات ","مشکل ","ممنونم", "متشکرم", "ببخشید", "لطف داری", "خدانگهدار", "خداحافظ", "ان‌شاءالله", "انشاالله", "به موقع", "هر وقت ","هر موقع ","وقتی ","ممکنه ","امکان ","باید ","نباید ","حتی ","فقط ","همین ","همون ","اون ","این ","برای اینکه ","به خاطر ","در حال ","در صورت ","اگرچه ","استفاده ","می‌کنم", "می‌کنی", "می‌کنه", "می‌شود", "می‌باشد", "می‌تونم", "نمی‌تونم", "نمی‌خوام", "نیستم", "هستم", "هستیم", "هستند", "هست", "نیست", "بود", "باشید", "باشم", "باشه", "شده", "شدن", "کردن", "کردم", "کردی", "کنم", "کنی", "کنید", "کنه", "گفتم", "گفتی", "گفت", "بریم", "بیام", "بیا", "برم", "برو", "بده", "بدم", "بدیم", "دارم", "داری", "داره", "داریم", "ندارم", "نداری", "نداره", "بسیار ","زیاد ","کمتر ","بیشتر ","خوب ","بهتر ","عالی ","بله", "خیر", "نه", "آره", "چرا ","چطور ","چقدر ","چند ","کجا ","کِی ","چه ","همه ","خیلی ","یک ","دو ","سه ","چهار ","پنج ","شش ","هفت ","هشت ","نه ","ده ","من ","تو ","شما ","ما ","آنها ","ایشون ","که ","و ","یا ","از ","به ","در ","با ","تا ","رو ","را ","هم ","بر ","برای", "http://", "https://", "www.", ".com", ".ir", ".org", "example.com", "application/json", "true", "false", "null", "\r\n", "\n", "، ",". ","؟ "," ","می‌", "نمی‌", "های ","ترین ","هایی ","ها", "ات ","است ","است", "،", "؟", ".", "!", "vless://", "vmess://", "trojan://", "ss://", "encryption=", "security=", "type=", "host=", "path=", "sni=", "fp=", "&", "?"
    };
    private static final byte[][] TOKENS = Arrays.stream(WORDS).map(s -> s.getBytes(StandardCharsets.UTF_8)).toArray(byte[][]::new);
    private static final byte[] DICT = String.join("", WORDS).getBytes(StandardCharsets.UTF_8);
    static { if (ALPHABET.length()!=32 || WORDS.length>253) throw new ExceptionInInitializerError("Bad vocabulary"); }
    public static final class Packed {
        public final int method; public final byte[] data;
        Packed(int method, byte[] data) { this.method=method; this.data=data; }
        public String methodName() { return new String[]{"RAW", "DEFLATE", "DICT-DEFLATE", "PHRASE", "COMPACT", "COMPACT-DEFLATE", "EXTENDED-DEFLATE", "BIT-PERSIAN", "BIT-ENGLISH", "BIT-MIXED", "ARITHMETIC", "COMPACT-ARITHMETIC"}[method]; }
    }
    public static Packed pack(String text) {
        byte[] raw = strictUtf8(text);
        if(raw.length>MAX_BYTES) throw new IllegalArgumentException("متن بیش از حد طولانی است.");
        Packed best = new Packed(0, raw);
        byte[] compact=Compact.encode(raw);
        byte[][] options = {deflate(raw,null), deflate(raw,DICT), phrases(raw),compact,(compact.length<=MAX_BYTES?deflate(compact,null):raw),deflate(raw,Compact.dictionary()),BitText.encode(raw,0),BitText.encode(raw,1),BitText.encode(raw,2),ArithmeticText.encode(raw),(compact.length<=MAX_BYTES?ArithmeticText.encode(compact):raw)};
        for(int i=0;i<options.length;i++) if(options[i].length<best.data.length) best=new Packed(i+1,options[i]);
        return best;
    }
    private static byte[] deflate(byte[] raw, byte[] dict) {
        Deflater d = new Deflater(9,true);
        try { if(dict!=null) d.setDictionary(dict); d.setInput(raw); d.finish();
            ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] b=new byte[4096];
            while(!d.finished()) {int n=d.deflate(b); if(n<=0) throw new IllegalStateException("Deflate stalled"); out.write(b,0,n);} return out.toByteArray();
        } finally { d.end(); }
    }
    private static byte[] inflate(byte[] data, byte[] dict) throws Exception {
        Inflater f=new Inflater(true);
        try { if(dict!=null) f.setDictionary(dict); f.setInput(data); ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] b=new byte[4096];
            while(!f.finished()){int n=f.inflate(b); if(n==0 && !f.finished()) throw new IllegalArgumentException("Invalid compressed data"); if(out.size()+n>MAX_BYTES) throw new IllegalArgumentException("Output too large"); out.write(b,0,n);}
            if(f.getRemaining()!=0) throw new IllegalArgumentException("Trailing compressed data"); return out.toByteArray();
        } finally { f.end(); }
    }
    // Dynamic programming: choose phrase tokens or runs of literal UTF-8 bytes.
    private static byte[] phrases(byte[] raw) {
        int n=raw.length; int[] cost=new int[n+1], choice=new int[n];
        for(int i=n-1;i>=0;i--){ int best=Integer.MAX_VALUE; int ch=0;
            for(int len=1;len<=Math.min(255,n-i);len++){int c=2+len+cost[i+len]; if(c<best){best=c;ch=-len;}}
            for(int t=0;t<TOKENS.length;t++){ byte[] p=TOKENS[t]; if(p.length>n-i || p[0]!=raw[i]) continue; int j=1; while(j<p.length && p[j]==raw[i+j]) j++; if(j==p.length && 1+cost[i+j]<best){best=1+cost[i+j];ch=t+1;}}
            if(i+36<=n && isUuid(raw,i) && 17+cost[i+36]<best){best=17+cost[i+36];ch=255;}
            cost[i]=best;choice[i]=ch;
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(int i=0;i<n;){int c=choice[i]; if(c==255){out.write(255);int high=-1;for(int j=0;j<36;j++){if(raw[i+j]==45)continue;int h=hex(raw[i+j]);if(high<0)high=h;else{out.write((high<<4)|h);high=-1;}}i+=36;}else if(c>0){out.write(c);i+=TOKENS[c-1].length;} else {int len=-c;out.write(0);out.write(len);out.write(raw,i,len);i+=len;}}
        return out.toByteArray();
    }
    private static int hex(byte b){return b>='0'&&b<='9'?b-'0':b>='a'&&b<='f'?b-'a'+10:-1;}
    private static boolean isUuid(byte[] data,int at){for(int j=0;j<36;j++){byte b=data[at+j];if(j==8||j==13||j==18||j==23){if(b!='-')return false;}else if(hex(b)<0)return false;}return true;}
    private static byte[] unphrases(byte[] data) {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(int i=0;i<data.length;){int t=data[i++]&255;
            if(t==0){if(i==data.length) throw new IllegalArgumentException("Missing literal size"); int n=data[i++]&255; if(n==0||n>data.length-i||out.size()+n>MAX_BYTES) throw new IllegalArgumentException("Invalid literal");out.write(data,i,n);i+=n;}
            else if(t==255){if(data.length-i<16||out.size()+36>MAX_BYTES)throw new IllegalArgumentException("Invalid UUID token");StringBuilder u=new StringBuilder();for(int j=0;j<16;j++){if(j==4||j==6||j==8||j==10)u.append('-');int b=data[i++]&255;u.append("0123456789abcdef".charAt(b>>4)).append("0123456789abcdef".charAt(b&15));}byte[] p=u.toString().getBytes(StandardCharsets.US_ASCII);out.write(p,0,p.length);}
            else {if(t>TOKENS.length) throw new IllegalArgumentException("Unknown token"); byte[] p=TOKENS[t-1]; if(out.size()+p.length>MAX_BYTES) throw new IllegalArgumentException("Output too large");out.write(p,0,p.length);}}
        return out.toByteArray();
    }
    private static byte[] strictUtf8(String text) {
        if(text.length()>MAX_BYTES)throw new IllegalArgumentException("Input too large");
        try{ByteBuffer b=StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).encode(CharBuffer.wrap(text));byte[] a=new byte[b.remaining()];b.get(a);return a;}catch(java.nio.charset.CharacterCodingException ex){throw new IllegalArgumentException("Invalid Unicode",ex);}
    }
    public static String encode(String text) {
        Packed p=pack(text);
        byte[] wire=new byte[p.data.length+1];
        wire[0]=(byte)(0x30|p.method);
        System.arraycopy(p.data,0,wire,1,p.data.length);
        return base32(wire);
    }
    public static String decode(String encoded) throws Exception {
        if(encoded.length()>MAX_WIRE_CHARS)throw new IllegalArgumentException("Input too large");
        byte[] wire=unbase32(encoded.trim());
        if(wire.length<1)throw new IllegalArgumentException("Missing header");
        int v=wire[0]&0xf0,m=wire[0]&15;
        if(v!=0x30||m>11)throw new IllegalArgumentException("Unsupported format; old encrypted messages require the previous app");
        byte[] p=Arrays.copyOfRange(wire,1,wire.length);
        byte[] raw=m==0?p:m==1?inflate(p,null):m==2?inflate(p,DICT):m==3?unphrases(p):m==4?Compact.decode(p):m==5?Compact.decode(inflate(p,null)):m==6?inflate(p,Compact.dictionary()):m<=9?BitText.decode(p,m-7):m==10?ArithmeticText.decode(p):Compact.decode(ArithmeticText.decode(p));
        if(raw.length>MAX_BYTES)throw new IllegalArgumentException("Output too large");
        return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(raw)).toString();
    }
    static String base32(byte[] raw){StringBuilder s=new StringBuilder();int buf=0,bits=0;for(byte b:raw){buf=(buf<<8)|(b&255);bits+=8;while(bits>=5){bits-=5;s.append(ALPHABET.charAt((buf>>bits)&31));}}if(bits>0)s.append(ALPHABET.charAt((buf<<(5-bits))&31));return s.toString();}
    static byte[] unbase32(String s){ByteArrayOutputStream out=new ByteArrayOutputStream();int buf=0,bits=0;for(int i=0;i<s.length();i++){int v=ALPHABET.indexOf(s.charAt(i));if(v<0)throw new IllegalArgumentException("Invalid PersianBase32 character");buf=(buf<<5)|v;bits+=5;if(bits>=8){bits-=8;out.write((buf>>bits)&255);}}byte[] result=out.toByteArray();if(!base32(result).equals(s))throw new IllegalArgumentException("Noncanonical Base32");return result;}
    public static int smsParts(String s){if(s.isEmpty())return 0;int n=s.length();return n<=70?1:(n+66)/67;}
}
