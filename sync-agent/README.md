# sync-agent — Backpack Sync Agent

Go CLI that will watch a local Markdown vault and sync it with the Backpack API.

## Requirements

- Go 1.22+

## Build & run

```bash
cd sync-agent
go build -o bin/sync-agent .
./bin/sync-agent -vault /path/to/your/notes
```

## Test

```bash
go test ./...
```

## Status (Phase 0)

Scans a vault directory, hashes every `.md` file, and prints a summary. No watching or network sync yet — see `../docs/ROADMAP.md` (Phase 3) for the plan: an `fsnotify` watcher, a change log, and a push/pull loop against `POST /api/sync` on the Spring Boot API.

## Layout

```text
main.go              CLI entry point: flag parsing, wires config to internal/vault
internal/vault/       Scan (hash every .md file) and Diff (compare two scans)
```
