package com.pme.facturation.service;

import com.pme.facturation.entity.JournalAction;
import com.pme.facturation.repository.JournalActionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JournalService {

    private final JournalActionRepository journalRepository;

    public JournalService(JournalActionRepository journalRepository) {
        this.journalRepository = journalRepository;
    }

    @Transactional
    public void logger(String action, String entite, Long entiteId, String details) {
        String utilisateur = "systeme";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            utilisateur = auth.getName();
        }
        JournalAction ja = new JournalAction(utilisateur, action, entite, entiteId, details);
        journalRepository.save(ja);
    }

    public Page<JournalAction> lister(Pageable pageable) {
        return journalRepository.findAllByOrderByDateActionDesc(pageable);
    }
}
