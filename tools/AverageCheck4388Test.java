package com.masterpro.app;
public class AverageCheck4388Test {
    private static void eq(double actual,double expected){if(Math.abs(actual-expected)>0.000001 || !Double.isFinite(actual))throw new AssertionError(actual+" != "+expected);}
    public static void main(String[] args){
        MagicFinance.Checks c=new MagicFinance.Checks();eq(c.mine(),0);eq(c.masters(),0);
        c.add(true,5000,1000);c.add(true,8000,2000);eq(c.mine(),5000);eq(c.masters(),0);
        c.add(false,4000,1500);c.add(false,6000,2000);eq(c.masters(),5000);eq(c.mine(),5000);
        c.add(false,2000,0);eq(c.masters(),4000);eq(c.mine(),5000);
        System.out.println("AverageCheck4388: 8 checks passed");
    }
}
