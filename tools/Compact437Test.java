package com.masterpro.app;
import java.time.*;
public final class Compact437Test {
    static int n;
    static void check(boolean ok){n++;if(!ok)throw new AssertionError(n);}
    public static void main(String[] args){
        ZoneId zone=ZoneId.of("Europe/Moscow");
        long visit=Instant.parse("2026-12-12T15:30:00Z").toEpochMilli(),close=visit+19*60000L;
        check(MagicCompact437.date(visit,zone).equals("12.12.2026 · 18:30"));
        check(MagicCompact437.date(close,zone).equals("12.12.2026 · 18:49"));
        check(MagicCompact437.date(0,zone).equals("Не указана"));
        check(MagicCompact437.date(-1,zone).equals("Не указана"));
        check(MagicCompact437.date(Instant.parse("2026-12-31T22:00:00Z").toEpochMilli(),zone).equals("01.01.2027 · 01:00"));
        for(int i=0;i<1000;i++){
            long stamp=close+i*60000L;
            check(MagicClosure4243.transition("В работе","Выполнен",0,stamp)==stamp);
            check(MagicClosure4243.transition("Выполнен","Выполнен",stamp,stamp+9000)==stamp);
            check(MagicClosure4243.transition("Выполнен","Новый",stamp,stamp+9000)==0);
            check(MagicClosure4243.transition("Новый","Выполнен",0,stamp+9000)==stamp+9000);
            check(MagicClosure4243.transition("Выполнен","Выполнен",0,stamp)==0);
        }
        System.out.println("Compact437: "+n+" checks passed");
    }
}
