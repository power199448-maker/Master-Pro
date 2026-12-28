package com.masterpro.app;

/** The release label and the Android installation sequence are separate. */
final class MagicRollback4394 {
    private MagicRollback4394() {}
    static boolean isRollback(String target,String current) {
        if(target==null||current==null||!target.matches("[0-9]{1,9}(\\.[0-9]{1,9}){0,5}")||!current.matches("[0-9]{1,9}(\\.[0-9]{1,9}){0,5}"))return false;
        String[] a=target.split("\\."),b=current.split("\\.");
        for(int i=0;i<Math.max(a.length,b.length);i++){
            int x=i<a.length?Integer.parseInt(a[i]):0,y=i<b.length?Integer.parseInt(b[i]):0;
            if(x!=y)return x<y;
        }
        return false;
    }
    static String blocked(long candidate,long floor) {
        return "Android не позволяет установить сборку "+candidate+" поверх сборки "+floor+
            ". Для отката соберите исходный ZIP нужной версии на GitHub с versionCode выше "+floor+
            " и прежней подписью. Затем загрузите готовый APK. Приложение не удаляйте.";
    }
}
