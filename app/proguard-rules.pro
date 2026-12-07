# Preserve application entry points; Android and dependency consumer rules are also applied.
-keep class com.masterpro.app.MainActivity { public <init>(); }
-keep class com.masterpro.app.ChatPushService413 { public <init>(); }
-keep class com.masterpro.app.NotificationWorker { public <init>(); }
-keep class com.masterpro.app.ReminderReceiver { public <init>(); }

-keep class com.masterpro.app.MagicVoiceText491 { native <methods>; }
