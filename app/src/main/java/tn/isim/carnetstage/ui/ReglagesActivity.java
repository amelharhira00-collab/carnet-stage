package tn.isim.carnetstage.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.databinding.ActivityReglagesBinding;
import tn.isim.carnetstage.util.Reglages;

public class ReglagesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityReglagesBinding binding = ActivityReglagesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // état initial, AVANT de brancher les écouteurs (sinon ils se déclenchent tout de suite)
        binding.switchTheme.setChecked(Reglages.estThemeSombre(this));
        binding.radioTri.check(Reglages.TRI_VILLE.equals(Reglages.getTri(this))
                ? R.id.radioVille : R.id.radioNom);

        binding.switchTheme.setOnCheckedChangeListener((bouton, sombre) ->
                Reglages.setThemeSombre(this, sombre));
        binding.radioTri.setOnCheckedChangeListener((groupe, id) ->
                Reglages.setTri(this, id == R.id.radioVille
                        ? Reglages.TRI_VILLE : Reglages.TRI_NOM));
    }
}