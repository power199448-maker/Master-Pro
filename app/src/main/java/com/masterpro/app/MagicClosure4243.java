package com.masterpro.app;

/** The existing completedAt value is also used for cancellations. */
final class MagicClosure4243 {
    private MagicClosure4243() {}
    static boolean isClosed(String status) {
        return "Выполнен".equals(status) || "Отменён".equals(status) || "Отказ от ремонта".equals(status);
    }
    static long transition(String before,String after,long previous,long now) {
        if(!isClosed(after))return 0;
        if(after.equals(before))return Math.max(0,previous);
        return now;
    }
}
