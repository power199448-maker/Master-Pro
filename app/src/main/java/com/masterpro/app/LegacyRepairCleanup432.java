package com.masterpro.app;
import android.app.NotificationManager;
import android.content.Context;
import java.io.File;
/** One-time upgrade cleanup. Keep previously captured order photos intact. */
final class LegacyRepairCleanup432 {
    private LegacyRepairCleanup432(){}
    static synchronized void run(Context c){
        android.content.SharedPreferences state=c.getSharedPreferences("mp_cleanup4340",Context.MODE_PRIVATE);
        if(state.getBoolean("repair432",false))return;
        boolean complete=true;
        try{NotificationManager nm=c.getSystemService(NotificationManager.class);if(nm!=null){nm.cancel(429900);nm.deleteNotificationChannel("live_order_499");}}catch(Exception ignored){complete=false;}
        try{File dir=new File(c.getApplicationInfo().dataDir,"shared_prefs");File[] files=dir.listFiles((d,n)->n.startsWith("mp_live499_")&&n.endsWith(".xml"));if(files==null&&dir.exists())complete=false;if(files!=null)for(File file:files){String name=file.getName();if(!c.getSharedPreferences(name.substring(0,name.length()-4),Context.MODE_PRIVATE).edit().remove("liveOrder499").commit())complete=false;}}catch(Exception ignored){complete=false;}
        if(complete)state.edit().putBoolean("repair432",true).apply();
    }
}
