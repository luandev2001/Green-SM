# Architecture Decisions

## ADR-001 — Domain-Oriented Modular Monolith
**Status:** Accepted (initial foundation)

Start with a modular monolith. Keep domain boundaries explicit and avoid premature microservice decomposition. Reconsider extraction only when independent scaling, ownership, deployment, or fault-isolation evidence justifies it.

## ADR-002 — Redis GEO and PostGIS
**Status:** Proposed

Use Redis GEO as a fast candidate/latest-location index and PostgreSQL/PostGIS as durable spatial and transactional storage. Redis is not the source of truth for driver assignment.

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
- Use spring-boot-starter-webmvc for the initial synchronous HTTP API.
- Use spring-boot-starter-actuator for health/readiness/liveness foundation.
- Use spring-boot-starter-test for automated tests.
- Keep the backend as a domain-oriented modular monolith initially.

### Alternatives
1. Spring Boot 3.5.16 — not selected; the project owner approved a major-version change to 4.0.10.
2. Spring Boot 4.0.10 — selected.

### Consequences and risks
- Spring Framework 7 / Spring Boot 4 dependency compatibility must be checked when adding libraries.
- Third-party starters and integrations must explicitly support Spring Boot 4.
- Avoid copying Spring Boot 3-era configuration or APIs without checking migration guidance.
- Build, test, dependency-tree, and vulnerability checks are required before release.

### Reconsideration triggers
Reconsider if a required production dependency lacks Spring Boot 4 compatibility or if verified build/security evidence reveals a blocking issue.

## ADR-012 — PostgreSQL/PostGIS and Flyway Persistence Baseline
**Status:** Accepted

### Context
Driver availability sessions, idempotent location history, latest-location state, and future trip/booking workflows require transactional persistence and spatial queries. The project currently has no database driver, migration framework, or database container.

### Decision
- Use PostgreSQL 18 as the transactional database baseline.
- Enable PostGIS 3.7 for geography and spatial indexes.
- Use Flyway versioned SQL migrations.
- Use Spring JDBC for the first persistence implementation; do not add JPA/Hibernate until entity lifecycle and query requirements justify it.
- Use the Spring Boot 4-managed PostgreSQL JDBC driver and Flyway versions.
- For local development, use postgis/postgis:18-3.7. PostgreSQL 18 images use /var/lib/postgresql as the data volume path. The upstream image currently publishes the 18-3.7 tag; the 18-3.7.0 tag is not assumed.

### Alternatives
1. PostgreSQL without PostGIS — rejected for location-centric spatial operations.
2. PostgreSQL + PostGIS + Hibernate Spatial — not selected for the initial foundation; JDBC keeps SQL and spatial behavior explicit.
3. MySQL — not selected because PostGIS provides the required geography and spatial indexing capabilities.
4. PostgreSQL 19 — not selected for the initial baseline because the PostGIS image maintainers recommend PostgreSQL 18 for new production-oriented deployments while PostgreSQL 19 is new.

### Consequences and risks
- PostgreSQL 18 volume paths differ from PostgreSQL 17 and earlier; Compose must mount the correct path.
- Flyway PostgreSQL support requires the PostgreSQL database module in addition to Flyway core/starter.
- PostGIS extension creation must be part of versioned database initialization.
- Spatial query plans, GiST index selectivity, retention, and history partitioning require measured workloads.
- The initial migration and local Compose service are committed. The API currently keeps Flyway disabled by default; set DB_MIGRATIONS_ENABLED=true when running against the local database.

### Reconsideration triggers
Reconsider if Spring Boot 4 dependency management, PostGIS image availability, developer host architecture, or production hosting constraints reveal a compatibility or operational blocker.

## ADR-013 — Centralized OIDC Identity with Keycloak and Google Identity Brokering
**Status:** Accepted

### Context
Green SM serves Passenger Web, Admin Web, and Driver Mobile clients. Authentication must be shared across these clients without creating a separate password and session system in the ride-hailing backend. Google sign-in is required as an external identity option. The backend must validate access tokens and enforce domain roles without trusting user or driver identifiers supplied by clients.

### Decision
- Use Keycloak 26.8.4 as the central OpenID Connect Identity Provider and account-management boundary.
- Configure Google as an upstream OIDC/social Identity Provider through Keycloak Identity Brokering. Applications integrate with Keycloak only; they do not integrate directly with Google.
- Use separate public OIDC clients for Passenger Web, Admin Web, and Driver Mobile. All use Authorization Code Flow with PKCE S256; no client secret is embedded in browser or native applications.
- Define `greensm-platform-api` as the resource-server audience. A Keycloak client scope adds this audience to application access tokens.
- Configure Spring Boot 4.0.10 as a stateless OAuth2 Resource Server. Validate token signature, issuer, timestamps, and audience; map only the allowlisted Keycloak realm roles PASSENGER, DRIVER, and ADMIN.
- Use the immutable external identity pair `(issuer, subject)` for account linking. Email is not a primary key.
- Keep Keycloak persistence in a dedicated PostgreSQL database, separate from Green SM business data.
- Use Keycloak development mode only for local development. Production requires HTTPS, production mode, managed secrets, strict hostname, backups, and high availability.

### Alternatives
1. Direct Google integration in every client — rejected because it duplicates identity-provider configuration, complicates account linking, and creates multiple token issuers for the API.
2. Build and operate a custom Spring Authorization Server — rejected because it recreates credential, MFA, session, recovery, federation, and account-management responsibilities.
3. Keycloak without external identity brokering — not selected because Google login is an explicit product requirement.

### Consequences and risks
- Security: Keycloak is the trust anchor for API identity and role claims. Realm/client configuration changes must be reviewed. Access tokens must target the API audience. Public clients use PKCE and never hold secrets. Role grants for DRIVER and ADMIN require business approval.
- Performance: JWT verification is local using cached JWKS keys and avoids a remote introspection call on every API request. Key rotation and JWKS refresh must be observed. Token size increases with claims and roles; keep claims minimal.
- Reliability: Keycloak outage blocks new logins and refreshes. Existing unexpired JWTs can continue to be validated with cached signing keys. Define short access-token lifetimes, refresh behavior, and recovery procedures.
- Operations: Keycloak requires database backup/restore, patching, TLS, monitoring, admin access control, and HA sizing. Realm JSON import is a bootstrap mechanism, not a production configuration reconciliation system.
- Migration/rollback: preserve the issuer and subject mapping across migrations. Back up the Keycloak database before upgrades. Keycloak database migrations may not be reversible by downgrading the container; restore the matching database backup for rollback. If replacing the IdP, implement an explicit identity-link migration before switching issuers.
- Application authorization remains in Green SM. Keycloak authenticates users and supplies coarse platform roles; domain rules such as driver verification, account suspension, trip ownership, and operational scope must be checked by application services.

### Reconsideration triggers
Reconsider Keycloak hosting or federation if the platform adopts a managed enterprise IdP, requires multi-region identity, changes its compliance or availability targets, or measured identity workloads justify a different architecture.
