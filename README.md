# E-Commerce Microservices Platform (Bootstrap)

This branch (`week-00-bootstrap`) contains the initial Maven/Spring Boot skeleton for the e-commerce platform, aligned with:

- `docs/ecommerce-bootcamp-curriculum.md`
- `docs/ecommerce-srs.md`

## Structure

- `pom.xml` – Maven root, Spring Boot parent, `services/monolith` module.
- `services/monolith` – Baseline Spring Boot 3 application.

## Quickstart

From repository root:

```bash
mvn -B verify
mvn -pl services/monolith spring-boot:run
```

Ensure PostgreSQL is running locally on `localhost:5432` with database `ecommerce` and user `postgres`/`pass` (adjust `application.yml` as needed).
