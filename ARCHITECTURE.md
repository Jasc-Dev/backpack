# Architecture

## Goals

Backpack is designed to be **local-first**: the source of truth for a user's notes is a folder of plain Markdown files on their own disk. Everything else — the API, cloud storage, search index — is a derived, syncable view of that folder. This mirrors how Obsidian works, and it's also a good excuse to build a real sync protocol instead of a CRUD app.

The secondary goal is to exercise a specific, deliberate stack, since this repo doubles as a skills portfolio:

- **Remix/React** — main web UI, server-rendered where it helps (note loading, search).
- **Java/Spring Boot** — the backend API and service layer, built with clean architecture (domain / application / infrastructure separation) and real tests.
- **Go** — a small, fast local sync agent; a natural fit for a file-watching daemon shipped as a single binary.
- **AWS** — S3 for blob storage, RDS/DynamoDB for metadata, CloudWatch-style logging.
- **Kubernetes/EKS** — containerized deployment of the API and any background workers.
- **AI-assisted workflows** — Claude Code used for repo scaffolding, review, and (eventually) AI note features (e.g. auto-linking, summarization).

## High-level components

```text
                    ┌─────────────────────┐
                    │   Remix Web App      │
                    │  (editor, graph,     │
                    │   search, backlinks) │
                    └──────────┬───────────┘
                               │ HTTPS / REST (JSON)
                               ▼
                    ┌─────────────────────┐
                    │   Spring Boot API    │
                    │  notes, metadata,    │
                    │  sync, (later) auth  │
                    └──────────┬───────────┘
                               │
              ┌────────────────┼────────────────┐
              ▼                ▼                 ▼
        ┌───────────┐   ┌────────────┐    ┌─────────────┐
        │  S3        │   │ Postgres/  │    │ CloudWatch-  │
        │ note blobs │   │ RDS or     │    │ style logs   │
        │ + attach.  │   │ DynamoDB   │    │              │
        └───────────┘   │ (metadata) │    └─────────────┘
                         └────────────┘

                    ┌─────────────────────┐
                    │   Go Sync Agent      │
                    │  watches local vault,│
                    │  hashes, diffs,      │
                    │  pushes/pulls via API│
                    └─────────────────────┘
```

## Component responsibilities

### `web/` — Remix Web App

- Markdown editor with `[[wiki link]]` autocompletion.
- File tree / vault browser.
- Full-text search UI backed by the API's search endpoint.
- Backlinks panel — "what links here" for the open note.
- Graph visualization of notes and their links.
- Settings (vault location, sync configuration, theme).

Talks to the Spring Boot API over REST/JSON. Server-loader functions handle data fetching so the UI degrades gracefully without client-side JS for read paths.

### `api/` — Spring Boot API

Organized as clean architecture so the domain logic doesn't depend on Spring or any particular datastore:

```text
api/src/main/java/com/backpack/api/
  domain/          Core entities and business rules (Note, Link, Vault) — no framework deps
  application/      Use cases / services that orchestrate the domain (NoteService, SyncService)
  infrastructure/   Spring controllers, JPA/DynamoDB repositories, S3 client, config
```

Responsibilities:
- Note metadata CRUD (title, path, tags, timestamps, links extracted from content).
- Sync API: accepts a batch of local changes (create/update/delete + content hash) from the Go agent and returns the server's view of what changed, so the two sides can reconcile.
- Publishing API (later) — expose a note publicly.
- Auth-ready: request/response shapes and service boundaries assume a user identity will be added, even though auth isn't implemented in the initial scaffold.

### `sync-agent/` — Go Sync Agent

A single static binary that:
1. Watches a local Markdown folder (`fsnotify` or polling fallback).
2. Computes a content hash per file.
3. Detects creates/updates/deletes since the last sync.
4. Calls the Spring Boot sync API to push local changes and pull remote changes.
5. Resolves simple conflicts (last-write-wins initially; a real merge strategy is a stretch goal).

Chosen as Go rather than another Node/Java process because it needs to run continuously in the background with a small footprint, and because it's a deliberate opportunity to demonstrate Go in the stack.

### `deploy/` — Containerization & Kubernetes/EKS

- `deploy/docker/` — Dockerfiles for `api` (and later a sync/indexing worker).
- `deploy/k8s/` — Kubernetes manifests (Deployment, Service, Ingress, ConfigMap) for running the API on EKS. Kept as plain manifests first; a Helm chart is a later milestone once the shape of the config stabilizes.

### AWS

- **S3** — stores raw note Markdown blobs and attachments (images, PDFs). The API is the only thing that talks to S3 directly (agent never gets AWS credentials).
- **RDS (Postgres) or DynamoDB** — note metadata: id, path, title, tags, content hash, timestamps, extracted links. Postgres is the default choice (relational queries for backlinks are natural in SQL); DynamoDB is noted as an alternative if the metadata access pattern turns out to be simple key lookups at scale.
- **CloudWatch-style logging** — structured JSON logs from the API, shipped the same way regardless of whether it's running locally (stdout) or in EKS (CloudWatch via Fluent Bit).
- **Search** — Postgres full-text search initially; OpenSearch is a later milestone if/when ranking and typo-tolerance become important.

## Data flow: editing and syncing a note

1. User edits a note in the Remix UI, or edits the Markdown file directly in their vault folder.
2. If edited locally, the Go sync agent detects the file change via its watcher, hashes the new content, and calls `POST /api/sync` on the Spring Boot API with the diff.
3. The API updates the note's metadata row, re-extracts `[[links]]`, stores the new blob in S3, and returns any remote changes the agent doesn't have yet.
4. The Remix app reads note metadata and content through the API; the graph and backlinks views are derived from the `links` extracted server-side.

## Testing strategy

- `api/` — unit tests for domain/application logic (no Spring context needed), plus a small set of `@SpringBootTest` slice tests for the controllers.
- `sync-agent/` — Go table-driven tests for hashing/diffing logic; the filesystem watcher is exercised with a temp directory in tests.
- `web/` — component/unit tests as the UI grows; scaffold ships with the framework's default test setup wired up.
- CI runs all three test suites on every push (see `.github/workflows/ci.yml`).

## Non-goals (for now)

- Multi-user auth and permissions — the API is structured to add this later, but it isn't implemented yet.
- Real-time collaborative editing.
- Mobile apps.

## Open questions / decisions to revisit

- Postgres vs. DynamoDB for metadata — default to Postgres/RDS until there's a concrete reason to need DynamoDB's scaling model.
- Conflict resolution beyond last-write-wins.
- Whether the graph visualization is computed client-side from fetched links, or server-side via a dedicated endpoint once vaults get large.
