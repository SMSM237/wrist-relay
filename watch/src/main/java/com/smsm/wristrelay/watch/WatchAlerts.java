package com.smsm.wristrelay.watch;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.VibratorManager;
import java.util.concurrent.atomic.AtomicInteger;

final class WatchAlerts {
    static final String CHANNEL = "wrist_ping_strong_watch_v1";
    private static final AtomicInteger sequence = new AtomicInteger(9000);

    private WatchAlerts() {}

    static long[] pattern() { return new long[]{0, 320, 120, 380}; }
    static int[] amplitudes() { return new int[]{0, 255, 0, 255}; }

    static void ensureChannel(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager.getNotificationChannel(CHANNEL) != null) return;
        NotificationChannel channel = new NotificationChannel(CHANNEL, "강한 워치 진동", NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("짧은 간격을 둔 두 번의 진동");
        channel.setSound(null, null);
        channel.enableVibration(true);
        if (Build.VERSION.SDK_INT >= 35 &&
                context.getSystemService(VibratorManager.class).getDefaultVibrator().hasAmplitudeControl()) {
            channel.setVibrationEffect(VibrationEffect.createWaveform(pattern(), amplitudes(), -1));
        } else {
            channel.setVibrationPattern(pattern());
        }
        channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        manager.createNotificationChannel(channel);
    }

    static boolean post(Context context, String title, String text) {
        ensureChannel(context);
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        NotificationChannel channel = manager.getNotificationChannel(CHANNEL);
        if (!manager.areNotificationsEnabled() || channel == null ||
                channel.getImportance() < NotificationManager.IMPORTANCE_DEFAULT || !channel.shouldVibrate()) return false;
        PendingIntent open = PendingIntent.getActivity(context, 0, new Intent(context, WatchActivity.class),
                PendingIntent.FLAG_IMMUTABLE);
        Notification publicVersion = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Wrist Ping").setContentText("새 알림이 있습니다.")
                .setVisibility(Notification.VISIBILITY_PUBLIC).build();
        Notification alert = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title).setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setCategory(Notification.CATEGORY_EVENT).setContentIntent(open)
                .setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicVersion)
                .setLocalOnly(true).setAutoCancel(true).build();
        manager.notify(sequence.incrementAndGet(), alert);
        return true;
    }
}
