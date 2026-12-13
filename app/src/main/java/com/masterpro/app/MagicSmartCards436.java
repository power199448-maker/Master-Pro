package com.masterpro.app;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;

/** Read-only summary of the existing priced work lines and legacy free-text works. */
final class MagicSmartCards436 {
    private MagicSmartCards436() {}
    static final class Works {
        final ArrayList<OrderWorkLines4222.Item> items;
        final String other;
        final BigDecimal total;
        Works(ArrayList<OrderWorkLines4222.Item> items,String other,BigDecimal total){this.items=items;this.other=other;this.total=total;}
        boolean empty(){return items.isEmpty()&&other.isEmpty();}
        String label(boolean expanded){return (items.isEmpty()?"Проделанные работы":"Работы: "+items.size()+(other.isEmpty()?"":" + текст"))+(expanded?" ▴":" ▾");}
    }
    static Works works(String notes){
        String input=notes==null?"":notes.replace("\r\n","\n").replace('\r','\n');
        ArrayList<OrderWorkLines4222.Item> items=OrderWorkLines4222.parse(input);
        BigDecimal total=BigDecimal.ZERO;HashMap<String,Integer> matched=new HashMap<>();
        for(OrderWorkLines4222.Item item:items){total=total.add(new BigDecimal(item.amount.replace(',','.')));matched.merge(item.original,1,Integer::sum);}
        ArrayList<String> remaining=new ArrayList<>();
        for(String line:input.split("\n",-1)){int n=matched.getOrDefault(line,0);if(n>0)matched.put(line,n-1);else remaining.add(line);}
        return new Works(items,String.join("\n",remaining).trim(),total);
    }
}
