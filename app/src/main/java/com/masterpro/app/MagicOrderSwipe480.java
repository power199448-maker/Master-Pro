package com.masterpro.app;

/** Pure gesture thresholds: no automatic destructive or financial action. */
final class MagicOrderSwipe480 {
    private MagicOrderSwipe480() {}
    static boolean vertical(float dx,float dy,float slop){return Math.abs(dy)>slop&&Math.abs(dy)>Math.abs(dx);}
    static boolean horizontal(float dx,float dy,float slop){return Math.abs(dx)>slop&&Math.abs(dx)>1.8f*Math.abs(dy);}
    static boolean reveal(float dx,float dy,float minimum,int width){return width>0&&horizontal(dx,dy,Math.min(minimum,width*.55f));}
}
