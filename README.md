# SmartShop - Système de Gestion Commerciale

## Description
SmartShop est une application web de gestion commerciale destinée à MicroTech Maroc, distributeur B2B de matériel informatique. L'application permet de gérer un portefeuille de clients avec un système de fidélité à remises progressives et des paiements fractionnés multi-moyens.

## Technologies Utilisées
- **Framework**: Spring Boot 3.2.0
- **Java**: Version 17
- **Base de données**: MySQL
- **ORM**: Spring Data JPA (Hibernate)
- **Documentation API**: Swagger/OpenAPI 3
- **Build Tool**: Maven
- **Validation**: Bean Validation (Hibernate Validator)

## Fonctionnalités Principales

### 1. Gestion des Utilisateurs
- Authentification par session HTTP (login/logout)
- Deux rôles : ADMIN et CLIENT
- Gestion des permissions par rôle

### 2. Gestion des Clients
- Création et consultation des clients
- Suivi automatique des statistiques (commandes, montant cumulé)
- Système de fidélité automatique avec 4 niveaux

### 3. Système de Fidélité
- **BASIC**: Client par défaut (0% remise)
- **SILVER**: 3+ commandes OU 1000+ DH cumulé (5% si commande ≥ 500 DH)
- **GOLD**: 10+ commandes OU 5000+ DH cumulé (10% si commande ≥ 800 DH)
- **PLATINUM**: 20+ commandes OU 15000+ DH cumulé (15% si commande ≥ 1200 DH)

### 4. Gestion des Produits
- CRUD complet avec pagination
- Gestion du stock
- Soft delete pour préserver l'historique

### 5. Gestion des Commandes
- Création multi-produits avec validation stock
- Calcul automatique des remises (fidélité + code promo)
- Calcul TVA (20% configurable)
- Statuts : PENDING, CONFIRMED, CANCELED, REJECTED

### 6. Système de Paiements Multi-Moyens
- **ESPECES**: Limite légale 20,000 DH
- **CHEQUE**: Avec gestion d'échéance
- **VIREMENT**: Paiement immédiat
- Paiements fractionnés par commande
- Validation complète avant confirmation

## Configuration

### Base de Données
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartshop_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
```

### Paramètres Configurables
- Taux TVA: `app.tax.rate=0.20`
- Limite espèces: `app.cash.limit=20000.00`

## Installation et Démarrage

### Prérequis
- Java 17+
- MySQL 8.0+
- Maven 3.6+

### Étapes
1. Cloner le repository
2. Configurer la base de données MySQL
3. Modifier `application.properties` si nécessaire
4. Exécuter: `mvn spring-boot:run`
5. Accéder à l'API: `http://localhost:8080/api`
6. Documentation Swagger: `http://localhost:8080/api/swagger-ui.html`

## Données de Test

### Utilisateurs par défaut
- **Admin**: username=`admin`, password=`admin123`
- **Clients**: username=`client1` à `client5`, password=`client123`

### Produits de démonstration
- Ordinateur Portable HP (8500 DH)
- Souris Logitech (150 DH)
- Clavier Mécanique (450 DH)
- Écran 24 pouces (2200 DH)
- Imprimante Laser (3200 DH)

## Endpoints Principaux

### Authentification
- `POST /api/auth/login` - Connexion
- `POST /api/auth/logout` - Déconnexion
- `GET /api/auth/me` - Utilisateur actuel

### Clients (ADMIN uniquement)
- `POST /api/clients` - Créer un client
- `GET /api/clients` - Liste des clients
- `GET /api/clients/{id}` - Détails client
- `GET /api/clients/{id}/orders` - Commandes du client

### Produits
- `GET /api/products` - Liste des produits (tous)
- `POST /api/products` - Créer produit (ADMIN)
- `PUT /api/products/{id}` - Modifier produit (ADMIN)
- `DELETE /api/products/{id}` - Supprimer produit (ADMIN)

### Commandes
- `POST /api/orders` - Créer commande (ADMIN)
- `GET /api/orders` - Liste commandes (ADMIN)
- `GET /api/orders/{id}` - Détails commande
- `PUT /api/orders/{id}/confirm` - Confirmer commande (ADMIN)
- `PUT /api/orders/{id}/cancel` - Annuler commande (ADMIN)

### Paiements (ADMIN uniquement)
- `POST /api/payments` - Ajouter paiement
- `GET /api/payments/order/{orderId}` - Paiements d'une commande
- `PUT /api/payments/{id}/status` - Modifier statut paiement

## Règles Métier

### Validation Stock
- Vérification disponibilité avant création commande
- Mise à jour automatique après validation

### Calcul des Remises
1. Remise fidélité selon niveau client
2. Code promo PROMO-XXXX (+5% supplémentaire)
3. TVA calculée sur montant après remise

### Paiements
- Commande doit être totalement payée avant confirmation
- Limite légale espèces: 20,000 DH par paiement
- Gestion statuts: EN_ATTENTE, ENCAISSE, REJETE

## Architecture

```
src/main/java/org/example/smartshop/
├── config/          # Configuration et initialisation
├── controller/      # Contrôleurs REST
├── dto/            # Objets de transfert de données
├── entity/         # Entités JPA
├── enums/          # Énumérations
├── exception/      # Gestion des exceptions
├── repository/     # Repositories JPA
└── service/        # Logique métier
```

## Tests
- Tests unitaires avec JUnit 5 et Mockito
- Base H2 en mémoire pour les tests
- Exécution: `mvn test`

## Sécurité
- Authentification par session HTTP
- Contrôle d'accès basé sur les rôles
- Validation des données d'entrée
- Gestion centralisée des erreurs

## Contact
**MicroTech Maroc**  
Email: contact@microtech.ma  
Casablanca, Maroc