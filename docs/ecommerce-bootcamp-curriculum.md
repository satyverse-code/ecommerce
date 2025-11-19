# Production-Grade E-Commerce Microservices Bootcamp (Java / Spring Boot 3)

A 12-week, hands-on curriculum where a mid-level Java engineer designs, builds, deploys, secures, observes, and maintains a production-style E-Commerce microservices system using Spring Boot 3, Kafka, PostgreSQL, MongoDB, Docker, Kubernetes, and modern DevOps practices.

**Recommended schedule:** Duration: **12 weeks**, 3–5 hours/week.  
(Optional: extend to 16 weeks by stretching labs, adding refactors, deeper perf/load tests.)

---

## Project Skeleton (Git Layout & Conventions)

**Repo name:** `ecommerce-microservices-platform`

**Top-level layout:**

- **`/docs`**  
  Architecture decisions, diagrams, API contracts, runbooks, curriculum.
- **`/infra`**  
  Kubernetes manifests, Helm charts, docker-compose, db init scripts.
- **`/gateway`**  
  Spring Cloud Gateway service (edge/API gateway).
- **`/auth-service`**  
  Keycloak realm config exports, minimal Spring Boot client (if needed).
- **`/services`**  
  - **`/product-service`** (Spring Boot, PostgreSQL + MongoDB)  
  - **`/order-service`** (Spring Boot, PostgreSQL, Kafka consumer/producer)  
  - **`/payment-service`** (Spring Boot, Kafka, saga orchestrator/participant)  
  - **`/inventory-service`** (Spring Boot, PostgreSQL, Kafka)
- **`/common-libs`**  
  Shared DTOs, error handling, tracing, test utilities.
- **`/ci`**  
  GitHub Actions / GitLab CI templates, scripts.
- **`/observability`**  
  Prometheus, Grafana, Loki, Tempo/Zipkin configs & dashboards.
- **`/postman`**  
  Postman/Insomnia collection for APIs and end-to-end flows.

**Branch strategy:**

- **`main`**: stable, production-ready, tagged releases only.
- **`develop`**: integration branch for features.
- **`feature/*`**: short-lived feature branches (e.g., `feature/product-crud`).
- **`hotfix/*`**: urgent fixes from `main`.
- Use PRs from `feature/*` → `develop`, then release PRs `develop` → `main`.

---

## Milestone Map

- **Milestone 1 (Weeks 01–03):**
  - Monolith baseline, domain design, basic Product & Order APIs, local DB.
- **Milestone 2 (Weeks 04–06):**
  - Service decomposition, Kafka messaging, saga basics, CI/CD pipeline.
- **Milestone 3 (Weeks 07–09):**
  - Containerization, K8s deployment, API gateway, basic observability.
- **Milestone 4 (Weeks 10–12):**
  - Security hardening, resilience patterns, performance & scaling, runbooks.

---

## Weekly Plan (12 Weeks)

### Week 01 – Domain, Monolith Baseline & Repo Setup

**Learning Objectives**

- Understand core e-commerce domains: product, order, inventory, payment.
- Initialize a Spring Boot 3 monolith as a starting point.
- Set up Git repo, branching, and basic CI build.
- Create initial PostgreSQL schema for products and orders.

**Hands-on Lab**

- **Repo & project setup**
  - Create repo: `ecommerce-microservices-platform`.
  - Initialize Spring Boot app (e.g., using Spring Initializr) under `/services/monolith`:
    - Dependencies: `spring-web`, `spring-data-jpa`, `postgresql`, `spring-boot-actuator`, `lombok`.
  - Configure PostgreSQL via Docker:
    ```bash
    docker run --name ecommerce-postgres -e POSTGRES_PASSWORD=pass -e POSTGRES_DB=ecommerce -p 5432:5432 -d postgres:16
    ```

- **Basic domain model & REST endpoints**
  - Implement `Product` and `Order` JPA entities and repositories.
  - Create simple CRUD controllers:
    ```java
    @RestController
    @RequestMapping("/api/products")
    public class ProductController {

        private final ProductRepository repo;

        public ProductController(ProductRepository repo) {
            this.repo = repo;
        }

        @PostMapping
        public Product create(@RequestBody Product product) {
            return repo.save(product);
        }

        @GetMapping
        public List<Product> findAll() {
            return repo.findAll();
        }
    }
    ```

