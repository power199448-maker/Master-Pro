package com.masterpro.app;
import java.util.*;
public final class MultiContact430Test {
 static int checks;
 static void check(boolean v){checks++;if(!v)throw new AssertionError("Check "+checks);}
 public static void main(String[] args){
  String a="+7 (978) 000-00-01",b="+7 (978) 000-00-02",c="+7 (978) 000-00-03";
  check(MagicMultiContact430.join(List.of()).equals(""));
  check(MagicMultiContact430.join(List.of(a)).equals(a));
  check(MagicMultiContact430.join(List.of(a,b)).equals(a+"; "+b));
  check(MagicMultiContact430.join(List.of(b,a)).equals(b+"; "+a));
  check(MagicMultiContact430.join(List.of(a,"89780000001","9780000001",b)).equals(a+"; "+b));
  check(MagicMultiContact430.join(List.of("", "  ", a+"\n"+b+","+c)).equals(a+"; "+b+"; "+c));
  check(MagicMultiContact430.join(List.of(a,"внутренний номер", "42", "42")).equals(a+"; внутренний номер; 42"));
  check(MagicSearch.matchesPhone(a+"; "+b,"89780000002"));
  check(MagicSearch.matchesPhone(a+"; "+b,"0000002"));
  check(!MagicSearch.matchesPhone(a+"; "+b,"89780000003"));
  check(MagicSearch.intersectsPhones498(a+"; "+b,MagicSearch.exactPhones498(b)));
  check(MagicMultiContact430.join(MagicSearch.phoneNumbers(a+"; "+b)).equals(a+"; "+b));
  for(int count=1;count<=100;count++){
   ArrayList<String> list=new ArrayList<>();for(int i=0;i<count;i++){list.add(String.format(Locale.ROOT,"+7 978 %07d",i));list.add(String.format(Locale.ROOT,"8 978 %07d",i));}
   String joined=MagicMultiContact430.join(list);check(MagicSearch.phoneNumbers(joined).size()==count);check(MagicMultiContact430.join(MagicSearch.phoneNumbers(joined)).equals(joined));
   for(String n:MagicSearch.phoneNumbers(joined))check(MagicSearch.matchesPhone(joined,n));
  }
  System.out.println("Multi-contact checks: "+checks);
 }
}
