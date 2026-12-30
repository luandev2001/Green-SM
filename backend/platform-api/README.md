# Platform API

Spring Boot modular monolith entry point.

## Initial module boundaries
- identity
- passenger
- driver
- device
- geolocation
- discovery
- dispatch
- booking
- trip
- pricing
- payment
- notification
- administration
- shared
- system

Modules begin as packages in one deployable application. Keep dependencies directed toward domain/application abstractions; avoid cross-module access to internal persistence models. Introduce module-level architecture tests as the boundaries become implemented.

## Local development
Requirements:
- JDK 21
- Apache Maven 3.6.3 or newer

Run:
```bash
mvn -f backend/platform-api/pom.xml verify
mvn -f backend/platform-api/pom.xml spring-boot:run
```

Smoke endpoint: `GET /api/v1/system/ping`

Health endpoint: `GET /actuator/health`

No persistence, authentication, or domain workflow is implemented yet.
