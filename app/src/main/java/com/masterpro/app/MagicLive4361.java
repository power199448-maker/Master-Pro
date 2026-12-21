package com.masterpro.app;
import java.net.*;import java.io.*;import java.nio.charset.StandardCharsets;import org.json.*;
final class MagicLive4361 {
 static JSONArray call(JSONObject q,boolean http)throws Exception{
 if(http)throw new IOException("HTTPS required");
 HttpURLConnection c=(HttpURLConnection)new URL("https://"+MagicWebConnect4360.HOST+"/live-test.php").openConnection();
 try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(10000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");byte[] b=q.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(b.length);try(OutputStream o=c.getOutputStream()){o.write(b);}if(c.getResponseCode()!=200)throw new IOException();try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[2048];int n;while((n=in.read(buf))!=-1){if(out.size()+n>65536)throw new IOException();out.write(buf,0,n);}JSONObject r=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));if(!"demo".equals(r.optString("mode")))throw new IOException();return r.getJSONArray("rows");}}finally{c.disconnect();}
 }
}
