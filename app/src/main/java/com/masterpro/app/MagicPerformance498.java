package com.masterpro.app;
import java.util.Map;
import java.util.Objects;
/** Pure performance helpers; no persistent account data. */
final class MagicPerformance498 {
    private MagicPerformance498(){}
    private static final char[] HEX="0123456789abcdef".toCharArray();
    private static final int[] EMPTY={0,0,0}; // read only, never passed to addStat
    static String hex(byte[] data){char[] out=new char[data.length*2];int i=0;for(byte b:data){out[i++]=HEX[(b&255)>>>4];out[i++]=HEX[b&15];}return new String(out);}
    static void addStat(Map<String,int[]> stats,String uid,boolean active,boolean done){int[] a=stats.computeIfAbsent(uid,k->new int[3]);a[2]++;if(active)a[0]++;if(done)a[1]++;}
    static int[] stat(Map<String,int[]> stats,String uid){int[] a=stats.get(uid);return a==null?EMPTY:a;}
    static boolean equalExcept(Map<String,Object> a,Map<String,Object> b,String ignored){for(Map.Entry<String,Object> e:a.entrySet()){String k=e.getKey();if(!ignored.equals(k)&&(!b.containsKey(k)||!Objects.equals(e.getValue(),b.get(k))))return false;}for(String k:b.keySet())if(!ignored.equals(k)&&!a.containsKey(k))return false;return true;}
}
