package com.masterpro.app;
import java.util.*;
public class CustomForm4359Test {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("check "+count);}
    static void invariants(MagicCustomForm4359.Layout l){check(l.order.size()==MagicCustomForm4359.DEFAULT.size());check(new HashSet<>(l.order).equals(new HashSet<>(MagicCustomForm4359.DEFAULT)));check(Collections.disjoint(l.hidden,MagicCustomForm4359.REQUIRED));check(MagicCustomForm4359.DEFAULT.containsAll(l.hidden));check(MagicCustomForm4359.parse(l.encode()).order.equals(l.order));check(MagicCustomForm4359.parse(l.encode()).hidden.equals(l.hidden));}
    public static void main(String[] args){
        MagicCustomForm4359.Layout l=MagicCustomForm4359.parse("");check(l.order.equals(MagicCustomForm4359.DEFAULT));check(l.hidden.isEmpty());
        for(String bad:new String[]{null,"garbage","a,b|phone,date,status,problem,notes,unknown","name,name,address,unknown|name,name,phone","|address","a|b|c","x".repeat(3000)})invariants(MagicCustomForm4359.parse(bad));
        for(String id:MagicCustomForm4359.DEFAULT){MagicCustomForm4359.Layout toggled=l.toggle(id);check(toggled.hidden.contains(id)!=MagicCustomForm4359.REQUIRED.contains(id));check(toggled.toggle(id).hidden.isEmpty());for(int i=0;i<l.order.size();i++){MagicCustomForm4359.Layout moved=l.move(id,i);check(moved.order.get(i).equals(id));invariants(moved);}}
        check(l.move("phone",-1)==l);check(l.move("phone",99)==l);check(l.move("unknown",1)==l);check(l.toggle("unknown")==l);
        check(MagicCustomForm4359.pair("status","assignee"));check(MagicCustomForm4359.pair("address","source"));check(MagicCustomForm4359.pair("date","device"));check(!MagicCustomForm4359.pair("phone","date"));check(!MagicCustomForm4359.pair("notes","problem"));check(!MagicCustomForm4359.pair("device",""));
        Random r=new Random(4359);for(int i=0;i<1000;i++){String id=MagicCustomForm4359.DEFAULT.get(r.nextInt(l.order.size()));l=r.nextBoolean()?l.move(id,r.nextInt(l.order.size())):l.toggle(id);invariants(l);}
        System.out.println("Custom form checks: "+count);
    }
}
