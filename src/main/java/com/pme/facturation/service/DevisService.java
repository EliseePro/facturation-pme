package com.pme.facturation.service;

import com.pme.facturation.entity.*;
import com.pme.facturation.exception.BusinessException;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.DevisRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Service
@Transactional
public class DevisService {

    private final DevisRepository devisRepository;
    private final ClientService clientService;
    private final PrestationService prestationService;
    private final ParametreService parametreService;
    private final JournalService journalService;

    public DevisService(DevisRepository devisRepository, ClientService clientService,
                        PrestationService prestationService, ParametreService parametreService,
                        JournalService journalService) {
        this.devisRepository = devisRepository;
        this.clientService = clientService;
        this.prestationService = prestationService;
        this.parametreService = parametreService;
        this.journalService = journalService;
    }

    public Page<Devis> lister(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return devisRepository.search(keyword.trim(), pageable);
        }
        return devisRepository.findAll(pageable);
    }


    public Devis trouverParId(Long id) {
        Devis devis = devisRepository.findByIdWithDetails(id)
                .orElseGet(() -> devisRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Devis non trouvé avec l'id : " + id)));
        if (devis.getLignes() != null) {
            devis.getLignes().size();
        }
        return devis;
    }

    public Devis creer(Devis devis) {
        Client client = clientService.trouverParId(devis.getClient().getId());
        devis.setClient(client);
        devis.setNumero(genererNumero());
        devis.setCreePar(getCurrentUsername());
        if (devis.getDateValidite() == null) {
            devis.setDateValidite(LocalDate.now().plusDays(30));
        }
        // S'assurer que les lignes ont le taux TVA
        BigDecimal taux = parametreService.getTauxTva();
        for (LigneDocument ligne : devis.getLignes()) {
            ligne.setDevis(devis);
            if (ligne.getTauxTva() == null) {
                ligne.setTauxTva(taux);
            }
            if (ligne.getPrestation() != null && ligne.getPrestation().getId() != null) {
                Prestation p = prestationService.trouverParId(ligne.getPrestation().getId());
                ligne.setPrestation(p);
                if (ligne.getDesignation() == null || ligne.getDesignation().isBlank()) {
                    ligne.setDesignation(p.getLibelle());
                }
                if (ligne.getPrixUnitaire() == null) {
                    ligne.setPrixUnitaire(p.getTarifUnitaire());
                }
            }
        }
        Devis saved = devisRepository.save(devis);
        journalService.logger("CREATION", "Devis", saved.getId(), "Création devis " + saved.getNumero());
        return saved;
    }

    public Devis modifier(Long id, Devis details) {
        Devis devis = trouverParId(id);
        if (devis.getStatut() != StatutDevis.BROUILLON) {
            throw new BusinessException("Seul un devis en brouillon peut être modifié.");
        }
        devis.setClient(clientService.trouverParId(details.getClient().getId()));
        devis.setDateDevis(details.getDateDevis());
        devis.setDateValidite(details.getDateValidite());
        devis.setNotes(details.getNotes());
        // Remplacer les lignes
        devis.getLignes().clear();
        BigDecimal taux = parametreService.getTauxTva();
        for (LigneDocument ligne : details.getLignes()) {
            ligne.setId(null);
            ligne.setDevis(devis);
            if (ligne.getTauxTva() == null) ligne.setTauxTva(taux);
            if (ligne.getPrestation() != null && ligne.getPrestation().getId() != null) {
                Prestation p = prestationService.trouverParId(ligne.getPrestation().getId());
                ligne.setPrestation(p);
                if (ligne.getDesignation() == null || ligne.getDesignation().isBlank()) {
                    ligne.setDesignation(p.getLibelle());
                }
            }
            devis.getLignes().add(ligne);
        }
        Devis saved = devisRepository.save(devis);
        journalService.logger("MODIFICATION", "Devis", saved.getId(), "Modification devis " + saved.getNumero());
        return saved;
    }

    public void changerStatut(Long id, StatutDevis nouveauStatut) {
        Devis devis = trouverParId(id);
        devis.setStatut(nouveauStatut);
        devisRepository.save(devis);
        journalService.logger("CHANGEMENT_STATUT", "Devis", id, "Statut → " + nouveauStatut + " pour " + devis.getNumero());
    }

    public void supprimer(Long id) {
        Devis devis = trouverParId(id);
        if (devis.getStatut() != StatutDevis.BROUILLON) {
            throw new BusinessException("Seul un devis en brouillon peut être supprimé.");
        }
        devisRepository.delete(devis);
        journalService.logger("SUPPRESSION", "Devis", id, "Suppression devis " + devis.getNumero());
    }

    private String genererNumero() {
        String annee = String.valueOf(Year.now().getValue());
        String last = devisRepository.findLastNumeroForYear(annee);
        int next = 1;
        if (last != null && last.contains("-")) {
            try {
                next = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1)) + 1;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("DEV-%s-%04d", annee, next);
    }

    private String getCurrentUsername() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "systeme";
        }
    }
}
