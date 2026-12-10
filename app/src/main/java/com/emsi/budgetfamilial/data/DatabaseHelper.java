/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : DatabaseHelper.java
 * Description : Base de données SQLite (SQLiteOpenHelper) : création des tables et opérations CRUD
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.emsi.budgetfamilial.Constantes;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.model.Utilisateur;
import com.emsi.budgetfamilial.util.Outils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tables :
 *  famille      (id, nom, devise, alertes, budget_global)
 *  utilisateur  (id, famille_id, nom, email, mot_de_passe)
 *  membre       (id, famille_id, nom, role)
 *  transactions (id, famille_id, type, montant, categorie, date, heure, membre, note, mode_paiement, recurrente)
 *  budget       (id, famille_id, categorie, montant)
 *
 * Les dates sont enregistrées au format jj/MM/aaaa :
 *  - substr(date, 4, 7) donne le mois "MM/aaaa"
 *  - TRI_DATE permet de trier de la plus récente à la plus ancienne
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "budget_familial.db";
    private static final int DB_VERSION = 1;

    private static final String TRI_DATE = "substr(date, 7, 4) || substr(date, 4, 2) || substr(date, 1, 2)";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ================================================================== création des tables

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE famille (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "devise TEXT NOT NULL DEFAULT 'MAD', " +
                "alertes INTEGER NOT NULL DEFAULT 1, " +
                "budget_global REAL NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE utilisateur (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "famille_id INTEGER NOT NULL, " +
                "nom TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "mot_de_passe TEXT NOT NULL)");

        db.execSQL("CREATE TABLE membre (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "famille_id INTEGER NOT NULL, " +
                "nom TEXT NOT NULL, " +
                "role TEXT NOT NULL)");

        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "famille_id INTEGER NOT NULL, " +
                "type INTEGER NOT NULL, " +
                "montant REAL NOT NULL, " +
                "categorie TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "heure TEXT, " +
                "membre TEXT, " +
                "note TEXT, " +
                "mode_paiement TEXT, " +
                "recurrente INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE budget (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "famille_id INTEGER NOT NULL, " +
                "categorie TEXT NOT NULL, " +
                "montant REAL NOT NULL)");

        insererDonneesDemo(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : aucune migration nécessaire.
    }

    /** Compte de démonstration (demo@famille.ma / 123456) avec quelques données. */
    private void insererDonneesDemo(SQLiteDatabase db) {
        long familleId = insererFamille(db, "Famille Demo", 7000);
        insererUtilisateur(db, familleId, "Famille Demo", "demo@famille.ma", "123456");

        insererMembre(db, familleId, "Karim", "Parent");
        insererMembre(db, familleId, "Salma", "Parent");
        insererMembre(db, familleId, "Yassine", "Enfant");

        double[] budgets = {1800, 2500, 600, 500, 500, 700, 400};
        for (int i = 0; i < Constantes.CATEGORIES.length; i++) {
            insererBudget(db, familleId, Constantes.CATEGORIES[i], budgets[i]);
        }

        // Mois courant
        insererTransaction(db, demo(familleId, Transaction.REVENU, 9000, "Salaire", Outils.date(1, 0), "Karim", "Salaire du mois"));
        insererTransaction(db, demo(familleId, Transaction.REVENU, 800, "Aide", Outils.date(3, 0), "Salma", "Aide familiale"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 2500, "Loyer", Outils.date(2, 0), "Karim", "Loyer appartement"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 650, "Alimentation", Outils.date(4, 0), "Salma", "Courses de la semaine"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 300, "Transport", Outils.date(6, 0), "Karim", "Carburant"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 420, "Santé", Outils.date(8, 0), "Yassine", "Pharmacie"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 500, "Éducation", Outils.date(12, 0), "Yassine", "Fournitures scolaires"));
        // Mois précédent
        insererTransaction(db, demo(familleId, Transaction.REVENU, 9000, "Salaire", Outils.date(1, 1), "Karim", "Salaire du mois"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 2500, "Loyer", Outils.date(2, 1), "Karim", "Loyer appartement"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 1200, "Alimentation", Outils.date(9, 1), "Salma", "Courses du mois"));
        insererTransaction(db, demo(familleId, Transaction.DEPENSE, 600, "Loisirs", Outils.date(20, 1), "Yassine", "Cinéma et sorties"));
    }

    private Transaction demo(long familleId, int type, double montant, String categorie,
                             String date, String membre, String note) {
        Transaction t = new Transaction(0, type, montant, categorie, date, membre, note);
        t.setFamilleId((int) familleId);
        if (type == Transaction.DEPENSE) {
            t.setModePaiement("Espèces");
            t.setHeure("12:00");
        }
        return t;
    }

    // ------------------------------------------------------------------ insertions de base

    private long insererFamille(SQLiteDatabase db, String nom, double budgetGlobal) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("budget_global", budgetGlobal);
        return db.insert("famille", null, v);
    }

    private long insererUtilisateur(SQLiteDatabase db, long familleId, String nom, String email, String motDePasse) {
        ContentValues v = new ContentValues();
        v.put("famille_id", familleId);
        v.put("nom", nom);
        v.put("email", email.toLowerCase());
        v.put("mot_de_passe", Outils.hacher(motDePasse));
        return db.insert("utilisateur", null, v);
    }

    private long insererMembre(SQLiteDatabase db, long familleId, String nom, String role) {
        ContentValues v = new ContentValues();
        v.put("famille_id", familleId);
        v.put("nom", nom);
        v.put("role", role);
        return db.insert("membre", null, v);
    }

    private long insererBudget(SQLiteDatabase db, long familleId, String categorie, double montant) {
        ContentValues v = new ContentValues();
        v.put("famille_id", familleId);
        v.put("categorie", categorie);
        v.put("montant", montant);
        return db.insert("budget", null, v);
    }

    private long insererTransaction(SQLiteDatabase db, Transaction t) {
        return db.insert("transactions", null, valeursTransaction(t));
    }

    private ContentValues valeursTransaction(Transaction t) {
        ContentValues v = new ContentValues();
        v.put("famille_id", t.getFamilleId());
        v.put("type", t.getType());
        v.put("montant", t.getMontant());
        v.put("categorie", t.getCategorie());
        v.put("date", t.getDate());
        v.put("heure", t.getHeure());
        v.put("membre", t.getMembre());
        v.put("note", t.getNote());
        v.put("mode_paiement", t.getModePaiement());
        v.put("recurrente", t.isRecurrente() ? 1 : 0);
        return v;
    }

    // ================================================================== F1 : authentification

    /** Crée un compte famille. Retourne l'utilisateur créé, ou null si l'e-mail existe déjà. */
    public Utilisateur inscrire(String nom, String email, String motDePasse) {
        if (emailExiste(email, -1)) return null;
        SQLiteDatabase db = getWritableDatabase();
        long familleId = insererFamille(db, nom, 0);
        long userId = insererUtilisateur(db, familleId, nom, email, motDePasse);
        for (String categorie : Constantes.CATEGORIES) {
            insererBudget(db, familleId, categorie, 0);
        }
        return new Utilisateur((int) userId, (int) familleId, nom, email.toLowerCase());
    }

    /** Retourne l'utilisateur si l'e-mail et le mot de passe sont corrects, sinon null. */
    public Utilisateur connecter(String email, String motDePasse) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, famille_id, nom, email FROM utilisateur WHERE email = ? AND mot_de_passe = ?",
                new String[]{email.toLowerCase(), Outils.hacher(motDePasse)});
        Utilisateur u = null;
        if (c.moveToFirst()) {
            u = new Utilisateur(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3));
        }
        c.close();
        return u;
    }

    public Utilisateur getUtilisateur(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, famille_id, nom, email FROM utilisateur WHERE id = ?",
                new String[]{String.valueOf(id)});
        Utilisateur u = null;
        if (c.moveToFirst()) {
            u = new Utilisateur(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3));
        }
        c.close();
        return u;
    }

    /** Vrai si l'e-mail est déjà utilisé par un autre utilisateur que idExclu. */
    public boolean emailExiste(String email, int idExclu) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM utilisateur WHERE email = ? AND id <> ?",
                new String[]{email.toLowerCase(), String.valueOf(idExclu)});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    public int modifierProfil(int userId, String nom, String email) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("email", email.toLowerCase());
        return getWritableDatabase().update("utilisateur", v, "id = ?", new String[]{String.valueOf(userId)});
    }

    public int modifierMotDePasse(int userId, String motDePasse) {
        ContentValues v = new ContentValues();
        v.put("mot_de_passe", Outils.hacher(motDePasse));
        return getWritableDatabase().update("utilisateur", v, "id = ?", new String[]{String.valueOf(userId)});
    }

    // ================================================================== F9 : paramètres de la famille

    public String getDevise(int familleId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT devise FROM famille WHERE id = ?",
                new String[]{String.valueOf(familleId)});
        String devise = c.moveToFirst() ? c.getString(0) : "MAD";
        c.close();
        return devise;
    }

    public boolean isAlertesActives(int familleId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT alertes FROM famille WHERE id = ?",
                new String[]{String.valueOf(familleId)});
        boolean actives = !c.moveToFirst() || c.getInt(0) == 1;
        c.close();
        return actives;
    }

    public int modifierParametres(int familleId, String devise, boolean alertes) {
        ContentValues v = new ContentValues();
        v.put("devise", devise);
        v.put("alertes", alertes ? 1 : 0);
        return getWritableDatabase().update("famille", v, "id = ?", new String[]{String.valueOf(familleId)});
    }

    // ================================================================== F6 : budget

    public double getBudgetGlobal(int familleId) {
        Cursor c = getReadableDatabase().rawQuery("SELECT budget_global FROM famille WHERE id = ?",
                new String[]{String.valueOf(familleId)});
        double budget = c.moveToFirst() ? c.getDouble(0) : 0;
        c.close();
        return budget;
    }

    public int modifierBudgetGlobal(int familleId, double montant) {
        ContentValues v = new ContentValues();
        v.put("budget_global", montant);
        return getWritableDatabase().update("famille", v, "id = ?", new String[]{String.valueOf(familleId)});
    }

    public List<String> getCategoriesBudget(int familleId) {
        List<String> categories = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT categorie FROM budget WHERE famille_id = ? ORDER BY id",
                new String[]{String.valueOf(familleId)});
        while (c.moveToNext()) {
            categories.add(c.getString(0));
        }
        c.close();
        return categories;
    }

    public double getBudgetCategorie(int familleId, String categorie) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT montant FROM budget WHERE famille_id = ? AND categorie = ?",
                new String[]{String.valueOf(familleId), categorie});
        double montant = c.moveToFirst() ? c.getDouble(0) : 0;
        c.close();
        return montant;
    }

    public int modifierBudgetCategorie(int familleId, String categorie, double montant) {
        ContentValues v = new ContentValues();
        v.put("montant", montant);
        return getWritableDatabase().update("budget", v, "famille_id = ? AND categorie = ?",
                new String[]{String.valueOf(familleId), categorie});
    }

    // ================================================================== F7 : membres

    /** Cursor pour SimpleCursorAdapter (la colonne id est renommée _id). */
    public Cursor afficherMembres(int familleId) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, nom, role FROM membre WHERE famille_id = ? ORDER BY nom",
                new String[]{String.valueOf(familleId)});
    }

    /** Noms des membres pour les Spinner ("Famille" si aucun membre). */
    public List<String> getNomsMembres(int familleId) {
        List<String> noms = new ArrayList<>();
        Cursor c = afficherMembres(familleId);
        while (c.moveToNext()) {
            noms.add(c.getString(c.getColumnIndexOrThrow("nom")));
        }
        c.close();
        if (noms.isEmpty()) noms.add("Famille");
        return noms;
    }

    public long ajouterMembre(int familleId, String nom, String role) {
        return insererMembre(getWritableDatabase(), familleId, nom, role);
    }

    /** Modifie le membre et renomme aussi ses transactions. */
    public int modifierMembre(int familleId, long id, String ancienNom, String nouveauNom, String role) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("nom", nouveauNom);
        v.put("role", role);
        int resultat = db.update("membre", v, "id = ?", new String[]{String.valueOf(id)});

        ContentValues vt = new ContentValues();
        vt.put("membre", nouveauNom);
        db.update("transactions", vt, "famille_id = ? AND membre = ?",
                new String[]{String.valueOf(familleId), ancienNom});
        return resultat;
    }

    public int supprimerMembre(long id) {
        return getWritableDatabase().delete("membre", "id = ?", new String[]{String.valueOf(id)});
    }

    public double depensesMembre(int familleId, String nom) {
        return somme("SELECT SUM(montant) FROM transactions WHERE famille_id = ? AND type = ? AND membre = ?",
                new String[]{String.valueOf(familleId), String.valueOf(Transaction.DEPENSE), nom});
    }

    public int nombreDepensesMembre(int familleId, String nom) {
        return (int) somme("SELECT COUNT(*) FROM transactions WHERE famille_id = ? AND type = ? AND membre = ?",
                new String[]{String.valueOf(familleId), String.valueOf(Transaction.DEPENSE), nom});
    }

    // ================================================================== F3 / F4 / F5 : transactions (CRUD)

    public long ajouterTransaction(Transaction t) {
        return insererTransaction(getWritableDatabase(), t);
    }

    public int modifierTransaction(Transaction t) {
        return getWritableDatabase().update("transactions", valeursTransaction(t), "id = ?",
                new String[]{String.valueOf(t.getId())});
    }

    public int supprimerTransaction(int id) {
        return getWritableDatabase().delete("transactions", "id = ?", new String[]{String.valueOf(id)});
    }

    public Transaction getTransaction(int id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM transactions WHERE id = ?",
                new String[]{String.valueOf(id)});
        Transaction t = c.moveToFirst() ? lireTransaction(c) : null;
        c.close();
        return t;
    }

    /**
     * Liste filtrée des transactions d'une famille, de la plus récente à la plus ancienne.
     * Un filtre égal à null (ou TOUS_LES_TYPES) n'est pas appliqué.
     */
    public List<Transaction> filtrer(int familleId, int type, String categorie, String membre, String mois) {
        StringBuilder sql = new StringBuilder("SELECT * FROM transactions WHERE famille_id = ?");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(familleId));
        if (type != Constantes.TOUS_LES_TYPES) {
            sql.append(" AND type = ?");
            args.add(String.valueOf(type));
        }
        if (categorie != null) {
            sql.append(" AND categorie = ?");
            args.add(categorie);
        }
        if (membre != null) {
            sql.append(" AND membre = ?");
            args.add(membre);
        }
        if (mois != null) {
            sql.append(" AND substr(date, 4, 7) = ?");
            args.add(mois);
        }
        sql.append(" ORDER BY ").append(TRI_DATE).append(" DESC, id DESC");

        List<Transaction> liste = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]));
        while (c.moveToNext()) {
            liste.add(lireTransaction(c));
        }
        c.close();
        return liste;
    }

    private Transaction lireTransaction(Cursor c) {
        Transaction t = new Transaction(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getInt(c.getColumnIndexOrThrow("type")),
                c.getDouble(c.getColumnIndexOrThrow("montant")),
                c.getString(c.getColumnIndexOrThrow("categorie")),
                c.getString(c.getColumnIndexOrThrow("date")),
                c.getString(c.getColumnIndexOrThrow("membre")),
                texte(c, "note"));
        t.setFamilleId(c.getInt(c.getColumnIndexOrThrow("famille_id")));
        t.setHeure(texte(c, "heure"));
        t.setModePaiement(texte(c, "mode_paiement"));
        t.setRecurrente(c.getInt(c.getColumnIndexOrThrow("recurrente")) == 1);
        return t;
    }

    /** Lit une colonne texte en remplaçant NULL par "". */
    private String texte(Cursor c, String colonne) {
        String s = c.getString(c.getColumnIndexOrThrow(colonne));
        return s == null ? "" : s;
    }

    // ================================================================== totaux et statistiques (F2, F6, F8)

    /** Exécute une requête qui retourne un seul nombre (SUM, COUNT). */
    private double somme(String sql, String[] args) {
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        double resultat = c.moveToFirst() ? c.getDouble(0) : 0;
        c.close();
        return resultat;
    }

    /** Total des dépenses ou des revenus d'un mois (mois = null : toutes les périodes). */
    public double total(int familleId, int type, String mois) {
        if (mois == null) {
            return somme("SELECT SUM(montant) FROM transactions WHERE famille_id = ? AND type = ?",
                    new String[]{String.valueOf(familleId), String.valueOf(type)});
        }
        return somme("SELECT SUM(montant) FROM transactions WHERE famille_id = ? AND type = ? AND substr(date, 4, 7) = ?",
                new String[]{String.valueOf(familleId), String.valueOf(type), mois});
    }

    public double depensesCategorie(int familleId, String categorie, String mois) {
        if (mois == null) {
            return somme("SELECT SUM(montant) FROM transactions WHERE famille_id = ? AND type = ? AND categorie = ?",
                    new String[]{String.valueOf(familleId), String.valueOf(Transaction.DEPENSE), categorie});
        }
        return somme("SELECT SUM(montant) FROM transactions WHERE famille_id = ? AND type = ? AND categorie = ? AND substr(date, 4, 7) = ?",
                new String[]{String.valueOf(familleId), String.valueOf(Transaction.DEPENSE), categorie, mois});
    }

    public int nombreTransactions(int familleId, String mois) {
        if (mois == null) {
            return (int) somme("SELECT COUNT(*) FROM transactions WHERE famille_id = ?",
                    new String[]{String.valueOf(familleId)});
        }
        return (int) somme("SELECT COUNT(*) FROM transactions WHERE famille_id = ? AND substr(date, 4, 7) = ?",
                new String[]{String.valueOf(familleId), mois});
    }

    public Map<String, Double> depensesParCategorie(int familleId, String mois) {
        Map<String, Double> resultat = new LinkedHashMap<>();
        for (String categorie : Constantes.CATEGORIES) {
            double total = depensesCategorie(familleId, categorie, mois);
            if (total > 0) resultat.put(categorie, total);
        }
        return resultat;
    }

    public Map<String, Double> depensesParMois(int familleId) {
        Map<String, Double> resultat = new LinkedHashMap<>();
        for (String mois : moisDisponibles(familleId)) {
            resultat.put(mois, total(familleId, Transaction.DEPENSE, mois));
        }
        return resultat;
    }

    /** Mois (MM/aaaa) présents dans les transactions + mois courant, du plus ancien au plus récent. */
    public List<String> moisDisponibles(int familleId) {
        List<String> cles = new ArrayList<>();   // format aaaaMM pour pouvoir trier
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT DISTINCT substr(date, 7, 4) || substr(date, 4, 2) FROM transactions WHERE famille_id = ?",
                new String[]{String.valueOf(familleId)});
        while (c.moveToNext()) {
            cles.add(c.getString(0));
        }
        c.close();

        String mc = Outils.moisCourant();
        String cleCourante = mc.substring(3) + mc.substring(0, 2);
        if (!cles.contains(cleCourante)) cles.add(cleCourante);
        Collections.sort(cles);

        List<String> mois = new ArrayList<>();
        for (String cle : cles) {
            mois.add(cle.substring(4) + "/" + cle.substring(0, 4));
        }
        return mois;
    }
}
