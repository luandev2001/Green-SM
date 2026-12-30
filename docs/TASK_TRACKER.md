# Task Tracker

Statuses: TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE. DONE requires acceptance criteria, verification evidence, and documentation updates.

| ID | Task | Status | Evidence / notes |
|---|---|---|---|
| TASK-016 | Establish repository and monorepo baseline | DONE | Project docs, npm workspace, backend, web clients, React Native shell, and generated Android/iOS project directories committed |
| TASK-017 | Decide Driver App technology | DONE | ADR-009 accepted: React Native + native background-location integration |
| TASK-018 | Bootstrap Spring Boot backend | DONE | Spring Boot 4.0.10 / Java 21 scaffold; Maven compile, test, package and wrapper-based verify passed |
| TASK-019 | Bootstrap Passenger Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-020 | Bootstrap Admin Web | DONE | React 19.3.1 / Vite 8.4.5 scaffold; typecheck and production build passed |
| TASK-021 | Bootstrap React Native Driver App | IN_PROGRESS | React Native 0.89.1 shell and generated Android/iOS native projects committed; native build CI jobs pending |
| TASK-022 | Implement native GPS integration boundary | IN_PROGRESS | TurboModule specification, JS adapter, Android foreground service, iOS Core Location module, and SQLite queues committed; native build and physical-device verification remain |
| TASK-023 | Initialize database and migrations | TODO | PostgreSQL/PostGIS and Flyway proposed; schema ownership and version selection pending |
| TASK-024 | Configure local infrastructure | TODO | Docker Compose baseline to be designed |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend/web and earlier JS/mobile verification passed; latest native Codegen, Android Gradle, and iOS Xcode checks are being exercised on the current code baseline |
| TASK-026 | Define API conventions | TODO | REST, error envelope, versioning, auth, and realtime contracts |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; backend CI passed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | DONE | Backend context-load test, mobile render test/typecheck, and web typecheck/build passed |
| TASK-029 | Generate and commit Maven Wrapper | DONE | Maven Wrapper 3.4.0 and Maven 3.10.3 committed; wrapper-based verify and SHA-256/SHA-512 checksum lockdown passed |
| TASK-030 | Implement Android native location collection | IN_PROGRESS | Kotlin location foreground service, runtime permission request, persistent notification Stop action, background callback thread, SQLite queue, 15-minute retention, and batch acknowledgement committed; Android build/device tests pending |
| TASK-031 | Implement iOS native location collection | IN_PROGRESS | Core Location Always permission flow, active-app start gate, location background mode, SQLite queue with iOS file protection, 15-minute retention, and batch acknowledgement committed; Xcode/device tests pending |
| TASK-032 | Integrate React Native native location TurboModule | IN_PROGRESS | TypeScript Codegen spec, Android package registration, iOS module provider, app adapter, and adapter unit tests committed; Codegen/native compilation and Jest run pending |
| TASK-033 | Implement local offline location queue | IN_PROGRESS | Native SQLite queue on both platforms, 15-minute retention, max batch 500, monotonic sequence and explicit acknowledgement; server upload not implemented |
| TASK-034 | Connect driver Online/Offline to authorized tracking sessions | TODO | Requires Identity/Driver session API and UI availability workflow |
| TASK-035 | Implement authenticated location batch ingestion API | TODO | Proposed API-003 documented; implementation requires Identity, device/session persistence, database migrations, and idempotent durable acknowledgement |
| TASK-036 | Specify driver availability and location ingestion contracts | IN_REVIEW | Proposed API-001 through API-005 and ADR-013 documented; security/device/session design review pending |
| TASK-037 | Approve database and migration baseline | TODO | ADR-012 proposes PostgreSQL/PostGIS + Flyway; exact versions and compatibility evidence pending |

## Verification evidence
- Backend CI run 4: build and tests passed using the committed Maven Wrapper.
- Web CI: exact Node 26.15.0 / npm 11.21.3 checks, `npm ci`, typecheck, and both Vite production builds passed.
- Driver Mobile JS CI: exact Node/npm checks, `npm ci`, TypeScript typecheck, and Jest render test passed.
- Native bootstrap workflow run 3: React Native Community CLI generated Android and iOS project scaffolds; generated directories and native project files were fetched back from GitHub.
- Android SDK 37 package was not available in the stable SDK repository. Android build baseline was adjusted to SDK 36 / Build Tools 36.0.0; SDK package installation has now passed in the current CI run.
- Native build workflows were repeatedly restarted/cancelled while the native module files were being committed; the latest code commit has a fresh Driver Mobile CI run queued. CI is not a development phase gate.
- No physical-device background-location test has been run.
- The native location implementation and adapter tests were committed after the earlier passing mobile JavaScript CI run; the new code has not yet been confirmed by a fresh TypeScript/Jest/Android/iOS build run.
- No backend Online session, location upload endpoint, or server acknowledgement flow exists yet.
