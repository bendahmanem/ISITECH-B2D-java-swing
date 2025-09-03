package com.isitech.bibliotheque.model.dao;

import com.isitech.bibliotheque.model.entities.Emprunt;
import com.isitech.bibliotheque.utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpruntDAO {
    
    public void creerEmprunt(Emprunt emprunt) throws SQLException {
        String sql = "INSERT INTO emprunts (livre_id, etudiant_id, date_emprunt, date_retour_prevue, statut, commentaire) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, emprunt.getLivreId());
            stmt.setInt(2, emprunt.getEtudiantId());
            stmt.setDate(3, Date.valueOf(emprunt.getDateEmprunt()));
            stmt.setDate(4, Date.valueOf(emprunt.getDateRetourPrevue()));
            stmt.setString(5, emprunt.getStatut().name());
            stmt.setString(6, emprunt.getCommentaire());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        emprunt.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }
    
    public List<Emprunt> listerTousLesEmprunts() throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts ORDER BY date_emprunt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }
        }
        
        return emprunts;
    }
    
    public Emprunt rechercherParId(int id) throws SQLException {
        String sql = "SELECT * FROM emprunts WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmprunt(rs);
                }
            }
        }
        
        return null;
    }
    
    public List<Emprunt> rechercherParEtudiant(int etudiantId) throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE etudiant_id = ? ORDER BY date_emprunt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, etudiantId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    emprunts.add(mapResultSetToEmprunt(rs));
                }
            }
        }
        
        return emprunts;
    }
    
    public List<Emprunt> rechercherParLivre(int livreId) throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE livre_id = ? ORDER BY date_emprunt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, livreId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    emprunts.add(mapResultSetToEmprunt(rs));
                }
            }
        }
        
        return emprunts;
    }
    
    public List<Emprunt> rechercherEmpruntsEnCours() throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE statut = 'EN_COURS' ORDER BY date_emprunt DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }
        }
        
        return emprunts;
    }
    
    public List<Emprunt> rechercherEmpruntsEnRetard() throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE (statut = 'EN_RETARD' OR (statut = 'EN_COURS' AND date_retour_prevue < CURDATE())) ORDER BY date_retour_prevue ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }
        }
        
        return emprunts;
    }
    
    public List<Emprunt> rechercherEmpruntsRetournes() throws SQLException {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE statut = 'RETOURNE' ORDER BY date_retour_reelle DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }
        }
        
        return emprunts;
    }
    
    public void mettreAJourEmprunt(Emprunt emprunt) throws SQLException {
        String sql = "UPDATE emprunts SET livre_id=?, etudiant_id=?, date_emprunt=?, date_retour_prevue=?, date_retour_reelle=?, statut=?, commentaire=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, emprunt.getLivreId());
            stmt.setInt(2, emprunt.getEtudiantId());
            stmt.setDate(3, Date.valueOf(emprunt.getDateEmprunt()));
            stmt.setDate(4, Date.valueOf(emprunt.getDateRetourPrevue()));
            
            if (emprunt.getDateRetourReelle() != null) {
                stmt.setDate(5, Date.valueOf(emprunt.getDateRetourReelle()));
            } else {
                stmt.setNull(5, Types.DATE);
            }
            
            stmt.setString(6, emprunt.getStatut().name());
            stmt.setString(7, emprunt.getCommentaire());
            stmt.setInt(8, emprunt.getId());
            
            stmt.executeUpdate();
        }
    }
    
    public void supprimerEmprunt(int id) throws SQLException {
        String sql = "DELETE FROM emprunts WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    public boolean aEmpruntEnCours(int etudiantId, int livreId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM emprunts WHERE etudiant_id = ? AND livre_id = ? AND statut = 'EN_COURS'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, etudiantId);
            stmt.setInt(2, livreId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    public Emprunt getEmpruntEnCoursParLivre(int livreId) throws SQLException {
        String sql = "SELECT * FROM emprunts WHERE livre_id = ? AND statut = 'EN_COURS' LIMIT 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, livreId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmprunt(rs);
                }
            }
        }
        
        return null;
    }
    
    public void mettreAJourStatutsRetard() throws SQLException {
        String sql = "UPDATE emprunts SET statut = 'EN_RETARD' WHERE statut = 'EN_COURS' AND date_retour_prevue < CURDATE()";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Mis à jour " + rowsUpdated + " emprunt(s) en retard");
            }
        }
    }
    
    private Emprunt mapResultSetToEmprunt(ResultSet rs) throws SQLException {
        Emprunt emprunt = new Emprunt();
        emprunt.setId(rs.getInt("id"));
        emprunt.setLivreId(rs.getInt("livre_id"));
        emprunt.setEtudiantId(rs.getInt("etudiant_id"));
        
        Date dateEmprunt = rs.getDate("date_emprunt");
        if (dateEmprunt != null) {
            emprunt.setDateEmprunt(dateEmprunt.toLocalDate());
        }
        
        Date dateRetourPrevue = rs.getDate("date_retour_prevue");
        if (dateRetourPrevue != null) {
            emprunt.setDateRetourPrevue(dateRetourPrevue.toLocalDate());
        }
        
        Date dateRetourReelle = rs.getDate("date_retour_reelle");
        if (dateRetourReelle != null) {
            emprunt.setDateRetourReelle(dateRetourReelle.toLocalDate());
        }
        
        String statutStr = rs.getString("statut");
        if (statutStr != null) {
            emprunt.setStatut(Emprunt.Statut.valueOf(statutStr));
        }
        
        emprunt.setCommentaire(rs.getString("commentaire"));
        
        return emprunt;
    }
}