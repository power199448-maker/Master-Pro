package com.masterpro.app;

/** Pure gesture gate: short, single-finger taps only, no scroll/drag/long press. */
final class MagicTap4231 {
    private boolean active;
    private float x,y;
    private long start;
    void down(float x,float y,long at,boolean target){this.x=x;this.y=y;start=at;active=target;}
    void move(float x,float y,int slop){if(active&&(Math.abs(x-this.x)>slop||Math.abs(y-this.y)>slop))active=false;}
    void cancel(){active=false;}
    boolean up(float x,float y,long at,int slop,long longPress,boolean sameTarget){
        move(x,y,slop);
        boolean tap=active&&sameTarget&&at>=start&&at-start<longPress;
        cancel();return tap;
    }
}
