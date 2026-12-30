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

## Web clients
From repository root:

```bash
nvm use
npm ci
npm run typecheck
npm run build
```

## Driver mobile
The React Native app shell and generated Android/iOS project foundations are committed. Android Gradle and iOS Simulator build verification is running in GitHub Actions. Background location collection is not implemented yet; see [apps/driver-mobile/README.md](apps/driver-mobile/README.md).

## Engineering principles
- Repository first; reuse before build.
- Architecture and requirements before implementation.
- Traceability from requirement to design, implementation, test, and evidence.
- Security, privacy, observability, testability, and operational readiness are baseline concerns.
- Mark work DONE only after acceptance criteria and verification evidence exist.

## Status
Backend and web foundations passed CI. Driver Mobile JavaScript/TypeScript tests passed and native Android/iOS project scaffolds are committed; native platform build jobs are still in progress.
