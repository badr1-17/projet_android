/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : DataStore.java
 * Description : Données fictives en mémoire (remplacées par une base de données dans le TP suivant)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.data;

import com.emsi.budgetfamilial.model.Membre;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.model.Utilisateur;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Singleton qui contient toutes les données fictives de l'application.
 * Les listes sont initialisées directement dans le code Java (exigence du TP1).
 */
public class DataStore {

    public static final String[] CATEGORIES = {
            "Alimentation", "Loyer", "Transport", "Santé", "Loisirs", "Éducation", "Autres"
    };
    public static final String[] SOURCES = {"Salaire", "Aide", "Autre"};
    public static final int TOUS_LES_TYPES = -1;

    private static DataStore instance;

    private final SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<Membre> membres = new ArrayList<>();
    private final List<Utilisateur> utilisateurs = new ArrayList<>();
    private final Map<String, Double> budgetsCategories = new LinkedHashMap<>();

    private Utilisateur utilisateurCourant;
    private double budgetGlobal = 7000;
    private String devise = "MAD";
    private boolean alertesActives = true;
    private int prochainIdTransaction = 1;
    private int prochainIdMembre = 1;

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    private DataStore() {
        utilisateurs.add(new Utilisateur("U1", "F1", "Famille Demo", "demo@famille.ma", "123456"));

        membres.add(new Membre(prochainIdMembre++, "Karim", "Parent"));
        membres.add(new Membre(prochainIdMembre++, "Salma", "Parent"));
        membres.add(new Membre(prochainIdMembre++, "Yassine", "Enfant"));

        budgetsCategories.put("Alimentation", 1800.0);
        budgetsCategories.put("Loyer", 2500.0);
        budgetsCategories.put("Transport", 600.0);
        budgetsCategories.put("Santé", 500.0);
        budgetsCategories.put("Loisirs", 500.0);
        budgetsCategories.put("Éducation", 700.0);
        budgetsCategories.put("Autres", 400.0);

        // Mois courant
        ajouterSysteme(Transaction.REVENU, 9000, "Salaire", date(1, 0), "Karim", "Salaire du mois");
        ajouterSysteme(Transaction.REVENU, 800, "Aide", date(3, 0), "Salma", "Aide familiale");
        ajouterSysteme(Transaction.DEPENSE, 2500, "Loyer", date(2, 0), "Karim", "Loyer appartement");
        ajouterSysteme(Transaction.DEPENSE, 650, "Alimentation", date(4, 0), "Salma", "Courses de la semaine");
        ajouterSysteme(Transaction.DEPENSE, 300, "Transport", date(6, 0), "Karim", "Carburant");
        ajouterSysteme(Transaction.DEPENSE, 420, "Santé", date(8, 0), "Yassine", "Pharmacie");
        ajouterSysteme(Transaction.DEPENSE, 380, "Loisirs", date(10, 0), "Salma", "Sortie en famille");
        ajouterSysteme(Transaction.DEPENSE, 500, "Éducation", date(12, 0), "Yassine", "Fournitures scolaires");
        ajouterSysteme(Transaction.DEPENSE, 420, "Alimentation", date(15, 0), "Karim", "Marché");

        // Mois précédent
        ajouterSysteme(Transaction.REVENU, 9000, "Salaire", date(1, 1), "Karim", "Salaire du mois");
        ajouterSysteme(Transaction.DEPENSE, 2500, "Loyer", date(2, 1), "Karim", "Loyer appartement");
        ajouterSysteme(Transaction.DEPENSE, 1200, "Alimentation", date(9, 1), "Salma", "Courses du mois");
        ajouterSysteme(Transaction.DEPENSE, 350, "Transport", date(14, 1), "Karim", "Carburant");
        ajouterSysteme(Transaction.DEPENSE, 600, "Loisirs", date(20, 1), "Yassine", "Cinéma et sorties");
    }

    // ------------------------------------------------------------------ utilitaires

