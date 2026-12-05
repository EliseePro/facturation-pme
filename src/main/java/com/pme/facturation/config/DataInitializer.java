package com.pme.facturation.config;

import com.pme.facturation.entity.*;
import com.pme.facturation.repository.*;
import com.pme.facturation.service.ParametreService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final PrestationRepository prestationRepository;
    private final ParametreService parametreService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           ClientRepository clientRepository,
                           PrestationRepository prestationRepository,
                           ParametreService parametreService,
                           PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.prestationRepository = prestationRepository;
        this.parametreService = parametreService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        parametreService.initialiserSiNecessaire();

        if (utilisateurRepository.count() == 0) {
            utilisateurRepository.save(new Utilisateur(
                    "admin", passwordEncoder.encode("admin123"), "Administrateur Système", Role.ROLE_ADMIN));
            utilisateurRepository.save(new Utilisateur(
                    "gestionnaire", passwordEncoder.encode("gest123"), "Jean Gestionnaire", Role.ROLE_GESTIONNAIRE));
            utilisateurRepository.save(new Utilisateur(
                    "comptable", passwordEncoder.encode("compt123"), "Marie Comptable", Role.ROLE_COMPTABLE));
        }

        if (clientRepository.count() == 0) {
            Client c1 = new Client();
            c1.setNom("SARL Bâtir Gabon");
            c1.setAdresse("Quartier Batterie IV");
            c1.setVille("Libreville");
            c1.setTelephone("077123456");
            c1.setEmail("contact@batirgabon.ga");
            clientRepository.save(c1);

            Client c2 = new Client();
            c2.setNom("Entreprise Okoumé Construction");
            c2.setAdresse("Avenue de la République");
            c2.setVille("Port-Gentil");
            c2.setTelephone("066987654");
            c2.setEmail("info@okoume.ga");
            clientRepository.save(c2);

            Client c3 = new Client();
            c3.setNom("M. Mba Ndong");
            c3.setAdresse("Owendo");
            c3.setVille("Libreville");
            c3.setTelephone("074112233");
            c3.setEmail("mba.ndong@email.ga");
            clientRepository.save(c3);

            Client c4 = new Client();
            c4.setNom("Société Tropicale Habitat");
            c4.setAdresse("Akanda");
            c4.setVille("Libreville");
            c4.setTelephone("062334455");
            c4.setEmail("sth@tropicale.ga");
            clientRepository.save(c4);
        }

        if (prestationRepository.count() == 0) {
            prestationRepository.save(new Prestation("Maçonnerie gros œuvre", "Travaux de maçonnerie et fondations", new BigDecimal("25000.00")));
            prestationRepository.save(new Prestation("Plomberie complète", "Installation sanitaires et réseaux", new BigDecimal("18000.00")));
            prestationRepository.save(new Prestation("Électricité bâtiment", "Câblage et tableaux électriques", new BigDecimal("22000.00")));
            prestationRepository.save(new Prestation("Peinture intérieure", "Peinture murs et plafonds", new BigDecimal("8500.00")));
            prestationRepository.save(new Prestation("Carrelage sol", "Pose de carrelage céramique", new BigDecimal("12000.00")));
            prestationRepository.save(new Prestation("Main d'œuvre journalière", "Ouvrier qualifié - journée", new BigDecimal("15000.00")));
            prestationRepository.save(new Prestation("Location échafaudage", "Location échafaudage par jour", new BigDecimal("5000.00")));
        }
    }
}
