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
