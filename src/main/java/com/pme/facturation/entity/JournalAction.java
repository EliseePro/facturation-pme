package com.pme.facturation.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "journal_actions")
public class JournalAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String utilisateur;

    @Column(nullable = false, length = 100)
    private String action; // CREATION, MODIFICATION, SUPPRESSION, EMISSION, PAIEMENT...

    @Column(nullable = false, length = 100)
    private String entite; // Client, Devis, Facture...

    private Long entiteId;

    @Column(length = 500)
    private String details;

    @Column(nullable = false)
    private LocalDateTime dateAction = LocalDateTime.now();

    public JournalAction() {}

    public JournalAction(String utilisateur, String action, String entite, Long entiteId, String details) {
        this.utilisateur = utilisateur;
        this.action = action;
        this.entite = entite;
        this.entiteId = entiteId;
        this.details = details;
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUtilisateur() { return utilisateur; }
    public void setUtilisateur(String utilisateur) { this.utilisateur = utilisateur; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntite() { return entite; }
    public void setEntite(String entite) { this.entite = entite; }

    public Long getEntiteId() { return entiteId; }
    public void setEntiteId(Long entiteId) { this.entiteId = entiteId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getDateAction() { return dateAction; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }
}
