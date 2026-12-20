package com.masterpro.app;

import java.util.regex.Pattern;

/** Display-only currency redaction and bounded workspace preferences. */
final class MagicWorkspace4357 {
    private static final Pattern AMOUNT=Pattern.compile("(?<![\\p{L}\\p{N}])[-+−–]?\\d+(?:[ \\u00a0\\u202f]\\d{3})*(?:[,.]\\d+)?[ \\u00a0\\u202f]*(?:₽|руб(?:\\.|лей|ля)?(?![\\p{L}]))",Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE);
    static String mask(String text){return text==null?null:AMOUNT.matcher(text).replaceAll("••• ₽");}
    static String route(String value){return "Заказы".equals(value)||"Клиенты".equals(value)||"Финансы".equals(value)?value:"Главная";}
    static int month(int value){return value>=1900*12&&value<=2100*12+11?value:Integer.MIN_VALUE;}
    static int clamp(int value,int min,int max){return Math.max(min,Math.min(max,value));}
    static String bounded(String value){return value==null?"":value.substring(0,Math.min(500,value.length()));}
    private MagicWorkspace4357(){}
}
