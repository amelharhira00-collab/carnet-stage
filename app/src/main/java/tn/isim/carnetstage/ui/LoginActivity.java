package tn.isim.carnetstage.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import tn.isim.carnetstage.R;
import tn.isim.carnetstage.databinding.ActivityLoginBinding;
import tn.isim.carnetstage.databinding.DialogPinBinding;
import tn.isim.carnetstage.util.Session;

public class LoginActivity extends AppCompatActivity {

    private static final String CLE_PIN_OUVERT = "pin_ouvert";
    private static final String CLE_PIN_TEXTE = "pin_texte";

    private ActivityLoginBinding binding;
    private AlertDialog dialogPin;
    private DialogPinBinding pinBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnClient.setOnClickListener(v -> {
            String nom = texte(binding.editNomClient);
            if (nom.isEmpty()) {
                binding.layoutNomClient.setError(getString(R.string.erreur_nom_client));
                return;
            }
            Session.connecterClient(this, nom);
            ouvrirAccueil();
        });

        binding.btnAdmin.setOnClickListener(v -> afficherDialogPin(""));

        // après une rotation : on rouvre le dialog du PIN avec le code déjà saisi
        if (savedInstanceState != null && savedInstanceState.getBoolean(CLE_PIN_OUVERT)) {
            afficherDialogPin(savedInstanceState.getString(CLE_PIN_TEXTE, ""));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        if (dialogPin != null && dialogPin.isShowing()) {
            out.putBoolean(CLE_PIN_OUVERT, true);
            out.putString(CLE_PIN_TEXTE, texte(pinBinding.editPin));
        }
    }

    @Override
    protected void onDestroy() {
        if (dialogPin != null) dialogPin.dismiss();
        super.onDestroy();
    }

    private void afficherDialogPin(String texteInitial) {
        DialogPinBinding d = DialogPinBinding.inflate(getLayoutInflater());
        d.editPin.setText(texteInitial);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.titre_pin)
                .setView(d.getRoot())
                .setPositiveButton(R.string.bouton_valider, null)
                .setNegativeButton(R.string.action_annuler, null)
                .create();

        // le dialog reste ouvert si le code est faux
        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    if (Session.pinCorrect(this, texte(d.editPin))) {
                        Session.connecterAdmin(this);
                        dialog.dismiss();
                        ouvrirAccueil();
                    } else {
                        d.layoutPin.setError(getString(R.string.erreur_pin));
                    }
                }));

        dialogPin = dialog;
        pinBinding = d;
        dialog.show();
    }

    private void ouvrirAccueil() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private String texte(EditText champ) {
        return champ.getText() == null ? "" : champ.getText().toString().trim();
    }
}