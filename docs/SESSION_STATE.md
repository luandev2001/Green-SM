# Session State

## Current milestone
Phase 02 — Project Foundation.

## Confirmed decisions
- Hybrid platform: Passenger Web, Admin Web, React Native Driver App with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Backend: Java 21 + Spring Boot 4.0.10 + Maven, accepted in ADR-010.
- Initial backend architecture: domain-oriented modular monolith.
- Routing approach: hybrid self-hosted and external provider.

## Repository
- https://github.com/luandev2001/Green-SM
- Default branch: dev.

## Work committed
- Root README and .gitignore.
- Required project documentation: overview, requirements, system architecture, technology baseline, ADRs, database design, API specification, risk register, implementation plan, task tracker, test strategy, performance plan, and session state.
- ADR-009 for React Native with native background-location integration.
- ADR-010 for Spring Boot 4.0.10 / Java 21 / Maven.
- Backend scaffold under backend/platform-api:
  - Maven POM using Spring Boot 4.0.10.
  - PlatformApiApplication entry point.
  - GET /api/v1/system/ping.
  - Actuator health/readiness/liveness configuration.
  - Spring Boot context-load smoke test.
  - Backend README.
- GitHub Actions backend CI workflow.

## Version research
- Spring Boot 4.0.10 supports Java 17 through Java 27 and requires Spring Framework 7.0.11 or newer.
- Maven 3.6.3 or newer is supported.
- Spring Boot 4 MVC starter is spring-boot-starter-webmvc.
- React 19.3 is the latest stable React release documented.
- Vite 8.4 is the current regular-patch release line.
- React Native 0.89.x is active.
- React Native requires Node 22.11.0 or newer; Node 26.x is the LTS candidate.

## Verification
- GitHub source/documentation file writes returned commit SHAs.
- Backend files have been committed, but no local checkout or CI workflow result has been observed.
- Maven dependency resolution, compilation, tests, application startup, HTTP smoke test, and actuator probes are NOT VERIFIED.
- No Android/iOS native build or device test has run.

## Open risks and work
- Confirm actual CI workflow execution and resolve any build/test failures.
- Add Maven Wrapper after generating the complete wrapper files and verifying the wrapper.
- Bootstrap Passenger and Admin web clients using pinned React/Vite toolchain.
- Bootstrap React Native app from the official 0.89 template and verify native toolchains.
- Define native GPS lifecycle, permissions, offline storage, batch sync, and privacy retention.
- Add PostgreSQL/PostGIS migrations and local infrastructure only when schema and dependency versions are selected.
- Add authentication before any non-health business API is exposed.
- Define measurable workload profile for the 1M concurrent connection objective.

## Exact next task
Inspect the backend CI workflow result. Then scaffold Passenger Web and Admin Web with shared pinned React/TypeScript/Vite tooling, add lockfile and CI build checks, and bootstrap Driver Mobile from the official React Native 0.89 template.
