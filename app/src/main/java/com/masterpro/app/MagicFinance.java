package com.masterpro.app;

/** Shared average-net calculation for all financial screens. */
final class MagicFinance {
    private MagicFinance() {}
    static double averageNet(double net, int completed) {
        return completed <= 0 ? 0 : net / completed;
    }
}
