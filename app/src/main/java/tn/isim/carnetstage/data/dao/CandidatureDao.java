package tn.isim.carnetstage.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

import tn.isim.carnetstage.data.entity.Candidature;

@Dao
public interface CandidatureDao {
    @Insert
    long inserer(Candidature c);

    @Update
    void modifier(Candidature c);

    @Delete
    void supprimer(Candidature c);

    // admin : tous les stages d'une entreprise
    @Query("SELECT * FROM candidature WHERE entrepriseId = :id ORDER BY dateEnvoi DESC")
    LiveData<List<Candidature>> parEntreprise(long id);

    // client : seulement ses propres stages pour cette entreprise
    @Query("SELECT * FROM candidature WHERE entrepriseId = :id AND nomCandidat = :nom ORDER BY dateEnvoi DESC")
    LiveData<List<Candidature>> parEntrepriseEtCandidat(long id, String nom);

    // statistiques : tous les stages (admin)
    @Query("SELECT * FROM candidature")
    LiveData<List<Candidature>> toutes();

    // statistiques : les stages d'un client
    @Query("SELECT * FROM candidature WHERE nomCandidat = :nom")
    LiveData<List<Candidature>> parCandidat(String nom);
}