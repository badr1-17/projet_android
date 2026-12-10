/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : Transaction.java
 * Description : Modèle : une transaction (dépense ou revenu)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.model;

public class Transaction {

    public static final int DEPENSE = 0;
    public static final int REVENU = 1;

    private int id;
    private int familleId;
    private int type;
    private double montant;
    private String categorie;   // catégorie (dépense) ou source (revenu)
    private String date;        // format jj/MM/aaaa
    private String heure = "";  // format HH:mm (dépenses uniquement)
    private String membre;
    private String note;
    private String modePaiement = "";
    private boolean recurrente = false;

    public Transaction(int id, int type, double montant, String categorie,
                       String date, String membre, String note) {
        this.id = id;
        this.type = type;
        this.montant = montant;
        this.categorie = categorie;
        this.date = date;
        this.membre = membre;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getFamilleId() { return familleId; }
    public void setFamilleId(int familleId) { this.familleId = familleId; }
    public int getType() { return type; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }
    public String getMembre() { return membre; }
    public void setMembre(String membre) { this.membre = membre; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public boolean isRecurrente() { return recurrente; }
    public void setRecurrente(boolean recurrente) { this.recurrente = recurrente; }
}
