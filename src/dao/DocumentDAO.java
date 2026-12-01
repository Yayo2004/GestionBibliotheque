package dao;

import exception.BibliothequeException;
import model.DVD;
import model.DocumentBibliotheque;
import model.Livre;
import model.Magazine;
import model.Recherchable;
import util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO des documents. Une seule table "document" avec une colonne "type"
 * (LIVRE / MAGAZINE / DVD). Implemente aussi Recherchable.
 */
public class DocumentDAO implements GenericDAO<DocumentBibliotheque, Long>, Recherchable {

    // ---------------- CREATE ----------------
    @Override
    public void create(DocumentBibliotheque d) throws BibliothequeException {
        String sql = "INSERT INTO document(type, titre, annee_publication, disponible, "
                + "auteur, isbn, nombre_pages, genre, "
                + "numero_edition, mois, editeur, "
                + "realisateur, duree, classification) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, d);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la creation du document", e);
        }
    }

    // ---------------- READ ----------------
    @Override
    public DocumentBibliotheque findById(Long id) throws BibliothequeException {
        String sql = "SELECT * FROM document WHERE id = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la recherche du document", e);
        }
    }

    @Override
    public List<DocumentBibliotheque> findAll() throws BibliothequeException {
        List<DocumentBibliotheque> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM document")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la lecture des documents", e);
        }
        return list;
    }

    // ---------------- UPDATE ----------------
    @Override
    public void update(DocumentBibliotheque d) throws BibliothequeException {
        String sql = "UPDATE document SET type=?, titre=?, annee_publication=?, disponible=?, "
                + "auteur=?, isbn=?, nombre_pages=?, genre=?, "
                + "numero_edition=?, mois=?, editeur=?, "
                + "realisateur=?, duree=?, classification=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            remplir(ps, d);
            ps.setLong(15, d.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la modification du document", e);
        }
    }

    // ---------------- DELETE ----------------
    @Override
    public void delete(Long id) throws BibliothequeException {
        String sql = "DELETE FROM document WHERE id = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la suppression du document", e);
        }
    }

    // ---------------- RECHERCHE (interface Recherchable) ----------------
    @Override
    public List<DocumentBibliotheque> rechercherParTitre(String titre) throws BibliothequeException {
        return rechercher("SELECT * FROM document WHERE titre LIKE ?", titre);
    }

    @Override
    public List<DocumentBibliotheque> rechercherParAuteur(String auteur) throws BibliothequeException {
        // auteur pour les livres, realisateur pour les DVD, editeur pour les magazines
        return rechercher("SELECT * FROM document WHERE auteur LIKE ? OR realisateur LIKE ? OR editeur LIKE ?",
                auteur, auteur, auteur);
    }

    @Override
    public List<DocumentBibliotheque> rechercherParGenre(String genre) throws BibliothequeException {
        return rechercher("SELECT * FROM document WHERE genre LIKE ?", genre);
    }

    private List<DocumentBibliotheque> rechercher(String sql, String... motifs) throws BibliothequeException {
        List<DocumentBibliotheque> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < motifs.length; i++) {
                ps.setString(i + 1, "%" + motifs[i] + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la recherche", e);
        }
        return list;
    }

    // ---------------- Utilitaires ----------------

    /** Remplit les 14 premiers parametres (ordre identique pour INSERT et UPDATE). */
    private void remplir(PreparedStatement ps, DocumentBibliotheque d) throws SQLException {
        ps.setString(1, d.getType());
        ps.setString(2, d.getTitre());
        ps.setInt(3, d.getAnneePublication());
        ps.setBoolean(4, d.isDisponible());

        // colonnes specifiques : NULL par defaut
        ps.setNull(5, Types.VARCHAR);   // auteur
        ps.setNull(6, Types.VARCHAR);   // isbn
        ps.setNull(7, Types.INTEGER);   // nombre_pages
        ps.setNull(8, Types.VARCHAR);   // genre
        ps.setNull(9, Types.INTEGER);   // numero_edition
        ps.setNull(10, Types.VARCHAR);  // mois
        ps.setNull(11, Types.VARCHAR);  // editeur
        ps.setNull(12, Types.VARCHAR);  // realisateur
        ps.setNull(13, Types.INTEGER);  // duree
        ps.setNull(14, Types.VARCHAR);  // classification

        if (d instanceof Livre) {
            Livre l = (Livre) d;
            ps.setString(5, l.getAuteur());
            ps.setString(6, l.getIsbn());
            ps.setInt(7, l.getNombrePages());
            ps.setString(8, l.getGenre());
        } else if (d instanceof Magazine) {
            Magazine m = (Magazine) d;
            ps.setInt(9, m.getNumeroEdition());
            ps.setString(10, m.getMois());
            ps.setString(11, m.getEditeur());
        } else if (d instanceof DVD) {
            DVD v = (DVD) d;
            ps.setString(8, v.getGenre());
            ps.setString(12, v.getRealisateur());
            ps.setInt(13, v.getDuree());
            ps.setString(14, v.getClassification());
        }
    }

    /** Construit le bon objet (Livre / Magazine / DVD) selon la colonne "type". */
    private DocumentBibliotheque map(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        DocumentBibliotheque d;
        switch (type) {
            case "LIVRE":
                d = new Livre(rs.getLong("id"), rs.getString("titre"), rs.getInt("annee_publication"),
                        rs.getString("auteur"), rs.getString("isbn"), rs.getInt("nombre_pages"),
                        rs.getString("genre"));
                break;
            case "MAGAZINE":
                d = new Magazine(rs.getLong("id"), rs.getString("titre"), rs.getInt("annee_publication"),
                        rs.getInt("numero_edition"), rs.getString("mois"), rs.getString("editeur"));
                break;
            case "DVD":
                d = new DVD(rs.getLong("id"), rs.getString("titre"), rs.getInt("annee_publication"),
                        rs.getString("realisateur"), rs.getInt("duree"), rs.getString("genre"),
                        rs.getString("classification"));
                break;
            default:
                throw new SQLException("Type de document inconnu : " + type);
        }
        d.setDisponible(rs.getBoolean("disponible"));
        return d;
    }
}
