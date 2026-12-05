package com.masterpro.app;

import java.util.*;

/** Local navigation preference. Route identities, not their visual indices, define actions. */
final class MagicNavOrder {
    private static final List<String> DEFAULT=Collections.unmodifiableList(Arrays.asList("Главная","Работа","Создать","Чаты","Финансы"));
    static List<String> decode(String raw){
        List<String> order=raw==null?Collections.emptyList():Arrays.asList(raw.split("\\|",-1));
        if(order.size()!=DEFAULT.size()||!new HashSet<>(order).equals(new HashSet<>(DEFAULT)))return new ArrayList<>(DEFAULT);
        return new ArrayList<>(order);
    }
    static String encode(List<String> order){return String.join("|",order);}
    static List<String> pages(List<String> order){List<String> result=new ArrayList<>(order);result.remove("Создать");return result;}
    static String neighbor(List<String> order,String route,int step){
        List<String> pages=pages(order);int from=pages.indexOf(route),to=from+step;
        return from<0||to<0||to>=pages.size()?null:pages.get(to);
    }
    static int slot(float x,int left,int width,int count){
        if(count<=0||width<=0)return 0;
        return Math.max(0,Math.min(count-1,(int)Math.floor((x-left)*count/width)));
    }
    static List<String> move(List<String> original,String route,int target){
        List<String> result=new ArrayList<>(original);int from=result.indexOf(route);
        if(from<0||target<0||target>=result.size()||from==target)return result;
        result.remove(from);result.add(target,route);return result;
    }
    private MagicNavOrder(){}
}
