# Family Finance System

Spring Boot 3.5 / Java 21 microservices platform, matching the "Final Swagger
Architecture" spec: independent Swagger per service, an aggregated Swagger
through the API Gateway, public Auth endpoints, and JWT-secured everything
else.

## Modules

| Module                   | Port | Swagger UI                                 |
|---------------------------|------|---------------------------------------------|
| eureka-server              | 8761 | — (no Swagger)                               |
| api-gateway                | 8080 | http://localhost:8080/swagger-ui.html (aggregated) |
| auth-service                | 8081 | http://localhost:8081/swagger-ui.html         |
| family-service               | 8082 | http://localhost:8082/swagger-ui.html         |
| transaction-service            | 8083 | http://localhost:8083/swagger-ui.html         |
| finance-service               | 8084 | http://localhost:8084/swagger-ui.html         |
| report-service                | 8085 | http://localhost:8085/swagger-ui.html         |

`family-finance-common` is a shared library (not a runnable service):
`ApiResponse<T>`, exception classes + `GlobalExceptionHandler`, the JWT
signing/validation util (`JwtUtil`), security constants, and shared Kafka
event DTOs.

## Prerequisites

- Java 21 (JDK)
- Maven 3.9+
- MySQL 8 running locally (or via Docker) with a `family_finance_db`
  database — services auto-create it (`createDatabaseIfNotExist=true`)
- Kafka (local or Docker) — used by `transaction-service` (producer) and
  `report-service` (consumer) for async dashboard updates
- Docker + Docker Compose (optional, for the containerized path)

## Running locally (no Docker)

1. Build everything from the repo root (this also installs
   `family-finance-common` into your local `.m2` so the other modules can
   resolve it):

   ```bash
   mvn clean install -DskipTests
   ```

2. Start MySQL and Kafka (or `docker compose up -d mysql zookeeper kafka`
   to just bring up the infra pieces).

3. Start each service **in this order** (each is a normal Spring Boot app —
   run via `mvn spring-boot:run` from that module's folder, or
   `java -jar target/<module>-1.0.0.jar`):

   ```bash
   cd eureka-server        && mvn spring-boot:run &
   cd auth-service          && mvn spring-boot:run &
   cd family-service          && mvn spring-boot:run &
   cd transaction-service       && mvn spring-boot:run &
   cd finance-service          && mvn spring-boot:run &
   cd report-service           && mvn spring-boot:run &
   cd api-gateway            && mvn spring-boot:run &
   ```

   Give Eureka ~10s head start before the others so they register cleanly,
   and start the gateway last so it can discover everyone via `lb://`.

4. Check registrations at http://localhost:8761

## Running with Docker Compose

```bash
mvn clean package -DskipTests      # build all jars first
docker compose up --build
```

This starts MySQL, Zookeeper, Kafka, Eureka, the Gateway, and all five
business services.

## Trying the JWT flow (matches the spec's "Swagger Authorization Flow")

1. Open http://localhost:8081/swagger-ui.html → `POST /api/auth/register`
   or `/api/auth/login`.
2. Copy the `token` from the response.
3. Open http://localhost:8080/swagger-ui.html (the aggregated gateway
   Swagger), click **Authorize**, paste `Bearer <token>`, click Authorize.
4. Any 🔒 endpoint (family/transaction/finance/report) now works directly
   from the aggregated UI.

## Security notes

- All services share one JWT secret (`jwt.secret` in each
  `application.yml`, defaulting to an env-overridable base64 value —
  **replace it** before any real deployment via the `JWT_SECRET` env var).
- Auth Service issues tokens; every other service (and the Gateway itself)
  validates them independently and stateless — no shared session store.
- The Gateway's `JwtAuthenticationFilter` is a first line of defense that
  rejects invalid/missing tokens before a request ever reaches a backend
  service; each backend service also validates independently via its own
  Spring Security filter chain, so direct calls that bypass the gateway
  (e.g. in local dev) are still protected.

## What's stubbed vs. production-ready

This scaffold implements the full architecture (routing, discovery, JWT
issuance/validation, Swagger aggregation, Kafka wiring, exception
handling) with working CRUD/business endpoints for each domain. Things
you'll likely want to extend before production: role-based `@PreAuthorize` checks per endpoint, request
validation on `X-User-*` headers at each service, Flyway/Liquibase
migrations instead of `ddl-auto: update`, and centralized config
(Spring Cloud Config) instead of per-service YAML.
