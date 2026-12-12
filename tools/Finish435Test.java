package com.masterpro.app;

import java.util.*;
import java.math.BigDecimal;

public final class Finish435Test {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
    private static void eq(Object a,Object b){check(Objects.equals(a,b));}
    public static void main(String[] args){
        eq(MagicFinish435.keepManual("3 500,00","3500",false),false);
        eq(MagicFinish435.keepManual("3000","3500",false),true);
        eq(MagicFinish435.keepManual("0","3500",false),true);
        eq(MagicFinish435.keepManual("","3500",false),false);
        eq(MagicFinish435.keepManual("","3500",true),true);
        eq(MagicFinish435.keepManual("broken","3500",false),true);
        List<String> old=List.of("Диагностика — 1000 рублей.","Диагностика — 1000 рублей.","Ремонт — 2500 рублей.");
        String original="Примечание\n"+old.get(0)+"\nСтарый комментарий\n"+old.get(1)+"\n"+old.get(2)+"\n";
        String free=MagicFinish435.freeText(original,old);
        eq(free,"Примечание\nСтарый комментарий\n");
        eq(MagicFinish435.notes(original,free,old,free,old),original);
        List<String> newLines=List.of("Ремонт — 3200 рублей.");
        String changed=MagicFinish435.notes(original,free,old,free,newLines);
        eq(changed,"Примечание\nРемонт — 3200 рублей.\nСтарый комментарий\n");
        eq(MagicFinish435.notes(original,free,old,"Новый текст",newLines),"Новый текст\nРемонт — 3200 рублей.");
        eq(MagicFinish435.notes(original,free,old,"",newLines),newLines.get(0));
        eq(MagicFinish435.notes(original,free,old,free,List.of()),"Примечание\nСтарый комментарий\n");
        eq(MagicFinish435.notes("Только голос\n", "Только голос",List.of(),"Только голос",List.of()),"Только голос\n");
        Random random=new Random(435);
        for(int n=0;n<1000;n++){
            List<OrderWorkLines4222.Item> items=new ArrayList<>();long cents=0;int count=1+random.nextInt(12);
            for(int i=0;i<count;i++){long c=random.nextInt(1000000);cents+=c;items.add(new OrderWorkLines4222.Item("Работа "+i,BigDecimal.valueOf(c,2).toPlainString(),null));}
            OrderWorkLines4222.Result result=OrderWorkLines4222.build(items);
            eq(new BigDecimal(result.total).compareTo(BigDecimal.valueOf(cents,2)),0);
            eq(MagicFinish435.keepManual(BigDecimal.valueOf(cents,2).toPlainString(),result.total,false),false);
            eq(MagicFinish435.keepManual(BigDecimal.valueOf(cents+1,2).toPlainString(),result.total,false),true);
            String combined=MagicFinish435.notes("Дополнительно","Дополнительно",List.of(),"Дополнительно",result.lines);
            eq(OrderWorkLines4222.parse(combined).size(),count);
            eq(MagicFinish435.freeText(combined,result.lines),"Дополнительно");
            eq(MagicFinish435.notes(combined,"Дополнительно",result.lines,"Дополнительно",result.lines),combined);
        }
        for(String bad:List.of("","-1","1.001","1e3","NaN","1000000000001")){
            boolean rejected=false;try{OrderWorkLines4222.build(List.of(new OrderWorkLines4222.Item("Работа",bad,null)));}catch(IllegalArgumentException expected){rejected=true;}check(rejected);
        }
        System.out.println("Magic Finish Pro: "+checks+" checks passed");
    }
}
