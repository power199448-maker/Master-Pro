package com.masterpro.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {

    private final int BLUE = Color.rgb(45, 100, 210);
    private final int DARK = Color.rgb(30, 41, 59);
    private final int BG = Color.rgb(244, 246, 250);

    private LinearLayout root;
    private LinearLayout content;
    private JSONArray orders = new JSONArray();
    private String page = "Главная";

    private final String[] statuses = {
        "Новый", "Согласован", "В работе",
        "Ожидает запчасти", "Готов к выдаче",
        "Выполнен", "Отменён"
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        try {
            orders = new JSONArray(
                getSharedPreferences("masterpro", 0)
                .getString("orders", "[]"));
        } catch (Exception e) {
            orders = new JSONArray();
        }
        render();
    }

    private int dp(int n) {
        return Math.round(n *
            getResources().getDisplayMetrics().density);
    }

    private void save() {
        getSharedPreferences("masterpro", 0)
            .edit().putString("orders", orders.toString())
            .apply();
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

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(DARK);
        t.setPadding(0, dp(5), 0, dp(5));
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackground(shape(BLUE, 10));
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(48));
        p.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(p);
        return b;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = vertical();
        c.setPadding(dp(16), dp(12), dp(16), dp(12));
        c.setBackground(shape(Color.WHITE, 14));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(6), 0, dp(6));
        parent.addView(c, p);
        return c;
    }

    private String money(double n) {
        return String.format(new Locale("ru", "RU"),
            "%,.0f ₽", n);
    }

    private void render() {
        root = vertical();
        root.setBackgroundColor(BG);
        root.setPadding(dp(14), dp(8), dp(14), dp(8));
        setContentView(root);

        root.addView(text("Мастер PRO", 27, true));
        root.addView(text(page, 17, false));

        ScrollView scroll = new ScrollView(this);
        content = vertical();
        scroll.addView(content);
        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        if (page.equals("Главная")) {
            dashboard();
        } else if (page.equals("Заказы")) {
            orderList();
        } else if (page.equals("Клиенты")) {
            clients();
        } else if (page.equals("Финансы")) {
            finance();
        }

        LinearLayout nav = new LinearLayout(this);
        String[] tabs = {
            "Главная", "Заказы", "Клиенты", "Финансы"
        };

        for (String tab : tabs) {
            TextView item = text(tab, 12, page.equals(tab));
            item.setGravity(Gravity.CENTER);
            item.setTextColor(page.equals(tab) ? BLUE : DARK);
            item.setPadding(0, dp(15), 0, dp(15));
            item.setOnClickListener(v -> {
                page = tab;
                render();
            });
            nav.addView(item,
                new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(nav);
    }

    private void dashboard() {
        int active = 0;
        double revenue = 0;

        for (int i = 0; i < orders.length(); i++) {
            JSONObject o = orders.optJSONObject(i);
            if (o == null) continue;
            String s = o.optString("status");
            if (s.equals("Выполнен")) {
                revenue += o.optDouble("price", 0);
            } else if (!s.equals("Отменён")) {
                active++;
            }
        }

        LinearLayout c = card(content);
        c.addView(text("Активные заказы", 14, false));
        c.addView(text(String.valueOf(active), 32, true));
        c.addView(text("Выручка по выполненным заказам",
            14, false));
        c.addView(text(money(revenue), 28, true));

        content.addView(button("+ Новый заказ",
            () -> editOrder(-1)));

        content.addView(text("Последние заказы", 20, true));

        for (int i = orders.length() - 1;
             i >= Math.max(0, orders.length() - 5); i--) {
            showOrder(content, i);
        }

        if (orders.length() == 0) {
            content.addView(text("Заказов пока нет", 16, false));
        }
    }

    private void orderList() {
        content.addView(button("+ Новый заказ",
            () -> editOrder(-1)));

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setHint("Поиск по заказам и клиентам");
        content.addView(search);

        LinearLayout list = vertical();
        content.addView(list);
        fillOrders(list, "");

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(
                CharSequence s, int start, int count, int after) {}
            public void onTextChanged(
                CharSequence s, int start, int before, int count) {
                fillOrders(list, s.toString());
            }
            public void afterTextChanged(Editable e) {}
        });
    }

    private void fillOrders(LinearLayout list, String query) {
        list.removeAllViews();
        String q = query.toLowerCase(Locale.ROOT);
        for (int i = orders.length() - 1; i >= 0; i--) {
            JSONObject o = orders.optJSONObject(i);
            if (o != null && o.toString()
                .toLowerCase(Locale.ROOT).contains(q)) {
                showOrder(list, i);
            }
        }
    }

    private void showOrder(LinearLayout parent, int index) {
        JSONObject o = orders.optJSONObject(index);
        if (o == null) return;

        LinearLayout c = card(parent);
        TextView status = text(o.optString("status"), 13, true);
        status.setTextColor(BLUE);
        c.addView(status);
        c.addView(text(o.optString("name"), 20, true));
        c.addView(text(o.optString("device"), 14, false));
        c.addView(text(o.optString("problem"), 16, false));
        c.addView(text(o.optString("type") + " • " +
            o.optString("date"), 13, false));
        c.addView(text(money(o.optDouble("price", 0)),
            21, true));
        c.setOnClickListener(v -> editOrder(index));
    }

    private EditText field(LinearLayout layout,
                           String label, String value) {
        layout.addView(text(label, 14, true));
        EditText e = new EditText(this);
        e.setTextSize(16);
        e.setText(value);
        layout.addView(e);
        return e;
    }

    private Spinner spinner(LinearLayout layout,
                            String label,
                            String[] values,
                            String selected) {
        layout.addView(text(label, 14, true));
        Spinner s = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(adapter);
        int index = Arrays.asList(values).indexOf(selected);
        s.setSelection(Math.max(0, index));
        layout.addView(s);
        return s;
    }

    private void editOrder(int index) {
        JSONObject old = index < 0 ?
            new JSONObject() : orders.optJSONObject(index);

        LinearLayout form = vertical();
        form.setPadding(dp(18), dp(8), dp(18), dp(18));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        EditText name = field(form, "Имя клиента",
            old.optString("name"));
        EditText phone = field(form, "Телефон",
            old.optString("phone"));
        phone.setInputType(3);

        EditText address = field(form, "Адрес",
            old.optString("address"));

        Spinner type = spinner(form, "Вид обслуживания",
            new String[]{"Выезд на дом", "Удалённо",
                "У мастера"}, old.optString("type"));

        EditText device = field(form, "Устройство / модель",
            old.optString("device"));

        EditText problem = field(form, "Неисправность",
            old.optString("problem"));

        EditText date = field(form, "Дата и время",
            old.optString("date"));

        Spinner status = spinner(form, "Статус",
            statuses, old.optString("status"));

        Spinner source = spinner(form, "Источник клиента",
            new String[]{"Авито", "Рекомендация",
                "Повторный клиент", "Другое"},
            old.optString("source"));

        EditText price = field(form, "Стоимость, ₽",
            old.optString("price"));
        price.setInputType(8194);

        EditText expense = field(form, "Расходы, ₽",
            old.optString("expense"));
        expense.setInputType(8194);

        EditText warranty = field(form, "Гарантия до",
            old.optString("warranty"));

        EditText notes = field(form, "Примечания",
            old.optString("notes"));

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle(index < 0 ? "Новый заказ" : "Редактирование")
            .setView(scroll)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null);

        if (index >= 0) {
            builder.setNeutralButton("Удалить", (d, w) ->
                new AlertDialog.Builder(this)
                    .setTitle("Удалить заказ?")
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Удалить", (a, b) -> {
                        orders.remove(index);
                        save();
                        render();
                    }).show());
        }

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {
                if (name.getText().toString().trim().isEmpty()) {
                    name.setError("Укажи имя клиента");
                    return;
                }

                try {
                    JSONObject o = new JSONObject();
                    o.put("name", name.getText().toString());
                    o.put("phone", phone.getText().toString());
                    o.put("address", address.getText().toString());
                    o.put("type", type.getSelectedItem().toString());
                    o.put("device", device.getText().toString());
                    o.put("problem", problem.getText().toString());
                    o.put("date", date.getText().toString());
                    o.put("status", status.getSelectedItem().toString());
                    o.put("source", source.getSelectedItem().toString());
                    o.put("price", number(price));
                    o.put("expense", number(expense));
                    o.put("warranty", warranty.getText().toString());
                    o.put("notes", notes.getText().toString());

                    if (index < 0) orders.put(o);
                    else orders.put(index, o);

                    save();
                    dialog.dismiss();
                    render();
                } catch (Exception e) {
                    Toast.makeText(this,
                        "Проверь введённые данные",
                        Toast.LENGTH_SHORT).show();
                }
            });
    }

    private double number(EditText e) {
        String s = e.getText().toString()
            .trim().replace(",", ".");
        if (s.isEmpty()) return 0;
        double n = Double.parseDouble(s);
        if (n < 0 || Double.isNaN(n) ||
            Double.isInfinite(n)) {
            throw new IllegalArgumentException();
        }
        return n;
    }

    private void clients() {
        Set<String> seen = new HashSet<>();
        for (int i = orders.length() - 1; i >= 0; i--) {
            JSONObject o = orders.optJSONObject(i);
            if (o == null) continue;
            String phone = o.optString("phone");
            String key = phone.replaceAll("[^0-9]", "");
            if (key.isEmpty()) key = o.optString("name");
            if (!seen.add(key)) continue;

            LinearLayout c = card(content);
            c.addView(text(o.optString("name"), 20, true));
            c.addView(text(phone, 16, false));
            c.addView(text(o.optString("address"), 14, false));
        }

        if (seen.isEmpty()) {
            content.addView(text("Клиентов пока нет", 16, false));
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

            if (o.optString("status").equals("Выполнен")) {
                double p = o.optDouble("price", 0);
                revenue += p;
                completed++;
                if (o.optString("source").equals("Авито")) {
                    avito += p;
                }
            }
        }

        metric("Выручка по выполненным заказам", money(revenue));
        metric("Расходы по заказам", money(expenses));
        metric("Прибыль по заказам", money(revenue - expenses));
        metric("Выполнено заказов", String.valueOf(completed));
        metric("Средний чек", money(completed == 0 ?
            0 : revenue / completed));
        metric("Выручка с Авито", money(avito));
    }

    private void metric(String label, String value) {
        LinearLayout c = card(content);
        c.addView(text(label, 15, false));
        c.addView(text(value, 28, true));
    }
}
