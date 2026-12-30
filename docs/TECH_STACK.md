# Technology Baseline

## Accepted decisions
| Area | Technology |
|---|---|
| Driver application framework | React Native + TypeScript |
| Driver background location | Native Android and iOS integration |
| Platform shape | Hybrid |
| Initial backend architecture | Domain-oriented modular monolith |
| Routing approach | Hybrid self-hosted and external provider |

## Version research (2026-12-30)
| Area | Candidate / finding | Status |
|---|---|---|
| Backend language | Java 21 | Proposed |
| Spring Boot 3.x | 3.5.16 is the final OSS release in the 3.5 line | Major-version decision required |
| Spring Boot 4.x | 4.0.10 listed as stable | Alternative; requires explicit approval |
| Driver framework | React Native 0.89 | Current stable, active release |
| Node.js | 26.x | LTS; compatibility must be confirmed in CI |
| Passenger/Admin | React + TypeScript | Version not pinned |
| Backend build | Maven Wrapper | Proposed |
| Database | PostgreSQL + PostGIS | Proposed |
| Cache and geospatial candidate index | Redis | Proposed |
| Durable event streaming | Kafka, conditional on requirements | Proposed |
| Schema migration | Flyway | Proposed |
| API | HTTPS REST | Proposed |
| Realtime | WebSocket | Proposed |
| Local infrastructure | Docker Compose | Proposed |
| Metrics | Prometheus + Grafana | Proposed |
| Tracing | OpenTelemetry + Tempo | Proposed |
| Load testing | k6 | Proposed |

## Compatibility evidence
- Spring Boot 3.5.16 requires Java 17 or newer, supports through Java 25, and requires Spring Framework 6.2.19 or newer.
- Spring Boot 3.5.16 was announced as the final OSS release of the 3.5.x generation.
- Spring Boot documentation currently lists 4.0.10 as stable.
- React Native 0.89 is the latest stable active release as of this baseline date.
- React Native environment setup requires Node 22.11.0 or newer; Node 26 is currently LTS. Actual project build compatibility still needs CI verification.

## Version policy
Do not use floating latest tags for reproducible dependencies. Pin versions after compatibility, official documentation, security advisories, native toolchain requirements, and build verification. Do not upgrade major versions without explicit architecture review.

## Blocking decision
The original backend proposal specified Spring Boot 3.x. Since the final OSS release of the 3.5 line has already been published and Spring Boot 4.x is stable, backend bootstrap is held until the owner confirms whether to:
1. Keep Spring Boot 3.5.16 (with the OSS support limitation documented), or
2. Move to Spring Boot 4.0.10 (major-version change from the original proposal).

## Selection gates
Before adding a dependency, record its purpose, supported versions, license, security posture, transitive dependencies, operational cost, and test strategy. Avoid adding infrastructure components without a concrete use case.
