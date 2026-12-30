# API Specification Baseline

## Conventions
- HTTPS REST for request/response operations.
- Version APIs under `/api/v1` unless an approved compatibility strategy changes this.
- Use consistent error envelopes with stable machine-readable codes, safe user-facing messages, correlation IDs, and field validation details.
- Require authentication and domain authorization for protected resources.
- Use idempotency keys for retryable state-changing operations where duplicate execution is harmful.
- Define pagination, filtering, sorting, timestamps, and timezone behavior consistently.

## Driver availability and location ingestion — proposed contracts

These contracts are design baselines, not implemented endpoints. They require an authenticated driver identity, device registration, and persistent session storage before implementation.

### API-001 — Start driver availability session
- **Method:** `POST /api/v1/driver/availability-sessions`
- **Authentication:** Bearer access token; principal must have the DRIVER role.
- **Headers:** `Idempotency-Key` required.
- **Request:**
  ```json
  {
    "deviceId": "registered-device-id",
    "consentVersion": "driver-location-consent-v1",
    "permissionStatus": "background"
  }
  ```
- **Response:** `201 Created` with opaque `trackingSessionId`, `status=ACTIVE`, `startedAt`, server policy for heartbeat cadence, maximum batch size, and session expiry.
- **Rules:** server verifies driver/device ownership and eligibility; at most one active availability session per driver unless an approved multi-device policy is introduced. Repeated request with the same idempotency key returns the original result.

### API-002 — End driver availability session
- **Method:** `DELETE /api/v1/driver/availability-sessions/{trackingSessionId}`
- **Authentication:** session owner or authorized operations principal.
- **Rules:** idempotent. A normal driver Offline action records `endedAt` and `endReason=DRIVER_OFFLINE`. A security/session revocation records a distinct terminal reason and must reject further uploads. The mobile app must call native `stop()` immediately after the server accepts the Offline transition.

### API-003 — Upload a location batch
- **Method:** `POST /api/v1/driver/availability-sessions/{trackingSessionId}/locations:batch`
- **Authentication:** active session owner and bound device.
- **Headers:** `Idempotency-Key` required.
- **Request:** `deviceId` and 1–500 ordered samples. Each sample contains `sequence`, `latitude`, `longitude`, `accuracyMeters`, nullable `speedMetersPerSecond`, nullable `headingDegrees`, and device-recorded `recordedAt`.
- **Validation:** sequence is a positive safe integer and strictly increasing within a batch; latitude is [-90, 90], longitude is [-180, 180]; numeric telemetry must be finite and non-negative where applicable; timestamp skew and maximum accepted age are server-configured.
- **Transaction:** validate the complete batch, verify session/device ownership, insert durable history with a unique key on `(tracking_session_id, sequence)`, and update latest location only when the incoming sample is newer. Same-key/same-payload retries are duplicates; same-key/different-payload is a conflict.
- **Response:** return `acceptedCount`, `duplicateCount`, `acknowledgedThroughSequence`, and server `receivedAt`. The response may acknowledge only records durably committed in the transaction.
- **Offline grace:** samples captured before a normal DRIVER_OFFLINE transition may be uploaded during a server-configured grace window (proposed 15 minutes). Revoked sessions do not receive this grace.
- **Mobile invariant:** call native `acknowledgeBatch(sequenceThrough)` only after receiving a successful durable acknowledgement. Never delete queue records merely because an HTTP request was sent.

### API-004 — Driver availability heartbeat
- **Method:** `POST /api/v1/driver/availability-sessions/{trackingSessionId}/heartbeat`
- **Authentication:** active session owner and bound device.
- **Rules:** updates server receipt time and connectivity state; heartbeat is separate from GPS samples. Cadence and expiry thresholds are server-configured and remain to be approved.

### API-005 — Read current driver availability session
- **Method:** `GET /api/v1/driver/availability-sessions/current`
- **Authentication:** DRIVER principal.
- **Response:** current session state, server timestamps, device binding, and any required recovery action. Do not return raw location history from this endpoint.

## Error envelope
Use a consistent envelope with `code`, `message`, `correlationId`, and optional `fieldErrors`. Expected driver-location codes include `DRIVER_SESSION_NOT_ACTIVE`, `DRIVER_SESSION_REVOKED`, `DEVICE_NOT_BOUND`, `LOCATION_BATCH_INVALID`, `LOCATION_SEQUENCE_CONFLICT`, `IDEMPOTENCY_KEY_CONFLICT`, and `LOCATION_PERMISSION_REQUIRED`.

## Realtime
WebSocket is the proposed realtime transport. Define authentication at connection establishment, authorization per subscription, heartbeat, reconnect, backpressure, stale connection handling, and event versioning.

## Status
Driver API-001 through API-005 are proposed contracts pending Identity, device, database, and security design review. No driver availability or location ingestion endpoint is implemented or frozen.
