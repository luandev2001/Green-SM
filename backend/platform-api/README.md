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
- Use the committed Maven Wrapper (Maven 3.10.3 distribution).

Run from this directory:
```bash
./mvnw --batch-mode verify
./mvnw spring-boot:run
```

## Local PostgreSQL/PostGIS

From the repository root:
```bash
cp .env.example .env
# Replace POSTGRES_PASSWORD and DB_PASSWORD with the same strong local password.
docker compose --env-file .env -f infrastructure/docker/docker-compose.yml up -d
```

Export `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_MIGRATIONS_ENABLED=true` in the shell used to run the API. Flyway applies versioned SQL files from `src/main/resources/db/migration`.

The backend can start without a local database during foundation development. Flyway is disabled by default; enable it explicitly when the database is available.

## Persistence baseline
- Spring JDBC and HikariCP for explicit SQL and connection pooling.
- PostgreSQL JDBC driver at runtime.
- Spring Boot Flyway starter plus Flyway's PostgreSQL database module.
- PostGIS geography for meter-based spatial operations.
- Schema is managed by versioned SQL migrations; Hibernate schema generation is not used.

Smoke endpoint: `GET /api/v1/system/ping`

Health endpoint: `GET /actuator/health`

The initial PostgreSQL/PostGIS schema and datasource foundation are committed. JDBC repositories, authentication, and domain workflows remain in progress.
