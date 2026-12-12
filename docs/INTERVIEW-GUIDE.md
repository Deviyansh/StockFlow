# StockFlow Interview Guide

Be ready to explain and demonstrate:
1. Why a modular monolith instead of microservices?
2. Maven vs Javalin responsibilities.
3. Why JDBC and explicit SQL rather than an ORM?
4. ACID properties and transaction boundaries.
5. How the conditional inventory UPDATE prevents overselling.
6. Why multi-item checkout must be atomic.
7. Idempotency and the unique `(user_id, idempotency_key)` constraint.
8. Why order items snapshot the product price.
9. Optimistic vs pessimistic locking.
10. Reservation expiry and stock release.
11. BCrypt and password storage.
12. JWT authentication and authorization.
13. Connection pooling with HikariCP.
14. What integration/concurrency tests are still required.

Do not claim production readiness or measured concurrency performance until PostgreSQL integration and concurrent-request tests have actually been run.
