/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : BudgetAdapter.java
 * Description : Adaptateur personnalisé (ArrayAdapter) : budget par catégorie avec ProgressBar
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.R;
import com.emsi.budgetfamilial.data.DatabaseHelper;
import com.emsi.budgetfamilial.util.Outils;

import java.util.List;

public class BudgetAdapter extends ArrayAdapter<String> {

    public interface OnModifierListener {
        void onModifier(String categorie);
    }

    private final DatabaseHelper db;
    private final int familleId;
    private final String mois;
    private final String devise;
    private final OnModifierListener listener;

    public BudgetAdapter(Context context, List<String> categories, DatabaseHelper db, int familleId,
                         String mois, OnModifierListener listener) {
        super(context, 0, categories);
        this.db = db;
        this.familleId = familleId;
        this.mois = mois;
        this.devise = db.getDevise(familleId);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View vue = convertView;
        if (vue == null) {
            vue = LayoutInflater.from(getContext()).inflate(R.layout.item_budget, parent, false);
        }
        final String categorie = getItem(position);
        if (categorie == null) return vue;

        TextView tvCategorie = vue.findViewById(R.id.tvBudgetCategorie);
        TextView tvMontants = vue.findViewById(R.id.tvBudgetMontants);
        ProgressBar pb = vue.findViewById(R.id.pbBudget);
        ImageButton btnModifier = vue.findViewById(R.id.btnModifierBudget);

        double budget = db.getBudgetCategorie(familleId, categorie);
        double depense = db.depensesCategorie(familleId, categorie, mois);
        int pourcentage = budget > 0 ? (int) Math.round(depense / budget * 100) : 0;

        tvCategorie.setText(categorie);
        tvMontants.setText(getContext().getString(R.string.consommation_format,
                Outils.formater(depense, devise), Outils.formater(budget, devise), pourcentage));
        pb.setProgress(Math.min(100, pourcentage));

        int couleur = pourcentage > 100 ? R.color.rouge_depense
                : (pourcentage >= 80 ? R.color.accent : R.color.primary);
        pb.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), couleur)));

        btnModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onModifier(categorie);
            }
        });
        return vue;
    }
}
