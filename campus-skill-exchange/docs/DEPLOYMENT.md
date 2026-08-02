# Deployment Guide

## Option 1: Docker Compose on a single VM

Good enough for a portfolio/demo deployment (e.g. a $6/mo VPS).

1. Install Docker + Docker Compose on the server.
2. Copy the repo to the server (`git clone` or `scp`).
3. Create a `.env` file at the repo root:
   ```
   DB_PASSWORD=some-strong-password
   JWT_SECRET=a-long-random-string
   MAIL_USERNAME=you@gmail.com
   MAIL_PASSWORD=app-specific-password
   ```
4. `docker compose up -d --build`
5. Point a domain at the server and put a reverse proxy (Caddy/Nginx/Traefik)
   in front of port 3000 (frontend) for TLS termination. Caddy example:
   ```
   yourdomain.com {
       reverse_proxy localhost:3000
   }
   ```

## Option 2: Split deployment (managed DB + PaaS)

- **Database**: provision a managed MySQL 8 instance (PlanetScale, RDS,
  Railway, etc.) and set `SPRING_DATASOURCE_URL` / `DB_USERNAME` /
  `DB_PASSWORD` accordingly.
- **Backend**: deploy the `backend/Dockerfile` image to Render, Railway, Fly.io,
  or any container host. Set the same environment variables as in
  `docker-compose.yml`.
- **Frontend**: deploy `frontend/` as a static build to Vercel/Netlify, or
  serve the `frontend/Dockerfile` image behind the same host as the backend.
  Set `VITE_API_BASE_URL` and `VITE_WS_URL` to the backend's public URL at
  build time.

## Scaling notes

- **WebSocket broker**: `WebSocketConfig` uses Spring's simple in-memory STOMP
  broker, which only works with a single backend instance. To run multiple
  backend replicas, swap `registry.enableSimpleBroker(...)` for
  `enableStompBrokerRelay(...)` pointed at RabbitMQ or ActiveMQ.
- **Certificate storage**: PDFs are written to `app.certificate.storage-path`
  on local disk. For multi-instance deployments, point this at a shared
  volume or swap the write in `CertificateServiceImpl` for an S3-compatible
  object store.
- **Database migrations**: `ddl-auto: update` is convenient for development
  but not recommended for production. Introduce Flyway or Liquibase once the
  schema stabilizes, and switch `ddl-auto` to `validate`.

## Health checks

- Backend: `GET /api/actuator/health` (public, no auth required)
- Database: handled by the `mysql` service healthcheck in `docker-compose.yml`

## Backups

If self-hosting MySQL via Docker Compose, schedule regular dumps of the
`mysql_data` volume (e.g. `mysqldump` via a cron job) since the platform
holds user accounts, ratings, and certificate records.
