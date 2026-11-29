/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : HistoryActivity.java
 * Description : F5 - Historique : ListView, filtres, PopupMenu, AlertDialog de suppression
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.emsi.budgetfamilial.adapter.TransactionAdapter;
import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Transaction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class HistoryActivity extends BaseActivity {

    private final DataStore store = DataStore.getInstance();

    private Spinner spType;
    private Spinner spCategorie;
    private Spinner spMembre;
    private Spinner spMois;
    private TextView tvTotal;
    private TransactionAdapter adapter;
    private boolean plusRecentDabord = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        configurerToolbar(R.string.titre_historique, true);

        spType = findViewById(R.id.spType);
        spCategorie = findViewById(R.id.spCategorie);
        spMembre = findViewById(R.id.spMembre);
        spMois = findViewById(R.id.spMois);
        tvTotal = findViewById(R.id.tvTotal);
        ListView lvTransactions = findViewById(R.id.lvTransactions);
        lvTransactions.setEmptyView(findViewById(R.id.tvVide));

        // --- Spinner "type"
        ArrayAdapter<CharSequence> adapterType = ArrayAdapter.createFromResource(this,
                R.array.array_filtre_type, android.R.layout.simple_spinner_item);
        adapterType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapterType);

        // --- Spinner "catégorie" (Toutes + catégories de dépense + sources de revenu)
        List<String> categories = new ArrayList<>();
        categories.add(getString(R.string.filtre_toutes));
        categories.addAll(Arrays.asList(DataStore.CATEGORIES));
        categories.addAll(Arrays.asList(DataStore.SOURCES));
        spCategorie.setAdapter(creerAdapter(categories));

        // --- Spinner "membre"
        List<String> membres = new ArrayList<>();
        membres.add(getString(R.string.filtre_tous));
        membres.addAll(store.getNomsMembres());
        spMembre.setAdapter(creerAdapter(membres));

        // --- Spinner "période" (mois disponibles)
        List<String> mois = new ArrayList<>();
        mois.add(getString(R.string.periode_toutes));
        mois.addAll(store.moisDisponibles());
        spMois.setAdapter(creerAdapter(mois));

        // Pré-sélection si on arrive depuis l'écran Budget (catégorie + mois transmis)
        selectionner(spCategorie, getIntent().getStringExtra(Constantes.EXTRA_CATEGORIE));
        selectionner(spMois, getIntent().getStringExtra(Constantes.EXTRA_MOIS));

        // --- Liste
        adapter = new TransactionAdapter(this, new ArrayList<Transaction>(), this::afficherMenu);
        lvTransactions.setAdapter(adapter);
        lvTransactions.setOnItemClickListener((parent, view, position, id) -> {
            Transaction t = adapter.getItem(position);
            if (t != null) ouvrirEdition(t);
        });

        AdapterView.OnItemSelectedListener ecouteurFiltre = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                appliquerFiltres();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        };
        spType.setOnItemSelectedListener(ecouteurFiltre);
        spCategorie.setOnItemSelectedListener(ecouteurFiltre);
        spMembre.setOnItemSelectedListener(ecouteurFiltre);
        spMois.setOnItemSelectedListener(ecouteurFiltre);
    }

    @Override
    protected void onResume() {
        super.onResume();
        appliquerFiltres();   // actualise la liste après une modification
    }

    private ArrayAdapter<String> creerAdapter(List<String> donnees) {
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, donnees);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private void appliquerFiltres() {
        int type = spType.getSelectedItemPosition() - 1;   // 0 = Tous -> -1, 1 = Dépenses -> 0, 2 = Revenus -> 1
        String categorie = spCategorie.getSelectedItemPosition() <= 0 ? null
                : spCategorie.getSelectedItem().toString();
        String membre = spMembre.getSelectedItemPosition() <= 0 ? null
                : spMembre.getSelectedItem().toString();
        String mois = spMois.getSelectedItemPosition() <= 0 ? null
                : spMois.getSelectedItem().toString();

        List<Transaction> resultat = store.filtrer(type, categorie, membre, mois);
        if (!plusRecentDabord) Collections.reverse(resultat);

        adapter.clear();
        adapter.addAll(resultat);
        adapter.notifyDataSetChanged();

        double solde = 0;
        for (Transaction t : resultat) {
            solde += t.getType() == Transaction.REVENU ? t.getMontant() : -t.getMontant();
        }
        tvTotal.setText(getString(R.string.historique_total, resultat.size(), store.formater(solde)));
    }

    private void ouvrirEdition(Transaction t) {
        Class<?> cible = t.getType() == Transaction.DEPENSE ? AddExpenseActivity.class : AddIncomeActivity.class;
        Intent intent = new Intent(this, cible);
        intent.putExtra(Constantes.EXTRA_TRANSACTION_ID, t.getId());   // mode modification
        startActivity(intent);
    }

    /** PopupMenu associé au bouton "trois points" d'une ligne. */
    private void afficherMenu(View ancre, final Transaction t) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.menu_transaction_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_details) {
                afficherDetails(t);
            } else if (id == R.id.popup_modifier) {
                ouvrirEdition(t);
            } else if (id == R.id.popup_supprimer) {
                confirmerSuppression(t);
            }
            return true;
        });
        popup.show();
    }

    private void afficherDetails(Transaction t) {
        String type = getString(t.getType() == Transaction.DEPENSE
                ? R.string.type_depense_singulier : R.string.type_revenu_singulier);
        String date = t.getHeure().isEmpty() ? t.getDate() : t.getDate() + " " + t.getHeure();
        String note = t.getNote().isEmpty() ? "-" : t.getNote();
        new AlertDialog.Builder(this)
                .setTitle(R.string.action_details)
                .setMessage(getString(R.string.details_transaction, type, t.getCategorie(),
                        store.formater(t.getMontant()), date, t.getMembre(), note))
                .setPositiveButton(R.string.action_fermer, null)
                .show();
    }

    private void confirmerSuppression(final Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_suppr_titre)
                .setMessage(R.string.dialog_suppr_msg)
                .setPositiveButton(R.string.action_supprimer, (dialog, which) -> {
                    store.supprimer(t.getId());
                    appliquerFiltres();
                    afficherToast(R.string.transaction_supprimee);
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    // ------------------------------------------------------------ menu d'options

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reset_filtres) {
            spType.setSelection(0);
            spCategorie.setSelection(0);
            spMembre.setSelection(0);
            spMois.setSelection(0);
            appliquerFiltres();
            return true;
        } else if (id == R.id.action_inverser_tri) {
            plusRecentDabord = !plusRecentDabord;
            appliquerFiltres();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
