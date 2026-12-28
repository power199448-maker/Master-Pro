package com.masterpro.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import androidx.core.content.FileProvider;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** APK distribution: server-authorized immutable chunks, atomic publication pointer. */
final class MagicUpdate416 {
    static final int PICK=8160, PERMISSION=8161;
    static final int CHUNK=600000, MAX=64*1024*1024;
    static final String POINTER="current", COLLECTION="appUpdate416", FILES="appUpdateFiles416", VERSIONS="appUpdateVersions416";
    final Activity a; final FirebaseFirestore db;
    interface Progress {void set(int percent); default void stage(int index,long done,long total){} }
    MagicUpdate416(Activity a,FirebaseFirestore db){this.a=a;this.db=db;}
    DocumentReference pointer(){return db.collection(COLLECTION).document(POINTER);}
    DocumentReference testPointer(){return db.collection(COLLECTION).document("test");}
    DocumentReference lock(){return db.collection(COLLECTION).document("maintenance");}
    // Serialize new owner clients. Old clients must not publish concurrently.
    private String lease;
    private long renewedAt;
    void acquire(String uid)throws Exception{guard(uid);String token=UUID.randomUUID().toString();waitFor(db.runTransaction(tx->{DocumentSnapshot d=tx.get(lock());Long expires=d.getLong("expires");long now=System.currentTimeMillis();if(expires!=null&&expires>now)throw new FirebaseFirestoreException("Другая операция обновления ещё выполняется",FirebaseFirestoreException.Code.ABORTED);Map<String,Object> m=new HashMap<>();m.put("token",token);m.put("expires",now+600000L);tx.set(lock(),m);return null;}));lease=token;renewedAt=android.os.SystemClock.elapsedRealtime();}
    void renew(String uid)throws Exception{guard(uid);if(lease!=null&&android.os.SystemClock.elapsedRealtime()-renewedAt<60000)return;String token=lease;waitFor(db.runTransaction(tx->{DocumentSnapshot d=tx.get(lock());if(token==null||!token.equals(d.getString("token")))throw new FirebaseFirestoreException("Операция обновления прервана",FirebaseFirestoreException.Code.ABORTED);tx.update(lock(),"expires",System.currentTimeMillis()+600000L);return null;}));renewedAt=android.os.SystemClock.elapsedRealtime();}
    void unlock(){String token=lease;lease=null;if(token==null)return;try{waitFor(db.runTransaction(tx->{if(token.equals(tx.get(lock()).getString("token")))tx.delete(lock());return null;}));}catch(Exception ignored){}}
    Meta test()throws Exception{return Meta.read(waitFor(testPointer().get(Source.SERVER)));}
    static boolean same(Meta m,String id){return m!=null&&m.id.equals(id);}
    // Metadata only; never read APK bytes for a routine inventory.
    List<Meta> inventory()throws Exception{List<Meta> out=new ArrayList<>();for(DocumentSnapshot d:waitFor(db.collection(FILES).get(Source.SERVER)).getDocuments()){Meta m=Meta.read(d);if(m==null||!m.id.equals(d.getId()))throw new IOException("Некорректный каталог обновлений");out.add(m);}return out;}
    int sweep(String uid)throws Exception{acquire(uid);try{return sweepLocked(uid);}finally{unlock();}}
    int sweepLocked(String uid)throws Exception{int removed=0;for(Meta m:inventory()){renew(uid);if(!same(current(),m.id)&&!same(test(),m.id)){erase(uid,m.id);removed++;}}return removed;}
    void promote(String uid)throws Exception{acquire(uid);try{renew(uid);waitFor(db.runTransaction(tx->{DocumentSnapshot t=tx.get(testPointer()),c=tx.get(pointer());if(!t.exists()||c.exists())throw new FirebaseFirestoreException("Тестовая публикация изменилась",FirebaseFirestoreException.Code.ABORTED);tx.set(pointer(),t.getData());tx.delete(testPointer());return null;}));try{sweepLocked(uid);}catch(Exception ignored){}}finally{unlock();}}

