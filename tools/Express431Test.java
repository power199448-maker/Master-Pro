package com.masterpro.app;
import java.time.*;
import java.util.*;
public final class Express431Test {
    static int checks;
    static void check(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    static long millis(LocalDate d,int hour,ZoneId zone){return d.atTime(hour,30).atZone(zone).toInstant().toEpochMilli();}
    public static void main(String[] args){
        check(Arrays.equals(MagicExpress431.fault("ПК","Не включается\nМожет привезти сам"),new String[]{"ПК · Не включается","Может привезти сам"}));
        check(Arrays.equals(MagicExpress431.fault("Ноутбук","  "),new String[]{"Ноутбук","Неисправность не указана"}));
        check(Arrays.equals(MagicExpress431.fault(null,null),new String[]{"Устройство не указано","Неисправность не указана"}));
        check(Arrays.equals(MagicExpress431.fault("ПК","Ошибка\r\nВторая строка\nТретья строка"),new String[]{"ПК · Ошибка","Вторая строка\nТретья строка"}));
        check(MagicExpress431.present(" длинный адрес, дом 10, корпус 2 ","-").equals("длинный адрес, дом 10, корпус 2"));
        check(MagicExpress431.present(null,"-").equals("-"));
        for(double v:new double[]{0,-0.0,0.001,-0.001,Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY})check(!MagicExpress431.showAmount(v));
        for(double v:new double[]{0.01,-0.01,1,-1,60500,237000})check(MagicExpress431.showAmount(v));
        for(boolean net:new boolean[]{false,true})for(boolean completed:new boolean[]{false,true}){
            for(double cost:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY})check(!MagicExpress431.showCost(cost,net,completed));
            for(double cost:new double[]{0,-0.0,0.001})check(MagicExpress431.showCost(cost,net,completed)==(net||completed));
            for(double cost:new double[]{2600,0.01,-0.01,-2600})check(MagicExpress431.showCost(cost,net,completed));
        }
        for(String z:List.of("Europe/Moscow","Europe/London","America/New_York","Asia/Vladivostok")){
            ZoneId zone=ZoneId.of(z);
            for(int n=0;n<366;n++){
                LocalDate day=LocalDate.of(2026,1,1).plusDays(n);long now=millis(day,12,zone);
                check(MagicExpress431.dateLabel(millis(day,12,zone),now,zone).equals("Сегодня, 12:30"));
                check(MagicExpress431.dateLabel(millis(day.plusDays(1),12,zone),now,zone).equals("Завтра, 12:30"));
                check(MagicExpress431.dateLabel(millis(day.minusDays(1),12,zone),now,zone).equals("Вчера, 12:30"));
                check(MagicExpress431.dateLabel(millis(day.plusDays(2),12,zone),now,zone).equals(day.plusDays(2).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))+", 12:30"));
            }
        }
        System.out.println("Express Pro checks: "+checks);
    }
}
