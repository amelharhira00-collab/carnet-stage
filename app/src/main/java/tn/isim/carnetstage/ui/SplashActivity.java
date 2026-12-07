package tn.isim.carnetstage.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import tn.isim.carnetstage.databinding.ActivitySplashBinding;
import tn.isim.carnetstage.util.Session;

public class SplashActivity extends AppCompatActivity {

    private static final long DUREE_SPLASH_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // si déjà connecté : accueil, sinon : écran de connexion
            Class<?> cible = Session.estConnecte(this) ? MainActivity.class : LoginActivity.class;
            startActivity(new Intent(this, cible));
            finish(); // le splash ne doit pas rester dans la pile (bouton retour)
        }, DUREE_SPLASH_MS);
    }
}