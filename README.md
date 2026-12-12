# StockFlow

**Inventory Reservation & Transactional Order Management System**

StockFlow is a Java 21 modular-monolith backend focused on reliable inventory reservation and transactional order processing. Its central engineering problem is preventing overselling when concurrent checkout requests compete for limited stock.

## Stack
- Java 21, Maven, Javalin 6
- PostgreSQL, JDBC, HikariCP
- JWT (JJWT), BCrypt
- JUnit 5, Docker Compose

**Framework boundary:** No Spring Boot, Spring Framework, Spring Security, Spring Data JPA, or Hibernate.

## Run locally
Prerequisites: JDK 21, Maven 3.9+, Docker Desktop.

1. Start PostgreSQL: `docker compose up -d postgres`
2. Configure environment variables. PowerShell example:
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/stockflow"
   $env:DB_USER="stockflow"
   $env:DB_PASSWORD="stockflow_dev_password"
   $env:JWT_SECRET="U3RvY2tGbG93LURldmVsb3BtZW50LVNlY3JldC1DaGFuZ2UtTWU="
   ```
3. Optional admin bootstrap: set `ADMIN_EMAIL` and `ADMIN_PASSWORD` (at least 12 characters).
4. Run `mvn clean test` then `mvn exec:java`.

The initial SQL schema migration runs automatically at startup. Maven/Java do not automatically load `.env`; set variables in your shell or use a local environment loader. Replace the example JWT secret before any public deployment.

## API
| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/v1/health` | Public |
| GET | `/api/v1/health/db` | Public |
| POST | `/api/v1/auth/register` | Public |
| POST | `/api/v1/auth/login` | Public |
| GET | `/api/v1/products` | Public |
| GET | `/api/v1/products/{id}` | Public |
| GET | `/api/v1/products/{id}/inventory` | Public |
| POST | `/api/v1/admin/products` | Admin |
| POST | `/api/v1/admin/products/{id}/inventory/adjust` | Admin |
| POST | `/api/v1/orders` | Authenticated |
| GET | `/api/v1/orders/{id}` | Owner/Admin |
| POST | `/api/v1/orders/{id}/payment-simulation` | Owner/Admin |
| POST | `/api/v1/orders/{id}/cancel` | Owner/Admin |

Protected endpoints use `Authorization: Bearer <token>`. Order creation requires `Idempotency-Key`.

## Example payloads
Register: `{"name":"Test Customer","email":"customer@example.com","password":"ChangeThisPassword123"}`

Create product (admin): `{"name":"Keyboard","description":"Mechanical keyboard","sku":"KB-001","price":3499.00,"initialStock":20}`

Create order: `{"items":[{"productId":"PRODUCT_UUID","quantity":2}]}`

Simulate payment: `{"succeed":true,"paymentIdempotencyKey":"payment-001"}`

## Inventory invariant
`available = on_hand_quantity - reserved_quantity` and `0 <= reserved_quantity <= on_hand_quantity`.

Checkout snapshots server-side prices, inserts the order and reserves each product using a conditional atomic SQL UPDATE inside one database transaction. Order items, reservations and audit records commit together or roll back together. Successful simulated payment consumes reserved stock; cancellation, failed payment or expiry releases it.

## Scope exclusions
No shopping cart, seller marketplace, real payment gateway, shipping, frontend, microservices, Redis, Kafka or Spring ecosystem.

## V1 hardening backlog
This is a portfolio V1, not a production commerce system. Before production claims, add PostgreSQL integration and concurrent-request tests; payment idempotency replay semantics; request payload fingerprints for order idempotency keys; versioned migration history; rate limiting; strict secret management; structured logging; and coordinated expiry processing for multi-instance deployments. Payment is simulated.