- **DB migrations with Flyway**
  - Add Flyway and create `src/main/resources/db/migration/V1__init.sql` with product & order tables.

- **CI pipeline skeleton**
  - Add minimal GitHub Actions workflow in `/ci/github-actions/build.yml` that runs `mvn -B verify`.

**Deliverables (commit to git)**

- `services/monolith/pom.xml` (or `build.gradle`).
- Domain entities, repositories, and controllers for Products and Orders.
- `db/migration/V1__init.sql`.
- Docker command documented in `docs/local-dev-setup.md`.
- Initial CI workflow file.

**Acceptance Criteria / Tests**

- `mvn verify` passes locally and in CI.
- `curl http://localhost:8080/api/products` returns empty list.
- POST new product and see it persisted in PostgreSQL.

**Real-world Notes / Production Considerations**

- Start monolith-first to reduce complexity; migrate to microservices later.
- Use migrations (Flyway/Liquibase) from day one to avoid drift.
- Keep CI fast (<5 minutes) to encourage frequent commits.

---

### Week 02 – Modularization, Hexagonal Structure & Basic Testing

**Learning Objectives**

- Introduce a modular/hexagonal architecture inside the monolith.
- Separate API, service, and persistence layers clearly.
- Create basic unit and integration tests.
- Document high-level architecture.

**Hands-on Lab**

- **Refactor into packages/modules**
  - Use package structure:
    - `com.ecommerce.product.api`
    - `com.ecommerce.product.domain`
    - `com.ecommerce.product.persistence`
  - Extract service layer:
    ```java
    @Service
    public class ProductService {
        private final ProductRepository repo;
        public ProductService(ProductRepository repo) { this.repo = repo; }
        public Product create(Product product) {
            // simple validation
            if (product.getPrice().signum() < 0) throw new IllegalArgumentException("price must be >= 0");
            return repo.save(product);
        }
    }
    ```

- **Add tests**
  - Unit tests for `ProductService` using JUnit 5 and Mockito.
  - Simple Spring Boot integration test hitting the REST endpoint with `@SpringBootTest` + `TestRestTemplate`.

- **Architecture documentation**
  - Add `docs/architecture-overview.md` with context + container diagrams (text descriptions ok).

**Deliverables**

- Service layer classes and refactored controllers.
- `src/test/java/...` unit and integration tests.
- `docs/architecture-overview.md`.

**Acceptance Criteria / Tests**

- Test coverage for product service layer ≥ 60% (measured by JaCoCo or similar).
- All tests pass in CI.
- No direct controller → repository calls (must go through service layer).

**Real-world Notes**

- Hexagonal patterns make microservice extraction easier.
- Testing at service and controller level pays off when introducing messaging and saga patterns later.

---

### Week 03 – From Monolith to Microservices Design

**Learning Objectives**

- Design microservice boundaries for Product, Order, Inventory, Payment.
- Plan data ownership and communication patterns.
- Introduce simple API contracts (OpenAPI/Swagger).
- Prepare the repo for splitting into services.

**Hands-on Lab**

- **Service decomposition design**
  - For each domain, define its microservice and owned data.
  - Create simple `.md` contracts:
    - `docs/contracts/product-api.md`
    - `docs/contracts/order-api.md`

- **Generate OpenAPI**
  - Add Springdoc OpenAPI to monolith.
  - Expose `/v3/api-docs` and `/swagger-ui.html`.

- **Create service modules**
  - Create new Spring Boot projects under `/services/product-service` and `/services/order-service`.
  - Copy relevant domain code from monolith (do not delete monolith yet).

**Deliverables**

- Service contracts in `docs/contracts/*`.
- New `product-service` and `order-service` Spring Boot apps.
- OpenAPI docs enabled.

**Acceptance Criteria / Tests**

- `mvn verify` passes for each service module.
- Swagger UI works locally for monolith.
- Product/Order service compile and start.

**Real-world Notes**

- Clearly define ownership of data; avoid shared DBs between services where possible.
- OpenAPI contracts act as living documentation and contract-test source later.

---

### Week 04 – Databases, Migrations, and Multi-DB (PostgreSQL + MongoDB)

**Learning Objectives**

