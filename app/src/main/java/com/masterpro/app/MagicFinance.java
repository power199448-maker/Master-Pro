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
    /** Owner's completed personal order net; team completed order gross before commission. */
    static final class Checks {
        private double ownNet, teamGross;
        private int ownCount, teamCount;
        void add(boolean own,double gross,double cost) {
            if(own){ownNet+=gross-cost;ownCount++;}
            else{teamGross+=gross;teamCount++;}
        }
        double mine(){return averageNet(ownNet,ownCount);}
        double masters(){return averageNet(teamGross,teamCount);}
    }
}
