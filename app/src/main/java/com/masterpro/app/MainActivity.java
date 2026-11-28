
package com.masterpro.app;

import android.app.*;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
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

    private String page = "Главная";
    private String filter = "Все заказы";
    private String searchQuery = "";

    private boolean editing = false;
    private long nextId = 1;

    private final int BACKUP_REQUEST = 201;
    private final int RESTORE_REQUEST = 202;

    private final String[] statuses = {
        "Новый",
        "Согласован",
        "В работе",
        "Ожидает запчасти",
        "Готов к выдаче",
        "Выполнен",
        "Отменён"
    };

    private final String[] filters = {
        "Все заказы",
        "Активные",
        "Новый",
        "Согласован",
        "В работе",
        "Ожидает запчасти",
        "Готов к выдаче",
        "Выполнен",
        "Отменён"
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
                prefs().getString("orders", "[]"));
        } catch (Exception e) {
            orders = new JSONArray();
            toast("Не удалось прочитать сохранённые заказы");
        }

        nextId = Math.max(1, prefs().getLong("nextId", 1));

        normalizeIds();

        if (state != null) {
            page = state.getString("page", "Главная");
            filter = state.getString("filter", "Все заказы");
            searchQuery = state.getString("search", "");
        }

        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);

        state.putString("page", page);
        state.putString("filter", filter);
        state.putString("search", searchQuery);
    }

    @Override
    public void onBackPressed() {
        if (editing) {
            confirmExitEditor();
        } else if (!page.equals("Главная")) {
            page = "Главная";
            render();
        } else {
            super.onBackPressed();
        }
    }

    private void normalizeIds() {

        Set<Long> used = new HashSet<>();
        boolean changed = false;

        for (int i = 0; i < orders.length(); i++) {
            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            long id = o.optLong("id", 0);

            if (id > 0 && id < Long.MAX_VALUE) {
                nextId = Math.max(nextId, id + 1);
            }
        }

        for (int i = 0; i < orders.length(); i++) {

            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            long id = o.optLong("id", 0);

            if (id <= 0 || used.contains(id)) {

                id = nextId++;

                try {
                    o.put("id", id);
                    changed = true;
                } catch (Exception ignored) {}
            }

            used.add(id);
        }

        if (changed) save();
    }

    private void save() {
        prefs().edit()
            .putString("orders", orders.toString())
            .putLong("nextId", nextId)
            .apply();
    }

    private int dp(int n) {
        return Math.round(n *
            getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);

        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(DARK);
        t.setPadding(0, dp(3), 0, dp(3));

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    private TextView muted(String value, int size) {
        TextView t = text(value, size, false);
        t.setTextColor(MUTED);
        return t;
    }

    private Button button(String label, Runnable action) {

        Button b = new Button(this);

        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setTextSize(15);
        b.setBackground(shape(BLUE, 12));

        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(48));

        p.setMargins(0, dp(6), 0, dp(6));

        b.setLayoutParams(p);

        return b;
    }

    private Button secondary(String label, Runnable action) {

        Button b = button(label, action);

        b.setBackground(shape(0xffeaf0ff, 12));
        b.setTextColor(BLUE);

        return b;
    }

    private LinearLayout card(LinearLayout parent) {

        LinearLayout c = vertical();

        c.setPadding(dp(14), dp(12), dp(14), dp(12));
        c.setBackground(shape(WHITE, 16));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(5), 0, dp(5));

        parent.addView(c, p);

        return c;
    }

    private String money(double n) {

        String pattern = Math.abs(n - Math.rint(n)) < 0.000001
            ? "%,.0f ₽" : "%,.2f ₽";

        return String.format(
            new Locale("ru", "RU"), pattern, n);
    }

    private String orderNumber(JSONObject o) {

        return String.format(
            Locale.ROOT,
            "№ %04d",
            o.optLong("id", 0));
    }

    private void toast(String s) {

        Toast.makeText(
            this, s, Toast.LENGTH_LONG).show();
    }

    private void hideKeyboard() {

        View v = getCurrentFocus();

        if (v != null) {

            InputMethodManager manager =
                (InputMethodManager)
                getSystemService(INPUT_METHOD_SERVICE);

            if (manager != null) {
                manager.hideSoftInputFromWindow(
                    v.getWindowToken(), 0);
            }

            v.clearFocus();
        }
    }

    private void render() {

        editing = false;

        root = vertical();
        root.setBackgroundColor(BG);

        setContentView(root);

        LinearLayout header = vertical();

        header.setPadding(
            dp(18), dp(8), dp(18), dp(8));

        header.addView(muted("МАСТЕР PRO", 12));
        header.addView(text(page, 26, true));

        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        content = vertical();

        content.setPadding(
            dp(16), 0, dp(16), dp(16));

        scroll.addView(content);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        switch (page) {

            case "Заказы":
                orderList();
                break;

            case "Клиенты":
                clients();
                break;

            case "Финансы":
                finance();
                break;

            case "Настройки":
                settings();
                break;

            default:
                dashboard();
        }

        addNavigation();
    }

    private void addNavigation() {

        LinearLayout nav = horizontal();

        nav.setBackgroundColor(WHITE);
        nav.setPadding(dp(3), dp(5), dp(3), dp(5));

        String[] tabs = {
            "Главная",
            "Заказы",
            "Клиенты",
            "Финансы",
            "Настройки"
        };

        for (int i = 0; i < tabs.length; i++) {

            final String tab = tabs[i];

            boolean selected = page.equals(tab);

            LinearLayout item = vertical();

            item.setGravity(Gravity.CENTER);
            item.setPadding(0, dp(4), 0, dp(4));

            if (selected) {
                item.setBackground(
                    shape(0xffeaf0ff, 12));
            }

            item.addView(
                new NavIcon(i, selected ? BLUE : MUTED),
                new LinearLayout.LayoutParams(
                    dp(24), dp(24)));

            TextView label = text(tab, 10, selected);

            label.setTextColor(
                selected ? BLUE : MUTED);

            label.setGravity(Gravity.CENTER);

            item.addView(label);

            item.setContentDescription(tab);

            item.setOnClickListener(v -> {
                hideKeyboard();
                page = tab;
                render();
            });

            nav.addView(item,
                new LinearLayout.LayoutParams(
                    0, -2, 1));
        }

        root.addView(nav);
    }

    private class NavIcon extends View {

        final int kind, color;
        final Paint p = new Paint(3);

        NavIcon(int k, int c) {
            super(MainActivity.this);
            kind = k;
            color = c;
        }

        @Override
        protected void onDraw(Canvas c) {

            super.onDraw(c);

            c.save();

            c.scale(
                getWidth() / 24f,
                getHeight() / 24f);

            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.8f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);

            Path path = new Path();

            switch (kind) {

                case 0:

                    path.moveTo(3, 11);
                    path.lineTo(12, 3);
                    path.lineTo(21, 11);
                    path.moveTo(5, 10);
                    path.lineTo(5, 21);
                    path.lineTo(19, 21);
                    path.lineTo(19, 10);
                    path.moveTo(10, 21);
                    path.lineTo(10, 15);
                    path.lineTo(14, 15);
                    path.lineTo(14, 21);

                    c.drawPath(path, p);

                    break;

                case 1:

                    c.drawRoundRect(
                        5, 4, 19, 21, 2, 2, p);

                    c.drawLine(9, 3, 15, 3, p);

                    for (int y = 9; y <= 17; y += 4) {
                        c.drawLine(9, y, 15, y, p);
                    }

                    break;

                case 2:

                    c.drawCircle(12, 7, 4, p);

                    c.drawRoundRect(
                        4, 14, 20, 22, 4, 4, p);

                    break;

                case 3:

                    c.drawLine(3, 21, 21, 21, p);
                    c.drawLine(6, 18, 6, 12, p);
                    c.drawLine(12, 18, 12, 5, p);
                    c.drawLine(18, 18, 18, 9, p);

                    break;

                default:

                    c.drawCircle(12, 12, 7, p);
                    c.drawCircle(12, 12, 3, p);

                    for (int a = 0; a < 8; a++) {

                        double r = a * Math.PI / 4;

                        c.drawLine(
                            (float)(12 + 7 * Math.cos(r)),
                            (float)(12 + 7 * Math.sin(r)),
                            (float)(12 + 10 * Math.cos(r)),
                            (float)(12 + 10 * Math.sin(r)),
                            p);
                    }
            }

            c.restore();
        }
    }

    private boolean isActive(String status) {

        return !status.equals("Выполнен") &&
               !status.equals("Отменён");
    }

    private void dashboard() {

        int active = 0;
        int done = 0;

        double revenue = 0;

        for (int i = 0; i < orders.length(); i++) {

            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            String s = o.optString("status");

            if (s.equals("Выполнен")) {

                done++;
                revenue += o.optDouble("price", 0);

            } else if (isActive(s)) {

                active++;
            }
        }

        LinearLayout hero = card(content);

        hero.setBackground(shape(BLUE, 18));

        TextView label = text(
            "Выручка по выполненным заказам",
            14, false);

        label.setTextColor(0xffe1eaff);
        hero.addView(label);

        TextView amount = text(
            money(revenue), 32, true);

        amount.setTextColor(WHITE);
        hero.addView(amount);

        TextView sub = text(
            "За всё время", 12, false);

        sub.setTextColor(0xffe1eaff);
        hero.addView(sub);

        pair(
            "Активные",
            String.valueOf(active),
            "Выполнено",
            String.valueOf(done));

        content.addView(button(
            "+ Новый заказ",
            () -> editOrder(-1)));

        content.addView(text(
            "Последние заказы", 19, true));

        for (int i = orders.length() - 1;
             i >= Math.max(0, orders.length() - 5);
             i--) {

            showOrder(content, i);
        }

        if (orders.length() == 0) {
            empty(content, "Заказов пока нет");
        }
    }

    private void empty(
        LinearLayout parent, String message) {

        LinearLayout c = card(parent);

        TextView t = muted(message, 15);

        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(16), 0, dp(16));

        c.addView(t);
    }

    private void orderList() {

        content.addView(button(
            "+ Новый заказ",
            () -> editOrder(-1)));

        EditText search = new EditText(this);

        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("Имя, телефон, номер заказа");
        search.setText(searchQuery);

        styleInput(search);

        content.addView(search);

        Spinner filterSpinner = spinner(
            content,
            "Фильтр заказов",
            filters,
            filter);

        LinearLayout list = vertical();

        content.addView(list);

        fillOrders(list);

        search.addTextChangedListener(
            new TextWatcher() {

                public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {}

                public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                    searchQuery = s.toString();
                    fillOrders(list);
                }

                public void afterTextChanged(
                    Editable e) {}
            });

        filterSpinner.setOnItemSelectedListener(
            new AdapterView.OnItemSelectedListener() {

                public void onItemSelected(
                    AdapterView<?> parent,
                    View view,
                    int position,
                    long id) {

                    filter = filters[position];
                    fillOrders(list);
                }

                public void onNothingSelected(
                    AdapterView<?> parent) {}
            });

        content.setFocusableInTouchMode(true);
        content.requestFocus();
    }

    private void fillOrders(LinearLayout list) {

        list.removeAllViews();

        String q = searchQuery.trim()
            .toLowerCase(Locale.ROOT);

        for (int i = orders.length() - 1;
             i >= 0; i--) {

            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            String status = o.optString("status");

            boolean matchesFilter =
                filter.equals("Все заказы") ||
                (filter.equals("Активные") &&
                    isActive(status)) ||
                filter.equals(status);

            String searchable =
                orderNumber(o) + " " +
                o.optString("name") + " " +
                o.optString("phone") + " " +
                o.optString("address") + " " +
                o.optString("device") + " " +
                o.optString("problem") + " " +
                o.optString("notes");

            boolean matchesSearch =
                searchable.toLowerCase(Locale.ROOT)
                    .contains(q);

            if (matchesFilter && matchesSearch) {
                showOrder(list, i);
            }
        }

        if (list.getChildCount() == 0) {
            empty(list, "Заказы не найдены");
        }
    }

    private int statusColor(String s) {

        switch (s) {

            case "Выполнен":
                return GREEN;

            case "Готов к выдаче":
                return 0xff0f766e;

            case "Отменён":
                return RED;

            case "Ожидает запчасти":
                return 0xffa16207;

            case "В работе":
                return 0xff7040b5;

            case "Согласован":
                return 0xff0369a1;

            default:
                return BLUE;
        }
    }

    private void showOrder(
        LinearLayout parent, int index) {

        JSONObject o = orders.optJSONObject(index);

        if (o == null) return;

        LinearLayout c = card(parent);

        c.addView(muted(orderNumber(o), 12));

        LinearLayout row = horizontal();

        String s = o.optString("status");

        TextView badge = text(s + "  ▾", 12, true);

        int color = statusColor(s);

        badge.setTextColor(color);

        badge.setBackground(
            shape(
                (color & 0xffffff) | 0x18000000,
                8));

        badge.setPadding(
            dp(8), dp(5), dp(8), dp(5));

        badge.setOnClickListener(
            v -> quickStatus(index));

        row.addView(badge,
            new LinearLayout.LayoutParams(
                0, -2, 1));

        TextView price = text(
            money(o.optDouble("price", 0)),
            17, true);

        price.setPadding(dp(8), 0, 0, 0);

        row.addView(price);

        c.addView(row);

        c.addView(text(
            o.optString("name"), 19, true));

        c.addView(muted(
            o.optString("device"), 14));

        c.addView(text(
            o.optString("problem"), 15, false));

        c.addView(muted(
            o.optString("type") + " • " +
            o.optString("date"), 12));

        if (s.equals("Выполнен")) {

            double profit =
                o.optDouble("price", 0) -
                o.optDouble("expense", 0);

            TextView p = text(
                "Прибыль: " + money(profit),
                13, true);

            p.setTextColor(profit >= 0 ? GREEN : RED);

            c.addView(p);
        }

        String warranty = o.optString("warranty");

        if (!warranty.isEmpty() &&
            !warranty.equals("0") &&
            !warranty.equals("Без гарантии")) {

            c.addView(muted(
                "Гарантия до: " + warranty, 12));
        }

        c.setOnClickListener(
            v -> editOrder(index));
    }

    private void quickStatus(int index) {

        JSONObject o = orders.optJSONObject(index);

        if (o == null) return;

        int current = Arrays.asList(statuses)
            .indexOf(o.optString("status"));

        new AlertDialog.Builder(this)

            .setTitle(
                "Статус заказа " + orderNumber(o))

            .setSingleChoiceItems(
                statuses,
                current,
                (dialog, which) -> {

                    try {

                        o.put("status", statuses[which]);

                        save();

                        dialog.dismiss();

                        render();

                        toast("Статус обновлён");

                    } catch (Exception e) {
                        toast("Не удалось изменить статус");
                    }
                })

            .setNegativeButton("Отмена", null)

            .show();
    }

    private void styleInput(EditText e) {

        GradientDrawable d =
            shape(0xfff8fafc, 10);

        d.setStroke(dp(1), 0xffdce3ed);

        e.setBackground(d);
        e.setTextColor(DARK);
        e.setHintTextColor(MUTED);

        e.setPadding(
            dp(12), dp(10), dp(12), dp(10));

        e.setMinHeight(dp(46));
    }

    private EditText field(
        LinearLayout layout,
        String label,
        String value) {

        layout.addView(text(label, 13, true));

        EditText e = new EditText(this);

        e.setTextSize(15);
        e.setText(value);

        styleInput(e);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, 0, 0, dp(8));

        layout.addView(e, p);

        return e;
    }

    private Spinner spinner(
        LinearLayout layout,
        String label,
        String[] values,
        String selected) {

        layout.addView(text(label, 13, true));

        Spinner s = new Spinner(this);

        ArrayAdapter<String> a =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                values);

        a.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);

        s.setAdapter(a);

        s.setSelection(
            Math.max(
                0,
                Arrays.asList(values)
                    .indexOf(selected)));

        s.setMinimumHeight(dp(46));

        layout.addView(s);

        return s;
    }

    private String formatDate(
        Date date, String pattern) {

        return new SimpleDateFormat(
            pattern,
            Locale.ROOT).format(date);
    }

    private Calendar parseCalendar(String value) {

        Calendar calendar = Calendar.getInstance();

        String[] patterns = {
            "dd.MM.yyyy HH:mm",
            "dd.MM.yy HH:mm",
            "dd.MM.yyyy",
            "dd.MM.yy"
        };

        for (String pattern : patterns) {

            try {

                SimpleDateFormat format =
                    new SimpleDateFormat(
                        pattern, Locale.ROOT);

                format.setLenient(false);

                java.text.ParsePosition position =
                    new java.text.ParsePosition(0);

                Date parsed = format.parse(
                    value, position);

                if (parsed != null &&
                    position.getIndex() == value.length()) {

                    calendar.setTime(parsed);

                    break;
                }

            } catch (Exception ignored) {}
        }

        return calendar;
    }

    private void pickDate(
        EditText target, boolean withTime) {

        Calendar cal = parseCalendar(
            target.getText().toString());

        new DatePickerDialog(
            this,
            (view, year, month, day) -> {

                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, month);
                cal.set(Calendar.DAY_OF_MONTH, day);

                if (withTime) {

                    new TimePickerDialog(
                        this,
                        (timeView, hour, minute) -> {

                            cal.set(
                                Calendar.HOUR_OF_DAY, hour);

                            cal.set(
                                Calendar.MINUTE, minute);

                            target.setText(
                                formatDate(
                                    cal.getTime(),
                                    "dd.MM.yyyy HH:mm"));

                        },
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        true).show();

                } else {

                    target.setText(
                        formatDate(
                            cal.getTime(),
                            "dd.MM.yyyy"));
                }

            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void warrantyPicker(EditText target) {

        String[] labels = {
            "Без гарантии",
            "7 дней",
            "14 дней",
            "30 дней",
            "60 дней",
            "90 дней",
            "180 дней",
            "365 дней",
            "Выбрать дату вручную"
        };

        int[] days = {
            0, 7, 14, 30, 60, 90, 180, 365
        };

        new AlertDialog.Builder(this)

            .setTitle("Срок гарантии")

            .setItems(labels, (dialog, which) -> {

                if (which == 0) {

                    target.setText("Без гарантии");

                } else if (which == 8) {

                    pickDate(target, false);

                } else {

                    Calendar cal =
                        Calendar.getInstance();

                    cal.add(
                        Calendar.DAY_OF_YEAR,
                        days[which]);

                    target.setText(
                        formatDate(
                            cal.getTime(),
                            "dd.MM.yyyy"));
                }
            })

            .setNegativeButton("Отмена", null)

            .show();
    }

    private void callClient(String phone) {

        phone = phone.trim();

        if (phone.isEmpty()) {

            toast("Телефон клиента не указан");

            return;
        }

        try {

            Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.fromParts("tel", phone, null));

            startActivity(intent);

        } catch (Exception e) {

            toast("Не удалось открыть приложение телефона");
        }
    }

    private void confirmExitEditor() {

        new AlertDialog.Builder(this)

            .setTitle("Закрыть редактор?")

            .setMessage(
                "Несохранённые изменения будут потеряны.")

            .setNegativeButton("Продолжить", null)

            .setPositiveButton("Закрыть", (d, w) -> {

                hideKeyboard();

                render();
            })

            .show();
    }

    private void editOrder(int index) {

        JSONObject old = index < 0 ?
            new JSONObject() :
            orders.optJSONObject(index);

        if (old == null) return;

        hideKeyboard();

        editing = true;

        LinearLayout editor = vertical();

        editor.setBackgroundColor(BG);

        setContentView(editor);

        LinearLayout header = vertical();

        header.setPadding(
            dp(16), dp(8), dp(16), dp(8));

        TextView back = text("‹  Назад", 16, true);

        back.setTextColor(BLUE);

        back.setOnClickListener(
            v -> confirmExitEditor());

        header.addView(back);

        header.addView(text(
            index < 0 ?
                "Новый заказ" :
                "Заказ " + orderNumber(old),
            25, true));

        editor.addView(header);

        ScrollView scroll = new ScrollView(this);

        LinearLayout form = vertical();

        form.setPadding(
            dp(16), 0, dp(16), dp(16));

        scroll.addView(form);

        editor.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout clientCard = card(form);

        clientCard.addView(text(
            "Клиент", 19, true));

        EditText name = field(
            clientCard,
            "Имя клиента",
            old.optString("name"));

        name.setSingleLine(true);

        EditText phone = field(
            clientCard,
            "Телефон",
            old.optString("phone"));

        phone.setInputType(
            android.text.InputType.TYPE_CLASS_PHONE);

        clientCard.addView(secondary(
            "Позвонить клиенту",
            () -> callClient(
                phone.getText().toString())));

        EditText address = field(
            clientCard,
            "Адрес",
            old.optString("address"));

        Spinner source = spinner(
            clientCard,
            "Источник клиента",
            new String[]{
                "Авито",
                "Рекомендация",
                "Повторный клиент",
                "Другое"
            },
            old.optString("source"));

        LinearLayout orderCard = card(form);

        orderCard.addView(text(
            "Информация о заказе", 19, true));

        Spinner type = spinner(
            orderCard,
            "Вид обслуживания",
            new String[]{
                "Выезд на дом",
                "Удалённо",
                "У мастера"
            },
            old.optString("type"));

        EditText device = field(
            orderCard,
            "Устройство / модель",
            old.optString("device"));

        EditText problem = field(
            orderCard,
            "Неисправность",
            old.optString("problem"));

        String dateValue = old.optString("date");

        if (index < 0 && dateValue.isEmpty()) {

            dateValue = formatDate(
                new Date(),
                "dd.MM.yyyy HH:mm");
        }

        EditText date = field(
            orderCard,
            "Дата и время",
            dateValue);

        date.setFocusable(false);

        date.setOnClickListener(
            v -> pickDate(date, true));

        orderCard.addView(secondary(
            "Выбрать дату и время",
            () -> pickDate(date, true)));

        Spinner status = spinner(
            orderCard,
            "Статус",
            statuses,
            old.optString("status"));

        LinearLayout financeCard = card(form);

        financeCard.addView(text(
            "Стоимость и расходы", 19, true));

        EditText price = field(
            financeCard,
            "Стоимость, ₽",
            old.optString("price"));

        EditText expense = field(
            financeCard,
            "Расходы, ₽",
            old.optString("expense"));

        price.setInputType(8194);
        expense.setInputType(8194);

        financeCard.addView(muted(
            "Расчётная прибыль", 14));

        TextView profit = text(
            money(0), 28, true);

        financeCard.addView(profit);

        Runnable updateProfit = () -> {

            try {

                double result =
                    number(price) - number(expense);

                profit.setText(money(result));

                profit.setTextColor(
                    result >= 0 ? GREEN : RED);

            } catch (Exception e) {

                profit.setText("—");
                profit.setTextColor(MUTED);
            }
        };

        TextWatcher watcher = new TextWatcher() {

            public void beforeTextChanged(
                CharSequence s, int start,
                int count, int after) {}

            public void onTextChanged(
                CharSequence s, int start,
                int before, int count) {

                updateProfit.run();
            }

            public void afterTextChanged(
                Editable e) {}
        };

        price.addTextChangedListener(watcher);
        expense.addTextChangedListener(watcher);

        updateProfit.run();

        LinearLayout extraCard = card(form);

        extraCard.addView(text(
            "Гарантия и примечания", 19, true));

        String warrantyValue =
            old.optString("warranty");

        if (warrantyValue.isEmpty() ||
            warrantyValue.equals("0")) {

            warrantyValue = "Без гарантии";
        }

        EditText warranty = field(
            extraCard,
            "Гарантия до",
            warrantyValue);

        warranty.setFocusable(false);

        warranty.setOnClickListener(
            v -> warrantyPicker(warranty));

        extraCard.addView(secondary(
            "Выбрать срок гарантии",
            () -> warrantyPicker(warranty)));

        extraCard.addView(muted(
            "Срок гарантии отсчитывается от текущей даты.",
            12));

        EditText notes = field(
            extraCard,
            "Примечания",
            old.optString("notes"));

        notes.setMinLines(3);

        if (index >= 0) {

            Button delete = secondary(
                "Удалить заказ",
                () -> new AlertDialog.Builder(this)

                    .setTitle("Удалить заказ?")

                    .setMessage(
                        "Восстановить его можно будет " +
                        "только из резервной копии.")

                    .setNegativeButton("Отмена", null)

                    .setPositiveButton(
                        "Удалить", (a, b) -> {

                            orders.remove(index);

                            save();

                            hideKeyboard();

                            render();
                        })

                    .show());

            delete.setTextColor(RED);

            delete.setBackground(
                shape(0xfffef2f2, 12));

            form.addView(delete);
        }

        LinearLayout bottom = vertical();

        bottom.setBackgroundColor(WHITE);

        bottom.setPadding(
            dp(16), dp(5), dp(16), dp(5));

        bottom.addView(button(
            "Сохранить заказ",
            () -> {

                if (name.getText().toString()
                    .trim().isEmpty()) {

                    name.setError(
                        "Укажи имя клиента");

                    name.requestFocus();

                    scroll.smoothScrollTo(0, 0);

                    return;
                }

                try {

                    double priceValue = number(price);
                    double expenseValue = number(expense);

                    JSONObject o =
                        new JSONObject(old.toString());

                    o.put("name",
                        name.getText().toString().trim());

                    o.put("phone",
                        phone.getText().toString().trim());

                    o.put("address",
                        address.getText().toString());

                    o.put("type",
                        type.getSelectedItem().toString());

                    o.put("device",
                        device.getText().toString());

                    o.put("problem",
                        problem.getText().toString());

                    o.put("date",
                        date.getText().toString());

                    o.put("status",
                        status.getSelectedItem().toString());

                    o.put("source",
                        source.getSelectedItem().toString());

                    o.put("price", priceValue);

                    o.put("expense", expenseValue);

                    o.put("warranty",
                        warranty.getText().toString());

                    o.put("notes",
                        notes.getText().toString());

                    o.put("updatedAt",
                        System.currentTimeMillis());

                    if (index < 0) {

                        o.put("id", nextId++);

                        o.put("createdAt",
                            System.currentTimeMillis());

                        orders.put(o);

                    } else {

                        orders.put(index, o);
                    }

                    save();

                    hideKeyboard();

                    render();

                    toast("Заказ сохранён");

                } catch (Exception e) {

                    toast(
                        "Проверь стоимость и расходы");
                }
            }));

        editor.addView(bottom);

        form.setFocusableInTouchMode(true);
        form.requestFocus();
    }

    private double number(EditText e) {

        String s = e.getText()
            .toString()
            .trim()
            .replace(" ", "")
            .replace("\u00a0", "")
            .replace(",", ".");

        if (s.isEmpty()) return 0;

        double n = Double.parseDouble(s);

        if (n < 0 ||
            Double.isNaN(n) ||
            Double.isInfinite(n)) {

            throw new IllegalArgumentException();
        }

        return n;
    }

    private void clients() {

        Set<String> seen = new HashSet<>();

        for (int i = orders.length() - 1;
             i >= 0; i--) {

            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            String phone = o.optString("phone");
            String name = o.optString("name");

            String key =
                phone.replaceAll("[^0-9]", "");

            if (key.length() == 11 &&
                key.startsWith("8")) {

                key = "7" + key.substring(1);
            }

            if (key.isEmpty()) {

                key = name.trim()
                    .toLowerCase(Locale.ROOT);
            }

            if (!seen.add(key)) continue;

            LinearLayout c = card(content);
            LinearLayout r = horizontal();

            TextView avatar = text(

                name.trim().isEmpty() ?
                    "?" :
                    name.trim()
                        .substring(0, 1)
                        .toUpperCase(Locale.ROOT),

                20, true);

            avatar.setTextColor(BLUE);
            avatar.setGravity(Gravity.CENTER);

            avatar.setBackground(
                shape(0xffeaf0ff, 24));

            r.addView(avatar,
                new LinearLayout.LayoutParams(
                    dp(46), dp(46)));

            LinearLayout details = vertical();

            details.setPadding(dp(12), 0, 0, 0);

            details.addView(text(
                name, 18, true));

            details.addView(muted(
                phone, 14));

            details.addView(muted(
                o.optString("address"), 13));

            r.addView(details,
                new LinearLayout.LayoutParams(
                    0, -2, 1));

            c.addView(r);

            if (!phone.trim().isEmpty()) {

                c.addView(secondary(
                    "Позвонить",
                    () -> callClient(phone)));
            }
        }

        if (seen.isEmpty()) {
            empty(content, "Клиентов пока нет");
        }
    }

    private void finance() {

        double revenue = 0;
        double expenses = 0;
        double avito = 0;

        int completed = 0;

        for (int i = 0; i < orders.length(); i++) {

            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            expenses += o.optDouble("expense", 0);

            if (o.optString("status")
                .equals("Выполнен")) {

                double p = o.optDouble("price", 0);

                revenue += p;
                completed++;

                if (o.optString("source")
                    .equals("Авито")) {

                    avito += p;
                }
            }
        }

        LinearLayout c = card(content);

        c.addView(muted(
            "Прибыль по заказам", 14));

        TextView profit = text(
            money(revenue - expenses),
            30, true);

        profit.setTextColor(
            revenue >= expenses ? GREEN : RED);

        c.addView(profit);

        c.addView(muted(
            "За всё время • без общих расходов и налогов",
            12));

        pair(
            "Выручка",
            money(revenue),
            "Расходы",
            money(expenses));

        pair(
            "Выполнено",
            String.valueOf(completed),
            "Средний чек",
            money(completed == 0 ?
                0 : revenue / completed));

        metric(
            "Выручка с Авито",
            money(avito));

        LinearLayout info = card(content);

        info.addView(muted(
            "Выручка учитывает выполненные заказы. " +
            "Расходы учитываются по всем заказам.",
            12));
    }

    private void pair(
        String a, String av,
        String b, String bv) {

        LinearLayout r = horizontal();

        r.setGravity(Gravity.TOP);

        content.addView(r);

        tile(r, a, av);
        tile(r, b, bv);
    }

    private void tile(
        LinearLayout r,
        String label,
        String value) {

        LinearLayout c = vertical();

        c.setBackground(
            shape(WHITE, 14));

        c.setPadding(
            dp(12), dp(12), dp(12), dp(12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                0, -2, 1);

        p.setMargins(
            dp(3), dp(5), dp(3), dp(5));

        r.addView(c, p);

        c.addView(muted(label, 13));

        TextView t = text(value, 21, true);

        t.setMaxLines(1);

        t.setAutoSizeTextTypeUniformWithConfiguration(
            12, 21, 1,
            android.util.TypedValue.COMPLEX_UNIT_SP);

        c.addView(t);
    }

    private void metric(
        String label, String value) {

        LinearLayout c = card(content);

        c.addView(muted(label, 14));

        c.addView(text(value, 25, true));
    }

    private void settings() {

        LinearLayout c = card(content);

        c.addView(text(
            "Резервное копирование",
            19, true));

        c.addView(muted(
            "Сохраните свои заказы и данные клиентов.",
            14));

        c.addView(text(
            "Всего заказов: " + orders.length(),
            16, true));

        c.addView(button(
            "Создать резервную копию",
            () -> createBackup()));

        c.addView(button(
            "Восстановить данные",
            () -> selectBackup()));

        c.addView(muted(
            "Храните резервные копии в безопасном месте. " +
            "Они содержат персональные данные клиентов.",
            13));

        LinearLayout info = card(content);

        info.addView(text(
            "О приложении", 19, true));

        info.addView(text(
            "Мастер PRO 2.2", 16, true));

        info.addView(muted(
            "Учёт заказов, клиентов и финансов",
            14));

        info.addView(muted(
            "Данные хранятся локально на устройстве.",
            14));

        info.addView(muted(
            "Управление заказами • версия 2.2",
            13));
    }

    private void createBackup() {

        Intent intent = new Intent(
            Intent.ACTION_CREATE_DOCUMENT);

        intent.addCategory(
            Intent.CATEGORY_OPENABLE);

        intent.setType("application/json");

        String date = formatDate(
            new Date(),
            "yyyy-MM-dd_HH-mm-ss");

        intent.putExtra(
            Intent.EXTRA_TITLE,
            "MasterPRO_" + date + ".json");

        try {

            startActivityForResult(
                intent, BACKUP_REQUEST);

        } catch (Exception e) {

            toast(
                "Не удалось открыть выбор файла");
        }
    }

    private void selectBackup() {

        Intent intent = new Intent(
            Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(
            Intent.CATEGORY_OPENABLE);

        intent.setType("*/*");

        try {

            startActivityForResult(
                intent, RESTORE_REQUEST);

        } catch (Exception e) {

            toast(
                "Не удалось открыть выбор файла");
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data) {

        super.onActivityResult(
            requestCode, resultCode, data);

        if (resultCode != RESULT_OK ||
            data == null ||
            data.getData() == null) {

            return;
        }

        Uri uri = data.getData();

        if (requestCode == BACKUP_REQUEST) {

            exportBackup(uri);

        } else if (requestCode == RESTORE_REQUEST) {

            importBackup(uri);
        }
    }

    private void exportBackup(Uri uri) {

        try {

            JSONObject backup = new JSONObject();

            backup.put("app", "MasterPRO");

            backup.put("version", 1);

            backup.put(
                "createdAt",
                System.currentTimeMillis());

            backup.put("nextId", nextId);

            backup.put("orders", orders);

            try (OutputStream out =
                getContentResolver()
                    .openOutputStream(uri, "wt")) {

                if (out == null) {
                    throw new IOException();
                }

                out.write(
                    backup.toString(2)
                        .getBytes("UTF-8"));

                out.flush();
            }

            toast(
                "Резервная копия успешно сохранена");

        } catch (Exception e) {

            toast(
                "Ошибка создания резервной копии");
        }
    }

    private void importBackup(Uri uri) {

        try {

            ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

            try (InputStream in =
                getContentResolver()
                    .openInputStream(uri)) {

                if (in == null) {
                    throw new IOException();
                }

                byte[] bytes = new byte[4096];

                int count;

                while ((count = in.read(bytes)) != -1) {

                    if (buffer.size() + count >
                        10 * 1024 * 1024) {

                        throw new IOException(
                            "Файл слишком большой");
                    }

                    buffer.write(bytes, 0, count);
                }
            }

            JSONObject backup = new JSONObject(
                buffer.toString("UTF-8"));

            if (!"MasterPRO".equals(
                backup.optString("app")) ||

                backup.optInt("version") != 1) {

                throw new IllegalArgumentException();
            }

            JSONArray restored =
                backup.getJSONArray("orders");

            validateBackup(restored);

            long restoredNextId =
                Math.max(
                    nextId,
                    backup.optLong("nextId", 1));

            new AlertDialog.Builder(this)

                .setTitle(
                    "Восстановление данных")

                .setMessage(
                    "Текущих заказов: " +
                    orders.length() +

                    "\nЗаказов в копии: " +
                    restored.length() +

                    "\n\nВсе текущие данные будут заменены. " +

                    "Рекомендуется предварительно создать " +
                    "резервную копию.\n\nПродолжить?")

                .setNegativeButton(
                    "Отмена", null)

                .setPositiveButton(
                    "Восстановить", (d, w) -> {

                        boolean saved =
                            prefs().edit()

                            .putString(
                                "orders",
                                restored.toString())

                            .putLong(
                                "nextId",
                                restoredNextId)

                            .commit();

                        if (saved) {

                            orders = restored;

                            nextId = restoredNextId;

                            normalizeIds();

                            render();

                            toast(
                                "Данные успешно восстановлены");

                        } else {

                            toast(
                                "Ошибка сохранения данных");
                        }
                    }).show();

        } catch (Exception e) {

            toast(
                "Некорректный файл резервной копии");
        }
    }

    private void validateBackup(
        JSONArray restored) throws JSONException {

        for (int i = 0; i < restored.length(); i++) {

            JSONObject o =
                restored.getJSONObject(i);

            if (o.optString("name")
                .trim().isEmpty() ||

                !Arrays.asList(statuses).contains(
                    o.optString("status"))) {

                throw new IllegalArgumentException();
            }

            double price = o.getDouble("price");

            double expense = o.getDouble("expense");

            if (price < 0 ||
                expense < 0 ||
                Double.isNaN(price) ||
                Double.isNaN(expense) ||
                Double.isInfinite(price) ||
                Double.isInfinite(expense)) {

                throw new IllegalArgumentException();
            }
        }
    }
}