- Design PostgreSQL schemas for products and orders.
- Introduce MongoDB for product metadata / search.
- Use Flyway/Liquibase for SQL migrations.
- Plan for backups and recovery.

**Hands-on Lab**

- **PostgreSQL schema**
  - Define normalized tables for `product`, `order`, `order_item` in Flyway migrations for `product-service` and `order-service`.

- **MongoDB for product metadata**
  - Run MongoDB via Docker:
    ```bash
    docker run -d --name ecommerce-mongo -p 27017:27017 mongo:7
    ```
  - Add Spring Data MongoDB to `product-service`.
  - Create `ProductDocument` for metadata/search.

- **Backups**
  - Document basic backup commands in `docs/db-backup-restore.md`:
    ```bash
    pg_dump -h localhost -U postgres ecommerce > backup.sql
    mongodump --host localhost --port 27017 --out ./mongo-backup
    ```

**Deliverables**

- Flyway migrations for `product-service` and `order-service`.
- Spring Data MongoDB document and repository.
- DB backup/restore docs.

**Acceptance Criteria / Tests**

- Services start with migrations applied automatically.
- Able to create product in PostgreSQL and metadata in Mongo.
- Backup/restore commands tested locally at least once.

**Real-world Notes**

- Always version DB changes. Never change schema manually in prod.
- Consider PIT (point-in-time) backups and RPO/RTO targets in real systems.

---

### Week 05 – Messaging with Kafka & Spring Cloud Stream

**Learning Objectives**

- Understand Kafka topics, partitions, and consumer groups.
- Use Spring Cloud Stream or Spring Kafka for producer/consumer.
- Design event-driven interactions between Order, Payment, Inventory.
- Discuss schema evolution strategies.

**Hands-on Lab**

- **Kafka setup**
  - Run Kafka locally (single broker, for dev). Example using Docker Compose (document under `/infra/docker-compose-kafka.yml`).

- **Define topics**
  - `orders.created`, `payments.completed`, `inventory.reserved`.

- **Sample producer (OrderService)**
  ```java
  @Service
  public class OrderEventPublisher {
      private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
      public void publish(OrderCreatedEvent event) {
          kafkaTemplate.send("orders.created", event.orderId(), event);
      }
  }
  ```

- **Sample consumer (InventoryService)**
  ```java
  @KafkaListener(topics = "orders.created", groupId = "inventory-service")
  public void handleOrderCreated(OrderCreatedEvent event) {
      // reserve stock, publish inventory.reserved
  }
  ```

- **Schema evolution**
  - Document event schemas in `docs/events/*.md`.
  - Discuss versioning and backwards compatibility.

**Deliverables**

- Kafka producer in `order-service`, consumers in `inventory-service` and `payment-service`.
- Event model classes (e.g., `OrderCreatedEvent`).
- Kafka docker-compose file.
- Event documentation files.

**Acceptance Criteria / Tests**

- Creating an order produces a message to `orders.created` (visible with `kafka-console-consumer`).
- Inventory service logs received events.

**Real-world Notes**

- Use compact, versioned event schemas (e.g., JSON with version, Avro in real-world).
- Avoid tight coupling: events should be business-focused, not CRUD dumps.

---

### Week 06 – Saga Pattern & Distributed Transactions

**Learning Objectives**

- Understand limitations of distributed transactions in microservices.
- Implement a saga for order creation (order → payment → inventory → confirmation).
- Handle compensation and failure scenarios.
- Introduce eventual consistency concepts.

**Hands-on Lab**

- **Saga design**
  - Document saga steps in `docs/sagas/order-creation.md`.

- **Saga orchestrator (in `order-service` or dedicated `orchestrator-service`)**
  - Listen to `payments.completed` and `inventory.reserved` events.
  - Update order status accordingly.

- **Compensation logic**
  - On payment failure, publish `orders.cancelled`.
  - Inventory service compensates reserved stock.

- **Testing saga**
  - Use integration tests, maybe Testcontainers for Kafka and DBs.

**Deliverables**

- Saga orchestration code.
- Compensation handlers in `inventory-service` and `payment-service`.
- Saga documentation.

**Acceptance Criteria / Tests**

- Happy path: order → payment success → inventory reserved → order confirmed.
- Failure path: payment failure → inventory release → order cancelled.
- Verified using automated tests and manual logs.

