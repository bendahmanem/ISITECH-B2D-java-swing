package com.isitech.bibliotheque.model.dao;

import com.isitech.bibliotheque.model.entities.Livre;
import com.isitech.bibliotheque.utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivreDAO {
    
    public void creerLivre(Livre livre) throws SQLException {
        String sql = "INSERT INTO livres (titre, auteur, isbn, annee_publication, genre, nombre_pages, disponible) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getIsbn());
            stmt.setInt(4, livre.getAnneePublication());
            stmt.setString(5, livre.getGenre());
            stmt.setInt(6, livre.getNombrePages());
            stmt.setBoolean(7, livre.isDisponible());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        livre.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }
    
    public List<Livre> listerTousLesLivres() throws SQLException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres ORDER BY titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }
        }
        
        return livres;
    }
    
    public Livre rechercherParId(int id) throws SQLException {
        String sql = "SELECT * FROM livres WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToLivre(rs);
                }
            }
        }
        
        return null;
    }
    
    public List<Livre> rechercherParTitre(String titre) throws SQLException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE titre LIKE ? ORDER BY titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + titre + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livres.add(mapResultSetToLivre(rs));
                }
            }
        }
        
        return livres;
    }
    
    public List<Livre> rechercherParAuteur(String auteur) throws SQLException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE auteur LIKE ? ORDER BY titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + auteur + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livres.add(mapResultSetToLivre(rs));
                }
            }
        }
        
        return livres;
    }
    
    public List<Livre> rechercherParGenre(String genre) throws SQLException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE genre LIKE ? ORDER BY titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + genre + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    livres.add(mapResultSetToLivre(rs));
                }
            }
        }
        
        return livres;
    }
    
    public List<Livre> rechercherLivresDisponibles() throws SQLException {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE disponible = true ORDER BY titre";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }
        }
        
        return livres;
    }
    
    public void mettreAJourLivre(Livre livre) throws SQLException {
        String sql = "UPDATE livres SET titre=?, auteur=?, isbn=?, annee_publication=?, genre=?, nombre_pages=?, disponible=?, date_modification=CURRENT_TIMESTAMP WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getIsbn());
            stmt.setInt(4, livre.getAnneePublication());
            stmt.setString(5, livre.getGenre());
            stmt.setInt(6, livre.getNombrePages());
            stmt.setBoolean(7, livre.isDisponible());
            stmt.setInt(8, livre.getId());
            
            stmt.executeUpdate();
        }
    }
    
    public void supprimerLivre(int id) throws SQLException {
        String sql = "DELETE FROM livres WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    public boolean existeIsbn(String isbn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM livres WHERE isbn = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, isbn);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    private Livre mapResultSetToLivre(ResultSet rs) throws SQLException {
        Livre livre = new Livre();
        livre.setId(rs.getInt("id"));
        livre.setTitre(rs.getString("titre"));
        livre.setAuteur(rs.getString("auteur"));
        livre.setIsbn(rs.getString("isbn"));
        livre.setAnneePublication(rs.getInt("annee_publication"));
        livre.setGenre(rs.getString("genre"));
        livre.setNombrePages(rs.getInt("nombre_pages"));
        livre.setDisponible(rs.getBoolean("disponible"));
        
        Timestamp dateAjout = rs.getTimestamp("date_ajout");
        if (dateAjout != null) {
            livre.setDateAjout(dateAjout.toLocalDateTime());
        }
        
        Timestamp dateModification = rs.getTimestamp("date_modification");
        if (dateModification != null) {
            livre.setDateModification(dateModification.toLocalDateTime());
        }
        
        return livre;
    }
}