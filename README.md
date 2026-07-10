# Insurance Policy Administration API

[![CI](https://github.com/miguelpavajeau/insurance-policy-api/actions/workflows/ci.yml/badge.svg)](https://github.com/miguelpavajeau/insurance-policy-api/actions/workflows/ci.yml)

A backend REST API that models the **core insurance policy lifecycle** — quote, issue,
activate, lapse, cancel — built as a production-style Spring Boot service.

Author: **Miguel Pavajeau** · [LinkedIn](https://www.linkedin.com/in/miguel-pavajeau)

> Built on top of the open-source [spring-boot-boilerplate](https://github.com/Genc/spring-boot-boilerplate)
> (Apache 2.0) for the auth/security scaffolding, then adapted into an insurance-domain
> service: Flyway-managed schema, a full Policy domain (entity, DTOs, validation, paginated
> CRUD, lifecycle transitions) and integration tests.

## Tech stack

- **Java 21**, **Spring Boot 3.4**
- **Spring Data JPA / Hibernate** over **PostgreSQL**
- **Flyway** for versioned schema migrations (`ddl-auto: validate` — the entities are
  validated against the Flyway schema, never auto-generated)
- **Spring Security + JWT** authentication
- **Bean Validation**, centralized exception handling (400 / 404 / 409)
- **MapStruct** (entity ↔ DTO), **Lombok**
- **springdoc-openapi / Swagger UI**
- **JUnit 5 + Mockito** (unit) and **Testcontainers** (integration, real PostgreSQL)
- **Docker** / docker-compose, **GitHub Actions** CI

## Domain model

A `Policy` has a number, policyholder, product type (`TERM_LIFE`, `WHOLE_LIFE`,
`ENDOWMENT`, `UNIVERSAL_LIFE`), sum insured, premium, currency, effective/expiry dates,
and a lifecycle `status`:

```
QUOTED ─> ISSUED ─> ACTIVE ─┬─> LAPSED
                            └─> CANCELLED
```

New policies always start as `QUOTED`; status changes go through a dedicated endpoint.

## API

All `/api/**` endpoints require a Bearer JWT. Obtain one via `/register` then `/login`.

| Method | Path | Description |
|--------|------|-------------|
| POST | `/register` | Create a user |
| POST | `/login` | Get a JWT |
| POST | `/api/v1/policies` | Create a policy (starts QUOTED) |
| GET | `/api/v1/policies` | List policies (paginated; `?status=` filter) |
| GET | `/api/v1/policies/{id}` | Get one policy |
| PUT | `/api/v1/policies/{id}` | Update policy data |
| PATCH | `/api/v1/policies/{id}/status` | Transition lifecycle status |
| DELETE | `/api/v1/policies/{id}` | Delete a policy |

Interactive docs: **`http://localhost:8080/swagger-ui.html`**

## Run locally

```bash
# 1. Start PostgreSQL
docker compose up -d db

# 2. Build and run
mvn clean package
JWT_SECRET=change-me java -jar target/insurance-policy-api.jar
# app on http://localhost:8080  (Flyway applies the migrations on startup)
```

Configuration (DB connection, JWT secret, Swagger info) lives in
[`src/main/resources/application.yml`](src/main/resources/application.yml).
The JWT secret is read from the `JWT_SECRET` environment variable.

### Quick smoke test

```bash
# register + login
curl -s -X POST localhost:8080/register -H "Content-Type: application/json" \
  -d '{"name":"Miguel","email":"m@example.com","username":"miguel","password":"secret123"}'
TOKEN=$(curl -s -X POST localhost:8080/login -H "Content-Type: application/json" \
  -d '{"username":"miguel","password":"secret123"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')

# create a policy
curl -s -X POST localhost:8080/api/v1/policies -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"policyNumber":"POL-2026-0001","policyholderName":"Ana García","productType":"TERM_LIFE",
       "sumInsured":100000.00,"premium":1200.00,"currency":"MXN","effectiveDate":"2026-01-01"}'
```

## Tests

```bash
mvn test                                  # everything
mvn test -Dtest=PolicyServiceImplTest     # unit only (no Docker)
```

- **`PolicyServiceImplTest`** — unit tests of the business logic (Mockito, no database).
- **`PolicyApiIntegrationTest`** — full flow (register → login → CRUD) against a real
  PostgreSQL in **Testcontainers**. Requires a running Docker daemon; runs unchanged in CI.

## License

Apache License 2.0 (inherited from the upstream boilerplate).