**Real-world Notes**

- Sagas can be choreographed (pure events) or orchestrated; trade-offs on coupling and visibility.
- Strong observability is critical for debugging saga flows.

---

### Week 07 – Containerization with Docker & Local Orchestration

**Learning Objectives**

- Containerize all services with Docker.
- Use docker-compose for local multi-service environment.
- Optimize Dockerfiles for small images and fast builds.

**Hands-on Lab**

- **Dockerfile for a Spring Boot service** (example `product-service/Dockerfile`):
  ```dockerfile
  FROM eclipse-temurin:21-jre AS runtime
  WORKDIR /app
  COPY target/product-service.jar app.jar
  ENTRYPOINT ["java","-jar","/app/app.jar"]
  ```

- **Build & run**
  ```bash
  mvn -pl services/product-service -am clean package
  docker build -t ecommerce/product-service:dev services/product-service
  docker run -p 8081:8080 ecommerce/product-service:dev
  ```

- **docker-compose**
  - Add `/infra/docker-compose-local.yml` to run: Postgres, Mongo, Kafka, product-service, order-service, payment-service, inventory-service.

**Deliverables**

- Dockerfiles for each service.
- Local docker-compose for dev environment.

**Acceptance Criteria / Tests**

- `docker-compose -f infra/docker-compose-local.yml up` brings up all services.
- Endpoints accessible via localhost, basic order flow works.

**Real-world Notes**

- Prefer multi-stage builds in real projects to reduce image size.
- Tag images with app version and git SHA in CI.

---

### Week 08 – Kubernetes, API Gateway & Service Discovery

**Learning Objectives**

- Deploy services to Kubernetes (minikube or kind).
- Configure Spring Cloud Gateway as API gateway.
- Use Spring Cloud LoadBalancer / K8s for service discovery.

**Hands-on Lab**

- **K8s manifests**
  - Example deployment snippet (`infra/k8s/product-service-deployment.yaml`):
    ```yaml
    apiVersion: apps/v1
    kind: Deployment
    metadata:
      name: product-service
    spec:
      replicas: 2
      selector:
        matchLabels:
          app: product-service
      template:
        metadata:
          labels:
            app: product-service
        spec:
          containers:
            - name: product-service
              image: ecommerce/product-service:dev
              ports:
                - containerPort: 8080
    ```

- **Service + Ingress**
  - Create `Service` and `Ingress`/IngressRoute for product-service.

- **Spring Cloud Gateway**
  - Configure routes in `gateway/src/main/resources/application.yml`:
    ```yaml
    spring:
      cloud:
        gateway:
          routes:
            - id: product-route
              uri: http://product-service:8080
              predicates:
                - Path=/api/products/**
    ```

**Deliverables**

- K8s manifests for all core services.
- Spring Cloud Gateway service and config.

**Acceptance Criteria / Tests**

- `kubectl apply -f infra/k8s` deploys services successfully.
- Access product API through gateway ingress.

**Real-world Notes**

- Use Helm to templatize manifests and manage per-environment values.
- K8s services + DNS provide simple service discovery.

---

### Week 09 – Observability: Metrics, Logs, Traces

**Learning Objectives**

- Instrument services with Micrometer metrics.
- Aggregate metrics with Prometheus and visualize in Grafana.
- Centralize logs with Loki.
- Add distributed tracing with Zipkin or OpenTelemetry.

**Hands-on Lab**

- **Actuator & Micrometer**
  - Enable `spring-boot-starter-actuator` and Prometheus endpoint.
  - Configure Prometheus scrape config for services.

- **Grafana dashboard**
  - Create a dashboard with panels for:
    - HTTP request rate & latency.
    - Error rate per service.
    - Kafka consumer lag (if exposed).

- **Tracing**
  - Add Spring Cloud Sleuth / OpenTelemetry instrumentation.
  - Propagate trace IDs through HTTP and Kafka.

**Deliverables**

- Observability stack manifests under `/observability`.
- Basic Grafana dashboard JSON or configuration notes.
- Tracing config in services.

**Acceptance Criteria / Tests**

- `/actuator/prometheus` exposes metrics.
- Grafana shows dashboards with real traffic.
- Traces show end-to-end order flow across services.

