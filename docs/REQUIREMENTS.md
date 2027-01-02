# Requirements Baseline

Requirement IDs are stable. Targets marked proposed are not approved SLAs.

## Functional requirements
| ID | Requirement | Priority |
|---|---|---|
| REQ-001 | Passenger registration and authentication | P0 |
| REQ-002 | Driver registration and verification | P0 |
| REQ-003 | Driver online/offline availability | P0 |
| REQ-004 | Driver GPS ingestion | P0 |
| REQ-005 | Nearby driver discovery | P0 |
| REQ-006 | Distance and ETA estimation | P0 |
| REQ-007 | Driver ranking and matching | P0 |
| REQ-008 | Atomic driver assignment | P0 |
| REQ-009 | Authorized realtime trip location | P0 |
| REQ-010 | Booking and cancellation | P0 |
| REQ-011 | Trip lifecycle management | P0 |
| REQ-012 | Fare estimation | P0 |
| REQ-013 | Dynamic pricing | P0 |
| REQ-014 | Weather-aware pricing | P1 |
| REQ-015 | Payment processing | P0 |
| REQ-016 | Refund and reconciliation | P1 |
| REQ-017 | Admin management | P1 |
| REQ-018 | Pricing rule management | P0 |
| REQ-019 | Notifications | P1 |
| REQ-020 | Audit and operational monitoring | P0 |
| REQ-021 | Permission-aware background GPS collection | P0 |
| REQ-022 | Device location permission management | P0 |
| REQ-023 | Offline location buffering | P0 |
| REQ-024 | Batch location synchronization | P0 |
| REQ-025 | Location sequence validation | P0 |
| REQ-026 | Device and tracking-session management | P0 |
| REQ-027 | Driver tracking heartbeat | P0 |
| REQ-028 | Location privacy and retention controls | P0 |\n| REQ-029 | Centralized account management and federated authentication through OIDC, including Google identity brokering | P0 |

## Non-functional requirements
| ID | Requirement | Proposed target / note |
|---|---|---|
| NFR-001 | Concurrent connection capacity | 1,000,000 concurrent connections; workload profile TBD |
| NFR-002 | Nearby search latency | p95 <= 200 ms; measurement boundary TBD |
| NFR-003 | Booking API latency | p95 <= 500 ms; workload TBD |
| NFR-004 | Location delivery latency | p95 <= 500 ms; workload TBD |
| NFR-005 | Dispatch latency | p95 <= 500 ms; workload TBD |
| NFR-006 | Availability | 99.95%; not an approved SLA |
| NFR-007 | Location freshness | <= 5 seconds under defined network/OS conditions |
| NFR-008 | Reconnect recovery | Proposed <= 5 seconds after network restoration when OS permits execution |
| NFR-009 | Offline buffering | Proposed 15-minute durable local buffer |
| NFR-010 | Financial integrity | No duplicate financial capture |
| NFR-011 | Assignment integrity | No duplicate active driver assignment |
| NFR-012 | Security and privacy | Authentication, authorization, encryption, audit, and retention controls |

## Identity and access constraints\nIdentity and account lifecycle are delegated to a central OIDC Identity Provider. Passenger Web, Admin Web, and Driver Mobile use separate public clients with Authorization Code + PKCE. The backend validates access-token signature, issuer, audience, and timestamps, then enforces allowlisted platform roles. External identity is keyed by issuer and subject; email is not a unique identity key. Google is integrated through the central identity broker rather than directly by each client.\n\n## Location lifecycle constraints
Location collection starts only after explicit driver Online action and required permission grants. Android and iOS background execution is subject to OS policy, device settings, battery optimization, suspension, and termination. The platform must expose degraded tracking state rather than promise uninterrupted tracking.

## Open requirement work
Define workload mix, geographic distribution, device mix, update intervals, connection duration, reconnect behavior, peak-to-average ratio, and measurement boundaries before approving performance targets.
