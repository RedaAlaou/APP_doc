package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;


 
public class BrancheDAO {
 
    public List<Branche> findAll() {
        List<Branche> liste = new ArrayList<>();
        String sql = "SELECT * FROM branche ORDER BY nom";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }
 
    public Branche findById(int id) {
        String sql = "SELECT * FROM branche WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
 
    public void save(Branche b) {
        String sql = "INSERT INTO branche(nom, icone) VALUES(?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getNom());
            ps.setString(2, b.getIcone());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
 
    public void update(Branche b) {
        String sql = "UPDATE branche SET nom=?, icone=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getNom());
            ps.setString(2, b.getIcone());
            ps.setInt(3, b.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
 
    public void delete(int id) {
        String sql = "DELETE FROM branche WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
 
    private Branche mapRow(ResultSet rs) throws SQLException {
        Branche b = new Branche();
        b.setId(rs.getInt("id"));
        b.setNom(rs.getString("nom"));
        b.setIcone(rs.getString("icone"));
        return b;
    }
}