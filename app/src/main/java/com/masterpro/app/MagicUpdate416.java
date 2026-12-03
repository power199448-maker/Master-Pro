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
    interface Progress {void set(int percent);}
    MagicUpdate416(Activity a,FirebaseFirestore db){this.a=a;this.db=db;}
    DocumentReference pointer(){return db.collection(COLLECTION).document(POINTER);}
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
    PackageInfo verify(File f)throws Exception{PackageInfo p=a.getPackageManager().getPackageArchiveInfo(f.getAbsolutePath(),flags());PackageInfo own=installed();if(p==null||!a.getPackageName().equals(p.packageName)||p.applicationInfo==null)throw new IOException("Выбран не APK Мастер PRO");if(code(p)<=code(own))throw new IOException("Требуется более новая версия APK");if(!signers(p).equals(signers(own)))throw new IOException("Подпись APK не совпадает с установленным приложением");if(p.applicationInfo.minSdkVersion>Build.VERSION.SDK_INT)throw new IOException("APK несовместим с этой версией Android");if(p.versionName==null||p.versionName.length()>80||code(p)>2147483647L)throw new IOException("Некорректная версия APK");return p;}
    static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();}
    static String hash(File f)throws Exception{MessageDigest d=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)d.update(b,0,n);}return hex(d.digest());}
    static final class Meta {
        final String id,version,sha,notes;final long code,size;final int count;final boolean required;
        Meta(String id,String version,long code,long size,int count,String sha,String notes,boolean required)throws IOException{this.id=id;this.version=version;this.code=code;this.size=size;this.count=count;this.sha=sha;this.notes=notes;this.required=required;if(id==null||!id.matches("[a-f0-9-]{36}")||version==null||version.isEmpty()||version.length()>80||code<=0||code>2147483647L||size<=0||size>MAX||count!=(size+CHUNK-1)/CHUNK||sha==null||!sha.matches("[a-f0-9]{64}")||notes==null||notes.length()>2000)throw new IOException("Некорректные данные обновления");}
        static Meta read(DocumentSnapshot d)throws IOException{if(!d.exists())return null;Long c=d.getLong("code"),s=d.getLong("size"),n=d.getLong("count");if(c==null||s==null||n==null||n<1||n>112)throw new IOException("Некорректные данные обновления");return new Meta(d.getString("id"),d.getString("version"),c,s,n.intValue(),d.getString("sha"),d.getString("notes"),Boolean.TRUE.equals(d.getBoolean("required")));}
        Map<String,Object> data(){Map<String,Object> m=new HashMap<>();m.put("id",id);m.put("version",version);m.put("code",code);m.put("size",size);m.put("count",count);m.put("sha",sha);m.put("notes",notes);m.put("required",required);return m;}
    }
    File copy(Uri uri)throws Exception{space(MAX);File f=File.createTempFile("publish-",".apk",directory());try(InputStream in=a.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(f)){if(in==null)throw new IOException("Не удалось открыть APK");byte[] b=new byte[65536];long total=0;int n;while((n=in.read(b))!=-1){total+=n;if(total>MAX)throw new IOException("Максимальный размер APK — 64 МиБ");out.write(b,0,n);}}catch(Exception e){f.delete();throw e;}return f;}
    Meta current()throws Exception{return Meta.read(waitFor(pointer().get(Source.SERVER)));}
    void publish(String uid,File f,String notes,boolean mandatory,Progress progress)throws Exception{
        guard(uid);PackageInfo p=verify(f);long size=f.length();Meta m=new Meta(UUID.randomUUID().toString(),p.versionName,code(p),size,(int)((size+CHUNK-1)/CHUNK),hash(f),notes,mandatory);
        Meta before=current();if(before!=null&&before.code>=m.code)throw new IOException("Такая или более новая версия уже опубликована");
        DocumentReference r=release(m.id);boolean committed=false;boolean publishing=false;
        try{waitFor(r.set(m.data()));try(DataInputStream in=new DataInputStream(new FileInputStream(f))){for(int i=0;i<m.count;i++){guard(uid);byte[] b=new byte[(int)Math.min(CHUNK,m.size-(long)i*CHUNK)];in.readFully(b);Map<String,Object> part=new HashMap<>();part.put("bytes",Blob.fromBytes(b));part.put("index",i);waitFor(r.collection("parts").document(String.valueOf(i)).set(part));progress.set((i+1)*95/m.count);}}
            guard(uid);publishing=true;String old=waitFor(db.runTransaction(tx->{DocumentSnapshot cur=tx.get(pointer());Long c=cur.getLong("code");if(c!=null&&c>=m.code)throw new FirebaseFirestoreException("Более новая версия уже опубликована",FirebaseFirestoreException.Code.ABORTED);tx.set(pointer(),m.data());return cur.getString("id");}));committed=true;progress.set(100);if(old!=null&&!old.equals(m.id))try{erase(uid,old);}catch(Exception ignored){}
        }finally{if(!committed&&!publishing){/* On ambiguous commit, never delete a possibly published file. */try{Meta cur=current();if(cur==null||!m.id.equals(cur.id))erase(uid,m.id);}catch(Exception ignored){}}}
    }
    void erase(String uid,String id)throws Exception{guard(uid);if(id==null||!id.matches("[a-f0-9-]{36}"))return;Meta cur=current();if(cur!=null&&id.equals(cur.id))return;DocumentReference r=release(id);QuerySnapshot parts=waitFor(r.collection("parts").get(Source.SERVER));WriteBatch b=db.batch();for(DocumentSnapshot d:parts.getDocuments())b.delete(d.getReference());b.delete(r);waitFor(b.commit());}
    void withdraw(String uid,Meta m)throws Exception{guard(uid);waitFor(db.runTransaction(tx->{DocumentSnapshot d=tx.get(pointer());if(m.id.equals(d.getString("id")))tx.delete(pointer());else throw new FirebaseFirestoreException("Публикация изменилась",FirebaseFirestoreException.Code.ABORTED);return null;}));try{erase(uid,m.id);}catch(Exception ignored){}}
    File download(String uid,Meta m,Progress progress)throws Exception{guard(uid);space(m.size);File f=File.createTempFile("update-",".apk",directory());boolean ok=false;try{try(OutputStream out=new FileOutputStream(f)){for(int i=0;i<m.count;i++){guard(uid);DocumentSnapshot d=waitFor(release(m.id).collection("parts").document(String.valueOf(i)).get(Source.SERVER));Blob blob=d.getBlob("bytes");if(blob==null)throw new IOException("Часть обновления недоступна");byte[] b=blob.toBytes();if(b.length!=Math.min(CHUNK,m.size-(long)i*CHUNK))throw new IOException("Повреждена часть APK");out.write(b);progress.set((i+1)*95/m.count);}}if(f.length()!=m.size||!hash(f).equals(m.sha))throw new IOException("Контрольная сумма APK не совпадает");PackageInfo p=verify(f);if(code(p)!=m.code||!p.versionName.equals(m.version))throw new IOException("Версия APK не совпадает");Meta cur=current();if(cur==null||!cur.id.equals(m.id))throw new IOException("Обновление снято или заменено");guard(uid);ok=true;progress.set(100);return f;}finally{if(!ok)f.delete();}}
    void install(File f)throws Exception{verify(f);Uri uri=FileProvider.getUriForFile(a,a.getPackageName()+".attachments413",f);Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(uri,"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);a.startActivity(i);}
    com.google.android.gms.tasks.Task<Void> report(String uid){try{Map<String,Object> m=new HashMap<>();PackageInfo p=installed();m.put("version",p.versionName);m.put("code",code(p));m.put("at",FieldValue.serverTimestamp());return db.collection(VERSIONS).document(uid).set(m);}catch(Exception e){return Tasks.forException(e);}}
}
