# E-Commerce Microservices Platform – Software Requirements Specification (SRS)

Version: 1.0  
Status: Draft for implementation  
Project: `ecommerce-microservices-platform`

---

## 1. Introduction

### 1.1 Purpose

This Software Requirements Specification (SRS) defines the functional and non-functional requirements for an enterprise-grade E-Commerce Microservices Platform designed as a **global-scale online marketplace** (a direct competitor to Amazon). It will be used by product owners, architects, developers, QA, DevOps, and operations teams to design, implement, test, deploy, and operate the platform.

### 1.2 Scope

The system is a **multi-tenant, multi-region, cloud-native e-commerce platform** that enables:

- **Customer-facing features:** account management, product discovery, search, catalog browsing, shopping cart, checkout, order tracking, returns.
- **Seller-facing features:** merchant onboarding, product listing, inventory management, pricing, promotions.
- **Operational features:** order fulfillment, payment processing, fraud checks, shipment tracking, customer service tools.
- **Cross-cutting:** observability, security, compliance, scalability, resilience, CI/CD.

The platform is implemented as a set of **Spring Boot 3 microservices** running on **Kubernetes**, with **Kafka**, **PostgreSQL**, **MongoDB**, **Redis**, and **Keycloak** for identity.

### 1.3 Definitions, Acronyms, Abbreviations

- **Customer:** End-user buying products on the platform.
- **Seller/Merchant:** Entity listing and selling products.
- **Admin/Operator:** Internal staff managing catalog, orders, and system operations.
- **SKU:** Stock Keeping Unit (unique product/inventory identifier).
- **MSA:** Microservices Architecture.
- **SLA:** Service Level Agreement.
- **SLO:** Service Level Objective.
- **SLA-Order:** Orders API availability; target 99.9%.

### 1.4 References

- Internal: `docs/ecommerce-bootcamp-curriculum.md`, `docs/architecture-overview.md` (to be maintained).
- External: Amazon, Flipkart, etc. feature inspiration; Spring Boot, Spring Cloud, Kafka, Kubernetes, Keycloak official docs.

---

## 2. Overall Description

### 2.1 Product Perspective

The platform is a **cloud-native backend** for web and mobile clients. It exposes REST/JSON APIs via an **API Gateway** and interacts with external payment providers, shipping carriers, and analytics systems.

Key technical characteristics:

- **Microservices** deployed independently, communicating via **REST** and **Kafka events**.
- **Polyglot persistence:** PostgreSQL for transactional data, MongoDB for catalog metadata, Redis for caching.
- **Security:** OAuth2/OIDC via Keycloak, JWT for service access.
- **Deployment:** Docker containers orchestrated by Kubernetes, configured via Helm charts.

### 2.2 User Classes and Characteristics

- **Guest User**
  - Browses catalog, searches products, views product details.
  - No checkout until registration/login.

- **Registered Customer**
  - Full customer journey: browse → add to cart → purchase → track orders.
  - Manages addresses, payment methods, returns.

- **Seller / Merchant**
  - Onboards business account.
  - Manages product listings, pricing, inventory, promotions.

- **Admin / CSR (Customer Support Representative)**
  - Views and manages orders, refunds, disputes.
  - Manages category taxonomy, featured products, bans/fraud.

- **Operations / DevOps / SRE**
  - Monitors health, performance, capacity.
  - Executes deployments, rollbacks, incident response.

### 2.3 Operating Environment

- **Runtime:** Java 21, Spring Boot 3, Linux-based containers.
- **Infrastructure:** Kubernetes cluster with ingress, service mesh (optional), storage, and managed databases.
- **CI/CD:** GitHub Actions or GitLab CI.
- **Observability:** Prometheus, Grafana, Loki, Zipkin/OpenTelemetry.

### 2.4 Design and Implementation Constraints

- Must be deployable on commodity Kubernetes clusters (minikube/kind for dev, managed K8s for prod).
- All services must be **backwards-compatible** during rolling upgrades.
- No direct DB sharing between services; communication via APIs or events.
- Strong tenant isolation for auth and data is required if multi-tenant mode is enabled.

### 2.5 Assumptions and Dependencies

- Frontend (web/mobile) will consume documented REST/JSON APIs.
- External payment gateways and shipping providers will expose standard REST APIs.
- Identity provider is Keycloak or compatible OIDC provider.

---

## 3. System Features

### 3.1 Product Catalog Management

#### 3.1.1 Description and Priority

Core feature; **high priority**. The platform must support millions of SKUs, categories, and attributes similar to Amazon’s product catalog.

#### 3.1.2 Stimulus/Response Sequences

