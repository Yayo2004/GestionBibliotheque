package dao;

import exception.BibliothequeException;
import model.Utilisateur;
import util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO implements GenericDAO<Utilisateur, Long> {

    @Override
    public void create(Utilisateur u) throws BibliothequeException {
        String sql = "INSERT INTO utilisateur(nom, prenom, email, date_inscription) VALUES (?,?,?,?)";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setDate(4, new java.sql.Date(u.getDateInscription().getTime()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la creation de l'utilisateur", e);
        }
    }

    @Override
    public Utilisateur findById(Long id) throws BibliothequeException {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la recherche de l'utilisateur", e);
        }
    }

    public Utilisateur findByEmail(String email) throws BibliothequeException {
        String sql = "SELECT * FROM utilisateur WHERE email = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la recherche par email", e);
        }
    }

    @Override
    public List<Utilisateur> findAll() throws BibliothequeException {
        List<Utilisateur> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getInstance().getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM utilisateur")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la lecture des utilisateurs", e);
        }
        return list;
    }

    @Override
    public void update(Utilisateur u) throws BibliothequeException {
        String sql = "UPDATE utilisateur SET nom=?, prenom=?, email=? WHERE id=?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setLong(4, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la modification de l'utilisateur", e);
        }
    }

    @Override
    public void delete(Long id) throws BibliothequeException {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        try (Connection c = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BibliothequeException("Erreur lors de la suppression de l'utilisateur", e);
        }
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        return new Utilisateur(rs.getLong("id"), rs.getString("nom"), rs.getString("prenom"),
                rs.getString("email"), rs.getDate("date_inscription"));
    }
}
