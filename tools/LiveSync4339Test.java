package com.masterpro.app;
import java.util.*;
public final class LiveSync4339Test {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        String[] safe={"address","phone","name","device","problem","type","notes","source","updatedAt","teamRevision494"};
        for(int mask=0;mask<(1<<safe.length);mask++){
            Set<String> fields=new HashSet<>();for(int j=0;j<safe.length;j++)if((mask&(1<<j))!=0)fields.add(safe[j]);
            check(MagicLiveSync4339.rowOnly(fields,true,true));check(!MagicLiveSync4339.rowOnly(fields,false,true));check(!MagicLiveSync4339.rowOnly(fields,true,false));
            fields.add("status");check(!MagicLiveSync4339.rowOnly(fields,true,true));
        }
        for(String key:Arrays.asList("id","cloudId49","teamOwner494","assignedUid493","date","createdAt","completedAt","status","price","expense","refusalPaid","priceRevision497","costRevision498","deleted401","unknown"))check(!MagicLiveSync4339.rowOnly(Collections.singleton(key),true,true));
        for(int mask=0;mask<128;mask++){
            boolean a=(mask&1)!=0,b=(mask&2)!=0,c=(mask&4)!=0,d=(mask&8)!=0,e=(mask&16)!=0,f=(mask&32)!=0,g=(mask&64)!=0;
            check(MagicLiveSync4339.eligible(a,b,c,d,e,f,g)==(a&&(b||c)&&!d&&!e&&!f&&g));
        }
        check(MagicLiveSync4339.sameOrderSequence(Collections.emptyList(),Collections.emptyList()));
        check(!MagicLiveSync4339.sameOrderSequence(Arrays.asList(1L,1L),Arrays.asList(1L,1L)));
        check(!MagicLiveSync4339.sameOrderSequence(Arrays.asList(0L),Arrays.asList(0L)));
        check(!MagicLiveSync4339.sameOrderSequence(Arrays.asList((Long)null),Arrays.asList((Long)null)));
        Random rng=new Random(4339);
        for(int n=1;n<=300;n++){
            List<Long> old=new ArrayList<>();for(long i=1;i<=n;i++)old.add(i);
            List<Long> next=new ArrayList<>(old);check(MagicLiveSync4339.sameOrderSequence(old,next));
            next.add(9999L);check(!MagicLiveSync4339.sameOrderSequence(old,next));next.remove(next.size()-1);
            next.remove(rng.nextInt(n));check(!MagicLiveSync4339.sameOrderSequence(old,next));
            if(n>1){next=new ArrayList<>(old);Collections.swap(next,0,n-1);check(!MagicLiveSync4339.sameOrderSequence(old,next));}
            Set<String> changed=Collections.singleton("order:"+n);
            check(MagicLiveSync4339.touches("order:"+n,changed));check(!MagicLiveSync4339.touches("order:"+(n+1),changed));check(!MagicLiveSync4339.touches("day:"+n,changed));check(!MagicLiveSync4339.touches(null,changed));
        }
        System.out.println("Live Sync checks: "+checks);
    }
}