**Real-world Notes**

- Observe SLOs: latency, availability, error budgets.
- Logging at INFO/DEBUG must be controlled; avoid PII in logs.

---

### Week 10 – Security: Keycloak, OAuth2, JWT, Secrets

**Learning Objectives**

- Integrate Keycloak as identity provider.
- Implement OAuth2 flows: Auth Code + PKCE, Client Credentials, Refresh Tokens.
- Use JWT validation in Spring Boot 3 resource servers.
- Manage secrets via K8s Secrets or Vault.

**Hands-on Lab**

- **Keycloak setup**
  - Run Keycloak via Docker.
  - Create realm `ecommerce`, clients `web-frontend`, `api-gateway`.

- **Spring Security in gateway**
  ```java
  @Configuration
  @EnableWebFluxSecurity
  public class SecurityConfig {
      @Bean
      SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
          http
            .authorizeExchange(ex -> ex
                .pathMatchers("/actuator/**").permitAll()
                .anyExchange().authenticated())
            .oauth2ResourceServer(ServerHttpSecurity.OAuth2ResourceServerSpec::jwt);
          return http.build();
      }
  }
  ```

- **Secrets management**
  - Store DB passwords and JWT secrets in K8s Secrets.
  - Reference them in deployments via env vars.

- **Flows to cover**
  - Auth Code + PKCE: for SPA or web app.
  - Client Credentials: for internal service-to-service.
  - Refresh tokens: to maintain user sessions securely.

**Deliverables**

- Keycloak realm export file under `/auth-service/keycloak-realm-export.json`.
- Security configuration in gateway and services.
- K8s Secret manifests (without real values in git).

**Acceptance Criteria / Tests**

- Calling APIs without JWT returns 401.
- Valid JWT from Keycloak grants access.
- Service-to-service calls with client credentials work.

**Real-world Notes**

- Never commit real secrets to git; use placeholders.
- Rotate keys regularly; plan incident process if keys leak.

---

### Week 11 – Resilience, Performance, Caching & Rate Limiting

**Learning Objectives**

- Apply Resilience4j patterns: circuit breaker, retry, timeout, bulkhead.
- Introduce Redis for caching.
- Implement simple rate limiting in API gateway.
- Perform basic load testing.

**Hands-on Lab**

- **Resilience4j**
  - Wrap `order-service` calls to `payment-service` with circuit breaker & retry.
  - Configure via `application.yml`.

- **Caching with Redis**
  - Run Redis via Docker.
  - Cache product catalog reads in `product-service`.

- **Rate limiting**
  - Use Spring Cloud Gateway rate limiter (Redis-based) for selected routes.

- **Load testing**
  - Install `k6` and create a simple test script `tests/k6/order-flow.js`.
  - Run:
    ```bash
    k6 run tests/k6/order-flow.js
    ```

**Deliverables**

- Resilience4j configs and annotations.
- Redis integration and caching annotations.
- k6 or JMeter test script.

**Acceptance Criteria / Tests**

- Circuit breaker opens after configured failures.
- Cache hits reduce DB queries (visible in metrics/logs).
- Rate limiting returns 429 for abusive traffic in tests.
- Load test report captured in `docs/performance-report.md`.

**Real-world Notes**

- Tune timeouts and retries per dependency; avoid retry storms.
- Caching strategy must consider consistency and invalidation.

---

### Week 12 – Operations, Runbooks, Maintenance & Capstone

**Learning Objectives**

- Create runbooks for common incidents and operational tasks.
- Define monitoring alerts and SLOs.
- Implement rollback strategies (K8s + CI/CD).
- Execute final capstone: deploy full system and demonstrate end-to-end flow.

**Hands-on Lab**

- **Runbooks**
  - `docs/runbooks/incident-response.md` (steps for outages, high latency, Kafka lag).
  - `docs/runbooks/deployment-rollback.md` (helm rollback, K8s rollout undo).

- **Alerts**
  - Define Prometheus alert rules (e.g., high error rate, high latency, low Kafka consumer lag, high CPU/memory).

- **Capstone deployment**
  - Deploy full stack to local or remote K8s cluster using Helm:
    ```bash
    helm install ecommerce ./infra/helm/ecommerce
    ```
  - Perform end-to-end purchase flow via Postman collection and capture traces/metrics/logs.

