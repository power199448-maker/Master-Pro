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
        check(d.nextDayAfter(today).equals(today.plusDays(1)),"nearest date tomorrow");
        check(d.nextDayAfter(today.plusDays(1)).equals(LocalDate.of(2027,1,1)),"skip empty future days and cross year");
        check(d.nextDayAfter(LocalDate.of(2027,1,1))==null,"no date after last one");
        check(d.nextDayAfter(today.minusDays(1)).equals(today),"strictly after selected day");
        MagicWeekCalendar4391.Snapshot emptyToday=new MagicWeekCalendar4391.Snapshot(today,Arrays.asList(entry(1,"2026-12-27T09:00",true,false),entry(2,null,false,false),entry(3,"2027-01-03T14:00",true,false),entry(4,"2027-01-03T10:00",true,false)));
        check(emptyToday.count(today)==0&&emptyToday.nextDayAfter(today).equals(LocalDate.of(2027,1,3)),"empty today finds real future");
        check(ids(emptyToday.on(emptyToday.nextDayAfter(today))).equals(Arrays.asList(4,3)),"nearest orders chronological");
        check(new MagicWeekCalendar4391.Snapshot(today,Arrays.asList(entry(1,"2026-12-27T09:00",true,false),entry(2,null,false,false))).nextDayAfter(today)==null,"overdue and undated never upcoming");
        check(new MagicWeekCalendar4391.Snapshot(today,Collections.emptyList()).nextDayAfter(today)==null,"no future on empty snapshot");
        String nearLabel=MagicWeekCalendar4391.compactRangeLabel(today,today);
        check(!nearLabel.contains("2026")&&!nearLabel.contains("2027"),"near year boundary uses short week range");
        check(nearLabel.contains("28")&&nearLabel.contains("3"),"compact range contains both dates");
        check(MagicWeekCalendar4391.compactRangeLabel(LocalDate.of(2028,2,7),today).contains("2028"),"far week retains year");
        String farCross=MagicWeekCalendar4391.compactRangeLabel(LocalDate.of(2027,12,27),today);
        check(farCross.contains("2027")&&farCross.contains("2028"),"far year crossing retains both years");
        check(!MagicWeekCalendar4391.compactRangeLabel(LocalDate.of(2026,11,9),today).contains("2026"),"same year not repeated");
        System.out.println("Magic Week Calendar: "+tests+" checks passed.");
    }
}
