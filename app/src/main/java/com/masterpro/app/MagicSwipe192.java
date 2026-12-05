package com.masterpro.app;

/** Directional, bounded interactive page movement; independent of Android views. */
final class MagicSwipe192 {
    private MagicSwipe192() {}
    static float offset(float dx,int step,int width){
        if(width<=0||(step!=1&&step!=-1)||!Float.isFinite(dx))return 0;
        float x=Math.max(-width,Math.min(width,dx));return x*step>0?0:x;
    }
    static boolean commit(float offset,int width,float threshold){return width>0&&Math.abs(offset)>Math.min(threshold,width*.24f);}
    static long duration(float start,float end,int width){return Math.max(90,Math.min(220,Math.round(220*Math.abs(end-start)/Math.max(1,width))));}
}
