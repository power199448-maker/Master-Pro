package com.masterpro.app;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Pure policy for local drafts and revision-bound receipts. */
final class MagicOrderFlow4336 {
    private MagicOrderFlow4336() {}
    static String draftKey(String identity){
        try{return "finishDraft4336_"+MagicPerformance498.hex(MessageDigest.getInstance("SHA-256").digest(identity.getBytes(StandardCharsets.UTF_8)));}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    static String rights(boolean notes,boolean price,boolean cost){return (notes?"1":"0")+(price?"1":"0")+(cost?"1":"0");}
    static boolean compatible(String savedSig,String savedRights,String sig,String rights){return !savedSig.isEmpty()&&savedSig.equals(sig)&&savedRights.equals(rights);}
    static boolean active(String status){return "Ожидает подтверждения".equals(status)||"Новый".equals(status)||"Согласован".equals(status)||"В работе".equals(status)||"Ожидает запчасти".equals(status)||"Готов к выдаче".equals(status);}
    static String receiptId(String master,String order){return master+"_"+order;}
    static int stage(long expected,long actual,int stage,boolean ownerMatches,boolean masterMatches){return expected>=0&&expected==actual&&ownerMatches&&masterMatches&&stage>=1&&stage<=3?stage:0;}
    static String label(int stage){switch(stage){case 1:return "Получено мастером";case 2:return "Мастер ознакомился";case 3:return "Принято мастером";case 0:return "Ожидает получения мастером";default:return "Подтверждение · нет актуальных данных";}}
}
