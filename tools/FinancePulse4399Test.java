package com.masterpro.app;

public final class FinancePulse4399Test {
    static int checks;
    static void check(boolean pass) { checks++; if (!pass) throw new AssertionError("check " + checks); }
    static void eq(float actual, float expected) { check(Math.abs(actual-expected)<1e-6f); }
    public static void main(String[] args) {
        double[] values={4900,14100,12500,5600,1800,2500,13500,4600};
        double max=0;
        for (double v:values) max=MagicFinancePulse4399.scale(max,v,false,true);
        check(max==14100);
        for(double v:values) eq(MagicFinancePulse4399.fraction(v,max,false,true),(float)(v/14100));
        check(MagicFinancePulse4399.scale(max,-22000,false,true)==22000);
        eq(MagicFinancePulse4399.fraction(-22000,22000,false,true),1f);
        eq(MagicFinancePulse4399.fraction(-4900,14100,false,true),4900f/14100);
        eq(MagicFinancePulse4399.fraction(0,max,false,true),0f);
        eq(MagicFinancePulse4399.fraction(0,0,false,true),0f);
        eq(MagicFinancePulse4399.fraction(200,max,true,true),0f);
        eq(MagicFinancePulse4399.fraction(200,max,false,false),0f);
        check(!MagicFinancePulse4399.showBar(200,true,true));
        check(!MagicFinancePulse4399.showBar(200,false,false));
        check(MagicFinancePulse4399.showBar(0,false,true));
        check(!MagicFinancePulse4399.showBar(Double.NaN,false,true));
        check(!MagicFinancePulse4399.showBar(Double.POSITIVE_INFINITY,false,true));
        check(!MagicFinancePulse4399.showBar(Double.NEGATIVE_INFINITY,false,true));
        check(MagicFinancePulse4399.scale(10,Double.NaN,false,true)==10);
        check(MagicFinancePulse4399.scale(10,Double.POSITIVE_INFINITY,false,true)==10);
        check(MagicFinancePulse4399.scale(10,100000,true,true)==10);
        check(MagicFinancePulse4399.scale(10,100000,false,false)==10);
        eq(MagicFinancePulse4399.fraction(100,50,false,true),1f);
        eq(MagicFinancePulse4399.fraction(0,Double.NaN,false,true),0f);
        eq(MagicFinancePulse4399.fraction(0,-5,false,true),0f);
        check(MagicFinancePulse4399.showToday(10,20,10));
        check(MagicFinancePulse4399.showToday(10,20,19));
        check(!MagicFinancePulse4399.showToday(10,20,20));
        check(!MagicFinancePulse4399.showToday(10,20,9));
        for(int i=-500;i<=500;i++){
            for(boolean privacy:new boolean[]{true,false}){
                for(boolean allowed:new boolean[]{true,false}){
                    float fraction=MagicFinancePulse4399.fraction(i,500,privacy,allowed);
                    eq(fraction,!privacy&&allowed?Math.abs(i)/500f:0);
                    check(MagicFinancePulse4399.showBar(i,privacy,allowed)==(!privacy&&allowed));
                }
            }
        }
        System.out.println("Finance Pulse: "+checks+" checks passed");
    }
}
