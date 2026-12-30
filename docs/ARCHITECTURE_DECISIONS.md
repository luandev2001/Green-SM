# Architecture Decisions

## ADR-001 — Domain-Oriented Modular Monolith
**Status:** Accepted (initial foundation)

Start with a modular monolith. Keep domain boundaries explicit and avoid premature microservice decomposition. Reconsider extraction only when independent scaling, ownership, deployment, or fault-isolation evidence justifies it.

## ADR-002 — Redis GEO and PostGIS
**Status:** Proposed

Use Redis GEO as a fast candidate/latest-location index and PostgreSQL/PostGIS for durable spatial data and transactional ownership. Redis is not the source of truth for driver assignment.

## ADR-003 — Durable Event Streaming
**Status:** Proposed / conditional

Adopt Kafka for flows that require durable asynchronous delivery, replay, consumer isolation, or measured throughput. Define delivery semantics, idempotency, ordering, retry, dead-letter handling, schema evolution, and replay before production use.

## ADR-004 — WebSocket Realtime Gateway
**Status:** Proposed

Use WebSocket for authorized realtime updates. Define authentication, subscription authorization, reconnect, backpressure, fanout, and stale-connection handling.

## ADR-005 — Hybrid Routing
**Status:** Accepted

Use self-hosted routing infrastructure (OSRM and/or Valhalla, final engine subject to evaluation) with an external routing provider fallback. Define provider timeout, quota, cost, data consistency, and degradation policy.

## ADR-006 — Versioned Pricing Quotes
**Status:** Accepted

Pricing quotes must be versioned and immutable once accepted for a booking. Preserve the rule/version and calculation inputs needed for audit and dispute handling.

## ADR-007 — Hybrid Platform and Native Background Location Capability
**Status:** Accepted

Passenger and Admin are web applications. Driver is a mobile application and must integrate with native Android/iOS background-location capabilities. Location collection is permission-gated and starts only after an explicit driver Online action. OS lifecycle, permissions, battery policies, suspension, and process termination can interrupt tracking; uninterrupted execution must not be promised.

## ADR-008 — Separate Latest Location from Durable History
**Status:** Proposed

Separate the high-write latest-location path from durable location history. Define retention, access, archival, and deletion policies before production.

## ADR-009 — React Native Driver App with Native Background-Location Integration
**Status:** Accepted

### Context
The Driver App needs shared application UI and business logic across Android and iOS while requiring platform-specific background location behavior. A JavaScript runtime cannot be assumed to remain continuously executing in the background.

### Decision
- Build the Driver App with React Native and TypeScript.
- Implement Android and iOS background-location behavior using native platform integration.
- Place platform-specific behavior behind a typed application-facing abstraction.
- Native components own platform lifecycle integration and reliable location collection mechanisms.
- Design persistent offline buffering, batch synchronization, session identity, sequence validation, and permission-state handling.
- Start collection only after the driver explicitly goes Online and grants the required permissions.
- Stop or revoke tracking when the driver goes Offline, the session is revoked, or authorization is no longer valid.

### Alternatives
1. Native Kotlin and Swift applications.
2. React Native with native integration — selected.
3. React Native JavaScript-only tracking — rejected because it cannot provide the required native background execution guarantees.

### Consequences and risks
Android and iOS implementations require separate lifecycle and real-device testing. Battery usage, permission changes, OS suspension, process termination, and device vendor policies must be handled explicitly. Offline location records must be persisted safely and uploaded idempotently. Location access must be authorized, audited, and governed by retention policy.

## ADR-010 — Spring Boot 4.0.10 Backend Baseline
**Status:** Accepted

### Context
The original proposal targeted Spring Boot 3.x. The project owner explicitly selected Spring Boot 4.0.10 for this new project. Spring Boot 4.0.10 supports Java 17 through Java 27 and requires Spring Framework 7.0.11 or newer. It supports Maven 3.6.3 or newer.

### Decision
- Use Java 21.
- Use Spring Boot 4.0.10 and its managed dependency set.
- Use Maven for the backend build.
- Use `spring-boot-starter-webmvc` for the initial synchronous HTTP API.
- Use `spring-boot-starter-actuator` for health/readiness/liveness foundation.
- Use `spring-boot-starter-test` for automated tests.
- Keep the backend as a domain-oriented modular monolith initially.

### Alternatives
1. Spring Boot 3.5.16 — not selected; the project owner approved a major-version change to 4.0.10.
2. Spring Boot 4.0.10 — selected.

