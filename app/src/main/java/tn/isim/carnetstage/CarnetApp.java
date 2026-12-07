package tn.isim.carnetstage;

import android.app.Application;
import tn.isim.carnetstage.util.Reglages;

public class CarnetApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // le thème choisi est appliqué dès le lancement
        Reglages.appliquerTheme(this);
    }
}