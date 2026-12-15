package com.masterpro.app;
import java.util.*;
public final class DesignStudio4317Test {
    static int checks;static void check(boolean b){checks++;if(!b)throw new AssertionError("Design check "+checks);}
    static double linear(int c){double v=c/255d;return v<=.04045?v/12.92:Math.pow((v+.055)/1.055,2.4);}
    static double luminance(int c){return .2126*linear(c>>16&255)+.7152*linear(c>>8&255)+.0722*linear(c&255);}
    static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
    public static void main(String[] args){
        Set<Integer> backgrounds=new HashSet<>();Set<String> keys=new HashSet<>();
        for(int i=0;i<5;i++){
            var p=MagicDesignStudio4317.THEMES[i];check(keys.add(MagicDesignStudio4317.KEYS[i]));check(backgrounds.add(p.bg));check(MagicDesignStudio4317.index(MagicDesignStudio4317.KEYS[i],false)==i);check(MagicDesignStudio4317.index(MagicDesignStudio4317.KEYS[i],true)==i);
            for(int bg:new int[]{p.bg,p.surface,p.input,p.soft}){check(contrast(p.text,bg)>=4.5);check(contrast(p.muted,bg)>=4.5);check(contrast(p.accent,bg)>=4.5);}
            check(contrast(0xffffffff,p.primary)>=4.5);check(contrast(p.link,p.surface)>=4.5);check(contrast(p.green,p.surface)>=4.5);check(contrast(p.red,p.surface)>=4.5);check(p.dark==(i==1||i==4));
            check(MagicDesignStudio4317.radius(p,0)==10);check(MagicDesignStudio4317.radius(p,1)==p.radius);check(MagicDesignStudio4317.radius(p,2)==22);
        }
        check(MagicDesignStudio4317.THEMES[4].bg==0xff000000);
        for(String mode:new String[]{"Системная","По расписанию","старое неизвестное значение",null}){check(MagicDesignStudio4317.index(mode,false)==0);check(MagicDesignStudio4317.index(mode,true)==1);}
        for(int base=7;base<40;base++){check(MagicDesignStudio4317.padding(0,base)<MagicDesignStudio4317.padding(1,base));check(MagicDesignStudio4317.padding(1,base)<MagicDesignStudio4317.padding(2,base));}
        check(MagicDesignStudio4317.gap(0)<MagicDesignStudio4317.gap(1));check(MagicDesignStudio4317.gap(1)<MagicDesignStudio4317.gap(2));
        for(int m=0;m<1440;m++){String hhmm=String.format(Locale.ROOT,"%02d:%02d",m/60,m%60);check(MagicDesignStudio4317.parseTime(hhmm)==m);}
        for(String invalid:new String[]{null,"","24:00","23:60","-1:00","2:00","12:00 x","１２:００"})check(MagicDesignStudio4317.parseTime(invalid)==-1);
        System.out.println("Design Studio checks: "+checks);
    }
}
