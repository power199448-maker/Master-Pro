package com.masterpro.app;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;
import org.json.*;
import java.time.*;
import java.util.*;

/** Eight read-only Android home widgets; no cloud requests or accounting mutations. */
public class MagicLiveWidgets extends AppWidgetProvider {
    static final String ACTION="com.masterpro.app.WIDGET_OPEN", TICK="com.masterpro.app.WIDGET_TICK";
    static final String[] NAMES={"Ближайший заказ","Финансы сегодня","Заработок","Ближайший выезд","Активные заказы","Непрочитанные чаты","Рабочая панель","Быстрый доступ"};
    static final Class<?>[] TYPES={Next.class,Finance.class,MiniIncome.class,MiniNext.class,MiniOrders.class,MiniChats.class,Dashboard.class,Quick.class};
    public static class Next extends MagicLiveWidgets {} public static class Finance extends MagicLiveWidgets {}
    public static class MiniIncome extends MagicLiveWidgets {} public static class MiniNext extends MagicLiveWidgets {}
    public static class MiniOrders extends MagicLiveWidgets {} public static class MiniChats extends MagicLiveWidgets {}
    public static class Dashboard extends MagicLiveWidgets {} public static class Quick extends MagicLiveWidgets {}
    public static class Clock extends android.content.BroadcastReceiver { @Override public void onReceive(Context c,Intent i){refresh(c);} }
    private static final MagicDates DATES=new MagicDates();
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("mp_widgets490",Context.MODE_PRIVATE);}
    static int kind(Context c,int id){AppWidgetProviderInfo i=AppWidgetManager.getInstance(c).getAppWidgetInfo(id);if(i==null)return -1;for(int k=0;k<TYPES.length;k++)if(new ComponentName(c,TYPES[k]).equals(i.provider))return k;return -1;}
    private static long installedCheck=-10000; private static boolean installedValue;
    static synchronized boolean installed(Context c){long now=SystemClock.elapsedRealtime();if(now-installedCheck<5000)return installedValue;installedCheck=now;AppWidgetManager m=AppWidgetManager.getInstance(c);installedValue=false;for(Class<?> cls:TYPES)if(m.getAppWidgetIds(new ComponentName(c,cls)).length>0){installedValue=true;break;}return installedValue;}
    private static synchronized void widgetSetChanged(){installedCheck=-10000;}
    static boolean access(Context c){String uid=MagicSmartReminder.uid(c);return !uid.equals(prefs(c).getString("blockedUid","!"))&&MagicSmartReminder.allowed(c,uid);}
    static synchronized void block(Context c,String uid){if(!uid.isEmpty()&&uid.equals(MagicSmartReminder.uid(c))){prefs(c).edit().putString("blockedUid",uid).remove("finance").remove("nonce").apply();refresh(c);}}
    static synchronized void unblock(Context c,String uid){if(uid.equals(prefs(c).getString("blockedUid","!"))){prefs(c).edit().remove("blockedUid").apply();refresh(c);}}
    private static synchronized String nonce(Context c){String token=prefs(c).getString("nonce","");if(token.isEmpty()){token=java.util.UUID.randomUUID().toString();prefs(c).edit().putString("nonce",token).apply();}return token;}
    static boolean validIntent(Context c,Intent i){String n=prefs(c).getString("nonce","");return !n.isEmpty()&&n.equals(i.getStringExtra("widgetToken490"));}
    static String key(JSONObject o){String k=o.optString("cloudId49");if(k.isEmpty())k=o.optString("key");return k.isEmpty()?"local_"+o.optLong("id"):k;}
    static JSONObject snapshot(Context c){JSONObject s=MagicSmartReminder.object(prefs(c).getString("finance","{}"));return access(c)&&MagicSmartReminder.uid(c).equals(s.optString("uid"))&&ReminderReceiver.scope(c).equals(s.optString("scope"))?s:new JSONObject();}
    static synchronized void publish(Context c,String uid,String scope,String income,String share,int count,int unread,boolean canCreate){
        if(!installed(c)||!access(c)||!uid.equals(MagicSmartReminder.uid(c))||!scope.equals(ReminderReceiver.scope(c)))return;
        try{JSONObject s=new JSONObject().put("uid",uid).put("scope",scope).put("at",System.currentTimeMillis()).put("income",income).put("share",share).put("count",count).put("unread",unread).put("create",canCreate);prefs(c).edit().putString("finance",s.toString()).apply();refresh(c);}catch(JSONException ignored){}
    }
    static synchronized void invalidateFinance(Context c,String uid){if(!installed(c)||!uid.equals(MagicSmartReminder.uid(c)))return;prefs(c).edit().remove("finance").apply();refresh(c);}
    static synchronized void invalidateChats(Context c,String uid){if(!installed(c)||!uid.equals(MagicSmartReminder.uid(c)))return;JSONObject s=snapshot(c);try{s.put("unread",-1);prefs(c).edit().putString("finance",s.toString()).apply();}catch(JSONException ignored){}refresh(c);}
    static synchronized void clear(Context c){prefs(c).edit().remove("finance").remove("nonce").apply();renderAll(c,false);schedule(c,false);}
    static synchronized void refresh(Context c){if(!installed(c)){schedule(c,false);return;}boolean a=access(c);if(!a)prefs(c).edit().remove("finance").apply();renderAll(c,a);schedule(c,a);}
    private static void renderAll(Context c,boolean access){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int k=0;k<TYPES.length;k++)for(int id:m.getAppWidgetIds(new ComponentName(c,TYPES[k])))try{render(c,m,id,k,access);}catch(Exception e){android.util.Log.w("MagicWidgets","Widget rendering failed",e);}}
    static void update(Context c,int id){widgetSetChanged();int k=kind(c,id);if(k>=0){try{render(c,AppWidgetManager.getInstance(c),id,k,access(c));schedule(c,access(c));}catch(Exception e){android.util.Log.w("MagicWidgets","Widget update failed",e);}}}
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){widgetSetChanged();refresh(c);}
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,android.os.Bundle b){update(c,id);}
    @Override public void onDeleted(Context c,int[] ids){widgetSetChanged();SharedPreferences.Editor e=prefs(c).edit();for(int id:ids)for(String suffix:new String[]{"theme","details","money","secondary","consentUid"})e.remove(id+":"+suffix);e.apply();if(!installed(c))clear(c);}
    @Override public void onDisabled(Context c){widgetSetChanged();if(!installed(c))clear(c);}
    private static PendingIntent clock(Context c){return PendingIntent.getBroadcast(c,490,new Intent(c,Clock.class).setAction(TICK),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private static void schedule(Context c,boolean allowed){AlarmManager a=c.getSystemService(AlarmManager.class);if(a==null)return;PendingIntent p=clock(c);a.cancel(p);if(!allowed||!installed(c))return;
        long now=System.currentTimeMillis(),next=now+30*60*1000L;ZoneId z=ZoneId.systemDefault();next=Math.min(next,LocalDate.now(z).plusDays(1).atStartOfDay(z).toInstant().toEpochMilli());
        JSONObject s=snapshot(c);long at=s.optLong("at");if(MagicWidgetPolicy.fresh(at,now))next=Math.min(next,at+MagicWidgetPolicy.FRESH_MS);
        if(!MagicSmartReminder.owner(c)){try{String uid=MagicSmartReminder.uid(c);byte[] b=java.security.MessageDigest.getInstance("SHA-256").digest(uid.getBytes(java.nio.charset.StandardCharsets.UTF_8));StringBuilder h=new StringBuilder();for(byte v:b)h.append(String.format(Locale.ROOT,"%02x",v&255));JSONObject lease=MagicSmartReminder.object(c.getSharedPreferences("masterpro_cloud48",0).getString("lease493_"+h,"{}"));long left=lease.optLong("deadline")-SystemClock.elapsedRealtime();next=Math.min(next,now+Math.max(1000,left));}catch(Exception ignored){}}
        try{if(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms())a.setExactAndAllowWhileIdle(AlarmManager.RTC,next,p);else a.setAndAllowWhileIdle(AlarmManager.RTC,next,p);}catch(Exception ignored){try{a.setAndAllowWhileIdle(AlarmManager.RTC,next,p);}catch(Exception e){android.util.Log.w("MagicWidgets","Clock unavailable",e);}}
    }
    static JSONArray orderSnapshot(Context c){if(!access(c))return new JSONArray();SharedPreferences p=MagicSmartReminder.settings(c,MagicSmartReminder.uid(c));return ReminderReceiver.scope(c).equals(p.getString("snapshotScope490",""))?MagicSmartReminder.array(p.getString("snapshot","[]")):new JSONArray();}
    static boolean orderAvailable(Context c,String k,long id){JSONArray a=orderSnapshot(c);for(int j=0;j<a.length();j++){JSONObject o=a.optJSONObject(j);if(o!=null&&MagicWidgetPolicy.matches(k,key(o),id,o.optLong("id")))return true;}return false;}
    private static final class Schedule {
        int active,done; boolean known,datesKnown=true; final ArrayList<JSONObject> next=new ArrayList<>();
        Schedule(Context c,boolean allowed,long now){if(!allowed)return;SharedPreferences p=MagicSmartReminder.settings(c,MagicSmartReminder.uid(c));known=p.contains("snapshot")&&ReminderReceiver.scope(c).equals(p.getString("snapshotScope490",""));JSONArray a=orderSnapshot(c);ArrayList<JSONObject> overdue=new ArrayList<>();ZoneId z=ZoneId.systemDefault();
            for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;String status=o.optString("status");if(!MagicClosure4243.isClosed(status))active++;if("Выполнен".equals(status)&&!o.has("completedAt"))datesKnown=false;if("Выполнен".equals(status)&&MagicWidgetPolicy.sameDay(o.optLong("completedAt"),now,z))done++;Date d=DATES.parse(o.optString("date"));if(d==null)continue;if(MagicWidgetPolicy.upcoming(status,d.getTime(),now))next.add(o);else if(MagicWidgetPolicy.pending(status,d.getTime(),now))overdue.add(o);}
            Comparator<JSONObject> cmp=Comparator.comparingLong(o->DATES.parse(o.optString("date")).getTime());next.sort(cmp);overdue.sort(cmp.reversed());if(next.isEmpty())next.addAll(overdue);
        }
    }
    private static int color(int theme,int light,int dark,int black,int blue){return new int[]{light,dark,black,blue}[Math.max(0,Math.min(3,theme))];}
    private static void text(RemoteViews v,int id,String s,int color){v.setTextViewText(id,s);v.setTextColor(id,color);}
    private static void visible(RemoteViews v,int id,boolean show){v.setViewVisibility(id,show?View.VISIBLE:View.GONE);}
    private static PendingIntent open(Context c,int widget,String action,JSONObject o){String uid=MagicSmartReminder.uid(c),token=nonce(c);Intent i=new Intent(c,MainActivity.class).setAction(ACTION).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).setData(new Uri.Builder().scheme("masterpro").authority("widget").appendPath(token).appendPath(String.valueOf(widget)).appendPath(action).appendPath(o==null?"none":key(o)).build()).putExtra("widgetToken490",token).putExtra("widgetAction490",action).putExtra("widgetUid490",uid).putExtra("widgetScope490",ReminderReceiver.scope(c));if(o!=null)i.putExtra("widgetKey490",key(o)).putExtra("widgetOrder490",o.optLong("id"));return PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private static PendingIntent config(Context c,int id){Intent i=new Intent(c,MagicWidgetSettings.class).setData(Uri.parse("masterpro://widget-config/"+id)).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id);return PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private static final int[] BUTTONS={R.id.widget_action1,R.id.widget_action2,R.id.widget_action3,R.id.widget_action4};
    private static void button(Context c,RemoteViews v,int id,int n,String label,String action,JSONObject o,int fg){int view=BUTTONS[n];visible(v,view,true);text(v,view,label,fg);v.setOnClickPendingIntent(view,open(c,id,action,o));}
    private static String when(JSONObject o,long now){Date d=DATES.parse(o.optString("date"));if(d==null)return "Дата не указана";return MagicDates.visitLabel478(d,new Date(now),TimeZone.getDefault())+" · "+DATES.format480(d,"HH:mm");}
    private static String detail(JSONObject o,boolean show){if(!show)return "Откройте заказ";String a=o.optString("address").trim();return a.isEmpty()?o.optString("type","Заказ"):a;}
    private static String info(JSONObject o,boolean show){return show?(o.optString("device")+" · "+o.optString("problem")).replaceAll("^ · | · $", ""):"Данные клиента скрыты";}
    private static void render(Context c,AppWidgetManager m,int id,int k,boolean allowed){
        SharedPreferences p=prefs(c);int theme=Math.max(0,Math.min(3,p.getInt(id+":theme",1)));boolean consent=MagicSmartReminder.uid(c).equals(p.getString(id+":consentUid","!"));boolean details=consent&&p.getBoolean(id+":details",false),money=consent&&p.getBoolean(id+":money",false),secondary=p.getBoolean(id+":secondary",true);long now=System.currentTimeMillis();
        int fg=color(theme,0xff202124,0xfff5f7ff,0xffffffff,0xffffffff),muted=color(theme,0xff626e81,0xffaebfd9,0xffb8b8b8,0xffd5e6ff),accent=color(theme,0xff28569a,0xff86b4ff,0xffa3c7ff,0xffd5e6ff),green=color(theme,0xff15803d,0xff6ee7a0,0xff6ee7a0,0xffa7f3d0);
        int[][] layouts={{R.layout.magic_widget_wide_light,R.layout.magic_widget_wide,R.layout.magic_widget_wide_amoled,R.layout.magic_widget_wide_blue},{R.layout.magic_widget_mini_light,R.layout.magic_widget_mini,R.layout.magic_widget_mini_amoled,R.layout.magic_widget_mini_blue},{R.layout.magic_widget_dashboard_light,R.layout.magic_widget_dashboard,R.layout.magic_widget_dashboard_amoled,R.layout.magic_widget_dashboard_blue},{R.layout.magic_widget_quick_light,R.layout.magic_widget_quick,R.layout.magic_widget_quick_amoled,R.layout.magic_widget_quick_blue}};
        RemoteViews v=new RemoteViews(c.getPackageName(),layouts[k==7?3:k>=2&&k<=5?1:k==6?2:0][theme]);text(v,R.id.widget_title,NAMES[k],accent);v.setTextColor(R.id.widget_config,accent);v.setOnClickPendingIntent(R.id.widget_config,config(c,id));v.setOnClickPendingIntent(R.id.widget_root,open(c,id,"home",null));
        if(k==7){button(c,v,id,0,allowed&&MagicSmartReminder.owner(c)?"＋ Создать":"Заказы",allowed&&MagicSmartReminder.owner(c)?"create":"orders",null,accent);button(c,v,id,1,"Сегодня","today",null,accent);button(c,v,id,2,"Чаты","chats",null,accent);button(c,v,id,3,"Финансы","finance",null,accent);m.updateAppWidget(id,v);return;}
        for(int b:BUTTONS)visible(v,b,false);visible(v,R.id.widget_buttons,false);for(int r:new int[]{R.id.widget_sub,R.id.widget_extra,R.id.widget_second,R.id.widget_second_sub})visible(v,r,false);
        text(v,R.id.widget_main,"—",fg);text(v,R.id.widget_footer,allowed?"Откройте Мастер PRO":"Войдите в Мастер PRO",muted);
        if(!allowed){m.updateAppWidget(id,v);return;}
        JSONObject s=snapshot(c);boolean fresh=MagicWidgetPolicy.fresh(s.optLong("at"),now)&&MagicWidgetPolicy.sameDay(s.optLong("at"),now,ZoneId.systemDefault());Schedule sc=new Schedule(c,true,now);JSONObject first=sc.next.isEmpty()?null:sc.next.get(0);
        String earned=MagicWidgetPolicy.finance(money&&fresh,s.optString("income"));String share=MagicWidgetPolicy.finance(money&&fresh,s.optString("share"));String stamp=fresh?"Сводка на "+DATES.format480(new Date(s.optLong("at")),"HH:mm"):"Откройте для обновления";
        long orderAt=MagicSmartReminder.settings(c,MagicSmartReminder.uid(c)).getLong("snapshotAt490",0);String orderStamp=orderAt>0?" · на "+DATES.format480(new Date(orderAt),"dd.MM HH:mm"):" · кэш";String count=fresh?String.valueOf(s.optInt("count",0)):sc.known&&sc.datesKnown?String.valueOf(sc.done):"—";String active=sc.known?String.valueOf(sc.active):"—";String financeNote=!money?"Суммы скрыты":stamp;int incomeColor=earned.startsWith("-")?color(theme,0xffb91c1c,0xffff9b97,0xffff9b97,0xffffc6c2):earned.equals("—")||earned.equals("Скрыто")||earned.equals("Нет данных")?muted:green;
        if(k==0||k==3){text(v,R.id.widget_main,first==null?(sc.known?"Нет выездов":"—"):DATES.format480(DATES.parse(first.optString("date")),"HH:mm"),fg);if(first!=null){visible(v,R.id.widget_sub,true);text(v,R.id.widget_sub,when(first,now),muted);visible(v,R.id.widget_extra,true);text(v,R.id.widget_extra,detail(first,details),fg);if(k==0&&secondary&&m.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,160)>=150){visible(v,R.id.widget_second,true);text(v,R.id.widget_second,info(first,details),muted);}v.setOnClickPendingIntent(R.id.widget_root,open(c,id,"order",first));if(k==0){visible(v,R.id.widget_buttons,true);button(c,v,id,0,"Звонок","call",first,accent);if("Выезд на дом".equals(first.optString("type")))button(c,v,id,1,"Маршрут","route",first,accent);button(c,v,id,2,"Заказ","order",first,accent);}text(v,R.id.widget_footer,(DATES.parse(first.optString("date")).getTime()<now?"Время прошло":"Ближайшая заявка")+orderStamp,muted);}else text(v,R.id.widget_footer,sc.known?"Активных: "+active:"Откройте приложение",muted);
        }else if(k==1||k==2){text(v,R.id.widget_main,earned,incomeColor);visible(v,R.id.widget_sub,true);text(v,R.id.widget_sub,"Чистый заработок сегодня",muted);if(k==1&&secondary){visible(v,R.id.widget_extra,true);text(v,R.id.widget_extra,(MagicSmartReminder.owner(c)?"От команды: ":"Владельцу: ")+share,accent);}visible(v,R.id.widget_second,true);text(v,R.id.widget_second,"Выполнено: "+count,fg);text(v,R.id.widget_footer,financeNote,muted);v.setOnClickPendingIntent(R.id.widget_root,open(c,id,"finance",null));
        }else if(k==4){text(v,R.id.widget_main,active,fg);visible(v,R.id.widget_sub,true);text(v,R.id.widget_sub,"Активные заявки",muted);text(v,R.id.widget_footer,"Сегодня выполнено: "+count+orderStamp,green);v.setOnClickPendingIntent(R.id.widget_root,open(c,id,"orders",null));
        }else if(k==5){int n=fresh?s.optInt("unread",-1):-1;text(v,R.id.widget_main,n<0?"—":String.valueOf(n),fg);visible(v,R.id.widget_sub,true);text(v,R.id.widget_sub,"Чаты с непрочитанным",muted);text(v,R.id.widget_footer,n<0?"Откройте чаты":"Открыть переписку",accent);v.setOnClickPendingIntent(R.id.widget_root,open(c,id,"chats",null));
        }else if(k==6){text(v,R.id.widget_main,earned,incomeColor);visible(v,R.id.widget_sub,true);text(v,R.id.widget_sub,"Сегодня выполнено: "+count+" · Активных: "+active,muted);visible(v,R.id.widget_extra,true);text(v,R.id.widget_extra,first==null?"Нет ближайших заявок":when(first,now)+" · "+detail(first,details),fg);v.setOnClickPendingIntent(R.id.widget_extra,open(c,id,first==null?"orders":"order",first));if(secondary&&sc.next.size()>1){JSONObject second=sc.next.get(1);visible(v,R.id.widget_second,true);text(v,R.id.widget_second,when(second,now)+" · "+detail(second,details),fg);v.setOnClickPendingIntent(R.id.widget_second,open(c,id,"order",second));}if(secondary){visible(v,R.id.widget_second_sub,true);text(v,R.id.widget_second_sub,(MagicSmartReminder.owner(c)?"От команды: ":"Владельцу: ")+share,accent);}visible(v,R.id.widget_buttons,true);button(c,v,id,0,MagicSmartReminder.owner(c)?"Создать":"Заказы",MagicSmartReminder.owner(c)?"create":"orders",null,accent);button(c,v,id,1,"Сегодня","today",null,accent);button(c,v,id,2,"Чаты","chats",null,accent);button(c,v,id,3,"Финансы","finance",null,accent);text(v,R.id.widget_footer,financeNote,muted);}
        m.updateAppWidget(id,v);
    }
}
