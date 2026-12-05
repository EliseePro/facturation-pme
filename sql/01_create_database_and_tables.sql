-- ============================================================
-- Script COMPLET pour XAMPP / phpMyAdmin
-- Projet : Facturation PME - Thème 10
-- ============================================================

-- 1. Création de la base de données
CREATE DATABASE IF NOT EXISTS facturation_pme 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE facturation_pme;

-- 2. Suppression des tables si elles existent (ordre inverse des dépendances)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS journal_actions;
DROP TABLE IF EXISTS paiements;
DROP TABLE IF EXISTS lignes_document;
DROP TABLE IF EXISTS factures;
DROP TABLE IF EXISTS devis;
DROP TABLE IF EXISTS prestations;
DROP TABLE IF EXISTS clients;
DROP TABLE IF EXISTS parametres;
DROP TABLE IF EXISTS utilisateurs;
SET FOREIGN_KEY_CHECKS = 1;

-- 3. Table utilisateurs
CREATE TABLE utilisateurs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Table clients
CREATE TABLE clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    adresse VARCHAR(255),
    ville VARCHAR(50),
    telephone VARCHAR(20),
    email VARCHAR(100),
    numero_contribuable VARCHAR(50),
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    actif BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Table prestations
CREATE TABLE prestations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    tarif_unitaire DECIMAL(12,2) NOT NULL,
    unite VARCHAR(20) DEFAULT 'unité',
    actif BOOLEAN DEFAULT TRUE,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Table parametres
CREATE TABLE parametres (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cle VARCHAR(50) NOT NULL UNIQUE,
    valeur VARCHAR(255) NOT NULL,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Table devis
CREATE TABLE devis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(20) UNIQUE,
    client_id BIGINT NOT NULL,
    date_devis DATE NOT NULL,
    date_validite DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON',
    notes VARCHAR(500),
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    cree_par VARCHAR(100),
    CONSTRAINT fk_devis_client FOREIGN KEY (client_id) REFERENCES clients(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Table factures
CREATE TABLE factures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(20) UNIQUE,
    client_id BIGINT NOT NULL,
    devis_id BIGINT,
    date_facture DATE NOT NULL,
    date_echeance DATE,
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON',
    notes VARCHAR(500),
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    cree_par VARCHAR(100),
    CONSTRAINT fk_facture_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_facture_devis FOREIGN KEY (devis_id) REFERENCES devis(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. Table lignes_document
CREATE TABLE lignes_document (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    devis_id BIGINT,
    facture_id BIGINT,
    prestation_id BIGINT,
    designation VARCHAR(255) NOT NULL,
    quantite DECIMAL(10,2) NOT NULL DEFAULT 1.00,
    prix_unitaire DECIMAL(12,2) NOT NULL,
    taux_tva DECIMAL(5,2) DEFAULT 18.00,
    CONSTRAINT fk_ligne_devis FOREIGN KEY (devis_id) REFERENCES devis(id) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_facture FOREIGN KEY (facture_id) REFERENCES factures(id) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_prestation FOREIGN KEY (prestation_id) REFERENCES prestations(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. Table paiements
CREATE TABLE paiements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    facture_id BIGINT NOT NULL,
    montant DECIMAL(12,2) NOT NULL,
    date_paiement DATE NOT NULL,
    mode_paiement VARCHAR(50),
    reference VARCHAR(100),
    notes VARCHAR(255),
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    enregistre_par VARCHAR(100),
    CONSTRAINT fk_paiement_facture FOREIGN KEY (facture_id) REFERENCES factures(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. Table journal_actions
CREATE TABLE journal_actions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    utilisateur VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    entite VARCHAR(100) NOT NULL,
    entite_id BIGINT,
    details VARCHAR(500),
    date_action DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- DONNÉES DE DÉMONSTRATION
-- ============================================================

-- Paramètre TVA
INSERT INTO parametres (cle, valeur, description) VALUES
('TAUX_TVA', '18.00', 'Taux de TVA par défaut (%)');

-- IMPORTANT : Ne PAS insérer les utilisateurs ici.
-- Les comptes (admin, gestionnaire, comptable) sont créés automatiquement
-- au démarrage de l'application Spring Boot par la classe DataInitializer
-- avec les bons hash BCrypt.
-- Comptes qui seront créés :
--   admin        / admin123
--   gestionnaire / gest123
--   comptable    / compt123

-- Clients
INSERT INTO clients (nom, adresse, ville, telephone, email, numero_contribuable, actif) VALUES
('SARL Bâtir Gabon', 'Quartier Batterie IV', 'Libreville', '077123456', 'contact@batirgabon.ga', 'NIF-123456', 1),
('Entreprise Okoumé Construction', 'Avenue de la République', 'Port-Gentil', '066987654', 'info@okoume.ga', 'NIF-789012', 1),
('M. Mba Ndong', 'Owendo', 'Libreville', '074112233', 'mba.ndong@email.ga', NULL, 1),
('Société Tropicale Habitat', 'Akanda', 'Libreville', '062334455', 'sth@tropicale.ga', 'NIF-345678', 1);

-- Prestations
INSERT INTO prestations (libelle, description, tarif_unitaire, unite, actif) VALUES
('Maçonnerie gros œuvre', 'Travaux de maçonnerie et fondations', 25000.00, 'm²', 1),
('Plomberie complète', 'Installation sanitaires et réseaux', 18000.00, 'forfait', 1),
('Électricité bâtiment', 'Câblage et tableaux électriques', 22000.00, 'forfait', 1),
('Peinture intérieure', 'Peinture murs et plafonds', 8500.00, 'm²', 1),
('Carrelage sol', 'Pose de carrelage céramique', 12000.00, 'm²', 1),
('Main d''œuvre journalière', 'Ouvrier qualifié - journée', 15000.00, 'jour', 1),
('Location échafaudage', 'Location échafaudage par jour', 5000.00, 'jour', 1);

-- Message de fin
SELECT 'Base de données facturation_pme créée avec succès !' AS Message;
SELECT 'Tables créées. Lance maintenant l''application Spring Boot.' AS Conseil;
SELECT 'Les comptes utilisateurs seront générés automatiquement au démarrage.' AS Important;
