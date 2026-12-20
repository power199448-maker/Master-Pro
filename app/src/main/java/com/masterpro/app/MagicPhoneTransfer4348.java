package com.masterpro.app;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.util.function.BooleanSupplier;

/** Explicit local-only archive. No auth, database, cache or queue is accepted. */
final class MagicPhoneTransfer4348 {
    static final long LIMIT=2L*1024*1024*1024, PREF_LIMIT=16L*1024*1024, PERSONAL_LIMIT=300L*1024*1024;
    static final int MAX_ENTRIES=20000;
    static final String MARK="masterpro-phone-transfer-v1";
    static final class TransferException extends IOException {TransferException(String message){super(message);}}
    static void require(boolean b,String message)throws IOException{if(!b)throw new TransferException(message);}
    static boolean hash(String n){return n!=null&&n.matches("[0-9a-f]{64}");}
    static boolean audioPath(String n){if(n==null)return false;String[] parts=n.split("/",-1);if(parts.length!=3||!parts[0].equals("audio")||!hash(parts[1]))return false;String f=parts[2];return MagicOrderAudio4325.savedName(f)||f.endsWith(".title")&&MagicOrderAudio4325.savedName(f.substring(0,f.length()-6));}
    static long entryLimit(String n){if(n.equals("account.txt"))return 128;if(n.equals("prefs.bin"))return PREF_LIMIT;if(n.equals("personal.zip"))return PERSONAL_LIMIT;if(audioPath(n))return n.endsWith(".title")?16384:MagicOrderAudio4325.MAX_BYTES;return -1;}
    static boolean draftKey(String k){return "draft34".equals(k)||k.matches("finishDraft4336_[0-9a-f]{64}");}
    static boolean themeKey(String k){return Arrays.asList("theme","accent","density","font","background","filled","haptic","motion","corners","customAccent4317","night","day","card.phone","card.income","card.closed","card.works","card.source","card.actions").contains(k)||Arrays.asList("Новый","Согласован","В работе","Ожидает запчасти","Готов к выдаче","Выполнен","Отменён","Отказ от ремонта").stream().anyMatch(s->k.equals("status."+s));}
    static boolean homeKey(String k){return k.equals("theme26")||k.matches("home26_[1256]");}
    static boolean validPref(String group,String key,Object v){
        if(v==null||key==null||key.length()>160)return false;
        switch(group){
            case "draft":return draftKey(key)&&v instanceof String&&((String)v).length()<=1024*1024;
            case "avito":return hash(key)&&v instanceof String&&MagicClientConnect4327.parse((String)v)!=null;
            case "home":return homeKey(key)&&(key.equals("theme26")?themeValue(v):v instanceof Boolean);
            case "theme":if(!themeKey(key))return false;if(key.equals("theme"))return themeValue(v);if(key.startsWith("card.")||Arrays.asList("filled","haptic","motion","customAccent4317").contains(key))return v instanceof Boolean;if(!(v instanceof Integer))return false;int x=(Integer)v;return key.equals("night")||key.equals("day")?x>=0&&x<1440:key.startsWith("status.")?x>=-1&&x<=5:key.equals("accent")?x>=0&&x<=5:key.equals("background")?x>=0&&x<=3:x>=0&&x<=2;
            default:return false;
        }
    }
    private static boolean themeValue(Object v){return v instanceof String&&Arrays.asList("Системная","По расписанию","Светлая","Тёмная","Magic Blue Pro","Magic Graphite","AMOLED").contains(v);}
    static final String[] GROUPS={"draft","avito","home","theme"};
    static byte[] encode(Map<String,Map<String,Object>> maps)throws IOException{
        ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(b);d.writeInt(0x4d505438);for(String g:GROUPS){Map<String,Object> m=maps.getOrDefault(g,Collections.emptyMap());require(m.size()<=10000,"Слишком много записей");d.writeInt(m.size());for(Map.Entry<String,Object> e:m.entrySet()){require(validPref(g,e.getKey(),e.getValue()),"Недопустимые настройки");d.writeUTF(e.getKey());Object v=e.getValue();if(v instanceof String){byte[] s=((String)v).getBytes(StandardCharsets.UTF_8);d.writeByte(1);d.writeInt(s.length);d.write(s);}else if(v instanceof Boolean){d.writeByte(2);d.writeBoolean((Boolean)v);}else{d.writeByte(3);d.writeInt((Integer)v);}require(b.size()<=PREF_LIMIT,"Слишком большой объём настроек");}}d.flush();return b.toByteArray();
    }
    static Map<String,Map<String,Object>> decode(byte[] bytes)throws IOException{require(bytes.length<=PREF_LIMIT,"Настройки слишком велики");DataInputStream d=new DataInputStream(new ByteArrayInputStream(bytes));require(d.readInt()==0x4d505438,"Неизвестный формат настроек");Map<String,Map<String,Object>> out=new LinkedHashMap<>();for(String g:GROUPS){int count=d.readInt();require(count>=0&&count<=10000,"Недопустимое число записей");Map<String,Object> m=new LinkedHashMap<>();out.put(g,m);for(int i=0;i<count;i++){String k=d.readUTF();int type=d.readUnsignedByte();Object v;if(type==1){int n=d.readInt();require(n>=0&&n<=4*1024*1024&&n<=d.available(),"Некорректная строка");byte[] s=new byte[n];d.readFully(s);v=new String(s,StandardCharsets.UTF_8);}else if(type==2)v=d.readBoolean();else if(type==3)v=d.readInt();else throw new IOException("Invalid type");require(validPref(g,k,v)&&!m.containsKey(k),"Недопустимые или повторяющиеся настройки");m.put(k,v);}}require(d.read()==-1,"Лишние данные настроек");return out;}
    static void check(BooleanSupplier allowed)throws IOException{require(allowed.getAsBoolean()&&!Thread.currentThread().isInterrupted(),"Перенос отменён: аккаунт недоступен");}
    private static long copy(InputStream in,OutputStream out,long max,BooleanSupplier allowed,CRC32 crc)throws IOException{byte[] b=new byte[65536];long total=0;int n;while((n=in.read(b))!=-1){check(allowed);require(n<=max-total,"Превышен размер архива или файла");out.write(b,0,n);if(crc!=null)crc.update(b,0,n);total+=n;}return total;}
    static void mkdir(File d)throws IOException{require(d.isDirectory()||d.mkdirs(),"Нет доступа к локальному хранилищу");}
    static void wipe(File f){File[] files=f.listFiles();if(files!=null)for(File x:files)wipe(x);f.delete();}
    static boolean emptyTree(File f){if(!f.exists())return true;if(!f.isDirectory())return false;File[] fs=f.listFiles();if(fs==null)return false;for(File x:fs)if(!emptyTree(x))return false;return true;}
    private static byte[] account(String uid){return (MARK+"\n"+MagicPersonalStore4331.scope(uid)).getBytes(StandardCharsets.UTF_8);}
    private static void bytes(ZipOutputStream z,String n,byte[] value)throws IOException{z.putNextEntry(new ZipEntry(n));z.write(value);z.closeEntry();}
    static int write(File audio,File personal,File work,String uid,byte[] prefs,OutputStream output,BooleanSupplier allowed)throws IOException{
        decode(prefs);check(allowed);File pzip=new File(work,"personal.zip");boolean hasPersonal; synchronized(MagicPersonalStore4331.class){hasPersonal=!MagicPersonalStore4331.read(personal).isEmpty();if(hasPersonal){try(OutputStream p=new FileOutputStream(pzip)){MagicPersonalStore4331.export(personal,p);}}}
        long total=prefs.length+account(uid).length+(hasPersonal?pzip.length():0);int count=2+(hasPersonal?1:0);require(total<=LIMIT&&(!hasPersonal||pzip.length()<=PERSONAL_LIMIT),"Слишком большой архив");
        try(ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(output))){z.setLevel(1);bytes(z,"account.txt",account(uid));bytes(z,"prefs.bin",prefs);if(hasPersonal){z.putNextEntry(new ZipEntry("personal.zip"));try(InputStream in=new FileInputStream(pzip)){copy(in,z,PERSONAL_LIMIT,allowed,null);}z.closeEntry();}
            File[] dirs=audio.listFiles();if(dirs!=null)for(File dir:dirs){if(!dir.isDirectory()||!hash(dir.getName()))continue;File[] fs=dir.listFiles();require(fs!=null,"Не удалось прочитать записи");for(File f:fs){String n="audio/"+dir.getName()+"/"+f.getName();if(!audioPath(n)||!f.isFile()||f.length()==0)continue;if(n.endsWith(".title")&&!new File(dir,f.getName().substring(0,f.getName().length()-6)).isFile())continue;check(allowed);require(++count<=MAX_ENTRIES,"Слишком много файлов");z.putNextEntry(new ZipEntry(n));try(InputStream in=new FileInputStream(f)){long copied=copy(in,z,Math.min(entryLimit(n),LIMIT-total),allowed,null);require(copied>0&&copied==f.length(),"Запись изменилась во время копирования");total+=copied;}z.closeEntry();}}
            check(allowed);z.finish();}finally{pzip.delete();}return count;
    }
    static Map<String,Map<String,Object>> stage(InputStream input,File work,String uid,BooleanSupplier allowed)throws IOException{
        File raw=new File(work,"incoming.zip");try(OutputStream out=new FileOutputStream(raw)){copy(input,out,LIMIT+4*1024*1024,allowed,null);}Set<String> seen=new HashSet<>();long total=0;
        try(ZipFile zip=new ZipFile(raw)){require(zip.size()>=2&&zip.size()<=MAX_ENTRIES,"Некорректное число файлов");Enumeration<? extends ZipEntry> es=zip.entries();while(es.hasMoreElements()){check(allowed);ZipEntry e=es.nextElement();String n=e.getName();long limit=entryLimit(n);require(limit>=0&&!e.isDirectory()&&seen.add(n)&&e.getSize()>=0&&e.getSize()<=limit&&e.getSize()<=LIMIT-total,"Недопустимый файл в архиве");File f=new File(work,n);mkdir(f.getParentFile());CRC32 crc=new CRC32();long size;try(InputStream in=zip.getInputStream(e);OutputStream out=new FileOutputStream(f)){size=copy(in,out,Math.min(limit,LIMIT-total),allowed,crc);}require(size==e.getSize()&&crc.getValue()==e.getCrc()&&(!audioPath(n)||size>0),"Архив повреждён");total+=size;}}
        require(seen.contains("account.txt")&&seen.contains("prefs.bin"),"Это не архив переноса Мастер PRO");require(Arrays.equals(account(uid),Files.readAllBytes(new File(work,"account.txt").toPath())),"Архив другого аккаунта владельца");for(String n:seen)if(n.endsWith(".title"))require(seen.contains(n.substring(0,n.length()-6)),"Отсутствует аудиозапись");
        Map<String,Map<String,Object>> m=decode(Files.readAllBytes(new File(work,"prefs.bin").toPath()));if(seen.contains("personal.zip")){try(InputStream in=new FileInputStream(new File(work,"personal.zip"))){MagicPersonalStore4331.restore(new File(work,"personal"),in);}}raw.delete();return m;
    }
    static void noConflicts(Map<String,Object> old,Map<String,Object> incoming)throws IOException{for(Map.Entry<String,Object> e:incoming.entrySet())require(!old.containsKey(e.getKey())||Objects.equals(old.get(e.getKey()),e.getValue()),"На новом телефоне уже есть отличающиеся черновики или привязки. Сначала сохраните их.");}
    static void move(File from,File to)throws IOException{mkdir(to.getParentFile());Files.move(from.toPath(),to.toPath(),StandardCopyOption.ATOMIC_MOVE);}
}
