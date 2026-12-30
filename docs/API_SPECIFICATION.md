# API Specification Baseline

## Conventions
- HTTPS REST for request/response operations.
- Version APIs under /api/v1 unless an approved compatibility strategy changes this.
- Use consistent error envelopes with stable machine-readable codes, safe user-facing messages, correlation IDs, and field validation details.
- Require authentication and domain authorization for protected resources.
- Use idempotency keys for retryable state-changing operations where duplicate execution is harmful.
- Define pagination, filtering, sorting, timestamps, and timezone behavior consistently.

## Realtime
WebSocket is the proposed realtime transport. Define authentication at connection establishment, authorization per subscription, heartbeat, reconnect, backpressure, stale connection handling, and event versioning.

## Driver location contract — conceptual
A location event should carry eventId, driverId, deviceId, sessionId, sequence, latitude, longitude, accuracy, speed, heading, recordedAt, and receivedAt. Validate coordinate ranges, timestamps, session ownership, and sequence behavior.

## Status
No endpoint is implemented or frozen. Detailed API-### contracts must be approved before implementation.
