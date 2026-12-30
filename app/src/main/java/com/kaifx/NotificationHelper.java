package com.kaifx;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public class NotificationHelper {
    public static final String CH_ANNOUNCEMENTS = "kaifx_announcements";
    public static final String CH_OVERLAY = "kaifx_overlay";
    public static final String CH_CAPTURE = "kaifx_capture";
    public static final int ID_ANNOUNCE = 1101;
    public static final int ID_OVERLAY = 1102;
    public static final int ID_CAPTURE = 1103;

    public static void ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel a = new NotificationChannel(CH_ANNOUNCEMENTS, "KaiFX Announcements", NotificationManager.IMPORTANCE_DEFAULT);
            a.setDescription("Patch alerts and Cloud Vault sync updates");
            NotificationChannel o = new NotificationChannel(CH_OVERLAY, "KaiFX Overlay", NotificationManager.IMPORTANCE_LOW);
            o.setDescription("Floating Assistant overlay");
            NotificationChannel cap = new NotificationChannel(CH_CAPTURE, "KaiFX Draft Scan", NotificationManager.IMPORTANCE_LOW);
            cap.setDescription("Draft screen capture");
            nm.createNotificationChannel(a);
            nm.createNotificationChannel(o);
            nm.createNotificationChannel(cap);
        }
    }

    private static PendingIntent openApp(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static boolean canNotify(Context c) {
        if (!VaultStore.get(c).notificationsEnabled()) return false;
        if (Build.VERSION.SDK_INT >= 33) {
            return c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static void notifyVaultSynced(Context c, String version) {
        if (!canNotify(c)) return;
        ensureChannels(c);
        Notification.Builder b = new Notification.Builder(c, CH_ANNOUNCEMENTS)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("Cloud Vault synced")
                .setContentText("Patch " + version + " • " + DataRepository.get(c).all().size() + " heroes ready offline")
                .setStyle(new Notification.BigTextStyle().bigText("Patch " + version + " is ready. Win rates, skill combos, counters, and builds have been refreshed in Cloud Vault."))
                .setContentIntent(openApp(c))
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(ID_ANNOUNCE, b.build());
    }

    public static void notifyPatchAlert(Context c, String version, String message) {
        if (!canNotify(c)) return;
        ensureChannels(c);
        Notification.Builder b = new Notification.Builder(c, CH_ANNOUNCEMENTS)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("MLBB Patch " + version + " live")
                .setContentText(message)
                .setStyle(new Notification.BigTextStyle().bigText(message))
                .setContentIntent(openApp(c))
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(ID_ANNOUNCE, b.build());
    }

    public static Notification overlayNotification(Context c) {
        ensureChannels(c);
        return new Notification.Builder(c, CH_OVERLAY)
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .setContentTitle("KaiFX Floating Assistant")
                .setContentText("Hero quick lookup orb is active")
                .setContentIntent(openApp(c))
                .setOngoing(true)
                .build();
    }

    public static Notification captureNotification(Context c) {
        ensureChannels(c);
        return new Notification.Builder(c, CH_CAPTURE)
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setContentTitle("KaiFX Draft Scan")
                .setContentText("Detecting draft picks on screen")
                .setContentIntent(openApp(c))
                .setOngoing(true)
                .build();
    }

    public static void notifyHelper(Context c, String title, String message) {
        if (!canNotify(c)) return;
        ensureChannels(c);
        Notification.Builder b = new Notification.Builder(c, CH_ANNOUNCEMENTS)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new Notification.BigTextStyle().bigText(message))
                .setContentIntent(openApp(c))
                .setAutoCancel(true);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(ID_ANNOUNCE + 1, b.build());
    }
}
