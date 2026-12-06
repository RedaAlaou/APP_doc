package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class DifferentielDAO {

    // Récupère les IDs des différentiels déjà liés à une carte
    public List<Integer> findDifferentielIds(int carteId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT differentiel_id FROM carte_differentiel WHERE carte_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, carteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt("differentiel_id"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return ids;
    }

    // Supprime tous les différentiels d'une carte puis relie les nouveaux
    public void saveDifferentiels(int carteId, List<Integer> differentielIds) {
        // Supprimer les anciens liens
        String sqlDelete = "DELETE FROM carte_differentiel WHERE carte_id=?";
        // Insérer les nouveaux liens
        String sqlInsert = "INSERT IGNORE INTO carte_differentiel(carte_id, differentiel_id) VALUES(?,?)";

        try (Connection c = DBConnection.getConnection()) {
            // Supprimer
            try (PreparedStatement ps = c.prepareStatement(sqlDelete)) {
                ps.setInt(1, carteId);
                ps.executeUpdate();
            }
            // Insérer
            if (differentielIds != null && !differentielIds.isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement(sqlInsert)) {
                    for (int diffId : differentielIds) {
                        // Ne pas lier une carte à elle-même
                        if (diffId != carteId) {
                            ps.setInt(1, carteId);
                            ps.setInt(2, diffId);
                            ps.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
 // Récupère tous les liens différentiels des cartes d'une spécialité
    public List<int[]> findBySpecialite(int specialiteId) {
        List<int[]> liens = new ArrayList<>();
        String sql = "SELECT cd.carte_id, cd.differentiel_id " +
                     "FROM carte_differentiel cd " +
                     "INNER JOIN carte_medicale cm ON cd.carte_id = cm.id " +
                     "WHERE cm.specialite_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liens.add(new int[]{
                        rs.getInt("carte_id"),
                        rs.getInt("differentiel_id")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liens;
    }

    // Récupère tous les liens différentiels de toutes les cartes
    public List<int[]> findAll() {
        List<int[]> liens = new ArrayList<>();
        String sql = "SELECT carte_id, differentiel_id FROM carte_differentiel";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liens.add(new int[]{
                        rs.getInt("carte_id"),
                        rs.getInt("differentiel_id")
                    });
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liens;
    }
}
