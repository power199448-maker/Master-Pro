package com.masterpro.app;
import java.util.*;
public final class CallPolicy4319Test {
    private static int n=0;
    private static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
    public static void main(String[] args){
        for(String s:new String[]{"+7 (978) 123-45-67","8 978 123 45 67","79781234567","9781234567","+7 978 123–45–67"})check(MagicCallPolicy4319.number(s).equals("79781234567"));
        for(String s:new String[]{null,"","anonymous","12345","+7abc9781234567","+7 978 123 45 67;123","*123#","1234567","+00000000000","+1234567890123456"})check(MagicCallPolicy4319.number(s).isEmpty());
        check(MagicCallPolicy4319.number("+44 7700 900123").equals("447700900123"));
        check(!MagicCallPolicy4319.number("+8 978 123 45 67").equals("79781234567"));
        Map<String,List<String>> groups=new LinkedHashMap<>();groups.put("a",Arrays.asList("+7 978 123-45-67","8 978 123 45 67","+7 978 000 00 01"));groups.put("b",Arrays.asList("+7 978 000 00 02","+7 978 000 00 01"));
        Map<String,String> index=MagicCallPolicy4319.index(groups);
        check(index.size()==2);check("a".equals(index.get(MagicCallPolicy4319.hash("79781234567"))));check("b".equals(index.get(MagicCallPolicy4319.hash("79780000002"))));check(!index.containsKey(MagicCallPolicy4319.hash("79780000001")));check(!index.containsKey(MagicCallPolicy4319.hash("79781234568")));check(!index.containsKey(MagicCallPolicy4319.hash("1234567")));
        groups.remove("b");check("a".equals(MagicCallPolicy4319.index(groups).get(MagicCallPolicy4319.hash("79780000001"))));
        check(MagicCallPolicy4319.preview("  текст  ").equals("текст"));check(MagicCallPolicy4319.preview("😀".repeat(161)).equals("😀".repeat(160)+"…"));
        for(int i=0;i<1000;i++){String d=String.format(Locale.ROOT,"978%07d",i);String canonical="7"+d;check(MagicCallPolicy4319.number("8"+d).equals(canonical));check(MagicCallPolicy4319.number("+7"+d).equals(canonical));check(MagicCallPolicy4319.number(d).equals(canonical));}
        System.out.println("CallPolicy4319Test: "+n+" checks passed");
    }
}
