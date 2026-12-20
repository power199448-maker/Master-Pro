package com.masterpro.app;
public class MultiVisit4355Test {
    static int checks;
    static void check(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    static void reject(Runnable f){boolean rejected=false;try{f.run();}catch(IllegalArgumentException|ArithmeticException e){rejected=true;}check(rejected);}
    public static void main(String[] args){
        check(MagicMultiVisit4355.cents("1,25")==125);
        check(MagicMultiVisit4355.cents("1500")==150000);
        check(MagicMultiVisit4355.cents("  ")==0);
        check(MagicMultiVisit4355.format(123450).equals("1234.5"));
        check(MagicMultiVisit4355.cents("1000000000000")==MagicMultiVisit4355.MAX_CENTS);
        for(String v:new String[]{"-1","1.001","1e3","abc","1000000000001","NaN","Infinity","1,2,3"})reject(()->MagicMultiVisit4355.cents(v));
        long total=MagicMultiVisit4355.adjust(0,0,150000);check(total==150000);
        total=MagicMultiVisit4355.adjust(total,0,500000);check(total==650000);
        total=MagicMultiVisit4355.adjust(total,500000,500000);check(total==650000);
        total=MagicMultiVisit4355.adjust(total,500000,400000);check(total==550000);
        total=MagicMultiVisit4355.adjust(total,400000,0);check(total==150000);
        check(MagicMultiVisit4355.adjust(300000,0,200000)==500000);
        reject(()->MagicMultiVisit4355.adjust(100,200,0));
        reject(()->MagicMultiVisit4355.adjust(MagicMultiVisit4355.MAX_CENTS,0,1));
        reject(()->MagicMultiVisit4355.adjust(100,-1,10));
        for(long base=0;base<=10000;base+=100)for(long paid=0;paid<=10000;paid+=100){long t=MagicMultiVisit4355.adjust(base,0,paid);check(MagicMultiVisit4355.adjust(t,paid,paid)==t);check(MagicMultiVisit4355.adjust(t,paid,0)==base);}
        System.out.println("MultiVisit checks: "+checks);
    }
}
