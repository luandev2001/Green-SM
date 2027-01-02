# Session State

## Current milestone
Phase 03 — Identity and Driver Management: Keycloak OIDC foundation verified; application login clients and authenticated driver APIs are next.

## Confirmed decisions
- Hybrid platform: Passenger Web, Admin Web, React Native Driver App with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Backend: Java 21 + Spring Boot 4.0.10 + Maven 3.10.3 via Maven Wrapper 3.4.0, accepted in ADR-010.
- Initial backend architecture: domain-oriented modular monolith.
- Routing approach: hybrid self-hosted and external provider.
- Early-development CI policy: continue implementation without waiting for CI to turn green, provided dependency compatibility and code correctness are reviewed. See ENGINEERING_WORKFLOW.md.
- ADR-012 database baseline is accepted: PostgreSQL 18 + PostGIS 3.7 + Flyway + Spring JDBC.
- ADR-013 accepted: Keycloak 26.8.4 as central OIDC IdP, Google upstream identity brokering, public clients using Authorization Code + PKCE S256, and Spring Boot OAuth2 Resource Server validating issuer and audience.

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
- Jest tests added for session lifecycle and native bridge validation. Backend integration tests added for PostGIS migration/schema verification and driver availability session persistence invariants.
- Proposed API-001 through API-005 contracts document server-issued tracking sessions, session leases, heartbeat, local-first Offline, idempotent batch ingestion, and durable acknowledgements.
- ADR-012 accepted. Added Spring JDBC, Flyway starter, PostgreSQL Flyway module, PostgreSQL JDBC driver, V1 migration for driver/session/location persistence, datasource configuration, local PostGIS Compose service, and root .env.example. Added DriverAvailabilitySessionRepository for device registration, session creation, heartbeat/lease renewal, Offline termination and security revocation. Session creation requires a non-revoked device and ALWAYS/background location permission.
- Keycloak 26.8.4 local Compose service with dedicated PostgreSQL 18 database and imported `green-sm` realm; public Passenger/Admin/Driver clients use PKCE S256 and the API audience scope. Identity Infrastructure CI run 53256756325 verified live startup, realm import, OIDC discovery, and client configuration. Passenger/Admin Vite ports are pinned to 5173/5174 to match redirect URIs.
- Spring Boot OAuth2 Resource Server configuration validates OIDC issuer and `greensm-platform-api` audience; allowlisted Keycloak realm roles map to Spring Security authorities; stateless route guards deny unmatched paths.
- Added `GET /api/v1/auth/me` and security tests for anonymous access, identity claims, realm-role mapping, and route authorization.
- docs/IDENTITY_AND_ACCESS.md documents Google identity brokering setup, local bootstrap, client configuration, security boundaries, and production requirements.
- docs/ENGINEERING_WORKFLOW.md records the early-development policy that CI does not block continued feature implementation.

## Important boundaries / incomplete work
- The session object is an application boundary, not cryptographic proof. Backend authentication and server-issued tracking-session authorization are not implemented yet.
- The internal DriverLocationBatchRepository now implements transactional ingestion, server-computed canonical payload hashing, idempotent replay, changed-payload conflict detection, duplicate sequence verification, monotonic sequence gaps for expired local queue records, ordered batch validation, history/latest persistence, and durable acknowledgement. The first PostGIS integration run exposed that PostgreSQL JDBC cannot infer a timestamp type from `java.time.Instant`; the repository now binds the microsecond-normalized value as `java.sql.Timestamp` (commit bd5f5c2732a1fba12c64cc87b422bd1b58b70f1a). Public API endpoints, authentication, rate limiting, upload retry scheduling, and operational metrics are not implemented. Session revocation is currently available only as an internal repository operation.
- Android app-private SQLite is not encrypted with SQLCipher. iOS file protection is enabled; Android at-rest encryption and retention/deletion policy need security review.
- No physical-device test has been performed. OS suspension, process termination, force-quit, vendor battery management, and permission changes remain platform validation work.
- Android/iOS native build results remain NOT VERIFIED. Early development continues without waiting for CI green per ENGINEERING_WORKFLOW.md.
- PostgreSQL/PostGIS migration and session/location persistence tests passed against the PostGIS 18-3.7 CI service. The local developer Compose startup path and Keycloak realm import have not yet been exercised. OIDC security code is implemented but the current backend CI run is pending. Google credentials and real provider login are not configured. Redis, Kafka, routing provider, and business workflows are not implemented.

## Verification state
- Backend CI, Web CI, and earlier Driver Mobile JS checks passed in previous runs.
- New native bridge and session manager Jest tests have been committed; latest mobile CI run is pending. Backend CI run 12 passed Maven verify. Backend CI run 53255558833 completed SUCCESS against PostgreSQL 18/PostGIS 3.7: 18 tests passed, 0 failures, 0 errors (6 session persistence, 10 location batch persistence, 2 application context smoke tests). This verifies the corrected V1 migration and the JDBC `Timestamp` parameter binding fix.
- Android Gradle assembleDebug: NOT VERIFIED in this turn.
- iOS Simulator Xcode build: NOT VERIFIED in this turn.
- Physical Android/iOS device behavior: NOT VERIFIED.
- No local checkout was available in this execution environment; repository changes were committed through GitHub.

## Risks and next work
- Run Driver Mobile typecheck and Jest tests when a runner is available; resolve issues without blocking unrelated development.
- Backend CI run 53256811683 passed 24 tests including OIDC security tests. Identity Infrastructure CI run 53256756325 passed Keycloak startup, realm import, OIDC discovery, and client configuration. Next integrate a maintained OIDC client into Passenger/Admin Web and native system-browser PKCE into Driver Mobile. Google provider configuration requires project-owner Google OAuth credentials and remains a separate pending task. Then implement authenticated driver application services and APIs.
- Implement authenticated driver application services and HTTP endpoints using the validated JWT subject and server-owned device/session binding. No unauthenticated GPS endpoint may be exposed.
- Add authenticated application services and API endpoints around the session and batch repositories; implement request-level idempotency mapping, rate limits, and upload retry policy.
- Implement authenticated location batch ingestion and server-side session revocation.
- Add Android encrypted local storage or an approved at-rest protection strategy before production use.
- Add Android/iOS device test matrix for permissions, background, termination, offline, and recovery.

## Exact next task
Add authenticated driver application services and API endpoints around the verified persistence boundary, with explicit authorization, request validation, rate limits, and durable acknowledgement mapping.
