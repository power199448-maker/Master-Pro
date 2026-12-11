package com.masterpro.app;

import android.app.*;
import android.content.*;
import android.os.SystemClock;
import android.provider.Settings;
import android.net.Uri;
import org.json.JSONObject;
import java.util.UUID;

/** Device-local repair session. Notification actions never edit cloud data directly. */
final class MagicLiveOrder499 {
    static final String ACTION="com.masterpro.app.LIVE_ORDER_499", CHANNEL="live_order_499";
    static final int NOTICE=429900, CAMERA=9499, PERMISSION=9500;
    static final String PREF="liveOrder499";
    final String token,key; final long id,wall,elapsed; final int boot;
    MagicLiveOrder499(String token,String key,long id,long wall,long elapsed,int boot){this.token=token;this.key=key;this.id=id;this.wall=wall;this.elapsed=elapsed;this.boot=boot;}
    static int boot(Context c){try{return Settings.Global.getInt(c.getContentResolver(),Settings.Global.BOOT_COUNT,-1);}catch(Exception e){return -1;}}
    static SharedPreferences prefs(Context c,String account,boolean owner){return c.getSharedPreferences("mp_live499_"+account+(owner?"_owner":"_master"),Context.MODE_PRIVATE);}
    static MagicLiveOrder499 start(Context c,String key,long id){return new MagicLiveOrder499(UUID.randomUUID().toString(),key,id,System.currentTimeMillis(),SystemClock.elapsedRealtime(),boot(c));}
    static MagicLiveOrder499 read(SharedPreferences p){try{JSONObject j=new JSONObject(p.getString(PREF,""));return new MagicLiveOrder499(j.getString("token"),j.getString("key"),j.getLong("id"),j.getLong("wall"),j.getLong("elapsed"),j.getInt("boot"));}catch(Exception e){return null;}}
    boolean save(SharedPreferences p){try{JSONObject j=new JSONObject();j.put("token",token).put("key",key).put("id",id).put("wall",wall).put("elapsed",elapsed).put("boot",boot);return p.edit().putString(PREF,j.toString()).commit();}catch(Exception e){return false;}}
    static String key(JSONObject o){String k=o.optString("cloudId49");return k.isEmpty()?"local_"+o.optLong("id",-1):k;}
    boolean matches(JSONObject o){return o!=null&&id==o.optLong("id",-1)&&key.equals(key(o));}
    long duration(Context c){return MagicLiveOrderClock499.duration(wall,elapsed,boot,System.currentTimeMillis(),SystemClock.elapsedRealtime(),boot(c));}
    long base(Context c){return SystemClock.elapsedRealtime()-duration(c);}
    private PendingIntent action(Context c,String account,String type){Intent i=new Intent(c,MainActivity.class).setAction(ACTION).setData(Uri.parse("masterpro-live://session/"+token+"/"+type)).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);i.putExtra("liveToken499",token).putExtra("liveAccount499",account).putExtra("liveAction499",type);return PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    // Reuse an already-confirmed merged order snapshot; never issue a new network request.
    static void reconcile(Context c,String account,boolean owner,org.json.JSONArray snapshot){
        SharedPreferences p=prefs(c,account,owner);MagicLiveOrder499 session=read(p);if(session==null||!account.equals(MagicSmartReminder.uid(c))||owner!=MagicSmartReminder.owner(c)||!MagicSmartReminder.allowed(c,account))return;
        for(int i=0;i<snapshot.length();i++){JSONObject o=snapshot.optJSONObject(i);if(o==null||!session.key.equals(o.optString("key"))||session.id!=o.optLong("id",-1))continue;
            if(MagicClosure4243.isClosed(o.optString("status"))){MagicLiveOrder499 current=read(p);if(current!=null&&session.token.equals(current.token)){p.edit().remove(PREF).apply();cancel(c);}}return;}
        // The merged snapshot can be incomplete; hide rather than erase an unverified session.
        cancel(c);
    }
    static void cancel(Context c){try{c.getSystemService(NotificationManager.class).cancel(NOTICE);}catch(Exception ignored){}}
    boolean publish(Context c,String account,boolean call,boolean edit,boolean close,long validFor){try{
        NotificationManager nm=c.getSystemService(NotificationManager.class);if(nm==null||!nm.areNotificationsEnabled()||validFor<0)return false;
        NotificationChannel ch=new NotificationChannel(CHANNEL,"Активный ремонт",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);ch.enableVibration(false);ch.setShowBadge(false);nm.createNotificationChannel(ch);
        if(nm.getNotificationChannel(CHANNEL).getImportance()==NotificationManager.IMPORTANCE_NONE)return false;
        Notification.Builder b=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_recent_history).setContentTitle("Magic Live Order · Активный ремонт").setContentText("Открыть текущий заказ").setContentIntent(action(c,account,"open")).setWhen(System.currentTimeMillis()-duration(c)).setShowWhen(true).setUsesChronometer(true).setOngoing(true).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_SECRET).setLocalOnly(true);
        if(validFor>0)b.setTimeoutAfter(validFor);
        if(call)b.addAction(new Notification.Action.Builder(null,"Звонок",action(c,account,"call")).build());
        if(edit)b.addAction(new Notification.Action.Builder(null,"Работы",action(c,account,"work")).build());
        if(close)b.addAction(new Notification.Action.Builder(null,"Закрыть",action(c,account,"close")).build());
        nm.notify(NOTICE,b.build());return true;
    }catch(Exception e){return false;}}
}
