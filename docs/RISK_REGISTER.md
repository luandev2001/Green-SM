# Risk Register

| ID | Risk | Severity | Mitigation |
|---|---|---|---|
| RISK-001 | OS suspends or terminates background location | High | Native integration, explicit degraded state, Android/iOS device testing |
| RISK-002 | Duplicate or out-of-order location events | High | Event IDs, session-scoped sequence validation, idempotent ingestion |
| RISK-003 | Offline location data loss | High | Persistent local queue, bounded retention, batch retry |
| RISK-004 | Unauthorized access to driver location | Critical | Trip-scoped authorization, audit, least privilege, retention controls |
| RISK-005 | Driver device/session spoofing or reuse | High | Device/session lifecycle and revocation |
| RISK-006 | React Native/native dependency incompatibility | High | Pin compatible versions and verify native builds in CI |
| RISK-007 | Dispatch race conditions | Critical | Transactional assignment, constraints, concurrency tests |
| RISK-008 | 1M connection objective is underspecified | High | Approve workload model and benchmark components independently |
| RISK-009 | External routing provider outage or quota exhaustion | Medium | Timeout, fallback, circuit breaking, quota monitoring |
| RISK-010 | Location history storage growth | High | Partitioning, retention, archival, and deletion policy |
| RISK-011 | Background tracking is interrupted by OS/device policy | High | Expose degraded status, keep native service visible, validate device matrix; never promise uninterrupted tracking |
| RISK-012 | Local location queue contains sensitive data | High | App-private SQLite, OS file protection, 15-minute retention, no logging of coordinates, server authorization and deletion policy |
| RISK-013 | Native module and Codegen API mismatch | High | Pin React Native 0.89.1, use generated spec as source of truth, run Codegen and platform builds |
| RISK-014 | Native samples are not uploaded or acknowledged | High | Keep upload separate from collection; acknowledge only after server durable commit and idempotent response |\n| RISK-015 | Initial database schema does not yet enforce all domain authorization rules | High | Keep driver IDs server-derived from authenticated identity; add identity FKs and transactional ingestion before enabling upload |\n| RISK-016 | Location history grows rapidly and contains sensitive data | Critical | Define retention, deletion, encryption, access audit, archival, and partitioning before production |\n| RISK-017 | Local PostGIS image tag or architecture differs across hosts | Medium | Pin and validate image/platform for each developer/CI architecture; verify container health and extension version |
