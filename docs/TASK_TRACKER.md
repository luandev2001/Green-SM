# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Root conventions and monorepo directory skeleton committed; workspace/build configuration and app scaffolds remain open |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | TODO | Pending version and build compatibility verification |
| TASK-019 | Bootstrap Passenger Web | TODO | Pending Node/package manager/tooling selection |
| TASK-020 | Bootstrap Admin Web | TODO | Pending shared frontend tooling decision |
| TASK-021 | Bootstrap React Native Driver App | TODO | Pending React Native version and native toolchain verification |
| TASK-022 | Define native GPS integration boundary | TODO | Android and iOS lifecycle and permission design required |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | TODO | Build, lint, test, and security checks |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | TODO | Metrics, traces, logs, readiness, and liveness |
| TASK-028 | Add foundation smoke tests | TODO | Verify application startup and infrastructure dependencies |

## Completion evidence
No executable build or test has been run as part of this documentation initialization. Tasks remain open until the corresponding source and verification evidence are available.
