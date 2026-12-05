package com.pme.facturation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "devis")
public class Devis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20)
    private String numero; // DEV-AAAA-NNNN

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "client_id", nullable = false)
    @NotNull(message = "Le client est obligatoire")
    private Client client;

    @Column(nullable = false)
    private LocalDate dateDevis = LocalDate.now();

    private LocalDate dateValidite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDevis statut = StatutDevis.BROUILLON;

    @Column(length = 500)
    private String notes;

    @OneToMany(mappedBy = "devis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LigneDocument> lignes = new ArrayList<>();

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "cree_par")
    private String creePar;

    public Devis() {}

    public void ajouterLigne(LigneDocument ligne) {
        lignes.add(ligne);
        ligne.setDevis(this);
    }

    public void supprimerLigne(LigneDocument ligne) {
        lignes.remove(ligne);
        ligne.setDevis(null);
    }

    public BigDecimal getTotalHT() {
        return lignes.stream()
                .map(LigneDocument::getMontantHT)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalTVA() {
        return lignes.stream()
                .map(LigneDocument::getMontantTVA)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalTTC() {
        return getTotalHT().add(getTotalTVA());
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public LocalDate getDateDevis() { return dateDevis; }
    public void setDateDevis(LocalDate dateDevis) { this.dateDevis = dateDevis; }

    public LocalDate getDateValidite() { return dateValidite; }
    public void setDateValidite(LocalDate dateValidite) { this.dateValidite = dateValidite; }

    public StatutDevis getStatut() { return statut; }
    public void setStatut(StatutDevis statut) { this.statut = statut; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<LigneDocument> getLignes() { return lignes; }
    public void setLignes(List<LigneDocument> lignes) { this.lignes = lignes; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public String getCreePar() { return creePar; }
    public void setCreePar(String creePar) { this.creePar = creePar; }
}
