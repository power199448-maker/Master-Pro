package com.masterpro.app;
/** Explicit status-based repair actions, independent of local sessions. */
final class MagicSimpleRepair432 {
    private MagicSimpleRepair432(){}
    static boolean canStart(String status){return "Ожидает подтверждения".equals(status)||"Новый".equals(status)||"Согласован".equals(status)||"Ожидает запчасти".equals(status);}
    static boolean canClose(String status){return "В работе".equals(status)||"Готов к выдаче".equals(status);}
}
