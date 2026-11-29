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

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.emsi.budgetfamilial.data.DataStore;
import com.emsi.budgetfamilial.model.Transaction;

public class AddExpenseActivity extends BaseActivity {

    private final DataStore store = DataStore.getInstance();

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
                android.R.layout.simple_spinner_item, DataStore.CATEGORIES);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategorie.setAdapter(adapterCategories);

        ArrayAdapter<String> adapterMembres = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, store.getNomsMembres());
        adapterMembres.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMembre.setAdapter(adapterMembres);

        btnDate.setText(dateDuJour());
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
        Transaction t = store.getTransaction(transactionId);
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
            t.setHeure(btnHeure.getText().toString());
            t.setModePaiement(mode);
            t.setRecurrente(cbRecurrente.isChecked());
            store.ajouter(t);
            afficherToast(R.string.depense_enregistree);
            retournerAuDashboard();
        } else {
            Transaction t = store.getTransaction(transactionId);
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
            store.modifier(t);
            afficherToast(R.string.depense_modifiee);
            setResult(RESULT_OK);
            finish();   // retour à l'historique, qui se rafraîchit dans onResume()
        }
    }
}