- Customer searches for "noise cancelling headphones" → system returns list sorted by relevance, with filtering and pagination.
- Seller creates/updates product listing → product appears in customer-facing catalog within seconds.

#### 3.1.3 Functional Requirements

- **FR-CAT-001:** System shall allow creation, update, and deletion of product listings by authorized sellers.
- **FR-CAT-002:** System shall support categorization of products into hierarchical categories (e.g., Electronics > Headphones).
- **FR-CAT-003:** System shall store core product data (ID, title, description, price, SKU, category, brand, images) in PostgreSQL.
- **FR-CAT-004:** System shall store extended metadata (search keywords, specs, attributes) in MongoDB.
- **FR-CAT-005:** System shall provide search and filtering by category, price range, rating, brand.
- **FR-CAT-006:** System shall expose REST endpoints for product browsing and detail retrieval.
- **FR-CAT-007:** System shall emit `product.updated` events to Kafka when relevant fields change.

### 3.2 Customer Account & Authentication

#### 3.2.1 Description and Priority

All secure operations require authenticated users. **High priority**.

#### 3.2.2 Functional Requirements

- **FR-AUTH-001:** System shall integrate with Keycloak for user registration, login, and password management.
- **FR-AUTH-002:** System shall support OAuth2 Authorization Code + PKCE for web/mobile clients.
- **FR-AUTH-003:** System shall issue JWT access tokens with roles/permissions for API access.
- **FR-AUTH-004:** API Gateway shall validate JWT tokens and enforce authorization rules.
- **FR-AUTH-005:** System shall support Client Credentials flow for internal service-to-service calls.
- **FR-AUTH-006:** System shall support session refresh using Refresh Tokens where applicable.

### 3.3 Shopping Cart & Wishlist

#### 3.3.1 Description and Priority

Customers maintain carts and wishlists across sessions and devices. **High priority**.

#### 3.3.2 Functional Requirements

- **FR-CART-001:** System shall allow authenticated customers to add, update, and remove items in their shopping cart.
- **FR-CART-002:** Cart state shall be persisted and retrievable across sessions.
- **FR-CART-003:** System shall use Redis or equivalent caching for fast cart access.
- **FR-CART-004:** System shall validate item availability when moving from cart to checkout.
- **FR-CART-005:** System shall provide wishlist functionality (add/remove items, retrieve list).

### 3.4 Checkout & Order Management

#### 3.4.1 Description and Priority

Core revenue flow; must be **reliable and highly available**.

#### 3.4.2 Functional Requirements

- **FR-ORD-001:** System shall allow customers to create orders from cart contents.
- **FR-ORD-002:** System shall capture shipping address, billing address, payment method, and order summary.
- **FR-ORD-003:** System shall create an `ORDER_CREATED` record in PostgreSQL and emit `orders.created` Kafka event.
- **FR-ORD-004:** System shall update order status as the saga progresses: `CREATED`, `PAYMENT_PENDING`, `PAID`, `INVENTORY_RESERVED`, `SHIPPED`, `DELIVERED`, `CANCELLED`.
- **FR-ORD-005:** System shall allow customers to view order history and details.
- **FR-ORD-006:** Admins/CSRs shall be able to manually adjust or cancel orders with proper audit logs.

### 3.5 Payment Processing & Fraud Checks

#### 3.5.1 Description and Priority

Mission-critical; tightly audited. **Very high priority**.

#### 3.5.2 Functional Requirements

- **FR-PAY-001:** System shall integrate with external payment providers via secure REST APIs.
- **FR-PAY-002:** Payment-service shall consume `orders.created` events and initiate payment authorization.
- **FR-PAY-003:** On success, payment-service shall emit `payments.completed`; on failure, `payments.failed`.
- **FR-PAY-004:** Payment-service shall never store full card data (only tokens/last 4 digits).
- **FR-PAY-005:** System shall log all payment attempts with correlation IDs for auditing.
- **FR-PAY-006:** Basic fraud checks (e.g., high order value, repeated failed attempts) shall flag orders for manual review.

### 3.6 Inventory & Fulfillment

#### 3.6.1 Description and Priority

Controls availability and stock levels; **high priority**.

#### 3.6.2 Functional Requirements

- **FR-INV-001:** Inventory-service shall maintain stock levels per SKU and fulfillment center.
- **FR-INV-002:** Inventory-service shall reserve stock when order saga reaches inventory step.
- **FR-INV-003:** On insufficient inventory, system shall emit `inventory.reservation_failed` and trigger order cancellation.
- **FR-INV-004:** Inventory updates (inbound stock, returns) shall adjust available quantities.
- **FR-INV-005:** System shall expose APIs for sellers/admins to view and adjust inventory (with proper roles).

