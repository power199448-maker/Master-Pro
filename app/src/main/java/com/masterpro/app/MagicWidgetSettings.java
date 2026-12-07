package com.masterpro.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import android.view.ViewGroup;

/** Launcher configuration. It only writes display preferences, never reads client data. */
public final class MagicWidgetSettings extends Activity {
    @Override public void onCreate(Bundle state){super.onCreate(state);setResult(RESULT_CANCELED);final int id=getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID);int kind=MagicLiveWidgets.kind(this,id);if(kind<0){finish();return;}
        SharedPreferences p=MagicLiveWidgets.prefs(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(20),dp(20),dp(20),dp(20));root.setBackgroundColor(0xfff2f2f7);ScrollView sc=new ScrollView(this);sc.addView(root);setContentView(sc);
        TextView title=new TextView(this);title.setText("Мастер PRO · Виджеты");title.setTextSize(23);title.setTextColor(0xff28569a);root.addView(title);TextView sub=new TextView(this);sub.setText(MagicLiveWidgets.NAMES[kind]+"\nОформление рабочего стола");sub.setTextColor(0xff333333);sub.setTextSize(16);sub.setPadding(0,dp(12),0,dp(12));root.addView(sub);
        RadioGroup themes=new RadioGroup(this);String[] labels={"Magic Light","Magic Dark","Magic AMOLED","Magic Blue"};for(int k=0;k<4;k++){RadioButton b=new RadioButton(this);b.setId(4901+k);b.setText(labels[k]);themes.addView(b);}themes.check(4901+Math.max(0,Math.min(3,p.getInt(id+":theme",1))));root.addView(themes);
        boolean consent=MagicSmartReminder.uid(this).equals(p.getString(id+":consentUid","!"));CheckBox details=check(root,"Показывать адрес и неисправность",consent&&p.getBoolean(id+":details",false));CheckBox money=check(root,"Показывать финансовые суммы",consent&&p.getBoolean(id+":money",false));CheckBox secondary=check(root,"Дополнительные показатели",p.getBoolean(id+":secondary",true));if(kind!=0&&kind!=3&&kind!=6)details.setVisibility(android.view.View.GONE);if(kind!=1&&kind!=2&&kind!=6)money.setVisibility(android.view.View.GONE);if(kind!=0&&kind!=1&&kind!=6)secondary.setVisibility(android.view.View.GONE);
        TextView warning=new TextView(this);warning.setText("Рабочий стол может быть виден другим людям. Личные сведения и суммы по умолчанию скрыты. Виджеты используют последнее доступное состояние; точность фонового обновления зависит от Android.");warning.setTextColor(0xff636366);warning.setPadding(0,dp(12),0,dp(12));root.addView(warning);
        Button save=new Button(this);save.setText("Сохранить виджет");root.addView(save,new LinearLayout.LayoutParams(-1,dp(52)));save.setOnClickListener(v->{if(MagicLiveWidgets.kind(this,id)<0){finish();return;}p.edit().putInt(id+":theme",themes.getCheckedRadioButtonId()-4901).putString(id+":consentUid",MagicSmartReminder.uid(this)).putBoolean(id+":details",details.isChecked()).putBoolean(id+":money",money.isChecked()).putBoolean(id+":secondary",secondary.isChecked()).apply();MagicLiveWidgets.update(this,id);setResult(RESULT_OK,new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish();});
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private CheckBox check(LinearLayout p,String label,boolean checked){CheckBox b=new CheckBox(this);b.setText(label);b.setChecked(checked);p.addView(b,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(48)));return b;}
}
