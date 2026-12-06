package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

public class QuestionQCMDAO {

    public List<QuestionQCM> findByCarteId(int carteId) {
        List<QuestionQCM> liste = new ArrayList<>();
        String sql = "SELECT * FROM question_qcm WHERE carte_id=? ORDER BY id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, carteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuestionQCM q = mapQuestion(rs);
                    q.setChoix(findChoixByQuestion(q.getId(), c));
                    liste.add(q);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<QuestionQCM> findBySpecialiteId(int specialiteId) {
        List<QuestionQCM> liste = new ArrayList<>();
        String sql = "SELECT q.* FROM question_qcm q " +
                     "INNER JOIN carte_medicale c ON q.carte_id = c.id " +
                     "WHERE c.specialite_id = ? ORDER BY q.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuestionQCM q = mapQuestion(rs);
                    q.setChoix(findChoixByQuestion(q.getId(), c));
                    liste.add(q);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public QuestionQCM findById(int questionId) {
        String sql = "SELECT * FROM question_qcm WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    QuestionQCM q = mapQuestion(rs);
                    q.setChoix(findChoixByQuestion(q.getId(), c));
                    return q;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void save(QuestionQCM question) {
        String sqlQ = "INSERT INTO question_qcm(carte_id, enonce, image_path) VALUES(?,?,?)";
        String sqlC = "INSERT INTO choix_reponse(question_id, texte, bonne_reponse) VALUES(?,?,?)";
        try (Connection c = DBConnection.getConnection()) {
            int questionId;
            try (PreparedStatement ps = c.prepareStatement(sqlQ, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, question.getCarteId());
                ps.setString(2, question.getEnonce());
                ps.setString(3, question.getImagePath());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) return;
                    questionId = keys.getInt(1);
                }
            }
            if (question.getChoix() != null) {
                try (PreparedStatement ps = c.prepareStatement(sqlC)) {
                    for (ChoixReponse choix : question.getChoix()) {
                        if (choix.getTexte() != null && !choix.getTexte().trim().isEmpty()) {
                            ps.setInt(1, questionId);
                            ps.setString(2, choix.getTexte().trim());
                            ps.setInt(3, choix.isBonneReponse() ? 1 : 0);
                            ps.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ✅ Mettre à jour une question et ses choix
    public void update(QuestionQCM question) {
        String sqlQ       = "UPDATE question_qcm SET enonce=?, image_path=? WHERE id=?";
        String sqlDelChoix = "DELETE FROM choix_reponse WHERE question_id=?";
        String sqlC       = "INSERT INTO choix_reponse(question_id, texte, bonne_reponse) VALUES(?,?,?)";
        try (Connection c = DBConnection.getConnection()) {
            // Mettre à jour l'énoncé et l'image
            try (PreparedStatement ps = c.prepareStatement(sqlQ)) {
                ps.setString(1, question.getEnonce());
                ps.setString(2, question.getImagePath());
                ps.setInt(3, question.getId());
                ps.executeUpdate();
            }
            // Supprimer les anciens choix
            try (PreparedStatement ps = c.prepareStatement(sqlDelChoix)) {
                ps.setInt(1, question.getId());
                ps.executeUpdate();
            }
            // Insérer les nouveaux choix
            if (question.getChoix() != null) {
                try (PreparedStatement ps = c.prepareStatement(sqlC)) {
                    for (ChoixReponse choix : question.getChoix()) {
                        if (choix.getTexte() != null && !choix.getTexte().trim().isEmpty()) {
                            ps.setInt(1, question.getId());
                            ps.setString(2, choix.getTexte().trim());
                            ps.setInt(3, choix.isBonneReponse() ? 1 : 0);
                            ps.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int questionId) {
        String sql = "DELETE FROM question_qcm WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void deleteBySpecialite(int specialiteId) {
        String sql = "DELETE q FROM question_qcm q " +
                     "INNER JOIN carte_medicale c ON q.carte_id = c.id " +
                     "WHERE c.specialite_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countBySpecialite(int specialiteId) {
        String sql = "SELECT COUNT(*) FROM question_qcm q " +
                     "INNER JOIN carte_medicale c ON q.carte_id = c.id " +
                     "WHERE c.specialite_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM question_qcm";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private QuestionQCM mapQuestion(ResultSet rs) throws SQLException {
        QuestionQCM q = new QuestionQCM();
        q.setId(rs.getInt("id"));
        q.setCarteId(rs.getInt("carte_id"));
        q.setEnonce(rs.getString("enonce"));
        q.setImagePath(rs.getString("image_path"));
        return q;
    }

    private List<ChoixReponse> findChoixByQuestion(int questionId, Connection c) throws SQLException {
        List<ChoixReponse> liste = new ArrayList<>();
        String sql = "SELECT * FROM choix_reponse WHERE question_id=? ORDER BY id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChoixReponse cr = new ChoixReponse();
                    cr.setId(rs.getInt("id"));
                    cr.setQuestionId(rs.getInt("question_id"));
                    cr.setTexte(rs.getString("texte"));
                    cr.setBonneReponse(rs.getInt("bonne_reponse") == 1);
                    liste.add(cr);
                }
            }
        }
        return liste;
    }
}