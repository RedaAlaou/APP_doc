package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

/**
 * DAO pour les choix de réponses.
 * Gère les opérations CRUD sur la table choix_reponse.
 */
public class ChoixReponseDAO {

    // ===================================================
    // LIRE TOUS LES CHOIX D'UNE QUESTION
    // ===================================================
    public List<ChoixReponse> findByQuestionId(int questionId) {
        List<ChoixReponse> liste = new ArrayList<>();
        String sql = "SELECT * FROM choix_reponse WHERE question_id = ? ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ===================================================
    // AJOUTER UN CHOIX
    // ===================================================
    public void save(ChoixReponse choix) {
        String sql = "INSERT INTO choix_reponse(question_id, texte, bonne_reponse) VALUES(?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, choix.getQuestionId());
            ps.setString(2, choix.getTexte());
            ps.setInt(3, choix.isBonneReponse() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ===================================================
    // MODIFIER UN CHOIX
    // ===================================================
    public void update(ChoixReponse choix) {
        String sql = "UPDATE choix_reponse SET texte=?, bonne_reponse=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, choix.getTexte());
            ps.setInt(2, choix.isBonneReponse() ? 1 : 0);
            ps.setInt(3, choix.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ===================================================
    // SUPPRIMER UN CHOIX
    // ===================================================
    public void delete(int id) {
        String sql = "DELETE FROM choix_reponse WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ===================================================
    // SUPPRIMER TOUS LES CHOIX D'UNE QUESTION
    // ===================================================
    public void deleteByQuestionId(int questionId) {
        String sql = "DELETE FROM choix_reponse WHERE question_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ===================================================
    // CONVERSION ResultSet → ChoixReponse
    // ===================================================
    private ChoixReponse mapRow(ResultSet rs) throws SQLException {
        ChoixReponse cr = new ChoixReponse();
        cr.setId(rs.getInt("id"));
        cr.setQuestionId(rs.getInt("question_id"));
        cr.setTexte(rs.getString("texte"));
        cr.setBonneReponse(rs.getInt("bonne_reponse") == 1);
        return cr;
    }
}
