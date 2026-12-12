package com.masterpro.app;
import android.app.*;
import android.content.*;
import android.net.Uri;
import org.json.*;
/** Legacy alarm migration and routing for Magic Smart Reminder. */
public class ReminderReceiver extends BroadcastReceiver {
 static String scope(Context c){String v=c.getSharedPreferences("masterpro_cloud48",0).getString("activeScope48","owner");return v==null||v.isEmpty()?"owner":v;}
 static SharedPreferences prefs(Context c,String scope){return c.getSharedPreferences("owner".equals(scope)?"masterpro":scope,0);}
 static SharedPreferences prefs(Context c){return prefs(c,scope(c));}
 static String notificationTag(String s,long id){return "owner".equals(s)?"order"+id:"order"+s+id;}
 static PendingIntent alarm(Context c,long id,String scope){String path="owner".equals(scope)?"masterpro://alarm/"+id:"masterpro://alarm/"+scope+"/"+id;
  return PendingIntent.getBroadcast(c,0,new Intent(c,ReminderReceiver.class).setAction("com.masterpro.app.REMINDER").setData(Uri.parse(path)).putExtra("id",id).putExtra("scope48",scope),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void set(Context c,long id,long time,String message){MagicSmartReminder.attach(c);MagicSmartReminder.manual(c,id,time,message);}
 static void cancel(Context c,long id){String s=scope(c);c.getSystemService(AlarmManager.class).cancel(alarm(c,id,s));c.getSystemService(NotificationManager.class).cancel(notificationTag(s,id),35);MagicSmartReminder.cancelManual(c,id);}
 static void rescheduleCurrent(Context c){if(!MagicSmartReminder.allowed(c,MagicSmartReminder.uid(c)))return;String s=scope(c);for(String k:prefs(c,s).getAll().keySet())if(k.startsWith("remTime35_"))try{long id=Long.parseLong(k.substring(10));c.getSystemService(AlarmManager.class).cancel(alarm(c,id,s));}catch(Exception ignored){}MagicSmartReminder.attach(c);}
 @Override public void onReceive(Context c,Intent intent){String action=intent.getAction();if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(action))LegacyRepairCleanup432.run(c);if(MagicSmartReminder.TICK.equals(action)||MagicSmartReminder.SNOOZE.equals(action)){MagicSmartReminder.receive(c,intent);return;}if(Intent.ACTION_BOOT_COMPLETED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)||Intent.ACTION_TIME_CHANGED.equals(action)||Intent.ACTION_TIMEZONE_CHANGED.equals(action)||"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(action)){rescheduleCurrent(c);MagicLiveWidgets.refresh(c);return;}
 if(!MagicSmartReminder.allowed(c,MagicSmartReminder.uid(c))||!scope(c).equals(intent.getStringExtra("scope48")))return;long id=intent.getLongExtra("id",-1);if(id<0)return;
 if("com.masterpro.app.SNOOZE".equals(action)){String msg=prefs(c).getString("remText35_"+id,"Позвонить клиенту");set(c,id,System.currentTimeMillis()+1800000,msg);c.getSystemService(NotificationManager.class).cancel(notificationTag(scope(c),id),35);}else rescheduleCurrent(c);
 }
}
