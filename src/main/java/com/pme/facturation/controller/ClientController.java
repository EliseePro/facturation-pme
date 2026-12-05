package com.pme.facturation.controller;

import com.pme.facturation.entity.Client;
import com.pme.facturation.service.ClientService;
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
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        @RequestParam(required = false) String keyword,
                        @RequestParam(defaultValue = "nom") String sort,
                        Model model) {
        Page<Client> clients = clientService.lister(keyword, PageRequest.of(page, size, Sort.by(sort)));
        model.addAttribute("clients", clients);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("sort", sort);
        return "client/liste";
    }

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        model.addAttribute("client", new Client());
        model.addAttribute("titre", "Nouveau client");
        return "client/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        model.addAttribute("client", clientService.trouverParId(id));
        model.addAttribute("titre", "Modifier client");
        return "client/formulaire";
    }

    @PostMapping("/sauver")
    public String sauver(@Valid @ModelAttribute Client client, BindingResult result,
                         RedirectAttributes ra, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("titre", client.getId() == null ? "Nouveau client" : "Modifier client");
            return "client/formulaire";
        }
        if (client.getId() == null) {
            clientService.creer(client);
            ra.addFlashAttribute("success", "Client créé avec succès.");
        } else {
            clientService.modifier(client.getId(), client);
            ra.addFlashAttribute("success", "Client modifié avec succès.");
        }
        return "redirect:/clients";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        clientService.supprimer(id);
        ra.addFlashAttribute("success", "Client supprimé.");
        return "redirect:/clients";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("client", clientService.trouverParId(id));
        return "client/detail";
    }
}
