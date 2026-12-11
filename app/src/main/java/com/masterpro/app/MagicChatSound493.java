package com.masterpro.app;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/** Local chat clicks with per-account gain. Never changes system volume or requests audio focus. */
final class MagicChatSound493 {
    private static final MagicChatSoundPolicy493 policy=new MagicChatSoundPolicy493();
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static SoundPool pool;
    private static int outgoing,incoming;
    private static boolean outReady,inReady;
    private static long lastPlay=-1000;
    private static Runnable pending;
    static long begin(Context c,String a,String r){prepare(c.getApplicationContext());return policy.begin(a,r);}
    static void end(){policy.end();pending=null;}
    static long token(String a,String r){return policy.token(a,r);}
    static void suspend(long token){policy.suspend(token);}
    static boolean baseline(long token,long newest){return policy.baseline(token,newest);}
    private static void prepare(Context c){
        if(pool!=null)return;
        try{SoundPool p=new SoundPool.Builder().setMaxStreams(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();pool=p;
            p.setOnLoadCompleteListener((s,id,status)->{if(s!=pool||status!=0)return;if(id==outgoing)outReady=true;if(id==incoming)inReady=true;Runnable task=pending;if(task!=null){pending=null;task.run();}});
            outgoing=p.load(c,R.raw.magic_chat_sent493,1);incoming=p.load(c,R.raw.magic_chat_received493,1);
        }catch(RuntimeException e){release();}
    }
    static int volume496(Context c,String account){
        return MagicChatVolume496.clamp(c.getSharedPreferences("chatSound496",Context.MODE_PRIVATE).getInt(account,MagicChatVolume496.DEFAULT_PERCENT));
    }
    static void setVolume496(Context c,String account,int percent){
        if(account==null||account.isEmpty())return;
        c.getSharedPreferences("chatSound496",Context.MODE_PRIVATE).edit().putInt(account,MagicChatVolume496.clamp(percent)).apply();
    }
    private static boolean audible(Context c,String a,String r){
        SharedPreferences prefs=c.getSharedPreferences("chatNotify421",Context.MODE_PRIVATE);String key=a+":"+r;
        if(!prefs.getBoolean(key+":sound",true)||prefs.getLong(key,0)>System.currentTimeMillis())return false;
        AudioManager audio=c.getSystemService(AudioManager.class);NotificationManager nm=c.getSystemService(NotificationManager.class);
        return audio!=null&&audio.getRingerMode()==AudioManager.RINGER_MODE_NORMAL&&audio.getStreamVolume(AudioManager.STREAM_NOTIFICATION)>0&&(nm==null||nm.getCurrentInterruptionFilter()==NotificationManager.INTERRUPTION_FILTER_ALL||nm.getCurrentInterruptionFilter()==NotificationManager.INTERRUPTION_FILTER_UNKNOWN);
    }
    private static void play(Context c,String a,String r,long token,boolean sent){
        Context app=c.getApplicationContext();long requested=SystemClock.elapsedRealtime();main.post(()->playMain(app,a,r,token,sent,requested));
    }
    private static void playMain(Context c,String a,String r,long token,boolean sent,long requested){
        try{if(!policy.same(token,a,r)||!audible(c,a,r)||SystemClock.elapsedRealtime()-requested>800)return;
            float gain=MagicChatVolume496.gain(volume496(c,a));if(gain<=0f)return;
            prepare(c);if(pool==null)return;
            if(!(sent?outReady:inReady)){pending=()->playMain(c,a,r,token,sent,requested);return;}
            long now=SystemClock.elapsedRealtime();if(now-lastPlay<110)return;lastPlay=now;
            // At 50%, the restored PCM reproduces the approved #1 sample amplitude.
            pool.play(sent?outgoing:incoming,gain,gain,1,0,1f);
        }catch(RuntimeException ignored){}
    }
    static void sent(Context c,String a,String r,long token,boolean silent){if(!silent)play(c,a,r,token,true);}
    static void received(Context c,String a,String r,String id,long at,boolean silent){
        long token=policy.token(a,r);if(token<0)return;
        if(policy.incoming(a,r,id,at,SystemClock.elapsedRealtime(),false)==MagicChatSoundPolicy493.LIVE&&!silent)play(c,a,r,token,false);
    }
    /** True means the live path already owns the event, or a duplicate push was seen. */
    static boolean interceptPush(Context c,String a,String r,String id,long at,boolean silent){
        long token=policy.token(a,r);int choice=policy.incoming(a,r,id,at,SystemClock.elapsedRealtime(),true);
        if(choice==MagicChatSoundPolicy493.LIVE&&!silent)play(c,a,r,token,false);
        return choice!=MagicChatSoundPolicy493.PUSH;
    }
    static void release(){end();if(pool!=null){pool.release();pool=null;}outReady=false;inReady=false;outgoing=0;incoming=0;}
}
