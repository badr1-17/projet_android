/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : RegisterActivity.java
 * Description : F1 - Écran de création d'un compte famille
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.CheckBox;
import android.widget.EditText;

import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Utilisateur;

public class RegisterActivity extends BaseActivity {

    private EditText etNomFamille;
    private EditText etEmail;
    private EditText etMotDePasse;
    private EditText etConfirmation;
    private CheckBox cbConditions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        configurerToolbar(R.string.titre_inscription, true);

        etNomFamille = findViewById(R.id.etNomFamille);
        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        etConfirmation = findViewById(R.id.etConfirmation);
        cbConditions = findViewById(R.id.cbConditions);

        findViewById(R.id.btnInscription).setOnClickListener(v -> sInscrire());
    }

    private void sInscrire() {
        String nom = etNomFamille.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mdp = etMotDePasse.getText().toString();
        String confirmation = etConfirmation.getText().toString();

        if (nom.isEmpty()) {
            etNomFamille.setError(getString(R.string.erreur_champ_requis));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.erreur_email_invalide));
            return;
        }
        if (mdp.length() < 6) {
            etMotDePasse.setError(getString(R.string.erreur_mdp_court));
            return;
        }
        if (!mdp.equals(confirmation)) {
            etConfirmation.setError(getString(R.string.erreur_mdp_different));
            return;
        }
        if (!cbConditions.isChecked()) {
            afficherToast(R.string.erreur_conditions);
            return;
        }

        Utilisateur utilisateur = DataStore.getInstance().inscrire(nom, email, mdp);
        if (utilisateur == null) {
            etEmail.setError(getString(R.string.erreur_email_existe));
            return;
        }

        afficherToast(R.string.inscription_ok);
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra(Constantes.EXTRA_USER_ID, utilisateur.getId());
        intent.putExtra(Constantes.EXTRA_FAMILLE_ID, utilisateur.getFamilleId());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