### Consequences and risks
- Spring Framework 7 / Spring Boot 4 dependency compatibility must be checked when adding libraries.
- Third-party starters and integrations must explicitly support Spring Boot 4.
- Avoid copying Spring Boot 3-era configuration or APIs without checking migration guidance.
- Build, test, dependency-tree, and vulnerability checks are required in CI before this baseline is considered verified.

### Reconsideration triggers
Reconsider if a required production dependency lacks Spring Boot 4 compatibility or if verified build/security evidence reveals a blocking issue.


## ADR-011 — Native Background Location and Device-Side Queue
**Status:** Accepted (initial implementation baseline; production validation pending)

### Context
The Driver App must collect location only while a driver has explicitly chosen Online and has an authorized tracking session. The collection mechanism must survive normal app backgrounding where the operating system permits it, persist samples during network outages, and expose permission or lifecycle degradation rather than promising uninterrupted tracking.

### Decision
- Use a React Native Turbo Native Module with a typed TypeScript Codegen specification named `NativeLocationTracking`.
- Android uses the platform `LocationManager` inside a `location` foreground service. The service is started only from a visible Driver activity after location permission and an enabled location provider are verified. The persistent notification includes an explicit Go Offline action.
- Android declares coarse/fine location permissions, `FOREGROUND_SERVICE`, and `FOREGROUND_SERVICE_LOCATION`. Do not request `ACCESS_BACKGROUND_LOCATION` for this foreground-service flow; the service must be started while the app is visible and then retains foreground-location access while the service remains active.
- iOS uses Core Location, requests When In Use followed by Always authorization, enables the `location` background mode, and starts standard location updates only while the app is active and the driver starts Online.
- Both platforms persist samples in app-private SQLite storage. The queue includes a monotonically increasing local sequence, session ID, coordinates, optional accuracy/speed/heading, and device-recorded timestamp.
- The local queue is bounded to a 15-minute retention window. Read batches are capped at 500 records. The application must acknowledge and delete records only after the backend confirms durable acceptance.
- iOS applies `NSFileProtectionCompleteUntilFirstUserAuthentication` to the database. Android relies on app-private storage protected by Android device file-based encryption.
- Platform-specific behavior remains behind `src/location/LocationTracking.ts`; the adapter validates JSON payloads before exposing them to the application.

### Alternatives
1. JavaScript timers or background JS tasks — rejected because JS execution is not a reliable background execution primitive.
2. Third-party background geolocation package — deferred; evaluate licensing, native compatibility, operational behavior, and support commitments before adoption.
3. Custom Kotlin/Swift platform integration — selected to retain explicit control over permissions, lifecycle, notification, persistence, and failure behavior.

### Consequences and trade-offs
- Android foreground service notifications are user-visible and consume battery; update cadence and distance filter require field measurement.
- Android OEM battery policies can still interrupt or restrict service behavior. A foreground service is not an unconditional execution guarantee.
- iOS Always permission and background mode are required for the intended background collection flow. If the user grants only When In Use, tracking start is rejected.
- iOS standard location updates do not guarantee relaunch after a user force-quits the app. App suspension, termination, reboot, and permission changes require device-specific testing and recovery UX.
- The local queue is not yet connected to a backend upload worker. Batch retrieval and acknowledgement are implemented as a native boundary only; no upload is considered complete until a server endpoint and idempotent acknowledgement protocol exist.
- Session IDs must be issued by an authenticated backend Online workflow. The native module validates non-empty session IDs but does not itself authenticate a driver or authorize a session.
- A 15-minute queue retention cap bounds local sensitive-data exposure and storage, but records older than that window are intentionally discarded.

### Security and privacy
Location collection is trip/availability-session scoped and requires explicit Online action. Offline must call `stop()`. Access to pending records is restricted to the application process. Server-side authorization, audit, retention, and deletion remain mandatory before production.

### Migration and rollback
The module is additive. Disable Online availability integration and call `stop()` to stop collection. Remove native service declarations, module registration, background mode, and the SQLite queue only through a coordinated app migration after pending records are no longer needed.

### Reconsideration triggers
Revisit the implementation if physical-device testing shows unacceptable battery use, location gaps, queue loss, OEM incompatibility, App Store/Play policy constraints, or if a vetted third-party provider offers materially better reliability with acceptable licensing and data handling.
