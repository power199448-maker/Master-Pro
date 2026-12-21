package com.masterpro.app;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

/** Only an opaque DEMO code is sent. No Firebase, customer data or order mutation. */
final class MagicWebConnect4360 {
    static final String HOST = "master-pro-82.ru";
    private static final Pattern CODE = Pattern.compile("[0-9a-f]{32}");
    static String normalize(String input) {
        String value = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
        return CODE.matcher(value).matches() ? value : "";
    }
    static String payload(String op, String id) {
        if (!CODE.matcher(id).matches() || !("receive".equals(op)||"confirm".equals(op)||"status".equals(op)))
            throw new IllegalArgumentException("Invalid DEMO request");
        return "{\"mode\":\"demo\",\"request_id\":\""+id+"\",\"op\":\""+op+"\"}";
    }
    static String serviceLabel(String id) {
        switch(id){
            case "repair-pc": return "Ремонт компьютера";
            case "repair-laptop": return "Ремонт ноутбука";
            case "1": return "Диагностика компьютера или ноутбука";
            case "22": return "Выезд мастера по Симферополю";
            case "2": return "Установка Windows 10/11 с драйверами";
            case "5": return "Удаление вирусов и вредоносных программ";
            case "8": return "Восстановление загрузки Windows без переустановки";
            case "9": return "Установка и настройка программ";
            case "15": return "Обновление и настройка BIOS/UEFI";
            case "16": return "Оптимизация и ускорение компьютера или ноутбука";
            case "3": return "Чистка компьютера с заменой термопасты";
            case "4": return "Чистка ноутбука с разборкой и заменой термопасты";
            case "6": return "Установка или замена SSD / HDD";
            case "7": return "Установка или увеличение оперативной памяти";
            case "11": return "Сборка компьютера из комплектующих";
            case "17": return "Замена матрицы ноутбука";
            case "18": return "Замена клавиатуры ноутбука";
            case "19": return "Замена блока питания компьютера";
            case "21": return "Замена аккумулятора ноутбука";
            case "10": return "Настройка роутера, Wi-Fi и интернета";
            case "12": return "Удалённая компьютерная помощь";
            case "13": return "Настройка и подключение принтеров, сканеров и МФУ";
            case "14": return "Восстановление данных с HDD, SSD и флешек";
            case "20": return "Резервное копирование и перенос данных";
            case "other": return "Другая услуга";
            default: return "";
        }
    }
    static URL url(boolean httpDemo) throws IOException {
        if(httpDemo)throw new IOException("HTTPS required");
        return new URL("https://"+HOST+"/lead-test.php");
    }
    static final class Reply {
        final int status; final String body;
        Reply(int status,String body){this.status=status;this.body=body;}
    }
    static Reply request(String op,String id,boolean httpDemo) throws IOException {
        byte[] bytes=payload(op,id).getBytes(StandardCharsets.UTF_8);
        HttpURLConnection c=(HttpURLConnection)url(httpDemo).openConnection();
        try {
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setUseCaches(false);
            c.setRequestMethod("POST");c.setDoOutput(true);
            c.setRequestProperty("Content-Type","application/json");
            c.setRequestProperty("Accept","application/json");
            c.setRequestProperty("Cache-Control","no-store");
            c.setRequestProperty("Cookie","");c.setRequestProperty("Authorization","");
            c.setFixedLengthStreamingMode(bytes.length);
            try(OutputStream out=c.getOutputStream()){out.write(bytes);}
            int status=c.getResponseCode();
            if(status>=300&&status<400)throw new IOException("Redirect rejected");
            InputStream response=status>=400?c.getErrorStream():c.getInputStream();
            if(response==null) return new Reply(status,"");
            try(InputStream in=response;ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buffer=new byte[1024];int n;
                while((n=in.read(buffer))!=-1){if(out.size()+n>4096)throw new IOException("Response too long");out.write(buffer,0,n);}
                return new Reply(status,new String(out.toByteArray(),StandardCharsets.UTF_8));
            }
        }finally{c.disconnect();}
    }
}
