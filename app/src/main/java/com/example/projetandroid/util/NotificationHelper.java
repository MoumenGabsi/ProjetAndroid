package com.example.projetandroid.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.projetandroid.R;

/** Création du canal et affichage des notifications de l'application. */
public final class NotificationHelper {
    public static final String CHANNEL_ID = "covoit_channel";
    private static int nextId = 1;

    private NotificationHelper() { }

    public static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    c.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription(c.getString(R.string.notif_channel_desc));
            c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    /**
     * Affiche une notification ; un clic ouvre {@code target} via un PendingIntent
     * (intent « par procuration », chapitre 5).
     */
    public static void show(Context c, String title, String text, Intent target) {
        createChannel(c);
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return; // permission refusée par l'utilisateur
        }
        target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, nextId, target,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_car)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .setAutoCancel(true);
        NotificationManagerCompat.from(c).notify(nextId++, b.build());
    }
}
