package com.pme.facturation.service;

import com.pme.facturation.entity.*;
import com.pme.facturation.exception.BusinessException;
import com.pme.facturation.exception.ResourceNotFoundException;
import com.pme.facturation.repository.FactureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FactureServiceTest {

    @Mock private FactureRepository factureRepository;
    @Mock private ClientService clientService;
    @Mock private DevisService devisService;
    @Mock private PrestationService prestationService;
    @Mock private ParametreService parametreService;
    @Mock private JournalService journalService;

    @InjectMocks
    private FactureService factureService;

    private Facture facture;
    private Client client;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setNom("Client Test");

        facture = new Facture();
        facture.setId(1L);
        facture.setClient(client);
        facture.setStatut(StatutFacture.BROUILLON);
        facture.setLignes(new ArrayList<>());

        LigneDocument ligne = new LigneDocument();
        ligne.setDesignation("Prestation test");
        ligne.setQuantite(BigDecimal.ONE);
        ligne.setPrixUnitaire(new BigDecimal("10000"));
        ligne.setTauxTva(new BigDecimal("18"));
        facture.ajouterLigne(ligne);
    }

    @Test
    void trouverParId_existant() {
        when(factureRepository.findById(1L)).thenReturn(Optional.of(facture));
        Facture result = factureService.trouverParId(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void trouverParId_inexistant_leveException() {
        when(factureRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> factureService.trouverParId(99L));
    }

    @Test
    void emettre_brouillon_ok() {
        when(factureRepository.findById(1L)).thenReturn(Optional.of(facture));
        when(factureRepository.save(any())).thenReturn(facture);
        factureService.emettre(1L);
        assertEquals(StatutFacture.EMISE, facture.getStatut());
        verify(journalService).logger(eq("EMISSION"), eq("Facture"), eq(1L), anyString());
    }

    @Test
    void emettre_dejaEmise_leveException() {
        facture.setStatut(StatutFacture.EMISE);
        when(factureRepository.findById(1L)).thenReturn(Optional.of(facture));
        assertThrows(BusinessException.class, () -> factureService.emettre(1L));
    }

    @Test
    void modifier_factureEmise_leveException() {
        facture.setStatut(StatutFacture.EMISE);
        when(factureRepository.findById(1L)).thenReturn(Optional.of(facture));
        assertThrows(BusinessException.class, () -> factureService.modifier(1L, facture));
    }

    @Test
    void isModifiable_brouillon_true() {
        assertTrue(facture.isModifiable());
    }

    @Test
    void isModifiable_emise_false() {
        facture.setStatut(StatutFacture.EMISE);
        assertFalse(facture.isModifiable());
    }
}
