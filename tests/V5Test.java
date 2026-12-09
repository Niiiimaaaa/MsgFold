package ir.parspack.sms;
import java.util.*;
public class V5Test {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  var price=SmsTariffEngine.TESTED;String s="  سلام‌دنیا \r\nHello 🔑 e\u0301 https://example.com  ";char[] pass="رمز 🔑 e\u0301 ".toCharArray();int count=0;
  for(int m=0;m<42;m++)for(Optimizer5.Wire w:Optimizer5.Wire.values()){
    var config=new Optimizer5.Config(Optimizer5.Mode.FULL_MANUAL,Codec.Objective.COST,1L<<m,1<<w.ordinal(),50);
    var r=Optimizer5.encode(s,false,null,config,price);ck(r.method==m&&r.wire==w,"manual");ck(s.equals(Codec.decode(r.text)),"plain roundtrip "+m+" "+w);ck(!Codec.isProtected(r.text),"plain detection");count++;
  }
  System.out.println("PASS: "+count+" manual compressor/transport combinations, exact Unicode roundtrip.");
  for(Optimizer5.Wire w:Optimizer5.Wire.values()){
    var cfg=new Optimizer5.Config(Optimizer5.Mode.FULL_MANUAL,Codec.Objective.COST,1L<<40,1<<w.ordinal(),50);var r=Optimizer5.encode(s,true,pass,cfg,price);ck(Codec.isProtected(r.text),"encrypted flag");ck(s.equals(Codec.decode(r.text,pass)),"protected");boolean rejected=false;try{Codec.decode(r.text,"wrong".toCharArray());}catch(Exception e){rejected=true;}ck(rejected,"wrong password");
    char c=r.text.charAt(r.text.length()-1);String bad=r.text.substring(0,r.text.length()-1)+(c=='A'?'B':'A');rejected=false;try{Codec.decode(bad,pass);}catch(Exception e){rejected=true;}ck(rejected,"tampered frame");
  }
  System.out.println("PASS: v5 authenticated Unicode-password frames in all 5 transports; wrong password and tamper rejected.");
  for(Codec.Objective o:Codec.Objective.values()){var config=new Optimizer5.Config(Optimizer5.Mode.FULL_AUTO,o,0,0,50);var r=Optimizer5.encode(s,false,null,config,price);ck(s.equals(Codec.decode(r.text)),"auto");var a=Optimizer5.plan(s,false,config,price);for(int m=0;m<42;m++){var p=Codec.manualPack(s,m);for(var w:Optimizer5.Wire.values())ck(Optimizer5.compare(a,new Optimizer5.Choice(p,w,false,50,price),o)<=0,"not global");}}
  var c=new Optimizer5.Config(Optimizer5.Mode.CUSTOM_AUTO,Codec.Objective.PAYLOAD_BYTES,(1L<<1)|(1L<<40),1<<4,50);var r=Optimizer5.encode(s,false,null,c,price);ck((r.method==1||r.method==40)&&r.wire==Optimizer5.Wire.HYBRID,"allowlist");
  boolean reject=false;try{Optimizer5.encode("x".repeat(5000),false,null,new Optimizer5.Config(Optimizer5.Mode.FULL_MANUAL,Codec.Objective.COST,1L<<40,1,50),price);}catch(IllegalArgumentException ex){reject=true;}ck(reject,"manual fallback");
  byte[] key=new byte[16];for(int i=0;i<16;i++)key[i]=(byte)i;String legacy=LegacyCodec.encode(s,key);char[] lk=LegacyCodec.exportKey(key).toCharArray();ck(Codec.isProtected(legacy),"legacy flag");ck(s.equals(Codec.decode(legacy,lk)),"legacy decode");
  System.out.println("PASS: all four objectives against exhaustive combinations; allowlist and no manual fallback; historical CTR/HMAC raw key.");
  for(int n:new int[]{1,17,38,64,65,66,67,68,69,70,71,99,126,127,128,134,135,300,1024,100000}){byte[] b=new byte[n];new Random(n).nextBytes(b);for(boolean h:new boolean[]{false,true}){byte[] frame=NextFrame.seal(new Codec.Packed(0,b),false,null);String wire=HighDensityTransport.encode(frame,h,true);ck(Arrays.equals(frame,HighDensityTransport.decode(wire)),"HD next "+n);var e=SmsTariffEngine.estimate(wire,price);ck(h?e.englishSegments==0:e.persianSegments==0,"HD tariff");}}
  System.out.println("PASS: new transport CRC-free framing at boundaries and 100000-byte payloads.");
 }
}
