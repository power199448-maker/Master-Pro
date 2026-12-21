package com.masterpro.app;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
/** Stable UUID-compatible ID in separate test and production namespaces. */
final class MagicWebLeadIdentity4369 {
    static String orderId(String id, boolean test) {
        if(id==null||!id.matches("[a-f0-9]{32}"))throw new IllegalArgumentException("request_id");
        try{
            byte[] raw=MessageDigest.getInstance("SHA-256").digest(((test?"webtest_":"web_")+id).getBytes(StandardCharsets.US_ASCII));
            StringBuilder hex=new StringBuilder();for(int i=0;i<16;i++)hex.append(String.format(Locale.ROOT,"%02x",raw[i]&255));
            hex.setCharAt(12,'8');hex.setCharAt(16,'8');String h=hex.toString();
            return h.substring(0,8)+"-"+h.substring(8,12)+"-"+h.substring(12,16)+"-"+h.substring(16,20)+"-"+h.substring(20);
        }catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
}
