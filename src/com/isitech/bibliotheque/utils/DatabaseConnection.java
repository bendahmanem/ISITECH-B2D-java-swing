package com.isitech.bibliotheque.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final Properties properties = new Properties();
    
    static {
        loadProperties();
    }
    
    private static void loadProperties() {
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (input == null) {
                System.err.println("Impossible de trouver le fichier database.properties");
                System.err.println("Configuration par défaut utilisée");
                setDefaultProperties();
                return;
            }
            
            properties.load(input);
            
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement des propriétés: " + e.getMessage());
            setDefaultProperties();
        }
    }
    
    private static void setDefaultProperties() {
        properties.setProperty("db.url", "jdbc:mariadb://localhost:3306/bibliotheque_isitech");
        properties.setProperty("db.username", "root");
        properties.setProperty("db.password", "example");
        properties.setProperty("db.driver", "org.mariadb.jdbc.Driver");
    }
    
    public static Connection getConnection() throws SQLException {
        try {
            String driver = properties.getProperty("db.driver");
            Class.forName(driver);
            
            String url = properties.getProperty("db.url");
            String username = properties.getProperty("db.username");
            String password = properties.getProperty("db.password");
            
            return DriverManager.getConnection(url, username, password);
            
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL non trouvé: " + e.getMessage());
        }
    }
    
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            System.out.println("✅ Connexion à la base de données réussie!");
            System.out.println("📍 URL: " + properties.getProperty("db.url"));
            System.out.println("👤 Utilisateur: " + properties.getProperty("db.username"));
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Erreur de connexion à la base de données:");
            System.err.println("   " + e.getMessage());
            System.err.println("🔧 Vérifiez:");
            System.err.println("   - MySQL est démarré");
            System.err.println("   - Base 'bibliotheque_isitech' existe");
            System.err.println("   - Login: " + properties.getProperty("db.username"));
            System.err.println("   - Mot de passe: " + properties.getProperty("db.password"));
            return false;
        }
    }
    
    public static void closeQuietly(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    // Ignore silently
                }
            }
        }
    }
}