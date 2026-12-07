package com.masterpro.app;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Read-only daily summary of completed orders. No persistence or new accounting entries. */
final class MagicDailyFinance {
    private MagicDailyFinance() {}
    static LocalDate day(long timestamp, ZoneId zone) {
        return Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate();
    }
    static boolean included(boolean completed, boolean deleted, long closedAt, long start, long end) {
        return completed && !deleted && closedAt > 0 && closedAt >= start && closedAt < end;
    }
    static double add(double a,double b) {
        return Double.isFinite(a)&&Double.isFinite(b)?a+b:Double.NaN;
    }
    static double ownerShare(double gross,double cost,double reward,boolean knownPolicy) {
        if(!knownPolicy||!Double.isFinite(gross)||!Double.isFinite(cost)||!Double.isFinite(reward))return Double.NaN;
        return Math.max(0,gross-cost-reward);
    }
    static final class Entry {
        final long id; final String label, master, rate; final double gross,cost,earned,share;
        Entry(long id,String label,String master,String rate,double gross,double cost,double earned,double share){
            this.id=id;this.label=label;this.master=master;this.rate=rate;this.gross=gross;this.cost=cost;this.earned=earned;this.share=share;
        }
    }
    static final class Day {
        final List<Entry> entries=new ArrayList<>();
        double gross,cost,earned,share,personal;
        void add(Entry e,boolean owner){
            entries.add(e);gross=MagicDailyFinance.add(gross,e.gross);cost=MagicDailyFinance.add(cost,e.cost);earned=MagicDailyFinance.add(earned,e.earned);share=MagicDailyFinance.add(share,e.share);
            if(owner&&e.master.isEmpty())personal=MagicDailyFinance.add(personal,e.earned);
        }
    }
}
