package com.masterpro.app;

/** Pure presentation rules; no client identity or storage changes. */
final class MagicClientExperience4310 {
    static final int PAGE_SIZE=5;
    static int compare(long a,int ai,long b,int bi){int c=Long.compare(b,a);return c!=0?c:Integer.compare(bi,ai);}
    static int nextLimit(int limit){return limit>Integer.MAX_VALUE-PAGE_SIZE?Integer.MAX_VALUE:Math.max(0,limit)+PAGE_SIZE;}
    static String title(String name,String address,String phone){
        for(String value:new String[]{name,address,phone})if(value!=null&&!value.trim().isEmpty())return value.trim();
        return "Клиент без контактов";
    }
    static String timelineDay(long stamp,java.time.ZoneId zone){
        return stamp<=0?"":java.time.Instant.ofEpochMilli(stamp).atZone(zone).toLocalDate().toString();
    }
    static String timelineAddress(String address){return address==null||address.trim().isEmpty()?"Адрес не указан":address.trim();}
    private static String normalizedLine(String value){return value==null?"":value.replace(' ',' ').trim().replaceAll("\\s+"," ").toLowerCase(java.util.Locale.ROOT);}
    static String timelineName(String name,String address,String firstPhone){
        String n=normalizedLine(name);if(n.isEmpty()||n.equals(normalizedLine(address))||n.equals(normalizedLine(firstPhone)))return "";
        String raw=name.trim(),a=address==null?"":address.trim();
        // Some clients were named "address + comment". Show the unique suffix without changing the saved name.
        if(!a.isEmpty()&&raw.length()>a.length()&&raw.regionMatches(true,0,a,0,a.length())){
            char next=raw.charAt(a.length());
            if(Character.isWhitespace(next)||next=='\u00a0'||next==','||next==';'||next==':'){
                String suffix=raw.substring(a.length()).replaceFirst("^[\\s,;:]+","").trim();
                if(!suffix.isEmpty())return suffix;
            }
        }
        return raw;
    }
    private MagicClientExperience4310(){}
}
