package com.masterpro.app;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Pure formatting and ordering, no mutation of orders or their financial records. */
final class MagicQuickTouch4316 {
    private MagicQuickTouch4316(){}
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm",Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
    static long parseFuture(String text,long now){
        try{long value=LocalDateTime.parse(text.trim(),DATE).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();return value>now?value:0;}catch(RuntimeException ex){return 0;}
    }
    // Stable sort preserves existing sort order within each group.
    static int comparePins(boolean a,boolean b){return Boolean.compare(b,a);}
    static String receipt(String number,String device,String notes,String total){
        StringBuilder out=new StringBuilder("МАСТЕР PRO · ").append(number).append("\n\nУстройство: ").append(device).append("\n\nВыполненные работы:");
        var items=OrderWorkLines4222.parse(notes==null?"":notes.replace("\r\n","\n").replace('\r','\n'));
        if(items.isEmpty())out.append("\nПозиции с ценами не указаны");
        else for(var item:items)out.append("\n• ").append(item.name).append(" — ").append(item.amount.replace('.',',')).append(" ₽");
        return out.append("\n\nИтого по заказу: ").append(total).toString();
    }
}
