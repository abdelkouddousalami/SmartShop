# SmartShop API - Guide d'utilisation Postman

## Installation et Configuration

### 1. Démarrer l'application
```bash
mvn spring-boot:run
```
L'application sera disponible sur: `http://localhost:8080/api`

### 2. Importer la collection Postman
1. Ouvrir Postman
2. Cliquer sur "Import"
3. Sélectionner le fichier `SmartShop_Postman_Collection.json`
4. La collection "SmartShop API Collection" apparaîtra dans votre workspace

### 3. Configuration des variables
La collection utilise une variable d'environnement:
- `base_url`: `http://localhost:8080/api`

## Utilisation de la Collection

### Données de Test Disponibles

#### Utilisateurs par défaut:
- **Admin**: `admin` / `admin123`
- **Clients**: `client1` à `client5` / `client123`

#### Produits de démonstration:
1. Ordinateur Portable HP (8500 DH) - Stock: 25
2. Souris Logitech (150 DH) - Stock: 100
3. Clavier Mécanique (450 DH) - Stock: 50
4. Écran 24 pouces (2200 DH) - Stock: 30
5. Imprimante Laser (3200 DH) - Stock: 15

### Workflow Recommandé

#### 1. Authentification
```
POST /auth/login
{
    "username": "admin",
    "password": "admin123"
}
```

#### 2. Gestion des Clients
- Créer un nouveau client
- Consulter la liste des clients
- Voir les détails d'un client

#### 3. Gestion des Produits
- Lister les produits avec pagination
- Rechercher des produits
- Créer/Modifier/Supprimer des produits (ADMIN uniquement)

#### 4. Gestion des Commandes
- Créer une commande simple
- Créer une commande avec code promo
- Consulter les commandes

#### 5. Gestion des Paiements
- Ajouter des paiements (ESPECES, CHEQUE, VIREMENT)
- Consulter les paiements d'une commande
- Modifier le statut des paiements

#### 6. Confirmer une Commande
- Une commande doit être totalement payée avant confirmation
- Seul un ADMIN peut confirmer une commande

## Scénarios de Test Inclus

### Scénario 1: Flux Complet de Commande
1. Connexion Admin
2. Création d'une commande avec code promo
3. Ajout du paiement complet
4. Confirmation de la commande

### Scénario 2: Test du Système de Fidélité
1. Vérification du niveau initial du client
2. Création de plusieurs commandes
3. Paiement et confirmation
4. Vérification de la mise à jour du niveau de fidélité

## Codes de Réponse HTTP

- `200`: Succès
- `400`: Erreur de validation
- `401`: Non authentifié
- `403`: Accès refusé
- `404`: Ressource non trouvée
- `422`: Règle métier violée
- `500`: Erreur serveur

## Règles Métier Importantes

### Système de Fidélité
- **BASIC**: Pas de remise
- **SILVER**: 5% si commande ≥ 500 DH (3+ commandes OU 1000+ DH cumulé)
- **GOLD**: 10% si commande ≥ 800 DH (10+ commandes OU 5000+ DH cumulé)
- **PLATINUM**: 15% si commande ≥ 1200 DH (20+ commandes OU 15000+ DH cumulé)

### Codes Promo
- Format: `PROMO-XXXX` (ex: PROMO-2024)
- Remise supplémentaire de 5%

### Limites de Paiement
- **ESPECES**: Maximum 20,000 DH par paiement
- **CHEQUE**: Statut EN_ATTENTE par défaut
- **VIREMENT**: Statut ENCAISSE par défaut

### Calcul des Prix
1. Sous-total HT = Σ(prix × quantité)
2. Remise fidélité (si applicable)
3. Remise code promo (si applicable)
4. Montant HT après remise
5. TVA 20% sur montant après remise
6. Total TTC = Montant HT + TVA

## Dépannage

### Erreurs Communes
1. **401 Unauthorized**: Vous devez vous connecter d'abord
2. **403 Forbidden**: Permissions insuffisantes (CLIENT vs ADMIN)
3. **422 Business Rule**: Stock insuffisant, commande non payée, etc.

### Vérifications
1. L'application est-elle démarrée sur le port 8080?
2. Êtes-vous connecté avec le bon rôle?
3. Les données de test sont-elles présentes?

## Documentation API Complète
Une fois l'application démarrée, accédez à:
`http://localhost:8080/api/swagger-ui.html`