/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : Membre.java
 * Description : Modèle : un membre de la famille
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.model;

public class Membre {

    private final int id;
    private String nom;
    private String role;

    public Membre(int id, String nom, String role) {
        this.id = id;
        this.nom = nom;
        this.role = role;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // Texte affiché dans la ListView (ArrayAdapter utilise toString())
    @Override
    public String toString() {
        return nom + "  (" + role + ")";
    }
}
