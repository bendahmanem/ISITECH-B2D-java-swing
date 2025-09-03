package com.isitech.bibliotheque.view;

import com.isitech.bibliotheque.view.panels.EtudiantPanel;
import com.isitech.bibliotheque.view.panels.LivrePanel;
import com.isitech.bibliotheque.view.panels.EmpruntPanel;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private JTabbedPane tabbedPane;
    private LivrePanel livrePanel;
    private EtudiantPanel etudiantPanel;
    private EmpruntPanel empruntPanel;
    
    public MainWindow() {
        initializeComponents();
        setupWindow();
    }
    
    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        
        livrePanel = new LivrePanel();
        etudiantPanel = new EtudiantPanel();
        empruntPanel = new EmpruntPanel();
        
        tabbedPane.addTab("📚 Livres", livrePanel);
        tabbedPane.addTab("👥 Étudiants", etudiantPanel);
        tabbedPane.addTab("📖 Emprunts", empruntPanel);
    }
    
    private void setupWindow() {
        setTitle("Système de Gestion de Bibliothèque - ISITECH");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        JLabel statusBar = new JLabel(" Prêt - Bibliothèque ISITECH");
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
        add(statusBar, BorderLayout.SOUTH);
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void showWindow() {
        setVisible(true);
    }
    
    public LivrePanel getLivrePanel() {
        return livrePanel;
    }
    
    public EtudiantPanel getEtudiantPanel() {
        return etudiantPanel;
    }
    
    public EmpruntPanel getEmpruntPanel() {
        return empruntPanel;
    }
}