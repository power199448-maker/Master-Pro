package com.masterpro.app;
import java.util.Arrays;
public final class Relay4314Test {
    public static void main(String[] args) {
        int n=0;
        for(int i=0;i<8;i++) for(String owner:new String[]{null,"","owner"}) for(String master:new String[]{null,"","owner","vm_test","normal"}){
            boolean o=(i&1)!=0,s=(i&2)!=0,d=(i&4)!=0;
            boolean expected=o&&s&&!d&&"owner".equals(owner)&&("vm_test".equals(master)||"normal".equals(master));
            if(MagicRelay4314.allowed(o,s,d,owner,master)!=expected)throw new AssertionError("access");n++;
        }
        String longFault="Первый абзац\n"+"Длинный текст ".repeat(300)+"\nПоследняя строка";
        String msg=MagicRelay4314.message("№ 0316","15.12.2026 · 15:30","Выезд","Киевская 15","Андрей","+7 111; +7 222","ПК",longFault);
        String expected="МАСТЕР PRO · № 0316\n\nДата и время: 15.12.2026 · 15:30\nВид обслуживания: Выезд\nАдрес: Киевская 15\nКлиент: Андрей\nТелефон: +7 111; +7 222\nУстройство: ПК\n\nНеисправность:\n"+longFault;
        if(!msg.equals(expected))throw new AssertionError("full payload");n++;
        String empty=MagicRelay4314.message(null," ",null,null,null,null,null,null);
        if(empty.contains("null")||empty.split("Не указано",-1).length!=9)throw new AssertionError("empty");n++;
        for(int i=0;i<8;i++){boolean sameId=(i&1)==0,sameName=(i&2)==0,sameText=(i&4)==0;if(MagicRelay4314.unchanged("id",sameId?"id":"other","name",sameName?"name":"new",msg,sameText?msg:msg+"x")!=(i==0))throw new AssertionError("freshness");n++;}
        if(!Arrays.equals(MagicRelay4314.packages(0),new String[]{"org.telegram.messenger","org.telegram.messenger.web"}))throw new AssertionError();n++;
        if(!Arrays.equals(MagicRelay4314.packages(1),new String[]{"com.whatsapp","com.whatsapp.w4b"}))throw new AssertionError();n++;
        if(MagicRelay4314.packages(2).length!=0||MagicRelay4314.packages(3).length!=0)throw new AssertionError();n++;
        System.out.println("Relay4314Test: "+n+" checks passed");
    }
}
