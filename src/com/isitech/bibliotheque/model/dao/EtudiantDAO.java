package com.isitech.bibliotheque.model.dao;

import com.isitech.bibliotheque.model.entities.Etudiant;
import com.isitech.bibliotheque.utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {
    
    public void creerEtudiant(Etudiant etudiant) throws SQLException {
        String sql = "INSERT INTO etudiants (numero_etudiant, nom, prenom, email, telephone, niveau, date_inscription, actif) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, etudiant.getNumeroEtudiant());
            stmt.setString(2, etudiant.getNom());
            stmt.setString(3, etudiant.getPrenom());
            stmt.setString(4, etudiant.getEmail());
            stmt.setString(5, etudiant.getTelephone());
            stmt.setString(6, etudiant.getNiveau().name());
            stmt.setDate(7, Date.valueOf(etudiant.getDateInscription()));
            stmt.setBoolean(8, etudiant.isActif());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        etudiant.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }
    
    public List<Etudiant> listerTousLesEtudiants() throws SQLException {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM etudiants ORDER BY nom, prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                etudiants.add(mapResultSetToEtudiant(rs));
            }
        }
        
        return etudiants;
    }
    
    public Etudiant rechercherParId(int id) throws SQLException {
        String sql = "SELECT * FROM etudiants WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEtudiant(rs);
                }
            }
        }
        
        return null;
    }
    
    public Etudiant rechercherParNumero(String numeroEtudiant) throws SQLException {
        String sql = "SELECT * FROM etudiants WHERE numero_etudiant = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, numeroEtudiant);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEtudiant(rs);
                }
            }
        }
        
        return null;
    }
    
    public List<Etudiant> rechercherParNom(String nom) throws SQLException {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM etudiants WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom, prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String pattern = "%" + nom + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    etudiants.add(mapResultSetToEtudiant(rs));
                }
            }
        }
        
        return etudiants;
    }
    
    public List<Etudiant> rechercherParNiveau(Etudiant.Niveau niveau) throws SQLException {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM etudiants WHERE niveau = ? ORDER BY nom, prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, niveau.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    etudiants.add(mapResultSetToEtudiant(rs));
                }
            }
        }
        
        return etudiants;
    }
    
    public void mettreAJourEtudiant(Etudiant etudiant) throws SQLException {
        String sql = "UPDATE etudiants SET numero_etudiant=?, nom=?, prenom=?, email=?, telephone=?, niveau=?, date_inscription=?, actif=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, etudiant.getNumeroEtudiant());
            stmt.setString(2, etudiant.getNom());
            stmt.setString(3, etudiant.getPrenom());
            stmt.setString(4, etudiant.getEmail());
            stmt.setString(5, etudiant.getTelephone());
            stmt.setString(6, etudiant.getNiveau().name());
            stmt.setDate(7, Date.valueOf(etudiant.getDateInscription()));
            stmt.setBoolean(8, etudiant.isActif());
            stmt.setInt(9, etudiant.getId());
            
            stmt.executeUpdate();
        }
    }
    
    public void supprimerEtudiant(int id) throws SQLException {
        String sql = "DELETE FROM etudiants WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    public boolean existeNumeroEtudiant(String numeroEtudiant) throws SQLException {
        String sql = "SELECT COUNT(*) FROM etudiants WHERE numero_etudiant = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, numeroEtudiant);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM etudiants WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    private Etudiant mapResultSetToEtudiant(ResultSet rs) throws SQLException {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(rs.getInt("id"));
        etudiant.setNumeroEtudiant(rs.getString("numero_etudiant"));
        etudiant.setNom(rs.getString("nom"));
        etudiant.setPrenom(rs.getString("prenom"));
        etudiant.setEmail(rs.getString("email"));
        etudiant.setTelephone(rs.getString("telephone"));
        
        String niveauStr = rs.getString("niveau");
        if (niveauStr != null) {
            etudiant.setNiveau(Etudiant.Niveau.valueOf(niveauStr));
        }
        
        Date dateInscription = rs.getDate("date_inscription");
        if (dateInscription != null) {
            etudiant.setDateInscription(dateInscription.toLocalDate());
        }
        
        etudiant.setActif(rs.getBoolean("actif"));
        
        Timestamp dateCreation = rs.getTimestamp("date_creation");
        if (dateCreation != null) {
            etudiant.setDateCreation(dateCreation.toLocalDateTime());
        }
        
        return etudiant;
    }
}