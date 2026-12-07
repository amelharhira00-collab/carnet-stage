package tn.isim.carnetstage.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import java.util.List;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.databinding.ActivityStatistiquesBinding;
import tn.isim.carnetstage.util.Calculs;
import tn.isim.carnetstage.util.Statuts;
import tn.isim.carnetstage.viewmodel.StatistiquesViewModel;

public class StatistiquesActivity extends AppCompatActivity {

    private ActivityStatistiquesBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatistiquesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        StatistiquesViewModel viewModel =
                new ViewModelProvider(this).get(StatistiquesViewModel.class);
        // les chiffres se mettent à jour tout seuls quand la base change
        viewModel.candidatures.observe(this, this::afficher);
    }

    private void afficher(List<Candidature> liste) {
        int total = liste.size();
        int reponses = Calculs.nombreReponses(liste);
        int taux = Calculs.tauxReponse(liste); // 0 si la liste est vide

        binding.txtTaux.setText(getString(R.string.pourcentage, taux));
        binding.progressTaux.setProgress(taux);
        binding.txtTauxDetail.setText(total == 0
                ? getString(R.string.stats_vide)
                : getString(R.string.stats_detail, reponses, total));

        // une ligne par statut : "Entretien : 2"
        String[] libelles = Statuts.libelles(this);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Statuts.CODES.length; i++) {
            if (i > 0) sb.append('\n');
            sb.append(libelles[i]).append(" : ")
                    .append(Calculs.compter(liste, Statuts.CODES[i]));
        }
        binding.txtRepartition.setText(sb.toString());
    }
}