# Technology Baseline

## Accepted decisions
| Area | Technology |
|---|---|
| Backend language | Java 21 |
| Backend framework | Spring Boot 4.0.10 |
| Backend build | Maven (Maven Wrapper remains open) |
| Passenger/Admin | React 19.3.1 + TypeScript 7.1.2 |
| Web bundler | Vite 8.4.5 + @vitejs/plugin-react 6.3.1 |
| Driver application | React Native 0.89.1 + React 19.3.0 |
| Driver language | TypeScript 6.0.3 |
| Driver background location | Native Android and iOS integration |
| Node.js | 26.x in CI; app engines require >=22.11.0 |
| Platform shape | Hybrid |
| Initial backend architecture | Domain-oriented modular monolith |
| Routing approach | Hybrid self-hosted and external provider |

## Version compatibility evidence (2026-12-30)
- Spring Boot 4.0.10 requires Java 17 or newer, supports through Java 27, and requires Spring Framework 7.0.11 or newer. Java 21 is within the supported range.
- Spring Boot 4.0.10 supports Maven 3.6.3 or newer and Gradle 8.14+ / 9.x.
- Spring Boot 4 MVC starter is `spring-boot-starter-webmvc`; this is used by the backend scaffold.
- Spring Boot 4.0.10 was released on November 20, 2026.
- React stable documentation lists 19.3. Vite's official React + TypeScript template pins React 19.3.1, Vite 8.4.5, @vitejs/plugin-react 6.3.1, and TypeScript 7.1.2.
- React Native's official 0.89-stable template pins React Native 0.89.1 and React 19.3.0.
- React Native requires Node 22.11.0 or newer. CI uses Node 26.15.0 at the time of the first run.

## Backend bootstrap dependencies
- Parent POM: `org.springframework.boot:spring-boot-starter-parent:4.0.10`.
- Java compiler release: 21.
- MVC: `spring-boot-starter-webmvc`.
- Operations: `spring-boot-starter-actuator`.
- Tests: `spring-boot-starter-test`.
- Maven minimum: 3.6.3. Current CI installs Maven on the runner; Maven Wrapper generation remains a follow-up.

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

## Reproducible dependency policy
Direct web and mobile dependencies are pinned to exact versions. GitHub Actions workflows generate npm lockfiles on successful push builds and commit them in a separate least-privilege job. Confirm the lockfiles are present on the branch before treating installs as reproducible.

## Selection gates
Before adding a dependency, record its purpose, supported versions, license, security posture, transitive dependencies, operational cost, and test strategy. Avoid adding infrastructure components without a concrete use case.
