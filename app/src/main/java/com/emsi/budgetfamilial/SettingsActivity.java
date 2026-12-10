/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : SettingsActivity.java
 * Description : F9 - Paramètres et profil : devise, alertes, mot de passe, déconnexion,
 *               taux de change (API REST dans un thread secondaire + ProgressBar, BroadcastReceiver)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.emsi.budgetfamilial.model.Utilisateur;
import com.emsi.budgetfamilial.network.ApiTauxDeChange;
import com.emsi.budgetfamilial.receiver.ConnexionReceiver;
import com.emsi.budgetfamilial.util.Outils;

import java.util.Locale;
import java.util.Map;

public class SettingsActivity extends BaseActivity {

    private EditText etNom;
    private EditText etEmail;
    private Spinner spDevise;
    private CheckBox cbAlertes;

    private TextView tvConnexion;
    private TextView tvTaux;
    private Button btnTaux;
    private ProgressBar pbTaux;

    private ConnexionReceiver connexionReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        configurerToolbar(R.string.titre_parametres, true);

        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmail);
        spDevise = findViewById(R.id.spDevise);
        cbAlertes = findViewById(R.id.cbAlertes);
        tvConnexion = findViewById(R.id.tvConnexion);
        tvTaux = findViewById(R.id.tvTaux);
        btnTaux = findViewById(R.id.btnTaux);
        pbTaux = findViewById(R.id.pbTaux);

        ArrayAdapter<CharSequence> adapterDevises = ArrayAdapter.createFromResource(this,
                R.array.array_devises, android.R.layout.simple_spinner_item);
        adapterDevises.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDevise.setAdapter(adapterDevises);
        selectionner(spDevise, db.getDevise(familleId));

        Utilisateur utilisateur = db.getUtilisateur(userId);
        if (utilisateur != null) {
            etNom.setText(utilisateur.getNom());
            etEmail.setText(utilisateur.getEmail());
        }
        cbAlertes.setChecked(db.isAlertesActives(familleId));

        findViewById(R.id.btnEnregistrerProfil).setOnClickListener(v -> enregistrerProfil());
        findViewById(R.id.btnChangerMdp).setOnClickListener(v -> afficherDialogueMotDePasse());
        findViewById(R.id.btnDeconnexion).setOnClickListener(v -> confirmerDeconnexion());
        btnTaux.setOnClickListener(v -> chargerTauxDeChange());

        // BroadcastReceiver : prévenu quand la connexion Internet change
        connexionReceiver = new ConnexionReceiver(this::afficherEtatConnexion);
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(connexionReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        afficherEtatConnexion(Outils.estConnecte(this));
    }

    @Override
    protected void onPause() {
        unregisterReceiver(connexionReceiver);
        super.onPause();
    }

    private void afficherEtatConnexion(boolean connecte) {
        tvConnexion.setText(connecte ? R.string.connexion_ok : R.string.connexion_absente);
        tvConnexion.setTextColor(ContextCompat.getColor(this, connecte ? R.color.vert_revenu : R.color.rouge_depense));
        btnTaux.setEnabled(connecte && pbTaux.getVisibility() != View.VISIBLE);
    }

    // ------------------------------------------------------------ profil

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
        if (db.emailExiste(email, userId)) {
            etEmail.setError(getString(R.string.erreur_email_existe));
            return;
        }
        db.modifierProfil(userId, nom, email);
        db.modifierParametres(familleId, spDevise.getSelectedItem().toString(), cbAlertes.isChecked());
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
                    } else {
                        db.modifierMotDePasse(userId, mdp);
                        afficherToast(R.string.mdp_modifie);
                    }
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    // ------------------------------------------------------------ API REST : taux de change

    /**
     * L'appel réseau est exécuté dans un thread secondaire (interdit sur le thread principal).
     * La ProgressBar est affichée pendant le traitement ; le résultat est affiché avec runOnUiThread().
     */
    private void chargerTauxDeChange() {
        if (!Outils.estConnecte(this)) {
            tvTaux.setText(R.string.erreur_pas_connexion);
            return;
        }
        final String base = db.getDevise(familleId);
        final String[] devises = getResources().getStringArray(R.array.array_devises);

        pbTaux.setVisibility(View.VISIBLE);
        btnTaux.setEnabled(false);
        tvTaux.setText(R.string.taux_chargement);

        new Thread(new Runnable() {
            @Override
            public void run() {
                String resultat;
                try {
                    String json = ApiTauxDeChange.telechargerJson(base);       // appel GET
                    Map<String, Double> taux = ApiTauxDeChange.lireTaux(json, devises);  // JSON
                    StringBuilder sb = new StringBuilder();
                    for (Map.Entry<String, Double> e : taux.entrySet()) {
                        if (e.getKey().equals(base)) continue;
                        sb.append(String.format(Locale.US, "1 %s = %.4f %s%n", base, e.getValue(), e.getKey()));
                    }
                    resultat = sb.toString().trim();
                } catch (java.io.IOException e) {
                    resultat = getString(R.string.erreur_reseau);         // pas de réseau, délai dépassé...
                } catch (org.json.JSONException e) {
                    resultat = getString(R.string.erreur_json);           // réponse mal formée
                }

                final String texte = resultat;
                // Retour sur le thread principal pour modifier l'interface
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        pbTaux.setVisibility(View.GONE);
                        btnTaux.setEnabled(Outils.estConnecte(SettingsActivity.this));
                        tvTaux.setText(texte);
                    }
                });
            }
        }).start();
    }
}
