package com.masterpro.app;

import java.util.ArrayList;
import java.util.Locale;

/** Cursor navigation; does not retain rendered pages or load all messages. */
final class MagicChatHistory<T> {
    static final int PAGE_SIZE = 40;
    private final ArrayList<T> cursors = new ArrayList<>();
    private int searchPages;
    boolean isLatest() { return cursors.isEmpty(); }
    int page() { return cursors.size() + 1; }
    T cursor() { return isLatest() ? null : cursors.get(cursors.size() - 1); }
    void older(T cursor) { if (cursor == null) throw new IllegalArgumentException("cursor"); cursors.add(cursor); }
    void newer() { cancelSearch(); if (!isLatest()) cursors.remove(cursors.size() - 1); }
    void clear() { cursors.clear(); cancelSearch(); }
    ArrayList<T> snapshot() { return new ArrayList<>(cursors); }
    void restore(java.util.List<T> saved) { clear(); cursors.addAll(saved); }
    void beginSearch() { searchPages = 5; }
    boolean searching() { return searchPages > 0; }
    boolean nextSearchPage() { return searchPages > 0 && --searchPages > 0; }
    void cancelSearch() { searchPages = 0; }
    static boolean matches(String body, String needle) {
        return body != null && needle != null && !needle.isEmpty()
                && body.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }
}
