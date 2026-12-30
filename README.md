# Green SM Platform

A hybrid ride-hailing platform foundation.

## Platform
- Passenger: React web application.
- Admin: React web application.
- Driver: React Native application with native Android and iOS background-location integration.
- Backend: Java 21 and Spring Boot 3.x, initially organized as a modular monolith.

## Repository layout
```text
apps/
  passenger-web/
  admin-web/
  driver-mobile/
backend/
  platform-api/
infrastructure/
  docker/
  database/
  observability/
  scripts/
docs/
```

The application and infrastructure directories currently contain placeholders only. They are not executable projects yet.

## Project documentation
See docs/ for architecture decisions, technology baseline, implementation plan, task tracking, and session handoff.

## Status
The repository baseline is being established. Technology versions and executable application scaffolds must be pinned and verified in their respective implementation tasks. No build or test result is claimed by this documentation-only initialization.

## Engineering principles
- Repository first; reuse before build.
- Architecture and requirements before implementation.
- Traceability from requirement to design, implementation, test, and evidence.
- Security, privacy, observability, testability, and operational readiness are baseline concerns.
- Mark work DONE only after acceptance criteria and verification evidence exist.
