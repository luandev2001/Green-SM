# Session State

## Current milestone
Phase 02 — Project Foundation, Driver Mobile native location capability.

## Confirmed decisions
- Hybrid platform: Passenger Web, Admin Web, React Native Driver App with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Backend: Java 21 + Spring Boot 4.0.10 + Maven 3.10.3 via Maven Wrapper 3.4.0, accepted in ADR-010.
- Initial backend architecture: domain-oriented modular monolith.
- Routing approach: hybrid self-hosted and external provider.
- Early-development CI policy: continue implementation without waiting for CI to turn green, provided dependency compatibility and code correctness are reviewed. See ENGINEERING_WORKFLOW.md.

## Repository
- https://github.com/luandev2001/Green-SM
- Default branch: dev.

## Implemented and committed

### Backend and web foundation
- Spring Boot 4.0.10 / Java 21 scaffold, GET /api/v1/system/ping, Actuator probes, context-load test, Maven Wrapper.
- Passenger Web and Admin Web React 19.3.1 / TypeScript / Vite foundation.
- Root npm workspace, Node 26.15.0 and npm 11.21.3 pins.

### Driver Mobile
- React Native 0.89.1 / React 19.3.0 shell.
- React Native Community CLI 21.1.2 generated Android and iOS native projects.
- React Native Codegen contract: specs/NativeLocationTracking.ts.
- Android:
  - Native LocationManager foreground service.
  - Visible ongoing notification with a Go Offline action.
  - Location callbacks run on a dedicated HandlerThread.
  - Fine/coarse runtime permission gate and visible-activity requirement for service start.
  - App-private SQLite queue with global monotonic sequence, batch limit 500, 15-minute retention, and explicit acknowledgement.
  - Rejects samples older than 15 minutes, more than 60 seconds in the future, or with accuracy worse than 1,000 meters.
  - Stops tracking when location permission is found revoked during a location callback.
- iOS:
  - Native Core Location TurboModule.
  - When In Use then Always authorization flow; background collection requires Always permission.
  - location background mode and visible background-location indicator.
  - SQLite queue protected with NSFileProtectionCompleteUntilFirstUserAuthentication.
  - Serial database write queue, 15-minute retention, batch limit 500, and explicit acknowledgement.
  - Offline transition stops Core Location, clears persisted session, drains queued writes, then resolves.
  - Process interruption is reported as degraded; app must restore Online state explicitly.
- TypeScript:
  - LocationTracking application contract.
  - Native bridge adapter validates status, coordinates, timestamps, sequence numbers, and batch payloads.
  - DriverLocationSessionManager serializes Online/Offline transitions, requires an authorized session and explicit consent, checks permission, and fails closed if native startup fails.
  - Jest tests added for session lifecycle and native bridge validation.
- No third-party GPS library was added.

## Important boundaries / incomplete work
- The session object is an application boundary, not cryptographic proof. Backend authentication and server-issued tracking-session authorization are not implemented yet.
- Backend location batch ingestion, server-side idempotency, durable acknowledgement, session revocation, and upload retry scheduling are not implemented.
- Android app-private SQLite is not encrypted with SQLCipher. iOS file protection is enabled; Android at-rest encryption and retention/deletion policy need security review.
- Android currently reports foreground location permission because collection is sustained by a foreground service; iOS requires Always authorization to start background collection.
- No physical-device test has been performed. OS suspension, process termination, force-quit, vendor battery management, and permission changes remain platform validation work.
- Android/iOS native build results remain NOT VERIFIED. Early development continues without waiting for CI green per ENGINEERING_WORKFLOW.md.
- No database, Redis, Kafka, routing provider, authentication, or business workflow has been implemented.

## Verification state
- Backend CI, Web CI, and earlier Driver Mobile JS checks passed in previous runs.
- New native bridge and session manager Jest tests were committed but not executed in this turn.
- Android Gradle assembleDebug: NOT VERIFIED in this turn.
- iOS Simulator Xcode build: NOT VERIFIED in this turn.
- Physical Android/iOS device behavior: NOT VERIFIED.
- No local checkout was available in this execution environment; repository changes were committed through GitHub.

## Risks and next work
- Run Driver Mobile npm run typecheck and Jest tests when a runner is available; resolve any test/type issues without blocking the next design task.
- Define location-session and batch-ingestion API contracts and server-issued Online sessions.
- Implement authenticated, idempotent location batch ingestion and session revocation.
- Add Android encrypted local storage or an approved at-rest protection strategy before handling production driver location data.
- Add device test matrix for Android and iOS permission, background, termination, offline, and recovery behavior.
- Continue database/infrastructure decisions after API and domain boundaries are defined.

## Exact next task
Define the backend API and domain contract for driver Online/Offline sessions and idempotent location batch ingestion, including authorization, per-device sequence validation, retention, and durable acknowledgement.
