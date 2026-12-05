package com.pme.facturation.repository;

import com.pme.facturation.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Query("SELECT c FROM Client c WHERE " +
           "LOWER(c.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.telephone) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.ville) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Client> search(@Param("keyword") String keyword, Pageable pageable);

    Page<Client> findByActifTrue(Pageable pageable);
}
