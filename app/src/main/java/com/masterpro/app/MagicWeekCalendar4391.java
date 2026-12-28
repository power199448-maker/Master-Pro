package com.masterpro.app;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Read-only home schedule. Never substitutes creation/closure timestamps for the visit date. */
final class MagicWeekCalendar4391 {
    private static final Locale RU = new Locale("ru", "RU");
    private static final Pattern TIMED = Pattern.compile("\\d{2}\\.\\d{2}\\.\\d{2}(?:\\d{2})? \\d{2}:\\d{2}");
    private MagicWeekCalendar4391() {}

    static LocalDate localDay(Date date, ZoneId zone) {
        return date == null ? null : Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate();
    }
    static LocalDate weekStart(LocalDate day) {
        return day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
    static LocalDate shiftWeek(LocalDate selected, int step) {
        return selected.plusWeeks(step);
    }
    static boolean hasTime(String raw) {
        return raw != null && TIMED.matcher(raw.trim()).matches();
    }
    static boolean overdue(LocalDate day, LocalDate today) {
        return day != null && day.isBefore(today);
    }
    static String dayLabel(LocalDate day, LocalDate today) {
        String date = day.format(DateTimeFormatter.ofPattern(
                day.getYear() == today.getYear() ? "d MMMM" : "d MMMM yyyy", RU));
        if (day.equals(today)) return "Сегодня, " + date;
        if (day.equals(today.plusDays(1))) return "Завтра, " + date;
        return date;
    }
    static String rangeLabel(LocalDate selected) {
        LocalDate start = weekStart(selected), end = start.plusDays(6);
        String left = start.format(DateTimeFormatter.ofPattern(
                start.getYear() == end.getYear() ? "d MMM" : "d MMM yyyy", RU));
        String right = end.format(DateTimeFormatter.ofPattern("d MMM yyyy", RU));
        return left + " – " + right;
    }

    static String compactRangeLabel(LocalDate selected,LocalDate today){
        LocalDate start=weekStart(selected),end=start.plusDays(6);
        boolean nearby=Math.abs(java.time.temporal.ChronoUnit.DAYS.between(today,start))<=14;
        if(start.getYear()!=end.getYear()&&!nearby)return rangeLabel(selected);
        DateTimeFormatter shortDate=DateTimeFormatter.ofPattern("d MMM",RU);
        String label=start.format(shortDate)+" – "+end.format(shortDate);
        return !nearby&&end.getYear()!=today.getYear()?label+" "+end.getYear():label;
    }

    static final class Entry {
        final int index;
        final long millis;
        final LocalDate day;
        final boolean timed, pinned;
        Entry(int index, Date scheduled, boolean timed, boolean pinned, ZoneId zone) {
            this.index = index;
            this.millis = scheduled == null ? Long.MAX_VALUE : scheduled.getTime();
            this.day = localDay(scheduled, zone);
            this.timed = scheduled != null && timed;
            this.pinned = pinned;
        }
    }

    static final class Snapshot {
        final LocalDate today;
        final int active;
        private final Map<LocalDate, List<Entry>> byDay = new HashMap<>();
        final List<Entry> overdue, undated, pinned;
        Snapshot(LocalDate today, List<Entry> activeOrders) {
            this.today = today;
            this.active = activeOrders.size();
            List<Entry> late = new ArrayList<>(), missing = new ArrayList<>(), marked = new ArrayList<>();
            for (Entry e : activeOrders) {
                if (e.day == null) missing.add(e);
                else {
                    byDay.computeIfAbsent(e.day, k -> new ArrayList<>()).add(e);
                    if (overdue(e.day, today)) late.add(e);
                }
                if (e.pinned) marked.add(e);
            }
            // Calendar days first, then known visit times. Legacy dates with no time go last for that day.
            Comparator<Entry> order = Comparator
                    .comparing((Entry e) -> e.day, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(e -> !e.timed)
                    .thenComparingLong(e -> e.millis)
                    .thenComparingInt(e -> e.index);
            for (Map.Entry<LocalDate, List<Entry>> group : byDay.entrySet()) {
                group.getValue().sort(order);
                group.setValue(Collections.unmodifiableList(group.getValue()));
            }
            late.sort(order);
            missing.sort(order);
            marked.sort(order);
            overdue = Collections.unmodifiableList(late);
            undated = Collections.unmodifiableList(missing);
            pinned = Collections.unmodifiableList(marked);
        }
        List<Entry> on(LocalDate day) {
            return byDay.getOrDefault(day, Collections.emptyList());
        }
        int count(LocalDate day) { return on(day).size(); }
        LocalDate nextDayAfter(LocalDate day) {
            LocalDate next=null;
            for(LocalDate candidate:byDay.keySet())if(candidate.isAfter(day)&&(next==null||candidate.isBefore(next)))next=candidate;
            return next;
        }

    }
}
