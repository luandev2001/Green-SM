# Green SM Platform

A hybrid ride-hailing platform.

## Platform
- Passenger: React + TypeScript web application.
- Admin: React + TypeScript web application.
- Driver: React Native + TypeScript application with native Android and iOS background-location integration.
- Backend: Java 21 + Spring Boot 4.0.10, initially organized as a domain-oriented modular monolith.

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

## Project documentation
See [docs/](docs/) for requirements, architecture, ADRs, technology baseline, implementation plan, task tracking, and session handoff.

## Backend quick start
Requirements: JDK 21 and Maven 3.6.3+.

```bash
mvn -f backend/platform-api/pom.xml verify
mvn -f backend/platform-api/pom.xml spring-boot:run
```

API smoke endpoint: `GET /api/v1/system/ping`.
Health endpoint: `GET /actuator/health`.

## Engineering principles
- Repository first; reuse before build.
- Architecture and requirements before implementation.
- Traceability from requirement to design, implementation, test, and evidence.
- Security, privacy, observability, testability, and operational readiness are baseline concerns.
- Mark work DONE only after acceptance criteria and verification evidence exist.

## Current status
The documentation baseline and initial backend source scaffold are committed on `dev`. Builds, tests, and runtime behavior are not considered verified until CI evidence is available.
