package test;

import exception.BibliothequeException;
import exception.LimiteEmpruntDepasseeException;
import model.Livre;
import model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.BibliothequeService;

import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests des validations du service. Chaque cas est rejete AVANT tout acces
 * a la base de donnees : MySQL n'est donc pas necessaire pour ces tests.
 */
class ServiceValidationTest {
    private BibliothequeService service;

    @BeforeEach
    void preparer() {
        service = new BibliothequeService();
    }

    // ---------- inscription d'utilisateur ----------

    @Test
    void inscriptionAvecNomVideEstRefusee() {
        BibliothequeException ex = assertThrows(BibliothequeException.class,
                () -> service.inscrireUtilisateur(new Utilisateur(null, "  ", "Sara", "sara@mail.com", new Date())));
        assertEquals("Nom et prenom obligatoires", ex.getMessage());
    }

    @Test
    void inscriptionAvecPrenomNulEstRefusee() {
        assertThrows(BibliothequeException.class,
                () -> service.inscrireUtilisateur(new Utilisateur(null, "Alaoui", null, "sara@mail.com", new Date())));
    }

    @Test
    void inscriptionAvecEmailInvalideEstRefusee() {
        BibliothequeException ex = assertThrows(BibliothequeException.class,
                () -> service.inscrireUtilisateur(new Utilisateur(null, "Alaoui", "Sara", "pas-un-email", new Date())));
        assertEquals("Email invalide", ex.getMessage());
    }

    @Test
    void inscriptionAvecEmailSansDomaineEstRefusee() {
        assertThrows(BibliothequeException.class,
                () -> service.inscrireUtilisateur(new Utilisateur(null, "Alaoui", "Sara", "sara@mail", new Date())));
    }

    @Test
    void inscriptionAvecUtilisateurNulEstRefusee() {
        assertThrows(BibliothequeException.class, () -> service.inscrireUtilisateur(null));
    }

    // ---------- ajout de document ----------

    @Test
    void ajoutDeDocumentNulEstRefuse() {
        BibliothequeException ex = assertThrows(BibliothequeException.class, () -> service.ajouterDocument(null));
        assertEquals("Document invalide", ex.getMessage());
    }

    @Test
    void ajoutDeDocumentSansTitreEstRefuse() {
        BibliothequeException ex = assertThrows(BibliothequeException.class,
                () -> service.ajouterDocument(new Livre(null, "   ", 2020, "A", "1", 10, "G")));
        assertEquals("Le titre est obligatoire", ex.getMessage());
    }

    @Test
    void ajoutDeDocumentAvecAnneeTropAncienneEstRefuse() {
        assertThrows(BibliothequeException.class,
                () -> service.ajouterDocument(new Livre(null, "Titre", 999, "A", "1", 10, "G")));
    }

    @Test
    void ajoutDeDocumentAvecAnneeDansLeFuturEstRefuse() {
        int anneeFuture = Calendar.getInstance().get(Calendar.YEAR) + 1;
        assertThrows(BibliothequeException.class,
                () -> service.ajouterDocument(new Livre(null, "Titre", anneeFuture, "A", "1", 10, "G")));
    }

    // ---------- exception de limite d'emprunts ----------

    @Test
    void lExceptionDeLimiteContientLaLimite() {
        LimiteEmpruntDepasseeException ex = new LimiteEmpruntDepasseeException(3);
        assertEquals(3, ex.getLimite());
        assertTrue(ex.getMessage().contains("3"));
    }

    @Test
    void lExceptionDeLimiteEstUneBibliothequeException() {
        BibliothequeException ex = new LimiteEmpruntDepasseeException(3);
        assertTrue(ex instanceof BibliothequeException);
    }
}
