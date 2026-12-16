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
    static final String[] SERVICES={"Авито","Telegram","MAX"};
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
        if(s.matches("@[A-Za-z][A-Za-z0-9_]{0,31}"))s="https://t.me/"+s.substring(1);
        if(s.matches("(?i)(?:www\\.)?(?:avito\\.ru|t\\.me|max\\.ru)/.*"))s="https://"+s;
        try{
            URI uri=new URI(s);
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null||uri.getRawUserInfo()!=null||uri.getPort()!=-1||uri.getRawFragment()!=null)return null;
            String host=uri.getHost().toLowerCase(Locale.ROOT), path=uri.getRawPath();
            if(path==null||path.length()>512)return null;
            if((host.equals("avito.ru")||host.equals("www.avito.ru")||host.equals("m.avito.ru"))&&path.matches("/user/[A-Za-z0-9_-]{1,128}/profile/?"))return new Link(0,"https://www.avito.ru"+path.replaceFirst("/$",""));
            if(host.equals("t.me")||host.equals("telegram.me")){
                if(path.matches("/\\+[1-9][0-9]{6,14}/?"))return new Link(1,"https://t.me"+path.replaceFirst("/$",""));
                if(path.matches("/[A-Za-z][A-Za-z0-9_]{0,31}/?")&&!path.matches("(?i)/(share|joinchat|proxy|socks|login|addstickers|addemoji|setlanguage|confirmphone|iv|boost|giftcode|contact|resolve|settings|addlist|invoice|m|c|s)/?"))return new Link(1,"https://t.me"+path.replaceFirst("/$",""));
            }
            if((host.equals("max.ru")||host.equals("www.max.ru"))&&path.matches("/u/[A-Za-z0-9_-]{1,256}/?"))return new Link(2,"https://max.ru"+path.replaceFirst("/$",""));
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
        if(account==null||account.isEmpty()||client==null||client.isEmpty()||service<0||service>=SERVICES.length)throw new IllegalArgumentException("Invalid client scope");
        try{return MagicPerformance498.hex(MessageDigest.getInstance("SHA-256").digest((account.length()+":"+account+client.length()+":"+client+":"+service).getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}
    }
}
