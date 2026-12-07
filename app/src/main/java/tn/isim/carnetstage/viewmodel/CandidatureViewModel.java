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

import tn.isim.carnetstage.data.dao.CandidatureDao;
import tn.isim.carnetstage.data.database.AppDatabase;
import tn.isim.carnetstage.data.entity.Candidature;

public class CandidatureViewModel extends AndroidViewModel {

    private final CandidatureDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<Long> entrepriseId = new MutableLiveData<>();
    private String filtreNom = ""; // vide = tout voir (admin)
    public final LiveData<List<Candidature>> candidatures;

    public CandidatureViewModel(@NonNull Application app) {
        super(app);
        dao = AppDatabase.getInstance(app).candidatureDao();
        // admin : tous les stages ; client : seulement les siens
        candidatures = Transformations.switchMap(entrepriseId, id ->
                filtreNom.isEmpty()
                        ? dao.parEntreprise(id)
                        : dao.parEntrepriseEtCandidat(id, filtreNom));
    }

    public void chargerPour(long id, String nomCandidat) {
        filtreNom = nomCandidat == null ? "" : nomCandidat;
        entrepriseId.setValue(id);
    }

    public void ajouter(Candidature c)   { executor.execute(() -> dao.inserer(c)); }
    public void modifier(Candidature c)  { executor.execute(() -> dao.modifier(c)); }
    public void supprimer(Candidature c) { executor.execute(() -> dao.supprimer(c)); }
}