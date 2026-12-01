package test;

import exception.BibliothequeException;
import exception.LimiteEmpruntDepasseeException;
import model.DVD;
import model.DocumentBibliotheque;
import model.Emprunt;
import model.Livre;
import model.Magazine;
import model.Utilisateur;
import service.BibliothequeService;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests / validation : lance cette classe APRES avoir execute le script SQL
 * et configure DatabaseManager (mot de passe).
 */
public class Main {
    public static void main(String[] args) {
        BibliothequeService service = new BibliothequeService();
        String suffixe = String.valueOf(System.currentTimeMillis() % 100000); // email unique a chaque lancement

        try {
            System.out.println("=== 1. Inscription d'un utilisateur ===");
            Utilisateur u = new Utilisateur(null, "Alaoui", "Sara", "sara" + suffixe + "@mail.com", new Date());
            service.inscrireUtilisateur(u);
            System.out.println("OK : " + u);

            System.out.println("\n=== 2. Ajout de documents ===");
            Livre livre = new Livre(null, "Java Avance", 2022, "J. Dupont", "978-123", 450, "Informatique");
            Magazine mag = new Magazine(null, "Science & Vie", 2024, 1250, "Mars", "Excelsior");
            DVD dvd = new DVD(null, "Inception", 2010, "C. Nolan", 148, "SciFi", "PG-13");
            service.ajouterDocument(livre);
            service.ajouterDocument(mag);
            service.ajouterDocument(dvd);
            System.out.println(livre);
            System.out.println(mag);
            System.out.println(dvd);

            System.out.println("\n=== 3. Recherche ===");
            for (DocumentBibliotheque d : service.rechercherParTitre("Java")) {
                System.out.println("Titre 'Java'      -> " + d.getTitre());
            }
            for (DocumentBibliotheque d : service.rechercherParAuteur("Nolan")) {
                System.out.println("Auteur 'Nolan'    -> " + d.getTitre());
            }
            for (DocumentBibliotheque d : service.rechercherParGenre("Informatique")) {
                System.out.println("Genre 'Informatique' -> " + d.getTitre());
            }

            System.out.println("\n=== 4. Emprunt ===");
            Emprunt e = service.emprunterDocument(u.getId(), livre.getId());
            System.out.println("OK, retour prevu le : " + e.getDateRetourPrevue());

            System.out.println("\n=== 5. Emprunter un document deja emprunte (erreur attendue) ===");
            try {
                service.emprunterDocument(u.getId(), livre.getId());
                System.out.println("ERREUR : l'exception aurait du etre lancee !");
            } catch (BibliothequeException ex) {
                System.out.println("OK, exception attendue : " + ex.getMessage());
            }

            System.out.println("\n=== 6. Validation : email invalide (erreur attendue) ===");
            try {
                service.inscrireUtilisateur(new Utilisateur(null, "X", "Y", "pas-un-email", new Date()));
                System.out.println("ERREUR : l'exception aurait du etre lancee !");
            } catch (BibliothequeException ex) {
                System.out.println("OK, exception attendue : " + ex.getMessage());
            }

            System.out.println("\n=== 7. Retour sans retard ===");
            double penalite = service.retournerDocument(e.getId());
            System.out.println("Penalite : " + penalite + " DH");

            System.out.println("\n=== 8. Test de la penalite (calcul pur, sans BD) ===");
            Emprunt test = new Emprunt();
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -10);
            test.setDateRetourPrevue(cal.getTime());
            test.setDateRetourEffective(new Date());
            System.out.println("Retard de " + test.calculerJoursRetard() + " jours -> "
                    + test.calculerPenalite() + " DH (attendu : 10 jours -> 5.0 DH)");

            System.out.println("\n=== 9. Limite de 3 emprunts simultanes (erreur attendue au 4eme) ===");
            Livre l2 = new Livre(null, "Algorithmique", 2019, "T. Cormen", "978-456", 1200, "Informatique");
            Livre l3 = new Livre(null, "Base de donnees", 2020, "C. Date", "978-789", 600, "Informatique");
            Livre l4 = new Livre(null, "Reseaux", 2021, "A. Tanenbaum", "978-012", 900, "Informatique");
            Livre l5 = new Livre(null, "Systemes", 2018, "A. Silberschatz", "978-345", 1000, "Informatique");
            service.ajouterDocument(l2);
            service.ajouterDocument(l3);
            service.ajouterDocument(l4);
            service.ajouterDocument(l5);
            Emprunt e1 = service.emprunterDocument(u.getId(), l2.getId());
            Emprunt e2 = service.emprunterDocument(u.getId(), l3.getId());
            Emprunt e3 = service.emprunterDocument(u.getId(), l4.getId());
            System.out.println("3 emprunts OK");
            try {
                service.emprunterDocument(u.getId(), l5.getId());
                System.out.println("ERREUR : l'exception aurait du etre lancee !");
            } catch (LimiteEmpruntDepasseeException ex) {
                System.out.println("OK, exception attendue (limite=" + ex.getLimite() + ") : " + ex.getMessage());
            }
            // nettoyage : on rend les 3 documents
            service.retournerDocument(e1.getId());
            service.retournerDocument(e2.getId());
            service.retournerDocument(e3.getId());

            System.out.println("\nTous les tests sont termines.");
        } catch (BibliothequeException ex) {
            System.out.println("Erreur : " + ex.getMessage());
            if (ex.getCause() != null) {
                System.out.println("Cause : " + ex.getCause().getMessage());
            }
        }
    }
}
