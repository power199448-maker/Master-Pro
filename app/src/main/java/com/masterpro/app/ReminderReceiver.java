package com.masterpro.app;
// Мастер PRO 4.8: reminders are isolated by the authenticated local profile.
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import org.json.*;
public class ReminderReceiver extends BroadcastReceiver {
 static String scope(Context c){String v=c.getSharedPreferences("masterpro_cloud48",0).getString("activeScope48","owner");return v==null||v.isEmpty()?"owner":v;}
 static SharedPreferences prefs(Context c,String scope){return c.getSharedPreferences("owner".equals(scope)?"masterpro":scope,0);}
 static SharedPreferences prefs(Context c){return prefs(c,scope(c));}
 static String notificationTag(String s,long id){return "owner".equals(s)?"order"+id:"order"+s+id;}
 static PendingIntent alarm(Context c,long id,String scope){String path="owner".equals(scope)?"masterpro://alarm/"+id:"masterpro://alarm/"+scope+"/"+id;
  return PendingIntent.getBroadcast(c,0,new Intent(c,ReminderReceiver.class).setAction("com.masterpro.app.REMINDER").setData(Uri.parse(path)).putExtra("id",id).putExtra("scope48",scope),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static PendingIntent alarm(Context c,long id){return alarm(c,id,scope(c));}
 static void schedule(Context c,long id,long time,String scope){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms())a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,alarm(c,id,scope));else a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,alarm(c,id,scope));}
 static void schedule(Context c,long id,long time){schedule(c,id,time,scope(c));}
 static void set(Context c,long id,long time,String message){String s=scope(c);prefs(c,s).edit().putLong("remTime35_"+id,time).putString("remText35_"+id,message).commit();schedule(c,id,time,s);}
 static void cancel(Context c,long id){String s=scope(c);((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(alarm(c,id,s));prefs(c,s).edit().remove("remTime35_"+id).remove("remText35_"+id).commit();((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(notificationTag(s,id),35);}
 static JSONObject order(Context c,long id,String scope){try{JSONArray a=new JSONArray(prefs(c,scope).getString("orders","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optLong("id")==id)return o;}}catch(Exception ignored){}return null;}
 static void rescheduleCurrent(Context c){String s=scope(c);for(String k:prefs(c,s).getAll().keySet())if(k.startsWith("remTime35_"))try{long id=Long.parseLong(k.substring(10));long when=prefs(c,s).getLong(k,0);if(when>0&&order(c,id,s)!=null)schedule(c,id,Math.max(System.currentTimeMillis()+1000,when),s);}catch(Exception ignored){} }
 @Override public void onReceive(Context c,Intent intent){String action=intent.getAction();if(Intent.ACTION_BOOT_COMPLETED.equals(action)||"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(action)){rescheduleCurrent(c);return;}
 String s=intent.getStringExtra("scope48");if(s==null)s="owner";
 if(!c.getSharedPreferences("masterpro_cloud48",0).getBoolean("accessOk48",false)||!s.equals(scope(c)))return;
 long id=intent.getLongExtra("id",-1);if(id<0)return;JSONObject o=order(c,id,s);if(o==null)return;String message=prefs(c,s).getString("remText35_"+id,"Напоминание по заказу");if("com.masterpro.app.SNOOZE".equals(action)){set(c,id,System.currentTimeMillis()+1800000,message);((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(notificationTag(s,id),35);return;}
 if(prefs(c,s).getLong("remTime35_"+id,0)==0)return;
 NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);nm.createNotificationChannel(new NotificationChannel("reminders35","Напоминания по заказам",NotificationManager.IMPORTANCE_HIGH));
 if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
 PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class).setData(Uri.parse("masterpro://order/"+s+"/"+id)).putExtra("remOrder35",id).putExtra("scope48",s).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 PendingIntent snooze=PendingIntent.getBroadcast(c,0,new Intent(c,ReminderReceiver.class).setAction("com.masterpro.app.SNOOZE").setData(Uri.parse("masterpro://snooze/"+s+"/"+id)).putExtra("id",id).putExtra("scope48",s),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 nm.notify(notificationTag(s,id),35,new Notification.Builder(c,"reminders35").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(message.isEmpty()?"Напоминание по заказу":message).setContentText("Заказ №"+id+" · "+o.optString("name")).setContentIntent(open).setAutoCancel(true).addAction(new Notification.Action.Builder(null,"Открыть заказ",open).build()).addAction(new Notification.Action.Builder(null,"Отложить на 30 мин.",snooze).build()).build());prefs(c,s).edit().remove("remTime35_"+id).apply();
 }
}
