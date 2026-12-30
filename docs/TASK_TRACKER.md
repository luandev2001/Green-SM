# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Documentation, root npm workspace, and app/backend/infrastructure directory structure committed; native project generation and wrapper remain |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | DONE | Spring Boot 4.0.10 / Java 21 scaffold; Maven verify and context-load test passed in GitHub Actions run 1 |
| TASK-019 | Bootstrap Passenger Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed in Web CI run 3 |
| TASK-020 | Bootstrap Admin Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed in Web CI run 3 |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89.1 shell and TypeScript typecheck/test workflow committed; initial type error fixed; latest CI pending |
| TASK-022 | Implement native GPS integration boundary | IN_PROGRESS | Typed TS contract defined; native Android/iOS project directories and implementations not yet created |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; schema ownership and version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend CI passed; Web CI passed; mobile CI and lockfile commits pending |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; backend CI passed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | IN_PROGRESS | Backend context-load test passed; mobile render test pending |
| TASK-029 | Generate and commit Maven/npm lockfiles and wrapper | IN_PROGRESS | npm lockfile commit jobs configured; Maven Wrapper still to be generated and verified |

## Verification evidence
- Backend CI run 1: Maven install, Java 21 setup, and `mvn verify` completed successfully.
- Web CI run 3: Node 26 setup, npm install, typecheck, and production builds completed successfully for both web workspaces.
- Web lockfile generation workflow is running; confirm root package-lock.json exists after completion.
- Driver Mobile CI run 1 failed on an unsupported React Native StatusBar prop. The prop was removed; the workflow now includes typecheck, Jest render test, and lockfile generation. Latest result is pending.
- No Android/iOS native build or physical-device test has been run.
