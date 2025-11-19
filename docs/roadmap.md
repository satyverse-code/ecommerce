# Roadmap

This program runs week-by-week on dedicated branches (`week-01`, `week-02`, …) that merge to `main` via PR. Each week describes What you’ll do, Why it matters, How to implement, Behind the scenes (internals), Outcomes, Scenario questions, and Deliverables.

## Week 01: Foundations & Baseline Skeleton
- **What**
  - Compare monolith vs SOA vs microservices.
  - Review 15-factor (cloud-native) methodology.
  - Initialize repo, branching strategy, and documentation.
  - Scaffold baseline services: `config-server`, `eureka-server`, `api-gateway`, `product-service`.
- **Why**
  - Establish common vocabulary and architectural trade-offs.
  - Ensure repeatable structure for subsequent weeks.
  - Provide a running skeleton to validate tooling and ports.
- **How**
  - Create Gradle Spring Boot apps with minimal dependencies.
  - Expose `/actuator/health` and a sample `/api/products/health` endpoint.
  - Prepare a placeholder `docker-compose.yml` (added in Week 02 in depth).
- **Behind the scenes**
  - Spring Boot auto-configures web servers (Tomcat/Netty), binds `application.yml`.
  - Actuator exposes health/info; useful for readiness/liveness later in K8s.
- **Outcomes**
  - You can start the services and hit health endpoints directly and via the gateway.
  - You understand branching and PR flow in this repo.
- **Scenario questions**
  - If we needed only a CRUD app for a small team, would microservices be overkill? Why?
  - Which 15-factor items affect startup scripts vs runtime only?
  - What risks exist if multiple services share the same database schema?
- **Deliverables**
  - Four runnable services with health endpoints and documentation pages.

## Week 02: Configuration Management (Spring Cloud Config)
- **What**
  - Centralize configuration via Spring Cloud Config (native file system first).
  - Externalize per-service configs and environment-specific profiles.
  - Dockerize `config-server` minimally.
- **Why**
  - Decouple deployable artifacts from environment settings.
  - Enable secure and consistent config changes without rebuilding images.
- **How**
  - Enable `@EnableConfigServer` and point to `classpath:/configs` or a Git repo.
  - Add `spring.config.import=optional:configserver:` to clients.
  - Demonstrate profile overrides (dev, test, prod) and refresh scope.
- **Behind the scenes**
  - On startup, clients resolve a composite property source from Config Server.
  - `/actuator/refresh` or Spring Cloud Bus can broadcast refresh events.
- **Outcomes**
  - You can change a property in the config repo and see it live in clients.
- **Scenario questions**
  - What happens if Config Server is down during client startup? After startup?
  - How do you handle secrets (Vault/KMS) vs non-secret configs?
  - How to prevent config drift across environments?
- **Deliverables**
  - Running Config Server + clients consuming centralized configuration.

## Week 03: Service Discovery & Registration (Eureka)
- **What**
  - Run a Eureka registry and register gateway + domain services.
  - Route via logical service IDs instead of hard-coded host/port.
- **Why**
  - Enable dynamic scaling and resilience to instance churn.
- **How**
  - Add `spring-cloud-starter-netflix-eureka-client` to services.
  - Point clients at `defaultZone: http://eureka:8761/eureka/` (local: localhost).
  - Use Gateway Discovery Locator to proxy requests by service ID.
- **Behind the scenes**
  - Eureka clients send heartbeats; registry evicts stale instances.
  - Gateway uses a reactive load balancer to pick instances.
- **Outcomes**
  - You can stop/start `product-service` and observe dynamic routing through gateway.
- **Scenario questions**
  - What side effects arise from long heartbeat intervals?
  - Why might DNS-based discovery be preferable in Kubernetes?
  - How to handle version skew across multiple service instances?
- **Deliverables**
  - Eureka dashboard with registered services; gateway routing by service ID.

## Week 04: API Gateway & Cross-Cutting Concerns
- **What**
  - Implement gateway filters for logging, correlation IDs, basic rate limiting placeholder.
  - Centralized error handling and fallback responses for upstream outages.
- **Why**
  - Provide consistent entrypoint behavior and observability.
  - Reduce duplication of cross-cutting concerns in every service.
