# Procura API

Spring Boot REST API for the Procura procurement and inventory platform.

## Requirements

- Java 21
- Maven 3.9+
- Docker with Docker Compose

## Start PostgreSQL

From the repository root:

```bash
docker compose up -d postgres
```

The local database is available at `localhost:5432` with database/user/password `procura`. These credentials are for local development only.

## Run the API

From `apps/api`:

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

## Verify

- API status: `GET http://localhost:8080/api/v1/system/status`
- Liveness: `GET http://localhost:8080/actuator/health/liveness`
- Readiness: `GET http://localhost:8080/actuator/health/readiness`

## Run tests

```bash
mvn test
```

## Configuration

Database connection and server settings are read from environment variables. See [.env.example](.env.example). Do not commit real credentials.

Flyway is enabled for versioned database migrations in `src/main/resources/db/migration`. Hibernate schema generation is set to `validate`; migrations, not Hibernate, will own schema changes.
