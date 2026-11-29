/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : StatisticsActivity.java
 * Description : F8 - Statistiques : récapitulatif (TableLayout) et graphiques en barres
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.view.ChartView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatisticsActivity extends BaseActivity {

    private final DataStore store = DataStore.getInstance();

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
        periodes.addAll(store.moisDisponibles());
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiser();
    }

    private void actualiser() {
        String mois = spPeriode.getSelectedItemPosition() <= 0 ? null
                : spPeriode.getSelectedItem().toString();

        double revenus = store.total(Transaction.REVENU, mois);
        double depenses = store.total(Transaction.DEPENSE, mois);
        tvRevenus.setText(store.formater(revenus));
        tvDepenses.setText(store.formater(depenses));
        tvSolde.setText(store.formater(revenus - depenses));
        tvNombre.setText(String.valueOf(store.nombreTransactions(mois)));

        // Graphique 1 : répartition des dépenses par catégorie sur la période choisie
        remplirGraphique(chartCategories, store.depensesParCategorie(mois), R.color.primary);
        // Graphique 2 : évolution mensuelle des dépenses
        remplirGraphique(chartMois, store.depensesParMois(), R.color.accent);
    }

    private void remplirGraphique(ChartView graphique, Map<String, Double> donnees, int couleurRes) {
        List<String> libelles = new ArrayList<>(donnees.keySet());
        List<Float> valeurs = new ArrayList<>();
        for (Double d : donnees.values()) valeurs.add(d.floatValue());
        graphique.setDonnees(libelles, valeurs, ContextCompat.getColor(this, couleurRes));
    }
}
