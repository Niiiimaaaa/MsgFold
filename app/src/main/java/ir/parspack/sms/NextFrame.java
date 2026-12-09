package ir.parspack.sms;

import java.nio.*;
import java.nio.charset.*;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.zip.CRC32;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.ByteArrayOutputStream;

/** New immutable wire suite. Old messages are not migrated or rewritten. */
final class NextFrame {
    static final int PLAIN=0xf0, SECURE=0xf1;
    private static final SecureRandom RNG=new SecureRandom();
    private static final byte[] DOMAIN="MsgFold-v5-PBKDF2-GCM128".getBytes(StandardCharsets.US_ASCII);
    static boolean isNext(byte[] w){return w.length>0&&((w[0]&255)==PLAIN||(w[0]&255)==SECURE);}
    static int idBytes(int id){if(id<0)throw new IllegalArgumentException("Invalid codec");return id<128?1:id<16384?2:3;}
    static int length(int id,int payload,boolean secure){return payload+idBytes(id)+(secure?33:5);}
    private static byte[] body(Codec.Packed p){ByteArrayOutputStream out=new ByteArrayOutputStream();int n=p.method;while(n>=128){out.write((n&127)|128);n>>>=7;}out.write(n);out.write(p.data,0,p.data.length);return out.toByteArray();}
    static byte[] seal(Codec.Packed p,boolean secure,char[] password)throws Exception{
        byte[] body=body(p);
        if(!secure){byte[] w=new byte[body.length+5];w[0]=(byte)PLAIN;System.arraycopy(body,0,w,1,body.length);CRC32 crc=new CRC32();crc.update(w,0,w.length-4);ByteBuffer.wrap(w,w.length-4,4).putInt((int)crc.getValue());return w;}
        try{byte[] salt=new byte[16];RNG.nextBytes(salt);byte[] ct=crypt(Cipher.ENCRYPT_MODE,password,salt,body);byte[] w=new byte[17+ct.length];w[0]=(byte)SECURE;System.arraycopy(salt,0,w,1,16);System.arraycopy(ct,0,w,17,ct.length);return w;}finally{Arrays.fill(body,(byte)0);}
    }
    static Codec.Packed open(byte[] w,char[] password)throws Exception{
        if(!isNext(w)||w.length>Codec.MAX_BYTES+40)throw new IllegalArgumentException("Invalid v5 frame");byte[] b;
        if((w[0]&255)==SECURE){if(w.length<34)throw new IllegalArgumentException("Truncated encrypted frame");b=crypt(Cipher.DECRYPT_MODE,password,Arrays.copyOfRange(w,1,17),Arrays.copyOfRange(w,17,w.length));}
        else{if(w.length<6)throw new IllegalArgumentException("Truncated frame");CRC32 crc=new CRC32();crc.update(w,0,w.length-4);if((int)crc.getValue()!=ByteBuffer.wrap(w,w.length-4,4).getInt())throw new IllegalArgumentException("Checksum failed");b=Arrays.copyOfRange(w,1,w.length-4);}
        try{int id=0,pos=0;boolean end=false;while(pos<3&&pos<b.length){int x=b[pos++]&255;id|=(x&127)<<(7*(pos-1));if(x<128){end=true;break;}}if(!end||pos!=idBytes(id)||id>41||b.length-pos>Codec.MAX_BYTES)throw new IllegalArgumentException("Unsupported codec or frame");return new Codec.Packed(id,Arrays.copyOfRange(b,pos,b.length));}finally{Arrays.fill(b,(byte)0);}
    }
    // Encode exact UTF-8 bytes to ASCII before invoking the platform KDF: no provider-specific Unicode conversion.
    private static byte[] crypt(int mode,char[] password,byte[] salt,byte[] input)throws Exception{
        if(password==null||password.length==0)throw new IllegalArgumentException("Password required");
        ByteBuffer bb=StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).encode(CharBuffer.wrap(password));byte[] utf8=new byte[bb.remaining()];bb.get(utf8);byte[] ascii=Base64.getEncoder().encode(utf8);char[] chars=new char[ascii.length];for(int i=0;i<ascii.length;i++)chars[i]=(char)(ascii[i]&255);
        byte[] kdfSalt=Arrays.copyOf(DOMAIN,DOMAIN.length+16);System.arraycopy(salt,0,kdfSalt,DOMAIN.length,16);PBEKeySpec spec=new PBEKeySpec(chars,kdfSalt,600_000,256);byte[] key=null;
        try{key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(mode,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,Arrays.copyOf(salt,12)));cipher.updateAAD(new byte[]{(byte)SECURE});return cipher.doFinal(input);}
        finally{spec.clearPassword();Arrays.fill(chars,'\0');Arrays.fill(utf8,(byte)0);Arrays.fill(ascii,(byte)0);if(bb.hasArray())Arrays.fill(bb.array(),(byte)0);if(key!=null)Arrays.fill(key,(byte)0);}
    }
}
