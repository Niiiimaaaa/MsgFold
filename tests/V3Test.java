package ir.parspack.sms;
import java.util.*;
import java.nio.charset.StandardCharsets;
public class V3Test {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception{
        Random r=new Random(300311);int radix=0,mix=0,frames=0;
        for(int len=0;len<=256;len++)for(int kind=0;kind<3;kind++){
            byte[] raw=new byte[len];if(kind==0)r.nextBytes(raw);else if(kind==1)Arrays.fill(raw,(byte)255);
            check(Arrays.equals(raw,Codec.unbase42(Codec.base42(raw))),"Base42 roundtrip "+len);radix++;
            check(Codec.persianWire(raw,false).length()<=Codec.base32(raw).length(),"radix regression");
        }
        for(int i=0;i<128;i++)for(int p=1;p<=4;p++){
            byte[] raw=new byte[r.nextInt(256)];r.nextBytes(raw);if(i%4==0)raw=Codec.map(ReleaseTest.S[i%ReleaseTest.S.length].getBytes(StandardCharsets.UTF_8));
            byte[] z=PpmText.mixEncode(raw,p);check(Arrays.equals(raw,PpmText.mixDecode(z,p)),"mixed roundtrip");mix++;
            if(i%16==0){boolean bad=false;try{PpmText.mixDecode(Arrays.copyOf(z,z.length-1),p);}catch(Exception e){bad=true;}check(bad,"truncation accepted");}
        }
        byte[] boundary=new byte[4096];r.nextBytes(boundary);for(int p=1;p<=4;p++)check(Arrays.equals(boundary,PpmText.mixDecode(PpmText.mixEncode(boundary,p),p)),"max mix");
        String s="برای بررسی گزارش جدید، متن فارسی و English را با فاصله و 👋 امتحان کنید.\r\n";
        char[] pass="یک عبارت آزمایشی طولانی Test 123".toCharArray();
        for(int profile=1;profile<=4;profile++){
            byte[] raw=s.getBytes(StandardCharsets.UTF_8),input=profile>=3?Compact.encode(raw):Codec.map(raw);
            Codec.Packed p=new Codec.Packed(27+profile,PpmText.mixEncode(input,profile));
            for(boolean fa:new boolean[]{false,true}){
                String z=fa?Codec.plainPacked(p,true,false):Codec.densePacked(p);
                check(!Codec.isProtected(z)&&s.equals(Codec.decode(z)),"new method plain");frames++;
                String enc=Codec.protectedPacked(p,fa,pass,false);check(Codec.isProtected(enc)&&s.equals(Codec.decode(enc,pass)),"new method protected");frames++;
                boolean bad=false;try{Codec.decode(enc,"wrong".toCharArray());}catch(Exception e){bad=true;}check(bad,"wrong password");
                int pos=enc.length()/2;String alphabet=Codec.wireAlphabet(enc,fa);char c=alphabet.charAt((alphabet.indexOf(enc.charAt(pos))+1)%alphabet.length());bad=false;try{Codec.decode(enc.substring(0,pos)+c+enc.substring(pos+1),pass);}catch(Exception e){bad=true;}check(bad,"tamper accepted");
            }
        }
        List<byte[]> train=new ArrayList<>();for(String t:new String[]{"Hello, testing the new model.","سلام، مدل تازه را آزمایش میکنیم.","Another original example.","از شما بابت همکاری تشکر میکنم."})train.add(Codec.map(t.getBytes(StandardCharsets.UTF_8)));
        PpmText.ExternalModel external=PpmText.trainExternal(train,1024);byte[] mapped=Codec.map(s.getBytes(StandardCharsets.UTF_8));check(Arrays.equals(mapped,external.decode(external.encode(mapped))),"external model roundtrip");
        java.io.ByteArrayOutputStream a=new java.io.ByteArrayOutputStream(),b=new java.io.ByteArrayOutputStream();external.save(a);PpmText.trainExternal(train,1024).save(b);check(Arrays.equals(a.toByteArray(),b.toByteArray()),"nondeterministic export");
        check(Codec.smsParts("a ".repeat(80))==1&&Codec.smsParts("^".repeat(81))==2&&Codec.smsParts("س".repeat(71))==2,"SMS estimates");
        Arrays.fill(pass,'\0');System.out.println("PASS: "+radix+" Base42 roundtrips; "+mix+" mixed model roundtrips; 32 truncation checks; 4 max-size checks; "+frames+" forced new-format frames; 8 wrong passwords; 8 tamper checks; deterministic external-model export; SMS estimates.");
    }
}
