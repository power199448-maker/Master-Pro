package com.masterpro.app;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import org.json.*;
public class ReminderReceiver extends BroadcastReceiver {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("masterpro",0);}
 static PendingIntent alarm(Context c,long id){return PendingIntent.getBroadcast(c,0,new Intent(c,ReminderReceiver.class).setAction("com.masterpro.app.REMINDER").setData(Uri.parse("masterpro://alarm/"+id)).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void schedule(Context c,long id,long time){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms())a.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,alarm(c,id));else a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,time,alarm(c,id));}
 static void set(Context c,long id,long time,String message){prefs(c).edit().putLong("remTime35_"+id,time).putString("remText35_"+id,message).commit();schedule(c,id,time);}
 static void cancel(Context c,long id){((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(alarm(c,id));prefs(c).edit().remove("remTime35_"+id).remove("remText35_"+id).commit();((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel("order"+id,35);}
 static JSONObject order(Context c,long id){try{JSONArray a=new JSONArray(prefs(c).getString("orders","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optLong("id")==id)return o;}}catch(Exception ignored){}return null;}
 @Override public void onReceive(Context c,Intent intent){String action=intent.getAction();if(Intent.ACTION_BOOT_COMPLETED.equals(action)||"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(action)){for(String k:prefs(c).getAll().keySet())if(k.startsWith("remTime35_")){try{long id=Long.parseLong(k.substring(10));if(order(c,id)!=null)schedule(c,id,Math.max(System.currentTimeMillis()+1000,prefs(c).getLong(k,0)));else cancel(c,id);}catch(Exception ignored){}}return;}
 long id=intent.getLongExtra("id",-1);if(id<0)return;JSONObject o=order(c,id);if(o==null){cancel(c,id);return;}String message=prefs(c).getString("remText35_"+id,"Напоминание по заказу");if("com.masterpro.app.SNOOZE".equals(action)){set(c,id,System.currentTimeMillis()+1800000,message);((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel("order"+id,35);return;}
 if(prefs(c).getLong("remTime35_"+id,0)==0)return;
 NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);nm.createNotificationChannel(new NotificationChannel("reminders35","Напоминания по заказам",NotificationManager.IMPORTANCE_HIGH));
 if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
 PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class).setData(Uri.parse("masterpro://order/"+id)).putExtra("remOrder35",id).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 PendingIntent snooze=PendingIntent.getBroadcast(c,0,new Intent(c,ReminderReceiver.class).setAction("com.masterpro.app.SNOOZE").setData(Uri.parse("masterpro://snooze/"+id)).putExtra("id",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 nm.notify("order"+id,35,new Notification.Builder(c,"reminders35").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(message.isEmpty()?"Напоминание по заказу":message).setContentText("Заказ №"+id+" · "+o.optString("name")).setContentIntent(open).setAutoCancel(true).addAction(new Notification.Action.Builder(null,"Открыть заказ",open).build()).addAction(new Notification.Action.Builder(null,"Отложить на 30 мин.",snooze).build()).build());prefs(c).edit().remove("remTime35_"+id).apply();
 }
}
