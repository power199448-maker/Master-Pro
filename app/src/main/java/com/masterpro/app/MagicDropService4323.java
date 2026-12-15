package com.masterpro.app;

import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import com.google.firebase.auth.FirebaseAuth;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/** A user-started local session survives Activity recreation and normal backgrounding. */
public final class MagicDropService4323 extends Service {
    static final String START="drop.start", STOP="drop.stop", CHANNEL="magic_drop_4323";
    static final int NOTIFICATION=43230, RECEIVED=43232;
    private static MagicDropService4323 instance; private static boolean cleaned;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService init=Executors.newSingleThreadExecutor();
    private MagicDrop4320 session; private Intent launch; private String uid; private long lease; private boolean starting,closing; private final Set<String> seenIncoming=new HashSet<>(); private String lastNotification="";
    private PowerManager.WakeLock wake; private android.net.wifi.WifiManager.WifiLock wifiLock;
    static MagicDrop4320 current(String user){MagicDropService4323 a=instance;return a!=null&&!a.closing&&Objects.equals(a.uid,user)&&a.authorized()?a.session:null;}
    static boolean pending(String user){MagicDropService4323 a=instance;return a!=null&&!a.closing&&Objects.equals(a.uid,user)&&a.starting;}
    static Intent reopen(Context c){MagicDropService4323 a=instance;if(a==null||a.closing||!a.authorized()||a.launch==null||a.session==null||!a.session.alive())return null;return new Intent(a.launch).setClass(c,MagicDropActivity4320.class).setAction(null).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);}
    static void terminate(Context c){MagicDropService4323 a=instance;if(a!=null)a.end();else c.stopService(new Intent(c,MagicDropService4323.class));}
    static boolean access(Context c,String uid,long lease){try{android.content.SharedPreferences p=c.getSharedPreferences("masterpro_cloud48",0);return uid!=null&&uid.equals(p.getString("activeUid48",""))&&p.getBoolean("accessOk48",false)&&SystemClock.elapsedRealtime()<lease&&FirebaseAuth.getInstance().getCurrentUser()!=null&&uid.equals(FirebaseAuth.getInstance().getCurrentUser().getUid());}catch(Exception e){return false;}}
    private boolean authorized(){return access(this,uid,lease);}
    static LinkAddress wifi(Context c){ConnectivityManager cm=(ConnectivityManager)c.getSystemService(CONNECTIVITY_SERVICE);if(cm==null)return null;for(Network n:cm.getAllNetworks()){NetworkCapabilities caps=cm.getNetworkCapabilities(n);if(caps==null||!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)||caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))continue;LinkProperties p=cm.getLinkProperties(n);if(p==null)continue;for(LinkAddress a:p.getLinkAddresses())if(a.getAddress() instanceof Inet4Address&&a.getAddress().isSiteLocalAddress()&&a.getPrefixLength()>=8)return a;}return null;}
    private final Runnable tick=new Runnable(){public void run(){if(closing)return;try{if(!authorized()){end();return;}if(session!=null){LinkAddress a=wifi(MagicDropService4323.this);if(!session.alive()||a==null||!session.url().startsWith("http://"+a.getAddress().getHostAddress()+":")){end();return;}}notifyStatus();notifyReceived();main.postDelayed(this,2000);}catch(Exception e){end();}}};
    @Override public void onCreate(){super.onCreate();instance=this;NotificationManager n=getSystemService(NotificationManager.class);NotificationChannel ch=new NotificationChannel(CHANNEL,"Magic Drop · активный сеанс",NotificationManager.IMPORTANCE_LOW);ch.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);n.createNotificationChannel(ch);NotificationChannel received=new NotificationChannel("magic_drop_received_4323","Magic Drop · получение материалов",NotificationManager.IMPORTANCE_DEFAULT);received.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);n.createNotificationChannel(received);}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i!=null&&STOP.equals(i.getAction())){end();return START_NOT_STICKY;}
        if(closing)return START_NOT_STICKY;
        if(starting||session!=null)return START_NOT_STICKY;
        if(i==null||!START.equals(i.getAction())){end();return START_NOT_STICKY;}
        uid=i.getStringExtra("uid");lease=i.getLongExtra("lease",0);launch=new Intent(i).setClass(this,MagicDropActivity4320.class).setAction(null);
        try{startForeground(NOTIFICATION,notification());if(!authorized()){end();return START_NOT_STICKY;}LinkAddress a=wifi(this);if(a==null){fail("Подключите телефон к доверенному Wi-Fi");return START_NOT_STICKY;}long duration=i.getLongExtra("duration",MagicDrop4320.TTL);if(duration!=0&&duration!=1200000&&duration!=3600000&&duration!=7200000){end();return START_NOT_STICKY;}
            PowerManager pm=getSystemService(PowerManager.class);wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"MasterPRO:MagicDrop");wake.setReferenceCounted(false);wake.acquire();
            android.net.wifi.WifiManager wm=(android.net.wifi.WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);if(wm!=null){wifiLock=wm.createWifiLock(android.net.wifi.WifiManager.WIFI_MODE_FULL_HIGH_PERF,"MasterPRO:MagicDrop");wifiLock.setReferenceCounted(false);wifiLock.acquire();}
            starting=true;main.post(tick);init.execute(()->{MagicDrop4320 made=null;try{File root=new File(getCacheDir(),"magicdrop4320");if(!root.isDirectory()&&!root.mkdir())throw new IOException();synchronized(MagicDropService4323.class){if(!cleaned){File[] old=root.listFiles();if(old!=null)for(File d:old){File[] files=d.listFiles();if(files!=null)for(File f:files)f.delete();d.delete();}cleaned=true;}}made=new MagicDrop4320(a.getAddress(),a.getPrefixLength(),new File(root,UUID.randomUUID().toString()),asset("index.html"),asset("app.js"),duration);}catch(Exception ignored){}final MagicDrop4320 created=made;main.post(()->{starting=false;if(closing||!authorized()){if(created!=null)created.close();end();return;}if(created==null){fail("Не удалось запустить Magic Drop");return;}session=created;notifyStatus();});});
        }catch(Exception e){fail("Не удалось включить фоновый сеанс");}return START_NOT_STICKY;
    }
    private byte[] asset(String name)throws IOException{try(InputStream in=getAssets().open("magicdrop/"+name);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int r;while((r=in.read(b))!=-1)out.write(b,0,r);return out.toByteArray();}}
    private Notification notification(){Intent open=launch==null?new Intent(this,MainActivity.class):new Intent(launch).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);PendingIntent p=PendingIntent.getActivity(this,43230,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);PendingIntent stop=PendingIntent.getService(this,43231,new Intent(this,MagicDropService4323.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);String desc=session==null?"Запуск локального подключения":(session.connected()?"Компьютер подключён":"Ожидаем компьютер")+" · "+session.remainingLabel();return new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_sys_upload).setContentTitle("Мастер PRO · Magic Drop").setContentText(desc).setOngoing(true).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(p).addAction(new Notification.Action.Builder(null,"Завершить сеанс",stop).build()).build();}
    private void notifyStatus(){String state=session==null?"starting":session.connected()+":"+session.remainingLabel();if(!state.equals(lastNotification)){lastNotification=state;getSystemService(NotificationManager.class).notify(NOTIFICATION,notification());}}
    private void notifyReceived(){if(session==null)return;int n=0;for(MagicDrop4320.Item i:session.snapshot())if(i.incoming&&seenIncoming.add(i.id))n++;if(n==0||!getSharedPreferences("magic_drop_library_"+uid,0).getBoolean("receivedNotice",true))return;Intent open=reopen(this);if(open==null)return;PendingIntent target=PendingIntent.getActivity(this,43232,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);getSystemService(NotificationManager.class).notify(RECEIVED,new Notification.Builder(this,"magic_drop_received_4323").setSmallIcon(android.R.drawable.stat_sys_download_done).setContentTitle("Magic Drop · новые материалы").setContentText("Получено: "+n).setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(target).setAutoCancel(true).build());}
    private void fail(String s){android.widget.Toast.makeText(this,s,android.widget.Toast.LENGTH_LONG).show();end();}
    private void end(){if(closing)return;closing=true;main.removeCallbacks(tick);MagicDrop4320 s=session;session=null;if(s!=null)s.close();if(wake!=null&&wake.isHeld())wake.release();if(wifiLock!=null&&wifiLock.isHeld())wifiLock.release();getSystemService(NotificationManager.class).cancel(RECEIVED);stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
    @Override public void onTaskRemoved(Intent root){end();super.onTaskRemoved(root);}
    @Override public void onDestroy(){end();init.shutdownNow();if(instance==this)instance=null;super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
