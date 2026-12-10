/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : ConnexionReceiver.java
 * Description : BroadcastReceiver - détecte les changements de connexion Internet
 *               (utilisé par l'écran Paramètres pour activer / désactiver la mise à jour des taux)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.emsi.budgetfamilial.util.Outils;

public class ConnexionReceiver extends BroadcastReceiver {

    /** L'activité qui enregistre le récepteur est prévenue à chaque changement. */
    public interface OnConnexionListener {
        void onConnexionChange(boolean connecte);
    }

    private final OnConnexionListener listener;

    public ConnexionReceiver(OnConnexionListener listener) {
        this.listener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (listener != null) {
            listener.onConnexionChange(Outils.estConnecte(context));
        }
    }
}
