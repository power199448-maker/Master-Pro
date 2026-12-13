package com.masterpro.app;
import java.math.BigDecimal;
import java.util.Random;
public final class SmartCards436Test {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(MagicSmartCards436.works(null).empty());
        check(MagicSmartCards436.works(" \n\r\n").empty());
        var legacy=MagicSmartCards436.works("Установка Windows\r\nЧистка");
        check(!legacy.empty());check(legacy.items.isEmpty());check(legacy.other.equals("Установка Windows\nЧистка"));check(legacy.label(false).equals("Проделанные работы ▾"));
        var mixed=MagicSmartCards436.works("Ремонт — 123,45 рублей.\nРемонт — 123,45 рублей.\nДрайверы — 0 рублей.\nКомментарий");
        check(mixed.items.size()==3);check(mixed.total.compareTo(new BigDecimal("246.90"))==0);check(mixed.other.equals("Комментарий"));check(mixed.label(true).equals("Работы: 3 + текст ▴"));
        var invalid=MagicSmartCards436.works("Работа — 1000000000001 рублей.\nРабота — -1 рублей.");check(invalid.items.isEmpty());check(!invalid.other.isEmpty());
        Random random=new Random(436);
        for(int i=0;i<1000;i++){StringBuilder b=new StringBuilder();long cents=0;int count=1+random.nextInt(15);for(int j=0;j<count;j++){int n=random.nextInt(1000000);cents+=n;b.append("Услуга — ").append(BigDecimal.valueOf(n,2).toPlainString().replace('.',',')).append(" рублей.\r\n");}b.append("Примечание");var w=MagicSmartCards436.works(b.toString());check(w.items.size()==count);check(w.total.compareTo(BigDecimal.valueOf(cents,2))==0);check(w.other.equals("Примечание"));check(!w.empty());check(w.label(false).endsWith("▾"));check(w.label(true).endsWith("▴"));}
        System.out.println("SmartCards436: "+checks+" checks passed");
    }
}
