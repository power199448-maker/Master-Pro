package com.masterpro.app;

/** Shared average-net calculation for all financial screens. */
final class MagicFinance {
    private MagicFinance() {}
    static long[] dayRange(long now, java.time.ZoneId zone) {
        java.time.LocalDate day = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate();
        return new long[]{day.atStartOfDay(zone).toInstant().toEpochMilli(), day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()};
    }
    static double averageNet(double net, int completed) {
        return completed <= 0 ? 0 : net / completed;
    }
}
