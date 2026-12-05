package com.pme.facturation.service;

import com.pme.facturation.entity.*;
import com.pme.facturation.exception.BusinessException;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.FactureRepository;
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
public class FactureService {

    private final FactureRepository factureRepository;
    private final ClientService clientService;
    private final DevisService devisService;
    private final PrestationService prestationService;
    private final ParametreService parametreService;
    private final JournalService journalService;

    public FactureService(FactureRepository factureRepository, ClientService clientService,
                          DevisService devisService, PrestationService prestationService,
                          ParametreService parametreService, JournalService journalService) {
        this.factureRepository = factureRepository;
        this.clientService = clientService;
        this.devisService = devisService;
        this.prestationService = prestationService;
        this.parametreService = parametreService;
        this.journalService = journalService;
    }

    public Page<Facture> lister(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return factureRepository.search(keyword.trim(), pageable);
        }
        return factureRepository.findAll(pageable);
    }

    public Facture trouverParId(Long id) {
        Facture facture = factureRepository.findByIdWithDetails(id)
                .orElseGet(() -> factureRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Facture non trouvée avec l'id : " + id)));
        // Charge les collections dans la transaction (évite LazyInitializationException)
        if (facture.getLignes() != null) {
            facture.getLignes().size();
        }
        if (facture.getPaiements() != null) {
            facture.getPaiements().size();
        }
        if (facture.getClient() != null) {
            facture.getClient().getNom();
        }
        return facture;
    }

    public Facture creer(Facture facture) {
        Client client = clientService.trouverParId(facture.getClient().getId());
        facture.setClient(client);
        facture.setNumero(genererNumero());
        facture.setCreePar(getCurrentUsername());
        if (facture.getDateEcheance() == null) {
            facture.setDateEcheance(LocalDate.now().plusDays(30));
        }
        BigDecimal taux = parametreService.getTauxTva();
        for (LigneDocument ligne : facture.getLignes()) {
            ligne.setFacture(facture);
            if (ligne.getTauxTva() == null) ligne.setTauxTva(taux);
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
        Facture saved = factureRepository.save(facture);
        journalService.logger("CREATION", "Facture", saved.getId(), "Création facture " + saved.getNumero());
        return saved;
    }

    /** Transformation d'un devis accepté en facture (F4) */
    public Facture creerDepuisDevis(Long devisId) {
        Devis devis = devisService.trouverParId(devisId);

        // Si le devis n'est pas encore accepté, on l'accepte automatiquement
        // (facilite la démo) puis on crée la facture
        if (devis.getStatut() != StatutDevis.ACCEPTE) {
            if (devis.getStatut() == StatutDevis.REFUSE) {
                throw new BusinessException("Impossible de transformer un devis refusé.");
            }
            devis.setStatut(StatutDevis.ACCEPTE);
        }

        Facture facture = new Facture();
        facture.setClient(devis.getClient());
        facture.setDevisOrigine(devis);
        facture.setDateFacture(LocalDate.now());
        facture.setDateEcheance(LocalDate.now().plusDays(30));
        facture.setNotes("Facture générée depuis le devis " + devis.getNumero());
        facture.setCreePar(getCurrentUsername());
        facture.setNumero(genererNumero());
        facture.setStatut(StatutFacture.BROUILLON);

        BigDecimal taux = parametreService.getTauxTva();
        if (devis.getLignes() != null) {
            for (LigneDocument ld : devis.getLignes()) {
                LigneDocument nouvelle = new LigneDocument();
                nouvelle.setPrestation(ld.getPrestation());
                String des = ld.getDesignation();
                if (des == null || des.isBlank()) {
                    des = (ld.getPrestation() != null && ld.getPrestation().getLibelle() != null)
                            ? ld.getPrestation().getLibelle() : "Prestation";
                }
                nouvelle.setDesignation(des);
                nouvelle.setQuantite(ld.getQuantite() != null ? ld.getQuantite() : BigDecimal.ONE);
                nouvelle.setPrixUnitaire(ld.getPrixUnitaire() != null ? ld.getPrixUnitaire() : BigDecimal.ZERO);
                nouvelle.setTauxTva(ld.getTauxTva() != null ? ld.getTauxTva() : taux);
                facture.ajouterLigne(nouvelle);
            }
        }

        Facture saved = factureRepository.save(facture);
        journalService.logger("CREATION", "Facture", saved.getId(),
                "Facture " + saved.getNumero() + " créée depuis devis " + devis.getNumero());
        return saved;
    }

    public Facture modifier(Long id, Facture details) {
        Facture facture = trouverParId(id);
        if (!facture.isModifiable()) {
            throw new BusinessException("Une facture émise n'est plus modifiable (règle R1).");
        }
        facture.setClient(clientService.trouverParId(details.getClient().getId()));
        facture.setDateFacture(details.getDateFacture());
        facture.setDateEcheance(details.getDateEcheance());
        facture.setNotes(details.getNotes());
        facture.getLignes().clear();
        BigDecimal taux = parametreService.getTauxTva();
        for (LigneDocument ligne : details.getLignes()) {
            ligne.setId(null);
            ligne.setFacture(facture);
            if (ligne.getTauxTva() == null) ligne.setTauxTva(taux);
            if (ligne.getPrestation() != null && ligne.getPrestation().getId() != null) {
                Prestation p = prestationService.trouverParId(ligne.getPrestation().getId());
                ligne.setPrestation(p);
                if (ligne.getDesignation() == null || ligne.getDesignation().isBlank()) {
                    ligne.setDesignation(p.getLibelle());
                }
            }
            facture.getLignes().add(ligne);
        }
        Facture saved = factureRepository.save(facture);
        journalService.logger("MODIFICATION", "Facture", saved.getId(), "Modification facture " + saved.getNumero());
        return saved;
    }

    public void emettre(Long id) {
        Facture facture = trouverParId(id);
        if (facture.getStatut() != StatutFacture.BROUILLON) {
            throw new BusinessException("Seule une facture en brouillon peut être émise.");
        }
        if (facture.getLignes().isEmpty()) {
            throw new BusinessException("Impossible d'émettre une facture sans lignes.");
        }
        facture.setStatut(StatutFacture.EMISE);
        if (facture.getNumero() == null) {
            facture.setNumero(genererNumero());
        }
        factureRepository.save(facture);
        journalService.logger("EMISSION", "Facture", id, "Émission de la facture " + facture.getNumero());
    }

    public void mettreAJourStatuts() {
        // Mettre à jour les factures en retard
        List<Facture> enRetard = factureRepository.findFacturesEnRetard(StatutFacture.EMISE, LocalDate.now());
        for (Facture f : enRetard) {
            if (f.getStatut() == StatutFacture.EMISE) {
                f.setStatut(StatutFacture.EN_RETARD);
                factureRepository.save(f);
            }
        }
        // Vérifier les payées
        List<Facture> emises = factureRepository.findByStatutIn(List.of(StatutFacture.EMISE, StatutFacture.EN_RETARD));
        for (Facture f : emises) {
            if (f.getResteAPayer().compareTo(BigDecimal.ZERO) <= 0) {
                f.setStatut(StatutFacture.PAYEE);
                factureRepository.save(f);
            }
        }
    }

    public List<Facture> getImpayees() {
        return factureRepository.findByStatutIn(List.of(StatutFacture.EMISE, StatutFacture.EN_RETARD));
    }

    public void supprimer(Long id) {
        Facture facture = trouverParId(id);
        if (!facture.isModifiable()) {
            throw new BusinessException("Une facture émise ne peut pas être supprimée.");
        }
        factureRepository.delete(facture);
        journalService.logger("SUPPRESSION", "Facture", id, "Suppression facture " + facture.getNumero());
    }

    private String genererNumero() {
        String annee = String.valueOf(Year.now().getValue());
        String last = null;
        try {
            last = factureRepository.findLastNumeroForYear(annee);
        } catch (Exception ignored) {}
        int next = 1;
        if (last != null && last.contains("-")) {
            try {
                next = Integer.parseInt(last.substring(last.lastIndexOf('-') + 1)) + 1;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("FAC-%s-%04d", annee, next);
    }

    private String getCurrentUsername() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "systeme";
        }
    }
}
