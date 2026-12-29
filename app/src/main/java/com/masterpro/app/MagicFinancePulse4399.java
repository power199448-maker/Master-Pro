package com.masterpro.app;

/** Display-only normalization. Never modifies the ledger or reveals hidden amounts. */
final class MagicFinancePulse4399 {
    private MagicFinancePulse4399() {}
    static boolean showBar(double amount, boolean privacy, boolean maySeeReward) {
        return !privacy && maySeeReward && Double.isFinite(amount);
    }
    static double scale(double max, double amount, boolean privacy, boolean maySeeReward) {
        return showBar(amount, privacy, maySeeReward) ? Math.max(Math.abs(max), Math.abs(amount)) : Math.abs(max);
    }
    static float fraction(double amount, double max, boolean privacy, boolean maySeeReward) {
        if (!showBar(amount, privacy, maySeeReward) || !Double.isFinite(max) || max <= 0) return 0f;
        return (float)Math.min(1d, Math.abs(amount) / max);
    }
    static boolean showToday(long start, long end, long dayStart) {
        return dayStart >= start && dayStart < end;
    }
}
