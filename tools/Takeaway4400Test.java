package com.masterpro.app;

public final class Takeaway4400Test {
    static int n;
    static void check(boolean v){n++;if(!v)throw new AssertionError("check "+n);}
    public static void main(String[] args){
        String[] stage={MagicTakeaway4400.TAKEN,MagicTakeaway4400.DIAGNOSIS,MagicTakeaway4400.REPAIR,MagicTakeaway4400.READY,MagicTakeaway4400.RETURNED,"unknown",""};
        for(int i=0;i<stage.length;i++){
            check(MagicTakeaway4400.active(stage[i])==(i!=4));
            check(MagicTakeaway4400.stage(stage[i])==(i<4));
            for(int j=0;j<stage.length;j++)check(MagicTakeaway4400.canTransition(stage[i],stage[j])==(i<4&&j<4));
        }
        check(MagicTakeaway4400.blocksClose(true,"В работе","Выполнен"));
        check(MagicTakeaway4400.blocksClose(true,"В работе","Отменён"));
        check(MagicTakeaway4400.blocksClose(true,"В работе","Отказ от ремонта"));
        check(!MagicTakeaway4400.blocksClose(false,"В работе","Выполнен"));
        check(!MagicTakeaway4400.blocksClose(true,"В работе","Ожидает запчасти"));
        check(!MagicTakeaway4400.blocksClose(true,"Выполнен","Выполнен"));
        check(!MagicTakeaway4400.blocksClose(true,"Выполнен","В работе"));
        for(boolean owner:new boolean[]{false,true})for(boolean edit:new boolean[]{false,true})for(boolean notes:new boolean[]{false,true})for(boolean same:new boolean[]{false,true})
            check(MagicTakeaway4400.mayChange(owner,edit,notes,"a",same?"a":"b")== (edit&&(owner||notes&&same)));
        check(!MagicTakeaway4400.mayChange(false,true,true,"",""));check(!MagicTakeaway4400.mayChange(false,true,true,null,"a"));
        for(int rows=0;rows<=21;rows++)for(int reserved=0;reserved<=21;reserved++){
            check(MagicTakeaway4400.canPick(rows,reserved,20)==(rows+reserved+2<=20));
            check(MagicTakeaway4400.canNormalVisit(rows,reserved,20)==(rows+reserved<20));
        }
        check(MagicTakeaway4400.limit(" abc ",2).equals("ab"));check(MagicTakeaway4400.limit(null,2).isEmpty());check(MagicTakeaway4400.label("unknown").equals("Уточнить этап"));
        System.out.println("Magic Takeaway: "+n+" checks passed");
    }
}
