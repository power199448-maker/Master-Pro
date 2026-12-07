package com.masterpro.app;

import java.time.*;
import java.util.*;

/** Pure rules for local reminder scheduling. No financial or cloud data. */
final class MagicReminderPolicy {
    static final long MIN=60000L, DAY=86400000L;
    static final String[] KINDS={"early","soon","late","work","parts"};
    static final String[] LABELS={"Предстоящий выезд","Скоро выезд","Просроченный выезд","Долго в работе","Ожидание запчастей"};
    static final int[] DEFAULTS={60,15,30,3,2};
    static boolean closed(String s){return "Выполнен".equals(s)||"Отменён".equals(s)||"Отказ от ремонта".equals(s);}
    static boolean visit(String s,String type){return "Выезд на дом".equals(type)&&("Новый".equals(s)||"Согласован".equals(s));}
    static long due(int kind,int amount,long visit,long since){if(kind<3)return visit<=0?0:visit+(kind==2?1:-1)*amount*MIN;return since<=0?0:since+amount*DAY;}
    static boolean eligible(int kind,String status,String type){return kind<3?visit(status,type):kind==3?"В работе".equals(status):"Ожидает запчасти".equals(status);}
    static long quietUntil(long time,boolean quiet,int start,int end,ZoneId zone){
        if(!quiet||start==end)return time;
        ZonedDateTime z=Instant.ofEpochMilli(time).atZone(zone);int minute=z.getHour()*60+z.getMinute();
        boolean inside=start<end?minute>=start&&minute<end:minute>=start||minute<end;
        if(!inside)return time;LocalDate day=z.toLocalDate();if(start>end&&minute>=start)day=day.plusDays(1);
        return day.atTime(end/60,end%60).atZone(zone).toInstant().toEpochMilli();
    }
    // Expired advance reminders must not masquerade as upcoming visits after a delay.
    static boolean expired(int kind,long now,long visit,long due,long soonDue){return kind==0?now>=Math.min(visit,soonDue>due?soonDue:visit):kind==1?now>=visit:kind==2?now>due+DAY:false;}
    static int limit(int kind,int value){return Math.max(1,Math.min(kind<3?1440:365,value));}
}
