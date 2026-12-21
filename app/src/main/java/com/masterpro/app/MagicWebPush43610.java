package com.masterpro.app;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.Map;

/** Opaque FCM event: customer information is only read from the authenticated inbox. */
final class MagicWebPush43610 {
    static final String KIND="web43610", ACCOUNT="mp_web_account_43610", LEAD="mp_web_lead_43610", TEST="mp_web_test_43610";
    static final String CHANNEL="mp_web_leads_43610";
    static void channel(Context c){
        NotificationManager nm=c.getSystemService(NotificationManager.class);if(nm==null)return;
        NotificationChannel ch=new NotificationChannel(CHANNEL,"Заявки с сайта",NotificationManager.IMPORTANCE_HIGH);
        ch.enableVibration(true);ch.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);nm.createNotificationChannel(ch);
    }
    static boolean validId(String id){return id!=null&&id.matches("[a-f0-9]{32}");}
    static synchronized void receive(Context c,Map<String,String> data){
        String uid=data.get("recipient"),id=data.get("leadId"),t=data.get("test");
        if(uid==null||!validId(id)||!("true".equals(t)||"false".equals(t))||!ChatPushService413.allowed(c,uid))return;
        if(!"owner".equals(c.getSharedPreferences("masterpro_cloud48",0).getString("activeScope48","")))return;
        boolean test="true".equals(t);
        if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;
        channel(c);NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(nm==null||!nm.areNotificationsEnabled())return;NotificationChannel ch=nm.getNotificationChannel(CHANNEL);if(ch==null||ch.getImportance()==NotificationManager.IMPORTANCE_NONE)return;
        SharedPreferences seen=c.getSharedPreferences("mp_web_push_seen_43610",0);
        String tag=uid+":"+t+":"+id;long now=System.currentTimeMillis();
        if(seen.getLong(tag,0)>now-7*86400000L)return;
        Intent intent=new Intent(c,MainActivity.class).setAction("com.masterpro.app.WEB_PUSH."+tag).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(ACCOUNT,uid).putExtra(LEAD,id).putExtra(TEST,test);
        PendingIntent pi=PendingIntent.getActivity(c,0,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        String title=test?"Проверочная заявка с сайта":"Новая заявка с сайта";
        Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.stat_notify_more).setContentTitle(title).setContentText("Открой Мастер PRO, чтобы посмотреть заявку").setContentIntent(pi).setAutoCancel(true).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PRIVATE).build();
        nm.notify("web43610:"+tag,0,n);
        SharedPreferences.Editor edit=seen.edit().putLong(tag,now);
        for(Map.Entry<String,?> e:seen.getAll().entrySet())if(e.getValue() instanceof Long&&(Long)e.getValue()<now-7*86400000L)edit.remove(e.getKey());
        edit.commit();
    }
}