**Deliverables**

- Runbooks and alert rules in repo.
- Final Helm chart (if used) or K8s manifests.
- Postman collection demonstrating purchase flow.
- Final README with architecture summary and how-to-run.

**Acceptance Criteria / Tests**

- Instructor can follow README + runbooks to bring system up on a fresh cluster.
- End-to-end purchase flow works with valid JWT and shows in Grafana & tracing.
- Rollback strategy tested at least once (e.g., bad deployment then helm rollback).

**Real-world Notes**

- Operations documentation is as important as code.
- Practice failure injection (chaos) in safe environments.

---

## CI/CD Pipeline Outline (GitHub Actions Example)

**Goals**

- Build, test, and lint on every PR.
- Build Docker images and push to registry on merge to `develop`/`main`.
- Deploy to K8s (dev/stage) on `develop` and to prod on `main` with approvals.

**Sample GitHub Actions workflow** (`.github/workflows/ci-cd.yml`):

```yaml
name: CI-CD

on:
  push:
    branches: ["develop", "main"]
  pull_request:
    branches: ["develop"]

jobs:
  build-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Set up JDK
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "21"
      - name: Build & test
        run: mvn -B verify

  docker-build-push:
    needs: build-test
    if: github.ref == 'refs/heads/develop' || github.ref == 'refs/heads/main'
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - name: Login to registry
        run: echo "${{ secrets.REGISTRY_TOKEN }}" | docker login -u user --password-stdin registry.example.com
      - name: Build images
        run: |
          mvn -pl services/product-service -am -DskipTests package
          docker build -t registry.example.com/ecommerce/product-service:${{ github.sha }} services/product-service
      - name: Push images
        run: |
          docker push registry.example.com/ecommerce/product-service:${{ github.sha }}

  deploy-dev:
    needs: docker-build-push
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/develop'
    steps:
      - uses: actions/checkout@v4
      - name: Set up kubectl
        uses: azure/setup-kubectl@v4
      - name: Deploy to dev
        run: |
          kubectl apply -f infra/k8s
```

(Extend with separate jobs for staging & prod, approval gates, Helm upgrade commands.)

---

## Kubernetes + Helm Notes (Sample Snippets)

**Helm chart structure** (under `/infra/helm/ecommerce`):

- `Chart.yaml`  
- `values.yaml`  
- `templates/deployment-product.yaml`  
- `templates/service-product.yaml`  
- `templates/ingress-gateway.yaml`

