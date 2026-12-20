package com.masterpro.app;

/** Direction hysteresis for the Work filter panel. No Android dependencies. */
final class MagicFilterMotion4342 {
    private final int threshold;
    private int previous=-1,top,travel;
    MagicFilterMotion4342(int threshold){this.threshold=Math.max(1,threshold);}
    static int visibleHeight(int natural,float fraction){return Math.round(Math.max(0,natural)*Math.max(0f,Math.min(1f,fraction)));}
    static long duration(float from,float to){return Math.max(80L,Math.round(240f*Math.min(1f,Math.abs(to-from))));}
    void reset(){previous=-1;travel=0;}
    // +1 collapse; -1 expand; 0 unchanged. Layout and idle callbacks reset externally.
    int sample(int first,int offset,boolean atTop,boolean hidden){
        if(first<0){reset();return 0;}
        if(previous<0){previous=first;top=offset;return 0;}
        int delta=first==previous?(int)Math.max(-threshold,Math.min(threshold,(long)top-offset)):first>previous?threshold:-threshold;
        previous=first;top=offset;
        if(delta==0)return 0;
        if((travel>0&&delta<0)||(travel<0&&delta>0))travel=0;
        travel=Math.max(-threshold,Math.min(threshold,travel+delta));
        if(hidden&&(travel<=-threshold||(atTop&&delta<0))){reset();return -1;}
        if(!hidden&&travel>=threshold&&!atTop){reset();return 1;}
        return 0;
    }
}
