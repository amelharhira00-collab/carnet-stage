package tn.isim.carnetstage;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

import tn.isim.carnetstage.data.entity.Candidature;
import tn.isim.carnetstage.util.Calculs;

public class CalculsTest {

    private Candidature avecStatut(String statut) {
        Candidature c = new Candidature();
        c.statut = statut;
        return c;
    }

    @Test
    public void tauxReponse_troisReponsesSurQuatre_donne75() {
        List<Candidature> liste = new ArrayList<>();
        liste.add(avecStatut("ENVOYEE"));
        liste.add(avecStatut("ENTRETIEN"));
        liste.add(avecStatut("ACCEPTEE"));
        liste.add(avecStatut("REFUSEE"));
        assertEquals(3, Calculs.nombreReponses(liste));
        assertEquals(75, Calculs.tauxReponse(liste));
    }

    @Test
    public void tauxReponse_listeVide_donne0() {
        assertEquals(0, Calculs.tauxReponse(new ArrayList<>()));
    }
}