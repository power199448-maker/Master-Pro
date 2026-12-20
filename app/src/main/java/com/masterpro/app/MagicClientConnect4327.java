package com.masterpro.app;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only ordinary HTTPS profile URLs. Never launch arbitrary schemes or trust shared intent extras. */
final class MagicClientConnect4327 {
    static final String EXTRA="clientConnect4327Url";
    static final String[] SERVICES={"Авито"};
    // Preserve legacy key indices for cleanup and rollback. Only index 0 is active.
    static final int LEGACY_SERVICE_COUNT=3;
    static final int MAX_INPUT=8192;
    // Android already uses Unicode character classes; the JVM-only flag throws on Android 14/15.
    // Explicit Unicode separators also keep desktop Java tests consistent with Android.
    private static final Pattern LINK=Pattern.compile("(?i)https://[^\\s<>\"'\\p{Z}\\x{0085}]+");
    static final class Link {
        final int service; final String url;
        Link(int service,String url){this.service=service;this.url=url;}
    }
    static Link parse(String raw){
        if(raw==null||raw.length()>MAX_INPUT)return null;
        String s=raw.trim();
        if(s.matches("(?i)(?:www\\.)?avito\\.ru/.*"))s="https://"+s;
        try{
            URI uri=new URI(s);
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null||uri.getRawUserInfo()!=null||uri.getPort()!=-1||uri.getRawFragment()!=null)return null;
            String host=uri.getHost().toLowerCase(Locale.ROOT), path=uri.getRawPath();
            if(path==null||path.length()>512)return null;
            if((host.equals("avito.ru")||host.equals("www.avito.ru")||host.equals("m.avito.ru"))&&(path.matches("/user/[A-Za-z0-9_-]{1,128}/profile/?")||path.matches("/brands/i[0-9]{1,32}/?")))return new Link(0,"https://www.avito.ru"+path.replaceFirst("/$",""));
        }catch(Exception ignored){}
        return null;
    }
    static Link extract(String shared){
        Link direct=parse(shared);if(direct!=null)return direct;
        if(shared==null||shared.length()>MAX_INPUT)return null;
        Matcher m=LINK.matcher(shared);Link found=null;
        while(m.find()){
            Link link=parse(m.group().replaceFirst("[.,;!?)\\]]+$",""));
            if(link!=null){if(found!=null&&!found.url.equals(link.url))return null;found=link;}
        }
        return found;
    }
    static String key(String account,String client,int service){
        if(account==null||account.isEmpty()||client==null||client.isEmpty()||service<0||service>=LEGACY_SERVICE_COUNT)throw new IllegalArgumentException("Invalid client scope");
        try{return MagicPerformance498.hex(MessageDigest.getInstance("SHA-256").digest((account.length()+":"+account+client.length()+":"+client+":"+service).getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}
    }
}
