package tn.isim.carnetstage.util;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

// Réglages mémorisés avec SharedPreferences (écriture avec apply())
public final class Reglages {
    private static final String FICHIER = "reglages";
    private static final String CLE_SOMBRE = "theme_sombre";
    private static final String CLE_TRI = "tri_entreprises";

    public static final String TRI_NOM = "nom";
    public static final String TRI_VILLE = "ville";

    private Reglages() { }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public static boolean estThemeSombre(Context c) {
        return prefs(c).getBoolean(CLE_SOMBRE, false);
    }

    public static void setThemeSombre(Context c, boolean sombre) {
        prefs(c).edit().putBoolean(CLE_SOMBRE, sombre).apply();
        appliquerTheme(c);
    }

    public static String getTri(Context c) {
        return prefs(c).getString(CLE_TRI, TRI_NOM);
    }

    public static void setTri(Context c, String tri) {
        prefs(c).edit().putString(CLE_TRI, tri).apply();
    }

    // à appeler au démarrage de l'application et à chaque changement
    public static void appliquerTheme(Context c) {
        AppCompatDelegate.setDefaultNightMode(estThemeSombre(c)
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }
}