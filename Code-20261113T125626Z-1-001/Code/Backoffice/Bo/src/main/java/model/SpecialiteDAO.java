package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class SpecialiteDAO {

    private static final String SELECT_BASE =
        "SELECT s.*, b.nom AS branche_nom FROM specialite s " +
        "JOIN branche b ON s.branche_id = b.id ";

    public List<Specialite> findAll() {
        List<Specialite> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT_BASE + "ORDER BY b.nom, s.nom")) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Specialite> findByBranche(int brancheId) {
        List<Specialite> liste = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE s.branche_id=? ORDER BY s.nom";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, brancheId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Specialite findById(int id) {
        String sql = SELECT_BASE + "WHERE s.id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void save(Specialite s) {
        String sql = "INSERT INTO specialite(nom, icone, description, branche_id) VALUES(?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getIcone());
            ps.setString(3, s.getDescription());
            ps.setInt(4,    s.getBrancheId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void update(Specialite s) {
        String sql = "UPDATE specialite SET nom=?, icone=?, description=?, branche_id=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getIcone());
            ps.setString(3, s.getDescription());
            ps.setInt(4,    s.getBrancheId());
            ps.setInt(5,    s.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM specialite WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean updateScoreFinal(int specialiteId, double scoreFinal) {
        String sql = "UPDATE specialite SET score_final = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, scoreFinal);
            ps.setInt(2, specialiteId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Specialite mapRow(ResultSet rs) throws SQLException {
        Specialite s = new Specialite();
        s.setId(rs.getInt("id"));
        s.setNom(rs.getString("nom"));
        s.setIcone(rs.getString("icone"));
        s.setDescription(rs.getString("description"));
        s.setBrancheId(rs.getInt("branche_id"));
        s.setBrancheNom(rs.getString("branche_nom"));
        // score_final peut être null si pas encore défini
        double scoreFinal = rs.getDouble("score_final");
        if (!rs.wasNull()) s.setScoreFinal(scoreFinal);
        return s;
    }
}