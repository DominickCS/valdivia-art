# Deploying

One host runs the whole stack via `compose.yml`: Caddy (TLS + static frontend + routing), the Spring backend, Postgres, and Garage (S3). Caddy is the only service with published ports.

| Path on `$DOMAIN` | Served by |
| --- | --- |
| `/api/*` | backend |
| `/media/*` | Garage bucket website (artwork images) |
| everything else | the built frontend (SPA fallback to `index.html`) |

## Changing the domain

1. Point the new hostname's DNS A/AAAA record at the host. Ports 80 and 443 must be reachable for Let's Encrypt.
2. `gh variable set DOMAIN --body www.valdivia.co`
3. `gh workflow run Deploy --ref main`
4. In the Stripe dashboard, change the webhook endpoint to `https://<domain>/api/webhook`.

Stored image URLs are relative (`/media/<id>`), so existing artwork survives the move.

## Configuration

GitHub variables: `DOMAIN` (required), `MAIL_FROM`, `CONTACT_EMAIL` (optional).

GitHub secrets: `GARAGE_RPC_SECRET`, `GARAGE_ACCESS_KEY`, `GARAGE_SECRET_KEY`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `STRIPE_API_KEY`, `STRIPE_WEBHOOK_SECRET`, `JWT_SECRET`, `EXPIRATION_MS`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `EMAIL_USERNAME`, `EMAIL_PASSWORD`. See `env-example` for formats.

## Pipeline

`.github/workflows/deploy.yml`: every PR and push builds the frontend and runs backend tests against Postgres. A push to `main` then deploys on the self-hosted runner: start Postgres and Garage, run `backend/initGarage.sh` (idempotent), `docker compose up -d --build --wait`, and smoke-test `https://$DOMAIN`.

## Local

- Full stack: `cp env-example .env`, fill it in, `docker compose up -d --wait postgres garage && ./backend/initGarage.sh && docker compose up -d --build`, open `https://localhost`.
- Dev loop: see the header of `compose.dev.yml`, then `npm run dev` in `frontend/`. Vite proxies `/api` and `/media` like Caddy does.
