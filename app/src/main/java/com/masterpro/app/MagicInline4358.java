package com.masterpro.app;

/** Whitelist only metadata fields; no financial or closure fields. */
final class MagicInline4358 {
    private MagicInline4358() {}
    static String label(String field) {
        if(field==null)return "";
        switch(field){
            case "name":return "Имя клиента";
            case "phone":return "Телефоны";
            case "address":return "Адрес";
            case "device":return "Тип техники";
            case "problem":return "Неисправность";
            case "date":return "Дата и время";
            case "source":return "Источник клиента";
            default:return "";
        }
    }
    static boolean allowed(String field,boolean owner,boolean ordersEdit,boolean editProblem){
        return ordersEdit&&!label(field).isEmpty()&&(owner||("problem".equals(field)&&editProblem));
    }
    static boolean sameField(String original,String current,long created,long currentCreated){
        return created==currentCreated&&java.util.Objects.equals(original,current);
    }
}
