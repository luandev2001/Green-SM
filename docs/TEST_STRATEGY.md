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


## Driver location implementation checks
- TypeScript adapter: validate native JSON, reject malformed coordinates/status values, cap batch reads at 500, reject blank session IDs and invalid acknowledgements.
- Android static/build checks: Codegen generation, Kotlin compilation, manifest merge, foreground-service type and permission validation, SQLite schema migration.
- iOS static/build checks: CocoaPods Codegen, Objective-C++ compilation, SQLite system-library linkage, Info.plist background mode and usage descriptions.
- Android device scenarios: approximate/precise/denied permissions, location services disabled, Online from visible activity, app backgrounding, notification stop action, process recreation, queue persistence, permission revocation, OEM battery restrictions.
- iOS device scenarios: When In Use then Always permission flow, denial/restriction, Online from active app, background updates, app suspension, force quit, system termination, location services disabled, queue persistence, and permission downgrade.
- Queue scenarios: 15-minute retention pruning, bounded batch, duplicate upload retry, partial acknowledgement, out-of-order records, session boundary, and storage failure.
- Server integration is NOT VERIFIED until an authenticated location-ingestion endpoint and idempotent server acknowledgement contract exist.
