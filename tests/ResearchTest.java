package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
/** New model tests; no private messages. */
public class ResearchTest {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception{
        Random r=new Random(220042);int count=0;
        for(int i=0;i<160;i++){
            byte[] raw=new byte[r.nextInt(300)];r.nextBytes(raw);
            if(i%3==0)raw=Codec.map(FinalBenchmark.EXTRA[i%FinalBenchmark.EXTRA.length].getBytes(StandardCharsets.UTF_8));
            for(int profile=1;profile<=4;profile++){
                boolean c=profile>=3;int order=c?2:3;
                byte[] z=PpmText.encode(raw,c,order,profile);
                check(Arrays.equals(raw,PpmText.decode(z,c,order,profile)),"profile direct roundtrip");count++;
                if(i%16==0){boolean rejected=false;try{PpmText.decode(Arrays.copyOf(z,z.length-1),c,order,profile);}catch(Exception e){rejected=true;}check(rejected,"truncated profile");}
            }
        }
        boolean[] seen=new boolean[4];int selected=0;char[] key="Test only — رمز مشترک".toCharArray();
        List<String> all=new ArrayList<>(Arrays.asList(ReleaseTest.S));all.addAll(Arrays.asList(FinalBenchmark.EXTRA));all.addAll(Arrays.asList(ResearchBenchmark.EXTRA));
        for(String text:all){
            Codec.Packed previous=Codec.pack(text,true),now=Codec.packLimit(text,28);
            check(previous.method<24&&now.data.length<=previous.data.length,"candidate regression");
            for(boolean fa:new boolean[]{false,true}){
                String legacy=fa?Codec.encode(text,true,true):Codec.encodeDense(text,true);
                String advanced=fa?Codec.plainPacked(now,true,true):Codec.densePacked(now);
                check(advanced.length()<=legacy.length(),"wire regression");
                check(text.equals(Codec.decode(legacy))&&text.equals(Codec.decode(advanced)),"wire roundtrip");
            }
            check(text.equals(Codec.decode(Codec.encode(text))),"base64 roundtrip");
            if(now.method>=24&&!seen[now.method-24]){
                seen[now.method-24]=true;selected++;
                for(boolean fa:new boolean[]{false,true})for(boolean legacy:new boolean[]{false,true}){
                    String z=Codec.protectedPacked(legacy?previous:now,fa,key,true);
                    check(Codec.isProtected(z)&&text.equals(Codec.decode(z,key)),"protected compatibility");
                    boolean bad=false;try{Codec.decode(z,"incorrect".toCharArray());}catch(Exception e){bad=true;}check(bad,"wrong passphrase");
                    int pos=z.length()/2;String alphabet=Codec.wireAlphabet(z,fa);
                    String tampered=z.substring(0,pos)+alphabet.charAt((alphabet.indexOf(z.charAt(pos))+1)%alphabet.length())+z.substring(pos+1);
                    bad=false;try{Codec.decode(tampered,key);}catch(Exception e){bad=true;}check(bad,"tamper accepted");
                }
            }
        }
        Arrays.fill(key,'\0');check(selected==4,"all four new method IDs must be selected by a test");
        System.out.println("PASS: "+count+" direct new-profile roundtrips; 40 truncation rejections; "+all.size()+" inputs without regression; all 4 new IDs exercised with both alphabets and encryption, wrong passwords and tampering.");
    }
}
