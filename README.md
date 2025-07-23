# LuxLov - Application de Dating Africain

## 🌍 Vue d'ensemble

LuxLov est une application de dating moderne conçue spécifiquement pour le marché africain. Elle combine une interface utilisateur intuitive avec une architecture microservices robuste pour offrir une expérience de dating exceptionnelle.

## ✨ Fonctionnalités principales

### 🔐 Authentification sécurisée
- Inscription avec validation d'email
- Connexion JWT sécurisée
- Réinitialisation de mot de passe
- Gestion des profils utilisateurs

### 💕 Système de matching intelligent
- Interface de swipe intuitive
- Algorithme de matching avancé
- Notifications de nouveaux matches
- Gestion des préférences

### 💬 Messagerie en temps réel
- Chat instantané via WebSocket
- Messages texte, images et vocaux
- Indicateurs de statut (envoyé, livré, lu)
- Historique des conversations

### 👤 Profils détaillés
- Création et édition de profils
- Upload de photos multiples
- Centres d'intérêt personnalisables
- Informations professionnelles

### 💳 Abonnements Premium
- Plans adaptés au marché africain (prix en FCFA)
- Intégration des paiements mobiles
- Gestion des abonnements
- Historique des transactions

## 🏗️ Architecture

### Frontend (Angular)
- **Framework**: Angular 15+
- **UI**: Angular Material Design
- **État**: Services avec BehaviorSubject
- **Communication**: HTTP + WebSocket
- **Routing**: Angular Router avec guards

### Backend (Microservices Spring Boot)
- **Auth Service** (Port 8081): Authentification et gestion des utilisateurs
- **Matching Service** (Port 8082): Algorithme de matching et swipes
- **Messaging Service** (Port 8083): Chat et WebSocket
- **Subscription Service** (Port 8084): Gestion des abonnements

### Base de données
- **MariaDB**: Base de données principale
- **Redis**: Cache et sessions (optionnel)

## 🚀 Installation et Démarrage

### Prérequis
- Node.js 16+ et npm
- Angular CLI
- Java 11+ et Maven
- MariaDB
- Docker (optionnel)

### Démarrage rapide

#### Option 1: Docker (Recommandé)
```bash
# Cloner le projet
git clone https://github.com/votre-repo/luxlov.git
cd luxlov

# Lancer avec Docker Compose
docker-compose up -d

# L'application sera accessible sur http://localhost
```

#### Option 2: Développement local

1. **Base de données**
```bash
# Installer et configurer MariaDB
# Créer les bases de données pour chaque service
```

2. **Backend - Microservices**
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

3. **Frontend**
```bash
cd luxlov-frontend
npm install
ng serve
```

L'application sera accessible sur `http://localhost:4200`

### Scripts utiles

```bash
# Démarrage rapide du frontend
./luxlov-frontend/start-dev.sh

# Déploiement complet
./deploy.sh

# Vérification des services
docker-compose ps
```

## 📁 Structure du projet

```
luxlov/
├── auth-service/           # Service d'authentification
├── matching-service/       # Service de matching
├── messaging-service/      # Service de messagerie
├── subscription-service/   # Service d'abonnement
├── common-lib/            # Bibliothèque commune
├── luxlov-frontend/       # Application Angular
├── docker-compose.yml     # Configuration Docker
├── deploy.sh             # Script de déploiement
└── README.md             # Documentation
```

## 🔧 Configuration

### Variables d'environnement
Les configurations sont dans `luxlov-frontend/src/environments/` :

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
Chaque microservice a sa propre base de données :
- `luxlov_auth`
- `luxlov_matching`
- `luxlov_messaging`
- `luxlov_subscription`

## 🧪 Tests

### Frontend
```bash
cd luxlov-frontend
npm test
```

### Backend
```bash
# Pour chaque service
mvn test
```

## 📊 Monitoring

### Health Checks
- Auth Service: `http://localhost:8081/actuator/health`
- Matching Service: `http://localhost:8082/actuator/health`
- Messaging Service: `http://localhost:8083/actuator/health`
- Subscription Service: `http://localhost:8084/actuator/health`

### Logs
```bash
# Logs Docker
docker-compose logs -f [service-name]

# Logs locaux
tail -f auth-service/logs/application.log
```

## 🔒 Sécurité

- JWT pour l'authentification
- Validation côté client et serveur
- Chiffrement des mots de passe
- Headers de sécurité HTTP
- Protection CSRF

## 📱 Responsive Design

- Interface adaptée mobile/desktop
- PWA ready
- Touch gestures optimisés
- Offline capabilities

## 🌍 Spécificités Africaines

- Prix en FCFA
- Intégration des paiements mobiles africains
- Support multilingue (français, anglais)
- Adaptation aux réseaux lents
- Optimisation pour les appareils Android

## 🤝 Contribution

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/AmazingFeature`)
3. Commit les changements (`git commit -m 'Add some AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

## 📄 Licence

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.

## 📞 Support

- 📧 Email: support@luxlov.africa
- 🌐 Site web: https://luxlov.africa
- 📱 WhatsApp: +225 0123456789

## 🙏 Remerciements

- Angular Team pour le framework
- Spring Boot Team pour les microservices
- La communauté open source
- Nos utilisateurs beta testers

---

**LuxLov** - Connecter les cœurs africains ❤️ 