package ir.parspack.sms;
import java.util.*;
import java.util.concurrent.CancellationException;

/** Extra executable cases derived from independent RC13 source audit. No SMS or network. */
public class IndependentAuditTest {
 static void ck(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 interface Checked {void run()throws Exception;}
 static void rejects(Checked task,String name)throws Exception{try{task.run();}catch(IllegalArgumentException|java.security.GeneralSecurityException expected){return;}throw new AssertionError("accepted: "+name);}
 static Optimizer5.Config cfg(Codec.Objective o,Optimizer5.Family f,int target){return new Optimizer5.Config(Optimizer5.Mode.FULL_AUTO,o,0,0,target,f);}
 static void verify(String s,boolean sec,char[] pw,Optimizer5.Config c,SmsTariffEngine.Profile p)throws Exception{
  var r=Optimizer5.encode(s,sec,sec?pw:null,c,p);ck(c.family.allows(r.wire),"family escaped");ck(s.equals(sec?Codec.decodeAuthenticated(r.text,pw):Codec.decode(r.text)),"round trip: "+c.target+" "+c.family+" "+c.goal);ck(r.estimate.cost==SmsTariffEngine.estimate(r.text,p).cost,"cost");
 }
 public static void main(String[] args)throws Exception{
  char[] pw="Independent 🔑 رمز e\u0301 ".toCharArray();int n=0;
  try{
   for(boolean sec:new boolean[]{false,true})for(var o:Codec.Objective.values())for(var f:Optimizer5.Family.values()) {verify("",sec,pw,cfg(o,f,50),SmsTariffEngine.TESTED);n++;}
   Random rng=new Random(20260510);StringBuilder b=new StringBuilder();for(int i=0;i<100_000;i++)b.append((char)(33+rng.nextInt(90)));String big=b.toString();
   for(var f:Optimizer5.Family.values()){verify(big,true,pw,new Optimizer5.Config(Optimizer5.Mode.CUSTOM_AUTO,Codec.Objective.COST,1,31,50,f),SmsTariffEngine.TESTED);n++;}
   verify(big,true,pw,new Optimizer5.Config(Optimizer5.Mode.FULL_MANUAL,Codec.Objective.COST,1,2,24,Optimizer5.Family.PERSIAN),SmsTariffEngine.TESTED);n++;
   for(var price:new SmsTariffEngine.Profile[]{new SmsTariffEngine.Profile(0,0),new SmsTariffEngine.Profile(500,500)})for(var f:Optimizer5.Family.values()){verify("Hello world! ".repeat(8),true,pw,cfg(Codec.Objective.COST,f,50),price);n++;}
   for(int target:UiText.TARGETS)for(var o:Codec.Objective.values())for(var f:Optimizer5.Family.values()){
    if(target<43&&f==Optimizer5.Family.UNICODE){rejects(()->cfg(o,f,target),"unsupported legacy Unicode");continue;}
    verify("سلام test 123\r\n",true,pw,cfg(o,f,target),SmsTariffEngine.TESTED);n++;
   }
   var only40=new Optimizer5.Config(Optimizer5.Mode.CUSTOM_AUTO,Codec.Objective.COST,1L<<40,31,50,Optimizer5.Family.AUTO);
   rejects(()->Optimizer5.encode("Hi",false,null,only40,SmsTariffEngine.TESTED),"no silent fallback");
   rejects(()->Optimizer5.encode("\uD800",false,null,cfg(Codec.Objective.COST,Optimizer5.Family.AUTO,50),SmsTariffEngine.TESTED),"malformed UTF16");
   byte[] plain=NextFrame.seal(new Codec.Packed(0,"abc".getBytes(java.nio.charset.StandardCharsets.UTF_8)),false,null);plain[plain.length-1]^=1;rejects(()->NextFrame.open(plain,null),"CRC");
   byte[] sec=NextFrame.seal(new Codec.Packed(0,"abc".getBytes(java.nio.charset.StandardCharsets.UTF_8)),true,pw);for(int i:new int[]{0,1,16,17,sec.length-1}){byte[] m=sec.clone();m[i]^=1;rejects(()->NextFrame.open(m,pw),"tampered frame");}
   for(int method:new int[]{3,4,10,36,37}){Thread.currentThread().interrupt();try{Codec.manualPack(method>=36?big.substring(0,4096):big,method);throw new AssertionError("cancel ignored "+method);}catch(CancellationException expected){}finally{Thread.interrupted();}}
   System.out.println("PASS: "+n+" additional round trips; malformed Unicode, incompatible family, no fallback, CRC/GCM tamper, cancellation checks.");
  }finally{Arrays.fill(pw,'\0');}
 }
}
