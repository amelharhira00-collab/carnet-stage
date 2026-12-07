package tn.isim.carnetstage.util;

import android.content.Context;
import androidx.core.content.ContextCompat;
import tn.isim.carnetstage.R;

public final class Statuts {
    public static final String ENVOYEE = "ENVOYEE";
    public static final String ENTRETIEN = "ENTRETIEN";
    public static final String ACCEPTEE = "ACCEPTEE";
    public static final String REFUSEE = "REFUSEE";
    public static final String[] CODES =
            {"ENVOYEE", "RELANCEE", "ENTRETIEN", "ACCEPTEE", "REFUSEE"};
    private static final int[] LIBELLES = {
            R.string.statut_envoyee, R.string.statut_relancee, R.string.statut_entretien,
            R.string.statut_acceptee, R.string.statut_refusee};
    private static final int[] COULEURS = {
            R.color.statut_envoyee, R.color.statut_relancee, R.color.statut_entretien,
            R.color.statut_acceptee, R.color.statut_refusee};

    private Statuts() { }

    public static String libelle(Context ctx, String code) {
        for (int i = 0; i < CODES.length; i++) {
            if (CODES[i].equals(code)) return ctx.getString(LIBELLES[i]);
        }
        return code == null ? "" : code;
    }

    public static int couleur(Context ctx, String code) {
        for (int i = 0; i < CODES.length; i++) {
            if (CODES[i].equals(code)) return ContextCompat.getColor(ctx, COULEURS[i]);
        }
        return ContextCompat.getColor(ctx, R.color.statut_envoyee);
    }

    public static String[] libelles(Context ctx) {
        String[] r = new String[CODES.length];
        for (int i = 0; i < CODES.length; i++) r[i] = ctx.getString(LIBELLES[i]);
        return r;
    }
}