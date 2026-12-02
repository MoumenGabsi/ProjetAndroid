package com.example.projetandroid.service;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import com.example.projetandroid.R;
import com.example.projetandroid.util.NotificationHelper;
import com.example.projetandroid.view.MyBookingsActivity;

/**
 * Service (démarré) : après une réservation, envoie un rappel du trajet.
 * Pour la démonstration le délai est de 15 secondes (en production : 1h avant le départ).
 */
public class RideReminderService extends Service {
    public static final String EXTRA_ROUTE = "route";
    public static final String EXTRA_WHEN = "when";
    private static final long DELAY_MS = 15_000;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String route = intent != null ? intent.getStringExtra(EXTRA_ROUTE) : "";
        String when = intent != null ? intent.getStringExtra(EXTRA_WHEN) : "";
        handler.postDelayed(() -> {
            NotificationHelper.show(this, getString(R.string.notif_reminder_title),
                    getString(R.string.notif_reminder_text, route, when),
                    new Intent(this, MyBookingsActivity.class));
            stopSelf(startId);
        }, DELAY_MS);
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null; // service non lié
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
