package com.isitech.bibliotheque.model.entities;

import java.time.LocalDate;

public class Emprunt {
    private int id;
    private int livreId;
    private int etudiantId;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;
    private Statut statut;
    private String commentaire;
    
    public enum Statut {
        EN_COURS, RETOURNE, EN_RETARD
    }
    
    public Emprunt() {
        this.dateEmprunt = LocalDate.now();
        this.statut = Statut.EN_COURS;
    }
    
    public Emprunt(int livreId, int etudiantId, LocalDate dateRetourPrevue) {
        this();
        this.livreId = livreId;
        this.etudiantId = etudiantId;
        this.dateRetourPrevue = dateRetourPrevue;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }
    
    public int getEtudiantId() { return etudiantId; }
    public void setEtudiantId(int etudiantId) { this.etudiantId = etudiantId; }
    
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }
    
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }
    
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
    
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    
    public boolean isEnRetard() {
        return statut == Statut.EN_RETARD || 
               (statut == Statut.EN_COURS && LocalDate.now().isAfter(dateRetourPrevue));
    }
    
    @Override
    public String toString() {
        return String.format("Emprunt %d - Livre: %d, Étudiant: %d (%s)", 
                           id, livreId, etudiantId, statut);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Emprunt emprunt = (Emprunt) obj;
        return id == emprunt.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}