package com.masterpro.app;

/** Local appearance options. No order, account or cloud mutations. */
final class Studio423 {
    static final String[] NAMES={"Magic Blue", "Emerald", "Graphite", "Violet", "Ocean", "Amber"};
    static final int[] LIGHT={0xff28569a,0xff17664e,0xff505866,0xff6746a3,0xff176c78,0xff90601e};
    static final int[] DARK={0xff82aaff,0xff83dfbb,0xffc0c7d1,0xffc5aafa,0xff86d7de,0xfff2c77f};
    static final int[] PRIMARY={0xff28569a,0xff17664e,0xff505866,0xff6746a3,0xff176c78,0xff90601e};
    static int clamp(int v,int max){return Math.max(0,Math.min(max,v));}
    static int accent(int n,boolean dark){return (dark?DARK:LIGHT)[clamp(n,5)];}
    static int primary(int n){return PRIMARY[clamp(n,5)];}
    static boolean night(int now,int start,int end){now=Math.floorMod(now,1440);start=Math.floorMod(start,1440);end=Math.floorMod(end,1440);return start!=end&&(start<end?now>=start&&now<end:now>=start||now<end);}
    static int padding(int mode,int normal){return Math.max(4,normal+(clamp(mode,2)-1)*4);}
    static int font(int mode,int size){return Math.max(10,size+clamp(mode,2)-1);}
    static int blend(int a,int b,int percent){int p=clamp(percent,100),q=100-p;return 0xff000000|((((a>>16&255)*q+(b>>16&255)*p)/100)<<16)|((((a>>8&255)*q+(b>>8&255)*p)/100)<<8)|(((a&255)*q+(b&255)*p)/100);}
}
