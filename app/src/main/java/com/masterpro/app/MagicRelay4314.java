package com.masterpro.app;

/** A text-only order handoff. No finance, credentials, profile type, or internal notes. */
final class MagicRelay4314 {
    private MagicRelay4314() {}
    static boolean allowed(boolean owner, boolean validSession, boolean deleted, String ownerId, String assignee) {
        return owner && validSession && !deleted && !clean(ownerId).isEmpty()
                && !clean(assignee).isEmpty() && !clean(ownerId).equals(clean(assignee));
    }
    private static String clean(String s) { return s == null ? "" : s.trim(); }
    private static String value(String s) { return clean(s).isEmpty() ? "Не указано" : clean(s); }
    static String message(String number,String date,String type,String address,String name,String phone,String device,String problem) {
        return "МАСТЕР PRO · " + value(number)
                + "\n\nДата и время: " + value(date)
                + "\nВид обслуживания: " + value(type)
                + "\nАдрес: " + value(address)
                + "\nКлиент: " + value(name)
                + "\nТелефон: " + value(phone)
                + "\nУстройство: " + value(device)
                + "\n\nНеисправность:\n" + value(problem);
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
