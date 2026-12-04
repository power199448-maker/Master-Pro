package com.masterpro.app;

import java.io.*;
import java.security.MessageDigest;
import java.util.zip.*;

/** Create a single-APK archive; verify exactly the bytes being shared. */
final class MagicAppShare {
    static void write(File apk,File target,String name,String sha)throws Exception{
        if(!name.matches("[A-Za-z0-9._-]+\\.apk"))throw new IOException("Некорректное имя APK");
        MessageDigest digest=MessageDigest.getInstance("SHA-256");boolean complete=false;
        try{
            try(InputStream in=new BufferedInputStream(new FileInputStream(apk));ZipOutputStream out=new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(target)))){
                out.putNextEntry(new ZipEntry(name));byte[] buf=new byte[65536];int n;
                while((n=in.read(buf))!=-1){digest.update(buf,0,n);out.write(buf,0,n);}out.closeEntry();
            }
            StringBuilder hex=new StringBuilder();for(byte b:digest.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
            if(!sha.equals(hex.toString()))throw new IOException("Контрольная сумма отправляемого APK не совпадает");complete=true;
        }finally{if(!complete)target.delete();}
    }
}
