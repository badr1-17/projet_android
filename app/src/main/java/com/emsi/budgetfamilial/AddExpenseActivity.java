/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : AddExpenseActivity.java
 * Description : F3 - Ajout et modification d'une dépense (DatePickerDialog, TimePickerDialog)
 * Responsable(s) :
 * - Haddouch Charaf Eddine
 * - Karroum Ayoub
 * - Majdane Badr
 * - Faik El Mehdi
 */

package com.emsi.budgetfamilial;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.util.NotificationHelper;
import com.emsi.budgetfamilial.util.Outils;

public class AddExpenseActivity extends BaseActivity {

    private EditText etMontant;
    private EditText etNote;
    private Spinner spCategorie;
    private Spinner spMembre;
    private Button btnDate;
    private Button btnHeure;
    private RadioGroup rgPaiement;
    private CheckBox cbRecurrente;

    private int transactionId = -1;   // -1 = mode ajout, sinon mode modification

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        transactionId = getIntent().getIntExtra(Constantes.EXTRA_TRANSACTION_ID, -1);
        configurerToolbar(transactionId == -1 ? R.string.titre_ajout_depense : R.string.titre_modif_depense, true);

        etMontant = findViewById(R.id.etMontant);
        etNote = findViewById(R.id.etNote);
        spCategorie = findViewById(R.id.spCategorie);
        spMembre = findViewById(R.id.spMembre);
        btnDate = findViewById(R.id.btnDate);
        btnHeure = findViewById(R.id.btnHeure);
        rgPaiement = findViewById(R.id.rgPaiement);
        cbRecurrente = findViewById(R.id.cbRecurrente);

        ArrayAdapter<String> adapterCategories = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Constantes.CATEGORIES);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategorie.setAdapter(adapterCategories);

        ArrayAdapter<String> adapterMembres = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, db.getNomsMembres(familleId));
        adapterMembres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMembre.setAdapter(adapterMembres);

        btnDate.setText(Outils.dateDuJour());
        btnHeure.setText(heureActuelle());

        if (transactionId != -1) {
            remplirFormulaire();
        }

        btnDate.setOnClickListener(v -> choisirDate(btnDate));
        btnHeure.setOnClickListener(v -> choisirHeure(btnHeure));
        findViewById(R.id.btnAnnuler).setOnClickListener(v -> finish());
        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer());
    }

    /** Mode modification : pré-remplit le formulaire avec la transaction reçue. */
    private void remplirFormulaire() {
        Transaction t = db.getTransaction(transactionId);
        if (t == null) {
            finish();
            return;
        }
        etMontant.setText(String.valueOf(t.getMontant()));
        etNote.setText(t.getNote());
        selectionner(spCategorie, t.getCategorie());
        selectionner(spMembre, t.getMembre());
        btnDate.setText(t.getDate());
        if (!t.getHeure().isEmpty()) btnHeure.setText(t.getHeure());
        cbRecurrente.setChecked(t.isRecurrente());
        for (int i = 0; i < rgPaiement.getChildCount(); i++) {
            RadioButton rb = (RadioButton) rgPaiement.getChildAt(i);
            if (rb.getText().toString().equals(t.getModePaiement())) {
                rb.setChecked(true);
            }
        }
    }

    private void enregistrer() {
        double montant = lireMontant(etMontant);
        if (montant < 0) return;

        String categorie = spCategorie.getSelectedItem().toString();
        String membre = spMembre.getSelectedItem().toString();
        String date = btnDate.getText().toString();
        String note = etNote.getText().toString().trim();
        int idRadio = rgPaiement.getCheckedRadioButtonId();
        String mode = idRadio == -1 ? "" : ((RadioButton) findViewById(idRadio)).getText().toString();

        if (transactionId == -1) {
            Transaction t = new Transaction(0, Transaction.DEPENSE, montant, categorie, date, membre, note);
            t.setFamilleId(familleId);
            t.setHeure(btnHeure.getText().toString());
            t.setModePaiement(mode);
            t.setRecurrente(cbRecurrente.isChecked());
            if (db.ajouterTransaction(t) == -1) {
                afficherToast(R.string.erreur_enregistrement);
                return;
            }
            afficherToast(R.string.depense_enregistree);
            verifierBudget(categorie, date);
            retournerAuDashboard();
        } else {
            Transaction t = db.getTransaction(transactionId);
            if (t == null) {
                finish();
                return;
            }
            t.setMontant(montant);
            t.setCategorie(categorie);
            t.setMembre(membre);
            t.setDate(date);
            t.setNote(note);
            t.setHeure(btnHeure.getText().toString());
            t.setModePaiement(mode);
            t.setRecurrente(cbRecurrente.isChecked());
            db.modifierTransaction(t);
            afficherToast(R.string.depense_modifiee);
            verifierBudget(categorie, date);
            setResult(RESULT_OK);
            finish();   // retour à l'historique, qui se rafraîchit dans onResume()
        }
    }

    /** Notification si le budget du mois (global ou de la catégorie) est dépassé. */
    private void verifierBudget(String categorie, String date) {
        if (!db.isAlertesActives(familleId)) return;
        String mois = date.substring(3);   // jj/MM/aaaa -> MM/aaaa
        String message = null;
        if (db.depensesCategorie(familleId, categorie, mois) > db.getBudgetCategorie(familleId, categorie)
                && db.getBudgetCategorie(familleId, categorie) > 0) {
            message = getString(R.string.notif_categorie, categorie, mois);
        } else if (db.total(familleId, Transaction.DEPENSE, mois) > db.getBudgetGlobal(familleId)
                && db.getBudgetGlobal(familleId) > 0) {
            message = getString(R.string.notif_global, mois);
        }
        if (message != null) {
            Intent ouvrir = creerIntent(BudgetActivity.class);
            ouvrir.putExtra(Constantes.EXTRA_MOIS, mois);
            NotificationHelper.notifierDepassement(this, message, ouvrir);
        }
    }
}
