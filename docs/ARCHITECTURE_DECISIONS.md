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
1. Native Kotlin and Swift applications: strongest direct platform control, but two primary application codebases.
2. React Native with native integration: shared UI/business logic while retaining platform-specific location capability.
3. React Native JavaScript-only tracking: rejected because it cannot provide the required native background execution guarantees.

### Consequences and risks
- Android and iOS implementations require separate lifecycle and real-device testing.
- Battery usage, permission changes, OS suspension, process termination, and device vendor policies must be handled explicitly.
- React Native/native module compatibility must be validated against pinned versions.
- Offline location records must be persisted safely and uploaded idempotently.
- Location access must be authorized, audited, and governed by retention policy.

### Reconsideration triggers
Reconsider if platform tests show unacceptable reliability, native integration maintenance becomes disproportionate, or product requirements change to require native-only capabilities.
