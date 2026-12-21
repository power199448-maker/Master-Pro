package com.masterpro.app;

import android.app.*;
import android.content.*;
import android.os.Build;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.util.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public class ChatPushService413 extends FirebaseMessagingService {
    static final String CHANNEL="mp_chat_messages_413";
    static final String ROOM="mp_push_room_413", ACCOUNT="mp_push_account_413";
    private static final String ENDPOINT="https://masterpro-notifications.power199448.workers.dev/notify";
    static void channel(Context c){
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(nm==null)return;
        NotificationChannel channel=new NotificationChannel(CHANNEL,"Сообщения Мастер PRO",NotificationManager.IMPORTANCE_HIGH);
        channel.enableVibration(true);channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);nm.createNotificationChannel(channel);
    }
    static boolean allowed(Context c,String uid){
        android.content.SharedPreferences p=c.getSharedPreferences("masterpro_cloud48",0);
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        return u!=null&&uid.equals(u.getUid())&&uid.equals(p.getString("activeUid48",""))&&p.getBoolean("accessOk48",false);
    }
    private static void record(Context c,String uid,String type,String status){
        if(!allowed(c,uid))return;
        c.getSharedPreferences("mp_push413",0).edit().putString(uid+":"+type,status).putLong(uid+":"+type+":at",System.currentTimeMillis()).apply();
    }
    static String diagnostics(Context c,String uid){
        android.content.SharedPreferences p=c.getSharedPreferences("mp_push413",0);
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        NotificationChannel ch=nm==null?null:nm.getNotificationChannel(CHANNEL);
        boolean enabled=nm!=null&&nm.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);
        StringBuilder b=new StringBuilder("Уведомления Android: "+(enabled?"разрешены":"отключены"));
        for(String[] row:new String[][]{{"registration","Регистрация устройства"},{"relay","Последняя отправка на сервер"},{"received","Последнее входящее уведомление"}}){
            long at=p.getLong(uid+":"+row[0]+":at",0);
            b.append("\n\n").append(row[1]).append(": ").append(p.getString(uid+":"+row[0],"Нет сведений"));
            if(at>0)b.append("\n").append(android.text.format.DateFormat.format("dd.MM HH:mm:ss",at));
        }
        return b.append("\n\nОтвет сервера не гарантирует доставку на телефон получателя.").toString();
    }
    private static final MagicCore4350.InFlight registration4350=new MagicCore4350.InFlight();
    static void register(Context c,String uid){
        Context app=c.getApplicationContext();channel(app);MagicWebPush43610.channel(app);MagicReviewPush4390.channel(app);
        if(!allowed(app,uid))return;
        Object ticket=registration4350.begin(uid,android.os.SystemClock.elapsedRealtime(),30000L);
        if(ticket==null)return;
        Runnable finished=()->registration4350.finish(ticket);
        try{FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task->{
            if(task.isSuccessful())save(app,uid,task.getResult(),finished);
            else{try{record(app,uid,"registration","Не удалось получить токен");}finally{finished.run();}}
        });}catch(RuntimeException e){finished.run();record(app,uid,"registration","Не удалось получить токен");}
    }
    private static void save(Context c,String uid,String token,Runnable finished){
        try{
            if(!allowed(c,uid)||token==null||token.isEmpty()){finished.run();return;}
            android.content.SharedPreferences p=c.getSharedPreferences("mp_push413",0);
            if(uid.equals(p.getString("uid",""))&&token.equals(p.getString("token",""))&&System.currentTimeMillis()-p.getLong("registered",0)<3600000L){
                // Archive revokes the server token: a fresh local registration still requires a server read.
                FirebaseFirestore.getInstance().collection("workPushDevices413").document(uid).get(com.google.firebase.firestore.Source.SERVER).addOnCompleteListener(task->{
                    try{
                        if(task.isSuccessful()&&allowed(c,uid)&&(!task.getResult().exists()||!token.equals(task.getResult().getString("token")))){writeToken4241(c,uid,token,finished);return;}
                    }catch(RuntimeException e){record(c,uid,"registration","Сервер не подтвердил регистрацию");}
                    finished.run();
                });return;
            }
            writeToken4241(c,uid,token,finished);
        }catch(RuntimeException e){finished.run();record(c,uid,"registration","Сервер не подтвердил регистрацию");}
    }
    private static void writeToken4241(Context c,String uid,String token,Runnable finished){
        if(!allowed(c,uid)){finished.run();return;}
        android.content.SharedPreferences p=c.getSharedPreferences("mp_push413",0);
        Map<String,Object> data=new HashMap<>();data.put("token",token);
        FirebaseFirestore.getInstance().collection("workPushDevices413").document(uid).set(data).addOnCompleteListener(task->{
            try{if(task.isSuccessful()){if(allowed(c,uid)){p.edit().putString("uid",uid).putString("token",token).putLong("registered",System.currentTimeMillis()).apply();record(c,uid,"registration","Сервер подтвердил регистрацию");}}else record(c,uid,"registration","Сервер не подтвердил регистрацию");}finally{finished.run();}
        });
    }
    @Override public void onNewToken(String token){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();if(u!=null)save(this,u.getUid(),token,()->{});}
    static void dispatch(Context c,String uid,String room,String messageId){
        if(room!=null&&room.startsWith("g4217_"))return; // Existing relay has no group routing.
        Context app=c.getApplicationContext();FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        if(u==null||!allowed(app,uid))return;
        u.getIdToken(false).addOnSuccessListener(result->{String jwt=result.getToken();if(jwt==null||!allowed(app,uid))return;
            new Thread(()->{HttpURLConnection conn=null;try{
                conn=(HttpURLConnection)new URL(ENDPOINT).openConnection();conn.setConnectTimeout(12000);conn.setReadTimeout(20000);conn.setRequestMethod("POST");conn.setDoOutput(true);conn.setRequestProperty("Authorization","Bearer "+jwt);conn.setRequestProperty("Content-Type","application/json");
                JSONObject payload=new JSONObject();payload.put("room",room);payload.put("messageId",messageId);
                try(OutputStream out=conn.getOutputStream()){out.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
                int status=conn.getResponseCode();record(app,uid,"relay",status>=200&&status<300?"Ответ HTTP "+status+" (доставка не подтверждена)":"Ошибка HTTP "+status);if(status<200||status>=300)android.util.Log.w("MasterPROPush","Relay status "+status);
            }catch(Exception e){record(app,uid,"relay","Нет подтверждения от сервера");android.util.Log.w("MasterPROPush","Relay unavailable");}finally{if(conn!=null)conn.disconnect();}},"mp-chat-push").start();
        }).addOnFailureListener(e->record(app,uid,"relay","Не удалось получить авторизацию"));
    }
    static void dispatchOrder274(Context c,String uid,String owner,String id,String event){
        Context app=c.getApplicationContext();FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        if(u==null||!allowed(app,uid))return;
        u.getIdToken(false).addOnSuccessListener(result->{String jwt=result.getToken();if(jwt==null||!allowed(app,uid))return;
            new Thread(()->{HttpURLConnection conn=null;try{
                conn=(HttpURLConnection)new URL(ENDPOINT.replace("/notify","/notify-order")).openConnection();conn.setConnectTimeout(12000);conn.setReadTimeout(20000);conn.setRequestMethod("POST");conn.setDoOutput(true);conn.setRequestProperty("Authorization","Bearer "+jwt);conn.setRequestProperty("Content-Type","application/json");
                JSONObject payload=new JSONObject();payload.put("actor",uid);payload.put("owner",owner);payload.put("orderId",id);payload.put("eventId",event);
                try(OutputStream out=conn.getOutputStream()){out.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
                int status=conn.getResponseCode();record(app,uid,"relay",status>=200&&status<300?"Заказы: HTTP "+status+" (доставка не подтверждена)":"Заказы: ошибка HTTP "+status);
            }catch(Exception e){record(app,uid,"relay","Заказы: нет подтверждения от сервера");}finally{if(conn!=null)conn.disconnect();}},"mp-order-push").start();
        }).addOnFailureListener(e->record(app,uid,"relay","Заказы: не удалось получить авторизацию"));
    }
    private void orderPush274(Map<String,String> d){
        String uid=d.get("recipient"),owner=d.get("owner"),id=d.get("orderId"),kind=d.get("eventKind");
        if(uid==null||owner==null||id==null||!id.matches("[0-9a-f-]{36}")||!owner.matches("[A-Za-z0-9_-]{1,128}")||!Arrays.asList("assignment","status","closed","details").contains(kind)||!allowed(this,uid))return;
        long rev;try{rev=Long.parseLong(d.get("revision"));if(rev<1)return;}catch(Exception e){return;}
        boolean isOwner=uid.equals(owner);String price=d.get("price"),cost=d.get("cost");
        try{
            // Revalidate access at reception; delayed pushes must not expose a revoked assignment.
            FirebaseFirestore db=FirebaseFirestore.getInstance();
            com.google.firebase.firestore.DocumentReference order=db.collection(isOwner?"ownerData":"teamOrders").document(uid).collection("orders").document(id);
            com.google.firebase.firestore.DocumentSnapshot doc=com.google.android.gms.tasks.Tasks.await(order.get(com.google.firebase.firestore.Source.SERVER),5,java.util.concurrent.TimeUnit.SECONDS);
            MagicSmartReminder.confirmedOrder(this,uid,isOwner,doc);MagicLiveWidgets.invalidateFinance(this,uid);
            if(!doc.exists()||Boolean.TRUE.equals(doc.getBoolean("deleted"))||(!isOwner&&!owner.equals(doc.getString("ownerUid"))))return;
            Long current=doc.getLong("revision");if(current==null||current<rev)return;
            if(!isOwner){
                // A permission may have changed between FCM submission and reception.
                if(price!=null&&!price.isEmpty()&&!orderMoneyReadable274(order,"price"))price="";
                if(cost!=null&&!cost.isEmpty()&&!orderMoneyReadable274(order,"cost"))cost="";
            }
        }catch(Exception e){return;}
        if(!allowed(this,uid))return;
        if("details".equals(kind)&&!"true".equals(d.get("hasDetails"))&&(price==null||price.isEmpty())&&(cost==null||cost.isEmpty()))return;
        String body=d.get("body"),title=d.get("title");if(body==null||title==null)return;
        if(price!=null&&!price.isEmpty())body+="\n"+price;
        if(cost!=null&&!cost.isEmpty())body+="\n"+cost;
        try{
            JSONObject event=new JSONObject().put("event",id+":"+rev+":"+kind).put("order",id).put("title",title).put("body",body).put("time",System.currentTimeMillis()).put("kind",kind).put("read",false).put("push274",true);
            NotificationWorker.acceptPush274(this,uid,event);record(this,uid,"received","Заказы: передано системе Android (если разрешено)");
        }catch(Exception e){android.util.Log.w("MasterPROPush","Invalid order event");}
    }
    private boolean orderMoneyReadable274(com.google.firebase.firestore.DocumentReference order,String kind){
        try{return com.google.android.gms.tasks.Tasks.await(order.collection("finance496").document(kind).get(com.google.firebase.firestore.Source.SERVER),3,java.util.concurrent.TimeUnit.SECONDS).exists();}catch(Exception e){return false;}
    }
    @Override public void onMessageReceived(RemoteMessage message){
        Map<String,String> d=message.getData();if(MagicReviewPush4390.KIND.equals(d.get("kind"))){MagicReviewPush4390.receive(this,d);return;}if(MagicWebPush43610.KIND.equals(d.get("kind"))){MagicWebPush43610.receive(this,d);return;}if("order274".equals(d.get("kind"))){orderPush274(d);return;}String uid=d.get("recipient"),room=d.get("room"),id=d.get("messageId");
        if(!"chat413".equals(d.get("kind"))||uid==null||room==null||id==null||!allowed(this,uid))return;
        MagicLiveWidgets.invalidateChats(this,uid);
        android.content.SharedPreferences chatSettings=getSharedPreferences("chatNotify421",MODE_PRIVATE);String chatKey=uid+":"+room;if(chatSettings.getLong(chatKey,0)>System.currentTimeMillis())return;
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
        channel(this);NotificationManager nm=getSystemService(NotificationManager.class);if(nm==null||!nm.areNotificationsEnabled())return;
        String title=d.get("title"),body=d.get("body");if(title==null)title="Мастер PRO";if(body==null)body="Новое сообщение";if(!chatSettings.getBoolean(chatKey+":preview",true)){title="Мастер PRO";body="Новое сообщение";}
        // FCM relay is unchanged. Read the exact message, never trust a client-supplied push flag.
        // FirebaseMessagingService invokes this callback on a worker thread.
        boolean silent=true;long soundAt493=0;
        try {
            com.google.firebase.firestore.DocumentSnapshot doc=com.google.android.gms.tasks.Tasks.await(
                FirebaseFirestore.getInstance().collection("workChats411").document(room).collection("messages").document(id).get(com.google.firebase.firestore.Source.SERVER),4,java.util.concurrent.TimeUnit.SECONDS);
            if(!doc.exists()||Boolean.TRUE.equals(doc.getBoolean("deleted")))return;
            silent=Boolean.TRUE.equals(doc.getBoolean("silent4215"));com.google.firebase.Timestamp at=doc.getTimestamp("at");if(at!=null)soundAt493=at.toDate().getTime();
        }catch(Exception error){
            // A denied server read (including archived accounts) must not expose a queued push.
            Throwable cause=error;while(cause!=null){if(cause instanceof com.google.firebase.firestore.FirebaseFirestoreException){com.google.firebase.firestore.FirebaseFirestoreException.Code code=((com.google.firebase.firestore.FirebaseFirestoreException)cause).getCode();if(code==com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED||code==com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAUTHENTICATED)return;}Throwable next=cause.getCause();if(next==cause)break;cause=next;}
            // Transient network errors retain the existing quiet fallback.
        }
        if(!allowed(this,uid)||chatSettings.getLong(chatKey,0)>System.currentTimeMillis())return;
        if(MagicChatSound493.interceptPush(this,uid,room,id,soundAt493,silent))return;
        boolean sound=!silent&&chatSettings.getBoolean(chatKey+":sound",true),vibration=!silent&&chatSettings.getBoolean(chatKey+":vibration",true);String selectedChannel=CHANNEL;if(!sound||!vibration){selectedChannel="mp_chat_421_"+(sound?"sound":"quiet")+"_"+(vibration?"vibrate":"still");NotificationChannel custom=new NotificationChannel(selectedChannel,"Чаты: "+(sound?"звук":"без звука")+", "+(vibration?"вибрация":"без вибрации"),NotificationManager.IMPORTANCE_HIGH);custom.enableVibration(vibration);if(!sound)custom.setSound(null,null);custom.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);nm.createNotificationChannel(custom);}
        Intent intent=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(ROOM,room).putExtra(ACCOUNT,uid);
        int req=(uid+":"+room).hashCode()&0x7fffffff;
        PendingIntent pi=PendingIntent.getActivity(this,req,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification publicNotice=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_notify_chat).setContentTitle("Мастер PRO").setContentText("Новое сообщение").build();
        Notification n=new Notification.Builder(this,selectedChannel).setOnlyAlertOnce(true).setSmallIcon(android.R.drawable.stat_notify_chat).setContentTitle(title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(pi).setAutoCancel(true).setCategory(Notification.CATEGORY_MESSAGE).setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicNotice).build();
        // Identical message ID replaces, rather than duplicates, an existing notification.
        nm.notify("chat413:"+uid+":"+id,0,n);record(this,uid,"received","Передано системе Android");
    }
}
