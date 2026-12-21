package com.masterpro.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

/** Startup gate for core work notifications. Android retains the user's final choice. */
final class MagicPermissionGate4391 {
    static final int REQUEST = 94391;
    private static final String PREFS = "mp_permission_gate_4391";
    private final Activity activity;
    private AlertDialog dialog;
    private boolean requesting;
    MagicPermissionGate4391(Activity activity) { this.activity = activity; }
    private boolean runtimeMissing() {
        return Build.VERSION.SDK_INT >= 33 && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED;
    }
    private String blockedChannel() {
        NotificationManager nm = activity.getSystemService(NotificationManager.class);
        if (nm == null || !nm.areNotificationsEnabled()) return null;
        for (String id : new String[]{MagicWebPush43610.CHANNEL, ChatPushService413.CHANNEL}) {
            NotificationChannel channel = nm.getNotificationChannel(id);
            if (channel != null && channel.getImportance() == NotificationManager.IMPORTANCE_NONE) return id;
        }
        return null;
    }
    boolean ready() {
        NotificationManager nm = activity.getSystemService(NotificationManager.class);
        return !runtimeMissing() && nm != null && nm.areNotificationsEnabled() && blockedChannel() == null;
    }
    private boolean asked() { return activity.getSharedPreferences(PREFS, 0).getBoolean("asked", false); }
    private boolean canRequest() {
        return runtimeMissing() && (!asked() || activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS));
    }
    boolean refresh() {
        if (activity.isFinishing() || activity.isDestroyed()) return false;
        ChatPushService413.channel(activity);
        MagicWebPush43610.channel(activity);
        if (ready()) { close(); return true; }
        if (dialog == null || !dialog.isShowing()) {
            dialog = new AlertDialog.Builder(activity)
                    .setTitle("Необходимы уведомления")
                    .setMessage("Мастер PRO использует уведомления для новых заявок, заказов и сообщений. Включите уведомления приложения, чтобы продолжить работу.")
                    .setCancelable(false)
                    .setPositiveButton("Разрешить", null)
                    .setNegativeButton("Выйти", (d, w) -> activity.finish())
                    .create();
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> act());
        }
        String channel = blockedChannel();
        dialog.setMessage(channel == null ? "Разрешите уведомления Мастер PRO, чтобы не пропускать новые заявки, заказы и сообщения. Без уведомлений вход недоступен."
                : "В настройках Android отключён канал «" + (MagicWebPush43610.CHANNEL.equals(channel) ? "Заявки с сайта" : "Сообщения Мастер PRO") + "». Включите его, чтобы продолжить работу.");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setText(canRequest() ? "Разрешить" : "Открыть настройки");
        if (runtimeMissing() && !asked() && !requesting) request();
        return false;
    }
    private void act() {
        if (requesting) return;
        if (canRequest()) { request(); return; }
        String channel = blockedChannel();
        Intent intent = new Intent(channel == null ? Settings.ACTION_APP_NOTIFICATION_SETTINGS : Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName());
        if (channel != null) intent.putExtra(Settings.EXTRA_CHANNEL_ID, channel);
        try { activity.startActivity(intent); }
        catch (Exception ignored) {
            try { activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + activity.getPackageName()))); }
            catch (Exception unavailable) { Toast.makeText(activity,"Откройте настройки Android → Приложения → Мастер PRO → Уведомления",Toast.LENGTH_LONG).show(); }
        }
    }
    private void request() {
        if (requesting || !runtimeMissing()) return;
        activity.getSharedPreferences(PREFS, 0).edit().putBoolean("asked", true).apply();
        requesting = true;
        try { activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST); }
        catch (Exception e) { requesting = false; refresh(); }
    }
    void result() { requesting = false; }
    void close() { if (dialog != null) { dialog.dismiss(); dialog = null; } }
}
