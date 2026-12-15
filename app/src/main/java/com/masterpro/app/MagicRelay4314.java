package com.masterpro.app;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** A text-only order handoff. No finance, credentials, profile type, or internal notes. */
final class MagicRelay4314 {
    private MagicRelay4314() {}
    static boolean allowed(boolean owner, boolean validSession, boolean deleted, String ownerId, String assignee) {
        return owner && validSession && !deleted && !clean(ownerId).isEmpty()
                && !clean(assignee).isEmpty() && !clean(ownerId).equals(clean(assignee));
    }
    private static String clean(String s) { return s == null ? "" : s.trim(); }
    private static String value(String s) { return clean(s).isEmpty() ? "Не указано" : clean(s); }
    private static final Locale RU = Locale.forLanguageTag("ru-RU");
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("d MMMM, HH:mm", RU);
    private static final DateTimeFormatter FULL_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", RU);
    static String date(long stamp, ZoneId zone, int currentYear) {
        ZonedDateTime d = Instant.ofEpochMilli(stamp).atZone(zone);
        return (d.getYear() == currentYear ? SHORT_DATE : FULL_DATE).format(d);
    }
    static String message(String number,String date,String type,String address,String name,String phone,String device,String problem) {
        return "⚡ МАСТЕР PRO · " + value(number).replaceFirst("^№\\s+", "№")
                + "\n\n📅 " + value(date)
                + "\n📍 " + value(address)
                + "\n📞 " + value(phone)
                + "\n🚗 " + value(type)
                + "\n\n👤 " + value(name)
                + "\n\n🖥 " + value(device)
                + "\n" + value(problem);
    }
    static boolean unchanged(String shownId,String freshId,String shownName,String freshName,String shownText,String freshText) {
        return shownId != null && shownId.equals(freshId) && shownName != null && shownName.equals(freshName)
                && shownText != null && shownText.equals(freshText);
    }
    static String[] packages(int target) {
        if(target==0) return new String[]{"org.telegram.messenger","org.telegram.messenger.web"};
        if(target==1) return new String[]{"com.whatsapp","com.whatsapp.w4b"};
        return new String[0];
    }
}
