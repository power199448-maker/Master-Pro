package com.masterpro.app;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

final class MagicWebKey4365 {
    private static String alias(String uid) throws Exception {
        byte[] hash=MessageDigest.getInstance("SHA-256").digest(uid.getBytes(StandardCharsets.UTF_8));
        return "web4365_"+android.util.Base64.encodeToString(hash,android.util.Base64.URL_SAFE|android.util.Base64.NO_WRAP|android.util.Base64.NO_PADDING);
    }
    private static AtomicFile file(Context c,String alias){return new AtomicFile(new File(c.getNoBackupFilesDir(),alias));}
    private static SecretKey key(String alias,boolean create) throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
        if(ks.containsAlias(alias))return (SecretKey)ks.getKey(alias,null);
        if(!create)throw new IllegalStateException();
        KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        gen.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build());return gen.generateKey();
    }
    static synchronized String load(Context c,String uid){try{
        String a=alias(uid);byte[] bytes=file(c,a).readFully();if(bytes.length!=92)return "";
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(a,false),new GCMParameterSpec(128,bytes,0,12));cipher.updateAAD(a.getBytes(StandardCharsets.UTF_8));
        String token=new String(cipher.doFinal(bytes,12,bytes.length-12),StandardCharsets.UTF_8);return token.matches("[a-f0-9]{64}")?token:"";
    }catch(Exception e){return "";}}
    static synchronized boolean save(Context c,String uid,String token){if(!token.matches("[a-f0-9]{64}"))return false;if(token.equals(load(c,uid)))return true;try{
        String a=alias(uid);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key(a,true));cipher.updateAAD(a.getBytes(StandardCharsets.UTF_8));byte[] iv=cipher.getIV(), encrypted=cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));if(iv.length!=12)return false;
        AtomicFile f=file(c,a);FileOutputStream out=f.startWrite();try{out.write(iv);out.write(encrypted);f.finishWrite(out);}catch(Exception e){f.failWrite(out);return false;}return token.equals(load(c,uid));
    }catch(Exception e){return false;}}
}
