package ir.parspack.sms;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Versioned lossless token stream. Dictionary order is part of the wire format. */
final class Compact {
    private static final String FA="ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهیآأؤئءةيكةۀهٔ‌۰۱۲۳۴۵۶۷۸۹،؛؟«»ًَُِّ";
    private static final String[] P={
      "سلام، ","سلام ","سلام","فردا صبح","امروز ","فردا ","امشب ","ساعت ","خوبی؟","حالت چطوره؟","امیدوارم ","حالت خوب باشه","حدود ساعت ","از خونه ","حرکت می‌کنم","اگه ","اگر ","ترافیک ","زیاد نباشه","به دفتر ","می‌رسم","لطفاً ","لطفا ","قبل از اینکه ","قبل از ","راه بیفتی","با من تماس بگیر","خبر بده","که چه ساعتی ","می‌رسی","مدارک جلسه ","رو هم ","فراموش نکن","چون باید ","ظهر ","همه چیز ","آماده کنیم","برنامه ","تغییر کرد","حتماً ","حتما ","بهم اطلاع بده","خیلی ممنون","ممنون","خواهش می‌کنم","خسته نباشی","وقت بخیر","صبح بخیر","شب بخیر","در مورد ","برای ","می‌خواستم ","میخوام ","می‌خوام ","میتونی ","می‌تونی ","میشه ","می‌شه ","نمیدونم ","نمی‌دونم ","میدونم ","می‌دونم ","درسته","باشه","انجام بده","پیام بده","تماس بگیر","بعداً ","الان ","هنوز ","رسیدی ","رسیدم","خونه ","خانه ","محل کار","جلسه ","کار ","دوست ","مهمان ","خرید ","آدرس ","شماره ","تلفن ","اینترنت ","ارسال ","دریافت ","اطلاعات ","مشکل ","ممنونم","متشکرم","ببخشید","لطف داری","خدانگهدار","خداحافظ","ان‌شاءالله","انشاالله","به موقع","هر وقت ","هر موقع ","وقتی ","ممکنه ","امکان ","باید ","نباید ","حتی ","فقط ","همین ","همون ","اون ","این ","برای اینکه ","به خاطر ","در حال ","در صورت ","اگرچه ","استفاده ","می‌کنم","می‌کنی","می‌کنه","می‌شود","می‌باشد","می‌تونم","نمی‌تونم","نمی‌خوام","نیستم","هستم","هستیم","هستند","هست","نیست","بود","باشید","باشم","شده","شدن","کردن","کردم","کردی","کنم","کنی","کنید","کنه","گفتم","گفتی","گفت","بریم","بیام","بیا","برم","برو","بده","بدم","بدیم","دارم","داری","داره","داریم","ندارم","نداری","نداره","بسیار ","زیاد ","کمتر ","بیشتر ","خوب ","بهتر ","عالی ","بله","خیر","نه","آره","چرا ","چطور ","چقدر ","چند ","کجا ","چه ","همه ","خیلی ","یک ","دو ","سه ","چهار ","پنج ","شش ","هفت ","هشت ","نه ","ده ","من ","تو ","شما ","ما ","آنها ","ایشون ","که ","و ","یا ","از ","به ","در ","با ","تا ","رو ","را ","هم ","بر ","می‌","نمی‌","های ","ترین ","هایی ","ها","ات ","است ","است","، ","؟ ",". ","می ","نمی ","میشه","میخوام","کرده ","خواهد ","خواستم ","میدونی","چیزی ","زمان ","میتونم","میتونی","امروز صبح","فردا شب","عزیزم","سلام عزیزم","دوستت دارم","بهت ","ازت ","برات ","بهم ","گوشی ","منتظر ","دوباره ","امتحان ","بفرست","بفرستم","رسید","رسیدن","نمیاد","میاد","پیام ","لینک ","قیمت ","خریداری ","مربوط به ","توی ","داخل ","بیرون ","چون ","ولی ","اما ","صبح ","شب ","دقیقه ","ساعت چند","از اینجا ","اونجا ","اینجا ","همیشه ","هیچ ","مهم ","لازم ","درست ","حالا ","اصلا ","واقعاً ","واقعی ","مرسی","مرسی عزیزم","باشه حتما","اوکی","اوکی ","سلام وقت بخیر","صبح به خیر","شب به خیر","در خدمت ","با تشکر","موفق باشید","موفق باشی","خوشحال ","عالیه","میتونید","میشه که ","لطفا به من ","خوبی","بریم ","بیای ","بیام ","یه ","یه کم ","دیگه ","الکی ","خودم ","خودت ","خودش ","خودمون ","نظر ","فکر ","فکر کنم ","به نظرم ","احتمالا ","حتما میام","تا بعد","بعد از ","قبلش ","بعدش ","نشده","نمیشه","نشد","کامل ","توضیح ","بررسی ","نتیجه ","سوال ","پاسخ ","مقدار ","تعداد ","سفارش ","فروش ","پرداخت ","مدرسه ","دانشگاه ","خیابان ","تهران ","ایران ","شرکت ","مهندس ","پروژه ","میزان ","ممنون از ","لطف کنید ","لطفاً به ","با سلام و احترام","با احترام","در صورت نیاز","هر وقت رسیدی","زنگ بزن","زنگ بزنم","زنگ بزنید","تماس بگیرم","دسترسی ","رمز ","نام کاربری ","رمز عبور ","نسخه ","نصب ","فعال ","غیرفعال ","تنظیمات ","اتصال ","متصل ","شبکه ","سرور ","حساب ","کاربر ","کلید ","ورود ","خروج ","فایل ","متن ","امکانش هست","به زودی","نگران نباش","خوب هستم","چطوری","چه خبر","سالم باشی","به سلامت","مواظب خودت باش","دستت درد نکنه",
      " the ","the "," and ","and ","ing","tion"," to "," of "," in "," a "," is "," it "," you "," that "," for "," with "," on "," as "," at "," be "," are "," was "," have "," has "," from "," by "," not "," will "," can "," could "," would "," should "," this "," there "," their "," about "," your "," our "," they "," them "," we "," he "," she "," I "," me "," my "," if "," when "," what "," where "," how "," why "," please ","Please ","Hello ","hello ","Hello, ","Hi ","Hi, ","Good morning","Good night","Thank you","thanks","Thank you for ","I hope ","I will ","I am ","I'm ","I have ","I don't ","I think ","I need ","I want ","let me know","Let me know","as soon as possible","see you","See you","tomorrow ","today ","tonight ","morning ","evening ","meeting ","office ","message ","send ","receive ","information ","before ","after ","because ","around ","time ","work ","home ","call ","phone ","number ","address ","password ","username ","account ","server ","network ","connection ","internet ","update ","install ","configuration ","available ","important ","different ","already ","again ","still ","really ","very ","more ","less ","just ","only ","something ","everything ","nothing ","everyone ","through ","without ","under ","over ","between ","during ","another ","first ","last ","next ","new ","good ","great ","best ","right ","wrong ","okay ","OK ","sorry ","Sorry ","welcome ","regards", "tion ","ment ","ness ","able ","ing ","ed ","ly ","er ","es ","re ","un","pre","pro","con","com","inter","trans","dis","tion","ment","ness","able","ally","tional","ation","ough","ould","ight","ther","here","there","these","those","with","from","this","that","have","will","about","which","their","would","could","should","what","when","where","your","please","thanks","message","tomorrow","today","meeting","contact","number","server","network","password","configuration","connection","information","available","working","update","install","receive","send","hello","world",
      "https://","http://","www.","vless://","vmess://","trojan://","ss://","socks5://","socks://","anytls://","wireguard://","http://","https://","?encryption=","&encryption=","?security=","&security=","?type=","&type=","&host=","&path=","&sni=","&fp=","=none","=tls","=ws","=tcp","=grpc","=chrome","=firefox","=reality","=true","=false","&allowInsecure=","&flow=","&alpn=","&pbk=","&sid=","&spx=","&serviceName=","/subscribe","/subscription","/sub","/websocket",".com",".org",".net",".ir",".io",".de",".co",".edu",".html",".json",".txt","/api/","/v1/","/v2/","?token=","&token=","?key=","&key=","?id=","&id=","?name=","&name=","application/json","true","false","null","\r\n","\n","%20","%2F","%3A","%3D","%26","%2B","%40","example.com","example.org","localhost","127.0.0.1","192.168.","10.0.0.","username=","password=","token=","address=","port=","host=","path=","type=","security=","encryption=","name=","protocol=","server=","sni=","fp=","https","http","application","Content-Type","Authorization","Bearer ","\":\"","\",\"","\": ","\":","\",\n","\"id\"","\"name\"","\"server\"","\"port\"","\"address\"","\"type\"","\"host\"","\"path\"","\"password\"","\"username\"","\"token\"","\"enabled\"","\"version\"","\"config\""
    };
    // 0..127 ASCII, 128..223 common Unicode and phrases, 224..239 two-byte dictionary,
    // 240 literal UTF-8 bytes, 241/242 hex runs, 243/244 base64 runs, 245 packed printable ASCII.
    private static final byte[][] D;
    private static final Node ROOT=new Node();
    private static class Node{HashMap<Integer,Node> edges=new HashMap<>(); int id=-1;}
    static {
        LinkedHashSet<String> words=new LinkedHashSet<>();
        for(int i=0;i<FA.length();i++)words.add(FA.substring(i,i+1));
        words.addAll(Arrays.asList(P));
        D=new byte[words.size()][]; int j=0;
        for(String word:words){byte[] b=word.getBytes(StandardCharsets.UTF_8);D[j]=b;Node p=ROOT;for(byte x:b)p=p.edges.computeIfAbsent(x&255,z->new Node());p.id=j++;}
        if(D.length>4192)throw new AssertionError("dictionary size");
    }
    private static final String HEX="0123456789abcdef", HEXU="0123456789ABCDEF", B64="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/", B64U="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    private static final String PRINT=" !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~";
    private static final String ALNUM="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    private static final String[] ALPH={HEX,HEXU,B64,B64U,PRINT,ALNUM};
    private static final int[] BITS={4,4,6,6,7,6};
    private static final int[][] ALPH_MAP=new int[ALPH.length][128];
    static {for(int k=0;k<ALPH.length;k++){Arrays.fill(ALPH_MAP[k],-1);for(int i=0;i<ALPH[k].length();i++)ALPH_MAP[k][ALPH[k].charAt(i)]=i;}}