### 3.7 Shipment & Tracking

#### 3.7.1 Description and Priority

Essential for customer satisfaction. **Medium-high priority**.

#### 3.7.2 Functional Requirements

- **FR-SHIP-001:** System shall store shipment carrier, tracking number, and status per order.
- **FR-SHIP-002:** System shall integrate with carrier APIs to update shipment status where supported.
- **FR-SHIP-003:** Customers shall view shipment tracking from order details.
- **FR-SHIP-004:** Shipment updates shall emit events (e.g., `shipment.dispatched`, `shipment.delivered`).

### 3.8 Returns & Refunds

#### 3.8.1 Functional Requirements

- **FR-RET-001:** Customers shall be able to initiate return requests within allowed time window.
- **FR-RET-002:** System shall support different return reasons and statuses (e.g., `REQUESTED`, `APPROVED`, `RECEIVED`, `REFUNDED`).
- **FR-RET-003:** On approved return, payment-service shall initiate refund with payment provider.
- **FR-RET-004:** Inventory shall be adjusted accordingly (restock or discard).

### 3.9 Seller Portal & Product Management

#### 3.9.1 Functional Requirements

- **FR-SELL-001:** Sellers shall register, verify their account, and onboard their store.
- **FR-SELL-002:** Sellers shall create and manage product listings, including pricing and stock.
- **FR-SELL-003:** Sellers shall have access to order summaries, payouts, and performance metrics.

### 3.10 Admin & Operations Console

#### 3.10.1 Functional Requirements

- **FR-ADMIN-001:** Admins shall view and manage customer accounts, orders, and disputes.
- **FR-ADMIN-002:** Admins shall configure site-wide settings (e.g., homepage banners, promotions) via APIs.
- **FR-ADMIN-003:** Operators shall view system health dashboards and logs.

---

## 4. External Interface Requirements

### 4.1 API Interfaces

- REST/JSON APIs exposed by API Gateway.
- OpenAPI specifications for each service under `docs/contracts/*`.
- Versioned endpoints (e.g., `/api/v1/products`).

### 4.2 User Interfaces

- Frontend applications (web/mobile) are out of scope for this SRS but will rely on the documented APIs.

### 4.3 Hardware Interfaces

- Runs on commodity cloud infrastructure; no special hardware dependencies.

### 4.4 Software Interfaces

- Keycloak (OIDC provider).
- Payment gateways (e.g., Stripe/Adyen-like REST APIs).
- Shipping carriers APIs.
- Monitoring stack (Prometheus/Grafana/Loki/Zipkin).

### 4.5 Communications Interfaces

- HTTPS for all external communication.
- HTTP/1.1 or HTTP/2 internally (depending on ingress/service mesh).
- Kafka for internal async messaging.

---

## 5. Non-functional Requirements

### 5.1 Performance Requirements

- **NFR-PERF-001:** The system shall support at least **1,000 requests per second** for read-heavy operations (catalog, search) in baseline environment.
- **NFR-PERF-002:** 95% of catalog and product detail requests shall complete within **300 ms** under normal load.
- **NFR-PERF-003:** 95% of checkout requests shall complete within **2 seconds** under normal load.
- **NFR-PERF-004:** System shall be horizontally scalable by adding more service instances and Kafka partitions.

### 5.2 Reliability & Availability

- **NFR-REL-001:** Critical services (Catalog, Orders, Payments) shall target **99.9% availability**.
- **NFR-REL-002:** Order data shall be durable; no order loss allowed after customer confirmation.
- **NFR-REL-003:** Sagas shall handle partial failures and ensure eventual consistency.

### 5.3 Security

- **NFR-SEC-001:** All external API traffic must use TLS (HTTPS).
- **NFR-SEC-002:** Authentication and authorization shall rely on OAuth2/OIDC, JWT, and Keycloak.
- **NFR-SEC-003:** Sensitive data (passwords, secrets, tokens) shall never be logged or stored in plain text.
- **NFR-SEC-004:** Access control shall enforce role-based access at gateway and service levels.

### 5.4 Maintainability & Modularity

- **NFR-MAINT-001:** Services shall follow a consistent hexagonal architecture pattern.
- **NFR-MAINT-002:** Each microservice shall be independently deployable.
- **NFR-MAINT-003:** Code shall follow agreed naming conventions, style guides, and PR review checklist.

### 5.5 Observability

- **NFR-OBS-001:** All services shall expose Prometheus metrics (via Actuator/Micrometer).
- **NFR-OBS-002:** All incoming HTTP requests shall be logged with correlation IDs.
- **NFR-OBS-003:** Distributed tracing shall be enabled across HTTP and Kafka calls.
- **NFR-OBS-004:** Centralized logging must be available for production (Loki or equivalent).

