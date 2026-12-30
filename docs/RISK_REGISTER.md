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
