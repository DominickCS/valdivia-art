# Deploying

One host runs the whole stack via `compose.yml`: Caddy (TLS + static frontend + routing), the Spring backend, Postgres, and Garage (S3). Caddy is the only service with published ports.

| Request | Served by |
| --- | --- |
| `www.$DOMAIN/*` | 301 to `https://$DOMAIN` |
| `$DOMAIN/api/*` | backend |
| `$DOMAIN/media/*` | Garage bucket website (artwork images) |
| everything else on `$DOMAIN` | the built frontend (SPA fallback to `index.html`) |

## Prerequisites

- DNS A (and AAAA if the host has IPv6) records for `$DOMAIN` and `www.$DOMAIN` pointing at the host.
- Ports 80 and 443 (TCP, plus 443/UDP for HTTP/3) reachable from the internet; Caddy needs them to obtain Let's Encrypt certificates.
- Docker with the Compose plugin.

## First deploy

```sh
git clone https://github.com/DominickCS/valdivia-art.git && cd valdivia-art
cp env-example .env   # fill in every value; see the comments for formats
docker compose up -d --wait postgres garage
./backend/initGarage.sh
docker compose up -d --build --wait
```

Then in the Stripe dashboard (live mode), add the webhook endpoint `https://$DOMAIN/api/webhook` for `checkout.session.completed` and put its signing secret in `STRIPE_WEBHOOK_SECRET`.

## Updating

```sh
git pull --ff-only
docker compose up -d --build --wait --remove-orphans
docker image prune -f
```

`initGarage.sh` is idempotent; rerun it only if Garage's volumes were recreated.

## Changing the domain

Point the new hostname's DNS at the host, set `DOMAIN` in `.env`, run the update commands, and change the Stripe webhook endpoint. Stored image URLs are relative (`/media/<id>`), so existing artwork survives the move.

## CI

`.github/workflows/ci.yml` builds the frontend and runs the backend tests against Postgres on every PR and push to `main`. It does not deploy.

## Local

- Full stack: set `DOMAIN=localhost` in `.env`, run the first-deploy commands, open `https://localhost`.
- Dev loop: see the header of `compose.dev.yml`, then `npm run dev` in `frontend/`. Vite proxies `/api` and `/media` like Caddy does.
