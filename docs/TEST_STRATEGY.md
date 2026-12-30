# Test Strategy

## Test layers
- Unit: domain rules, state transitions, validation, pricing calculations.
- Integration: database constraints, migrations, Redis, messaging, provider adapters.
- Contract: REST, WebSocket, and event schema compatibility.
- End-to-end: passenger booking, driver acceptance, trip lifecycle, cancellation, payment.
- Mobile: permission changes, background/foreground transitions, process death, reboot, offline buffering, reconnect, battery behavior on real devices.
- Performance: isolated connection, GPS ingestion, fanout, discovery, dispatch, and database workloads.
- Security: authorization boundaries, IDOR, session revocation, sensitive-data logging, dependency and configuration checks.

## Critical invariants
- No duplicate active assignment.
- Duplicate location event does not corrupt state.
- Out-of-order sequence is handled deterministically.
- Unauthorized passenger cannot read driver location outside allowed trip scope.
- Revoked driver session cannot continue authorized ingestion.
- Payment capture is idempotent.
- Failed transaction does not publish an event as committed.

## Evidence policy
Record exact command, environment, version, test count, result, and known exclusions. Tests not run must be marked NOT VERIFIED. Device-specific claims require device test evidence.
