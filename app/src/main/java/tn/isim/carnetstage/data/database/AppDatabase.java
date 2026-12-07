package tn.isim.carnetstage.data.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import tn.isim.carnetstage.data.dao.CandidatureDao;
import tn.isim.carnetstage.data.dao.EntrepriseDao;
import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.data.entity.Entreprise;

@Database(entities = {Entreprise.class, Candidature.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract EntrepriseDao entrepriseDao();
    public abstract CandidatureDao candidatureDao();

    private static volatile AppDatabase INSTANCE;

    // Singleton : une seule instance de la base pour toute l'application
    public static AppDatabase getInstance(Context ctx) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(ctx.getApplicationContext(),
                                    AppDatabase.class, "carnet_stage.db")
                            .fallbackToDestructiveMigration() // recrée la base si le schéma change
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}