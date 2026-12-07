package com.masterpro.app;

import java.io.*;
import java.util.*;

/** Local Unicode/CLDR catalogue. Zero in the source sequence marks a skin-tone slot. */
final class MagicEmoji492 {
    static final class Entry {
        final int group; final String value,name,terms; final int[] code;
        Entry(int g,int[] c,String name,String tags){group=g;code=c;this.name=name;value=compose(c,0,0);terms=normalize(name+" "+tags+" "+value);}
        List<String> tones(){ArrayList<String> out=new ArrayList<>();int slots=0;for(int c:code)if(c==0)slots++;if(slots==0)return out;out.add(value);for(int i=1;i<=5;i++){if(slots==1)out.add(compose(code,i,i));else for(int j=1;j<=5;j++)out.add(compose(code,i,j));}return out;}
    }
    static String normalize(String s){return s.toLowerCase(Locale.ROOT).replace('ё','е').trim();}
    static String compose(int[] code,int a,int b){StringBuilder s=new StringBuilder();int slot=0;for(int c:code){if(c!=0)s.appendCodePoint(c);else{int tone=slot++==0?a:b;if(tone>0)s.appendCodePoint(0x1f3fa+tone);}}return s.toString();}
    static List<Entry> read(InputStream source)throws IOException{ArrayList<Entry> out=new ArrayList<>();try(BufferedReader r=new BufferedReader(new InputStreamReader(source,java.nio.charset.StandardCharsets.UTF_8))){String l;while((l=r.readLine())!=null){String[] p=l.split("\t",-1);if(p.length!=4)continue;String[] h=p[1].split(",");int[] code=new int[h.length];for(int i=0;i<h.length;i++)code[i]=Integer.parseInt(h[i],16);out.add(new Entry(Integer.parseInt(p[0]),code,p[2],p[3]));}}return Collections.unmodifiableList(out);}
    static boolean matches(Entry e,String q){String n=normalize(q);if(n.isEmpty())return true;for(String word:n.split("\\s+"))if(!e.terms.contains(word))return false;return true;}
    static Entry recentEntry(String value,List<Entry> all){for(Entry e:all)if(e.value.equals(value))return e;int[] cps=value.codePoints().toArray();return new Entry(-1,cps,value,"");}
    static List<String> remember(List<String> old,String value){LinkedHashSet<String> all=new LinkedHashSet<>();all.add(value);all.addAll(old);ArrayList<String> result=new ArrayList<>(all);return result.subList(0,Math.min(48,result.size()));}
}
