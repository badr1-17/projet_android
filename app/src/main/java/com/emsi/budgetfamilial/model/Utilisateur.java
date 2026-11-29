/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : Utilisateur.java
 * Description : Modèle : compte famille / utilisateur connecté
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.model;

public class Utilisateur {

    private final String id;
    private final String familleId;
    private String nom;
    private String email;
    private String motDePasse;

    public Utilisateur(String id, String familleId, String nom, String email, String motDePasse) {
        this.id = id;
        this.familleId = familleId;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    public String getId() { return id; }
    public String getFamilleId() { return familleId; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
