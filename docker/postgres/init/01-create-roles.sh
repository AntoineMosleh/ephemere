#!/usr/bin/env bash
# Runs once, as the superuser, when the PostgreSQL data directory is empty (official image behaviour).
# Least privilege (ADR 0015):
#   - ephemere_migration owns the database and its schema: used by Flyway only (DDL);
#   - ephemere_app only reads and writes data: granted by the Flyway migrations.
set -euo pipefail

: "${EPHEMERE_MIGRATION_PASSWORD:?missing}"
: "${EPHEMERE_APP_PASSWORD:?missing}"

# Passwords go through psql variables (:'name'), which quote them safely.
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres \
  -v migration_password="$EPHEMERE_MIGRATION_PASSWORD" \
  -v app_password="$EPHEMERE_APP_PASSWORD" <<'SQL'
CREATE ROLE ephemere_migration LOGIN PASSWORD :'migration_password';
CREATE ROLE ephemere_app LOGIN PASSWORD :'app_password';
CREATE DATABASE ephemere OWNER ephemere_migration;
REVOKE ALL ON DATABASE ephemere FROM PUBLIC;
GRANT CONNECT ON DATABASE ephemere TO ephemere_app;
SQL
