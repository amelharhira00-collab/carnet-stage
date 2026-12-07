package tn.isim.carnetstage.util;

import java.util.List;

import tn.isim.carnetstage.data.entity.Candidature;

// Calculs métier sur les candidatures (sans Android : facile à tester)
public final class Calculs {

    private Calculs() { }

    // une candidature a reçu une réponse si elle est en entretien, acceptée ou refusée
    private static boolean estReponse(String statut) {
        return Statuts.ENTRETIEN.equals(statut)
                || Statuts.ACCEPTEE.equals(statut)
                || Statuts.REFUSEE.equals(statut);
    }

    public static int nombreReponses(List<Candidature> liste) {
        if (liste == null) return 0;
        int n = 0;
        for (Candidature c : liste) {
            if (estReponse(c.statut)) n++;
        }
        return n;
    }

    // pourcentage arrondi ; 0 si la liste est vide (pas de division par zéro)
    public static int tauxReponse(List<Candidature> liste) {
        if (liste == null || liste.isEmpty()) return 0;
        return Math.round(100f * nombreReponses(liste) / liste.size());
    }

    public static int compter(List<Candidature> liste, String statut) {
        if (liste == null) return 0;
        int n = 0;
        for (Candidature c : liste) {
            if (statut.equals(c.statut)) n++;
        }
        return n;
    }
}