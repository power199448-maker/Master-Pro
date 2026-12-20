package com.masterpro.app;

import java.util.*;

/** Local presentation only; never changes order data or authorizes a write. */
final class MagicCustomForm4359 {
    static final String KEY="customOrderForm4359";
    static final List<String> DEFAULT=Collections.unmodifiableList(Arrays.asList("status","assignee","name","phone","address","source","type","date","device","problem","notes"));
    static final Set<String> REQUIRED=Collections.unmodifiableSet(new HashSet<>(Arrays.asList("status","phone","date","problem")));
    static final class Layout {
        final List<String> order;
        final Set<String> hidden;
        Layout(List<String> order,Set<String> hidden){this.order=Collections.unmodifiableList(new ArrayList<>(order));this.hidden=Collections.unmodifiableSet(new LinkedHashSet<>(hidden));}
        String encode(){return String.join(",",order)+"|"+String.join(",",hidden);}
        Layout toggle(String id){if(!DEFAULT.contains(id)||REQUIRED.contains(id))return this;Set<String> h=new LinkedHashSet<>(hidden);if(!h.remove(id))h.add(id);return new Layout(order,h);}
        Layout move(String id,int target){int from=order.indexOf(id);if(from<0||target<0||target>=order.size()||from==target)return this;List<String> a=new ArrayList<>(order);a.remove(from);a.add(target,id);return new Layout(a,hidden);}
    }
    static Layout parse(String raw){
        LinkedHashSet<String> a=new LinkedHashSet<>(),h=new LinkedHashSet<>();
        if(raw!=null&&raw.length()<=2048){String[] p=raw.split("\\|",-1);if(p.length==2){for(String s:p[0].split(","))if(DEFAULT.contains(s))a.add(s);for(String s:p[1].split(","))if(DEFAULT.contains(s)&&!REQUIRED.contains(s))h.add(s);}}
        a.addAll(DEFAULT);return new Layout(new ArrayList<>(a),h);
    }
    private static final Set<String> SHORT=Collections.unmodifiableSet(new HashSet<>(Arrays.asList("status","assignee","source","type","date","device")));
    static boolean pair(String first,String second){return SHORT.contains(first)&&SHORT.contains(second)||"address".equals(first)&&"source".equals(second)||"source".equals(first)&&"address".equals(second);}
    static String label(String id){switch(id){case "status":return "Статус заказа";case "assignee":return "Исполнитель";case "name":return "Имя клиента";case "phone":return "Телефоны клиента";case "address":return "Адрес";case "source":return "Источник клиента";case "type":return "Вид обслуживания";case "date":return "Дата и время";case "device":return "Устройство / модель";case "problem":return "Неисправность";case "notes":return "Проделанные работы";default:return id;}}
}
