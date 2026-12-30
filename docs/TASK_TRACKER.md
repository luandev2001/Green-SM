# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Root conventions, documentation, and directory skeleton committed; workspace/build configuration and app scaffolds remain open |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | BLOCKED | Owner decision required: Boot 3.5.16 final OSS 3.5 release vs Boot 4.0.10 stable |
| TASK-019 | Bootstrap Passenger Web | TODO | Pin Node/package manager and React toolchain; verify build |
| TASK-020 | Bootstrap Admin Web | TODO | Share frontend tooling strategy with Passenger Web |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89 candidate identified; native toolchain and dependency compatibility still need verification |
| TASK-022 | Define native GPS integration boundary | TODO | Android and iOS lifecycle, permission, offline persistence, and native module design required |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | TODO | Build, lint, test, dependency/security checks |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | TODO | Metrics, traces, logs, readiness, and liveness |
| TASK-028 | Add foundation smoke tests | TODO | Verify application startup and infrastructure dependencies |

## Verification record
- Documentation and directory creation: committed through GitHub on branch dev.
- Repository tree and ADR/requirements content: fetched back from GitHub and inspected.
- No local checkout, dependency installation, application build, lint, unit test, integration test, or device test has been run.
- All application implementation and runtime behavior remain NOT VERIFIED.
