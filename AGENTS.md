# AGENTS.md

This file provides guidance to Codex (Codex.ai/code) when working with code in this repository.

## Project Overview

JHAS (Java Home Automation System) is a reactive home automation backend (Spring Boot + WebFlux + MongoDB) with an Angular 18 SSR frontend. Sensors push readings to the backend, which stores them using the **bucket pattern** (one document per hour per sensor). SensorActions allow the backend to trigger HTTP calls to IoT devices.

## Commands

### Backend (Spring Boot)

```bash
# Build and run tests (requires Docker for Testcontainers)
./mvnw test

# Run a single test class
./mvnw test -Dtest=SensorDataBucketServiceImplTest

# Run a single integration test class
./mvnw test -Dtest=SensorDataBucketIntegrationTest

# Run the application (dev profile is active by default)
./mvnw spring-boot:run

# Build JAR
./mvnw package
```

Required environment variables for running locally:
`DB_USER`, `DB_PASSWORD`, `DB_ADDRESS`, `DB_PORT`, `DB_NAME`, `ALLOWED_ORIGINS`

### Local MongoDB (Docker)

```bash
docker compose -f src/docker/mong-compose.yml up -d
# Credentials: jhas_test / jhas_password_test (app), testAdminWebPanel/testAdmin123 (mongo-express at :8082)
# MongoDB exposed on port 27018
```

### Frontend (Angular)

```bash
cd src/webapp/jhas
npm install
npm start          # dev server with proxy to backend at localhost:8081
npm run build      # production build to dist/
npm test           # karma unit tests
```

## Architecture

### Backend

**Functional Web layer** — routes are defined in `web/router/` classes (`SensorRouter`, `SensorDataBucketRouter`, `SensorActionRouter`) and delegate to handler classes in `web/handler/`. There are no `@RestController` annotations; use the Router+Handler pattern for all new endpoints.

**Service layer** — interfaces in `service/`, implementations in `service/impl/`. Dependencies injected via constructor (no field injection).

**Domain** — immutable-style domain objects using static factory methods (`createForSave`, `createForUpdate`) and the Builder pattern. MongoDB reactive repositories extend `ReactiveMongoRepository`. Because `@DocumentReference` is not supported in reactive Spring Data, related documents are stored by name/id and fetched manually.

**Bucket pattern** — `SensorDataBucketServiceImpl` aggregates sensor readings into one-hour buckets. Each bucket stores a list of `SensorData` entries plus running totals (`summarizedValue`, `transactionsCount`, `averageOfReadings`). On insert, it looks up an existing bucket for the current hour; if found, it appends and recalculates; if not, it creates a new one. `DuplicateKeyException` is retried with exponential backoff (up to 3 attempts).

**SensorAction execution** — `SensorActionServiceImpl.executeRequest` builds a reactive `WebClient` request from the stored `query` URL, optional headers, and `RequestType` (GET/POST/PUT/DELETE), then fires it at the IoT device and returns the JSON response as `Map<String, Object>`.

**Configuration** — profiles `dev` (default) and `prod`. App config in `src/main/resources/application.yml` + per-profile overrides. `ApplicationProperties` binds custom properties. `WebConfig` sets CORS `allowed_origins`.

### Frontend

Standalone Angular 18 app with SSR (`app.config.server.ts`). Routes: `/` (home/sensor cards), `/sensor` (sensor list), `/sensor-form/new|edit/:name` (sensor CRUD), `/data[/:sensorName]` (time-series data viewer), `/action` (sensor action management).

Services (`sensor.service.ts`, `sensor-action.service.ts`, `sensor-data-bucket.service.ts`) call `environment.API_URL` (`http://localhost:8081/api` in dev). A shared `modal.service.ts` drives the global modal component.

### Testing

- **Unit tests** (no Spring context): `src/test/java/.../service/impl/` — pure Reactor/Mockito tests.
- **Integration tests** extend `AbstractMongoContainerTest`, which spins up a real MongoDB 4.4.18 container via Testcontainers. Do not mock the database in integration tests.
- **Web integration tests** extend `AbstractMongoContainerTest` and use `@WebFluxTest` + WireMock for external HTTP calls (`SensorActionControllerIntegrationTest`).

## Suggested commit message

End every task response with one short English commit message in a fenced code block. Follow Conventional Commits (`type(scope): summary`, with an optional scope). Use an imperative verb, describe the task accurately, and omit the trailing period.
