/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : TransactionAdapter.java
 * Description : Adaptateur (ArrayAdapter) pour afficher une liste de transactions
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.R;
import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.util.Outils;

import java.util.List;

public class TransactionAdapter extends ArrayAdapter<Transaction> {

    /** Écouteur appelé lorsque l'utilisateur clique sur le bouton "trois points" d'une ligne. */
    public interface OnMenuClickListener {
        void onMenuClick(View ancre, Transaction transaction);
    }

    private final String devise;
    private final OnMenuClickListener listener;

    public TransactionAdapter(Context context, List<Transaction> donnees, String devise,
                              OnMenuClickListener listener) {
        super(context, 0, donnees);
        this.devise = devise;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View vue = convertView;
        if (vue == null) {
            vue = LayoutInflater.from(getContext()).inflate(R.layout.item_transaction, parent, false);
        }
        final Transaction t = getItem(position);
        if (t == null) return vue;

        ImageView imgType = vue.findViewById(R.id.imgType);
        TextView tvCategorie = vue.findViewById(R.id.tvCategorie);
        TextView tvDetails = vue.findViewById(R.id.tvDetails);
        TextView tvMontant = vue.findViewById(R.id.tvMontant);
        final ImageButton btnMenu = vue.findViewById(R.id.btnMenu);

        boolean depense = t.getType() == Transaction.DEPENSE;

        tvCategorie.setText(t.getCategorie());
        tvDetails.setText(t.getDate() + "  •  " + t.getMembre());
        if (depense) {
            imgType.setImageResource(R.drawable.ic_arrow_up);
            imgType.setBackgroundResource(R.drawable.bg_icon_depense);
            tvMontant.setText("- " + Outils.formater(t.getMontant(), devise));
            tvMontant.setTextColor(ContextCompat.getColor(getContext(), R.color.rouge_depense));
        } else {
            imgType.setImageResource(R.drawable.ic_arrow_down);
            imgType.setBackgroundResource(R.drawable.bg_icon_revenu);
            tvMontant.setText("+ " + Outils.formater(t.getMontant(), devise));
            tvMontant.setTextColor(ContextCompat.getColor(getContext(), R.color.vert_revenu));
        }

        if (listener == null) {
            btnMenu.setVisibility(View.GONE);
        } else {
            btnMenu.setVisibility(View.VISIBLE);
            btnMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onMenuClick(btnMenu, t);
                }
            });
        }
        return vue;
    }
}
