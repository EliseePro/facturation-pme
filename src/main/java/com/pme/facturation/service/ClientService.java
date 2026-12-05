package com.pme.facturation.service;

import com.pme.facturation.entity.Client;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.ClientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final JournalService journalService;

    public ClientService(ClientRepository clientRepository, JournalService journalService) {
        this.clientRepository = clientRepository;
        this.journalService = journalService;
    }

    public Page<Client> lister(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return clientRepository.search(keyword.trim(), pageable);
        }
        return clientRepository.findAll(pageable);
    }

    public Client trouverParId(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec l'id : " + id));
    }

    public Client creer(Client client) {
        Client saved = clientRepository.save(client);
        journalService.logger("CREATION", "Client", saved.getId(), "Création client : " + saved.getNom());
        return saved;
    }

    public Client modifier(Long id, Client clientDetails) {
        Client client = trouverParId(id);
        client.setNom(clientDetails.getNom());
        client.setAdresse(clientDetails.getAdresse());
        client.setVille(clientDetails.getVille());
        client.setTelephone(clientDetails.getTelephone());
        client.setEmail(clientDetails.getEmail());
        client.setNumeroContribuable(clientDetails.getNumeroContribuable());
        client.setActif(clientDetails.isActif());
        Client saved = clientRepository.save(client);
        journalService.logger("MODIFICATION", "Client", saved.getId(), "Modification client : " + saved.getNom());
        return saved;
    }

    public void supprimer(Long id) {
        Client client = trouverParId(id);
        clientRepository.delete(client);
        journalService.logger("SUPPRESSION", "Client", id, "Suppression client : " + client.getNom());
    }
}
