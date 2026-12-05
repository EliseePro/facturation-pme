package com.pme.facturation.service;

import com.pme.facturation.entity.Facture;
import com.pme.facturation.entity.Paiement;
import com.pme.facturation.entity.StatutFacture;
import com.pme.facturation.exception.BusinessException;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.FactureRepository;
import com.pme.facturation.repository.PaiementRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final FactureRepository factureRepository;
    private final JournalService journalService;

    public PaiementService(PaiementRepository paiementRepository, FactureRepository factureRepository,
                           JournalService journalService) {
        this.paiementRepository = paiementRepository;
        this.factureRepository = factureRepository;
        this.journalService = journalService;
    }

    public List<Paiement> listerParFacture(Long factureId) {
        return paiementRepository.findByFactureId(factureId);
    }

    public Paiement enregistrer(Long factureId, Paiement paiement) {
        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new ResourceNotFoundException("Facture non trouvée : " + factureId));

        if (facture.getStatut() == StatutFacture.BROUILLON) {
            throw new BusinessException("Impossible d'enregistrer un paiement sur une facture en brouillon.");
        }
        if (facture.getStatut() == StatutFacture.PAYEE) {
            throw new BusinessException("Cette facture est déjà entièrement payée.");
        }

        BigDecimal reste = facture.getResteAPayer();
        if (paiement.getMontant().compareTo(reste) > 0) {
            throw new BusinessException("Le montant du paiement (" + paiement.getMontant() +
                    ") dépasse le reste à payer (" + reste + ").");
        }

        paiement.setFacture(facture);
        paiement.setEnregistrePar(getCurrentUsername());
        Paiement saved = paiementRepository.save(paiement);

        // Mise à jour du statut si entièrement payée
        facture.getPaiements().add(saved);
        if (facture.getResteAPayer().compareTo(BigDecimal.ZERO) <= 0) {
            facture.setStatut(StatutFacture.PAYEE);
            factureRepository.save(facture);
        }

        journalService.logger("PAIEMENT", "Facture", factureId,
                "Paiement de " + saved.getMontant() + " FCFA sur " + facture.getNumero());
        return saved;
    }

    public void supprimer(Long id) {
        Paiement p = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé : " + id));
        Facture facture = p.getFacture();
        if (facture.getStatut() == StatutFacture.PAYEE) {
            facture.setStatut(StatutFacture.EMISE);
        }
        paiementRepository.delete(p);
        journalService.logger("SUPPRESSION", "Paiement", id, "Suppression paiement sur " + facture.getNumero());
    }

    private String getCurrentUsername() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "systeme";
        }
    }
}
