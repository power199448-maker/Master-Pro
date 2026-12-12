package com.masterpro.app;

/** UI session survives a periodic access check, but not logout or revocation. */
final class MagicAction433 {
    static boolean allowed(int captured,int session,boolean authenticated,boolean access,boolean ready,boolean blocked,boolean owner,long now,long deadline){
        return captured==session&&authenticated&&access&&ready&&!blocked&&(owner||now<deadline);
    }
    static boolean sameOrder(String captured,String current){return captured!=null&&captured.equals(current);}
}
