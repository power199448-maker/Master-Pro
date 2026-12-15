package com.masterpro.app;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
public final class OrderAudioTitle4326Test {
 static int n;static void check(boolean x){n++;if(!x)throw new AssertionError("check "+n);}
 public static void main(String[] args)throws Exception{
  File root=Files.createTempDirectory("audio-title-test").toFile();
  try{
   long at=Instant.parse("2026-12-15T18:32:47Z").toEpochMilli();ZoneId zone=ZoneId.of("Europe/Moscow");
   String t=MagicOrderAudio4325.title("№ 0312","Ленина 2а–22",at,zone);
   check(t.equals("№ 0312 · Ленина 2а–22\n15.12.2026 21:32:47"));
   check(MagicOrderAudio4325.title("№ 0312"," ",at,zone).contains("Адрес не указан"));
   check(MagicOrderAudio4325.title(null,null,at,zone).startsWith("Заказ без номера"));
   check(MagicOrderAudio4325.title("№ 0312","ул.\n Ленина\t 22",at,zone).equals("№ 0312 · ул. Ленина 22\n15.12.2026 21:32:47"));
   check(MagicOrderAudio4325.title("№ 1","/../🚀".repeat(3000),at,zone).length()<5000);
   check(MagicOrderAudio4325.title("№ 0312","Ленина",at,ZoneId.of("UTC")).endsWith("18:32:47"));
   File temp=MagicOrderAudio4325.prepare(root,"owner","order");check(!MagicOrderAudio4325.commit(temp,t));
   Files.write(temp.toPath(),new byte[]{1,2,3});check(MagicOrderAudio4325.commit(temp,t));
   File audio=MagicOrderAudio4325.list(root,"owner","order")[0];File meta=new File(audio.getPath()+".title");
   check(meta.isFile());check(MagicOrderAudio4325.storedTitle(audio).equals(t));check(!audio.getName().contains("Ленина"));
   check(MagicOrderAudio4325.displayTitle(audio,"№ 9999","Новый адрес",ZoneId.of("UTC")).equals(t));
   check(Arrays.equals(Files.readAllBytes(audio.toPath()),new byte[]{1,2,3}));
   check(MagicOrderAudio4325.list(root,"other","order").length==0);check(MagicOrderAudio4325.list(root,"owner","other").length==0);
   check(!MagicOrderAudio4325.remove(root,"other","order",audio.getName()));check(meta.exists());
   File old=MagicOrderAudio4325.prepare(root,"owner","order");Files.write(old.toPath(),new byte[]{4});check(MagicOrderAudio4325.commit(old));
   File legacy=new File(old.getParentFile(),old.getName().replace(".part",""));check(MagicOrderAudio4325.storedTitle(legacy).isEmpty());check(MagicOrderAudio4325.displayTitle(legacy,"№ 0312","Текущий адрес",zone).startsWith("№ 0312 · Текущий адрес\n"));
   check(MagicOrderAudio4325.list(root,"owner","order").length==2);
   check(MagicOrderAudio4325.remove(root,"owner","order",audio.getName()));check(!meta.exists());check(!audio.exists());check(legacy.exists());
   File orphan=new File(legacy.getParentFile(),audio.getName()+".title");Files.writeString(orphan.toPath(),t);File next=MagicOrderAudio4325.prepare(root,"owner","order");check(!orphan.exists());Files.write(next.toPath(),new byte[]{5});check(MagicOrderAudio4325.commit(next,t));
   File latest=new File(next.getParentFile(),next.getName().replace(".part",""));File latestMeta=new File(latest.getPath()+".title");Files.writeString(latestMeta.toPath(),"broken");check(MagicOrderAudio4325.storedTitle(latest).isEmpty());check(MagicOrderAudio4325.displayTitle(latest,"№ 0312","Текущий адрес",zone).startsWith("№ 0312 · Текущий адрес"));
   check(MagicOrderAudio4325.purge(root,"owner","order"));check(!latestMeta.exists());check(!legacy.exists());
  }finally{try(var paths=Files.walk(root.toPath())){for(Path p:paths.sorted(Comparator.reverseOrder()).toArray(Path[]::new))Files.deleteIfExists(p);}}
  System.out.println("Order audio title: "+n+" checks passed");
 }
}
