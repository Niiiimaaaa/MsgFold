package ir.parspack.sms;
import java.util.*;
public final class SmsSendPlanTest {
 static void require(boolean ok){if(!ok)throw new AssertionError();}
 static void rejects(Runnable r){try{r.run();throw new AssertionError("accepted invalid data");}catch(IllegalArgumentException expected){}}
 static List<String> divide(String s){List<String> r=new ArrayList<>();for(SmsTariffEngine.Segment p:SmsTariffEngine.estimate(s,SmsTariffEngine.TESTED).segments)r.add(s.substring(p.start,p.end));return r;}
 static List<Integer> ends(String s){List<Integer> r=new ArrayList<>();for(int i=0;i<s.length();){i+=Character.charCount(s.codePointAt(i));r.add(i);}return r;}
 public static void main(String[] args){
  int count=0;
  for(String s:Arrays.asList("سلام", "A".repeat(161),"س".repeat(71),"⠁س".repeat(100),"🙂".repeat(80),"a^".repeat(150),"سلام\r\nHello\t🙂  ","a".repeat(1600),"س".repeat(1500))){
    SmsSendPlan p=SmsSendPlan.concat(s,SmsSendPlanTest::divide,SmsTariffEngine.TESTED);require(s.equals(String.join("",p.parts)));require(p.cost==SmsTariffEngine.estimate(s,SmsTariffEngine.TESTED).cost);count++;
    for(boolean numbered:new boolean[]{false,true}){SmsSendPlan q=SmsSendPlan.split(s,numbered,ends(s),SmsSendPlanTest::divide,SmsTariffEngine.TESTED);StringBuilder b=new StringBuilder();long cost=0;int i=0;for(String part:q.parts){i++;require(divide(part).size()==1);String prefix=i+"/"+q.parts.size()+" - ";if(numbered)require(part.startsWith(prefix));b.append(numbered?part.substring(prefix.length()):part);cost+=SmsTariffEngine.estimate(part,SmsTariffEngine.TESTED).cost;}require(s.contentEquals(b));require(cost==q.cost);count++;}
  }
  rejects(()->SmsSendPlan.concat("⠁",s->Collections.singletonList("?"),SmsTariffEngine.TESTED));rejects(()->SmsSendPlan.concat("",SmsSendPlanTest::divide,SmsTariffEngine.TESTED));rejects(()->SmsSendPlan.concat("a",s->Arrays.asList("a",""),SmsTariffEngine.TESTED));
  require(SmsSendPlan.destination("+۹۸ (۹۱۲) ٣٤٥-٦٧٨٩").equals("+989123456789"));rejects(()->SmsSendPlan.destination("123;456"));rejects(()->SmsSendPlan.destination("123+456"));rejects(()->SmsSendPlan.destination("abc"));
  require(SmsSendPlan.split("👨‍👩‍👧‍👦".repeat(8),false,Arrays.asList(11,22,33,44,55,66,77,88),SmsSendPlanTest::divide,SmsTariffEngine.TESTED).parts.size()==2);
  System.out.println("PASS: "+count+" planning cases, exact joins, numbered split boundaries, per-part V3 costs, simulated transformation rejection, number validation, supplied grapheme boundary preservation. No real SMS sent.");
 }
}
