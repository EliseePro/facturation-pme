package com.pme.facturation.controller;

import com.pme.facturation.entity.*;
import com.pme.facturation.service.ClientService;
import com.pme.facturation.service.DevisService;
import com.pme.facturation.service.PrestationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/devis")
public class DevisController {

    private final DevisService devisService;
    private final ClientService clientService;
    private final PrestationService prestationService;

    public DevisController(DevisService devisService, ClientService clientService, PrestationService prestationService) {
        this.devisService = devisService;
        this.clientService = clientService;
        this.prestationService = prestationService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(required = false) String keyword,
                        Model model) {
        Page<Devis> devis = devisService.lister(keyword, PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "dateCreation")));
        model.addAttribute("devisPage", devis);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "devis/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        Devis devis = new Devis();
        devis.setClient(new Client());
        LigneDocument ligne = new LigneDocument();
        ligne.setPrestation(new Prestation());
        devis.getLignes().add(ligne);
        model.addAttribute("devis", devis);
        model.addAttribute("clients", clientService.lister(null, PageRequest.of(0, 100)).getContent());
        model.addAttribute("prestations", prestationService.listerActives());
        model.addAttribute("titre", "Nouveau devis");
        return "devis/formulaire";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("devis", devisService.trouverParId(id));
        return "devis/detail";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        Devis devis = devisService.trouverParId(id);
        model.addAttribute("devis", devis);
        model.addAttribute("clients", clientService.lister(null, PageRequest.of(0, 100)).getContent());
        model.addAttribute("prestations", prestationService.listerActives());
        model.addAttribute("titre", "Modifier devis " + devis.getNumero());
        return "devis/formulaire";
    }

    @PostMapping("/sauver")
    public String sauver(@ModelAttribute Devis devis, BindingResult result,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("clients", clientService.lister(null, PageRequest.of(0, 100)).getContent());
            model.addAttribute("prestations", prestationService.listerActives());
            model.addAttribute("titre", "Devis");
            return "devis/formulaire";
        }
        if (devis.getId() == null) {
            Devis saved = devisService.creer(devis);
            ra.addFlashAttribute("success", "Devis " + saved.getNumero() + " créé.");
            return "redirect:/devis/" + saved.getId();
        } else {
            devisService.modifier(devis.getId(), devis);
            ra.addFlashAttribute("success", "Devis modifié.");
            return "redirect:/devis/" + devis.getId();
        }
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutDevis statut, RedirectAttributes ra) {
        devisService.changerStatut(id, statut);
        ra.addFlashAttribute("success", "Statut mis à jour.");
        return "redirect:/devis/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        devisService.supprimer(id);
        ra.addFlashAttribute("success", "Devis supprimé.");
        return "redirect:/devis";
    }
}
