# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Documentation and directory skeleton committed; full workspace tooling and client scaffolds remain open |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | IN_PROGRESS | Spring Boot 4.0.10 / Java 21 Maven scaffold, ping endpoint, Actuator health config, context smoke test, and CI workflow committed; build not yet run |
| TASK-019 | Bootstrap Passenger Web | TODO | React 19.3 / Vite 8.4 candidate; scaffold and verify |
| TASK-020 | Bootstrap Admin Web | TODO | Share frontend tooling strategy with Passenger Web |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89 candidate identified; app template and native toolchain verification remain |
| TASK-022 | Define native GPS integration boundary | TODO | Android and iOS lifecycle, permission, offline persistence, and native module design required |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend Maven workflow committed; first workflow run and frontend/mobile workflows pending |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness configuration committed; metrics/tracing/logging and runtime verification pending |
| TASK-028 | Add foundation smoke tests | IN_PROGRESS | Spring Boot context-load test committed; test execution pending |

## Verification record
- Documentation and source file writes committed through GitHub on branch dev.
- Backend source, Maven POM, configuration, smoke test, and CI workflow have been created.
- No local checkout, Maven dependency resolution, compile, unit test, integration test, or workflow result has been observed.
- Backend build and runtime behavior remain NOT VERIFIED.
