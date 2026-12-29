package com.masterpro.app;
import java.util.*;
public final class ClientExperience4310Test {
    static int n;
    static void check(boolean b){n++;if(!b)throw new AssertionError(n);}
    public static void main(String[] args){
        check(MagicClientExperience4310.title(" Анна ","Адрес","123").equals("Анна"));
        check(MagicClientExperience4310.title(" "," Адрес ","123").equals("Адрес"));
        check(MagicClientExperience4310.title(null," ","123").equals("123"));
        check(MagicClientExperience4310.title(null,null,null).equals("Клиент без контактов"));
        check(MagicClientExperience4310.compare(Long.MIN_VALUE,1,0,0)>0);
        check(MagicClientExperience4310.compare(1,2,1,1)<0);
        check(MagicClientExperience4310.compare(1,2,1,2)==0);
        check(MagicClientExperience4310.nextLimit(Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(MagicClientExperience4310.nextLimit(-1)==5);
        java.time.ZoneId simferopol=java.time.ZoneId.of("Europe/Simferopol"),utc=java.time.ZoneId.of("UTC");
        long newYear=java.time.Instant.parse("2026-12-31T21:30:00Z").toEpochMilli();
        check(MagicClientExperience4310.timelineDay(newYear,simferopol).equals("2027-01-01"));
        check(MagicClientExperience4310.timelineDay(newYear,utc).equals("2026-12-31"));
        check(MagicClientExperience4310.timelineDay(0,simferopol).isEmpty());
        check(MagicClientExperience4310.timelineDay(Long.MIN_VALUE,utc).isEmpty());
        check(MagicClientExperience4310.timelineAddress(" ул. Садовая, 24 ").equals("ул. Садовая, 24"));
        check(MagicClientExperience4310.timelineAddress("").equals("Адрес не указан"));
        check(MagicClientExperience4310.timelineAddress(null).equals("Адрес не указан"));
        check(MagicClientExperience4310.timelineName("Иван", "ул. Садовая, 24", "123").equals("Иван"));
        check(MagicClientExperience4310.timelineName(" ул.  Садовая, 24 ", "УЛ. САДОВАЯ, 24", "123").isEmpty());
        check(MagicClientExperience4310.timelineName("+7 (900) 000-00-00","", "+7 (900) 000-00-00").isEmpty());
        check(MagicClientExperience4310.timelineName("Адрес 2 ноутбука","Адрес","123").equals("2 ноутбука"));
        check(MagicClientExperience4310.timelineName("Адрес-1","Адрес","123").equals("Адрес-1"));
        check(MagicClientExperience4310.timelineName("АДРЕС, Иван","Адрес","123").equals("Иван"));
        check(MagicClientExperience4310.timelineName("","Адрес","123").isEmpty());
        check(MagicClientExperience4310.timelineName(null,null,null).isEmpty());
        check(MagicClientExperience4310.timelineName("Иван", "", "").equals("Иван"));
        Random random=new Random(4310);
        for(int k=0;k<1000;k++){
            long a=random.nextLong(),b=random.nextLong();int x=random.nextInt(200),y=random.nextInt(200);
            int c=MagicClientExperience4310.compare(a,x,b,y);
            check(Integer.signum(c)==-Integer.signum(MagicClientExperience4310.compare(b,y,a,x)));
            check(c== (a==b?Integer.compare(y,x):Long.compare(b,a)));
            check(MagicClientExperience4310.nextLimit(k)==k+5);
        }
        System.out.println("ClientExperience4310: "+n+" checks passed");
    }
}
