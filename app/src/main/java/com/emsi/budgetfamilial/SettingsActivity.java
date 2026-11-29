/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : SettingsActivity.java
 * Description : F9 - Paramètres et profil : devise, alertes, mot de passe, déconnexion
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AlertDialog;

import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Utilisateur;

public class SettingsActivity extends BaseActivity {

    private final DataStore store = DataStore.getInstance();

    private EditText etNom;
    private EditText etEmail;
    private Spinner spDevise;
    private CheckBox cbAlertes;
    private Utilisateur utilisateur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        configurerToolbar(R.string.titre_parametres, true);

        utilisateur = store.getUtilisateurCourant();

        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmail);
        spDevise = findViewById(R.id.spDevise);
        cbAlertes = findViewById(R.id.cbAlertes);

        ArrayAdapter<CharSequence> adapterDevises = ArrayAdapter.createFromResource(this,
                R.array.array_devises, android.R.layout.simple_spinner_item);
        adapterDevises.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDevise.setAdapter(adapterDevises);
        selectionner(spDevise, store.getDevise());

        if (utilisateur != null) {
            etNom.setText(utilisateur.getNom());
            etEmail.setText(utilisateur.getEmail());
        }
        cbAlertes.setChecked(store.isAlertesActives());

        findViewById(R.id.btnEnregistrerProfil).setOnClickListener(v -> enregistrerProfil());
        findViewById(R.id.btnChangerMdp).setOnClickListener(v -> afficherDialogueMotDePasse());
        findViewById(R.id.btnDeconnexion).setOnClickListener(v -> confirmerDeconnexion());
    }

    private void enregistrerProfil() {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        if (nom.isEmpty()) {
            etNom.setError(getString(R.string.erreur_champ_requis));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.erreur_email_invalide));
            return;
        }
        if (utilisateur != null) {
            utilisateur.setNom(nom);
            utilisateur.setEmail(email);
        }
        store.setDevise(spDevise.getSelectedItem().toString());
        store.setAlertesActives(cbAlertes.isChecked());
        afficherToast(R.string.profil_enregistre);
    }

    private void afficherDialogueMotDePasse() {
        final EditText saisie = new EditText(this);
        saisie.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        saisie.setHint(R.string.hint_nouveau_mdp);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_mdp_titre)
                .setView(saisie)
                .setPositiveButton(R.string.action_enregistrer, (dialog, which) -> {
                    String mdp = saisie.getText().toString();
                    if (mdp.length() < 6) {
                        afficherToast(R.string.erreur_mdp_court);
                    } else if (utilisateur != null) {
                        utilisateur.setMotDePasse(mdp);
                        afficherToast(R.string.mdp_modifie);
                    }
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }
}
