/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : BudgetActivity.java
 * Description : F6 - Gestion du budget mensuel global et par catégorie, alerte de dépassement
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.adapter.BudgetAdapter;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.util.Outils;

import java.util.ArrayList;

public class BudgetActivity extends BaseActivity {

    private EditText etBudgetGlobal;
    private ProgressBar pbGlobal;
    private TextView tvConsommationGlobale;
    private TextView tvAlerte;
    private ListView lvBudgets;
    private BudgetAdapter adapter;
    private String mois;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);
        configurerToolbar(R.string.titre_budget, true);

        mois = getIntent().getStringExtra(Constantes.EXTRA_MOIS);
        if (mois == null) mois = Outils.moisCourant();

        etBudgetGlobal = findViewById(R.id.etBudgetGlobal);
        pbGlobal = findViewById(R.id.pbGlobal);
        tvConsommationGlobale = findViewById(R.id.tvConsommationGlobale);
        tvAlerte = findViewById(R.id.tvAlerte);
        lvBudgets = findViewById(R.id.lvBudgets);
        Button btnDefinir = findViewById(R.id.btnDefinirBudget);

        etBudgetGlobal.setText(String.valueOf(db.getBudgetGlobal(familleId)));

        adapter = new BudgetAdapter(this, new ArrayList<>(db.getCategoriesBudget(familleId)), db, familleId,
                mois, this::modifierBudgetCategorie);
        lvBudgets.setAdapter(adapter);

        // Clic sur une catégorie -> historique filtré (catégorie + mois transmis)
        lvBudgets.setOnItemClickListener((parent, view, position, id) -> {
            String categorie = adapter.getItem(position);
            Intent intent = creerIntent(HistoryActivity.class);
            intent.putExtra(Constantes.EXTRA_CATEGORIE, categorie);
            intent.putExtra(Constantes.EXTRA_MOIS, mois);
            startActivity(intent);
        });

        btnDefinir.setOnClickListener(v -> {
            double valeur = lireMontant(etBudgetGlobal);
            if (valeur < 0) return;
            db.modifierBudgetGlobal(familleId, valeur);
            afficherToast(R.string.budget_global_maj);
            actualiser();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiser();
    }

    private void actualiser() {
        double budget = db.getBudgetGlobal(familleId);
        double depenses = db.total(familleId, Transaction.DEPENSE, mois);
        int pourcentage = budget > 0 ? (int) Math.round(depenses / budget * 100) : 0;

        pbGlobal.setProgress(Math.min(100, pourcentage));
        int couleur = pourcentage > 100 ? R.color.rouge_depense
                : (pourcentage >= 80 ? R.color.accent : R.color.primary);
        pbGlobal.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(this, couleur)));
        tvConsommationGlobale.setText(getString(R.string.consommation_format,
                formater(depenses), formater(budget), pourcentage));

        // Alerte : budget global ou budget de catégorie dépassé
        StringBuilder depassements = new StringBuilder();
        if (budget > 0 && depenses > budget) {
            depassements.append(getString(R.string.label_budget_global));
        }
        for (String categorie : db.getCategoriesBudget(familleId)) {
            double budgetCategorie = db.getBudgetCategorie(familleId, categorie);
            if (budgetCategorie > 0 && db.depensesCategorie(familleId, categorie, mois) > budgetCategorie) {
                if (depassements.length() > 0) depassements.append(", ");
                depassements.append(categorie);
            }
        }
        if (db.isAlertesActives(familleId) && depassements.length() > 0) {
            tvAlerte.setText(getString(R.string.alerte_depassement, depassements.toString()));
            tvAlerte.setVisibility(View.VISIBLE);
        } else {
            tvAlerte.setVisibility(View.GONE);
        }

        adapter.notifyDataSetChanged();
    }

    /** AlertDialog avec un champ de saisie pour modifier le budget d'une catégorie. */
    private void modifierBudgetCategorie(final String categorie) {
        final EditText saisie = new EditText(this);
        saisie.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        saisie.setHint(R.string.hint_budget);
        saisie.setText(String.valueOf(db.getBudgetCategorie(familleId, categorie)));

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_budget_titre, categorie))
                .setView(saisie)
                .setPositiveButton(R.string.action_enregistrer, (dialog, which) -> {
                    double valeur = lireMontant(saisie);
                    if (valeur < 0) return;
                    db.modifierBudgetCategorie(familleId, categorie, valeur);
                    afficherToast(R.string.budget_categorie_maj);
                    actualiser();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }
}
