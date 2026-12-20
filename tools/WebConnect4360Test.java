package com.masterpro.app;
public final class WebConnect4360Test {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        String id="0123456789abcdef0123456789abcdef";
        check(MagicWebConnect4360.normalize(" "+id.toUpperCase()+" ").equals(id));
        check(MagicWebConnect4360.normalize("not a code").isEmpty());
        check(MagicWebConnect4360.serviceLabel("2").equals("Установка Windows 10/11 с драйверами"));
        check(MagicWebConnect4360.serviceLabel("unknown").isEmpty());
        check(MagicWebConnect4360.normalize(id+"x").isEmpty());
        check(MagicWebConnect4360.url(false).toString().equals("https://masterpro.isp.regruhosting.ru/lead-test.php"));
        check(MagicWebConnect4360.url(true).toString().equals("http://masterpro.isp.regruhosting.ru/lead-test.php"));
        for(String op:new String[]{"receive","confirm","status"})check(MagicWebConnect4360.payload(op,id).equals("{\"mode\":\"demo\",\"request_id\":\""+id+"\",\"op\":\""+op+"\"}"));
        for(String op:new String[]{"create","login","order","\"}"}){try{MagicWebConnect4360.payload(op,id);throw new AssertionError();}catch(IllegalArgumentException expected){}}
        try{MagicWebConnect4360.payload("receive",id+"\"");throw new AssertionError();}catch(IllegalArgumentException expected){}
        System.out.println("Magic Web Connect Java tests: code, exact URLs, operation allowlist, fixed JSON: OK");
    }
}