- **How**
  - Use Spring Cloud Gateway GlobalFilters and Route filters.
  - Correlation IDs via `X-Correlation-Id` propagation.
  - Map error responses; add simple rate-limit filter (token-bucket concept).
- **Behind the scenes**
  - Reactive Netty stack enables non-blocking filters.
  - Filters execute in chains; order determines precedence.
- **Outcomes**
  - Requests are traceable end-to-end; gateway errors are consistent.
- **Scenario questions**
  - When is rate limiting better at the gateway vs per-service?
  - How to avoid double-logging or log amplification?
  - What if a client omits `X-Correlation-Id`—who sets it?
- **Deliverables**
  - Configured gateway with logging, correlation, and error handling.

## Week 05: Domain Services I (Product, Inventory, Order)
- **What**
  - Implement basic domain models and CRUD endpoints.
  - Generate OpenAPI/Swagger docs.
- **Why**
  - Establish initial business capabilities and contracts.
  - Provide API-first development and documentation.
- **How**
  - JPA or in-memory repository to start; DTOs and validation.
  - Springdoc OpenAPI (`springdoc-openapi-starter-webmvc-ui`).
- **Behind the scenes**
  - Controller advice standardizes validation and error responses.
  - OpenAPI auto-scans controllers and schemas.
- **Outcomes**
  - Usable APIs with docs at `/swagger-ui.html` or `/swagger-ui`.
- **Scenario questions**
  - How to split entity vs API DTOs to avoid leaking internals?
  - When to use a shared library vs API contracts only?
  - How to design idempotent POST/PUT for orders?
- **Deliverables**
  - Product/Inventory/Order MVP APIs and Swagger UI.

## Week 06: Resilience4j
- **What**
  - Add circuit breaker, retry, timeout, bulkhead to inter-service calls.
  - Fault injection demo with slow/failing endpoints.
- **Why**
  - Prevent cascading failures and improve user-perceived reliability.
- **How**
  - Annotate calls with `@CircuitBreaker`, `@Retry`, `@TimeLimiter`, `@Bulkhead`.
  - Configure thresholds and fallback methods.
- **Behind the scenes**
  - Decorators wrap calls; metrics exported via Micrometer.
- **Outcomes**
  - Services degrade gracefully under stress/failure.
- **Scenario questions**
  - How to tune retries to avoid retry storms?
  - When to choose semaphore vs thread-pool bulkhead?
  - How to combine timeouts across nested calls to avoid head-of-line blocking?
- **Deliverables**
  - Resilience policies with dashboards showing breaker states.

## Week 07: Observability (Metrics, Logs, Traces)
- **What**
  - Integrate Prometheus (metrics), Loki/Promtail (logs), Tempo (traces), Grafana (dashboards).
- **Why**
  - Enable data-driven operations and faster incident response.
- **How**
  - Micrometer Prometheus registry; logback JSON layout; OpenTelemetry tracing.
  - Docker Compose to run Prometheus, Loki, Promtail, Tempo, Grafana locally.
- **Behind the scenes**
  - Exemplars link traces to metrics; labels enable dimensional analysis.
- **Outcomes**
  - You can correlate a slow request from trace to logs to metrics.
- **Scenario questions**
  - How to avoid high-cardinality labels in Prometheus?
  - Sampling strategies for traces: head vs tail sampling trade-offs?
  - How to propagate trace context through async messaging?
- **Deliverables**
  - Working dashboards and queries for SLI/SLO examples.

## Week 08: Security (OAuth2/OIDC)
- **What**
  - Secure APIs with an IdP (Keycloak/Okta). Validate JWT at the gateway and services.
- **Why**
  - Enforce authentication/authorization consistently across microservices.
- **How**
  - Configure resource servers with `spring-boot-starter-oauth2-resource-server`.
  - Gateway token relay; scopes/roles mapping for RBAC.
- **Behind the scenes**
  - JWT validation via JWKs; cache key sets; handle token expiry/refresh.
- **Outcomes**
  - Protected endpoints and role-based access in domain services.
- **Scenario questions**
  - How to handle service-to-service auth (client credentials) vs user flows?
  - Should the gateway do coarse-grained auth and services fine-grained checks?
  - How to rotate signing keys with minimal downtime?
