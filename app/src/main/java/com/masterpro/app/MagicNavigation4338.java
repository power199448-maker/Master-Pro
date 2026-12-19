package com.masterpro.app;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;
import java.util.function.IntFunction;

/** Local UI state and server revision comparison; no network or Android dependencies. */
final class MagicNavigation4338 {
    static final String[] FIELDS={"address","date","phone","name","device","problem","type","notes"};
    static final String[] LABELS={"Адрес","Дата и время","Телефон","Имя клиента","Устройство","Неисправность","Вид обслуживания","Примечания"};
    static final int ALL=(1<<FIELDS.length)-1;
    static final class Anchor {
        final String key;final int index,top;
        Anchor(String key,int index,int top){this.key=key==null?"":key;this.index=index;this.top=top;}
    }
    static int resolve(Anchor a,int count,IntFunction<String> keys){
        if(count<=0)return 0;
        int fallback=Math.max(0,Math.min(a.index,count-1));
        if(!a.key.isEmpty()){
            if(a.key.equals(keys.apply(fallback)))return fallback;
            for(int i=0;i<count;i++)if(a.key.equals(keys.apply(i)))return i;
        }
        return fallback;
    }
    static String fingerprint(String value){
        try{return MagicPerformance498.hex(MessageDigest.getInstance("SHA-256").digest((value==null?"":value).getBytes(StandardCharsets.UTF_8)));}
        catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    static int merge(boolean same,long oldRev,long newRev,int pending,String[] before,String[] after,int ownMask){
        if(!same||oldRev<0)return 0;
        if(newRev<=oldRev)return pending&ALL;
        int mask=pending&ALL;
        for(int i=0;i<FIELDS.length;i++)if(before[i]!=null&&!before[i].isEmpty()&&!Objects.equals(before[i],after[i])&&(ownMask&(1<<i))==0)mask|=1<<i;
        return mask;
    }
    static String labels(int mask){StringBuilder out=new StringBuilder();for(int i=0;i<LABELS.length;i++)if((mask&(1<<i))!=0){if(out.length()>0)out.append(" · ");out.append(LABELS[i]);}return out.toString();}
    private MagicNavigation4338(){}
}
