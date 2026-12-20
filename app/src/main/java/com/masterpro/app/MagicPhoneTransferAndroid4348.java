package com.masterpro.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import java.io.*;
import java.util.*;
import java.util.function.BooleanSupplier;
import org.json.JSONObject;

/** Android bridge; only the explicitly allowlisted local values can cross devices. */
final class MagicPhoneTransferAndroid4348 {
    private static final java.util.concurrent.atomic.AtomicBoolean BUSY=new java.util.concurrent.atomic.AtomicBoolean();
    static boolean busy(){return BUSY.get();}
    static boolean begin(){return BUSY.compareAndSet(false,true);}
    static void end(){BUSY.set(false);}
    private static SharedPreferences prefs(Context c,String group){return c.getSharedPreferences(group.equals("avito")?"magic_client_connect4327":group.equals("theme")?"magic_design_studio_423":"masterpro",Context.MODE_PRIVATE);}
    private static Map<String,Object> current(Context c,String group){Map<String,Object> m=new LinkedHashMap<>();for(Map.Entry<String,?> e:prefs(c,group).getAll().entrySet())if(MagicPhoneTransfer4348.validPref(group,e.getKey(),e.getValue()))m.put(e.getKey(),e.getValue());return m;}
    static byte[] snapshot(Context c,Set<String> avitoKeys)throws IOException{Map<String,Map<String,Object>> maps=new LinkedHashMap<>();for(String g:MagicPhoneTransfer4348.GROUPS){Map<String,Object> m=current(c,g);if(g.equals("avito"))m.keySet().retainAll(avitoKeys);maps.put(g,m);}return MagicPhoneTransfer4348.encode(maps);}
    private static File audio(Context c,String uid){return new File(MagicOrderRecorder4325.root(c),MagicPersonalStore4331.scope(uid));}
    private static File work(Context c)throws IOException{File f=new File(c.getNoBackupFilesDir(),"phone-transfer4348-"+UUID.randomUUID());MagicPhoneTransfer4348.mkdir(f);return f;}
    static int exportArchive(Context c,Uri uri,String uid,byte[] values,BooleanSupplier allowed)throws IOException{File work=work(c);try{MagicPhoneTransfer4348.check(allowed);try(OutputStream out=c.getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException();return MagicPhoneTransfer4348.write(audio(c,uid),MagicPersonalReminder4331.dir(c,uid),work,uid,values,out,allowed);}}finally{MagicPhoneTransfer4348.wipe(work);}}
    private static boolean personalEmpty(File p)throws IOException{if(!p.exists())return true;if(!p.isDirectory()||!MagicPersonalStore4331.read(p).isEmpty())return false;File[] fs=p.listFiles();if(fs==null)return false;for(File f:fs)if(!(f.getName().equals("entries.dat")&&f.isFile())&&!(f.getName().equals("media")&&MagicPhoneTransfer4348.emptyTree(f)))return false;return true;}
    private static void put(SharedPreferences.Editor e,String k,Object v){if(v instanceof String)e.putString(k,(String)v);else if(v instanceof Boolean)e.putBoolean(k,(Boolean)v);else if(v instanceof Integer)e.putInt(k,(Integer)v);else throw new IllegalArgumentException();}
    private static boolean design(String g){return g.equals("theme")||g.equals("home");}
    private static boolean allowedKey(String g,String k){return g.equals("theme")?MagicPhoneTransfer4348.themeKey(k):g.equals("home")?MagicPhoneTransfer4348.homeKey(k):g.equals("draft")?MagicPhoneTransfer4348.draftKey(k):MagicPhoneTransfer4348.hash(k);}
    private static Map<String,Object> original(Context c,String g,Map<String,Object> incoming){Map<String,Object> m=new LinkedHashMap<>();for(Map.Entry<String,?> e:prefs(c,g).getAll().entrySet())if(design(g)?allowedKey(g,e.getKey()):incoming.containsKey(e.getKey())){Object v=e.getValue();if(v instanceof String||v instanceof Boolean||v instanceof Integer)m.put(e.getKey(),v);}return m;}
    private static void apply(Context c,String g,Map<String,Object> values,Set<String> remove)throws IOException{SharedPreferences.Editor e=prefs(c,g).edit();for(String k:remove)e.remove(k);for(Map.Entry<String,Object> x:values.entrySet())put(e,x.getKey(),x.getValue());MagicPhoneTransfer4348.require(e.commit(),"Не удалось сохранить настройки");}
    static void restoreArchive(Context c,Uri uri,String uid,BooleanSupplier allowed)throws Exception{
        File work=work(c);boolean preserve=false;try{Map<String,Map<String,Object>> maps;try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();maps=MagicPhoneTransfer4348.stage(in,work,uid,allowed);}
            for(Object v:maps.get("draft").values())new JSONObject((String)v);
            synchronized(MagicPersonalStore4331.class){MagicPhoneTransfer4348.check(allowed);File a=audio(c,uid),p=MagicPersonalReminder4331.dir(c,uid);File sa=new File(work,"audio"),sp=new File(work,"personal"),ba=new File(work,"old-audio"),bp=new File(work,"old-personal");boolean doA=sa.exists(),doP=sp.exists();
                MagicPhoneTransfer4348.require(!doA||MagicPhoneTransfer4348.emptyTree(a),"На телефоне уже есть аудиозаписи. Перенос не будет их заменять.");MagicPhoneTransfer4348.require(!doP||personalEmpty(p),"Личное пространство уже содержит данные. Перенос не будет их заменять.");
                Map<String,Map<String,Object>> originals=new LinkedHashMap<>();for(String g:MagicPhoneTransfer4348.GROUPS){Map<String,Object> m=original(c,g,maps.get(g));originals.put(g,m);if(!design(g))MagicPhoneTransfer4348.noConflicts(m,maps.get(g));}
                boolean movedA=false,movedP=false,oldA=false,oldP=false;List<String> touched=new ArrayList<>();try{
                    if(doA){if(a.exists()){MagicPhoneTransfer4348.move(a,ba);oldA=true;}MagicPhoneTransfer4348.move(sa,a);movedA=true;}
                    MagicPhoneTransfer4348.check(allowed);if(doP){if(p.exists()){MagicPhoneTransfer4348.move(p,bp);oldP=true;}MagicPhoneTransfer4348.move(sp,p);movedP=true;}
                    for(String g:MagicPhoneTransfer4348.GROUPS){MagicPhoneTransfer4348.check(allowed);touched.add(g);apply(c,g,maps.get(g),design(g)?originals.get(g).keySet():Collections.emptySet());}
                    MagicPhoneTransfer4348.check(allowed);
                }catch(Exception failure){boolean rollback=true;Collections.reverse(touched);for(String g:touched)try{apply(c,g,originals.get(g),maps.get(g).keySet());}catch(Exception e){rollback=false;}
                    try{if(movedP)MagicPhoneTransfer4348.move(p,sp);if(oldP)MagicPhoneTransfer4348.move(bp,p);}catch(Exception e){rollback=false;}
                    try{if(movedA)MagicPhoneTransfer4348.move(a,sa);if(oldA)MagicPhoneTransfer4348.move(ba,a);}catch(Exception e){rollback=false;}
                    if(!rollback){preserve=true;throw new MagicPhoneTransfer4348.TransferException("Не удалось завершить откат. Не удаляйте приложение; исходный архив сохранён у вас.");}throw failure;}
            }MagicPersonalReminder4331.resume(c,uid);
        }finally{if(!preserve)MagicPhoneTransfer4348.wipe(work);}
    }
}
