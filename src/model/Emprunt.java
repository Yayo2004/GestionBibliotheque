package model;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class Emprunt {
    public static final double PENALITE_PAR_JOUR = 0.5; // en DH

    private Long id;
    private Utilisateur utilisateur;
    private DocumentBibliotheque document;
    private Date dateEmprunt;
    private Date dateRetourPrevue;
    private Date dateRetourEffective;
    private boolean retourne;

    public Emprunt() {
    }

    public Emprunt(Long id, Utilisateur utilisateur, DocumentBibliotheque document, Date dateEmprunt,
                   Date dateRetourPrevue, Date dateRetourEffective, boolean retourne) {
        this.id = id;
        this.utilisateur = utilisateur;
        this.document = document;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
        this.dateRetourEffective = dateRetourEffective;
        this.retourne = retourne;
    }

    // ----- Calcul des penalites -----

    public long calculerJoursRetard() {
        Date reference = (dateRetourEffective != null) ? dateRetourEffective : new Date();
        long diff = reference.getTime() - dateRetourPrevue.getTime();
        long jours = TimeUnit.MILLISECONDS.toDays(diff);
        return Math.max(0, jours);
    }

    public double calculerPenalite() {
        return calculerJoursRetard() * PENALITE_PAR_JOUR;
    }

    public boolean estEnRetard() {
        return calculerJoursRetard() > 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public DocumentBibliotheque getDocument() { return document; }
    public void setDocument(DocumentBibliotheque document) { this.document = document; }

    public Date getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(Date dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public Date getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(Date dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }

    public Date getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(Date dateRetourEffective) { this.dateRetourEffective = dateRetourEffective; }

    public boolean isRetourne() { return retourne; }
    public void setRetourne(boolean retourne) { this.retourne = retourne; }

    @Override
    public String toString() {
        return "Emprunt [id=" + id + ", utilisateur=" + (utilisateur != null ? utilisateur.getNomComplet() : null)
                + ", document=" + (document != null ? document.getTitre() : null)
                + ", retourPrevu=" + dateRetourPrevue + ", retourne=" + retourne + "]";
    }
}
