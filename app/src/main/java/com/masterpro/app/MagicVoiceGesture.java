package com.masterpro.app;

/** Resolve competing hold-to-record gestures without Android dependencies. */
final class MagicVoiceGesture {
    static final int NONE=0, CANCEL=1, LOCK=2;
    private MagicVoiceGesture() {}
    static int action(float dx,float dy,float threshold) {
        if(threshold<=0||!Float.isFinite(dx)||!Float.isFinite(dy))return NONE;
        boolean left=dx<=-threshold, up=dy<=-threshold;
        if(left&&up)return Math.abs(dx)>=Math.abs(dy)?CANCEL:LOCK;
        if(left&&Math.abs(dx)>=Math.abs(dy))return CANCEL;
        if(up&&Math.abs(dy)>Math.abs(dx))return LOCK;
        return NONE;
    }
}
