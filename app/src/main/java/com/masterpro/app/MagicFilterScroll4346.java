package com.masterpro.app;

/** Visible remainder of the native list header. No animation or direction state. */
final class MagicFilterScroll4346 {
    static int remaining(int firstPosition,int headerHeight,int firstBottom,int paddingTop){
        if(firstPosition!=0||headerHeight<=0)return 0;
        return (int)Math.max(0L,Math.min((long)headerHeight,(long)firstBottom-paddingTop));
    }
}
