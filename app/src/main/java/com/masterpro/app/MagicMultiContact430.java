package com.masterpro.app;
import java.util.*;
/** Ordered, backward-compatible phone list. The first number is the primary. */
final class MagicMultiContact430 {
    private MagicMultiContact430(){}
    static String join(Iterable<String> values){
        LinkedHashMap<String,String> unique=new LinkedHashMap<>();
        for(String value:values){if(value==null)continue;for(String n:MagicSearch.phoneNumbers(value)){
            String digits=MagicSearch.normalizePhone(n);
            // Match domestic 10-digit notation with +7; retain nonstandard legacy text.
            if(digits.length()==10&&!n.startsWith("+"))digits="7"+digits;
            String key=digits.length()>=7?"n:"+digits:"s:"+n;
            unique.putIfAbsent(key,n);
        }}
        return String.join("; ",unique.values());
    }
}
