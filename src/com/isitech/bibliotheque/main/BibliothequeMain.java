package com.isitech.bibliotheque.main;

import com.isitech.bibliotheque.view.MainWindow;

import javax.swing.*;

public class BibliothequeMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            MainWindow mainWindow = new MainWindow();
            mainWindow.showWindow();
            //DatabaseConnection.testConnection();

        });
    }
}