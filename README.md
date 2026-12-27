# NexLink — Distributed URL Shortener & Analytics Platform

Full-stack URL shortener built with Java 21, Spring Boot, React, PostgreSQL and Redis.

## Features
- Short URL generation with collision checks and secure random codes
- Optional custom aliases and expiry
- Redirects with click tracking
- Analytics: total clicks, daily clicks, referrers, recent events
- Redis redirect cache with database fallback
- Basic per-IP creation rate limit
- Responsive React dashboard
- Docker Compose and GitHub Actions CI

## Run
Install Docker Desktop, then from this folder:
```bash
docker compose up --build
```
Open http://localhost:5173. Backend health: http://localhost:8080/api/health.

Local app run (PostgreSQL and Redis must already be running):
```bash
cd backend
mvn spring-boot:run
```
In another terminal:
```bash
cd frontend
npm install
npm run dev
```

## API
- `POST /api/urls` — create `{ "originalUrl":"https://example.com", "customAlias":"hello", "expiresAt":null }`
- `GET /api/urls` — list recent links
- `GET /api/urls/{code}/analytics` — analytics
- `DELETE /api/urls/{code}` — delete
- `GET /{code}` — redirect and record click
- `GET /api/health` — health

## Configuration
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `APP_BASE_URL`.

## GitHub
```bash
git init
git add .
git status
git commit -m "Build NexLink URL shortener and analytics platform"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/NexLink.git
git push -u origin main
```

## Production hardening
The sample creation rate limiter is in-memory, not distributed. Before public deployment add authentication/ownership, Redis-backed rate limiting, HTTPS, stricter CORS, abuse detection, and operational monitoring. Run tests and verify the application locally before describing it as production-ready.
