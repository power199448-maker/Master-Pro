package com.masterpro.app;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import org.json.*;
import java.util.*;

/** Read-only snapshot observer; never modifies orders or financial data. */
public class NotificationWorker extends JobService {
    static final String EXTRA="mp_notice_order", ACCOUNT="mp_notice_account";
    static final String CHANNEL="mp_team_events_4972";
    static final int JOB=4972;
    private int generation;
    static SharedPreferences prefs(Context c,String uid){return c.getSharedPreferences("mp_notice_4972_"+uid,Context.MODE_PRIVATE);}
    static boolean active(Context c,String uid){
        com.google.firebase.auth.FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        return u!=null&&uid.equals(u.getUid())&&c.getSharedPreferences("masterpro_cloud48",0).getBoolean("accessOk48",false)&&uid.equals(c.getSharedPreferences("masterpro_cloud48",0).getString("activeUid48",""));
    }
    static void schedule(Context c){
        JobScheduler j=(JobScheduler)c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if(j!=null&&j.getPendingJob(JOB)==null)j.schedule(new JobInfo.Builder(JOB,new ComponentName(c,NotificationWorker.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(30*60*1000L).setPersisted(true).build());
    }
    static void stop(Context c){JobScheduler j=(JobScheduler)c.getSystemService(Context.JOB_SCHEDULER_SERVICE);if(j!=null)j.cancel(JOB);NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(n!=null){for(android.service.notification.StatusBarNotification s:n.getActiveNotifications())if("mp_team".equals(s.getTag()))n.cancel(s.getTag(),s.getId());}}
    @Override public boolean onStartJob(JobParameters p){
        final int g=++generation;
        try{
            SharedPreferences a=getSharedPreferences("masterpro_cloud48",0);String uid=a.getString("activeUid48","");
            if(!active(this,uid))return false;
            boolean owner="owner".equals(a.getString("activeScope48",""));
            FirebaseFirestore.getInstance().collection(owner?"ownerData":"teamOrders").document(uid).collection("orders").get(Source.SERVER).addOnCompleteListener(t->{
                if(g!=generation)return;
                if(t.isSuccessful()&&active(this,uid)){observe(this,uid,owner,t.getResult());MagicSmartReminder.background(this,uid,owner,t.getResult());MagicLiveWidgets.refresh(this);}else if(t.getException() instanceof FirebaseFirestoreException){FirebaseFirestoreException.Code code=((FirebaseFirestoreException)t.getException()).getCode();if(code==FirebaseFirestoreException.Code.PERMISSION_DENIED||code==FirebaseFirestoreException.Code.UNAUTHENTICATED)MagicLiveWidgets.block(this,uid);}
                jobFinished(p,!t.isSuccessful());
            });return true;
        }catch(Exception e){return false;}
    }
    @Override public boolean onStopJob(JobParameters p){generation++;return true;}
    static JSONArray history(Context c,String uid){try{return new JSONArray(prefs(c,uid).getString("history","[]"));}catch(Exception e){return new JSONArray();}}
    static int unread(Context c,String uid){JSONArray a=history(c,uid);int n=0;for(int i=0;i<a.length();i++){JSONObject e=a.optJSONObject(i);if(e!=null&&!e.optBoolean("read"))n++;}return n;}
    static synchronized void read(Context c,String uid,String event){JSONArray a=history(c,uid);try{for(int i=0;i<a.length();i++){JSONObject e=a.getJSONObject(i);if(event==null||event.equals(e.optString("event")))e.put("read",true);}prefs(c,uid).edit().putString("history",a.toString()).commit();}catch(Exception ignored){}}
    static synchronized void observe(Context c,String uid,boolean owner,QuerySnapshot snap){
        if(snap==null||snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites()||!active(c,uid))return;
        try{
            SharedPreferences p=prefs(c,uid);JSONObject old=new JSONObject(p.getString("baseline","{}")),next=new JSONObject();JSONArray history=history(c,uid);ArrayList<JSONObject> notices=new ArrayList<>();boolean initial=!p.getBoolean("initialized",false);
            for(DocumentSnapshot d:snap.getDocuments()){
                if(Boolean.TRUE.equals(d.getBoolean("deleted")))continue;
                String id=d.getId(),status,actor,master;Long revision=d.getLong("revision"),number=d.getLong("legacyId");if(revision==null||number==null)continue;
                if(owner){JSONObject order=new JSONObject(d.getString("json"));Map<?,?> overlay=(Map<?,?>)d.get("live497");status=order.optString("status");actor="owner";master=d.getString("teamUid");if(overlay!=null){Object s=overlay.get("status");if(s instanceof String)status=(String)s;actor="master";}}
                else{status=d.getString("status");actor=d.getString("liveRequest497")==null?"owner":"master";master=uid;}
                if(status==null||status.isEmpty())continue;
                JSONObject prev=old.optJSONObject(id);JSONObject cur=new JSONObject().put("status",status).put("revision",revision);next.put(id,cur);
                if(initial)continue;
                if(prev!=null&&prev.optLong("revision")>=revision){next.put(id,prev);continue;}
                String kind=null;
                if(!owner&&prev==null)kind="assignment";
                else if(prev!=null&&!status.equals(prev.optString("status"))&&((owner&&"master".equals(actor))||(!owner&&"owner".equals(actor))))kind="Выполнен".equals(status)?"closed":"status";
                if(kind==null)continue;
                String event=id+":"+revision+":"+kind;boolean duplicate=false;for(int i=0;i<history.length();i++){if(event.equals(history.getJSONObject(i).optString("event"))){duplicate=true;break;}}if(duplicate)continue;
                String title="assignment".equals(kind)?"Назначен новый заказ":"closed".equals(kind)?"Заказ выполнен":"Статус заказа изменён";
                JSONObject e=new JSONObject().put("event",event).put("order",id).put("title",title).put("body",String.format(Locale.ROOT,"Заказ № %04d · %s",number,status)).put("time",System.currentTimeMillis()).put("kind",kind).put("read",false);history.put(e);notices.add(e);
            }
            JSONArray limited=new JSONArray();for(int i=Math.max(0,history.length()-200);i<history.length();i++)limited.put(history.get(i));
            if(!p.edit().putString("baseline",next.toString()).putString("history",limited.toString()).putBoolean("initialized",true).commit())return;
            for(JSONObject e:notices)if(p.getBoolean(e.optString("kind"),true))notifyEvent(c,uid,e);
        }catch(Exception e){android.util.Log.w("MasterNotice","Snapshot not processed",e);}
    }
    static synchronized void acceptPush274(Context c,String uid,JSONObject e){
        if(!active(c,uid))return;
        try{
            SharedPreferences p=prefs(c,uid);JSONArray a=history(c,uid),next=new JSONArray();boolean found=false,update=false;
            String event=e.getString("event");
            for(int j=0;j<a.length();j++){
                JSONObject old=a.getJSONObject(j);
                if(event.equals(old.optString("event"))){
                    if(old.optBoolean("push274"))return;
                    found=true;e.put("read",old.optBoolean("read"));next.put(e);
                    NotificationManager nm=c.getSystemService(NotificationManager.class);
                    if(nm!=null&&!old.optBoolean("read"))for(android.service.notification.StatusBarNotification n:nm.getActiveNotifications())if("mp_team".equals(n.getTag())&&n.getId()==event.hashCode()){update=true;break;}
                }else next.put(old);
            }
            if(!found)next.put(e);
            JSONArray limited=new JSONArray();for(int i=Math.max(0,next.length()-200);i<next.length();i++)limited.put(next.get(i));
            if(!p.edit().putString("history",limited.toString()).commit())return;
            if((!found||update)&&p.getBoolean(e.optString("kind"),true))notifyEvent(c,uid,e);
        }catch(Exception ignored){}
    }
    static void notifyEvent(Context c,String uid,JSONObject e){
        if(!active(c,uid)||android.os.Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
        NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(n==null)return;
        NotificationChannel ch=new NotificationChannel(CHANNEL,"События заказов",NotificationManager.IMPORTANCE_HIGH);ch.enableVibration(true);ch.setDescription("Назначения, статусы, изменения и завершение заказов");n.createNotificationChannel(ch);
        Intent i=new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(EXTRA,e.optString("order")).putExtra(ACCOUNT,uid).putExtra("mp_notice_event",e.optString("event"));
        int id=e.optString("event").hashCode();PendingIntent pi=PendingIntent.getActivity(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification publicNotice=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Мастер PRO").setContentText("Событие по заказу").build();
        Notification notification=new Notification.Builder(c,CHANNEL).setOnlyAlertOnce(true).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(e.optString("title")).setContentText(e.optString("body")).setStyle(new Notification.BigTextStyle().bigText(e.optString("body"))).setContentIntent(pi).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicNotice).build();
        n.notify("mp_team",id,notification);
    }
}
