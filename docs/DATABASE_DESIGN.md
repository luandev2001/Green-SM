# Database Design Baseline

## Principles
- PostgreSQL with PostGIS is the proposed transactional source of truth for driver sessions, trip state, and durable spatial data.
- Redis GEO is a derived, ephemeral latest-location/candidate index, not assignment authority.
- Keep latest location separate from durable history.
- Every table requires an owning domain and explicit lifecycle/retention policy.
- Use Flyway versioned SQL migrations; do not rely on Hibernate schema generation in shared environments.
- Start with Spring JDBC and explicit SQL. Add ORM only when entity lifecycle and query requirements justify it.

## Proposed location/session entities

### driver_devices
- id (UUID), driver_id, platform, app_version, registered_at, last_seen_at, revoked_at.
- Device ownership and revocation are server-controlled. Never trust a client-supplied device ID without binding it to the authenticated driver.
- Enforce a composite unique key (driver_id, id) for session ownership references.

### driver_availability_sessions
- id (UUID, opaque tracking session ID), driver_id, device_id, status, consent_version, permission_status, started_at, last_heartbeat_at, lease_expires_at, ended_at, end_reason, offline_upload_grace_until, last_accepted_sequence, created_at, updated_at, version.
- Enforce at most one ACTIVE session per driver with a partial unique index.
- Distinguish normal DRIVER_OFFLINE from security revocation. Only normal Offline sessions may receive a bounded delayed-upload grace window.
- Use a server-controlled lease to expire abandoned sessions when a device disconnects. The mobile client must stop local collection immediately on the driver's Offline action; server termination retries must not keep GPS collection active.

### driver_latest_locations
- driver_id primary key, tracking_session_id, sequence, latitude, longitude, geography point, accuracy, speed, heading, recorded_at, received_at.
- Update only when the incoming session/sequence is current and the sample is newer under the agreed ordering rule.
- Keep this table optimized for the latest state; do not use it as the historical audit record.

### driver_location_history
- tracking_session_id, sequence, driver_id, device_id, latitude, longitude, geography point, accuracy, speed, heading, recorded_at, received_at.
- Unique idempotency key (tracking_session_id, sequence).
- Add a GiST index for geography queries and B-tree indexes for session/time lookups.
- Sequence gaps are allowed because the mobile queue has bounded retention; values must still increase monotonically within each batch and across accepted batches. The client serializes uploads per session so a later batch cannot advance the acknowledgement watermark ahead of an earlier pending batch.
- Evaluate time partitioning after measured volume and retention requirements are known. Partitioning changes uniqueness design and should not be introduced blindly.

### driver_location_batches
- id, tracking_session_id, idempotency_key, payload_sha256, accepted_count, duplicate_count, acknowledged_through_sequence, received_at.
- Unique (tracking_session_id, idempotency_key).
- The server calculates a canonical SHA-256 digest from typed sample values. Repeated key with identical payload returns the stored result; repeated key with a different payload is an idempotency conflict.
- Insert batch receipt and location history in the same transaction so acknowledgement never precedes durable commit.

## Spatial representation
- Use PostGIS geography(Point, 4326) for meter-based distance calculations and GiST spatial indexing.
- Build points with longitude first and latitude second: ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography.
- Validate latitude and longitude in the API before database writes and retain explicit numeric coordinates for API serialization/audit.
- Redis GEO remains a derived cache/index and must be rebuildable from authoritative latest-location state.

## Required constraints to design
- Unique active availability session per driver.
- Device/session ownership and revocation constraints.
- Unique location sequence within a tracking session.
- Idempotency key uniqueness within a defined session scope.
- Foreign keys and check constraints for lifecycle invariants.
- Unique active assignment per driver and booking where business rules require it.
- Explicit time partitioning and retention strategy for high-volume location history.

## Migration policy
Use versioned forward migrations. Prefer expand/contract for changes requiring rolling deployment. Never edit an already-applied migration in shared environments; add a corrective migration.

## Initial migration V1

The first Flyway migration creates:
- `driver_devices`: device ownership and revocation metadata.
- `driver_availability_sessions`: server-owned availability/tracking lifecycle, heartbeat, lease, and accepted sequence watermark.
- `driver_location_batches`: idempotency receipts and durable acknowledgement metadata.
- `driver_location_history`: append-only location samples with session-scoped sequence uniqueness.
- `driver_latest_locations`: one latest spatial sample per driver.

The migration enables PostGIS and stores spatial points as `GEOGRAPHY(POINT, 4326)`. Writers must construct points with longitude first and latitude second:
`ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography`.

Integrity rules include one ACTIVE session per driver, device ownership through a composite foreign key, unique sequence per tracking session, idempotency key uniqueness per session, coordinate/range checks, and composite batch/session ownership. The API must write the batch receipt, history rows, latest-location state, and session sequence watermark in one transaction before acknowledging a batch. The internal repository serializes writes with a per-session row lock and prevents an older session from overwriting a newer session's latest location.

This is an initial schema foundation, not a complete identity model. Driver identity is represented by UUID references until the Identity/Driver domain tables are implemented. Location retention, archival, deletion, partitioning, encryption, and access audit policies remain open and must be decided before production.

## Local database

Compose file: `infrastructure/docker/docker-compose.yml`.

1. Copy `.env.example` to `.env` and replace the local password.
2. Start the database from the repository root:
   `docker compose --env-file .env -f infrastructure/docker/docker-compose.yml up -d`.
3. Enable migrations for the backend process with `DB_MIGRATIONS_ENABLED=true`.

The PostgreSQL 18 image volume is mounted at `/var/lib/postgresql`. The local Compose service is development-only and publishes port 5432 by default. Do not expose it publicly.

## Decision status
ADR-012 is accepted. PostgreSQL 18 + PostGIS 3.7 + Flyway + Spring JDBC are the initial persistence baseline. An earlier V1 revision was applied and verified in Backend CI run 53254250109 against the PostGIS 18-3.7 service. A later integration attempt exposed a malformed hash constraint and duplicated SQL tail in the current file; these were corrected, and the corrected V1 is pending a fresh CI verification. Local developer Compose startup remains to be verified.
