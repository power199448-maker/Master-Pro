package com.masterpro.app;

public final class Recovery4341Test {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        String[] temporary={"UNAVAILABLE","DEADLINE_EXCEEDED","RESOURCE_EXHAUSTED","INTERNAL","UNKNOWN","CANCELLED"};
        String[] blocked={"PERMISSION_DENIED","UNAUTHENTICATED","FAILED_PRECONDITION","INVALID_ARGUMENT","ABORTED","NOT_FOUND","DATA_LOSS",null};
        long[] expected={15000,30000,60000,120000,240000,300000};
        for(String code:temporary){
            MagicRecovery4341 gate=new MagicRecovery4341();long t=100;
            for(int attempt=0;attempt<12;attempt++){
                gate.fail(code,t);long wait=expected[Math.min(attempt,5)];
                check(gate.pending()&&!gate.manualOnly());check(!gate.ready(t+wait-1,true,false));check(!gate.ready(t+wait,false,false));check(!gate.ready(t+wait,true,true));check(gate.ready(t+wait,true,false));
                gate.beginRetry();check(!gate.pending());t+=wait;
            }
            gate.reset();gate.fail(code,t);check(gate.ready(t+15000,true,false));
        }
        for(String code:blocked){MagicRecovery4341 gate=new MagicRecovery4341();gate.fail(code,0);check(gate.pending()&&gate.manualOnly());check(!gate.ready(Long.MAX_VALUE,true,false));gate.fail("UNAVAILABLE",100);check(gate.manualOnly());gate.reset();check(!gate.pending());}
        MagicRecovery4341 owner=new MagicRecovery4341(),master=new MagicRecovery4341();owner.fail("UNAVAILABLE",Long.MAX_VALUE-1);check(!owner.ready(Long.MAX_VALUE-1,true,false));check(owner.ready(Long.MAX_VALUE,true,false));check(!master.pending());
        System.out.println("Recovery checks: "+checks);
    }
}
