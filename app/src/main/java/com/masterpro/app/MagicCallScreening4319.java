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
    static final String CHANNEL="mp_known_client_4319", TAG="mp_known_client", ACTION="com.masterpro.app.KNOWN_CLIENT_4319";
    static final int ID=4319;
    static SharedPreferences store(Context c){return c.getSharedPreferences("mp_call4319",Context.MODE_PRIVATE);}
    static boolean enabled(Context c,String uid){return !uid.isEmpty()&&uid.equals(store(c).getString("enabledUid",""));}
    static boolean role(Context c){if(Build.VERSION.SDK_INT<29)return false;RoleManager r=c.getSystemService(RoleManager.class);return r!=null&&r.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)&&r.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);}
    static boolean supported(Context c){if(Build.VERSION.SDK_INT<29)return false;RoleManager r=c.getSystemService(RoleManager.class);return r!=null&&r.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING);}
    static void channel(Context c){NotificationChannel n=new NotificationChannel(CHANNEL,"Известные клиенты Мастер PRO",NotificationManager.IMPORTANCE_HIGH);n.setDescription("Только совпадения с клиентской базой");n.setSound(null,null);n.enableVibration(false);n.setLockscreenVisibility(Notification.VISIBILITY_SECRET);c.getSystemService(NotificationManager.class).createNotificationChannel(n);}
    static boolean notifications(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel ch=n.getNotificationChannel(CHANNEL);return (Build.VERSION.SDK_INT<33||c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED)&&n.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);}
    static boolean access(Context c,String uid){
        if(!enabled(c,uid)||!MagicSmartReminder.allowed(c,uid))return false;
        if(MagicSmartReminder.owner(c))return true;
        try{JSONObject lease=new JSONObject(c.getSharedPreferences("masterpro_cloud48",0).getString("lease493_"+MagicCallPolicy4319.hash(uid),"{}"));JSONObject rights=lease.optJSONObject("rights");return rights!=null&&rights.optBoolean("clientsView",false);}catch(Exception e){return false;}
    }
    static void clear(Context c){store(c).edit().remove("snapshot").remove("snapshotUid").remove("nonce").commit();c.getSystemService(NotificationManager.class).cancel(TAG,ID);}
    static void enable(Context c,String uid,boolean on){clear(c);store(c).edit().putString("enabledUid",on?uid:"").commit();}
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
    static JSONObject entry(Context c,String uid,String hash){if(hash==null||hash.isEmpty())return null;JSONObject s=snapshot(c,uid),index=s.optJSONObject("index"),clients=s.optJSONObject("clients");String key=index==null?"":index.optString(hash,"");return key.isEmpty()||clients==null?null:clients.optJSONObject(key);}
    static boolean validOpen(Context c,Intent i,String uid){return ACTION.equals(i.getAction())&&uid.equals(i.getStringExtra("callUid4319"))&&access(c,uid)&&!store(c).getString("nonce","").isEmpty()&&store(c).getString("nonce","").equals(i.getStringExtra("callNonce4319"))&&entry(c,uid,i.getStringExtra("callHash4319"))!=null;}
    @Override public void onScreenCall(Call.Details details){
        if(Build.VERSION.SDK_INT<29||details.getCallDirection()!=Call.Details.DIRECTION_INCOMING)return;
        // Do not wait for storage, Firebase or notification work before allowing the call.
        respondToCall(details,new CallResponse.Builder().setDisallowCall(false).setRejectCall(false).setSilenceCall(false).setSkipCallLog(false).setSkipNotification(false).build());
        try{
            Uri handle=details.getHandle();if(handle==null||!"tel".equals(handle.getScheme()))return;
            String n=MagicCallPolicy4319.number(handle.getSchemeSpecificPart());if(n.isEmpty())return;
            String uid=MagicSmartReminder.uid(this);if(!role(this)||!access(this,uid)||!notifications(this))return;
            getSystemService(NotificationManager.class).cancel(TAG,ID);
            String h=MagicCallPolicy4319.hash(n);JSONObject client=entry(this,uid,h);if(client==null)return;
            channel(this);
            String name=client.optString("name","Клиент Мастер PRO");String body="Заказов: "+client.optInt("count")+" · "+client.optString("date");
            String address=client.optString("address"),device=client.optString("device"),problem=client.optString("problem"),status=client.optString("status"),income=client.optString("income");
            if(!address.isEmpty())body+="\n"+address;if(!device.isEmpty())body+="\n"+device;if(!status.isEmpty())body+=" · "+status;if(!problem.isEmpty())body+="\n"+problem;
            if(MagicSmartReminder.owner(this)&&!income.isEmpty())body+="\nЧистый доход: "+income;
            Intent i=new Intent(this,MainActivity.class).setAction(ACTION).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("callUid4319",uid).putExtra("callHash4319",h).putExtra("callNonce4319",store(this).getString("nonce",""));
            PendingIntent open=PendingIntent.getActivity(this,4319,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            Notification notification=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_call).setContentTitle(name+" · Мастер PRO").setContentText(body.replace('\n',' ')).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_SECRET).setTimeoutAfter(60000L).setShowWhen(false).build();
            if(access(this,uid))getSystemService(NotificationManager.class).notify(TAG,ID,notification);
        }catch(Exception ignored){/* No phone number or call data is logged. */}
    }
}
