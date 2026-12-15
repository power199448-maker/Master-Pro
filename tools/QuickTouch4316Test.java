package com.masterpro.app;
import java.util.*;
import java.time.*;
public class QuickTouch4316Test {
    static int checks; static void check(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(MagicQuickTouch4316.comparePins(true,false)<0);check(MagicQuickTouch4316.comparePins(false,true)>0);check(MagicQuickTouch4316.comparePins(true,true)==0);check(MagicQuickTouch4316.comparePins(false,false)==0);
        List<Integer> ids=new ArrayList<>(List.of(1,2,3,4));ids.sort((a,b)->MagicQuickTouch4316.comparePins(a%2==0,b%2==0));check(ids.equals(List.of(2,4,1,3)));
        check(MagicQuickTouch4316.parseFuture("31.02.2027 12:00",0)==0);check(MagicQuickTouch4316.parseFuture("15.12.2026 25:00",0)==0);check(MagicQuickTouch4316.parseFuture("15.12.2026 12:00 мусор",0)==0);check(MagicQuickTouch4316.parseFuture(null,0)==0);
        long d=LocalDateTime.of(2027,1,2,13,20).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();check(MagicQuickTouch4316.parseFuture("02.01.2027 13:20",d-1)==d);check(MagicQuickTouch4316.parseFuture("02.01.2027 13:20",d)==0);
        String r=MagicQuickTouch4316.receipt("№ 0312","ПК","Windows — 3500 рублей.\nВнутренняя заметка\nЧистка — 500,50 рублей.","3 900 ₽");check(r.contains("Windows — 3500 ₽"));check(r.contains("Чистка — 500,50 ₽"));check(!r.contains("Внутренняя заметка"));check(r.endsWith("3 900 ₽"));check(MagicQuickTouch4316.receipt("№1","ПК","текст без цен","0 ₽").contains("Позиции с ценами не указаны"));
        System.out.println("Quick Touch checks: "+checks);
    }
}
