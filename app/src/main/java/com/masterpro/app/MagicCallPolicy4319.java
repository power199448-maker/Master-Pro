package com.masterpro.app;

import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Exact phone matching only. No suffix/fuzzy matching or call history. */
final class MagicCallPolicy4319 {
    private MagicCallPolicy4319(){}
    static String number(String raw){
        if(raw==null)return "";
        String s=raw.replaceAll("[\\p{Zs}]"," ").trim();
        if(!s.matches("\\+?[0-9()\\s\\p{Pd}]+"))return "";
        String d=s.replaceAll("[^0-9]", "");
        if(!s.startsWith("+")){
            if(d.length()==10)d="7"+d;
            else if(d.length()==11&&d.startsWith("8"))d="7"+d.substring(1);
            else if(!(d.length()==11&&d.startsWith("7")))return "";
        }
        return d.length()>=8&&d.length()<=15&&!d.startsWith("0")?d:"";
    }
    static String preview(String s){if(s==null)return "";s=s.trim();int n=s.codePointCount(0,s.length());return n<=160?s:s.substring(0,s.offsetByCodePoints(0,160))+"…";}
    static String hash(String s){try{return MagicPerformance498.hex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
    static Map<String,String> index(Map<String,? extends Collection<String>> groups){
        Map<String,String> result=new LinkedHashMap<>();Set<String> ambiguous=new HashSet<>();
        for(Map.Entry<String,? extends Collection<String>> group:groups.entrySet())for(String raw:group.getValue()){
            String n=number(raw);if(n.isEmpty())continue;String h=hash(n);
            String old=result.putIfAbsent(h,group.getKey());if(old!=null&&!old.equals(group.getKey()))ambiguous.add(h);
        }
        for(String h:ambiguous)result.remove(h);return result;
    }
}
