package com.masterpro.app;

public class Workspace4357Test {
    static int n;
    static void eq(Object got,Object expected){n++;if(!java.util.Objects.equals(got,expected))throw new AssertionError("Expected "+expected+"; got "+got);}
    public static void main(String[] args){
        String[] amounts={"89 000 ₽","6 357,14 ₽","−188 950 ₽","+5 000 ₽","0 ₽","12\u00a0345,67 ₽","12\u202f345 ₽","1 000 000 ₽","2500 руб.","2500 рублей","2500 рубля","2500 РУБ","123.45 ₽"};
        for(String a:amounts){eq(MagicWorkspace4357.mask(a),"••• ₽");eq(MagicWorkspace4357.mask("Итого: "+a+" · готово"),"Итого: ••• ₽ · готово");}
        eq(MagicWorkspace4357.mask("Доход 6 400 ₽ · расход 2 600 ₽"),"Доход ••• ₽ · расход ••• ₽");
        for(String a:new String[]{"№ 0316","20.12.2026 · 11:00","+7 (978) 000-00-00","15 заказов","Версия 4.35.7","SSD 500 ГБ","40%","Скрыто","••• ₽","Нет данных"})eq(MagicWorkspace4357.mask(a),a);
        eq(MagicWorkspace4357.mask(null),null);
        for(String a:new String[]{"Заказы","Клиенты","Финансы","Главная"})eq(MagicWorkspace4357.route(a),a);
        for(String a:new String[]{"Чаты","Настройки","",null,"Неизвестный экран"})eq(MagicWorkspace4357.route(a),"Главная");
        eq(MagicWorkspace4357.month(1900*12),1900*12);eq(MagicWorkspace4357.month(2100*12+11),2100*12+11);eq(MagicWorkspace4357.month(2026*12+11),2026*12+11);eq(MagicWorkspace4357.month(0),Integer.MIN_VALUE);eq(MagicWorkspace4357.month(Integer.MAX_VALUE),Integer.MIN_VALUE);
        eq(MagicWorkspace4357.clamp(-1,0,2),0);eq(MagicWorkspace4357.clamp(3,0,2),2);eq(MagicWorkspace4357.clamp(1,0,2),1);eq(MagicWorkspace4357.bounded("x".repeat(700)).length(),500);eq(MagicWorkspace4357.bounded(null),"");
        System.out.println("Workspace4357: "+n+" checks passed");
    }
}
