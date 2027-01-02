# Test Strategy

## Test layers
- Unit: domain rules, state transitions, validation, pricing calculations.
- Integration: database constraints, migrations, Redis, messaging, provider adapters.
- Contract: REST, WebSocket, and event schema compatibility.
- End-to-end: passenger booking, driver acceptance, trip lifecycle, cancellation, payment.
- Mobile: permission changes, background/foreground transitions, process death, reboot, offline buffering, reconnect, battery behavior on real devices.
- Performance: isolated connection, GPS ingestion, fanout, discovery, dispatch, and database workloads.
- Security: authorization boundaries, IDOR, session revocation, sensitive-data logging, dependency and configuration checks.

## Database and persistence integration tests
- Start the pinned PostgreSQL/PostGIS service and let Flyway apply all versioned migrations.
- Assert PostGIS is installed and the expected driver/session/location tables and GiST indexes exist.
- Verify driver device ownership and revoked-device rejection.
- Verify only one ACTIVE availability session per driver under the database partial unique index.
- Verify heartbeat lease renewal uses optimistic version checks and rejects stale versions.
- Verify normal Offline receives only a bounded upload grace window; security revocation receives none.
- Verify background location permission is required before an ACTIVE tracking session can be created.
- Verify batch history, latest-location state, and acknowledgement watermark commit atomically.
- Verify idempotency replay returns the original receipt, including after session revocation.
- Verify same idempotency key with changed sample content is rejected.
- Verify duplicate sequence payloads are identical to previously accepted samples.
- Verify monotonic sequence gaps are accepted after bounded mobile queue retention, while out-of-order batches are rejected.
- Verify failed batch transactions leave no receipt or partial history rows.
- Verify older sessions cannot overwrite latest-location state from a newer session.

## Driver location test cases
- Reject Online transition without an authorized session and explicit location-sharing consent.
- Reject Online transition when location permission is denied or not yet granted.
- Serialize concurrent Online and Offline transitions.
- Stop native collection when the driver goes Offline or native startup fails.
- Validate native JSON status and location batch payloads before exposing them to application code.
- Reject out-of-range coordinates, invalid timestamps, malformed sequence values, and invalid acknowledgement cursors.
- Bound batch requests to 500 records.
- Retain no more than the configured 15-minute local location window.
- Preserve unacknowledged records across app process restart until retention expires.
- Acknowledge records only after an authenticated server confirms durable ingestion.
- Stop collection after permission revocation and session revocation.
- Verify Android foreground-service notification, process recreation, and permission behavior on supported Android versions.
- Verify iOS Always authorization, background mode, suspension, termination, and force-quit behavior on supported iOS versions.

## Critical invariants
- No duplicate active assignment.
- Duplicate location event does not corrupt state.
- Out-of-order sequence is handled deterministically.
- Unauthorized passenger cannot read driver location outside allowed trip scope.
- Revoked driver session cannot continue authorized ingestion.
- Payment capture is idempotent.
- Failed transaction does not publish an event as committed.
- Location collection never starts before explicit Online consent and permission grant.
- Going Offline stops new location collection and prevents stale session restart.

## Evidence policy
Record exact command, environment, version, test count, result, and known exclusions. Tests not run must be marked NOT VERIFIED. Device-specific claims require device test evidence. CI is advisory during early development as described in ENGINEERING_WORKFLOW.md; release gates remain mandatory.

## OIDC and authorization tests
- Verify public health and ping endpoints remain accessible without a bearer token.
- Verify protected identity endpoints reject anonymous requests with 401.
- Verify `GET /api/v1/auth/me` projects only the approved issuer, subject, username, email, and platform role claims.
- Verify Keycloak `realm_access.roles` maps only PASSENGER, DRIVER, and ADMIN to Spring Security authorities.
- Verify a Passenger token cannot access Driver routes and a Driver token passes the route authorization layer.
- Verify wrong issuer, wrong audience, invalid signature, expired token, and not-before violations are rejected using decoder-level integration tests against a controlled OIDC test issuer or a real local Keycloak instance.
- Verify CORS preflight permits only configured web origins and does not enable cross-origin credentials.
- Verify Google Identity Brokering using a real configured Google OAuth client; this test is environment-dependent and is not covered by mocked JWT tests.
- Verify OIDC discovery and JWKS rotation/recovery against the local Keycloak service.

## Current OIDC verification boundary
MockMvc security tests exercise authorization and claim mapping without contacting Keycloak. They do not prove real JWT signature verification, issuer/audience decoder behavior, Keycloak realm import, Google login, or mobile browser redirect behavior. Those require the local Keycloak integration workflow and a configured Google OAuth client.
