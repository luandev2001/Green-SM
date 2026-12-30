# Green SM Platform

A hybrid ride-hailing platform.

## Platform
- Passenger: React 19.3.1 + TypeScript web application.
- Admin: React 19.3.1 + TypeScript web application.
- Driver: React Native 0.89.1 + native Android/iOS background-location integration.
- Backend: Java 21 + Spring Boot 4.0.10, initially a domain-oriented modular monolith.

## Repository layout
```text
apps/
  passenger-web/
  admin-web/
  driver-mobile/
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
- Maven: wrapper setup is being generated and verified.

## Backend
After Maven Wrapper is committed:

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
The React Native JavaScript/TypeScript shell and location contract are present. Generated `android/` and `ios/` native projects have not yet been added, so native run commands are not ready.

See [apps/driver-mobile/README.md](apps/driver-mobile/README.md) for the current boundary and limitations.

## Engineering principles
- Repository first; reuse before build.
- Architecture and requirements before implementation.
- Traceability from requirement to design, implementation, test, and evidence.
- Security, privacy, observability, testability, and operational readiness are baseline concerns.
- Mark work DONE only after acceptance criteria and verification evidence exist.

## Status
Backend and web scaffolds are committed and passed CI verification. Driver mobile JavaScript/TypeScript foundation passed CI typecheck and render test; native platform projects and device testing remain open.
