package com.masterpro.app;

import java.util.LinkedHashMap;
import java.util.Map;

/** Activity-scoped, content-keyed normalization cache. No persistence or identity-based invalidation. */
final class MagicSearchCache4340 {
    private final int maxEntries,maxBytes;
    private final LinkedHashMap<String,String> values=new LinkedHashMap<>(128,.75f,true);
    private long bytes;
    MagicSearchCache4340(int maxEntries,int maxBytes){
        if(maxEntries<1||maxBytes<1)throw new IllegalArgumentException("cache limits");
        this.maxEntries=maxEntries;this.maxBytes=maxBytes;
    }
    // Approximate retained UTF-16 content plus conservative per-entry overhead, not actual JVM heap size.
    private static long weight(String raw,String normalized){return 128L+2L*raw.length()+2L*normalized.length();}
    String normalized(String raw){
        String hit=values.get(raw);if(hit!=null)return hit;
        String normalized=MagicSearch.normalize(raw);long cost=weight(raw,normalized);
        if(cost>maxBytes)return normalized;
        while(!values.isEmpty()&&(values.size()>=maxEntries||bytes+cost>maxBytes)){
            Map.Entry<String,String> first=values.entrySet().iterator().next();bytes-=weight(first.getKey(),first.getValue());values.remove(first.getKey());
        }
        values.put(raw,normalized);bytes+=cost;return normalized;
    }
    boolean matchesWords(String raw,String[] tokens){String n=normalized(raw);for(String t:tokens)if(!t.isEmpty()&&!n.contains(t))return false;return true;}
    void clear(){values.clear();bytes=0;}
    int size(){return values.size();}
    long estimatedBytes(){return bytes;}
}
