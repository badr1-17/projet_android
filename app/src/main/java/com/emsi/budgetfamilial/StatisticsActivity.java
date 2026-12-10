/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : StatisticsActivity.java
 * Description : F8 - Statistiques : récapitulatif (TableLayout), graphiques en barres, partage (Intent implicite)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.view.ChartView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatisticsActivity extends BaseActivity {

    private Spinner spPeriode;
    private TextView tvRevenus;
    private TextView tvDepenses;
    private TextView tvSolde;
    private TextView tvNombre;
    private ChartView chartCategories;
    private ChartView chartMois;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        configurerToolbar(R.string.titre_statistiques, true);

        spPeriode = findViewById(R.id.spPeriode);
        tvRevenus = findViewById(R.id.tvStatRevenus);
        tvDepenses = findViewById(R.id.tvStatDepenses);
        tvSolde = findViewById(R.id.tvStatSolde);
        tvNombre = findViewById(R.id.tvStatNombre);
        chartCategories = findViewById(R.id.chartCategories);
        chartMois = findViewById(R.id.chartMois);

        List<String> periodes = new ArrayList<>();
        periodes.add(getString(R.string.periode_toutes));
        periodes.addAll(db.moisDisponibles(familleId));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, periodes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPeriode.setAdapter(adapter);

        // Période reçue depuis le tableau de bord
        selectionner(spPeriode, getIntent().getStringExtra(Constantes.EXTRA_PERIODE));

        spPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualiser();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        findViewById(R.id.btnPartager).setOnClickListener(v -> partagerRapport());
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiser();
    }

    private void actualiser() {
        String mois = spPeriode.getSelectedItemPosition() <= 0 ? null
                : spPeriode.getSelectedItem().toString();

        double revenus = db.total(familleId, Transaction.REVENU, mois);
        double depenses = db.total(familleId, Transaction.DEPENSE, mois);
        tvRevenus.setText(formater(revenus));
        tvDepenses.setText(formater(depenses));
        tvSolde.setText(formater(revenus - depenses));
        tvNombre.setText(String.valueOf(db.nombreTransactions(familleId, mois)));

        // Graphique 1 : répartition des dépenses par catégorie sur la période choisie
        remplirGraphique(chartCategories, db.depensesParCategorie(familleId, mois), R.color.primary);
        // Graphique 2 : évolution mensuelle des dépenses
        remplirGraphique(chartMois, db.depensesParMois(familleId), R.color.accent);
    }

    private void remplirGraphique(ChartView graphique, Map<String, Double> donnees, int couleurRes) {
        List<String> libelles = new ArrayList<>(donnees.keySet());
        List<Float> valeurs = new ArrayList<>();
        for (Double d : donnees.values()) valeurs.add(d.floatValue());
        graphique.setDonnees(libelles, valeurs, ContextCompat.getColor(this, couleurRes));
    }

    /** Intent implicite : Android propose les applications capables de partager du texte. */
    private void partagerRapport() {
        String rapport = getString(R.string.rapport_texte,
                spPeriode.getSelectedItem().toString(),
                tvRevenus.getText(), tvDepenses.getText(), tvSolde.getText(), tvNombre.getText());

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.rapport_sujet));
        intent.putExtra(Intent.EXTRA_TEXT, rapport);
        startActivity(Intent.createChooser(intent, getString(R.string.btn_partager)));
    }
}
