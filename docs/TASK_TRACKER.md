# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Documentation, npm workspace, and app/backend/infrastructure directories committed; Maven Wrapper and native project generation remain |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | DONE | Spring Boot 4.0.10 / Java 21 scaffold; Maven verify and context-load test passed in Backend CI run 1 |
| TASK-019 | Bootstrap Passenger Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed in Web CI |
| TASK-020 | Bootstrap Admin Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed in Web CI |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89.1 shell, TypeScript typecheck, and Jest render test passed; native Android/iOS project generation remains |
| TASK-022 | Implement native GPS integration boundary | IN_PROGRESS | Typed TS contract defined; native Android/iOS project directories and implementations not yet created |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; schema ownership and version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend CI passed; Web and Driver Mobile CI passed using committed lockfiles; pinned Node/npm workflow revalidation running |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; backend CI passed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | DONE | Backend context-load test, mobile render test/typecheck, and web typecheck/build passed |
| TASK-029 | Generate and commit Maven Wrapper | IN_PROGRESS | Backend CI now generates Maven Wrapper 3.3.4 pinned to Maven 3.10.3, runs verify and checksum lockdown, then commits wrapper files |

## Verification evidence
- Backend CI run 1: Maven install, Java 21 setup, and `mvn verify` completed successfully.
- Web CI: both web workspaces passed TypeScript typecheck and Vite production builds.
- Driver Mobile CI: dependency install, TypeScript typecheck, and Jest render test passed.
- Root `package-lock.json` and `apps/driver-mobile/package-lock.json` were fetched back from GitHub and confirmed present.
- Web and mobile workflows now use `npm ci` with Node 26.15.0 / npm 11.21.3 pinned in repository configuration.
- Maven Wrapper generation and checksum verification are still in progress.
- No Android/iOS native build or physical-device test has been run.
