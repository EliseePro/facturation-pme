# Facturation PME – Thème 10

**Projet Spring Boot : Devis et facturation pour une PME**

Module « Framework Java » – Application web complète de gestion de devis, factures et paiements pour une PME du bâtiment (contexte Gabon).

## Fonctionnalités

### Obligatoires (Thème + Socle commun)
- **F1** Gestion des clients (CRUD + recherche + pagination)
- **F2** Catalogue des prestations et tarifs
- **F3** Création de devis avec lignes et TVA
- **F4** Transformation d’un devis accepté en facture
- **F5** Enregistrement des paiements partiels
- **F6** Statuts de facture : brouillon, émise, payée, en retard
- **F7** (structure prête pour export PDF)
- **F8** Tableau de bord des impayés
- **S1** Authentification et gestion des rôles (Gestionnaire, Comptable, Admin)
- **S2** CRUD complet avec confirmation avant suppression
- **S3** Recherche, tri et pagination
- **S4** Validation Bean Validation (messages en français)
- **S5** Gestion centralisée des erreurs (@ControllerAdvice)
- **S6** Opérations sensibles sous @Transactional
- **S7** Tableau de bord avec indicateurs chiffrés
- **S8** Journalisation des actions importantes

### Règles métier
- **R1** Une facture émise n’est plus modifiable
- **R2** Numérotation continue FAC-AAAA-NNNN (et DEV-AAAA-NNNN)
- **R3** TVA paramétrable (18 % par défaut)

## Stack technique

| Élément              | Technologie                          |
|----------------------|--------------------------------------|
| Langage              | Java 17                              |
| Framework            | Spring Boot 3.2.x                    |
| Web                  | Spring MVC + Thymeleaf + Bootstrap 5 |
| Persistance          | Spring Data JPA + Hibernate          |
| Base de données      | MySQL 8                              |
| Sécurité             | Spring Security + BCrypt             |
| Build                | Maven                                |
| Tests                | JUnit 5 + Mockito                    |

## Prérequis

- JDK 17+
- Maven 3.8+
- MySQL 8 (utilisateur `root` / mot de passe `root` ou adapter `application.properties`)

## Installation et démarrage

```bash
# 1. Cloner / décompresser le projet
cd facturation-pme

# 2. Vérifier application.properties (URL, user, password MySQL)

# 3. Créer la base (optionnel – Hibernate la crée)
mysql -u root -p < sql/schema_et_donnees.sql

# 4. Lancer l’application
mvn spring-boot:run
```

L’application démarre sur **http://localhost:8080**

## Comptes de test

| Identifiant    | Mot de passe | Rôle          |
|----------------|--------------|---------------|
| admin          | admin123     | ROLE_ADMIN    |
| gestionnaire   | gest123      | ROLE_GESTIONNAIRE |
| comptable      | compt123     | ROLE_COMPTABLE |

## Structure du code

```
com.pme.facturation
├── config          → Security, DataInitializer
├── entity          → Entités JPA + enums
├── repository      → Spring Data repositories
├── service         → Logique métier (@Transactional)
├── controller      → Contrôleurs MVC
├── exception       → Exceptions + @ControllerAdvice
└── dto             → (extensible)
```

## Livrables

- **L1** Code source complet + README (ce fichier)
- **L2** Script SQL `sql/schema_et_donnees.sql`
- **L3** Rapport (à rédiger séparément – plan type annexe B)
- **L4** Scénarios de test (navigateur + Postman si API)
- **L5** Présentation 15 min

## Tests unitaires

Au moins 5 tests sur la couche service (voir `src/test/java/...`).

```bash
mvn test
```

## Auteur

Projet réalisé dans le cadre du module Framework Java – Thème 10.
Contexte inspiré de situations réalistes du Gabon (organisations fictives).
```
