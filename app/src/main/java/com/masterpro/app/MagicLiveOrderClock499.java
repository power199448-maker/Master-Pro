package com.masterpro.app;
final class MagicLiveOrderClock499 {
    private MagicLiveOrderClock499(){}
    // Use monotonic time on the same boot, wall time only as a reboot fallback.
    static long duration(long wall,long elapsed,int boot,long nowWall,long nowElapsed,int nowBoot){
        if(wall<=0||elapsed<0)return 0;
        if(boot>=0&&boot==nowBoot&&nowElapsed>=elapsed)return nowElapsed-elapsed;
        return nowWall>=wall?nowWall-wall:0;
    }
}
