/*
 * Projet : Application mobile de gestion des dépenses et du budget familial
 * Fichier : AddIncomeActivity.java
 * Description : F4 - Ajout et modification d'un revenu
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
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.emsi.budgetfamilial.model.Transaction;
import com.emsi.budgetfamilial.util.Outils;

public class AddIncomeActivity extends BaseActivity {

    private EditText etMontant;
    private EditText etNote;
    private Spinner spMembre;
    private Button btnDate;
    private RadioGroup rgSource;

    private int transactionId = -1;   // -1 = mode ajout, sinon mode modification

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_income);

        transactionId = getIntent().getIntExtra(Constantes.EXTRA_TRANSACTION_ID, -1);
        configurerToolbar(transactionId == -1 ? R.string.titre_ajout_revenu : R.string.titre_modif_revenu, true);

        etMontant = findViewById(R.id.etMontant);
        etNote = findViewById(R.id.etNote);
        spMembre = findViewById(R.id.spMembre);
        btnDate = findViewById(R.id.btnDate);
        rgSource = findViewById(R.id.rgSource);

        ArrayAdapter<String> adapterMembres = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, db.getNomsMembres(familleId));
        adapterMembres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMembre.setAdapter(adapterMembres);

        btnDate.setText(Outils.dateDuJour());

        if (transactionId != -1) {
            remplirFormulaire();
        }

        btnDate.setOnClickListener(v -> choisirDate(btnDate));
        findViewById(R.id.btnAnnuler).setOnClickListener(v -> finish());
        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer());
    }

    private void remplirFormulaire() {
        Transaction t = db.getTransaction(transactionId);
        if (t == null) {
            finish();
            return;
        }
        etMontant.setText(String.valueOf(t.getMontant()));
        etNote.setText(t.getNote());
        selectionner(spMembre, t.getMembre());
        btnDate.setText(t.getDate());
        for (int i = 0; i < rgSource.getChildCount(); i++) {
            RadioButton rb = (RadioButton) rgSource.getChildAt(i);
            if (rb.getText().toString().equals(t.getCategorie())) {
                rb.setChecked(true);
            }
        }
    }

    private void enregistrer() {
        double montant = lireMontant(etMontant);
        if (montant < 0) return;

        int idRadio = rgSource.getCheckedRadioButtonId();
        String source = idRadio == -1 ? Constantes.SOURCES[2]
                : ((RadioButton) findViewById(idRadio)).getText().toString();
        String membre = spMembre.getSelectedItem().toString();
        String date = btnDate.getText().toString();
        String note = etNote.getText().toString().trim();

        if (transactionId == -1) {
            Transaction t = new Transaction(0, Transaction.REVENU, montant, source, date, membre, note);
            t.setFamilleId(familleId);
            if (db.ajouterTransaction(t) == -1) {
                afficherToast(R.string.erreur_enregistrement);
                return;
            }
            afficherToast(R.string.revenu_enregistre);
            retournerAuDashboard();
        } else {
            Transaction t = db.getTransaction(transactionId);
            if (t == null) {
                finish();
                return;
            }
            t.setMontant(montant);
            t.setCategorie(source);
            t.setMembre(membre);
            t.setDate(date);
            t.setNote(note);
            db.modifierTransaction(t);
            afficherToast(R.string.revenu_modifie);
            setResult(RESULT_OK);
            finish();
        }
    }
}
