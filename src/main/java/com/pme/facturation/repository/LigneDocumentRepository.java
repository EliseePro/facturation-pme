package com.pme.facturation.repository;

import com.pme.facturation.entity.LigneDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneDocumentRepository extends JpaRepository<LigneDocument, Long> {
}
