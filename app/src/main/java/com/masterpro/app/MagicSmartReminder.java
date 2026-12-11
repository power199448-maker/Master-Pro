package com.masterpro.app;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import com.google.firebase.firestore.*;
import org.json.*;
import java.util.*;
import java.time.ZoneId;

/** One next-due alarm per signed-in account. Stores only reminder metadata, not finances. */
final class MagicSmartReminder {
    static final String TICK="com.masterpro.app.SMART_REMINDER", SNOOZE="com.masterpro.app.SMART_SNOOZE";
    static final String CHANNEL="mp_smart_reminder_482", TAG="mp_reminder_482";
    static final int NOTIFY=482;
    private static SharedPreferences watched;
    private static String watchedUid="";
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;
    static SharedPreferences settings(Context c,String uid){return c.getSharedPreferences("mp_reminder482_"+uid,0);}
    static String uid(Context c){return c.getSharedPreferences("masterpro_cloud48",0).getString("activeUid48","");}
    static boolean allowed(Context c,String uid){
        try{if(uid.isEmpty()||!NotificationWorker.active(c,uid))return false;
            if("owner".equals(ReminderReceiver.scope(c)))return true;
            byte[] hash=java.security.MessageDigest.getInstance("SHA-256").digest(uid.getBytes(java.nio.charset.StandardCharsets.UTF_8));StringBuilder key=new StringBuilder();for(byte b:hash)key.append(String.format(Locale.ROOT,"%02x",b&255));
            JSONObject lease=new JSONObject(c.getSharedPreferences("masterpro_cloud48",0).getString("lease493_"+key,"{}"));long now=SystemClock.elapsedRealtime();int boot=android.provider.Settings.Global.getInt(c.getContentResolver(),android.provider.Settings.Global.BOOT_COUNT,-1);
            return boot>=0&&boot==lease.optInt("boot",-2)&&now>=lease.optLong("start",Long.MAX_VALUE)&&now<lease.optLong("deadline",0)&&lease.optLong("deadline",0)-lease.optLong("start",0)<=MagicReminderPolicy.DAY;
        }catch(Exception e){return false;}
    }
    static boolean owner(Context c){return "owner".equals(ReminderReceiver.scope(c));}
    static JSONArray array(String s){try{return new JSONArray(s);}catch(Exception e){return new JSONArray();}}
    static JSONObject object(String s){try{return new JSONObject(s);}catch(Exception e){return new JSONObject();}}
    static String key(JSONObject o){return o.optString("key");}
    static JSONObject minimal(JSONObject o) throws JSONException{
        long id=o.optLong("id",-1);if(id<=0||o.optBoolean("deleted401"))return null;
        String key=o.optString("cloudId49");if(key.isEmpty())key="local_"+id;
        JSONObject v=new JSONObject().put("key",key).put("id",id).put("completedAt",o.optLong("completedAt",0));
        for(String k:new String[]{"status","type","date","address","device","problem","assignedUid493"})v.put(k,o.optString(k));
        return v;
    }
    static JSONArray compact(JSONArray raw) throws JSONException{JSONArray a=new JSONArray();for(int i=0;i<raw.length();i++){JSONObject o=raw.optJSONObject(i);if(o!=null){JSONObject v=minimal(o);if(v!=null)a.put(v);}}return a;}
    private static SharedPreferences scopeSnapshot490(Context c,String u){SharedPreferences p=settings(c,u);String scope=ReminderReceiver.scope(c),previous=p.getString("snapshotScope490","");if(!scope.equals(previous)){SharedPreferences.Editor e=p.edit().remove("snapshot").remove("lastLocal").remove("snapshotAt490").putString("snapshotScope490",scope);if(!previous.isEmpty())e.remove("states").remove("delivered").remove("snoozed");e.commit();}return p;}
    static synchronized void attach(Context c){
        Context app=c.getApplicationContext();String u=uid(app);if(!allowed(app,u))return;
        SharedPreferences local=ReminderReceiver.prefs(app);SharedPreferences p=scopeSnapshot490(app,u);
        if(watched!=local||!u.equals(watchedUid)){if(watched!=null&&listener!=null)watched.unregisterOnSharedPreferenceChangeListener(listener);watched=local;watchedUid=u;
            listener=(sp,k)->{if("orders".equals(k)&&allowed(app,u)&&u.equals(uid(app)))localChanged(app,u,sp);};local.registerOnSharedPreferenceChangeListener(listener);}
        if(!p.contains("snapshot")||!p.contains("lastLocal"))localChanged(app,u,local);else refresh(app);
    }
    private static LinkedHashMap<String,JSONObject> map(JSONArray a){LinkedHashMap<String,JSONObject> m=new LinkedHashMap<>();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&!key(o).isEmpty())m.put(key(o),o);}return m;}
    private static JSONArray values(Map<String,JSONObject> m){JSONArray a=new JSONArray();for(JSONObject v:m.values())a.put(v);return a;}
    static synchronized void localChanged(Context c,String uid,SharedPreferences local){try{
        if(!allowed(c,uid))return;SharedPreferences p=scopeSnapshot490(c,uid);JSONArray current=compact(new JSONArray(local.getString("orders","[]")));
        LinkedHashMap<String,JSONObject> before=map(array(p.getString("lastLocal","[]"))),after=map(current),merged=map(array(p.getString("snapshot","[]")));
        if(!p.contains("lastLocal")){if(!p.contains("snapshot"))merged=after;else for(Map.Entry<String,JSONObject> e:after.entrySet())if(pending(c,owner(c),e.getKey())||owner(c)&&e.getKey().startsWith("local_"))merged.put(e.getKey(),e.getValue());}else{for(String k:before.keySet())if(!after.containsKey(k))merged.remove(k);for(Map.Entry<String,JSONObject> e:after.entrySet()){JSONObject old=before.get(e.getKey());if(old==null||!old.toString().equals(e.getValue().toString()))merged.put(e.getKey(),e.getValue());}}
        if(p.edit().putString("lastLocal",current.toString()).commit())accept(c,uid,values(merged));
    }catch(Exception e){log(e);}}
    private static JSONObject fromDoc(boolean owner,DocumentSnapshot d)throws JSONException{
        if(!d.exists()||Boolean.TRUE.equals(d.getBoolean("deleted")))return null;JSONObject o;
        if(owner){o=new JSONObject(d.getString("json"));Map<?,?> overlay=(Map<?,?>)d.get("live497");if(overlay!=null&&overlay.get("status") instanceof String)o.put("status",overlay.get("status"));if(overlay!=null&&overlay.get("completedAtLocal") instanceof Number)o.put("completedAt",((Number)overlay.get("completedAtLocal")).longValue());}
        else{o=new JSONObject();Long id=d.getLong("legacyId");if(id==null)return null;o.put("id",id);Long done=d.getLong("completedAtLocal");o.put("completedAt",done==null?0:done);for(String k:new String[]{"status","type","date","address","device","problem"})o.put(k,d.getString(k)==null?"":d.getString(k));}
        o.put("cloudId49",d.getId());return minimal(o);
    }
    private static boolean pending(Context c,boolean owner,String k){SharedPreferences local=ReminderReceiver.prefs(c);JSONObject q=object(local.getString(owner?"cloudPending491":"teamPending494","{}"));if(owner)return q.has("o:"+k);JSONObject v=q.optJSONObject(k);return v!=null&&!"rejected".equals(v.optString("state"));}
    // Reuse the existing read-only background snapshot. Retain unsent local changes.
    static synchronized void background(Context c,String uid,boolean owner,QuerySnapshot snap){
        if(!allowed(c,uid)||owner!=owner(c)||snap==null||snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites())return;
        try{SharedPreferences p=scopeSnapshot490(c,uid);LinkedHashMap<String,JSONObject> old=map(array(p.getString("snapshot","[]"))),next=new LinkedHashMap<>();
            for(DocumentSnapshot d:snap.getDocuments()){JSONObject v=fromDoc(owner,d);String k=d.getId();if(pending(c,owner,k)&&(owner||v!=null)){if(old.containsKey(k))next.put(k,old.get(k));}else if(v!=null)next.put(k,v);}
            if(owner)for(String k:old.keySet())if(!next.containsKey(k)&&(k.startsWith("local_")||pending(c,true,k)))next.put(k,old.get(k));
            accept(c,uid,values(next));
        }catch(Exception e){log(e);}
    }
    // FCM already retrieves this document for authorization; reuse that same result.
    static synchronized void confirmedOrder(Context c,String uid,boolean owner,DocumentSnapshot doc){if(!allowed(c,uid)||owner!=owner(c)||doc==null||doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
        try{SharedPreferences p=scopeSnapshot490(c,uid);if(!p.contains("snapshot"))attach(c);LinkedHashMap<String,JSONObject> m=map(array(p.getString("snapshot","[]")));String k=doc.getId();JSONObject o=fromDoc(owner,doc);
            if(!pending(c,owner,k)||(!owner&&o==null)){if(o==null)m.remove(k);else m.put(k,o);accept(c,uid,values(m));}
        }catch(Exception e){log(e);}}
    private static void accept(Context c,String uid,JSONArray a) throws JSONException{
        SharedPreferences p=settings(c,uid);JSONObject old=object(p.getString("states","{}")),next=new JSONObject();long now=System.currentTimeMillis();
        for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String k=key(o),status=o.optString("status"),assigned=o.optString("assignedUid493");JSONObject prior=old.optJSONObject(k);
            long since=prior!=null&&status.equals(prior.optString("status"))&&assigned.equals(prior.optString("assigned"))?prior.optLong("since",now):now;
            next.put(k,new JSONObject().put("status",status).put("assigned",assigned).put("since",since));}
        String raw=a.toString();boolean changed=!raw.equals(p.getString("snapshot","[]"));if(p.edit().putString("snapshot",raw).putLong("snapshotAt490",now).putString("states",next.toString()).commit()){MagicLiveOrder499.reconcile(c,uid,owner(c),a);refresh(c);if(changed)MagicLiveWidgets.invalidateFinance(c,uid);else MagicLiveWidgets.refresh(c);}
    }
    static void channel(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel ch=new NotificationChannel(CHANNEL,"Умные напоминания",NotificationManager.IMPORTANCE_HIGH);ch.enableVibration(true);ch.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);n.createNotificationChannel(ch);}
    static PendingIntent tick(Context c,String uid){return PendingIntent.getBroadcast(c,0,new Intent(c,ReminderReceiver.class).setAction(TICK).setData(Uri.parse("masterpro://smart/"+uid)).putExtra("uid482",uid),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static synchronized void stop(Context c){String u=uid(c);if(!u.isEmpty())c.getSystemService(AlarmManager.class).cancel(tick(c,u));NotificationManager nm=c.getSystemService(NotificationManager.class);for(android.service.notification.StatusBarNotification n:nm.getActiveNotifications())if(TAG.equals(n.getTag())||n.getId()==35&&n.getTag()!=null&&n.getTag().startsWith("order"))nm.cancel(n.getTag(),n.getId());if(watched!=null&&listener!=null)watched.unregisterOnSharedPreferenceChangeListener(listener);watched=null;watchedUid="";}
    static boolean permitted(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel ch=n.getNotificationChannel(CHANNEL);return (Build.VERSION.SDK_INT<33||c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")==android.content.pm.PackageManager.PERMISSION_GRANTED)&&n.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);}
    static long manualTime(Context c,long id){SharedPreferences local=ReminderReceiver.prefs(c),p=settings(c,uid(c));long t=local.getLong("remTime35_"+id,0);String k=local.getString("remKey482_"+id,"");String sig=k+":manual:"+t;long snooze=object(p.getString("snoozed","{}")).optLong(sig,0);return snooze>0?snooze:object(p.getString("delivered","{}")).has(sig)?0:t;}
    static synchronized void manual(Context c,long id,long when,String text){String u=uid(c);if(!allowed(c,u))return;String k="";JSONArray a=array(settings(c,u).getString("snapshot","[]"));for(int j=0;j<a.length();j++){JSONObject o=a.optJSONObject(j);if(o!=null&&o.optLong("id")==id){k=key(o);break;}}if(k.isEmpty())return;ReminderReceiver.prefs(c).edit().putLong("remTime35_"+id,when).putString("remText35_"+id,text).putString("remKey482_"+id,k).commit();refresh(c);}
    static synchronized void cancelManual(Context c,long id){ReminderReceiver.prefs(c).edit().remove("remTime35_"+id).remove("remText35_"+id).remove("remKey482_"+id).commit();refresh(c);}
    private static final class Event{JSONObject order;String kind,signature,title;long due;Event(JSONObject o,String k,String s,String t,long d){order=o;kind=k;signature=s;title=t;due=d;}}
    private static List<Event> events(Context c,String u,long now){
        SharedPreferences p=settings(c,u),local=ReminderReceiver.prefs(c);JSONArray a=array(p.getString("snapshot","[]"));JSONObject states=object(p.getString("states","{}"));List<Event> out=new ArrayList<>();MagicDates dates=new MagicDates();
        boolean enabled=p.getBoolean("enabled",true),team=p.getBoolean("team",false);Set<Long> available=new HashSet<>();
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;long id=o.optLong("id");available.add(id);String k=key(o),s=o.optString("status"),type=o.optString("type"),assignee=o.optString("assignedUid493");JSONObject st=states.optJSONObject(k);long since=st==null?now:st.optLong("since",now);
            long manual=local.getLong("remTime35_"+id,0);if(manual>0){String saved=local.getString("remKey482_"+id,"");if(saved.isEmpty()||saved.equals("local_"+id)&&!k.startsWith("local_")){local.edit().putString("remKey482_"+id,k).apply();saved=k;}if(!saved.equals(k)){local.edit().remove("remTime35_"+id).remove("remText35_"+id).remove("remKey482_"+id).apply();manual=0;}}
            if(enabled&&p.getBoolean("manual",true)&&manual>0){String txt=local.getString("remText35_"+id,"Позвонить клиенту");out.add(new Event(o,"manual",k+":manual:"+manual,txt.isEmpty()?"Связаться с клиентом":txt,manual));}
            if(!enabled||MagicReminderPolicy.closed(s)||(owner(c)&&!team&&!assignee.isEmpty()&&!u.equals(assignee)))continue;
            Date date=dates.parse(o.optString("date"));long visit=date==null||!o.optString("date").contains(":")?0:date.getTime();
            long soon=MagicReminderPolicy.due(1,p.getInt("minutes1",15),visit,since);
            for(int j=0;j<5;j++){if(!p.getBoolean("kind"+j,true)||!MagicReminderPolicy.eligible(j,s,type))continue;long due=MagicReminderPolicy.due(j,p.getInt("minutes"+j,MagicReminderPolicy.DEFAULTS[j]),visit,since);if(due<=0||j==0&&p.getBoolean("kind1",true)&&soon<=due||MagicReminderPolicy.expired(j,now,visit,due,p.getBoolean("kind1",true)?soon:0))continue;
                String signature=k+":"+MagicReminderPolicy.KINDS[j]+":"+(j<3?visit:since)+":"+assignee;out.add(new Event(o,MagicReminderPolicy.KINDS[j],signature,MagicReminderPolicy.LABELS[j],due));}
        }
        // Removed/reassigned-away orders cannot retain manual reminders.
        SharedPreferences.Editor edit=local.edit();boolean changed=false;for(String k:local.getAll().keySet())if(k.startsWith("remTime35_"))try{long id=Long.parseLong(k.substring(10));if(!available.contains(id)){edit.remove(k).remove("remText35_"+id).remove("remKey482_"+id);changed=true;}}catch(Exception ignored){}if(changed)edit.apply();return out;
    }
    static synchronized void refresh(Context c){String u=uid(c);if(!allowed(c,u)){stop(c);return;}SharedPreferences p=settings(c,u);if(!p.contains("snapshot"))return;try{
        long now=System.currentTimeMillis(),next=Long.MAX_VALUE;List<Event> events=events(c,u,now);JSONObject delivered=object(p.getString("delivered","{}")),snoozed=object(p.getString("snoozed","{}")),shown=object(p.getString("shown","{}"));JSONObject newDelivered=new JSONObject(),newSnoozed=new JSONObject(),newShown=new JSONObject();Set<String> valid=new HashSet<>();Set<String> currentKeys=map(array(p.getString("snapshot","[]"))).keySet();Iterator<String> deliveredKeys=delivered.keys();while(deliveredKeys.hasNext()){String sig=deliveredKeys.next();int colon=sig.indexOf(':');if(colon>0&&currentKeys.contains(sig.substring(0,colon)))newDelivered.put(sig,true);}ArrayList<Event> post=new ArrayList<>();boolean perm=permitted(c);channel(c);
        for(Event e:events){String sig=e.signature;valid.add(sig);if(shown.has(sig))newShown.put(sig,shown.get(sig));long snooze=snoozed.optLong(sig,0);if(snooze>0)newSnoozed.put(sig,snooze);if(delivered.has(sig))newDelivered.put(sig,true);
            if(delivered.has(sig)&&snooze==0)continue;long due=snooze>0?snooze:e.due;
            due=MagicReminderPolicy.quietUntil(due,p.getBoolean("quiet",true),p.getInt("quietStart",1320),p.getInt("quietEnd",480),ZoneId.systemDefault());
            if(due<=now)due=MagicReminderPolicy.quietUntil(now,p.getBoolean("quiet",true),p.getInt("quietStart",1320),p.getInt("quietEnd",480),ZoneId.systemDefault());
            if(due<=now&&perm){newDelivered.put(sig,true);newSnoozed.remove(sig);newShown.put(sig,sig.hashCode());post.add(e);}else if(due>now)next=Math.min(next,due);
        }
        NotificationManager nm=c.getSystemService(NotificationManager.class);Iterator<String> it=shown.keys();while(it.hasNext()){String sig=it.next();if(!valid.contains(sig))nm.cancel(TAG,shown.optInt(sig));}
        if(!p.edit().putString("delivered",newDelivered.toString()).putString("snoozed",newSnoozed.toString()).putString("shown",newShown.toString()).commit())return;
        for(Event e:post)notify(c,u,e);
        AlarmManager am=c.getSystemService(AlarmManager.class);PendingIntent pi=tick(c,u);am.cancel(pi);if(next!=Long.MAX_VALUE){try{if(Build.VERSION.SDK_INT<31||am.canScheduleExactAlarms())am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);}catch(SecurityException e){am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);}}
    }catch(Exception e){log(e);}}
    private static void notify(Context c,String uid,Event e){if(!allowed(c,uid)||!permitted(c))return;JSONObject o=e.order;long id=o.optLong("id");String key=key(o);Intent i=new Intent(c,MainActivity.class).setData(Uri.parse("masterpro://reminder482/"+uid+"/"+key)).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("scope48",ReminderReceiver.scope(c)).putExtra("remAccount482",uid).putExtra("remKey482",key).putExtra("remOrder35",id);
        PendingIntent open=PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);String body="Заказ №"+id+" · "+o.optString("date")+"\n"+o.optString("address")+" · "+o.optString("device")+"\n"+o.optString("problem");
        Notification.Builder b=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(e.title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Мастер PRO").setContentText("Напоминание по заказу").build());
        for(int m:new int[]{15,30,60}){Intent si=new Intent(c,ReminderReceiver.class).setAction(SNOOZE).setData(Uri.parse("masterpro://snooze482/"+uid+"/"+Uri.encode(e.signature)+"/"+m)).putExtra("uid482",uid).putExtra("signature482",e.signature).putExtra("minutes482",m);b.addAction(new Notification.Action.Builder(null,"+"+m+" мин",PendingIntent.getBroadcast(c,0,si,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE)).build());}
        c.getSystemService(NotificationManager.class).notify(TAG,e.signature.hashCode(),b.build());
    }
    static synchronized void receive(Context c,Intent i){String u=i.getStringExtra("uid482");if(u==null||!allowed(c,u)||!u.equals(uid(c)))return;if(SNOOZE.equals(i.getAction())){String sig=i.getStringExtra("signature482");int m=i.getIntExtra("minutes482",0);if(sig==null||(m!=15&&m!=30&&m!=60))return;SharedPreferences p=settings(c,u);try{boolean valid=false;for(Event e:events(c,u,System.currentTimeMillis()))if(sig.equals(e.signature)){valid=true;break;}if(!valid)return;JSONObject s=object(p.getString("snoozed","{}"));s.put(sig,System.currentTimeMillis()+m*MagicReminderPolicy.MIN);p.edit().putString("snoozed",s.toString()).commit();c.getSystemService(NotificationManager.class).cancel(TAG,sig.hashCode());}catch(Exception e){log(e);}}refresh(c);}
    private static void log(Exception e){android.util.Log.w("MagicReminder482","Reminder scheduling failed",e);}
}
