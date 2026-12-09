package ir.parspack.sms;
import java.util.Arrays;
final class DesktopTest {
    static void run(){
        String[] samples={"سلام، فردا صبح ساعت ۸ بیا.\nنیم‌فاصله 😃", "Hello!\nhttps://example.com/a?x=1", "  Mixed فارسی & English\r\n\t", "  رمز فارسی با فاصله  "};
        int count=0;
        if(DesktopApp.smsParts("a ".repeat(80))!=1 || DesktopApp.smsParts("^".repeat(81))!=2 || DesktopApp.smsParts("س".repeat(71))!=2 || DesktopApp.smsParts("" )!=0) throw new AssertionError("SMS estimate");
        try{
            for(String s:samples)for(boolean fa:new boolean[]{false,true})for(boolean secure:new boolean[]{false,true}){
                char[] pw="  مشترک Password 🔑  ".toCharArray();
                String mobile=secure?Codec.encodeProtected(s,fa,pw):fa?Codec.encode(s,true):Codec.encodeDense(s);
                if(!s.equals(DesktopApp.transform(mobile,true,false,secure,pw)))throw new AssertionError("Mobile codec to desktop");
                String desktop=DesktopApp.transform(s,false,fa,secure,pw);
                if(!s.equals(Codec.decode(desktop,pw)))throw new AssertionError("Desktop to mobile codec");
                if(secure){boolean rejected=false;try{DesktopApp.transform(desktop,true,false,true,"wrong".toCharArray());}catch(Exception e){rejected=true;}if(!rejected)throw new AssertionError("Wrong password accepted");}
                Arrays.fill(pw,'\0');count++;
            }
            // Fixed v3.1.0 JAR fixtures: same Unicode password and plaintext across providers.
            char[] goldenPass="  آزمون فارسی 👋 Unicode  ".toCharArray();
            String goldenText="  Golden test سلام‌دنیا 🔑\n";
            try {
                for(String fixture:new String[]{"kD%=TJ+P@<eh=ndt@Y-IEbwsfXk!rg0'iMsbLVILF4Tw:$7oJ+6WR13Vkuv7-@zC","۰خغجکیندذص۸نپعدذژعهد۹۵طغعبلصدس۹کلوغدغ۰ع۳۱سبحذ۲ف۸۱او۲ی۷تذد۴۱فغقثه۲۱ذ۷دهبح۴تذ۲ذک"}) {
                    if(!goldenText.equals(Codec.decode(fixture,goldenPass)))throw new AssertionError("Unicode golden fixture");
                }
            } finally {Arrays.fill(goldenPass,'\0');}
            System.out.println("PASS: 2 fixed encrypted v3.1.0 Unicode-password golden fixtures.");
            System.out.println("PASS: "+count+" bidirectional desktop/shared-mobile-codec combinations; wrong passwords rejected.");
        }catch(Exception e){throw new IllegalStateException(e);}
    }
}
