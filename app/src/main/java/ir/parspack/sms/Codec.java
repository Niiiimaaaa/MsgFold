package ir.parspack.sms;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.math.BigInteger;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import java.nio.CharBuffer;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** Versioned lossless text codec, with optional password-based authenticated encryption. */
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
        public String methodName() { return new String[]{"RAW", "DEFLATE", "DICT-DEFLATE", "PHRASE", "COMPACT", "COMPACT-DEFLATE", "EXTENDED-DEFLATE", "BIT-PERSIAN", "BIT-ENGLISH", "BIT-MIXED", "ARITHMETIC", "COMPACT-ARITHMETIC", "UNICODE-MAP", "MAP-DEFLATE", "MAP-DICT-DEFLATE", "MAP-ARITHMETIC", "MAP-PPM1", "MAP-PPM2", "COMPACT-PPM1", "COMPACT-PPM2", "MAP-PPM0", "MAP-PPM3", "COMPACT-PPM0", "COMPACT-PPM3", "FA-MAP-PPM3", "EN-MAP-PPM3", "FA-COMPACT-PPM2", "EN-COMPACT-PPM2", "FA-MAP-MIX", "EN-MAP-MIX", "FA-COMPACT-MIX", "EN-COMPACT-MIX", "FA-MAP-MIX31", "EN-MAP-MIX31", "FA-COMPACT-MIX31", "EN-COMPACT-MIX31", "FA-WORD", "EN-WORD", "FA-WORD-MIX", "EN-WORD-MIX", "FA-SPARSE-KN-R1", "EN-SPARSE-KN-R1"}[method]; }
    }
    public static Packed pack(String text) { return pack(text,false); }
    public static Packed pack(String text,boolean legacy) { return bestWires(text,legacy?24:42,false)[0]; }
    interface CandidateSink { void accept(int method, byte[] data); }
    static void candidates(String text,int limit,CandidateSink sink) {
        byte[] raw = strictUtf8(text);
        if(raw.length>MAX_BYTES) throw new IllegalArgumentException("متن بیش از حد طولانی است.");
        sink.accept(0,raw);
        byte[] compact=Compact.encode(raw);
        byte[][] options = {deflate(raw,null), deflate(raw,DICT), phrases(raw),compact,(compact.length<=MAX_BYTES?deflate(compact,null):raw),deflate(raw,Compact.dictionary()),BitText.encode(raw,0),BitText.encode(raw,1),BitText.encode(raw,2),ArithmeticText.encode(raw),(compact.length<=MAX_BYTES?ArithmeticText.encode(compact):raw)};
        for(int i=0;i<options.length;i++) { int m=i+1; if((m==5||m==11)&&compact.length>MAX_BYTES)continue; sink.accept(m,options[i]); }
        byte[] mapped=map(raw);
        if(mapped.length<=MAX_BYTES){byte[][] more={mapped,deflate(mapped,null),deflate(mapped,MAPPED_DICT),ArithmeticText.encode(mapped,true)};
            for(int i=0;i<more.length;i++)sink.accept(12+i,more[i]);}
        // The extra context models are bounded to short/medium messages; old candidates remain available.
        if(raw.length>=4 && raw.length<=PpmText.LIMIT){
            if(mapped.length<=PpmText.LIMIT) for(int order=1;order<=2;order++){byte[] c=PpmText.encode(mapped,false,order);sink.accept(15+order,c);}
            if(compact.length<=PpmText.LIMIT) for(int order=1;order<=2;order++){byte[] c=PpmText.encode(compact,true,order);sink.accept(17+order,c);}
            if(mapped.length<=PpmText.LIMIT) for(int order:new int[]{0,3}){byte[] c=PpmText.encode(mapped,false,order);sink.accept(order==0?20:21,c);}
            if(compact.length<=PpmText.LIMIT) for(int order:new int[]{0,3}){byte[] c=PpmText.encode(compact,true,order);sink.accept(order==0?22:23,c);}
        }
        // Preserve all 24 original candidates. New frozen profiles have new wire IDs.
        if(limit>24 && raw.length>=4 && raw.length<=4096){
            for(int profile=1;profile<=4;profile++){
                boolean c=profile>=3; byte[] input=c?compact:mapped;
                if(input.length>4096)continue;
                byte[] candidate=PpmText.encode(input,c,c?2:3,profile);
                sink.accept(23+profile,candidate);
            }
        }
        if(limit>28 && raw.length>=4 && raw.length<=4096){
            for(int profile=1;profile<=4;profile++){
                byte[] input=profile>=3?compact:mapped;
                if(input.length>4096)continue;
                byte[] candidate=PpmText.mixEncode(input,profile);
                sink.accept(27+profile,candidate);
            }
        }
        if(limit>32 && raw.length>=4 && raw.length<=4096){
            for(int profile=1;profile<=4;profile++){
                byte[] input=profile>=3?compact:mapped;
                if(input.length>4096)continue;
                byte[] candidate=PpmText.mix31Encode(input,profile);
                sink.accept(31+profile,candidate);
            }
        }
        if(limit>36 && raw.length>=4 && raw.length<=4096){
            for(int profile=0;profile<2;profile++){
                boolean fa=profile==0;byte[] tokens=WordText.encode(raw,fa);
                sink.accept(36+profile,tokens);
                if(tokens.length>4096)continue;
                byte[] candidate=PpmText.wordEncode(tokens,fa);
                sink.accept(38+profile,candidate);
            }
        }
        if(limit>=42 && mapped.length<=SparseKnModel.LIMIT && raw.length>=4){
            for(int id=40;id<=41;id++)sink.accept(id,V4Models.get(id).encode(mapped));
        }
    }
    static Packed manualPack(String text,int m){
        byte[] raw=strictUtf8(text);if(raw.length>MAX_BYTES||m<0||m>41)throw new IllegalArgumentException("Algorithm unavailable");
        if(m==0)return new Packed(m,raw);
        byte[] c=null,a=null,p=null;
        if(m==4||m==5||m==11||m==18||m==19||m==22||m==23||m==26||m==27||m==30||m==31||m==34||m==35)c=Compact.encode(raw);
        if(m>=12&&m<=35&&c==null||m>=40)a=map(raw);
        if(c!=null&&c.length>MAX_BYTES||a!=null&&a.length>MAX_BYTES)throw new IllegalArgumentException("Algorithm unavailable for input size");
        if(m>=16&&m<40&&(raw.length<4||raw.length>(m<24?PpmText.LIMIT:4096)))throw new IllegalArgumentException("Algorithm unavailable for input size");
        if(m>=16&&m<36&&(c!=null?c.length:a.length)>(m<24?PpmText.LIMIT:4096))throw new IllegalArgumentException("Algorithm unavailable for input size");
        switch(m){
            case 1:p=deflate(raw,null);break;case 2:p=deflate(raw,DICT);break;case 3:p=phrases(raw);break;
            case 4:p=c;break;case 5:p=deflate(c,null);break;case 6:p=deflate(raw,Compact.dictionary());break;
            case 7:case 8:case 9:p=BitText.encode(raw,m-7);break;case 10:p=ArithmeticText.encode(raw);break;case 11:p=ArithmeticText.encode(c);break;
            case 12:p=a;break;case 13:p=deflate(a,null);break;case 14:p=deflate(a,MAPPED_DICT);break;case 15:p=ArithmeticText.encode(a,true);break;
            case 16:case 17:p=PpmText.encode(a,false,m-15);break;case 18:case 19:p=PpmText.encode(c,true,m-17);break;
            case 20:case 21:p=PpmText.encode(a,false,m==20?0:3);break;case 22:case 23:p=PpmText.encode(c,true,m==22?0:3);break;
            case 24:case 25:case 26:case 27:p=PpmText.encode(c!=null?c:a,c!=null,c!=null?2:3,m-23);break;
            case 28:case 29:case 30:case 31:p=PpmText.mixEncode(c!=null?c:a,m-27);break;
            case 32:case 33:case 34:case 35:p=PpmText.mix31Encode(c!=null?c:a,m-31);break;
            case 36:case 37:p=WordText.encode(raw,m==36);break;
            case 38:case 39:byte[] t=WordText.encode(raw,m==38);if(t.length>4096)throw new IllegalArgumentException("Algorithm unavailable for input size");p=PpmText.wordEncode(t,m==38);break;
            case 40:case 41:if(raw.length<4||a.length>SparseKnModel.LIMIT)throw new IllegalArgumentException("Algorithm unavailable for input size");p=V4Models.get(m).encode(a);break;
            default:throw new IllegalArgumentException("Algorithm unavailable");
        }
        if(p.length>MAX_BYTES)throw new IllegalArgumentException("Payload too large");return new Packed(m,p);
    }
    public static String methodName(int id){return new Packed(id,new byte[0]).methodName();}
    // Frozen historical scoring for existing benchmarks and callers of pack().
    static Packed packLimit(String text,int limit) {
        final Packed[] best={null};
        candidates(text,limit,(m,data)->{Packed old=best[0];if(old==null||data.length+(m>=32&&old.method<32?1:0)<old.data.length)best[0]=new Packed(m,data);});
        return best[0];
    }
    static int wireChars(int method,int length,boolean persian,boolean secure,boolean legacy) {
        int w=length+(secure?29:1);
        if(persian){int a=(w*8+4)/5;return legacy?a:Math.min(a,1+(w/16)*24+TAIL42[w%16]);}
        int n=method>=32&&method<40?w:w-1;
        return 1+(n/8)*10+TAIL85[n%8];
    }
    private static boolean better(Packed old,int m,byte[] data,boolean fa,boolean secure,boolean legacy){
        if(old==null)return true;
        int a=wireChars(m,data.length,fa,secure,legacy),b=wireChars(old.method,old.data.length,fa,secure,legacy);
        // Both alphabets use single-unit characters exclusively. Segment count is monotonic in length.
        // Keep the first candidate on a wire-length tie (older wire IDs are visited first).
        return a<b;
    }
    static Packed[] bestWires(String text,int target,boolean secure){
        final Packed[] best={null,null};boolean legacy=target==24;
        candidates(text,target,(m,data)->{if(better(best[0],m,data,true,secure,legacy))best[0]=new Packed(m,data);if(better(best[1],m,data,false,secure,legacy))best[1]=new Packed(m,data);});
        return best;
    }
    private static final String MAP_CHARS="ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهیآأؤئءةيكةۀ‌۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩،؛؟«»ًَُِّٔـ٫٬…–—";
    static byte[] map(byte[] raw){String text=new String(raw,StandardCharsets.UTF_8);ByteArrayOutputStream o=new ByteArrayOutputStream();for(int i=0;i<text.length();){int cp=text.codePointAt(i);i+=Character.charCount(cp);int ix=MAP_CHARS.indexOf(cp);if(cp<128)o.write(cp);else if(ix>=0)o.write(128+ix);else{byte[] b=new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8);for(byte v:b){o.write(255);o.write(v&255);}}}return o.toByteArray();}
    private static byte[] unmap(byte[] data){ByteArrayOutputStream o=new ByteArrayOutputStream();for(int i=0;i<data.length;i++){int v=data[i]&255;if(v<128)o.write(v);else if(v==255){if(++i>=data.length)throw new IllegalArgumentException("Truncated map");o.write(data[i]&255);}else{if(v-128>=MAP_CHARS.length())throw new IllegalArgumentException("Invalid map");byte[] b=String.valueOf(MAP_CHARS.charAt(v-128)).getBytes(StandardCharsets.UTF_8);o.write(b,0,b.length);}if(o.size()>MAX_BYTES)throw new IllegalArgumentException("Output too large");}return o.toByteArray();}
    private static final byte[] MAPPED_DICT=map(Compact.dictionary());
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
        for(int i=n-1;i>=0;i--){ if((i&1023)==0&&Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();int best=Integer.MAX_VALUE; int ch=0;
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
    static byte[] strictUtf8(String text) {
        if(text.length()>MAX_BYTES)throw new IllegalArgumentException("Input too large");
        try{ByteBuffer b=StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).encode(CharBuffer.wrap(text));byte[] a=new byte[b.remaining()];b.get(a);return a;}catch(java.nio.charset.CharacterCodingException ex){throw new IllegalArgumentException("Invalid Unicode",ex);}
    }
    // GSM-7 default table, printable ASCII only; no escape-table symbols or whitespace.
    static final String GSM85 = "@$_!\"#%&'()*+,-./0123456789:;<=>?ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    static final String HEAD85 = "!#$%&()*,-.:;<=>"; // 16 methods, disjoint from Base64/Persian initial characters
    private static final BigInteger RADIX85=BigInteger.valueOf(85);
    private static final int[] TAIL85={0,2,3,4,5,7,8,9,10};
    private static final String EXTRA85="0123456789@_", SECURE85="abcdefghijklmnopqrstuvwxyz\"'";
    private static final String MIX_PLAIN85="ABCD", MIX_SECURE85="EFGH";
    private static byte plainHeader(int m){return (byte)(m>=40?0x40+(m-40):m<12?0x30|m:m<16?0x40|m:m<24?0x60|(m-16):0x20|(m-24));}
    private static byte secureHeader(int m){return (byte)(0x80|m);}
    public static String encodeDense(String text){return encodeDense(text,false);}
    public static String encodeDense(String text,boolean legacy){return densePacked(bestWires(text,legacy?24:42,false)[1]);}
    static String densePacked(Packed p){if(p.method>=40)return "UV".charAt(p.method-40)+base85(p.data);if(p.method>=32)return "?"+base85(frame(p));return (p.method>=28?MIX_PLAIN85.charAt(p.method-28):p.method<16?HEAD85.charAt(p.method):EXTRA85.charAt(p.method-16))+base85(p.data);}
    static String base85(byte[] bytes){
        StringBuilder out=new StringBuilder();
        for(int i=0;i<bytes.length;i+=8){int n=Math.min(8,bytes.length-i),digits=TAIL85[n];BigInteger v=new BigInteger(1,Arrays.copyOfRange(bytes,i,i+n));char[] buf=new char[digits];for(int j=digits-1;j>=0;j--){BigInteger[] qr=v.divideAndRemainder(RADIX85);buf[j]=GSM85.charAt(qr[1].intValue());v=qr[0];}if(v.signum()!=0)throw new IllegalStateException("Base85 overflow");out.append(buf);}
        return out.toString();
    }
    static byte[] unbase85(String s){
        int tail=s.length()%10,n=0;while(n<8&&TAIL85[n]!=tail)n++;if(n==8)throw new IllegalArgumentException("Invalid Base85 length");
        if((s.length()/10)*8+n>MAX_BYTES+40)throw new IllegalArgumentException("Frame too large");
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(int i=0;i<s.length();i+=10){int digits=Math.min(10,s.length()-i),count=digits==10?8:n;BigInteger v=BigInteger.ZERO;for(int j=0;j<digits;j++){int d=GSM85.indexOf(s.charAt(i+j));if(d<0)throw new IllegalArgumentException("Invalid Base85 character");v=v.multiply(RADIX85).add(BigInteger.valueOf(d));}if(v.bitLength()>count*8)throw new IllegalArgumentException("Noncanonical Base85");byte[] b=v.toByteArray();for(int j=count;j>0;j--)out.write(j>b.length?0:b[b.length-j]&255);}
        return out.toByteArray();
    }
    public static String encode(String text) { return encode(text,false); }
    public static String encode(String text, boolean persian) {return encode(text,persian,false);}
    public static String encode(String text, boolean persian,boolean legacy) {
        return plainPacked(bestWires(text,legacy?24:42,false)[0],persian,legacy);
    }
    static byte[] frame(Packed p){
        byte[] wire=new byte[p.data.length+1];
        wire[0]=plainHeader(p.method);
        System.arraycopy(p.data,0,wire,1,p.data.length);
        return wire;
    }
    static String plainPacked(Packed p,boolean persian,boolean legacy){
        byte[] wire=frame(p);
        return persian ? persianWire(wire,legacy) : Base64.getEncoder().withoutPadding().encodeToString(wire);
    }
    private static final SecureRandom RNG=new SecureRandom();
    private static final int ITERATIONS=600_000;
    public static String randomPassword(){byte[] b=new byte[24];RNG.nextBytes(b);return Base64.getUrlEncoder().withoutPadding().encodeToString(b);}
    private static byte[] crypt(int mode,char[] password,byte[] salt,byte[] nonce,byte header,byte[] input)throws Exception{
        if(password==null||password.length==0)throw new IllegalArgumentException("Password required");
        boolean compactTag=(header&0x80)!=0;
        byte[] kdfSalt=salt;
        if(compactTag){byte[] domain="ParsPack-v2-GCM96".getBytes(StandardCharsets.US_ASCII);kdfSalt=Arrays.copyOf(domain,domain.length+salt.length);System.arraycopy(salt,0,kdfSalt,domain.length,salt.length);}
        PBEKeySpec spec=new PBEKeySpec(password,kdfSalt,ITERATIONS,256);byte[] key=null;
        try{key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(mode,new SecretKeySpec(key,"AES"),new GCMParameterSpec(compactTag?96:128,nonce));c.updateAAD(new byte[]{header});return c.doFinal(input);}
        finally{spec.clearPassword();if(key!=null)Arrays.fill(key,(byte)0);}
    }
    public static String encodeProtected(String text,boolean persian,char[] password)throws Exception{return encodeProtected(text,persian,password,false);}
    public static String encodeProtected(String text,boolean persian,char[] password,boolean legacy)throws Exception{
        return protectedPacked(bestWires(text,legacy?24:42,true)[persian?0:1],persian,password,legacy);
    }
    static byte[] protectedFrame(Packed p,char[] password)throws Exception{
        byte h=secureHeader(p.method);byte[] salt=new byte[16];RNG.nextBytes(salt);byte[] nonce=Arrays.copyOf(salt,12);byte[] ciphertext=crypt(Cipher.ENCRYPT_MODE,password,salt,nonce,h,p.data);
        byte[] w=new byte[17+ciphertext.length];w[0]=h;System.arraycopy(salt,0,w,1,16);System.arraycopy(ciphertext,0,w,17,ciphertext.length);return w;
    }
    static String protectedEnglish(Packed p,byte[] w){return p.method>=40?"PR".charAt(p.method-40)+base85(Arrays.copyOfRange(w,1,w.length)):p.method>=32?"?"+base85(w):(p.method>=28?MIX_SECURE85.charAt(p.method-28):SECURE85.charAt(p.method))+base85(Arrays.copyOfRange(w,1,w.length));}
    static String protectedPacked(Packed p,boolean persian,char[] password,boolean legacy)throws Exception{
        byte[] w=protectedFrame(p,password);return persian?persianWire(w,legacy):protectedEnglish(p,w);
    }
    /** Calculate independently optimal output sizes in one candidate pass. Encrypt only the selected winner. */
    public static final class Encoded {
        public final String text;public final int persianChars,englishChars,persianSms,englishSms;
        private Encoded(String text,int fa,int en){this.text=text;persianChars=fa;englishChars=en;persianSms=fa<=70?1:(fa+66)/67;englishSms=en<=160?1:(en+152)/153;}
    }
    public static Encoded encodeCompared(String text,boolean persian,boolean secure,char[] password,int target)throws Exception{
        if(target!=24&&target!=32&&target!=40&&target!=42)throw new IllegalArgumentException("Unsupported compatibility target");
        Packed[] best=bestWires(text,target,secure);Packed p=best[persian?0:1];boolean legacy=target==24;
        byte[] w=secure?protectedFrame(p,password):frame(p);
        String result=persian?persianWire(w,legacy):secure?protectedEnglish(p,w):densePacked(p);
        int fa=wireChars(best[0].method,best[0].data.length,true,secure,legacy);
        int en=wireChars(best[1].method,best[1].data.length,false,secure,legacy);
        return new Encoded(result,fa,en);
    }
    public enum Transport { ENGLISH, PERSIAN, ULTRA, HYBRID, AUTO }
    public enum Objective { COST, SEGMENTS, CHARACTERS, PAYLOAD_BYTES }
    public static final class Optimized {
        public final String text; public final int method,payloadBytes; public final Transport transport;
        public final SmsTariffEngine.Estimate estimate;
        Optimized(String text,Choice c,SmsTariffEngine.Estimate e){this.text=text;method=c.p.method;payloadBytes=c.p.data.length;transport=c.t;estimate=e;}
    }
    static final class Choice {
        final Packed p; final Transport t; final int chars,segments; final long cost;
        Choice(Packed p,Transport t,int chars,SmsTariffEngine.Profile tariff){this.p=p;this.t=t;this.chars=chars;boolean gsm=t==Transport.ENGLISH;segments=chars<=(gsm?160:70)?1:(chars+(gsm?152:66))/(gsm?153:67);cost=segments*(t==Transport.PERSIAN||t==Transport.HYBRID?tariff.persian:tariff.english);}
    }
    private static int compare(Choice a,Choice b,Objective o){
        if(b==null)return -1;int c;
        if(o==Objective.PAYLOAD_BYTES&&(c=Integer.compare(a.p.data.length,b.p.data.length))!=0)return c;
        if(o==Objective.COST&&(c=Long.compare(a.cost,b.cost))!=0)return c;
        if(o==Objective.CHARACTERS&&(c=Integer.compare(a.chars,b.chars))!=0)return c;
        if((c=Integer.compare(a.segments,b.segments))!=0)return c;
        if(o!=Objective.COST&&(c=Long.compare(a.cost,b.cost))!=0)return c;
        if((c=Integer.compare(a.chars,b.chars))!=0)return c;
        if((c=Integer.compare(a.p.data.length,b.p.data.length))!=0)return c;
        if((c=Integer.compare(a.t.ordinal(),b.t.ordinal()))!=0)return c;
        return Integer.compare(a.p.method,b.p.method);
    }
    // All available compressors are evaluated once; ranking uses exact deterministic wire lengths
    // and tariff classes, without trial encryptions or dependence on ciphertext values.
    static Choice[] plan(String text,boolean secure,int target,boolean experimental,SmsTariffEngine.Profile tariff,Objective objective){
        if(target!=24&&target!=32&&target!=40&&target!=42&&target!=43)throw new IllegalArgumentException("Compatibility target");
        Choice[] best=new Choice[4];boolean legacy=target==24;
        candidates(text,Math.min(target,42),(m,data)->{if(data.length>MAX_BYTES)return;Packed p=new Packed(m,data);int w=data.length+(secure?29:1);
            for(int i=0;i<4;i++){if(i>=2&&(!experimental||target!=43))continue;
                Transport t=Transport.values()[i];int n=i==0?wireChars(m,data.length,false,secure,legacy):i==1?wireChars(m,data.length,true,secure,legacy):HighDensityTransport.length(w,i==3);
                Choice a=new Choice(p,t,n,tariff);if(compare(a,best[i],objective)<0)best[i]=a;
            }
        });return best;
    }
    static Choice select(Choice[] best,Transport requested,Objective objective){Choice c=null;if(requested!=Transport.AUTO)c=best[requested.ordinal()];else for(Choice x:best)if(x!=null&&compare(x,c,objective)<0)c=x;if(c==null)throw new IllegalArgumentException("Transport disabled for compatibility target");return c;}
    public static Optimized optimize(String text,boolean secure,char[] password,int target,boolean experimental,Transport requested,SmsTariffEngine.Profile tariff,Objective objective)throws Exception{
        Choice c=select(plan(text,secure,target,experimental,tariff,objective),requested,objective);Packed p=c.p;
        byte[] w=secure?protectedFrame(p,password):frame(p);String result;
        switch(c.t){case ENGLISH:result=secure?protectedEnglish(p,w):densePacked(p);break;case PERSIAN:result=persianWire(w,target==24);break;case ULTRA:case HYBRID:result=HighDensityTransport.encode(w,c.t==Transport.HYBRID);break;default:throw new IllegalStateException();}
        SmsTariffEngine.Estimate actual=SmsTariffEngine.estimate(result,tariff);if(actual.cost!=c.cost||actual.count()!=c.segments||result.length()!=c.chars)throw new IllegalStateException("Optimizer estimate mismatch");return new Optimized(result,c,actual);
    }
    private static byte[] readWire(String encoded){
        if(encoded.length()>MAX_WIRE_CHARS)throw new IllegalArgumentException("Input too large");String s=encoded.trim();if(s.isEmpty())throw new IllegalArgumentException("Missing header");byte[] w;
        if(s.charAt(0)==HighDensityTransport.ULTRA||s.charAt(0)==HighDensityTransport.HYBRID||s.charAt(0)==HighDensityTransport.NEXT_ULTRA||s.charAt(0)==HighDensityTransport.NEXT_HYBRID){w=HighDensityTransport.decode(s);}
        else if(s.charAt(0)=='S'){w=unbase85(s.substring(1));if(!NextFrame.isNext(w))throw new IllegalArgumentException("Unsupported format");}
        else if(s.charAt(0)=='۰') {w=unbase42(s.substring(1));}
        else if(s.charAt(0)=='?') {w=unbase85(s.substring(1));if(w.length<1||!((w[0]&0xf0)==0x50||((w[0]&255)>=0x28&&(w[0]&255)<=0x2f)||((w[0]&255)>=0xa0&&(w[0]&255)<=0xa7)))throw new IllegalArgumentException("Invalid encrypted frame");}
        else if("UVPR".indexOf(s.charAt(0))>=0){int ix="UVPR".indexOf(s.charAt(0)),m=40+(ix%2);byte[] data=unbase85(s.substring(1));w=new byte[data.length+1];w[0]=ix>=2?secureHeader(m):plainHeader(m);System.arraycopy(data,0,w,1,data.length);}
        else if(MIX_PLAIN85.indexOf(s.charAt(0))>=0||MIX_SECURE85.indexOf(s.charAt(0))>=0){boolean secure=MIX_SECURE85.indexOf(s.charAt(0))>=0;int m=28+(secure?MIX_SECURE85:MIX_PLAIN85).indexOf(s.charAt(0));byte[] data=unbase85(s.substring(1));w=new byte[data.length+1];w[0]=secure?secureHeader(m):plainHeader(m);System.arraycopy(data,0,w,1,data.length);}
        else if(EXTRA85.indexOf(s.charAt(0))>=0){int m=16+EXTRA85.indexOf(s.charAt(0));byte[] data=unbase85(s.substring(1));w=new byte[data.length+1];w[0]=plainHeader(m);System.arraycopy(data,0,w,1,data.length);}
        else if(SECURE85.indexOf(s.charAt(0))>=0){int m=SECURE85.indexOf(s.charAt(0));byte[] data=unbase85(s.substring(1));w=new byte[data.length+1];w[0]=secureHeader(m);System.arraycopy(data,0,w,1,data.length);}
        else if(HEAD85.indexOf(s.charAt(0))>=0){int m=HEAD85.indexOf(s.charAt(0));byte[] data=unbase85(s.substring(1));w=new byte[data.length+1];w[0]=(byte)((m<12?0x30:0x40)|m);System.arraycopy(data,0,w,1,data.length);}
        else if(ALPHABET.indexOf(s.charAt(0))>=0)w=unbase32(s);
        else{w=Base64.getDecoder().decode(s);if(!Base64.getEncoder().withoutPadding().encodeToString(w).equals(s))throw new IllegalArgumentException("Noncanonical Base64");}
        if(w.length<1||w.length>MAX_BYTES+40)throw new IllegalArgumentException("Invalid frame size");return w;
    }
    // Old raw-key formats used Persian Base32 only. A 0x20..0x2B header can also be a modern plain frame.
    public static boolean possibleLegacy(String encoded) {
        String s=encoded.trim();if(s.isEmpty()||ALPHABET.indexOf(s.charAt(0))<0)return false;
        byte[] w=readWire(s);int h=w[0]&255;return (h>=0x10&&h<=0x13&&w.length>=25)||(h>=0x20&&h<=0x2b&&w.length>=21);
    }
    public static boolean isProtected(String encoded){byte[] w=readWire(encoded);int h=w[0]&255;
        if(h==NextFrame.SECURE||(h&0xf0)==0x50||(h>=0x80&&h<0xaa))return true;
        if(possibleLegacy(encoded)){if(h<0x20)return true;try{decodeModern(w,null);return false;}catch(Exception invalidPlain){return true;}}
        return false;
    }
    public static String decode(String encoded)throws Exception{return decode(encoded,null);}
    public static String decode(String encoded,char[] password)throws Exception{
        byte[] w=readWire(encoded);
        if(possibleLegacy(encoded)){
            int h=w[0]&255;
            if(password!=null&&password.length>0){
                // A supplied 128-bit historical key takes precedence. Never fall back to unauthenticated plaintext after failed authentication.
                byte[] key=null;
                try{key=LegacyCodec.importKey(new String(password));}catch(IllegalArgumentException notRawKey){if(h<0x20)throw new IllegalArgumentException("Legacy key required");}
                if(key!=null)try{return LegacyCodec.decode(encoded,key);}finally{Arrays.fill(key,(byte)0);}
            }
            if(h<0x20)throw new IllegalArgumentException("Legacy key required");
            try{return decodeModern(w,null);}catch(Exception notPlain){throw new IllegalArgumentException("Legacy key required or invalid message",notPlain);}
        }
        return decodeModern(w,password);
    }
    /** Explicit authenticated receive operation. Never fall back to unverified plaintext. */
    public static String decodeAuthenticated(String encoded,char[] password)throws Exception{
        byte[] w=readWire(encoded);int h=w[0]&255;
        if(possibleLegacy(encoded)){byte[] key=LegacyCodec.importKey(new String(password==null?new char[0]:password));try{return LegacyCodec.decode(encoded,key);}finally{Arrays.fill(key,(byte)0);}}
        if(h!=NextFrame.SECURE&&(h&0xf0)!=0x50&&!(h>=0x80&&h<0xaa))throw new SecurityException("Message is not authenticated");
        return decodeModern(w,password);
    }
    private static String decodeModern(byte[] w,char[] password)throws Exception{
        int h=w[0]&255,v=h&0xf0,m=h&15;byte[] p;
        if(NextFrame.isNext(w)){Packed packed=NextFrame.open(w,password);return unpack(packed.method,packed.data);}
        if(v==0x50||(h>=0x80&&h<0xaa)){int minimum=v==0x50?33:29;if(w.length<minimum)throw new IllegalArgumentException("Truncated protected frame");if(v!=0x50)m=h-0x80;p=crypt(Cipher.DECRYPT_MODE,password,Arrays.copyOfRange(w,1,17),Arrays.copyOfRange(w,1,13),w[0],Arrays.copyOfRange(w,17,w.length));}
        else{if(h==0x40||h==0x41)m=40+(h-0x40);else if(v==0x60&&m<8)m+=16;else if(v==0x20)m+=24;else if(!((v==0x30&&m<=11)||(v==0x40&&m>=12)))throw new IllegalArgumentException("Unsupported format");if(w.length>MAX_BYTES+1)throw new IllegalArgumentException("Frame too large");p=Arrays.copyOfRange(w,1,w.length);}
        return unpack(m,p);
    }
    static String unpack(int m,byte[] p)throws Exception{
        if(m<0||m>41||p.length>MAX_BYTES)throw new IllegalArgumentException("Unsupported codec or payload size");
        byte[] raw=m==0?p:m==1?inflate(p,null):m==2?inflate(p,DICT):m==3?unphrases(p):m==4?Compact.decode(p):m==5?Compact.decode(inflate(p,null)):m==6?inflate(p,Compact.dictionary()):m<=9?BitText.decode(p,m-7):m==10?ArithmeticText.decode(p):m==11?Compact.decode(ArithmeticText.decode(p)):m==12?unmap(p):m==13?unmap(inflate(p,null)):m==14?unmap(inflate(p,MAPPED_DICT)):m==15?unmap(ArithmeticText.decode(p,true)):m<=17?unmap(PpmText.decode(p,false,m-15)):m<=19?Compact.decode(PpmText.decode(p,true,m-17)):m<=21?unmap(PpmText.decode(p,false,m==20?0:3)):m<=23?Compact.decode(PpmText.decode(p,true,m==22?0:3)):m<=25?unmap(PpmText.decode(p,false,3,m-23)):m<=27?Compact.decode(PpmText.decode(p,true,2,m-23)):m<=29?unmap(PpmText.mixDecode(p,m-27)):m<=31?Compact.decode(PpmText.mixDecode(p,m-27)):m<=33?unmap(PpmText.mix31Decode(p,m-31)):m<=35?Compact.decode(PpmText.mix31Decode(p,m-31)):m<=37?WordText.decode(p,m==36):m<=39?WordText.decode(PpmText.wordDecode(p,m==38),m==38):unmap(V4Models.get(m).decode(p));
        if(raw.length>MAX_BYTES)throw new IllegalArgumentException("Output too large");return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(raw)).toString();
    }
    static String base32(byte[] raw){StringBuilder s=new StringBuilder();int buf=0,bits=0;for(byte b:raw){buf=(buf<<8)|(b&255);bits+=8;while(bits>=5){bits-=5;s.append(ALPHABET.charAt((buf>>bits)&31));}}if(bits>0)s.append(ALPHABET.charAt((buf<<(5-bits))&31));return s.toString();}
    static byte[] unbase32(String s){ByteArrayOutputStream out=new ByteArrayOutputStream();int buf=0,bits=0;for(int i=0;i<s.length();i++){int v=ALPHABET.indexOf(s.charAt(i));if(v<0)throw new IllegalArgumentException("Invalid PersianBase32 character");buf=(buf<<5)|v;bits+=5;if(bits>=8){bits-=8;out.write((buf>>bits)&255);}}byte[] result=out.toByteArray();if(!base32(result).equals(s))throw new IllegalArgumentException("Noncanonical Base32");return result;}
    // Persian 32 letters + ten Persian digits. No combining marks or Latin symbols.
    // Leading Persian zero selects the new radix; v2 frames start with a letter.
    static final String PERSIAN42=ALPHABET+"۰۱۲۳۴۵۶۷۸۹";
    private static final BigInteger RADIX42=BigInteger.valueOf(42);
    private static final int[] TAIL42={0,2,3,5,6,8,9,11,12,14,15,17,18,20,21,23,24};
    static String persianWire(byte[] wire,boolean legacy){String old=base32(wire);if(legacy)return old;String alt="۰"+base42(wire);return alt.length()<old.length()?alt:old;}
    static String base42(byte[] bytes){
        StringBuilder out=new StringBuilder();
        for(int i=0;i<bytes.length;i+=16){int n=Math.min(16,bytes.length-i);BigInteger v=new BigInteger(1,Arrays.copyOfRange(bytes,i,i+n));char[] buf=new char[TAIL42[n]];for(int j=buf.length-1;j>=0;j--){BigInteger[] qr=v.divideAndRemainder(RADIX42);buf[j]=PERSIAN42.charAt(qr[1].intValue());v=qr[0];}if(v.signum()!=0)throw new IllegalStateException("Base42 overflow");out.append(buf);}
        return out.toString();
    }
    static byte[] unbase42(String s){
        int tail=s.length()%24,n=0;while(n<16&&TAIL42[n]!=tail)n++;if(n==16)throw new IllegalArgumentException("Invalid Base42 length");
        if((s.length()/24)*16+n>MAX_BYTES+40)throw new IllegalArgumentException("Frame too large");
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(int i=0;i<s.length();i+=24){int digits=Math.min(24,s.length()-i),count=digits==24?16:n;BigInteger v=BigInteger.ZERO;for(int j=0;j<digits;j++){int d=PERSIAN42.indexOf(s.charAt(i+j));if(d<0)throw new IllegalArgumentException("Invalid Base42 character");v=v.multiply(RADIX42).add(BigInteger.valueOf(d));}if(v.bitLength()>count*8)throw new IllegalArgumentException("Noncanonical Base42");byte[] b=v.toByteArray();for(int j=count;j>0;j--)out.write(j>b.length?0:b[b.length-j]&255);}
        return out.toByteArray();
    }
    static String wireAlphabet(String s,boolean persian){return persian?(s.startsWith("۰")?PERSIAN42:ALPHABET):GSM85;}
    public static int smsParts(String s){
        if(s.isEmpty())return 0;
        String basic="@£$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà";
        String ext="\f^{}\\[~]|€";
        int units=0;boolean gsm=true;
        for(int i=0;i<s.length();i++){char ch=s.charAt(i);if(basic.indexOf(ch)>=0)units++;else if(ext.indexOf(ch)>=0)units+=2;else{gsm=false;break;}}
        if(!gsm){if(s.length()<=70)return 1;int parts=1,used=0;for(int i=0;i<s.length();){int n=Character.charCount(s.codePointAt(i));if(used+n>67){parts++;used=0;}used+=n;i+=n;}return parts;}
        if(units<=160)return 1;int parts=1,used=0;
        for(int i=0;i<s.length();i++){int n=ext.indexOf(s.charAt(i))>=0?2:1;if(used+n>153){parts++;used=0;}used+=n;}return parts;
    }
}
