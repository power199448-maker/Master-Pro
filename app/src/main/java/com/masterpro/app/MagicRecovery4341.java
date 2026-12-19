package com.masterpro.app;

/** Process-local retry gate. It never changes data, access rights, or revision numbers. */
final class MagicRecovery4341 {
    private int failures;
    private long due;
    private boolean pending, manualOnly;

    static boolean transientCode(String code) {
        return "UNAVAILABLE".equals(code) || "DEADLINE_EXCEEDED".equals(code)
                || "RESOURCE_EXHAUSTED".equals(code) || "INTERNAL".equals(code)
                || "UNKNOWN".equals(code) || "CANCELLED".equals(code);
    }
    static long delay(int failures) {
        return Math.min(300_000L, 15_000L << Math.min(5, Math.max(0, failures - 1)));
    }
    void fail(String code, long now) {
        if (manualOnly) return; // An access/configuration failure cannot be downgraded.
        failures = Math.min(6, failures + 1);
        pending = true;
        manualOnly = !transientCode(code);
        long wait = delay(failures);
        due = now > Long.MAX_VALUE - wait ? Long.MAX_VALUE : now + wait;
    }
    boolean pending() { return pending; }
    boolean manualOnly() { return manualOnly; }
    boolean ready(long now, boolean online, boolean busy) {
        return pending && !manualOnly && online && !busy && now >= due;
    }
    void beginRetry() { pending = false; } // Keep attempt count until a confirmed snapshot.
    void reset() { failures = 0; due = 0; pending = false; manualOnly = false; }
}
