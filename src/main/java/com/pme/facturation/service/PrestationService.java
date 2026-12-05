package com.pme.facturation.service;

import com.pme.facturation.entity.Prestation;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.PrestationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PrestationService {

    private final PrestationRepository prestationRepository;
    private final JournalService journalService;

    public PrestationService(PrestationRepository prestationRepository, JournalService journalService) {
        this.prestationRepository = prestationRepository;
        this.journalService = journalService;
    }

    public Page<Prestation> lister(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return prestationRepository.search(keyword.trim(), pageable);
        }
        return prestationRepository.findAll(pageable);
    }

    public List<Prestation> listerActives() {
        return prestationRepository.findByActifTrue();
    }

    public Prestation trouverParId(Long id) {
        return prestationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prestation non trouvée avec l'id : " + id));
    }

    public Prestation creer(Prestation prestation) {
        Prestation saved = prestationRepository.save(prestation);
        journalService.logger("CREATION", "Prestation", saved.getId(), "Création prestation : " + saved.getLibelle());
        return saved;
    }

    public Prestation modifier(Long id, Prestation details) {
        Prestation p = trouverParId(id);
        p.setLibelle(details.getLibelle());
        p.setDescription(details.getDescription());
        p.setTarifUnitaire(details.getTarifUnitaire());
        p.setUnite(details.getUnite());
        p.setActif(details.isActif());
        Prestation saved = prestationRepository.save(p);
        journalService.logger("MODIFICATION", "Prestation", saved.getId(), "Modification prestation : " + saved.getLibelle());
        return saved;
    }

    public void supprimer(Long id) {
        Prestation p = trouverParId(id);
        prestationRepository.delete(p);
        journalService.logger("SUPPRESSION", "Prestation", id, "Suppression prestation : " + p.getLibelle());
    }
}
