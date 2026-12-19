package com.masterpro.app;
import java.time.*;
public class TodayFinance4335Test {
    static int checks;
    static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
    static void day(String zoneName, String date, int hours){
        ZoneId z=ZoneId.of(zoneName); LocalDate d=LocalDate.parse(date);
        long start=d.atStartOfDay(z).toInstant().toEpochMilli(), end=d.plusDays(1).atStartOfDay(z).toInstant().toEpochMilli();
        for(long t:new long[]{start,start+1000,end-1}){long[] a=MagicFinance.dayRange(t,z);check(a[0]==start);check(a[1]==end);check(a[1]-a[0]==hours*3600000L);}
        check(MagicFinance.dayRange(end,z)[0]==end);check(MagicFinance.dayRange(start-1,z)[1]==start);
        check(MagicDailyFinance.included(true,false,start,start,end));check(MagicDailyFinance.included(true,false,end-1,start,end));
        check(!MagicDailyFinance.included(true,false,end,start,end));check(!MagicDailyFinance.included(true,false,start-1,start,end));
        check(!MagicDailyFinance.included(false,false,start,start,end));check(!MagicDailyFinance.included(true,true,start,start,end));
    }
    public static void main(String[] args){
        day("Europe/Moscow","2026-12-19",24);day("Europe/Moscow","2026-12-31",24);day("Europe/London","2026-03-29",23);day("Europe/London","2026-10-25",25);
        check(MagicFinance.averageNet(75500,12)==75500.0/12);check(MagicFinance.averageNet(0,0)==0);
        System.out.println("Today Finance checks: "+checks);
    }
}
