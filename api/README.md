# api — Backpack API

Spring Boot service for note metadata, backlinks, search, and (later) sync and auth.

## Requirements

- Java 21
- Maven 3.9+

## Run

```bash
cd api
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Health check: `GET /actuator/health`.

## Test

```bash
mvn test
```

## Endpoints (Phase 0/1)

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/notes` | List note summaries |
| `POST` | `/api/notes` | Create a note |
| `GET` | `/api/notes/{id}` | Get a note, its outbound links, and backlinks |
| `PUT` | `/api/notes/{id}` | Update a note's content/tags |
| `DELETE` | `/api/notes/{id}` | Delete a note |
| `GET` | `/api/search?q=` | Naive substring search over title/content |
| `GET` | `/actuator/health` | Health check |

## Architecture

Package layout follows clean architecture — see `../ARCHITECTURE.md` for the full rationale:

```text
src/main/java/com/backpack/api/
  domain/          Note, WikiLinkParser, NoteRepository (port) — no Spring dependency
  application/     NoteService — use cases, orchestrates the domain
  infrastructure/
    web/            REST controllers + DTOs
    persistence/    InMemoryNoteRepository (Phase 0/1; swapped for Postgres in Phase 4)
```

## Status

Notes are stored in memory and reset on restart. `docs/ROADMAP.md` (Phase 1) covers wiring up a real Postgres-backed repository; the domain and application layers are written so that swap doesn't touch them.
