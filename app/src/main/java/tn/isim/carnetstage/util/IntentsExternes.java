package tn.isim.carnetstage.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import tn.isim.carnetstage.R;

// Intents implicites : appel, e-mail, navigateur.
// Si aucune application ne peut répondre, on affiche un message au lieu de planter.
public final class IntentsExternes {

    private IntentsExternes() { }

    public static void appeler(Context ctx, String numero) {
        if (estVide(numero)) return;
        // ACTION_DIAL ouvre le clavier téléphonique (aucune permission nécessaire)
        lancer(ctx, new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", numero.trim(), null)));
    }

    public static void envoyerEmail(Context ctx, String adresse, String sujet) {
        if (estVide(adresse)) return;
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", adresse.trim(), null));
        i.putExtra(Intent.EXTRA_SUBJECT, sujet);
        lancer(ctx, i);
    }

    public static void ouvrirSite(Context ctx, String url) {
        if (estVide(url)) return;
        String u = url.trim();
        if (!u.startsWith("http://") && !u.startsWith("https://")) {
            u = "https://" + u;
        }
        lancer(ctx, new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
    }

    private static void lancer(Context ctx, Intent intent) {
        try {
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // application absente : message clair, pas de plantage
            Toast.makeText(ctx, R.string.erreur_aucune_app, Toast.LENGTH_LONG).show();
        }
    }

    private static boolean estVide(String s) {
        return s == null || s.trim().isEmpty();
    }
}