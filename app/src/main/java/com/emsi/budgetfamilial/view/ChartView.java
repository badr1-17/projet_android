/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : ChartView.java
 * Description : Vue personnalisée : diagramme en barres dessiné avec Canvas
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.R;

import java.util.ArrayList;
import java.util.List;

public class ChartView extends View {

    private final List<String> libelles = new ArrayList<>();
    private final List<Float> valeurs = new ArrayList<>();
    private final Paint paintBarre = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintLibelle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintValeur = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float densite;
    private final float echelleTexte;

    public ChartView(Context context) {
        this(context, null);
    }

    public ChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        densite = getResources().getDisplayMetrics().density;
        echelleTexte = getResources().getDisplayMetrics().scaledDensity;
        paintBarre.setColor(ContextCompat.getColor(context, R.color.primary));
        paintLibelle.setColor(ContextCompat.getColor(context, R.color.texte_secondaire));
        paintLibelle.setTextSize(11 * echelleTexte);
        paintLibelle.setTextAlign(Paint.Align.CENTER);
        paintValeur.setColor(ContextCompat.getColor(context, R.color.texte_principal));
        paintValeur.setTextSize(11 * echelleTexte);
        paintValeur.setTextAlign(Paint.Align.CENTER);
        paintValeur.setFakeBoldText(true);
    }

    public void setDonnees(List<String> libelles, List<Float> valeurs, int couleurBarres) {
        this.libelles.clear();
        this.valeurs.clear();
        this.libelles.addAll(libelles);
        this.valeurs.addAll(valeurs);
        paintBarre.setColor(couleurBarres);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float largeur = getWidth();
        float hauteur = getHeight();

        if (valeurs.isEmpty()) {
            canvas.drawText(getContext().getString(R.string.graph_aucune_donnee),
                    largeur / 2f, hauteur / 2f, paintLibelle);
            return;
        }

        float marge = 12 * densite;
        float basZoneLibelle = 24 * densite;
        float hautZoneValeur = 22 * densite;
        float zoneHauteur = hauteur - basZoneLibelle - hautZoneValeur;
        float zoneLargeur = largeur - 2 * marge;
        float pas = zoneLargeur / valeurs.size();
        float largeurBarre = pas * 0.6f;

        float max = 0;
        for (float v : valeurs) max = Math.max(max, v);
        if (max <= 0) max = 1;

        for (int i = 0; i < valeurs.size(); i++) {
            float centreX = marge + pas * i + pas / 2f;
            float hBarre = valeurs.get(i) / max * zoneHauteur;
            float haut = hautZoneValeur + (zoneHauteur - hBarre);
            float bas = hautZoneValeur + zoneHauteur;
            RectF rect = new RectF(centreX - largeurBarre / 2f, haut, centreX + largeurBarre / 2f, bas);
            canvas.drawRoundRect(rect, 6 * densite, 6 * densite, paintBarre);

            canvas.drawText(String.valueOf(Math.round(valeurs.get(i))), centreX, haut - 4 * densite, paintValeur);

            String texte = libelles.get(i);
            if (texte.length() > 7) texte = texte.substring(0, 6) + ".";
            canvas.drawText(texte, centreX, hauteur - 6 * densite, paintLibelle);
        }
    }
}
