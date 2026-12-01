package model;

public class Magazine extends DocumentBibliotheque {
    private int numeroEdition;
    private String mois;
    private String editeur;

    public Magazine() {
    }

    public Magazine(Long id, String titre, int anneePublication, int numeroEdition,
                    String mois, String editeur) {
        super(id, titre, anneePublication);
        this.numeroEdition = numeroEdition;
        this.mois = mois;
        this.editeur = editeur;
    }

    @Override
    public String getType() { return "MAGAZINE"; }

    @Override
    public int getDureeEmpruntMax() { return 7; }

    public int getNumeroEdition() { return numeroEdition; }
    public void setNumeroEdition(int numeroEdition) { this.numeroEdition = numeroEdition; }

    public String getMois() { return mois; }
    public void setMois(String mois) { this.mois = mois; }

    public String getEditeur() { return editeur; }
    public void setEditeur(String editeur) { this.editeur = editeur; }

    @Override
    public String toString() {
        return super.toString() + " edition=" + numeroEdition + ", mois=" + mois + ", editeur=" + editeur;
    }
}
