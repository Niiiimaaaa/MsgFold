package ir.parspack.sms;

import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Stores only a wrapped shared key. The wrapping key never leaves Android Keystore. */
final class KeyVault {
    private static final String ALIAS="parspack.shared.wrap.v1";
    private final SharedPreferences prefs;
    KeyVault(SharedPreferences prefs){this.prefs=prefs;}
    private SecretKey wrappingKey(boolean create) throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(ks.containsAlias(ALIAS))return (SecretKey)ks.getKey(ALIAS,null);
        if(!create)throw new IllegalStateException("Key unavailable");
        KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).setRandomizedEncryptionRequired(true).build());return kg.generateKey();
    }
    byte[] load() throws Exception {
        String wrapped=prefs.getString("wrapped",null);
        if(wrapped!=null){byte[] wire=Base64.getDecoder().decode(wrapped);if(wire.length!=44)throw new IllegalArgumentException("Invalid key record");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,wrappingKey(false),new GCMParameterSpec(128,Arrays.copyOf(wire,12)));byte[] k=c.doFinal(wire,12,wire.length-12);if(k.length!=16)throw new IllegalArgumentException("Invalid key");return k;}
        String old=prefs.getString("shared",null);if(old==null)return null;byte[] k=Codec.importKey(old);save(k);return k;
    }
    void save(byte[] k) throws Exception {
        if(k.length!=16)throw new IllegalArgumentException("Invalid key");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,wrappingKey(true));byte[] iv=c.getIV();if(iv.length!=12)throw new IllegalStateException("Unexpected IV length");byte[] enc=c.doFinal(k);byte[] wire=Arrays.copyOf(iv,iv.length+enc.length);System.arraycopy(enc,0,wire,iv.length,enc.length);
        if(!prefs.edit().putString("wrapped",Base64.getEncoder().encodeToString(wire)).remove("shared").commit())throw new IllegalStateException("Could not save key");
    }
}
