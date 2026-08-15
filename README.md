# Backpack

A local-first, Obsidian-style Markdown knowledge graph app — built as a portfolio project to demonstrate a full-stack, cloud-native skill set: **Java/Spring Boot, Remix/React, Go, AWS, and Kubernetes/EKS**, with AI-assisted developer workflows throughout.

## What it does

Backpack lets you keep a folder ("vault") of Markdown notes on your own machine, link them together with `[[wiki links]]`, browse backlinks, search across the vault, and visualize how notes connect as a graph — all working offline first, with optional sync to the cloud.

## Why this project exists

This repo is a portfolio piece built to be structured like a real product, not a tutorial: clean architecture, tests, CI, containerized deployment, and documentation a reviewer can actually follow. See [`docs/ROADMAP.md`](docs/ROADMAP.md) for the build plan and [`ARCHITECTURE.md`](ARCHITECTURE.md) for the system design and the reasoning behind each technology choice.

## Repo layout

```text
backpack/
  web/            Remix + TypeScript web UI (editor, vault browser, search, backlinks, graph, settings)
  api/            Spring Boot API (note metadata, sync API, service layer)
  sync-agent/     Go CLI/daemon that watches a local vault and syncs it to the API
  deploy/
    docker/       Dockerfiles for api and sync-agent
    k8s/          Kubernetes manifests for deploying the API (and workers) to EKS
  docs/           Design docs, roadmap, ADRs
  .github/
    workflows/    CI pipelines (build + test for each component)
```

## Components

| Component | Stack | Purpose |
|---|---|---|
| `web/` | Remix, React, TypeScript | Main UI: Markdown editor, vault browser, search, backlinks panel, graph view |
| `api/` | Java 21, Spring Boot 3 | Note metadata, sync API, (later) auth and publishing |
| `sync-agent/` | Go | Watches a local Markdown folder, hashes files, detects changes, pushes/pulls via the API |
| `deploy/` | Docker, Kubernetes/EKS | Containerizes and deploys `api` (and later a sync/indexing worker) |

## Local development

Each component can be run independently while the product matures. See the README in each directory for its own setup instructions:

- [`web/README.md`](web/README.md)
- [`api/README.md`](api/README.md)
- [`sync-agent/README.md`](sync-agent/README.md)
- [`deploy/README.md`](deploy/README.md)

## Status

This is the initial scaffold: each component builds, has a minimal working "hello world" slice, and a passing test. Feature work proceeds phase by phase per the roadmap.

## License

MIT — see [`LICENSE`](LICENSE).
