# Green SM Platform

A hybrid ride-hailing platform.

## Platform
- Passenger: React 19.3.1 + TypeScript web application.
- Admin: React 19.3.1 + TypeScript web application.
- Driver: React Native 0.89.1 + native Android/iOS project foundations.
- Backend: Java 21 + Spring Boot 4.0.10, initially a domain-oriented modular monolith.

## Repository layout
```text
apps/
  passenger-web/
  admin-web/
  driver-mobile/
    android/
    ios/
backend/
  platform-api/
infrastructure/
  docker/
  database/
  observability/
  scripts/
docs/
```

## Toolchain
- Node.js: `.nvmrc` (26.15.0)
- npm: 11.21.3
- Java: 21
- Maven: 3.10.3 via committed Maven Wrapper 3.4.0.
- Driver Android: Gradle 9.4.1, compile/target SDK 36, Build Tools 36.0.0, NDK 28.2.13676358, Kotlin 2.3.21.

## Backend
From repository root:

```bash
cd backend/platform-api
./mvnw verify
./mvnw spring-boot:run
```

- API smoke endpoint: `GET /api/v1/system/ping`
- Health endpoint: `GET /actuator/health`

## Local database

The development database uses PostgreSQL 18 with PostGIS 3.7.

```bash
cp .env.example .env
# Replace POSTGRES_PASSWORD and DB_PASSWORD in .env with a strong local password.
docker compose --env-file .env -f infrastructure/docker/docker-compose.yml up -d
```

When running the backend against this database, set `DB_MIGRATIONS_ENABLED=true` and provide `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Flyway is disabled by default so the backend scaffold can still start without a local database.

## Web clients
From repository root:

```bash
nvm use
npm ci
npm run typecheck
npm run build
```

## Driver mobile
The React Native app shell, native Android/iOS project foundations, typed TurboModule contract, Android foreground location service, iOS Core Location module, and bounded local SQLite queues are committed. Backend session integration, batch upload, native build verification, and physical-device lifecycle tests remain in progress; see [apps/driver-mobile/README.md](apps/driver-mobile/README.md).

## Engineering principles
- Repository first; reuse before build.
- Architecture and requirements before implementation.
- Traceability from requirement to design, implementation, test, and evidence.
- Security, privacy, observability, testability, and operational readiness are baseline concerns.
- Mark work DONE only after acceptance criteria and verification evidence exist.

## Status
Backend and web foundations passed CI. Driver Mobile JavaScript/TypeScript foundation passed earlier CI; native location implementation is committed and awaits updated build/test evidence and physical-device validation.
\n## Identity and authentication\n\nGreen SM uses Keycloak as the central OIDC provider, with Google configured as an upstream identity provider. See [Identity and Access](docs/IDENTITY_AND_ACCESS.md) for local Keycloak startup, realm/client setup, Google broker configuration, and backend token validation.\n