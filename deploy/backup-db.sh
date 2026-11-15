#!/bin/sh
# Kopia bazy do S3; uruchamiana codziennie z crona ustawionego przez Terraform.
set -eu

APP_DIR="${APP_DIR:-/opt/big-piig}"
BUCKET="${BACKUP_BUCKET:?Ustaw BACKUP_BUCKET}"

cd "$APP_DIR"
docker compose -f compose.prod.yaml exec -T db sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" --format=custom' \
    | aws s3 cp - "s3://$BUCKET/bigpiig-$(date +%F).dump"
