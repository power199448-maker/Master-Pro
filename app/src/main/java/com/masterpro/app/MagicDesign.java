package com.masterpro.app;

/** Shared visual tokens; no business logic or account-dependent permissions. */
final class MagicDesign {
    private MagicDesign() {}
    static final int CARD_RADIUS=16, BUTTON_RADIUS=12, INPUT_RADIUS=10, CHIP_RADIUS=14;
    static final int ACTION_HEIGHT=44, CARD_HORIZONTAL=14, CARD_VERTICAL=12;
    static int secondary(boolean dark){return dark?0xff34445e:0xffeaf0ff;}
    static int primary(boolean dark,int accent){return dark?0xff28569a:accent;}
    static int input(boolean dark){return dark?0xff172337:0xfff8fafc;}
    static int border(boolean dark){return dark?0xff52617a:0xffdce3ed;}
    static int status(String value,boolean dark,int blue,int green,int red){
        switch(value){
            case "Выполнен": return green;
            case "Готов к выдаче": return dark?0xff5eead4:0xff0f766e;
            case "Отказ от ремонта": case "Отменён": return red;
            case "Ожидает подтверждения": return dark?0xffffb74d:0xffb45309;
            case "Ожидает запчасти": return dark?0xfffacc70:0xffa16207;
            case "В работе": return dark?0xffc4a5fa:0xff7040b5;
            case "Согласован": return dark?0xff7dd3fc:0xff0369a1;
            default:return blue;
        }
    }
}
