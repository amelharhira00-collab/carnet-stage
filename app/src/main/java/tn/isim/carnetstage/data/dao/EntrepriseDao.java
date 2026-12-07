package tn.isim.carnetstage.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

import tn.isim.carnetstage.data.entity.Entreprise;

@Dao
public interface EntrepriseDao {
    @Insert
    long inserer(Entreprise e);

    @Update
    void modifier(Entreprise e);

    @Delete
    void supprimer(Entreprise e);

    // recherche par nom + tri choisi dans les réglages ('ville' ou nom par défaut)
    @Query("SELECT * FROM entreprise WHERE nom LIKE '%' || :q || '%' "
            + "ORDER BY CASE WHEN :tri = 'ville' THEN ville ELSE nom END COLLATE NOCASE ASC, "
            + "nom COLLATE NOCASE ASC")
    LiveData<List<Entreprise>> rechercher(String q, String tri);
}