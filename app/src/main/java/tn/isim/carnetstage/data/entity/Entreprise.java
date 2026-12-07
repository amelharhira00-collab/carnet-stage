package tn.isim.carnetstage.data.entity;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "entreprise")
public class Entreprise {
    @PrimaryKey(autoGenerate = true)
    public long id;
    @NonNull
    public String nom = "";
    public String secteur;
    public String ville;
    public String telephone;
    public String email;
    public String siteWeb;
}