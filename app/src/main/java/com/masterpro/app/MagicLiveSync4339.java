package com.masterpro.app;

import java.util.*;

/** A conservative, fail-closed policy for updating individual existing order rows. */
final class MagicLiveSync4339 {
    private static final Set<String> ROW_FIELDS=Collections.unmodifiableSet(new HashSet<>(Arrays.asList("address","phone","name","device","problem","type","notes","source","updatedAt","teamRevision494")));
    static boolean sameOrderSequence(List<Long> before,List<Long> after){
        if(!before.equals(after))return false;
        Set<Long> ids=new HashSet<>();
        for(Long id:before)if(id==null||id<=0||!ids.add(id))return false;
        return true;
    }
    static boolean rowOnly(Set<String> fields,boolean sameStale,boolean sameMoney){
        return sameStale&&sameMoney&&ROW_FIELDS.containsAll(fields);
    }
    static boolean eligible(boolean main,boolean orderPage,boolean home,boolean searching,boolean selected,boolean busy,boolean sameScope){
        return main&&(orderPage||home)&&!searching&&!selected&&!busy&&sameScope;
    }
    static boolean touches(String key,Set<String> changed){return key!=null&&key.startsWith("order:")&&changed.contains(key);}
    private MagicLiveSync4339(){}
}
