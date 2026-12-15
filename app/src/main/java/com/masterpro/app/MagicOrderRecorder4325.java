package com.masterpro.app;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.media.MediaRecorder;
import android.os.*;
import com.google.firebase.auth.FirebaseAuth;
import java.io.File;

/** Explicit user-started microphone recording, independent of Activity and all cloud data. */
public final class MagicOrderRecorder4325 extends Service {
    static final String CHANNEL="magic_order_recorder_4325", START="order.audio.start", STOP="order.audio.stop";
    private static final int NOTICE=43250;
    private static MagicOrderRecorder4325 instance;
    private static boolean pending;
    private static String resultUid="",resultKey="",result="";
    private final Handler handler=new Handler(Looper.getMainLooper());
    private String uid="",key="";
    private MediaRecorder recorder;
    private File temp;
    private long since;
    private String recordingTitle="";
    private boolean ending;
    private PowerManager.WakeLock wake;
    static File root(Context c){return new File(c.getNoBackupFilesDir(),"order_audio4325");}
    static boolean allowed(Context c,String user){try{SharedPreferences p=c.getSharedPreferences("masterpro_cloud48",0);return user!=null&&!user.isEmpty()&&p.getBoolean("accessOk48",false)&&"owner".equals(p.getString("activeScope48",""))&&user.equals(p.getString("activeUid48",""))&&FirebaseAuth.getInstance().getCurrentUser()!=null&&user.equals(FirebaseAuth.getInstance().getCurrentUser().getUid());}catch(Exception e){return false;}}
    static boolean busy(){return pending||instance!=null;}
    static boolean active(String user,String order){return instance!=null&&!instance.ending&&instance.recorder!=null&&user.equals(instance.uid)&&order.equals(instance.key);}
    static long elapsed(){return instance==null?0:Math.max(0,SystemClock.elapsedRealtime()-instance.since);}
    static String result(String user,String order){return user.equals(resultUid)&&order.equals(resultKey)?result:"";}
    static void channel(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel ch=new NotificationChannel(CHANNEL,"Диктофон · запись",NotificationManager.IMPORTANCE_LOW);ch.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);n.createNotificationChannel(ch);}
    static boolean visible(Context c){channel(c);NotificationManager n=c.getSystemService(NotificationManager.class);return n.areNotificationsEnabled()&&n.getNotificationChannel(CHANNEL).getImportance()!=NotificationManager.IMPORTANCE_NONE;}
    static boolean start(Context c,String user,String order,String number,String address){if(busy()||!allowed(c,user)||!MagicOrderAudio4325.valid(user,order)||!visible(c))return false;resultUid=user;resultKey=order;result="";pending=true;try{c.startForegroundService(new Intent(c,MagicOrderRecorder4325.class).setAction(START).putExtra("uid",user).putExtra("order",order).putExtra("number",number).putExtra("address",address));return true;}catch(Exception e){pending=false;result="Не удалось запустить запись";return false;}}
    static void terminate(Context c){pending=false;if(instance!=null)instance.finish(true,"Запись остановлена");else c.stopService(new Intent(c,MagicOrderRecorder4325.class));}
    @Override public void onCreate(){super.onCreate();instance=this;channel(this);}
    private Notification notice(){PendingIntent stop=PendingIntent.getService(this,NOTICE+1,new Intent(this,MagicOrderRecorder4325.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);PendingIntent open=PendingIntent.getActivity(this,NOTICE,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("Мастер PRO · Диктофон").setContentText("Идёт локальная запись").setOngoing(true).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PRIVATE).setUsesChronometer(true).setWhen(System.currentTimeMillis()-elapsed()).setContentIntent(open).addAction(new Notification.Action.Builder(null,"Остановить и сохранить",stop).build()).build();}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i!=null&&STOP.equals(i.getAction())){finish(true,"Запись сохранена");return START_NOT_STICKY;}
        if(ending||recorder!=null)return START_NOT_STICKY;
        if(i==null||!START.equals(i.getAction())){finish(false,"Запись не начата");return START_NOT_STICKY;}
        uid=i.getStringExtra("uid");key=i.getStringExtra("order");pending=false;since=SystemClock.elapsedRealtime();
        try{if(Build.VERSION.SDK_INT>=30)startForeground(NOTICE,notice(),ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);else startForeground(NOTICE,notice());
            if(!allowed(this,uid)||!visible(this)||!MagicOrderAudio4325.valid(uid,key)||checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)throw new SecurityException();
            temp=MagicOrderAudio4325.prepare(root(this),uid,key);if(temp.getParentFile().getUsableSpace()<16L*1024*1024)throw new java.io.IOException();
            recorder=new MediaRecorder();recorder.setAudioSource(MediaRecorder.AudioSource.MIC);recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);recorder.setAudioChannels(1);recorder.setAudioSamplingRate(44100);recorder.setAudioEncodingBitRate(64000);recorder.setMaxDuration(MagicOrderAudio4325.MAX_DURATION);recorder.setMaxFileSize(MagicOrderAudio4325.MAX_BYTES);recorder.setOutputFile(temp.getAbsolutePath());
            recorder.setOnInfoListener((r,w,e)->{if(r==recorder&&(w==MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED||w==MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED))finish(true,"Достигнут предел записи");});
            recorder.setOnErrorListener((r,w,e)->{if(r==recorder)finish(true,"Запись прервана");});recorder.prepare();recorder.start();since=SystemClock.elapsedRealtime();recordingTitle=MagicOrderAudio4325.title(i.getStringExtra("number"),i.getStringExtra("address"),System.currentTimeMillis(),java.time.ZoneId.systemDefault());
            PowerManager pm=getSystemService(PowerManager.class);wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"MasterPRO:OrderRecorder");wake.setReferenceCounted(false);wake.acquire(MagicOrderAudio4325.MAX_DURATION+10000L);handler.postDelayed(tick,1000);
        }catch(Exception e){finish(false,"Не удалось начать запись: проверьте микрофон, уведомления и свободное место");}return START_NOT_STICKY;
    }
    private final Runnable tick=new Runnable(){public void run(){if(ending)return;if(!allowed(MagicOrderRecorder4325.this,uid)||!visible(MagicOrderRecorder4325.this)||checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){finish(true,"Запись остановлена");return;}if(elapsed()>=MagicOrderAudio4325.MAX_DURATION||temp==null||temp.getParentFile().getUsableSpace()<8L*1024*1024){finish(true,"Запись остановлена по лимиту");return;}handler.postDelayed(this,1000);}};
    private void finish(boolean save,String message){if(ending)return;ending=true;pending=false;handler.removeCallbacksAndMessages(null);boolean ok=false;MediaRecorder r=recorder;recorder=null;if(r!=null){try{r.stop();ok=true;}catch(Exception ignored){}try{r.release();}catch(Exception ignored){}}
        boolean saved=save&&ok&&MagicOrderAudio4325.commit(temp,recordingTitle);if(temp!=null&&!saved)temp.delete();temp=null;if(wake!=null&&wake.isHeld())wake.release();resultUid=uid==null?"":uid;resultKey=key==null?"":key;result=saved?message+" · файл сохранён":(save?"Запись не сохранена (слишком короткая или прервана)":message);stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
    @Override public void onTaskRemoved(Intent root){finish(true,"Запись завершена");super.onTaskRemoved(root);}
    @Override public void onDestroy(){finish(true,"Запись завершена");if(instance==this)instance=null;super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
