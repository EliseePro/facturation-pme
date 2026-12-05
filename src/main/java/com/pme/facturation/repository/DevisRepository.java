package com.pme.facturation.repository;

import com.pme.facturation.entity.Devis;
import com.pme.facturation.entity.StatutDevis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DevisRepository extends JpaRepository<Devis, Long> {

    Optional<Devis> findByNumero(String numero);

    @EntityGraph(attributePaths = {"lignes", "client"})
    @Query("SELECT d FROM Devis d WHERE d.id = :id")
    Optional<Devis> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT d FROM Devis d WHERE " +
           "LOWER(d.numero) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.client.nom) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Devis> search(@Param("keyword") String keyword, Pageable pageable);

    Page<Devis> findByStatut(StatutDevis statut, Pageable pageable);

    @Query("SELECT COUNT(d) FROM Devis d WHERE YEAR(d.dateDevis) = :annee")
    long countByAnnee(@Param("annee") int annee);

    @Query("SELECT MAX(d.numero) FROM Devis d WHERE d.numero LIKE CONCAT('DEV-', :annee, '-%')")
    String findLastNumeroForYear(@Param("annee") String annee);
}