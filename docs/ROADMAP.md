# Roadmap

Phased so each milestone ships something runnable, and so the skills you want to demonstrate (Java/Spring Boot, Remix, Go, AWS, Kubernetes/EKS, AI-assisted workflows) show up roughly in this order.

## Phase 0 — Scaffold (this commit)

- Repo structure, docs, and a minimal buildable "hello world" for each component.
- `api/`: Spring Boot app with a health endpoint and one passing test.
- `web/`: Remix app that renders a placeholder home page.
- `sync-agent/`: Go CLI that parses flags and prints its config; one passing test.
- `deploy/`: Dockerfiles + basic Kubernetes manifests (not yet deployed anywhere).
- CI: build + test all three components on push.

## Phase 1 — Local notes, no sync

- `api`: Note domain model, CRUD endpoints backed by an embedded/local Postgres (via Testcontainers in tests, docker-compose locally).
- `api`: Extract `[[wiki links]]` from note content on save; store as a `links` table.
- `web`: Vault browser (file tree) and Markdown editor wired to the API. Create/edit/delete a note end-to-end.
- `web`: Backlinks panel — "what links here" for the open note.
- Goal: you can run `api` + `web` locally and use it as a real (if basic) note app, no cloud dependency yet.

## Phase 2 — Search and graph

- `api`: Full-text search endpoint (Postgres `tsvector` first).
- `web`: Search UI.
- `web`: Graph visualization of notes/links (client-side rendering from the links the API already returns).
- Add integration tests around link extraction and search ranking.

## Phase 3 — Go sync agent

- `sync-agent`: File watcher (`fsnotify`) over a local vault folder, content hashing, and a local change log.
- `api`: `POST /api/sync` endpoint that accepts a batch of local changes and returns server-side changes since the agent's last known state.
- `sync-agent`: Push/pull loop against the API; last-write-wins conflict resolution.
- End-to-end test: edit a file on disk, confirm it round-trips through the agent into the API and back out to `web`.

## Phase 4 — AWS integration

- `api`: Swap local blob storage for S3 (note content + attachments).
- `api`: Move metadata to RDS Postgres (or evaluate DynamoDB if the access pattern justifies it — see `ARCHITECTURE.md`).
- Structured JSON logging, shippable to CloudWatch.
- IAM roles/policies scoped narrowly to what the API actually needs (S3 bucket, RDS instance).

## Phase 5 — Kubernetes/EKS deployment

- Finish `deploy/k8s/` manifests: Deployment, Service, Ingress, ConfigMap/Secret for the API.
- Stand up an EKS cluster (or document the setup if run only intermittently to control cost).
- CI/CD: build and push container images, deploy to EKS on merge to main (or manually triggered).
- Optional: Helm chart once the manifest set stabilizes.

## Phase 6 — Polish and stretch goals

- Auth (so the "auth-ready" service design in `api` actually gets exercised).
- AI-assisted note features: auto-suggested links, note summarization, semantic search — using Claude via the Anthropic API from the backend.
- Publishing API — share a note as a public read-only page.
- Better conflict resolution in the sync agent (three-way merge instead of last-write-wins).
- OpenSearch if Postgres full-text search stops being good enough.

## Non-milestone, ongoing

- Keep `docs/` and `ARCHITECTURE.md` current as decisions change — treat significant decisions as lightweight ADRs (`docs/adr/NNN-title.md`) rather than editing history away.
- Keep CI green; don't let a phase "finish" with failing or skipped tests.
