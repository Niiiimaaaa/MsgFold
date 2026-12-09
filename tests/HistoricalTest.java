package ir.parspack.sms;
import java.nio.file.*;import java.nio.charset.StandardCharsets;import java.util.*;
public class HistoricalTest {
 static String un(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
 public static void main(String[] args)throws Exception{int count=0;Map<String,Integer> by=new LinkedHashMap<>();for(String row:Files.readAllLines(Path.of("tests/historical-v5.tsv"))){if(row.isBlank())continue;String[] a=row.split("\t",-1);String text=un(a[2]),wire=un(a[3]),password=un(a[4]);char[] pw=password.toCharArray();boolean encrypted=!password.isEmpty();try{boolean detected=Codec.isProtected(wire);if(detected!=encrypted)throw new AssertionError("Wrong protection detection");String actual=encrypted?Codec.decodeAuthenticated(wire,pw):Codec.decode(wire);if(!actual.equals(text))throw new AssertionError("Not lossless");count++;by.merge(a[0],1,Integer::sum);}catch(Throwable e){throw new AssertionError(a[0]+" / "+a[1]+" / fixture "+count,e);}finally{Arrays.fill(pw,'\0');}}
 for(var e:by.entrySet())System.out.println("PASS historical "+e.getKey()+": "+e.getValue()+" frames");if(by.size()!=18)throw new AssertionError("Historical archive missing");System.out.println("PASS "+count+" source-generated historical fixtures from "+by.size()+" archives, exact Unicode and protection detection.");}
}
