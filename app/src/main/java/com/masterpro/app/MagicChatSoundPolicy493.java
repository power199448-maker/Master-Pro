package com.masterpro.app;

import java.util.LinkedHashMap;
import java.util.Iterator;

/** In-process arbitration: one alert per message across the live listener and FCM. */
final class MagicChatSoundPolicy493 {
    static final int NONE=0, LIVE=1, PUSH=2;
    private final LinkedHashMap<String,Long> handled=new LinkedHashMap<>();
    private String account="",room="";
    private long session, watermark;
    private boolean ready;
    synchronized long begin(String a,String r){account=a;room=r;ready=false;watermark=0;return ++session;}
    synchronized void end(){begin("","");}
    synchronized long token(String a,String r){return active(a,r)?session:-1;}
    synchronized boolean same(long token,String a,String r){return token>=0&&token==session&&active(a,r);}
    private boolean active(String a,String r){return !account.isEmpty()&&!room.isEmpty()&&account.equals(a)&&room.equals(r);}
    synchronized void suspend(long token){if(token==session)ready=false;}
    synchronized boolean baseline(long token,long newest){if(token!=session||account.isEmpty())return false;boolean was=ready;ready=true;watermark=Math.max(watermark,newest);return was;}
    private String key(String a,String r,String id){return a+":"+r+":"+id;}
    private void prune(long now){Iterator<Long> i=handled.values().iterator();while(i.hasNext()){if(now-i.next()>300000L)i.remove();}while(handled.size()>=512){Iterator<String> k=handled.keySet().iterator();k.next();k.remove();}}
    synchronized int incoming(String a,String r,String id,long at,long now,boolean fromPush){
        prune(now);String k=key(a,r,id);if(handled.containsKey(k))return NONE;
        // The server timestamp must be at or after the active page baseline. Old queued
        // pushes stay on the existing Android notification path, not the live click path.
        boolean live=active(a,r)&&ready&&at>0&&(fromPush?at>watermark:at>=watermark);
        if(!live&&!fromPush)return NONE;
        handled.put(k,now);return live?LIVE:PUSH;
    }
}
