package com.pme.facturation.controller;

import com.pme.facturation.entity.*;
import com.pme.facturation.service.ClientService;
import com.pme.facturation.service.FactureService;
import com.pme.facturation.service.PaiementService;
import com.pme.facturation.service.PrestationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/factures")
public class FactureController {

    private final FactureService factureService;
    private final ClientService clientService;
    private final PrestationService prestationService;
    private final PaiementService paiementService;

    public FactureController(FactureService factureService, ClientService clientService,
                             PrestationService prestationService, PaiementService paiementService) {
        this.factureService = factureService;
        this.clientService = clientService;
        this.prestationService = prestationService;
        this.paiementService = paiementService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(required = false) String keyword,
                        Model model) {
        try {
            Page<Facture> factures = factureService.lister(keyword,
                    PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "dateCreation")));
            model.addAttribute("factures", factures);
        } catch (Exception e) {
            model.addAttribute("factures", Page.empty());
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "facture/liste";
    }

    @GetMapping("/impayees")
    public String impayees(Model model) {
        try {
            model.addAttribute("impayees", factureService.getImpayees());
        } catch (Exception e) {
            model.addAttribute("impayees", java.util.List.of());
            model.addAttribute("error", e.getMessage());
        }
        return "facture/impayees";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        Facture facture = new Facture();
        facture.setClient(new Client());
        LigneDocument ligne = new LigneDocument();
        ligne.setPrestation(new Prestation());
        facture.getLignes().add(ligne);
        model.addAttribute("facture", facture);
        model.addAttribute("clients", clientService.lister(null, PageRequest.of(0, 100)).getContent());
        model.addAttribute("prestations", prestationService.listerActives());
        model.addAttribute("titre", "Nouvelle facture");
        return "facture/formulaire";
    }

    @GetMapping("/depuis-devis/{devisId}")
    public String depuisDevis(@PathVariable Long devisId, RedirectAttributes ra) {
        try {
            Facture f = factureService.creerDepuisDevis(devisId);
            ra.addFlashAttribute("success", "Facture " + f.getNumero() + " créée depuis le devis.");
            return "redirect:/factures/" + f.getId();
        } catch (Exception e) {
            e.printStackTrace();
            ra.addFlashAttribute("error", "Transformation impossible : " + e.getMessage());
            return "redirect:/devis/" + devisId;
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Facture facture = factureService.trouverParId(id);
            model.addAttribute("facture", facture);
            model.addAttribute("paiement", new Paiement());
            return "facture/detail";
        } catch (Exception e) {
            e.printStackTrace();
            ra.addFlashAttribute("error", "Impossible d'ouvrir la facture : " + e.getMessage());
            return "redirect:/factures";
        }
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Facture facture = factureService.trouverParId(id);
            if (facture.getClient() == null) facture.setClient(new Client());
            for (LigneDocument l : facture.getLignes()) {
                if (l.getPrestation() == null) l.setPrestation(new Prestation());
            }
            model.addAttribute("facture", facture);
            model.addAttribute("clients", clientService.lister(null, PageRequest.of(0, 100)).getContent());
            model.addAttribute("prestations", prestationService.listerActives());
            model.addAttribute("titre", "Modifier facture");
            return "facture/formulaire";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures";
        }
    }

    @PostMapping("/sauver")
    public String sauver(@ModelAttribute Facture facture, RedirectAttributes ra) {
        try {
            if (facture.getId() == null) {
                Facture saved = factureService.creer(facture);
                ra.addFlashAttribute("success", "Facture " + saved.getNumero() + " créée.");
                return "redirect:/factures/" + saved.getId();
            } else {
                factureService.modifier(facture.getId(), facture);
                ra.addFlashAttribute("success", "Facture modifiée.");
                return "redirect:/factures/" + facture.getId();
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/factures";
        }
    }

    @PostMapping("/{id}/emettre")
    public String emettre(@PathVariable Long id, RedirectAttributes ra) {
        try {
            factureService.emettre(id);
            ra.addFlashAttribute("success", "Facture émise.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/factures/" + id;
    }

    @PostMapping("/{id}/paiement")
    public String ajouterPaiement(@PathVariable Long id, @ModelAttribute Paiement paiement, RedirectAttributes ra) {
        try {
            paiementService.enregistrer(id, paiement);
            ra.addFlashAttribute("success", "Paiement enregistré.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/factures/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            factureService.supprimer(id);
            ra.addFlashAttribute("success", "Facture supprimée.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/factures";
    }
}
