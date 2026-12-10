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

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.adapter.TransactionAdapter;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.model.Utilisateur;
import com.emsi.budgetfamilial.util.Outils;

import java.util.List;

public class DashboardActivity extends BaseActivity {

    private static final int CODE_PERMISSION_NOTIF = 1;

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
        super.onCreate(savedInstanceState);   // BaseActivity lit userId et familleId (putExtra)
        Log.d(Constantes.TAG_CYCLE, "Dashboard : onCreate (recréation = " + (savedInstanceState != null) + ")");
        setContentView(R.layout.activity_dashboard);
        configurerToolbar(R.string.titre_dashboard, false);

        tvBienvenue = findViewById(R.id.tvBienvenue);
        tvSolde = findViewById(R.id.tvSolde);
        tvRevenus = findViewById(R.id.tvRevenus);
        tvDepenses = findViewById(R.id.tvDepenses);
        tvBudgetRestant = findViewById(R.id.tvBudgetRestant);
        tvAlerte = findViewById(R.id.tvAlerte);
        tvAucune = findViewById(R.id.tvAucune);
        llDernieres = findViewById(R.id.llDernieres);

        // Intents explicites : userId et familleId sont transmis par creerIntent()
        findViewById(R.id.btnDepense).setOnClickListener(v -> startActivity(creerIntent(AddExpenseActivity.class)));
        findViewById(R.id.btnRevenu).setOnClickListener(v -> startActivity(creerIntent(AddIncomeActivity.class)));
        findViewById(R.id.btnHistorique).setOnClickListener(v -> startActivity(creerIntent(HistoryActivity.class)));
        findViewById(R.id.btnBudget).setOnClickListener(v -> {
            Intent i = creerIntent(BudgetActivity.class);
            i.putExtra(Constantes.EXTRA_MOIS, Outils.moisCourant());
            startActivity(i);
        });
        findViewById(R.id.btnStatistiques).setOnClickListener(v -> {
            Intent i = creerIntent(StatisticsActivity.class);
            i.putExtra(Constantes.EXTRA_PERIODE, Outils.moisCourant());
            startActivity(i);
        });
        findViewById(R.id.btnMembres).setOnClickListener(v -> startActivity(creerIntent(FamilyMembersActivity.class)));

        // Android 13+ : la permission d'afficher des notifications doit être demandée à l'utilisateur
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, CODE_PERMISSION_NOTIF);
        }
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
        String mois = Outils.moisCourant();
        double revenus = db.total(familleId, Transaction.REVENU, mois);
        double depenses = db.total(familleId, Transaction.DEPENSE, mois);
        double restant = db.getBudgetGlobal(familleId) - depenses;
        double solde = revenus - depenses;

        Utilisateur u = db.getUtilisateur(userId);
        tvBienvenue.setText(getString(R.string.bienvenue, u != null ? u.getNom() : ""));

        tvSolde.setText(formater(solde));
        tvSolde.setTextColor(ContextCompat.getColor(this, solde < 0 ? R.color.rouge_depense : R.color.primary));
        tvRevenus.setText(formater(revenus));
        tvDepenses.setText(formater(depenses));
        tvBudgetRestant.setText(formater(restant));
        tvBudgetRestant.setTextColor(ContextCompat.getColor(this,
                restant < 0 ? R.color.rouge_depense : R.color.texte_principal));

        tvAlerte.setVisibility(db.isAlertesActives(familleId) && restant < 0 ? View.VISIBLE : View.GONE);

        // Dernières transactions (5 maximum), construites avec le même adaptateur que l'historique
        List<Transaction> toutes = db.filtrer(familleId, Constantes.TOUS_LES_TYPES, null, null, null);
        List<Transaction> dernieres = toutes.subList(0, Math.min(5, toutes.size()));
        TransactionAdapter adapter = new TransactionAdapter(this, dernieres, db.getDevise(familleId), null);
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
            startActivity(creerIntent(SettingsActivity.class));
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
