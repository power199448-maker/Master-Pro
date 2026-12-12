package com.masterpro.app;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/** Local quick-finish helpers. No schema, authentication or financial policy changes. */
final class MagicFinish435 {
    private MagicFinish435() {}
    static boolean keepManual(String payment,String sum,boolean unknownPayment) {
        String raw=payment.trim().replace(" ","").replace("\u00a0","").replace("\u202f","").replace(',','.');
        if(raw.isEmpty())return unknownPayment;
        try{return new BigDecimal(raw).compareTo(new BigDecimal(sum))!=0;}
        catch(NumberFormatException e){return true;}
    }
    static String freeText(String original,List<String> generated) {
        return OrderWorkLines4222.merge(original,generated,Collections.emptyList());
    }
    static String notes(String original,String originalFree,List<String> originalLines,String editedFree,List<String> newLines) {
        if(editedFree.equals(originalFree)) {
            if(originalLines.equals(newLines))return original;
            return OrderWorkLines4222.merge(original,originalLines,newLines);
        }
        return OrderWorkLines4222.merge(editedFree,Collections.emptyList(),newLines);
    }
}
