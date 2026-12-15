package com.masterpro.app;

import android.app.*;
import android.app.role.RoleManager;
import android.content.*;
import android.os.Build;
import android.telecom.Call;
import android.telecom.CallScreeningService;
import android.net.Uri;
import org.json.*;
import java.util.UUID;

/** Opt-in caller ID; always allows calls, never reads call logs or sends numbers anywhere. */
public final class MagicCallScreening4319 extends CallScreeningService {
    static final String LEGACY_CHANNEL="mp_known_client_4319", CHANNEL="mp_known_client_4324", TAG="mp_known_client", ACTION="com.masterpro.app.KNOWN_CLIENT_4319";
    static final int ID=4319;
    static SharedPreferences store(Context c){return c.getSharedPreferences("mp_call4319",Context.MODE_PRIVATE);}
    static boolean enabled(Context c,String uid){return !uid.isEmpty()&&uid.equals(store(c).getString("enabledUid",""));}
    static boolean role(Context c){if(Build.VERSION.SDK_INT<29)return false;RoleManager r=c.getSystemService(RoleManager.class);return r!=null&&r.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)&&r.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);}
    static boolean supported(Context c){if(Build.VERSION.SDK_INT<29)return false;RoleManager r=c.getSystemService(RoleManager.class);return r!=null&&r.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING);}
    // New channel: Android does not let an app change sound/importance of an existing channel.
    static void channel(Context c){
        NotificationManager m=c.getSystemService(NotificationManager.class);
        if(m.getNotificationChannel(CHANNEL)!=null)return;
        NotificationChannel old=m.getNotificationChannel(LEGACY_CHANNEL);
        int importance=old==null?NotificationManager.IMPORTANCE_HIGH:Math.min(NotificationManager.IMPORTANCE_HIGH,old.getImportance());
        NotificationChannel n=new NotificationChannel(CHANNEL,"Определитель клиентов · карточка",importance);
        n.setDescription("Точное совпадение с базой Мастер PRO; всплывание зависит от Android");
        n.setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI,new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION).build());
        n.enableVibration(false);n.setLockscreenVisibility(Notification.VISIBILITY_SECRET);m.createNotificationChannel(n);
    }
    static boolean notifications(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel ch=n.getNotificationChannel(CHANNEL);return (Build.VERSION.SDK_INT<33||c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED)&&n.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);}
    static boolean popupReady(Context c){NotificationChannel ch=c.getSystemService(NotificationManager.class).getNotificationChannel(CHANNEL);return notifications(c)&&ch!=null&&ch.getImportance()>=NotificationManager.IMPORTANCE_HIGH&&ch.getSound()!=null;}
    static String accessState(Context c,String uid){
        if(!enabled(c,uid))return "Определитель выключен";
        try{
            if(!NotificationWorker.active(c,uid))return "Нет активной авторизации";
            if(MagicSmartReminder.owner(c))return uid.equals(c.getSharedPreferences("masterpro_cloud48",0).getString("ownerUid48",""))?"":"Профиль владельца не подтверждён";
            if(!MagicSmartReminder.allowed(c,uid))return "Нужно обновить доступ мастера";
            JSONObject lease=new JSONObject(c.getSharedPreferences("masterpro_cloud48",0).getString("lease493_"+MagicCallPolicy4319.hash(uid),"{}"));JSONObject rights=lease.optJSONObject("rights");
            return rights!=null&&rights.optBoolean("clientsView",false)?"":"Нет права просмотра клиентов";
        }catch(Exception e){return "Ошибка проверки доступа";}
    }
    static boolean access(Context c,String uid){return accessState(c,uid).isEmpty();}
    // Volatile, account-scoped diagnostic only; no numbers, times, names or call history.
    private static volatile String diagnosticUid="", diagnostic="С момента запуска процесса нет данных о проверке";
    private static void status(String uid,String value){diagnosticUid=uid;diagnostic=value;}
    static String diagnostic(Context c,String uid){return uid.equals(diagnosticUid)&&enabled(c,uid)?diagnostic:"С момента запуска процесса нет данных о проверке";}
    static boolean test(Context c,String uid){
        if(!access(c,uid))return false;
        channel(c);if(!notifications(c))return false;
        Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_call).setContentTitle("Мастер PRO · тест определителя").setContentText("Канал работает. Это проверка, не входящий звонок.").setAutoCancel(true).setVisibility(Notification.VISIBILITY_SECRET).setTimeoutAfter(30000L).build();
        try{c.getSystemService(NotificationManager.class).notify(TAG,4324,n);return true;}catch(Exception e){return false;}
    }
    static void clear(Context c){store(c).edit().remove("snapshot").remove("snapshotUid").remove("nonce").commit();c.getSystemService(NotificationManager.class).cancel(TAG,ID);c.getSystemService(NotificationManager.class).cancel(TAG,4324);}
    static void enable(Context c,String uid,boolean on){clear(c);status("", "С момента запуска процесса нет данных о проверке");store(c).edit().putString("enabledUid",on?uid:"").commit();}
    static void publish(Context c,String uid,JSONObject snapshot){
        if(!access(c,uid)){clear(c);return;}
        SharedPreferences p=store(c);String data=snapshot.toString();
        if(uid.equals(p.getString("snapshotUid",""))&&data.equals(p.getString("snapshot","")))return;
        String nonce=uid.equals(p.getString("snapshotUid",""))?p.getString("nonce",""):"";
        if(nonce.isEmpty())nonce=UUID.randomUUID().toString();
        if(!p.edit().putString("snapshotUid",uid).putString("snapshot",data).putString("nonce",nonce).commit()){clear(c);return;}
        // A changed client list invalidates displayed data; the next call will use the new snapshot.
        c.getSystemService(NotificationManager.class).cancel(TAG,ID);
    }
    static JSONObject snapshot(Context c,String uid){if(!access(c,uid)||!uid.equals(store(c).getString("snapshotUid","")))return new JSONObject();return MagicSmartReminder.object(store(c).getString("snapshot","{}"));}
    static JSONObject entry(Context c,String uid,String hash){return entryFrom(snapshot(c,uid),hash);}
    private static JSONObject entryFrom(JSONObject s,String hash){if(hash==null||hash.isEmpty())return null;JSONObject index=s.optJSONObject("index"),clients=s.optJSONObject("clients");String key=index==null?"":index.optString(hash,"");return key.isEmpty()||clients==null?null:clients.optJSONObject(key);}
    static boolean validOpen(Context c,Intent i,String uid){return ACTION.equals(i.getAction())&&uid.equals(i.getStringExtra("callUid4319"))&&access(c,uid)&&!store(c).getString("nonce","").isEmpty()&&store(c).getString("nonce","").equals(i.getStringExtra("callNonce4319"))&&entry(c,uid,i.getStringExtra("callHash4319"))!=null;}
    @Override public void onScreenCall(Call.Details details){
        if(Build.VERSION.SDK_INT<29||details.getCallDirection()!=Call.Details.DIRECTION_INCOMING)return;
        // Do not wait for storage, Firebase or notification work before allowing the call.
        try{respondToCall(details,new CallResponse.Builder().setDisallowCall(false).setRejectCall(false).setSilenceCall(false).setSkipCallLog(false).setSkipNotification(false).build());}
        catch(Exception e){String uid=MagicSmartReminder.uid(this);if(enabled(this,uid))status(uid,"Android не принял ответ службы");return;}
        String uid=MagicSmartReminder.uid(this);
        try{
            if(!enabled(this,uid))return;
            if(!role(this)){status(uid,"Системная роль не назначена");return;}
            String denied=accessState(this,uid);if(!denied.isEmpty()){status(uid,denied);return;}
            Uri handle=details.getHandle();if(handle==null||!"tel".equals(handle.getScheme())){status(uid,"Android не передал телефонный номер");return;}
            String n=MagicCallPolicy4319.number(handle.getSchemeSpecificPart());if(n.isEmpty()){status(uid,"Номер недоступен или формат не поддерживается");return;}
            JSONObject snap=snapshot(this,uid);if(snap.optJSONObject("index")==null){status(uid,"Локальный индекс недоступен");return;}
            String h=MagicCallPolicy4319.hash(n);JSONObject client=entryFrom(snap,h);if(client==null){status(uid,"Нет однозначного совпадения в индексе");return;}
            channel(this);if(!notifications(this)){status(uid,"Клиент найден, уведомления запрещены");return;}
            String name=client.optString("name","Клиент Мастер PRO");String body="Заказов: "+client.optInt("count")+" · "+client.optString("date");
            String address=client.optString("address"),device=client.optString("device"),problem=client.optString("problem"),status=client.optString("status"),income=client.optString("income");
            if(!address.isEmpty())body+="\n"+address;if(!device.isEmpty())body+="\n"+device;if(!status.isEmpty())body+=" · "+status;if(!problem.isEmpty())body+="\n"+problem;
            if(MagicSmartReminder.owner(this)&&!income.isEmpty())body+="\nЧистый доход: "+income;
            Intent i=new Intent(this,MainActivity.class).setAction(ACTION).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("callUid4319",uid).putExtra("callHash4319",h).putExtra("callNonce4319",store(this).getString("nonce",""));
            PendingIntent open=PendingIntent.getActivity(this,4319,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            Notification notification=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_call).setContentTitle(name+" · Мастер PRO").setContentText(body.replace('\n',' ')).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_SECRET).setTimeoutAfter(180000L).setShowWhen(false).build();
            if(access(this,uid)&&entry(this,uid,h)!=null){getSystemService(NotificationManager.class).notify(TAG,ID,notification);status(uid,popupReady(this)?"Клиент найден, уведомление передано Android":"Клиент найден, канал без всплывания или звука");}else status(uid,"Доступ или индекс изменился");
        }catch(Exception ignored){if(enabled(this,uid))status(uid,"Ошибка обработки определителя");}
    }
}
