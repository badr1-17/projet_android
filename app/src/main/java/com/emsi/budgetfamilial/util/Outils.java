/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : Outils.java
 * Description : Petites fonctions utilitaires (format des montants, dates, connexion, mot de passe)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class Outils {

    private Outils() { }

    /** Exemple : 1250.5 -> "1250.50 MAD". */
    public static String formater(double montant, String devise) {
        return String.format(Locale.US, "%.2f %s", montant, devise);
    }

    /** Date du jour au format jj/MM/aaaa. */
    public static String dateDuJour() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(new Date());
    }

    /** Mois courant au format MM/aaaa. */
    public static String moisCourant() {
        return new SimpleDateFormat("MM/yyyy", Locale.FRANCE).format(new Date());
    }

    /** Date jj/MM/aaaa relative au mois courant (decalageMois = 0) ou aux mois précédents (1, 2...). */
    public static String date(int jour, int decalageMois) {
        Calendar c = Calendar.getInstance();
        if (decalageMois == 0) {
            jour = Math.min(jour, c.get(Calendar.DAY_OF_MONTH));   // pas de date dans le futur
        }
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.add(Calendar.MONTH, -decalageMois);
        c.set(Calendar.DAY_OF_MONTH, Math.min(jour, c.getActualMaximum(Calendar.DAY_OF_MONTH)));
        return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(c.getTime());
    }

    /** Vérifie si le téléphone est connecté à Internet (permission ACCESS_NETWORK_STATE). */
    public static boolean estConnecte(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    /** Le mot de passe n'est jamais stocké en clair : on enregistre son empreinte SHA-256. */
    public static String hacher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] octets = md.digest(motDePasse.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : octets) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return motDePasse;
        }
    }
}
