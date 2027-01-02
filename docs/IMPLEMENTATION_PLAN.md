# Implementation Plan

## Phase 01 — Requirements and Architecture
**Status:** Initial requirements and architecture baseline recorded. Stakeholder sign-off and detailed workload/SLA approval remain open.

## Phase 02 — Project Foundation
**Status:** In progress — web/backend foundation is verified; native location integration is implemented as an initial code baseline and awaits native build/device validation.

### Completed with CI evidence
1. Repository documentation, ADR baseline, monorepo structure, and stable task/session tracking.
2. Spring Boot 4.0.10 / Java 21 backend scaffold with Maven Wrapper, Actuator, and context-load test.
3. Passenger Web and Admin Web React/TypeScript application shells with locked dependencies.
4. Backend Maven Wrapper build verification passed.
5. Passenger/Admin typecheck and production builds passed.
6. React Native 0.89.1 JavaScript/TypeScript shell and unit test passed.
7. Generated Android and iOS native project scaffolds from the official React Native Community CLI template.
8. Added a typed React Native Turbo Native Module specification and application adapter for native location tracking.
9. Implemented an Android location foreground service, runtime permission request, visible notification with Go Offline action, and SQLite location queue.
10. Implemented an iOS Core Location module, Always permission flow, location background mode, and SQLite queue with iOS file protection.
11. Added 15-minute queue retention, batch reads capped at 500, sequence-based acknowledgement, and adapter validation tests.

### Implemented — verification pending\n1. Accepted ADR-012 for PostgreSQL 18 + PostGIS 3.7 + Flyway + Spring JDBC.\n2. Added Spring JDBC, Flyway starter, PostgreSQL Flyway module, and PostgreSQL JDBC driver using Spring Boot dependency management.\n3. Added V1 migration for driver devices, availability sessions, location batches, location history, and latest locations with ownership/idempotency/spatial constraints.\n4. Added local PostGIS Compose service and .env.example; configured opt-in Flyway startup.\n\n### Implemented — verification pending
5. Added JDBC persistence for driver device registration, availability session creation, optimistic heartbeat lease renewal, local Offline grace, and security revocation.
6. Added repository integration tests for single-active-session enforcement, device revocation/platform binding, permission gate, and grace-window behavior.

### Implemented — verification pending\n7. Added transactional JDBC location batch persistence with per-session row locking, idempotency-key replay, payload hash conflict detection, duplicate sequence payload checks, contiguous sequence validation, PostGIS history inserts, latest-location upsert guarded against older sessions, and durable acknowledgement updates.\n8. Added integration tests for accepted batches, idempotent replay after revocation, changed payload conflicts, duplicate sequences, sequence-gap rollback, and Offline grace uploads.\n\n### In progress
1. Verify generated Codegen interfaces and Android/iOS native compilation; CI is useful evidence but does not block parallel development.
2. Run native location lifecycle tests on physical Android and iOS devices.
3. Connect Online/Offline to authenticated backend-issued tracking sessions.
4. Implement durable batch upload, idempotent server ingestion, retry/backoff, and acknowledgement only after server commit.
5. Add PostgreSQL/PostGIS migrations and local infrastructure.
5. Complete observability, API conventions, CI coverage, and operational smoke tests.
6. Verify all builds and update session handoff.

## Phase 03 — Identity and Driver Management
Implement authentication, authorization, passenger/driver profiles, driver verification, device and session management.

## Phase 04 — Geolocation and Realtime
Implement permission-aware driver location ingestion, offline buffering, batch synchronization, sequence validation, latest-location indexing, durable history, and authorized realtime delivery.

## Phase 05 — Driver Discovery and Matching
Implement nearby-driver discovery, candidate ranking, ETA estimation, atomic assignment, idempotency, and contention handling.

## Phase 06 — Trip Management
Implement booking and trip lifecycle state transitions, cancellation, and auditability.

## Phase 07 — Dynamic Pricing
Implement quote calculation, immutable quote snapshots, versioned pricing rules, and controlled surge pricing.

## Phase 08 — Payment
Implement provider integration, idempotent capture, refund, reconciliation, and financial audit.

## Phase 09 — Frontend Product Completion
Complete passenger, driver, and admin journeys against approved API contracts.

## Phase 10 — Observability and Reliability
Complete metrics, traces, structured logs, alerting, resilience, and operational runbooks.

## Phase 11 — Performance and Scalability
Benchmark connection capacity, GPS ingestion, fanout, dispatch, database, and end-to-end workloads independently. Treat 1M concurrent connections as a capacity objective, not 1M RPS.

## Phase 12 — Production Readiness
Complete security review, backup/restore, disaster recovery, deployment, operational readiness, and release acceptance.
