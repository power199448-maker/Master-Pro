package com.masterpro.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

/** Local-only storage. No client identifiers in file names, no mutable order index. */
final class MagicOrderAudio4325 {
    static final int MAX_DURATION = 2 * 60 * 60 * 1000;
    static final long MAX_BYTES = 128L * 1024 * 1024;
    static final int MAX_RECORDS = 100;
    static boolean valid(String uid,String order){return uid!=null&&!uid.isEmpty()&&order!=null&&!order.isEmpty();}
    private static String hash(String value){try{return MagicPerformance498.hex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
    static File dir(File root,String uid,String order){if(!valid(uid,order))throw new IllegalArgumentException();return new File(new File(root,hash(uid)),hash(order));}
    static boolean savedName(String s){return s!=null&&s.matches("[0-9]{13}-[0-9a-f-]{36}\\.m4a");}
    static File[] list(File root,String uid,String order){File[] fs=dir(root,uid,order).listFiles(f->f.isFile()&&savedName(f.getName())&&f.length()>0);if(fs==null)return new File[0];Arrays.sort(fs,Comparator.comparing(File::getName).reversed());return fs;}
    static File prepare(File root,String uid,String order)throws IOException{File d=dir(root,uid,order);if(!d.isDirectory()&&!d.mkdirs())throw new IOException("storage");if(list(root,uid,order).length>=MAX_RECORDS)throw new IOException("limit");File[] old=d.listFiles(f->f.getName().endsWith(".part"));if(old!=null)for(File f:old)f.delete();File[] orphan=d.listFiles(f->titleName(f.getName())&&!new File(d,f.getName().substring(0,f.getName().length()-6)).isFile());if(orphan!=null)for(File f:orphan)f.delete();return new File(d,System.currentTimeMillis()+"-"+UUID.randomUUID()+".m4a.part");}
    static boolean commit(File temporary){if(temporary==null||!temporary.getName().endsWith(".m4a.part")||temporary.length()==0)return false;String n=temporary.getName().substring(0,temporary.getName().length()-5);return savedName(n)&&temporary.renameTo(new File(temporary.getParentFile(),n));}
    // Human-readable metadata is private; stable opaque audio names and directory keys are unchanged.
    private static final int MAX_TITLE_BYTES=16384;
    private static String clean(String value,String fallback,int limit){
        String v=value==null?"":value.replaceAll("[\\p{Cc}\\p{Cf}\\p{Z}\\s]+"," ").trim();
        if(v.isEmpty())return fallback;
        return v.codePointCount(0,v.length())>limit?v.substring(0,v.offsetByCodePoints(0,limit))+"…":v;
    }
    static String title(String number,String address,long started,ZoneId zone){
        return clean(number,"Заказ без номера",64)+" · "+clean(address,"Адрес не указан",2048)+"\n"+
            Instant.ofEpochMilli(started).atZone(zone).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss",Locale.ROOT));
    }
    private static File titleFile(File audio){return new File(audio.getParentFile(),audio.getName()+".title");}
    private static boolean titleName(String name){return name!=null&&name.endsWith(".title")&&savedName(name.substring(0,name.length()-6));}
    static String storedTitle(File audio){
        if(audio==null||!savedName(audio.getName()))return "";
        File meta=titleFile(audio);long length=meta.length();if(length<=0||length>MAX_TITLE_BYTES)return "";
        try(InputStream in=new FileInputStream(meta)){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1){if(out.size()+n>MAX_TITLE_BYTES)return "";out.write(b,0,n);}String value=new String(out.toByteArray(),StandardCharsets.UTF_8);String[] lines=value.split("\\n",-1);return lines.length==2&&!lines[0].isEmpty()&&lines[1].matches("[0-9]{2}\\.[0-9]{2}\\.[0-9]{4} [0-9]{2}:[0-9]{2}:[0-9]{2}")?value:"";}catch(IOException e){return "";}
    }
    static String displayTitle(File audio,String number,String address,ZoneId zone){String stored=storedTitle(audio);return stored.isEmpty()?title(number,address,date(audio),zone):stored;}
    static boolean commit(File temporary,String title){
        if(temporary==null||!temporary.getName().endsWith(".m4a.part")||temporary.length()==0)return false;
        String n=temporary.getName().substring(0,temporary.getName().length()-5);if(!savedName(n))return false;
        File audio=new File(temporary.getParentFile(),n),meta=titleFile(audio),stage=new File(meta.getPath()+".part");
        byte[] bytes=title==null?new byte[0]:title.getBytes(StandardCharsets.UTF_8);
        if(bytes.length>0&&bytes.length<=MAX_TITLE_BYTES){try(FileOutputStream out=new FileOutputStream(stage)){out.write(bytes);out.getFD().sync();}catch(IOException e){stage.delete();}if(stage.isFile()&&!stage.renameTo(meta))stage.delete();}
        boolean ok=commit(temporary);if(!ok){meta.delete();stage.delete();}return ok;
    }
    static boolean remove(File root,String uid,String order,String name){if(!savedName(name))return false;File audio=new File(dir(root,uid,order),name);if(!audio.isFile())return false;File meta=titleFile(audio);if(meta.exists()&&!meta.delete())return false;return audio.delete();}
    static boolean purge(File root,String uid,String order){File d=dir(root,uid,order);if(!d.exists())return true;File[] fs=d.listFiles();if(fs==null)return false;boolean ok=true;for(File f:fs){if(f.isFile()&&(savedName(f.getName())||titleName(f.getName())||f.getName().endsWith(".m4a.part")||f.getName().endsWith(".m4a.title.part")))ok=f.delete()&&ok;else ok=false;}return d.delete()&&ok;}
    static long date(File file){try{return Long.parseLong(file.getName().substring(0,13));}catch(Exception e){return file.lastModified();}}
    static String time(long ms){long s=Math.max(0,ms)/1000;return String.format(Locale.ROOT,"%02d:%02d:%02d",s/3600,(s/60)%60,s%60);}
}
