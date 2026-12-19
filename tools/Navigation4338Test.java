package com.masterpro.app;
import java.util.*;
public final class Navigation4338Test {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        String[] keys={"header","order:1","order:2","order:3"};
        for(int pos=-3;pos<8;pos++)for(int count=0;count<=keys.length;count++){
            int expected=count==0?0:Math.max(0,Math.min(pos,count-1));
            check(MagicNavigation4338.resolve(new MagicNavigation4338.Anchor("",pos,-20),count,i->keys[i])==expected);
            check(MagicNavigation4338.resolve(new MagicNavigation4338.Anchor("deleted",pos,-20),count,i->keys[i])==expected);
        }
        for(int pos=0;pos<keys.length;pos++)for(int old=-2;old<9;old++)check(MagicNavigation4338.resolve(new MagicNavigation4338.Anchor(keys[pos],old,-19),keys.length,i->keys[i])==pos);
        String[] before=new String[8],after=new String[8];Arrays.fill(before,MagicNavigation4338.fingerprint("old"));
        check(MagicNavigation4338.fingerprint("").length()==64);check(MagicNavigation4338.fingerprint(null).equals(MagicNavigation4338.fingerprint("")));check(!MagicNavigation4338.fingerprint("адрес").equals(MagicNavigation4338.fingerprint("Адрес")));
        for(int changed=0;changed<=MagicNavigation4338.ALL;changed++){
            for(int i=0;i<8;i++)after[i]=(changed&(1<<i))==0?before[i]:MagicNavigation4338.fingerprint("new");
            check(MagicNavigation4338.merge(true,1,2,0,before,after,0)==changed);
            check(MagicNavigation4338.merge(true,1,2,4,before,after,0)==(changed|4));
            check(MagicNavigation4338.merge(true,1,2,0,before,after,changed)==0);
            check(MagicNavigation4338.merge(true,1,2,0,before,after,0b10010000)==(changed&~0b10010000));
            check(MagicNavigation4338.merge(true,2,2,9,before,after,0)==9);
            check(MagicNavigation4338.merge(true,3,2,9,before,after,0)==9);
            check(MagicNavigation4338.merge(false,1,2,255,before,after,0)==0);
            check(MagicNavigation4338.merge(true,-1,2,255,before,after,0)==0);
            check(MagicNavigation4338.labels(changed).split(" · ",-1).length==Math.max(1,Integer.bitCount(changed)));
        }
        check(MagicNavigation4338.labels(3).equals("Адрес · Дата и время"));
        check(MagicNavigation4338.labels(0).isEmpty());
        System.out.println("Navigation checks: "+checks);
    }
}
