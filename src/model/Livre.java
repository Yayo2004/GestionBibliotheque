package model;

public class Livre extends DocumentBibliotheque {
    private String auteur;
    private String isbn;
    private int nombrePages;
    private String genre;

    public Livre() {
    }

    public Livre(Long id, String titre, int anneePublication, String auteur, String isbn,
                 int nombrePages, String genre) {
        super(id, titre, anneePublication);
        this.auteur = auteur;
        this.isbn = isbn;
        this.nombrePages = nombrePages;
        this.genre = genre;
    }

    @Override
    public String getType() { return "LIVRE"; }

    @Override
    public int getDureeEmpruntMax() { return 21; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getNombrePages() { return nombrePages; }
    public void setNombrePages(int nombrePages) { this.nombrePages = nombrePages; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    @Override
    public String toString() {
        return super.toString() + " auteur=" + auteur + ", isbn=" + isbn + ", genre=" + genre;
    }
}
