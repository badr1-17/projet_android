/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : NotificationHelper.java
 * Description : API native Android - notification d'alerte en cas de dépassement du budget
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.util;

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

import com.emsi.budgetfamilial.R;

public final class NotificationHelper {

    private static final String CANAL_ID = "alertes_budget";
    private static final int NOTIFICATION_ID = 100;

    private NotificationHelper() { }

    /**
     * Affiche une notification "Budget dépassé".
     * Un clic sur la notification ouvre l'Intent "ouvrir" (écran Budget).
     */
    public static void notifierDepassement(Context context, String message, Intent ouvrir) {
        // Android 13+ : rien à faire si l'utilisateur a refusé la permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Android 8+ : une notification doit appartenir à un canal
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(CANAL_ID,
                    context.getString(R.string.notif_canal), NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(canal);
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, ouvrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.drawable.ic_wallet)
                .setContentTitle(context.getString(R.string.notif_titre))
                .setContentText(message)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build());
    }
}
