#!/bin/bash
# Idempotent: safe to run on every deploy and against a fresh or existing garage volume.
# Imports GARAGE_ACCESS_KEY/GARAGE_SECRET_KEY rather than generating them, so the backend's credentials never change.
set -euo pipefail

cd "$(dirname "$0")/.."
# CI passes config through the environment; locally it lives in .env.
if [[ -z "${GARAGE_ACCESS_KEY:-}" && -f .env ]]; then
  set -a
  source .env
  set +a
fi

: "${GARAGE_ACCESS_KEY:?must be set (GK + 24 hex chars)}"
: "${GARAGE_SECRET_KEY:?must be set (64 hex chars)}"
BUCKET="${GARAGE_BUCKET:-artwork}"

garage() { docker compose exec -T garage /garage "$@"; }

if garage status | grep -q 'NO ROLE ASSIGNED'; then
  NODE_ID=$(garage node id -q | cut -d@ -f1)
  garage layout assign -z main -c 10G "$NODE_ID"
  garage layout apply --version 1
fi

garage bucket info "$BUCKET" >/dev/null 2>&1 || garage bucket create "$BUCKET"
garage key info "$GARAGE_ACCESS_KEY" >/dev/null 2>&1 ||
  garage key import --yes -n valdivia-art-key "$GARAGE_ACCESS_KEY" "$GARAGE_SECRET_KEY"
garage bucket allow --read --write --owner "$BUCKET" --key "$GARAGE_ACCESS_KEY"
garage bucket website --allow "$BUCKET"
