# Session State

## Current milestone
Phase 02 — Project Foundation, Driver Mobile native location capability and backend API contract design.

## Confirmed decisions
- Hybrid platform: Passenger Web, Admin Web, React Native Driver App with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Backend: Java 21 + Spring Boot 4.0.10 + Maven 3.10.3 via Maven Wrapper 3.4.0, accepted in ADR-010.
- Initial backend architecture: domain-oriented modular monolith.
- Routing approach: hybrid self-hosted and external provider.
- Early-development CI policy: continue implementation without waiting for CI to turn green, provided dependency compatibility and code correctness are reviewed. See ENGINEERING_WORKFLOW.md.
- ADR-012 database baseline is proposed but not approved: PostgreSQL 18 + PostGIS 3.7 + Flyway + Spring JDBC.

## Repository
- https://github.com/luandev2001/Green-SM
- Default branch: dev.

## Implemented and committed
- Spring Boot 4.0.10 / Java 21 scaffold, GET /api/v1/system/ping, Actuator probes, context-load test, Maven Wrapper.
- Passenger Web and Admin Web React 19.3.1 / TypeScript / Vite foundation.
- Driver Mobile React Native 0.89.1 / React 19.3.0 shell and generated Android/iOS projects.
- Native Android LocationManager foreground service, notification Offline action, HandlerThread, runtime permission gate, app-private SQLite queue, 15-minute retention, batch limit 500, explicit acknowledgement, stale/future/inaccurate sample filtering, and permission-revocation stop behavior.
- Native iOS Core Location TurboModule, When In Use / Always permission flow, background location mode, file-protected SQLite queue, serialized write queue, 15-minute retention, batch limit 500, explicit acknowledgement, and Offline queue drain.
- Typed React Native Codegen contract and TypeScript adapter with validation for status, coordinates, timestamps, sequence values, and batch payloads.
- DriverLocationSessionManager serializes Online/Offline transitions, requires explicit consent and a session authorization flag, checks permission, and fails closed if native startup fails.
- Jest tests added for session lifecycle and native bridge validation.
- Proposed API-001 through API-005 contracts document server-issued tracking sessions, session leases, heartbeat, local-first Offline, idempotent batch ingestion, and durable acknowledgements.
- ADR-012 documents the proposed PostgreSQL/PostGIS/Flyway/Spring JDBC baseline; no database dependencies or Compose services have been added pending approval.
- docs/ENGINEERING_WORKFLOW.md records the early-development policy that CI does not block continued feature implementation.

## Important boundaries / incomplete work
- The session object is an application boundary, not cryptographic proof. Backend authentication and server-issued tracking-session authorization are not implemented yet.
- Backend location batch ingestion, server-side idempotency, durable acknowledgement, session revocation, and upload retry scheduling are not implemented.
- Android app-private SQLite is not encrypted with SQLCipher. iOS file protection is enabled; Android at-rest encryption and retention/deletion policy need security review.
- No physical-device test has been performed. OS suspension, process termination, force-quit, vendor battery management, and permission changes remain platform validation work.
- Android/iOS native build results remain NOT VERIFIED. Early development continues without waiting for CI green per ENGINEERING_WORKFLOW.md.
- No PostgreSQL/PostGIS, Redis, Kafka, routing provider, authentication, or business workflow has been implemented.

## Verification state
- Backend CI, Web CI, and earlier Driver Mobile JS checks passed in previous runs.
- New native bridge and session manager Jest tests have been committed; latest mobile CI run is pending.
- Android Gradle assembleDebug: NOT VERIFIED in this turn.
- iOS Simulator Xcode build: NOT VERIFIED in this turn.
- Physical Android/iOS device behavior: NOT VERIFIED.
- No local checkout was available in this execution environment; repository changes were committed through GitHub.

## Risks and next work
- Run Driver Mobile typecheck and Jest tests when a runner is available; resolve issues without blocking unrelated development.
- Obtain approval for ADR-012 before adding PostgreSQL/PostGIS dependencies and Docker Compose.
- After database baseline approval, implement Flyway migrations for device/session ownership, session lease, location history/latest state, and idempotent batch receipts.
- Implement authenticated location batch ingestion and server-side session revocation.
- Add Android encrypted local storage or an approved at-rest protection strategy before production use.
- Add Android/iOS device test matrix for permissions, background, termination, offline, and recovery.

## Exact next task
Resolve the pending database baseline decision in ADR-012, then create the first PostgreSQL/PostGIS Flyway migration and local database service.
