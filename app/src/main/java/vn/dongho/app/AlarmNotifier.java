package vn.dongho.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.RingtoneManager;

/** Thông báo báo thức: có chuông, rung, hiện toàn màn hình khi máy khóa, và hai nút Tắt, Báo lại. */
final class AlarmNotifier {
    static final String CHANNEL = "dongho_alarm_v1";
    static final int ID = 4242;
    private static final long TIMEOUT_MS = 10 * 60 * 1000L;

    private AlarmNotifier() {
    }

    static void ensureChannel(Context ctx) {
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (nm == null || nm.getNotificationChannel(CHANNEL) != null) return;

        NotificationChannel ch = new NotificationChannel(CHANNEL, "Báo thức và hẹn giờ",
                NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Kêu khi đến giờ báo thức hoặc hết giờ hẹn.");
        AudioAttributes aa = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), aa);
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[]{0, 500, 300, 500, 300, 500});
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);
    }

    static void show(Context ctx, String kind, String time, String label) {
        ensureChannel(ctx);
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (nm == null) return;

        boolean timer = "timer".equals(kind);
        String safeLabel = label == null ? "" : label;
        String text = !safeLabel.isEmpty() ? safeLabel : (timer ? "Đã hết giờ" : "Đến giờ rồi");

        Intent open = new Intent(ctx, AlarmActivity.class)
                .putExtra("kind", kind)
                .putExtra("time", time)
                .putExtra("label", safeLabel)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(ctx, 2001, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Icon icon = Icon.createWithResource(ctx, R.drawable.ic_stat_alarm);
        Notification.Builder b = new Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_alarm)
                .setContentTitle((timer ? "Hẹn giờ " : "Báo thức ") + time)
                .setContentText(text)
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(openPi)
                .setFullScreenIntent(openPi, true)
                .setTimeoutAfter(TIMEOUT_MS);

        Intent stop = new Intent(ctx, AlarmReceiver.class).setAction(AlarmReceiver.ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getBroadcast(ctx, 3001, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        b.addAction(new Notification.Action.Builder(icon, "Tắt", stopPi).build());

        if (!timer) {
            Intent snooze = new Intent(ctx, AlarmReceiver.class)
                    .setAction(AlarmReceiver.ACTION_SNOOZE)
                    .putExtra("label", safeLabel);
            PendingIntent snoozePi = PendingIntent.getBroadcast(ctx, 3002, snooze,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.addAction(new Notification.Action.Builder(icon, "Báo lại 5 phút", snoozePi).build());
        }

        Notification n = b.build();
        n.flags |= Notification.FLAG_INSISTENT; // lặp chuông cho đến khi tắt
        nm.notify(ID, n);
    }

    static void cancel(Context ctx) {
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (nm != null) nm.cancel(ID);
    }
}