    private static int ipv4(byte[] raw,int i,byte[] dst){int n=raw.length,p=i;for(int k=0;k<4;k++){int st=p,v=0;while(p<n&&raw[p]>='0'&&raw[p]<='9'&&p-st<3){v=v*10+raw[p++]-'0';}if(p==st||v>255||(p-st>1&&raw[st]=='0')||(p<n&&raw[p]>='0'&&raw[p]<='9'))return 0;if(dst!=null)dst[k]=(byte)v;if(k<3){if(p>=n||raw[p++]!='.')return 0;}}return p-i;}
    private static boolean uuid(byte[] raw,int i){if(raw.length-i<36)return false;for(int j=0;j<36;j++){char c=(char)(raw[i+j]&255);if(j==8||j==13||j==18||j==23){if(c!='-')return false;}else if(HEX.indexOf(c)<0)return false;}return true;}
    private static int bytes(int n,int bits){return (n*bits+7)/8;}
    static byte[] encode(byte[] raw){
        int n=raw.length;int[] cost=new int[n+1],len=new int[n],op=new int[n],run=new int[5];
        for(int i=n-1;i>=0;i--){if((i&1023)==0&&Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();int v=raw[i]&255;int best=Integer.MAX_VALUE,bl=1,bo=240;
            if(v<128){best=1+cost[i+1];bo=v;}
            // Every literal run length through 255; minimizes token overhead globally.
            for(int l=1;l<=Math.min(255,n-i);l++){int c=2+l+cost[i+l];if(c<best){best=c;bl=l;bo=240;}}
            Node p=ROOT; for(int j=i;j<n;j++){p=p.edges.get(raw[j]&255);if(p==null)break;if(p.id>=0){int c=(p.id<96?1:2)+cost[j+1];if(c<best){best=c;bl=j-i+1;bo=1000+p.id;}}}
            for(int k=0;k<run.length;k++){run[k]=v<128&&ALPH_MAP[k][v]>=0?Math.min(255,run[k]+1):0;int bit=BITS[k];for(int l=5;l<=run[k];l++){int c=2+bytes(l,bit)+cost[i+l];if(c<best){best=c;bl=l;bo=241+k;}}}
            int ip=ipv4(raw,i,null);if(ip>0&&5+cost[i+ip]<best){best=5+cost[i+ip];bl=ip;bo=247;}
            if(uuid(raw,i)&&17+cost[i+36]<best){best=17+cost[i+36];bl=36;bo=248;}
            cost[i]=best;len[i]=bl;op[i]=bo;
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream(cost[0]);
        for(int i=0;i<n;){int o=op[i],l=len[i];if(o<128)out.write(o);else if(o>=1000){int id=o-1000;if(id<96)out.write(128+id);else{int z=id-96;out.write(224+(z>>>8));out.write(z&255);}}else if(o==240){out.write(o);out.write(l);out.write(raw,i,l);}else if(o==247){out.write(o);byte[] addr=new byte[4];ipv4(raw,i,addr);out.write(addr,0,4);}else if(o==248){out.write(o);int h=-1;for(int j=0;j<36;j++){int z=HEX.indexOf((char)raw[i+j]);if(z<0)continue;if(h<0)h=z;else{out.write(h*16+z);h=-1;}}}else{out.write(o);out.write(l);int[] a=ALPH_MAP[o-241];int bit=BITS[o-241],buf=0,bc=0;for(int j=0;j<l;j++){buf=(buf<<bit)|a[raw[i+j]&255];bc+=bit;while(bc>=8){bc-=8;out.write((buf>>>bc)&255);}}if(bc>0)out.write((buf<<(8-bc))&255);}i+=l;}
        return out.toByteArray();
    }
    static byte[] decode(byte[] stream){ByteArrayOutputStream out=new ByteArrayOutputStream();int i=0;
        while(i<stream.length){int t=stream[i++]&255; if(t<128){out.write(t);}else if(t<240){int id=t<224?t-128:96+((t-224)<<8)+read(stream,i++);if(id>=D.length)bad();byte[] b=D[id];out.write(b,0,b.length);}else if(t==240){int l=read(stream,i++);if(l==0||l>stream.length-i)bad();out.write(stream,i,l);i+=l;}else if(t<=246){int k=t-241,l=read(stream,i++),bit=BITS[k],n=bytes(l,bit);if(l==0||n>stream.length-i)bad();int buf=0,bc=0,done=0;for(int j=0;j<n;j++){buf=(buf<<8)|(stream[i++]&255);bc+=8;while(bc>=bit&&done<l){bc-=bit;int a=(buf>>>bc)&((1<<bit)-1);if(a>=ALPH[k].length())bad();out.write(ALPH[k].charAt(a));done++;}}if(done!=l||(buf&((1<<bc)-1))!=0)bad();}else if(t==247){for(int k=0;k<4;k++){if(k>0)out.write('.');byte[] p=Integer.toString(read(stream,i++)).getBytes(StandardCharsets.US_ASCII);out.write(p,0,p.length);}}else if(t==248){for(int j=0;j<16;j++){if(j==4||j==6||j==8||j==10)out.write('-');int v=read(stream,i++);out.write(HEX.charAt(v>>>4));out.write(HEX.charAt(v&15));}}else bad();if(out.size()>Codec.MAX_BYTES)bad();}
        return out.toByteArray();
    }
    static byte[][] wordTokens(){return D;}
    static byte[] dictionary(){ByteArrayOutputStream o=new ByteArrayOutputStream();for(byte[] b:D)o.write(b,0,b.length);byte[] a=o.toByteArray();return Arrays.copyOfRange(a,Math.max(0,a.length-32768),a.length);}
    private static int read(byte[] b,int i){if(i>=b.length)bad();return b[i]&255;}
    private static void bad(){throw new IllegalArgumentException("Invalid compact stream");}
}

/** Frozen v3.1 token dictionaries. Exact byte matching; no normalization. */
final class WordText {
    private static final String FA="من تو ما شما اون این که و از به در با تا رو را هم برای اگه اگر نه بله خیلی یه یک دو سه چی چه چرا کی کجا چطور الان امروز فردا دیروز دیشب امشب بعد قبل باید نباید میشه میشه؟ باشه هست نیست بود شدن شده کردم کردی کردیم کردن کنه کنم کنی کنید بکن بگو بده بیا برو برم بریم بیام دارم داری داره داریم نمیدونم میدونم میخوام میخوای میتونی میتونم خوب خوبی بهتر عالی ممنون مرسی سلام خداحافظ لطفا فقط هنوز دیگه همین همون همه هیچ وقت وقتی ساعت روز شب صبح ظهر کار خونه خانه دفتر اداره خبر پیام تماس گوشی اینترنت ماشین راه ترافیک خیابون شهر خرید پول بانک حساب شماره آدرس فایل برنامه مشکل درست اشتباه جواب رسیدم رسیدی رسیدن منتظر جدید قدیمی دوباره نزدیک دور زود دیر زیاد کم بیشتر کمتر دوست خانواده بچه جلسه گزارش اطلاعات درخواست ارسال دریافت بررسی انجام امکان استفاده مورد نیاز نتیجه تغییر اعلام صورت زمان محل مربوطه بخش جهت توسط شامل مشخصات شرایط نظر دلیل سیستم اتصال شبکه تنظیمات نسخه دریافت پرداخت تاریخ مبلغ فرد افراد کتاب غذا ناهار شام هوا بارون خواب مدرسه دانشگاه تعطیل باز بسته پیدا بگیر گرفتم گرفتن رفت رفتم رفتن میرم میاد اومدم اومد میان میگم گفتن گفت میگه نمیخوام نمی‌خوام نمی‌دونم می‌دونم می‌خوام می‌تونی می‌کنم می‌کنه می‌شود می‌باشد می‌خوای نمی‌تونم می‌تونم می‌روم می‌رسم می‌رسه می‌فرستم می‌گیرم می‌گیری می‌گم نمیشه نمیتونم میتونه می‌کنید نمی‌کنم میشه؟ میاد؟ باشه؟ عزیزم جان ممنونم ببخشید تشکر حتما حتماً لطفاً اطلاع لطف خوبی خوش خوشحال حال حالت امکان‌پذیر مسئول شرکت سازمان مردم ایران کشور دستگاه محصول خدمات برنامه‌ریزی پروژه اطلاعاتی تست آزمایش پیامک رمز متن فشرده انتخاب کپی ذخیره";
    private static final String EN="the to a and I you it is in of for that on with this my your we are be have can not at was will do if as but me so just he she they from by or an all get up out about what when where how there then now no yes thanks please could would should want need know think good time today tomorrow yesterday morning night later here back home work go going come coming see call text message send sent got let tell make take give look like love much more very really some any one two first next last again still only right well sorry hope fine great okay ok hey hello hi bye sure something anything everything everyone someone because before after until while around over under into off down away through too also even never always maybe soon little long new old better best keep help check wait meet find found pick leave left read use used using try tried open close start stop end done ready busy free available phone number email address file link account password name user date payment amount order delivery problem issue error request response data server system service settings network connection update version access information report team meeting office school family friend dinner lunch weekend weather working running looking wanted going don't can't won't isn't I'm you're we're they're it's that's I'll you'll I've you've let's didn't doesn't couldn't wouldn't haven't hasn't wasn't weren't";
    private static final String PERSIAN="ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهیآأؤئءةيكةۀ‌۰۱۲۳۴۵۶۷۸۹،؛؟«»ًَُِّٔـ٫٬…–—";
    private static final int SHORT=240, ESC=255;
    private static final class Node { final Map<Integer,Node> edges=new HashMap<>(); int id=-1; }
    private static final class Dict {
        final byte[][] tokens;final Node root=new Node();
        Dict(boolean fa){
            LinkedHashSet<String> words=new LinkedHashSet<>();
            // Common alphabet and common whole words (including a following space).
            words.add(" ");words.add("\n");words.add("\r\n");words.add("\t");
            if(fa)for(int i=0;i<PERSIAN.length();i++)words.add(PERSIAN.substring(i,i+1));
            String[] common=(fa?FA:EN).split(" ");
            for(int i=0;i<Math.min(70,common.length);i++){words.add(common[i]+" ");words.add(common[i]);}
            for(int c=33;c<=126;c++)words.add(String.valueOf((char)c));
            for(String w:common){words.add(w+" ");words.add(w);}
            for(int i=0;i<PERSIAN.length();i++)words.add(PERSIAN.substring(i,i+1));
            for(byte[] b:Compact.wordTokens())words.add(new String(b,StandardCharsets.UTF_8));
            tokens=new byte[words.size()][];int id=0;
            for(String word:words){byte[] b=word.getBytes(StandardCharsets.UTF_8);tokens[id]=b;Node p=root;for(byte x:b)p=p.edges.computeIfAbsent(x&255,z->new Node());p.id=id++;}
            if(id>SHORT+15*256)throw new IllegalStateException("Word dictionary overflow");
        }
    }
    private static class Dictionaries { static final Dict FA=new Dict(true),EN=new Dict(false); }
    private static Dict dict(boolean fa){return fa?Dictionaries.FA:Dictionaries.EN;}
    static byte[] encode(byte[] raw,boolean fa){
        Dict d=dict(fa);int n=raw.length;int[] cost=new int[n+1],len=new int[n],op=new int[n];
        for(int i=n-1;i>=0;i--){if((i&1023)==0&&Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();int best=Integer.MAX_VALUE,bl=1,bo=-1;
            for(int l=1;l<=Math.min(255,n-i);l++){int c=2+l+cost[i+l];if(c<best){best=c;bl=l;bo=-1;}}
            Node p=d.root;for(int j=i;j<n;j++){p=p.edges.get(raw[j]&255);if(p==null)break;if(p.id>=0){int c=(p.id<SHORT?1:2)+cost[j+1];if(c<=best){best=c;bl=j-i+1;bo=p.id;}}}
            cost[i]=best;len[i]=bl;op[i]=bo;
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream(cost[0]);
        for(int i=0;i<n;){int o=op[i],l=len[i];if(o<0){out.write(ESC);out.write(l);out.write(raw,i,l);}else if(o<SHORT)out.write(o);else{int v=o-SHORT;out.write(SHORT+(v>>>8));out.write(v&255);}i+=l;}
        return out.toByteArray();
    }
    static byte[] decode(byte[] input,boolean fa){
        Dict d=dict(fa);ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(int i=0;i<input.length;){int t=input[i++]&255;
            if(t==ESC){if(i>=input.length)bad();int n=input[i++]&255;if(n==0||n>input.length-i||out.size()+n>Codec.MAX_BYTES)bad();out.write(input,i,n);i+=n;}
            else {int id=t;if(t>=SHORT){if(i>=input.length)bad();id=SHORT+((t-SHORT)<<8)+(input[i++]&255);}if(id>=d.tokens.length)bad();byte[] b=d.tokens[id];if(out.size()+b.length>Codec.MAX_BYTES)bad();out.write(b,0,b.length);}
        }return out.toByteArray();
    }
    private static void bad(){throw new IllegalArgumentException("Invalid word token stream");}
}
