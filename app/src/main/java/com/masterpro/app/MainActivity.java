package com.masterpro.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {

    private final int BLUE = 0xff285dcc;
    private final int DARK = 0xff182438;
    private final int BG = 0xfff3f6fb;
    private final int MUTED = 0xff64748b;
    private final int GREEN = 0xff15803d;
    private final int RED = 0xffb91c1c;
    private final int WHITE = Color.WHITE;

    private LinearLayout root, content;
    private JSONArray orders = new JSONArray();
    private JSONArray expenses = new JSONArray();

    private String page = "Главная";
    private String filter = "Все заказы";
    private String searchQuery = "";
    private String clientSearch = "";
    private String selectedClient = "";
    private String period = "Месяц";

    private long customStart = 0;
    private long customEnd = Long.MAX_VALUE;
    private long nextId = 1;

    private boolean editing = false;
    private boolean warrantyScreen = false;

    private final int BACKUP_REQUEST = 201;
    private final int RESTORE_REQUEST = 202;

    private final String[] statuses = {
        "Новый", "Согласован", "В работе",
        "Ожидает запчасти", "Готов к выдаче",
        "Выполнен", "Отменён"
    };

    private final String[] filters = {
        "Все заказы", "Активные", "Новый",
        "Согласован", "В работе",
        "Ожидает запчасти", "Готов к выдаче",
        "Выполнен", "Отменён"
    };

    private final String[] periods = {
        "Сегодня", "Неделя", "Месяц",
        "Год", "Всё время", "Свой период"
    };

    private final String[] categories = {
        "Реклама Авито", "Транспорт",
        "Материалы", "Инструменты",
        "Связь", "Налоги", "Прочее"
    };

    private final String[] sources = {
        "Авито", "Рекомендация",
        "Повторный клиент", "Другое"
    };

    private SharedPreferences prefs() {
        return getSharedPreferences("masterpro", 0);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        try {
            orders = new JSONArray(
