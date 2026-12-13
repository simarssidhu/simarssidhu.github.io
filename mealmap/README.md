# MealMap

Canadian meal-planning, fridge-inventory, social-recipe capture, and commute
grocery-optimization app. See `SPEC.md` for the product spec and `AGENTS.md`
for domain invariants.

- `backend/` — Python 3.12 + FastAPI + SQLAlchemy (SQLite for local dev,
  PostgreSQL in production)
- `android/` — Kotlin + Jetpack Compose (Material 3), Hilt, Room, WorkManager,
  Retrofit

## Status

Working prototype, being productionized in phases:

1. **Production foundations (done):** environment-based config, PostgreSQL
   driver + hosted-URL normalization, demo seeding/auto-DDL disabled in
   production, scoped CORS, `/health` + `/ready`, Dockerfile +
   docker-compose, configurable Android API endpoint with an HTTPS guard on
   release builds, cleartext HTTP limited to emulator/localhost, fallback
   recipe parses flagged `needs_review` instead of silently inventing data.
2. **Accounts & real data (next):** authentication (replace the hardcoded
   demo user), per-user authorization on every endpoint, real store/SKU/flyer
   data source, recipe-ingest review/edit flow.
3. **Release:** signed AAB, Play Console listing, privacy policy, crash
   reporting, CI.

Known prototype limitations until phase 2 lands: no auth (single hardcoded
demo user), seed recipes/stores/prices are sample data, social-URL ingest
falls back to placeholder ingredients when a page cannot be parsed (now
flagged `needs_review`), and the Instacart button is a search deep link, not
a cart integration.

## Run the backend locally

Zero-setup (SQLite + demo seed):

```bash
cd backend
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements-dev.txt
uvicorn app.main:app --reload --port 8000
# http://localhost:8000/health  ·  http://localhost:8000/docs
pytest
```

With PostgreSQL (closer to production):

```bash
docker compose up --build   # from mealmap/
```

## Run the Android app

Open `android/` in Android Studio, or:

```bash
cd android
./gradlew testDebugUnitTest
./gradlew installDebug   # emulator reaches the dev backend at 10.0.2.2:8000
```

Point the app at a real backend at build time (release builds refuse
non-HTTPS endpoints):

```bash
./gradlew assembleRelease -PmealmapApiBaseUrl=https://api.your-domain.example/
# or: MEALMAP_API_BASE_URL=https://api.your-domain.example/ ./gradlew assembleRelease
```

## Deploy the backend

Any Docker host works (Render, Railway, Fly.io, a VPS). Build
`backend/Dockerfile`, then set environment variables in the host dashboard —
never commit real values:

| Variable | Production value |
|---|---|
| `ENVIRONMENT` | `production` |
| `DATABASE_URL` | PostgreSQL URL from your provider (`postgres://` is fine) |
| `SEED_DEMO_DATA` | `false` |
| `AUTO_CREATE_TABLES` | `false` (apply `backend/migrations/001_init.sql` instead) |
| `CORS_ORIGINS` | your domain(s), comma-separated |

Health check path: `/ready`.

### Vercel + Neon (fastest live backend)

`backend/vercel.json` + `backend/api/index.py` deploy the FastAPI app as a
Vercel Python function. Create a free Neon Postgres database, then set in
Vercel project environment variables: `DATABASE_URL` (Neon connection
string), `ENVIRONMENT=production`, `AUTO_CREATE_TABLES=true` and
`SEED_DEMO_DATA=true` for the first deploy (creates tables + demo seed;
turn both off afterwards), `CORS_ORIGINS=*` until a web client exists.
Verify `https://<project>.vercel.app/ready`, then build the APK with that
URL: Actions -> MealMap Android -> Run workflow -> `api_base_url`.

## One-time repo cleanup

Build artifacts were committed with the initial prototype. `.gitignore` now
covers them; untrack the existing copies once:

```bash
git rm -r --cached mealmap/backend/.venv mealmap/backend/__pycache__ \
  mealmap/android/.gradle mealmap/android/local.properties mealmap.db
git commit -m "Stop tracking MealMap build artifacts"
```

## What the owner needs to decide/provide for a full-scale launch

1. **Scope:** personal/family app, or public Play Store release? Android-only
   or iOS later?
2. **Accounts only you can create:** a Postgres + hosting account (e.g.
   Supabase + Render/Railway/Fly), Google Play Console (for public release),
   and optionally an LLM API account for high-quality recipe parsing. Keys go
   in host dashboards / secure storage, never in chat or git.
3. **Identity:** final app name, package ID (currently `com.mealmap.app`),
   support email, and a domain if you want `api.yourdomain` instead of a
   host-provided URL.
4. **Real-world inputs:** your actual commute corridor and the stores you
   shop at, household size/dietary needs, and real TikTok/Instagram/YouTube
   links to test recipe capture against.
5. **Budget:** hosting/database/LLM usage is small at personal scale but not
   zero; pick a monthly ceiling.
