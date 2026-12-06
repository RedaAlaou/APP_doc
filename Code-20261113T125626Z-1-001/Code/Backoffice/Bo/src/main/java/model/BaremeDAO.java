package model;



import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class BaremeDAO {

    // Récupérer tous les barèmes d'une spécialité
    public List<Bareme> findBySpecialite(int specialiteId) {
        List<Bareme> baremes = new ArrayList<>();
        String sql = "SELECT * FROM bareme WHERE specialite_id = ? ORDER BY nb_bonnes_reponses ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                baremes.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return baremes;
    }

    // Récupérer un barème par spécialité et nombre de bonnes réponses
    public Bareme findBySpecialiteAndNbBonnes(int specialiteId, int nbBonnes) {
        String sql = "SELECT * FROM bareme WHERE specialite_id = ? AND nb_bonnes_reponses = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            ps.setInt(2, nbBonnes);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Ajouter un barème
    public boolean insert(Bareme b) {
        String sql = "INSERT INTO bareme (specialite_id, nb_bonnes_reponses, points_bonne_reponse, " +
                     "points_mauvaise_reponse, points_bonne_non_cochee) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getSpecialiteId());
            ps.setInt(2, b.getNbBonnesReponses());
            ps.setDouble(3, b.getPointsBonneReponse());
            ps.setDouble(4, b.getPointsMauvaiseReponse());
            ps.setDouble(5, b.getPointsBonneNonCochee());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Modifier un barème existant
    public boolean update(Bareme b) {
        String sql = "UPDATE bareme SET points_bonne_reponse = ?, points_mauvaise_reponse = ?, " +
                     "points_bonne_non_cochee = ? WHERE specialite_id = ? AND nb_bonnes_reponses = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, b.getPointsBonneReponse());
            ps.setDouble(2, b.getPointsMauvaiseReponse());
            ps.setDouble(3, b.getPointsBonneNonCochee());
            ps.setInt(4, b.getSpecialiteId());
            ps.setInt(5, b.getNbBonnesReponses());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Insérer ou mettre à jour (upsert)
    public boolean upsert(Bareme b) {
        if (findBySpecialiteAndNbBonnes(b.getSpecialiteId(), b.getNbBonnesReponses()) != null) {
            return update(b);
        } else {
            return insert(b);
        }
    }

    // Supprimer tous les barèmes d'une spécialité
    public boolean deleteBySpecialite(int specialiteId) {
        String sql = "DELETE FROM bareme WHERE specialite_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Supprimer un barème spécifique
    public boolean deleteBySpecialiteAndNbBonnes(int specialiteId, int nbBonnes) {
        String sql = "DELETE FROM bareme WHERE specialite_id = ? AND nb_bonnes_reponses = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            ps.setInt(2, nbBonnes);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Mapper un ResultSet vers un objet Bareme
    private Bareme mapRow(ResultSet rs) throws SQLException {
        Bareme b = new Bareme();
        b.setId(rs.getInt("id"));
        b.setSpecialiteId(rs.getInt("specialite_id"));
        b.setNbBonnesReponses(rs.getInt("nb_bonnes_reponses"));
        b.setPointsBonneReponse(rs.getDouble("points_bonne_reponse"));
        b.setPointsMauvaiseReponse(rs.getDouble("points_mauvaise_reponse"));
        b.setPointsBonneNonCochee(rs.getDouble("points_bonne_non_cochee"));
        return b;
    }
}