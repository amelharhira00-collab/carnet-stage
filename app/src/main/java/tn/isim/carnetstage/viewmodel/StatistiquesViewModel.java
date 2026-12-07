package tn.isim.carnetstage.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

import tn.isim.carnetstage.data.dao.CandidatureDao;
import tn.isim.carnetstage.data.database.AppDatabase;
import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.util.Session;

public class StatistiquesViewModel extends AndroidViewModel {

    public final LiveData<List<Candidature>> candidatures;

    public StatistiquesViewModel(@NonNull Application app) {
        super(app);
        CandidatureDao dao = AppDatabase.getInstance(app).candidatureDao();
        // admin : tout ; client : seulement ses stages
        candidatures = Session.estAdmin(app)
                ? dao.toutes()
                : dao.parCandidat(Session.nomClient(app));
    }
}