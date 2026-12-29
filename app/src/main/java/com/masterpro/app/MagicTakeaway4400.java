package com.masterpro.app;

/** Custody state machine, independent of financial order status. */
final class MagicTakeaway4400 {
    static final String TAKEN="taken", DIAGNOSIS="diagnosis", REPAIR="repair", READY="ready", RETURNED="returned";
    private MagicTakeaway4400(){}
    static boolean active(String stage){return !RETURNED.equals(stage);}
    static boolean stage(String stage){return TAKEN.equals(stage)||DIAGNOSIS.equals(stage)||REPAIR.equals(stage)||READY.equals(stage);}
    static boolean canTransition(String from,String to){return stage(from)&&stage(to);}
    static String label(String stage){
        switch(stage){case TAKEN:return "Забрана";case DIAGNOSIS:return "На диагностике";case REPAIR:return "В ремонте";case READY:return "Готово к возврату";case RETURNED:return "Возвращена";default:return "Уточнить этап";}
    }
    static int step(String stage){switch(stage){case TAKEN:return 0;case DIAGNOSIS:return 1;case REPAIR:return 2;case READY:return 3;case RETURNED:return 4;default:return -1;}}
    static boolean blocksClose(boolean active,String before,String after){return active&&MagicClosure4243.isClosed(after)&&!after.equals(before);}
    static boolean mayChange(boolean owner,boolean edit,boolean notes,String account,String holder){return edit&&(owner||notes&&account!=null&&!account.isEmpty()&&account.equals(holder));}
    static boolean canPick(int rows,int reserved,int max){return rows>=0&&reserved>=0&&rows+reserved+2<=max;}
    static boolean canNormalVisit(int rows,int reserved,int max){return rows>=0&&reserved>=0&&rows+reserved<max;}
    static String limit(String value,int max){String s=value==null?"":value.trim();return s.length()<=max?s:s.substring(0,max);}
}
