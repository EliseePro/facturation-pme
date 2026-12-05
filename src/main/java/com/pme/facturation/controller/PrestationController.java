package com.pme.facturation.controller;

import com.pme.facturation.entity.Prestation;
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
@RequestMapping("/prestations")
public class PrestationController {

    private final PrestationService prestationService;

    public PrestationController(PrestationService prestationService) {
        this.prestationService = prestationService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(required = false) String keyword,
                        Model model) {
        Page<Prestation> prestations = prestationService.lister(keyword, PageRequest.of(page, size, Sort.by("libelle")));
        model.addAttribute("prestations", prestations);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "prestation/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        model.addAttribute("prestation", new Prestation());
        model.addAttribute("titre", "Nouvelle prestation");
        return "prestation/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        model.addAttribute("prestation", prestationService.trouverParId(id));
        model.addAttribute("titre", "Modifier prestation");
        return "prestation/formulaire";
    }

    @PostMapping("/sauver")
    public String sauver(@Valid @ModelAttribute Prestation prestation, BindingResult result,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("titre", prestation.getId() == null ? "Nouvelle prestation" : "Modifier prestation");
            return "prestation/formulaire";
        }
        if (prestation.getId() == null) {
            prestationService.creer(prestation);
            ra.addFlashAttribute("success", "Prestation créée.");
        } else {
            prestationService.modifier(prestation.getId(), prestation);
            ra.addFlashAttribute("success", "Prestation modifiée.");
        }
        return "redirect:/prestations";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        prestationService.supprimer(id);
        ra.addFlashAttribute("success", "Prestation supprimée.");
        return "redirect:/prestations";
    }
}
