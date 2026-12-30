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

## Work completed in this session
- Added root README.
- Recorded ADR-001 through ADR-009.
- Added technology baseline and version policy.
- Added implementation roadmap.
- Added task tracker.
- Added session handoff.
- Added root .gitignore and .editorconfig.
- Created placeholder directories for Passenger Web, Admin Web, Driver Mobile, backend, and infrastructure.

## Verification
- GitHub file creation/commit operations are the evidence for this documentation change.
- GitHub repository contents were inspected and the monorepo skeleton files were committed.
- No local checkout, dependency installation, application build, lint, unit test, integration test, or device test has been run.
- Application implementation is not yet verified.

## Risks and open work
- Pin compatible Java, Spring Boot, Node, React, React Native, Android Gradle Plugin, Gradle, Kotlin, Xcode, and iOS deployment versions.
- Decide workspace/package manager strategy after reviewing official compatibility and current toolchain constraints.
- Implement and test native background location separately on Android and iOS.
- Define location privacy, retention, and authorization policies.
- Define measurable capacity workload for the 1M concurrent connection objective.

## Exact next task
Continue TASK-016: establish reproducible workspace/build configuration after validating compatible toolchain versions. Then implement TASK-018 backend bootstrap and TASK-019/TASK-020 frontend foundations in small reviewable changes. Update this file with actual commands and results after execution.
