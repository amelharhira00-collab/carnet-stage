package tn.isim.carnetstage.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.databinding.ActivityDetailEntrepriseBinding;
import tn.isim.carnetstage.databinding.DialogCandidatureBinding;
import tn.isim.carnetstage.util.IntentsExternes;
import tn.isim.carnetstage.util.Session;
import tn.isim.carnetstage.util.Statuts;
import tn.isim.carnetstage.viewmodel.CandidatureViewModel;

public class DetailEntrepriseActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "entreprise_id";
    public static final String EXTRA_NOM = "entreprise_nom";
    public static final String EXTRA_TEL = "entreprise_tel";
    public static final String EXTRA_EMAIL = "entreprise_email";
    public static final String EXTRA_SITE = "entreprise_site";

    // clés pour garder le dialog d'ajout ouvert après une rotation
    private static final String CLE_DIALOG = "dialog_ouvert";
    private static final String CLE_POSTE = "dialog_poste";
    private static final String CLE_NOTES = "dialog_notes";

    private ActivityDetailEntrepriseBinding binding;
    private CandidatureViewModel viewModel;
    private long entrepriseId;
    private AlertDialog dialogAjout;
    private DialogCandidatureBinding dialogBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailEntrepriseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        entrepriseId = getIntent().getLongExtra(EXTRA_ID, -1);
        String nom = getIntent().getStringExtra(EXTRA_NOM);
        if (entrepriseId == -1) {
            finish();
            return;
        }
        binding.toolbar.setTitle(nom == null ? "" : nom);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        configurerContact(getIntent().getStringExtra(EXTRA_TEL),
                getIntent().getStringExtra(EXTRA_EMAIL),
                getIntent().getStringExtra(EXTRA_SITE));

        boolean admin = Session.estAdmin(this);

        viewModel = new ViewModelProvider(this).get(CandidatureViewModel.class);
        // le client ne voit que ses propres stages, l'admin voit tout
        viewModel.chargerPour(entrepriseId, admin ? "" : Session.nomClient(this));

        CandidatureAdapter adapter = new CandidatureAdapter(this::ouvrirDetail);
        adapter.setOnLongClickListener(this::confirmerSuppression);
        binding.recyclerCandidatures.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerCandidatures.setAdapter(adapter);

        viewModel.candidatures.observe(this, liste -> {
            adapter.submitList(liste);
            binding.txtVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // seul le client envoie un stage
        binding.fabAjouterCandidature.setVisibility(admin ? View.GONE : View.VISIBLE);
        binding.fabAjouterCandidature.setOnClickListener(v -> afficherDialogAjout("", ""));

        // après une rotation : on rouvre le dialog avec le texte déjà saisi
        if (savedInstanceState != null && savedInstanceState.getBoolean(CLE_DIALOG)) {
            afficherDialogAjout(savedInstanceState.getString(CLE_POSTE, ""),
                    savedInstanceState.getString(CLE_NOTES, ""));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        if (dialogAjout != null && dialogAjout.isShowing()) {
            out.putBoolean(CLE_DIALOG, true);
            out.putString(CLE_POSTE, texte(dialogBinding.editPoste));
            out.putString(CLE_NOTES, texte(dialogBinding.editNotes));
        }
    }

    @Override
    protected void onDestroy() {
        // évite la fuite de fenêtre quand l'écran est recréé
        if (dialogAjout != null) dialogAjout.dismiss();
        super.onDestroy();
    }

    // Intents implicites : appel, e-mail, site web (un bouton disparaît si le champ est vide)
    private void configurerContact(String tel, String email, String site) {
        boolean aTel = !vide(tel);
        boolean aEmail = !vide(email);
        boolean aSite = !vide(site);

        binding.btnAppeler.setVisibility(aTel ? View.VISIBLE : View.GONE);
        binding.btnEmail.setVisibility(aEmail ? View.VISIBLE : View.GONE);
        binding.btnSite.setVisibility(aSite ? View.VISIBLE : View.GONE);
        binding.layoutContact.setVisibility(aTel || aEmail || aSite ? View.VISIBLE : View.GONE);

        binding.btnAppeler.setOnClickListener(v -> IntentsExternes.appeler(this, tel));
        binding.btnEmail.setOnClickListener(v ->
                IntentsExternes.envoyerEmail(this, email, getString(R.string.sujet_email)));
        binding.btnSite.setOnClickListener(v -> IntentsExternes.ouvrirSite(this, site));
    }

    private boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void ouvrirDetail(Candidature c) {
        Intent i = new Intent(this, CandidatureDetailActivity.class);
        i.putExtra(CandidatureDetailActivity.EXTRA_CANDIDATURE, c);
        startActivity(i);
    }

    private void confirmerSuppression(Candidature c) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmer_titre)
                .setMessage(R.string.confirmer_suppr_candidature)
                .setPositiveButton(R.string.action_supprimer, (d, w) -> viewModel.supprimer(c))
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void afficherDialogAjout(String posteInitial, String notesInitial) {
        DialogCandidatureBinding d = DialogCandidatureBinding.inflate(getLayoutInflater());
        d.editPoste.setText(posteInitial);
        d.editNotes.setText(notesInitial);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.ajouter_candidature)
                .setView(d.getRoot())
                .setPositiveButton(R.string.bouton_enregistrer, null)
                .setNegativeButton(R.string.action_annuler, null)
                .create();

        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String poste = texte(d.editPoste);
                    if (poste.isEmpty()) {
                        d.layoutPoste.setError(getString(R.string.erreur_poste_vide));
                        return;
                    }
                    Candidature c = new Candidature();
                    c.entrepriseId = entrepriseId;
                    c.nomCandidat = Session.nomClient(this);
                    c.poste = poste;
                    c.notes = texte(d.editNotes);
                    c.dateEnvoi = System.currentTimeMillis();
                    c.statut = Statuts.ENVOYEE;
                    viewModel.ajouter(c);
                    dialog.dismiss();
                }));

        dialogAjout = dialog;
        dialogBinding = d;
        dialog.show();
    }

    private String texte(EditText champ) {
        return champ.getText() == null ? "" : champ.getText().toString().trim();
    }
}