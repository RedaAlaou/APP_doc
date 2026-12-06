package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class CarteDAO {

    private static final String SELECT_BASE =
        "SELECT cm.*, s.nom AS specialite_nom FROM carte_medicale cm " +
        "JOIN specialite s ON cm.specialite_id = s.id ";

    public List<CarteMedicale> findAll() {
        List<CarteMedicale> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT_BASE + "ORDER BY cm.nom")) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<CarteMedicale> findByEnseignant(int enseignantId) {
        List<CarteMedicale> liste = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE cm.enseignant_id=? ORDER BY cm.nom";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<CarteMedicale> findBySpecialite(int specialiteId) {
        List<CarteMedicale> liste = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE cm.specialite_id=? ORDER BY cm.nom";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, specialiteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public CarteMedicale findById(int id) {
        String sql = SELECT_BASE + "WHERE cm.id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<CarteMedicale> findDifferentiels(int carteId) {
        List<CarteMedicale> liste = new ArrayList<>();
        String sql = SELECT_BASE +
                     "JOIN carte_differentiel cd ON cm.id=cd.differentiel_id " +
                     "WHERE cd.carte_id=? ORDER BY cm.nom";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, carteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public void save(CarteMedicale carte) {
        String sql = "INSERT INTO carte_medicale(" +
                     "enseignant_id, specialite_id, nom, categorie, appareil, localisation, " +
                     "fonction, contexte, definition, signes_cliniques, pieges, resume) " +
                     "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,    carte.getEnseignantId());
            ps.setInt(2,    carte.getSpecialiteId());
            ps.setString(3, carte.getNom());
            ps.setString(4, carte.getCategorie());
            ps.setString(5, carte.getAppareil());
            ps.setString(6, carte.getLocalisation());
            ps.setString(7, carte.getFonction());
            ps.setString(8, carte.getContexte());
            ps.setString(9, carte.getDefinition());
            ps.setString(10, carte.getSignesCliniques());
            ps.setString(11, carte.getPieges());
            ps.setString(12, carte.getResume());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void update(CarteMedicale carte) {
        String sql = "UPDATE carte_medicale SET " +
                     "specialite_id=?, nom=?, categorie=?, appareil=?, localisation=?, " +
                     "fonction=?, contexte=?, definition=?, signes_cliniques=?, pieges=?, resume=? " +
                     "WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,    carte.getSpecialiteId());
            ps.setString(2, carte.getNom());
            ps.setString(3, carte.getCategorie());
            ps.setString(4, carte.getAppareil());
            ps.setString(5, carte.getLocalisation());
            ps.setString(6, carte.getFonction());
            ps.setString(7, carte.getContexte());
            ps.setString(8, carte.getDefinition());
            ps.setString(9, carte.getSignesCliniques());
            ps.setString(10, carte.getPieges());
            ps.setString(11, carte.getResume());
            ps.setInt(12,   carte.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM carte_medicale WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private CarteMedicale mapRow(ResultSet rs) throws SQLException {
        CarteMedicale c = new CarteMedicale();
        c.setId(rs.getInt("id"));
        c.setEnseignantId(rs.getInt("enseignant_id"));
        c.setSpecialiteId(rs.getInt("specialite_id"));
        c.setSpecialiteNom(rs.getString("specialite_nom"));
        c.setNom(rs.getString("nom"));
        c.setCategorie(rs.getString("categorie"));
        c.setAppareil(rs.getString("appareil"));
        c.setLocalisation(rs.getString("localisation"));
        c.setFonction(rs.getString("fonction"));
        c.setContexte(rs.getString("contexte"));
        c.setDefinition(rs.getString("definition"));
        c.setSignesCliniques(rs.getString("signes_cliniques"));
        c.setPieges(rs.getString("pieges"));
        c.setResume(rs.getString("resume"));
        return c;
    }
}
