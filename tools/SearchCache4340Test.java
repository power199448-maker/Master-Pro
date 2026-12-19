package com.masterpro.app;
import java.util.*;

public final class SearchCache4340Test {
    static int checks;
    static void check(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        MagicSearchCache4340 cache=new MagicSearchCache4340(4096,2*1024*1024);
        String[] samples={"", " ", "Иван Иванов +7 (978) 123-45-67", "Бела Куна – 15", "Синий экран\n0x7B", "Ёж\tПК", "a—b 123", "😀 Laptop", "Адрес: 63/8", "8 978 000-11-22; +7 900 333 44 55"};
        for(String raw:samples)for(String q:samples){check(cache.normalized(raw).equals(MagicSearch.normalize(raw)));check(cache.matchesWords(raw,MagicSearch.words(q))==MagicSearch.matchesWords(raw,MagicSearch.words(q)));}
        Random rng=new Random(4340);
        for(int i=0;i<3000;i++){
            String raw=samples[rng.nextInt(samples.length)]+" "+rng.nextInt(300)+" / "+samples[rng.nextInt(samples.length)];
            String q=samples[rng.nextInt(samples.length)];check(cache.normalized(raw).equals(MagicSearch.normalize(raw)));check(cache.matchesWords(raw,MagicSearch.words(q))==MagicSearch.matchesWords(raw,MagicSearch.words(q)));check(cache.size()<=4096&&cache.estimatedBytes()<=2*1024*1024);
        }
        cache.clear();check(cache.size()==0&&cache.estimatedBytes()==0);
        // An edit changes the content key, even when the order ID is the same.
        check(cache.normalized("Заказ 1 Старый адрес").contains("старый"));check(!cache.normalized("Заказ 1 Новый адрес").contains("старый"));
        MagicSearchCache4340 tiny=new MagicSearchCache4340(2,1024);
        String first=tiny.normalized(" A – B ");tiny.normalized(" C D ");check(tiny.normalized(new String(" A – B "))==first);tiny.normalized(" E F ");check(tiny.size()==2);check(tiny.normalized(new String(" A – B "))==first);
        String big=" Б ".repeat(2000);check(tiny.normalized(big).equals(MagicSearch.normalize(big)));check(tiny.size()==2&&tiny.estimatedBytes()<=1024);
        MagicSearchCache4340 weight=new MagicSearchCache4340(20,420);for(int i=0;i<50;i++){weight.normalized(" Адрес "+i);check(weight.estimatedBytes()<=420&&weight.size()<=2);}weight.clear();check(weight.estimatedBytes()==0);
        // 3000 synthetic orders, six consecutive query changes, with exact old-match equivalence.
        cache.clear();String[] rows=new String[3000],norm=new String[rows.length];
        for(int i=0;i<rows.length;i++)rows[i]="№ "+i+" Иван "+i+" ПК Синий экран";
        int reused=0;
        for(String q:new String[]{"и","ив","ива","иван","иван1","экран"})for(int i=0;i<rows.length;i++){
            String current=cache.normalized(new String(rows[i]));if(norm[i]!=null&&current==norm[i])reused++;norm[i]=current;check(current.contains(MagicSearch.normalize(q))==MagicSearch.normalize(rows[i]).contains(MagicSearch.normalize(q)));
        }
        check(reused==15000);System.out.println("Synthetic search: 18000 row visits, 15000 cached normalizations reused, same matches.");
        System.out.println("Search Cache checks: "+checks);
    }
}
