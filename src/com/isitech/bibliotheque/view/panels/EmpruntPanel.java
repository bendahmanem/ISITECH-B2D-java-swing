package com.isitech.bibliotheque.view.panels;

import com.isitech.bibliotheque.model.dao.EmpruntDAO;
import com.isitech.bibliotheque.model.dao.LivreDAO;
import com.isitech.bibliotheque.model.dao.EtudiantDAO;
import com.isitech.bibliotheque.model.entities.Emprunt;
import com.isitech.bibliotheque.model.entities.Livre;
import com.isitech.bibliotheque.model.entities.Etudiant;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EmpruntPanel extends JPanel {
    private EmpruntDAO empruntDAO;
    private LivreDAO livreDAO;
    private EtudiantDAO etudiantDAO;
    private JTable tableEmprunts;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbLivres, cmbEtudiants;
    private JTextField txtDateRetourPrevue, txtCommentaire;
    private JComboBox<Emprunt.Statut> cmbStatut;
    private JButton btnEmprunter, btnRetourner, btnActualiser;
    
    public EmpruntPanel() {
        empruntDAO = new EmpruntDAO();
        livreDAO = new LivreDAO();
        etudiantDAO = new EtudiantDAO();
        initializeComponents();
        setupLayout();
        loadEmprunts();
        setupEventListeners();
    }
    
    private void initializeComponents() {
        String[] colonnes = {"ID", "Livre", "Étudiant", "Date Emprunt", "Date Retour Prévue", "Date Retour Réelle", "Statut", "Commentaire"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableEmprunts = new JTable(tableModel);
        tableEmprunts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        cmbLivres = new JComboBox<>();
        cmbEtudiants = new JComboBox<>();
        loadCombos();
        
        txtDateRetourPrevue = new JTextField(15);
        txtCommentaire = new JTextField(20);
        cmbStatut = new JComboBox<>(Emprunt.Statut.values());
        
        btnEmprunter = new JButton("Emprunter");
        btnRetourner = new JButton("Retourner");
        btnActualiser = new JButton("Actualiser");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel panelFormulaire = createFormPanel();
        JPanel panelBoutons = createButtonPanel();
        
        JPanel panelHaut = new JPanel(new BorderLayout());
        panelHaut.add(panelFormulaire, BorderLayout.CENTER);
        panelHaut.add(panelBoutons, BorderLayout.SOUTH);
        
        add(panelHaut, BorderLayout.NORTH);
        add(new JScrollPane(tableEmprunts), BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Gestion des Emprunts"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Livre:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; panel.add(cmbLivres, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; panel.add(new JLabel("Étudiant:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; panel.add(cmbEtudiants, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; panel.add(new JLabel("Date retour prévue (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1; panel.add(txtDateRetourPrevue, gbc);
        
        gbc.gridx = 2; panel.add(new JLabel("Statut:"), gbc);
        gbc.gridx = 3; panel.add(cmbStatut, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Commentaire:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; panel.add(txtCommentaire, gbc);
        
        // Défaut: 2 semaines à partir d'aujourd'hui
        txtDateRetourPrevue.setText(LocalDate.now().plusWeeks(2).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(btnEmprunter);
        panel.add(btnRetourner);
        panel.add(btnActualiser);
        
        return panel;
    }
    
    private void setupEventListeners() {
        btnEmprunter.addActionListener(e -> emprunterLivre());
        btnRetourner.addActionListener(e -> retournerLivre());
        btnActualiser.addActionListener(e -> {
            loadEmprunts();
            loadCombos();
        });
    }
    
    private void loadCombos() {
        try {
            cmbLivres.removeAllItems();
            cmbEtudiants.removeAllItems();
            
            // Livres disponibles
            List<Livre> livresDisponibles = livreDAO.rechercherLivresDisponibles();
            for (Livre livre : livresDisponibles) {
                cmbLivres.addItem(livre.getId() + " - " + livre.getTitre() + " (" + livre.getAuteur() + ")");
            }
            
            // Tous les étudiants actifs
            List<Etudiant> etudiants = etudiantDAO.listerTousLesEtudiants();
            for (Etudiant etudiant : etudiants) {
                if (etudiant.isActif()) {
                    cmbEtudiants.addItem(etudiant.getId() + " - " + etudiant.getNomComplet() + " (" + etudiant.getNumeroEtudiant() + ")");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des données: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadEmprunts() {
        try {
            tableModel.setRowCount(0);
            List<Emprunt> emprunts = empruntDAO.listerTousLesEmprunts();
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Emprunt emprunt : emprunts) {
                Livre livre = livreDAO.rechercherParId(emprunt.getLivreId());
                Etudiant etudiant = etudiantDAO.rechercherParId(emprunt.getEtudiantId());
                
                Object[] row = {
                    emprunt.getId(),
                    livre != null ? livre.getTitre() : "Livre introuvable",
                    etudiant != null ? etudiant.getNomComplet() : "Étudiant introuvable",
                    emprunt.getDateEmprunt().format(formatter),
                    emprunt.getDateRetourPrevue().format(formatter),
                    emprunt.getDateRetourReelle() != null ? emprunt.getDateRetourReelle().format(formatter) : "",
                    emprunt.getStatut(),
                    emprunt.getCommentaire() != null ? emprunt.getCommentaire() : ""
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des emprunts: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void emprunterLivre() {
        if (cmbLivres.getSelectedItem() == null || cmbEtudiants.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un livre et un étudiant!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            String livreSelection = (String) cmbLivres.getSelectedItem();
            String etudiantSelection = (String) cmbEtudiants.getSelectedItem();
            
            int livreId = Integer.parseInt(livreSelection.split(" - ")[0]);
            int etudiantId = Integer.parseInt(etudiantSelection.split(" - ")[0]);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate dateRetour = LocalDate.parse(txtDateRetourPrevue.getText(), formatter);
            
            if (dateRetour.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "La date de retour ne peut pas être dans le passé!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Vérifier si le livre est déjà emprunté
            if (empruntDAO.aEmpruntEnCours(etudiantId, livreId)) {
                JOptionPane.showMessageDialog(this, "Cet étudiant a déjà emprunté ce livre!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Emprunt emprunt = new Emprunt(livreId, etudiantId, dateRetour);
            emprunt.setCommentaire(txtCommentaire.getText().trim());
            
            empruntDAO.creerEmprunt(emprunt);
            
            // Marquer le livre comme non disponible
            Livre livre = livreDAO.rechercherParId(livreId);
            if (livre != null) {
                livre.setDisponible(false);
                livreDAO.mettreAJourLivre(livre);
            }
            
            loadEmprunts();
            loadCombos();
            clearForm();
            JOptionPane.showMessageDialog(this, "Emprunt créé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création de l'emprunt: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la création de l'emprunt: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void retournerLivre() {
        int selectedRow = tableEmprunts.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un emprunt à retourner!", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            int empruntId = (Integer) tableModel.getValueAt(selectedRow, 0);
            Emprunt emprunt = empruntDAO.rechercherParId(empruntId);
            
            if (emprunt == null) {
                JOptionPane.showMessageDialog(this, "Emprunt introuvable!", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (emprunt.getStatut() == Emprunt.Statut.RETOURNE) {
                JOptionPane.showMessageDialog(this, "Ce livre a déjà été retourné!", "Information", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            emprunt.setDateRetourReelle(LocalDate.now());
            emprunt.setStatut(Emprunt.Statut.RETOURNE);
            empruntDAO.mettreAJourEmprunt(emprunt);
            
            // Marquer le livre comme disponible
            Livre livre = livreDAO.rechercherParId(emprunt.getLivreId());
            if (livre != null) {
                livre.setDisponible(true);
                livreDAO.mettreAJourLivre(livre);
            }
            
            loadEmprunts();
            loadCombos();
            JOptionPane.showMessageDialog(this, "Livre retourné avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du retour du livre: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearForm() {
        txtDateRetourPrevue.setText(LocalDate.now().plusWeeks(2).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtCommentaire.setText("");
        cmbStatut.setSelectedIndex(0);
        if (cmbLivres.getItemCount() > 0) {
            cmbLivres.setSelectedIndex(0);
        }
        if (cmbEtudiants.getItemCount() > 0) {
            cmbEtudiants.setSelectedIndex(0);
        }
    }
}