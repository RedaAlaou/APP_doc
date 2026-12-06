package model;

import java.security.MessageDigest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class PersonneDAO {

    public List<Personne> findAllPersonnel() {
        List<Personne> liste = new ArrayList<>();
        String sql = "SELECT * FROM personne ORDER BY role, nom, prenom";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public List<Personne> findAllEnseignants() {
        List<Personne> liste = new ArrayList<>();
        String sql = "SELECT * FROM personne WHERE role='enseignant' ORDER BY nom, prenom";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    public Personne findById(int id) {
        String sql = "SELECT * FROM personne WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Personne findByEmailAndPassword(String email, String motDePasse) {
        String sql = "SELECT * FROM personne WHERE email=? AND mot_de_passe=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hasher(motDePasse));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void save(Personne p) {
        String sql = "INSERT INTO personne(nom,prenom,email,telephone,mot_de_passe,role,specialite,branche) " +
                     "VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getTelephone());
            ps.setString(5, hasher(p.getMotDePasse()));
            ps.setString(6, p.getRole() != null ? p.getRole() : "enseignant");
            ps.setString(7, p.getSpecialite());
            ps.setString(8, p.getBranche());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void update(Personne p) {
        String sql = "UPDATE personne SET nom=?,prenom=?,email=?,telephone=?,role=?,specialite=?,branche=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getTelephone());
            ps.setString(5, p.getRole() != null ? p.getRole() : "enseignant");
            ps.setString(6, p.getSpecialite());
            ps.setString(7, p.getBranche());
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updatePassword(int personneId, String nouveauMdp) {
        String sql = "UPDATE personne SET mot_de_passe=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hasher(nouveauMdp));
            ps.setInt(2, personneId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean updateOwnPassword(int personneId, String ancienMdp, String nouveauMdp) {
        String sqlCheck = "SELECT id FROM personne WHERE id=? AND mot_de_passe=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlCheck)) {
            ps.setInt(1, personneId);
            ps.setString(2, hasher(ancienMdp));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }
        updatePassword(personneId, nouveauMdp);
        return true;
    }

    // ✅ Supprimer enseignant ET toutes ses cartes (+ QCM en cascade)
    public void deleteAvecCartes(int id) {
        String sqlCartes  = "DELETE FROM carte_medicale WHERE enseignant_id=?";
        String sqlPersonne = "DELETE FROM personne WHERE id=?";
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlCartes)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(sqlPersonne)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ✅ Supprimer enseignant SANS supprimer ses cartes (détachement)
    public void deleteSansCartes(int id) {
        String sqlDetacher  = "UPDATE carte_medicale SET enseignant_id=NULL WHERE enseignant_id=?";
        String sqlPersonne  = "DELETE FROM personne WHERE id=?";
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlDetacher)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(sqlPersonne)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ✅ Suppression simple (admin sans cartes)
    public void delete(int id) {
        String sql = "DELETE FROM personne WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static String hasher(String mdp) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(mdp.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return mdp;
        }
    }

    private Personne mapRow(ResultSet rs) throws SQLException {
        Personne p = new Personne();
        p.setId(rs.getInt("id"));
        p.setNom(rs.getString("nom"));
        p.setPrenom(rs.getString("prenom"));
        p.setEmail(rs.getString("email"));
        p.setTelephone(rs.getString("telephone"));
        p.setMotDePasse(rs.getString("mot_de_passe"));
        p.setRole(rs.getString("role"));
        p.setSpecialite(rs.getString("specialite"));
        p.setBranche(rs.getString("branche"));
        return p;
    }
}