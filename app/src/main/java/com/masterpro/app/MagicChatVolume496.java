package com.masterpro.app;

/** Independent linear amplitude control for foreground chat sounds only. */
final class MagicChatVolume496 {
    static final int DEFAULT_PERCENT=50;
    private MagicChatVolume496(){}
    static int clamp(int percent){return Math.max(0,Math.min(100,percent));}
    static float gain(int percent){return clamp(percent)/100f;}
}
