# API Specification Baseline

## Conventions
- HTTPS REST for request/response operations.
- Version APIs under /api/v1 unless an approved compatibility strategy changes this.
- Use consistent error envelopes with stable machine-readable codes, safe user-facing messages, correlation IDs, and field validation details.
- Require authentication and domain authorization for protected resources.
- Use idempotency keys for retryable state-changing operations where duplicate execution is harmful.
- Define pagination, filtering, sorting, timestamps, and timezone behavior consistently.

## Authentication and identity

### API-006 — Read current authenticated identity
- **Method:** GET /api/v1/auth/me
- **Authentication:** Bearer access token issued by the configured Keycloak realm.
- **Validation:** API validates JWT signature using the issuer JWKS, exact `iss`, timestamp claims, and the `greensm-platform-api` audience.
- **Response:** issuer, subject, preferred username, email (when present), and supported realm roles (PASSENGER, DRIVER, ADMIN).
- **Identity rule:** Use `(issuer, subject)` as the external identity key. Email and username are mutable attributes and must not be used as primary identity keys.
- **Authorization:** The API maps allowlisted Keycloak realm roles to Spring Security authorities. `/api/v1/driver/**` requires DRIVER, `/api/v1/passenger/**` requires PASSENGER, and `/api/v1/admin/**` requires ADMIN. Domain services must still enforce account status, driver verification, resource ownership, and trip-level authorization.
- **Public endpoints:** `/api/v1/system/ping` and `/actuator/health/**` are public. Unmatched routes are denied by default.

## Driver availability and location ingestion — proposed contracts

These contracts remain proposed API designs and are not exposed as HTTP endpoints yet. The database schema, internal JDBC session persistence, and transactional location batch persistence are implemented and verified by PostGIS-backed Backend CI run 53255558833. Public endpoints still require authenticated driver identity, authorization, request-level idempotency handling, rate limiting, and a reviewed location privacy policy.

### API-001 — Start driver availability session
- **Method:** POST /api/v1/driver/availability-sessions
- **Authentication:** Bearer access token; principal must have the DRIVER role.
- **Headers:** Idempotency-Key required.
- **Request:**
  ```json
  {
    "deviceId": "registered-device-id",
    "consentVersion": "driver-location-consent-v1",
    "permissionStatus": "background"
  }
  ```
- **Response:** 201 Created with opaque trackingSessionId, status=ACTIVE, startedAt, leaseExpiresAt, heartbeatIntervalSeconds, maximumBatchSize, and offlineUploadGraceSeconds.
- **Rules:** Server verifies driver/device ownership and eligibility. At most one active availability session per driver unless an approved multi-device policy is introduced. Repeated request with the same idempotency key returns the original result.
- **Proposed lease policy:** heartbeat every 30 seconds and a 90-second session lease. These are development defaults, not approved SLAs. The server expires abandoned sessions and rejects new location samples after lease expiry.

### API-002 — End driver availability session
- **Method:** DELETE /api/v1/driver/availability-sessions/{trackingSessionId}
- **Authentication:** session owner or authorized operations principal.
- **Rules:** Idempotent. A normal driver Offline action records endedAt and endReason=DRIVER_OFFLINE. A security/session revocation records a distinct terminal reason and must reject further uploads.
- **Mobile privacy rule:** When the driver explicitly chooses Offline, stop native collection locally immediately, then submit the idempotent server termination request. A network failure must never keep local GPS collection running; retry the server termination separately. The server lease is the fallback for abandoned or disconnected sessions.

### API-003 — Upload a location batch
- **Method:** POST /api/v1/driver/availability-sessions/{trackingSessionId}/locations:batch
- **Authentication:** active session owner and bound device. Device identity is derived from the authenticated token/session binding; do not trust a device ID supplied only in the body.
- **Headers:** Idempotency-Key required.
- **Request:** 1–500 strictly increasing samples. Each sample contains sequence, latitude, longitude, accuracyMeters, nullable speedMetersPerSecond, nullable headingDegrees, and device-recorded recordedAt. The client must serialize batch uploads per tracking session.
- **Validation:** sequence is a positive safe integer and strictly increasing within a batch. Sequence gaps are allowed because the local queue has a bounded retention window. The server accepts monotonic gaps, but rejects samples that are not strictly ordered within a batch. The client must not send a later batch until the earlier batch is acknowledged, so acknowledgedThroughSequence remains a safe deletion watermark. Latitude is [-90, 90], longitude is [-180, 180]; numeric telemetry must be finite and non-negative where applicable. Initial implementation accepts samples no older than 15 minutes, no more than 2 minutes in the future, not before session start, and not after the recorded Offline transition. These are implementation defaults subject to product/privacy review.
- **Transaction:** validate the complete batch, verify session/device ownership, insert durable history with a unique key on (tracking_session_id, sequence), and update latest location only when the incoming sample is newer. Same-key/same-payload retries are duplicates; same-key/different-payload is a conflict.
- **Response:** acceptedCount, duplicateCount, acknowledgedThroughSequence, and server receivedAt. acknowledgedThroughSequence is the highest sequence in the request durably stored or already stored with an identical payload. The response may acknowledge only records durably committed or verified as identical duplicates. The server computes a canonical SHA-256 digest from typed sample values; clients do not supply a trusted payload hash.
- **Offline grace:** samples captured no later than a normal DRIVER_OFFLINE transition may be uploaded during a server-configured grace window (proposed 15 minutes). Revoked sessions receive no grace. Reject samples recorded after endedAt.
- **Mobile invariant:** call native acknowledgeBatch(sequenceThrough) only after receiving a successful durable acknowledgement. Never delete queue records merely because an HTTP request was sent.

### API-004 — Driver availability heartbeat
- **Method:** POST /api/v1/driver/availability-sessions/{trackingSessionId}/heartbeat
- **Authentication:** active session owner and bound device.
- **Rules:** updates server receipt time and renews the session lease. Heartbeat is separate from GPS samples. Proposed cadence is 30 seconds with a 90-second lease; final values require device/network testing. A heartbeat does not substitute for a location sample.

### API-005 — Read current driver availability session
- **Method:** GET /api/v1/driver/availability-sessions/current
- **Authentication:** DRIVER principal.
- **Response:** current session state, server timestamps, device binding, lease expiry, and any required recovery action. Do not return raw location history from this endpoint.

## Error envelope
Use a consistent envelope with code, message, correlationId, and optional fieldErrors. Expected driver-location codes include DRIVER_SESSION_NOT_ACTIVE, DRIVER_SESSION_EXPIRED, DRIVER_SESSION_REVOKED, DEVICE_NOT_BOUND, LOCATION_BATCH_INVALID, LOCATION_SEQUENCE_CONFLICT, IDEMPOTENCY_KEY_CONFLICT, and LOCATION_PERMISSION_REQUIRED.

## Realtime
WebSocket is the proposed realtime transport. Define authentication at connection establishment, authorization per subscription, heartbeat, reconnect, backpressure, stale connection handling, and event versioning.

## Status
Driver API-001 through API-005 remain proposed contracts. Database schema, session repository, and transactional batch repository are implemented; Backend CI run 53255558833 passed 18 tests against PostGIS 3.7. No driver availability or location ingestion HTTP endpoint is implemented or frozen. Authentication/token validation, API-level idempotency, rate limiting, final lease policy, and privacy review remain open.
