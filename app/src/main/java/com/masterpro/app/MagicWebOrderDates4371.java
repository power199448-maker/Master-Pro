package com.masterpro.app;
/** First recorded start for a web order; never fabricate historical dates or replace planned visit dates. */
final class MagicWebOrderDates4371 {
    private MagicWebOrderDates4371(){}
    static long start(String leadId,String before,String after,long existing,long now){
        if(existing>0)return existing;
        return leadId!=null&&leadId.matches("[a-f0-9]{32}")&&"В работе".equals(after)&&!"В работе".equals(before)&&now>0?now:0;
    }
}
