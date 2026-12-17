# SnipBin

**A lightweight, self-hosted pastebin service for sharing text snippets and source code.**

SnipBin is a Pastebin-inspired application built with Java, Spring Boot, and React. It provides a simple way to create and share text snippets with configurable expiration times, backed by object storage and caching infrastructure.

## Features

- **Paste Management** — Create and retrieve text snippets.
- **Expiration (TTL)** — Configure how long a paste remains available.
- **Raw Content** — Retrieve paste content directly.
- **Object Storage** — Store paste content in Amazon S3-compatible storage.
- **Redis Caching** — Cache frequently accessed data.
- **CDN Simulation** — Use Varnish to simulate CDN caching and cache invalidation locally.
- **REST API** — Backend APIs documented with OpenAPI/Swagger.
- **Web Interface** — React-based frontend with CodeMirror editor.
- **Scheduled Cleanup** — Periodically remove expired pastes.

## Architecture

```mermaid
flowchart TB
    Client[Browser / Client]
    Nginx[Nginx - Web Server]
    API[Spring Boot API]
    Redis[(Redis)]
    DB[(PostgreSQL)]
    S3[(S3 / LocalStack)]
    CDN[Varnish - CDN Cache]

    Client --> Nginx
    Client --> CDN
    Nginx --> API
    CDN --> API
    API --> Redis
    API --> DB
    API --> S3
```

### Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 25, Spring Boot 4 |
| Frontend | React 19, TypeScript, Vite |
| Code Editor | CodeMirror |
| UI Framework | Material UI |
| Database | PostgreSQL 18 |
| Cache | Redis 8 |
| Object Storage | AWS S3 |
| Local AWS Environment | LocalStack |
| CDN Simulation | Varnish 9 |
| Web Server | Nginx |
| API Documentation | Springdoc OpenAPI |
| Build Tool | Gradle (Kotlin DSL) |
| Containerization | Docker, Docker Compose |

## Expiration Policies

SnipBin supports configurable paste expiration durations.

| Policy | Duration |
|---|---:|
| 1 Hour | 3,600 seconds |
| 1 Day | 86,400 seconds |
| 1 Month | 2,592,000 seconds |
| 1 Quarter | 7,776,000 seconds |
| 1 Year | 31,104,000 seconds |

Expiration durations are fixed in seconds (30 days for a month, 90 days for a quarter, and 360 days for a year).

## Getting Started

### Prerequisites

- Java 25
- Node.js and npm
- Docker and Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/vutiendat3601/snipbin.git

cd snipbin
```

### 2. Configure LocalStack

Configure your LocalStack environment in:

```text
docker/.env
```

Provide the required LocalStack configuration and authentication token if your setup requires one.

### 3. Start infrastructure

Start the local infrastructure:

```bash
docker compose -f compose.local.yaml up -d
```

This starts:

- PostgreSQL
- Redis
- LocalStack
- Varnish
- Nginx

### 4. Run the backend

Start the Spring Boot application:

```bash
./gradlew bootRun
```

The backend runs on:

```text
http://localhost:8080
```

### 5. Run the frontend

Install dependencies and start the development server:

```bash
cd ui

npm install

npm run dev
```

To create a production build:

```bash
npm run build
```

The production build is generated in `ui/dist`.

## Docker Deployment

The repository includes a Docker Compose configuration for running the application and its supporting services.

Build the frontend first:

```bash
cd ui
npm install
npm run build
cd ..
```

Start the application stack:

```bash
docker compose up -d
```

The backend container image is published as:

```text
vutiendat3601/snipbin
```

## Local Endpoints

| Service | URL |
|---|---|
| Web Application | http://localhost |
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Varnish CDN | http://localhost:9000 |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |
| LocalStack | http://localhost:4566 |

## Development

### Backend

Run tests:

```bash
./gradlew test
```

Apply code formatting:

```bash
./gradlew spotlessApply
```

Verify code formatting:

```bash
./gradlew spotlessCheck
```

### Frontend

Build:

```bash
cd ui
npm run build
```

Run tests:

```bash
npm test
```

Run UI tests:

```bash
npm run test:ui
```

## Project Structure

```text
snipbin/
├── docker/
│   ├── default.vcl
│   ├── nginx.conf
│   └── localstack-create-bucket.sh
├── docs/
├── src/
│   └── main/
│       ├── java/
│       └── resources/
├── ui/
│   ├── src/
│   ├── tests/
│   └── package.json
├── compose.yaml
├── compose.local.yaml
├── build.gradle.kts
└── settings.gradle.kts
```

## License

See the repository for licensing information.

---

**Built with Java, Spring Boot, React, and a passion for understanding modern backend infrastructure.**