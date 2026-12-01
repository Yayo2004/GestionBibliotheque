package test;

import model.Emprunt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests du calcul des jours de retard et des penalites. Aucune base de donnees requise. */
class EmpruntTest {
    private static final long JOUR = TimeUnit.DAYS.toMillis(1);

    private Emprunt emprunt;
    private long maintenant;

    @BeforeEach
    void preparer() {
        emprunt = new Emprunt();
        maintenant = System.currentTimeMillis();
    }

    /** Retour prevu = il y a 'jours' jours (calcul en millisecondes : pas d'effet d'heure d'ete). */
    private Date ilYa(int jours) {
        return new Date(maintenant - jours * JOUR);
    }

    @Test
    void retourDansLesDelaisNeDonneAucunRetard() {
        emprunt.setDateRetourPrevue(new Date(maintenant + 5 * JOUR));
        emprunt.setDateRetourEffective(new Date(maintenant));
        assertEquals(0, emprunt.calculerJoursRetard());
        assertFalse(emprunt.estEnRetard());
    }

    @Test
    void retourAnticipeNeDonneJamaisUnRetardNegatif() {
        emprunt.setDateRetourPrevue(new Date(maintenant + 10 * JOUR));
        emprunt.setDateRetourEffective(new Date(maintenant));
        assertEquals(0, emprunt.calculerJoursRetard());
        assertEquals(0.0, emprunt.calculerPenalite(), 0.0001);
    }

    @Test
    void dixJoursDeRetardCoutentCinqDirhams() {
        Date prevu = ilYa(10);
        emprunt.setDateRetourPrevue(prevu);
        emprunt.setDateRetourEffective(new Date(prevu.getTime() + 10 * JOUR));
        assertEquals(10, emprunt.calculerJoursRetard());
        assertEquals(5.0, emprunt.calculerPenalite(), 0.0001);
    }

    @Test
    void unJourDeRetardCouteLaPenaliteParJour() {
        Date prevu = ilYa(1);
        emprunt.setDateRetourPrevue(prevu);
        emprunt.setDateRetourEffective(new Date(prevu.getTime() + JOUR));
        assertEquals(Emprunt.PENALITE_PAR_JOUR, emprunt.calculerPenalite(), 0.0001);
    }

    @Test
    void unRetardInferieurAUnJourNEstPasCompte() {
        Date prevu = ilYa(1);
        emprunt.setDateRetourPrevue(prevu);
        emprunt.setDateRetourEffective(new Date(prevu.getTime() + 23 * TimeUnit.HOURS.toMillis(1)));
        assertEquals(0, emprunt.calculerJoursRetard());
    }

    @Test
    void emprunteNonRenduEtEnRetardCompteJusquAAujourdhui() {
        emprunt.setDateRetourPrevue(ilYa(3));      // pas de date de retour effective
        assertEquals(3, emprunt.calculerJoursRetard());
        assertEquals(1.5, emprunt.calculerPenalite(), 0.0001);
        assertTrue(emprunt.estEnRetard());
    }

    @Test
    void emprunteNonRenduMaisDansLesDelaisNEstPasEnRetard() {
        emprunt.setDateRetourPrevue(new Date(maintenant + 3 * JOUR));
        assertEquals(0, emprunt.calculerJoursRetard());
        assertFalse(emprunt.estEnRetard());
    }

    @Test
    void laPenaliteParJourEstDeMoitieDeDirham() {
        assertEquals(0.5, Emprunt.PENALITE_PAR_JOUR, 0.0001);
    }
}
