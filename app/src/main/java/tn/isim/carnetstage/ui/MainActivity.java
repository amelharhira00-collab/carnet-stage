package tn.isim.carnetstage.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.data.entity.Entreprise;
import tn.isim.carnetstage.databinding.ActivityMainBinding;
import tn.isim.carnetstage.util.Session;
import tn.isim.carnetstage.viewmodel.EntrepriseViewModel;
import tn.isim.carnetstage.util.Reglages;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private EntrepriseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(EntrepriseViewModel.class);
        boolean admin = Session.estAdmin(this);

        // rôle affiché + déconnexion
        binding.txtRole.setText(admin
                ? getString(R.string.role_admin)
                : getString(R.string.role_client, Session.nomClient(this)));
        binding.btnDeconnexion.setOnClickListener(v -> {
            Session.deconnecter(this);
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        binding.btnStats.setOnClickListener(v ->
                startActivity(new Intent(this, StatistiquesActivity.class)));
        binding.btnReglages.setOnClickListener(v ->
                startActivity(new Intent(this, ReglagesActivity.class)));
        // Intent explicite avec extras : ouvre l'écran détail de l'entreprise cliquée
        EntrepriseAdapter adapter = new EntrepriseAdapter(e -> {
            Intent intent = new Intent(this, DetailEntrepriseActivity.class);
            intent.putExtra(DetailEntrepriseActivity.EXTRA_ID, e.id);
            intent.putExtra(DetailEntrepriseActivity.EXTRA_NOM, e.nom);
            intent.putExtra(DetailEntrepriseActivity.EXTRA_TEL, e.telephone);
            intent.putExtra(DetailEntrepriseActivity.EXTRA_EMAIL, e.email);
            intent.putExtra(DetailEntrepriseActivity.EXTRA_SITE, e.siteWeb);
            startActivity(intent);
        });
        adapter.setAdmin(admin); // ✏️ et 🗑️ visibles seulement pour l'admin
        adapter.setOnEditClickListener(this::modifierEntreprise);
        adapter.setOnDeleteClickListener(this::confirmerSuppression);
        binding.recyclerEntreprises.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerEntreprises.setAdapter(adapter);

        viewModel.entreprises.observe(this, liste -> {
            adapter.submitList(liste);
            binding.txtVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.editRecherche.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                viewModel.rechercher(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        // seul l'admin peut ajouter une entreprise
        binding.fabAjouter.setVisibility(admin ? View.VISIBLE : View.GONE);
        binding.fabAjouter.setOnClickListener(v ->
                startActivity(new Intent(this, AjoutEntrepriseActivity.class)));
    }
    // au retour des réglages, le tri choisi est appliqué à la liste
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.definirTri(Reglages.getTri(this));
    }

    private void modifierEntreprise(Entreprise e) {
        Intent i = new Intent(this, AjoutEntrepriseActivity.class);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_ID, e.id);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_NOM, e.nom);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_SECTEUR, e.secteur);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_VILLE, e.ville);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_TEL, e.telephone);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_EMAIL, e.email);
        i.putExtra(AjoutEntrepriseActivity.EXTRA_SITE, e.siteWeb);
        startActivity(i);
    }

    private void confirmerSuppression(Entreprise e) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmer_titre)
                .setMessage(getString(R.string.confirmer_suppr_entreprise, e.nom))
                .setPositiveButton(R.string.action_supprimer, (d, w) -> viewModel.supprimer(e))
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }
}