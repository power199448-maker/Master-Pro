package com.masterpro.app;

import java.util.*;
import java.text.SimpleDateFormat;
import java.util.regex.Pattern;

/** Date parsing and bounded per-instance cache; no Android or account state. */
final class MagicDates {
    /** Display only: local calendar day, never elapsed 24-hour intervals. */
    static String visitLabel478(Date visit, Date now, TimeZone zone) {
        if (visit == null) return "Дата не указана";
        java.time.ZoneId id = zone.toZoneId();
        java.time.LocalDate day = visit.toInstant().atZone(id).toLocalDate();
        java.time.LocalDate today = now.toInstant().atZone(id).toLocalDate();
        if (day.equals(today)) return "Сегодня";
        if (day.equals(today.plusDays(1))) return "Завтра";
        String[] months = {"январь", "февраль", "март", "апрель", "май", "июнь", "июль", "август", "сентябрь", "октябрь", "ноябрь", "декабрь"};
        return String.format(Locale.ROOT, "%02d %s %04d", day.getDayOfMonth(), months[day.getMonthValue()-1], day.getYear());
    }

    private static final String[] patterns = {
            "dd.MM.yyyy HH:mm", "dd.MM.yy HH:mm",
            "dd.MM.yyyy", "dd.MM.yy"
        };

    private static final String[] regex = {
            "\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}",
            "\\d{2}\\.\\d{2}\\.\\d{2} \\d{2}:\\d{2}",
            "\\d{2}\\.\\d{2}\\.\\d{4}",
            "\\d{2}\\.\\d{2}\\.\\d{2}"
        };

    private static final Pattern[] REGEX = Arrays.stream(regex).map(Pattern::compile).toArray(Pattern[]::new);
    private final LinkedHashMap<String,Long> dates499=new LinkedHashMap<>(128,.75f,true);
    private TimeZone dateZone499;
    private final SimpleDateFormat[] parsers4350=new SimpleDateFormat[patterns.length];
    synchronized void clear4350(){dates499.clear();formats480.clear();Arrays.fill(parsers4350,null);dateZone499=null;formatZone480=null;}
    synchronized Date parse(String value){
        if(value==null)return null;
        TimeZone zone=TimeZone.getDefault();if(!zone.equals(dateZone499)){dates499.clear();Arrays.fill(parsers4350,null);dateZone499=zone;}
        String key=value.trim();Long cached=dates499.get(key);
        if(cached!=null)return cached==Long.MIN_VALUE?null:new Date(cached);
        Date parsed=parseDateUncached499(key);dates499.put(key,parsed==null?Long.MIN_VALUE:parsed.getTime());
        if(dates499.size()>2048)dates499.remove(dates499.keySet().iterator().next());return parsed;
    }
    // Bounded formatting cache; SimpleDateFormat is mutable, so never share it outside this lock.
    private final LinkedHashMap<String,SimpleDateFormat> formats480=new LinkedHashMap<>(16,.75f,true);
    private TimeZone formatZone480;
    synchronized String format480(Date date,String pattern){
        TimeZone zone=TimeZone.getDefault();
        if(formatZone480==null||!zone.equals(formatZone480)){formats480.clear();formatZone480=zone;}
        SimpleDateFormat f=formats480.get(pattern);
        if(f==null){f=new SimpleDateFormat(pattern,Locale.ROOT);f.setTimeZone(zone);formats480.put(pattern,f);if(formats480.size()>24)formats480.remove(formats480.keySet().iterator().next());}
        return f.format(date);
    }
    private Date parseDateUncached499(String value) {
        if (value == null) return null;

        value = value.trim();

        for (int i = 0; i < patterns.length; i++) {
            if (!REGEX[i].matcher(value).matches()) continue;

            try {
                SimpleDateFormat f=parsers4350[i];
                if(f==null){
                    f=new SimpleDateFormat(patterns[i],Locale.ROOT);
                    f.setTimeZone(dateZone499);
                    f.setLenient(false);
                    Calendar base=Calendar.getInstance(dateZone499);
                    base.clear();base.set(2000,0,1);
                    f.set2DigitYearStart(base.getTime());
                    parsers4350[i]=f;
                }

                java.text.ParsePosition pos =
                    new java.text.ParsePosition(0);

                Date d = f.parse(value, pos);

                if (d != null &&
                    pos.getIndex() == value.length()) {

                    return d;
                }

            } catch (Exception ignored) {}
        }

        return null;
    }

}
