# Technology Baseline

## Accepted decisions
| Area | Technology |
|---|---|
| Backend language | Java 21 |
| Backend framework | Spring Boot 4.0.10 |
| Backend build | Maven |
| Driver application framework | React Native 0.89 + TypeScript |
| Driver background location | Native Android and iOS integration |
| Passenger/Admin | React 19.3 + TypeScript |
| Web build tool | Vite 8.4 |
| Platform shape | Hybrid |
| Initial backend architecture | Domain-oriented modular monolith |
| Routing approach | Hybrid self-hosted and external provider |

## Version research (2026-12-30)
- Spring Boot 4.0.10 requires Java 17 or newer, supports through Java 27, and requires Spring Framework 7.0.11 or newer. Java 21 is within the supported range.
- Spring Boot 4.0.10 supports Maven 3.6.3 or newer and Gradle 8.14+ / 9.x. This repository uses Maven.
- Spring Boot 4 uses `spring-boot-starter-webmvc` for Spring MVC applications. The backend scaffold uses this starter rather than assuming the old starter naming.
- Spring Boot 4.0.10 was released on November 20, 2026.
- React 19.3 is the latest stable release documented by the React team.
- Vite 8.4 is the current regular-patch release line.
- React Native 0.89.x is an active release line.
- React Native environment setup requires Node 22.11.0 or newer. Node 26.x is the selected LTS candidate; package manager and native build compatibility still require CI/device verification.

## Proposed supporting technologies
| Area | Candidate | Status |
|---|---|---|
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

## Version policy
Do not use floating latest tags for reproducible dependencies. Pin versions after compatibility, official documentation, security advisories, native toolchain requirements, and build verification. Do not upgrade major versions without explicit architecture review.

## Backend bootstrap baseline
- Parent POM: `org.springframework.boot:spring-boot-starter-parent:4.0.10`.
- Java compiler release: 21.
- MVC starter: `spring-boot-starter-webmvc`.
- Operations starter: `spring-boot-starter-actuator`.
- Test starter: `spring-boot-starter-test`.
- Maven minimum: 3.6.3; CI installs Maven from the runner package manager.
- The exact resolved transitive dependency tree and vulnerability posture remain to be verified by CI.

## Selection gates
Before adding a dependency, record its purpose, supported versions, license, security posture, transitive dependencies, operational cost, and test strategy. Avoid adding infrastructure components without a concrete use case.
