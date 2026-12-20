package com.masterpro.app;
import java.util.*;
public class Inline4358Test {
    static int n;
    static void eq(Object got,Object expected){n++;if(!Objects.equals(got,expected))throw new AssertionError("Expected "+expected+"; got "+got);}
    public static void main(String[] args){
        Set<String> valid=new HashSet<>(Arrays.asList("name","phone","address","device","problem","date","source"));
        String[] fields={"name","phone","address","device","problem","date","source","price","expense","notes","status","completedAt","assignedUid493","visits4355","visitMoney4355","id","cloudId49","updatedAt","",null};
        for(String f:fields)for(boolean owner:new boolean[]{false,true})for(boolean edit:new boolean[]{false,true})for(boolean problem:new boolean[]{false,true})
            eq(MagicInline4358.allowed(f,owner,edit,problem),edit&&valid.contains(f)&&(owner||("problem".equals(f)&&problem)));
        for(String f:fields)eq(!MagicInline4358.label(f).isEmpty(),valid.contains(f));
        eq(MagicInline4358.sameField("A","A",1,1),true);eq(MagicInline4358.sameField("A","B",1,1),false);eq(MagicInline4358.sameField("A","A",1,2),false);eq(MagicInline4358.sameField("", "",0,0),true);eq(MagicInline4358.sameField("", "B",1,1),false);
        System.out.println("Inline4358: "+n+" checks passed");
    }
}
