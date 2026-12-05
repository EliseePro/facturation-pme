package com.pme.facturation.repository;

import com.pme.facturation.entity.Facture;
import com.pme.facturation.entity.StatutFacture;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    Optional<Facture> findByNumero(String numero);

    // Un seul bag à la fois pour éviter MultipleBagFetchException
    @EntityGraph(attributePaths = {"client", "lignes"})
    @Query("SELECT f FROM Facture f WHERE f.id = :id")
    Optional<Facture> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT f FROM Facture f WHERE " +
           "LOWER(f.numero) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.client.nom) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Facture> search(@Param("keyword") String keyword, Pageable pageable);

    Page<Facture> findByStatut(StatutFacture statut, Pageable pageable);

    @EntityGraph(attributePaths = {"client"})
    List<Facture> findByStatutIn(List<StatutFacture> statuts);

    @Query("SELECT f FROM Facture f WHERE f.statut = :statut AND f.dateEcheance < :today")
    List<Facture> findFacturesEnRetard(@Param("statut") StatutFacture statut, @Param("today") LocalDate today);

    @Query("SELECT COUNT(f) FROM Facture f WHERE YEAR(f.dateFacture) = :annee")
    long countByAnnee(@Param("annee") int annee);

    @Query("SELECT MAX(f.numero) FROM Facture f WHERE f.numero LIKE CONCAT('FAC-', :annee, '-%')")
    String findLastNumeroForYear(@Param("annee") String annee);
}
