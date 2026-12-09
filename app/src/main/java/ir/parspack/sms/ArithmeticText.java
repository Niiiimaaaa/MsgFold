package ir.parspack.sms;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Deterministic adaptive order-1 arithmetic coder. Priors come from the frozen built-in vocabulary, not a downloaded model. */
final class ArithmeticText {
    private static final long TOP=0xffffffffL, HALF=0x80000000L, Q1=0x40000000L, Q3=0xc0000000L;
    private static final int[][] PRIOR=prior(false);
    private static class MappedPrior { static final int[][] VALUE=prior(true); }
    private static int[][] prior(boolean mapped){int[][] a=new int[257][256];for(int[] f:a)Arrays.fill(f,1);byte[] d=Compact.dictionary();if(mapped)d=Codec.map(d);int prev=256;for(byte b:d){int v=b&255;a[prev][v]+=8;prev=v;}return a;}
    private static class Model{int[] f,t=new int[257];int total;Model(int[] p){f=p.clone();for(int i=0;i<256;i++){int v=f[i];total+=v;for(int j=i+1;j<=256;j+=j&-j)t[j]+=v;}}int sum(int i){int z=0;for(;i>0;i-=i&-i)z+=t[i];return z;}int find(int x){int i=0;for(int bit=256;bit>0;bit>>>=1){int n=i+bit;if(n<=256&&t[n]<=x){x-=t[n];i=n;}}if(i>=256)throw new IllegalArgumentException("Arithmetic symbol");return i;}void add(int s){f[s]+=4;total+=4;for(int i=s+1;i<=256;i+=i&-i)t[i]+=4;if(total>=30000){Arrays.fill(t,0);total=0;for(int i=0;i<256;i++){f[i]=(f[i]+1)/2;total+=f[i];for(int j=i+1;j<=256;j+=j&-j)t[j]+=f[i];}}}}
    private static Model get(Model[] m,int p,boolean mapped){if(m[p]==null)m[p]=new Model((mapped?MappedPrior.VALUE:PRIOR)[p]);return m[p];}
    private static class Bits{ByteArrayOutputStream o=new ByteArrayOutputStream();int b,n;void put(int v){b=(b<<1)|v;if(++n==8){o.write(b);n=0;}}byte[] finish(){if(n>0)o.write(b<<(8-n));return o.toByteArray();}}
    static byte[] encode(byte[] a){return encode(a,false);}
    static byte[] encode(byte[] a,boolean mapped){ByteArrayOutputStream out=new ByteArrayOutputStream();int len=a.length;while(len>=128){out.write((len&127)|128);len>>>=7;}out.write(len);Bits bits=new Bits();long lo=0,hi=TOP;int pending=0,p=256;Model[] models=new Model[257];int checked=0;for(byte b:a){if((checked++&1023)==0&&Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();int s=b&255;Model m=get(models,p,mapped);long r=hi-lo+1;hi=lo+r*m.sum(s+1)/m.total-1;lo+=r*m.sum(s)/m.total;while(true){int bit;if(hi<HALF)bit=0;else if(lo>=HALF){bit=1;lo-=HALF;hi-=HALF;}else if(lo>=Q1&&hi<Q3){pending++;lo-=Q1;hi-=Q1;lo<<=1;hi=(hi<<1)|1;continue;}else break;bits.put(bit);while(pending>0){bits.put(1-bit);pending--;}lo<<=1;hi=(hi<<1)|1;}m.add(s);p=s;}pending++;int bit=lo<Q1?0:1;bits.put(bit);while(pending-->0)bits.put(1-bit);byte[] body=bits.finish();out.write(body,0,body.length);return out.toByteArray();}
    static byte[] decode(byte[] a){return decode(a,false);}
    static byte[] decode(byte[] a,boolean mapped){int i=0,len=0,shift=0;while(true){if(i>=a.length||shift>14)throw new IllegalArgumentException("Arithmetic length");int b=a[i++]&255;len|=(b&127)<<shift;if((b&128)==0)break;shift+=7;}if(len>Codec.MAX_BYTES||i>=a.length)throw new IllegalArgumentException("Arithmetic length");int[] pos={i*8};long lo=0,hi=TOP,v=0;for(int j=0;j<32;j++)v=(v<<1)|bit(a,pos);byte[] out=new byte[len];Model[] models=new Model[257];int p=256;for(int j=0;j<len;j++){Model m=get(models,p,mapped);long r=hi-lo+1;int value=(int)(((v-lo+1)*m.total-1)/r);if(value<0||value>=m.total)throw new IllegalArgumentException("Arithmetic range");int s=m.find(value);out[j]=(byte)s;hi=lo+r*m.sum(s+1)/m.total-1;lo+=r*m.sum(s)/m.total;while(true){if(hi<HALF){}else if(lo>=HALF){lo-=HALF;hi-=HALF;v-=HALF;}else if(lo>=Q1&&hi<Q3){lo-=Q1;hi-=Q1;v-=Q1;}else break;lo<<=1;hi=(hi<<1)|1;v=(v<<1)|bit(a,pos);}m.add(s);p=s;}if(!Arrays.equals(a,encode(out,mapped)))throw new IllegalArgumentException("Invalid or noncanonical arithmetic stream");return out;}
    private static int bit(byte[] a,int[] p){int i=p[0]++;if(i>=a.length*8)return 0;return(a[i/8]>>>(7-i%8))&1;}
}

/** Frozen, deterministic PPM-style backoff model with exclusion and integer arithmetic coding.
 * Priors use built-in vocabulary and synthetic generic sentences, not private messages or an LLM.
 * Wire model must never change without assigning a new codec ID. */
final class PpmText {
    static final int LIMIT=8192;
    private static final long TOP=0xffffffffL, HALF=0x80000000L, Q1=0x40000000L, Q3=0xc0000000L;
    // Original, synthetic training material. Kept separate from the benchmark fixtures.
    private static final String TRAIN =
        "سلام عزیزم، حالت بهتر شده؟ امروز چه خبر؟ اگر کاری داشتی به من بگو. فردا میام پیشت. " +
        "خوبم مرسی، شما چطورین؟ بچه‌ها خوبن؟ دیروز دیدمشون. الان دارم میرم بیرون، بعداً زنگ میزنم. " +
        "اگه فرصت داری بیا یه چایی بخوریم. نمیدونم کی برمیگردم ولی سعی میکنم زود برسم. نگران نباش. " +
        "امروز خیلی شلوغ بود. صبح که بیدار شدم هوا سرد بود. یکم دیر کردم. ماشین رو گذاشتم خونه و پیاده رفتم. " +
        "من هنوز ناهار نخوردم. چیزی لازم نداری از فروشگاه بگیرم؟ یه مقدار نون و شیر بخر لطفا. " +
        "این عکس رو دیدی؟ خیلی قشنگ شده. دستت درد نکنه. خوش گذشت؟ امیدوارم همیشه خوشحال باشی. " +
        "چرا جواب ندادی؟ گوشیم خاموش بود، ببخشید. الان پیام تو رو دیدم. باشه پس تا بعد. " +
        "فکر میکنم بهتر باشه اول باهاش صحبت کنیم. قرار بود امروز تموم بشه ولی هنوز خبر ندارم. " +
        "میشه شماره‌شو برام بفرستی؟ یه سوال دارم. لطفاً جوابشو برام بنویس. اون فایل قبلی رو پیدا نکردم. " +
        "دیگه لازم نیست بیای، خودم انجام میدم. هر کاری تونستی بکن، عجله نکن. رسیدی خونه یه پیام بده. " +
        "ممنون که یادم بودی. خیلی لطف کردی. دلم برات تنگ شده. شب خوبی داشته باشی. " +
        "به اطلاع می‌رساند درخواست شما دریافت شده است. در صورت وجود هرگونه پرسش با واحد مربوطه تماس حاصل فرمایید. " +
        "بر اساس اطلاعات موجود، نتایج بررسی پس از تکمیل مراحل اعلام خواهد شد. از توجه و همراهی شما سپاسگزاریم. " +
        "امکان استفاده از خدمات در تمامی روزهای هفته فراهم است. لطفاً پیش از مراجعه زمان مناسب را تعیین کنید. " +
        "با توجه به شرایط فعلی، لازم است موارد زیر مورد بررسی قرار گیرد. اطلاعات بیشتر متعاقباً ارائه خواهد شد. " +
        "در این مرحله تنظیمات را ذخیره کنید و سپس دوباره اتصال را بررسی کنید. اگر مشکلی وجود داشت نتیجه را اعلام کنید. " +
        "Hello! How are things going? I just got back and wanted to ask if you have any plans for the weekend. " +
        "Can you give me a call when you have a minute? No worries if you are busy. I'll be here for a while. " +
        "Thanks for helping me out yesterday. Everything went well and we had a really nice time together. " +
        "I'm on my way now. I might be a little late because the roads are busy. I'll text you when I get there. " +
        "Could you check that the settings are correct? The file is ready. Make a copy before changing anything. " +
        "Please confirm that you received the information. We can arrange another time if that is more convenient. " +
        "It is important to keep the original version of the data. The application works without an internet connection. " +
        "Here are the changes we made. Let us discuss any remaining questions and make a decision together. " +
        "The service will be available again after maintenance. Check your account and try signing in again later. " +
        "A user can select the output format, enter a password and copy the result. The input must be recovered exactly. " +
        "https://example.invalid/path?name=test&format=json {\"status\":\"ok\",\"count\":12,\"data\":[]} " +
        "0123456789 ۰۱۲۳۴۵۶۷۸۹ ABCDEFGHIJKLMNOPQRSTUVWXYZ abcdefghijklmnopqrstuvwxyz\n";
    private static final class Node {
        final int[] f=new int[256]; int total;
        Node(){}
        Node(Node n){System.arraycopy(n.f,0,f,0,256);total=n.total;}
        void add(int s){if(total>=12000){total=0;for(int i=0;i<256;i++){f[i]=(f[i]+1)>>>1;total+=f[i];}}f[s]++;total++;}
    }
    private static int context(int hist,int seen,int order){int mask=(1<<(8*order))-1;return (order<<24)|(hist&mask);}
    private static final class Model {
        final Map<Integer,Node> prior; final Map<Integer,Node> local=new HashMap<>();
        final int maxOrder; int hist,seen;
        Model(Map<Integer,Node> prior,int maxOrder){this.prior=prior;this.maxOrder=maxOrder;}
        Node get(int order){int key=context(hist,seen,order);Node n=local.get(key);return n!=null?n:prior.get(key);}
        void update(int symbol){for(int o=0;o<=Math.min(maxOrder,seen);o++){int key=context(hist,seen,o);Node n=local.get(key);if(n==null){Node p=prior.get(key);n=p==null?new Node():new Node(p);local.put(key,n);}n.add(symbol);}hist=(hist<<8)|symbol;seen++;}
    }
    private static Map<Integer,Node> train(byte[] data){Model m=new Model(java.util.Collections.emptyMap(),3);for(byte b:data)m.update(b&255);return m.local;}
    private static class Priors {
        static final byte[] CORPUS=(TRAIN+"\n"+new String(Compact.dictionary(),StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
        static final Map<Integer,Node> MAPPED=train(Codec.map(CORPUS));
        static final Map<Integer,Node> COMPACT=train(Compact.encode(CORPUS));
    }
    // Frozen original synthetic training samples for codec IDs 24–27. No user messages.
    private static final String FA2 = String.join("\n",
        "سلام رفیق خوبی؟ امروز حالت چطوره؟ دیگه بهتر شدی؟ دیشب خوب خوابیدی؟",
        "صبح زود بیدار شدم ولی هنوز از تخت بلند نشدم. میخوام یه کم دیگه استراحت کنم.",
        "اگه میای اینجا بهم بگو که خودمو برسونم. تا چند دقیقه دیگه راه میفتم.",
        "قرارمون سر جاشه؟ یا باید یه وقت دیگه هماهنگ کنیم؟ هر جور راحتی همون کارو میکنیم.",
        "من الان نمیتونم حرف بزنم. بعد که رسیدم یه زنگ بهت میزنم. گوشیت روشن باشه.",
        "خیلی خوشحال شدم که بالاخره تونستیم همدیگه رو ببینیم. امیدوارم دوباره تکرار بشه.",
        "بهش گفتم که امروز دستم بنده و نمیرسم کارشو انجام بدم. گفت مشکلی نیست.",
        "اگه چیزی خواستی بگو برات بیارم. دارم میرم سمت بازار، تا عصر برمیگردم.",
        "از دیروز دنبال اون کاغذ میگردم اما هیچ جا پیداش نکردم. تو ندیدیش؟",
        "حواست باشه وقتی از خونه رفتی بیرون در رو قفل کنی و کلیدتو برداری.",
        "این چند روز سرم خیلی شلوغه. از صبح تا شب درگیر کارای عقب افتاده ام.",
        "فردا اگه هوا خوب بود بریم یه دوری بزنیم. دلم میخواد یه کم از شهر دور بشم.",
        "مرسی از اینکه خبرم کردی. نمیدونستم همچین اتفاقی افتاده. خیلی ناراحت شدم.",
        "من فکر میکردم همه چیز آماده است. حالا باید دوباره از اول شروع کنیم.",
        "پول رو برات واریز کردم، ببین به حسابت اومده یا نه. رسیدشم نگه داشتم.",
        "این هفته وقت دکتر دارم. اگه تموم شد میام دنبالت که با هم برگردیم.",
        "گوشیم شارژ نداره. اگه جواب ندادم بدون باتریش تموم شده. به محض رسیدن خبر میدم.",
        "غذا حاضره، تا سرد نشده بیاین بخوریم. بعدش باید ظرفا رو جمع کنیم.",
        "از بس امروز کار داشتم یادم رفت صبحونه بخورم. الان یه چیزی میخورم.",
        "ببین این چیزی که میگی با چیزی که قبلا گفتی فرق داره. بهتره دقیق بررسیش کنیم.",
        "لطفا فایل جدید را بررسی کنید و در صورت تایید پاسخ خود را اعلام نمایید.",
        "با سلام و احترام، پیرو تماس قبلی، مدارک مورد نیاز به پیوست ارسال می‌گردد.",
        "نتیجه نهایی پس از انجام بررسی‌های لازم در اختیار متقاضیان قرار خواهد گرفت.",
        "به دلیل تغییر شرایط، زمان برگزاری جلسه متعاقبا به اطلاع اعضا خواهد رسید.",
        "از همکاری شما در اجرای این طرح صمیمانه قدردانی می‌کنیم.",
        "برای کسب اطلاعات تکمیلی به بخش راهنمای سامانه مراجعه فرمایید.",
        "دسترسی به حساب کاربری با استفاده از نام کاربری و گذرواژه امکان‌پذیر است.",
        "در حال حاضر امکان ثبت درخواست جدید وجود ندارد. لطفا در زمان دیگری تلاش کنید.",
        "پیشنهاد می‌شود قبل از شروع عملیات از صحت اطلاعات اطمینان حاصل شود.",
        "مسئول مربوطه موظف است گزارش پیشرفت کار را به صورت دوره‌ای تهیه و ارائه کند.",
        "مبلغ پرداختی، شماره پیگیری، تاریخ و مشخصات دریافت‌کننده را بررسی نمایید.",
        "کارشناس پس از بازدید محل، موارد مشاهده شده را در گزارش خود ثبت خواهد کرد.",
        "نسخه جدید نرم افزار آماده شده و می‌توانید آن را دریافت و نصب کنید.",
        "برای رفع خطای اتصال ابتدا تنظیمات شبکه را بررسی کرده و دوباره امتحان کنید.",
        "اگه برنامه باز نمیشه یه بار ببندش و دوباره اجراش کن. ببین مشکل حل میشه یا نه.",
        "این پیام فقط برای اطلاع رسانی است و نیازی به پاسخ ندارد.",
        "۰۱۲۳۴۵۶۷۸۹ ۱۲:۳۰ ۱۴۰۵/۰۹/۱۱ ، ؛ ؟ ! . - / ( )");
    private static final String EN2 = String.join("\n",
        "Hey, are you free later today? I was wondering if we could catch up after work.",
        "Just wanted to let you know that I am running a bit late. Please don't wait for me.",
        "Could you pick up something for dinner on your way home? We are almost out of food.",
        "Sorry I missed your call. My phone was in my bag and I didn't hear it ring.",
        "That sounds great to me. Let me know when you have worked out the details.",
        "I will be away for a couple of days, but you can send me a message if anything comes up.",
        "Did you get a chance to look at the document I sent you earlier this morning?",
        "We haven't decided yet. I think it would be better to talk about it in person.",
        "The weather is supposed to be nice this weekend. Do you want to go for a walk?",
        "I am so glad you are feeling better. Take care of yourself and get some rest.",
        "Thanks again for everything. I really appreciate your help with all of this.",
        "Please remember to turn off the lights and close the windows before you leave.",
        "I checked the address and it looks like the entrance is on the other side of the building.",
        "There has been a change to the schedule. The meeting will take place at a later time.",
        "Your request has been received and is currently being reviewed by our support team.",
        "If you have any questions about the payment, please contact the relevant department.",
        "Please check the attached document and confirm whether the information is correct.",
        "The latest version is now available. You can download the application and install the update.",
        "Before making changes to the configuration, make sure that you have a working backup.",
        "The connection could not be established. Check the network settings and try again.",
        "A confirmation message will be sent once the operation has completed successfully.",
        "The system is temporarily unavailable due to scheduled maintenance.",
        "This is an automated notification. You do not need to reply to this message.",
        "The following information is required to complete the registration process.",
        "The order has been shipped. You can track its progress using the reference number.",
        "Could you send me the link when you find it? I cannot access the previous one.",
        "I'm not sure what happened, but everything seems to be working normally now.",
        "We can try a different approach if the current solution does not work as expected.",
        "https://example.invalid/ api version status token response request value name id user password time date",
        "0123456789 ABCDEFGHIJKLMNOPQRSTUVWXYZ abcdefghijklmnopqrstuvwxyz");
    private static class NewPriors {
        static final byte[] FA=(FA2+"\n"+TRAIN).getBytes(StandardCharsets.UTF_8);
        static final byte[] EN=(EN2+"\n"+TRAIN).getBytes(StandardCharsets.UTF_8);
        static final Map<Integer,Node> FM=train(Codec.map(FA));
        static final Map<Integer,Node> EM=train(Codec.map(EN));
        static final Map<Integer,Node> FC=train(Compact.encode(FA));
        static final Map<Integer,Node> EC=train(Compact.encode(EN));
        static Map<Integer,Node> get(int profile){switch(profile){case 1:return FM;case 2:return EM;case 3:return FC;case 4:return EC;default:throw new IllegalArgumentException("profile");}}
    }
    private static class Range {
        long lo=0,hi=TOP,value;int pending,pos;final byte[] input;final ByteArrayOutputStream out=new ByteArrayOutputStream();int b,n;
        Range(byte[] input,int pos){this.input=input;this.pos=pos;if(input!=null)for(int j=0;j<32;j++)value=(value<<1)|read();}
        int read(){int i=pos++;return i>=input.length*8?0:(input[i/8]>>>(7-i%8))&1;}
        void bit(int v){b=(b<<1)|v;if(++n==8){out.write(b);n=0;}}
        void emit(int v){bit(v);while(pending>0){bit(v^1);pending--;}}
        int target(int total){long r=hi-lo+1;long x=((value-lo+1)*total-1)/r;if(x<0||x>=total)throw new IllegalArgumentException("PPM range");return(int)x;}
        void interval(int low,int high,int total){if(low<0||low>=high||high>total)throw new IllegalArgumentException("PPM interval");long r=hi-lo+1;hi=lo+r*high/total-1;lo+=r*low/total;while(true){if(hi<HALF){if(input==null)emit(0);}else if(lo>=HALF){if(input==null)emit(1);lo-=HALF;hi-=HALF;if(input!=null)value-=HALF;}else if(lo>=Q1&&hi<Q3){if(input==null)pending++;lo-=Q1;hi-=Q1;if(input!=null)value-=Q1;}else break;lo<<=1;hi=(hi<<1)|1;if(input!=null)value=(value<<1)|read();}}
        byte[] finish(){pending++;emit(lo<Q1?0:1);if(n>0)out.write(b<<(8-n));return out.toByteArray();}
    }
    // PPM-C-style escape: weight number of visible symbols. Unseen symbols back off
    // to shorter contexts with exclusion; final distribution is uniform over unseen bytes.
    private static int symbol(Model m,Range r,int wanted,boolean[] excluded){Arrays.fill(excluded,false);for(int o=Math.min(m.maxOrder,m.seen);o>=0;o--){Node node=m.get(o);if(node==null)continue;int total=0,distinct=0,below=0,freq=0;for(int i=0;i<256;i++)if(!excluded[i]&&node.f[i]>0){int f=node.f[i];total+=f;distinct++;if(i<wanted)below+=f;if(i==wanted)freq=f;}if(distinct==0)continue;int all=total+distinct;if(wanted>=0){if(freq>0){r.interval(below,below+freq,all);return wanted;}r.interval(total,all,all);}else{int t=r.target(all);if(t<total){int cum=0;for(int i=0;i<256;i++)if(!excluded[i]&&node.f[i]>0){int end=cum+node.f[i];if(t<end){r.interval(cum,end,all);return i;}cum=end;}throw new IllegalArgumentException("PPM symbol");}r.interval(total,all,all);}for(int i=0;i<256;i++)if(node.f[i]>0)excluded[i]=true;}
        int count=0,rank=0;for(int i=0;i<256;i++)if(!excluded[i]){if(i<wanted)rank++;count++;}if(count==0)throw new IllegalArgumentException("PPM escape");if(wanted>=0){if(excluded[wanted])throw new IllegalArgumentException("PPM excluded");r.interval(rank,rank+1,count);return wanted;}int rankDecoded=r.target(count),t=rankDecoded;for(int i=0;i<256;i++)if(!excluded[i]&&t--==0){r.interval(rankDecoded,rankDecoded+1,count);return i;}throw new IllegalArgumentException("PPM fallback");}
    static byte[] encode(byte[] data,boolean compact,int order){return encode(data,compact,order,0);}
    static byte[] encode(byte[] data,boolean compact,int order,int profile){if(data.length>LIMIT)throw new IllegalArgumentException("PPM limit");Model m=new Model(profile==0?(compact?Priors.COMPACT:Priors.MAPPED):NewPriors.get(profile),order);Range r=new Range(null,0);boolean[] excluded=new boolean[256];for(byte b:data){int s=b&255;symbol(m,r,s,excluded);m.update(s);}ByteArrayOutputStream out=new ByteArrayOutputStream();int len=data.length;while(len>=128){out.write((len&127)|128);len>>>=7;}out.write(len);byte[] body=r.finish();out.write(body,0,body.length);return out.toByteArray();}
    static byte[] decode(byte[] input,boolean compact,int order){return decode(input,compact,order,0);}
    static byte[] decode(byte[] input,boolean compact,int order,int profile){int i=0,len=0,shift=0;while(true){if(i>=input.length||shift>14)throw new IllegalArgumentException("PPM length");int b=input[i++]&255;len|=(b&127)<<shift;if((b&128)==0)break;shift+=7;}if(len>LIMIT||i>=input.length)throw new IllegalArgumentException("PPM length");Model m=new Model(profile==0?(compact?Priors.COMPACT:Priors.MAPPED):NewPriors.get(profile),order);Range r=new Range(input,i*8);boolean[] excluded=new boolean[256];byte[] out=new byte[len];for(int j=0;j<len;j++){int s=symbol(m,r,-1,excluded);out[j]=(byte)s;m.update(s);}if(!Arrays.equals(input,encode(out,compact,order,profile)))throw new IllegalArgumentException("Invalid or noncanonical PPM stream");return out;}
    // V3: interpolate probabilities instead of paying a discrete PPM escape at each order.
    // The priors are the frozen v2.2 language-specific profiles, not external corpus data.
    private static void mixedDistribution(Model m,int[] f){
        final int scale=16384;
        Arrays.fill(f,scale/256);
        for(int order=0;order<=Math.min(m.maxOrder,m.seen);order++){
            Node n=m.get(order);if(n==null||n.total==0)continue;
            int distinct=0;for(int x:n.f)if(x>0)distinct++;
            int weight=Math.min(248,(256*n.total)/(n.total+2*distinct+4));
            for(int i=0;i<256;i++)f[i]=Math.max(1,(f[i]*(256-weight)+(n.f[i]*scale/n.total)*weight+128)/256);
        }
    }
    static byte[] mixEncode(byte[] data,int profile){return mixEncode(data,NewPriors.get(profile));}
    private static byte[] mixEncode(byte[] data,Map<Integer,Node> prior){
        if(data.length>4096)throw new IllegalArgumentException("Mix limit");
        Model m=new Model(prior,3);Range r=new Range(null,0);int[] f=new int[256];
        for(byte b:data){int s=b&255; mixedDistribution(m,f);int total=0,low=0;for(int i=0;i<256;i++){total+=f[i];if(i<s)low+=f[i];}r.interval(low,low+f[s],total);m.update(s);}
        ByteArrayOutputStream out=new ByteArrayOutputStream();int len=data.length;while(len>=128){out.write((len&127)|128);len>>>=7;}out.write(len);byte[] body=r.finish();out.write(body,0,body.length);return out.toByteArray();
    }
    static byte[] mixDecode(byte[] input,int profile){return mixDecode(input,NewPriors.get(profile));}
    private static byte[] mixDecode(byte[] input,Map<Integer,Node> prior){
        int i=0,len=0,shift=0;while(true){if(i>=input.length||shift>14)throw new IllegalArgumentException("Mix length");int b=input[i++]&255;len|=(b&127)<<shift;if((b&128)==0)break;shift+=7;}
        if(len>4096||i>=input.length)throw new IllegalArgumentException("Mix length");
        Model m=new Model(prior,3);Range r=new Range(input,i*8);int[] f=new int[256];byte[] out=new byte[len];
        for(int j=0;j<len;j++){mixedDistribution(m,f);int total=0;for(int x:f)total+=x;int target=r.target(total),low=0,s=0;while(target>=low+f[s])low+=f[s++];r.interval(low,low+f[s],total);out[j]=(byte)s;m.update(s);}
        if(!Arrays.equals(input,mixEncode(out,prior)))throw new IllegalArgumentException("Invalid or noncanonical mixed stream");return out;
    }

    // v3.1 frozen alternative mixture: Witten-Bell style backoff, with a
    // stronger contextual weight and explicit positive symbol frequencies.
    private static void mixedDistribution31(Model m,int[] f){
        final int scale=16384;
        Arrays.fill(f,scale/256);
        for(int order=0;order<=Math.min(m.maxOrder,m.seen);order++){
            Node n=m.get(order);if(n==null||n.total==0)continue;
            int distinct=0;for(int x:n.f)if(x>0)distinct++;
            int weight=Math.min(252,(256*n.total)/(n.total+distinct+1));
            for(int i=0;i<256;i++)f[i]=Math.max(1,(f[i]*(256-weight)+(n.f[i]*scale/n.total)*weight+128)/256);
        }
    }
    static byte[] mix31Encode(byte[] data,int profile){return mix31Encode(data,NewPriors.get(profile));}
    private static byte[] mix31Encode(byte[] data,Map<Integer,Node> prior){
        if(data.length>4096)throw new IllegalArgumentException("Mix31 limit");
        Model m=new Model(prior,3);Range r=new Range(null,0);int[] f=new int[256];
        for(byte b:data){int s=b&255;mixedDistribution31(m,f);int total=0,low=0;for(int i=0;i<256;i++){total+=f[i];if(i<s)low+=f[i];}r.interval(low,low+f[s],total);m.update(s);}
        ByteArrayOutputStream out=new ByteArrayOutputStream();int len=data.length;while(len>=128){out.write((len&127)|128);len>>>=7;}out.write(len);byte[] body=r.finish();out.write(body,0,body.length);return out.toByteArray();
    }
    static byte[] mix31Decode(byte[] input,int profile){return mix31Decode(input,NewPriors.get(profile));}
    private static byte[] mix31Decode(byte[] input,Map<Integer,Node> prior){
        int i=0,len=0,shift=0;while(true){if(i>=input.length||shift>14)throw new IllegalArgumentException("Mix31 length");int b=input[i++]&255;len|=(b&127)<<shift;if((b&128)==0)break;shift+=7;}
        if(len>4096||i>=input.length)throw new IllegalArgumentException("Mix31 length");
        Model m=new Model(prior,3);Range r=new Range(input,i*8);int[] f=new int[256];byte[] out=new byte[len];
        for(int j=0;j<len;j++){mixedDistribution31(m,f);int total=0;for(int x:f)total+=x;int target=r.target(total),low=0,s=0;while(target>=low+f[s])low+=f[s++];r.interval(low,low+f[s],total);out[j]=(byte)s;m.update(s);}
        if(!Arrays.equals(input,mix31Encode(out,prior)))throw new IllegalArgumentException("Invalid or noncanonical Mix31 stream");return out;
    }

    private static class WordPriors {
        static final Map<Integer,Node> FA=train(WordText.encode(NewPriors.FA,true));
        static final Map<Integer,Node> EN=train(WordText.encode(NewPriors.EN,false));
    }
    static byte[] wordEncode(byte[] data,boolean fa){return mix31Encode(data,fa?WordPriors.FA:WordPriors.EN);}
    static byte[] wordDecode(byte[] data,boolean fa){return mix31Decode(data,fa?WordPriors.FA:WordPriors.EN);}

    /** Offline research only. Never used as a runtime/wire model. Train on separate records. */
    static final class ExternalModel {
        private final Map<Integer,Node> prior;
        private ExternalModel(Map<Integer,Node> prior){this.prior=prior;}
        byte[] encode(byte[] data){return mixEncode(data,prior);}
        byte[] decode(byte[] data){return mixDecode(data,prior);}
        int contexts(){return prior.size();}
        void save(java.io.OutputStream stream)throws java.io.IOException{
            java.io.DataOutputStream out=new java.io.DataOutputStream(stream);out.writeInt(0x4d464d31);out.writeInt(prior.size());
            int[] keys=prior.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
            for(int key:keys){Node n=prior.get(key);out.writeInt(key);int count=0;for(int f:n.f)if(f>0)count++;out.writeShort(count);for(int i=0;i<256;i++)if(n.f[i]>0){out.writeByte(i);out.writeShort(n.f[i]);}}
            out.flush();
        }
    }
    static ExternalModel trainExternal(java.util.List<byte[]> records,int maxContexts){
        if(maxContexts<1||maxContexts>32768)throw new IllegalArgumentException("Context budget");
        long length=0;Map<Integer,Integer> counts=new HashMap<>();
        for(byte[] record:records){length+=record.length;if(length>2_000_000)throw new IllegalArgumentException("Research corpus limit: 2 MB mapped bytes per run");int hist=0,seen=0;for(byte b:record){for(int o=0;o<=Math.min(3,seen);o++)counts.merge(context(hist,seen,o),1,Integer::sum);hist=(hist<<8)|(b&255);seen++;}}
        java.util.List<Integer> keys=new java.util.ArrayList<>(counts.keySet());keys.sort((a,b)->{int cmp=Integer.compare(counts.get(b),counts.get(a));return cmp==0?Integer.compare(a,b):cmp;});Map<Integer,Node> prior=new HashMap<>();
        for(int i=0;i<Math.min(keys.size(),maxContexts);i++)prior.put(keys.get(i),new Node());
        for(byte[] record:records){int hist=0,seen=0;for(byte b:record){for(int o=0;o<=Math.min(3,seen);o++){Node node=prior.get(context(hist,seen,o));if(node!=null)node.add(b&255);}hist=(hist<<8)|(b&255);seen++;}}
        return new ExternalModel(prior);
    }

}