- **Deliverables**
  - End-to-end authenticated requests through the gateway.

## Week 09: Messaging & Event-Driven Architecture
- **What**
  - Integrate RabbitMQ or Kafka; build event-driven flows with Spring Cloud Stream/Functions.
  - Introduce outbox pattern for reliable event publication.
- **Why**
  - Decouple services, improve scalability and resilience.
- **How**
  - Bindings with `spring.cloud.stream.bindings` and functional style consumers/suppliers.
  - Transactional outbox using DB table + relay.
- **Behind the scenes**
  - At-least-once delivery, consumer groups, offset management.
- **Outcomes**
  - Orders emit domain events; other services react asynchronously.
- **Scenario questions**
  - How to maintain ordering guarantees per key in Kafka?
  - How do you prevent duplicate processing (idempotency keys)?
  - When to choose CQRS and materialized views?
- **Deliverables**
  - Working event flow with local broker via Docker Compose.

## Week 10: Docker & Compose
- **What**
  - Containerize all services; define a local dev stack.
- **Why**
  - Consistent runtime across machines; simplified onboarding.
- **How**
  - Multi-stage Dockerfiles; shared network; healthchecks.
  - Compose services: config, eureka, gateway, domain services, brokers, observability.
- **Behind the scenes**
  - Image layers caching; JVM container awareness (memory limits).
- **Outcomes**
  - `docker compose up` brings up the full local environment.
- **Scenario questions**
  - How to slim images (distroless, JLink, layered jars)?
  - How to manage environment-specific compose overrides?
  - What limits exist on `depends_on` and health ordering?
- **Deliverables**
  - Buildable images and a working `docker-compose.yml` for local.

## Week 11: Kubernetes Intro
- **What**
  - Create base manifests: Deployments, Services, ConfigMaps, Secrets, Ingress.
- **Why**
  - Orchestrate containers with scaling, rollout, and self-healing.
- **How**
  - K8s manifests per service; readiness/liveness probes; resource requests/limits.
  - Run locally with kind or minikube.
- **Behind the scenes**
  - Service discovery via cluster DNS; kube-proxy; Ingress controller.
- **Outcomes**
  - Full system deploys to a local cluster with routing.
- **Scenario questions**
  - How to configure pod disruption budgets and HPA?
  - How to externalize secrets safely (sealed-secrets/ExternalSecrets)?
  - Blue/green vs canary strategies on K8s?
- **Deliverables**
  - Working manifests and scripts to deploy locally.

## Week 12: Helm & GKE
- **What**
  - Package services into Helm charts; optional deployment to GKE.
- **Why**
  - Reusable, templatized deployments with environment-specific values.
- **How**
  - Chart per service and an umbrella chart; values overlays per env.
  - GitOps-friendly structure (optional) and CI-ready charts.
- **Behind the scenes**
  - Helm templates render into plain manifests; releases tracked in secrets/ConfigMaps.
- **Outcomes**
  - Parameterized deployments; optional cloud rollout on GKE.
- **Scenario questions**
  - How to manage secrets and values across environments in Helm?
  - When to use Kustomize vs Helm?
  - How to structure charts for shared libraries/components?
- **Deliverables**
  - Helm charts, umbrella chart, and optional GKE deployment guide.


## Advanced Topics: Senior/Staff (10–12+ years)
- **Scope**
  - Cross-cutting concerns at org/platform scale, architectural governance, multi-region reliability, and cost-aware performance.

- **Architecture & Governance at Scale**
  - What: Define reference architectures, guardrails, paved roads, and ADRs; drive cohesive service boundaries and API governance.
  - Why: Reduce tech sprawl and operational drag; improve interoperability and change velocity.
  - How: RFC/ADR process, architecture review boards, scorecards, golden paths, API linting/contract testing in CI.
  - Outcomes: Fewer one-off patterns; measurable improvement in lead time and MTTR.
  - Scenario questions: When do you enforce platform constraints vs allow exceptions? How do you sunset legacy patterns?

