/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : BaseActivity.java
 * Description : Activité de base : Toolbar, sélecteurs date/heure, dialogue de déconnexion, utilitaires
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.budgetfamilial.data.DataStore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public abstract class BaseActivity extends AppCompatActivity {

    private static final SimpleDateFormat FORMAT_DATE = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);

    /** Installe la Toolbar de l'écran (titre + bouton retour optionnel). */
    protected void configurerToolbar(int titreRes, boolean boutonRetour) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(titreRes);
            actionBar.setDisplayHomeAsUpEnabled(boutonRetour);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    protected void afficherToast(int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

    /** Lit un montant strictement positif ; affiche une erreur et retourne -1 sinon. */
    protected double lireMontant(EditText champ) {
        String texte = champ.getText().toString().trim().replace(',', '.');
        if (texte.isEmpty()) {
            champ.setError(getString(R.string.erreur_champ_requis));
            return -1;
        }
        try {
            double valeur = Double.parseDouble(texte);
            if (valeur <= 0) {
                champ.setError(getString(R.string.erreur_montant_invalide));
                return -1;
            }
            return valeur;
        } catch (NumberFormatException e) {
            champ.setError(getString(R.string.erreur_montant_invalide));
            return -1;
        }
    }

    /** Sélectionne dans un Spinner l'élément dont le texte est égal à "valeur". */
    protected void selectionner(Spinner spinner, String valeur) {
        if (valeur == null || spinner.getAdapter() == null) return;
        for (int i = 0; i < spinner.getAdapter().getCount(); i++) {
            if (spinner.getAdapter().getItem(i).toString().equals(valeur)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    protected String dateDuJour() {
        return FORMAT_DATE.format(new Date());
    }

    protected String heureActuelle() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.FRANCE, "%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    /** DatePickerDialog : le texte du bouton est mis à jour avec la date choisie. */
    protected void choisirDate(final Button bouton) {
        Calendar c = Calendar.getInstance();
        try {
            Date d = FORMAT_DATE.parse(bouton.getText().toString());
            if (d != null) c.setTime(d);
        } catch (ParseException ignore) {
            // on garde la date du jour
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker vue, int annee, int mois, int jour) {
                        bouton.setText(String.format(Locale.FRANCE, "%02d/%02d/%04d", jour, mois + 1, annee));
                    }
                },
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    /** TimePickerDialog : le texte du bouton est mis à jour avec l'heure choisie. */
    protected void choisirHeure(final Button bouton) {
        Calendar c = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(android.widget.TimePicker vue, int heure, int minute) {
                        bouton.setText(String.format(Locale.FRANCE, "%02d:%02d", heure, minute));
                    }
                },
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
        dialog.show();
    }

    /** Retour au tableau de bord (réutilise l'instance existante, qui se rafraîchit dans onResume). */
    protected void retournerAuDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    /** AlertDialog de confirmation avant la déconnexion. */
    protected void confirmerDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_deconnexion_titre)
                .setMessage(R.string.dialog_deconnexion_msg)
                .setPositiveButton(R.string.action_oui, (dialog, which) -> {
                    DataStore.getInstance().deconnecter();
                    Intent intent = new Intent(BaseActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.action_non, null)
                .show();
    }
}
