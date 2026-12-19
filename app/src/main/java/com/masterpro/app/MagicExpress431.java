package com.masterpro.app;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Pure display policy for Express Pro; no order or balance mutations. */
final class MagicExpress431 {
    private MagicExpress431(){}
    static String present(String value,String fallback){return value==null||value.trim().isEmpty()?fallback:value.trim();}
    static String[] fault(String device,String problem){
        String d=present(device,"Устройство не указано"),p=present(problem,"");
        if(p.isEmpty())return new String[]{d,"Неисправность не указана"};
        String[] lines=p.split("\\R",2);
        String first=lines[0].trim();
        String rest=lines.length>1?lines[1].trim():"";
        return new String[]{d+(first.isEmpty()?"":" · "+first),rest};
    }
    static String dateLabel(long at,long now,ZoneId zone){
        ZonedDateTime value=Instant.ofEpochMilli(at).atZone(zone);
        LocalDate today=Instant.ofEpochMilli(now).atZone(zone).toLocalDate(),day=value.toLocalDate();
        String prefix=day.equals(today)?"Сегодня":day.equals(today.plusDays(1))?"Завтра":day.equals(today.minusDays(1))?"Вчера":day.format(DateTimeFormatter.ofPattern("dd.MM.yyyy",Locale.ROOT));
        return prefix+", "+value.format(DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT));
    }
    // A known zero is useful alongside income or on a completed order; unavailable costs stay hidden.
    static boolean showCost(double cost,boolean showNet,boolean completed){return Double.isFinite(cost)&&(showNet||completed||showAmount(cost));}
    static boolean showAmount(double value){return Double.isFinite(value)&&Math.abs(value)>=0.005;}
}
