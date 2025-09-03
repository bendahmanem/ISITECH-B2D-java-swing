package com.isitech.bibliotheque.test;

import com.isitech.bibliotheque.utils.DatabaseConnection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("🔌 Test de connexion à la base de données MySQL...");
        System.out.println("════════════════════════════════════════════════");
        
        boolean connected = DatabaseConnection.testConnection();
        
        if (connected) {
            System.out.println("🎉 Connexion réussie! La base de données est accessible.");
        } else {
            System.out.println("❌ Connexion échouée. Vérifiez votre configuration.");
            System.out.println("\n📋 Checklist :");
            System.out.println("   ☐ MySQL est-il démarré ?");
            System.out.println("   ☐ La base 'bibliotheque_isitech' existe-t-elle ?");
            System.out.println("   ☐ L'utilisateur 'root' avec mot de passe 'example' est-il correct ?");
            System.out.println("   ☐ Le serveur MySQL écoute-t-il sur le port 3306 ?");
        }
        
        System.out.println("════════════════════════════════════════════════");
    }
}