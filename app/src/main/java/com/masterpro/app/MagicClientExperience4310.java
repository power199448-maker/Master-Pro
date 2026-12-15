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
    private MagicClientExperience4310(){}
}
