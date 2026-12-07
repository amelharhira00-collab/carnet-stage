package tn.isim.carnetstage.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "candidature",
        foreignKeys = @ForeignKey(entity = Entreprise.class,
                parentColumns = "id",
                childColumns = "entrepriseId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("entrepriseId"))
public class Candidature implements Serializable { // Serializable : passage par Intent
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long entrepriseId;   // clé étrangère vers Entreprise.id
    public String poste;
    public long dateEnvoi;      // en millisecondes
    public String statut;       // ENVOYEE, RELANCEE, ENTRETIEN, ACCEPTEE, REFUSEE
    public long dateRelance;
    public String notes;        // message écrit par le candidat
    public String reponse;      // réponse de l'administrateur
    public long dateEntretien;  // 0 = pas de date
    public String nomCandidat;  // nom du client qui a envoyé le stage

    public Candidature copie() {
        Candidature n = new Candidature();
        n.id = id;
        n.entrepriseId = entrepriseId;
        n.poste = poste;
        n.dateEnvoi = dateEnvoi;
        n.statut = statut;
        n.dateRelance = dateRelance;
        n.notes = notes;
        n.reponse = reponse;
        n.dateEntretien = dateEntretien;
        n.nomCandidat = nomCandidat;
        return n;
    }
}