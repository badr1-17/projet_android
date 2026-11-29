/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : Constantes.java
 * Description : Constantes partagées : clés des données transmises entre activités (Intent)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

public final class Constantes {

    private Constantes() { }

    // Clés utilisées avec putExtra() / getXxxExtra()
    public static final String EXTRA_USER_ID = "EXTRA_USER_ID";
    public static final String EXTRA_FAMILLE_ID = "EXTRA_FAMILLE_ID";
    public static final String EXTRA_TRANSACTION_ID = "EXTRA_TRANSACTION_ID";
    public static final String EXTRA_CATEGORIE = "EXTRA_CATEGORIE";
    public static final String EXTRA_MOIS = "EXTRA_MOIS";
    public static final String EXTRA_PERIODE = "EXTRA_PERIODE";

    // Étiquette de journalisation (Logcat) pour le cycle de vie
    public static final String TAG_CYCLE = "CycleDeVie";
}
