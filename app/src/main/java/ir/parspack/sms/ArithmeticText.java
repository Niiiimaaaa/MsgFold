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
    static byte[] encode(byte[] a,boolean mapped){ByteArrayOutputStream out=new ByteArrayOutputStream();int len=a.length;while(len>=128){out.write((len&127)|128);len>>>=7;}out.write(len);Bits bits=new Bits();long lo=0,hi=TOP;int pending=0,p=256;Model[] models=new Model[257];for(byte b:a){int s=b&255;Model m=get(models,p,mapped);long r=hi-lo+1;hi=lo+r*m.sum(s+1)/m.total-1;lo+=r*m.sum(s)/m.total;while(true){int bit;if(hi<HALF)bit=0;else if(lo>=HALF){bit=1;lo-=HALF;hi-=HALF;}else if(lo>=Q1&&hi<Q3){pending++;lo-=Q1;hi-=Q1;lo<<=1;hi=(hi<<1)|1;continue;}else break;bits.put(bit);while(pending>0){bits.put(1-bit);pending--;}lo<<=1;hi=(hi<<1)|1;}m.add(s);p=s;}pending++;int bit=lo<Q1?0:1;bits.put(bit);while(pending-->0)bits.put(1-bit);byte[] body=bits.finish();out.write(body,0,body.length);return out.toByteArray();}
    static byte[] decode(byte[] a){return decode(a,false);}
    static byte[] decode(byte[] a,boolean mapped){int i=0,len=0,shift=0;while(true){if(i>=a.length||shift>14)throw new IllegalArgumentException("Arithmetic length");int b=a[i++]&255;len|=(b&127)<<shift;if((b&128)==0)break;shift+=7;}if(len>Codec.MAX_BYTES||i>=a.length)throw new IllegalArgumentException("Arithmetic length");int[] pos={i*8};long lo=0,hi=TOP,v=0;for(int j=0;j<32;j++)v=(v<<1)|bit(a,pos);byte[] out=new byte[len];Model[] models=new Model[257];int p=256;for(int j=0;j<len;j++){Model m=get(models,p,mapped);long r=hi-lo+1;int value=(int)(((v-lo+1)*m.total-1)/r);if(value<0||value>=m.total)throw new IllegalArgumentException("Arithmetic range");int s=m.find(value);out[j]=(byte)s;hi=lo+r*m.sum(s+1)/m.total-1;lo+=r*m.sum(s)/m.total;while(true){if(hi<HALF){}else if(lo>=HALF){lo-=HALF;hi-=HALF;v-=HALF;}else if(lo>=Q1&&hi<Q3){lo-=Q1;hi-=Q1;v-=Q1;}else break;lo<<=1;hi=(hi<<1)|1;v=(v<<1)|bit(a,pos);}m.add(s);p=s;}return out;}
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
    static byte[] encode(byte[] data,boolean compact,int order){if(data.length>LIMIT)throw new IllegalArgumentException("PPM limit");Model m=new Model(compact?Priors.COMPACT:Priors.MAPPED,order);Range r=new Range(null,0);boolean[] excluded=new boolean[256];for(byte b:data){int s=b&255;symbol(m,r,s,excluded);m.update(s);}ByteArrayOutputStream out=new ByteArrayOutputStream();int len=data.length;while(len>=128){out.write((len&127)|128);len>>>=7;}out.write(len);byte[] body=r.finish();out.write(body,0,body.length);return out.toByteArray();}
    static byte[] decode(byte[] input,boolean compact,int order){int i=0,len=0,shift=0;while(true){if(i>=input.length||shift>14)throw new IllegalArgumentException("PPM length");int b=input[i++]&255;len|=(b&127)<<shift;if((b&128)==0)break;shift+=7;}if(len>LIMIT||i>=input.length)throw new IllegalArgumentException("PPM length");Model m=new Model(compact?Priors.COMPACT:Priors.MAPPED,order);Range r=new Range(input,i*8);boolean[] excluded=new boolean[256];byte[] out=new byte[len];for(int j=0;j<len;j++){int s=symbol(m,r,-1,excluded);out[j]=(byte)s;m.update(s);}if(!Arrays.equals(input,encode(out,compact,order)))throw new IllegalArgumentException("Invalid or noncanonical PPM stream");return out;}
}
