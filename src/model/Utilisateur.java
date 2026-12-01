package model;

import java.util.Date;

public class Utilisateur {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Date dateInscription;

    public Utilisateur() {
    }

    public Utilisateur(Long id, String nom, String prenom, String email, Date dateInscription) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.dateInscription = dateInscription;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Date getDateInscription() { return dateInscription; }
    public void setDateInscription(Date dateInscription) { this.dateInscription = dateInscription; }

    @Override
    public String toString() {
        return "Utilisateur [id=" + id + ", " + getNomComplet() + ", email=" + email + "]";
    }
}
