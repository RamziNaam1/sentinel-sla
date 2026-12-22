#!/usr/bin/env bash
set -euo pipefail

# Script de lancement ordonné sous Linux / macOS
# Prérequis : MySQL (3306) + docker compose up -d (RabbitMQ + Mailpit) + mvn clean package -DskipTests

mkdir -p logs

start_service() {
  local name="$1"
  local wait_sec="$2"
  local jar
  jar=$(find "$name/target" -maxdepth 1 -name "${name}-*.jar" ! -name "*original*" | head -n 1)
  if [[ -z "$jar" ]]; then
    echo "JAR introuvable pour $name. Exécute : mvn clean package -DskipTests" >&2
    exit 1
  fi
  echo "Démarrage de $name..."
  nohup java -jar "$jar" > "logs/${name}.log" 2>&1 &
  echo $! > "logs/${name}.pid"
  sleep "$wait_sec"
}

start_service config-server 10
start_service discovery-server 12
start_service api-gateway 8
start_service auth-service 6
start_service monitor-service 6
start_service incident-service 6
start_service notification-service 6
start_service demo-target-app 4

echo "Tous les services SentinelSLA sont lancés (logs dans ./logs)."
echo "  Eureka   : http://localhost:8761"
echo "  Gateway  : http://localhost:8080"
echo "  RabbitMQ : http://localhost:15672 (guest / guest)"
echo "  Mailpit  : http://localhost:8025"
