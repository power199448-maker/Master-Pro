package com.masterpro.app;
import java.util.*;
public final class OrderFlow4336Test {
    static int checks;
    static void check(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        Set<String> keys=new HashSet<>();for(int i=0;i<40;i++)for(String role:new String[]{"owner","master"}){String k=MagicOrderFlow4336.draftKey(role+":"+i);check(k.matches("finishDraft4336_[a-f0-9]{64}"));check(keys.add(k));check(k.equals(MagicOrderFlow4336.draftKey(role+":"+i)));}
        for(int a=0;a<8;a++)for(int b=0;b<8;b++){String ar=MagicOrderFlow4336.rights((a&1)>0,(a&2)>0,(a&4)>0),br=MagicOrderFlow4336.rights((b&1)>0,(b&2)>0,(b&4)>0);check(MagicOrderFlow4336.compatible("s",ar,"s",br)==(a==b));check(!MagicOrderFlow4336.compatible("s",ar,"t",br));}
        check(!MagicOrderFlow4336.compatible("","111","","111"));
        for(long expected=-1;expected<4;expected++)for(long actual=-1;actual<4;actual++)for(int stage=-1;stage<5;stage++)for(boolean owner:new boolean[]{false,true})for(boolean master:new boolean[]{false,true})check(MagicOrderFlow4336.stage(expected,actual,stage,owner,master)==(expected>=0&&expected==actual&&stage>=1&&stage<=3&&owner&&master?stage:0));
        for(String s:new String[]{"Новый","Ожидает подтверждения","Согласован","В работе","Ожидает запчасти","Готов к выдаче"})check(MagicOrderFlow4336.active(s));
        for(String s:new String[]{"Выполнен","Отменён","Отказ от ремонта","",null})check(!MagicOrderFlow4336.active(s));
        check(MagicOrderFlow4336.receiptId("master","order").equals("master_order"));check(!MagicOrderFlow4336.receiptId("master1","order").equals(MagicOrderFlow4336.receiptId("master2","order")));
        check(MagicOrderFlow4336.label(3).equals("Принято мастером"));check(!MagicOrderFlow4336.label(0).equals(MagicOrderFlow4336.label(-1)));
        System.out.println("Order Flow checks: "+checks);
    }
}
