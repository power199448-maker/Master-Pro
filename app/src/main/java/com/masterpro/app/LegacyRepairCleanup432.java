package com.masterpro.app;
import android.app.NotificationManager;
import android.content.Context;
import java.io.File;
/** One-time upgrade cleanup. Keep previously captured order photos intact. */
final class LegacyRepairCleanup432 {
    private LegacyRepairCleanup432(){}
    static void run(Context c){
        try{NotificationManager nm=c.getSystemService(NotificationManager.class);if(nm!=null){nm.cancel(429900);nm.deleteNotificationChannel("live_order_499");}}catch(Exception ignored){}
        try{File dir=new File(c.getApplicationInfo().dataDir,"shared_prefs");File[] files=dir.listFiles((d,n)->n.startsWith("mp_live499_")&&n.endsWith(".xml"));if(files!=null)for(File file:files){String name=file.getName();c.getSharedPreferences(name.substring(0,name.length()-4),Context.MODE_PRIVATE).edit().remove("liveOrder499").apply();}}catch(Exception ignored){}
    }
}
