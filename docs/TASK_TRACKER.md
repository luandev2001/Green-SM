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
| TASK-023 | Initialize database and migrations | DONE | V1 Flyway migration and PostGIS schema verified by Backend CI run 53255558833 against `postgis/postgis:18-3.7`; full Maven verify passed |
| TASK-024 | Configure local infrastructure | IN_PROGRESS | Local PostgreSQL/PostGIS Compose service and .env.example committed; container startup/healthcheck not yet verified |
| TASK-025 | Configure CI pipeline | IN_PROGRESS | Backend, web, and JS/mobile checks passed previously; native Android/iOS build verification remains tracked but does not block early feature development |
| TASK-026 | Define API conventions | IN_REVIEW | Proposed API-001 through API-005 cover server-issued availability sessions, local-first Offline, lease heartbeat, idempotent batch ingestion, and durable acknowledgement; auth/security review remains |
| TASK-027 | Add health checks and observability baseline | IN_PROGRESS | Actuator health/readiness/liveness config committed; metrics/tracing/logging remain |
| TASK-028 | Add foundation smoke tests | DONE | Backend context-load test, mobile render test/typecheck, and web typecheck/build passed |
| TASK-029 | Generate and commit Maven Wrapper | DONE | Maven Wrapper 3.4.0 and Maven 3.10.3 committed; wrapper-based verify and checksum lockdown passed |
| TASK-030 | Complete native location lifecycle and queue hardening | IN_PROGRESS | Android/iOS retention, native queue handling, JS contract validation, and lifecycle tests added; tests/builds/device behavior still require execution evidence |
| TASK-031 | Implement authenticated location batch ingestion and session revocation | IN_PROGRESS | OIDC JWT authentication, Keycloak role mapping, route guards, and current-identity API are implemented. Driver session/location application services, authenticated endpoints, request idempotency, rate limiting, and revocation API remain. |
| TASK-032 | Implement driver availability session persistence | DONE | JDBC repository and PostGIS integration tests cover device registration, one ACTIVE session per driver, lease heartbeat/versioning, Offline grace, security revocation, and permission/device guards; 6 tests passed in Backend CI run 53255558833 |
| TASK-033 | Implement transactional location batch persistence | DONE | Transactional PostGIS-backed ingestion, canonical SHA-256, idempotent replay/conflict detection, duplicate sequence verification, ordered samples with monotonic gaps, history/latest writes, Offline grace, and durable acknowledgements. Backend CI run 53255558833 passed all 10 `DriverLocationBatchRepositoryTests`; JDBC timestamp binding uses microsecond-normalized `java.sql.Timestamp` (commit bd5f5c2). |
| TASK-034 | Integrate Keycloak OIDC identity foundation | DONE | Spring OAuth2 Resource Server, issuer/audience validation configuration, allowlisted realm-role converter, stateless route authorization, current identity endpoint, OIDC tests, Keycloak 26.8.4 local Compose services, imported realm with three PKCE clients and API audience. Backend CI run 53256811683 passed 24 tests; Identity Infrastructure CI run 53256756325 passed live Keycloak startup, realm import, OIDC discovery, and client assertions. |
| TASK-035 | Configure Google as Keycloak upstream Identity Provider and verify real login | TODO | Google OAuth client credentials must be created in the project owner's Google Cloud Console and configured in Keycloak. The exact broker callback and setup procedure are documented; real Google authorization-code login remains unverified. |
| TASK-036 | Integrate Passenger and Admin Web OIDC login | TODO | Keycloak public clients are provisioned and Vite dev ports are pinned to their redirect URIs; Web CI run 53257067562 passed typecheck and production builds. Frontend Authorization Code + PKCE, callback handling, token lifecycle, logout, and API integration remain. |
| TASK-037 | Integrate Driver Mobile OIDC login | TODO | Keycloak public mobile client and redirect scheme are provisioned. Native system-browser Authorization Code + PKCE, secure token storage, deep-link callback, and logout remain. |

## Verification evidence
- Backend CI run 53255558833: Maven verify passed against PostgreSQL 18/PostGIS 3.7; 18 tests passed, 0 failures, 0 errors. Backend CI run 53256811683 passed Maven verify after OIDC dependencies and security tests were added: 24 tests passed, 0 failures, 0 errors (including 2 role converter and 4 OIDC MockMvc tests). Identity Infrastructure CI run 53256756325 passed Docker Compose validation, Keycloak 26.8.4 startup, realm import, OIDC discovery metadata, and admin-API assertions for the Passenger/Admin/Driver PKCE clients and API resource client.
- Web CI: Node 26.15.0 / npm 11.21.3 checks, npm ci, typecheck, and both Vite production builds passed.
- Driver Mobile JS CI previously passed exact Node/npm checks, npm ci, TypeScript typecheck, and Jest render test.
- Native bootstrap workflow generated Android and iOS project scaffolds.
- Current implementation commits include native Android and iOS location modules, queue hardening, JS adapter validation, lifecycle tests, transactional location batch persistence, and the initial Keycloak OIDC security boundary.
- OIDC security tests cover public health/ping, anonymous rejection, current identity claims, role mapping, and driver-route authorization. Backend CI execution is pending. New DriverLocationSession and NativeLocationTracking Jest tests have been committed; latest mobile CI execution is pending and is not a blocker for continued early development.
- Android Gradle assembleDebug and iOS Simulator Xcode build remain NOT VERIFIED in the current development state.
- No physical-device background-location test has been run.
