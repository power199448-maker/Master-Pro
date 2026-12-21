package com.masterpro.app;

import org.json.JSONObject;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;

/** Owner-only HTTPS lead transport; never logs tokens or customer data. */
final class MagicWebLeads4369 {
    static String orderId(String id, boolean test) {
        return MagicWebLeadIdentity4369.orderId(id,test);
    }
    static boolean matches(JSONObject o,String id,boolean test){
        return o!=null&&id.equals(o.optString("webLeadId4369"))&&test==o.optBoolean("webLeadTest4369")&&orderId(id,test).equals(o.optString("cloudId49"));
    }
    static JSONObject request(String token,JSONObject body) throws Exception {
        if(token==null||!token.matches("[a-f0-9]{64}"))throw new IOException("key");
        HttpsURLConnection c=(HttpsURLConnection)new URL("https://master-pro-82.ru/lead-admin.php").openConnection();
        try{
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(10000);
            c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("X-MasterPro-Key",token);c.setRequestProperty("Content-Type","application/json; charset=utf-8");
            byte[] data=body.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(data.length);
            try(OutputStream out=c.getOutputStream()){out.write(data);}
            int code=c.getResponseCode();if(code!=200)throw new IOException("HTTP "+code);
            try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>1024*1024)throw new IOException("response size");out.write(b,0,n);}
                JSONObject result=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));if(!"ok".equals(result.optString("status")))throw new IOException("API");return result;
            }
        }finally{c.disconnect();}
    }
}
