# System Architecture

## Context
The platform connects passengers, drivers, and operations through web/mobile clients and backend APIs.

## Containers
- Passenger Web: passenger-facing booking and trip experience.
- Admin Web: operational and configuration experience.
- Driver Mobile: React Native UI and business logic; native Android/iOS location integration.
- Platform API: modular monolith exposing REST and realtime interfaces.
- PostgreSQL/PostGIS: proposed transactional and durable spatial store.
- Redis: proposed latest-location and candidate-search index.
- Kafka: conditional durable event streaming.
- Routing adapters: self-hosted routing plus external provider fallback.

## Domain modules
Identity, Passenger, Driver, Device, Geolocation, Discovery, Dispatch, Booking, Trip, Pricing, Payment, Notification, Administration, Shared.

## Key data flows
1. Driver explicitly goes Online and grants required permissions.
2. Native platform integration collects location according to platform lifecycle rules.
3. Location records are persisted locally when offline and synchronized in batches.
4. Backend validates session, sequence, timestamps, and authorization.
5. Latest-location index is updated separately from durable history.
6. Discovery obtains candidates; routing estimates ETA for shortlisted candidates.
7. Dispatch performs atomic assignment using transactional authority, not Redis GEO alone.
8. Authorized realtime updates are delivered to relevant clients.

## Consistency and reliability
Use idempotency keys/event IDs, session-scoped sequence validation, transactional assignment, and an outbox for reliable event publication where needed. Do not claim exactly-once delivery; design idempotent processing and explicit retry semantics.

## Security boundaries
Driver location is sensitive data. Enforce driver ownership, trip-scoped passenger access, audited administrative access, least privilege, transport encryption, and retention/deletion policy.

## Deployment
Local development starts with Docker Compose where useful. Kubernetes is not a foundation prerequisite. Production topology is deferred until workload and operational requirements are established.
