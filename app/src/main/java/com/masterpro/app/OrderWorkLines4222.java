package com.masterpro.app;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local, schema-compatible representation of priced work in the existing notes field. */
final class OrderWorkLines4222 {
    private static final BigDecimal LIMIT = new BigDecimal("1000000000000");
    private static final Pattern LINE=Pattern.compile("^(.+?) — ([0-9]+(?:[.,][0-9]{1,2})?) рублей\\.$");
    static final class Item {
        final String name, amount, original;
        Item(String name,String amount,String original){this.name=name;this.amount=amount;this.original=original;}
    }
    static final class Result {
        final String total;
        final ArrayList<String> lines;
        Result(String total,ArrayList<String> lines){this.total=total;this.lines=lines;}
    }
    static ArrayList<Item> parse(String notes){
        ArrayList<Item> result=new ArrayList<>();
        for(String line:notes.split("\\n",-1)){
            Matcher m=LINE.matcher(line);
            if(m.matches())try{amount(m.group(2));result.add(new Item(m.group(1),m.group(2),line));}catch(IllegalArgumentException ignored){}
        }
        return result;
    }
    private static BigDecimal amount(String s){
        String normalized=s.trim().replace(",",".").replace(" ","").replace("\u00a0","").replace("\u202f","");
        if(!normalized.matches("[0-9]+(?:\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Invalid amount");
        BigDecimal n=new BigDecimal(normalized);
        if(n.compareTo(LIMIT)>0)throw new IllegalArgumentException("Amount exceeds limit");
        return n;
    }
    static Result build(List<Item> items){
        BigDecimal total=BigDecimal.ZERO;ArrayList<String> lines=new ArrayList<>();
        for(Item item:items){
            String name=item.name.trim().replaceAll("[\\r\\n]+"," ");
            if(name.isEmpty())throw new IllegalArgumentException("Name required");
            BigDecimal n=amount(item.amount);total=total.add(n);
            if(total.compareTo(LIMIT)>0)throw new IllegalArgumentException("Total exceeds limit");
            lines.add(name+" — "+n.stripTrailingZeros().toPlainString().replace('.',',')+" рублей.");
        }
        return new Result(total.stripTrailingZeros().toPlainString(),lines);
    }
    static String merge(String notes,List<String> previous,List<String> next){
        // Consume only the previous generated occurrences, retaining unrelated/manual lines.
        HashMap<String,Integer> remaining=new HashMap<>();
        for(String line:previous)remaining.merge(line,1,Integer::sum);
        ArrayList<String> kept=new ArrayList<>();int insertion=-1;
        if(!notes.isEmpty())for(String line:notes.split("\\n",-1)){
            int count=remaining.getOrDefault(line,0);
            if(count>0){if(insertion<0)insertion=kept.size();remaining.put(line,count-1);}else kept.add(line);
        }
        if(insertion<0)insertion=kept.size();
        if(insertion==kept.size())while(!kept.isEmpty()&&kept.get(kept.size()-1).isEmpty()){kept.remove(kept.size()-1);insertion--;}
        kept.addAll(insertion,next);
        return String.join("\n",kept);
    }
}