- **Multi-Region, DR, and Consistency**
  - What: Active-active/active-passive, RPO/RTO targets, traffic steering, data replication, and consistency trade-offs.
  - Why: Meet high availability and disaster recovery requirements without overpaying.
  - How: DNS/GSLB, cell-based architectures, partitioning by geography/tenant, leader/follower and multi-leader DB topologies.
  - Behind the scenes: Consistency models (strong, bounded-staleness, eventual), clock skew and idempotency.
  - Deliverables: Runbooks for regional failover, chaos game day plan, data divergence reconciliation procedures.

- **Event-Driven Architecture at Scale**
  - What: Choreography vs orchestration, sagas, outbox/CDC, exactly-once semantics illusions.
  - Why: Decouple services while preserving business invariants.
  - How: Kafka partitioning strategy, consumer lag SLOs, compaction, stream processing (ksql/Flink), schema evolution with Schema Registry.
  - Scenario questions: Where to enforce idempotency? How to preserve per-key order with high throughput?

- **Performance Engineering, Capacity, and FinOps**
  - What: Systematic performance testing, cost optimization, and capacity planning.
  - Why: Control spend while improving user-perceived latency and throughput.
  - How: Load models, realistic datasets, coordinated omission avoidance, GC/JIT tuning, flamegraphs, eBPF. Cost dashboards and unit economics per feature.
  - Deliverables: Performance budget per service, cost per request dashboard, tuning playbooks.

- **Security, Privacy, and Supply Chain**
  - What: Zero trust, mTLS/mesh policies, secrets lifecycle, SBOM/SLSA, data minimization, regulatory alignment (GDPR/PCI/HIPAA).
  - How: OPA/Gatekeeper policies, Sigstore/COSIGN signing, vulnerability management SLAs, DLP, tokenization.
  - Outcomes: Auditable controls, reduced mean-time-to-remediate across the estate.
  - Scenario questions: How to balance developer velocity with mandatory controls? Key rotation at scale?

- **Platform Engineering & Internal Developer Platform (IDP)**
  - What: Productize the platform: self-serve templates, environments, observability, and guardrails.
  - How: Backstage/Port, template catalog, golden repos, multi-tenant cluster strategies, workload identity and policy-as-code.
  - Outcomes: Shorter onboarding time, fewer bespoke pipelines, consistent infra baselines.

- **Observability, SRE, and Reliability Math**
  - What: SLI/SLO with error budgets, alerting as code, trace-based testing, exemplars, and blackbox probing.
  - How: Tail sampling, RED/USE methods, synthetic traffic, chaos experiments integrated into CI/CD.
  - Deliverables: SLOs per critical user journey, error budget policies tied to release cadence.

- **Data Platforms, Search, and Analytics**
  - What: Lakehouse patterns, feature stores for ML, change data capture, search relevance tuning, and multi-model storage choices.
  - How: Delta/Iceberg/Hudi trade-offs, columnar formats, schema evolution, indexing strategies, hot/warm/cold tiering.
  - Scenario questions: When to denormalize vs materialize? Governance for PII across data mesh domains?

- **API Strategy and Interop**
  - What: REST maturity, GraphQL federation, gRPC for internal calls, API versioning and deprecation.
  - How: Consumer-driven contracts, API gateways vs service meshes, pagination/caching, ETags, conditional requests.
  - Outcomes: Stable contracts with predictable lifecycle and rollout plans.

- **Delivery, Change Management, and Risk**
  - What: Progressive delivery, automated change risk scoring, feature flags at scale, dark launches.
  - How: Canary analysis (Kayenta), error budget gating in pipelines, blast radius controls, rollback vs roll-forward.
  - Deliverables: Change policy integrating SLOs, playbooks for incident command and comms.

- **Distributed Systems Fundamentals Refresh**
  - What: Time and clocks, leases and fencing, backpressure and queue dynamics, CRDTs, consensus trade-offs.
  - How: Expose failure modes with fault injection; prove safety/liveness constraints with property-based tests.
  - Scenario questions: How to prevent duplicate execution across retries and failovers? When to accept eventual consistency?

- **Suggested Artifacts**
  - ADR repository with templates and examples.
  - Organization-wide API guidelines and linter rules.
  - Reliability handbook with SLOs and incident templates.
  - Cost/perf dashboards and monthly review rituals.
