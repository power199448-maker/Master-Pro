package com.masterpro.app;
import java.math.BigDecimal;
import java.math.RoundingMode;
/** Integer-cent adjustments; the order ledger remains the only source of revenue. */
final class MagicMultiVisit4355 {
    static final int MAX_VISITS=20, MAX_ENCODED=12000;
    static final long MAX_CENTS=100000000000000L;
    static long cents(String input) {
        String raw=input.trim().replace(',','.');
        if(raw.isEmpty())return 0;
        if(!raw.matches("[0-9]{1,13}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("amount");
        return checked(new BigDecimal(raw).movePointRight(2).longValueExact());
    }
    static String format(long cents){return BigDecimal.valueOf(checked(cents),2).stripTrailingZeros().toPlainString();}
    static long checked(long cents){if(cents<0||cents>MAX_CENTS)throw new IllegalArgumentException("amount");return cents;}
    static long adjust(long total,long previous,long next){return checked(Math.addExact(checked(total),Math.subtractExact(checked(next),checked(previous))));}
}
