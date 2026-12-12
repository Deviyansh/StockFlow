# StockFlow Architecture

## Style
Modular monolith: one Java process contains HTTP routes, authentication, services, JDBC repositories and a scheduled reservation-expiry task.

## Request flow
Client -> Javalin route -> JWT verification -> service -> transaction boundary -> JDBC -> PostgreSQL.

## Main modules
- `config`: environment settings and connection pool
- `db`: JDBC pool, transaction manager and initial schema migration
- `domain`: role and inventory rules
- `model`: immutable records
- `security`: JWT signing/verification and BCrypt password hashing
- `service`: auth, product, order and reservation workflows
- `http`: routes, request DTOs and JSON responses

## Inventory invariant
`0 <= reserved_quantity <= on_hand_quantity`; available stock equals on-hand less reserved.

## Checkout transaction
1. Validate distinct product lines and idempotency key.
2. Load active products and calculate total from server-side prices.
3. Insert order with unique `(user_id,idempotency_key)` conflict handling.
4. Process product IDs in sorted order and reserve stock using a conditional atomic UPDATE.
5. Insert order items, reservations and inventory audit rows.
6. Commit all or roll back all.

## Lifecycle
PENDING -> CONFIRMED after simulated payment success; PENDING -> CANCELLED after cancellation or failed simulated payment; PENDING -> EXPIRED after reservation expiry.

## Known limitations
Payment is simulated. Expiry scheduling is single-process. Initial migration runner is intentionally simple. Add PostgreSQL integration/concurrency tests, migration history and multi-instance coordination before production use.
