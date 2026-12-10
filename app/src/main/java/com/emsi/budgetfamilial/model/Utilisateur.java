/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : Utilisateur.java
 * Description : Modèle : utilisateur connecté (lié à un compte famille)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.model;

public class Utilisateur {

    private final int id;
    private final int familleId;
    private String nom;
    private String email;

    public Utilisateur(int id, int familleId, String nom, String email) {
        this.id = id;
        this.familleId = familleId;
        this.nom = nom;
        this.email = email;
    }

    public int getId() { return id; }
    public int getFamilleId() { return familleId; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
