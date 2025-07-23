#!/bin/bash

echo "🚀 Déploiement de LuxLov - Application de Dating Africain"
echo "========================================================"

# Configuration
ENVIRONMENT=${1:-production}
DOCKER_REGISTRY=${2:-luxlov}
VERSION=${3:-latest}

echo "📋 Configuration:"
echo "   Environnement: $ENVIRONMENT"
echo "   Registry: $DOCKER_REGISTRY"
echo "   Version: $VERSION"
echo ""

# Vérifier que Docker est installé
if ! command -v docker &> /dev/null; then
    echo "❌ Docker n'est pas installé. Veuillez l'installer d'abord."
    exit 1
fi

# Vérifier que Docker Compose est installé
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose n'est pas installé. Veuillez l'installer d'abord."
    exit 1
fi

# Arrêter les conteneurs existants
echo "🛑 Arrêt des conteneurs existants..."
docker-compose down

# Nettoyer les images non utilisées
echo "🧹 Nettoyage des images non utilisées..."
docker system prune -f

# Construire les images
echo "🔨 Construction des images Docker..."
docker-compose build --no-cache

# Taguer les images pour le registry
echo "🏷️  Marquage des images..."
docker tag luxlov-auth-service:latest $DOCKER_REGISTRY/auth-service:$VERSION
docker tag luxlov-matching-service:latest $DOCKER_REGISTRY/matching-service:$VERSION
docker tag luxlov-messaging-service:latest $DOCKER_REGISTRY/messaging-service:$VERSION
docker tag luxlov-subscription-service:latest $DOCKER_REGISTRY/subscription-service:$VERSION
docker tag luxlov-frontend:latest $DOCKER_REGISTRY/frontend:$VERSION

# Pousser les images vers le registry (si configuré)
if [ "$DOCKER_REGISTRY" != "luxlov" ]; then
    echo "📤 Poussée des images vers le registry..."
    docker push $DOCKER_REGISTRY/auth-service:$VERSION
    docker push $DOCKER_REGISTRY/matching-service:$VERSION
    docker push $DOCKER_REGISTRY/messaging-service:$VERSION
    docker push $DOCKER_REGISTRY/subscription-service:$VERSION
    docker push $DOCKER_REGISTRY/frontend:$VERSION
fi

# Démarrer les services
echo "🚀 Démarrage des services..."
docker-compose up -d

# Attendre que les services soient prêts
echo "⏳ Attente du démarrage des services..."
sleep 30

# Vérifier la santé des services
echo "🏥 Vérification de la santé des services..."

# Auth Service
if curl -f http://localhost:8081/actuator/health > /dev/null 2>&1; then
    echo "✅ Service d'authentification: OK"
else
    echo "❌ Service d'authentification: ERREUR"
fi

# Matching Service
if curl -f http://localhost:8082/actuator/health > /dev/null 2>&1; then
    echo "✅ Service de matching: OK"
else
    echo "❌ Service de matching: ERREUR"
fi

# Messaging Service
if curl -f http://localhost:8083/actuator/health > /dev/null 2>&1; then
    echo "✅ Service de messagerie: OK"
else
    echo "❌ Service de messagerie: ERREUR"
fi

# Subscription Service
if curl -f http://localhost:8084/actuator/health > /dev/null 2>&1; then
    echo "✅ Service d'abonnement: OK"
else
    echo "❌ Service d'abonnement: ERREUR"
fi

# Frontend
if curl -f http://localhost/health > /dev/null 2>&1; then
    echo "✅ Frontend: OK"
else
    echo "❌ Frontend: ERREUR"
fi

echo ""
echo "🎉 Déploiement terminé !"
echo "📱 Application accessible sur: http://localhost"
echo "🔧 API accessible sur: http://localhost:8081 (auth), http://localhost:8082 (matching), etc."
echo ""
echo "📊 Logs des services:"
echo "   docker-compose logs -f [service-name]"
echo ""
echo "🛑 Arrêt des services:"
echo "   docker-compose down" 