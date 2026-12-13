package com.masterpro.app;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Presentation only: never substitute creation or planned time for a missing closure. */
final class MagicCompact437 {
    private MagicCompact437() {}
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("dd.MM.yyyy · HH:mm",Locale.ROOT);
    static String date(long stamp,ZoneId zone){
        return stamp<=0?"Не указана":FORMAT.format(Instant.ofEpochMilli(stamp).atZone(zone));
    }
}
