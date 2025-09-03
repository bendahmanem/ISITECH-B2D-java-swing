package com.isitech.bibliotheque.model.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Etudiant {
    private int id;
    private String numeroEtudiant;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private Niveau niveau;
    private LocalDate dateInscription;
    private boolean actif;
    private LocalDateTime dateCreation;
    
    public enum Niveau {
        L1, L2, L3, M1, M2
    }
    
    public Etudiant() {
        this.actif = true;
        this.dateCreation = LocalDateTime.now();
        this.dateInscription = LocalDate.now();
    }
    
    public Etudiant(String numeroEtudiant, String nom, String prenom, String email, Niveau niveau) {
        this();
        this.numeroEtudiant = numeroEtudiant;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.niveau = niveau;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNumeroEtudiant() { return numeroEtudiant; }
    public void setNumeroEtudiant(String numeroEtudiant) { this.numeroEtudiant = numeroEtudiant; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    
    public Niveau getNiveau() { return niveau; }
    public void setNiveau(Niveau niveau) { this.niveau = niveau; }
    
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }
    
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    
    public String getNomComplet() {
        return prenom + " " + nom;
    }
    
    @Override
    public String toString() {
        return String.format("%s - %s (%s)", numeroEtudiant, getNomComplet(), niveau);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Etudiant etudiant = (Etudiant) obj;
        return id == etudiant.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}