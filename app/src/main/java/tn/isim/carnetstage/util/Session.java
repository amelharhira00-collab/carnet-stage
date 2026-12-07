package tn.isim.carnetstage.util;

import android.content.Context;
import android.content.SharedPreferences;

// Gère le rôle (admin / client) avec SharedPreferences
public final class Session {
    private static final String FICHIER = "session";
    private static final String CLE_ROLE = "role";
    private static final String CLE_NOM = "nom_client";
    private static final String CLE_PIN = "pin_admin";
    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_CLIENT = "CLIENT";
    private static final String PIN_DEFAUT = "1234"; // à changer

    private Session() { }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public static void connecterAdmin(Context c) {
        prefs(c).edit().putString(CLE_ROLE, ROLE_ADMIN).apply();
    }

    public static void connecterClient(Context c, String nom) {
        prefs(c).edit().putString(CLE_ROLE, ROLE_CLIENT).putString(CLE_NOM, nom).apply();
    }

    public static void deconnecter(Context c) {
        prefs(c).edit().remove(CLE_ROLE).apply();
    }

    public static boolean estConnecte(Context c) {
        return !prefs(c).getString(CLE_ROLE, "").isEmpty();
    }

    public static boolean estAdmin(Context c) {
        return ROLE_ADMIN.equals(prefs(c).getString(CLE_ROLE, ""));
    }

    public static String nomClient(Context c) {
        return prefs(c).getString(CLE_NOM, "");
    }

    public static boolean pinCorrect(Context c, String saisi) {
        return prefs(c).getString(CLE_PIN, PIN_DEFAUT).equals(saisi);
    }
}