### 5.6 Scalability

- **NFR-SCALE-001:** Catalog and search shall scale horizontally by increasing replicas and adding caching.
- **NFR-SCALE-002:** Kafka topics shall be partitioned to scale consumer throughput.

### 5.7 Compliance & Audit

- **NFR-COMP-001:** Order and payment logs shall be auditable (immutable logs, tamper-evident where possible).
- **NFR-COMP-002:** System shall keep key business events (order created, payment approved, refund issued) for at least X years (configurable).

---

## 6. System Architecture Overview (Informative)

> Detailed design will be maintained in `docs/architecture-overview.md`. This section describes required high-level architectural properties.

- **API Gateway**
  - Single entry point for external clients.
  - Handles routing, auth, rate limiting, some cross-cutting concerns.

- **Microservices**
  - Product-service, Order-service, Payment-service, Inventory-service, Shipment-service, Cart-service, User-service, Seller-service, etc.
  - Communicate via REST (synchronous) and Kafka (asynchronous).

- **Databases**
  - PostgreSQL per bounded context (orders, payments, inventory, etc.).
  - MongoDB for catalog metadata and search-oriented views.
  - Redis for caching (catalog, cart, session data where applicable).

- **Messaging**
  - Kafka topics for events: `orders.created`, `payments.completed`, `inventory.reserved`, `shipment.dispatched`, etc.

- **Security**
  - Keycloak as IdP; API Gateway as OAuth2 resource server.

- **Deployment**
  - Docker images, K8s deployments, services, ingresses controlled via Helm.

---

## 7. Data Requirements

### 7.1 Data Objects (Examples)

- **Product**
  - ID, SKU, title, description, price, categoryId, brand, images, attributes, rating summary.
- **Order**
  - ID, customerId, list of items (productId, quantity, price), totalAmount, status, timestamps.
- **Payment**
  - ID, orderId, providerTransactionId, amount, status, method, timestamps.
- **InventoryRecord**
  - SKU, warehouseId, availableQty, reservedQty.
- **User**
  - ID, email, hashed credentials (stored in Keycloak), roles.

### 7.2 Data Validation

- Catalog fields (e.g., price) must be non-negative.
- Email must be valid format.
- Order totals must be consistent with item line prices.

---

## 8. Inter-service Communication Requirements

### 8.1 REST

- Use Spring WebClient or Feign clients.
- Circuit-breakers, retries, and timeouts configured via Resilience4j.
- Requests must propagate trace IDs and correlation IDs.

### 8.2 Kafka Messaging

- Spring Kafka or Spring Cloud Stream bindings.
- Idempotent consumers for critical events (e.g., `payments.completed`).
- Event schemas versioned and backward-compatible.

---

## 9. CI/CD & Environments

### 9.1 Environments

- **Local:** Developer machines; docker-compose/minikube.
- **Dev:** Shared environment for integration; auto-deploy on `develop`.
- **Stage:** Pre-production; close to production configuration.
- **Prod:** Production; manual approvals and strict controls.

### 9.2 CI/CD Requirements

- All commits to `feature/*` must trigger build + tests.
- Merges to `develop` must build, test, and push Docker images.
- Merges to `main` must tag releases and deploy to stage/prod with approvals.

---

## 10. Operations, Monitoring, and Runbooks

### 10.1 Monitoring Requirements

- Standard dashboards for each service: latency, throughput, error rates, resource usage.
- Business dashboards: orders/min, conversion rate, failed payments, refund rate.

### 10.2 Alerting Requirements

- Alerts for high error rate, increased latency, resource saturation, Kafka lag.
- On-call rotation and escalation paths defined (in ops docs, outside this SRS).

### 10.3 Runbooks

- Incident response for:
  - Complete service outage.
  - Degraded performance.
  - Kafka backlog.
  - DB connection issues.
- Deployment & rollback procedures.

---

## 11. Future Enhancements (Out of Scope for Initial Release)

- Recommendation engine (personalized product recommendations).
- A/B testing and experimentation platform.
- Multi-region active-active deployments.
- Advanced search with ElasticSearch or OpenSearch.

---

## 12. Acceptance Strategy

- Requirements in this SRS will be validated via:
  - Automated test suites (unit, integration, contract tests).
  - End-to-end purchase flow tests.
  - Non-functional tests: load, resilience, chaos experiments (basic).
- Final sign-off when:
  - All **High priority** functional requirements and **critical** non-functional requirements are met.
  - System passes defined performance and resiliency thresholds.
