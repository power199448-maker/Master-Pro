package com.masterpro.app;

import java.util.List;

/** Single route policy for gesture preview, release and fallback. No UI indices or edge exceptions. */
final class MagicGesture194 {
    private MagicGesture194() {}
    static boolean supports(String route) {
        return "Главная".equals(route) || "Работа".equals(route) || "Чаты".equals(route)
                || "Финансы".equals(route) || "Настройки".equals(route);
    }
    // step -1: finger moves right; +1: finger moves left.
    static String target(List<String> order, String route, int step) {
        if (!supports(route) || (step != -1 && step != 1)) return null;
        if ("Настройки".equals(route)) return step == 1 ? "Главная" : null;
        if ("Главная".equals(route) && step == -1) return "Настройки";
        return MagicNavOrder.neighbor(order, route, step);
    }
}
