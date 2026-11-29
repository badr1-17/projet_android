/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : DashboardActivity.java
 * Description : F2 - Tableau de bord + redéfinition du cycle de vie (onStart, onResume, onPause, onStop, onDestroy)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.adapter.TransactionAdapter;
import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.model.Utilisateur;

import java.util.List;

public class DashboardActivity extends BaseActivity {

    private final DataStore store = DataStore.getInstance();

    private String userId;
    private String familleId;

    private TextView tvBienvenue;
    private TextView tvSolde;
    private TextView tvRevenus;
    private TextView tvDepenses;
    private TextView tvBudgetRestant;
    private TextView tvAlerte;
    private TextView tvAucune;
    private LinearLayout llDernieres;

    // ------------------------------------------------------------ cycle de vie

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onCreate (recréation = " + (savedInstanceState != null) + ")");
        setContentView(R.layout.activity_dashboard);
        configurerToolbar(R.string.titre_dashboard, false);

        // Réception des données transmises par LoginActivity / RegisterActivity
        userId = getIntent().getStringExtra(Constantes.EXTRA_USER_ID);
        familleId = getIntent().getStringExtra(Constantes.EXTRA_FAMILLE_ID);

        tvBienvenue = findViewById(R.id.tvBienvenue);
        tvSolde = findViewById(R.id.tvSolde);
        tvRevenus = findViewById(R.id.tvRevenus);
        tvDepenses = findViewById(R.id.tvDepenses);
        tvBudgetRestant = findViewById(R.id.tvBudgetRestant);
        tvAlerte = findViewById(R.id.tvAlerte);
        tvAucune = findViewById(R.id.tvAucune);
        llDernieres = findViewById(R.id.llDernieres);

        findViewById(R.id.btnDepense).setOnClickListener(v -> {
            Intent i = new Intent(this, AddExpenseActivity.class);
            i.putExtra(Constantes.EXTRA_USER_ID, userId);
            i.putExtra(Constantes.EXTRA_FAMILLE_ID, familleId);
            startActivity(i);
        });
        findViewById(R.id.btnRevenu).setOnClickListener(v -> {
            Intent i = new Intent(this, AddIncomeActivity.class);
            i.putExtra(Constantes.EXTRA_USER_ID, userId);
            i.putExtra(Constantes.EXTRA_FAMILLE_ID, familleId);
            startActivity(i);
        });
        findViewById(R.id.btnHistorique).setOnClickListener(v -> {
            Intent i = new Intent(this, HistoryActivity.class);
            i.putExtra(Constantes.EXTRA_FAMILLE_ID, familleId);
            startActivity(i);
        });
        findViewById(R.id.btnBudget).setOnClickListener(v -> {
            Intent i = new Intent(this, BudgetActivity.class);
            i.putExtra(Constantes.EXTRA_FAMILLE_ID, familleId);
            i.putExtra(Constantes.EXTRA_MOIS, store.moisCourant());
            startActivity(i);
        });
        findViewById(R.id.btnStatistiques).setOnClickListener(v -> {
            Intent i = new Intent(this, StatisticsActivity.class);
            i.putExtra(Constantes.EXTRA_FAMILLE_ID, familleId);
            i.putExtra(Constantes.EXTRA_PERIODE, store.moisCourant());
            startActivity(i);
        });
        findViewById(R.id.btnMembres).setOnClickListener(v -> {
            Intent i = new Intent(this, FamilyMembersActivity.class);
            i.putExtra(Constantes.EXTRA_FAMILLE_ID, familleId);
            startActivity(i);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onStart (l'activité devient visible)");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onResume (l'activité est au premier plan)");
        // Rafraîchit les données après un ajout / une modification dans une autre activité
        actualiser();
    }

    @Override
    protected void onPause() {
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onPause (l'activité perd le focus)");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onStop (l'activité n'est plus visible)");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onDestroy (isChangingConfigurations = "
                + isChangingConfigurations() + ")");
        super.onDestroy();
    }

    // ------------------------------------------------------------ affichage

    private void actualiser() {
        String mois = store.moisCourant();
        double revenus = store.total(Transaction.REVENU, mois);
        double depenses = store.total(Transaction.DEPENSE, mois);
        double restant = store.getBudgetGlobal() - depenses;
        double solde = revenus - depenses;

        Utilisateur u = store.getUtilisateurCourant();
        tvBienvenue.setText(getString(R.string.bienvenue, u != null ? u.getNom() : ""));

        tvSolde.setText(store.formater(solde));
        tvSolde.setTextColor(ContextCompat.getColor(this, solde < 0 ? R.color.rouge_depense : R.color.primary));
        tvRevenus.setText(store.formater(revenus));
        tvDepenses.setText(store.formater(depenses));
        tvBudgetRestant.setText(store.formater(restant));
        tvBudgetRestant.setTextColor(ContextCompat.getColor(this,
                restant < 0 ? R.color.rouge_depense : R.color.texte_principal));

        tvAlerte.setVisibility(store.isAlertesActives() && restant < 0 ? View.VISIBLE : View.GONE);

        // Dernières transactions (5 maximum), construites avec le même adaptateur que l'historique
        List<Transaction> toutes = store.filtrer(DataStore.TOUS_LES_TYPES, null, null, null);
        List<Transaction> dernieres = toutes.subList(0, Math.min(5, toutes.size()));
        TransactionAdapter adapter = new TransactionAdapter(this, dernieres, null);
        llDernieres.removeAllViews();
        for (int i = 0; i < adapter.getCount(); i++) {
            llDernieres.addView(adapter.getView(i, null, llDernieres));
        }
        tvAucune.setVisibility(dernieres.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ menu d'options

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            Intent i = new Intent(this, SettingsActivity.class);
            i.putExtra(Constantes.EXTRA_USER_ID, userId);
            startActivity(i);
            return true;
        } else if (id == R.id.action_refresh) {
            actualiser();
            afficherToast(R.string.donnees_actualisees);
            return true;
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.app_name)
                    .setMessage(R.string.a_propos_message)
                    .setPositiveButton(R.string.action_fermer, null)
                    .show();
            return true;
        } else if (id == R.id.action_logout) {
            confirmerDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
