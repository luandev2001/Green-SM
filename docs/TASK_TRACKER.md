# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | IN_PROGRESS | Documentation, npm workspace, and app/backend/infrastructure directories committed; Maven Wrapper and native project generation remain |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | DONE | Spring Boot 4.0.10 / Java 21 scaffold; Maven verify and context-load test passed |
| TASK-019 | Bootstrap Passenger Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-020 | Bootstrap Admin Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89.1 shell, pinned toolchain, TypeScript typecheck, and Jest render test passed; native Android/iOS project generation remains |
| TASK-022 | Implement native GPS integration boundary | IN_PROGRESS | Typed TS contract defined; native Android/iOS project directories and implementations not yet created |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; schema ownership and version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend verification, web CI, and mobile CI passed; Maven Wrapper generation workflow requires one final successful run |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; backend CI passed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | DONE | Backend context-load test, mobile render test/typecheck, and web typecheck/build passed |
| TASK-029 | Generate and commit Maven Wrapper | IN_PROGRESS | First attempt generated wrapper and passed wrapper-based verify but failed checksum lockdown because plugin 3.3.4 lacked that goal; workflow now uses plugin 3.4.0 |

## Verification evidence
- Backend CI verification: Maven compile, test, and package passed; one context-load test passed.
- Web CI with locked dependencies: Node 26.15.0 / npm 11.21.3 verified, `npm ci`, typecheck, and both Vite production builds passed.
- Driver Mobile CI with locked dependencies: Node/npm pin verified, `npm ci`, TypeScript typecheck, and Jest render test passed.
- Root `package-lock.json` and `apps/driver-mobile/package-lock.json` were fetched back from GitHub and confirmed present.
- Maven Wrapper first attempt: wrapper generation and `./mvnw verify` succeeded; checksum lockdown failed because the chosen plugin 3.3.4 did not expose the goal. The workflow is corrected to plugin 3.4.0; completion remains pending.
- No Android/iOS native build or physical-device test has been run.
