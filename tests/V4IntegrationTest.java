package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
/** Tests actual frames, including both frozen corpus models, not merely length estimates. */
public class V4IntegrationTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void reject(Runnable r){try{r.run();}catch(IllegalArgumentException ex){return;}throw new AssertionError("accepted malformed model stream");}
 public static void main(String[] args)throws Exception {
  int direct=0,frames=0;Random rng=new Random(94821);
  for(int id=40;id<42;id++){
   SparseKnModel model=V4Models.get(id);
   for(int i=0;i<500;i++){byte[] raw=new byte[i<8?new int[]{0,1,2,127,128,255,4095,4096}[i]:rng.nextInt(300)];rng.nextBytes(raw);byte[] packed=model.encode(raw);check(Arrays.equals(raw,model.decode(packed)),"random model");check(Arrays.equals(packed,model.encode(raw)),"determinism");reject(()->model.decode(Arrays.copyOf(packed,packed.length+1)));direct++;}
   for(String text:new String[]{"سلام! فردا به خانه می‌روم.","The weather is beautiful today, isn't it?", " \u0000e\u0301\u200c😀\r\n فارسی ة ي ك 中文 ","", "a".repeat(4096)}){
    Codec.Packed p=new Codec.Packed(id,model.encode(Codec.map(text.getBytes(StandardCharsets.UTF_8))));
    String dense=Codec.densePacked(p), b64=Codec.plainPacked(p,false,false),fa=Codec.plainPacked(p,true,false);
    check(dense.charAt(0)=="UV".charAt(id-40)&&b64.startsWith("Q"),"prefix");
    for(String wire:new String[]{dense,b64,fa}){check(!Codec.isProtected(wire)&&text.equals(Codec.decode(wire)),"forced plain");frames++;}
    char[] pw=" آزمایش فارسی 🔑 ".toCharArray();
    try{for(boolean persian:new boolean[]{false,true}){String wire=Codec.protectedPacked(p,persian,pw,false);check(persian||wire.charAt(0)=="PR".charAt(id-40),"secure prefix");check(Codec.isProtected(wire)&&text.equals(Codec.decode(wire,pw)),"forced protected");frames++;boolean bad=false;try{Codec.decode(wire,"wrong".toCharArray());}catch(Exception ex){bad=true;}check(bad,"wrong password");}}
    finally{Arrays.fill(pw,'\0');}
   }
  }
  List<String> all=new ArrayList<>(Arrays.asList(ReleaseTest.S));all.addAll(Arrays.asList(FinalBenchmark.EXTRA));all.addAll(Arrays.asList(ResearchBenchmark.EXTRA));all.addAll(Arrays.asList(V3Benchmark.FRESH));all.addAll(Arrays.asList(V31Benchmark.FRESH));
  int[] before=new int[4],after=new int[4],oldSms=new int[4],newSms=new int[4];int wins=0,actual=0;
  for(int row=0;row<all.size();row++){String text=all.get(row);boolean changed=false;
   for(boolean secure:new boolean[]{false,true}){Codec.Packed[] old=Codec.bestWires(text,40,secure),next=Codec.bestWires(text,42,secure);
    for(int i=0;i<2;i++){boolean fa=i==0;int j=i+(secure?2:0);int a=length(old[i],fa,secure),b=length(next[i],fa,secure);check(b<=a,"length regression "+row);changed|=b<a;before[j]+=a;after[j]+=b;oldSms[j]+=sms(a,fa);newSms[j]+=sms(b,fa);
     if(!secure||row%12==0){char[] pw=" test فارسی 🔑 ".toCharArray();try{Codec.Encoded out=Codec.encodeCompared(text,fa,secure,pw,42);check(out.text.length()==b,"estimate length");check((fa?out.persianSms:out.englishSms)==Codec.smsParts(out.text),"SMS estimate");check(text.equals(Codec.decode(out.text,pw)),"adaptive frame");actual++;}finally{Arrays.fill(pw,'\0');}}
    }
   }if(changed)wins++;
  }
  System.out.println("PASS: "+direct+" direct trained-model random roundtrips and appended-stream rejections; "+frames+" forced real frames; "+actual+" adaptive real frames.");
  System.out.println("Historical fixtures="+all.size()+" improved="+wins+" no length or segment regressions. [FA,EN,FA-sec,EN-sec]");
  System.out.println("Chars RC2="+Arrays.toString(before)+" v4="+Arrays.toString(after));System.out.println("SMS RC2="+Arrays.toString(oldSms)+" v4="+Arrays.toString(newSms));
 }
 static int length(Codec.Packed p,boolean fa,boolean secure){int w=p.data.length+(secure?29:1);return fa?Codec.persianWire(new byte[w],false).length():1+Codec.base85(new byte[w-1+(p.method>=32&&p.method<40?1:0)]).length();}
 static int sms(int n,boolean fa){return n<=(fa?70:160)?1:(n+(fa?66:152))/(fa?67:153);}
}
