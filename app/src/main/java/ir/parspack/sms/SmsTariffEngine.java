package ir.parspack.sms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Empirical V3 estimate, not a carrier billing API. Fixed default GSM alphabet and 8-bit concatenation UDH. */
public final class SmsTariffEngine {
    private SmsTariffEngine() {}
    public static final String SCORED_ASCII="0123456789?!.,-";
    private static final String GSM="@£$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà";
    private static final String EXT="\f^{}\\[~]|€";
    public static final class Profile {
        public final long persian,english;
        public Profile(long persian,long english){if(persian<0||english<0||persian>1_000_000_000L||english>1_000_000_000L)throw new IllegalArgumentException("Invalid SMS tariff");this.persian=persian;this.english=english;}
    }
    public static final Profile TESTED=new Profile(234,524);
    // Frozen inferred Arabic-block letters; not all were measured.
    private static final String ARABIC_LETTERS="ؠءآأؤإئابةتثجحخدذرزسشصضطظعغػؼؽؾؿـفقكلمنهوىيٮٯٱٲٳٴٵٶٷٸٹٺٻټٽپٿڀځڂڃڄڅچڇڈډڊڋڌڍڎڏڐڑڒړڔڕږڗژڙښڛڜڝڞڟڠڡڢڣڤڥڦڧڨکڪګڬڭڮگڰڱڲڳڴڵڶڷڸڹںڻڼڽھڿۀہۂۃۄۅۆۇۈۉۊۋیۍێۏېۑےۓەۥۦۮۯۺۻۼۿ";
    public static boolean gate(int c){return (c>=0x0600&&c<=0x06ff&&ARABIC_LETTERS.indexOf(c)>=0)||(c>=0x0660&&c<=0x0669)||(c>=0x06f0&&c<=0x06f9);}
    public static boolean scored(int c){return gate(c)||(c<=127&&SCORED_ASCII.indexOf(c)>=0);}
    public static int septets(int c){return c<=0xffff&&GSM.indexOf(c)>=0?1:c<=0xffff&&EXT.indexOf(c)>=0?2:-1;}
    public static final class Segment {
        public final int start,end,characters,units,gate,score,threshold;
        public final boolean cheap;public final long cost;
        Segment(String s,int start,int end,int units,Profile p){this.start=start;this.end=end;this.units=units;int n=0,f=0,k=0;for(int i=start;i<end;){int c=s.codePointAt(i);n++;if(gate(c))f++;if(scored(c))k++;i+=Character.charCount(c);}characters=n;gate=f;score=k;threshold=n/5;cheap=f>0&&k>=threshold;cost=cheap?p.persian:p.english;}
    }
    public static final class Estimate {
        public final boolean gsm,uncertainUnicode;public final int codePoints,utf16,units,persianSegments,englishSegments;public final long cost;public final List<Segment> segments;
        Estimate(boolean gsm,boolean uncertain,int cp,int utf16,int units,List<Segment> segments){this.gsm=gsm;uncertainUnicode=uncertain;codePoints=cp;this.utf16=utf16;this.units=units;this.segments=Collections.unmodifiableList(segments);int f=0;long sum=0;for(Segment s:segments){if(s.cheap)f++;sum+=s.cost;}persianSegments=f;englishSegments=segments.size()-f;cost=sum;}
        public int count(){return segments.size();}
    }
    public static Estimate estimate(String s,Profile p){
        boolean gsm=true,uncertain=false;int septets=0,cp=0;
        for(int i=0;i<s.length();){int c=s.codePointAt(i),size=Character.charCount(c),k=septets(c);if(k<0)gsm=false;else septets+=k;if(size==2||Character.isSurrogate(s.charAt(i)))uncertain=true;cp++;i+=size;}
        int units=gsm?septets:s.length(),single=gsm?160:70,multi=gsm?153:67,cap=units<=single?single:multi;
        List<Segment> result=new ArrayList<>();int start=0,used=0;
        for(int i=0;i<s.length();){int c=s.codePointAt(i),size=Character.charCount(c),k=gsm?septets(c):size;if(used+k>cap){result.add(new Segment(s,start,i,used,p));start=i;used=0;}used+=k;i+=size;}
        if(start<s.length())result.add(new Segment(s,start,s.length(),used,p));
        return new Estimate(gsm,uncertain,cp,s.length(),units,result);
    }
    public static String label(String s,Profile p){Estimate e=estimate(s,p);return e.count()+" SMS · ~"+e.cost+" IRR";}
}
