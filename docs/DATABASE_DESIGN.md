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
- Sequence gaps are allowed because the mobile queue has bounded retention; values must still increase monotonically within a session.
- Evaluate time partitioning after measured volume and retention requirements are known. Partitioning changes uniqueness design and should not be introduced blindly.

### driver_location_batches
- id, tracking_session_id, idempotency_key, payload_sha256, accepted_count, duplicate_count, acknowledged_through_sequence, received_at.
- Unique (tracking_session_id, idempotency_key).
- Repeated key with identical payload returns the stored result; repeated key with a different payload is an idempotency conflict.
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

## Decision status
PostgreSQL 18 + PostGIS 3.7 + Flyway + Spring JDBC is proposed in ADR-012 and pending project-owner approval. No database dependency or Compose service is committed yet.
