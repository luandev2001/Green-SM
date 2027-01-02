# Technology Baseline

## Accepted decisions
| Area | Technology |
|---|---|
| Backend language | Java 21 |
| Backend framework | Spring Boot 4.0.10 |
| Backend build | Apache Maven 3.10.3 via Maven Wrapper 3.4.0 |\n| Persistence | Spring JDBC + PostgreSQL JDBC Driver |\n| Database migrations | Spring Boot Flyway starter + Flyway PostgreSQL module |\n| Database | PostgreSQL 18 + PostGIS 3.7 |
| Passenger/Admin | React 19.3.1 + TypeScript 7.1.2 |
| Web bundler | Vite 8.4.5 + @vitejs/plugin-react 6.3.1 |
| Driver application | React Native 0.89.1 + React 19.3.0 |
| Driver language | TypeScript 6.0.3 |
| Driver background location | Native Android and iOS integration (foundation implemented; device verification pending) |
| Node.js | 26.15.0 |
| npm | 11.21.3 |
| Android build baseline | Gradle 9.4.1, Android SDK 36, Build Tools 36.0.0, NDK 28.2.13676358, Kotlin 2.3.21 |
| iOS build baseline | Xcode project + CocoaPods |
| Platform shape | Hybrid |
| Initial backend architecture | Domain-oriented modular monolith |\n| Identity Provider | Keycloak 26.8.4 (local development baseline) |\n| Identity protocol | OpenID Connect 1.0 / OAuth 2.0 Authorization Code + PKCE S256 |\n| External identity provider | Google via Keycloak Identity Brokering |\n| Backend API security | Spring Boot OAuth2 Resource Server / JWT issuer + audience validation |
| Routing approach | Hybrid self-hosted and external provider |

## Version compatibility evidence (2026-12-30)
- Spring Boot 4.0.10 requires Java 17 or newer, supports through Java 27, and requires Spring Framework 7.0.11 or newer. Java 21 is within the supported range.
- Spring Boot 4.0.10 supports Maven 3.6.3 or newer and Gradle 8.14+ / 9.x.
- Spring Boot 4 MVC starter is spring-boot-starter-webmvc; this is used by the backend scaffold.
- Spring Boot 4.0.10 was released on November 20, 2026.
- React stable documentation lists 19.3. Vite's official React + TypeScript template pins React 19.3.1, Vite 8.4.5, @vitejs/plugin-react 6.3.1, and TypeScript 7.1.2.
- React Native's official 0.89-stable template pins React Native 0.89.1 and React 19.3.0.
- React Native requires Node 22.11.0 or newer. Repository Node is pinned to 26.15.0 in .nvmrc; CI verifies npm 11.21.3.
- Apache Maven 3.10.3 is used through Maven Wrapper 3.4.0 with SHA-256 and SHA-512 distribution checksums.
- Android SDK 37 was not available in the stable SDK repository during CI setup; the generated template was adjusted to stable Android SDK 36 / Build Tools 36.0.0.
- Spring Boot 4 documentation recommends spring-boot-starter-flyway and the database-specific org.flywaydb:flyway-database-postgresql module for PostgreSQL; versions are inherited from Spring Boot 4.0.10 dependency management. Spring JDBC and PostgreSQL JDBC are also added.\n- Spring Boot 4.0 OAuth2 Resource Server support is provided by spring-boot-starter-oauth2-resource-server; JWT support validates issuer and can validate configured audiences.\n- Keycloak 26.8.4 is the current official Docker getting-started baseline checked for this implementation. Keycloak supports PostgreSQL 18; the local Compose service uses a separate PostgreSQL 18 database. Backend CI run 53256618046 verified the Spring Security code. Identity Infrastructure CI run 53256756325 passed actual Keycloak startup, realm import, OIDC discovery, and OIDC client assertions.\n- Google is configured as a Keycloak Identity Provider. Google credentials are not committed; the Google OAuth client must allow the Keycloak broker callback URI.
- The PostGIS Docker project lists PostgreSQL 18 + PostGIS 3.7 as its recommended baseline for new deployments. PostgreSQL 19 is available but is not the conservative initial choice. PostgreSQL 18 uses /var/lib/postgresql as its volume path, not the older /var/lib/postgresql/data path.
- PostGIS image compatibility and architecture must be rechecked for each developer host and CI runner before Compose is finalized.

## Backend bootstrap dependencies
- Parent POM: org.springframework.boot:spring-boot-starter-parent:4.0.10.
- Java compiler release: 21.
- MVC: spring-boot-starter-webmvc.
- Operations: spring-boot-starter-actuator.
- Tests: spring-boot-starter-test.
- Maven Wrapper scripts and checksum-pinned Maven 3.10.3 distribution are committed under backend/platform-api.
- Wrapper generation, wrapper-based verify, and checksum lockdown passed in GitHub Actions.

## Identity and access implementation\n- Backend: spring-boot-starter-oauth2-resource-server and spring-security-test, managed through Spring Boot 4.0.10.\n- Keycloak: quay.io/keycloak/keycloak:26.8.4 for local development; realm import defines three public PKCE clients and one API audience client.\n- Keycloak persistence: postgres:18-alpine on a dedicated named volume.\n- Realm: green-sm; roles: PASSENGER, DRIVER, ADMIN; API audience: greensm-platform-api.\n- Production hosting, TLS, secrets management, HA, and real provider login remain deployment/operational tasks.\n\n## Proposed supporting technologies
| Area | Candidate | Status |
|---|---|---|
| Database | PostgreSQL 18 + PostGIS 3.7 | Proposed in ADR-012 |
| Persistence | Spring JDBC | Proposed in ADR-012 |
| Schema migration | Spring Boot Flyway starter + PostgreSQL Flyway module | Proposed in ADR-012 |
| Database container | postgis/postgis:18-3.7.0 | Proposed; volume path and host architecture require validation |
| Cache and geospatial candidate index | Redis | Proposed |
| Durable event streaming | Kafka, conditional on requirements | Proposed |
| API | HTTPS REST | Proposed |
| Realtime | WebSocket | Proposed |
| Local infrastructure | Docker Compose | Proposed |
| Metrics | Prometheus + Grafana | Proposed |
| Tracing | OpenTelemetry + Tempo | Proposed |
| Load testing | k6 | Proposed |

## Reproducible dependency policy
- Root package-lock.json and apps/driver-mobile/package-lock.json are committed.
- Web and Driver Mobile CI use npm ci, not dependency re-resolution.
- Direct dependencies are pinned to exact versions.
- Changes to package manifests must include the corresponding updated lockfile.
- Backend builds use the committed Maven Wrapper rather than a runner-installed Maven.

## Selection gates
Before adding a dependency, record its purpose, supported versions, license, security posture, transitive dependencies, operational cost, and test strategy. Avoid adding infrastructure components without a concrete use case.
