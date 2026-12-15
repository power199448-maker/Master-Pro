package com.masterpro.app;

/** Complete local palettes. Each preset includes surface, typography, input and action tokens. */
final class MagicDesignStudio4317 {
    static final String[] KEYS={"Светлая","Тёмная","Magic Blue Pro","Magic Graphite","AMOLED"};
    static final String[] NAMES={"Magic Light","Magic Dark","Magic Blue Pro","Magic Graphite","Magic AMOLED Pro"};
    static final String[] SUB={"Классическая","Графитовая тёмная","Фирменная","Строгая деловая","Чистый чёрный"};
    static final class Palette {
        final int bg,surface,text,muted,accent,primary,soft,input,border,link,green,red,radius;final boolean dark,outlined;
        Palette(int bg,int surface,int text,int muted,int accent,int primary,int soft,int input,int border,int link,int green,int red,int radius,boolean dark,boolean outlined){this.bg=bg;this.surface=surface;this.text=text;this.muted=muted;this.accent=accent;this.primary=primary;this.soft=soft;this.input=input;this.border=border;this.link=link;this.green=green;this.red=red;this.radius=radius;this.dark=dark;this.outlined=outlined;}
    }
    static final Palette[] THEMES={
        new Palette(0xfff2f2f7,0xffffffff,0xff1c1c1e,0xff636366,0xff28569a,0xff28569a,0xffeaf0ff,0xfff8fafc,0xffdce3ed,0xff0068d0,0xff15803d,0xffb91c1c,16,false,false),
        new Palette(0xff101114,0xff1c1c1e,0xffe5eaf2,0xffb5b5bd,0xff9bbdff,0xff28569a,0xff34445e,0xff172337,0xff52617a,0xff9bbdff,0xff65d68a,0xffff9292,16,true,false),
        new Palette(0xffe8f0fc,0xffffffff,0xff192d49,0xff52657e,0xff2056a5,0xff2056a5,0xffdeebff,0xffedf4ff,0xffc9daf4,0xff2056a5,0xff13743c,0xffb42324,20,false,true),
        new Palette(0xffe9ecef,0xfffafbfc,0xff242b34,0xff58616b,0xff475569,0xff475569,0xffe2e8ee,0xffedf0f3,0xffc9d0d8,0xff435368,0xff166a3c,0xffab3034,10,false,true),
        new Palette(0xff000000,0xff141414,0xfff5f5f5,0xffa8abb3,0xff92b9ff,0xff28569a,0xff202e45,0xff191d24,0xff363d48,0xff92b9ff,0xff78dc9a,0xffff9999,16,true,true)
    };
    static int index(String key,boolean dark){for(int i=0;i<KEYS.length;i++)if(KEYS[i].equals(key))return i;return dark?1:0;}
    static Palette palette(String key,boolean dark){return THEMES[index(key,dark)];}
    static int radius(Palette p,int mode){return mode==0?10:mode==2?22:p.radius;}
    static int padding(int density,int normal){return Math.max(4,normal+(Studio423.clamp(density,2)-1)*3);}
    static int parseTime(String value){if(value==null)return -1;String s=value.trim();if(!s.matches("[0-9]{2}:[0-9]{2}"))return -1;int h=Integer.parseInt(s.substring(0,2)),m=Integer.parseInt(s.substring(3));return h<24&&m<60?h*60+m:-1;}
    static int gap(int density){return Studio423.clamp(density,2)+1;}
}
