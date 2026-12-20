package com.masterpro.app;
public final class FilterScroll4346Test {
    static int checks;
    static void eq(int got,int want){checks++;if(got!=want)throw new AssertionError(got+" != "+want);}
    public static void main(String[] args){
        for(int h=1;h<=360;h++)for(int remaining=0;remaining<=h;remaining++){
            eq(MagicFilterScroll4346.remaining(0,h,remaining+12,12),remaining);
            eq(MagicFilterScroll4346.remaining(1,h,remaining+12,12),0);
        }
        eq(MagicFilterScroll4346.remaining(0,0,100,0),0);
        eq(MagicFilterScroll4346.remaining(0,200,-100,0),0);
        eq(MagicFilterScroll4346.remaining(0,200,400,0),200);
        eq(MagicFilterScroll4346.remaining(0,200,Integer.MIN_VALUE,Integer.MAX_VALUE),0);
        eq(MagicFilterScroll4346.remaining(0,200,Integer.MAX_VALUE,Integer.MIN_VALUE),200);
        System.out.println("Native filter header checks: "+checks);
    }
}
