package com.isitech.bibliotheque.view.panels;

import com.isitech.bibliotheque.model.dao.EtudiantDAO;
import com.isitech.bibliotheque.model.entities.Etudiant;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EtudiantPanel extends JPanel {
    private EtudiantDAO etudiantDAO;
    private JTable tableEtudiants;
    private DefaultTableModel tableModel;
    private JTextField txtNumero, txtNom, txtPrenom, txtEmail, txtTelephone;
    private JComboBox<Etudiant.Niveau> cmbNiveau;
    private JTextField txtRecherche;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnRechercher, btnActualiser;
    
    public EtudiantPanel() {
        etudiantDAO = new EtudiantDAO();
        initializeComponents();
        setupLayout();
        loadEtudiants();
        setupEventListeners();
    }
    
    private void initializeComponents() {
        String[] colonnes = {"ID", "Numéro", "Nom", "Prénom", "Email", "Téléphone", "Niveau", "Date Inscription", "Actif"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableEtudiants = new JTable(tableModel);
        tableEtudiants.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableEtudiants.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tableEtudiants.getSelectedRow();
                if (selectedRow >= 0) {
                    loadEtudiantToForm(selectedRow);
                }
            }
        });
        
        txtNumero = new JTextField(15);
        txtNom = new JTextField(15);
        txtPrenom = new JTextField(15);
        txtEmail = new JTextField(20);
        txtTelephone = new JTextField(15);
        cmbNiveau = new JComboBox<>(Etudiant.Niveau.values());
        txtRecherche = new JTextField(20);
        
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnRechercher = new JButton("Rechercher");
        btnActualiser = new JButton("Actualiser");
        
        btnModifier.setEnabled(false);
        btnSupprimer.setEnabled(false);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel panelFormulaire = createFormPanel();
        JPanel panelRecherche = createSearchPanel();
        JPanel panelBoutons = createButtonPanel();
        
        JPanel panelHaut = new JPanel(new BorderLayout());
        panelHaut.add(panelRecherche, BorderLayout.NORTH);
        panelHaut.add(panelFormulaire, BorderLayout.CENTER);
        panelHaut.add(panelBoutons, BorderLayout.SOUTH);
        
        add(panelHaut, BorderLayout.NORTH);
        add(new JScrollPane(tableEtudiants), BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Informations Étudiant"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Numéro Étudiant:"), gbc);
        gbc.gridx = 1; panel.add(txtNumero, gbc);
        
        gbc.gridx = 2; panel.add(new JLabel("Nom:"), gbc);
        gbc.gridx = 3; panel.add(txtNom, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Prénom:"), gbc);
        gbc.gridx = 1; panel.add(txtPrenom, gbc);
        
        gbc.gridx = 2; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; panel.add(txtEmail, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Téléphone:"), gbc);
        gbc.gridx = 1; panel.add(txtTelephone, gbc);
        
        gbc.gridx = 2; panel.add(new JLabel("Niveau:"), gbc);
        gbc.gridx = 3; panel.add(cmbNiveau, gbc);
        
        return panel;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche"));
        
        panel.add(new JLabel("Rechercher par nom/prénom:"));
        panel.add(txtRecherche);
        panel.add(btnRechercher);
        panel.add(btnActualiser);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        
        return panel;
    }
    
    private void setupEventListeners() {
        btnAjouter.addActionListener(e -> ajouterEtudiant());
        btnModifier.addActionListener(e -> modifierEtudiant());
        btnSupprimer.addActionListener(e -> supprimerEtudiant());
        btnRechercher.addActionListener(e -> rechercherEtudiants());
        btnActualiser.addActionListener(e -> {
            loadEtudiants();
            clearForm();
        });
        
        txtRecherche.addActionListener(e -> rechercherEtudiants());
    }
    
    private void loadEtudiants() {
        try {
            tableModel.setRowCount(0);
            List<Etudiant> etudiants = etudiantDAO.listerTousLesEtudiants();
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Etudiant etudiant : etudiants) {
                Object[] row = {
                    etudiant.getId(),
                    etudiant.getNumeroEtudiant(),
                    etudiant.getNom(),
                    etudiant.getPrenom(),
                    etudiant.getEmail(),
                    etudiant.getTelephone(),
                    etudiant.getNiveau(),
                    etudiant.getDateInscription().format(formatter),
                    etudiant.isActif() ? "Oui" : "Non"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des étudiants: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadEtudiantToForm(int selectedRow) {
        try {
            int id = (Integer) tableModel.getValueAt(selectedRow, 0);
            Etudiant etudiant = etudiantDAO.rechercherParId(id);
            
            if (etudiant != null) {
                txtNumero.setText(etudiant.getNumeroEtudiant());
                txtNom.setText(etudiant.getNom());
                txtPrenom.setText(etudiant.getPrenom());
                txtEmail.setText(etudiant.getEmail());
                txtTelephone.setText(etudiant.getTelephone());
                cmbNiveau.setSelectedItem(etudiant.getNiveau());
                
                btnModifier.setEnabled(true);
                btnSupprimer.setEnabled(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement de l'étudiant: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void ajouterEtudiant() {
        if (validerFormulaire()) {
            try {
                Etudiant etudiant = new Etudiant();
                remplirEtudiantFromForm(etudiant);
                
                if (etudiantDAO.existeNumeroEtudiant(etudiant.getNumeroEtudiant())) {
                    JOptionPane.showMessageDialog(this, "Ce numéro étudiant existe déjà!", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (etudiantDAO.existeEmail(etudiant.getEmail())) {
                    JOptionPane.showMessageDialog(this, "Cet email existe déjà!", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                etudiantDAO.creerEtudiant(etudiant);
                loadEtudiants();
                clearForm();
                JOptionPane.showMessageDialog(this, "Étudiant ajouté avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout de l'étudiant: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void modifierEtudiant() {
        int selectedRow = tableEtudiants.getSelectedRow();
        if (selectedRow >= 0 && validerFormulaire()) {
            try {
                int id = (Integer) tableModel.getValueAt(selectedRow, 0);
                Etudiant etudiant = etudiantDAO.rechercherParId(id);
                
                if (etudiant != null) {
                    remplirEtudiantFromForm(etudiant);
                    etudiantDAO.mettreAJourEtudiant(etudiant);
                    loadEtudiants();
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Étudiant modifié avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la modification de l'étudiant: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void supprimerEtudiant() {
        int selectedRow = tableEtudiants.getSelectedRow();
        if (selectedRow >= 0) {
            int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Êtes-vous sûr de vouloir supprimer cet étudiant?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirmation == JOptionPane.YES_OPTION) {
                try {
                    int id = (Integer) tableModel.getValueAt(selectedRow, 0);
                    etudiantDAO.supprimerEtudiant(id);
                    loadEtudiants();
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Étudiant supprimé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression de l'étudiant: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void rechercherEtudiants() {
        String recherche = txtRecherche.getText().trim();
        if (recherche.isEmpty()) {
            loadEtudiants();
            return;
        }
        
        try {
            tableModel.setRowCount(0);
            List<Etudiant> etudiants = etudiantDAO.rechercherParNom(recherche);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Etudiant etudiant : etudiants) {
                Object[] row = {
                    etudiant.getId(),
                    etudiant.getNumeroEtudiant(),
                    etudiant.getNom(),
                    etudiant.getPrenom(),
                    etudiant.getEmail(),
                    etudiant.getTelephone(),
                    etudiant.getNiveau(),
                    etudiant.getDateInscription().format(formatter),
                    etudiant.isActif() ? "Oui" : "Non"
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la recherche: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validerFormulaire() {
        if (txtNumero.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le numéro étudiant est obligatoire!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtNumero.requestFocus();
            return false;
        }
        
        if (txtNom.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtNom.requestFocus();
            return false;
        }
        
        if (txtPrenom.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le prénom est obligatoire!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtPrenom.requestFocus();
            return false;
        }
        
        if (txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "L'email est obligatoire!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtEmail.requestFocus();
            return false;
        }
        
        if (!txtEmail.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "Format d'email invalide!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtEmail.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void remplirEtudiantFromForm(Etudiant etudiant) {
        etudiant.setNumeroEtudiant(txtNumero.getText().trim());
        etudiant.setNom(txtNom.getText().trim());
        etudiant.setPrenom(txtPrenom.getText().trim());
        etudiant.setEmail(txtEmail.getText().trim());
        etudiant.setTelephone(txtTelephone.getText().trim());
        etudiant.setNiveau((Etudiant.Niveau) cmbNiveau.getSelectedItem());
    }
    
    private void clearForm() {
        txtNumero.setText("");
        txtNom.setText("");
        txtPrenom.setText("");
        txtEmail.setText("");
        txtTelephone.setText("");
        cmbNiveau.setSelectedIndex(0);
        txtRecherche.setText("");
        
        btnModifier.setEnabled(false);
        btnSupprimer.setEnabled(false);
        tableEtudiants.clearSelection();
    }
}