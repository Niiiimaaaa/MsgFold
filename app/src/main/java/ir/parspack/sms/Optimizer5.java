package ir.parspack.sms;

import java.util.*;

/** Outgoing settings only. Incoming decoding does not reference this class. */
public final class Optimizer5 {
    private Optimizer5(){}
    public enum Mode { FULL_AUTO, CUSTOM_AUTO, FULL_MANUAL }
    public enum Wire { GSM85, BASE32, BASE42, ULTRA, HYBRID }
    /** Outgoing alphabet constraint, independent of optimization objective and algorithm selection. */
    public enum Family {
        AUTO(31), PERSIAN(6), ENGLISH(1), UNICODE(24);
        public final int mask;
        Family(int mask){this.mask=mask;}
        public boolean allows(Wire w){return (mask&(1<<w.ordinal()))!=0;}
    }
    public static final long ALL_METHODS=(1L<<42)-1;
    public static final int ALL_WIRES=(1<<5)-1;
    public static final int LATEST=50;
    public static final class Config {
        public final Mode mode;public final Codec.Objective goal;public final long methods;public final int wires,target;public final Family family;
        public Config(Mode mode,Codec.Objective goal,long methods,int wires,int target){
            this(mode,goal,methods,wires,target,Family.AUTO);
        }
        public Config(Mode mode,Codec.Objective goal,long methods,int wires,int target,Family family){
            this.mode=Objects.requireNonNull(mode);this.goal=Objects.requireNonNull(goal);this.family=Objects.requireNonNull(family);
            if(target!=24&&target!=32&&target!=40&&target!=42&&target!=43&&target!=LATEST)throw new IllegalArgumentException("Invalid compatibility target");
            this.target=target;this.methods=mode==Mode.FULL_AUTO?ALL_METHODS:methods;this.wires=mode==Mode.FULL_AUTO?ALL_WIRES:wires;
            if(this.methods==0||(this.methods&~ALL_METHODS)!=0||this.wires==0||(this.wires&~ALL_WIRES)!=0)throw new IllegalArgumentException("Select at least one method and transport");
            if(mode==Mode.FULL_MANUAL&&(Long.bitCount(this.methods)!=1||Integer.bitCount(this.wires)!=1))throw new IllegalArgumentException("Manual requires exactly one method and transport");
            if((this.wires&availableWires(target)&family.mask)==0)throw new IllegalArgumentException("Output family conflicts with selected transports or receiver version");
            if(mode!=Mode.FULL_AUTO&&((this.methods&((1L<<Math.min(42,target))-1))==0||(this.wires&availableWires(target))==0))throw new IllegalArgumentException("Selected methods incompatible with receiver");
            if(mode==Mode.FULL_MANUAL&&((this.methods&~((1L<<Math.min(42,target))-1))!=0||(this.wires&~availableWires(target))!=0))throw new IllegalArgumentException("Selected method incompatible with receiver");
        }
        public static Config defaults(){return new Config(Mode.FULL_AUTO,Codec.Objective.COST,ALL_METHODS,ALL_WIRES,LATEST);}
    }
    static int availableWires(int target){return target==24?3:target<43?7:ALL_WIRES;}
    static final class Choice{
        final Codec.Packed p;final Wire wire;final int chars,segments,frameBytes;final long cost;
        Choice(Codec.Packed p,Wire wire,boolean secure,int target,SmsTariffEngine.Profile price){
            this.p=p;this.wire=wire;boolean next=target==LATEST;
            int w=next?NextFrame.length(p.method,p.data.length,secure):p.data.length+(secure?29:1);frameBytes=w;
            switch(wire){case GSM85:chars=next?1+(w/8)*10+new int[]{0,2,3,4,5,7,8,9,10}[w%8]:Codec.wireChars(p.method,p.data.length,false,secure,target==24);break;
                case BASE32:chars=(w*8+4)/5;break;case BASE42:chars=1+(w/16)*24+new int[]{0,2,3,5,6,8,9,11,12,14,15,17,18,20,21,23,24}[w%16];break;
                case ULTRA:case HYBRID:chars=HighDensityTransport.length(w,wire==Wire.HYBRID,next);break;default:throw new AssertionError();}
            boolean gsm=wire==Wire.GSM85;segments=chars<=(gsm?160:70)?1:(chars+(gsm?152:66))/(gsm?153:67);cost=segments*(wire==Wire.GSM85||wire==Wire.ULTRA?price.english:price.persian);
        }
    }
    static int compare(Choice a,Choice b,Codec.Objective goal){if(b==null)return -1;int c;
        if(goal==Codec.Objective.PAYLOAD_BYTES&&(c=Integer.compare(a.p.data.length,b.p.data.length))!=0)return c;
        if(goal==Codec.Objective.COST&&(c=Long.compare(a.cost,b.cost))!=0)return c;
        if(goal==Codec.Objective.CHARACTERS&&(c=Integer.compare(a.chars,b.chars))!=0)return c;
        if((c=Integer.compare(a.segments,b.segments))!=0)return c;
        if((c=Long.compare(a.cost,b.cost))!=0)return c;
        if((c=Integer.compare(a.chars,b.chars))!=0)return c;
        if((c=Integer.compare(a.p.data.length,b.p.data.length))!=0)return c;
        if((c=Integer.compare(a.p.method,b.p.method))!=0)return c;return a.wire.compareTo(b.wire);
    }
    static Choice plan(String text,boolean secure,Config config,SmsTariffEngine.Profile price){
        final Choice[] best={null};int limit=Math.min(config.target,42),allowed=config.wires&availableWires(config.target)&config.family.mask;
        Codec.CandidateSink sink=(id,data)->{if(id>=limit||(config.methods&(1L<<id))==0||data.length>Codec.MAX_BYTES)return;
            if(Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();
            Codec.Packed p=new Codec.Packed(id,data);for(Wire w:Wire.values())if((allowed&(1<<w.ordinal()))!=0){Choice c=new Choice(p,w,secure,config.target,price);if(compare(c,best[0],config.goal)<0)best[0]=c;}};
        if(config.mode==Mode.FULL_MANUAL){Codec.Packed p=Codec.manualPack(text,Long.numberOfTrailingZeros(config.methods));sink.accept(p.method,p.data);}
        else if(config.mode==Mode.CUSTOM_AUTO){for(int id=0;id<limit;id++)if((config.methods&(1L<<id))!=0){Codec.Packed p;try{p=Codec.manualPack(text,id);}catch(IllegalArgumentException notEligible){continue;}sink.accept(id,p.data);}}
        else Codec.candidates(text,limit,sink);
        if(best[0]==null)throw new IllegalArgumentException("No eligible combination for this input");return best[0];
    }
    public static final class Result{
        public final String text;public final Wire wire;public final int method,payloadBytes,frameBytes,inputBytes;public final SmsTariffEngine.Estimate estimate;public final long elapsedNanos;public final boolean secure,next;
        Result(String t,Choice c,SmsTariffEngine.Estimate e,int n,long elapsed,boolean secure,boolean next){text=t;wire=c.wire;method=c.p.method;payloadBytes=c.p.data.length;frameBytes=c.frameBytes;inputBytes=n;estimate=e;elapsedNanos=elapsed;this.secure=secure;this.next=next;}
    }
    public static Result encode(String text,boolean secure,char[] password,Config config,SmsTariffEngine.Profile price)throws Exception{
        long start=System.nanoTime();Choice c=plan(text,secure,config,price);boolean next=config.target==LATEST;
        byte[] w=next?NextFrame.seal(c.p,secure,password):secure?Codec.protectedFrame(c.p,password):Codec.frame(c.p);String out;
        switch(c.wire){case GSM85:out=next?"S"+Codec.base85(w):secure?Codec.protectedEnglish(c.p,w):Codec.densePacked(c.p);break;case BASE32:out=Codec.base32(w);break;case BASE42:out="۰"+Codec.base42(w);break;case ULTRA:case HYBRID:out=HighDensityTransport.encode(w,c.wire==Wire.HYBRID,next);break;default:throw new AssertionError();}
        SmsTariffEngine.Estimate e=SmsTariffEngine.estimate(out,price);if(!config.family.allows(c.wire))throw new IllegalStateException("Output family mismatch");if(out.length()!=c.chars||e.cost!=c.cost||e.count()!=c.segments||w.length!=c.frameBytes)throw new IllegalStateException("Optimizer estimate mismatch");
        return new Result(out,c,e,Codec.strictUtf8(text).length,System.nanoTime()-start,secure,next);
    }
}
