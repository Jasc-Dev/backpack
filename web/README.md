# web — Backpack Web App

Remix + React + TypeScript UI for Backpack.

## Requirements

- Node.js 20+

## Setup

```bash
cd web
cp .env.example .env   # point API_BASE_URL at your running api/
npm install
npm run dev
```

`npm install` generates `package-lock.json`, which isn't committed yet. Commit it after your first install so CI can cache dependencies (see `.github/workflows/ci.yml`).

The dev server prints a local URL (default `http://localhost:5173`).

## Scripts

| Command | Purpose |
|---|---|
| `npm run dev` | Start the Vite/Remix dev server |
| `npm run build` | Production build |
| `npm start` | Serve the production build |
| `npm run typecheck` | `tsc --noEmit` |
| `npm test` | Run unit tests (Vitest) |

## Structure

```text
app/
  routes/          File-based routes (vault browser, editor, search, graph, settings)
  components/       VaultTree, Editor, BacklinksPanel, GraphView
  lib/              api.ts (typed client for the Spring Boot API), links.ts (wiki-link parsing)
```

## Status

This is a Phase 0 scaffold: routes render placeholder UI wired to a typed API client, but the API calls will fail until `api/` is running with real endpoints (Phase 1). See `../docs/ROADMAP.md`.
