package ir.parspack.sms;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CodingErrorAction;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
/** App-private preferences contain only authenticated ciphertext. */
final class KeyVault {
 private static final String ALIAS="parspack.passphrase.wrap.v2", RECORD="wrapped_passphrase_v2";
 private final SharedPreferences prefs;
 KeyVault(SharedPreferences prefs){this.prefs=prefs;}
 boolean has(){return prefs.contains(RECORD);}
 private KeyStore store() throws Exception {KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);return ks;}
 private SecretKey key(boolean create)throws Exception{
  KeyStore ks=store();if(ks.containsAlias(ALIAS))return (SecretKey)ks.getKey(ALIAS,null);
  if(!create)throw new IllegalStateException("Wrapping key unavailable");
  KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  kg.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).setRandomizedEncryptionRequired(true).build());return kg.generateKey();
 }
 void save(char[] password)throws Exception{
  if(password==null||password.length==0)throw new IllegalArgumentException("Empty password");
  ByteBuffer bb=StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT).encode(CharBuffer.wrap(password));byte[] plain=new byte[bb.remaining()];bb.get(plain);
  try{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key(true));byte[] iv=c.getIV();if(iv.length!=12)throw new IllegalStateException("Unexpected IV");byte[] enc=c.doFinal(plain);byte[] wire=Arrays.copyOf(iv,iv.length+enc.length);System.arraycopy(enc,0,wire,iv.length,enc.length);if(!prefs.edit().putString(RECORD,Base64.getEncoder().encodeToString(wire)).commit())throw new IllegalStateException("Save failed");}
  finally{Arrays.fill(plain,(byte)0);if(bb.hasArray())Arrays.fill(bb.array(),(byte)0);}
 }
 char[] load()throws Exception{
  String record=prefs.getString(RECORD,null);if(record==null)return null;byte[] wire=Base64.getDecoder().decode(record);if(wire.length<29)throw new IllegalArgumentException("Invalid record");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,Arrays.copyOf(wire,12)));byte[] plain=c.doFinal(wire,12,wire.length-12);
  try{CharBuffer cb=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(plain));char[] result=new char[cb.remaining()];cb.get(result);if(cb.hasArray())Arrays.fill(cb.array(),'\0');return result;}finally{Arrays.fill(plain,(byte)0);}
 }
 void forget()throws Exception{if(!prefs.edit().remove(RECORD).commit())throw new IllegalStateException("Delete failed");store().deleteEntry(ALIAS);}
}
