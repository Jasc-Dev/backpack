# deploy — Containerization & Kubernetes/EKS

## Docker images

Build from the repo root so each Dockerfile can `COPY` its module's sources:

```bash
docker build -f deploy/docker/api.Dockerfile -t backpack-api:latest .
docker build -f deploy/docker/sync-agent.Dockerfile -t backpack-sync-agent:latest .
```

The sync agent's image isn't deployed to Kubernetes today (it's meant to run on a user's machine), but the Dockerfile exists so it can also ship as a container for headless/server-side sync workers later.

## Kubernetes / EKS

`deploy/k8s/` holds plain manifests (no Helm yet — see `docs/ROADMAP.md` Phase 5) for running the API:

```bash
kubectl apply -k deploy/k8s
```

This creates:

- `backpack` namespace
- `backpack-api` Deployment (2 replicas, readiness/liveness probes against `/actuator/health`)
- `backpack-api` Service (ClusterIP)
- `backpack-api` Ingress (assumes the AWS Load Balancer Controller on EKS; update the `host` before applying)

Push the built image to a registry the cluster can pull from (e.g. ECR) and update `api-deployment.yaml`'s `image:` field before applying — `latest` is a placeholder.

## Status

Manifests are written but not yet applied to a live cluster. Phase 5 of the roadmap covers standing up EKS and wiring CI to build/push/deploy on merge.
