package com.masterpro.app;

/** Builds the client-facing text; no costs, rewards or profit inputs. */
final class MagicClientReport {
    private MagicClientReport() {}
    static String create(String order, String notes, String total) {
        StringBuilder b = new StringBuilder("Мастер PRO\nРаботы выполнены\nЗаказ ").append(order);
        StringBuilder works = new StringBuilder();
        for (String line : notes.split("\\r?\\n")) {
            String item = line.trim();
            if (item.startsWith("• ") || item.startsWith("- ") || item.startsWith("– ")) item = item.substring(2).trim();
            if (!item.isEmpty()) works.append("\n• ").append(item);
        }
        if (works.length() > 0) b.append("\n\nВыполненные работы:").append(works);
        return b.append("\n\nИтого: ").append(total).append("\n\nСпасибо за обращение!").toString();
    }
}