    /** Construit une date jj/MM/aaaa relative au mois courant (decalageMois = 0) ou précédent (1). */
    private String date(int jour, int decalageMois) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.add(Calendar.MONTH, -decalageMois);
        c.set(Calendar.DAY_OF_MONTH, jour);
        return formatDate.format(c.getTime());
    }

    private void ajouterSysteme(int type, double montant, String categorie, String date,
                                String membre, String note) {
        Transaction t = new Transaction(prochainIdTransaction++, type, montant, categorie, date, membre, note);
        if (type == Transaction.DEPENSE) {
            t.setModePaiement("Espèces");
            t.setHeure("12:00");
        }
        transactions.add(t);
    }

    /** Clé de tri aaaaMMjj à partir de jj/MM/aaaa. */
    private String cleDate(String d) {
        return d.substring(6) + d.substring(3, 5) + d.substring(0, 2);
    }

    public String moisCourant() {
        return new SimpleDateFormat("MM/yyyy", Locale.FRANCE).format(new Date());
    }

    public String formater(double montant) {
        return String.format(Locale.US, "%.2f %s", montant, devise);
    }

    private boolean correspondMois(Transaction t, String mois) {
        return mois == null || t.getDate().endsWith(mois);
    }

    // ------------------------------------------------------------------ authentification

    public Utilisateur connecter(String email, String motDePasse) {
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getMotDePasse().equals(motDePasse)) {
                utilisateurCourant = u;
                return u;
            }
        }
        return null;
    }

    public Utilisateur inscrire(String nom, String email, String motDePasse) {
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return null;
            }
        }
        int n = utilisateurs.size() + 1;
        Utilisateur u = new Utilisateur("U" + n, "F" + n, nom, email, motDePasse);
        utilisateurs.add(u);
        utilisateurCourant = u;
        return u;
    }

    public Utilisateur getUtilisateurCourant() { return utilisateurCourant; }

    public void deconnecter() { utilisateurCourant = null; }

    // ------------------------------------------------------------------ transactions

    /** Retourne une copie filtrée, triée de la plus récente à la plus ancienne. */
    public List<Transaction> filtrer(int type, String categorie, String membre, String mois) {
        List<Transaction> res = new ArrayList<>();
        for (Transaction t : transactions) {
            if (type != TOUS_LES_TYPES && t.getType() != type) continue;
            if (categorie != null && !categorie.equals(t.getCategorie())) continue;
            if (membre != null && !membre.equals(t.getMembre())) continue;
            if (!correspondMois(t, mois)) continue;
            res.add(t);
        }
        Collections.sort(res, new Comparator<Transaction>() {
            @Override
            public int compare(Transaction a, Transaction b) {
                int c = cleDate(b.getDate()).compareTo(cleDate(a.getDate()));
                return c != 0 ? c : b.getId() - a.getId();
            }
        });
        return res;
    }

    public Transaction getTransaction(int id) {
        for (Transaction t : transactions) {
            if (t.getId() == id) return t;
        }
        return null;
    }

    public void ajouter(Transaction t) {
        t.setId(prochainIdTransaction++);
        transactions.add(t);
    }

    public void modifier(Transaction modifiee) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == modifiee.getId()) {
                transactions.set(i, modifiee);
                return;
            }
        }
    }

    public void supprimer(int id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                transactions.remove(i);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ totaux et statistiques

    public double total(int type, String mois) {
        double somme = 0;
        for (Transaction t : transactions) {
            if (t.getType() == type && correspondMois(t, mois)) somme += t.getMontant();
        }
        return somme;
    }

    public double depensesCategorie(String categorie, String mois) {
        double somme = 0;
        for (Transaction t : transactions) {
            if (t.getType() == Transaction.DEPENSE && t.getCategorie().equals(categorie)
                    && correspondMois(t, mois)) {
                somme += t.getMontant();
            }
        }
        return somme;
    }

    public Map<String, Double> depensesParCategorie(String mois) {
        Map<String, Double> res = new LinkedHashMap<>();
        for (String cat : CATEGORIES) {
            double total = depensesCategorie(cat, mois);
            if (total > 0) res.put(cat, total);
        }
        return res;
    }

    public Map<String, Double> depensesParMois() {
        Map<String, Double> res = new LinkedHashMap<>();
        for (String mois : moisDisponibles()) {
            res.put(mois, total(Transaction.DEPENSE, mois));
        }
        return res;
    }

    public int nombreTransactions(String mois) {
        int n = 0;
        for (Transaction t : transactions) {
            if (correspondMois(t, mois)) n++;
        }
        return n;
    }

    public double depensesMembre(String nom) {
        double somme = 0;
        for (Transaction t : transactions) {
            if (t.getType() == Transaction.DEPENSE && nom.equals(t.getMembre())) somme += t.getMontant();
        }
        return somme;
    }

    public int nombreDepensesMembre(String nom) {
        int n = 0;
        for (Transaction t : transactions) {
            if (t.getType() == Transaction.DEPENSE && nom.equals(t.getMembre())) n++;
        }
        return n;
    }

    /** Liste des mois (MM/aaaa) présents dans les données, du plus ancien au plus récent. */
    public List<String> moisDisponibles() {
        TreeSet<String> cles = new TreeSet<>();
        for (Transaction t : transactions) {
            cles.add(t.getDate().substring(6) + t.getDate().substring(3, 5));
        }
        String cm = moisCourant();
        cles.add(cm.substring(3) + cm.substring(0, 2));
        List<String> res = new ArrayList<>();
        for (String c : cles) {
            res.add(c.substring(4) + "/" + c.substring(0, 4));
        }
        return res;
    }

    // ------------------------------------------------------------------ budget

    public double getBudgetGlobal() { return budgetGlobal; }

    public void setBudgetGlobal(double budgetGlobal) { this.budgetGlobal = budgetGlobal; }

    public List<String> getCategoriesBudget() {
        return new ArrayList<>(budgetsCategories.keySet());
    }

    public double getBudgetCategorie(String categorie) {
        Double b = budgetsCategories.get(categorie);
        return b == null ? 0 : b;
    }

    public void setBudgetCategorie(String categorie, double montant) {
        budgetsCategories.put(categorie, montant);
    }

    // ------------------------------------------------------------------ membres

    public List<Membre> getMembres() { return membres; }

    public List<String> getNomsMembres() {
        List<String> noms = new ArrayList<>();
        for (Membre m : membres) noms.add(m.getNom());
        if (noms.isEmpty()) noms.add("Famille");
        return noms;
    }

    public void ajouterMembre(String nom, String role) {
        membres.add(new Membre(prochainIdMembre++, nom, role));
    }

    public void modifierMembre(int id, String nouveauNom, String role) {
        for (Membre m : membres) {
            if (m.getId() == id) {
                String ancienNom = m.getNom();
                m.setNom(nouveauNom);
                m.setRole(role);
                for (Transaction t : transactions) {
                    if (ancienNom.equals(t.getMembre())) t.setMembre(nouveauNom);
                }
                return;
            }
        }
    }

    public void supprimerMembre(int id) {
        for (int i = 0; i < membres.size(); i++) {
            if (membres.get(i).getId() == id) {
                membres.remove(i);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ paramètres

    public String getDevise() { return devise; }

    public void setDevise(String devise) { this.devise = devise; }

    public boolean isAlertesActives() { return alertesActives; }

    public void setAlertesActives(boolean alertesActives) { this.alertesActives = alertesActives; }
}
