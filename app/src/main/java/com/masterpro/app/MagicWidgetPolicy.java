package com.masterpro.app;

import java.time.*;

/** Pure display rules. The accounting engine remains in Magic Daily Finance. */
final class MagicWidgetPolicy {
    static final long FRESH_MS=30*60*1000L;
    static boolean fresh(long stamp,long now){return stamp>0&&now>=stamp&&now-stamp<FRESH_MS;}
    static boolean sameDay(long stamp,long now,ZoneId zone){return stamp>0&&Instant.ofEpochMilli(stamp).atZone(zone).toLocalDate().equals(Instant.ofEpochMilli(now).atZone(zone).toLocalDate());}
    static boolean upcoming(String status,long date,long now){return ("Новый".equals(status)||"Согласован".equals(status))&&date>0&&date>=now;}
    static boolean pending(String status,long date,long now){return ("Новый".equals(status)||"Согласован".equals(status))&&date>0&&date<now;}
    static boolean reveal(boolean access,boolean configured,boolean valid){return access&&configured&&valid;}
    static String finance(boolean visible,String value){return visible&&value!=null&&!value.isEmpty()?value:"—";}
    static boolean matches(String expected,String actual,long expectedId,long actualId){return expected!=null&&!expected.isEmpty()&&expected.equals(actual)&&expectedId>0&&expectedId==actualId;}
}
