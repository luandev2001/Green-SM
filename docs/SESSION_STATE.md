# Session State

## Current milestone
Phase 02 — Project Foundation.

## Confirmed decisions
- Hybrid platform: Passenger Web, Admin Web, React Native Driver App with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Backend: Java 21 + Spring Boot 4.0.10 + Maven, accepted in ADR-010.
- Initial backend architecture: domain-oriented modular monolith.
- Routing approach: hybrid self-hosted and external provider.

## Repository
- https://github.com/luandev2001/Green-SM
- Default branch: dev.

## Implemented and committed
- Full project documentation baseline and ADR-001 through ADR-010.
- Backend scaffold under backend/platform-api:
  - Spring Boot 4.0.10 Maven project targeting Java 21.
  - PlatformApiApplication entry point.
  - GET /api/v1/system/ping.
  - Actuator health/readiness/liveness configuration.
  - Spring Boot context-load smoke test.
- Passenger Web and Admin Web:
  - React 19.3.1, TypeScript 7.1.2, Vite 8.4.5.
  - Shared root npm workspace and responsive application shells.
- Driver Mobile:
  - React Native 0.89.1 / React 19.3.0 shell.
  - Typed LocationTracking contract for future native modules.
  - Jest render test configuration.
  - Native Android/iOS generated projects are not yet present.
- Toolchain and lockfiles:
  - `.nvmrc` pins Node 26.15.0.
  - npm 11.21.3 is declared in root and driver package manifests.
  - Root `package-lock.json` and Driver Mobile `package-lock.json` are committed and fetched back from GitHub.
  - Web and mobile CI now use `npm ci`.
- GitHub Actions workflows for backend, web, and driver mobile.

## CI evidence
- Backend CI run 1 completed SUCCESS. Maven verify and context-load test passed.
- Web CI completed SUCCESS with locked npm dependencies, typecheck, and Vite production builds.
- Driver Mobile CI completed SUCCESS with locked npm dependencies, TypeScript typecheck, and Jest render test.
- Earlier Web CI failure caused by an unresolved template identifier was fixed.
- Earlier Driver Mobile CI failure caused by an unsupported StatusBar backgroundColor prop was fixed.
- A follow-up CI run is validating the exact Node/npm pin.
- Backend CI now generates Maven Wrapper 3.3.4 pinned to Maven 3.10.3, runs verify and checksum lockdown, and commits wrapper files. That job is pending.

## Verification limitations
- No local checkout was performed in this environment.
- Backend CI verified Maven compilation and tests, but no deployed runtime HTTP smoke test was performed.
- No Android Gradle build, iOS Xcode build, emulator, simulator, or physical-device test has run.
- No database, Redis, Kafka, routing provider, authentication, or business workflow has been implemented.
- Maven Wrapper generation/checksum verification has not completed yet.

## Open risks and next work
- Confirm pinned Node/npm CI runs pass.
- Confirm Maven Wrapper scripts, Maven 3.10.3 distribution checksum, and wrapper-based build pass.
- Generate native Android/iOS projects from the official React Native 0.89.1 template, then test native builds.
- Implement native location collection, permission handling, offline persistence, batch sync, and session revocation.
- Add PostgreSQL/PostGIS migrations and local infrastructure only after version/schema decisions.
- Add authentication before any non-health business API is exposed.
- Define measurable workload profile for the 1M concurrent connection objective.

## Exact next task
Verify pinned toolchain and Maven Wrapper CI. Then generate Android/iOS native project structure from the React Native 0.89.1 template and integrate platform-specific background-location modules behind the existing TypeScript contract.
