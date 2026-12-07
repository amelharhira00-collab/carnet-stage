package tn.isim.carnetstage.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.carnetstage.data.dao.EntrepriseDao;
import tn.isim.carnetstage.data.database.AppDatabase;
import tn.isim.carnetstage.data.entity.Entreprise;
import tn.isim.carnetstage.util.Reglages;

public class EntrepriseViewModel extends AndroidViewModel {

    private final EntrepriseDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    // filtre = {texte recherché, tri choisi}
    private final MutableLiveData<String[]> filtre;
    public final LiveData<List<Entreprise>> entreprises;

    public EntrepriseViewModel(@NonNull Application app) {
        super(app);
        dao = AppDatabase.getInstance(app).entrepriseDao();
        filtre = new MutableLiveData<>(new String[]{"", Reglages.getTri(app)});
        // quand la recherche ou le tri change, la liste est recalculée automatiquement
        entreprises = Transformations.switchMap(filtre, f -> dao.rechercher(f[0], f[1]));
    }

    public void rechercher(String q) {
        String[] f = filtre.getValue();
        filtre.setValue(new String[]{q, f[1]});
    }

    public void definirTri(String tri) {
        String[] f = filtre.getValue();
        if (!f[1].equals(tri)) {
            filtre.setValue(new String[]{f[0], tri});
        }
    }

    // écritures hors du thread principal (exigence de l'énoncé)
    public void ajouter(Entreprise e)   { executor.execute(() -> dao.inserer(e)); }
    public void modifier(Entreprise e)  { executor.execute(() -> dao.modifier(e)); }
    public void supprimer(Entreprise e) { executor.execute(() -> dao.supprimer(e)); }
}