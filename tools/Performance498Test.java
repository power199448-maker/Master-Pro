package com.masterpro.app;

import java.util.*;

/** Run with Java 17 alongside MagicSearch.java and MagicPerformance498.java. */
public final class Performance498Test {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    static boolean oldMatch(String a,String b){for(String x:MagicSearch.phoneNumbers(a))for(String y:MagicSearch.phoneNumbers(b)){String n=MagicSearch.normalizePhone(x);if(n.length()>=7&&n.equals(MagicSearch.normalizePhone(y)))return true;}return false;}
    public static void main(String[] args){
        Random rng=new Random(4298);
        for(int i=0;i<256;i++){byte[] b=new byte[i];rng.nextBytes(b);check(MagicPerformance498.hex(b).equals(HexFormat.of().formatHex(b)));}
        String[] phones={"", "123", "1234567", "8 (978) 123-45-67", "+7 978 123 45 67", "9781234567", "+7 978 123 45 67;1234567", "8 999 000 00 00\n+7 978 123 45 67", "1234567, 12345678", "abc1234567", "0000000", "  ,;"};
        for(String a:phones)for(String b:phones)check(oldMatch(a,b)==MagicSearch.intersectsPhones498(b,MagicSearch.exactPhones498(a)));
        for(int i=0;i<500;i++){
            Map<String,Object> a=new HashMap<>(),b=new HashMap<>();String[] keys={"text","at","reactions420","audio412","deleted"};
            for(String k:keys){if(rng.nextBoolean())a.put(k,rng.nextBoolean()?null:rng.nextInt(3));if(rng.nextBoolean())b.put(k,rng.nextBoolean()?null:rng.nextInt(3));}
            Map<String,Object> aa=new HashMap<>(a),bb=new HashMap<>(b);aa.remove("reactions420");bb.remove("reactions420");check(MagicPerformance498.equalExcept(a,b,"reactions420")==aa.equals(bb));
        }
        for(int run=0;run<30;run++){
            int n=run==29?10000:100+run,masters=20;String[] owner=new String[n];boolean[] active=new boolean[n],done=new boolean[n],deleted=new boolean[n];Map<String,int[]> stats=new HashMap<>();
            for(int i=0;i<n;i++){owner[i]="m"+rng.nextInt(masters);active[i]=rng.nextBoolean();done[i]=!active[i]&&rng.nextBoolean();deleted[i]=rng.nextInt(5)==0;if(!deleted[i])MagicPerformance498.addStat(stats,owner[i],active[i],done[i]);}
            for(int m=0;m<=masters;m++){String uid="m"+m;int[] old=new int[3];for(int i=0;i<n;i++){if(deleted[i]||!uid.equals(owner[i]))continue;old[2]++;if(active[i])old[0]++;if(done[i])old[1]++;}check(Arrays.equals(old,MagicPerformance498.stat(stats,uid)));}
            if(run==29)System.out.println("Synthetic orders scan (20 masters, 10000 orders; excluding sorting): "+(masters*n)+" -> "+n+" visits; exact per-master results");
        }
        System.out.println("Performance equivalence checks: "+checks);
    }
}
