package tn.isim.carnetstage.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.lifecycle.ViewModelProvider;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.databinding.ActivityCandidatureDetailBinding;
import tn.isim.carnetstage.util.Session;
import tn.isim.carnetstage.util.Statuts;
import tn.isim.carnetstage.viewmodel.CandidatureViewModel;

public class CandidatureDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CANDIDATURE = "candidature";
    private static final String CLE_STATUT = "statut";
    private static final String CLE_DATE = "date_entretien";

    private ActivityCandidatureDetailBinding binding;
    private CandidatureViewModel viewModel;
    private Candidature candidature;
    private String statut;
    private long dateEntretien;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCandidatureDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // lecture de l'extra ; s'il est absent, on ferme l'écran (pas de plantage)
        candidature = IntentCompat.getSerializableExtra(
                getIntent(), EXTRA_CANDIDATURE, Candidature.class);
        if (candidature == null) {
            finish();
            return;
        }
        viewModel = new ViewModelProvider(this).get(CandidatureViewModel.class);

        binding.txtPoste.setText(candidature.poste);
        binding.txtDateEnvoi.setText(getString(R.string.label_envoye_le,
                DateFormat.getDateInstance().format(new Date(candidature.dateEnvoi))));
        boolean aNotes = candidature.notes != null && !candidature.notes.isEmpty();
        binding.txtNotes.setText(aNotes ? candidature.notes : getString(R.string.aucune_note));

        if (savedInstanceState != null) {
            // rotation : on garde le statut et la date choisis (le texte se restaure seul)
            statut = savedInstanceState.getString(CLE_STATUT);
            dateEntretien = savedInstanceState.getLong(CLE_DATE);
        } else {
            statut = candidature.statut;
            dateEntretien = candidature.dateEntretien;
            binding.editReponse.setText(candidature.reponse);
        }
        rafraichir();
        appliquerRole();

        binding.btnStatut.setOnClickListener(v -> choisirStatut());
        binding.btnDateEntretien.setOnClickListener(v -> choisirDate());
        binding.btnEnregistrer.setOnClickListener(v -> enregistrer());
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(CLE_STATUT, statut);
        out.putLong(CLE_DATE, dateEntretien);
    }

    // le client voit la réponse en lecture seule ; seul l'admin peut répondre
    private void appliquerRole() {
        if (Session.estAdmin(this)) return;
        binding.layoutReponse.setVisibility(View.GONE);
        binding.btnStatut.setVisibility(View.GONE);
        binding.btnDateEntretien.setVisibility(View.GONE);
        binding.btnEnregistrer.setVisibility(View.GONE);

        boolean aReponse = candidature.reponse != null && !candidature.reponse.isEmpty();
        String texte = aReponse ? candidature.reponse : getString(R.string.pas_de_reponse);
        if (candidature.dateEntretien != 0) {
            texte += "\n" + getString(R.string.label_entretien_le,
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(new Date(candidature.dateEntretien)));
        }
        binding.txtReponseLue.setText(texte);
        binding.txtReponseLue.setVisibility(View.VISIBLE);
    }

    private void rafraichir() {
        binding.txtStatut.setText(Statuts.libelle(this, statut));
        binding.txtStatut.setTextColor(Statuts.couleur(this, statut));
        binding.btnStatut.setText(getString(R.string.label_statut, Statuts.libelle(this, statut)));

        // la date n'est demandée que pour un entretien
        boolean entretien = Statuts.ENTRETIEN.equals(statut);
        binding.btnDateEntretien.setVisibility(entretien ? View.VISIBLE : View.GONE);
        binding.btnDateEntretien.setText(dateEntretien == 0
                ? getString(R.string.choisir_date)
                : getString(R.string.label_entretien_le, DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(dateEntretien))));
    }

    private void choisirStatut() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_statut)
                .setItems(Statuts.libelles(this), (dialog, which) -> {
                    statut = Statuts.CODES[which];
                    rafraichir();
                }).show();
    }

    // date puis heure de l'entretien
    private void choisirDate() {
        Calendar cal = Calendar.getInstance();
        if (dateEntretien != 0) cal.setTimeInMillis(dateEntretien);
        new DatePickerDialog(this, (vue, annee, mois, jour) ->
                new TimePickerDialog(this, (vue2, heure, minute) -> {
                    Calendar choix = Calendar.getInstance();
                    choix.set(annee, mois, jour, heure, minute, 0);
                    dateEntretien = choix.getTimeInMillis();
                    rafraichir();
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show(),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void enregistrer() {
        // règle : un entretien doit avoir une date
        if (Statuts.ENTRETIEN.equals(statut) && dateEntretien == 0) {
            Toast.makeText(this, R.string.erreur_date_entretien, Toast.LENGTH_LONG).show();
            return;
        }
        Candidature c = candidature.copie();
        c.statut = statut;
        c.dateEntretien = Statuts.ENTRETIEN.equals(statut) ? dateEntretien : 0;
        c.reponse = binding.editReponse.getText() == null
                ? "" : binding.editReponse.getText().toString().trim();
        viewModel.modifier(c);
        Toast.makeText(this, R.string.reponse_enregistree, Toast.LENGTH_SHORT).show();
        finish();
    }
}