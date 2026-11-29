/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : FamilyMembersActivity.java
 * Description : F7 - Gestion des membres de la famille (ListView, sélection, PopupMenu, AlertDialog)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Membre;

import java.util.ArrayList;

public class FamilyMembersActivity extends BaseActivity {

    private final DataStore store = DataStore.getInstance();

    private EditText etNomMembre;
    private RadioGroup rgRole;
    private Button btnAjouter;
    private Button btnActions;
    private TextView tvDetails;
    private ListView lvMembres;
    private ArrayAdapter<Membre> adapter;

    private Membre selection = null;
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

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice,
                new ArrayList<>(store.getMembres()));
        lvMembres.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        lvMembres.setAdapter(adapter);

        // Sélection d'un élément -> affichage de ses informations
        lvMembres.setOnItemClickListener((parent, view, position, id) -> {
            selection = adapter.getItem(position);
            btnActions.setEnabled(selection != null);
            afficherDetails();
        });

        btnAjouter.setOnClickListener(v -> validerFormulaire());
        btnActions.setOnClickListener(v -> afficherMenuActions());
    }

    private void afficherDetails() {
        if (selection == null) {
            tvDetails.setText(R.string.aucun_membre_selectionne);
            return;
        }
        double total = store.depensesMembre(selection.getNom());
        int nombre = store.nombreDepensesMembre(selection.getNom());
        tvDetails.setText(getString(R.string.membre_selectionne,
                selection.getNom(), nombre, store.formater(total)));
    }

    private void validerFormulaire() {
        String nom = etNomMembre.getText().toString().trim();
        if (nom.isEmpty()) {
            etNomMembre.setError(getString(R.string.erreur_champ_requis));
            return;
        }
        int idRadio = rgRole.getCheckedRadioButtonId();
        String role = ((RadioButton) findViewById(idRadio)).getText().toString();

        if (modeModification && selection != null) {
            store.modifierMembre(selection.getId(), nom, role);
            afficherToast(R.string.membre_modifie);
        } else {
            store.ajouterMembre(nom, role);
            afficherToast(R.string.membre_ajoute);
        }
        reinitialiserFormulaire();
        rafraichirListe();
    }

    private void reinitialiserFormulaire() {
        modeModification = false;
        etNomMembre.setText("");
        rgRole.check(R.id.rbParent);
        btnAjouter.setText(R.string.btn_ajouter);
    }

    /** Actualise l'affichage après toute modification des données. */
    private void rafraichirListe() {
        adapter.clear();
        adapter.addAll(store.getMembres());
        adapter.notifyDataSetChanged();
        lvMembres.clearChoices();
        selection = null;
        btnActions.setEnabled(false);
        afficherDetails();
    }

    /** PopupMenu associé au bouton "Actions" (modifier / supprimer le membre sélectionné). */
    private void afficherMenuActions() {
        if (selection == null) return;
        PopupMenu popup = new PopupMenu(this, btnActions);
        popup.getMenuInflater().inflate(R.menu.menu_membre_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_membre_modifier) {
                modeModification = true;
                etNomMembre.setText(selection.getNom());
                rgRole.check("Enfant".equals(selection.getRole()) ? R.id.rbEnfant : R.id.rbParent);
                btnAjouter.setText(R.string.btn_mettre_a_jour);
            } else if (id == R.id.popup_membre_supprimer) {
                confirmerSuppression();
            }
            return true;
        });
        popup.show();
    }

    private void confirmerSuppression() {
        final Membre cible = selection;
        if (cible == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_suppr_titre)
                .setMessage(R.string.dialog_suppr_membre_msg)
                .setPositiveButton(R.string.action_supprimer, (dialog, which) -> {
                    store.supprimerMembre(cible.getId());
                    afficherToast(R.string.membre_supprime);
                    reinitialiserFormulaire();
                    rafraichirListe();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }
}