**Template snippet (deployment-product.yaml):**

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: {{ include "ecommerce.productServiceName" . }}
spec:
  replicas: {{ .Values.productService.replicas }}
  selector:
    matchLabels:
      app: {{ include "ecommerce.productServiceName" . }}
  template:
    metadata:
      labels:
        app: {{ include "ecommerce.productServiceName" . }}
    spec:
      containers:
        - name: product-service
          image: {{ .Values.productService.image }}
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: {{ .Values.springProfile }}
```

---

## Observability Dashboard & Alerting Checklist

**Grafana dashboard outline**

- **Panel 1:** HTTP request rate (per service, per endpoint).
- **Panel 2:** p95/p99 latency.
- **Panel 3:** Error rate (5xx, 4xx) per service.
- **Panel 4:** JVM metrics (heap usage, GC count, threads).
- **Panel 5:** Kafka consumer lag.
- **Panel 6:** Redis cache hit/miss ratio.
- **Panel 7:** Custom business metric: orders per minute, failed payments.

**Alerting checklist (Prometheus rules)**

- **High error rate**: `rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > THRESHOLD`.
- **High latency**: `histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m])) > X`.
- **Unhealthy instances**: `up{job="product-service"} < 1`.
- **High Kafka lag**: `kafka_consumergroup_lag > Y`.
- **Resource saturation**: CPU > 80%, memory > 80% for sustained periods.

**Runbook references**

- For each alert, link to a troubleshooting section in `docs/runbooks/incident-response.md`.

---

## Security Summary (Keycloak, OAuth2, JWT, Secrets)

- **Keycloak configuration overview**
  - Realm: `ecommerce`.
  - Clients: `web-frontend` (public, PKCE), `api-gateway` (confidential), internal `service-*` clients (client credentials).
  - Roles: `ROLE_USER`, `ROLE_ADMIN`.

- **OAuth2 flows**
  - Authorization Code + PKCE for browser/mobile clients.
  - Client Credentials for server-to-server calls (gateway → service, service → service).
  - Refresh tokens for long-lived user sessions.

- **JWT usage**
  - Gateway validates JWT, then forwards `Authorization` header downstream.
  - Services configured as resource servers (`spring-boot-starter-oauth2-resource-server`).
  - Use Keycloak JWKS endpoint for key rotation.

- **Secrets management**
  - Use K8s Secrets or Vault for DB passwords, client secrets, JWT signing keys.
  - Never log tokens or secrets.

- **API gateway security**
  - Enforce TLS (terminated at ingress/gateway).
  - Centralize authz rules: rate limiting, role-based access.

---

## Final Capstone Checklist & Grading Rubric

**Capstone goal:** Deploy full system to a K8s cluster and demonstrate an end-to-end purchase flow with metrics, logs, and traces.

**Checklist**

- **Architecture & Code**
  - Product, Order, Inventory, Payment services running as separate pods.
  - API gateway in front of services.
  - Keycloak integrated; JWT required for protected APIs.
  - Kafka messaging in place with saga for order creation.
  - PostgreSQL & MongoDB configured with migrations.

- **Ops & Observability**
  - Prometheus scraping metrics; Grafana dashboard available.
  - Centralized logging (Loki or equivalent).
  - Distributed tracing working for order flow.

- **Resilience & Performance**
  - Resilience4j configured for key inter-service calls.
  - Redis caching in product-service.
  - Rate limiting at gateway.
  - Completed load test with summary in `docs/performance-report.md`.

- **Runbooks & Maintenance**
  - Runbooks for incidents, deployments, rollbacks, and DB issues.
  - Backup procedures documented and tested once.

**Grading rubric (example)**

- **A (Excellent)**: All checklist items completed, clean code, high test coverage (>80% critical services), reproducible deployments, clear documentation, and working observability & security.
- **B (Good)**: Core services and flows work, tests >60%, basic observability and security in place, minor gaps in docs.
- **C (Pass)**: Services deploy and basic order flow works, but missing some resilience/observability features or documentation.
- **Below C**: System not deployable end-to-end or critical security/consistency issues.

---

## PR Review Checklist & Code Quality Requirements

**Code quality**

- **Static analysis**: Enable Checkstyle/SpotBugs/PMD; no new high-severity issues.
- **Test coverage**: Unit + integration tests for all new features; coverage goals per module (e.g., ≥70% for service layer).
- **Contract tests**: Where feasible, use Spring Cloud Contract or similar for API and event contracts.

**PR checklist (for each change)**

- **Design**
  - Service boundaries respected; no cross-service DB access.
  - Public APIs documented (OpenAPI updated, docs updated where needed).

- **Code**
  - Clean, readable, and idiomatic Spring Boot 3 code.
  - No hard-coded secrets or environment-specific values.
  - Log messages meaningful, no PII.

- **Tests**
  - New/changed logic covered by tests.
  - Tests pass locally.

- **Ops**
  - Dockerfile, Helm/K8s manifests updated if needed.
  - Observability (metrics/logs/traces) updated if adding critical paths.

- **Docs**
  - README or relevant docs updated.

---

## Suggested Readings & Reference Repos

- **Books / Guides**
  - "Microservices Patterns" by Chris Richardson (saga, CQRS, event sourcing basics).
  - "Kubernetes in Action" (for K8s fundamentals).
  - Spring official docs for Spring Boot 3, Spring Cloud, Spring Security, Spring Kafka.

- **Online docs**
  - Spring Boot Reference Guide.
  - Spring Cloud Gateway, Spring Cloud LoadBalancer, Resilience4j.
  - Micrometer, Prometheus, Grafana docs.
  - Keycloak server and adapter docs.

- **Sample open-source refs**
  - Look at public e-commerce microservices samples (e.g., Spring Petclinic microservices, eShopOnContainers for architectural patterns even if .NET).

This curriculum is ready to run as a 12-week bootcamp plan. An instructor can adapt depth and pacing per cohort and extend specific weeks (Kafka, K8s, security, observability) to reach a 16-week schedule if desired.
