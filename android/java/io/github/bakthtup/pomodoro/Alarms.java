package io.github.bakthtup.pomodoro;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.format.DateFormat;
import java.util.Date;

/** Alerts at the end of each phase, even with the app closed or the screen off. */
final class Alarms {
    private static final String PREFS = "timer";
    private static final String CHANNEL = "timer";
    private static final int ID = 1;
    private static final int IMMUTABLE = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    static synchronized void schedule(Context c, boolean focus, long endAt, long focusMs, long breakMs) {
        prefs(c).edit().putBoolean("active", true).putBoolean("focus", focus)
                .putLong("endAt", endAt).putLong("focusMs", focusMs).putLong("breakMs", breakMs).apply();
        createChannel(c);
        setAlarm(c, endAt);
    }

    static synchronized void cancel(Context c) {
        prefs(c).edit().putBoolean("active", false).apply();
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(alarmIntent(c));
        clearNotification(c);
    }

    /** Called when the alarm goes off: notify, then set the alarm for the next phase. */
    static synchronized void fire(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.getBoolean("active", false)) return;
        Cycle cycle = new Cycle(p.getBoolean("focus", true), p.getLong("endAt", 0),
                p.getLong("focusMs", 0), p.getLong("breakMs", 0));
        // one second of slack in case the alarm arrives a touch early
        boolean ended = cycle.advance(System.currentTimeMillis() + 1000);
        if (ended) p.edit().putBoolean("focus", cycle.focus).putLong("endAt", cycle.endAt).apply();
        setAlarm(c, cycle.endAt);
        // with the app on screen, the page plays its own chime
        if (ended && !MainActivity.visible) show(c, cycle);
    }

    static void clearNotification(Context c) {
        manager(c).cancel(ID);
    }

    /** False if the person has notifications turned off for this app. */
    static boolean enabled(Context c) {
        try {
            return (Boolean) NotificationManager.class.getMethod("areNotificationsEnabled").invoke(manager(c));
        } catch (Exception e) {
            return true;
        }
    }

    private static void setAlarm(Context c, long at) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent op = alarmIntent(c);
        try {
            // an "alarm clock" alarm is exact and is not held back by battery saving
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, openIntent(c)), op);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op);
        }
    }

    @SuppressWarnings("deprecation")
    private static void show(Context c, Cycle now) {
        createChannel(c);
        String ends = DateFormat.getTimeFormat(c).format(new Date(now.endAt));
        String title = now.focus ? "Back to focus" : "Time for a break";
        String text = now.focus ? "Break finished. Focus ends at " + ends + "."
                : "Focus finished. Break ends at " + ends + ".";
        Notification.Builder b = new Notification.Builder(c)
                .setSmallIcon(c.getResources().getIdentifier("ic_stat", "drawable", c.getPackageName()))
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(openIntent(c))
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setPriority(Notification.PRIORITY_HIGH)
                .setDefaults(Notification.DEFAULT_ALL);
        if (Build.VERSION.SDK_INT >= 26) {
            // called by name because the build's android.jar predates channels
            try {
                Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, CHANNEL);
            } catch (Exception e) {
                android.util.Log.e("Pomodoro", "channel", e);
            }
        }
        manager(c).notify(ID, b.build());
    }

    /** Android 8+ needs a channel; high importance makes the alert pop up with sound. */
    private static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            Class<?> type = Class.forName("android.app.NotificationChannel");
            Object channel = type.getConstructor(String.class, CharSequence.class, int.class)
                    .newInstance(CHANNEL, "Timer alerts", 4 /* IMPORTANCE_HIGH */);
            type.getMethod("enableVibration", boolean.class).invoke(channel, true);
            type.getMethod("setVibrationPattern", long[].class)
                    .invoke(channel, (Object) new long[] {0, 250, 120, 250});
            NotificationManager.class.getMethod("createNotificationChannel", type).invoke(manager(c), channel);
        } catch (Exception e) {
            android.util.Log.e("Pomodoro", "channel", e);
        }
    }

    private static PendingIntent alarmIntent(Context c) {
        return PendingIntent.getBroadcast(c, 0, new Intent(c, AlarmReceiver.class), IMMUTABLE);
    }

    private static PendingIntent openIntent(Context c) {
        Intent i = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c, 0, i, IMMUTABLE);
    }

    private static NotificationManager manager(Context c) {
        return (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
