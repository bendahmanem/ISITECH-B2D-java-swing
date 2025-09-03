package com.isitech.bibliotheque.view.panels;

import com.isitech.bibliotheque.model.dao.LivreDAO;
import com.isitech.bibliotheque.model.entities.Livre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LivrePanel extends JPanel {
    private LivreDAO livreDAO;
    private JTable tableLivres;
    private DefaultTableModel tableModel;
    private JTextField txtTitre, txtAuteur, txtIsbn, txtAnnee, txtGenre, txtNombrePages;
    private JCheckBox chkDisponible;
    private JTextField txtRecherche;
    private JComboBox<String> cmbTypeRecherche;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnRechercher, btnActualiser;
    
    public LivrePanel() {
        livreDAO = new LivreDAO();
        initializeComponents();
        setupLayout();
        loadLivres();
        setupEventListeners();
    }
    
    private void initializeComponents() {
        String[] colonnes = {"ID", "Titre", "Auteur", "ISBN", "Année", "Genre", "Pages", "Disponible", "Date Ajout"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLivres = new JTable(tableModel);
        tableLivres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableLivres.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tableLivres.getSelectedRow();
                if (selectedRow >= 0) {
                    loadLivreToForm(selectedRow);
                }
            }
        });
        
        txtTitre = new JTextField(20);
        txtAuteur = new JTextField(20);
        txtIsbn = new JTextField(15);
        txtAnnee = new JTextField(10);
        txtGenre = new JTextField(15);
        txtNombrePages = new JTextField(10);
        chkDisponible = new JCheckBox("Disponible", true);
        
        txtRecherche = new JTextField(20);
        cmbTypeRecherche = new JComboBox<>(new String[]{"Titre", "Auteur", "Genre"});
        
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
        add(new JScrollPane(tableLivres), BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Informations Livre"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Titre:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; panel.add(txtTitre, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; panel.add(new JLabel("Auteur:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; panel.add(txtAuteur, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; panel.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 1; panel.add(txtIsbn, gbc);
        
        gbc.gridx = 2; panel.add(new JLabel("Année:"), gbc);
        gbc.gridx = 3; panel.add(txtAnnee, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Genre:"), gbc);
        gbc.gridx = 1; panel.add(txtGenre, gbc);
        
        gbc.gridx = 2; panel.add(new JLabel("Nb Pages:"), gbc);
        gbc.gridx = 3; panel.add(txtNombrePages, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(chkDisponible, gbc);
        
        return panel;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche"));
        
        panel.add(new JLabel("Rechercher par:"));
        panel.add(cmbTypeRecherche);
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
        btnAjouter.addActionListener(e -> ajouterLivre());
        btnModifier.addActionListener(e -> modifierLivre());
        btnSupprimer.addActionListener(e -> supprimerLivre());
        btnRechercher.addActionListener(e -> rechercherLivres());
        btnActualiser.addActionListener(e -> {
            loadLivres();
            clearForm();
        });
        
        txtRecherche.addActionListener(e -> rechercherLivres());
    }
    
    private void loadLivres() {
        try {
            tableModel.setRowCount(0);
            List<Livre> livres = livreDAO.listerTousLesLivres();
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Livre livre : livres) {
                Object[] row = {
                    livre.getId(),
                    livre.getTitre(),
                    livre.getAuteur(),
                    livre.getIsbn(),
                    livre.getAnneePublication(),
                    livre.getGenre(),
                    livre.getNombrePages(),
                    livre.isDisponible() ? "Oui" : "Non",
                    livre.getDateAjout() != null ? livre.getDateAjout().format(formatter) : ""
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des livres: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadLivreToForm(int selectedRow) {
        try {
            int id = (Integer) tableModel.getValueAt(selectedRow, 0);
            Livre livre = livreDAO.rechercherParId(id);
            
            if (livre != null) {
                txtTitre.setText(livre.getTitre());
                txtAuteur.setText(livre.getAuteur());
                txtIsbn.setText(livre.getIsbn());
                txtAnnee.setText(String.valueOf(livre.getAnneePublication()));
                txtGenre.setText(livre.getGenre());
                txtNombrePages.setText(String.valueOf(livre.getNombrePages()));
                chkDisponible.setSelected(livre.isDisponible());
                
                btnModifier.setEnabled(true);
                btnSupprimer.setEnabled(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement du livre: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void ajouterLivre() {
        if (validerFormulaire()) {
            try {
                Livre livre = new Livre();
                remplirLivreFromForm(livre);
                
                if (livre.getIsbn() != null && !livre.getIsbn().isEmpty() && 
                    livreDAO.existeIsbn(livre.getIsbn())) {
                    JOptionPane.showMessageDialog(this, "Un livre avec cet ISBN existe déjà!", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                livreDAO.creerLivre(livre);
                loadLivres();
                clearForm();
                JOptionPane.showMessageDialog(this, "Livre ajouté avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout du livre: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void modifierLivre() {
        int selectedRow = tableLivres.getSelectedRow();
        if (selectedRow >= 0 && validerFormulaire()) {
            try {
                int id = (Integer) tableModel.getValueAt(selectedRow, 0);
                Livre livre = livreDAO.rechercherParId(id);
                
                if (livre != null) {
                    remplirLivreFromForm(livre);
                    livreDAO.mettreAJourLivre(livre);
                    loadLivres();
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Livre modifié avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la modification du livre: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void supprimerLivre() {
        int selectedRow = tableLivres.getSelectedRow();
        if (selectedRow >= 0) {
            int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Êtes-vous sûr de vouloir supprimer ce livre?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirmation == JOptionPane.YES_OPTION) {
                try {
                    int id = (Integer) tableModel.getValueAt(selectedRow, 0);
                    livreDAO.supprimerLivre(id);
                    loadLivres();
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Livre supprimé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression du livre: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void rechercherLivres() {
        String recherche = txtRecherche.getText().trim();
        if (recherche.isEmpty()) {
            loadLivres();
            return;
        }
        
        try {
            tableModel.setRowCount(0);
            List<Livre> livres;
            
            String typeRecherche = (String) cmbTypeRecherche.getSelectedItem();
            switch (typeRecherche) {
                case "Titre":
                    livres = livreDAO.rechercherParTitre(recherche);
                    break;
                case "Auteur":
                    livres = livreDAO.rechercherParAuteur(recherche);
                    break;
                case "Genre":
                    livres = livreDAO.rechercherParGenre(recherche);
                    break;
                default:
                    livres = livreDAO.rechercherParTitre(recherche);
                    break;
            }
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            
            for (Livre livre : livres) {
                Object[] row = {
                    livre.getId(),
                    livre.getTitre(),
                    livre.getAuteur(),
                    livre.getIsbn(),
                    livre.getAnneePublication(),
                    livre.getGenre(),
                    livre.getNombrePages(),
                    livre.isDisponible() ? "Oui" : "Non",
                    livre.getDateAjout() != null ? livre.getDateAjout().format(formatter) : ""
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la recherche: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validerFormulaire() {
        if (txtTitre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le titre est obligatoire!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtTitre.requestFocus();
            return false;
        }
        
        if (txtAuteur.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "L'auteur est obligatoire!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtAuteur.requestFocus();
            return false;
        }
        
        try {
            int annee = Integer.parseInt(txtAnnee.getText().trim());
            if (annee < 1000 || annee > 2030) {
                JOptionPane.showMessageDialog(this, "L'année doit être entre 1000 et 2030!", "Erreur", JOptionPane.ERROR_MESSAGE);
                txtAnnee.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "L'année doit être un nombre valide!", "Erreur", JOptionPane.ERROR_MESSAGE);
            txtAnnee.requestFocus();
            return false;
        }
        
        if (!txtNombrePages.getText().trim().isEmpty()) {
            try {
                int pages = Integer.parseInt(txtNombrePages.getText().trim());
                if (pages <= 0) {
                    JOptionPane.showMessageDialog(this, "Le nombre de pages doit être positif!", "Erreur", JOptionPane.ERROR_MESSAGE);
                    txtNombrePages.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Le nombre de pages doit être un nombre valide!", "Erreur", JOptionPane.ERROR_MESSAGE);
                txtNombrePages.requestFocus();
                return false;
            }
        }
        
        return true;
    }
    
    private void remplirLivreFromForm(Livre livre) {
        livre.setTitre(txtTitre.getText().trim());
        livre.setAuteur(txtAuteur.getText().trim());
        livre.setIsbn(txtIsbn.getText().trim());
        livre.setAnneePublication(Integer.parseInt(txtAnnee.getText().trim()));
        livre.setGenre(txtGenre.getText().trim());
        
        if (!txtNombrePages.getText().trim().isEmpty()) {
            livre.setNombrePages(Integer.parseInt(txtNombrePages.getText().trim()));
        }
        
        livre.setDisponible(chkDisponible.isSelected());
    }
    
    private void clearForm() {
        txtTitre.setText("");
        txtAuteur.setText("");
        txtIsbn.setText("");
        txtAnnee.setText("");
        txtGenre.setText("");
        txtNombrePages.setText("");
        chkDisponible.setSelected(true);
        txtRecherche.setText("");
        
        btnModifier.setEnabled(false);
        btnSupprimer.setEnabled(false);
        tableLivres.clearSelection();
    }
}