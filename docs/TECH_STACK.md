# Technology Baseline

## Accepted decisions
| Area | Technology |
|---|---|
| Driver application framework | React Native + TypeScript |
| Driver background location | Native Android and iOS integration |
| Platform shape | Hybrid |
| Initial backend architecture | Domain-oriented modular monolith |
| Routing approach | Hybrid self-hosted and external provider |

## Proposed baseline (versions not pinned)
| Area | Candidate |
|---|---|
| Backend language | Java 21 |
| Backend framework | Spring Boot 3.x |
| Backend build | Maven Wrapper |
| Passenger/Admin | React + TypeScript |
| Database | PostgreSQL + PostGIS |
| Cache and geospatial candidate index | Redis |
| Durable event streaming | Kafka, conditional on requirements |
| Schema migration | Flyway |
| API | HTTPS REST |
| Realtime | WebSocket |
| Local infrastructure | Docker Compose |
| Metrics | Prometheus + Grafana |
| Tracing | OpenTelemetry + Tempo |
| Load testing | k6 |

## Version policy
No dependency version is declared as verified until repository implementation, official compatibility documentation, security advisories, and build tooling have been checked. Do not use floating latest tags for reproducible project dependencies. Do not upgrade major versions without review.

## Selection gates
Before adding a dependency, record its purpose, supported versions, license, security posture, transitive dependencies, operational cost, and test strategy. Avoid adding infrastructure components without a concrete use case.
