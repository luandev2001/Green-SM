# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires task-specific acceptance criteria, verification evidence, and documentation updates. Early-development CI policy is documented in ENGINEERING_WORKFLOW.md.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | DONE | Project docs, npm workspace, backend, web clients, React Native shell, and generated Android/iOS project directories committed |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | DONE | Spring Boot 4.0.10 / Java 21 scaffold; wrapper-based verify passed |
| TASK-019 | Bootstrap Passenger Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-020 | Bootstrap Admin Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | RN 0.89.1 shell, generated Android/iOS projects, Codegen spec, and native module registration committed; native build evidence remains outstanding |
| TASK-022 | Implement native GPS integration boundary | IN_PROGRESS | Android foreground service, iOS Core Location module, native SQLite queues, typed JS bridge, payload validation, and serialized Online/Offline manager implemented; backend authorization/upload and device tests remain |
| TASK-023 | Initialize database and migrations | IN_PROGRESS | An earlier PostGIS CI run passed migration/schema assertions; subsequent integration run exposed malformed hash regex and duplicated SQL tail in current V1. Both were corrected; fresh verification pending |
| TASK-024 | Configure local infrastructure | IN_PROGRESS | Local PostgreSQL/PostGIS Compose service and .env.example committed; container startup/healthcheck not yet verified |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend, web, and JS/mobile checks passed previously; native Android/iOS build verification remains tracked but does not block early feature development |
| TASK-026 | Define API conventions | IN_REVIEW | Proposed API-001 through API-005 cover server-issued availability sessions, local-first Offline, lease heartbeat, idempotent batch ingestion, and durable acknowledgement; auth/security review remains |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | DONE | Backend context-load test, mobile render test/typecheck, and web typecheck/build passed |
| TASK-029 | Generate and commit Maven Wrapper | DONE | Maven Wrapper 3.4.0 and Maven 3.10.3 committed; wrapper-based verify and checksum lockdown passed |
| TASK-030 | Complete native location lifecycle and queue hardening | IN_PROGRESS | Android/iOS retention, native queue handling, JS contract validation, and lifecycle tests added; tests/builds/device behavior still require execution evidence |
| TASK-031 | Implement authenticated location batch ingestion and session revocation | TODO | Requires driver authentication, server-issued tracking sessions, idempotent batch ingestion, and durable acknowledgement semantics |
| TASK-032 | Implement driver availability session persistence | DONE | JDBC repository and PostGIS integration tests cover device registration, one ACTIVE session per driver, lease heartbeat/versioning, Offline grace, security revocation, and permission/device guards; run 53254250109 passed |
| TASK-033 | Implement transactional location batch persistence | IN_PROGRESS | JDBC repository implements session locking, server-computed canonical SHA-256, idempotent replay/hash conflict detection, duplicate sequence verification, strictly ordered samples with monotonic sequence gaps, history/latest writes, Offline grace, and durable acknowledgements. Backend CI run 53255108749 exposed PostgreSQL JDBC inability to bind `java.time.Instant` as a timestamp; changed the parameter to `java.sql.Timestamp` in commit bd5f5c2732a1fba12c64cc87b422bd1b58b70f1a. Fresh CI verification is pending. |

## Verification evidence
- Backend CI run 4: build and tests passed using the committed Maven Wrapper. Backend CI run 12: Maven verify passed after adding PostgreSQL/Flyway dependencies and V1 migration. Backend CI run 53254250109 passed an earlier PostGIS migration/schema and session persistence baseline. A later run exposed malformed hash SQL and duplicate migration tail; V1 has been repaired and the current batch integration run is pending.
- Web CI: Node 26.15.0 / npm 11.21.3 checks, npm ci, typecheck, and both Vite production builds passed.
- Driver Mobile JS CI previously passed exact Node/npm checks, npm ci, TypeScript typecheck, and Jest render test.
- Native bootstrap workflow generated Android and iOS project scaffolds.
- Current implementation commits include native Android and iOS location modules, queue hardening, JS adapter validation, lifecycle tests, and the initial transactional location batch persistence repository.
- New DriverLocationSession and NativeLocationTracking Jest tests have been committed; latest mobile CI execution is pending and is not a blocker for continued early development.
- Android Gradle assembleDebug and iOS Simulator Xcode build remain NOT VERIFIED in the current development state.
- No physical-device background-location test has been run.
