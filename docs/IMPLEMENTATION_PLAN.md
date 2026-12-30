# Implementation Plan

## Phase 01 — Requirements and Architecture
**Status:** Initial requirements and architecture baseline recorded. Stakeholder sign-off and detailed workload/SLA approval remain open.

## Phase 02 — Project Foundation
**Status:** In progress.

### Completed with CI evidence
1. Repository documentation, ADR baseline, monorepo structure, and stable task/session tracking.
2. Spring Boot 4.0.10 / Java 21 backend scaffold with Maven Wrapper, Actuator, and context-load test.
3. Passenger Web and Admin Web React/TypeScript application shells with locked dependencies.
4. Backend Maven Wrapper build verification passed.
5. Passenger/Admin typecheck and production builds passed.
6. React Native 0.89.1 JavaScript/TypeScript shell and unit test passed.
7. Generated Android and iOS native project scaffolds from the official React Native Community CLI template.

### In progress
1. Verify Android Gradle and iOS Xcode native builds in CI.
2. Add native location permissions and background service only with the complete consent and lifecycle workflow.
3. Implement native background-location adapters behind the typed TypeScript contract.
4. Add PostgreSQL/PostGIS migrations and local infrastructure.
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
