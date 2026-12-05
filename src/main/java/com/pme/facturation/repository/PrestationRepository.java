package com.pme.facturation.repository;

import com.pme.facturation.entity.Prestation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PrestationRepository extends JpaRepository<Prestation, Long> {

    @Query("SELECT p FROM Prestation p WHERE " +
           "LOWER(p.libelle) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Prestation> search(@Param("keyword") String keyword, Pageable pageable);

    List<Prestation> findByActifTrue();
}
