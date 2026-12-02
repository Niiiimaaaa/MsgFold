package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
public class V31Test {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception{
        Random r=new Random(310021);int words=0,mixes=0,frames=0;
        for(int i=0;i<100;i++){
            byte[] raw=new byte[r.nextInt(300)];r.nextBytes(raw);
            if(i%3==0)raw=V31Benchmark.FRESH[i%V31Benchmark.FRESH.length].getBytes(StandardCharsets.UTF_8);
            for(boolean fa:new boolean[]{true,false}){
                byte[] tokens=WordText.encode(raw,fa);check(Arrays.equals(raw,WordText.decode(tokens,fa)),"word roundtrip");words++;
                byte[] z=PpmText.wordEncode(tokens,fa);check(Arrays.equals(tokens,PpmText.wordDecode(z,fa)),"word mix");mixes++;
                if(i%10==0){boolean bad=false;try{PpmText.wordDecode(Arrays.copyOf(z,z.length-1),fa);}catch(Exception e){bad=true;}check(bad,"word mix truncation");}
            }
            for(int p=1;p<=4;p++){
                byte[] z=PpmText.mix31Encode(raw,p);check(Arrays.equals(raw,PpmText.mix31Decode(z,p)),"mix31 roundtrip");mixes++;
                if(i%10==0){boolean bad=false;try{PpmText.mix31Decode(Arrays.copyOf(z,z.length-1),p);}catch(Exception e){bad=true;}check(bad,"mix31 truncation");}
            }
        }
        String s="برای خواندن متن فارسی، English و emoji 🌷\r\n\t  ";byte[] raw=s.getBytes(StandardCharsets.UTF_8);
        char[] pass="Test only / آزمایش".toCharArray();
        for(int method=32;method<40;method++){
            byte[] data;
            if(method<36){int p=method-31;data=PpmText.mix31Encode(p>=3?Compact.encode(raw):Codec.map(raw),p);}
            else {boolean fa=method%2==0;data=WordText.encode(raw,fa);if(method>=38)data=PpmText.wordEncode(data,fa);}
            Codec.Packed p=new Codec.Packed(method,data);
            for(String z:new String[]{Codec.densePacked(p),Codec.plainPacked(p,false,false),Codec.plainPacked(p,true,false)}){check(!Codec.isProtected(z)&&s.equals(Codec.decode(z)),"new plain "+method);frames++;}
            for(boolean fa:new boolean[]{true,false}){
                String z=Codec.protectedPacked(p,fa,pass,false);check(Codec.isProtected(z)&&s.equals(Codec.decode(z,pass)),"new secure "+method);frames++;
                boolean bad=false;try{Codec.decode(z,"wrong".toCharArray());}catch(Exception e){bad=true;}check(bad,"wrong key");
                String alpha=Codec.wireAlphabet(z,fa);int i=z.length()/2;String tamper=z.substring(0,i)+alpha.charAt((alpha.indexOf(z.charAt(i))+1)%alpha.length())+z.substring(i+1);bad=false;try{Codec.decode(tamper,pass);}catch(Exception e){bad=true;}check(bad,"tamper");
            }
        }
        for(byte[] b:new byte[][]{{(byte)255},{(byte)255,0},{(byte)254},{(byte)254,(byte)255}}){boolean bad=false;try{WordText.decode(b,true);}catch(Exception e){bad=true;}check(bad,"malformed token");}
        check(Codec.pack(s,true).method<24,"legacy mode");
        check(Codec.smsParts("A".repeat(152)+"^"+"A".repeat(152))==3,"GSM escape boundary");
        check(Codec.smsParts("ا".repeat(66)+"😀"+"ا".repeat(66))==3,"surrogate boundary");
        for(int target:new int[]{24,32,40})for(boolean secure:new boolean[]{false,true})for(boolean fa:new boolean[]{false,true}){
            Codec.Encoded z=Codec.encodeCompared(s,fa,secure,pass,target);
            check(s.equals(Codec.decode(z.text,pass)),"compared roundtrip");
            check(z.text.length()==(fa?z.persianChars:z.englishChars),"compared character count");
            check(Codec.smsParts(z.text)==(fa?z.persianSms:z.englishSms),"compared SMS count");
        }
        Arrays.fill(pass,'\0');System.out.println("PASS: "+words+" word token roundtrips; "+mixes+" mixture roundtrips; 60 truncated arithmetic rejections; "+frames+" forced frames; 16 wrong passwords; 16 tamper rejections; 4 malformed token checks; SMS boundary checks; 12 compared output and compatibility checks.");
    }
}
