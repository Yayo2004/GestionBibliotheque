package test;

import model.DVD;
import model.DocumentBibliotheque;
import model.Livre;
import model.Magazine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests des documents : heritage, polymorphisme, emprunt / retour. Aucune base de donnees requise. */
class DocumentTest {
    private Livre livre;
    private Magazine magazine;
    private DVD dvd;

    @BeforeEach
    void preparer() {
        livre = new Livre(1L, "Java Avance", 2022, "J. Dupont", "978-123", 450, "Informatique");
        magazine = new Magazine(2L, "Science & Vie", 2024, 1250, "Mars", "Excelsior");
        dvd = new DVD(3L, "Inception", 2010, "C. Nolan", 148, "SciFi", "PG-13");
    }

    // ---------- heritage et polymorphisme ----------

    @Test
    void chaqueTypeADesaDureeDEmpruntMax() {
        assertEquals(21, livre.getDureeEmpruntMax());
        assertEquals(7, magazine.getDureeEmpruntMax());
        assertEquals(5, dvd.getDureeEmpruntMax());
    }

    @Test
    void chaqueTypeADesonNom() {
        assertEquals("LIVRE", livre.getType());
        assertEquals("MAGAZINE", magazine.getType());
        assertEquals("DVD", dvd.getType());
    }

    @Test
    void polymorphismeLaBonneDureeEstUtiliseeViaLeTypeParent() {
        DocumentBibliotheque[] documents = {livre, magazine, dvd};
        int[] attendu = {21, 7, 5};
        for (int i = 0; i < documents.length; i++) {
            assertEquals(attendu[i], documents[i].getDureeEmpruntMax());
        }
    }

    @Test
    void lesAttributsCommunsSontHerites() {
        assertEquals(Long.valueOf(1L), livre.getId());
        assertEquals("Java Avance", livre.getTitre());
        assertEquals(2022, livre.getAnneePublication());
    }

    @Test
    void lesAttributsSpecifiquesSontConserves() {
        assertEquals("J. Dupont", livre.getAuteur());
        assertEquals(1250, magazine.getNumeroEdition());
        assertEquals("C. Nolan", dvd.getRealisateur());
        assertEquals(148, dvd.getDuree());
    }

    // ---------- emprunt et retour ----------

    @Test
    void unDocumentEstDisponibleParDefaut() {
        assertTrue(livre.isDisponible());
    }

    @Test
    void emprunterUnDocumentDisponibleReussit() {
        assertTrue(livre.emprunter(null, new Date()));
        assertFalse(livre.isDisponible());
    }

    @Test
    void emprunterDeuxFoisLeMemeDocumentEchoue() {
        livre.emprunter(null, new Date());
        assertFalse(livre.emprunter(null, new Date()));
    }

    @Test
    void retournerUnDocumentEmprunteLeRendDisponible() {
        livre.emprunter(null, new Date());
        assertTrue(livre.retourner(new Date()));
        assertTrue(livre.isDisponible());
    }

    @Test
    void retournerUnDocumentNonEmprunteEchoue() {
        assertFalse(livre.retourner(new Date()));
    }

    @Test
    void apresRetourOnPeutEmprunterDeNouveau() {
        livre.emprunter(null, new Date());
        livre.retourner(new Date());
        assertTrue(livre.emprunter(null, new Date()));
    }

    // ---------- equals / hashCode ----------

    @Test
    void deuxDocumentsDeMemeIdSontEgaux() {
        Livre copie = new Livre(1L, "Autre titre", 1999, "X", "000", 1, "Y");
        assertEquals(livre, copie);
        assertEquals(livre.hashCode(), copie.hashCode());
    }

    @Test
    void deuxDocumentsDIdsDifferentsSontDifferents() {
        assertNotEquals(livre, magazine);
    }
}
