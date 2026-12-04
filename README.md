# best-practice

A Spring Boot 4 + PostgreSQL app, used to practice doing CI/CD properly.

## What you need

- JDK 21
- Docker Desktop, running. The tests start their own Postgres with Testcontainers, so they need Docker too.

## First-time setup

Copy the example settings and set your own password:

```
Copy-Item .env.example .env
```

## Everyday commands

| What | Command |
|---|---|
| Start only Postgres (then run the app from your IDE) | `docker compose up -d` |
| Start Postgres and the app in Docker, on http://localhost:8080 | `.\mvnw.cmd clean package` first (the image packages that jar; "clean" removes old jars), then `docker compose --profile app up -d --build` |
| Stop everything | `docker compose --profile app stop` |
| Build and run all tests | `.\mvnw.cmd verify` on Windows, `./mvnw verify` on Linux/Mac |
| Check the app is healthy | http://localhost:8080/actuator/health |

## CI/CD

The pipeline is in `.github/workflows/pipeline.yaml`:

- Every pull request and every push to main: build and run the tests.
- Every push to main, after the tests pass: put the jar from that same build into a Docker image (nothing is compiled twice) and push it to `ghcr.io/mohtaseb11/best-practice`, tagged with the commit SHA and `latest`.
- Deploying: not set up yet.

Dependabot (`.github/dependabot.yml`) opens pull requests every week when dependencies, actions or base images have updates.
