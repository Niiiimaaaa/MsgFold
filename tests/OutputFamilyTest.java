package ir.parspack.sms;
import java.util.*;
/** Independent ranking and alphabet checks. Never send real SMS. */
public class OutputFamilyTest {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 static long[] rank(Optimizer5.Choice c,Codec.Objective goal){
  long[] tail={c.segments,c.cost,c.chars,c.p.data.length,c.p.method,c.wire.ordinal()};long[] r=new long[tail.length+1];r[0]=switch(goal){case COST->c.cost;case SEGMENTS->c.segments;case CHARACTERS->c.chars;case PAYLOAD_BYTES->c.p.data.length;};System.arraycopy(tail,0,r,1,tail.length);return r;
 }
 static int mask(Optimizer5.Family f){return switch(f){case AUTO->31;case PERSIAN->6;case ENGLISH->1;case UNICODE->24;};}
 static Optimizer5.Config cfg(Codec.Objective o,Optimizer5.Family f){return new Optimizer5.Config(Optimizer5.Mode.FULL_AUTO,o,0,0,50,f);}
 static void validate(String s,Optimizer5.Result r,Optimizer5.Family f,boolean secure,char[] key,SmsTariffEngine.Profile p)throws Exception{
  ck((mask(f)&(1<<r.wire.ordinal()))!=0,"family escaped");ck(s.equals(secure?Codec.decodeAuthenticated(r.text,key):Codec.decode(r.text)),"exact restore");ck(Codec.isProtected(r.text)==secure,"protection flag");
  var e=SmsTariffEngine.estimate(r.text,p);ck(e.cost==r.estimate.cost&&e.count()==r.estimate.count()&&e.codePoints==r.text.length(),"estimate");
  if(f==Optimizer5.Family.ENGLISH||r.wire==Optimizer5.Wire.GSM85)ck(e.gsm&&r.text.chars().allMatch(c->c<128&&SmsTariffEngine.septets(c)==1),"English not single-septet ASCII");
  if(f==Optimizer5.Family.PERSIAN)ck(r.text.chars().allMatch(c->Codec.PERSIAN42.indexOf(c)>=0),"Persian alphabet");
  if(f==Optimizer5.Family.UNICODE)ck(!e.gsm&&(r.text.charAt(0)==HighDensityTransport.NEXT_HYBRID||r.text.charAt(0)==HighDensityTransport.NEXT_ULTRA),"Unicode prefix");
 }
 public static void main(String[] args)throws Exception{
  String[] texts={"سلام", "سلام دنیا؛ متن فارسی با اعداد ۱۲۳ و 2026. ".repeat(12),"Hello world! This is an offline message. ".repeat(10),"  سلام‌دنیا\r\nHello 🔑 e\u0301 https://example.com/a?b=1  ","A"};
  char[] key="رمز آزمایشی long test key 🔑".toCharArray();var price=SmsTariffEngine.TESTED;int n=0,comparisons=0,wireMetrics=0;EnumSet<Optimizer5.Wire> auto=EnumSet.noneOf(Optimizer5.Wire.class);
  for(int i=0;i<texts.length;i++){
   String s=texts[i];ArrayList<Codec.Packed> candidates=new ArrayList<>();Codec.candidates(s,42,(id,data)->candidates.add(new Codec.Packed(id,data)));
   for(boolean secure:new boolean[]{false,true})for(var packed:candidates)for(var w:Optimizer5.Wire.values()){
    // Real plain frame, or deterministic synthetic bytes of the exact secure frame length for metrics only.
    byte[] frame;if(secure){frame=new byte[NextFrame.length(packed.method,packed.data.length,true)];new Random(73L+packed.method).nextBytes(frame);frame[0]=(byte)NextFrame.SECURE;}else frame=NextFrame.seal(packed,false,null);
    String encoded=switch(w){case GSM85->"S"+Codec.base85(frame);case BASE32->Codec.base32(frame);case BASE42->"۰"+Codec.base42(frame);case ULTRA->HighDensityTransport.encode(frame,false,true);case HYBRID->HighDensityTransport.encode(frame,true,true);};
    var observed=SmsTariffEngine.estimate(encoded,price);var planned=new Optimizer5.Choice(packed,w,secure,50,price);ck(encoded.length()==planned.chars&&observed.cost==planned.cost&&observed.count()==planned.segments,"actual wire metrics");wireMetrics++;
   }
   for(boolean secure:new boolean[]{false,true})for(Codec.Objective o:Codec.Objective.values())for(Optimizer5.Family f:Optimizer5.Family.values()){
    var r=Optimizer5.encode(s,secure,secure?key:null,cfg(o,f),price);validate(s,r,f,secure,key,price);
    var actual=Optimizer5.plan(s,secure,cfg(o,f),price);ck(actual.p.method==r.method&&actual.wire==r.wire,"planner result mismatch");
    for(var p:candidates)for(var w:Optimizer5.Wire.values())if((mask(f)&(1<<w.ordinal()))!=0){var c=new Optimizer5.Choice(p,w,secure,50,price);ck(Arrays.compare(rank(actual,o),rank(c,o))<=0,"not minimal: "+o+" "+f);comparisons++;}
    if(f==Optimizer5.Family.AUTO){auto.add(r.wire);System.out.printf(Locale.ROOT,"AUTO sample=%d secure=%s goal=%s wire=%s chars=%d sms=%d cost=%d payload=%d%n",i,secure,o,r.wire,r.text.length(),r.estimate.count(),r.estimate.cost,r.payloadBytes);}n++;
   }
  }
  var expensive=new SmsTariffEngine.Profile(100000,1);var alt=Optimizer5.encode(texts[2],false,null,cfg(Codec.Objective.COST,Optimizer5.Family.AUTO),expensive);validate(texts[2],alt,Optimizer5.Family.AUTO,false,key,expensive);System.out.println("AUTO inverted tariff: "+alt.wire+" sms="+alt.estimate.count()+" cost="+alt.estimate.cost);
  for(int target:UiText.TARGETS)for(var f:Optimizer5.Family.values()){
   boolean expected=target>=43||f!=Optimizer5.Family.UNICODE;boolean accepted=true;try{var c=new Optimizer5.Config(Optimizer5.Mode.FULL_AUTO,Codec.Objective.COST,0,0,target,f);var r=Optimizer5.encode(texts[3],false,null,c,price);ck((mask(f)&(1<<r.wire.ordinal()))!=0&&texts[3].equals(Codec.decode(r.text)),"legacy family");}catch(IllegalArgumentException ex){accepted=false;}ck(expected==accepted,"legacy availability target="+target+" "+f);
  }
  for(var mode:new Optimizer5.Mode[]{Optimizer5.Mode.CUSTOM_AUTO,Optimizer5.Mode.FULL_MANUAL}){
   boolean rejected=false;try{new Optimizer5.Config(mode,Codec.Objective.COST,1,1,50,Optimizer5.Family.PERSIAN);}catch(IllegalArgumentException e){rejected=true;}ck(rejected,"conflicting mask accepted");
   var r=Optimizer5.encode(texts[3],false,null,new Optimizer5.Config(mode,Codec.Objective.COST,1,1,50,Optimizer5.Family.ENGLISH),price);validate(texts[3],r,Optimizer5.Family.ENGLISH,false,key,price);
  }
  String longText="0123456789 سلام\n".repeat(500);for(var f:Optimizer5.Family.values()){var c=new Optimizer5.Config(Optimizer5.Mode.CUSTOM_AUTO,Codec.Objective.SEGMENTS,1L<<1,31,50,f);validate(longText,Optimizer5.encode(longText,false,null,c,price),f,false,key,price);}
  System.out.println("PASS: "+n+" goal/family/crypto roundtrips; "+comparisons+" ranked candidates; "+wireMetrics+" actual transport metric checks (secure synthetic frames only for metric checks); legacy compatibility, conflict rejection, alternate tariff and long text. AUTO default winners="+auto);
 }
}
