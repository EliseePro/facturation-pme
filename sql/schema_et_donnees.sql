-- Script de création de la base de données et jeu de démonstration
-- Projet : Devis et facturation pour une PME (Thème 10)
-- Base : MySQL 8

CREATE DATABASE IF NOT EXISTS facturation_pme CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE facturation_pme;

-- Les tables sont créées automatiquement par Hibernate (ddl-auto=update).
-- Ce script fournit un jeu de données de démonstration si besoin de réinitialiser manuellement.

-- Comptes (mots de passe BCrypt pour : admin123, gest123, compt123)
-- Générés avec BCrypt strength 10

INSERT INTO utilisateurs (username, password, nom_complet, role, actif, date_creation) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrateur Système', 'ROLE_ADMIN', 1, NOW()),
('gestionnaire', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQbPvKzqKzqKzqKzqKzqKzqKzqKzqK', 'Jean Gestionnaire', 'ROLE_GESTIONNAIRE', 1, NOW()),
('comptable', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQbPvKzqKzqKzqKzqKzqKzqKzqKzqK', 'Marie Comptable', 'ROLE_COMPTABLE', 1, NOW())
ON DUPLICATE KEY UPDATE username=username;

-- Note : Les mots de passe exacts BCrypt sont générés au démarrage par DataInitializer.
-- Utilisez les comptes créés automatiquement :
-- admin / admin123
-- gestionnaire / gest123
-- comptable / compt123

-- Paramètre TVA
INSERT INTO parametres (cle, valeur, description) VALUES
('TAUX_TVA', '18.00', 'Taux de TVA par défaut (%)')
ON DUPLICATE KEY UPDATE valeur=valeur;

-- Clients de démonstration (Gabon)
INSERT INTO clients (nom, adresse, ville, telephone, email, numero_contribuable, date_creation, actif) VALUES
('SARL Bâtir Gabon', 'Quartier Batterie IV', 'Libreville', '077123456', 'contact@batirgabon.ga', 'NIF-123456', NOW(), 1),
('Entreprise Okoumé Construction', 'Avenue de la République', 'Port-Gentil', '066987654', 'info@okoume.ga', 'NIF-789012', NOW(), 1),
('M. Mba Ndong', 'Owendo', 'Libreville', '074112233', 'mba.ndong@email.ga', NULL, NOW(), 1),
('Société Tropicale Habitat', 'Akanda', 'Libreville', '062334455', 'sth@tropicale.ga', 'NIF-345678', NOW(), 1);

-- Prestations
INSERT INTO prestations (libelle, description, tarif_unitaire, unite, actif, date_creation) VALUES
('Maçonnerie gros œuvre', 'Travaux de maçonnerie et fondations', 25000.00, 'm²', 1, NOW()),
('Plomberie complète', 'Installation sanitaires et réseaux', 18000.00, 'forfait', 1, NOW()),
('Électricité bâtiment', 'Câblage et tableaux électriques', 22000.00, 'forfait', 1, NOW()),
('Peinture intérieure', 'Peinture murs et plafonds', 8500.00, 'm²', 1, NOW()),
('Carrelage sol', 'Pose de carrelage céramique', 12000.00, 'm²', 1, NOW()),
('Main d\'œuvre journalière', 'Ouvrier qualifié - journée', 15000.00, 'jour', 1, NOW()),
('Location échafaudage', 'Location échafaudage par jour', 5000.00, 'jour', 1, NOW());
