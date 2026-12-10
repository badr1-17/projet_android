/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : FamilyMembersActivity.java
 * Description : F7 - Gestion des membres de la famille (SQLite + SimpleCursorAdapter, PopupMenu, AlertDialog)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

public class FamilyMembersActivity extends BaseActivity {

    private EditText etNomMembre;
    private RadioGroup rgRole;
    private Button btnAjouter;
    private Button btnActions;
    private TextView tvDetails;
    private ListView lvMembres;
    private SimpleCursorAdapter adapter;

    // Membre sélectionné dans la liste (-1 = aucun)
    private long idSelection = -1;
    private String nomSelection;
    private String roleSelection;
    private boolean modeModification = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_members);
        configurerToolbar(R.string.titre_membres, true);

        etNomMembre = findViewById(R.id.etNomMembre);
        rgRole = findViewById(R.id.rgRole);
        btnAjouter = findViewById(R.id.btnAjouterMembre);
        btnActions = findViewById(R.id.btnActions);
        tvDetails = findViewById(R.id.tvDetailsMembre);
        lvMembres = findViewById(R.id.lvMembres);

        // SimpleCursorAdapter : colonnes du Cursor (from) -> TextView de la ligne (to)
        String[] from = {"nom", "role"};
        int[] to = {android.R.id.text1, android.R.id.text2};
        adapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_activated_2,
                db.afficherMembres(familleId), from, to, 0);
        lvMembres.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        lvMembres.setAdapter(adapter);

        // Le paramètre id du clic correspond à la colonne _id du Cursor
        lvMembres.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            idSelection = id;
            nomSelection = c.getString(c.getColumnIndexOrThrow("nom"));
            roleSelection = c.getString(c.getColumnIndexOrThrow("role"));
            btnActions.setEnabled(true);
            afficherDetails();
        });

        btnAjouter.setOnClickListener(v -> validerFormulaire());
        btnActions.setOnClickListener(v -> afficherMenuActions());
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);   // ferme le Cursor
        super.onDestroy();                                // ferme la base (BaseActivity)
    }

    private void afficherDetails() {
        if (idSelection == -1) {
            tvDetails.setText(R.string.aucun_membre_selectionne);
            return;
        }
        double total = db.depensesMembre(familleId, nomSelection);
        int nombre = db.nombreDepensesMembre(familleId, nomSelection);
        tvDetails.setText(getString(R.string.membre_selectionne, nomSelection, nombre, formater(total)));
    }

    private void validerFormulaire() {
        String nom = etNomMembre.getText().toString().trim();
        if (nom.isEmpty()) {
            etNomMembre.setError(getString(R.string.erreur_champ_requis));
            return;
        }
        RadioButton rb = findViewById(rgRole.getCheckedRadioButtonId());
        String role = rb != null ? rb.getText().toString() : getString(R.string.role_parent);

        if (modeModification && idSelection != -1) {
            db.modifierMembre(familleId, idSelection, nomSelection, nom, role);
            afficherToast(R.string.membre_modifie);
        } else {
            if (db.ajouterMembre(familleId, nom, role) == -1) {
                afficherToast(R.string.erreur_enregistrement);
                return;
            }
            afficherToast(R.string.membre_ajoute);
        }
        reinitialiserFormulaire();
        actualiserListe();
    }

    private void reinitialiserFormulaire() {
        modeModification = false;
        etNomMembre.setText("");
        rgRole.check(R.id.rbParent);
        btnAjouter.setText(R.string.btn_ajouter);
    }

    /** Après INSERT, UPDATE ou DELETE : nouveau SELECT puis remplacement du Cursor. */
    private void actualiserListe() {
        adapter.changeCursor(db.afficherMembres(familleId));
        lvMembres.clearChoices();
        idSelection = -1;
        btnActions.setEnabled(false);
        afficherDetails();
    }

    /** PopupMenu associé au bouton "Actions" (modifier / supprimer le membre sélectionné). */
    private void afficherMenuActions() {
        if (idSelection == -1) return;
        PopupMenu popup = new PopupMenu(this, btnActions);
        popup.getMenuInflater().inflate(R.menu.menu_membre_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_membre_modifier) {
                modeModification = true;
                etNomMembre.setText(nomSelection);
                rgRole.check(getString(R.string.role_enfant).equals(roleSelection) ? R.id.rbEnfant : R.id.rbParent);
                btnAjouter.setText(R.string.btn_mettre_a_jour);
            } else if (id == R.id.popup_membre_supprimer) {
                confirmerSuppression();
            }
            return true;
        });
        popup.show();
    }

    /** AlertDialog de confirmation avant la suppression. */
    private void confirmerSuppression() {
        final long cible = idSelection;
        if (cible == -1) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_suppr_titre_membre)
                .setMessage(R.string.dialog_suppr_membre_msg)
                .setPositiveButton(R.string.action_supprimer, (dialog, which) -> {
                    db.supprimerMembre(cible);
                    afficherToast(R.string.membre_supprime);
                    reinitialiserFormulaire();
                    actualiserListe();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }
}