    DocumentReference release(String id){return db.collection(FILES).document(id);}
    static <T> T waitFor(com.google.android.gms.tasks.Task<T> task)throws Exception{return Tasks.await(task,45,TimeUnit.SECONDS);}
    void guard(String uid)throws IOException{if(FirebaseAuth.getInstance().getCurrentUser()==null||!uid.equals(FirebaseAuth.getInstance().getCurrentUser().getUid()))throw new IOException("Учётная запись изменилась");}
    File directory()throws IOException{File d=new File(a.getCacheDir(),"mpupdates416");if(!d.isDirectory()&&!d.mkdirs())throw new IOException("Не удалось создать каталог обновлений");return d;}
    void space(long n)throws IOException{if(directory().getUsableSpace()<n+16L*1024*1024)throw new IOException("Недостаточно свободного места");}
    static long code(PackageInfo p){return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
    PackageInfo installed()throws Exception{return a.getPackageManager().getPackageInfo(a.getPackageName(),flags());}
    long installedCode(){try{return code(installed());}catch(Exception e){return Long.MAX_VALUE;}}
    static int flags(){return Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;}
    static Set<String> signers(PackageInfo p)throws Exception{Signature[] ss=Build.VERSION.SDK_INT>=28?(p.signingInfo==null?null:p.signingInfo.getApkContentsSigners()):p.signatures;if(ss==null||ss.length==0)throw new IOException("Не удалось проверить подпись APK");Set<String> out=new HashSet<>();for(Signature s:ss)out.add(hex(MessageDigest.getInstance("SHA-256").digest(s.toByteArray())));return out;}
    PackageInfo verify(File f)throws Exception{return verify(f,false);}
    private PackageInfo verify(File f,boolean allowEqual)throws Exception{PackageInfo p=a.getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(),flags());PackageInfo own=installed();if(p==null||!a.getPackageName().equals(p.packageName)||p.applicationInfo==null)throw new IOException("Выбран не APK Мастер PRO");if(!signers(p).equals(signers(own)))throw new IOException("Подпись APK не совпадает с установленным приложением");if(code(p)<code(own)||(!allowEqual&&code(p)==code(own)))throw new IOException(MagicRollback4394.blocked(code(p),code(own)));if(p.applicationInfo.minSdkVersion>Build.VERSION.SDK_INT)throw new IOException("APK несовместим с этой версией Android");if(p.versionName==null||p.versionName.length()>80||code(p)>2147483647L)throw new IOException("Некорректная версия APK");return p;}
    static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();}
    static String hash(File f)throws Exception{MessageDigest d=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)d.update(b,0,n);}return hex(d.digest());}
    static final class Meta {
        final String id,version,sha,notes;final long code,size;final int count;final boolean required;
        Meta(String id,String version,long code,long size,int count,String sha,String notes,boolean required)throws IOException{this.id=id;this.version=version;this.code=code;this.size=size;this.count=count;this.sha=sha;this.notes=notes;this.required=required;if(id==null||!id.matches("[a-f0-9-]{36}")||version==null||version.isEmpty()||version.length()>80||code<=0||code>2147483647L||size<=0||size>MAX||count!=(size+CHUNK-1)/CHUNK||sha==null||!sha.matches("[a-f0-9]{64}")||notes==null||notes.length()>2000)throw new IOException("Некорректные данные обновления");}
        static Meta read(DocumentSnapshot d)throws IOException{if(!d.exists())return null;Long c=d.getLong("code"),s=d.getLong("size"),n=d.getLong("count");if(c==null||s==null||n==null||n<1||n>112)throw new IOException("Некорректные данные обновления");return new Meta(d.getString("id"),d.getString("version"),c,s,n.intValue(),d.getString("sha"),d.getString("notes"),Boolean.TRUE.equals(d.getBoolean("required")));}
        Map<String,Object> data(){Map<String,Object> m=new HashMap<>();m.put("id",id);m.put("version",version);m.put("code",code);m.put("size",size);m.put("count",count);m.put("sha",sha);m.put("notes",notes);m.put("required",required);return m;}
    }
    File copy(Uri uri,Progress progress)throws Exception{
        space((long)UpdateArchive4161.MAX_INPUT+MAX);
        try(InputStream in=a.getContentResolver().openInputStream(uri)){
            if(in==null)throw new IOException("Не удалось открыть APK или ZIP");
            return UpdateArchive4161.prepare(in,directory(),index->progress.stage(index,0,0));
        }
    }
    Meta current()throws Exception{return Meta.read(waitFor(pointer().get(Source.SERVER)));}
    void publish(String uid,File f,String notes,boolean mandatory,boolean testing,Progress progress)throws Exception{
        acquire(uid);try{publishLocked(uid,f,notes,mandatory,testing,progress);}finally{unlock();}
    }
    void publishLocked(String uid,File f,String notes,boolean mandatory,boolean testing,Progress progress)throws Exception{
        guard(uid);progress.stage(0,0,0);PackageInfo p=verify(f);long size=f.length();Meta m=new Meta(UUID.randomUUID().toString(),p.versionName,code(p),size,(int)((size+CHUNK-1)/CHUNK),hash(f),notes,mandatory);
        Meta before=current(), trial=test();long publishedFloor=Math.max(before==null?0:before.code,trial==null?0:trial.code);if(publishedFloor>=m.code)throw new IOException(MagicRollback4394.blocked(m.code,publishedFloor));
        DocumentReference r=release(m.id);boolean committed=false;boolean publishing=false;
        try{progress.stage(1,0,size);waitFor(r.set(m.data()));try(DataInputStream in=new DataInputStream(new FileInputStream(f))){for(int i=0;i<m.count;i++){renew(uid);byte[] b=new byte[(int)Math.min(CHUNK,m.size-(long)i*CHUNK)];in.readFully(b);Map<String,Object> part=new HashMap<>();part.put("bytes",Blob.fromBytes(b));part.put("index",i);waitFor(r.collection("parts").document(String.valueOf(i)).set(part));progress.stage(1,Math.min(size,(long)(i+1)*CHUNK),size);}}
            renew(uid);progress.stage(2,0,0);publishing=true;waitFor(db.runTransaction(tx->{DocumentSnapshot cur=tx.get(pointer()),trialDoc=tx.get(testPointer());Long c=cur.getLong("code"),tc=trialDoc.getLong("code");if((c!=null&&c>=m.code)||(tc!=null&&tc>=m.code))throw new FirebaseFirestoreException("Более новая версия уже опубликована",FirebaseFirestoreException.Code.ABORTED);if(testing){tx.set(testPointer(),m.data());if(cur.exists())tx.delete(pointer());}else{tx.set(pointer(),m.data());if(trialDoc.exists())tx.delete(testPointer());}return null;}));committed=true;progress.stage(3,0,0);try{sweepLocked(uid);}catch(Exception ignored){}
        }finally{if(!committed&&!publishing){/* On ambiguous commit, never delete a possibly published file. */try{Meta cur=current();if(!same(cur,m.id)&&!same(test(),m.id))erase(uid,m.id);}catch(Exception ignored){}}}
    }
    void erase(String uid,String id)throws Exception{guard(uid);if(id==null||!id.matches("[a-f0-9-]{36}"))return;Meta cur=current();if(same(cur,id)||same(test(),id))return;DocumentReference r=release(id);QuerySnapshot parts=waitFor(r.collection("parts").get(Source.SERVER));WriteBatch b=db.batch();for(DocumentSnapshot d:parts.getDocuments())b.delete(d.getReference());b.delete(r);waitFor(b.commit());}
    void withdraw(String uid,Meta m)throws Exception{acquire(uid);try{renew(uid);waitFor(db.runTransaction(tx->{DocumentSnapshot d=tx.get(pointer()),t=tx.get(testPointer());if(m.id.equals(d.getString("id")))tx.delete(pointer());else if(m.id.equals(t.getString("id")))tx.delete(testPointer());else throw new FirebaseFirestoreException("Публикация изменилась",FirebaseFirestoreException.Code.ABORTED);return null;}));try{sweepLocked(uid);}catch(Exception ignored){}}finally{unlock();}}
    File download(String uid,Meta m,Progress progress)throws Exception{guard(uid);File dir=directory();String prefix="resume-"+hex(MessageDigest.getInstance("SHA-256").digest(uid.getBytes(java.nio.charset.StandardCharsets.UTF_8))).substring(0,24)+"-";File f=new File(dir,prefix+m.id+"-"+m.sha+".partial.apk");File[] old=dir.listFiles();if(old!=null)for(File x:old)if(x.getName().startsWith(prefix)&&!x.equals(f))x.delete();long length=f.length();if(length>m.size){f.delete();length=0;}long start=length==m.size?m.count:length/CHUNK;space(m.size-length+CHUNK);try(RandomAccessFile out=new RandomAccessFile(f,"rw")){long offset=Math.min(m.size,start*CHUNK);out.setLength(offset);out.seek(offset);progress.stage(0,offset,m.size);for(int i=(int)start;i<m.count;i++){guard(uid);DocumentSnapshot d=waitFor(release(m.id).collection("parts").document(String.valueOf(i)).get(Source.SERVER));Blob blob=d.getBlob("bytes");if(blob==null)throw new IOException("Часть обновления недоступна");byte[] bytes=blob.toBytes();if(bytes.length!=Math.min(CHUNK,m.size-(long)i*CHUNK))throw new IOException("Повреждена часть APK");out.write(bytes);progress.stage(0,Math.min(m.size,(long)(i+1)*CHUNK),m.size);}}
        progress.stage(1,0,0);if(f.length()!=m.size||!hash(f).equals(m.sha)){f.delete();throw new IOException("Контрольная сумма APK не совпадает; повторите загрузку");}PackageInfo p=verify(f);if(code(p)!=m.code||!p.versionName.equals(m.version)){f.delete();throw new IOException("Версия APK не совпадает");}Meta cur=current();if(!same(cur,m.id)){try{if(!same(test(),m.id))throw new IOException("Обновление снято или заменено");}catch(Exception e){f.delete();throw e;}}guard(uid);progress.stage(2,0,0);File ready=File.createTempFile("update-",".apk",dir);if(!ready.delete()||!f.renameTo(ready))throw new IOException("Не удалось подготовить APK");progress.stage(3,0,0);return ready;}
    // Share only the public release already installed by the owner. No new cloud writes.
    File shareInstalled(String uid,Progress progress)throws Exception{
        guard(uid);Meta m=current();PackageInfo own=installed();
        if(m==null)throw new IOException("Нет опубликованной версии для команды. Тестовую версию сначала откройте мастерам.");
        if(m.code!=code(own)||!m.version.equals(own.versionName))throw new IOException("Сначала установите опубликованное обновление. Отправляется только проверенная установленная версия.");
        File dir=directory();space(m.size*2+65536);File apk=new File(a.getApplicationInfo().sourceDir);File downloaded=null,zip=null;boolean ok=false;
        try{
            if(apk.length()!=m.size||!hash(apk).equals(m.sha)){
                downloaded=File.createTempFile("share-apk-",".apk",dir);apk=downloaded;
                try(OutputStream out=new BufferedOutputStream(new FileOutputStream(apk))){for(int i=0;i<m.count;i++){guard(uid);DocumentSnapshot d=waitFor(release(m.id).collection("parts").document(String.valueOf(i)).get(Source.SERVER));Blob b=d.getBlob("bytes");if(b==null)throw new IOException("Часть APK недоступна");byte[] bytes=b.toBytes();if(bytes.length!=Math.min(CHUNK,m.size-(long)i*CHUNK))throw new IOException("Повреждена часть APK");out.write(bytes);progress.set((i+1)*80/m.count);}}
            }
            if(apk.length()!=m.size||!hash(apk).equals(m.sha))throw new IOException("Контрольная сумма APK не совпадает");
            PackageInfo p=verify(apk,true);if(code(p)!=m.code||!m.version.equals(p.versionName))throw new IOException("Версия APK не совпадает");
            String version=m.version.replaceAll("[^A-Za-z0-9._-]","_");
            File shareDir=new File(dir,"share-"+UUID.randomUUID());if(!shareDir.mkdir())throw new IOException("Не удалось создать каталог отправки");
            zip=new File(shareDir,"Master-PRO-"+version+".zip");
            // Do not remove recent files while an external messenger may still be reading them.
            File[] old=dir.listFiles();if(old!=null)for(File x:old)if(x.isDirectory()&&x.getName().startsWith("share-")&&!x.equals(shareDir)&&System.currentTimeMillis()-x.lastModified()>86400000L){File[] children=x.listFiles();if(children!=null)for(File child:children)if(child.isFile())child.delete();x.delete();}
            progress.set(85);MagicAppShare.write(apk,zip,"Master-PRO-"+version+".apk",m.sha);
            guard(uid);if(!same(current(),m.id))throw new IOException("Публикация изменилась. Повторите отправку.");
            progress.set(100);ok=true;return zip;
        }finally{if(downloaded!=null)downloaded.delete();if(!ok&&zip!=null){zip.delete();zip.getParentFile().delete();}}
    }
    void install(File f)throws Exception{verify(f);Uri uri=FileProvider.getUriForFile(a,a.getPackageName()+".attachments413",f);Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(uri,"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(i);}
    com.google.android.gms.tasks.Task<Void> report(String uid){try{Map<String,Object> m=new HashMap<>();PackageInfo p=installed();m.put("version",p.versionName);m.put("code",code(p));m.put("at",FieldValue.serverTimestamp());return db.collection(VERSIONS).document(uid).set(m);}catch(Exception e){return Tasks.forException(e);}}
}
