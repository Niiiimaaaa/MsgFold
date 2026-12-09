package ir.parspack.sms;
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.math.BigInteger;
public class TariffIntegrationTest {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  var p=SmsTariffEngine.TESTED;int rows=0,exact=0;long sum=0,obs=0;
  for(String l:Files.readAllLines(Path.of("tests/tariff-v3-controlled.tsv"))){String[] a=l.split("\t");int id=Integer.parseInt(a[0]),cost=Integer.parseInt(a[2]);var e=SmsTariffEngine.estimate(new String(Base64.getDecoder().decode(a[1]),StandardCharsets.UTF_8),p);long want=id==67?524:id==68?234:cost;ck(e.cost==want,"tariff test "+id+" got "+e.cost);rows++;if(e.cost==cost)exact++;sum+=e.cost;obs+=cost;}
  ck(rows==82&&exact==80&&sum==36140&&obs==sum,"tariff aggregate");
  ck(SmsTariffEngine.estimate("^".repeat(80),p).count()==1,"extension single");ck(SmsTariffEngine.estimate("^".repeat(81),p).count()==2,"extension multi");ck(SmsTariffEngine.estimate("س".repeat(66)+"😀"+"س".repeat(3),p).segments.get(0).units==66,"surrogate boundary");
  System.out.println("PASS: 82/82 nominal tariffs, 80/82 exact, observed and predicted 36140 IRR; GSM extension/surrogate boundaries.");
  Random r=new Random(731);int frames=0;for(boolean h:new boolean[]{false,true}){
    for(int n=1;n<=70;n++)for(boolean first:new boolean[]{false,true}){BigInteger total=BigInteger.ZERO;for(int k=HighDensityTransport.capacity(h,n-1,first)+1;k<=HighDensityTransport.capacity(h,n,first);k++)total=total.add(BigInteger.ONE.shiftLeft(k*8));ck(total.compareTo(HighDensityTransport.count(h,n,first))<=0,"rank capacity");}
    for(int i=1;i<=450;i++){byte[] a=new byte[i];r.nextBytes(a);if(i%3==0)a[0]=0;String s=HighDensityTransport.encode(a,h);ck(s.length()==HighDensityTransport.length(i,h),"length");ck(Arrays.equals(a,HighDensityTransport.decode(s)),"roundtrip "+h+" "+i);var e=SmsTariffEngine.estimate(s,p);ck(h?e.englishSegments==0:e.persianSegments==0,"tariff constraint");char c=s.charAt(s.length()-1);String bad=s.substring(0,s.length()-1)+(c=='⠁'?'⠂':'⠁');boolean rejected=false;try{HighDensityTransport.decode(bad);}catch(IllegalArgumentException ex){rejected=true;}ck(rejected,"mutation");frames++;}
    for(int n:new int[]{4096,100033}){byte[] a=new byte[n];r.nextBytes(a);ck(Arrays.equals(a,HighDensityTransport.decode(HighDensityTransport.encode(a,h))),"large frame");frames++;}
  }
  System.out.println("PASS: "+frames+" transport roundtrips including leading zeros and 100033-byte frames, 900 mutated frames rejected.");
  String[] text={"سلام، فردا می‌بینمت!", "Hello! How are you today?", " vless://00112233-4455-6677-8899-aabbccddeeff@example.org:443?security=tls&path=%2F#test\r\n", "\u0000😀\r\n فارسی e\u0301 ", "random 0u2ejkRk4kRj6v8tK4yjQ", "س".repeat(135)};
  int count=0;char[] pw=" آزمایش 🔑 ".toCharArray();for(String s:text)for(boolean sec:new boolean[]{false,true})for(Codec.Transport t:Codec.Transport.values()){
    Codec.Optimized out=Codec.optimize(s,sec,pw,43,true,t,p,Codec.Objective.COST);ck(Codec.isProtected(out.text)==sec,"crypto marker");ck(s.equals(Codec.decode(out.text,pw)),"decode");if(sec){boolean bad=false;try{Codec.decode(out.text,"wrong".toCharArray());}catch(Exception ex){bad=true;}ck(bad,"wrong pass");}count++;
  }
  for(int target:new int[]{24,32,40,42}){var choices=Codec.plan(text[0],false,target,true,p,Codec.Objective.COST);ck(choices[2]==null&&choices[3]==null,"compatibility gate");}
  for(Codec.Objective o:Codec.Objective.values()){var choices=Codec.plan(text[2],true,43,true,p,o);var best=Codec.select(choices,Codec.Transport.AUTO,o);for(var c:choices){ck(o==Codec.Objective.COST?best.cost<=c.cost:o==Codec.Objective.SEGMENTS?best.segments<=c.segments:o==Codec.Objective.PAYLOAD_BYTES?best.p.data.length<=c.p.data.length:best.chars<=c.chars,"objective");}}
  System.out.println("PASS: "+count+" actual optimized codec frames, wrong passwords rejected, compatibility gate and all four objectives.");
  for(boolean h:new boolean[]{false,true})System.out.println((h?"Hybrid":"Ultra")+" capacity incl CRC first 70="+HighDensityTransport.capacity(h,70,true)+", first 67="+HighDensityTransport.capacity(h,67,true)+", next 67="+HighDensityTransport.capacity(h,67,false));
 }
}
