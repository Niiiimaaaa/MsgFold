package ir.parspack.sms;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;

/** Fixed prefix codes with exact UTF-8 byte escapes. Versioned tables, no normalization. */
final class LegacyBitText {
    private static final String FA=" اریندموبتهسکزشگفخعلجپحطچقصرذثضظغژآءئؤأةيكة‌،؟؛.0123456789۰۱۲۳۴۵۶۷۸۹!\n\r-:/@_";
    private static final String EN=" etaoinshrdlucmfwypvbgkjqxz.,0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ!?-_:/@&=%+#\n\r\t()[]";
    private static final String MIX=" اریندموبتهسکزشگفخعلجپحطچقصرذثضظغژآءئؤأةيكة‌،؟؛.etaoinshrdlucmfwypvbgkjqxz0123456789!?-_:/@&=%+#\n";
    private static final byte[][][] TABLES={table(FA),table(EN),table(MIX)};
    private static byte[][] table(String s){LinkedHashSet<Character> chars=new LinkedHashSet<>();for(char c:s.toCharArray())chars.add(c);byte[][] a=new byte[Math.min(94,chars.size())][];int i=0;for(char c:chars){if(i==a.length)break;a[i++]=String.valueOf(c).getBytes(StandardCharsets.UTF_8);}return a;}
    static byte[] encode(byte[] raw,int mode){byte[][] table=TABLES[mode];Writer w=new Writer();for(int i=0;i<raw.length;){int best=-1;for(int j=0;j<table.length;j++){byte[] p=table[j];if(p.length>raw.length-i||p[0]!=raw[i])continue;if(p.length==1||(p.length==2&&p[1]==raw[i+1])||(p.length==3&&p[1]==raw[i+1]&&p[2]==raw[i+2])){best=j;break;}}
        if(best<0){w.put(31,5);w.put(63,6);w.put(raw[i++]&255,8);}else{if(best<31)w.put(best,5);else{w.put(31,5);w.put(best-31,6);}i+=table[best].length;}}
        return w.finish();}
    static byte[] decode(byte[] stream,int mode){if(stream.length==0)bad();int pad=stream[0]&255;if(pad>7||(stream.length==1&&pad!=0)||(pad>0&&(stream[stream.length-1]&((1<<pad)-1))!=0))bad();int bits=(stream.length-1)*8-pad;Reader r=new Reader(stream,bits);ByteArrayOutputStream out=new ByteArrayOutputStream();byte[][] table=TABLES[mode];while(r.pos<bits){int v=r.get(5);if(v==31){v=r.get(6);if(v==63){out.write(r.get(8));if(out.size()>LegacyCodec.MAX_BYTES)bad();continue;}v+=31;}if(v>=table.length)bad();byte[] a=table[v];out.write(a,0,a.length);if(out.size()>LegacyCodec.MAX_BYTES)bad();}return out.toByteArray();}
    private static class Writer{ByteArrayOutputStream o=new ByteArrayOutputStream();int buf,n;void put(int v,int b){buf=(buf<<b)|v;n+=b;while(n>=8){n-=8;o.write((buf>>>n)&255);}}byte[] finish(){int pad=(8-n)%8;if(n>0)o.write((buf<<pad)&255);byte[] b=o.toByteArray(),a=new byte[b.length+1];a[0]=(byte)pad;System.arraycopy(b,0,a,1,b.length);return a;}}
    private static class Reader{byte[] b;int pos,max;Reader(byte[] b,int m){this.b=b;max=m;}int get(int n){if(pos+n>max)bad();int v=0;for(int i=0;i<n;i++,pos++)v=(v<<1)|((b[1+pos/8]>>>(7-pos%8))&1);return v;}}
    private static void bad(){throw new IllegalArgumentException("Invalid bit text");}
}
