# Session State

## Current milestone
Phase 02 — Project Foundation; native background-location implementation has started in parallel with the pending native CI validation.

## Confirmed decisions
- Hybrid platform: Passenger Web, Admin Web, React Native Driver App with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Backend: Java 21 + Spring Boot 4.0.10 + Maven 3.10.3 via Maven Wrapper 3.4.0, accepted in ADR-010.
- Initial backend architecture: domain-oriented modular monolith.
- Routing approach: hybrid self-hosted and external provider.

## Repository
- https://github.com/luandev2001/Green-SM
- Default branch: dev.

## Implemented and committed
- Full project documentation baseline and ADR-001 through ADR-013.
- Backend scaffold under backend/platform-api:
  - Spring Boot 4.0.10 Maven project targeting Java 21.
  - PlatformApiApplication entry point.
  - GET /api/v1/system/ping.
  - Actuator health/readiness/liveness configuration.
  - Spring Boot context-load smoke test.
  - Maven Wrapper 3.4.0 scripts and Maven 3.10.3 distribution pin with SHA-256/SHA-512 checksums.
- Passenger Web and Admin Web:
  - React 19.3.1, TypeScript 7.1.2, Vite 8.4.5.
  - Shared root npm workspace and responsive application shells.
- Driver Mobile:
  - React Native 0.89.1 / React 19.3.0 shell.
  - Typed LocationTracking contract and React Native TurboModule Codegen specification.
  - JavaScript adapter with runtime payload validation and focused Jest tests.
  - Android Kotlin location foreground service using platform LocationManager, runtime permission handling, persistent notification with Go Offline action, and background callback thread.
  - Android SQLite queue with global monotonic sequence, 15-minute retention, batches capped at 500, and explicit acknowledgement.
  - iOS Core Location module with When In Use / Always permission flow, active-app start gate, location background mode, and SQLite queue protected by iOS file protection.
  - iOS and Android native module registration and Codegen configuration.
  - Jest render test configuration.
  - Generated Android project with Gradle wrapper 9.4.1, stable SDK 36, Build Tools 36.0.0, NDK 28.2.13676358, Kotlin 2.3.21.
  - Generated iOS Xcode project and CocoaPods Podfile.
  - iOS location usage descriptions and location background mode are populated. Native collection code is committed but native build and physical-device behavior are not yet verified.
- Toolchain and lockfiles:
  - `.nvmrc` pins Node 26.15.0.
  - npm 11.21.3 is declared in root and driver package manifests.
  - Root `package-lock.json` and Driver Mobile `package-lock.json` are committed.
  - Web and mobile CI use `npm ci`.

## CI evidence
- Backend CI run 4 completed SUCCESS using the committed Maven Wrapper.
- Web CI passed with locked dependencies, exact Node/npm version checks, TypeScript typecheck, and Vite production builds.
- Driver Mobile JS verification passed with locked dependencies, exact Node/npm version checks, TypeScript typecheck, and Jest render test.
- Native bootstrap workflow run 3 completed SUCCESS and committed the Android/iOS project scaffolds.
- Initial Android native build setup failed because SDK 37 was not available from the stable SDK repository; project and CI were aligned to SDK 36 / Build Tools 36.0.0.
- Latest native-location commits have triggered a fresh Driver Mobile CI run. Earlier native runs were cancelled by subsequent commits while the implementation was being developed; no new native build result is claimed.

## Verification limitations
- No local checkout was performed in this environment.
- No physical Android/iOS device test or background location lifecycle test has run.
- The newly added native location TurboModule, Kotlin service, Objective-C++ Core Location module, Codegen output, and SQLite linkage have not yet been confirmed by a fresh native build.
- No database, Redis, Kafka, routing provider, authentication, or business workflow has been implemented.
- No runtime HTTP smoke test was performed against a deployed backend.

## Open risks and next work
- Continue native Codegen, Android Gradle, and iOS Simulator build verification in parallel; CI is evidence, not a gate for early-phase implementation.
- Verify native Codegen and Android/iOS compilation, but do not block parallel implementation solely on CI status.
- Connect Online/Offline to backend-issued session IDs and stop tracking on explicit Offline or session revocation.
- Implement authenticated batch upload with idempotent server ingestion and acknowledgement after durable commit.
- Test permissions, app suspension, process termination, reboot, offline buffering, and battery behavior on real devices.
- Add PostgreSQL/PostGIS migrations and local infrastructure only after version/schema decisions.
- Add authentication before any non-health business API is exposed.
- Define measurable workload profile for the 1M concurrent connection objective.

## Exact next task
Review and approve ADR-012/ADR-013 and the proposed API-001 through API-005 contracts. Then select exact PostgreSQL/PostGIS/Flyway versions, implement migrations and authenticated driver/device sessions, and connect Online/Offline plus durable location batch ingestion. In parallel, validate native builds and physical-device lifecycle behavior. CI is evidence, not a phase gate during early development.
