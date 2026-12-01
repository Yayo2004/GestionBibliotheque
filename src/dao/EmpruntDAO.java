package dao;

import exception.BibliothequeException;
import model.DocumentBibliotheque;
import model.Emprunt;
import model.Utilisateur;
import util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmpruntDAO implements GenericDAO<Emprunt, Long> {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final DocumentDAO documentDAO = new DocumentDAO();

    @Override
    public void create(Emprunt e) throws BibliothequeException {
        String sql = "INSERT INTO emprunt(utilisateur_id, document_id, date_emprunt, date_retour_prevue, "
                + "date_retour_effective, retourne) VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, e.getUtilisateur().getId());
            ps.setLong(2, e.getDocument().getId());
            ps.setDate(3, new java.sql.Date(e.getDateEmprunt().getTime()));
            ps.setDate(4, new java.sql.Date(e.getDateRetourPrevue().getTime()));
            if (e.getDateRetourEffective() != null) {
                ps.setDate(5, new java.sql.Date(e.getDateRetourEffective().getTime()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }
            ps.setBoolean(6, e.isRetourne());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getLong(1));
                }
            }
        } catch (SQLException ex) {
            throw new BibliothequeException("Erreur lors de la creation de l'emprunt", ex);
        }
    }

    @Override
    public Emprunt findById(Long id) throws BibliothequeException {
        String sql = "SELECT * FROM emprunt WHERE id = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException ex) {
            throw new BibliothequeException("Erreur lors de la recherche de l'emprunt", ex);
        }
    }

    @Override
    public List<Emprunt> findAll() throws BibliothequeException {
        return lister("SELECT * FROM emprunt", null);
    }

    /** Emprunts non encore retournes (pour un utilisateur donne). */
    public List<Emprunt> findEnCoursByUtilisateur(Long utilisateurId) throws BibliothequeException {
        return lister("SELECT * FROM emprunt WHERE utilisateur_id = ? AND retourne = FALSE", utilisateurId);
    }

    /** Tous les emprunts non retournes. */
    public List<Emprunt> findEnCours() throws BibliothequeException {
        return lister("SELECT * FROM emprunt WHERE retourne = FALSE", null);
    }

    private List<Emprunt> lister(String sql, Long param) throws BibliothequeException {
        List<Emprunt> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setLong(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        } catch (SQLException ex) {
            throw new BibliothequeException("Erreur lors de la lecture des emprunts", ex);
        }
        return list;
    }

    @Override
    public void update(Emprunt e) throws BibliothequeException {
        String sql = "UPDATE emprunt SET date_retour_prevue=?, date_retour_effective=?, retourne=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(e.getDateRetourPrevue().getTime()));
            if (e.getDateRetourEffective() != null) {
                ps.setDate(2, new java.sql.Date(e.getDateRetourEffective().getTime()));
            } else {
                ps.setNull(2, java.sql.Types.DATE);
            }
            ps.setBoolean(3, e.isRetourne());
            ps.setLong(4, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BibliothequeException("Erreur lors de la modification de l'emprunt", ex);
        }
    }

    @Override
    public void delete(Long id) throws BibliothequeException {
        String sql = "DELETE FROM emprunt WHERE id = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BibliothequeException("Erreur lors de la suppression de l'emprunt", ex);
        }
    }

    private Emprunt map(ResultSet rs) throws SQLException, BibliothequeException {
        Utilisateur u = utilisateurDAO.findById(rs.getLong("utilisateur_id"));
        DocumentBibliotheque d = documentDAO.findById(rs.getLong("document_id"));
        return new Emprunt(rs.getLong("id"), u, d,
                rs.getDate("date_emprunt"), rs.getDate("date_retour_prevue"),
                rs.getDate("date_retour_effective"), rs.getBoolean("retourne"));
    }
}
