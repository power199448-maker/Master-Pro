package com.masterpro.app;
public class Action433Test {
 public static void main(String[] args){int n=0;
 for(int captured=0;captured<3;captured++)for(int session=0;session<3;session++)for(int bits=0;bits<32;bits++)for(long now:new long[]{0,99,100,101}){
 boolean auth=(bits&1)!=0,access=(bits&2)!=0,ready=(bits&4)!=0,blocked=(bits&8)!=0,owner=(bits&16)!=0;
 boolean expected=captured==session&&auth&&access&&ready&&!blocked&&(owner||now<100);
 if(MagicAction433.allowed(captured,session,auth,access,ready,blocked,owner,now,100)!=expected)throw new AssertionError();n++;
 }
 for(String a:new String[]{null,"local_1","doc1","doc2"})for(String b:new String[]{null,"local_1","doc1","doc2"}){if(MagicAction433.sameOrder(a,b)!=(a!=null&&a.equals(b)))throw new AssertionError();n++;}
 System.out.println("Action Fix checks: "+n);
 }
}
