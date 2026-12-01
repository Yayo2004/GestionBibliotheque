package service;

import dao.DocumentDAO;
import dao.EmpruntDAO;
import dao.UtilisateurDAO;
import exception.BibliothequeException;
import exception.LimiteEmpruntDepasseeException;
import model.DocumentBibliotheque;
import model.Emprunt;
import model.Utilisateur;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Couche "logique metier" : valide les donnees et coordonne les DAO.
 */
public class BibliothequeService {
    private static final int MAX_EMPRUNTS_PAR_UTILISATEUR = 3;

    private final DocumentDAO documentDAO = new DocumentDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final EmpruntDAO empruntDAO = new EmpruntDAO();

    // ---------- Documents ----------
    public void ajouterDocument(DocumentBibliotheque d) throws BibliothequeException {
        if (d == null) {
            throw new BibliothequeException("Document invalide");
        }
        if (d.getTitre() == null || d.getTitre().trim().isEmpty()) {
            throw new BibliothequeException("Le titre est obligatoire");
        }
        int anneeCourante = Calendar.getInstance().get(Calendar.YEAR);
        if (d.getAnneePublication() < 1000 || d.getAnneePublication() > anneeCourante) {
            throw new BibliothequeException("Annee de publication invalide : " + d.getAnneePublication());
        }
        documentDAO.create(d);
    }

    public List<DocumentBibliotheque> listerDocuments() throws BibliothequeException {
        return documentDAO.findAll();
    }

    // ---------- Utilisateurs ----------
    public void inscrireUtilisateur(Utilisateur u) throws BibliothequeException {
        if (u == null || u.getNom() == null || u.getNom().trim().isEmpty()
                || u.getPrenom() == null || u.getPrenom().trim().isEmpty()) {
            throw new BibliothequeException("Nom et prenom obligatoires");
        }
        if (u.getEmail() == null || !u.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new BibliothequeException("Email invalide");
        }
        if (utilisateurDAO.findByEmail(u.getEmail()) != null) {
            throw new BibliothequeException("Cet email est deja utilise");
        }
        if (u.getDateInscription() == null) {
            u.setDateInscription(new Date());
        }
        utilisateurDAO.create(u);
    }

    public List<Utilisateur> listerUtilisateurs() throws BibliothequeException {
        return utilisateurDAO.findAll();
    }

    // ---------- Emprunts ----------
    public Emprunt emprunterDocument(Long userId, Long docId) throws BibliothequeException {
        Utilisateur u = utilisateurDAO.findById(userId);
        if (u == null) {
            throw new BibliothequeException("Utilisateur introuvable");
        }
        DocumentBibliotheque d = documentDAO.findById(docId);
        if (d == null) {
            throw new BibliothequeException("Document introuvable");
        }
        if (!d.isDisponible()) {
            throw new BibliothequeException("Document deja emprunte");
        }
        if (empruntDAO.findEnCoursByUtilisateur(userId).size() >= MAX_EMPRUNTS_PAR_UTILISATEUR) {
            throw new LimiteEmpruntDepasseeException(MAX_EMPRUNTS_PAR_UTILISATEUR);
        }

        Date maintenant = new Date();
        d.emprunter(u, maintenant);

        Calendar cal = Calendar.getInstance();
        cal.setTime(maintenant);
        cal.add(Calendar.DAY_OF_MONTH, d.getDureeEmpruntMax());

        Emprunt e = new Emprunt();
        e.setUtilisateur(u);
        e.setDocument(d);
        e.setDateEmprunt(maintenant);
        e.setDateRetourPrevue(cal.getTime());
        e.setRetourne(false);

        documentDAO.update(d);   // disponible = false
        empruntDAO.create(e);
        return e;
    }

    /** Retourne le document et renvoie la penalite a payer (0 si pas de retard). */
    public double retournerDocument(Long empruntId) throws BibliothequeException {
        Emprunt e = empruntDAO.findById(empruntId);
        if (e == null) {
            throw new BibliothequeException("Emprunt introuvable");
        }
        if (e.isRetourne()) {
            throw new BibliothequeException("Ce document a deja ete retourne");
        }
        e.setDateRetourEffective(new Date());
        e.setRetourne(true);
        e.getDocument().retourner(e.getDateRetourEffective());

        documentDAO.update(e.getDocument());
        empruntDAO.update(e);
        return e.calculerPenalite();
    }

    public List<Emprunt> listerEmprunts() throws BibliothequeException {
        return empruntDAO.findAll();
    }

    public void supprimerDocument(Long id) throws BibliothequeException {
        documentDAO.delete(id);
    }

    public List<Emprunt> empruntsEnRetard() throws BibliothequeException {
        List<Emprunt> retards = new java.util.ArrayList<>();
        for (Emprunt e : empruntDAO.findEnCours()) {
            if (e.estEnRetard()) {
                retards.add(e);
            }
        }
        return retards;
    }

    // ---------- Recherche ----------
    public List<DocumentBibliotheque> rechercherParTitre(String titre) throws BibliothequeException {
        return documentDAO.rechercherParTitre(titre);
    }

    public List<DocumentBibliotheque> rechercherParAuteur(String auteur) throws BibliothequeException {
        return documentDAO.rechercherParAuteur(auteur);
    }

    public List<DocumentBibliotheque> rechercherParGenre(String genre) throws BibliothequeException {
        return documentDAO.rechercherParGenre(genre);
    }
}
