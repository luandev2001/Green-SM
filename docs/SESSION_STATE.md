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
  - Shared root npm workspace and initial responsive application shells.
- Driver Mobile:
  - React Native 0.89.1 / React 19.3.0 shell.
  - Typed LocationTracking contract for future native modules.
  - Jest render test configuration.
  - Native Android/iOS generated projects are not yet present.
- GitHub Actions workflows for backend, web, and driver mobile.

## CI evidence
- Backend CI run 1 completed SUCCESS. Maven verify and context-load test passed.
- Web CI run 3 completed SUCCESS. Both web apps passed TypeScript typecheck and Vite production build.
- Earlier Web CI run 1 failed because an unresolved template identifier was used in the footer; corrected, and run 3 passed.
- Earlier Driver Mobile CI run 1 failed because React Native 0.89 StatusBar types do not accept the backgroundColor prop; that prop was removed.
- Latest Driver Mobile CI and lockfile workflow results are pending.
- Web and mobile CI workflows generate npm lockfiles and commit them through separate least-privilege jobs. Confirm the resulting lockfiles exist before treating dependency installation as reproducible.

## Verification limitations
- No local checkout was performed in this environment.
- Backend CI verified Maven compilation and tests, but no deployed runtime HTTP smoke test was performed.
- No Android Gradle build, iOS Xcode build, emulator, simulator, or physical-device test has run.
- No database, Redis, Kafka, routing provider, authentication, or business workflow has been implemented.
- Maven Wrapper remains open; current backend CI installs Maven on the hosted runner.

## Open risks and next work
- Verify the latest Driver Mobile CI, fix any test/type errors, and confirm the mobile package lockfile.
- Confirm root web package-lock.json has been committed.
- Generate and verify Maven Wrapper.
- Generate native Android/iOS projects from the official React Native 0.89.1 template, then test native builds.
- Implement native location collection, permission handling, offline persistence, batch sync, and session revocation.
- Add PostgreSQL/PostGIS migrations and local infrastructure only after version/schema decisions.
- Define authentication before exposing business APIs.
- Define measurable workload profile for the 1M concurrent connection objective.

## Exact next task
Inspect the latest GitHub Actions runs and lockfile commits. Then generate the Android/iOS native project structure from the React Native 0.89.1 template and integrate platform-specific background-location modules behind the existing TypeScript contract.
