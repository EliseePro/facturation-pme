package com.pme.facturation.service;

import com.pme.facturation.entity.Client;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private JournalService journalService;

    @InjectMocks
    private ClientService clientService;

    private Client client;

    @BeforeEach
    void setUp() {
        client = new Client("Test Client", "Adresse", "Libreville", "077000000");
        client.setId(1L);
    }

    @Test
    void creer_devraitSauvegarderEtLogger() {
        when(clientRepository.save(any(Client.class))).thenReturn(client);
        Client result = clientService.creer(client);
        assertNotNull(result);
        assertEquals("Test Client", result.getNom());
        verify(journalService).logger(eq("CREATION"), eq("Client"), eq(1L), anyString());
    }

    @Test
    void trouverParId_existant_devraitRetournerClient() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        Client result = clientService.trouverParId(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void trouverParId_inexistant_devraitLeverException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> clientService.trouverParId(99L));
    }

    @Test
    void lister_avecKeyword_devraitAppelerSearch() {
        Page<Client> page = new PageImpl<>(List.of(client));
        when(clientRepository.search(eq("test"), any())).thenReturn(page);
        Page<Client> result = clientService.lister("test", PageRequest.of(0, 10));
        assertEquals(1, result.getTotalElements());
        verify(clientRepository).search(eq("test"), any());
    }

    @Test
    void supprimer_devraitAppelerDeleteEtLogger() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        clientService.supprimer(1L);
        verify(clientRepository).delete(client);
        verify(journalService).logger(eq("SUPPRESSION"), eq("Client"), eq(1L), anyString());
    }
}
