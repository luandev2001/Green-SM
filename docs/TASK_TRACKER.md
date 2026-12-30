# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Documentation, npm workspace, and app/backend/infrastructure directories committed; native Android/iOS project generation remains |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | DONE | Spring Boot 4.0.10 / Java 21 scaffold; Maven compile, test, package and wrapper-based verify passed |
| TASK-019 | Bootstrap Passenger Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-020 | Bootstrap Admin Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89.1 shell, pinned toolchain, TypeScript typecheck, and Jest render test passed; native Android/iOS project generation remains |
| TASK-022 | Implement native GPS integration boundary | IN_PROGRESS | Typed TS contract defined; native Android/iOS project directories and implementations not yet created |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; schema ownership and version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend, web, and mobile verification passed; final backend workflow now uses committed Maven Wrapper and is being revalidated |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; backend CI passed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | DONE | Backend context-load test, mobile render test/typecheck, and web typecheck/build passed |
| TASK-029 | Generate and commit Maven Wrapper | DONE | Maven Wrapper 3.4.0 and Maven 3.10.3 committed; wrapper-based verify and SHA-256/SHA-512 checksum lockdown passed |

## Verification evidence
- Backend CI run 3: backend verification passed; Maven Wrapper 3.4.0 generated, wrapper-based `verify` passed, checksum lockdown passed, and wrapper files were committed.
- Web CI: exact Node 26.15.0 / npm 11.21.3 checks, `npm ci`, typecheck, and both Vite production builds passed.
- Driver Mobile CI: exact Node/npm checks, `npm ci`, TypeScript typecheck, and Jest render test passed.
- Root `package-lock.json` and `apps/driver-mobile/package-lock.json` were fetched back from GitHub and confirmed present.
- A follow-up Backend CI run is verifying the committed Maven Wrapper as the standard build path.
- No Android/iOS native build or physical-device test has been run.
