#!/usr/bin/env bash
# Smoke test of the application image (ticket #30): builds it, runs the full Compose stack,
# then checks health, non-root user, read-only file system and loopback-only port,
# and that Mailpit (#78) is loopback-only, non-root and never relays.
# Uses its own Compose project and throwaway passwords: never touches the developer's .env or data.
# Usage, from the repository root (stop your own `docker compose` first: same ports):
#   bash docker/smoke-test.sh
set -euo pipefail
# Git Bash on Windows rewrites arguments such as /tmp/probe into Windows paths: disable it (no effect on Linux).
export MSYS_NO_PATHCONV=1

cd "$(dirname "$0")/.."

project=ephemere-smoke
# Relative path, so that Docker understands it on Windows too; ignored by .gitignore (.env.*), removed on exit.
env_file=$(mktemp ./.env.smoke.XXXXXX)
compose=(docker compose --project-name "$project" --env-file "$env_file" --profile app)

cleanup() {
  "${compose[@]}" down --volumes --remove-orphans >/dev/null 2>&1 || true
  rm -f "$env_file"
}
trap cleanup EXIT

random_password() { head -c 32 /dev/urandom | base64 | tr -d '/+=\n'; }
for name in POSTGRES_PASSWORD EPHEMERE_MIGRATION_PASSWORD EPHEMERE_APP_PASSWORD REDIS_PASSWORD \
  EPHEMERE_ANTIBOT_CHALLENGESECRET EPHEMERE_RATELIMIT_KEYSECRET; do
  echo "$name=$(random_password)" >> "$env_file"
done

fail() { echo "ÉCHEC : $*" >&2; "${compose[@]}" logs app >&2 || true; exit 1; }

echo "Construction de l'image et démarrage de la pile complète…"
"${compose[@]}" up --detach --build --wait --wait-timeout 180 || fail "la pile ne devient pas saine"

health=$(curl --silent --fail http://127.0.0.1:8080/actuator/health) || fail "point de santé injoignable"
[[ "$health" == *'"status":"UP"'* ]] || fail "santé inattendue : $health"
echo "OK  santé UP"

uid=$("${compose[@]}" exec -T app id -u)
[[ "$uid" != "0" ]] || fail "le conteneur tourne en root"
echo "OK  utilisateur non root (uid $uid)"

# As root, owner of /app: Unix permissions would allow the write, only the read-only mount forbids it.
# (As uid 10001, the write would fail anyway, read-only or not: that check could never fail.)
if "${compose[@]}" exec -T --user 0 app touch /app/probe 2>/dev/null; then
  fail "le système de fichiers est accessible en écriture"
fi
echo "OK  système de fichiers en lecture seule (même pour root)"

"${compose[@]}" exec -T app touch /tmp/probe || fail "/tmp n'est pas accessible en écriture"
echo "OK  seul /tmp (en mémoire) est accessible en écriture"

binding=$("${compose[@]}" port app 8080)
[[ "$binding" == 127.0.0.1:* ]] || fail "port publié hors de 127.0.0.1 : $binding"
echo "OK  port lié à 127.0.0.1 uniquement"

# Mailpit (#78): local capture of e-mails, never reachable from the network, never relaying.
for port in 1025 8025; do
  binding=$("${compose[@]}" port mailpit "$port")
  [[ "$binding" == 127.0.0.1:* ]] || fail "port Mailpit publié hors de 127.0.0.1 : $binding"
done
echo "OK  ports Mailpit liés à 127.0.0.1 uniquement"

mailpit_uid=$("${compose[@]}" exec -T mailpit id -u)
[[ "$mailpit_uid" != "0" ]] || fail "Mailpit tourne en root"
echo "OK  Mailpit non root (uid $mailpit_uid)"

relay=$(curl --silent --fail http://127.0.0.1:8025/api/v1/webui) || fail "API Mailpit injoignable"
[[ "$relay" == *'"MessageRelay":{"Enabled":false'* ]] || fail "relais SMTP Mailpit inattendu : $relay"
echo "OK  Mailpit sans relais SMTP"

echo "Test de fumée réussi."
