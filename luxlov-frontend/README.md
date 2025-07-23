# LuxLov - Application de Dating Africain

## Description

LuxLov est une application de dating moderne conçue spécifiquement pour le marché africain. Elle utilise une architecture microservices avec un frontend Angular et des services backend Spring Boot.

## Fonctionnalités

### 🔐 Authentification
- Inscription avec validation d'email
- Connexion sécurisée avec JWT
- Réinitialisation de mot de passe
- Gestion des profils utilisateurs

### 💕 Matching
- Interface de swipe intuitive
- Algorithme de matching intelligent
- Notifications de nouveaux matches
- Gestion des likes/dislikes

### 💬 Messagerie
- Chat en temps réel via WebSocket
- Messages texte, images et vocaux
- Indicateurs de statut (envoyé, livré, lu)
- Historique des conversations

### 👤 Profils
- Création et édition de profils détaillés
- Upload de photos multiples
- Centres d'intérêt personnalisables
- Informations professionnelles et éducatives

### 💳 Abonnements
- Plans Premium avec prix en FCFA
- Intégration des paiements mobiles africains
- Gestion des abonnements et renouvellements
- Historique des transactions

## Architecture

### Frontend (Angular)
- **Framework**: Angular 15+
- **UI**: Angular Material
- **État**: Services avec BehaviorSubject
- **Communication**: HTTP + WebSocket
- **Routing**: Angular Router avec guards

### Backend (Microservices)
- **Auth Service**: Port 8081 - Authentification et gestion des utilisateurs
- **Matching Service**: Port 8082 - Algorithme de matching et swipes
- **Messaging Service**: Port 8083 - Chat et WebSocket
- **Subscription Service**: Port 8084 - Gestion des abonnements

## Installation et Lancement

### Prérequis
- Node.js 16+ et npm
- Angular CLI
- Java 11+ et Maven
- MariaDB

### Frontend

1. **Installer les dépendances**
```bash
cd luxlov-frontend
npm install
```

2. **Lancer l'application**
```bash
ng serve
```

L'application sera accessible sur `http://localhost:4200`

### Backend

1. **Lancer les microservices** (dans l'ordre)
```bash
# Auth Service
cd auth-service
mvn spring-boot:run

# Matching Service
cd ../matching-service
mvn spring-boot:run

# Messaging Service
cd ../messaging-service
mvn spring-boot:run

# Subscription Service
cd ../subscription-service
mvn spring-boot:run
```

## Structure du Projet

```
luxlov-frontend/
├── src/
│   ├── app/
│   │   ├── components/
│   │   │   ├── auth/
│   │   │   │   ├── login/
│   │   │   │   └── register/
│   │   │   ├── swipe/
│   │   │   ├── chat/
│   │   │   ├── profile/
│   │   │   └── subscription/
│   │   ├── services/
│   │   ├── guards/
│   │   └── app.module.ts
│   ├── common/
│   │   └── model/
│   ├── assets/
│   └── environments/
└── package.json
```

## Configuration

### Variables d'environnement
Les URLs des microservices sont configurées dans `src/environments/environment.ts` :

```typescript
export const environment = {
  authServiceUrl: 'http://localhost:8081/api/auth',
  matchingServiceUrl: 'http://localhost:8082/api/matching',
  messagingServiceUrl: 'http://localhost:8083/api/messaging',
  subscriptionServiceUrl: 'http://localhost:8084/api/subscription',
  websocketUrl: 'ws://localhost:8083/ws'
};
```

### Base de données
Assurez-vous que MariaDB est configuré avec les bonnes bases de données pour chaque microservice.

## Fonctionnalités Techniques

### Sécurité
- JWT pour l'authentification
- Guards Angular pour protéger les routes
- Validation côté client et serveur
- Chiffrement des mots de passe

### Performance
- Lazy loading des modules
- Optimisation des images
- Cache des données utilisateur
- Compression des réponses

### Responsive Design
- Interface adaptée mobile/desktop
- PWA ready
- Offline capabilities
- Touch gestures optimisés

## Déploiement

### Production
```bash
ng build --prod
```

### Docker (optionnel)
```bash
docker build -t luxlov-frontend .
docker run -p 80:80 luxlov-frontend
```

## Support

Pour toute question ou problème :
- Créer une issue sur GitHub
- Consulter la documentation technique
- Contacter l'équipe de développement

## Licence

Ce projet est sous licence MIT. Voir le fichier LICENSE pour plus de détails. 