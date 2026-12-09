package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
public class AuditRegressionTest {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void rejected(byte[] z,boolean mapped){try{ArithmeticText.decode(z,mapped);}catch(IllegalArgumentException ex){return;}throw new AssertionError("Invalid arithmetic accepted");}
 public static void main(String[] args)throws Exception {
  byte[] raw="سلام world 1234  متن نمونه".getBytes(StandardCharsets.UTF_8);int rejects=0;
  for(boolean mapped:new boolean[]{false,true}){byte[] z=ArithmeticText.encode(raw,mapped);check(Arrays.equals(raw,ArithmeticText.decode(z,mapped)),"valid arithmetic");for(int i=1;i<=z.length;i++){rejected(Arrays.copyOf(z,z.length-i),mapped);rejects++;}rejected(Arrays.copyOf(z,z.length+1),mapped);rejects++;byte[] overlong=new byte[z.length+1];overlong[0]=(byte)(z[0]|128);System.arraycopy(z,1,overlong,2,z.length-1);rejected(overlong,mapped);rejects++;}
  Random r=new Random(774);MessageDigest md=MessageDigest.getInstance("SHA-256");for(int i=0;i<500;i++){byte[] b=new byte[r.nextInt(512)];r.nextBytes(b);if(i%3==0)b=("https://example.com/abc_DEF123- سلام "+"aFz_123".repeat(i%30)).getBytes(StandardCharsets.UTF_8);byte[] z=Compact.encode(b);check(Arrays.equals(b,Compact.decode(z)),"compact roundtrip");md.update(z);}check(HexFormat.of().formatHex(md.digest()).equals("a516fb70d1af2a1d1e25abb97bf31795891216a3e3ac2a7354555216ed4d6704"),"compact legacy golden");
  List<String> all=new ArrayList<>(Arrays.asList(ReleaseTest.S));all.addAll(Arrays.asList(FinalBenchmark.EXTRA));all.addAll(Arrays.asList(ResearchBenchmark.EXTRA));all.addAll(Arrays.asList(V3Benchmark.FRESH));all.addAll(Arrays.asList(V31Benchmark.FRESH));
  int[] oldSum=new int[8],newSum=new int[8];int changed=0,distinct=0;for(String s:all){int[] old=V31Benchmark.metrics(Codec.packLimit(s,40));int[] newM=new int[8];for(boolean secure:new boolean[]{false,true}){Codec.Packed[] best=Codec.bestWires(s,40,secure);if(best[0].method!=best[1].method)distinct++;for(int i=0;i<2;i++){int[] metrics=V31Benchmark.metrics(best[i]);int j=1+i+(secure?2:0);newM[j-1]=metrics[j];newM[j+3]=metrics[j+4];check(s.equals(Codec.decode(i==0?Codec.plainPacked(best[i],true,false):Codec.densePacked(best[i]))),"selected payload roundtrip");}}boolean improved=false;for(int j=0;j<8;j++){check(newM[j]<=old[j+1],"regression "+j);oldSum[j]+=old[j+1];newSum[j]+=newM[j];improved|=newM[j]<old[j+1];}if(improved)changed++;}
  check(distinct>0,"English ties should retain older candidates on this fixture set");
  int actual=0;
  for(String s:all){
   for(boolean fa:new boolean[]{false,true}){
    Codec.Encoded e=Codec.encodeCompared(s,fa,false,null,40);
    check(s.equals(Codec.decode(e.text)),"actual plain roundtrip");
    check(e.text.length()==(fa?e.persianChars:e.englishChars),"plain length estimate");
    check(Codec.smsParts(e.text)==(fa?e.persianSms:e.englishSms),"plain SMS estimate");
    actual++;
   }
   check(s.equals(Codec.decode(Codec.encode(s,false,false))),"Base64 API roundtrip");
  }
  for(int k=0;k<12;k++){
   String s=all.get(k*11);char[] pass="رمز فارسی 🔑 Unicode".toCharArray();
   try{for(boolean fa:new boolean[]{false,true}){
    Codec.Encoded e=Codec.encodeCompared(s,fa,true,pass,40);
    check(s.equals(Codec.decode(e.text,pass)),"actual secure roundtrip");
    check(e.text.length()==(fa?e.persianChars:e.englishChars),"secure length estimate");
    check(Codec.smsParts(e.text)==(fa?e.persianSms:e.englishSms),"secure SMS estimate");actual++;
   }}finally{Arrays.fill(pass,'\0');}
  }
  System.out.println("Actual encodeCompared roundtrips and estimates="+actual+" (284 plain, 24 encrypted); 142 Base64 API roundtrips.");
  System.out.println("PASS: arithmetic rejects="+rejects+"; compact byte-identical golden 500 inputs; "+all.size()+" benchmark inputs, no length/SMS regressions in four output modes.");System.out.println("OLD [FA,EN,FA-sec,EN-sec,FA-SMS,EN-SMS,FA-sec-SMS,EN-sec-SMS] "+Arrays.toString(oldSum));System.out.println("NEW "+Arrays.toString(newSum));System.out.println("improved inputs="+changed+"; different FA/EN winner pairs="+distinct);
 }
}
