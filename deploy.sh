#!/bin/bash
set -euo pipefail

echo "Déploiement Veloura (Docker Compose)"
echo "==================================="

if ! command -v docker &> /dev/null; then
  echo "Docker n'est pas installé."
  exit 1
fi

cd "$(dirname "$0")"

echo "Arrêt des conteneurs existants..."
docker compose down

echo "Construction des images..."
docker compose build

echo "Démarrage..."
docker compose up -d

echo "Attente des services..."
sleep 20

echo "État:"
docker compose ps

echo ""
echo "Frontend: http://localhost"
echo "Auth API: http://localhost:8081"
echo "Matching: http://localhost:8082"
echo "Messaging: http://localhost:8083"
echo "Subscription: http://localhost:8084"
echo ""
echo "Logs: docker compose logs -f"
echo "Stop: docker compose down"
