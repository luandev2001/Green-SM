# Session State

## Current milestone
Phase 02 — Project Foundation.

## Confirmed decisions
- Platform is Hybrid.
- Passenger and Admin clients are web applications.
- Driver application uses React Native with native Android/iOS background-location integration.
- ADR-007 and ADR-009 are accepted.
- Initial backend architecture is a domain-oriented modular monolith.
- Routing approach is hybrid.

## Repository baseline
- Repository: https://github.com/luandev2001/Green-SM
- Default branch: dev
- Repository was confirmed empty before this initialization.
- Documentation baseline and initial monorepo directory skeleton are committed on dev.

## Work completed
- Added root README and .gitignore.
- Added required project documentation: overview, requirements, system architecture, technology baseline, ADRs, database design, API specification, risk register, implementation plan, task tracker, test strategy, performance plan, and session state.
- Recorded ADR-001 through ADR-009, including accepted ADR-009 for React Native with native background-location integration.
- Created placeholder directories for Passenger Web, Admin Web, Driver Mobile, backend, and infrastructure.
- Inspected the GitHub repository tree and fetched ADR-009 and requirements back from GitHub.

## Version findings as of 2026-12-30
- React Native 0.89 is the current stable active release.
- Node.js 26.x is LTS; React Native setup documentation states Node 22.11.0 or newer.
- Spring Boot 3.5.16 supports Java 21 but is the final OSS release of the 3.5.x line.
- Spring Boot 4.0.10 is listed as stable.
- Backend bootstrap is blocked on explicit approval to retain Spring Boot 3.5.16 or move to Spring Boot 4.0.10.

## Verification evidence
- GitHub file creation operations returned commit SHAs.
- Repository root and docs directory were fetched back from GitHub.
- ADR-009 and requirements content were fetched back and inspected.
- No local checkout, dependency installation, application build, lint, unit test, integration test, or mobile device test has been run.
- Executable applications are NOT VERIFIED and have not yet been scaffolded.

## Risks and open work
- Pin compatible Java, Spring Boot, Node, React, React Native, Android Gradle Plugin, Gradle, Kotlin, Xcode, and iOS deployment versions.
- Verify React Native 0.89 native build and native location integration on Android and iOS.
- Define location privacy, retention, and authorization policies.
- Define measurable capacity workload for the 1M concurrent connection objective.
- Run builds/tests in a local or CI environment; GitHub file writes do not execute builds.

## Exact next task
Obtain owner decision on Spring Boot major version. Then bootstrap backend and frontend applications in small changes, pinning compatible versions and adding CI build verification. Continue with native location integration only after the React Native baseline builds on both target platforms.
