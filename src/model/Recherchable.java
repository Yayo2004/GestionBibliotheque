package model;

import exception.BibliothequeException;
import java.util.List;

public interface Recherchable {
    List<DocumentBibliotheque> rechercherParTitre(String titre) throws BibliothequeException;
    List<DocumentBibliotheque> rechercherParAuteur(String auteur) throws BibliothequeException;
    List<DocumentBibliotheque> rechercherParGenre(String genre) throws BibliothequeException;
}
