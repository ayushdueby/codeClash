# ⚔️ CodeClash

Real-time 1v1 DSA coding battle platform — Lichess for competitive programming. Two players receive the same problem; an AI (Grok / xAI) judges correctness + code quality and picks the winner. Elo-rated.

## Stack

| Layer | Tech |
|-------|------|
| Backend | Java 21, Spring Boot 3.3, Spring WebSocket (STOMP), Spring Security 6 |
| Database | PostgreSQL 16, Flyway migrations, JPA/Hibernate |
| AI Judge | xAI Grok API (`grok-2-latest`), pluggable interface |
| Frontend | React 18, Vite, TypeScript, Monaco editor, Tailwind CSS |
| Realtime | STOMP over WebSocket (SockJS fallback) |
| Deploy | Single Docker container, Render.com Blueprint |

---

## Local development

### Prerequisites

- Docker + Docker Compose
- Node 20+ (for frontend-only dev)
- Java 21 + Maven (for backend-only dev)

### Quickstart with Docker Compose

```bash
cp .env.example .env
# Edit .env — at minimum set JWT_SECRET to a 32+ char random string
docker compose up --build
```

App is available at **http://localhost:8080**.

> The mock judge (`JUDGE_PROVIDER=mock`) requires no API key and works
> fully offline. It uses code length as a heuristic.

### Frontend-only dev (with HMR)

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173 (proxied to :8080)
```

Start the backend separately:

```bash
# Requires a local Postgres on :5432 (or `docker compose up postgres`)
mvn spring-boot:run
```

### Using the real Grok judge

```bash
# In .env:
JUDGE_PROVIDER=grok
XAI_API_KEY=your_xai_api_key_here
GROK_MODEL=grok-2-latest
```

---

## Running tests

```bash
mvn test   # requires Docker (Testcontainers spins up a real Postgres)
```

All tests pass with `JUDGE_PROVIDER=mock` and no external API key.

---

## Deploying to Render

### One-click Blueprint

1. Fork this repo.
2. Go to [render.com/deploy](https://render.com/deploy) and link your fork.
3. Render reads `render.yaml` and creates:
   - A **web service** (Docker, free tier)
   - A **managed Postgres** instance
4. Set the following environment variables in the Render dashboard:
   - `XAI_API_KEY` — your xAI API key (mark as secret)
   - `JUDGE_PROVIDER` — set to `grok` once key is set (default: `mock`)
   - `CORS_ORIGINS` — your Render service URL, e.g. `https://codeclash.onrender.com`
5. Render injects `DATABASE_URL` from the managed Postgres automatically.
   The app converts `postgres://` → `jdbc:postgresql://` at startup.

### Render gotchas

| Issue | Resolution |
|-------|-----------|
| `$PORT` binding | Spring reads `${PORT:8080}` — works automatically |
| `postgres://` URL form | `DatabaseUrlConverter` rewrites it to JDBC form at startup |
| Free tier sleeps after 15 min idle | WS client has 3s reconnect delay — clients reconnect transparently |
| Cold start is slow (JVM + DB migrations) | Health check path `/api/leaderboard` has a 60s grace period |

---

## Architecture

```
Browser ──HTTP──▶ Spring Boot (serves React SPA + REST API)
        ──WS───▶  STOMP broker (matchmaking, battle events)
                      │
                      ├── Matchmaking pool (ConcurrentHashMap, 1s tick)
                      ├── Battle state machine
                      └── AI Judge (Grok API, virtual thread, 60s timeout)
                              │
                         PostgreSQL (users, matches, submissions)
```

### WebSocket message flow

```
Client A         Server              Client B
  │──JOIN QUEUE──▶│                    │
  │               │──JOIN QUEUE────────│
  │               │ [1s tick: pair A+B]│
  │◀─MATCH_FOUND──│──MATCH_FOUND──────▶│
  │  (problem,    │                    │
  │   opponent,   │                    │
  │   deadline)   │                    │
  │──SUBMIT───────▶│                    │
  │               │──OPPONENT_SUBMITTED▶│
  │               │ [judge on vthread] │
  │◀─RESULT───────│──RESULT────────────▶│
```

### Elo rating

Standard Elo, K=32. Score: 1.0 win, 0.5 draw, 0.0 loss.

```
E_A = 1 / (1 + 10^((R_B - R_A)/400))
delta_A = K * (score_A - E_A)
```

---

## Project structure

```
codeclash/
├── src/main/java/com/codeclash/
│   ├── config/          # Security, WebSocket, Judge, DB URL converter
│   ├── controller/      # REST + STOMP controllers
│   ├── domain/          # JPA entities (User, Problem, Match, Submission)
│   ├── dto/             # Record DTOs + WebSocket payload records
│   ├── repository/      # Spring Data JPA repositories
│   ├── security/        # JWT util, filter, WS interceptor, UserDetailsService
│   ├── service/         # Auth, Elo, Matchmaking, Battle services
│   │   └── judge/       # CodeJudge interface, GrokCodeJudge, MockCodeJudge
│   └── websocket/       # SessionDisconnectListener
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/    # V1__init.sql, V2__seed_problems.sql
├── src/test/            # Unit + integration tests (Testcontainers)
├── frontend/            # React 18 + Vite + TypeScript
│   └── src/
│       ├── api/         # Typed API client + DTO types
│       ├── hooks/       # useStompClient, useCountdown
│       ├── pages/       # Login, Lobby, Battle, Result, Leaderboard, Profile
│       └── store/       # Auth store (localStorage)
├── Dockerfile           # Multi-stage build
├── docker-compose.yml   # Local dev (app + postgres)
├── render.yaml          # Render Blueprint
└── .env.example
```

---

## Assumptions

- Java language only (starter code and judging rubrics are Java-specific). Adding more languages is a UI + judge-prompt change.
- Match duration is 15 minutes (configurable via `APP_MATCH_DURATION_MINUTES`).
- Elo band starts at ±200 and widens by 50 every 10 seconds of waiting, up to ±800.
- Problems are picked uniformly at random from the seeded pool.
- Re-submission is not allowed; the first submit is final.
