# Multi-stage build for the sync-agent CLI.
# Build from the repo root:  docker build -f deploy/docker/sync-agent.Dockerfile -t backpack-sync-agent .

FROM golang:1.22-bookworm AS build
WORKDIR /build
COPY sync-agent/go.mod ./
RUN go mod download
COPY sync-agent/ ./
RUN CGO_ENABLED=0 go build -o /out/sync-agent .

FROM gcr.io/distroless/static-debian12
COPY --from=build /out/sync-agent /sync-agent
ENTRYPOINT ["/sync-agent"]
