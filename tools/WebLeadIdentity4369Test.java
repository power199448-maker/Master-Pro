package com.masterpro.app;
import java.util.*;
public final class WebLeadIdentity4369Test {
    public static void main(String[] args){
        String fixed="0123456789abcdef0123456789abcdef";
        if(!MagicWebLeadIdentity4369.orderId(fixed,false).equals("a3f731c1-6524-8077-86d4-952f54e9fd9b"))throw new AssertionError("production vector");
        if(!MagicWebLeadIdentity4369.orderId(fixed,true).equals("af4eb7c7-e1b1-8300-8674-2d347143408a"))throw new AssertionError("test vector");
        Set<String> ids=new HashSet<>();
        for(int i=0;i<1000;i++){
            String raw=String.format(Locale.ROOT,"%032x",i);
            for(boolean test:new boolean[]{false,true}){
                String id=MagicWebLeadIdentity4369.orderId(raw,test);
                if(!id.matches("[0-9a-f-]{36}")||UUID.fromString(id).version()!=8||!ids.add(id)||!id.equals(MagicWebLeadIdentity4369.orderId(raw,test)))throw new AssertionError("ID compatibility");
            }
        }
        for(String bad:new String[]{null,"","../secret","0123456789ABCDEF0123456789ABCDEF"}){
            try{MagicWebLeadIdentity4369.orderId(bad,false);throw new AssertionError("accepted invalid ID");}catch(IllegalArgumentException expected){}
        }
        System.out.println("Web lead identity: 2000 distinct deterministic UUIDs, test/production vectors and invalid inputs passed");
    }
}
