
                throw new IllegalArgumentException();
            }
        }
    }

    // Планирование 2.5: отдельная дата, без изменения финансовой даты.
    private boolean calendarMode = false;
    private long selectedDay = System.currentTimeMillis();
    private final Calendar month = Calendar.getInstance();
    private String pendingPlan = "";

    private Date scheduled(JSONObject o) {
        return o == null ? null : parseDate(o.optString("scheduledDate"));
    }
    private long followingDay(long day) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(startOfDay(day)); c.add(Calendar.DAY_OF_YEAR, 1);
        return c.getTimeInMillis();
    }
    private ArrayList<Integer> plannedOrders(long from, long to) {
        ArrayList<Integer> result = new ArrayList<>();
        for (int i=0; i<orders.length(); i++) {
            JSONObject o = orders.optJSONObject(i); Date d = scheduled(o);
            if (d != null && isActive(o.optString("status")) && d.getTime() >= from && d.getTime() < to) result.add(i);
        }
        Collections.sort(result, (a,b) -> scheduled(orders.optJSONObject(a)).compareTo(scheduled(orders.optJSONObject(b))));
        return result;
    }
    private void nextVisit() {
        LinearLayout c = card(content);
        c.addView(text("Ближайший выезд", 19, true));
        for (int i : plannedOrders(System.currentTimeMillis(), Long.MAX_VALUE)) {
            JSONObject o = orders.optJSONObject(i);
            if (!o.optString("type").equals("Выезд на дом")) continue;
            c.addView(text(o.optString("scheduledDate"), 19, true));
            c.addView(text(o.optString("name"), 16, true));
            c.addView(muted(o.optString("address"), 14));
            c.addView(secondary("Открыть заказ", () -> editOrder(i)));
            break;
        }
        if (c.getChildCount()==1) c.addView(muted("Нет запланированных выездов", 14));
        c.addView(secondary("Открыть календарь", () -> {page="Заказы"; calendarMode=true; render();}));
    }
    private void planning() {
        LinearLayout c = card(content);
        LinearLayout header = horizontal();
        TextView prev = text("‹", 28, true), next = text("›", 28, true);
        prev.setGravity(Gravity.CENTER); next.setGravity(Gravity.CENTER);
        prev.setTextColor(BLUE); next.setTextColor(BLUE);
        header.addView(prev,new LinearLayout.LayoutParams(dp(44),dp(44)));
        TextView title = text(new SimpleDateFormat("LLLL yyyy",new Locale("ru","RU")).format(month.getTime()),18,true);
        title.setGravity(Gravity.CENTER); header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(next,new LinearLayout.LayoutParams(dp(44),dp(44))); c.addView(header);
        prev.setOnClickListener(v -> {month.set(Calendar.DAY_OF_MONTH,1); month.add(Calendar.MONTH,-1); selectedDay=month.getTimeInMillis(); render();});
        next.setOnClickListener(v -> {month.set(Calendar.DAY_OF_MONTH,1); month.add(Calendar.MONTH,1); selectedDay=month.getTimeInMillis(); render();});
        LinearLayout weekdays=horizontal();
        for(String day:new String[]{"Пн","Вт","Ср","Чт","Пт","Сб","Вс"}) {
            TextView t=muted(day,12); t.setGravity(Gravity.CENTER); weekdays.addView(t,new LinearLayout.LayoutParams(0,dp(28),1));
        }
        c.addView(weekdays);
        Calendar cursor=(Calendar)month.clone(); cursor.set(Calendar.DAY_OF_MONTH,1);
        int offset=(cursor.get(Calendar.DAY_OF_WEEK)+5)%7;
        int days=cursor.getActualMaximum(Calendar.DAY_OF_MONTH);
        for(int row=0;row<(offset+days+6)/7;row++) {
            LinearLayout line=horizontal();
            for(int col=0;col<7;col++) {
                int day=row*7+col-offset+1;
                TextView cell=text("",14,true); cell.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1); p.setMargins(dp(2),dp(2),dp(2),dp(2)); line.addView(cell,p);
                if(day<1 || day>days) continue;
                cursor.set(Calendar.DAY_OF_MONTH,day); final long when=startOfDay(cursor.getTimeInMillis());
                int count=plannedOrders(when,followingDay(when)).size();
                cell.setText(day+(count==0?"":"\n"+count+" •"));
                int bg=count==0?0xfff3f6fb:count==1?0xffdcfce7:count<=3?0xffffedd5:0xfffee2e2;
                GradientDrawable shape=shape(bg,8);
                if(when==startOfDay(selectedDay)) shape.setStroke(dp(2),BLUE);
                cell.setBackground(shape); cell.setOnClickListener(v -> {selectedDay=when; render();});
            }
            c.addView(line);
        }
        c.addView(muted("Зелёный: 1 • Оранжевый: 2–3 • Красный: 4+",11));
        c.addView(secondary("Сегодня", () -> {selectedDay=System.currentTimeMillis(); month.setTimeInMillis(selectedDay); render();}));
        content.addView(text(formatDate(new Date(selectedDay),"dd.MM.yyyy"),19,true));
        content.addView(button("+ Заказ на выбранный день", () -> {
            pendingPlan=formatDate(new Date(selectedDay),"dd.MM.yyyy")+" 10:00"; editOrder(-1);
        }));
        scheduleList(startOfDay(selectedDay),followingDay(selectedDay));
        long today=startOfDay(System.currentTimeMillis()), tomorrow=followingDay(today);
        content.addView(text("Сегодня",19,true)); scheduleList(today,tomorrow);
        content.addView(text("Завтра",19,true)); scheduleList(tomorrow,followingDay(tomorrow));
        content.addView(text("Просроченные заказы",19,true)); scheduleList(Long.MIN_VALUE,System.currentTimeMillis());
    }
    private void scheduleList(long from,long to) {
        ArrayList<Integer> ids=plannedOrders(from,to);
        if(ids.isEmpty()) {empty(content,"Нет заказов"); return;}
        for(int i:ids) {
            JSONObject o=orders.optJSONObject(i);
            showOrder(content,i);
            content.addView(secondary("Перенести / изменить время", () -> editOrder(i)));
            if(scheduled(o).getTime()>System.currentTimeMillis())
                content.addView(secondary("Напоминание в календаре телефона", () -> calendarReminder(o)));
        }
    }
    private void calendarReminder(JSONObject o) {
        Date d=scheduled(o); if(d==null) return;
        Intent intent=new Intent(Intent.ACTION_INSERT, android.provider.CalendarContract.Events.CONTENT_URI);
        intent.putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME,d.getTime());
        intent.putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME,d.getTime()+3600000L);
        intent.putExtra(android.provider.CalendarContract.Events.TITLE,"Мастер PRO: "+o.optString("name"));
        intent.putExtra(android.provider.CalendarContract.Events.EVENT_LOCATION,o.optString("address"));
        intent.putExtra(android.provider.CalendarContract.Events.DESCRIPTION,orderNumber(o)+" — "+o.optString("problem"));
        try {startActivity(intent); toast("Выбери время напоминания и сохрани событие в календаре телефона.");}
        catch(Exception e) {toast("На телефоне нет доступного приложения календаря");}
    }
}
