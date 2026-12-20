package com.masterpro.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

/** Presentation only. Stage transitions are supplied by the actual worker, never a timer. */
final class MagicUpdatePanel4356 extends ScrollView {
    private final int mode, accent, ink, muted, tile, green;
    private final String[] labels;
    private final TextView amount, detail, current;
    private final ProgressBar bar;
    private final TextView[] states, titles;
    private final Icon[] icons;
    private int active=-1;
    private long downloaded=0, totalSize;
    MagicUpdatePanel4356(Context context,boolean dark,String title,String version,long size,int mode){
        super(context);this.mode=mode;totalSize=size;
        accent=dark?0xff9cc4ff:0xff245bac;ink=dark?0xfff1f4fa:0xff182b43;muted=dark?0xffa9b5c8:0xff617188;
        tile=dark?0xff29384d:0xffeaf0f8;green=dark?0xff79d9a3:0xff237a4a;
        labels=mode==1?new String[]{"Получение обновления","Проверка безопасности","Подготовка приложения","Готово к установке"}:mode==2?new String[]{"Чтение файла","Определение формата","Распаковка ZIP (если нужен)","Проверка APK"}:mode==3?new String[]{"Проверка APK","Отправка обновления","Публикация версии","Очистка старых пакетов"}:new String[]{title};
        setFillViewport(false);setVerticalScrollBarEnabled(false);
        LinearLayout root=column();root.setPadding(dp(16),dp(16),dp(16),dp(16));addView(root,new ScrollView.LayoutParams(-1,-2));
        LinearLayout hero=column();hero.setPadding(dp(16),dp(14),dp(16),dp(14));GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff153968,0xff244e83});bg.setCornerRadius(dp(18));hero.setBackground(bg);root.addView(hero,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout head=row();Icon mark=new Icon(context,0,0xffc4ddff);head.addView(mark,new LinearLayout.LayoutParams(dp(32),dp(32)));LinearLayout brand=column();brand.setPadding(dp(9),0,0,0);brand.addView(label("Magic Update",19,Color.WHITE,true));brand.addView(label("MASTER PRO",10,0xffb6d4ff,true));head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));if(!version.isEmpty())head.addView(label(version,12,Color.WHITE,true));hero.addView(head);
        amount=label("—",34,Color.WHITE,true);amount.setPadding(0,dp(12),0,dp(4));hero.addView(amount);
        bar=new ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgressTintList(ColorStateList.valueOf(0xff92c8ff));bar.setProgressBackgroundTintList(ColorStateList.valueOf(0xff496a92));bar.setIndeterminateTintList(ColorStateList.valueOf(0xff92c8ff));hero.addView(bar,new LinearLayout.LayoutParams(-1,dp(10)));
        LinearLayout foot=row();detail=label("",12,0xffc1d7f3,false);current=label("",12,Color.WHITE,true);current.setGravity(Gravity.END);foot.setPadding(0,dp(8),0,0);foot.addView(detail,new LinearLayout.LayoutParams(0,-2,1));foot.addView(current,new LinearLayout.LayoutParams(0,-2,1));hero.addView(foot);
        states=new TextView[labels.length];titles=new TextView[labels.length];icons=new Icon[labels.length];
        for(int i=0;i<labels.length;i++){LinearLayout line=row();line.setPadding(0,dp(7),0,dp(7));icons[i]=new Icon(context,mode==2?new int[]{0,3,2,1}[i]:mode==3?new int[]{1,0,2,3}[i]:i,muted);icons[i].setBackground(shape(tile,10));line.addView(icons[i],new LinearLayout.LayoutParams(dp(36),dp(36)));LinearLayout text=column();text.setPadding(dp(10),0,0,0);titles[i]=label(labels[i],14,ink,true);states[i]=label("Ожидание",12,muted,false);text.addView(titles[i]);text.addView(states[i]);line.addView(text,new LinearLayout.LayoutParams(0,-2,1));root.addView(line);}
        TextView hint=label(mode==1?"Проверяем целостность и подлинность APK перед установкой Android.":mode==2?"Проверка файла перед публикацией.":"Не закрывайте окно до завершения операции.",12,muted,false);hint.setPadding(0,dp(6),0,0);root.addView(hint);
        if(mode==1)stage(0,0,size);else stage(0,0,0);
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(getContext());l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(getContext());l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String s,int sp,int color,boolean bold){TextView v=new TextView(getContext());v.setText(s);v.setTextSize(sp);v.setTextColor(color);v.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));v.setIncludeFontPadding(false);return v;}
    private String mib(long n){return String.format(new Locale("ru","RU"),"%.1f",n/1048576.0);}
    void percent(int n){if(mode!=0)return;int p=Math.max(0,Math.min(100,n));bar.setIndeterminate(false);bar.setProgress(p,true);amount.setTextSize(34);amount.setText(p+"%");detail.setText(totalSize>0?mib(totalSize)+" МиБ":"Выполнение операции");current.setText(p==100?"Завершение":"В процессе");}
    void stage(int index,long bytes,long total){
        if(index<0||index>=labels.length||index<active)return;
        active=index;
        if(((mode==1&&index==0)||(mode==3&&index==1))&&total>0){totalSize=total;downloaded=Math.max(downloaded,Math.min(total,Math.max(0,bytes)));int p=(int)(downloaded*100/total);bar.setIndeterminate(false);bar.setProgress(p,true);amount.setTextSize(34);amount.setText(p+"%");detail.setText(mib(downloaded)+" / "+mib(total)+" МиБ");current.setText(mode==3?"Отправка":"Загрузка");}
        else if(mode==1&&index==3){bar.setIndeterminate(false);bar.setProgress(100,true);amount.setText("Готово");current.setText("APK проверен");}
        else{bar.setIndeterminate(true);amount.setText(mode==1?(index==1?"Проверка":"Подготовка"):mode==2?new String[]{"Чтение","Анализ","Распаковка","Проверка"}[index]:mode==3?new String[]{"Проверка","Отправка","Публикация","Очистка"}[index]:"В процессе");amount.setTextSize(mode==0?24:28);detail.setText(mode==1?mib(totalSize)+" МиБ загружено":mode==3&&index>=2?mib(totalSize)+" МиБ отправлено":"");current.setText("В процессе");}
        for(int i=0;i<labels.length;i++){boolean skipped=mode==2&&index==3&&i==2&&!extracted;boolean done=i<index&&!skipped;boolean ready=mode==1&&index==3&&i==3;titles[i].setTextColor(done||ready?green:i==index?accent:muted);states[i].setText(skipped?"Не требуется":done||ready?"Готово":i==index?"Выполняется":"Ожидание");states[i].setTextColor(done||ready?green:i==index?accent:muted);icons[i].update(done||ready?4:mode==2?new int[]{0,3,2,1}[i]:mode==3?new int[]{1,0,2,3}[i]:i,done||ready?green:i==index?accent:muted);}
        if(mode==2&&index==2)extracted=true;
    }
    private boolean extracted;
    private final class Icon extends View {
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);int kind,color;
        Icon(Context c,int k,int color){super(c);kind=k;this.color=color;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void update(int k,int c){kind=k;color=c;invalidate();}
        protected void onDraw(Canvas c){super.onDraw(c);c.save();c.translate(getWidth()/2f,getHeight()/2f);float scale=Math.min(getWidth(),getHeight())/36f;c.scale(scale,scale);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            if(kind==0){c.drawLine(0,-9,0,4,p);c.drawLine(-5,-1,0,4,p);c.drawLine(0,4,5,-1,p);c.drawLine(-9,8,9,8,p);}
            else if(kind==1){Path path=new Path();path.moveTo(0,-10);path.lineTo(9,-6);path.lineTo(8,2);path.quadTo(6,8,0,11);path.quadTo(-6,8,-8,2);path.lineTo(-9,-6);path.close();c.drawPath(path,p);c.drawLine(-4,0,-1,3,p);c.drawLine(-1,3,4,-3,p);}
            else if(kind==2){c.drawRoundRect(-9,-7,9,9,2,2,p);c.drawLine(-9,-2,9,-2,p);c.drawLine(0,-7,0,-2,p);}
            else if(kind==3){c.drawRoundRect(-6,-11,6,11,2,2,p);c.drawLine(-2,7,2,7,p);}
            else{c.drawLine(-7,0,-2,5,p);c.drawLine(-2,5,8,-6,p);}c.restore();}
    }
}
