#!/bin/bash

echo "🚀 Démarrage de LuxLov - Application de Dating Africain"
echo "=================================================="

# Vérifier si Node.js est installé
if ! command -v node &> /dev/null; then
    echo "❌ Node.js n'est pas installé. Veuillez l'installer d'abord."
    exit 1
fi

# Vérifier si Angular CLI est installé
if ! command -v ng &> /dev/null; then
    echo "📦 Installation d'Angular CLI..."
    npm install -g @angular/cli
fi

# Vérifier si les dépendances sont installées
if [ ! -d "node_modules" ]; then
    echo "📦 Installation des dépendances..."
    npm install
fi

# Vérifier si les microservices sont en cours d'exécution
echo "🔍 Vérification des microservices..."

# Auth Service (port 8081)
if ! curl -s http://localhost:8081/actuator/health > /dev/null; then
    echo "⚠️  Le service d'authentification (port 8081) n'est pas accessible"
    echo "   Veuillez lancer: cd ../auth-service && mvn spring-boot:run"
fi

# Matching Service (port 8082)
if ! curl -s http://localhost:8082/actuator/health > /dev/null; then
    echo "⚠️  Le service de matching (port 8082) n'est pas accessible"
    echo "   Veuillez lancer: cd ../matching-service && mvn spring-boot:run"
fi

# Messaging Service (port 8083)
if ! curl -s http://localhost:8083/actuator/health > /dev/null; then
    echo "⚠️  Le service de messagerie (port 8083) n'est pas accessible"
    echo "   Veuillez lancer: cd ../messaging-service && mvn spring-boot:run"
fi

# Subscription Service (port 8084)
if ! curl -s http://localhost:8084/actuator/health > /dev/null; then
    echo "⚠️  Le service d'abonnement (port 8084) n'est pas accessible"
    echo "   Veuillez lancer: cd ../subscription-service && mvn spring-boot:run"
fi

echo ""
echo "🌐 Lancement du frontend Angular..."
echo "   L'application sera accessible sur: http://localhost:4200"
echo ""

# Lancer Angular en mode développement
ng serve --open 