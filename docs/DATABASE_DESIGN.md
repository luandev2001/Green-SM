# Database Design Baseline

## Principles
- PostgreSQL is the proposed transactional source of truth.
- PostGIS is proposed for durable spatial queries.
- Redis is a derived, ephemeral latest-location/candidate index, not assignment authority.
- Keep latest location separate from durable history.
- Every table requires an owning domain and explicit lifecycle/retention policy.

## Candidate entities
Identity: users, credentials, roles, sessions.
Driver: driver_profiles, driver_verifications, driver_status.
Device: driver_devices, tracking_sessions.
Geolocation: driver_latest_locations, driver_location_history.
Dispatch: dispatch_requests, driver_assignments.
Booking/Trip: bookings, trips, trip_state_transitions.
Pricing: pricing_rules, pricing_rule_versions, fare_quotes.
Payment: payment_intents, payment_transactions, refunds, reconciliation_records.
Audit: audit_events.

These are conceptual candidates, not approved physical schemas.

## Required constraints to design
- Unique active assignment per driver and booking where business rules require it.
- Idempotency key uniqueness within a defined scope.
- Device/session-scoped location sequence uniqueness or monotonic validation.
- Foreign keys and check constraints for lifecycle invariants.
- Explicit time partitioning and retention strategy for high-volume location history.

## Migration policy
Use versioned forward migrations. Prefer expand/contract for changes requiring rolling deployment. Never edit an already-applied migration in shared environments; add a corrective migration.
