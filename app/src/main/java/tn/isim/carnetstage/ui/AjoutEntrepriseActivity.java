package tn.isim.carnetstage.ui;

import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.data.entity.Entreprise;
import tn.isim.carnetstage.databinding.ActivityAjoutEntrepriseBinding;
import tn.isim.carnetstage.viewmodel.EntrepriseViewModel;

public class AjoutEntrepriseActivity extends AppCompatActivity {

    // extras utilisés uniquement en mode modification
    public static final String EXTRA_ID = "id";
    public static final String EXTRA_NOM = "nom";
    public static final String EXTRA_SECTEUR = "secteur";
    public static final String EXTRA_VILLE = "ville";
    public static final String EXTRA_TEL = "telephone";
    public static final String EXTRA_EMAIL = "email";
    public static final String EXTRA_SITE = "site";

    private ActivityAjoutEntrepriseBinding binding;
    private EntrepriseViewModel viewModel;
    private long idModif = -1; // -1 = ajout, sinon modification

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAjoutEntrepriseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // bouton retour ⬅️ de la barre du haut
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(EntrepriseViewModel.class);

        idModif = getIntent().getLongExtra(EXTRA_ID, -1);
        // pré-remplissage seulement la première fois (la rotation garde la saisie toute seule)
        if (idModif != -1 && savedInstanceState == null) {
            binding.editNom.setText(getIntent().getStringExtra(EXTRA_NOM));
            binding.editSecteur.setText(getIntent().getStringExtra(EXTRA_SECTEUR));
            binding.editVille.setText(getIntent().getStringExtra(EXTRA_VILLE));
            binding.editTelephone.setText(getIntent().getStringExtra(EXTRA_TEL));
            binding.editEmail.setText(getIntent().getStringExtra(EXTRA_EMAIL));
            binding.editSite.setText(getIntent().getStringExtra(EXTRA_SITE));
        }
        binding.btnEnregistrer.setOnClickListener(v -> enregistrer());
    }

    private void enregistrer() {
        String nom = texte(binding.editNom);
        if (nom.isEmpty()) {
            binding.layoutNom.setError(getString(R.string.erreur_nom_vide));
            return;
        }
        binding.layoutNom.setError(null);

        Entreprise e = new Entreprise();
        e.nom = nom;
        e.secteur = texte(binding.editSecteur);
        e.ville = texte(binding.editVille);
        e.telephone = texte(binding.editTelephone);
        e.email = texte(binding.editEmail);
        e.siteWeb = texte(binding.editSite);

        if (idModif != -1) {
            e.id = idModif;
            viewModel.modifier(e);
        } else {
            viewModel.ajouter(e);
        }
        finish();
    }

    // lit un champ en toute sécurité (jamais null, sans espaces autour)
    private String texte(EditText champ) {
        return champ.getText() == null ? "" : champ.getText().toString().trim();
    }
}