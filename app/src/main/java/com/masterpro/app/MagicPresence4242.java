package com.masterpro.app;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Format confirmed presence in the viewer's local calendar, independently of Android UI. */
final class MagicPresence4242 {
    private static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT);
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm",Locale.ROOT);
    private MagicPresence4242() {}

    static String lastVisit(long at,long now,ZoneId zone) {
        if(at<=0 || at-now>15000L)return "Время визита неизвестно";
        at=Math.min(at,now);
        ZonedDateTime seen=Instant.ofEpochMilli(at).atZone(zone);
        ZonedDateTime current=Instant.ofEpochMilli(now).atZone(zone);
        long days=ChronoUnit.DAYS.between(seen.toLocalDate(),current.toLocalDate());
        if(days==0){
            long minutes=(now-at)/60000L;
            if(minutes==0)return "был в сети только что";
            if(minutes<60)return "был в сети "+minutes+" мин назад";
            return "был в сети "+(minutes/60)+" ч назад";
        }
        if(days==1)return "был в сети вчера в "+TIME.format(seen);
        if(days==2)return "был в сети позавчера в "+TIME.format(seen);
        return DATE.format(seen);
    }
}
