package ir.parspack.sms;
import java.util.*;import java.nio.charset.StandardCharsets;import java.nio.file.*;
public class InteropProbe {
 public static void main(String[] args)throws Exception{
  char[] pw="compatibility test only".toCharArray();
  if(args[0].equals("check")){int count=0;for(String line:Files.readAllLines(Path.of(args[1]))){String[] a=line.split("\t");String src=new String(Base64.getDecoder().decode(a[0]),StandardCharsets.UTF_8);if(!src.equals(Codec.decode(new String(Base64.getDecoder().decode(a[1]),StandardCharsets.UTF_8),pw)))throw new AssertionError("interop");count++;}System.out.println("PASS: "+count+" cross-version frames");return;}
  for(String s:new String[]{"سلام، فردا چه برنامه‌ای داری؟","We need to talk about the document before tomorrow.","  Mixed فارسی 😃\n\t  "})for(boolean fa:new boolean[]{false,true})for(boolean secure:new boolean[]{false,true}){
    String z;if(args[0].equals("legacy")){if(secure)z=(String)Codec.class.getMethod("encodeProtected",String.class,boolean.class,char[].class,boolean.class).invoke(null,s,fa,pw,true);else if(fa)z=(String)Codec.class.getMethod("encode",String.class,boolean.class,boolean.class).invoke(null,s,true,true);else z=(String)Codec.class.getMethod("encodeDense",String.class,boolean.class).invoke(null,s,true);}else z=secure?Codec.encodeProtected(s,fa,pw):fa?Codec.encode(s,true):Codec.encodeDense(s);
    System.out.println(Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8))+"\t"+Base64.getEncoder().encodeToString(z.getBytes(StandardCharsets.UTF_8)));
  }
 }
}
