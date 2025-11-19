# Roadmap (Simplified)

This is a short, plain-language version of the roadmap. It lists the key topics for each week.

## Week 01: Foundations
- Monolith vs services.
- Set up repo, branches, docs.
- Create base services: config, discovery, gateway, product.

## Week 02: Config Management
- Keep app settings outside code.
- Use a central config server.
- Support dev/test/prod profiles.

## Week 03: Service Discovery
- Register services.
- Route by service name, not fixed ports.

## Week 04: API Gateway
- Add request logs and trace IDs.
- Basic rate limits and error handling at the edge.

## Week 05: Domain Services I
- Build Product, Inventory, Order basics.
- Add validation and API docs (OpenAPI).

## Week 06: Resilience
- Circuit breaker, retries, timeouts, bulkheads.
- Graceful fallbacks when calls fail.

## Week 07: Observability
- Metrics, logs, traces.
- Local dashboards to see system health.

## Week 08: Security
- Protect APIs with tokens (OAuth2/OIDC).
- Roles and permissions.

## Week 09: Messaging
- Use a broker (Kafka/RabbitMQ).
- Publish events and consume them.

## Week 10: Docker & Compose
- Containerize services.
- One command to run the full stack locally.

## Week 11: Kubernetes Intro
- Basic deploy files.
- Health checks and resource limits.

## Week 12: Helm & Optional Cloud
- Package deploy files into charts.
- Prepare for CI/CD and cloud rollout.

---

## Advanced Topics (Senior/Staff)
- Architecture at Scale: Shared patterns, clear APIs, and simple rules that teams can follow.
- Multi-Region & DR: Plan for region outages, fast failover, and acceptable data delay.
- Events at Scale: Choose when to choreograph vs orchestrate; keep messages ordered and idempotent.
- Performance & Cost: Load tests, fix slow calls, track cost per request.
- Security & Supply Chain: mTLS, secret handling, signed builds, quick patching.
- Platform Engineering: Templates and tools that make teams productive and safe by default.
- Reliability & SLOs: Define what “good” looks like, alert on user impact, practice failure drills.
- Data & Search: Pick storage by needs, manage schemas, and tune search relevance.
- API Strategy: Versioning, deprecation plans, and when to use REST, GraphQL, or gRPC.
- Delivery & Risk: Safe rollout, canaries, fast rollback.
- Distributed Basics: Time, retries, idempotency, and consistency trade-offs.
