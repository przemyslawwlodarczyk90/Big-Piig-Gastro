#!/bin/sh
# Uruchamiany na serwerze przez SSM: pobiera kod i sekrety, a potem aktualizuje kontenery.
set -eu

APP_DIR="${APP_DIR:-/opt/big-piig}"
SSM_PREFIX="${SSM_PREFIX:-/big-piig}"
IMAGE_TAG="${1:-latest}"

cd "$APP_DIR"
git pull --ff-only

param() {
    aws ssm get-parameter --name "$SSM_PREFIX/$1" --with-decryption \
        --query Parameter.Value --output text
}

umask 077
{
    echo "DOMAIN=$(param domain)"
    echo "DB_PASSWORD=$(param db-password)"
    echo "JWT_SECRET=$(param jwt-secret)"
    echo "OPENAI_API_KEY=$(param openai-api-key)"
    echo "WEATHER_API_KEY=$(param weather-api-key)"
    echo "DEMO_ADMIN_PASSWORD=$(param demo-admin-password)"
    echo "APP_IMAGE=ghcr.io/przemyslawwlodarczyk90/big-piig-gastro:$IMAGE_TAG"
} > .env

docker compose -f compose.prod.yaml pull --quiet
docker compose -f compose.prod.yaml up -d --remove-orphans
docker image prune -f
