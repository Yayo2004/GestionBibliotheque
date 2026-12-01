package model;

import java.util.Date;
import java.util.Objects;

public abstract class DocumentBibliotheque implements Empruntable {
    protected Long id;
    protected String titre;
    protected int anneePublication;
    protected boolean disponible = true;

    public DocumentBibliotheque() {
    }

    public DocumentBibliotheque(Long id, String titre, int anneePublication) {
        this.id = id;
        this.titre = titre;
        this.anneePublication = anneePublication;
    }

    // Methodes abstraites : chaque sous-classe donne sa propre implementation
    public abstract String getType();

    public abstract int getDureeEmpruntMax(); // en jours

    @Override
    public boolean emprunter(Utilisateur utilisateur, Date dateEmprunt) {
        if (!disponible) {
            return false;
        }
        disponible = false;
        return true;
    }

    @Override
    public boolean retourner(Date dateRetour) {
        if (disponible) {
            return false;
        }
        disponible = true;
        return true;
    }

    @Override
    public boolean isDisponible() {
        return disponible;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public int getAnneePublication() { return anneePublication; }
    public void setAnneePublication(int anneePublication) { this.anneePublication = anneePublication; }

    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return getType() + " [id=" + id + ", titre=" + titre + ", annee=" + anneePublication
                + ", disponible=" + disponible + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentBibliotheque that = (DocumentBibliotheque) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
