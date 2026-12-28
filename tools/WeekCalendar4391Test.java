package com.masterpro.app;

import java.time.*;
import java.util.*;

public final class WeekCalendar4391Test {
    private static final ZoneId Z=ZoneId.of("Europe/Simferopol");
    private static int tests;
    private static void check(boolean condition,String name){
        if(!condition)throw new AssertionError(name);
        tests++;
    }
    private static MagicWeekCalendar4391.Entry entry(int index,String at,boolean timed,boolean pinned){
        Date date=at==null?null:Date.from(LocalDateTime.parse(at).atZone(Z).toInstant());
        return new MagicWeekCalendar4391.Entry(index,date,timed,pinned,Z);
    }
    private static List<Integer> ids(List<MagicWeekCalendar4391.Entry> entries){
        List<Integer> ids=new ArrayList<>();for(MagicWeekCalendar4391.Entry e:entries)ids.add(e.index);return ids;
    }
    public static void main(String[] args){
        LocalDate today=LocalDate.of(2026,12,28);
        List<MagicWeekCalendar4391.Entry> entries=Arrays.asList(
                entry(0,"2026-12-29T14:00",true,false),
                entry(1,"2026-12-28T16:30",true,true),
                entry(2,"2026-12-28T10:30",true,false),
                entry(3,"2026-12-27T09:00",true,false),
                entry(4,"2026-12-28T13:00",true,false),
                entry(5,"2027-01-01T11:00",true,false),
                entry(6,"2026-11-16T09:15",true,true),
                entry(7,null,false,true),
                entry(8,"2026-12-28T00:00",false,false),
                entry(9,"2026-12-28T00:00",true,false),
                entry(10,"2026-12-28T10:30",true,false)
        );
        MagicWeekCalendar4391.Snapshot d=new MagicWeekCalendar4391.Snapshot(today,entries);
        check(d.active==11,"active count includes undated");
        check(d.count(today)==6,"today count");
        check(d.count(today.plusDays(1))==1,"tomorrow count");
        check(d.count(LocalDate.of(2027,1,1))==1,"cross-year count");
        check(d.count(LocalDate.of(2027,1,2))==0,"empty day");
        check(ids(d.on(today)).equals(Arrays.asList(9,2,10,4,1,8)),"chronological, stable ties, real midnight and date-only last");
        check(ids(d.overdue).equals(Arrays.asList(6,3)),"all overdue across months, sorted");
        check(ids(d.undated).equals(Collections.singletonList(7)),"undated never hidden in old date");
        check(ids(d.pinned).equals(Arrays.asList(6,1,7)),"all active pins, no duplicate");
        check(MagicWeekCalendar4391.weekStart(today).equals(today),"Monday start");
        check(MagicWeekCalendar4391.weekStart(today.plusDays(6)).equals(today),"Sunday belongs to prior Monday");
        check(MagicWeekCalendar4391.shiftWeek(today,1).equals(LocalDate.of(2027,1,4)),"next week cross-year");
        check(MagicWeekCalendar4391.shiftWeek(today,-1).equals(LocalDate.of(2026,12,21)),"previous week");
        check(MagicWeekCalendar4391.rangeLabel(today).contains("2026")&&MagicWeekCalendar4391.rangeLabel(today).contains("2027"),"cross-year range text");
        check(MagicWeekCalendar4391.dayLabel(today,today).startsWith("Сегодня"),"today label");
        check(MagicWeekCalendar4391.dayLabel(today.plusDays(1),today).startsWith("Завтра"),"tomorrow label");
        check(!MagicWeekCalendar4391.overdue(today,today),"today remains today even after appointment time");
        check(MagicWeekCalendar4391.overdue(today.minusDays(1),today),"prior day overdue");
        check(!MagicWeekCalendar4391.overdue(null,today),"missing date not overdue");
        check(MagicWeekCalendar4391.hasTime("28.12.2026 00:00"),"true midnight time");
        check(MagicWeekCalendar4391.hasTime("28.12.26 09:15"),"legacy two-digit year");
        check(!MagicWeekCalendar4391.hasTime("28.12.2026"),"date-only not forced to midnight");
        check(!MagicWeekCalendar4391.hasTime(null),"missing time");
        MagicWeekCalendar4391.Snapshot next=new MagicWeekCalendar4391.Snapshot(today.plusDays(1),entries);
        check(next.overdue.size()==8&&next.count(next.today)==1,"day rollover updates overdue and today");
        Date utcBoundary=Date.from(Instant.parse("2026-12-27T21:30:00Z"));
        check(MagicWeekCalendar4391.localDay(utcBoundary,Z).equals(today),"local midnight crossing");
        ZoneId berlin=ZoneId.of("Europe/Berlin");
        LocalDate dst=LocalDate.of(2027,3,28);
        Date before=Date.from(dst.atTime(1,30).atZone(berlin).toInstant());
        Date after=Date.from(dst.atTime(3,30).atZone(berlin).toInstant());
        check(MagicWeekCalendar4391.localDay(before,berlin).equals(MagicWeekCalendar4391.localDay(after,berlin)),"DST transition grouped by calendar days");
        List<MagicWeekCalendar4391.Entry> changed=new ArrayList<>(entries);changed.remove(2);
        MagicWeekCalendar4391.Snapshot updated=new MagicWeekCalendar4391.Snapshot(today,changed);
        check(updated.active==10&&updated.count(today)==5,"closed/deleted entries removed by upstream filter");
        check(d.active==11&&d.count(today)==6,"old snapshot unaffected");
        check(new MagicWeekCalendar4391.Snapshot(today,Collections.emptyList()).count(today)==0,"empty data");
        check(d.nextDay().equals(today),"default nearest active today");
        check(new MagicWeekCalendar4391.Snapshot(today,List.of(entries.get(0),entries.get(3),entries.get(7))).nextDay().equals(today.plusDays(1)),"default nearest future day ignores overdue and undated");
        check(new MagicWeekCalendar4391.Snapshot(today,List.of(entries.get(3),entries.get(7))).nextDay().equals(today),"fallback today, older and undated accessible");
        Date morning=Date.from(today.atTime(10,0).atZone(Z).toInstant()),noon=Date.from(today.atTime(12,0).atZone(Z).toInstant()),dateOnly=Date.from(today.atStartOfDay(Z).toInstant());
        check(MagicWeekCalendar4391.compareSchedule(morning,true,noon,true,Z)<0,"Work: early first");
        check(MagicWeekCalendar4391.compareSchedule(dateOnly,false,morning,true,Z)>0,"Work: no time follows known time");
        check(MagicWeekCalendar4391.compareSchedule(null,false,morning,true,Z)>0,"Work: undated last");
        check(MagicWeekCalendar4391.compareSchedule(null,false,null,false,Z)==0,"Work: both undated");
        System.out.println("Magic Week Calendar: "+tests+" checks passed.");
    }
}
