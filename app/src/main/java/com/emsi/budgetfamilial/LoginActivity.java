/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : LoginActivity.java
 * Description : F1 - Écran de connexion (vérification des identifiants)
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
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Utilisateur;

public class LoginActivity extends BaseActivity {

    private EditText etEmail;
    private EditText etMotDePasse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        Button btnConnexion = findViewById(R.id.btnConnexion);
        TextView tvCreerCompte = findViewById(R.id.tvCreerCompte);

        btnConnexion.setOnClickListener(v -> seConnecter());
        tvCreerCompte.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void seConnecter() {
        String email = etEmail.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.erreur_champ_requis));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.erreur_email_invalide));
            return;
        }
        if (motDePasse.isEmpty()) {
            etMotDePasse.setError(getString(R.string.erreur_champ_requis));
            return;
        }

        Utilisateur utilisateur = DataStore.getInstance().connecter(email, motDePasse);
        if (utilisateur == null) {
            Toast.makeText(this, R.string.login_erreur_identifiants, Toast.LENGTH_LONG).show();
            return;
        }

        // Transmission de données avec putExtra()
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra(Constantes.EXTRA_USER_ID, utilisateur.getId());
        intent.putExtra(Constantes.EXTRA_FAMILLE_ID, utilisateur.getFamilleId());
        startActivity(intent);
        finish();
    }
}
