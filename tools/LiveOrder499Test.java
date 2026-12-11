package com.masterpro.app;
public class LiveOrder499Test {
    static int count=0;
    static void check(long expected,long got){if(expected!=got)throw new AssertionError(expected+" != "+got);count++;}
    public static void main(String[] args){
        check(0,MagicLiveOrderClock499.duration(0,10,1,1000,300,1));
        check(0,MagicLiveOrderClock499.duration(100,-1,1,1000,300,1));
        check(0,MagicLiveOrderClock499.duration(100,10,1,50,1,2));
        check(900,MagicLiveOrderClock499.duration(100,10,1,1000,20,2));
        check(900,MagicLiveOrderClock499.duration(100,10,-1,1000,20,-1));
        check(500,MagicLiveOrderClock499.duration(1000,1000,1,1,1500,1));
        check(0,MagicLiveOrderClock499.duration(1000,1000,1,1000,1000,1));
        for(int i=0;i<1000;i++){
            long n=i*60_000L;
            check(n,MagicLiveOrderClock499.duration(1_000_000,1000,3,1_000_000-n,1000+n,3));
            check(n,MagicLiveOrderClock499.duration(1_000_000,1000,3,1_000_000+n,42,4));
        }
        System.out.println("Live Order clock checks: "+count);
    }
}
