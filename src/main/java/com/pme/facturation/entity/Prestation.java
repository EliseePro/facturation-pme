package com.pme.facturation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "prestations")
public class Prestation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le libellé est obligatoire")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String libelle;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Le tarif unitaire est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le tarif doit être positif")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifUnitaire;

    @Size(max = 20)
    private String unite = "unité"; // m2, m3, jour, forfait...

    private boolean actif = true;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    public Prestation() {}

    public Prestation(String libelle, String description, BigDecimal tarifUnitaire) {
        this.libelle = libelle;
        this.description = description;
        this.tarifUnitaire = tarifUnitaire;
    }

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getTarifUnitaire() { return tarifUnitaire; }
    public void setTarifUnitaire(BigDecimal tarifUnitaire) { this.tarifUnitaire = tarifUnitaire; }

    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
