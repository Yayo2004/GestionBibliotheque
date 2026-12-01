package model;

public class DVD extends DocumentBibliotheque {
    private String realisateur;
    private int duree; // en minutes
    private String genre;
    private String classification;

    public DVD() {
    }

    public DVD(Long id, String titre, int anneePublication, String realisateur, int duree,
               String genre, String classification) {
        super(id, titre, anneePublication);
        this.realisateur = realisateur;
        this.duree = duree;
        this.genre = genre;
        this.classification = classification;
    }

    @Override
    public String getType() { return "DVD"; }

    @Override
    public int getDureeEmpruntMax() { return 5; }

    public String getRealisateur() { return realisateur; }
    public void setRealisateur(String realisateur) { this.realisateur = realisateur; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }

    @Override
    public String toString() {
        return super.toString() + " realisateur=" + realisateur + ", duree=" + duree + "min, genre=" + genre;
    }
}
