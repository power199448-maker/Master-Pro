package com.masterpro.app;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

/** Small, process-local performance primitives. Never stores account or order data. */
final class MagicCore4350 {
    private MagicCore4350() {}
    static <T> boolean sameOrderedState(List<T> before,List<T> after,BiPredicate<T,T> equal){
        if(before.size()!=after.size())return false;
        Iterator<T> left=before.iterator(),right=after.iterator();
        while(left.hasNext())if(!equal.test(left.next(),right.next()))return false;
        return true;
    }
    /** Exact grouping inputs of one message; generated anew for each draw. */
    static final class ChatGroup {
        final String day,sender;
        final long at;
        final boolean deleted;
        ChatGroup(String day,long at,String sender,boolean deleted){this.day=day;this.at=at;this.sender=sender;this.deleted=deleted;}
        boolean joins(ChatGroup other){return day!=null&&other.day!=null&&Objects.equals(sender,other.sender)&&other.at-at>=0&&other.at-at<=120000&&day.equals(other.day)&&!deleted&&!other.deleted;}
    }
    /** Coalesces concurrent, identical registration attempts, never suppresses a completed one. */
    static final class InFlight {
        private String key;
        private Object token;
        private long since;
        synchronized Object begin(String account,long now,long timeout){
            if(token!=null&&Objects.equals(key,account)&&now>=since&&now-since<timeout)return null;
            key=account;since=now;token=new Object();return token;
        }
        synchronized void finish(Object done){if(token==done){token=null;key=null;}}
    }
    /** Main-thread-only targets of an in-flight decode. Do not retain detached view trees. */
    static final class WeakTargets<T> {
        private final int limit;
        private final ArrayList<WeakReference<T>> targets=new ArrayList<>();
        WeakTargets(int limit){if(limit<1)throw new IllegalArgumentException("limit");this.limit=limit;}
        void add(T value){
            if(value==null)return;
            for(Iterator<WeakReference<T>> it=targets.iterator();it.hasNext();){
                T old=it.next().get();if(old==null||old==value)it.remove();
            }
            // Newest row is the one most likely to be the current rendering.
            if(targets.size()>=limit)targets.remove(0);
            targets.add(new WeakReference<>(value));
        }
        void forEach(Consumer<T> action){for(WeakReference<T> ref:targets){T value=ref.get();if(value!=null)action.accept(value);}}
    }
}
