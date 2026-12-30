# Database Design Baseline

## Principles
- PostgreSQL with PostGIS is the proposed transactional source of truth for driver sessions, trip state, and durable spatial data.
- Redis GEO is a derived, ephemeral latest-location/candidate index, not assignment authority.
- Keep latest location separate from durable history.
- Every table requires an owning domain and explicit lifecycle/retention policy.
- Use Flyway versioned migrations; do not rely on Hibernate schema generation in shared environments.

## Proposed location/session entities

### `driver_devices`
- `id` (UUID), `driver_id`, platform, app_version, device_public_key/reference, registered_at, last_seen_at, revoked_at.
- Device ownership and revocation are server-controlled. Never trust a client-supplied device ID without binding it to the authenticated driver.

### `driver_availability_sessions`
- `id` (UUID, opaque tracking session ID), `driver_id`, `device_id`, status, consent_version, started_at, last_heartbeat_at, ended_at, end_reason, created_at, updated_at, version.
- Enforce at most one active session per driver through a database constraint or transactional locking strategy.
- Distinguish normal DRIVER_OFFLINE from security revocation so only normal Offline sessions can receive a bounded delayed-upload grace window.

### `driver_latest_locations`
- `driver_id` primary key, `tracking_session_id`, `sequence`, latitude, longitude, geography point, accuracy, speed, heading, recorded_at, received_at.
- Update only when the incoming sample is newer under the agreed sequence/timestamp rule.

### `driver_location_history`
- `tracking_session_id`, sequence, driver_id, coordinates/geography point, telemetry, recorded_at, received_at.
- Unique idempotency key: `(tracking_session_id, sequence)`.
- Add a GiST index for spatial queries and B-tree indexes for session/time lookups.
- Evaluate time partitioning after measured volume and retention requirements are known; partitioning changes uniqueness design and should not be introduced blindly.

## Other candidate entities
Identity: users, credentials, roles, refresh_sessions.
Driver: driver_profiles, driver_verifications, driver_status.
Dispatch: dispatch_requests, driver_assignments.
Booking/Trip: bookings, trips, trip_state_transitions.
Pricing: pricing_rules, pricing_rule_versions, fare_quotes.
Payment: payment_intents, payment_transactions, refunds, reconciliation_records.
Audit: audit_events.

These are conceptual candidates, not approved physical schemas.

## Required constraints to design
- Unique active availability session per driver.
- Device/session ownership and revocation constraints.
- Unique location sequence within a tracking session.
- Idempotency key uniqueness within a defined scope.
- Unique active assignment per driver and booking where business rules require it.
- Foreign keys and check constraints for lifecycle invariants.
- Explicit time partitioning and retention strategy for high-volume location history.

## Migration policy
Use versioned forward migrations. Prefer expand/contract for changes requiring rolling deployment. Never edit an already-applied migration in shared environments; add a corrective migration.

## Decision status
PostgreSQL/PostGIS + Flyway is a proposed baseline in ADR-012. Exact container image, extension, driver, Flyway, and Spring Boot 4 compatibility versions must be checked before dependencies or compose files are committed.
