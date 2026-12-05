package com.pme.facturation.controller;

import com.pme.facturation.entity.Facture;
import com.pme.facturation.entity.StatutFacture;
import com.pme.facturation.repository.ClientRepository;
import com.pme.facturation.repository.DevisRepository;
import com.pme.facturation.repository.FactureRepository;
import com.pme.facturation.service.FactureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Controller
public class DashboardController {

    private final ClientRepository clientRepository;
    private final DevisRepository devisRepository;
    private final FactureRepository factureRepository;
    private final FactureService factureService;

    public DashboardController(ClientRepository clientRepository, DevisRepository devisRepository,
                               FactureRepository factureRepository, FactureService factureService) {
        this.clientRepository = clientRepository;
        this.devisRepository = devisRepository;
        this.factureRepository = factureRepository;
        this.factureService = factureService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        try {
            factureService.mettreAJourStatuts();
        } catch (Exception ignored) {
        }

        long nbClients = 0;
        long nbDevis = 0;
        long nbFactures = 0;
        long nbFacturesEmises = 0;
        long nbFacturesEnRetard = 0;
        long nbFacturesPayees = 0;
        BigDecimal totalImpaye = BigDecimal.ZERO;
        List<Facture> impayees = Collections.emptyList();

        try {
            nbClients = clientRepository.count();
            nbDevis = devisRepository.count();
            nbFactures = factureRepository.count();
            impayees = factureService.getImpayees();
            totalImpaye = impayees.stream()
                    .map(f -> {
                        try {
                            return f.getResteAPayer();
                        } catch (Exception e) {
                            return BigDecimal.ZERO;
                        }
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            nbFacturesEmises = factureRepository.findByStatut(StatutFacture.EMISE,
                    org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
            nbFacturesEnRetard = factureRepository.findByStatut(StatutFacture.EN_RETARD,
                    org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
            nbFacturesPayees = factureRepository.findByStatut(StatutFacture.PAYEE,
                    org.springframework.data.domain.Pageable.unpaged()).getTotalElements();
        } catch (Exception ignored) {
        }

        model.addAttribute("nbClients", nbClients);
        model.addAttribute("nbDevis", nbDevis);
        model.addAttribute("nbFactures", nbFactures);
        model.addAttribute("totalImpaye", totalImpaye);
        model.addAttribute("nbFacturesEmises", nbFacturesEmises);
        model.addAttribute("nbFacturesEnRetard", nbFacturesEnRetard);
        model.addAttribute("nbFacturesPayees", nbFacturesPayees);
        model.addAttribute("impayees", impayees.size() > 5 ? impayees.subList(0, 5) : impayees);

        return "dashboard/index";
    }
}
